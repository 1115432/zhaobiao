package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 阶段配置视图对象
 * 用于返回给前端的阶段配置展示数据
 *
 * @author AI
 * @date 2026-01-09
 */
@Data
@Schema(description = "阶段配置视图对象")
public class StageConfigVO {

    @Schema(description = "阶段配置ID")
    private Long id;

    @Schema(description = "阶段名称")
    private String stageName;

    @Schema(description = "阶段排序")
    private Integer stageOrder;

    @Schema(description = "表单模板列表")
    private List<StageFormVO> forms;

    /**
     * 阶段表单视图对象
     */
    @Data
    @Schema(description = "阶段表单视图对象")
    public static class StageFormVO {

        @Schema(description = "阶段表单关联ID")
        private Long id;

        @Schema(description = "表单模板ID")
        private Long formTplId;

        @Schema(description = "表单名称")
        private String formName;

        @Schema(description = "文件编号")
        private String fileCode;

        @Schema(description = "模板版本")
        private String tplVersion;

        @Schema(description = "表单排序")
        private Integer formOrder;

        @Schema(description = "跨阶段连续序号")
        private Integer sequenceNumber;
    }
}
