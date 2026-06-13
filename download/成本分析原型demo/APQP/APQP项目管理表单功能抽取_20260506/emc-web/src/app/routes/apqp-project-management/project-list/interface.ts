export interface ProjectItem {
  id: string;
  projectName: string;
  projectCode: string;
  productCategoryId: string;
  productCategoryName: string;
  projectCategoryId?: string;
  projectCategoryName?: string;
  projectType?: string;
  productGroup?: string;
  customerId: string;
  customerCode?: string;
  customerName: string;
  productModel: string;
  materialCode: string;
  planStartDate: string;
  planEndDate: string;
  status: string;
  currentStageName: string;
  currentStageDeadline: string;
  ownerId: string;
  ownerName: string;
  creatorId?: string;
  creatorName?: string;
  productDescription?: string;
  createTime: string;
  updateTime: string;
}

export interface ProjectCategoryItem {
  id: string;
  categoryName: string;
  categoryCode?: string;
  description?: string;
}

export interface ProjectListQuery {
  pageParam: {
    pageNum: number;
    pageSize: number;
  };
  projectName?: string;
  projectCode?: string;
  productCategoryId?: string;
  customerId?: string;
  customerKeyword?: string;
  status?: string;
  planStartMonth?: string;
  planEndMonth?: string;
  projectType?: string;
}

export interface ProjectListResult {
  list: ProjectItem[];
  total: number;
}

export interface ProjectCreatePayload {
  projectName: string;
  projectCode?: string;
  productCategoryId?: string;
  projectCategoryId?: string;
  projectType?: string;
  productGroup?: string;
  customerId?: string;
  productModel?: string;
  materialCode?: string;
  planStartDate?: string;
  planEndDate?: string;
  ownerId?: string;
  ownerName?: string;
  productDescription?: string;
  relatedResearchProjectId?: string;
}

export interface ProjectStageItem {
  id: string;
  projectId: string;
  stageTplId: string;
  stageName: string;
  stageOrder: number;
  status: string;
  planEndDate: string;
  actualEndDate: string;
}

export interface ProjectFormItem {
  id: string;
  projectId: string;
  projectStageId: string;
  formTplId: string;
  formName: string;
  fileCode: string;
  pageKey: string;
  status: string;
  revision: number;
  docNumber: string;
  ownerId: string;
  ownerName: string;
  submitTime: string;
  archivedTime: string;
}

export interface ProjectDetailVo {
  id: string;
  projectName: string;
  projectCode: string;
  productCategoryId: string;
  productCategoryName: string;
  customerId: string;
  customerName: string;
  productModel: string;
  materialCode: string;
  planStartDate: string;
  planEndDate: string;
  status: string;
  currentStageName: string;
  currentStageDeadline: string;
  ownerId: string;
  ownerName: string;
  createTime: string;
  updateTime: string;
  stages: ProjectStageItem[];
  forms: ProjectFormItem[];
}

export interface CustomerItem {
  id: string;
  customerName: string;
  customerCode: string;
}

export interface DevelopmentPlanVo {
  formId: string;
  stageName: string;
  stageOrder: number;
  contentOrder: number;
  contentName: string;
  departmentId?: string;
  departmentName?: string;
  ownerId?: string;
  ownerName?: string;
  reviewerId?: string;
  reviewerName?: string;
  planCompleteDate?: string;
}

export interface DevelopmentPlanItemPayload {
  formId: string;
  departmentId?: string;
  departmentName?: string;
  ownerId?: string;
  ownerName?: string;
  reviewerId?: string;
  reviewerName?: string;
  planCompleteDate?: string;
}

export interface DevelopmentPlanSavePayload {
  projectId: string;
  items: DevelopmentPlanItemPayload[];
}

export interface ImportResultVo {
  successCount: number;
  failCount: number;
  failMessages?: string[];
}
