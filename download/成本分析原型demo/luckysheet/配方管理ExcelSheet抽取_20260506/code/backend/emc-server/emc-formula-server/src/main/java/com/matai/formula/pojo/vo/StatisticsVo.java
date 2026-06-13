package com.matai.formula.pojo.vo;

import lombok.Data;

/**
 * 统计数据视图对象
 *
 * @author AI Assistant
 * @date 2026-03-02
 */
@Data
public class StatisticsVo {

    /**
     * 进行中APQP项目数
     */
    private Integer apqpProjectCount;

    /**
     * 本周生产完成率（百分比）
     */
    private Double productionCompletionRate;

    /**
     * 今日检测批次
     */
    private Integer testBatchCount;

    /**
     * 异常项数量
     */
    private Integer abnormalCount;
}
