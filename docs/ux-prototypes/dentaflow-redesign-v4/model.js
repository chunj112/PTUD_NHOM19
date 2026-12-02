(function (root) {
  'use strict';

  const TODAY = '2026-12-01';
  const DENTIST = 'BS Nguyễn Minh Khang';
  const RECEPTIONIST = 'Nguyễn Thị Mai · NV002';
  const PACKAGES = [
    { id: 'root-course', name: 'Điều trị tủy hai đợt', price: 2400000, included: ['root'], policy: 'Chia đều hoặc điều chỉnh giữa các đợt, tổng đúng 2.400.000 ₫.' },
    { id: 'ortho-course', name: 'Chỉnh nha hai hàm', price: 24000000, included: ['ortho'], policy: 'Chia đều hoặc điều chỉnh giữa các đợt, tổng đúng 24.000.000 ₫.' },
    { id: 'custom-course', name: 'Liệu trình cần duyệt giá', price: null, included: [], policy: 'Chờ giá được Quản lý phê duyệt trước khi xác nhận.' }
  ];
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
  const pkg = id => PACKAGES.find(item => item.id === id);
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
        course: 'ortho-course', scope: 'Hai hàm', diagnosis: 'Theo dõi khớp cắn.',
        dentist: DENTIST, estimate: 24000000, status: 'active', price: 24000000, phases,
        agreement: { consent: true, signed: '2026-09-21', by: RECEPTIONIST, note: 'Xác nhận theo danh mục.' } }],
      visits: [
        visit('PK-101', '021', patients[0].id, '08:00', 'Vệ sinh răng định kỳ', ['scaling']),
        visit('PK-102', '022', patients[1].id, '08:30', 'Ê buốt khi ăn lạnh', ['fill']),
        visit('PK-103', '023', patients[2].id, '09:00', 'Tái khám chỉnh nha', ['ortho'], { link: link('D3') }),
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
      appointments: [],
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
  const financed = plan => plan?.agreement?.consent === true && Boolean(plan.agreement.signed)
    && isMoney(plan.price) && plan.phases.length > 0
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
    requireThat(!v.link || (phase && phase.status !== 'done' && getPlan(state,v.link.plan)?.status === 'active'
        && financed(getPlan(state,v.link.plan))),
      'Đợt đã hoàn thành hoặc không còn hiệu lực.');
    if (phase) {
      phase.status = 'active';
      if (!phase.visits.includes(v.id)) phase.visits.push(v.id);
    }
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
      const condition = clean(entry?.condition);
      if (!condition || ['bình thường', 'chưa ghi nhận'].includes(normalize(condition))) return [];
      const line = 'Răng ' + n + ': ' + condition;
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
    const toothBased = service.scope === 'teeth';
    const teeth = toothBased ? unique(input.teeth ?? []).sort((a, b) => a - b) : [];
    if (toothBased) requireThat(teeth.length > 0 && teeth.every(fdi), 'Chọn ít nhất một răng trên sơ đồ FDI.');
    const arch = service.scope.startsWith('arch') ? clean(input.arch) : '';
    if (service.scope === 'arch') requireThat(ARCHES.includes(arch), 'Chọn phạm vi điều trị.');
    requireThat(!arch || ARCHES.includes(arch), 'Phạm vi điều trị không hợp lệ.');
    const quantity = toothBased && service.unit === 'răng' ? teeth.length : Number(input.quantity);
    requireThat(Number.isInteger(quantity) && quantity > 0 && quantity <= 32, 'Số lượng phải từ 1 đến 32.');
    requireThat(!activePlans(state,v.patient).some(p=>p.status==='active') || ['included','outside'].includes(input.kind),
      'Chọn rõ nguồn tính phí trước khi thêm dịch vụ.');
    const kind = input.kind === 'included' ? 'included' : 'outside';
    if (kind === 'included') {
      const plan = getPlan(state, v.link?.plan);
      const phase = getPhase(state, v.link);
      requireThat(plan?.status === 'active' && financed(plan) && phase?.status === 'active',
        'Liên kết đợt của phác đồ đã có thỏa thuận trước khi ghi dịch vụ trong gói.');
      requireThat(pkg(plan.course)?.included.includes(service.id) && phase.planned.includes(service.id),
        'Dịch vụ này nằm ngoài phạm vi của gói và đợt đã chọn. Hãy chọn Dịch vụ tính riêng.');
    }
    requireThat(!v.services.some(row => row.catalog === service.id),
      'Dịch vụ này đã có trong lượt khám. Bỏ dòng hiện tại rồi thêm lại với phạm vi đầy đủ.');
    const edits = checkedFindings(input.edits);
    requireThat(Object.keys(edits).every(tooth => teeth.includes(Number(tooth))), 'Chỉ lưu nhận định của răng đang chọn.');
    const row = { id: nextId(state, 'DV'), catalog: service.id, name: service.name, unit: service.unit,
      price: service.price, quantity, teeth, arch, kind, note: clean(input.note),
      link: kind === 'included' ? { ...v.link } : null };
    requireThat(row.note.length <= 300, 'Ghi chú dịch vụ tối đa 300 ký tự.');
    v.services.push(row);
    applyFindings(v, edits);
    return row;
  }

  function removeService(state, role, id, row) {
    const v = dentistVisit(state, role, id);
    requireThat(v.services.some(item => item.id === row), 'Dịch vụ đã được bỏ.');
    v.services = v.services.filter(item => item.id !== row);
  }

  function savePlan(state, role, id, input, send) {
    const v = dentistVisit(state, role, id);
    const current = input.id ? ownPlan(state, id, input.id, role) : null;
    requireThat(!current || current.status === 'draft', 'Chỉ chỉnh sửa nội dung của phác đồ còn là bản nháp.');
    const name = clean(input.name);
    const course = pkg(input.course);
    requireThat(name && name.length <= 100, 'Nhập tên phác đồ.');
    requireThat(course, 'Chọn dịch vụ hoặc gói điều trị chính.');
    requireThat(input.start && input.end && input.end >= input.start, 'Ngày kết thúc dự kiến phải từ ngày bắt đầu.');
    requireThat(!send || clean(input.goal), 'Nhập mục tiêu điều trị trước khi chuyển tư vấn.');
    requireThat(input.phases.length > 0, 'Thêm ít nhất một đợt điều trị.');
    const fields = input.phases.map((row, i) => {
      const prefix = 'Đợt ' + (i + 1) + ' · ';
      const planned = unique(row.planned ?? []);
      const minutes = Number(row.minutes);
      const sessions = Number(row.sessions);
      requireThat(clean(row.name) && clean(row.name).length <= 100, prefix + 'nhập tên tối đa 100 ký tự.');
      requireThat(planned.length && planned.every(dv), prefix + 'chọn ít nhất một dịch vụ dự kiến.');
      requireThat(Number.isInteger(minutes) && minutes >= 5 && minutes <= 360, prefix + 'nhập thời lượng 5–360 phút.');
      requireThat(Number.isInteger(sessions) && sessions >= 1 && sessions <= 30, prefix + 'nhập số buổi 1–30.');
      requireThat((!row.from || row.from >= input.start && row.from <= input.end)
        && (!row.to || row.to >= (row.from || input.start) && row.to <= input.end),
        prefix + 'khoảng ngày phải nằm trong phác đồ.');
      return { name: clean(row.name), description: clean(row.description), planned, minutes, sessions,
        scope: clean(row.scope), from: row.from || '', to: row.to || '', note: clean(row.note),
        status: 'planned', allocation: null, visits: [], closingVisit: null, appointment: null };
    });
    const plan = { id: current?.id ?? nextId(state, 'PD'), patient: v.patient, name, goal: clean(input.goal),
      diagnosis: clean(input.diagnosis), scope: clean(input.scope), course: course.id, estimate: course.price,
      dentist: v.dentist, start: input.start, end: input.end, status: send ? 'pending' : 'draft',
      price: null, agreement: null, phases: fields.map(row => ({ id: nextId(state, 'DT'), ...row })) };
    if (current) state.plans[state.plans.indexOf(current)] = plan;
    else state.plans.push(plan);
    return plan;
  }

  function ownPlan(state, visitId, planId, role) {
    const v = dentistVisit(state, role, visitId);
    const plan = getPlan(state, planId);
    requireThat(plan?.patient === v.patient && plan.status !== 'done', 'Phác đồ không thuộc bệnh nhân hoặc đã hoàn thành.');
    return plan;
  }

  function setPlanState(state, role, visitId, planId, next) {
    const plan = ownPlan(state, visitId, planId, role);
    requireThat((plan.status === 'active' && next === 'paused' && !state.visits.some(v =>
      v.status === 'active' && v.link?.plan === plan.id))
      || (plan.status === 'paused' && next === 'active' && financed(plan))
      || (['draft','pending'].includes(plan.status) && next === 'cancelled'),
      'Chỉ đổi trạng thái khi phù hợp với tiến độ và thỏa thuận hiện tại.');
    plan.status = next;
  }

  function linkPhase(state, role, visitId, planId, phaseId) {
    const v = dentistVisit(state, role, visitId);
    const plan = ownPlan(state, visitId, planId, role);
    const phase = getPhase(state, { plan: planId, phase: phaseId });
    requireThat(plan.status === 'active' && financed(plan) && phase && phase.status !== 'done',
      'Chọn đợt chưa hoàn thành của phác đồ đã xác nhận thỏa thuận.');
    requireThat(!v.link || (v.link.plan === planId && v.link.phase === phaseId),
      'Lượt khám này đã liên kết với một đợt khác.');
    v.link = { plan: planId, phase: phaseId };
    v.completePhase = false;
    phase.status = 'active';
    if (!phase.visits.includes(v.id)) phase.visits.push(v.id);
  }

  function stageCompletion(state, role, id, complete) {
    const v = dentistVisit(state, role, id);
    requireThat(getPhase(state, v.link)?.status === 'active' && financed(getPlan(state,v.link?.plan)),
      'Lượt khám chưa có đợt đang điều trị hợp lệ hoặc đợt đã hoàn thành.');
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
    requireThat(input.from >= TODAY && input.from >= v.date && (!input.to || input.to >= input.from),
      'Chọn ngày hoặc khoảng ngày tái khám hợp lệ.');
    requireThat(planned.length > 0 && planned.every(dv), 'Chọn ít nhất một dịch vụ dự kiến.');
    if (input.phase) {
      const link = getNextPhases(state, v).find(item => item.phase.id === input.phase);
      requireThat(link, 'Chọn đợt tiếp theo của bệnh nhân.');
    }
    v.proposal = { from: input.from, to: input.to || '', planned, phase: input.phase || '', note: clean(input.note), status: 'Chờ đặt lịch' };
  }

  function getNextPhases(state, v) {
    return activePlans(state, v.patient).filter(p => p.status === 'active').flatMap(plan =>
      plan.phases.filter(phase => phase.status !== 'done' && !(v.completePhase && v.link?.phase === phase.id))
        .map(phase => ({ plan, phase })));
  }

  function finishVisit(state, role, id) {
    const v = dentistVisit(state, role, id);
    const phase = getPhase(state, v.link);
    requireThat(!v.link || phase?.status === 'active' && financed(getPlan(state,v.link.plan)),
      'Đợt điều trị của lượt này đã thay đổi hoặc chưa có thỏa thuận.');
    requireThat(!(v.completePhase && v.proposal?.phase === phase?.id),
      'Đề xuất tái khám đang trỏ đến đợt sắp hoàn thành. Hãy chọn đợt tiếp theo hoặc bỏ liên kết đợt.');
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

  const atMinute = s => Number(s.slice(0,2))*60 + Number(s.slice(3,5));
  function slots(state, id, day) {
    const p = getVisit(state,id)?.proposal;
    if (!p || !day || day < p.from || day < TODAY || p.to && day > p.to) return [];
    const duration = sum(p.planned.map(x => dv(x).minutes));
    const occupied = [...state.appointments.filter(a => a.day === day).map(a => [atMinute(a.time),a.duration]),
      ...state.visits.filter(v => v.date === day && !state.appointments.some(a => a.visitId === v.id))
        .map(v => [atMinute(v.time), Math.max(15,sum(v.planned.map(x => dv(x).minutes)))])];
    const times = [];
    for (let t = 480; t + duration <= 720; t += 15)
      if (!occupied.some(([start,len]) => t < start + len && start < t + duration))
        times.push(String(Math.floor(t / 60)).padStart(2,'0') + ':' + String(t % 60).padStart(2,'0'));
    return times;
  }

  function proposeToAppointment(state, role, id, day, time) {
    requireThat(role === 'reception', 'Chỉ Lễ tân được đặt lịch tái khám.');
    const v = getVisit(state,id);
    const p = v?.proposal;
    requireThat(v?.status === 'done' && p?.status === 'Chờ đặt lịch', 'Đề xuất chưa được bàn giao hoặc đã đặt lịch.');
    requireThat(day >= p.from && day >= TODAY && (!p.to || day <= p.to), 'Chọn ngày nằm trong khoảng đề xuất.');
    requireThat(slots(state,id,day).includes(time), 'Giờ đã được đặt hoặc không đủ thời lượng. Chọn giờ khác.');
    const target = getNextPhases(state,v).find(x => x.phase.id === p.phase);
    requireThat(!p.phase || target, 'Đợt đã thay đổi. Trao đổi lại với Nha sĩ trước khi đặt lịch.');
    const link = target ? { plan: target.plan.id, phase: target.phase.id } : null;
    const a = { id: nextId(state,'LH'), source: id, patient: v.patient, day, time, planned: [...p.planned],
      duration: sum(p.planned.map(x => dv(x).minutes)), link, visitId: null };
    state.appointments.push(a);
    p.status = 'Đã đặt lịch';
    p.appointment = a.id;
    if (target) target.phase.appointment = a.id;
    return a;
  }

  function checkIn(state, role, id) {
    requireThat(role === 'reception', 'Chỉ Lễ tân được tiếp nhận.');
    const a = state.appointments.find(x => x.id === id);
    requireThat(a && !a.visitId, 'Lịch đã được tiếp nhận hoặc không tồn tại.');
    requireThat(!a.link || getPlan(state,a.link.plan)?.status === 'active' && getPhase(state,a.link)?.status !== 'done',
      'Đợt điều trị đã thay đổi. Cần xác minh trước khi tiếp nhận.');
    requireThat(!state.visits.some(v => v.patient === a.patient && v.status !== 'done'),
      'Bệnh nhân đã có phiếu chờ hoặc đang khám.');
    const stt = Math.max(0,...state.visits.filter(v => v.date === a.day).map(v => Number(v.stt))) + 1;
    const result = visit(nextId(state,'PK'),String(stt).padStart(3,'0'),a.patient,a.time,
      'Tái khám theo đề xuất',a.planned,{date:a.day,link:a.link});
    state.visits.push(result);
    a.visitId = result.id;
    return result;
  }

  function consult(state, role, planId, input, confirm) {
    requireThat(role === 'reception', 'Chỉ Lễ tân được tư vấn và xác nhận thỏa thuận.');
    const plan = getPlan(state, planId);
    requireThat(plan?.status === 'pending' && plan.price == null, 'Chỉ cập nhật phác đồ đang chờ xác nhận chi phí.');
    const price = plan.estimate;
    requireThat(input.price == null || input.price === price, 'Giá phải theo danh mục hoặc được Quản lý phê duyệt.');
    const amounts = plan.phases.map(d => input.allocation[d.id] ?? null);
    requireThat(amounts.every(n => n === null || isMoney(n)), 'Mỗi khoản phân bổ phải là số nguyên VND lớn hơn 0.');
    const consent = input.consent === true;
    if (confirm) {
      requireThat(isMoney(price), 'Chờ Quản lý duyệt giá trước khi xác nhận.');
      requireThat(consent, 'Ghi nhận bệnh nhân đồng ý trước khi xác nhận thỏa thuận.');
      requireThat(amounts.every(isMoney) && sum(amounts) === price, 'Tổng phân bổ từng đợt phải khớp giá phác đồ.');
    }
    plan.agreement = { consent, note: clean(input.note), signed: confirm ? TODAY : null, by: RECEPTIONIST };
    for (const [i,d] of plan.phases.entries()) {
      if (confirm) d.allocation = amounts[i];
      d.proposedAmount = amounts[i];
    }
    if (confirm) {
      plan.price = price;
      plan.status = 'active';
    }
    return plan;
  }

  function phaseStatus(state, plan, phase) {
    if (phaseInvoice(state, plan, phase)?.paidOn) return 'Đã thanh toán';
    if (!financed(plan)) return 'Chưa chốt giá';
    if (phase.status !== 'done') return 'Chưa đến hạn';
    return 'Chờ thanh toán';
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
    const invoice = { id: v.id.replace('PK', 'HD'), visitId: id, patient: v.patient, at: v.date > TODAY ? v.date : TODAY,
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
    invoice.paidOn = invoice.at > TODAY ? invoice.at : TODAY;
    return invoice;
  }

  const model = { TODAY, DENTIST, RECEPTIONIST, CATALOG, PACKAGES, UPPER, LOWER, CONDITIONS, ARCHES, money, date, dv, pkg, total, seed,
    getVisit, getPatient, getPlan, getPhase, invoiceFor, activePlans, startVisit, updateNotes, saveDraft, diagnosis,
    priorFinding, saveFindings, saveService, removeService, savePlan, setPlanState, linkPhase,
    stageCompletion, finishPlan, saveProposal, getNextPhases, finishVisit, proposeToAppointment, slots, checkIn, consult, phaseStatus, planTotals,
    preview, ledger, issueInvoice, payInvoice };
  if (typeof module === 'object' && module.exports) module.exports = model;
  else root.DentaModel = model;
}(globalThis));
