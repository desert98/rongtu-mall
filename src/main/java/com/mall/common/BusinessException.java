package com.mall.common;

/**
 * 业务失败异常，由 GlobalExceptionHandler 转成 code=1（或指定 code）的响应。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(1, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
