package com.ai.chat.controller;

import com.ai.chat.common.R;
import com.ai.chat.dto.ChatQueryDTO;
import com.ai.chat.dto.ChatSendDTO;
import com.ai.chat.entity.AiMessage;
import com.ai.chat.service.ChatService;
import com.ai.chat.service.MessageService;
import com.ai.chat.vo.ChatVO;
import com.ai.chat.vo.MessageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 对话管理控制器
 * 
 * 提供对话管理的全部API接口，基础路径：/api/chat
 * 包含创建对话、发送消息、查询列表、重命名、删除、切换模型等接口。
 * 发送消息接口为核心接口，包含MCP工具调用循环处理。
 */
@Slf4j
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final MessageService messageService;

    public ChatController(ChatService chatService, MessageService messageService) {
        this.chatService = chatService;
        this.messageService = messageService;
    }

    /** 创建新对话 */
    @PostMapping("/create")
    public R<ChatVO> createChat() {
        return R.ok(chatService.createChat());
    }

    /** 发送消息并获取AI回复（含MCP工具调用循环） */
    @PostMapping("/send")
    public R<List<AiMessage>> sendMsg(@RequestBody ChatSendDTO dto) {
        return R.ok(chatService.sendMsg(dto));
    }

    /** 分页查询对话列表 */
    @PostMapping("/list")
    public R<com.ai.chat.common.PageVO<ChatVO>> getChatPage(@RequestBody ChatQueryDTO dto) {
        return R.ok(chatService.getChatPage(dto));
    }

    /** 重命名对话 */
    @PutMapping("/rename/{id}")
    public R<Void> renameChat(@PathVariable String id, @RequestParam String name) {
        chatService.renameChat(id, name);
        return R.ok();
    }

    /** 删除对话（逻辑删除） */
    @DeleteMapping("/delete/{id}")
    public R<Void> deleteChat(@PathVariable String id) {
        chatService.deleteChat(id);
        return R.ok();
    }

    /** 切换对话模型 */
    @PutMapping("/switchModel/{id}")
    public R<Void> switchModel(@PathVariable String id, @RequestParam String modelKey) {
        chatService.switchModel(id, modelKey);
        return R.ok();
    }

    /** 分页查询对话消息 */
    @PostMapping("/messages")
    public R<com.ai.chat.common.PageVO<MessageVO>> getMessagePage(@RequestBody com.ai.chat.dto.MessageQueryDTO dto) {
        return R.ok(messageService.getMessagePage(dto));
    }

    /** 删除单条消息 */
    @DeleteMapping("/message/{id}")
    public R<Void> deleteMessage(@PathVariable String id) {
        messageService.deleteMessage(id);
        return R.ok();
    }
}
