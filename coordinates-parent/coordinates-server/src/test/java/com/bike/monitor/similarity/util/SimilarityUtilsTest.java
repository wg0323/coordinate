package com.bike.monitor.similarity.util;

import com.bike.monitor.trace.vo.TracePointVO;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimilarityUtilsTest {

    private static TracePointVO p(double lng, double lat) {
        return new TracePointVO(0L, lng, lat, 0);
    }

    /** 沿经线向北的轨迹 */
    private static List<TracePointVO> northRoute(double lng, double latStart, double latEnd, int steps) {
        List<TracePointVO> route = new ArrayList<>();
        for (int i = 0; i < steps; i++) {
            route.add(p(lng, latStart + (latEnd - latStart) * i / (steps - 1.0)));
        }
        return route;
    }

    @Test
    void should_identical_trajectory_score_best_when_compare_routes() {
        List<TracePointVO> a = northRoute(116.40, 39.90, 39.92, 50);
        // 完全相同的轨迹
        double dtwSame = SimilarityUtils.dtw(a, a);
        double dtwOther = SimilarityUtils.dtw(a, northRoute(116.42, 39.90, 39.92, 50));
        assertTrue(dtwSame < dtwOther);
        assertTrue(SimilarityUtils.frechet(a, a)
                < SimilarityUtils.frechet(a, northRoute(116.42, 39.90, 39.92, 50)));
    }

    @Test
    void should_high_lcss_when_offset_noise_within_epsilon() {
        List<TracePointVO> a = northRoute(116.40, 39.90, 39.92, 50);
        // 同路线 + 每点 30m 内噪声（纬度 0.00027° ≈ 30m）
        List<TracePointVO> b = new ArrayList<>();
        for (int i = 0; i < a.size(); i++) {
            b.add(p(a.get(i).getLng() + 0.0001, a.get(i).getLat() + 0.0001));
        }
        double lcss = SimilarityUtils.lcss(a, b, 200, 100);
        assertTrue(lcss > 0.9, "lcss=" + lcss);
        // EDR：阈值内全匹配 → 编辑距离 0
        assertEquals(0, SimilarityUtils.edr(a, b, 200));
    }

    @Test
    void should_low_similarity_when_routes_diverge() {
        List<TracePointVO> a = northRoute(116.40, 39.90, 39.92, 50);
        // 垂直方向（向东）的路线
        List<TracePointVO> c = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            c.add(p(116.40 + 0.02 * i / 49.0, 39.90));
        }
        double frechet = SimilarityUtils.frechet(a, c);
        // 两路线中点相距 ~1.7km，Fréchet 应显著大于该值的一半
        assertTrue(frechet > 800, "frechet=" + frechet);
        assertTrue(SimilarityUtils.lcss(a, c, 200, 100) < 0.2);
    }

    @Test
    void should_resample_free_dtw_handle_different_density() {
        // 同一条路线，一条 50 点、一条 100 点（采样密度不同）
        List<TracePointVO> a = northRoute(116.40, 39.90, 39.92, 50);
        List<TracePointVO> b = northRoute(116.40, 39.90, 39.92, 100);
        // DTW 专治采样频率不同：同路线归一化值应接近 0
        double dtw = SimilarityUtils.dtw(a, b);
        assertTrue(dtw < 50, "dtw=" + dtw);
    }
}
