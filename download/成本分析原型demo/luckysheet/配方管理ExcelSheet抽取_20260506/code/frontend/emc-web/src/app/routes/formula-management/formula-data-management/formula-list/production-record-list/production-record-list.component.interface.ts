/**
 * 生产记录列表接口定义
 * 对接后端 FormulaOrderListVo
 */

export interface ProductionRecord {
  /** 主键ID */
  id: number;
  /** 配方ID */
  formulaId: number;
  /** 配方名称 */
  formulaName?: string;
  /** 批号 */
  batchNo: string;
  /** 生产状态枚举值 */
  status: number;
  /** 生产状态中文文本 */
  statusText: string;
  /** 创建时间 */
  createTime: string;
  /** 创建人ID */
  createBy: number;
  /** 创建人姓名 */
  createByName?: string;
  /** 下单完整 JSON 解析结果（与后端 FormulaOrderListVo.orderData 一致） */
  orderData?: Record<string, unknown>;
  /** 发单人ID */
  issuerId?: number;
  /** 发单人姓名 */
  issuerName?: string;
}

export interface ProductionRecordQuery {
  formulaId: string;
  pageNum?: number;
  pageSize?: number;
}
