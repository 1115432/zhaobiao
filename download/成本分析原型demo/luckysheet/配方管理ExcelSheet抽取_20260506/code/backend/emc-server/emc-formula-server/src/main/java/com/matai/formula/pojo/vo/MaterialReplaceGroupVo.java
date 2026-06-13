package com.matai.formula.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 原料替代分组视图对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@Schema(description = "原料替代分组视图对象")
public class MaterialReplaceGroupVo {

    /**
     * 原材料编码ID
     */
    @Schema(description = "原材料编码ID")
    private Long materialCodeId;

    /**
     * 原材料名称
     */
    @Schema(description = "原材料名称")
    private String materialName;

    /**
     * 原材料编码
     */
    @Schema(description = "原材料编码")
    private String materialCode;

    /**
     * 替代原料列表
     */
    @Schema(description = "替代原料列表")
    private List<ReplaceMaterialInfo> replaceMaterials;

    /**
     * 替代原料信息
     */
    @Data
    @Schema(description = "替代原料信息")
    public static class ReplaceMaterialInfo {

        /**
         * 原料替代关系ID
         */
        @Schema(description = "原料替代关系ID")
        private Long id;

        /**
         * 替换材料编码ID
         */
        @Schema(description = "替换材料编码ID")
        private Long materialReplaceCodeId;

        /**
         * 替换材料名称
         */
        @Schema(description = "替换材料名称")
        private String materialReplaceName;

        /**
         * 替换材料编码
         */
        @Schema(description = "替换材料编码")
        private String materialReplaceCode;
    }
}