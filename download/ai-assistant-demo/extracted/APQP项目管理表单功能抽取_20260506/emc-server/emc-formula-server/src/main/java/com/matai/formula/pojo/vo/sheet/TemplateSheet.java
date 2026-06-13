package com.matai.formula.pojo.vo.sheet;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 标准页模板
 */
@Data
public class TemplateSheet {

    private String sheetName;

    private SheetData sheetData;

    @Data
    public static class SheetData {
        private List<List<TemplateCell>> data = new ArrayList<>();

        @JsonProperty("merged_cells")
        private List<MergedCell> mergedCells = new ArrayList<>();

        @JsonProperty("max_row")
        private Integer maxRow;

        @JsonProperty("max_col")
        private Integer maxCol;
    }

    @Data
    public static class TemplateCell {
        private Object value;
        private Object formula;
        private CellFill fill;
        private CellFont font;
        private CellAlignment alignment;
        private CellBorder border;

        @JsonProperty("number_format")
        private String numberFormat;
    }

    @Data
    public static class MergedCell {
        private String range;

        @JsonProperty("start_row")
        private Integer startRow;

        @JsonProperty("start_col")
        private Integer startCol;

        @JsonProperty("end_row")
        private Integer endRow;

        @JsonProperty("end_col")
        private Integer endCol;
    }

    @Data
    public static class CellFill {
        private String fgColor;
        private String bgColor;
        private String patternType;
    }

    @Data
    public static class CellFont {
        private String name;
        private Integer size;
        private Boolean bold;
        private Boolean italic;
        private String underline;
        private String color;
    }

    @Data
    public static class CellAlignment {
        private String horizontal;
        private String vertical;
        private Boolean wrapText;
        private Integer textRotation;
    }

    @Data
    public static class CellBorder {
        private String left;
        private String right;
        private String top;
        private String bottom;
    }
}
