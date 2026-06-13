package com.ai.parse.dao;

import com.ai.parse.entity.ChatHistory;
import java.util.List;

/**
 * 对话历史DAO接口
 * 提供对话历史的CRUD操作
 */
public interface ChatHistoryDao {

    /**
     * 批量插入对话记录
     * @param histories 对话历史列表
     * @return 影响行数
     */
    int batchInsert(List<ChatHistory> histories);

    /**
     * 根据会话ID查询对话历史
     * @param sessionId 会话ID
     * @return 对话历史列表
     */
    List<ChatHistory> selectBySessionId(String sessionId);
}
