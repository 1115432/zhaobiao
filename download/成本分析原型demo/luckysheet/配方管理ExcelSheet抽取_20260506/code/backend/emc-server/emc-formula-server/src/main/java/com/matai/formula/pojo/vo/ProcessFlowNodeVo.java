package com.matai.formula.pojo.vo;

import com.matai.formula.enums.ProcessTaskTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工序流程节点信息VO
 *
 * @author System
 * @date 2025-10-29
 */
@Data
@Schema(description = "工序流程节点信息")
public class ProcessFlowNodeVo {

    @Schema(description = "环节名称")
    private String nodeName;

    @Schema(description = "环节类型")
    private ProcessTaskTypeEnum nodeType;

    @Schema(description = "环节开始时间")
    private LocalDateTime startTime;

    @Schema(description = "环节结束时间")
    private LocalDateTime completeTime;

    @Schema(description = "环节关联的任务ID")
    private Long taskId;

    @Schema(description = "环节顺序")
    private Integer order;
}
