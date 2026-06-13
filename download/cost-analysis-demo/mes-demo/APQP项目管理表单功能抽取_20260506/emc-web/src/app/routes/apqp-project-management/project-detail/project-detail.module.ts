import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { SharedModule } from '@shared/shared.module';
import { NzUploadModule } from 'ng-zorro-antd/upload';
import { ProjectDetailRoutingModule } from './project-detail-routing.module';
import { ProjectDetailComponent } from './project-detail.component';
import { ProjectContentComponent } from './project-content/project-content.component';
import { ProjectInfoComponent } from './project-info/project-info.component';
import { TaskEditDrawerComponent } from './task-edit-drawer/task-edit-drawer.component';
import { ProjectDetailService } from './project-detail.service';
import { ProjectSharedModule } from '../project-shared/project-shared.module';

@NgModule({
  declarations: [
    ProjectDetailComponent,
    ProjectContentComponent,
    ProjectInfoComponent,
    TaskEditDrawerComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    SharedModule,
    NzUploadModule,
    ProjectDetailRoutingModule,
    ProjectSharedModule
  ],
  providers: [
    ProjectDetailService
  ]
})
export class ProjectDetailModule { }
