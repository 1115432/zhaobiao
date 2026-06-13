const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..', '..');
const PAGES_DIR = path.join(ROOT, 'doc', 'pages');
const APQP_SHEET_DIR = path.join(
  ROOT,
  'emc-server',
  'emc-formula-server',
  'src',
  'main',
  'resources',
  'apqp-sheet'
);
const TEMPLATE_DIR = path.join(APQP_SHEET_DIR, 'templates');
const BINDING_DIR = path.join(APQP_SHEET_DIR, 'bindings');
const MANIFEST_PATH = path.join(APQP_SHEET_DIR, 'manifest.json');
const FORM_TPL_SQL = path.join(
  ROOT,
  'emc-server',
  'emc-formula-server',
  'src',
  'main',
  'resources',
  'db',
  'migration',
  'V0_0_43__init_apqp_form_tpl.sql'
);
const FORM_META_SQL = path.join(
  ROOT,
  'emc-server',
  'emc-formula-server',
  'src',
  'main',
  'resources',
  'db',
  'migration',
  'V0_0_42__create_form_tpl_meta.sql'
);

const SPECIAL_PROCESSOR_TYPES = {
  market_research_report: 'marketResearch',
  manufacturing_feasibility: 'manufacturingFeasibility',
  project_application: 'projectApplication'
};

const SPECIAL_BINDING_FILES = new Set([
  'market_research_report',
  'manufacturing_feasibility',
  'project_application'
]);

function ensureDir(dir) {
  fs.mkdirSync(dir, { recursive: true });
}

function normalizeText(value) {
  return String(value || '')
    .replace(/[：:]/g, '')
    .replace(/\s+/g, '')
    .replace(/\r?\n/g, '')
    .trim();
}

function excelCol(col) {
  let n = col;
  let result = '';
  while (n > 0) {
    const rem = (n - 1) % 26;
    result = String.fromCharCode(65 + rem) + result;
    n = Math.floor((n - 1) / 26);
  }
  return result;
}

function rangeToA1(startRow, startCol, endRow, endCol) {
  const start = `${excelCol(startCol)}${startRow}`;
  const end = `${excelCol(endCol)}${endRow}`;
  return start === end ? start : `${start}:${end}`;
}

function extractPayload(filePath) {
  const html = fs.readFileSync(filePath, 'utf8');
  const match = html.match(/const PAGE_PAYLOAD = (\{.*\});/s);
  if (!match) {
    throw new Error(`PAGE_PAYLOAD not found: ${filePath}`);
  }
  return JSON.parse(match[1]);
}

function splitSqlValues(valuesPart) {
  const values = [];
  let current = '';
  let inString = false;
  for (let i = 0; i < valuesPart.length; i++) {
    const ch = valuesPart[i];
    const next = i + 1 < valuesPart.length ? valuesPart[i + 1] : '';
    if (ch === '\'') {
      if (inString && next === '\'') {
        current += '\'';
        i++;
        continue;
      }
      inString = !inString;
      continue;
    }
    if (ch === ',' && !inString) {
      values.push(current.trim());
      current = '';
      continue;
    }
    current += ch;
  }
  values.push(current.trim());
  return values;
}

function parseInsertValues(sql, expectedColumns) {
  const lines = sql.split(/\r?\n/).filter(line => line.startsWith('INSERT INTO'));
  return lines
    .map(line => {
      const valuesPart = line.substring(line.indexOf('VALUES (') + 8, line.lastIndexOf(');'));
      const values = splitSqlValues(valuesPart);
      if (values.length < expectedColumns.length) {
        return null;
      }
      const row = {};
      expectedColumns.forEach((col, index) => {
        let value = values[index];
        if (value === 'NULL') {
          row[col] = null;
        } else if (/^-?\d+$/.test(value)) {
          row[col] = Number(value);
        } else {
          row[col] = value.replace(/\\\\\"/g, '\\"');
        }
      });
      return row;
    })
    .filter(Boolean);
}

function loadFormsByStage(stageGroup) {
  const sql = fs.readFileSync(FORM_TPL_SQL, 'utf8');
  const tupleLines = sql
    .split(/\r?\n/)
    .map(line => line.trim())
    .filter(line => line.startsWith('('));

  const rows = tupleLines.map(line => {
    const tuple = line.replace(/,$/, '');
    const values = splitSqlValues(tuple.slice(1, -1));
    return {
      id: Number(values[0]),
      formName: values[1],
      fileCode: values[2],
      tplVersion: values[3],
      pageKey: values[4],
      templateUuid: values[5],
      sheetName: values[6],
      stageGroup: values[7]
    };
  });

  return rows.filter(row => row.stageGroup === stageGroup);
}

function loadMetaByPageKey() {
  const sql = fs.readFileSync(FORM_META_SQL, 'utf8');
  const rows = parseInsertValues(sql, [
    'id',
    'formTplId',
    'formName',
    'fileCode',
    'tplVersion',
    'pageKey',
    'metaJson',
    'retentionYears',
    'footerRemark'
  ]);
  const map = new Map();
  rows.forEach(row => {
    if (row.pageKey && row.metaJson) {
      map.set(row.pageKey, JSON.parse(row.metaJson));
    }
  });
  return map;
}

function buildMergedAnchorMap(sheetData) {
  const map = new Map();
  for (const merged of sheetData.merged_cells || []) {
    map.set(`${merged.start_row + 1}:${merged.start_col}`, {
      startRow: merged.start_row + 1,
      endRow: merged.end_row + 1,
      startCol: merged.start_col,
      endCol: merged.end_col
    });
  }
  return map;
}

function getCellValue(sheetData, row, col) {
  const rowData = sheetData.data[row - 1] || [];
  const cell = rowData[col - 1];
  return cell && cell.value != null ? String(cell.value) : '';
}

function getAnchorRange(mergedMap, row, col) {
  return mergedMap.get(`${row}:${col}`) || {
    startRow: row,
    endRow: row,
    startCol: col,
    endCol: col
  };
}

function scanAnchors(sheetData, mergedMap) {
  const result = [];
  const maxRow = sheetData.max_row || sheetData.data.length;
  const maxCol = sheetData.max_col || Math.max(0, ...(sheetData.data || []).map(row => row.length));
  for (let row = 1; row <= maxRow; row++) {
    for (let col = 1; col <= maxCol; col++) {
      const key = `${row}:${col}`;
      const merged = mergedMap.get(key);
      if (merged) {
        const text = getCellValue(sheetData, row, col);
        result.push({ row, col, text, normalized: normalizeText(text), range: merged });
        col = merged.endCol;
        continue;
      }
      const text = getCellValue(sheetData, row, col);
      if (text) {
        result.push({ row, col, text, normalized: normalizeText(text), range: getAnchorRange(mergedMap, row, col) });
      }
    }
  }
  return result;
}

function findAnchorByTexts(anchors, candidates) {
  const normalizedCandidates = candidates
    .map(normalizeText)
    .filter(Boolean);
  if (!normalizedCandidates.length) {
    return null;
  }
  for (const candidate of normalizedCandidates) {
    const exact = anchors.find(anchor => anchor.normalized === candidate);
    if (exact) {
      return exact;
    }
  }
  for (const candidate of normalizedCandidates) {
    const fuzzy = anchors.find(anchor => anchor.normalized.includes(candidate) || candidate.includes(anchor.normalized));
    if (fuzzy) {
      return fuzzy;
    }
  }
  return null;
}

function findBottomValueCell(sheetData, matcher) {
  const maxRow = sheetData.max_row || sheetData.data.length;
  const maxCol = sheetData.max_col || Math.max(0, ...(sheetData.data || []).map(row => row.length));
  for (let row = maxRow; row >= 1; row--) {
    for (let col = 1; col <= maxCol; col++) {
      const value = getCellValue(sheetData, row, col);
      if (matcher(value)) {
        return { row, col };
      }
    }
  }
  return null;
}

function buildRowLabelMap(anchors, labels) {
  const map = new Map();
  labels.forEach(label => {
    const anchor = findAnchorByTexts(anchors, [label]);
    if (anchor) {
      if (!map.has(anchor.row)) {
        map.set(anchor.row, []);
      }
      map.get(anchor.row).push(anchor);
    }
  });
  for (const list of map.values()) {
    list.sort((a, b) => a.range.startCol - b.range.startCol);
  }
  return map;
}

function buildSectionMarkers(meta, anchors) {
  const markers = [];
  let lastRow = 0;
  for (const section of meta.sections || []) {
    const titleCandidates = [section.title, `${section.order}.${section.title}`, `${section.order}、${section.title}`, section.id];
    const anchor = anchors
      .filter(item => item.row > lastRow)
      .find(item => titleCandidates.map(normalizeText).some(candidate => candidate && (item.normalized === candidate || item.normalized.includes(candidate) || candidate.includes(item.normalized))));
    if (anchor) {
      markers.push({ row: anchor.row, title: section.title, anchor, sectionId: section.id });
      lastRow = anchor.row;
    }
  }
  return markers.sort((a, b) => a.row - b.row);
}

function getNextSectionRow(sectionMarkers, currentRow, fallback) {
  const next = sectionMarkers.find(marker => marker.row > currentRow);
  return next ? next.row : fallback;
}

function collectFieldRules(pageKey, formMeta, payload, descriptor) {
  const rules = [];
  const sheetData = payload.sheetData || { data: [], merged_cells: [], max_row: 0, max_col: 0 };
  const mergedMap = buildMergedAnchorMap(sheetData);
  const anchors = scanAnchors(sheetData, mergedMap);
  const sectionMarkers = buildSectionMarkers(formMeta, anchors);
  const headerLabels = [];
  const signoffFields = [];

  for (const section of formMeta.sections || []) {
    for (const field of section.fields || []) {
      if (field.type === 'signoff') {
        signoffFields.push(field);
      } else if (section.layout === 'grid') {
        headerLabels.push(field.label);
      }
    }
  }

  const rowLabelMap = buildRowLabelMap(anchors, headerLabels.concat(signoffFields.map(f => f.label)));

  for (const section of formMeta.sections || []) {
    const sectionMarker = sectionMarkers.find(marker => marker.sectionId === section.id);
    const sectionAnchor = sectionMarker ? sectionMarker.anchor : findAnchorByTexts(anchors, [section.title, `${section.order}.${section.title}`, `${section.order}、${section.title}`]);
    const sectionStartRow = sectionAnchor ? sectionAnchor.row : 1;
    const sectionNextRow = getNextSectionRow(sectionMarkers, sectionStartRow, (sheetData.max_row || 1) + 1);

    for (const field of section.fields || []) {
      if (field.type === 'signoff') {
        continue;
      }

      if (field.type === 'table' && field.table && Array.isArray(field.table.columns)) {
        const columnLabels = field.table.columns.map(col => col.label);
        let bestRow = null;
        let bestMatches = [];
        for (let row = sectionStartRow; row < sectionNextRow; row++) {
          const matches = [];
          for (let col = 1; col <= (sheetData.max_col || 0); col++) {
            const value = normalizeText(getCellValue(sheetData, row, col));
            const columnIndex = columnLabels.findIndex(label => normalizeText(label) === value);
            if (columnIndex >= 0) {
              matches.push({ row, col, index: columnIndex });
            }
          }
          if (matches.length > bestMatches.length) {
            bestMatches = matches;
            bestRow = row;
          }
        }
        if (bestRow && bestMatches.length >= Math.min(2, columnLabels.length)) {
          bestMatches.sort((a, b) => a.index - b.index);
          const startCol = bestMatches[0].col;
          const endCol = bestMatches[bestMatches.length - 1].col;
          const endRow = Math.max(bestRow + 1, sectionNextRow - 1);
          rules.push({
            field: field.key,
            type: 'table',
            target: rangeToA1(bestRow + 1, startCol, endRow, endCol),
            columns: field.table.columns.map(col => col.key),
            maxRows: Math.max(0, endRow - bestRow)
          });
        }
        continue;
      }

      const sectionAnchors = anchors.filter(anchor => anchor.row >= sectionStartRow && anchor.row < sectionNextRow);
      const labelAnchor = findAnchorByTexts(sectionAnchors, [field.label, field.placeholder]);
      if (!labelAnchor && !sectionAnchor) {
        continue;
      }

      if (section.layout === 'grid' && field.label && labelAnchor) {
        const rowAnchors = rowLabelMap.get(labelAnchor.row) || [];
        const currentIndex = rowAnchors.findIndex(anchor => anchor.col === labelAnchor.col);
        const nextAnchor = currentIndex >= 0 ? rowAnchors[currentIndex + 1] : null;
        const startCol = labelAnchor.range.endCol + 1;
        const endCol = nextAnchor ? nextAnchor.range.startCol - 1 : (sheetData.max_col || startCol);
        if (startCol <= endCol) {
          rules.push({
            field: field.key,
            type: field.type === 'date' ? 'date' : 'text',
            target: rangeToA1(labelAnchor.row, startCol, labelAnchor.row, endCol),
            ...(field.type === 'date' ? { format: 'yyyy-MM-dd' } : {})
          });
        }
        continue;
      }

      const baseAnchor = labelAnchor || sectionAnchor;
      const nextFieldAnchor = findNextFieldAnchorInSection(sectionAnchors, baseAnchor.row, field);
      let startRow = baseAnchor.row + 1;
      let endRow = nextFieldAnchor ? nextFieldAnchor.row - 1 : sectionNextRow - 1;
      if (endRow < startRow) {
        startRow = baseAnchor.row;
        endRow = baseAnchor.row;
      }
      const startCol = baseAnchor.range.startCol;
      const endCol = baseAnchor.range.endCol;
      rules.push({
        field: field.key,
        type: field.type === 'date' ? 'date' : 'text',
        target: rangeToA1(startRow, startCol, endRow, endCol),
        ...(field.type === 'date' ? { format: 'yyyy-MM-dd' } : {})
      });
    }
  }

  signoffFields.forEach(field => {
    const anchor = findAnchorByTexts(anchors, [field.label]);
    if (!anchor) {
      return;
    }
    const rowAnchors = rowLabelMap.get(anchor.row) || [];
    const currentIndex = rowAnchors.findIndex(item => item.col === anchor.col);
    const nextSignoff = currentIndex >= 0 ? rowAnchors[currentIndex + 1] : null;
    const nameStartCol = anchor.range.endCol + 1;
    const blockEndCol = nextSignoff ? nextSignoff.range.startCol - 1 : (sheetData.max_col || nameStartCol);
    if (nameStartCol > blockEndCol) {
      return;
    }
    const dateCol = blockEndCol;
    const nameEndCol = Math.max(nameStartCol, dateCol - 1);
    rules.push({ field: `${field.key}.name`, type: 'text', target: rangeToA1(anchor.row, nameStartCol, anchor.row, nameEndCol) });
    if (dateCol > nameEndCol || nameStartCol === blockEndCol) {
      rules.push({ field: `${field.key}.date`, type: 'date', target: rangeToA1(anchor.row, dateCol, anchor.row, dateCol), format: 'yyyy-MM-dd' });
    }
  });

  const fileCodeVersionCell = findBottomValueCell(sheetData, value => String(value || '').includes(descriptor.fileCode));
  if (fileCodeVersionCell) {
    rules.push({ field: 'footer.fileCodeVersion', type: 'text', target: rangeToA1(fileCodeVersionCell.row, fileCodeVersionCell.col, fileCodeVersionCell.row, fileCodeVersionCell.col) });
  }
  const retentionCell = findBottomValueCell(sheetData, value => /\d+年/.test(String(value || '')));
  if (retentionCell) {
    rules.push({ field: 'footer.retentionYears', type: 'text', target: rangeToA1(retentionCell.row, retentionCell.col, retentionCell.row, retentionCell.col) });
  }

  return dedupeRules(rules);
}

function findNextFieldAnchorInSection(sectionAnchors, currentRow, field) {
  const candidates = sectionAnchors.filter(anchor => anchor.row > currentRow);
  candidates.sort((a, b) => a.row - b.row || a.col - b.col);
  return candidates[0] || null;
}

function dedupeRules(rules) {
  const seen = new Set();
  return rules.filter(rule => {
    const key = `${rule.field}|${rule.target}`;
    if (seen.has(key)) {
      return false;
    }
    seen.add(key);
    return true;
  });
}

function writeJson(filePath, data) {
  fs.writeFileSync(filePath, JSON.stringify(data, null, 2), 'utf8');
}

function createFallbackPayload(entry, descriptor) {
  const rows = [
    [{ value: entry.content || entry.sheetName || descriptor.pageKey }, { value: null }, { value: null }, { value: null }],
    [{ value: '该标准页原始 HTML 未包含 sheetData，当前使用占位模板。' }, { value: null }, { value: null }, { value: null }],
    [{ value: '表单编号/版本：' }, { value: `${descriptor.fileCode}/${descriptor.tplVersion}` }, { value: '保存年限：' }, { value: '16年' }]
  ];
  return {
    entry,
    sheetName: entry.content || descriptor.pageKey,
    sheetData: {
      data: rows,
      merged_cells: [
        { range: 'A1:D1', start_row: 0, start_col: 1, end_row: 0, end_col: 4 },
        { range: 'A2:D2', start_row: 1, start_col: 1, end_row: 1, end_col: 4 }
      ],
      max_row: 3,
      max_col: 4
    }
  };
}

function processStageForms(stageForms, htmlSlice, metaByPageKey, manifest) {
  stageForms.forEach((form, index) => {
    const htmlFile = htmlSlice[index];
    if (!htmlFile) {
      throw new Error(`未找到 pageKey=${form.pageKey} 对应的 HTML 文件`);
    }
    let payload = extractPayload(path.join(PAGES_DIR, htmlFile));
    const descriptor = {
      pageKey: form.pageKey,
      template: `templates/${form.pageKey}.template.json`,
      binding: `bindings/${form.pageKey}.binding.json`,
      processorType: SPECIAL_PROCESSOR_TYPES[form.pageKey] || 'generic',
      fileCode: form.fileCode,
      tplVersion: form.tplVersion
    };
    if (!payload.sheetData || !payload.sheetData.max_row) {
      payload = createFallbackPayload(payload.entry || {}, descriptor);
    }
    writeJson(path.join(TEMPLATE_DIR, `${form.pageKey}.template.json`), payload);

    manifest.push(descriptor);

    if (!SPECIAL_BINDING_FILES.has(form.pageKey)) {
      const formMeta = metaByPageKey.get(form.pageKey);
      if (!formMeta) {
        throw new Error(`未找到 pageKey=${form.pageKey} 的 meta_json`);
      }
      const binding = {
        pageKey: form.pageKey,
        bindings: collectFieldRules(form.pageKey, formMeta, payload, descriptor)
      };
      writeJson(path.join(BINDING_DIR, `${form.pageKey}.binding.json`), binding);
    }
  });
}

function main() {
  ensureDir(TEMPLATE_DIR);
  ensureDir(BINDING_DIR);

  const stageOneForms = loadFormsByStage('第一阶段');
  const stageTwoForms = loadFormsByStage('第二阶段');
  const stageThreeForms = loadFormsByStage('第三阶段');
  const stageFourForms = loadFormsByStage('第四阶段');
  const metaByPageKey = loadMetaByPageKey();
  const htmlFiles = fs.readdirSync(PAGES_DIR)
    .filter(name => /^\d{3}_.*\.html$/.test(name))
    .sort((a, b) => Number(a.slice(0, 3)) - Number(b.slice(0, 3)));

  const firstStageHtmlFiles = htmlFiles.slice(0, stageOneForms.length);
  const secondStageHtmlFiles = htmlFiles.slice(
    stageOneForms.length,
    stageOneForms.length + stageTwoForms.length
  );
  const thirdStageHtmlFiles = htmlFiles.slice(
    stageOneForms.length + stageTwoForms.length,
    stageOneForms.length + stageTwoForms.length + stageThreeForms.length
  );
  const fourthStageHtmlFiles = htmlFiles.slice(
    stageOneForms.length + stageTwoForms.length + stageThreeForms.length,
    stageOneForms.length +
      stageTwoForms.length +
      stageThreeForms.length +
      stageFourForms.length
  );
  const manifest = [];

  processStageForms(stageOneForms, firstStageHtmlFiles, metaByPageKey, manifest);
  processStageForms(stageTwoForms, secondStageHtmlFiles, metaByPageKey, manifest);
  processStageForms(stageThreeForms, thirdStageHtmlFiles, metaByPageKey, manifest);
  processStageForms(stageFourForms, fourthStageHtmlFiles, metaByPageKey, manifest);

  writeJson(MANIFEST_PATH, manifest);
  console.log(
    `generated manifest: 第一阶段 ${stageOneForms.length} + 第二阶段 ${stageTwoForms.length} + 第三阶段 ${stageThreeForms.length} + 第四阶段 ${stageFourForms.length} = ${manifest.length}`
  );
}

if (require.main === module) {
  main();
}

module.exports = {
  extractPayload,
  loadMetaByPageKey,
  collectFieldRules,
  PAGES_DIR,
  TEMPLATE_DIR,
  BINDING_DIR,
  writeJson,
  createFallbackPayload,
  processStageForms,
  loadFormsByStage,
  SPECIAL_PROCESSOR_TYPES,
  SPECIAL_BINDING_FILES
};
