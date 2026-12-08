package com.bike.monitor.stats.service.impl;

import com.bike.monitor.stats.service.StatsService;
import com.bike.monitor.stats.vo.StatsVO;
import com.bike.monitor.util.BikeStatusUtils;
import com.bike.monitor.util.StatsUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 全局车辆统计：Redis bike:status（在线/骑行/空闲/分区）+ Mongo bikes 台账总数。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private static final String FLEET_COLLECTION = "bikes";

    private final StringRedisTemplate redis;
    private final MongoTemplate mongo;

    @Override
    public StatsVO stats() {
        long total = mongo.count(new Query(), FLEET_COLLECTION);
        Map<String, String> statusHash = redis.<String, String>opsForHash().entries(BikeStatusUtils.STATUS_KEY);
        return StatsUtils.compute(total, statusHash, System.currentTimeMillis());
    }
}
