export interface FormTplItem {
  id: string;
  formName: string;
  fileCode: string;
  tplVersion: string;
  pageKey: string;
  templateUuid: string;
  sheetName: string;
  enabled: number;
  createTime: string;
  updateTime: string;
}

export interface FormTplListQuery {
  pageParam: {
    pageNum: number;
    pageSize: number;
  };
  formName?: string;
  fileCode?: string;
  pageKey?: string;
  enabled?: number;
}

export interface FormTplListResult {
  list: FormTplItem[];
  total: number;
}

export interface FormTplCreatePayload {
  formName: string;
  fileCode: string;
  tplVersion?: string;
  pageKey: string;
  templateUuid?: string;
  sheetName?: string;
  enabled?: number;
}

export interface FormTplUpdatePayload {
  id: string;
  formName: string;
  fileCode: string;
  tplVersion?: string;
  pageKey: string;
  templateUuid?: string;
  sheetName?: string;
  enabled?: number;
}
