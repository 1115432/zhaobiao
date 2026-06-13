/**
 * 第五阶段试点：089 批量生产、090 过程能力研究、092 B-5（生成模板/绑定并追加 manifest）
 */
const fs = require('fs');
const path = require('path');
const lib = require('./extract-apqp-sheet.js');

const PAGES = path.join(__dirname, '..', 'pages');
const MANIFEST = path.join(
  __dirname,
  '..',
  '..',
  'emc-server',
  'emc-formula-server',
  'src',
  'main',
  'resources',
  'apqp-sheet',
  'manifest.json'
);

function readPayload(htmlName) {
  return lib.extractPayload(path.join(PAGES, htmlName));
}

function emptySheetTemplateFromPayload(payload, pageKey, fileCode, tplVersion) {
  const entry = payload.entry || {};
  return {
    entry,
    sheetName: payload.sheetName || null,
    sheetData: {
      data: [],
      merged_cells: [],
      max_row: 0,
      max_col: 0
    }
  };
}

function main() {
  const metaByPageKey = lib.loadMetaByPageKey();

  const massPayload = readPayload('089_批量生产.html');
  const massTpl = emptySheetTemplateFromPayload(massPayload, 'mass_production', 'ZL-CX-06B-70', '01');
  lib.writeJson(
    path.join(lib.TEMPLATE_DIR, 'mass_production.template.json'),
    massTpl
  );
  lib.writeJson(path.join(lib.BINDING_DIR, 'mass_production.binding.json'), {
    pageKey: 'mass_production',
    bindings: []
  });

  const pcrPayload = readPayload('090_过程能力研究报告.html');
  const pcrTpl = emptySheetTemplateFromPayload(pcrPayload, 'process_capability_report', 'ZL-CX-06B-71', '01');
  lib.writeJson(
    path.join(lib.TEMPLATE_DIR, 'process_capability_report.template.json'),
    pcrTpl
  );
  lib.writeJson(path.join(lib.BINDING_DIR, 'process_capability_report.binding.json'), {
    pageKey: 'process_capability_report',
    bindings: []
  });

  const b5Payload = readPayload('092_B-5 反馈、评估和纠正措施.html');
  lib.writeJson(
    path.join(lib.TEMPLATE_DIR, 'feedback_assessment_corrective.template.json'),
    b5Payload
  );
  const b5Rules = lib.collectFieldRules(
    'feedback_assessment_corrective',
    metaByPageKey.get('feedback_assessment_corrective'),
    b5Payload,
    { pageKey: 'feedback_assessment_corrective', fileCode: 'ZL-CX-06B-41', tplVersion: '01' }
  );
  process.stderr.write(`feedback_assessment_corrective bindings: ${b5Rules.length}\n`);
  lib.writeJson(path.join(lib.BINDING_DIR, 'feedback_assessment_corrective.binding.json'), {
    pageKey: 'feedback_assessment_corrective',
    bindings: b5Rules
  });

  const manifest = JSON.parse(fs.readFileSync(MANIFEST, 'utf8'));
  const tail = [
    {
      pageKey: 'mass_production',
      template: 'templates/mass_production.template.json',
      binding: 'bindings/mass_production.binding.json',
      processorType: 'generic',
      fileCode: 'ZL-CX-06B-70',
      tplVersion: '01'
    },
    {
      pageKey: 'process_capability_report',
      template: 'templates/process_capability_report.template.json',
      binding: 'bindings/process_capability_report.binding.json',
      processorType: 'generic',
      fileCode: 'ZL-CX-06B-71',
      tplVersion: '01'
    },
    {
      pageKey: 'feedback_assessment_corrective',
      template: 'templates/feedback_assessment_corrective.template.json',
      binding: 'bindings/feedback_assessment_corrective.binding.json',
      processorType: 'generic',
      fileCode: 'ZL-CX-06B-41',
      tplVersion: '01'
    }
  ];
  const keys = new Set(manifest.map((m) => m.pageKey));
  for (const d of tail) {
    if (!keys.has(d.pageKey)) {
      manifest.push(d);
      keys.add(d.pageKey);
    }
  }
  lib.writeJson(MANIFEST, manifest);
  process.stderr.write(`manifest length ${manifest.length}\n`);
}

main();
