import { Component, Input, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NzModalRef } from 'ng-zorro-antd/modal';
import { FormTplItem, FormTplCreatePayload, FormTplUpdatePayload } from '../interface';

@Component({
  selector: 'app-form-template-modal',
  template: `
    <form nz-form [formGroup]="form" nzLayout="vertical">
      <nz-form-item>
        <nz-form-label nzRequired>表单名称</nz-form-label>
        <nz-form-control nzErrorTip="请输入表单名称">
          <input nz-input formControlName="formName" placeholder="请输入表单名称" maxlength="200" />
        </nz-form-control>
      </nz-form-item>

      <nz-form-item>
        <nz-form-label nzRequired>文件编号</nz-form-label>
        <nz-form-control nzErrorTip="请输入文件编号">
          <input nz-input formControlName="fileCode" placeholder="请输入文件编号" maxlength="100" />
        </nz-form-control>
      </nz-form-item>

      <nz-form-item>
        <nz-form-label nzRequired>页面标识</nz-form-label>
        <nz-form-control nzErrorTip="请输入页面标识">
          <input nz-input formControlName="pageKey" placeholder="请输入页面标识（如：market-research）" maxlength="100" />
        </nz-form-control>
      </nz-form-item>

      <nz-form-item>
        <nz-form-label>模板版本</nz-form-label>
        <nz-form-control>
          <input nz-input formControlName="tplVersion" placeholder="请输入模板版本" maxlength="50" />
        </nz-form-control>
      </nz-form-item>

      <nz-form-item>
        <nz-form-label>模板文件UUID</nz-form-label>
        <nz-form-control>
          <input nz-input formControlName="templateUuid" placeholder="请输入模板文件UUID" maxlength="200" />
        </nz-form-control>
      </nz-form-item>

      <nz-form-item>
        <nz-form-label>来源Sheet名</nz-form-label>
        <nz-form-control>
          <input nz-input formControlName="sheetName" placeholder="请输入来源Sheet名" maxlength="200" />
        </nz-form-control>
      </nz-form-item>

      <nz-form-item>
        <nz-form-label>启用状态</nz-form-label>
        <nz-form-control>
          <nz-switch formControlName="enabled" nzCheckedChildren="启用" nzUnCheckedChildren="停用"></nz-switch>
        </nz-form-control>
      </nz-form-item>
    </form>
  `,
  styles: [`
    :host {
      display: block;
    }
  `]
})
export class FormTemplateModalComponent implements OnInit {
  @Input() data?: { item: FormTplItem };
  @Input() modalRef?: NzModalRef;

  form!: FormGroup;

  constructor(private fb: FormBuilder) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      formName: [this.data?.item?.formName || '', [Validators.required, Validators.maxLength(200)]],
      fileCode: [this.data?.item?.fileCode || '', [Validators.required, Validators.maxLength(100)]],
      pageKey: [this.data?.item?.pageKey || '', [Validators.required, Validators.maxLength(100)]],
      tplVersion: [this.data?.item?.tplVersion || '', [Validators.maxLength(50)]],
      templateUuid: [this.data?.item?.templateUuid || '', [Validators.maxLength(200)]],
      sheetName: [this.data?.item?.sheetName || '', [Validators.maxLength(200)]],
      enabled: [this.data?.item?.enabled === 1 || this.data?.item?.enabled === undefined]
    });
  }

  getPayload(): FormTplCreatePayload | FormTplUpdatePayload | null {
    if (!this.form.valid) {
      Object.values(this.form.controls).forEach(control => {
        if (control.invalid) {
          control.markAsDirty();
          control.updateValueAndValidity({ onlySelf: true });
        }
      });
      return null;
    }

    const formValue = this.form.value;
    const payload: FormTplCreatePayload = {
      formName: formValue.formName,
      fileCode: formValue.fileCode,
      pageKey: formValue.pageKey,
      tplVersion: formValue.tplVersion || undefined,
      templateUuid: formValue.templateUuid || undefined,
      sheetName: formValue.sheetName || undefined,
      enabled: formValue.enabled ? 1 : 0
    };

    if (this.data?.item?.id) {
      return { ...payload, id: this.data.item.id } as FormTplUpdatePayload;
    }
    return payload;
  }
}
