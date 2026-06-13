import { ChangeDetectionStrategy, ChangeDetectorRef, Component } from '@angular/core';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzUploadFile } from 'ng-zorro-antd/upload';

@Component({
  selector: 'app-customer-import-modal',
  templateUrl: './customer-import-modal.component.html',
  styleUrls: ['./customer-import-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CustomerImportModalComponent {

  fileList: NzUploadFile[] = [];
  uploading = false;

  constructor(
    private message: NzMessageService,
    private cdr: ChangeDetectorRef
  ) { }

  setUploading(uploading: boolean): void {
    this.uploading = uploading;
    this.cdr.markForCheck();
  }

  beforeUpload = (file: NzUploadFile): boolean => {
    const name = (file?.name || '').toLowerCase();
    const ext = name.includes('.') ? name.substring(name.lastIndexOf('.') + 1) : '';
    if (!ext || !['xlsx', 'xls'].includes(ext)) {
      this.message.warning('仅支持上传xlsx、xls格式文件');
      this.fileList = [];
      this.cdr.markForCheck();
      return false;
    }
    this.fileList = [file];
    this.cdr.markForCheck();
    return false;
  }

  removeFile = (): boolean => {
    this.fileList = [];
    this.cdr.markForCheck();
    return true;
  }

  save(): File | null {
    if (!this.fileList.length) {
      this.message.warning('请选择导入文件');
      return null;
    }
    const file = this.fileList[0] as any;
    return file?.originFileObj || file || null;
  }
}
