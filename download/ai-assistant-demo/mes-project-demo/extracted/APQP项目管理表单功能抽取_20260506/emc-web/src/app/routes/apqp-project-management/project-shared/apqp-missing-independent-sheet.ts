/**
 * 与 doc/pages 089、090 一致：无独立工作表时的占位说明（第五阶段条目）。
 */
export const APQP_MISSING_INDEPENDENT_SHEET_PAGE_KEYS = new Set<string>([
  'mass_production',
  'process_capability_report'
]);

export function isApqpMissingIndependentSheetPage(pageKey: string | null | undefined): boolean {
  return !!pageKey && APQP_MISSING_INDEPENDENT_SHEET_PAGE_KEYS.has(pageKey);
}

/** 原型 HTML 中 entry.note；090 为「见MES系统」 */
export function apqpMissingIndependentSheetNote(pageKey: string | null | undefined): string {
  if (pageKey === 'process_capability_report') {
    return '见MES系统';
  }
  return '';
}
