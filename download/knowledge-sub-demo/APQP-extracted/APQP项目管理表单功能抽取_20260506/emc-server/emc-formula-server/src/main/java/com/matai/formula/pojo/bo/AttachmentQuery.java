package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 附件关联查询对象
 *
 * @author AI
 * @date 2026-01-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "附件关联查询对象")
public class AttachmentQuery extends BaseQuery {

    @Schema(description = "业务类型（必填，PROJECT/FORM/REVIEW/DELAY）")
    private String bizType;

    @Schema(description = "业务ID（必填）")
    private Long bizId;
}
