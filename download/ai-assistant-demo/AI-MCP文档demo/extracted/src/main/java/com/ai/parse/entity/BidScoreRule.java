package com.ai.parse.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 商务评分细则实体类
 * 对应数据库表 bid_score_rule
 * 存储商务评分因素、评分内容、分值，并关联资质/人员/业绩要求编号
 * 每条标注来源章节、页码、原文片段，支持溯源核查
 */
@Data
public class BidScoreRule {

    /** 评分项ID，自增主键 */
    private Long id;

    /** 项目ID，外键关联bid_project */
    private Long projectId;

    /** 所属包名称（不分包则为"不分包"） */
    private String packageName;

    /** 评分项编号（如S001、S002） */
    private String scoreNo;

    /** 评分因素 */
    private String scoreFactor;

    /** 评分内容 */
    private String scoreContent;

    /** 分值 */
    private Integer scoreValue;

    /** 关联资质要求编号（对应bid_biz_requirement.req_no） */
    private String relBizNo;

    /** 关联人员要求编号（对应bid_biz_requirement.req_no） */
    private String relPersonNo;

    /** 关联业绩要求编号（对应bid_biz_requirement.req_no） */
    private String relPerfNo;

    /** 来源章节 */
    private String sourceChapter;

    /** 来源页码 */
    private String sourcePage;

    /** 原文片段 */
    private String originText;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
