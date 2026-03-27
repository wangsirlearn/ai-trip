package com.trip.common.result;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一返回结果封装类
 * 用于API接口的标准返回格式
 * @param <T> 数据类型
 */
@Data
public class Result<T> implements Serializable {
    /** 状态码 200=成功 400=错误 401=未授权 500=服务器错误 */
    private int code;
    /** 返回消息 */
    private String msg;
    /** 返回数据 */
    private T data;

    /**
     * 成功返回（无数据）
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 成功返回（带数据）
     * @param data 返回数据
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("success");
        result.setData(data);
        return result;
    }

    /**
     * 错误返回（自定义状态码和消息）
     * @param code 状态码
     * @param msg 错误消息
     */
    public static <T> Result<T> error(int code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    /**
     * 错误返回（默认500状态码）
     * @param msg 错误消息
     */
    public static <T> Result<T> error(String msg) {
        return error(500, msg);
    }
}