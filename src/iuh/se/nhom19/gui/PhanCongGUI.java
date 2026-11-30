package iuh.se.nhom19.gui;

import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;
import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

/**
 * Ma trận nhân viên × ngày. Mỗi ô chia hai vùng Sáng/Chiều có thể chọn riêng.
 */
public class PhanCongGUI extends ManHinhGUI {
    private final PhanCongBUS bus;
    private final NhanSuBUS nhanSuBUS;
    private List<PhanCong> ds = new ArrayList<>();
    private List<NhanVien> nhanVien = new ArrayList<>(), hang = new ArrayList<>();
    private PhanCong chon;
    private final JTextField ma = new JTextField(), tuGio = new JTextField(), denGio = new JTextField(),
            ghiChu = new JTextField(), tim = new JTextField();
    private final BoChonNgay ngay = new BoChonNgay(), ngayXem = new BoChonNgay();
    private final JComboBox<NhanVien> nv = new JComboBox<>();
    private final JComboBox<PhongKham> pk = new JComboBox<>();
    private final JComboBox<CaLam> ca = new JComboBox<>(CaLam.values());
    private final JComboBox<String> locPhong = new JComboBox<>(new String[] { "Tất cả phòng" });
    private final JButton huy = GiaoDienChung.nut("Hủy và xóa phân công", false);
    private LocalDate dau;

    public PhanCongGUI(PhienDangNhap phien) {
        super("Phân công lịch làm việc", "Nhân viên", "Chức vụ", "T2", "T3", "T4", "T5", "T6", "T7", "CN");
        bus = new PhanCongBUS(phien);
        nhanSuBUS = new NhanSuBUS(phien);
        themLoc(GiaoDienChung.oNhap("Tuần chứa ngày", ngayXem));
        themLoc(GiaoDienChung.oNhap("Nhân viên", tim));
        themLoc(GiaoDienChung.oNhap("Phòng", locPhong));
        JButton truoc = GiaoDienChung.nut("‹ Tuần trước", false), sau = GiaoDienChung.nut("Tuần sau ›", false),
                homNay = GiaoDienChung.nut("Hôm nay", false);
        JPanel nut = GiaoDienChung.hang(truoc, homNay, sau);
        trai.add(nut, BorderLayout.SOUTH);
        truoc.addActionListener(e -> doiTuan(-1));
        sau.addActionListener(e -> doiTuan(1));
        homNay.addActionListener(e -> {
            if (boNhap()) {
                ngayXem.setNgay(ThoiGian.homNay());
                tai();
            }
        });
        dong("Mã phân công", ma);
        dong("Nhân viên *", nv);
        doi("Ngày làm *", ngay, "Ca *", ca);
        doi("Giờ bắt đầu *", tuGio, "Giờ kết thúc *", denGio);
        dong("Phòng (không áp dụng cho Lễ tân)", pk);
        dong("Nội dung / ghi chú", ghiChu);
        nutForm();
        GiaoDienChung.nutNguyHiem(huy);
        GiaoDienChung.them(form, huy);
        them.setText("Thêm phân công");
        nv.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l,
                        v instanceof NhanVien n
                                ? n.getMaNV() + " · " + n.getHoTen() + " · " + n.getChucVu().getTenHienThi()
                                : "Chọn nhân viên", i, s, f);
            }
        });
        pk.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l,
                        v instanceof PhongKham p ? p.getMaPhong() + " · " + p.getTenPhong() : "Không chọn phòng", i, s, f);
            }
        });
        bang.setRowHeight(102);
        bang.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        bang.getColumnModel().getColumn(0).setPreferredWidth(150);
        bang.getColumnModel().getColumn(1).setPreferredWidth(75);
        for (int c = 2; c < 9; c++)
            bang.getColumnModel().getColumn(c).setPreferredWidth(68);
        bang.setCellSelectionEnabled(true);
        for (int i = 2; i < 9; i++)
            bang.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                    JPanel p = new JPanel(new GridLayout(2, 1, 0, 3));
                    p.setBorder(BorderFactory.createEmptyBorder(4, 3, 4, 3));
                    p.setBackground(
                            dau != null && dau.plusDays(c - 2).equals(ThoiGian.homNay()) ? Color.decode("#E7F4F6")
                                    : Color.WHITE);
                    if (v instanceof List<?> list)
                        for (CaLam ca : CaLam.values()) {
                            PhanCong co = null;
                            for (Object o : list)
                                if (o instanceof PhanCong pc && pc.getCaLam() == ca)
                                    co = pc;
                            JLabel nhan = GiaoDienChung.chu(
                                    co == null ? "—" : "<html>" + ca + "<br>" + co.getMaPhongHienThi() + "</html>",
                                    10, false);
                            nhan.setOpaque(co != null);
                            nhan.setBackground(co != null && chon != null && co.getMaPC().equals(chon.getMaPC())
                                    ? Color.decode("#D6EDF1")
                                    : GiaoDienChung.NEN);
                            nhan.setBorder(
                                    BorderFactory.createLineBorder(co == null ? Color.WHITE : GiaoDienChung.VIEN));
                            p.add(nhan);
                        }
                    return p;
                }
            });
        bang.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (dangXuLy || !boNhap())
                    return;
                int r = bang.rowAtPoint(e.getPoint()), c = bang.columnAtPoint(e.getPoint());
                if (r < 0 || c < 2)
                    return;
                CaLam ca = e.getY() - bang.getCellRect(r, c, true).y < bang.getRowHeight() / 2 ? CaLam.SANG
                        : CaLam.CHIEU;
                chon = null;
                for (PhanCong pc : ds)
                    if (pc.getNhanVien().getMaNV().equals(hang.get(r).getMaNV())
                            && pc.getNgayLam().equals(dau.plusDays(c - 2)) && pc.getCaLam() == ca
                            && (locPhong.getSelectedIndex() == 0
                                    || pc.getMaPhongHienThi().equals(locPhong.getSelectedItem())))
                        chon = pc;
                dien();
                bang.repaint();
            }
        });
        them.addActionListener(e -> {
            if (!boNhap())
                return;
            chon = null;
            bang.clearSelection();
            dien();
            khoa(true);
            ma.setEditable(false);
            ma.setText("Tự cấp khi lưu");
            ghiNhan();
        });
        sua.addActionListener(e -> {
            if (chon != null) {
                khoa(true);
                ma.setEditable(false);
                ghiNhan();
            }
        });
        moi.addActionListener(e -> {
            if (boNhap())
                dien();
        });
        ca.addActionListener(e -> {
            if (dangSua && ca.getSelectedItem() instanceof CaLam caChon) {
                tuGio.setText(caChon.getGioSomNhat().toString());
                denGio.setText(caChon.getGioMuonNhat().toString());
            }
        });
        nv.addActionListener(e -> capNhatPhong());
        luu.addActionListener(e -> luu());
        huy.addActionListener(e -> {
            if (chon != null && JOptionPane.showConfirmDialog(this, "Hủy và xóa phân công này?", "Xác nhận",
                    JOptionPane.YES_NO_OPTION) == 0) {
                String k = chon.getMaPC();
                chay(() -> {
                    bus.huy(k);
                    return k;
                }, x -> {
                    dangSua = false;
                    tai("Đã xóa phân công.");
                });
            }
        });
        ngayXem.addActionListener(e -> {
            if (boNhap())
                tai();
        });
        tim.addActionListener(e -> veBang());
        locPhong.addActionListener(e -> {
            if (!dangDien)
                veBang();
        });
        khoa(false);
        huy.setEnabled(false);
        chay(() -> {
            nhanVien = nhanSuBUS.layDanhSach();
            return bus.layPhong();
        }, m -> {
            dangDien = true;
            pk.addItem(null);
            for (NhanVien n : nhanVien)
                if (n.isTrangThaiLamViec())
                    nv.addItem(n);
            for (PhongKham p : m) {
                pk.addItem(p);
                locPhong.addItem(p.getMaPhong());
            }
            dangDien = false;
            tai();
        });
    }

    private void doiTuan(int buoc) {
        if (!boNhap())
            return;
        ngayXem.setNgay(ngayXem.getNgay().plusWeeks(buoc));
        tai();
    }

    private void tai() {
        tai(null);
    }

    private void tai(String ketQua) {
        dau = ngayXem.getNgay().with(DayOfWeek.MONDAY);
        LocalDate tu = dau;
        chay(() -> bus.layDanhSach(tu, tu.plusDays(6)), m -> {
            ds = m;
            chon = null;
            veBang();
            dien();
            if (ketQua != null)
                bao(ketQua, false);
        });
    }

    private void veBang() {
        xoaThongBao();
        dangDien = true;
        model.setRowCount(0);
        hang.clear();
        for (int i = 2; i < 9; i++)
            bang.getColumnModel().getColumn(i)
                    .setHeaderValue(new String[] { "T2", "T3", "T4", "T5", "T6", "T7", "CN" }[i - 2] + " · "
                            + dau.plusDays(i - 2).format(DateTimeFormatter.ofPattern("dd/MM")));
        bang.getTableHeader().repaint();
        for (NhanVien n : nhanVien) {
            if (!(n.getMaNV() + n.getHoTen()).toLowerCase().contains(tim.getText().trim().toLowerCase()))
                continue;
            // Chỉ đưa vào ma trận người có phân công trong tuần/phòng đang xem.
            boolean coPhanCong = false;
            for (PhanCong pc : ds)
                if (pc.getNhanVien().getMaNV().equals(n.getMaNV())
                        && (locPhong.getSelectedIndex() == 0
                                || pc.getMaPhongHienThi().equals(locPhong.getSelectedItem()))) {
                    coPhanCong = true;
                    break;
                }
            if (!coPhanCong)
                continue;
            Object[] dong = new Object[9];
            dong[0] = n.getMaNV() + " · " + n.getHoTen();
            dong[1] = n.getChucVu();
            for (int i = 0; i < 7; i++) {
                List<PhanCong> lich = new ArrayList<>();
                for (PhanCong pc : ds)
                    if (pc.getNhanVien().getMaNV().equals(n.getMaNV()) && pc.getNgayLam().equals(dau.plusDays(i))
                            && (locPhong.getSelectedIndex() == 0
                                    || pc.getMaPhongHienThi().equals(locPhong.getSelectedItem())))
                        lich.add(pc);
                lich.sort(Comparator.comparing(PhanCong::getGioBatDau));
                dong[i + 2] = lich;
            }
            hang.add(n);
            model.addRow(dong);
        }
        dangDien = false;
    }

    private void dien() {
        ma.setText(chon == null ? "" : chon.getMaPC());
        ngay.setNgay(chon == null ? ThoiGian.homNay().plusDays(1) : chon.getNgayLam());
        ca.setSelectedItem(chon == null ? CaLam.SANG : chon.getCaLam());
        tuGio.setText((chon == null ? CaLam.SANG.getGioSomNhat() : chon.getGioBatDau()).toString());
        denGio.setText((chon == null ? CaLam.SANG.getGioMuonNhat() : chon.getGioKetThuc()).toString());
        ghiChu.setText(chon == null ? "" : chu(chon.getNoiDungCongViec()));
        pk.setSelectedIndex(pk.getItemCount() > 0 ? 0 : -1);
        if (chon != null) {
            for (int i = 0; i < nv.getItemCount(); i++)
                if (nv.getItemAt(i).getMaNV().equals(chon.getNhanVien().getMaNV()))
                    nv.setSelectedIndex(i);
            for (int i = 0; i < pk.getItemCount(); i++)
                if (pk.getItemAt(i) != null && chon.getPhong() != null && pk.getItemAt(i).getMaPhong().equals(chon.getPhong().getMaPhong()))
                    pk.setSelectedIndex(i);
        }
        khoa(false);
        capNhatPhong();
        boolean duoc = chon != null
                && LocalDateTime.of(chon.getNgayLam(), chon.getGioBatDau()).isAfter(ThoiGian.bayGio());
        sua.setEnabled(duoc);
        huy.setEnabled(duoc);
        ghiNhan();
    }

    @Override
    protected void khoa(boolean sua) {
        super.khoa(sua);
        capNhatPhong();
    }

    private void capNhatPhong() {
        NhanVien n = (NhanVien) nv.getSelectedItem();
        boolean leTan = n != null && n.getChucVu() == ChucVu.LE_TAN;
        if (leTan) pk.setSelectedItem(null);
        pk.setEnabled(dangSua && !leTan);
    }

    private void luu() {
        try {
            PhanCong pc = new PhanCong();
            pc.setMaPC(chon == null ? null : chon.getMaPC());
            pc.setNhanVien((NhanVien) nv.getSelectedItem());
            pc.setPhong((PhongKham) pk.getSelectedItem());
            pc.setNgayLam(ngay.getNgay());
            pc.setCaLam((CaLam) ca.getSelectedItem());
            pc.setGioBatDau(LocalTime.parse(tuGio.getText()));
            pc.setGioKetThuc(LocalTime.parse(denGio.getText()));
            pc.setNoiDungCongViec(ghiChu.getText().trim());
            chay(() -> bus.luu(pc), ma -> {
                dangSua = false;
                tai("Đã lưu phân công " + ma);
            });
        } catch (java.time.format.DateTimeParseException e) {
            bao("Giờ nhập theo HH:mm.", true);
        }
    }
}
