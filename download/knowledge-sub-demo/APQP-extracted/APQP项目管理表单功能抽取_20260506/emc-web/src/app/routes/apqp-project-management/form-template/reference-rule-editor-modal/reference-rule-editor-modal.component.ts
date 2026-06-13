import { Component, Inject, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NZ_MODAL_DATA, NzModalRef } from 'ng-zorro-antd/modal';
import { NzMessageService } from 'ng-zorro-antd/message';
import { ReferenceRuleAdminService } from '../reference-rule-admin.service';
import { FormReferenceRuleVo } from '../reference-rule.interface';

export interface ReferenceRuleEditorModalData {
  formTplId: string;
  mode: 'create' | 'edit';
  initial?: FormReferenceRuleVo;
}

@Component({
  selector: 'app-reference-rule-editor-modal',
  templateUrl: './reference-rule-editor-modal.component.html',
  styleUrls: ['./reference-rule-editor-modal.component.less']
})
export class ReferenceRuleEditorModalComponent implements OnInit {

  form: FormGroup;
  saving = false;
  readonly ruleTypeOptions = [
    { label: 'DERIVED（派生）', value: 'DERIVED' },
    { label: 'SHARED_SOURCE（共享源）', value: 'SHARED_SOURCE' }
  ];
  readonly mergePolicyOptions = [
    { label: 'FIRST_NON_BLANK', value: 'FIRST_NON_BLANK' },
    { label: 'CONCAT_TEXT', value: 'CONCAT_TEXT' },
    { label: 'JSON_DEEP_MERGE', value: 'JSON_DEEP_MERGE' },
    { label: 'REPLACE_ARRAY', value: 'REPLACE_ARRAY' },
    { label: 'OVERWRITE_BY_ORDER', value: 'OVERWRITE_BY_ORDER' }
  ];
  readonly fillModeOptions = [
    { label: 'ON_LOAD_READONLY', value: 'ON_LOAD_READONLY' },
    { label: 'ON_LOAD_EDITABLE', value: 'ON_LOAD_EDITABLE' }
  ];

  constructor(
    private fb: FormBuilder,
    private modalRef: NzModalRef,
    private message: NzMessageService,
    private referenceRuleApi: ReferenceRuleAdminService,
    @Inject(NZ_MODAL_DATA) public data: ReferenceRuleEditorModalData
  ) {
    this.form = this.fb.group({
      ruleId: ['', [Validators.required, Validators.maxLength(64), Validators.pattern(/^[a-zA-Z0-9_-]+$/)]],
      ruleType: ['DERIVED', Validators.required],
      enabled: [true],
      priority: [30],
      fillMode: ['ON_LOAD_READONLY'],
      mergePolicy: ['FIRST_NON_BLANK'],
      mergeSeparator: [''],
      prefixLabels: [''],
      description: ['', Validators.maxLength(512)],
      sharedValueKey: [''],
      sourceRevisionPolicy: [''],
      targetFormTplId: [null, Validators.required],
      targetPageKey: ['', Validators.required],
      targetPath: ['', [Validators.required, Validators.maxLength(256)]],
      targetKind: ['FIELD'],
      derivedSources: this.fb.array([]),
      sharedSourceType: ['FORM_FIELD'],
      sharedSourceFormTplId: [null],
      sharedSourcePageKey: [''],
      sharedSourcePath: [''],
      sharedTargets: this.fb.array([])
    });
  }

  ngOnInit(): void {
    if (this.data.mode === 'edit' && this.data.initial) {
      this.patchFromInitial(this.data.initial);
    } else {
      this.addDerivedSourceRow();
    }
    this.onRuleTypeChange(this.form.get('ruleType')!.value);
    this.form.get('ruleType')!.valueChanges.subscribe(v => this.onRuleTypeChange(v));
  }

  get derivedSources(): FormArray {
    return this.form.get('derivedSources') as FormArray;
  }

  get sharedTargets(): FormArray {
    return this.form.get('sharedTargets') as FormArray;
  }

  addDerivedSourceRow(): void {
    this.derivedSources.push(this.fb.group({
      sourceType: ['FORM_FIELD', Validators.required],
      formTplId: [null, Validators.required],
      pageKey: ['', Validators.required],
      path: ['', [Validators.required, Validators.maxLength(256)]],
      sourceRevisionPolicy: ['']
    }));
  }

  removeDerivedSourceRow(i: number): void {
    if (this.derivedSources.length <= 1) {
      this.message.warning('至少保留一个来源');
      return;
    }
    this.derivedSources.removeAt(i);
  }

  addSharedTargetRow(): void {
    this.sharedTargets.push(this.fb.group({
      formTplId: [null, Validators.required],
      pageKey: ['', Validators.required],
      path: ['', [Validators.required, Validators.maxLength(256)]],
      kind: ['FIELD']
    }));
  }

  removeSharedTargetRow(i: number): void {
    this.sharedTargets.removeAt(i);
  }

  cancel(): void {
    this.modalRef.destroy();
  }

  submit(): void {
    if (this.form.invalid) {
      Object.values(this.form.controls).forEach(c => {
        if (c instanceof FormGroup) {
          Object.values(c.controls).forEach(x => x.markAsDirty());
        } else {
          c.markAsDirty();
        }
      });
      this.derivedSources.controls.forEach(c => c.markAsDirty());
      this.sharedTargets.controls.forEach(c => c.markAsDirty());
      this.message.error('请检查表单');
      return;
    }
    const payload = this.buildPayload();
    this.saving = true;
    if (this.data.mode === 'create') {
      this.referenceRuleApi.create(this.data.formTplId, payload).subscribe({
        next: () => {
          this.message.success('保存成功');
          this.saving = false;
          this.modalRef.close(true);
        },
        error: (err) => {
          this.saving = false;
          this.message.error(err?.message || '保存失败');
        }
      });
    } else {
      this.referenceRuleApi.update(this.data.formTplId, payload.ruleId, payload).subscribe({
        next: () => {
          this.message.success('更新成功');
          this.saving = false;
          this.modalRef.close(true);
        },
        error: (err) => {
          this.saving = false;
          this.message.error(err?.message || '更新失败');
        }
      });
    }
  }

  private onRuleTypeChange(rt: string): void {
    const tForm = this.form.get('targetFormTplId')!;
    const tPk = this.form.get('targetPageKey')!;
    const tPath = this.form.get('targetPath')!;
    const sk = this.form.get('sharedValueKey')!;
    if (rt === 'SHARED_SOURCE') {
      tForm.clearValidators();
      tPk.clearValidators();
      tPath.clearValidators();
      sk.setValidators([Validators.required, Validators.maxLength(128)]);
    } else {
      sk.clearValidators();
      tForm.setValidators([Validators.required]);
      tPk.setValidators([Validators.required]);
      tPath.setValidators([Validators.required, Validators.maxLength(256)]);
    }
    tForm.updateValueAndValidity();
    tPk.updateValueAndValidity();
    tPath.updateValueAndValidity();
    sk.updateValueAndValidity();
    if (rt === 'SHARED_SOURCE' && this.sharedTargets.length === 0) {
      this.addSharedTargetRow();
    }
  }

  private patchFromInitial(v: FormReferenceRuleVo): void {
    this.form.patchValue({
      ruleId: v.ruleId,
      ruleType: v.ruleType,
      enabled: v.enabled !== false,
      priority: v.priority ?? 30,
      fillMode: v.fillMode || 'ON_LOAD_READONLY',
      mergePolicy: v.mergePolicy || 'FIRST_NON_BLANK',
      mergeSeparator: v.mergeOptions?.separator || '',
      prefixLabels: (v.mergeOptions?.prefixLabels || []).join(','),
      description: v.description || '',
      sharedValueKey: v.sharedValueKey || '',
      sourceRevisionPolicy: v.sourceRevisionPolicy || '',
      targetFormTplId: v.target?.formTplId ?? null,
      targetPageKey: v.target?.pageKey || '',
      targetPath: v.target?.path || '',
      targetKind: v.target?.kind || 'FIELD',
      sharedSourceType: v.source?.sourceType || 'FORM_FIELD',
      sharedSourceFormTplId: v.source?.formTplId ?? null,
      sharedSourcePageKey: v.source?.pageKey || '',
      sharedSourcePath: v.source?.path || ''
    });
    this.form.get('ruleId')!.disable();
    while (this.derivedSources.length) {
      this.derivedSources.removeAt(0);
    }
    if (v.ruleType === 'DERIVED' && v.sources?.length) {
      v.sources.forEach(s => {
        this.derivedSources.push(this.fb.group({
          sourceType: [s.sourceType || 'FORM_FIELD', Validators.required],
          formTplId: [s.formTplId ?? null, Validators.required],
          pageKey: [s.pageKey || '', Validators.required],
          path: [s.path || '', [Validators.required, Validators.maxLength(256)]],
          sourceRevisionPolicy: [s.sourceRevisionPolicy || '']
        }));
      });
    } else {
      this.addDerivedSourceRow();
    }
    while (this.sharedTargets.length) {
      this.sharedTargets.removeAt(0);
    }
    if (v.ruleType === 'SHARED_SOURCE' && v.targets?.length) {
      v.targets.forEach(t => {
        this.sharedTargets.push(this.fb.group({
          formTplId: [t.formTplId, Validators.required],
          pageKey: [t.pageKey, Validators.required],
          path: [t.path, [Validators.required, Validators.maxLength(256)]],
          kind: [t.kind || 'FIELD']
        }));
      });
    }
  }

  private buildPayload(): FormReferenceRuleVo {
    const raw = this.form.getRawValue();
    const labelsRaw = raw.prefixLabels as string;
    const prefixLabels = labelsRaw
      ? String(labelsRaw).split(/[,，]/).map((s: string) => s.trim()).filter(Boolean)
      : [];
    const mergeOptions =
      raw.mergeSeparator || prefixLabels.length
        ? {
            separator: raw.mergeSeparator || undefined,
            prefixLabels: prefixLabels.length ? prefixLabels : undefined
          }
        : undefined;

    const base: FormReferenceRuleVo = {
      ruleId: raw.ruleId as string,
      ruleType: raw.ruleType,
      enabled: !!raw.enabled,
      priority: raw.priority,
      fillMode: raw.fillMode,
      mergePolicy: raw.mergePolicy,
      mergeOptions: mergeOptions as FormReferenceRuleVo['mergeOptions'],
      sourceRevisionPolicy: raw.sourceRevisionPolicy || undefined,
      description: raw.description || undefined
    };

    if (raw.ruleType === 'DERIVED') {
      base.target = {
        formTplId: Number(raw.targetFormTplId),
        pageKey: raw.targetPageKey,
        path: raw.targetPath,
        kind: raw.targetKind || 'FIELD'
      };
      base.sources = this.derivedSources.controls.map((c, i) => {
        const v = c.value;
        return {
          ordinal: i,
          sourceType: v.sourceType,
          formTplId: v.formTplId != null ? Number(v.formTplId) : undefined,
          pageKey: v.pageKey,
          path: v.path,
          sourceRevisionPolicy: v.sourceRevisionPolicy || undefined
        };
      });
      if (this.data.mode === 'edit' && this.data.initial?.revision != null) {
        base.revision = this.data.initial.revision;
      }
    } else {
      base.sharedValueKey = raw.sharedValueKey;
      base.source = {
        sourceType: raw.sharedSourceType,
        formTplId: raw.sharedSourceFormTplId != null ? Number(raw.sharedSourceFormTplId) : undefined,
        pageKey: raw.sharedSourcePageKey,
        path: raw.sharedSourcePath
      };
      base.targets = this.sharedTargets.controls.map((c, i) => {
        const v = c.value;
        return {
          formTplId: Number(v.formTplId),
          pageKey: v.pageKey,
          path: v.path,
          kind: v.kind || 'FIELD'
        };
      });
      if (this.data.mode === 'edit' && this.data.initial?.revision != null) {
        base.revision = this.data.initial.revision;
      }
    }

    return base;
  }
}
