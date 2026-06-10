package com.ruoyi.web.controller.project;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.BidAiChatSession;
import com.ruoyi.system.domain.dto.AiChatSendRequest;
import com.ruoyi.system.domain.dto.AiChatSessionDTO;
import com.ruoyi.system.domain.dto.AiChatStopRequest;
import com.ruoyi.system.domain.vo.AiChatMessageVO;
import com.ruoyi.system.domain.vo.AiChatSessionVO;
import com.ruoyi.system.service.IAiChatOrchestratorService;
import com.ruoyi.system.service.IBidAiChatMessageService;
import com.ruoyi.system.service.IBidAiChatSessionService;

/**
 * AI 助手对话 Controller
 * 路由前缀：/ai-assistant/chat
 * 提供会话 CRUD、消息查询、SSE 流式发送与中止生成
 */
@RestController
@RequestMapping("/ai-assistant/chat")
public class AiChatController extends BaseController
{
    /** SSE 连接超时（毫秒） */
    private static final long SSE_TIMEOUT = 120_000L;

    @Autowired
    private IBidAiChatSessionService sessionService;

    @Autowired
    private IBidAiChatMessageService messageService;

    @Autowired
    private IAiChatOrchestratorService orchestratorService;

    /**
     * 查询当前用户+项目的历史会话列表
     * GET /ai-assistant/chat/sessions?projectId=&keyword=
     */
    @GetMapping("/sessions")
    public AjaxResult listSessions(@RequestParam Long projectId,
            @RequestParam(required = false) String keyword)
    {
        List<AiChatSessionVO> list = sessionService.listSessions(getUserId(), projectId, keyword);
        return success(list);
    }

    /**
     * 新建会话
     * POST /ai-assistant/chat/sessions
     */
    @PostMapping("/sessions")
    public AjaxResult createSession(@RequestBody AiChatSessionDTO dto)
    {
        BidAiChatSession session = orchestratorService.createSession(dto, getUserId());
        return success(session.getId());
    }

    /**
     * 重命名会话
     * PUT /ai-assistant/chat/sessions/{id}
     */
    @PutMapping("/sessions/{id}")
    public AjaxResult renameSession(@PathVariable Long id, @RequestBody AiChatSessionDTO dto)
    {
        return toAjax(sessionService.renameSession(id, getUserId(), dto.getTitle()));
    }

    /**
     * 逻辑删除会话及消息
     * DELETE /ai-assistant/chat/sessions/{id}
     */
    @DeleteMapping("/sessions/{id}")
    public AjaxResult deleteSession(@PathVariable Long id)
    {
        return toAjax(sessionService.deleteSession(id, getUserId()));
    }

    /**
     * 查询会话全部消息
     * GET /ai-assistant/chat/sessions/{id}/messages
     */
    @GetMapping("/sessions/{id}/messages")
    public AjaxResult listMessages(@PathVariable Long id)
    {
        List<AiChatMessageVO> messages = messageService.listMessages(id, getUserId());
        return success(messages);
    }

    /**
     * 发送消息（SSE 流式响应）
     * POST /ai-assistant/chat/send
     */
    @PostMapping(value = "/send", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sendMessage(@RequestBody AiChatSendRequest request)
    {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);
        orchestratorService.sendMessage(request, getUserId(), new AiChatSseEventWriter(emitter));
        return emitter;
    }

    /**
     * 将 SseEmitter 适配为 system 层的 AiChatEventWriter
     */
    private static final class AiChatSseEventWriter implements com.ruoyi.system.component.AiChatEventWriter
    {
        private final SseEmitter emitter;

        private AiChatSseEventWriter(SseEmitter emitter)
        {
            this.emitter = emitter;
        }

        @Override
        public void sendEvent(String jsonData) throws Exception
        {
            emitter.send(SseEmitter.event().data(jsonData));
        }

        @Override
        public void complete()
        {
            emitter.complete();
        }

        @Override
        public void completeWithError(Throwable ex)
        {
            emitter.completeWithError(ex);
        }
    }

    /**
     * 中止当前生成任务
     * POST /ai-assistant/chat/stop
     */
    @PostMapping("/stop")
    public AjaxResult stopGeneration(@RequestBody AiChatStopRequest request)
    {
        orchestratorService.stopGeneration(request.getTaskId(), getUserId());
        return success();
    }
}
