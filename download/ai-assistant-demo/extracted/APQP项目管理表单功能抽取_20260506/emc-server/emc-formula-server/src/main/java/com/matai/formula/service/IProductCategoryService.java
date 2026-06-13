package com.matai.formula.service;

import com.matai.formula.pojo.bo.ProductCategoryQuery;
import com.matai.formula.pojo.dto.ProductCategoryCreateDto;
import com.matai.formula.pojo.dto.ProductCategoryUpdateDto;
import com.matai.formula.pojo.vo.ProductCategoryListVo;
import com.matai.formula.pojo.vo.ProjectCategoryOptionVo;

import java.util.List;

/**
 * 产品分类服务接口
 *
 * @author Matai
 * @date 2025-12-30
 */
public interface IProductCategoryService {

    /**
     * 分页查询产品分类列表
     *
     * @param query 查询条件
     * @return 产品分类列表
     */
    List<ProductCategoryListVo> list(ProductCategoryQuery query);

    /**
     * 新建产品分类
     *
     * @param dto 新建参数
     * @return 新建的产品分类ID
     */
    Long create(ProductCategoryCreateDto dto);

    /**
     * 编辑产品分类
     *
     * @param dto 编辑参数
     * @return 是否成功
     */
    Boolean update(ProductCategoryUpdateDto dto);

    /**
     * 删除产品分类（含引用校验）
     *
     * @param id 产品分类ID
     * @return 删除结果（ok/used/not_found）
     */
    String delete(Long id);

    /**
     * 获取项目分类可选项列表（用于下拉选择）
     *
     * @return 项目分类可选项列表
     */
    List<ProjectCategoryOptionVo> listProjectCategoryOptions();
}
