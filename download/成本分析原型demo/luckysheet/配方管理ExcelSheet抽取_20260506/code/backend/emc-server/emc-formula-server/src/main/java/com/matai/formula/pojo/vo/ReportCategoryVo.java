package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 报告分类视图对象
 */
@Data
@Schema(description = "报告分类视图对象")
public class ReportCategoryVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "父分类ID")
    private Long parentId;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "报告数量")
    private Integer count;

    @Schema(description = "子分类列表")
    private List<ReportCategoryVo> children = new ArrayList<>();
}
