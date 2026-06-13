package com.ai.parse.dto;

import lombok.Data;
import java.util.List;

/**
 * 分析结果入库请求DTO
 * 将AI提取的关键信息写入数据库
 */
@Data
public class OutputDbRequest {

    /** 文档ID */
    private Long docId;

    /** 分析结果列表 */
    private List<ResultItem> results;

    /**
     * 单条分析结果
     */
    @Data
    public static class ResultItem {

        /** 信息类别 */
        private String category;

        /** 提取内容 */
        private String content;

        /** 置信度（高/中/低） */
        private String confidence;
    }
}
