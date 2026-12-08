package com.bike.monitor.heat.service;

import com.bike.monitor.heat.vo.HeatCellVO;

import java.util.List;

/**
 * 热力图数据（读 Redis heat:{windowStart}，H3AggJob 写入）。
 */
public interface HeatService {

    /** 最新已完成窗口的热力网格（按 count 降序，最多 5000 格） */
    List<HeatCellVO> latest();
}
