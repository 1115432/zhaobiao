const fs = require('fs');
const path = require('path');
const dir = path.join(__dirname, '../pages');
const nums = Array.from({ length: 24 }, (_, i) => String(49 + i).padStart(3, '0'));
const out = [];
for (const n of nums) {
  const files = fs.readdirSync(dir).filter((f) => f.startsWith(n + '_') && f.endsWith('.html'));
  if (!files.length) {
    out.push({ prefix: n, err: 'no file' });
    continue;
  }
  const txt = fs.readFileSync(path.join(dir, files[0]), 'utf8');
  const mr = txt.match(/"max_row"\s*:\s*(\d+)/);
  const mc = txt.match(/"max_col"\s*:\s*(\d+)/);
  if (!mr || !mc) {
    out.push({ file: files[0], err: 'no max_row/max_col' });
    continue;
  }
  out.push({ file: files[0], max_row: +mr[1], max_col: +mc[1] });
}
console.log(JSON.stringify(out, null, 2));
