package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.StageTplQuery;
import com.matai.formula.pojo.dto.StageTplCreateDto;
import com.matai.formula.pojo.dto.StageTplUpdateDto;
import com.matai.formula.pojo.vo.StageTplListVo;
import com.matai.formula.service.IStageTplService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 阶段主数据管理控制器
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/stage-tpl")
@Tag(name = "阶段主数据管理", description = "APQP阶段主数据管理相关接口")
@RequiredArgsConstructor
public class StageTplController {

    private final IStageTplService stageTplService;

    @PostMapping("/list")
    @Operation(summary = "查询阶段主数据列表", description = "分页查询阶段主数据列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<StageTplListVo>> list(@Validated @RequestBody StageTplQuery query) {
        return ResponseUtil.success(stageTplService.list(query));
    }

    @PostMapping("/create")
    @Operation(summary = "新建阶段主数据", description = "创建新的阶段主数据",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> create(@Validated @RequestBody StageTplCreateDto dto) {
        return ResponseUtil.success(stageTplService.create(dto));
    }

    @PostMapping("/update")
    @Operation(summary = "编辑阶段主数据", description = "更新阶段主数据信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> update(@Validated @RequestBody StageTplUpdateDto dto) {
        return ResponseUtil.success(stageTplService.update(dto));
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除阶段主数据", description = "删除阶段主数据（含引用校验），返回ok/used/not_found",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<String> delete(@PathVariable Long id) {
        return ResponseUtil.success(stageTplService.delete(id));
    }
}
