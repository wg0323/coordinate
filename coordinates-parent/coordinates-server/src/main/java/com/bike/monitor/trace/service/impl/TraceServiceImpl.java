package com.bike.monitor.trace.service.impl;

import com.bike.monitor.client.TdengineClient;
import com.bike.monitor.trace.service.TraceService;
import com.bike.monitor.trace.util.TraceSimplifyUtils;
import com.bike.monitor.trace.vo.TracePointVO;
import com.bike.monitor.trace.vo.TraceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 轨迹查询 + DP 抽稀（题 2）：同一条轨迹按阈值抽稀前后点数对比。
 */
@Service
@RequiredArgsConstructor
public class TraceServiceImpl implements TraceService {

    private final TdengineClient tdengine;

    @Override
    public TraceVO query(String bikeId, long from, long to, double threshold, int limit) {
        List<TracePointVO> raw = tdengine.queryTrace(bikeId, from, to, limit);
        List<TracePointVO> self = TraceSimplifyUtils.douglasPeucker(raw, threshold);
        List<TracePointVO> jts = TraceSimplifyUtils.jtsDouglasPeucker(raw, threshold);
        return new TraceVO(bikeId, raw.size(), self.size(), jts.size(), raw, self);
    }
}
