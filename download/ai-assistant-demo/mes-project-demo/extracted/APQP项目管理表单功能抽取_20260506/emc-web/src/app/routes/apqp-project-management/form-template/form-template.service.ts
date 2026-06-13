import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import {
  FormTplItem,
  FormTplListQuery,
  FormTplListResult,
  FormTplCreatePayload,
  FormTplUpdatePayload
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
export class FormTemplateService {
  private readonly baseUrl = '/api/emc-apqp/form-tpl';

  constructor(private http: HttpClient) {}

  list(query: FormTplListQuery): Observable<FormTplListResult> {
    return this.http.post<ApiResponse<FormTplItem[]>>(`${this.baseUrl}/list`, query).pipe(
      map(res => ({
        list: res.data || [],
        total: res.page?.total || 0
      }))
    );
  }

  create(payload: FormTplCreatePayload): Observable<number> {
    return this.http.post<ApiResponse<number>>(`${this.baseUrl}/create`, payload).pipe(
      map(res => res.data)
    );
  }

  update(payload: FormTplUpdatePayload): Observable<boolean> {
    return this.http.post<ApiResponse<boolean>>(`${this.baseUrl}/update`, payload).pipe(
      map(res => res.data)
    );
  }

  delete(id: string): Observable<'ok' | 'used' | 'not_found'> {
    return this.http.post<ApiResponse<string>>(`${this.baseUrl}/delete/${id}`, {}).pipe(
      map(res => res.data as 'ok' | 'used' | 'not_found')
    );
  }
}
