import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef, Inject, Optional } from '@angular/core';
import { NzModalRef, NZ_MODAL_DATA } from 'ng-zorro-antd/modal';
import { NzMessageService } from 'ng-zorro-antd/message';
import { ProjectCategoryFlowService } from '../project-category-flow.service';
import { FormMetaVO } from '../interface';

interface FormPreviewModalData {
  formTplId: string;
  formName: string;
  fileCode: string;
  tplVersion: string;
}

/**
 * 表单预览弹窗组件
 * 用于预览表单模板的字段结构
 */
@Component({
  selector: 'app-form-preview-modal',
  templateUrl: './form-preview-modal.component.html',
  styleUrls: ['./form-preview-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FormPreviewModalComponent implements OnInit {
  formTplId: string = '';
  formName: string = '';
  fileCode: string = '';
  tplVersion: string = '';

  formMeta: FormMetaVO | null = null;
  loading = true;
  hasPreviewDef = false;

  constructor(
    private modalRef: NzModalRef,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private projectCategoryFlowService: ProjectCategoryFlowService,
    @Optional() @Inject(NZ_MODAL_DATA) private modalData: FormPreviewModalData
  ) {
    if (this.modalData) {
      this.formTplId = this.modalData.formTplId || '';
      this.formName = this.modalData.formName || '';
      this.fileCode = this.modalData.fileCode || '';
      this.tplVersion = this.modalData.tplVersion || '';
    }
  }

  ngOnInit(): void {
    this.loadPreviewMeta();
  }

  loadPreviewMeta(): void {
    if (!this.formTplId) {
      this.loading = false;
      this.cdr.markForCheck();
      return;
    }

    this.loading = true;
    this.projectCategoryFlowService.getPreviewMeta(this.formTplId).subscribe({
      next: (data) => {
        this.formMeta = data;
        this.hasPreviewDef = !!(data && data.sections && data.sections.length > 0);
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.message.error('加载表单预览失败');
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  close(): void {
    this.modalRef.close();
  }

  get modalTitle(): string {
    const name = this.formMeta?.formName || this.formName || '表单预览';
    const code = this.formMeta?.fileCode || this.fileCode || '';
    const version = this.formMeta?.tplVersion || this.tplVersion || '';
    if (code && version) {
      return `表单预览：${name}（${code} / ${version}）`;
    } else if (code) {
      return `表单预览：${name}（${code}）`;
    }
    return `表单预览：${name}`;
  }
}
