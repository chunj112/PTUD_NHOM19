package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.GiaoDienChung.kichThuoc;

import java.awt.BorderLayout;
import java.awt.Component;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import iuh.se.nhom19.bus.HoSoBenhNhanBUS;
import iuh.se.nhom19.entity.BenhNhan;
import iuh.se.nhom19.entity.record.ThongTinBenhNhan;
import iuh.se.nhom19.utils.PhienDangNhap;

final class QuanLyBenhNhanGUI extends ManHinhGUI {
    private static final String CHON_BO_LOC = "Chọn tình trạng bệnh án", TAT_CA = "Tất cả",
            CO_BENH_AN = "Có bệnh án", CHUA_CO_BENH_AN = "Chưa có bệnh án";

    private final HoSoBenhNhanBUS bus;
    private final TableRowSorter<DefaultTableModel> sapXep = new TableRowSorter<>(model);
    private final JTextField tim = new JTextField(), ma = new JTextField(), ten = new JTextField(),
            sdt = new ONhapSoDienThoai(), diaChi = new JTextField();
    private final BoChonNgay sinh = new BoChonNgay((LocalDate) null);
    private final JComboBox<String> gioiTinh = new JComboBox<>(new String[] { "Nam", "Nữ" });
    private final JComboBox<String> locBenhAn = new JComboBox<>(new String[] {
            CHON_BO_LOC, TAT_CA, CO_BENH_AN, CHUA_CO_BENH_AN });
    private final NutHienTatCa hienTatCa = new NutHienTatCa(tim, locBenhAn, TAT_CA, this::loc);
    private final JButton taiLai = PhongCachLichHen.nut("Tải lại", false);
    private final JLabel soLuong = GiaoDienChung.chu(" ", 12, false);
    private final JTabbedPane tabs = new JTabbedPane();
    private final HoSoBenhAnPanel benhAn;
    private List<ThongTinBenhNhan> ds = new ArrayList<>();
    private ThongTinBenhNhan chon;

    QuanLyBenhNhanGUI(PhienDangNhap phien) {
        this(new HoSoBenhNhanBUS(phien));
    }

    QuanLyBenhNhanGUI(HoSoBenhNhanBUS bus) {
        super("Bệnh nhân & hồ sơ bệnh án", "Mã BN", "Họ tên", "SĐT", "Ngày sinh", "Giới tính", "Mã bệnh án");
        this.bus = bus;
        benhAn = new HoSoBenhAnPanel(this, bus::layBenhAnQuanLy, bus::layPhieuKhamQuanLy);
        taoDanhSach();
        taoChiTiet();
        khoa(false);
        loc();
        tai();
    }

    private void taoDanhSach() {
        themLoc(GiaoDienChung.oNhap("Tìm mã / tên / SĐT", tim));
        themLoc(GiaoDienChung.oNhap("Hồ sơ bệnh án", locBenhAn));
        themLoc(hienTatCa);
        themLoc(taiLai);
        PhongCachLichHen.bang(bang, false);
        bang.setRowHeight(kichThuoc(38));
        bang.setRowSorter(sapXep);
        int[] doRong = { 108, 162, 100, 90, 82, 110 };
        for (int i = 0; i < doRong.length; i++)
            bang.getColumnModel().getColumn(i).setPreferredWidth(doRong[i]);
        if (GiaoDienChung.doDayVien() > 1) {
            GiaoDienChung.chuaDuChuCot(bang, 0, "BN88888888");
            GiaoDienChung.chuaDuChuCot(bang, 2, "0888888888");
            GiaoDienChung.chuaDuChuCot(bang, 3, "28/08/2000");
            GiaoDienChung.chuaDuChuCot(bang, 4, "Nam");
            GiaoDienChung.chuaDuChuCot(bang, 5, "HS88888888");
        }
        khungBang.removeAll();
        khungBang.add(PhongCachLichHen.cuonBang(bang), BorderLayout.CENTER);
        soLuong.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        soLuong.setForeground(GiaoDienChung.PHU);
        khungBang.add(soLuong, BorderLayout.SOUTH);
        GiaoDienChung.theoDoiNhap(tim, () -> {
            if (hienTatCa.doiTuKhoa()) loc();
        });
        locBenhAn.addActionListener(e -> {
            if (hienTatCa.doiBoLoc()) loc();
        });
        taiLai.addActionListener(e -> tai());
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien && !dangXuLy && !dangSua)
                chonDongHienTai();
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
        sua.addActionListener(e -> {
            khoa(true);
            ghiNhan();
            ten.requestFocusInWindow();
        });
        moi.addActionListener(e -> { if (boNhap()) dienThongTin(); });
        luu.addActionListener(e -> luuThongTin());

        GiaoDienChung.dinhDangTab(tabs);
        tabs.addTab("Thông tin bệnh nhân", thongTin);
        tabs.addTab("Hồ sơ bệnh án", benhAn);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == benhAn) benhAn.tai();
        });
        GiaoDienChung.them(form, tabs);
        GiaoDienChung.them(form, thongBao);
    }

    private void loc() {
        String tu = tim.getText().strip().toLowerCase(Locale.ROOT);
        String trangThai = chu(locBenhAn.getSelectedItem());
        dangDien = true;
        sapXep.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                ThongTinBenhNhan dong = ds.get(e.getIdentifier());
                BenhNhan b = dong.benhNhan();
                boolean khopBenhAn = switch (trangThai) {
                    case TAT_CA -> true;
                    case CO_BENH_AN -> dong.coBenhAn();
                    case CHUA_CO_BENH_AN -> !dong.coBenhAn();
                    default -> !tu.isEmpty();
                };
                return khopBenhAn && (b.getMaBN().toLowerCase(Locale.ROOT).contains(tu)
                        || b.getHoTen().toLowerCase(Locale.ROOT).contains(tu) || b.getSoDienThoai().contains(tu)
                        || chu(dong.maHSBA()).toLowerCase(Locale.ROOT).contains(tu));
            }
        });
        dangDien = false;
        hienSoLuong();
        chonDongHienTai();
    }

    private void tai() {
        String maChon = chon == null ? null : chon.benhNhan().getMaBN();
        chay(bus::layDanhSachQuanLy, rows -> hienDanhSach(new ArrayList<>(rows), maChon));
    }

    private void hienDanhSach(List<ThongTinBenhNhan> duLieu, String maChon) {
        dangDien = true;
        ds = duLieu;
        model.setRowCount(0);
        int dongChon = -1;
        for (int i = 0; i < ds.size(); i++) {
            ThongTinBenhNhan dong = ds.get(i);
            BenhNhan b = dong.benhNhan();
            model.addRow(new Object[] { b.getMaBN(), b.getHoTen(), b.getSoDienThoai(), b.getNgaySinh(),
                    b.isGioiTinh() ? "Nam" : "Nữ", dong.coBenhAn() ? dong.maHSBA() : "Chưa có" });
            if (b.getMaBN().equals(maChon)) dongChon = i;
        }
        int dongXem = dongChon < 0 ? -1 : bang.convertRowIndexToView(dongChon);
        if (dongXem < 0) bang.clearSelection();
        else bang.setRowSelectionInterval(dongXem, dongXem);
        dangDien = false;
        hienSoLuong();
        dienBenhNhan(dongDangChon());
    }

    private void hienSoLuong() {
        if (CHON_BO_LOC.equals(locBenhAn.getSelectedItem()) && tim.getText().isBlank())
            soLuong.setText("Nhập từ khóa hoặc chọn Hiển thị tất cả.");
        else
            soLuong.setText(bang.getRowCount() == 0 ? "Không có bệnh nhân phù hợp." : bang.getRowCount() + " bệnh nhân");
    }

    private void chonDongHienTai() {
        ThongTinBenhNhan moi = dongDangChon();
        if (chon != moi) dienBenhNhan(moi);
    }

    private ThongTinBenhNhan dongDangChon() {
        int dong = bang.getSelectedRow();
        return dong < 0 ? null : ds.get(bang.convertRowIndexToModel(dong));
    }

    private void dienBenhNhan(ThongTinBenhNhan benhNhan) {
        chon = benhNhan;
        benhAn.xoa(chon == null ? null : chon.benhNhan().getMaBN());
        dienThongTin();
        if (tabs.getSelectedComponent() == benhAn) benhAn.tai();
    }

    private void dienThongTin() {
        BenhNhan b = chon == null ? null : chon.benhNhan();
        ma.setText(b == null ? "" : b.getMaBN());
        ten.setText(b == null ? "" : b.getHoTen());
        sdt.setText(b == null ? "" : b.getSoDienThoai());
        diaChi.setText(b == null ? "" : chu(b.getDiaChi()));
        sinh.setNgay(b == null ? null : b.getNgaySinh());
        gioiTinh.setSelectedIndex(b == null ? -1 : b.isGioiTinh() ? 0 : 1);
        khoa(false);
        ghiNhan();
    }

    private void luuThongTin() {
        if (chon == null) return;
        int dong = ds.indexOf(chon);
        var moi = new BenhNhan(chon.benhNhan().getMaBN(), ten.getText().strip(), gioiTinh.getSelectedIndex() == 0,
                sinh.getNgay(), sdt.getText().strip(), diaChi.getText().strip());
        String maHSBA = chon.maHSBA();
        chay(() -> {
            bus.luuQuanLy(moi);
            return ThongTinBenhNhan.tuMaBenhAn(moi, maHSBA);
        }, daLuu -> {
            ds.set(dong, daLuu);
            hienDanhSach(ds, moi.getMaBN());
            bao("Đã lưu thông tin bệnh nhân.", false);
        });
    }

    @Override protected void khoa(boolean suaForm) {
        super.khoa(suaForm);
        ma.setEditable(false);
        benhAn.khoaDoc();
        for (Component c : new Component[] { bang, tim, locBenhAn, hienTatCa, taiLai }) c.setEnabled(!suaForm);
    }

    @Override protected String anhThanhPhan(Component c) {
        return c == benhAn ? "" : super.anhThanhPhan(c);
    }

    @Override public void removeNotify() {
        benhAn.xoa(null);
        super.removeNotify();
    }
}
