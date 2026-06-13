import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { CustomerApi, CustomerImportResult, CustomerVo } from '@core/api/public_api';
import { HttpStatus } from '@core/interface';
import { CustomerModalComponent } from './customer-modal/customer-modal.component';
import { CustomerImportModalComponent } from './customer-import-modal/customer-import-modal.component';
import { CustomerImportResultModalComponent } from './customer-import-result-modal/customer-import-result-modal.component';

@Component({
  selector: 'app-customer-management',
  templateUrl: './customer-management.component.html',
  styleUrls: ['./customer-management.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CustomerManagementComponent implements OnInit {

  searchForm: FormGroup;
  dataSet: CustomerVo[] = [];
  loading = false;
  total = 0;
  page = {
    pageNum: 1,
    pageSize: 10
  };

  constructor(
    private fb: FormBuilder,
    private message: NzMessageService,
    private modalService: NzModalService,
    private cdr: ChangeDetectorRef,
    private customerApi: CustomerApi
  ) {
    this.searchForm = this.fb.group({
      keyword: ['']
    });
  }

  openImport(): void {
    const modal = this.modalService.create({
      nzTitle: '导入客户',
      nzContent: CustomerImportModalComponent,
      nzWidth: '520px',
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
          loading: (instance: CustomerImportModalComponent) => !!instance?.uploading,
          disabled: (instance: CustomerImportModalComponent) => !!instance?.uploading,
          onClick: (instance: CustomerImportModalComponent) => {
            if (instance?.uploading) {
              return false;
            }
            const file = instance.save();
            if (!file) {
              return false;
            }
            instance.setUploading(true);
            this.customerApi.importCustomers(file).subscribe({
              next: (res) => {
                instance.setUploading(false);
                if (res.code === HttpStatus.Success) {
                  modal.destroy();
                  this.openImportResult(res.data);
                  this.loadData();
                } else {
                  this.message.error(res.message || '导入失败');
                }
              },
              error: (err) => {
                instance.setUploading(false);
                this.message.error('导入失败：' + (err?.error?.message || '未知错误'));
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

  openImportResult(result: CustomerImportResult): void {
    const modal = this.modalService.create({
      nzTitle: '导入结果',
      nzContent: CustomerImportResultModalComponent,
      nzWidth: '420px',
      nzData: {
        result
      },
      nzFooter: [
        {
          label: '关闭',
          type: 'primary',
          onClick: () => modal.destroy()
        }
      ]
    });
  }

  ngOnInit(): void {
    this.loadData();
  }

  search(): void {
    this.page.pageNum = 1;
    this.loadData();
  }

  reset(): void {
    this.searchForm.reset();
    this.page.pageNum = 1;
    this.loadData();
  }

  add(): void {
    const modal = this.modalService.create({
      nzTitle: '新增客户',
      nzContent: CustomerModalComponent,
      nzWidth: '500px',
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
          onClick: (instance: CustomerModalComponent) => {
            instance.save().then((result) => {
              if (result) {
                this.customerApi.add(result).subscribe({
                  next: (res) => {
                    if (res.code === HttpStatus.Success) {
                      modal.destroy();
                      this.message.success('新增成功');
                      this.loadData();
                    } else {
                      if (this.applyFieldError(instance, res)) {
                        return;
                      }
                      this.message.error(res.message || '新增失败');
                    }
                  },
                  error: () => {
                    this.message.error('新增失败');
                  }
                });
              }
            });
          }
        },
        {
          label: '取消',
          onClick: () => modal.destroy()
        }
      ]
    });
  }

  edit(item: CustomerVo): void {
    const modal = this.modalService.create({
      nzTitle: '编辑客户',
      nzContent: CustomerModalComponent,
      nzWidth: '500px',
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
          onClick: (instance: CustomerModalComponent) => {
            instance.save().then((result) => {
              if (result) {
                this.customerApi.update({ ...result, id: item.id }).subscribe({
                  next: (res) => {
                    if (res.code === HttpStatus.Success) {
                      modal.destroy();
                      this.message.success('编辑成功');
                      this.loadData();
                    } else {
                      if (this.applyFieldError(instance, res)) {
                        return;
                      }
                      this.message.error(res.message || '编辑失败');
                    }
                  },
                  error: () => {
                    this.message.error('编辑失败');
                  }
                });
              }
            });
          }
        },
        {
          label: '取消',
          onClick: () => modal.destroy()
        }
      ]
    });

    if (modal.componentInstance) {
      modal.componentInstance.data = { item };
    }
  }

  delete(item: CustomerVo): void {
    // 先调用接口检查是否可删除
    this.customerApi.checkDeletable(item.id).subscribe({
      next: (res) => {
        if (res.code === HttpStatus.Success) {
          if (res.data) {
            // 可以删除，执行删除操作
            this.customerApi.delete(item.id).subscribe({
              next: (deleteRes) => {
                if (deleteRes.code === HttpStatus.Success) {
                  this.message.success('删除成功');
                  this.loadData();
                } else {
                  this.message.error(deleteRes.message || '删除失败');
                }
              },
              error: () => {
                this.message.error('删除失败');
              }
            });
          } else {
            // 不可删除
            this.message.error('该客户已在项目或有害物质中使用，不允许删除');
          }
        } else {
          this.message.error(res.message || '检查失败');
        }
      },
      error: () => {
        this.message.error('检查失败');
      }
    });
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

  trackByFn(index: number, item: CustomerVo): string | number {
    return item.id ?? index;
  }

  private loadData(): void {
    this.loading = true;
    const keyword = this.searchForm.get('keyword')?.value?.trim() || '';

    const query = {
      keyword,
      pageParam: {
        pageNum: this.page.pageNum,
        pageSize: this.page.pageSize
      }
    };

    this.customerApi.list(query).subscribe({
      next: (res) => {
        if (res.code === HttpStatus.Success) {
          this.dataSet = res.data || [];
          this.total = res.page?.total || 0;
        } else {
          this.message.error(res.message || '查询失败');
        }
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.message.error('查询失败');
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  private applyFieldError(instance: CustomerModalComponent, res: any): boolean {
    const param = res?.param
      ?? res?.data?.param
      ?? res?.data;
    const message = res?.message ?? res?.msg;
    const code = Number(res?.code);
    const paramText = typeof param === 'string' ? param : String(param ?? '');
    if (paramText === 'code') {
      instance.setFieldError('code', message || '代码已存在');
      return true;
    }
    if (paramText === 'name') {
      instance.setFieldError('name', message || '客户已存在');
      return true;
    }

    if (code === 10060 && typeof message === 'string') {
      if (message.includes('代码')) {
        instance.setFieldError('code', message);
        return true;
      }
      if (message.includes('客户')) {
        instance.setFieldError('name', message);
        return true;
      }
    }
    return false;
  }
}
