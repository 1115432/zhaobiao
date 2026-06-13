import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalRef, NZ_MODAL_DATA } from 'ng-zorro-antd/modal';
import { BallMillItem, MaterialItem } from './interface';

@Component({
  selector: 'app-split-modal',
  templateUrl: './split-modal.component.html',
  styleUrls: ['./split-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class SplitModalComponent implements OnInit {

  redistributeForm: FormGroup;
  materialItem: any;
  totalProportion: number;

  constructor(
    private modal: NzModalRef,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private fb: FormBuilder,
    @Inject(NZ_MODAL_DATA) private data: any
  ) {
    this.materialItem = this.data?.materialItem;
    // 兼容MaterialItem和BallMillItem的重量字段
    this.totalProportion = this.materialItem?.proportion || 0;
    
    this.redistributeForm = this.fb.group({
      proportion1: [0, [Validators.required, Validators.min(0.01)]],
      proportion2: [0, [Validators.required, Validators.min(0.01)]]
    });
  }

  ngOnInit(): void {
    // 初始化时平均分配重量
    const halfWeight = this.totalProportion / 2;
    this.redistributeForm.patchValue({
      proportion1: this.formatToSignificantDigits(halfWeight, 3),
      proportion2: this.formatToSignificantDigits(halfWeight, 3)
    });
  }

  onProportion1Change(): void {
    const proportion1 = this.redistributeForm.get('proportion1')?.value || 0;
    const proportion2 = this.totalProportion - proportion1;
    
    if (proportion2 >= 0) {
      this.redistributeForm.get('proportion2')?.setValue(this.formatToSignificantDigits(proportion2, 3), { emitEvent: false });
    }
  }

  onProportion2Change(): void {
    const proportion2 = this.redistributeForm.get('proportion2')?.value || 0;
    const proportion1 = this.totalProportion - proportion2;
    
    if (proportion1 >= 0) {
      this.redistributeForm.get('proportion1')?.setValue(this.formatToSignificantDigits(proportion1, 3), { emitEvent: false });
    }
  }

  save() {
    if (this.redistributeForm.invalid) {
      Object.values(this.redistributeForm.controls).forEach(control => {
        if (control.invalid) {
          control.markAsDirty();
          control.updateValueAndValidity({ onlySelf: true });
        }
      });
      return;
    }

    const proportion1 = this.redistributeForm.get('proportion1')?.value;
    const proportion2 = this.redistributeForm.get('proportion2')?.value;
    return [{ ...this.materialItem, proportion: proportion1 }, { ...this.materialItem, proportion: proportion2 }];
  }

  cancel(): void {
    this.modal.close(false);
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