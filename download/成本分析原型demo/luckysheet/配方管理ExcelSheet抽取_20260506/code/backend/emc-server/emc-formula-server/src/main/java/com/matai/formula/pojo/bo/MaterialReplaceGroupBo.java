package com.matai.formula.pojo.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 按旧编码整体维护替代品集合（先删后增，事务内完成）
 */
@Data
@Schema(description = "原料替代整组替换")
public class MaterialReplaceGroupBo {

    @NotNull
    @Schema(description = "原材料编码ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long materialCodeId;

    @NotNull
    @Schema(description = "替代品编码ID列表（可空列表表示清空该旧编码下全部替代关系）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> materialReplaceCodeIds;
}
