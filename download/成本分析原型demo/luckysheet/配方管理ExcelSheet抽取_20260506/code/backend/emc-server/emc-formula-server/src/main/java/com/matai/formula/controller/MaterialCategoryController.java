package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.core.validate.Create;
import com.matai.core.validate.Update;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.MaterialCategoryBo;
import com.matai.formula.pojo.bo.MaterialCategoryQuery;
import com.matai.formula.pojo.vo.MaterialCategoryDetailVo;
import com.matai.formula.pojo.vo.MaterialCategoryListVo;
import com.matai.formula.service.IMaterialCategoryService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

/**
 * 原料类型管理控制器
 *
 * @author Matai
 * @date 2025-08-04
 */
@RestController
@RequestMapping("/api/emc-formula/material-category")
@Tag(name = "原料类型管理", description = "原料类型管理相关操作接口")
@RequiredArgsConstructor
public class MaterialCategoryController {

    private final IMaterialCategoryService materialCategoryService;

    @PostMapping("/list-category")
    @Operation(summary = "分页查询原料分类", description = "查询原料分类列表", security = @SecurityRequirement(name =
            SsoConfig.HEADER_TOKEN))
    public R<List<MaterialCategoryListVo>> list(@RequestBody MaterialCategoryQuery query) {
        return ResponseUtil.success(materialCategoryService.listCategory(query));
    }

    @PostMapping("/list-material-and-intermediate-category")
    @Operation(summary = "分页查询原料中间体分类", description = "查询原料中间体分类列表", security = @SecurityRequirement(name =
            SsoConfig.HEADER_TOKEN))
    public R<List<MaterialCategoryListVo>> listMaterialAndIntermediateCategory(@RequestBody MaterialCategoryQuery query) {
        List<MaterialCategoryListVo> result = materialCategoryService.listMaterialAndIntermediateCategory(query);
        return ResponseUtil.success(result);
    }

    @GetMapping("/get-category/{id}")
    @Operation(summary = "获取原料分类详情", description = "获取原料分类详细信息", security = @SecurityRequirement(name =
            SsoConfig.HEADER_TOKEN))
    public R<MaterialCategoryDetailVo> getById(@PathVariable Long id) {
        return ResponseUtil.success(materialCategoryService.getCategory(id));
    }

    @PostMapping("/create-category")
    @Operation(summary = "创建原料分类", description = "创建原料分类", security = @SecurityRequirement(name =
            SsoConfig.HEADER_TOKEN))
    public R<Long> create(@Validated(Create.class) @RequestBody MaterialCategoryBo bo) {
        return ResponseUtil.success(materialCategoryService.addCategory(bo));
    }

    @PostMapping("/update-category")
    @Operation(summary = "更新原料分类", description = "更新原料分类", security = @SecurityRequirement(name =
            SsoConfig.HEADER_TOKEN))
    public R<Void> update(@Validated(Update.class) @RequestBody MaterialCategoryBo bo) {
        materialCategoryService.updateCategory(bo);
        return ResponseUtil.success();
    }

    @PostMapping("/delete-category")
    @Operation(summary = "删除原料分类", description = "删除原料分类", security = @SecurityRequirement(name =
            SsoConfig.HEADER_TOKEN))
    public R<Void> delete(@RequestBody Collection<Long> ids) {
        materialCategoryService.deleteCategory(ids);
        return ResponseUtil.success();
    }
}
