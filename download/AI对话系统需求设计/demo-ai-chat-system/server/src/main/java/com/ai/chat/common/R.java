package com.ai.chat.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应格式R<T>
 * 
 * 所有API接口统一返回此格式，包含code状态码、msg消息、data数据体。
 * 符合项目接口规范：成功返回200，业务校验失败返回400，服务端异常返回500。
 * 分页接口使用R<PageVO<T>>包装。
 *
 * @param <T> 响应数据类型
 */
@Data
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 状态码：200成功，400业务校验失败，500服务端异常 */
    private int code;

    /** 消息描述 */
    private String msg;

    /** 响应数据体 */
    private T data;

    /**
     * 私有构造，通过静态工厂方法创建实例
     */
    private R() {}

    /**
     * 成功响应（无数据）
     */
    public static <T> R<T> ok() {
        R<T> r = new R<>();
        r.code = 200;
        r.msg = "success";
        return r;
    }

    /**
     * 成功响应（带数据）
     * @param data 响应数据
     */
    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.code = 200;
        r.msg = "success";
        r.data = data;
        return r;
    }

    /**
     * 失败响应
     * @param code 错误码
     * @param msg 错误消息
     */
    public static <T> R<T> fail(int code, String msg) {
        R<T> r = new R<>();
        r.code = code;
        r.msg = msg;
        return r;
    }

    /**
     * 业务校验失败（400）
     * @param msg 错误消息
     */
    public static <T> R<T> fail(String msg) {
        return fail(400, msg);
    }
}
