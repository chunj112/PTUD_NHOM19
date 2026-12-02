const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { spawn } = require('node:child_process');
const { pathToFileURL } = require('node:url');
const M = require('./model.js');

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

const D = 'dentist', R = 'reception', C = 'cashier';
let passed = 0;
const pass = name => console.log('PASS ' + (++passed) + ' · ' + name);
const d = (i, id = 'root') => ({ name: 'Đợt ' + i, minutes: 30, sessions: 1, planned: [id] });
const planInput = (n = 2, course = 'root-course', service = 'root') => ({
  name: 'Phác đồ mô phỏng', goal: 'Theo dõi điều trị qua nhiều buổi', diagnosis:'Ghi nhận mẫu',
  course, start: M.TODAY, end: '2027-03-01', phases: Array.from({length:n}, (_,i)=>d(i+1,service))
});
const allocation = (p, value) => Object.fromEntries(p.phases.map(x=>[x.id,value]));
const line = (s, id, catalog, opts = {}) => M.saveService(s,D,id,{catalog,quantity:1,kind:'outside',...opts});
const close = (s,id) => { M.stageCompletion(s,D,id,true); M.finishVisit(s,D,id); };
const due = (s,id) => M.ledger(s).find(x=>x.v.id===id);

function modelCases() {
  let s = M.seed();
  M.startVisit(s,D,'PK-102');
  M.saveFindings(s,D,'PK-102',{16:{condition:'Viêm tủy',note:'Dữ liệu mô phỏng'}});
  M.updateNotes(s,D,'PK-102','manual','Theo dõi\nRăng 16: Viêm tủy');
  assert.equal(M.diagnosis(M.getVisit(s,'PK-102')).auto.length,0);
  const invalid = planInput();
  invalid.phases[1].planned = [];
  const snapshot = JSON.stringify(s);
  assert.throws(()=>M.savePlan(s,D,'PK-102',invalid,true),/Đợt 2/);
  assert.equal(JSON.stringify(s),snapshot);
  let p = M.savePlan(s,D,'PK-102',planInput(),false);
  assert.equal(p.status,'draft');
  assert.equal(p.phases.length,2);
  assert.equal(M.planTotals(s,p).balance,null);
  p = M.savePlan(s,D,'PK-102',{...planInput(),id:p.id},true);
  assert.equal(p.status,'pending');
  assert.equal(s.plans.length,2);
  assert.throws(()=>M.linkPhase(s,D,'PK-102',p.id,p.phases[0].id),/thỏa thuận/);
  assert.throws(()=>M.issueInvoice(s,C,'PK-102'),/chưa hoàn tất/);
  pass('A · lưu nguyên tử, giữ nháp, chuyển đủ hai đợt và khóa điều trị khi chưa đồng ý');

  const amount = allocation(p,1200000);
  assert.throws(()=>M.consult(s,D,p.id,{allocation:amount,consent:true},true),/Lễ tân/);
  assert.throws(()=>M.consult(s,R,p.id,{price:999,allocation:amount,consent:true},true),/Giá phải/);
  M.consult(s,R,p.id,{allocation:amount,consent:false,note:'Chưa đồng ý'},false);
  assert.equal(p.status,'pending');
  assert.equal(p.price,null);
  assert.throws(()=>M.consult(s,R,p.id,{allocation:amount,consent:false},true),/đồng ý/);
  assert.throws(()=>M.consult(s,R,p.id,{allocation:allocation(p,1000000),consent:true},true),/phải khớp/);
  M.consult(s,R,p.id,{allocation:amount,consent:true,note:'Đồng ý'},true);
  assert.equal(p.agreement.by,M.RECEPTIONIST);
  assert.equal(p.agreement.signed,M.TODAY);
  assert.equal(p.status,'active');
  assert.throws(()=>M.consult(s,R,p.id,{allocation:amount,consent:true},true),/đang chờ/);
  pass('E · khóa giá, lỗi phân bổ và bệnh nhân chưa đồng ý, ghi bằng chứng xác nhận');

  M.linkPhase(s,D,'PK-102',p.id,p.phases[0].id);
  assert.throws(()=>line(s,'PK-102','root',{teeth:[16],kind:''}),/nguồn tính phí/);
  assert.throws(()=>line(s,'PK-102','root',{kind:'included'}),/FDI/);
  assert.throws(()=>line(s,'PK-102','scaling',{kind:'included'}),/ngoài phạm vi/);
  const row = line(s,'PK-102','root',{teeth:[16],kind:'included'});
  assert.equal(row.teeth[0],16);
  assert.deepEqual(p.phases[0].visits,['PK-102']);
  const removed = line(s,'PK-102','fill',{teeth:[16],kind:'outside'});
  assert.equal(M.preview(s,M.getVisit(s,'PK-102')).amount,350000);
  M.removeService(s,D,'PK-102',removed.id);
  assert.equal(M.preview(s,M.getVisit(s,'PK-102')).amount,0);
  assert.equal(M.getVisit(s,'PK-102').findings[16].condition,'Viêm tủy');
  close(s,'PK-102');
  assert.equal(due(s,'PK-102').amount,1200000);
  assert.equal(due(s,'PK-102').lines.length,1);
  const i = M.issueInvoice(s,C,'PK-102');
  assert.throws(()=>M.issueInvoice(s,C,'PK-102'),/đã có hóa đơn/);
  assert.throws(()=>M.payInvoice(s,C,i.id,'cash',1199999),/chưa đủ/);
  M.payInvoice(s,C,i.id,'cash',1200000);
  assert.throws(()=>M.payInvoice(s,C,i.id,'cash',1200000),/đã thanh toán/);
  assert.throws(()=>M.stageCompletion(s,D,'PK-102',true),/đã khóa/);
  assert.equal(M.phaseStatus(s,p,p.phases[1]),'Chưa đến hạn');
  assert.equal(M.planTotals(s,p).balance,1200000);
  pass('A / E · chọn FDI 16, chốt đợt, không cộng lại dịch vụ trong gói và không thu trùng');

  s = M.seed();
  M.startVisit(s,D,'PK-101');
  const four = M.savePlan(s,D,'PK-101',planInput(4,'ortho-course','ortho'),true);
  M.consult(s,R,four.id,{allocation:allocation(four,6000000),consent:true},true);
  assert.equal(four.price,24000000);
  assert.equal(four.phases.length,4);
  assert.equal(M.planTotals(s,four).due,0);
  pass('B · tạo đủ bốn đợt, 4 × 6 triệu bằng đúng giá 24 triệu');

  for (const withExtra of [false,true]) {
    s = M.seed();
    p = M.getPlan(s,'PD-024');
    const nextDay = '2026-12-03';
    M.startVisit(s,D,'PK-103');
    line(s,'PK-103','ortho',{arch:'Hai hàm',kind:'included'});
    M.saveProposal(s,D,'PK-103',{from:nextDay,to:nextDay,planned:['ortho'],phase:'D3',note:'Tiếp tục đợt 3'});
    assert.throws(()=>M.proposeToAppointment(s,R,'PK-103',nextDay,'08:00'),/chưa được bàn giao/);
    M.finishVisit(s,D,'PK-103');
    assert.equal(p.phases[2].status,'active');
    assert.equal(due(s,'PK-103'),undefined);
    const next = M.proposeToAppointment(s,R,'PK-103',nextDay,'08:00');
    assert.throws(()=>M.proposeToAppointment(s,R,'PK-103',nextDay,'08:00'),/đã đặt lịch/);
    assert.ok(!M.slots(s,'PK-103',nextDay).includes('08:15'));
    const v = M.checkIn(s,R,next.id);
    assert.throws(()=>M.checkIn(s,R,next.id),/đã được tiếp nhận/);
    assert.equal(v.link.phase,'D3');
    M.startVisit(s,D,v.id);
    line(s,v.id,'ortho',{arch:'Hai hàm',kind:'included'});
    if (withExtra) line(s,v.id,'scaling');
    close(s,v.id);
    assert.deepEqual(p.phases[2].visits,['PK-103',v.id]);
    assert.equal(due(s,v.id).amount,withExtra?6250000:6000000);
    const i = M.issueInvoice(s,C,v.id);
    assert.throws(()=>M.payInvoice(s,C,i.id,'transfer',due(s,v.id).amount,false),/Đối chiếu/);
    M.payInvoice(s,C,i.id,'transfer',due(s,v.id).amount,true);
    assert.deepEqual(M.planTotals(s,p),{paid:18000000,due:0,balance:6000000});
    assert.equal(M.phaseStatus(s,p,p.phases[3]),'Chưa đến hạn');
    pass(withExtra?'D · hóa đơn 6,25 triệu, tiến độ gói chỉ tăng 6 triệu':'B / C · hai lượt một đợt, còn 6 triệu và đợt 4 chưa đến hạn');
  }

  s = M.seed();
  M.startVisit(s,D,'PK-101');
  p = M.savePlan(s,D,'PK-101',planInput(2,'custom-course'),true);
  assert.equal(p.estimate,null);
  assert.throws(()=>M.consult(s,R,p.id,{allocation:allocation(p,6000000),consent:true},true),/Quản lý/);
  line(s,'PK-101','scaling');
  M.finishVisit(s,D,'PK-101');
  assert.equal(due(s,'PK-101').amount,250000);
  assert.equal(due(s,'PK-101').type,'single');
  assert.equal(p.status,'pending');
  pass('E · giá cần duyệt, lượt khám lẻ trước thỏa thuận tính riêng và không khấu trừ hồi tố');
}

async function browserCases() {
  const browser = findChrome();
  if (!browser) throw new Error('Không tìm thấy Chrome hoặc Edge.');
  const c = withChrome(browser);
  const {send} = c;
  const screenshots = path.join(__dirname,'screenshots');
  fs.mkdirSync(screenshots,{recursive:true});
  const js = JSON.stringify;
  const q = sel => 'document.querySelector('+js(sel)+')';
  const evaluate = async expression => {
    const output = await send('Runtime.evaluate',{expression,returnByValue:true,awaitPromise:true});
    if (output.exceptionDetails) throw new Error(output.exceptionDetails.exception?.description || output.exceptionDetails.text);
    return output.result.value;
  };
  const click = sel => evaluate('(()=>{const e='+q(sel)+';if(!e||e.disabled)throw new Error("Không thể bấm "+'+js(sel)+');e.click()})()');
  const action = (key,id) => click('[data-action="'+key+'"]'+(id?'[data-id="'+id+'"]':''));
  const role = name => click('[data-action="role"][data-value="'+name+'"]');
  const body = (sel='#main') => evaluate(q(sel)+'?.innerText ?? ""');
  const verify = async (re,sel) => assert.match(await body(sel),re);
  const fill = (sel,val) => evaluate('(()=>{const e='+q(sel)+';if(!e)throw new Error("Thiếu "+'+js(sel)
    +');e.value='+js(val)+';for(const ev of ["input","change"])e.dispatchEvent(new Event(ev,{bubbles:true}))})()');
  const wait = async expression => {
    for(let i=0;i<55;i++) {
      if (await evaluate(expression)) return;
      await new Promise(resolve=>setTimeout(resolve,60));
    }
    throw new Error('Hết thời gian chờ '+expression);
  };
  const size = (width,height) => send('Emulation.setDeviceMetricsOverride',{width,height,deviceScaleFactor:1,mobile:false});
  const visible = sel => evaluate('(()=>{const e='+q(sel)+';const b=e?.getBoundingClientRect();'
    +'return !!b&&b.top>=0&&b.bottom<=innerHeight&&b.left>=0&&b.right<=innerWidth'
    +'&&e.contains(document.elementFromPoint(b.left+b.width/2,b.top+b.height/2))})()');
  const shot = async name => {
    await evaluate('document.getElementById("notice").hidden=true');
    const result = await send('Page.captureScreenshot',{format:'png',captureBeyondViewport:false});
    fs.writeFileSync(path.join(screenshots,name+'.png'),Buffer.from(result.data,'base64'));
  };
  const finish = async () => { await action('finish-visit'); await action('confirm-action'); };
  const add = async (service, kind, tooth, arch) => {
    await action('add-service');
    await fill('#panel [name="catalog"]',service);
    if (kind) await fill('#panel [name="kindOfService"]',kind);
    if (tooth) await action('tooth',tooth);
    if (arch) await fill('#panel [name="arch"]',arch);
    await action('save-service');
  };
  const phase = i => '#panel [data-phase-editor="'+i+'"] ';
  const enterPhase = async (i,name,service='root') => {
    await fill(phase(i)+'[name="name"]',name);
    await fill(phase(i)+'[name="description"]','Nội dung điều trị mô phỏng');
    await click(phase(i)+'[name="planned"][value="'+service+'"]');
  };
  try {
    await c.connect();
    const {targetId} = await send('Target.createTarget',{url:'about:blank'},true);
    c.session((await send('Target.attachToTarget',{targetId,flatten:true},true)).sessionId);
    await send('Page.enable');
    await send('Runtime.enable');
    await size(1366,768);
    await send('Page.navigate',{url:pathToFileURL(path.join(__dirname,'index.html')).href});
    await wait('Boolean(document.querySelector("#main h1"))');
    await verify(/Danh sách chờ khám/);
    await shot('01-danh-sach-cho-1366');
    await action('open-visit','PK-102');
    await verify(/Khám hiện tại/);
    await action('record-panel');
    await verify(/Penicillin/,'#panel');
    await action('close-panel');
    await action('history-panel');
    await verify(/Miếng trám ổn định/,'#panel');
    await action('close-panel');
    await action('findings');
    assert.equal(await evaluate('document.querySelectorAll(".tooth").length'),32);
    await action('tooth','16');
    assert.equal(await evaluate(q('#panel [name="service-scope"]')+'.value'),'Răng 16');
    await fill('#panel [data-tooth-field="condition"]','Viêm tủy');
    assert.equal(await evaluate(`getComputedStyle(document.querySelector('.tooth[data-id="16"]')).backgroundColor`),
      'rgb(255, 240, 191)');
    await action('tooth','26');
    await fill('#panel [name="condition-26"]','Bình thường');
    await shot('02-so-do-rang-1366');
    await action('save-service');
    await verify(/Răng 16: Viêm tủy/);
    assert.doesNotMatch(await evaluate(q('#main')+'.innerText'),/Răng 26: Bình thường/);
    await shot('03-kham-hien-tai-1366');
    pass('Chrome · danh sách chờ, bệnh án, lịch sử, 32 răng FDI và chẩn đoán tự sinh');

    await action('new-plan');
    await fill('#panel .plan-meta [name="name"]','Điều trị tủy răng 16');
    await fill('#panel .plan-meta [name="goal"]','Theo dõi tiến độ qua hai lượt');
    await click('#panel .plan-meta .scope-picker summary');
    await click('#panel .plan-meta [data-action="plan-tooth"][data-id="16"]');
    assert.equal(await evaluate(q('#panel .plan-meta [name="scope"]')+'.value'),'Răng 16');
    await click('#panel .plan-meta .scope-picker summary');
    await fill('#panel .plan-meta [name="end"]','2026-12-31');
    await fill('#panel .plan-meta [name="course"]','root-course');
    await verify(/2\.400\.000/,'#plan-facts');
    await enterPhase(0,'Ghi nhận lần đầu');
    await action('add-phase');
    await enterPhase(1,'Đánh giá lại');
    await action('add-phase');
    await enterPhase(2,'Đợt kiểm thử xóa');
    await action('remove-phase','2');
    await click(phase(1)+'summary');
    await action('move-phase','1');
    assert.equal(await evaluate(q(phase(0)+'[name="name"]')+'.value'),'Đánh giá lại');
    await click('[data-action="move-phase"][data-id="0"][data-value="1"]');
    assert.equal(await evaluate(q(phase(0)+'[name="name"]')+'.value'),'Ghi nhận lần đầu');
    await evaluate(q('#panel .dialog-body')+'.scrollTop=0');
    assert.ok(await visible('#panel button[value="send"]'));
    await shot('04-tao-phac-do-1366');
    await size(1920,1080);
    await shot('05-tao-phac-do-1920');
    assert.ok(await visible('#panel button[value="send"]'));
    await size(1366,768);
    await click('#panel button[value="draft"]');
    await verify(/Chi tiết phác đồ/,'#panel');
    await verify(/Bản nháp/,'#panel');
    await action('edit-plan');
    await click('#panel button[value="send"]');
    await verify(/Chờ xác nhận chi phí/,'#panel');
    await shot('06-chi-tiet-phac-do-1366');
    await action('close-panel');
    pass('Chrome · nhập, thêm, sửa, xóa, đổi thứ tự đợt, lưu một lần và chuyển tư vấn');

    await role(R);
    await verify(/Nguyễn Thảo Vy/);
    await shot('07-cho-xac-nhan-1366');
    await action('consult');
    await action('split-price');
    await verify(/2\.400\.000/,'[data-sum-allocation]');
    await click('#consult-form button[value="confirm"]');
    await verify(/đồng ý/, '#consult-form [data-error]');
    await click('#consult-form button[value="save"]');
    assert.ok(await visible('#consult-form button[value="confirm"]'));
    await fill('#consult-form [name="consent"]','yes');
    await fill('#consult-form [data-allocation]','1000000');
    await verify(/Còn thiếu 200\.000/,'[data-delta-allocation]');
    await click('#consult-form button[value="confirm"]');
    await verify(/phải khớp/,'#consult-form [data-error]');
    await action('split-price');
    await evaluate('window.scrollTo(0,0)');
    await shot('08-tu-van-phan-bo-1366');
    await click('#consult-form button[value="confirm"]');
    await verify(/Đã xác nhận/);
    await verify(/Nguyễn Thị Mai/);
    await role(D);
    await action('resume');
    await action('plans');
    await verify(/Đang điều trị/,'#panel');
    await action('link-phase');
    await action('close-panel');
    await add('root','included','16');
    await action('review');
    await action('proposal');
    await evaluate('(()=>{const s=document.querySelector("#panel [name=phase]");s.selectedIndex=1})()');
    await click('#panel [name=planned][value=root]');
    await click('#panel button[form="proposal-form"]');
    await shot('09-kiem-tra-hoan-tat-1366');
    await finish();
    await role(C);
    await verify(/Không có khoản thu phù hợp/);
    pass('Chrome · Lễ tân tư vấn, chặn sai phân bổ và thiếu đồng ý, rồi kích hoạt phác đồ');

    await role(R);
    await action('followups');
    await action('book-followup','PK-102');
    await click('#panel button[form="book-followup-form"]');
    await action('check-in');
    await verify(/Đã tiếp nhận/);
    const id = await evaluate('JSON.parse(localStorage.getItem("dentaflow-redesign-v4")).appointments[0].visitId');
    await role(D);
    await action('open-visit',id);
    await action('plans');
    await action('stage-phase');
    await action('close-panel');
    await add('root','included','16');
    await action('review');
    await finish();
    await role(C);
    await action('open-invoice',id);
    await verify(/1\.200\.000/);
    await action('issue',id);
    await fill('[name="received"]','1200000');
    await click('#payment-form button[type="submit"]');
    await verify(/Đã thanh toán/);
    pass('Chrome · đề xuất → lịch thật trong demo → tiếp nhận → chốt đợt → thu đủ');

    await action('reset');
    await action('confirm-action');
    await action('open-visit','PK-103');
    await add('ortho','included',null,'Hai hàm');
    await add('scaling','outside');
    await action('plans');
    await action('stage-phase');
    await action('close-panel');
    await action('review');
    await finish();
    await role(C);
    await shot('10-thu-ngan-1366');
    await action('open-invoice','PK-103');
    await verify(/6\.250\.000/);
    await shot('11-hoa-don-theo-dot-1366');
    await action('issue','PK-103');
    await fill('[name="method"]','transfer');
    await click('#payment-form button[type="submit"]');
    await verify(/Đối chiếu đúng số tiền/,'#payment-form [data-error]');
    await click('#payment-form [name="verified"]');
    await click('#payment-form button[type="submit"]');
    await verify(/18\.000\.000/);
    await verify(/Chưa đến hạn/);
    await size(1920,1080);
    await shot('12-da-thanh-toan-1920');
    await action('history-nav');
    await verify(/PK-103/);
    await size(1366,768);
    await action('reset');
    await action('confirm-action');
    await action('open-visit','PK-101');
    await add('scaling');
    await action('review'); await finish();
    await role(C);
    await click('[data-invoice-row="PK-101"] td');
    await verify(/250\.000/);
    await shot('13-hoa-don-kham-le-1366');
    assert.deepEqual(c.errors,[]);
    pass('Chrome · hóa đơn khám lẻ và gộp theo đợt, đối chiếu chuyển khoản và lịch sử');
  } finally {
    await c.close();
  }
}

async function main() {
  modelCases();
  if (!process.argv.includes('--model-only')) await browserCases();
  console.log(passed+' nhóm kiểm thử đạt.');
}

main().catch(e=>{console.error(e); process.exitCode=1;});


