package com.ai.chat.mapper;

import com.ai.chat.entity.AiRule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 规则数据访问接口
 * 
 * 继承MyBatis-Plus BaseMapper，提供规则表的基础CRUD操作。
 */
public interface RuleMapper extends BaseMapper<AiRule> {
}
