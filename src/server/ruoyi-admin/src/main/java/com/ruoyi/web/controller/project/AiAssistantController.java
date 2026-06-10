package com.ruoyi.web.controller.project;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.BidParseResult;
import com.ruoyi.system.domain.BidGenerateTask;
import com.ruoyi.system.domain.BidCheckReport;
import com.ruoyi.system.domain.BidRiskAlert;
import com.ruoyi.system.domain.BidDeviationItem;
import com.ruoyi.system.domain.BidComplianceItem;
import com.ruoyi.system.service.IBidParseResultService;
import com.ruoyi.system.service.IBidGenerateTaskService;
import com.ruoyi.system.service.IBidCheckReportService;
import com.ruoyi.system.service.IBidRiskAlertService;
import com.ruoyi.system.service.IBidDeviationItemService;
import com.ruoyi.system.service.IBidComplianceItemService;
import com.ruoyi.system.service.IAiAssistantOrchestratorService;
import com.ruoyi.system.domain.dto.AiBidDecisionRequest;
import com.ruoyi.system.domain.dto.AiCheckRequest;
import com.ruoyi.system.domain.dto.AiGenerateRequest;
import com.ruoyi.system.domain.dto.AiParseRequest;
import com.ruoyi.common.utils.uuid.SnowflakeIdUtils;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * AI智能助手接口 Controller
 * 路由前缀：/ai-assistant
 * 整合招标文件解析、投标文件生成、智能检查、偏离表、合规审查、风险预警六大模块
 *
 * @author system
 */
@RestController
@RequestMapping("/ai-assistant")
public class AiAssistantController extends BaseController
{
    @Autowired
    private IBidParseResultService parseResultService;

    @Autowired
    private IBidGenerateTaskService generateTaskService;

    @Autowired
    private IBidCheckReportService checkReportService;

    @Autowired
    private IBidRiskAlertService riskAlertService;

    @Autowired
    private IBidDeviationItemService deviationItemService;

    @Autowired
    private IBidComplianceItemService complianceItemService;

    @Autowired
    private IAiAssistantOrchestratorService orchestratorService;

    // ============================================================
    // 招标文件解析模块
    // ============================================================

    /**
     * 按项目查询解析结果列表
     * GET /ai-assistant/parse/list?projectId=xxx
     */
    @GetMapping("/parse/list")
    public TableDataInfo listParseResult(@RequestParam(required = false) Long projectId)
    {
        startPage();
        List<BidParseResult> list = projectId != null
                ? parseResultService.selectBidParseResultByProjectId(projectId)
                : parseResultService.selectBidParseResultList(null);
        return getDataTable(list);
    }

    /**
     * 查询解析结果详情
     * GET /ai-assistant/parse/{id}
     */
    @GetMapping("/parse/{id}")
    public AjaxResult getParseResult(@PathVariable Long id)
    {
        return success(parseResultService.selectBidParseResultById(id));
    }

    /**
     * 新增解析结果
     * POST /ai-assistant/parse
     */
    @PostMapping("/parse")
    public AjaxResult addParseResult(@RequestBody BidParseResult record)
    {
        if (record.getId() == null)
        {
            record.setId(SnowflakeIdUtils.nextId());
        }
        record.setCreateUser(getUserId());
        int rows = parseResultService.insertBidParseResult(record);
        return rows > 0 ? success((Object) String.valueOf(record.getId())) : error();
    }

    /**
     * 更新解析结果
     * PUT /ai-assistant/parse
     */
    @PutMapping("/parse")
    public AjaxResult editParseResult(@RequestBody BidParseResult record)
    {
        record.setUpdateUser(getUserId());
        return toAjax(parseResultService.updateBidParseResult(record));
    }

    /**
     * 更新解析状态
     * PUT /ai-assistant/parse/{id}/status?parseStatus=xxx
     */
    @PutMapping("/parse/{id}/status")
    public AjaxResult updateParseStatus(@PathVariable Long id, @RequestParam String parseStatus)
    {
        return toAjax(parseResultService.updateParseStatus(id, parseStatus));
    }

    /**
     * 删除解析结果
     * DELETE /ai-assistant/parse/{id}
     */
    @DeleteMapping("/parse/{id}")
    public AjaxResult removeParseResult(@PathVariable Long id)
    {
        return toAjax(parseResultService.deleteBidParseResultById(id));
    }

    /**
     * 触发 AI 招标文件解析
     * POST /ai-assistant/parse/{id}/execute
     */
    @PostMapping("/parse/{id}/execute")
    public AjaxResult executeParse(@PathVariable Long id)
    {
        AiParseRequest request = new AiParseRequest();
        request.setParseResultId(id);
        BidParseResult existing = parseResultService.selectBidParseResultById(id);
        if (existing != null)
        {
            request.setProjectId(existing.getProjectId());
            request.setFileUrl(existing.getFileUrl());
        }
        request.setOperatorId(getUserId());
        return success(orchestratorService.executeParse(request));
    }

    /**
     * 参标决策
     * PUT /ai-assistant/parse/{id}/decision
     */
    @PutMapping("/parse/{id}/decision")
    public AjaxResult submitBidDecision(@PathVariable Long id, @RequestBody AiBidDecisionRequest body)
    {
        body.setParseResultId(id);
        body.setOperatorId(getUserId());
        orchestratorService.submitBidDecision(body);
        String msg = "abandon".equals(body.getDecision()) ? "已放弃参标" : "已决定参标";
        return success(msg);
    }

    // ============================================================
    // 投标文件生成模块
    // ============================================================

    /**
     * 按项目查询生成任务列表
     * GET /ai-assistant/generate/list?projectId=xxx
     */
    @GetMapping("/generate/list")
    public TableDataInfo listGenerateTask(@RequestParam(required = false) Long projectId)
    {
        startPage();
        List<BidGenerateTask> list = projectId != null
                ? generateTaskService.selectBidGenerateTaskByProjectId(projectId)
                : generateTaskService.selectBidGenerateTaskList(null, null);
        return getDataTable(list);
    }

    /**
     * 查询生成任务详情
     * GET /ai-assistant/generate/{id}
     */
    @GetMapping("/generate/{id}")
    public AjaxResult getGenerateTask(@PathVariable Long id)
    {
        return success(generateTaskService.selectBidGenerateTaskById(id));
    }

    /**
     * 新增生成任务
     * POST /ai-assistant/generate
     */
    @PostMapping("/generate")
    public AjaxResult addGenerateTask(@RequestBody BidGenerateTask record)
    {
        if (record.getId() == null)
        {
            record.setId(SnowflakeIdUtils.nextId());
        }
        record.setCreateUser(getUserId());
        return toAjax(generateTaskService.insertBidGenerateTask(record));
    }

    /**
     * 更新生成任务
     * PUT /ai-assistant/generate
     */
    @PutMapping("/generate")
    public AjaxResult editGenerateTask(@RequestBody BidGenerateTask record)
    {
        record.setUpdateUser(getUserId());
        return toAjax(generateTaskService.updateBidGenerateTask(record));
    }

    /**
     * 更新生成状态
     * PUT /ai-assistant/generate/{id}/status?generateStatus=xxx
     */
    @PutMapping("/generate/{id}/status")
    public AjaxResult updateGenerateStatus(@PathVariable Long id, @RequestParam String generateStatus)
    {
        return toAjax(generateTaskService.updateGenerateStatus(id, generateStatus));
    }

    /**
     * 审核生成任务
     * PUT /ai-assistant/generate/{id}/review
     */
    @PutMapping("/generate/{id}/review")
    public AjaxResult reviewGenerateTask(@PathVariable Long id,
                                          @RequestParam String reviewStatus,
                                          @RequestParam(required = false) String reviewComment)
    {
        return toAjax(generateTaskService.updateReviewStatus(id, reviewStatus, getUserId(), reviewComment));
    }

    /**
     * 删除生成任务
     * DELETE /ai-assistant/generate/{id}
     */
    @DeleteMapping("/generate/{id}")
    public AjaxResult removeGenerateTask(@PathVariable Long id)
    {
        return toAjax(generateTaskService.deleteBidGenerateTaskById(id));
    }

    /**
     * 触发 AI 投标文件生成
     * POST /ai-assistant/generate/{id}/execute
     */
    @PostMapping("/generate/{id}/execute")
    public AjaxResult executeGenerate(@PathVariable Long id, @RequestBody(required = false) AiGenerateRequest body)
    {
        AiGenerateRequest request = body != null ? body : new AiGenerateRequest();
        request.setGenerateTaskId(id);
        request.setOperatorId(getUserId());
        return success(orchestratorService.executeGenerate(request));
    }

    /**
     * 按解析结果推荐模板
     * GET /ai-assistant/generate/recommend?parseResultId=
     */
    @GetMapping("/generate/recommend")
    public AjaxResult recommendTemplate(@RequestParam Long parseResultId)
    {
        return success(orchestratorService.recommendTemplate(parseResultId));
    }

    /**
     * 偏离表导出
     * GET /ai-assistant/generate/{id}/deviation/export?format=excel
     */
    @GetMapping("/generate/{id}/deviation/export")
    public void exportDeviation(@PathVariable Long id,
                                @RequestParam(defaultValue = "excel") String format,
                                HttpServletResponse response) throws IOException
    {
        String content = orchestratorService.exportDeviation(id, format);
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=deviation_" + id + ".csv");
        response.getOutputStream().write(content.getBytes(StandardCharsets.UTF_8));
    }

    // ============================================================
    // 文件智能检查模块
    // ============================================================

    /**
     * 按项目查询检查报告列表
     * GET /ai-assistant/check/list?projectId=xxx
     */
    @GetMapping("/check/list")
    public TableDataInfo listCheckReport(@RequestParam(required = false) Long projectId)
    {
        startPage();
        List<BidCheckReport> list = projectId != null
                ? checkReportService.selectBidCheckReportByProjectId(projectId)
                : checkReportService.selectBidCheckReportList(null);
        return getDataTable(list);
    }

    /**
     * 查询检查报告详情
     * GET /ai-assistant/check/{id}
     */
    @GetMapping("/check/{id}")
    public AjaxResult getCheckReport(@PathVariable Long id)
    {
        return success(checkReportService.selectBidCheckReportById(id));
    }

    /**
     * 新增检查报告
     * POST /ai-assistant/check
     */
    @PostMapping("/check")
    public AjaxResult addCheckReport(@RequestBody BidCheckReport record)
    {
        if (record.getId() == null)
        {
            record.setId(SnowflakeIdUtils.nextId());
        }
        record.setCreateUser(getUserId());
        return toAjax(checkReportService.insertBidCheckReport(record));
    }

    /**
     * 更新检查报告
     * PUT /ai-assistant/check
     */
    @PutMapping("/check")
    public AjaxResult editCheckReport(@RequestBody BidCheckReport record)
    {
        record.setUpdateUser(getUserId());
        return toAjax(checkReportService.updateBidCheckReport(record));
    }

    /**
     * 更新检查状态
     * PUT /ai-assistant/check/{id}/status?checkStatus=xxx
     */
    @PutMapping("/check/{id}/status")
    public AjaxResult updateCheckStatus(@PathVariable Long id, @RequestParam String checkStatus)
    {
        return toAjax(checkReportService.updateCheckStatus(id, checkStatus));
    }

    /**
     * 删除检查报告
     * DELETE /ai-assistant/check/{id}
     */
    @DeleteMapping("/check/{id}")
    public AjaxResult removeCheckReport(@PathVariable Long id)
    {
        return toAjax(checkReportService.deleteBidCheckReportById(id));
    }

    /**
     * 触发 AI 智能检查
     * POST /ai-assistant/check/{id}/execute
     */
    @PostMapping("/check/{id}/execute")
    public AjaxResult executeCheck(@PathVariable Long id, @RequestBody(required = false) AiCheckRequest body)
    {
        AiCheckRequest request = body != null ? body : new AiCheckRequest();
        request.setCheckReportId(id);
        request.setOperatorId(getUserId());
        return success(orchestratorService.executeCheck(request));
    }

    /**
     * 导出检查报告
     * GET /ai-assistant/check/{id}/export?format=pdf
     */
    @GetMapping("/check/{id}/export")
    public void exportCheckReport(@PathVariable Long id,
                                  @RequestParam(defaultValue = "pdf") String format,
                                  HttpServletResponse response) throws IOException
    {
        String content = orchestratorService.exportCheckReport(id, format);
        response.setContentType("text/plain;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=check_report_" + id + ".txt");
        response.getOutputStream().write(content.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 提交检查报告至协同审批
     * POST /ai-assistant/check/{id}/submit-approval
     */
    @PostMapping("/check/{id}/submit-approval")
    public AjaxResult submitCheckApproval(@PathVariable Long id)
    {
        Map<String, Object> result = orchestratorService.submitCheckApproval(
                id, getUserId(), getUsername());
        return success(result);
    }

    /**
     * 标记检查问题为已修复
     * PUT /ai-assistant/check/{id}/ack-issue
     */
    @PutMapping("/check/{id}/ack-issue")
    public AjaxResult ackCheckIssue(@PathVariable Long id, @RequestBody Map<String, String> body)
    {
        String itemName = body.get("itemName");
        String severity = body.get("severity");
        orchestratorService.ackCheckIssue(id, itemName, severity, getUserId());
        return success();
    }

    // ============================================================
    // 偏离表模块
    // ============================================================

    /**
     * 按项目查询偏离项列表
     * GET /ai-assistant/deviation/list?projectId=xxx&deviationType=xxx
     */
    @GetMapping("/deviation/list")
    public TableDataInfo listDeviationItem(@RequestParam(required = false) Long projectId,
                                            @RequestParam(required = false) String deviationType)
    {
        startPage();
        List<BidDeviationItem> list = deviationItemService.selectBidDeviationItemList(projectId, deviationType);
        return getDataTable(list);
    }

    /**
     * 查询偏离项详情
     * GET /ai-assistant/deviation/{id}
     */
    @GetMapping("/deviation/{id}")
    public AjaxResult getDeviationItem(@PathVariable Long id)
    {
        return success(deviationItemService.selectBidDeviationItemById(id));
    }

    /**
     * 新增偏离项
     * POST /ai-assistant/deviation
     */
    @PostMapping("/deviation")
    public AjaxResult addDeviationItem(@RequestBody BidDeviationItem record)
    {
        if (record.getId() == null)
        {
            record.setId(SnowflakeIdUtils.nextId());
        }
        record.setCreateUser(getUserId());
        return toAjax(deviationItemService.insertBidDeviationItem(record));
    }

    /**
     * 批量新增偏离项
     * POST /ai-assistant/deviation/batch
     */
    @PostMapping("/deviation/batch")
    public AjaxResult batchAddDeviationItem(@RequestBody List<BidDeviationItem> list)
    {
        list.forEach(item -> {
            if (item.getId() == null)
            {
                item.setId(SnowflakeIdUtils.nextId());
            }
            item.setCreateUser(getUserId());
        });
        return toAjax(deviationItemService.batchInsertBidDeviationItem(list));
    }

    /**
     * 更新偏离项
     * PUT /ai-assistant/deviation
     */
    @PutMapping("/deviation")
    public AjaxResult editDeviationItem(@RequestBody BidDeviationItem record)
    {
        record.setUpdateUser(getUserId());
        return toAjax(deviationItemService.updateBidDeviationItem(record));
    }

    /**
     * 删除偏离项
     * DELETE /ai-assistant/deviation/{id}
     */
    @DeleteMapping("/deviation/{id}")
    public AjaxResult removeDeviationItem(@PathVariable Long id)
    {
        return toAjax(deviationItemService.deleteBidDeviationItemById(id));
    }

    // ============================================================
    // 合规审查模块
    // ============================================================

    /**
     * 按项目查询合规审查项列表
     * GET /ai-assistant/compliance/list?projectId=xxx&category=xxx&status=xxx
     */
    @GetMapping("/compliance/list")
    public TableDataInfo listComplianceItem(@RequestParam(required = false) Long projectId,
                                             @RequestParam(required = false) String category,
                                             @RequestParam(required = false) String status)
    {
        startPage();
        List<BidComplianceItem> list = complianceItemService.selectBidComplianceItemList(projectId, category, status);
        return getDataTable(list);
    }

    /**
     * 查询合规审查项详情
     * GET /ai-assistant/compliance/{id}
     */
    @GetMapping("/compliance/{id}")
    public AjaxResult getComplianceItem(@PathVariable Long id)
    {
        return success(complianceItemService.selectBidComplianceItemById(id));
    }

    /**
     * 新增合规审查项
     * POST /ai-assistant/compliance
     */
    @PostMapping("/compliance")
    public AjaxResult addComplianceItem(@RequestBody BidComplianceItem record)
    {
        if (record.getId() == null)
        {
            record.setId(SnowflakeIdUtils.nextId());
        }
        record.setCreateUser(getUserId());
        return toAjax(complianceItemService.insertBidComplianceItem(record));
    }

    /**
     * 批量新增合规审查项
     * POST /ai-assistant/compliance/batch
     */
    @PostMapping("/compliance/batch")
    public AjaxResult batchAddComplianceItem(@RequestBody List<BidComplianceItem> list)
    {
        list.forEach(item -> {
            if (item.getId() == null)
            {
                item.setId(SnowflakeIdUtils.nextId());
            }
            item.setCreateUser(getUserId());
        });
        return toAjax(complianceItemService.batchInsertBidComplianceItem(list));
    }

    /**
     * 更新合规审查项
     * PUT /ai-assistant/compliance
     */
    @PutMapping("/compliance")
    public AjaxResult editComplianceItem(@RequestBody BidComplianceItem record)
    {
        record.setUpdateUser(getUserId());
        return toAjax(complianceItemService.updateBidComplianceItem(record));
    }

    /**
     * 删除合规审查项
     * DELETE /ai-assistant/compliance/{id}
     */
    @DeleteMapping("/compliance/{id}")
    public AjaxResult removeComplianceItem(@PathVariable Long id)
    {
        return toAjax(complianceItemService.deleteBidComplianceItemById(id));
    }

    // ============================================================
    // 风险预警模块
    // ============================================================

    /**
     * 按项目查询风险预警列表
     * GET /ai-assistant/risk/list?projectId=xxx
     */
    @GetMapping("/risk/list")
    public TableDataInfo listRiskAlert(@RequestParam(required = false) Long projectId,
                                      @RequestParam(required = false) Long parseResultId)
    {
        startPage();
        List<BidRiskAlert> list;
        if (parseResultId != null)
        {
            list = riskAlertService.selectBidRiskAlertByParseResultId(parseResultId);
        }
        else if (projectId != null)
        {
            list = riskAlertService.selectBidRiskAlertByProjectId(projectId);
        }
        else
        {
            list = riskAlertService.selectBidRiskAlertList(null, null, null);
        }
        return getDataTable(list);
    }

    /**
     * 按条件查询风险预警列表
     * GET /ai-assistant/risk/query?riskType=xxx&riskLevel=xxx&status=xxx
     */
    @GetMapping("/risk/query")
    public TableDataInfo queryRiskAlert(@RequestParam(required = false) String riskType,
                                         @RequestParam(required = false) String riskLevel,
                                         @RequestParam(required = false) String status)
    {
        startPage();
        List<BidRiskAlert> list = riskAlertService.selectBidRiskAlertList(riskType, riskLevel, status);
        return getDataTable(list);
    }

    /**
     * 查询风险预警详情
     * GET /ai-assistant/risk/{id}
     */
    @GetMapping("/risk/{id}")
    public AjaxResult getRiskAlert(@PathVariable Long id)
    {
        return success(riskAlertService.selectBidRiskAlertById(id));
    }

    /**
     * 新增风险预警
     * POST /ai-assistant/risk
     */
    @PostMapping("/risk")
    public AjaxResult addRiskAlert(@RequestBody BidRiskAlert record)
    {
        if (record.getId() == null)
        {
            record.setId(SnowflakeIdUtils.nextId());
        }
        record.setCreateUser(getUserId());
        return toAjax(riskAlertService.insertBidRiskAlert(record));
    }

    /**
     * 更新风险预警
     * PUT /ai-assistant/risk
     */
    @PutMapping("/risk")
    public AjaxResult editRiskAlert(@RequestBody BidRiskAlert record)
    {
        record.setUpdateUser(getUserId());
        return toAjax(riskAlertService.updateBidRiskAlert(record));
    }

    /**
     * 处理风险预警（更新处理状态）
     * PUT /ai-assistant/risk/{id}/handle?status=xxx
     */
    @PutMapping("/risk/{id}/handle")
    public AjaxResult handleRiskAlert(@PathVariable Long id, @RequestParam String status)
    {
        return toAjax(riskAlertService.updateRiskStatus(id, status, getUserId()));
    }

    /**
     * 删除风险预警
     * DELETE /ai-assistant/risk/{id}
     */
    @DeleteMapping("/risk/{id}")
    public AjaxResult removeRiskAlert(@PathVariable Long id)
    {
        return toAjax(riskAlertService.deleteBidRiskAlertById(id));
    }
}
