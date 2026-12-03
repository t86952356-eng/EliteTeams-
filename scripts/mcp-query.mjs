#!/usr/bin/env node
/**
 * Query helper for mcmodding-mcp (installed at /home/z/my-project/tools/mcmodding-mcp).
 * Usage:
 *   node mcp-query.mjs list
 *   node mcp-query.mjs call <toolName> '<json-args>'
 * Data dir is pinned to /home/z/my-project/.data/mcmodding-mcp so DBs persist.
 */
import { spawn } from 'node:child_process';

const SERVER = '/home/z/my-project/tools/mcmodding-mcp/dist/index.js';
const DATA_DIR = '/home/z/my-project/.data/mcmodding-mcp';

const [, , cmd, toolName, argsJson] = process.argv;

const child = spawn('node', [SERVER], {
  env: { ...process.env, MCMODDING_DATA_DIR: DATA_DIR },
  stdio: ['pipe', 'pipe', 'pipe'],
});

let buf = '';
const pending = new Map();
let nextId = 1;

child.stdout.on('data', (d) => {
  buf += d.toString();
  let idx;
  while ((idx = buf.indexOf('\n')) >= 0) {
    const line = buf.slice(0, idx).trim();
    buf = buf.slice(idx + 1);
    if (!line) continue;
    try {
      const msg = JSON.parse(line);
      if (msg.id && pending.has(msg.id)) {
        pending.get(msg.id)(msg);
        pending.delete(msg.id);
      }
    } catch { /* ignore non-JSON noise */ }
  }
});
child.stderr.on('data', (d) => process.stderr.write(d));

function rpc(method, params) {
  return new Promise((resolve, reject) => {
    const id = nextId++;
    pending.set(id, resolve);
    child.stdin.write(JSON.stringify({ jsonrpc: '2.0', id, method, params }) + '\n');
    setTimeout(() => reject(new Error(`timeout waiting for ${method}`)), 60000);
  });
}

async function main() {
  const init = await rpc('initialize', {
    protocolVersion: '2024-11-05',
    capabilities: {},
    clientInfo: { name: 'z-query-helper', version: '1.0.0' },
  });
  child.stdin.write(JSON.stringify({ jsonrpc: '2.0', method: 'notifications/initialized' }) + '\n');

  if (cmd === 'list' || !cmd) {
    const tools = await rpc('tools/list', {});
    console.log('SERVER:', JSON.stringify(init.result?.serverInfo || {}));
    console.log('TOOLS:');
    for (const t of tools.result?.tools || []) {
      console.log(` - ${t.name}: ${(t.description || '').split('\n')[0].slice(0, 100)}`);
    }
  } else if (cmd === 'call') {
    const args = argsJson ? JSON.parse(argsJson) : {};
    const res = await rpc('tools/call', { name: toolName, arguments: args });
    for (const c of res.result?.content || []) {
      console.log(c.type === 'text' ? c.text : JSON.stringify(c));
    }
  } else {
    console.error('unknown command. use: list | call <tool> <json>');
  }
  child.kill();
  process.exit(0);
}

main().catch((e) => { console.error('ERROR:', e.message); child.kill(); process.exit(1); });
