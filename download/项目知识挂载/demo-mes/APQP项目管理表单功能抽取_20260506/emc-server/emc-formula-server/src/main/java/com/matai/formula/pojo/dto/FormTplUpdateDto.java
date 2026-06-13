package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 表单模板编辑数据传输对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "表单模板编辑数据传输对象")
public class FormTplUpdateDto {

    @NotNull(message = "ID不能为空")
    @Schema(description = "模板ID")
    private Long id;

    @NotBlank(message = "表单名称不能为空")
    @Size(max = 200, message = "表单名称最大长度为200字符")
    @Schema(description = "表单名称")
    private String formName;

    @NotBlank(message = "文件编号不能为空")
    @Size(max = 100, message = "文件编号最大长度为100字符")
    @Schema(description = "文件编号（稳定标识）")
    private String fileCode;

    @Size(max = 50, message = "模板版本最大长度为50字符")
    @Schema(description = "模板版本")
    private String tplVersion;

    @NotBlank(message = "页面标识不能为空")
    @Size(max = 100, message = "页面标识最大长度为100字符")
    @Schema(description = "页面标识（静态表单路由键）")
    private String pageKey;

    @Size(max = 200, message = "模板文件UUID最大长度为200字符")
    @Schema(description = "模板文件UUID/路径")
    private String templateUuid;

    @Size(max = 200, message = "来源sheet名最大长度为200字符")
    @Schema(description = "来源sheet名")
    private String sheetName;

    @Schema(description = "启用状态（1-启用，0-停用）")
    private Integer enabled;
}
