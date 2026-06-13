import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, ValidationErrors, Validators } from '@angular/forms';
import { NzModalRef } from 'ng-zorro-antd/modal';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzUploadFile } from 'ng-zorro-antd/upload';
import { of, forkJoin } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { ProjectListService } from '../project-list.service';
import { CustomerItem, ProjectCategoryItem } from '../interface';
import { ProductCategoryItem } from '../../product-category/interface';

@Component({
  selector: 'app-project-create-modal',
  templateUrl: './project-create-modal.component.html',
  styleUrls: ['./project-create-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProjectCreateModalComponent implements OnInit {

  modalRef!: NzModalRef;
  form!: FormGroup;
  saving = false;
  createType: 'customer' | 'research' = 'customer'; // 由外部传入
  prefillData: { projectName?: string; productGroup?: string; relatedResearchProjectId?: string } | null = null;

  productCategoryList: ProductCategoryItem[] = [];
  projectCategoryList: ProjectCategoryItem[] = [];
  customerList: CustomerItem[] = [];
  userList: Array<{ id: string; userName: string }> = [];
  fileList: NzUploadFile[] = [];
  // 产品组选项 - 从字典接口获取
  productGroupOptions: Array<{ label: string; value: string }> = [];
  // 基础研究项目列表 - 从后端接口获取
  researchProjectList: Array<{ id: string; projectName: string }> = [];
  /** 选中客户快照：搜索刷新列表后可能不在当前页，用于展示与合并选项 */
  private selectedCustomerCache: CustomerItem | null = null;

  constructor(
    private fb: FormBuilder,
    private cdr: ChangeDetectorRef,
    private message: NzMessageService,
    private projectService: ProjectListService
  ) {
    this.beforeUpload = this.beforeUpload.bind(this);
  }

  ngOnInit(): void {
    this.initForm();
    if (this.createType === 'customer') {
      this.form.get('customerId')?.valueChanges.subscribe(id => {
        if (id == null || id === '') {
          this.selectedCustomerCache = null;
        } else {
          const row = this.customerList.find(c => String(c.id) === String(id));
          if (row) {
            this.selectedCustomerCache = { ...row };
          }
        }
        this.cdr.markForCheck();
      });
    }
    this.loadProductCategories();
    this.loadCustomers();
    this.loadUsers();
    this.loadProductGroups();
    if (this.createType === 'customer') {
      this.loadResearchProjects();
    }
    // 预填数据（从基础研究类生成客户类项目时使用）
    if (this.prefillData && this.form) {
      if (this.prefillData.projectName) {
        this.form.patchValue({ projectName: this.prefillData.projectName });
      }
      if (this.prefillData.productGroup) {
        this.form.patchValue({ productGroup: this.prefillData.productGroup });
      }
      if (this.prefillData.relatedResearchProjectId) {
        this.form.patchValue({ relatedResearchProjectId: this.prefillData.relatedResearchProjectId });
      }
    }
  }

  beforeUpload(file: NzUploadFile): boolean {
    const allowedExtensions = ['.doc', '.docx', '.pdf', '.xlsx', '.xls'];
    const fileName = file.name?.toLowerCase() || '';
    const isAllowed = allowedExtensions.some(ext => fileName.endsWith(ext));
    if (!isAllowed) {
      this.message.error(`文件格式不支持，仅支持 ${allowedExtensions.join('、')} 格式`);
      return false;
    }
    this.fileList = [...this.fileList, file];
    return false;
  }

  onResearchProjectSearch(keyword: string): void {
    this.loadResearchProjects(keyword);
  }

  onCustomerSearch(keyword: string): void {
    this.loadCustomers(keyword);
  }

  getCustomerLabel(customer: CustomerItem): string {
    return `${customer.customerCode}-${customer.customerName}`;
  }

  getSelectedCustomerCode(customerId: string): string {
    if (customerId == null || customerId === '') {
      return '';
    }
    const idStr = String(customerId);
    const fromList = this.customerList.find(c => String(c.id) === idStr);
    if (fromList) {
      return fromList.customerCode;
    }
    if (this.selectedCustomerCache && String(this.selectedCustomerCache.id) === idStr) {
      return this.selectedCustomerCache.customerCode;
    }
    return '';
  }

  save(): void {
    Object.keys(this.form.controls).forEach(key => {
      this.form.controls[key].markAsDirty();
      this.form.controls[key].updateValueAndValidity();
    });

    if (!this.form.valid) {
      if (this.form.hasError('periodOrder')) {
        this.message.warning('结束月份不能早于开始月份');
      } else {
        this.message.warning('请填写必填项');
      }
      return;
    }

    if (this.saving) {
      return;
    }

    this.saving = true;
    this.cdr.markForCheck();
    const formValue = this.form.value;

    // 上传所有文件（如果有），再创建项目
    const upload$ = this.fileList.length > 0
      ? forkJoin(this.fileList.map(f => this.projectService.uploadFile(f as any)))
      : of(null);

    upload$.pipe(
      switchMap((uploadResults) => {
        const payload: any = {
          projectName: formValue.projectName,
          productGroup: formValue.productGroup,
          projectType: this.createType === 'research' ? '基础研究类' : '客户类',
          ownerId: formValue.ownerId,
          ownerName: this.userList.find(u => u.id === formValue.ownerId)?.userName || '',
          productDescription: formValue.productDescription
        };

        if (this.createType === 'customer') {
          payload.productModel = formValue.productModel;
          payload.productCategoryId = formValue.productCategoryId;
          payload.projectCategoryId = formValue.projectCategoryId;
          payload.planStartDate = formValue.planStartMonth || undefined;
          payload.planEndDate = formValue.planEndMonth || undefined;
          payload.customerId = formValue.customerId;
          payload.relatedResearchProjectId = formValue.relatedResearchProjectId || undefined;
        }

        if (uploadResults && uploadResults.length > 0) {
          payload.initialFileId = uploadResults.map(r => r.fileUuid).join(',');
          payload.initialFileName = this.fileList.map(f => f.name).join(',');
        }

        return this.projectService.create(payload);
      })
    ).subscribe({
      next: (projectId: string) => {
        this.saving = false;
        this.message.success('项目创建成功');
        this.cdr.markForCheck();
        this.modalRef.close({ success: true, projectId });
      },
      error: (err) => {
        this.saving = false;
        const msg = err?.message || err?.error?.message || err?.error?.msg || '创建失败';
        this.message.error(msg);
        this.cdr.detectChanges();
      }
    });
  }

  onProductCategoryChange(productCategoryId: string): void {
    this.form.patchValue({ projectCategoryId: null });
    this.projectCategoryList = [];
    if (productCategoryId) {
      this.loadProjectCategories(productCategoryId);
    }
  }

  cancel(): void {
    this.modalRef.close();
  }

  private projectPeriodOrderValidator(group: AbstractControl): ValidationErrors | null {
    const g = group as FormGroup;
    const start = g.get('planStartMonth')?.value as string | null;
    const end = g.get('planEndMonth')?.value as string | null;
    if (!start || !end) {
      return null;
    }
    return start > end ? { periodOrder: true } : null;
  }

  private initForm(): void {
    if (this.createType === 'research') {
      // 基础研究类：项目名称、产品组、项目负责人、产品描述、关联初始文件
      this.form = this.fb.group({
        projectName: ['', [Validators.required, Validators.maxLength(50)]],
        productGroup: [null, [Validators.required]],
        ownerId: [null, [Validators.required]],
        productDescription: ['', [Validators.required, Validators.maxLength(200)]]
      });
    } else {
      // 客户类：完整表单
      this.form = this.fb.group({
        projectName: ['', [Validators.required, Validators.maxLength(50)]],
        productGroup: [null, [Validators.required]],
        productModel: ['', [Validators.required, Validators.maxLength(30)]],
        productCategoryId: [null, [Validators.required]],
        projectCategoryId: [null, [Validators.required]],
        planStartMonth: [null, [Validators.required]],
        planEndMonth: [null, [Validators.required]],
        customerId: [null, [Validators.required]],
        ownerId: [null, [Validators.required]],
        productDescription: ['', [Validators.required, Validators.maxLength(200)]],
        relatedResearchProjectId: [null]
      }, { validators: [this.projectPeriodOrderValidator] });
    }
  }

  private loadProductCategories(): void {
    this.projectService.listProductCategories().subscribe({
      next: (res) => {
        this.productCategoryList = res || [];
        this.cdr.detectChanges();
      },
      error: () => {
        this.productCategoryList = [];
        this.cdr.detectChanges();
      }
    });
  }

  private loadProjectCategories(productCategoryId?: string | number): void {
    this.projectService.listProjectCategories(productCategoryId, true).subscribe({
      next: (res) => {
        this.projectCategoryList = (res || []).map((item: any) => ({
          id: item.id,
          categoryName: item.categoryName || item.name
        }));
        this.cdr.detectChanges();
      },
      error: () => {
        this.projectCategoryList = [];
        this.cdr.detectChanges();
      }
    });
  }

  private loadCustomers(keyword?: string): void {
    this.projectService.listCustomers(keyword).subscribe({
      next: res => {
        let list = res || [];
        if (this.selectedCustomerCache) {
          const sid = String(this.selectedCustomerCache.id);
          if (!list.some(c => String(c.id) === sid)) {
            list = [this.selectedCustomerCache, ...list];
          }
        }
        this.customerList = list;
        this.cdr.detectChanges();
      },
      error: () => {
        this.customerList = [];
        this.cdr.detectChanges();
      }
    });
  }

  private loadUsers(): void {
    this.projectService.listUsers().subscribe({
      next: res => {
        this.userList = res || [];
        this.cdr.detectChanges();
      },
      error: () => {
        this.userList = [];
        this.cdr.detectChanges();
      }
    });
  }

  private loadProductGroups(): void {
    this.projectService.listDictionaryEnumsByName('产品组').subscribe({
      next: (res) => {
        this.productGroupOptions = (res || []).map(item => ({
          label: item.name,
          value: item.name
        }));
        const hasPrefillProductGroup = !!this.prefillData?.productGroup;
        const pgCtrl = this.form.get('productGroup');
        const currentVal = pgCtrl?.value;
        const isEmpty = currentVal == null || currentVal === '';
        if (!hasPrefillProductGroup && isEmpty) {
          // 默认项来自数据字典维护里该枚举的「是否默认」，对应接口字段 selected；与下拉里第几条无关
          const def = (res || []).find(item => item.selected === true);
          const defName = def?.name;
          if (defName) {
            this.form.patchValue({ productGroup: defName });
          }
        }
        this.cdr.detectChanges();
      },
      error: () => {
        this.productGroupOptions = [];
        this.cdr.detectChanges();
      }
    });
  }

  private loadResearchProjects(keyword?: string): void {
    this.projectService.listResearchProjects(keyword).subscribe({
      next: (res) => {
        this.researchProjectList = res || [];
        this.cdr.detectChanges();
      },
      error: () => {
        this.researchProjectList = [];
        this.cdr.detectChanges();
      }
    });
  }
}
