import {
  FormMetaVO,
  SheetFormView
} from '../project-category-flow/interface';

export interface ProjectDetailInfo {
  id: string;
  projectName: string;
  projectCode: string;
  productModel: string;
  productCategoryId: string;
  productCategoryName: string;
  projectCategoryId: string;
  projectCategoryName: string;
  projectType?: string;
  productGroup?: string;
  planStartDate: string;
  planEndDate: string;
  status: string;
  customerId: string;
  customerCode: string;
  customerName: string;
  ownerId: string;
  ownerName: string;
  productDescription: string;
  relatedResearchProjectId?: string;
  relatedResearchProjectName?: string;
  initialFileId?: string;
  initialFileName?: string;
}

export interface ProjectStatistics {
  currentStageName: string;
  currentStageDeadline: string;
  completedCount: number;
  totalCount: number;
  delayedCount: number;
}

export type TaskStatus = '未完成' | '已完成' | '审核中' | '审核未通过';

export interface TaskItem {
  id: string;
  projectId: string;
  stageId: string;
  stageName: string;
  stageOrder: number;
  contentOrder: number;
  contentName: string;
  status: TaskStatus;
  departmentId?: string;
  departmentName?: string;
  responsibleId?: string;
  responsibleName?: string;
  reviewerId?: string;
  reviewerName?: string;
  planCompleteDate?: string;
  actualCompleteDate?: string;
  isDelayed?: boolean;
}

export interface StageGroup {
  stageId: string;
  stageName: string;
  stageOrder: number;
  expanded: boolean;
  tasks: TaskItem[];
}

export interface TaskFormData {
  id: string;
  contentName: string;
  stageName: string;
  planCompleteDate: string;
  status: TaskStatus;
  formFields: TaskFormField[];
  formTplId?: string;
  formContent?: string;
  formMeta?: FormMetaVO | null;
  formDocument?: Record<string, any>;
  sheetView?: SheetFormView | null;
  pageKey?: string;
  templateVersion?: string;
  projectId?: string;
  projectName?: string;
  ownerName?: string;
  ownerId?: string;
  referenceWarnings?: string[];
  readonlySheetTargets?: string[];
}

export interface TaskFormField {
  fieldKey: string;
  fieldLabel: string;
  fieldType: 'input' | 'textarea' | 'date' | 'select' | 'number';
  value: any;
  required?: boolean;
  readonly?: boolean;
  options?: Array<{ label: string; value: any }>;
}

export interface ProjectUpdatePayload {
  id: string;
  projectName: string;
  projectCode: string;
  productModel: string;
  productCategoryId: string;
  projectCategoryId: string;
  projectType?: string;
  productGroup?: string;
  planStartDate: string;
  planEndDate: string;
  status: string;
  customerId: string;
  ownerId: string;
  ownerName: string;
  productDescription: string;
  relatedResearchProjectId?: string;
  initialFileId?: string;
  initialFileName?: string;
}

export interface TaskSubmitPayload {
  id: string;
  formData: Record<string, any>;
}

export interface CustomerOption {
  id: string;
  code: string;
  name: string;
}

export interface UserOption {
  id: string;
  userName: string;
}
