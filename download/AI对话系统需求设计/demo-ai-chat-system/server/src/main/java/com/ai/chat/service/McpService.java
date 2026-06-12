package com.ai.chat.service;

import com.ai.chat.common.PageVO;
import com.ai.chat.dto.McpCreateDTO;
import com.ai.chat.dto.McpQueryDTO;
import com.ai.chat.dto.McpUpdateDTO;
import com.ai.chat.vo.McpStatusVO;
import com.ai.chat.vo.McpVO;

import java.util.List;

/**
 * MCP管理服务接口
 * 
 * 提供MCP服务器配置管理的核心业务方法，包括：
 * - 新增/更新/删除MCP配置
 * - 分页查询MCP列表
 * - 启用/禁用MCP
 * - 重新加载全部MCP并检测连通性
 * - 查看MCP配置JSON
 */
public interface McpService {

    /** 新增MCP服务器配置 */
    void addMcp(McpCreateDTO dto);

    /** 更新MCP服务器配置 */
    void updateMcp(McpUpdateDTO dto);

    /** 逻辑删除MCP服务器 */
    void deleteMcp(String id);

    /** 分页查询MCP列表 */
    PageVO<McpVO> getMcpPage(McpQueryDTO dto);

    /** 切换启用/禁用状态 */
    void toggleEnabled(String id);

    /** 重新加载全部MCP并检测连通性 */
    List<McpStatusVO> reloadAll();

    /** 查看MCP配置JSON */
    String viewJson(String id);
}
