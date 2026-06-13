import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { ProjectItem } from './interface';
import { ProjectListService } from './project-list.service';
import { ProductCategoryItem } from '../product-category/interface';
import { ProjectCreateModalComponent } from './project-create-modal/project-create-modal.component';
import { DevelopmentPlanModalComponent } from './development-plan-modal/development-plan-modal.component';

@Component({
  selector: 'app-project-list',
  templateUrl: './project-list.component.html',
  styleUrls: ['./project-list.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProjectListComponent implements OnInit {

  activeTab: 'customer' | 'research' = 'customer';

  searchForm!: FormGroup;
  dataSet: ProjectItem[] = [];
  loading = false;
  total = 0;
  page = { pageNum: 1, pageSize: 10 };

  researchSearchForm!: FormGroup;
  researchDataSet: ProjectItem[] = [];
  researchLoading = false;
  researchTotal = 0;
  researchPage = { pageNum: 1, pageSize: 10 };

  productCategoryList: ProductCategoryItem[] = [];

  constructor(
    private fb: FormBuilder,
    private message: NzMessageService,
    private modalService: NzModalService,
    private cdr: ChangeDetectorRef,
    private router: Router,
    private route: ActivatedRoute,
    private projectService: ProjectListService
  ) {
    this.searchForm = this.fb.group({
      projectName: [''],
      status: [null],
      productCategoryId: [null],
      dateRange: [null],
      customerKeyword: ['']
    });
    this.researchSearchForm = this.fb.group({
      projectName: [''],
      status: [null]
    });
  }

  ngOnInit(): void {
    this.loadProductCategories();
    this.loadData();
    this.loadResearchData();
  }

  switchTab(tab: 'customer' | 'research'): void {
    this.activeTab = tab;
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

  loadData(): void {
    this.loading = true;
    const formValue = this.searchForm.value;

    const query: any = {
      pageParam: {
        pageNum: this.page.pageNum,
        pageSize: this.page.pageSize
      },
      projectName: formValue.projectName || undefined,
      status: formValue.status || undefined,
      productCategoryId: formValue.productCategoryId || undefined,
      customerKeyword: formValue.customerKeyword || undefined,
      projectType: '客户类'
    };

    if (formValue.dateRange && formValue.dateRange.length === 2) {
      const startDate = formValue.dateRange[0];
      const endDate = formValue.dateRange[1];
      if (startDate) {
        query.planStartMonth = this.formatMonth(startDate);
      }
      if (endDate) {
        query.planEndMonth = this.formatMonth(endDate);
      }
    }

    this.projectService.list(query).subscribe({
      next: (res) => {
        this.dataSet = res.list || [];
        this.total = res.total || 0;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.message.error(err?.error?.msg || '加载数据失败');
        this.dataSet = [];
        this.total = 0;
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  onPageIndexChange(pageNum: number): void {
    this.page.pageNum = pageNum;
    this.loadData();
  }

  onPageSizeChange(pageSize: number): void {
    this.page.pageSize = pageSize;
    this.page.pageNum = 1;
    this.loadData();
  }

  trackByFn(index: number, item: ProjectItem): string | number {
    return item.id || index;
  }

  addProject(): void {
    const createType = this.activeTab;
    const modalTitle = createType === 'research' ? '新建项目' : '新建项目';
    const modalWidth = createType === 'research' ? '700px' : '1180px';

    const modal = this.modalService.create({
      nzTitle: modalTitle,
      nzContent: ProjectCreateModalComponent,
      nzWidth: modalWidth,
      nzStyle: { top: '10vh' },
      nzBodyStyle: { padding: '0', maxHeight: 'calc(80vh - 110px)', overflow: 'auto' },
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
          loading: (instance: ProjectCreateModalComponent) => !!instance?.saving,
          onClick: (instance: ProjectCreateModalComponent) => {
            instance.save();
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
      modal.componentInstance.createType = createType;
    }

    modal.afterClose.subscribe(result => {
      if (result?.success) {
        if (createType === 'customer') {
          this.loadData();
          if (result.projectId) {
            this.openDevelopmentPlanModal(result.projectId);
          }
        } else {
          this.loadResearchData();
        }
      }
    });
  }

  viewDetail(item: ProjectItem): void {
    this.router.navigate(['detail', item.id], { relativeTo: this.route, queryParams: { projectType: item.projectType || this.activeTab } });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case '进行中': return 'status-tag status-running';
      case '终止': return 'status-tag status-terminated';
      case '已完成': return 'status-tag status-completed';
      default: return '';
    }
  }

  formatPeriod(startDate?: string, endDate?: string): string {
    if (!startDate && !endDate) return '-';
    const start = this.normalizePlanMonthForList(startDate);
    const end = this.normalizePlanMonthForList(endDate);
    if (!start && !end) return '-';
    return `${start}~${end}`;
  }

  searchResearch(): void {
    this.researchPage.pageNum = 1;
    this.loadResearchData();
  }

  resetResearch(): void {
    this.researchSearchForm.reset();
    this.researchPage.pageNum = 1;
    this.loadResearchData();
  }

  loadResearchData(): void {
    this.researchLoading = true;
    const formValue = this.researchSearchForm.value;

    const query: any = {
      pageParam: {
        pageNum: this.researchPage.pageNum,
        pageSize: this.researchPage.pageSize
      },
      projectName: formValue.projectName || undefined,
      status: formValue.status || undefined,
      projectType: '基础研究类'
    };

    // 基础研究类列表复用客户类接口加projectType过滤
    this.projectService.list(query).subscribe({
      next: (res) => {
        this.researchDataSet = res.list || [];
        this.researchTotal = res.total || 0;
        this.researchLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.message.error(err?.error?.msg || '加载数据失败');
        this.researchDataSet = [];
        this.researchTotal = 0;
        this.researchLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  onResearchPageIndexChange(pageNum: number): void {
    this.researchPage.pageNum = pageNum;
    this.loadResearchData();
  }

  onResearchPageSizeChange(pageSize: number): void {
    this.researchPage.pageSize = pageSize;
    this.researchPage.pageNum = 1;
    this.loadResearchData();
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

  /** 列表展示与新建/详情一致：计划起止按月份，接口多为 yyyy-MM-dd 时取前 7 位 */
  private normalizePlanMonthForList(value?: string): string {
    const s = (value || '').trim();
    if (!s) return '';
    if (s.length >= 7 && s.charAt(4) === '-') {
      return s.substring(0, 7);
    }
    return s;
  }

  private formatMonth(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    return `${year}-${month}`;
  }

  private openDevelopmentPlanModal(projectId: string): void {
    const modal = this.modalService.create({
      nzTitle: '制定开发计划',
      nzContent: DevelopmentPlanModalComponent,
      nzWidth: '1180px',
      nzStyle: { top: '10vh' },
      nzBodyStyle: { padding: '0', maxHeight: 'calc(80vh - 110px)', overflow: 'auto' },
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
          onClick: (instance: DevelopmentPlanModalComponent) => {
            instance.save();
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
      modal.componentInstance.projectId = projectId;
    }

    modal.afterClose.subscribe(result => {
      if (result?.success) {
        this.loadData();
      }
    });
  }
}
