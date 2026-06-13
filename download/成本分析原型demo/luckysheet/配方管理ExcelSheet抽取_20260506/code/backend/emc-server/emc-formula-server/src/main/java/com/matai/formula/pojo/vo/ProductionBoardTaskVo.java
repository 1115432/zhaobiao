package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 生产总览看板任务项VO
 *
 * @author AI
 * @date 2025-12-09
 */
@Data
@Schema(description = "生产总览看板任务项")
public class ProductionBoardTaskVo {

    /**
     * 任务ID（配方单/中间体单ID）
     */
    @Schema(description = "任务ID")
    private Long id;

    /**
     * 产品名称
     */
    @Schema(description = "产品名称")
    private String productName;

    /**
     * 批号
     */
    @Schema(description = "批号")
    private String batchNo;

    /**
     * 下单人姓名
     */
    @Schema(description = "下单人姓名")
    private String orderer;

    /**
     * 重量
     */
    @Schema(description = "重量")
    private String weight;

    /**
     * 状态码
     */
    @Schema(description = "状态码：1-待排产，2-挂起中，3-生产中，4-已完成")
    private Integer status;

    /**
     * 状态文本
     */
    @Schema(description = "状态文本")
    private String statusText;

    /**
     * 当前工序名称
     */
    @Schema(description = "当前工序名称")
    private String currentProcess;

    /**
     * 产线类型（extrusion/ball_mill/intermediate）
     */
    @Schema(description = "产线类型")
    private String lineType;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    private String lineName;

    /**
     * 开机顺序
     */
    @Schema(description = "开机顺序")
    private String sequence;

    /**
     * 工作台名称
     */
    @Schema(description = "工作台名称")
    private String workstationName;

    /**
     * 已完成工序数
     */
    @Schema(description = "已完成工序数")
    private Integer completedProcessCount;

    /**
     * 总工序数
     */
    @Schema(description = "总工序数")
    private Integer totalProcessCount;

    /**
     * 排序优先级（用于内部排序）
     */
    @Schema(hidden = true)
    private Integer sortPriority;
}
