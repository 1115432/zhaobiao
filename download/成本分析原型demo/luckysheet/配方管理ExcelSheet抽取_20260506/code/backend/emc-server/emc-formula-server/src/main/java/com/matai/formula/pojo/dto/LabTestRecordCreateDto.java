package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 实验室测试记录创建DTO
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@Schema(description = "实验室测试记录创建DTO")
public class LabTestRecordCreateDto {

    @Schema(description = "关联样品ID", required = true)
    @NotNull(message = "关联样品ID不能为空")
    private Long sampleId;

    @Schema(description = "测试项目", required = true)
    @NotBlank(message = "测试项目不能为空")
    private String testProject;

    @Schema(description = "标准值")
    private String standardValue;

    @Schema(description = "实测值")
    private String actualValue;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "测试设备ID")
    private Long equipmentId;

    @Schema(description = "备注")
    private String remark;
}
