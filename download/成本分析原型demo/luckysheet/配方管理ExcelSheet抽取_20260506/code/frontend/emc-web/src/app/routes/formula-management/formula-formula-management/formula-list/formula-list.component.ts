import { Component, OnInit, OnDestroy, ChangeDetectorRef, ViewChild, ElementRef, AfterViewInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';

import { HttpStatus } from '@shared/consts';
import { environment } from '@env/environment';
import { FormulaApi } from '@core/api/formula/formula.api';
import { FormulaBo } from '@core/api/formula/interface';
import { MaterialApi } from '@core/api/material/material.api';
import { MaterialQuery } from '@core/api/material/interface';
import { FormulaCheckModalComponent, ProcessParamsModalComponent } from '../../formula-data-management/formula-list/formula-check-modal';
import { ProductionRecordListComponent } from '../../formula-data-management/formula-list/production-record-list/production-record-list.component';

import {
  TreeNode, MaterialInfo, ToastType, SearchParams,
  SummaryRowIndices, CachedMaterial, MaterialProportionInfo, MaterialCategoryInfo
} from './formula-list.types';
import {
  LUCKYSHEET_INITIAL_ROWS,
  LUCKYSHEET_INITIAL_COLUMNS,
  FIXED_COLUMN_COUNT,
  DEFAULT_PAGE_SIZE,
  SUMMARY_ROW_LABELS,
  SUMMARY_ROW_COUNT,
  MATERIAL_CATEGORY_NAMES,
  MATERIAL_TYPE,
  BH_TYPE
} from './formula-list.constants';

/** Luckysheet 全局声明 */
declare var luckysheet: any;

@Component({
  selector: 'app-formula-list',
  templateUrl: './formula-list.component.html',
  styleUrls: ['./formula-list.component.less']
})
export class FormulaListComponent implements OnInit, OnDestroy, AfterViewInit {

  @ViewChild('treeSidebar', { static: false }) treeSidebar?: ElementRef;
  @ViewChild('contentArea', { static: false }) contentArea?: ElementRef;
  @ViewChild('luckysheet', { static: false }) luckysheetContainer?: ElementRef;

  /** 搜索表单 */
  searchForm: FormGroup;
  /** 搜索参数 */
  searchParams: SearchParams = { formulaModel: '', createBy: null };

  /** 是否为管理员 */
  isAdmin = false;
  /** 用户列表（用于人员筛选和创建配方时选择人员） */
  userList: any[] = [];
  /** 是否显示配方对比弹窗 */
  showComparisonModal = false;
  comparisonFormulaVersions: Array<{
    id: string;
    name: string;
    version: string;
    formulaName: string;
    versionType: string;
    createTime: string;
  }> = [];

  /** 所有配方数据 */
  allFormulas: any[] = [];
  /** 树形数据（用于左侧树形展示） */
  treeData: TreeNode[] = [];

  /** 展开的节点集合 */
  expandedNodes = new Set<any>();
  /** 鼠标悬停的节点ID */
  hoveredNodeId: any = null;
  /** 鼠标悬停的节点类型 */
  hoveredNodeType = '';

  pageSize = DEFAULT_PAGE_SIZE;
  /** 总数据条数 */
  totalCount = 0;

  /** 显示创建配方模态框 */
  showCreateFormulaModal = false;
  /** 显示保存数据模态框 */
  showSaveDataModal = false;

  /** 加载状态 */
  isLoading = false;
  /** 保存状态 */
  saving = false;

  /** 当前选中的配方ID */
  selectedFormulaId: number | null = null;
  /** 当前选中的配方对象 */
  selectedFormula: any = null;
  /** 当前选中的版本ID */
  selectedVersionId: number | null = null;

  /** Luckysheet 实例 */
  luckysheetInstance: any = null;
  /** Luckysheet 初始行数 */
  luckysheetInitialRow = LUCKYSHEET_INITIAL_ROWS;
  /** Luckysheet 初始列数 */
  luckysheetInitialColumn = LUCKYSHEET_INITIAL_COLUMNS;

  /** 已选中的配方ID集合 */
  selectedFormulas = new Set<any>();
  /** 配方ID到列索引的映射 */
  formulaColumnMap = new Map<any, number>();
  /** 材料映射：配方ID -> (材料编码 -> 材料信息) */
  materialIdMap = new Map<any, Map<string, MaterialInfo>>();

  /** 汇总行的索引映射（含备注行），-1表示未创建 */
  summaryRowIndices: SummaryRowIndices = {
    remark: -1,
    total: -1,
    filler: -1,
    eoh: -1,
    cr: -1,
    cost: -1,
    wax: -1,
    liquidTotal: -1
  };

  /** 新配方型号 */
  createFormulaModel = '';
  /** 配方型号错误信息 */
  createFormulaModelError = '';

  /** 保存数据信息 */
  saveDataInfo = '';

  /** 原材料缓存：materialId -> CachedMaterial */
  private materialCache = new Map<string, CachedMaterial>();
  /** 原材料编码缓存：materialCode -> CachedMaterial */
  private materialCodeCache = new Map<string, CachedMaterial>();
  /** 材料分类缓存：categoryId -> MaterialCategoryInfo */
  private categoryCache = new Map<string, MaterialCategoryInfo>();
  /** 中间体材料组成缓存：intermediateId -> MaterialProportionInfo[] */
  private intermediateCache = new Map<string, MaterialProportionInfo[]>();
  /** 材料数据是否已加载 */
  private materialsLoaded = false;
  /** 计算防抖定时器 */
  private calculateDebounceTimer: any = null;
  /** 防抖延迟时间（毫秒） */
  private readonly CALCULATE_DEBOUNCE_DELAY = 300;

  private sheetUpdatedDebounceTimer: any = null;
  private suppressSheetUpdated = false;
  private lastSummaryUpdateTime = 0;
  private lastSheetRowCount = 0;

  private summaryRecalcDebounceTimer: any = null;
  private readonly SUMMARY_RECALC_DEBOUNCE_DELAY = 250;

  /** 临时节点ID生成器 */
  private tempNodeIdCounter = 0;

  /** 联想补全下拉框元素 */
  private autocompleteDropdown: HTMLElement | null = null;
  /** 当前编辑的单元格位置 */
  private currentEditCell: { row: number; col: number } | null = null;
  private autocompleteInputElement: HTMLElement | null = null;
  private autocompleteInputHandler: ((e: Event) => void) | null = null;
  /** 联想补全输入防抖定时器 */
  private autocompleteDebounceTimer: any = null;
  /** 联想补全防抖延迟（毫秒） */
  private readonly AUTOCOMPLETE_DEBOUNCE_DELAY = 150;
  /** 全局mousedown监听器（用于点击外部关闭联想框） */
  private autocompleteGlobalClickHandler: ((e: MouseEvent) => void) | null = null;

  /** 当前右键菜单清理：移除 DOM + document 点击监听，保证同时仅一层菜单 */
  private contextMenuTeardown: (() => void) | null = null;

  constructor(
    private fb: FormBuilder,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private http: HttpClient,
    private formulaApi: FormulaApi,
    private materialApi: MaterialApi,
    private modalService: NzModalService,
    private router: Router
  ) {
    this.searchForm = this.fb.group({
      formulaModel: [''],
      createBy: [null]
    });
  }

  /** 组件初始化 */
  ngOnInit(): void {
    this.init();
  }

  /** 视图初始化完成后 */
  async ngAfterViewInit(): Promise<void> {
    this.initLuckysheet(null).catch(() => {
      // 初始化失败，静默处理
    });

    // 加载材料数据
    await this.loadAllMaterials();
    await this.loadMaterialCategories();
  }

  /** 组件销毁时清理资源 */
  ngOnDestroy(): void {
    this.disposeContextMenu();
    this.destroyLuckysheet();
    this.clearCaches();
    this.destroyAutocomplete();
  }

  // 处理查询
  handleSearch(): void {
    const formValue = this.searchForm.value;
    // 处理 createBy：空字符串或 falsy 值都转为 null
    const createByValue = formValue.createBy;
    this.searchParams = {
      formulaModel: formValue.formulaModel || '',
      createBy: (createByValue && createByValue !== '') ? createByValue : null
    };

    this.loadData();

    // 如果输入了配方型号，在数据加载完成后定位到对应节点
    const formulaModel = this.searchParams.formulaModel.trim();
    if (formulaModel) {
      // 等待数据加载和渲染完成后再定位
      setTimeout(() => {
        this.scrollToFormulaNode(formulaModel);
      }, 300);
    }
  }

  // 处理重置
  handleReset(): void {
    this.searchForm.reset();
    // 确保所有筛选条件都重置为初始值
    this.searchParams = {
      formulaModel: '',
      createBy: null
    };
    this.loadData();
  }

  // 处理新建
  handleCreate(): void {
    this.showCreateFormulaModal = true;
  }

  handleImport(): void {
    this.showToast('导入功能待实现', 'info');
  }

  openComparisonModal(): void {
    this.comparisonFormulaVersions = this.buildComparisonVersions();
    if (this.comparisonFormulaVersions.length === 0) {
      this.showToast('暂无可用于对比的配方版本', 'warning');
      return;
    }
    this.showComparisonModal = true;
  }

  onComparisonConfirm(selectedIds: string[]): void {
    if (selectedIds.length > 0) {
      const params = { selected: selectedIds.join(',') };
      this.router.navigate(['/formula-management/formula-comparison'], { queryParams: params });
    }
    this.showComparisonModal = false;
  }

  buildComparisonVersions(): Array<{
    id: string;
    name: string;
    version: string;
    formulaName: string;
    versionType: string;
    createTime: string;
  }> {
    const versions: Array<{
      id: string;
      name: string;
      version: string;
      formulaName: string;
      versionType: string;
      createTime: string;
    }> = [];
    const visitedIds = new Set<string>();

    const walkNodes = (nodes: any[] | undefined): void => {
      (nodes || []).forEach(node => {
        if (node?.type === 'formula') {
          const rawId = node?.data?.id ?? node?.id;
          const id = rawId == null ? '' : String(rawId);
          const isTempId = typeof rawId === 'string' && rawId.startsWith('temp-');
          if (id && !isTempId && !node?._isNew && !visitedIds.has(id)) {
            const formulaName = node?.data?.formulaName || node?.data?.formulaModel || '';
            const version = node?.data?.formulaVersion || node?.name || '';
            versions.push({
              id,
              name: [formulaName, version].filter(Boolean).join(' '),
              version,
              formulaName,
              versionType: node?.data?.baseFormulaId || node?.baseFormulaId ? '历史版本' : '当前版本',
              createTime: node?.data?.createTime || ''
            });
            visitedIds.add(id);
          }
        }

        if (node?.children?.length) {
          walkNodes(node.children);
        }
      });
    };

    walkNodes(this.treeData as any[]);
    return versions;
  }

  // 处理树节点点击（只处理展开/收起）
  handleTreeNodeClick(node: any, type: string, event?: Event): void {
    if (event) {
      event.stopPropagation();
    }

    // user/model/formula 节点统一处理展开/收起
    if (type === 'user' || type === 'model' || type === 'formula') {
      this.toggleNodeExpand(node.id);
    } else if (type === 'version') {
      // 版本节点：选中版本
      this.selectedFormulaId = node.data.formulaId;
      this.selectedFormula = node.data.formula;
      this.selectedVersionId = node.data.id;
      this.cdr.markForCheck();
    }
  }

  // 处理节点右键菜单
  handleNodeContextMenu(node: any, type: string, event: MouseEvent): void {
    event.preventDefault();
    event.stopPropagation();

    // 只有配方节点才显示右键菜单
    if (type !== 'formula') {
      return;
    }

    // 检查是否已锁定（status=1）
    const isLocked = node.status === 1 || (node.data && node.data.status === 1);

    // 打开新菜单前销毁上一个，避免多菜单叠加与重复注册 document 监听
    this.disposeContextMenu();

    // 创建右键菜单（对齐原型样式）
    const menu = document.createElement('div');
    menu.className = 'context-menu';
    menu.style.cssText = `position: fixed; left: ${event.clientX}px; top: ${event.clientY}px; background: #fff; border: 1px solid #e8e8e8; box-shadow: 0 2px 8px rgba(0,0,0,0.15); border-radius: 4px; padding: 4px 0; min-width: 180px; z-index: 1000;`;

    const closeMenu = () => {
      if (menu && menu.parentNode === document.body) {
        document.body.removeChild(menu);
      }
      document.removeEventListener('click', closeMenuHandler);
      this.contextMenuTeardown = null;
    };

    const closeMenuHandler = (e: MouseEvent) => {
      if (!menu.contains(e.target as Node)) {
        closeMenu();
      }
    };

    const createMenuItem = (icon: string, text: string, onClick: () => void, highlight = false, danger = false) => {
      const item = document.createElement('div');
      item.style.cssText = `padding: 8px 16px; cursor: pointer; font-size: 14px; display: flex; align-items: center; gap: 8px; transition: background 0.2s; color: ${danger ? '#ff4d4f' : highlight ? '#338fe5' : '#303030'}; ${highlight ? 'font-weight: 500;' : ''}`;
      const iconSpan = document.createElement('span');
      iconSpan.style.cssText = 'font-size: 14px; width: 16px; text-align: center;';
      iconSpan.textContent = icon;
      const textSpan = document.createElement('span');
      textSpan.textContent = text;
      item.appendChild(iconSpan);
      item.appendChild(textSpan);
      item.onmouseover = () => { item.style.backgroundColor = '#f5f5f5'; if (!danger) item.style.color = '#338fe5'; };
      item.onmouseout = () => { item.style.backgroundColor = ''; item.style.color = danger ? '#ff4d4f' : highlight ? '#338fe5' : '#303030'; };
      item.onclick = (e: MouseEvent) => { e.stopPropagation(); closeMenu(); onClick(); };
      return item;
    };

    const createDivider = () => {
      const divider = document.createElement('div');
      divider.style.cssText = 'height: 1px; background: #e8e8e8; margin: 4px 0;';
      return divider;
    };

    const rawId = node?.data?.id ?? node?.id;
    const isTempId = typeof rawId === 'string' && rawId.startsWith('temp-');

    // 生产记录管理（顶部第一项，仅已保存节点显示）
    if (!isTempId && !node?._isNew) {
      menu.appendChild(createMenuItem('📋', '生产记录管理', () => this.handleOpenProductionRecordList(node), true));
      menu.appendChild(createDivider());
    }

    // 检查下单
    menu.appendChild(createMenuItem('📦', '检查下单', () => this.handleOrderFormula(node)));

    // 删除（已锁定不显示）
    if (!isLocked) {
      menu.appendChild(createMenuItem('🗑️', '删除版本', () => this.handleDeleteFormula(node), false, true));
    }

    document.body.appendChild(menu);
    document.addEventListener('click', closeMenuHandler);
    this.contextMenuTeardown = () => {
      if (menu.parentNode === document.body) {
        document.body.removeChild(menu);
      }
      document.removeEventListener('click', closeMenuHandler);
    };
  }

  // 处理下单操作
  async handleOrderFormula(node: any): Promise<void> {
    // 判断是否为未保存的临时节点
    const rawId = node?.data?.id ?? node?.id;
    const isTempId = typeof rawId === 'string' && rawId.startsWith('temp-');
    if (isTempId || node?._isNew) {
      this.showToast('请先保存配方后再执行下单操作', 'warning');
      return;
    }

    const formulaVersion = node.name || node.data?.formulaVersion || '未知版本';
    const confirmed = confirm(`确定要对配方版本"${formulaVersion}"执行下单操作吗？确认下单后该版本将被锁定，无法编辑和删除。`);

    if (!confirmed) {
      return;
    }

    // 直接打开检查下单弹框，不提前锁定配方
    this.openCheckOrderModal(node);
  }

  // 处理打开生产记录列表
  handleOpenProductionRecordList(node: any): void {
    // 获取配方ID和版本信息（树节点中 data.id / node.id 即为 emc_formula 主键，用于 list-by-formula）
    const rawId = node?.data?.id ?? node?.id;
    const formulaId = node?.data?.formulaId ?? node?.formulaId ?? rawId;
    const formulaVersion = node.name || node.data?.formulaVersion || '未知版本';
    const formulaModel = node?.data?.formulaModel ?? node?.data?.formulaName ?? node?.formulaModel ?? '';

    // 创建生产记录列表弹窗
    const modal = this.modalService.create({
      nzTitle: `配方 ${formulaVersion} - 生产记录管理`,
      nzContent: ProductionRecordListComponent,
      nzWidth: '800px',
      nzStyle: { top: '50px' },
      /** overflow 不用 auto：空列表时内部高度略超 530px 会整条 modal 出滚动条；有数据时由 nz-table 的 nzScroll 承担纵向滚动 */
      nzBodyStyle: { padding: '0', height: '530px', overflow: 'hidden' },
      nzData: {
        formulaId,
        formulaVersion,
        formulaModel
      },
      nzFooter: [
        {
          label: '关闭',
          onClick: () => modal.destroy()
        }
      ]
    });

    // 当列表弹窗关闭后，如果是因为查看详情而关闭，则在详情弹窗关闭后重新打开列表
    modal.afterClose.subscribe((result: any) => {
      if (result === 'viewDetail') {
        // 查找最新打开的detail modal并监听其关闭
        const openModals = this.modalService.openModals;
        if (openModals.length > 0) {
          const latestModal = openModals[openModals.length - 1];
          latestModal.afterClose.subscribe(() => {
            this.handleOpenProductionRecordList(node);
          });
        }
      }
    });
  }

  // 处理删除操作
  async handleDeleteFormula(node: any): Promise<void> {
    const formulaVersion = node.name || node.data?.formulaVersion || '未知版本';
    const confirmed = confirm(`确定要删除配方版本"${formulaVersion}"吗？`);

    if (!confirmed) {
      return;
    }

    const rawId = node?.data?.id ?? node?.id;
    const isTempId = typeof rawId === 'string' && rawId.startsWith('temp-');
    const isTempNode = !!node?._isNew || isTempId;
    const deleteId = typeof rawId === 'number' ? rawId : typeof rawId === 'string' && /^\d+$/.test(rawId) ? rawId : null;

    try {
      // 检查是否已锁定
      if (node.status === 1 || (node.data && node.data.status === 1)) {
        this.showToast('已锁定的配方不允许删除', 'error');
        return;
      }

      // 新创建但未保存的节点（临时ID）仅做前端移除，不调用后端删除接口
      if (isTempNode) {
        this.removeNodeFromTree(node);
        this.removeFormulaFromSheet(node.id);
        this.showToast('已移除未保存的配方版本', 'success');
        return;
      }

      if (deleteId === null) {
        this.showToast('删除失败：配方ID无效', 'error');
        return;
      }

      // 从树形结构中删除节点
      this.removeNodeFromTree(node);

      // 从表格中删除对应列
      this.removeFormulaFromSheet(node.id);

      // 调用删除接口
      const result = await firstValueFrom(this.formulaApi.deleteFormula([deleteId] as any));

      if (result && result.code === 200) {
        this.showToast('删除成功', 'success');
        // 重新加载数据
        await this.loadData();
      } else {
        this.showToast('删除失败：' + (result?.message || '未知错误'), 'error');
        // 如果删除失败，重新加载数据恢复树形结构
        await this.loadData();
      }
    } catch (error) {
      this.showToast('删除失败：' + ((error as Error).message || '未知错误'), 'error');
      // 如果删除失败，重新加载数据恢复树形结构
      await this.loadData();
    }
  }

  // 处理双击编辑
  handleNodeDoubleClick(node: any, type: string, event?: Event): void {
    if (event) {
      event.stopPropagation();
    }

    // 只有配方节点才能编辑
    if (type !== 'formula') {
      return;
    }

    // 检查是否已锁定
    if (node.status === 1 || (node.data && node.data.status === 1)) {
      this.showToast('已锁定的配方不允许编辑', 'warning');
      return;
    }

    if (node._isEditing) {
      return;
    }

    // 统一使用模板内的编辑态（tree-node-edit-input），避免手工替换DOM导致状态错乱
    node._isEditing = true;
    this.cdr.markForCheck();
    // 聚焦到输入框
    setTimeout(() => {
      const inputEl = document.querySelector(`[data-node-id="${node.id}"] .tree-node-edit-input`) as HTMLInputElement;
      if (inputEl) {
        inputEl.focus();
        inputEl.select();
      }
    }, 50);
    return;
  }

  // 处理配方复选框选中
  async handleFormulaCheckboxChange(formulaNode: any, event: Event): Promise<void> {
    event.stopPropagation();
    const checked = (event.target as HTMLInputElement).checked;

    if (checked) {
      // 选中配方：添加到表格
      if (!this.selectedFormulas.has(formulaNode.id)) {
        await this.addFormulaToSheet(formulaNode.id);
      }
    } else {
      // 取消选中：从表格中移除
      if (this.selectedFormulas.has(formulaNode.id)) {
        this.removeFormulaFromSheet(formulaNode.id);
      }
      // 如果这是当前选中的配方，清除选中状态
      if (this.selectedFormulaId === formulaNode.id) {
        this.selectedFormulaId = null;
        this.selectedFormula = null;
        this.selectedVersionId = null;
      }
    }
    this.cdr.markForCheck();
  }

  // 检查配方是否被选中
  isFormulaSelected(formulaId: string): boolean {
    return this.selectedFormulas.has(formulaId);
  }

  // 保存配方数据（增强版，支持新创建的配方版本）
  async saveFormulaData(): Promise<void> {
    if (!this.luckysheetInstance) {
      this.message.warning('表格未初始化');
      return;
    }

    if (this.selectedFormulas.size === 0) {
      this.message.warning('请至少选择一个配方');
      return;
    }

    try {
      // 比例二次确认弹窗展示期间不进入「保存中」态；仅在确认继续保存或无需弹窗后再设置 saving

      // 1. 收集所有新创建的配方版本节点
      const newNodes = this.collectNewNodes();

      // 2. 验证新节点
      if (newNodes.length > 0) {
        const newNodeValidation = this.validateNewNodes(newNodes);
        if (!newNodeValidation.valid) {
          this.message.error(newNodeValidation.message);
          return;
        }

        // 3. 创建新配方版本
        await this.createNewFormulaVersions(newNodes);
      }

      // 4. 从Luckysheet获取所有数据
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        this.message.warning('表格数据为空');
        return;
      }

      // 5. 解析表格数据，提取每个配方的材料信息
      const formulaDataList = this.extractFormulaDataFromSheet(sheet);

      // 5.1 保存前检查每个配方版本材料配比总和是否为100（不通过时提示确认，确认后才继续）
      const formulasWithMaterialsAll = formulaDataList.filter(f => f.materials && f.materials.length > 0);
      if (formulasWithMaterialsAll.length > 0) {
        const isAllProportionValid = formulasWithMaterialsAll.every(f => this.isFormulaProportionSum100(f.materials));
        if (!isAllProportionValid) {
          const confirmed = await this.confirmContinueWhenProportionInvalid();
          if (!confirmed) {
            return;
          }
        }
      }

      this.saving = true;
      this.cdr.markForCheck();

      // 6. 数据验证（只验证有材料数据的配方）
      const formulasWithMaterials = formulaDataList.filter(f => f.materials && f.materials.length > 0);
      if (formulasWithMaterials.length > 0) {
        const validationResult = this.validateFormulaData(formulasWithMaterials);
        if (!validationResult.valid) {
          this.message.error(validationResult.message);
          return;
        }

        // 7. 批量更新配方数据（使用FormulaApi服务）
        const updatePromises = formulasWithMaterials.map(formulaData =>
          this.updateFormulaMaterials(formulaData.formulaId, formulaData.materials, formulaData.formulaRemark)
        );

        await Promise.all(updatePromises);
      }

      // 8. 清除新节点标记
      this.clearNewNodeFlags();

      this.message.success('保存成功');

      // 9. 调用后端接口计算并更新汇总行
      // 获取所有已保存的配方ID
      const savedFormulaIds = Array.from(this.formulaColumnMap.keys());
      if (savedFormulaIds.length > 0) {
        await this.updateSummaryRows(savedFormulaIds);
      }

      // 10. 重新加载数据刷新界面
      await this.loadData();

    } catch (error) {
      this.message.error('保存失败，请重试');
    } finally {
      this.saving = false;
    }
  }

  // 检查节点是否展开
  isNodeExpanded(nodeId: any): boolean {
    return this.expandedNodes.has(nodeId);
  }

  // 检查节点是否有子节点
  hasChildren(node: any): boolean {
    // 用户节点永远显示展开按钮（即使没有子节点）
    return (node && node.type === 'user') || (node && node.children && Array.isArray(node.children) && node.children.length > 0);
  }

  handleAddUserFormula(userNode: any, event: Event): void {
    event.stopPropagation();
    this.showToast('添加配方功能待实现', 'info');
  }

  // 鼠标进入节点
  onNodeMouseEnter(node: any, type: string): void {
    this.hoveredNodeId = node.id;
    this.hoveredNodeType = type;
  }

  // 鼠标离开节点
  onNodeMouseLeave(_node: any, _type: string): void {
    this.hoveredNodeId = null;
    this.hoveredNodeType = '';
  }

  // 添加子版本
  handleAddChildVersion(parentNode: any, parentType: string, event: Event): void {
    event.stopPropagation();

    // 生成临时ID
    const tempId = `temp-${Date.now()}-${this.tempNodeIdCounter++}`;

    // 生成默认版本名称
    const defaultName = this.generateDefaultVersionName(parentNode, parentType);

    // 创建新节点
    const newNode = this.createNewVersionNode(parentNode, tempId, defaultName);

    // 添加到树形结构
    this.addNodeToTree(parentNode, newNode);

    // 展开父节点
    if (!this.expandedNodes.has(parentNode.id)) {
      this.expandedNodes.add(parentNode.id);
    }

    // 进入编辑状态
    setTimeout(() => {
      newNode._isEditing = true;
      this.cdr.markForCheck();
      // 聚焦到输入框
      setTimeout(() => {
        const inputEl = document.querySelector(`[data-node-id="${tempId}"] .tree-node-edit-input`) as HTMLInputElement;
        if (inputEl) {
          inputEl.focus();
          inputEl.select();
        }
      }, 50);
    }, 50);
  }

  // 完成节点编辑
  async finishNodeEdit(node: any, event?: Event): Promise<void> {
    if (event) {
      event.stopPropagation();
    }

    if (node?._editSubmitting) {
      return;
    }
    node._editSubmitting = true;

    const newName = node.name?.trim();
    const oldName = (node.data?.formulaVersion ?? node.name)?.trim?.() || node.data?.formulaVersion || node.name;

    // 验证
    if (!newName) {
      this.message.warning('节点名称不能为空');
      node._editSubmitting = false;
      return;
    }

    // 检查同级节点名称是否重复
    const parentNode = this.findParentNode(node);
    if (parentNode && parentNode.children) {
      const duplicate = parentNode.children.find((sibling: any) =>
        sibling.id !== node.id && sibling.name === newName
      );
      if (duplicate) {
        this.message.warning('节点名称不能与同级节点重复');
        node._editSubmitting = false;
        return;
      }
    }

    // 更新节点名称（如后端更新失败，需要回滚 oldName）
    node.name = newName;
    if (node.data) {
      node.data.formulaVersion = newName;
    }

    // 退出编辑状态
    node._isEditing = false;

    // 如果是新节点，添加到表格
    try {
      if (node._isNew) {
        if (this.formulaColumnMap.has(node.id)) {
          this.updateSheetColumnHeader(node);
        } else {
          await this.addNewVersionToSheet(node);
        }
      } else {
        // 如果是已存在的节点，先更新后端，再更新表格列头
        const rawId = node?.data?.id ?? node?.id;
        const formulaId = rawId ? String(rawId) : null;

        if (formulaId == null) {
          this.message.error('更新失败：配方ID无效');
          node.name = oldName;
          if (node.data) {
            node.data.formulaVersion = oldName;
          }
          this.cdr.markForCheck();
          return;
        }

        const newValue = node.name;

        const formulaBo: any = {
          id: formulaId,
          formulaVersion: newValue
        };

        const formulaDetail = await firstValueFrom(this.formulaApi.getFormula(formulaId));
        if (formulaDetail && formulaDetail.code === 200 && formulaDetail.data) {
          Object.assign(formulaBo, {
            formulaName: formulaDetail.data.formulaName,
            formulaCode: formulaDetail.data.formulaCode,
            proportions: formulaDetail.data.proportions || []
          });
        }

        const result = await firstValueFrom(this.formulaApi.updateFormula(formulaBo));
        if (result && result.code === 200) {
          if (node.data) {
            node.data.formulaVersion = newValue;
          }
          this.updateSheetColumnHeader(node);
          this.showToast('更新成功', 'success');
        } else {
          this.showToast('更新失败：' + (result?.message || '未知错误'), 'error');
          node.name = oldName;
          if (node.data) {
            node.data.formulaVersion = oldName;
          }
        }
      }
    } catch (error) {
      this.showToast('更新失败：' + ((error as Error).message || '未知错误'), 'error');
      node.name = oldName;
      if (node.data) {
        node.data.formulaVersion = oldName;
      }
    } finally {
      node._editSubmitting = false;
      this.cdr.markForCheck();
    }
  }

  // 取消节点编辑
  cancelNodeEdit(node: any, event?: Event): void {
    if (event) {
      event.stopPropagation();
    }

    if (node._isNew) {
      // 如果是新节点，删除节点和表格列
      this.removeNodeFromTree(node);
      if (this.formulaColumnMap.has(node.id)) {
        this.removeFormulaFromSheet(node.id);
      }
    } else {
      // 如果是已存在的节点，恢复原名称
      node.name = node.data?.formulaVersion || node.name;
      node._isEditing = false;
    }
    this.cdr.markForCheck();
  }

  /**
   * 显示提示消息
   * @param message - 消息内容
   * @param type - 消息类型 (success/error/info/warning)
   */
  showToast(message: string, type: ToastType = 'success'): void {
    switch (type) {
      case 'success':
        this.message.success(message);
        break;
      case 'error':
        this.message.error(message);
        break;
      case 'warning':
        this.message.warning(message);
        break;
      default:
        this.message.info(message);
    }
  }

  /**
   * 关闭创建配方模态框
   * @param event - 可选的事件对象
   */
  closeCreateFormulaModal(event?: Event): void {
    if (event) {
      event.stopPropagation();
    }
    this.showCreateFormulaModal = false;
    this.createFormulaModel = '';
    this.createFormulaModelError = '';
  }

  // 确认创建配方型号
  async handleCreateFormulaConfirm(): Promise<void> {
    // 验证
    this.createFormulaModelError = '';

    if (!this.createFormulaModel || !this.createFormulaModel.trim()) {
      this.createFormulaModelError = '请输入配方型号';
      return;
    }

    try {
      // 调用创建配方型号接口
      const result = await firstValueFrom(
        this.formulaApi.createFormulaModel(this.createFormulaModel.trim(), this.createFormulaModel.trim())
      );

      if (result && result.code === 200) {
        this.showToast('创建配方型号成功', 'success');
        this.closeCreateFormulaModal();
        // 重新加载数据
        await this.loadData();
      } else {
        this.showToast('创建配方型号失败：' + (result?.message || '未知错误'), 'error');
      }
    } catch (error) {
      this.showToast('创建配方型号失败：' + ((error as Error).message || '未知错误'), 'error');
    }
  }

  /**
   * 关闭保存数据模态框
   * @param event - 可选的事件对象
   */
  closeSaveDataModal(event?: Event): void {
    if (event) {
      event.stopPropagation();
    }
    this.showSaveDataModal = false;
    this.saveDataInfo = '';
  }

  async handleSaveDataConfirm(): Promise<void> {
    try {
      this.showToast('保存功能待实现', 'info');
      this.closeSaveDataModal();
    } catch (error) {
      this.showToast('保存数据失败：' + ((error as Error).message || '未知错误'), 'error');
    }
  }

  /** 关闭并清理当前右键菜单（换节点再右键、离开页面前调用） */
  private disposeContextMenu(): void {
    if (this.contextMenuTeardown) {
      this.contextMenuTeardown();
    }
    this.contextMenuTeardown = null;
  }

  /** 检查 Luckysheet 是否已初始化并可用 */
  private isLuckysheetReady(): boolean {
    return typeof luckysheet !== 'undefined' && luckysheet !== null && this.luckysheetInstance !== null;
  }

  /**
   * 销毁联想补全下拉框
   */
  private destroyAutocomplete(): void {
    if (this.autocompleteDropdown && this.autocompleteDropdown.parentNode) {
      this.autocompleteDropdown.parentNode.removeChild(this.autocompleteDropdown);
      this.autocompleteDropdown = null;
    }
    this.detachAutocompleteInputListener();
    if (this.autocompleteDebounceTimer) {
      clearTimeout(this.autocompleteDebounceTimer);
      this.autocompleteDebounceTimer = null;
    }
    // 移除全局mousedown监听，防止内存泄漏
    if (this.autocompleteGlobalClickHandler) {
      document.removeEventListener('mousedown', this.autocompleteGlobalClickHandler);
      this.autocompleteGlobalClickHandler = null;
    }
  }

  /**
   * 清理所有缓存
   * @private
   */
  private clearCaches(): void {
    this.materialCache.clear();
    this.materialCodeCache.clear();
    this.categoryCache.clear();
    this.intermediateCache.clear();
    this.materialsLoaded = false;
  }

  /**
   * 销毁 Luckysheet 实例
   * @private
   */
  private destroyLuckysheet(): void {
    if (this.luckysheetInstance) {
      try {
        if (typeof luckysheet !== 'undefined' && luckysheet?.destroy) {
          luckysheet.destroy();
        }
      } catch {
        // 销毁失败，静默处理
      }
      this.luckysheetInstance = null;
    }
  }

  /**
   * 初始化组件数据
   */
  private async init(): Promise<void> {
    this.loadData();
  }

  /**
   * 通用 API 请求方法
   * @param url - 请求地址
   * @param method - HTTP 方法 (GET/POST/PUT/PATCH/DELETE)
   * @param data - 请求数据
   * @returns Promise<any> 响应数据
   */
  private async apiRequest(url: string, method: string = 'GET', data: any = null): Promise<any> {
    try {
      // 构建完整的URL（如果环境配置了serverUrl，则使用它）
      const fullUrl = environment.serverUrl ? `${environment.serverUrl}${url}` : url;

      let request: Promise<any>;

      switch (method.toUpperCase()) {
        case 'GET':
          request = firstValueFrom(this.http.get<any>(fullUrl));
          break;
        case 'POST':
          request = firstValueFrom(this.http.post<any>(fullUrl, data));
          break;
        case 'PUT':
          request = firstValueFrom(this.http.put<any>(fullUrl, data));
          break;
        case 'PATCH':
          request = firstValueFrom(this.http.patch<any>(fullUrl, data));
          break;
        case 'DELETE':
          request = firstValueFrom(this.http.delete<any>(fullUrl));
          break;
        default:
          return Promise.reject(new Error(`不支持的HTTP方法: ${method}`));
      }

      const result = await request;

      // 处理后端返回的R格式：{code: 200, data: ..., msg: ...}
      // 注意：拦截器可能已经处理了响应，这里需要检查实际返回的数据结构
      if (result && (result.code === 200 || result.code === 0 || result.code === HttpStatus.Success)) {
        return result.data || result;
      } else if (result && result.code !== undefined) {
        // 如果返回了code但不是成功状态
        const errorMsg = result.msg || result.message || '请求失败';
        this.message.error(errorMsg);
        return Promise.reject(new Error(errorMsg));
      } else {
        // 如果没有code字段，直接返回结果（可能拦截器已经处理过）
        return result;
      }
    } catch (error: any) {
      // 如果错误已经有消息，显示它；否则显示通用错误
      if (error.error && error.error.message) {
        this.message.error(error.error.message);
      } else if (error.message) {
        this.message.error(error.message);
      } else {
        this.message.error('请求失败，请稍后重试');
      }
      return Promise.reject(error);
    }
  }

  // 检查用户角色
  private async checkUserRole(): Promise<void> {
    try {
      // 调用API获取当前用户信息
      const result = await this.apiRequest('/api/v1/user/emc-formula/current', 'GET');
      // apiRequest 已经返回了 data 字段，所以直接检查 result
      if (result && typeof result === 'object') {
        // 如果返回的是对象，检查是否有 isAdmin 字段
        this.isAdmin = result.isAdmin === true || (result.data && result.data.isAdmin === true);
      } else {
        // 如果API调用失败，使用URL参数作为后备方案
        const urlParams = new URLSearchParams(window.location.search);
        this.isAdmin = urlParams.get('admin') === 'true';
      }
    } catch (error) {
      // 如果API调用失败，使用URL参数作为后备方案
      const urlParams = new URLSearchParams(window.location.search);
      this.isAdmin = urlParams.get('admin') === 'true';
    }

    this.cdr.markForCheck();
  }

  // 加载用户列表
  private async loadUserList(): Promise<void> {
    try {
      const result = await this.apiRequest('/api/v1/user/emc-formula/getAllUser', 'GET');
      if (result && result.data) {
        this.userList = result.data || [];
      } else if (result && Array.isArray(result)) {
        this.userList = result || [];
      }
      this.cdr.markForCheck();
    } catch (error) {
      this.showToast('加载用户列表失败', 'error');
    }
  }

  // 加载数据
  private async loadData(): Promise<void> {
    try {
      this.isLoading = true;

      await this.checkUserRole();
      if (this.isAdmin) {
        await this.loadUserList();
      }
      // 根据用户角色调用不同的接口
      if (this.isAdmin) {
        // 管理员：调用 list-formulas-group-by-user 接口
        const result = await this.apiRequest(
          '/api/emc-formula/formula/list-formulas-group-by-user',
          'GET'
        );

        // 转换为树形结构：用户 -> 配方型号 -> 配方版本
        this.treeData = this.transformUserFormulaList(result || []);
        // 同时保存所有配方到 allFormulas（用于其他功能）
        this.allFormulas = [];
        (result || []).forEach((userFormula: any) => {
          if (userFormula.modelList && Array.isArray(userFormula.modelList)) {
            userFormula.modelList.forEach((model: any) => {
              if (model.formulaList && Array.isArray(model.formulaList)) {
                const transformedFormulas = this.transformFormulaList(model.formulaList);
                this.allFormulas = this.allFormulas.concat(transformedFormulas);
              }
            });
          }
        });
      } else {
        // 普通用户：调用 get-current-user-formulas 接口
        const result = await this.apiRequest(
          '/api/emc-formula/formula/get-current-user-formulas',
          'GET'
        );

        // 转换为树形结构：配方型号 -> 配方版本
        this.treeData = this.transformModelFormulaList(result || []);
        // 保存所有配方到 allFormulas
        this.allFormulas = [];
        (result || []).forEach((model: any) => {
          if (model.formulaList && Array.isArray(model.formulaList)) {
            const transformedFormulas = this.transformFormulaList(model.formulaList);
            this.allFormulas = this.allFormulas.concat(transformedFormulas);
          }
        });
      }

      // 过滤数据
      let filteredTreeData = this.filterTreeData(this.treeData);

      // 按创建时间倒序排列（新的在上方）
      filteredTreeData = this.sortTreeData(filteredTreeData);

      // 保存过滤后的数据
      this.treeData = filteredTreeData;
      this.totalCount = this.countTreeNodes(filteredTreeData);

      this.isLoading = false;
      this.cdr.markForCheck();
    } catch (error) {
      this.isLoading = false;
      this.showToast('加载数据失败：' + ((error as Error).message || '网络错误，请稍后重试'), 'error');
    }
  }

  // 转换用户配方列表为树形结构（管理员使用）：用户 -> 配方型号 -> 配方版本
  private transformUserFormulaList(userFormulaList: any[]): any[] {
    return userFormulaList.map(userFormula => {
      const modelList = userFormula.modelList || [];

      // 转换配方型号列表
      const modelNodes = modelList.map((model: any) => {
        const formulaList = model.formulaList || [];

        // 转换配方版本列表，构建父子关系
        const formulaNodes = this.buildFormulaVersionTree(formulaList);

        return {
          type: 'model',
          id: model.modelId,
          name: model.modelCode || model.modelName,
          data: model,
          children: formulaNodes  // 即使没有配方版本也保留空数组，确保配方型号显示在树中
        };
      });

      return {
        type: 'user',
        id: userFormula.userId,
        name: userFormula.userName || '未知用户',
        children: modelNodes.length > 0 ? modelNodes : undefined,
        data: userFormula
      };
    });
  }

  // 转换配方型号列表为树形结构（普通用户使用）：配方型号 -> 配方版本
  private transformModelFormulaList(modelList: any[]): any[] {
    return modelList.map((model: any) => {
      const formulaList = model.formulaList || [];

      // 转换配方版本列表，构建父子关系
      const formulaNodes = this.buildFormulaVersionTree(formulaList);

      return {
        type: 'model',
        id: model.modelId,
        name: model.modelCode || model.modelName,
        data: model,
        children: formulaNodes  // 即使没有配方版本也保留空数组，确保配方型号显示在树中
      };
    });
  }

  // 根据 base_formula_id 构建配方版本树形结构
  private buildFormulaVersionTree(formulaList: any[]): any[] {
    if (!formulaList || formulaList.length === 0) {
      return [];
    }

    // 先转换所有配方为节点，使用配方版本号作为节点名称
    const formulaNodes = formulaList.map((formula: any) => {
      const transformed = this.transformSingleFormula(formula);
      const baseFormulaId = (formula.baseFormulaId != null && formula.baseFormulaId !== 0) ? formula.baseFormulaId : null;

      return {
        type: 'formula',
        id: formula.id,
        baseFormulaId,
        name: formula.formulaVersion || formula.formulaCode || formula.formulaName, // 使用配方版本号
        data: transformed,
        status: formula.status, // 保存状态，用于判断是否锁定
        _originalChildren: []
      };
    });

    // 根据 base_formula_id 构建父子关系
    const formulaMap = new Map<number, any>();
    const rootFormulas: any[] = [];

    // 先建立索引
    formulaNodes.forEach(node => {
      const nodeId = typeof node.id === 'string' ? parseInt(node.id, 10) : node.id;
      formulaMap.set(nodeId, node);
    });

    // 构建父子关系
    formulaNodes.forEach(node => {
      let baseFormulaId = node.baseFormulaId;
      if (typeof baseFormulaId === 'string') {
        baseFormulaId = parseInt(baseFormulaId, 10);
      }

      if (baseFormulaId != null && baseFormulaId !== 0 && !isNaN(baseFormulaId) && formulaMap.has(baseFormulaId)) {
        const parentNode = formulaMap.get(baseFormulaId);
        if (!parentNode._originalChildren) {
          parentNode._originalChildren = [];
        }
        parentNode._originalChildren.push(node);
      } else {
        rootFormulas.push(node);
      }
    });

    // 构建配方树
    const buildTree = (node: any): any => {
      const children: any[] = [];

      if (node._originalChildren && node._originalChildren.length > 0) {
        node._originalChildren.forEach((child: any) => {
          children.push(buildTree(child));
        });
      }

      return {
        ...node,
        children: children.length > 0 ? children : undefined,
        _originalChildren: undefined
      };
    };

    return rootFormulas.map(node => buildTree(node));
  }

  // 转换单个配方数据
  private transformSingleFormula(formula: any): any {
    // 转换版本数据
    const versions: any[] = [];
    if (formula.formulaVersion) {
      versions.push({
        id: formula.formulaVersion,
        name: formula.formulaVersion
      });
    }

    // 转换材料数据（如果有proportions字段）
    const materials: any[] = [];
    if (formula.proportions && Array.isArray(formula.proportions)) {
      formula.proportions.forEach((prop: any) => {
        materials.push({
          name: prop.materialCode || prop.materialName,
          materialName: prop.materialName,
          equivalent: prop.equivalent || 0,
          price: prop.price || 0,
          values: {
            [formula.formulaVersion]: prop.proportion || 0
          }
        });
      });
    }

    return {
      id: formula.id,
      formulaName: formula.formulaName,
      formulaModel: formula.formulaCode,
      baseFormulaId: formula.baseFormulaId || null,
      creator: '未知',
      createTime: formula.createTime || new Date().toISOString(),
      versions,
      materials,
      status: formula.status
    };
  }

  // 过滤树形数据（支持三层结构：用户->配方型号->配方版本）
  private filterTreeData(treeData: any[]): any[] {
    if (!treeData || treeData.length === 0) {
      return [];
    }

    let filtered = treeData;

    // 按配方型号过滤
    if (this.searchParams.formulaModel && this.searchParams.formulaModel.trim()) {
      const formulaModel = this.searchParams.formulaModel.trim().toLowerCase();
      filtered = filtered.map(node => {
        if (node.type === 'user') {
          // 用户节点：过滤其子节点（配方型号）
          const filteredModelChildren = (node.children || []).map((modelNode: any) => {
            // 检查配方型号名称是否匹配
            const modelName = (modelNode.name || modelNode.data?.modelCode || modelNode.data?.modelName || '').toLowerCase();
            if (modelName.includes(formulaModel)) {
              return modelNode; // 配方型号匹配，返回整个型号及其所有配方版本
            }
            // 配方型号不匹配，检查其下的配方版本
            const filteredFormulaChildren = this.filterFormulaNodes(modelNode.children || [], formulaModel);
            if (filteredFormulaChildren.length > 0) {
              return {
                ...modelNode,
                children: filteredFormulaChildren
              };
            }
            return null;
          }).filter((n: any) => n !== null);

          return {
            ...node,
            children: filteredModelChildren
          };
        } else if (node.type === 'model') {
          // 配方型号节点：过滤其子节点（配方版本）
          const modelName = (node.name || node.data?.modelCode || node.data?.modelName || '').toLowerCase();
          if (modelName.includes(formulaModel)) {
            return node; // 配方型号匹配，返回整个型号及其所有配方版本
          }
          // 配方型号不匹配，检查其下的配方版本
          const filteredFormulaChildren = this.filterFormulaNodes(node.children || [], formulaModel);
          if (filteredFormulaChildren.length > 0) {
            return {
              ...node,
              children: filteredFormulaChildren
            };
          }
          return null;
        } else {
          // 配方版本节点：直接过滤
          const model = (node.name || node.data?.formulaVersion || node.data?.formulaCode || node.data?.formulaName || '').toLowerCase();
          return model.includes(formulaModel) ? node : null;
        }
      }).filter((node: any) => {
        if (node === null) return false;
        if (node.type === 'user') {
          // 用户节点：必须有子节点（配方型号）
          return node.children && node.children.length > 0;
        }
        return true;
      });
    }

    // 按创建人过滤（仅管理员）
    if (this.isAdmin && this.searchParams.createBy) {
      filtered = filtered.filter(node => {
        if (node.type === 'user') {
          return String(node.id) === String(this.searchParams.createBy);
        }
        return true;
      });
    }

    return filtered;
  }

  // 过滤配方节点（递归）
  private filterFormulaNodes(formulaNodes: any[], searchText: string): any[] {
    if (!formulaNodes || formulaNodes.length === 0) {
      return [];
    }

    return formulaNodes.map(node => {
      const nodeName = (node.name || node.data?.formulaVersion || node.data?.formulaCode || node.data?.formulaName || '').toLowerCase();
      if (nodeName.includes(searchText)) {
        // 节点匹配，递归过滤子节点
        const filteredChildren = this.filterFormulaNodes(node.children || [], searchText);
        return {
          ...node,
          children: filteredChildren.length > 0 ? filteredChildren : undefined
        };
      } else {
        // 节点不匹配，检查子节点
        const filteredChildren = this.filterFormulaNodes(node.children || [], searchText);
        if (filteredChildren.length > 0) {
          return {
            ...node,
            children: filteredChildren
          };
        }
        return null;
      }
    }).filter((n: any) => n !== null);
  }

  // 排序树形数据（支持三层结构）
  private sortTreeData(treeData: any[]): any[] {
    const sortNode = (node: any): any => {
      if (node.children && Array.isArray(node.children)) {
        const sortedChildren = node.children.map((child: any) => sortNode(child)).sort((a: any, b: any) => {
          if (a.type === 'model' && b.type === 'model') {
            // 配方型号按名称排序
            return a.name.localeCompare(b.name);
          }
          if (a.type === 'formula' && b.type === 'formula') {
            // 配方版本按创建时间倒序
            const dateA = new Date(a.data?.createTime || 0);
            const dateB = new Date(b.data?.createTime || 0);
            return dateB.getTime() - dateA.getTime();
          }
          return 0;
        });
        return {
          ...node,
          children: sortedChildren
        };
      }
      return node;
    };

    return treeData.map(node => sortNode(node)).sort((a, b) => {
      if (a.type === 'user' && b.type === 'user') {
        return a.name.localeCompare(b.name);
      }
      if (a.type === 'model' && b.type === 'model') {
        return a.name.localeCompare(b.name);
      }
      return 0;
    });
  }

  // 统计树节点数量（支持三层结构）
  private countTreeNodes(treeData: any[]): number {
    let count = 0;
    const countNode = (node: any): void => {
      count += 1;
      if (node.children && Array.isArray(node.children)) {
        node.children.forEach((child: any) => countNode(child));
      }
    };
    treeData.forEach(node => countNode(node));
    return count;
  }

  // 转换后端返回的配方列表数据格式
  private transformFormulaList(formulaList: any[]): any[] {
    return formulaList.map(formula => {
      // 转换版本数据
      const versions: any[] = [];
      if (formula.formulaVersion) {
        versions.push({
          id: formula.formulaVersion,
          name: formula.formulaVersion
        });
      }

      // 转换材料数据（如果有proportions字段）
      const materials: any[] = [];
      if (formula.proportions && Array.isArray(formula.proportions)) {
        formula.proportions.forEach((prop: any) => {
          materials.push({
            name: prop.materialCode || prop.materialName,
            materialName: prop.materialName,
            equivalent: prop.equivalent || 0,
            price: prop.price || 0,
            values: {
              [formula.formulaVersion]: prop.proportion || 0
            }
          });
        });
      }

      return {
        id: formula.id,
        formulaName: formula.formulaName,
        formulaModel: formula.formulaCode,
        creator: formula.creatorName || '未知',
        createTime: formula.createTime || new Date().toISOString(),
        versions,
        materials,
        status: formula.status
      };
    });
  }

  // 定位到指定的配方型号节点
  private scrollToFormulaNode(formulaModel: string): void {
    // 在Angular中，可以通过ViewChild和ElementRef来定位
    if (this.treeSidebar && this.treeSidebar.nativeElement) {
      const node = this.treeSidebar.nativeElement.querySelector(`[data-formula-model="${formulaModel}"]`);
      if (node) {
        node.scrollIntoView({ behavior: 'smooth', block: 'center' });
        node.classList.add('search-highlight');
        node.classList.remove('search-highlight');
      }
    }
  }

  /** 切换节点展开/收起状态 */
  private toggleNodeExpand(nodeId: any): void {
    if (this.expandedNodes.has(nodeId)) {
      this.expandedNodes.delete(nodeId);
    } else {
      this.expandedNodes.add(nodeId);
    }
    this.cdr.markForCheck();
  }

  // 打开检查下单弹框；restoredCheckState 为从工艺参数「上一步」返回时的配方检查快照
  private openCheckOrderModal(node: any, restoredCheckState?: any): void {
    const formulaId = node.id || node.data?.id;
    if (!formulaId) {
      this.showToast('无法获取配方ID', 'error');
      return;
    }

    // 先获取完整的配方详情
    this.formulaApi.getFormula(formulaId).subscribe({
      next: (response) => {
        if (response.code === 200 && response.data) {
          const formulaData = response.data;
          // 将 proportions 转换为 materials（检查下单弹框需要 materials 字段）
          if (formulaData.proportions && !formulaData.materials) {
            formulaData.materials = formulaData.proportions.map((p: any) => ({
              id: p.materialId,
              materialCode: p.materialCode,
              materialName: p.materialName,
              name: p.materialName,
              proportion: p.proportion,
              bh: p.bh,
              categoryId: p.categoryId,
              categoryName: p.categoryName,
              remark: p.remark,
              isMerged: p.isMerged,
              ballMillMaterialCode: p.ballMillMaterialCode
            }));
          }
          const modal = this.modalService.create({
            nzTitle: '配方检查下单',
            nzContent: FormulaCheckModalComponent,
            nzWidth: '1720px',
            nzStyle: { top: '50px', height: '800px' },
            nzBodyStyle: { padding: '10px', height: '705px' },
            nzData: {
              formulaData,
              restoredCheckState
            },
            nzFooter: [
              {
                label: '下单',
                type: 'primary',
                onClick: (instance: any) => {
                  // 先保存配方检查单，然后打开工艺参数设置弹窗
                  instance.save().then((checkResult: any) => {
                    if (checkResult) {
                      modal.destroy();
                      this.openProcessParamsModal(formulaData, checkResult);
                    }
                  });
                  return false;
                }
              },
              {
                label: '取消',
                onClick: () => modal.destroy()
              }
            ]
          });

          modal.afterClose.subscribe(result => {
            if (result) {
              this.showToast('配方检查单已保存', 'success');
            }
          });
        } else {
          this.showToast('获取配方详情失败：' + (response.message || '未知错误'), 'error');
        }
      },
      error: (error) => {
        this.showToast('获取配方详情失败：' + ((error as Error).message || '未知错误'), 'error');
      }
    });
  }

  // 打开工艺参数设置弹框
  private openProcessParamsModal(formulaData: any, checkResult: any): void {
    const modal = this.modalService.create({
      nzTitle: `工艺参数设置 ${formulaData.formulaCode || formulaData.formulaName || ''}(${formulaData.formulaVersion || ''}) 重量：${checkResult.totalProduction || ''}`,
      nzContent: ProcessParamsModalComponent,
      nzWidth: '95vw',
      nzStyle: { top: '3vh', height: '90vh' },
      nzBodyStyle: { padding: '16px', height: 'calc(90vh - 55px)' },
      nzData: {
        formulaData,
        checkResult,
        maxParticleSize: checkResult.maxParticleSize
      },
      nzFooter: [
        {
          label: '确认下单',
          type: 'primary',
          loading: () => modal.getContentComponent()?.isSubmitting || false,
          disabled: () => modal.getContentComponent()?.isSubmitting || false,
          onClick: (instance: any) => {
            instance.save();
            return false;
          }
        },
        {
          label: '上一步',
          disabled: () => modal.getContentComponent()?.isSubmitting || false,
          onClick: () => {
            modal.destroy();
            const node = {
              id: formulaData.id,
              data: formulaData
            };
            this.openCheckOrderModal(node, checkResult);
          }
        }
      ]
    });

    modal.afterClose.subscribe(result => {
      if (result) {
        // 下单成功后锁定配方
        this.formulaApi.lockFormula(formulaData.id).subscribe({
          next: (lockResult) => {
            if (lockResult && lockResult.code === 200) {
              this.showToast('工艺参数已保存，下单成功', 'success');
            } else {
              this.showToast('下单成功，但锁定配方失败：' + (lockResult?.message || ''), 'warning');
            }
            this.loadData(); // 刷新树形数据
          },
          error: () => {
            this.showToast('下单成功，但锁定配方失败', 'warning');
            this.loadData(); // 刷新树形数据
          }
        });
      }
    });
  }

  // 从树形结构中删除节点
  private removeNodeFromTree(node: any): void {
    const removeFromArray = (arr: any[], targetId: any): boolean => {
      for (let i = 0; i < arr.length; i++) {
        if (arr[i].id === targetId) {
          arr.splice(i, 1);
          return true;
        }
        if (arr[i].children && removeFromArray(arr[i].children, targetId)) {
          return true;
        }
      }
      return false;
    };
    removeFromArray(this.treeData, node.id);
    this.cdr.markForCheck();
  }

  // 检查 luckysheet 是否已加载
  private checkLuckysheetLoaded(): Promise<void> {
    return new Promise((resolve, reject) => {
      // 如果 luckysheet 已经加载，直接 resolve
      if (typeof luckysheet !== 'undefined' && luckysheet && typeof luckysheet.create === 'function') {
        resolve();
        return;
      }

      // 否则等待加载
      let attempts = 0;
      const maxAttempts = 50; // 最多等待5秒（50 * 100ms）
      const checkInterval = setInterval(() => {
        attempts++;
        if (typeof luckysheet !== 'undefined' && luckysheet && typeof luckysheet.create === 'function') {
          clearInterval(checkInterval);
          resolve();
        } else if (attempts >= maxAttempts) {
          clearInterval(checkInterval);
          reject(new Error('Luckysheet 加载超时'));
        }
      }, 100);
    });
  }

  // 初始化 Luckysheet（页面加载时调用，使用空数据或配方数据）
  private async initLuckysheet(formula: any): Promise<void> {
    try {
      // 等待 luckysheet 加载完成
      await this.checkLuckysheetLoaded();
    } catch (error) {
      return;
    }

    // 等待 DOM 更新
    setTimeout(() => {
      if (!this.luckysheetContainer || !this.luckysheetContainer.nativeElement) {
        return;
      }

      // 如果已经初始化过，直接更新数据
      if (this.luckysheetInstance) {
        if (formula) {
          this.updateLuckysheetData(formula);
        }
        return;
      }

      // 将配方数据转换为 Luckysheet 数据格式（如果 formula 为 null，使用空数据）
      const luckysheetData = formula ? this.convertFormulaToLuckysheetData(formula) : this.getEmptyLuckysheetData();

      // 初始化 Luckysheet
      try {
        if (typeof luckysheet !== 'undefined' && luckysheet && typeof luckysheet.create === 'function') {
          luckysheet.create({
            container: 'luckysheet',
            lang: 'zh',
            allowCopy: true,
            allowEdit: true,
            allowDelete: true,
            showtoolbar: true,
            showinfobar: false,
            showsheetbar: true,
            showstatisticBar: true,
            enableAddRow: true,
            enableAddCol: false,  // 禁用手动添加列，由程序控制
            enableAddBackTop: true,
            row: this.luckysheetInitialRow,  // 设置初始行数
            column: this.luckysheetInitialColumn,  // 设置初始列数
            data: luckysheetData,
            hook: {
              'updated': () => {
                // 数据更新回调
                this.onSheetUpdated();
              },
              'cellUpdated': (r: number, c: number, oldValue: any, newValue: any, _isRefresh: boolean) => {
                // 单元格更新回调
                this.onCellChanged(r, c, oldValue, newValue);
                // 材料编码列（第0列）更新后，自动补全材料信息
                if (c === 0 && r > 0) {
                  this.autoFillMaterialInfo(r, newValue);
                }
              },
              'cellEditBefore': (r: number, c: number) => {
                // 材料编码列（第0列）开始编辑时，显示联想补全
                if (c === 0 && r > 0) {
                  this.currentEditCell = { row: r, col: c };
                  this.showMaterialAutocomplete(r, c);
                } else {
                  this.hideMaterialAutocomplete();
                }
              },
              'cellEditAfter': (r: number, c: number, oldValue: any, newValue: any) => {
                // 编辑后回调
                this.onCellChanged(r, c, oldValue, newValue);
                // 隐藏联想补全
                this.hideMaterialAutocomplete();
              }
            }
          });

          this.luckysheetInstance = true;

          // 设置单元格编辑监听器（因为 hook 可能不生效）
          this.setupCellEditListener();

          // 重置汇总行索引
          this.summaryRowIndices = {
            remark: -1,
            total: -1,
            filler: -1,
            eoh: -1,
            cr: -1,
            cost: -1,
            wax: -1,
            liquidTotal: -1
          };
        }
      } catch {
        // 初始化失败，静默处理
      }
    }, 100);
  }

  // 更新 Luckysheet 数据（不重新创建实例）
  private updateLuckysheetData(formula: any): void {
    if (!this.luckysheetInstance) {
      // 如果还没有初始化，先初始化
      this.initLuckysheet(formula);
      return;
    }

    try {
      // 由于 luckysheet 没有直接的更新数据方法，需要销毁后重新创建
      // 但这样会保持表格的连续性
      if (typeof luckysheet !== 'undefined' && luckysheet && typeof luckysheet.destroy === 'function') {
        luckysheet.destroy();
        this.luckysheetInstance = null;
        this.initLuckysheet(formula);
      }
    } catch {
      // 如果更新失败，重新创建
      try {
        if (typeof luckysheet !== 'undefined' && luckysheet && typeof luckysheet.destroy === 'function') {
          luckysheet.destroy();
        }
      } catch {
        // 销毁失败，静默处理
      }
      this.luckysheetInstance = null;
      this.initLuckysheet(formula);
    }
  }

  // 获取空的 Luckysheet 数据（用于初始化，修改为固定表头结构）
  private getEmptyLuckysheetData(): any[] {
    // 构建固定表头：原材料代码、原材料名称、当量、原材料价格
    const headers = ['原材料代码', '原材料名称', '当量', '原材料价格'];

    // 构建单元格数据（只有表头）
    const celldata: any[] = [];

    // 添加表头
    headers.forEach((header, colIndex) => {
      celldata.push({
        r: 0,
        c: colIndex,
        v: {
          v: header,
          ct: { fa: 'General', t: 'g' },
          m: header,
          bg: null,
          bl: 0,
          it: 0,
          fs: 12,
          fc: 'rgb(51, 51, 51)',
          ht: 1,
          vt: 1,
          mc: { r: 0, c: colIndex, rs: 1, cs: 1 }
        }
      });
    });

    // 设置列宽度
    const columnlen: { [key: number]: number } = {
      0: 120,  // 原材料代码
      1: 120,  // 原材料名称
      2: 80,   // 当量
      3: 100    // 原材料价格
    };

    return [
      {
        'name': 'Sheet1',
        'index': 0,
        'order': 0,
        'status': 1,
        'celldata': celldata,
        'config': {
          'columnlen': columnlen
        },
        'scrollLeft': 0,
        'scrollTop': 0,
        'luckysheet_select_save': [],
        'calc chain': {},
        'isPivotTable': false,
        'pivotTable': {},
        'filter_select': {},
        'filter': null,
        'luckysheet_conditionformat_save': [],
        'frozen': {},
        'chart': [],
        'zoomRatio': 1,
        'image': [],
        'showGridLines': 1,
        'dataVerification': {}
      }
    ];
  }

  // 将配方数据转换为 Luckysheet 数据格式
  private convertFormulaToLuckysheetData(formula: any): any[] {
    // 构建表头
    const headers = ['原材料代码', '原材料名称', '当量', '原材料价格', '配比'];

    // 构建单元格数据
    const celldata: any[] = [];

    // 添加表头
    headers.forEach((header, colIndex) => {
      celldata.push({
        r: 0,
        c: colIndex,
        v: {
          v: header,
          ct: { fa: 'General', t: 'g' },
          m: header,
          bg: null,
          bl: 0,
          it: 0,
          fs: 12,
          fc: 'rgb(51, 51, 51)',
          ht: 1,
          vt: 1,
          mc: { r: 0, c: colIndex, rs: 1, cs: 1 }
        }
      });
    });

    // 添加数据行
    if (formula.proportions && Array.isArray(formula.proportions)) {
      // 过滤掉无效的材料数据
      const validProportions = formula.proportions.filter((p: any) => {
        return p.materialCode || p.materialName;
      });

      if (validProportions.length === 0 && formula.proportions.length > 0) {
        console.warn(`配方 ${formula.formulaName} (ID: ${formula.id}) 的材料数据不完整，已跳过显示`);
      }

      validProportions.forEach((proportion: any, rowIndex: number) => {
        const row = rowIndex + 1;
        const materialCode = proportion.materialCode || '';
        const materialName = proportion.materialName || '';

        // 从材料缓存中获取当量和价格（优先使用缓存数据，确保与计算逻辑一致）
        const cachedMaterial = materialCode ? this.getMaterialByCode(materialCode) : null;
        const equivalent = cachedMaterial?.epoxyEquivalent || proportion.equivalent || 0;
        const price = cachedMaterial?.cost || proportion.price || 0;
        const ratio = proportion.ratio || 0;

        // 材料型号
        celldata.push({
          r: row,
          c: 0,
          v: {
            v: materialCode,
            ct: { fa: 'General', t: 'g' },
            m: materialCode,
            bg: null,
            bl: 0,
            it: 0,
            fs: 12,
            fc: 'rgb(51, 51, 51)',
            ht: 1,
            vt: 1
          }
        });

        // 材料名称
        celldata.push({
          r: row,
          c: 1,
          v: {
            v: materialName,
            ct: { fa: 'General', t: 'g' },
            m: materialName,
            bg: null,
            bl: 0,
            it: 0,
            fs: 12,
            fc: 'rgb(51, 51, 51)',
            ht: 1,
            vt: 1
          }
        });

        // 当量
        celldata.push({
          r: row,
          c: 2,
          v: {
            v: equivalent,
            ct: { fa: 'General', t: 'n' },
            m: equivalent.toString(),
            bg: null,
            bl: 0,
            it: 0,
            fs: 12,
            fc: 'rgb(51, 51, 51)',
            ht: 1,
            vt: 1
          }
        });

        // 价格
        celldata.push({
          r: row,
          c: 3,
          v: {
            v: price,
            ct: { fa: 'General', t: 'n' },
            m: price.toString(),
            bg: null,
            bl: 0,
            it: 0,
            fs: 12,
            fc: 'rgb(51, 51, 51)',
            ht: 1,
            vt: 1
          }
        });

        // 配比
        celldata.push({
          r: row,
          c: 4,
          v: {
            v: ratio,
            ct: { fa: 'General', t: 'n' },
            m: ratio.toString(),
            bg: null,
            bl: 0,
            it: 0,
            fs: 12,
            fc: 'rgb(51, 51, 51)',
            ht: 1,
            vt: 1
          }
        });
      });
    }

    // 设置列宽度
    const columnlen: { [key: number]: number } = {
      0: 120,  // 原材料代码
      1: 120,  // 原材料名称
      2: 80,   // 当量
      3: 100,   // 原材料价格
      4: 80    // 配比
    };

    return [
      {
        'name': 'Sheet1',
        'index': 0,
        'order': 0,
        'status': 1,
        'celldata': celldata,
        'config': {
          'columnlen': columnlen
        },
        'scrollLeft': 0,
        'scrollTop': 0,
        'luckysheet_select_save': [],
        'calc chain': {},
        'isPivotTable': false,
        'pivotTable': {},
        'filter_select': {},
        'filter': null,
        'luckysheet_conditionformat_save': [],
        'frozen': {},
        'chart': [],
        'zoomRatio': 1,
        'image': [],
        'showGridLines': 1,
        'dataVerification': {}
      }
    ];
  }

  // 递归查找配方节点
  private findFormulaNodeRecursive(nodes: any[], formulaId: string): any {
    for (const node of nodes) {
      if (node.type === 'formula' && node.id === formulaId) {
        return node;
      }
      if (node.children && node.children.length > 0) {
        const found = this.findFormulaNodeRecursive(node.children, formulaId);
        if (found) return found;
      }
    }
    return null;
  }

  // 根据ID查找配方节点（支持三层结构）
  private findFormulaNodeById(formulaId: string): any {
    for (const node of this.treeData) {
      if (node.type === 'user' && node.children) {
        // 用户节点：递归查找其子节点（配方型号->配方版本）
        const found = this.findFormulaNodeRecursive(node.children, formulaId);
        if (found) return found;
      } else if (node.type === 'model' && node.children) {
        // 配方型号节点：递归查找其子节点（配方版本）
        const found = this.findFormulaNodeRecursive(node.children, formulaId);
        if (found) return found;
      } else if (node.type === 'formula') {
        // 配方节点：直接查找
        const found = this.findFormulaNodeRecursive([node], formulaId);
        if (found) return found;
      }
    }
    return null;
  }

  // 添加配方数据到表格
  private async addFormulaToSheet(formulaId: string): Promise<void> {
    const prevSuppress = this.suppressSheetUpdated;
    this.suppressSheetUpdated = true;
    try {
      if (this.sheetUpdatedDebounceTimer) {
        clearTimeout(this.sheetUpdatedDebounceTimer);
        this.sheetUpdatedDebounceTimer = null;
      }

      // 入口同步修复：若此前标题行被右键清除内容，A1-D1 残留空对象会导致后续
      // currentColCount 计算偏移及新材料行错位。防抖 200ms 尚未触发时同步执行一次
      // 标题行自愈与汇总行索引校准，保证新列插入时表格结构完整。
      this.ensureHeaderRowExists();
      this.syncSummaryRowIndicesFromSheet();

      // 检查配方是否已经添加
      if (this.selectedFormulas.has(formulaId)) {
        return;
      }

      // 1. 确保Luckysheet已初始化
      if (!this.luckysheetInstance) {
        await this.initLuckysheet(null);
        // 注意：getEmptyLuckysheetData()已经包含了表头数据，不需要再调用initTableHeader()
      }

      // 2. 请求后端获取配方数据
      const formulaData = await this.fetchFormulaData(formulaId);

      // 如果配方不存在，尝试从树节点获取基本信息
      if (!formulaData) {
        // 尝试从树节点获取配方信息
        const formulaNode = this.findFormulaNodeById(formulaId);
        if (!formulaNode) {
          this.message.warning('无法获取配方信息');
          return;
        }
        // 使用树节点中的基本信息
        const nodeData = formulaNode.data || {};
        const formulaVersionFallback = formulaNode.name || nodeData.formulaVersion || `配方${formulaId}`;

        // 确保表格已初始化后插入空列
        const sheetFallback = luckysheet.getSheet(0);
        if (!sheetFallback) {
          this.message.error('表格未准备好，请稍后重试');
          return;
        }

        let currentColCountFallback = 4;
        if (sheetFallback.data && sheetFallback.data[0]) {
          for (let i = sheetFallback.data[0].length - 1; i >= 0; i--) {
            if (sheetFallback.data[0][i]) {
              currentColCountFallback = i + 1;
              break;
            }
          }
        }
        const newColIndexFallback = currentColCountFallback;

        luckysheet.insertColumn(newColIndexFallback, 1, { sheetId: 0 });
        luckysheet.setCellValue(0, newColIndexFallback, formulaVersionFallback, null, { sheetId: 0 });

        this.formulaColumnMap.set(formulaId, newColIndexFallback);
        this.selectedFormulas.add(formulaId);
        this.materialIdMap.set(formulaId, new Map());

        luckysheet.refresh();
        return;
      }

      // 即使没有材料数据，也添加配方列（只有表头）
      const hasMaterials = formulaData.materials && formulaData.materials.length > 0;

      // 3. 获取当前列索引（新列插入位置，从第4列开始，第0-3列是固定列）
      const sheet = luckysheet.getSheet(0);
      if (!sheet) {
        this.message.error('表格未准备好，请稍后重试');
        return;
      }

      // 获取当前列数，确保至少有4列（固定列）
      let currentColCount = 4;
      if (sheet.data && sheet.data[0]) {
        // 计算实际列数（找到最后一列有数据的列）
        // 防御性：使用 getCellValue 读取真实值，避免「清除内容」后残留的
        // { ct: {...} } 空对象被 truthy 判断误判为有值列。
        for (let i = sheet.data[0].length - 1; i >= 0; i--) {
          const v = this.getCellValue(sheet.data, 0, i);
          if (v !== null && v !== undefined && String(v).trim() !== '') {
            currentColCount = i + 1;
            break;
          }
        }
      }
      const newColIndex = currentColCount; // 新列插入位置

      // 4. 插入新列
      luckysheet.insertColumn(newColIndex, 1, { sheetId: 0 });

      // 5. 设置列头（配方版本号，在第0行）
      const formulaVersionValue = formulaData.formulaVersion || formulaData.formulaCode || `配方${formulaId}`;
      luckysheet.setCellValue(0, newColIndex, formulaVersionValue, null, { sheetId: 0 });

      // 6. 填充数据：每个材料占1行（如果有材料数据）
      const materials = hasMaterials ? formulaData.materials : [];

      for (const material of materials) {
        if (!material.materialCode) {
          continue; // 跳过没有材料编码的材料
        }

        // 检查该材料是否已存在于表格中（通过材料编码匹配）
        let existingRowIndex = this.findMaterialRowIndex(material.materialCode);

        if (existingRowIndex === -1) {
          // 如果材料不存在，添加新行（从标题下一行开始）
          existingRowIndex = await this.addNewMaterialRow(material);
        }

        if (existingRowIndex > 0) {
          // 填充配方列的数据（只显示该材料在该配方中的配比值）
          // 如果材料已存在，配比放在相同行；如果不存在，已在新行中填充
          luckysheet.setCellValue(existingRowIndex, newColIndex, material.proportion || 0, null, { sheetId: 0 });
        }
      }

      // 7. 记录配方ID到列索引的映射
      this.formulaColumnMap.set(formulaId, newColIndex);
      this.selectedFormulas.add(formulaId);

      // 8. 保存材料ID和配比ID的映射（用于更新时使用）
      const materialMap = new Map<string, { materialId: string; proportionId?: string }>();
      if (hasMaterials) {
        materials.forEach((material: any) => {
          if (material.materialCode) {
            materialMap.set(material.materialCode, {
              materialId: material.materialId,
              proportionId: material.id  // 配比记录ID
            });
          }
        });
      }
      this.materialIdMap.set(formulaId, materialMap);

      // 9. 刷新表格
      luckysheet.refresh();

      // 10. 更新汇总行（不立即计算，等待保存时计算）
      // 注意：添加配方列时只创建汇总行，不计算值，值在保存时通过后端接口计算
      this.ensureSummaryRowsExist();

      // 11. 回显备注行数据
      if (formulaData.formulaRemark && this.summaryRowIndices.remark >= 0) {
        luckysheet.setCellValue(
          this.summaryRowIndices.remark, newColIndex,
          formulaData.formulaRemark, null, { sheetId: 0 }
        );
      }
    } catch (error) {
      this.message.error('添加配方数据失败：' + (error as Error).message);
    } finally {
      setTimeout(() => {
        this.suppressSheetUpdated = prevSuppress;
      }, 0);
      this.scheduleFullSummaryRecalc();
    }
  }

  // 从表格中删除配方数据
  private removeFormulaFromSheet(formulaId: number): Promise<void> {
    const prevSuppress = this.suppressSheetUpdated;
    this.suppressSheetUpdated = true;
    try {
      if (this.sheetUpdatedDebounceTimer) {
        clearTimeout(this.sheetUpdatedDebounceTimer);
        this.sheetUpdatedDebounceTimer = null;
      }

      // 检查是否已选中
      if (!this.selectedFormulas.has(formulaId)) {
        return;
      }

      // 检查 luckysheet 是否已初始化
      if (!this.isLuckysheetReady()) {
        // 如果表格未初始化，直接清除状态即可
        this.formulaColumnMap.delete(formulaId);
        this.selectedFormulas.delete(formulaId);
        this.materialIdMap.delete(formulaId);
        return;
      }

      // 获取列索引（在删除之前保存）
      const colIndex = this.formulaColumnMap.get(formulaId);

      if (colIndex === undefined) {
        // 如果找不到列索引，直接清除状态
        this.selectedFormulas.delete(formulaId);
        this.materialIdMap.delete(formulaId);
        return;
      }

      if (colIndex < 4) {
        // 确保不删除固定列（第0-3列）
        this.message.warning('不能删除固定列');
        this.formulaColumnMap.delete(formulaId);
        this.selectedFormulas.delete(formulaId);
        this.materialIdMap.delete(formulaId);
        return;
      }

      // 获取 sheet 确保存在
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        // 即使表格未准备好，也清除状态
        this.formulaColumnMap.delete(formulaId);
        this.selectedFormulas.delete(formulaId);
        this.materialIdMap.delete(formulaId);
        return;
      }

      // 保存要删除的列索引
      const deletedColIndex = colIndex;

      // 注意：不再单独清除汇总行数据，因为删除列操作会自动移除该列所有数据
      // 之前的 setCellValue 调用会导致 luckysheet 内部异步错误

      // 方法1：尝试使用 luckysheet.deleteColumn API（最直接的方法）
      let deleteSuccess = false;

      // 先记录删除前的列数
      const sheetBefore = luckysheet.getSheet(0);
      let colCountBefore = 0;
      if (sheetBefore && sheetBefore.data && sheetBefore.data[0]) {
        colCountBefore = sheetBefore.data[0].length;
      }

      try {
        if (typeof luckysheet.deleteColumn === 'function') {
          // 尝试多种调用方式
          // 方式1：带 sheetId 参数
          try {
            luckysheet.deleteColumn(deletedColIndex, 1, { sheetId: 0 });
          } catch {
            // 方式2：不带参数对象
            try {
              luckysheet.deleteColumn(deletedColIndex, 1);
            } catch {
              // 方式3：只传列索引
              luckysheet.deleteColumn(deletedColIndex);
            }
          }

          // 验证列是否真的被删除了
          const sheetAfter = luckysheet.getSheet(0);
          if (sheetAfter && sheetAfter.data && sheetAfter.data[0]) {
            const colCountAfter = sheetAfter.data[0].length;

            // 如果列数没有减少，说明 API 没有生效
            deleteSuccess = colCountAfter < colCountBefore;
          } else {
            deleteSuccess = false;
          }
        }
      } catch {
        deleteSuccess = false;
      }

      // 方法2：如果 API 不存在或调用失败，直接操作数据
      if (!deleteSuccess) {
        try {
          // 直接操作 sheet.data 删除列
          if (sheet.data && Array.isArray(sheet.data)) {
            sheet.data.forEach((row: any) => {
              if (row && Array.isArray(row) && row.length > deletedColIndex) {
                row.splice(deletedColIndex, 1);
              }
            });
          }

          // 删除 celldata 中对应列的数据
          if (sheet.celldata && Array.isArray(sheet.celldata)) {
            // 过滤掉要删除的列
            sheet.celldata = sheet.celldata.filter((cell: any) => {
              return cell.c !== deletedColIndex;
            });

            // 更新后续列的列索引
            sheet.celldata.forEach((cell: any) => {
              if (cell.c > deletedColIndex) {
                cell.c = cell.c - 1;
                // 更新合并单元格的列索引
                if (cell.v && cell.v.mc) {
                  cell.v.mc.c = cell.v.mc.c - 1;
                }
              }
            });
          }

          // 标记数据已修改，需要刷新
          // 清除所有可见数据缓存，强制重新计算
          if (sheet.visibledatarow) {
            delete sheet.visibledatarow;
          }
          if (sheet.visibledatacolumn) {
            delete sheet.visibledatacolumn;
          }
          // 清除其他可能的缓存
          if (sheet.luckysheet_select_save) {
            sheet.luckysheet_select_save = [];
          }
          if (sheet.luckysheet_selection_range) {
            sheet.luckysheet_selection_range = [];
          }

        } catch (dataError) {
          this.message.error('删除列数据失败：' + ((dataError as Error).message || '未知错误'));
        }
      }

      // 删除列后，检查并移除没有配比值的原材料行
      this.removeEmptyMaterialRows(deletedColIndex);

      // 立即更新后续列的映射关系（在删除之后）
      this.formulaColumnMap.forEach((colIdx, fid) => {
        if (colIdx > deletedColIndex) {
          this.formulaColumnMap.set(fid, colIdx - 1);
        }
      });

      // 移除映射和选中状态（在删除列之后）
      this.formulaColumnMap.delete(formulaId);
      this.selectedFormulas.delete(formulaId);
      this.materialIdMap.delete(formulaId);

      // 强制刷新表格（避免使用 setSheetActive，因为它会触发警告）
      const refreshTable = () => {
        try {
          // 获取当前 sheet，确保数据已更新
          const currentSheet = luckysheet.getSheet(0);
          if (currentSheet) {
            // 清除所有缓存，强制重新渲染
            if (currentSheet.visibledatarow) {
              delete currentSheet.visibledatarow;
            }
            if (currentSheet.visibledatacolumn) {
              delete currentSheet.visibledatacolumn;
            }
          }

          // 使用 refresh API 刷新视图
          if (typeof luckysheet.refresh === 'function') {
            luckysheet.refresh();
          }

          // 如果需要重新计算，使用 recalculate
          if (typeof luckysheet.recalculate === 'function') {
            luckysheet.recalculate();
          }
        } catch (refreshError) {
          // 刷新失败，静默处理
        }
        this.cdr.markForCheck();
      };

      // 立即刷新一次
      refreshTable();
    } catch (error) {
      // 即使出错，也清除状态
      this.formulaColumnMap.delete(formulaId);
      this.selectedFormulas.delete(formulaId);
      this.materialIdMap.delete(formulaId);
      this.message.error('删除配方数据失败：' + ((error as Error).message || '未知错误'));
      this.cdr.markForCheck();
    } finally {
      setTimeout(() => {
        this.suppressSheetUpdated = prevSuppress;
      }, 0);
      this.scheduleFullSummaryRecalc();
    }
  }

// 查找材料所在的行索引（辅助方法）
  private findMaterialRowIndex(materialCode: string): number {
    if (!materialCode) {
      return -1;
    }

    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        return -1;
      }

      // 从第1行开始查找（第0行是表头）
      for (let rowIndex = 1; rowIndex < sheet.data.length; rowIndex++) {
        const row = sheet.data[rowIndex];
        if (row && row[0]) {
          // 获取单元格值，可能是对象或直接值
          let cellValue: any = null;
          if (row[0].v !== undefined) {
            cellValue = row[0].v;
          } else if (row[0].m !== undefined) {
            cellValue = row[0].m;
          } else if (typeof row[0] === 'string' || typeof row[0] === 'number') {
            cellValue = row[0];
          }

          if (cellValue && String(cellValue).trim() === materialCode.trim()) {
            return rowIndex;
          }
        }
      }
    } catch {
      // 查找失败，静默处理
    }

    return -1;
  }

/**
   * 查找最后一个材料行的索引（排除汇总行）
   * @returns 最后一个材料行的行索引，如果没有材料行则返回0（表头行）
   */
  private findLastMaterialRow(): number {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        return 0;
      }

      let lastRowIndex = 0; // 默认返回表头行索引

      // 从第1行开始查找（第0行是表头）
      for (let rowIndex = 1; rowIndex < sheet.data.length; rowIndex++) {
        const row = sheet.data[rowIndex];
        if (!row) {
          continue;
        }

        // 检查第0列（材料编码）是否有值
        const cellValue0 = this.getCellValue(sheet.data, rowIndex, 0);

        // 如果是汇总行标识，跳过（使用isSummaryRow方法判断所有8个汇总行，含备注行）
        if (this.isSummaryRow(cellValue0)) {
          continue;
        }

        // 如果第0列有值，则认为是有材料的行
        if (cellValue0 && String(cellValue0).trim() !== '') {
          lastRowIndex = rowIndex;
        }
      }

      return lastRowIndex;
    } catch {
      return 0;
    }
  }

/**
   * 确保汇总行存在，如果不存在则创建
   * 汇总行动态跟随材料行，与最后材料行之间永远只空一行
   */
  private ensureSummaryRowsExist(): void {
    try {
      if (!this.isLuckysheetReady()) {
        return;
      }

      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        return;
      }

      if (sheet.data.length < SUMMARY_ROW_COUNT + 1) {
        const toInsert = SUMMARY_ROW_COUNT + 1 - sheet.data.length;
        for (let i = 0; i < toInsert; i++) {
          luckysheet.insertRow(sheet.data.length, 1, { sheetId: 0 });
        }
      }

      const maxCol = sheet.data[0]?.length || 0;

      const lastMaterialRow = this.findLastMaterialRow();
      // 汇总行起始位置 = 最后材料行 + 2（中间空1行）
      const targetSummaryStart = Math.max(
        lastMaterialRow + 2,
        2  // 至少在第2行之后（第0行表头，第1行起为数据行）
      );

      // 快速路径：检查汇总行是否已在正确位置
      const summaryKeys = Object.keys(SUMMARY_ROW_LABELS) as Array<keyof typeof SUMMARY_ROW_LABELS>;
      let matched = true;
      for (let i = 0; i < summaryKeys.length; i++) {
        const rowIndex = targetSummaryStart + i;
        if (rowIndex >= sheet.data.length) {
          matched = false;
          break;
        }
        const expectedLabel = String(SUMMARY_ROW_LABELS[summaryKeys[i]]).trim();
        const actualLabel = this.getCellValue(sheet.data, rowIndex, 0);
        if (String(actualLabel || '').trim() !== expectedLabel) {
          matched = false;
          break;
        }
      }

      if (matched) {
        summaryKeys.forEach((key, index) => {
          this.summaryRowIndices[key as keyof SummaryRowIndices] = targetSummaryStart + index;
        });
        return;
      }

      // 0. 备份现有汇总值（避免在重建汇总行时丢失）
      const cachedSummaryValues = this.snapshotSummaryValues(sheet, maxCol);

      // 1. 先清除所有现有的汇总行标识（防止重复）
      this.clearAllSummaryLabels();

      // 2. 确保表格有足够行数
      const requiredRows = targetSummaryStart + SUMMARY_ROW_COUNT;
      const currentRows = sheet.data.length;
      if (currentRows < requiredRows) {
        for (let i = 0; i < requiredRows - currentRows; i++) {
          luckysheet.insertRow(currentRows + i, 1, { sheetId: 0 });
        }
      }

      // 3. 在目标位置创建汇总行
      this.clearRowRange(targetSummaryStart, SUMMARY_ROW_COUNT, maxCol);
      this.createSummaryRows(targetSummaryStart);
      this.restoreSummaryValues(cachedSummaryValues, maxCol);
    } catch (error) {
      console.error('创建汇总行失败:', error);
    }
  }

private snapshotSummaryValues(sheet: any, maxCol: number): Record<string, any[]> {
    const values: Record<string, any[]> = {};
    try {
      if (!sheet || !sheet.data) return values;
      const labelToKey = new Map<string, keyof SummaryRowIndices>();
      (Object.keys(SUMMARY_ROW_LABELS) as Array<keyof typeof SUMMARY_ROW_LABELS>).forEach((key) => {
        labelToKey.set(String(SUMMARY_ROW_LABELS[key]).trim(), key as keyof SummaryRowIndices);
      });

      for (let rowIndex = 1; rowIndex < sheet.data.length; rowIndex++) {
        const label = this.getCellValue(sheet.data, rowIndex, 0);
        if (!label) continue;
        const key = labelToKey.get(String(label).trim());
        if (!key) continue;

        const rowValues: any[] = [];
        for (let colIndex = 1; colIndex < maxCol; colIndex++) {
          rowValues[colIndex] = this.getCellValue(sheet.data, rowIndex, colIndex);
        }
        values[String(key)] = rowValues;
      }
    } catch {
      return values;
    }
    return values;
  }

private restoreSummaryValues(values: Record<string, any[]>, maxCol: number): void {
    try {
      if (!this.isLuckysheetReady()) return;
      const summaryKeys = Object.keys(this.summaryRowIndices) as Array<keyof SummaryRowIndices>;
      summaryKeys.forEach((key) => {
        const rowIndex = this.summaryRowIndices[key];
        if (rowIndex < 0) return;
        const rowValues = values[String(key)];
        if (!rowValues) return;

        for (let colIndex = 1; colIndex < maxCol; colIndex++) {
          if (rowValues[colIndex] === undefined) continue;
          this.setCellValueSafe(rowIndex, colIndex, rowValues[colIndex]);
        }
      });
    } catch {
      // 静默处理
    }
  }

private clearRowRange(startRowIndex: number, rowCount: number, maxCol: number): void {
    try {
      if (!this.isLuckysheetReady()) return;
      if (startRowIndex < 0 || rowCount <= 0) return;
      for (let r = startRowIndex; r < startRowIndex + rowCount; r++) {
        for (let c = 0; c < maxCol; c++) {
          luckysheet.setCellValue(r, c, '', null, { sheetId: 0 });
        }
      }
    } catch {
      // 静默处理
    }
  }

/**
   * 在指定位置创建汇总行（含备注行共8行）
   */
  private createSummaryRows(startRowIndex: number): void {
    const summaryLabels = Object.keys(SUMMARY_ROW_LABELS) as Array<keyof typeof SUMMARY_ROW_LABELS>;
    summaryLabels.forEach((key, index) => {
      const rowIndex = startRowIndex + index;
      const label = SUMMARY_ROW_LABELS[key];

      // 设置汇总行标识
      luckysheet.setCellValue(rowIndex, 0, label, null, { sheetId: 0 });

      // 更新索引映射
      this.summaryRowIndices[key] = rowIndex;
    });

    // 设置所有汇总行样式
    summaryLabels.forEach(key => {
      this.setSummaryRowStyle(this.summaryRowIndices[key]);
    });
  }

/**
   * 清除所有现有的汇总行标识
   * 遍历整个表格，将所有汇总行标识清除
   */
  private clearAllSummaryLabels(): void {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) return;

      const summaryLabels = Object.values(SUMMARY_ROW_LABELS);
      const maxCol = sheet.data[0]?.length || 0;

      // 遍历所有行，清除汇总行标识
      for (let rowIndex = 1; rowIndex < sheet.data.length; rowIndex++) {
        const cellValue = this.getCellValue(sheet.data, rowIndex, 0);
        if (cellValue && summaryLabels.includes(cellValue as any)) {
          // 清理整行（包含统计数值），后续会重新创建汇总行
          for (let colIndex = 0; colIndex < maxCol; colIndex++) {
            luckysheet.setCellValue(rowIndex, colIndex, '', null, { sheetId: 0 });
          }
        }
      }
    } catch {
      // 静默处理
    }
  }

/**
   * 设置汇总行样式（背景色区分）
   */
  private setSummaryRowStyle(rowIndex: number): void {
    try {
      if (!this.isLuckysheetReady() || rowIndex < 0) {
        return;
      }

      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data || !sheet.data[rowIndex]) {
        return;
      }

      // 获取当前列数
      const maxCol = sheet.data[0]?.length || 0;

      // 为汇总行的所有列设置背景色（浅灰色 #f5f5f5）
      for (let colIndex = 0; colIndex < maxCol; colIndex++) {
        const cell = sheet.data[rowIndex][colIndex];
        if (cell && cell.v) {
          // 如果单元格已存在，更新样式
          if (!cell.v.bg) {
            cell.v.bg = '#f5f5f5';
          }
        }
      }
    } catch {
      // 设置样式失败，静默处理
    }
  }

/**
   * 前端计算并更新汇总行数据
   * @param formulaIds 配方ID数组（可选，如果不传则更新所有已选配方）
   */
  private async updateSummaryRows(formulaIds?: number[]): Promise<void> {
    try {
      if (!this.isLuckysheetReady()) {
        return;
      }

      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        return;
      }

      // 确保材料数据已加载
      if (!this.materialsLoaded) {
        await this.loadAllMaterials();
      }

      // 确保汇总行存在
      this.ensureSummaryRowsExist();

      // 如果没有配方列，清除汇总行数据
      if (this.formulaColumnMap.size === 0) {
        this.clearSummaryRows();
        return;
      }

      // 确定要更新的配方ID列表
      const targetFormulaIds = formulaIds || Array.from(this.formulaColumnMap.keys());

      if (targetFormulaIds.length === 0) {
        return;
      }

      // ⭐ 优化：并行预加载所有中间体数据，避免在计算过程中串行请求
      await this.preloadIntermediateMaterials(sheet);

      // 遍历每个配方列，计算7个公式值
      for (const formulaId of targetFormulaIds) {
        const colIndex = this.formulaColumnMap.get(formulaId);
        if (colIndex === undefined) continue;

        // 计算7个公式值
        const total = this.calculateTotal(colIndex);
        const filler = await this.calculateFiller(colIndex);
        const eoh = await this.calculateEOH(colIndex);
        const cr = await this.calculateCR(colIndex);
        const cost = await this.calculateCost(colIndex);
        const wax = await this.calculateWax(colIndex);
        const liquidTotal = await this.calculateLiquidTotal(colIndex);

        // 更新汇总行单元格
        this.setCellValueSafe(this.summaryRowIndices.total, colIndex, total.toFixed(2));
        this.setCellValueSafe(this.summaryRowIndices.filler, colIndex, filler.toFixed(2));
        this.setCellValueSafe(this.summaryRowIndices.eoh, colIndex, eoh.toFixed(5));
        this.setCellValueSafe(this.summaryRowIndices.cr, colIndex, cr.toFixed(4));
        this.setCellValueSafe(this.summaryRowIndices.cost, colIndex, cost.toFixed(2));
        this.setCellValueSafe(this.summaryRowIndices.wax, colIndex, wax.toFixed(2));
        this.setCellValueSafe(this.summaryRowIndices.liquidTotal, colIndex, liquidTotal.toFixed(2));
      }

      // 刷新表格
      if (typeof luckysheet.refresh === 'function') {
        luckysheet.refresh();
      }
    } catch (error) {
      console.error('更新汇总行失败:', error);
    }

  }

/**
   * 清除汇总行数据（当没有配方列时）
   */
  private clearSummaryRows(): void {
    try {
      if (!this.isLuckysheetReady()) {
        return;
      }

      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        return;
      }

      const maxCol = sheet.data[0]?.length || 0;
      const summaryKeys = Object.keys(this.summaryRowIndices) as Array<keyof SummaryRowIndices>;

      // 清除所有汇总行数据（保留标识）
      summaryKeys.forEach(key => {
        const rowIndex = this.summaryRowIndices[key];
        if (rowIndex >= 0) {
          for (let colIndex = 1; colIndex < maxCol; colIndex++) {
            luckysheet.setCellValue(rowIndex, colIndex, '', null, { sheetId: 0 });
          }
        }
      });
    } catch {
      // 清除汇总行失败，静默处理
    }
  }

/**
   * 加载所有原材料数据并缓存
   * 在ngOnInit或ngAfterViewInit中调用
   */
  private async loadAllMaterials(): Promise<void> {
    if (this.materialsLoaded) {
      return; // 已加载过，不重复加载
    }

    try {
      const query: MaterialQuery = {
        pageParam: { pageNum: 1, pageSize: 10000 }, // 加载所有材料
        status: 0  // 只加载启用状态的材料
      };

      const response = await firstValueFrom(this.materialApi.listMaterial(query));

      if (response && response.code === 200 && response.data) {
        const materials = response.data as any[];

        // 缓存材料数据
        materials.forEach(material => {
          // 区分原材料和中间体的当量值提取逻辑
          let epoxyEquivalent = 0;
          let phenolicEquivalent = 0;

          if (material.materialType === 2) {
            // 中间体：从extractInfo.propertyList中提取环氧当量和羟基当量
            if (material.extractInfo && material.extractInfo.propertyList && Array.isArray(material.extractInfo.propertyList)) {
              // 查找环氧当量
              const epoxyProp = material.extractInfo.propertyList.find((p: any) =>
                p.propertyName && p.propertyName === '环氧当量'
              );
              if (epoxyProp && epoxyProp.propertyValue && epoxyProp.propertyValue !== 'undefined') {
                epoxyEquivalent = Number(epoxyProp.propertyValue) || 0;
              }

              // 查找羟基当量
              const phenolicProp = material.extractInfo.propertyList.find((p: any) =>
                p.propertyName && p.propertyName === '羟基当量'
              );
              if (phenolicProp && phenolicProp.propertyValue && phenolicProp.propertyValue !== 'undefined') {
                phenolicEquivalent = Number(phenolicProp.propertyValue) || 0;
              }
            }
          } else {
            // 原材料：从材料自身属性中提取当量值
            // 根据文档，原材料应该有固定的当量值
            if (material.materialCode === 'D001-42') {
              epoxyEquivalent = 299;
            } else if (material.materialCode === 'D001-55') {
              epoxyEquivalent = 192;
            } else if (material.materialCode === 'D002-43') {
              phenolicEquivalent = 152;
            } else if (material.materialCode === 'D002-40') {
              phenolicEquivalent = 120;
            }
          }

          const cachedMaterial: CachedMaterial = {
            id: material.id,
            materialCode: material.materialCode || '',
            materialName: material.materialName,
            materialType: material.materialType,
            bh: material.bh,
            categoryId: material.categoryId,
            categoryName: material.categoryName,
            cost: material.cost || 0,
            epoxyEquivalent,
            phenolicEquivalent
          };

          this.materialCache.set(material.id, cachedMaterial);

          // ✅ 修复：使用 materialCode 或 materialName 作为 key
          // 原材料有 materialCode，中间体只有 materialName
          const cacheKey = material.materialCode || material.materialName;
          if (cacheKey) {
            this.materialCodeCache.set(cacheKey, cachedMaterial);
          }
        });

        this.materialsLoaded = true;
        console.log(`已加载 ${materials.length} 个材料到缓存`);
        console.log('原材料数量:', Array.from(this.materialCodeCache.values()).filter(m => m.materialType === 1).length);
        console.log('中间体数量:', Array.from(this.materialCodeCache.values()).filter(m => m.materialType === 2).length);
      }
    } catch (error) {
      console.error('加载材料数据失败:', error);
    }
  }

/**
   * 加载材料分类数据
   */
  private async loadMaterialCategories(): Promise<void> {
    try {
      const response = await firstValueFrom(
        this.formulaApi.listMaterialCategory({ pageParam: { pageNum: 1, pageSize: 100 } })
      );

      if (response && response.code === 200 && response.data) {
        const categories = response.data as any[];
        categories.forEach(category => {
          this.categoryCache.set(category.id, {
            id: category.id,
            categoryName: category.categoryName,
            categoryCode: category.categoryCode
          });
        });
        console.log(`已加载 ${categories.length} 个材料分类到缓存`);
      }
    } catch (error) {
      console.error('加载材料分类失败:', error);
    }
  }

/**
   * 根据材料ID获取缓存的材料信息
   */
  private getMaterialById(id: string): CachedMaterial | undefined {
    return this.materialCache.get(id);
  }

/**
   * 根据材料编码获取缓存的材料信息
   */
  private getMaterialByCode(code: string): CachedMaterial | undefined {
    return this.materialCodeCache.get(code);
  }

/**
   * 判断材料是否属于指定分类（基于categoryName模糊匹配）
   * @param material 材料信息
   * @param categoryKeyword 分类关键词（如"填料"、"环氧"、"酚醛"等）
   * @returns 是否属于该分类
   */
  private isMaterialCategory(material: CachedMaterial, categoryKeyword: string): boolean {
    if (!material || !material.categoryName) return false;
    // 使用includes进行模糊匹配，只要分类名称中包含关键词即可
    return material.categoryName.includes(categoryKeyword);
  }

/**
   * 根据输入内容搜索匹配的材料
   * @param keyword 搜索关键词
   * @returns 匹配的材料列表
   */
  private searchMaterials(keyword: string): CachedMaterial[] {
    if (!keyword || keyword.trim() === '') {
      return [];
    }
    const lowerKeyword = keyword.toLowerCase().trim();
    const results: CachedMaterial[] = [];

    this.materialCodeCache.forEach((material) => {
      // 匹配材料编码或材料名称
      if (material.materialCode.toLowerCase().includes(lowerKeyword) ||
          material.materialName.toLowerCase().includes(lowerKeyword)) {
        results.push(material);
      }
    });

    // 按匹配度排序：优先显示编码开头匹配的
    results.sort((a, b) => {
      const aStartsWith = a.materialCode.toLowerCase().startsWith(lowerKeyword) ? 0 : 1;
      const bStartsWith = b.materialCode.toLowerCase().startsWith(lowerKeyword) ? 0 : 1;
      if (aStartsWith !== bStartsWith) return aStartsWith - bStartsWith;
      return a.materialCode.localeCompare(b.materialCode);
    });

    return results.slice(0, 50); // 最多返回50条
  }

/**
   * 设置单元格编辑监听器
   * 通过监听 DOM 事件来检测单元格编辑，作为 hook 的备用方案
   */
  private setupCellEditListener(): void {
    // 使用 MutationObserver 监听输入框的出现
    const luckysheetContainer = document.getElementById('luckysheet');
    if (!luckysheetContainer) return;

    // 监听点击事件来检测单元格选择
    luckysheetContainer.addEventListener('dblclick', (_e) => {
      // 延迟检查，等待 luckysheet 进入编辑模式
      setTimeout(() => {
        this.checkAndShowAutocomplete();
      }, 50);
    });

    // 监听键盘输入（当用户直接开始输入时）
    luckysheetContainer.addEventListener('keydown', (e) => {
      const key = e.key;
      // ESC键关闭联想框
      if (key === 'Escape') {
        this.hideMaterialAutocomplete();
        return;
      }
      // 如果是可打印字符，检查是否需要显示联想
      if (key.length === 1 || key === 'Backspace' || key === 'Delete') {
        setTimeout(() => {
          this.checkAndShowAutocomplete();
        }, 50);
      }
    });
  }

/**
   * 检查当前编辑状态并显示联想补全
   */
  private checkAndShowAutocomplete(): void {
    if (!this.isLuckysheetReady()) return;

    // 获取当前选中的单元格
    const range = luckysheet.getRange();
    if (!range || range.length === 0) return;

    const r = range[0].row[0];
    const c = range[0].column[0];

    // 只在材料编码列（第0列）且非表头行（r > 0）时显示联想
    if (c === 0 && r > 0) {
      // 检查是否处于编辑模式（输入框存在）
      const inputElement = document.querySelector('.luckysheet-cell-input') as HTMLElement;
      if (inputElement && inputElement.style.display !== 'none') {
        this.currentEditCell = { row: r, col: c };
        this.showMaterialAutocomplete(r, c);
      }
    } else {
      this.hideMaterialAutocomplete();
    }
  }

/**
   * 显示材料联想补全下拉框
   */
  private showMaterialAutocomplete(_row: number, _col: number): void {
    // 获取单元格位置
    const cellElement = document.querySelector('.luckysheet-cell-input');
    if (!cellElement) return;

    // 创建或更新下拉框
    if (!this.autocompleteDropdown) {
      this.autocompleteDropdown = document.createElement('div');
      this.autocompleteDropdown.className = 'material-autocomplete-dropdown';
      this.autocompleteDropdown.style.cssText = `
        position: absolute;
        background: white;
        border: 1px solid #d9d9d9;
        border-radius: 4px;
        box-shadow: 0 2px 8px rgba(0,0,0,0.15);
        max-height: 300px;
        overflow-y: auto;
        z-index: 10000;
        min-width: 300px;
        display: none;
      `;
      document.body.appendChild(this.autocompleteDropdown);
    }

    // 监听输入框的输入事件
    const inputElement = cellElement as HTMLElement;
    this.detachAutocompleteInputListener();
    const inputHandler = () => {
      if (!this.currentEditCell || this.currentEditCell.col !== 0) {
        this.hideMaterialAutocomplete();
        return;
      }

      const range = luckysheet.getRange();
      if (!range || range.length === 0) {
        this.hideMaterialAutocomplete();
        return;
      }
      const c = range[0].column[0];
      if (c !== 0) {
        this.hideMaterialAutocomplete();
        return;
      }

      if (this.autocompleteDebounceTimer) {
        clearTimeout(this.autocompleteDebounceTimer);
      }
      this.autocompleteDebounceTimer = setTimeout(() => {
        const inputText = inputElement.innerText || '';
        this.updateAutocompleteList(inputText, inputElement);
      }, this.AUTOCOMPLETE_DEBOUNCE_DELAY);
    };

    this.autocompleteInputElement = inputElement;
    this.autocompleteInputHandler = inputHandler;
    inputElement.addEventListener('input', inputHandler);

    // 初始显示（如果有内容）
    const initialText = inputElement.innerText || '';
    if (initialText) {
      this.updateAutocompleteList(initialText, inputElement);
    }

    // 全局mousedown监听：点击下拉框和输入框以外的区域时关闭联想框
    if (!this.autocompleteGlobalClickHandler) {
      this.autocompleteGlobalClickHandler = (e: MouseEvent) => {
        const target = e.target as HTMLElement;
        if (this.autocompleteDropdown &&
            !this.autocompleteDropdown.contains(target) &&
            !target.closest('.luckysheet-cell-input')) {
          this.hideMaterialAutocomplete();
        }
      };
      document.addEventListener('mousedown', this.autocompleteGlobalClickHandler);
    }
  }

/**
   * 更新联想补全列表
   */
  private updateAutocompleteList(keyword: string, inputElement: HTMLElement): void {
    if (!this.autocompleteDropdown) return;

    const materials = this.searchMaterials(keyword);

    if (materials.length === 0) {
      this.autocompleteDropdown.style.display = 'none';
      return;
    }

    // 定位下拉框
    const rect = inputElement.getBoundingClientRect();
    this.autocompleteDropdown.style.left = `${rect.left}px`;
    this.autocompleteDropdown.style.top = `${rect.bottom + 2}px`;
    this.autocompleteDropdown.style.display = 'block';

    // 生成列表内容，增加类型标识
    this.autocompleteDropdown.innerHTML = materials.map((material, index) => {
      // 根据材料类型设置标签
      const typeLabel = material.materialType === 1 ? '原材料' : '中间体';
      const typeColor = material.materialType === 1 ? '#52c41a' : '#1890ff';
      const bhLabel = material.bh === 1 ? '球磨' : material.bh === 2 ? '液体' : '固体';

      // 显示编码或名称（中间体没有编码，显示名称）
      const displayCode = material.materialCode || material.materialName;

      return `
        <div class="autocomplete-item" data-index="${index}" style="
          padding: 8px 12px;
          cursor: pointer;
          border-bottom: 1px solid #f0f0f0;
          display: flex;
          justify-content: space-between;
          align-items: center;
        ">
          <div style="flex: 1;">
            <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 4px;">
              <span style="font-weight: 500; color: #333;">${displayCode}</span>
              <span style="
                display: inline-block;
                padding: 2px 8px;
                font-size: 11px;
                color: white;
                background-color: ${typeColor};
                border-radius: 3px;
              ">${typeLabel}</span>
              <span style="
                display: inline-block;
                padding: 2px 6px;
                font-size: 10px;
                color: #666;
                background-color: #f0f0f0;
                border-radius: 2px;
              ">${bhLabel}</span>
            </div>
            <div style="font-size: 12px; color: #666;">
              ${material.materialName}
            </div>
            ${material.categoryName ? `<div style="font-size: 11px; color: #999;">分类: ${material.categoryName}</div>` : ''}
          </div>
          <div style="text-align: right; font-size: 12px; color: #999; min-width: 120px;">
            <div>当量: ${material.epoxyEquivalent || 0}</div>
            <div>价格: ${material.cost || 0}</div>
          </div>
        </div>
      `;
    }).join('');

    // 添加点击事件
    const items = this.autocompleteDropdown.querySelectorAll('.autocomplete-item');
    items.forEach((item, index) => {
      item.addEventListener('mouseenter', () => {
        (item as HTMLElement).style.backgroundColor = '#e6f7ff';
      });
      item.addEventListener('mouseleave', () => {
        (item as HTMLElement).style.backgroundColor = 'white';
      });
      item.addEventListener('mousedown', (e) => {
        e.preventDefault(); // 阻止失焦
        this.selectMaterial(materials[index]);
      });
    });
  }

/**
   * 选择材料并填充到表格
   */
  private selectMaterial(material: CachedMaterial): void {
    if (!this.currentEditCell) return;

    const { row } = this.currentEditCell;

    // 隐藏下拉框
    this.hideMaterialAutocomplete();
    // 退出编辑模式
    luckysheet.exitEditMode();

    // 使用 luckysheet API 设置单元格值
    if (typeof luckysheet !== 'undefined' && luckysheet) {
      // 设置材料编码（第0列）
      luckysheet.setCellValue(row, 0, material.materialCode);
      // 设置材料名称（第1列）
      luckysheet.setCellValue(row, 1, material.materialName);
      // 设置当量（第2列）
      luckysheet.setCellValue(row, 2, material.epoxyEquivalent || 0);
      // 设置成本（第3列）
      luckysheet.setCellValue(row, 3, material.cost || 0);

    }

    this.currentEditCell = null;
  }

/**
   * 根据材料编码自动填充材料信息
   */
  private autoFillMaterialInfo(row: number, materialCode: any): void {
    if (!materialCode) return;

    const code = String(materialCode).trim();
    if (!code) return;

    const material = this.getMaterialByCode(code);
    if (material && typeof luckysheet !== 'undefined' && luckysheet) {
      // 自动填充材料名称、当量、成本
      luckysheet.setCellValue(row, 1, material.materialName);
      luckysheet.setCellValue(row, 2, material.epoxyEquivalent || 0);
      luckysheet.setCellValue(row, 3, material.cost || 0);
    }
  }

/**
   * 隐藏联想补全下拉框
   */
  private hideMaterialAutocomplete(): void {
    if (this.autocompleteDropdown) {
      this.autocompleteDropdown.style.display = 'none';
    }
    this.detachAutocompleteInputListener();
    if (this.autocompleteDebounceTimer) {
      clearTimeout(this.autocompleteDebounceTimer);
      this.autocompleteDebounceTimer = null;
    }
    // 移除全局mousedown监听
    if (this.autocompleteGlobalClickHandler) {
      document.removeEventListener('mousedown', this.autocompleteGlobalClickHandler);
      this.autocompleteGlobalClickHandler = null;
    }
    this.currentEditCell = null;
  }

private detachAutocompleteInputListener(): void {
    try {
      if (this.autocompleteInputElement && this.autocompleteInputHandler) {
        this.autocompleteInputElement.removeEventListener('input', this.autocompleteInputHandler);
      }
    } catch {
      // 静默处理
    } finally {
      this.autocompleteInputElement = null;
      this.autocompleteInputHandler = null;
    }
  }

/**
   * 获取中间体的内部材料组成（带缓存）
   * @param intermediateId 中间体材料ID
   * @returns 内部材料配比列表
   */
  private async getIntermediateMaterials(intermediateId: string): Promise<MaterialProportionInfo[]> {
    // 优先从缓存获取
    if (this.intermediateCache.has(intermediateId)) {
      return this.intermediateCache.get(intermediateId) || [];
    }

    try {
      // 调用后端接口获取中间体详情
      const response = await firstValueFrom(
        this.materialApi.getMaterial(intermediateId)
      );

      if (response && response.code === 200 && response.data) {
        const detail = response.data;
        if (detail.proportions && Array.isArray(detail.proportions)) {
          const proportions = detail.proportions.map((p: any) => ({
            materialId: p.materialId,
            materialCode: p.materialCode,
            proportion: p.proportion || 0
          }));
          // 缓存结果
          this.intermediateCache.set(intermediateId, proportions);
          return proportions;
        }
      }
      // 缓存空结果，避免重复请求
      this.intermediateCache.set(intermediateId, []);
      return [];
    } catch (error) {
      console.error(`获取中间体 ${intermediateId} 的材料组成失败:`, error);
      // 缓存空结果，避免重复请求
      this.intermediateCache.set(intermediateId, []);
      return [];
    }
  }

/**
   * 批量预加载表格中所有中间体的材料组成
   * 使用批量接口一次性获取所有数据，大幅减少HTTP请求数量
   * @param sheet Luckysheet工作表对象
   */
  private async preloadIntermediateMaterials(sheet: any): Promise<void> {
    try {
      const summaryStartIndex = this.getSummaryRowStartIndex();
      const dataRows = summaryStartIndex > 0 ? summaryStartIndex : (sheet.data?.length || 0);

      // 1. 收集所有需要预加载的中间体ID（第一层）
      const intermediateIds = new Set<string>();

      for (let rowIndex = 1; rowIndex < dataRows; rowIndex++) {
        const materialCode = this.getCellValue(sheet.data, rowIndex, 0);
        if (!materialCode) continue;

        const material = this.getMaterialByCode(String(materialCode));
        if (material && this.isMaterialIntermediate(material.id)) {
          // 如果未缓存，添加到待加载列表
          if (!this.intermediateCache.has(material.id)) {
            intermediateIds.add(material.id);
          }
        }
      }

      if (intermediateIds.size === 0) {
        return; // 没有需要加载的中间体
      }

      // 2. 使用批量接口加载第一层中间体（1次请求代替N次请求）
      const firstLayerIds = Array.from(intermediateIds);
      await this.batchLoadIntermediateMaterials(firstLayerIds);

      // 3. 收集嵌套中间体ID（第二层及更深层）
      const collectNestedIds = (): string[] => {
        const nestedIdSet = new Set<string>();
        for (const id of this.intermediateCache.keys()) {
          const proportions = this.intermediateCache.get(id) || [];
          for (const p of proportions) {
            const innerMaterial = this.getMaterialById(p.materialId);
            if (innerMaterial && this.isMaterialIntermediate(innerMaterial.id)) {
              if (!this.intermediateCache.has(innerMaterial.id)) {
                nestedIdSet.add(innerMaterial.id);
              }
            }
          }
        }
        return Array.from(nestedIdSet);
      };

      // 4. 递归加载嵌套中间体（最多3层嵌套，每层1次批量请求）
      let depth = 0;
      const maxDepth = 3;
      let nestedIdList = collectNestedIds();

      while (nestedIdList.length > 0 && depth < maxDepth) {
        await this.batchLoadIntermediateMaterials(nestedIdList);
        nestedIdList = collectNestedIds();
        depth++;
      }

      console.log(`批量预加载完成: ${firstLayerIds.length} 个一级中间体, 嵌套层级 ${depth}, 总请求数 ${depth + 1}`);
    } catch (error) {
      console.error('批量预加载中间体数据失败:', error);
      // 预加载失败不影响后续计算，计算时会逐个请求（走缓存逻辑）
    }
  }

/**
   * 批量加载中间体材料组成并缓存
   * @param ids 中间体ID数组
   */
  private async batchLoadIntermediateMaterials(ids: string[]): Promise<void> {
    if (ids.length === 0) return;

    try {
      const response = await firstValueFrom(this.materialApi.batchGetMaterials(ids));

      if (response && response.code === 200 && response.data) {
        const materials = response.data as any[];

        for (const material of materials) {
          if (material.proportions && Array.isArray(material.proportions)) {
            const proportions: MaterialProportionInfo[] = material.proportions.map((p: any) => ({
              materialId: p.materialId,
              materialCode: p.materialCode,
              proportion: p.proportion || 0
            }));
            this.intermediateCache.set(material.id, proportions);
          } else {
            // 没有配比数据的中间体，缓存空数组
            this.intermediateCache.set(material.id, []);
          }
        }

        // 对于请求了但未返回的ID，也缓存空数组（避免后续重复请求）
        for (const id of ids) {
          if (!this.intermediateCache.has(id)) {
            this.intermediateCache.set(id, []);
          }
        }
      }
    } catch (error) {
      console.error('批量加载中间体失败:', error);
      // 批量接口失败时，fallback到逐个加载
      await this.fallbackLoadIntermediateMaterials(ids);
    }
  }

/**
   * 降级方案：并行逐个加载中间体（当批量接口不可用时）
   * @param ids 中间体ID数组
   */
  private async fallbackLoadIntermediateMaterials(ids: string[]): Promise<void> {
    const promises = ids.map(id => this.getIntermediateMaterials(id));
    await Promise.all(promises);
  }

/**
   * 判断材料是否为液体（bh=2）
   */
  private isMaterialLiquid(materialId: string): boolean {
    const material = this.materialCache.get(materialId);
    return material?.bh === BH_TYPE.LIQUID;
  }

/**
   * 判断材料是否为中间体
   */
  private isMaterialIntermediate(materialId: string): boolean {
    const material = this.materialCache.get(materialId);
    return material?.materialType === MATERIAL_TYPE.INTERMEDIATE;
  }

  /**
   * 格式化统计值：四舍五入保留5位小数，去除末尾无效0
   * @param value 要格式化的数字
   * @returns 格式化后的数字
   */
  private formatStatisticValue(value: number): number {
    if (value === 0) return 0;

    // 四舍五入保留5位小数
    const factor = 100000; // 10^5
    const rounded = Math.round(value * factor) / factor;

    // 转换为字符串后去除末尾的0，再转回数字
    const str = rounded.toFixed(5);
    return parseFloat(str);
  }

/**
   * 计算Total值：所有材料配比的总和
   * @param colIndex 配方列索引
   */
  private calculateTotal(colIndex: number): number {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) return 0;

      let total = 0;
      const dataRows = this.summaryRowIndices.total >= 0 ? this.summaryRowIndices.total : sheet.data.length;

      for (let rowIndex = 1; rowIndex < dataRows; rowIndex++) {
        const cellValue = this.getCellValue(sheet.data, rowIndex, colIndex);
        if (cellValue !== null && cellValue !== '' && !isNaN(Number(cellValue))) {
          total += Number(cellValue);
        }
      }

      return this.formatStatisticValue(total);
    } catch (error) {
      console.error('计算Total失败:', error);
      return 0;
    }
  }

/**
   * 计算Filler值：填料类材料配比总和（含中间体中的填料）
   * @param colIndex 配方列索引
   */
  private async calculateFiller(colIndex: number): Promise<number> {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) return 0;

      let fillerTotal = 0;
      const dataRows = this.summaryRowIndices.total >= 0 ? this.summaryRowIndices.total : sheet.data.length;

      for (let rowIndex = 1; rowIndex < dataRows; rowIndex++) {
        const materialCode = this.getCellValue(sheet.data, rowIndex, 0);
        const proportion = Number(this.getCellValue(sheet.data, rowIndex, colIndex)) || 0;

        if (!materialCode || proportion === 0) continue;

        const material = this.getMaterialByCode(String(materialCode));
        if (!material) continue;

        if (material.materialType === MATERIAL_TYPE.INTERMEDIATE) {
          // 中间体：递归计算内部填料占比
          fillerTotal += await this.calculateIntermediateFiller(material.id, proportion);
        } else if (this.isMaterialCategory(material, MATERIAL_CATEGORY_NAMES.FILLER)) {
          // 原材料且为填料分类（基于categoryName判断）
          fillerTotal += proportion;
        }
      }

      return Math.round(fillerTotal * 100) / 100;
    } catch (error) {
      console.error('计算Filler失败:', error);
      return 0;
    }
  }

/**
   * 递归计算中间体内部的填料占比
   */
  private async calculateIntermediateFiller(intermediateId: string, intermediateProportion: number): Promise<number> {
    const innerMaterials = await this.getIntermediateMaterials(intermediateId);
    let fillerTotal = 0;

    // 先计算中间体内部总比例
    const totalInnerProportion = innerMaterials.reduce((sum, p) => sum + (p.proportion || 0), 0);
    if (totalInnerProportion === 0) return 0;

    for (const inner of innerMaterials) {
      const innerMaterial = this.getMaterialById(inner.materialId);
      if (!innerMaterial) continue;

      // 比例模式：实际配比 = 中间体配比 × (内部材料占比 / 中间体内部总比例)
      const actualProportion = (intermediateProportion * inner.proportion) / totalInnerProportion;

      if (innerMaterial.materialType === MATERIAL_TYPE.INTERMEDIATE) {
        // 递归处理嵌套中间体
        fillerTotal += await this.calculateIntermediateFiller(inner.materialId, actualProportion);
      } else if (this.isMaterialCategory(innerMaterial, MATERIAL_CATEGORY_NAMES.FILLER)) {
        fillerTotal += actualProportion;
      }
    }

    return this.formatStatisticValue(fillerTotal);
  }

/**
   * 计算E/OH值：环氧树脂与酚醛树脂的当量比
   * @param colIndex 配方列索引
   */
  private async calculateEOH(colIndex: number): Promise<number> {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) return 0;

      let epoxyEquivalentSum = 0;  // 环氧当量总和
      let phenolicEquivalentSum = 0;  // 酚醛当量总和
      const dataRows = this.summaryRowIndices.total >= 0 ? this.summaryRowIndices.total : sheet.data.length;

      for (let rowIndex = 1; rowIndex < dataRows; rowIndex++) {
        const materialCode = this.getCellValue(sheet.data, rowIndex, 0);
        const proportion = Number(this.getCellValue(sheet.data, rowIndex, colIndex)) || 0;

        if (!materialCode || proportion === 0) continue;

        const material = this.getMaterialByCode(String(materialCode));
        if (!material) continue;

        if (material.materialType === MATERIAL_TYPE.INTERMEDIATE) {
          // 中间体：递归计算
          const result = await this.calculateIntermediateEOH(material.id, proportion);
          epoxyEquivalentSum += result.epoxy;
          phenolicEquivalentSum += result.phenolic;
        } else {
          // 环氧树脂
          const epoxyEquivalent = material.epoxyEquivalent || 0;
          if (epoxyEquivalent > 0 && this.isMaterialCategory(material, MATERIAL_CATEGORY_NAMES.EPOXY_RESIN)) {
            epoxyEquivalentSum += proportion / epoxyEquivalent;
            console.log(`原材料环氧 ${material.materialCode}: ${proportion} / ${epoxyEquivalent} = ${proportion / epoxyEquivalent}`);
          }

          // 酚醛树脂：优先使用羟基当量，如果没有则回退到环氧当量字段
          const phenolicEquivalent = material.phenolicEquivalent || material.epoxyEquivalent || 0;
          if (phenolicEquivalent > 0 && this.isMaterialCategory(material, MATERIAL_CATEGORY_NAMES.PHENOLIC_RESIN)) {
            phenolicEquivalentSum += proportion / phenolicEquivalent;
            console.log(`原材料羟基 ${material.materialCode}: ${proportion} / ${phenolicEquivalent} = ${proportion / phenolicEquivalent}`);
          }
        }
      }

      if (phenolicEquivalentSum === 0) return 0;
      const eohResult = epoxyEquivalentSum / phenolicEquivalentSum;

      // 临时调试：查看E/OH计算详情
      console.log('E/OH计算详情:', {
        epoxyEquivalentSum,
        phenolicEquivalentSum,
        result: eohResult,
        formattedResult: this.formatStatisticValue(eohResult)
      });

      return this.formatStatisticValue(eohResult);
    } catch (error) {
      console.error('计算E/OH失败:', error);
      return 0;
    }
  }

/**
   * 递归计算中间体内部的E/OH当量
   */
  private async calculateIntermediateEOH(intermediateId: string, intermediateProportion: number): Promise<{ epoxy: number; phenolic: number }> {
    const innerMaterials = await this.getIntermediateMaterials(intermediateId);

    // 获取中间体自身的材料信息
    const intermediateMaterial = this.getMaterialById(intermediateId);

    // 先计算中间体内部总比例
    const totalInnerProportion = innerMaterials.reduce((sum, p) => sum + (p.proportion || 0), 0);
    if (totalInnerProportion === 0) return { epoxy: 0, phenolic: 0 };

    // 判断是否使用中间体性能属性
    const useIntermediateProperty = intermediateMaterial && (
      (intermediateMaterial.epoxyEquivalent && intermediateMaterial.epoxyEquivalent > 0) ||
      (intermediateMaterial.phenolicEquivalent && intermediateMaterial.phenolicEquivalent > 0)
    );

    if (useIntermediateProperty) {
      // 使用中间体性能属性计算
      let epoxy = 0;
      let phenolic = 0;

      // 计算有效当量 = 中间体配比 / 内部总占比
      const effectiveProportion = intermediateProportion / totalInnerProportion;

      // 如果中间体有环氧当量，计算环氧官能团数
      if (intermediateMaterial.epoxyEquivalent && intermediateMaterial.epoxyEquivalent > 0) {
        epoxy = effectiveProportion / intermediateMaterial.epoxyEquivalent;
      }

      // 如果中间体有羟基当量，计算羟基官能团数
      if (intermediateMaterial.phenolicEquivalent && intermediateMaterial.phenolicEquivalent > 0) {
        phenolic = effectiveProportion / intermediateMaterial.phenolicEquivalent;
      }

      return { epoxy, phenolic };
    } else {
      // 使用内部材料递归计算（原有逻辑）
      let epoxy = 0;
      let phenolic = 0;

      for (const inner of innerMaterials) {
        const innerMaterial = this.getMaterialById(inner.materialId);
        if (!innerMaterial) continue;

        // 比例模式：实际配比 = 中间体配比 × (内部材料占比 / 中间体内部总比例)
        const actualProportion = (intermediateProportion * inner.proportion) / totalInnerProportion;

        if (innerMaterial.materialType === MATERIAL_TYPE.INTERMEDIATE) {
          const result = await this.calculateIntermediateEOH(inner.materialId, actualProportion);
          epoxy += result.epoxy;
          phenolic += result.phenolic;
        } else {
          // 环氧树脂
          const epoxyEquivalent = innerMaterial.epoxyEquivalent || 0;
          if (epoxyEquivalent > 0 && this.isMaterialCategory(innerMaterial, MATERIAL_CATEGORY_NAMES.EPOXY_RESIN)) {
            epoxy += actualProportion / epoxyEquivalent;
          }

          // 酚醛树脂
          const phenolicEquivalent = innerMaterial.phenolicEquivalent || innerMaterial.epoxyEquivalent || 0;
          if (phenolicEquivalent > 0 && this.isMaterialCategory(innerMaterial, MATERIAL_CATEGORY_NAMES.PHENOLIC_RESIN)) {
            phenolic += actualProportion / phenolicEquivalent;
          }
        }
      }

      return { epoxy, phenolic };
    }
  }

/**
   * 计算C/R值：催化剂与环氧树脂的占比比
   * @param colIndex 配方列索引
   */
  private async calculateCR(colIndex: number): Promise<number> {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) return 0;

      let catalystSum = 0;  // 催化剂占比总和
      let epoxySum = 0;     // 环氧树脂占比总和
      const dataRows = this.summaryRowIndices.total >= 0 ? this.summaryRowIndices.total : sheet.data.length;

      for (let rowIndex = 1; rowIndex < dataRows; rowIndex++) {
        const materialCode = this.getCellValue(sheet.data, rowIndex, 0);
        const proportion = Number(this.getCellValue(sheet.data, rowIndex, colIndex)) || 0;

        if (!materialCode || proportion === 0) continue;

        const material = this.getMaterialByCode(String(materialCode));
        if (!material) continue;

        if (material.materialType === MATERIAL_TYPE.INTERMEDIATE) {
          const result = await this.calculateIntermediateCR(material.id, proportion);
          catalystSum += result.catalyst;
          epoxySum += result.epoxy;
        } else {
          if (this.isMaterialCategory(material, MATERIAL_CATEGORY_NAMES.CATALYST)) {
            catalystSum += proportion;
          } else if (this.isMaterialCategory(material, MATERIAL_CATEGORY_NAMES.EPOXY_RESIN)) {
            epoxySum += proportion;
          }
        }
      }

      if (epoxySum === 0) return 0;
      return Math.round((catalystSum / epoxySum) * 10000) / 10000; // 保留4位小数
    } catch (error) {
      console.error('计算C/R失败:', error);
      return 0;
    }
  }

/**
   * 递归计算中间体内部的C/R占比
   */
  private async calculateIntermediateCR(intermediateId: string, intermediateProportion: number): Promise<{ catalyst: number; epoxy: number }> {
    const innerMaterials = await this.getIntermediateMaterials(intermediateId);
    let catalyst = 0;
    let epoxy = 0;

    // 先计算中间体内部总比例
    const totalInnerProportion = innerMaterials.reduce((sum, p) => sum + (p.proportion || 0), 0);
    if (totalInnerProportion === 0) return { catalyst: 0, epoxy: 0 };

    for (const inner of innerMaterials) {
      const innerMaterial = this.getMaterialById(inner.materialId);
      if (!innerMaterial) continue;

      // 比例模式：实际配比 = 中间体配比 × (内部材料占比 / 中间体内部总比例)
      const actualProportion = (intermediateProportion * inner.proportion) / totalInnerProportion;

      if (innerMaterial.materialType === MATERIAL_TYPE.INTERMEDIATE) {
        const result = await this.calculateIntermediateCR(inner.materialId, actualProportion);
        catalyst += result.catalyst;
        epoxy += result.epoxy;
      } else {
        if (this.isMaterialCategory(innerMaterial, MATERIAL_CATEGORY_NAMES.CATALYST)) {
          catalyst += actualProportion;
        } else if (this.isMaterialCategory(innerMaterial, MATERIAL_CATEGORY_NAMES.EPOXY_RESIN)) {
          epoxy += actualProportion;
        }
      }
    }

    return { catalyst, epoxy };
  }

/**
   * 计算COST值：材料价格与配比的加权平均（含中间体内部材料）
   * @param colIndex 配方列索引
   */
  private async calculateCost(colIndex: number): Promise<number> {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) return 0;

      let costSum = 0;  // 价格×配比的总和
      let total = 0;    // 配比总和
      const dataRows = this.summaryRowIndices.total >= 0 ? this.summaryRowIndices.total : sheet.data.length;

      for (let rowIndex = 1; rowIndex < dataRows; rowIndex++) {
        const materialCode = this.getCellValue(sheet.data, rowIndex, 0);
        const proportion = Number(this.getCellValue(sheet.data, rowIndex, colIndex)) || 0;

        if (!materialCode || proportion === 0) continue;

        const material = this.getMaterialByCode(String(materialCode));
        if (!material) continue;

        if (material.materialType === MATERIAL_TYPE.INTERMEDIATE) {
          // 中间体：递归计算内部材料的价格×配比
          costSum += await this.calculateIntermediateCost(material.id, proportion);
        } else {
          // 原材料：使用缓存中的价格
          const price = material.cost || 0;
          costSum += price * proportion;
        }
        total += proportion;
      }

      if (total === 0) return 0;

      let cost = costSum / total;

      // 所有配方都执行完整计算公式：((基础值 / 0.9) + 8)
      cost = (cost / 0.9) + 8;

      return this.formatStatisticValue(cost);
    } catch (error) {
      console.error('计算COST失败:', error);
      return 0;
    }
  }

/**
   * 递归计算中间体内部材料的价格×配比总和
   * @param intermediateId 中间体ID
   * @param intermediateProportion 中间体在配方中的配比
   * @returns 内部材料的价格×实际配比的总和
   */
  private async calculateIntermediateCost(intermediateId: string, intermediateProportion: number): Promise<number> {
    const innerMaterials = await this.getIntermediateMaterials(intermediateId);
    let costSum = 0;

    // 先计算中间体内部总比例
    const totalInnerProportion = innerMaterials.reduce((sum, p) => sum + (p.proportion || 0), 0);
    if (totalInnerProportion === 0) return 0;

    for (const inner of innerMaterials) {
      const innerMaterial = this.getMaterialById(inner.materialId);
      if (!innerMaterial) continue;

      // 比例模式：实际配比 = 中间体配比 × (内部材料占比 / 中间体内部总比例)
      const actualProportion = (intermediateProportion * inner.proportion) / totalInnerProportion;

      if (innerMaterial.materialType === MATERIAL_TYPE.INTERMEDIATE) {
        // 嵌套中间体：递归计算
        costSum += await this.calculateIntermediateCost(inner.materialId, actualProportion);
      } else {
        // 原材料：价格 × 实际配比
        const price = innerMaterial.cost || 0;
        costSum += price * actualProportion;
      }
    }

    return costSum;
  }

/**
   * 计算Wax值：脱模剂材料配比总和（含中间体）
   * @param colIndex 配方列索引
   */
  private async calculateWax(colIndex: number): Promise<number> {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) return 0;

      let waxTotal = 0;
      const dataRows = this.summaryRowIndices.total >= 0 ? this.summaryRowIndices.total : sheet.data.length;

      for (let rowIndex = 1; rowIndex < dataRows; rowIndex++) {
        const materialCode = this.getCellValue(sheet.data, rowIndex, 0);
        const proportion = Number(this.getCellValue(sheet.data, rowIndex, colIndex)) || 0;

        if (!materialCode || proportion === 0) continue;

        const material = this.getMaterialByCode(String(materialCode));
        if (!material) continue;

        if (material.materialType === MATERIAL_TYPE.INTERMEDIATE) {
          waxTotal += await this.calculateIntermediateWax(material.id, proportion);
        } else if (this.isMaterialCategory(material, MATERIAL_CATEGORY_NAMES.RELEASE_AGENT)) {
          waxTotal += proportion;
        }
      }

      return Math.round(waxTotal * 100) / 100;
    } catch (error) {
      console.error('计算Wax失败:', error);
      return 0;
    }
  }

/**
   * 递归计算中间体内部的脱模剂占比
   */
  private async calculateIntermediateWax(intermediateId: string, intermediateProportion: number): Promise<number> {
    const innerMaterials = await this.getIntermediateMaterials(intermediateId);
    let waxTotal = 0;

    // 先计算中间体内部总比例
    const totalInnerProportion = innerMaterials.reduce((sum, p) => sum + (p.proportion || 0), 0);
    if (totalInnerProportion === 0) return 0;

    for (const inner of innerMaterials) {
      const innerMaterial = this.getMaterialById(inner.materialId);
      if (!innerMaterial) continue;

      // 比例模式：实际配比 = 中间体配比 × (内部材料占比 / 中间体内部总比例)
      const actualProportion = (intermediateProportion * inner.proportion) / totalInnerProportion;

      if (innerMaterial.materialType === MATERIAL_TYPE.INTERMEDIATE) {
        waxTotal += await this.calculateIntermediateWax(inner.materialId, actualProportion);
      } else if (this.isMaterialCategory(innerMaterial, MATERIAL_CATEGORY_NAMES.RELEASE_AGENT)) {
        waxTotal += actualProportion;
      }
    }

    return this.formatStatisticValue(waxTotal);
  }

/**
   * 计算液体总量：液体材料(bh=2)配比总和（含中间体）
   * @param colIndex 配方列索引
   */
  private async calculateLiquidTotal(colIndex: number): Promise<number> {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) return 0;

      let liquidTotal = 0;
      const dataRows = this.summaryRowIndices.total >= 0 ? this.summaryRowIndices.total : sheet.data.length;

      for (let rowIndex = 1; rowIndex < dataRows; rowIndex++) {
        const materialCode = this.getCellValue(sheet.data, rowIndex, 0);
        const proportion = Number(this.getCellValue(sheet.data, rowIndex, colIndex)) || 0;

        if (!materialCode || proportion === 0) continue;

        const material = this.getMaterialByCode(String(materialCode));
        if (!material) continue;

        if (material.materialType === MATERIAL_TYPE.INTERMEDIATE) {
          liquidTotal += await this.calculateIntermediateLiquid(material.id, proportion);
        } else if (material.bh === BH_TYPE.LIQUID) {
          liquidTotal += proportion;
        }
      }

      return Math.round(liquidTotal * 100) / 100;
    } catch (error) {
      console.error('计算液体总量失败:', error);
      return 0;
    }
  }

/**
   * 递归计算中间体内部的液体占比
   */
  private async calculateIntermediateLiquid(intermediateId: string, intermediateProportion: number): Promise<number> {
    const innerMaterials = await this.getIntermediateMaterials(intermediateId);
    let liquidTotal = 0;

    // 先计算中间体内部总比例
    const totalInnerProportion = innerMaterials.reduce((sum, p) => sum + (p.proportion || 0), 0);
    if (totalInnerProportion === 0) return 0;

    for (const inner of innerMaterials) {
      const innerMaterial = this.getMaterialById(inner.materialId);
      if (!innerMaterial) continue;

      // 比例模式：实际配比 = 中间体配比 × (内部材料占比 / 中间体内部总比例)
      const actualProportion = (intermediateProportion * inner.proportion) / totalInnerProportion;

      if (innerMaterial.materialType === MATERIAL_TYPE.INTERMEDIATE) {
        liquidTotal += await this.calculateIntermediateLiquid(inner.materialId, actualProportion);
      } else if (this.isMaterialLiquid(inner.materialId)) {
        liquidTotal += actualProportion;
      }
    }

    return liquidTotal;
  }

/**
   * 单元格变化处理
   * @param r 行索引
   * @param c 列索引
   * @param _oldValue 旧值
   * @param _newValue 新值
   */
  private onCellChanged(r: number, c: number, _oldValue: any, _newValue: any): void {
    // 忽略汇总行的变化（备注行在total前面，以remark为起始判断）
    const summaryRowStart = this.summaryRowIndices.remark >= 0
      ? this.summaryRowIndices.remark
      : this.summaryRowIndices.total;
    if (summaryRowStart >= 0 && r >= summaryRowStart) {
      return;
    }

    // 忽略固定列（0-3列：材料编码、材料名称、当量、成本）
    if (c < FIXED_COLUMN_COUNT) {
      return;
    }

    // 使用防抖处理，避免频繁计算
    if (this.calculateDebounceTimer) {
      clearTimeout(this.calculateDebounceTimer);
    }

    this.calculateDebounceTimer = setTimeout(() => {
      this.updateFormulaColumn(c);
      this.calculateDebounceTimer = null;
    }, this.CALCULATE_DEBOUNCE_DELAY);
  }

private onSheetUpdated(): void {
    try {
      if (this.suppressSheetUpdated) {
        return;
      }
      if (!this.isLuckysheetReady()) {
        return;
      }

      // 如果近期刚刚做过汇总写入，忽略，避免循环触发
      if (Date.now() - this.lastSummaryUpdateTime < 200) {
        return;
      }

      // 防抖：聚合多次 updated（例如清除行会触发多次）
      if (this.sheetUpdatedDebounceTimer) {
        clearTimeout(this.sheetUpdatedDebounceTimer);
      }

      this.sheetUpdatedDebounceTimer = setTimeout(async () => {
        this.sheetUpdatedDebounceTimer = null;
        if (this.suppressSheetUpdated) {
          return;
        }

        try {
          this.suppressSheetUpdated = true;

          const sheet = luckysheet.getSheet(0);
          if (!sheet || !sheet.data) {
            return;
          }

          const currentRows = sheet.data.length;

          // 删除行后通过ensureSummaryRowsExist重新定位汇总行，不再盲目补回行数
          this.ensureHeaderRowExists();
          this.ensureSummaryRowsExist();
          this.syncSummaryRowIndicesFromSheet();

          if (this.formulaColumnMap.size > 0) {
            await this.updateSummaryRows();
          }

          const sheetAfter = luckysheet.getSheet(0);
          this.lastSheetRowCount = sheetAfter?.data?.length || currentRows;
          this.lastSummaryUpdateTime = Date.now();
        } finally {
          setTimeout(() => {
            this.suppressSheetUpdated = false;
          }, 0);
        }
      }, 200);
    } catch {
      // 静默处理
    }
  }

/**
   * 确保标题行存在，如果被删除则自动恢复
   * 采用事后恢复策略，在onSheetUpdated中调用
   */
  private ensureHeaderRowExists(): void {
    try {
      if (!this.isLuckysheetReady()) return;
      const sheet = luckysheet.getSheet(0);
      if (!sheet?.data) return;

      const headerValue = this.getCellValue(sheet.data, 0, 0);
      if (headerValue === '原材料代码') return; // 标题行完好，快速返回

      // 区分：仅清空表头单元格（v/m 为空，误判会 insertRow 导致首行渲染异常）
      // 与「整行被删、第0行已是材料编码」需插入行上移材料行的场景
      const trimmedHeader =
        headerValue !== null && headerValue !== undefined ? String(headerValue).trim() : '';
      const hasNonHeaderData = trimmedHeader !== '';

      if (hasNonHeaderData) {
        // 标题行被删除，第0行已被材料数据占据：在第0行前插入一行
        try {
          luckysheet.insertRow(0, { number: 1 });
        } catch {
          try {
            (luckysheet as any).insertRowOrColumn?.('row', 0, 1);
          } catch {
            // 静默处理
          }
        }

        if (this.summaryRowIndices.total >= 0) {
          if (this.summaryRowIndices.remark >= 0) {
            this.summaryRowIndices.remark++;
          }
          this.summaryRowIndices.total++;
          this.summaryRowIndices.filler++;
          this.summaryRowIndices.eoh++;
          this.summaryRowIndices.cr++;
          this.summaryRowIndices.cost++;
          this.summaryRowIndices.wax++;
          this.summaryRowIndices.liquidTotal++;
        }
      }

      // 第0行（或 insertRow 后的新第0行）写入固定列标题
      const headers = ['原材料代码', '原材料名称', '当量', '原材料价格'];
      headers.forEach((header, colIndex) => {
        luckysheet.setCellValue(0, colIndex, header, null, { sheetId: 0 });
      });

      // 恢复已加载配方的列标题（从树节点获取版本名，避免类型不匹配问题）
      this.formulaColumnMap.forEach((colIndex, formulaId) => {
        let label = '';
        // 优先从树节点获取名称（类型安全的查找）
        const node = this.findFormulaNodeById(String(formulaId));
        if (node && node.name) {
          label = node.name;
        } else {
          // 降级：从 allFormulas 查找（宽松比较）
          // tslint:disable-next-line:triple-equals
          const formula = this.allFormulas.find((f: any) => f.id == formulaId);
          if (formula) {
            label = formula.formulaVersion || formula.formulaCode || '';
          }
        }
        if (!label) {
          label = `配方${formulaId}`;
        }
        luckysheet.setCellValue(0, colIndex, label, null, { sheetId: 0 });
      });
    } catch {
      // 静默处理
    }
  }

private syncSummaryRowIndicesFromSheet(): void {
    try {
      if (!this.isLuckysheetReady()) {
        return;
      }
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        return;
      }

      const labelToKey = new Map<string, keyof SummaryRowIndices>();
      (Object.keys(SUMMARY_ROW_LABELS) as Array<keyof typeof SUMMARY_ROW_LABELS>).forEach((key) => {
        labelToKey.set(String(SUMMARY_ROW_LABELS[key]).trim(), key as keyof SummaryRowIndices);
      });

      const summaryKeys = Object.keys(this.summaryRowIndices) as Array<keyof SummaryRowIndices>;
      summaryKeys.forEach((k) => (this.summaryRowIndices[k] = -1));

      for (let rowIndex = 1; rowIndex < sheet.data.length; rowIndex++) {
        const v = this.getCellValue(sheet.data, rowIndex, 0);
        if (!v) continue;
        const key = labelToKey.get(String(v).trim());
        if (key) {
          this.summaryRowIndices[key] = rowIndex;
        }
      }

      this.lastSheetRowCount = sheet.data.length;
    } catch {
      // 静默处理
    }
  }

/**
   * 更新指定列的所有公式值
   * @param colIndex 列索引
   */
  private async updateFormulaColumn(colIndex: number): Promise<void> {
    // 查找该列对应的配方ID
    let formulaId: number | undefined;
    for (const [id, col] of this.formulaColumnMap) {
      if (col === colIndex) {
        formulaId = id;
        break;
      }
    }

    if (formulaId !== undefined) {
      await this.updateSummaryRows([formulaId]);
    }
  }

/**
   * 判断指定行是否为汇总行
   * @param cellValue0 第0列的值
   */
  private isSummaryRow(cellValue0: any): boolean {
    if (!cellValue0) return false;
    const value = String(cellValue0).trim();
    const summaryLabels = Object.values(SUMMARY_ROW_LABELS);
    return summaryLabels.includes(value as any);
  }

/**
   * 获取汇总行的起始位置（第一个汇总行的索引）
   * @returns 汇总行起始索引，如果不存在返回-1
   */
  private getSummaryRowStartIndex(): number {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) return -1;

      for (let rowIndex = 1; rowIndex < sheet.data.length; rowIndex++) {
        const cellValue = this.getCellValue(sheet.data, rowIndex, 0);
        if (this.isSummaryRow(cellValue)) {
          return rowIndex;
        }
      }
      return -1;
    } catch {
      return -1;
    }
  }

private async addNewMaterialRow(material: any): Promise<number> {
    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        return -1;
      }

      // 获取汇总行起始位置，新材料行必须在汇总行之前
      const summaryStartIndex = this.getSummaryRowStartIndex();
      const maxSearchRow = summaryStartIndex > 0 ? summaryStartIndex : sheet.data.length;

      // 从第1行开始查找第一个空行（第0行是表头，且不能超过汇总行）
      let newRowIndex = -1;

      // 查找第一个空行（第0列和第1列都没有数据的行，且不是汇总行）
      for (let rowIndex = 1; rowIndex < maxSearchRow; rowIndex++) {
        const row = sheet.data[rowIndex];
        if (!row) {
          newRowIndex = rowIndex;
          break;
        }

        // 检查第0列（材料编码）是否有值
        let cellValue0: any = null;
        if (row[0]) {
          if (row[0].v !== undefined) {
            cellValue0 = row[0].v;
          } else if (row[0].m !== undefined) {
            cellValue0 = row[0].m;
          } else if (typeof row[0] === 'string' || typeof row[0] === 'number') {
            cellValue0 = row[0];
          }
        }

        // 跳过汇总行
        if (this.isSummaryRow(cellValue0)) {
          continue;
        }

        // 检查第1列（材料名称）是否有值
        let cellValue1: any = null;
        if (row[1]) {
          if (row[1].v !== undefined) {
            cellValue1 = row[1].v;
          } else if (row[1].m !== undefined) {
            cellValue1 = row[1].m;
          } else if (typeof row[1] === 'string' || typeof row[1] === 'number') {
            cellValue1 = row[1];
          }
        }

        // 如果第0列和第1列都为空，使用该行
        const isEmpty0 = !cellValue0 || String(cellValue0).trim() === '';
        const isEmpty1 = !cellValue1 || String(cellValue1).trim() === '';

        if (isEmpty0 && isEmpty1) {
          newRowIndex = rowIndex;
          break;
        }
      }

      // 如果没有找到空行，需要在汇总行之前插入新行
      if (newRowIndex === -1) {
        // 找到最后一个材料行的位置
        let lastMaterialRowIndex = 0;
        for (let rowIndex = 1; rowIndex < maxSearchRow; rowIndex++) {
          const row = sheet.data[rowIndex];
          if (!row) continue;

          const cellValue0 = this.getCellValue(sheet.data, rowIndex, 0);

          // 跳过汇总行
          if (this.isSummaryRow(cellValue0)) continue;

          const cellValue1 = this.getCellValue(sheet.data, rowIndex, 1);
          const hasValue0 = cellValue0 && String(cellValue0).trim() !== '';
          const hasValue1 = cellValue1 && String(cellValue1).trim() !== '';

          if (hasValue0 || hasValue1) {
            lastMaterialRowIndex = rowIndex;
          }
        }

        // 新行位置在最后一个材料行之后
        newRowIndex = Math.max(1, lastMaterialRowIndex + 1);

        // 如果汇总行存在，需要在汇总行之前插入新行
        if (summaryStartIndex > 0 && newRowIndex >= summaryStartIndex) {
          // 在汇总行之前插入新行
          luckysheet.insertRow(summaryStartIndex, 1, { sheetId: 0 });
          newRowIndex = summaryStartIndex;
          // 更新汇总行索引（所有汇总行索引+1）
          const summaryKeys = Object.keys(this.summaryRowIndices) as Array<keyof SummaryRowIndices>;
          summaryKeys.forEach(key => {
            if (this.summaryRowIndices[key] >= 0) {
              this.summaryRowIndices[key]++;
            }
          });
          this.syncSummaryRowIndicesFromSheet();
        } else if (newRowIndex >= sheet.data.length) {
          // 如果超出表格范围，插入新行
          luckysheet.insertRow(newRowIndex, 1, { sheetId: 0 });
        }
      }

      // 填充材料的基础信息（第0-3列）
      // 从材料缓存中获取当量和价格，确保显示正确的值
      const materialCode = material.materialCode || '';
      const cachedMaterial = materialCode ? this.getMaterialByCode(materialCode) : null;
      const equivalent = cachedMaterial?.epoxyEquivalent || material.equivalent || 0;
      const cost = cachedMaterial?.cost || material.cost || 0;

      luckysheet.setCellValue(newRowIndex, 0, materialCode, null, { sheetId: 0 });
      luckysheet.setCellValue(newRowIndex, 1, material.materialName || '', null, { sheetId: 0 });
      luckysheet.setCellValue(newRowIndex, 2, equivalent, null, { sheetId: 0 });
      luckysheet.setCellValue(newRowIndex, 3, cost, null, { sheetId: 0 });

      return newRowIndex;
    } catch {
      return -1;
    }
  }

private setCellValueSafe(rowIndex: number, colIndex: number, value: any): void {
    if (rowIndex < 0 || colIndex < 0) {
      return;
    }
    if (!this.isLuckysheetReady()) {
      return;
    }
    try {
      luckysheet.setCellValue(rowIndex, colIndex, value, null, { sheetId: 0 });
    } catch {
      // 静默处理
    }
  }

private getCellValue(sheetData: any[][], rowIndex: number, colIndex: number): any {
    if (!sheetData || !sheetData[rowIndex] || !sheetData[rowIndex][colIndex]) {
      return null;
    }
    const cell = sheetData[rowIndex][colIndex];
    if (cell && typeof cell === 'object') {
      if (cell.v !== undefined) {
        return cell.v;
      }
      if (cell.m !== undefined) {
        return cell.m;
      }
      return null;
    }
    return cell;
  }

private async fetchFormulaData(formulaId: string): Promise<any> {
    try {
      // 使用FormulaApi服务
      const response = await firstValueFrom(this.formulaApi.getFormula(formulaId));

      if (response && response.code === 200 && response.data) {
        const formulaDetail = response.data;
        return {
          formulaId: formulaDetail.id,
          formulaCode: formulaDetail.formulaCode,
          formulaName: formulaDetail.formulaName,
          formulaVersion: formulaDetail.formulaVersion,
          formulaRemark: formulaDetail.formulaRemark || '',
          materials: (formulaDetail.proportions || []).map((p: any) => ({
            id: p.id,                    // 配比记录ID（用于更新）
            materialId: p.materialId,    // 材料ID（必填）
            materialCode: p.materialCode, // 材料编码
            materialName: p.materialName, // 材料名称
            cost: p.cost || 0,           // 成本
            proportion: p.proportion || 0, // 配比
            equivalent: p.equivalent || 0  // 当量（如果有）
          }))
        };
      }
      return null;
    } catch (error) {
      this.message.error('获取配方数据失败，请重试');
      return Promise.reject(error);
    }
  }

// 从表格中提取配方数据
  private extractFormulaDataFromSheet(sheet: any): any[] {
    const formulaDataList: any[] = [];
    const sheetData = sheet.data || [];

    // 遍历所有配方列（从第4列开始，第0-3列是固定列）
    this.formulaColumnMap.forEach((colIndex, formulaId) => {
      // 获取列头（配方编号，在第0行）
      const formulaCode = this.getCellValue(sheetData, 0, colIndex) || '';

      // 提取该列的所有材料数据
      const materials: any[] = [];

      // 从第1行开始读取（第0行是表头）
      let rowIndex = 1;

      while (rowIndex < sheetData.length) {
        // 从第0-3列读取材料属性
        const materialCode = this.getCellValue(sheetData, rowIndex, 0);
        const materialName = this.getCellValue(sheetData, rowIndex, 1);
        const equivalent = this.getCellValue(sheetData, rowIndex, 2);
        const cost = this.getCellValue(sheetData, rowIndex, 3);

        // 跳过汇总行（备注、Total、Filler等所有汇总行）
        const materialCodeStr = materialCode ? String(materialCode).trim() : '';
        if (this.isSummaryRow(materialCodeStr)) {
          rowIndex++;
          continue;
        }

        // 从配方列读取配比
        const proportion = this.getCellValue(sheetData, rowIndex, colIndex);

        // 如果材料编码或配比存在，则认为有数据
        if (materialCode || proportion !== null) {
          // 从映射中获取materialId和proportionId
          const materialInfo = this.materialIdMap.get(formulaId)?.get(materialCodeStr);

          // 解析配比值
          const proportionValue = proportion !== null && proportion !== undefined ? parseFloat(String(proportion)) || 0 : 0;

          // 获取materialId：优先从materialIdMap获取，否则从materialCodeCache获取
          let materialId = materialInfo?.materialId;
          if (!materialId && materialCodeStr) {
            // 对于新创建的配方版本，materialIdMap可能为空，需要从materialCodeCache获取
            const cachedMaterial = this.getMaterialByCode(materialCodeStr);
            if (cachedMaterial) {
              materialId = cachedMaterial.id;
            }
          }

          // 只收集有配比值的材料（配比 > 0），过滤没有配比的原材料
          if (proportionValue > 0 && materialId) {
            const material: any = {
              materialCode: materialCodeStr,
              materialName: materialName ? String(materialName).trim() : '',
              equivalent: equivalent ? parseFloat(String(equivalent)) || 0 : 0,
              cost: cost ? parseFloat(String(cost)) || 0 : 0,
              proportion: proportionValue,
              materialId,                                 // 材料ID（优先从映射获取，否则从缓存获取）
              proportionId: materialInfo?.proportionId   // 配比记录ID（从映射中获取，新配方为undefined）
            };

            materials.push(material);
          }
        } else {
          // 如果材料编码和配比都为空，停止读取
          break;
        }

        rowIndex++;
      }

      let formulaRemark = '';
      if (this.summaryRowIndices.remark >= 0) {
        const remarkValue = this.getCellValue(sheetData, this.summaryRowIndices.remark, colIndex);
        formulaRemark = remarkValue ? String(remarkValue).trim() : '';
      }

      if (materials.length > 0) {
        formulaDataList.push({
          formulaId,
          formulaCode,
          materials,
          formulaRemark
        });
      }
    });

    return formulaDataList;
  }

// 更新配方材料数据（使用FormulaApi服务）
  private async updateFormulaMaterials(formulaId: any, materials: any[], formulaRemark?: string): Promise<void> {
    try {
      // 先获取配方基本信息
      const formulaDetail = await firstValueFrom(this.formulaApi.getFormula(formulaId));
      if (!formulaDetail || formulaDetail.code !== 200 || !formulaDetail.data) {
        return Promise.reject(new Error('获取配方信息失败'));
      }

      // 构建FormulaBo对象
      const formulaBo: FormulaBo = {
        id: formulaId,
        formulaName: formulaDetail.data.formulaName || '',
        formulaCode: formulaDetail.data.formulaCode || '',
        formulaRemark: formulaRemark || '',
        proportions: materials
          .filter(m => m.materialId && m.proportion !== undefined)  // 过滤掉无效数据
          .map(m => ({
            id: m.proportionId,           // 配比记录ID（如果有，用于更新；没有则新增）
            materialId: m.materialId,     // 材料ID（必填）
            materialName: m.materialName, // 材料名称（可选）
            proportion: m.proportion,      // 配比（必填）
            remark: m.remark || ''       // 备注（可选）
          }))
      };

      // 调用更新接口（使用FormulaApi服务，使用firstValueFrom）
      await firstValueFrom(this.formulaApi.updateFormula(formulaBo));
    } catch (error) {
      return Promise.reject(error);
    }
  }

private validateFormulaData(formulaDataList: any[]): { valid: boolean; message: string } {
    for (const formulaData of formulaDataList) {
      if (!formulaData.materials || formulaData.materials.length === 0) {
        return { valid: false, message: `配方 ${formulaData.formulaCode} 没有材料数据` };
      }

      for (const material of formulaData.materials) {
        if (!material.materialId) {
          console.log(`材料ID=${material.materialId}, 材料编码=${material.materialCode}, 材料名称=${material.materialName}`);
          return { valid: false, message: `配方 ${formulaData.formulaCode} 中存在无效的材料ID` };
        }

        if (material.proportion === undefined || material.proportion === null) {
          return { valid: false, message: `配方 ${formulaData.formulaCode} 中材料 ${material.materialCode} 的配比不能为空` };
        }

        if (material.proportion < 0 || material.proportion > 100) {
          return { valid: false, message: `配方 ${formulaData.formulaCode} 中材料 ${material.materialCode} 的配比必须在0-100之间` };
        }
      }

      if (formulaData.formulaRemark && formulaData.formulaRemark.length > 500) {
        return { valid: false, message: `配方 ${formulaData.formulaCode} 的备注不能超过500个字符` };
      }
    }

    return { valid: true, message: '' };
  }

private createNewVersionNode(parentNode: any, tempId: string, defaultName: string): any {
    // 获取父节点的配方信息
    const parentData = parentNode.data || {};
    const formulaName = parentData.formulaName || parentNode.name || '';
    const formulaCode = parentData.formulaCode || parentData.modelCode || parentNode.name || '';

    return {
      type: 'formula',
      id: tempId,
      name: defaultName,
      baseFormulaId: parentNode.type === 'formula' ? parentNode.id : null,
      data: {
        id: null,
        formulaName,
        formulaCode,
        formulaVersion: defaultName,
        baseFormulaId: parentNode.type === 'formula' ? parentNode.id : null,
        proportions: [],
        status: 0
      },
      status: 0,
      children: undefined,
      _isNew: true,
      _isEditing: false
    };
  }

private generateDefaultVersionName(parentNode: any, parentType: string): string {
    if (parentType === 'model') {
      // 配方型号节点：版本1、版本2...
      const siblings = parentNode.children || [];
      const versionNum = siblings.length + 1;
      return `版本${versionNum}`;
    } else {
      // 配方版本节点：父版本名称-1、-2...
      const parentName = parentNode.name || '';
      const siblings = parentNode.children || [];
      const subVersionNum = siblings.length + 1;
      return `${parentName}-${subVersionNum}`;
    }
  }

private addNodeToTree(parentNode: any, newNode: any): void {
    if (!parentNode.children) {
      parentNode.children = [];
    }
    parentNode.children.push(newNode);
    this.cdr.markForCheck();
  }

private async addNewVersionToSheet(node: any): Promise<void> {
    if (node?._sheetAdding) {
      return;
    }
    node._sheetAdding = true;
    const prevSuppress = this.suppressSheetUpdated;
    this.suppressSheetUpdated = true;
    try {
      if (this.sheetUpdatedDebounceTimer) {
        clearTimeout(this.sheetUpdatedDebounceTimer);
        this.sheetUpdatedDebounceTimer = null;
      }

      // 确保Luckysheet已初始化
      if (!this.luckysheetInstance) {
        await this.initLuckysheet(null);
      }

      // 入口同步修复：清除内容后立即新增版本会跳过 onSheetUpdated 防抖；
      // 此处同步恢复标题行、校准汇总行索引，避免新列插入与材料行错位。
      this.ensureHeaderRowExists();
      this.syncSummaryRowIndicesFromSheet();

      const existingColIndex = this.formulaColumnMap.get(node.id);
      if (existingColIndex !== undefined) {
        if (typeof luckysheet !== 'undefined' && luckysheet) {
          luckysheet.setCellValue(0, existingColIndex, node.name, null, { sheetId: 0 });
          luckysheet.refresh();
        }
        this.selectedFormulas.add(node.id);
        if (!this.materialIdMap.has(node.id)) {
          this.materialIdMap.set(node.id, new Map());
        }
        return;
      }

      // 获取当前列索引
      const sheet = luckysheet.getSheet(0);
      let currentColCount = 4;
      if (sheet && sheet.data && sheet.data[0]) {
        // 防御性：使用 getCellValue 读取真实值，避免「清除内容」后残留的
        // { ct: {...} } 空对象被 truthy 判断误判为有值列。
        for (let i = sheet.data[0].length - 1; i >= 0; i--) {
          const v = this.getCellValue(sheet.data, 0, i);
          if (v !== null && v !== undefined && String(v).trim() !== '') {
            currentColCount = i + 1;
            break;
          }
        }
      }
      const newColIndex = currentColCount;

      // 插入新列
      luckysheet.insertColumn(newColIndex, 1, { sheetId: 0 });

      // 设置列头
      luckysheet.setCellValue(0, newColIndex, node.name, null, { sheetId: 0 });

      // 记录映射关系
      this.formulaColumnMap.set(node.id, newColIndex);
      this.selectedFormulas.add(node.id);
      this.materialIdMap.set(node.id, new Map());

      // 刷新表格
      luckysheet.refresh();
    } catch (error) {
      this.message.error('添加表格列失败：' + (error as Error).message);
    } finally {
      node._sheetAdding = false;
      setTimeout(() => {
        this.suppressSheetUpdated = prevSuppress;
      }, 0);
    }
  }

private updateSheetColumnHeader(node: any): void {
    const colIndex = this.formulaColumnMap.get(node.id);
    if (colIndex !== undefined && typeof luckysheet !== 'undefined' && luckysheet) {
      luckysheet.setCellValue(0, colIndex, node.name, null, { sheetId: 0 });
      luckysheet.refresh();
    }
  }

private findParentNode(node: any): any {
    const findInTree = (nodes: any[], target: any): any => {
      for (const n of nodes) {
        if (n.children && n.children.some((child: any) => child.id === target.id)) {
          return n;
        }
        if (n.children) {
          const found = findInTree(n.children, target);
          if (found) return found;
        }
      }
      return null;
    };
    return findInTree(this.treeData, node);
  }

private collectNewNodes(): any[] {
    const newNodes: any[] = [];
    const collect = (nodes: any[]) => {
      nodes.forEach(node => {
        if (node._isNew) {
          newNodes.push(node);
        }
        if (node.children) {
          collect(node.children);
        }
      });
    };
    collect(this.treeData);
    return newNodes;
  }

private validateNewNodes(nodes: any[]): { valid: boolean; message: string } {
    for (const node of nodes) {
      if (!node.name || !node.name.trim()) {
        return { valid: false, message: '存在未命名的配方版本' };
      }

      // 检查同级节点名称重复
      const parentNode = this.findParentNode(node);
      if (parentNode && parentNode.children) {
        const duplicate = parentNode.children.find((sibling: any) =>
          sibling.id !== node.id && sibling.name === node.name
        );
        if (duplicate) {
          return { valid: false, message: `配方版本"${node.name}"与同级节点重复` };
        }
      }
    }
    return { valid: true, message: '' };
  }

private findModelNode(node: any): any {
    let currentNode = node;
    while (currentNode) {
      if (currentNode.type === 'model') {
        return currentNode;
      }
      currentNode = this.findParentNode(currentNode);
    }
    return null;
  }

private async createNewFormulaVersions(nodes: any[]): Promise<Map<string, number>> {
    const createdMap = new Map<string, number>(); // 临时ID -> 真实ID

    for (const node of nodes) {
      try {
        // 获取父节点信息
        const parentNode = this.findParentNode(node);
        if (!parentNode) {
          continue;
        }

        // 从表格中提取该配方的材料数据
        const proportions = this.extractProportionsForFormula(node.id);

        // 查找配方型号节点，获取 formulaModelId
        const modelNode = this.findModelNode(node);
        const formulaModelId = modelNode?.id;

        // 构建创建请求
        const createData: any = {
          formulaCode: node.data?.formulaCode || parentNode.data?.formulaCode || parentNode.name,
          formulaName: node.data?.formulaName || parentNode.data?.formulaName || parentNode.name,
          formulaVersion: node.name,
          formulaModelId,  // 配方型号ID
          proportions
        };

        // 如果父节点是配方版本节点，设置baseFormulaId
        if (parentNode.type === 'formula') {
          createData.baseFormulaId = typeof parentNode.id === 'string' && parentNode.id.startsWith('temp-')
            ? null
            : parentNode.id;
        }

        // 调用创建接口
        const result = await firstValueFrom(
          this.formulaApi.createFormula(createData)
        );

        if (result && result.code === 200 && result.data) {
          // 后端返回的是 R<Long>，result.data 直接就是配方ID
          const realId = result.data;
          const tempId = node.id;
          createdMap.set(tempId, realId);

          // 更新节点ID
          node.id = realId;
          if (node.data) {
            node.data.id = realId;
          }

          // 更新formulaColumnMap
          const colIndex = this.formulaColumnMap.get(tempId);
          if (colIndex !== undefined) {
            this.formulaColumnMap.delete(tempId);
            this.formulaColumnMap.set(realId, colIndex);
          }

          // 更新selectedFormulas
          this.selectedFormulas.delete(tempId);
          this.selectedFormulas.add(realId);

          // 更新materialIdMap
          const materialMap = this.materialIdMap.get(tempId);
          if (materialMap) {
            this.materialIdMap.delete(tempId);
            this.materialIdMap.set(realId, materialMap);
          }
        }
      } catch (error) {
        this.message.error(`创建配方版本"${node.name}"失败：${(error as Error).message}`);
        return Promise.reject(error);
      }
    }

    return createdMap;
  }

// 从表格中提取指定配方的材料配比数据
  private extractProportionsForFormula(formulaId: any): any[] {
    const proportions: any[] = [];

    try {
      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        return proportions;
      }

      const sheetData = sheet.data;
      const colIndex = this.formulaColumnMap.get(formulaId);
      if (colIndex === undefined) {
        return proportions;
      }

      // 从第1行开始读取（第0行是表头）
      for (let rowIndex = 1; rowIndex < sheetData.length; rowIndex++) {
        const materialCode = this.getCellValue(sheetData, rowIndex, 0);
        const materialName = this.getCellValue(sheetData, rowIndex, 1);
        const proportion = this.getCellValue(sheetData, rowIndex, colIndex);

        // 跳过汇总行
        const materialCodeStr = materialCode ? String(materialCode).trim() : '';
        if (materialCodeStr === 'total' || materialCodeStr === 'wax' ||
            materialCodeStr === 'filler' || materialCodeStr === 'eoh' ||
            materialCodeStr === 'cr' || materialCodeStr === 'cost' ||
            materialCodeStr === 'liquidTotal') {
          continue;
        }

        // 如果材料编码为空，停止读取
        if (!materialCodeStr) {
          break;
        }

        // 解析配比值
        const proportionValue = proportion !== null && proportion !== undefined
          ? parseFloat(String(proportion)) || 0
          : 0;

        // 只收集有配比值的材料
        if (proportionValue > 0) {
          // 从materialCodeCache获取materialId
          const cachedMaterial = this.getMaterialByCode(materialCodeStr);
          if (cachedMaterial) {
            proportions.push({
              materialId: cachedMaterial.id,
              materialName: materialName ? String(materialName).trim() : cachedMaterial.materialName,
              proportion: proportionValue
            });
          }
        }
      }
    } catch (error) {
      console.error('提取配方材料数据失败:', error);
    }

    return proportions;
  }

private clearNewNodeFlags(): void {
    const clear = (nodes: any[]) => {
      nodes.forEach(node => {
        if (node._isNew) {
          node._isNew = false;
        }
        if (node._isEditing) {
          node._isEditing = false;
        }
        if (node.children) {
          clear(node.children);
        }
      });
    };
    clear(this.treeData);
  }

private removeEmptyMaterialRows(deletedColIndex: number): void {
    try {
      if (!this.isLuckysheetReady()) {
        return;
      }

      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        return;
      }

      const sheetData = sheet.data;

      // 获取当前仍然存在的配方列索引（第4列开始），并处理因为删除列导致的索引偏移
      const formulaColIndices = Array.from(new Set(
        Array.from(this.formulaColumnMap.values())
          .filter(colIdx => colIdx !== deletedColIndex)
          .map(colIdx => (colIdx > deletedColIndex ? colIdx - 1 : colIdx))
          .filter(colIdx => colIdx >= 4)
      ));

      // 从第1行开始检查（第0行是表头）
      for (let rowIndex = sheetData.length - 1; rowIndex >= 1; rowIndex--) {
        const row = sheetData[rowIndex];
        if (!row) {
          continue;
        }

        // 跳过汇总行（所有8个汇总行标识，含备注行）
        const firstColValue = this.getCellValue(sheetData, rowIndex, 0);
        if (this.isSummaryRow(firstColValue)) {
          continue;
        }

        // 检查该行在所有配方列中是否都没有配比值
        let hasProportion = false;
        for (const colIdx of formulaColIndices) {
          const cellValue = this.getCellValue(sheetData, rowIndex, colIdx);
          if (cellValue !== null && cellValue !== undefined && cellValue !== '' && cellValue !== 0) {
            hasProportion = true;
            break;
          }
        }

        // 检查基础列是否存在数据
        const hasBaseData = [0, 1, 2, 3].some(colIdx => {
          const value = this.getCellValue(sheetData, rowIndex, colIdx);
          return value !== null && value !== undefined && String(value).trim() !== '';
        });

        // 如果没有配比值且存在基础信息，则清空该行
        if (!hasProportion && hasBaseData) {
          try {
            // 清空基础列
            for (let baseCol = 0; baseCol <= 3; baseCol++) {
              luckysheet.setCellValue(rowIndex, baseCol, '', null, { sheetId: 0 });
            }
            // 清空剩余配方列（若还有其他配方列存在）
            for (const colIdx of formulaColIndices) {
              luckysheet.setCellValue(rowIndex, colIdx, '', null, { sheetId: 0 });
            }
          } catch (_e) {
            // 清空行失败，继续处理下一行
          }
        }
      }

      // 删除中间的空行（从后往前删除，避免索引偏移问题）
      this.removeMiddleEmptyRows();

      if (typeof luckysheet.refresh === 'function') {
        luckysheet.refresh();
      }
    } catch (error) {
      // 移除空行失败，静默处理
    }
  }

  /**
   * 删除原材料区域中间的空行，将数据行上移填补空隙
   */
  private removeMiddleEmptyRows(): void {
    try {
      if (!this.isLuckysheetReady()) {
        return;
      }

      const sheet = luckysheet.getSheet(0);
      if (!sheet || !sheet.data) {
        return;
      }

      const sheetData = sheet.data;
      const totalCols = sheetData[0]?.length || 4;

      // 找到汇总行的起始位置
      const summaryStartIndex = this.getSummaryRowStartIndex();
      if (summaryStartIndex <= 0) {
        return; // 没有汇总行，不处理
      }

      // 收集原材料区域内的所有非空行数据（第1行到汇总行之前）
      const materialRows: Array<{ rowIndex: number; rowData: any[] }> = [];

      for (let rowIndex = 1; rowIndex < summaryStartIndex; rowIndex++) {
        const row = sheetData[rowIndex];
        if (!row) continue;

        // 检查该行是否有数据
        let hasData = false;
        for (let colIdx = 0; colIdx < totalCols; colIdx++) {
          const cellValue = this.getCellValue(sheetData, rowIndex, colIdx);
          if (cellValue !== null && cellValue !== undefined && String(cellValue).trim() !== '') {
            hasData = true;
            break;
          }
        }

        if (hasData) {
          // 复制该行数据
          const rowData: any[] = [];
          for (let colIdx = 0; colIdx < totalCols; colIdx++) {
            rowData.push(this.getCellValue(sheetData, rowIndex, colIdx));
          }
          materialRows.push({ rowIndex, rowData });
        }
      }

      // 如果没有材料行，清空所有原材料区域
      if (materialRows.length === 0) {
        for (let rowIndex = 1; rowIndex < summaryStartIndex; rowIndex++) {
          for (let colIdx = 0; colIdx < totalCols; colIdx++) {
            luckysheet.setCellValue(rowIndex, colIdx, '', null, { sheetId: 0 });
          }
        }
        return;
      }

      // 将材料行数据上移，填补空行
      let targetRowIndex = 1;
      for (const material of materialRows) {
        if (targetRowIndex !== material.rowIndex) {
          for (let colIdx = 0; colIdx < totalCols; colIdx++) {
            const value = material.rowData[colIdx];
            luckysheet.setCellValue(targetRowIndex, colIdx, value ?? '', null, { sheetId: 0 });
          }
        }
        targetRowIndex++;
      }

      // 清空剩余的原材料区域行
      for (let rowIndex = targetRowIndex; rowIndex < summaryStartIndex; rowIndex++) {
        for (let colIdx = 0; colIdx < totalCols; colIdx++) {
          luckysheet.setCellValue(rowIndex, colIdx, '', null, { sheetId: 0 });
        }
      }

    } catch (error) {
      console.error('整理原材料行失败:', error);
    }
  }

  private isFormulaProportionSum100(materials: any[]): boolean {
    const total = (materials || []).reduce((sum, m) => sum + (Number(m?.proportion) || 0), 0);
    return Math.abs(total - 100) < 0.01;
  }

  private confirmContinueWhenProportionInvalid(): Promise<boolean> {
    return new Promise(resolve => {
      this.modalService.confirm({
        nzTitle: '提示',
        nzContent: '配方版本比例不正确，请仔细检查',
        nzOkText: '确认',
        nzCancelText: '取消',
        nzOkType: 'primary',
        nzOnOk: () => resolve(true),
        nzOnCancel: () => resolve(false)
      });
    });
  }

  private scheduleFullSummaryRecalc(): void {
    try {
      if (this.summaryRecalcDebounceTimer) {
        clearTimeout(this.summaryRecalcDebounceTimer);
      }

      this.summaryRecalcDebounceTimer = setTimeout(async () => {
        this.summaryRecalcDebounceTimer = null;
        if (!this.isLuckysheetReady()) {
          return;
        }

        const prevSuppress = this.suppressSheetUpdated;
        this.suppressSheetUpdated = true;
        try {
          if (this.formulaColumnMap.size > 0) {
            await this.updateSummaryRows();
          } else {
            this.clearSummaryRows();
          }
          this.lastSummaryUpdateTime = Date.now();
        } finally {
          setTimeout(() => {
            this.suppressSheetUpdated = prevSuppress;
          }, 0);
        }
      }, this.SUMMARY_RECALC_DEBOUNCE_DELAY);
    } catch {
      // 静默处理
    }
  }

}
