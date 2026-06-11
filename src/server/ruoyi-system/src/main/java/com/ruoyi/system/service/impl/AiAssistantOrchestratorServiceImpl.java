package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.SnowflakeIdUtils;
import com.ruoyi.system.domain.BidApprovalFlow;
import com.ruoyi.system.domain.BidApprovalFlowTemplate;
import com.ruoyi.system.domain.BidCheckReport;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidComplianceItem;
import com.ruoyi.system.domain.BidDeviationItem;
import com.ruoyi.system.domain.BidDocVersion;
import com.ruoyi.system.domain.BidGenerateTask;
import com.ruoyi.system.domain.BidParseResult;
import com.ruoyi.system.domain.BidRiskAlert;
import com.ruoyi.system.domain.BidTemplate;
import com.ruoyi.system.domain.dto.AiBidDecisionRequest;
import com.ruoyi.system.domain.dto.AiCheckRequest;
import com.ruoyi.system.domain.dto.AiGenerateRequest;
import com.ruoyi.system.domain.dto.AiParseRequest;
import com.ruoyi.system.domain.dto.AiParseResultDto;
import com.ruoyi.system.mapper.BidDocVersionMapper;
import com.ruoyi.system.service.IAiAssistantOrchestratorService;
import com.ruoyi.system.service.IAiExternalClient;
import com.ruoyi.system.service.IAiRagContextService;
import com.ruoyi.system.service.IApprovalFlowService;
import com.ruoyi.system.service.IBidCheckReportService;
import com.ruoyi.system.service.IBidComplianceItemService;
import com.ruoyi.system.service.IBidDeviationItemService;
import com.ruoyi.system.service.IBidGenerateTaskService;
import com.ruoyi.system.service.IBidParseResultService;
import com.ruoyi.system.service.IBidProjectService;
import com.ruoyi.system.service.IBidRiskAlertService;
import com.ruoyi.system.service.ITemplateService;

/**
 * AI 智能助手编排服务实现
 * 负责解析→生成→检查闭环及参标决策回写
 */
@Service
public class AiAssistantOrchestratorServiceImpl implements IAiAssistantOrchestratorService
{
    private static final Logger log = LoggerFactory.getLogger(AiAssistantOrchestratorServiceImpl.class);

    private static final String PARSE_STATUS_PARSING = "parsing";
    private static final String PARSE_STATUS_PARSED = "parsed";
    private static final String PARSE_STATUS_FAILED = "failed";
    private static final String GENERATE_STATUS_GENERATING = "generating";
    private static final String GENERATE_STATUS_COMPLETED = "completed";
    private static final String GENERATE_STATUS_FAILED = "failed";
    private static final String CHECK_STATUS_CHECKING = "checking";
    private static final String CHECK_STATUS_COMPLETED = "completed";
    private static final String CHECK_STATUS_FAILED = "failed";
    private static final String DECISION_BID = "bid";
    private static final String DECISION_ABANDON = "abandon";

    @Autowired
    private IBidParseResultService parseResultService;
    @Autowired
    private IBidGenerateTaskService generateTaskService;
    @Autowired
    private IBidCheckReportService checkReportService;
    @Autowired
    private IBidRiskAlertService riskAlertService;
    @Autowired
    private IBidDeviationItemService deviationItemService;
    @Autowired
    private IBidComplianceItemService complianceItemService;
    @Autowired
    private IBidProjectService projectService;
    @Autowired
    private ITemplateService templateService;
    @Autowired
    private IApprovalFlowService approvalFlowService;
    @Autowired
    private BidDocVersionMapper docVersionMapper;
    @Autowired
    private IAiExternalClient aiExternalClient;
    @Autowired
    private IAiRagContextService ragContextService;

    /**
     * 执行招标文件 AI 解析全流程
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BidParseResult executeParse(AiParseRequest request)
    {
        BidParseResult record = loadParseRecord(request.getParseResultId());
        assertNotParsing(record.getParseStatus());

        parseResultService.updateParseStatus(record.getId(), PARSE_STATUS_PARSING);
        try
        {
            // 多轮 RAG 检索：基本信息 + 风险分析 + 历史对比
            String baseKeywords = buildParseKeywords(record);
            String riskKeywords = buildRiskKeywords(record);
            String historyKeywords = buildHistoryKeywords(record);
            String baseRag = ragContextService.searchAndBuildContext(record.getProjectId(), baseKeywords);
            String riskRag = ragContextService.searchAndBuildContext(record.getProjectId(), riskKeywords);
            String historyRag = ragContextService.searchAndBuildContext(record.getProjectId(), historyKeywords);
            // 合并三轮 RAG 上下文
            String ragContext = mergeRagContext(baseRag, riskRag, historyRag);

            AiParseResultDto aiResult = aiExternalClient.parseBidDocument(
                    record.getFileName(), record.getFileUrl(), ragContext);

            applyParseResult(record, aiResult, request.getOperatorId());
            batchInsertParseRisks(record, aiResult, request.getOperatorId());
            batchInsertParseCompliance(record, aiResult, request.getOperatorId());
            parseResultService.updateParseStatus(record.getId(), PARSE_STATUS_PARSED);
            log.info("[Orchestrator] 解析完成 parseResultId={}", record.getId());
            return parseResultService.selectBidParseResultById(record.getId());
        }
        catch (Exception ex)
        {
            log.error("[Orchestrator] 解析失败 parseResultId={}", record.getId(), ex);
            parseResultService.updateParseStatus(record.getId(), PARSE_STATUS_FAILED);
            throw new ServiceException("AI解析失败：" + ex.getMessage());
        }
    }

    /**
     * 执行投标文件 AI 生成全流程（多步编排）
     * Step1: 大纲规划（RAG检索历史标书结构）
     * Step2: 分章节生成（每章独立RAG检索+AI生成）
     * Step3: 偏离表生成（AI逐条比对）
     * Step4: 汇总组装落库
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BidGenerateTask executeGenerate(AiGenerateRequest request)
    {
        BidGenerateTask task = generateTaskService.selectBidGenerateTaskById(request.getGenerateTaskId());
        if (task == null)
        {
            throw new ServiceException("生成任务不存在");
        }
        if (GENERATE_STATUS_GENERATING.equals(task.getGenerateStatus()))
        {
            throw new ServiceException("任务正在生成中，请勿重复提交");
        }

        Long parseResultId = request.getParseResultId() != null ? request.getParseResultId() : task.getParseResultId();
        BidParseResult parseResult = validateParsedRecord(parseResultId);

        generateTaskService.updateGenerateStatus(task.getId(), GENERATE_STATUS_GENERATING);
        try
        {
            if (request.getTemplateId() != null)
            {
                task.setTemplateId(request.getTemplateId());
            }
            task.setParseResultId(parseResult.getId());

            BidTemplate template = request.getTemplateId() != null
                    ? templateService.getTemplate(request.getTemplateId()) : null;
            String templateName = template != null ? template.getTemplateName() : "标准投标模板";

            // 构建解析结果全量JSON（非仅summary）
            String parseResultJson = buildFullParseResultJson(parseResult);

            // Step1: 大纲规划 — RAG检索历史标书结构
            String outlineKeywords = buildOutlineKeywords(parseResult);
            String outlineRag = ragContextService.searchAndBuildContext(parseResult.getProjectId(), outlineKeywords);
            JSONObject outline = aiExternalClient.planOutline(parseResultJson, templateName, outlineRag);
            log.info("[Orchestrator] 大纲规划完成 taskId={}, chapters={}", task.getId(),
                    outline.getJSONArray("chapters") != null ? outline.getJSONArray("chapters").size() : 0);

            // Step2: 分章节生成 — 每章独立RAG检索+AI生成
            JSONArray chapters = outline.getJSONArray("chapters");
            JSONArray generatedChapters = new JSONArray();
            if (chapters != null && !chapters.isEmpty())
            {
                for (int i = 0; i < chapters.size(); i++)
                {
                    JSONObject chapterPlan = chapters.getJSONObject(i);
                    String chapterKeywords = chapterPlan.getString("keywords");
                    String chapterRag = ragContextService.searchAndBuildContext(
                            parseResult.getProjectId(), chapterKeywords);
                    JSONObject chapterContent = aiExternalClient.generateChapter(
                            chapterPlan.toJSONString(), parseResultJson, chapterRag);
                    generatedChapters.add(chapterContent);
                    log.info("[Orchestrator] 章节{}/{}生成完成: {}", i + 1, chapters.size(),
                            chapterContent.getString("title"));
                }
            }

            // Step3: 偏离表生成 — AI逐条比对
            JSONArray deviationItems = aiExternalClient.generateDeviations(
                    parseResultJson, generatedChapters.toJSONString());

            // Step4: 汇总组装
            JSONObject aiContent = new JSONObject();
            aiContent.put("templateName", templateName);
            aiContent.put("outline", outline);
            aiContent.put("chapters", generatedChapters);
            aiContent.put("deviationItems", deviationItems);

            int nextVersion = resolveNextVersion(task);
            task.setGeneratedContent(aiContent.toJSONString());
            task.setGenerateStatus(GENERATE_STATUS_COMPLETED);
            task.setVersionNo(nextVersion);
            task.setUpdateUser(request.getOperatorId());
            if (task.getFileUrl() == null)
            {
                task.setFileUrl("/uploads/bid_generated_v" + nextVersion + ".docx");
            }
            generateTaskService.updateBidGenerateTask(task);

            batchInsertDeviationsFromArr(task, deviationItems, request.getOperatorId());
            saveDocVersion(task, nextVersion, request.getOperatorId());
            log.info("[Orchestrator] 生成完成 taskId={}, version={}, chapters={}, deviations={}",
                    task.getId(), nextVersion,
                    generatedChapters.size(), deviationItems.size());
            return generateTaskService.selectBidGenerateTaskById(task.getId());
        }
        catch (Exception ex)
        {
            log.error("[Orchestrator] 生成失败 taskId={}", task.getId(), ex);
            generateTaskService.updateGenerateStatus(task.getId(), GENERATE_STATUS_FAILED);
            throw new ServiceException("AI生成失败：" + ex.getMessage());
        }
    }

    /**
     * 执行文件智能检查全流程
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BidCheckReport executeCheck(AiCheckRequest request)
    {
        BidCheckReport report = checkReportService.selectBidCheckReportById(request.getCheckReportId());
        if (report == null)
        {
            throw new ServiceException("检查报告不存在");
        }
        if (CHECK_STATUS_CHECKING.equals(report.getCheckStatus()))
        {
            throw new ServiceException("检查正在进行中，请勿重复提交");
        }

        Long parseResultId = request.getParseResultId() != null ? request.getParseResultId() : report.getParseResultId();
        BidParseResult parseResult = validateParsedRecord(parseResultId);

        checkReportService.updateCheckStatus(report.getId(), CHECK_STATUS_CHECKING);
        try
        {
            report.setParseResultId(parseResult.getId());
            if (request.getGenerateTaskId() != null)
            {
                report.setGenerateTaskId(request.getGenerateTaskId());
            }
            if (StringUtils.isNotEmpty(request.getBidFileUrl()))
            {
                report.setBidFileUrl(request.getBidFileUrl());
            }

            // 获取投标文件生成内容
            String generatedContent = "";
            Long taskId = report.getGenerateTaskId();
            if (taskId != null)
            {
                BidGenerateTask genTask = generateTaskService.selectBidGenerateTaskById(taskId);
                if (genTask != null && StringUtils.isNotEmpty(genTask.getGeneratedContent()))
                {
                    generatedContent = genTask.getGeneratedContent();
                    // 截断过长内容（保留前12000字符避免超出模型上下文）
                    if (generatedContent.length() > 12000)
                    {
                        generatedContent = generatedContent.substring(0, 12000);
                    }
                }
            }

            String baseline = buildParseBaseline(parseResult);
            JSONObject checkResult = aiExternalClient.checkBidDocument(baseline, generatedContent);
            applyCheckResult(report, checkResult, request.getOperatorId());
            batchInsertCheckCompliance(report, checkResult, request.getOperatorId());

            checkReportService.updateCheckStatus(report.getId(), CHECK_STATUS_COMPLETED);
            log.info("[Orchestrator] 检查完成 reportId={}, score={}", report.getId(), report.getTotalScore());
            return checkReportService.selectBidCheckReportById(report.getId());
        }
        catch (Exception ex)
        {
            log.error("[Orchestrator] 检查失败 reportId={}", report.getId(), ex);
            checkReportService.updateCheckStatus(report.getId(), CHECK_STATUS_FAILED);
            throw new ServiceException("AI检查失败：" + ex.getMessage());
        }
    }

    /**
     * 参标决策：放弃则更新项目为已放弃，决定参标则记录决策
     * 若解析记录未关联项目(projectId为null)，则自动创建项目并回写
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitBidDecision(AiBidDecisionRequest request)
    {
        BidParseResult record = loadParseRecord(request.getParseResultId());
        if (!PARSE_STATUS_PARSED.equals(record.getParseStatus()))
        {
            throw new ServiceException("请先完成招标文件解析");
        }

        // 若解析记录未关联项目，自动创建项目并回写projectId
        Long projectId = record.getProjectId();
        if (projectId == null)
        {
            projectId = ensureProjectForParseResult(record, request.getOperatorId());
        }

        BidParseResult update = new BidParseResult();
        update.setId(record.getId());
        update.setBidDecision(request.getDecision());
        update.setAbandonReason(request.getReason());
        update.setUpdateUser(request.getOperatorId());
        parseResultService.updateBidParseResult(update);

        if (DECISION_ABANDON.equals(request.getDecision()))
        {
            projectService.changeProjectStatus(projectId, "已放弃",
                    StringUtils.isNotEmpty(request.getReason()) ? request.getReason() : "用户放弃参标",
                    request.getOperatorId());
        }
        else if (DECISION_BID.equals(request.getDecision()))
        {
            update.setBidDecision(DECISION_BID);
            log.info("[Orchestrator] 决定参标 projectId={}", projectId);
        }
        else
        {
            throw new ServiceException("无效的决策类型，仅支持 bid/abandon");
        }
    }

    /**
     * 确保解析记录关联了项目：若projectId为null则自动创建项目并回写
     */
    private Long ensureProjectForParseResult(BidParseResult record, Long operatorId)
    {
        BidProject project = new BidProject();
        String fileName = record.getFileName() != null ? record.getFileName() : "未命名项目";
        // 去掉文件扩展名作为项目名称
        String projectName = fileName.replaceAll("\\.[^.]+$", "");
        project.setProjectName(projectName);
        project.setProjectManagerId(operatorId);
        project.setPriority("中");
        project.setProjectType("信息化");
        Long projectId = projectService.createProject(project);

        // 回写projectId到解析记录
        BidParseResult updateProj = new BidParseResult();
        updateProj.setId(record.getId());
        updateProj.setProjectId(projectId);
        updateProj.setUpdateUser(operatorId);
        parseResultService.updateBidParseResult(updateProj);

        log.info("[Orchestrator] 自动创建项目并关联解析记录, projectId={}, parseResultId={}", projectId, record.getId());
        return projectId;
    }

    /**
     * 按解析结果推荐匹配模板
     */
    @Override
    public List<BidTemplate> recommendTemplate(Long parseResultId)
    {
        BidParseResult parseResult = loadParseRecord(parseResultId);
        if (!PARSE_STATUS_PARSED.equals(parseResult.getParseStatus()))
        {
            throw new ServiceException("请先完成招标文件解析");
        }
        BidTemplate filter = new BidTemplate();
        filter.setStatus("ENABLED");
        List<BidTemplate> all = templateService.listTemplates(filter, null);
        if (all == null || all.isEmpty())
        {
            return new ArrayList<>();
        }
        List<BidTemplate> recommended = new ArrayList<>();
        String summary = parseResult.getProjectSummary() != null ? parseResult.getProjectSummary() : "";
        for (BidTemplate t : all)
        {
            if (t.getIndustry() == null || summary.contains(t.getIndustry()) || recommended.size() < 3)
            {
                recommended.add(t);
            }
            if (recommended.size() >= 5)
            {
                break;
            }
        }
        return recommended;
    }

    /**
     * 导出偏离表为 CSV/文本
     */
    @Override
    public String exportDeviation(Long generateTaskId, String format)
    {
        BidGenerateTask task = generateTaskService.selectBidGenerateTaskById(generateTaskId);
        if (task == null)
        {
            throw new ServiceException("生成任务不存在");
        }
        List<BidDeviationItem> items = deviationItemService.selectBidDeviationItemByProjectId(task.getProjectId());
        StringBuilder sb = new StringBuilder();
        if ("excel".equalsIgnoreCase(format) || "xlsx".equalsIgnoreCase(format))
        {
            sb.append("招标要求,投标响应,偏离类型,来源章节,备注\n");
        }
        else
        {
            sb.append("=== 偏离表 ===\n");
        }
        for (BidDeviationItem item : items)
        {
            sb.append(csv(item.getRequirement())).append(",")
              .append(csv(item.getResponse())).append(",")
              .append(csv(item.getDeviationType())).append(",")
              .append(csv(item.getSourceChapter())).append(",")
              .append(csv(item.getRemark())).append("\n");
        }
        return sb.toString();
    }

    /**
     * 导出检查报告摘要
     */
    @Override
    public String exportCheckReport(Long checkReportId, String format)
    {
        BidCheckReport report = checkReportService.selectBidCheckReportById(checkReportId);
        if (report == null)
        {
            throw new ServiceException("检查报告不存在");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("综合评分：").append(report.getTotalScore()).append("/100\n");
        sb.append("高危：").append(report.getHighIssueCount())
          .append(" 警告：").append(report.getMediumIssueCount())
          .append(" 提示：").append(report.getLowIssueCount()).append("\n\n");
        if (report.getCheckDetail() != null)
        {
            sb.append(report.getCheckDetail());
        }
        if (report.getSuggestions() != null)
        {
            sb.append("\n\n整改建议：").append(report.getSuggestions());
        }
        return sb.toString();
    }

    /**
     * 提交检查报告至协同审批模块
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitCheckApproval(Long checkReportId, Long operatorId, String operatorName)
    {
        BidCheckReport report = checkReportService.selectBidCheckReportById(checkReportId);
        if (report == null)
        {
            throw new ServiceException("检查报告不存在");
        }
        if (!CHECK_STATUS_COMPLETED.equals(report.getCheckStatus()))
        {
            throw new ServiceException("请先完成智能检查");
        }

        // 从合规项重新统计未修复的高危问题数
        int unfixedHighCount = complianceItemService.countUnfixedHighIssues(checkReportId);
        if (unfixedHighCount > 0)
        {
            // 同步更新报告中的高危计数
            report.setHighIssueCount(unfixedHighCount);
            checkReportService.updateBidCheckReport(report);
            throw new ServiceException("存在" + unfixedHighCount + "项未修复的高危问题，建议修复后再提交审批");
        }

        List<BidApprovalFlowTemplate> templates = approvalFlowService.listTemplates();
        if (templates == null || templates.isEmpty())
        {
            throw new ServiceException("未配置审批流程模板");
        }

        BidApprovalFlow flow = new BidApprovalFlow();
        flow.setProjectId(report.getProjectId());
        flow.setTemplateId(templates.get(0).getId());
        flow.setTitle("投标文件检查报告审批");
        flow.setDescription("检查报告ID=" + checkReportId + "，综合评分=" + report.getTotalScore());
        flow.setApplicantId(operatorId);
        flow.setApplicantName(operatorName);

        String flowNo = approvalFlowService.createApproval(flow);
        Map<String, Object> result = new HashMap<>();
        result.put("flowNo", flowNo);
        result.put("flowId", flow.getId());
        return result;
    }

    /**
     * 标记检查问题为已修复
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ackCheckIssue(Long checkReportId, String itemName, String severity, Long operatorId)
    {
        BidCheckReport report = checkReportService.selectBidCheckReportById(checkReportId);
        if (report == null)
        {
            throw new ServiceException("检查报告不存在");
        }

        // 更新对应的合规项状态为已修复（pass）
        List<BidComplianceItem> items = complianceItemService.selectByCheckReportId(checkReportId);
        for (BidComplianceItem item : items)
        {
            if (itemName != null && itemName.equals(item.getItemName()))
            {
                item.setStatus("pass");
                item.setUpdateUser(operatorId);
                complianceItemService.updateBidComplianceItem(item);
                break;
            }
        }

        // 重新计算报告的问题计数
        int highCount = 0, mediumCount = 0, lowCount = 0;
        for (BidComplianceItem item : items)
        {
            if (!"pass".equals(item.getStatus()))
            {
                String cat = item.getCategory();
                if ("fail".equals(item.getStatus())) highCount++;
                else if ("warn".equals(item.getStatus())) mediumCount++;
                else lowCount++;
            }
        }
        report.setHighIssueCount(highCount);
        report.setMediumIssueCount(mediumCount);
        report.setLowIssueCount(lowCount);
        report.setUpdateUser(operatorId);
        checkReportService.updateBidCheckReport(report);
        log.info("[Orchestrator] 问题已标记修复 reportId={}, itemName={}, highCount={}", checkReportId, itemName, highCount);
    }

    // ======================== 私有辅助方法 ========================

    /** 加载解析记录并校验存在性 */
    private BidParseResult loadParseRecord(Long id)
    {
        BidParseResult record = parseResultService.selectBidParseResultById(id);
        if (record == null)
        {
            throw new ServiceException("解析记录不存在");
        }
        return record;
    }

    /** 禁止解析中重复触发 */
    private void assertNotParsing(String status)
    {
        if (PARSE_STATUS_PARSING.equals(status))
        {
            throw new ServiceException("解析正在进行中，请勿重复提交");
        }
    }

    /** 校验存在已解析记录 */
    private BidParseResult validateParsedRecord(Long parseResultId)
    {
        if (parseResultId == null)
        {
            throw new ServiceException("缺少解析记录，请先完成招标文件解析");
        }
        BidParseResult parseResult = parseResultService.selectBidParseResultById(parseResultId);
        if (parseResult == null || !PARSE_STATUS_PARSED.equals(parseResult.getParseStatus()))
        {
            throw new ServiceException("请先完成招标文件解析");
        }
        return parseResult;
    }

    /** 合并多轮 RAG 上下文 */
    private String mergeRagContext(String baseRag, String riskRag, String historyRag)
    {
        JSONObject merged = new JSONObject();
        merged.put("基本信息参考", tryParse(baseRag));
        merged.put("风险分析参考", tryParse(riskRag));
        merged.put("历史对比参考", tryParse(historyRag));
        return merged.toJSONString();
    }

    /** 安全解析 JSON 字符串 */
    private JSONObject tryParse(String jsonStr)
    {
        if (jsonStr == null || jsonStr.trim().isEmpty())
        {
            return new JSONObject();
        }
        try
        {
            return JSON.parseObject(jsonStr);
        }
        catch (Exception e)
        {
            JSONObject fallback = new JSONObject();
            fallback.put("raw", jsonStr);
            return fallback;
        }
    }

    /** 构建 RAG 检索关键词（多维度） */
    private String buildParseKeywords(BidParseResult record)
    {
        if (record.getFileName() != null)
        {
            return record.getFileName().replaceAll("\\.(pdf|doc|docx|xls|xlsx)$", "");
        }
        return "招标文件 资质 评分";
    }

    /** 构建风险分析专用 RAG 关键词 */
    private String buildRiskKeywords(BidParseResult record)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("废标条款 风险预警 资质门槛 工期违约 报价陷阱");
        if (record.getFileName() != null)
        {
            sb.append(" ").append(record.getFileName().replaceAll("\\.(pdf|doc|docx|xls|xlsx)$", ""));
        }
        return sb.toString();
    }

    /** 构建历史对比专用 RAG 关键词 */
    private String buildHistoryKeywords(BidParseResult record)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("历史项目 相似项目 中标结果 报价策略");
        if (record.getFileName() != null)
        {
            sb.append(" ").append(record.getFileName().replaceAll("\\.(pdf|doc|docx|xls|xlsx)$", ""));
        }
        return sb.toString();
    }

    /** 写入解析结构化字段 */
    private void applyParseResult(BidParseResult record, AiParseResultDto aiResult, Long operatorId)
    {
        BidParseResult update = new BidParseResult();
        update.setId(record.getId());
        update.setProjectSummary(aiResult.getProjectSummary());
        update.setQualificationReq(aiResult.getQualificationReq());
        update.setScoringCriteria(aiResult.getScoringCriteria());
        update.setTechnicalParams(aiResult.getTechnicalParams());
        update.setCommercialTerms(aiResult.getCommercialTerms());
        update.setScheduleReq(aiResult.getScheduleReq());
        update.setRawAiResponse(aiResult.getRawAiResponse());
        update.setRagContext(aiResult.getRagContext());
        update.setBidDecision("pending");
        update.setUpdateUser(operatorId);
        parseResultService.updateBidParseResult(update);
    }

    /** 批量写入解析阶段风险预警 */
    private void batchInsertParseRisks(BidParseResult record, AiParseResultDto aiResult, Long operatorId)
    {
        if (aiResult.getRawAiResponse() == null)
        {
            return;
        }
        // 先删除同一解析记录的旧风险项，避免重复解析时数据堆积
        riskAlertService.deleteByParseResultId(record.getId());
        JSONObject raw = JSON.parseObject(aiResult.getRawAiResponse());
        JSONArray risks = raw.getJSONArray("riskItems");
        if (risks == null)
        {
            return;
        }
        for (int i = 0; i < risks.size(); i++)
        {
            JSONObject r = risks.getJSONObject(i);
            BidRiskAlert alert = new BidRiskAlert();
            alert.setId(SnowflakeIdUtils.nextId());
            alert.setProjectId(record.getProjectId());
            alert.setParseResultId(record.getId());
            alert.setRiskType(r.getString("riskType"));
            alert.setRiskLevel(r.getString("riskLevel"));
            alert.setRiskTitle(r.getString("riskTitle"));
            alert.setRiskDescription(r.getString("riskDescription"));
            alert.setSuggestion(r.getString("suggestion"));
            alert.setStatus("pending");
            alert.setCreateUser(operatorId);
            riskAlertService.insertBidRiskAlert(alert);
        }
    }

    /** 批量写入解析阶段合规项 */
    private void batchInsertParseCompliance(BidParseResult record, AiParseResultDto aiResult, Long operatorId)
    {
        if (aiResult.getRawAiResponse() == null)
        {
            return;
        }
        // 先删除同一解析记录的旧合规项，避免重复解析时数据堆积
        complianceItemService.deleteByParseResultId(record.getId());
        JSONObject raw = JSON.parseObject(aiResult.getRawAiResponse());
        JSONArray items = raw.getJSONArray("complianceItems");
        if (items == null)
        {
            return;
        }
        List<BidComplianceItem> list = new ArrayList<>();
        for (int i = 0; i < items.size(); i++)
        {
            JSONObject c = items.getJSONObject(i);
            BidComplianceItem item = new BidComplianceItem();
            item.setId(SnowflakeIdUtils.nextId());
            item.setProjectId(record.getProjectId());
            item.setParseResultId(record.getId());
            item.setCategory(c.getString("category"));
            item.setItemName(c.getString("itemName"));
            item.setStatus(c.getString("status"));
            item.setDetail(c.getString("detail"));
            item.setCreateUser(operatorId);
            list.add(item);
        }
        if (!list.isEmpty())
        {
            complianceItemService.batchInsertBidComplianceItem(list);
        }
    }

    /** 计算下一版本号 */
    private int resolveNextVersion(BidGenerateTask task)
    {
        if (task.getVersionNo() != null && task.getVersionNo() > 0)
        {
            return task.getVersionNo() + 1;
        }
        List<BidGenerateTask> tasks = generateTaskService.selectBidGenerateTaskByProjectId(task.getProjectId());
        int max = 0;
        for (BidGenerateTask t : tasks)
        {
            if (t.getVersionNo() != null && t.getVersionNo() > max)
            {
                max = t.getVersionNo();
            }
        }
        return max + 1;
    }

    /** 写入文档版本记录 */
    private void saveDocVersion(BidGenerateTask task, int versionNo, Long operatorId)
    {
        BidDocVersion version = new BidDocVersion();
        version.setId(SnowflakeIdUtils.nextId());
        version.setDocName("bid_project_" + task.getProjectId());
        version.setVersionNo(versionNo);
        version.setVersionLabel("AI生成v" + versionNo);
        version.setContentText(task.getGeneratedContent());
        version.setOperatorId(operatorId);
        version.setRemark("AI智能助手自动生成");
        docVersionMapper.insertVersion(version);
    }

    /** 构建解析结果全量JSON（供生成流程使用，非仅summary） */
    private String buildFullParseResultJson(BidParseResult parseResult)
    {
        JSONObject json = new JSONObject();
        json.put("projectSummary", parseResult.getProjectSummary());
        json.put("qualificationReq", parseResult.getQualificationReq());
        json.put("scoringCriteria", parseResult.getScoringCriteria());
        json.put("technicalParams", parseResult.getTechnicalParams());
        json.put("commercialTerms", parseResult.getCommercialTerms());
        json.put("scheduleReq", parseResult.getScheduleReq());
        return json.toJSONString();
    }

    /** 构建大纲规划 RAG 关键词 */
    private String buildOutlineKeywords(BidParseResult parseResult)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("投标文件大纲 标书结构 章节目录");
        if (parseResult.getProjectSummary() != null)
        {
            // 从项目概况中提取前20字作为关键词补充
            String summary = parseResult.getProjectSummary();
            sb.append(" ").append(summary.length() > 20 ? summary.substring(0, 20) : summary);
        }
        return sb.toString();
    }

    /** 从JSONArray直接批量写入偏离表（新编排流程使用） */
    private void batchInsertDeviationsFromArr(BidGenerateTask task, JSONArray deviationItems, Long operatorId)
    {
        if (deviationItems == null || deviationItems.isEmpty())
        {
            return;
        }
        List<BidDeviationItem> list = new ArrayList<>();
        for (int i = 0; i < deviationItems.size(); i++)
        {
            JSONObject d = deviationItems.getJSONObject(i);
            BidDeviationItem item = new BidDeviationItem();
            item.setId(SnowflakeIdUtils.nextId());
            item.setProjectId(task.getProjectId());
            item.setParseResultId(task.getParseResultId());
            item.setRequirement(d.getString("requirement"));
            item.setResponse(d.getString("response"));
            item.setDeviationType(d.getString("deviationType"));
            item.setSourceChapter(d.getString("sourceChapter"));
            item.setCreateUser(operatorId);
            list.add(item);
        }
        if (!list.isEmpty())
        {
            deviationItemService.batchInsertBidDeviationItem(list);
        }
    }

    /** 构建解析基准 JSON */
    private String buildParseBaseline(BidParseResult parseResult)
    {
        JSONObject baseline = new JSONObject();
        baseline.put("projectSummary", parseResult.getProjectSummary());
        baseline.put("qualificationReq", parseResult.getQualificationReq());
        baseline.put("scoringCriteria", parseResult.getScoringCriteria());
        baseline.put("scheduleReq", parseResult.getScheduleReq());
        return baseline.toJSONString();
    }

    /** 应用检查结果到报告实体 */
    private void applyCheckResult(BidCheckReport report, JSONObject checkResult, Long operatorId)
    {
        report.setTotalScore(checkResult.getInteger("totalScore"));
        report.setHighIssueCount(checkResult.getInteger("highIssueCount"));
        report.setMediumIssueCount(checkResult.getInteger("mediumIssueCount"));
        report.setLowIssueCount(checkResult.getInteger("lowIssueCount"));
        report.setCheckDetail(checkResult.toJSONString());
        report.setSuggestions(checkResult.getString("suggestions"));

        JSONArray issues = checkResult.getJSONArray("issues");
        int total = issues != null ? issues.size() : 0;
        report.setTotalItems(total);
        report.setNonCompliantItems(report.getHighIssueCount());
        report.setPartialItems(report.getMediumIssueCount());
        report.setCompliantItems(Math.max(0, total - report.getHighIssueCount() - report.getMediumIssueCount()));
        report.setUpdateUser(operatorId);
        checkReportService.updateBidCheckReport(report);
    }

    /** 批量写入检查阶段合规项 */
    private void batchInsertCheckCompliance(BidCheckReport report, JSONObject checkResult, Long operatorId)
    {
        JSONArray issues = checkResult.getJSONArray("issues");
        if (issues == null)
        {
            return;
        }
        List<BidComplianceItem> list = new ArrayList<>();
        for (int i = 0; i < issues.size(); i++)
        {
            JSONObject issue = issues.getJSONObject(i);
            BidComplianceItem item = new BidComplianceItem();
            item.setId(SnowflakeIdUtils.nextId());
            item.setProjectId(report.getProjectId());
            item.setCheckReportId(report.getId());
            item.setCategory(mapDimToCategory(issue.getString("dim")));
            item.setItemName(issue.getString("desc"));
            item.setStatus(mapSeverityToStatus(issue.getString("severity")));
            item.setDetail(issue.getString("location"));
            item.setSuggestion(issue.getString("suggestion"));
            item.setCreateUser(operatorId);
            list.add(item);
        }
        if (!list.isEmpty())
        {
            complianceItemService.batchInsertBidComplianceItem(list);
        }
    }

    /** 维度编码转审查类别 */
    private String mapDimToCategory(String dim)
    {
        if ("comply".equals(dim))
        {
            return "合规性审查";
        }
        if ("consist".equals(dim))
        {
            return "一致性检查";
        }
        if ("complete".equals(dim))
        {
            return "完整性检查";
        }
        return "文件规范";
    }

    /** 严重级别转合规状态 */
    private String mapSeverityToStatus(String severity)
    {
        if ("high".equals(severity))
        {
            return "fail";
        }
        if ("med".equals(severity) || "medium".equals(severity))
        {
            return "warn";
        }
        return "pass";
    }

    /** CSV 字段转义 */
    private String csv(String value)
    {
        if (value == null)
        {
            return "";
        }
        return value.replace(",", "，").replace("\n", " ");
    }
}
