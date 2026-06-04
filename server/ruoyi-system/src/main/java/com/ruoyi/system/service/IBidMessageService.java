package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.BidUserMessage;

/**
 * 业务消息服务接口
 * 管理 bid_user_message 的写入与查询，与 sys_notice（系统公告）并行，互不干扰
 *
 * @author system
 */
public interface IBidMessageService
{
    /**
     * 创建一条业务消息
     * 由各业务模块（审批、协同、定时任务）调用写入
     *
     * @param message 消息实体，messageId 由此方法内部生成（雪花算法）
     * @return 影响行数
     */
    int createMessage(BidUserMessage message);

    /**
     * 分页查询当前用户消息列表
     * 调用此方法前需在 Controller 中执行 startPage() 开启分页
     *
     * @param userId      目标用户ID
     * @param messageType 消息类型过滤，传 null 时查全部
     * @param isRead      已读状态过滤，传 null 时查全部
     * @return 消息列表（已分页）
     */
    List<BidUserMessage> listMessages(Long userId, String messageType, Integer isRead);

    /**
     * 标记单条消息已读
     * 内部校验消息所有权，非本人消息返回 false
     *
     * @param messageId 消息ID
     * @param userId    当前用户ID（越权保护）
     * @return true=标记成功；false=消息不存在或不属于该用户
     */
    /**
     * 按消息ID查询（不含 userId 校验）
     * 用于 Controller 层判断消息是否存在及归属
     *
     * @param messageId 消息ID
     * @return 消息实体，不存在时返回 null
     */
    BidUserMessage getMessageById(Long messageId);

    boolean markRead(Long messageId, Long userId);

    /**
     * 按类型批量标记当前用户消息为已读
     *
     * @param userId      目标用户ID
     * @param messageType 消息类型，传 null 时标记该用户全部消息
     * @return 影响行数
     */
    int markReadBatch(Long userId, String messageType);

    /**
     * 获取当前用户各消息类型的未读数统计
     * 返回 Map：key=messageType, value=未读数
     *
     * @param userId 目标用户ID
     * @return 各类型未读消息数 Map
     */
    Map<String, Integer> getUnreadCounts(Long userId);
}
