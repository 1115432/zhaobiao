package com.matai.formula.service.impl;

import com.matai.formula.pojo.vo.sheet.FormDocument;
import com.matai.formula.pojo.vo.sheet.SheetCellView;
import com.matai.formula.pojo.vo.sheet.SheetFormView;
import com.matai.formula.pojo.vo.sheet.TemplateBinding;
import com.matai.formula.pojo.vo.sheet.TemplateSheet;
import com.matai.formula.service.ISheetRenderService;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 标准页渲染服务
 */
@Service
public class SheetRenderServiceImpl implements ISheetRenderService {

    @Override
    public SheetFormView render(TemplateSheet template, TemplateBinding binding, FormDocument document) {
        List<List<TemplateSheet.TemplateCell>> cellMatrix = deepCopy(template.getSheetData().getData());
        Map<String, TemplateSheet.MergedCell> mergedCellMap = buildMergedCellMap(template.getSheetData().getMergedCells());

        for (TemplateBinding.BindingRule rule : binding.getBindings()) {
            applyRule(cellMatrix, mergedCellMap, rule, document);
        }

        applySheetOverrides(cellMatrix, document);

        trimTrailingBlankRows(cellMatrix, template.getSheetData().getMergedCells());
        trimTrailingBlankCols(cellMatrix, template.getSheetData().getMergedCells());

        return buildView(template, cellMatrix, mergedCellMap);
    }

    /**
     * 裁掉右侧无文本/公式的列，减少 sheetView 单元格总数（变更清单等模板常带多余空列）。
     */
    private void trimTrailingBlankCols(List<List<TemplateSheet.TemplateCell>> cellMatrix,
                                       List<TemplateSheet.MergedCell> mergedCells) {
        if (cellMatrix == null || cellMatrix.isEmpty()) {
            return;
        }
        int lastCol = 0;
        for (List<TemplateSheet.TemplateCell> row : cellMatrix) {
            for (int c = 0; c < row.size(); c++) {
                if (hasCellTextOrFormula(row.get(c))) {
                    lastCol = Math.max(lastCol, c + 1);
                }
            }
        }
        int mergeRight = 0;
        if (mergedCells != null) {
            for (TemplateSheet.MergedCell m : mergedCells) {
                if (m.getEndCol() != null && m.getEndCol() > mergeRight) {
                    mergeRight = m.getEndCol();
                }
            }
        }
        if (lastCol <= 0 && mergeRight <= 0) {
            return;
        }
        int target = Math.max(lastCol, mergeRight) + 2;
        int width = cellMatrix.get(0).size();
        target = Math.min(target, width);
        target = Math.max(target, 1);
        for (List<TemplateSheet.TemplateCell> row : cellMatrix) {
            while (row.size() > target) {
                row.remove(row.size() - 1);
            }
        }
    }

    /**
     * 部分模板（如变更清单）从 Excel 抽数时带入大量末尾空行，会导致 sheetView 单元格数暴涨、前后端卡死。
     * 在绑定与覆盖应用之后，按「最后有文本/公式的行」与合并区下边界裁掉尾部全空行，并保留少量表尾缓冲。
     */
    private void trimTrailingBlankRows(List<List<TemplateSheet.TemplateCell>> cellMatrix,
                                       List<TemplateSheet.MergedCell> mergedCells) {
        if (cellMatrix == null || cellMatrix.isEmpty()) {
            return;
        }
        int lastWithText = 0;
        for (int r = 0; r < cellMatrix.size(); r++) {
            for (TemplateSheet.TemplateCell c : cellMatrix.get(r)) {
                if (hasCellTextOrFormula(c)) {
                    lastWithText = r + 1;
                    break;
                }
            }
        }
        int mergeBottom = 0;
        if (mergedCells != null) {
            for (TemplateSheet.MergedCell m : mergedCells) {
                if (m.getEndRow() != null && m.getEndRow() > mergeBottom) {
                    mergeBottom = m.getEndRow();
                }
            }
        }
        if (lastWithText <= 0 && mergeBottom <= 0) {
            return;
        }
        int target = Math.max(lastWithText, mergeBottom);
        // 表尾、签核、脚注留白（过大会拖慢前端网格）
        target = target + 5;
        target = Math.min(target, cellMatrix.size());
        target = Math.max(target, 1);
        while (cellMatrix.size() > target) {
            cellMatrix.remove(cellMatrix.size() - 1);
        }
    }

    private static boolean hasCellTextOrFormula(TemplateSheet.TemplateCell c) {
        if (c == null) {
            return false;
        }
        if (c.getFormula() != null && !String.valueOf(c.getFormula()).trim().isEmpty()) {
            return true;
        }
        if (c.getValue() == null) {
            return false;
        }
        return !String.valueOf(c.getValue()).trim().isEmpty();
    }

    private void applySheetOverrides(List<List<TemplateSheet.TemplateCell>> cellMatrix, FormDocument document) {
        Map<String, String> overrides = document.getSheetOverrides();
        if (overrides == null || overrides.isEmpty()) {
            return;
        }
        for (Map.Entry<String, String> e : overrides.entrySet()) {
            int[] rc = parseRowColKey(e.getKey());
            if (rc == null) {
                continue;
            }
            int row = rc[0];
            int col = rc[1];
            if (row < 1 || row > cellMatrix.size()) {
                continue;
            }
            List<TemplateSheet.TemplateCell> line = cellMatrix.get(row - 1);
            if (col < 1 || col > line.size()) {
                continue;
            }
            line.get(col - 1).setValue(e.getValue());
            line.get(col - 1).setFormula(null);
        }
    }

    private int[] parseRowColKey(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        int u = key.indexOf('_');
        if (u <= 0 || u >= key.length() - 1) {
            return null;
        }
        try {
            int row = Integer.parseInt(key.substring(0, u).trim());
            int col = Integer.parseInt(key.substring(u + 1).trim());
            return new int[]{row, col};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void applyRule(List<List<TemplateSheet.TemplateCell>> cellMatrix,
                           Map<String, TemplateSheet.MergedCell> mergedCellMap,
                           TemplateBinding.BindingRule rule,
                           FormDocument document) {
        String type = rule.getType();
        if ("table".equals(type)) {
            applyTableRule(cellMatrix, rule, document);
            return;
        }
        applyTextRule(cellMatrix, mergedCellMap, rule, resolveValue(document, rule.getField(), rule.getFormat()));
    }

    private void applyTextRule(List<List<TemplateSheet.TemplateCell>> cellMatrix,
                               Map<String, TemplateSheet.MergedCell> mergedCellMap,
                               TemplateBinding.BindingRule rule,
                               String value) {
        CellRange range = CellRange.parse(rule.getTarget());
        for (int row = range.startRow; row <= range.endRow; row++) {
            for (int col = range.startCol; col <= range.endCol; col++) {
                TemplateSheet.TemplateCell cell = cellMatrix.get(row - 1).get(col - 1);
                cell.setValue(row == range.startRow && col == range.startCol ? value : "");
                cell.setFormula(null);
            }
        }
        if (range.isSingleCell() && mergedCellMap.containsKey(toCoordinate(range.startRow, range.startCol))) {
            TemplateSheet.TemplateCell cell = cellMatrix.get(range.startRow - 1).get(range.startCol - 1);
            cell.setValue(value);
            cell.setFormula(null);
        }
    }

    @SuppressWarnings("unchecked")
    private void applyTableRule(List<List<TemplateSheet.TemplateCell>> cellMatrix,
                                TemplateBinding.BindingRule rule,
                                FormDocument document) {
        Object rawValue = document.getFields().get(rule.getField());
        if (!(rawValue instanceof List)) {
            return;
        }
        List<Map<String, Object>> rows = (List<Map<String, Object>>) rawValue;
        if (rows.isEmpty()) {
            return;
        }
        CellRange range = CellRange.parse(rule.getTarget());
        List<String> columns = rule.getColumns();
        if (columns == null || columns.isEmpty()) {
            return;
        }
        int maxRows = rule.getMaxRows() == null ? (range.endRow - range.startRow + 1) : Math.min(rule.getMaxRows(), range.endRow - range.startRow + 1);
        int width = range.endCol - range.startCol + 1;
        for (int rowIndex = 0; rowIndex < maxRows && rowIndex < rows.size(); rowIndex++) {
            Map<String, Object> rowData = rows.get(rowIndex);
            int targetRow = range.startRow + rowIndex;
            for (int colIndex = 0; colIndex < width && colIndex < columns.size(); colIndex++) {
                int targetCol = range.startCol + colIndex;
                TemplateSheet.TemplateCell cell = cellMatrix.get(targetRow - 1).get(targetCol - 1);
                Object value = rowData.get(columns.get(colIndex));
                cell.setValue(value == null ? "" : String.valueOf(value));
                cell.setFormula(null);
            }
        }
    }

    private SheetFormView buildView(TemplateSheet template,
                                    List<List<TemplateSheet.TemplateCell>> cellMatrix,
                                    Map<String, TemplateSheet.MergedCell> mergedCellMap) {
        SheetFormView view = new SheetFormView();
        view.setMaxRow(cellMatrix.size());
        Integer tplMaxCol = template.getSheetData().getMaxCol();
        int inferredCol = cellMatrix.isEmpty() ? 0 : cellMatrix.get(0).size();
        view.setMaxCol(tplMaxCol != null ? Math.min(tplMaxCol, inferredCol) : inferredCol);

        for (int row = 0; row < cellMatrix.size(); row++) {
            List<TemplateSheet.TemplateCell> line = cellMatrix.get(row);
            for (int col = 0; col < line.size(); col++) {
                SheetCellView cellView = new SheetCellView();
                cellView.setRow(row + 1);
                cellView.setCol(col + 1);
                cellView.setValue(toStringValue(line.get(col).getValue()));
                cellView.setFont(sanitizeFontForView(line.get(col).getFont()));
                cellView.setFill(sanitizeFillForView(line.get(col).getFill()));
                cellView.setAlignment(line.get(col).getAlignment());
                cellView.setBorder(line.get(col).getBorder());
                TemplateSheet.MergedCell mergedCell = mergedCellMap.get(toCoordinate(row + 1, col + 1));
                if (mergedCell != null) {
                    cellView.setRowSpan(mergedCell.getEndRow() - mergedCell.getStartRow() + 1);
                    cellView.setColSpan(mergedCell.getEndCol() - mergedCell.getStartCol() + 1);
                }
                view.getCells().add(cellView);
            }
        }
        return view;
    }

    /**
     * 模板抽取脚本误将校验错误信息写入 JSON 时，输出中不应携带非法占位串。
     */
    private static boolean isCorruptColorToken(String value) {
        return value != null && value.contains("Values must be of type");
    }

    private TemplateSheet.CellFont sanitizeFontForView(TemplateSheet.CellFont src) {
        if (src == null) {
            return null;
        }
        if (!isCorruptColorToken(src.getColor())) {
            return src;
        }
        TemplateSheet.CellFont copy = new TemplateSheet.CellFont();
        copy.setName(src.getName());
        copy.setSize(src.getSize());
        copy.setBold(src.getBold());
        copy.setItalic(src.getItalic());
        copy.setUnderline(src.getUnderline());
        copy.setColor(null);
        return copy;
    }

    private TemplateSheet.CellFill sanitizeFillForView(TemplateSheet.CellFill src) {
        if (src == null) {
            return null;
        }
        if (!isCorruptColorToken(src.getFgColor()) && !isCorruptColorToken(src.getBgColor())) {
            return src;
        }
        TemplateSheet.CellFill copy = new TemplateSheet.CellFill();
        copy.setFgColor(isCorruptColorToken(src.getFgColor()) ? null : src.getFgColor());
        copy.setBgColor(isCorruptColorToken(src.getBgColor()) ? null : src.getBgColor());
        copy.setPatternType(src.getPatternType());
        return copy;
    }

    private Map<String, TemplateSheet.MergedCell> buildMergedCellMap(List<TemplateSheet.MergedCell> mergedCells) {
        Map<String, TemplateSheet.MergedCell> map = new HashMap<>();
        for (TemplateSheet.MergedCell mergedCell : mergedCells) {
            map.put(toCoordinate(mergedCell.getStartRow(), mergedCell.getStartCol()), mergedCell);
        }
        return map;
    }

    private String resolveValue(FormDocument document, String fieldPath, String format) {
        Object rawValue;
        if (fieldPath.startsWith("footer.")) {
            rawValue = resolveFooterValue(document, fieldPath.substring("footer.".length()));
        } else if (fieldPath.contains(".")) {
            String[] parts = fieldPath.split("\\.");
            if (parts.length == 2 && document.getSignoff().containsKey(parts[0])) {
                FormDocument.SignoffValue signoffValue = document.getSignoff().get(parts[0]);
                rawValue = "name".equals(parts[1]) ? signoffValue.getName() : signoffValue.getDate();
            } else {
                rawValue = document.getFields().get(fieldPath);
            }
        } else {
            rawValue = document.getFields().get(fieldPath);
        }
        if (rawValue == null) {
            return "";
        }
        return String.valueOf(rawValue);
    }

    private Object resolveFooterValue(FormDocument document, String footerField) {
        FormDocument.FooterValue footer = document.getFooter();
        if (footer == null) {
            return "";
        }
        switch (footerField) {
            case "fileCode":
                return footer.getFileCode();
            case "tplVersion":
                return footer.getTplVersion();
            case "fileCodeVersion":
                return footer.getFileCodeVersion();
            case "retentionYears":
                return footer.getRetentionYears() == null ? "" : footer.getRetentionYears() + "年";
            case "remark":
                return footer.getRemark();
            default:
                return "";
        }
    }

    private List<List<TemplateSheet.TemplateCell>> deepCopy(List<List<TemplateSheet.TemplateCell>> data) {
        List<List<TemplateSheet.TemplateCell>> copy = new ArrayList<>();
        for (List<TemplateSheet.TemplateCell> row : data) {
            List<TemplateSheet.TemplateCell> newRow = new ArrayList<>();
            for (TemplateSheet.TemplateCell cell : row) {
                TemplateSheet.TemplateCell clone = new TemplateSheet.TemplateCell();
                clone.setValue(cell.getValue());
                clone.setFormula(cell.getFormula());
                clone.setFill(cell.getFill());
                clone.setFont(cell.getFont());
                clone.setAlignment(cell.getAlignment());
                clone.setBorder(cell.getBorder());
                clone.setNumberFormat(cell.getNumberFormat());
                newRow.add(clone);
            }
            copy.add(newRow);
        }
        return copy;
    }

    private String toStringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String toCoordinate(int row, int col) {
        return row + ":" + col;
    }

    private static class CellRange {
        private final int startRow;
        private final int startCol;
        private final int endRow;
        private final int endCol;

        private CellRange(int startRow, int startCol, int endRow, int endCol) {
            this.startRow = startRow;
            this.startCol = startCol;
            this.endRow = endRow;
            this.endCol = endCol;
        }

        static CellRange parse(String target) {
            String[] parts = target.split(":");
            int[] start = parseCell(parts[0]);
            int[] end = parts.length > 1 ? parseCell(parts[1]) : start;
            return new CellRange(start[0], start[1], end[0], end[1]);
        }

        boolean isSingleCell() {
            return startRow == endRow && startCol == endCol;
        }

        private static int[] parseCell(String coordinate) {
            String upper = coordinate.toUpperCase(Locale.ROOT);
            int splitIndex = 0;
            while (splitIndex < upper.length() && Character.isLetter(upper.charAt(splitIndex))) {
                splitIndex++;
            }
            String colPart = upper.substring(0, splitIndex);
            String rowPart = upper.substring(splitIndex);
            int col = 0;
            for (int i = 0; i < colPart.length(); i++) {
                col = col * 26 + (colPart.charAt(i) - 'A' + 1);
            }
            return new int[]{Integer.parseInt(rowPart), col};
        }
    }
}
