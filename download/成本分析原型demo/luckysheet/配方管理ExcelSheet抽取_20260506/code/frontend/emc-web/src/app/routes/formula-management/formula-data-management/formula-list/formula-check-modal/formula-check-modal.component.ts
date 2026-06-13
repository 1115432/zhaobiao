import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalRef, NzModalService, NZ_MODAL_DATA } from 'ng-zorro-antd/modal';
import { BagStatistic, BallMillHeader, BallMillItem, MaterialItem } from './interface';
import { RedistributeBagModalComponent } from './redistribute-bag-modal.component';
import { ReplaceModalComponent } from './replace-modal/replace-modal.component';
import { FormulaApi } from '@core/api';
import { HttpStatus } from '@shared/consts';
import { SettingsService } from '@core/settings';
import { cloneDeep } from 'lodash';

@Component({
  selector: 'app-formula-check-modal',
  templateUrl: './formula-check-modal.component.html',
  styleUrls: ['./formula-check-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FormulaCheckModalComponent implements OnInit {

  materials: any[];
  validationErrors: string[] = []; // 存储校验错误信息
  materialValidationStatus: { [key: string]: boolean } = {}; // 存储每个原材料的校验状态

  formulaData: any;
  checkForm: FormGroup;
  showMaterialsTable: boolean = false;
  showBallMillTable: boolean = false;
  /** 球磨是否执行（与订单 JSON needScheduling 一致；有球磨料时自动 true；「需要执行」仅在工艺参数弹窗勾选） */
  needScheduling: boolean = false;
  /** 高搅是否执行（订单 JSON needHighMixExecution；缺省 true；「需要执行」仅在工艺参数弹窗勾选） */
  needHighMixExecution: boolean = true;

  materialsBagOptions: Array<{ label: string; value: string }> = [];
  ballMillBagOptions: Array<{ label: string; value: string }> = [];

  ballMillHeaders: BallMillHeader[] = [];
  ballMillList: BallMillItem[] = [];

  // 分袋统计数据
  materialsBagStatistics: BagStatistic[] = [];
  ballMillBagStatistics: BagStatistic[] = [];

  // 合并的分袋统计数据
  get bagStatistics(): BagStatistic[] {
    const bagMap = new Map<string, { totalWeight: number; count: number }>();

    // 合并高搅单和球磨单的分袋统计
    [...this.materialsBagStatistics, ...this.ballMillBagStatistics].forEach(stat => {
      const current = bagMap.get(stat.bag) || { totalWeight: 0, count: 0 };
      current.totalWeight += stat.totalWeight;
      current.count += stat.count;
      bagMap.set(stat.bag, current);
    });

    return Array.from(bagMap.entries()).map(([bag, stats]) => ({
      bag,
      totalWeight: this.formatToSignificantDigits(stats.totalWeight, 3),
      count: stats.count
    }));
  }

  replaceMaterials: any[] = [];

  cloneMaterials: any[] = [];

  materialsList: MaterialItem[] = [];
  ballMillData: any[] = []; // 存储球磨单原料数据
  originalBallMillTotalWeight: number = 0; // 存储原始球磨料总重量（分袋前）

  // 试验料/批量选项
  materialTypeOptions = [
    { label: '试验料', value: true },
    { label: '批量', value: false }
  ];

  // 产品类型选项
  productTypeOptions = [
    { label: '半成品', value: 1 },
    { label: '成品', value: 2 }
  ];

  // 本地缓存Key
  private readonly CACHE_KEY = 'formula_check_order_cache';

  constructor(
    private modal: NzModalRef,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private fb: FormBuilder,
    private modalService: NzModalService,
    private settingsService: SettingsService,
    private formulaApi: FormulaApi,
    @Inject(NZ_MODAL_DATA) private data: any
  ) {
    this.checkForm = this.fb.group({
      isTestMaterial: [false],  // 是否试验料，默认批量
      productType: [1],         // 产品类型，默认半成品
      totalProduction: ['', [Validators.required]],
      maxParticleSize: ['>75um', [Validators.required]],
      maxPackageWeight: ['12', [Validators.required]],
      issuer: [this.settingsService.user?.userName || '', [Validators.required]]
    });
  }

  ngOnInit(): void {
    this.formulaData = this.data?.formulaData;
    this.materials = (this.formulaData?.materials || []).map(material => ({
      ...material,
      newBh: 3, // 默认设为固体
    }));
    // this.onTotalProductionChange = debounce(this.onTotalProductionChange, 300);
    this.onTotalProductionChange();
    // 初始化时不生成默认袋选项，等待数据加载后动态生成

    // 从工艺参数「上一步」返回：恢复进入工艺参数前已保存的配方检查状态
    const restored = this.data?.restoredCheckState;
    if (restored) {
      this.applyRestoredCheckState(restored);
      this.cdr.markForCheck();
      return;
    }

    // 加载本地缓存数据
    this.loadCacheData();

    // 查询该配方最近一次下单记录，填充检查下单参数
    if (this.formulaData?.id) {
      this.formulaApi.getLatestFormulaOrder(this.formulaData.id).subscribe({
        next: (response) => {
          if (response.code === HttpStatus.Success && response.data) {
            this.fillFormFromOrderData(response.data);
          }
        }
      });
    }
  }

  get totalProportion(): number {
    const total = this.materials.reduce((sum, item) => sum + (Number(item.proportion || 0)), 0);
    return total.toFixed(1);
  }

  getReplaceMaterialByMaterialIds() {
    const materialIds = [...new Set(this.materials.map(material => material.id))];
    this.formulaApi.getReplaceMaterialByMaterialIds(materialIds).subscribe(res => {
      if (res.code === HttpStatus.Success) {
        this.replaceMaterials = res.data || [];
        this.cloneMaterials = cloneDeep(this.materials);
        this.handleReplaceMaterial();
        this.cdr.markForCheck();
      }
    });
  }

  handleReplaceMaterial() {
    if (!this.replaceMaterials.length) {
      this.handleSeparateMaterials();
      return;
    }
    const item = this.replaceMaterials.shift();
    this.openReplaceModal(item);
  }

  openReplaceModal(item: any) {
    const modal = this.modalService.create({
      nzTitle: '替换原料',
      nzContent: ReplaceModalComponent,
      nzClosable: false,
      nzMaskClosable: false,
      nzWidth: '600px',
      nzData: item,
      nzFooter: [
        {
          label: '确认',
          type: 'primary',
          onClick: (instance: any) => {
            const newItem = instance.save();
            if (newItem) {
              this.cloneMaterials.forEach(v => {
                if (v.id === item.materialCodeId) {
                  const noReplace =
                    newItem.materialCode == null &&
                    newItem.materialName == null &&
                    newItem.id == null;
                  if (noReplace) {
                    delete v.replacedFromMaterialCode;
                    delete v.replacedFromMaterialName;
                  } else {
                    v.replacedFromMaterialCode = item.materialCode;
                    v.replacedFromMaterialName = item.materialName;
                    v.id = newItem.id || v.id;
                    v.materialCode = newItem.materialCode || v.materialCode;
                    v.materialName = newItem.materialName || v.materialName;
                  }
                }
              });
            }
            modal.destroy();
            // this.cdr.markForCheck();
            this.handleReplaceMaterial();
          }
        },
      ]
    });
  }

  onTotalProductionChange(): void {
    this.materials = this.materials.map(material => {
      return {
        ...material,
        proportion: (Number(material.proportion)).toFixed(1),
      };
    });
  }

  checkFormula(): void {
    if (this.checkForm.invalid) {
      Object.values(this.checkForm.controls).forEach(control => {
        if (control.invalid) {
          control.markAsDirty();
          control.updateValueAndValidity({ onlySelf: true });
        }
      });
      return;
    }

    if (!this.formulaData?.id) {
      this.message.error('配方ID不存在，无法进行检查');
      return;
    }

    // 调用接口获取合并后的原料明细
    this.formulaApi.getMergeMaterialByBhRule(this.formulaData.id).subscribe({
      next: (response) => {
        if (response.code === HttpStatus.Success) {
          this.processMaterialData(response.data);
          this.showMaterialsTable = true;
          this.updateBallMillList();
          this.updateBagStatistics();
          this.cdr.markForCheck();
          this.message.success('配方检查完成');
        } else {
          this.message.error(response.message || '获取原料数据失败');
        }
      },
      error: () => {
        this.message.error('配方检查失败，请稍后重试');
      }
    });
  }

  redistributeBag(item: MaterialItem | BallMillItem): void {
    const modal = this.modalService.create({
      nzTitle: '重新分袋',
      nzContent: RedistributeBagModalComponent,
      nzWidth: '500px',
      nzData: { materialItem: item },
      nzFooter: [
        {
          label: '确认',
          type: 'primary',
          onClick: (instance: any) => {
            instance.save();
          }
        },
        {
          label: '取消',
          onClick: () => modal.destroy()
        }
      ]
    });

    modal.afterClose.subscribe(result => {
      if (result && result.newItems) {
        // 判断是高搅单还是球磨单的分袋操作
        const isBallMillItem = this.ballMillList.some(ballMillItem =>
          ballMillItem.code === item.code &&
          ballMillItem.requiredWeight === (item as BallMillItem).requiredWeight &&
          (ballMillItem.splitIndex || undefined) === (item.splitIndex || undefined)
        );

        if (isBallMillItem) {
          // 处理球磨单分袋
          this.handleBallMillRedistribute(result, item as BallMillItem);
        } else {
          // 处理高搅单分袋
          this.handleMaterialsRedistribute(result, item as MaterialItem);
        }
      }
    });
  }

  separate() {
    // 校验配方检查列表的原材料状态
    if (!this.checkForm.get('totalProduction')?.valid) {
      this.message.error('请填写生产总量');
      return;
    }
    if (!this.validateMaterialsBeforeSeparate()) {
      // 校验不通过时，隐藏高搅单、球磨单、分袋统计
      this.showMaterialsTable = false;
      this.showBallMillTable = false;
      this.cdr.markForCheck();
      return;
    }

    // 校验通过后清空校验错误信息
    this.validationErrors = [];
    this.materialValidationStatus = {};

    // 保存缓存数据
    this.saveCacheData();

    // 校验通过后调用接口获取高搅单和球磨单数据
    if (!this.formulaData?.id) {
      this.message.error('配方ID不存在，无法获取数据');
      return;
    }

    // 原材料状态含「球磨」(newBh === 1) 时展示球磨单；不再在分离步骤弹窗询问球磨排产
    this.needScheduling = this.materials.some(material => material.newBh === 1);
    this.getReplaceMaterialByMaterialIds();
  }

  handleSeparateMaterials() {
    // 构造请求参数
    const requestData = {
      id: this.formulaData.id,
      materials: this.cloneMaterials.map(material => ({
        materialId: material.id,
        materialName: material.materialName || material.name,
        materialCode: material.materialCode,
        proportion: material.proportion,
        categoryName: material.categoryName,
        categoryId: material.categoryId,
        bh: material.bh,
        newBh: material.newBh,
        materialType: material.materialType
      }))
    };

    // 调用接口
    this.formulaApi.mergeMaterialByBhRule(requestData).subscribe({
      next: (response) => {
        if (response.code === HttpStatus.Success) {
          // 处理返回的数据
          this.processMaterialData(response.data);
          this.showMaterialsTable = true;
          this.updateBallMillList();
          this.updateBagStatistics();
          this.cdr.markForCheck();
          this.message.success('分离操作完成，已获取高搅单和球磨单数据');
        } else {
          this.message.error(response.message || '获取数据失败');
        }
      },
      error: () => {
        this.message.error('分离操作失败，请稍后重试');
      }
    });
  }

  /**
   * 分离前校验原材料状态
   */
  validateMaterialsBeforeSeparate(): boolean {
    if (!this.materials || this.materials.length === 0) {
      this.message.warning('没有可分离的原材料数据');
      return false;
    }

    // 清空之前的校验状态
    this.validationErrors = [];
    this.materialValidationStatus = {};

    // 自动设置未设置状态的原材料为固体
    this.materials.forEach(material => {
      if (!material.newBh) {
        material.newBh = 3; // 自动设置为固体
      }
    });

    // 校验原材料状态的合理性
    this.materials.forEach(material => {
      const materialKey = material.materialCode || material.name || '未知原料';
      const materialName = materialKey;
      const bh = material.bh;
      const newBh = material.newBh;
      let isValid = true;

      // 根据materialType校验newBh的合理性
      if (bh === 3) {
        // 原料本身是固体的情况下，当前页面选球磨(1)和固体(3)都可以，如果选了液体(2)，提示错误
        if (newBh === 2) {
          this.validationErrors.push(`${materialName}的类型不应该为液体，请检查`);
          isValid = false;
        }
      } else if (bh === 2) {
        // 原料本身是液体的情况下，当前页面只能选液体(2)，如果选了球磨(1)或固体(3)，提示错误
        if (newBh !== 2) {
          this.validationErrors.push(`${materialName}的类型应该为液体，请检查`);
          isValid = false;
        }
      }

      // 记录每个原材料的校验状态
      this.materialValidationStatus[materialKey] = isValid;
    });

    // 触发变更检测以更新UI
    this.cdr.markForCheck();

    // 如果有校验错误，返回false
    return this.validationErrors.length === 0;
  }

  /**
   * 检查指定原材料是否校验失败
   */
  isMaterialValidationFailed(material: any): boolean {
    const materialKey = material.materialCode || material.name || '未知原料';
    return this.materialValidationStatus[materialKey] === false;
  }

  /**
   * 原材料状态下拉变更：仅同步默认固体、清除上次「分离」产生的校验提示；实际校验在 separate() → validateMaterialsBeforeSeparate() 中执行。
   */
  onMaterialStatusChange(item: any): void {
    if (!item.newBh) {
      item.newBh = 3; // 自动设置为固体
    }
    this.validationErrors = [];
    this.materialValidationStatus = {};
    this.cdr.markForCheck();
  }

  trackByFn(index: number, item: MaterialItem): any {
    return `${item.code}_${item.weight}_${item.splitIndex || 0}_${index}`;
  }

  trackByBallMillFn(index: number, item: BallMillItem): any {
    return `${item.code}_${item.requiredWeight}_${item.splitIndex || 0}_${index}`;
  }

  trackByBallMillHeaderFn(index: number, header: BallMillHeader): any {
    return `${header.ballMillCode}_${header.requiredWeight}_${index}`;
  }

  /**
   * 检查高搅单是否有分袋重量超过最大重量
   */
  hasMaterialsOverweightBags(): boolean {
    const maxWeight = this.checkForm.get('maxPackageWeight')?.value;
    if (!maxWeight) {
      return false;
    }

    return this.materialsBagStatistics.some(stat => stat.totalWeight > maxWeight);
  }

  /**
   * 检查球磨单是否有分袋重量超过最大重量
   */
  hasBallMillOverweightBags(): boolean {
    const maxWeight = this.checkForm.get('maxPackageWeight')?.value;
    if (!maxWeight) {
      return false;
    }

    return this.ballMillBagStatistics.some(stat => stat.totalWeight > maxWeight);
  }

  /**
   * 检查是否有分袋重量超过最大重量（兼容旧方法）
   */
  hasOverweightBags(): boolean {
    return this.hasMaterialsOverweightBags() || this.hasBallMillOverweightBags();
  }

  /**
   * 检查高搅单指定分袋是否超重
   */
  isMaterialsBagOverweight(bagStat: BagStatistic): boolean {
    const maxWeight = this.checkForm.get('maxPackageWeight')?.value;
    if (!maxWeight) {
      return false;
    }

    return bagStat.totalWeight > maxWeight;
  }

  /**
   * 检查球磨单指定分袋是否超重
   */
  isBallMillBagOverweight(bagStat: BagStatistic): boolean {
    const maxWeight = this.checkForm.get('maxPackageWeight')?.value;
    if (!maxWeight) {
      return false;
    }

    return bagStat.totalWeight > maxWeight;
  }

  /**
   * 检查指定分袋是否超重（兼容旧方法）
   */
  isBagOverweight(bagStat: BagStatistic): boolean {
    const maxWeight = this.checkForm.get('maxPackageWeight')?.value;
    if (!maxWeight) {
      return false;
    }

    return bagStat.totalWeight > maxWeight;
  }

  save(): Promise<any> {
    return new Promise((resolve) => {
      if (!this.showMaterialsTable) {
        this.message.warning('请先进行配方检查');
        resolve(null);
        return;
      }

      // 验证所有必填项 - 排除液体原料
      const emptyBags = this.materialsList.filter(item => item.bh !== '液体' && (!item.bag || item.bag === '--'));
      if (emptyBags.length > 0) {
        this.message.warning('请为所有非液体原料选择分袋');
        resolve(null);
        return;
      }

      // 验证球磨单分袋
      const emptyBallMillBags = this.ballMillList.filter(item => !item.bag || item.bag === '--');
      if (emptyBallMillBags.length > 0) {
        this.message.warning('请为所有球磨单原料选择分袋');
        resolve(null);
        return;
      }

      // 球磨单批号由后端自动生成，无需前端校验

      // 验证分袋重量是否超过最大重量
      if (this.hasOverweightBags()) {
        this.message.warning('分袋总量超过每袋最大重量，请重新分袋');
        resolve(null);
        return;
      }

      // 构造检查结果数据
      const checkResult = {
        ...this.checkForm.value,
        issuerId: this.settingsService.user?.id, // 传递登录人ID给后端
        materials: this.materialsList,
        originMaterials: this.materials, // 深拷贝原始数据
        ballMillList: this.ballMillList,
        ballMillHeaders: this.ballMillHeaders, // 添加球磨单头部信息
        bagStatistics: this.bagStatistics,
        formulaData: this.formulaData,
        needScheduling: this.needScheduling,
        needHighMixExecution: this.needHighMixExecution,
      };

      this.message.success('配方检查单保存成功');
      resolve(checkResult);
    });
  }

  cancel(): void {
    this.modal.close(false);
  }

  /**
   * 从「下单」时生成的 checkResult 恢复配方检查弹窗状态（与 save() 构造字段一致）
   */
  private applyRestoredCheckState(restored: any): void {
    const s = cloneDeep(restored);
    this.checkForm.patchValue({
      isTestMaterial: s.isTestMaterial,
      productType: s.productType,
      totalProduction: s.totalProduction,
      maxParticleSize: s.maxParticleSize,
      maxPackageWeight: s.maxPackageWeight,
      issuer: s.issuer ?? this.checkForm.get('issuer')?.value
    });
    if (s.originMaterials?.length) {
      this.materials = cloneDeep(s.originMaterials);
    }
    this.onTotalProductionChange();

    // save() 中字段名为 materials，实际为高搅单 materialsList
    this.materialsList = cloneDeep(s.materials || []);
    this.ballMillList = cloneDeep(s.ballMillList || []);
    this.ballMillHeaders = cloneDeep(s.ballMillHeaders || []);
    this.needScheduling = s.needScheduling ?? false;
    this.needHighMixExecution = s.needHighMixExecution !== false;

    this.showMaterialsTable = this.materialsList.length > 0;
    this.showBallMillTable =
      this.ballMillList.length > 0 || (this.ballMillHeaders?.length ?? 0) > 0;

    this.generateMaterialsBagOptions(this.materialsList.length, true);
    if (this.ballMillList.length > 0) {
      this.generateBallMillBagOptions(this.ballMillList.length, true);
    }
    this.syncBallMillDemandWeightsAfterRestore();
    this.updateBagStatistics();

    this.validationErrors = [];
    this.materialValidationStatus = {};
    this.replaceMaterials = [];
    this.cloneMaterials = cloneDeep(this.materials);
  }

  /**
   * 同步所有球磨料的排产状态
   */
  private syncBallMillSchedulingStatus(): void {
    // 找到第一个可以勾选排产的球磨料的排产状态作为基准
    const firstBallMill = this.materialsList.find(item => item.type === '球磨料' && item.canScheduling);
    if (firstBallMill) {
      const targetStatus = firstBallMill.needScheduling;
      // 将所有可以勾选排产的球磨料的排产状态设置为一致
      this.materialsList.forEach(item => {
        if (item.type === '球磨料' && item.canScheduling) {
          item.needScheduling = targetStatus;
        }
      });
    }
  }

  /**
   * 处理接口返回的原料数据
   */
  private processMaterialData(data: any): void {
    if (!data) {
      this.message.warning('未获取到原料数据');
      return;
    }

    this.materialsList = [];

    // 获取总生产量用于计算需求重量
    const totalProduction = parseFloat(this.checkForm.get('totalProduction')?.value) || 0;
    if (totalProduction <= 0) {
      this.message.warning('请先填写总生产量');
      return;
    }

    // 处理高搅单原料数据 - 只处理highMixingMaterialDetails
    if (data.highMixingMaterialDetails && Array.isArray(data.highMixingMaterialDetails)) {
      const highMixingMaterials = data.highMixingMaterialDetails.map((item: any) => {
        // 根据BH值映射显示文本
        let bhText: string;
        switch (item.bh) {
          case 1:
            bhText = '球磨';
            break;
          case 2:
            bhText = '液体';
            break;
          case 3:
            bhText = '固体';
            break;
          default:
            bhText = '未知';
        }

        // 确定原料类型和编码
        let materialCode: string;
        let materialType: string;

        if (item.isMerged && item.ballMillMaterialCode) {
          // 合并后的球磨料
          materialCode = item.ballMillMaterialCode;
          materialType = '球磨料';
        } else {
          // 普通原料
          materialCode = item.materialCode || `-`;
          materialType = item.materialType;
        }

        // 根据BH值设置精度
        let accuracy: string;
        if (item.bh === 2) {
          // 液体：没有精度
          accuracy = '';
        } else if (item.bh === 3) {
          // 固态：填充为原料的过筛目数称量精度
          accuracy = item.accuracy || '±1g';
        } else if (materialType === '球磨料') {
          // 球磨料：默认精度
          accuracy = '±1g';
        } else {
          // 其他情况默认精度
          accuracy = '±1g';
        }

        // 计算需求重量：总生产量 * 配重比（proportion是百分比值，需要除以100）
        const requiredWeight = totalProduction * ((parseFloat(item.proportion) || 0) / 100);

        // 根据原材料状态设置分袋：液体原料不需要分袋，设置为null
        let bagValue = null;
        if (bhText !== '液体') {
          bagValue = '袋1'; // 非液体原料默认分袋
        }

        const trace = this.getReplaceTraceForHighMixRow(item);
        return {
          ...item,
          code: materialCode,
          name: item.materialName,
          type: materialType,
          bh: bhText,
          weight: Number(requiredWeight.toFixed(3)),
          accuracy,
          bag: bagValue,
          needSort: materialType === '球磨料',
          remark: item.remark,
          ...trace,
        } as MaterialItem;
      });

      // 根据业务需求对高搅单进行排序：填料 > 着色剂 > 树脂 > 偶联剂 > 其他
      highMixingMaterials.sort((a: any, b: any) => {
        const getPriority = (item: any): number => {
          const name = item.categoryName || '';
          if (name.includes('填料')) return 1;
          if (name.includes('着色剂')) return 2;
          if (name.includes('树脂')) return 3;
          if (name.includes('偶联剂')) return 4;
          return 99; // 其他优先级最低
        };

        const priorityA = getPriority(a);
        const priorityB = getPriority(b);

        if (priorityA !== priorityB) {
          return priorityA - priorityB;
        }
        // 优先级相同时，保持原有相对顺序
        return 0;
      });

      // 设置球磨料的canScheduling属性，只有第一条球磨料可以勾选排产
      let firstBallMillIndex = -1;
      highMixingMaterials.forEach((material, index) => {
        if (material.type === '球磨料') {
          if (firstBallMillIndex === -1) {
            firstBallMillIndex = index;
            material.canScheduling = true;
          } else {
            material.canScheduling = false;
            material.needScheduling = false; // 非第一条球磨料不需要排产
          }
        }
      });
      this.materialsList = highMixingMaterials;

      // 与订单 needScheduling 对齐：有球磨原材料时默认执行球磨；同步到高搅单内球磨料行（原「需要执行」勾选逻辑）
      this.needScheduling = this.materials.some(material => material.newBh === 1);
      const firstSchedulableBallMill = this.materialsList.find(
        m => m.type === '球磨料' && m.canScheduling
      );
      if (firstSchedulableBallMill) {
        firstSchedulableBallMill.needScheduling = this.needScheduling;
      }
      this.syncBallMillSchedulingStatus();

      // 保存原始球磨料总重量（分袋前）
      this.originalBallMillTotalWeight = this.materialsList
        .filter(material => material.type === '球磨料')
        .reduce((sum, material) => sum + material.weight, 0);
    }

    // 如果没有获取到任何数据
    if (this.materialsList.length === 0) {
      this.message.warning('未获取到有效的原料数据');
    } else {
      // 根据高搅单数据条数动态生成袋选项
      this.generateMaterialsBagOptions(this.materialsList.length);
    }

    // 存储球磨单原料数据，用于球磨单展示
    this.storeBallMillData(data);
  }

  /** 高搅单行：从 cloneMaterials 带出「原编码→替换后」追溯（合并球磨料行汇总多条球磨原料替代） */
  private getReplaceTraceForHighMixRow(item: any): {
    replacedFromMaterialCode?: string;
    replacedFromMaterialName?: string;
  } {
    if (!item || !this.cloneMaterials?.length) {
      return {};
    }
    if (item.isMerged) {
      const parts: string[] = [];
      for (const c of this.cloneMaterials) {
        if (c.newBh === 1 && c.replacedFromMaterialCode) {
          const cur = c.materialCode || '';
          parts.push(`原${c.replacedFromMaterialCode}→${cur}`);
        }
      }
      if (!parts.length) {
        return {};
      }
      return { replacedFromMaterialCode: parts.join('；') };
    }
    const idMatch = this.cloneMaterials.find(
      c => c.id != null && item.materialId != null && String(c.id) === String(item.materialId)
    );
    if (idMatch?.replacedFromMaterialCode) {
      return {
        replacedFromMaterialCode: idMatch.replacedFromMaterialCode,
        replacedFromMaterialName: idMatch.replacedFromMaterialName
      };
    }
    return {};
  }

  /** 球磨单明细行：按 materialId 对齐 cloneMaterials */
  private getReplaceTraceForBallMillDetailRow(item: any): {
    replacedFromMaterialCode?: string;
    replacedFromMaterialName?: string;
  } {
    if (!item?.materialId || !this.cloneMaterials?.length) {
      return {};
    }
    const c = this.cloneMaterials.find(x => String(x.id) === String(item.materialId));
    if (c?.replacedFromMaterialCode) {
      return {
        replacedFromMaterialCode: c.replacedFromMaterialCode,
        replacedFromMaterialName: c.replacedFromMaterialName
      };
    }
    return {};
  }

  /**
   * 存储球磨单原料数据
   */
  private storeBallMillData(data: any): void {
    this.ballMillData = [];

    // 使用原始球磨料总重量（分袋前的重量）
    const ballMillTotalWeight = this.originalBallMillTotalWeight;

    // 处理球磨单原料数据
    if (data.ballMillMaterialDetails && Array.isArray(data.ballMillMaterialDetails)) {
      this.ballMillData = data.ballMillMaterialDetails.map((item: any) => {
        // 根据BH值映射显示文本
        let bhText: string;
        switch (item.bh) {
          case 1:
            bhText = '球磨';
            break;
          case 2:
            bhText = '液体';
            break;
          case 3:
            bhText = '固体';
            break;
          default:
            bhText = '未知';
        }

        // 计算需求重量：高搅单中球磨料需求重量总量 * 配重比（proportion是百分比值，需要除以100）
        const requiredWeight = ballMillTotalWeight * ((parseFloat(item.proportion) || 0) / 100);

        const d = Number(requiredWeight.toFixed(2));
        const trace = this.getReplaceTraceForBallMillDetailRow(item);
        return {
          code: item.materialCode,
          name: item.materialName,
          type: item.categoryName,
          bh: bhText,
          demandWeight: d,
          requiredWeight: d,
          accuracy: item.accuracy || '±1g',
          bag: '袋1',
          needSort: true,
          needScheduling: true,
          remark: item.remark,
          ...trace,
        };
      });
    }
  }

  private handleMaterialsRedistribute(result: any, item: MaterialItem): void {
    // 找到原始数据的索引
    const originalIndex = this.materialsList.findIndex(material =>
      material.code === result.originalItem.code &&
      material.weight === result.originalItem.weight &&
      (material.splitIndex || undefined) === (result.originalItem.splitIndex || undefined)
    );

    if (originalIndex !== -1) {
      // 创建新的数组以确保变更检测
      const newMaterialsList = [...this.materialsList];

      // 处理分袋后的数据，球磨料只有第一条数据可以勾选排产
      const processedNewItems = result.newItems.map((newItem: any, index: number) => {
        const trace = {
          replacedFromMaterialCode: newItem.replacedFromMaterialCode ?? item.replacedFromMaterialCode,
          replacedFromMaterialName: newItem.replacedFromMaterialName ?? item.replacedFromMaterialName
        };
        if (newItem.type === '球磨料') {
          return {
            ...newItem,
            ...trace,
            canScheduling: index === 0, // 只有第一条分袋后的球磨料可以勾选排产
            needScheduling: index === 0 ? item.needScheduling : false // 第一条保持原有排产状态，其他为false
          };
        }
        return { ...newItem, ...trace };
      });

      // 删除原始数据，插入两条新数据
      newMaterialsList.splice(originalIndex, 1, ...processedNewItems);
      this.materialsList = newMaterialsList;

      // 重新设置球磨料的canScheduling属性，确保只有第一条球磨料可以勾选排产
      let firstBallMillIndex = -1;
      this.materialsList.forEach((material, index) => {
        if (material.type === '球磨料') {
          if (firstBallMillIndex === -1) {
            firstBallMillIndex = index;
            material.canScheduling = true;
          } else {
            material.canScheduling = false;
            material.needScheduling = false; // 非第一条球磨料不需要排产
          }
        }
      });

      // 重新生成高搅单袋选项
      this.generateMaterialsBagOptions(this.materialsList.length);

      // 更新球磨单列表和分袋统计
      // this.updateBallMillList();
      this.updateBagStatistics();
      this.cdr.markForCheck();
      this.message.success(`${item.name} 重新分袋完成，已分解为两条记录`);
    }
  }

  private handleBallMillRedistribute(result: any, item: BallMillItem): void {
    // 找到原始数据的索引
    const originalIndex = this.ballMillList.findIndex(ballMillItem =>
      ballMillItem.code === result.originalItem.code &&
      ballMillItem.requiredWeight === result.originalItem.requiredWeight &&
      (ballMillItem.splitIndex || undefined) === (result.originalItem.splitIndex || undefined)
    );

    if (originalIndex !== -1) {
      // 创建新的数组以确保变更检测
      const newBallMillList = [...this.ballMillList];
      // 将结果转换为BallMillItem格式
      const dTotal = Number(item.demandWeight ?? item.requiredWeight) || 0;
      const wTotal = Number(item.requiredWeight) || 0;
      const newBallMillItems: BallMillItem[] = result.newItems.map((newItem: any) => {
        const w = Number(newItem.weight) || 0;
        const dShare = wTotal > 0 ? dTotal * (w / wTotal) : 0;
        return {
          code: newItem.code,
          name: newItem.name,
          type: newItem.type,
          bh: newItem.bh,
          demandWeight: this.formatToSignificantDigits(dShare, 3),
          requiredWeight: this.formatToSignificantDigits(w, 3),
          accuracy: newItem.accuracy,
          bag: newItem.bag,
          needSort: newItem.needSort,
          needScheduling: false,
          splitIndex: newItem.splitIndex,
          replacedFromMaterialCode: newItem.replacedFromMaterialCode ?? item.replacedFromMaterialCode,
          replacedFromMaterialName: newItem.replacedFromMaterialName ?? item.replacedFromMaterialName
        };
      });

      // 删除原始数据，插入两条新数据
      newBallMillList.splice(originalIndex, 1, ...newBallMillItems);
      this.ballMillList = newBallMillList;

      // 重新生成球磨单袋选项
      this.generateBallMillBagOptions(this.ballMillList.length);

      // 更新分袋统计
      this.updateBagStatistics();
      this.cdr.markForCheck();
      this.message.success(`${item.name} 重新分袋完成，已分解为两条记录`);
    }
  }

  private updateBallMillList(): void {
    // 有球磨单明细数据即展示球磨单（与原材料状态选择球磨一致，不再依赖分离步骤弹窗）
    if (this.ballMillData.length > 0) {
      // 筛选出球磨料，用于生成头部信息
      const ballMillMaterials = this.materialsList.filter(item =>
        item.type === '球磨料'
      );

      // 使用原始球磨料总重量（分袋前的重量，不受分袋影响）= 需求总量 D
      const D = this.originalBallMillTotalWeight;
      const P = D > 0 ? D + 2 : 0;

      // 生成球磨单头部：requiredWeight=需求总量 D；productionQuantity=生产总量 P（默认 D+2）
      this.ballMillHeaders = ballMillMaterials.map(material => ({
        requiredWeight: D,
        productionQuantity: P,
        ballMillCode: material.code,
        batchNumber: ''
      }));

      // 行重量 = 需求量 × P / D；内存保留 demandWeight = d_i
      this.ballMillList = this.ballMillData.map(item => {
        const d = Number(item.demandWeight ?? item.requiredWeight) || 0;
        const w = D > 0 ? (d * P) / D : 0;
        return {
          code: item.code,
          name: item.name,
          type: item.type,
          bh: item.bh,
          demandWeight: this.formatToSignificantDigits(d, 3),
          requiredWeight: this.formatToSignificantDigits(w, 3),
          accuracy: item.accuracy,
          bag: item.bag,
          needSort: item.needSort,
          needScheduling: item.needScheduling,
          splitIndex: item.splitIndex,
          replacedFromMaterialCode: item.replacedFromMaterialCode,
          replacedFromMaterialName: item.replacedFromMaterialName
        };
      });

      this.showBallMillTable = true;

      // 生成球磨单袋选项
      this.generateBallMillBagOptions(this.ballMillList.length);
    } else {
      // 无球磨单数据时隐藏球磨单表格
      this.ballMillHeaders = [];
      this.ballMillList = [];
      this.showBallMillTable = false;
      this.ballMillBagOptions = [];
    }
  }

  /**
   * 生产总量 P 变更时，按 w_i = d_i × P / D 重算球磨单行展示重量与分袋统计。
   * @param edited 当前编辑的头部（多行头时以该行的 P 为准）
   */
  private onBallMillProductionQuantityChange(edited?: BallMillHeader): void {
    const header = edited ?? this.ballMillHeaders[0];
    if (!header || !this.ballMillList.length) {
      return;
    }
    const D = Number(header.requiredWeight) || 0;
    let P = Number(header.productionQuantity);
    if (!Number.isFinite(P) || P <= 0) {
      P = D > 0 ? D + 2 : 0;
      this.ballMillHeaders.forEach(h => {
        h.productionQuantity = P;
      });
    } else {
      this.ballMillHeaders.forEach(h => {
        h.productionQuantity = P;
      });
    }
    if (D <= 0) {
      this.updateBagStatistics();
      this.cdr.markForCheck();
      return;
    }
    this.ballMillList = this.ballMillList.map(item => {
      const d = item.demandWeight != null ? Number(item.demandWeight) : Number(item.requiredWeight);
      const w = (Number.isFinite(d) ? d : 0) * (P / D);
      return {
        ...item,
        requiredWeight: this.formatToSignificantDigits(w, 3)
      };
    });
    this.updateBagStatistics();
    this.cdr.markForCheck();
  }

  /** 从下单回显或旧缓存恢复时，若行上无 demandWeight，则按 D、P 与行重量反推需求量 */
  private syncBallMillDemandWeightsAfterRestore(): void {
    if (!this.ballMillHeaders?.length || !this.ballMillList?.length) {
      return;
    }
    const D = Number(this.ballMillHeaders[0].requiredWeight) || 0;
    let P = Number(this.ballMillHeaders[0].productionQuantity);
    if (!Number.isFinite(P) || P <= 0) {
      P = D > 0 ? D + 2 : 0;
      this.ballMillHeaders.forEach(h => {
        h.productionQuantity = P;
      });
    }
    this.ballMillList = this.ballMillList.map(item => {
      if (item.demandWeight != null) {
        return item;
      }
      const w = Number(item.requiredWeight) || 0;
      const d =
        D > 0 && Number.isFinite(P) && P > 0 && Math.abs(P - D) > 1e-9 ? (w * D) / P : w;
      return {
        ...item,
        demandWeight: this.formatToSignificantDigits(d, 3)
      };
    });
  }

  private updateBagStatistics(): void {
    // 计算高搅单分袋统计 - 排除液体原料
    this.materialsBagStatistics = this.calculateBagStatistics(
      this.materialsList
        .filter(item => item.bh !== '液体') // 排除液体原料
        .map(item => ({ bag: item.bag, weight: item.weight }))
    );

    // 计算球磨单分袋统计
    this.ballMillBagStatistics = this.calculateBagStatistics(
      this.ballMillList.map(item => ({ bag: item.bag, weight: item.requiredWeight }))
    );
  }

  /**
   * 根据高搅单数据条数动态生成袋选项
   * @param dataCount 数据条数
   * @param skipUpdateStatistics 是否跳过更新分袋统计（回显场景使用）
   */
  private generateMaterialsBagOptions(dataCount: number, skipUpdateStatistics: boolean = false): void {
    // 计算非液体原料的数量
    const nonLiquidCount = this.materialsList.filter(item => item.bh !== '液体').length;
    // 根据非液体原料数量生成对应数量的袋选项，至少生成1个袋选项，最多6个袋选项
    const bagCount = Math.max(1, Math.min(6, nonLiquidCount || dataCount));
    this.materialsBagOptions = [];

    for (let i = 1; i <= bagCount; i++) {
      this.materialsBagOptions.push({
        label: `袋${i}`,
        value: `袋${i}`
      });
    }

    // 更新分袋统计（回显场景跳过）
    if (!skipUpdateStatistics) {
      this.updateBagStatistics();
    }
  }

  /**
   * 根据球磨单数据条数动态生成袋选项
   * @param dataCount 数据条数
   * @param skipUpdateStatistics 是否跳过更新分袋统计（回显场景使用）
   */
  private generateBallMillBagOptions(dataCount: number, skipUpdateStatistics: boolean = false): void {
    // 根据数据条数生成对应数量的袋选项，至少生成1个袋选项，最多6个袋选项
    const bagCount = Math.max(1, Math.min(6, dataCount));
    this.ballMillBagOptions = [];

    for (let i = 1; i <= bagCount; i++) {
      this.ballMillBagOptions.push({
        label: `袋${i}`,
        value: `袋${i}`
      });
    }

    // 更新分袋统计（回显场景跳过）
    if (!skipUpdateStatistics) {
      this.updateBagStatistics();
    }
  }

  private calculateBagStatistics(items: Array<{ bag: string; weight: number }>): BagStatistic[] {
    const bagMap = new Map<string, { totalWeight: number; count: number }>();

    // 初始化所有袋子（使用高搅单和球磨单的袋选项合并）
    const allBagOptions = [...this.materialsBagOptions, ...this.ballMillBagOptions];
    const uniqueBagOptions = Array.from(new Set(allBagOptions.map(option => option.value)));
    uniqueBagOptions.forEach(bagValue => {
      bagMap.set(bagValue, { totalWeight: 0, count: 0 });
    });

    // 统计每个袋子的重量和数量
    items.forEach(item => {
      if (item.bag && item.bag !== '--') {
        const current = bagMap.get(item.bag) || { totalWeight: 0, count: 0 };
        current.totalWeight += item.weight;
        current.count += 1;
        bagMap.set(item.bag, current);
      }
    });

    // 转换为数组格式
    return Array.from(bagMap.entries()).map(([bag, stats]) => ({
      bag,
      totalWeight: this.formatToSignificantDigits(stats.totalWeight, 3),
      count: stats.count
    }));
  }

  private formatToSignificantDigits(value: number, digits: number): number {
    if (value === 0) {
      return 0;
    }
    const magnitude = Math.floor(Math.log10(Math.abs(value)));
    const factor = Math.pow(10, digits - 1 - magnitude);
    return Math.round(value * factor) / factor;
  }

  /**
   * 从本地缓存加载数据
   */
  private loadCacheData(): void {
    try {
      const cache = localStorage.getItem(this.CACHE_KEY);
      if (cache) {
        const data = JSON.parse(cache);
        this.checkForm.patchValue({
          totalProduction: data.totalProduction || '',
          maxParticleSize: data.maxParticleSize || '>75um',
          maxPackageWeight: data.maxPackageWeight || '12'
        });
      }
    } catch (e) {
      // 缓存解析失败，忽略
    }
  }

  /**
   * 保存数据到本地缓存
   */
  private saveCacheData(): void {
    const data = {
      totalProduction: this.checkForm.get('totalProduction')?.value,
      maxParticleSize: this.checkForm.get('maxParticleSize')?.value,
      maxPackageWeight: this.checkForm.get('maxPackageWeight')?.value
    };
    localStorage.setItem(this.CACHE_KEY, JSON.stringify(data));
  }

  /**
   * 从最近下单记录填充检查下单表单和列表数据
   */
  private fillFormFromOrderData(data: any): void {
    const orderData = data.orderData || {};

    // 1. 填充表单字段
    this.checkForm.patchValue({
      isTestMaterial: data.isTestMaterial ?? false,
      productType: orderData.productType ?? 1,
      totalProduction: orderData.totalProduction || '',
      maxParticleSize: data.maxParticleSize || orderData.maxParticleSize || '>75um',
      maxPackageWeight: orderData.maxPackageWeight || '12'
    });

    // 2. 填充原材料状态（从orderData.originMaterials恢复newBh字段）
    if (orderData.originMaterials?.length > 0) {
      const materialsMap = new Map<string, any>(orderData.originMaterials.map((m: any) => [m.materialCode || m.code, m]));
      this.materials = this.materials.map(material => {
        const savedMaterial = materialsMap.get(material.materialCode || material.code);
        if (savedMaterial && savedMaterial.newBh !== undefined) {
          return { ...material, newBh: savedMaterial.newBh };
        }
        return material;
      });
    }

    // 3. 填充高搅单数据
    if (orderData.highMixingMaterialDetails?.length > 0) {
      this.materialsList = orderData.highMixingMaterialDetails.map((item: any) => ({
        code: item.code || item.materialCode,
        name: item.name || item.materialName,
        type: item.type || '',
        isMerged: item.isMerged ?? (item.type === '球磨料'),
        categoryName: item.categoryName || '',
        bh: item.bh,
        weight: item.weight || item.requiredWeight,
        accuracy: item.accuracy || '±1g',
        bag: item.bag || '袋1',
        needSort: item.needSort || false,
        needScheduling: item.needScheduling || false,
        canScheduling: item.canScheduling || false,
        splitIndex: item.splitIndex
      }));
      this.showMaterialsTable = true;
      this.generateMaterialsBagOptions(this.materialsList.length, true);
    }

    // 4. 填充球磨单数据（有保存的球磨单明细即回显，与是否曾弹窗选择排产无关）
    this.needScheduling = orderData.needScheduling ?? false;
    this.needHighMixExecution = orderData.needHighMixExecution !== false;
    if (orderData.ballMillMaterialDetails?.length > 0) {
      const hdr = orderData.ballMillHeader || {};
      const D = Number(hdr.requiredWeight) || 0;
      const productionQuantityRaw = Number(hdr.productionQuantity);
      const P = Number.isFinite(productionQuantityRaw) && productionQuantityRaw > 0
        ? productionQuantityRaw
        : (D > 0 ? D + 2 : 0);

      this.ballMillList = orderData.ballMillMaterialDetails.map((item: any) => {
        const w = Number(item.requiredWeight || item.weight) || 0;
        let d = w;
        if (D > 0 && Number.isFinite(P) && P > 0 && Math.abs(P - D) > 1e-9) {
          d = (w * D) / P;
        }
        return {
          code: item.code || item.materialCode,
          name: item.name || item.materialName,
          type: item.type || '球磨原料',
          bh: item.bh,
          demandWeight: this.formatToSignificantDigits(d, 3),
          requiredWeight: this.formatToSignificantDigits(w, 3),
          accuracy: item.accuracy || '±1g',
          bag: item.bag || '袋1',
          needSort: item.needSort ?? true,
          needScheduling: item.needScheduling || false,
          splitIndex: item.splitIndex
        };
      });

      if (orderData.ballMillHeader) {
        this.ballMillHeaders = [{
          requiredWeight: orderData.ballMillHeader.requiredWeight,
          productionQuantity: P,
          ballMillCode: orderData.ballMillHeader.ballMillCode || data.ballMillMaterialCode,
          batchNumber: orderData.ballMillHeader.batchNumber || orderData.ballMillBatchNo || ''
        }];
      }

      this.showBallMillTable = true;
      this.generateBallMillBagOptions(this.ballMillList.length, true);
    }

    // 5. 根据回显的数据重新计算分袋统计
    this.updateBagStatistics();

    this.cdr.detectChanges();
  }
}
