import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { map, switchMap } from 'rxjs/operators';
import {
  ProjectItem,
  ProjectListQuery,
  ProjectListResult,
  ProjectCreatePayload,
  ProjectDetailVo,
  CustomerItem,
  DevelopmentPlanVo,
  DevelopmentPlanSavePayload,
  ImportResultVo
} from './interface';

interface ApiResponse<T> {
  code: number;
  msg: string;
  data: T;
  page?: {
    total: number;
    pageNum: number;
    pageSize: number;
  };
}

@Injectable({
  providedIn: 'root'
})
export class ProjectListService {
  private readonly baseUrl = '/api/emc-apqp/project';
  private readonly customerUrl = '/api/emc-apqp/customer';
  private readonly developmentPlanUrl = '/api/emc-apqp/development-plan';

  constructor(private http: HttpClient) {}

  list(query: ProjectListQuery): Observable<ProjectListResult> {
    return this.http.post<ApiResponse<ProjectItem[]>>(`${this.baseUrl}/list`, query).pipe(
      map(res => ({
        list: res.data || [],
        total: res.page?.total || 0
      }))
    );
  }

  create(payload: ProjectCreatePayload): Observable<string> {
    return this.http.post<ApiResponse<string>>(`${this.baseUrl}/create`, payload).pipe(
      map(res => {
        if (res.code !== 200) {
          throw new Error(res.msg || '创建失败');
        }
        return res.data;
      })
    );
  }

  detail(id: string): Observable<ProjectDetailVo> {
    return this.http.post<ApiResponse<ProjectDetailVo>>(`${this.baseUrl}/detail/${id}`, {}).pipe(
      map(res => res.data)
    );
  }

  listCustomers(keyword?: string): Observable<CustomerItem[]> {
    return this.http.post<ApiResponse<any[]>>(`${this.customerUrl}/list`, {
      pageParam: { pageNum: 1, pageSize: 500 },
      keyword
    }).pipe(
      map(res => (res.data || []).map(item => ({
        id: String(item.id),
        customerName: item.name,
        customerCode: item.code
      })))
    );
  }

  listProductCategories(): Observable<any[]> {
    return this.http.post<ApiResponse<any[]>>('/api/emc-apqp/product-category/list', {
      pageParam: { pageNum: 1, pageSize: 100 }
    }).pipe(
      map(res => res.data || [])
    );
  }

  listProjectCategories(productCategoryId?: number | string, enabled?: boolean): Observable<any[]> {
    const body: any = {
      pageParam: { pageNum: 1, pageSize: 100 }
    };
    if (productCategoryId != null) {
      body.productCategoryId = productCategoryId;
    }
    if (enabled != null) {
      body.enabled = enabled;
    }
    return this.http.post<ApiResponse<any[]>>('/api/emc-apqp/project-category-config/list', body).pipe(
      map(res => res.data || [])
    );
  }

  getDevelopmentPlan(projectId: string | number): Observable<DevelopmentPlanVo[]> {
    return this.http.post<ApiResponse<DevelopmentPlanVo[]>>(`${this.developmentPlanUrl}/list/${projectId}`, {}).pipe(
      map(res => res.data || [])
    );
  }

  saveDevelopmentPlan(payload: DevelopmentPlanSavePayload): Observable<boolean> {
    return this.http.post<ApiResponse<boolean>>(`${this.developmentPlanUrl}/save`, payload).pipe(
      map(res => res.data)
    );
  }

  downloadPlanTemplate(projectId: string | number): Observable<Blob> {
    return this.http.get(`${this.developmentPlanUrl}/template/${projectId}`, {
      responseType: 'blob'
    });
  }

  importDevelopmentPlan(projectId: string | number, file: File): Observable<ImportResultVo> {
    const formData = new FormData();
    formData.append('projectId', projectId.toString());
    formData.append('file', file);
    return this.http.post<ApiResponse<ImportResultVo>>(`${this.developmentPlanUrl}/import`, formData).pipe(
      map(res => res.data)
    );
  }

  getAllUsers(): Observable<Array<{ id: string; userName: string }>> {
    return this.http.get<ApiResponse<any[]>>('/api/v1/user/emc-formula/getAllUser').pipe(
      map(res => (res.data || []).map((u: any) => ({
        id: u.id,
        userName: u.userName || u.name
      })))
    );
  }

  listUsers(): Observable<Array<{ id: string; userName: string }>> {
    return this.getAllUsers();
  }

  listDictionaryEnums(dictionaryId: string | number): Observable<Array<{ id: string; name: string; value: string; selected: boolean }>> {
    return this.http.post<ApiResponse<any[]>>(`/api/emc-formula/dictionary/list-enums/${dictionaryId}`, {}).pipe(
      map(res => (res.data || []).map((item: any) => ({
        id: item.id,
        name: item.name,
        value: item.name,
        selected: !!item.selected
      })))
    );
  }

  listDictionaryEnumsByName(dictName: string): Observable<Array<{ id: string; name: string; value: string; selected: boolean }>> {
    return this.http.post<ApiResponse<any[]>>('/api/emc-formula/dictionary/list-dictionaries', { name: dictName, type: 1 }).pipe(
      switchMap(res => {
        const dict = (res.data || []).find((d: any) => d.name === dictName);
        if (!dict) return of([]);
        return this.listDictionaryEnums(dict.id);
      })
    );
  }

  uploadFile(file: File): Observable<{ fileUuid: string }> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ApiResponse<any>>('/api/emc-formula/file/upload', formData).pipe(
      map(res => {
        const data = res.data || {};
        const fileUuid = data.fileUuid || data.uuid || data.id || '';
        return { fileUuid };
      })
    );
  }

  listResearchProjects(keyword?: string): Observable<Array<{ id: string; projectName: string }>> {
    return this.http.post<ApiResponse<any[]>>(`${this.baseUrl}/list`, {
      pageParam: { pageNum: 1, pageSize: 50 },
      projectType: '基础研究类',
      projectName: keyword || undefined
    }).pipe(
      map(res => (res.data || []).map((item: any) => ({
        id: item.id,
        projectName: item.projectName
      })))
    );
  }
}
