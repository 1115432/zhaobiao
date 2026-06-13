package com.matai.formula.pojo.vo;

import com.matai.formula.enums.ProcessOrderStatusEnum;
import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工序单视图对象
 *
 * @author Matai
 * @date 2026-02-26
 */
@Data
@Schema(description = "工序单视图对象")
public class ProcessOrderVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "工序单编号")
    private String orderCode;

    @Schema(description = "关联工序任务ID")
    private Long processTaskId;

    @Schema(description = "工序任务名称")
    private String processTaskName;

    @Schema(description = "关联订单ID")
    private Long orderId;

    @Schema(description = "订单类型")
    private ProcessTaskOrderType orderType;

    @Schema(description = "工序类型")
    private ProcessTaskTypeEnum taskType;

    @Schema(description = "工位ID")
    private Long workstationId;

    @Schema(description = "工位名称")
    private String workstationName;

    @Schema(description = "状态")
    private ProcessOrderStatusEnum status;

    @Schema(description = "作废原因")
    private String voidReason;

    @Schema(description = "作废时间")
    private LocalDateTime voidTime;

    @Schema(description = "物料信息JSON")
    private String materialInfo;

    @Schema(description = "第几次开机")
    private Integer startupNo;

    @Schema(description = "开机后第几次执行")
    private Integer executeNo;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "打印记录列表")
    private List<ProcessOrderPrintLogVo> printLogs;

    // ===== 关联工序任务字段 =====

    @Schema(description = "工序名称（来自工序任务）")
    private String processName;

    @Schema(description = "执行人姓名")
    private String executor;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "Q-Time")
    private String qTime;

    // ===== 关联配方单/中间体单字段 =====

    @Schema(description = "批号")
    private String batchNo;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "下单人")
    private String orderPerson;

    @Schema(description = "下单日期")
    private LocalDateTime orderDate;
}
