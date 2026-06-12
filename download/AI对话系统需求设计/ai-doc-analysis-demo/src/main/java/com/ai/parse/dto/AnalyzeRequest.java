package com.ai.parse.dto;

import lombok.Data;

/**
 * AI分析请求DTO
 * 请求AI对文档内容进行结构化分析
 */
@Data
public class AnalyzeRequest {

    /** 文档ID */
    private Long docId;

    /** 文档全文内容 */
    private String content;
}
