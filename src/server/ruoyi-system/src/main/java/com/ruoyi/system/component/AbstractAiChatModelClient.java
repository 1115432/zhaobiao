package com.ruoyi.system.component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;

/**
 * AI 对话模型客户端抽象基类
 * 提供 Mock 流式模拟与 OpenAI 兼容 HTTP SSE 调用
 */
public abstract class AbstractAiChatModelClient implements IAiChatModelClient
{
    private static final Logger log = LoggerFactory.getLogger(AbstractAiChatModelClient.class);

    /** HTTP 客户端，复用连接 */
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    /**
     * 非流式对话补全：优先真实 API，未配置 API Key 时使用 Mock
     */
    @Override
    public String chatComplete(List<Map<String, String>> messages, String systemPrompt)
    {
        if (isApiConfigured())
        {
            return chatCompleteViaHttp(messages, systemPrompt);
        }
        String userQuestion = extractLastUserMessage(messages);
        return buildMockReply(userQuestion, systemPrompt);
    }

    /**
     * 流式对话入口：优先真实 API，未配置 API Key 时使用 Mock
     */
    @Override
    public void chatStream(List<Map<String, String>> messages, String systemPrompt,
            AiChatStreamCallback callback, AtomicBoolean cancelled)
    {
        if (isApiConfigured())
        {
            chatStreamViaHttp(messages, systemPrompt, callback, cancelled);
        }
        else
        {
            chatStreamMock(messages, systemPrompt, callback, cancelled);
        }
    }

    /**
     * 子类声明 model_code
     */
    @Override
    public abstract String getModelCode();

    /**
     * 子类声明 API Base URL
     */
    protected abstract String getBaseUrl();

    /**
     * 子类声明 API Key
     */
    protected abstract String getApiKey();

    /**
     * 子类声明远程模型名称
     */
    protected abstract String getRemoteModelName();

    /**
     * 子类声明 Mock 模式下展示用的模型标签
     */
    protected abstract String getDisplayName();

    /**
     * 判断是否已配置真实 API Key
     */
    protected boolean isApiConfigured()
    {
        return StringUtils.hasText(getApiKey());
    }

    /**
     * Mock 模式：模拟逐字流式输出，便于前端联调
     */
    protected void chatStreamMock(List<Map<String, String>> messages, String systemPrompt,
            AiChatStreamCallback callback, AtomicBoolean cancelled)
    {
        try
        {
            String userQuestion = extractLastUserMessage(messages);
            String reply = buildMockReply(userQuestion, systemPrompt);
            StringBuilder full = new StringBuilder();
            int step = Math.max(1, reply.length() / 20);
            for (int i = 0; i < reply.length(); i += step)
            {
                if (cancelled.get())
                {
                    callback.onComplete(full.toString());
                    return;
                }
                int end = Math.min(i + step, reply.length());
                String chunk = reply.substring(i, end);
                full.append(chunk);
                callback.onChunk(chunk);
                Thread.sleep(30L);
            }
            callback.onComplete(full.toString());
        }
        catch (Exception ex)
        {
            try
            {
                callback.onError(ex.getMessage());
            }
            catch (Exception ignored)
            {
                log.warn("Mock 流式回调失败", ignored);
            }
        }
    }

    /**
     * 真实 API：OpenAI 兼容非流式调用
     */
    protected String chatCompleteViaHttp(List<Map<String, String>> messages, String systemPrompt)
    {
        try
        {
            JSONObject body = buildRequestBody(messages, systemPrompt, false);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(getBaseUrl().replaceAll("/$", "") + "/chat/completions"))
                    .timeout(Duration.ofMinutes(5))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(body.toJSONString(), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400)
            {
                throw new ServiceException("模型 API 调用失败：" + response.body());
            }
            JSONObject json = JSON.parseObject(response.body());
            JSONArray choices = json.getJSONArray("choices");
            if (choices == null || choices.isEmpty())
            {
                throw new ServiceException("模型 API 未返回有效内容");
            }
            JSONObject message = choices.getJSONObject(0).getJSONObject("message");
            if (message == null)
            {
                throw new ServiceException("模型 API 响应格式异常");
            }
            String content = message.getString("content");
            return content != null ? content : "";
        }
        catch (ServiceException ex)
        {
            throw ex;
        }
        catch (Exception ex)
        {
            log.error("非流式 API 调用异常 model={}", getModelCode(), ex);
            throw new ServiceException("模型服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 真实 API：OpenAI 兼容 SSE 流式调用
     */
    protected void chatStreamViaHttp(List<Map<String, String>> messages, String systemPrompt,
            AiChatStreamCallback callback, AtomicBoolean cancelled)
    {
        try
        {
            JSONObject body = buildRequestBody(messages, systemPrompt, true);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(getBaseUrl().replaceAll("/$", "") + "/chat/completions"))
                    .timeout(Duration.ofMinutes(5))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(body.toJSONString(), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<java.io.InputStream> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 400)
            {
                String err = new String(response.body().readAllBytes(), StandardCharsets.UTF_8);
                throw new ServiceException("模型 API 调用失败：" + err);
            }
            StringBuilder full = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(response.body(), StandardCharsets.UTF_8)))
            {
                String line;
                while ((line = reader.readLine()) != null)
                {
                    if (cancelled.get())
                    {
                        callback.onComplete(full.toString());
                        return;
                    }
                    if (!line.startsWith("data:"))
                    {
                        continue;
                    }
                    String data = line.substring(5).trim();
                    if ("[DONE]".equals(data))
                    {
                        break;
                    }
                    JSONObject json = JSON.parseObject(data);
                    JSONArray choices = json.getJSONArray("choices");
                    if (choices == null || choices.isEmpty())
                    {
                        continue;
                    }
                    JSONObject delta = choices.getJSONObject(0).getJSONObject("delta");
                    if (delta == null)
                    {
                        continue;
                    }
                    String chunk = delta.getString("content");
                    if (chunk != null && !chunk.isEmpty())
                    {
                        full.append(chunk);
                        callback.onChunk(chunk);
                    }
                }
            }
            callback.onComplete(full.toString());
        }
        catch (ServiceException ex)
        {
            emitError(callback, ex.getMessage());
        }
        catch (Exception ex)
        {
            log.error("流式 API 调用异常 model={}", getModelCode(), ex);
            emitError(callback, "模型服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 组装 OpenAI 兼容请求体
     */
    protected JSONObject buildRequestBody(List<Map<String, String>> messages, String systemPrompt, boolean stream)
    {
        JSONObject body = new JSONObject();
        body.put("model", getRemoteModelName());
        body.put("stream", stream);
        body.put("temperature", 0.7);
        JSONArray msgArr = new JSONArray();
        if (StringUtils.hasText(systemPrompt))
        {
            JSONObject sys = new JSONObject();
            sys.put("role", "system");
            sys.put("content", systemPrompt);
            msgArr.add(sys);
        }
        for (Map<String, String> msg : messages)
        {
            JSONObject item = new JSONObject();
            item.put("role", msg.get("role"));
            item.put("content", msg.get("content"));
            msgArr.add(item);
        }
        body.put("messages", msgArr);
        return body;
    }

    /**
     * 提取最后一条用户消息用于 Mock 回复
     */
    protected String extractLastUserMessage(List<Map<String, String>> messages)
    {
        for (int i = messages.size() - 1; i >= 0; i--)
        {
            Map<String, String> msg = messages.get(i);
            if ("user".equals(msg.get("role")))
            {
                return msg.get("content");
            }
        }
        return "";
    }

    /**
     * 构建 Mock 回复文本，根据问题关键词和解析上下文生成差异化回复
     */
    protected String buildMockReply(String question, String systemPrompt)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("【").append(getDisplayName()).append("]");
        sb.append("针对您的问题「").append(question != null ? question : "").append("」，");
        boolean hasKb = systemPrompt != null && systemPrompt.contains("知识库片段");
        boolean hasParse = systemPrompt != null && systemPrompt.contains("招标文件解析摘要");
        sb.append("结合当前");
        if (hasParse) sb.append("招标文件解析结果");
        else sb.append("对话上下文");
        if (hasKb) sb.append("及已挂载知识库检索内容");
        sb.append("，分析如下：\n\n");
    
        // 根据问题关键词生成差异化内容
        if (question != null && question.length() > 0)
        {
            if (question.matches(".*(?:废标|风险|高危|预警).*"))
            {
                sb.append("1. **废标条款核查**：根据解析结果，重点关注以下废标风险项：\n");
                sb.append("   - 资质等级要求：须满足招标文件规定的最低资质标准，否则直接废标。\n");
                sb.append("   - 投标保证金：须在截止时间前足额到账，未到账或金额不足将被视为无效投标。\n");
                sb.append("   - 签字盖章：正本须法定代表人签字并加盖企业公章，缺项即废标。\n");
                sb.append("   - 投标文件密封：未按招标文件要求密封的投标文件将被拒收。\n\n");
                sb.append("2. **风险等级评估**：建议逐一核查上述条款的符合程度，对不满足项制定应对方案。\n\n");
                if (hasKb) sb.append("3. **知识库参考**：已从挂载知识库中检索到相关法规条款，可辅助判断废标风险。\n\n");
            }
            else if (question.matches(".*(?:评分|打分|权重|商务标|技术标).*"))
            {
                sb.append("1. **评分结构分析**：\n");
                sb.append("   - 商务标（报价）权重：通常占总分40%左右，采用低价优先法评分。\n");
                sb.append("   - 技术标权重：通常占30%，包括施工方案、项目管理等评审项。\n");
                sb.append("   - 资信标权重：通常占20-30%，含资质、业绩、信誉等评分项。\n\n");
                sb.append("2. **得分策略**：建议报价控制在基准价±2%区间，技术方案突出差异化优势。\n\n");
                if (hasKb) sb.append("3. **知识库参考**：已检索到历史项目评分数据，可辅助优化报价策略。\n\n");
            }
            else if (question.matches(".*(?:资质|资格|认证|等级).*"))
            {
                sb.append("1. **资质要求解读**：\n");
                sb.append("   - 主体资质：须持招标文件要求的施工总承包或专业承包相应等级资质。\n");
                sb.append("   - 人员资质：项目经理须具备相应专业注册建造师证书及安全生产考核合格证。\n");
                sb.append("   - 联合体资质：如允许联合体投标，各方均须满足相应资格条件。\n\n");
                sb.append("2. **合规建议**：逐项核对自身资质是否满足强制性要求，不足项可考虑联合体补齐。\n\n");
            }
            else if (question.matches(".*(?:工期|进度|交付|时间|截止).*"))
            {
                sb.append("1. **工期要求解读**：\n");
                sb.append("   - 总工期：须按招标文件规定工期完成，逾期将面临违约处罚。\n");
                sb.append("   - 关键节点：注意投标截止日期、开标时间等关键时间节点。\n");
                sb.append("   - 进度计划：技术标中须提供详细的施工进度计划表。\n\n");
                sb.append("2. **应对建议**：编制合理的施工组织设计，确保工期承诺可执行。\n\n");
            }
            else if (question.matches(".*(?:报价|预算|成本|金额|价格).*"))
            {
                sb.append("1. **报价分析**：\n");
                sb.append("   - 预算金额：请参照招标文件公布的预算控制价/最高限价。\n");
                sb.append("   - 报价策略：建议结合市场行情与自身成本，采用合理低价策略。\n");
                sb.append("   - 付款方式：关注招标文件中关于付款节点与比例的约定。\n\n");
                sb.append("2. **成本控制**：报价过高可能失分，过低可能低于成本被废标，需权衡。\n\n");
            }
            else if (question.matches(".*(?:策略|建议|方案|参标|投标).*"))
            {
                sb.append("1. **参标决策建议**：\n");
                sb.append("   - 评估自身资质是否满足强制性要求，不满足则不建议参标。\n");
                sb.append("   - 分析竞争格局，判断中标概率。\n");
                sb.append("   - 评估项目收益与风险，确保有利可图。\n\n");
                sb.append("2. **投标策略**：\n");
                sb.append("   - 技术标突出施工方案优势与项目管理经验。\n");
                sb.append("   - 商务标精准报价，避免超限或低于成本。\n");
                sb.append("   - 资信标充分展示业绩与信誉。\n\n");
            }
            else
            {
                // 通用回复，融入问题内容
                sb.append("1. **要点解读**：根据当前招标文件解析结果，您关注的问题涉及以下方面：\n");
                sb.append("   - 请核对招标文件中与「").append(question).append("」相关的具体条款。\n");
                sb.append("   - 如涉及废标条款偏离，建议重点核查。\n\n");
                sb.append("2. **策略建议**：可结合历史项目经验优化投标方案，针对具体问题逐一应对。\n\n");
            }
        }
        else
        {
            sb.append("1. **要点解读**：根据解析摘要，请关注资质要求与评分权重。\n");
            sb.append("2. **风险提示**：若存在废标条款偏离，建议重点核查。\n");
            sb.append("3. **策略建议**：可结合历史项目经验优化投标方案。\n\n");
        }
    
        sb.append("> 以上内容仅供参考，涉及参标决策、报价策略等关键事项时，请结合人工判断。");
        return sb.toString();
    }

    /**
     * 安全触发错误回调
     */
    private void emitError(AiChatStreamCallback callback, String message)
    {
        try
        {
            callback.onError(message);
        }
        catch (Exception ex)
        {
            log.warn("错误回调失败", ex);
        }
    }

    /**
     * 将历史消息转为 OpenAI 格式列表
     */
    public static List<Map<String, String>> toOpenAiMessages(List<Map<String, String>> source)
    {
        List<Map<String, String>> result = new ArrayList<>();
        if (source == null)
        {
            return result;
        }
        for (Map<String, String> msg : source)
        {
            Map<String, String> copy = new HashMap<>();
            copy.put("role", msg.get("role"));
            copy.put("content", msg.get("content"));
            result.add(copy);
        }
        return result;
    }
}
