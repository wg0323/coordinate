package com.bike.monitor.heat.service.impl;

import com.bike.monitor.heat.service.HeatService;
import com.bike.monitor.heat.vo.HeatCellVO;
import com.uber.h3core.H3Core;
import com.uber.h3core.util.LatLng;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 热力图数据（题 6/11）：读 Redis heat:{windowStart}（H3AggJob 写入），解码 H3 六边形边界。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HeatServiceImpl implements HeatService {

    private static final int MAX_CELLS = 5000;

    private final StringRedisTemplate redis;

    private H3Core h3;

    @PostConstruct
    void init() throws IOException {
        this.h3 = H3Core.newInstance();
    }

    @Override
    public List<HeatCellVO> latest() {
        // 取窗口序号最大的 heat key（H3AggJob 按事件时间窗口写 key）
        List<String> keys = new ArrayList<>();
        try (Cursor<String> cursor = redis.scan(ScanOptions.scanOptions().match("heat:*").count(1000).build())) {
            cursor.forEachRemaining(keys::add);
        }
        if (keys.isEmpty()) {
            return new ArrayList<>();
        }
        String latestKey = keys.stream()
                .max(Comparator.comparingLong(k -> Long.parseLong(k.substring("heat:".length()))))
                .orElse(keys.get(0));
        long windowStart = Long.parseLong(latestKey.substring("heat:".length()));

        Map<Object, Object> entries = redis.opsForHash().entries(latestKey);
        List<HeatCellVO> result = new ArrayList<>();
        for (Map.Entry<Object, Object> e : entries.entrySet()) {
            if (result.size() >= MAX_CELLS) {
                break;
            }
            long h3Index = Long.parseLong(String.valueOf(e.getKey()));
            List<LatLng> boundary = h3.cellToBoundary(h3Index);
            List<double[]> ring = new ArrayList<>();
            for (LatLng c : boundary) {
                ring.add(new double[]{c.lng, c.lat});
            }
            result.add(new HeatCellVO(String.valueOf(e.getKey()), windowStart,
                    Integer.parseInt(String.valueOf(e.getValue())), ring));
        }
        result.sort(Comparator.comparingInt(HeatCellVO::getCount).reversed());
        return result;
    }
}
