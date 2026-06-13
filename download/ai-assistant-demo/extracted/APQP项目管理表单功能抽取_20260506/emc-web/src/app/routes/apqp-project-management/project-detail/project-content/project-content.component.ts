import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  Input,
  OnInit
} from '@angular/core';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import {
  StageGroup,
  TaskItem
} from '../interface';
import {
  TaskEditDrawerComponent,
  TaskEditDrawerModalData
} from '../task-edit-drawer/task-edit-drawer.component';
import { ProjectDetailService } from '../project-detail.service';

@Component({
  selector: 'app-project-content',
  templateUrl: './project-content.component.html',
  styleUrls: ['./project-content.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProjectContentComponent implements OnInit {

  @Input() projectId!: string | number;

  stageGroups: StageGroup[] = [];
  loading = false;
  globalIndex = 0;

  constructor(
    private message: NzMessageService,
    private modalService: NzModalService,
    private cdr: ChangeDetectorRef,
    private projectDetailService: ProjectDetailService
  ) {}

  ngOnInit(): void {
    this.loadTaskList();
  }

  loadTaskList(): void {
    this.loading = true;
    this.projectDetailService.getTaskList(this.projectId).subscribe({
      next: data => {
        this.stageGroups = data;
        this.calculateGlobalIndex();
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.message.error('加载任务列表失败');
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  calculateGlobalIndex(): void {
    let index = 0;
    this.stageGroups.forEach(stage => {
      stage.tasks.forEach(task => {
        index++;
        (task as any).globalIndex = index;
      });
    });
  }

  toggleStage(stage: StageGroup): void {
    stage.expanded = !stage.expanded;
  }

  getStageTitle(stage: StageGroup): string {
    const order = stage.stageOrder || 0;
    return order > 0 ? `第${order}阶段 ${stage.stageName}` : (stage.stageName || '-');
  }

  getStatusClass(status: string): string {
    switch (status) {
      case '未完成':
        return 'pending';
      case '已完成':
        return 'completed';
      case '审核中':
        return 'reviewing';
      case '审核未通过':
        return 'rejected';
      default:
        return '';
    }
  }

  isDelayStatus(status: string): boolean {
    return status === '未完成' || status === '审核中';
  }

  viewTask(task: TaskItem): void {
    this.openTaskDrawer(task, 'view', 'preview');
  }

  editTask(task: TaskItem): void {
    this.openTaskDrawer(task, 'edit', 'edit');
  }

  submitTask(task: TaskItem): void {
    this.openTaskDrawer(task, 'edit', 'preview');
  }

  withdrawTask(task: TaskItem): void {
    this.modalService.confirm({
      nzTitle: '确认撤回',
      nzContent: `确定要撤回任务“${task.contentName}”吗？`,
      nzOnOk: () => {
        this.projectDetailService.withdrawTask(task.id).subscribe({
          next: () => {
            this.message.success('撤回成功');
            this.loadTaskList();
          },
          error: () => {
            this.message.error('撤回失败');
          }
        });
      }
    });
  }

  reviewTask(task: TaskItem): void {
    this.openTaskDrawer(task, 'review', 'preview');
  }

  exportTasks(): void {
    this.projectDetailService.exportTasks().subscribe({
      next: blob => {
        const url = window.URL.createObjectURL(blob);
        const anchor = document.createElement('a');
        anchor.href = url;
        anchor.download = `项目内容导出_${new Date().getTime()}.xlsx`;
        anchor.click();
        window.URL.revokeObjectURL(url);
        this.message.success('导出成功');
      },
      error: () => {
        this.message.error('导出失败');
      }
    });
  }

  canSubmit(task: TaskItem): boolean {
    return task.status === '未完成' || task.status === '审核未通过';
  }

  canWithdraw(task: TaskItem): boolean {
    return task.status === '审核中';
  }

  canReview(task: TaskItem): boolean {
    return task.status === '审核中';
  }

  trackByStage(index: number, stage: StageGroup): string | number {
    return stage.stageId;
  }

  trackByTask(index: number, task: TaskItem): string | number {
    return task.id;
  }

  private openTaskDrawer(
    task: TaskItem,
    mode: 'view' | 'edit' | 'review',
    initialTab: 'edit' | 'preview'
  ): void {
    const nzData: TaskEditDrawerModalData = {
      taskId: String(task.id),
      mode,
      initialTab
    };
    const drawerRef = this.modalService.create({
      nzTitle: task.contentName,
      nzContent: TaskEditDrawerComponent,
      nzData,
      nzWidth: 'calc(100vw - 300px)',
      nzStyle: { position: 'absolute', top: 0, right: 0, bottom: 0 },
      nzBodyStyle: { padding: '0', height: 'calc(100vh - 55px)', overflow: 'auto' },
      nzClosable: true,
      nzMaskClosable: true,
      nzFooter: null
    });

    drawerRef.afterClose.subscribe(result => {
      if (result?.success) {
        this.loadTaskList();
      }
    });
  }
}
