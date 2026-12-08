package com.bike.monitor.fence.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 围栏查询响应。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "电子围栏")
public class FenceVO {

    @Schema(description = "围栏 ID")
    private Long fenceId;

    @Schema(description = "围栏名称")
    private String name;

    /** 多边形顶点 [[lng,lat],...]（不要求闭合） */
    @Schema(description = "多边形顶点 [[lng,lat],...]")
    private List<List<Double>> coordinates;
}
