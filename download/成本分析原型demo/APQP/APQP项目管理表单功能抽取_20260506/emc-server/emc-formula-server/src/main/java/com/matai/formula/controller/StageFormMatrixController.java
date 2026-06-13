package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.StageFormMatrixQuery;
import com.matai.formula.pojo.dto.StageFormMatrixSaveDto;
import com.matai.formula.pojo.vo.StageFormMatrixListVo;
import com.matai.formula.service.IStageFormMatrixService;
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
 * 矩阵配置管理控制器
 *
 * @author AI
 * @date 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/stage-form-matrix")
@Tag(name = "矩阵配置管理", description = "APQP阶段-表单-分类矩阵配置管理相关接口")
@RequiredArgsConstructor
public class StageFormMatrixController {

    private final IStageFormMatrixService stageFormMatrixService;

    @PostMapping("/list")
    @Operation(summary = "查询矩阵配置列表", description = "分页查询矩阵配置列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<StageFormMatrixListVo>> list(@Validated @RequestBody StageFormMatrixQuery query) {
        return ResponseUtil.success(stageFormMatrixService.list(query));
    }

    @PostMapping("/save")
    @Operation(summary = "保存矩阵配置", description = "新增或编辑矩阵配置",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> save(@Validated @RequestBody StageFormMatrixSaveDto dto) {
        return ResponseUtil.success(stageFormMatrixService.save(dto));
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除矩阵配置", description = "删除矩阵配置，返回ok/not_found",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<String> delete(@PathVariable Long id) {
        return ResponseUtil.success(stageFormMatrixService.delete(id));
    }
}
