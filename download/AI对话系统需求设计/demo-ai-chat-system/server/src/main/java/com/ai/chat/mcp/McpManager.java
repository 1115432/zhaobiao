package com.ai.chat.mcp;

import com.ai.chat.entity.AiMcp;
import com.ai.chat.mapper.McpMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP管理器 - 管理所有MCP客户端实例
 * 
 * 负责MCP服务器的加载、连通性检测、工具调用等生命周期管理。
 * 维护一个ConcurrentHashMap存储所有活跃的MCP客户端实例。
 * 支持重新加载全部MCP服务器（reloadAll），检测连通性并更新online状态。
 * 
 * 连通性检测方式：
 * - stdio：尝试启动进程并完成initialize握手，成功则online=true
 * - sse：尝试HTTP连接SSE地址，可达则online=true
 */
@Slf4j
@Component
public class McpManager {

    /** 活跃的MCP客户端实例映射：mcpId -> McpClient */
    private final ConcurrentHashMap<String, McpClient> clients = new ConcurrentHashMap<>();

    /** MCP配置数据访问 */
    private final McpMapper mcpMapper;

    /**
     * 构造MCP管理器
     * @param mcpMapper MCP配置Mapper
     */
    public McpManager(McpMapper mcpMapper) {
        this.mcpMapper = mcpMapper;
    }

    /**
     * 重新加载全部MCP服务器
     * 
     * 1. 关闭所有现有客户端
     * 2. 查询所有enabled=true的MCP配置
     * 3. 逐个检测连通性（stdio启动进程，sse尝试HTTP连接）
     * 4. 更新online状态到数据库
     * 5. 返回各服务器状态列表
     * 
     * @return 各MCP服务器状态列表
     */
    public List<Map<String, Object>> reloadAll() {
        log.info("开始重新加载全部MCP服务器...");

        // 步骤1：关闭所有现有客户端
        for (Map.Entry<String, McpClient> entry : clients.entrySet()) {
            entry.getValue().close();
        }
        clients.clear();

        // 步骤2：查询所有启用的MCP配置
        List<AiMcp> enabledMcps = mcpMapper.selectList(
                new LambdaQueryWrapper<AiMcp>()
                        .eq(AiMcp::getEnabled, 1)
        );

        List<Map<String, Object>> statusList = new ArrayList<>();

        // 步骤3：逐个检测连通性
        for (AiMcp mcp : enabledMcps) {
            boolean online = false;
            try {
                if ("stdio".equals(mcp.getConnType())) {
                    // stdio方式：启动进程并完成握手
                    McpClient client = new McpClient(mcp.getMcpName());
                    client.start(mcp.getCommand(), mcp.getEnvVars());
                    clients.put(mcp.getId(), client);
                    online = client.isOnline();
                } else if ("sse".equals(mcp.getConnType())) {
                    // sse方式：暂标记为需要手动验证
                    // TODO: 实现SSE连通性检测
                    online = false;
                }
            } catch (Exception e) {
                log.warn("[MCP:{}] 连通性检测失败: {}", mcp.getMcpName(), e.getMessage());
                online = false;
            }

            // 步骤4：更新online状态
            AiMcp update = new AiMcp();
            update.setId(mcp.getId());
            update.setOnline(online ? 1 : 0);
            mcpMapper.updateById(update);

            Map<String, Object> status = new HashMap<>();
            status.put("id", mcp.getId());
            status.put("mcpName", mcp.getMcpName());
            status.put("online", online ? 1 : 0);
            statusList.add(status);

            log.info("[MCP:{}] 连通性检测完成: online={}", mcp.getMcpName(), online);
        }

        return statusList;
    }

    /**
     * 获取所有在线MCP客户端的工具定义
     * 
     * 汇总所有在线MCP服务器提供的工具定义，供LLM调用使用。
     * 每个工具定义包含type、function（name、description、parameters）字段。
     * 
     * @return LLM API格式的工具定义列表
     */
    public List<Map<String, Object>> getAllToolDefs() {
        List<Map<String, Object>> allDefs = new ArrayList<>();
        for (McpClient client : clients.values()) {
            if (client.isOnline()) {
                allDefs.addAll(client.getToolDefs());
            }
        }
        return allDefs;
    }

    /**
     * 调用指定MCP工具
     * 
     * 在所有在线MCP客户端中查找拥有该工具的客户端并执行。
     * 如果多个客户端提供同名工具，使用第一个找到的。
     * 
     * @param toolName 工具名称
     * @param arguments 工具参数
     * @return 工具执行结果文本
     * @throws RuntimeException 工具不存在或执行失败时抛出
     */
    public String callTool(String toolName, Map<String, Object> arguments) {
        for (McpClient client : clients.values()) {
            if (client.isOnline()) {
                // 检查该客户端是否拥有此工具
                for (Map<String, Object> tool : client.getTools()) {
                    if (toolName.equals(tool.get("name"))) {
                        try {
                            return client.callTool(toolName, arguments);
                        } catch (Exception e) {
                            throw new RuntimeException("MCP工具执行失败: " + e.getMessage(), e);
                        }
                    }
                }
            }
        }
        throw new RuntimeException("MCP工具不存在: " + toolName);
    }

    /**
     * 关闭指定MCP客户端
     * @param mcpId MCP配置ID
     */
    public void closeClient(String mcpId) {
        McpClient client = clients.remove(mcpId);
        if (client != null) {
            client.close();
        }
    }

    /**
     * 关闭所有MCP客户端
     */
    public void closeAll() {
        for (McpClient client : clients.values()) {
            client.close();
        }
        clients.clear();
    }
}
