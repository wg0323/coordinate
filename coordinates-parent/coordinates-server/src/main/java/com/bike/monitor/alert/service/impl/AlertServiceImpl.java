package com.bike.monitor.alert.service.impl;

import com.bike.monitor.alert.service.AlertService;
import com.bike.monitor.alert.vo.AlertVO;
import com.bike.monitor.common.dto.RideEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 告警链路下游（题 10 闭环）：@KafkaListener 消费 bike-fence-alert
 * → 归档 MongoDB alerts 集合 + SSE 实时推送前端弹告警标记。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    private static final String COLLECTION = "alerts";

    private final MongoTemplate mongo;
    private final ObjectMapper mapper = new ObjectMapper();
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    /** 告警归档 + SSE 推送（kafka listener） */
    @Override
    @KafkaListener(topics = "bike-fence-alert", groupId = "coordinates-server")
    public void handleAlert(String message) {
        try {
            RideEvent event = mapper.readValue(message, RideEvent.class);
            Document doc = new Document("fenceId", event.getFenceId())
                    .append("fenceName", event.getFenceName())
                    .append("bikeId", event.getBikeId())
                    .append("event", event.getEvent())
                    .append("lng", event.getLng())
                    .append("lat", event.getLat())
                    .append("ts", event.getTs());
            mongo.save(doc, COLLECTION);
            String payload = mapper.writeValueAsString(event);
            for (SseEmitter emitter : emitters) {
                try {
                    emitter.send(SseEmitter.event().name("alert").data(payload));
                } catch (IOException | IllegalStateException e) {
                    emitters.remove(emitter);
                }
            }
        } catch (Exception e) {
            // 单条脏消息不影响后续归档
            log.error("告警消息处理失败: {}", message, e);
        }
    }

    @Override
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        return emitter;
    }

    @Override
    public List<AlertVO> list() {
        Query query = new Query().with(Sort.by(Sort.Direction.DESC, "ts")).limit(50);
        List<AlertVO> alerts = new ArrayList<>();
        for (Document doc : mongo.find(query, Document.class, COLLECTION)) {
            alerts.add(toVO(doc));
        }
        return alerts;
    }

    private static AlertVO toVO(Document doc) {
        AlertVO vo = new AlertVO();
        vo.setFenceId(doc.getLong("fenceId"));
        vo.setFenceName(doc.getString("fenceName"));
        vo.setBikeId(doc.getString("bikeId"));
        vo.setEvent(doc.getString("event"));
        vo.setLng(toDouble(doc.get("lng")));
        vo.setLat(toDouble(doc.get("lat")));
        vo.setTs(toLong(doc.get("ts")));
        return vo;
    }

    private static double toDouble(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : 0;
    }

    private static long toLong(Object value) {
        return value instanceof Number ? ((Number) value).longValue() : 0;
    }
}
