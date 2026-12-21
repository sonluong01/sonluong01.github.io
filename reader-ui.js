'use strict';

// Các biểu tượng nét đơn dùng chung cho thanh điều hướng và bảng đọc.
const symbols = {
  search:'M17 17l5 5 M18 10a8 8 0 1 1-16 0a8 8 0 0 1 16 0',
  gear:'M9 4l1-2h4l1 2 2 1 2-.3 2 3.5-1.5 2v3.6l1.5 2-2 3.5-2-.3-2 1-1 2h-4l-1-2-2-1-2 .3-2-3.5 1.5-2v-3.6L3 8.2l2-3.5L7 5z M16 12a4 4 0 1 1-8 0a4 4 0 1 1 8 0',
  shelf:'M4 19v-8h3v8z M11 19V4h3v15z M18 19v-5h3v5z',
  compass:'M22 12a10 10 0 1 1-20 0a10 10 0 0 1 20 0 M16 8l-2.5 5.5L8 16l2.5-5.5z',
  star:'M12 2l3 6.5 7 .9-5.2 5 1.3 7-6.1-3.6-6.1 3.6 1.3-7-5.2-5 7-.9z',
  user:'M22 12a10 10 0 1 1-20 0a10 10 0 0 1 20 0 M15 9a3 3 0 1 1-6 0a3 3 0 0 1 6 0 M5 19q7-9 14 0',
  list:'M3 5h15M3 10h15M3 15h9M16 14v7l6-3.5z',
  auto:'M2 12l3-3V5h4l3-3 3 3h4v4l3 3-3 3v4h-4l-3 3-3-3H5v-4z M9 16l3-8 3 8M10 14h4',
  mark:'M5 3h14v18l-7-4-7 4z',
  audio:'M3 16v-5a9 9 0 0 1 18 0v5M3 13h4v7H5a2 2 0 0 1-2-2zM21 13h-4v7h2a2 2 0 0 0 2-2z',
  refresh:'M20 11a8 8 0 1 0-1.5 6M20 5v6h-6',
  moon:'M20 15A9 9 0 0 1 9 3a9.5 9.5 0 1 0 11 12z',
  book:'M5 3h14v18H5z M9 3v9l3-2 3 2V3',
  reset:'M4 6v5h5 M4 11a8 8 0 1 1 2 7 M12 8v5l3 2',
  down:'M6 9l6 6 6-6',
  folder:'M2 6a2 2 0 0 1 2-2h5l3 3h8a2 2 0 0 1 2 2v10H2z',
  save:'M12 3v12 M7 10l5 5 5-5 M4 20h16',
  saved:'M4 20h16 M6 10l4 4 8-9',
};
function symbol(name){
  return `<svg aria-hidden="true" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-linejoin="round" stroke-linecap="round" stroke-width="1.9"><path d="${symbols[name]}"/></svg>`;
}

function coverArt(book){
  let seed = 0n;
  for (const c of book.id) seed = BigInt.asIntN(64, seed*31n + BigInt(c.charCodeAt(0)));
  if (seed < 0) seed = -seed;
  const hue = Number(seed%360n);
  let state = Number(seed%2147483647n) || 1;
  const random = () => (state = state * 16807 % 2147483647) / 2147483647;
  let paths = '';
  for(let j=0;j<3;j++){
    let d='M0 140';
    for(let i=0;i<=8;i++) d+='L'+i*12.5+' '+Math.round(140*(.21+j*.13+random()*.24));
    paths+='<path d="'+d+'L100 140Z" fill="#10151c" opacity=".52"/>';
  }
  return `<svg viewBox="0 0 100 140" aria-hidden="true" style="background:linear-gradient(135deg,hsl(${hue} 45% 18%),hsl(${hue+34} 50% 56%))"><circle cx="${25+random()*50}" cy="36" r="14" fill="#ffdfa5"/>${paths}</svg><span>${esc(book.title)}</span>`;
}
function marksFor(id){ return marks[id] || []; }
function toggleMark(id,i){
  const set = new Set(marksFor(id));
  if(set.has(i)) set.delete(i); else set.add(i);
  marks[id]=[...set].sort((a,b)=>a-b);
  LS.set('reader-marks',marks);
  if(currentView==='library') renderLibrary();
  if(currentView==='detail') renderDetail(byId(id));
  if(currentView==='reader') updateInfo();
  toast(set.has(i)?'Đã đánh dấu chương':'Đã bỏ đánh dấu');
}

const papers = ['#ffffff','#f4f4f4','#f6e5e5','#f7f1e4','#b6ac98','#bdaaa3','#272729','#000000'];
const faces = {reader:'"Avenir Next", Avenir, Nunito, sans-serif',system:'system-ui',serif:'Georgia, serif',mono:'monospace'};
function applyFont(){
  const root=document.documentElement.style;
  const night=effTheme()==='dark';
  const k=night?settings.paperNight??6:settings.paperDay??0;
  $('#paperLabel').textContent=night?'Màu nền ban đêm':'Màu nền ban ngày';
  root.setProperty('--reader-bg',papers[k]);
  root.setProperty('--reader-text',k===6?'#8c8c8f':k===7?'#d6d6d6':'#352f29');
  root.setProperty('--reader-font',faces[settings.font] || faces.reader);
  root.setProperty('--fs',settings.fontSize+'px');
  root.setProperty('--lh',settings.spacing/100);
  $('#size').value=$('#sizeValue').value=settings.fontSize;
  $('#spacing').value=settings.spacing;
  $('#spacingValue').value=settings.spacing+'%';
  $('#font').value=settings.font;
  $('#rate').value=settings.ttsRate; $('#rateValue').value=settings.ttsRate+'%';
  $('#pitch').value=settings.ttsPitch; $('#pitchValue').value=settings.ttsPitch+'%';
  $('#timer').value=settings.ttsTimer;
  document.querySelectorAll('[data-mode]').forEach(b=>b.setAttribute('aria-pressed',b.dataset.mode===settings.mode));
  document.querySelectorAll('[data-paper]').forEach(b=>b.setAttribute('aria-pressed',+b.dataset.paper===k));
  document.body.classList.toggle('paginated',settings.mode==='pages' && currentView==='reader');
  $('#pageNumber').hidden=!isPaged();
}
function configure(changes){
  const ratio=R.meta?chapterRatio():0;
  if(cancelRestore) cancelRestore();
  Object.assign(settings,changes);
  saveSettings(); applyTheme(); applyFont();
  if(R.meta) restoreScroll(ratio);
}

function updateInfo(){
  if(!R.meta) return;
  $('#jump').max=R.meta.nCh;
  $('#jump').value=R.i+1;
  $('#jump').disabled=R.meta.nCh===1;
  $('#counter').value=(R.i+1)+' / '+R.meta.nCh;
  $('[data-act="prev"]').disabled=R.i===0;
  $('[data-act="next"]').disabled=R.i===R.meta.nCh-1;
  $('[data-act="mark"]').setAttribute('aria-pressed',marksFor(R.id).includes(R.i));
  $('[data-act="listen"]').innerHTML=symbol('audio')+(speaking?'Dừng':'Nghe');
}
function openSheet(section='info'){
  const library=currentView==='library';
  if(!library && !R.meta) return;
  if(section==='close') return closeSheet();
  stopAuto();
  document.body.classList.add('sheet-open');
  $('#sheet').inert=false;
  $('.view:not([hidden])').inert=true;
  $('#sheet').classList.toggle('from-library',library);
  $('#preview').hidden=$('#libraryOptions').hidden=!library;
  for(const id of ['info','options','chapterList']){
    const panel=$('#'+id);
    panel.hidden=(id==='chapterList'?'chapters':id)!==section;
    if(!panel.hidden) panel.scrollTop=0;
  }
  document.querySelectorAll('.sheet-tabs [data-panel]').forEach(b=>{
    b.classList.toggle('on',b.dataset.panel===(section==='options'?'options':'info'));
  });
  hideHint();
  if(!library){ updateInfo(); paintRead(); highlightChapter(); }
}
function closeSheet(){
  document.body.classList.remove('sheet-open');
  $('#sheet').inert=true;
  document.querySelectorAll('.view').forEach(view=>view.inert=false);
}

let autoFrame=0, speaking=false;
function stopAuto(){cancelAnimationFrame(autoFrame);autoFrame=0;}
function autoRead(){
  if(isPaged()) configure({mode:'scroll'});
  if(cancelRestore) cancelRestore();
  let t=performance.now(), y=scrollY;
  const tick=now=>{
    y+=Math.min(60,now-t)*.03; t=now; window.scrollTo(0,y);
    if(atBottom()) stopAuto(); else autoFrame=requestAnimationFrame(tick);
  };
  autoFrame=requestAnimationFrame(tick);
}
let speechToken=0, sleepTimer;
function stopSpeech(){
  speechToken++;
  if(speaking) window.speechSynthesis.cancel();
  speaking=false;
}
// Hẹn giờ tính từ lúc bấm Nghe và giữ nguyên khi tự sang chương sau.
function narrate(cont=false){
  if(speaking && !cont) return stopSpeech();
  const synth=window.speechSynthesis;
  const voice=synth?.getVoices().find(v=>/^vi/i.test(v.lang)&&v.localService);
  if(!voice) return toast('Cần giọng tiếng Việt ngoại tuyến trên thiết bị.');
  if(!cont){
    clearTimeout(sleepTimer);
    if(settings.ttsTimer) sleepTimer=setTimeout(()=>{if(speaking){stopSpeech();toast('Hết giờ hẹn, đã dừng đọc.');}},settings.ttsTimer*60000);
  }
  const lines=prose().innerText.match(/[\s\S]{1,220}(?:\s|$)|[\s\S]{1,220}/g)||[];
  const token=++speechToken;
  speaking=true;
  async function step(){
    if(token!==speechToken) return;
    if(!lines.length){
      const i=R.i;
      markRead(i);
      if(i>=R.meta.nCh-1) return stopSpeech();
      await loadChapter(i+1,0,1);
      // loadChapter tự dừng lượt này đúng một lần; dừng thêm nghĩa là người đọc đã bấm Dừng hay đổi chương.
      if(token+1===speechToken && R.i===i+1) narrate(true);
      return;
    }
    const message=new SpeechSynthesisUtterance(lines.shift());
    message.voice=voice; message.lang=voice.lang;
    message.rate=settings.ttsRate/100; message.pitch=settings.ttsPitch/100;
    message.onend=step;
    message.onerror=()=>{if(token===speechToken){stopSpeech();toast('Không phát được giọng đọc.');}};
    synth.speak(message);
  }
  step();
}

// Giữ màn hình sáng khi đang ở trình đọc. Trình duyệt tự nhả khoá khi ẩn tab, nên phải xin lại khi quay về.
let wakeLock=null;
async function keepAwake(on){
  if(!on){ wakeLock?.release().catch(()=>{}); wakeLock=null; return; }
  if(wakeLock || !navigator.wakeLock || document.hidden) return;
  try{
    const lock=await navigator.wakeLock.request('screen');
    if(currentView!=='reader' || wakeLock){ lock.release().catch(()=>{}); return; }
    wakeLock=lock; lock.onrelease=()=>{ if(wakeLock===lock) wakeLock=null; };
  }catch{}
}

// Dùng cột CSS để giữ nguyên các dòng và định dạng HTML khi lật trang.
const isPaged=()=>document.body.classList.contains('paginated');
const pageWidth=()=>$('#pages').clientWidth+32;
const lastPage=()=>Math.max(0,Math.round(($('#pages').scrollWidth-$('#pages').clientWidth)/pageWidth()));
const pageIndex=()=>Math.round($('#pages').scrollLeft/pageWidth());
function positionAt(ratio){
  if(isPaged()) $('#pages').scrollLeft=Math.round(ratio*lastPage())*pageWidth();
  else window.scrollTo(0,ratio*docMax());
  updateProgress();
}
function stepPage(dir){
  if(cancelRestore) cancelRestore();
  const i=pageIndex()+dir;
  if(i<0 || i>lastPage()) return gotoChapter(R.i+dir,dir<0);
  $('#pages').scrollTo({left:i*pageWidth(),behavior:reduceMotion()?'instant':'smooth'});
}

function wireUI(){
  $('#sheet').inert=true;
  for(const [id,name] of Object.entries({btnSearch:'search',btnSettings:'gear',rMenu:'gear',dMark:'mark'})) $('#'+id).innerHTML=symbol(name);
  document.querySelectorAll('[data-symbol]').forEach(b=>b.insertAdjacentHTML('afterbegin',symbol(b.dataset.symbol)));
  $('#dock').onclick=e=>{
    const target=e.target.closest('button')?.dataset.tab;
    if(!target) return;
    if(target==='account') return $('#cloudBtn').click();
    closeSearch(); setTab(target); window.scrollTo(0,0);
  };
  $('#dMark').onclick=()=>toggleMark(D.id,prog(D.id)?.i||0);
  $('#rTitle').onclick=()=>openSheet('chapters');
  $('#rMenu').onclick=()=>openSheet('options');
  $('#jump').oninput=e=>$('#counter').value=e.target.value+' / '+R.meta.nCh;
  $('#jump').onchange=e=>{gotoChapter(+e.target.value-1);closeSheet();};
  $('#size').oninput=e=>configure({fontSize:+e.target.value});
  $('#spacing').oninput=e=>configure({spacing:+e.target.value});
  $('#font').onchange=e=>configure({font:e.target.value});
  $('#rate').oninput=e=>configure({ttsRate:+e.target.value});
  $('#pitch').oninput=e=>configure({ttsPitch:+e.target.value});
  $('#timer').onchange=e=>configure({ttsTimer:+e.target.value});
  const names=['Trắng','Xám nhạt','Hồng','Kem','Nâu nhạt','Hồng đất','Xám đậm','Đen'];
  $('#papers').innerHTML=papers.map((value,i)=>`<button data-paper="${i}" style="background:${value}" aria-label="${names[i]}"></button>`).join('');
  applyFont();
  $('#sheet').onclick=async e=>{
    const b=e.target.closest('button'); if(!b) return;
    if(b.dataset.panel) return openSheet(b.dataset.panel);
    if(b.dataset.paper!=null) return configure({[effTheme()==='dark'?'paperNight':'paperDay']:+b.dataset.paper});
    if(b.dataset.mode) return configure({mode:b.dataset.mode});
    const act=b.dataset.act;
    if(act==='mark') return toggleMark(R.id,R.i);
    if(act==='theme') return configure({theme:effTheme()==='dark'?'light':'dark'});
    closeSheet();
    if(act==='auto') autoRead();
    if(act==='listen') narrate();
    if(act==='reset') resetCurrentBook();
    if(act==='prev') gotoChapter(R.i-1);
    if(act==='next') gotoChapter(R.i+1);
    if(act==='reload') loadChapter(R.i,chapterRatio(),0,true);
    if(act==='detail') $('#rBack').click();
    if(act==='library'){tab='history';closeSearch();location.hash='';}
    if(act==='clear') clearAllProgress();
    if(act==='refresh'){ await loadCatalog(); renderLibrary();toast(catalogError?'Không tải được danh sách.':'Đã cập nhật thư viện.'); }
  };
  $('#overlay').onclick=closeSheet;
  $('#pages').onscroll=()=>{if(isPaged() && R.meta){updateProgress();scheduleSave();}};
  let startX, startY;
  $('#pages').addEventListener('touchstart',e=>{startY=e.touches[0].clientY;startX=e.touches.length===1?e.touches[0].clientX:null;},{passive:true});
  $('#pages').addEventListener('touchend',e=>{
    if(!isPaged() || startX==null) return;
    const dx=startX-e.changedTouches[0].clientX;
    if(Math.abs(dx)>Math.max(42,Math.abs(startY-e.changedTouches[0].clientY))){e.preventDefault();stepPage(Math.sign(dx));}
    startX=null;
  },{passive:false});
  window.addEventListener('resize',()=>{if(isPaged() && R.meta) positionAt(prog(R.id)?.ratio||0);});
  window.addEventListener('pointerdown',stopAuto,{passive:true});
  window.addEventListener('wheel',stopAuto,{passive:true});
  document.addEventListener('visibilitychange',()=>{if(document.hidden){stopAuto();stopSpeech();} else keepAwake(currentView==='reader');});
  window.speechSynthesis?.getVoices();
}
