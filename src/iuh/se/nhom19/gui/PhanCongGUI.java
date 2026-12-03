package iuh.se.nhom19.gui;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

public class PhanCongGUI extends ManHinhGUI {
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final List<ChucVu> VAI_TRO = List.of(ChucVu.NHA_SI, ChucVu.Y_TA, ChucVu.LE_TAN);
    private static final Color NEN_TAB_CHON = Color.decode("#E7F4F6");
    private final PhanCongBUS bus;
    private List<PhanCong> ds = List.of();
    private List<NhanVien> nhanVienHoatDong = List.of();
    private List<PhongKham> phongHoatDong = List.of();
    private ChucVu vaiTroDangXem = VAI_TRO.getFirst();
    private PhanCong chon;
    private final JTextField ma = new JTextField(), tuGio = new JTextField(), denGio = new JTextField(),
            ghiChu = new JTextField(), tim = new JTextField();
    private final BoChonNgay ngay = new BoChonNgay(), ngayXem = new BoChonNgay();
    private final JComboBox<NhanVien> nv = new JComboBox<>();
    private final JComboBox<PhongKham> pk = new JComboBox<>();
    private final JComboBox<CaLam> ca = new JComboBox<>(CaLam.values());
    private final JComboBox<String> locPhong = new JComboBox<>();
    private final JTabbedPane tabVaiTro = new JTabbedPane();
    private final JButton huy = PhongCachLichHen.nut("Hủy phân công", false);
    private final JButton xepNgay = PhongCachLichHen.nut("Xếp ca tự động", true);
    private final JLabel trong = GiaoDienChung.chu(" ", 13, false);
    private final JLabel nhanNgayXep = GiaoDienChung.chu(" ", 15, true);
    private final JLabel tieuDeForm = GiaoDienChung.chu(" ", 17, true);
    private final JPanel dinhMuc = new JPanel(new GridLayout(1, 3, 10, 0));
    private final BangLichPhanCong lich;
    private LocalDate ngayDangXem;
    private boolean daTaiTuan;

    public PhanCongGUI(PhienDangNhap phien) {
        this(new PhanCongBUS(phien), new NhanSuBUS(phien));
    }

    PhanCongGUI(PhanCongBUS bus, NhanSuBUS nhanSuBUS) {
        super("Phân công lịch làm việc");
        this.bus = bus;
        lich = new BangLichPhanCong(bang, model, true);
        ngayDangXem = ngayXem.getNgay();
        themLoc(PhongCachLichHen.oNhap("Ngày xem", ngayXem));
        themLoc(PhongCachLichHen.oNhap("Tên hoặc mã nhân viên", tim));
        themLoc(PhongCachLichHen.oNhap("Phòng", locPhong));
        int caoLoc = GiaoDienChung.kichThuoc(40);
        ngayXem.setPreferredSize(new Dimension(116, caoLoc));
        tim.setPreferredSize(new Dimension(158, caoLoc));
        locPhong.setPreferredSize(new Dimension(120, caoLoc));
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

        GiaoDienChung.them(form, tieuDeForm);
        int cachNhan = GiaoDienChung.doDayVien() > 1 ? 4 : 7;
        themTruong(PhongCachLichHen.oNhap("Mã phân công", ma, cachNhan));
        themTruong(PhongCachLichHen.oNhap("Nhân viên *", nv, cachNhan));
        themTruong(PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày làm *", ngay, cachNhan),
                PhongCachLichHen.oNhap("Ca *", ca, cachNhan)));
        themTruong(PhongCachLichHen.hang(PhongCachLichHen.oNhap("Giờ bắt đầu", tuGio, cachNhan),
                PhongCachLichHen.oNhap("Giờ kết thúc", denGio, cachNhan)));
        themTruong(PhongCachLichHen.oNhap("Vị trí làm việc *", pk, cachNhan));
        themTruong(PhongCachLichHen.oNhap("Ghi chú", ghiChu, cachNhan));
        them.setText("Thêm phân công");
        sua.setText("Sửa phân công");
        luu.setText("Lưu phân công");
        GiaoDienChung.nutCheDo(them, true);
        GiaoDienChung.nutNguyHiem(huy);
        for (JButton b : new JButton[] { them, sua, moi, luu })
            PhongCachLichHen.caoNut(b);
        GiaoDienChung.them(form, hangNut(them, sua));
        GiaoDienChung.them(form, hangNut(moi, huy, luu));
        GiaoDienChung.them(form, thongBao);

        nv.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v instanceof NhanVien n
                        ? n.getMaNV() + " · " + n.getHoTen()
                        : "Chọn " + vaiTroDangXem.getTenHienThi().toLowerCase(Locale.ROOT), i, s, f);
            }
        });
        pk.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v instanceof PhongKham p
                        ? p.getMaPhong() + " · " + p.getTenPhong() : "Không chọn phòng", i, s, f);
            }
        });

        khoiTaoLichTheoVaiTro();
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
        xepNgay.addActionListener(e -> xepNgayDangXem());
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

        napDanhMucTheoVaiTro();
        lich.ve(ngayDangXem, List.of());
        dien();
        veDinhMuc();
        chay(() -> {
            List<NhanVien> nhanVien = nhanSuBUS.layDanhSach();
            return new DanhMuc(nhanVien, bus.layPhong());
        }, m -> {
            nhanVienHoatDong = m.nhanVien().stream().filter(NhanVien::isTrangThaiLamViec).toList();
            phongHoatDong = m.phong();
            napDanhMucTheoVaiTro();
            tai(null);
        });
    }

    private record DanhMuc(List<NhanVien> nhanVien, List<PhongKham> phong) { }

    private void khoiTaoLichTheoVaiTro() {
        khungBang.removeAll();
        tabVaiTro.setOpaque(true);
        tabVaiTro.setBackground(GiaoDienChung.NEN);
        tabVaiTro.setFont(tabVaiTro.getFont().deriveFont(Font.BOLD, GiaoDienChung.coChu(14f)));
        tabVaiTro.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabVaiTro.putClientProperty("JTabbedPane.tabAreaAlignment", "fill");
        tabVaiTro.putClientProperty("JTabbedPane.tabAlignment", "center");
        tabVaiTro.putClientProperty("JTabbedPane.tabWidthMode", "equal");
        tabVaiTro.putClientProperty("JTabbedPane.tabHeight", GiaoDienChung.kichThuoc(40));
        tabVaiTro.putClientProperty("JTabbedPane.minimumTabWidth", 96);
        tabVaiTro.putClientProperty("JTabbedPane.tabAreaInsets", new Insets(0, 0, 0, 0));
        tabVaiTro.putClientProperty("JTabbedPane.showContentSeparator", false);
        tabVaiTro.putClientProperty("FlatLaf.style", "selectedBackground:#E7F4F6; selectedForeground:#075766;"
                + " underlineColor:#087E91; inactiveUnderlineColor:#087E91; hoverColor:#F0F8F9; tabSelectionHeight:3");
        tabVaiTro.setModel(new DefaultSingleSelectionModel() {
            @Override public void setSelectedIndex(int chiSo) {
                if (getSelectedIndex() < 0 || chiSo == getSelectedIndex() || (!dangXuLy && boNhap()))
                    super.setSelectedIndex(chiSo);
            }
        });
        for (ChucVu vaiTro : VAI_TRO) {
            JPanel trang = new JPanel(new BorderLayout());
            trang.setBackground(Color.WHITE);
            tabVaiTro.addTab(vaiTro.getTenHienThi(), trang);
        }
        JPanel hangXep = new JPanel(new BorderLayout(8, 0));
        hangXep.setOpaque(false);
        xepNgay.setToolTipText("Xếp các vị trí còn thiếu cho cả nha sĩ, y tá và lễ tân.");
        hangXep.add(nhanNgayXep, BorderLayout.CENTER);
        hangXep.add(xepNgay, BorderLayout.EAST);

        JPanel dauLich = GiaoDienChung.doc();
        PhongCachLichHen.them(dauLich, loc);
        GiaoDienChung.them(dauLich, hangXep);
        dinhMuc.setOpaque(false);
        GiaoDienChung.them(dauLich, dinhMuc);
        JLabel nhanNghi = GiaoDienChung.chu("Nghỉ giữa ca  12:00–13:00  ·  17:00–18:00", 11, false);
        nhanNghi.setForeground(GiaoDienChung.PHU);
        GiaoDienChung.them(dauLich, nhanNghi);

        JScrollPane cuonLich = PhongCachLichHen.cuonBang(bang);
        cuonLich.setBorder(GiaoDienChung.vien(GiaoDienChung.VIEN));
        JPanel noiDung = new JPanel(new BorderLayout(0, 4));
        noiDung.setOpaque(false);
        noiDung.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        noiDung.add(dauLich, BorderLayout.NORTH);
        noiDung.add(cuonLich, BorderLayout.CENTER);
        trong.setHorizontalAlignment(SwingConstants.CENTER);
        trong.setForeground(GiaoDienChung.PHU);
        trong.setVisible(false);
        noiDung.add(trong, BorderLayout.SOUTH);
        ((JPanel) tabVaiTro.getSelectedComponent()).add(noiDung, BorderLayout.CENTER);
        khungBang.add(tabVaiTro, BorderLayout.CENTER);
        tabVaiTro.addChangeListener(e -> {
            int tab = tabVaiTro.getSelectedIndex();
            if (tab < 0) return;
            vaiTroDangXem = VAI_TRO.get(tab);
            ((JPanel) tabVaiTro.getSelectedComponent()).add(noiDung, BorderLayout.CENTER);
            chon = null;
            napDanhMucTheoVaiTro();
            veBang();
            dien();
            veDinhMuc();
            cuonLich.getViewport().setViewPosition(new Point());
        });
    }

    private void napDanhMucTheoVaiTro() {
        dangDien = true;
        DefaultComboBoxModel<NhanVien> nhanVien = new DefaultComboBoxModel<>();
        nhanVienHoatDong.stream().filter(n -> n.getChucVu() == vaiTroDangXem).forEach(nhanVien::addElement);
        nhanVien.setSelectedItem(null);
        nv.setModel(nhanVien);

        String phongDangLoc = (String) locPhong.getSelectedItem();
        DefaultComboBoxModel<PhongKham> phong = new DefaultComboBoxModel<>();
        phong.addElement(null);
        DefaultComboBoxModel<String> boLoc = new DefaultComboBoxModel<>(new String[] { "Tất cả phòng", "Không có phòng" });
        for (PhongKham p : phongHoatDong) {
            if (vaiTroDangXem == ChucVu.LE_TAN ? p.isBanLeTan() : p.isPhongDieuTri()) {
                phong.addElement(p);
                boLoc.addElement(p.getMaPhong());
            }
        }
        if (boLoc.getIndexOf(phongDangLoc) >= 0)
            boLoc.setSelectedItem(phongDangLoc);
        pk.setModel(phong);
        locPhong.setModel(boLoc);
        dangDien = false;
    }

    private void themTruong(JComponent truong) {
        truong.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(truong);
        form.add(Box.createVerticalStrut(GiaoDienChung.doDayVien() > 1 ? 4 : 6));
    }

    private JPanel hangNut(JButton... cacNut) {
        boolean gon = cacNut.length == 3 && GiaoDienChung.doDayVien() > 1;
        JPanel hangNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, gon ? 6 : 8, 0));
        hangNut.setOpaque(false);
        for (JButton nut : cacNut) {
            if (gon) GiaoDienChung.leNgangNut(nut, 6);
            hangNut.add(nut);
        }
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
        LocalDate tu = BangLichPhanCong.batDau(ngayDangXem, true);
        LocalDate den = tu.plusDays(6);
        ds = List.of();
        daTaiTuan = false;
        chon = null;
        veBang();
        dien();
        veDinhMuc();
        chay(() -> bus.layDanhSach(tu, den), m -> {
            ds = m;
            daTaiTuan = true;
            veBang();
            dien();
            veDinhMuc();
            if (ketQua != null) bao(ketQua, false);
        });
    }

    private void xepNgayDangXem() {
        LocalDate ngayXep = ngayDangXem;
        if (!xacNhan("Xếp các vị trí còn thiếu cho cả ba chức vụ trong các ca chưa bắt đầu ngày "
                + ngayXep.format(NGAY) + "?"))
            return;
        chay(() -> bus.xepNgay(ngayXep), soCa -> tai(soCa == 0
                ? "Các ca chưa bắt đầu của ngày này đã đủ người."
                : "Đã thêm " + soCa + " phân công cho ngày " + ngayXep.format(NGAY) + "."));
    }

    private void veDinhMuc() {
        nhanNgayXep.setText("Ca ngày " + ngayDangXem.format(NGAY));
        dinhMuc.removeAll();
        List<String> viTri = vaiTroDangXem == ChucVu.LE_TAN ? List.of(PhongKham.MA_BAN_LE_TAN)
                : PhongKham.PHONG_DIEU_TRI;
        for (CaLam khung : CaLam.values()) {
            List<String> daXep = ds.stream()
                    .filter(pc -> ngayDangXem.equals(pc.getNgayLam()) && pc.getCaLam() == khung && pc.dungKhungCa()
                            && pc.getNhanVien().getChucVu() == vaiTroDangXem)
                    .filter(pc -> pc.getPhong() != null && pc.getPhong().isTrangThaiHoatDong()
                            && pc.getNhanVien().isTrangThaiLamViec())
                    .map(PhanCong::getMaPhongHienThi).toList();
            List<String> thieu = viTri.stream().filter(phong -> !daXep.contains(phong)).toList();
            dinhMuc.add(theCa(khung, viTri.size(), thieu));
        }
        dinhMuc.revalidate();
        dinhMuc.repaint();
    }

    private JPanel theCa(CaLam khung, int soViTri, List<String> thieu) {
        boolean du = thieu.isEmpty();
        JPanel the = new JPanel(new BorderLayout(6, 3));
        the.setBackground(daTaiTuan && du ? NEN_TAB_CHON : GiaoDienChung.NEN);
        the.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GiaoDienChung.VIEN,
                GiaoDienChung.doDayVien(), true), GiaoDienChung.khoangDem(7, 9, 7, 9)));
        JPanel hang = new JPanel(new BorderLayout(4, 0));
        hang.setOpaque(false);
        hang.add(GiaoDienChung.chu(khung.toString(), 13, true), BorderLayout.CENTER);
        JLabel so = GiaoDienChung.chu(daTaiTuan ? (soViTri - thieu.size()) + "/" + soViTri : "–", 14, true);
        so.setForeground(daTaiTuan && du ? GiaoDienChung.XANH : GiaoDienChung.CHU_DAO);
        hang.add(so, BorderLayout.EAST);
        the.add(hang, BorderLayout.NORTH);

        JLabel gio = GiaoDienChung.chu(khung.getGioSomNhat().format(GIO) + "–" + khung.getGioMuonNhat().format(GIO),
                11, false);
        gio.setForeground(GiaoDienChung.PHU);
        the.add(gio, BorderLayout.CENTER);
        String trangThai = !daTaiTuan ? " " : du ? "Đủ người" : "Thiếu " + String.join(", ", thieu);
        JLabel nhan = GiaoDienChung.chu(trangThai, 11, false);
        nhan.setForeground(du ? GiaoDienChung.XANH : GiaoDienChung.VANG);
        if (daTaiTuan && !du) nhan.setToolTipText(trangThai);
        the.add(nhan, BorderLayout.SOUTH);
        return the;
    }

    private void locBang() {
        if (dangXuLy || !boNhap()) return;
        veBang();
        dien();
    }

    private void veBang() {
        dangDien = true;
        String tu = tim.getText().trim().toLowerCase(Locale.ROOT);
        LocalDate batDau = BangLichPhanCong.batDau(ngayDangXem, true);
        LocalDate ketThuc = batDau.plusDays(6);
        int chiSoPhong = locPhong.getSelectedIndex();
        List<PhanCong> hienThi = ds.stream()
                .filter(pc -> BangLichPhanCong.trongKhoang(pc, batDau, ketThuc))
                .filter(pc -> pc.getNhanVien().getChucVu() == vaiTroDangXem)
                .filter(pc -> (pc.getNhanVien().getMaNV() + " " + pc.getNhanVien().getHoTen())
                        .toLowerCase(Locale.ROOT).contains(tu))
                .filter(pc -> chiSoPhong == 0 || (chiSoPhong == 1 ? pc.getPhong() == null
                        : pc.getMaPhongHienThi().equals(locPhong.getSelectedItem())))
                .toList();
        lich.veTheoViTri(ngayDangXem, hienThi);
        if (chon != null && !hienThi.contains(chon)) chon = null;
        lich.chon(chon);
        trong.setText("Không có phân công " + vaiTroDangXem.getTenHienThi().toLowerCase(Locale.ROOT)
                + " phù hợp trong tuần đang xem.");
        trong.setVisible(daTaiTuan && hienThi.isEmpty());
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
        String tieuDe = suaForm ? (chon == null ? "Thêm phân công " : "Sửa phân công ") : "Phân công ";
        tieuDeForm.setText(tieuDe + vaiTroDangXem.getTenHienThi().toLowerCase(Locale.ROOT));
        ma.setEditable(false);
        ngay.setEditable(suaForm && !dangDienRa());
        ca.setEnabled(suaForm && !dangDienRa());
        tuGio.setEditable(false);
        denGio.setEditable(false);
        sua.setEnabled(!suaForm && duocSua());
        huy.setEnabled(!suaForm && chon != null && !dangDienRa());
        xepNgay.setEnabled(!suaForm && ngayDangXem.atTime(CaLam.TOI.getGioSomNhat()).isAfter(ThoiGian.bayGio()));
        capNhatPhong();
    }

    private void capNhatPhong() {
        if (dangDien)
            return;
        boolean leTan = vaiTroDangXem == ChucVu.LE_TAN;
        if (leTan && (dangSua || chon == null) && pk.getItemCount() > 1)
            pk.setSelectedIndex(1);
        pk.setEnabled(dangSua && !leTan && nv.getSelectedItem() != null);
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
