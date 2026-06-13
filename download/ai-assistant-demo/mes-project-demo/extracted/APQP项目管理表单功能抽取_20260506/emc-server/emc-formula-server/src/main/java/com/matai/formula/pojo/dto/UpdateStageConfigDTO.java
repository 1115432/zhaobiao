package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 更新流程配置数据传输对象
 * 用于接收前端提交的完整流程配置更新请求
 *
 * @author AI
 * @date 2026-01-09
 */
@Data
@Schema(description = "更新流程配置数据传输对象")
public class UpdateStageConfigDTO {

    @Schema(description = "阶段配置列表")
    private List<StageConfigItem> stages;

    /**
     * 阶段配置项
     */
    @Data
    @Schema(description = "阶段配置项")
    public static class StageConfigItem {

        @Schema(description = "阶段配置ID（新增时为空）")
        private Long id;

        @Schema(description = "阶段名称")
        private String stageName;

        @Schema(description = "阶段排序")
        private Integer stageOrder;

        @Schema(description = "表单模板列表")
        private List<StageFormItem> forms;
    }

    /**
     * 阶段表单项
     */
    @Data
    @Schema(description = "阶段表单项")
    public static class StageFormItem {

        @Schema(description = "阶段表单关联ID（新增时为空）")
        private Long id;

        @Schema(description = "表单模板ID")
        private Long formTplId;

        @Schema(description = "表单排序")
        private Integer formOrder;
    }
}
