package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.formula.pojo.bo.PropertyBo;
import com.matai.formula.pojo.bo.PropertyQuery;
import com.matai.formula.pojo.vo.PropertyVo;
import com.matai.formula.service.IPropertyService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 性能属性控制器
 *
 * @author Matai
 * @date 2025-01-22
 */
@RestController
@RequestMapping("/api/emc-formula/property")
@RequiredArgsConstructor
@Validated
@Tag(name = "性能属性管理", description = "性能属性相关接口")
public class PropertyController {

    private final IPropertyService propertyService;

    @PostMapping("/list")
    @Operation(summary = "分页查询属性列表", description = "支持通过属性名搜索，支持按照use_type查询（默认查询通用类型）")
    public R<List<PropertyVo>> listProperties(@RequestBody PropertyQuery query) {
        List<PropertyVo> result = propertyService.listProperties(query);
        return ResponseUtil.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询属性详情")
    public R<PropertyVo> getPropertyById(
            @Parameter(description = "属性ID", required = true)
            @PathVariable Long id) {
        PropertyVo result = propertyService.getPropertyById(id);
        return R.ok(result);
    }

    @PostMapping
    @Operation(summary = "创建属性")
    public R<Long> createProperty(@RequestBody PropertyBo propertyBo) {
        Long id = propertyService.createProperty(propertyBo);
        return R.ok(id);
    }

    @PutMapping
    @Operation(summary = "更新属性")
    public R<Boolean> updateProperty(@RequestBody PropertyBo propertyBo) {
        Boolean result = propertyService.updateProperty(propertyBo);
        return R.ok(result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除属性")
    public R<Boolean> deleteProperty(
            @Parameter(description = "属性ID", required = true)
            @PathVariable Long id) {
        Boolean result = propertyService.deleteProperty(id);
        return R.ok(result);
    }

    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除属性")
    public R<Boolean> deleteProperties(
            @Parameter(description = "属性ID列表", required = true)
            @RequestBody List<Long> idList) {
        Boolean result = propertyService.deleteProperties(idList);
        return R.ok(result);
    }
}