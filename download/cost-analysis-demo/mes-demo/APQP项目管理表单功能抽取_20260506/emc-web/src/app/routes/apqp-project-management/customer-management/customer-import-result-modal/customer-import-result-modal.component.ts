import { ChangeDetectionStrategy, Component, Inject } from '@angular/core';
import { HttpClient, HttpHeaders, HttpResponse } from '@angular/common/http';
import { SettingsService } from '@core/settings';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NZ_MODAL_DATA } from 'ng-zorro-antd/modal';
import { CustomerImportResult } from '@core/api/public_api';

@Component({
  selector: 'app-customer-import-result-modal',
  templateUrl: './customer-import-result-modal.component.html',
  styleUrls: ['./customer-import-result-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CustomerImportResultModalComponent {

  result: CustomerImportResult;

  constructor(
    private message: NzMessageService,
    private settings: SettingsService,
    private http: HttpClient,
    @Inject(NZ_MODAL_DATA) data: { result: CustomerImportResult }
  ) {
    this.result = data?.result || { successCount: 0, failCount: 0 };
  }

  downloadFail(): void {
    const fileUuid = this.result?.failFileUuid;
    if (!fileUuid) {
      this.message.warning('失败明细文件不存在');
      return;
    }

    const tokenHeader = this.settings.ssoTokenHeader || 'Access-Token';
    const token = this.settings.getToken() || '';
    const headers = new HttpHeaders({ [tokenHeader]: token });
    const url = `api/emc-apqp/customer/import-fail/download?fileUuid=${encodeURIComponent(fileUuid)}`;

    this.http.get(url, { headers, observe: 'response', responseType: 'blob' }).subscribe({
      next: (res: HttpResponse<Blob>) => {
        const blob = res.body;
        if (!blob) {
          this.message.error('下载失败：文件内容为空');
          return;
        }
        const fileName = this.parseFilename(res.headers.get('content-disposition')) || '客户导入失败明细.xlsx';
        const objectUrl = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = objectUrl;
        a.download = fileName;
        document.body.appendChild(a);
        a.click();
        a.remove();
        URL.revokeObjectURL(objectUrl);
      },
      error: (err) => {
        this.message.error('下载失败：' + (err?.error?.message || '未知错误'));
      }
    });
  }

  private parseFilename(contentDisposition: string | null): string {
    if (!contentDisposition) return '';
    const value = contentDisposition;
    const starMatch = value.match(/filename\*=UTF-8''([^;]+)/i);
    if (starMatch && starMatch[1]) {
      try {
        return decodeURIComponent(starMatch[1].trim());
      } catch {
        return starMatch[1].trim();
      }
    }
    const match = value.match(/filename="([^"]+)"/i) || value.match(/filename=([^;]+)/i);
    if (match && match[1]) return match[1].trim().replace(/^"|"$/g, '');
    return '';
  }
}
