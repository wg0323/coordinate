package com.bike.monitor.alert.controller;

import com.bike.monitor.alert.service.AlertService;
import com.bike.monitor.alert.vo.AlertVO;
import com.bike.monitor.common.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 告警查询与推送入口（归档与消费逻辑见 AlertService）。
 */
@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@Tag(name = "告警")
public class AlertController {

    private final AlertService alertService;

    /** SSE 告警流（前端 EventSource 订阅） */
    @Operation(summary = "SSE 告警实时推送流")
    @GetMapping("/stream")
    public SseEmitter stream() {
        return alertService.stream();
    }

    /** 历史告警（最新 50 条） */
    @Operation(summary = "历史告警列表", description = "按时间倒序最新 50 条")
    @GetMapping("/list")
    public Result<List<AlertVO>> list() {
        return Result.ok(alertService.list());
    }
}
