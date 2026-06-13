package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 综合看板视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "综合看板视图对象")
public class DashboardVo {

    @Schema(description = "KPI指标")
    private KpiData kpi;

    @Schema(description = "图表数据")
    private ChartData charts;

    @Data
    public static class KpiData {
        @Schema(description = "工序任务总数")
        private Long totalTasks;
        @Schema(description = "已完成数")
        private Long completedTasks;
        @Schema(description = "完成率")
        private BigDecimal completionRate;
        @Schema(description = "生产中任务数")
        private Long producingTasks;
        @Schema(description = "挂起任务数")
        private Long suspendedTasks;
        @Schema(description = "检测合格率")
        private BigDecimal testPassRate;
        @Schema(description = "设备在线率")
        private BigDecimal equipmentOnlineRate;
        @Schema(description = "今日产量")
        private Long todayOutput;
    }

    @Data
    public static class ChartData {
        @Schema(description = "近7日任务完成趋势")
        private List<Map<String, Object>> completionTrend;
        @Schema(description = "工序类型任务分布")
        private List<Map<String, Object>> taskTypeDistribution;
        @Schema(description = "工位任务负载")
        private List<Map<String, Object>> workstationLoad;
    }
}
