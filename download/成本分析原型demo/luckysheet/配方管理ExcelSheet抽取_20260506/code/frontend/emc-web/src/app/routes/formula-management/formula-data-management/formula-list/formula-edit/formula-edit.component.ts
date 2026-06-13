import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MaterialApi } from '@core/api/material';
import { MaterialListVo, MaterialQuery } from '@core/api/material/interface';
import { HttpStatus } from '@shared/consts';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalRef, NzModalService } from 'ng-zorro-antd/modal';
import { FormulaApi, BH_TYPE_MAP, FormulaBo } from '@core/api';
import { BH_TYPE } from '@core/interface';

@Component({
  selector: 'app-formula-edit',
  templateUrl: './formula-edit.component.html',
  styleUrls: ['./formula-edit.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FormulaEditComponent implements OnInit {

  formulaForm: FormGroup;
  materialList: MaterialListVo[] = [];
  selectedMaterials: any[] = [];
  loading = false;
  materialLoading = false;
  BH_TYPE_MAP = BH_TYPE_MAP;
  BH_TYPE = BH_TYPE;

  get availableMaterials(): MaterialListVo[] {
    return this.materialList.filter(material =>
      !this.selectedMaterials.some(selected => selected.materialId === material.id)
    );
  }

  constructor(
    private fb: FormBuilder,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private modalRef: NzModalRef,
    private modalService: NzModalService,
    private materialApi: MaterialApi,
    private formulaApi: FormulaApi
  ) {
    this.formulaForm = this.fb.group({
      formulaName: ['', [Validators.required, Validators.maxLength(100)]],
      formulaCode: [''],
      formulaVersion: ['', [Validators.maxLength(20)]],
      model: ['', [Validators.maxLength(20)]],
      description: ['', [Validators.maxLength(2000)]]
    });
  }

  ngOnInit(): void {
    this.loadMaterials();
  }

  /**
   * 加载原料列表
   */
  loadMaterials(): void {
    this.materialLoading = true;
    const query: MaterialQuery = {
      pageParam: { pageNum: 1, pageSize: 1000 },
    };

    this.materialApi.listMaterial(query).subscribe(resp => {
      if (resp.code === HttpStatus.Success) {
        this.materialList = resp.data || [];
      } else {
        this.message.error(resp.message);
      }
      this.materialLoading = false;
      this.cdr.markForCheck();
    });
  }

  /**
   * 选择原料（从下拉菜单直接选择）
   */
  selectMaterial(material: MaterialListVo): void {
    const newMaterial = {
      materialId: material.id,
      materialName: material.materialName,
      materialCode: material.materialCode,
      bh: null, // 默认为空，用户需要手动选择
      originalBh: material.bh, // 保存原料的原始B/H值用于验证
      proportion: 0,
    };

    this.selectedMaterials.push(newMaterial);
    this.cdr.markForCheck();
    this.message.success(`已添加原料：${material.materialName}`);
  }

  /**
   * 添加原料（保留原有的弹窗方式作为备用）
   */
  addMaterial(): void {
    if (this.availableMaterials.length === 0) {
      this.message.warning('没有可添加的原料');
      return;
    }

    const modal = this.modalService.create({
      nzTitle: '选择原料',
      nzContent: MaterialSelectorComponent,
      nzWidth: '800px',
      nzData: {
        materials: this.availableMaterials
      },
      nzFooter: [
        {
          label: '确认',
          type: 'primary',
          onClick: (instance: any) => {
            const selectedMaterial = instance.getSelectedMaterial();
            if (!selectedMaterial) {
              this.message.warning('请选择原料');
              return false;
            }

            this.selectMaterial(selectedMaterial);
            modal.destroy();
          }
        },
        {
          label: '取消',
          onClick: () => modal.destroy()
        }
      ]
    });
  }

  /**
   * 删除原料
   */
  removeMaterial(index: number): void {
    const material = this.selectedMaterials[index];

    this.modalService.confirm({
      nzTitle: '确认删除',
      nzContent: `确定要删除原料"${material.materialName}"吗？`,
      nzOkText: '确定',
      nzCancelText: '取消',
      nzOkType: 'primary',
      nzOkDanger: true,
      nzOnOk: () => {
        this.selectedMaterials.splice(index, 1);
        this.cdr.markForCheck();
      }
    });
  }

  /**
   * 占比变化
   */
  onProportionChange(index: number, value: number): void {
    this.selectedMaterials[index].proportion = value;
  }

  /**
   * 获取所有B/H选项
   */
  getBhOptions(): Array<{label: string, value: number}> {
    return [
      // { label: BH_TYPE_MAP[BH_TYPE.BALL_MILLING], value: BH_TYPE.BALL_MILLING },
      { label: BH_TYPE_MAP[BH_TYPE.LIQUID], value: BH_TYPE.LIQUID },
      { label: BH_TYPE_MAP[BH_TYPE.SOLID], value: BH_TYPE.SOLID }
    ];
  }

  /**
   * 获取总占比
   */
  getTotalProportion(): string {
    const total = this.selectedMaterials.reduce((sum, item) => sum + (item.proportion || 0), 0);
    return total.toFixed(1);
  }

  /**
   * 验证占比总和
   */
  validateProportions(): boolean {
    const total = this.selectedMaterials.reduce((sum, item) => sum + (item.proportion || 0), 0);
    return Math.abs(total - 100) < 0.01;
  }

  /**
   * 保存
   */
  save(): void {
    if (this.formulaForm.invalid) {
      Object.values(this.formulaForm.controls).forEach(control => {
        if (control.invalid) {
          control.markAsDirty();
          control.updateValueAndValidity({ onlySelf: true });
        }
      });
      return;
    }

    if (this.selectedMaterials.length === 0) {
      this.message.error('请至少添加一种原料');
      return;
    }

    // 验证所有原料都选择了B/H
    const missingBhMaterials = this.selectedMaterials.filter(material => !material.bh);
    if (missingBhMaterials.length > 0) {
      this.message.error(`以下原料未选择B/H：${missingBhMaterials.map(m => m.materialName).join('、')}`);
      return;
    }

    // if (!this.validateProportions()) {
    //   this.message.error('原料占比总和必须为100%');
    //   return;
    // }

    const formValue = this.formulaForm.value;

    // 转换配比数据格式，确保符合接口要求
    const proportions = this.selectedMaterials.map(material => ({
      materialId: material.materialId,
      materialName: material.materialName,
      proportion: material.proportion,
    }));

    const formula: FormulaBo = {
      formulaName: formValue.formulaName,
      formulaCode: formValue.formulaCode,
      formulaVersion: formValue.formulaVersion,
      model: formValue.model,
      description: formValue.description,
      status: 0, // 默认为草稿状态
      proportions
    };

    this.loading = true;

    this.formulaApi.createFormula(formula).subscribe(resp => {
      if (resp.code === HttpStatus.Success) {
        this.message.success('保存成功');
        this.modalRef.close(true); // 传递成功结果给afterClose
      } else {
        this.message.error(resp.message);
      }
      this.loading = false;
      this.cdr.markForCheck();
    });
  }

  /**
   * 取消
   */
  cancel(): void {
    this.modalRef.triggerCancel();
  }

  /**
   * 跟踪函数
   */
  trackByFn(index: number, item: any): string {
    return item.materialId;
  }

  /**
   * 原料跟踪函数
   */
  trackByMaterialFn(index: number, item: MaterialListVo): string {
    return item.id;
  }
}

// 原料选择器组件
@Component({
  selector: 'app-material-selector',
  template: `
    <div class="material-selector">
      <nz-table #basicTable [nzData]="materials" [nzPageSize]="10" [nzShowPagination]="true">
        <thead>
          <tr>
            <th nzWidth="60px">选择</th>
            <th>原材料名称</th>
            <th>原材料代码</th>
            <th>原材料状态</th>
            <th>分类</th>
            <th>供应商</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let item of basicTable.data; trackBy: trackByFn">
            <td>
              <label nz-radio [(ngModel)]="selectedMaterialId" [nzValue]="item.id"></label>
            </td>
            <td>{{ item.materialName }}</td>
            <td>{{ item.materialCode }}</td>
            <td>{{ BH_TYPE_MAP[item.bh] }}</td>
            <td>{{ item.categoryName }}</td>
            <td>{{ item.supplier }}</td>
          </tr>
        </tbody>
      </nz-table>
    </div>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class MaterialSelectorComponent implements OnInit {

  materials: MaterialListVo[] = [];
  selectedMaterialId: string | null = null;
  BH_TYPE_MAP = BH_TYPE_MAP;

  constructor(private modalRef: NzModalRef) {}

  ngOnInit(): void {
    this.materials = this.modalRef.getConfig().nzData?.materials || [];
  }

  getSelectedMaterial(): MaterialListVo | null {
    if (!this.selectedMaterialId) {
      return null;
    }
    return this.materials.find(m => m.id === this.selectedMaterialId) || null;
  }

  trackByFn(index: number, item: MaterialListVo): string {
    return item.id;
  }
}
