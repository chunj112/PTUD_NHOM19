package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.MoHinhBangTrangThai.DANG_AP_DUNG;
import static iuh.se.nhom19.gui.MoHinhBangTrangThai.NGUNG_AP_DUNG;

import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import iuh.se.nhom19.bus.GoiDieuTriBUS;
import iuh.se.nhom19.entity.DichVu;
import iuh.se.nhom19.entity.GoiDieuTri;
import iuh.se.nhom19.utils.*;

final class GoiDieuTriGUI extends ManHinhGUI {
    private static final String TAT_CA = "Tất cả", CHON_TRANG_THAI = "Chọn trạng thái";
    private final GoiDieuTriBUS bus;
    private final JTextField ten = new JTextField(), gia = new JTextField(), ghiChu = new JTextField(),
            timGoi = new JTextField(), timDichVu = new JTextField();
    private final JComboBox<String> locThai = new JComboBox<>(new String[] {
            CHON_TRANG_THAI, TAT_CA, DANG_AP_DUNG, NGUNG_AP_DUNG });
    private final MoHinhBangTrangThai moHinh = (MoHinhBangTrangThai) model;
    private final TableRowSorter<DefaultTableModel> sapXep = new TableRowSorter<>(model);
    private final JCheckBox apDung = new JCheckBox(DANG_AP_DUNG);
    private final JLabel nhanDichVu = GiaoDienChung.chu("Dịch vụ bao gồm", 13, true);
    private final JLabel soDichVu = GiaoDienChung.chu(" ", 12, false);
    private final JList<DichVu> dichVu = new JList<>();
    private final Set<String> dichVuDaChon = new TreeSet<>();
    private List<DichVu> danhMuc = List.of();
    private List<GoiDieuTri> ds = List.of();
    private GoiDieuTri chon;
    private boolean dangLocDichVu;

    GoiDieuTriGUI(PhienDangNhap phien) {
        this(new GoiDieuTriBUS(phien));
    }

    GoiDieuTriGUI(GoiDieuTriBUS bus) {
        super("Gói điều trị", new MoHinhBangTrangThai("Tên gói", "Giá duyệt", "Số dịch vụ", "Trạng thái"));
        this.bus = bus;
        PhongCachLichHen.bang(bang, false);
        bang.setRowHeight(GiaoDienChung.kichThuoc(40));
        moHinh.gan(this, this::capNhatTrangThai, dong -> null);
        if (GiaoDienChung.doDayVien() > 1) {
            bang.getColumnModel().getColumn(0).setPreferredWidth(245);
            bang.getColumnModel().getColumn(1).setPreferredWidth(135);
            bang.getColumnModel().getColumn(2).setPreferredWidth(102);
        }
        sapXep.setSortsOnUpdates(true);
        bang.setRowSorter(sapXep);
        themLoc(GiaoDienChung.oNhap("Tìm mã / tên", timGoi));
        themLoc(GiaoDienChung.oNhap("Trạng thái", locThai));
        JButton hienTatCa = PhongCachLichHen.nut("Hiển thị tất cả", false);
        themLoc(hienTatCa);
        hienTatCa.addActionListener(e -> {
            locThai.setSelectedItem(TAT_CA);
            timGoi.setText("");
        });
        GiaoDienChung.ganLocKhiTim(timGoi, locThai, CHON_TRANG_THAI, DANG_AP_DUNG, this::locGoi);

        dong("Tên gói *", ten);
        dong("Giá duyệt (VND) · để trống nếu chờ duyệt", gia);
        DinhDangTienNhap.gan(gia);
        dong("Ghi chú chính sách", ghiChu);
        GiaoDienChung.them(form, apDung);
        GiaoDienChung.them(form, nhanDichVu);
        dong("Tìm mã / tên dịch vụ", timDichVu);
        GiaoDienChung.theoDoiNhap(timDichVu, this::locDichVu);
        DefaultListCellRenderer hienDichVu = new DefaultListCellRenderer();
        dichVu.setCellRenderer((ds, d, i, s, f) -> hienDichVu.getListCellRendererComponent(ds,
                d.getMaDV() + " · " + d.getTenDV(), i, s, f));
        dichVu.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangLocDichVu && dangSua) {
                ListModel<DichVu> dangHien = dichVu.getModel();
                for (int i = 0; i < dangHien.getSize(); i++)
                    dichVuDaChon.remove(dangHien.getElementAt(i).getMaDV());
                for (DichVu d : dichVu.getSelectedValuesList())
                    dichVuDaChon.add(d.getMaDV());
                hienSoDichVu();
            }
        });
        JScrollPane cuon = new JScrollPane(dichVu);
        cuon.setPreferredSize(new Dimension(0, GiaoDienChung.kichThuoc(125)));
        GiaoDienChung.them(form, cuon);
        GiaoDienChung.them(form, soDichVu);
        them.setText("Thêm gói");
        sua.setText("Sửa gói");
        luu.setText("Lưu gói");
        nutForm();
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || dangDien || dangXuLy) return;
            GoiDieuTri moi = dongDangChon();
            if (Objects.equals(moi, chon)) return;
            if (!boNhap()) {
                dangDien = true;
                chonDong(chon);
                dangDien = false;
                return;
            }
            chon = moi;
            dien();
        });
        them.addActionListener(e -> {
            chon = null;
            dangDien = true;
            bang.clearSelection();
            dangDien = false;
            dien();
            batDauNhap();
        });
        sua.addActionListener(e -> batDauNhap());
        moi.addActionListener(e -> { if (boNhap()) dien(); });
        luu.addActionListener(e -> {
            try {
                var g = new GoiDieuTri(chon == null ? null : chon.maGoi(), ten.getText().trim(),
                        gia.getText().isBlank() ? null : DinhDangTienNhap.layTien(gia.getText()),
                        ghiChu.getText().trim(), apDung.isSelected(), List.copyOf(dichVuDaChon));
                chay(() -> bus.luu(g), this::tai);
            } catch (IllegalArgumentException loi) {
                bao("Nhập giá bằng VND nguyên dương.", true);
            }
        });
        locGoi();
        dien();
        tai(null);
    }

    private void locGoi() {
        String tuKhoa = timGoi.getText().strip().toLowerCase(Locale.ROOT);
        String trangThai = chu(locThai.getSelectedItem());
        dangDien = true;
        sapXep.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                GoiDieuTri g = ds.get(e.getIdentifier());
                boolean dungTrangThai = switch (trangThai) {
                    case TAT_CA -> true;
                    case DANG_AP_DUNG -> g.dangApDung();
                    case NGUNG_AP_DUNG -> !g.dangApDung();
                    default -> !tuKhoa.isEmpty();
                };
                return dungTrangThai && khopTuKhoa(tuKhoa, g.maGoi(), g.ten());
            }
        });
        dangDien = false;
        GoiDieuTri moi = dongDangChon();
        if (!dangSua && !Objects.equals(chon, moi)) {
            chon = moi;
            dien();
        }
    }

    private GoiDieuTri dongDangChon() {
        int dong = bang.getSelectedRow();
        return dong < 0 ? null : ds.get(bang.convertRowIndexToModel(dong));
    }

    private void chonDong(GoiDieuTri goi) {
        int dongModel = goi == null ? -1 : ds.indexOf(goi);
        int dongBang = dongModel < 0 ? -1 : bang.convertRowIndexToView(dongModel);
        if (dongBang < 0) bang.clearSelection();
        else bang.setRowSelectionInterval(dongBang, dongBang);
    }

    private void capNhatTrangThai(int dong, boolean dangApDung) {
        GoiDieuTri g = ds.get(dong);
        chay(() -> {
            bus.capNhatTrangThai(g.maGoi(), dangApDung);
            return new GoiDieuTri(g.maGoi(), g.ten(), g.gia(), g.ghiChu(), dangApDung, g.dichVu());
        }, daLuu -> {
            ds.set(dong, daLuu);
            dangDien = true;
            moHinh.ghiTrangThai(dong, daLuu.dangApDung());
            dangDien = false;
            if (chon == g) chon = daLuu;
            GoiDieuTri dangChon = dongDangChon();
            if (!Objects.equals(chon, dangChon)) {
                chon = dangChon;
                dien();
            } else if (chon == daLuu) {
                apDung.setSelected(daLuu.dangApDung());
                ghiNhan();
            }
            bao("Đã cập nhật trạng thái gói điều trị.", false);
        });
    }

    private void locDichVu() {
        String tuKhoa = timDichVu.getText().strip().toLowerCase(Locale.ROOT);
        List<DichVu> ketQua = danhMuc.stream()
                .filter(d -> (dangSua || dichVuDaChon.contains(d.getMaDV()))
                        && khopTuKhoa(tuKhoa, d.getMaDV(), d.getTenDV()))
                .toList();
        dangLocDichVu = true;
        dichVu.setListData(ketQua.toArray(DichVu[]::new));
        if (dangSua) {
            for (int i = 0; i < ketQua.size(); i++)
                if (dichVuDaChon.contains(ketQua.get(i).getMaDV())) dichVu.addSelectionInterval(i, i);
        }
        dangLocDichVu = false;
        hienSoDichVu();
    }

    private void hienSoDichVu() {
        soDichVu.setVisible(dangSua);
        soDichVu.setText("Đã chọn " + dichVuDaChon.size() + " dịch vụ");
    }

    private static boolean khopTuKhoa(String tuKhoa, String ma, String ten) {
        return chu(ma).toLowerCase(Locale.ROOT).contains(tuKhoa) || ten.toLowerCase(Locale.ROOT).contains(tuKhoa);
    }

    private void tai(String ma) {
        record Doc(List<GoiDieuTri> goi, List<DichVu> dv) { }
        chay(() -> new Doc(bus.danhSachQuanLy(), bus.danhMuc()), moi -> {
            dangDien = true;
            ds = new ArrayList<>(moi.goi());
            danhMuc = moi.dv();
            model.setRowCount(0);
            GoiDieuTri daLuu = null;
            for (var g : ds) {
                model.addRow(new Object[] { g.ten(), g.gia() == null ? "Chờ duyệt giá" : ThoiGian.tien(g.gia()),
                        g.dichVu().size(), g.dangApDung() });
                if (Objects.equals(ma, g.maGoi())) daLuu = g;
            }
            chonDong(daLuu);
            chon = dongDangChon();
            dangDien = false;
            dien();
            if (ma != null) bao("Đã lưu gói điều trị.", false);
        });
    }

    private void dien() {
        ten.setText(chon == null ? "" : chon.ten());
        gia.setText(chon == null || chon.gia() == null ? "" : chon.gia().stripTrailingZeros().toPlainString());
        ghiChu.setText(chon == null ? "" : chon.ghiChu());
        apDung.setSelected(chon == null || chon.dangApDung());
        dichVuDaChon.clear();
        if (chon != null) dichVuDaChon.addAll(chon.dichVu());
        khoa(false);
        timDichVu.setText("");
        locDichVu();
        ghiNhan();
    }

    private void batDauNhap() {
        khoa(true);
        timDichVu.setText("");
        locDichVu();
        ghiNhan();
    }

    @Override protected void khoa(boolean sua) {
        super.khoa(sua);
        bang.repaint();
        dichVu.setEnabled(sua);
        timDichVu.setEditable(sua || chon != null);
        nhanDichVu.setText(sua ? "Dịch vụ bao gồm · Ctrl để chọn nhiều" : "Dịch vụ bao gồm");
    }

    @Override protected String anhThanhPhan(Component c) {
        if (c == timDichVu) return "";
        if (c == dichVu) return dichVuDaChon.toString();
        return super.anhThanhPhan(c);
    }
}
