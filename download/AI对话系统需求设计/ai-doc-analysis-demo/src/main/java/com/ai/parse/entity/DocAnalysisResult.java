package com.ai.parse.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 分析结果实体类
 * 对应数据库表 doc_analysis_result
 * 存储AI对文档分析后提取的关键信息
 */
@Data
public class DocAnalysisResult {

    /** 结果ID，自增主键 */
    private Long id;

    /** 文档ID，外键关联doc_info */
    private Long docId;

    /** 信息类别（如：项目名称、预算金额等） */
    private String category;

    /** 提取内容 */
    private String content;

    /** 置信度（高/中/低） */
    private String confidence;

    /** 提取时间 */
    private LocalDateTime createdAt;
}
