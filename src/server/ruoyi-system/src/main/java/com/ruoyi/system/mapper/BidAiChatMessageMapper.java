package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.BidAiChatMessage;

/**
 * AI 助手消息 Mapper
 */
public interface BidAiChatMessageMapper
{
    /**
     * 查询会话全部有效消息，按序号升序
     */
    List<BidAiChatMessage> selectMessagesBySessionId(Long sessionId);

    /**
     * 查询会话最近 N 条消息
     */
    List<BidAiChatMessage> selectRecentMessages(@Param("sessionId") Long sessionId,
            @Param("limit") int limit);

    /**
     * 获取会话内下一条消息序号
     */
    Integer selectMaxSeqNo(Long sessionId);

    /**
     * 新增消息
     */
    int insertBidAiChatMessage(BidAiChatMessage message);

    /**
     * 逻辑删除会话下全部消息
     */
    int deleteMessagesBySessionId(Long sessionId);
}
