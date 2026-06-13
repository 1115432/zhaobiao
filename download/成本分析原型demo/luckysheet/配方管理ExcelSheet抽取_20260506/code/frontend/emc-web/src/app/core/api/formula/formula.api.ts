import { Injectable } from '@angular/core';
import { _HttpClient } from '@core/theme';
import { DefaultResponse } from '@shared/types';
import { Observable } from 'rxjs';
import { FormulaBo, FormulaOrderBo, FormulaQuery } from '@core/api';
import { PropertyBo, PropertyQuery } from '../../../routes/formula-management/attribute-management/interface';
import { MiddlewareTypeQuery, MiddlewareTypeBo, MiddlewareTypePropertyBo } from '../../../routes/formula-management/middleware-management/interface';

@Injectable()
export class FormulaApi {

  constructor(private http: _HttpClient) { }

  /**
   * 分页查询配方列表
   */
  listFormula(query: FormulaQuery) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/list-formula`, query);
  }

  /**
   * 查询配方详情
   */
  getFormula(id: string) {
    return this.http.get<DefaultResponse>(`api/emc-formula/formula/get-formula/${id}`);
  }

  /**
   * 创建配方
   */
  createFormula(formula: FormulaBo) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/create-formula`, formula);
  }

  /**
   * 更新配方
   */
  updateFormula(formula: FormulaBo) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/update-formula`, formula);
  }

  /**
   * 删除配方
   */
  deleteFormula(ids: string[]) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/delete-formula`, ids);
  }

  /**
   * 批量更新配方状态
   */
  batchUpdateFormulaStatus(ids: string[], status: number) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/batch-update-status`, { ids, status });
  }

  /**
   * 根据B/H规则获取合并后的原料明细
   */
  getMergeMaterialByBhRule(formulaId: string) {
    return this.http.get<DefaultResponse>(`api/emc-formula/formula/get-merge-material-by-bh-rule/${formulaId}`);
  }

  /**
   * 根据B/H规则获取合并后的原料明细（POST）
   */
  mergeMaterialByBhRule(data: { id: string; materials: any[] }) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/merge-material-by-bh-rule`, data);
  }

  /**
   * 创建配方检查下单
   */
  createFormulaOrder(order: FormulaOrderBo) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/order/create-formula-order`, order);
  }

  /**
   * 查询配方检查下单详情
   */
  getFormulaOrder(id: string) {
    return this.http.get<DefaultResponse>(`api/emc-formula/formula/order/get-formula-order/${id}`);
  }

  /**
   * 查询配方最近一次下单记录
   */
  getLatestFormulaOrder(formulaId: string) {
    return this.http.get<DefaultResponse>(`api/emc-formula/formula/order/get-latest-by-formula/${formulaId}`);
  }

  /**
   * 按产线查询参考批号列表（该产线全部已下单批号，不按订单状态过滤）
   */
  listReferenceBatchesByProductionLine(productionLine: string) {
    const enc = encodeURIComponent(productionLine);
    return this.http.get<DefaultResponse>(
      `api/emc-formula/formula/order/list-reference-batches-by-line?productionLine=${enc}`
    );
  }

  /**
   * 按批号 + 产线查询订单详情（回填工艺参数）
   */
  getFormulaOrderByBatchAndLine(batchNo: string, productionLine: string) {
    const q1 = encodeURIComponent(batchNo);
    const q2 = encodeURIComponent(productionLine);
    return this.http.get<DefaultResponse>(
      `api/emc-formula/formula/order/get-by-batch-and-line?batchNo=${q1}&productionLine=${q2}`
    );
  }

  /**
   * 根据配方ID查询生产记录列表
   */
  listFormulaOrdersByFormulaId(formulaId: string) {
    return this.http.get<DefaultResponse>(`api/emc-formula/formula/order/list-by-formula/${formulaId}`);
  }

  /**
   * 发布配方
   */
  publishFormula(id: string) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/publish-formula/${id}`, {});
  }

  /**
   * 撤回配方
   */
  withdrawFormula(id: string) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/withdraw-formula/${id}`, {});
  }

  getCurrentUserFormulas() {
    return this.http.get<DefaultResponse>(`api/emc-formula/formula/get-current-user-formulas`);
  }

  /**
   * 球磨料数据检索
   */
  searchBallMillMaterial(query: any) {
    return this.http.post<DefaultResponse>(`api/emc-formula/ball-mill-material/search`, query);
  }

  /**
   * 分页查询属性列表
   */
  listProperty(query: PropertyQuery) {
    return this.http.post<DefaultResponse>(`api/emc-formula/property/list`, query);
  }

  /**
   * 根据ID查询属性详情
   */
  getProperty(id: string) {
    return this.http.get<DefaultResponse>(`api/emc-formula/property/${id}`);
  }

  /**
   * 创建属性
   */
  createProperty(property: PropertyBo) {
    return this.http.post<DefaultResponse>(`api/emc-formula/property`, property);
  }

  /**
   * 更新属性
   */
  updateProperty(property: PropertyBo) {
    return this.http.put(`api/emc-formula/property`, property);
  }

  /**
   * 删除属性
   */
  deleteProperty(id: string) {
    return this.http.delete(`api/emc-formula/property/${id}`);
  }

  /**
   * 分页查询原料分类
   */
  listMaterialCategory(query: any) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-category/list-category`, query);
  }

  /**
   * 创建原料分类
   */
  createMaterialCategory(category: any) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-category/create-category`, category);
  }

  /**
   * 更新原料分类
   */
  updateMaterialCategory(category: any) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-category/update-category`, category);
  }

  /**
   * 删除原料分类
   */
  deleteMaterialCategory(ids: string[]) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-category/delete-category`, ids);
  }

  // ==================== 中间体类型管理 ====================

  /**
   * 分页查询中间体分类
   */
  listIntermediateCategory(query: MiddlewareTypeQuery) {
    return this.http.post<DefaultResponse>(`api/emc-formula/intermediate-category/list-category`, query);
  }

  /**
   * 创建中间体分类
   */
  createIntermediateCategory(category: MiddlewareTypeBo) {
    return this.http.post<DefaultResponse>(`api/emc-formula/intermediate-category/create-category`, category);
  }

  /**
   * 更新中间体分类
   */
  updateIntermediateCategory(category: MiddlewareTypeBo) {
    return this.http.post(`api/emc-formula/intermediate-category/update-category`, category);
  }

  /**
   * 删除中间体分类
   */
  deleteIntermediateCategory(ids: string[]) {
    return this.http.post(`api/emc-formula/intermediate-category/delete-category`, ids);
  }

  /**
   * 保存中间体分类属性
   */
  saveIntermediateCategoryProperty(data: { propertyList: MiddlewareTypePropertyBo[], enableGranularityData: number }) {
    return this.http.post(`api/emc-formula/intermediate-category/save-category-property`, data);
  }

  /**
   * 获取中间体性能属性
   */
  getIntermediateCategoryProperty() {
    return this.http.get<DefaultResponse>(`api/emc-formula/intermediate-category/get-category-property`);
  }

  /**
   * 获取提代表列表
   */
  getReplaceMaterialList(params: any) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-replace/list`, params);
  }

  /**
   * 创建原料替代
   */
  createReplaceMaterial(replaceMaterial: any) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-replace`, replaceMaterial);
  }

  /**
   * 更新原料替代
   */
  updateReplaceMaterial(replaceMaterial: any) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-replace/update`, replaceMaterial);
  }

  /**
   * 按旧编码整体维护替代品集合（先删后增）
   */
  replaceMaterialGroup(body: { materialCodeId: number; materialReplaceCodeIds: number[] }) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-replace/replace-group`, body);
  }

  /**
   * 删除原料替代
   */
  deleteReplaceMaterial(id: string) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-replace/delete/${id}`);
  }

  /**
   * 创建配方型号
   */
  createFormulaModel(modelCode: string, modelName?: string) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/create-formula-model`, { modelCode, modelName });
  }

  /**
   * 锁定配方
   */
  lockFormula(id: string) {
    return this.http.post<DefaultResponse>(`api/emc-formula/formula/lock-formula/${id}`, {});
  }

  /**
   * 批量删除原料替代
   */
  batchDeleteReplaceMaterial(ids: string[]) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-replace/batch-delete`, ids);
  }

  /**
   * 根据原料ids查询替代原料
   */
  getReplaceMaterialByMaterialIds(materialIds: string[]) {
    return this.http.post<DefaultResponse>(`api/emc-formula/material-replace/list-by-material-ids`, materialIds);
  }

  /**
   * 导出配方对比Excel
   */
  exportComparison(formulaIds: string[]): Observable<Blob> {
    return this.http.post(
      'api/emc-formula/formula/export-comparison',
      formulaIds,
      null,
      { responseType: 'blob' }
    ) as Observable<Blob>;
  }

}
