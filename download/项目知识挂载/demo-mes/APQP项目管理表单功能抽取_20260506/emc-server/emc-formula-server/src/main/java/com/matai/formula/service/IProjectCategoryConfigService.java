package com.matai.formula.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.matai.formula.pojo.bo.ProjectCategoryConfigQuery;
import com.matai.formula.pojo.dto.ProjectCategoryDTO;
import com.matai.formula.pojo.entity.ProjectCategory;
import com.matai.formula.pojo.vo.ProjectCategoryVO;

import java.util.List;

/**
 * 项目分类配置服务接口
 * 提供项目分类管理能力
 *
 * @author AI
 * @date 2026-01-09
 */
public interface IProjectCategoryConfigService extends IService<ProjectCategory> {

    /**
     * 查询项目分类列表
     *
     * @param query 查询条件
     * @return 项目分类VO列表（包含表单模板数量）
     */
    List<ProjectCategoryVO> listCategories(ProjectCategoryConfigQuery query);

    /**
     * 创建项目分类
     *
     * @param dto 项目分类数据
     * @return 项目分类VO
     */
    ProjectCategoryVO createCategory(ProjectCategoryDTO dto);

    /**
     * 更新项目分类
     *
     * @param id  项目分类ID
     * @param dto 项目分类数据
     * @return 项目分类VO
     */
    ProjectCategoryVO updateCategory(Long id, ProjectCategoryDTO dto);

    /**
     * 删除项目分类
     *
     * @param id 项目分类ID
     */
    void deleteCategory(Long id);

    /**
     * 启用项目分类
     *
     * @param id 项目分类ID
     */
    void enableCategory(Long id);

    /**
     * 停用项目分类
     *
     * @param id 项目分类ID
     */
    void disableCategory(Long id);
}
