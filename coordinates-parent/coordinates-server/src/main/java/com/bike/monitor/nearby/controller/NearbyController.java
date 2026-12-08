package com.bike.monitor.nearby.controller;

import com.bike.monitor.common.response.Result;
import com.bike.monitor.nearby.service.NearbyService;
import com.bike.monitor.nearby.vo.NearbyBikeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 车辆点位检索入口（Redis GEO 查询见 NearbyService）。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "附近车辆")
public class NearbyController {

    private final NearbyService nearbyService;

    /** 附近的车：GEOSEARCH 半径检索，按距离升序 */
    @Operation(summary = "附近的车", description = "Redis GEOSEARCH 半径检索，按距离升序最近 N 辆")
    @GetMapping("/nearby")
    public Result<List<NearbyBikeVO>> nearby(@RequestParam double lng, @RequestParam double lat,
                                             @RequestParam(defaultValue = "1000") double radiusM,
                                             @RequestParam(defaultValue = "50") int count) {
        return Result.ok(nearbyService.nearby(lng, lat, radiusM, count));
    }

    /** 视野内点位：只回传 bike:status 中有记录的车辆（当前运行正在上报的车辆）。 */
    @Operation(summary = "视野内点位", description = "BoundingBox 点位 + 车辆状态（riding/idle/unknown）")
    @GetMapping("/points/bbox")
    public Result<List<NearbyBikeVO>> bbox(@RequestParam double minLng, @RequestParam double minLat,
                                           @RequestParam double maxLng, @RequestParam double maxLat) {
        return Result.ok(nearbyService.bbox(minLng, minLat, maxLng, maxLat));
    }
}
