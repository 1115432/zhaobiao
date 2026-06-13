package com.matai.formula.service;

import com.matai.formula.pojo.entity.Project;

/**
 * 项目清单生成服务接口
 *
 * @author AI
 * @date 2026-01-05
 */
public interface IProjectGenerateService {

    /**
     * 生成项目阶段实例与表单实例清单
     *
     * @param project 项目实体
     */
    void generateProjectStagesAndForms(Project project);

    /**
     * 补齐新产品分类的表单实例（切换分类时调用）
     *
     * @param projectId            项目ID
     * @param newProductCategoryId 新产品分类ID
     */
    void supplementFormsForNewCategory(Long projectId, Long newProductCategoryId);
}
