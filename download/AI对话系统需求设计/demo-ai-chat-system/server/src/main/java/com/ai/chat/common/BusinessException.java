package com.ai.chat.common;

/**
 * 业务异常类
 * 
 * 用于业务校验失败时抛出，由全局异常处理器捕获并映射为400响应。
 * 常见场景：对话不存在、模型标识无效、规则名称重复等。
 * 不用于系统级异常（如空指针、数据库连接失败），那些由全局处理器映射为500。
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 构造业务异常
     * @param message 异常描述信息
     */
    public BusinessException(String message) {
        super(message);
    }
}
