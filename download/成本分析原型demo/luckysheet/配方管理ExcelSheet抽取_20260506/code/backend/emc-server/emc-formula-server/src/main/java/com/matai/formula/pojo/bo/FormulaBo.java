package com.matai.formula.pojo.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.matai.core.validate.Update;
import com.matai.formula.pojo.dto.MaterialProportionDto;
import com.matai.formula.pojo.dto.PsdDto;
import com.matai.formula.pojo.entity.Formula;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 创建配方BO
 *
 * @author Matai
 * @date 2025-08-04
 */
@AutoMapper(target = Formula.class)
@Data
@Schema(description = "创建配方请求对象")
public class FormulaBo {

    @Schema(description = "配方ID")
    @NotNull(message = "配方ID不能为空", groups = Update.class)
    private Long id;

    @Schema(description = "配方名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "配方名称不能为空")
    @Size(max = 100, message = "配方名称不能超过100个字符")
    private String formulaName;

    @Schema(description = "配方型号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "配方型号不能为空")
    @Size(max = 50, message = "配方型号不能超过50个字符")
    private String formulaCode;

    @Schema(description = "配方版本号")
    @Size(max = 20, message = "配方版本号不能超过20个字符")
    private String formulaVersion;

    @Schema(description = "配方型号ID")
    private Long formulaModelId;

    @Schema(description = "基础配方ID，用于配方迭代")
    private Long baseFormulaId;

    @Schema(description = "状态：0-草稿，1-发布，2-禁用")
    private Integer status;

    @JsonIgnore
    private String json;

    @Schema(description = "配方")
    private List<MaterialProportionDto> proportions;

    @Schema(description = "粒度数据")
    private PsdDto psd;

    @Schema(description = "配方描述")
    @Size(max = 500, message = "配方描述不能超过500个字符")
    private String description;

    @Schema(description = "配方备注（汇总区域备注行）")
    @Size(max = 500, message = "配方备注不能超过500个字符")
    private String formulaRemark;

    @Schema(description = "创建人ID，用于管理员创建配方时指定配方所属人员")
    private Long createBy;
}
