package com.ai.chat.service.impl;

import com.ai.chat.common.PageVO;
import com.ai.chat.dto.MessageQueryDTO;
import com.ai.chat.entity.AiMessage;
import com.ai.chat.mapper.MessageMapper;
import com.ai.chat.service.MessageService;
import com.ai.chat.vo.MessageVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 消息服务实现类
 * 
 * 实现消息管理的全部业务逻辑，包括保存消息、分页查询、加载上下文。
 * 消息按创建时间正序排列，保证对话上下文的时序正确性。
 */
@Service
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;

    /**
     * 构造注入
     */
    public MessageServiceImpl(MessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    /**
     * 保存消息到ai_message表
     * @param message 消息实体
     */
    @Override
    public void saveMessage(AiMessage message) {
        messageMapper.insert(message);
    }

    /**
     * 分页查询对话消息
     * 按chat_id匹配，按create_time正序排列
     * @param dto 查询请求
     * @return 分页消息列表
     */
    @Override
    public PageVO<MessageVO> getMessagePage(MessageQueryDTO dto) {
        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessage::getChatId, dto.getChatId());
        wrapper.orderByAsc(AiMessage::getCreateTime);

        Page<AiMessage> page = messageMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);

        List<MessageVO> voList = page.getRecords().stream()
                .filter(msg -> !"tool".equals(msg.getRole())
                        && !("assistant".equals(msg.getRole()) && msg.getToolCalls() != null && !msg.getToolCalls().isBlank() && !"[]".equals(msg.getToolCalls())))
                .map(msg -> {
            MessageVO vo = new MessageVO();
            BeanUtils.copyProperties(msg, vo);
            return vo;
        }).collect(Collectors.toList());

        return new PageVO<>(voList, page.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    /**
     * 加载指定对话全部历史消息
     * 按时间正序排列，供LLM调用使用
     * @param chatId 对话ID
     * @return 历史消息列表
     */
    @Override
    public List<AiMessage> loadContext(String chatId) {
        return messageMapper.selectByChatId(chatId);
    }

    /**
     * 删除单条消息 - 物理删除
     * @param id 消息ID
     */
    @Override
    public void deleteMessage(String id) {
        AiMessage msg = messageMapper.selectById(id);
        if (msg == null) {
            throw new com.ai.chat.common.BusinessException("消息不存在");
        }
        messageMapper.deleteById(id);
    }
}
