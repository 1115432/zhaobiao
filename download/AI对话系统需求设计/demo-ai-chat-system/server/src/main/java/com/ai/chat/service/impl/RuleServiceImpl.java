package com.ai.chat.service.impl;

import com.ai.chat.common.BusinessException;
import com.ai.chat.common.PageVO;
import com.ai.chat.dto.RuleCreateDTO;
import com.ai.chat.dto.RuleQueryDTO;
import com.ai.chat.dto.RuleUpdateDTO;
import com.ai.chat.entity.AiRule;
import com.ai.chat.mapper.RuleMapper;
import com.ai.chat.service.RuleService;
import com.ai.chat.vo.RuleVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 规则管理服务实现类
 * 
 * 实现规则的CRUD、启用/禁用、优先级上移/下移等业务逻辑。
 * 新增规则时自动计算priorityOrder（当前最大值+1）。
 * 上移/下移通过交换相邻规则的priorityOrder实现。
 */
@Slf4j
@Service
public class RuleServiceImpl implements RuleService {

    private final RuleMapper ruleMapper;

    public RuleServiceImpl(RuleMapper ruleMapper) {
        this.ruleMapper = ruleMapper;
    }

    /** 新增规则，自动计算priorityOrder */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRule(RuleCreateDTO dto) {
        // 校验优先级有效性
        if (!List.of("high", "medium", "low").contains(dto.getPriority())) {
            throw new BusinessException("无效的优先级: " + dto.getPriority());
        }
        // 自动计算priorityOrder：当前最大值+1
        Integer maxOrder = ruleMapper.selectList(
                new LambdaQueryWrapper<AiRule>().orderByDesc(AiRule::getPriorityOrder).last("LIMIT 1")
        ).stream().map(AiRule::getPriorityOrder).findFirst().orElse(0);
        AiRule rule = new AiRule();
        BeanUtils.copyProperties(dto, rule);
        rule.setPriorityOrder(maxOrder + 1);
        rule.setEnabled(1);
        rule.setCreateBy("system");
        ruleMapper.insert(rule);
    }

    /** 更新规则 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRule(RuleUpdateDTO dto) {
        AiRule rule = ruleMapper.selectById(dto.getId());
        if (rule == null) throw new BusinessException("规则不存在");
        if (dto.getRuleName() != null) rule.setRuleName(dto.getRuleName());
        if (dto.getRuleContent() != null) rule.setRuleContent(dto.getRuleContent());
        if (dto.getPriority() != null) {
            if (!List.of("high", "medium", "low").contains(dto.getPriority())) {
                throw new BusinessException("无效的优先级: " + dto.getPriority());
            }
            rule.setPriority(dto.getPriority());
        }
        rule.setUpdateBy("system");
        ruleMapper.updateById(rule);
    }

    /** 逻辑删除规则 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRule(String id) {
        AiRule rule = ruleMapper.selectById(id);
        if (rule == null) throw new BusinessException("规则不存在");
        ruleMapper.deleteById(id);
    }

    /** 分页查询规则列表 */
    @Override
    public PageVO<RuleVO> getRulePage(RuleQueryDTO dto) {
        LambdaQueryWrapper<AiRule> wrapper = new LambdaQueryWrapper<>();
        if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
            wrapper.like(AiRule::getRuleName, dto.getKeyword());
        }
        wrapper.orderByAsc(AiRule::getPriorityOrder);
        Page<AiRule> page = ruleMapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        List<RuleVO> voList = page.getRecords().stream().map(r -> {
            RuleVO vo = new RuleVO();
            BeanUtils.copyProperties(r, vo);
            return vo;
        }).collect(Collectors.toList());
        return new PageVO<>(voList, page.getTotal(), dto.getPageNum(), dto.getPageSize());
    }

    /** 切换启用/禁用状态 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleEnabled(String id) {
        AiRule rule = ruleMapper.selectById(id);
        if (rule == null) throw new BusinessException("规则不存在");
        rule.setEnabled(rule.getEnabled() == 1 ? 0 : 1);
        rule.setUpdateBy("system");
        ruleMapper.updateById(rule);
    }

    /** 规则优先级上移（与上一条交换priorityOrder） */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveUp(String id) {
        AiRule current = ruleMapper.selectById(id);
        if (current == null) throw new BusinessException("规则不存在");
        if (current.getPriorityOrder() <= 1) throw new BusinessException("已在最前，无法上移");
        // 查找上一条规则（priorityOrder比当前小的最大值）
        AiRule prev = ruleMapper.selectList(
                new LambdaQueryWrapper<AiRule>()
                        .lt(AiRule::getPriorityOrder, current.getPriorityOrder())
                        .orderByDesc(AiRule::getPriorityOrder)
                        .last("LIMIT 1")
        ).stream().findFirst().orElse(null);
        if (prev == null) throw new BusinessException("已在最前，无法上移");
        // 交换priorityOrder
        int tmpOrder = current.getPriorityOrder();
        current.setPriorityOrder(prev.getPriorityOrder());
        prev.setPriorityOrder(tmpOrder);
        ruleMapper.updateById(current);
        ruleMapper.updateById(prev);
    }

    /** 规则优先级下移（与下一条交换priorityOrder） */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveDown(String id) {
        AiRule current = ruleMapper.selectById(id);
        if (current == null) throw new BusinessException("规则不存在");
        // 查找下一条规则（priorityOrder比当前大的最小值）
        AiRule next = ruleMapper.selectList(
                new LambdaQueryWrapper<AiRule>()
                        .gt(AiRule::getPriorityOrder, current.getPriorityOrder())
                        .orderByAsc(AiRule::getPriorityOrder)
                        .last("LIMIT 1")
        ).stream().findFirst().orElse(null);
        if (next == null) throw new BusinessException("已在最后，无法下移");
        // 交换priorityOrder
        int tmpOrder = current.getPriorityOrder();
        current.setPriorityOrder(next.getPriorityOrder());
        next.setPriorityOrder(tmpOrder);
        ruleMapper.updateById(current);
        ruleMapper.updateById(next);
    }

    /** 获取所有启用的规则按priority_order排序 */
    @Override
    public List<AiRule> getEnabledRules() {
        return ruleMapper.selectList(
                new LambdaQueryWrapper<AiRule>()
                        .eq(AiRule::getEnabled, 1)
                        .orderByAsc(AiRule::getPriorityOrder));
    }
}
