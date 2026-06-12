package com.ai.parse.config;

import com.ai.parse.dto.ApiResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 捕获Controller层抛出的异常，统一转换为ApiResponse格式返回
 * 避免Spring默认返回500 HTML错误页面
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理运行时异常
     * 将RuntimeException转换为ApiResponse错误响应
     * @param e 运行时异常
     * @return 统一错误响应
     */
    @ExceptionHandler(RuntimeException.class)
    public ApiResponse<Void> handleRuntimeException(RuntimeException e) {
        /* 记录异常日志 */
        e.printStackTrace();
        return ApiResponse.error(500, e.getMessage());
    }

    /**
     * 处理所有其他异常
     * 将Exception转换为ApiResponse错误响应
     * @param e 异常
     * @return 统一错误响应
     */
    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception e) {
        /* 记录异常日志 */
        e.printStackTrace();
        return ApiResponse.error(500, "服务器内部错误: " + e.getMessage());
    }
}
