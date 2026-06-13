import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { ProjectDetailService } from './project-detail.service';
import { ProjectDetailInfo, ProjectStatistics } from './interface';
import { ProjectCreateModalComponent } from '../project-list/project-create-modal/project-create-modal.component';
import { DevelopmentPlanModalComponent } from '../project-list/development-plan-modal/development-plan-modal.component';

@Component({
  selector: 'app-project-detail',
  templateUrl: './project-detail.component.html',
  styleUrls: ['./project-detail.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProjectDetailComponent implements OnInit {

  projectId!: string;
  projectType: string = 'customer'; // 'customer' | 'research'
  projectInfo: ProjectDetailInfo | null = null;
  statistics: ProjectStatistics | null = null;
  loading = false;
  activeTab = 'content';
  initialFiles: Array<{ id: string; name: string }> = [];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private message: NzMessageService,
    private modalService: NzModalService,
    private cdr: ChangeDetectorRef,
    private projectDetailService: ProjectDetailService
  ) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      const pt = params['projectType'];
      if (pt === 'research' || pt === '基础研究类') {
        this.projectType = 'research';
        this.activeTab = 'data'; // 基础研究类默认显示关联数据Tab
      } else {
        this.projectType = 'customer';
        this.activeTab = 'content';
      }
    });

    this.route.params.subscribe(params => {
      this.projectId = params['id'];
      if (this.projectId) {
        this.loadProjectData();
      }
    });
  }

  loadProjectData(): void {
    this.loading = true;
    this.projectDetailService.getProjectDetail(this.projectId).subscribe({
      next: (data) => {
        this.projectInfo = data;
        this.initialFiles = this.buildInitialFiles();
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.message.error('加载项目信息失败');
        this.loading = false;
        this.cdr.detectChanges();
      }
    });

    this.projectDetailService.getProjectStatistics(this.projectId).subscribe({
      next: (data) => {
        this.statistics = data;
        this.cdr.detectChanges();
      }
    });
  }

  onTabChange(tab: string): void {
    this.activeTab = tab;
  }

  getStatusClass(status: string): string {
    switch (status) {
      case '进行中': return 'status-running';
      case '已完成': return 'status-completed';
      case '终止': return 'status-terminated';
      default: return '';
    }
  }

  downloadFile(fileId: string): void {
    if (fileId) {
      const file = this.initialFiles.find(f => f.id === fileId);
      this.projectDetailService.downloadInitialFile(fileId).subscribe({
        next: (blob) => {
          const url = window.URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = url;
          a.download = file?.name || '文件下载';
          a.click();
          window.URL.revokeObjectURL(url);
        },
        error: () => {
          this.message.error('文件下载失败');
        }
      });
    }
  }

  goBack(): void {
    this.router.navigate(['/apqp-project-management/project-list']);
  }

  /** 基础研究类 - 生成客户类项目 */
  generateCustomerProject(): void {
    if (!this.projectInfo) {
      this.message.warning('项目信息未加载');
      return;
    }

    const modal = this.modalService.create({
      nzTitle: '新建项目',
      nzContent: ProjectCreateModalComponent,
      nzWidth: '1180px',
      nzStyle: { top: '10vh' },
      nzBodyStyle: { padding: '0', maxHeight: 'calc(80vh - 110px)', overflow: 'auto' },
      nzFooter: [
        {
          label: '确定',
          type: 'primary',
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
      modal.componentInstance.createType = 'customer';
      modal.componentInstance.prefillData = {
        projectName: this.projectInfo.projectName,
        productGroup: this.projectInfo.productGroup,
        relatedResearchProjectId: this.projectId
      };
    }

    modal.afterClose.subscribe(result => {
      if (result?.success) {
        this.message.success('客户类项目创建成功');
        if (result.projectId) {
          this.openDevelopmentPlanModal(result.projectId);
        }
      }
    });
  }

  private buildInitialFiles(): Array<{ id: string; name: string }> {
    if (!this.projectInfo?.initialFileId || !this.projectInfo?.initialFileName) return [];
    const ids = this.projectInfo.initialFileId.split(',');
    const names = this.projectInfo.initialFileName.split(',');
    return ids.map((id, i) => ({ id: id.trim(), name: (names[i] || '').trim() }));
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
  }
}
