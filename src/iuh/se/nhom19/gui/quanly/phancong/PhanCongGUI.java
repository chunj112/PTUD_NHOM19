package iuh.se.nhom19.gui.quanly.phancong;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.entity.nhansu.PhongKham;
import iuh.se.nhom19.bus.nhansu.NhanSuBUS;
import iuh.se.nhom19.bus.nhansu.PhanCongBUS;
import iuh.se.nhom19.entity.enums.CaLam;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.gui.common.components.BangLichPhanCong;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.layout.ManHinhGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public class PhanCongGUI extends ManHinhGUI {
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");
    private final PhanCongBUS bus;
    private List<PhanCong> ds = List.of();
    private PhanCong chon;
    private final JTextField ma = new JTextField(), tuGio = new JTextField(), denGio = new JTextField(),
            ghiChu = new JTextField(), tim = new JTextField();
    private final BoChonNgay ngay = new BoChonNgay(), ngayXem = new BoChonNgay();
    private final JComboBox<NhanVien> nv = new JComboBox<>();
    private final JComboBox<PhongKham> pk = new JComboBox<>();
    private final JComboBox<CaLam> ca = new JComboBox<>(CaLam.values());
    private final JComboBox<String> locPhong = new JComboBox<>(new String[] { "Tất cả phòng", "Không có phòng" });
    private final JButton huy = PhongCachLichHen.nut("Hủy phân công", false);
    private final JLabel trong = GiaoDienChung.chu(" ", 13, false);
    private final BangLichPhanCong lich;
    private LocalDate ngayDangXem;

    public PhanCongGUI(PhienDangNhap phien) {
        this(new PhanCongBUS(phien), new NhanSuBUS(phien));
    }

    PhanCongGUI(PhanCongBUS bus, NhanSuBUS nhanSuBUS) {
        super("Phân công lịch làm việc");
        this.bus = bus;
        lich = new BangLichPhanCong(bang, model, true);
        ngayDangXem = ngayXem.getNgay();
        themLoc(PhongCachLichHen.oNhap("Tuần chứa ngày", ngayXem));
        themLoc(PhongCachLichHen.oNhap("Tên hoặc mã nhân viên", tim));
        themLoc(PhongCachLichHen.oNhap("Phòng", locPhong));
        ngayXem.setPreferredSize(new Dimension(116, 40));
        tim.setPreferredSize(new Dimension(158, 40));
        locPhong.setPreferredSize(new Dimension(120, 40));
        JButton truoc = PhongCachLichHen.nut("‹ Tuần trước", false);
        JButton sau = PhongCachLichHen.nut("Tuần sau ›", false);
        JButton tuanNay = PhongCachLichHen.nut("Tuần này", false);
        JPanel dieuHuong = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        dieuHuong.setOpaque(false);
        dieuHuong.add(truoc);
        dieuHuong.add(tuanNay);
        dieuHuong.add(sau);
        trai.add(dieuHuong, BorderLayout.SOUTH);
        truoc.addActionListener(e -> chonNgay(ngayDangXem.minusWeeks(1)));
        sau.addActionListener(e -> chonNgay(ngayDangXem.plusWeeks(1)));
        tuanNay.addActionListener(e -> chonNgay(ThoiGian.homNay()));

        GiaoDienChung.them(form, PhongCachLichHen.oNhap("Mã phân công", ma));
        GiaoDienChung.them(form, PhongCachLichHen.oNhap("Nhân viên *", nv));
        GiaoDienChung.them(form, PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày làm *", ngay),
                PhongCachLichHen.oNhap("Ca *", ca)));
        GiaoDienChung.them(form, PhongCachLichHen.hang(PhongCachLichHen.oNhap("Giờ bắt đầu *", tuGio),
                PhongCachLichHen.oNhap("Giờ kết thúc *", denGio)));
        GiaoDienChung.them(form, PhongCachLichHen.oNhap("Phòng (không áp dụng cho Lễ tân)", pk));
        GiaoDienChung.them(form, PhongCachLichHen.oNhap("Nội dung / ghi chú", ghiChu));
        them.setText("Thêm phân công");
        sua.setText("Sửa phân công");
        luu.setText("Lưu phân công");
        GiaoDienChung.nutNguyHiem(huy);
        for (JButton b : new JButton[] { them, sua, moi, luu })
            PhongCachLichHen.caoNut(b);
        GiaoDienChung.them(form, hangNut(them, sua));
        GiaoDienChung.them(form, hangNut(moi, huy, luu));
        GiaoDienChung.them(form, thongBao);

        nv.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v instanceof NhanVien n
                        ? n.getMaNV() + " · " + n.getHoTen() + " · " + n.getChucVu().getTenHienThi()
                        : "Chọn nhân viên", i, s, f);
            }
        });
        pk.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v instanceof PhongKham p
                        ? p.getMaPhong() + " · " + p.getTenPhong() : "Không chọn phòng", i, s, f);
            }
        });

        khungBang.removeAll();
        khungBang.add(PhongCachLichHen.cuonBang(bang), BorderLayout.CENTER);
        trong.setHorizontalAlignment(SwingConstants.CENTER);
        khungBang.add(trong, BorderLayout.SOUTH);
        lich.khiChon(pc -> {
            if (pc == chon || dangDien || dangXuLy) return;
            if (!boNhap()) {
                lich.chon(chon);
                return;
            }
            chon = pc;
            dien();
        });
        them.addActionListener(e -> {
            bang.clearSelection();
            chon = null;
            dien();
            khoa(true);
            ma.setText("Tự cấp khi lưu");
            ghiNhan();
            nv.requestFocusInWindow();
        });
        sua.addActionListener(e -> {
            if (chon != null && duocSua()) {
                khoa(true);
                ghiNhan();
            }
        });
        moi.addActionListener(e -> {
            if (boNhap()) dien();
        });
        ca.addActionListener(e -> {
            if (dangSua && !dangDien && ca.getSelectedItem() instanceof CaLam caChon) {
                tuGio.setText(caChon.getGioSomNhat().format(GIO));
                denGio.setText(caChon.getGioMuonNhat().format(GIO));
            }
        });
        nv.addActionListener(e -> capNhatPhong());
        luu.addActionListener(e -> luu());
        huy.addActionListener(e -> {
            if (chon == null || !xacNhan("Hủy phân công " + chon.getMaPC() + "?")) return;
            String k = chon.getMaPC();
            chay(() -> {
                bus.huy(k);
                return k;
            }, x -> tai("Đã hủy phân công."));
        });
        ngayXem.addActionListener(e -> chonNgay(ngayXem.getNgay()));
        tim.addActionListener(e -> locBang());
        locPhong.addActionListener(e -> {
            if (!dangDien) locBang();
        });

        lich.ve(ngayDangXem, List.of());
        dien();
        chay(() -> {
            List<NhanVien> nhanVien = nhanSuBUS.layDanhSach();
            return new DanhMuc(nhanVien, bus.layPhong());
        }, m -> {
            dangDien = true;
            pk.addItem(null);
            for (NhanVien n : m.nhanVien())
                if (n.isTrangThaiLamViec() && n.getChucVu() != ChucVu.NHAN_VIEN_QUAN_LY)
                    nv.addItem(n);
            for (PhongKham p : m.phong()) {
                pk.addItem(p);
                locPhong.addItem(p.getMaPhong());
            }
            dangDien = false;
            tai(null);
        });
    }

    private record DanhMuc(List<NhanVien> nhanVien, List<PhongKham> phong) { }

    private JPanel hangNut(JButton... cacNut) {
        JPanel hangNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        hangNut.setOpaque(false);
        for (JButton nut : cacNut) hangNut.add(nut);
        hangNut.setMaximumSize(new Dimension(Integer.MAX_VALUE, hangNut.getPreferredSize().height));
        return hangNut;
    }

    private boolean xacNhan(String thongDiep) {
        return JOptionPane.showConfirmDialog(this, thongDiep, "Xác nhận", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void chonNgay(LocalDate ngayChon) {
        boolean duocChon = ngayChon != null && !dangXuLy && boNhap();
        if (duocChon) ngayDangXem = ngayChon;
        ngayXem.setNgay(ngayDangXem);
        if (duocChon) tai(null);
    }

    private void tai(String ketQua) {
        LocalDate tu = BangLichPhanCong.batDauTuan(ngayDangXem);
        LocalDate den = tu.plusDays(6);
        ds = List.of();
        chon = null;
        veBang();
        dien();
        chay(() -> bus.layDanhSach(tu, den), m -> {
            ds = m;
            veBang();
            dien();
            if (ketQua != null) bao(ketQua, false);
        });
    }

    private void locBang() {
        if (dangXuLy || !boNhap()) return;
        veBang();
        dien();
    }

    private void veBang() {
        dangDien = true;
        String tu = tim.getText().trim().toLowerCase(Locale.ROOT);
        LocalDate batDau = BangLichPhanCong.batDauTuan(ngayDangXem);
        LocalDate ketThuc = batDau.plusDays(6);
        int chiSoPhong = locPhong.getSelectedIndex();
        List<PhanCong> hienThi = ds.stream()
                .filter(pc -> BangLichPhanCong.trongKhoang(pc, batDau, ketThuc))
                .filter(pc -> pc.getNhanVien().getChucVu() != ChucVu.NHAN_VIEN_QUAN_LY)
                .filter(pc -> (pc.getNhanVien().getMaNV() + " " + pc.getNhanVien().getHoTen())
                        .toLowerCase(Locale.ROOT).contains(tu))
                .filter(pc -> chiSoPhong == 0 || (chiSoPhong == 1 ? pc.getPhong() == null
                        : pc.getMaPhongHienThi().equals(locPhong.getSelectedItem())))
                .toList();
        lich.ve(ngayDangXem, hienThi);
        if (chon != null && !hienThi.contains(chon)) chon = null;
        lich.chon(chon);
        trong.setText("Không có phân công phù hợp trong tuần đang xem.");
        trong.setVisible(hienThi.isEmpty());
        dangDien = false;
    }

    private void dien() {
        dangDien = true;
        ma.setText(chon == null ? "" : chon.getMaPC());
        ngay.setNgay(chon == null ? ThoiGian.homNay().plusDays(1) : chon.getNgayLam());
        ca.setSelectedItem(chon == null ? CaLam.SANG : chon.getCaLam());
        tuGio.setText((chon == null ? CaLam.SANG.getGioSomNhat() : chon.getGioBatDau()).format(GIO));
        denGio.setText((chon == null ? CaLam.SANG.getGioMuonNhat() : chon.getGioKetThuc()).format(GIO));
        ghiChu.setText(chon == null ? "" : chu(chon.getNoiDungCongViec()));
        nv.setSelectedItem(null);
        pk.setSelectedItem(null);
        if (chon != null) {
            NhanVien nguoi = chon.getNhanVien();
            // Ca cũ của người đã nghỉ vẫn giữ thông tin nhân viên và phòng ban đầu.
            nv.getModel().setSelectedItem(nguoi);
            pk.getModel().setSelectedItem(chon.getPhong());
            for (int i = 0; i < nv.getItemCount(); i++)
                if (nv.getItemAt(i).getMaNV().equals(nguoi.getMaNV())) nv.setSelectedIndex(i);
            for (int i = 0; i < pk.getItemCount(); i++)
                if (pk.getItemAt(i) != null && chon.getPhong() != null
                        && pk.getItemAt(i).getMaPhong().equals(chon.getMaPhongHienThi())) pk.setSelectedIndex(i);
        }
        dangDien = false;
        khoa(false);
        ghiNhan();
    }

    private boolean dangDienRa() {
        return chon != null && !chon.getNgayLam().atTime(chon.getGioBatDau()).isAfter(ThoiGian.bayGio());
    }

    private boolean duocSua() {
        return chon != null && chon.getNhanVien().getChucVu() != ChucVu.NHAN_VIEN_QUAN_LY
                && chon.getNgayLam().atTime(chon.getGioKetThuc()).isAfter(ThoiGian.bayGio());
    }

    @Override
    protected void khoa(boolean suaForm) {
        super.khoa(suaForm);
        ma.setEditable(false);
        ngay.setEditable(suaForm && !dangDienRa());
        ca.setEnabled(suaForm && !dangDienRa());
        tuGio.setEditable(suaForm && !dangDienRa());
        sua.setEnabled(!suaForm && duocSua());
        huy.setEnabled(!suaForm && chon != null && !dangDienRa());
        capNhatPhong();
    }

    private void capNhatPhong() {
        NhanVien n = (NhanVien) nv.getSelectedItem();
        boolean leTan = n != null && n.getChucVu() == ChucVu.LE_TAN;
        if (leTan && dangSua && !dangDien) pk.setSelectedItem(null);
        pk.setEnabled(dangSua && n != null && !leTan);
    }

    private void luu() {
        try {
            PhanCong pc = new PhanCong();
            pc.setMaPC(chon == null ? null : chon.getMaPC());
            pc.setNhanVien((NhanVien) nv.getSelectedItem());
            pc.setPhong((PhongKham) pk.getSelectedItem());
            pc.setNgayLam(ngay.getNgay());
            pc.setCaLam((CaLam) ca.getSelectedItem());
            pc.setGioBatDau(gioNhap(tuGio, chon == null ? null : chon.getGioBatDau()));
            pc.setGioKetThuc(gioNhap(denGio, chon == null ? null : chon.getGioKetThuc()));
            pc.setNoiDungCongViec(ghiChu.getText().trim());
            if (chon != null && (pc.getNhanVien() == null
                    || !pc.getNhanVien().getMaNV().equals(chon.getNhanVien().getMaNV())
                    || !pc.getMaPhongHienThi().equals(chon.getMaPhongHienThi())
                    || !java.util.Objects.equals(pc.getNgayLam(), chon.getNgayLam())
                    || pc.getCaLam() != chon.getCaLam()
                    || !pc.getGioBatDau().equals(chon.getGioBatDau())
                    || !pc.getGioKetThuc().equals(chon.getGioKetThuc()))
                    && !xacNhan("Lưu thay đổi về nhân viên, phòng hoặc thời gian của phân công?")) return;
            chay(() -> bus.luu(pc), ma -> {
                khoa(false);
                ngayDangXem = pc.getNgayLam();
                ngayXem.setNgay(ngayDangXem);
                tai("Đã lưu phân công " + ma);
            });
        } catch (java.time.format.DateTimeParseException e) {
            bao("Giờ nhập theo HH:mm.", true);
        }
    }

    private LocalTime gioNhap(JTextField o, LocalTime cu) {
        String gio = o.getText().trim();
        // HH:mm để trình bày; giữ chính xác giá trị đã lưu nếu người dùng chỉ sửa ghi chú.
        return cu != null && gio.equals(cu.format(GIO)) ? cu : LocalTime.parse(gio, GIO);
    }
}
