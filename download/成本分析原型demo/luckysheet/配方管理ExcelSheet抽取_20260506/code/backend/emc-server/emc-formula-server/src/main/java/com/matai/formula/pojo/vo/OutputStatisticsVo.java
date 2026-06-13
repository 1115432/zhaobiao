package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 工序产量统计视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "工序产量统计视图对象")
public class OutputStatisticsVo {

    @Schema(description = "图表数据")
    private List<Map<String, Object>> chartData;

    @Schema(description = "表格数据")
    private List<Map<String, Object>> tableData;

    @Schema(description = "合计")
    private Long total;
}
