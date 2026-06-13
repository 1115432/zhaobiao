// 原料替代弹窗相关接口定义

export interface ReplaceMaterial {
  id: string;
  materialReplaceCodeId: string;
  materialReplaceName: string;
  materialReplaceCode: string;
}

export interface ReplaceModalData {
  materialCodeId: string;
  materialName: string;
  materialCode: string;
  replaceMaterials: ReplaceMaterial[];
}

export interface ReplaceOption {
  value: string;
  label: string;
  type: 'replace' | 'no-replace';
}