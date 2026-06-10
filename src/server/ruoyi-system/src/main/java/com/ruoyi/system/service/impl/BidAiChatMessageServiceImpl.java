package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.ruoyi.system.domain.BidAiChatMessage;
import com.ruoyi.system.domain.vo.AiChatMessageVO;
import com.ruoyi.system.domain.vo.AiChatRagRefVO;
import com.ruoyi.system.mapper.BidAiChatMessageMapper;
import com.ruoyi.system.service.IBidAiChatMessageService;
import com.ruoyi.system.service.IBidAiChatSessionService;

/**
 * AI 助手消息服务实现
 */
@Service
public class BidAiChatMessageServiceImpl implements IBidAiChatMessageService
{
    @Autowired
    private BidAiChatMessageMapper messageMapper;

    @Autowired
    private IBidAiChatSessionService sessionService;

    /**
     * 查询会话消息并转换为 VO（含 ragRefs 解析）
     */
    @Override
    public List<AiChatMessageVO> listMessages(Long sessionId, Long userId)
    {
        sessionService.selectSessionById(sessionId, userId);
        List<BidAiChatMessage> rows = messageMapper.selectMessagesBySessionId(sessionId);
        List<AiChatMessageVO> result = new ArrayList<>();
        for (BidAiChatMessage row : rows)
        {
            result.add(toVo(row));
        }
        return result;
    }

    /**
     * 获取最近 N 条消息作为多轮上下文
     */
    @Override
    public List<BidAiChatMessage> listRecentMessages(Long sessionId, int limit)
    {
        return messageMapper.selectRecentMessages(sessionId, limit);
    }

    /**
     * 写入消息
     */
    @Override
    public BidAiChatMessage insertMessage(BidAiChatMessage message)
    {
        messageMapper.insertBidAiChatMessage(message);
        return message;
    }

    /**
     * 计算下一条消息序号
     */
    @Override
    public int nextSeqNo(Long sessionId)
    {
        Integer max = messageMapper.selectMaxSeqNo(sessionId);
        return max == null ? 1 : max + 1;
    }

    /**
     * 实体转 VO，解析 rag_refs JSON
     */
    private AiChatMessageVO toVo(BidAiChatMessage row)
    {
        AiChatMessageVO vo = new AiChatMessageVO();
        vo.setId(row.getId());
        vo.setRole(row.getRole());
        vo.setContent(row.getContent());
        vo.setModelCode(row.getModelCode());
        vo.setSeqNo(row.getSeqNo());
        vo.setCreateTime(row.getCreateTime());
        if (row.getRagRefs() != null && !row.getRagRefs().isEmpty())
        {
            vo.setRagRefs(JSON.parseObject(row.getRagRefs(), new TypeReference<List<AiChatRagRefVO>>() {}));
        }
        return vo;
    }
}
