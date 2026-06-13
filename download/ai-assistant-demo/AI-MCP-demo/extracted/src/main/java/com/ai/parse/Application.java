package com.ai.parse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI文档分析系统启动类
 * Spring Boot应用入口，端口8300
 * 提供文档上传/解析/AI分析/对话/入库完整业务链路
 */
@SpringBootApplication
public class Application {

    /**
     * 主方法，启动Spring Boot应用
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
