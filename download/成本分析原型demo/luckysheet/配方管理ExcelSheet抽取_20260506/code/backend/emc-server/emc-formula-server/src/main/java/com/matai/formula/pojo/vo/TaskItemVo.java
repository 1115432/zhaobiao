package com.matai.formula.pojo.vo;

import lombok.Data;

/**
 * 任务项视图对象
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Data
public class TaskItemVo {

    /**
     * 任务ID
     */
    private Long id;

    /**
     * 任务名称
     */
    private String name;

    /**
     * 任务分类：formula/production/test/apqp
     */
    private String category;

    /**
     * 关联项目/订单
     */
    private String project;

    /**
     * 截止日期
     */
    private String deadline;

    /**
     * 状态：pending/progress/review/overdue/done
     */
    private String status;

    /**
     * 状态中文描述
     */
    private String statusText;

    /**
     * 优先级：high/medium/low/normal
     */
    private String priority;
}
