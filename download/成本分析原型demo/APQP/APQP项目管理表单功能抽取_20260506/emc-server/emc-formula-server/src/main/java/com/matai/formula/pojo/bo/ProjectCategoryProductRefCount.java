package com.matai.formula.pojo.bo;

import lombok.Data;

/**
 * 项目分类被产品分类绑定条数（用于列表展示是否可删）
 */
@Data
public class ProjectCategoryProductRefCount {

    private Long projectCategoryId;

    private Integer refCount;
}
