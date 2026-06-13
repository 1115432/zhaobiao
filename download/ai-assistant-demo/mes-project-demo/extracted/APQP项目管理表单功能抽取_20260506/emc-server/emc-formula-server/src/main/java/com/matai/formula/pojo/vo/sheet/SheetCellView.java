package com.matai.formula.pojo.vo.sheet;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 单元格视图
 */
@Data
@Schema(description = "单元格视图")
public class SheetCellView {

    @Schema(description = "行号，从1开始")
    private Integer row;

    @Schema(description = "列号，从1开始")
    private Integer col;

    @Schema(description = "单元格值")
    private String value;

    @Schema(description = "合并行数")
    private Integer rowSpan;

    @Schema(description = "合并列数")
    private Integer colSpan;

    private TemplateSheet.CellFont font;

    private TemplateSheet.CellFill fill;

    private TemplateSheet.CellAlignment alignment;

    private TemplateSheet.CellBorder border;
}
