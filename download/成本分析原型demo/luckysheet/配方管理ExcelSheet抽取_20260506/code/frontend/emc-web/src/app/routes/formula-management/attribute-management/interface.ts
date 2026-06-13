import { BaseQuery } from '@core/interface';

// 性能属性查询对象
export interface PropertyQuery extends BaseQuery {
  propertyName?: string;
  propertyType?: number;
  useType?: number;
  propertyUseType?: number;
  unit?: string;
}

// 性能属性列表项
export interface PropertyVo {
  id: string;
  propertyName: string;
  propertyType: number;
  unit: string;
  createTime: string;
  updateTime: string;
  createBy: string;
  updateBy: string;
  materialNameList: string[];
  middleBodyNameList: string[];
}

// 性能属性业务对象
export interface PropertyBo {
  id?: string;
  propertyName: string;
  propertyType: number;
  propertyUseType?: number;
  unit: string;
}

// 属性类型枚举
export enum PROPERTY_TYPE {
  NUMERIC = 1,
  TEXT = 2
}

// 属性类型选项
export const PROPERTY_TYPE_OPTIONS = [
  { label: '数值', value: PROPERTY_TYPE.NUMERIC },
  { label: '单行文本', value: PROPERTY_TYPE.TEXT }
];
