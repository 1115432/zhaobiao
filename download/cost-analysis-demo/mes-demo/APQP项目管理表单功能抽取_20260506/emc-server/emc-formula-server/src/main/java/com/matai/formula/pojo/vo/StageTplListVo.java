package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 阶段主数据列表视图对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "阶段主数据列表视图对象")
public class StageTplListVo {

    @Schema(description = "阶段ID")
    private Long id;

    @Schema(description = "阶段名称")
    private String stageName;

    @Schema(description = "阶段排序")
    private Integer stageOrder;

    @Schema(description = "阶段描述")
    private String description;

    @Schema(description = "启用状态（1-启用，0-停用）")
    private Integer enabled;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
