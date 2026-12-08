package com.bike.monitor.similarity.service;

import com.bike.monitor.similarity.vo.SimilarityVO;

/**
 * 轨迹相似度四指标比对。
 */
public interface SimilarityService {

    SimilarityVO compare(String bikeA, String bikeB, long from, long to, double epsilonM, int limit);
}
