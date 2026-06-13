package com.ai.parse.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 实质性条款实体类
 * 对应数据库表 bid_essential_clause
 * 存储招标文件中提取的实质性响应条款、否决性条款、硬性约束条款
 * 每条标注来源章节、页码、原文片段，支持溯源核查
 */
@Data
public class BidEssentialClause {

    /** 条款ID，自增主键 */
    private Long id;

    /** 项目ID，外键关联bid_project */
    private Long projectId;

    /** 所属包名称（不分包则为"不分包"） */
    private String packageName;

    /** 条款编号（如E001、E002） */
    private String clauseNo;

    /** 条款类型（否决性/硬性约束/实质性响应） */
    private String clauseType;

    /** 条款内容 */
    private String clauseContent;

    /** 响应要求 */
    private String requireContent;

    /** 来源章节 */
    private String sourceChapter;

    /** 来源页码 */
    private String sourcePage;

    /** 原文片段 */
    private String originText;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
