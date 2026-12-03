package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.MoHinhBangTrangThai.DANG_AP_DUNG;
import static iuh.se.nhom19.gui.MoHinhBangTrangThai.NGUNG_AP_DUNG;

import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;
import iuh.se.nhom19.bus.DichVuBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.utils.*;

public class DichVuGUI extends ManHinhGUI {
    private static final int COT_TRANG_THAI = 5;
    private static final String TAT_CA = "Tất cả", CHON_TRANG_THAI = "Chọn trạng thái";
    private final DichVuBUS bus;
    private final MoHinhBangTrangThai moHinh = (MoHinhBangTrangThai) model;
    private final TableRowSorter<DefaultTableModel> sapXep = new TableRowSorter<>(model);
    private final JComboBox<DichVu.PhamVi> phamVi = new JComboBox<>(DichVu.PhamVi.values());
    private final JCheckBox theoNhom=new JCheckBox("Áp dụng giá theo nhóm răng");
    private final Map<NhomRang,JTextField> giaNhom=new EnumMap<>(NhomRang.class);
    private final JPanel bangGia=GiaoDienChung.doc();
    private List<DichVu> ds = new ArrayList<>();
    private DichVu chon;
    private final JTextField ma = new JTextField(), ten = new JTextField(), gia = new JTextField(),
            thoiLuong = new JTextField("45"), moTa = new JTextField(), tim = new JTextField();
    private final JComboBox<String> donVi = new JComboBox<>(new String[] { "Lần", "Răng" }),
            trangThai = new JComboBox<>(new String[] { DANG_AP_DUNG, NGUNG_AP_DUNG }),
            locThai = new JComboBox<>(new String[] { CHON_TRANG_THAI, TAT_CA, DANG_AP_DUNG, NGUNG_AP_DUNG });

    public DichVuGUI(PhienDangNhap phien) {
        this(phien, new DichVuBUS(phien));
    }

    DichVuGUI(PhienDangNhap phien, DichVuBUS bus) {
        super("Quản lý dịch vụ", new MoHinhBangTrangThai("Mã DV", "Tên dịch vụ", "Đơn vị", "Đơn giá", "Phút", "Trạng thái"));
        this.bus = bus;
        moHinh.gan(this, this::capNhatTrangThai, dong ->
                Boolean.TRUE.equals(model.getValueAt(dong, COT_TRANG_THAI))
                        && DichVuBUS.MA_DICH_VU_CO_BAN.equalsIgnoreCase(chu(model.getValueAt(dong, 0)))
                        ? "Khám răng cơ bản phải luôn áp dụng." : null);
        if (GiaoDienChung.doDayVien() > 1) {
            int[] doRong = { 80, 215, 84, 120, 65 };
            for (int i = 0; i < doRong.length; i++) bang.getColumnModel().getColumn(i).setPreferredWidth(doRong[i]);
        }
        sapXep.setSortsOnUpdates(true);
        bang.setRowSorter(sapXep);
        themLoc(GiaoDienChung.oNhap("Tìm mã / tên", tim));
        themLoc(GiaoDienChung.oNhap("Trạng thái", locThai));
        var hienTatCa = PhongCachLichHen.nut("Hiển thị tất cả", false);
        themLoc(hienTatCa);
        hienTatCa.addActionListener(e -> {
            locThai.setSelectedItem(TAT_CA);
            tim.setText("");
        });
        var duyetGia=PhongCachLichHen.nut("Duyệt giá ngoại lệ",false);
        themLoc(duyetGia);
        duyetGia.addActionListener(e->{
            var chu=SwingUtilities.getWindowAncestor(this);
            var d=new JDialog(chu,"Duyệt giá ngoại lệ",java.awt.Dialog.ModalityType.DOCUMENT_MODAL);
            d.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            d.add(new TuVanDieuTriGUI(phien,true));
            var vung=java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            d.setSize(Math.min(1040,vung.width-40),Math.min(670,vung.height-40));
            d.setLocationRelativeTo(chu);d.setVisible(true);
        });
        doi("Mã dịch vụ", ma, "Trạng thái", trangThai);
        dong("Tên dịch vụ *", ten);
        doi("Đơn vị *", donVi, "Đơn giá cố định", gia);
        dong("Phạm vi điều trị", phamVi);
        GiaoDienChung.them(form,theoNhom);
        for(var nhom:NhomRang.values())giaNhom.put(nhom,new JTextField());
        GiaoDienChung.them(bangGia,PhongCachLichHen.hang(
                PhongCachLichHen.oNhap("Răng cửa",giaNhom.get(NhomRang.CUA)),
                PhongCachLichHen.oNhap("Răng nanh",giaNhom.get(NhomRang.NANH))));
        GiaoDienChung.them(bangGia,PhongCachLichHen.hang(
                PhongCachLichHen.oNhap("Răng tiền hàm",giaNhom.get(NhomRang.TIEN_HAM)),
                PhongCachLichHen.oNhap("Răng hàm lớn",giaNhom.get(NhomRang.HAM_LON))));
        GiaoDienChung.them(bangGia,GiaoDienChung.chu("Ô trống · Chưa có giá cấu hình",12,false));
        GiaoDienChung.them(form,bangGia);
        theoNhom.addActionListener(e->hienGiaNhom());
        dong("Thời lượng mặc định (phút) *", thoiLuong);
        dong("Mô tả", moTa);
        nutForm();
        them.setText("Thêm dịch vụ");
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien && !dangXuLy && boNhap())
                docDongDaChon();
        });
        them.addActionListener(e -> {
            if (!boNhap())
                return;
            dangDien = true;
            bang.clearSelection();
            dangDien = false;
            chon = null;
            dien();
            khoa(true);
            ma.setText("Tự cấp khi lưu");
            ma.setEditable(false);
            ghiNhan();
        });
        sua.addActionListener(e -> {
            khoa(true);
            ma.setEditable(false);
            ghiNhan();
        });
        moi.addActionListener(e -> {
            if (boNhap())
                dien();
        });
        luu.addActionListener(e -> luu());
        GiaoDienChung.ganLocKhiTim(tim, locThai, CHON_TRANG_THAI, DANG_AP_DUNG, this::loc);
        khoa(false);
        loc();
        tai();
    }

    private void docDongDaChon() {
        int dong = bang.getSelectedRow();
        chon = dong < 0 ? null : ds.get(bang.convertRowIndexToModel(dong));
        dien();
    }

    private void loc() {
        xoaThongBao();
        String tuKhoa = tim.getText().strip().toLowerCase(Locale.ROOT);
        String boLoc = chu(locThai.getSelectedItem());
        dangDien = true;
        sapXep.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                boolean dangApDung = Boolean.TRUE.equals(e.getValue(COT_TRANG_THAI));
                boolean hienTheoTrangThai = switch (boLoc) {
                    case TAT_CA -> true;
                    case DANG_AP_DUNG -> dangApDung;
                    case NGUNG_AP_DUNG -> !dangApDung;
                    default -> !tuKhoa.isEmpty();
                };
                return hienTheoTrangThai && (e.getStringValue(0).toLowerCase(Locale.ROOT).contains(tuKhoa)
                        || e.getStringValue(1).toLowerCase(Locale.ROOT).contains(tuKhoa));
            }
        });
        dangDien = false;
        if (!dangSua && chon != null && bang.getSelectedRow() < 0)
            docDongDaChon();
    }

    private void capNhatTrangThai(int dong, boolean dangApDung) {
        DichVu d = ds.get(dong);
        chay(() -> {
            bus.capNhatTrangThai(d.getMaDV(), dangApDung);
            return dangApDung;
        }, daLuu -> {
            d.setDangApDung(daLuu);
            dangDien = true;
            moHinh.ghiTrangThai(dong, daLuu);
            dangDien = false;
            docDongDaChon();
            bao("Đã cập nhật trạng thái " + d.getMaDV() + ".", false);
        });
    }

    private void tai() {
        tai(null);
    }

    private void tai(String ketQua) {
        chay(bus::layDanhSach, m -> {
            ds = m;
            dangDien = true;
            model.setRowCount(0);
            for (DichVu d : m)
                model.addRow(new Object[] { d.getMaDV(), d.getTenDV(), d.getDonViTinh(),
                        d.isGiaTheoNhomRang()?"Theo nhóm răng":ThoiGian.tien(d.getDonGia()),
                        d.getThoiGianThucHien(), d.isDangApDung() });
            chon = null;
            dangDien = false;
            dien();
            if (ketQua != null)
                bao(ketQua, false);
        });
    }

    @Override
    protected void khoa(boolean sua) {
        super.khoa(sua);
        bang.repaint();
    }

    private void dien() {
        ma.setText(chon == null ? "" : chon.getMaDV());
        ten.setText(chon == null ? "" : chon.getTenDV());
        gia.setText(chon == null ? "" : chon.getDonGia().toPlainString());
        thoiLuong.setText(chon == null ? "45" : String.valueOf(chon.getThoiGianThucHien()));
        moTa.setText(chon == null ? "" : chu(chon.getMoTa()));
        donVi.setSelectedItem(chon == null ? "Lần" : chon.getDonViTinh());
        phamVi.setSelectedItem(chon == null ? DichVu.PhamVi.KHONG : chon.getPhamVi());
        trangThai.setSelectedIndex(chon != null && !chon.isDangApDung() ? 1 : 0);
        theoNhom.setSelected(chon!=null&&chon.isGiaTheoNhomRang());
        giaNhom.forEach((nhom,o)->{
            var so=chon==null?null:chon.getGiaNhom().get(nhom);
            o.setText(so==null?"":so.stripTrailingZeros().toPlainString());
        });
        hienGiaNhom();
        khoa(false);
        ghiNhan();
    }

    private void luu() {
        try {
            DichVu d = new DichVu();
            d.setMaDV(chon == null ? null : chon.getMaDV());
            d.setTenDV(ten.getText().trim());
            d.setDonViTinh(chu(donVi.getSelectedItem()));
            d.setPhamVi((DichVu.PhamVi) phamVi.getSelectedItem());
            String coDinh=gia.getText().trim();
            d.setDonGia(theoNhom.isSelected()&&coDinh.isEmpty()?BigDecimal.ZERO:new BigDecimal(coDinh));
            d.setThoiGianThucHien(Integer.parseInt(thoiLuong.getText().trim()));
            d.setMoTa(moTa.getText().trim());
            d.setDangApDung(trangThai.getSelectedIndex() == 0);
            d.setGiaTheoNhomRang(theoNhom.isSelected());
            var bang=new EnumMap<NhomRang,BigDecimal>(NhomRang.class);
            if(theoNhom.isSelected())giaNhom.forEach((nhom,o)->{
                if(!o.getText().isBlank())bang.put(nhom,DinhDangTienNhap.layTien(o.getText()));
            });
            d.setGiaNhom(bang);
            chay(() -> bus.luu(d), ma -> {
                dangSua = false;
                tai("Đã lưu " + ma);
            });
        } catch (IllegalArgumentException e) {
            bao("Đơn giá và thời lượng phải là số hợp lệ.", true);
        }
    }

    private void hienGiaNhom(){
        bangGia.setVisible(theoNhom.isSelected());
        form.revalidate();
        form.repaint();
    }

}
