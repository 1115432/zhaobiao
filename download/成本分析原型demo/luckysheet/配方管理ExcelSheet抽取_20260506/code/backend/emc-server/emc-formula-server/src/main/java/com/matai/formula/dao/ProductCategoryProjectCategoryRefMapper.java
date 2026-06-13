package com.matai.formula.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.matai.formula.pojo.bo.ProjectCategoryProductRefCount;
import com.matai.formula.pojo.entity.ProductCategoryProjectCategoryRef;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 产品分类-项目分类关联数据访问层
 *
 * @author Matai
 * @date 2025-12-30
 */
@Mapper
public interface ProductCategoryProjectCategoryRefMapper extends BaseMapper<ProductCategoryProjectCategoryRef> {

    /**
     * 按项目分类ID批量统计未删除的绑定条数
     *
     * @param projectCategoryIds 项目分类ID集合
     * @return 每个项目分类对应的绑定条数（无绑定的ID不出现）
     */
    List<ProjectCategoryProductRefCount> countProductRefByProjectCategoryIds(@Param("ids") List<Long> projectCategoryIds);

    /**
     * 按产品分类ID物理删除历史关联关系（用于编辑时重建关联）
     *
     * @param productCategoryId 产品分类ID
     * @return 删除数量
     */
    int deleteByProductCategoryId(@Param("productCategoryId") Long productCategoryId);
}
