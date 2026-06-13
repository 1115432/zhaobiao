import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, FormGroup } from '@angular/forms';
import { HttpStatus } from '@shared/consts';
import { CheckBoxTable } from '@shared/utils';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { FormulaEditComponent } from './formula-edit/formula-edit.component';
import { FormulaDetailComponent } from './formula-detail/formula-detail.component';
import { FormulaCheckModalComponent, ProcessParamsModalComponent } from './formula-check-modal';
import { FormulaApi, FORMULA_STATUS, FormulaListVo, FormulaQuery } from '@core/api';

@Component({
  selector: 'app-formula-list',
  templateUrl: './formula-list.component.html',
  styleUrls: ['./formula-list.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FormulaListComponent extends CheckBoxTable<FormulaListVo> implements OnInit {

  searchForm: FormGroup;

  constructor(
    private fb: FormBuilder,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private modalService: NzModalService,
    private formulaApi: FormulaApi,
    private datePipe: DatePipe
  ) {
    super();
    this.searchForm = this.fb.group({
      formulaName: [''],
      formulaCode: [''],
      status: [null],
      createDateRange: [null]
    });
  }

  ngOnInit(): void {
    this.loading = true;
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

  create(): void {
    const modal = this.modalService.create({
      nzTitle: '新建配方',
      nzContent: FormulaEditComponent,
      nzWidth: '80vw',
      nzStyle: { top: '10vh', height: '80vh' },
      nzBodyStyle: { padding: '0', height: 'calc(80vh - 55px)' },
      nzFooter: [
        {
          label: '确认',
          type: 'primary',
          onClick: (instance: any) => {
            instance.save();
            return false; // 阻止默认关闭，让组件内部控制
          }
        },
        {
          label: '取消',
          onClick: () => modal.destroy()
        }
      ]
    });

    modal.afterClose.subscribe(result => {
      if (result) {
        this.loadData(); // 刷新列表数据
      }
    });
  }

  importFormula(): void {
    this.message.info('导入配方功能待实现');
  }

  view(item: FormulaListVo): void {
    const modal = this.modalService.create({
      nzTitle: '配方详情',
      nzContent: FormulaDetailComponent,
      nzWidth: '90vw',
      nzStyle: { top: '5vh', height: '90vh-55px' },
      nzBodyStyle: { padding: '0', height: 'calc(90vh - 105px)' },
      nzData: {
        formulaId: item.id
      },
      nzFooter: [
        {
          label: '关闭',
          onClick: () => modal.destroy()
        }
      ]
    });
  }

  publish(item: FormulaListVo): void {
    this.modalService.confirm({
      nzTitle: '确认发布',
      nzContent: `确定要发布配方"${item.formulaName}"吗？`,
      nzOkText: '确定',
      nzCancelText: '取消',
      nzOkType: 'primary',
      nzOnOk: () => {
        this.formulaApi.publishFormula(item.id).subscribe(resp => {
          if (resp.code === HttpStatus.Success) {
            this.message.success('发布成功');
            this.loadData();
          } else {
            this.message.error(resp.message);
          }
        });
      }
    });
  }

  recall(item: FormulaListVo): void {
    this.modalService.confirm({
      nzTitle: '确认撤回',
      nzContent: `确定要撤回配方"${item.formulaName}"吗？`,
      nzOkText: '确定',
      nzCancelText: '取消',
      nzOkType: 'primary',
      nzOnOk: () => {
        this.formulaApi.withdrawFormula(item.id).subscribe(resp => {
          if (resp.code === HttpStatus.Success) {
            this.message.success('撤回成功');
            this.loadData();
          } else {
            this.message.error(resp.message);
          }
        });
      }
    });
  }

  delete(item: FormulaListVo): void {
    this.modalService.confirm({
      nzTitle: '确认删除',
      nzContent: `确定要删除配方"${item.formulaName}"吗？`,
      nzOkText: '确定',
      nzCancelText: '取消',
      nzOkType: 'primary',
      nzOkDanger: true,
      nzOnOk: () => {
        this.formulaApi.deleteFormula([item.id]).subscribe(resp => {
          if (resp.code === HttpStatus.Success) {
            this.message.success('删除成功');
            this.loadData();
          } else {
            this.message.error(resp.message);
          }
        });
      }
    });
  }

  viewProductionTasks(item: any): void {
    this.message.info(`查看生产任务: ${item.productionTasks}个任务`);
  }

  checkOrder(item: any, restoredCheckState?: any): void {
    const modal = this.modalService.create({
      nzTitle: '配方检查下单',
      nzContent: FormulaCheckModalComponent,
      nzWidth: '1720px',
      nzStyle: { top: '50px', height: '800px' },
      nzBodyStyle: { padding: '10px', height: '705px' },
      nzData: {
        formulaData: item,
        restoredCheckState
      },
      nzFooter: [
        {
          label: '下单',
          type: 'primary',
          onClick: (instance: any) => {
            // 先保存配方检查单，然后打开工艺参数设置弹窗
            instance.save().then((checkResult: any) => {
              if (checkResult) {
                modal.destroy();
                this.openProcessParamsModal(item, checkResult);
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

    modal.afterClose.subscribe(result => {
      if (result) {
        this.message.success('配方检查单已保存');
      }
    });
  }

  openProcessParamsModal(formulaData: any, checkResult: any): void {
    const modal = this.modalService.create({
      nzTitle: `工艺参数设置 ${formulaData.formulaCode || formulaData.formulaName || ''}(${formulaData.formulaVersion || ''}) 重量：${checkResult.totalProduction || ''}`,
      nzContent: ProcessParamsModalComponent,
      nzWidth: '95vw',
      nzStyle: { top: '3vh', height: '90vh' },
      nzBodyStyle: { padding: '16px', height: 'calc(90vh - 55px)' },
      nzData: {
        formulaData,
        checkResult,
        maxParticleSize: checkResult.maxParticleSize
      },
      nzFooter: [
        {
          label: '确认下单',
          type: 'primary',
          loading: () => modal.getContentComponent()?.isSubmitting || false,
          disabled: () => modal.getContentComponent()?.isSubmitting || false,
          onClick: (instance: any) => {
            instance.save();
            return false;
          }
        },
        {
          label: '上一步',
          disabled: () => modal.getContentComponent()?.isSubmitting || false,
          onClick: () => {
            modal.destroy();
            // 带回进入工艺参数前保存的配方检查快照，避免表单与高搅/球磨数据被重置
            this.checkOrder(formulaData, checkResult);
          }
        }
      ]
    });

    modal.afterClose.subscribe(result => {
      if (result) {
        this.message.success('工艺参数已保存，下单成功');
        this.loadData(); // 刷新列表数据
      }
    });
  }

  batchDelete(): void {
    const checkedItems = this.dataSet.filter(item => item.checked);
    if (checkedItems.length === 0) {
      this.message.warning('请选择要删除的数据');
      return;
    }

    // 只能删除草稿状态的配方
    const draftItems = checkedItems.filter(item => item.status === FORMULA_STATUS.DRAFT);
    if (draftItems.length === 0) {
      this.message.warning('只能删除草稿状态的配方');
      return;
    }

    if (draftItems.length < checkedItems.length) {
      this.message.warning(`选中的配方中有${checkedItems.length - draftItems.length}个非草稿状态，只能删除${draftItems.length}个草稿状态的配方`);
    }

    this.modalService.confirm({
      nzTitle: '确认批量删除',
      nzContent: `确定要删除选中的${draftItems.length}条草稿状态的配方数据吗？`,
      nzOkText: '确定',
      nzCancelText: '取消',
      nzOkType: 'primary',
      nzOkDanger: true,
      nzOnOk: () => {
        const ids = draftItems.map(item => item.id);
        this.formulaApi.deleteFormula(ids).subscribe(resp => {
          if (resp.code === HttpStatus.Success) {
            this.message.success('批量删除成功');
            this.loadData();
          } else {
            this.message.error(resp.message);
          }
        });
      }
    });
  }

  batchPublish(): void {
    const checkedItems = this.dataSet.filter(item => item.checked);
    if (checkedItems.length === 0) {
      this.message.warning('请选择要发布的数据');
      return;
    }

    // 只能发布草稿状态的配方
    const draftItems = checkedItems.filter(item => item.status === FORMULA_STATUS.DRAFT);
    if (draftItems.length === 0) {
      this.message.warning('只能发布草稿状态的配方');
      return;
    }

    if (draftItems.length < checkedItems.length) {
      this.message.warning(`选中的配方中有${checkedItems.length - draftItems.length}个非草稿状态，只能发布${draftItems.length}个草稿状态的配方`);
    }

    this.modalService.confirm({
      nzTitle: '确认批量发布',
      nzContent: `确定要发布选中的${draftItems.length}条草稿状态的配方吗？`,
      nzOkText: '确定',
      nzCancelText: '取消',
      nzOkType: 'primary',
      nzOnOk: () => {
        const ids = draftItems.map(item => item.id);
        this.formulaApi.batchUpdateFormulaStatus(ids, FORMULA_STATUS.PUBLISHED).subscribe(resp => {
          if (resp.code === HttpStatus.Success) {
            this.message.success('批量发布成功');
            this.loadData();
          } else {
            this.message.error(resp.message);
          }
        });
      }
    });
  }

  batchRecall(): void {
    const checkedItems = this.dataSet.filter(item => item.checked);
    if (checkedItems.length === 0) {
      this.message.warning('请选择要撤回的数据');
      return;
    }

    // 只能撤回已发布状态的配方
    const publishedItems = checkedItems.filter(item => item.status === FORMULA_STATUS.PUBLISHED);
    if (publishedItems.length === 0) {
      this.message.warning('只能撤回已发布状态的配方');
      return;
    }

    if (publishedItems.length < checkedItems.length) {
      this.message.warning(`选中的配方中有${checkedItems.length - publishedItems.length}个非发布状态，只能撤回${publishedItems.length}个已发布状态的配方`);
    }

    this.modalService.confirm({
      nzTitle: '确认批量撤回',
      nzContent: `确定要撤回选中的${publishedItems.length}条已发布状态的配方吗？`,
      nzOkText: '确定',
      nzCancelText: '取消',
      nzOkType: 'primary',
      nzOnOk: () => {
        const ids = publishedItems.map(item => item.id);
        this.formulaApi.batchUpdateFormulaStatus(ids, FORMULA_STATUS.DRAFT).subscribe(resp => {
          if (resp.code === HttpStatus.Success) {
            this.message.success('批量撤回成功');
            this.loadData();
          } else {
            this.message.error(resp.message);
          }
        });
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

  trackByFn(index: number, item: any): any {
    return item.id || index;
  }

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

  getStatusText(status: number): string {
    switch (status) {
      case 0:
        return '草稿';
      case 1:
        return '已发布';
      case 2:
        return '禁用';
      default:
        return '未知';
    }
  }

  private loadData(): void {
    this.loading = true;
    
    const formValue = this.searchForm.value;
    const query: FormulaQuery = {
      formulaName: formValue.formulaName || undefined,
      formulaCode: formValue.formulaCode || undefined,
      status: formValue.status,
      pageParam: {
        pageNum: this.page.pageNum,
        pageSize: this.page.pageSize
      }
    };

    // 处理日期范围参数
    if (formValue.createDateRange && formValue.createDateRange.length === 2) {
      const startDate = formValue.createDateRange[0];
      const endDate = formValue.createDateRange[1];
      if (startDate && endDate) {
        // 将日期转换为字符串格式 yyyy-MM-dd
        query.createStartTime = this.datePipe.transform(startDate, 'yyyy-MM-dd');
        query.createEndTime = this.datePipe.transform(endDate, 'yyyy-MM-dd');
      }
    }

    this.formulaApi.listFormula(query).subscribe(resp => {
      this.loading = false;
      if (resp.code === HttpStatus.Success) {
        this.dataSet = resp.data || [];
        this.total = resp.page?.total || 0;
      } else {
        this.message.error(resp.message);
        this.dataSet = [];
        this.total = 0;
      }
      this.cdr.markForCheck();
    });
  }
}