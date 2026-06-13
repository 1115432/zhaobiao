/**
 * 项目分类与流程配置接口定义
 * 对接后端 /api/emc-apqp/project-category-config 接口
 */

// ==================== 项目分类相关接口 ====================

/**
 * 项目分类VO - 对应后端 ProjectCategoryVO
 */
export interface ProjectCategoryVO {
  id: string;
  categoryName: string;
  enabled: boolean;
  /** 是否已被产品分类管理中的绑定关联 */
  productCategoryBound?: boolean;
  formTemplateCount: number;
  createTime: string;
  updateTime: string;
}

/**
 * 项目分类查询参数 - 对应后端 ProjectCategoryConfigQuery
 */
export interface ProjectCategoryQuery {
  categoryName?: string;
  enabled?: boolean;
  pageParam?: {
    pageNum: number;
    pageSize: number;
  };
}

/**
 * 项目分类DTO - 对应后端 ProjectCategoryDTO
 */
export interface ProjectCategoryDTO {
  categoryName: string;
}

// ==================== 流程配置相关接口 ====================

/**
 * 阶段表单VO - 对应后端 StageConfigVO.StageFormVO
 */
export interface StageFormVO {
  id: string;
  formTplId: string;
  formName: string;
  fileCode: string;
  tplVersion: string;
  formOrder: number;
  sequenceNumber: number;
}

/**
 * 阶段配置VO - 对应后端 StageConfigVO
 */
export interface StageConfigVO {
  id: string;
  stageName: string;
  stageOrder: number;
  forms: StageFormVO[];
}

/**
 * 阶段配置DTO - 对应后端 StageConfigDTO
 */
export interface StageConfigDTO {
  stageName: string;
}

/**
 * 阶段表单DTO - 对应后端 StageFormDTO
 */
export interface StageFormDTO {
  formTplIds: string[];
}

/**
 * 更新流程配置DTO - 对应后端 UpdateStageConfigDTO
 */
export interface UpdateStageConfigDTO {
  stages: UpdateStageConfigItem[];
}

export interface UpdateStageConfigItem {
  id?: string;
  stageName: string;
  stageOrder: number;
  forms: UpdateStageFormItem[];
}

export interface UpdateStageFormItem {
  id?: string;
  formTplId: string;
  formOrder: number;
}

// ==================== 表单模板池相关接口 ====================

/**
 * 表单模板VO - 对应后端 FormTemplateVO
 */
export interface FormTemplateVO {
  id: string;
  formName: string;
  fileCode: string;
  tplVersion: string;
  pageKey: string;
  stageGroup: string;
  updateTime: string;
}

// ==================== 表单预览元数据接口 ====================

/**
 * 表单预览元数据VO
 */
export interface FormMetaVO {
  id: string;
  formName: string;
  fileCode?: string;
  tplVersion?: string;
  pageKey?: string;
  sections?: FormSectionVO[];
  footer?: FormFooterVO;
}

export interface SheetCellView {
  row: number;
  col: number;
  value: string;
  rowSpan?: number;
  colSpan?: number;
  font?: {
    name?: string;
    size?: number;
    bold?: boolean;
    italic?: boolean;
    underline?: string;
    color?: string;
  };
  fill?: {
    fgColor?: string;
    bgColor?: string;
    patternType?: string;
  };
  alignment?: {
    horizontal?: 'left' | 'center' | 'right' | 'justify' | 'centerContinuous';
    vertical?: 'top' | 'center' | 'middle' | 'bottom';
    wrapText?: boolean;
  };
  border?: {
    top?: string;
    right?: string;
    bottom?: string;
    left?: string;
  };
}

export interface SheetFormView {
  maxRow: number;
  maxCol: number;
  cells: SheetCellView[];
}

/**
 * 表单分组VO
 */
export interface FormSectionVO {
  id: string;
  prefix?: string;  // 编号前缀，如 "A"、"B"、"1"、"2"
  title: string;
  order: number;
  layout?: 'vertical' | 'grid';
  columns?: number;
  fields: FormFieldVO[];
}

/**
 * 表单字段VO
 */
export interface FormFieldVO {
  key: string;
  label: string;
  type: FormFieldType;
  required?: boolean;
  placeholder?: string;
  options?: Array<{ label: string; value: string | number }>;
  colSpan?: number;
  rows?: number;
  rowItems?: Array<string | RowItemVO>;  // 支持字符串或带样式的对象
  signoffRole?: string;
  table?: FormTableMetaVO;
  tristate?: TristateConfig;  // 三态选择配置
  devExperience?: DevExperienceConfig; // 开发经验自定义布局配置
  maxLength?: number;   // 最大字符长度限制
  readonly?: boolean;   // 字段级只读（不可编辑）
}

/**
 * 行项目样式配置
 */
export interface RowItemStyleVO {
  color?: string;           // 文字颜色，如 '#ff0000' 或 'red'
  fontWeight?: 'normal' | 'bold';
  fontStyle?: 'normal' | 'italic';
  textDecoration?: 'none' | 'underline' | 'line-through';
}

/**
 * 行项目VO（支持富文本）
 */
export interface RowItemVO {
  text: string;
  style?: RowItemStyleVO;
}

/**
 * 表单字段类型
 */
export type FormFieldType =
  | 'text'
  | 'textarea'
  | 'richtext'
  | 'date'
  | 'number'
  | 'boolean'
  | 'select'
  | 'department'
  | 'user'
  | 'signoff'
  | 'table'
  | 'static_text'
  | 'attachment'
  | 'tristate'
  | 'dev_experience';  // 开发经验自定义布局

/**
 * 三态选择配置
 */
export interface TristateConfig {
  yesLabel?: string;   // 默认"是"
  noLabel?: string;    // 默认"否"
  naLabel?: string;    // 默认"N/A"
  layout?: 'horizontal' | 'vertical';  // 布局方向
}

/**
 * 开发经验自定义布局配置
 */
export interface DevExperienceConfig {
  hasExistingTechLabel?: string;
  hasExistingTechValue?: 'yes' | 'no';
  existingProductLabel?: string;
  /** 表头第二列默认文案（如 EMG-900系列） */
  existingProductValue?: string;
  changePointLabel?: string;
  /** 表头第三列默认文案（如 EMG-900-LS技术变化点） */
  changePointValue?: string;
  bottomCheckLabel?: string;
  bottomCheckValue?: 'yes' | 'no';
  items?: Array<{
    label: string;
    checked?: boolean;
    description?: string;
  }>;
}

/**
 * 表格元数据VO
 */
export interface FormTableMetaVO {
  rowMode: 'fixed' | 'repeatable';
  headerRows?: TableHeaderRowVO[];
  columns: TableColumnVO[];
  defaultRows?: Array<Record<string, any>>;
  scrollX?: number;
}

/**
 * 表头行VO
 */
export interface TableHeaderRowVO {
  cells: TableHeaderCellVO[];
}

/**
 * 表头单元格VO
 */
export interface TableHeaderCellVO {
  label: string;
  colSpan?: number;
  rowSpan?: number;
  width?: number;      // 列宽
  required?: boolean;  // 是否必填标记
}

/**
 * 表格列VO
 */
export interface TableColumnVO {
  key: string;
  label: string;
  type: Exclude<FormFieldType, 'table'>;
  required?: boolean;
  width?: number;
  options?: Array<{ label: string; value: string | number }>;
}

/**
 * 页脚VO
 */
export interface FormFooterVO {
  retentionYears?: number;
  remark?: string;
  revisionDate?: boolean;           // 是否显示修订日期字段
  signoffFields?: FooterSignoffVO[]; // 页脚签核字段列表
}

/**
 * 页脚签核字段
 */
export interface FooterSignoffVO {
  key: string;
  label: string;       // 如"编制人"、"默认填表人"
  role?: string;       // 角色说明
  showDate?: boolean;  // 是否显示日期，默认true
}

// ==================== API响应接口 ====================

export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
  page?: {
    total: number;
    pageNum: number;
    pageSize: number;
  };
}
