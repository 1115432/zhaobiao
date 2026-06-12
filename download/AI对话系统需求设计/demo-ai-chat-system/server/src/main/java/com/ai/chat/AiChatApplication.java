package com.ai.chat;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI对话系统 - Spring Boot启动类
 * 
 * 启动入口，扫描Mapper接口，提供AI对话系统全部后端服务。
 * 包含多模型对话、消息管理、MCP管理、Skill管理、Rule管理五大模块。
 */
@SpringBootApplication
@MapperScan("com.ai.chat.mapper")
public class AiChatApplication {

    /**
     * 主启动方法
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(AiChatApplication.class, args);
    }
}
