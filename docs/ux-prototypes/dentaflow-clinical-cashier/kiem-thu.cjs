const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { spawn } = require('node:child_process');
const { pathToFileURL } = require('node:url');
const M = require('./model.js');

const D = 'dentist', C = 'cashier';
let passed = 0;
const pass = name => console.log('PASS ' + (++passed) + ' · ' + name);
const add = (s, id, catalog, extra = {}) => M.saveService(s, D, id, {
  catalog, quantity: 1, teeth: [], arch: '', kind: 'outside', ...extra
});
const closePhase = (s, id) => { M.stageCompletion(s,D,id,true); M.finishVisit(s,D,id); };
const checkTotal = (s, id, price) => assert.equal(M.ledger(s).find(r => r.v.id === id)?.amount, price);

function modelCases() {
  let s = M.seed();
  M.startVisit(s,D,'PK-101');
  assert.throws(() => M.startVisit(s,D,'PK-102'), /đang khám/);
  assert.throws(() => M.startVisit(s,C,'PK-102'), /Nha sĩ/);
  assert.throws(() => M.issueInvoice(s,C,'PK-101'), /chưa hoàn tất/);
  add(s,'PK-101','scaling');
  M.finishVisit(s,D,'PK-101');
  const inv = M.issueInvoice(s,C,'PK-101');
  assert.throws(() => M.issueInvoice(s,C,'PK-101'), /đã có hóa đơn/);
  assert.throws(() => M.payInvoice(s,D,inv.id,'cash',250000), /Thu ngân/);
  assert.throws(() => M.payInvoice(s,C,inv.id,'cash',249999), /chưa đủ/);
  M.payInvoice(s,C,inv.id,'cash',250000);
  assert.throws(() => M.payInvoice(s,C,inv.id,'cash',250000), /đã thanh toán/);
  assert.throws(() => M.updateNotes(s,D,'PK-101','manual','X'), /đã khóa/);
  assert.throws(() => M.updateNotes(s,C,'PK-101','manual','X'), /Nha sĩ/);
  pass('Khám lẻ · khóa quyền, phiếu và hóa đơn');

  s = M.seed();
  M.startVisit(s,D,'PK-102');
  assert.throws(() => add(s,'PK-102','fill'), /ít nhất một răng/);
  assert.throws(() => add(s,'PK-102','extract',{teeth:[40]}), /răng/);
  assert.throws(() => add(s,'PK-102','ortho'), /phạm vi/);
  const row = add(s,'PK-102','fill',{ teeth:[16,26,26], edits:{
    16:{condition:'Sâu răng'},26:{condition:'Răng mẻ'} } });
  const v = M.getVisit(s,'PK-102');
  M.updateNotes(s,D,v.id,'manual','Theo dõi khớp cắn\nRăng 16: Sâu răng');
  assert.deepEqual(M.diagnosis(v).auto,['Răng 26: Răng mẻ']);
  M.saveFindings(s,D,v.id,{26:{condition:'Mòn răng'}});
  assert.equal(M.diagnosis(v).full,'Theo dõi khớp cắn\nRăng 16: Sâu răng\nRăng 26: Mòn răng');
  M.removeService(s,D,v.id,row.id);
  assert.equal(M.preview(s,v).amount,0);
  assert.equal(v.findings[26].condition,'Mòn răng');
  assert.equal(M.priorFinding(s,v,36).note,'Miếng trám cũ ổn định.');
  add(s,v.id,'fill',{teeth:[16,26]});
  assert.throws(() => add(s,v.id,'fill',{teeth:[26]}), /đã có/);
  M.finishVisit(s,D,v.id);
  checkTotal(s,v.id,700000);
  pass('FDI · số lượng, chẩn đoán, bỏ dịch vụ và lịch sử');

  s = M.seed();
  M.startVisit(s,D,'PK-103');
  add(s,'PK-103','ortho',{kind:'included',arch:'Hai hàm'});
  M.finishVisit(s,D,'PK-103');
  assert.equal(M.getPhase(s,{plan:'PD-024',phase:'D3'}).status,'active');
  assert.equal(M.ledger(s).some(r=>r.v.id==='PK-103'),false);
  assert.throws(() => M.issueInvoice(s,C,'PK-103'), /chưa có khoản/);
  const next = M.simulateNextVisit(s,D,'PK-103');
  M.startVisit(s,D,next.id);
  assert.throws(() => M.stageCompletion(s,C,next.id,true), /Nha sĩ/);
  assert.throws(() => M.finishPlan(s,D,next.id,'PD-024'), /mọi đợt/);
  closePhase(s,next.id);
  assert.throws(() => M.stageCompletion(s,D,next.id,true), /đã khóa/);
  assert.deepEqual(M.getPhase(s,next.link).visits,['PK-103',next.id]);
  checkTotal(s,next.id,6000000);
  assert.equal(M.planTotals(s,M.getPlan(s,'PD-024')).due,6000000);
  assert.equal(M.phaseStatus(s,M.getPlan(s,'PD-024'),M.getPhase(s,{plan:'PD-024',phase:'D4'})),'Chưa đến hạn');
  pass('Một đợt hai phiếu · chỉ phiếu kết thúc đợt phát sinh khoản thu');

  s = M.seed();
  M.startVisit(s,D,'PK-103');
  M.saveProposal(s,D,'PK-103',{from:'2026-12-10',to:'2026-12-15',phase:'D4',planned:['ortho'],note:'Hẹn buổi sáng'});
  assert.equal(M.getVisit(s,'PK-103').proposal.status,'Chờ đặt lịch');
  assert.equal(M.getPhase(s,{plan:'PD-024',phase:'D4'}).appointment,null);
  add(s,'PK-103','ortho',{kind:'included',arch:'Hai hàm'});
  add(s,'PK-103','scaling');
  closePhase(s,'PK-103');
  const mixed = M.issueInvoice(s,C,'PK-103');
  assert.deepEqual(mixed.lines.map(i=>i.kind),['phase','extra']);
  assert.throws(()=>M.payInvoice(s,C,mixed.id,'transfer',6250000), /Đối chiếu/);
  assert.throws(()=>M.payInvoice(s,C,mixed.id,'transfer',6000000,true), /Đối chiếu/);
  M.payInvoice(s,C,mixed.id,'transfer',6250000,true);
  assert.deepEqual(M.planTotals(s,M.getPlan(s,'PD-024')), {paid:18000000,balance:6000000,due:0});
  pass('6,25 triệu · chỉ 6 triệu cộng vào phác đồ · tái khám chưa tạo lịch hẹn');
  const finalVisit = M.simulateNextVisit(s,D,'PK-103');
  assert.equal(finalVisit.link.phase,'D4');
  M.startVisit(s,D,finalVisit.id);
  closePhase(s,finalVisit.id);
  assert.equal(M.getPlan(s,'PD-024').status,'active');
  M.finishPlan(s,D,finalVisit.id,'PD-024');
  assert.equal(M.getPlan(s,'PD-024').status,'done');
  checkTotal(s,finalVisit.id,6000000);
  pass('Hoàn thành toàn phác đồ bằng hành động riêng sau lượt cuối');

  s = M.seed();
  M.startVisit(s,D,'PK-101');
  const plan = M.createPlan(s,D,'PK-101',{name:'Phác đồ thử',start:M.TODAY,end:'2027-01-10'});
  const first = M.addPhase(s,D,'PK-101',plan.id,{name:'Đợt 1',minutes:30,planned:['scaling']});
  const second = M.addPhase(s,D,'PK-101',plan.id,{name:'Đợt 2',minutes:30,planned:['ortho']});
  M.activatePlan(s,D,'PK-101',plan.id);
  M.linkPhase(s,D,'PK-101',plan.id,first.id);
  add(s,'PK-101','scaling');
  closePhase(s,'PK-101');
  assert.equal(M.phaseStatus(s,plan,first),'Chờ chốt giá');
  assert.equal(plan.price,null);
  assert.throws(() => M.issueInvoice(s,C,'PK-101'), /chưa chốt giá/);
  assert.throws(() => M.quote(s,D,plan.id,12000000,{}), /Thu ngân/);
  assert.throws(() => M.quote(s,C,plan.id,12000000,{[first.id]:6000000,[second.id]:5000000}), /phải khớp/);
  M.quote(s,C,plan.id,12000000,{[first.id]:6000000,[second.id]:6000000});
  checkTotal(s,'PK-101',6250000);
  assert.throws(() => M.quote(s,C,plan.id,12000000,{}), /một lần/);
  pass('Chưa chốt giá · giữ hóa đơn gộp, chỉ mở thu khi phân bổ khớp');
}

function findChrome() {
  const roots = [process.env.PROGRAMFILES,process.env['PROGRAMFILES(X86)']]
    .filter(Boolean);
  return [process.env.DENTAFLOW_CHROME, ...roots.flatMap(dir => [
    path.join(dir,'Google','Chrome','Application','chrome.exe'),
    path.join(dir,'Microsoft','Edge','Application','msedge.exe')
  ])].find(file => file && fs.existsSync(file));
}

function withChrome(file) {
  const tempRoot = fs.realpathSync(os.tmpdir());
  const debugProfile = fs.mkdtempSync(path.join(tempRoot,'dentaflow-ui-'));
  const child = spawn(file, [
    '--headless=new', '--disable-gpu', '--disable-background-networking', '--no-first-run', '--no-default-browser-check',
    '--remote-debugging-address=127.0.0.1', '--remote-debugging-port=0', '--user-data-dir=' + debugProfile, 'about:blank'
  ], { stdio: ['ignore','ignore','pipe'], windowsHide:true });
  let id = 0, session, socket, log = '';
  const requests = new Map();
  const errors = [];
  child.stderr.setEncoding('utf8');
  child.stderr.on('data', chunk => { log = (log + chunk).slice(-1200); });
  const delay = ms => new Promise(resolve=>setTimeout(resolve,ms));
  async function connect() {
    const file = path.join(debugProfile,'DevToolsActivePort');
    for (let i=0; i<100 && !fs.existsSync(file); i++) {
      if (child.exitCode != null) break;
      await delay(80);
    }
    if (!fs.existsSync(file)) throw new Error('Không khởi động được Chrome qua CDP. ' + log);
    const [port,route] = fs.readFileSync(file,'utf8').trim().split(/\r?\n/);
    socket = new WebSocket('ws://127.0.0.1:' + port + route);
    socket.addEventListener('message', event => {
      const message = JSON.parse(event.data);
      if (message.method === 'Runtime.exceptionThrown')
        errors.push(message.params.exceptionDetails.exception?.description || message.params.exceptionDetails.text);
      const request = requests.get(message.id);
      if (request) {
        requests.delete(message.id);
        clearTimeout(request.timeout);
        if (message.error) request.reject(new Error(message.error.message)); else request.resolve(message.result);
      }
    });
    await new Promise((resolve,reject) => {
      const timeout = setTimeout(()=>reject(new Error('Chrome CDP WebSocket timeout')),5000);
      socket.addEventListener('open',()=>{clearTimeout(timeout);resolve();},{once:true});
      socket.addEventListener('error',()=>{clearTimeout(timeout);reject(new Error('Không kết nối được Chrome qua localhost.'));},{once:true});
    });
  }
  function send(method, params = {}, browser = false) {
    return new Promise((resolve,reject) => {
      const message = {id:++id,method,params};
      if (session && !browser) message.sessionId = session;
      const timeout = setTimeout(()=>reject(new Error('Chrome CDP timeout: ' + method)),5000);
      requests.set(id,{resolve,reject,timeout});
      socket.send(JSON.stringify(message));
    });
  }
  const exited = new Promise(resolve => child.once('close',resolve));
  return { connect, send, errors, session: s => { session=s; }, close: async () => {
    if (socket?.readyState === WebSocket.OPEN) {
      socket.send(JSON.stringify({id:++id,method:'Browser.close'}));
      await Promise.race([exited,delay(1800)]);
      socket.close();
    }
    if (child.exitCode == null) child.kill();
    await Promise.race([exited,delay(800)]);
    if (fs.existsSync(debugProfile) && /^dentaflow-ui-[a-z0-9]+$/i.test(path.relative(tempRoot,fs.realpathSync(debugProfile)))) {
      try { fs.rmSync(debugProfile,{recursive:true,force:true,maxRetries:2,retryDelay:100}); }
      catch { /* browser may still be releasing its own temporary files */ }
    }
  }};
}

async function browserCases() {
  const browser = findChrome();
  if (!browser) throw new Error('Không tìm thấy Chrome/Edge. Có thể đặt DENTAFLOW_CHROME.');
  const c = withChrome(browser);
  const { send } = c;
  const screenshots = path.join(__dirname,'screenshots');
  fs.mkdirSync(screenshots,{recursive:true});
  const evalIn = async code => {
    const result = await send('Runtime.evaluate',{expression:code,returnByValue:true,awaitPromise:true});
    if (result.exceptionDetails) throw new Error(result.exceptionDetails.exception?.description || result.exceptionDetails.text);
    return result.result.value;
  };
  const js = JSON.stringify;
  const q = sel => 'document.querySelector('+js(sel)+')';
  const click = sel => evalIn('(()=>{const e='+q(sel)+'; if(!e||e.disabled)throw new Error("Không thao tác được "+'+js(sel)+'); e.click()})()');
  const action = (a,id) => click('[data-action="'+a+'"]'+(id ? '[data-id="'+id+'"]' : ''));
  const role = role => click('[data-action="role"][data-value="'+role+'"]');
  const fill = (sel,value) => evalIn('(()=>{const e='+q(sel)+';if(!e)throw new Error("Thiếu "+'+js(sel)+');e.value='
    +js(value)+';for(const name of ["input","change"])e.dispatchEvent(new Event(name,{bubbles:true}))})()');
  const checked = (sel, checked) => evalIn('(()=>{const e='+q(sel)+';e.checked='+checked
    +';e.dispatchEvent(new Event("change",{bubbles:true}))})()');
  const body = sel => evalIn(q(sel || '#main')+'?.innerText ?? ""');
  const verify = async (regex, sel) => assert.match(await body(sel),regex);
  const wait = async (condition) => {
    for(let i=0;i<45;i++) { if(await evalIn(condition))return; await new Promise(r=>setTimeout(r,60)); }
    throw new Error('Chờ giao diện: '+condition);
  };
  const shot = async name => {
    await evalIn('document.getElementById("notice").hidden = true');
    const res = await send('Page.captureScreenshot',{format:'png',captureBeyondViewport:false});
    fs.writeFileSync(path.join(screenshots,name+'.png'),Buffer.from(res.data,'base64'));
  };
  const resize = (width,height) => send('Emulation.setDeviceMetricsOverride',{width,height,deviceScaleFactor:1,mobile:false});
  const visible = sel => evalIn('(()=>{const e='+q(sel)+';const b=e?.getBoundingClientRect();'
    +'return !!b&&b.top>=0&&b.bottom<=innerHeight&&b.left>=0&&b.right<=innerWidth'
    +'&& e.contains(document.elementFromPoint(b.left+b.width/2,b.top+b.height/2))})()');
  const reset = async () => { await action('reset'); await action('confirm-action'); };
  const clinical = id => action('open-visit',id);
  const finish = async () => { await action('review'); await action('finish-visit'); await action('confirm-action'); };
  const addDv = async (service, opts = {}) => {
    await action('add-service');
    await fill('#panel [name=catalog]',service);
    if (opts.arch) await fill('#panel [name=arch]',opts.arch);
    if (opts.kind) await fill('#panel [name=kindOfService]',opts.kind);
    await action('save-service');
  };
  const mark = async () => { await action('plans'); await action('stage-phase'); await action('close-panel'); };
  const openBill = async (id) => { await role(C); await action('open-invoice',id); };
  const payCash = async number => { await fill('[name=received]',number); await click('#payment-form button[type=submit]'); };
  try {
    await c.connect();
    const { targetId } = await send('Target.createTarget',{url:'about:blank'},true);
    c.session((await send('Target.attachToTarget',{targetId,flatten:true},true)).sessionId);
    await send('Page.enable');
    await send('Runtime.enable');
    await resize(1366,768);
    await send('Page.navigate',{url:pathToFileURL(path.join(__dirname,'index.html')).href});
    await wait('Boolean(document.querySelector("#main h1"))');
    await reset();
    for (const [width,height] of [[1366,768],[1600,900],[1920,1080]]) {
      await resize(width,height);
      assert.equal(await evalIn('document.documentElement.scrollWidth <= innerWidth'),true);
      assert.equal(await evalIn('getComputedStyle(document.querySelector(".btn.primary")).color'),'rgb(255, 255, 255)');
    }
    await resize(1366,768);
    await shot('01-danh-sach-cho-1366');
    pass('Chrome file:// · bố cục 1366×768, 1600×900, 1920×1080 · chữ trắng trên nền xanh');

    await clinical('PK-101');
    await fill('[name=clinical]','Cao răng vùng cổ răng.');
    await fill('[name=manual]','Cao răng, chỉ định vệ sinh.');
    await action('record-panel'); await verify(/Hồ sơ bệnh án/,'#panel'); await action('close-panel');
    await action('history-panel'); await verify(/PK-089/,'#panel'); await action('close-panel');
    assert.equal(await evalIn(q('[name=clinical]')+'.value'),'Cao răng vùng cổ răng.');
    await action('save-draft'); await verify(/Đã lưu nháp/);
    await addDv('scaling');
    await finish(); await openBill('PK-101');
    await verify(/250\.000/);
    await action('issue','PK-101'); await verify(/Chờ thanh toán/);
    await payCash('200.000'); await verify(/chưa đủ/,'#payment-form');
    await payCash('300.000'); await verify(/Hóa đơn đã được thanh toán đủ/);
    await action('history-nav'); await verify(/PK-101/);
    pass('Chrome kịch bản 1 · lưu nháp, hồ sơ, lịch sử, khám lẻ và tiền mặt');

    await reset(); await clinical('PK-102');
    await fill('[name=manual]','Theo dõi ê khi ăn lạnh.');
    await action('add-service'); await fill('#panel [name=catalog]','fill');
    assert.equal(await evalIn(q('[data-action=save-service]')+'.disabled'),true);
    assert.equal(await evalIn('document.querySelectorAll(".tooth").length'),32);
    await action('tooth','16'); await action('tooth','26');
    await fill('[name=condition-16]','Sâu răng'); await fill('[name=condition-26]','Răng mẻ');
    await verify(/700\.000/,'#panel');
    await shot('03-so-do-rang-fdi-1366');
    await action('save-service');
    await verify(/Răng 16: Sâu răng/,'#auto-diagnosis');
    await verify(/Răng 26: Răng mẻ/,'#auto-diagnosis');
    await action('findings'); await action('tooth','16');
    await fill('[name=condition-16]','Lung lay'); await action('close-panel');
    await verify(/Răng 16: Sâu răng/,'#auto-diagnosis');
    await fill('[name=manual]','Theo dõi ê khi ăn lạnh.\nRăng 16: Sâu răng');
    assert.equal((await body('#auto-diagnosis')).includes('Răng 16'),false);
    for (const [width,height] of [[1366,768],[1600,900],[1920,1080]]) {
      await resize(width,height);
      assert.equal(await visible('[data-action=review]'),true);
    }
    await resize(1366,768);
    await shot('02-kham-hien-tai-1366');
    await action('review'); assert.equal(await visible('[data-action=finish-visit]'),true);
    await shot('05-kiem-tra-hoan-tat-1366');
    await action('finish-visit'); await action('confirm-action'); await openBill('PK-102');
    await verify(/700\.000/);
    pass('Chrome kịch bản 2 và 6 · 32 răng, hai tình trạng, hủy ghi nhận nháp, giá theo răng');

    await reset(); await clinical('PK-103');
    await addDv('ortho',{arch:'Hai hàm',kind:'included'});
    await action('plans'); await verify(/12\.000\.000/,'#panel'); await shot('04-phac-do-1366');
    await action('stage-phase'); await action('close-panel');
    await action('review'); await action('proposal');
    await fill('[name=from]','2026-12-10'); await fill('[name=to]','2026-12-15');
    await checked('[name=planned][value=ortho]',true); await fill('#panel [name=phase]','D4');
    await click('button[form=proposal-form]');
    await verify(/Chờ đặt lịch/);
    await action('finish-visit'); await action('confirm-action'); await openBill('PK-103'); await verify(/6\.000\.000/);
    await action('issue','PK-103');
    await fill('[name=method]','transfer'); await click('#payment-form button[type=submit]');
    await verify(/Đối chiếu/,'#payment-form');
    await checked('[name=verified]',true); await click('#payment-form button[type=submit]');
    await verify(/18\.000\.000/); await verify(/Chưa đến hạn/);
    assert.equal(await evalIn('!!document.querySelector("#payment-form")'),false);
    await role(D); await clinical('PK-103'); await action('plans'); await verify(/18\.000\.000/,'#panel'); await action('close-panel');
    pass('Chrome kịch bản 3 · hoàn tất đợt, đề xuất tái khám và số dư đồng bộ hai vai trò');

    await reset(); await clinical('PK-103');
    await addDv('ortho',{arch:'Hai hàm',kind:'included'});
    await finish(); await role(C); await verify(/Không có khoản thu phù hợp/);
    await role(D); await clinical('PK-103'); await action('next-demo');
    assert.equal(await evalIn('document.querySelectorAll("[data-action=open-visit]").length'),4);
    await clinical('PK-122'); await mark(); await finish(); await openBill('PK-122');
    await verify(/6\.000\.000/);
    pass('Chrome kịch bản 4 · lượt đầu giữ tiến độ, lượt sau mới phát sinh khoản thu');

    await reset(); await clinical('PK-103');
    await addDv('ortho',{arch:'Hai hàm',kind:'included'});
    await addDv('scaling'); await mark(); await finish();
    await role(C);
    await click('[data-action=cash-group][data-value=single]'); await verify(/Không có khoản thu phù hợp/);
    await click('[data-action=cash-group][data-value=plan]');
    await fill('#phone-filter [name=phone]','0900000023'); await click('#phone-filter button');
    await verify(/6\.250\.000/);
    await shot('07-danh-sach-thu-ngan-1366');
    await action('open-invoice','PK-103');
    await verify(/250\.000/); await verify(/6\.250\.000/);
    for (const [width,height] of [[1366,768],[1600,900],[1920,1080]]) {
      await resize(width,height);
      assert.equal(await evalIn('document.documentElement.scrollWidth <= innerWidth'),true);
      assert.equal(await evalIn('Array.from(document.querySelectorAll(".table-wrap")).every(e=>e.scrollWidth<=e.clientWidth)'),true);
    }
    await resize(1600,900); await shot('06-thu-ngan-phac-do-1600');
    await action('issue','PK-103'); await payCash('6.250.000');
    await verify(/18\.000\.000/);
    pass('Chrome kịch bản 5 · lọc SĐT và loại, hóa đơn gộp 6.250.000 ₫, thu đủ một lần');

    await reset(); await clinical('PK-101');
    await action('plans'); await action('new-plan');
    await fill('[name=name]','Phác đồ vệ sinh hai đợt'); await fill('[name=end]','2027-02-01');
    await click('button[form=new-plan-form]');
    for (const name of ['Khởi đầu','Tái đánh giá']) {
      await action('new-phase');
      await fill('[name=name]',name);
      await checked('[name=planned][value=scaling]',true);
      await click('button[form=new-phase-form]');
    }
    await action('activate-plan');
    const available = await evalIn(q('[data-action=link-phase]')+'.dataset.id');
    await action('link-phase',available);
    await action('stage-phase'); await action('close-panel');
    await addDv('scaling',{kind:'included'}); await finish(); await openBill('PK-101');
    await verify(/Chờ chốt giá/);
    await action('quote');
    await fill('[name=price]','600000');
    await fill('[name=DT-122]','300000'); await fill('[name=DT-123]','300000');
    await click('button[form=quote-form]');
    await verify(/300\.000/);
    assert.deepEqual(c.errors,[]);
    pass('Chrome · tạo phác đồ, thêm nhiều đợt, liên kết, chốt giá và giải phóng khoản chờ');
  } finally {
    await c.close();
  }
}

(async () => {
  modelCases();
  if (!process.argv.includes('--model-only')) await browserCases();
  console.log('TOTAL ' + passed + ' PASS');
})().catch(error => { console.error(error); process.exitCode=1; });
