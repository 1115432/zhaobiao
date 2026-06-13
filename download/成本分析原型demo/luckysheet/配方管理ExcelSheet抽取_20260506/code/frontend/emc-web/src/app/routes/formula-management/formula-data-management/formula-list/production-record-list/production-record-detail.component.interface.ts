/**
 * 生产记录详情接口定义
 * 对接后端 FormulaOrderDetailVo
 */

export interface ProductionRecordDetail {
  /** 主键ID */
  id: number;
  /** 配方ID */
  formulaId: number;
  /** 配方名称 */
  formulaName: string;
  /** 批号 */
  batchNo: string;
  /** 最大颗粒度 */
  maxParticleSize?: string;
  /** 发单人ID */
  issuerId?: number;
  /** 发单人姓名 */
  issuerName?: string;
  /** 球磨料编码 */
  ballMillMaterialCode?: string;
  /** 球磨单批号 */
  ballMillBatchNo?: string;
  /** 生产产线 */
  productionLine?: string;
  /** 是否试验料 */
  isTestMaterial?: boolean;
  /** 创建时间 */
  createTime?: string;
  /** 更新时间 */
  updateTime?: string;
  /** JSON数据 */
  orderData?: ProductionOrderData;
}

/**
 * 生产订单JSON数据
 */
export interface ProductionOrderData {
  /** 总生产量 */
  totalWeight?: number;
  /** 每袋最大重量 */
  maxBagWeight?: number;
  /** 配料表 */
  highMixMaterials?: MaterialItem[];
  /** 高搅原料详情（新字段名） */
  highMixingMaterialDetails?: MaterialItem[];
  /** 球磨料清单 */
  ballMillMaterials?: MaterialItem[];
  /** 球磨原料详情（新字段名） */
  ballMillMaterialDetails?: MaterialItem[];
  /** 球磨配置 */
  ballMillConfig?: BallMillConfig;
  /** 高搅配置 */
  highMixConfig?: HighMixConfig;
  /** 分散机配置 */
  disperserConfig?: DisperserConfig;
  /** 后混配置 */
  postMixConfig?: PostMixConfig;
  /** 磁选时间（直接字段，非嵌套） */
  magneticSeparationTime?: string;
  /** 磁选配置（旧字段，保留兼容） */
  magneticSeparationConfig?: MagneticSeparationConfig;
  /** 偶联剂配置 */
  couplingAgentConfig?: CouplingAgentConfig;
  /** 离心配置 */
  centrifugeConfig?: CentrifugeConfig;
  /** 离心配置（旧字段名，保留兼容） */
  centrifugalConfig?: CentrifugalConfig;
  /** 挤出配置 */
  extrusionConfig?: ExtrusionConfig;
  /** 生产线配置 */
  productionLineConfig?: ProductionLineConfig;
  /** 清机要求（旧字段，保留兼容） */
  cleaningRequirement?: string;
  /** 参考批号（旧字段，保留兼容） */
  referenceBatchNo?: string;
  /** 本工艺用途 */
  processUsage?: string;
  /** 球磨需求重量 */
  ballMillRequiredWeight?: number;
  /** 球磨总重量 */
  ballMillTotalWeight?: number;
  /** 最大颗粒度 */
  maxParticleSize?: string;
  /** 配方检查原料列表 */
  formulaCheckMaterials?: MaterialItem[];
  /** 下单时配方检查首表原始配方行（含配比 proportion），与配方检查弹窗 materials 一致 */
  originMaterials?: any[];
  /** 高搅分袋统计 */
  highMixBagStats?: any[];
  /** 高搅分袋统计（别名） */
  highStirBagStats?: any[];
  /** 球磨分袋统计 */
  ballMillBagStats?: any[];
}

/**
 * 原料项目
 */
export interface MaterialItem {
  /** 原材料代码 */
  materialCode?: string;
  /** 原材料代码（新字段名） */
  code?: string;
  /** 原材料名称 */
  materialName?: string;
  /** 原材料名称（新字段名） */
  name?: string;
  /** 需求重量 */
  requiredWeight?: number;
  /** 重量（新字段名） */
  weight?: number;
  /** 类型 */
  type?: string;
  /** 状态 */
  status?: number;
  /** 原材料形态（固体/液体/球磨 或 1/2/3） */
  bh?: string | number;
  /** 下单时原材料状态：1 球磨，2 液体，3 固体 */
  newBh?: number;
  /** 过筛目数 */
  screenMesh?: number;
  /** 称量精度 */
  weighingAccuracy?: number;
  /** 精度（新字段名） */
  accuracy?: string;
  /** 是否分袋 */
  bagging?: boolean;
  /** 分袋信息（新字段名） */
  bag?: string;
}

/**
 * 球磨配置
 */
export interface BallMillConfig {
  /** 球磨重量 */
  weight?: number;
  /** 球磨时间 */
  time?: number;
  /** 球磨转速 */
  speed?: number;
  /** 球磨设备ID */
  equipmentId?: number;
  /** 球磨设备编码 */
  equipmentCode?: string;
  /** 球磨时间（旧字段名，保留兼容） */
  ballMillTime?: string;
  /** 球磨转速（旧字段名，保留兼容） */
  ballMillSpeed?: string;
}

/**
 * 高搅配置
 */
export interface HighMixConfig {
  /** 高搅重量 */
  weight?: number;
  /** 添加方式 */
  additionMethod?: string;
  /** 液体加入后混合时间 */
  liquidAddTime?: number;
  /** 高搅设备ID */
  equipmentId?: number;
  /** 高搅设备编码 */
  equipmentCode?: string;
  /** 添加方式（旧字段名，保留兼容） */
  addingMethod?: string;
  /** 液体加入后混合时间（旧字段名，保留兼容） */
  liquidMixTime?: string;
}

/**
 * 分散机配置
 */
export interface DisperserConfig {
  /** 是否需要分散 */
  needDispersion?: boolean;
  /** 粉碎压力 */
  crushingPressure?: string;
  /** 加料压力 */
  feedingPressure?: string;
  /** 加料速度 */
  feedingSpeed?: string;
  /** 引风频率 */
  airDrawFrequency?: string;
  /** 引风频率（旧字段名，保留兼容） */
  inducedAirFrequency?: string;
}

/**
 * 后混配置
 */
export interface PostMixConfig {
  /** 后混时间 */
  time?: number;
  /** 后混转速 */
  speed?: number;
  /** 后混时间（旧字段名，保留兼容） */
  postMixTime?: string;
  /** 后混转速（旧字段名，保留兼容） */
  postMixSpeed?: string;
}

/**
 * 磁选配置
 */
export interface MagneticSeparationConfig {
  /** 磁选时间 */
  magneticSeparationTime?: string;
}

/**
 * 偶联剂配置
 */
export interface CouplingAgentConfig {
  /** 添加方式 */
  method?: string;
  /** 压力1 */
  pressure1?: number;
  /** 压力2 */
  pressure2?: number;
  /** 用量 */
  amount?: number;
  /** 时间 */
  time?: number;
  /** 流速 */
  flowRate?: string;
  /** 添加方式（旧字段名，保留兼容） */
  addingMethod?: string;
  /** 添加时间（旧字段名，保留兼容） */
  addingTime?: string;
  /** 液体添加时间（旧字段名，保留兼容） */
  liquidAddingTime?: string;
}

/**
 * 离心配置
 */
export interface CentrifugalConfig {
  /** 高频加热机电流(预热) */
  highFrequencyHeatingCurrentPreheat?: string;
  /** 高频加热机电流(开机) */
  highFrequencyHeatingCurrentStartup?: string;
  /** 离心机转速 */
  centrifugalSpeed?: string;
  /** 震动频率 */
  vibrationFrequency?: string;
  /** 冷风机温度 */
  coldAirTemperature?: string;
}

/**
 * 离心配置（新字段名）
 */
export interface CentrifugeConfig {
  /** 高频加热机电流(预热) */
  heaterCurrent?: number | null;
  /** 高频加热机电流(开机) */
  openCurrent?: number | null;
  /** 离心机转速 */
  speed?: number;
  /** 震动频率 */
  vibrationFreq?: number | null;
  /** 冷风机温度 */
  coolerTemp?: number | null;
}

/**
 * 生产线配置
 */
export interface ProductionLineConfig {
  /** 生产产线 */
  productionLine?: string;
  /** 清机要求 */
  cleaningLevel?: number;
  /** 参考批号 */
  referenceBatchNumber?: string;
}

/**
 * 挤出配置
 */
export interface ExtrusionConfig {
  /** 2区温度 */
  zone2?: string;
  /** 3区温度 */
  zone3?: string;
  /** 4区温度 */
  zone4?: string;
  /** 5区温度 */
  zone5?: string;
  /** 芯轴 */
  mandrel?: string;
  /** 定量加料 */
  quantitativeFeeding?: string;
  /** 主机转速 */
  mainEngineSpeed?: string;
  /** 粉碎机转速 */
  crusherSpeed?: string;
  /** 压延片厚度 */
  rollingThickness?: string;
  /** 筛网大小 */
  meshSize?: string;
  /** 凝胶时间-下限 */
  timeRange1?: string;
  /** 凝胶时间-上限 */
  timeRange2?: string;
  /** 流动长度-下限 */
  flowLength1?: string;
  /** 流动长度-上限 */
  flowLength2?: string;
  /** 可溶性筛网目数 */
  solubleMesh?: string;
  /** 出料温度 */
  outputTemp?: string;
  /** 装载重量 */
  loadWeight?: string;
  /** 叶片组合 */
  bladeCombination?: string;
  /** 2区温度（旧字段名，保留兼容） */
  zone2Temperature?: string;
  /** 3区温度（旧字段名，保留兼容） */
  zone3Temperature?: string;
  /** 4区温度（旧字段名，保留兼容） */
  zone4Temperature?: string;
  /** 5区温度（旧字段名，保留兼容） */
  zone5Temperature?: string;
  /** 芯轴（旧字段名，保留兼容） */
  coreShaft?: string;
  /** 筛网大小（旧字段名，保留兼容） */
  screenSize?: string;
  /** 凝胶时间区间字符串（旧字段名，保留兼容） */
  gelTimeRange?: string;
  /** 流动长度区间字符串（旧字段名，保留兼容） */
  flowLengthRange?: string;
  /** 可溶性筛网目数（旧字段名，保留兼容） */
  solubleScreenMesh?: string;
  /** 出料温度（旧字段名，保留兼容） */
  dischargeTemperature?: string;
  /** 出料速率（旧字段名，保留兼容） */
  dischargeRate?: string;
}
