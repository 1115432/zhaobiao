package com.ruoyi.web.controller.collaboration;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.BidApprovalFlow;
import com.ruoyi.system.domain.BidApprovalFlowTemplate;
import com.ruoyi.system.service.IApprovalFlowService;

/**
 * 审批流程接口 Controller
 * 路由前缀：/collaboration/approval
 * 提供审批发起、通过/退回/撤回、列表查询、模板管理接口
 *
 * @author system
 */
@RestController
@RequestMapping("/collaboration/approval")
public class ApprovalFlowController extends BaseController
{
    @Autowired
    private IApprovalFlowService approvalFlowService;

    /** 待我审批列表 */
    @PreAuthorize("@ss.hasPermi('collaboration:approval:list')")
    @GetMapping("/mine")
    public AjaxResult listMyApprovals()
    {
        List<BidApprovalFlow> list = approvalFlowService.listMyApprovals(getUserId());
        return success(list);
    }

    /** 我发起的审批列表 */
    @PreAuthorize("@ss.hasPermi('collaboration:approval:list')")
    @GetMapping("/sent")
    public AjaxResult listSentApprovals(@RequestParam(required = false) Integer status)
    {
        List<BidApprovalFlow> list = approvalFlowService.listSentApprovals(getUserId(), status);
        return success(list);
    }

    /** 已处理审批列表 */
    @PreAuthorize("@ss.hasPermi('collaboration:approval:list')")
    @GetMapping("/done")
    public AjaxResult listDoneApprovals()
    {
        List<BidApprovalFlow> list = approvalFlowService.listDoneApprovals(getUserId());
        return success(list);
    }

    /** 审批详情 */
    @PreAuthorize("@ss.hasPermi('collaboration:approval:list')")
    @GetMapping("/{id}")
    public AjaxResult getApproval(@PathVariable Long id)
    {
        BidApprovalFlow flow = approvalFlowService.getApproval(id);
        return success(flow);
    }

    /** 发起审批 */
    @PreAuthorize("@ss.hasPermi('collaboration:approval:add')")
    @PostMapping
    public AjaxResult createApproval(@RequestBody BidApprovalFlow flow)
    {
        flow.setApplicantId(getUserId());
        flow.setApplicantName(getUsername());
        String flowNo = approvalFlowService.createApproval(flow);
        return success(flowNo);
    }

    /** 审批通过 */
    @PreAuthorize("@ss.hasPermi('collaboration:approval:pass')")
    @PostMapping("/pass")
    public AjaxResult passApproval(@RequestBody Map<String, Object> params)
    {
        Long flowId = Long.valueOf(params.getOrDefault("flowId", "0").toString());
        String comment = (String) params.get("comment");
        boolean result = approvalFlowService.passApproval(flowId, comment, getUserId());
        return result ? success() : error("审批通过失败");
    }

    /** 审批退回 */
    @PreAuthorize("@ss.hasPermi('collaboration:approval:reject')")
    @PostMapping("/reject")
    public AjaxResult rejectApproval(@RequestBody Map<String, Object> params)
    {
        Long flowId = Long.valueOf(params.getOrDefault("flowId", "0").toString());
        String comment = (String) params.get("comment");
        boolean result = approvalFlowService.rejectApproval(flowId, comment, getUserId());
        return result ? success() : error("审批退回失败");
    }

    /** 撤回审批 */
    @PreAuthorize("@ss.hasPermi('collaboration:approval:recall')")
    @PutMapping("/recall/{id}")
    public AjaxResult recallApproval(@PathVariable Long id)
    {
        boolean result = approvalFlowService.recallApproval(id, getUserId());
        return result ? success() : error("撤回失败");
    }

    /** 审批流程模板列表 */
    @PreAuthorize("@ss.hasPermi('collaboration:approval:list')")
    @GetMapping("/templates")
    public AjaxResult listTemplates()
    {
        List<BidApprovalFlowTemplate> list = approvalFlowService.listTemplates();
        return success(list);
    }
}
