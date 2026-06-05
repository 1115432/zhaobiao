package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BidApprovalFlow;
import org.apache.ibatis.annotations.Param;

/**
 * 审批流程实例 数据层
 * 对应表：bid_approval_flow
 * 提供审批流程CRUD及多维度查询
 *
 * @author system
 */
public interface BidApprovalFlowMapper
{
    /**
     * 新增审批流程实例
     *
     * @param flow 流程实体
     * @return 影响行数
     */
    int insertFlow(BidApprovalFlow flow);

    /**
     * 按主键查询审批流程（含项目名称关联）
     *
     * @param id 流程ID
     * @return 流程实体
     */
    BidApprovalFlow selectById(@Param("id") Long id);

    /**
     * 查询我发起的审批列表
     *
     * @param applicantId 发起人用户ID
     * @param status 状态过滤，传null查全部
     * @return 流程列表
     */
    List<BidApprovalFlow> selectByApplicant(@Param("applicantId") Long applicantId,
                                             @Param("status") Integer status);

    /**
     * 查询待我审批的流程列表
     * 通过审批记录表关联查询当前节点审批人
     *
     * @param approverId 审批人用户ID
     * @return 流程列表
     */
    List<BidApprovalFlow> selectByApprover(@Param("approverId") Long approverId);

    /**
     * 查询已处理的审批列表
     * 通过审批记录表关联查询已审批的流程
     *
     * @param approverId 审批人用户ID
     * @return 流程列表
     */
    List<BidApprovalFlow> selectDoneByApprover(@Param("approverId") Long approverId);

    /**
     * 更新审批流程状态
     *
     * @param id 流程ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 更新当前节点序号
     *
     * @param id 流程ID
     * @param currentNode 新节点序号
     * @return 影响行数
     */
    int updateCurrentNode(@Param("id") Long id, @Param("currentNode") Integer currentNode);

    /**
     * 查询所有审批中的流程（用于超时催办定时任务）
     *
     * @return 审批中的流程列表
     */
    List<BidApprovalFlow> selectAllPending();
}
