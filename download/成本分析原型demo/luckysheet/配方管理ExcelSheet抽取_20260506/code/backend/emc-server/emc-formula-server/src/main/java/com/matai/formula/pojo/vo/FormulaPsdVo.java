package com.matai.formula.pojo.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.matai.formula.pojo.dto.PsdDto;
import com.matai.formula.pojo.entity.Formula;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 配方粒度分布数据VO
 *
 * @author Matai
 * @date 2025-08-04
 */
@AutoMapper(target = Formula.class)
@Data
@Schema(description = "配方粒度分布数据对象")
public class FormulaPsdVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "配方名称")
    private String formulaName;

    @JsonIgnore
    private String json;

    @Schema(description = "粒度分布数据")
    private PsdDto psd;

}
