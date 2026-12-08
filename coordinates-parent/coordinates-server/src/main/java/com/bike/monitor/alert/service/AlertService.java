package com.bike.monitor.alert.service;

import com.bike.monitor.alert.vo.AlertVO;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 告警归档与实时推送。
 */
public interface AlertService {

    /** 消费 bike-fence-alert：归档 MongoDB + SSE 推送 */
    void handleAlert(String message);

    /** 订阅 SSE 告警流 */
    SseEmitter stream();

    /** 历史告警（最新 50 条） */
    List<AlertVO> list();
}
