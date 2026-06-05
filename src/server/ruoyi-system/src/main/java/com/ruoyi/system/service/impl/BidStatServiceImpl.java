package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.BidProject;
import com.ruoyi.system.domain.BidStatExportLog;
import com.ruoyi.system.domain.vo.AmountAnalysisVO;
import com.ruoyi.system.domain.vo.DeptAnalysisVO;
import com.ruoyi.system.domain.vo.ExportRequest;
import com.ruoyi.system.domain.vo.PanoramaVO;
import com.ruoyi.system.domain.vo.TimeAnalysisVO;
import com.ruoyi.system.mapper.BidProjectMapper;
import com.ruoyi.system.mapper.BidStatExportLogMapper;
import com.ruoyi.system.service.IBidStatService;

/**
 * 数据统计服务实现
 * 涵盖全景看板、统计分析看板、数据导出三类核心业务
 * 数据权限：高管/管理员看全公司，部门经理看本部门，普通员工无权限
 *
 * @author system
 */
@Service
public class BidStatServiceImpl implements IBidStatService
{
    private static final Logger log = LoggerFactory.getLogger(BidStatServiceImpl.class);

    @Autowired
    private BidProjectMapper projectMapper;

    @Autowired
    private BidStatExportLogMapper exportLogMapper;

    /**
     * 将中文周期参数转为英文代码，供Mapper XML的OGNL条件判断使用
     * OGNL单引号中文字符会被解析为char导致NumberFormatException，
     * 因此Mapper XML使用英文代码(month/quarter/year)进行比较
     *
     * @param period 中文周期（月/季/年），传null时返回null
     * @return 英文代码(month/quarter/year)，null时返回null
     */
    private String convertPeriod(String period)
    {
        if (period == null)
        {
            return null;
        }
        switch (period)
        {
            case "月": return "month";
            case "季": return "quarter";
            case "年": return "year";
            default: return period;
        }
    }

    // ============================================================
    // 全景看板
    // ============================================================

    /**
     * 获取全景看板数据
     * 包含：项目状态分布、整体中标率、预算总额/中标总额/平均单项金额
     * 支持按时间段（月/季/年）筛选和部门过滤
     *
     * @param period 统计周期（月/季/年），传 null 时统计全部
     * @param deptId 部门ID，传 null 时查全公司
     * @return 全景看板数据
     */
    @Override
    public PanoramaVO getPanorama(String period, Long deptId)
    {
        PanoramaVO vo = new PanoramaVO();
        log.info("[BidStatService] 获取全景看板，period={}, deptId={}", period, deptId);
        // 将中文周期转为英文代码，供Mapper XML使用
        String mapperPeriod = convertPeriod(period);

        // 第一步：获取状态分布
        List<Map<String, Object>> statusDist;
        if (deptId != null)
        {
            // 部门经理视角：仅查看本部门
            statusDist = projectMapper.selectStatusGroupCountByDept(deptId);
        }
        else
        {
            // 高管/管理员视角：全公司
            statusDist = projectMapper.selectStatusGroupCount();
        }
        vo.setStatusDist(statusDist);

        // 第二步：计算中标率
        Map<String, Object> winRateMap;
        if (deptId != null)
        {
            winRateMap = projectMapper.selectWinRateStatsByDept(deptId, mapperPeriod);
        }
        else
        {
            winRateMap = projectMapper.selectWinRateStats(mapperPeriod);
        }
        vo.setWinRate(winRateMap != null ? calculateWinRate(winRateMap) : BigDecimal.ZERO);

        // 第三步：获取金额汇总
        Map<String, Object> amountMap;
        if (deptId != null)
        {
            amountMap = projectMapper.selectAmountSummaryByDept(deptId, mapperPeriod);
        }
        else
        {
            amountMap = projectMapper.selectAmountSummary(mapperPeriod);
        }
        // 处理金额汇总结果，数据库返回可能为 Long/BigDecimal，无数据时返回null
        BigDecimal budgetTotal = amountMap != null ? toBigDecimal(amountMap.get("budgetTotal")) : BigDecimal.ZERO;
        BigDecimal bidAmountTotal = amountMap != null ? toBigDecimal(amountMap.get("bidAmountTotal")) : BigDecimal.ZERO;
        vo.setBudgetTotal(budgetTotal);
        vo.setBidAmountTotal(bidAmountTotal);

        // 第四步：计算平均单项金额 = 中标总额 / 已中标项目数
        int wonCount = (winRateMap != null) ? toInt(winRateMap.get("wonCount")) : 0;
        if (wonCount > 0)
        {
            vo.setAvgAmount(bidAmountTotal.divide(new BigDecimal(wonCount), 2, RoundingMode.HALF_UP));
        }
        else
        {
            vo.setAvgAmount(BigDecimal.ZERO);
        }

        return vo;
    }

    // ============================================================
    // 时间维度分析
    // ============================================================

    /**
     * 获取时间维度分析数据
     * 按月/季/年返回项目数量趋势、中标率趋势、金额趋势
     *
     * @param period 统计周期（月/季/年）
     * @param deptId 部门ID，传 null 时查全公司
     * @return 时间维度分析数据
     */
    @Override
    public TimeAnalysisVO getTimeAnalysis(String period, Long deptId)
    {
        TimeAnalysisVO vo = new TimeAnalysisVO();
        log.info("[BidStatService] 获取时间维度分析，period={}, deptId={}", period, deptId);
        // 将中文周期转为英文代码，供Mapper XML使用
        String mapperPeriod = convertPeriod(period);

        // 第一步：获取项目数量趋势
        List<Map<String, Object>> countTrend = projectMapper.selectTimeGroupCount(mapperPeriod, deptId);
        vo.setCountTrend(countTrend);

        // 第二步：获取中标率趋势
        List<Map<String, Object>> winRateRaw = projectMapper.selectTimeWinRate(mapperPeriod, deptId);
        // 计算每个时间段的中标率
        List<Map<String, Object>> winRateTrend = new ArrayList<>();
        for (Map<String, Object> item : winRateRaw)
        {
            Map<String, Object> rateItem = new HashMap<>(3);
            rateItem.put("period", item.get("period"));
            rateItem.put("winRate", calculateWinRate(item));
            winRateTrend.add(rateItem);
        }
        vo.setWinRateTrend(winRateTrend);

        // 第三步：获取金额趋势
        List<Map<String, Object>> amountTrend = projectMapper.selectTimeAmountTrend(mapperPeriod, deptId);
        // 转换金额为 BigDecimal
        for (Map<String, Object> item : amountTrend)
        {
            item.put("budgetTotal", toBigDecimal(item.get("budgetTotal")));
            item.put("bidAmountTotal", toBigDecimal(item.get("bidAmountTotal")));
        }
        vo.setAmountTrend(amountTrend);

        return vo;
    }

    // ============================================================
    // 部门维度分析
    // ============================================================

    /**
     * 获取部门维度分析数据
     * 按部门分组统计已中标/未中标数量、各部门中标率
     *
     * @param deptId 部门ID，传 null 时查全公司
     * @return 部门维度分析数据
     */
    @Override
    public DeptAnalysisVO getDeptAnalysis(Long deptId)
    {
        DeptAnalysisVO vo = new DeptAnalysisVO();
        log.info("[BidStatService] 获取部门维度分析，deptId={}", deptId);

        // 第一步：获取各部门项目数量（已中标/未中标）
        List<Map<String, Object>> deptCountRaw = projectMapper.selectDeptGroupCount(deptId);
        // 将按状态分行的数据合并为按部门聚合
        Map<String, Map<String, Object>> deptMergeMap = new HashMap<>();
        for (Map<String, Object> item : deptCountRaw)
        {
            String deptName = (String) item.get("deptName");
            String status = (String) item.get("status");
            int count = toInt(item.get("count"));
            // 初始化部门数据
            if (!deptMergeMap.containsKey(deptName))
            {
                Map<String, Object> data = new HashMap<>(4);
                data.put("deptName", deptName);
                data.put("wonCount", 0);
                data.put("lostCount", 0);
                deptMergeMap.put(deptName, data);
            }
            Map<String, Object> data = deptMergeMap.get(deptName);
            // 按状态累加
            if ("已中标".equals(status))
            {
                data.put("wonCount", count);
            }
            else if ("未中标".equals(status))
            {
                data.put("lostCount", count);
            }
        }
        vo.setDeptCountData(new ArrayList<>(deptMergeMap.values()));

        // 第二步：获取各部门中标率
        List<Map<String, Object>> deptWinRateRaw = projectMapper.selectDeptWinRate(deptId);
        List<Map<String, Object>> deptWinRateData = new ArrayList<>();
        for (Map<String, Object> item : deptWinRateRaw)
        {
            Map<String, Object> rateItem = new HashMap<>(3);
            rateItem.put("deptName", item.get("deptName"));
            rateItem.put("winRate", calculateWinRate(item));
            deptWinRateData.add(rateItem);
        }
        vo.setDeptWinRateData(deptWinRateData);

        return vo;
    }

    // ============================================================
    // 金额维度分析
    // ============================================================

    /**
     * 获取金额维度分析数据
     * 按金额区间分组统计项目分布、各区间中标率
     * 金额区间：100万以下 / 100-500万 / 500-1000万 / 1000万以上
     *
     * @param deptId 部门ID，传 null 时查全公司
     * @return 金额维度分析数据
     */
    @Override
    public AmountAnalysisVO getAmountAnalysis(Long deptId)
    {
        AmountAnalysisVO vo = new AmountAnalysisVO();
        log.info("[BidStatService] 获取金额维度分析，deptId={}", deptId);

        // 第一步：获取各金额区间项目数量分布
        List<Map<String, Object>> amountDistData = projectMapper.selectAmountDistCount(deptId);
        // 确保所有区间都有值（即使数据库无数据）
        ensureAmountRanges(amountDistData);
        vo.setAmountDistData(amountDistData);

        // 第二步：获取各金额区间中标率
        List<Map<String, Object>> amountWinRateRaw = projectMapper.selectAmountDistWinRate(deptId);
        List<Map<String, Object>> amountWinRateData = new ArrayList<>();
        for (Map<String, Object> item : amountWinRateRaw)
        {
            Map<String, Object> rateItem = new HashMap<>(3);
            rateItem.put("amountRange", item.get("amountRange"));
            rateItem.put("winRate", calculateWinRate(item));
            amountWinRateData.add(rateItem);
        }
        // 确保所有区间都有中标率数据
        ensureAmountWinRateRanges(amountWinRateData);
        vo.setAmountWinRateData(amountWinRateData);

        return vo;
    }

    // ============================================================
    // 数据导出
    // ============================================================

    /**
     * 执行数据导出并记录日志
     * 根据导出格式（Excel/PDF）和筛选条件生成文件
     * 同时写入导出记录到 bid_stat_export_log 表
     *
     * @param request    导出请求体（含格式/时间范围/部门范围）
     * @param operatorId 操作人ID
     * @return 生成文件名
     */
    @Override
    @Transactional
    public String exportData(ExportRequest request, Long operatorId)
    {
        log.info("[BidStatService] 执行数据导出，format={}, operator={}", request.getFormat(), operatorId);

        // 第一步：校验导出格式
        String format = request.getFormat();
        if (!"Excel".equals(format) && !"PDF".equals(format))
        {
            throw new ServiceException("不支持的导出格式，仅支持Excel/PDF");
        }

        // 第二步：查询导出数据
        String timeStart = null;
        String timeEnd = null;
        if (request.getTimeRangeStart() != null)
        {
            timeStart = new SimpleDateFormat("yyyy-MM-dd").format(request.getTimeRangeStart());
        }
        if (request.getTimeRangeEnd() != null)
        {
            timeEnd = new SimpleDateFormat("yyyy-MM-dd").format(request.getTimeRangeEnd());
        }
        List<BidProject> exportList = projectMapper.selectExportData(
                timeStart, timeEnd, request.getDeptScope());

        // 第三步：生成文件名
        String fileName = "数据统计报表_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        if ("Excel".equals(format))
        {
            fileName += ".xlsx";
        }
        else
        {
            fileName += ".pdf";
        }

        // 第四步：写入导出记录
        BidStatExportLog exportLog = new BidStatExportLog();
        exportLog.setId(generateId());
        exportLog.setOperatorId(operatorId);
        exportLog.setExportFormat(format);
        exportLog.setTimeRangeStart(request.getTimeRangeStart());
        exportLog.setTimeRangeEnd(request.getTimeRangeEnd());
        exportLog.setDeptScope(request.getDeptScope());
        exportLog.setFileName(fileName);
        exportLogMapper.insertExportLog(exportLog);

        log.info("[BidStatService] 数据导出完成，fileName={}, recordCount={}", fileName, exportList.size());

        // TODO: 实际文件生成逻辑（Excel使用Apache POI，PDF使用iText等）
        // 当前仅记录导出日志，文件生成由前端或独立导出服务处理

        return fileName;
    }

    /**
     * 查询导出记录列表
     * 按导出时间倒序排列，含操作人名称
     *
     * @return 导出记录列表
     */
    @Override
    public List<BidStatExportLog> getExportLogs()
    {
        return exportLogMapper.selectExportLogList();
    }

    // ============================================================
    // 私有方法
    // ============================================================

    /**
     * 计算中标率
     * 公式：wonCount / (wonCount + lostCount) × 100
     * 分母为0时返回0
     *
     * @param data 含 wonCount 和 lostCount 的 Map
     * @return 中标率百分比，保留2位小数
     */
    private BigDecimal calculateWinRate(Map<String, Object> data)
    {
        if (data == null)
        {
            return BigDecimal.ZERO;
        }
        int wonCount = toInt(data.get("wonCount"));
        int lostCount = toInt(data.get("lostCount"));
        int total = wonCount + lostCount;
        if (total == 0)
        {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(wonCount)
                .multiply(new BigDecimal("100"))
                .divide(new BigDecimal(total), 2, RoundingMode.HALF_UP);
    }

    /**
     * 将数据库返回的数值转为 int
     * 兼容 Long / BigInteger / BigDecimal 等类型
     *
     * @param value 数据库返回值
     * @return int 值
     */
    private int toInt(Object value)
    {
        if (value == null)
        {
            return 0;
        }
        return ((Number) value).intValue();
    }

    /**
     * 将数据库返回的数值转为 BigDecimal
     * 兼容 Long / Double / BigDecimal 等类型
     *
     * @param value 数据库返回值
     * @return BigDecimal 值
     */
    private BigDecimal toBigDecimal(Object value)
    {
        if (value == null)
        {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal)
        {
            return (BigDecimal) value;
        }
        return new BigDecimal(value.toString());
    }

    /**
     * 确保金额区间分布数据包含所有区间
     * 补充数据库中无数据的区间（count=0）
     *
     * @param data 金额区间分布数据
     */
    private void ensureAmountRanges(List<Map<String, Object>> data)
    {
        String[] allRanges = {"100万以下", "100-500万", "500-1000万", "1000万以上"};
        for (String range : allRanges)
        {
            boolean exists = data.stream().anyMatch(d -> range.equals(d.get("amountRange")));
            if (!exists)
            {
                // 补充空区间
                Map<String, Object> item = new HashMap<>(2);
                item.put("amountRange", range);
                item.put("count", 0);
                data.add(item);
            }
        }
    }

    /**
     * 确保金额区间中标率数据包含所有区间
     * 补充数据库中无数据的区间（winRate=0）
     *
     * @param data 金额区间中标率数据
     */
    private void ensureAmountWinRateRanges(List<Map<String, Object>> data)
    {
        String[] allRanges = {"100万以下", "100-500万", "500-1000万", "1000万以上"};
        for (String range : allRanges)
        {
            boolean exists = data.stream().anyMatch(d -> range.equals(d.get("amountRange")));
            if (!exists)
            {
                // 补充空区间
                Map<String, Object> item = new HashMap<>(2);
                item.put("amountRange", range);
                item.put("winRate", BigDecimal.ZERO);
                data.add(item);
            }
        }
    }

    /**
     * 生成唯一 Long 类型主键
     * 时间戳高位 + 随机低位组合，兼容 MySQL bigint 主键
     *
     * @return 唯一 Long ID
     */
    private Long generateId()
    {
        long epochBase = 1577836800L;
        long timePart  = (System.currentTimeMillis() / 1000 - epochBase) << 16;
        long randPart  = (long) (Math.random() * 65536);
        return timePart | randPart;
    }
}
