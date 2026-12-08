package com.bike.monitor.heat.controller;

import com.bike.monitor.common.response.Result;
import com.bike.monitor.heat.service.HeatService;
import com.bike.monitor.heat.vo.HeatCellVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 热力图数据入口（读取与 H3 解码见 HeatService）。
 */
@RestController
@RequestMapping("/api/heat")
@RequiredArgsConstructor
@Tag(name = "热力图")
public class HeatController {

    private final HeatService heatService;

    @Operation(summary = "热力网格", description = "最新已完成窗口的 H3 六边形（题 6/11）")
    @GetMapping
    public Result<List<HeatCellVO>> heat() {
        return Result.ok(heatService.latest());
    }
}
