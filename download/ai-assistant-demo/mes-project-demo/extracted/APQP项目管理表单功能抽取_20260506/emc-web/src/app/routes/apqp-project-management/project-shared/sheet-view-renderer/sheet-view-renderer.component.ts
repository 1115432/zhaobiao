import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges
} from '@angular/core';
import {
  SheetCellView,
  SheetFormView
} from '../../project-category-flow/interface';

/** 与 Excel 导出原型对齐的列宽比例（百分比，合计 100） */
const APQP_COLUMN_PRESETS: Record<string, number[]> = {
  /** 市场调研报告 A–G：左侧标签略窄，中部与右侧内容区略宽 */
  market_research_report: [10, 14, 14, 14, 14, 17, 17],
  /** 新产品制造可行性 A–I：多列信息区均衡分配 */
  manufacturing_feasibility: [8, 10, 10, 11, 11, 12, 12, 13, 13],
  /** 新产品开发立项申请 A–K：前两列较窄，签核与右侧略宽 */
  project_application: [5, 8, 8, 9, 9, 9, 10, 10, 10, 11, 11],
  /** B-5 反馈、评估和纠正措施 A–H（与 092 原型 8 列对齐） */
  feedback_assessment_corrective: [12, 13, 12, 13, 12, 13, 12, 13]
};

@Component({
  selector: 'app-sheet-view-renderer',
  templateUrl: './sheet-view-renderer.component.html',
  styleUrls: ['./sheet-view-renderer.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class SheetViewRendererComponent implements OnChanges {

  @Input() sheetView: SheetFormView | null = null;

  /** 与模板 pageKey 一致时启用原型列宽比例（见 APQP_COLUMN_PRESETS） */
  @Input() pageKey: string | null = null;

  /** 仅渲染指定行区间（含端点，1-based），与模板行号一致；用于标准页预览中替换中间区块 */
  @Input() rowWindow: { from: number; to: number } | null = null;

  /** 为 true 时锚格渲染为可编辑框，修改写入 sheetOverrides（键：行_列） */
  @Input() editable = false;

  /** 与 FormDocument.sheetOverrides / formValues._sheetOverrides 对应 */
  @Input() sheetOverrides: Record<string, string> = {};

  /** 只读单元格范围，格式与 binding target 一致，如 A1:C3 */
  @Input() readonlyTargets: string[] = [];

  @Output() sheetOverridesChange = new EventEmitter<Record<string, string>>();

  rows: number[] = [];
  cols: number[] = [];
  /** 可编辑时仅一格为 textarea，其余为轻量 div，避免数千 NgModel */
  activeEditKey: string | null = null;

  private readonly colorPattern = /^[0-9a-fA-F]{6,8}$/;

  private cellMap = new Map<string, SheetCellView>();
  private coveredCellSet = new Set<string>();
  private readonlyCellSet = new Set<string>();
  /** 锚格样式缓存，避免 *ngFor 每次 CD 为每格 new 对象 */
  private cellStyleByPos = new Map<string, Record<string, string>>();

  constructor(private cdr: ChangeDetectorRef) {}

  /** 与 doc/pages 原型一致：横向滚动 + 接近 A4 横版阅读宽度 */
  get tableMinWidthPx(): number {
    const mc = this.sheetView?.maxCol || 0;
    const base = Math.max(960, mc * 88);
    if (this.useApqpProportionalLayout) {
      return Math.max(1020, base);
    }
    return Math.max(720, mc * 80);
  }

  /** 当前 sheet 列数与预设一致时启用固定列宽比例 */
  get useApqpProportionalLayout(): boolean {
    return this.columnPercents.length > 0;
  }

  get columnPercents(): number[] {
    const mc = this.sheetView?.maxCol || 0;
    const pk = this.pageKey?.trim();
    if (!pk || mc <= 0) {
      return [];
    }
    const preset = APQP_COLUMN_PRESETS[pk];
    if (!preset || preset.length !== mc) {
      return [];
    }
    const sum = preset.reduce((a, b) => a + b, 0);
    if (Math.abs(sum - 100) > 0.01) {
      return [];
    }
    return preset;
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes.sheetView || changes.rowWindow) {
      this.rebuildMatrix();
    }
    if (changes.editable && !this.editable) {
      this.activeEditKey = null;
    }
    if (changes.sheetOverrides || changes.pageKey || changes.readonlyTargets) {
      this.rebuildReadonlyCells();
      this.cdr.markForCheck();
    }
  }

  getCell(row: number, col: number): SheetCellView | undefined {
    return this.cellMap.get(this.toKey(row, col));
  }

  trackByNumber(index: number, value: number): number {
    return value;
  }

  isCovered(row: number, col: number): boolean {
    return this.coveredCellSet.has(this.toKey(row, col));
  }

  isCellReadonly(row: number, col: number): boolean {
    return this.readonlyCellSet.has(this.toKey(row, col));
  }

  getCellText(cell?: SheetCellView): string {
    if (!cell || cell.value == null) {
      return '';
    }
    return String(cell.value);
  }

  cellOverrideKey(row: number, col: number): string {
    return `${row}_${col}`;
  }

  getCellEditValue(row: number, col: number, cell?: SheetCellView): string {
    const key = this.cellOverrideKey(row, col);
    if (this.sheetOverrides && Object.prototype.hasOwnProperty.call(this.sheetOverrides, key)) {
      return this.sheetOverrides[key];
    }
    return this.getCellText(cell);
  }

  onCellEdit(row: number, col: number, value: string): void {
    const key = this.cellOverrideKey(row, col);
    const next = { ...(this.sheetOverrides || {}), [key]: value };
    this.sheetOverridesChange.emit(next);
    this.cdr.markForCheck();
  }

  onCellEditMaybe(row: number, col: number, value: string): void {
    if (!this.editable || this.isCellReadonly(row, col)) {
      return;
    }
    this.onCellEdit(row, col, value);
  }

  isActiveEdit(row: number, col: number): boolean {
    return this.editable && !this.isCellReadonly(row, col) && this.activeEditKey === this.cellOverrideKey(row, col);
  }

  beginCellEdit(row: number, col: number): void {
    if (!this.editable || this.isCellReadonly(row, col)) {
      return;
    }
    this.activeEditKey = this.cellOverrideKey(row, col);
    this.cdr.detectChanges();
    const id = `sheet-cell-ta-${row}-${col}`;
    requestAnimationFrame(() => {
      const el = document.getElementById(id) as HTMLTextAreaElement | null;
      el?.focus();
      el?.select();
    });
  }

  onEditBlur(row: number, col: number, ev: FocusEvent): void {
    const ta = ev.target as HTMLTextAreaElement;
    if (ta) {
      this.onCellEdit(row, col, ta.value);
    }
    this.activeEditKey = null;
    this.cdr.markForCheck();
  }

  getTdStyle(row: number, col: number): Record<string, string> {
    return this.cellStyleByPos.get(this.toKey(row, col)) || {};
  }

  private buildCellStyles(cell?: SheetCellView): Record<string, string> {
    const styles: Record<string, string> = {};
    if (!cell) {
      return styles;
    }

    if (cell.font?.name) {
      styles['font-family'] = cell.font.name;
    }
    if (cell.font?.size) {
      styles['font-size'] = `${cell.font.size}pt`;
    }
    if (cell.font?.bold) {
      styles['font-weight'] = 'bold';
    } else {
      styles['font-weight'] = 'normal';
    }
    if (cell.font?.italic) {
      styles['font-style'] = 'italic';
    }
    if (cell.font?.underline) {
      styles['text-decoration'] = 'underline';
    }

    const fontColor = this.excelRgbToCssColor(cell.font?.color);
    if (fontColor) {
      styles.color = fontColor;
    }

    const fillColor = this.excelRgbToCssColor(cell.fill?.fgColor, true);
    if (fillColor) {
      // 模板/快照中 Excel 黄色填充 FFFFFF00 → #ffff00，产品要求统一为白底
      styles['background-color'] = this.normalizeSheetFillToWhite(fillColor);
    }

    const h = cell.alignment?.horizontal;
    if (h === 'center' || h === 'centerContinuous') {
      styles['text-align'] = 'center';
    } else if (h === 'right') {
      styles['text-align'] = 'right';
    } else if (h === 'left' || h === 'justify') {
      styles['text-align'] = 'left';
    }

    if (cell.alignment?.vertical === 'center' || cell.alignment?.vertical === 'middle') {
      styles['vertical-align'] = 'middle';
    } else if (cell.alignment?.vertical === 'top') {
      styles['vertical-align'] = 'top';
    } else if (cell.alignment?.vertical === 'bottom') {
      styles['vertical-align'] = 'bottom';
    }

    if (cell.alignment?.wrapText) {
      styles['white-space'] = 'pre-wrap';
    }

    this.applyBorder(styles, 'top', cell.border?.top);
    this.applyBorder(styles, 'right', cell.border?.right);
    this.applyBorder(styles, 'bottom', cell.border?.bottom);
    this.applyBorder(styles, 'left', cell.border?.left);

    return styles;
  }

  private rebuildMatrix(): void {
    this.rows = [];
    this.cols = [];
    this.cellMap.clear();
    this.coveredCellSet.clear();
    this.cellStyleByPos.clear();
    this.activeEditKey = null;

    if (!this.sheetView) {
      return;
    }

    const maxR = this.sheetView.maxRow || 0;
    const from = this.rowWindow?.from ?? 1;
    const to = this.rowWindow?.to ?? maxR;
    this.rows = [];
    for (let r = Math.max(1, from); r <= Math.min(to, maxR); r++) {
      this.rows.push(r);
    }
    this.cols = Array.from({ length: this.sheetView.maxCol || 0 }, (_, index) => index + 1);

    (this.sheetView.cells || []).forEach(cell => {
      let eff = cell;
      if (this.rowWindow) {
        const winFrom = this.rowWindow.from;
        const winTo = this.rowWindow.to;
        if (cell.row >= winFrom && cell.row <= winTo) {
          const rs = cell.rowSpan || 1;
          const bottom = cell.row + rs - 1;
          if (bottom > winTo) {
            eff = { ...cell, rowSpan: winTo - cell.row + 1 };
          }
        }
      }
      this.cellMap.set(this.toKey(eff.row, eff.col), eff);
      const rowSpan = eff.rowSpan || 1;
      const colSpan = eff.colSpan || 1;
      for (let row = eff.row; row < eff.row + rowSpan; row++) {
        for (let col = eff.col; col < eff.col + colSpan; col++) {
          if (row === eff.row && col === eff.col) {
            continue;
          }
          this.coveredCellSet.add(this.toKey(row, col));
        }
      }
    });

    for (const row of this.rows) {
      for (const col of this.cols) {
        if (this.isCovered(row, col)) {
          continue;
        }
        const key = this.toKey(row, col);
        this.cellStyleByPos.set(key, this.buildCellStyles(this.getCell(row, col)));
      }
    }
    this.rebuildReadonlyCells();
  }

  private applyBorder(styles: Record<string, string>, side: string, value?: string): void {
    if (value && value.toLowerCase() !== 'none') {
      styles[`border-${side}`] = '1px solid #000';
    }
  }

  /**
   * Excel / openpyxl 导出：6 位 RGB 或 8 位 ARGB；模板里无效占位串需忽略。
   * 填充色为全 0 时表示无填充，不套底色。
   */
  /** Excel 纯黄填充在界面统一显示为白底（与模板批量修正一致，并覆盖历史快照） */
  private normalizeSheetFillToWhite(cssColor: string): string {
    const c = cssColor.trim().toLowerCase();
    if (c === '#ffff00' || c === '#ff0') {
      return '#ffffff';
    }
    return cssColor;
  }

  private excelRgbToCssColor(raw?: string, isFill: boolean = false): string | null {
    if (!raw) {
      return null;
    }
    const s = raw.trim();
    if (!this.colorPattern.test(s)) {
      return null;
    }
    if (isFill && /^0+$/.test(s)) {
      return null;
    }
    if (s.length === 8) {
      return `#${s.slice(2)}`;
    }
    return `#${s}`;
  }

  private toKey(row: number, col: number): string {
    return `${row}:${col}`;
  }

  private rebuildReadonlyCells(): void {
    this.readonlyCellSet.clear();
    if (!this.readonlyTargets || this.readonlyTargets.length === 0) {
      return;
    }
    for (const target of this.readonlyTargets) {
      if (!target) {
        continue;
      }
      const range = this.parseRange(target);
      for (let row = range.startRow; row <= range.endRow; row++) {
        if (this.rowWindow && (row < this.rowWindow.from || row > this.rowWindow.to)) {
          continue;
        }
        for (let col = range.startCol; col <= range.endCol; col++) {
          this.readonlyCellSet.add(this.toKey(row, col));
        }
      }
    }
  }

  private parseRange(target: string): { startRow: number; startCol: number; endRow: number; endCol: number } {
    const parts = target.split(':');
    const start = this.parseCell(parts[0]);
    const end = parts.length > 1 ? this.parseCell(parts[1]) : start;
    return {
      startRow: start.row,
      startCol: start.col,
      endRow: end.row,
      endCol: end.col
    };
  }

  private parseCell(coordinate: string): { row: number; col: number } {
    const upper = coordinate.toUpperCase();
    let splitIndex = 0;
    while (splitIndex < upper.length && /[A-Z]/.test(upper.charAt(splitIndex))) {
      splitIndex++;
    }
    const colPart = upper.substring(0, splitIndex);
    const rowPart = upper.substring(splitIndex);
    let col = 0;
    for (let i = 0; i < colPart.length; i++) {
      col = col * 26 + (colPart.charCodeAt(i) - 64);
    }
    return { row: Number(rowPart), col };
  }
}
