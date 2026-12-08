package com.bike.monitor.nearby.service;

import com.bike.monitor.nearby.vo.NearbyBikeVO;

import java.util.List;

/**
 * 车辆点位检索。
 */
public interface NearbyService {

    /** 附近的车：GEOSEARCH 半径检索，按距离升序 */
    List<NearbyBikeVO> nearby(double lng, double lat, double radiusM, int count);

    /** 视野内点位（BoundingBox）+ 车辆状态 */
    List<NearbyBikeVO> bbox(double minLng, double minLat, double maxLng, double maxLat);
}
