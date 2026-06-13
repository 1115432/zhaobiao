package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.pojo.bo.MaterialReplaceBo;
import com.matai.formula.pojo.bo.MaterialReplaceGroupBo;
import com.matai.formula.pojo.bo.MaterialReplaceQuery;
import com.matai.formula.pojo.vo.MaterialReplaceGroupVo;
import com.matai.formula.pojo.vo.MaterialReplaceVo;
import com.matai.formula.service.IMaterialReplaceService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 原料替代控制器
 *
 * @author Matai
 * @date 2025-01-22
 */
@RestController
@RequestMapping("/api/emc-formula/material-replace")
@RequiredArgsConstructor
@Validated
@Tag(name = "原料替代管理", description = "原料替代相关接口")
public class MaterialReplaceController {

    private final IMaterialReplaceService materialReplaceService;

    @PostMapping("/list")
    @Operation(summary = "分页查询原料替代列表", description = "支持通过原料名称搜索，模糊匹配原料名称和替换原料名称")
    public R<List<MaterialReplaceVo>> listMaterialReplaces(@RequestBody MaterialReplaceQuery query) {
        List<MaterialReplaceVo> result = materialReplaceService.listMaterialReplaces(query);
        return ResponseUtil.success(result);
    }

    @PostMapping
    @Operation(summary = "创建原料替代")
    public R<Long> createMaterialReplace(@RequestBody MaterialReplaceBo materialReplaceBo) {
        Long id = materialReplaceService.createMaterialReplace(materialReplaceBo);
        return R.ok(id);
    }

    @PostMapping("/update")
    @Operation(summary = "更新原料替代")
    public R<Boolean> updateMaterialReplace(@RequestBody MaterialReplaceBo materialReplaceBo) {
        Boolean result = materialReplaceService.updateMaterialReplace(materialReplaceBo);
        return R.ok(result);
    }

    @PostMapping("/replace-group")
    @Operation(summary = "按旧编码整体维护替代品集合", description = "删除该旧编码下全部既有替代关系后，按提交列表重建（事务）")
    public R<Boolean> replaceMaterialGroup(@Valid @RequestBody MaterialReplaceGroupBo bo) {
        Boolean result = materialReplaceService.replaceMaterialGroup(bo);
        return R.ok(result);
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除原料替代")
    public R<Boolean> deleteMaterialReplace(
            @Parameter(description = "原料替代ID", required = true)
            @PathVariable Long id) {
        Boolean result = materialReplaceService.deleteMaterialReplace(id);
        return R.ok(result);
    }

    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除原料替代")
    public R<Boolean> deleteMaterialReplaces(
            @Parameter(description = "原料替代ID列表", required = true)
            @RequestBody List<Long> idList) {
        Boolean result = materialReplaceService.batchDeleteMaterialReplaces(idList);
        return R.ok(result);
    }

    @PostMapping("/list-by-material-ids")
    @Operation(summary = "根据原料ID列表查询原料替换关系（按原料分组）", description = "根据提供的原料ID列表，递归查询每个原料对应的所有替换关系（包括直接和间接替换），返回按原料分组的一对多关系。例如：A->B、A->C、A->D、D->F、F->G，查询A时返回B、C、D、F、G")
    public R<List<MaterialReplaceGroupVo>> listMaterialReplacesByMaterialIds(
            @Parameter(description = "原料ID列表", required = true)
            @RequestBody List<Long> materialIds) {
        List<MaterialReplaceGroupVo> result = materialReplaceService.listMaterialReplaceGroupsByMaterialIds(materialIds);
        return ResponseUtil.success(result);
    }
}