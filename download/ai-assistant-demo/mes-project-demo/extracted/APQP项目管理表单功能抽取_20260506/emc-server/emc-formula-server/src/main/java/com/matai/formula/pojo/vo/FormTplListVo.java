package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 表单模板列表视图对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "表单模板列表视图对象")
public class FormTplListVo {

    @Schema(description = "模板ID")
    private Long id;

    @Schema(description = "表单名称")
    private String formName;

    @Schema(description = "文件编号")
    private String fileCode;

    @Schema(description = "模板版本")
    private String tplVersion;

    @Schema(description = "页面标识")
    private String pageKey;

    @Schema(description = "模板文件UUID")
    private String templateUuid;

    @Schema(description = "来源sheet名")
    private String sheetName;

    @Schema(description = "启用状态（1-启用，0-停用）")
    private Integer enabled;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
