package com.matai.formula.pojo.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.matai.formula.pojo.dto.PsdDto;
import com.matai.formula.pojo.entity.Material;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 原料粒度分布数据VO
 *
 * @author Matai
 * @date 2025-08-04
 */
@AutoMapper(target = Material.class)
@Data
@Schema(description = "原料粒度分布数据对象")
public class MaterialPsdVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "原料名称")
    private String materialName;

    @JsonIgnore
    private String json;

    @Schema(description = "粒度分布数据")
    private PsdDto psd;

}
