import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { NzModalRef } from 'ng-zorro-antd/modal';
import { NzMessageService } from 'ng-zorro-antd/message';
import { FormulaApi, FormulaDetailVo } from '@core/api';
import { HttpStatus } from '@shared/consts';

@Component({
  selector: 'app-formula-detail',
  templateUrl: './formula-detail.component.html',
  styleUrls: ['./formula-detail.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FormulaDetailComponent implements OnInit {

  formulaData: FormulaDetailVo | null = null;
  loading = false;

  // Tab页配置
  tabs = [
    { key: 'basic', title: '基本信息', active: true },
    { key: 'materials', title: '原料配比', active: false },
    { key: 'psd', title: '粒度分布', active: false },
    { key: 'history', title: '版本历史', active: false },
    { key: 'production', title: '生产记录', active: false }
  ];

  activeTab = 'basic';
  formulaId: string;

  constructor(
    private modalRef: NzModalRef,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private formulaApi: FormulaApi
  ) {
    // 从模态框配置中获取配方ID
    this.formulaId = this.modalRef.getConfig().nzData?.formulaId;
  }

  ngOnInit(): void {
    if (this.formulaId) {
      this.loadFormulaDetail();
    } else {
      this.message.error('配方ID不能为空');
    }
  }

  /**
   * 加载配方详情
   */
  loadFormulaDetail(): void {
    this.loading = true;

    this.formulaApi.getFormula(this.formulaId).subscribe(resp => {
      this.loading = false;
      if (resp.code === HttpStatus.Success) {
        this.formulaData = resp.data;
      } else {
        this.message.error(resp.message);
      }
      this.cdr.markForCheck();
    });
  }

  /**
   * 切换Tab页
   */
  switchTab(tabKey: string): void {
    this.activeTab = tabKey;
    this.tabs.forEach(tab => {
      tab.active = tab.key === tabKey;
    });
    this.cdr.markForCheck();
  }

  /**
   * 获取状态颜色
   */
  getStatusColor(status: number): string {
    switch (status) {
      case 0: // 草稿
        return 'blue';
      case 1: // 发布
        return 'green';
      case 2: // 禁用
        return 'red';
      default:
        return 'default';
    }
  }

  /**
   * 获取状态文本
   */
  getStatusText(status: number): string {
    switch (status) {
      case 0:
        return '草稿';
      case 1:
        return '发布';
      case 2:
        return '禁用';
      default:
        return '未知';
    }
  }

  /**
   * 获取总占比
   */
  getTotalProportion(): string {
    if (!this.formulaData?.proportions) {
      return '0.0';
    }
    const total = this.formulaData.proportions.reduce((sum, item) => sum + item.proportion, 0);
    return total.toFixed(1);
  }

  /**
   * 关闭弹窗
   */
  close(): void {
    this.modalRef.triggerCancel();
  }

  /**
   * 跟踪函数
   */
  trackByFn(index: number, item: any): number {
    return item.materialId || index;
  }
}
