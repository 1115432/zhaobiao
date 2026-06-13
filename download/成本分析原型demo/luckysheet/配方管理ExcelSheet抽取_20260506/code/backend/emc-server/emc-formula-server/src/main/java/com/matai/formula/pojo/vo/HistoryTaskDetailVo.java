package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 历史任务详情VO
 *
 * @author AI
 * @date 2025-12-12
 */
@Data
@Schema(description = "历史任务详情VO")
public class HistoryTaskDetailVo {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "订单类型（1配方单，2中间体单）")
    private Integer orderType;

    @Schema(description = "基本信息（下单快照）")
    private Map<String, Object> basicInfo;

    @Schema(description = "执行记录列表")
    private List<ExecuteRecordVo> executeRecords;

    @Schema(description = "时间轴列表")
    private List<TimelineVo> timeline;
}
