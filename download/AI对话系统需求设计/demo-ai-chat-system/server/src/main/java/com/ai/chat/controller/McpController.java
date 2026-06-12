package com.ai.chat.controller;

import com.ai.chat.common.R;
import com.ai.chat.dto.McpCreateDTO;
import com.ai.chat.dto.McpQueryDTO;
import com.ai.chat.dto.McpUpdateDTO;
import com.ai.chat.service.McpService;
import com.ai.chat.vo.McpStatusVO;
import com.ai.chat.vo.McpVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MCP管理控制器
 * 
 * 提供MCP服务器配置管理的全部API接口，基础路径：/api/mcp
 * 包含新增、更新、删除、查询、启用/禁用、重新加载、查看JSON等接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/mcp")
public class McpController {

    private final McpService mcpService;

    public McpController(McpService mcpService) {
        this.mcpService = mcpService;
    }

    /** 新增MCP服务器配置 */
    @PostMapping("/add")
    public R<Void> addMcp(@RequestBody McpCreateDTO dto) {
        mcpService.addMcp(dto);
        return R.ok();
    }

    /** 更新MCP服务器配置 */
    @PutMapping("/update/{id}")
    public R<Void> updateMcp(@PathVariable String id, @RequestBody McpUpdateDTO dto) {
        dto.setId(id);
        mcpService.updateMcp(dto);
        return R.ok();
    }

    /** 删除MCP服务器 */
    @DeleteMapping("/delete/{id}")
    public R<Void> deleteMcp(@PathVariable String id) {
        mcpService.deleteMcp(id);
        return R.ok();
    }

    /** 分页查询MCP列表 */
    @PostMapping("/list")
    public R<com.ai.chat.common.PageVO<McpVO>> getMcpPage(@RequestBody McpQueryDTO dto) {
        return R.ok(mcpService.getMcpPage(dto));
    }

    /** 切换启用/禁用状态 */
    @PutMapping("/toggleEnabled/{id}")
    public R<Void> toggleEnabled(@PathVariable String id) {
        mcpService.toggleEnabled(id);
        return R.ok();
    }

    /** 重新加载全部MCP并检测连通性 */
    @PostMapping("/reloadAll")
    public R<List<McpStatusVO>> reloadAll() {
        return R.ok(mcpService.reloadAll());
    }

    /** 查看MCP配置JSON */
    @GetMapping("/json/{id}")
    public R<String> viewJson(@PathVariable String id) {
        return R.ok(mcpService.viewJson(id));
    }
}
