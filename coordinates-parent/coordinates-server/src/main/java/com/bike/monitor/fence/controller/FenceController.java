package com.bike.monitor.fence.controller;

import com.bike.monitor.common.response.Result;
import com.bike.monitor.fence.dto.FenceCreateDTO;
import com.bike.monitor.fence.service.FenceService;
import com.bike.monitor.fence.vo.FenceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 围栏 CRUD 入口（落库与 Kafka 广播逻辑见 FenceService）。
 */
@RestController
@RequestMapping("/api/fence")
@RequiredArgsConstructor
@Tag(name = "电子围栏")
public class FenceController {

    private final FenceService fenceService;

    @Operation(summary = "创建围栏", description = "MongoDB 落库 + 业务双写 Kafka fence-config 广播给 FenceJob")
    @PostMapping
    public Result<FenceVO> create(@RequestBody FenceCreateDTO dto) {
        return Result.ok(fenceService.create(dto));
    }

    @Operation(summary = "删除围栏", description = "MongoDB 删除 + Kafka 广播 REMOVE")
    @DeleteMapping("/{fenceId}")
    public Result<Void> delete(@PathVariable long fenceId) {
        fenceService.delete(fenceId);
        return Result.ok();
    }

    @Operation(summary = "围栏列表", description = "全量返回（当前约 6917 条，前端 Canvas 视野裁剪渲染）")
    @GetMapping("/list")
    public Result<List<FenceVO>> list() {
        return Result.ok(fenceService.list());
    }

    /** $geoIntersects 对照（题 7：MongoDB 空间关系查询演示） */
    @Operation(summary = "空间相交查询", description = "$geoIntersects：给定经纬度返回包含该点的围栏")
    @GetMapping("/intersects")
    public Result<List<FenceVO>> intersects(@RequestParam double lng, @RequestParam double lat) {
        return Result.ok(fenceService.intersects(lng, lat));
    }
}
