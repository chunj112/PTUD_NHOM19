package iuh.se.nhom19.gui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.entity.record.BuoiDieuTri;
import iuh.se.nhom19.entity.DichVu;

final class SoanBuoiDieuTriPanel extends JPanel {
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final List<NhapBuoi> buoi=new ArrayList<>();
    private final JPanel danhSach=GiaoDienChung.doc(), chiTiet=new JPanel(new BorderLayout());
    private final Runnable khiDoi;
    private List<DichVu> dichVu=List.of();
    private int chon;
    private String maPhieu;
    private LocalDate ngayKham;
    private boolean dangCapNhat;

    SoanBuoiDieuTriPanel(List<BuoiDieuTri> cu,int soMacDinh,Runnable khiDoi){
        this.khiDoi=khiDoi;
        setLayout(new BorderLayout(0,8));setOpaque(false);chiTiet.setOpaque(false);
        if(cu.isEmpty())for(int i=0;i<Math.max(1,soMacDinh);i++)buoi.add(new NhapBuoi(null,i+1));
        else for(var b:cu)buoi.add(new NhapBuoi(b,b.thuTu()));
        var them=PhongCachLichHen.nut("+ Thêm buổi điều trị",false);
        them.addActionListener(e->{buoi.add(new NhapBuoi(null,buoi.size()+1));chon=buoi.size()-1;ve();khiDoi.run();});
        var dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,canh(GiaoDienChung.chu("Buổi điều trị",16,true),them));
        GiaoDienChung.them(dau,danhSach);
        add(dau,BorderLayout.NORTH);add(chiTiet,BorderLayout.CENTER);
        ve();
    }

    private static JPanel canh(Component trai, Component phai){
        var p=new JPanel(new BorderLayout(8,0));p.setOpaque(false);
        p.add(trai,BorderLayout.CENTER);p.add(phai,BorderLayout.EAST);return p;
    }

    private void doiThuTu(int delta){
        int sau=chon+delta;
        if(sau<0||sau>=buoi.size()||buoi.get(chon).khoa||buoi.get(sau).khoa)return;
        Collections.swap(buoi,chon,sau);chon=sau;ve();khiDoi.run();
    }

    private void ve(){
        danhSach.removeAll();
        for(int i=0;i<buoi.size();i++){
            int viTri=i;
            var b=buoi.get(i);
            var ten=PhongCachLichHen.nut(" ",false);
            b.nutDong=ten;b.capNhatNhan(viTri);
            ten.setHorizontalAlignment(SwingConstants.LEFT);
            if(i==chon)ten.setBorder(BorderFactory.createLineBorder(GiaoDienChung.CHU_DAO));
            ten.addActionListener(e->{chon=viTri;ve();});
            if(i==chon&&!b.khoa){
                var thaoTac=PhongCachLichHen.nut("⋯",false);
                thaoTac.setToolTipText("Thao tác buổi "+(i+1));
                thaoTac.getAccessibleContext().setAccessibleName("Thao tác buổi "+(i+1));
                var menu=new JPopupMenu();
                muc(menu,"Đưa lên",i>0&&!buoi.get(i-1).khoa,()->doiThuTu(-1));
                muc(menu,"Đưa xuống",i+1<buoi.size()&&!buoi.get(i+1).khoa,()->doiThuTu(1));
                muc(menu,"Bỏ buổi",buoi.size()>1,()->{
                    buoi.remove(chon);chon=Math.min(chon,buoi.size()-1);ve();khiDoi.run();
                });
                thaoTac.setComponentPopupMenu(menu);
                thaoTac.addActionListener(e->menu.show(thaoTac,0,thaoTac.getHeight()));
                GiaoDienChung.them(danhSach,canh(ten,thaoTac));
            } else GiaoDienChung.them(danhSach,ten);
        }
        chiTiet.removeAll();chiTiet.add(buoi.get(chon).panel,BorderLayout.CENTER);
        buoi.get(chon).hienNgay();
        revalidate();repaint();
    }

    private static void muc(JPopupMenu menu,String ten,boolean cho,Runnable viec){
        var m=new JMenuItem(ten);m.setEnabled(cho);m.addActionListener(e->viec.run());menu.add(m);
    }

    void phieuHienTai(String ma,LocalDate ngay){
        if(Objects.equals(maPhieu,ma)&&Objects.equals(ngayKham,ngay))return;
        maPhieu=ma;ngayKham=ngay;ve();
    }

    void capNhatDichVu(List<DichVu> dv){
        if(dichVu.equals(dv))return;
        dichVu=List.copyOf(dv);
        dangCapNhat=true;
        try{
            var ma=dichVu.stream().map(DichVu::getMaDV).toList();
            for(var b:buoi){b.rieng.retainAll(ma);b.nap();}
        } finally {dangCapNhat=false;}
        ve();
    }

    int soBuoi(){return buoi.size();}
    int tongPhut(){return buoi.stream().mapToInt(b->(int)b.phut.getValue()).sum();}

    List<BuoiDieuTri> doc(){
        var ds=new ArrayList<BuoiDieuTri>();
        for(int i=0;i<buoi.size();i++){
            var b=buoi.get(i);
            try{b.phut.commitEdit();}
            catch(java.text.ParseException e){throw new IllegalArgumentException("Nhập thời lượng hợp lệ cho buổi "+(i+1)+".");}
            boolean hienTai=i==0&&maPhieu!=null;
            var tu=hienTai?ngayKham:b.ngayDuKien.getNgay();
            String ten=b.ten.getText().strip();
            ds.add(new BuoiDieuTri(ten.isEmpty()?"Buổi "+(i+1):ten,b.noiDung,b.maDichVu(),
                    (int)b.phut.getValue(),tu,null,b.ghiChu.getText().strip(),hienTai));
        }
        return ds;
    }

    private final class NhapBuoi {
        final JPanel panel=GiaoDienChung.doc();
        final JTextField ten=new JTextField(), ghiChu=new JTextField();
        final BoChonNgay ngayDuKien=new BoChonNgay(null);
        final JSpinner phut;
        final JLabel nhanPhieu=GiaoDienChung.chu(" ",13,false);
        final JPanel ngay=GiaoDienChung.doc(), cacDichVu=GiaoDienChung.doc();
        final String noiDung;
        final boolean khoa;
        private JButton nutDong;
        private final Set<String> rieng=new LinkedHashSet<>();
        private boolean daSuaPhut;

        NhapBuoi(BuoiDieuTri cu,int thuTu){
            khoa=cu!=null&&(cu.maLH()!=null||cu.maPhieuKham()!=null);
            noiDung=cu==null?"":Objects.toString(cu.noiDung(),"");
            ten.setText(cu==null?"Buổi "+thuTu:cu.ten());
            ghiChu.setText(cu==null?"":cu.ghiChu());
            daSuaPhut=cu!=null;
            if(cu!=null)rieng.addAll(cu.dichVu());
            ngayDuKien.setNgay(cu==null?null:cu.tuNgay());
            phut=new JSpinner(new SpinnerNumberModel(cu==null?30:cu.thoiLuong(),1,720,5));
            GiaoDienChung.them(panel,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Tên hoặc nội dung buổi",ten),
                    PhongCachLichHen.oNhap("Thời lượng (phút)",phut)));
            if(!noiDung.isBlank())GiaoDienChung.them(panel,BaoGiaPhacDoPanel.nhanDai(noiDung));
            GiaoDienChung.them(panel,nhanPhieu);
            var boNgay=PhongCachLichHen.nut("Xóa ngày",false);
            boNgay.setEnabled(!khoa);
            boNgay.addActionListener(e->ngayDuKien.setNgay(null));
            var hang=new JPanel(new GridBagLayout());hang.setOpaque(false);
            GiaoDienChung.themBoLoc(hang,PhongCachLichHen.oNhap("Ngày dự kiến (tùy chọn)",ngayDuKien));
            GiaoDienChung.themBoLoc(hang,boNgay);
            ngay.add(hang);
            GiaoDienChung.them(panel,ngay);
            GiaoDienChung.them(panel,cacDichVu);
            GiaoDienChung.them(panel,PhongCachLichHen.oNhap("Ghi chú buổi",ghiChu));
            phut.addChangeListener(e->{if(!dangCapNhat){daSuaPhut=true;doiNoiDung();}});
            TimSDTGUI.khiNhap(ten,this::doiNoiDung);TimSDTGUI.khiNhap(ghiChu,khiDoi);
            TimSDTGUI.khiNhap(ngayDuKien,this::doiNoiDung);
            for(var c:List.of(ten,ghiChu,phut,ngayDuKien))c.setEnabled(!khoa);
            nap();
        }

        private void doiNoiDung(){
            capNhatNhan(buoi.indexOf(this));khiDoi.run();
        }

        private void capNhatNhan(int i){
            if(nutDong==null||i<0)return;
            String thuTu="Buổi "+(i+1);
            String tenHienThi=ten.getText().strip();
            String lich=i==0&&maPhieu!=null?"Phiếu hiện tại":ngayDuKien.getNgay()==null
                    ?"Chưa xác định thời gian":NGAY.format(ngayDuKien.getNgay());
            nutDong.setText(thuTu+(tenHienThi.isBlank()||thuTu.equals(tenHienThi)?"":" · "+tenHienThi)
                    +" · "+phut.getValue()+" phút · "+lich);
        }

        void hienNgay(){
            boolean hienTai=buoi.getFirst()==this&&maPhieu!=null;
            nhanPhieu.setVisible(hienTai);
            if(hienTai)nhanPhieu.setText("Phiếu hiện tại "+maPhieu+(ngayKham==null?"":" · "+NGAY.format(ngayKham)));
            ngay.setVisible(!hienTai);
        }

        List<String> maDichVu(){
            return dichVu.stream().map(DichVu::getMaDV).filter(m->rieng.isEmpty()||rieng.contains(m)).toList();
        }

        void nap(){
            capNhatPhut();
            cacDichVu.removeAll();
            if(dichVu.size()>1){
                var chon=PhongCachLichHen.nut(tenDichVu(),false);
                chon.setEnabled(!khoa);
                chon.addActionListener(e->{
                    var menu=new JPopupMenu();
                    muc(menu,"Dùng tất cả dịch vụ của đợt",true,()->{rieng.clear();chon.setText(tenDichVu());doiDichVu();});
                    for(var d:dichVu){
                        String ma=d.getMaDV();
                        var o=new JCheckBoxMenuItem(d.getTenDV(),rieng.isEmpty()||rieng.contains(ma));
                        o.addActionListener(b->{
                            if(rieng.isEmpty())dichVu.forEach(v->rieng.add(v.getMaDV()));
                            if(o.isSelected())rieng.add(ma);else if(rieng.size()>1)rieng.remove(ma);
                            chon.setText(tenDichVu());doiDichVu();
                        });
                        menu.add(o);
                    }
                    menu.show(chon,0,chon.getHeight());
                });
                GiaoDienChung.them(cacDichVu,PhongCachLichHen.oNhap("Dịch vụ của buổi",chon));
            } else GiaoDienChung.them(cacDichVu,GiaoDienChung.chu("Kế thừa dịch vụ và phạm vi của đợt",13,false));
        }

        private void doiDichVu(){
            dangCapNhat=true;
            try{capNhatPhut();}finally{dangCapNhat=false;}
            ve();khiDoi.run();
        }

        private void capNhatPhut(){
            if(!daSuaPhut&&!dichVu.isEmpty()){
                int tong=dichVu.stream().filter(d->rieng.isEmpty()||rieng.contains(d.getMaDV())).mapToInt(DichVu::getThoiGianThucHien).sum();
                phut.setValue(Math.max(1,Math.min(720,tong)));
            }
        }

        private String tenDichVu(){
            return rieng.isEmpty()||rieng.size()==dichVu.size()?"Dùng tất cả dịch vụ của đợt":"Đã chọn "+rieng.size()+" dịch vụ";
        }
    }
}

