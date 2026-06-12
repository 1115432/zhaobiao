package com.ai.chat.service.impl;

import com.ai.chat.common.BusinessException;
import com.ai.chat.common.PageVO;
import com.ai.chat.dto.SkillCreateDTO;
import com.ai.chat.dto.SkillQueryDTO;
import com.ai.chat.dto.SkillUpdateDTO;
import com.ai.chat.entity.AiMcp;
import com.ai.chat.entity.AiSkill;
import com.ai.chat.mapper.McpMapper;
import com.ai.chat.mapper.SkillMapper;
import com.ai.chat.service.SkillService;
import com.ai.chat.vo.SkillVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 技能管理服务实现类
 * 
 * 实现技能的CRUD、启用/禁用、获取启用技能列表等业务逻辑。
 * 技能可关联MCP服务器，查询时冗余返回MCP名称便于前端展示。
 */
@Slf4j
@Service
public class SkillServiceImpl implements SkillService {

    private final SkillMapper skillMapper;
    private final McpMapper mcpMapper;

    public SkillServiceImpl(SkillMapper skillMapper, McpMapper mcpMapper) {
        this.skillMapper = skillMapper;
        this.mcpMapper = mcpMapper;
    }

    /** 新增技能 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSkill(SkillCreateDTO dto) {
        // 校验关联MCP是否存在
        if (dto.getMcpId() != null && !dto.getMcpId().isBlank()) {
            AiMcp mcp = mcpMapper.selectById(dto.getMcpId());
            if (mcp == null) throw new BusinessException("关联的MCP服务器不存在");
        }
        AiSkill skill = new AiSkill();
        BeanUtils.copyProperties(dto, skill);
        skill.setEnabled(1);
        skill.setCreateBy("system");
        skillMapper.insert(skill);
    }

    /** 更新技能 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSkill(SkillUpdateDTO dto) {
        AiSkill skill = skillMapper.selectById(dto.getId());
        if (skill == null) throw new BusinessException("技能不存在");
        if (dto.getSkillName() != null) skill.setSkillName(dto.getSkillName());
        if (dto.getDescription() != null) skill.setDescription(dto.getDescription());
        if (dto.getMcpId() != null) skill.setMcpId(dto.getMcpId());
        if (dto.getSkillContent() != null) skill.setSkillContent(dto.getSkillContent());
        skill.setUpdateBy("system");
        skillMapper.updateById(skill);
    }

    /** 逻辑删除技能 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSkill(String id) {
        AiSkill skill = skillMapper.selectById(id);
        if (skill == null) throw new BusinessException("技能不存在");
        skillMapper.deleteById(id);
    }

    /** 分页查询技能列表 */
    @Override
    public PageVO<SkillVO> getSkillPage(SkillQueryDTO dto) {
        LambdaQueryWrapper<AiSkill> wrapper = new LambdaQueryWrapper<>();
        if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
            wrapper.like(AiSkill::getSkillName, dto.getKeyword());
        }
        wrapper.orderByDesc(AiSkill::getCreateTime);
        Page<AiSkill> page = skillMapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        List<SkillVO> voList = page.getRecords().stream().map(s -> {
            SkillVO vo = new SkillVO();
            BeanUtils.copyProperties(s, vo);
            // 冗余查询MCP名称
            if (s.getMcpId() != null && !s.getMcpId().isBlank()) {
                AiMcp mcp = mcpMapper.selectById(s.getMcpId());
                if (mcp != null) vo.setMcpName(mcp.getMcpName());
            }
            return vo;
        }).collect(Collectors.toList());
        return new PageVO<>(voList, page.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    /** 切换启用/禁用状态 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleEnabled(String id) {
        AiSkill skill = skillMapper.selectById(id);
        if (skill == null) throw new BusinessException("技能不存在");
        skill.setEnabled(skill.getEnabled() == 1 ? 0 : 1);
        skill.setUpdateBy("system");
        skillMapper.updateById(skill);
    }

    /** 获取所有启用的技能（供sendMsg调用） */
    @Override
    public List<AiSkill> getEnabledSkills() {
        return skillMapper.selectList(
                new LambdaQueryWrapper<AiSkill>().eq(AiSkill::getEnabled, 1));
    }
}
