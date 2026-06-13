package com.matai.formula.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 粒度分布检测数据DTO
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
@Schema(description = "粒度分布检测数据")
public class PsdDataDto {

    @Schema(description = "字段名")
    private String name;

    @Schema(description = "字段值")
    private String value;
}
