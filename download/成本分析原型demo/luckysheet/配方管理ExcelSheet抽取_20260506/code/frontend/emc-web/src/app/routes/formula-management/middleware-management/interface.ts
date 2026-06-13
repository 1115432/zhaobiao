import { BaseQuery } from '@core/interface';

// 中间件类型查询对象
export interface MiddlewareTypeQuery extends BaseQuery {
  categoryName?: string; // 根据API文档，字段名应该是categoryName
  typeName?: string; // 保留兼容性
}

// 中间件类型列表项
export interface MiddlewareTypeVo {
  id: string;
  categoryName: string; // 根据API文档，字段名应该是categoryName
  /** 类型代号（接口按类型名称动态解析，字段名 letterCode） */
  letterCode?: string;
  typeName?: string; // 保留兼容性
  materialReferCount?: number; // 原料引用次数
  propertyList?: MiddlewareTypePropertyBo[];
  createTime: string;
  updateTime: string;
  createBy?: number;
  updateBy?: number;
}

// 中间件类型业务对象
export interface MiddlewareTypeBo {
  id?: string;
  categoryName: string; // 根据API文档，字段名应该是categoryName
  typeName?: string; // 保留兼容性
  propertyList?: MiddlewareTypePropertyBo[];
}

// 中间件类型属性业务对象
export interface MiddlewareTypePropertyBo {
  id?: string;
  propertyName: string;
  propertyType: string;
  useType: number;
  unit: string;
  isRequire?: number; // 是否必填：0-非必填，1-必填
  createTime?: string;
  updateTime?: string;
  createBy?: string;
  updateBy?: string;
  materialNameList?: string[];
  middleBodyNameList?: string[];
}

// 标准性能属性选项
export interface StandardPropertyOption {
  id: string;
  propertyName: string;
  propertyType: number;
  unit: string;
}

// 新增方式枚举
export enum ADD_TYPE {
  CUSTOM = 2,
  STANDARD = 1,
  MIDDLEWARE_CUSTOM = 3
}

// 新增方式选项
export const ADD_TYPE_OPTIONS = [
  { label: '自定义', value: ADD_TYPE.CUSTOM },
  { label: '标准性能', value: ADD_TYPE.STANDARD },
];

// 新增方式选项
export const MIDDLEWARE_ADD_TYPE_OPTIONS = [
  { label: '自定义', value: ADD_TYPE.MIDDLEWARE_CUSTOM },
  { label: '标准性能', value: ADD_TYPE.STANDARD }
];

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

// 粒度数据开关枚举
export enum GRANULARITY_DATA_STATUS {
  DISABLED = 0,
  ENABLED = 1
}

// 粒度数据开关选项
export const GRANULARITY_DATA_OPTIONS = [
  { label: '关闭', value: GRANULARITY_DATA_STATUS.DISABLED },
  { label: '开启', value: GRANULARITY_DATA_STATUS.ENABLED }
];

// 是否必填枚举
export enum IS_REQUIRE {
  NO = 0,
  YES = 1
}

// 是否必填选项
export const IS_REQUIRE_OPTIONS = [
  { label: '非必填', value: IS_REQUIRE.NO },
  { label: '必填', value: IS_REQUIRE.YES }
];