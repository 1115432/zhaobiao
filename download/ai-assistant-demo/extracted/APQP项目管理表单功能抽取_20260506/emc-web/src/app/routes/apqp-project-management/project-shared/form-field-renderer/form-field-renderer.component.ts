import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  EventEmitter,
  Input,
  Output
} from '@angular/core';
import {
  FormMetaVO,
  FormSectionVO,
  FormFieldVO,
  RowItemVO,
  TableColumnVO
} from '../../project-category-flow/interface';
import * as U from '../form-meta.utils';

/** Grid 紧凑行允许的字段类型；单独别名以满足 tslint array-type（array-simple） */
type SheetCompactFieldType = FormFieldVO['type'];

export type FormRendererMode = 'preview' | 'edit' | 'view';

@Component({
  selector: 'app-form-field-renderer',
  templateUrl: './form-field-renderer.component.html',
  styleUrls: ['./form-field-renderer.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FormFieldRendererComponent {

  @Input() formMeta: FormMetaVO | null = null;
  @Input() mode: FormRendererMode = 'preview';
  @Input() formValues: Record<string, any> = {};
  /** 嵌入标准页预览时隐藏章节 h4，避免与表内标题重复 */
  @Input() hideSectionChrome = false;
  /**
   * 与 doc/pages 下标准页 HTML 一致：宋体 11pt、#ccc 单元格线、标题行等（任务抽屉内 meta 表单）
   */
  @Input() sheetPageStyle = false;
  /** 为 false 时不渲染顶部表单名称（嵌入 sheet 片段时避免重复） */
  @Input() sheetTitleVisible = true;
  @Output() formValuesChange = new EventEmitter<Record<string, any>>();

  private tableRowsCache = new Map<string, any[]>();

  constructor(private cdr: ChangeDetectorRef) {}

  get isPreview(): boolean {
    return this.mode === 'preview';
  }

  get isEditable(): boolean {
    return this.mode === 'edit';
  }

  get isDisabled(): boolean {
    return this.mode !== 'edit';
  }

  get isReadonly(): boolean {
    return this.mode === 'view';
  }

  isFieldReadonly(field: FormFieldVO): boolean {
    return field.readonly === true || this.isReadonly;
  }

  isFieldDisabled(field: FormFieldVO): boolean {
    return field.readonly === true || this.isDisabled;
  }

  getCharCount(key: string): number {
    const val = this.formValues[key];
    return val ? String(val).length : 0;
  }

  trackBySection(index: number, section: FormSectionVO): string {
    return section.id || index.toString();
  }

  trackByField(index: number, field: FormFieldVO): string {
    return field.key;
  }

  setFieldValue(key: string, value: any): void {
    this.formValues[key] = value;
    this.formValuesChange.emit(this.formValues);
  }

  getFieldPlaceholder(field: FormFieldVO): string {
    if (this.isPreview) {
      return U.getFieldPlaceholder(field);
    }
    switch (field.type) {
      case 'department':
        return field.placeholder || '选择部门';
      case 'user':
        return field.placeholder || '选择人员';
      default:
        return field.placeholder || '请输入';
    }
  }

  getDatePlaceholder(field: FormFieldVO): string {
    return this.isPreview ? '____-__-__' : (field.placeholder || '请选择日期');
  }

  isGridLayout(section: FormSectionVO): boolean {
    return U.isGridLayout(section);
  }

  getGridColumns(section: FormSectionVO): number {
    return U.getGridColumns(section);
  }

  getFieldColSpan(field: FormFieldVO, section: FormSectionVO): number {
    return U.getFieldColSpan(field, section);
  }

  sheetFieldClassMap(field: FormFieldVO, section: FormSectionVO): Record<string, boolean> {
    if (!this.sheetPageStyle) {
      return {};
    }
    const grid = this.isGridLayout(section);
    const compact = grid && this.isSheetCompactRowField(field, section);
    return {
      'form-field--sheet-compact': compact,
      'form-field--sheet-grid-block': grid && !compact,
      'form-field--sheet-vertical': !grid
    };
  }

  /** Grid 区内与 Excel 一致：标签与控件同一行（非通栏字段） */
  isSheetCompactRowField(field: FormFieldVO, section: FormSectionVO): boolean {
    if (!this.sheetPageStyle || !this.isGridLayout(section)) {
      return false;
    }
    const cols = this.getGridColumns(section);
    const span = this.getFieldColSpan(field, section);
    if (span >= cols) {
      return false;
    }
    const compactTypes: SheetCompactFieldType[] = [
      'text',
      'date',
      'number',
      'select',
      'department',
      'user',
      'boolean',
      'tristate'
    ];
    return compactTypes.includes(field.type);
  }

  getSectionTitle(section: FormSectionVO): string {
    if (section.prefix) {
      return `${section.prefix}. ${section.title}`;
    }
    return section.title;
  }

  /** 开发经验表格首行自带标题，避免与章节 h4 重复 */
  shouldHideSectionTitle(section: FormSectionVO): boolean {
    const fields = section.fields || [];
    return fields.length === 1 && fields[0].type === 'dev_experience';
  }

  /** 是否有现有技术：null 表示未选，用 meta 默认 hasExistingTechValue */
  devExpTriState(field: FormFieldVO, kind: 'top' | 'bottom'): boolean | null {
    const suffix = kind === 'top' ? '_hasExistingTech' : '_bottomCheck';
    const v = this.formValues[field.key + suffix];
    if (v === true) {
      return true;
    }
    if (v === false) {
      return false;
    }
    const d = kind === 'top'
      ? field.devExperience?.hasExistingTechValue
      : field.devExperience?.bottomCheckValue;
    if (d === 'yes') {
      return true;
    }
    if (d === 'no') {
      return false;
    }
    return null;
  }

  getDevExpHeaderText(field: FormFieldVO, column: 'product' | 'change'): string {
    const keySuffix = column === 'product' ? '_product' : '_change';
    const raw = this.formValues[field.key + keySuffix];
    if (raw != null && String(raw).trim() !== '') {
      return String(raw);
    }
    if (column === 'product') {
      return field.devExperience?.existingProductValue || '（填写）';
    }
    return field.devExperience?.changePointValue || '（填写）';
  }

  getTextareaRows(field: FormFieldVO): number {
    return U.getTextareaRows(field);
  }

  getFieldTypeLabel(type: string): string {
    return U.getFieldTypeLabel(type);
  }

  getTableRows(field: FormFieldVO): any[] {
    const cacheKey = field.key;
    if (!this.tableRowsCache.has(cacheKey)) {
      this.tableRowsCache.set(cacheKey, U.getTableRows(field));
    }
    return this.tableRowsCache.get(cacheKey) || [];
  }

  hasMultiHeaderRows(field: FormFieldVO): boolean {
    return U.hasMultiHeaderRows(field);
  }

  getRowItemColumnIndex(field: FormFieldVO): number {
    return U.getRowItemColumnIndex(field);
  }

  isSequenceColumn(column: TableColumnVO): boolean {
    return U.isSequenceColumn(column);
  }

  getRowItemText(item: string | RowItemVO): string {
    return U.getRowItemText(item);
  }

  getRowItemStyle(item: string | RowItemVO): Record<string, string> {
    return U.getRowItemStyle(item);
  }

  getRowItem(field: FormFieldVO, index: number): string | RowItemVO | undefined {
    return U.getRowItem(field, index);
  }

  getTableCellValue(fieldKey: string, rowIndex: number, colKey: string): any {
    const tableKey = '_table_' + fieldKey;
    if (!this.formValues[tableKey] || !this.formValues[tableKey][rowIndex]) {
      return '';
    }
    return this.formValues[tableKey][rowIndex][colKey] || '';
  }

  setTableCellValue(fieldKey: string, rowIndex: number, colKey: string, value: any): void {
    const tableKey = '_table_' + fieldKey;
    if (!this.formValues[tableKey]) {
      this.formValues[tableKey] = [];
    }
    if (!this.formValues[tableKey][rowIndex]) {
      this.formValues[tableKey][rowIndex] = {};
    }
    this.formValues[tableKey][rowIndex][colKey] = value;
    this.formValuesChange.emit(this.formValues);
  }

  addTableRow(field: FormFieldVO): void {
    const tableKey = '_table_' + field.key;
    if (!this.formValues[tableKey]) {
      this.formValues[tableKey] = [];
    }
    this.formValues[tableKey].push({});
    this.tableRowsCache.delete(field.key);
    this.cdr.detectChanges();
  }

  getDevExperienceItems(fieldKey: string): any[] {
    if (!this.formValues[fieldKey]) {
      this.formValues[fieldKey] = [
        { label: '', checked: false, description: '' },
        { label: '', checked: false, description: '' },
        { label: '', checked: false, description: '' }
      ];
    }
    return this.formValues[fieldKey];
  }

  /** 预览/只读：优先展示已保存行，否则用模板默认行 */
  getDevExperienceDisplayItems(field: FormFieldVO): Array<{ label?: string; checked?: boolean; description?: string }> {
    const fromForm = this.formValues[field.key];
    if (Array.isArray(fromForm) && fromForm.length > 0) {
      return fromForm;
    }
    return field.devExperience?.items || [];
  }

  setDevExperienceItem(fieldKey: string, index: number, prop: string, value: any): void {
    if (!this.formValues[fieldKey]) {
      this.formValues[fieldKey] = [];
    }
    if (!this.formValues[fieldKey][index]) {
      this.formValues[fieldKey][index] = { label: '', checked: false, description: '' };
    }
    this.formValues[fieldKey][index][prop] = value;
    this.formValuesChange.emit(this.formValues);
  }
}
