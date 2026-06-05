package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidApprovalRecord;
import org.apache.ibatis.annotations.Param;

/**
 * 审批记录 数据层
 * 对应表：bid_approval_record
 * 提供审批记录CRUD及按流程、审批人查询
 *
 * @author system
 */
public interface BidApprovalRecordMapper
{
    /**
     * 新增审批记录
     *
     * @param record 记录实体
     * @return 影响行数
     */
    int insertRecord(BidApprovalRecord record);

    /**
     * 批量插入审批记录（发起审批时创建所有节点记录）
     *
     * @param records 记录列表
     * @return 影响行数
     */
    int insertBatch(@Param("records") List<BidApprovalRecord> records);

    /**
     * 按流程ID查询审批记录（按节点序号升序）
     *
     * @param flowId 流程ID
     * @return 记录列表
     */
    List<BidApprovalRecord> selectByFlowId(@Param("flowId") Long flowId);

    /**
     * 查询当前节点待审批的记录
     * 条件：flow_id匹配 + node_order匹配 + action为空
     *
     * @param flowId 流程ID
     * @param nodeOrder 节点序号
     * @return 审批记录
     */
    BidApprovalRecord selectPendingByFlowAndNode(@Param("flowId") Long flowId,
                                                   @Param("nodeOrder") Integer nodeOrder);

    /**
     * 更新审批动作（通过/退回/撤回）
     *
     * @param id 记录ID
     * @param action 审批动作
     * @param comment 审批意见
     * @return 影响行数
     */
    int updateAction(@Param("id") Long id,
                     @Param("action") String action,
                     @Param("comment") String comment);

    /**
     * 更新催办标志
     *
     * @param id 记录ID
     * @return 影响行数
     */
    int updateTimeoutReminded(@Param("id") Long id);

    /**
     * 查询审批人待处理的审批记录
     *
     * @param approverId 审批人用户ID
     * @return 待处理记录列表
     */
    List<BidApprovalRecord> selectPendingByApprover(@Param("approverId") Long approverId);
}
