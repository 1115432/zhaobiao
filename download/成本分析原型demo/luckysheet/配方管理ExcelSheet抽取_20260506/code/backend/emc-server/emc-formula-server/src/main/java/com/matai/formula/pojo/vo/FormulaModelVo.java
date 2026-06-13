package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.bo.FormulaBo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 配方型号视图对象
 *
 * @author Matai
 * @date 2025-11-28
 */
@Data
@Schema(description = "配方型号视图对象")
public class FormulaModelVo {

    /**
     * 配方型号ID
     */
    @Schema(description = "配方型号ID")
    private Long modelId;

    /**
     * 配方型号编码
     */
    @Schema(description = "配方型号编码")
    private String modelCode;

    /**
     * 配方型号名称
     */
    @Schema(description = "配方型号名称")
    private String modelName;

    /**
     * 配方列表（按版本）
     */
    @Schema(description = "配方列表")
    private List<FormulaBo> formulaList = new ArrayList<>();
}

