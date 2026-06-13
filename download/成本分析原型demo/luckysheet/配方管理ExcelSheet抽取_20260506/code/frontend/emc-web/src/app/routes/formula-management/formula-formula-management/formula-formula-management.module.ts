import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { SharedModule } from '@shared/shared.module';
import { FormulaFormulaManagementRoutingModule } from './formula-formula-management-routing.module';
import { FormulaListComponent } from './formula-list/formula-list.component';
import { FormulaDataManagementModule } from '../formula-data-management/formula-data-management.module';
import { FormulaSelectionModalComponent } from '../formula-comparison/formula-selection-modal.component';

@NgModule({
  declarations: [
    FormulaListComponent,
    FormulaSelectionModalComponent
  ],
  imports: [
    CommonModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule,
    FormulaFormulaManagementRoutingModule,
    FormulaDataManagementModule,
    SharedModule
  ],
  providers: []
})
export class FormulaFormulaManagementModule { }
