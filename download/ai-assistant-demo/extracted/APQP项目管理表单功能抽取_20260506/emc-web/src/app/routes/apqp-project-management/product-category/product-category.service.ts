import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import {
  ProductCategoryItem,
  ProductCategoryListQuery,
  ProductCategoryListResult,
  ProductCategoryCreatePayload,
  ProductCategoryUpdatePayload,
  ProjectCategoryOption
} from './interface';

interface ApiResponse<T> {
  code: number;
  /** 部分后端字段名为 message */
  msg?: string;
  message?: string;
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
export class ProductCategoryService {
  private readonly baseUrl = '/api/emc-apqp/product-category';

  constructor(private http: HttpClient) {}

  list(query: ProductCategoryListQuery): Observable<ProductCategoryListResult> {
    return this.http.post<ApiResponse<ProductCategoryItem[]>>(`${this.baseUrl}/list`, query).pipe(
      map(res => ({
        list: res.data || [],
        total: res.page?.total || 0
      }))
    );
  }

  create(payload: ProductCategoryCreatePayload): Observable<number> {
    return this.http.post<ApiResponse<number>>(`${this.baseUrl}/create`, payload).pipe(
      map(res => res.data)
    );
  }

  update(payload: ProductCategoryUpdatePayload): Observable<boolean> {
    return this.http.post<ApiResponse<boolean>>(`${this.baseUrl}/update`, payload).pipe(
      map(res => {
        if (res.data === true) {
          return true;
        }
        const apiMsg = res.message ?? res.msg ?? '';
        throw new Error(apiMsg || '更新失败');
      })
    );
  }

  delete(id: string): Observable<'ok' | 'used' | 'not_found'> {
    return this.http.post<ApiResponse<string>>(`${this.baseUrl}/delete/${id}`, {}).pipe(
      map(res => res.data as 'ok' | 'used' | 'not_found')
    );
  }

  listProjectCategoryOptions(): Observable<ProjectCategoryOption[]> {
    return this.http.post<ApiResponse<ProjectCategoryOption[]>>(`${this.baseUrl}/project-category-options`, {}).pipe(
      map(res => res.data || [])
    );
  }
}
