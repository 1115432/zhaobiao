package com.matai.formula.pojo.dto;

import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.enums.ProcessTaskStatusEnum;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author HuYiBao
 * @date 2025/9/25 10:26
 * @description
 */
@Data
public class ProcessTaskDto {

    /**
     * 工序任务ID
     */
    private Long id;

    /**
     * 归属配方单或中间体单ID
     */
    private Long orderId;

    /**
     * 订单类型：配方单/中间体单
     */
    private ProcessTaskOrderType orderType;

    /**
     * 工序类型
     */
    private ProcessTaskTypeEnum taskType;

    /**
     * 工序名称
     */
    private String name;

    /**
     * 状态
     */
    private ProcessTaskStatusEnum status;

    /**
     * 下单人
     */
    private Long ordererId;

    /**
     * 执行人
     */
    private Long executorId;

    /**
     * 工作台
     */
    private Long workstationId;

    /**
     * 开机顺序ID
     */
    private Long startupId;

    /**
     * 排序
     */
    private Integer order;

    /**
     * 扩展字段
     */
    private String json;

    /**
     * Q-Time等待时间（分钟数），常规任务显示"-"
     */
    private String qTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 任务开始时间
     */
    private LocalDateTime startTime;

    /**
     * 任务完成时间
     */
    private LocalDateTime completeTime;

}
