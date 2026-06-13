import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalRef } from 'ng-zorro-antd/modal';
import { forkJoin, of } from 'rxjs';
import { catchError, map as rxjsMap, switchMap, tap } from 'rxjs/operators';
import { FormulaApi } from '@core/api/formula/formula.api';
import { MaterialApi, MaterialQuery, ProductionDataApi } from '@core/api';
import { HttpStatus } from '@shared/consts';
import { ProductionRecordDetail } from './production-record-detail.component.interface';
import { formatMaterialReplaceTrace } from '@shared/utils/material-replace-trace';
import {
  ADDITION_METHOD_OPTIONS,
  COUPLING_AGENT_METHOD_OPTIONS
} from '../formula-check-modal/interface';

/** 与工艺参数弹窗 ADDITION_METHOD_OPTIONS 一致，供高搅「添加方式」展示 */
const HIGH_MIX_ADDITION_METHOD_LABEL: Record<string, string> = Object.fromEntries(
  ADDITION_METHOD_OPTIONS.map((o) => [String(o.value), o.label])
);

/** 与工艺参数弹窗 COUPLING_AGENT_METHOD_OPTIONS 一致，供偶联剂「添加方式」展示 */
const COUPLING_AGENT_METHOD_LABEL: Record<string, string> = Object.fromEntries(
  COUPLING_AGENT_METHOD_OPTIONS.map((o) => [String(o.value), o.label])
);

/** 与后端 EquipmentTypeEnum 一致：球磨=2，高搅=3 */
const EQUIPMENT_TYPE_BALL_MILL = 2;
const EQUIPMENT_TYPE_HIGH_SPEED_MIX = 3;

interface BagStatItem {
  label: string;
  weight: number;
}

@Component({
  selector: 'app-production-record-detail',
  templateUrl: './production-record-detail.component.html',
  styleUrls: ['./production-record-detail.component.less']
})
export class ProductionRecordDetailComponent implements OnInit {

  recordId: number | null = null;
  detailData: ProductionRecordDetail | null = null;
  loading = false;

  /** 设备主数据：用于将 equipmentId/equipmentCode 解析为界面展示名称（如 10#球磨） */
  private ballMillEquipDisplayById = new Map<string, string>();
  private ballMillEquipDisplayByCode = new Map<string, string>();
  private highMixEquipDisplayById = new Map<string, string>();
  private highMixEquipDisplayByCode = new Map<string, string>();

  /** 当前配方配比中的 materialId -> 分类名（中间体走 emc_intermediate_category，兼容历史订单 JSON） */
  private formulaMaterialCategoryById = new Map<string, string>();
  /** materialCode -> 分类名（订单行常带 code；避免仅用 materialId 时的 Long 精度或缺字段问题） */
  private formulaMaterialCategoryByCode = new Map<string, string>();

  /** 注入依赖放在字段区而非 constructor 参数属性，避免部分 TSLint 对 member-ordering 误判 */
  private readonly message: NzMessageService;
  private readonly cdr: ChangeDetectorRef;
  private readonly modalRef: NzModalRef;
  private readonly formulaApi: FormulaApi;
  private readonly materialApi: MaterialApi;
  private readonly productionDataApi: ProductionDataApi;

  public constructor(
    message: NzMessageService,
    cdr: ChangeDetectorRef,
    modalRef: NzModalRef,
    formulaApi: FormulaApi,
    materialApi: MaterialApi,
    productionDataApi: ProductionDataApi
  ) {
    this.message = message;
    this.cdr = cdr;
    this.modalRef = modalRef;
    this.formulaApi = formulaApi;
    this.materialApi = materialApi;
    this.productionDataApi = productionDataApi;
    if (this.modalRef.getConfig().nzData) {
      const data = this.modalRef.getConfig().nzData as any;
      this.recordId = data.recordId || null;
    }
  }

  public ngOnInit(): void {
    this.loadEquipmentDisplayIndex();
    if (this.recordId) {
      this.loadDetail();
    } else {
      this.message.error('生产记录ID无效');
    }
  }

  public formatBallMillEquipmentDisplay(
    config: { equipmentId?: unknown; equipmentCode?: unknown; equipmentName?: unknown } | null | undefined
  ): string {
    return this.formatEquipmentConfigDisplay(
      config,
      this.ballMillEquipDisplayById,
      this.ballMillEquipDisplayByCode
    );
  }

  public formatHighMixEquipmentDisplay(
    config: { equipmentId?: unknown; equipmentCode?: unknown; equipmentName?: unknown } | null | undefined
  ): string {
    return this.formatEquipmentConfigDisplay(
      config,
      this.highMixEquipDisplayById,
      this.highMixEquipDisplayByCode
    );
  }

  public loadDetail(): void {
    if (!this.recordId) {
      return;
    }

    this.loading = true;

    this.formulaApi.getFormulaOrder(String(this.recordId)).subscribe({
      next: (res) => {
        this.loading = false;
        if ((res.code === 200 || res.code === 0) && res.data) {
          this.detailData = res.data;
          this.hydrateMaterialCategoryFromFormula(
            res.data.formulaId ?? (res.data as any)?.orderData?.formulaId
          );
        } else {
          this.message.error(res.message || '加载详情失败');
        }
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.message.error('加载详情失败: ' + err.message);
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  public goBack(): void {
    this.modalRef.destroy();
  }

  public getMaterialTypeText(): string {
    return this.detailData?.isTestMaterial ? '试验料' : '批量料';
  }

  public getTotalWeight(): number {
    const totalProd = this.detailData?.orderData?.totalWeight || this.detailData?.orderData?.['totalProduction'] || 0;
    if (typeof totalProd === 'string') {
      return parseFloat(totalProd) || 0;
    }
    return totalProd || 0;
  }

  public getMaxBagWeight(): number {
    const maxBag = this.detailData?.orderData?.maxBagWeight
      || this.detailData?.orderData?.['maxPackageWeight'] || 0;
    if (typeof maxBag === 'string') {
      return parseFloat(maxBag) || 0;
    }
    return maxBag || 0;
  }

  public getFormulaCheckMaterials(): any[] {
    const od = this.detailData?.orderData;
    if (!od) {
      return [];
    }
    // 与下单时「配方检查」首表一致：优先原始配方行（含 proportion），避免与高搅需求重量混淆
    const origin = od.originMaterials;
    if (Array.isArray(origin) && origin.length > 0) {
      return origin;
    }
    const fc = od.formulaCheckMaterials;
    if (Array.isArray(fc) && fc.length > 0) {
      return fc;
    }
    return od.highMixingMaterialDetails || od.highMixMaterials || [];
  }

  /**
   * 类型列：与配方检查弹窗一致——高搅单为 isMerged?球磨料:categoryName；球磨单等为 type（多为 categoryName）。
   * 中间体等行合并接口可能未带回 categoryName 时，从 orderData.originMaterials 按编码/ID 回退（与下单前配方行一致）。
   */
  public getMaterialTypeDisplay(item: any): string {
    if (!item) {
      return '-';
    }
    if (item.isMerged) {
      return '球磨料';
    }
    const direct = this.pickDisplayableMaterialTypeText(
      item.categoryName ?? item.type ?? item.materialType
    );
    if (direct) {
      return direct;
    }
    const fromOrigin = this.getMaterialTypeFromOriginMaterials(item);
    if (fromOrigin) {
      return fromOrigin;
    }
    const fromFormula = this.getMaterialCategoryFromFormulaCache(item);
    if (fromFormula) {
      return fromFormula;
    }
    const extra = this.pickDisplayableMaterialTypeText(
      item.intermediateCategoryName ?? item.middlewareTypeName ?? item.typeName
    );
    return extra || '-';
  }

  /**
   * 配方检查区「配比」列：仅展示配方百分比字段，不回落到 weight（与下单首表 {{ item.proportion }} 一致）。
   */
  public getFormulaCheckProportionDisplay(item: any): string | number {
    if (!item) {
      return '-';
    }
    const n = this.extractProportionOnlyNumber(item);
    if (n === null) {
      return '-';
    }
    return n;
  }

  /**
   * 配方检查区总配比：只对 proportion/ratio/percentage 求和，并消除浮点误差。
   */
  public getFormulaCheckTotalProportionDisplay(): string {
    const materials = this.getFormulaCheckMaterials();
    let sum = 0;
    for (const m of materials) {
      const n = this.extractProportionOnlyNumber(m);
      if (n !== null) {
        sum += n;
      }
    }
    const rounded = Math.round(sum * 1000) / 1000;
    return String(Math.round(rounded * 10) / 10);
  }

  /**
   * 配比列：优先配方百分比 proportion / ratio / percentage，缺省再用投料 weight / requiredWeight。
   */
  public getMaterialProportionDisplay(item: any): string | number {
    if (!item) {
      return '-';
    }
    const n = this.extractMaterialProportionNumber(item);
    if (n === 0 && !this.itemHasAnyProportionField(item)) {
      return '-';
    }
    return n;
  }

  public getHighMixMaterials(): any[] {
    return this.detailData?.orderData?.highMixingMaterialDetails
      || this.detailData?.orderData?.highMixMaterials
      || [];
  }

  public materialReplaceTraceText(item: { replacedFromMaterialCode?: string; materialCode?: string; code?: string }): string {
    return formatMaterialReplaceTrace(item);
  }

  public getBallMillMaterials(): any[] {
    return this.detailData?.orderData?.ballMillMaterialDetails
      || this.detailData?.orderData?.ballMillMaterials
      || [];
  }

  /**
   * 原材料状态（固体/液体/球磨）：来自 orderData 行上的 bh / newBh，与配方检查下单一致。
   * newBh：1=球磨，2=液体，3=固体；数值 bh 含义与同表 highMixingMaterialDetails 解析一致。
   */
  public getRawMaterialStateText(item: any): string {
    if (!item) return '-';
    const bh = item.bh;
    const newBh = item.newBh;
    if (typeof bh === 'string') {
      const s = bh.trim();
      if (s === '固体' || s === '液体' || s === '球磨' || s === '未知') return s;
    }
    const fromBh = this.parseMaterialStateCode(bh);
    if (fromBh !== null) {
      const label = this.materialStateLabelFromCode(fromBh);
      if (label) return label;
    }
    const fromNewBh = this.parseMaterialStateCode(newBh);
    if (fromNewBh !== null) {
      const label = this.materialStateLabelFromCode(fromNewBh);
      if (label) return label;
    }
    return '-';
  }

  public getRawMaterialStateClass(item: any): string {
    const text = this.getRawMaterialStateText(item);
    switch (text) {
      case '固体':
        return 'raw-state-solid';
      case '液体':
        return 'raw-state-liquid';
      case '球磨':
        return 'raw-state-ball-mill';
      case '未知':
        return 'raw-state-unknown';
      default:
        return 'raw-state-empty';
    }
  }

  public getCleaningLevelText(): string {
    const level = this.detailData?.orderData?.productionLineConfig?.cleaningLevel
      ?? this.detailData?.orderData?.['cleaningRequirement'];
    if (level === undefined || level === null) return '-';
    const cleaningLevelMap: { [key: number]: string } = {
      0: '无需清机',
      1: '全面清机',
      2: '简单清机',
      3: '局部清机'
    };
    if (typeof level === 'number') return cleaningLevelMap[level] || String(level);
    return String(level);
  }

  /**
   * 高搅主加料「添加方式」：仅映射 together / large_first，与下单工艺参数及 ADDITION_METHOD_OPTIONS 一致。
   */
  public getHighMixAdditionMethodText(method: string | undefined): string {
    if (!method) {
      return '-';
    }
    return HIGH_MIX_ADDITION_METHOD_LABEL[method] || method;
  }

  /**
   * 偶联剂「添加方式」：映射 manual / funnel / atomization，与 COUPLING_AGENT_METHOD_OPTIONS 一致。
   */
  public getCouplingAgentMethodText(method: string | undefined): string {
    if (!method) {
      return '-';
    }
    return COUPLING_AGENT_METHOD_LABEL[method] || method;
  }

  public getProcessTitle(): string {
    const model = this.detailData?.formulaName || '';
    const version = '';
    const weight = this.getTotalWeight();
    return `工艺参数设置 ${model}${version} ${model} 重量: ${weight}kg`;
  }

  public getHighMixTotalWeight(): number {
    const materials = this.getHighMixMaterials();
    return materials.reduce((sum: number, m: any) => sum + (m.weight || m.requiredWeight || 0), 0);
  }

  public getBallMillTotalWeight(): number {
    const materials = this.getBallMillMaterials();
    const fromData = this.detailData?.orderData?.ballMillTotalWeight;
    if (fromData) return fromData;
    return materials.reduce((sum: number, m: any) => sum + (m.weight || m.requiredWeight || 0), 0);
  }

  public getHighMixBagStats(): BagStatItem[] {
    const bagStats = this.detailData?.orderData?.['highMixBagStats']
      || this.detailData?.orderData?.['highStirBagStats'];
    if (Array.isArray(bagStats)) {
      return bagStats.map((b: any, i: number) => ({
        label: b.label || `第${i + 1}袋`,
        weight: b.weight || 0
      }));
    }
    const allBagStats = this.detailData?.orderData?.['bagStatistics'];
    if (Array.isArray(allBagStats)) {
      const highMixMaterials = this.getHighMixMaterials();
      const highMixBags = new Set<string>();
      highMixMaterials.forEach((m: any) => {
        if (m.bag) highMixBags.add(m.bag);
      });
      return allBagStats
        .filter((b: any) => b.totalWeight > 0 && highMixBags.has(b.bag))
        .map((b: any, i: number) => ({
          label: b.bag || `第${i + 1}袋`,
          weight: b.totalWeight || 0
        }));
    }
    return [];
  }

  public getHighMixBagStatsTotal(): number {
    return this.getHighMixBagStats().reduce((sum, b) => sum + b.weight, 0);
  }

  public getBallMillBagStats(): BagStatItem[] {
    const bagStats = this.detailData?.orderData?.['ballMillBagStats'];
    if (Array.isArray(bagStats)) {
      return bagStats.map((b: any, i: number) => ({
        label: b.label || `第${i + 1}袋`,
        weight: b.weight || 0
      }));
    }
    const ballMillHeader = this.detailData?.orderData?.['ballMillHeader'];
    if (ballMillHeader) {
      const reqWeight = ballMillHeader.requiredWeight || ballMillHeader.productionQuantity || 0;
      if (reqWeight > 0) {
        const maxBag = this.getMaxBagWeight();
        if (maxBag > 0 && reqWeight > maxBag) {
          const bags: BagStatItem[] = [];
          let remaining = reqWeight;
          let i = 1;
          while (remaining > 0) {
            const w = Math.min(remaining, maxBag);
            bags.push({ label: `袋${i}`, weight: parseFloat(w.toFixed(2)) });
            remaining -= w;
            remaining = parseFloat(remaining.toFixed(2));
            i++;
          }
          return bags;
        }
        return [{ label: '袋1', weight: reqWeight }];
      }
    }
    return [];
  }

  public getBallMillBagStatsTotal(): number {
    return this.getBallMillBagStats().reduce((sum, b) => sum + b.weight, 0);
  }

  public getGelTimeRange(): string {
    const config = this.detailData?.orderData?.extrusionConfig;
    if (!config) {
      return '-';
    }
    const t1 = config.timeRange1;
    const t2 = config.timeRange2;
    if (t1 !== undefined && t1 !== null && String(t1).trim() !== '' &&
        t2 !== undefined && t2 !== null && String(t2).trim() !== '') {
      return `${t1}~${t2}秒`;
    }
    const legacy = config.gelTimeRange;
    if (legacy !== undefined && legacy !== null && String(legacy).trim() !== '') {
      const s = String(legacy).trim();
      if (/(秒|min|分|钟)/i.test(s)) {
        return s;
      }
      return `${s}秒`;
    }
    if (t1 !== undefined && t1 !== null && String(t1).trim() !== '') {
      return `${t1}秒`;
    }
    return '-';
  }

  public getFlowLengthRange(): string {
    const config = this.detailData?.orderData?.extrusionConfig;
    if (!config) {
      return '-';
    }
    const f1 = config.flowLength1;
    const f2 = config.flowLength2;
    if (f1 !== undefined && f1 !== null && String(f1).trim() !== '' &&
        f2 !== undefined && f2 !== null && String(f2).trim() !== '') {
      return `${f1}~${f2}cm`;
    }
    const legacy = config.flowLengthRange;
    if (legacy !== undefined && legacy !== null && String(legacy).trim() !== '') {
      const s = String(legacy).trim();
      if (/(cm|厘米)/i.test(s)) {
        return s;
      }
      return `${s}cm`;
    }
    if (f1 !== undefined && f1 !== null && String(f1).trim() !== '') {
      return `${f1}cm`;
    }
    return '-';
  }

  /** 出料温度展示：数值后拼 ℃ */
  public formatExtrusionOutputTempDisplay(): string {
    const config = this.detailData?.orderData?.extrusionConfig;
    const v = config?.outputTemp ?? config?.dischargeTemperature;
    if (v === undefined || v === null || String(v).trim() === '') {
      return '-';
    }
    const s = String(v).trim();
    if (/[℃°]/.test(s) || /°\s*C/i.test(s)) {
      return s;
    }
    return `${s}℃`;
  }

  /** 需截料重量：数值后拼 kg */
  public formatExtrusionLoadWeightDisplay(): string {
    const config = this.detailData?.orderData?.extrusionConfig;
    const v = config?.loadWeight;
    if (v === undefined || v === null || String(v).trim() === '') {
      return '-';
    }
    const s = String(v).trim();
    if (/(kg|千克)/i.test(s)) {
      return s;
    }
    return `${s} kg`;
  }

  /**
   * 按配方ID拉取配比分类名，必要时按 materialId 调原料/中间体详情接口补全（getMaterial 会填充中间体分类）。
   */
  private hydrateMaterialCategoryFromFormula(formulaId: number | string | null | undefined): void {
    this.formulaMaterialCategoryById.clear();
    this.formulaMaterialCategoryByCode.clear();
    if (formulaId == null || formulaId === '') {
      return;
    }
    const fid = String(formulaId);
    this.formulaApi
      .getFormula(fid)
      .pipe(
        switchMap((fr) => {
          if ((fr.code === 200 || fr.code === 0) && fr.data) {
            const props =
              (fr.data as any).proportions ?? (fr.data as any).materials ?? [];
            for (const p of props as Array<{
              materialId?: unknown;
              materialCode?: unknown;
              categoryName?: unknown;
            }>) {
              const cn = this.pickDisplayableMaterialTypeText(p.categoryName);
              if (!cn) {
                continue;
              }
              const mc = (p.materialCode != null ? String(p.materialCode) : '').trim();
              if (mc) {
                this.formulaMaterialCategoryByCode.set(mc, cn);
              }
              if (p.materialId != null && p.materialId !== '') {
                this.formulaMaterialCategoryById.set(String(p.materialId), cn);
              }
            }
          }
          return this.enrichCategoryFromMaterialDetailApi();
        })
      )
      .subscribe({
        next: () => this.cdr.detectChanges(),
        error: () => this.cdr.detectChanges()
      });
  }

  /**
   * 先按 materialId 调详情，再对仍无分类的行按 materialCode 调列表（兼容无 id、Long 精度或配方行未带 categoryName）。
   */
  private enrichCategoryFromMaterialDetailApi() {
    return this.enrichCategoryByMaterialIds().pipe(
      switchMap(() => this.enrichCategoryByMaterialCodesFromList())
    );
  }

  /** 高搅行是否已在缓存中解析到分类名 */
  private rowHasCategoryCache(row: any): boolean {
    if (!row || row.isMerged) {
      return true;
    }
    const code = (row.code || row.materialCode || '').trim();
    const mid = row.materialId != null && row.materialId !== '' ? String(row.materialId) : '';
    return (
      (!!code && !!this.formulaMaterialCategoryByCode.get(code)) ||
      (!!mid && !!this.formulaMaterialCategoryById.get(mid))
    );
  }

  private mergeMaterialCategoryIntoCache(m: {
    id?: unknown;
    materialCode?: string;
    categoryName?: unknown;
  }): void {
    const cn = this.pickDisplayableMaterialTypeText(m.categoryName);
    if (!cn) {
      return;
    }
    if (m.id != null && m.id !== '') {
      this.formulaMaterialCategoryById.set(String(m.id), cn);
    }
    const mc = (m.materialCode || '').trim();
    if (mc) {
      this.formulaMaterialCategoryByCode.set(mc, cn);
    }
  }

  /** 对仍有 materialId 但未命中缓存的行调用 getMaterial */
  private enrichCategoryByMaterialIds() {
    const ids = new Set<string>();
    for (const row of this.getHighMixMaterials()) {
      if (this.rowHasCategoryCache(row)) {
        continue;
      }
      const mid = row.materialId != null && row.materialId !== '' ? String(row.materialId) : '';
      if (mid) {
        ids.add(mid);
      }
    }
    if (ids.size === 0) {
      return of(null);
    }
    const reqs = [...ids].map((id) =>
      this.materialApi.getMaterial(id).pipe(catchError(() => of({ code: 500 as const, data: null })))
    );
    return forkJoin(reqs).pipe(
      tap((results) => {
        for (const res of results) {
          if ((res.code === 200 || res.code === 0) && res.data) {
            this.mergeMaterialCategoryIntoCache(
              res.data as { id?: unknown; materialCode?: string; categoryName?: unknown }
            );
          }
        }
      }),
      rxjsMap(() => null)
    );
  }

  /** 对仍无分类且有编码的行按 code 查询列表（list 接口会 format 原料/中间体分类名） */
  private enrichCategoryByMaterialCodesFromList() {
    const codes = new Set<string>();
    for (const row of this.getHighMixMaterials()) {
      if (this.rowHasCategoryCache(row)) {
        continue;
      }
      const code = (row.code || row.materialCode || '').trim();
      if (code) {
        codes.add(code);
      }
    }
    if (codes.size === 0) {
      return of(null);
    }
    const page = { enable: true, count: 1, pageNum: 1, pageSize: 10 };
    const reqs = [...codes].map((materialCode) => {
      const query: MaterialQuery = { materialCode, pageParam: page };
      return this.materialApi.listMaterial(query).pipe(
        catchError(() => of({ code: 500 as const, data: null as unknown } as { code: number; data: unknown }))
      );
    });
    return forkJoin(reqs).pipe(
      tap((results) => {
        for (const res of results) {
          if ((res.code === 200 || res.code === 0) && Array.isArray(res.data) && res.data.length) {
            this.mergeMaterialCategoryIntoCache(
              res.data[0] as { id?: unknown; materialCode?: string; categoryName?: unknown }
            );
          }
        }
      }),
      rxjsMap(() => null)
    );
  }

  /** 排除原料/中间体枚举数值 1、2 等无展示意义的 materialType */
  private pickDisplayableMaterialTypeText(raw: any): string | null {
    if (raw === undefined || raw === null) {
      return null;
    }
    if (typeof raw === 'number') {
      if (raw === 1 || raw === 2) {
        return null;
      }
      return String(raw);
    }
    const s = String(raw).trim();
    if (s === '') {
      return null;
    }
    return s;
  }

  private getMaterialTypeFromOriginMaterials(item: any): string | null {
    const origins = this.detailData?.orderData?.originMaterials;
    if (!Array.isArray(origins) || origins.length === 0) {
      return null;
    }
    const code = (item.code || item.materialCode || '').trim();
    const mid = item.materialId != null && item.materialId !== '' ? String(item.materialId) : '';
    const itemName = (item.name || item.materialName || '').trim();
    for (const o of origins) {
      const oCode = (o.materialCode || o.code || '').trim();
      const oId = o.id != null && o.id !== '' ? String(o.id) : '';
      const oName = (o.materialName || o.name || '').trim();
      const matchByCode = !!code && !!oCode && oCode === code;
      const matchById = !!mid && !!oId && oId === mid;
      const matchByName = !!itemName && !!oName && oName === itemName;
      if (!matchByCode && !matchById && !matchByName) {
        continue;
      }
      const text = this.pickDisplayableMaterialTypeText(
        o.categoryName ?? o.type ?? o.materialTypeName ?? o.middlewareTypeName
      );
      if (text) {
        return text;
      }
    }
    return null;
  }

  private getMaterialCategoryFromFormulaCache(item: any): string | null {
    const code = (item.code || item.materialCode || '').trim();
    if (code) {
      const byCode = this.formulaMaterialCategoryByCode.get(code);
      if (byCode) {
        return byCode;
      }
    }
    const mid =
      item.materialId != null && item.materialId !== '' ? String(item.materialId) : '';
    if (!mid) {
      return null;
    }
    return this.formulaMaterialCategoryById.get(mid) || null;
  }

  private extractProportionOnlyNumber(m: any): number | null {
    if (!m) {
      return null;
    }
    const keys = ['proportion', 'ratio', 'percentage'] as const;
    for (const k of keys) {
      const v = m[k];
      if (v === undefined || v === null || v === '') {
        continue;
      }
      if (typeof v === 'number' && !isNaN(v)) {
        return v;
      }
      if (typeof v === 'string') {
        const n = parseFloat(v.trim());
        if (!isNaN(n)) {
          return n;
        }
      }
    }
    return null;
  }

  private extractMaterialProportionNumber(m: any): number {
    if (!m) {
      return 0;
    }
    const keys = ['proportion', 'ratio', 'percentage', 'weight', 'requiredWeight'] as const;
    for (const k of keys) {
      const v = m[k];
      if (v === undefined || v === null || v === '') {
        continue;
      }
      if (typeof v === 'number' && !isNaN(v)) {
        return v;
      }
      if (typeof v === 'string') {
        const n = parseFloat(v.trim());
        if (!isNaN(n)) {
          return n;
        }
      }
    }
    return 0;
  }

  private itemHasAnyProportionField(item: any): boolean {
    if (!item) {
      return false;
    }
    return ['proportion', 'ratio', 'percentage', 'weight', 'requiredWeight'].some((k) => {
      const v = item[k];
      return v !== undefined && v !== null && v !== '';
    });
  }

  /**
   * 拉取球磨/高搅设备字典，供工艺参数区展示设备名称（非裸编码）。
   */
  private loadEquipmentDisplayIndex(): void {
    const pageQuery = {
      pageParam: { enable: true, pageNum: 1, pageSize: 500, count: 0 },
      sortParam: { enable: false, orderBy: '', sort: 'asc' as const }
    };
    forkJoin({
      ball: this.productionDataApi.listEquipment({
        ...pageQuery,
        equipmentType: EQUIPMENT_TYPE_BALL_MILL
      } as any),
      high: this.productionDataApi.listEquipment({
        ...pageQuery,
        equipmentType: EQUIPMENT_TYPE_HIGH_SPEED_MIX
      } as any)
    }).subscribe({
      next: ({ ball, high }) => {
        const fillMaps = (
          rows: any[] | undefined,
          byId: Map<string, string>,
          byCode: Map<string, string>
        ) => {
          (rows || []).forEach((row: any) => {
            const name = (row.equipmentName && String(row.equipmentName).trim()) || '';
            const code = row.equipmentCode != null ? String(row.equipmentCode).trim() : '';
            const label = name || code || (row.id != null ? String(row.id) : '-');
            if (row.id != null) {
              byId.set(String(row.id), label);
            }
            if (code) {
              byCode.set(code, label);
            }
          });
        };
        if (ball.code === HttpStatus.Success) {
          fillMaps(ball.data, this.ballMillEquipDisplayById, this.ballMillEquipDisplayByCode);
        }
        if (high.code === HttpStatus.Success) {
          fillMaps(high.data, this.highMixEquipDisplayById, this.highMixEquipDisplayByCode);
        }
        this.cdr.detectChanges();
      },
      error: () => {
        this.cdr.detectChanges();
      }
    });
  }

  private formatEquipmentConfigDisplay(
    config: { equipmentId?: unknown; equipmentCode?: unknown; equipmentName?: unknown } | null | undefined,
    byId: Map<string, string>,
    byCode: Map<string, string>
  ): string {
    if (!config || typeof config !== 'object') {
      return '-';
    }
    const named = config.equipmentName;
    if (named !== undefined && named !== null && String(named).trim() !== '') {
      return String(named).trim();
    }
    const idRaw = config.equipmentId;
    const codeRaw = config.equipmentCode;
    const idStr = idRaw !== undefined && idRaw !== null && String(idRaw).trim() !== '' ? String(idRaw).trim() : '';
    const codeStr = codeRaw !== undefined && codeRaw !== null && String(codeRaw).trim() !== '' ? String(codeRaw).trim() : '';
    if (idStr && byId.has(idStr)) {
      const fromId = byId.get(idStr);
      if (fromId !== undefined) {
        return fromId;
      }
    }
    if (codeStr && byCode.has(codeStr)) {
      const fromCode = byCode.get(codeStr);
      if (fromCode !== undefined) {
        return fromCode;
      }
    }
    if (idStr && byCode.has(idStr)) {
      const legacy = byCode.get(idStr);
      if (legacy !== undefined) {
        return legacy;
      }
    }
    if (codeStr) {
      return codeStr;
    }
    if (idStr) {
      return idStr;
    }
    return '-';
  }

  private parseMaterialStateCode(value: any): number | null {
    if (value === undefined || value === null || value === '') {
      return null;
    }
    if (typeof value === 'number' && !isNaN(value)) {
      return value;
    }
    if (typeof value === 'string') {
      const n = parseInt(value.trim(), 10);
      if (!isNaN(n)) return n;
    }
    return null;
  }

  private materialStateLabelFromCode(code: number): string | null {
    switch (code) {
      case 1:
        return '球磨';
      case 2:
        return '液体';
      case 3:
        return '固体';
      default:
        return null;
    }
  }
}
