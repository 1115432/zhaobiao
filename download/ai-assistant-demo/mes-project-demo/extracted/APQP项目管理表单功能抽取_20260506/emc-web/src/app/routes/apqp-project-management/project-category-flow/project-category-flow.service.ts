import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import {
  ProjectCategoryVO,
  ProjectCategoryQuery,
  ProjectCategoryDTO,
  StageConfigVO,
  StageConfigDTO,
  StageFormDTO,
  UpdateStageConfigDTO,
  FormTemplateVO,
  FormMetaVO,
  ApiResponse
} from './interface';

/**
 * 项目分类与流程配置服务
 * 对接后端 /api/emc-apqp/project-category-config 接口
 */
@Injectable({
  providedIn: 'root'
})
export class ProjectCategoryFlowService {
  private readonly baseUrl = '/api/emc-apqp/project-category-config';

  constructor(private http: HttpClient) {}

  // ==================== 项目分类管理接口 ====================

  /**
   * 查询项目分类列表
   * POST /list
   */
  listCategories(query: ProjectCategoryQuery): Observable<ProjectCategoryVO[]> {
    return this.http.post<ApiResponse<ProjectCategoryVO[]>>(`${this.baseUrl}/list`, query).pipe(
      map(res => res.data || [])
    );
  }

  /**
   * 创建项目分类
   * POST /create
   */
  createCategory(dto: ProjectCategoryDTO): Observable<ProjectCategoryVO> {
    return this.http.post<ApiResponse<ProjectCategoryVO>>(`${this.baseUrl}/create`, dto).pipe(
      map(res => this.handleResponse(res))
    );
  }

  /**
   * 更新项目分类
   * POST /update/{id}
   */
  updateCategory(id: string, dto: ProjectCategoryDTO): Observable<ProjectCategoryVO> {
    return this.http.post<ApiResponse<ProjectCategoryVO>>(`${this.baseUrl}/update/${id}`, dto).pipe(
      map(res => this.handleResponse(res))
    );
  }

  /**
   * 删除项目分类
   * POST /delete/{id}
   */
  deleteCategory(id: string): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/delete/${id}`, {}).pipe(
      map(res => {
        this.handleResponse(res);
        return undefined;
      })
    );
  }

  /**
   * 启用项目分类
   * POST /enable/{id}
   */
  enableCategory(id: string): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/enable/${id}`, {}).pipe(
      map(res => {
        this.handleResponse(res);
        return undefined;
      })
    );
  }

  /**
   * 停用项目分类
   * POST /disable/{id}
   */
  disableCategory(id: string): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/disable/${id}`, {}).pipe(
      map(res => {
        this.handleResponse(res);
        return undefined;
      })
    );
  }

  // ==================== 流程配置管理接口 ====================

  /**
   * 查询流程配置
   * GET /{id}/stage-config
   */
  getStageConfig(categoryId: string): Observable<StageConfigVO[]> {
    return this.http.get<ApiResponse<StageConfigVO[]>>(`${this.baseUrl}/${categoryId}/stage-config`).pipe(
      map(res => res.data || [])
    );
  }

  /**
   * 更新流程配置（整包提交阶段及表单关联）
   * POST /{id}/stage-config
   */
  updateStageConfig(categoryId: string, dto: UpdateStageConfigDTO): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/${categoryId}/stage-config`, dto).pipe(
      map(res => {
        this.handleResponse(res);
        return undefined;
      })
    );
  }

  /**
   * 添加阶段
   * POST /{id}/stages/create
   */
  addStage(categoryId: string, dto: StageConfigDTO): Observable<StageConfigVO> {
    return this.http.post<ApiResponse<StageConfigVO>>(`${this.baseUrl}/${categoryId}/stages/create`, dto).pipe(
      map(res => this.handleResponse(res))
    );
  }

  /**
   * 更新阶段
   * POST /stages/update/{id}
   */
  updateStage(stageId: string, dto: StageConfigDTO): Observable<StageConfigVO> {
    return this.http.post<ApiResponse<StageConfigVO>>(`${this.baseUrl}/stages/update/${stageId}`, dto).pipe(
      map(res => this.handleResponse(res))
    );
  }

  /**
   * 删除阶段
   * POST /stages/delete/{id}
   */
  deleteStage(stageId: string): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/stages/delete/${stageId}`, {}).pipe(
      map(res => {
        this.handleResponse(res);
        return undefined;
      })
    );
  }

  /**
   * 添加表单模板
   * POST /stages/{id}/forms/add
   */
  addFormTemplates(stageId: string, dto: StageFormDTO): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/stages/${stageId}/forms/add`, dto).pipe(
      map(res => {
        this.handleResponse(res);
        return undefined;
      })
    );
  }

  /**
   * 移除表单模板
   * POST /stage-forms/delete/{id}
   */
  removeFormTemplate(stageFormId: string): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/stage-forms/delete/${stageFormId}`, {}).pipe(
      map(res => {
        this.handleResponse(res);
        return undefined;
      })
    );
  }

  /**
   * 调整表单模板顺序
   * POST /stage-forms/{id}/move?direction={direction}
   */
  moveFormTemplate(stageFormId: string, direction: 'up' | 'down'): Observable<void> {
    return this.http.post<ApiResponse<void>>(
      `${this.baseUrl}/stage-forms/${stageFormId}/move?direction=${direction}`,
      {}
    ).pipe(
      map(res => {
        this.handleResponse(res);
        return undefined;
      })
    );
  }

  // ==================== 表单模板池接口 ====================

  /**
   * 查询表单模板池
   * GET /form-templates
   */
  getFormTemplatePool(): Observable<FormTemplateVO[]> {
    return this.http.get<ApiResponse<FormTemplateVO[]>>(`${this.baseUrl}/form-templates`).pipe(
      map(res => res.data || [])
    );
  }

  // ==================== 表单预览元数据接口 ====================

  /**
   * 获取表单预览元数据
   * GET /form-template/preview-meta/{formTplId}
   */
  getPreviewMeta(formTplId: string): Observable<FormMetaVO | null> {
    return this.http.get<ApiResponse<FormMetaVO>>(`${this.baseUrl}/form-template/preview-meta/${formTplId}`).pipe(
      map(res => res.data || null)
    );
  }

  /**
   * 处理API响应，检查业务错误码
   */
  private handleResponse<T>(res: ApiResponse<T>): T {
    if (res.code !== 200) {
      throw { error: { message: res.message, code: res.code } };
    }
    return res.data;
  }
 }
