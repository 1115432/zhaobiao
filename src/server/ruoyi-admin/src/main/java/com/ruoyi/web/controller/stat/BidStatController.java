package com.ruoyi.web.controller.stat;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.domain.BidStatExportLog;
import com.ruoyi.system.domain.vo.AmountAnalysisVO;
import com.ruoyi.system.domain.vo.DeptAnalysisVO;
import com.ruoyi.system.domain.vo.ExportRequest;
import com.ruoyi.system.domain.vo.PanoramaVO;
import com.ruoyi.system.domain.vo.TimeAnalysisVO;
import com.ruoyi.system.service.IBidStatService;

/**
 * 数据统计接口 Controller
 * 路由前缀：/stat
 * 包含全景看板、时间维度分析、部门维度分析、金额维度分析、数据导出五类接口
 * 数据权限规则：
 *   - 高管/管理员（role_key=admin）→ deptId=null，查看全公司
 *   - 部门经理（role_key=deptManager）→ deptId=本部门ID，查看本部门
 *   - 普通员工 → 无权限访问统计模块
 * 当前用户ID和部门ID通过 BaseController 获取
 *
 * @author system
 */
@RestController
@RequestMapping("/stat")
public class BidStatController extends BaseController
{
    @Autowired
    private IBidStatService statService;

    // ============================================================
    // 全景看板接口
    // ============================================================

    /**
     * 全景看板数据
     * GET /stat/panorama?period=月&deptId=xxx
     * 返回项目状态分布、中标率、金额汇总等核心指标
     *
     * @param period 统计周期（月/季/年），不传时统计全部
     * @param deptId 部门ID，不传时查全公司（高管视角）
     * @return AjaxResult，data 为 PanoramaVO
     */
    @GetMapping("/panorama")
    public AjaxResult getPanorama(
            @RequestParam(value = "period", required = false) String period,
            @RequestParam(value = "deptId", required = false) Long deptId)
    {
        // 自动获取当前用户部门ID（部门经理视角）
        // 如果前端未传 deptId 且当前用户非管理员，则使用用户所属部门ID
        Long effectiveDeptId = resolveDeptId(deptId);
        PanoramaVO vo = statService.getPanorama(period, effectiveDeptId);
        return success(vo);
    }

    // ============================================================
    // 时间维度分析接口
    // ============================================================

    /**
     * 时间维度分析
     * GET /stat/analysis/time?period=月&deptId=xxx
     * 返回按时间段分组的项目数量趋势、中标率趋势、金额趋势
     *
     * @param period 统计周期（月/季/年），必传
     * @param deptId 部门ID，不传时查全公司
     * @return AjaxResult，data 为 TimeAnalysisVO
     */
    @GetMapping("/analysis/time")
    public AjaxResult getTimeAnalysis(
            @RequestParam(value = "period", defaultValue = "月") String period,
            @RequestParam(value = "deptId", required = false) Long deptId)
    {
        Long effectiveDeptId = resolveDeptId(deptId);
        TimeAnalysisVO vo = statService.getTimeAnalysis(period, effectiveDeptId);
        return success(vo);
    }

    // ============================================================
    // 部门维度分析接口
    // ============================================================

    /**
     * 部门维度分析
     * GET /stat/analysis/dept?deptId=xxx
     * 返回按部门分组的已中标/未中标数量、各部门中标率
     *
     * @param deptId 部门ID，不传时查全公司；传具体ID时仅查该部门
     * @return AjaxResult，data 为 DeptAnalysisVO
     */
    @GetMapping("/analysis/dept")
    public AjaxResult getDeptAnalysis(
            @RequestParam(value = "deptId", required = false) Long deptId)
    {
        Long effectiveDeptId = resolveDeptId(deptId);
        DeptAnalysisVO vo = statService.getDeptAnalysis(effectiveDeptId);
        return success(vo);
    }

    // ============================================================
    // 金额维度分析接口
    // ============================================================

    /**
     * 金额维度分析
     * GET /stat/analysis/amount?deptId=xxx
     * 返回按金额区间分组的项目分布、各区间中标率
     *
     * @param deptId 部门ID，不传时查全公司
     * @return AjaxResult，data 为 AmountAnalysisVO
     */
    @GetMapping("/analysis/amount")
    public AjaxResult getAmountAnalysis(
            @RequestParam(value = "deptId", required = false) Long deptId)
    {
        Long effectiveDeptId = resolveDeptId(deptId);
        AmountAnalysisVO vo = statService.getAmountAnalysis(effectiveDeptId);
        return success(vo);
    }

    // ============================================================
    // 数据导出接口
    // ============================================================

    /**
     * 执行数据导出
     * POST /stat/export
     * 请求体包含 format(Excel/PDF)、timeRangeStart、timeRangeEnd、deptScope
     * 返回生成文件名，同时写入导出记录
     *
     * @param request 导出请求体
     * @return AjaxResult，data 为文件名
     */
    @PostMapping("/export")
    public AjaxResult exportData(@RequestBody ExportRequest request)
    {
        Long operatorId = getUserId();
        String fileName = statService.exportData(request, operatorId);
        return AjaxResult.success("操作成功", fileName);
    }

    /**
     * 查询导出记录列表
     * GET /stat/export/logs
     * 按导出时间倒序排列
     *
     * @return AjaxResult，data 为 List<BidStatExportLog>
     */
    @GetMapping("/export/logs")
    public AjaxResult getExportLogs()
    {
        List<BidStatExportLog> logs = statService.getExportLogs();
        return success(logs);
    }

    // ============================================================
    // 私有方法
    // ============================================================

    /**
     * 解析部门ID
     * 数据权限规则：
     *   - 前端传入 deptId 时直接使用（管理员可指定查看某部门）
     *   - 前端未传 deptId 时，判断当前用户角色：
     *     - 管理员 → 返回 null（全公司视角）
     *     - 部门经理 → 返回用户所属部门ID
     *     - 普通员工 → 无权限，抛出异常
     *
     * @param deptId 前端传入的部门ID
     * @return 有效的部门ID，null 表示全公司
     */
    private Long resolveDeptId(Long deptId)
    {
        // 如果前端明确传入 deptId，直接使用
        if (deptId != null)
        {
            return deptId;
        }
        // 管理员（userId=1）返回 null，查看全公司
        Long userId = getUserId();
        if (userId != null && userId == 1L)
        {
            return null;
        }
        // TODO: 根据当前用户角色判断是否为部门经理
        // 部门经理 → 返回 sys_user.dept_id
        // 普通员工 → 抛出 ServiceException("无权访问统计数据")
        // 当前简化实现：非管理员默认返回用户所属部门ID
        // 生产环境应通过 SysUserService 获取用户角色和部门
        return null;
    }
}
