package iuh.se.nhom19.gui;

import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.bus.KhamBenhBUS;
import iuh.se.nhom19.bus.KeHoachDieuTriBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.record.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.record.TinhTrangRang;
import iuh.se.nhom19.utils.ThoiGian;

/** Sơ đồ dùng chung để chọn vị trí dịch vụ hoặc ghi nhận độc lập từng răng. */
final class DichVuLanKhamPanel extends JPanel {
    private final JComboBox<DichVu> dichVu = new JComboBox<>();
    private final JComboBox<String> ham = new JComboBox<>(new String[]{"Chọn phạm vi","Hàm trên","Hàm dưới","Hai hàm"});
    private final JRadioButton lanNay=new JRadioButton("Điều trị trong lần khám này");
    private final JRadioButton theoPhacDo=new JRadioButton("Điều trị theo phác đồ");
    private final JComboBox<DichDen> phacDo=new JComboBox<>();
    private final JLabel donVi=GiaoDienChung.chu(" ",13,false);
    private final JSpinner soLuong = new JSpinner(new SpinnerNumberModel(1,0,32,1));
    private final JTextField ghiChu = new JTextField();
    private final JTextField viTriRang = new JTextField();
    private final JLabel bao = GiaoDienChung.chu(" ",12,false), tien = GiaoDienChung.chu(" ",18,true);
    private final JLabel bangGiaRang=GiaoDienChung.chu(" ",13,false);
    private final JButton luu, dong = PhongCachLichHen.nut("Hủy",false);
    private final JPanel cacRang = GiaoDienChung.doc(), soDo = GiaoDienChung.doc(), vungHam;
    private final Map<Integer,JToggleButton> nutRang = new LinkedHashMap<>();
    private final Map<Integer,HangRang> cacHang = new TreeMap<>();
    private final Map<Integer,TinhTrangRang> hienTai = new HashMap<>(), truoc = new HashMap<>();
    private final ChiTietPhieuKham dongCu;
    private final List<ChiTietPhieuKham> cacDongCu;
    private final boolean docRang, chuyen;
    private final JPanel chonPhacDo=PhongCachLichHen.oNhap("Phác đồ / đợt / buổi",phacDo);
    private boolean dangDienPhamVi;
    private BigDecimal tamTinh;

    private record HangRang(JPanel panel, JComboBox<String> tinhTrang, JTextField ghiChu) { }
    record DichDen(String ten,String maDot,String maBuoi,List<KhamBenhBUS.PhamViDot> duKien,
            List<String> maDichVu,boolean dangGan) {
        @Override public String toString(){return ten;}
    }

    DichVuLanKhamPanel(List<DichVu> ds,List<ChiTietPhieuKham> cacDongCu,
            List<TinhTrangRang> hienTai,List<TinhTrangRang> truoc,boolean docRang,boolean chuyen) {
        this.cacDongCu=List.copyOf(cacDongCu);
        var cu=cacDongCu.isEmpty()?null:cacDongCu.getFirst();
        this.dongCu=cu;this.docRang=docRang;this.chuyen=chuyen;
        var phuongAn=new ButtonGroup();phuongAn.add(lanNay);phuongAn.add(theoPhacDo);
        lanNay.setSelected(!chuyen&&(cu==null||cu.getMaKHDTBaoGom()==null));
        if(!lanNay.isSelected())theoPhacDo.setSelected(true);
        phacDo.addItem(null);
        phacDo.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus) {
                return super.getListCellRendererComponent(list,value==null?"Tạo phác đồ mới":value,index,selected,focus);
            }
        });
        hienTai.forEach(r->this.hienTai.put(r.soRangFDI(),r));
        truoc.forEach(r->this.truoc.put(r.soRangFDI(),r));
        setLayout(new BorderLayout(0,8));
        bao.setForeground(GiaoDienChung.DO);
        luu=PhongCachLichHen.nut(docRang?"Lưu ghi nhận":cu==null?"Thêm vào lượt khám":"Lưu thay đổi",true);
        JPanel noi=GiaoDienChung.doc();
        for(var d:ds) dichVu.addItem(d);
        if(cu!=null) {
            int i=0;
            while(i<dichVu.getItemCount()&&!dichVu.getItemAt(i).getMaDV().equals(cu.getDichVu().getMaDV())) i++;
            if(i==dichVu.getItemCount()) dichVu.addItem(cu.getDichVu());
            dichVu.setSelectedIndex(i);
            soLuong.setValue(Math.min(32,Math.max(1,cacDongCu.stream().mapToInt(ChiTietPhieuKham::getSoLuong).sum())));
            ghiChu.setText(cu.getGhiChu());
            if(cu.getPhamViHam()!=null) ham.setSelectedItem(cu.getPhamViHam());
        } else dichVu.setSelectedIndex(-1);
        if(!docRang) {
            GiaoDienChung.them(noi,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Dịch vụ",dichVu),
                    PhongCachLichHen.oNhap("Số lượng",soLuong)));
            GiaoDienChung.them(noi,donVi);
            if(cu!=null&&!chuyen)
                GiaoDienChung.them(noi,GiaoDienChung.chu(cu.getMaKHDTBaoGom()==null
                        ?"Nguồn phí · Khám lẻ":"Nguồn phí · Đã bao gồm trong phác đồ",13,true));
        }
        vungHam=PhongCachLichHen.oNhap("Phạm vi điều trị",ham);
        if(!docRang) GiaoDienChung.them(noi,vungHam);
        GiaoDienChung.them(soDo,GiaoDienChung.chu("Sơ đồ FDI · Răng màu vàng đã có ghi nhận",15,true));
        GiaoDienChung.them(soDo,hangRang("Hàm trên",BoChonPhamViRang.TREN));
        GiaoDienChung.them(soDo,hangRang("Hàm dưới",BoChonPhamViRang.DUOI));
        viTriRang.setEditable(false);
        GiaoDienChung.them(soDo,PhongCachLichHen.oNhap("Răng / phạm vi",viTriRang));
        GiaoDienChung.them(soDo,bangGiaRang);
        GiaoDienChung.them(soDo,cacRang);
        GiaoDienChung.them(noi,soDo);
        if(!docRang)GiaoDienChung.them(noi,PhongCachLichHen.oNhap("Ghi chú dịch vụ",ghiChu));
        JScrollPane cuon=new JScrollPane(noi);cuon.setBorder(null);
        cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.getVerticalScrollBar().setUnitIncrement(20);
        add(cuon,BorderLayout.CENTER);
        JPanel chan = new JPanel(new BorderLayout(0,8));
        JPanel phuongAnChan=GiaoDienChung.doc();
        if(!docRang&&(cu==null||chuyen)){
            if(!chuyen){
                phuongAnChan.add(GiaoDienChung.chu("Phương án điều trị",14,true));
                phuongAnChan.add(GiaoDienChung.hang(lanNay,theoPhacDo));
            }
            phuongAnChan.add(chonPhacDo);
        }
        phuongAnChan.add(bao);
        chan.add(phuongAnChan,BorderLayout.NORTH);
        var thanhNut=new JPanel(new BorderLayout());
        thanhNut.add(tien,BorderLayout.WEST);
        JPanel nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,3));nut.add(dong);nut.add(luu);
        thanhNut.add(nut,BorderLayout.EAST);
        chan.add(thanhNut,BorderLayout.SOUTH);
        add(chan,BorderLayout.SOUTH);
        for(var dong:cacDongCu) for(int n:dong.getRang())
            if(nutRang.containsKey(n))nutRang.get(n).setSelected(true);
        if(khoaPhamVi())dichVu.setEnabled(false);
        dichVu.addActionListener(e->{
            if(dangDienPhamVi)return;
            nutRang.values().forEach(b->b.setSelected(false));
            cacHang.clear();ham.setSelectedIndex(0);soLuong.setValue(1);dienPhamVi();
        });
        soLuong.addChangeListener(e->capNhat());
        ham.addActionListener(e->capNhat());
        lanNay.addActionListener(e->dienPhamVi());
        theoPhacDo.addActionListener(e->dienPhamVi());
        phacDo.addActionListener(e->dienPhamVi());
        dienRang();
    }

    void dienPhacDo(List<DichDen> cacPhacDo) {
        var hienTai=cacPhacDo.stream().filter(DichDen::dangGan).findFirst().orElse(null);
        dangDienPhamVi=true;
        try {
            cacPhacDo.forEach(phacDo::addItem);
            Ds: for(var p:cacPhacDo.stream().flatMap(d->d.duKien().stream()).toList()) {
                var r=p.baoGia();
                for(int i=0;i<dichVu.getItemCount();i++)
                    if(dichVu.getItemAt(i).getMaDV().equals(r.maDV()))continue Ds;
                var dv=new DichVu(r.maDV(),r.ten(),r.donVi(),r.donGia(),1,"",true);
                dv.setPhamVi(r.phamVi());
                dichVu.addItem(dv);
            }
            if(hienTai!=null&&!chuyen&&(dongCu==null&&!hienTai.duKien().isEmpty()||dongCu!=null&&dongCu.getMaKHDTBaoGom()!=null)){
                theoPhacDo.setSelected(true);
                phacDo.setSelectedItem(hienTai);
                if(dongCu==null)chonDichVu(hienTai.duKien().stream()
                        .filter(x->!x.rangConLai().isEmpty()||x.soLuongConLai()>0)
                        .findFirst().orElse(hienTai.duKien().getFirst()).baoGia().maDV());
            }
        } finally {dangDienPhamVi=false;}
        dienPhamVi();
    }

    private void chonDichVu(String ma) {
        for(int i=0;i<dichVu.getItemCount();i++)if(dichVu.getItemAt(i).getMaDV().equals(ma)){
            dichVu.setSelectedIndex(i);return;
        }
    }

    void chonDichVuDaDangKy(String ma){
        var den=dichDen();
        if(den!=null&&den.duKien().stream().noneMatch(x->ma.equals(x.baoGia().maDV()))){
            lanNay.setSelected(true);
            phacDo.setSelectedIndex(0);
        }
        chonDichVu(ma);
        dienPhamVi();
    }

    DichDen dichDen(){return theoPhacDo.isSelected()?(DichDen)phacDo.getSelectedItem():null;}
    boolean taoPhacDo(){return (dongCu==null||chuyen)&&theoPhacDo.isSelected()&&dichDen()==null;}

    private KhamBenhBUS.PhamViDot phamViDangChon(){
        var dv=(DichVu)dichVu.getSelectedItem();
        var den=dichDen();
        return dv==null||den==null?null:den.duKien().stream().filter(p->dv.getMaDV().equals(p.baoGia().maDV()))
                .findFirst().orElse(null);
    }

    private boolean khoaPhamVi(){return dongCu!=null&&(chuyen||dongCu.getMaKHDTBaoGom()!=null);}

    private void dienPhamVi(){
        if(dangDienPhamVi)return;
        var p=phamViDangChon();
        nutRang.forEach((n,b)->b.setEnabled(!khoaPhamVi()&&(p==null||p.baoGia().rang().contains(n)||b.isSelected())));
        if(p!=null) {
            if(dongCu==null&&rangChon().isEmpty()){
                nutRang.forEach((n,b)->b.setSelected(p.rangConLai().contains(n)));
                soLuong.setValue(p.soLuongConLai());
            }
            if(dongCu==null)ham.setSelectedItem(p.baoGia().ham()==null?"Chọn phạm vi":p.baoGia().ham());
        }
        ham.setEnabled(!khoaPhamVi()&&p==null);
        dienRang();
    }

    private JPanel hangRang(String ten,int[] ds) {
        JPanel p=new JPanel(new BorderLayout(0,4));
        p.add(GiaoDienChung.chu(ten,13,true),BorderLayout.NORTH);
        JPanel grid=new JPanel(new GridLayout(1,16,3,0));
        for(int n:ds) {
            JToggleButton b=new JToggleButton(String.valueOf(n));
            b.setPreferredSize(new Dimension(36,32));b.setMargin(new Insets(2,3,2,3));
            var co=hienTai.getOrDefault(n,truoc.get(n));
            b.setToolTipText("Răng "+n+(co==null?"":" · "+co.tinhTrang()));
            b.getAccessibleContext().setAccessibleName("Răng "+n);
            b.addActionListener(e->dienRang());
            nutRang.put(n,b);grid.add(b);
        }
        p.add(grid,BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,54));
        return p;
    }

    private void dienRang() {
        cacRang.removeAll();
        for(var entry:nutRang.entrySet()) {
            int n=entry.getKey(); var b=entry.getValue();
            toMauRang(n,b);
            if(b.isSelected()) GiaoDienChung.them(cacRang,cacHang.computeIfAbsent(n,this::taoHang).panel());
        }
        capNhat();revalidate();repaint();
    }

    private void toMauRang(int n,JToggleButton nut) {
        var hang = cacHang.get(n);
        BoChonPhamViRang.toMau(nut,hienTai.containsKey(n)||truoc.containsKey(n)
                || hang!=null && hang.tinhTrang().getSelectedIndex()>0);
    }

    private HangRang taoHang(int n) {
        var cu=hienTai.get(n);
        var lich=truoc.get(n);
        var tt=new JComboBox<String>();
        tt.addItem("Chưa ghi nhận");
        for(var s:TinhTrangRang.TINH_TRANG) tt.addItem(s);
        if(cu!=null) tt.setSelectedItem(cu.tinhTrang());
        tt.addActionListener(e->toMauRang(n,nutRang.get(n)));
        var note=new JTextField(cu==null?"":cu.ghiChu());
        JPanel p=GiaoDienChung.doc();
        GiaoDienChung.them(p,GiaoDienChung.chu("Răng "+n+(lich==null?"":" · Trước đây: "+lich.tinhTrang()),13,true));
        GiaoDienChung.them(p,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Tình trạng lượt này",tt),
                PhongCachLichHen.oNhap("Ghi chú răng",note)));
        return new HangRang(p,tt,note);
    }

    private Set<Integer> rangChon() {
        Set<Integer> result=new TreeSet<>();
        nutRang.forEach((n,b)->{if(b.isSelected())result.add(n);});
        return result;
    }

    private void capNhat() {
        tamTinh=null;
        var d=(DichVu)dichVu.getSelectedItem();
        var p=phamViDangChon();
        var den=dichDen();
        boolean tinhTheoRang=p==null?d!=null&&d.tinhTheoRang():p.baoGia().tinhTheoRang();
        var pv=p==null?(d==null?DichVu.PhamVi.KHONG:d.getPhamVi()):p.baoGia().phamVi();
        boolean canRang=tinhTheoRang||pv==DichVu.PhamVi.RANG;
        int n=rangChon().size();
        viTriRang.setText(BoChonPhamViRang.dinhDang(rangChon()));
        soDo.setVisible(docRang||canRang);
        vungHam.setVisible(pv==DichVu.PhamVi.HAM||pv==DichVu.PhamVi.HAM_TUY_CHON);
        donVi.setText(d==null?" ":"Đơn vị tính · "+(p==null?d.getDonViTinh():p.baoGia().donVi()));
        soLuong.setEnabled(!tinhTheoRang&&!khoaPhamVi());
        if(tinhTheoRang && !soLuong.getValue().equals(n)) soLuong.setValue(n);
        chonPhacDo.setVisible(theoPhacDo.isSelected());
        luu.setText(docRang?"Lưu ghi nhận":taoPhacDo()?"Tạo phác đồ từ dịch vụ đã chọn"
                :chuyen?"Chuyển vào buổi điều trị":dongCu!=null?"Lưu thay đổi":den!=null?"Ghi vào buổi điều trị":"Thêm vào lần khám");
        var rangHienTai=rangChon();
        boolean dungPhamVi=den==null||d!=null&&(p!=null&&p.baoGia().rang().containsAll(rangHienTai)
                &&Objects.equals(p.baoGia().ham(),hamDangChon())||p==null&&den.duKien().isEmpty()
                &&(den.maDichVu().isEmpty()||den.maDichVu().contains(d.getMaDV())));
        luu.setEnabled(docRang?n>0:d!=null&&(!canRang||n>0)
                &&(pv!=DichVu.PhamVi.HAM||ham.getSelectedIndex()>0)
                &&dungPhamVi&&(tinhTheoRang||(int)soLuong.getValue()>0));
        bangGiaRang.setText(" ");
        if(!docRang&&d!=null&&!dungPhamVi){tien.setText("Ngoài phạm vi của buổi đã chọn");return;}
        if(!docRang&&tinhTheoRang&&!rangHienTai.isEmpty()){
            boolean theoNhom=p==null?KhamBenhBUS.dungGiaNhom(d,cacDongCu):!p.baoGia().giaRang().isEmpty();
            var giaRang=p==null?KhamBenhBUS.giaNhomDichVu(d,rangHienTai,cacDongCu):p.baoGia().giaRang();
            var giaCoDinh=p==null?donGia(d):p.baoGia().donGia();
            var chiTiet=new ArrayList<String>();
            var tong=java.math.BigDecimal.ZERO;
            boolean thieu=false;
            for(int r:rangHienTai){
                var nhom=iuh.se.nhom19.entity.enums.NhomRang.theoFDI(r);
                var gia=theoNhom?giaRang.get(r):giaCoDinh;
                if(taoPhacDo()&&gia!=null&&gia.signum()==0)gia=null;
                if(gia==null)thieu=true;else tong=tong.add(gia);
                chiTiet.add("Răng "+r+" · "+nhom+" · "+(gia!=null?ThoiGian.tien(gia):"Chưa có giá cấu hình"));
            }
            bangGiaRang.setText("<html>"+String.join("<br>",chiTiet)+"</html>");
            if(thieu){if(!taoPhacDo())luu.setEnabled(false);tien.setText("Chưa có giá cấu hình");}
            else {
                tamTinh=tong;
                tien.setText(nhanGia()+ThoiGian.tien(tong));
            }
            return;
        }
        if(docRang||d==null) tien.setText(" ");
        else {
            var gia=p==null?donGia(d):p.baoGia().donGia();
            if(gia==null||taoPhacDo()&&gia.signum()==0)tien.setText("Chưa có giá cấu hình");
            else {
                tamTinh=gia.multiply(BigDecimal.valueOf(tinhTheoRang?n:(int)soLuong.getValue()));
                tien.setText(nhanGia()+ThoiGian.tien(tamTinh));
            }
        }
    }

    private BigDecimal donGia(DichVu d) {
        return dongCu!=null&&dongCu.getDichVu().getMaDV().equals(d.getMaDV())?dongCu.getDonGiaApDung():d.getDonGia();
    }

    private String nhanGia(){
        return taoPhacDo()?"Dự toán: ":dichDen()!=null?"Trong phác đồ · ":"Tạm tính: ";
    }

    private String hamDangChon(){return ham.getSelectedIndex()==0?null:(String)ham.getSelectedItem();}

    List<TinhTrangRang> ghiNhan() {
        List<TinhTrangRang> result=new ArrayList<>();
        for(int n:rangChon()) {
            var h=cacHang.get(n);
            var cu=hienTai.get(n);
            String note=h.ghiChu().getText().trim();
            if(h.tinhTrang().getSelectedIndex()==0) {
                if(!note.isEmpty()) throw new IllegalArgumentException("Chọn tình trạng cho răng "+n+".");
                continue;
            }
            var moi=new TinhTrangRang(n,cu==null?null:cu.matRang(),(String)h.tinhTrang().getSelectedItem(),
                    cu==null?"Ghi nhận":cu.giaiDoan(),note);
            if(cu==null||!moi.tinhTrang().equals(cu.tinhTrang())||!note.equals(Objects.toString(cu.ghiChu(),""))) result.add(moi);
        }
        return result;
    }

    KhamBenhBUS.DichVuThucTe dichVu() {
        var dv=(DichVu)dichVu.getSelectedItem();
        if(dv==null) throw new IllegalArgumentException("Chọn dịch vụ.");
        try { soLuong.commitEdit(); }
        catch (java.text.ParseException e) { throw new IllegalArgumentException("Số lượng không hợp lệ."); }
        var p=phamViDangChon();
        boolean canRang=p==null?dv.tinhTheoRang()||dv.getPhamVi()==DichVu.PhamVi.RANG:
                p.baoGia().tinhTheoRang()||p.baoGia().phamVi()==DichVu.PhamVi.RANG;
        return new KhamBenhBUS.DichVuThucTe(dongCu==null?null:dongCu.getMaCTPK(),dv.getMaDV(),(int)soLuong.getValue(),
                ghiChu.getText().trim(),canRang?rangChon():Set.of(),
                hamDangChon(),dichDen()!=null,ghiNhan(),
                cacDongCu.stream().map(KhamBenhBUS.ServiceSnapshot::tu).toList(),tamTinh);
    }

    KeHoachDieuTriBUS.NguonDichVu duLieuLapPhacDo() {
        var duLieu=dichVu();
        var dv=(DichVu)dichVu.getSelectedItem();
        var chiTiet=KhamBenhBUS.giaNhomDichVu(dv,duLieu.rang(),cacDongCu);
        BigDecimal gia=donGia(dv);
        if(KhamBenhBUS.dungGiaNhom(dv,cacDongCu))
            gia=chiTiet.isEmpty()||chiTiet.size()!=duLieu.rang().size()?null:chiTiet.values().iterator().next();
        if(gia!=null&&gia.signum()==0)gia=null;
        var baoGia=new DongBaoGiaDieuTri(dv.getMaDV(),dv.getTenDV(),dv.getDonViTinh(),gia,duLieu.soLuong(),
                dv.getPhamVi(),duLieu.rang(),duLieu.phamViHam(),chiTiet,null,null);
        return new KeHoachDieuTriBUS.NguonDichVu(baoGia,cacDongCu.stream().map(KhamBenhBUS.ServiceSnapshot::tu).toList(),
                duLieu.ghiNhan(),duLieu.ghiChu());
    }

    JLabel baoLoi() { return bao; }
    void khiLuu(Runnable ghi,Runnable huy) {
        luu.addActionListener(e->ghi.run());dong.addActionListener(e->huy.run());
    }
}
