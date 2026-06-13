import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Inject, OnInit } from '@angular/core';
import { HttpClient, HttpHeaders, HttpResponse } from '@angular/common/http';
import { SettingsService } from '@core/settings';
import { NZ_MODAL_DATA } from 'ng-zorro-antd/modal';
import { NzMessageService } from 'ng-zorro-antd/message';
import { HazardousMaterialHistoryItem } from '../interface';
import { HazardousMaterialService } from '../hazardous-material.service';

@Component({
  selector: 'app-hazardous-material-history-modal',
  templateUrl: './hazardous-material-history-modal.component.html',
  styleUrls: ['./hazardous-material-history-modal.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class HazardousMaterialHistoryModalComponent implements OnInit {

  customerName: string;
  customerCode: string;
  fileName: string;
  currentVersion: string;
  history: HazardousMaterialHistoryItem[] = [];
  historyLoading = false;

  constructor(
    private message: NzMessageService,
    private settings: SettingsService,
    private http: HttpClient,
    private cdr: ChangeDetectorRef,
    private hazardousMaterialService: HazardousMaterialService,
    @Inject(NZ_MODAL_DATA) private data: {
      customerName: string;
      customerCode: string;
      fileName: string;
      currentVersion: string;
      substanceId: string;
      history?: HazardousMaterialHistoryItem[];
    }
  ) {
    this.customerName = data.customerName;
    this.customerCode = data.customerCode || '';
    this.fileName = data.fileName || '';
    this.currentVersion = data.currentVersion || '';
  }

  ngOnInit(): void {
    if (this.data.history && this.data.history.length > 0) {
      this.history = this.data.history.map((item, index) => ({
        ...item,
        serial: index + 1
      }));
    } else if (this.data.substanceId) {
      this.historyLoading = true;
      this.hazardousMaterialService.getHistory(this.data.substanceId).subscribe({
        next: (historyData) => {
          this.history = historyData.map((item, index) => ({
            ...item,
            serial: index + 1
          }));
          this.historyLoading = false;
          this.cdr.markForCheck();
        },
        error: () => {
          this.historyLoading = false;
          this.message.error('加载履历数据失败');
          this.cdr.markForCheck();
        }
      });
    }
  }

  viewFile(fileUuid: string, fileName: string): void {
    if (!fileUuid) {
      this.message.warning('文件不存在');
      return;
    }
    const tokenHeader = this.settings.ssoTokenHeader || 'Access-Token';
    const token = this.settings.getToken() || '';
    const headers = new HttpHeaders({ [tokenHeader]: token });
    const url = `api/emc-formula/file/download/${fileUuid}?view=false`;
    this.http.post(url, null, { headers, observe: 'response', responseType: 'blob' })
      .subscribe({
        next: (res: HttpResponse<Blob>) => {
          const blob = res.body;
          if (!blob) {
            this.message.error('下载失败：文件内容为空');
            return;
          }
          const finalName = (fileName || '').trim() || this.parseFilename(res.headers.get('content-disposition')) || fileUuid;
          const objectUrl = URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = objectUrl;
          a.download = finalName;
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
