package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.pojo.bo.ProductCategoryQuery;
import com.matai.formula.pojo.dto.ProductCategoryCreateDto;
import com.matai.formula.pojo.dto.ProductCategoryUpdateDto;
import com.matai.formula.pojo.vo.ProductCategoryListVo;
import com.matai.formula.pojo.vo.ProjectCategoryOptionVo;
import com.matai.formula.service.IProductCategoryService;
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
 * 产品分类管理控制器
 *
 * @author Matai
 * @date 2025-12-30
 */
@Slf4j
@RestController
@RequestMapping("/api/emc-apqp/product-category")
@Tag(name = "产品分类管理", description = "产品分类管理相关接口")
@RequiredArgsConstructor
public class ProductCategoryController {

    private final IProductCategoryService productCategoryService;

    @PostMapping("/list")
    @Operation(summary = "查询产品分类列表", description = "分页查询产品分类列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<ProductCategoryListVo>> list(@Validated @RequestBody ProductCategoryQuery query) {
        return ResponseUtil.success(productCategoryService.list(query));
    }

    @PostMapping("/create")
    @Operation(summary = "新建产品分类", description = "创建新的产品分类",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> create(@Validated @RequestBody ProductCategoryCreateDto dto) {
        log.info("接收到创建请求: categoryName={}, projectCategoryIds={}", 
                dto.getCategoryName(), dto.getProjectCategoryIds());
        return ResponseUtil.success(productCategoryService.create(dto));
    }

    @PostMapping("/update")
    @Operation(summary = "编辑产品分类", description = "更新产品分类信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Boolean> update(@Validated @RequestBody ProductCategoryUpdateDto dto) {
        return ResponseUtil.success(productCategoryService.update(dto));
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除产品分类", description = "删除产品分类（含引用校验），返回ok/used/not_found",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<String> delete(@PathVariable Long id) {
        return ResponseUtil.success(productCategoryService.delete(id));
    }

    @PostMapping("/project-category-options")
    @Operation(summary = "获取项目分类可选项", description = "获取项目分类可选项列表（用于下拉选择）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<ProjectCategoryOptionVo>> listProjectCategoryOptions() {
        return ResponseUtil.success(productCategoryService.listProjectCategoryOptions());
    }
}
