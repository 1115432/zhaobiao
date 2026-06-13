import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import type { CustomerVo } from '@core/api/customer/interface';

@Component({
  selector: 'app-customer-modal',
  templateUrl: './customer-modal.component.html',
  styleUrls: ['./customer-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CustomerModalComponent implements OnInit {

  form: FormGroup;
  loading = false;
  isEdit = false;
  data: { item?: CustomerVo } = {};

  private fieldErrorTip: Partial<Record<'name' | 'code', string>> = {};

  constructor(
    private fb: FormBuilder,
    private cdr: ChangeDetectorRef
  ) {
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(100)]],
      code: ['', [Validators.required, Validators.maxLength(50)]],
      salesOwner: ['', [Validators.required, Validators.maxLength(50)]]
    });
  }

  ngOnInit(): void {
    if (this.data?.item) {
      this.isEdit = true;
      const item = this.data.item;
      this.form.patchValue({
        name: item.name,
        code: item.code,
        salesOwner: item.salesOwner
      });
    }

    this.form.get('name')?.valueChanges.subscribe(() => this.clearDuplicateError('name'));
    this.form.get('code')?.valueChanges.subscribe(() => this.clearDuplicateError('code'));
  }

  setFieldError(field: 'name' | 'code', message: string): void {
    const control = this.form.get(field);
    if (!control) return;

    this.fieldErrorTip[field] = message;
    control.setErrors({ ...(control.errors || {}), duplicate: true });
    control.markAsDirty();
    control.markAsTouched();
    this.cdr.markForCheck();
  }

  getNameErrorTip(): string {
    const control = this.form.get('name');
    if (control?.hasError('duplicate')) return this.fieldErrorTip.name || '客户已存在';
    return '请输入客户名称，最多100个字符';
  }

  getCodeErrorTip(): string {
    const control = this.form.get('code');
    if (control?.hasError('duplicate')) return this.fieldErrorTip.code || '代码已存在';
    return '请输入客户代码，最多50个字符';
  }

  getSalesOwnerErrorTip(): string {
    return '请输入销售负责人，最多50个字符';
  }

  async save(): Promise<{ name: string; code: string; salesOwner: string } | null> {
    if (this.form.invalid) {
      Object.values(this.form.controls).forEach(control => {
        if (control.invalid) {
          control.markAsDirty();
          control.updateValueAndValidity({ onlySelf: true });
        }
      });
      return null;
    }

    const formValue = this.form.value;
    return {
      name: formValue.name,
      code: formValue.code,
      salesOwner: formValue.salesOwner
    };
  }

  private clearDuplicateError(field: 'name' | 'code'): void {
    const control = this.form.get(field);
    if (!control?.hasError('duplicate')) return;

    const errors = { ...(control.errors || {}) } as any;
    delete errors.duplicate;
    this.fieldErrorTip[field] = undefined;
    control.setErrors(Object.keys(errors).length ? errors : null);
    this.cdr.markForCheck();
  }
}
