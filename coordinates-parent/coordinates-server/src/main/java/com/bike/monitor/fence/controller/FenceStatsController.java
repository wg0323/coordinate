package com.bike.monitor.fence.controller;

import com.bike.monitor.common.response.Result;
import com.bike.monitor.fence.service.FenceStatsService;
import com.bike.monitor.fence.vo.FenceStatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 围栏装载状态统计（大屏围栏概览与着色数据源）。
 */
@RestController
@RequestMapping("/api/fence")
@RequiredArgsConstructor
@Tag(name = "围栏统计")
public class FenceStatsController {

    private final FenceStatsService fenceStatsService;

    @Operation(summary = "围栏装载统计", description = "正常/接近满载/溢出/空置/未设容量计数 + 平均装载率 + 溢出列表（30s 定时刷新）")
    @GetMapping("/stats")
    public Result<FenceStatsVO> stats() {
        return Result.ok(fenceStatsService.latest());
    }
}
