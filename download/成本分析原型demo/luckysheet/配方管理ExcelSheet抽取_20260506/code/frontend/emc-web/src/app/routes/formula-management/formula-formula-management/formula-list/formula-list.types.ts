/**
 * 配方列表组件类型定义
 * @description 定义配方管理相关的接口和类型
 */

// #region 树形结构相关类型

/** 树节点类型枚举 */
export type TreeNodeType = 'user' | 'model' | 'formula';

/** 树节点基础接口 */
export interface TreeNode {
  /** 节点类型 */
  type: TreeNodeType;
  /** 节点ID */
  id: string;
  /** 节点名称 */
  name: string;
  /** 子节点 */
  children?: TreeNode[];
  /** 原始数据 */
  data?: any;
}

/** 用户节点 */
export interface UserTreeNode extends TreeNode {
  type: 'user';
}

/** 配方型号节点 */
export interface ModelTreeNode extends TreeNode {
  type: 'model';
  children?: FormulaTreeNode[];
}

/** 配方节点 */
export interface FormulaTreeNode extends TreeNode {
  type: 'formula';
  /** 父配方ID（用于版本继承关系） */
  parentId?: string;
  /** 子版本 */
  children?: FormulaTreeNode[];
}

// #endregion

// #region 材料相关类型

/** 材料信息接口 */
export interface MaterialInfo {
  /** 材料ID */
  materialId: string;
  /** 配比记录ID */
  proportionId?: string;
}

/** 材料映射类型：材料编码 -> 材料信息 */
export type MaterialMap = Map<string, MaterialInfo>;

/** 配方材料映射类型：配方ID -> 材料映射 */
export type FormulaMaterialMap = Map<string, MaterialMap>;

// #endregion

// #region 单元格相关类型

/** Luckysheet单元格值 */
export interface CellValue {
  /** 显示值 */
  v?: any;
  /** 格式化显示值 */
  m?: any;
  /** 背景色 */
  bg?: string;
  /** 合并单元格信息 */
  mc?: {
    r: number;
    c: number;
  };
}

/** 单元格位置 */
export interface CellPosition {
  row: number;
  col: number;
}

// #endregion

// #region 颜色选项类型

/** 颜色选项接口 */
export interface ColorOption {
  /** 颜色名称 */
  name: string;
  /** 颜色值（十六进制） */
  value: string;
}

// #endregion

// #region 汇总数据类型

/** 汇总计算结果（7个公式） */
export interface SummaryResult {
  /** 配方ID */
  formulaId: string;
  /** Total值：所有材料配比总和 */
  total: number | null;
  /** Filler值：填料配比总和 */
  filler: number | null;
  /** E/OH值：环氧/酚醛当量比 */
  eoh: number | null;
  /** C/R值：催化剂/环氧占比比 */
  cr: number | null;
  /** COST值：成本计算结果 */
  cost: number | null;
  /** Wax值：脱模剂配比总和 */
  wax: number | null;
  /** 液体总量值 */
  liquidTotal: number | null;
}

/** 汇总行索引映射 */
export interface SummaryRowIndices {
  remark: number;
  total: number;
  filler: number;
  eoh: number;
  cr: number;
  cost: number;
  wax: number;
  liquidTotal: number;
}

// #endregion

// #region 搜索参数类型

/** 搜索参数接口 */
export interface SearchParams {
  /** 配方型号 */
  formulaModel: string;
  /** 创建人ID */
  createBy: string | null;
}

// #endregion

// #region 消息类型

/** 消息类型 */
export type ToastType = 'success' | 'error' | 'info' | 'warning';

// #endregion

// #region 材料缓存类型

/** 缓存的材料信息（用于公式计算） */
export interface CachedMaterial {
  /** 材料ID */
  id: string;
  /** 材料编码 */
  materialCode: string;
  /** 材料名称 */
  materialName: string;
  /** 材料类型：1-原材料，2-中间体 */
  materialType: number;
  /** B/H类型：1-球磨，2-液体，3-固体 */
  bh: number;
  /** 分类ID */
  categoryId: string;
  /** 分类名称 */
  categoryName?: string;
  /** 成本/价格 */
  cost?: number;
  /** 环氧当量（从 json 字段解析） */
  epoxyEquivalent?: number;
  /** 羟基当量（从 json 字段解析） */
  phenolicEquivalent?: number;
  /** 中间体配比（仅中间体有） */
  proportions?: MaterialProportionInfo[];
}

/** 中间体内部材料配比信息 */
export interface MaterialProportionInfo {
  /** 材料ID */
  materialId: string;
  /** 材料编码 */
  materialCode?: string;
  /** 配比值 */
  proportion: number;
}

/** 材料分类信息 */
export interface MaterialCategoryInfo {
  /** 分类ID */
  id: string;
  /** 分类名称 */
  categoryName: string;
  /** 分类编码 */
  categoryCode?: string;
}

// #endregion
