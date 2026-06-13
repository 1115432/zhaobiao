import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AttributeListComponent } from './attribute-management/attribute-list/attribute-list.component';
import { BallMaterialListComponent } from './ball-material-management/ball-material-list.component';
import { MaterialTypeListComponent } from './material-category-management/material-type-list/material-type-list.component';
import { MaterialSubstituteComponent } from './material-substitute/material-substitute.component';
import { MiddlewareTypeListComponent } from './middleware-management/middleware-type-list/middleware-type-list.component';
import { FormulaSiderComponent } from './sider/sider.component';

export const routes: Routes = [
  {
    path: 'formula-comparison',
    loadChildren: () => import('./formula-comparison/formula-comparison.module').then(m => m.FormulaComparisonModule)
  },
  {
    path: '',
    component: FormulaSiderComponent,
    children: [
      { path: '', redirectTo: 'formula-formula-management', pathMatch: 'full' },
      { path: 'material-management', loadChildren: () => import('./material-management/material-management.module').then(m => m.MaterialManagementModule) },
      { path: 'intermediate-management', loadChildren: () => import('./intermediate-management/intermediate-management.module').then(m => m.IntermediateManagementModule) },
      { path: 'material-substitute', component: MaterialSubstituteComponent },
      { path: 'formula-data-management', loadChildren: () => import('./formula-data-management/formula-data-management.module').then(m => m.FormulaDataManagementModule) },
      { path: 'ball-material-management', component: BallMaterialListComponent },
      { path: 'attribute-management', component: AttributeListComponent },
      { path: 'material-category-management', component: MaterialTypeListComponent },
      { path: 'middleware-management', component: MiddlewareTypeListComponent },
      { path: 'formula-formula-management', loadChildren: () => import('./formula-formula-management/formula-formula-management.module').then(m => m.FormulaFormulaManagementModule) },
      // { path: 'detail-material-management', loadChildren: () => import('./formula-list/formula-list.module').then(m => m.FormulaListModule) },
      // { path: 'formula-calculation', loadChildren: () => import('./formula-list/formula-list.module').then(m => m.FormulaListModule) },
      // { path: 'material-consumption-statistics', loadChildren: () => import('./formula-list/formula-list.module').then(m => m.FormulaListModule) }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class FormulaManagementRoutingModule { }
