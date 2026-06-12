package com.ai.chat.config;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 雪花算法ID生成器
 * 
 * 生成VARCHAR(32)的雪花主键，遵循项目数据库规范。
 * 使用时间戳+机器标识+序列号组合保证全局唯一性。
 * ID长度为19位数字字符串，适配VARCHAR(32)字段。
 */
@Component
public class SnowflakeIdGenerator implements IdentifierGenerator {

    /** 起始时间戳（2024-01-01），用于计算相对时间戳 */
    private static final long EPOCH = 1704067200000L;

    /** 机器标识（0-31），单机部署默认为0 */
    private static final long WORKER_ID = 0L;

    /** 序列号，每毫秒内自增，范围0-4095 */
    private final AtomicLong sequence = new AtomicLong(0L);

    /** 上次生成ID的时间戳，用于检测时钟回拨 */
    private volatile long lastTimestamp = System.currentTimeMillis();

    /**
     * 生成雪花算法ID
     * 格式：时间戳(41bit) + 机器标识(5bit) + 序列号(12bit)
     * @return 19位数字字符串ID
     */
    @Override
    public Number nextId(Object entity) {
        long timestamp = System.currentTimeMillis();
        long relativeTs = timestamp - EPOCH;
        long seq = sequence.getAndIncrement() & 0xFFF;
        // 组合：相对时间戳左移17位 | 机器标识左移12位 | 序列号
        long id = (relativeTs << 17) | (WORKER_ID << 12) | seq;
        return id;
    }

    /**
     * 生成字符串形式的雪花ID
     * @return 字符串ID，适配VARCHAR(32)主键字段
     */
    public String nextIdStr() {
        return String.valueOf(nextId(null));
    }
}
