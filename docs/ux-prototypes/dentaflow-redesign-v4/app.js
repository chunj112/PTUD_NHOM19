(() => {
  'use strict';
  const M = DentaModel;
  const shell = document.getElementById('shell');
  const panel = document.getElementById('panel');
  const confirm = document.getElementById('confirm');
  const notice = document.getElementById('notice');
  const key = 'dentaflow-redesign-v4';
  const emptyFilters = () => ({ date: '', status: '', type: '', phone: '' });
  let state = load();
  let ui = initial();
  let panelState = null;
  let confirmation = null;
  let timer;

  function initial() {
    return { role: 'dentist', view: 'queue', visit: null, queueStatus: '', queueDate: M.TODAY,
      cashGroup: 'all', cash: emptyFilters(), payment: null, consultPlan: null };
  }

  function load() {
    try {
      const cached = JSON.parse(localStorage.getItem(key));
      if (cached?.visits && cached?.invoices && cached?.plans && cached?.appointments) return cached;
    } catch { /* file:// can disallow local storage */ }
    return M.seed();
  }

  function persist() {
    try { localStorage.setItem(key, JSON.stringify(state)); }
    catch { /* the same tab can still continue the session */ }
  }

  const icons = {
    tooth: '<path d="M12 4c-5-3-9 0-9 4 0 3 2 5 2 8 .4 6 4 6 5 0 .4-2 1-3 2-3s1.6 1 2 3c1 6 4.6 6 5 0 0-3 2-5 2-8 0-4-4-7-9-4Z"/>',
    queue: '<path d="M4 6h16M4 12h16M4 18h10"/><circle cx="19" cy="18" r="1.5"/>',
    visit: '<rect x="5" y="3" width="14" height="18" rx="2"/><path d="M9 8h6m-3-3v6m-3 5h6"/>',
    bill: '<path d="M5 3v18l3-2 4 2 4-2 3 2V3l-3 2-4-2-4 2-3-2Z"/><path d="M8 9h8m-8 4h8m-8 4h4"/>',
    clock: '<circle cx="12" cy="12" r="8.5"/><path d="M12 7v5l3 2"/>',
    calendar: '<rect x="4" y="6" width="16" height="15" rx="2"/><path d="M8 3v6m8-6v6M4 11h16"/>',
    back: '<path d="m13 5-7 7 7 7M6 12h13"/>',
    next: '<path d="m10 6 6 6-6 6"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    close: '<path d="m6 6 12 12M6 18 18 6"/>',
    check: '<path d="m4 12 5 5L20 6"/>',
    folder: '<path d="M3 7a2 2 0 0 1 2-2h5l2 2h7a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2Z"/>',
    info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v5m0-8h.01"/>',
    warning: '<path d="M12 3 2.5 20h19L12 3Zm0 6v4m0 3h.01"/>',
    reset: '<path d="M4 10a8 8 0 1 1 2 8M4 4v6h6"/>',
    plan: '<rect x="3" y="4" width="7" height="6" rx="1"/><rect x="14" y="14" width="7" height="6" rx="1"/><path d="M10 7h7v7M7 10v7h7"/>'
  };
  const icon = name => `<svg class="icon" viewBox="0 0 24 24" aria-hidden="true">${icons[name] ?? ''}</svg>`;
  const escape = s => String(s ?? '').replace(/[&<>"']/g, ch =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[ch]);
  const data = (name, value) => value == null ? '' : ` data-${name}="${escape(value)}"`;
  const visit = () => M.getVisit(state, ui.visit);
  const patient = v => M.getPatient(state, v.patient);
  const nameOf = id => M.dv(id)?.name ?? '';
  const visitLabel = state => ({ waiting: 'Chờ khám', active: 'Đang khám', done: 'Đã khám' })[state];
  const planLabel = status => ({ draft: 'Bản nháp', pending: 'Chờ xác nhận chi phí', active: 'Đang điều trị',
    paused: 'Tạm dừng', done: 'Hoàn thành', cancelled: 'Đã hủy' })[status];
  const phaseLabel = status => ({ planned: 'Chưa thực hiện', active: 'Đang điều trị', done: 'Hoàn thành chuyên môn' })[status];
  const color = s => ['Đã khám', 'Đã thanh toán', 'Đã xác nhận', 'Đã tiếp nhận', 'Hoàn thành', 'Hoàn thành chuyên môn'].includes(s) ? 'ok'
    : ['Chờ khám', 'Chờ thanh toán', 'Chưa lập hóa đơn', 'Chờ đặt lịch', 'Chờ xác nhận chi phí'].includes(s) ? 'wait'
    : ['Đang khám', 'Đang điều trị','Đã đặt lịch'].includes(s) ? 'active' : ['Chờ Quản lý duyệt','Chờ chốt giá'].includes(s) ? 'warn' : '';
  const tag = s => `<span class="tag ${color(s)}">${escape(s)}</span>`;
  const btn = (label, action, opts = {}) =>
    `<button type="button" class="btn ${opts.cls ?? ''}" data-action="${action}"${data('id', opts.id)}${data('value', opts.value)}${opts.disabled ? ' disabled' : ''}>${opts.icon ? icon(opts.icon) : ''}${escape(label)}</button>`;
  const formButton = (label, disabled = false) =>
    `<button type="submit" class="btn primary"${disabled ? ' disabled' : ''}>${escape(label)}</button>`;
  const field = (label, control, hint = '') =>
    `<label class="field"><span>${escape(label)}</span>${control}${hint ? `<small>${escape(hint)}</small>` : ''}</label>`;
  const input = (name, value = '', options = '') =>
    `<input name="${name}" value="${escape(value)}" ${options}>`;
  const textarea = (name, value = '', rows = 2, options = '') =>
    `<textarea name="${name}" rows="${rows}" ${options}>${escape(value)}</textarea>`;
  const select = (name, options, value, attr = '') =>
    `<select name="${name}" ${attr}>${options.map(([id, caption]) =>
      `<option value="${escape(id)}"${String(id) === String(value) ? ' selected' : ''}>${escape(caption)}</option>`).join('')}</select>`;
  const serviceOptions = () => M.CATALOG.map(s => [s.id, s.name]);
  const card = (title, body, detail = '', action = '') => `<section class="card">
     <header class="card-head split"><div><h2>${escape(title)}</h2>${detail ? `<p class="sub">${escape(detail)}</p>` : ''}</div>${action}</header>
     ${body}</section>`;
  const empty = (title, sub, action = '') => `<div class="empty">${icon('folder')}<h3>${escape(title)}</h3>
    <p class="sub">${escape(sub)}</p>${action}</div>`;
  const alert = (text, type = '') => `<div class="alert ${type}">${icon(type === 'info' ? 'info' : 'warning')}<span>${escape(text)}</span></div>`;
  const dl = entries => `<dl class="dl">${entries.map(([n, val]) => `<dt>${escape(n)}</dt><dd>${escape(val || '—')}</dd>`).join('')}</dl>`;
  const headline = (title, body, extra = '') =>
    `<header class="page-head split"><div><h1>${escape(title)}</h1><p class="sub">${escape(body)}</p></div>${extra}</header>`;
  const metric = (label, value) => `<div class="metric"><small>${escape(label)}</small><strong>${escape(M.money(value))}</strong></div>`;
  const catalogChecks = selected => `<fieldset class="checks"><legend>Dịch vụ dự kiến</legend>${M.CATALOG.map(s =>
    `<label><input type="checkbox" name="planned" value="${s.id}"${selected.includes(s.id) ? ' checked' : ''}>${escape(s.name)}</label>`).join('')}</fieldset>`;

  function notify(message, error = false) {
    notice.textContent = message;
    notice.classList.toggle('error', error);
    notice.hidden = false;
    clearTimeout(timer);
    timer = setTimeout(() => { notice.hidden = true; }, 4000);
  }

  function attempt(action, success) {
    try {
      const output = action();
      persist();
      if (success) notify(success);
      return { ok: true, output };
    } catch (error) {
      const box = panel.open ? panel.querySelector('[data-error]') : document.querySelector('[data-error]');
      if (box) {
        box.textContent = error.message;
        box.hidden = false;
        box.scrollIntoView({ block: 'nearest' });
      }
      if (!panel.open || !box) notify(error.message, true);
      return { ok: false };
    }
  }

  function render() {
    const current = state.visits.find(v => v.status === 'active' && v.dentist === M.DENTIST);
    const d = ui.role === 'dentist', reception = ui.role === 'reception';
    const roleLabels = { dentist: 'Nha sĩ', reception: 'Lễ tân', cashier: 'Thu ngân' };
    const nav = (title, action, glyph, selected, disabled = false) =>
      `<button type="button" data-action="${action}"${selected ? ' aria-current="page"' : ''}${disabled ? ' disabled' : ''}>
        ${icon(glyph)}${escape(title)}</button>`;
    const path = { queue: 'Danh sách chờ khám', clinical: 'Khám hiện tại', review: 'Kiểm tra & hoàn tất',
      record: 'Phiếu đã khám', cash: 'Khoản cần thu', invoice: 'Chi tiết khoản thu',
      consultations: 'Chờ xác nhận chi phí', consult: 'Tư vấn & xác nhận', followups: 'Tái khám' }[ui.view];
    const roleChoice = (role, label) =>
      `<button type="button" data-action="role" data-value="${role}" aria-pressed="${ui.role === role}">${label}</button>`;
    const content = d
      ? ({ queue: queuePage, clinical: clinicalPage, review: reviewPage, record: recordPage })[ui.view]()
      : reception ? ({ consultations: consultationQueue, consult: consultationPage, followups: followupsPage })[ui.view]()
        : (ui.view === 'invoice' ? invoicePage() : cashierPage());
    shell.innerHTML = `<div class="app">
      <aside class="side">
        <div class="brand"><div class="brand-mark">${icon('tooth')}</div><div><strong>DentaFlow</strong><span>Phòng khám nha khoa</span></div></div>
        <div>
          <p class="side-label">${roleLabels[ui.role]}</p>
          <nav class="nav" aria-label="Chức năng chính">
            ${d ? nav('Danh sách chờ', 'queue', 'queue', ui.view === 'queue')
              + nav('Khám hiện tại', 'resume', 'visit', ['clinical', 'review'].includes(ui.view), !current)
              : reception ? nav('Xác nhận chi phí', 'consultations', 'plan', ui.view !== 'followups')
                + nav('Tái khám', 'followups', 'calendar', ui.view === 'followups')
              : nav('Khoản cần thu', 'cash-nav', 'bill', ui.cashGroup !== 'history')
              + nav('Lịch sử thanh toán', 'history-nav', 'clock', ui.cashGroup === 'history')}
          </nav>
        </div>
        <div class="side-footer"><small>Dữ liệu mô phỏng · ${M.date(M.TODAY)}</small>
          ${btn('Đặt lại dữ liệu demo', 'reset', { icon: 'reset', cls: 'slim' })}
        </div>
      </aside>
      <div class="shell-main">
        <header class="topbar"><p class="breadcrumb">${roleLabels[ui.role]} &nbsp;/&nbsp; <b>${escape(path)}</b></p>
          <div class="role-control"><span class="sub">Vai trò demo</span><div class="seg" aria-label="Chuyển vai trò">
            ${roleChoice('dentist', 'Nha sĩ')}${roleChoice('reception','Lễ tân')}${roleChoice('cashier', 'Thu ngân')}</div></div></header>
        <main id="main" class="wrap" tabindex="-1">${content}</main>
      </div></div>`;
    if (ui.view==='consult') syncAllocation();
  }

  function queuePage() {
    const todays = state.visits.filter(v => v.dentist === M.DENTIST && (!ui.queueDate || v.date === ui.queueDate));
    const count = status => todays.filter(v => v.status === status).length;
    const current = state.visits.find(v => v.status === 'active' && v.dentist === M.DENTIST);
    const rows = todays.filter(v => !ui.queueStatus || v.status === ui.queueStatus)
      .sort((a,b) => a.time.localeCompare(b.time));
    const table = rows.length ? `<div class="table-wrap"><table><thead><tr><th>STT</th><th>Bệnh nhân</th><th>Mã phiếu</th>
      <th>Lý do khám</th><th>Nha sĩ phụ trách</th><th>Trạng thái</th><th class="right">Hành động</th></tr></thead><tbody>
      ${rows.map(v => `<tr><td><span class="seq">${v.stt}</span></td><td><b>${escape(patient(v).name)}</b><small>${v.time} · ${M.date(v.date)}</small></td>
        <td class="num">${v.id}</td><td>${escape(v.reason)}</td><td>${escape(v.dentist)}</td><td>${tag(visitLabel(v.status))}</td>
        <td class="right">${btn(({ waiting: 'Bắt đầu khám', active: 'Tiếp tục khám', done: 'Xem phiếu' })[v.status], 'open-visit',
          { id: v.id, cls: (v.status === 'done' ? '' : 'primary ') + 'slim', disabled: v.status === 'waiting' && Boolean(current) })}</td></tr>`).join('')}
      </tbody></table></div>` : empty('Không có phiếu phù hợp', 'Đổi ngày hoặc trạng thái để xem các lượt khám khác.');
    return headline('Danh sách chờ khám', M.DENTIST + ' · Các phiếu được phân công')
      + `<div class="stack">
        <section class="hero" aria-label="Tổng quan lượt khám"><div><p class="hero-date">${icon('calendar')} ${ui.queueDate ? M.date(ui.queueDate) : 'Tất cả ngày'}</p>
        <h2>Lượt khám theo lịch tiếp nhận</h2><p>Chọn một phiếu để bắt đầu, tiếp tục hoặc xem kết quả.</p></div>
        <div class="stats">${['waiting','active','done'].map(s => `<div><b>${count(s)}</b><span>${visitLabel(s)}</span></div>`).join('')}</div></section>
        ${current ? `<div class="split work-info"><span>${icon('clock')} Lượt đang mở · <b>${escape(patient(current).name)} · ${current.id}</b></span>
          ${btn('Tiếp tục khám', 'resume', { cls: 'slim' })}</div>` : ''}
        ${card('Phiếu khám', `<div class="filters">
          ${field('Ngày khám', input('queueDate', ui.queueDate, 'type="date" data-filter="queue"'))}
          ${field('Trạng thái', select('queueStatus', [['','Tất cả'], ['waiting','Chờ khám'], ['active','Đang khám'], ['done','Đã khám']], ui.queueStatus, 'data-filter="queue"'))}
          ${btn('Xem mọi ngày', 'queue-all', { cls: 'slim' })}</div>${table}`)}
      </div>`;
  }

  function patientHeader(v) {
    const p = patient(v);
    const warning = [];
    if (p.allergies !== 'Chưa ghi nhận') warning.push('Dị ứng ' + p.allergies);
    if (p.risk !== 'Chưa ghi nhận') warning.push('Bệnh nền ' + p.risk);
    return `<section class="card patient-strip split"><div><div class="patient-name">
      <span class="seq">${v.stt}</span><h2>${escape(p.name)}</h2>${tag(visitLabel(v.status))}
      ${warning.length ? `<div class="patient-warning">${alert(warning.join(' · '))}</div>` : ''}
      </div><p class="sub patient-meta">${p.id} · ${v.id} · ${M.date(v.date)} · ${escape(v.reason)}</p>
      ${warning.length ? '' : `<p class="sub patient-meta">Dị ứng và bệnh nền chưa ghi nhận</p>`}</div>
      <div class="patient-side"><div class="cluster">${btn('Hồ sơ bệnh án', 'record-panel', { icon: 'folder', cls: 'slim' })}
      ${btn('Lịch sử khám', 'history-panel', { icon: 'clock', cls: 'slim' })}</div></div>
    </section>`;
  }

  function diagnosisBlock(v) {
    const d = M.diagnosis(v);
    return d.auto.length ? d.auto.map(escape).join('<br>') : '<span class="sub">Chưa có dòng tự sinh cho lượt này.</span>';
  }

  function serviceTable(v, editable) {
    if (!v.services.length) return empty('Chưa ghi dịch vụ', 'Dịch vụ đăng ký khi đặt lịch hiển thị ở phía trên.');
    return `<div class="table-wrap"><table><thead><tr><th>Dịch vụ</th><th class="right">SL</th>
      <th class="right">Đơn giá</th><th class="right">Tạm tính</th>${editable ? '<th class="right">Thao tác</th>' : ''}</tr></thead>
      <tbody>${v.services.map(s => {
        const location = s.teeth.length ? 'Răng ' + s.teeth.join(', ') : s.arch;
        const label = s.kind === 'included' ? 'Trong gói' : v.link ? 'Ngoài gói' : '';
        return `<tr><td><b>${escape(s.name)}</b>${location || label ? `<small>${escape([location,label].filter(Boolean).join(' · '))}</small>` : ''}
          ${s.note ? `<small>${escape(s.note)}</small>` : ''}</td><td class="right num">${s.quantity}</td>
          <td class="right num">${s.kind === 'included' ? 'Trong gói' : M.money(s.price)}</td>
          <td class="right num">${s.kind === 'included' ? '—' : M.money(s.price*s.quantity)}</td>
          ${editable ? `<td class="right"><div class="cluster" style="justify-content:flex-end">
            ${btn('Bỏ dịch vụ', 'remove-service', { id: s.id, cls: 'slim danger' })}</div></td>` : ''}</tr>`;
      }).join('')}</tbody></table></div>`;
  }

  function clinicalPage() {
    const v = visit();
    const linked = M.getPhase(state, v.link);
    const plan = M.getPlan(state, v.link?.plan);
    const plans = M.activePlans(state,v.patient);
    const currentPlan = plan ?? plans.find(p=>p.status==='active') ?? plans.find(p=>p.status!=='cancelled');
    const fee = M.total(v.services.filter(s => s.kind !== 'included'));
    return headline('Khám hiện tại', 'Ghi nhận lâm sàng và dịch vụ của lần khám này', btn('Danh sách chờ', 'queue', { icon: 'back' }))
      + `<div class="stack">
        ${patientHeader(v)}
        <div class="clinical-grid">
          ${card('Khám và chẩn đoán', `<div class="card-pad stack">
            ${field('Tình trạng lâm sàng', textarea('clinical', v.notes.clinical, 2, 'maxlength="2000" data-note placeholder="Triệu chứng và dấu hiệu khi khám"'))}
            ${field('Chẩn đoán nhập tay', textarea('manual', v.notes.manual, 2, 'maxlength="2000" data-note placeholder="Nhập nhận định của nha sĩ"'))}
            <div class="auto"><strong>Chẩn đoán · Bổ sung từ sơ đồ răng</strong><div id="auto-diagnosis" class="preserve">${diagnosisBlock(v)}</div></div>
            ${field('Ghi chú', textarea('note', v.notes.note, 2, 'maxlength="2000" data-note placeholder="Ví dụ hướng dẫn theo dõi sau khám"'))}
          </div>`, '', btn('Ghi nhận răng', 'findings', { icon: 'tooth', cls: 'slim' }))}
          <div class="stack">
            ${card('Dịch vụ lần khám', `<div class="card-pad stack service-list">
              <p class="planned"><b>Dự kiến khi đặt lịch</b> · ${escape(v.planned.length ? v.planned.map(nameOf).join(', ') : 'Chưa đăng ký')}</p>
              ${serviceTable(v, true)}
              <div class="total-line"><span>${linked ? 'Tạm tính ngoài gói' : 'Tạm tính dịch vụ'}</span><strong class="num">${M.money(fee)}</strong></div>
            </div>`, '', btn('Thêm dịch vụ', 'add-service', { cls: 'primary slim', icon: 'plus' }))}
            ${card('Phác đồ điều trị', `<div class="card-pad stack">
              ${linked ? `<div class="split"><div><b>${escape(plan.name)}</b><p class="sub">${escape(linked.name)}
                · ${plan.phases.filter(d=>d.status==='done').length}/${plan.phases.length} đợt hoàn thành</p></div>
                ${tag(v.completePhase ? 'Sẽ hoàn thành khi chốt lượt' : phaseLabel(linked.status))}</div>`
                : currentPlan ? `<div class="split"><div><b>${escape(currentPlan.name)}</b>
                  <p class="sub">${currentPlan.phases.filter(p=>p.status==='done').length}/${currentPlan.phases.length} đợt hoàn thành · Lượt này chưa liên kết</p>
                  </div>${tag(planLabel(currentPlan.status))}</div>` : '<p class="sub">Bệnh nhân chưa có phác đồ.</p>'}
            </div>`, '', btn(currentPlan ? 'Mở phác đồ' : 'Tạo phác đồ',
              currentPlan ? 'plans' : 'new-plan', { icon: 'plan', cls: 'slim' }))}
          </div>
        </div>
        <footer class="card action-foot pinned"><span class="sub" id="draft-state">${v.saved ? 'Đã lưu nháp' : 'Phiếu đang mở trong phiên demo'}</span>
          ${btn('Lưu nháp', 'save-draft')}${btn('Kiểm tra & hoàn tất', 'review', { cls: 'primary', icon: 'next' })}</footer>
      </div>`;
  }

  function reviewContent(v, readonly) {
    const d = M.diagnosis(v);
    const summary = M.preview(state, v);
    const inv = M.invoiceFor(state, v.id);
    const amount = inv ? M.total(inv.lines) : summary.amount;
    const plan = summary.plan;
    const prop = v.proposal;
    const phaseState = !summary.phase ? 'Chưa liên kết' : readonly
      ? (summary.phase.closingVisit === v.id ? 'Hoàn thành tại lượt này' : 'Đợt tiếp tục sau lượt này')
      : v.completePhase ? 'Sẽ hoàn thành khi chốt lượt' : 'Tiếp tục điều trị sau lượt này';
    const readClinical = `<div class="card-pad stack">${[
      ['Tình trạng lâm sàng', v.notes.clinical], ['Chẩn đoán', v.finalDiagnosis ?? d.full], ['Ghi chú', v.notes.note]
    ].map(([label,value]) => `<div><h3>${label}</h3><p class="preserve">${escape(value || 'Chưa ghi nhận')}</p></div>`).join('')}
      <div class="stack"><h3>Răng ghi nhận</h3>${Object.entries(v.findings).length
        ? dl(Object.entries(v.findings).map(([num,f]) => ['Răng ' + num, f.condition + (f.note ? ' · ' + f.note : '')]))
        : '<p class="sub">Lượt này chưa có ghi nhận răng.</p>'}</div></div>`;
    return `<div class="stack">
      ${patientHeader(v)}
      <div class="review-grid"><div class="stack">${card('Kết quả lâm sàng', readClinical)}
        ${card('Dịch vụ thực hiện', `<div class="card-pad service-list">${serviceTable(v, false)}</div>`)}
      </div><div class="stack">
        ${card('Đợt điều trị và khoản thu', `<div class="card-pad stack">
          ${dl([['Phác đồ', plan?.name], ['Đợt', summary.phase?.name], ['Tiến độ', phaseState],
            ['Dịch vụ tính riêng', M.money(M.total(v.services.filter(s => s.kind !== 'included')))]] )}
          ${summary.blocked ? alert('Đợt sẽ chờ chốt giá và phân bổ trước khi lập hóa đơn.') : ''}
          <div class="total-line"><span>${readonly ? 'Khoản thu của lượt' : 'Dự kiến cần thu'}</span>
          <strong class="num">${summary.blocked ? 'Chờ chốt giá' : M.money(amount)}</strong></div>
        </div>`)}
        ${card('Đề xuất tái khám', `<div class="card-pad stack">
          ${prop ? `<div class="cluster">${tag(prop.status)}</div>
          ${dl([['Thời gian', M.date(prop.from) + (prop.to ? ' – ' + M.date(prop.to) : '')],
            ['Dịch vụ', prop.planned.map(nameOf).join(', ')],
            ['Đợt liên quan', M.activePlans(state,v.patient).flatMap(p=>p.phases).find(p=>p.id===prop.phase)?.name],
            ['Lưu ý', prop.note]])}` : '<p class="sub">Chưa có đề xuất tái khám cho lượt này.</p>'}
          ${!readonly && prop ? '<p class="sub">Lễ tân sẽ kiểm tra giờ trống để đặt lịch chính thức.</p>' : ''}
        </div>`, '', readonly ? '' : btn(prop ? 'Sửa đề xuất' : 'Tạo đề xuất', 'proposal', { cls: 'slim', icon: 'calendar' }))}
      </div></div>
    </div>`;
  }

  function reviewPage() {
    return headline('Kiểm tra & hoàn tất', 'Rà soát chẩn đoán, dịch vụ, tiến độ điều trị và khoản thu trước khi chốt phiếu.')
      + reviewContent(visit(), false)
      + `<footer class="card action-foot pinned" style="margin-top:14px">
        ${btn('Quay lại chỉnh sửa', 'clinical', { icon: 'back' })}${btn('Hoàn tất khám', 'finish-visit', { cls: 'primary', icon: 'check' })}</footer>`;
  }

  function recordPage() {
    const v = visit();
    return headline('Phiếu đã khám', 'Kết quả của lần khám ' + v.id, btn('Danh sách chờ', 'queue', { icon: 'back' }))
      + reviewContent(v, true)
      + `<footer class="card action-foot" style="margin-top:14px">
        ${btn('Xem phác đồ', 'plans', { icon: 'plan' })}</footer>`;
  }

  function ledgerTable() {
    const { date, status, type, phone } = ui.cash;
    const rows = M.ledger(state).filter(row => {
      if (ui.cashGroup === 'history' ? !row.invoice?.paidOn : row.invoice?.paidOn) return false;
      if (['single', 'plan'].includes(ui.cashGroup) && row.type !== ui.cashGroup) return false;
      return (!date || date === row.v.date) && (!status || status === row.status)
        && (!type || type === row.type) && (!phone || patient(row.v).phone === phone.trim());
    });
    if (!rows.length) return empty('Không có khoản thu phù hợp', 'Thử đổi bộ lọc hoặc hoàn tất một lượt khám có khoản đến hạn.');
    return `<div class="table-wrap"><table><thead><tr><th>Mã phiếu khám</th><th>Bệnh nhân</th>
      <th>Loại khoản thu</th><th>Phác đồ / Đợt</th><th class="right">Số tiền</th><th>Trạng thái</th><th class="right">Hành động</th>
      </tr></thead><tbody>${rows.map(r => `<tr class="ledger-row" data-invoice-row="${r.v.id}"><td><b>${r.v.id}</b><small>${M.date(r.v.date)}</small></td>
      <td><b>${escape(patient(r.v).name)}</b><small>${escape(patient(r.v).phone)}</small></td>
      <td>${r.type === 'plan' ? 'Theo phác đồ' : r.plan ? 'Dịch vụ ngoài gói' : 'Khám lẻ'}</td>
      <td><span>${escape(r.plan?.name ?? '—')}</span>${r.phase ? `<small>${escape(r.phase.name)}</small>` : ''}</td>
      <td class="right num strong">${r.blocked ? 'Chưa xác định' : M.money(r.amount)}</td>
      <td>${tag(r.status)}</td><td class="right">${btn('Xem chi tiết', 'open-invoice', { id: r.v.id, cls: 'slim' })}</td></tr>`).join('')}
      </tbody></table></div>`;
  }

  function cashierPage() {
    const ledger = M.ledger(state);
    const pending = ledger.filter(x => !x.invoice?.paidOn);
    const sum = rows => rows.reduce((n,r) => n + (r.blocked ? 0 : r.amount), 0);
    const group = (value, label) => `<button type="button" data-action="cash-group" data-value="${value}"
      aria-pressed="${ui.cashGroup === value}">${label}</button>`;
    return headline('Thu ngân', 'Lập hóa đơn cho phiếu đã khám và xác nhận tiền thực nhận.')
      + `<div class="stack">
        <section class="card card-pad metrics" aria-label="Tổng quan thu ngân">
          ${metric('Khoản đã xác định chờ thu', sum(pending))}
          ${metric('Khám lẻ và phí ngoài gói', sum(pending.flatMap(r => r.blocked ? [] : r.lines
            .filter(l => l.kind !== 'phase').map(l => ({ amount: l.quantity*l.price })))))}
          ${metric('Khoản phác đồ chờ thu', sum(pending.flatMap(r => r.blocked ? [] : r.lines
            .filter(l => l.kind === 'phase').map(l => ({ amount: l.quantity*l.price })))))}
          ${metric('Đã thanh toán trong ngày demo', sum(ledger.filter(r => r.invoice?.paidOn === M.TODAY)))}
        </section>
        ${card(ui.cashGroup === 'history' ? 'Lịch sử đã thanh toán' : 'Danh sách khoản cần thu',
          `<div class="card-head"><div class="seg" aria-label="Nhóm khoản thu">${group('all','Tất cả chờ thu')}
          ${group('single','Khám lẻ')}${group('plan','Theo phác đồ')}${group('history','Đã thanh toán')}</div></div>
          <div class="filters">
          <form id="phone-filter" class="cluster wide" style="align-items:flex-end;flex-wrap:nowrap">
            ${field('SĐT bệnh nhân', input('phone',ui.cash.phone,'type="tel" inputmode="numeric" pattern="0[0-9]{9}" maxlength="10" placeholder="Nhập 10 số điện thoại"'))}
            <button class="btn slim" type="submit">Tìm kiếm</button>
          </form>
          ${field('Ngày khám', input('date',ui.cash.date,'type="date" data-filter="cash"'))}
          ${field('Trạng thái', select('status', [['','Tất cả'],['Chưa lập hóa đơn','Chưa lập hóa đơn'],
            ['Chờ thanh toán','Chờ thanh toán'],['Chờ chốt giá','Chờ chốt giá'],['Đã thanh toán','Đã thanh toán']],ui.cash.status,'data-filter="cash"'))}
          ${field('Loại khoản thu', select('type', [['','Tất cả'],['single','Khám lẻ / ngoài gói'],['plan','Theo phác đồ']],ui.cash.type,'data-filter="cash"'))}
          ${btn('Xóa lọc', 'clear-cash', { cls: 'slim' })}
          </div><div id="ledger-table">${ledgerTable()}</div>`)}
      </div>`;
  }

  function paymentPhaseList(plan) {
    return `<div class="phase-list">${plan.phases.map((d,i) => {
      const financial = M.phaseStatus(state,plan,d);
      return `<article class="phase phase-payment"><div class="cluster"><span class="phase-id">${i+1}</span>
        <h3>${escape(d.name)}</h3></div><div class="cluster">${tag(financial)}<b class="num">${M.money(d.allocation)}</b></div></article>`;
    }).join('')}</div>`;
  }

  function billingLines(lines) {
    if (!lines.length) return empty('Chưa có dòng hóa đơn', 'Khoản theo đợt cần đủ điều kiện trước khi lập hóa đơn.');
    return `<div class="table-wrap"><table><thead><tr><th>Khoản thu / Dịch vụ</th><th class="right">SL</th>
      <th class="right">Đơn giá</th><th class="right">Thành tiền</th></tr></thead><tbody>${lines.map(l =>
      `<tr><td><b>${escape(l.name)}</b><small>${l.kind === 'phase' ? 'Khoản theo đợt' : l.kind === 'extra' ? 'Dịch vụ ngoài gói' : 'Dịch vụ thực hiện'}${l.teeth?.length ? ' · Răng ' + l.teeth.join(', ') : ''}</small></td>
      <td class="right num">${l.quantity}</td><td class="right num">${M.money(l.price)}</td>
      <td class="right num strong">${M.money(l.quantity*l.price)}</td></tr>`).join('')}</tbody></table></div>`;
  }

  function paymentFields() {
    const r = M.ledger(state).find(x => x.v.id === ui.visit);
    if (!r?.invoice || r.invoice.paidOn) return '';
    const pay = ui.payment;
    return `${field('Phương thức thanh toán', select('method', [['cash','Tiền mặt'], ['transfer','Chuyển khoản']], pay.method))}
      ${pay.method === 'cash'
        ? field('Tiền khách đưa', input('received',pay.received,'type="text" inputmode="numeric" placeholder="Ví dụ 500.000" required'))
          + `<p id="change-due" class="sub"></p>`
        : `<div class="demo-account"><b>Thông tin chuyển khoản mô phỏng</b><p class="sub">Mã ${r.invoice.id} · ${M.money(r.amount)}</p></div>
          <label class="check"><input type="checkbox" name="verified"${pay.verified ? ' checked' : ''}> Đã đối chiếu và nhận đúng số tiền</label>`}
      <div class="alert error" role="alert" data-error hidden></div>
      ${formButton('Xác nhận thanh toán')}`;
  }

  function invoicePage() {
    const r = M.ledger(state).find(x => x.v.id === ui.visit);
    if (!r) return headline('Khoản thu không còn hiệu lực', 'Quay lại danh sách để cập nhật.', btn('Danh sách khoản thu','cash-back',{icon:'back'}));
    const p = patient(r.v);
    const inv = r.invoice;
    const visitInfo = card('Thông tin lượt khám', `<div class="card-pad stack">
        <h3>${escape(p.name)}</h3>${dl([['Bệnh nhân', p.id], ['SĐT', p.phone], ['Phiếu khám', r.v.id],
          ['Ngày khám', M.date(r.v.date)], ['Nha sĩ', r.v.dentist], ['Chẩn đoán',r.v.finalDiagnosis],['Mã hóa đơn', inv?.id]])}
      </div>`, '', tag(r.status));
    const bill = card('Chi tiết hóa đơn', `<div class="card-pad stack">
        ${billingLines(r.lines)}
        <div class="total-line"><b>${inv?.paidOn ? 'Đã thanh toán lần này' : 'Cần thu lần này'}</b>
        <strong class="num">${r.blocked ? 'Chờ chốt giá' : M.money(r.amount)}</strong></div>
        ${inv ? '' : r.blocked ? alert('Cần đối chiếu thỏa thuận của phác đồ trước khi lập hóa đơn.')
          : btn('Lập hóa đơn', 'issue', { id: r.v.id, cls: 'primary', icon: 'bill' })}
      </div>`);
    const payment = inv?.paidOn ? card('Biên nhận', `<div class="card-pad stack">
        ${alert('Hóa đơn đã được thanh toán đủ.', 'info')}
        ${dl([['Ngày thanh toán', M.date(inv.paidOn)], ['Phương thức', inv.method === 'cash' ? 'Tiền mặt' : 'Chuyển khoản'],
          ['Số tiền đã thu', M.money(r.amount)]])}</div>`)
      : inv ? card('Xác nhận tiền đã nhận', '<form class="card-pad stack" id="payment-form">' + paymentFields() + '</form>') : '';
    const planView = r.plan ? card('Tiến độ thanh toán phác đồ', `<div class="card-pad stack">
        <h3>${escape(r.plan.name)}</h3>
        <div class="cards-two metrics">${metric('Giá đã chốt', r.plan.price)}${metric('Đã thu theo gói', M.planTotals(state,r.plan).paid)}
          ${metric('Số dư toàn phác đồ', M.planTotals(state,r.plan).balance)}${metric('Đến hạn của phác đồ', M.planTotals(state,r.plan).due)}</div>
        ${paymentPhaseList(r.plan)}
      </div>`) : '';
    return headline('Chi tiết khoản thu', r.v.id + ' · ' + p.name, btn('Danh sách khoản thu','cash-back',{icon:'back'}))
      + `<div class="cash-grid"><div class="stack">${visitInfo}${planView}</div><div class="stack">${bill}${payment}</div></div>`;
  }

  function setPage(page) {
    ui.view = page;
    render();
    window.scrollTo(0, 0);
  }

  function panelMarkup(title, subtitle, content, actions) {
    return `<header class="dialog-head split"><div><h2 id="panel-title">${escape(title)}</h2>
      ${subtitle ? `<p class="sub">${escape(subtitle)}</p>` : ''}</div>
      <button class="btn iconbtn" type="button" data-action="close-panel" aria-label="Đóng">${icon('close')}</button></header>
      <div class="dialog-body stack">${content}<div class="alert error" data-error role="alert" hidden></div></div>
      <footer class="dialog-foot">${actions || btn('Đóng', 'close-panel')}</footer>`;
  }

  function openPanel(kind, options = {}) {
    panelState = { kind, ...options };
    renderPanel(false);
  }

  function renderPanel(preserve = true) {
    if (!panelState) return;
    const drawer = ['profile','history'].includes(panelState.kind);
    const oldPosition = panel.querySelector('.dialog-body')?.scrollTop ?? 0;
    const active = panel.contains(document.activeElement) ? document.activeElement : null;
    const focusAction = active?.dataset.action;
    const focusId = active?.dataset.id;
    panel.classList.toggle('drawer', drawer);
    panel.classList.toggle('wide', ['new-plan','plans'].includes(panelState.kind));
    panel.innerHTML = ({
      profile: profilePanel, history: historyPanel, findings: servicePanel, service: servicePanel,
      plans: planPanel, 'new-plan': newPlanPanel,
      proposal: proposalPanel, 'book-followup': bookFollowupPanel
    })[panelState.kind]();
    if (!panel.open) panel.showModal();
    else if (preserve) {
      panel.querySelector('.dialog-body').scrollTop = oldPosition;
      if (focusAction) [...panel.querySelectorAll('[data-action]')].find(item =>
        item.dataset.action === focusAction && item.dataset.id === focusId)?.focus({ preventScroll: true });
    } else {
      (panel.querySelector('input,select,textarea') || panel.querySelector('[data-action="close-panel"]'))
        ?.focus({preventScroll:true});
    }
  }

  function profilePanel() {
    const p = patient(visit());
    return panelMarkup('Hồ sơ bệnh án', p.name + ' · ' + p.id,
      alert('Thông tin tham khảo của bệnh nhân trong phiên demo.', 'info')
      + dl([['Ngày sinh',M.date(p.dob)],['SĐT',p.phone],['Dị ứng',p.allergies],['Bệnh nền',p.risk],['Tiền sử',p.history]]));
  }

  function historyPanel() {
    const v = visit();
    const rows = state.visits.filter(o => o.patient === v.patient && o.status === 'done' && o !== v)
      .sort((a,b) => b.date.localeCompare(a.date));
    return panelMarkup('Lịch sử khám', patient(v).name, rows.length ? rows.map(o =>
      `<article class="card card-pad stack"><div class="split"><div><h3>${escape(o.reason)}</h3>
        <p class="sub">${M.date(o.date)} · ${o.id}</p></div>${tag('Đã khám')}</div>
        ${dl([['Chẩn đoán',o.finalDiagnosis ?? M.diagnosis(o).full], ['Lâm sàng',o.notes.clinical],
          ['Dịch vụ',o.services.map(s => s.name).join(', ')]])}
        ${Object.keys(o.findings).length ? dl(Object.entries(o.findings).map(([n,f]) => ['Răng '+n,f.condition+(f.note?' · '+f.note:'')])) : ''}</article>`
    ).join('') : empty('Chưa có lượt khám trước đó', 'Các lượt hoàn tất sẽ xuất hiện tại đây.'));
  }

  function toothChart(v, p) {
    const arch = (label, numbers) => `<div><p class="section-label strong">${label}</p><div class="teeth" aria-label="${label}">${numbers.map(n => {
      const known = p.edits[n]?.condition ? p.edits[n] : v.findings[n] ?? M.priorFinding(state,v,n);
      return `<button type="button" class="tooth" data-action="tooth" data-id="${n}" aria-label="Răng ${n}"
        aria-pressed="${p.teeth.includes(n)}"${known ? ' data-known' : ''}${known ? ` title="${escape(known.condition)}"` : ''}>${icon('tooth')}${n}</button>`;
    }).join('')}</div></div>`;
    return `<div class="odontogram"><div class="split"><h3>Sơ đồ răng FDI</h3><small>Đánh dấu vàng · Đã có ghi nhận</small></div>
      ${arch('Hàm trên',M.UPPER)}${arch('Hàm dưới',M.LOWER)}</div>
      ${field('Răng / phạm vi',input('service-scope',scopeText(p.teeth),'readonly placeholder="Chọn răng trên sơ đồ"'))}`;
  }

  const scopeText = teeth => teeth.length ? 'Răng ' + [...teeth].sort((a,b) => a - b).join(', ') : '';

  function scopePicker(scope) {
    const selected = /^Răng \d{2}(, \d{2})*$/.test(scope) ? scope.slice(5).split(', ').map(Number) : [];
    const v = visit();
    return `<div class="scope-picker">
      ${field('Răng / phạm vi',input('scope',scope,'maxlength="160" placeholder="Chọn FDI hoặc nhập phạm vi"'))}
      <details><summary>Chọn FDI</summary>
        <div class="odontogram"><small>Màu vàng · Đã có ghi nhận</small>
          ${[M.UPPER,M.LOWER].map(row=>`<div class="teeth">${row.map(n=>`<button type="button" class="tooth"
            data-action="plan-tooth" data-id="${n}" aria-pressed="${selected.includes(n)}" aria-label="Răng ${n}"
            ${v.findings[n]||M.priorFinding(state,v,n)?'data-known':''}>${n}</button>`).join('')}</div>`).join('')}
        </div>
      </details>
    </div>`;
  }

  function toothFields(v, p, n) {
    const old = M.priorFinding(state,v,n);
    const current = v.findings[n];
    const entry = Object.hasOwn(p.edits,n) ? p.edits[n] : current;
    return `<div class="find-row"><div><h3>Răng ${n}</h3></div>
      ${field('Tình trạng lượt này', select('condition-'+n,[['','Chưa ghi nhận'], ...M.CONDITIONS.map(c => [c,c])],
        entry?.condition ?? '', `data-tooth-field="condition" data-tooth="${n}"`))}
      ${field('Ghi chú răng', input('note-'+n,entry?.note ?? '',`maxlength="300" data-tooth-field="note" data-tooth="${n}"`))}
      </div>${old ? `<p class="sub">Ghi nhận trước đây · ${escape(old.condition + (old.note ? ' — ' + old.note : ''))}</p>` : ''}`;
  }

  function servicePanel() {
    const p = panelState;
    const v = visit();
    const findingsOnly = p.kind === 'findings';
    const service = M.dv(p.catalog);
    const scope = service?.scope ?? 'none';
    const chart = findingsOnly || scope === 'teeth';
    const linked = M.getPhase(state, v.link);
    const hasPlan = M.activePlans(state,v.patient).some(plan => plan.status === 'active');
    const countByTooth = scope === 'teeth' && service?.unit === 'răng';
    const count = countByTooth ? p.teeth.length : Number(p.quantity) || 0;
    const amount = p.kindOfService === 'included' ? 'Trong gói'
      : hasPlan && !p.kindOfService ? 'Chọn nguồn tính phí' : M.money(count * (service?.price ?? 0));
    const options = findingsOnly ? '' : `<div class="fields-2">
      ${field('Dịch vụ', select('catalog', [['','Chọn dịch vụ'], ...M.CATALOG.map(s=>[s.id,s.name+' · '+M.money(s.price)+'/'+s.unit])],
        p.catalog, 'data-service-field="catalog"'))}
      ${hasPlan ? field('Nguồn tính phí', select('kindOfService', [['','Chọn nguồn tính phí'],['outside', 'Dịch vụ phát sinh ngoài gói'],
        ...(linked ? [['included','Thuộc đợt ' + linked.name]] : [])], p.kindOfService, 'data-service-field="kindOfService"'))
        : !service ? '' : field('Số lượng', input('quantity', count, 'type="number" min="1" max="32" data-service-field="quantity"'
          + (countByTooth ? ' readonly' : '')))}
      </div>
      ${service && hasPlan ? field('Số lượng', input('quantity',count, 'type="number" min="1" max="32" data-service-field="quantity"'
        + (countByTooth ? ' readonly' : ''))) : ''}
      ${scope.startsWith('arch') ? field('Phạm vi điều trị', select('arch',[['',scope === 'arch' ? 'Chọn phạm vi' : 'Không chỉ định'],
        ...M.ARCHES.map(a => [a,a])], p.arch,'data-service-field="arch"')) : ''}`;
    return panelMarkup(findingsOnly ? 'Ghi nhận tình trạng răng' : 'Thêm dịch vụ',
      patient(v).name + ' · ' + v.id,
      options + (chart ? toothChart(v,p) + p.teeth.map(n => toothFields(v,p,n)).join('') : '')
      + (findingsOnly || !service ? '' : field('Ghi chú dịch vụ', input('service-note',p.note,'maxlength="300" data-service-field="note"'))),
      (findingsOnly || !service ? '' : `<div class="estimate"><small>Tạm tính dịch vụ</small><strong class="num" id="service-amount">${amount}</strong></div>`)
        + btn('Đóng', 'close-panel') + btn(findingsOnly ? 'Lưu ghi nhận' : 'Thêm vào lượt khám',
          'save-service', { cls: 'primary', disabled: findingsOnly ? !p.teeth.length
            : !service || hasPlan && !p.kindOfService || (scope === 'teeth' && !p.teeth.length) || (scope === 'arch' && !p.arch) }));
  }

  function planPanel() {
    const v = visit();
    const list = M.activePlans(state,v.patient);
    const editable = v.status === 'active';
    const p = list.find(k => k.id === panelState.plan) ?? list.find(k => k.id === v.link?.plan) ?? list[0];
    panelState.plan = p?.id;
    if (!p) return panelMarkup('Phác đồ điều trị', patient(v).name,
      empty('Bệnh nhân chưa có phác đồ', 'Tạo phác đồ để theo dõi mục tiêu, tiến độ và nhiều lần đến khám.',
        editable ? btn('Tạo phác đồ', 'new-plan', { cls: 'primary', icon: 'plus' }) : ''));
    const totals = M.planTotals(state,p);
    const linked = editable && v.link?.plan === p.id ? M.getPhase(state,v.link) : null;
    const selected = p.phases.find(d=>d.id===panelState.phase) ?? linked ?? p.phases[0];
    panelState.phase = selected?.id;
    const canClose = p.status === 'active' && p.phases.length > 0 && p.phases.every(d => d.status === 'done');
    const primary = editable && p.status === 'draft'
      ? btn('Mở bản nháp','edit-plan',{cls:'primary'})
      : editable && p.status === 'active' && linked?.id === selected?.id && linked?.status === 'active'
        ? btn(v.completePhase ? 'Bỏ đánh dấu hoàn thành đợt' : 'Đánh dấu hoàn thành đợt', 'stage-phase',
          { value: v.completePhase ? 'undo' : 'mark', cls: v.completePhase ? '' : 'primary' })
        : editable && p.status === 'active' && selected?.status !== 'done' && !v.link
          ? btn('Bắt đầu đợt trong lượt này','link-phase',{id:selected.id,cls:'primary'})
        : canClose ? btn('Hoàn thành phác đồ','complete-plan',{cls:'primary'}) : '';
    const choices = editable ? [
      btn('Tạo phác đồ khác','new-plan'),
      ...(['draft','pending'].includes(p.status) ? [btn('Hủy phác đồ','plan-state',{value:'cancelled',cls:'danger'})] : []),
      ...(p.status==='active' && !linked ? [btn('Tạm dừng phác đồ','plan-state',{value:'paused'})] : []),
      ...(p.status==='paused' ? [btn('Tiếp tục điều trị','plan-state',{value:'active'})] : [])
    ] : [];
    return panelMarkup('Chi tiết phác đồ', patient(v).name,
      field('Chọn phác đồ', select('plan',list.map(k => [k.id,k.name+' · '+planLabel(k.status)]),p.id,'data-plan-select'))
        + `<div class="plan-overview split"><div><h3>${escape(p.name)}</h3>
          <p class="sub">${M.date(p.start)} – ${M.date(p.end)} · ${p.phases.filter(d=>d.status==='done').length}/${p.phases.length} đợt hoàn thành</p>
          <p>${escape(p.goal)}</p></div><div class="cluster">${tag(planLabel(p.status))}
          ${choices.length ? `<details class="more"><summary aria-label="Thao tác khác">⋯</summary>
          <div>${choices.join('')}</div></details>` : ''}</div></div>
          <div class="metrics">${metric('Giá đã chốt',p.price)}${metric('Đã thu',totals.paid)}
            ${metric('Số dư',totals.balance)}${metric('Đến hạn',totals.due)}</div>
          ${p.status==='pending' ? alert('Lễ tân đang chờ xác nhận thỏa thuận. Có thể hoàn tất khám lẻ trong lúc chờ.','info') : ''}
          ${linked ? alert('Đợt của lượt này · ' + linked.name + (v.completePhase ? ' · Sẽ hoàn thành khi chốt lượt' : ''), 'info') : ''}
          <div class="plan-timeline"><div class="phase-list" aria-label="Các đợt điều trị">
            ${p.phases.map((d,i)=>`<button type="button" class="phase phase-choice" data-action="select-phase"
              data-id="${d.id}" aria-pressed="${selected?.id===d.id}">
              <span class="phase-title"><b class="phase-id">${i+1}</b><b>${escape(d.name)}</b></span>
              <small>${escape(d.description || d.planned.map(nameOf).join(', '))}</small>
              <span class="cluster">${tag(phaseLabel(d.status))}${tag(phaseAppointment(d))}
              ${tag(M.phaseStatus(state,p,d))}</span></button>`).join('')}
            </div>${selected ? phaseDetails(p,selected) : ''}</div>`,
      btn('Đóng','close-panel') + primary);
  }

  function phaseAppointment(d) {
    const a = state.appointments.find(x=>x.id===d.appointment);
    if (a?.visitId || d.visits.length && d.appointment && !a) return 'Đã tiếp nhận';
    if (d.appointment) return 'Đã đặt lịch';
    return state.visits.some(v=>v.status==='done' && v.proposal?.phase===d.id && v.proposal.status==='Chờ đặt lịch')
      ? 'Chờ đặt lịch' : 'Chưa có lịch';
  }

  function phaseDetails(plan,d) {
    return `<section class="phase-inspector stack"><h3>${escape(d.name)}</h3>
      ${dl([['Dịch vụ',d.planned.map(nameOf).join(', ')],['Răng / phạm vi',d.scope || plan.scope],
        ['Thời lượng',d.minutes+' phút/buổi · '+(d.sessions??1)+' buổi dự kiến'],
        ['Khoảng thời gian',d.from || d.to ? M.date(d.from) + ' – ' + M.date(d.to) : 'Theo lịch của bệnh nhân'],
        ['Lịch hẹn',d.appointment],['Phiếu khám',d.visits.join(', ')],['Ghi chú',d.note],
        ['Chuyên môn',phaseLabel(d.status)],['Thanh toán',M.phaseStatus(state,plan,d)],['Phân bổ',M.money(d.allocation)]])}
      </section>`;
  }

  const blankPhase = () => ({ name:'', description:'', planned:[], scope:'', minutes:30, sessions:1,
    from:'', to:'', note:'', open:true });
  const newPlanData = () => ({ name:'', goal:'', diagnosis:M.diagnosis(visit()).full, scope:'', course:'',
    start:M.TODAY, end:'', phases:[blankPhase()] });

  function newPlanPanel() {
    const f = panelState.form;
    return panelMarkup(f.id?'Sửa bản nháp phác đồ':'Tạo phác đồ', patient(visit()).name,
      `<form id="new-plan-form" class="plan-form" novalidate>
        <section class="plan-meta stack"><h3>Thông tin phác đồ</h3>
          ${field('Tên phác đồ',input('name',f.name,'required maxlength="100" placeholder="Ví dụ Điều trị tủy răng 16"'))}
          ${field('Mục tiêu điều trị',textarea('goal',f.goal,2,'maxlength="1000"'))}
          ${field('Chẩn đoán liên quan',textarea('diagnosis',f.diagnosis,2,'maxlength="2000"'))}
          <div class="fields-2">${scopePicker(f.scope)}
          ${field('Nha sĩ phụ trách',input('dentist',M.DENTIST,'readonly'))}</div>
          <div class="fields-2">${field('Bắt đầu dự kiến',input('start',f.start,'type="date" required'))}
          ${field('Kết thúc dự kiến',input('end',f.end,'type="date" required'))}</div>
          ${field('Dịch vụ / gói chính',select('course',[['','Chọn gói từ danh mục'],...M.PACKAGES.map(p=>[p.id,p.name])],f.course,'required'))}
        </section>
        <section class="plan-editor stack">
          <div class="split"><div><h3>Các đợt điều trị</h3><p class="sub">Thứ tự bên dưới là thứ tự dự kiến thực hiện.</p></div>
          ${btn('Thêm đợt điều trị','add-phase',{icon:'plus',cls:'slim'})}</div>
          ${f.phases.map((row,i)=>phaseEditor(row,i,f.phases.length)).join('')}
        </section>
      </form>`,
      `<div class="plan-facts" id="plan-facts" aria-live="polite">${planFacts(f)}</div>`
        + btn('Hủy','close-panel') + '<button type="submit" class="btn" form="new-plan-form" value="draft">Lưu nháp</button>'
        + '<button type="submit" class="btn primary" form="new-plan-form" value="send">Lưu &amp; chuyển tư vấn chi phí</button>');
  }

  function planFacts(f) {
    const duration = f.phases.reduce((n,p)=>n+(Number(p.minutes)||0)*(Number(p.sessions)||0),0);
    const sessions = f.phases.reduce((n,p)=>n+(Number(p.sessions)||0),0);
    return `<div><small>Chi phí tham khảo từ danh mục</small><strong class="num">${M.money(M.pkg(f.course)?.price)}</strong></div>
      <div><small>Thời lượng dự kiến</small><strong>${duration} phút · ${sessions} buổi</strong></div>`;
  }

  function phaseEditor(row,i,n) {
    return `<details class="phase-editor" data-phase-editor="${i}"${row.open?' open':''}>
      <summary><span class="phase-title"><span class="phase-id">${i+1}</span>
        <b data-phase-title>${escape(row.name || 'Đợt ' + (i+1))}</b></span>
        <small>${escape(row.planned.map(nameOf).join(', ') || 'Chọn dịch vụ dự kiến')}</small></summary>
      <div class="phase-fields stack">
        ${field('Tên đợt',input('name',row.name,'maxlength="100"'))}
        ${field('Nội dung điều trị',textarea('description',row.description,2,'maxlength="1000"'))}
        ${catalogChecks(row.planned)}
        <div class="fields-2">${scopePicker(row.scope)}
         ${field('Số buổi dự kiến',input('sessions',row.sessions,'type="number" min="1" max="30"'))}</div>
        ${field('Thời lượng một buổi (phút)',input('minutes',row.minutes,'type="number" min="5" max="360"'))}
        <div class="fields-2">${field('Dự kiến từ ngày',input('from',row.from,'type="date"'))}
        ${field('Dự kiến đến ngày',input('to',row.to,'type="date"'))}</div>
        ${field('Ghi chú đợt',textarea('note',row.note,2,'maxlength="1000"'))}
        <div class="cluster">${btn('Lên', 'move-phase',{id:i,value:-1,disabled:i===0,cls:'slim'})}
          ${btn('Xuống','move-phase',{id:i,value:1,disabled:i===n-1,cls:'slim'})}
          ${btn('Xóa đợt','remove-phase',{id:i,disabled:n===1,cls:'slim danger'})}</div>
      </div></details>`;
  }

  function readPlanForm() {
    const form = panel.querySelector('#new-plan-form');
    const named = (section,n) => section.querySelector('[name="'+n+'"]').value;
    const f = { id:panelState.form.id, phases:[] };
    const meta = form.querySelector('.plan-meta');
    for (const n of ['name','goal','diagnosis','scope','start','end','course']) f[n] = named(meta,n);
    for (const section of form.querySelectorAll('[data-phase-editor]')) {
      const row = { open:section.open, planned:[...section.querySelectorAll('[name="planned"]:checked')].map(x=>x.value) };
      for (const n of ['name','description','scope','minutes','sessions','from','to','note']) row[n] = named(section,n);
      f.phases.push(row);
    }
    return f;
  }

  function proposalPanel() {
    const v = visit();
    const p = v.proposal;
    const phases = M.getNextPhases(state,v);
    const firstDay = v.date > M.TODAY ? v.date : M.TODAY;
    return panelMarkup('Đề xuất tái khám', patient(v).name,
      `<form id="proposal-form" class="stack">
      <div class="fields-2">${field('Ngày sớm nhất',input('from',p?.from || firstDay,'type="date" min="'+firstDay+'" required'))}
      ${field('Ngày muộn nhất (tùy chọn)',input('to',p?.to || '','type="date" min="'+firstDay+'"'))}</div>
      ${catalogChecks(p?.planned ?? [])}
      ${field('Đợt liên quan (tùy chọn)',select('phase',[['','Không liên kết đợt'],...phases.map(x => [x.phase.id,x.phase.name])],p?.phase ?? ''))}
      ${field('Lưu ý',textarea('note',p?.note || '',2,'maxlength="1000"'))}
      ${alert('Đề xuất được chuyển cho Lễ tân ở trạng thái Chờ đặt lịch.', 'info')}
      </form>`, btn('Đóng','close-panel') + '<button type="submit" class="btn primary" form="proposal-form">Lưu đề xuất</button>');
  }

  function consultationQueue() {
    const rows = state.plans.filter(p=>p.status==='pending');
    const priceStatus = p => p.estimate==null?'Chờ Quản lý duyệt':planLabel(p.status);
    return headline('Chờ xác nhận chi phí','Xem phác đồ Nha sĩ đã chuyển và ghi nhận thỏa thuận với bệnh nhân.')
      + card('Phác đồ cần tư vấn', rows.length ? `<div class="table-wrap"><table>
        <thead><tr><th>Bệnh nhân</th><th>Phác đồ</th><th>Nha sĩ</th><th>Số đợt</th>
          <th class="right">Giá tham khảo</th><th>Trạng thái</th><th class="right">Thao tác</th></tr></thead>
        <tbody>${rows.map(p=>{
          const person = M.getPatient(state,p.patient);
          return `<tr><td><b>${escape(person.name)}</b><small>${escape(person.phone)}</small></td>
            <td><b>${escape(p.name)}</b><small>${escape(p.id)}</small></td><td>${escape(p.dentist)}</td>
            <td>${p.phases.length}</td><td class="right num">${M.money(p.estimate)}</td><td>${tag(priceStatus(p))}</td>
            <td class="right">${btn('Tư vấn & xác nhận','consult',{id:p.id,cls:'slim'})}</td></tr>`;
        }).join('')}</tbody></table></div>` : empty('Chưa có phác đồ chờ tư vấn',
        'Phác đồ sẽ xuất hiện khi Nha sĩ chọn Lưu & chuyển tư vấn chi phí.'));
  }

  function consultationPage() {
    const p = M.getPlan(state,ui.consultPlan);
    const person = M.getPatient(state,p.patient);
    const course = M.pkg(p.course);
    const editable = p.status==='pending';
    const read = card('Thông tin chuyên môn',`<div class="card-pad stack"><h3>${escape(p.name)}</h3>
      ${dl([['Bệnh nhân',person.name],['SĐT',person.phone],['Mục tiêu',p.goal],['Chẩn đoán',p.diagnosis],
        ['Dịch vụ chính',course.name],['Răng / phạm vi',p.scope],
        ['Thời gian',M.date(p.start)+' – '+M.date(p.end)],['Nha sĩ',p.dentist]])}
      <ol class="consult-phases">${p.phases.map(d=>`<li><b>${escape(d.name)}</b><p class="sub">
        ${escape(d.planned.map(nameOf).join(', '))} · ${d.minutes} phút/buổi · ${d.sessions??1} buổi</p>
        ${d.description ? `<p>${escape(d.description)}</p>` : ''}</li>`).join('')}</ol>
      </div>`,'',tag('Chỉ đọc'));
    const price = card('Chính sách chi phí',`<div class="card-pad stack">
      ${dl([['Nguồn giá',p.estimate==null?'Chờ Quản lý duyệt':'Danh mục do Quản lý thiết lập'],
        ['Bao gồm',course.included.map(nameOf).join(', ')],['Ngoài gói','Các dịch vụ phát sinh tính riêng'],
        ['Chính sách phân bổ',course.policy],['Chính sách thu', 'Thu khi hoàn thành từng đợt và chốt phiếu của lượt đó.']])}
      ${p.estimate==null?alert('Chờ Quản lý duyệt giá trước khi xác nhận thỏa thuận.'):''}
      </div>`);
    const allocation = card('Phân bổ thanh toán',`<div class="card-pad stack">
      ${editable? `<div class="allocation-list">${p.phases.map((d,i)=>field('Đợt '+(i+1)+' · '+d.name,
        input(d.id,d.proposedAmount==null?'':currencyInput(d.proposedAmount),'inputmode="numeric" placeholder="Nhập số tiền" data-allocation'))).join('')}</div>
        <div class="split"><b>Tổng phân bổ</b><strong data-sum-allocation aria-live="polite" class="num"></strong></div>
        <p class="sub" data-delta-allocation aria-live="polite"></p>` : paymentPhaseList(p)}
      </div>`,'',editable?btn('Chia đều','split-price',{cls:'slim',disabled:p.estimate==null}):'');
    const agreement = card('Thỏa thuận điều trị', `<div class="card-pad stack">
      ${editable ? field('Ý kiến bệnh nhân',select('consent',[['no','Chưa đồng ý'],['yes','Đồng ý với thỏa thuận']],
          p.agreement?.consent?'yes':'no'))
        + field('Ghi chú thỏa thuận',textarea('note',p.agreement?.note??'',2,'maxlength="1000"'))
        : dl([['Ý kiến bệnh nhân','Đã đồng ý'],['Ghi chú',p.agreement?.note]])}
      ${dl([['Người xác nhận',p.agreement?.by || M.RECEPTIONIST],
        ['Ngày xác nhận',p.agreement?.signed ? M.date(p.agreement.signed) : 'Ghi khi xác nhận']])}
      </div>`, '', editable?'':tag('Đã xác nhận'));
    return headline('Tư vấn & xác nhận',person.name+' · '+p.id,btn('Danh sách chờ xác nhận','consultations',{icon:'back'}))
      + `<form id="consult-form" class="stack" data-plan="${p.id}">
        <div class="total-line consult-price"><b>${editable?'Giá liệu trình được áp dụng':'Tổng chi phí đã chốt'}</b>
          <strong class="num">${M.money(editable?p.estimate:p.price)}</strong></div>
        <div class="consult-grid"><div class="stack">${read}${price}</div>
        <div class="stack">${allocation}${agreement}</div></div>
        <div class="alert error" data-error role="alert" hidden></div>
        ${editable?`<footer class="card action-foot pinned">
          <button type="submit" class="btn" value="save">Lưu chưa xác nhận</button>
          <button type="submit" class="btn primary" value="confirm"${p.estimate==null?' disabled':''}>Xác nhận thỏa thuận</button></footer>`:''}
        </form>`;
  }

  function followupsPage() {
    const rows = state.visits.filter(v=>v.status==='done' && v.proposal?.status==='Chờ đặt lịch');
    const proposals = rows.length ? `<div class="table-wrap"><table><thead><tr><th>Bệnh nhân</th><th>Ngày đề xuất</th>
      <th>Dịch vụ / Đợt</th><th>Trạng thái</th><th class="right">Thao tác</th></tr></thead><tbody>${rows.map(v=>{
      const p = v.proposal, person = patient(v);
      const d = M.activePlans(state,v.patient).flatMap(k=>k.phases).find(d=>d.id===p.phase);
      return `<tr><td><b>${escape(person.name)}</b><small>${escape(person.phone)} · ${v.id}</small></td>
        <td>${M.date(p.from)}${p.to?' – '+M.date(p.to):''}</td>
        <td><b>${escape(p.planned.map(nameOf).join(', '))}</b><small>${escape(d?.name||'Khám lẻ')}${p.note?' · '+escape(p.note):''}</small></td>
        <td>${tag(p.status)}</td><td class="right">${btn('Chọn giờ trống','book-followup',{id:v.id,cls:'slim'})}</td></tr>`;
    }).join('')}</tbody></table></div>` : empty('Chưa có đề xuất chờ đặt lịch','Đề xuất được bàn giao sau khi Nha sĩ chốt lượt khám.');
    const appointments = state.appointments.length ? `<div class="table-wrap"><table><thead><tr><th>Lịch hẹn</th>
      <th>Bệnh nhân</th><th>Ngày và giờ</th><th>Trạng thái</th><th class="right">Thao tác</th></tr></thead><tbody>
      ${state.appointments.map(a=>`<tr><td><b>${a.id}</b></td><td>${escape(M.getPatient(state,a.patient).name)}</td>
        <td>${M.date(a.day)} · ${a.time} · ${a.duration} phút</td><td>${tag(a.visitId?'Đã tiếp nhận':'Đã đặt lịch')}</td>
        <td class="right">${a.visitId?escape(a.visitId):btn('Tiếp nhận mô phỏng','check-in',{id:a.id,cls:'slim'})}</td></tr>`).join('')}
      </tbody></table></div>` : empty('Chưa có lịch tái khám mới','Chọn một đề xuất để xếp giờ với bệnh nhân.');
    return headline('Tái khám','Xếp lịch từ đề xuất và tạo phiếu khi bệnh nhân đến.')
      + `<div class="stack">${card('Đề xuất chờ đặt lịch',proposals)}${card('Lịch tái khám đã đặt',appointments)}</div>`;
  }

  function bookFollowupPanel() {
    const v = M.getVisit(state,panelState.source);
    const p = v.proposal;
    const day = panelState.day;
    const times = M.slots(state,v.id,day);
    return panelMarkup('Đặt lịch tái khám',patient(v).name,`<form id="book-followup-form" class="stack">
      ${dl([['Nha sĩ',v.dentist],['Dịch vụ dự kiến',p.planned.map(nameOf).join(', ')],['Lưu ý',p.note]])}
      ${field('Ngày hẹn',input('day',day,'type="date" min="'+p.from+'"'+(p.to?' max="'+p.to+'"':'')+' required'))}
      ${field('Giờ trống trong ca mô phỏng',select('time',times.map(t=>[t,t]),times[0]??'','required'))}
      ${times.length?'':alert('Không còn khung giờ đủ thời lượng trong ngày đã chọn.')}
      </form>`,btn('Hủy','close-panel')+`<button type="submit" form="book-followup-form" class="btn primary"${times.length?'':' disabled'}>Xác nhận đặt lịch</button>`);
  }

  function closePanel() {
    if (panel.open) panel.close();
    panelState = null;
  }

  function ask(title, body, label, action) {
    confirmation = action;
    confirm.innerHTML = `<header class="dialog-head"><h2 id="confirm-title">${escape(title)}</h2></header>
      <div class="dialog-body"><p>${escape(body)}</p></div><footer class="dialog-foot">
      ${btn('Quay lại', 'cancel-confirm')}${btn(label, 'confirm-action', { cls:'primary' })}</footer>`;
    confirm.showModal();
  }

  function openService(kind) {
    const hasPlan = M.activePlans(state,visit().patient).some(plan => plan.status === 'active');
    openPanel(kind, {
      catalog: '', teeth: [], edits: {}, arch: '', quantity: 1, note: '',
      kindOfService: hasPlan ? '' : 'outside'
    });
  }

  const go = (action, message, next = render) => {
    const result = attempt(action,message);
    if (result.ok) next(result.output);
  };
  const r = () => ui.role;
  const v = () => ui.visit;
  const currentPlan = () => panelState?.plan;

  const actions = {
    role(el) {
      if (el.dataset.value === r()) return;
      closePanel();
      const role = el.dataset.value;
      ui = { ...initial(), role, view: {dentist:'queue',reception:'consultations',cashier:'cash'}[role] };
      if (role==='dentist') {
        const next = state.appointments.findLast(a=>M.getVisit(state,a.visitId)?.status==='waiting');
        if (next) ui.queueDate = next.day;
      }
      setPage(ui.view);
    },
    reset() {
      ask('Đặt lại dữ liệu demo?', 'Thao tác khôi phục ba bệnh nhân mẫu, phác đồ 24 triệu và hai hóa đơn đã thanh toán.',
        'Đặt lại dữ liệu demo', () => {
          closePanel(); state = M.seed(); ui = initial(); persist(); setPage('queue'); notify('Đã đặt lại dữ liệu demo.');
        });
    },
    queue() { setPage('queue'); },
    'queue-all'() { ui.queueDate = ''; setPage('queue'); },
    'open-visit'(el) {
      const id = el.dataset.id;
      const visit = M.getVisit(state,id);
      if (!visit || visit.dentist !== M.DENTIST) { notify('Phiếu không thuộc nha sĩ phụ trách.',true); return; }
      if (visit.status === 'waiting' && !attempt(() => M.startVisit(state,r(),id)).ok) return;
      ui.visit = id;
      setPage(visit.status === 'done' ? 'record' : 'clinical');
    },
    resume() {
      const row = state.visits.find(p => p.status === 'active' && p.dentist === M.DENTIST);
      if (row) { ui.visit = row.id; setPage('clinical'); }
    },
    'record-panel'() { openPanel('profile'); },
    'history-panel'() { openPanel('history'); },
    clinical() { setPage('clinical'); },
    'save-draft'() { go(() => M.saveDraft(state,r(),v()),'Đã lưu nháp lượt khám.'); },
    findings() { openService('findings'); },
    'add-service'() { openService('service'); },
    'remove-service'(el) {
      go(() => M.removeService(state,r(),v(),el.dataset.id), 'Đã bỏ dịch vụ. Ghi nhận răng vẫn được lưu.');
    },
    tooth(el) {
      const n = Number(el.dataset.id);
      const p = panelState;
      if (p.teeth.includes(n)) {
        p.teeth = p.teeth.filter(item=>item !== n);
        delete p.edits[n];
      } else p.teeth.push(n);
      renderPanel();
    },
    'save-service'() {
      const p = panelState;
      const action = p.kind === 'findings' ? () => M.saveFindings(state,r(),v(),p.edits)
        : () => M.saveService(state,r(),v(),{ ...p, kind:p.kindOfService });
      go(action,p.kind === 'findings' ? 'Đã lưu ghi nhận răng.' : 'Đã lưu dịch vụ của lượt khám.',
        () => { closePanel(); render(); });
    },
    plans() { openPanel('plans',{plan:currentPlan()}); },
    'new-plan'() { openPanel('new-plan',{form:newPlanData()}); },
    'plan-tooth'(el) {
      el.setAttribute('aria-pressed',String(el.getAttribute('aria-pressed') !== 'true'));
      const goc = el.closest('.scope-picker');
      goc.querySelector('[name="scope"]').value = scopeText([...goc.querySelectorAll('.tooth[aria-pressed="true"]')]
        .map(n=>Number(n.dataset.id)));
    },
    'edit-plan'() {
      const p = M.getPlan(state,currentPlan());
      openPanel('new-plan',{form:{...p,phases:p.phases.map((row,i)=>({...row,open:i===0}))}});
    },
    'add-phase'() {
      const form = readPlanForm();
      form.phases = [...form.phases.map(d=>({...d,open:false})),blankPhase()];
      panelState.form = form;
      renderPanel();
      panel.querySelector('[data-phase-editor]:last-child [name="name"]')?.focus();
    },
    'remove-phase'(el) {
      const form = readPlanForm();
      form.phases.splice(Number(el.dataset.id),1);
      panelState.form = form;
      renderPanel();
    },
    'move-phase'(el) {
      const form = readPlanForm();
      const a = Number(el.dataset.id), b = a + Number(el.dataset.value);
      [form.phases[a],form.phases[b]] = [form.phases[b],form.phases[a]];
      panelState.form = form;
      renderPanel();
    },
    'select-phase'(el) {
      panelState.phase = el.dataset.id;
      renderPanel();
    },
    'plan-state'(el) {
      const labels = {paused:'Tạm dừng phác đồ',active:'Tiếp tục điều trị',cancelled:'Hủy phác đồ'};
      const target = el.dataset.value;
      ask(labels[target]+'?', 'Hệ thống giữ lại nội dung phác đồ và lịch sử đã ghi.',
        labels[target],()=>go(()=>M.setPlanState(state,r(),v(),currentPlan(),target),null,()=>{render(); renderPanel();}));
    },
    'link-phase'(el) {
      go(() => M.linkPhase(state,r(),v(),currentPlan(),el.dataset.id),'Đã liên kết đợt với lượt khám.',()=>{ render(); renderPanel(); });
    },
    'stage-phase'(el) {
      go(() => M.stageCompletion(state,r(),v(),el.dataset.value === 'mark'),null,()=>{ render(); renderPanel(); });
    },
    'complete-plan'() {
      ask('Hoàn thành phác đồ?', 'Các đợt đã hoàn thành chuyên môn. Trạng thái thanh toán của từng khoản vẫn được theo dõi riêng.',
        'Hoàn thành phác đồ', () => go(() => M.finishPlan(state,r(),v(),currentPlan()),'Đã hoàn thành phác đồ.',
          ()=>{ render(); renderPanel(); }));
    },
    review() { setPage('review'); },
    proposal() { openPanel('proposal'); },
    'finish-visit'() {
      const summary = M.preview(state,visit());
      const note = visit().completePhase ? ' Lượt này sẽ ghi nhận hoàn thành đợt đã đánh dấu.' : '';
      ask('Hoàn tất phiếu khám?', (summary.amount || summary.blocked
        ? 'Sau khi chốt phiếu, khoản thu của lượt sẽ xuất hiện ở Thu ngân.'
        : 'Lượt khám này không phát sinh khoản phải thu.') + note,
      'Hoàn tất khám', () => go(() => M.finishVisit(state,r(),v()),'Đã hoàn tất khám.', () => setPage('queue')));
    },
    consultations() { setPage('consultations'); },
    consult(el) {
      ui.consultPlan = el.dataset.id;
      setPage('consult');
    },
    'split-price'() {
      const p = M.getPlan(state,ui.consultPlan);
      const fields = [...document.querySelectorAll('[data-allocation]')];
      const base = Math.floor(p.estimate / fields.length);
      fields.forEach((input,i)=>{input.value = currencyInput(i===fields.length-1 ? p.estimate-base*i : base);});
      syncAllocation();
    },
    followups() { setPage('followups'); },
    'book-followup'(el) {
      const p = M.getVisit(state,el.dataset.id).proposal;
      openPanel('book-followup',{source:el.dataset.id,day:p.from});
    },
    'check-in'(el) {
      go(()=>M.checkIn(state,r(),el.dataset.id),'Đã tạo phiếu khám mới.',()=>setPage('followups'));
    },
    'cash-nav'() { ui.cashGroup = 'all'; ui.cash = emptyFilters(); setPage('cash'); },
    'history-nav'() { ui.cashGroup = 'history'; ui.cash = emptyFilters(); setPage('cash'); },
    'cash-back'() { setPage('cash'); },
    'cash-group'(el) { ui.cashGroup = el.dataset.value; ui.cash.status = ''; ui.cash.type = ''; setPage('cash'); },
    'clear-cash'() { ui.cash = emptyFilters(); render(); },
    'open-invoice'(el) { ui.visit = el.dataset.id; ui.payment = {method:'cash',received:'',verified:false}; setPage('invoice'); },
    issue(el) { go(() => M.issueInvoice(state,r(),el.dataset.id),'Đã lập hóa đơn chờ thanh toán.'); },
    'close-panel'() { closePanel(); },
    'cancel-confirm'() { confirm.close(); confirmation = null; },
    'confirm-action'() {
      const confirmed = confirmation;
      confirm.close();
      confirmation = null;
      if (confirmed) confirmed();
    }
  };

  document.addEventListener('click', event => {
    const el = event.target.closest('button[data-action]');
    if (el && !el.disabled) actions[el.dataset.action]?.(el);
    else if (!el) event.target.closest('[data-invoice-row]')?.querySelector('button[data-action="open-invoice"]')?.click();
  });

  function currencyInput(value) {
    return new Intl.NumberFormat('vi-VN').format(value);
  }

  function readCurrency(s) {
    const digits = s.trim().replace(/[. ,]/g,'');
    return /^\d+$/.test(digits) ? Number(digits) : NaN;
  }

  function syncAllocation() {
    const form = document.getElementById('consult-form');
    const totalLabel = form?.querySelector('[data-sum-allocation]');
    if (!totalLabel) return;
    const p = M.getPlan(state,form.dataset.plan);
    const values = [...form.querySelectorAll('[data-allocation]')].map(i=>i.value.trim()?readCurrency(i.value):0);
    const total = values.reduce((n,x)=>n+x,0);
    totalLabel.textContent = Number.isFinite(total) ? M.money(total) : 'Số tiền chưa hợp lệ';
    const status = form.querySelector('[data-delta-allocation]');
    const delta = p.estimate-total;
    status.textContent = p.estimate==null ? 'Đang chờ Quản lý duyệt giá.'
      : !Number.isFinite(total) ? 'Nhập số nguyên VND vào các đợt.'
      : delta===0 ? 'Tổng phân bổ khớp giá áp dụng.'
      : (delta>0?'Còn thiếu ':'Đang vượt ') + M.money(Math.abs(delta));
  }

  function syncChange() {
    const line = document.getElementById('change-due');
    if (!line) return;
    const amount = M.total(M.invoiceFor(state,v()).lines);
    const receive = readCurrency(ui.payment.received);
    line.textContent = !Number.isFinite(receive) ? 'Tiền thừa sẽ hiển thị khi nhập số tiền.'
      : receive < amount ? 'Còn thiếu ' + M.money(amount-receive) : 'Tiền thừa ' + M.money(receive-amount);
  }

  document.addEventListener('input', event => {
    const t = event.target;
    if (t.form?.id==='new-plan-form') {
      const section = t.closest('[data-phase-editor]');
      if (section && t.name==='name')
        section.querySelector('[data-phase-title]').textContent = t.value.trim() || 'Đợt '+(Number(section.dataset.phaseEditor)+1);
      if (['minutes','sessions','course'].includes(t.name)) panel.querySelector('#plan-facts').innerHTML = planFacts(readPlanForm());
    }
    if (t.hasAttribute('data-allocation')) syncAllocation();
    if (t.hasAttribute('data-note')) {
      attempt(() => M.updateNotes(state,r(),v(),t.name,t.value));
      document.getElementById('draft-state').textContent = 'Đã sửa · Có thể lưu nháp';
      if (t.name === 'manual') document.getElementById('auto-diagnosis').innerHTML = diagnosisBlock(visit());
    }
    if (panelState && t.dataset.toothField) {
      const n = t.dataset.tooth;
      const row = panelState.edits[n] ?? { ...visit().findings[n] };
      const section = t.closest('.find-row');
      row.condition = section.querySelector('[data-tooth-field="condition"]').value;
      row.note = section.querySelector('[data-tooth-field="note"]').value;
      panelState.edits[n] = row;
      const tooth = panel.querySelector('[data-action="tooth"][data-id="'+n+'"]');
      tooth.toggleAttribute('data-known',Boolean(row.condition || visit().findings[n]
        || M.priorFinding(state,visit(),Number(n))));
    }
    if (panelState && t.dataset.serviceField && t.tagName === 'INPUT') {
      const p = panelState;
      p[t.dataset.serviceField] = t.value;
      if (t.name === 'quantity') {
        const dv = M.dv(p.catalog);
        const price = dv.price;
        panel.querySelector('#service-amount').textContent = p.kindOfService === 'included'
          ? 'Trong gói' : M.money((Number(t.value) || 0)*price);
      }
    }
    if (t.name === 'received' && t.form?.id === 'payment-form') {
      ui.payment.received = t.value;
      syncChange();
    }
  });

  document.addEventListener('change', event => {
    const t = event.target;
    if (t.dataset.filter === 'queue') { ui[t.name] = t.value; render(); }
    if (t.dataset.filter === 'cash') {
      ui.cash[t.name] = t.value;
      document.getElementById('ledger-table').innerHTML = ledgerTable();
    }
    if (panelState && t.dataset.serviceField && t.tagName === 'SELECT') {
      const p = panelState;
      p[t.dataset.serviceField] = t.value;
      if (t.name === 'catalog') { p.teeth = []; p.edits = {}; p.arch = ''; p.quantity = 1; }
      renderPanel();
      const updated = panel.querySelector('[name="'+t.name+'"]');
      if (updated) updated.focus({preventScroll:true});
    }
    if (panelState && t.hasAttribute('data-plan-select')) { panelState.plan = t.value; renderPanel(); }
    if (t.form?.id==='new-plan-form' && t.name==='course')
      panel.querySelector('#plan-facts').innerHTML = planFacts(readPlanForm());
    if (t.form?.id==='book-followup-form' && t.name==='day') { panelState.day = t.value; renderPanel(); }
    if (t.form?.id === 'payment-form') {
      if (t.name === 'method') { ui.payment.method = t.value; ui.payment.verified = false; t.form.innerHTML = paymentFields(); syncChange(); }
      if (t.name === 'verified') ui.payment.verified = t.checked;
    }
  });

  document.addEventListener('submit', event => {
    const form = event.target;
    const values = new FormData(form);
    event.preventDefault();
    switch (form.id) {
      case 'phone-filter':
        ui.cash.phone = String(values.get('phone')).trim();
        document.getElementById('ledger-table').innerHTML = ledgerTable();
        break;
      case 'new-plan-form': {
        const send = event.submitter?.value==='send';
        go(() => M.savePlan(state,r(),v(),readPlanForm(),send),
          send?'Đã chuyển phác đồ sang Lễ tân.':'Đã lưu phác đồ cùng các đợt.',
          plan => { render(); openPanel('plans',{plan:plan.id}); });
        break;
      }
      case 'proposal-form':
        go(() => M.saveProposal(state,r(),v(),{ ...Object.fromEntries(values),planned:values.getAll('planned') }),
          'Đã lưu đề xuất chờ đặt lịch.', () => { closePanel(); render(); });
        break;
      case 'book-followup-form':
        go(()=>M.proposeToAppointment(state,r(),panelState.source,String(values.get('day')),String(values.get('time'))),
          'Đã đặt lịch tái khám.',()=>{closePanel();render();});
        break;
      case 'consult-form': {
        const p = M.getPlan(state,form.dataset.plan);
        const allocation = Object.fromEntries(p.phases.map(d=>{
          const n = String(values.get(d.id)??'').trim();
          return [d.id,n ? readCurrency(n) : null];
        }));
        const confirm = event.submitter?.value==='confirm';
        go(()=>M.consult(state,r(),p.id,{allocation,consent:values.get('consent')==='yes',note:values.get('note')},confirm),
          confirm?'Đã xác nhận thỏa thuận và kích hoạt phác đồ.':'Đã lưu kết quả tư vấn. Phác đồ vẫn chờ xác nhận.');
        break;
      }
      case 'payment-form': {
        const invoice = M.invoiceFor(state,v());
        const method = ui.payment.method;
        const amount = M.total(invoice.lines);
        const received = method === 'cash' ? readCurrency(ui.payment.received) : amount;
        go(() => M.payInvoice(state,r(),invoice.id,method,received,ui.payment.verified),'Đã thanh toán ' + invoice.id + '.');
        break;
      }
    }
  });

  panel.addEventListener('cancel', () => { panelState = null; });
  confirm.addEventListener('cancel', () => { confirmation = null; });
  render();
})();
