import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { FormulaListComponent } from './formula-list/formula-list.component';

export const routes: Routes = [
  {
    path: '',
    component: FormulaListComponent,
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class FormulaFormulaManagementRoutingModule { }
