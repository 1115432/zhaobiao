package com.ruoyi.system.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.BidUserMessage;
import com.ruoyi.system.mapper.BidUserMessageMapper;
import com.ruoyi.system.service.IBidMessageService;

/**
 * 业务消息服务实现
 * 依赖：BidUserMessageMapper
 * 与系统公告（sys_notice / ISysNoticeService）并行，互不干扰
 *
 * @author system
 */
@Service
public class BidMessageServiceImpl implements IBidMessageService
{
    @Autowired
    private BidUserMessageMapper messageMapper;

    /**
     * 创建一条业务消息
     * 使用 IdUtils.fastSimpleUUID 生成唯一 messageId（雪花风格），
     * 然后将其 hashCode 作为 Long 类型主键（简化处理）
     * 实际生产环境可替换为分布式 ID 生成器
     *
     * @param message 消息实体
     * @return 影响行数
     */
    @Override
    public int createMessage(BidUserMessage message)
    {
        // 生成唯一主键：使用 System.currentTimeMillis + 随机数组合
        if (message.getMessageId() == null)
        {
            message.setMessageId(generateId());
        }
        // 默认未读状态
        message.setIsRead(0);
        return messageMapper.insertMessage(message);
    }

    /**
     * 分页查询消息列表
     * 调用前需在 Controller 中执行 PageHelper.startPage()
     *
     * @param userId      目标用户ID
     * @param messageType 消息类型过滤
     * @param isRead      已读状态过滤
     * @return 消息列表
     */
    @Override
    public List<BidUserMessage> listMessages(Long userId, String messageType, Integer isRead)
    {
        return messageMapper.selectMessageList(userId, messageType, isRead);
    }

    /**
     * 按消息ID查询（不含 userId 校验）
     * 用于 Controller 层判断消息是否存在及归属
     *
     * @param messageId 消息ID
     * @return 消息实体，不存在时返回 null
     */
    @Override
    public BidUserMessage getMessageById(Long messageId)
    {
        return messageMapper.selectMessageById(messageId);
    }

    /**
     * 标记单条消息已读
     * 通过 userId 校验防止越权标记他人消息
     *
     * @param messageId 消息ID
     * @param userId    当前用户ID
     * @return true=标记成功；false=消息不属于该用户或已是已读状态
     */
    @Override
    public boolean markRead(Long messageId, Long userId)
    {
        // updateReadStatus 内含 userId 校验，影响行数为0说明越权或已读
        int rows = messageMapper.updateReadStatus(messageId, userId);
        return rows > 0;
    }

    /**
     * 批量标记当前用户指定类型消息为已读
     * messageType 为 null 时标记该用户全部未读消息
     *
     * @param userId      目标用户ID
     * @param messageType 消息类型
     * @return 影响行数
     */
    @Override
    public int markReadBatch(Long userId, String messageType)
    {
        return messageMapper.updateReadStatusBatch(userId, messageType);
    }

    /**
     * 获取各消息类型未读数统计
     * 将 Mapper 返回的 List<Map<String,Object>> 转换为 Map<String,Integer>
     * key=messageType, value=未读数
     *
     * @param userId 目标用户ID
     * @return 各类型未读数 Map
     */
    @Override
    public Map<String, Integer> getUnreadCounts(Long userId)
    {
        List<Map<String, Object>> rawList = messageMapper.selectUnreadCountByType(userId);
        Map<String, Integer> result = new HashMap<>();

        // 预置所有类型默认值为0，确保前端 Tab 角标始终有数据
        result.put("approval",        0);
        result.put("approval_result", 0);
        result.put("deadline",        0);
        result.put("collab",          0);
        result.put("system",          0);

        // 将数据库统计结果覆盖到 result Map
        for (Map<String, Object> row : rawList)
        {
            String type  = (String) row.get("messageType");
            Object count = row.get("unreadCount");
            if (type != null && count != null)
            {
                result.put(type, ((Number) count).intValue());
            }
        }
        return result;
    }

    // ============================================================
    // 私有方法
    // ============================================================

    /**
     * 生成唯一 Long 类型主键
     * 使用当前时间戳高位 + 随机低位组合，兼容 MySQL bigint 主键
     *
     * @return 唯一 Long ID
     */
    private Long generateId()
    {
        // 高16位：当前秒级时间戳（相对于2020-01-01）
        long epochBase = 1577836800L; // 2020-01-01 00:00:00 UTC
        long timePart  = (System.currentTimeMillis() / 1000 - epochBase) << 16;
        // 低16位：随机数，防止同一秒内冲突
        long randPart  = (long) (Math.random() * 65536);
        return timePart | randPart;
    }
}
