package com.bike.monitor.nearby.service.impl;

import com.bike.monitor.fence.service.FenceStatsService;
import com.bike.monitor.nearby.service.NearbyService;
import com.bike.monitor.nearby.vo.NearbyBikeVO;
import com.bike.monitor.util.BikeStatusUtils;
import com.bike.monitor.util.StatsUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 车辆点位检索：附近半径检索 + 视野 BoundingBox 查询。
 */
@Service
@RequiredArgsConstructor
public class NearbyServiceImpl implements NearbyService {

    private static final String GEO_KEY = "bike:latest";
    private static final int MAX_POINTS = 2000;

    private final StringRedisTemplate redis;
    private final FenceStatsService fenceStatsService;

    @Override
    public List<NearbyBikeVO> nearby(double lng, double lat, double radiusM, int count) {
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = redis.opsForGeo().search(
                GEO_KEY,
                GeoReference.fromCoordinate(new Point(lng, lat)),
                new Distance(radiusM / 1000.0, Metrics.KILOMETERS),
                RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs()
                        .includeCoordinates().includeDistance().limit(Math.min(count, MAX_POINTS)).sortAscending());
        List<NearbyBikeVO> bikes = new ArrayList<>();
        if (results != null) {
            for (GeoResult<RedisGeoCommands.GeoLocation<String>> r : results) {
                RedisGeoCommands.GeoLocation<String> loc = r.getContent();
                Point coord = loc.getPoint();
                bikes.add(new NearbyBikeVO(loc.getName(), r.getDistance().getValue() * 1000,
                        coord.getX(), coord.getY(), "unknown", false));
            }
        }
        return bikes;
    }

    /**
     * 视野内点位：只回传 bike:status 中有记录的车辆（当前运行正在上报的车辆）。
     * 车辆位置按状态成员批量取 GEO 坐标——不走 GEOSEARCH 的距离截断，避免历史残留位置多时
     * 只截出“以视野中心为圆心”的一团点。status hash 整体缺失时降级为 GEOSEARCH + unknown。
     */
    @Override
    public List<NearbyBikeVO> bbox(double minLng, double minLat, double maxLng, double maxLat) {
        long now = System.currentTimeMillis();
        Map<String, String> statusHash = redis.<String, String>opsForHash().entries(BikeStatusUtils.STATUS_KEY);
        if (statusHash.isEmpty()) {
            return bboxFallback(minLng, minLat, maxLng, maxLat);
        }
        List<String> ids = new ArrayList<>(statusHash.keySet());
        List<Point> positions = redis.opsForGeo().position(GEO_KEY, ids.toArray(new String[0]));
        return toNearbyBikes(ids, positions, statusHash, fenceStatsService.insideFenceIds(),
                minLng, minLat, maxLng, maxLat, now);
    }

    /** 坐标 + 状态 → 视野内点位（纯函数，便于单测）：GEOPOS 结果顺序与 ids 一一对应 */
    static List<NearbyBikeVO> toNearbyBikes(List<String> ids, List<Point> positions,
                                            Map<String, String> statusHash, Set<String> insideFenceIds,
                                            double minLng, double minLat, double maxLng, double maxLat,
                                            long now) {
        List<NearbyBikeVO> bikes = new ArrayList<>();
        if (positions == null) {
            return bikes;
        }
        for (int i = 0; i < ids.size() && i < positions.size(); i++) {
            Point p = positions.get(i);
            if (p == null || p.getX() < minLng || p.getX() > maxLng
                    || p.getY() < minLat || p.getY() > maxLat) {
                continue;
            }
            String bikeId = ids.get(i);
            bikes.add(new NearbyBikeVO(bikeId, 0, p.getX(), p.getY(),
                    StatsUtils.statusOf(BikeStatusUtils.decode(statusHash.get(bikeId)), now),
                    insideFenceIds.contains(bikeId)));
        }
        return bikes;
    }

    /** 降级路径：bike:status 未就绪时按 GEOSEARCH 视野检索，状态统一 unknown（不白屏） */
    private List<NearbyBikeVO> bboxFallback(double minLng, double minLat, double maxLng, double maxLat) {
        double centerLng = (minLng + maxLng) / 2;
        double centerLat = (minLat + maxLat) / 2;
        // 包住 bbox 的检索半径（米）：对角线一半 × 纬度换算
        double diagM = Math.hypot((maxLng - minLng) * 85_000, (maxLat - minLat) * 111_000);
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = redis.opsForGeo().search(
                GEO_KEY,
                GeoReference.fromCoordinate(new Point(centerLng, centerLat)),
                new Distance(diagM / 1000.0, Metrics.KILOMETERS),
                RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs()
                        .includeCoordinates().limit(20_000));
        List<NearbyBikeVO> bikes = new ArrayList<>();
        if (results != null) {
            for (GeoResult<RedisGeoCommands.GeoLocation<String>> r : results) {
                Point coord = r.getContent().getPoint();
                if (coord.getX() >= minLng && coord.getX() <= maxLng
                        && coord.getY() >= minLat && coord.getY() <= maxLat) {
                    bikes.add(new NearbyBikeVO(r.getContent().getName(), 0,
                            coord.getX(), coord.getY(), "unknown", false));
                }
            }
        }
        return bikes;
    }
}
