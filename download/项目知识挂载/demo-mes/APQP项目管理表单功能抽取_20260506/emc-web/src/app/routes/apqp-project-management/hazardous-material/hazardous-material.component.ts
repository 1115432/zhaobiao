import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { HttpClient, HttpHeaders, HttpResponse } from '@angular/common/http';
import { SettingsService } from '@core/settings';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { debounceTime, distinctUntilChanged, Subject, takeUntil } from 'rxjs';
import { HazardousMaterialHistoryModalComponent } from './history-modal/hazardous-material-history-modal.component';
import { HazardousMaterialUploadModalComponent } from './upload-modal/hazardous-material-upload-modal.component';
import { HazardousMaterialItem, HazardousMaterialFileItem } from './interface';
import { HazardousMaterialService } from './hazardous-material.service';

// 扁平化的表格行数据
interface FlattenedRow {
  customer: HazardousMaterialItem;
  file: HazardousMaterialFileItem | null;
  isFirstFile: boolean;
  rowSpan: number;
  serialNumber: number;
  customerCode: string;
  customerName: string;
}

@Component({
  selector: 'app-hazardous-material',
  templateUrl: './hazardous-material.component.html',
  styleUrls: ['./hazardous-material.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class HazardousMaterialComponent implements OnInit, OnDestroy {

  searchForm: FormGroup;
  dataSet: HazardousMaterialItem[] = [];
  flattenedData: FlattenedRow[] = [];
  loading = false;
  total = 0;
  page = {
    pageNum: 1,
    pageSize: 10
  };

  // 批量选择相关
  selectedCustomerIds: Set<string | number> = new Set();
  selectAll = false;
  selectableCustomerCount = 0;

  private destroy$ = new Subject<void>();

  constructor(
    private fb: FormBuilder,
    private message: NzMessageService,
    private modalService: NzModalService,
    private cdr: ChangeDetectorRef,
    private settings: SettingsService,
    private http: HttpClient,
    private hazardousMaterialService: HazardousMaterialService
  ) {
    this.searchForm = this.fb.group({
      keyword: ['']
    });
  }

  ngOnInit(): void {
    this.searchForm.controls['keyword'].valueChanges
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        takeUntil(this.destroy$)
      )
      .subscribe(() => {
        this.search();
      });
    this.loadData();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  search(): void {
    this.page.pageNum = 1;
    this.loadData();
  }

  onPageIndexChange(pageIndex: number): void {
    this.page.pageNum = pageIndex;
    this.loadData();
  }

  onPageSizeChange(pageSize: number): void {
    this.page.pageSize = pageSize;
    this.page.pageNum = 1;
    this.loadData();
  }

  openUpload(item?: HazardousMaterialItem): void {
    const modal = this.modalService.create({
      nzTitle: '新增有害物质文件',
      nzContent: HazardousMaterialUploadModalComponent,
      nzWidth: '600px',
      nzStyle: { top: '10vh' },
      nzData: {
        customerName: item?.customerName,
        isUpdate: false
      },
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
          loading: false,
          onClick: (instance: HazardousMaterialUploadModalComponent) => {
            const payload = instance.save();
            if (!payload) return false;
            instance.uploading = true;
            this.hazardousMaterialService.upload(payload).subscribe({
              next: (success: boolean) => {
                instance.uploading = false;
                if (success) {
                  this.message.success('上传成功');
                  modal.destroy();
                  this.loadData();
                } else {
                  this.message.error('上传失败');
                }
              },
              error: (err: any) => {
                instance.uploading = false;
                this.message.error('上传失败：' + (err?.error?.message || '未知错误'));
              }
            });
            return false;
          }
        },
        {
          label: '取消',
          onClick: () => modal.destroy()
        }
      ]
    });
  }

  openUpdate(file: HazardousMaterialFileItem): void {
    const modal = this.modalService.create({
      nzTitle: '更新有害物质文件',
      nzContent: HazardousMaterialUploadModalComponent,
      nzWidth: '600px',
      nzStyle: { top: '10vh' },
      nzData: {
        isUpdate: true,
        currentFile: file
      },
      nzFooter: [
        {
          label: '确定更新',
          type: 'primary',
          loading: false,
          onClick: (instance: HazardousMaterialUploadModalComponent) => {
            const payload = instance.save();
            if (!payload) return false;
            if (!payload.files || payload.files.length === 0) return false;
            instance.uploading = true;
            const fileId = String(file.id);
            const description = payload.remark || '';
            const uploadFile = payload.files[0];
            this.hazardousMaterialService.update(fileId, description, uploadFile).subscribe({
              next: (success: boolean) => {
                instance.uploading = false;
                if (success) {
                  this.message.success('更新成功');
                  modal.destroy();
                  this.loadData();
                } else {
                  this.message.error('更新失败');
                }
              },
              error: (err: any) => {
                instance.uploading = false;
                this.message.error('更新失败：' + (err?.error?.message || '未知错误'));
              }
            });
            return false;
          }
        },
        {
          label: '取消',
          onClick: () => modal.destroy()
        }
      ]
    });
  }

  confirmDelete(item: HazardousMaterialItem): void {
    this.modalService.confirm({
      nzTitle: '确认删除',
      nzContent: `确认删除客户“${item.customerName}”的有害物质数据？`,
      nzOkText: '删除',
      nzOkDanger: true,
      nzCancelText: '取消',
      nzOnOk: () => new Promise<void>((resolve, reject) => {
        // 收集该客户的所有文件ID
        const fileIds = (item.files || []).map(file => String(file.id)).filter(id => !!id);
        
        if (fileIds.length === 0) {
          this.message.warning('该客户没有文件可删除');
          reject();
          return;
        }
        
        // 批量删除所有文件
        this.hazardousMaterialService.batchDelete(fileIds).subscribe({
          next: (deletedCount) => {
            if (deletedCount > 0) {
              this.message.success(`成功删除${deletedCount}个文件`);
              this.loadData();
              resolve();
            } else {
              this.message.error('删除失败');
              reject();
            }
          },
          error: (err: any) => {
            this.message.error('删除失败：' + (err?.error?.message || '未知错误'));
            reject();
          }
        });
      })
    });
  }

  openHistory(file: HazardousMaterialFileItem, customerName: string, customerCode?: string): void {
    if (!file || !file.id) {
      this.message.error('文件记录ID无效');
      return;
    }
    
    this.modalService.create({
      nzTitle: '查看更新履历',
      nzContent: HazardousMaterialHistoryModalComponent,
      nzWidth: '1100px',
      nzStyle: { top: '8vh', height: '80vh' },
      nzBodyStyle: { padding: '12px', height: 'calc(80vh - 55px)', overflow: 'auto' },
      nzNoAnimation: true,
      nzData: {
        customerName,
        customerCode: customerCode || '',
        fileName: file.fileName,
        currentVersion: file.version,
        substanceId: String(file.id)
      },
      nzFooter: null
    });
  }

  viewFile(fileUuid: string, fileName: string): void {
    if (!fileUuid) {
      this.message.warning('文件不存在');
      return;
    }
    const tokenHeader = this.settings.ssoTokenHeader || 'Access-Token';
    const token = this.settings.getToken() || '';
    const headers = new HttpHeaders({ [tokenHeader]: token });
    const url = `api/emc-formula/file/download/${fileUuid}?view=false`;
    this.http.post(url, null, { headers, observe: 'response', responseType: 'blob' })
      .subscribe({
        next: (res: HttpResponse<Blob>) => {
          const blob = res.body;
          if (!blob) {
            this.message.error('下载失败：文件内容为空');
            return;
          }
          const finalName = (fileName || '').trim() || this.parseFilename(res.headers.get('content-disposition')) || fileUuid;
          const objectUrl = URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = objectUrl;
          a.download = finalName;
          document.body.appendChild(a);
          a.click();
          a.remove();
          URL.revokeObjectURL(objectUrl);
        },
        error: (err) => {
          this.message.error('下载失败：' + (err?.error?.message || '未知错误'));
        }
      });
  }

  trackByFn(index: number, item: HazardousMaterialItem): string | number {
    return item.customerId || index;
  }

  trackByFlattenedFn(index: number, row: FlattenedRow): string {
    return `${row.customer.customerId}_${row.file?.id || 'empty'}_${index}`;
  }

  confirmDeleteFile(file: HazardousMaterialFileItem): void {
    this.modalService.confirm({
      nzTitle: '确认删除',
      nzContent: `确定要删除文件"${file.fileName}"吗？`,
      nzOkText: '删除',
      nzOkDanger: true,
      nzCancelText: '取消',
      nzOnOk: () => new Promise<void>((resolve, reject) => {
        const fileId = String(file.id);
        if (!fileId) {
          this.message.error('文件ID无效');
          reject();
          return;
        }
        
        this.hazardousMaterialService.delete(fileId).subscribe({
          next: (success) => {
            if (success) {
              this.message.success('删除成功');
              this.loadData();
              resolve();
            } else {
              this.message.error('删除失败');
              reject();
            }
          },
          error: (err: any) => {
            this.message.error('删除失败：' + (err?.error?.message || '未知错误'));
            reject();
          }
        });
      })
    });
  }

  /**
   * 切换全选状态
   */
  toggleSelectAll(): void {
    if (this.selectAll) {
      // 取消全选
      this.selectedCustomerIds.clear();
      this.selectAll = false;
    } else {
      // 全选(只选择非固定客户)
      this.dataSet.forEach(customer => {
        if (!customer.isFixed) {
          this.selectedCustomerIds.add(customer.customerId);
        }
      });
      this.selectAll = true;
    }
    this.cdr.detectChanges();
  }

  /**
   * 切换单个客户的选择状态
   */
  toggleCustomerSelect(customerId: string | number): void {
    if (this.selectedCustomerIds.has(customerId)) {
      this.selectedCustomerIds.delete(customerId);
    } else {
      this.selectedCustomerIds.add(customerId);
    }
    
    // 更新全选状态
    this.updateSelectAllState();
    this.cdr.detectChanges();
  }

  /**
   * 检查客户是否被选中
   */
  isCustomerSelected(customerId: string | number): boolean {
    return this.selectedCustomerIds.has(customerId);
  }

  /**
   * 批量删除选中的客户
   */
  batchDelete(): void {
    if (this.selectedCustomerIds.size === 0) {
      this.message.warning('请先选择要删除的客户');
      return;
    }

    const selectedCount = this.selectedCustomerIds.size;
    const customerNames = this.dataSet
      .filter(c => this.selectedCustomerIds.has(c.customerId))
      .map(c => c.customerName)
      .join('、');

    this.modalService.confirm({
      nzTitle: '确认批量删除',
      nzContent: `确认删除以下${selectedCount}个客户的有害物质数据？<br/><br/>${customerNames}`,
      nzOkText: '删除',
      nzOkDanger: true,
      nzCancelText: '取消',
      nzOnOk: () => new Promise<void>((resolve, reject) => {
        const customerIds = Array.from(this.selectedCustomerIds).map(id => String(id)).filter(id => !!id);
        
        if (customerIds.length === 0) {
          this.message.error('客户ID无效');
          reject();
          return;
        }

        this.hazardousMaterialService.batchDelete(customerIds).subscribe({
          next: (_deletedCount) => {
            this.selectedCustomerIds.clear();
            this.selectAll = false;
            this.loadData();
            resolve();
          },
          error: (err: any) => {
            this.message.error('删除失败：' + (err?.error?.message || '未知错误'));
            reject();
          }
        });
      })
    });
  }

  private parseFilename(contentDisposition: string | null): string {
    if (!contentDisposition) return '';
    const value = contentDisposition;
    const starMatch = value.match(/filename\*=UTF-8''([^;]+)/i);
    if (starMatch && starMatch[1]) {
      try {
        return decodeURIComponent(starMatch[1].trim());
      } catch {
        return starMatch[1].trim();
      }
    }
    const match = value.match(/filename="([^"]+)"/i) || value.match(/filename=([^;]+)/i);
    if (match && match[1]) return match[1].trim().replace(/^"|"$/g, '');
    return '';
  }

  private loadData(): void {
    this.loading = true;
    const keyword = this.searchForm.get('keyword')?.value?.trim() || '';

    this.hazardousMaterialService.list({
      keyword,
      pageParam: {
        pageNum: this.page.pageNum,
        pageSize: this.page.pageSize
      }
    }).subscribe(res => {
      this.dataSet = res.list || [];
      this.total = res.total || 0;
      
      // 计算可选择的客户数量
      this.selectableCustomerCount = this.dataSet.filter(c => !c.isFixed).length;
      
      // 更新全选状态
      this.updateSelectAllState();
      
      this.flattenData();
      this.loading = false;
      this.cdr.detectChanges();
    });
  }

  /**
   * 将客户数据扁平化为表格行数据,支持行合并
   */
  private flattenData(): void {
    this.flattenedData = [];
    let serialNumber = (this.page.pageNum - 1) * this.page.pageSize + 1;

    this.dataSet.forEach(customer => {
      const files = customer.files || [];
      const rowSpan = files.length > 0 ? files.length : 1;

      if (files.length === 0) {
        // 没有文件的客户
        this.flattenedData.push({
          customer,
          file: null,
          isFirstFile: true,
          rowSpan: 1,
          serialNumber,
          customerCode: customer.customerCode,
          customerName: customer.customerName
        });
      } else {
        // 有文件的客户
        files.forEach((file, fileIndex) => {
          this.flattenedData.push({
            customer,
            file,
            isFirstFile: fileIndex === 0,
            rowSpan,
            serialNumber,
            customerCode: customer.customerCode,
            customerName: customer.customerName
          });
        });
      }

      serialNumber++;
    });
  }

  /**
   * 更新全选状态
   */
  private updateSelectAllState(): void {
    const selectableCount = this.dataSet.filter(c => !c.isFixed).length;
    const selectedCount = this.selectedCustomerIds.size;
    this.selectAll = selectableCount > 0 && selectedCount === selectableCount;
  }

}
