import { ChangeDetectionStrategy, ChangeDetectorRef, Component, EventEmitter, Input, OnInit, Output, OnChanges, SimpleChanges } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, ValidationErrors, Validators } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzUploadFile } from 'ng-zorro-antd/upload';
import { ProjectDetailService } from '../project-detail.service';
import { ProjectDetailInfo, CustomerOption, UserOption } from '../interface';
import { forkJoin, of } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-project-info',
  templateUrl: './project-info.component.html',
  styleUrls: ['./project-info.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProjectInfoComponent implements OnInit, OnChanges {

  @Input() projectInfo: ProjectDetailInfo | null = null;
  @Output() projectUpdated = new EventEmitter<void>();

  form!: FormGroup;
  saving = false;
  customerList: CustomerOption[] = [];
  userList: UserOption[] = [];

  productCategoryList: Array<{ id: string; categoryName: string }> = [];
  projectCategoryList: Array<{ id: string; categoryName: string }> = [];
  productGroupOptions: Array<{ label: string; value: string }> = [];

  // 关联初始文件
  fileList: NzUploadFile[] = [];
  existingFiles: Array<{ id: string; name: string }> = [];
  statusOptions = [
    { label: '进行中', value: '进行中' },
    { label: '已完成', value: '已完成' },
    { label: '终止', value: '终止' }
  ];

  private dataLoaded = false;

  constructor(
    private fb: FormBuilder,
    private message: NzMessageService,
    private modalService: NzModalService,
    private cdr: ChangeDetectorRef,
    private projectDetailService: ProjectDetailService,
    private http: HttpClient
  ) {
    this.beforeUpload = this.beforeUpload.bind(this);
  }

  get isResearch(): boolean {
    return this.projectInfo?.projectType === '基础研究类';
  }

  ngOnInit(): void {
    this.initForm();
    this.loadAllData();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['projectInfo'] && this.projectInfo && this.dataLoaded) {
      this.patchFormValue();
    }
  }

  initForm(): void {
    this.form = this.fb.group({
      projectName: ['', [Validators.required, Validators.maxLength(100)]],
      projectCode: [{ value: '', disabled: true }],
      productGroup: [null],
      productModel: ['', [Validators.maxLength(50)]],
      customerId: [null],
      ownerId: [null],
      productCategoryId: [null],
      projectCategoryId: [null],
      projectType: [null],
      planStartMonth: [null as string | null],
      planEndMonth: [null as string | null],
      status: ['', [Validators.required]],
      productDescription: ['', [Validators.required, Validators.maxLength(500)]]
    }, { validators: [this.projectPeriodOrderValidator] });
  }

  patchFormValue(): void {
    if (!this.projectInfo) return;

    this.form.patchValue({
      projectName: this.projectInfo.projectName,
      projectCode: this.projectInfo.projectCode,
      productGroup: this.projectInfo.productGroup,
      productModel: this.projectInfo.productModel,
      customerId: this.projectInfo.customerId,
      ownerId: this.projectInfo.ownerId,
      productCategoryId: this.projectInfo.productCategoryId,
      projectCategoryId: this.projectInfo.projectCategoryId,
      projectType: this.projectInfo.projectType,
      planStartMonth: this.toInputMonth(this.projectInfo.planStartDate),
      planEndMonth: this.toInputMonth(this.projectInfo.planEndDate),
      status: this.projectInfo.status,
      productDescription: this.projectInfo.productDescription
    });

    // 解析已有的关联初始文件
    this.existingFiles = [];
    this.fileList = [];
    if (this.projectInfo.initialFileId && this.projectInfo.initialFileName) {
      const ids = this.projectInfo.initialFileId.split(',');
      const names = this.projectInfo.initialFileName.split(',');
      this.existingFiles = ids.map((id, i) => ({ id: id.trim(), name: (names[i] || '').trim() }));
    }

    this.cdr.detectChanges();
  }

  onProductCategoryChange(productCategoryId: string): void {
    // 清空已选项目分类
    this.form.patchValue({ projectCategoryId: null });
    this.projectCategoryList = [];
    if (productCategoryId) {
      this.loadProjectCategories(productCategoryId);
    }
    this.cdr.detectChanges();
  }

  onCustomerSearch(keyword: string): void {
    this.projectDetailService.getCustomerList(keyword).subscribe({
      next: (data) => {
        this.customerList = data;
        this.cdr.detectChanges();
      }
    });
  }

  getSelectedCustomerCode(customerId: string): string {
    if (!customerId) return '';
    const customer = this.customerList.find(c => c.id === customerId);
    return customer ? customer.code : '';
  }

  updateProject(): void {
    Object.keys(this.form.controls).forEach(key => {
      this.form.controls[key].markAsDirty();
      this.form.controls[key].updateValueAndValidity();
    });
    this.form.updateValueAndValidity();

    if (!this.form.valid) {
      if (this.form.hasError('periodOrder')) {
        this.message.warning('结束月份不能早于开始月份');
      } else {
        this.message.warning('请填写必填项');
      }
      return;
    }

    const formValue = this.form.value;

    // 校验状态变更
    if (formValue.status === '已完成' && this.projectInfo?.status !== '已完成') {
      this.modalService.confirm({
        nzTitle: '确认变更状态',
        nzContent: '确定要将项目状态变更为"已完成"吗？请确保所有项目内容都已完成。',
        nzOnOk: () => this.doUpdateProject(formValue)
      });
      return;
    }

    this.doUpdateProject(formValue);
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

  removeExistingFile(file: { id: string; name: string }): void {
    this.existingFiles = this.existingFiles.filter(f => f.id !== file.id);
    this.cdr.detectChanges();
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

  private loadAllData(): void {
    forkJoin({
      customers: this.projectDetailService.getCustomerList(),
      users: this.projectDetailService.getUserList(),
      productCategories: this.projectDetailService.getProductCategoryList(),
      productGroups: this.http.post<any>('/api/emc-formula/dictionary/list-dictionaries', { name: '产品组', type: 1 }).pipe(
        switchMap((res: any) => {
          const dict = (res.data || []).find((d: any) => d.name === '产品组');
          if (!dict) return of({ data: [] });
          return this.http.post<any>(`/api/emc-formula/dictionary/list-enums/${dict.id}`, {});
        })
      )
    }).subscribe({
      next: (result) => {
        this.customerList = result.customers;
        this.userList = result.users;
        this.productCategoryList = result.productCategories;
        this.productGroupOptions = (result.productGroups?.data || []).map((item: any) => ({
          label: item.name,
          value: item.name
        }));

        this.dataLoaded = true;

        if (this.projectInfo) {
          // 如果有产品分类ID，联动加载项目分类后再回填
          if (this.projectInfo.productCategoryId) {
            this.loadProjectCategories(this.projectInfo.productCategoryId, true);
          }
          this.patchFormValue();
        }

        this.cdr.detectChanges();
      },
      error: () => {
        this.message.error('加载数据失败');
      }
    });
  }

  private doUpdateProject(formValue: any): void {
    if (!this.projectInfo) {
      this.message.error('项目信息缺失，无法更新');
      return;
    }

    this.saving = true;
    const projectInfo = this.projectInfo;

    // 上传新文件（如果有）
    const upload$ = this.fileList.length > 0
      ? forkJoin(this.fileList.map(f => this.projectDetailService.uploadFile(f as any)))
      : of(null);

    upload$.pipe(
      switchMap((uploadResults) => {
        // 合并已有文件和新上传文件
        const existingIds = this.existingFiles.map(f => f.id);
        const existingNames = this.existingFiles.map(f => f.name);

        if (uploadResults && uploadResults.length > 0) {
          const newIds = uploadResults.map(r => r.fileUuid);
          const newNames = this.fileList.map(f => f.name);
          existingIds.push(...newIds);
          existingNames.push(...newNames);
        }

        const payload: any = {
          id: projectInfo.id,
          projectName: formValue.projectName,
          projectCode: this.form.getRawValue().projectCode,
          productModel: formValue.productModel,
          productCategoryId: formValue.productCategoryId,
          projectCategoryId: formValue.projectCategoryId,
          projectType: formValue.projectType || projectInfo.projectType,
          productGroup: formValue.productGroup,
          planStartDate: this.normalizeMonthPayload(formValue.planStartMonth),
          planEndDate: this.normalizeMonthPayload(formValue.planEndMonth),
          status: formValue.status,
          customerId: formValue.customerId,
          ownerId: formValue.ownerId,
          ownerName: this.userList.find(u => u.id === formValue.ownerId)?.userName || '',
          productDescription: formValue.productDescription,
          initialFileId: existingIds.length > 0 ? existingIds.join(',') : null,
          initialFileName: existingNames.length > 0 ? existingNames.join(',') : null
        };

        return this.projectDetailService.updateProject(payload);
      })
    ).subscribe({
      next: () => {
        this.saving = false;
        this.message.success('项目信息更新成功');
        this.projectUpdated.emit();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.saving = false;
        this.message.error(err?.error?.msg || '更新失败');
        this.cdr.detectChanges();
      }
    });
  }

  private loadProjectCategories(productCategoryId: string | number, isInit: boolean = false): void {
    this.http.post<any>('/api/emc-apqp/project-category-config/list', {
      pageParam: { pageNum: 1, pageSize: 100 },
      productCategoryId,
      enabled: true
    }).subscribe({
      next: (res: any) => {
        this.projectCategoryList = (res.data || []).map((item: any) => ({
          id: item.id,
          categoryName: item.categoryName || item.name
        }));
        // 初始化加载时，如果当前项目分类不在列表中，补充进去
        if (isInit && this.projectInfo?.projectCategoryId) {
          const info = this.projectInfo;
          const exists = this.projectCategoryList.some(c => c.id === (info ? info.projectCategoryId : ''));
          if (!exists && info) {
            this.projectCategoryList.unshift({
              id: info.projectCategoryId.toString(),
              categoryName: info.projectCategoryName || '未知分类'
            });
          }
        }
        this.cdr.detectChanges();
      },
      error: () => {
        this.projectCategoryList = [];
        this.cdr.detectChanges();
      }
    });
  }

  private toInputMonth(value: string | null | undefined): string | null {
    if (value == null || String(value).trim() === '') {
      return null;
    }
    const s = String(value).trim();
    if (s.length >= 7) {
      return s.substring(0, 7);
    }
    return null;
  }

  private normalizeMonthPayload(v: unknown): string | null {
    if (v == null) {
      return null;
    }
    const s = String(v).trim();
    return s === '' ? null : s;
  }
}
