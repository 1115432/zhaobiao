import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Inject, OnInit } from '@angular/core';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalRef, NZ_MODAL_DATA } from 'ng-zorro-antd/modal';
import { ReplaceModalData } from './replace-modal.interface';

@Component({
  selector: 'app-replace-modal',
  templateUrl: './replace-modal.component.html',
  styleUrls: ['./replace-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ReplaceModalComponent implements OnInit {

  materialData: ReplaceModalData;
  selectedOption: string = '';

  constructor(
    private modal: NzModalRef,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    @Inject(NZ_MODAL_DATA) private data: any
  ) {
    this.materialData = this.data;
  }

  ngOnInit(): void {
    // 下单选择原材料替代品时，默认「不替代」，由用户主动切换
    this.selectedOption = 'no-replace';
    this.cdr.markForCheck();
  }

  onSelectionChange(): void {
    // 选择变化时的处理逻辑
    this.cdr.markForCheck();
  }

  /**
   * 保存选择结果
   * @returns 返回选择的结果
   */
  save() {
    if (!this.selectedOption) {
      this.message.warning('请选择一个替代选项');
      return null;
    }

    if (this.selectedOption === 'no-replace') {
      return {
        id: null,
        categoryId: null,
        materialCode: null,
        materialName: null,
      };
    } else {
      // 找到选中的替代品
      const selectedReplace = this.materialData.replaceMaterials.find(
        material => material.materialReplaceCode === this.selectedOption
      );

      return {
        id: selectedReplace.materialReplaceCodeId,
        materialCode: selectedReplace.materialReplaceCode,
        materialName: selectedReplace.materialReplaceName,
      };
    }
  }
}