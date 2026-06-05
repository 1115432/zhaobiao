package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidApprovalFlow;
import com.ruoyi.system.domain.BidApprovalFlowTemplate;

/**
 * 审批流程服务接口
 * 涵盖审批发起、审批通过/退回/撤回、审批列表查询、模板管理
 * 与IBidMessageService联动推送审批通知和催办通知
 * 与BidTodoTaskMapper联动创建/完成审批待办
 *
 * @author system
 */
public interface IApprovalFlowService
{
    /**
     * 发起审批
     * 核心业务规则：
     *   1. 校验项目存在且当前用户为项目成员
     *   2. 校验文档存在
     *   3. 查询审批流程模板及节点模板列表
     *   4. 生成审批单号（SP-年份-序号）
     *   5. 创建审批流程实例，状态=审批中，当前节点=1
     *   6. 根据模板节点创建审批记录
     *   7. 为第一个节点的审批人创建待办任务
     *   8. 调用IBidMessageService推送审批通知
     *
     * @param flow 审批流程实体（projectId/docName/templateId/description必填）
     * @return 审批单号
     */
    String createApproval(BidApprovalFlow flow);

    /**
     * 待我审批列表
     *
     * @param approverId 审批人用户ID
     * @return 流程列表
     */
    List<BidApprovalFlow> listMyApprovals(Long approverId);

    /**
     * 我发起的审批列表
     *
     * @param applicantId 发起人用户ID
     * @param status 状态过滤，传null查全部
     * @return 流程列表
     */
    List<BidApprovalFlow> listSentApprovals(Long applicantId, Integer status);

    /**
     * 已处理审批列表
     *
     * @param approverId 审批人用户ID
     * @return 流程列表
     */
    List<BidApprovalFlow> listDoneApprovals(Long approverId);

    /**
     * 审批详情
     *
     * @param id 流程ID
     * @return 流程实体（含审批记录列表）
     */
    BidApprovalFlow getApproval(Long id);

    /**
     * 审批通过
     * 核心业务规则：
     *   1. 校验流程状态为审批中
     *   2. 校验当前用户为该节点审批人
     *   3. 更新审批记录
     *   4. 判断是否为最后一个节点
     *      - 是 → 更新流程状态为已通过，通知发起人，完成待办
     *      - 否 → 更新当前节点+1，为下一节点审批人创建待办，推送通知
     *
     * @param flowId 审批流程ID
     * @param comment 审批意见
     * @param approverId 审批人用户ID
     * @return 是否成功
     */
    boolean passApproval(Long flowId, String comment, Long approverId);

    /**
     * 审批退回
     * 核心业务规则：
     *   1. 校验流程状态为审批中
     *   2. 校验当前用户为该节点审批人
     *   3. 更新审批记录
     *   4. 更新流程状态为已退回
     *   5. 通知发起人审批退回
     *   6. 完成该审批人的待办
     *
     * @param flowId 审批流程ID
     * @param comment 审批意见
     * @param approverId 审批人用户ID
     * @return 是否成功
     */
    boolean rejectApproval(Long flowId, String comment, Long approverId);

    /**
     * 撤回审批
     * 核心业务规则：
     *   1. 校验流程状态为审批中
     *   2. 校验当前用户为发起人
     *   3. 更新流程状态为已撤回
     *   4. 清除所有未处理审批节点的待办任务
     *   5. 通知当前节点审批人流程已撤回
     *
     * @param id 流程ID
     * @param applicantId 发起人用户ID
     * @return 是否成功
     */
    boolean recallApproval(Long id, Long applicantId);

    /**
     * 审批流程模板列表
     *
     * @return 模板列表（含节点信息）
     */
    List<BidApprovalFlowTemplate> listTemplates();

    /**
     * 超时催办
     * 由定时任务调用，扫描超时审批节点推送催办通知
     *
     * @return 催办数量
     */
    int timeoutRemind();
}
