package iuh.se.nhom19.gui.quanly.dichvu;

import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import iuh.se.nhom19.bus.danhmuc.DichVuBUS;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.gui.common.layout.ManHinhGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.utils.format.DinhDangTienNhap;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public class DichVuGUI extends ManHinhGUI {
    private final DichVuBUS bus;
    private final JComboBox<DichVu.PhamVi> phamVi = new JComboBox<>(DichVu.PhamVi.values());
    private final JComboBox<DichVu.Nhom> nhom = new JComboBox<>(DichVu.Nhom.values());
    private final JComboBox<String> locNhom = new JComboBox<>(new String[]{"Tất cả","Chỉnh nha","Dịch vụ khác"});
    private boolean dangDienNhom;
    private final JCheckBox theoNhom=new JCheckBox("Áp dụng giá theo nhóm răng");
    private final JCheckBox theoDoi=new JCheckBox("Theo dõi đã bao gồm trong phác đồ (0 đ)");
    private final Map<NhomRang,JTextField> giaNhom=new EnumMap<>(NhomRang.class);
    private final JPanel bangGia=GiaoDienChung.doc();
    private List<DichVu> ds = new ArrayList<>();
    private DichVu chon;
    private final JTextField ma = new JTextField(), ten = new JTextField(), gia = new JTextField(),
            thoiLuong = new JTextField("45"), moTa = new JTextField(), tim = new JTextField();
    private final JComboBox<String> donVi = new JComboBox<>(new String[] { "Lần", "Răng", "Gói" }),
            trangThai = new JComboBox<>(new String[] { "Đang áp dụng", "Ngừng áp dụng" }),
            locThai = new JComboBox<>(new String[] { "Tất cả", "Đang áp dụng", "Ngừng áp dụng" });

    public DichVuGUI(PhienDangNhap phien) {
        super("Quản lý dịch vụ", "Mã DV", "Tên dịch vụ", "Nhóm", "Đơn vị", "Đơn giá", "Phút", "Trạng thái");
        bus = new DichVuBUS(phien);
        themLoc(GiaoDienChung.oNhap("Tìm mã / tên", tim));
        themLoc(GiaoDienChung.oNhap("Trạng thái", locThai));
        themLoc(GiaoDienChung.oNhap("Nhóm dịch vụ", locNhom));
        var duyetGia=PhongCachLichHen.nut("Duyệt giá ngoại lệ",false);
        themLoc(duyetGia);
        duyetGia.addActionListener(e->{
            var chu=SwingUtilities.getWindowAncestor(this);
            var d=new JDialog(chu,"Duyệt giá ngoại lệ",java.awt.Dialog.ModalityType.DOCUMENT_MODAL);
            d.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            d.add(new DuyetGiaDieuTriGUI(phien));
            var vung=java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            d.setSize(Math.min(1040,vung.width-40),Math.min(670,vung.height-40));
            d.setLocationRelativeTo(chu);d.setVisible(true);
        });
        doi("Mã dịch vụ", ma, "Trạng thái", trangThai);
        doi("Tên dịch vụ *", ten, "Nhóm dịch vụ", nhom);
        doi("Đơn vị *", donVi, "Đơn giá cố định", gia);
        dong("Phạm vi điều trị", phamVi);
        GiaoDienChung.them(form,theoNhom);
        GiaoDienChung.them(form,theoDoi);
        theoDoi.addActionListener(e->{if(theoDoi.isSelected()){gia.setText("0");donVi.setSelectedItem("Lần");theoNhom.setSelected(false);hienGiaNhom();}});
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
            if (!e.getValueIsAdjusting() && !dangDien && !dangXuLy && boNhap()) {
                int r = bang.getSelectedRow();
                chon = r < 0 ? null : ds.get(bang.convertRowIndexToModel(r));
                dien();
            }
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
        tim.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                loc();
            }

            public void removeUpdate(DocumentEvent e) {
                loc();
            }

            public void changedUpdate(DocumentEvent e) {
                loc();
            }
        });
        locThai.addActionListener(e -> loc());
        locNhom.addActionListener(e -> loc());
        nhom.addActionListener(e -> capNhatNhom());
        phamVi.addActionListener(e -> {
            if(!dangDienNhom && nhom.getSelectedItem()==DichVu.Nhom.CHINH_NHA)
                donVi.setSelectedItem(phamVi.getSelectedItem()==DichVu.PhamVi.RANG?"Răng":"Gói");
        });
        khoa(false);
        tai();
    }

    private void loc() {
        xoaThongBao();
        TableRowSorter<DefaultTableModel> sx = new TableRowSorter<>(model);
        bang.setRowSorter(sx);
        sx.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                DichVu d = ds.get(e.getIdentifier());
                return (d.getMaDV() + d.getTenDV()).toLowerCase().contains(tim.getText().trim().toLowerCase())
                        && (locNhom.getSelectedIndex()==0 || d.laChinhNha()==(locNhom.getSelectedIndex()==1))
                        && (locThai.getSelectedIndex() == 0 || d.isDangApDung() == (locThai.getSelectedIndex() == 1));
            }
        });
    }

    private void tai() {
        tai(null);
    }

    private void tai(String ketQua) {
        chay(bus::layDanhSach, m -> {
            ds = m;
            dangDien = true;
            bang.setRowSorter(null);
            model.setRowCount(0);
            for (DichVu d : m)
                model.addRow(new Object[] { d.getMaDV(), d.getTenDV(), d.getNhom(), d.getDonViTinh(),
                        d.isTheoDoiTrongPhacDo()?"Theo dõi trong phác đồ":d.isGiaTheoNhomRang()?"Theo nhóm răng":ThoiGian.tien(d.getDonGia()),
                        d.getThoiGianThucHien(), d.isDangApDung() ? "Đang áp dụng" : "Ngừng áp dụng" });
            chon = null;
            dangDien = false;
            dien();
            loc();
            if (ketQua != null)
                bao(ketQua, false);
        });
    }

    private void dien() {
        ma.setText(chon == null ? "" : chon.getMaDV());
        ten.setText(chon == null ? "" : chon.getTenDV());
        gia.setText(chon == null ? "" : chon.getDonGia().toPlainString());
        thoiLuong.setText(chon == null ? "45" : String.valueOf(chon.getThoiGianThucHien()));
        moTa.setText(chon == null ? "" : chu(chon.getMoTa()));
        dangDienNhom=true;
        nhom.setSelectedItem(chon==null?DichVu.Nhom.KHAC:chon.getNhom());
        capNhatNhom();
        donVi.setSelectedItem(chon == null ? "Lần" : chon.getDonViTinh());
        phamVi.setSelectedItem(chon == null ? DichVu.PhamVi.KHONG : chon.getPhamVi());
        dangDienNhom=false;
        trangThai.setSelectedIndex(chon != null && !chon.isDangApDung() ? 1 : 0);
        theoNhom.setSelected(chon!=null&&chon.isGiaTheoNhomRang());
        theoDoi.setSelected(chon!=null&&chon.isTheoDoiTrongPhacDo());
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
            d.setNhom((DichVu.Nhom)nhom.getSelectedItem());
            d.setDonViTinh(chu(donVi.getSelectedItem()));
            d.setPhamVi((DichVu.PhamVi) phamVi.getSelectedItem());
            String coDinh=gia.getText().trim();
            d.setDonGia(theoNhom.isSelected()&&coDinh.isEmpty()?BigDecimal.ZERO:new BigDecimal(coDinh));
            d.setThoiGianThucHien(Integer.parseInt(thoiLuong.getText().trim()));
            d.setMoTa(moTa.getText().trim());
            d.setDangApDung(trangThai.getSelectedIndex() == 0);
            d.setGiaTheoNhomRang(theoNhom.isSelected());
            d.setTheoDoiTrongPhacDo(theoDoi.isSelected());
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

    private void capNhatNhom(){
        boolean chinhNha=nhom.getSelectedItem()==DichVu.Nhom.CHINH_NHA;
        var cu=(DichVu.PhamVi)phamVi.getSelectedItem();
        var pv=java.util.Arrays.stream(DichVu.PhamVi.values())
                .filter(p->chinhNha?p==DichVu.PhamVi.RANG||p.hamCoDinh()!=null:p.hamCoDinh()==null)
                .toArray(DichVu.PhamVi[]::new);
        phamVi.setModel(new DefaultComboBoxModel<>(pv));
        if(java.util.Arrays.asList(pv).contains(cu))phamVi.setSelectedItem(cu);
        theoDoi.setVisible(!chinhNha);theoNhom.setVisible(!chinhNha);
        if(chinhNha&&!dangDienNhom){
            theoDoi.setSelected(false);theoNhom.setSelected(false);
            giaNhom.values().forEach(o->o.setText(""));
            donVi.setSelectedItem(phamVi.getSelectedItem()==DichVu.PhamVi.RANG?"Răng":"Gói");
        }
        hienGiaNhom();
    }

    private void hienGiaNhom(){
        bangGia.setVisible(theoNhom.isSelected());
        form.revalidate();
        form.repaint();
    }
}
