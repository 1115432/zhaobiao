package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 生产总览看板统计数据VO
 *
 * @author AI
 * @date 2025-12-09
 */
@Data
@Schema(description = "生产总览看板统计数据")
public class ProductionBoardStatisticsVo {

    /**
     * 待排产数量
     */
    @Schema(description = "待排产数量")
    private Integer pending;

    /**
     * 挂起中数量
     */
    @Schema(description = "挂起中数量")
    private Integer suspended;

    /**
     * 生产中数量
     */
    @Schema(description = "生产中数量")
    private Integer inProgress;

    /**
     * 已完成数量（当日）
     */
    @Schema(description = "已完成数量（当日）")
    private Integer completed;

    public ProductionBoardStatisticsVo() {
        this.pending = 0;
        this.suspended = 0;
        this.inProgress = 0;
        this.completed = 0;
    }
}
