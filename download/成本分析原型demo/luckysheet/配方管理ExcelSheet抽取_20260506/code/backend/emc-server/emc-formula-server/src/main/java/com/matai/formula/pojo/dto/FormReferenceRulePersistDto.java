package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 引用规则保存 DTO（与 FormReferenceRule JSON 契约一致）
 *
 * @author AI
 * @date 2026-04-01
 */
@Data
@Schema(description = "APQP 表单引用规则")
public class FormReferenceRulePersistDto {

    @NotBlank
    @Schema(description = "业务规则 ID，同模板唯一")
    private String ruleId;

    @NotBlank
    @Schema(description = "DERIVED | SHARED_SOURCE")
    private String ruleType;

    @Schema(description = "是否启用")
    private Boolean enabled = Boolean.TRUE;

    @Schema(description = "优先级，小的先应用")
    private Integer priority;

    @Schema(description = "填充模式：ON_LOAD_READONLY | ON_LOAD_EDITABLE")
    private String fillMode;

    @Schema(description = "合并策略")
    private String mergePolicy;

    @Valid
    @Schema(description = "合并选项")
    private MergeOptionsDto mergeOptions;

    @Schema(description = "规则级来源版本策略")
    private String sourceRevisionPolicy;

    @Schema(description = "SHARED_SOURCE 共享键")
    private String sharedValueKey;

    @Schema(description = "基数")
    private String cardinality;

    @Schema(description = "同步模式")
    private String syncMode;

    @Schema(description = "说明")
    private String description;

    @Valid
    @Schema(description = "DERIVED 目标")
    private TargetDto target;

    @Valid
    @Schema(description = "DERIVED 来源列表")
    private List<SourceDto> sources = new ArrayList<>();

    @Valid
    @Schema(description = "SHARED_SOURCE 单一来源")
    private SourceDto source;

    @Valid
    @Schema(description = "SHARED_SOURCE 目标列表")
    private List<TargetDto> targets = new ArrayList<>();

    @Schema(description = "乐观锁版本，更新必填且与库中一致")
    private Integer revision;

    @Data
    public static class TargetDto {
        @NotNull
        private Long formTplId;
        @NotBlank
        private String pageKey;
        @NotBlank
        private String path;
        private String kind;
    }

    @Data
    public static class SourceDto {
        private Integer ordinal;
        @NotBlank
        private String sourceType;
        private Long formTplId;
        private String pageKey;
        private String path;
        private String scope;
        private String presetKey;
        private Object staticValue;
        private String sourceRevisionPolicy;
    }

    @Data
    public static class MergeOptionsDto {
        private String separator;
        private List<String> prefixLabels = new ArrayList<>();
    }
}
