package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.BidUserMessage;
import org.apache.ibatis.annotations.Param;

/**
 * 用户业务消息 数据层
 * 对应表：bid_user_message
 *
 * @author system
 */
public interface BidUserMessageMapper
{
    /**
     * 写入一条业务消息
     *
     * @param message 消息实体（messageId 由调用方使用雪花算法生成后传入）
     * @return 影响行数
     */
    int insertMessage(BidUserMessage message);

    /**
     * 分页查询消息列表，按 create_time 降序排列
     * PageHelper 在 Service 层调用 startPage() 后自动拦截此 SQL
     *
     * @param userId      目标用户ID，必填
     * @param messageType 消息类型过滤，传 null 时查全部
     * @param isRead      已读状态过滤，传 null 时查全部
     * @return 消息列表
     */
    List<BidUserMessage> selectMessageList(@Param("userId") Long userId,
                                           @Param("messageType") String messageType,
                                           @Param("isRead") Integer isRead);

    /**
     * 标记单条消息已读，同时更新 read_time
     * 包含 userId 校验防止越权修改
     *
     * @param messageId 消息ID
     * @param userId    当前用户ID（越权保护）
     * @return 影响行数；为0说明消息不属于该用户
     */
    /**
     * 按消息ID查询（不含 userId 校验，仅用于 Controller 层判断消息是否存在及归属）
     *
     * @param messageId 消息ID
     * @return 消息实体，不存在时返回 null
     */
    BidUserMessage selectMessageById(@Param("messageId") Long messageId);

    int updateReadStatus(@Param("messageId") Long messageId,
                         @Param("userId") Long userId);

    /**
     * 批量标记当前用户指定类型消息为已读
     *
     * @param userId      目标用户ID
     * @param messageType 消息类型，传 null 时标记该用户全部消息
     * @return 影响行数
     */
    int updateReadStatusBatch(@Param("userId") Long userId,
                              @Param("messageType") String messageType);

    /**
     * 查询当前用户未读消息总数
     *
     * @param userId 目标用户ID
     * @return 未读消息总数
     */
    int selectUnreadCount(@Param("userId") Long userId);

    /**
     * 按消息类型统计当前用户各类型未读数
     * 返回 Map key=messageType, value=未读数
     *
     * @param userId 目标用户ID
     * @return 各类型未读数 Map
     */
    List<Map<String, Object>> selectUnreadCountByType(@Param("userId") Long userId);

    /**
     * 检查今日是否已对指定用户推送过该来源的截止预警消息（防重推送）
     *
     * @param userId   目标用户ID
     * @param sourceId 来源业务ID（项目ID）
     * @return 今日已有记录数；>0 表示已推送过
     */
    int countTodayDeadlineWarning(@Param("userId") Long userId,
                                  @Param("sourceId") Long sourceId);
}
