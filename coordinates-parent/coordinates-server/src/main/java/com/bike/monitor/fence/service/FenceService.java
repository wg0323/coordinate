package com.bike.monitor.fence.service;

import com.bike.monitor.fence.dto.FenceCreateDTO;
import com.bike.monitor.fence.vo.FenceVO;

import java.util.List;

/**
 * 围栏 CRUD（MongoDB 2dsphere 落库 + 业务双写 Kafka fence-config 广播给 FenceJob）。
 */
public interface FenceService {

    FenceVO create(FenceCreateDTO dto);

    void delete(long fenceId);

    List<FenceVO> list();

    /** $geoIntersects：返回包含该点的围栏 */
    List<FenceVO> intersects(double lng, double lat);
}
