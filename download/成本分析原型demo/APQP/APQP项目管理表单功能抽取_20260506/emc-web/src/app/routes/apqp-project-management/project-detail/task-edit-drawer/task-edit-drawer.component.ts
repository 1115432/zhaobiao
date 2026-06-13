import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  Inject,
  Input,
  OnInit,
  Optional
} from '@angular/core';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NZ_MODAL_DATA, NzModalRef } from 'ng-zorro-antd/modal';
import { FormMetaVO, FormSectionVO, SheetFormView } from '../../project-category-flow/interface';
import { FormRendererMode } from '../../project-shared/form-field-renderer/form-field-renderer.component';
import { ProjectDetailService } from '../project-detail.service';
import {
  TaskFormData,
  TaskFormField
} from '../interface';
import {
  apqpMissingIndependentSheetNote,
  isApqpMissingIndependentSheetPage
} from '../../project-shared/apqp-missing-independent-sheet';
type PreviewTab = 'edit' | 'preview';

/** 通过 NzModalService.create({ nzData }) 传入，确保在 ngOnInit 前已就绪（避免 create 返回后再赋 @Input 导致 Tab 错乱） */
export interface TaskEditDrawerModalData {
  taskId: string;
  mode: 'view' | 'edit' | 'review';
  initialTab: PreviewTab;
}

@Component({
  selector: 'app-task-edit-drawer',
  templateUrl: './task-edit-drawer.component.html',
  styleUrls: ['./task-edit-drawer.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class TaskEditDrawerComponent implements OnInit {

  @Input() taskId!: string;
  @Input() mode: 'view' | 'edit' | 'review' = 'edit';
  @Input() initialTab: PreviewTab = 'edit';

  modalRef: NzModalRef;
  taskFormData: TaskFormData | null = null;
  loading = false;
  saving = false;
  activeTab: PreviewTab = 'edit';
  formValues: Record<string, any> = {};
  formMeta: FormMetaVO | null = null;

  /**
   * 与模板 manufacturing_feasibility 工作表一致：第 25 行为「六、开发经验」标题行，
   * 26–31 为问卷内容；上段 sheet 应止于 24，避免与中间 HTML 表标题重复。
   */
  readonly manufacturingFeasibilityDevExpRowStart = 25;
  readonly manufacturingFeasibilityDevExpRowEnd = 31;

  private readonly emptySheetOverrides: Record<string, string> = {};

  constructor(
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private projectDetailService: ProjectDetailService,
    modalRef: NzModalRef,
    @Optional() @Inject(NZ_MODAL_DATA) nzData: TaskEditDrawerModalData | null
  ) {
    this.modalRef = modalRef;
    if (nzData) {
      this.taskId = nzData.taskId;
      this.mode = nzData.mode;
      this.initialTab = nzData.initialTab;
    }
  }

  get rendererMode(): FormRendererMode {
    if (this.mode === 'review') {
      return 'view';
    }
    return this.mode;
  }

  get showEditorTab(): boolean {
    return this.mode !== 'view';
  }

  get hasSheetView(): boolean {
    return !!this.taskFormData?.sheetView;
  }

  get sheetMaxRow(): number {
    return this.taskFormData?.sheetView?.maxRow || 0;
  }

  /** 传给标准页渲染器，用于市场调研 / 制造可行性 / 立项申请等列宽比例 */
  get sheetPageKey(): string | null {
    return this.taskFormData?.pageKey || this.formMeta?.pageKey || null;
  }

  /**
   * 制造可行性：上下为 sheet，中间为「六、开发经验」HTML 表（meta 含 dev_experience 时）；
   * 若元数据无 dev_experience，中间仍须占位，否则 25～31 行被跳过导致与原型不一致。
   */
  isManufacturingFeasibilitySplitSheetPreview(): boolean {
    const pk = this.taskFormData?.pageKey || this.formMeta?.pageKey;
    return pk === 'manufacturing_feasibility' && this.sheetMaxRow >= this.manufacturingFeasibilityDevExpRowEnd;
  }

  /** 089、090：无独立工作表，与 doc/pages 原型「未找到独立工作表」面板一致，不渲染空 sheet 网格 */
  isApqpMissingIndependentSheetPlaceholder(): boolean {
    const pk = this.taskFormData?.pageKey || this.formMeta?.pageKey;
    return isApqpMissingIndependentSheetPage(pk);
  }

  get missingIndependentSheetNote(): string {
    const pk = this.taskFormData?.pageKey || this.formMeta?.pageKey;
    return apqpMissingIndependentSheetNote(pk);
  }

  get devExperiencePreviewMeta(): FormMetaVO | null {
    const sec = this.getDevExperienceSection();
    if (!sec || !this.formMeta) {
      return null;
    }
    return {
      id: this.formMeta.id,
      formName: this.formMeta.formName,
      fileCode: this.formMeta.fileCode,
      tplVersion: this.formMeta.tplVersion,
      pageKey: this.formMeta.pageKey,
      sections: [sec],
      footer: undefined
    };
  }

  /** 预览用：尽量使用 formValues 上同一引用，避免无覆盖时每次新建 {} 触发子组件抖动 */
  get previewSheetOverrides(): Record<string, string> {
    const o = this.formValues['_sheetOverrides'];
    if (o && typeof o === 'object' && !Array.isArray(o)) {
      return o as Record<string, string>;
    }
    return this.emptySheetOverrides;
  }

  get referenceWarnings(): string[] {
    return this.taskFormData?.referenceWarnings || [];
  }

  get readonlySheetTargets(): string[] {
    return this.taskFormData?.readonlySheetTargets || [];
  }

  ngOnInit(): void {
    this.activeTab = this.mode === 'view' ? 'preview' : this.initialTab;
    this.loadTaskFormData();
  }

  loadTaskFormData(): void {
    this.loading = true;
    this.projectDetailService.getTaskFormData(this.taskId).subscribe({
      next: data => {
        this.applyTaskFormData(data);
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.message.error('加载任务数据失败');
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  onFormValuesChange(values: Record<string, any>): void {
    this.formValues = values;
  }

  /** 中间「开发经验」HTML 表变更时写回 _sheetOverrides，与上下 sheet / 保存一致 */
  onDevExperienceFormValuesChange(values: Record<string, any>): void {
    this.formValues = values;
    this.applyDevExperienceFieldsToSheetOverrides();
    this.formValues = { ...this.formValues };
    this.cdr.markForCheck();
  }

  /** 与 FormDocument.sheetOverrides 对应，保存时随 formData 提交 _sheetOverrides */
  onSheetOverridesChange(overrides: Record<string, string>): void {
    this.formValues = { ...this.formValues, _sheetOverrides: { ...overrides } };
    this.syncDevExperienceFromSheetIfApplicable();
    this.formValues = { ...this.formValues };
    this.cdr.markForCheck();
  }

  getFieldValue(fieldKey: string): any {
    return this.formValues[fieldKey];
  }

  setFieldValue(fieldKey: string, value: any): void {
    this.formValues[fieldKey] = value;
  }

  isReadonly(field: TaskFormField): boolean {
    return this.mode === 'view' || field.readonly === true;
  }

  save(): void {
    if (!this.taskFormData) {
      return;
    }
    this.saving = true;
    this.projectDetailService.saveFormContent(
      this.taskId,
      this.formValues,
      this.taskFormData.templateVersion
    ).subscribe({
      next: data => {
        this.applyTaskFormData(data);
        this.saving = false;
        this.message.success('保存成功');
        this.cdr.detectChanges();
      },
      error: (err: unknown) => {
        this.saving = false;
        const msg = this.extractApiErrorMessage(err, '保存失败');
        this.message.error(msg);
        this.cdr.detectChanges();
      }
    });
  }

  submit(): void {
    this.saving = true;
    this.projectDetailService.submitForm(
      this.taskId,
      this.formValues,
      this.taskFormData?.templateVersion
    ).subscribe({
      next: () => {
        this.saving = false;
        this.message.success('提交成功');
        if (this.modalRef) {
          this.modalRef.close({ success: true });
        }
      },
      error: (err: unknown) => {
        this.saving = false;
        const msg = this.extractApiErrorMessage(err, '提交失败');
        this.message.error(msg);
        this.cdr.detectChanges();
      }
    });
  }

  approve(): void {
    this.projectDetailService.reviewTask(this.taskId, true).subscribe({
      next: () => {
        this.message.success('审核通过');
        if (this.modalRef) {
          this.modalRef.close({ success: true });
        }
      },
      error: () => {
        this.message.error('审核失败');
      }
    });
  }

  reject(): void {
    this.projectDetailService.reviewTask(this.taskId, false, '审核未通过').subscribe({
      next: () => {
        this.message.success('已驳回');
        if (this.modalRef) {
          this.modalRef.close({ success: true });
        }
      },
      error: () => {
        this.message.error('操作失败');
      }
    });
  }

  close(): void {
    if (this.modalRef) {
      this.modalRef.close();
    }
  }

  /** HttpClient 错误体常见为 { message } 或与后端 R 结构一致 */
  private extractApiErrorMessage(err: unknown, fallback: string): string {
    if (err && typeof err === 'object') {
      const e = err as { error?: { message?: string }; message?: string };
      if (e.error?.message) {
        return e.error.message;
      }
      if (typeof e.message === 'string' && e.message) {
        return e.message;
      }
    }
    return fallback;
  }

  trackByField(index: number, field: TaskFormField): string {
    return field.fieldKey;
  }

  private getDevExperienceSection(): FormSectionVO | null {
    if (!this.formMeta?.sections) {
      return null;
    }
    return (
      this.formMeta.sections.find(s =>
        s.fields?.some(f => f.type === 'dev_experience')) || null
    );
  }

  private applyTaskFormData(data: TaskFormData): void {
    this.taskFormData = data;
    this.formMeta = data.formMeta || null;
    this.initFormValues();
  }

  private initFormValues(): void {
    if (!this.taskFormData) {
      return;
    }

    if (this.taskFormData.formDocument) {
      this.formValues = this.mapFormDocumentToFormValues(this.taskFormData.formDocument);
    } else if (this.taskFormData.formContent) {
      try {
        this.formValues = JSON.parse(this.taskFormData.formContent);
      } catch {
        this.message.error('解析表单数据失败');
        this.formValues = {};
      }
    } else {
      this.formValues = {};
    }

    if (!this.formValues._sheetOverrides || typeof this.formValues._sheetOverrides !== 'object') {
      this.formValues._sheetOverrides = {};
    }

    if (this.taskFormData.formFields && this.taskFormData.formFields.length > 0) {
      this.taskFormData.formFields.forEach(field => {
        if (!this.formValues[field.fieldKey]) {
          this.formValues[field.fieldKey] = field.value;
        }
      });
    }

    this.autoFillDefaults();
    this.syncDevExperienceFromSheetIfApplicable();
    if (this.isManufacturingFeasibilitySplitSheetPreview()) {
      this.applyDevExperienceFieldsToSheetOverrides();
    }
    this.formValues = { ...this.formValues };
  }

  private mapFormDocumentToFormValues(formDocument: Record<string, any>): Record<string, any> {
    const values: Record<string, any> = {};
    const fields = formDocument.fields || {};
    Object.keys(fields).forEach(key => {
      values[key] = fields[key];
    });

    const signoff = formDocument.signoff || {};
    Object.keys(signoff).forEach(key => {
      values[`${key}_name`] = signoff[key]?.name || '';
      values[`${key}_date`] = signoff[key]?.date || '';
    });

    if (formDocument.footer?.retentionYears != null) {
      values._footer_retentionYears = formDocument.footer.retentionYears;
    }

    const so = formDocument.sheetOverrides;
    if (so && typeof so === 'object' && !Array.isArray(so)) {
      values._sheetOverrides = { ...so };
    } else {
      values._sheetOverrides = {};
    }

    return values;
  }

  private autoFillDefaults(): void {
    if (!this.formMeta || !this.taskFormData) {
      return;
    }

    const pageKey = this.formMeta.pageKey;
    const projectName = this.taskFormData.projectName || '';
    const ownerName = this.taskFormData.ownerName || '';

    if (pageKey === 'market_research_report' && !this.formValues.researchTopic && projectName) {
      this.formValues.researchTopic = projectName;
    }

    if (this.formValues._footer_retentionYears == null && this.formMeta.footer?.retentionYears != null) {
      this.formValues._footer_retentionYears = this.formMeta.footer.retentionYears;
    } else if (this.formValues._footer_retentionYears == null) {
      this.formValues._footer_retentionYears = 16;
    }

    if (!this.formMeta.sections) {
      return;
    }

    for (const section of this.formMeta.sections) {
      if (!section.fields) {
        continue;
      }
      for (const field of section.fields) {
        if (field.type !== 'signoff') {
          continue;
        }
        if (field.signoffRole === '制定') {
          if (!this.formValues[`${field.key}_name`] && ownerName) {
            this.formValues[`${field.key}_name`] = ownerName;
          }
          field.readonly = true;
        }
        if (field.signoffRole === '审核') {
          field.readonly = true;
        }
      }
    }
  }

  /**
   * 从当前 sheet 视图 + _sheetOverrides 回填开发经验结构化字段，使标准页预览 HTML 与编辑 sheet 一致。
   * 仅当单元格有内容或存在覆盖键时写入，避免冲掉仅有后端 fields、sheet 尚未展开的初始数据。
   */
  private syncDevExperienceFromSheetIfApplicable(): void {
    const pk = this.taskFormData?.pageKey || this.formMeta?.pageKey;
    if (pk !== 'manufacturing_feasibility' || !this.taskFormData?.sheetView) {
      return;
    }
    const fk = this.getDevExperienceFieldKey();
    if (!fk) {
      return;
    }
    const sv = this.taskFormData.sheetView;
    const ov = (this.formValues['_sheetOverrides'] || {}) as Record<string, string>;

    const topText = this.resolveCellDisplay(sv, ov, 26, 1);
    const topParsed = this.parseDevExpYesNoLine(topText);
    if (topParsed !== null) {
      this.formValues[`${fk}_hasExistingTech`] = topParsed;
    }

    this.mergeDevExpStringField(fk, '_product', sv, ov, 27, 3);
    this.mergeDevExpStringField(fk, '_change', sv, ov, 27, 5);

    const items: Array<{ label: string; checked: boolean; description: string }> = [];
    let anyItemRowTouched = false;
    for (let i = 0; i < 3; i++) {
      const r = i + 28;
      const labelK = `${r}_1`;
      const checkK = `${r}_3`;
      const descK = `${r}_5`;
      const labelRaw = this.resolveCellDisplay(sv, ov, r, 1);
      const checkRaw = this.resolveCellDisplay(sv, ov, r, 3);
      const descRaw = this.resolveCellDisplay(sv, ov, r, 5);
      const rowTouched =
        this.hasSheetOverride(ov, labelK) ||
        this.hasSheetOverride(ov, checkK) ||
        this.hasSheetOverride(ov, descK) ||
        labelRaw.trim() ||
        checkRaw.trim() ||
        descRaw.trim();
      if (rowTouched) {
        anyItemRowTouched = true;
      }
      items.push({
        label: labelRaw,
        checked: checkRaw.trim() === '√',
        description: descRaw
      });
    }
    if (anyItemRowTouched) {
      this.formValues[fk] = items.map(i => ({ ...i }));
    }

    const botText = this.resolveCellDisplay(sv, ov, 31, 1);
    const botParsed = this.parseDevExpYesNoLine(botText);
    if (botParsed !== null) {
      this.formValues[`${fk}_bottomCheck`] = botParsed;
    }
  }

  private getDevExperienceFieldKey(): string | null {
    const f = this.getDevExperienceSection()?.fields?.find(x => x.type === 'dev_experience');
    return f?.key ?? null;
  }

  private getSheetAnchorCellText(sv: SheetFormView, row: number, col: number): string {
    const cell = (sv.cells || []).find(c => c.row === row && c.col === col);
    if (!cell || cell.value == null) {
      return '';
    }
    return String(cell.value);
  }

  private hasSheetOverride(ov: Record<string, string>, key: string): boolean {
    return ov != null && Object.prototype.hasOwnProperty.call(ov, key);
  }

  private resolveCellDisplay(sv: SheetFormView, ov: Record<string, string>, row: number, col: number): string {
    const key = `${row}_${col}`;
    if (this.hasSheetOverride(ov, key)) {
      return String(ov[key] ?? '');
    }
    return this.getSheetAnchorCellText(sv, row, col);
  }

  private mergeDevExpStringField(
    fieldKey: string,
    suffix: string,
    sv: SheetFormView,
    ov: Record<string, string>,
    row: number,
    col: number
  ): void {
    const k = `${row}_${col}`;
    if (this.hasSheetOverride(ov, k)) {
      this.formValues[`${fieldKey}${suffix}`] = String(ov[k] ?? '');
      return;
    }
    const t = this.getSheetAnchorCellText(sv, row, col).trim();
    if (t) {
      this.formValues[`${fieldKey}${suffix}`] = this.getSheetAnchorCellText(sv, row, col);
    }
  }

  private parseDevExpYesNoLine(text: string): boolean | null {
    if (text == null || !String(text).trim()) {
      return null;
    }
    const s = String(text);
    const yes = /√\s*是/.test(s);
    const no = /√\s*否/.test(s);
    if (yes && !no) {
      return true;
    }
    if (no && !yes) {
      return false;
    }
    return null;
  }

  /**
   * 将开发经验结构化字段写回 sheet 单元格键（与模板 26–31 行、1/3/5 列一致），便于保存与预览共用数据。
   */
  private applyDevExperienceFieldsToSheetOverrides(): void {
    const pk = this.taskFormData?.pageKey || this.formMeta?.pageKey;
    if (pk !== 'manufacturing_feasibility') {
      return;
    }
    const fk = this.getDevExperienceFieldKey();
    if (!fk) {
      return;
    }
    const prev = (this.formValues['_sheetOverrides'] || {}) as Record<string, string>;
    const next: Record<string, string> = { ...prev };

    const top = this.formValues[`${fk}_hasExistingTech`];
    if (top === true) {
      next['26_1'] = '是否有现有技术                              √是      □否';
    } else if (top === false) {
      next['26_1'] = '是否有现有技术                              □是      √否';
    } else {
      delete next['26_1'];
    }

    next['27_3'] = String(this.formValues[`${fk}_product`] ?? '');
    next['27_5'] = String(this.formValues[`${fk}_change`] ?? '');

    const items = this.formValues[fk];
    if (Array.isArray(items)) {
      for (let i = 0; i < 3; i++) {
        const r = i + 28;
        const it = items[i] || {};
        next[`${r}_1`] = String(it.label ?? '');
        next[`${r}_3`] = it.checked === true ? '√' : '';
        next[`${r}_5`] = String(it.description ?? '');
      }
    }

    const bot = this.formValues[`${fk}_bottomCheck`];
    if (bot === true) {
      next['31_1'] = '现有设备是否能满足现在生产要求               √是      □否';
    } else if (bot === false) {
      next['31_1'] = '现有设备是否能满足现在生产要求               □是      √否';
    } else {
      delete next['31_1'];
    }

    this.formValues['_sheetOverrides'] = next;
  }
}
