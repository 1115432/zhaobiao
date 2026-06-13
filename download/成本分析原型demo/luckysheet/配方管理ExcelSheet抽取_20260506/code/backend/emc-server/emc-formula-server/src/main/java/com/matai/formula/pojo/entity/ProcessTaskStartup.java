package com.matai.formula.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.matai.formula.enums.WorkstationTypeEnum;
import com.matai.mybatis.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工序任务开机记录
 *
 * @author HuYiBao
 * @date 2025/9/24 14:55
 * @description
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_process_task_startup")
public class ProcessTaskStartup extends BaseEntity {

    /**
     * 工作台类型
     */
    private WorkstationTypeEnum workstationType;

    /**
     * 工作台
     */
    private Long workstationId;

    /**
     * 开机顺序
     */
    private Integer order;

}
