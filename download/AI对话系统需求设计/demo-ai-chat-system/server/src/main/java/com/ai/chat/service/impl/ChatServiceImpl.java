package com.ai.chat.service.impl;

import com.ai.chat.common.BusinessException;
import com.ai.chat.common.PageVO;
import com.ai.chat.dto.ChatQueryDTO;
import com.ai.chat.dto.ChatSendDTO;
import com.ai.chat.entity.AiChat;
import com.ai.chat.entity.AiMessage;
import com.ai.chat.entity.AiRule;
import com.ai.chat.entity.AiSkill;
import com.ai.chat.mapper.ChatMapper;
import com.ai.chat.mapper.MessageMapper;
import com.ai.chat.mcp.McpManager;
import com.ai.chat.service.ChatService;
import com.ai.chat.service.LlmService;
import com.ai.chat.service.RuleService;
import com.ai.chat.service.SkillService;
import com.ai.chat.vo.ChatVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 对话服务实现类
 * 
 * 实现对话管理的全部业务逻辑，核心方法sendMsg包含MCP工具调用循环处理。
 * 遵循编码规范：写操作加@Transactional，中文注释覆盖30%以上。
 */
@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    private final ChatMapper chatMapper;
    private final MessageMapper messageMapper;
    private final LlmService llmService;
    private final McpManager mcpManager;
    private final RuleService ruleService;
    private final SkillService skillService;

    @Value("${llm.models.deepseek.api-key:}")
    private String deepseekApiKey;

    @Value("${llm.models.glm.api-key:}")
    private String glmApiKey;

    @Value("${llm.models.kimi.api-key:}")
    private String kimiApiKey;

    /**
     * 构造注入
     */
    public ChatServiceImpl(ChatMapper chatMapper, MessageMapper messageMapper,
                           LlmService llmService, McpManager mcpManager,
                           RuleService ruleService, SkillService skillService) {
        this.chatMapper = chatMapper;
        this.messageMapper = messageMapper;
        this.llmService = llmService;
        this.mcpManager = mcpManager;
        this.ruleService = ruleService;
        this.skillService = skillService;
    }

    /**
     * 创建新对话
     * 默认使用deepseek模型，对话名称为"新对话"
     * @return 新创建的对话VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatVO createChat() {
        AiChat chat = new AiChat();
        chat.setChatName("新对话");
        chat.setModelKey("deepseek");
        chat.setCreateBy("system");
        chatMapper.insert(chat);

        ChatVO vo = new ChatVO();
        BeanUtils.copyProperties(chat, vo);
        return vo;
    }

    /**
     * 发送消息并获取AI回复
     * 
     * 核心业务流程：
     * 1. 校验对话存在且未删除
     * 2. 保存用户消息到ai_message表(role=user)
     * 3. 加载对话上下文(查询ai_message历史，按时间正序)
     * 4. 加载生效规则(查询ai_rule，enabled=true，按priority_order排序)
     * 5. 加载可用技能(查询ai_skill，enabled=true)
     * 6. 查询在线MCP服务器(获取MCP工具定义)
     * 7. 组装LLM请求(上下文+规则+技能+MCP工具定义)
     * 8. 调用LLM模型(含MCP工具调用循环)
     * 9. 保存AI消息到ai_message表
     * 10. 返回消息增量列表
     * 
     * @param dto 发送消息请求
     * @return 消息增量列表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<AiMessage> sendMsg(ChatSendDTO dto) {
        // 步骤1：校验对话存在且未删除
        AiChat chat = chatMapper.selectById(dto.getChatId());
        if (chat == null) {
            throw new BusinessException("对话不存在");
        }

        // 校验当前模型API key是否已配置
        String currentApiKey = switch (chat.getModelKey()) {
            case "deepseek" -> deepseekApiKey;
            case "glm" -> glmApiKey;
            case "kimi" -> kimiApiKey;
            default -> "";
        };
        if (currentApiKey == null || currentApiKey.isBlank() || currentApiKey.startsWith("your-")) {
            throw new BusinessException("当前模型" + chat.getModelKey() + "的API Key未配置，请切换到已配置的模型");
        }

        // 步骤2：保存用户消息
        AiMessage userMsg = new AiMessage();
        userMsg.setChatId(dto.getChatId());
        userMsg.setRole("user");
        userMsg.setContent(dto.getContent());
        messageMapper.insert(userMsg);

        // 首次发送消息时，自动将对话标题更新为用户问题内容
        if ("新对话".equals(chat.getChatName())) {
            String title = dto.getContent();
            if (title.length() > 30) {
                title = title.substring(0, 30) + "...";
            }
            chat.setChatName(title);
            chat.setUpdateBy("system");
            chatMapper.updateById(chat);
        }

        // 步骤3：加载对话上下文
        List<AiMessage> context = messageMapper.selectByChatId(dto.getChatId());

        // 步骤4：加载生效规则，拼接为系统提示词
        List<AiRule> rules = ruleService.getEnabledRules();
        StringBuilder systemPrompt = new StringBuilder();
        // 模型身份声明
        String modelName = switch (chat.getModelKey()) {
            case "deepseek" -> "DeepSeek(深度求索)";
            case "glm" -> "GLM(智谱清言)";
            case "kimi" -> "Kimi(月之暗面)";
            default -> chat.getModelKey();
        };
        systemPrompt.append("你是").append(modelName).append("AI助手，运行在AI对话系统平台上。\n");
        if (!rules.isEmpty()) {
            systemPrompt.append("【规则约束】\n");
            for (AiRule rule : rules) {
                systemPrompt.append("- ").append(rule.getRuleContent()).append("\n");
            }
        }

        // 步骤5：加载可用技能，追加到系统提示词
        List<AiSkill> skills = skillService.getEnabledSkills();
        if (!skills.isEmpty()) {
            systemPrompt.append("\n【可用技能】\n");
            for (AiSkill skill : skills) {
                systemPrompt.append("- ").append(skill.getSkillName());
                if (skill.getDescription() != null) {
                    systemPrompt.append(": ").append(skill.getDescription());
                }
                if (skill.getSkillContent() != null) {
                    systemPrompt.append("\n  ").append(skill.getSkillContent());
                }
                systemPrompt.append("\n");
            }
        }

        // 步骤6：获取在线MCP工具定义
        List<Map<String, Object>> toolDefs = mcpManager.getAllToolDefs();

        // 步骤7-8：调用LLM模型（含MCP工具调用循环）
        List<AiMessage> deltaMessages = llmService.chatWithToolLoop(
                chat.getModelKey(), context, systemPrompt.toString(), toolDefs, mcpManager);

        // 步骤9：保存AI消息到ai_message表
        for (AiMessage msg : deltaMessages) {
            msg.setChatId(dto.getChatId());
            // AI回复消息设置模型标识
            if ("assistant".equals(msg.getRole())) {
                msg.setModelKey(chat.getModelKey());
            }
            messageMapper.insert(msg);
        }

        // 返回给前端时过滤掉tool消息和带toolCalls的assistant中间消息
        return deltaMessages.stream()
                .filter(msg -> !"tool".equals(msg.getRole())
                        && !("assistant".equals(msg.getRole()) && msg.getToolCalls() != null && !msg.getToolCalls().isBlank() && !"[]".equals(msg.getToolCalls())))
                .collect(Collectors.toList());
    }

    /**
     * 分页查询对话列表
     * 支持按模型标识筛选和按名称搜索，按创建时间倒序
     * @param dto 查询请求
     * @return 分页对话列表
     */
    @Override
    public PageVO<ChatVO> getChatPage(ChatQueryDTO dto) {
        LambdaQueryWrapper<AiChat> wrapper = new LambdaQueryWrapper<>();
        // 按模型标识筛选
        if (dto.getModelKey() != null && !dto.getModelKey().isBlank()) {
            wrapper.eq(AiChat::getModelKey, dto.getModelKey());
        }
        // 按对话名称模糊搜索
        if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
            wrapper.like(AiChat::getChatName, dto.getKeyword());
        }
        // 按创建时间倒序
        wrapper.orderByDesc(AiChat::getCreateTime);

        Page<AiChat> page = chatMapper.selectPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);

        List<ChatVO> voList = page.getRecords().stream().map(chat -> {
            // 标题为"新对话"时，自动从第一条用户消息获取标题
            if ("新对话".equals(chat.getChatName())) {
                AiMessage firstMsg = messageMapper.selectFirstUserMsg(chat.getId());
                if (firstMsg != null) {
                    String title = firstMsg.getContent();
                    if (title.length() > 30) {
                        title = title.substring(0, 30) + "...";
                    }
                    chat.setChatName(title);
                    chat.setUpdateBy("system");
                    chatMapper.updateById(chat);
                }
            }
            ChatVO vo = new ChatVO();
            BeanUtils.copyProperties(chat, vo);
            return vo;
        }).collect(Collectors.toList());

        return new PageVO<>(voList, page.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    /**
     * 重命名对话
     * @param id 对话ID
     * @param name 新名称
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void renameChat(String id, String name) {
        AiChat chat = chatMapper.selectById(id);
        if (chat == null) {
            throw new BusinessException("对话不存在");
        }
        chat.setChatName(name);
        chat.setUpdateBy("system");
        chatMapper.updateById(chat);
    }

    /**
     * 删除对话（逻辑删除）
     * @param id 对话ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteChat(String id) {
        AiChat chat = chatMapper.selectById(id);
        if (chat == null) {
            throw new BusinessException("对话不存在");
        }
        chatMapper.deleteById(id);
    }

    /**
     * 切换对话模型
     * 历史消息保持不变，后续消息使用新模型
     * @param id 对话ID
     * @param modelKey 新模型标识
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void switchModel(String id, String modelKey) {
        AiChat chat = chatMapper.selectById(id);
        if (chat == null) {
            throw new BusinessException("对话不存在");
        }
        // 校验模型标识有效性
        if (!List.of("deepseek", "glm", "kimi").contains(modelKey)) {
            throw new BusinessException("无效的模型标识: " + modelKey);
        }
        // 校验模型API key是否已配置
        String apiKey = switch (modelKey) {
            case "deepseek" -> deepseekApiKey;
            case "glm" -> glmApiKey;
            case "kimi" -> kimiApiKey;
            default -> "";
        };
        if (apiKey == null || apiKey.isBlank() || apiKey.startsWith("your-")) {
            throw new BusinessException("模型" + modelKey + "的API Key未配置，无法切换");
        }
        chat.setModelKey(modelKey);
        chat.setUpdateBy("system");
        chatMapper.updateById(chat);
    }
}
