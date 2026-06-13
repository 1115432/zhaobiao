// 有害物质履历项（对齐后端HazardousSubstanceHistoryVo）
export interface HazardousMaterialHistoryItem {
  serial: number;
  version: string;
  status: string;
  updateTime: string;
  updaterName: string;
  description: string;
  fileUuid: string;
  fileName: string;
  fileSize: string;
}

// 有害物质文件项
export interface HazardousMaterialFileItem {
  id: string;
  fileUuid: string;
  fileName: string;
  version: string;
  updateTime: string;
  updaterName: string;
  remark: string;
}

// 有害物质列表项（对齐后端HazardousSubstanceListVo）
export interface HazardousMaterialItem {
  customerId: string;
  customerCode: string;
  customerName: string;
  isFixed: boolean;
  files: HazardousMaterialFileItem[];
}

// 有害物质列表查询参数
export interface HazardousMaterialListQuery {
  keyword?: string;
  pageParam?: {
    pageNum: number;
    pageSize: number;
  };
}

// 有害物质列表查询结果
export interface HazardousMaterialListResult {
  list: HazardousMaterialItem[];
  total: number;
}

// 有害物质上传参数
export interface HazardousMaterialUploadPayload {
  customerNames: string[];
  remark: string;
  files: File[];
}
