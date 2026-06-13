package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 球磨料数据检索查询BO
 *
 * @author HuYiBao
 * @date 2025-08-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "球磨料数据检索查询请求对象")
public class BallMillMaterialSearchQuery extends BaseQuery {

    @Schema(description = "球磨料编码")
    private String ballMillMaterialCode;

    @Schema(description = "批号")
    private String batchNo;

    @Schema(description = "配方ID")
    private Long formulaId;
}