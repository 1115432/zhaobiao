package com.matai.formula.pojo.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 原料替代视图对象
 *
 * @author Matai
 * @date 2025-01-22
 */
@Data
@Schema(description = "原料替代视图对象")
public class MaterialReplaceVo {

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    private Long id;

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

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 同一旧编码下所有替代关系主键（列表按旧编码聚合时返回，用于批量删除）
     */
    @Schema(description = "同一旧编码下所有替代关系主键")
    private List<Long> relationIds;

    /**
     * 同一旧编码下所有替代品编码ID（列表聚合与编辑回填）
     */
    @Schema(description = "同一旧编码下所有替代品编码ID")
    private List<Long> materialReplaceCodeIds;

    @JsonIgnore
    private String relationIdsConcat;

    @JsonIgnore
    private String materialReplaceCodeIdsConcat;
}