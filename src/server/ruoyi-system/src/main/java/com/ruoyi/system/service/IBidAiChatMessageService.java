package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidAiChatMessage;
import com.ruoyi.system.domain.vo.AiChatMessageVO;

/**
 * AI 助手消息业务接口
 */
public interface IBidAiChatMessageService
{
    /**
     * 查询会话全部消息
     */
    List<AiChatMessageVO> listMessages(Long sessionId, Long userId);

    /**
     * 查询最近 N 条消息供多轮上下文
     */
    List<BidAiChatMessage> listRecentMessages(Long sessionId, int limit);

    /**
     * 写入一条消息并返回序号
     */
    BidAiChatMessage insertMessage(BidAiChatMessage message);

    /**
     * 获取下一条消息序号
     */
    int nextSeqNo(Long sessionId);
}
