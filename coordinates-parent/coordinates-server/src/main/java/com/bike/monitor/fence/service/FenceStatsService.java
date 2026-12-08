package com.bike.monitor.fence.service;

import com.bike.monitor.fence.vo.FenceStatsVO;

import java.util.Set;

/**
 * 围栏装载统计。
 */
public interface FenceStatsService {

    /** 读取最新统计；首次调用（定时任务未跑）同步触发一次 */
    FenceStatsVO latest();

    /** 被任一围栏覆盖的车辆 ID 快照 */
    Set<String> insideFenceIds();
}
