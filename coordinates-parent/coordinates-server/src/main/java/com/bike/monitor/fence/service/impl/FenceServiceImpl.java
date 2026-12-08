package com.bike.monitor.fence.service.impl;

import com.bike.monitor.common.dto.FenceRule;
import com.bike.monitor.common.exception.BizException;
import com.bike.monitor.fence.dto.FenceCreateDTO;
import com.bike.monitor.fence.service.FenceService;
import com.bike.monitor.fence.vo.FenceVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeospatialIndex;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 围栏 CRUD（题 7/10）：MongoDB（2dsphere）落库 + **业务双写 Kafka fence-config** 广播给 FenceJob。
 * （生产主流为 Debezium CDC，本机单机 MongoDB 无副本集不支持 Change Streams，见 design.md 5.3）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FenceServiceImpl implements FenceService {

    private static final String COLLECTION = "fences";
    private static final String TOPIC = "fence-config";

    private final MongoTemplate mongo;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper = new ObjectMapper();
    private final AtomicLong idSeed = new AtomicLong(System.currentTimeMillis() % 1_000_000 * 1000);

    /** 2dsphere 索引（幂等） */
    @PostConstruct
    void initIndex() {
        mongo.indexOps(COLLECTION)
                .ensureIndex(new GeospatialIndex("location").typed(GeoSpatialIndexType.GEO_2DSPHERE));
    }

    @Override
    public FenceVO create(FenceCreateDTO dto) {
        if (dto.getCoordinates() == null || dto.getCoordinates().size() < 3) {
            throw new BizException("多边形至少需要 3 个顶点");
        }
        long fenceId = dto.getFenceId() != null ? dto.getFenceId() : idSeed.incrementAndGet();
        Document doc = new Document("fenceId", fenceId)
                .append("name", dto.getName())
                .append("location", toGeoJson(dto.getCoordinates()));
        mongo.save(doc, COLLECTION);
        sendRule(FenceRule.OP_ADD, fenceId, dto.getName(), dto.getCoordinates());
        log.info("围栏已创建 fenceId={} name={} 顶点数={}", fenceId, dto.getName(), dto.getCoordinates().size());
        return new FenceVO(fenceId, dto.getName(), dto.getCoordinates());
    }

    @Override
    public void delete(long fenceId) {
        mongo.remove(Query.query(Criteria.where("fenceId").is(fenceId)), COLLECTION);
        sendRule(FenceRule.OP_DELETE, fenceId, null, null);
        log.info("围栏已删除 fenceId={}", fenceId);
    }

    @Override
    public List<FenceVO> list() {
        List<FenceVO> fences = new ArrayList<>();
        for (Document doc : mongo.findAll(Document.class, COLLECTION)) {
            FenceVO vo = new FenceVO();
            vo.setFenceId(doc.getLong("fenceId"));
            vo.setName(doc.getString("name"));
            Document loc = doc.get("location", Document.class);
            if (loc != null) {
                List<List<Double>> coords = loc.get("coordinates", List.class);
                List<List<Double>> ring = new ArrayList<>();
                for (List<Double> c : (List<List<Double>>) (Object) coords.get(0)) {
                    ring.add(Arrays.asList(c.get(0), c.get(1)));
                }
                vo.setCoordinates(ring);
            }
            fences.add(vo);
        }
        return fences;
    }

    @Override
    public List<FenceVO> intersects(double lng, double lat) {
        Query query = Query.query(Criteria.where("location").intersects(new GeoJsonPoint(lng, lat)));
        Set<Long> ids = new HashSet<>();
        for (Document doc : mongo.find(query, Document.class, COLLECTION)) {
            ids.add(doc.getLong("fenceId"));
        }
        List<FenceVO> result = new ArrayList<>();
        for (FenceVO fence : list()) {
            if (ids.contains(fence.getFenceId())) {
                result.add(fence);
            }
        }
        return result;
    }

    private static Document toGeoJson(List<List<Double>> coords) {
        List<List<Double>> ring = new ArrayList<>(coords);
        // GeoJSON 环要求闭合
        List<Double> first = coords.get(0);
        List<Double> last = coords.get(coords.size() - 1);
        if (!first.get(0).equals(last.get(0)) || !first.get(1).equals(last.get(1))) {
            ring.add(Arrays.asList(first.get(0), first.get(1)));
        }
        List<Object> geoRing = new ArrayList<>();
        for (List<Double> c : ring) {
            geoRing.add(Arrays.asList(c.get(0), c.get(1)));
        }
        return new Document("type", "Polygon").append("coordinates", Collections.singletonList(geoRing));
    }

    /** 业务双写：落库成功后发 fence-config（FenceJob 广播消费） */
    private void sendRule(String op, long fenceId, String name, List<List<Double>> coordinates) {
        try {
            FenceRule rule = new FenceRule();
            rule.setOp(op);
            rule.setFenceId(fenceId);
            rule.setName(name);
            if (coordinates != null) {
                double[][][] coords = new double[1][coordinates.size()][2];
                for (int i = 0; i < coordinates.size(); i++) {
                    coords[0][i][0] = coordinates.get(i).get(0);
                    coords[0][i][1] = coordinates.get(i).get(1);
                }
                rule.setCoordinates(coords);
            }
            kafka.send(TOPIC, String.valueOf(fenceId), mapper.writeValueAsString(rule));
        } catch (Exception e) {
            // 广播失败不影响落库（FenceJob 重启会全量读 earliest）
        }
    }
}
