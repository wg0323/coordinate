package com.bike.monitor.trace.service;

import com.bike.monitor.trace.vo.TraceVO;

/**
 * 轨迹查询与抽稀对照。
 */
public interface TraceService {

    TraceVO query(String bikeId, long from, long to, double threshold, int limit);
}
