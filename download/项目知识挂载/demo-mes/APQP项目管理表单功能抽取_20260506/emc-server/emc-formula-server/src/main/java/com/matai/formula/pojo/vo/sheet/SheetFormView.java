package com.matai.formula.pojo.vo.sheet;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 标准页视图
 */
@Data
@Schema(description = "标准页视图")
public class SheetFormView {

    @Schema(description = "最大行数")
    private Integer maxRow;

    @Schema(description = "最大列数")
    private Integer maxCol;

    @Schema(description = "单元格集合")
    private List<SheetCellView> cells = new ArrayList<>();
}
