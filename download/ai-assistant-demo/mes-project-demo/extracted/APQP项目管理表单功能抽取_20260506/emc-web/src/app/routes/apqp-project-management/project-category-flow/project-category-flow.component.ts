import { ChangeDetectionStrategy, ChangeDetectorRef, Component, HostListener, NgZone, OnInit } from '@angular/core';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { ProjectCategoryFlowService } from './project-category-flow.service';
import { FormPreviewModalComponent } from './form-preview-modal/form-preview-modal.component';
import {
  ProjectCategoryVO,
  StageConfigVO,
  StageFormVO,
  FormTemplateVO,
  UpdateStageConfigDTO
} from './interface';

/**
 * 项目分类与流程配置组件
 * 对接后端 /api/emc-apqp/project-category-config 接口
 */
@Component({
  selector: 'app-project-category-flow',
  templateUrl: './project-category-flow.component.html',
  styleUrls: ['./project-category-flow.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProjectCategoryFlowComponent implements OnInit {
  // 项目分类列表
  projectCategories: ProjectCategoryVO[] = [];
  // 当前选中的项目分类索引
  activeProjectIndex = 0;
  // 更多菜单打开的项目索引
  openMenuIndex: number | null = null;
  // 当前项目的阶段配置
  stageConfigs: StageConfigVO[] = [];
  // 加载状态
  loading = false;
  stageLoading = false;

  // 项目分类弹窗
  projectModalVisible = false;
  projectModalTitle = '新建项目分类';
  projectModalMode: 'create' | 'edit' = 'create';
  editingProjectId = '';
  projectForm = { categoryName: '' };
  projectFormError = '';

  // 阶段弹窗
  stageModalVisible = false;
  stageModalTitle = '添加流程阶段';
  stageModalMode: 'create' | 'edit' = 'create';
  editingStageId = '';
  stageForm = { stageName: '' };
  stageFormError = '';

  // 添加表单模板弹窗
  templateModalVisible = false;
  currentStageId = '';
  selectedFilter = '全部';
  searchKeyword = '';
  selectedTemplates = new Set<string>();

  // 模板池数据（完整数据，用于统计）
  allTemplates: FormTemplateVO[] = [];
  // 模板池数据（当前显示的数据）
  templatePool: FormTemplateVO[] = [];
  // 模板分组
  templateGroups = ['第一阶段', '第二阶段', '第三阶段', '第四阶段', '第五阶段'];

  /** 仅前端移除、待「更新配置」同步的 stage-form 关联 id（切换分类或保存成功后会清空） */
  private readonly locallyRemovedFormRefIds = new Set<string>();

  constructor(
    private message: NzMessageService,
    private modal: NzModalService,
    private cdr: ChangeDetectorRef,
    private ngZone: NgZone,
    private projectCategoryFlowService: ProjectCategoryFlowService
  ) {}

  ngOnInit(): void {
    this.loadCategories();
    this.loadTemplatePool();
  }

  // 监听文档点击事件关闭菜单
  @HostListener('document:click')
  onDocumentClick(): void {
    // 只有当菜单打开且没有弹窗显示时才处理
    if (this.openMenuIndex !== null && !this.projectModalVisible && !this.stageModalVisible && !this.templateModalVisible) {
      this.openMenuIndex = null;
      this.cdr.markForCheck();
    }
  }

  // TrackBy functions for performance optimization
  trackByProjectId(index: number, project: ProjectCategoryVO): string {
    return project.id;
  }

  trackByStageId(index: number, stage: StageConfigVO): string {
    return stage.id;
  }

  trackByTemplateId(index: number, template: FormTemplateVO | StageFormVO): string {
    return template.id;
  }

  trackByFilterGroup(index: number, group: string): string {
    return group;
  }

  // 加载项目分类列表
  loadCategories(reloadStageConfig: boolean = true): void {
    this.loading = true;
    const currentCategoryId = this.activeProject?.id;
    this.projectCategoryFlowService.listCategories({}).subscribe({
      next: (data) => {
        this.projectCategories = data;
        this.loading = false;
        if (this.projectCategories.length > 0 && this.activeProjectIndex < this.projectCategories.length) {
          const newCategoryId = this.projectCategories[this.activeProjectIndex].id;
          // 只有当选中的分类变化或明确要求重新加载时才加载流程配置
          if (reloadStageConfig || currentCategoryId !== newCategoryId) {
            this.loadStageConfig(newCategoryId);
          }
        } else {
          this.stageConfigs = [];
        }
        this.cdr.detectChanges();
      },
      error: () => {
        this.loading = false;
        this.message.error('加载项目分类失败');
        this.cdr.detectChanges();
      }
    });
  }

  // 加载流程配置
  loadStageConfig(categoryId: string): void {
    this.stageLoading = true;
    this.projectCategoryFlowService.getStageConfig(categoryId).subscribe({
      next: (data) => {
        this.stageConfigs = this.applyPendingRemovalFilter(data);
        this.recalculateDisplayedFormOrdersAndSequences();
        this.stageLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.stageLoading = false;
        this.message.error('加载流程配置失败');
        this.cdr.detectChanges();
      }
    });
  }

  // 加载表单模板池
  loadTemplatePool(): void {
    this.projectCategoryFlowService.getFormTemplatePool().subscribe({
      next: (data) => {
        this.allTemplates = data;
        this.templatePool = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.message.error('加载表单模板池失败');
      }
    });
  }

  // 获取当前选中的项目分类
  get activeProject(): ProjectCategoryVO | null {
    return this.projectCategories[this.activeProjectIndex] || null;
  }

  // 获取当前项目的阶段列表
  get activeStages(): StageConfigVO[] {
    return this.stageConfigs;
  }

  // 计算项目分类的表单模板数量
  getTemplateCount(project: ProjectCategoryVO): number {
    return project.formTemplateCount || 0;
  }

  // 选择项目分类
  selectProject(index: number): void {
    this.activeProjectIndex = index;
    this.locallyRemovedFormRefIds.clear();
    this.closeAllMenus();
    if (this.projectCategories[index]) {
      this.loadStageConfig(this.projectCategories[index].id);
    }
    this.cdr.detectChanges();
  }

  // 切换更多菜单
  toggleMenu(index: number, event: Event): void {
    event.stopPropagation();
    this.openMenuIndex = this.openMenuIndex === index ? null : index;
    this.cdr.detectChanges();
  }

  // 关闭所有菜单（内部调用，不触发变更检测）
  closeAllMenus(): void {
    this.openMenuIndex = null;
  }

  // 启用/停用项目分类
  toggleProjectStatus(index: number): void {
    const project = this.projectCategories[index];
    if (!project.enabled) {
      // 启用
      this.projectCategoryFlowService.enableCategory(project.id).subscribe({
        next: () => {
          this.message.success('启用成功');
          this.loadCategories(false);
        },
        error: (err) => {
          this.message.warning(err.error?.message || '请先完成流程配置后再启用');
        }
      });
    } else {
      // 停用
      this.modal.confirm({
        nzTitle: '确认停用',
        nzContent: '停用则新建项目时不再支持选择此分类，您确定要停用？',
        nzOnOk: () => {
          this.projectCategoryFlowService.disableCategory(project.id).subscribe({
            next: () => {
              this.message.success('停用成功');
              this.loadCategories(false);
            },
            error: (err) => {
              this.message.error(err.error?.message || '停用失败');
            }
          });
        }
      });
    }
    this.closeAllMenus();
  }

  // 打开新建项目分类弹窗
  openCreateProjectModal(): void {
    this.projectModalMode = 'create';
    this.projectModalTitle = '新建项目分类';
    this.projectForm = { categoryName: '' };
    this.projectFormError = '';
    this.editingProjectId = '';
    this.projectModalVisible = true;
    this.cdr.detectChanges();
  }

  // 打开编辑项目分类弹窗
  openEditProjectModal(index: number): void {
    this.projectModalMode = 'edit';
    this.projectModalTitle = '编辑项目分类';
    this.projectForm = { categoryName: this.projectCategories[index].categoryName };
    this.projectFormError = '';
    this.editingProjectId = this.projectCategories[index].id;
    this.closeAllMenus();
    this.projectModalVisible = true;
    this.cdr.detectChanges();
  }

  // 关闭项目分类弹窗
  closeProjectModal(): void {
    this.projectModalVisible = false;
    this.cdr.detectChanges();
  }

  // 验证项目分类名称
  validateProjectName(): string {
    const name = (this.projectForm.categoryName || '').trim();
    if (!name) return '项目分类不能为空';
    if (name.length > 30) return '项目分类不超过30字';
    return '';
  }

  // 项目分类名称输入变化
  onProjectNameChange(): void {
    this.projectFormError = this.validateProjectName();
  }

  // 保存项目分类
  saveProject(): void {
    this.projectFormError = this.validateProjectName();
    if (this.projectFormError) return;

    const trimmedName = (this.projectForm.categoryName || '').trim();
    if (this.projectModalMode === 'edit') {
      this.projectCategoryFlowService.updateCategory(this.editingProjectId, { categoryName: trimmedName }).subscribe({
        next: () => {
          this.message.success('已更新');
          this.closeProjectModal();
          this.loadCategories(false); // 编辑时不重新加载流程配置
        },
        error: (err) => {
          this.projectFormError = err.error?.message || '更新失败';
          this.cdr.detectChanges();
        }
      });
    } else {
      this.projectCategoryFlowService.createCategory({ categoryName: trimmedName }).subscribe({
        next: () => {
          this.message.success('已新建');
          this.closeProjectModal();
          this.activeProjectIndex = 0;
          this.loadCategories(true); // 新建时需要加载新分类的流程配置
        },
        error: (err) => {
          this.projectFormError = err.error?.message || '创建失败';
          this.cdr.detectChanges();
        }
      });
    }
  }

  /** 仅「未与产品分类绑定」且「已停用」时允许删除 */
  canDeleteProjectCategory(project: ProjectCategoryVO): boolean {
    if (project.productCategoryBound === true) {
      return false;
    }
    return !project.enabled;
  }

  deleteProjectDisabledReason(project: ProjectCategoryVO): string {
    if (project.productCategoryBound === true) {
      return '该项目分类已与产品分类绑定，请先在「产品分类管理」中解除绑定';
    }
    if (project.enabled) {
      return '请先停用项目分类后再删除';
    }
    return '';
  }

  // 删除项目分类
  deleteProject(index: number): void {
    const project = this.projectCategories[index];
    if (!this.canDeleteProjectCategory(project)) {
      this.message.warning(this.deleteProjectDisabledReason(project), { nzDuration: 5000 });
      this.closeAllMenus();
      return;
    }
    this.modal.confirm({
      nzTitle: '确认删除',
      nzContent: `确认删除：${project.categoryName}？`,
      nzOnOk: () => {
        this.projectCategoryFlowService.deleteCategory(project.id).subscribe({
          next: () => {
            this.message.success('删除成功');
            if (this.activeProjectIndex >= this.projectCategories.length - 1) {
              this.activeProjectIndex = Math.max(0, this.projectCategories.length - 2);
            }
            this.loadCategories();
          },
          error: (err) => {
            this.message.warning(err.error?.message || '已被项目使用的项目分类不允许删除', { nzDuration: 5000 });
          }
        });
      }
    });
    this.closeAllMenus();
  }

  // 打开新建阶段弹窗
  openCreateStageModal(): void {
    this.stageModalMode = 'create';
    this.stageModalTitle = '添加流程阶段';
    this.stageForm = { stageName: '' };
    this.stageFormError = '';
    this.editingStageId = '';
    this.stageModalVisible = true;
  }

  // 打开编辑阶段弹窗
  openEditStageModal(index: number): void {
    this.stageModalMode = 'edit';
    this.stageModalTitle = '编辑流程阶段';
    this.stageForm = { stageName: this.activeStages[index].stageName };
    this.stageFormError = '';
    this.editingStageId = this.activeStages[index].id;
    this.stageModalVisible = true;
  }

  // 验证阶段名称
  validateStageName(): string {
    const name = (this.stageForm.stageName || '').trim();
    if (!name) return '流程阶段名称不能为空';
    if (name.length > 30) return '流程阶段名称不超过30字';
    return '';
  }

  // 阶段名称输入变化
  onStageNameChange(): void {
    this.stageFormError = this.validateStageName();
  }

  // 保存阶段
  saveStage(): void {
    this.stageFormError = this.validateStageName();
    if (this.stageFormError) return;

    const trimmedName = (this.stageForm.stageName || '').trim();
    const categoryId = this.activeProject?.id;
    if (!categoryId) {
      this.message.error('请选择项目分类');
      return;
    }
    if (this.stageModalMode === 'edit') {
      this.projectCategoryFlowService.updateStage(this.editingStageId, { stageName: trimmedName }).subscribe({
        next: () => {
          this.message.success('已更新');
          this.stageModalVisible = false;
          this.loadStageConfig(categoryId);
        },
        error: (err) => {
          this.stageFormError = err.error?.message || '更新失败';
          this.cdr.detectChanges();
        }
      });
    } else {
      this.projectCategoryFlowService.addStage(categoryId, { stageName: trimmedName }).subscribe({
        next: () => {
          this.message.success('已添加阶段');
          this.stageModalVisible = false;
          this.loadStageConfig(categoryId);
          this.loadCategories(); // 刷新表单模板数量
        },
        error: (err) => {
          this.stageFormError = err.error?.message || '添加失败';
          this.cdr.detectChanges();
        }
      });
    }
  }

  // 删除阶段
  deleteStage(index: number): void {
    const stage = this.activeStages[index];
    const categoryId = this.activeProject?.id;
    if (!categoryId) {
      this.message.error('请选择项目分类');
      return;
    }
    this.modal.confirm({
      nzTitle: '确认删除',
      nzContent: `确认删除阶段：${stage.stageName}？`,
      nzOnOk: () => {
        this.projectCategoryFlowService.deleteStage(stage.id).subscribe({
          next: () => {
            this.message.success('删除成功');
            this.loadStageConfig(categoryId);
            this.loadCategories(); // 刷新表单模板数量
          },
          error: (err) => {
            this.message.warning(err.error?.message || '此项目分类已被使用，不支持删除');
          }
        });
      }
    });
  }

  // 打开添加表单模板弹窗
  openTemplateModal(stageIndex: number): void {
    this.currentStageId = this.activeStages[stageIndex].id;
    this.selectedTemplates.clear();
    this.selectedFilter = '全部';
    this.searchKeyword = '';
    this.templateModalVisible = true;
  }

  // 获取过滤后的模板列表
  get filteredTemplates(): FormTemplateVO[] {
    let result = this.templatePool;
    if (this.searchKeyword.trim()) {
      const keyword = this.searchKeyword.trim().toLowerCase();
      result = result.filter(t => t.formName.toLowerCase().includes(keyword));
    }
    return result;
  }

  // 获取分组统计（基于完整数据）
  getGroupCount(group: string): number {
    if (group === '全部') return this.allTemplates.length;
    return this.allTemplates.filter(t => t.stageGroup === group).length;
  }

  // 选择分组（前端过滤，不调用后端API）
  selectFilter(group: string): void {
    this.selectedFilter = group;
    if (group === '全部') {
      this.templatePool = this.allTemplates;
    } else {
      this.templatePool = this.allTemplates.filter(t => t.stageGroup === group);
    }
    this.cdr.detectChanges();
  }

  // 切换模板选择
  toggleTemplateSelection(template: FormTemplateVO): void {
    if (this.selectedTemplates.has(template.id)) {
      this.selectedTemplates.delete(template.id);
    } else {
      this.selectedTemplates.add(template.id);
    }
    this.cdr.detectChanges();
  }

  // 全选/反选
  toggleSelectAll(): void {
    const filtered = this.filteredTemplates;
    const allSelected = filtered.every(t => this.selectedTemplates.has(t.id));
    if (allSelected) {
      filtered.forEach(t => this.selectedTemplates.delete(t.id));
    } else {
      filtered.forEach(t => this.selectedTemplates.add(t.id));
    }
    this.cdr.detectChanges();
  }

  // 是否全选
  get isAllSelected(): boolean {
    const filtered = this.filteredTemplates;
    return filtered.length > 0 && filtered.every(t => this.selectedTemplates.has(t.id));
  }

  // 确认添加模板
  confirmAddTemplates(): void {
    if (this.selectedTemplates.size === 0) {
      this.message.info('未选择新模板');
      return;
    }

    const formTplIds = Array.from(this.selectedTemplates);
    const categoryId = this.activeProject?.id;
    if (!categoryId) {
      this.message.error('请选择项目分类');
      return;
    }
    this.projectCategoryFlowService.addFormTemplates(this.currentStageId, { formTplIds }).subscribe({
      next: () => {
        this.message.success(`已添加 ${formTplIds.length} 个模板`);
        this.templateModalVisible = false;
        this.loadStageConfig(categoryId);
        this.loadCategories(); // 刷新表单模板数量
      },
      error: (err) => {
        this.message.error(err.error?.message || '添加失败');
      }
    });
  }

  // 预览模板
  previewTemplate(template: StageFormVO | FormTemplateVO): void {
    // 获取formTplId：StageFormVO有formTplId，FormTemplateVO用id
    const formTplId = (template as StageFormVO).formTplId || template.id;

    this.modal.create({
      nzTitle: null,
      nzContent: FormPreviewModalComponent,
      nzWidth: '80vw',
      nzStyle: { top: '5vh' },
      nzBodyStyle: { padding: '0', height: 'calc(90vh - 55px)', overflow: 'hidden' },
      nzFooter: null,
      nzClosable: false,
      nzMaskClosable: true,
      nzData: {
        formTplId,
        formName: template.formName,
        fileCode: template.fileCode,
        tplVersion: template.tplVersion
      }
    });
  }

  // 移除模板
  removeTemplate(stageIndex: number, itemIndex: number): void {
    const stage = this.stageConfigs[stageIndex];
    const item = stage?.forms[itemIndex];
    if (!item?.id) {
      return;
    }
    this.locallyRemovedFormRefIds.add(item.id);
    // 替换 forms / stageConfigs 引用，避免 OnPush + nz-table 对原地 splice 不刷新
    const newForms = stage.forms.filter((_, i) => i !== itemIndex);
    this.stageConfigs = this.stageConfigs.map((s, si) => (si === stageIndex ? { ...s, forms: newForms } : s));
    this.recalculateDisplayedFormOrdersAndSequences();
    this.message.info('已从界面移除，请点击「更新配置」同步到服务器');
    this.cdr.detectChanges();
  }

  // 上移模板
  moveTemplateUp(stageIndex: number, itemIndex: number): void {
    if (itemIndex <= 0) return;
    const item = this.activeStages[stageIndex].forms[itemIndex];
    const categoryId = this.activeProject?.id;
    if (!categoryId) {
      this.message.error('请选择项目分类');
      return;
    }
    this.projectCategoryFlowService.moveFormTemplate(item.id, 'up').subscribe({
      next: () => {
        this.loadStageConfig(categoryId);
      },
      error: (err) => {
        this.message.error(err.error?.message || '移动失败');
      }
    });
  }

  // 下移模板
  moveTemplateDown(stageIndex: number, itemIndex: number): void {
    const items = this.activeStages[stageIndex].forms;
    if (itemIndex >= items.length - 1) return;
    const item = items[itemIndex];
    const categoryId = this.activeProject?.id;
    if (!categoryId) {
      this.message.error('请选择项目分类');
      return;
    }
    this.projectCategoryFlowService.moveFormTemplate(item.id, 'down').subscribe({
      next: () => {
        this.loadStageConfig(categoryId);
      },
      error: (err) => {
        this.message.error(err.error?.message || '移动失败');
      }
    });
  }

  // 计算跨阶段序号
  getGlobalIndex(stageIndex: number, itemIndex: number): number {
    // 使用后端返回的sequenceNumber
    const form = this.activeStages[stageIndex]?.forms[itemIndex];
    return form?.sequenceNumber || (itemIndex + 1);
  }

  // 更新配置
  updateConfig(): void {
    const categoryId = this.activeProject?.id;
    if (!categoryId) {
      this.message.error('请选择项目分类');
      return;
    }
    if (this.stageConfigs.length === 0) {
      this.message.warning('暂无流程配置可更新');
      return;
    }
    const dto = this.buildUpdateStageConfigDto();
    this.projectCategoryFlowService.updateStageConfig(categoryId, dto).subscribe({
      next: () => {
        this.locallyRemovedFormRefIds.clear();
        this.message.success('配置已更新');
        this.loadStageConfig(categoryId);
        this.loadCategories(false);
      },
      error: (err) => {
        this.message.error(err.error?.message || '更新配置失败');
      }
    });
  }

  /** 网络刷新后仍保持用户未提交的「移除」操作 */
  private applyPendingRemovalFilter(stages: StageConfigVO[]): StageConfigVO[] {
    return stages.map(s => ({
      ...s,
      forms: s.forms.filter(f => !this.locallyRemovedFormRefIds.has(f.id))
    }));
  }

  /** 按阶段顺序重算 formOrder、跨阶段 sequenceNumber，与列表展示一致 */
  private recalculateDisplayedFormOrdersAndSequences(): void {
    const sorted = [...this.stageConfigs].sort((a, b) => a.stageOrder - b.stageOrder);
    let seq = 1;
    for (const stage of sorted) {
      stage.forms.forEach((f, i) => {
        f.formOrder = i + 1;
        f.sequenceNumber = seq++;
      });
    }
  }

  private buildUpdateStageConfigDto(): UpdateStageConfigDTO {
    const sorted = [...this.stageConfigs].sort((a, b) => a.stageOrder - b.stageOrder);
    return {
      stages: sorted.map(stage => ({
        id: stage.id,
        stageName: stage.stageName,
        stageOrder: stage.stageOrder,
        forms: stage.forms.map((f, fi) => ({
          id: f.id,
          formTplId: f.formTplId,
          formOrder: fi + 1
        }))
      }))
    };
  }
}
