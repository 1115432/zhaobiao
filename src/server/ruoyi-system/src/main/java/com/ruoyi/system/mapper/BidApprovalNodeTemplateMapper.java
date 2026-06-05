package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidApprovalNodeTemplate;
import org.apache.ibatis.annotations.Param;

/**
 * 审批节点模板 数据层
 * 对应表：bid_approval_node_template
 * 提供节点批量插入和按模板查询
 *
 * @author system
 */
public interface BidApprovalNodeTemplateMapper
{
    /**
     * 批量插入节点模板
     *
     * @param nodes 节点列表
     * @return 影响行数
     */
    int insertBatch(@Param("nodes") List<BidApprovalNodeTemplate> nodes);

    /**
     * 按模板ID查询节点列表（按node_order升序）
     *
     * @param templateId 模板ID
     * @return 节点列表
     */
    List<BidApprovalNodeTemplate> selectByTemplateId(@Param("templateId") Long templateId);
}
