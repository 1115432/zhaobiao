import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { FormReferenceRuleVo } from './reference-rule.interface';

interface ApiResponse<T> {
  code: number;
  msg: string;
  data: T;
  message?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ReferenceRuleAdminService {

  constructor(private http: HttpClient) { }

  private base(formTplId: string): string {
    return `/api/emc-formula/admin/form-tpl/${formTplId}/reference-rules`;
  }

  list(formTplId: string): Observable<FormReferenceRuleVo[]> {
    return this.http.get<ApiResponse<FormReferenceRuleVo[]>>(this.base(formTplId)).pipe(
      map(res => {
        if (res.code !== 200) {
          throw new Error(res.msg || res.message || '加载失败');
        }
        return res.data || [];
      })
    );
  }

  create(formTplId: string, body: FormReferenceRuleVo): Observable<number> {
    return this.http.post<ApiResponse<number>>(this.base(formTplId), body).pipe(
      map(res => {
        if (res.code !== 200) {
          throw new Error(res.msg || res.message || '创建失败');
        }
        return res.data as number;
      })
    );
  }

  update(formTplId: string, ruleId: string, body: FormReferenceRuleVo): Observable<void> {
    const encoded = encodeURIComponent(ruleId);
    return this.http.put<ApiResponse<unknown>>(`${this.base(formTplId)}/${encoded}`, body).pipe(
      map(res => {
        if (res.code !== 200) {
          throw new Error(res.msg || res.message || '更新失败');
        }
      })
    );
  }

  delete(formTplId: string, ruleId: string): Observable<void> {
    const encoded = encodeURIComponent(ruleId);
    return this.http.delete<ApiResponse<unknown>>(`${this.base(formTplId)}/${encoded}`).pipe(
      map(res => {
        if (res.code !== 200) {
          throw new Error(res.msg || res.message || '删除失败');
        }
      })
    );
  }
}
