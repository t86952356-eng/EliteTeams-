#!/usr/bin/env node
/* Decompress parchment-mappings.db.zst using the mcmodding-mcp zstd util */
const { createZstdDecompressStream } = require('/home/z/my-project/tools/mcmodding-mcp/dist/utils/zstd-stream.js');
const fs = require('node:fs');
const path = require('node:path');

const DATA = '/home/z/my-project/.data/mcmodding-mcp';
const src = path.join(DATA, 'parchment-mappings.db.zst');
const dst = path.join(DATA, 'parchment-mappings.db');

const js = fs.createWriteStream(dst + '.tmp');
fs.createReadStream(src).pipe(createZstdDecompressStream()).pipe(js);
js.on('finish', () => {
  fs.renameSync(dst + '.tmp', dst);
  const s = fs.statSync(dst);
  console.log('OK, decompressed size:', Math.round(s.size / 1048576) + 'MB');
});
js.on('error', (e) => { console.error('FAIL', e.message); process.exit(1); });
