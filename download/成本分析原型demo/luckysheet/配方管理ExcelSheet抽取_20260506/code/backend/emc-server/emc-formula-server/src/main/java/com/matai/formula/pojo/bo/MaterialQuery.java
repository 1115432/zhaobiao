package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 查询原料BO
 *
 * @author Matai
 * @date 2025-08-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "查询原料请求对象")
public class MaterialQuery extends BaseQuery {

    @Schema(description = "原料名称")
    private String materialName;

    @Schema(description = "原料编码")
    private String materialCode;

    @Schema(description = "原料类型：1-原材料，2-中间体")
    private Integer materialType;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "B/H：1-球磨，2-液体，3-固体")
    private Integer bh;

    @Schema(description = "状态：0-草稿，1-启用，2-禁用")
    private Integer status;

    @Schema(description = "供应商")
    private String supplier;

    @Schema(description = "显示字段列表")
    private List<String> titles;
}
