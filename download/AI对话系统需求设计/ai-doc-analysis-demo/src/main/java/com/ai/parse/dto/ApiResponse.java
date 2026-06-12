package com.ai.parse.dto;

import lombok.Data;

/**
 * 通用API响应封装
 * 统一响应格式，包含状态码、消息和数据
 */
@Data
public class ApiResponse<T> {

    /** 状态码 */
    private int code;

    /** 消息 */
    private String message;

    /** 数据 */
    private T data;

    /**
     * 成功响应
     * @param data 响应数据
     * @return 成功的ApiResponse
     */
    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage("success");
        response.setData(data);
        return response;
    }

    /**
     * 成功响应（带消息）
     * @param message 消息
     * @param data 响应数据
     * @return 成功的ApiResponse
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    /**
     * 失败响应
     * @param code 错误码
     * @param message 错误消息
     * @return 失败的ApiResponse
     */
    public static <T> ApiResponse<T> error(int code, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(code);
        response.setMessage(message);
        response.setData(null);
        return response;
    }
}
