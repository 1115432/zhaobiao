package com.ai.chat.mapper;

import com.ai.chat.entity.AiSkill;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 技能数据访问接口
 * 
 * 继承MyBatis-Plus BaseMapper，提供技能表的基础CRUD操作。
 */
public interface SkillMapper extends BaseMapper<AiSkill> {
}
