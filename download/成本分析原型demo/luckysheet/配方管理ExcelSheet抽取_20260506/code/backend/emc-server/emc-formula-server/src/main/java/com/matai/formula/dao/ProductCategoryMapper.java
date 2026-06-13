package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.ProductCategoryQuery;
import com.matai.formula.pojo.entity.ProductCategory;
import com.matai.formula.pojo.vo.ProductCategoryListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 产品分类数据访问层
 *
 * @author Matai
 * @date 2025-12-30
 */
@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {

    /**
     * 分页查询产品分类列表（含关联项目分类信息）
     *
     * @param query 查询条件
     * @return 产品分类列表
     */
    List<ProductCategoryListVo> listByQuery(@Param("query") ProductCategoryQuery query);

    /**
     * 统计同名记录数量（用于唯一性校验）
     *
     * @param categoryName 分类名称
     * @return 同名记录数量
     */
    Integer countByName(@Param("categoryName") String categoryName);

    /**
     * 统计排除自身后的同名记录数量（用于编辑唯一性校验）
     *
     * @param categoryName 分类名称
     * @param excludeId    排除的ID
     * @return 同名记录数量
     */
    Integer countByNameExcludeId(@Param("categoryName") String categoryName, @Param("excludeId") Long excludeId);

    /**
     * 统计项目表引用该分类的数量（用于删除引用校验）
     *
     * @param categoryId 产品分类ID
     * @return 引用数量
     */
    Integer countProjectRef(@Param("categoryId") Long categoryId);
}
