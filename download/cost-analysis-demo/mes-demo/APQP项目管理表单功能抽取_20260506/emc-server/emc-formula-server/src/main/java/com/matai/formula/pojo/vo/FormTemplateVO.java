package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 表单模板视图对象
 * 用于返回给前端的表单模板池展示数据
 *
 * @author AI
 * @date 2026-01-09
 */
@Data
@Schema(description = "表单模板视图对象")
public class FormTemplateVO {

    @Schema(description = "表单模板ID")
    private Long id;

    @Schema(description = "表单名称")
    private String formName;

    @Schema(description = "文件编号")
    private String fileCode;

    @Schema(description = "模板版本")
    private String tplVersion;

    @Schema(description = "页面标识")
    private String pageKey;

    @Schema(description = "阶段分组")
    private String stageGroup;

    @Schema(description = "最新更新时间")
    private LocalDateTime updateTime;
}
