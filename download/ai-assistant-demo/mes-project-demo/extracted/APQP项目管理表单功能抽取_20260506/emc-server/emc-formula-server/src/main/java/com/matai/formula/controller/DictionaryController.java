package com.matai.formula.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.matai.core.domain.R;
import com.matai.core.exception.MataiException;
import com.matai.formula.config.SsoConfig;
import com.matai.formula.enums.DictionaryType;
import com.matai.formula.pojo.bo.DictionaryBo;
import com.matai.formula.service.IDictionaryService;
import com.matai.formula.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 字典管理控制器
 *
 * @author assistant
 * @date 2024/3/21
 */
@RestController
@RequestMapping("/api/emc-formula/dictionary")
@Tag(name = "字典管理", description = "字典相关操作接口")
@RequiredArgsConstructor
public class DictionaryController {

    private final IDictionaryService dictionaryService;

    @PostMapping("/list-dictionaries")
    @Operation(summary = "字典列表", description = "查询字典列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<DictionaryBo>> listDictionaries(@RequestBody(required = false) DictionaryBo query) {
        if (Objects.isNull(query)) {
            query = new DictionaryBo();
        }
        query.setType(DictionaryType.DICT.getCode());
        return ResponseUtil.success(dictionaryService.listDictionaries(query));
    }

    @PostMapping("/create-dictionary")
    @Operation(summary = "新增字典", description = "创建新的字典",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> createDictionary(@RequestBody DictionaryBo dictionary) {
        validateDictionaryParam(dictionary);
        dictionaryService.addDictionary(dictionary);
        return ResponseUtil.success();
    }

    @PostMapping("/get-dictionary/{id}")
    @Operation(summary = "查看字典详情", description = "根据ID查询字典详情及其枚举值",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<DictionaryBo> getDictionary(@PathVariable("id") Long id) {
        DictionaryBo dto = dictionaryService.infoDictionary(id);
        dto.setEnums(dictionaryService.listEnums(id));
        return ResponseUtil.success(dto);
    }

    @PostMapping("/update-dictionary")
    @Operation(summary = "更新字典基本信息", description = "更新字典的基本信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> updateDictionary(@RequestBody DictionaryBo dictionary) {
        validateDictionaryParam(dictionary);
        if (Objects.isNull(dictionary.getId())) {
            throw new MataiException("字典ID不能为空");
        }
        dictionaryService.updateDictionary(dictionary);
        return ResponseUtil.success();
    }

    @PostMapping("/delete-dictionaries")
    @Operation(summary = "批量删除字典", description = "批量删除字典及其关联的枚举值",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> deleteDictionaries(@RequestBody Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new MataiException("删除的字典ID不能为空");
        }
        dictionaryService.deleteDictionary(ids);
        return ResponseUtil.success();
    }

    @PostMapping("/list-enums/{dictionaryId}")
    @Operation(summary = "枚举值列表", description = "根据字典ID查询枚举值列表",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<List<DictionaryBo>> listEnums(@PathVariable("dictionaryId") Long dictionaryId) {
        return ResponseUtil.success(dictionaryService.listEnums(dictionaryId));
    }

    @PostMapping("/create-enum")
    @Operation(summary = "新增枚举值", description = "为指定字典创建新的枚举值",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> createEnum(@RequestBody DictionaryBo dictionary) {
        validateEnumParam(dictionary);
        dictionaryService.addEnum(dictionary);
        return ResponseUtil.success();
    }

    @PostMapping("/get-enum/{id}")
    @Operation(summary = "查看枚举值详情", description = "根据ID查询枚举值详情",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<DictionaryBo> getEnum(@PathVariable("id") Long id) {
        return ResponseUtil.success(dictionaryService.infoEnum(id));
    }

    @PostMapping("/update-enum")
    @Operation(summary = "更新枚举值基本信息", description = "更新枚举值的基本信息",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> updateEnum(@RequestBody DictionaryBo dictionary) {
        validateEnumParam(dictionary);
        if (Objects.isNull(dictionary.getId())) {
            throw new MataiException("枚举值ID不能为空");
        }
        dictionaryService.updateEnum(dictionary);
        return ResponseUtil.success();
    }

    @PostMapping("/delete-enums")
    @Operation(summary = "批量删除枚举值", description = "批量删除指定的枚举值",
            security = @SecurityRequirement(name = SsoConfig.HEADER_TOKEN))
    public R<Void> deleteEnums(@RequestBody Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new MataiException("删除的枚举值ID不能为空");
        }
        dictionaryService.deleteEnum(ids);
        return ResponseUtil.success();
    }

    /**
     * 验证字典参数
     */
    private void validateDictionaryParam(DictionaryBo dictionary) {
        if (Objects.isNull(dictionary)) {
            throw new MataiException("字典信息不能为空");
        }
        if (StrUtil.isBlank(dictionary.getName())) {
            throw new MataiException("字典名称不能为空");
        }
        if (dictionary.getName().length() > 50) {
            throw new MataiException("字典名称长度不能超过50个字符");
        }
    }

    /**
     * 验证枚举值参数
     */
    private void validateEnumParam(DictionaryBo dto) {
        if (Objects.isNull(dto)) {
            throw new MataiException("枚举值信息不能为空");
        }
        if (StrUtil.isBlank(dto.getName())) {
            throw new MataiException("枚举值名称不能为空");
        }
        if (dto.getName().length() > 50) {
            throw new MataiException("枚举值名称长度不能超过50个字符");
        }
        if (Objects.isNull(dto.getParentId())) {
            throw new MataiException("父级字典ID不能为空");
        }
        // 验证父级字典是否存在
        try {
            dictionaryService.infoDictionary(dto.getParentId());
        } catch (Exception e) {
            throw new MataiException("父级字典不存在");
        }
    }
}