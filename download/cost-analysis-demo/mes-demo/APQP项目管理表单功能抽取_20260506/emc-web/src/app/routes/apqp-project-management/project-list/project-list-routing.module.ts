import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ProjectListComponent } from './project-list.component';

export const routes: Routes = [
  {
    path: '',
    component: ProjectListComponent
  },
  {
    path: 'detail',
    loadChildren: () => import('../project-detail/project-detail.module').then(m => m.ProjectDetailModule)
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class ProjectListRoutingModule { }
