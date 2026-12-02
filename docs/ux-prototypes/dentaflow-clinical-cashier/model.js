(function (root) {
  'use strict';

  const TODAY = '2026-11-30';
  const DENTIST = 'BS Nguyễn Minh Khang';
  const CATALOG = [
    { id: 'exam', name: 'Khám tổng quát', price: 150000, minutes: 15, unit: 'lần', scope: 'none' },
    { id: 'scaling', name: 'Lấy cao răng', price: 250000, minutes: 30, unit: 'lần', scope: 'archOptional' },
    { id: 'fill', name: 'Trám răng', price: 350000, minutes: 30, unit: 'răng', scope: 'teeth' },
    { id: 'extract', name: 'Nhổ răng', price: 650000, minutes: 45, unit: 'răng', scope: 'teeth' },
    { id: 'root', name: 'Điều trị tủy', price: 1200000, minutes: 90, unit: 'răng', scope: 'teeth' },
    { id: 'ortho', name: 'Chỉnh nha', price: 1800000, minutes: 45, unit: 'lần', scope: 'arch' }
  ];
  const UPPER = [18, 17, 16, 15, 14, 13, 12, 11, 21, 22, 23, 24, 25, 26, 27, 28];
  const LOWER = [48, 47, 46, 45, 44, 43, 42, 41, 31, 32, 33, 34, 35, 36, 37, 38];
  const CONDITIONS = ['Bình thường', 'Sâu răng', 'Răng mẻ', 'Mòn răng', 'Viêm tủy', 'Lung lay', 'Mất răng'];
  const ARCHES = ['Hàm trên', 'Hàm dưới', 'Hai hàm'];
  const money = value => value == null ? 'Chưa xác định' : new Intl.NumberFormat('vi-VN').format(value) + ' ₫';
  const date = iso => iso ? iso.split('-').reverse().join('/') : '—';
  const dv = id => CATALOG.find(item => item.id === id);
  const clean = value => String(value ?? '').trim();
  const requireThat = (ok, message) => { if (!ok) throw new Error(message); };
  const sum = items => items.reduce((a, b) => a + b, 0);
  const unique = items => [...new Set(items)];
  const isMoney = value => Number.isSafeInteger(value) && value > 0 && value <= 1000000000;

  function visit(id, stt, patient, time, reason, planned = [], extra = {}) {
    return {
      id, stt, patient, time, date: TODAY, reason, dentist: DENTIST, status: 'waiting', planned,
      notes: { clinical: '', manual: '', note: '' }, findings: {}, services: [], link: null, completePhase: false,
      proposal: null, saved: false, ...extra
    };
  }

  function seed() {
    const patient = (id, name, phone, dob, allergies, risk, history) =>
      ({ id, name, phone, dob, allergies, risk, history });
    const patients = [
      patient('BN26110021', 'Trần Minh An', '0900000021', '1994-05-18', 'Chưa ghi nhận', 'Chưa ghi nhận',
        'Tái khám vệ sinh răng định kỳ.'),
      patient('BN26110022', 'Nguyễn Thảo Vy', '0900000022', '1998-11-12', 'Penicillin', 'Chưa ghi nhận',
        'Từng trám răng 36. Bệnh nhân báo ê khi ăn lạnh.'),
      patient('BN26110023', 'Lê Hoàng Nam', '0900000023', '2001-08-23', 'Chưa ghi nhận', 'Hen phế quản',
        'Đang theo dõi chỉnh nha hai hàm.')
    ];
    const phases = [
      { id: 'D1', name: 'Gắn khí cụ', description: 'Gắn mắc cài hai hàm và hướng dẫn chăm sóc.', planned: ['ortho'], minutes: 60,
        status: 'done', allocation: 6000000, visits: ['PK-091'], closingVisit: 'PK-091', appointment: 'LH-0921' },
      { id: 'D2', name: 'Cân chỉnh ban đầu', description: 'Theo dõi đáp ứng và thay dây cung.', planned: ['ortho'], minutes: 45,
        status: 'done', allocation: 6000000, visits: ['PK-098'], closingVisit: 'PK-098', appointment: 'LH-1026' },
      { id: 'D3', name: 'Tinh chỉnh khớp cắn', description: 'Theo dõi độ khít và điều chỉnh khớp cắn qua nhiều lần đến.', planned: ['ortho'],
        minutes: 45, status: 'active', allocation: 6000000, visits: [], closingVisit: null, appointment: 'LH-1130' },
      { id: 'D4', name: 'Tháo mắc cài & duy trì', description: 'Tháo khí cụ và hướng dẫn mang hàm duy trì.', planned: ['ortho'], minutes: 60,
        status: 'planned', allocation: 6000000, visits: [], closingVisit: null, appointment: null }
    ];
    const link = phase => ({ plan: 'PD-024', phase });
    const oldVisit = (id, stt, day, phase, note) =>
      visit(id, stt, patients[2].id, '09:00', note, ['ortho'], {
        date: day, status: 'done', link: link(phase), notes: { clinical: note, manual: '', note: '' }
      });
    const originalInvoice = (id, visitId, phase, day) => ({
      id, visitId, patient: patients[2].id, at: day, paidOn: day, method: 'transfer', received: 6000000,
      lines: [{ key: 'PD-024/' + phase, name: phases.find(p => p.id === phase).name, kind: 'phase', quantity: 1, price: 6000000 }]
    });
    return {
      sequence: 120,
      patients,
      plans: [{ id: 'PD-024', patient: patients[2].id, name: 'Chỉnh nha hai hàm',
        goal: 'Cải thiện khớp cắn và sắp đều răng.', start: '2026-09-21', end: '2027-03-31',
        status: 'active', price: 24000000, phases }],
      visits: [
        visit('PK-101', '021', patients[0].id, '08:15', 'Vệ sinh răng định kỳ', ['scaling']),
        visit('PK-102', '022', patients[1].id, '08:30', 'Ê buốt khi ăn lạnh', ['fill']),
        visit('PK-103', '023', patients[2].id, '08:45', 'Tái khám chỉnh nha', ['ortho'], { link: link('D3') }),
        visit('PK-089', '007', patients[0].id, '09:15', 'Khám răng định kỳ', [], {
          date: '2026-08-18', status: 'done', notes: { clinical: 'Vệ sinh răng tốt.', manual: 'Theo dõi cao răng.', note: '' },
          findings: { 36: { condition: 'Bình thường', note: 'Đã trám trước đây.' } }
        }),
        visit('PK-090', '011', patients[1].id, '09:30', 'Kiểm tra miếng trám', [], {
          date: '2026-09-10', status: 'done', notes: { clinical: 'Miếng trám ổn định.', manual: '', note: '' },
          findings: { 36: { condition: 'Bình thường', note: 'Miếng trám cũ ổn định.' } }
        }),
        oldVisit('PK-091', '014', '2026-09-21', 'D1', 'Gắn mắc cài hai hàm'),
        oldVisit('PK-098', '016', '2026-10-26', 'D2', 'Cân chỉnh dây cung')
      ],
      invoices: [
        originalInvoice('HD-091', 'PK-091', 'D1', '2026-09-21'),
        originalInvoice('HD-098', 'PK-098', 'D2', '2026-10-26')
      ]
    };
  }

  const getVisit = (state, id) => state.visits.find(v => v.id === id);
  const getPatient = (state, id) => state.patients.find(p => p.id === id);
  const getPlan = (state, id) => state.plans.find(p => p.id === id);
  const getPhase = (state, link) => getPlan(state, link?.plan)?.phases.find(d => d.id === link.phase);
  const invoiceFor = (state, id) => state.invoices.find(i => i.visitId === id);
  const phaseKey = (plan, phase) => plan.id + '/' + phase.id;
  const phaseInvoice = (state, plan, phase) =>
    state.invoices.find(i => i.lines.some(line => line.kind === 'phase' && line.key === phaseKey(plan, phase)));
  const activePlans = (state, patient) => state.plans.filter(p => p.patient === patient);
  const total = lines => sum(lines.map(line => line.quantity * line.price));
  const financed = plan => isMoney(plan.price) && plan.phases.length > 0
    && plan.phases.every(phase => isMoney(phase.allocation))
    && sum(plan.phases.map(phase => phase.allocation)) === plan.price;
  const nextId = (state, prefix) => prefix + '-' + (++state.sequence);

  function dentistVisit(state, role, id, statuses = ['active']) {
    requireThat(role === 'dentist', 'Thao tác này thuộc quyền Nha sĩ.');
    const v = getVisit(state, id);
    requireThat(v && v.dentist === DENTIST, 'Phiếu khám thuộc nha sĩ khác.');
    requireThat(statuses.includes(v.status), 'Phiếu khám đã khóa hoặc chưa bắt đầu.');
    return v;
  }

  function startVisit(state, role, id) {
    const v = dentistVisit(state, role, id, ['waiting']);
    requireThat(!state.visits.some(p => p.dentist === DENTIST && p.status === 'active'),
      'Hãy tiếp tục lượt đang khám trước khi bắt đầu phiếu khác.');
    const phase = getPhase(state, v.link);
    requireThat(!v.link || (phase && phase.status !== 'done' && getPlan(state,v.link.plan)?.status === 'active'),
      'Đợt đã hoàn thành hoặc không còn hiệu lực.');
    if (phase) phase.status = 'active';
    v.status = 'active';
  }

  function updateNotes(state, role, id, field, input) {
    const v = dentistVisit(state, role, id);
    requireThat(Object.hasOwn(v.notes, field) && input.length <= 2000, 'Nội dung tối đa 2.000 ký tự.');
    v.notes[field] = input;
    v.saved = false;
  }

  function saveDraft(state, role, id) {
    dentistVisit(state, role, id).saved = true;
  }

  const fdi = n => UPPER.includes(n) || LOWER.includes(n);
  const normalize = s => clean(s).replace(/\s+/g, ' ').toLocaleLowerCase('vi');
  function diagnosis(v) {
    const manual = clean(v.notes.manual);
    const words = new Set(manual.split('\n').map(normalize));
    const auto = [...UPPER, ...LOWER].flatMap(n => {
      const entry = v.findings[n];
      const line = entry && 'Răng ' + n + ': ' + entry.condition;
      return line && !words.has(normalize(line)) ? [line] : [];
    });
    return { manual, auto, full: [manual, ...auto].filter(Boolean).join('\n') };
  }

  function priorFinding(state, v, tooth) {
    return [...state.visits].filter(old => old.id !== v.id && old.patient === v.patient
      && old.status === 'done' && old.findings[tooth]).reverse()
      .sort((a, b) => b.date.localeCompare(a.date))[0]?.findings[tooth] ?? null;
  }

  function checkedFindings(edits) {
    const result = {};
    for (const [tooth, item] of Object.entries(edits ?? {})) {
      requireThat(fdi(Number(tooth)), 'Vị trí răng FDI không hợp lệ.');
      const note = clean(item?.note);
      if (!item?.condition) {
        requireThat(!note, 'Chọn tình trạng cho răng ' + tooth + ' trước khi lưu ghi chú.');
        result[tooth] = null;
        continue;
      }
      requireThat(CONDITIONS.includes(item.condition) && note.length <= 300, 'Kiểm tra tình trạng và ghi chú răng.');
      result[tooth] = { condition: item.condition, note };
    }
    return result;
  }

  function applyFindings(v, checked) {
    for (const [tooth, entry] of Object.entries(checked)) {
      if (entry) v.findings[tooth] = entry; else delete v.findings[tooth];
    }
  }

  function saveFindings(state, role, id, edits) {
    applyFindings(dentistVisit(state, role, id), checkedFindings(edits));
  }

  function saveService(state, role, id, input) {
    const v = dentistVisit(state, role, id);
    const service = dv(input.catalog);
    requireThat(service, 'Chọn dịch vụ trong danh mục.');
    const old = v.services.find(row => row.id === input.edit);
    requireThat(!input.edit || old, 'Dịch vụ đã thay đổi. Hãy mở lại chi tiết.');
    const toothBased = service.scope === 'teeth';
    const teeth = toothBased ? unique(input.teeth ?? []).sort((a, b) => a - b) : [];
    if (toothBased) requireThat(teeth.length > 0 && teeth.every(fdi), 'Chọn ít nhất một răng trên sơ đồ FDI.');
    const arch = service.scope.startsWith('arch') ? clean(input.arch) : '';
    if (service.scope === 'arch') requireThat(ARCHES.includes(arch), 'Chọn phạm vi điều trị.');
    requireThat(!arch || ARCHES.includes(arch), 'Phạm vi điều trị không hợp lệ.');
    const quantity = toothBased && service.unit === 'răng' ? teeth.length : Number(input.quantity);
    requireThat(Number.isInteger(quantity) && quantity > 0 && quantity <= 32, 'Số lượng phải từ 1 đến 32.');
    const kind = input.kind === 'included' ? 'included' : 'outside';
    if (kind === 'included') {
      const plan = getPlan(state, v.link?.plan);
      const phase = getPhase(state, v.link);
      requireThat(plan?.status === 'active' && phase?.status === 'active', 'Liên kết đợt đang điều trị trước khi thêm dịch vụ trong gói.');
    }
    requireThat(!v.services.some(row => row.id !== old?.id && row.catalog === service.id
      && (toothBased ? teeth.some(tooth => row.teeth.includes(tooth)) : row.arch === arch)),
      'Dịch vụ này đã có cho răng hoặc phạm vi đã chọn. Hãy sửa dòng hiện có.');
    const edits = checkedFindings(input.edits);
    requireThat(Object.keys(edits).every(tooth => teeth.includes(Number(tooth))), 'Chỉ lưu nhận định của răng đang chọn.');
    const row = { id: old?.id ?? nextId(state, 'DV'), catalog: service.id, name: service.name, unit: service.unit,
      price: old?.catalog === service.id ? old.price : service.price, quantity, teeth, arch, kind, note: clean(input.note),
      link: kind === 'included' ? { ...v.link } : null };
    requireThat(row.note.length <= 300, 'Ghi chú dịch vụ tối đa 300 ký tự.');
    if (old) v.services[v.services.indexOf(old)] = row; else v.services.push(row);
    applyFindings(v, edits);
    return row;
  }

  function removeService(state, role, id, row) {
    const v = dentistVisit(state, role, id);
    requireThat(v.services.some(item => item.id === row), 'Dịch vụ đã được bỏ.');
    v.services = v.services.filter(item => item.id !== row);
  }

  function createPlan(state, role, id, input) {
    const v = dentistVisit(state, role, id);
    const name = clean(input.name);
    requireThat(name && name.length <= 100, 'Nhập tên phác đồ.');
    requireThat(input.start && input.end && input.end >= input.start, 'Ngày kết thúc dự kiến phải từ ngày bắt đầu.');
    const plan = { id: nextId(state, 'PD'), patient: v.patient, name, goal: clean(input.goal),
      start: input.start, end: input.end, status: 'draft', price: null, phases: [] };
    state.plans.push(plan);
    return plan;
  }

  function ownPlan(state, visitId, planId, role) {
    const v = dentistVisit(state, role, visitId);
    const plan = getPlan(state, planId);
    requireThat(plan?.patient === v.patient && plan.status !== 'done', 'Phác đồ không thuộc bệnh nhân hoặc đã hoàn thành.');
    return plan;
  }

  function addPhase(state, role, visitId, planId, input) {
    const plan = ownPlan(state, visitId, planId, role);
    requireThat(plan.price == null, 'Phác đồ đã chốt giá. Cần duyệt lại phân bổ trước khi mở rộng.');
    const name = clean(input.name);
    const minutes = Number(input.minutes);
    const planned = unique(input.planned ?? []);
    requireThat(name && name.length <= 100 && Number.isInteger(minutes) && minutes >= 5 && minutes <= 360,
      'Nhập tên đợt và thời lượng từ 5 đến 360 phút.');
    requireThat(planned.length > 0 && planned.every(dv), 'Chọn ít nhất một dịch vụ dự kiến.');
    const phase = { id: nextId(state, 'DT'), name, description: clean(input.description), minutes, planned, allocation: null,
      status: 'planned', visits: [], closingVisit: null, appointment: null };
    plan.phases.push(phase);
    return phase;
  }

  function activatePlan(state, role, visitId, planId) {
    const plan = ownPlan(state, visitId, planId, role);
    requireThat(plan.status === 'draft' && plan.phases.length > 0, 'Thêm ít nhất một đợt trước khi bắt đầu điều trị.');
    plan.status = 'active';
  }

  function linkPhase(state, role, visitId, planId, phaseId) {
    const v = dentistVisit(state, role, visitId);
    const plan = ownPlan(state, visitId, planId, role);
    const phase = getPhase(state, { plan: planId, phase: phaseId });
    requireThat(plan.status === 'active' && phase && phase.status !== 'done', 'Chọn đợt chưa hoàn thành của phác đồ đang điều trị.');
    requireThat(!v.services.some(row => row.kind === 'included') || (v.link?.plan === planId && v.link.phase === phaseId),
      'Bỏ hoặc đổi nguồn của dịch vụ trong gói trước khi chuyển đợt.');
    v.link = { plan: planId, phase: phaseId };
    v.completePhase = false;
    phase.status = 'active';
  }

  function stageCompletion(state, role, id, complete) {
    const v = dentistVisit(state, role, id);
    requireThat(getPhase(state, v.link)?.status === 'active', 'Lượt khám chưa có đợt đang điều trị hoặc đợt đã hoàn thành.');
    v.completePhase = Boolean(complete);
  }

  function finishPlan(state, role, visitId, planId) {
    const v = dentistVisit(state, role, visitId, ['active', 'done']);
    const plan = getPlan(state, planId);
    requireThat(plan?.patient === v.patient && plan.status === 'active'
      && plan.phases.length > 0 && plan.phases.every(p => p.status === 'done'),
      'Chỉ hoàn thành phác đồ khi mọi đợt đã hoàn thành.');
    plan.status = 'done';
  }

  function saveProposal(state, role, id, input) {
    const v = dentistVisit(state, role, id);
    const planned = unique(input.planned ?? []);
    requireThat(input.from >= TODAY && (!input.to || input.to >= input.from), 'Chọn ngày hoặc khoảng ngày tái khám hợp lệ.');
    requireThat(planned.length > 0 && planned.every(dv), 'Chọn ít nhất một dịch vụ dự kiến.');
    if (input.phase) {
      const link = getNextPhases(state, v).find(item => item.phase.id === input.phase);
      requireThat(link, 'Chọn đợt tiếp theo của bệnh nhân.');
    }
    v.proposal = { from: input.from, to: input.to || '', planned, phase: input.phase || '', note: clean(input.note), status: 'Chờ đặt lịch' };
  }

  function getNextPhases(state, v) {
    return activePlans(state, v.patient).filter(p => p.status === 'active').flatMap(plan =>
      plan.phases.filter(phase => phase.status === 'planned').map(phase => ({ plan, phase })));
  }

  function finishVisit(state, role, id) {
    const v = dentistVisit(state, role, id);
    const phase = getPhase(state, v.link);
    requireThat(!v.link || phase?.status === 'active', 'Đợt điều trị của lượt này đã thay đổi.');
    if (phase) {
      if (!phase.visits.includes(v.id)) phase.visits.push(v.id);
      if (v.completePhase) {
        phase.status = 'done';
        phase.closingVisit = v.id;
      }
    }
    v.status = 'done';
    v.saved = true;
    v.finalDiagnosis = diagnosis(v).full;
    return v;
  }

  function nextVisitLink(state, v) {
    const plan = getPlan(state, v.link?.plan);
    const current = getPhase(state, v.link);
    if (plan?.status !== 'active' || !current) return null;
    const phase = current.status === 'active' ? current : plan.phases.find(d => d.status === 'planned');
    return phase ? { plan: plan.id, phase: phase.id } : null;
  }

  function simulateNextVisit(state, role, id) {
    const v = dentistVisit(state, role, id, ['done']);
    const link = nextVisitLink(state, v);
    requireThat(link, 'Phác đồ chưa có đợt để mô phỏng lần đến tiếp theo.');
    requireThat(!state.visits.some(row => row.patient === v.patient && row.status !== 'done'),
      'Bệnh nhân đã có lượt chờ hoặc đang khám.');
    const result = visit(nextId(state, 'PK'), String(24 + state.visits.length - 7).padStart(3, '0'),
      v.patient, '10:15', 'Tiếp tục điều trị theo phác đồ', [...getPhase(state, link).planned], { link });
    state.visits.push(result);
    return result;
  }

  function quote(state, role, planId, price, allocation) {
    requireThat(role === 'cashier', 'Chỉ Thu ngân được chốt giá và phân bổ.');
    const plan = getPlan(state, planId);
    requireThat(plan && plan.price == null && plan.status !== 'draft', 'Chỉ chốt giá một lần cho phác đồ đã bắt đầu.');
    requireThat(isMoney(price) && plan.phases.length && plan.phases.every(d => isMoney(allocation[d.id]))
      && sum(plan.phases.map(d => allocation[d.id])) === price, 'Tổng phân bổ từng đợt phải khớp giá phác đồ.');
    plan.price = price;
    for (const d of plan.phases) d.allocation = allocation[d.id];
  }

  function phaseStatus(state, plan, phase) {
    if (phaseInvoice(state, plan, phase)?.paidOn) return 'Đã thanh toán';
    if (phase.status !== 'done') return 'Chưa đến hạn';
    return financed(plan) ? 'Chờ thanh toán' : 'Chờ chốt giá';
  }

  function planTotals(state, plan) {
    const paid = sum(plan.phases.filter(d => phaseInvoice(state, plan, d)?.paidOn).map(d => d.allocation));
    const due = sum(plan.phases.filter(d => phaseStatus(state, plan, d) === 'Chờ thanh toán').map(d => d.allocation));
    return { paid, due, balance: plan.price == null ? null : plan.price - paid };
  }

  function preview(state, v) {
    const plan = getPlan(state, v.link?.plan);
    const phase = getPhase(state, v.link);
    const closedByVisit = phase && (v.status === 'done' ? phase.closingVisit === v.id : v.completePhase);
    const lines = v.services.filter(row => row.kind !== 'included' && row.price * row.quantity > 0)
      .map(row => ({ ...row, key: row.id, kind: plan ? 'extra' : 'single' }));
    if (closedByVisit && financed(plan) && !phaseInvoice(state, plan, phase))
      lines.unshift({ key: phaseKey(plan, phase), name: phase.name, kind: 'phase', quantity: 1, price: phase.allocation });
    return { plan, phase, lines, blocked: Boolean(closedByVisit && !financed(plan)), amount: total(lines) };
  }

  function ledger(state) {
    return state.visits.filter(v => v.status === 'done').flatMap(v => {
      const details = preview(state, v);
      const invoice = invoiceFor(state, v.id);
      if (!invoice && !details.blocked && !details.amount) return [];
      const lines = invoice?.lines ?? details.lines;
      return [{ v, ...details, invoice, lines, amount: total(lines),
        type: lines.some(line => line.kind === 'phase') || details.blocked ? 'plan' : 'single',
        status: invoice?.paidOn ? 'Đã thanh toán' : invoice ? 'Chờ thanh toán'
          : details.blocked ? 'Chờ chốt giá' : 'Chưa lập hóa đơn' }];
    }).sort((a, b) => (b.v.date + b.v.time).localeCompare(a.v.date + a.v.time));
  }

  function issueInvoice(state, role, id) {
    requireThat(role === 'cashier', 'Chỉ Thu ngân được lập hóa đơn.');
    const v = getVisit(state, id);
    requireThat(v?.status === 'done' && !invoiceFor(state, id), 'Phiếu chưa hoàn tất hoặc đã có hóa đơn.');
    const q = preview(state, v);
    requireThat(!q.blocked && q.amount > 0, 'Lượt này chưa có khoản đến hạn hoặc chưa chốt giá phác đồ.');
    const invoice = { id: v.id.replace('PK', 'HD'), visitId: id, patient: v.patient, at: TODAY,
      paidOn: null, method: null, received: null, lines: q.lines.map(line => ({ ...line })) };
    state.invoices.push(invoice);
    return invoice;
  }

  function payInvoice(state, role, id, method, received, bankVerified = false) {
    requireThat(role === 'cashier', 'Chỉ Thu ngân được xác nhận thanh toán.');
    const invoice = state.invoices.find(row => row.id === id);
    requireThat(invoice && !invoice.paidOn, 'Hóa đơn đã thanh toán hoặc chưa được lập.');
    const amount = total(invoice.lines);
    requireThat(['cash', 'transfer'].includes(method), 'Chọn phương thức thanh toán.');
    requireThat(method !== 'cash' || Number.isSafeInteger(received) && received >= amount, 'Tiền khách đưa chưa đủ.');
    requireThat(method !== 'transfer' || bankVerified && received === amount,
      'Đối chiếu đúng số tiền và đánh dấu đã nhận chuyển khoản.');
    invoice.method = method;
    invoice.received = received;
    invoice.paidOn = TODAY;
    return invoice;
  }

  const model = { TODAY, DENTIST, CATALOG, UPPER, LOWER, CONDITIONS, ARCHES, money, date, dv, total, seed,
    getVisit, getPatient, getPlan, getPhase, invoiceFor, activePlans, startVisit, updateNotes, saveDraft, diagnosis,
    priorFinding, saveFindings, saveService, removeService, createPlan, addPhase, activatePlan, linkPhase,
    stageCompletion, finishPlan, saveProposal, getNextPhases, finishVisit, nextVisitLink, simulateNextVisit, quote, phaseStatus, planTotals,
    preview, ledger, issueInvoice, payInvoice };
  if (typeof module === 'object' && module.exports) module.exports = model;
  else root.DentaModel = model;
}(globalThis));
