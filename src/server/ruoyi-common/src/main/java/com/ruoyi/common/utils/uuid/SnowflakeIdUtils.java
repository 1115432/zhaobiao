package com.ruoyi.common.utils.uuid;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 雪花算法ID生成工具类
 *
 * 生成18位Long型唯一ID，结构：
 * 1位符号位 + 41位时间戳 + 10位机器标识 + 12位序列号
 *
 * @author system
 */
public class SnowflakeIdUtils
{
    /** 起始时间戳 (2024-01-01) */
    private static final long START_TIMESTAMP = 1704067200000L;

    /** 机器标识（0-1023） */
    private static final long MACHINE_ID = 1L;

    /** 每毫秒序列号（0-4095） */
    private static final AtomicLong sequence = new AtomicLong(0);

    /** 上次生成ID的时间戳 */
    private static volatile long lastTimestamp = System.currentTimeMillis();

    /**
     * 生成雪花ID
     *
     * @return 18位Long型唯一ID
     */
    public static synchronized long nextId()
    {
        long currentTimestamp = System.currentTimeMillis();

        // 同一毫秒内递增序列号
        if (currentTimestamp == lastTimestamp)
        {
            long seq = sequence.incrementAndGet() & 0xFFF;
            if (seq == 0)
            {
                // 序列号溢出，等待下一毫秒
                currentTimestamp = waitNextMillis(currentTimestamp);
            }
        }
        else
        {
            sequence.set(0);
        }

        lastTimestamp = currentTimestamp;

        // 组装ID: 时间戳部分 | 机器标识部分 | 序列号部分
        return ((currentTimestamp - START_TIMESTAMP) << 22)
                | (MACHINE_ID << 12)
                | (sequence.get() & 0xFFF);
    }

    /**
     * 等待下一毫秒
     */
    private static long waitNextMillis(long currentTimestamp)
    {
        while (currentTimestamp <= lastTimestamp)
        {
            currentTimestamp = System.currentTimeMillis();
        }
        return currentTimestamp;
    }
}
