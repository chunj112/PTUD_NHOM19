package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.GiaoDienChung.kichThuoc;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import iuh.se.nhom19.bus.HoSoBenhNhanBUS;
import iuh.se.nhom19.entity.BenhNhan;
import iuh.se.nhom19.entity.record.ThongTinBenhNhan;
import iuh.se.nhom19.utils.PhienDangNhap;

public class HoSoBenhNhanGUI extends ManHinhGUI {
    private static final String GOI_Y = "Nhập từ khóa, chọn bộ lọc hoặc bấm Hiển thị tất cả.";
    private static final String CHON_BO_LOC = "Chọn tình trạng bệnh án", TAT_CA = "Tất cả",
            CO_BENH_AN = "Có bệnh án", CHUA_CO_BENH_AN = "Chưa có bệnh án";
    private static final String CHON_BENH_NHAN = "Chọn bệnh nhân để xem lịch sử tiếp nhận.";
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private final HoSoBenhNhanBUS bus;
    private List<ThongTinBenhNhan> ds = List.of();
    private BenhNhan chon;
    private int lanTim;
    private final JTextField tim = new JTextField(), ma = new JTextField(), ten = new JTextField(),
            sdt = new ONhapSoDienThoai(), diaChi = new JTextField();
    private final BoChonNgay sinh = new BoChonNgay((LocalDate) null);
    private final JComboBox<String> gioiTinh = new JComboBox<>(new String[] { "Nam", "Nữ" });
    private final JLabel ketQuaTim = GiaoDienChung.chu(GOI_Y, 12, false);
    private final JComboBox<String> locBenhAn = new JComboBox<>(new String[] {
            CHON_BO_LOC, TAT_CA, CO_BENH_AN, CHUA_CO_BENH_AN });
    private final NutHienTatCa hienTatCa = new NutHienTatCa(tim, locBenhAn, TAT_CA, () -> tai(null, null));
    private final JButton taiLai = PhongCachLichHen.nut("Tải lại", false);
    private final Timer goiY = new Timer(275, e -> tai(null, null));
    private final JTabbedPane tabs = new JTabbedPane();
    private final HoSoBenhAnPanel tabBenhAn;
    private final JPanel tabLichSu = GiaoDienChung.doc();
    private final JLabel trangThaiLichSu = GiaoDienChung.chu(CHON_BENH_NHAN, 12, false);
    private final DefaultListModel<Object[]> lichSu = new DefaultListModel<>();
    private final JList<Object[]> dsLichSu = new JList<>(lichSu);
    private final JTextArea lyDoKham = new JTextArea(3, 18);
    private SwingWorker<List<Object[]>, Void> dangTaiLichSu;
    private boolean daTaiLichSu;

    public HoSoBenhNhanGUI(PhienDangNhap phien) {
        this(new HoSoBenhNhanBUS(phien));
    }

    HoSoBenhNhanGUI(HoSoBenhNhanBUS bus) {
        super("Hồ sơ bệnh nhân", "Mã BN", "Họ tên", "SĐT", "Ngày sinh", "Giới tính", "Mã bệnh án");
        this.bus = bus;
        tabBenhAn = new HoSoBenhAnPanel(this, bus::layBenhAnLeTan, bus::layPhieuKhamLeTan);
        taoDanhSach();
        taoChiTiet();
        hienKetQua(List.of());
    }

    private void taoDanhSach() {
        goiY.setRepeats(false);
        themLoc(GiaoDienChung.oNhap("Tìm mã / tên / SĐT", tim));
        themLoc(GiaoDienChung.oNhap("Hồ sơ bệnh án", locBenhAn));
        themLoc(hienTatCa);
        themLoc(taiLai);
        PhongCachLichHen.bang(bang, false);
        bang.setRowHeight(kichThuoc(38));
        int[] doRong = { 108, 162, 100, 90, 82, 110 };
        for (int i = 0; i < doRong.length; i++)
            bang.getColumnModel().getColumn(i).setPreferredWidth(doRong[i]);
        khungBang.removeAll();
        khungBang.add(PhongCachLichHen.cuonBang(bang), BorderLayout.CENTER);
        ketQuaTim.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        ketQuaTim.setForeground(GiaoDienChung.PHU);
        khungBang.add(ketQuaTim, BorderLayout.SOUTH);

        tim.addActionListener(e -> tai(null, null));
        locBenhAn.addActionListener(e -> {
            if (!dangDien && hienTatCa.doiBoLoc()) tai(null, null);
        });
        taiLai.addActionListener(e -> tai(null, chon == null ? null : chon.getMaBN()));
        GiaoDienChung.theoDoiNhap(tim, () -> {
            if (dangDien || !hienTatCa.doiTuKhoa()) return;
            goiY.stop();
            lanTim++;
            hienKetQua(List.of());
            if (chuaChonLoc()) ketQuaTim.setText(GOI_Y);
            else {
                ketQuaTim.setText("Đang tìm bệnh nhân…");
                goiY.restart();
            }
        });
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien && !dangXuLy && !dangSua) {
                int r = bang.getSelectedRow();
                chonBenhNhan(r < 0 ? null : ds.get(r).benhNhan());
            }
        });
    }

    private void taoChiTiet() {
        JPanel thongTin = GiaoDienChung.doc();
        GiaoDienChung.them(thongTin, GiaoDienChung.oNhap("Mã bệnh nhân", ma));
        GiaoDienChung.them(thongTin, GiaoDienChung.oNhap("Họ tên *", ten));
        GiaoDienChung.them(thongTin, GiaoDienChung.hang(GiaoDienChung.oNhap("Ngày sinh *", sinh),
                GiaoDienChung.oNhap("Giới tính *", gioiTinh)));
        GiaoDienChung.them(thongTin, GiaoDienChung.oNhap("SĐT *", sdt));
        GiaoDienChung.them(thongTin, GiaoDienChung.oNhap("Địa chỉ", diaChi));
        moi.setText("Hủy sửa");
        GiaoDienChung.them(thongTin, GiaoDienChung.hang(sua, moi, luu));

        DefaultListCellRenderer dongLichSu = new DefaultListCellRenderer();
        dsLichSu.setCellRenderer((list, row, index, selected, focus) -> {
            String ngay = row[0] instanceof LocalDate d ? d.format(NGAY) : chu(row[0]);
            String nhan = ngay + " · " + chu(row[1]) + " · " + chu(row[3]);
            dongLichSu.getListCellRendererComponent(list, nhan, index, selected, focus);
            dongLichSu.setToolTipText(nhan);
            return dongLichSu;
        });
        dsLichSu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dsLichSu.setFixedCellHeight(kichThuoc(32));
        JScrollPane cuon = new JScrollPane(dsLichSu);
        cuon.setPreferredSize(new Dimension(0, kichThuoc(140)));
        cuon.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(230)));
        lyDoKham.setLineWrap(true);
        lyDoKham.setWrapStyleWord(true);
        lyDoKham.setEditable(false);
        lyDoKham.setMargin(new Insets(6, 8, 6, 8));
        dsLichSu.addListSelectionListener(e -> {
            Object[] row = dsLichSu.getSelectedValue();
            lyDoKham.setText(row == null ? "" : chu(row[2]));
            lyDoKham.setCaretPosition(0);
        });
        GiaoDienChung.them(tabLichSu, trangThaiLichSu);
        GiaoDienChung.them(tabLichSu, cuon);
        JScrollPane cuonLyDo = new JScrollPane(lyDoKham, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JPanel mucLyDo = GiaoDienChung.oNhap("Lý do khám", cuonLyDo);
        cuonLyDo.setPreferredSize(new Dimension(160, kichThuoc(72)));
        mucLyDo.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(94)));
        GiaoDienChung.them(tabLichSu, mucLyDo);
        GiaoDienChung.dinhDangTab(tabs, 6);
        tabs.addTab("Thông tin bệnh nhân", thongTin);
        tabs.addTab("Hồ sơ bệnh án", tabBenhAn);
        tabs.addTab("Lịch sử tiếp nhận", tabLichSu);
        tabs.addChangeListener(e -> taiChiTiet());
        GiaoDienChung.them(form, tabs);
        GiaoDienChung.them(form, thongBao);

        sua.addActionListener(e -> {
            goiY.stop();
            lanTim++;
            khoa(true);
            ghiNhan();
            ten.requestFocusInWindow();
        });
        moi.addActionListener(e -> {
            if (boNhap())
                dien();
        });
        luu.addActionListener(e -> {
            if (chon == null)
                return;
            BenhNhan b = new BenhNhan();
            b.setMaBN(chon.getMaBN());
            b.setHoTen(ten.getText().trim());
            b.setSoDienThoai(sdt.getText().trim());
            b.setNgaySinh(sinh.getNgay());
            b.setGioiTinh(gioiTinh.getSelectedIndex() == 0);
            b.setDiaChi(diaChi.getText().trim());
            lanTim++;
            chay(() -> {
                bus.luu(b);
                return b;
            }, x -> {
                dangSua = false;
                tai("Đã lưu thông tin bệnh nhân.", x.getMaBN());
            });
        });
    }

    private void xoaLichSu() {
        var cu = dangTaiLichSu;
        dangTaiLichSu = null;
        if (cu != null) cu.cancel(true);
        daTaiLichSu = false;
        lichSu.clear();
        lyDoKham.setText("");
        trangThaiLichSu.setText(chon == null ? CHON_BENH_NHAN : " ");
    }

    private void taiLichSu() {
        if (tabs.getSelectedComponent() != tabLichSu || chon == null || daTaiLichSu || dangTaiLichSu != null)
            return;
        String maBN = chon.getMaBN();
        trangThaiLichSu.setText("Đang tải lịch sử tiếp nhận…");
        dangTaiLichSu = new SwingWorker<>() {
            @Override protected List<Object[]> doInBackground() throws Exception {
                return bus.layLichSu(maBN);
            }

            @Override protected void done() {
                if (dangTaiLichSu != this) return;
                dangTaiLichSu = null;
                try {
                    lichSu.addAll(get());
                    if (!lichSu.isEmpty()) dsLichSu.setSelectedIndex(0);
                    trangThaiLichSu.setText(lichSu.isEmpty() ? "Chưa có lượt tiếp nhận."
                            : lichSu.size() + " lượt tiếp nhận");
                    daTaiLichSu = true;
                } catch (ExecutionException loi) {
                    trangThaiLichSu.setText("Chưa tải được lịch sử. Mở lại tab để thử lại.");
                } catch (InterruptedException loi) {
                    Thread.currentThread().interrupt();
                    trangThaiLichSu.setText("Đã dừng tải lịch sử tiếp nhận.");
                }
            }
        };
        dangTaiLichSu.execute();
    }

    private void taiChiTiet() {
        if (tabs.getSelectedComponent() == tabBenhAn) tabBenhAn.tai();
        else taiLichSu();
    }

    private boolean chuaChonLoc() {
        return tim.getText().isBlank() && CHON_BO_LOC.equals(locBenhAn.getSelectedItem());
    }

    private void tai(String ketQua, String maChon) {
        goiY.stop();
        if (dangXuLy || dangSua) return;
        String tu = tim.getText().strip();
        Boolean coBenhAn = switch (chu(locBenhAn.getSelectedItem())) {
            case CO_BENH_AN -> Boolean.TRUE;
            case CHUA_CO_BENH_AN -> Boolean.FALSE;
            default -> null;
        };
        int lan = ++lanTim;
        hienKetQua(List.of());
        if (chuaChonLoc()) {
            ketQuaTim.setText(GOI_Y);
            if (ketQua != null)
                bao(ketQua, false);
            return;
        }
        ketQuaTim.setText("Đang tìm bệnh nhân…");
        new SwingWorker<List<ThongTinBenhNhan>, Void>() {
            protected List<ThongTinBenhNhan> doInBackground() throws Exception {
                return bus.timDanhSachLeTan(tu, coBenhAn);
            }

            protected void done() {
                if (lan != lanTim) return;
                try {
                    var m = get();
                    hienKetQua(m);
                    for (int i = 0; maChon != null && i < m.size(); i++) {
                        if (maChon.equals(m.get(i).benhNhan().getMaBN())) {
                            bang.setRowSelectionInterval(i, i);
                            break;
                        }
                    }
                    ketQuaTim.setText(m.isEmpty() ? "Không tìm thấy bệnh nhân phù hợp." : m.size() + " bệnh nhân");
                    if (ketQua != null) bao(ketQua, false);
                } catch (ExecutionException loi) {
                    ketQuaTim.setText("Chưa tải được danh sách. Bấm Tải lại để thử lại.");
                    if (ketQua != null) bao(ketQua, false);
                    else if (loi.getCause() instanceof SecurityException quyen) bao(quyen.getMessage(), true);
                } catch (InterruptedException loi) {
                    Thread.currentThread().interrupt();
                    ketQuaTim.setText("Đã dừng tải danh sách.");
                }
            }
        }.execute();
    }

    private void hienKetQua(List<ThongTinBenhNhan> ketQua) {
        ds = ketQua;
        dangDien = true;
        bang.clearSelection();
        model.setRowCount(0);
        for (ThongTinBenhNhan dong : ds) {
            BenhNhan b = dong.benhNhan();
            model.addRow(new Object[] { b.getMaBN(), b.getHoTen(), b.getSoDienThoai(), b.getNgaySinh(),
                    b.isGioiTinh() ? "Nam" : "Nữ", dong.coBenhAn() ? dong.maHSBA() : "Chưa có" });
        }
        dangDien = false;
        chonBenhNhan(null);
    }

    private void chonBenhNhan(BenhNhan moi) {
        chon = moi;
        tabBenhAn.xoa(chon == null ? null : chon.getMaBN());
        xoaLichSu();
        dien();
        taiChiTiet();
    }

    private void dien() {
        ma.setText(chon == null ? "" : chon.getMaBN());
        ten.setText(chon == null ? "" : chon.getHoTen());
        sdt.setText(chon == null ? "" : chon.getSoDienThoai());
        diaChi.setText(chon == null ? "" : chu(chon.getDiaChi()));
        sinh.setNgay(chon == null ? null : chon.getNgaySinh());
        gioiTinh.setSelectedIndex(chon == null ? -1 : chon.isGioiTinh() ? 0 : 1);
        khoa(false);
        ghiNhan();
    }

    @Override
    protected void khoa(boolean suaForm) {
        super.khoa(suaForm);
        ma.setEditable(false);
        lyDoKham.setEditable(false);
        tabBenhAn.khoaDoc();
        tabs.setEnabledAt(tabs.indexOfComponent(tabBenhAn), !suaForm);
        tabs.setEnabledAt(tabs.indexOfComponent(tabLichSu), !suaForm);
        for (Component c : new Component[] { bang, tim, locBenhAn, hienTatCa, taiLai }) c.setEnabled(!suaForm);
    }

    @Override
    protected String anhThanhPhan(Component c) {
        return c == tabLichSu || c == tabBenhAn ? "" : super.anhThanhPhan(c);
    }

    @Override
    public void removeNotify() {
        goiY.stop();
        lanTim++;
        tabBenhAn.xoa(null);
        xoaLichSu();
        super.removeNotify();
    }
}
