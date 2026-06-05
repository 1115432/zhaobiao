package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.BidTemplateCopy;

/**
 * 模板引用副本 Mapper
 * 对应表：bid_template_copy
 */
public interface BidTemplateCopyMapper
{
    /**
     * 查询副本列表
     *
     * @param templateId 模板ID
     * @param projectId  项目ID
     * @return 副本列表
     */
    List<BidTemplateCopy> selectCopyList(@Param("templateId") Long templateId,
                                         @Param("projectId") Long projectId);

    /**
     * 新增模板副本
     *
     * @param copy 副本实体
     * @return 影响行数
     */
    int insertTemplateCopy(BidTemplateCopy copy);

    /**
     * 删除模板副本
     *
     * @param id 副本ID
     * @return 影响行数
     */
    int deleteTemplateCopy(@Param("id") Long id);
}
