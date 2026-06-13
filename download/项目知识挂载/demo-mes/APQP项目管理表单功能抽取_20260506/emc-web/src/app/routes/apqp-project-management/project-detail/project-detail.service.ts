import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { map, mergeMap } from 'rxjs/operators';
import {
  ProjectDetailInfo,
  ProjectStatistics,
  StageGroup,
  TaskItem,
  TaskFormData,
  ProjectUpdatePayload,
  TaskSubmitPayload,
  CustomerOption,
  UserOption
} from './interface';

interface ApiResponse<T> {
  code: number;
  msg: string;
  data: T;
}

@Injectable({
  providedIn: 'root'
})
export class ProjectDetailService {
  private readonly baseUrl = '/api/emc-apqp/project';
  private readonly formUrl = '/api/emc-formula/project-form';

  constructor(private http: HttpClient) {}

  /**
   * 获取项目详情
   */
  getProjectDetail(projectId: string | number): Observable<ProjectDetailInfo> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/detail/${projectId}`, {}).pipe(
      map(res => {
        const data = res.data;
        // 处理status：后端返回字符串"进行中"/"已完成"/"终止"，或数字0/1/2
        const status = typeof data.status === 'number' ? this.mapProjectStatus(data.status) : (data.status || '进行中');
        return {
          id: data.id,
          projectName: data.projectName || data.name || '',
          projectCode: data.projectCode || data.id?.toString() || '',
          productModel: data.productModel || '',
          productCategoryId: data.productCategoryId || data.categoryId,
          productCategoryName: data.productCategoryName || data.categoryName || '',
          projectCategoryId: data.projectCategoryId || data.categoryId,
          projectCategoryName: data.projectCategoryName || data.categoryName || '',
          projectType: data.projectType,
          productGroup: data.productGroup || '',
          planStartDate: data.planStartDate || data.beginDate || '',
          planEndDate: data.planEndDate || data.expectedEndDate || '',
          status,
          customerId: data.customerId || 0,
          customerCode: data.customerCode || '',
          customerName: data.customerName || '',
          ownerId: data.ownerId || data.leader?.id || 0,
          ownerName: data.ownerName || data.leader?.name || '',
          productDescription: data.productDescription || '',
          relatedResearchProjectId: data.relatedResearchProjectId,
          relatedResearchProjectName: data.relatedResearchProjectName || '',
          initialFileId: data.initialFileId,
          initialFileName: data.initialFileName
        } as ProjectDetailInfo;
      })
    );
  }

  /**
   * 获取项目统计信息
   * 从项目详情接口中获取stages字段计算统计信息
   */
  getProjectStatistics(projectId: string | number): Observable<ProjectStatistics> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/detail/${projectId}`, {}).pipe(
      map(res => {
        const data = res.data;
        const stages = data.stages || [];
        const forms = data.forms || [];
        // 计算当前阶段：找到第一个状态不是"已完成"的阶段
        const currentStage = stages.find((s: any) => s.status !== '已完成') || stages[0];
        // 计算完成量
        const completedCount = forms.filter((f: any) => f.status === '已通过' || f.status === '已归档').length;
        const totalCount = forms.length;
        // 计算延期数量
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        const delayedCount = forms.filter((f: any) => {
          if (!f.planCompleteDate) return false;
          if (f.status === '已通过' || f.status === '已归档') return false;
          return new Date(f.planCompleteDate) < today;
        }).length;
        return {
          currentStageName: currentStage?.stageName || data.currentStageName || '-',
          currentStageDeadline: currentStage?.planEndDate || data.currentStageDeadline || '-',
          completedCount,
          totalCount,
          delayedCount
        } as ProjectStatistics;
      })
    );
  }

  /**
   * 获取任务列表(按阶段分组)
   */
  getTaskList(projectId: string | number): Observable<StageGroup[]> {
    // 调用 emc-formula-server 的新接口（已过滤）
    return this.http.get<ApiResponse<any>>(`/api/emc-formula/project-form/list/${projectId}`).pipe(
      map(res => {
        const data = res.data;
        const stages = data.stages || [];
        const forms = data.forms || [];
        return this.groupTasksByStageWithStages(stages, forms, projectId);
      })
    );
  }

  /**
   * 获取任务表单数据
   */
  getTaskFormData(taskId: string, revision?: number): Observable<TaskFormData> {
    const revisionQuery = revision != null ? `?revision=${revision}` : '';
    return this.http.post<ApiResponse<any>>(`${this.formUrl}/detail/${taskId}${revisionQuery}`, {}).pipe(
      map(res => this.mapTaskFormData(res.data))
    );
  }

  /**
   * 保存表单内容
   */
  saveFormContent(
    formId: string,
    formData: Record<string, any>,
    templateVersion?: string
  ): Observable<TaskFormData> {
    const requestData = {
      formContent: JSON.stringify(formData),
      formData,
      templateVersion
    };
    return this.http.post<ApiResponse<any>>(`${this.formUrl}/save/${formId}`, requestData).pipe(
      mergeMap(res => {
        const payload = res?.data;
        if (payload != null) {
          return of(this.mapTaskFormData(payload));
        }
        // 部分环境下 body.data 可能为空，保存已成功时再拉一次详情，避免 mapTaskFormData(null) 读 id 报错
        return this.getTaskFormData(formId);
      })
    );
  }

  /**
   * 更新项目信息
   */
  updateProject(payload: ProjectUpdatePayload): Observable<boolean> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/update`, payload).pipe(
      map(res => res.code === 200)
    );
  }

  /**
   * 提交任务（旧方法，保留兼容）
   */
  submitTask(payload: TaskSubmitPayload): Observable<boolean> {
    const requestData = {
      id: payload.id,
      formContent: payload.formData
    };
    return this.http.post<ApiResponse<boolean>>(`${this.formUrl}/submit`, requestData).pipe(
      map(res => res.code === 200)
    );
  }

  /**
   * 提交表单（新接口，传递 formValues 作为 Map）
   */
  submitForm(
    formId: string,
    formContent: Record<string, any>,
    templateVersion?: string
  ): Observable<boolean> {
    const requestData = {
      id: formId,
      formContent,
      templateVersion
    };
    return this.http.post<ApiResponse<boolean>>(`${this.formUrl}/submit`, requestData).pipe(
      map(res => res.code === 200)
    );
  }

  /**
   * 撤回任务
   */
  withdrawTask(taskId: string): Observable<boolean> {
    return this.http.post<ApiResponse<boolean>>(`${this.formUrl}/withdraw/${taskId}`, {}).pipe(
      map(res => res.code === 200)
    );
  }

  /**
   * 审核任务-通过
   */
  approveTask(taskId: string): Observable<boolean> {
    const requestData = {
      id: taskId,
      approved: true
    };
    return this.http.post<ApiResponse<boolean>>(`${this.formUrl}/approve`, requestData).pipe(
      map(res => res.code === 200)
    );
  }

  /**
   * 审核任务-驳回
   */
  rejectTask(taskId: string, rejectReason: string): Observable<boolean> {
    const requestData = {
      id: taskId,
      approved: false,
      rejectReason
    };
    return this.http.post<ApiResponse<boolean>>(`${this.formUrl}/reject`, requestData).pipe(
      map(res => res.code === 200)
    );
  }

  /**
   * 审核任务(兼容旧方法)
   */
  reviewTask(taskId: string, approved: boolean, comment?: string): Observable<boolean> {
    if (approved) {
      return this.approveTask(taskId);
    } else {
      return this.rejectTask(taskId, comment || '');
    }
  }

  /**
   * 批量导出任务
   */
  exportTasks(taskIds?: string[]): Observable<Blob> {
    const formIds = taskIds || [];
    return this.http.post(`${this.formUrl}/export`, formIds, { responseType: 'blob' });
  }

  /**
   * 获取客户列表
   * TODO: 待后端提供客户列表接口后对接
   */
  getCustomerList(keyword?: string): Observable<CustomerOption[]> {
    return this.http.post<ApiResponse<any[]>>('/api/emc-apqp/customer/list', { keyword }).pipe(
      map(res => {
        const data = res.data || [];
        return data.map((c: any) => ({
          id: c.id,
          code: c.code || c.customerCode || '',
          name: c.name || c.customerName || ''
        }));
      })
    );
  }

  /**
   * 获取用户列表
   */
  getUserList(): Observable<UserOption[]> {
    return this.http.get<ApiResponse<any[]>>('/api/v1/user/emc-formula/getAllUser').pipe(
      map(res => {
        const data = res.data || [];
        return data.map((u: any) => ({
          id: u.id,
          userName: u.userName || u.name || ''
        }));
      })
    );
  }

  /**
   * 获取产品分类列表
   */
  getProductCategoryList(): Observable<Array<{ id: string; categoryName: string }>> {
    return this.http.post<ApiResponse<any[]>>('/api/emc-apqp/product-category/list', {}).pipe(
      map(res => {
        const data = res.data || [];
        return data.map((c: any) => ({
          id: c.id,
          categoryName: c.categoryName || c.name || ''
        }));
      })
    );
  }

  /**
   * 下载初始文件
   */
  downloadInitialFile(fileId: string): Observable<Blob> {
    return this.http.get(`/api/emc-formula/file/download/${fileId}`, { responseType: 'blob' });
  }

  /**
   * 上传文件
   */
  uploadFile(file: File): Observable<{ fileUuid: string }> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ApiResponse<any>>('/api/emc-formula/file/upload', formData).pipe(
      map(res => ({ fileUuid: res.data?.fileUuid || res.data?.id || res.data }))
    );
  }

  /**
   * 基于阶段列表和表单列表构建阶段分组
   * 即使没有表单，也会显示所有阶段
   */
  private groupTasksByStageWithStages(stages: any[], forms: any[], projectId: string | number): StageGroup[] {
    // 1. 先创建所有阶段分组
    const stageGroups: StageGroup[] = stages.map((stage, index) => ({
      stageId: stage.id,
      stageName: stage.stageName || '未命名阶段',
      stageOrder: stage.stageOrder || (index + 1),
      expanded: index < 2, // 默认展开前2个阶段
      tasks: []
    }));

    // 2. 创建阶段ID到分组的映射
    const stageMap = new Map<string, StageGroup>();
    stageGroups.forEach(group => {
      stageMap.set(group.stageId, group);
    });

    // 3. 将表单分配到对应的阶段
    forms.forEach((form, index) => {
      const stageId = form.projectStageId;
      const stageGroup = stageMap.get(stageId);

      if (stageGroup) {
        const taskItem: TaskItem = {
          id: form.id,
          projectId: projectId as any,
          stageId,
          stageName: stageGroup.stageName,
          stageOrder: stageGroup.stageOrder,
          contentOrder: form.contentOrder || (index + 1),
          contentName: form.formName || '',
          status: this.mapTaskStatus(form.status),
          departmentId: form.departmentId,
          departmentName: form.departmentName || '',
          responsibleId: form.ownerId,
          responsibleName: form.ownerName || '',
          reviewerId: form.reviewerId,
          reviewerName: form.reviewerName || '',
          planCompleteDate: form.planCompleteDate || '',
          actualCompleteDate: form.archivedTime ? form.archivedTime.split('T')[0] : undefined,
          isDelayed: this.checkIsDelayed(form)
        };

        stageGroup.tasks.push(taskItem);
      }
    });

    // 4. 按阶段顺序排序
    return stageGroups.sort((a, b) => a.stageOrder - b.stageOrder);
  }

  private mapProjectStatus(status: number): string {
    switch (status) {
      case 0: return '进行中';
      case 1: return '已完成';
      case 2: return '终止';
      default: return '进行中';
    }
  }

  private mapTaskStatus(status: string): '未完成' | '已完成' | '审核中' | '审核未通过' {
    switch (status) {
      case '草稿': return '未完成';
      case '待评审': return '审核中';
      case '审核中': return '审核中';
      case '已通过': return '已完成';
      case '已驳回': return '审核未通过';
      case '审核未通过': return '审核未通过';
      case '已归档': return '已完成';
      case '已完成': return '已完成';
      default: return '未完成';
    }
  }

  private checkIsDelayed(task: any): boolean {
    if (!task.planCompleteDate) return false;
    if (task.status === '已通过' || task.status === '已归档') return false;
    const planDate = new Date(task.planCompleteDate);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    return planDate < today;
  }

  private mapTaskFormData(data: any): TaskFormData {
    const d = data ?? {};
    return {
      id: d.id != null ? String(d.id) : '',
      contentName: d.formName || '',
      stageName: d.stageName || '',
      planCompleteDate: d.planCompleteDate || '',
      status: this.mapTaskStatus(d.status),
      formFields: [],
      formTplId: d.formTplId,
      formContent: d.formContent,
      formMeta: d.formMeta || null,
      formDocument: d.formDocument || undefined,
      sheetView: d.sheetView || null,
      pageKey: d.pageKey,
      templateVersion: d.templateVersion,
      projectId: d.projectId,
      projectName: d.projectName || '',
      ownerName: d.ownerName || '',
      ownerId: d.ownerId,
      referenceWarnings: d.referenceWarnings || [],
      readonlySheetTargets: d.readonlySheetTargets || []
    } as TaskFormData;
  }
}
