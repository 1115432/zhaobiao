package com.ai.parse.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 商务资质要求实体类
 * 对应数据库表 bid_biz_requirement
 * 存储企业资质、人员资质、业绩、财务、商务限制等商务要求
 * 每条标注来源章节、页码、原文片段，并关联评分项编号
 */
@Data
public class BidBizRequirement {

    /** 要求ID，自增主键 */
    private Long id;

    /** 项目ID，外键关联bid_project */
    private Long projectId;

    /** 所属包名称（不分包则为"不分包"） */
    private String packageName;

    /** 要求编号（如B001、B002） */
    private String reqNo;

    /** 要求类别（企业资质/人员资质/业绩/财务/商务限制） */
    private String reqCategory;

    /** 具体要求内容 */
    private String reqContent;

    /** 资质等级 */
    private String levelDesc;

    /** 关联评分项编号（对应bid_score_rule.score_no） */
    private String relScoreNo;

    /** 来源章节 */
    private String sourceChapter;

    /** 来源页码 */
    private String sourcePage;

    /** 原文片段 */
    private String originText;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
