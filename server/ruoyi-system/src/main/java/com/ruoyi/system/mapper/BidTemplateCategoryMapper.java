package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.BidTemplateCategory;

/**
 * 模板分类 Mapper
 * 对应表：bid_template_category
 */
public interface BidTemplateCategoryMapper
{
    /**
     * 查询模板分类列表
     *
     * @param keyword 关键字
     * @return 分类列表
     */
    List<BidTemplateCategory> selectCategoryList(@Param("keyword") String keyword);

    /**
     * 按主键查询分类
     *
     * @param id 分类ID
     * @return 分类实体
     */
    BidTemplateCategory selectCategoryById(@Param("id") Long id);

    /**
     * 新增分类
     *
     * @param category 分类实体
     * @return 影响行数
     */
    int insertCategory(BidTemplateCategory category);

    /**
     * 更新分类
     *
     * @param category 分类实体
     * @return 影响行数
     */
    int updateCategory(BidTemplateCategory category);

    /**
     * 删除分类
     *
     * @param id 分类ID
     * @return 影响行数
     */
    int deleteCategory(@Param("id") Long id);

    /**
     * 按名称统计分类数量（唯一性校验）
     *
     * @param categoryName 分类名称
     * @param excludeId    排除ID
     * @return 数量
     */
    int countByCategoryName(@Param("categoryName") String categoryName,
                            @Param("excludeId") Long excludeId);
}
