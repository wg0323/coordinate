package com.bike.monitor.fence.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 围栏创建请求。
 */
@Data
@NoArgsConstructor
@Schema(description = "电子围栏创建请求")
public class FenceCreateDTO {

    @Schema(description = "围栏 ID（可不传，服务端分配）")
    private Long fenceId;
    @Schema(description = "围栏名称")
    private String name;
    /** 多边形顶点 [[lng,lat],...]（不要求闭合） */
    @Schema(description = "多边形顶点 [[lng,lat],...]，至少 3 个，不要求闭合")
    private List<List<Double>> coordinates;
}
