export interface FormReferenceRuleMergeOptions {
  separator?: string;
  prefixLabels?: string[];
}

export interface FormReferenceRuleTarget {
  formTplId: number;
  pageKey: string;
  path: string;
  kind?: string;
}

export interface FormReferenceRuleSource {
  ordinal?: number;
  sourceType: string;
  formTplId?: number;
  pageKey?: string;
  path?: string;
  scope?: string;
  presetKey?: string;
  staticValue?: unknown;
  sourceRevisionPolicy?: string;
}

export interface FormReferenceRuleVo {
  id?: number;
  ruleId: string;
  ruleType: string;
  enabled?: boolean;
  priority?: number;
  fillMode?: string;
  mergePolicy?: string;
  mergeOptions?: FormReferenceRuleMergeOptions;
  sourceRevisionPolicy?: string;
  sharedValueKey?: string;
  cardinality?: string;
  syncMode?: string;
  description?: string;
  target?: FormReferenceRuleTarget;
  sources?: FormReferenceRuleSource[];
  source?: FormReferenceRuleSource;
  targets?: FormReferenceRuleTarget[];
  revision?: number;
}
