package com.ruoyi.system.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.BidCheckReport;
import com.ruoyi.system.domain.BidGenerateTask;
import com.ruoyi.system.domain.BidParseResult;
import com.ruoyi.system.domain.BidTemplate;
import com.ruoyi.system.domain.dto.AiBidDecisionRequest;
import com.ruoyi.system.domain.dto.AiCheckRequest;
import com.ruoyi.system.domain.dto.AiGenerateRequest;
import com.ruoyi.system.domain.dto.AiParseRequest;

/**
 * AI 智能助手编排服务接口
 * 封装 RAG 检索、外部 AI 调用、结构化落库与状态流转
 */
public interface IAiAssistantOrchestratorService
{
    /**
     * 执行招标文件 AI 解析
     */
    BidParseResult executeParse(AiParseRequest request);

    /**
     * 执行投标文件 AI 生成
     */
    BidGenerateTask executeGenerate(AiGenerateRequest request);

    /**
     * 执行文件智能检查
     */
    BidCheckReport executeCheck(AiCheckRequest request);

    /**
     * 提交参标决策并回写项目状态
     */
    void submitBidDecision(AiBidDecisionRequest request);

    /**
     * 按解析结果推荐模板
     */
    List<BidTemplate> recommendTemplate(Long parseResultId);

    /**
     * 导出偏离表内容
     */
    String exportDeviation(Long generateTaskId, String format);

    /**
     * 导出检查报告内容
     */
    String exportCheckReport(Long checkReportId, String format);

    /**
     * 提交检查报告至协同审批
     */
    Map<String, Object> submitCheckApproval(Long checkReportId, Long operatorId, String operatorName);

    /**
     * 标记检查问题为已修复，更新合规项状态并重新计算报告问题计数
     */
    void ackCheckIssue(Long checkReportId, String itemName, String severity, Long operatorId);
}
