package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BidStatExportLog;
import com.ruoyi.system.domain.vo.AmountAnalysisVO;
import com.ruoyi.system.domain.vo.DeptAnalysisVO;
import com.ruoyi.system.domain.vo.ExportRequest;
import com.ruoyi.system.domain.vo.PanoramaVO;
import com.ruoyi.system.domain.vo.TimeAnalysisVO;

/**
 * 数据统计服务接口
 * 涵盖全景看板、统计分析看板、数据导出三类核心业务
 * 与 IBidProjectService 职责分离：本接口专注聚合统计，IBidProjectService 专注项目CRUD
 *
 * @author system
 */
public interface IBidStatService
{
    /**
     * 获取全景看板数据
     * 包含：项目状态分布、整体中标率、预算总额/中标总额/平均单项金额
     * 支持按时间段（月/季/年）筛选
     *
     * @param period 统计周期（月/季/年），传 null 时统计全部
     * @param deptId 部门ID，部门经理传本部门ID；高管/管理员传 null 查全公司
     * @return 全景看板数据
     */
    PanoramaVO getPanorama(String period, Long deptId);

    /**
     * 获取时间维度分析数据
     * 按月/季/年返回项目数量趋势、中标率趋势、金额趋势
     *
     * @param period 统计周期（月/季/年）
     * @param deptId 部门ID，传 null 时查全公司
     * @return 时间维度分析数据
     */
    TimeAnalysisVO getTimeAnalysis(String period, Long deptId);

    /**
     * 获取部门维度分析数据
     * 按部门分组统计已中标/未中标数量、各部门中标率
     *
     * @param deptId 部门ID，传 null 时查全公司；传具体ID时仅查该部门
     * @return 部门维度分析数据
     */
    DeptAnalysisVO getDeptAnalysis(Long deptId);

    /**
     * 获取金额维度分析数据
     * 按金额区间分组统计项目分布、各区间中标率
     * 金额区间：100万以下 / 100-500万 / 500-1000万 / 1000万以上
     *
     * @param deptId 部门ID，传 null 时查全公司
     * @return 金额维度分析数据
     */
    AmountAnalysisVO getAmountAnalysis(Long deptId);

    /**
     * 执行数据导出并记录日志
     * 根据导出格式（Excel/PDF）和筛选条件生成文件
     * 同时写入导出记录到 bid_stat_export_log 表
     *
     * @param request    导出请求体（含格式/时间范围/部门范围）
     * @param operatorId 操作人ID
     * @return 生成文件名
     */
    String exportData(ExportRequest request, Long operatorId);

    /**
     * 查询导出记录列表
     * 按导出时间倒序排列，含操作人名称
     *
     * @return 导出记录列表
     */
    List<BidStatExportLog> getExportLogs();
}
