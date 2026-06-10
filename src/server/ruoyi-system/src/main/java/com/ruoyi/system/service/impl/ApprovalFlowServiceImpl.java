package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.*;
import com.ruoyi.system.mapper.*;
import com.ruoyi.system.service.IApprovalFlowService;
import com.ruoyi.system.service.IBidMessageService;

/**
 * 审批流程服务实现
 * 涵盖审批发起、通过/退回/撤回、列表查询、模板管理、超时催办
 *
 * @author system
 */
@Service
public class ApprovalFlowServiceImpl implements IApprovalFlowService
{
    private static final Logger log = LoggerFactory.getLogger(ApprovalFlowServiceImpl.class);

    @Autowired
    private BidApprovalFlowMapper flowMapper;
    @Autowired
    private BidApprovalRecordMapper recordMapper;
    @Autowired
    private BidApprovalFlowTemplateMapper templateMapper;
    @Autowired
    private BidApprovalNodeTemplateMapper nodeTemplateMapper;
    @Autowired
    private BidCollabDocumentMapper documentMapper;
    @Autowired
    private BidTodoTaskMapper todoTaskMapper;
    @Autowired
    private IBidMessageService messageService;

    /** 发起审批 */
    @Override
    @Transactional
    public String createApproval(BidApprovalFlow flow)
    {
        // 1.校验文档存在
        if (flow.getDocName() != null && documentMapper.selectByDocName(flow.getDocName()) == null)
        {
            throw new ServiceException("文档不存在: " + flow.getDocName());
        }
        // 2.查询模板及节点
        BidApprovalFlowTemplate template = templateMapper.selectById(flow.getTemplateId());
        if (template == null)
        {
            throw new ServiceException("审批模板不存在");
        }
        List<BidApprovalNodeTemplate> nodes = nodeTemplateMapper.selectByTemplateId(flow.getTemplateId());
        if (nodes.isEmpty())
        {
            throw new ServiceException("审批模板无节点配置");
        }
        // 3.生成审批单号
        String flowNo = generateFlowNo();
        flow.setFlowNo(flowNo);
        flow.setCurrentNode(1);
        flow.setStatus(0);
        flowMapper.insertFlow(flow);
        // 4.创建审批记录
        List<BidApprovalRecord> records = new ArrayList<>();
        for (BidApprovalNodeTemplate node : nodes)
        {
            BidApprovalRecord record = new BidApprovalRecord();
            record.setFlowId(flow.getId());
            record.setNodeOrder(node.getNodeOrder());
            record.setNodeName(node.getNodeName());
            record.setApproverId(node.getApproverId());
            record.setApproverName(node.getApproverName());
            records.add(record);
        }
        recordMapper.insertBatch(records);
        // 5.为第一个节点审批人创建待办
        BidApprovalNodeTemplate firstNode = nodes.get(0);
        createTodoAndNotify(firstNode.getApproverId(), flow.getId(),
                "待审批: " + flow.getTitle(), "approval");
        log.info("[审批流程] 发起审批: flowNo={}", flowNo);
        return flowNo;
    }

    /** 待我审批列表 */
    @Override
    public List<BidApprovalFlow> listMyApprovals(Long approverId)
    {
        return flowMapper.selectByApprover(approverId);
    }

    /** 我发起的审批列表 */
    @Override
    public List<BidApprovalFlow> listSentApprovals(Long applicantId, Integer status)
    {
        return flowMapper.selectByApplicant(applicantId, status);
    }

    /** 已处理审批列表 */
    @Override
    public List<BidApprovalFlow> listDoneApprovals(Long approverId)
    {
        return flowMapper.selectDoneByApprover(approverId);
    }

    /** 审批详情 */
    @Override
    public BidApprovalFlow getApproval(Long id)
    {
        BidApprovalFlow flow = flowMapper.selectById(id);
        if (flow != null)
        {
            flow.setRecords(recordMapper.selectByFlowId(id));
        }
        return flow;
    }

    /** 审批通过 */
    @Override
    @Transactional
    public boolean passApproval(Long flowId, String comment, Long approverId)
    {
        BidApprovalFlow flow = flowMapper.selectById(flowId);
        if (flow == null || flow.getStatus() != 0)
        {
            throw new ServiceException("审批流程不存在或非审批中状态");
        }
        BidApprovalRecord record = recordMapper.selectPendingByFlowAndNode(flowId, flow.getCurrentNode());
        if (record == null || !record.getApproverId().equals(approverId))
        {
            throw new ServiceException("您不是当前节点审批人");
        }
        // 更新审批记录
        recordMapper.updateAction(record.getId(), "pass", comment);
        // 完成当前审批人待办
        completeTodo(approverId, flowId);
        // 查询模板节点判断是否最后节点
        List<BidApprovalNodeTemplate> nodes = nodeTemplateMapper.selectByTemplateId(flow.getTemplateId());
        boolean isLastNode = flow.getCurrentNode() >= nodes.size();
        if (isLastNode)
        {
            flowMapper.updateStatus(flowId, 1);
            // 通知发起人审批通过
            notifyUser(flow.getApplicantId(), "审批结果通知",
                    "您的审批「" + flow.getTitle() + "」已通过", "approval_result", flowId);
        }
        else
        {
            int nextNode = flow.getCurrentNode() + 1;
            flowMapper.updateCurrentNode(flowId, nextNode);
            // 为下一节点审批人创建待办和通知
            BidApprovalNodeTemplate nextNodeTemplate = nodes.get(nextNode - 1);
            createTodoAndNotify(nextNodeTemplate.getApproverId(), flowId,
                    "待审批: " + flow.getTitle(), "approval");
        }
        log.info("[审批流程] 审批通过: flowId={}, node={}", flowId, flow.getCurrentNode());
        return true;
    }

    /** 审批退回 */
    @Override
    @Transactional
    public boolean rejectApproval(Long flowId, String comment, Long approverId)
    {
        BidApprovalFlow flow = flowMapper.selectById(flowId);
        if (flow == null || flow.getStatus() != 0)
        {
            throw new ServiceException("审批流程不存在或非审批中状态");
        }
        BidApprovalRecord record = recordMapper.selectPendingByFlowAndNode(flowId, flow.getCurrentNode());
        if (record == null || !record.getApproverId().equals(approverId))
        {
            throw new ServiceException("您不是当前节点审批人");
        }
        recordMapper.updateAction(record.getId(), "reject", comment);
        flowMapper.updateStatus(flowId, 2);
        completeTodo(approverId, flowId);
        notifyUser(flow.getApplicantId(), "审批结果通知",
                "您的审批「" + flow.getTitle() + "」已退回", "approval_result", flowId);
        log.info("[审批流程] 审批退回: flowId={}", flowId);
        return true;
    }

    /** 撤回审批 */
    @Override
    @Transactional
    public boolean recallApproval(Long id, Long applicantId)
    {
        BidApprovalFlow flow = flowMapper.selectById(id);
        if (flow == null || flow.getStatus() != 0)
        {
            throw new ServiceException("仅审批中的流程可撤回");
        }
        if (!flow.getApplicantId().equals(applicantId))
        {
            throw new ServiceException("仅发起人可撤回");
        }
        flowMapper.updateStatus(id, 3);
        // 通知当前节点审批人
        BidApprovalRecord pendingRecord = recordMapper.selectPendingByFlowAndNode(id, flow.getCurrentNode());
        if (pendingRecord != null)
        {
            notifyUser(pendingRecord.getApproverId(), "审批撤回通知",
                    "审批「" + flow.getTitle() + "」已被发起人撤回", "approval", id);
        }
        log.info("[审批流程] 撤回审批: flowId={}", id);
        return true;
    }

    /** 审批流程模板列表 */
    @Override
    public List<BidApprovalFlowTemplate> listTemplates()
    {
        List<BidApprovalFlowTemplate> templates = templateMapper.selectAll();
        for (BidApprovalFlowTemplate t : templates)
        {
            t.setNodes(nodeTemplateMapper.selectByTemplateId(t.getId()));
        }
        return templates;
    }

    /** 超时催办 */
    @Override
    public int timeoutRemind()
    {
        List<BidApprovalFlow> pendingFlows = flowMapper.selectAllPending();
        int count = 0;
        for (BidApprovalFlow flow : pendingFlows)
        {
            BidApprovalRecord record = recordMapper.selectPendingByFlowAndNode(flow.getId(), flow.getCurrentNode());
            if (record == null || record.getTimeoutReminded() == 1)
            {
                continue;
            }
            // 查询节点模板获取超时时间
            List<BidApprovalNodeTemplate> nodes = nodeTemplateMapper.selectByTemplateId(flow.getTemplateId());
            BidApprovalNodeTemplate currentNode = null;
            for (BidApprovalNodeTemplate n : nodes)
            {
                if (n.getNodeOrder().equals(flow.getCurrentNode()))
                {
                    currentNode = n;
                    break;
                }
            }
            if (currentNode == null || currentNode.getTimeoutHours() == null)
            {
                continue;
            }
            // 检查是否超时（基于当前节点审批记录的创建时间）
            long hoursDiff = (System.currentTimeMillis() - record.getCreateTime().getTime()) / (1000 * 3600);
            if (hoursDiff >= currentNode.getTimeoutHours())
            {
                recordMapper.updateTimeoutReminded(record.getId());
                notifyUser(record.getApproverId(), "审批催办通知",
                        "审批「" + flow.getTitle() + "」已超时，请尽快处理", "approval", flow.getId());
                count++;
            }
        }
        return count;
    }

    // ============================================================
    // 私有方法
    // ============================================================

    /** 生成审批单号：SP-年份-3位序号 */
    private String generateFlowNo()
    {
        String year = String.valueOf(java.time.LocalDate.now().getYear());
        long seq = System.currentTimeMillis() % 1000;
        return String.format("SP-%s-%03d", year, seq);
    }

    /** 创建待办并推送通知 */
    private void createTodoAndNotify(Long userId, Long sourceId, String title, String taskType)
    {
        BidTodoTask todo = new BidTodoTask();
        todo.setTaskId(generateId());
        todo.setUserId(userId);
        todo.setTaskType(taskType);
        todo.setTitle(title);
        todo.setSourceId(sourceId);
        todoTaskMapper.insertTask(todo);
        BidUserMessage msg = new BidUserMessage();
        msg.setUserId(userId);
        msg.setMessageType("approval");
        msg.setTitle("审批通知");
        msg.setContent(title);
        msg.setSourceId(sourceId);
        msg.setSourceType("approval");
        messageService.createMessage(msg);
    }

    /** 完成待办 */
    private void completeTodo(Long userId, Long sourceId)
    {
        List<BidTodoTask> todos = todoTaskMapper.selectBySourceId(sourceId);
        for (BidTodoTask todo : todos)
        {
            if (todo.getUserId().equals(userId) && todo.getStatus() == 0)
            {
                todoTaskMapper.updateStatus(todo.getTaskId(), 1);
            }
        }
    }

    /** 推送消息 */
    private void notifyUser(Long userId, String title, String content, String type, Long sourceId)
    {
        BidUserMessage msg = new BidUserMessage();
        msg.setUserId(userId);
        msg.setMessageType(type);
        msg.setTitle(title);
        msg.setContent(content);
        msg.setSourceId(sourceId);
        msg.setSourceType("approval");
        messageService.createMessage(msg);
    }

    private Long generateId()
    {
        long epochBase = 1577836800L;
        long timePart  = (System.currentTimeMillis() / 1000 - epochBase) << 16;
        long randPart  = (long) (Math.random() * 65536);
        return timePart | randPart;
    }
}
