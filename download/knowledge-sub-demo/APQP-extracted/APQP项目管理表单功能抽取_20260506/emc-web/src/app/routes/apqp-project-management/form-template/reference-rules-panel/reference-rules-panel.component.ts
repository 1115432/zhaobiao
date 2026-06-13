import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Inject, OnInit } from '@angular/core';
import { NZ_MODAL_DATA, NzModalRef, NzModalService } from 'ng-zorro-antd/modal';
import { NzMessageService } from 'ng-zorro-antd/message';
import { ReferenceRuleAdminService } from '../reference-rule-admin.service';
import { FormReferenceRuleVo } from '../reference-rule.interface';
import {
  ReferenceRuleEditorModalComponent,
  ReferenceRuleEditorModalData
} from '../reference-rule-editor-modal/reference-rule-editor-modal.component';

export interface ReferenceRulesPanelData {
  formTplId: string;
  formName: string;
}

@Component({
  selector: 'app-reference-rules-panel',
  templateUrl: './reference-rules-panel.component.html',
  styleUrls: ['./reference-rules-panel.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ReferenceRulesPanelComponent implements OnInit {

  rules: FormReferenceRuleVo[] = [];
  loading = false;

  constructor(
    @Inject(NZ_MODAL_DATA) public data: ReferenceRulesPanelData,
    private modalRef: NzModalRef,
    private modal: NzModalService,
    private message: NzMessageService,
    private api: ReferenceRuleAdminService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.cdr.markForCheck();
    this.api.list(this.data.formTplId).subscribe({
      next: rows => {
        this.rules = rows || [];
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: err => {
        this.loading = false;
        this.message.error(err?.message || '加载失败');
        this.cdr.markForCheck();
      }
    });
  }

  close(): void {
    this.modalRef.destroy();
  }

  openCreate(): void {
    const ref = this.modal.create({
      nzTitle: '新建引用规则',
      nzContent: ReferenceRuleEditorModalComponent,
      nzData: {
        formTplId: this.data.formTplId,
        mode: 'create'
      } as ReferenceRuleEditorModalData,
      nzWidth: 720,
      nzFooter: null,
      nzMaskClosable: false
    });
    ref.afterClose.subscribe((ok: boolean) => {
      if (ok) {
        this.load();
      }
    });
  }

  openEdit(row: FormReferenceRuleVo): void {
    const ref = this.modal.create({
      nzTitle: '编辑引用规则',
      nzContent: ReferenceRuleEditorModalComponent,
      nzData: {
        formTplId: this.data.formTplId,
        mode: 'edit',
        initial: { ...row }
      } as ReferenceRuleEditorModalData,
      nzWidth: 720,
      nzFooter: null,
      nzMaskClosable: false
    });
    ref.afterClose.subscribe((ok: boolean) => {
      if (ok) {
        this.load();
      }
    });
  }

  deleteRow(row: FormReferenceRuleVo): void {
    this.api.delete(this.data.formTplId, row.ruleId).subscribe({
      next: () => {
        this.message.success('已删除');
        this.load();
      },
      error: err => this.message.error(err?.message || '删除失败')
    });
  }

  targetSummary(row: FormReferenceRuleVo): string {
    if (row.target) {
      return `${row.target.pageKey} ${row.target.path}`;
    }
    if (row.targets?.length) {
      return `${row.targets.length} 个目标`;
    }
    return '-';
  }

  sourceSummary(row: FormReferenceRuleVo): string {
    if (row.sources?.length) {
      return `${row.sources.length} 个来源`;
    }
    if (row.source) {
      return `${row.source.pageKey || ''} ${row.source.path || ''}`;
    }
    return '-';
  }
}
