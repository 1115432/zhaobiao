package com.matai.formula.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.matai.core.domain.R;
import com.matai.core.validate.Create;
import com.matai.core.validate.Update;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.FormulaBo;
import com.matai.formula.pojo.bo.FormulaQuery;
import com.matai.formula.pojo.dto.CreateBallMillCodeDto;
import com.matai.formula.pojo.vo.*;
import com.matai.formula.service.IFormulaModelService;
import com.matai.formula.service.IFormulaService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 配方基础信息管理控制器
 *
 * @author Matai
 * @date 2025-08-04
 */
@RestController
@RequestMapping("/api/emc-formula/formula")
@RequiredArgsConstructor
@Tag(name = "配方管理", description = "配方相关接口")
public class FormulaController {

    private final IFormulaService formulaService;
    private final IFormulaModelService formulaModelService;

    /**
     * 分页查询配方列表
     */
    @PostMapping("/list-formula")
    @Operation(summary = "分页查询配方列表", description = "根据条件分页查询配方基础信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormulaListVo>> list(@RequestBody FormulaQuery query) {
        return ResponseUtil.success(formulaService.listFormula(query));
    }

    /**
     * 查询配方详情
     */
    @GetMapping("/get-formula/{id}")
    @Operation(summary = "查询配方详情", description = "根据ID查询配方基础信息详情",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<FormulaDetailVo> detail(@PathVariable Long id) {
        return ResponseUtil.success(formulaService.getFormula(id));
    }

    /**
     * 创建配方
     */
    @PostMapping("/create-formula")
    @Operation(summary = "创建配方", description = "创建新的配方基础信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> create(@Validated(Create.class) @RequestBody FormulaBo bo) {
        return ResponseUtil.success(formulaService.addFormula(bo));
    }

    /**
     * 更新配方
     */
    @PostMapping("/update-formula")
    @Operation(summary = "更新配方", description = "更新配方基础信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> update(@Validated(Update.class) @RequestBody FormulaBo bo) {
        formulaService.updateFormula(bo);
        return ResponseUtil.success();
    }

    /**
     * 删除配方
     */
    @PostMapping("/delete-formula")
    @Operation(summary = "删除配方", description = "逻辑删除配方基础信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> delete(@RequestBody Collection<Long> ids) {
        formulaService.deleteFormula(ids);
        return ResponseUtil.success();
    }

    @PostMapping("/list-psd")
    @Operation(summary = "查询粒度数据列表", description = "根据配方ID查询粒度数据",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormulaPsdVo>> listPsd(@RequestBody Collection<Long> ids) {
        return ResponseUtil.success(formulaService.listPsd(ids));
    }

    /**
     * 根据B/H规则获取合并后的原料明细
     */
    @GetMapping("/get-merge-material-by-bh-rule/{formulaId}")
    @Operation(summary = "根据B/H规则获取合并后的原料明细", description = "接收配方ID，返回处理后的配方原料明细",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<MergedMaterialDetailVo> getMergeMaterialByBhRule(@PathVariable Long formulaId) {
        return ResponseUtil.success(formulaService.getMergeMaterialByBhRule(formulaId));
    }

    /**
     * 根据B/H规则获取合并后的原料明细
     */
    @PostMapping("/merge-material-by-bh-rule")
    @Operation(summary = "根据B/H规则获取合并后的原料明细", security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<MergedMaterialDetailVo> mergeMaterialByBhRule(@RequestBody CreateBallMillCodeDto dto) {
        return ResponseUtil.success(formulaService.mergeMaterialByBhRule(dto));
    }

    /**
     * 发布配方
     */
    @PostMapping("/publish-formula/{id}")
    @Operation(summary = "发布配方", description = "将配方状态更改为发布状态",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> publishFormula(@PathVariable Long id) {
        formulaService.publishFormula(id);
        return ResponseUtil.success();
    }

    /**
     * 撤回配方
     */
    @PostMapping("/withdraw-formula/{id}")
    @Operation(summary = "撤回配方", description = "将配方状态更改为草稿状态",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> withdrawFormula(@PathVariable Long id) {
        formulaService.withdrawFormula(id);
        return ResponseUtil.success();
    }

    /**
     * 获取当前登录用户创建的配方（按配方型号分组）
     */
    @GetMapping("/get-current-user-formulas")
    @Operation(summary = "获取当前登录用户创建的配方", description = "查询当前登录用户创建的所有配方，按配方型号分组",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormulaModelVo>> getCurrentUserFormulas() {
        return ResponseUtil.success(formulaService.getCurrentUserFormulas());
    }

    /**
     * 获取所有配方，按照创建人组装成List<FormulaUserVo>返回
     */
    @GetMapping("/list-formulas-group-by-user")
    @Operation(summary = "获取所有配方按创建人分组", description = "查询所有配方，按照创建人分组返回",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormulaUserVo>> listFormulasGroupByUser() {
        return ResponseUtil.success(formulaService.listFormulasGroupByUser());
    }

    /**
     * 创建配方型号
     */
    @PostMapping("/create-formula-model")
    @Operation(summary = "创建配方型号", description = "创建新的配方型号",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> createFormulaModel(@RequestBody java.util.Map<String, String> params) {
        String modelCode = params.get("modelCode");
        String modelName = params.get("modelName");
        return ResponseUtil.success(formulaModelService.createFormulaModel(modelCode, modelName));
    }

    /**
     * 锁定配方
     */
    @PostMapping("/lock-formula/{id}")
    @Operation(summary = "锁定配方", description = "将配方状态改为锁定状态（下单后）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> lockFormula(@PathVariable Long id) {
        formulaService.lockFormula(id);
        return ResponseUtil.success();
    }

    /**
     * 批量计算配方的total和wax值
     * @param params 包含配方ID列表的请求参数
     * @return 每个配方的total和wax计算结果列表
     */
    @PostMapping("/calculate-summary")
    @Operation(summary = "批量计算配方汇总值", description = "计算多个配方的total（配比总和）和wax（脱模剂占比总和）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<FormulaSummaryVo>> calculateSummary(@RequestBody Map<String, List<Long>> params) {
        List<Long> formulaIds = params.get("formulaIds");
        if (CollectionUtil.isEmpty(formulaIds)) {
            return ResponseUtil.success(new ArrayList<>());
        }
        List<FormulaSummaryVo> results = formulaService.calculateSummary(formulaIds);
        return ResponseUtil.success(results);
    }

    @PostMapping("/export-comparison")
    @Operation(summary = "导出配方对比Excel", description = "导出配方粒度分布数据对比Excel文件",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public void exportComparison(@RequestBody List<String> formulaIds, HttpServletResponse response) {
        formulaService.exportComparison(formulaIds, response);
    }

}
