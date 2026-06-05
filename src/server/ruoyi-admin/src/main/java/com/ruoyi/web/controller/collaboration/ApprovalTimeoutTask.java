package com.ruoyi.web.controller.collaboration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.system.service.IApprovalFlowService;

/**
 * 审批超时催办定时任务
 * 扫描所有审批中的流程，检查当前节点是否超时
 * 超时则推送催办通知给审批人
 * 建议配置为每小时执行一次
 *
 * @author system
 */
@Component("approvalTimeoutTask")
public class ApprovalTimeoutTask
{
    private static final Logger log = LoggerFactory.getLogger(ApprovalTimeoutTask.class);

    @Autowired
    private IApprovalFlowService approvalFlowService;

    /**
     * 执行超时催办扫描
     * 由RuoYi定时任务调度器调用
     * 无参方法，符合RuoYi Quartz Job规范
     */
    public void execute()
    {
        log.info("[超时催办] 开始扫描审批超时节点...");
        int count = approvalFlowService.timeoutRemind();
        log.info("[超时催办] 扫描完成，催办数量: {}", count);
    }
}
