package com.ai.chat.controller;

import com.ai.chat.common.R;
import com.ai.chat.dto.SkillCreateDTO;
import com.ai.chat.dto.SkillQueryDTO;
import com.ai.chat.dto.SkillUpdateDTO;
import com.ai.chat.service.SkillService;
import com.ai.chat.vo.SkillVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 技能管理控制器
 * 
 * 提供技能管理的全部API接口，基础路径：/api/skill
 * 包含新增、更新、删除、查询、启用/禁用等接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/skill")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    /** 新增技能 */
    @PostMapping("/add")
    public R<Void> addSkill(@RequestBody SkillCreateDTO dto) {
        skillService.addSkill(dto);
        return R.ok();
    }

    /** 更新技能 */
    @PutMapping("/update/{id}")
    public R<Void> updateSkill(@PathVariable String id, @RequestBody SkillUpdateDTO dto) {
        dto.setId(id);
        skillService.updateSkill(dto);
        return R.ok();
    }

    /** 删除技能 */
    @DeleteMapping("/delete/{id}")
    public R<Void> deleteSkill(@PathVariable String id) {
        skillService.deleteSkill(id);
        return R.ok();
    }

    /** 分页查询技能列表 */
    @PostMapping("/list")
    public R<com.ai.chat.common.PageVO<SkillVO>> getSkillPage(@RequestBody SkillQueryDTO dto) {
        return R.ok(skillService.getSkillPage(dto));
    }

    /** 切换启用/禁用状态 */
    @PutMapping("/toggleEnabled/{id}")
    public R<Void> toggleEnabled(@PathVariable String id) {
        skillService.toggleEnabled(id);
        return R.ok();
    }
}
