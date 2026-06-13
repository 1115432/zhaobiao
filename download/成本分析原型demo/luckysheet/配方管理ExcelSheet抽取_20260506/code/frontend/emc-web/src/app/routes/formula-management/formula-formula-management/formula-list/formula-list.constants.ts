/**
 * 配方列表组件常量定义
 * @description 集中管理组件中使用的常量和配置
 */

// #region Luckysheet 配置常量

/** Luckysheet 初始行数 */
export const LUCKYSHEET_INITIAL_ROWS = 30;

/** Luckysheet 初始列数 */
export const LUCKYSHEET_INITIAL_COLUMNS = 18;

/** 固定列数量（原材料代码、原材料名称、当量、原材料价格） */
export const FIXED_COLUMN_COUNT = 4;

// #region 汇总行配置

/** 汇总行标识（备注行 + 7个公式行） */
export const SUMMARY_ROW_LABELS = {
  remark: '备注',
  total: 'Total',
  filler: 'Filler',
  eoh: 'E/OH',
  cr: 'C/R',
  cost: 'COST',
  wax: 'Wax',
  liquidTotal: '液体总量'
} as const;

/** 汇总行数量（含备注行） */
export const SUMMARY_ROW_COUNT = 8;

// #endregion

// #region 分页配置

/** 默认每页条数 */
export const DEFAULT_PAGE_SIZE = 10;

// #region 材料分类配置

/** 材料分类关键词（用于模糊匹配category_name字段） */
export const MATERIAL_CATEGORY_NAMES = {
  /** 环氧树脂关键词 */
  EPOXY_RESIN: '环氧',
  /** 酚醛树脂关键词 */
  PHENOLIC_RESIN: '酚醛',
  /** 填料关键词 */
  FILLER: '填料',
  /** 催化剂关键词 */
  CATALYST: '催化',
  /** 脱模剂关键词 */
  RELEASE_AGENT: '脱模'
} as const;

/** 材料类型 */
export const MATERIAL_TYPE = {
  RAW_MATERIAL: 1,  // 原材料
  INTERMEDIATE: 2   // 中间体
} as const;

/** 材料B/H类型 */
export const BH_TYPE = {
  BALL_MILL: 1,  // 球磨
  LIQUID: 2,     // 液体
  SOLID: 3       // 固体
} as const;

// #endregion
