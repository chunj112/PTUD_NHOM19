package iuh.se.nhom19.gui;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.dao.DotDieuTriDAO;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.BuoiDieuTri;
import iuh.se.nhom19.entity.record.TinhTrangRang;
import iuh.se.nhom19.utils.*;

final class PhacDoPanel extends JPanel {
    private final String maPhieu, nhaSi, tenNhaSi;
    private final PhieuKham phieu;
    private final String chanDoanHienTai;
    private final KeHoachDieuTriBUS bus;
    private final KhamBenhBUS kham;
    private final TaiChinhKeHoachBUS taiChinh;
    private final boolean suaDuoc;
    private final List<DichVu> danhMuc;
    private final List<TinhTrangRang> rang;
    private final Consumer<List<KeHoachDieuTri>> khiTai;
    private final Consumer<DotDieuTriDAO.LienKet> ganDot;
    private final Consumer<Boolean> danhDau;
    private DotDieuTriDAO.LienKet dot;
    private boolean chotDot, dangDien, moTaoNgay;
    private final JComboBox<KeHoachDieuTri> danhSach = new JComboBox<>();
    private String maDotDangXem;
    private final JPanel cacDot=GiaoDienChung.doc(), chan=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
    private final JLabel bao=GiaoDienChung.chu(" ",12,false), gia=GiaoDienChung.chu(" ",13,true);
    private TaiChinhKeHoachBUS.ChiTietGoi chiTiet;
    private record DuLieu(List<KeHoachDieuTri> phacDo,DotDieuTriDAO.LienKet dot,List<ChiTietPhieuKham> dichVu) {}

    PhacDoPanel(PhienDangNhap phien,PhieuKham phieu,String chanDoanHienTai,boolean suaDuoc,List<DichVu> danhMuc,
            List<TinhTrangRang> rang,DotDieuTriDAO.LienKet dot,boolean chotDot,
            Consumer<DotDieuTriDAO.LienKet> ganDot,Consumer<Boolean> danhDau,
            Consumer<List<KeHoachDieuTri>> khiTai,boolean moTaoNgay) {
        this.phieu=phieu;this.chanDoanHienTai=chanDoanHienTai;
        this.maPhieu=phieu.getMaPhieuKham();this.suaDuoc=suaDuoc;this.danhMuc=danhMuc;this.dot=dot;this.chotDot=chotDot;
        this.ganDot=ganDot;this.danhDau=danhDau;
        this.rang=rang;this.khiTai=khiTai;
        this.moTaoNgay=moTaoNgay;
        nhaSi=phien.getTaiKhoan().getNhanVien().getMaNV();
        tenNhaSi=phien.getTaiKhoan().getNhanVien().getHoTen();
        bus=new KeHoachDieuTriBUS(phien);kham=new KhamBenhBUS(phien);taiChinh=new TaiChinhKeHoachBUS(phien);
        setLayout(new BorderLayout(0,8));
        danhSach.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int i,boolean sel,boolean f) {
                return super.getListCellRendererComponent(list,value instanceof KeHoachDieuTri k?
                        k.getTen()+" · "+k.getTrangThai():"Chưa có phác đồ",i,sel,f);
            }
        });
        add(PhongCachLichHen.oNhap("Phác đồ của bệnh nhân",danhSach),BorderLayout.NORTH);
        var cuon=new JScrollPane(cacDot);cuon.setBorder(null);
        cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.getVerticalScrollBar().setUnitIncrement(20);
        add(cuon,BorderLayout.CENTER);
        var phanChan=new JPanel(new BorderLayout());
        phanChan.add(bao,BorderLayout.NORTH);phanChan.add(chan,BorderLayout.CENTER);
        add(phanChan,BorderLayout.SOUTH);
        danhSach.addActionListener(e->{if(!dangDien) taiChiTiet();});
        SwingUtilities.invokeLater(()->tai(dot==null?null:dot.maKHDT()));
    }

    private void tai(String id) {
        TacVuGUI.chay(this,bao,()->new DuLieu(bus.lay(maPhieu),kham.dotCuaLuot(maPhieu),
                kham.layPhieu(maPhieu).getDanhSachDichVu()),duLieu->{
            var ds=duLieu.phacDo();
            phieu.setDanhSachDichVu(duLieu.dichVu());
            if(!Objects.equals(dot,duLieu.dot())){
                dot=duLieu.dot();chotDot=false;ganDot.accept(dot);
            }
            String maChon=id==null&&dot!=null?dot.maKHDT():id;
            khiTai.accept(ds);
            dangDien=true;
            danhSach.removeAllItems();
            for(var k:ds){danhSach.addItem(k);if(k.getMaKHDT().equals(maChon)) danhSach.setSelectedItem(k);}
            dangDien=false;
            taiChiTiet();
            if (moTaoNgay) {
                moTaoNgay=false;
                if (ds.isEmpty()) taoPhacDo(null);
            }
        });
    }

    private void taiChiTiet() {
        chiTiet=null;
        dien();
        var k=(KeHoachDieuTri)danhSach.getSelectedItem();
        if(k!=null) TacVuGUI.chay(this,bao,()->taiChinh.chiTietTheoPhieu(maPhieu,k.getMaKHDT()),c->{chiTiet=c;dien();});
    }

    private void dien() {
        cacDot.removeAll();chan.removeAll();
        var k=(KeHoachDieuTri)danhSach.getSelectedItem();
        if(k==null) {
            GiaoDienChung.them(cacDot,GiaoDienChung.chu("Bệnh nhân chưa có phác đồ.",17,true));
            if(suaDuoc) chan.add(nut("Tạo phác đồ",true,()->taoPhacDo(null)));
        } else {
            boolean tacGia=nhaSi.equals(k.getMaNhaSiLap());
            boolean dang=k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN;
            boolean nhap=k.getTrangThai()==TrangThaiKeHoach.NHAP;
            long xong=k.getCacDot().stream().filter(x->x.getTrangThai()==TrangThaiDot.HOAN_THANH).count();
            GiaoDienChung.them(cacDot,GiaoDienChung.chu(k.getTen()+" · "+xong+"/"+k.getCacDot().size()+" đợt hoàn thành",17,true));
            GiaoDienChung.them(cacDot,GiaoDienChung.nhanTrangThai(k.getTrangThai()));
            k.getCacDot().stream().findFirst().flatMap(d->d.getBaoGia().stream().findFirst())
                    .ifPresent(r->GiaoDienChung.them(cacDot,nhan("Dịch vụ chính · "+r.ten())));
            if(k.getMucTieu()!=null&&!k.getMucTieu().isBlank())GiaoDienChung.them(cacDot,nhan(k.getMucTieu()));
            if(k.getChanDoanLienQuan()!=null&&!k.getChanDoanLienQuan().isBlank())
                GiaoDienChung.them(cacDot,nhan("Chẩn đoán · "+k.getChanDoanLienQuan()));
            var ngay=java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
            GiaoDienChung.them(cacDot,nhan("Dự kiến bắt đầu "+k.getBatDau().format(ngay)+" · Kết thúc "
                    +(k.getKetThuc()==null?"Chưa xác định":k.getKetThuc().format(ngay))));
            if(k.getLucChotGia()==null)GiaoDienChung.them(cacDot,nhan("Dự toán · "+tien(k.getChiPhiDuKien())));
            if(chiTiet!=null) {
                var so=chiTiet.tong();
                gia.setText(html("Giá đã xác nhận: "+tien(so.giaThoaThuan())+" · Đã thu: "+tien(so.daThu())
                        +"\nSố dư: "+tien(so.conLai())+" · Đến hạn: "+tien(chiTiet.denHan())));
                GiaoDienChung.them(cacDot,gia);
            }
            if (k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI)
                GiaoDienChung.them(cacDot,nhan(k.isChoDuyetNgoaiLe()?"Chờ Quản lý duyệt giá ngoại lệ."
                        :"Chờ Lễ tân xác nhận chi phí với bệnh nhân."));
            var dangXem=themTienDo(k);
            if(suaDuoc) {
                JButton khac=PhongCachLichHen.nut("⋯ Thao tác khác",false);
                JPopupMenu menu=new JPopupMenu();
                themMuc(menu,"Tạo phác đồ khác",()->taoPhacDo(null));
                if(tacGia&&dang&&k.isTinhTheoDonVi()&&k.getCacDot().stream().noneMatch(DotDieuTri::isChoXacNhanPhatSinh))
                    themMuc(menu,"Bổ sung răng hoặc dịch vụ",()->moBaoGia(k,true));
                if (tacGia&&(nhap||k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI))
                    themMuc(menu,"Hủy phác đồ",()->doiTrangThai(k,TrangThaiKeHoach.DA_HUY));
                if (tacGia&&dang&&(dot==null||!dot.maKHDT().equals(k.getMaKHDT())))
                    themMuc(menu,"Tạm dừng phác đồ",()->doiTrangThai(k,TrangThaiKeHoach.TAM_DUNG));
                if (tacGia&&k.getTrangThai()==TrangThaiKeHoach.TAM_DUNG)
                    themMuc(menu,"Tiếp tục điều trị",()->doiTrangThai(k,TrangThaiKeHoach.DANG_THUC_HIEN));
                khac.addActionListener(e->menu.show(khac,0,khac.getHeight()));
                chan.add(khac);
            }
            if(suaDuoc && nhap && tacGia) {
                chan.add(nut("Mở bản nháp",true,()->taoPhacDo(k)));
            } else if (suaDuoc && dang && dot==null && dangXem!=null&&!dangXem.isChoXacNhanPhatSinh()
                    && dangXem.getTrangThai()!=TrangThaiDot.HOAN_THANH&&dangXem.getTrangThai()!=TrangThaiDot.BO_QUA) {
                if(dangXem.getCacBuoi().isEmpty())chan.add(nut("Bắt đầu đợt trong lượt này",true,()->gan(k,dangXem,null)));
                else {
                    var conTrong=dangXem.getCacBuoi().stream().filter(b->b.maPhieuKham()==null
                            &&(b.maLH()==null||"DA_HUY".equals(b.trangThaiLich()))).toList();
                    if(!conTrong.isEmpty()){
                        var chon=new JComboBox<>(conTrong.toArray(BuoiDieuTri[]::new));
                        chon.setRenderer(new DefaultListCellRenderer(){
                            @Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                                return super.getListCellRendererComponent(l,v instanceof BuoiDieuTri b?b.ten():v,i,s,f);
                            }
                        });
                        chan.add(chon);
                        chan.add(nut("Gắn buổi với lượt khám",true,()->gan(k,dangXem,(BuoiDieuTri)chon.getSelectedItem())));
                    }
                }
            } else if(suaDuoc && dot!=null && dot.maKHDT().equals(k.getMaKHDT()) && dang
                    && dangXem!=null&&dot.maDot().equals(dangXem.getMaDot())
                    && "DANG_THUC_HIEN".equals(dot.trangThaiDot())) {
                boolean conBuoi=dangXem.getCacBuoi().stream().anyMatch(b->!maPhieu.equals(b.maPhieuKham())
                        &&!"DA_KHAM".equals(b.trangThaiKham()));
                var chot=nut(chotDot?"Bỏ đánh dấu hoàn thành đợt":"Đánh dấu hoàn thành đợt",!chotDot,()->{
                    chotDot=!chotDot;danhDau.accept(chotDot);dien();
                });
                chot.setEnabled(!conBuoi||chotDot);
                if(conBuoi)GiaoDienChung.them(cacDot,nhan("Còn buổi chưa hoàn thành. Có thể hoàn tất riêng lượt khám này."));
                chan.add(chot);
            } else if(dang && tacGia && !k.getCacDot().isEmpty() && k.getCacDot().stream().allMatch(
                    d->d.getTrangThai()==TrangThaiDot.HOAN_THANH||d.getTrangThai()==TrangThaiDot.BO_QUA)) {
                chan.add(nut("Hoàn thành phác đồ",true,()->{
                    if (JOptionPane.showConfirmDialog(this,"Hoàn thành phác đồ về chuyên môn?","Xác nhận",
                            JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
                    TacVuGUI.chay(this,bao,()->{bus.hoanThanh(maPhieu,k.getMaKHDT());return k.getMaKHDT();},this::tai);
                }));
            }
        }
        revalidate();repaint();
    }

    private void gan(KeHoachDieuTri k,DotDieuTri d,BuoiDieuTri b){
        TacVuGUI.chay(this,bao,()->kham.ganDot(maPhieu,d.getMaDot(),b==null?null:b.maBuoi()),moi->{
            dot=moi;chotDot=false;ganDot.accept(moi);tai(k.getMaKHDT());
        });
    }

    private DotDieuTri themTienDo(KeHoachDieuTri k) {
        var ds=k.getCacDot();
        if (ds.isEmpty()) {
            GiaoDienChung.them(cacDot,nhan("Chưa có đợt điều trị."));
            return null;
        }
        var xem=ds.stream().filter(d->d.getMaDot().equals(maDotDangXem)).findFirst()
                .orElseGet(()->ds.stream().filter(d->dot!=null&&d.getMaDot().equals(dot.maDot())).findFirst().orElse(ds.getFirst()));
        maDotDangXem=xem.getMaDot();
        var cotTrai=GiaoDienChung.doc();
        for (var d:ds) {
            var nut=new JToggleButton(d.getTen()+" · "+(d.isChoXacNhanPhatSinh()?"Chờ xác nhận":d.getTrangThai()),d==xem);
            nut.setHorizontalAlignment(SwingConstants.LEFT);
            nut.setMaximumSize(new Dimension(Integer.MAX_VALUE,36));
            nut.addActionListener(e->{maDotDangXem=d.getMaDot();dien();});
            GiaoDienChung.them(cotTrai,nut);
            var so=chiTiet==null?null:chiTiet.cacDot().stream().filter(x->x.maDot().equals(d.getMaDot())).findFirst().orElse(null);
            GiaoDienChung.them(cotTrai,nhan((d.getLichHenHienThi()==null||d.getLichHenHienThi().isBlank()?"Chưa có lịch":"Có lịch hẹn")
                    +" · "+(so==null?"Chưa xác định":so.trangThai())));
        }
        var haiCot=new JPanel(new GridLayout(1,2,12,0));
        haiCot.setOpaque(false);haiCot.add(cotTrai);haiCot.add(theDot(xem));
        GiaoDienChung.them(cacDot,haiCot);
        return xem;
    }

    private JPanel theDot(DotDieuTri d) {
        var b=PhongCachLichHen.card();
        JPanel noi=GiaoDienChung.doc();
        GiaoDienChung.them(noi,GiaoDienChung.chu(d.getTen(),15,true));
        GiaoDienChung.them(noi,GiaoDienChung.nhanTrangThai(d.isChoXacNhanPhatSinh()?"Chờ xác nhận":d.getTrangThai()));
        GiaoDienChung.them(noi,nhan(d.getNoiDung()));
        var dv=d.getDichVuDuKien().stream().map(ma->danhMuc.stream().filter(x->x.getMaDV().equals(ma))
                .map(DichVu::getTenDV).findFirst().orElse(ma)).toList();
        GiaoDienChung.them(noi,nhan("Dịch vụ dự kiến: "+String.join(", ",dv)+" · "+d.getThoiLuong()+" phút/buổi · "+d.getSoBuoiDuKien()+" buổi"));
        if(d.getBaoGia().isEmpty())
            GiaoDienChung.them(noi,nhan("Răng / phạm vi: "+Objects.toString(d.getPhamViDieuTri(),"—")
                    +"\nKhoảng ngày: "+Objects.toString(d.getTuNgay(),"—")+" đến "+Objects.toString(d.getDenNgay(),"—")));
        else for(var row:d.getBaoGia())GiaoDienChung.them(noi,nhan(row.ten()+" · "
                +Objects.toString(row.hienThiPhamVi(),row.soLuong()+" "+row.donVi())+" · "+tien(row.thanhTien())));
        GiaoDienChung.them(noi,nhan("Lịch: "+Objects.toString(d.getLichHenHienThi(),"—")
                +"\nPhiếu: "+(d.getCacPhieu().isEmpty()?Objects.toString(d.getMaPhieuKhamThucHien(),"—"):String.join(", ",d.getCacPhieu()))));
        if(!d.getCacBuoi().isEmpty()){
            long xong=d.getCacBuoi().stream().filter(buoi->"DA_KHAM".equals(buoi.trangThaiKham())).count();
            GiaoDienChung.them(noi,GiaoDienChung.chu(xong+"/"+d.getCacBuoi().size()+" buổi hoàn thành",14,true));
            for(var buoi:d.getCacBuoi()){
                GiaoDienChung.them(noi,GiaoDienChung.chu(buoi.thuTu()+". "+buoi.ten(),13,true));
                GiaoDienChung.them(noi,nhan(buoi.thoiLuong()+" phút · "+buoi.tenTrangThaiKham()+" · "+buoi.tenTrangThaiLich()
                        +(buoi.ngayHen()==null?"":" · "+buoi.ngayHen()+" "+buoi.gioHen())
                        +(buoi.ngayHen()!=null||buoi.tuNgay()==null?"":" · Dự kiến "+buoi.tuNgay()
                            +(buoi.denNgay()==null?"":" đến "+buoi.denNgay()))
                        +(buoi.maPhieuKham()==null?"":"\nPhiếu "+buoi.maPhieuKham())
                        +(buoi.noiDung()==null||buoi.noiDung().isBlank()?"":"\n"+buoi.noiDung())
                        +(buoi.ghiChu()==null||buoi.ghiChu().isBlank()?"":"\n"+buoi.ghiChu())));
            }
        }
        if(chiTiet!=null) chiTiet.cacDot().stream().filter(p->p.maDot().equals(d.getMaDot())).findFirst().ifPresent(
                p->GiaoDienChung.them(noi,nhan(tien(p.soTien())+" · "+p.trangThai())));
        boolean dangChon=dot!=null&&dot.maDot().equals(d.getMaDot());
        if(dangChon) GiaoDienChung.them(noi,nhan(chotDot?"Lượt này sẽ chốt đợt khi hoàn tất":"Đợt của lượt đang xem"));
        if (d.getGhiChu()!=null&&!d.getGhiChu().isBlank()) GiaoDienChung.them(noi,nhan("Ghi chú: "+d.getGhiChu()));
        b.add(noi);return b;
    }

    void taoPhacDo(KeHoachDieuTri cu) {
        moBaoGia(cu,false);
    }

    private void moBaoGia(KeHoachDieuTri cu,boolean phatSinh) {
        TacVuGUI.chay(this,bao,kham::layDichVuDangApDung,ds->{
            var p=new BaoGiaPhacDoPanel(cu,ds,rang,tenNhaSi,phatSinh,phieu.getBenhNhan().getHoTen(),
                    maPhieu,phieu.getNgayKham(),chanDoanHienTai);
            Window owner=SwingUtilities.getWindowAncestor(this);
            var d=p.hopThoai(owner,phatSinh?"Bổ sung phạm vi điều trị":cu==null?"Tạo phác đồ":"Sửa bản nháp phác đồ");
            p.khiLuu(gui->{
                try {
                    var input=p.docForm();
                    TacVuGUI.chay(p,p.thongBao(),()->bus.luuBaoGia(maPhieu,input,gui,phatSinh),moi->{
                        d.dispose();tai(moi.getMaKHDT());
                    });
                } catch(IllegalArgumentException loi) {p.thongBao().setText(loi.getMessage());}
            },()->{if(p.coTheDong())d.dispose();});
            d.setVisible(true);
        });
    }

    private void doiTrangThai(KeHoachDieuTri k,TrangThaiKeHoach moi) {
        if (JOptionPane.showConfirmDialog(this,"Chuyển phác đồ sang "+moi+"?","Xác nhận",JOptionPane.YES_NO_OPTION)!=0) return;
        TacVuGUI.chay(this,bao,()->{bus.doiTrangThaiV4(maPhieu,k.getMaKHDT(),moi);return k.getMaKHDT();},this::tai);
    }

    private static void themMuc(JPopupMenu menu,String ten,Runnable viec) {
        JMenuItem item=new JMenuItem(ten);
        item.addActionListener(e->viec.run());
        menu.add(item);
    }
    private static JButton nut(String ten,boolean chinh,Runnable r) {
        var b=PhongCachLichHen.nut(ten,chinh);b.addActionListener(e->r.run());return b;
    }
    private static String tien(java.math.BigDecimal t){return t==null?"Chưa xác định":ThoiGian.tien(t);}
    private static JLabel nhan(String s){return GiaoDienChung.chu(html(Objects.toString(s,"")),13,false);}
    private static String html(String s){return "<html>"+s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\n","<br>")+"</html>";}
}
