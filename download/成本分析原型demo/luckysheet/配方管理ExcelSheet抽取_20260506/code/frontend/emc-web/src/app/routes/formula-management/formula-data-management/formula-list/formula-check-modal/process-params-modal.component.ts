import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Inject, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalRef, NZ_MODAL_DATA } from 'ng-zorro-antd/modal';
import { DictionaryApi, FormulaApi, ProductionDataApi } from '@core/api';
import { SettingsService } from '@core/settings';
import { HttpStatus } from '@shared/consts';
import { forkJoin, Subject } from 'rxjs';
import { throttleTime, filter, takeUntil, distinctUntilChanged } from 'rxjs/operators';

/** 与后端 EquipmentTypeEnum 一致：球磨=2，高搅=3 */
const EQUIPMENT_TYPE_BALL_MILL = 2;
const EQUIPMENT_TYPE_HIGH_SPEED_MIX = 3;
import {
  ADDITION_METHOD_OPTIONS,
  BALL_MILL_TIME_OPTIONS,
  CENTRIFUGE_SPEED_OPTIONS,
  CLEANING_LEVEL_OPTIONS,
  COUPLING_AGENT_FLOW_RATE_OPTIONS,
  COUPLING_AGENT_METHOD_OPTIONS,
  POST_MIX_SPEED_OPTIONS,
  PRODUCTION_LINE_OPTIONS,
  ReferenceBatch
} from './interface';

@Component({
  selector: 'app-process-params-modal',
  templateUrl: './process-params-modal.component.html',
  styleUrls: ['./process-params-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProcessParamsModalComponent implements OnInit, OnDestroy {

  formulaData: any;
  processForm: FormGroup;

  // 提交状态标识 - 用于防重复点击
  isSubmitting = false;

  // 选项数据
  productionLineOptions = PRODUCTION_LINE_OPTIONS;
  cleaningLevelOptions = CLEANING_LEVEL_OPTIONS;
  ballMillTimeOptions = BALL_MILL_TIME_OPTIONS;
  additionMethodOptions = ADDITION_METHOD_OPTIONS;
  postMixSpeedOptions = POST_MIX_SPEED_OPTIONS;
  couplingAgentMethodOptions = COUPLING_AGENT_METHOD_OPTIONS;
  couplingAgentFlowRateOptions = COUPLING_AGENT_FLOW_RATE_OPTIONS;
  centrifugeSpeedOptions = CENTRIFUGE_SPEED_OPTIONS;
  bladeCombinationOptions: Array<{label: string, value: string}> = [];
  solubleMeshOptions: Array<{label: string, value: string}> = [];

  /** 工艺参数-球磨机下拉（value 为设备 id 字符串） */
  ballMillEquipmentOptions: Array<{ label: string; value: string; code: string }> = [];
  /** 工艺参数-高搅机下拉 */
  highMixEquipmentOptions: Array<{ label: string; value: string; code: string }> = [];

  /** 当前产线下可选参考批号（动态查询） */
  referenceBatches: ReferenceBatch[] = [];

  referenceBatchesLoading = false;

  /** 设备列表已加载后再回填工艺参数，便于下拉展示历史所选设备 */
  private processEquipmentLoaded = false;
  private pendingFillOrderData: { orderData: any; opts?: { preserveReferenceBatch?: string } } | null = null;

  // 节流Subject - 用于控制按钮点击频率
  private saveClick$ = new Subject<void>();
  private destroy$ = new Subject<void>();

  /** 注入依赖须声明在构造函数前，避免 TSLint member-ordering 将参数属性误判为「constructor 之后的 private」 */
  private readonly modal: NzModalRef;
  private readonly message: NzMessageService;
  private readonly cdr: ChangeDetectorRef;
  private readonly fb: FormBuilder;
  private readonly formulaApi: FormulaApi;
  private readonly dictionaryApi: DictionaryApi;
  private readonly productionDataApi: ProductionDataApi;
  private readonly settingsService: SettingsService;
  private readonly data: any;

  constructor(
    modal: NzModalRef,
    message: NzMessageService,
    cdr: ChangeDetectorRef,
    fb: FormBuilder,
    formulaApi: FormulaApi,
    dictionaryApi: DictionaryApi,
    productionDataApi: ProductionDataApi,
    settingsService: SettingsService,
    @Inject(NZ_MODAL_DATA) data: any
  ) {
    this.modal = modal;
    this.message = message;
    this.cdr = cdr;
    this.fb = fb;
    this.formulaApi = formulaApi;
    this.dictionaryApi = dictionaryApi;
    this.productionDataApi = productionDataApi;
    this.settingsService = settingsService;
    this.data = data;

    this.processForm = this.fb.group({
      // 基本信息
      productionLine: ['63线', [Validators.required]],
      maxParticleSize: ['', [Validators.required]],
      cleaningLevel: [1, [Validators.required]],
      referenceBatchNumber: [null],

      // 球磨参数
      ballMillWeight: [40],
      ballMillTime: [1.5, [Validators.required]],
      ballMillSpeed: [null],
      ballMillEquipmentId: [null],

      // 高搅参数
      highMixWeight: [40],
      additionMethod: ['together', [Validators.required]],
      liquidAddTime: [18],
      highMixEquipmentId: [null],

      // 分散机设置
      needDispersion: [false],
      crushingPressure: [''],
      feedingPressure: [''],
      feedingSpeed: [''],
      airDrawFrequency: [''],

      // 后混设置（默认不执行；勾选「需要执行」后校验并提交）
      needPostMix: [false],
      postMixTime: [null],
      postMixSpeed: [12],
      needMagneticSeparation: [false],
      magneticSeparationTime: [null],

      // 偶联剂添加方式
      couplingAgentMethod: ['atomization', [Validators.required]],
      couplingAgentPressure1: [null],
      couplingAgentPressure2: [null],
      couplingAgentAmount: [null],
      couplingAgentTime: [null],
      couplingAgentFlowRate: [null],
      manualDropTime: [''],

      // 挤出参数
      extrusionMandrel: [''],
      extrusionZone2: [''],
      extrusionZone3: [''],
      extrusionZone4: [''],
      extrusionZone5: [''],
      extrusionQuantitativeFeeding: [''],
      extrusionMainSpeed: [''],
      extrusionCrusherSpeed: [''],
      extrusionThickness: [''],
      extrusionMesh: [''],
      extrusionTimeRange1: [''],
      extrusionTimeRange2: [''],
      extrusionFlowLength1: [''],
      extrusionFlowLength2: [''],
      extrusionSolubleMesh: [''],
      extrusionOutputTemp: [''],
      extrusionLoadWeight: [''],
      extrusionBladeCombination: [''],
      processUsage: [''],

      // 离心参数（默认不执行）
      needCentrifuge: [false],
      centrifugeHeaterCurrentHeat: [null],
      centrifugeHeaterCurrentOpen: [null],
      centrifugeSpeed: [18],
      centrifugeVibrationFreq: [null],
      centrifugeCoolerTemp: [null],

      // 测试相关
      needPriceTest: [false],

      /** 球磨/高搅/挤出是否执行（写入订单 JSON，与后端拆解工序一致） */
      needBallMillExecution: [true],
      needHighMixExecution: [true],
      needExtrusionExecution: [true]
    });
  }

  public ngOnInit(): void {
    this.formulaData = this.data?.formulaData;

    // 初始化节流订阅 - 1秒内只允许触发一次
    this.saveClick$.pipe(
      throttleTime(1000),
      filter(() => !this.isSubmitting),
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.doSave();
    });

    // 获取叶片组合字典数据
    this.loadBladeCombinationOptions();

    // 获取可溶性筛网目数字典数据
    this.loadSolubleMeshOptions();

    this.loadProcessEquipmentOptions();

    // 设置最大颗粒度为FormulaCheckModalComponent传入的值
    if (this.data?.maxParticleSize) {
      this.processForm.patchValue({
        maxParticleSize: this.data.maxParticleSize
      });
    }

    // 如果有球磨单数据，设置默认的球磨料重量
    if (this.hasBallMillData()) {
      const totalWeight = this.getBallMillTotalWeight();
      this.processForm.patchValue({
        ballMillWeight: totalWeight
      });
    }

    // 设置高搅重量的默认值为高搅单中所有数据需求质量的总和
    const highMixTotalWeight = this.getHighMixTotalWeight();
    this.processForm.patchValue({
      highMixWeight: highMixTotalWeight
    });

    // 可选工序：勾选联动清空、动态校验（提交前仅校验已勾选工序）
    this.processForm.get('needDispersion')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(checked => {
      if (!checked) {
        this.processForm.patchValue({
          crushingPressure: '',
          feedingPressure: '',
          feedingSpeed: '',
          airDrawFrequency: ''
        }, { emitEvent: false });
      }
      this.refreshOptionalProcessValidators();
      this.cdr.markForCheck();
    });

    this.processForm.get('needPostMix')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(on => {
      if (!on) {
        this.processForm.patchValue({ postMixTime: null, postMixSpeed: 12 }, { emitEvent: false });
      } else if (this.processForm.get('postMixSpeed')?.value == null || this.processForm.get('postMixSpeed')?.value === '') {
        this.processForm.patchValue({ postMixSpeed: 12 }, { emitEvent: false });
      }
      this.refreshOptionalProcessValidators();
      this.cdr.markForCheck();
    });

    this.processForm.get('needMagneticSeparation')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(on => {
      if (!on) {
        this.processForm.patchValue({ magneticSeparationTime: null }, { emitEvent: false });
      } else {
        const t = this.processForm.get('magneticSeparationTime')?.value;
        if (t == null || t === '') {
          this.processForm.patchValue({ magneticSeparationTime: '18' }, { emitEvent: false });
        }
      }
      this.cdr.markForCheck();
    });

    this.processForm.get('needCentrifuge')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(on => {
      if (!on) {
        this.processForm.patchValue({
          centrifugeHeaterCurrentHeat: null,
          centrifugeHeaterCurrentOpen: null,
          centrifugeSpeed: 18,
          centrifugeVibrationFreq: null,
          centrifugeCoolerTemp: null
        }, { emitEvent: false });
      } else if (this.processForm.get('centrifugeSpeed')?.value == null || this.processForm.get('centrifugeSpeed')?.value === '') {
        this.processForm.patchValue({ centrifugeSpeed: 18 }, { emitEvent: false });
      }
      this.refreshOptionalProcessValidators();
      this.cdr.markForCheck();
    });

    this.refreshOptionalProcessValidators();

    const cr = this.data?.checkResult;
    if (cr) {
      this.processForm.patchValue({
        needBallMillExecution: cr.needScheduling !== false,
        needHighMixExecution: cr.needHighMixExecution !== false,
        needExtrusionExecution: cr.needExtrusionExecution !== false
      }, { emitEvent: false });
    }
    this.refreshExecutionFlagsValidators();

    this.processForm.get('needBallMillExecution')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.refreshExecutionFlagsValidators();
      this.cdr.markForCheck();
    });
    this.processForm.get('needHighMixExecution')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.refreshExecutionFlagsValidators();
      this.cdr.markForCheck();
    });
    this.processForm.get('needExtrusionExecution')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.refreshExecutionFlagsValidators();
      this.cdr.markForCheck();
    });

    // 监听偶联剂添加方式变化
    this.processForm.get('couplingAgentMethod')?.valueChanges.subscribe(method => {
      if (method !== 'manual') {
        this.processForm.patchValue({
          manualDropTime: ''
        });
      }
      if (method !== 'funnel') {
        this.processForm.patchValue({
          couplingAgentFlowRate: null
        });
      }
    });

    // 产线变更时重新加载该产线下的参考批号
    this.processForm.get('productionLine')?.valueChanges.pipe(
      distinctUntilChanged(),
      takeUntil(this.destroy$)
    ).subscribe((line) => {
      this.processForm.patchValue({ referenceBatchNumber: null }, { emitEvent: false });
      this.loadReferenceBatchesForLine(line);
    });
    this.loadReferenceBatchesForLine(this.processForm.get('productionLine')?.value);

    // 查询该配方最近一次下单记录，填充工艺参数（在设备列表返回后再填充，避免下拉无选项）
    if (this.formulaData?.id) {
      this.formulaApi.getLatestFormulaOrder(this.formulaData.id).subscribe({
        next: (response) => {
          if (response.code === HttpStatus.Success && response.data?.orderData) {
            this.fillFormFromOrderDataWhenReady(response.data.orderData);
          }
        }
      });
    }
  }

  // 根据所选批号从服务端加载该单下单时保存的工艺参数
  useReferenceBatch(): void {
    const batchNo = this.processForm.get('referenceBatchNumber')?.value;
    const productionLine = this.processForm.get('productionLine')?.value;
    if (!batchNo) {
      this.message.warning('请先选择参考批号');
      return;
    }
    if (!productionLine) {
      this.message.warning('请先选择生产产线');
      return;
    }

    this.formulaApi.getFormulaOrderByBatchAndLine(String(batchNo), String(productionLine)).subscribe({
      next: (response) => {
        if (response.code === HttpStatus.Success && response.data?.orderData) {
          // 历史单里 referenceBatchNumber 常为空，需保留用户当前所选批号，避免被 patch 成 null
          this.fillFormFromOrderDataWhenReady(response.data.orderData, { preserveReferenceBatch: String(batchNo) });
          this.cdr.markForCheck();
          this.message.success('已根据参考批号加载工艺参数');
        } else {
          this.message.error(response.message || '未找到该批号的工艺参数');
        }
      },
      error: () => this.message.error('加载工艺参数失败')
    });
  }

  // 公开方法 - 触发节流
  save(): void {
    this.saveClick$.next();
  }

  // 判断是否有球磨单数据
  hasBallMillData(): boolean {
    const checkResult = this.data?.checkResult;
    return checkResult?.ballMillList && checkResult.ballMillList.length > 0;
  }

  /**
   * 球磨重量（工艺参数展示/默认值）：优先与检查下单页「球磨单」生产总量 productionQuantity 一致；
   * 未填写生产总量时回退为 requiredWeight / 明细需求重量合计。
   */
  getBallMillTotalWeight(): number {
    const checkResult = this.data?.checkResult;
    if (!checkResult) {
      return 0;
    }

    const headers = checkResult.ballMillHeaders;
    if (headers?.length) {
      const fromProduction = headers.reduce((sum: number, h: any) => {
        const q = Number(h?.productionQuantity);
        return sum + (Number.isFinite(q) ? q : 0);
      }, 0);
      if (fromProduction > 0) {
        return fromProduction;
      }
      const n = Number(headers[0]?.requiredWeight);
      if (Number.isFinite(n) && n > 0) {
        return n;
      }
    }

    const list = checkResult.ballMillList;
    if (!list?.length) {
      return 0;
    }

    return list.reduce(
      (total: number, ballMill: any) => total + (Number(ballMill.requiredWeight) || 0),
      0
    );
  }

  /**
   * 高搅重量（工艺参数展示/默认值）：与检查下单页「总生产量」一致；
   * 未填写时回退为高搅单原料需求重量合计。
   */
  getHighMixTotalWeight(): number {
    const checkResult = this.data?.checkResult;
    if (!checkResult) {
      return 0;
    }

    const tp = parseFloat(String(checkResult.totalProduction ?? '').trim());
    if (Number.isFinite(tp) && tp > 0) {
      return tp;
    }

    if (!checkResult.materials?.length) {
      return 0;
    }
    return checkResult.materials.reduce(
      (total: number, material: any) => total + (Number(material.weight) || 0),
      0
    );
  }

  trackByFn(index: number, item: any): any {
    return item.value || index;
  }

  trackByEquipmentId(_index: number, item: { value: string }): string {
    return item.value;
  }

  trackByBatchRef(_index: number, batch: ReferenceBatch): string {
    return batch.batchNo;
  }

  getExtrusionControlName(index: number): string {
    const controlNames = [
      'extrusionZone2', 'extrusionZone3', 'extrusionZone4', 'extrusionZone5', 'extrusionMandrel',
      'extrusionQuantitativeFeeding', 'extrusionMainSpeed', 'extrusionCrusherSpeed', 'extrusionThickness'
    ];
    return controlNames[index] || '';
  }

  getExtrusionPlaceholder(index: number): string {
    const placeholders = [
      '18', '18', '18', '18', '110',
      '100±10kg/h', '240±20RPM', '33±5HZ', '2-3.5mm'
    ];
    return placeholders[index] || '';
  }

  getInputWidth(index: number): number {
    // 为不同的输入框设置不同的宽度
    const widths = [60, 60, 60, 60, 110, 110, 110, 80, 80];
    return widths[index] || 60;
  }

  // 发起测试委托单
  initiateTestCommission(): void {
    // TODO: 实现发起测试委托单的逻辑
    this.message.info('发起测试委托单功能待实现');
  }

  // 加载叶片组合选项
  loadBladeCombinationOptions(): void {
    this.dictionaryApi.getDictionary('1').subscribe({
      next: (response) => {
        if (response.code === HttpStatus.Success && response.data) {
          this.bladeCombinationOptions = (response.data.enums || []).map((item: any) => ({
            label: item.name,
            value: item.name
          }));

          // 设置默认值（selected为true的项）
          const defaultItem = (response.data.enums || []).find((item: any) => item.selected);
          if (defaultItem) {
            this.processForm.patchValue({
              extrusionBladeCombination: defaultItem.name
            });
          }

          this.cdr.markForCheck();
        }
      },
      error: () => {
        this.message.error('获取叶片组合选项失败');
      }
    });
  }

  // 加载可溶性筛网目数选项
  loadSolubleMeshOptions(): void {
    this.dictionaryApi.getDictionary('2').subscribe({
      next: (response) => {
        if (response.code === HttpStatus.Success && response.data) {
          this.solubleMeshOptions = (response.data.enums || []).map((item: any) => ({
            label: item.name,
            value: item.name
          }));

          // 设置默认值（selected为true的项）
          const defaultItem = (response.data.enums || []).find((item: any) => item.selected);
          if (defaultItem) {
            this.processForm.patchValue({
              extrusionSolubleMesh: defaultItem.name
            });
          }

          this.cdr.markForCheck();
        }
      },
      error: () => {
        this.message.error('获取可溶性筛网目数选项失败');
      }
    });
  }

  public ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /** 拉取球磨/高搅设备作为工艺参数下拉数据源 */
  private loadProcessEquipmentOptions(): void {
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
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: ({ ball, high }) => {
          if (ball.code === HttpStatus.Success) {
            this.ballMillEquipmentOptions = this.mapEquipmentRows(ball.data);
          }
          if (high.code === HttpStatus.Success) {
            this.highMixEquipmentOptions = this.mapEquipmentRows(high.data);
          }
          this.processEquipmentLoaded = true;
          if (this.pendingFillOrderData) {
            const p = this.pendingFillOrderData;
            this.pendingFillOrderData = null;
            this.applyFillFormFromOrderData(p.orderData, p.opts);
          }
          this.cdr.markForCheck();
        },
        error: () => {
          this.message.error('加载设备列表失败');
          this.processEquipmentLoaded = true;
          if (this.pendingFillOrderData) {
            const p = this.pendingFillOrderData;
            this.pendingFillOrderData = null;
            this.applyFillFormFromOrderData(p.orderData, p.opts);
          }
          this.cdr.markForCheck();
        }
      });
  }

  private mapEquipmentRows(data: any): Array<{ label: string; value: string; code: string }> {
    return (data || []).map((row: any) => {
      const name = (row.equipmentName && String(row.equipmentName).trim()) || '';
      const code = row.equipmentCode != null ? String(row.equipmentCode).trim() : '';
      const label = name || code || String(row.id ?? '');
      return { label, value: String(row.id), code };
    });
  }

  /**
   * 回填工艺参数设备下拉：value 须为设备主键字符串。
   * 历史订单可能仅正确保存 equipmentCode，或将编码误写入 equipmentId，需按编码在选项中反查主键。
   */
  private resolveEquipmentFormValue(
    options: Array<{ label: string; value: string; code: string }>,
    equipmentId: number | string | null | undefined,
    equipmentCode?: string | null
  ): string | null {
    const idStr = equipmentId != null && equipmentId !== '' ? String(equipmentId).trim() : '';
    const codeStr = equipmentCode != null && String(equipmentCode).trim() !== ''
      ? String(equipmentCode).trim()
      : '';

    if (idStr && options.some(o => o.value === idStr)) {
      return idStr;
    }
    if (codeStr) {
      const byCode = options.find(o => (o.code || '').trim() === codeStr);
      if (byCode) {
        return byCode.value;
      }
    }
    if (idStr) {
      const byLegacyCode = options.find(o => (o.code || '').trim() === idStr);
      if (byLegacyCode) {
        return byLegacyCode.value;
      }
    }
    if (idStr) {
      return idStr;
    }
    return null;
  }

  /** 历史订单中的设备若已不在当前列表，补一条可选项避免无法展示 */
  private ensureEquipmentOption(
    options: Array<{ label: string; value: string; code: string }>,
    equipmentId: number | string | null | undefined,
    equipmentCode?: string | null
  ): void {
    const idStr = equipmentId != null && equipmentId !== '' ? String(equipmentId).trim() : '';
    const codeStr = equipmentCode != null && String(equipmentCode).trim() !== ''
      ? String(equipmentCode).trim()
      : '';

    if (idStr && options.some(o => o.value === idStr)) {
      return;
    }
    if (codeStr && options.some(o => (o.code || '').trim() === codeStr)) {
      return;
    }
    if (idStr && options.some(o => (o.code || '').trim() === idStr)) {
      return;
    }
    const fallbackValue = idStr || codeStr;
    if (!fallbackValue) {
      return;
    }
    const label = codeStr || idStr;
    options.push({ label, value: fallbackValue, code: codeStr || idStr });
  }

  private fillFormFromOrderDataWhenReady(
    orderData: any,
    opts?: { preserveReferenceBatch?: string }
  ): void {
    if (!this.processEquipmentLoaded) {
      this.pendingFillOrderData = { orderData, opts };
      return;
    }
    this.applyFillFormFromOrderData(orderData, opts);
  }

  private applyFillFormFromOrderData(
    orderData: any,
    opts?: { preserveReferenceBatch?: string }
  ): void {
    const ballConfig = orderData.ballMillConfig || {};
    const highConfig = orderData.highMixConfig || {};
    this.ensureEquipmentOption(this.ballMillEquipmentOptions, ballConfig.equipmentId, ballConfig.equipmentCode);
    this.ensureEquipmentOption(this.highMixEquipmentOptions, highConfig.equipmentId, highConfig.equipmentCode);
    this.fillFormFromOrderData(orderData, opts);
  }

  private pickEquipmentPayload(
    equipmentId: string | null | undefined,
    options: Array<{ value: string; code: string }>
  ): { equipmentId: number; equipmentCode: string } | Record<string, never> {
    if (equipmentId == null || equipmentId === '') {
      return {};
    }
    const row = options.find(o => o.value === String(equipmentId));
    return {
      equipmentId: Number(equipmentId),
      equipmentCode: row?.code || ''
    };
  }

  /** 按产线拉取已有下单且批号非空的批号列表（不按订单状态过滤） */
  private loadReferenceBatchesForLine(productionLine: string | null | undefined): void {
    if (!productionLine || !String(productionLine).trim()) {
      this.referenceBatches = [];
      this.cdr.markForCheck();
      return;
    }
    this.referenceBatchesLoading = true;
    this.cdr.markForCheck();
    this.formulaApi.listReferenceBatchesByProductionLine(String(productionLine).trim()).subscribe({
      next: (response) => {
        this.referenceBatchesLoading = false;
        if (response.code === HttpStatus.Success && Array.isArray(response.data)) {
          this.referenceBatches = (response.data as ReferenceBatch[]).map((row: any) => ({
            batchNo: row.batchNo,
            createTime: row.createTime
          }));
        } else {
          this.referenceBatches = [];
        }
        this.cdr.markForCheck();
      },
      error: () => {
        this.referenceBatchesLoading = false;
        this.referenceBatches = [];
        this.message.error('加载参考批号列表失败');
        this.cdr.markForCheck();
      }
    });
  }

  /** 球磨/高搅/挤出「需要执行」为否时，不校验对应段必填项 */
  private refreshExecutionFlagsValidators(): void {
    const needBm = !!this.processForm.get('needBallMillExecution')?.value && this.hasBallMillData();
    const needHm = !!this.processForm.get('needHighMixExecution')?.value;
    const ballTime = this.processForm.get('ballMillTime');
    if (needBm) {
      ballTime?.setValidators([Validators.required]);
    } else {
      ballTime?.clearValidators();
    }
    ballTime?.updateValueAndValidity({ emitEvent: false });

    const addCtrl = this.processForm.get('additionMethod');
    if (needHm) {
      addCtrl?.setValidators([Validators.required]);
    } else {
      addCtrl?.clearValidators();
    }
    addCtrl?.updateValueAndValidity({ emitEvent: false });

    const couplingMethodCtrl = this.processForm.get('couplingAgentMethod');
    if (needHm) {
      couplingMethodCtrl?.setValidators([Validators.required]);
    } else {
      couplingMethodCtrl?.clearValidators();
    }
    couplingMethodCtrl?.updateValueAndValidity({ emitEvent: false });
  }

  /** 后混/离心勾选后才对部分字段做 required 校验，避免未执行工序阻塞提交 */
  private refreshOptionalProcessValidators(): void {
    const needPost = !!this.processForm.get('needPostMix')?.value;
    const needCen = !!this.processForm.get('needCentrifuge')?.value;

    const postMixSpeedCtrl = this.processForm.get('postMixSpeed');
    if (needPost) {
      postMixSpeedCtrl?.setValidators([Validators.required]);
    } else {
      postMixSpeedCtrl?.clearValidators();
    }
    postMixSpeedCtrl?.updateValueAndValidity({ emitEvent: false });

    const centrifugeSpeedCtrl = this.processForm.get('centrifugeSpeed');
    if (needCen) {
      centrifugeSpeedCtrl?.setValidators([Validators.required]);
    } else {
      centrifugeSpeedCtrl?.clearValidators();
    }
    centrifugeSpeedCtrl?.updateValueAndValidity({ emitEvent: false });
  }

  // 实际保存逻辑 - 保存工艺参数并创建配方检查下单
  private doSave(): void {
    if (this.isSubmitting) {
      return;
    }

    this.refreshOptionalProcessValidators();
    this.refreshExecutionFlagsValidators();

    if (this.processForm.invalid) {
      this.message.error('请填写必填项');
      return;
    }

    this.isSubmitting = true;
    this.cdr.markForCheck();

    const formValue = this.processForm.value;
    const checkResult = this.data?.checkResult;

    if (!checkResult) {
      this.message.error('缺少配方检查数据');
      this.isSubmitting = false;
      this.cdr.markForCheck();
      return;
    }

    // 发单人 ID：与配方检查 save() 一致，使用登录用户 ID；禁止用工程师姓名枚举匹配（易失败落默认 1）
    const resolvedIssuerId = checkResult.issuerId ?? this.settingsService.user?.id;
    if (resolvedIssuerId == null || resolvedIssuerId === '') {
      this.message.error('缺少发单人信息，请关闭弹窗后重新完成配方检查再下单');
      this.isSubmitting = false;
      this.cdr.markForCheck();
      return;
    }
    const issuerId = String(resolvedIssuerId);

    // 获取球磨料编码（批号由后端自动生成）
    const ballMillMaterialCode = checkResult.ballMillHeaders?.[0]?.ballMillCode || '';

    // 构造配方下单数据 - 按照新的参数结构
    const orderData = {
      // 顶级必填参数
      formulaId: this.formulaData?.id,
      // batchNo由后端自动生成，不再传递
      maxParticleSize: checkResult.maxParticleSize,
      issuerId,
      ballMillMaterialCode,
      // ballMillBatchNo由后端自动生成，不再传递
      productionLine: formValue.productionLine,
      // 新增字段：试验料/批量标识和产品类型
      isTestMaterial: checkResult.isTestMaterial,
      productType: checkResult.productType,

      // 其他参数放入orderData对象
        orderData: {
        formulaName: this.formulaData?.formulaName,
        formulaVersion: this.formulaData?.version,
        highMixingMaterialDetails: checkResult.materials,
        ballMillMaterialDetails: checkResult.ballMillList,
        model: this.formulaData?.model,
        needScheduling: formValue.needBallMillExecution,
        needHighMixExecution: formValue.needHighMixExecution,
        needExtrusionExecution: formValue.needExtrusionExecution,
        totalProduction: parseFloat(checkResult.totalProduction),
        maxPackageWeight: parseFloat(checkResult.maxPackageWeight),
        ballMillHeader: checkResult.ballMillHeaders?.[0],
        batchNumber: checkResult.batchNumber,
        maxParticleSize: checkResult.maxParticleSize,

        // 工艺配置（未勾选「需要执行」时不写入对应配置，避免误带参）
        ballMillConfig: formValue.needBallMillExecution && this.hasBallMillData() ? {
          weight: formValue.ballMillWeight,
          time: formValue.ballMillTime,
          speed: formValue.ballMillSpeed,
          ...this.pickEquipmentPayload(formValue.ballMillEquipmentId, this.ballMillEquipmentOptions)
        } : undefined,

        highMixConfig: formValue.needHighMixExecution ? {
          weight: formValue.highMixWeight,
          additionMethod: formValue.additionMethod,
          liquidAddTime: formValue.liquidAddTime,
          ...this.pickEquipmentPayload(formValue.highMixEquipmentId, this.highMixEquipmentOptions)
        } : undefined,

        disperserConfig: formValue.needDispersion ? {
          needDispersion: true,
          crushingPressure: formValue.crushingPressure,
          feedingPressure: formValue.feedingPressure,
          feedingSpeed: formValue.feedingSpeed,
          airDrawFrequency: formValue.airDrawFrequency
        } : undefined,

        postMixConfig: formValue.needPostMix ? {
          time: formValue.postMixTime,
          speed: formValue.postMixSpeed
        } : undefined,
        magneticSeparationTime: formValue.needMagneticSeparation ? formValue.magneticSeparationTime : undefined,

        couplingAgentConfig: {
          method: formValue.couplingAgentMethod,
          pressure1: formValue.couplingAgentPressure1,
          pressure2: formValue.couplingAgentPressure2,
          amount: formValue.couplingAgentAmount,
          time: formValue.couplingAgentTime,
          flowRate: formValue.couplingAgentFlowRate,
          manualDropTime: formValue.manualDropTime
        },

        extrusionConfig: formValue.needExtrusionExecution ? {
            zone2: formValue.extrusionZone2,
            zone3: formValue.extrusionZone3,
            zone4: formValue.extrusionZone4,
            zone5: formValue.extrusionZone5,
            mandrel: formValue.extrusionMandrel,
            quantitativeFeeding: formValue.extrusionQuantitativeFeeding,
            mainEngineSpeed: formValue.extrusionMainSpeed,
            crusherSpeed: formValue.extrusionCrusherSpeed,
            rollingThickness: formValue.extrusionThickness,
            meshSize: formValue.extrusionMesh,
            timeRange1: formValue.extrusionTimeRange1,
            timeRange2: formValue.extrusionTimeRange2,
            flowLength1: formValue.extrusionFlowLength1,
            flowLength2: formValue.extrusionFlowLength2,
            solubleMesh: formValue.extrusionSolubleMesh,
            outputTemp: formValue.extrusionOutputTemp,
            loadWeight: formValue.extrusionLoadWeight,
            bladeCombination: formValue.extrusionBladeCombination
          } : undefined,

        centrifugeConfig: formValue.needCentrifuge ? {
            heaterCurrent: formValue.centrifugeHeaterCurrentHeat,
            openCurrent: formValue.centrifugeHeaterCurrentOpen,
            speed: formValue.centrifugeSpeed,
            vibrationFreq: formValue.centrifugeVibrationFreq,
            coolerTemp: formValue.centrifugeCoolerTemp
          } : undefined,

        productionLineConfig: {
          productionLine: formValue.productionLine,
          cleaningLevel: formValue.cleaningLevel,
          referenceBatchNumber: formValue.referenceBatchNumber
        },

        processUsage: formValue.processUsage,
        needPriceTest: formValue.needPriceTest,

        // 原料数据 - 合并高搅单和球磨单数据
        materials: [
          // 高搅单原料数据
          ...(checkResult.materials?.map((material: any) => ({
            materialCode: material.code,
            materialName: material.name,
            materialType: material.type,
            bh: material.bh,
            requiredWeight: material.weight,
            accuracy: material.accuracy,
            bag: material.bag,
            needScheduling: material.needScheduling || false,
            ...(material.replacedFromMaterialCode
              ? {
                  replacedFromMaterialCode: material.replacedFromMaterialCode,
                  replacedFromMaterialName: material.replacedFromMaterialName
                }
              : {})
          })) || []),
          // 球磨单原料数据
          ...(checkResult.ballMillList?.map((ballMill: any) => ({
            materialCode: ballMill.code,
            materialName: ballMill.name,
            materialType: ballMill.type,
            bh: ballMill.bh,
            requiredWeight: ballMill.requiredWeight,
            accuracy: ballMill.accuracy,
            bag: ballMill.bag,
            needScheduling: ballMill.needScheduling || false,
            ...(ballMill.replacedFromMaterialCode
              ? {
                  replacedFromMaterialCode: ballMill.replacedFromMaterialCode,
                  replacedFromMaterialName: ballMill.replacedFromMaterialName
                }
              : {})
          })) || [])
        ],

        // 分袋统计数据
        bagStatistics: checkResult.bagStatistics || [],

        // 原始配方原材料列表（包含用户选择的原材料状态newBh）
        originMaterials: checkResult.originMaterials || []
      }
    };

    // 调用创建配方检查下单接口
    this.formulaApi.createFormulaOrder(orderData).subscribe({
      next: (response) => {
        this.isSubmitting = false;
        this.cdr.markForCheck();
        if (response.code === HttpStatus.Success) {
          this.message.success('配方检查下单创建成功');
          this.modal.close(response.data);
        } else {
          this.message.error(response.message || '创建配方检查下单失败');
        }
      },
      error: () => {
        this.isSubmitting = false;
        this.cdr.markForCheck();
        this.message.error('创建配方检查下单失败，请稍后重试');
      }
    });
  }

  // 从最近下单记录的orderData中填充表单
  private fillFormFromOrderData(
    orderData: any,
    opts?: { preserveReferenceBatch?: string }
  ): void {
    const prodConfig = orderData.productionLineConfig || {};
    const ballConfig = orderData.ballMillConfig || {};
    const highConfig = orderData.highMixConfig || {};
    const disperser = orderData.disperserConfig || {};
    const postMix = orderData.postMixConfig || {};
    const coupling = orderData.couplingAgentConfig || {};
    const extrusion = orderData.extrusionConfig || {};
    const centrifuge = orderData.centrifugeConfig || {};

    const needDispersion = !!(disperser.needDispersion === true ||
      disperser.crushingPressure || disperser.feedingPressure ||
      disperser.feedingSpeed || disperser.airDrawFrequency);
    const needPostMix = !!(orderData.postMixConfig && (postMix.time != null || postMix.speed != null));
    const mst = orderData.magneticSeparationTime;
    const needMagneticSeparation = !(mst == null || mst === '');
    const needCentrifuge = !!(centrifuge.speed != null || centrifuge.heaterCurrent != null ||
      centrifuge.openCurrent != null || centrifuge.vibrationFreq != null || centrifuge.coolerTemp != null);

    const currentLine = this.processForm.get('productionLine')?.value;
    // JSON 中若未存产线，不要用 undefined 覆盖，否则会触发产线变更并清空参考批号
    const productionLineToSet = prodConfig.productionLine ?? currentLine;

    const referenceBatchToSet =
      opts?.preserveReferenceBatch ?? prodConfig.referenceBatchNumber;

    this.processForm.patchValue({
      needBallMillExecution: orderData.needScheduling !== false,
      needHighMixExecution: orderData.needHighMixExecution !== false,
      needExtrusionExecution: orderData.needExtrusionExecution !== false,
      productionLine: productionLineToSet,
      cleaningLevel: prodConfig.cleaningLevel,
      referenceBatchNumber: referenceBatchToSet,
      ballMillWeight: ballConfig.weight,
      ballMillTime: ballConfig.time,
      ballMillSpeed: ballConfig.speed,
      ballMillEquipmentId: this.resolveEquipmentFormValue(
        this.ballMillEquipmentOptions,
        ballConfig.equipmentId,
        ballConfig.equipmentCode
      ),
      additionMethod: highConfig.additionMethod,
      liquidAddTime: highConfig.liquidAddTime,
      highMixEquipmentId: this.resolveEquipmentFormValue(
        this.highMixEquipmentOptions,
        highConfig.equipmentId,
        highConfig.equipmentCode
      ),
      needDispersion,
      needPostMix,
      needMagneticSeparation,
      needCentrifuge,
      crushingPressure: disperser.crushingPressure,
      feedingPressure: disperser.feedingPressure,
      feedingSpeed: disperser.feedingSpeed,
      airDrawFrequency: disperser.airDrawFrequency,
      postMixTime: postMix.time,
      postMixSpeed: postMix.speed,
      magneticSeparationTime: orderData.magneticSeparationTime,
      couplingAgentMethod: coupling.method,
      couplingAgentPressure1: coupling.pressure1,
      couplingAgentPressure2: coupling.pressure2,
      couplingAgentAmount: coupling.amount,
      couplingAgentTime: coupling.time,
      couplingAgentFlowRate: coupling.flowRate,
      manualDropTime: coupling.manualDropTime,
      extrusionZone2: extrusion.zone2,
      extrusionZone3: extrusion.zone3,
      extrusionZone4: extrusion.zone4,
      extrusionZone5: extrusion.zone5,
      extrusionMandrel: extrusion.mandrel,
      extrusionQuantitativeFeeding: extrusion.quantitativeFeeding,
      extrusionMainSpeed: extrusion.mainEngineSpeed,
      extrusionCrusherSpeed: extrusion.crusherSpeed,
      extrusionThickness: extrusion.rollingThickness,
      extrusionMesh: extrusion.meshSize,
      extrusionTimeRange1: extrusion.timeRange1,
      extrusionTimeRange2: extrusion.timeRange2,
      extrusionFlowLength1: extrusion.flowLength1,
      extrusionFlowLength2: extrusion.flowLength2,
      extrusionSolubleMesh: extrusion.solubleMesh,
      extrusionOutputTemp: extrusion.outputTemp,
      extrusionLoadWeight: extrusion.loadWeight,
      extrusionBladeCombination: extrusion.bladeCombination,
      centrifugeHeaterCurrentHeat: centrifuge.heaterCurrent,
      centrifugeHeaterCurrentOpen: centrifuge.openCurrent,
      centrifugeSpeed: centrifuge.speed,
      centrifugeVibrationFreq: centrifuge.vibrationFreq,
      centrifugeCoolerTemp: centrifuge.coolerTemp,
      processUsage: orderData.processUsage,
      needPriceTest: orderData.needPriceTest
    });
    this.refreshOptionalProcessValidators();
    this.refreshExecutionFlagsValidators();

    // 从检查下单进入时，球磨/高搅重量以检查页「球磨生产总量」「总生产量」为准，避免被最近一次下单记录覆盖
    if (this.data?.checkResult) {
      this.processForm.patchValue({
        ballMillWeight: this.getBallMillTotalWeight(),
        highMixWeight: this.getHighMixTotalWeight()
      }, { emitEvent: false });
    }

    this.cdr.markForCheck();
  }
}
