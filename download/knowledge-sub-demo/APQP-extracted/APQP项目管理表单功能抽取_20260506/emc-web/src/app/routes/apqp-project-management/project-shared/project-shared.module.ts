import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { SharedModule } from '@shared/shared.module';
import { NzUploadModule } from 'ng-zorro-antd/upload';
import { ProjectCreateModalComponent } from '../project-list/project-create-modal/project-create-modal.component';
import { DevelopmentPlanModalComponent } from '../project-list/development-plan-modal/development-plan-modal.component';
import { FormFieldRendererComponent } from './form-field-renderer/form-field-renderer.component';
import { SheetViewRendererComponent } from './sheet-view-renderer/sheet-view-renderer.component';

@NgModule({
  declarations: [
    ProjectCreateModalComponent,
    DevelopmentPlanModalComponent,
    FormFieldRendererComponent,
    SheetViewRendererComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    SharedModule,
    NzUploadModule
  ],
  exports: [
    ProjectCreateModalComponent,
    DevelopmentPlanModalComponent,
    FormFieldRendererComponent,
    SheetViewRendererComponent
  ]
})
export class ProjectSharedModule { }
