package com.ai.parse.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 招标基础关键信息实体类
 * 对应数据库表 bid_basic_info
 * 存储从AI对话中提取的招标基础关键信息，含来源溯源字段
 */
@Data
public class BidBasicInfo {

    /** 基础信息ID，自增主键 */
    private Long id;

    /** 项目ID，外键关联bid_project */
    private Long projectId;

    /** 项目名称 */
    private String projectName;

    /** 采购人 */
    private String purchaser;

    /** 采购代理机构 */
    private String agent;

    /** 报名时间 */
    private String signupTime;

    /** 开标时间 */
    private String openTime;

    /** 预算金额 */
    private String budget;

    /** 合同期限 */
    private String period;

    /** 付款方式 */
    private String payMethod;

    /** 项目概况 */
    private String projectScope;

    /** 来源-项目名称（原文章节/页码标注） */
    private String sourceProjectName;

    /** 来源-预算金额（原文章节/页码标注） */
    private String sourceBudget;

    /** 来源-付款方式（原文章节/页码标注） */
    private String sourcePayMethod;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
