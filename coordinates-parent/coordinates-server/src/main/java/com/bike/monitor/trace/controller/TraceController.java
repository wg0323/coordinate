package com.bike.monitor.trace.controller;

import com.bike.monitor.common.response.Result;
import com.bike.monitor.trace.service.TraceService;
import com.bike.monitor.trace.vo.TraceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 轨迹查询 + DP 抽稀（题 2）：同一条轨迹按阈值抽稀前后点数对比。
 */
@RestController
@RequestMapping("/api/trace")
@RequiredArgsConstructor
@Tag(name = "轨迹查询")
public class TraceController {

    private final TraceService traceService;

    @Operation(summary = "轨迹查询 + DP 抽稀", description = "原始点数与抽稀后点数对比（题 2）")
    @GetMapping
    public Result<TraceVO> trace(@RequestParam String bikeId,
                                 @RequestParam long from,
                                 @RequestParam long to,
                                 @RequestParam(defaultValue = "0.0001") double threshold,
                                 @RequestParam(defaultValue = "5000") int limit) {
        return Result.ok(traceService.query(bikeId, from, to, threshold, limit));
    }
}
