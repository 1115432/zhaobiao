import { CommonModule, DatePipe } from '@angular/common';
import { NgModule } from '@angular/core';
import { SharedModule } from '@shared/shared.module';
import { FormulaDataManagementRoutingModule } from './formula-data-management-routing.module';
import { FormulaListComponent } from './formula-list/formula-list.component';
import { FormulaEditComponent, MaterialSelectorComponent } from './formula-list/formula-edit/formula-edit.component';
import { FormulaDetailComponent } from './formula-list/formula-detail/formula-detail.component';
import { FormulaCheckModalComponent, ProcessParamsModalComponent } from './formula-list/formula-check-modal';
import { RedistributeBagModalComponent } from './formula-list/formula-check-modal/redistribute-bag-modal.component';
import { SplitModalComponent } from './formula-list/formula-check-modal/split-modal.component';
import { ReplaceModalComponent } from './formula-list/formula-check-modal/replace-modal/replace-modal.component';
import { ProductionRecordListComponent } from './formula-list/production-record-list/production-record-list.component';
import { ProductionRecordDetailComponent } from './formula-list/production-record-list/production-record-detail.component';
import { FormulaApi } from '@core/api/formula/formula.api';
import { ProductionDataApi } from '@core/api';

@NgModule({
  declarations: [
    FormulaListComponent,
    FormulaEditComponent,
    MaterialSelectorComponent,
    FormulaDetailComponent,
    FormulaCheckModalComponent,
    ProcessParamsModalComponent,
    RedistributeBagModalComponent,
    SplitModalComponent,
    ReplaceModalComponent,
    ProductionRecordListComponent,
    ProductionRecordDetailComponent
  ],
  imports: [
    CommonModule,
    SharedModule,
    FormulaDataManagementRoutingModule
  ],
  providers: [
    FormulaApi,
    ProductionDataApi,
    DatePipe
  ],
  exports: [
    FormulaCheckModalComponent,
    ProcessParamsModalComponent
  ]
})
export class FormulaDataManagementModule { }
