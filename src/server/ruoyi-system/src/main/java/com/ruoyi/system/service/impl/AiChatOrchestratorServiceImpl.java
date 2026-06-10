package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.ruoyi.system.component.AiChatEventWriter;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.uuid.SnowflakeIdUtils;
import com.ruoyi.system.component.AiChatModelRouter;
import com.ruoyi.system.component.AiChatStreamCallback;
import com.ruoyi.system.component.AiChatStreamTask;
import com.ruoyi.system.component.AiChatStreamTaskRegistry;
import com.ruoyi.system.domain.BidAiChatMessage;
import com.ruoyi.system.domain.BidAiChatSession;
import com.ruoyi.system.domain.BidParseResult;
import com.ruoyi.system.domain.RagKnowledgeBase;
import com.ruoyi.system.domain.dto.AiChatSendRequest;
import com.ruoyi.system.domain.dto.AiChatSessionDTO;
import com.ruoyi.system.domain.vo.AiChatRagRefVO;
import com.ruoyi.system.domain.vo.MountVO;
import com.ruoyi.system.domain.vo.SearchResultVO;
import com.ruoyi.system.mapper.RagKnowledgeBaseMapper;
import com.ruoyi.system.service.IAiChatOrchestratorService;
import com.ruoyi.system.service.IAiExternalClient;
import com.ruoyi.system.service.IBidAiChatMessageService;
import com.ruoyi.system.service.IBidAiChatSessionService;
import com.ruoyi.system.service.IBidParseResultService;
import com.ruoyi.system.service.IProjectMountService;
import com.ruoyi.system.service.IRagKnowledgeService;

/**
 * AI 助手问答编排服务实现
 * 串联解析上下文、RAG 检索、多模型流式生成与会话持久化
 */
@Service
public class AiChatOrchestratorServiceImpl implements IAiChatOrchestratorService
{
    private static final Logger log = LoggerFactory.getLogger(AiChatOrchestratorServiceImpl.class);

    /** 上下文模式：当前解析文件 */
    private static final String CONTEXT_MODE_FILE = "file";

    /** 上下文模式：全局对话 */
    private static final String CONTEXT_MODE_GLOBAL = "global";

    /** 解析完成状态，file 模式阻断校验（BR-002） */
    private static final String PARSE_STATUS_PARSED = "parsed";

    /** 默认模型 */
    private static final String DEFAULT_MODEL = "deepseek";

    /** 多轮上下文最大条数 */
    private static final int MAX_HISTORY = 20;

    /** RAG 检索 Top-K */
    private static final int RAG_TOP_K = 5;

    /** 会话标题最大长度 */
    private static final int MAX_TITLE_LEN = 50;

    /** 解析摘要最大长度 */
    private static final int MAX_PARSE_CONTEXT_LEN = 3000;

    @Autowired
    private IBidAiChatSessionService sessionService;

    @Autowired
    private IBidAiChatMessageService messageService;

    @Autowired
    private IBidParseResultService parseResultService;

    @Autowired
    private IProjectMountService projectMountService;

    @Autowired
    private IRagKnowledgeService ragKnowledgeService;

    @Autowired
    private RagKnowledgeBaseMapper ragKnowledgeBaseMapper;

    @Autowired
    private IAiExternalClient aiExternalClient;

    @Autowired
    private AiChatModelRouter chatModelRouter;

    @Autowired
    private AiChatStreamTaskRegistry taskRegistry;

    /**
     * 创建空白会话
     */
    @Override
    public BidAiChatSession createSession(AiChatSessionDTO dto, Long userId)
    {
        if (dto.getProjectId() == null)
        {
            throw new ServiceException("项目ID不能为空");
        }
        BidAiChatSession session = new BidAiChatSession();
        session.setId(SnowflakeIdUtils.nextId());
        session.setProjectId(dto.getProjectId());
        session.setUserId(userId);
        session.setParseResultId(dto.getParseResultId());
        session.setContextMode(StringUtils.hasText(dto.getContextMode()) ? dto.getContextMode() : CONTEXT_MODE_FILE);
        session.setModelCode(StringUtils.hasText(dto.getModelCode()) ? dto.getModelCode() : DEFAULT_MODEL);
        session.setTitle(StringUtils.hasText(dto.getTitle()) ? dto.getTitle() : "新对话");
        session.setMessageCount(0);
        session.setIsValid(1);
        session.setCreateUser(userId);
        return sessionService.createSession(session);
    }

    /**
     * SSE 流式问答主流程（12 步编排）
     */
    @Override
    public void sendMessage(AiChatSendRequest request, Long userId, AiChatEventWriter eventWriter)
    {
        String taskId = String.valueOf(SnowflakeIdUtils.nextId());
        AiChatStreamTask task = new AiChatStreamTask(taskId, userId, eventWriter);
        taskRegistry.register(task);

        CompletableFuture.runAsync(() -> executeSendPipeline(request, userId, task));
    }

    /**
     * 中止流式生成
     */
    @Override
    public void stopGeneration(String taskId, Long userId)
    {
        AiChatStreamTask task = taskRegistry.get(taskId);
        if (task == null)
        {
            throw new ServiceException("任务不存在或已结束");
        }
        if (!userId.equals(task.getUserId()))
        {
            throw new ServiceException("无权中止该任务");
        }
        task.cancel();
    }

    /**
     * 问答主流程管道
     */
    private void executeSendPipeline(AiChatSendRequest request, Long userId, AiChatStreamTask task)
    {
        AiChatEventWriter writer = task.getEventWriter();
        try
        {
            validateSendRequest(request, userId);
            String contextMode = normalizeContextMode(request.getContextMode());
            validateParseContext(request, contextMode);

            BidAiChatSession session = resolveSession(request, userId, contextMode);
            String modelCode = normalizeModelCode(request.getModelCode());

            int userSeq = messageService.nextSeqNo(session.getId());
            persistUserMessage(session.getId(), request.getContent(), userSeq);

            List<Map<String, String>> history = buildChatHistory(session.getId());
            String parseContext = buildParseContext(request, contextMode);
            List<AiChatRagRefVO> ragRefs = searchRagForChat(request.getProjectId(), request.getContent());
            boolean hasMount = !projectMountService.listMounted(request.getProjectId()).isEmpty();
            String systemPrompt = buildSystemPrompt(parseContext, ragRefs, hasMount);

            sendSseEvent(writer, buildEvent("start", task.getTaskId(), null, null, null));

            AtomicBoolean cancelled = task.getCancelled();
            final Long sessionId = session.getId();
            final int assistantSeq = userSeq + 1;
            final Long assistantMsgId = SnowflakeIdUtils.nextId();

            aiExternalClient.chatStream(modelCode, history, systemPrompt, new AiChatStreamCallback()
            {
                @Override
                public void onChunk(String chunk) throws Exception
                {
                    task.getContentBuffer().append(chunk);
                    sendSseEvent(writer, buildEvent("chunk", task.getTaskId(), chunk, null, null));
                }

                @Override
                public void onComplete(String fullContent) throws Exception
                {
                    String content = StringUtils.hasText(fullContent)
                            ? fullContent : task.getContentBuffer().toString();
                    if (StringUtils.hasText(content))
                    {
                        persistAssistantMessage(assistantMsgId, sessionId, content, modelCode, ragRefs, assistantSeq);
                        updateSessionAfterReply(session, request.getContent(), modelCode, 2);
                        sendSseEvent(writer, buildEvent("done", task.getTaskId(), null,
                                String.valueOf(assistantMsgId), ragRefs));
                    }
                    writer.complete();
                    taskRegistry.remove(task.getTaskId());
                }

                @Override
                public void onError(String message) throws Exception
                {
                    sendSseEvent(writer, buildEvent("error", task.getTaskId(), null, null, null, message));
                    writer.complete();
                    taskRegistry.remove(task.getTaskId());
                }
            }, cancelled);
        }
        catch (ServiceException ex)
        {
            emitErrorAndClose(writer, task, ex.getMessage());
        }
        catch (Exception ex)
        {
            log.error("AI 问答编排异常", ex);
            emitErrorAndClose(writer, task, "问答服务异常，请稍后重试");
        }
    }

    /**
     * 校验发送请求基本参数
     */
    private void validateSendRequest(AiChatSendRequest request, Long userId)
    {
        if (userId == null)
        {
            throw new ServiceException("请先登录");
        }
        if (request.getProjectId() == null)
        {
            throw new ServiceException("项目ID不能为空");
        }
        if (!StringUtils.hasText(request.getContent()))
        {
            throw new ServiceException("消息内容不能为空");
        }
        chatModelRouter.resolve(normalizeModelCode(request.getModelCode()));
    }

    /**
     * file 模式下校验解析状态（BR-002）
     */
    private void validateParseContext(AiChatSendRequest request, String contextMode)
    {
        if (!CONTEXT_MODE_FILE.equals(contextMode))
        {
            return;
        }
        if (request.getParseResultId() == null)
        {
            throw new ServiceException("请先完成文件解析，或切换为全局对话模式");
        }
        BidParseResult parseResult = parseResultService.selectBidParseResultById(request.getParseResultId());
        if (parseResult == null || !PARSE_STATUS_PARSED.equals(parseResult.getParseStatus()))
        {
            throw new ServiceException("请先完成文件解析，或切换为全局对话模式");
        }
    }

    /**
     * 获取或创建会话
     */
    private BidAiChatSession resolveSession(AiChatSendRequest request, Long userId, String contextMode)
    {
        if (request.getSessionId() != null)
        {
            BidAiChatSession existing = sessionService.selectSessionById(request.getSessionId(), userId);
            BidAiChatSession update = new BidAiChatSession();
            update.setId(existing.getId());
            update.setModelCode(normalizeModelCode(request.getModelCode()));
            update.setContextMode(contextMode);
            update.setParseResultId(request.getParseResultId());
            update.setUpdateUser(userId);
            sessionService.updateSessionStats(update);
            existing.setModelCode(update.getModelCode());
            existing.setContextMode(contextMode);
            existing.setParseResultId(request.getParseResultId());
            return existing;
        }
        AiChatSessionDTO dto = new AiChatSessionDTO();
        dto.setProjectId(request.getProjectId());
        dto.setParseResultId(request.getParseResultId());
        dto.setContextMode(contextMode);
        dto.setModelCode(normalizeModelCode(request.getModelCode()));
        dto.setTitle(truncateTitle(request.getContent()));
        return createSession(dto, userId);
    }

    /**
     * 持久化用户消息
     */
    private void persistUserMessage(Long sessionId, String content, int seqNo)
    {
        BidAiChatMessage msg = new BidAiChatMessage();
        msg.setId(SnowflakeIdUtils.nextId());
        msg.setSessionId(sessionId);
        msg.setRole("user");
        msg.setContent(content);
        msg.setSeqNo(seqNo);
        msg.setIsValid(1);
        messageService.insertMessage(msg);
    }

    /**
     * 持久化 assistant 消息
     */
    private void persistAssistantMessage(Long msgId, Long sessionId, String content, String modelCode,
            List<AiChatRagRefVO> ragRefs, int seqNo)
    {
        BidAiChatMessage msg = new BidAiChatMessage();
        msg.setId(msgId);
        msg.setSessionId(sessionId);
        msg.setRole("assistant");
        msg.setContent(content);
        msg.setModelCode(modelCode);
        msg.setRagRefs(ragRefs != null && !ragRefs.isEmpty() ? JSON.toJSONString(ragRefs) : null);
        msg.setSeqNo(seqNo);
        msg.setIsValid(1);
        messageService.insertMessage(msg);
    }

    /**
     * 回复完成后更新会话统计
     */
    private void updateSessionAfterReply(BidAiChatSession session, String userContent, String modelCode, int added)
    {
        BidAiChatSession update = new BidAiChatSession();
        update.setId(session.getId());
        update.setModelCode(modelCode);
        int count = session.getMessageCount() != null ? session.getMessageCount() : 0;
        update.setMessageCount(count + added);
        if ("新对话".equals(session.getTitle()) || !StringUtils.hasText(session.getTitle()))
        {
            update.setTitle(truncateTitle(userContent));
        }
        sessionService.updateSessionStats(update);
    }

    /**
     * 构建多轮对话历史
     */
    private List<Map<String, String>> buildChatHistory(Long sessionId)
    {
        List<BidAiChatMessage> recent = messageService.listRecentMessages(sessionId, MAX_HISTORY);
        List<Map<String, String>> history = new ArrayList<>();
        for (BidAiChatMessage msg : recent)
        {
            Map<String, String> item = new HashMap<>();
            item.put("role", msg.getRole());
            item.put("content", msg.getContent());
            history.add(item);
        }
        return history;
    }

    /**
     * 加载解析结果摘要作为问答上下文
     */
    private String buildParseContext(AiChatSendRequest request, String contextMode)
    {
        if (!CONTEXT_MODE_FILE.equals(contextMode) || request.getParseResultId() == null)
        {
            return null;
        }
        BidParseResult parseResult = parseResultService.selectBidParseResultById(request.getParseResultId());
        if (parseResult == null)
        {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        appendSection(sb, "项目概况", parseResult.getProjectSummary());
        appendSection(sb, "资质要求", parseResult.getQualificationReq());
        appendSection(sb, "评分标准", parseResult.getScoringCriteria());
        extractRiskItems(sb, parseResult.getRawAiResponse());
        String result = sb.toString();
        if (result.length() > MAX_PARSE_CONTEXT_LEN)
        {
            return result.substring(0, MAX_PARSE_CONTEXT_LEN) + "...";
        }
        return result;
    }

    /**
     * RAG 知识增强：限定项目挂载库检索 Top-5（BR-003）
     */
    private List<AiChatRagRefVO> searchRagForChat(Long projectId, String question)
    {
        List<AiChatRagRefVO> refs = new ArrayList<>();
        if (projectId == null || !StringUtils.hasText(question))
        {
            return refs;
        }
        List<MountVO> mounts = projectMountService.listMounted(projectId);
        if (mounts.isEmpty())
        {
            return refs;
        }
        List<SearchResultVO> hits = ragKnowledgeService.searchByProjectMount(projectId, question, RAG_TOP_K);
        for (SearchResultVO hit : hits)
        {
            String kbName = resolveKbName(hit.getKbId());
            String snippet = hit.getSnippet() != null ? hit.getSnippet() : hit.getContent();
            if (snippet != null && snippet.length() > 200)
            {
                snippet = snippet.substring(0, 200) + "...";
            }
            refs.add(new AiChatRagRefVO(kbName, hit.getFileName(), snippet));
        }
        return refs;
    }

    /**
     * 根据 kbId 解析知识库名称
     */
    private String resolveKbName(String kbIdStr)
    {
        if (!StringUtils.hasText(kbIdStr))
        {
            return "知识库";
        }
        try
        {
            RagKnowledgeBase kb = ragKnowledgeBaseMapper.selectById(Long.parseLong(kbIdStr));
            if (kb != null && StringUtils.hasText(kb.getName()))
            {
                return kb.getName();
            }
        }
        catch (NumberFormatException ex)
        {
            log.debug("kbId 解析失败: {}", kbIdStr);
        }
        return "知识库";
    }

    /**
     * 组装业务 System Prompt（含免责声明 BR-006、冲突处理 BR-007）
     */
    private String buildSystemPrompt(String parseContext, List<AiChatRagRefVO> ragRefs, boolean hasMount)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("你是招投标领域的 AI 助手，帮助用户解读招标文件、分析废标风险、评分标准与投标策略。\n");
        if (StringUtils.hasText(parseContext))
        {
            sb.append("\n【当前招标文件解析摘要】\n").append(parseContext).append("\n");
        }
        if (ragRefs != null && !ragRefs.isEmpty())
        {
            sb.append("\n【知识库片段】\n");
            for (AiChatRagRefVO ref : ragRefs)
            {
                sb.append("- [").append(ref.getKbName()).append(" / ")
                        .append(ref.getSourceFile()).append("] ")
                        .append(ref.getSnippet()).append("\n");
            }
        }
        else if (!hasMount)
        {
            sb.append("\n【提示】当前项目未挂载知识库，回答仅基于解析结果。建议前往「项目知识挂载」补充知识库。\n");
        }
        sb.append("\n【规则】若解析结果与知识库内容冲突，以当前招标文件解析结果为准，并在回答中说明差异。\n");
        sb.append("涉及参标决策、报价策略等关键事项时，须提醒用户结合人工判断，内容仅供参考。\n");
        return sb.toString();
    }

    /**
     * 拼接解析摘要段落
     */
    private void appendSection(StringBuilder sb, String title, String content)
    {
        if (StringUtils.hasText(content))
        {
            sb.append("【").append(title).append("】").append(content).append("\n");
        }
    }

    /**
     * 从 rawAiResponse 提取 riskItems
     */
    private void extractRiskItems(StringBuilder sb, String rawAiResponse)
    {
        if (!StringUtils.hasText(rawAiResponse))
        {
            return;
        }
        try
        {
            JSONObject raw = JSON.parseObject(rawAiResponse);
            JSONArray risks = raw.getJSONArray("riskItems");
            if (risks != null && !risks.isEmpty())
            {
                sb.append("【风险预警】").append(risks.toJSONString()).append("\n");
            }
        }
        catch (Exception ex)
        {
            log.debug("解析 riskItems 失败", ex);
        }
    }

    /**
     * 构建 SSE JSON 事件体
     */
    private JSONObject buildEvent(String type, String taskId, String content, String messageId,
            List<AiChatRagRefVO> ragRefs)
    {
        return buildEvent(type, taskId, content, messageId, ragRefs, null);
    }

    private JSONObject buildEvent(String type, String taskId, String content, String messageId,
            List<AiChatRagRefVO> ragRefs, String msg)
    {
        JSONObject event = new JSONObject();
        event.put("type", type);
        event.put("taskId", taskId);
        if (content != null)
        {
            event.put("content", content);
        }
        if (messageId != null)
        {
            event.put("messageId", messageId);
        }
        if (ragRefs != null)
        {
            event.put("ragRefs", ragRefs);
        }
        if (msg != null)
        {
            event.put("msg", msg);
        }
        return event;
    }

    /**
     * 推送 SSE 事件
     */
    private void sendSseEvent(AiChatEventWriter writer, JSONObject event) throws Exception
    {
        writer.sendEvent(event.toJSONString());
    }

    /**
     * 推送错误并关闭连接
     */
    private void emitErrorAndClose(AiChatEventWriter writer, AiChatStreamTask task, String message)
    {
        try
        {
            sendSseEvent(writer, buildEvent("error", task.getTaskId(), null, null, null, message));
            writer.complete();
        }
        catch (Exception ex)
        {
            log.warn("SSE 错误推送失败", ex);
            writer.completeWithError(ex);
        }
        finally
        {
            taskRegistry.remove(task.getTaskId());
        }
    }

    private String normalizeContextMode(String mode)
    {
        if (CONTEXT_MODE_GLOBAL.equalsIgnoreCase(mode))
        {
            return CONTEXT_MODE_GLOBAL;
        }
        return CONTEXT_MODE_FILE;
    }

    private String normalizeModelCode(String modelCode)
    {
        return StringUtils.hasText(modelCode) ? modelCode.trim().toLowerCase() : DEFAULT_MODEL;
    }

    private String truncateTitle(String content)
    {
        if (!StringUtils.hasText(content))
        {
            return "新对话";
        }
        String trimmed = content.trim().replaceAll("\\s+", " ");
        return trimmed.length() <= MAX_TITLE_LEN ? trimmed : trimmed.substring(0, MAX_TITLE_LEN) + "...";
    }
}
