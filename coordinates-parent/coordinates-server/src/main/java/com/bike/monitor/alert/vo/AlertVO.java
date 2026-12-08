package com.bike.monitor.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 围栏告警（bike-fence-alert 归档与 SSE 推送载荷）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "围栏告警")
public class AlertVO {

    @Schema(description = "围栏 ID")
    private Long fenceId;

    @Schema(description = "围栏名称")
    private String fenceName;

    @Schema(description = "车辆 ID")
    private String bikeId;

    @Schema(description = "事件类型：ENTER / EXIT")
    private String event;

    @Schema(description = "事发经度（WGS84）")
    private double lng;

    @Schema(description = "事发纬度（WGS84）")
    private double lat;

    @Schema(description = "事件时间戳（毫秒）")
    private long ts;
}
