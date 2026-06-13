package com.matai.formula.pojo.vo;

import lombok.Data;

/**
 * 消息通知视图对象
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Data
public class NotificationVo {

    /**
     * 消息ID
     */
    private Long id;

    /**
     * 消息类型：task/warn/info/duty
     */
    private String type;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 是否未读
     */
    private Boolean unread;

    /**
     * 相对时间（如：10分钟前）
     */
    private String time;

    /**
     * 关联业务ID
     */
    private Long relatedId;

    /**
     * 关联业务类型
     */
    private String relatedType;
}
