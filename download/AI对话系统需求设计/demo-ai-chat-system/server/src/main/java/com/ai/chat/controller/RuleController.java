package com.ai.chat.controller;

import com.ai.chat.common.R;
import com.ai.chat.dto.RuleCreateDTO;
import com.ai.chat.dto.RuleQueryDTO;
import com.ai.chat.dto.RuleUpdateDTO;
import com.ai.chat.service.RuleService;
import com.ai.chat.vo.RuleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 规则管理控制器
 * 
 * 提供规则管理的全部API接口，基础路径：/api/rule
 * 包含新增、更新、删除、查询、启用/禁用、上移、下移等接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/rule")
public class RuleController {

    private final RuleService ruleService;

    public RuleController(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    /** 新增规则 */
    @PostMapping("/add")
    public R<Void> addRule(@RequestBody RuleCreateDTO dto) {
        ruleService.addRule(dto);
        return R.ok();
    }

    /** 更新规则 */
    @PutMapping("/update/{id}")
    public R<Void> updateRule(@PathVariable String id, @RequestBody RuleUpdateDTO dto) {
        dto.setId(id);
        ruleService.updateRule(dto);
        return R.ok();
    }

    /** 删除规则 */
    @DeleteMapping("/delete/{id}")
    public R<Void> deleteRule(@PathVariable String id) {
        ruleService.deleteRule(id);
        return R.ok();
    }

    /** 分页查询规则列表 */
    @PostMapping("/list")
    public R<com.ai.chat.common.PageVO<RuleVO>> getRulePage(@RequestBody RuleQueryDTO dto) {
        return R.ok(ruleService.getRulePage(dto));
    }

    /** 切换启用/禁用状态 */
    @PutMapping("/toggleEnabled/{id}")
    public R<Void> toggleEnabled(@PathVariable String id) {
        ruleService.toggleEnabled(id);
        return R.ok();
    }

    /** 规则优先级上移 */
    @PutMapping("/moveUp/{id}")
    public R<Void> moveUp(@PathVariable String id) {
        ruleService.moveUp(id);
        return R.ok();
    }

    /** 规则优先级下移 */
    @PutMapping("/moveDown/{id}")
    public R<Void> moveDown(@PathVariable String id) {
        ruleService.moveDown(id);
        return R.ok();
    }
}
