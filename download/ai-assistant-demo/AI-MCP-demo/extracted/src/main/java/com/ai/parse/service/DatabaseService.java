package com.ai.parse.service;

import com.ai.parse.dto.ExtractBusinessRequest;
import com.ai.parse.dto.ExtractBusinessResponse;
import com.ai.parse.dto.OutputDbRequest;
import com.ai.parse.dto.SaveChatRequest;

/**
 * 数据库服务接口
 * 提供分析结果入库、对话记录保存和业务信息提取入库功能
 */
public interface DatabaseService {

    /**
     * 保存分析结果到数据库
     * 将AI提取的关键信息批量写入doc_analysis_result表
     * @param request 入库请求（包含docId和results列表）
     * @return 写入条数
     */
    int saveAnalysisResults(OutputDbRequest request);

    /**
     * 保存对话记录到数据库
     * 将对话历史批量写入chat_history表
     * @param request 保存请求（包含sessionId和messages列表）
     * @return 写入条数
     */
    int saveChatHistory(SaveChatRequest request);

    /**
     * 提取业务信息并入库
     * 通过LLM分析对话内容，提取投标业务信息，按项目/包结构化入库
     * @param request 提取请求（包含docId和messages列表）
     * @return 提取入库结果（包含projectId和packageCount）
     */
    ExtractBusinessResponse extractAndSaveBusiness(ExtractBusinessRequest request);

    /**
     * 分页查询项目列表（含包信息和4表数据）
     * @param page 页码（从1开始）
     * @param size 每页条数
     * @return 分页结果（含total/page/size/projects）
     */
    java.util.Map<String, Object> getProjectList(int page, int size);

    /**
     * 查询项目4表详情
     * 按projectId查询bid_basic_info、bid_essential_clause、bid_biz_requirement、bid_score_rule
     * @param projectId 项目ID
     * @return 4表详情数据（含basicInfo/clauses/bizRequirements/scoreRules）
     */
    java.util.Map<String, Object> getProjectDetail(Long projectId);
}
