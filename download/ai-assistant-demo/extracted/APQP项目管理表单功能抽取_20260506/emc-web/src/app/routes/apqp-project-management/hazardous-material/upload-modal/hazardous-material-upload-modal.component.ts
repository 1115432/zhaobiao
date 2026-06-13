import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NZ_MODAL_DATA } from 'ng-zorro-antd/modal';
import { NzUploadFile } from 'ng-zorro-antd/upload';
import { HazardousMaterialUploadPayload } from '../interface';
import { HazardousMaterialService } from '../hazardous-material.service';

@Component({
  selector: 'app-hazardous-material-upload-modal',
  templateUrl: './hazardous-material-upload-modal.component.html',
  styleUrls: ['./hazardous-material-upload-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class HazardousMaterialUploadModalComponent implements OnInit {

  form: FormGroup;
  fileList: NzUploadFile[] = [];
  uploading = false;

  customerOptions: string[] = [];
  customerLoading = false;
  isUpdate = false;
  currentFile: any = null;

  constructor(
    private fb: FormBuilder,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private hazardousMaterialService: HazardousMaterialService,
    @Inject(NZ_MODAL_DATA) private modalData: { 
      customerName?: string; 
      customerOptions?: string[];
      isUpdate?: boolean;
      currentFile?: any;
    }
  ) {
    this.form = this.fb.group({
      customers: [[], [Validators.required]],
      remark: ['']
    });
  }

  ngOnInit(): void {
    this.isUpdate = this.modalData.isUpdate || false;
    this.currentFile = this.modalData.currentFile;
    
    if (this.isUpdate) {
      // 更新模式下不需要选择客户，移除必填验证
      this.form.get('customers')?.clearValidators();
      this.form.get('customers')?.updateValueAndValidity();
    }
    
    // 如果外部已传入customerOptions则直接使用，否则内部异步加载
    if (this.modalData.customerOptions && this.modalData.customerOptions.length > 0) {
      this.customerOptions = this.modalData.customerOptions;
      if (this.modalData.customerName) {
        this.form.patchValue({ customers: [this.modalData.customerName] });
      }
    } else if (!this.isUpdate) {
      this.customerLoading = true;
      this.hazardousMaterialService.getCustomerOptions().subscribe({
        next: (options) => {
          this.customerOptions = options;
          this.customerLoading = false;
          if (this.modalData.customerName) {
            this.form.patchValue({ customers: [this.modalData.customerName] });
          }
          this.cdr.markForCheck();
        },
        error: () => {
          this.customerLoading = false;
          this.message.error('加载客户列表失败');
          this.cdr.markForCheck();
        }
      });
    }
    this.cdr.markForCheck();
  }

  beforeUpload = (file: NzUploadFile): boolean => {
    const name = (file?.name || '').toLowerCase();
    const ext = name.includes('.') ? name.substring(name.lastIndexOf('.') + 1) : '';
    const allowExt = ['pdf', 'docx', 'xlsx', 'xls', 'zip', 'rar', 'doc'];
    
    if (!ext || !allowExt.includes(ext)) {
      this.message.warning('仅支持上传PDF、Word、Excel、ZIP、RAR格式文件');
      return false;
    }
    
    if (this.isUpdate) {
      // 更新模式只允许单文件
      this.fileList = [file];
    } else {
      // 新增模式支持多文件
      this.fileList = [...this.fileList, file];
    }
    
    this.cdr.markForCheck();
    return false;
  }

  removeFile = (file: NzUploadFile): boolean => {
    const index = this.fileList.indexOf(file);
    if (index > -1) {
      this.fileList.splice(index, 1);
      this.fileList = [...this.fileList];
    }
    this.cdr.markForCheck();
    return true;
  }

  save(): HazardousMaterialUploadPayload | void {
    if (this.form.invalid) {
      Object.values(this.form.controls).forEach(control => {
        control.markAsDirty();
        control.updateValueAndValidity({ onlySelf: true });
      });
      return;
    }

    if (!this.fileList.length) {
      this.message.warning('请选择文件');
      return;
    }

    const customers: string[] = this.form.get('customers')?.value || [];
    if (!this.isUpdate && !customers.length) {
      this.message.warning('请选择客户');
      return;
    }

    const remark = (this.form.get('remark')?.value || '').trim();
    
    const files = this.fileList.map(f => (f as any).originFileObj || f);

    return {
      customerNames: customers,
      remark,
      files
    };
  }

  getNextVersion(currentVersion: string): string {
    const match = currentVersion.match(/V(\d+)/);
    if (match) {
      const num = parseInt(match[1], 10);
      return `V${num + 1}`;
    }
    return 'V2';
  }
}
