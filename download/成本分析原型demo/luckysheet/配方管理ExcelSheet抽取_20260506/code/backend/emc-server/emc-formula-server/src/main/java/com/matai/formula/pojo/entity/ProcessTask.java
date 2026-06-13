package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.ProcessTaskOrderType;
import com.matai.formula.enums.ProcessTaskStatusEnum;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 工序任务：就是排产，配方单/中间体单的排产
 *
 * @author HuYiBao
 * @date 2025/9/24 14:07
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_process_task")
@Accessors(chain = true)
public class ProcessTask extends BaseEntity {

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
     * 归属第几次开机
     */
    private Long startupId;

    /**
     * 排序
     */
    @TableField("`order`")
    private Integer order;

    /**
     * 扩展字段
     */
    @TableField("`json`")
    private String json;

    /**
     * 任务开始时间
     */
    private LocalDateTime startTime;

    /**
     * 生产任务执行数据
     */
    private String executeData;

    /**
     * 任务完成时间
     */
    private LocalDateTime completeTime;

    /**
     * Q-Time等待时间（分钟数），常规任务显示"-"
     */
    private String qTime;

}
