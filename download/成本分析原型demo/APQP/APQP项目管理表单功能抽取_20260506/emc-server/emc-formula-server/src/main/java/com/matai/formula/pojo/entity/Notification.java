package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 消息通知实体
 * 映射 emc_notification 表
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_notification")
@Accessors(chain = true)
public class Notification extends BaseEntity {

    /**
     * 接收用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 消息类型：task-任务，warn-预警，info-通知，duty-值日
     */
    @TableField("type")
    private String type;

    /**
     * 消息标题
     */
    @TableField("title")
    private String title;

    /**
     * 消息内容
     */
    @TableField("content")
    private String content;

    /**
     * 是否已读：0-未读，1-已读
     */
    @TableField("is_read")
    private Integer isRead;

    /**
     * 关联业务ID
     */
    @TableField("related_id")
    private Long relatedId;

    /**
     * 关联业务类型：process_task/test_task/apqp_project
     */
    @TableField("related_type")
    private String relatedType;
}
