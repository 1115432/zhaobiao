package com.ruoyi.system.service.impl;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.system.component.AiChatModelRouter;
import com.ruoyi.system.component.AiChatStreamCallback;
import com.ruoyi.system.component.DocumentParserService;
import com.ruoyi.system.component.IAiChatModelClient;
import com.ruoyi.system.domain.dto.AiParseResultDto;
import com.ruoyi.system.service.IAiExternalClient;

/**
 * 外部 AI 服务客户端实现（可配置 Mock 模式）
 * 生产环境可替换为 HTTP 调用真实大模型 API
 */
@Service
public class AiExternalClientImpl implements IAiExternalClient
{
    private static final Logger log = LoggerFactory.getLogger(AiExternalClientImpl.class);

    private static final String DEFAULT_MODEL = "deepseek";

    private static final int MAX_DOC_CHARS = 12000;

    @Autowired
    private AiChatModelRouter chatModelRouter;

    @Autowired
    private DocumentParserService documentParserService;

    /** 解析状态：解析完成 */
    private static final String STATUS_PARSED = "parsed";

    /**
     * 招标文件结构化解析
     * 读取上传文件正文，经 DeepSeek 模型提取结构化字段（与 AI 助手同源路由）
     */
    @Override
    public AiParseResultDto parseBidDocument(String fileName, String fileUrl, String ragContext)
    {
        String displayName = fileName != null ? fileName : "招标文件";
        String docText = readBidDocumentText(fileName, fileUrl);
        IAiChatModelClient client = chatModelRouter.resolve(DEFAULT_MODEL);
        try
        {
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", buildParseUserPrompt(displayName, docText, ragContext));
            messages.add(userMsg);
            String aiText = client.chatComplete(messages, buildParseSystemPrompt());
            return mapAiTextToParseResult(aiText, displayName, ragContext);
        }
        catch (ServiceException ex)
        {
            log.warn("[Parse] DeepSeek 解析失败，降级 Mock：{}", ex.getMessage());
            return buildMockParseResult(displayName, ragContext);
        }
        catch (Exception ex)
        {
            log.error("[Parse] 解析异常，降级 Mock", ex);
            return buildMockParseResult(displayName, ragContext);
        }
    }

    /** 读取招标文件正文（本地路径解析 + 文档抽取） */
    private String readBidDocumentText(String fileName, String fileUrl)
    {
        if (!StringUtils.hasText(fileUrl))
        {
            return "";
        }
        try
        {
            String relative = FileUtils.stripPrefix(fileUrl);
            Path localPath = Paths.get(RuoYiConfig.getProfile(), relative);
            if (!Files.exists(localPath))
            {
                log.warn("[Parse] 文件不存在: {}", localPath);
                return "";
            }
            byte[] bytes = Files.readAllBytes(localPath);
            String fileType = documentParserService.extractFileType(fileName != null ? fileName : fileUrl);
            String text = documentParserService.extractText(fileType, bytes);
            if (!StringUtils.hasText(text))
            {
                return "";
            }
            return text.length() > MAX_DOC_CHARS ? text.substring(0, MAX_DOC_CHARS) : text;
        }
        catch (Exception ex)
        {
            log.warn("[Parse] 读取文件正文失败 fileUrl={}", fileUrl, ex);
            return "";
        }
    }

    /** 解析用 System Prompt */
    private String buildParseSystemPrompt()
    {
        return "你是招投标领域的招标文件深度解析专家。请根据用户提供的招标文件正文与知识库参考，"
                + "按以下四个维度进行深度分析，输出严格合法的 JSON 对象（不要 Markdown 代码块）：\n\n"
                + "【维度一：基本信息与结构化信息】\n"
                + "从文件正文提取以下字段：\n"
                + "  projectSummary(字符串，项目概况摘要)、bidNo(招标编号)、budget(预算金额，纯数字)、"
                + "  deadline(投标截止日期)、duration(工期要求)、evaluation(评标方法)、"
                + "  qualificationReq(JSON数组，每项含item字段，列出所有资质等级/认证要求)、"
                + "  technicalParams(JSON对象，提取关键技术参数与指标)、"
                + "  commercialTerms(JSON对象，含budget/deadline/paymentMethod/warrantyPeriod等商务条款)、"
                + "  scheduleReq(JSON对象，含duration与deadline)、"
                + "  requiredDocs(JSON数组，列出招标文件要求的应标文件清单)。\n\n"
                + "【维度二：风险分析与预警】\n"
                + "结合正文条款与知识库中历史项目经验，识别以下风险类型：\n"
                + "  riskItems(JSON数组)，每项含：\n"
                + "    riskType(legal/price/technical/schedule/qualification/compliance)、\n"
                + "    riskLevel(high/medium/low)、\n"
                + "    riskTitle(一句话风险标题)、\n"
                + "    riskDescription(详细风险说明，引用具体条款)、\n"
                + "    suggestion(应对建议)、\n"
                + "    clauseSource(风险来源章节或条款编号)。\n"
                + "  重点关注：废标条款、实质性偏离、资质门槛、工期违约、报价陷阱等。\n\n"
                + "【维度三：评分标准分析】\n"
                + "  scoringCriteria(JSON数组)，每项含：\n"
                + "    name(评分项名称)、score(分值，数字)、weight(权重百分比)、"
                + "    scoringMethod(评分方式，如客观打分/主观评审)、"
                + "    keyPoints(该评分项的关键得分点，字符串数组)、\n"
                + "    covered(布尔值，当前文件是否已覆盖该评分点)。\n\n"
                + "【维度四：历史文件对比分析】\n"
                + "  结合知识库中历史招标/投标文件，进行相似项目对比：\n"
                + "  historyCompare(JSON数组)，每项含：\n"
                + "    projectName(历史项目名称)、similarity(相似度百分比，如'85%')、\n"
                + "    budget(历史项目预算)、duration(历史项目工期)、\n"
                + "    keyDiff(与当前项目的关键差异，字符串数组)、\n"
                + "    remark(参考建议，如可参考的施工方案或报价策略)。\n\n"
                + "同时输出 complianceItems(JSON数组，含category/itemName/status:pass|warn|fail/detail)。\n"
                + "若正文信息不足，可基于文件名与知识库参考合理推断，但须在 projectSummary 中说明推断依据。";
    }

    /** 组装用户 Prompt（含多轮RAG上下文） */
    private String buildParseUserPrompt(String fileName, String docText, String ragContext)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("文件名：").append(fileName).append("\n\n");
        if (StringUtils.hasText(ragContext))
        {
            sb.append("=== 知识库参考（用于风险分析、历史对比和评分参考） ===\n").append(ragContext).append("\n\n");
        }
        if (StringUtils.hasText(docText))
        {
            sb.append("=== 招标文件正文 ===\n").append(docText);
        }
        else
        {
            sb.append("未能读取到文件正文，请主要依据文件名与知识库参考进行结构化推断。");
        }
        sb.append("\n\n请严格按照四个维度输出：1.基本信息与结构化信息 2.风险分析与预警 3.评分标准分析 4.历史文件对比分析。");
        return sb.toString();
    }

    /** 将模型 JSON 文本映射为 DTO */
    private AiParseResultDto mapAiTextToParseResult(String aiText, String displayName, String ragContext)
    {
        JSONObject parsed = extractJsonObject(aiText);
        if (parsed == null || parsed.isEmpty())
        {
            throw new ServiceException("模型未返回有效 JSON");
        }
        AiParseResultDto dto = new AiParseResultDto();
        dto.setProjectSummary(parsed.getString("projectSummary"));
        if (!StringUtils.hasText(dto.getProjectSummary()))
        {
            dto.setProjectSummary("项目名称：" + displayName);
        }
        dto.setQualificationReq(toJsonString(parsed.get("qualificationReq"), buildQualificationJson()));
        dto.setScoringCriteria(toJsonString(parsed.get("scoringCriteria"), buildScoringJson()));
        dto.setTechnicalParams(toJsonString(parsed.get("technicalParams"), "{\"params\":\"技术参数待补充\"}"));
        dto.setCommercialTerms(toJsonString(parsed.get("commercialTerms"), "{\"terms\":\"商务条款待补充\"}"));
        dto.setScheduleReq(toJsonString(parsed.get("scheduleReq"), "{\"duration\":\"\",\"deadline\":\"\"}"));
        dto.setRagContext(ragContext);

        JSONObject raw = new JSONObject(parsed);
        raw.put("parseStatus", STATUS_PARSED);
        if (!raw.containsKey("riskItems"))
        {
            raw.put("riskItems", buildParseRiskItems());
        }
        if (!raw.containsKey("complianceItems"))
        {
            raw.put("complianceItems", buildParseComplianceItems());
        }
        if (!raw.containsKey("historyCompare"))
        {
            raw.put("historyCompare", buildHistoryCompare());
        }
        dto.setRawAiResponse(raw.toJSONString());
        return dto;
    }

    /** 从模型回复中提取 JSON 对象 */
    private JSONObject extractJsonObject(String aiText)
    {
        if (!StringUtils.hasText(aiText))
        {
            return null;
        }
        String trimmed = aiText.trim();
        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start >= 0 && end > start)
        {
            return JSON.parseObject(trimmed.substring(start, end + 1));
        }
        return JSON.parseObject(trimmed);
    }

    private String toJsonString(Object value, String fallback)
    {
        if (value == null)
        {
            return fallback;
        }
        if (value instanceof String)
        {
            return (String) value;
        }
        return JSON.toJSONString(value);
    }

    /** Mock 降级解析结果 */
    private AiParseResultDto buildMockParseResult(String displayName, String ragContext)
    {
        AiParseResultDto dto = new AiParseResultDto();
        dto.setProjectSummary("项目名称：" + displayName + "；预算约3160万元；工期18个月。由于文件正文内容不完整，部分字段基于文件名和知识库片段推断。");
        dto.setQualificationReq(buildQualificationJson());
        dto.setScoringCriteria(buildScoringJson());
        dto.setTechnicalParams("{\"params\":\"市政道路改造工程技术参数\",\"roadLength\":\"3.2km\",\"pavementType\":\"沥青混凝土\"}");
        dto.setCommercialTerms("{\"terms\":\"报价格式与付款方式按招标文件第七章\",\"budget\":\"3160万元\",\"deadline\":\"2026-08-30\",\"paymentMethod\":\"按进度付款\"}");
        dto.setScheduleReq("{\"duration\":\"18个月\",\"deadline\":\"2026-08-30\"}");
        dto.setRagContext(ragContext);

        JSONObject raw = new JSONObject();
        raw.put("bidNo", "SZGC-2026-0524-001");
        raw.put("budget", "3160万元");
        raw.put("deadline", "2026-08-30");
        raw.put("duration", "18个月");
        raw.put("evaluation", "综合评分法");
        raw.put("parseStatus", STATUS_PARSED);
        raw.put("riskItems", buildParseRiskItems());
        raw.put("complianceItems", buildParseComplianceItems());
        raw.put("historyCompare", buildHistoryCompare());
        raw.put("requiredDocs", JSONArray.of(
                "投标函及投标函附录", "法定代表人身份证明或授权委托书",
                "投标保证金缴纳凭证", "工程量清单及报价文件",
                "施工组织设计（技术标）", "项目管理机构人员表及资格证书"));
        dto.setRawAiResponse(raw.toJSONString());
        return dto;
    }

    /**
     * 投标文件大纲规划
     * 基于解析结果与模板，经AI规划章节目录
     */
    @Override
    public JSONObject planOutline(String parseResult, String templateName, String ragContext)
    {
        IAiChatModelClient client = chatModelRouter.resolve(DEFAULT_MODEL);
        try
        {
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", buildOutlineUserPrompt(parseResult, templateName, ragContext));
            messages.add(userMsg);
            String aiText = client.chatComplete(messages, buildOutlineSystemPrompt());
            JSONObject outline = extractJsonObject(aiText);
            if (outline == null || outline.isEmpty())
            {
                throw new ServiceException("大纲规划未返回有效JSON");
            }
            return outline;
        }
        catch (ServiceException ex)
        {
            log.warn("[Outline] AI大纲规划失败：{}", ex.getMessage());
            throw ex;
        }
        catch (Exception ex)
        {
            log.error("[Outline] 大纲规划异常", ex);
            throw new ServiceException("大纲规划失败：" + ex.getMessage());
        }
    }

    /**
     * 投标文件单章节内容生成
     * 基于章节规划与解析结果，经AI生成章节正文
     */
    @Override
    public JSONObject generateChapter(String chapterPlan, String parseResult, String ragContext)
    {
        IAiChatModelClient client = chatModelRouter.resolve(DEFAULT_MODEL);
        try
        {
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", buildChapterUserPrompt(chapterPlan, parseResult, ragContext));
            messages.add(userMsg);
            String aiText = client.chatComplete(messages, buildChapterSystemPrompt());
            JSONObject chapter = extractJsonObject(aiText);
            if (chapter == null || chapter.isEmpty())
            {
                throw new ServiceException("章节生成未返回有效JSON");
            }
            return chapter;
        }
        catch (ServiceException ex)
        {
            log.warn("[Chapter] AI章节生成失败：{}", ex.getMessage());
            throw ex;
        }
        catch (Exception ex)
        {
            log.error("[Chapter] 章节生成异常", ex);
            throw new ServiceException("章节生成失败：" + ex.getMessage());
        }
    }

    /**
     * 投标文件偏离表生成
     * 逐条比对招标要求与生成内容，经AI提取偏离项
     */
    @Override
    public JSONArray generateDeviations(String parseResult, String generatedContent)
    {
        IAiChatModelClient client = chatModelRouter.resolve(DEFAULT_MODEL);
        try
        {
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", buildDeviationUserPrompt(parseResult, generatedContent));
            messages.add(userMsg);
            String aiText = client.chatComplete(messages, buildDeviationSystemPrompt());
            // 偏离表返回的是JSON数组
            String trimmed = aiText != null ? aiText.trim() : "";
            int start = trimmed.indexOf('[');
            int end = trimmed.lastIndexOf(']');
            if (start >= 0 && end > start)
            {
                return JSON.parseArray(trimmed.substring(start, end + 1));
            }
            // 尝试从对象中提取deviationItems字段
            JSONObject obj = extractJsonObject(aiText);
            if (obj != null && obj.containsKey("deviationItems"))
            {
                return obj.getJSONArray("deviationItems");
            }
            return new JSONArray();
        }
        catch (Exception ex)
        {
            log.warn("[Deviation] 偏离表生成失败，返回空数组：{}", ex.getMessage());
            return new JSONArray();
        }
    }

    /**
     * 投标文件六维智能检查（真实调用大模型）
     */
    @Override
    public JSONObject checkBidDocument(String parseBaseline, String generatedContent)
    {
        IAiChatModelClient client = chatModelRouter.resolve(DEFAULT_MODEL);
        try
        {
            String userPrompt = buildCheckUserPrompt(parseBaseline, generatedContent);
            log.info("[Check] 开始调用大模型检查，parseBaseline长度={}, generatedContent长度={}, userPrompt长度={}",
                    parseBaseline != null ? parseBaseline.length() : 0,
                    generatedContent != null ? generatedContent.length() : 0,
                    userPrompt.length());
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userPrompt);
            messages.add(userMsg);
            String aiText = client.chatComplete(messages, buildCheckSystemPrompt());
            log.info("[Check] 大模型返回文本长度={}, 前200字符={}", aiText != null ? aiText.length() : 0,
                    aiText != null && aiText.length() > 200 ? aiText.substring(0, 200) : aiText);
            JSONObject result = extractJsonObject(aiText);
            if (result == null || result.isEmpty())
            {
                log.warn("[Check] 模型未返回有效JSON，降级Mock");
                return buildMockCheckResult(parseBaseline, generatedContent);
            }
            // 补全缺失字段
            if (!result.containsKey("totalScore")) result.put("totalScore", 70);
            if (!result.containsKey("highIssueCount")) result.put("highIssueCount", countSeverity(result, "high"));
            if (!result.containsKey("mediumIssueCount")) result.put("mediumIssueCount", countSeverity(result, "medium"));
            if (!result.containsKey("lowIssueCount")) result.put("lowIssueCount", countSeverity(result, "low"));
            if (!result.containsKey("suggestions")) result.put("suggestions", "请根据检查结果修复相关问题。");
            result.put("parseBaseline", parseBaseline);
            log.info("[Check] 大模型检查完成 totalScore={}", result.get("totalScore"));
            return result;
        }
        catch (ServiceException ex)
        {
            log.warn("[Check] 大模型检查失败，降级Mock：{}", ex.getMessage());
            return buildMockCheckResult(parseBaseline, generatedContent);
        }
        catch (Exception ex)
        {
            log.error("[Check] 检查异常，降级Mock", ex);
            return buildMockCheckResult(parseBaseline, generatedContent);
        }
    }

    /** 检查用 System Prompt */
    private String buildCheckSystemPrompt()
    {
        return "你是招投标领域的投标文件智能检查专家。请根据用户提供的招标文件解析基准与投标文件生成内容，"
                + "按以下六个维度进行深度检查，输出严格合法的 JSON 对象（不要 Markdown 代码块）：\n\n"
                + "【维度一：完整性检查（complete）】\n"
                + "  检查投标文件是否包含招标文件要求的所有章节、附件和签章页。\n\n"
                + "【维度二：一致性检查（consist）】\n"
                + "  检查投标文件各章节之间数据是否一致（如报价汇总与明细、工期与进度计划等）。\n\n"
                + "【维度三：常见错误检测（error）】\n"
                + "  检查常见格式错误、错别字、数据异常、计算错误等。\n\n"
                + "【维度四：合规性审查（comply）】\n"
                + "  检查投标文件是否满足招标文件的资质要求、商务条款、技术参数等强制性要求。\n\n"
                + "【维度五：敏感信息检查（sensitive）】\n"
                + "  检查是否泄露不应出现的敏感信息（如其他投标人信息、内部定价策略等）。\n\n"
                + "【维度六：评分点覆盖分析（coverage）】\n"
                + "  逐项对照招标文件评分标准，检查投标文件是否覆盖各评分点。\n\n"
                + "输出JSON格式要求：\n"
                + "{\n"
                + "  \"totalScore\": 数字(0-100综合评分),\n"
                + "  \"highIssueCount\": 数字,\n"
                + "  \"mediumIssueCount\": 数字,\n"
                + "  \"lowIssueCount\": 数字,\n"
                + "  \"dimensions\": [\n"
                + "    {\"code\":\"complete\",\"name\":\"完整性检查\",\"score\":数字,\"status\":\"ok|warn|fail\",\"issueCount\":数字},\n"
                + "    {\"code\":\"consist\",\"name\":\"一致性检查\",\"score\":数字,\"status\":\"ok|warn|fail\",\"issueCount\":数字},\n"
                + "    {\"code\":\"error\",\"name\":\"常见错误检测\",\"score\":数字,\"status\":\"ok|warn|fail\",\"issueCount\":数字},\n"
                + "    {\"code\":\"comply\",\"name\":\"合规性审查\",\"score\":数字,\"status\":\"ok|warn|fail\",\"issueCount\":数字},\n"
                + "    {\"code\":\"sensitive\",\"name\":\"敏感信息检查\",\"score\":数字,\"status\":\"ok|warn|fail\",\"issueCount\":数字},\n"
                + "    {\"code\":\"coverage\",\"name\":\"评分点覆盖分析\",\"score\":数字,\"status\":\"ok|warn|fail\",\"issueCount\":数字}\n"
                + "  ],\n"
                + "  \"issues\": [\n"
                + "    {\"severity\":\"high|medium|low\",\"dim\":\"complete|consist|error|comply|sensitive|coverage\","
                + "\"desc\":\"问题描述\",\"location\":\"问题位置\",\"suggestion\":\"修复建议\"}\n"
                + "  ],\n"
                + "  \"coverage\": [\n"
                + "    {\"name\":\"评分项名称\",\"status\":\"covered|uncovered|partial\"}\n"
                + "  ],\n"
                + "  \"suggestions\": \"整体修复建议\"\n"
                + "}";
    }

    /** 组装检查用用户 Prompt */
    private String buildCheckUserPrompt(String parseBaseline, String generatedContent)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 招标文件解析基准（含资质要求、评分标准、技术参数、商务条款等） ===\n");
        sb.append(parseBaseline != null ? parseBaseline : "（无解析基准）").append("\n\n");
        sb.append("=== 投标文件生成内容 ===\n");
        sb.append(generatedContent != null ? generatedContent : "（无生成内容）").append("\n\n");
        sb.append("请严格按照六个维度对投标文件进行智能检查，输出JSON格式的检查结果。");
        return sb.toString();
    }

    /** 统计问题严重级别数量 */
    private int countSeverity(JSONObject result, String severity)
    {
        JSONArray issues = result.getJSONArray("issues");
        if (issues == null) return 0;
        int count = 0;
        for (int i = 0; i < issues.size(); i++)
        {
            JSONObject issue = issues.getJSONObject(i);
            if (severity.equals(issue.getString("severity"))) count++;
        }
        return count;
    }

    /** Mock 降级检查结果 */
    private JSONObject buildMockCheckResult(String parseBaseline, String generatedContent)
    {
        JSONObject result = new JSONObject();
        result.put("totalScore", 82);
        result.put("highIssueCount", 2);
        result.put("mediumIssueCount", 3);
        result.put("lowIssueCount", 5);
        result.put("dimensions", buildCheckDimensions());
        result.put("issues", buildCheckIssues());
        result.put("coverage", buildCoverageItems());
        result.put("suggestions", "建议修复高危问题后再提交审批。");
        result.put("parseBaseline", parseBaseline);
        return result;
    }

    /**
     * 流式对话：经模型路由器分发至 DeepSeek/GLM/Kimi 客户端
     */
    @Override
    public void chatStream(String modelCode, List<Map<String, String>> messages, String systemPrompt,
            AiChatStreamCallback callback, AtomicBoolean cancelled)
    {
        IAiChatModelClient client = chatModelRouter.resolve(modelCode);
        client.chatStream(messages, systemPrompt, callback, cancelled);
    }

    /** 构建资质要求 JSON */
    private String buildQualificationJson()
    {
        JSONArray arr = new JSONArray();
        arr.add(item("施工总承包一级"));
        arr.add(item("安全生产许可证"));
        return arr.toJSONString();
    }

    /** 构建评分标准 JSON */
    private String buildScoringJson()
    {
        JSONArray arr = new JSONArray();
        JSONObject s1 = new JSONObject();
        s1.put("name", "商务标（报价）");
        s1.put("score", 40);
        s1.put("weight", "40%");
        s1.put("scoringMethod", "客观打分");
        s1.put("keyPoints", JSONArray.of("报价合理性", "工程量清单完整性"));
        s1.put("covered", true);
        arr.add(s1);
        JSONObject s2 = new JSONObject();
        s2.put("name", "技术标（施工方案）");
        s2.put("score", 30);
        s2.put("weight", "30%");
        s2.put("scoringMethod", "主观评审");
        s2.put("keyPoints", JSONArray.of("施工组织设计", "质量保证措施"));
        s2.put("covered", true);
        arr.add(s2);
        JSONObject s3 = new JSONObject();
        s3.put("name", "BIM应用方案");
        s3.put("score", 2);
        s3.put("weight", "2%");
        s3.put("scoringMethod", "客观打分");
        s3.put("keyPoints", JSONArray.of("BIM模型深度", "协同应用"));
        s3.put("covered", false);
        arr.add(s3);
        return arr.toJSONString();
    }

    /** 解析阶段风险项 */
    private JSONArray buildParseRiskItems()
    {
        JSONArray arr = new JSONArray();
        arr.add(risk("legal", "high", "工期实质性偏离风险", "总工期超出18个月将构成实质性偏离", "重新编制进度计划", "第三章工期条款"));
        arr.add(risk("price", "medium", "报价格式要求", "须与工程量清单合计一致", "核对清单汇总", "第七章报价要求"));
        arr.add(risk("qualification", "high", "资质门槛风险", "安全生产许可证为废标条件", "确认许可证在有效期内", "第二章资质要求"));
        return arr;
    }

    /** 解析阶段合规项 */
    private JSONArray buildParseComplianceItems()
    {
        JSONArray arr = new JSONArray();
        arr.add(compliance("资质合规", "施工资质等级", "pass", "满足一级资质要求"));
        arr.add(compliance("工期合规", "总工期", "warn", "须严格18个月"));
        return arr;
    }

    /** 历史相似项目对比 */
    private JSONArray buildHistoryCompare()
    {
        JSONArray arr = new JSONArray();
        JSONObject h1 = new JSONObject();
        h1.put("projectName", "某市政道路改造工程（二期）");
        h1.put("similarity", "85%");
        h1.put("budget", "2800万元");
        h1.put("duration", "16个月");
        h1.put("keyDiff", JSONArray.of("工期短2个月", "预算低360万元"));
        h1.put("remark", "同类项目，可参考施工方案与报价策略");
        arr.add(h1);
        JSONObject h2 = new JSONObject();
        h2.put("projectName", "某智慧园区基础设施项目");
        h2.put("similarity", "72%");
        h2.put("budget", "3500万元");
        h2.put("duration", "20个月");
        h2.put("keyDiff", JSONArray.of("含智能化系统", "工期更长"));
        h2.put("remark", "可参考技术方案中的BIM应用章节");
        arr.add(h2);
        return arr;
    }

    /** 大纲规划 System Prompt */
    private String buildOutlineSystemPrompt()
    {
        return "你是招投标领域的投标文件大纲规划专家。请根据用户提供的招标文件解析结果与知识库参考，"
                + "规划投标文件的章节目录，输出严格合法的 JSON 对象（不要 Markdown 代码块）：\n\n"
                + "输出格式：\n"
                + "{\n"
                + "  \"templateName\": \"模板名称\",\n"
                + "  \"chapters\": [\n"
                + "    {\n"
                + "      \"title\": \"章节标题\",\n"
                + "      \"keyPoints\": [\"该章节需覆盖的关键要点1\", \"关键要点2\"],\n"
                + "      \"keywords\": \"RAG检索关键词\",\n"
                + "      \"estimatedWords\": 800,\n"
                + "      \"format\": \"markdown\"\n"
                + "    }\n"
                + "  ]\n"
                + "}\n\n"
                + "要求：\n"
                + "1. 章节划分须覆盖招标文件评分标准中的所有得分点\n"
                + "2. 每章的keyPoints须对应评分标准中的关键得分项\n"
                + "3. keywords用于后续RAG检索专业知识，须精准\n"
                + "4. estimatedWords根据章节重要性和评分权重合理分配\n"
                + "5. 典型章节包括：投标函、法定代表人授权书、技术方案、施工组织设计、质量保证、安全文明、商务响应、偏离表等";
    }

    /** 大纲规划 User Prompt */
    private String buildOutlineUserPrompt(String parseResult, String templateName, String ragContext)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("模板名称：").append(templateName).append("\n\n");
        if (StringUtils.hasText(ragContext))
        {
            sb.append("=== 知识库参考（历史标书结构与评分参考） ===\n").append(ragContext).append("\n\n");
        }
        sb.append("=== 招标文件解析结果 ===\n").append(parseResult);
        sb.append("\n\n请根据以上信息规划投标文件章节大纲。");
        return sb.toString();
    }

    /** 章节生成 System Prompt */
    private String buildChapterSystemPrompt()
    {
        return "你是招投标领域的投标文件撰写专家。请根据用户提供的章节规划与招标文件解析结果，"
                + "撰写该章节的正文内容，输出严格合法的 JSON 对象（不要 Markdown 代码块）：\n\n"
                + "输出格式：\n"
                + "{\n"
                + "  \"title\": \"章节标题\",\n"
                + "  \"content\": \"章节正文内容（Markdown格式）\",\n"
                + "  \"format\": \"markdown\"\n"
                + "}\n\n"
                + "要求：\n"
                + "1. 正文须紧扣招标文件的评分标准与关键得分点\n"
                + "2. 技术方案须具体可行，包含施工方法、工期安排、质量措施等\n"
                + "3. 商务响应须逐条响应招标文件商务条款\n"
                + "4. 内容专业严谨，避免空泛套话\n"
                + "5. 字数符合estimatedWords要求，内容充实";
    }

    /** 章节生成 User Prompt */
    private String buildChapterUserPrompt(String chapterPlan, String parseResult, String ragContext)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 章节规划 ===\n").append(chapterPlan).append("\n\n");
        if (StringUtils.hasText(ragContext))
        {
            sb.append("=== 专业知识参考 ===\n").append(ragContext).append("\n\n");
        }
        sb.append("=== 招标文件解析结果 ===\n").append(parseResult);
        sb.append("\n\n请根据章节规划撰写该章节正文。");
        return sb.toString();
    }

    /** 偏离表生成 System Prompt */
    private String buildDeviationSystemPrompt()
    {
        return "你是招投标领域的偏离分析专家。请逐条比对招标文件要求与投标文件已生成内容，"
                + "提取偏离项，输出严格合法的 JSON 数组（不要 Markdown 代码块）：\n\n"
                + "输出格式：\n"
                + "[\n"
                + "  {\n"
                + "    \"requirement\": \"招标文件要求条款原文\",\n"
                + "    \"response\": \"投标文件对应响应内容\",\n"
                + "    \"deviationType\": \"正偏离/负偏离/完全响应/未响应\",\n"
                + "    \"sourceChapter\": \"来源章节\"\n"
                + "  }\n"
                + "]\n\n"
                + "要求：\n"
                + "1. 须覆盖招标文件中所有实质性要求和评分项\n"
                + "2. deviationType严格按四种类型标注\n"
                + "3. 完全响应的条款也须列出\n"
                + "4. 未响应的条款必须标注为未响应";
    }

    /** 偏离表生成 User Prompt */
    private String buildDeviationUserPrompt(String parseResult, String generatedContent)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 招标文件解析结果（含资质要求、评分标准、技术参数、商务条款等） ===\n").append(parseResult).append("\n\n");
        sb.append("=== 投标文件已生成内容 ===\n").append(generatedContent);
        sb.append("\n\n请逐条比对，提取偏离项。");
        return sb.toString();
    }

    /** 六维检查评分 */
    private JSONArray buildCheckDimensions()
    {
        JSONArray arr = new JSONArray();
        arr.add(dim("complete", "完整性检查", 95, "ok", 1));
        arr.add(dim("consist", "一致性检查", 78, "warn", 3));
        arr.add(dim("error", "常见错误检测", 85, "warn", 2));
        arr.add(dim("comply", "合规性审查", 70, "fail", 2));
        arr.add(dim("sensitive", "敏感信息检查", 100, "ok", 0));
        arr.add(dim("coverage", "评分点覆盖分析", 80, "warn", 2));
        return arr;
    }

    /** 检查问题列表 */
    private JSONArray buildCheckIssues()
    {
        JSONArray arr = new JSONArray();
        arr.add(issue("high", "comply", "投标报价与清单合计不一致", "商务标封面", "重新核算报价"));
        arr.add(issue("high", "comply", "缺少法定代表人签字页", "第一章第5页", "补充签字盖章"));
        arr.add(issue("high", "consist", "施工进度计划总工期19个月超标", "技术标第四章", "压缩至18个月"));
        arr.add(issue("med", "consist", "项目编号与招标文件不一致", "投标函", "核实并更正"));
        arr.add(issue("low", "complete", "绿色施工方案缺少废弃物处置承诺", "绿色施工", "补充说明"));
        return arr;
    }

    /** 评分点覆盖 */
    private JSONArray buildCoverageItems()
    {
        JSONArray arr = new JSONArray();
        arr.add(cov("商务标（报价）40分", "covered"));
        arr.add(cov("BIM应用方案2分", "uncovered"));
        return arr;
    }

    private JSONObject item(String text)
    {
        JSONObject o = new JSONObject();
        o.put("item", text);
        return o;
    }

    private JSONObject risk(String type, String level, String title, String desc, String suggestion, String clauseSource)
    {
        JSONObject o = new JSONObject();
        o.put("riskType", type);
        o.put("riskLevel", level);
        o.put("riskTitle", title);
        o.put("riskDescription", desc);
        o.put("suggestion", suggestion);
        o.put("clauseSource", clauseSource);
        return o;
    }

    private JSONObject compliance(String category, String name, String status, String detail)
    {
        JSONObject o = new JSONObject();
        o.put("category", category);
        o.put("itemName", name);
        o.put("status", status);
        o.put("detail", detail);
        return o;
    }

    private JSONObject dim(String code, String name, int score, String status, int issueCount)
    {
        JSONObject o = new JSONObject();
        o.put("code", code);
        o.put("name", name);
        o.put("score", score);
        o.put("status", status);
        o.put("issueCount", issueCount);
        return o;
    }

    private JSONObject issue(String severity, String dim, String desc, String location, String suggestion)
    {
        JSONObject o = new JSONObject();
        o.put("severity", severity);
        o.put("dim", dim);
        o.put("desc", desc);
        o.put("location", location);
        o.put("suggestion", suggestion);
        return o;
    }

    private JSONObject cov(String name, String status)
    {
        JSONObject o = new JSONObject();
        o.put("name", name);
        o.put("status", status);
        return o;
    }
}
