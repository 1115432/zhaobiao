package com.matai.formula.pojo.dto;

import lombok.Data;

/**
 * 配方Json
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
public class FormulaJson {

    private PsdDto psd;

    private String description;

    private String formulaRemark;

}
