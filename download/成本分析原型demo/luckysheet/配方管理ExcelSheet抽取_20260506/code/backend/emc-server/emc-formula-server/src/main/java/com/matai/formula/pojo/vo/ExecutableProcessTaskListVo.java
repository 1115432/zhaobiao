package com.matai.formula.pojo.vo;

import com.matai.formula.enums.ProcessTaskStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 生产任务列表VO
 *
 * @author AI Assistant
 * @date 2025/1/22
 * @description 生产任务列表视图对象
 */
@Data
@Schema(description = "生产任务列表视图对象")
public class ExecutableProcessTaskListVo {

	/**
	 * 工序任务ID
	 */
	@Schema(description = "工序任务ID")
	private Long id;

	/**
	 * 工序名称
	 */
	@Schema(description = "工序名称")
	private String name;

	/**
	 * 配方名称/中间体名称
	 */
	@Schema(description = "配方名称/中间体名称")
	private String productName;

	/**
	 * 批号
	 */
	@Schema(description = "批号")
	private String batchNo;

	/**
	 * 状态
	 */
	@Schema(description = "状态")
	private ProcessTaskStatusEnum status;

	/**
	 * 排产信息
	 */
	@Schema(description = "排产信息")
	private String schedulingInfo;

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
	 * 创建人ID，即：下单人ID
	 */
	@Schema(description = "下单人ID")
	private Long creatorId;

	/**
	 * 创建下名称，即：下单人姓名
	 */
	@Schema(description = "下单人姓名")
	private String creatorName;

	/**
	 * 创建时间，即：下单时间
	 */
	@Schema(description = "创建时间")
	private LocalDateTime createTime;

	/**
	 * 开始时间
	 */
	@Schema(description = "开始时间")
	private LocalDateTime startTime;

	/**
	 * 完成时间
	 */
	@Schema(description = "完成时间")
	private LocalDateTime completeTime;

	/**
	 * Q-Time等待时间（分钟数），常规任务显示"-"
	 */
	@Schema(description = "Q-Time等待时间（分钟数），常规任务显示\"-\"")
	private String qTime;

	/**
	 * 订单类型：-1常规任务，1配方单，2中间体单
	 */
	@Schema(description = "订单类型：-1常规任务，1配方单，2中间体单")
	private Integer orderType;

	/**
	 * 任务类型
	 */
	@Schema(description = "任务类型：1-球磨称重，2-球磨，3-高搅称重，4-高搅，5-分散，6-挤出，7-离心，8-磁选，9-后混，10-中间体配料，11-中间体生产，12及以上为常规任务")
	private Integer taskType;
}