package com.trip.common.exception;

import com.trip.common.constant.Constants;
import lombok.Getter;

/**
 * 业务异常类
 * 用于抛出业务逻辑相关的异常
 * 继承RuntimeException，无需显式捕获
 */
@Getter
public class BusinessException extends RuntimeException {
    /** 错误码 */
    private final int code;

    /**
     * 构造方法（默认错误码500）
     * @param msg 错误消息
     */
    public BusinessException(String msg) {
        super(msg);
        this.code = Constants.CODE_500;
    }

    /**
     * 构造方法（自定义错误码）
     * @param code 错误码
     * @param msg 错误消息
     */
    public BusinessException(int code, String msg) {
        super(msg);
        this.code = code;
    }
}