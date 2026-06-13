package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 表单批注列表视图对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@Schema(description = "表单批注列表视图对象")
public class FormAnnotationListVo {

    @Schema(description = "批注ID")
    private Long id;

    @Schema(description = "表单模板ID")
    private Long formTplId;

    @Schema(description = "锚点Key")
    private String anchorKey;

    @Schema(description = "批注内容")
    private String content;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
