package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 项目分类视图对象
 * 用于返回给前端的项目分类展示数据
 *
 * @author AI
 * @date 2026-01-09
 */
@Data
@Schema(description = "项目分类视图对象")
public class ProjectCategoryVO {

    @Schema(description = "项目分类ID")
    private Long id;

    @Schema(description = "项目分类名称")
    private String categoryName;

    @Schema(description = "关联产品分类ID")
    private Long productCategoryId;

    @Schema(description = "启用状态")
    private Boolean enabled;

    @Schema(description = "是否已被产品分类绑定（apqp_product_category_project_category_ref 存在未删除关联）")
    private Boolean productCategoryBound;

    @Schema(description = "表单模板数量")
    private Integer formTemplateCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
