package iuh.se.nhom19.gui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.entity.BuoiDieuTri;
import iuh.se.nhom19.entity.DichVu;
import iuh.se.nhom19.entity.DongBaoGiaDieuTri;

final class SoanBuoiDieuTriPanel extends JPanel {
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private enum Loai {
        DIEU_TRI("Điều trị"), KIEM_TRA("Tái khám kiểm tra"), KET_HOP("Tái khám kết hợp điều trị");
        private final String ten;
        Loai(String ten){this.ten=ten;}
        @Override public String toString(){return ten;}
    }
    private record PhamVi(String ma,int rang,String ten) {
        String hienThi(){return ten+(rang==0?"":" · Răng "+rang);}
    }

    private final List<BuoiDieuTri> buoi=new ArrayList<>();
    private final JPanel danhSach=GiaoDienChung.doc();
    private final Runnable khiDoi;
    private final boolean daXacNhan;
    private List<DichVu> dichVu=List.of();
    private List<DongBaoGiaDieuTri> baoGia=List.of();
    private String maPhieu;
    private LocalDate ngayKham;
    private java.util.function.Function<BuoiDieuTri,JComponent> dichVuCuaBuoi=b->null;

    void dienDichVuTungBuoi(java.util.function.Function<BuoiDieuTri,JComponent> dien){
        dichVuCuaBuoi=dien;ve();
    }

    SoanBuoiDieuTriPanel(List<BuoiDieuTri> cu,int soMacDinh,Runnable khiDoi,boolean daXacNhan){
        this.khiDoi=khiDoi;
        this.daXacNhan=daXacNhan;
        setLayout(new BorderLayout(0,8));setOpaque(false);
        buoi.addAll(cu);
        if(buoi.isEmpty())buoi.add(new BuoiDieuTri("Buổi 1",null,List.of(),0,null,null,null,false));
        var them=PhongCachLichHen.nut("+ Thêm buổi điều trị",false);
        them.addActionListener(e->mo(-1));
        add(canh(GiaoDienChung.chu("Các buổi điều trị",16,true),them),BorderLayout.NORTH);
        add(danhSach,BorderLayout.CENTER);
        ve();
    }

    private static JPanel canh(Component trai,Component phai){
        var p=new JPanel(new BorderLayout(8,0));p.setOpaque(false);
        p.add(trai,BorderLayout.CENTER);p.add(phai,BorderLayout.EAST);return p;
    }

    void phieuHienTai(String ma,LocalDate ngay){
        if(Objects.equals(maPhieu,ma)&&Objects.equals(ngayKham,ngay))return;
        maPhieu=ma;ngayKham=ngay;ve();
    }

    void capNhatDichVu(List<DichVu> dv,List<DongBaoGiaDieuTri> gia){
        dichVu=List.copyOf(dv);baoGia=List.copyOf(gia);
        if(!daXacNhan){
            var con=phamVi();
            for(int i=0;i<buoi.size();i++){
                var b=buoi.get(i);
                var phamVi=b.phamVi().stream().filter(pv->con.stream().anyMatch(x->
                        x.ma().equals(pv.maDV())&&x.rang()==pv.rang())).toList();
                var ma=b.phamVi().isEmpty()?b.dichVu().stream().filter(d->con.stream().anyMatch(x->x.ma().equals(d))).toList():
                        phamVi.stream().map(BuoiDieuTri.PhamVi::maDV).distinct().toList();
                buoi.set(i,doi(b,b.ten(),ma,b.thoiLuong(),b.tuNgay(),b.ghiChu(),b.ganPhieuKhoiTao(),phamVi,b.theoDoi(),i));
            }
        }
        ve();
    }

    void dienDichVuNguon(DongBaoGiaDieuTri row){
        var b=buoi.getFirst();
        if(b.maBuoi()!=null||!b.dichVu().isEmpty())return;
        var pv=phamVi().stream().filter(x->x.ma().equals(row.maDV()))
                .map(x->new BuoiDieuTri.PhamVi(x.ma(),x.rang(),false)).toList();
        buoi.set(0,doi(b,row.ten(),List.of(row.maDV()),thoiLuong(new HashSet<>(pv)),b.tuNgay(),b.ghiChu(),
                b.ganPhieuKhoiTao(),pv,null,0));
        ve();
    }

    int soBuoi(){return buoi.size();}
    int tongPhut(){return buoi.stream().mapToInt(BuoiDieuTri::thoiLuong).sum();}

    List<BuoiDieuTri> doc(){
        var ds=new ArrayList<BuoiDieuTri>();
        for(int i=0;i<buoi.size();i++){
            var b=buoi.get(i);
            boolean hienTai=daXacNhan?b.ganPhieuKhoiTao():maPhieu!=null&&i==0;
            var ngay=hienTai&&!daXacNhan?ngayKham:b.tuNgay();
            ds.add(doi(b,b.ten(),b.dichVu(),Math.max(1,b.thoiLuong()),ngay,b.ghiChu(),hienTai,b.phamVi(),b.theoDoi(),i));
        }
        return ds;
    }

    private static BuoiDieuTri doi(BuoiDieuTri b,String ten,List<String> dv,int phut,LocalDate ngay,String ghiChu,
                                  boolean hienTai,List<BuoiDieuTri.PhamVi> pv,BuoiDieuTri.TheoDoi theoDoi,int i){
        return new BuoiDieuTri(b.maBuoi(),b.maDot(),i+1,ten,b.noiDung(),dv,phut,ngay,
                Objects.equals(ngay,b.tuNgay())?b.denNgay():null,ghiChu,hienTai,b.maPhieuKham(),b.trangThaiKham(),
                b.maLH(),b.ngayHen(),b.gioHen(),b.trangThaiLich(),b.trangThaiYeuCau(),pv,theoDoi);
    }

    private boolean khoa(BuoiDieuTri b){return b.maPhieuKham()!=null;}
    private void ve(){
        danhSach.removeAll();
        for(int i=0;i<buoi.size();i++){
            int viTri=i;
            var b=buoi.get(i);
            var p=GiaoDienChung.doc();
            String nhanBuoi="Buổi "+(i+1);
            GiaoDienChung.them(p,GiaoDienChung.chu(nhanBuoi+(nhanBuoi.equals(b.ten())?"":" · "+b.ten()),14,true));
            String ngay=b.maPhieuKham()!=null?b.tenTrangThaiKham():i==0&&maPhieu!=null?"Phiếu hiện tại":
                    b.tuNgay()==null?"Chưa có ngày":NGAY.format(b.tuNgay());
            GiaoDienChung.them(p,BaoGiaPhacDoPanel.nhanDai(b.tenLoai()+" · "+
                    (b.thoiLuong()==0?"Chưa có thời lượng":b.thoiLuong()+" phút")+" · "+ngay
                    +(b.maLH()==null?"":" · "+b.tenTrangThaiLich())));
            var nutSua=PhongCachLichHen.nut(khoa(b)?"Xem":"Sửa",false);
            nutSua.addActionListener(e->mo(viTri));
            var bo=PhongCachLichHen.nut("Bỏ",false);
            GiaoDienChung.nutNguyHiem(bo);
            bo.setEnabled(buoi.size()>1&&!daXacNhan&&!khoa(b));
            bo.addActionListener(e->{buoi.remove(viTri);ve();khiDoi.run();});
            var the=PhongCachLichHen.card();
            the.add(canh(p,GiaoDienChung.hang(nutSua,bo)),BorderLayout.CENTER);
            var dongDichVu=dichVuCuaBuoi.apply(b);
            if(dongDichVu!=null)the.add(dongDichVu,BorderLayout.SOUTH);
            GiaoDienChung.them(danhSach,the);
        }
        revalidate();repaint();
    }

    private List<PhamVi> phamVi(){
        return baoGia.stream().flatMap(r->r.tinhTheoRang()?r.rang().stream().sorted().map(n->new PhamVi(r.maDV(),n,r.ten()))
                :java.util.stream.Stream.of(new PhamVi(r.maDV(),0,r.ten()))).toList();
    }

    private int thoiLuong(Set<BuoiDieuTri.PhamVi> pv){
        return pv.stream().mapToInt(x->dichVu.stream().filter(d->d.getMaDV().equals(x.maDV())).findFirst()
                .map(DichVu::getThoiGianThucHien).orElse(0)).sum();
    }

    private void mo(int viTri){
        if(GraphicsEnvironment.isHeadless())return;
        boolean them=viTri<0;
        int i=them?buoi.size():viTri;
        var cu=them?new BuoiDieuTri("Buổi "+(i+1),null,List.of(),0,null,null,null,false):buoi.get(i);
        boolean khoa=khoa(cu);
        boolean coLich=cu.maLH()!=null&&!"DA_HUY".equals(cu.trangThaiLich());
        boolean suaPhamVi=!khoa&&!coLich;
        boolean hienTai=i==0&&maPhieu!=null;
        var editor=new JPanel(new BorderLayout(0,8));
        editor.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        var noi=GiaoDienChung.doc();
        var loai=new JComboBox<>(Loai.values());
        loai.setSelectedItem(cu.theoDoi()!=null?(cu.dichVu().isEmpty()?Loai.KIEM_TRA:Loai.KET_HOP)
                :them&&daXacNhan?Loai.KIEM_TRA:Loai.DIEU_TRI);
        var ten=new JTextField(cu.ten());
        var phut=new JSpinner(new SpinnerNumberModel(Math.max(0,cu.thoiLuong()),0,null,5));
        phut.setName("thoiLuongBuoi");
        var phutKiemTra=new JSpinner(new SpinnerNumberModel(0,0,720,5));
        phutKiemTra.setName("phutKiemTra");
        var oPhutKiemTra=PhongCachLichHen.oNhap("Phút kiểm tra",phutKiemTra);
        var ngay=new BoChonNgay(cu.tuNgay());ngay.setChanNgayQuaKhu(true);
        var ghi=new JTextField(cu.ghiChu());
        var theoDoi=new JTextField(cu.theoDoi()==null?"":cu.theoDoi().noiDung());
        theoDoi.setName("noiDungTheoDoi");
        var vungTheoDoi=GiaoDienChung.doc();var vungDichVu=GiaoDienChung.doc();
        var vungKetHop=GiaoDienChung.doc();
        GiaoDienChung.them(vungKetHop,GiaoDienChung.chu("Công việc theo dịch vụ và răng",14,true));
        GiaoDienChung.them(noi,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Loại buổi",loai),PhongCachLichHen.oNhap("Tên buổi",ten)));
        GiaoDienChung.them(noi,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Thời lượng (phút)",phut),
                hienTai?GiaoDienChung.chu("Dùng phiếu khám hiện tại",13,true):PhongCachLichHen.oNhap("Ngày dự kiến",ngay)));
        GiaoDienChung.them(vungTheoDoi,PhongCachLichHen.oNhap("Nội dung theo dõi",theoDoi));
        GiaoDienChung.them(vungDichVu,GiaoDienChung.chu("Dịch vụ thực hiện trong buổi",14,true));
        var chonDv=new LinkedHashMap<PhamVi,JCheckBox>();var chonTheoDoi=new LinkedHashMap<PhamVi,JCheckBox>();
        var luaChon=phamVi();
        for(var x:luaChon){
            var dv=new JCheckBox(x.hienThi(),cu.coPhamVi(x.ma(),x.rang()));
            var td=new JCheckBox(x.hienThi(),cu.theoDoi()!=null&&cu.theoDoi().thamChieu().stream()
                    .anyMatch(a->a.maDV().equals(x.ma())&&a.rang()==x.rang()));
            dv.setEnabled(suaPhamVi);td.setEnabled(suaPhamVi);
            chonDv.put(x,dv);chonTheoDoi.put(x,td);
            GiaoDienChung.them(vungDichVu,dv);GiaoDienChung.them(vungTheoDoi,td);
        }
        int daPhanBo=thoiLuong(new HashSet<>(phamViChon(chonDv)));
        if(cu.theoDoi()!=null)phutKiemTra.setValue(Math.max(0,cu.thoiLuong()-daPhanBo));
        GiaoDienChung.them(noi,vungTheoDoi);GiaoDienChung.them(noi,vungDichVu);
        GiaoDienChung.them(noi,vungKetHop);GiaoDienChung.them(noi,oPhutKiemTra);
        GiaoDienChung.them(noi,PhongCachLichHen.oNhap("Ghi chú",ghi));
        loai.setEnabled(suaPhamVi);ten.setEnabled(suaPhamVi);
        theoDoi.setEnabled(suaPhamVi);ghi.setEnabled(suaPhamVi);phut.setEnabled(suaPhamVi);ngay.setEnabled(!khoa);
        var bao=GiaoDienChung.chu(" ",13,false);bao.setForeground(GiaoDienChung.DO);
        var chu=SwingUtilities.getWindowAncestor(this);
        var dialog=new JDialog(chu,them?"Thêm buổi điều trị":khoa?"Chi tiết buổi":"Sửa buổi",Dialog.ModalityType.DOCUMENT_MODAL);
        Runnable coHop=()->{
            dialog.pack();
            var vung=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            dialog.setSize(Math.min(695,vung.width-30),Math.min(dialog.getHeight()+10,vung.height-50));
            dialog.setLocationRelativeTo(chu);
        };
        Runnable tinhLai=()->{
            var l=(Loai)loai.getSelectedItem();
            int dieuTri=l==Loai.KIEM_TRA?0:thoiLuong(new HashSet<>(phamViChon(chonDv)));
            int kiemTra=l==Loai.DIEU_TRI?0:(int)phutKiemTra.getValue();
            phut.setValue(dieuTri+kiemTra);
        };
        // Trong buổi kết hợp, mỗi phạm vi chỉ có một ô chọn vai trò.
        var vaiTro=new LinkedHashMap<PhamVi,JComboBox<String>>();
        for(var x:luaChon){
            var chon=new JComboBox<>(new String[]{"Không chọn","Thực hiện","Theo dõi","Thực hiện và theo dõi"});
            chon.setEnabled(suaPhamVi);
            vaiTro.put(x,chon);
            chon.addActionListener(e->{
                int v=chon.getSelectedIndex();
                chonDv.get(x).setSelected(v==1||v==3);
                chonTheoDoi.get(x).setSelected(v==2||v==3);
                tinhLai.run();
            });
            GiaoDienChung.them(vungKetHop,canh(GiaoDienChung.chu(x.hienThi(),13,false),chon));
        }
        Runnable hienLoai=()->{
            var l=(Loai)loai.getSelectedItem();
            vungTheoDoi.setVisible(l!=Loai.DIEU_TRI);
            chonTheoDoi.values().forEach(n->n.setVisible(l==Loai.KIEM_TRA));
            vungDichVu.setVisible(l==Loai.DIEU_TRI);
            vungKetHop.setVisible(l==Loai.KET_HOP);
            oPhutKiemTra.setVisible(l!=Loai.DIEU_TRI);
            phut.setEnabled(suaPhamVi&&l==Loai.DIEU_TRI);
            phutKiemTra.setEnabled(suaPhamVi);
            if(l==Loai.KET_HOP)for(var o:vaiTro.entrySet()){
                boolean a=chonDv.get(o.getKey()).isSelected(),b=chonTheoDoi.get(o.getKey()).isSelected();
                o.getValue().setSelectedIndex(a&&b?3:a?1:b?2:0);
            }
            noi.revalidate();
        };
        loai.addActionListener(e->{hienLoai.run();tinhLai.run();coHop.run();});
        chonDv.values().forEach(x->x.addActionListener(e->tinhLai.run()));
        chonTheoDoi.values().forEach(x->x.addActionListener(e->tinhLai.run()));
        phutKiemTra.addChangeListener(e->tinhLai.run());
        var luu=PhongCachLichHen.nut("Lưu buổi",true);luu.setVisible(!khoa);
        var huy=PhongCachLichHen.nut(khoa?"Đóng":"Hủy",false);huy.addActionListener(e->dialog.dispose());
        luu.addActionListener(e->{
            try {
                if(phut.isEnabled())phut.commitEdit();
                else if(phutKiemTra.isEnabled()){phutKiemTra.commitEdit();tinhLai.run();}
                int soPhut=(int)phut.getValue();
                var l=(Loai)loai.getSelectedItem();
                var pv=l==Loai.KIEM_TRA?List.<BuoiDieuTri.PhamVi>of():phamViChon(chonDv);
                var dv=pv.stream().map(BuoiDieuTri.PhamVi::maDV).distinct().toList();
                var refs=chonTheoDoi.entrySet().stream().filter(x->x.getValue().isSelected())
                        .map(x->new BuoiDieuTri.ThamChieu(x.getKey().ma(),x.getKey().rang(),x.getKey().ten())).toList();
                String noiDung=theoDoi.getText().strip();
                if(ten.getText().isBlank()||soPhut<1||soPhut>720)
                    throw new IllegalArgumentException("Nhập tên buổi và thời lượng từ 1 đến 720 phút.");
                if(l!=Loai.KIEM_TRA&&dv.isEmpty())throw new IllegalArgumentException("Chọn dịch vụ thực hiện của buổi.");
                if(l!=Loai.DIEU_TRI&&noiDung.isBlank()&&refs.isEmpty())throw new IllegalArgumentException("Nhập nội dung hoặc chọn phạm vi theo dõi.");
                if(l==Loai.DIEU_TRI&&(!noiDung.isBlank()||!refs.isEmpty())||l==Loai.KIEM_TRA&&chonDv.values().stream().anyMatch(JCheckBox::isSelected))
                    if(JOptionPane.showConfirmDialog(dialog,"Bỏ lựa chọn không thuộc loại buổi đã chọn?","Đổi loại buổi",
                            JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
                var td=l==Loai.DIEU_TRI?null:new BuoiDieuTri.TheoDoi(noiDung,refs,null);
                var moi=doi(cu,ten.getText().strip(),dv,soPhut,hienTai?cu.tuNgay():ngay.getNgay(),ghi.getText().strip(),
                        cu.ganPhieuKhoiTao(),pv,td,i);
                if(them)buoi.add(moi);else buoi.set(i,moi);
                ve();khiDoi.run();dialog.dispose();
            }catch(java.text.ParseException ex){bao.setText("Nhập thời lượng từ 1 đến 720 phút.");}
             catch(IllegalArgumentException ex){bao.setText(ex.getMessage());}
        });
        var footer=new JPanel(new BorderLayout(8,0));
        footer.add(bao,BorderLayout.CENTER);footer.add(GiaoDienChung.hang(huy,luu),BorderLayout.EAST);
        var cuon=new JScrollPane(noi);cuon.setBorder(null);cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        editor.add(cuon,BorderLayout.CENTER);editor.add(footer,BorderLayout.SOUTH);
        dialog.add(editor);hienLoai.run();phut.setValue(cu.thoiLuong());coHop.run();
        dialog.setVisible(true);
    }

    private List<BuoiDieuTri.PhamVi> phamViChon(Map<PhamVi,JCheckBox> ds){
        return ds.entrySet().stream().filter(x->x.getValue().isSelected())
                .map(x->new BuoiDieuTri.PhamVi(x.getKey().ma(),x.getKey().rang(),false)).toList();
    }
}
