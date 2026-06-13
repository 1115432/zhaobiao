import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalRef, NZ_MODAL_DATA } from 'ng-zorro-antd/modal';
import { BallMillItem, MaterialItem } from './interface';

@Component({
  selector: 'app-redistribute-bag-modal',
  templateUrl: './redistribute-bag-modal.component.html',
  styleUrls: ['./redistribute-bag-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class RedistributeBagModalComponent implements OnInit {

  redistributeForm: FormGroup;
  materialItem: MaterialItem | BallMillItem;
  totalWeight: number;

  constructor(
    private modal: NzModalRef,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private fb: FormBuilder,
    @Inject(NZ_MODAL_DATA) private data: any
  ) {
    this.materialItem = this.data?.materialItem;
    // 兼容MaterialItem和BallMillItem的重量字段
    this.totalWeight = (this.materialItem as MaterialItem)?.weight || (this.materialItem as BallMillItem)?.requiredWeight || 0;

    this.redistributeForm = this.fb.group({
      weight1: [0, [Validators.required, Validators.min(0.01)]],
      weight2: [0, [Validators.required, Validators.min(0.01)]]
    });
  }

  ngOnInit(): void {
    // 初始化时平均分配重量
    const halfWeight = this.totalWeight / 2;
    this.redistributeForm.patchValue({
      weight1: this.formatToSignificantDigits(halfWeight, 3),
      weight2: this.formatToSignificantDigits(halfWeight, 3)
    });
  }

  onWeight1Change(): void {
    const weight1 = this.redistributeForm.get('weight1')?.value || 0;
    const weight2 = this.totalWeight - weight1;

    if (weight2 >= 0) {
      this.redistributeForm.get('weight2')?.setValue(this.formatToSignificantDigits(weight2, 3), { emitEvent: false });
    }
  }

  onWeight2Change(): void {
    const weight2 = this.redistributeForm.get('weight2')?.value || 0;
    const weight1 = this.totalWeight - weight2;

    if (weight1 >= 0) {
      this.redistributeForm.get('weight1')?.setValue(this.formatToSignificantDigits(weight1, 3), { emitEvent: false });
    }
  }

  save(): void {
    if (this.redistributeForm.invalid) {
      Object.values(this.redistributeForm.controls).forEach(control => {
        if (control.invalid) {
          control.markAsDirty();
          control.updateValueAndValidity({ onlySelf: true });
        }
      });
      return;
    }

    const weight1 = this.redistributeForm.get('weight1')?.value;
    const weight2 = this.redistributeForm.get('weight2')?.value;

    // 判断是MaterialItem还是BallMillItem
    const isBallMillItem = 'requiredWeight' in this.materialItem;

    // 创建两条新数据，保持其他属性不变，只修改重量
    // 统一返回MaterialItem格式，在父组件中根据需要转换
    const baseItem = {
      ...this.materialItem,
      bag: '--' // 重新分袋后需要重新选择袋子
    };

    const label = this.pickMaterialDisplayLabel(this.materialItem as any);

    const newItem1: MaterialItem = {
      ...baseItem,
      weight: this.formatToSignificantDigits(weight1, 3),
      splitIndex: 1, // 第一部分
      name: label
    } as MaterialItem;
    (newItem1 as any).materialName = label;

    const newItem2: MaterialItem = {
      ...baseItem,
      weight: this.formatToSignificantDigits(weight2, 3),
      splitIndex: 2, // 第二部分
      name: label
    } as MaterialItem;
    (newItem2 as any).materialName = label;

    // 如果是BallMillItem，需要确保weight字段正确设置
    if (isBallMillItem) {
      delete (newItem1 as any).requiredWeight;
      delete (newItem2 as any).requiredWeight;
    }

    this.message.success('重新分袋完成');
    this.modal.close({
      originalItem: this.materialItem,
      newItems: [newItem1, newItem2],
      weight1,
      weight2,
      originalWeight: this.totalWeight
    });
  }

  cancel(): void {
    this.modal.close(false);
  }

  /** 兼容配方单行 materialName / name（中间体与 MaterialItem 字段不一致） */
  private pickMaterialDisplayLabel(src: any): string {
    if (src == null) {
      return '';
    }
    for (const v of [src.materialName, src.name]) {
      if (v != null) {
        const s = String(v).trim();
        if (s !== '') {
          return s;
        }
      }
    }
    return '';
  }

  private formatToSignificantDigits(value: number, digits: number): number {
    if (value === 0) {
      return 0;
    }
    const magnitude = Math.floor(Math.log10(Math.abs(value)));
    const factor = Math.pow(10, digits - 1 - magnitude);
    return Math.round(value * factor) / factor;
  }
}
