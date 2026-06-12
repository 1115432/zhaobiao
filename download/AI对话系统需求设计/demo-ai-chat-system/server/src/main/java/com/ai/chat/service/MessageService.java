package com.ai.chat.service;

import com.ai.chat.common.PageVO;
import com.ai.chat.dto.MessageQueryDTO;
import com.ai.chat.entity.AiMessage;
import com.ai.chat.vo.MessageVO;

import java.util.List;

/**
 * 消息服务接口
 * 
 * 提供消息管理的核心业务方法，包括：
 * - 保存消息
 * - 分页查询对话消息
 * - 加载对话上下文（供LLM调用使用）
 */
public interface MessageService {

    /**
     * 保存消息到ai_message表
     * @param message 消息实体
     */
    void saveMessage(AiMessage message);

    /**
     * 分页查询对话消息
     * 按chat_id匹配，按create_time正序排列
     * @param dto 查询请求
     * @return 分页消息列表
     */
    PageVO<MessageVO> getMessagePage(MessageQueryDTO dto);

    /**
     * 加载指定对话全部历史消息
     * 按时间正序排列，供LLM调用使用
     * @param chatId 对话ID
     * @return 历史消息列表
     */
    List<AiMessage> loadContext(String chatId);

    /**
     * 删除单条消息
     * @param id 消息ID
     */
    void deleteMessage(String id);
}
