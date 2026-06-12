package com.ai.chat.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 
 * 捕获所有Controller层抛出的异常，统一转换为R格式响应。
 * BusinessException映射为400（业务校验失败），
 * 其他异常映射为500（服务端内部异常），并记录错误日志。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     * 业务校验失败时返回400状态码和具体错误信息
     * @param e 业务异常
     * @return 统一响应R，code=400
     */
    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return R.fail(400, e.getMessage());
    }

    /**
     * 处理其他未捕获异常
     * 系统级异常返回500状态码，不暴露内部错误细节
     * @param e 异常
     * @return 统一响应R，code=500
     */
    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return R.fail(500, "服务端内部异常");
    }
}
