import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';

interface FormulaVersion {
  id: string;
  name: string;
  version: string;
  formulaName: string;
  versionType: string;
  createTime: string;
}

@Component({
  selector: 'app-formula-selection-modal',
  templateUrl: './formula-selection-modal.component.html',
  styleUrls: ['./formula-selection-modal.component.less']
})
export class FormulaSelectionModalComponent implements OnChanges {
  @Input() visible = false;
  @Input() formulaVersions: FormulaVersion[] = [];
  @Output() visibleChange = new EventEmitter<boolean>();
  @Output() selectionConfirm = new EventEmitter<string[]>();

  selectedIds: string[] = [];

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['visible']?.currentValue) {
      this.selectedIds = [];
    }

    if (changes['formulaVersions']) {
      const validIds = new Set(this.formulaVersions.map(item => item.id));
      this.selectedIds = this.selectedIds.filter(id => validIds.has(id));
    }
  }

  handleOk(): void {
    this.selectionConfirm.emit([...this.selectedIds]);
    this.visible = false;
    this.visibleChange.emit(false);
  }

  handleCancel(): void {
    this.visible = false;
    this.visibleChange.emit(false);
  }

  toggleSelection(id: string, checked: boolean): void {
    if (checked) {
      if (this.selectedIds.length < 5) {
        this.selectedIds = [...this.selectedIds, id];
      }
      return;
    }

    this.selectedIds = this.selectedIds.filter(selectedId => selectedId !== id);
  }

  isSelected(id: string): boolean {
    return this.selectedIds.includes(id);
  }

  clearSelection(): void {
    this.selectedIds = [];
  }
}
