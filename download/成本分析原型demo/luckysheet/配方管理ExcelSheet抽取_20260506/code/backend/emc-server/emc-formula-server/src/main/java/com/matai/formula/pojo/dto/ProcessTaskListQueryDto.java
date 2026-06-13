package com.matai.formula.pojo.dto;

import com.matai.core.domain.PageParam;
import com.matai.formula.enums.ProcessTaskStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 生产任务列表查询DTO
 *
 * @author AI Assistant
 * @date 2025/1/22
 * @description 生产任务列表查询参数
 */
@Data
@Schema(description = "生产任务列表查询参数")
public class ProcessTaskListQueryDto {

    /**
     * 分页参数
     */
    @Schema(description = "分页参数")
    private PageParam pageParam = new PageParam();
    
    /**
     * 任务状态
     */
    @Schema(description = "任务状态")
    private ProcessTaskStatusEnum status;
    
    /**
     * 工作台ID
     */
    @Schema(description = "工作台ID")
    private Long workstationId;

    /**
     * 关键字（模糊查询 批号 或者 产品名称）
     */
    @Schema(description = "关键字（模糊查询 批号 或者 产品名称）")
    private String keywords;
}