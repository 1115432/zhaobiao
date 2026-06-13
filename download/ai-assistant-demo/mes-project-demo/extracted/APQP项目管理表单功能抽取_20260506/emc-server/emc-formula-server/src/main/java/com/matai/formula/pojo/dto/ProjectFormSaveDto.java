package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 项目表单保存请求
 */
@Data
@Schema(description = "项目表单保存请求")
public class ProjectFormSaveDto {

    @Schema(description = "旧版表单内容JSON字符串")
    private String formContent;

    @Schema(description = "新版标准化表单数据")
    private Map<String, Object> formData;

    @Schema(description = "模板版本")
    private String templateVersion;

    @Schema(description = "客户端修订版本")
    private Integer clientRevision;
}
