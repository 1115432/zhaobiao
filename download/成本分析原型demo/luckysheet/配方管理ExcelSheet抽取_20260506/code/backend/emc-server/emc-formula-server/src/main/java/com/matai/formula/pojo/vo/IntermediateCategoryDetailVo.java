package com.matai.formula.pojo.vo;

import com.matai.formula.pojo.entity.IntermediateCategory;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 中间体分类详情VO
 *
 * @author Matai
 * @date 2025-09-02
 */
@AutoMapper(target = IntermediateCategory.class)
@Data
@Schema(name = "IntermediateCategoryDetailVo", description = "中间体分类详情对象")
public class IntermediateCategoryDetailVo {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "类型代号（由类型名称前两字拼音首字母动态解析，非表字段）")
    private String letterCode;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "更新人")
    private Long updateBy;
}