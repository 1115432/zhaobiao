import { Injectable } from '@angular/core';
import { Observable, map, switchMap } from 'rxjs';
import { HazardousSubstanceApi, CustomerApi } from '@core/api';
import {
  HazardousMaterialItem,
  HazardousMaterialListQuery,
  HazardousMaterialListResult,
  HazardousMaterialHistoryItem,
  HazardousMaterialUploadPayload
} from './interface';

@Injectable({
  providedIn: 'root'
})
export class HazardousMaterialService {

  constructor(
    private hazardousSubstanceApi: HazardousSubstanceApi,
    private customerApi: CustomerApi
  ) { }

  list(query: HazardousMaterialListQuery): Observable<HazardousMaterialListResult> {
    return this.hazardousSubstanceApi.page({
      keyword: query.keyword,
      pageParam: query.pageParam
    }).pipe(
      map((res: any) => {
        const records = res.data || [];
        
        // 按客户分组
        const customerMap = new Map<string, HazardousMaterialItem>();
        
        records.forEach((item: any) => {
          const customerId = item.customerId;
          const customerCode = item.customerCode || '';
          
          if (!customerMap.has(customerId)) {
            customerMap.set(customerId, {
              customerId: item.customerId,
              customerCode,
              customerName: item.customerName || '',
              isFixed: customerCode === 'K0000', // 华海诚科固定客户
              files: []
            });
          }
          
          const customer = customerMap.get(customerId);
          if (!customer) return;
          customer.files.push({
            id: item.id,
            fileUuid: item.fileUuid || '',
            fileName: item.fileName || '',
            version: item.version || 'V1',
            updateTime: item.updateTime || '',
            updaterName: item.updaterName || '',
            remark: item.description || ''
          });
        });
        
        // 转换为数组并排序:固定客户(K0000)排在最前面
        const list = Array.from(customerMap.values());
        list.sort((a, b) => {
          if (a.isFixed && !b.isFixed) return -1;
          if (!a.isFixed && b.isFixed) return 1;
          return 0;
        });
        
        const total = res.page?.total || 0;
        
        return { list, total };
      })
    );
  }

  getCustomerOptions(): Observable<string[]> {
    return this.customerApi.list({ pageParam: { pageNum: 1, pageSize: 1000 } }).pipe(
      map(res => (res.data || []).map(c => c.name).filter(Boolean))
    );
  }

  getHistory(substanceId: string): Observable<HazardousMaterialHistoryItem[]> {
    return this.hazardousSubstanceApi.history(substanceId).pipe(
      map((res: any) => (res.data || []).map((item: any, index: number) => ({
        serial: index + 1,
        version: item.version || 'V1',
        status: item.status === 'current' ? '当前版本' : '历史版本',
        updateTime: item.updateTime || '',
        updaterName: item.updaterName || '',
        description: item.description || '',
        fileUuid: item.fileUuid || '',
        fileName: item.fileName || '',
        fileSize: this.formatFileSize(item.fileSize)
      })))
    );
  }

  delete(id: string): Observable<boolean> {
    return this.hazardousSubstanceApi.delete(id).pipe(
      map((res: any) => res.code === 200)
    );
  }

  batchDelete(fileIds: string[]): Observable<number> {
    return this.hazardousSubstanceApi.batchDelete(fileIds).pipe(
      map((res: any) => res.data || 0)
    );
  }

  upload(payload: HazardousMaterialUploadPayload): Observable<boolean> {
    // 获取客户ID列表
    return this.customerApi.list({ pageParam: { pageNum: 1, pageSize: 1000 } }).pipe(
      map((res: any) => {
        const customers = res.data || [];
        const customerIds: string[] = [];
        
        payload.customerNames.forEach(name => {
          const customer = customers.find((c: any) => c.name === name);
          if (customer && customer.id) {
            customerIds.push(String(customer.id));
          }
        });
        
        return customerIds;
      }),
      switchMap(customerIds => {
        if (customerIds.length === 0) {
          return new Observable<boolean>(observer => {
            observer.next(false);
            observer.complete();
          });
        }
        
        return this.hazardousSubstanceApi.upload(customerIds, payload.remark, payload.files).pipe(
          map((res: any) => res.code === 200)
        );
      })
    );
  }

  update(id: string, description: string, file: File): Observable<boolean> {
    return this.hazardousSubstanceApi.update(id, description, file).pipe(
      map((res: any) => res.code === 200)
    );
  }

  private formatFileSize(size: number | null | undefined): string {
    if (!size || size <= 0) return '';
    if (size < 1024) return size + 'B';
    if (size < 1024 * 1024) return (size / 1024).toFixed(1) + 'KB';
    if (size < 1024 * 1024 * 1024) return (size / (1024 * 1024)).toFixed(1) + 'MB';
    return (size / (1024 * 1024 * 1024)).toFixed(1) + 'GB';
  }
}
