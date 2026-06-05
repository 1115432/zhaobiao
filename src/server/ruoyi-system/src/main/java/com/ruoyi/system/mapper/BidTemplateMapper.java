package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.BidTemplate;

/**
 * 模板库 Mapper
 * 对应表：bid_template
 */
public interface BidTemplateMapper
{
    /**
     * 按主键查询模板
     *
     * @param id 模板ID
     * @return 模板实体
     */
    BidTemplate selectTemplateById(@Param("id") Long id);

    /**
     * 条件查询模板列表
     *
     * @param filter  条件实体
     * @param keyword 模板名称关键字
     * @return 模板列表
     */
    List<BidTemplate> selectTemplateList(@Param("filter") BidTemplate filter,
                                         @Param("keyword") String keyword);

    /**
     * 新增模板
     *
     * @param template 模板实体
     * @return 影响行数
     */
    int insertTemplate(BidTemplate template);

    /**
     * 更新模板信息
     *
     * @param template 模板实体
     * @return 影响行数
     */
    int updateTemplate(BidTemplate template);

    /**
     * 更新模板状态
     *
     * @param id     模板ID
     * @param status 状态
     * @return 影响行数
     */
    int updateTemplateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 调整模板引用次数
     *
     * @param id    模板ID
     * @param delta 调整值
     * @return 影响行数
     */
    int updateTemplateRefCount(@Param("id") Long id, @Param("delta") int delta);

    /**
     * 按名称统计模板数量（用于唯一性校验）
     *
     * @param templateName 模板名称
     * @param excludeId    排除的模板ID
     * @return 数量
     */
    int countByTemplateName(@Param("templateName") String templateName,
                            @Param("excludeId") Long excludeId);

    /**
     * 统计分类下模板数量
     *
     * @param categoryId 分类ID
     * @return 模板数量
     */
    int countByCategory(@Param("categoryId") Long categoryId);
}
