package com.matai.formula.controller;

import com.matai.core.domain.R;
import com.matai.core.validate.Create;
import com.matai.core.validate.Update;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.enums.MaterialTypeEnum;
import com.matai.formula.enums.UserSettingKeyEnum;
import com.matai.formula.pojo.bo.MaterialBo;
import com.matai.formula.pojo.bo.MaterialQuery;
import com.matai.formula.pojo.dto.MaterialProportionDto;
import com.matai.formula.pojo.dto.PsdDto;
import com.matai.formula.pojo.dto.TitleSettingDto;
import com.matai.formula.pojo.vo.MaterialDetailVo;
import com.matai.formula.pojo.vo.MaterialListVo;
import com.matai.formula.pojo.vo.MaterialPsdVo;
import com.matai.formula.service.IMaterialService;
import com.matai.formula.service.IUserSettingService;
import com.matai.formula.util.PsdUtil;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 原料基础信息控制器
 *
 * @author Matai
 * @date 2025-08-04
 */
@RestController
@RequestMapping("/api/emc-formula/material")
@Tag(name = "原料管理", description = "原料相关操作接口")
@RequiredArgsConstructor
public class MaterialController {

    private final IMaterialService materialService;
    private final IUserSettingService userSettingService;

    @PostMapping("/list-material")
    @Operation(summary = "分页查询原料列表", description = "根据条件分页查询原料/中间体列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<MaterialListVo>> list(@Validated @RequestBody MaterialQuery query) {
        formatQuery(query);
        return ResponseUtil.success(materialService.listByQuery(query));
    }

    private void formatQuery(MaterialQuery query) {
        String key = getTitleSettingKey(query.getMaterialType());
        TitleSettingDto setting = userSettingService.getUserSetting(key, TitleSettingDto.class);
        if (Objects.nonNull(setting)) {
            query.setTitles(setting.getTitles());
        }
    }

    private String getTitleSettingKey(Integer materialType) {
        String key = "";
        if (Objects.equals(MaterialTypeEnum.RAW_MATERIAL.getCode(), materialType)) {
            key = UserSettingKeyEnum.MATERIAL_LIST_TITLE.name();
        }
        if (Objects.equals(MaterialTypeEnum.INTERMEDIATE.getCode(), materialType)) {
            key = UserSettingKeyEnum.INTERMEDIATE_LIST_TITLE.name();
        }
        return key;
    }

    @GetMapping("/get-title-setting/{materialType}")
    @Operation(summary = "获取原料标题设置", description = "获取原料列表的标题设置",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<TitleSettingDto> getMaterialSetting(@PathVariable Integer materialType) {
        String key = getTitleSettingKey(materialType);
        return ResponseUtil.success(userSettingService.getUserSetting(key, TitleSettingDto.class));
    }

    @PostMapping("/update-title-setting/{materialType}")
    @Operation(summary = "更新原料标题设置", description = "更新原料列表的标题设置",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> updateMaterialSetting(@PathVariable Integer materialType,
                                         @Validated @RequestBody TitleSettingDto dto) {
        String key = getTitleSettingKey(materialType);
        userSettingService.updateUserSetting(key, dto);
        return ResponseUtil.success();
    }

    @GetMapping("/get-material/{id}")
    @Operation(summary = "查询原料详情", description = "根据ID查询原料/中间体详细信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<MaterialDetailVo> detail(@PathVariable Long id) {
        return ResponseUtil.success(materialService.getMaterialById(id));
    }

    @GetMapping("/preview-intermediate-material-code/{categoryId}")
    @Operation(summary = "预览下一中间体原料代码", description = "根据中间体分类预览下一自动编码（不占用流水号）",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<String> previewIntermediateMaterialCode(@PathVariable Long categoryId) {
        return ResponseUtil.success(materialService.previewIntermediateMaterialCode(categoryId));
    }

    @PostMapping("/create-material")
    @Operation(summary = "创建原料", description = "创建原料/中间体",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Long> create(@Validated(Create.class) @RequestBody MaterialBo bo) {
        return ResponseUtil.success(materialService.createMaterial(bo));
    }

    @PostMapping("/update-material")
    @Operation(summary = "更新原料", description = "更新原料/中间体",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> update(@Validated(Update.class) @RequestBody MaterialBo bo) {
        materialService.updateMaterial(bo);
        return ResponseUtil.success();
    }

    @PostMapping("/delete-material")
    @Operation(summary = "删除原料", description = "删除原料/中间体",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> delete(@RequestBody Collection<Long> ids) {
        materialService.deleteMaterial(ids);
        return ResponseUtil.success();
    }

    @PostMapping("/list-psd")
    @Operation(summary = "查询粒度数据列表", description = "根据原料/中间体ID查询粒度数据",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<MaterialPsdVo>> listPsd(@RequestBody Collection<Long> ids) {
        return ResponseUtil.success(materialService.listPsd(ids));
    }

    @PostMapping("/calculate-psd")
    @Operation(summary = "计算粒度数据列表", description = "根据配方比例计算粒度数据",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<PsdDto> calculatePsd(@RequestBody List<MaterialProportionDto> proportions) {
        return ResponseUtil.success(materialService.calculatePsd(proportions));
    }

    @PostMapping(value = "/parse-psd", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "解析粒度数据", description = "上传Excel文件并解析成粒度数据",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<PsdDto> importPsd(@SchemaProperty(name = "file", schema = @Schema(type = "string", format = "binary"))
                               @RequestParam("file") MultipartFile file) {
        return ResponseUtil.success(PsdUtil.parsePsd(file));
    }
}
