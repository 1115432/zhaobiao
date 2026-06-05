package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidApprovalFlowTemplate;
import org.apache.ibatis.annotations.Param;

/**
 * 审批流程模板 数据层
 * 对应表：bid_approval_flow_template
 * 提供模板CRUD及状态管理
 *
 * @author system
 */
public interface BidApprovalFlowTemplateMapper
{
    /**
     * 新增审批流程模板
     *
     * @param template 模板实体
     * @return 影响行数
     */
    int insertTemplate(BidApprovalFlowTemplate template);

    /**
     * 查询所有启用的模板列表
     *
     * @return 模板列表
     */
    List<BidApprovalFlowTemplate> selectAll();

    /**
     * 按主键查询模板
     *
     * @param id 模板ID
     * @return 模板实体
     */
    BidApprovalFlowTemplate selectById(@Param("id") Long id);

    /**
     * 更新模板状态（启用/停用）
     *
     * @param id 模板ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
