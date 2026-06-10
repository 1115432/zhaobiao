package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.BidAiChatSession;

/**
 * AI 助手会话 Mapper
 */
public interface BidAiChatSessionMapper
{
    /**
     * 按主键查询有效会话
     */
    BidAiChatSession selectBidAiChatSessionById(Long id);

    /**
     * 按用户+项目查询历史会话，支持标题关键词过滤
     */
    List<BidAiChatSession> selectSessionsByUserAndProject(@Param("userId") Long userId,
            @Param("projectId") Long projectId, @Param("keyword") String keyword);

    /**
     * 新增会话
     */
    int insertBidAiChatSession(BidAiChatSession session);

    /**
     * 更新会话标题、模型、消息数等
     */
    int updateBidAiChatSession(BidAiChatSession session);

    /**
     * 逻辑删除会话
     */
    int deleteBidAiChatSessionById(@Param("id") Long id, @Param("updateUser") Long updateUser);
}
