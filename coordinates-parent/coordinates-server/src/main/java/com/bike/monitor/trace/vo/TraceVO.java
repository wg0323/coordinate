package com.bike.monitor.trace.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 轨迹查询结果：原始轨迹与两种 DP 抽稀结果对照。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "轨迹查询与抽稀对照结果")
public class TraceVO {

    @Schema(description = "车辆 ID")
    private String bikeId;

    @Schema(description = "原始轨迹点数")
    private int rawCount;

    @Schema(description = "自实现 DP 抽稀后点数")
    private int simplifiedCount;

    @Schema(description = "JTS DP 抽稀后点数")
    private int jtsSimplifiedCount;

    @Schema(description = "原始轨迹点")
    private List<TracePointVO> raw;

    @Schema(description = "自实现 DP 抽稀后的轨迹点")
    private List<TracePointVO> simplified;
}
