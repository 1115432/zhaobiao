package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 原料替代业务对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@Schema(description = "原料替代业务对象")
public class MaterialReplaceBo {

    /**
     * 主键ID（更新时必填）
     */
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 原材料编码ID
     */
    @Schema(description = "原材料编码ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long materialCodeId;

    /**
     * 替换材料编码ID
     */
    @Schema(description = "替换材料编码ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long materialReplaceCodeId;
}