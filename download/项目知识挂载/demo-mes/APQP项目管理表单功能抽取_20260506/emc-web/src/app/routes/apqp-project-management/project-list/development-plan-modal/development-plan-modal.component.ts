import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { NzModalRef } from 'ng-zorro-antd/modal';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzUploadFile } from 'ng-zorro-antd/upload';
import { DevelopmentPlanVo, DevelopmentPlanItemPayload } from '../interface';
import { ProjectListService } from '../project-list.service';

@Component({
  selector: 'app-development-plan-modal',
  templateUrl: './development-plan-modal.component.html',
  styleUrls: ['./development-plan-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class DevelopmentPlanModalComponent implements OnInit {

  modalRef!: NzModalRef;
  projectId!: string;
  projectName = '';
  projectCode = '';

  planItems: DevelopmentPlanVo[] = [];
  loading = false;
  saving = false;

  userList: Array<{ id: string; userName: string }> = [];

  constructor(
    private cdr: ChangeDetectorRef,
    private message: NzMessageService,
    private projectService: ProjectListService
  ) {}

  ngOnInit(): void {
    this.loadUserList();
    this.loadPlanTemplate();
  }

  downloadTemplate(): void {
    if (!this.projectId) {
      this.message.warning('项目ID不存在');
      return;
    }
    this.projectService.downloadPlanTemplate(this.projectId).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = '开发计划导入模板.xlsx';
        a.click();
        window.URL.revokeObjectURL(url);
        this.message.success('模板下载成功');
      },
      error: (err) => {
        this.message.error(err?.error?.msg || '下载模板失败');
      }
    });
  }

  beforeUpload = (file: NzUploadFile): boolean => {
    if (!this.projectId) {
      this.message.warning('项目ID不存在');
      return false;
    }
    this.projectService.importDevelopmentPlan(this.projectId, file as any).subscribe({
      next: (res) => {
        if (res.failCount > 0) {
          this.message.warning(`导入完成，成功${res.successCount}条，失败${res.failCount}条`);
        } else {
          this.message.success(`导入成功，共${res.successCount}条`);
        }
        this.loadPlanTemplate();
      },
      error: (err) => {
        this.message.error(err?.error?.msg || '导入失败');
      }
    });
    return false;
  }

  importData(): void {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = '.xlsx,.xls';
    input.onchange = (e: any) => {
      const file = e.target.files[0];
      if (file) {
        this.beforeUpload(file);
      }
    };
    input.click();
  }

  save(): void {
    if (!this.projectId) {
      this.message.warning('项目ID不存在');
      return;
    }
    this.saving = true;

    const items: DevelopmentPlanItemPayload[] = this.planItems.map(item => ({
      formId: item.formId,
      departmentId: item.departmentId,
      departmentName: item.departmentName,
      ownerId: item.ownerId,
      ownerName: item.ownerName,
      reviewerId: item.reviewerId,
      reviewerName: item.reviewerName,
      planCompleteDate: item.planCompleteDate ? this.formatDate(item.planCompleteDate) : undefined
    }));

    this.projectService.saveDevelopmentPlan({
      projectId: this.projectId,
      items
    }).subscribe({
      next: () => {
        this.saving = false;
        this.message.success('开发计划保存成功');
        this.modalRef.close({ success: true });
      },
      error: (err) => {
        this.saving = false;
        this.message.error(err?.error?.msg || '保存失败');
        this.cdr.detectChanges();
      }
    });
  }

  cancel(): void {
    this.modalRef.close();
  }

  isInUserList(userName: string): boolean {
    return this.userList.some(user => user.userName === userName);
  }

  getRowSpan(index: number): number {
    const currentStage = this.planItems[index].stageName;
    let count = 0;
    for (let i = index; i < this.planItems.length; i++) {
      if (this.planItems[i].stageName === currentStage) {
        count++;
      } else {
        break;
      }
    }
    return count;
  }

  isFirstOfStage(index: number): boolean {
    if (index === 0) return true;
    return this.planItems[index].stageName !== this.planItems[index - 1].stageName;
  }

  trackByFn(index: number, item: DevelopmentPlanVo): any {
    return `${item.stageName}-${item.contentOrder}`;
  }

  private loadUserList(): void {
    this.projectService.getAllUsers().subscribe({
      next: (res) => {
        this.userList = res || [];
        this.cdr.detectChanges();
      },
      error: () => {
        this.userList = [];
      }
    });
  }

  private loadPlanTemplate(): void {
    if (!this.projectId) {
      this.message.warning('项目ID不存在');
      return;
    }
    this.loading = true;
    this.projectService.getDevelopmentPlan(this.projectId).subscribe({
      next: (res) => {
        this.planItems = (res || []).map(item => ({
          ...item,
          planCompleteDate: item.planCompleteDate ? item.planCompleteDate : undefined
        }));
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.message.error(err?.error?.msg || '加载开发计划失败');
        this.planItems = [];
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  private formatDate(date: any): string {
    if (!date) return '';
    if (typeof date === 'string') return date;
    const d = new Date(date);
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }
}
