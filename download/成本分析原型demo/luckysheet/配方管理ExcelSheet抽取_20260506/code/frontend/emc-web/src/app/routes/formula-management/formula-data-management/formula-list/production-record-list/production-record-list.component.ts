import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalRef, NzModalService } from 'ng-zorro-antd/modal';
import { FormulaApi } from '@core/api/formula/formula.api';
import { ProductionRecord } from './production-record-list.component.interface';
import { ProductionRecordDetailComponent } from './production-record-detail.component';

@Component({
  selector: 'app-production-record-list',
  templateUrl: './production-record-list.component.html',
  styleUrls: ['./production-record-list.component.less']
})
export class ProductionRecordListComponent implements OnInit {

  /** 配方ID */
  formulaId: number | null = null;
  /** 配方版本 */
  formulaVersion = '';
  /** 配方型号 */
  formulaModel = '';

  /** 加载状态 */
  loading = false;
  /** 生产记录列表 */
  dataSet: ProductionRecord[] = [];
  /** 总记录数 */
  total = 0;
  /** 当前页码 */
  pageNum = 1;
  /** 每页大小 */
  pageSize = 10;

  /**
   * 有数据时才启用 nzScroll（含固定高度 y）。
   * 空列表若仍设 y，会在无数据时出现横向+纵向滚动条。
   */
  get tableScroll(): { x: string; y: string } | null {
    return this.total > 0 ? { x: '720px', y: 'calc(530px - 100px)' } : null;
  }

  constructor(
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private modalRef: NzModalRef,
    private modalService: NzModalService,
    private formulaApi: FormulaApi
  ) {
    // 从modal获取传递的数据
    if (this.modalRef.getConfig().nzData) {
      const data = this.modalRef.getConfig().nzData as any;
      this.formulaId = data.formulaId || null;
      this.formulaVersion = data.formulaVersion || '';
      this.formulaModel = data.formulaModel || '';
    }
  }

  ngOnInit(): void {
    this.loadData();
  }

  /**
   * 加载数据
   */
  loadData(): void {
    if (!this.formulaId) {
      this.message.warning('配方ID无效');
      return;
    }

    this.loading = true;

    // 调用真实API获取数据
    this.formulaApi.listFormulaOrdersByFormulaId(String(this.formulaId)).subscribe({
      next: (res) => {
        // 兼容code为0或200的情况
        if ((res.code === 0 || res.code === 200) && res.data) {
          this.dataSet = res.data;
          this.total = res.data.length;
        } else {
          this.message.error(res.message || '加载数据失败');
        }
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.message.error('加载数据失败: ' + err.message);
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  /**
   * 获取状态文本
   * 后端已返回statusText字段，此方法保留作为备用
   */
  getStatusText(status: number): string {
    const statusMap: { [key: number]: string } = {
      1: '待排产',
      2: '挂起中',
      3: '生产中',
      4: '已完成',
      5: '待分解',
      7: '已归档'
    };
    return statusMap[status] || '未知';
  }

  /**
   * 获取状态颜色
   */
  getStatusColor(status: number): string {
    const colorMap: { [key: number]: string } = {
      1: 'orange',
      2: 'purple',
      3: 'blue',
      4: 'green',
      5: 'orange',
      7: 'default'
    };
    return colorMap[status] || 'default';
  }

  /**
   * 查看详情
   */
  viewDetail(record: ProductionRecord): void {
    // 隐藏当前列表弹窗
    this.modalRef.destroy('viewDetail');

    // 打开详情全屏弹窗（无标题栏，组件内部自带header和关闭按钮）
    this.modalService.create({
      nzTitle: null,
      nzClosable: false,
      nzContent: ProductionRecordDetailComponent,
      nzWidth: '100%',
      nzClassName: 'production-record-detail-modal',
      nzStyle: { top: '0', padding: '0', maxWidth: '100vw' },
      nzBodyStyle: { padding: '0', height: '100vh', overflow: 'hidden' },
      nzData: {
        recordId: record.id
      },
      nzFooter: null
    });
  }

  /**
   * 翻页事件处理
   */
  onPageIndexChange(pageIndex: number): void {
    this.pageNum = pageIndex;
    this.loadData();
  }

  /**
   * 每页大小变化
   */
  onPageSizeChange(pageSize: number): void {
    this.pageSize = pageSize;
    this.pageNum = 1;
    this.loadData();
  }
}
