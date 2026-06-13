import { BaseQuery, BH_TYPE, PsdDto, STATUS } from '@core/interface';

// 配方查询对象
export interface FormulaQuery extends BaseQuery {
  formulaName?: string;
  formulaCode?: string;
  formulaVersion?: string;
  baseFormulaId?: string;
  status?: number; // 0-草稿，1-发布，2-禁用
  createStartTime?: string; // 创建开始时间 yyyy-MM-dd
  createEndTime?: string;   // 创建结束时间 yyyy-MM-dd
}

export const granularKey = 'granularKey';

// 配方列表项
export interface FormulaListVo {
  id: string;
  formulaName: string;
  formulaCode: string;
  formulaVersion: string;
  baseFormulaId?: string;
  status: number; // 0-草稿，1-发布，2-禁用
  createTime: string;
  updateTime: string;
}

// 配方详情
export interface FormulaDetailVo {
  id: string;
  formulaName: string;
  formulaCode: string;
  formulaVersion: string;
  baseFormulaId?: string;
  status: number; // 0-草稿，1-发布，2-禁用
  createTime?: string;
  updateTime?: string;
  createBy?: string;
  updateBy?: string;
  proportions: FormulaProportionDto[];
  psd?: PsdDto;
  description?: string;
  formulaRemark?: string;
}

// 配方配比
export interface FormulaProportionDto {
  id?: string;
  materialId: string;
  materialName?: string;
  materialCode?: string;
  cost?: number;
  proportion: number;
  remark?: string;
  bh?: number;
  categoryId?: string;
  categoryName?: string;
  isMerged?: boolean;
  ballMillMaterialCode?: string;
}

// 配方业务对象
export interface FormulaBo {
  id?: string;
  formulaName: string;
  formulaCode: string;
  formulaVersion?: string;
  createTime?: string;
  updateTime?: string;
  model?: string;
  description?: string;
  formulaRemark?: string;
  baseFormulaId?: string;
  status?: number; // 0-草稿，1-发布，2-禁用，3-锁定
  proportions: FormulaProportionDto[];
  psd?: PsdDto;
}

// 配方型号视图对象
export interface FormulaModelVo {
  modelId: string;
  modelCode: string;
  modelName: string;
  formulaList: FormulaBo[];
}

// 用户配方视图对象
export interface FormulaUserVo {
  userId: string;
  userName: string;
  modelList: FormulaModelVo[];
}

// 配方状态常量
export const FORMULA_STATUS = {
  DRAFT: 0,    // 草稿
  PUBLISHED: 1, // 发布
  DISABLED: 2   // 禁用
} as const;

// 配方状态映射
export const FORMULA_STATUS_MAP = {
  [STATUS.DRAFT]: '草稿',
  [STATUS.ENABLED]: '发布',
  [STATUS.DISABLED]: '禁用'
} as const;

// B/H类型映射
export const BH_TYPE_MAP = {
  [BH_TYPE.BALL_MILLING]: '球磨',
  [BH_TYPE.LIQUID]: '液体',
  [BH_TYPE.SOLID]: '固体'
} as const;

// 配方检查下单业务对象
export interface FormulaOrderBo {
  formulaId?: string;
  formulaName?: string;
  formulaVersion?: string;
  model?: string;
  batchNo?: string;
  totalProduction?: number;
  maxParticleSize?: string;
  maxPackageWeight?: number;
  issuerId?: string;
  isTestMaterial?: boolean;  // 是否试验料
  productType?: number;      // 产品类型：1-半成品，2-成品

  // 工艺配置
  ballMillConfig?: BallMillConfig;
  highMixConfig?: HighMixConfig;
  disperserConfig?: DisperserConfig;
  postMixConfig?: PostMixConfig;
  couplingAgentConfig?: CouplingAgentConfig;
  extrusionConfig?: ExtrusionConfig;
  centrifugeConfig?: CentrifugeConfig;
  productionLineConfig?: ProductionLineConfig;

  processUsage?: string;
  needPriceTest?: boolean;

  // 原料数据
  materials?: FormulaOrderMaterial[];

  // 分袋统计数据
  bagStatistics?: FormulaOrderBagStatistics[];
}

// 配方检查下单数据
export interface FormulaOrderData {
  custom?: string;
  totalProduction?: number;
  maxBagWeight?: number;
  cleaningRequirement?: string;
  referenceBatchNo?: string;
  processUsage?: string;
  followUpTest?: boolean;
  ballMillRequiredWeight?: number;
  ballMillTotalWeight?: number;
  highMixMaterials?: FormulaOrderMaterial[];
  ballMillMaterials?: FormulaOrderMaterial[];
  highMixBagStatistics?: FormulaOrderBagStatistics[];
  ballMillBagStatistics?: FormulaOrderBagStatistics[];
  ballMillConfig?: BallMillConfig;
  highMixConfig?: HighMixConfig;
  disperserConfig?: DisperserConfig;
  postMixConfig?: PostMixConfig;
  magneticSeparationConfig?: MagneticSeparationConfig;
  couplingAgentConfig?: CouplingAgentConfig;
  extrusionConfig?: ExtrusionConfig;
  centrifugeConfig?: CentrifugeConfig;
}

// 配方检查下单原料
export interface FormulaOrderMaterial {
  materialCode?: string;
  materialName?: string;
  materialType?: string;
  bh?: string;
  requiredWeight?: number;
  accuracy?: string;
  bag?: string;
  needScheduling?: boolean;
  /** 替代前原料编码（与 materialCode 成对，用于批号页追溯展示） */
  replacedFromMaterialCode?: string;
  replacedFromMaterialName?: string;
}

// 配方检查下单袋统计
export interface FormulaOrderBagStatistics {
  bag?: string;
  count?: number;
  weight?: number;
}

// 球磨配置
export interface BallMillConfig {
  weight?: number;
  time?: number;
  speed?: number;
  /** 指定球磨设备主键 */
  equipmentId?: number;
  /** 指定球磨设备编码（冗余展示） */
  equipmentCode?: string;
}

// 高混配置
export interface HighMixConfig {
  weight?: number;
  additionMethod?: string;
  liquidAddTime?: number;
  /** 指定高搅设备主键 */
  equipmentId?: number;
  /** 指定高搅设备编码（冗余展示） */
  equipmentCode?: string;
}

// 分散机配置
export interface DisperserConfig {
  crushingPressure?: string;
  feedingPressure?: string;
  feedingSpeed?: string;
  airDrawFrequency?: string;
}

// 后混配置
export interface PostMixConfig {
  time?: number;
  speed?: number;
}

// 磁选配置
export interface MagneticSeparationConfig {
  magneticSeparationTime?: number;
}

// 偶联剂配置
export interface CouplingAgentConfig {
  method?: string;
  pressure1?: number;
  pressure2?: number;
  amount?: number;
  time?: number;
  flowRate?: string;
  manualDropTime?: string;
}

// 挤出配置
export interface ExtrusionConfig {
  zone1?: string;
  zone2?: string;
  zone3?: string;
  zone4?: string;
  zone5?: string;
  quantitativeFeeding?: string;
  mainEngineSpeed?: string;
  crusherSpeed?: string;
  rollingThickness?: string;
  meshSize?: string;
  timeRange1?: string;
  timeRange2?: string;
  flowLength1?: string;
  flowLength2?: string;
  solubleMesh?: string;
  outputTemp?: string;
  loadWeight?: string;
  bladeCombination?: string;
}

// 离心配置
export interface CentrifugeConfig {
  heaterCurrent?: number;
  speed?: number;
  vibrationFreq?: number;
  coolerTemp?: number;
}

// 生产线配置
export interface ProductionLineConfig {
  productionLine?: string;
  cleaningLevel?: number;
  referenceBatchNumber?: string;
}
