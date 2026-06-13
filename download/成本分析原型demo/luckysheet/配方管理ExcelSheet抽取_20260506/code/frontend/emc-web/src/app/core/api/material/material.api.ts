import { Injectable } from '@angular/core';
import { _HttpClient } from '@core/theme';
import { DefaultResponse } from '@shared/types';
import {
  IntermediateOrderBo,
  IntermediateOrderHistoryItem,
  IntermediateOrderSnapshot,
  IntermediateReferenceBatchItem,
  MaterialBo,
  MaterialQuery,
  TitleSettingDto
} from '@core/api';

@Injectable()
export class MaterialApi {

  constructor(private http: _HttpClient) { }

  /**
   * 分页查询原料/中间体
   */
  listMaterial(query: MaterialQuery) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material/list-material`, query);
  }

  /**
   * 查询原料/中间体详情
   */
  getMaterial(id: string) {
    return this.http.get<DefaultResponse>(`api/emc-formula/material/get-material/${id}`);
  }

  /**
   * 预览下一中间体原料代码（不占用流水号）
   */
  previewIntermediateMaterialCode(categoryId: string) {
    return this.http.get<DefaultResponse<string>>(
      `api/emc-formula/material/preview-intermediate-material-code/${categoryId}`
    );
  }

  /**
   * 批量查询中间体详情（包含材料组成）
   * 用于优化配方公式计算时的批量请求
   */
  batchGetMaterials(ids: string[]) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material/batch-get-materials`, ids);
  }

  /**
   * 创建原料/中间体
   */
  createMaterial(material: MaterialBo) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material/create-material`, material);
  }

  /**
   * 更新原料/中间体
   */
  updateMaterial(material: MaterialBo) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material/update-material`, material);
  }

  /**
   * 删除原料/中间体
   */
  deleteMaterial(ids: string[]) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material/delete-material`, ids);
  }

  /**
   * 查询原料/中间体的粒度数据列表
   */
  listPsd(ids: string[]) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material/list-psd`, ids);
  }

  /**
   * 根据配比计算粒度数据
   */
  calculatePsd(proportions: any[]) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material/calculate-psd`, proportions);
  }

  /**
   * 获取原料标题设置
   */
  getTitleSetting(materialType: number) {
    return this.http.get<DefaultResponse<TitleSettingDto>>(`api/emc-formula/material/get-title-setting/${materialType}`);
  }

  /**
   * 更新原料标题设置
   */
  updateTitleSetting(materialType: number, dto: TitleSettingDto) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material/update-title-setting/${materialType}`, dto);
  }

  /**
   * 创建中间体下达
   */
  createIntermediateOrder(order: IntermediateOrderBo) {
    return this.http.post<DefaultResponse>(`api/emc-formula/intermediate-order/create`, order);
  }

  /**
   * 中间体历史生产批号（参考批号选项）
   */
  listIntermediateReferenceBatches(materialId: string) {
    return this.http.get<DefaultResponse<IntermediateReferenceBatchItem[]>>(
      `api/emc-formula/intermediate-order/reference-batches/${materialId}`
    );
  }

  /** 中间体详情 — 历史下单记录 */
  listIntermediateOrderHistory(materialId: string) {
    return this.http.get<DefaultResponse<IntermediateOrderHistoryItem[]>>(
      `api/emc-formula/intermediate-order/history/${materialId}`
    );
  }

  /** 中间体下达快照详情 */
  getIntermediateOrderSnapshot(orderId: string, materialId?: string) {
    const q = materialId != null && materialId !== '' ? `?materialId=${encodeURIComponent(materialId)}` : '';
    return this.http.get<DefaultResponse<IntermediateOrderSnapshot>>(
      `api/emc-formula/intermediate-order/snapshot/${orderId}${q}`
    );
  }

  /** 未生产前修改中间体下达 */
  updateIntermediateOrder(orderId: string, order: IntermediateOrderBo) {
    return this.http.put(`api/emc-formula/intermediate-order/${orderId}`, order);
  }

  /** 未生产前撤回中间体下达 */
  cancelIntermediateOrder(orderId: string) {
    return this.http.post<DefaultResponse>(`api/emc-formula/intermediate-order/${orderId}/cancel`, {});
  }
}
