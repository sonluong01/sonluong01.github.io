/* ===================================================================
   Tủ sách — trình đọc sách/truyện (vanilla JS, no build)

   Nội dung nằm trên server, mỗi cuốn một thư mục, mỗi chương một file:
     books/library.json        — định nghĩa thư mục + danh sách sách
     books/<dir>/toc.json      — mục lục: tiêu đề + file của từng chương
     books/<dir>/<NNN>.html    — nội dung từng chương
   App chỉ lo: hiển thị, tải chương khi cần (có cache), và LƯU TIẾN ĐỘ ĐỌC.
   =================================================================== */

const CATALOG_URL = 'books/library.json';
const BOOKS_DIR   = 'books/';

/* ---------- IndexedDB: chỉ dùng làm cache chương đã tải ---------- */
const DB_NAME = 'reader', DB_VER = 1;
let dbPromise = null;
function openDB(){
  if (!dbPromise) dbPromise = new Promise((res, rej) => {
    const r = indexedDB.open(DB_NAME, DB_VER);
    r.onupgradeneeded = () => {
      const db = r.result;
      if (!db.objectStoreNames.contains('books'))    db.createObjectStore('books',    { keyPath: 'id' });
      if (!db.objectStoreNames.contains('chapters')) db.createObjectStore('chapters', { keyPath: 'key' });
    };
    r.onsuccess = () => res(r.result);
    r.onerror   = () => { dbPromise = null; rej(r.error); };
  });
  return dbPromise;
}
/* Chạy fn(store) trong một transaction, resolve khi transaction commit.
   Transaction được tạo *sau* khi db promise settled nên không bao giờ inactive giữa chừng. */
async function op(name, mode, fn){
  const db = await openDB();
  return new Promise((res, rej) => {
    const t = db.transaction(name, mode);
    const r = fn(t.objectStore(name));
    t.oncomplete = () => res(r ? r.result : undefined);
    t.onerror    = () => rej(t.error);
    t.onabort    = () => rej(t.error);
  });
}
const getCache  = id => op('books', 'readonly',  s => s.get(id));
const allCache  = ()  => op('books', 'readonly',  s => s.getAll());
const putCache  = m  => op('books', 'readwrite', s => s.put(m));
const getChapter = (bookId, i) => op('chapters', 'readonly', s => s.get(bookId + '::' + i));
const putChapter = (bookId, i, c) => op('chapters', 'readwrite',
  s => s.put({ key: bookId + '::' + i, bookId, i, title: c.title, html: c.html }));
async function dropCache(id){
  await op('books', 'readwrite', s => s.delete(id));
  await op('chapters', 'readwrite', st => {
    const cur = st.openCursor();
    cur.onsuccess = e => { const c = e.target.result;
      if (c){ if (c.value.bookId === id) c.delete(); c.continue(); } };
  });
}

/* ---------- localStorage: settings + tiến độ đọc ---------- */
const LS = {
  get(k, d){ try { const v = JSON.parse(localStorage.getItem(k)); return v == null ? d : v; } catch { return d; } },
  set(k, v){ try { localStorage.setItem(k, JSON.stringify(v)); } catch {} }
};
let settings = {theme:'dark',fontSize:21,font:'reader',spacing:156,mode:'scroll',ttsRate:100,ttsPitch:100,ttsTimer:0,...LS.get('reader-settings',{})};
// Bản cũ chỉ có một màu nền; giữ nó cho chế độ đang bật, chế độ kia dùng mặc định.
if ('paper' in settings) { settings[effTheme()==='dark'?'paperNight':'paperDay'] = settings.paper; delete settings.paper; }
const marks = LS.get('reader-marks',{});
/* progress[bookId] = { i, ratio, read: [chương đã đọc], resetAt, updatedAt } */
let progress = LS.get('reader-progress', {});
/* Bia mộ: deleted[bookId] = lúc xoá khỏi lịch sử. Chỉ để đồng bộ biết đây là
   "đã xoá" chứ không phải "chưa có" — thiếu nó thì lần kéo về sau sách xoá lại mọc lên. */
let deleted = LS.get('reader-progress-del', {});
const saveSettings = () => LS.set('reader-settings', settings);
const saveProgress = () => { LS.set('reader-progress', progress); window.cloud?.schedule(); };
const saveDeleted  = () => LS.set('reader-progress-del', deleted);
/* dọn bia mộ quá 90 ngày — server chắc chắn đã nhận lệnh xoá từ lâu */
(() => { const cut = Date.now() - 90 * 864e5, n = Object.keys(deleted).length;
  for (const id of Object.keys(deleted)) if (deleted[id] < cut) delete deleted[id];
  if (n !== Object.keys(deleted).length) saveDeleted(); })();

/* ---------- trộn tiến độ từ đám mây (sync.js gọi) ----------
   `read` lấy hợp của hai bên nên dấu ✓ không bao giờ mất; vị trí đang đọc theo
   bên có `updatedAt` mới hơn. Cuốn đang mở trong trình đọc chỉ nhận thêm ✓,
   không bị nhảy chỗ giữa chừng. `resetAt` ("Đọc lại từ đầu") xoá sạch phần ✓
   mà phía kia ghi *trước* lúc reset. */
function mergeProgress(remote){
  let changed = false, tombChanged = false;
  for (const id of Object.keys(remote)) {
    const r = remote[id], tomb = deleted[id] || 0;
    if (tomb) {
      if (tomb >= (r.updatedAt || 0)) continue;   // xoá ở máy này sau bản trên server → giữ nguyên xoá
      delete deleted[id]; tombChanged = true;     // máy kia đọc tiếp sau khi xoá → nhận lại
    }
    const l = progress[id];
    if (!l) {
      progress[id] = { i: r.i, ratio: r.ratio, read: r.read.slice(), resetAt: r.resetAt || 0, updatedAt: r.updatedAt };
      changed = true; continue;
    }
    const lReset = l.resetAt || 0, rReset = r.resetAt || 0;
    const lRead = rReset > (l.updatedAt || 0) ? [] : (l.read || []);
    const rRead = lReset > (r.updatedAt || 0) ? [] : r.read;
    const keepLocal = (l.updatedAt || 0) >= (r.updatedAt || 0) || R.id === id;
    const m = { i: keepLocal ? l.i : r.i, ratio: keepLocal ? l.ratio : r.ratio,
                read: [...new Set([...lRead, ...rRead])].sort((a, b) => a - b),
                resetAt: Math.max(lReset, rReset),
                updatedAt: Math.max(l.updatedAt || 0, r.updatedAt || 0) };
    if (JSON.stringify(m) !== JSON.stringify(l)) { progress[id] = m; changed = true; }
  }
  if (tombChanged) saveDeleted();
  if (changed) saveProgress();
  return changed;
}

/* Vẽ lại đúng màn hình đang đứng sau khi tiến độ đổi từ bên ngoài */
function syncRepaint(){
  if (currentView === 'library') renderLibrary();
  else if (currentView === 'detail') { const b = byId(D.id); if (b) renderDetail(b); }
  else if (currentView === 'reader') paintRead();
}

/* ---------- DOM helpers ---------- */
const $ = s => document.querySelector(s);
const el = (tag, cls, html) => { const n = document.createElement(tag); if (cls) n.className = cls; if (html != null) n.innerHTML = html; return n; };
const esc = s => (s || '').replace(/[&<>"']/g, c => ({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;' }[c]));
/* b\u1ecf d\u1ea5u \u0111\u1ec3 so kh\u1edbp: "ki\u1ebfm hi\u1ec7p" ~ "kiem hiep" */
const norm = s => (s || '').toLowerCase().normalize('NFD')
  .replace(/[\u0300-\u036f]/g, '').replace(/\u0111/g, 'd');
const slug = s => norm(s).replace(/[^a-z0-9]+/g, '-').replace(/^-+|-+$/g, '') || 'x';

/* ===================================================================
   Catalog: books/library.json
   { "items": [ {id,title,author,dir,rev},
                {type:"folder", id, title, items:[...]} ] }
   Làm phẳng thành danh sách có `parent` để render và định tuyến.
   =================================================================== */
let flat = [];            // [{id, title, folder, parent, dir?, author?, rev?}]
let catalogError = null;

function flatten(node, parent, out, seen, depth){
  for (const raw of (node.items || [])) {
    const isFolder = raw.type === 'folder' || Array.isArray(raw.items);
    if (!isFolder && !raw.dir) { console.warn('Bỏ qua mục thiếu "dir":', raw); continue; }
    let id = raw.id || slug(isFolder ? raw.title : raw.dir);
    while (seen.has(id)) id += '-2';        // id phải duy nhất: nó là khoá của tiến độ + URL
    seen.add(id);
    const item = { id, title: raw.title || id, folder: isFolder, parent: parent || null };
    out.push(item);
    if (isFolder) { if (depth < 8) flatten(raw, id, out, seen, depth + 1); }
    else { item.dir = raw.dir; item.author = raw.author || ''; item.rev = raw.rev || 1;
           item.desc = raw.desc || ''; }
  }
}

async function loadCatalog(){
  try {
    const r = await fetch(CATALOG_URL, { cache: 'no-cache' });
    if (!r.ok) throw new Error('HTTP ' + r.status);
    const json = await r.json();
    const out = []; flatten(json, null, out, new Set(), 0);
    flat = out; catalogError = null;
    if (json.title) { document.title = json.title; $('#libTitle').textContent = json.title; }
    pruneCache();
  } catch (e) {
    catalogError = e;
    // Offline / lỗi mạng: dựng tạm thư viện phẳng từ những sách đã mở trước đó
    if (!flat.length) {
      const cached = await allCache().catch(() => []);
      flat = cached.map(m => ({ id: m.id, title: m.title, author: m.author || '', folder: false, parent: null, rev: m.rev }));
    }
  }
}

/* Xoá cache của sách không còn trong catalog */
async function pruneCache(){
  const live = new Set(flat.filter(x => !x.folder).map(x => x.id));
  const cached = await allCache().catch(() => []);
  for (const m of cached) if (!live.has(m.id)) await dropCache(m.id).catch(() => {});
}

const byId       = id => flat.find(x => x.id === id);
const childrenOf = id => flat.filter(x => x.parent === (id || null));
function countBooks(id, depth = 0){
  if (depth > 8) return 0;
  let n = 0;
  for (const it of childrenOf(id)) n += it.folder ? countBooks(it.id, depth + 1) : 1;
  return n;
}
function pathOf(id){
  const path = []; let cur = id, guard = 0;
  while (cur && guard++ < 16){ const f = byId(cur); if (!f) break; path.unshift(f); cur = f.parent; }
  return path;
}

/* ---------- tải sách: toc.json + từng chương ----------
   `?v=rev` trên mọi URL nội dung: service worker đi cache-first, nên rev mới
   phải ra URL mới thì client mới thấy bản mới — khỏi phải bump CACHE. */

/* Trả về meta {id, rev, title, author, dir, nCh, toc:[{title,file}]}; chỉ tải
   toc.json — chương thì fetchChapter() lo từng cái khi cần.
   `rev` trong library.json đổi → dọn chương đã cache rồi tải lại mục lục. */
async function ensureBook(entry){
  const cached = await getCache(entry.id).catch(() => null);
  if (cached && cached.rev === entry.rev && cached.nCh) return cached;
  if (cached) await dropCache(entry.id).catch(() => {});   // rev đổi: chương cũ hết giá trị
  const r = await fetch(BOOKS_DIR + entry.dir + '/toc.json?v=' + entry.rev);
  if (!r.ok) throw new Error('Không tải được mục lục của ' + entry.dir + ' (HTTP ' + r.status + ')');
  const toc = (await r.json()).chapters || [];
  if (!toc.length) throw new Error('toc.json của ' + entry.dir + ' không có chương nào');
  const meta = { id: entry.id, rev: entry.rev, title: entry.title, author: entry.author,
                 dir: entry.dir, nCh: toc.length, toc };
  await putCache(meta);
  return meta;
}

/* Một chương: cache IndexedDB trước, thiếu mới ra mạng. */
async function fetchChapter(meta, i, refresh=false){
  const hit = await getChapter(meta.id, i).catch(() => null);
  if (hit && !refresh) return hit;
  const c = meta.toc[i];
  const r = await fetch(BOOKS_DIR + meta.dir + '/' + c.file + '?v=' + meta.rev, refresh?{cache:'reload'}:{});
  if (!r.ok) throw new Error('HTTP ' + r.status);
  const ch = { title: c.title, html: await r.text() };
  await putChapter(meta.id, i, ch).catch(() => {});
  return ch;
}

/* Tải nốt các chương còn thiếu trong nền, để cuốn đang đọc đọc được offline
   trọn vẹn như thời cả sách một file. Mỗi cuốn một lượt; đứt mạng thì thôi,
   lần mở sau tải tiếp. */
const prefetching = new Set();
async function prefetchBook(meta){
  if (prefetching.has(meta.id)) return;
  prefetching.add(meta.id);
  try {
    for (let i = 0; i < meta.nCh; i++) await fetchChapter(meta, i);
  } catch {}
  finally { prefetching.delete(meta.id); }
}

/* Nút tải về ở trang sách: tải trọn cuốn vào IndexedDB mà không cần mở trình đọc. */
const cachedChapters = id => op('chapters', 'readonly',
  s => s.count(IDBKeyRange.bound(id + '::', id + '::￿')));
const saving = new Map();                 // id → số chương đã tải trong lượt đang chạy
async function paintSave(meta){
  const b = $('#dSave');
  b.disabled = !meta;
  if (!meta) { b.innerHTML = symbol('save'); return; }
  const busy = saving.has(meta.id);
  const n = busy ? saving.get(meta.id) : await cachedChapters(meta.id).catch(() => 0);
  if (D.meta !== meta) return;
  const done = n >= meta.nCh;
  b.classList.toggle('busy', busy);
  b.innerHTML = busy ? Math.floor(n * 100 / meta.nCh) + '%' : symbol(done ? 'saved' : 'save');
  b.setAttribute('aria-pressed', done);
  b.title = done ? 'Đã tải về máy, đọc được khi không có mạng' : busy ? 'Đang tải…' : 'Tải về để đọc offline';
  b.setAttribute('aria-label', b.title);
}
async function saveBook(meta){
  if (saving.has(meta.id)) return;
  if ((await cachedChapters(meta.id).catch(() => 0)) >= meta.nCh) {
    toast('“' + meta.title + '” đã có trên máy, đọc được khi không có mạng.'); return;
  }
  navigator.storage?.persist?.().catch(() => {});   // xin trình duyệt đừng tự dọn khi máy đầy
  saving.set(meta.id, 0);
  try {
    for (let i = 0; i < meta.nCh; i++) {
      await fetchChapter(meta, i);
      saving.set(meta.id, i + 1);
      if (D.meta === meta) paintSave(meta);
    }
    toast('Đã tải xong “' + meta.title + '”.');
  } catch {
    toast('Mất mạng khi đang tải “' + meta.title + '”. Bấm lại để tải tiếp.');
  } finally {
    saving.delete(meta.id);
    if (D.meta === meta) paintSave(meta);
  }
}

/* ---------- theme + font ---------- */
function effTheme(){
  const t = document.documentElement.getAttribute('data-theme');
  return t || (window.matchMedia('(prefers-color-scheme:dark)').matches ? 'dark' : 'light');
}
function applyTheme(){
  if (settings.theme) document.documentElement.setAttribute('data-theme', settings.theme);
  else document.documentElement.removeAttribute('data-theme');
  const dark = effTheme() === 'dark';
  // Chốt lại chế độ cho trình duyệt: "only" chặn Samsung Internet / Chrome Android
  // tự đảo màu trang khi chế độ tối của máy ngược với chế độ người đọc chọn.
  const cs = $('#meta-cs'); if (cs) cs.setAttribute('content', dark ? 'only dark' : 'only light');
  const m = $('#meta-theme'); if (m) m.setAttribute('content', getComputedStyle(document.body).backgroundColor);
}
/* ---------- tiến độ ---------- */
const prog = id => progress[id] || null;
const readCount = id => (prog(id)?.read || []).length;
/* nCh chỉ biết sau lần mở đầu tiên (được cache lại) */
let nChCache = {};
/* ---------- thư viện ---------- */
let cwd = null;
let query = '';           // chuỗi tìm kiếm; '' = duyệt bình thường
let tab = 'history';

/* Tìm trên *toàn bộ* catalog, không phụ thuộc thư mục đang đứng.
   Khớp khi mọi từ khoá đều xuất hiện trong tên sách / tác giả / đường dẫn thư mục. */
function searchBooks(q){
  const toks = norm(q).split(/\s+/).filter(Boolean);
  if (!toks.length) return [];
  return flat.filter(x => !x.folder).filter(x => {
    const hay = norm(x.title + ' ' + (x.author || '') + ' ' + folderPath(x).join(' '));
    return toks.every(t => hay.includes(t));
  });
}
const folderPath = b => pathOf(b.parent).map(f => f.title);

/* Sách từng mở, mới đọc nhất lên đầu (bỏ cuốn đã biến khỏi catalog) */
function historyBooks(){
  return Object.keys(progress)
    .map(id => ({ b: byId(id), t: progress[id]?.updatedAt || 0 }))
    .filter(x => x.b && !x.b.folder)
    .sort((a, b) => b.t - a.t)
    .map(x => x.b);
}

async function renderLibrary(){
  const list = $('#bookList'); list.innerHTML = '';
  const empty = $('#libEmpty');
  const q = query.trim();
  $('#libTitle').textContent=({browse:'Khám phá',rank:'Xếp hạng'})[tab] || 'Tủ Sách';
  document.querySelectorAll('#dock button').forEach(b=>b.classList.toggle('on',b.dataset.tab===(tab==='marks'?'history':tab)));

  if (q) {                                   // tìm kiếm: phủ lên cả hai tab
    $('#tabs').hidden = true; $('#crumb').hidden = true;
    const hits = searchBooks(q);
    const note = $('#searchNote');
    note.hidden = !hits.length;
    note.textContent = hits.length + ' sách khớp “' + q + '”';
    for (const b of hits) list.appendChild(bookRow(b));
    empty.hidden = hits.length > 0;
    empty.innerHTML = 'Không tìm thấy sách nào khớp <b>' + esc(q) + '</b>.';
    return;
  }

  $('#searchNote').hidden = true;
  $('#tabs').hidden = !['history','marks'].includes(tab);
  document.querySelectorAll('#tabs button').forEach(b => b.classList.toggle('on', b.dataset.tab === tab));

  if (tab==='marks' || tab==='rank'){
    $('#crumb').hidden=true;
    if(tab==='marks'){
      for(const b of flat.filter(b=>!b.folder)) for(const i of marksFor(b.id)) list.appendChild(bookRow(b,i));
    }else{
      $('#searchNote').hidden=false;
      $('#searchNote').textContent='Theo số chương bạn đã đọc';
      for(const b of historyBooks().sort((a,b)=>readCount(b.id)-readCount(a.id))) list.appendChild(bookRow(b));
    }
    empty.hidden=!!list.children.length;
    empty.textContent=tab==='marks'?'Chưa có chương nào được đánh dấu.':'Mở Khám Phá để chọn sách.';
    return;
  }
  if (tab === 'history') {
    $('#crumb').hidden = true;
    const books = historyBooks();
    for (const b of books) list.appendChild(bookRow(b));
    empty.hidden = books.length > 0;
    empty.innerHTML = 'Chưa đọc cuốn nào.<br>Mở tab <b>Khám Phá</b> để chọn một cuốn.';
    return;
  }

  if (cwd && !flat.some(x => x.id === cwd && x.folder)) cwd = null;
  const kids = childrenOf(cwd);
  renderCrumb();
  for (const f of kids.filter(x => x.folder))  list.appendChild(folderRow(f));
  for (const b of kids.filter(x => !x.folder)) list.appendChild(bookRow(b));

  empty.hidden = kids.length > 0;
  empty.innerHTML = catalogError
    ? 'Không đọc được <b>books/library.json</b>. Kiểm tra file trên server rồi tải lại trang.'
    : (cwd ? 'Thư mục trống.' : 'Chưa có sách nào trong <b>books/library.json</b>.');
}

function setTab(t){
  tab=t;
  if(location.hash){location.hash='';return;}
  renderLibrary();
}

function openSearch(){
  $('#searchBar').hidden = false;
  $('#btnSearch').classList.add('on');
  const inp = $('#searchInput');
  inp.focus(); inp.select();
}
function closeSearch(){
  $('#searchBar').hidden = true;
  $('#btnSearch').classList.remove('on');
  $('#searchInput').value = '';
  const had = query; query = '';
  if (had) renderLibrary();          // đang xem kết quả → trả về thư mục cũ
}
function toggleSearch(){ $('#searchBar').hidden ? openSearch() : closeSearch(); }

function renderCrumb(){
  const crumb = $('#crumb');
  crumb.innerHTML = '';
  if (!cwd) { crumb.hidden = true; return; }
  crumb.hidden = false;
  const path = pathOf(cwd);
  const link = (label, id, here) => {
    const a = el('a', here ? 'here' : null, esc(label));
    if (!here) a.addEventListener('click', () => goFolder(id));
    return a;
  };
  crumb.appendChild(link('Tủ sách', null, false));
  path.forEach((f, i) => {
    crumb.appendChild(el('span', 'sep', '›'));
    crumb.appendChild(link(f.title, f.id, i === path.length - 1));
  });
}

/* Một hàng sách: bìa nhỏ • tên + tiến độ • nút ⋮ */
function bookRow(b,chapter){
  const row=el('div','row'), p=prog(b.id), n=nChCache[b.id];
  const subtitle=chapter!=null ? 'Đã đánh dấu • Chương '+(chapter+1)
    : query ? [b.author,...folderPath(b)].filter(Boolean).join(' • ')
    : tab==='rank' ? readCount(b.id)+' chương đã đọc'
    : p ? 'Đã đọc '+(p.i+1)+(n?'/'+n:'') : b.author;
  const href=chapter==null?'#/book/'+encodeURIComponent(b.id):'#/read/'+encodeURIComponent(b.id)+'/'+chapter;
  row.innerHTML=`<a class="book-link" href="${href}"><div class="thumb">${coverArt(b)}</div>
    <div class="rmain"><h3>${esc(b.title)}</h3><div class="rsub">${esc(subtitle)}</div></div></a>
    <button class="rmenu" aria-label="${chapter!=null?'Bỏ đánh dấu':'Tuỳ chọn'}">${chapter!=null?symbol('mark'):'⋮'}</button>`;
  row.querySelector('button').onclick=()=>chapter!=null?toggleMark(b.id,chapter):bookMenu(b);
  return row;
}

function folderRow(f){
  const row = el('button', 'row folder');
  row.type = 'button';
  row.innerHTML =
    `<div class="thumb">${symbol("folder")}</div>` +
    `<div class="rmain"><h3>${esc(f.title)}</h3>` +
      `<div class="rsub">${countBooks(f.id)} sách</div></div>` +
    `<span class="rchev">›</span>`;
  row.addEventListener('click', () => goFolder(f.id));
  return row;
}

/* Menu ⋮ của một cuốn */
function bookMenu(b){
  const has = !!prog(b.id);
  showMenu(b.title, [
    { label: has ? '▶ Đọc tiếp' : '▶ Đọc từ đầu',
      run: () => { location.hash = '#/read/' + encodeURIComponent(b.id); } },
    currentView !== 'detail' && { label: '📖 Trang sách',
      run: () => { location.hash = '#/book/' + encodeURIComponent(b.id); } },
    has && { label: '🗑 Xoá khỏi lịch sử đọc', danger: true, run: () => {
      delete progress[b.id];
      deleted[b.id] = Date.now(); saveDeleted();
      saveProgress();
      if (currentView === 'detail' && D.id === b.id) renderDetail(b); else renderLibrary();
      toast('Đã xoá lịch sử của “' + b.title + '”.');
    } }
  ].filter(Boolean));
}

/* Menu ⚙ của thư viện */
function settingsMenu(){ openSheet('options'); }

let menuItems = [];
function showMenu(title, items){
  menuItems = items;
  $('#menuTitle').textContent = title;
  const box = $('#menuList'); box.innerHTML = '';
  items.forEach((it, i) => {
    const btn = el('button', it.danger ? 'danger' : null, esc(it.label));
    btn.dataset.mi = i;
    box.appendChild(btn);
  });
  $('#menu').hidden = false;
  requestAnimationFrame(() => document.body.classList.add('menu-open'));
}
let menuHideTimer;
function closeMenu(){
  if (!document.body.classList.contains('menu-open')) return;
  document.body.classList.remove('menu-open');
  clearTimeout(menuHideTimer);
  menuHideTimer = setTimeout(() => { $('#menu').hidden = true; }, 220);
}

function goFolder(id){ location.hash = id ? '#/folder/' + encodeURIComponent(id) : ''; }

/* ===================================================================
   Trang sách — bìa, giới thiệu, mục lục. Chặng giữa thư viện và trình đọc:
   bấm một cuốn ở thư viện vào đây trước, rồi mới bấm "Đọc".
   Mục lục cần `nCh`/`toc` nên vẫn phải ensureBook() (tải + tách + cache).
   =================================================================== */
const D = { id: null, meta: null };
let detailToken = 0;
let dTab = 'intro';

async function openDetail(id){
  const entry = byId(id);
  if (!entry || entry.folder) { location.hash = ''; return; }
  const token = ++detailToken;
  showView('detail');
  D.id = id; D.meta = null; dTab = 'intro';
  renderDetail(entry);
  let meta;
  try { meta = await ensureBook(entry); }
  catch (e) {
    if (token !== detailToken) return;
    $('#dChapters').innerHTML =
      '<li class="d-note">Không tải được nội dung sách.<br><small>' + esc(String(e.message || e)) + '</small></li>';
    return;
  }
  if (token !== detailToken) return;       // đã rời trang / đổi sách trong lúc tải
  D.meta = meta; nChCache[id] = meta.nCh;
  renderDetail(entry);
}

function renderDetail(entry){
  const meta = D.meta, p = prog(entry.id);
  const n = meta ? meta.nCh : nChCache[entry.id];
  const done = (p?.read || []).length;
  const started = !!p && (p.i > 0 || (p.ratio || 0) > 0.01 || done > 0);
  const pct = n ? Math.min(100, Math.round((((p?.i || 0) + (p?.ratio || 0)) / n) * 100)) : 0;

  const cover = $('#dCover');
  cover.innerHTML=coverArt(entry);
  $('#dMark').setAttribute('aria-pressed',marksFor(entry.id).includes(p?.i||0));
  paintSave(meta);
  $('#dTitle').textContent = entry.title;
  const au = $('#dAuthor'); au.textContent = entry.author || ''; au.hidden = !entry.author;
  const path = folderPath(entry);
  const fo = $('#dFolder'); fo.textContent = path.join(' › ') || 'Tủ Sách'; fo.hidden=false;

  $('#dStats').innerHTML = [[n || '…', 'Chương'], [done, 'Đã đọc'], [pct + '%', 'Tiến độ']]
    .map(([v, l]) => `<div><b>${esc(String(v))}</b><span>${esc(l)}</span></div>`).join('');

  const label = !started ? 'Đọc sách' : 'Đọc tiếp';
  $('#dRead').textContent = label;
  $('#dReadBtn').textContent = 'Đọc';
  $('#dBotTitle').textContent = entry.title;
  $('#dBotSub').textContent = !started ? (n ? n + ' chương' : '')
    : (meta ? chapterLabel(meta.toc, Math.min(p.i, meta.nCh - 1)) : 'Đang đọc');

  $('#dIntro').innerHTML = entry.desc
    ? esc(entry.desc).split(/\n+/).filter(s => s.trim()).map(s => `<p>${s}</p>`).join('')
    : '<p class="d-note">Chưa có giới thiệu cho cuốn này.</p>';

  const ul = $('#dChapters');
  if (!meta) { ul.innerHTML = '<li class="d-note">Đang tải mục lục…</li>'; }
  else {
    const read = new Set(p?.read || []);
    ul.innerHTML = '';
    meta.toc.forEach((c, i) => {
      const li = el('li');
      const a = el('a', (read.has(i) ? 'read' : '') + (p && p.i === i ? ' cur' : ''),
                    esc(chapterLabel(meta.toc, i)));
      a.dataset.i = i;
      li.appendChild(a);
      if (read.has(i)) {
        const t = el('button', 'tick', '✓');
        t.dataset.tick = i;
        t.title = 'Bỏ dấu đã đọc (giữ để bỏ từ chương này tới cuối)';
        li.appendChild(t);
      }
      ul.appendChild(li);
    });
  }
  setDTab(dTab);
}

function setDTab(t){
  dTab = t;
  document.querySelectorAll('#dTabs button').forEach(b => b.classList.toggle('on', b.dataset.dtab === t));
  $('#dIntro').hidden    = t !== 'intro';
  $('#dChapters').hidden = t !== 'toc';
}

/* `i` bỏ trống = đọc tiếp từ chỗ đã lưu */
function startReading(i){
  if (!D.id) return;
  location.hash = '#/read/' + encodeURIComponent(D.id) + (typeof i === 'number' ? '/' + i : '');
}

/* ---------- trình đọc ---------- */
const R = { id: null, meta: null, i: 0 };
let currentView = 'library';
const prose = () => $('#prose');
const docMax = () => Math.max(1, document.documentElement.scrollHeight - window.innerHeight);
const scrollable = () => document.documentElement.scrollHeight - window.innerHeight > 40;
const chapterRatio = () => isPaged() ? pageIndex()/Math.max(1,lastPage()) : Math.min(1, Math.max(0, window.scrollY / docMax()));

function showView(v){
  if(currentView==='reader'){clearTimeout(saveTimer);saveNow();stopSpeech();stopAuto();clearTimeout(shortChTimer);}
  closeSheet(); hideHint(); resetEdge();
  document.querySelectorAll('.old-page').forEach(node=>node.remove());
  currentView = v;
  keepAwake(v === 'reader');
  applyFont();
  $('#view-library').hidden = v !== 'library';
  $('#view-detail').hidden  = v !== 'detail';
  $('#view-reader').hidden  = v !== 'reader';
  applyTheme();
  if (v !== 'detail') { detailToken++; D.id = null; D.meta = null; }
  if (v !== 'reader') {
    openToken++;
    if (cancelRestore) cancelRestore();   // nếu không, timer cuộn sẽ kéo cả trang thư viện
    R.id = null; R.meta = null;
    closeSheet();
    window.scrollTo(0, 0);
  }
}

/* `at` = chương muốn mở; bỏ trống thì đọc tiếp từ tiến độ đã lưu */
let openToken = 0, shortChTimer;
async function openBook(id, at){
  const entry = byId(id);
  if (!entry || entry.folder) { location.hash = ''; return; }
  const token = ++openToken;              // đổi sách liên tục: chỉ lần mở cuối cùng được thắng
  if (cancelRestore) cancelRestore();     // dừng timer cuộn của cuốn trước
  R.id = null; R.meta = null;             // tránh scroll handler ghi tiến độ của cuốn cũ
  showView('reader');
  window.scrollTo(0, 0);
  chapterIn(0);

  $('#chapterList').innerHTML = '';
  prose().innerHTML = '<p class="loading">Đang tải “' + esc(entry.title) + '”…</p>';
  let meta;
  try { meta = await ensureBook(entry); }
  catch (e) {
    if (token !== openToken) return;
    prose().innerHTML = '<p class="loading">Không tải được sách này.<br><small>' + esc(String(e.message || e)) + '</small></p>';
    return;
  }
  if (token !== openToken) return;
  R.id = id; R.meta = meta;
  nChCache[id] = meta.nCh;
  const p = prog(id) || {};
  const jump = typeof at === 'number';
  buildChapterList();
  await loadChapter(Math.max(0, Math.min(jump ? at : (p.i || 0), meta.nCh - 1)), jump ? 0 : (p.ratio || 0));
  if(token!==openToken) return;
  prefetchBook(meta);                     // chạy nền cho các chương còn lại
  if (!LS.get('reader-hint-seen',false)) { showHint(); LS.set('reader-hint-seen',true); }
}

/* "Chương 12: …" — thêm số chương nếu tiêu đề trong sách không có sẵn */
function chapterLabel(toc, i){
  const t = (toc[i]?.title || '').trim();
  if (/^(chuong|hoi|phan|quyen|tap|chapter|loi noi dau|mo dau)\b/.test(norm(t))) return t;
  return 'Chương ' + (i + 1) + (t ? ': ' + t : '');
}

/* Đẩy hai chương cùng lúc theo trục của chế độ đọc. */
const reduceMotion=()=>matchMedia('(prefers-reduced-motion:reduce)').matches;
function chapterIn(dir,old){
  const content=$('#content');
  content.getAnimations().forEach(a=>a.cancel());
  if(!dir || !old || reduceMotion()) return;
  const x=isPaged(),shift=x?'translateX':'translateY';
  const offset=x?content.offsetWidth:innerHeight;
  const motion={duration:320,easing:'cubic-bezier(.19,.72,.28,1)'};
  old.inert=true;
  old.removeAttribute('id');
  old.querySelectorAll('[id]').forEach(n=>n.removeAttribute('id'));
  document.body.appendChild(old);
  old.animate([{transform:'none'},{transform:shift+'('+(-dir*offset)+'px)'}],motion).onfinish=()=>old.remove();
  content.animate([{transform:shift+'('+(dir*offset)+'px)'},{transform:'none'}],motion);
}
let loadToken = 0;
async function loadChapter(i, ratio, dir, refresh=false){
  stopAuto(); stopSpeech(); clearTimeout(saveTimer);
  if (cancelRestore) cancelRestore();
  const meta = R.meta, token = ++loadToken;
  let ch = null;
  try { ch=await fetchChapter(meta,i,refresh); } catch {}
  // trong lúc chờ mạng người đọc có thể đã đổi chương / rời sách
  if (token !== loadToken || R.meta !== meta) return;
  if(!ch && (dir||refresh)){toast('Không tải được chương. Kiểm tra kết nối.');return;}
  let old;
  if(dir && !reduceMotion()){
    const c=$('#content'),rect=c.getBoundingClientRect();
    old=c.cloneNode(true);
    old.className='old-page';
    old.style.cssText='top:'+rect.top+'px;left:'+rect.left+'px;width:'+rect.width+'px';
    if(isPaged()) old.querySelector('#prose').style.transform='translateX(-'+$('#pages').scrollLeft+'px)';
  }
  R.i = i;
  resetEdge();
  prose().innerHTML = ch ? ch.html
    : '<p class="loading">Không tải được chương này.<br><small>Kiểm tra mạng rồi chọn lại chương trong mục lục.</small></p>';
  const label = chapterLabel(R.meta.toc, i);
  $('#rTitle').textContent = ch?.title || label;
  $('#prevCh').disabled = i <= 0;
  $('#nextCh').disabled = i >= R.meta.nCh - 1;
  highlightChapter();
  window.scrollTo(0, 0);
  chapterIn(dir,old);
  saveNow(ratio > 0 ? ratio : 0);
  restoreScroll(ratio);
  // Chương ngắn tới mức không cuộn được thì coi như đã đọc.
  // Đợi 600ms cho ảnh dàn xong, nếu không chương toàn ảnh sẽ bị đánh dấu oan.
  // Chương không tải được thì đừng đánh dấu — màn hình lỗi cũng "không cuộn được".
  clearTimeout(shortChTimer);
  if (ch) shortChTimer = setTimeout(() => { if (R.i === i && (isPaged()?lastPage()===0:!scrollable())) markRead(i); }, 600);
}

/* Đặt lại vị trí cuộn đã lưu cho tới khi trang (kể cả ảnh) ổn định.
   Nhả ngay khi người dùng cuộn để không giành quyền điều khiển. */
let cancelRestore = null;
function restoreScroll(ratio){
  if (cancelRestore) cancelRestore();
  let done = false;
  const timers = [];
  const apply = () => { if (!done) { positionAt(ratio); } };
  const stop = () => { done = true;
    timers.forEach(clearTimeout);
    window.removeEventListener('wheel', stop); window.removeEventListener('touchmove', stop);
    window.removeEventListener('keydown', stop); cancelRestore = null; };
  cancelRestore = stop;
  window.addEventListener('wheel', stop, { passive: true, once: true });
  window.addEventListener('touchmove', stop, { passive: true, once: true });
  window.addEventListener('keydown', stop, { once: true });
  apply();
  prose().querySelectorAll('img').forEach(im => {
    if (!im.complete) { im.addEventListener('load', apply, { once: true });
                        im.addEventListener('error', apply, { once: true }); }
  });
  [80, 250, 600, 1200, 2000].forEach(ms =>
    timers.push(setTimeout(() => { apply(); if (ms === 2000) stop(); }, ms)));
}

/* ---------- kéo quá mép để đổi chương ----------
   Ở cuối chương kéo tiếp → chương sau; ở đầu chương kéo xuống → chương trước. */
const OVER = 110;                 // px kéo thêm ở mép mới đổi chương
let edgeStart=false;
let ovr = 0, ovrDir = 0, touchY = null, wheelTimer, flipAt = 0;
const atTop    = () => window.scrollY <= 2;
const atBottom = () => docMax() - window.scrollY <= 2;
const canGo = dir => !!R.meta && (dir > 0 ? R.i < R.meta.nCh - 1 : R.i > 0);

function paintEdge(){
  const e = $('#edge');
  if(!reduceMotion()){
    const c=$('#content');
    c.style.translate=ovrDir?'0 '+(-ovrDir*Math.min(68,ovr*.42))+'px':'';
  }
  if (!ovrDir || ovr < 10) { e.hidden = true; return; }
  const ready = ovr >= OVER;
  e.hidden = false;
  e.className = 'edge ' + (ovrDir > 0 ? 'bottom' : 'top') + (ready ? ' ready' : '');
  e.style.opacity = Math.min(1, 0.4 + (ovr / OVER) * 0.6);
  e.textContent = (ready ? 'Thả ra để sang chương ' : 'Kéo tiếp để sang chương ')
                + (ovrDir > 0 ? 'sau' : 'trước');
}
function resetEdge(){ ovr = 0; ovrDir = 0; paintEdge(); }

/* dy > 0: nội dung chạy lên (đọc tiếp) */
function edgeDrag(dy){
  if (isPaged() || !dy || document.body.classList.contains('sheet-open')) return;
  if (Date.now() - flipAt < 700) return;                 // vừa đổi chương xong, bỏ qua đà
  const dir = dy > 0 ? 1 : -1;
  if (!(dir > 0 ? atBottom() : atTop()) || !canGo(dir)) { if (ovrDir) resetEdge(); return; }
  if (ovrDir !== dir) { ovr = 0; ovrDir = dir; }
  ovr += Math.abs(dy);
  paintEdge();
}
function edgeRelease(){
  const dir = ovrDir, hit = ovr >= OVER;
  resetEdge();
  // lùi bằng kéo quá mép = đang đọc ngược → vào cuối chương trước, không phải đầu
  if (dir && hit) { flipAt = Date.now(); gotoChapter(R.i + dir, dir < 0); }
}

/* `atEnd`: mở thẳng cuối chương (chỉ ngả kéo lùi quá mép dùng);
   nút ‹ ›, phím mũi tên và mục lục vẫn vào đầu chương. */
function gotoChapter(i, atEnd){
  if (!R.meta || i < 0 || i >= R.meta.nCh) return;
  if (i > R.i && chapterRatio() > 0.5) markRead(R.i);   // đi tiếp = coi như đã đọc xong
  loadChapter(i, atEnd ? 1 : 0, Math.sign(i - R.i));
}

function buildChapterList(){
  const ul = $('#chapterList'); ul.innerHTML = '';
  R.meta.toc.forEach((c, i) => {
    const li = el('li');
    const a = el('a', null, esc(c.title || ('Chương ' + (i + 1))));
    a.dataset.i = i;
    a.addEventListener('click', () => { gotoChapter(i); closeSheet(); });
    li.appendChild(a); ul.appendChild(li);
  });
  paintRead();
}
function paintRead(){
  const read = new Set(prog(R.id)?.read || []);
  document.querySelectorAll('#chapterList a').forEach(a =>
    a.classList.toggle('read', read.has(+a.dataset.i)));
}
function highlightChapter(){
  document.querySelectorAll('#chapterList a').forEach(a =>
    a.classList.toggle('active', +a.dataset.i === R.i));
  const act = document.querySelector('#chapterList a.active');
  if (act && document.body.classList.contains('sheet-open')) act.scrollIntoView({ block: 'nearest' });
}
function updateProgress(){
  if(!R.meta) return;
  $('#rPct').textContent = Math.round(chapterRatio()*100)+'%';
  if(isPaged()) $('#pageNumber').textContent=(pageIndex()+1)+' / '+(lastPage()+1);
  if (!prose().querySelector('.loading') && chapterRatio() >= 0.9) markRead(R.i);             // cuộn gần hết chương = đã đọc
}

/* ---------- lưu tiến độ ---------- */
let saveTimer;
function saveNow(ratioOverride){
  if (!R.id || prose().querySelector('.loading')) return;
  const ratio = (typeof ratioOverride === 'number') ? ratioOverride : chapterRatio();
  const p = progress[R.id] || {};
  progress[R.id] = { i: R.i, ratio, read: p.read || [], resetAt: p.resetAt || 0, updatedAt: Date.now() };
  if (deleted[R.id]) { delete deleted[R.id]; saveDeleted(); }   // đọc lại rồi thì thôi xoá
  saveProgress();
}
function scheduleSave(){ clearTimeout(saveTimer); saveTimer = setTimeout(saveNow, 400); }

function markRead(i){
  if (!R.id || typeof i !== 'number') return;
  const p = progress[R.id] || (progress[R.id] = { i: R.i, ratio: 0, read: [], resetAt: 0, updatedAt: Date.now() });
  if (!p.read) p.read = [];
  if (p.read.includes(i)) return;
  p.read.push(i); p.read.sort((a, b) => a - b);
  p.updatedAt = Date.now();
  saveProgress();
  paintRead();
}

/* Bỏ ✓ của các chương `drop`. `read` trộn theo phép hợp nên chỉ xoá thôi thì lần đồng bộ
   sau ✓ lại về; đặt `resetAt` = bây giờ để mergeProgress bỏ phần ✓ cũ của phía kia, còn
   các ✓ giữ lại đi kèm bản này. */
function unmarkRead(id, drop){
  const p = progress[id]; if (!p) return;
  const now = Date.now();
  p.read = (p.read || []).filter(i => !drop.includes(i));
  p.resetAt = now; p.updatedAt = now;
  saveProgress();
  if (R.id === id) paintRead();
}

function unmarkFrom(i){
  const drop = (prog(D.id)?.read || []).filter(c => c >= i);
  if (!drop.length || !confirm(`Bỏ dấu ✓ của ${drop.length} chương, từ “${chapterLabel(D.meta.toc, i)}” tới cuối sách?`)) return;
  unmarkRead(D.id, drop);
  syncRepaint();
}

/* ---------- xoá lịch sử đọc ----------
   Chỉ đụng tới `reader-progress`. Nội dung sách đã tải (IndexedDB) giữ nguyên
   để vẫn đọc được offline. */
function clearAllProgress(){
  const n = Object.keys(progress).length;
  if (!n) { toast('Chưa có lịch sử đọc nào.'); return; }
  if (!confirm(`Xoá lịch sử đọc của ${n} cuốn?\n\n`
    + 'Vị trí đang đọc và các chương đã đánh dấu ✓ sẽ mất. '
    + 'Sách đã tải về vẫn còn, chỉ là đọc lại từ đầu.')) return;
  const now = Date.now();
  for (const id of Object.keys(progress)) deleted[id] = now;
  saveDeleted();
  progress = {}; saveProgress();
  renderLibrary();
  toast('Đã xoá lịch sử đọc.');
}

/* Xoá tiến độ của riêng cuốn đang mở rồi nhảy về chương đầu */
function resetCurrentBook(){
  if (!R.id || !R.meta) return;
  if (!confirm('Đọc lại “' + R.meta.title + '” từ đầu?\n\n'
    + 'Vị trí đang đọc và các chương đã đánh dấu ✓ của cuốn này sẽ bị xoá.')) return;
  // `resetAt` để máy khác biết đây là "đọc lại", chứ không phải mất dấu ✓ do lỗi
  progress[R.id] = { i: 0, ratio: 0, read: [], resetAt: Date.now(), updatedAt: Date.now() };
  saveProgress();
  paintRead(); closeSheet();
  loadChapter(0, 0);
  toast('Đã xoá lịch sử đọc của cuốn này.');
}

/* ---------- bottom sheet ---------- */
function toggleSheet(){ document.body.classList.contains('sheet-open') ? closeSheet() : openSheet(); }

/* Pill nổi ở đáy màn hình: gợi ý mục lục lúc mở sách, và thông báo ngắn ở thư viện */
let hintTimer;
function showHint(msg, ms){
  const h = $('#hint');
  h.textContent = msg || 'Chạm giữa trang để mở bảng điều khiển';
  h.hidden = false; h.classList.remove('hide');
  clearTimeout(hintTimer); hintTimer = setTimeout(hideHint, ms || 3500);
}
function hideHint(){ $('#hint').classList.add('hide'); }
const toast = m => showHint(m, 2600);

/* ---------- events ---------- */
function wire(){
  $('#prevCh').addEventListener('click', () => gotoChapter(R.i - 1));
  $('#nextCh').addEventListener('click', () => gotoChapter(R.i + 1));

  wireUI();

  /* thư viện: tab, tìm kiếm, cài đặt, menu ⋮ */
  $('#tabs').addEventListener('click', e => {
    const b = e.target.closest('button'); if (b) setTab(b.dataset.tab);
  });
  $('#btnSearch').addEventListener('click', toggleSearch);
  $('#searchClose').addEventListener('click', closeSearch);
  $('#btnSettings').addEventListener('click', settingsMenu);
  $('#menu').addEventListener('click', e => {
    const b = e.target.closest('#menuList button');
    if (b) { const it = menuItems[+b.dataset.mi]; closeMenu(); if (it) it.run(); return; }
    if (e.target.closest('.menu-bg') || e.target.closest('#menuCancel')) closeMenu();
  });
  $('#searchInput').addEventListener('input', e => { query = e.target.value; renderLibrary(); });
  $('#searchInput').addEventListener('keydown', e => {
    if (e.key === 'Escape') { closeSearch(); $('#btnSearch').focus(); }
  });

  /* trang sách */
  $('#dBack').addEventListener('click', () => { location.hash = libHash; });
  $('#dRead').addEventListener('click', () => startReading());
  $('#dReadBtn').addEventListener('click', () => startReading());
  $('#dMenu').addEventListener('click', () => { const b = byId(D.id); if (b) bookMenu(b); });
  $('#dSave').addEventListener('click', () => { if (D.meta) saveBook(D.meta); });
  $('#dTabs').addEventListener('click', e => {
    const b = e.target.closest('button'); if (b) setDTab(b.dataset.dtab);
  });
  // chạm ✓ = bỏ ✓ chương đó; giữ ✓ = bỏ từ chương đó tới cuối sách
  let hold, held = false;
  $('#dChapters').addEventListener('pointerdown', e => {
    const t = e.target.closest('button[data-tick]'); if (!t) return;
    held = false;
    hold = setTimeout(() => { held = true; unmarkFrom(+t.dataset.tick); }, 550);
  });
  ['pointerup', 'pointercancel'].forEach(ev => $('#dChapters').addEventListener(ev, () => clearTimeout(hold)));
  $('#dChapters').addEventListener('contextmenu', e => { if (e.target.closest('button[data-tick]')) e.preventDefault(); });
  $('#dChapters').addEventListener('click', e => {
    const t = e.target.closest('button[data-tick]');
    if (t) {
      if (!held) { unmarkRead(D.id, [+t.dataset.tick]); syncRepaint(); }
      held = false; return;
    }
    const a = e.target.closest('a[data-i]'); if (a) startReading(+a.dataset.i);
  });

  /* từ trình đọc quay ra: về trang sách chứ không nhảy thẳng ra thư viện */
  $('#rBack').addEventListener('click', () => {
    const id = R.id; closeSheet();
    location.hash = id ? '#/book/' + encodeURIComponent(id) : libHash;
  });


  /* kéo quá mép để đổi chương */
  window.addEventListener('touchstart', e => {
    edgeStart={top:atTop(),bottom:atBottom()};
    touchY = e.touches.length === 1 ? e.touches[0].clientY : null;
  }, { passive: true });
  window.addEventListener('touchmove', e => {
    if (currentView !== 'reader' || touchY == null) return;
    const y = e.touches[0].clientY;
    if(touchY>y ? edgeStart.bottom : edgeStart.top) edgeDrag(touchY - y);                       // vuốt ngón lên = đọc tiếp
    touchY = y;
  }, { passive: true });
  window.addEventListener('touchend', () => { touchY = null; if (currentView === 'reader') edgeRelease(); });
  window.addEventListener('touchcancel', () => { touchY = null; resetEdge(); });
  window.addEventListener('wheel', e => {
    if (currentView !== 'reader') return;
    edgeDrag(e.deltaY * 0.6);                   // chuột/trackpad: nhân nhỏ lại cho khỏi nhạy quá
    if (ovr >= OVER) { edgeRelease(); return; } // lăn chuột không có lúc "thả", đủ ngưỡng là đi
    clearTimeout(wheelTimer); wheelTimer = setTimeout(resetEdge, 600);
  }, { passive: true });

  // chạm vào trang để mở bottom sheet (chỉ trong trình đọc)
  document.addEventListener('click', e => {
    if (currentView !== 'reader') return;
    // cú bấm "Đọc" ở trang sách không được biến thành cú chạm mở mục lục
    if (e.target.closest('#view-detail')) return;
    if (e.target.closest('#sheet') || e.target.closest('#rtop') ||
        e.target.closest('a') || e.target.closest('.chapnav')) return;
    if (e.target.closest('#overlay')) { closeSheet(); return; }
    const sel = window.getSelection && window.getSelection();
    if (sel && String(sel).length) return;
    if(isPaged() && !document.body.classList.contains('sheet-open')){
      const rect=$('#pages').getBoundingClientRect(),x=(e.clientX-rect.left)/rect.width;
      if(x<.27 || x>.73) return stepPage(x<.27?-1:1);
    }
    toggleSheet();
  });

  document.addEventListener('keydown', e => {
    if(document.body.classList.contains('sheet-open')){
      if(e.key==='Escape') closeSheet();
      return;
    }
    if (e.target.matches && e.target.matches('input,textarea,select')) return;
    if (e.key==='Enter' && e.target.closest('button,a')) return;
    if (!$('#menu').hidden) { if (e.key === 'Escape') closeMenu(); return; }
    if (!$('#acc').hidden) return;          // modal tài khoản tự lo phím của nó (sync.js)
    if (currentView === 'library') {
      if (e.key === 'Escape') {
        if (!$('#searchBar').hidden) closeSearch();
        else if (cwd) goFolder(byId(cwd)?.parent || null);
      }
      else if (e.key === '/' && $('#searchBar').hidden) { e.preventDefault(); openSearch(); }
      return;
    }
    if (currentView === 'detail') {
      if (e.key === 'Escape') location.hash = libHash;
      else if (e.key === 'Enter') startReading();
      return;
    }
    if (e.key === 'Escape') closeSheet();
    else if (e.key === 'ArrowRight') isPaged()?stepPage(1):gotoChapter(R.i + 1);
    else if (e.key === 'ArrowLeft') isPaged()?stepPage(-1):gotoChapter(R.i - 1);
  });

  let raf = false;
  window.addEventListener('scroll', () => {
    if (currentView !== 'reader') return;
    if (!raf) { raf = true; requestAnimationFrame(() => { raf = false; updateProgress(); scheduleSave(); }); }
  }, { passive: true });

  window.addEventListener('pagehide', () => saveNow());
  document.addEventListener('visibilitychange', () => { if (document.hidden) saveNow(); });
  window.matchMedia('(prefers-color-scheme:dark)').addEventListener('change', applyTheme);
  window.addEventListener('hashchange', route);
}

/* ---------- routing ----------
   #/book/<id> → trang sách | #/read/<id>[/<chương>] → trình đọc
   #/folder/<id> → thư mục | '' → gốc
   Mở app luôn vào thư viện; muốn đọc tiếp thì bấm vào sách ở tab Lịch sử. */
let libHash = '';                         // hash của thư viện lúc rời đi, để nút ‹ quay lại đúng chỗ
function route(){
  const r = location.hash.match(/^#\/read\/([^/]+)(?:\/(\d+))?$/);
  if (r) {
    const id = decodeURIComponent(r[1]);
    openBook(id, r[2] == null ? undefined : +r[2]);
    // số chương chỉ là lệnh "mở tại đây"; bỏ khỏi URL để reload sau này theo tiến độ đã lưu
    if (r[2] != null) history.replaceState(null, '', '#/read/' + encodeURIComponent(id));
    return;
  }

  const b = location.hash.match(/^#\/book\/(.+)$/);
  if (b) { openDetail(decodeURIComponent(b[1])); return; }

  const f = location.hash.match(/^#\/folder\/(.+)$/);
  cwd = f ? decodeURIComponent(f[1]) : null;
  if (f) tab = 'browse';                  // vào thư mục thì phải đang ở tab Tủ sách
  libHash = location.hash;
  showView('library'); renderLibrary();
}

/* ---------- init ---------- */
(async function init(){
  applyTheme(); applyFont(); wire();
  tab = Object.keys(progress).length ? 'history' : 'browse';
  const cached = await allCache().catch(() => []);
  for (const m of cached) nChCache[m.id] = m.nCh;       // để thẻ sách hiện "đã đọc x/y" ngay
  await loadCatalog();
  route();
  window.cloud?.start();                                // kéo tiến độ từ đám mây nếu đã đăng nhập
  if ('serviceWorker' in navigator) navigator.serviceWorker.register('sw.js').catch(() => {});
})();
