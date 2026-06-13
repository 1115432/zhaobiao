package com.ai.parse.service.impl;

import com.ai.parse.dao.BidBasicInfoDao;
import com.ai.parse.dao.BidBizRequirementDao;
import com.ai.parse.dao.BidEssentialClauseDao;
import com.ai.parse.dao.BidPackageDao;
import com.ai.parse.dao.BidProjectDao;
import com.ai.parse.dao.BidScoreRuleDao;
import com.ai.parse.dao.ChatHistoryDao;
import com.ai.parse.dao.DocAnalysisResultDao;
import com.ai.parse.dao.DocInfoDao;
import com.ai.parse.dto.ExtractBusinessRequest;
import com.ai.parse.dto.ExtractBusinessResponse;
import com.ai.parse.dto.OutputDbRequest;
import com.ai.parse.dto.SaveChatRequest;
import com.ai.parse.entity.BidBasicInfo;
import com.ai.parse.entity.BidBizRequirement;
import com.ai.parse.entity.BidEssentialClause;
import com.ai.parse.entity.BidPackage;
import com.ai.parse.entity.BidProject;
import com.ai.parse.entity.BidScoreRule;
import com.ai.parse.entity.ChatHistory;
import com.ai.parse.entity.DocAnalysisResult;
import com.ai.parse.entity.DocInfo;
import com.ai.parse.service.DatabaseService;
import com.ai.parse.service.DeepSeekService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 数据库服务实现类
 * 提供分析结果入库和对话记录保存功能
 * 校验文档存在性，批量写入数据
 */
@Service
public class DatabaseServiceImpl implements DatabaseService {

    @Autowired
    private DocInfoDao docInfoDao;

    @Autowired
    private DocAnalysisResultDao docAnalysisResultDao;

    @Autowired
    private ChatHistoryDao chatHistoryDao;

    @Autowired
    private BidProjectDao bidProjectDao;

    @Autowired
    private BidPackageDao bidPackageDao;

    @Autowired
    private BidBasicInfoDao bidBasicInfoDao;

    @Autowired
    private BidEssentialClauseDao bidEssentialClauseDao;

    @Autowired
    private BidBizRequirementDao bidBizRequirementDao;

    @Autowired
    private BidScoreRuleDao bidScoreRuleDao;

    @Autowired
    private DeepSeekService deepSeekService;

    /** JSON对象映射器 */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 保存分析结果到数据库
     * 1. 校验文档存在
     * 2. 构建分析结果实体列表
     * 3. 批量插入到doc_analysis_result表
     * @param request 入库请求
     * @return 写入条数
     */
    @Override
    public int saveAnalysisResults(OutputDbRequest request) {
        /* 校验文档存在 */
        if (docInfoDao.selectById(request.getDocId()) == null) {
            throw new RuntimeException("文档不存在，docId=" + request.getDocId());
        }

        /* 构建分析结果实体列表 */
        List<DocAnalysisResult> results = new ArrayList<>();
        if (request.getResults() != null) {
            for (OutputDbRequest.ResultItem item : request.getResults()) {
                DocAnalysisResult result = new DocAnalysisResult();
                result.setDocId(request.getDocId());
                result.setCategory(item.getCategory());
                result.setContent(item.getContent());
                result.setConfidence(item.getConfidence() != null ? item.getConfidence() : "中");
                results.add(result);
            }
        }

        /* 批量插入 */
        return docAnalysisResultDao.batchInsert(results);
    }

    /**
     * 保存对话记录到数据库
     * 1. 生成会话ID（若未传入）
     * 2. 构建对话历史实体列表
     * 3. 批量插入到chat_history表
     * @param request 保存请求
     * @return 写入条数
     */
    @Override
    public int saveChatHistory(SaveChatRequest request) {
        /* 生成会话ID（若未传入） */
        String sessionId = request.getSessionId();
        if (sessionId == null || sessionId.trim().isEmpty()) {
            sessionId = "sess_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
        }

        /* 构建对话历史实体列表 */
        List<ChatHistory> histories = new ArrayList<>();
        if (request.getMessages() != null) {
            for (SaveChatRequest.MessageItem item : request.getMessages()) {
                ChatHistory history = new ChatHistory();
                history.setSessionId(sessionId);
                history.setRole(item.getRole());
                history.setContent(item.getContent());
                histories.add(history);
            }
        }

        /* 批量插入 */
        return chatHistoryDao.batchInsert(histories);
    }

    /**
     * 提取业务信息并入库（分阶段强制工具调用）
     * 共 4 个 stage，每阶段独立 LLM 调用且强制 tool_choice：
     *   Stage1：强制调用 init_project，写入 bid_project / bid_package / bid_basic_info
     *   Stage2：循环强制调用 save_essential_clause / finish_stage，写入实质性条款
     *   Stage3：循环强制调用 save_biz_requirement / finish_stage，写入商务资质要求
     *   Stage4：循环强制调用 save_score_rule / finish_stage，写入评分细则
     * 每阶段独立 messages 历史，避免 token 累积撑爆 max_tokens
     * @param request 提取请求
     * @return 提取入库结果（含4表写入条数）
     */
    @Override
    public ExtractBusinessResponse extractAndSaveBusiness(ExtractBusinessRequest request) {
        /* 校验文档存在并读取原文 */
        DocInfo docInfo = docInfoDao.selectById(request.getDocId());
        if (docInfo == null) {
            throw new RuntimeException("文档不存在，docId=" + request.getDocId());
        }

        /* 查询已有项目列表 */
        List<BidProject> existingProjects = bidProjectDao.selectAll();
        StringBuilder existingStr = new StringBuilder();
        for (BidProject p : existingProjects) {
            existingStr.append("- id=").append(p.getId()).append(", 名称=").append(p.getProjectName()).append("\n");
        }
        if (existingStr.length() == 0) existingStr.append("（暂无）");

        /* 读取文档原文（截取前30000字符防止超Token） */
        String docContent = docInfo.getContent() != null ? docInfo.getContent() : "";
        if (docContent.length() > 30000) {
            docContent = docContent.substring(0, 30000) + "\n...（已截断）";
        }

        /* 状态上下文（用数组传递引用） */
        final long[] projectIdHolder = {0L};
        final int[] packageCount   = {0};
        final int[] clauseCount    = {0};
        final int[] bizCount       = {0};
        final int[] scoreCount     = {0};
        final boolean[] finished   = {false};
        final List<String> errors  = new ArrayList<>();
        final List<String> packageNames = new ArrayList<>();

        /* Stage1：强制调用 init_project 写入项目基础信息+包+基础信息 */
        runInitStage(request.getDocId(), docContent, existingStr.toString(), request.getMessages(),
                projectIdHolder, packageCount, clauseCount, bizCount, scoreCount, finished, errors, packageNames);

        /* Stage2~4：仅在项目初始化成功后执行 */
        if (projectIdHolder[0] > 0) {
            if (packageNames.isEmpty()) packageNames.add("不分包");

            runDetailStage("save_essential_clause", "实质性条款", docContent, packageNames,
                    request.getDocId(), projectIdHolder, packageCount, clauseCount, bizCount, scoreCount, finished, errors);

            runDetailStage("save_biz_requirement", "商务资质要求", docContent, packageNames,
                    request.getDocId(), projectIdHolder, packageCount, clauseCount, bizCount, scoreCount, finished, errors);

            runDetailStage("save_score_rule", "评分细则", docContent, packageNames,
                    request.getDocId(), projectIdHolder, packageCount, clauseCount, bizCount, scoreCount, finished, errors);
        }

        /* 构建响应 */
        ExtractBusinessResponse response = new ExtractBusinessResponse();
        response.setProjectId(projectIdHolder[0]);
        response.setPackageCount(packageCount[0]);
        response.setClauseCount(clauseCount[0]);
        response.setBizCount(bizCount[0]);
        response.setScoreCount(scoreCount[0]);
        response.setBasicResult(projectIdHolder[0] > 0
                ? "ok：项目入库，包数量=" + packageCount[0]
                : "error：项目未初始化（AI未调用 init_project）");
        response.setClauseResult(buildStepResult("save_essential_clause", errors, clauseCount[0], "实质性条款"));
        response.setBizResult(buildStepResult("save_biz_requirement", errors, bizCount[0], "商务资质要求"));
        response.setScoreResult(buildStepResult("save_score_rule", errors, scoreCount[0], "评分细则"));
        response.setErrors(new ArrayList<>(errors));
        return response;
    }

    /**
     * Stage1：项目基础信息入库阶段
     * 强制 tool_choice 指定 init_project，最多重试 3 次
     * 成功后从 packages_json 提取包名给后续 stage 使用
     */
    private void runInitStage(Long docId, String docContent, String existingProjects,
                              List<Map<String, String>> requestMessages,
                              long[] projectIdHolder, int[] packageCount,
                              int[] clauseCount, int[] bizCount, int[] scoreCount,
                              boolean[] finished, List<String> errors, List<String> packageNames) {
        List<Map<String, Object>> messages = new ArrayList<>();
        Map<String, Object> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", buildInitStagePrompt(existingProjects, docContent, requestMessages));
        messages.add(userMsg);

        List<Map<String, Object>> tools = new ArrayList<>();
        tools.add(buildToolByName("init_project"));

        /* tool_choice = "required"：必须调用工具，由于工具集只含 init_project 等同于强制调用它。
         * deepseek-reasoner 不支持指定具体函数的 tool_choice，但支持 "required"。 */
        int maxRounds = 3;
        for (int i = 0; i < maxRounds; i++) {
            JsonNode aiMsg;
            try {
                aiMsg = deepSeekService.chatWithTools(messages, tools, "required");
            } catch (Exception e) {
                errors.add("init_project AI调用失败：" + e.getMessage());
                return;
            }

            JsonNode toolCalls = appendAssistantMessage(messages, aiMsg);
            if (toolCalls == null || toolCalls.size() == 0) {
                String aiText = aiMsg.has("content") && !aiMsg.get("content").isNull() ? aiMsg.get("content").asText() : "";
                String snippet = aiText.length() > 200 ? aiText.substring(0, 200) + "..." : aiText;
                errors.add("init_project Stage round " + i + " 未返回 tool_calls，AI content=" + snippet);
                System.out.println("[InitStage NoToolCall] round=" + i + " content=" + snippet);
                continue;
            }

            for (JsonNode tc : toolCalls) {
                String tcId = tc.get("id").asText();
                String name = tc.get("function").get("name").asText();
                String argsStr = tc.get("function").get("arguments").asText();
                System.out.println("[InitStage ToolCall] " + name + " args=" + argsStr);

                String result;
                try {
                    JsonNode args = objectMapper.readTree(argsStr);
                    if ("init_project".equals(name)) {
                        result = executeTool(name, args, docId, projectIdHolder, packageCount,
                                clauseCount, bizCount, scoreCount, finished);
                        /* 收集包名供后续 stage 使用 */
                        if (args.has("packages_json") && !args.get("packages_json").isNull()) {
                            try {
                                JsonNode pkgs = objectMapper.readTree(args.get("packages_json").asText());
                                if (pkgs.isArray()) {
                                    for (JsonNode pkgNode : pkgs) {
                                        String pn = getTextOrNull(pkgNode, "package_name");
                                        if (pn != null && !pn.isEmpty()) packageNames.add(pn);
                                    }
                                }
                            } catch (Exception ignore) { /* 包名解析失败不影响主流程 */ }
                        }
                    } else {
                        result = "ERROR：当前阶段只允许调用 init_project";
                    }
                } catch (Exception e) {
                    result = "ERROR：" + e.getMessage();
                    errors.add(name + " 失败：" + e.getMessage());
                }
                System.out.println("[InitStage ToolResult] " + result);
                appendToolMessage(messages, tcId, result);
            }

            if (projectIdHolder[0] > 0) return;
        }
    }

    /**
     * Stage2~4：明细数据入库阶段（实质性条款 / 商务资质 / 评分细则共用）
     * 工具集仅含 saveToolName + finish_stage，tool_choice = "required"
     * AI 调用 finish_stage 时退出，最多 30 轮
     */
    private void runDetailStage(String saveToolName, String label, String docContent,
                                List<String> packageNames, Long docId,
                                long[] projectIdHolder, int[] packageCount,
                                int[] clauseCount, int[] bizCount, int[] scoreCount,
                                boolean[] finished, List<String> errors) {
        List<Map<String, Object>> messages = new ArrayList<>();
        Map<String, Object> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", buildDetailStagePrompt(saveToolName, label, docContent, packageNames, projectIdHolder[0]));
        messages.add(userMsg);

        List<Map<String, Object>> tools = new ArrayList<>();
        tools.add(buildToolByName(saveToolName));
        tools.add(buildToolByName("finish_stage"));

        boolean stageDone = false;
        int maxIterations = 30;
        int noToolRounds = 0;
        int beforeCount = countOfStage(saveToolName, clauseCount, bizCount, scoreCount);

        for (int i = 0; i < maxIterations && !stageDone; i++) {
            JsonNode aiMsg;
            try {
                aiMsg = deepSeekService.chatWithTools(messages, tools, "required");
            } catch (Exception e) {
                errors.add(saveToolName + " AI调用失败：" + e.getMessage());
                break;
            }

            JsonNode toolCalls = appendAssistantMessage(messages, aiMsg);

            if (toolCalls == null || toolCalls.size() == 0) {
                noToolRounds++;
                if (noToolRounds >= 2) break;
                Map<String, Object> retry = new HashMap<>();
                retry.put("role", "user");
                retry.put("content", "请继续调用 " + saveToolName + " 提取下一条；如果已经全部提取完成，请调用 finish_stage 结束本阶段。");
                messages.add(retry);
                continue;
            }
            noToolRounds = 0;

            for (JsonNode tc : toolCalls) {
                String tcId = tc.get("id").asText();
                String name = tc.get("function").get("name").asText();
                String argsStr = tc.get("function").get("arguments").asText();
                System.out.println("[" + saveToolName + " ToolCall] " + name + " args=" + argsStr);

                String result;
                try {
                    JsonNode args = objectMapper.readTree(argsStr);
                    if (saveToolName.equals(name)) {
                        result = executeTool(name, args, docId, projectIdHolder, packageCount,
                                clauseCount, bizCount, scoreCount, finished);
                    } else if ("finish_stage".equals(name)) {
                        stageDone = true;
                        int after = countOfStage(saveToolName, clauseCount, bizCount, scoreCount);
                        result = "OK：阶段已结束，本阶段共写入 " + (after - beforeCount) + " 条" + label + "。";
                    } else {
                        result = "ERROR：当前阶段只允许调用 " + saveToolName + " 或 finish_stage";
                    }
                } catch (Exception e) {
                    result = "ERROR：" + e.getMessage();
                    errors.add(name + " 失败：" + e.getMessage());
                }
                System.out.println("[" + saveToolName + " ToolResult] " + result);
                appendToolMessage(messages, tcId, result);

                if (stageDone) break;
            }
        }
    }

    /**
     * 把 AI 的 assistant 消息追加到 messages 列表，返回其中的 tool_calls 节点
     */
    private JsonNode appendAssistantMessage(List<Map<String, Object>> messages, JsonNode aiMsg) {
        Map<String, Object> assistantMsg = new HashMap<>();
        assistantMsg.put("role", "assistant");
        assistantMsg.put("content", aiMsg.has("content") && !aiMsg.get("content").isNull() ? aiMsg.get("content").asText() : null);
        JsonNode toolCalls = aiMsg.get("tool_calls");
        if (toolCalls != null && toolCalls.isArray() && toolCalls.size() > 0) {
            List<Object> tcList = new ArrayList<>();
            for (JsonNode tc : toolCalls) {
                tcList.add(objectMapper.convertValue(tc, Map.class));
            }
            assistantMsg.put("tool_calls", tcList);
        }
        messages.add(assistantMsg);
        return (toolCalls != null && toolCalls.isArray()) ? toolCalls : null;
    }

    /**
     * 把工具执行结果作为 tool 消息追加到 messages 列表
     */
    private void appendToolMessage(List<Map<String, Object>> messages, String toolCallId, String content) {
        Map<String, Object> toolResult = new HashMap<>();
        toolResult.put("role", "tool");
        toolResult.put("tool_call_id", toolCallId);
        toolResult.put("content", content);
        messages.add(toolResult);
    }

    /**
     * 取当前 stage 对应的计数器值（用于反馈给 AI）
     */
    private int countOfStage(String saveToolName, int[] clauseCount, int[] bizCount, int[] scoreCount) {
        switch (saveToolName) {
            case "save_essential_clause": return clauseCount[0];
            case "save_biz_requirement":  return bizCount[0];
            case "save_score_rule":       return scoreCount[0];
            default: return 0;
        }
    }

    /**
     * Stage1：项目基础信息阶段提示词。
     * 此阶段被 tool_choice 强制调用 init_project，因此 prompt 仅说明字段要求，不强调流程。
     */
    private String buildInitStagePrompt(String existingProjectsText, String docContent, List<Map<String, String>> requestMessages) {
        return "你是招投标文件结构化入库专家。当前阶段必须调用 init_project 把项目基础信息和分包列表写入数据库。\n\n" +
                "参数填写要求：\n" +
                "- 写入项目名称、采购人、代理机构、预算、报名/磋商时间、开标时间、投标截止时间、保证金、供应商资格、服务/合同期限、付款方式、项目范围、评审办法。\n" +
                "- 通过 packages_json 写入全部包；多包项目必须逐包写入；未分包则 packages_json=[]，后续阶段 package_name 填“不分包”。\n" +
                "- 已有项目列表中若有名称匹配的项目，match_project_id 填已有 id；否则填 0。\n\n" +
                "已有项目列表：\n" + existingProjectsText +
                "\n\n【页面对话/AI分析结果】\n" + buildMessageContext(requestMessages) +
                "\n\n【招标文件原文】\n" + docContent;
    }

    /**
     * Stage2~4：明细入库阶段提示词（实质性条款 / 商务资质 / 评分细则共用）。
     * 此阶段工具集仅含 saveToolName + finish_stage，tool_choice = required。
     */
    private String buildDetailStagePrompt(String saveToolName, String label, String docContent,
                                          List<String> packageNames, long projectId) {
        String pkgJoin = (packageNames == null || packageNames.isEmpty()) ? "不分包" : String.join("、", packageNames);
        String detailGuide;
        if ("save_essential_clause".equals(saveToolName)) {
            detailGuide = "提取所有实质性条款（否决性 / 硬性约束 / 实质性响应）：供应商资格、符合性审查、无效投标 / 废标、签章密封、报价限制、服务期、付款、保证金、合同关键要求等。" +
                    "不能因为没有标题叫“实质性条款”就跳过，按语义归类。通常 5~30 条；每条单独调用 save_essential_clause；编号 E001/E002...。";
        } else if ("save_biz_requirement".equals(saveToolName)) {
            detailGuide = "提取所有商务资质要求：企业资质、人员资质、业绩、财务、信誉、联合体、中小企业、不得转包分包、商务限制、特定资格条件等。" +
                    "通常 3~20 条；每条单独调用 save_biz_requirement；编号 B001/B002...。";
        } else {
            detailGuide = "提取评分表中的每一个评分项、评分因素、评分内容和分值；score_value 只填数字（“最高20分 / 0~20分”填 20）。" +
                    "通常 5~30 条；每条单独调用 save_score_rule；编号 S001/S002...。";
        }
        return "你是招投标文件结构化入库专家。当前阶段只能调用 " + saveToolName + " 或 finish_stage。\n\n" +
                "目标：" + detailGuide + "\n\n" +
                "项目id=" + projectId + "，包列表=" + pkgJoin + "。" +
                "每条明细的 package_name 必须从这个包列表中取（不分包项目填“不分包”）。\n" +
                "字段约束：source_chapter 精确到小节；source_page 不明确时填空字符串（不得编造页码）；origin_text 摘录原文 10~50 字；rel_* 关联编号若找不到则填空字符串。\n" +
                "每条都必须单独调用一次 " + saveToolName + "，提取完成后必须调用 finish_stage 结束本阶段。\n\n" +
                "【招标文件原文】\n" + docContent;
    }

    /**
     * 提取请求中的消息上下文，避免过长。
     */
    private String buildMessageContext(List<Map<String, String>> requestMessages) {
        if (requestMessages == null || requestMessages.isEmpty()) {
            return "（无）";
        }
        StringBuilder sb = new StringBuilder();
        for (Map<String, String> msg : requestMessages) {
            if (msg == null) continue;
            String role = msg.getOrDefault("role", "unknown");
            String content = trimForPrompt(msg.getOrDefault("content", ""), 4000);
            if (content.trim().isEmpty()) continue;
            sb.append(role).append(": ").append(content).append("\n");
            if (sb.length() > 12000) {
                sb.append("...（对话上下文已截断）");
                break;
            }
        }
        return sb.length() == 0 ? "（无）" : sb.toString();
    }

    private String trimForPrompt(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength) + "\n...（已截断）";
    }

    private String buildStepResult(String toolName, List<String> errors, int count, String label) {
        String state = errors.stream().anyMatch(s -> s.startsWith(toolName)) || count <= 0 ? "warn" : "ok";
        return state + "：已写入 " + count + " 条" + label;
    }

    /**
     * 按名构建 Function Calling 工具定义（OpenAI tools 格式）。
     * 各 stage 只暴露当前需要的工具，最大化收敛 LLM 决策范围。
     * @param name 工具名：init_project / save_essential_clause / save_biz_requirement / save_score_rule / finish_stage
     * @return OpenAI 格式的 tool 定义 Map
     */
    private Map<String, Object> buildToolByName(String name) {
        switch (name) {
            case "init_project":
                return buildTool("init_project",
                        "初始化项目，写入 bid_project / bid_package / bid_basic_info。每次提取流程必须调用一次。",
                        new String[][]{
                                {"match_project_id", "integer", "若与已有项目名称匹配则填对应id，否则填0"},
                                {"project_name", "string", "项目名称"},
                                {"purchaser", "string", "采购人"},
                                {"agent", "string", "采购代理机构"},
                                {"budget", "string", "项目预算"},
                                {"signup_time", "string", "报名/磋商时间"},
                                {"open_time", "string", "开标时间"},
                                {"deadline", "string", "投标截止时间"},
                                {"deposit", "string", "保证金"},
                                {"qualification", "string", "供应商资格要求"},
                                {"period", "string", "服务/合同期限"},
                                {"pay_method", "string", "付款方式"},
                                {"project_scope", "string", "项目范围/概况"},
                                {"eval_method", "string", "评审办法"},
                                {"packages_json", "string", "分包JSON字符串，格式 [{\"package_name\":\"\",\"package_budget\":\"\",\"service_content\":\"\"}]，不分包则传 []"}
                        },
                        new String[]{"project_name"});

            case "save_essential_clause":
                return buildTool("save_essential_clause",
                        "保存一条实质性条款（否决性/硬性约束/实质性响应）。每次只能保存一条；多条需多次调用。",
                        new String[][]{
                                {"package_name", "string", "所属包名（不分包填'不分包'）"},
                                {"clause_no", "string", "条款编号 E001/E002..."},
                                {"clause_type", "string", "条款类型：否决性、硬性约束、实质性响应"},
                                {"clause_content", "string", "条款内容"},
                                {"require_content", "string", "投标人须满足的具体要求"},
                                {"source_chapter", "string", "来源章节（精确到小节）"},
                                {"source_page", "string", "来源页码 P+数字 如P23"},
                                {"origin_text", "string", "原文摘录10~50字"}
                        },
                        new String[]{"clause_no", "clause_type", "clause_content", "package_name"});

            case "save_biz_requirement":
                return buildTool("save_biz_requirement",
                        "保存一条商务资质要求。每次只能保存一条；多条需多次调用。",
                        new String[][]{
                                {"package_name", "string", "所属包名"},
                                {"req_no", "string", "要求编号 B001/B002..."},
                                {"req_category", "string", "类别：企业资质/人员资质/业绩/财务/商务限制"},
                                {"req_content", "string", "具体要求内容"},
                                {"level_desc", "string", "等级/标准"},
                                {"rel_score_no", "string", "关联评分项编号"},
                                {"source_chapter", "string", "来源章节"},
                                {"source_page", "string", "来源页码"},
                                {"origin_text", "string", "原文摘录10~50字"}
                        },
                        new String[]{"req_no", "req_category", "req_content", "package_name"});

            case "save_score_rule":
                return buildTool("save_score_rule",
                        "保存一条评分细则。每次只能保存一条；多条需多次调用。",
                        new String[][]{
                                {"package_name", "string", "所属包名"},
                                {"score_no", "string", "评分项编号 S001/S002..."},
                                {"score_factor", "string", "评分因素"},
                                {"score_content", "string", "评分标准描述"},
                                {"score_value", "integer", "分值"},
                                {"rel_biz_no", "string", "关联资质要求编号"},
                                {"rel_person_no", "string", "关联人员要求编号"},
                                {"rel_perf_no", "string", "关联业绩要求编号"},
                                {"source_chapter", "string", "来源章节"},
                                {"source_page", "string", "来源页码"},
                                {"origin_text", "string", "原文摘录10~50字"}
                        },
                        new String[]{"score_no", "score_factor", "score_content", "package_name"});

            case "finish_stage":
                return buildTool("finish_stage",
                        "当前阶段全部数据已经提取完毕，调用此工具结束本阶段。",
                        new String[][]{
                                {"summary", "string", "本阶段提取总结，例如：本阶段共提取15条实质性条款"}
                        },
                        new String[]{});

            default:
                throw new RuntimeException("未知工具 " + name);
        }
    }

    /**
     * 构造一个 OpenAI 格式的 tool 定义
     */
    private Map<String, Object> buildTool(String name, String description, String[][] params, String[] required) {
        Map<String, Object> tool = new HashMap<>();
        tool.put("type", "function");
        Map<String, Object> func = new LinkedHashMap<>();
        func.put("name", name);
        func.put("description", description);
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("type", "object");
        Map<String, Object> properties = new LinkedHashMap<>();
        for (String[] p : params) {
            Map<String, Object> prop = new LinkedHashMap<>();
            prop.put("type", p[1]);
            prop.put("description", p[2]);
            properties.put(p[0], prop);
        }
        parameters.put("properties", properties);
        parameters.put("required", required);
        func.put("parameters", parameters);
        tool.put("function", func);
        return tool;
    }

    /**
     * 执行 AI 通过 Function Calling 调用的工具，把数据真正写入数据库。
     * 返回字符串作为 tool 消息内容，反馈给 AI 下一轮决策。
     */
    private String executeTool(String name, JsonNode args, Long docId,
                                long[] projectIdHolder, int[] packageCount,
                                int[] clauseCount, int[] bizCount, int[] scoreCount,
                                boolean[] finished) {
        switch (name) {
            case "init_project": {
                long pid = args.has("match_project_id") ? args.get("match_project_id").asLong() : 0L;
                BidProject bp = new BidProject();
                bp.setDocId(docId);
                bp.setProjectName(getTextOrNull(args, "project_name"));
                bp.setPurchaser(getTextOrNull(args, "purchaser"));
                bp.setAgent(getTextOrNull(args, "agent"));
                bp.setBudget(getTextOrNull(args, "budget"));
                bp.setDeadline(getTextOrNull(args, "deadline"));
                bp.setDeposit(getTextOrNull(args, "deposit"));
                bp.setQualification(getTextOrNull(args, "qualification"));
                bp.setServicePeriod(getTextOrNull(args, "period"));
                bp.setEvalMethod(getTextOrNull(args, "eval_method"));

                if (pid > 0) {
                    bp.setId(pid);
                    bidProjectDao.update(bp);
                    bidPackageDao.deleteByProjectId(pid);
                } else {
                    bidProjectDao.insert(bp);
                    pid = bp.getId();
                }
                projectIdHolder[0] = pid;

                /* 解析并写入 packages_json */
                if (args.has("packages_json") && !args.get("packages_json").isNull()) {
                    try {
                        JsonNode pkgs = objectMapper.readTree(args.get("packages_json").asText());
                        if (pkgs.isArray()) {
                            for (JsonNode pkgNode : pkgs) {
                                BidPackage pkg = new BidPackage();
                                pkg.setProjectId(pid);
                                pkg.setPackageName(getTextOrNull(pkgNode, "package_name"));
                                pkg.setPackageBudget(getTextOrNull(pkgNode, "package_budget"));
                                pkg.setServiceContent(getTextOrNull(pkgNode, "service_content"));
                                bidPackageDao.insert(pkg);
                                packageCount[0]++;
                            }
                        }
                    } catch (Exception ignore) {
                        /* packages_json 解析失败忽略，不影响主流程 */
                    }
                }

                /* 写入 bid_basic_info */
                BidBasicInfo bi = new BidBasicInfo();
                bi.setProjectId(pid);
                bi.setProjectName(getTextOrNull(args, "project_name"));
                bi.setPurchaser(getTextOrNull(args, "purchaser"));
                bi.setAgent(getTextOrNull(args, "agent"));
                bi.setSignupTime(getTextOrNull(args, "signup_time"));
                bi.setOpenTime(getTextOrNull(args, "open_time"));
                bi.setBudget(getTextOrNull(args, "budget"));
                bi.setPeriod(getTextOrNull(args, "period"));
                bi.setPayMethod(getTextOrNull(args, "pay_method"));
                bi.setProjectScope(getTextOrNull(args, "project_scope"));
                BidBasicInfo existing = bidBasicInfoDao.selectByProjectId(pid);
                if (existing != null) bidBasicInfoDao.update(bi);
                else bidBasicInfoDao.insert(bi);

                return "OK：项目已初始化 project_id=" + pid + "，分包数量=" + packageCount[0]
                        + "。当前状态：实质性条款=" + clauseCount[0] + "，商务资质要求=" + bizCount[0] + "，评分细则=" + scoreCount[0]
                        + "。必须继续调用 save_essential_clause，之后调用 save_biz_requirement、save_score_rule，三类明细都大于0后才能 finish。";
            }
            case "save_essential_clause": {
                if (projectIdHolder[0] <= 0) return "ERROR：请先调用 init_project";
                BidEssentialClause clause = new BidEssentialClause();
                clause.setProjectId(projectIdHolder[0]);
                clause.setPackageName(getTextOrNull(args, "package_name"));
                clause.setClauseNo(getTextOrNull(args, "clause_no"));
                clause.setClauseType(getTextOrNull(args, "clause_type"));
                clause.setClauseContent(getTextOrNull(args, "clause_content"));
                clause.setRequireContent(getTextOrNull(args, "require_content"));
                clause.setSourceChapter(getTextOrNull(args, "source_chapter"));
                clause.setSourcePage(getTextOrNull(args, "source_page"));
                clause.setOriginText(getTextOrNull(args, "origin_text"));
                bidEssentialClauseDao.batchInsert(java.util.Collections.singletonList(clause));
                clauseCount[0]++;
                return "OK：条款 #" + clauseCount[0] + " (" + (getTextOrNull(args, "clause_no") == null ? "" : args.get("clause_no").asText()) + ") 已写入。"
                        + "当前状态：实质性条款=" + clauseCount[0] + "，商务资质要求=" + bizCount[0] + "，评分细则=" + scoreCount[0]
                        + "。未完成时继续调用缺失步骤的 MCP 工具。";
            }
            case "save_biz_requirement": {
                if (projectIdHolder[0] <= 0) return "ERROR：请先调用 init_project";
                BidBizRequirement req = new BidBizRequirement();
                req.setProjectId(projectIdHolder[0]);
                req.setPackageName(getTextOrNull(args, "package_name"));
                req.setReqNo(getTextOrNull(args, "req_no"));
                req.setReqCategory(getTextOrNull(args, "req_category"));
                req.setReqContent(getTextOrNull(args, "req_content"));
                req.setLevelDesc(getTextOrNull(args, "level_desc"));
                req.setRelScoreNo(getTextOrNull(args, "rel_score_no"));
                req.setSourceChapter(getTextOrNull(args, "source_chapter"));
                req.setSourcePage(getTextOrNull(args, "source_page"));
                req.setOriginText(getTextOrNull(args, "origin_text"));
                bidBizRequirementDao.batchInsert(java.util.Collections.singletonList(req));
                bizCount[0]++;
                return "OK：商务要求 #" + bizCount[0] + " (" + (getTextOrNull(args, "req_no") == null ? "" : args.get("req_no").asText()) + ") 已写入。"
                        + "当前状态：实质性条款=" + clauseCount[0] + "，商务资质要求=" + bizCount[0] + "，评分细则=" + scoreCount[0]
                        + "。未完成时继续调用缺失步骤的 MCP 工具。";
            }
            case "save_score_rule": {
                if (projectIdHolder[0] <= 0) return "ERROR：请先调用 init_project";
                BidScoreRule rule = new BidScoreRule();
                rule.setProjectId(projectIdHolder[0]);
                rule.setPackageName(getTextOrNull(args, "package_name"));
                rule.setScoreNo(getTextOrNull(args, "score_no"));
                rule.setScoreFactor(getTextOrNull(args, "score_factor"));
                rule.setScoreContent(getTextOrNull(args, "score_content"));
                rule.setScoreValue(args.has("score_value") && !args.get("score_value").isNull() ? args.get("score_value").asInt() : null);
                rule.setRelBizNo(getTextOrNull(args, "rel_biz_no"));
                rule.setRelPersonNo(getTextOrNull(args, "rel_person_no"));
                rule.setRelPerfNo(getTextOrNull(args, "rel_perf_no"));
                rule.setSourceChapter(getTextOrNull(args, "source_chapter"));
                rule.setSourcePage(getTextOrNull(args, "source_page"));
                rule.setOriginText(getTextOrNull(args, "origin_text"));
                bidScoreRuleDao.batchInsert(java.util.Collections.singletonList(rule));
                scoreCount[0]++;
                return "OK：评分项 #" + scoreCount[0] + " (" + (getTextOrNull(args, "score_no") == null ? "" : args.get("score_no").asText()) + ") 已写入。"
                        + "当前状态：实质性条款=" + clauseCount[0] + "，商务资质要求=" + bizCount[0] + "，评分细则=" + scoreCount[0]
                        + "。三类明细都大于0后才允许调用 finish。";
            }
            default:
                return "ERROR：未知工具 " + name;
        }
    }

    /**
     * 分页查询项目列表（含包信息和4表数据）
     * 1. 查询总条数，计算总页数
     * 2. 分页查询当前页项目
     * 3. 遍历项目查询其包列表和4张表数据
     * 4. 组装返回结果
     */
    @Override
    public Map<String, Object> getProjectList(int page, int size) {
        /* 查询总条数 */
        int total = bidProjectDao.countAll();
        int totalPages = (total + size - 1) / size;

        /* 分页查询当前页项目 */
        int offset = (page - 1) * size;
        List<BidProject> projects = bidProjectDao.selectPage(offset, size);

        /* 遍历项目，查询包列表和4张表数据，组装结果 */
        List<Map<String, Object>> projectList = new ArrayList<>();
        for (BidProject p : projects) {
            Map<String, Object> projectMap = new LinkedHashMap<>();
            projectMap.put("id", p.getId());
            projectMap.put("projectName", p.getProjectName());
            projectMap.put("budget", p.getBudget());
            projectMap.put("purchaser", p.getPurchaser());
            projectMap.put("agent", p.getAgent());
            projectMap.put("deadline", p.getDeadline());
            projectMap.put("deposit", p.getDeposit());
            projectMap.put("qualification", p.getQualification());
            projectMap.put("servicePeriod", p.getServicePeriod());
            projectMap.put("evalMethod", p.getEvalMethod());
            projectMap.put("extData", parseExtData(p.getExtData()));
            projectMap.put("createdAt", p.getCreatedAt() != null ? p.getCreatedAt().toString() : null);

            /* 查询该项目的包列表 */
            List<BidPackage> packages = bidPackageDao.selectByProjectId(p.getId());
            List<Map<String, Object>> packageList = new ArrayList<>();
            for (BidPackage pkg : packages) {
                Map<String, Object> pkgMap = new LinkedHashMap<>();
                pkgMap.put("id", pkg.getId());
                pkgMap.put("packageName", pkg.getPackageName());
                pkgMap.put("packageBudget", pkg.getPackageBudget());
                pkgMap.put("serviceContent", pkg.getServiceContent());
                pkgMap.put("extData", parseExtData(pkg.getExtData()));
                packageList.add(pkgMap);
            }
            projectMap.put("packages", packageList);

            /* 查询4张表数据 */
            projectMap.put("basicInfo", buildBasicInfoMap(bidBasicInfoDao.selectByProjectId(p.getId())));
            projectMap.put("clauses", buildClauseList(bidEssentialClauseDao.selectByProjectId(p.getId())));
            projectMap.put("bizRequirements", buildBizReqList(bidBizRequirementDao.selectByProjectId(p.getId())));
            projectMap.put("scoreRules", buildScoreRuleList(bidScoreRuleDao.selectByProjectId(p.getId())));

            projectList.add(projectMap);
        }

        /* 组装分页结果 */
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("totalPages", totalPages);
        result.put("projects", projectList);
        return result;
    }

    /**
     * 查询项目4表详情
     * 按projectId查询bid_basic_info、bid_essential_clause、bid_biz_requirement、bid_score_rule
     * @param projectId 项目ID
     * @return 4表详情数据（含basicInfo/clauses/bizRequirements/scoreRules）
     */
    @Override
    public Map<String, Object> getProjectDetail(Long projectId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("basicInfo", buildBasicInfoMap(bidBasicInfoDao.selectByProjectId(projectId)));
        result.put("clauses", buildClauseList(bidEssentialClauseDao.selectByProjectId(projectId)));
        result.put("bizRequirements", buildBizReqList(bidBizRequirementDao.selectByProjectId(projectId)));
        result.put("scoreRules", buildScoreRuleList(bidScoreRuleDao.selectByProjectId(projectId)));
        return result;
    }

    /**
     * 构建基础信息Map（用于前端展示）
     * 将BidBasicInfo实体转为前端友好的Map结构
     * @param info 基础信息实体
     * @return Map结构数据，null时返回空Map
     */
    private Map<String, Object> buildBasicInfoMap(BidBasicInfo info) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (info == null) return map;
        map.put("id", info.getId());
        map.put("projectId", info.getProjectId());
        map.put("projectName", info.getProjectName());
        map.put("purchaser", info.getPurchaser());
        map.put("agent", info.getAgent());
        map.put("signupTime", info.getSignupTime());
        map.put("openTime", info.getOpenTime());
        map.put("budget", info.getBudget());
        map.put("period", info.getPeriod());
        map.put("payMethod", info.getPayMethod());
        map.put("projectScope", info.getProjectScope());
        map.put("sourceProjectName", info.getSourceProjectName());
        map.put("sourceBudget", info.getSourceBudget());
        map.put("sourcePayMethod", info.getSourcePayMethod());
        map.put("createdAt", info.getCreatedAt() != null ? info.getCreatedAt().toString() : null);
        return map;
    }

    /**
     * 构建实质性条款列表Map
     * @param clauses 条款实体列表
     * @return Map列表
     */
    private List<Map<String, Object>> buildClauseList(List<BidEssentialClause> clauses) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (clauses == null) return list;
        for (BidEssentialClause c : clauses) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", c.getId());
            map.put("packageName", c.getPackageName());
            map.put("clauseNo", c.getClauseNo());
            map.put("clauseType", c.getClauseType());
            map.put("clauseContent", c.getClauseContent());
            map.put("requireContent", c.getRequireContent());
            map.put("sourceChapter", c.getSourceChapter());
            map.put("sourcePage", c.getSourcePage());
            map.put("originText", c.getOriginText());
            map.put("createdAt", c.getCreatedAt() != null ? c.getCreatedAt().toString() : null);
            list.add(map);
        }
        return list;
    }

    /**
     * 构建商务资质要求列表Map
     * @param requirements 商务要求实体列表
     * @return Map列表
     */
    private List<Map<String, Object>> buildBizReqList(List<BidBizRequirement> requirements) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (requirements == null) return list;
        for (BidBizRequirement r : requirements) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", r.getId());
            map.put("packageName", r.getPackageName());
            map.put("reqNo", r.getReqNo());
            map.put("reqCategory", r.getReqCategory());
            map.put("reqContent", r.getReqContent());
            map.put("levelDesc", r.getLevelDesc());
            map.put("relScoreNo", r.getRelScoreNo());
            map.put("sourceChapter", r.getSourceChapter());
            map.put("sourcePage", r.getSourcePage());
            map.put("originText", r.getOriginText());
            map.put("createdAt", r.getCreatedAt() != null ? r.getCreatedAt().toString() : null);
            list.add(map);
        }
        return list;
    }

    /**
     * 构建商务评分细则列表Map
     * @param scoreRules 评分细则实体列表
     * @return Map列表
     */
    private List<Map<String, Object>> buildScoreRuleList(List<BidScoreRule> scoreRules) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (scoreRules == null) return list;
        for (BidScoreRule r : scoreRules) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", r.getId());
            map.put("packageName", r.getPackageName());
            map.put("scoreNo", r.getScoreNo());
            map.put("scoreFactor", r.getScoreFactor());
            map.put("scoreContent", r.getScoreContent());
            map.put("scoreValue", r.getScoreValue());
            map.put("relBizNo", r.getRelBizNo());
            map.put("relPersonNo", r.getRelPersonNo());
            map.put("relPerfNo", r.getRelPerfNo());
            map.put("sourceChapter", r.getSourceChapter());
            map.put("sourcePage", r.getSourcePage());
            map.put("originText", r.getOriginText());
            map.put("createdAt", r.getCreatedAt() != null ? r.getCreatedAt().toString() : null);
            list.add(map);
        }
        return list;
    }

    /**
     * 解析ext_data JSON字符串为对象
     * 如果解析失败则返回原始字符串
     */
    private Object parseExtData(String extData) {
        if (extData == null || extData.isEmpty()) return null;
        try {
            return objectMapper.readValue(extData, Object.class);
        } catch (Exception e) {
            return extData;
        }
    }

    /**
     * 安全获取JSON节点文本值
     */
    private String getTextOrNull(JsonNode node, String field) {
        if (node == null || !node.has(field)) return null;
        JsonNode child = node.get(field);
        if (child.isObject() || child.isArray()) {
            return child.toString();
        }
        return child.asText();
    }
}
