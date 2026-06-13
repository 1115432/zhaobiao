import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { isApqpMissingIndependentSheetPage } from '../../project-shared/apqp-missing-independent-sheet';
import {
  FormMetaVO,
  SheetFormView
} from '../interface';

@Component({
  selector: 'app-form-preview-renderer',
  templateUrl: './form-preview-renderer.component.html',
  styleUrls: ['./form-preview-renderer.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FormPreviewRendererComponent {
  @Input() formMeta: FormMetaVO | null = null;
  @Input() sheetView: SheetFormView | null = null;

  /** 089/090：标准页无网格，与任务抽屉一致展示 missing-sheet */
  get showMissingIndependentSheet(): boolean {
    const pk = this.formMeta?.pageKey;
    if (!isApqpMissingIndependentSheetPage(pk)) {
      return false;
    }
    const mr = this.sheetView?.maxRow ?? 0;
    return mr <= 0;
  }
}
