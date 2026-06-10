package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.BidAiChatSession;
import com.ruoyi.system.domain.vo.AiChatSessionVO;
import com.ruoyi.system.mapper.BidAiChatMessageMapper;
import com.ruoyi.system.mapper.BidAiChatSessionMapper;
import com.ruoyi.system.service.IBidAiChatSessionService;

/**
 * AI 助手会话服务实现
 * 提供按用户隔离的 CRUD 与逻辑删除
 */
@Service
public class BidAiChatSessionServiceImpl implements IBidAiChatSessionService
{
    @Autowired
    private BidAiChatSessionMapper sessionMapper;

    @Autowired
    private BidAiChatMessageMapper messageMapper;

    /**
     * 按主键查询并校验用户归属（BR-005）
     */
    @Override
    public BidAiChatSession selectSessionById(Long id, Long userId)
    {
        BidAiChatSession session = sessionMapper.selectBidAiChatSessionById(id);
        if (session == null)
        {
            throw new ServiceException("会话不存在或已删除");
        }
        if (!userId.equals(session.getUserId()))
        {
            throw new ServiceException("无权访问该会话");
        }
        return session;
    }

    /**
     * 查询历史会话列表，支持标题关键词搜索
     */
    @Override
    public List<AiChatSessionVO> listSessions(Long userId, Long projectId, String keyword)
    {
        List<BidAiChatSession> rows = sessionMapper.selectSessionsByUserAndProject(userId, projectId, keyword);
        List<AiChatSessionVO> result = new ArrayList<>();
        for (BidAiChatSession row : rows)
        {
            AiChatSessionVO vo = new AiChatSessionVO();
            vo.setId(row.getId());
            vo.setTitle(row.getTitle());
            vo.setModelCode(row.getModelCode());
            vo.setContextMode(row.getContextMode());
            vo.setMessageCount(row.getMessageCount());
            vo.setUpdateTime(row.getUpdateTime());
            result.add(vo);
        }
        return result;
    }

    /**
     * 插入新会话记录
     */
    @Override
    public BidAiChatSession createSession(BidAiChatSession session)
    {
        sessionMapper.insertBidAiChatSession(session);
        return session;
    }

    /**
     * 重命名会话标题
     */
    @Override
    public int renameSession(Long id, Long userId, String title)
    {
        selectSessionById(id, userId);
        BidAiChatSession update = new BidAiChatSession();
        update.setId(id);
        update.setTitle(title);
        update.setUpdateUser(userId);
        return sessionMapper.updateBidAiChatSession(update);
    }

    /**
     * 逻辑删除会话及其全部消息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteSession(Long id, Long userId)
    {
        selectSessionById(id, userId);
        messageMapper.deleteMessagesBySessionId(id);
        return sessionMapper.deleteBidAiChatSessionById(id, userId);
    }

    /**
     * 更新消息数、标题、模型等统计字段
     */
    @Override
    public int updateSessionStats(BidAiChatSession session)
    {
        return sessionMapper.updateBidAiChatSession(session);
    }
}
