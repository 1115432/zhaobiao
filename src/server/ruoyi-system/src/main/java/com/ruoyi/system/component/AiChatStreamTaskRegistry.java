package com.ruoyi.system.component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * 流式任务注册表
 * 内存管理 SSE 任务句柄，支持 stop 接口查找与清理
 */
@Component
public class AiChatStreamTaskRegistry
{
    /** taskId -> 任务句柄 */
    private final Map<String, AiChatStreamTask> tasks = new ConcurrentHashMap<>();

    /**
     * 注册新任务
     */
    public void register(AiChatStreamTask task)
    {
        tasks.put(task.getTaskId(), task);
    }

    /**
     * 按 taskId 查找任务
     */
    public AiChatStreamTask get(String taskId)
    {
        return tasks.get(taskId);
    }

    /**
     * 移除并清理任务
     */
    public void remove(String taskId)
    {
        tasks.remove(taskId);
    }
}
