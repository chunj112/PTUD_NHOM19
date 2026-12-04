package iuh.se.nhom19.gui;

import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import iuh.se.nhom19.bus.TaiChinhKeHoachBUS;
import iuh.se.nhom19.dao.KeHoachDieuTriDAO;
import iuh.se.nhom19.entity.DotDieuTri;
import iuh.se.nhom19.entity.enums.TrangThaiKeHoach;
import iuh.se.nhom19.utils.*;

final class TuVanDieuTriGUI extends JPanel {
    private static final DateTimeFormatter LUC=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final TaiChinhKeHoachBUS bus;
    private final String nhanVien;
    private final boolean duyetGia;
    private final JPanel giua=new JPanel(new BorderLayout());
    private final JLabel bao=GiaoDienChung.chu(" ",13,false), tieuDe=GiaoDienChung.chu("Chờ xác nhận chi phí",25,true);
    private final DefaultTableModel model=new DefaultTableModel(
            new String[]{"Bệnh nhân","SĐT","Phác đồ","Nha sĩ","Số đợt","Giá tham khảo","Trạng thái"},0) {
        @Override public boolean isCellEditable(int r,int c) { return false; }
    };
    private final JTable bang=new JTable(model);
    private final JTextField sdt = new ONhapSoDienThoai();
    private final JButton mo=PhongCachLichHen.nut("Tư vấn & xác nhận",true);
    private List<KeHoachDieuTriDAO.HangTuVan> ds=List.of();

    TuVanDieuTriGUI(PhienDangNhap phien) {
        this(phien,false);
    }

    TuVanDieuTriGUI(PhienDangNhap phien,boolean duyetGia) {
        this.duyetGia=duyetGia;
        if(duyetGia)mo.setText("Xem giá đề xuất");
        bus=new TaiChinhKeHoachBUS(phien);
        var n=phien.getTaiKhoan().getNhanVien();nhanVien=n.getHoTen()+" ("+n.getMaNV()+")";
        setLayout(new BorderLayout(0,12));setBackground(GiaoDienChung.NEN);
        setBorder(BorderFactory.createEmptyBorder(18,24,14,24));
        add(tieuDe,BorderLayout.NORTH);add(giua,BorderLayout.CENTER);add(bao,BorderLayout.SOUTH);
        PhongCachLichHen.bang(bang,false);
        bang.setRowHeight(GiaoDienChung.kichThuoc(42));bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var boLoc=new TableRowSorter<>(model);
        bang.setRowSorter(boLoc);
        TimSDTGUI.khiNhap(sdt,() -> {
            bang.clearSelection();
            String tu=sdt.getText().trim();
            boLoc.setRowFilter(new RowFilter<DefaultTableModel,Integer>() {
                @Override public boolean include(Entry<? extends DefaultTableModel,? extends Integer> dong) {
                    return TimSDTGUI.khop(dong.getStringValue(1),tu);
                }
            });
        });
        bang.getSelectionModel().addListSelectionListener(e->mo.setEnabled(bang.getSelectedRow()>=0));
        mo.addActionListener(e->{
            int r=bang.getSelectedRow();
            if(r>=0) {
                var x=ds.get(bang.convertRowIndexToModel(r));
                TacVuGUI.chay(this,bao,()->duyetGia?bus.moDuyetGia(x.maKHDT()):bus.moTuVan(x.maKHDT()),h->dien(x,h));
            }
        });
        tai();
    }

    private void tai() {
        tai(null);
    }

    private void tai(String thanhCong) {
        TacVuGUI.chay(this,bao,()->duyetGia?bus.choDuyetGia():bus.choTuVan(),rows->{
            ds=rows;
            model.setRowCount(0);
            for (var x:ds) model.addRow(new Object[]{x.benhNhan(),x.soDienThoai(),x.ten(),x.nhaSi(),x.soDot(),tien(x.gia()),
                    duyetGia||x.gia()==null?"Chờ Quản lý duyệt giá":"Chờ xác nhận chi phí"});
            var p=new JPanel(new BorderLayout(0,10));
            p.add(PhongCachLichHen.oNhap("SĐT bệnh nhân",sdt),BorderLayout.NORTH);
            if (ds.isEmpty()) {
                var rong=GiaoDienChung.chu(duyetGia?"Chưa có đề xuất giá ngoại lệ.":"Chưa có phác đồ chờ tư vấn.",15,false);
                rong.setHorizontalAlignment(SwingConstants.CENTER);
                p.add(rong,BorderLayout.CENTER);
            } else p.add(PhongCachLichHen.cuonBang(bang),BorderLayout.CENTER);
            var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
            var lamMoi=PhongCachLichHen.nut("Làm mới",false);
            lamMoi.addActionListener(e->tai());
            nut.add(lamMoi);nut.add(mo);mo.setEnabled(false);
            p.add(nut,BorderLayout.SOUTH);
            hien(duyetGia?"Chờ duyệt giá ngoại lệ":"Chờ xác nhận chi phí",p);
            if(thanhCong!=null){bao.setForeground(GiaoDienChung.XANH);bao.setText(thanhCong);}
        });
    }

    private void dien(KeHoachDieuTriDAO.HangTuVan x,TaiChinhKeHoachBUS.HoSoTuVan h) {
        var k=h.phacDo();
        if(k.isTinhTheoDonVi()){dienBaoGia(x,h);return;}
        boolean cho=k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI;
        var trai=GiaoDienChung.doc();
        GiaoDienChung.them(trai,nhan(x.benhNhan()+" · "+x.soDienThoai()+" · Nha sĩ "+x.nhaSi()));
        GiaoDienChung.them(trai,nhan("Mục tiêu: "+chu(k.getMucTieu())+"\nChẩn đoán: "+chu(k.getChanDoanLienQuan())
                +"\nRăng / phạm vi: "+chu(k.getPhamViDieuTri())+"\nDự kiến: "+k.getBatDau()+" – "+k.getKetThuc()));
        for (var d:k.getCacDot()) {
            var dichVu=d.getDichVuDuKien().stream().map(id->h.tenDichVu().getOrDefault(id,id)).toList();
            GiaoDienChung.them(trai,GiaoDienChung.chu(d.getThuTu()+". "+d.getTen(),14,true));
            GiaoDienChung.them(trai,nhan(String.join(", ",dichVu)+" · "+d.getThoiLuong()
                    +" phút/buổi · "+d.getSoBuoiDuKien()+" buổi"
                    +(d.getNoiDung()==null||d.getNoiDung().isBlank()?"":"\n"+d.getNoiDung())));
        }
        var baoGom=h.dichVuBaoGom().stream().map(id->h.tenDichVu().getOrDefault(id,id)).toList();
        GiaoDienChung.them(trai,nhan("Gói: "+h.goi().ten()+"\nBao gồm: "+String.join(", ",baoGom)
                +"\nDịch vụ phát sinh được tính riêng. Thu khi hoàn thành từng đợt và chốt phiếu."
                +(h.goi().ghiChu()==null||h.goi().ghiChu().isBlank()?"":"\n"+h.goi().ghiChu())));

        var phai=GiaoDienChung.doc();
        GiaoDienChung.them(phai,GiaoDienChung.chu("Giá áp dụng  "+tien(h.giaApDung()),18,true));
        Map<String,JTextField> phanBo=new LinkedHashMap<>();
        JLabel tong=GiaoDienChung.chu(" ",13,true);
        for (var d:k.getCacDot()) {
            var t=new JTextField(so(d.getSoTienDeXuat()));
            t.setEditable(cho);
            DinhDangTienNhap.gan(t);
            phanBo.put(d.getMaDot(),t);
            GiaoDienChung.them(phai,PhongCachLichHen.oNhap("Đợt "+d.getThuTu()+" · "+d.getTen(),t));
        }
        var chia=PhongCachLichHen.nut("Chia đều",false);
        if(cho) GiaoDienChung.them(phai,PhongCachLichHen.hang(tong,chia));else GiaoDienChung.them(phai,tong);
        chia.setEnabled(h.giaApDung()!=null&&h.giaApDung().compareTo(BigDecimal.valueOf(phanBo.size()))>=0);
        chia.addActionListener(e->{
            var don=h.giaApDung().divideToIntegralValue(BigDecimal.valueOf(phanBo.size()));
            int i=0;
            for(var f:phanBo.values()) f.setText(so(++i==phanBo.size()
                    ?h.giaApDung().subtract(don.multiply(BigDecimal.valueOf(i-1))):don));
        });
        Runnable capNhat=()->{
            try {
                BigDecimal t=doc(phanBo).values().stream().filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
                var lech=h.giaApDung()==null?null:h.giaApDung().subtract(t);
                tong.setText("Tổng "+tien(t)+(lech==null?"":lech.signum()==0?" · Đã khớp"
                        :lech.signum()>0?" · Còn thiếu "+tien(lech):" · Vượt "+tien(lech.abs())));
            } catch(IllegalArgumentException ex) {tong.setText("Kiểm tra số tiền đã nhập.");}
        };
        for(var t:phanBo.values()) t.getDocument().addDocumentListener(new DocumentListener(){
            @Override public void insertUpdate(DocumentEvent e){capNhat.run();}
            @Override public void removeUpdate(DocumentEvent e){capNhat.run();}
            @Override public void changedUpdate(DocumentEvent e){capNhat.run();}
        });
        capNhat.run();
        var dongY=new JComboBox<>(new String[]{"Chưa đồng ý","Bệnh nhân đồng ý"});
        dongY.setSelectedIndex(Boolean.TRUE.equals(k.getBenhNhanDongY())?1:0);
        dongY.setEnabled(cho);
        var ghiChu=new JTextField(k.getGhiChuThoaThuan());
        ghiChu.setEditable(cho);
        GiaoDienChung.them(phai,PhongCachLichHen.oNhap("Ý kiến bệnh nhân",dongY));
        GiaoDienChung.them(phai,PhongCachLichHen.oNhap("Ghi chú thỏa thuận",ghiChu));
        if (k.getLucChotGia()!=null)
            GiaoDienChung.them(phai,nhan("Đã xác nhận ngày "+LUC.format(k.getLucChotGia())+" · Nhân viên "+k.getMaNVChotGia()));
        else {
            GiaoDienChung.them(phai,nhan("Người xác nhận: "+nhanVien));
            if(k.getLucTuVan()!=null) GiaoDienChung.them(phai,nhan(
                    "Tư vấn gần nhất: "+LUC.format(k.getLucTuVan())+" · "+k.getMaNVTuvan()));
        }
        if (h.giaApDung()==null) GiaoDienChung.them(phai,nhan("Chờ Quản lý duyệt giá trước khi xác nhận."));
        JPanel haiCot=new JPanel(new GridLayout(1,2,12,0));haiCot.setOpaque(false);
        haiCot.add(the("Thông tin chuyên môn · Chỉ đọc",trai));haiCot.add(the("Phân bổ và thỏa thuận",phai));
        var cuon=new JScrollPane(haiCot);cuon.setBorder(null);cuon.getVerticalScrollBar().setUnitIncrement(20);
        cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JPanel p=new JPanel(new BorderLayout(0,10));p.add(cuon,BorderLayout.CENTER);
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        var ve=PhongCachLichHen.nut("Danh sách chờ",false);ve.addActionListener(e->tai());nut.add(ve);
        if (cho) {
            var luu=PhongCachLichHen.nut("Lưu chưa xác nhận",false);
            var xacNhan=PhongCachLichHen.nut("Xác nhận thỏa thuận",true);
            xacNhan.setEnabled(h.giaApDung()!=null);
            luu.addActionListener(e->ghi(x,h,phanBo,dongY.getSelectedIndex()==1,ghiChu.getText(),false));
            xacNhan.addActionListener(e->ghi(x,h,phanBo,dongY.getSelectedIndex()==1,ghiChu.getText(),true));
            nut.add(luu);nut.add(xacNhan);
        }
        p.add(nut,BorderLayout.SOUTH);
        hien(k.getTen()+" · "+k.getTrangThai(),p);
    }

    private void dienBaoGia(KeHoachDieuTriDAO.HangTuVan row,TaiChinhKeHoachBUS.HoSoTuVan h) {
        var k=h.phacDo();
        var trai=GiaoDienChung.doc();
        var phai=GiaoDienChung.doc();
        var cacDot=h.cacDotTuVan();
        boolean phatSinh=cacDot.stream().anyMatch(DotDieuTri::isChoXacNhanPhatSinh);
        boolean cho=k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI
                ||phatSinh&&k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN;
        GiaoDienChung.them(trai,nhan(row.benhNhan()+" · "+row.soDienThoai()+" · Nha sĩ "+row.nhaSi()));
        if(!phatSinh)GiaoDienChung.them(trai,nhan(k.getMucTieu()));
        var phanBo=new LinkedHashMap<String,BigDecimal>();
        for(var d:cacDot) {
            phanBo.put(d.getMaDot(),d.getChiPhiDuKien());
            GiaoDienChung.them(trai,GiaoDienChung.chu(d.getTen()+" · "+d.getSoBuoiDuKien()+" buổi dự kiến",15,true));
            if(phatSinh)GiaoDienChung.them(trai,nhan(d.getGhiChu()));
            for(var dv:d.getBaoGia()){
                String chiTiet=dv.giaRang().isEmpty()?dv.soLuong()+" "+dv.donVi()+" × "+tien(dv.donGia())
                        :String.join("\n",dv.giaRang().entrySet().stream().sorted(Map.Entry.comparingByKey())
                        .map(e->"Răng "+e.getKey()+" · "+tien(e.getValue())).toList());
                GiaoDienChung.them(trai,nhan(dv.ten()+" · "+Objects.toString(dv.hienThiPhamVi(),"Theo số lượng")
                        +"\n"+chiTiet+"\nThành tiền "+tien(dv.thanhTien())
                        +(dv.lyDoNgoaiLe()==null?"":"\nLý do ngoại lệ: "+dv.lyDoNgoaiLe())));
            }
            GiaoDienChung.them(trai,nhan("Tiền đợt · "+tien(d.getChiPhiDuKien())));
        }
        GiaoDienChung.them(phai,GiaoDienChung.chu(tien(h.giaApDung()),25,true));
        var dongY=new JCheckBox("Bệnh nhân đồng ý báo giá");
        dongY.setEnabled(cho);dongY.setSelected(!cho&&Boolean.TRUE.equals(k.getBenhNhanDongY()));
        var ghiChu=new JTextField(cho?"":k.getGhiChuThoaThuan());
        ghiChu.setEditable(cho);
        if(duyetGia)GiaoDienChung.them(phai,nhan("Người duyệt · "+nhanVien));
        else {
            GiaoDienChung.them(phai,dongY);
            GiaoDienChung.them(phai,PhongCachLichHen.oNhap("Ghi chú thỏa thuận",ghiChu));
            GiaoDienChung.them(phai,nhan("Người xác nhận · "+nhanVien));
        }
        var khoi=new JPanel(new GridLayout(1,2,12,0));
        khoi.add(the("Dịch vụ và phạm vi đã báo giá",trai));khoi.add(the(duyetGia?"Duyệt giá đề xuất":"Xác nhận thỏa thuận",phai));
        var cuon=new JScrollPane(khoi);cuon.setBorder(null);cuon.getVerticalScrollBar().setUnitIncrement(20);
        var p=new JPanel(new BorderLayout(0,10));p.add(cuon,BorderLayout.CENTER);
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        var ve=PhongCachLichHen.nut("Danh sách chờ",false);ve.addActionListener(e->tai());nut.add(ve);
        var xacNhan=PhongCachLichHen.nut("Xác nhận thỏa thuận",true);
        xacNhan.setEnabled(cho);
        xacNhan.addActionListener(e->{
            boolean dongYBaoGia=dongY.isSelected();
            String ghi=ghiChu.getText().trim();
            TacVuGUI.chay(this,bao,()->bus.luuTuVan(k.getMaKHDT(),k.getCapNhat(),
                h.giaApDung(),dongYBaoGia,ghi,phanBo,true),daLuu->{
                    tai(phatSinh?"Đã xác nhận khoản phát sinh.":"Đã xác nhận báo giá và bắt đầu điều trị.");
                });
        });
        if(duyetGia){
            var duyet=PhongCachLichHen.nut("Duyệt giá ngoại lệ",true);
            duyet.addActionListener(e->{
                if(JOptionPane.showConfirmDialog(this,"Duyệt giá ngoại lệ trong báo giá này?","Xác nhận",
                        JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
                TacVuGUI.chay(this,bao,()->{bus.duyetNgoaiLe(k.getMaKHDT(),k.getCapNhat());return true;},
                        x->tai("Đã duyệt giá. Báo giá đã chuyển sang Lễ tân."));
            });
            nut.add(duyet);
        } else nut.add(xacNhan);
        p.add(nut,BorderLayout.SOUTH);
        hien(phatSinh?"Báo giá phát sinh · "+k.getTen():"Báo giá · "+k.getTen(),p);
    }

    private void ghi(KeHoachDieuTriDAO.HangTuVan row,TaiChinhKeHoachBUS.HoSoTuVan h,
                     Map<String,JTextField> phanBo,boolean dongY,String ghiChu,boolean xacNhan) {
        try {
            var tien=doc(phanBo);
            var k=h.phacDo();
            TacVuGUI.chay(this,bao,()->bus.luuTuVan(k.getMaKHDT(),k.getCapNhat(),h.giaApDung(),dongY,
                    ghiChu.trim(),tien,xacNhan),r->{
                dien(row,r);
                bao.setForeground(GiaoDienChung.XANH);
                bao.setText(xacNhan?"Đã xác nhận thỏa thuận và bắt đầu điều trị.":"Đã lưu tư vấn, phác đồ vẫn chờ xác nhận.");
            });
        } catch(IllegalArgumentException e) {
            bao.setForeground(GiaoDienChung.DO);
            bao.setText("Kiểm tra số tiền phân bổ.");
        }
    }

    private static Map<String,BigDecimal> doc(Map<String,JTextField> phanBo) {
        Map<String,BigDecimal> k=new LinkedHashMap<>();
        for(var x:phanBo.entrySet()) {
            var text=x.getValue().getText();
            k.put(x.getKey(),text.isBlank()?null:DinhDangTienNhap.layTien(text));
        }
        return k;
    }

    private void hien(String ten,JPanel p) {
        tieuDe.setText(ten);giua.removeAll();giua.add(p,BorderLayout.CENTER);revalidate();repaint();
    }

    private static JPanel the(String ten,JPanel noi) {
        JPanel p=PhongCachLichHen.card();p.add(GiaoDienChung.chu(ten,17,true),BorderLayout.NORTH);p.add(noi);
        return p;
    }

    private static String so(BigDecimal so) {
        return so==null?"":so.stripTrailingZeros().toPlainString();
    }
    private static String tien(BigDecimal so) { return so==null?"Chưa xác định":ThoiGian.tien(so); }
    private static String chu(String s) { return s==null||s.isBlank()?"—":s; }
    private static JLabel nhan(String s) {
        return GiaoDienChung.chu("<html>"+Objects.toString(s,"").replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\n","<br>")+"</html>",13,false);
    }

    boolean coTheRoiTrang() { return !Boolean.TRUE.equals(getClientProperty("dangGhi")); }
}
