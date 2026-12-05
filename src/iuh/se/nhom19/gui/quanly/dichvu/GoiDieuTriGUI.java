package iuh.se.nhom19.gui.quanly.dichvu;

import java.awt.Dimension;
import java.util.List;
import java.util.Objects;
import javax.swing.*;
import iuh.se.nhom19.bus.phacdo.GoiDieuTriBUS;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.phacdo.GoiDieuTri;
import iuh.se.nhom19.gui.common.layout.ManHinhGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.utils.format.DinhDangTienNhap;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public final class GoiDieuTriGUI extends ManHinhGUI {
    private final GoiDieuTriBUS bus;
    private final JTextField ten=new JTextField(), gia=new JTextField(), ghiChu=new JTextField();
    private final JCheckBox apDung=new JCheckBox("Đang áp dụng");
    private final JList<DichVu> dichVu=new JList<>();
    private List<GoiDieuTri> ds=List.of();
    private GoiDieuTri chon;

    public GoiDieuTriGUI(PhienDangNhap phien) {
        super("Gói điều trị","Tên gói","Giá duyệt","Số dịch vụ","Trạng thái");
        bus=new GoiDieuTriBUS(phien);
        PhongCachLichHen.bang(bang,false);
        bang.setRowHeight(40);
        dong("Tên gói *",ten);
        dong("Giá duyệt (VND) · để trống nếu chờ duyệt",gia);
        DinhDangTienNhap.gan(gia);
        dong("Ghi chú chính sách",ghiChu);
        GiaoDienChung.them(form,apDung);
        GiaoDienChung.them(form,GiaoDienChung.chu("Dịch vụ bao gồm · Ctrl để chọn nhiều",13,true));
        JScrollPane cuon=new JScrollPane(dichVu);
        cuon.setPreferredSize(new Dimension(0,125));
        GiaoDienChung.them(form,cuon);
        them.setText("Thêm gói");
        sua.setText("Sửa gói");
        luu.setText("Lưu gói");
        nutForm();
        bang.getSelectionModel().addListSelectionListener(e->{
            if (e.getValueIsAdjusting()||dangDien||dangXuLy) return;
            if (!boNhap()) {
                dangDien=true;
                int cu=ds.indexOf(chon);
                if (cu>=0) bang.setRowSelectionInterval(cu,cu);else bang.clearSelection();
                dangDien=false;
                return;
            }
            int i=bang.getSelectedRow();
            chon=i<0?null:ds.get(bang.convertRowIndexToModel(i));
            dien();
        });
        them.addActionListener(e->{
            chon=null;
            bang.clearSelection();
            dien();khoa(true);ghiNhan();
        });
        sua.addActionListener(e->{khoa(true);ghiNhan();});
        moi.addActionListener(e->{if(boNhap())dien();});
        luu.addActionListener(e->{
            try {
                var g=new GoiDieuTri(chon==null?null:chon.maGoi(),ten.getText().trim(),
                        gia.getText().isBlank()?null:DinhDangTienNhap.layTien(gia.getText()),
                        ghiChu.getText().trim(),apDung.isSelected(),
                        dichVu.getSelectedValuesList().stream().map(DichVu::getMaDV).toList());
                chay(()->bus.luu(g),this::tai);
            } catch(IllegalArgumentException loi) {bao("Nhập giá bằng VND nguyên dương.",true);}
        });
        dien();tai(null);
    }

    private void tai(String ma) {
        record Doc(List<GoiDieuTri> goi,List<DichVu> dv) { }
        chay(()->new Doc(bus.danhSachQuanLy(),bus.danhMuc()),moi->{
            ds=moi.goi();
            dichVu.setListData(moi.dv().toArray(DichVu[]::new));
            dangDien=true;
            model.setRowCount(0);
            chon=null;
            for (var g:ds) {
                model.addRow(new Object[]{g.ten(),g.gia()==null?"Chờ duyệt giá":ThoiGian.tien(g.gia()),g.dichVu().size(),
                        g.dangApDung()?"Đang áp dụng":"Ngừng áp dụng"});
                if (Objects.equals(ma,g.maGoi())) chon=g;
            }
            if (chon!=null) bang.setRowSelectionInterval(ds.indexOf(chon),ds.indexOf(chon));
            dangDien=false;
            dien();
            if(ma!=null) bao("Đã lưu gói điều trị.",false);
        });
    }

    private void dien() {
        ten.setText(chon==null?"":chon.ten());
        gia.setText(chon==null||chon.gia()==null?"":chon.gia().stripTrailingZeros().toPlainString());
        ghiChu.setText(chon==null?"":chon.ghiChu());
        apDung.setSelected(chon==null||chon.dangApDung());
        dichVu.clearSelection();
        if (chon!=null) for(int i=0;i<dichVu.getModel().getSize();i++)
            if(chon.dichVu().contains(dichVu.getModel().getElementAt(i).getMaDV())) dichVu.addSelectionInterval(i,i);
        khoa(false);
        ghiNhan();
    }

    @Override protected void khoa(boolean sua) {
        super.khoa(sua);
        dichVu.setEnabled(sua);
    }
}
