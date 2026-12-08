package com.bike.monitor.common.response;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 统一响应体 {code, msg, data}。
 */
@Data
@AllArgsConstructor
public class Result<T> {

    public static final int CODE_OK = 0;
    public static final int CODE_ERR = 1;

    private int code;
    private String msg;
    private T data;

    public static <T> Result<T> ok(T data) {
        return new Result<>(CODE_OK, "ok", data);
    }

    public static Result<Void> ok() {
        return new Result<>(CODE_OK, "ok", null);
    }

    public static <T> Result<T> error(String msg) {
        return new Result<>(CODE_ERR, msg, null);
    }
}
