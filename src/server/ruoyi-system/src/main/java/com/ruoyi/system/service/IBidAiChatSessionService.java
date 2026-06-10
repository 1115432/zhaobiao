package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidAiChatSession;
import com.ruoyi.system.domain.vo.AiChatSessionVO;

/**
 * AI 助手会话业务接口
 */
public interface IBidAiChatSessionService
{
    /**
     * 按主键查询会话，校验用户归属
     */
    BidAiChatSession selectSessionById(Long id, Long userId);

    /**
     * 查询当前用户在某项目下的历史会话
     */
    List<AiChatSessionVO> listSessions(Long userId, Long projectId, String keyword);

    /**
     * 创建新会话
     */
    BidAiChatSession createSession(BidAiChatSession session);

    /**
     * 重命名会话
     */
    int renameSession(Long id, Long userId, String title);

    /**
     * 逻辑删除会话及消息
     */
    int deleteSession(Long id, Long userId);

    /**
     * 更新会话统计信息
     */
    int updateSessionStats(BidAiChatSession session);
}
