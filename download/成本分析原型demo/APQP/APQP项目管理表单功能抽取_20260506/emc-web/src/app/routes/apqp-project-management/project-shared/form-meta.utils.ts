import {
  FormFieldVO,
  FormSectionVO,
  RowItemVO,
  TableColumnVO
} from '../project-category-flow/interface';

export function isGridLayout(section: FormSectionVO): boolean {
  return section.layout === 'grid';
}

export function getGridColumns(section: FormSectionVO): number {
  return section.columns || 2;
}

export function getFieldColSpan(field: FormFieldVO, section: FormSectionVO): number {
  if (field.colSpan) {
    return field.colSpan;
  }
  if (field.type === 'textarea' || field.type === 'richtext' || field.type === 'table' || field.type === 'dev_experience') {
    return getGridColumns(section);
  }
  return 1;
}

export function getTableRows(field: FormFieldVO): any[] {
  if (field.rowItems && field.rowItems.length > 0) {
    return field.rowItems.map((item, index) => ({ _index: index, _item: item }));
  }
  if (field.table?.defaultRows && field.table.defaultRows.length > 0) {
    return field.table.defaultRows;
  }
  return [{}];
}

export function hasMultiHeaderRows(field: FormFieldVO): boolean {
  return !!(field.table?.headerRows && field.table.headerRows.length > 0);
}

export function getRowItemColumnIndex(field: FormFieldVO): number {
  const columns = field.table?.columns || [];
  const keyPriority = ['criteria', 'item', 'stageName'];
  const labelPriority = ['一般风险准则', '检查项', '阶段'];
  for (const key of keyPriority) {
    const foundIndex = columns.findIndex((col) => col.key === key);
    if (foundIndex >= 0) {
      return foundIndex;
    }
  }
  for (const label of labelPriority) {
    const foundIndex = columns.findIndex((col) => col.label === label);
    if (foundIndex >= 0) {
      return foundIndex;
    }
  }
  return 0;
}

export function isSequenceColumn(column: TableColumnVO): boolean {
  return column.key === 'seq' || column.label === '序号';
}

export function getRowItemText(item: string | RowItemVO): string {
  return typeof item === 'string' ? item : item.text;
}

export function getRowItemStyle(item: string | RowItemVO): Record<string, string> {
  if (typeof item === 'string') {
    return {};
  }
  const style: Record<string, string> = {};
  if (item.style?.color) {
    style['color'] = item.style.color;
  }
  if (item.style?.fontWeight) {
    style['font-weight'] = item.style.fontWeight;
  }
  if (item.style?.fontStyle) {
    style['font-style'] = item.style.fontStyle;
  }
  if (item.style?.textDecoration) {
    style['text-decoration'] = item.style.textDecoration;
  }
  return style;
}

export function getRowItem(field: FormFieldVO, index: number): string | RowItemVO | undefined {
  return field.rowItems?.[index];
}

export function getFieldPlaceholder(field: FormFieldVO): string {
  if (field.placeholder) {
    return field.placeholder;
  }
  switch (field.type) {
    case 'text':
    case 'textarea':
    case 'richtext':
      return '（填写）';
    case 'date':
      return '____-__-__';
    case 'number':
      return '（数值）';
    case 'department':
      return '（选择部门）';
    case 'user':
      return '（选择人员）';
    case 'select':
      return '（请选择）';
    case 'boolean':
      return '是/否';
    case 'signoff':
      return '';
    case 'attachment':
      return '（上传附件）';
    default:
      return '';
  }
}

export function getFieldTypeLabel(type: string): string {
  const typeMap: Record<string, string> = {
    'text': '文本',
    'textarea': '多行文本',
    'richtext': '富文本',
    'date': '日期',
    'number': '数值',
    'boolean': '是/否',
    'select': '下拉选择',
    'department': '部门',
    'user': '人员',
    'signoff': '签核',
    'table': '表格',
    'static_text': '说明文字',
    'attachment': '附件',
    'tristate': '是/否/N/A'
  };
  return typeMap[type] || type;
}

export function getTextareaRows(field: FormFieldVO): number {
  return field.rows || 4;
}
