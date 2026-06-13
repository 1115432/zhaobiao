package com.matai.formula.pojo.vo;

import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.enums.ProcessTaskStatusEnum;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 生产任务详情VO
 *
 * @author AI Assistant
 * @date 2025/1/22
 * @description 生产任务详情视图对象
 */
@Data
@Schema(description = "生产任务详情视图对象")
public class ExecutableProcessTaskDetailVo {

    /**
     * 工序任务ID
     */
    @Schema(description = "工序任务ID")
    private Long id;

    /**
     * 归属配方单或中间体单ID
     */
    @Schema(description = "归属配方单或中间体单ID")
    private Long orderId;

    /**
     * 订单类型：配方单/中间体单
     */
    @Schema(description = "订单类型：配方单/中间体单")
    private ProcessTaskOrderType orderType;

    /**
     * 工序类型
     */
    @Schema(description = "工序类型")
    private ProcessTaskTypeEnum taskType;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String name;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private ProcessTaskStatusEnum status;

    /**
     * 下单人ID
     */
    @Schema(description = "下单人ID")
    private Long ordererId;

    /**
     * 下单人姓名
     */
    @Schema(description = "下单人姓名")
    private String ordererName;

    /**
     * 执行人ID
     */
    @Schema(description = "执行人ID")
    private Long executorId;

    /**
     * 执行人姓名
     */
    @Schema(description = "执行人姓名")
    private String executorName;

    /**
     * 工作台ID
     */
    @Schema(description = "工作台ID")
    private Long workstationId;

    /**
     * 工作台名称
     */
    @Schema(description = "工作台名称")
    private String workstationName;

    /**
     * 开机顺序ID
     */
    @Schema(description = "开机顺序ID")
    private Long startupId;

    /**
     * 开机顺序，即：当前开机为第几次开机
     */
    @Schema(description = "开机顺序")
    private Integer startupNo;

    /**
     * 开机后执行顺序，即：当前开机后第几次执行
     */
    @Schema(description = "开机后执行顺序")
    private Integer executeNo;

    /**
     * 排序
     */
    @Schema(description = "排序")
    private Integer order;

    /**
     * 批号
     */
    @Schema(description = "批号")
    private String batchNo;

    /**
     * 配方名称/中间体名称
     */
    @Schema(description = "配方名称/中间体名称")
    private String productName;

    /**
     * 配方ID
     */
    @Schema(description = "配方ID")
    private Long formulaId;

    /**
     * 中间体ID
     */
    @Schema(description = "中间体ID")
    private Long materialId;

    /**
     * 订单详细信息
     */
    @Schema(description = "订单详细信息")
    private Map<String, Object> orderInfo;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /**
     * 扩展字段
     */
    @Schema(description = "扩展字段")
    private Map<String, Object> extractInfo;

    /**
     * 执行数据（动态工序组件数据）
     */
    @Schema(description = "执行数据（动态工序组件数据）")
    private Map<String, Object> executeData;

    /**
     * 称重工序执行数据
     * 用于球磨/高搅等工序获取前置称重工序的执行数据（实加量、代码确认、批号等）
     */
    @Schema(description = "称重工序执行数据")
    private Map<String, Object> weighingExecuteData;

    /**
     * 任务开始时间
     */
    @Schema(description = "任务开始时间")
    private LocalDateTime startTime;

    /**
     * 任务完成时间
     */
    @Schema(description = "任务完成时间")
    private LocalDateTime completeTime;

    /**
     * Q-Time等待时间（分钟数），一般任务显示“-”
     */
    @Schema(description = "Q-Time等待时间")
    private String qtime;

    /**
     * 是否需要验证
     * 根据任务类型判断是否需要复核人员验证
     */
    @Schema(description = "是否需要验证")
    private Boolean requiresVerification;

    /**
     * 复核状态
     */
    @Schema(description = "复核状态")
    private String reviewStatus;

    /**
     * 复核人ID
     */
    @Schema(description = "复核人ID")
    private Long reviewerId;

    /**
     * 复核人姓名
     */
    @Schema(description = "复核人姓名")
    private String reviewerName;

    /**
     * 复核时间
     */
    @Schema(description = "复核时间")
    private LocalDateTime reviewTime;

    /**
     * 工序环节名称
     * 根据taskType获取对应的工序环节名称
     */
    @Schema(description = "工序环节名称")
    public String getProcessStep() {
        if (taskType == null) {
            return null;
        }

        String chineseName = taskType.getChineseName();
        // 对于称重类型，直接返回中文名称
        if (taskType == ProcessTaskTypeEnum.BALL_MILLING_WEIGHING ||
                taskType == ProcessTaskTypeEnum.HIGH_SPEED_MIXING_WEIGHING) {
            return chineseName;
        }
        // 对于中间体生产，直接返回中文名称
        if (taskType == ProcessTaskTypeEnum.INTERMEDIATE_PRODUCTION) {
            return chineseName;
        }
        // 其他类型添加"工序"后缀
        return chineseName + "工序";
    }
}