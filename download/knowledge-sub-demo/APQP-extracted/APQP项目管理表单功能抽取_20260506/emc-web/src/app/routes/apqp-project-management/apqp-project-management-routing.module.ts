import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ApqpSiderComponent } from './sider/sider.component';
import { ProjectChangeComponent } from './project-change/project-change.component';
import { CustomerManagementComponent } from './customer-management/customer-management.component';
import { HazardousMaterialComponent } from './hazardous-material/hazardous-material.component';
import { ProductCategoryComponent } from './product-category/product-category.component';
import { ProjectCategoryFlowComponent } from './project-category-flow/project-category-flow.component';
import { FormTemplateComponent } from './form-template/form-template.component';

export const routes: Routes = [
  {
    path: '',
    component: ApqpSiderComponent,
    children: [
      { path: '', redirectTo: 'project-list', pathMatch: 'full' },
      { path: 'project-list', loadChildren: () => import('./project-list/project-list.module').then(m => m.ProjectListModule) },
      { path: 'project-change', component: ProjectChangeComponent },
      { path: 'customer-management', component: CustomerManagementComponent },
      { path: 'hazardous-material', component: HazardousMaterialComponent },
      { path: 'product-category', component: ProductCategoryComponent },
      { path: 'project-category-flow', component: ProjectCategoryFlowComponent },
      { path: 'form-template', component: FormTemplateComponent }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class ApqpProjectManagementRoutingModule { }