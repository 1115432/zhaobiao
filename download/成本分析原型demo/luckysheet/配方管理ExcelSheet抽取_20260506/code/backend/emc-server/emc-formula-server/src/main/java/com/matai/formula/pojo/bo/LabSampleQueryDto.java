package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 样品查询DTO
 *
 * @author AI Assistant
 * @date 2026/03/02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "样品查询DTO")
public class LabSampleQueryDto extends BaseQuery {

    @Schema(description = "样品编号")
    private String sampleCode;

    @Schema(description = "关联配方ID")
    private Long formulaId;

    @Schema(description = "样品状态")
    private String status;
}
