package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.GiaoDienChung.chuanHoaTimKiem;
import static iuh.se.nhom19.gui.GiaoDienChung.kichThuoc;
import static iuh.se.nhom19.gui.MoHinhBangTrangThai.DANG_AP_DUNG;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Insets;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import iuh.se.nhom19.bus.DichVuBUS;
import iuh.se.nhom19.bus.GoiDieuTriBUS;
import iuh.se.nhom19.entity.DichVu;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.entity.record.GoiDieuTri;
import iuh.se.nhom19.utils.PhienDangNhap;
import iuh.se.nhom19.utils.ThoiGian;

final class TraCuuTuVanGUI extends JPanel {
    static final String TEN_TRANG = "Tra cứu & Tư vấn";

    TraCuuTuVanGUI(PhienDangNhap phien) {
        this(new DichVuBUS(phien), new GoiDieuTriBUS(phien));
    }

    TraCuuTuVanGUI(DichVuBUS dichVu, GoiDieuTriBUS goi) {
        super(new BorderLayout(0, 14));
        setBackground(GiaoDienChung.NEN);
        setBorder(GiaoDienChung.khoangDem(22, 24, 22, 24));
        add(GiaoDienChung.chu(TEN_TRANG, 22, true), BorderLayout.NORTH);

        var tabDichVu = new DanhMuc<>("dịch vụ", dichVu::traCuuLeTan, TraCuuTuVanGUI::dongDichVu,
                TraCuuTuVanGUI::hienDichVu, new int[] { 78, 242, 65, 118, 55, 124 },
                "Mã DV", "Tên dịch vụ", "Đơn vị", "Đơn giá", "Phút", "Trạng thái");
        GiaoDienChung.chuaDuChuCot(tabDichVu.bang, 3, "Theo nhóm răng");
        var tabGoi = new DanhMuc<>("gói điều trị", goi::traCuuLeTan, TraCuuTuVanGUI::dongGoi,
                TraCuuTuVanGUI::hienGoi, new int[] { 100, 245, 110, 92, 122 },
                "Mã gói", "Tên gói", "Giá duyệt", "Số dịch vụ", "Trạng thái");
        var tabs = new JTabbedPane();
        GiaoDienChung.dinhDangTab(tabs);
        tabs.addTab("Dịch vụ", tabDichVu);
        tabs.addTab("Gói điều trị", tabGoi);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == tabGoi) tabGoi.tai();
            else tabDichVu.tai();
        });
        add(tabs, BorderLayout.CENTER);
        tabDichVu.tai();
    }

    private static Object[] dongDichVu(DichVu d) {
        return new Object[] { d.getMaDV(), d.getTenDV(), d.getDonViTinh(),
                d.isGiaTheoNhomRang() ? "Theo nhóm răng" : ThoiGian.tien(d.getDonGia()),
                d.getThoiGianThucHien(), DANG_AP_DUNG };
    }

    private static Object[] dongGoi(GoiDieuTri g) {
        return new Object[] { g.maGoi(), g.ten(), giaGoi(g), g.cacDichVu().size(), DANG_AP_DUNG };
    }

    private static void hienDichVu(JPanel form, DichVu d) {
        muc(form, "Mã dịch vụ", d.getMaDV(), 1);
        muc(form, "Tên dịch vụ", d.getTenDV(), 2);
        muc(form, "Trạng thái", DANG_AP_DUNG, 1);
        muc(form, "Đơn vị · Thời lượng dự kiến", d.getDonViTinh() + " · " + d.getThoiGianThucHien() + " phút", 1);
        muc(form, "Phạm vi điều trị", d.getPhamVi().toString(), 1);
        if (d.isGiaTheoNhomRang()) {
            String giaNhom = Arrays.stream(NhomRang.values()).map(nhom -> nhom + " · "
                    + (d.getGiaNhom().containsKey(nhom) ? ThoiGian.tien(d.getGiaNhom().get(nhom)) : "Chưa có giá"))
                    .collect(Collectors.joining("\n"));
            muc(form, "Đơn giá theo nhóm răng", giaNhom, 4);
        } else {
            muc(form, "Đơn giá", ThoiGian.tien(d.getDonGia()), 1);
        }
        muc(form, "Mô tả", noiDung(d.getMoTa(), "Chưa có mô tả."), 3);
    }

    private static void hienGoi(JPanel form, GoiDieuTri g) {
        muc(form, "Mã gói", g.maGoi(), 1);
        muc(form, "Tên gói", g.ten(), 2);
        muc(form, "Trạng thái", DANG_AP_DUNG, 1);
        muc(form, "Giá duyệt", giaGoi(g), 1);
        muc(form, "Ghi chú chính sách", noiDung(g.ghiChu(), "Chưa có ghi chú."), 3);
        String dichVu = g.cacDichVu().stream().map(d -> d.getMaDV() + " · " + d.getTenDV())
                .collect(Collectors.joining("\n"));
        muc(form, "Dịch vụ đang áp dụng trong gói", noiDung(dichVu, "Chưa có dịch vụ đang áp dụng trong gói."), 8);
    }

    private static String giaGoi(GoiDieuTri g) {
        return g.gia() == null ? "Chờ duyệt giá" : ThoiGian.tien(g.gia());
    }

    private static String noiDung(String text, String macDinh) {
        return text == null || text.isBlank() ? macDinh : text;
    }

    private static void muc(JPanel form, String nhan, String noiDung, int soDong) {
        var text = new JTextArea(noiDung, 0, 20);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setBackground(GiaoDienChung.NEN);
        text.setForeground(GiaoDienChung.CHU);
        text.setMargin(new Insets(kichThuoc(5), kichThuoc(8), kichThuoc(5), kichThuoc(8)));
        text.setCaretPosition(0);
        var cuon = new JScrollPane(text, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.setBorder(GiaoDienChung.vien(GiaoDienChung.VIEN));
        var o = GiaoDienChung.oNhap(nhan, cuon);
        int cao = kichThuoc(16 * soDong + 14);
        cuon.setPreferredSize(new Dimension(220, cao));
        o.setMaximumSize(new Dimension(Integer.MAX_VALUE, cao + kichThuoc(20)));
        GiaoDienChung.them(form, o);
    }

    private static final class DanhMuc<T> extends ManHinhGUI {
        private final String tenLoai;
        private final Callable<List<T>> nguon;
        private final Function<T, Object[]> dong;
        private final BiConsumer<JPanel, T> chiTiet;
        private final JTextField tim = new JTextField();
        private final NutHienTatCa hienTatCa = new NutHienTatCa(tim, this::loc);
        private final TableRowSorter<DefaultTableModel> sapXep = new TableRowSorter<>(model);
        private List<T> ds = List.of();
        private boolean daTai;

        DanhMuc(String tenLoai, Callable<List<T>> nguon, Function<T, Object[]> dong,
                BiConsumer<JPanel, T> chiTiet, int[] doRong, String... cot) {
            super(null, cot);
            this.tenLoai = tenLoai;
            this.nguon = nguon;
            this.dong = dong;
            this.chiTiet = chiTiet;
            setBorder(BorderFactory.createEmptyBorder());
            themLoc(GiaoDienChung.oNhap("Tìm mã / tên", tim));
            themLoc(hienTatCa);
            PhongCachLichHen.bang(bang, false);
            bang.setRowHeight(kichThuoc(38));
            bang.setRowSorter(sapXep);
            for (int i = 0; i < doRong.length; i++)
                bang.getColumnModel().getColumn(i).setPreferredWidth(doRong[i]);
            GiaoDienChung.chuaDuChuCot(bang, cot.length - 1, DANG_AP_DUNG + " ");
            khungBang.removeAll();
            khungBang.add(PhongCachLichHen.cuonBang(bang), BorderLayout.CENTER);
            thongBao.setBorder(GiaoDienChung.khoangDem(8, 0, 0, 0));
            khungBang.add(thongBao, BorderLayout.SOUTH);
            bang.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && !dangDien) hienChiTiet();
            });
            GiaoDienChung.theoDoiNhap(tim, () -> {
                if (hienTatCa.doiTuKhoa()) loc();
            });
            loc();
        }

        void tai() {
            if (daTai || dangXuLy) return;
            chay(nguon, duLieu -> {
                daTai = true;
                ds = duLieu;
                for (T muc : ds) model.addRow(dong.apply(muc));
                loc();
            });
            thongBao.setForeground(GiaoDienChung.PHU);
            thongBao.setText("Đang tải danh mục…");
        }

        private void loc() {
            String tu = chuanHoaTimKiem(tim.getText());
            boolean choTim = tu.isEmpty() && !hienTatCa.isSelected();
            dangDien = true;
            sapXep.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
                @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                    return !choTim && (chuanHoaTimKiem(e.getStringValue(0)).contains(tu)
                            || chuanHoaTimKiem(e.getStringValue(1)).contains(tu));
                }
            });
            dangDien = false;
            hienChiTiet();
            if (daTai) {
                thongBao.setForeground(GiaoDienChung.PHU);
                int soMuc = bang.getRowCount();
                thongBao.setText(choTim ? "Nhập từ khóa hoặc bấm Hiển thị tất cả."
                        : soMuc == 0 ? "Không có " + tenLoai + " phù hợp." : soMuc + " " + tenLoai);
            }
        }

        private void hienChiTiet() {
            form.removeAll();
            int chon = bang.getSelectedRow();
            if (chon < 0) {
                var goiY = GiaoDienChung.chu("Chọn " + tenLoai + " để xem chi tiết.", 13, false);
                goiY.setForeground(GiaoDienChung.PHU);
                GiaoDienChung.them(form, goiY);
            } else {
                chiTiet.accept(form, ds.get(bang.convertRowIndexToModel(chon)));
            }
            form.revalidate();
            form.repaint();
        }
    }
}
