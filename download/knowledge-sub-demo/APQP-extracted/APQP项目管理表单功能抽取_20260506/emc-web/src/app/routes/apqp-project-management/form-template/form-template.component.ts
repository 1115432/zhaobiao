import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { FormTemplateModalComponent } from './form-template-modal/form-template-modal.component';
import { FormTplItem } from './interface';
import { FormTemplateService } from './form-template.service';
import { ReferenceRulesPanelComponent } from './reference-rules-panel/reference-rules-panel.component';

@Component({
  selector: 'app-form-template',
  template: `
    <div class="mat-layout-shadow" style="padding: 0 20px 0 20px;">
      <app-page-title title="表单模板库">
        <button nz-button nzType="primary" (click)="add()">
          <i nz-icon nzType="plus"></i> 新建模板
        </button>
      </app-page-title>
      <div class="search-bar">
        <nz-input-group nzSearch [nzAddOnAfter]="suffixIconButton" style="width: 300px;">
          <input type="text" nz-input placeholder="搜索表单名称/文件编号" [(ngModel)]="searchKeyword" (keyup.enter)="onSearch()" />
        </nz-input-group>
        <ng-template #suffixIconButton>
          <button nz-button nzType="primary" nzSearch (click)="onSearch()">
            <i nz-icon nzType="search"></i>
          </button>
        </ng-template>
        <nz-select [(ngModel)]="enabledFilter" style="width: 120px; margin-left: 12px;" nzPlaceHolder="启用状态" nzAllowClear (ngModelChange)="onSearch()">
          <nz-option [nzValue]="1" nzLabel="启用"></nz-option>
          <nz-option [nzValue]="0" nzLabel="停用"></nz-option>
        </nz-select>
      </div>
      <nz-table
        #basicTable
        [nzData]="dataSet"
        [nzLoading]="loading"
        [nzTotal]="total"
        [nzShowTotal]="totalTpl"
        [nzPageIndex]="page.pageNum"
        [nzPageSize]="page.pageSize"
        [nzFrontPagination]="false"
        [nzShowSizeChanger]="true"
        [nzPageSizeOptions]="[10, 20, 50]"
        (nzPageIndexChange)="onPageIndexChange($event)"
        (nzPageSizeChange)="onPageSizeChange($event)"
        nzShowPagination
        nzBordered
        nzSize="middle"
      >
        <thead>
          <tr>
            <th nzWidth="200px">表单名称</th>
            <th nzWidth="120px">文件编号</th>
            <th nzWidth="120px">页面标识</th>
            <th nzWidth="80px">版本</th>
            <th nzWidth="80px">状态</th>
            <th nzWidth="160px">更新时间</th>
            <th nzWidth="220px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let item of basicTable.data; trackBy: trackByFn">
            <td>{{ item.formName }}</td>
            <td>{{ item.fileCode }}</td>
            <td>{{ item.pageKey }}</td>
            <td>{{ item.tplVersion || '-' }}</td>
            <td>
              <nz-tag [nzColor]="item.enabled === 1 ? 'green' : 'default'">
                {{ item.enabled === 1 ? '启用' : '停用' }}
              </nz-tag>
            </td>
            <td>{{ item.updateTime | date:'yyyy-MM-dd HH:mm' }}</td>
            <td>
              <a nz-button nzType="link" nzSize="small" (click)="openReferenceRules(item)">引用规则</a>
              <nz-divider nzType="vertical"></nz-divider>
              <a nz-button nzType="link" nzSize="small" (click)="edit(item)">编辑</a>
              <nz-divider nzType="vertical"></nz-divider>
              <a nz-button nzType="link" nzSize="small" nz-popconfirm nzPopconfirmTitle="确定删除该模板？" (nzOnConfirm)="delete(item)">删除</a>
            </td>
          </tr>
        </tbody>
        <ng-template #totalTpl let-total>
          <span>共&nbsp;{{total}}&nbsp;条数据&nbsp;</span>
        </ng-template>
      </nz-table>
    </div>
  `,
  styles: [`
    .search-bar {
      padding: 16px 0;
      display: flex;
      align-items: center;
    }
    nz-table {
      margin: 0 0 24px 0;
    }
  `],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FormTemplateComponent implements OnInit {

  dataSet: FormTplItem[] = [];
  loading = false;
  total = 0;
  page = {
    pageNum: 1,
    pageSize: 10
  };
  searchKeyword = '';
  enabledFilter?: number;

  constructor(
    private message: NzMessageService,
    private modalService: NzModalService,
    private cdr: ChangeDetectorRef,
    private formTemplateService: FormTemplateService
  ) { }

  ngOnInit(): void {
    this.loadData();
  }

  onSearch(): void {
    this.page.pageNum = 1;
    this.loadData();
  }

  add(): void {
    const modal = this.modalService.create({
      nzTitle: '新建表单模板',
      nzContent: FormTemplateModalComponent,
      nzWidth: '600px',
      nzStyle: { top: '10vh' },
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
          onClick: (instance: FormTemplateModalComponent) => {
            const payload = instance.getPayload();
            if (!payload) return false;

            this.formTemplateService.create(payload).subscribe({
              next: () => {
                this.message.success('创建成功');
                modal.destroy();
                this.page.pageNum = 1;
                this.loadData();
              },
              error: (err) => {
                const errMsg = err?.error?.msg || '创建失败';
                this.message.error(errMsg);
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

    if (modal.componentInstance) {
      modal.componentInstance.modalRef = modal;
    }
  }

  openReferenceRules(item: FormTplItem): void {
    this.modalService.create({
      nzTitle: '表单引用规则配置',
      nzContent: ReferenceRulesPanelComponent,
      nzData: { formTplId: item.id, formName: item.formName },
      nzWidth: 960,
      nzStyle: { top: '24px' },
      nzFooter: null,
      nzMaskClosable: false,
      nzBodyStyle: { padding: '0', maxHeight: 'calc(100vh - 100px)', overflow: 'auto' }
    });
  }

  edit(item: FormTplItem): void {
    const modal = this.modalService.create({
      nzTitle: '编辑表单模板',
      nzContent: FormTemplateModalComponent,
      nzWidth: '600px',
      nzStyle: { top: '10vh' },
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
          onClick: (instance: FormTemplateModalComponent) => {
            const payload = instance.getPayload();
            if (!payload) return false;

            this.formTemplateService.update({
              id: item.id,
              ...payload
            }).subscribe({
              next: (res) => {
                if (!res) {
                  this.message.error('更新失败');
                  return;
                }
                this.message.success('更新成功');
                modal.destroy();
                this.loadData();
              },
              error: (err) => {
                const errMsg = err?.error?.msg || '更新失败';
                this.message.error(errMsg);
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

    if (modal.componentInstance) {
      modal.componentInstance.data = { item };
      modal.componentInstance.modalRef = modal;
    }
  }

  delete(item: FormTplItem): void {
    this.formTemplateService.delete(item.id).subscribe({
      next: (result) => {
        if (result === 'used') {
          this.message.warning('该模板已被引用，无法删除');
          return;
        }
        if (result === 'not_found') {
          this.message.error('数据不存在');
          return;
        }
        this.message.success('删除成功');
        if (this.page.pageNum > 1 && this.dataSet.length === 1) {
          this.page.pageNum = this.page.pageNum - 1;
        }
        this.loadData();
      },
      error: (err) => {
        const errMsg = err?.error?.msg || '删除失败';
        this.message.error(errMsg);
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

  trackByFn(index: number, item: FormTplItem): string | number {
    return item.id || index;
  }

  private loadData(): void {
    this.loading = true;
    const keyword = this.searchKeyword.trim();
    const baseQuery = {
      pageParam: {
        pageNum: this.page.pageNum,
        pageSize: this.page.pageSize
      },
      enabled: this.enabledFilter
    };
    if (!keyword) {
      this.fetchList(baseQuery);
      return;
    }
    this.formTemplateService.list({
      ...baseQuery,
      formName: keyword
    }).subscribe({
      next: (res) => {
        if ((res.list?.length || 0) > 0 || (res.total || 0) > 0) {
          this.applyListResult(res);
          return;
        }
        this.fetchList({
          ...baseQuery,
          fileCode: keyword
        });
      },
      error: () => this.handleLoadError()
    });
  }

  private fetchList(query: {
    pageParam: {
      pageNum: number;
      pageSize: number;
    };
    formName?: string;
    fileCode?: string;
    enabled?: number;
  }): void {
    this.formTemplateService.list(query).subscribe({
      next: (res) => this.applyListResult(res),
      error: () => this.handleLoadError()
    });
  }

  private applyListResult(res: { list: FormTplItem[]; total: number }): void {
    this.dataSet = res.list || [];
    this.total = res.total || 0;
    this.loading = false;
    this.cdr.detectChanges();
  }

  private handleLoadError(): void {
    this.dataSet = [];
    this.total = 0;
    this.loading = false;
    this.cdr.detectChanges();
  }
}
