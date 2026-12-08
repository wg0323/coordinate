package com.bike.monitor.similarity.service.impl;

import com.bike.monitor.client.TdengineClient;
import com.bike.monitor.common.exception.BizException;
import com.bike.monitor.similarity.service.SimilarityService;
import com.bike.monitor.similarity.util.SimilarityUtils;
import com.bike.monitor.similarity.vo.SimilarityVO;
import com.bike.monitor.trace.vo.TracePointVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 轨迹相似度（题 3）：DTW / Fréchet / LCSS / EDR 四指标。
 * 配合模拟器「伴随车辆」场景可演示套牌车（异常伴随）。
 */
@Service
@RequiredArgsConstructor
public class SimilarityServiceImpl implements SimilarityService {

    private final TdengineClient tdengine;

    @Override
    public SimilarityVO compare(String bikeA, String bikeB, long from, long to, double epsilonM, int limit) {
        List<TracePointVO> a = tdengine.queryTrace(bikeA, from, to, limit);
        List<TracePointVO> b = tdengine.queryTrace(bikeB, from, to, limit);
        if (a.isEmpty() || b.isEmpty()) {
            throw new BizException("指定时间窗内某车无轨迹数据");
        }
        return new SimilarityVO(bikeA, bikeB, a.size(), b.size(),
                SimilarityUtils.dtw(a, b),
                SimilarityUtils.frechet(a, b),
                SimilarityUtils.lcss(a, b, epsilonM, Math.max(a.size(), b.size())),
                SimilarityUtils.edr(a, b, epsilonM));
    }
}
