import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NzModalRef } from 'ng-zorro-antd/modal';
import { ProductCategoryItem, ProductCategoryCreatePayload, ProjectCategoryOption } from '../interface';

@Component({
  selector: 'app-product-category-modal',
  templateUrl: './product-category-modal.component.html',
  styleUrls: ['./product-category-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProductCategoryModalComponent implements OnInit {

  form: FormGroup;
  projectCategoryOptions: ProjectCategoryOption[] = [];
  existingCategories: ProductCategoryItem[] = [];
  modalRef?: NzModalRef;
  dataState?: { item?: ProductCategoryItem };

  constructor(
    private fb: FormBuilder,
    private cdr: ChangeDetectorRef
  ) {
    this.form = this.fb.group({
      categoryName: ['', [Validators.required, Validators.maxLength(30)]],
      projectCategoryIds: [[]]
    });
  }

  set data(v: { item?: ProductCategoryItem } | undefined) {
    this.dataState = v;
    if (this.dataState?.item) {
      this.form.patchValue({
        categoryName: this.dataState.item.categoryName,
        projectCategoryIds: [...(this.dataState.item.projectCategoryIds || [])]
      });
      this.cdr.markForCheck();
    }
  }
  get data(): { item?: ProductCategoryItem } | undefined {
    return this.dataState;
  }

  ngOnInit(): void {
    if (this.dataState?.item) {
      this.form.patchValue({
        categoryName: this.dataState.item.categoryName,
        projectCategoryIds: [...(this.dataState.item.projectCategoryIds || [])]
      });
      this.cdr.markForCheck();
    }
  }

  getPayload(): ProductCategoryCreatePayload | null {
    if (this.form.invalid) {
      Object.values(this.form.controls).forEach(control => {
        control.markAsDirty();
        control.updateValueAndValidity({ onlySelf: true });
      });
      return null;
    }

    const categoryName = (this.form.get('categoryName')?.value || '').trim();
    if (!categoryName) {
      this.form.get('categoryName')?.setErrors({ required: true });
      this.cdr.markForCheck();
      return null;
    }

    const currentId = this.dataState?.item?.id;
    const duplicate = (this.existingCategories || []).some(c => {
      if (currentId != null && c.id === currentId) return false;
      return (c.categoryName || '').trim() === categoryName;
    });
    if (duplicate) {
      this.form.get('categoryName')?.setErrors({ duplicate: true });
      this.cdr.markForCheck();
      return null;
    }

    const projectCategoryIds: string[] = Array.from(new Set(
      (this.form.get('projectCategoryIds')?.value || [])
        .filter((id: string | null | undefined) => id != null)
    ));

    return {
      categoryName,
      projectCategoryIds
    };
  }

  getCategoryNameErrorTip(): string {
    const control = this.form.get('categoryName');
    if (control?.hasError('duplicate')) return '产品分类已存在';
    if (control?.hasError('maxlength')) return '不超过30字';
    return '请输入产品分类名称';
  }
}
