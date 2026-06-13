package com.matai.formula.pojo.vo;

import com.matai.formula.enums.ProcessTaskStatusEnum;
import com.matai.formula.enums.ProcessTaskTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author HuYiBao
 * @date 2025/9/25 10:26
 * @description
 */
@Data
public class NormalProcessTaskVo {

    /**
     * 工序任务ID
     */
    private Long id;

    /**
     * 工序名称
     */
    private String name;

    /**
     * 工作台
     */
    private Long workstationId;

    /**
     * 工作台名称
     */
    private String workstationName;

    /**
     * 执行人
     */
    private Long executorId;

    /**
     * 下单人
     */
    private Long ordererId;

    /**
     * 执行人名称
     */
    private String executorName;

    /**
     * 下单人名称
     */
    private String ordererName;

    /**
     * 开机顺序ID
     */
    private Long startupId;

    /**
     * 状态
     */
    private ProcessTaskStatusEnum status;

    /**
     * 工序类型
     */
    private ProcessTaskTypeEnum taskType;

    /**
     * 任务下达时间（即创建时间）
     */
    private LocalDateTime createTime;

    /**
     * 扩展字段
     */
    private Map<String, Object> extractInfo;

}
