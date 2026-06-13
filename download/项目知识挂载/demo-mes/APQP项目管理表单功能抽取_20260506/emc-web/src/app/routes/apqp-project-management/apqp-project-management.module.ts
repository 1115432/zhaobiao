import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { NzAlertModule } from 'ng-zorro-antd/alert';
import { SharedModule } from '@shared/shared.module';
import { CustomerApi, HazardousSubstanceApi } from '@core/api/public_api';
import { ApqpProjectManagementRoutingModule } from './apqp-project-management-routing.module';
import { ApqpSiderComponent } from './sider/sider.component';
import { ProjectChangeComponent } from './project-change/project-change.component';
import { CustomerManagementComponent } from './customer-management/customer-management.component';
import { CustomerModalComponent } from './customer-management/customer-modal/customer-modal.component';
import { CustomerImportModalComponent } from './customer-management/customer-import-modal/customer-import-modal.component';
import { CustomerImportResultModalComponent } from './customer-management/customer-import-result-modal/customer-import-result-modal.component';
import { HazardousMaterialComponent } from './hazardous-material/hazardous-material.component';
import { HazardousMaterialUploadModalComponent } from './hazardous-material/upload-modal/hazardous-material-upload-modal.component';
import { HazardousMaterialHistoryModalComponent } from './hazardous-material/history-modal/hazardous-material-history-modal.component';
import { ProductCategoryComponent } from './product-category/product-category.component';
import { ProductCategoryModalComponent } from './product-category/product-category-modal/product-category-modal.component';
import { ProjectCategoryFlowComponent } from './project-category-flow/project-category-flow.component';
import { FormPreviewModalComponent } from './project-category-flow/form-preview-modal/form-preview-modal.component';
import { FormPreviewRendererComponent } from './project-category-flow/form-preview-modal/form-preview-renderer.component';
import { FormTemplateComponent } from './form-template/form-template.component';
import { FormTemplateModalComponent } from './form-template/form-template-modal/form-template-modal.component';
import { ReferenceRulesPanelComponent } from './form-template/reference-rules-panel/reference-rules-panel.component';
import { ReferenceRuleEditorModalComponent } from './form-template/reference-rule-editor-modal/reference-rule-editor-modal.component';
import { ProjectSharedModule } from './project-shared/project-shared.module';

@NgModule({
  declarations: [
    ApqpSiderComponent,
    ProjectChangeComponent,
    CustomerManagementComponent,
    CustomerModalComponent,
    CustomerImportModalComponent,
    CustomerImportResultModalComponent,
    HazardousMaterialComponent,
    HazardousMaterialUploadModalComponent,
    HazardousMaterialHistoryModalComponent,
    ProductCategoryComponent,
    ProductCategoryModalComponent,
    ProjectCategoryFlowComponent,
    FormPreviewModalComponent,
    FormPreviewRendererComponent,
    FormTemplateComponent,
    FormTemplateModalComponent,
    ReferenceRulesPanelComponent,
    ReferenceRuleEditorModalComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    SharedModule,
    NzAlertModule,
    ApqpProjectManagementRoutingModule,
    ProjectSharedModule
  ],
  providers: [
    CustomerApi,
    HazardousSubstanceApi
  ]
})
export class ApqpProjectManagementModule { }
