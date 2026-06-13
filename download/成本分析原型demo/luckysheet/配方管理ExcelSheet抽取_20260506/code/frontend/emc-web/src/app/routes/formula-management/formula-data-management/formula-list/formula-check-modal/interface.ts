export interface MaterialItem {
  code: string;
  name: string;
  type: string;
  bh: string;
  weight: number;
  accuracy: string;
  bag: string;
  needSort?: boolean;
  needScheduling?: boolean;
  splitIndex?: number; // 分袋序号，用于区分分袋后的数据
  remark?: string; // 备注信息
  canScheduling?: boolean; // 是否可以勾选排产
  /** 替代前原料编码（持久化到订单 JSON，用于批号页红字追溯） */
  replacedFromMaterialCode?: string;
  /** 替代前原料名称（可选） */
  replacedFromMaterialName?: string;
}

export interface FormulaCheckData {
  formulaName: string;
  version: string;
  model: string;
  batchNumber: string;
  totalProduction: string;
  maxParticleSize: string;
  maxPackageWeight: string;
  issuer: string;
  materials: MaterialItem[];
}

export const PARTICLE_SIZE_OPTIONS = [
  { label: '>75um', value: '>75um' },
  { label: '75um', value: '75um' },
  { label: '55um', value: '55um' },
  { label: '45um', value: '45um' },
  { label: '35um', value: '35um' },
  { label: '20um', value: '20um' },
  { label: '12um', value: '12um' },
  { label: '<12um', value: '<12um' }
];

// BAG_OPTIONS 已移除，改为在组件中动态生成

export const ISSUER_OPTIONS = [
  { label: '张工程师', value: '张工程师', id: 1 },
  { label: '李工程师', value: '李工程师', id: 2 },
  { label: '王工程师', value: '王工程师', id: 3 }
];

// 工艺参数设置相关接口和常量

// 生产线选项
export const PRODUCTION_LINE_OPTIONS = [
  { label: '63线', value: '63线' },
  { label: '75线', value: '75线' },
  { label: '92线', value: '92线' }
];

// 清机等级选项
export const CLEANING_LEVEL_OPTIONS = [
  { label: '一级：彻底清理', value: 1 },
  { label: '二级：正常清理', value: 2 },
  { label: '不清理', value: 0 }
];

// 球磨时间选项
export const BALL_MILL_TIME_OPTIONS = [
  { label: '1.5小时', value: 1.5 },
  { label: '2.0小时', value: 2 },
  { label: '3.0小时', value: 3 },
  { label: '4.0小时', value: 4 },
  { label: '5.0小时', value: 5 }
];

// 添加方式选项
export const ADDITION_METHOD_OPTIONS = [
  { label: '大小料一起加', value: 'together' },
  { label: '先加大料，后加小料', value: 'large_first' },
];

// 后混转速选项
export const POST_MIX_SPEED_OPTIONS = [
  { label: '12转', value: 12 },
  { label: '15转', value: 15 }
];

// 偶联剂添加方式选项
export const COUPLING_AGENT_METHOD_OPTIONS = [
  { label: '手动滴加', value: 'manual' },
  { label: '漏斗滴加', value: 'funnel' },
  { label: '雾化滴加', value: 'atomization' }
];

// 偶联剂流速选项
export const COUPLING_AGENT_FLOW_RATE_OPTIONS = [
  { label: '正常流速：6~8挡', value: 'normal_6_8' },
  { label: '流速慢：9~12挡', value: 'slow_9_12' }
];

// 挤出区域选项
export const EXTRUSION_ZONE_OPTIONS = [
  { label: '1区', value: '1区' },
  { label: '2区', value: '2区' },
  { label: '3区', value: '3区' },
  { label: '4区', value: '4区' },
  { label: '5区', value: '5区' },
  { label: '心轴', value: '心轴' },
  { label: '定量加料', value: '定量加料' },
  { label: '主机转速', value: '主机转速' },
  { label: '粉碎机转速', value: '粉碎机转速' },
  { label: '压延片厚度', value: '压延片厚度' },
  { label: '筛网大小', value: '筛网大小' }
];

// 离心机转速选项
export const CENTRIFUGE_SPEED_OPTIONS = [
  { label: '18Hz', value: 18 },
  { label: '20Hz', value: 20 },
  { label: '25Hz', value: 25 },
  { label: '30Hz', value: 30 }
];

// 工艺参数设置接口
export interface ProcessParameters {
  // 基本信息
  productionLine: string; // 生产线
  maxParticleSize: string; // 最大颗粒度
  cleaningLevel: number; // 清机要求
  referenceBatchNumber?: string; // 参考批号

  // 球磨参数
  ballMillWeight: number; // 球磨料重量
  ballMillTime: number; // 球磨时间
  ballMillSpeed?: number; // 球磨转速
  ballMillEquipmentId?: string | null; // 球磨机（设备ID，不指定为空）

  // 高搅参数
  highMixWeight: number; // 高搅重量
  additionMethod: string; // 添加方式
  liquidAddTime?: number; // 液体加入后混合时间(分钟)
  highMixEquipmentId?: string | null; // 高搅机（设备ID，不指定为空）

  // 分散机设置
  needDispersion: boolean; // 是否需要分散（需要执行）
  /** 后混工序是否执行 */
  needPostMix?: boolean;
  /** 磁选工序是否执行 */
  needMagneticSeparation?: boolean;
  /** 离心工序是否执行 */
  needCentrifuge?: boolean;
  crushingPressure?: string; // 粉碎压力
  feedingPressure?: string; // 加料压力
  feedingSpeed?: string; // 加料速度
  airDrawFrequency?: string; // 引风频率

  // 后混设置
  postMixTime?: number; // 后混时间
  postMixSpeed?: number; // 后混转速

  // 偶联剂添加方式
  couplingAgentMethod: string; // 添加方式
  couplingAgentPressure1?: number; // 压力1
  couplingAgentPressure2?: number; // 压力2
  couplingAgentAmount?: number; // 多少克
  couplingAgentTime?: number; // 滴加时间(分钟)
  couplingAgentFlowRate?: string; // 流速(漏斗滴加时使用)
  manualDropTime?: string; // 手动滴加时间

  // 挤出参数
  extrusionZone1?: string; // 1区
  extrusionZone2?: string; // 2区
  extrusionZone3?: string; // 3区
  extrusionZone4?: string; // 4区
  extrusionZone5?: string; // 5区
  extrusionCoreShaft?: string; // 心轴
  quantitativeFeeding?: string; // 定量加料
  mainEngineSpeed?: string; // 主机转速
  crusherSpeed?: string; // 粉碎机转速
  rollingThickness?: string; // 压延片厚度
  meshSize?: string; // 筛网大小
  extrusionTimeRange1?: string; // 凝胶时间-下限
  extrusionTimeRange2?: string; // 凝胶时间-上限
  extrusionFlowLength1?: string; // 流动长度-下限
  extrusionFlowLength2?: string; // 流动长度-上限
  extrusionTemperature?: string; // 出料温度
  extrusionWeight?: string; // 需截料重量(Kg)
  extrusionCombination?: string; // 叶片组合
  processUsage?: string; // 工艺用途
  magneticSeparationTime?: string; // 磁选时间

  // 离心参数
  centrifugeCurrentPreheating?: number; // 高频加热机电流(预热)
  centrifugeCurrentOperation?: number; // 高频加热机电流(开机)
  centrifugeSpeed?: number; // 离心机转速
  centrifugeVibrationFrequency?: number; // 离心机震动频率
  centrifugeTemperature?: number; // 冷风机设置温度

  // 测试相关
  needPriceTest?: boolean; // 调价随工测试
}

// 参考批号下拉项（由产线动态查询）
export interface ReferenceBatch {
  batchNo: string;
  createTime?: string;
}

// 球磨单接口
export interface BallMillItem {
  code: string;
  name: string;
  type: string;
  bh: string;
  /** 分离得到的配方需求量 d_i（不随生产总量变化）；展示/提交用 requiredWeight = d_i×P/D */
  demandWeight?: number;
  requiredWeight: number;
  accuracy: string;
  bag: string;
  needSort?: boolean;
  needScheduling?: boolean;
  splitIndex?: number;
  replacedFromMaterialCode?: string;
  replacedFromMaterialName?: string;
}

// 球磨单头部信息
export interface BallMillHeader {
  requiredWeight: number;
  productionQuantity: number;
  ballMillCode: string;
  batchNumber: string;
}

// 分袋统计接口
export interface BagStatistic {
  bag: string;
  totalWeight: number;
  count: number;
}
