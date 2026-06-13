package com.ai.parse.dao;

import com.ai.parse.entity.DocAnalysisResult;
import java.util.List;

/**
 * 分析结果DAO接口
 * 提供分析结果的CRUD操作
 */
public interface DocAnalysisResultDao {

    /**
     * 批量插入分析结果
     * @param results 分析结果列表
     * @return 影响行数
     */
    int batchInsert(List<DocAnalysisResult> results);

    /**
     * 根据文档ID查询分析结果
     * @param docId 文档ID
     * @return 分析结果列表
     */
    List<DocAnalysisResult> selectByDocId(Long docId);
}
