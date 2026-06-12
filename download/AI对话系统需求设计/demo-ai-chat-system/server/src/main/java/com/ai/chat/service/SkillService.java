package com.ai.chat.service;

import com.ai.chat.common.PageVO;
import com.ai.chat.dto.SkillCreateDTO;
import com.ai.chat.dto.SkillQueryDTO;
import com.ai.chat.dto.SkillUpdateDTO;
import com.ai.chat.entity.AiSkill;
import com.ai.chat.vo.SkillVO;

import java.util.List;

/**
 * 技能管理服务接口
 * 
 * 提供技能管理的核心业务方法，包括：
 * - 新增/更新/删除技能
 * - 分页查询技能列表
 * - 启用/禁用技能
 * - 获取所有启用的技能（供sendMsg调用）
 */
public interface SkillService {

    /** 新增技能 */
    void addSkill(SkillCreateDTO dto);

    /** 更新技能 */
    void updateSkill(SkillUpdateDTO dto);

    /** 逻辑删除技能 */
    void deleteSkill(String id);

    /** 分页查询技能列表 */
    PageVO<SkillVO> getSkillPage(SkillQueryDTO dto);

    /** 切换启用/禁用状态 */
    void toggleEnabled(String id);

    /** 获取所有启用的技能（供sendMsg调用） */
    List<AiSkill> getEnabledSkills();
}
