const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');
const source = file => fs.readFileSync(path.join(__dirname, '..', file), 'utf8');
const app = source('app.js');
const merge = app.slice(app.indexOf('function mergeProgress('), app.indexOf('function syncRepaint('));

function reader(rows) {
  const calls = [], clicks = {};
  const ctx = {
    window: { SUPABASE_CFG: { url: 'https://test.invalid', anonKey: 'test' } },
    LS: { get: () => ({ user: { id: 'test-user' }, expires_at: Date.now() + 600000, access_token: 'sample' }) },
    document: { addEventListener() {}, querySelector: id => ({
      addEventListener: (_, fn) => { clicks[id] = fn; }, classList: { toggle() {} }
    }) },
    R: {}, progress: {}, deleted: {}, saveDeleted() {}, saveProgress() {}, syncRepaint() {},
    URLSearchParams, clearTimeout, setTimeout,
    fetch: async (url, options) => {
      calls.push({ url: new URL(url), method: options.method || 'GET', body: options.body });
      return { ok: true, json: async () => rows };
    },
  };
  vm.runInNewContext(merge + '\n' + source('sync.js'), ctx);
  return { ...ctx, calls, sync: clicks['#accSyncNow'] };
}
const row = { book_id: 'sách 1', chapter: 3, ratio: 0.5, updated_at: new Date(5000).toISOString(), read_chapters: [1] };

test('Giữ sách vừa đọc trên điện thoại và chỉ đẩy sách mới ở web', async () => {
  const state = reader([row]);
  state.progress.web = { i: 2, ratio: 0, updatedAt: 3000, read: [] };
  await state.sync();
  assert.equal(state.progress[row.book_id].i, 3);
  assert.deepEqual(state.calls.map(c => c.method), ['GET','POST']);
  assert.deepEqual(JSON.parse(state.calls[1].body).map(r => r.book_id), ['web']);
});
test('Chỉ xoá đúng sách, tài khoản và bản ghi không mới hơn thời điểm xoá', async () => {
  const state = reader([row]);
  state.deleted[row.book_id] = 6000;
  await state.sync();
  const del = state.calls[1];
  assert.equal(del.method, 'DELETE');
  assert.equal(del.url.searchParams.get('user_id'), 'eq.test-user');
  assert.equal(del.url.searchParams.get('book_id'), 'eq.' + row.book_id);
  assert.equal(del.url.searchParams.get('updated_at'), 'lte.' + new Date(6000).toISOString());
});
test('Giữ lần đọc sau khi xoá', async () => {
  const state = reader([row]);
  state.deleted[row.book_id] = 4000;
  await state.sync();
  assert.equal(state.progress[row.book_id].ratio, 0.5);
  assert.equal(state.calls.length, 1);
});
test('Không ghi khi phản hồi đọc bị lỗi', async () => {
  const state = reader(null);
  state.progress.web = { i: 1 };
  await state.sync();
  assert.deepEqual(state.calls.map(c => c.method), ['GET']);
});
