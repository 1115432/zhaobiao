package com.ai.chat.service;

import com.ai.chat.common.PageVO;
import com.ai.chat.dto.RuleCreateDTO;
import com.ai.chat.dto.RuleQueryDTO;
import com.ai.chat.dto.RuleUpdateDTO;
import com.ai.chat.entity.AiRule;
import com.ai.chat.vo.RuleVO;

import java.util.List;

/**
 * 规则管理服务接口
 * 
 * 提供规则管理的核心业务方法，包括：
 * - 新增/更新/删除规则
 * - 分页查询规则列表
 * - 启用/禁用规则
 * - 规则优先级上移/下移
 * - 获取所有启用的规则按优先级排序（供sendMsg调用）
 */
public interface RuleService {

    /** 新增规则 */
    void addRule(RuleCreateDTO dto);

    /** 更新规则 */
    void updateRule(RuleUpdateDTO dto);

    /** 逻辑删除规则 */
    void deleteRule(String id);

    /** 分页查询规则列表 */
    PageVO<RuleVO> getRulePage(RuleQueryDTO dto);

    /** 切换启用/禁用状态 */
    void toggleEnabled(String id);

    /** 规则优先级上移（交换priority_order） */
    void moveUp(String id);

    /** 规则优先级下移（交换priority_order） */
    void moveDown(String id);

    /** 获取所有启用的规则按priority_order排序（供sendMsg调用） */
    List<AiRule> getEnabledRules();
}
