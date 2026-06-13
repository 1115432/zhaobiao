package com.ai.parse.dto;

import lombok.Data;
import java.util.List;

/**
 * AI分析响应DTO
 * 返回文档摘要和提取的关键信息列表
 */
@Data
public class AnalyzeResponse {

    /** 文档摘要 */
    private String summary;

    /** 关键信息列表 */
    private List<KeyInfo> keyInfo;

    /**
     * 关键信息条目
     * 包含类别、内容和置信度
     */
    @Data
    public static class KeyInfo {

        /** 序号 */
        private Integer id;

        /** 信息类别 */
        private String category;

        /** 提取内容 */
        private String value;

        /** 置信度（高/中/低） */
        private String confidence;

        /** 来源章节名称 */
        private String source;

        /** 来源页码（如：P23） */
        private String page;
    }
}
