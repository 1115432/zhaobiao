import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { ProductCategoryModalComponent } from './product-category-modal/product-category-modal.component';
import { ProductCategoryItem, ProjectCategoryOption } from './interface';
import { ProductCategoryService } from './product-category.service';

@Component({
  selector: 'app-product-category',
  templateUrl: './product-category.component.html',
  styleUrls: ['./product-category.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProductCategoryComponent implements OnInit {

  dataSet: ProductCategoryItem[] = [];
  loading = false;
  total = 0;
  page = {
    pageNum: 1,
    pageSize: 10
  };
  projectCategoryOptions: ProjectCategoryOption[] = [];

  constructor(
    private message: NzMessageService,
    private modalService: NzModalService,
    private cdr: ChangeDetectorRef,
    private productCategoryService: ProductCategoryService
  ) { }

  ngOnInit(): void {
    this.loadProjectCategoryOptions();
    this.loadData();
  }

  add(): void {
    const modal = this.modalService.create({
      nzTitle: '新建分类',
      nzContent: ProductCategoryModalComponent,
      nzWidth: '700px',
      nzStyle: { top: '10vh' },
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
          onClick: (instance: ProductCategoryModalComponent) => {
            const payload = instance.getPayload();
            if (!payload) return false;

            this.productCategoryService.create(payload).subscribe({
              next: () => {
                this.message.success('创建成功');
                modal.destroy();
                this.page.pageNum = 1;
                this.loadData();
              },
              error: (err) => {
                const errMsg = err?.error?.msg || '创建失败';
                this.message.error(errMsg === '产品分类名称已存在' ? '产品分类已存在' : errMsg);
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
      modal.componentInstance.projectCategoryOptions = this.projectCategoryOptions;
      modal.componentInstance.existingCategories = this.dataSet;
      modal.componentInstance.modalRef = modal;
    }
  }

  edit(item: ProductCategoryItem): void {
    const modal = this.modalService.create({
      nzTitle: '编辑分类',
      nzContent: ProductCategoryModalComponent,
      nzWidth: '700px',
      nzStyle: { top: '10vh' },
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
          onClick: (instance: ProductCategoryModalComponent) => {
            const payload = instance.getPayload();
            if (!payload) return false;

            this.productCategoryService.update({
              id: item.id,
              categoryName: payload.categoryName,
              projectCategoryIds: payload.projectCategoryIds
            }).subscribe({
              next: () => {
                this.message.success('更新成功');
                modal.destroy();
                this.loadData();
              },
              error: (err) => {
                const errMsg =
                  err?.message ||
                  err?.error?.message ||
                  err?.error?.msg ||
                  '更新失败';
                this.message.error(errMsg === '产品分类名称已存在' ? '产品分类已存在' : errMsg);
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
      modal.componentInstance.projectCategoryOptions = this.projectCategoryOptions;
      modal.componentInstance.existingCategories = this.dataSet;
      modal.componentInstance.data = { item };
      modal.componentInstance.modalRef = modal;
    }
  }

  delete(item: ProductCategoryItem): void {
    this.productCategoryService.delete(item.id).subscribe({
      next: (result) => {
        if (result === 'used') {
          this.message.warning('已被项目使用，不支持删除。');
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

  onDeleteUsedClick(): void {
    this.message.warning('已被项目使用，不支持删除。');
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

  trackByFn(index: number, item: ProductCategoryItem): string | number {
    return item.id || index;
  }

  private loadProjectCategoryOptions(): void {
    this.productCategoryService.listProjectCategoryOptions().subscribe({
      next: (options) => {
        this.projectCategoryOptions = options || [];
        this.cdr.detectChanges();
      },
      error: () => {
        this.projectCategoryOptions = [];
      }
    });
  }

  private loadData(): void {
    this.loading = true;
    this.productCategoryService.list({
      pageParam: {
        pageNum: this.page.pageNum,
        pageSize: this.page.pageSize
      }
    }).subscribe({
      next: (res) => {
        this.dataSet = (res.list || []).map(item => {
          const canDelete: any = (item as any).canDelete;
          if (canDelete === undefined || canDelete === null) {
            return item;
          }
          return {
            ...item,
            canDelete: !!canDelete
          };
        });
        this.total = res.total || 0;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.dataSet = [];
        this.total = 0;
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

}
