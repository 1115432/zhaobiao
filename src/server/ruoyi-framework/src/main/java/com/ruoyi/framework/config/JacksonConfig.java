package com.ruoyi.framework.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Jackson 全局配置
 * 将 Long / long 类型序列化为 String，防止前端 JavaScript Number 精度丢失
 * （JavaScript Number.MAX_SAFE_INTEGER = 2^53-1，雪花/时间戳 ID 均可能超出）
 *
 * @author system
 */
@Configuration
public class JacksonConfig
{
    @Bean
    @Primary
    public ObjectMapper objectMapper()
    {
        ObjectMapper mapper = new ObjectMapper();
        // 注册自定义模块：Long/long 序列化为 String
        SimpleModule module = new SimpleModule();
        module.addSerializer(Long.class, ToStringSerializer.instance);
        module.addSerializer(Long.TYPE, ToStringSerializer.instance);
        mapper.registerModule(module);
        return mapper;
    }
}
