package com.bike.monitor.similarity.controller;

import com.bike.monitor.common.response.Result;
import com.bike.monitor.similarity.service.SimilarityService;
import com.bike.monitor.similarity.vo.SimilarityVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 轨迹相似度（题 3）：DTW / Fréchet / LCSS / EDR 四指标。
 * 配合模拟器「伴随车辆」场景可演示套牌车（异常伴随）。
 */
@RestController
@RequestMapping("/api/similarity")
@RequiredArgsConstructor
@Tag(name = "轨迹相似度")
public class SimilarityController {

    private final SimilarityService similarityService;

    @Operation(summary = "轨迹相似度四指标", description = "DTW / Fréchet / LCSS / EDR（题 3），配合伴随车辆场景演示套牌车")
    @GetMapping
    public Result<SimilarityVO> similarity(@RequestParam String bikeA, @RequestParam String bikeB,
                                           @RequestParam long from, @RequestParam long to,
                                           @RequestParam(defaultValue = "200") double epsilonM,
                                           @RequestParam(defaultValue = "1000") int limit) {
        return Result.ok(similarityService.compare(bikeA, bikeB, from, to, epsilonM, limit));
    }
}
