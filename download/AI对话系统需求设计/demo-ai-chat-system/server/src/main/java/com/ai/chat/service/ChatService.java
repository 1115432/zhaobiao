package com.ai.chat.service;

import com.ai.chat.common.PageVO;
import com.ai.chat.dto.ChatQueryDTO;
import com.ai.chat.dto.ChatSendDTO;
import com.ai.chat.entity.AiMessage;
import com.ai.chat.vo.ChatVO;

import java.util.List;

/**
 * 对话服务接口
 * 
 * 提供对话管理的核心业务方法，包括：
 * - 创建新对话
 * - 发送消息并获取AI回复（含MCP工具调用循环）
 * - 分页查询对话列表
 * - 重命名对话
 * - 删除对话
 * - 切换对话模型
 */
public interface ChatService {

    /**
     * 创建新对话
     * 默认使用deepseek模型，对话名称为"新对话"
     * @return 新创建的对话VO
     */
    ChatVO createChat();

    /**
     * 发送消息并获取AI回复
     * 核心业务方法，包含MCP工具调用循环处理
     * @param dto 发送消息请求
     * @return 消息增量列表（含AI回复和工具调用中间结果）
     */
    List<AiMessage> sendMsg(ChatSendDTO dto);

    /**
     * 分页查询对话列表
     * 支持按模型标识筛选和按名称搜索
     * @param dto 查询请求
     * @return 分页对话列表
     */
    PageVO<ChatVO> getChatPage(ChatQueryDTO dto);

    /**
     * 重命名对话
     * @param id 对话ID
     * @param name 新名称
     */
    void renameChat(String id, String name);

    /**
     * 删除对话（逻辑删除）
     * @param id 对话ID
     */
    void deleteChat(String id);

    /**
     * 切换对话模型
     * 历史消息保持不变，后续消息使用新模型
     * @param id 对话ID
     * @param modelKey 新模型标识
     */
    void switchModel(String id, String modelKey);
}
