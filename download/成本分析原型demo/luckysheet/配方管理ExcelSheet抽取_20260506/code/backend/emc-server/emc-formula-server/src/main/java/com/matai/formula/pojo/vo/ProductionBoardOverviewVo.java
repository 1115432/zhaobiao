package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 生产总览看板概览数据VO
 *
 * @author AI
 * @date 2025-12-09
 */
@Data
@Schema(description = "生产总览看板概览数据")
public class ProductionBoardOverviewVo {

    /**
     * 统计数据
     */
    @Schema(description = "统计数据")
    private ProductionBoardStatisticsVo statistics;

    /**
     * 任务列表
     */
    @Schema(description = "任务列表")
    private List<ProductionBoardTaskVo> taskList;
}
