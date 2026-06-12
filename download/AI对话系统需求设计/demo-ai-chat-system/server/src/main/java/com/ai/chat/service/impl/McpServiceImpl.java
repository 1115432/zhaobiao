package com.ai.chat.service.impl;

import com.ai.chat.common.BusinessException;
import com.ai.chat.common.PageVO;
import com.ai.chat.dto.McpCreateDTO;
import com.ai.chat.dto.McpQueryDTO;
import com.ai.chat.dto.McpUpdateDTO;
import com.ai.chat.entity.AiMcp;
import com.ai.chat.mapper.McpMapper;
import com.ai.chat.mcp.McpManager;
import com.ai.chat.service.McpService;
import com.ai.chat.vo.McpStatusVO;
import com.ai.chat.vo.McpVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MCP管理服务实现类
 * 
 * 实现MCP服务器配置的CRUD、启用/禁用、重新加载等业务逻辑。
 * 重新加载时调用McpManager.reloadAll()检测连通性并更新online状态。
 */
@Slf4j
@Service
public class McpServiceImpl implements McpService {

    private final ObjectMapper objectMapper;
    private final McpMapper mcpMapper;
    private final McpManager mcpManager;

    public McpServiceImpl(ObjectMapper objectMapper, McpMapper mcpMapper, McpManager mcpManager) {
        this.objectMapper = objectMapper;
        this.mcpMapper = mcpMapper;
        this.mcpManager = mcpManager;
    }

    /** 新增MCP服务器配置 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMcp(McpCreateDTO dto) {
        // 校验连接方式与必填字段
        if ("stdio".equals(dto.getConnType()) && (dto.getCommand() == null || dto.getCommand().isBlank())) {
            throw new BusinessException("stdio方式必须填写启动命令");
        }
        if ("sse".equals(dto.getConnType()) && (dto.getSseUrl() == null || dto.getSseUrl().isBlank())) {
            throw new BusinessException("sse方式必须填写SSE地址");
        }
        AiMcp mcp = new AiMcp();
        BeanUtils.copyProperties(dto, mcp);
        mcp.setEnabled(1);
        mcp.setOnline(0);
        mcp.setCreateBy("system");
        mcpMapper.insert(mcp);
    }

    /** 更新MCP服务器配置 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMcp(McpUpdateDTO dto) {
        AiMcp mcp = mcpMapper.selectById(dto.getId());
        if (mcp == null) throw new BusinessException("MCP配置不存在");
        if (dto.getMcpName() != null) mcp.setMcpName(dto.getMcpName());
        if (dto.getConnType() != null) mcp.setConnType(dto.getConnType());
        if (dto.getCommand() != null) mcp.setCommand(dto.getCommand());
        if (dto.getSseUrl() != null) mcp.setSseUrl(dto.getSseUrl());
        if (dto.getEnvVars() != null) mcp.setEnvVars(dto.getEnvVars());
        if (dto.getDescription() != null) mcp.setDescription(dto.getDescription());
        mcp.setUpdateBy("system");
        mcpMapper.updateById(mcp);
        // 关闭旧客户端，下次reloadAll时重新连接
        mcpManager.closeClient(dto.getId());
    }

    /** 逻辑删除MCP服务器 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMcp(String id) {
        AiMcp mcp = mcpMapper.selectById(id);
        if (mcp == null) throw new BusinessException("MCP配置不存在");
        mcpMapper.deleteById(id);
        mcpManager.closeClient(id);
    }

    /** 分页查询MCP列表 */
    @Override
    public PageVO<McpVO> getMcpPage(McpQueryDTO dto) {
        LambdaQueryWrapper<AiMcp> wrapper = new LambdaQueryWrapper<>();
        if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
            wrapper.like(AiMcp::getMcpName, dto.getKeyword());
        }
        wrapper.orderByDesc(AiMcp::getCreateTime);
        Page<AiMcp> page = mcpMapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        List<McpVO> voList = page.getRecords().stream().map(m -> {
            McpVO vo = new McpVO();
            BeanUtils.copyProperties(m, vo);
            return vo;
        }).collect(Collectors.toList());
        return new PageVO<>(voList, page.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    /** 切换启用/禁用状态 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleEnabled(String id) {
        AiMcp mcp = mcpMapper.selectById(id);
        if (mcp == null) throw new BusinessException("MCP配置不存在");
        mcp.setEnabled(mcp.getEnabled() == 1 ? 0 : 1);
        mcp.setUpdateBy("system");
        mcpMapper.updateById(mcp);
        if (mcp.getEnabled() == 0) mcpManager.closeClient(id);
    }

    /** 重新加载全部MCP并检测连通性 */
    @Override
    public List<McpStatusVO> reloadAll() {
        List<Map<String, Object>> statusList = mcpManager.reloadAll();
        return statusList.stream().map(s -> {
            McpStatusVO vo = new McpStatusVO();
            vo.setId((String) s.get("id"));
            vo.setMcpName((String) s.get("mcpName"));
            vo.setOnline((Integer) s.get("online"));
            return vo;
        }).collect(Collectors.toList());
    }

    /** 查看MCP配置JSON */
    @Override
    public String viewJson(String id) {
        AiMcp mcp = mcpMapper.selectById(id);
        if (mcp == null) throw new BusinessException("MCP配置不存在");
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(mcp);
        } catch (Exception e) {
            return "{}";
        }
    }
}
