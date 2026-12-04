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
import iuh.se.nhom19.utils.*;

final class PhacDoPanel extends JPanel {
    private final String maPhieu, nhaSi, tenNhaSi;
    private final PhieuKham phieu;
    private final String chanDoanHienTai;
    private static final java.time.format.DateTimeFormatter NGAY=java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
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
    private boolean thuGonDot;
    private final JPanel cacDot=GiaoDienChung.doc(), chan=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
    private final JLabel bao=GiaoDienChung.chu(" ",12,false);
    private TaiChinhKeHoachBUS.ChiTietGoi chiTiet;
    private record DuLieu(List<KeHoachDieuTri> phacDo,DotDieuTriDAO.LienKet dot) {}

    PhacDoPanel(PhienDangNhap phien,PhieuKham phieu,String chanDoanHienTai,boolean suaDuoc,List<DichVu> danhMuc,
            List<TinhTrangRang> rang,DotDieuTriDAO.LienKet dot,boolean chotDot,
            Consumer<DotDieuTriDAO.LienKet> ganDot,Consumer<Boolean> danhDau,
            Consumer<List<KeHoachDieuTri>> khiTai,boolean moTaoNgay) {
        this(phien,phieu,chanDoanHienTai,suaDuoc,danhMuc,rang,dot,chotDot,ganDot,danhDau,khiTai,moTaoNgay,
                new KeHoachDieuTriBUS(phien),new KhamBenhBUS(phien),new TaiChinhKeHoachBUS(phien));
    }

    PhacDoPanel(PhienDangNhap phien,PhieuKham phieu,String chanDoanHienTai,boolean suaDuoc,List<DichVu> danhMuc,
            List<TinhTrangRang> rang,DotDieuTriDAO.LienKet dot,boolean chotDot,
            Consumer<DotDieuTriDAO.LienKet> ganDot,Consumer<Boolean> danhDau,Consumer<List<KeHoachDieuTri>> khiTai,
            boolean moTaoNgay,KeHoachDieuTriBUS bus,KhamBenhBUS kham,TaiChinhKeHoachBUS taiChinh) {
        this.phieu=phieu;this.chanDoanHienTai=chanDoanHienTai;
        this.maPhieu=phieu.getMaPhieuKham();this.suaDuoc=suaDuoc;this.danhMuc=danhMuc;this.dot=dot;this.chotDot=chotDot;
        this.ganDot=ganDot;this.danhDau=danhDau;
        this.rang=rang;this.khiTai=khiTai;
        this.moTaoNgay=moTaoNgay;
        nhaSi=phien.getTaiKhoan().getNhanVien().getMaNV();
        tenNhaSi=phien.getTaiKhoan().getNhanVien().getHoTen();
        this.bus=bus;this.kham=kham;this.taiChinh=taiChinh;
        setLayout(new BorderLayout(0,8));
        setBackground(GiaoDienChung.NEN);
        danhSach.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int i,boolean sel,boolean f) {
                return super.getListCellRendererComponent(list,value instanceof KeHoachDieuTri k?
                        k.getTen()+" · "+trangThai(k):"Chưa có phác đồ",i,sel,f);
            }
        });
        add(PhongCachLichHen.oNhap("Phác đồ của bệnh nhân",danhSach),BorderLayout.NORTH);
        var cuon=new JScrollPane(cacDot);cuon.setBorder(null);
        cuon.getViewport().setBackground(GiaoDienChung.NEN);
        cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.getVerticalScrollBar().setUnitIncrement(20);
        add(cuon,BorderLayout.CENTER);
        var phanChan=new JPanel(new BorderLayout());
        phanChan.add(bao,BorderLayout.NORTH);phanChan.add(chan,BorderLayout.CENTER);
        add(phanChan,BorderLayout.SOUTH);
        danhSach.addActionListener(e->{if(!dangDien){maDotDangXem=null;thuGonDot=false;taiChiTiet();}});
        SwingUtilities.invokeLater(()->tai(dot==null?null:dot.maKHDT()));
    }

    private void tai(String id) {
        TacVuGUI.chay(this,bao,()->new DuLieu(bus.lay(maPhieu),kham.dotCuaLuot(maPhieu)),duLieu->{
            var ds=duLieu.phacDo();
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
            boolean nhap=k.getTrangThai()==TrangThaiKeHoach.NHAP||k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI;
            long xong=k.getCacDot().stream().filter(x->x.getTrangThai()==TrangThaiDot.HOAN_THANH).count();
            var tongQuan=GiaoDienChung.doc();
            GiaoDienChung.them(tongQuan,GiaoDienChung.chu(k.getTen(),19,true));
            GiaoDienChung.them(tongQuan,GiaoDienChung.nhanTrangThai(trangThai(k)));
            String tenTacGia=tacGia?tenNhaSi:k.getMaNhaSiLap();
            var thongTin=GiaoDienChung.luoiThongTin(126);
            GiaoDienChung.dongThongTin(thongTin,"Nha sĩ phụ trách",tenTacGia);
            var phamVi=k.getCacDot().stream().flatMap(d->d.getBaoGia().stream()).map(r->r.ten()
                    +(r.hienThiPhamVi()==null?"":" · "+r.hienThiPhamVi())).distinct().toList();
            if(!phamVi.isEmpty())GiaoDienChung.dongThongTin(thongTin,"Răng / phạm vi",String.join(" / ",phamVi));
            GiaoDienChung.dongThongTin(thongTin,"Chẩn đoán",k.getChanDoanLienQuan());
            GiaoDienChung.dongThongTin(thongTin,"Mục tiêu",k.getMucTieu());
            GiaoDienChung.dongThongTin(thongTin,"Dự kiến",k.getBatDau()==null?null:ngay(k.getBatDau())
                    +(k.getKetThuc()==null||Objects.equals(k.getBatDau(),k.getKetThuc())?"":" – "+ngay(k.getKetThuc())));
            if(k.getLucChotGia()!=null)GiaoDienChung.dongThongTin(thongTin,"Xác nhận",k.getMaNVChotGia()+" · "+ngay(k.getLucChotGia().toLocalDate()));
            GiaoDienChung.them(tongQuan,thongTin);
            var tongCard=PhongCachLichHen.card();tongCard.add(tongQuan);GiaoDienChung.them(cacDot,tongCard);
            var tienDo=GiaoDienChung.doc();
            GiaoDienChung.them(tienDo,GiaoDienChung.chu("Tiến độ và tài chính",16,true));
            var bar=new JProgressBar(0,Math.max(1,k.getCacDot().size()));bar.setValue((int)xong);
            bar.setForeground(GiaoDienChung.CHU_DAO);
            bar.setStringPainted(true);bar.setString(xong+"/"+k.getCacDot().size()+" đợt hoàn thành");GiaoDienChung.them(tienDo,bar);
            var cacBuoi=k.getCacDot().stream().flatMap(d->d.getCacBuoi().stream()).toList();
            var taiChinh=GiaoDienChung.luoiThongTin(126);
            GiaoDienChung.dongThongTin(taiChinh,"Tiến độ buổi",cacBuoi.stream().filter(b->"DA_KHAM".equals(b.trangThaiKham())).count()
                    +"/"+cacBuoi.size()+" buổi hoàn thành");
            if(k.getLucChotGia()==null)GiaoDienChung.dongThongTin(taiChinh,"Dự toán",tien(k.getChiPhiDuKien()));
            if(chiTiet!=null) {
                var so=chiTiet.tong();
                GiaoDienChung.dongThongTin(taiChinh,"Giá đã xác nhận",tien(so.giaThoaThuan()));
                GiaoDienChung.dongThongTin(taiChinh,"Đã thu",tien(so.daThu()));
                GiaoDienChung.dongThongTin(taiChinh,"Số dư",tien(so.conLai()));
                GiaoDienChung.dongThongTin(taiChinh,"Đủ điều kiện thu",tien(chiTiet.denHan()));
                GiaoDienChung.dongThongTin(taiChinh,"Thanh toán",chiTiet.trangThaiThanhToan());
            }
            GiaoDienChung.them(tienDo,taiChinh);
            var tienCard=PhongCachLichHen.card();tienCard.add(tienDo);GiaoDienChung.them(cacDot,tienCard);
            if(k.isChoDuyetNgoaiLe())GiaoDienChung.them(cacDot,nhan("Chờ Quản lý duyệt giá ngoại lệ."));
            var dangXem=themTienDo(k);
            if(suaDuoc) {
                JButton khac=PhongCachLichHen.nut("⋯ Thao tác khác",false);
                JPopupMenu menu=new JPopupMenu();
                themMuc(menu,"Tạo phác đồ khác",()->taoPhacDo(null));
                if(tacGia&&dang&&k.isTinhTheoDonVi()&&k.getCacDot().stream().noneMatch(DotDieuTri::isChoXacNhanPhatSinh))
                    chan.add(nut("Thêm dịch vụ",false,()->moBaoGia(k,true)));
                if (tacGia&&(nhap||k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI))
                    themMuc(menu,"Hủy phác đồ",()->doiTrangThai(k,TrangThaiKeHoach.DA_HUY));
                if (tacGia&&dang&&(dot==null||!dot.maKHDT().equals(k.getMaKHDT())))
                    themMuc(menu,"Tạm dừng phác đồ",()->doiTrangThai(k,TrangThaiKeHoach.TAM_DUNG));
                if (tacGia&&k.getTrangThai()==TrangThaiKeHoach.TAM_DUNG)
                    themMuc(menu,"Tiếp tục điều trị",()->doiTrangThai(k,TrangThaiKeHoach.DANG_THUC_HIEN));
                khac.addActionListener(e->menu.show(khac,0,khac.getHeight()));
                chan.add(khac);
            }
            boolean daDuyetNgoaiLe=!k.isChoDuyetNgoaiLe()&&k.getCacDot().stream().flatMap(d->d.getBaoGia().stream())
                    .anyMatch(r->r.giaNgoaiLe()!=null);
            if(suaDuoc&&tacGia&&dang&&k.getCacDot().stream().anyMatch(DotDieuTri::isChoXacNhanPhatSinh)&&!k.isChoDuyetNgoaiLe())
                chan.add(nut("Xác nhận phát sinh",true,()->xacNhan(k)));
            if(suaDuoc && nhap && tacGia) {
                if(k.getTrangThai()==TrangThaiKeHoach.NHAP||k.isTinhTheoDonVi())
                    chan.add(nut("Chỉnh sửa",false,()->taoPhacDo(k)));
                if(k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI||daDuyetNgoaiLe){
                    var xac=nut("Xác nhận phác đồ",true,()->xacNhan(k));xac.setEnabled(!k.isChoDuyetNgoaiLe());chan.add(xac);
                }else chan.add(nut("Kiểm tra và xác nhận",true,()->taoPhacDo(k)));
            } else if (suaDuoc && dang && dot==null && dangXem!=null&&!dangXem.isChoXacNhanPhatSinh()
                    &&KhamBenhBUS.denThuTu(k,dangXem)
                    && dangXem.getTrangThai()!=TrangThaiDot.HOAN_THANH&&dangXem.getTrangThai()!=TrangThaiDot.BO_QUA) {
                if(dangXem.getCacBuoi().isEmpty())chan.add(nut("Bắt đầu đợt trong lượt này",true,()->gan(k,dangXem,null)));
                else {
                    var conTrong=java.util.Optional.ofNullable(KhamBenhBUS.buoiChoBatDau(dangXem)).stream().toList();
                    if(!conTrong.isEmpty()){
                        var chon=new JComboBox<>(conTrong.toArray(BuoiDieuTri[]::new));
                        chon.setRenderer(new DefaultListCellRenderer(){
                            @Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                                return super.getListCellRendererComponent(l,v instanceof BuoiDieuTri b?b.ten():v,i,s,f);
                            }
                        });
                        chan.add(chon);
                        chan.add(nut("Bắt đầu buổi điều trị",true,()->gan(k,dangXem,(BuoiDieuTri)chon.getSelectedItem())));
                    }
                }
            } else if(suaDuoc && dot!=null && dot.maKHDT().equals(k.getMaKHDT()) && dang
                    && dangXem!=null&&dot.maDot().equals(dangXem.getMaDot())
                    && "DANG_THUC_HIEN".equals(dot.trangThaiDot())) {
                boolean conBuoi=dangXem.getCacBuoi().stream().anyMatch(b->!maPhieu.equals(b.maPhieuKham())
                        &&!b.hoanThanhChuyenMon());
                var chot=nut(chotDot?"Bỏ đánh dấu hoàn thành đợt":"Đánh dấu hoàn thành đợt",!chotDot,()->{
                    chotDot=!chotDot;danhDau.accept(chotDot);dien();
                });
                chot.setEnabled(!conBuoi||chotDot);
                if(conBuoi)GiaoDienChung.them(cacDot,nhan("Còn buổi chưa hoàn thành. Có thể hoàn tất riêng lượt khám này."));
                boolean thuTheoDichVu=chiTiet!=null&&chiTiet.thuTheoDichVu();
                if(!thuTheoDichVu)chan.add(chot);
                if(!thuTheoDichVu&&tacGia&&conBuoi&&k.isTinhTheoDonVi()&&k.getLucChotGia()!=null&&dangXem==k.getCacDot().getLast()
                        &&dangXem.getCacBuoi().size()>1){
                    var cuoi=dangXem.getCacBuoi().getLast();
                    if(cuoi.maPhieuKham()==null&&cuoi.maLH()==null)
                        chan.add(nut("Tách buổi theo dõi",false,()->tachTheoDoi(k,cuoi)));
                }
            } else if(dang && tacGia && !k.getCacDot().isEmpty() && k.getCacDot().stream().allMatch(
                    d->d.getTrangThai()==TrangThaiDot.HOAN_THANH||d.getTrangThai()==TrangThaiDot.BO_QUA)) {
                chan.add(nut("Hoàn thành phác đồ",true,()->{
                    TacVuGUI.chay(this,bao,()->{bus.hoanThanh(maPhieu,k.getMaKHDT());return k.getMaKHDT();},this::tai);
                }));
            }
            if(tacGia&&dang&&k.getLucChotGia()!=null)
                chan.add(nut("Chỉnh sửa phác đồ",false,()->moBaoGia(k,false)));
        }
        revalidate();repaint();
    }

    private void tachTheoDoi(KeHoachDieuTri k,BuoiDieuTri b){
        var ds=danhMuc.stream().filter(KeHoachDieuTriBUS::laDichVuTheoDoi).toArray(DichVu[]::new);
        if(ds.length==0){bao.setText("Chưa có dịch vụ theo dõi 0 đ do Quản lý cấu hình.");return;}
        var chon=new JComboBox<>(ds);
        var form=GiaoDienChung.doc();
        GiaoDienChung.them(form,nhan("Buổi chuyển: "+b.ten()+"\nTổng giá đã xác nhận giữ nguyên. Khoản điều trị đến hạn khi hoàn thành đợt chính."));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Dịch vụ theo dõi đã bao gồm",chon));
        GiaoDienChung.them(form,nhan("Trao đổi lại với bệnh nhân về thời điểm thu trước khi xác nhận điều chỉnh."));
        if(JOptionPane.showOptionDialog(this,form,"Tách buổi theo dõi",JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,
                null,new String[]{"Xác nhận tách buổi","Hủy"},"Hủy")!=0)return;
        var dv=(DichVu)chon.getSelectedItem();
        TacVuGUI.chay(this,bao,()->bus.tachBuoiTheoDoi(maPhieu,k.getMaKHDT(),k.getCapNhat(),b.maBuoi(),dv.getMaDV()),
                moi->{chotDot=false;danhDau.accept(false);tai(moi.getMaKHDT());});
    }

    private void xacNhan(KeHoachDieuTri k){
        var them=k.getCacDot().stream().filter(DotDieuTri::isChoXacNhanPhatSinh).findFirst().orElse(null);
        if(them!=null&&!xacNhanDieuChinh(this,k,them.getChiPhiDuKien()))return;
        TacVuGUI.chay(this,bao,()->bus.xacNhanDaLuu(maPhieu,k.getMaKHDT(),k.getCapNhat()),moi->tai(moi.getMaKHDT()));
    }

    static boolean xacNhanDieuChinh(Component chu,KeHoachDieuTri k,java.math.BigDecimal them){
        if(them==null||k==null||k.getChiPhiDuKien()==null)
            throw new IllegalArgumentException("Cần xác định đủ chi phí trước khi xác nhận bổ sung.");
        var luoi=GiaoDienChung.luoiThongTin(150);
        GiaoDienChung.dongThongTin(luoi,"Giá đã xác nhận",tien(k.getChiPhiDuKien()));
        GiaoDienChung.dongThongTin(luoi,"Chi phí bổ sung",tien(them));
        GiaoDienChung.dongThongTin(luoi,"Tổng sau điều chỉnh",tien(k.getChiPhiDuKien().add(them)));
        Object[] noiDung={luoi,"Xác nhận điều chỉnh sau khi đã trao đổi với bệnh nhân."};
        String[] nut={"Hủy","Xác nhận điều chỉnh"};
        return JOptionPane.showOptionDialog(chu,noiDung,"Điều chỉnh chi phí phác đồ",JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,null,nut,nut[0])==1;
    }

    static String trangThai(KeHoachDieuTri k){
        if(k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&k.getLucChotGia()!=null&&k.getCacDot().stream()
                .noneMatch(d->d.getTrangThai()==TrangThaiDot.DANG_THUC_HIEN||d.getTrangThai()==TrangThaiDot.HOAN_THANH))
            return "Đã xác nhận · Chờ bắt đầu";
        return k.getTrangThai().toString();
    }

    private static String ngay(java.time.LocalDate n){return n==null?"Chưa xác định":NGAY.format(n);}

    private void gan(KeHoachDieuTri k,DotDieuTri d,BuoiDieuTri b){
        String lyDo=lyDoThucHienSom(this,b);
        if(lyDo==null)return;
        if(b!=null&&b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich())&&lyDo.isBlank())return;
        TacVuGUI.chay(this,bao,()->kham.tiepTucPhacDo(maPhieu,d.getMaDot(),b==null?null:b.maBuoi(),
                lyDo.isEmpty()?null:b.maLH(),lyDo,false),moi->{
            dot=moi;chotDot=false;ganDot.accept(moi);tai(k.getMaKHDT());
        });
    }

    static String lyDoThucHienSom(Component chu,BuoiDieuTri b){
        if(b==null||b.maLH()==null||"DA_HUY".equals(b.trangThaiLich()))return "";
        String ghi=JOptionPane.showInputDialog(chu,"Buổi đã có lịch "+b.maLH()+" · "+ngay(b.ngayHen())
                +" · "+b.gioHen()+"\nLịch sẽ được hủy khi liên kết thành công. Nhập lý do thực hiện sớm.",
                "Xác nhận thực hiện sớm",JOptionPane.QUESTION_MESSAGE);
        return ghi==null?null:ghi.strip();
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
        for (var d:ds) {
            var so=chiTiet==null||chiTiet.thuTheoDichVu()?null:chiTiet.cacDot().stream()
                    .filter(x->x.maDot().equals(d.getMaDot())).findFirst().orElse(null);
            long daXong=d.getCacBuoi().stream().filter(b->"DA_KHAM".equals(b.trangThaiKham())).count();
            boolean dangMo=d==xem&&!thuGonDot;
            var nut=PhongCachLichHen.nut("Đợt "+d.getThuTu()+" · "+d.getTen()+" · "+daXong+"/"+d.getCacBuoi().size()+" buổi"
                    +(so==null?"":" · "+tien(so.soTien())+" · "+so.trangThai()),false);
            nut.setIcon(BaoGiaPhacDoPanel.chevron(dangMo));
            nut.getAccessibleContext().setAccessibleDescription(dangMo?"Đang mở":"Đã thu gọn");
            nut.setHorizontalAlignment(SwingConstants.LEFT);
            nut.addActionListener(e->{thuGonDot=dangMo;maDotDangXem=d.getMaDot();dien();});
            GiaoDienChung.them(cacDot,nut);
            if(dangMo)GiaoDienChung.them(cacDot,theDot(d));
        }
        return xem;
    }

    private JPanel theDot(DotDieuTri d) {
        var b=PhongCachLichHen.card();
        JPanel noi=GiaoDienChung.doc();
        GiaoDienChung.them(noi,GiaoDienChung.chu(d.getTen(),15,true));
        GiaoDienChung.them(noi,GiaoDienChung.nhanTrangThai(d.isChoXacNhanPhatSinh()?"Chờ xác nhận":d.getTrangThai()));
        var thongTin=GiaoDienChung.luoiThongTin(126);
        if(d.getNoiDung()!=null&&!d.getNoiDung().isBlank())GiaoDienChung.dongThongTin(thongTin,"Nội dung",d.getNoiDung());
        var dv=d.getDichVuDuKien().stream().map(ma->danhMuc.stream().filter(x->x.getMaDV().equals(ma))
                .map(DichVu::getTenDV).findFirst().orElse(ma)).toList();
        GiaoDienChung.dongThongTin(thongTin,"Dịch vụ dự kiến",String.join(", ",dv));
        GiaoDienChung.dongThongTin(thongTin,"Thời lượng",d.getThoiLuong()+" phút/buổi · "+d.getSoBuoiDuKien()+" buổi");
        if(d.getBaoGia().isEmpty()){
            GiaoDienChung.dongThongTin(thongTin,"Răng / phạm vi",d.getPhamViDieuTri());
            if(d.getTuNgay()!=null)GiaoDienChung.dongThongTin(thongTin,"Dự kiến",ngay(d.getTuNgay())
                    +(d.getDenNgay()==null||Objects.equals(d.getTuNgay(),d.getDenNgay())?"":" – "+ngay(d.getDenNgay())));
        }else if(chiTiet!=null&&chiTiet.thuTheoDichVu()&&!d.isChoXacNhanPhatSinh()){
            for(var dong:chiTiet.cacDot())if(d.getMaDot().equals(dong.maDot()))
                GiaoDienChung.dongThongTin(thongTin,"Dịch vụ",dong.ten()+" · "+tien(dong.soTien())
                        +"\n"+dong.tienDo()+" · "+dong.trangThai());
        }else for(var row:d.getBaoGia())GiaoDienChung.dongThongTin(thongTin,"Báo giá",
                row.ten()+" · "+Objects.toString(row.hienThiPhamVi(),row.soLuong()+" "+row.donVi())+" · "+tien(row.thanhTien()));
        GiaoDienChung.dongThongTin(thongTin,"Lịch hẹn",d.getLichHenHienThi());
        GiaoDienChung.dongThongTin(thongTin,"Phiếu khám",d.getCacPhieu().isEmpty()?d.getMaPhieuKhamThucHien():String.join(", ",d.getCacPhieu()));
        if(chiTiet!=null&&!chiTiet.thuTheoDichVu()) chiTiet.cacDot().stream().filter(p->p.maDot().equals(d.getMaDot())).findFirst().ifPresent(
                p->GiaoDienChung.dongThongTin(thongTin,"Khoản thu",tien(p.soTien())+" · "+p.trangThai()));
        if(d.getGhiChu()!=null&&!d.getGhiChu().isBlank())GiaoDienChung.dongThongTin(thongTin,"Ghi chú",d.getGhiChu());
        GiaoDienChung.them(noi,thongTin);
        if(!d.getCacBuoi().isEmpty()){
            long xong=d.getCacBuoi().stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
            GiaoDienChung.them(noi,GiaoDienChung.chu(xong+"/"+d.getCacBuoi().size()+" buổi hoàn thành",14,true));
            for(var buoi:d.getCacBuoi()){
                GiaoDienChung.them(noi,GiaoDienChung.chu(buoi.thuTu()+". "+buoi.ten()+" · "+buoi.tenLoai(),13,true));
                var chiTietBuoi=GiaoDienChung.luoiThongTin(126);
                GiaoDienChung.dongThongTin(chiTietBuoi,"Thời lượng",buoi.thoiLuong()+" phút");
                GiaoDienChung.dongThongTin(chiTietBuoi,"Trạng thái buổi",buoi.tenTrangThaiKham());
                GiaoDienChung.dongThongTin(chiTietBuoi,"Lịch hẹn",buoi.tenTrangThaiLich()
                        +(buoi.ngayHen()==null?"":" · "+ngay(buoi.ngayHen())+" "+buoi.gioHen()));
                if(buoi.tuNgay()!=null)GiaoDienChung.dongThongTin(chiTietBuoi,"Ngày dự kiến",ngay(buoi.tuNgay()));
                if(buoi.maPhieuKham()!=null)GiaoDienChung.dongThongTin(chiTietBuoi,"Phiếu khám",buoi.maPhieuKham());
                if(buoi.noiDung()!=null&&!buoi.noiDung().isBlank())GiaoDienChung.dongThongTin(chiTietBuoi,"Nội dung",buoi.noiDung());
                if(buoi.ghiChu()!=null&&!buoi.ghiChu().isBlank())GiaoDienChung.dongThongTin(chiTietBuoi,"Ghi chú",buoi.ghiChu());
                if(buoi.theoDoi()!=null){
                    var td=buoi.theoDoi();
                    GiaoDienChung.dongThongTin(chiTietBuoi,"Theo dõi",td.noiDung()+" "+String.join(", ",
                            td.thamChieu().stream().map(BuoiDieuTri.ThamChieu::hienThi).toList()));
                    if(td.ketQua()!=null)GiaoDienChung.dongThongTin(chiTietBuoi,"Kết quả theo dõi",
                            (td.ketQua().daKiemTra()?"Đã kiểm tra":"Chưa kiểm tra")+" · "+Objects.toString(td.ketQua().ghiNhan(),""));
                }
                GiaoDienChung.them(noi,chiTietBuoi);
                var thaoTac=new ArrayList<JButton>();
                var k=(KeHoachDieuTri)danhSach.getSelectedItem();
                if(k!=null&&nhaSi.equals(k.getMaNhaSiLap())&&k.getLucChotGia()!=null
                        &&k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&!d.isChoXacNhanPhatSinh()
                        &&d.getTrangThai()!=TrangThaiDot.HOAN_THANH&&d.getTrangThai()!=TrangThaiDot.BO_QUA
                        &&buoi.maPhieuKham()==null){
                    boolean coLich=buoi.maLH()!=null&&!"DA_HUY".equals(buoi.trangThaiLich());
                    thaoTac.add(nut(coLich?"Yêu cầu đổi lịch":buoi.tuNgay()==null?"Bổ sung lịch dự kiến":"Sửa ngày dự kiến",
                            false,()->suaNgay(k,buoi,coLich)));
                }
                if(buoi.maPhieuKham()!=null)thaoTac.add(nut("Xem phiếu khám",false,()->xemPhieuBuoi(buoi)));
                else if(buoi.maLH()!=null&&buoi.ngayHen()!=null)thaoTac.add(nut("Xem lịch hẹn",false,()->xemLichBuoi(buoi)));
                if(!thaoTac.isEmpty())GiaoDienChung.them(noi,GiaoDienChung.hang(thaoTac.toArray(JButton[]::new)));
            }
        }
        boolean dangChon=dot!=null&&dot.maDot().equals(d.getMaDot());
        if(dangChon) GiaoDienChung.them(noi,nhan(chotDot?"Lượt này sẽ chốt đợt khi hoàn tất":"Đợt của lượt đang xem"));
        b.add(noi);return b;
    }

    private void xemLichBuoi(BuoiDieuTri b){
        var luoi=GiaoDienChung.luoiThongTin(112);
        GiaoDienChung.dongThongTin(luoi,"Mã lịch hẹn",b.maLH());
        GiaoDienChung.dongThongTin(luoi,"Ngày giờ",ngay(b.ngayHen())+" · "+b.gioHen());
        GiaoDienChung.dongThongTin(luoi,"Trạng thái",b.tenTrangThaiLich());
        JOptionPane.showMessageDialog(this,luoi,b.ten(),JOptionPane.PLAIN_MESSAGE);
    }

    private void xemPhieuBuoi(BuoiDieuTri b){
        TacVuGUI.chay(this,bao,()->{
            if(maPhieu.equals(b.maPhieuKham()))return kham.layPhieu(maPhieu);
            return kham.layLichSu(maPhieu,java.time.LocalDate.of(1900,1,1),ThoiGian.homNay()).stream()
                    .filter(p->b.maPhieuKham().equals(p.getMaPhieuKham())).findFirst()
                    .orElseThrow(()->new IllegalArgumentException("Phiếu này chưa có trong lịch sử khám của bệnh nhân."));
        },p->{
            var luoi=GiaoDienChung.luoiThongTin(116);
            GiaoDienChung.dongThongTin(luoi,"Mã phiếu khám",p.getMaPhieuKham());
            GiaoDienChung.dongThongTin(luoi,"Ngày khám",ngay(p.getNgayKham()));
            GiaoDienChung.dongThongTin(luoi,"Trạng thái",p.getTrangThaiKham().toString());
            GiaoDienChung.dongThongTin(luoi,"Chẩn đoán",p.getChanDoan());
            GiaoDienChung.dongThongTin(luoi,"Dịch vụ",String.join(", ",p.getDanhSachDichVu().stream()
                    .filter(d->!d.dangChoPhacDo()).map(d->d.getDichVu().getTenDV()).distinct().toList()));
            var cuon=new JScrollPane(luoi);
            cuon.setPreferredSize(new Dimension(540,180));
            cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            JOptionPane.showMessageDialog(this,cuon,"Phiếu khám của buổi",JOptionPane.PLAIN_MESSAGE);
        });
    }

    private void suaNgay(KeHoachDieuTri k,BuoiDieuTri b,boolean coLich){
        var form=GiaoDienChung.doc();
        var ngayMoi=new BoChonNgay(b.tuNgay());
        ngayMoi.setChanNgayQuaKhu(true);
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Ngày dự kiến *",ngayMoi));
        if(coLich)GiaoDienChung.them(form,nhan("Giờ hẹn đang có được giữ đến khi lễ tân lưu lịch thay thế."));
        if(JOptionPane.showConfirmDialog(this,form,b.ten(),JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)
                !=JOptionPane.OK_OPTION)return;
        TacVuGUI.chay(this,bao,()->{
            bus.luuNgayDuKien(maPhieu,k.getMaKHDT(),b.maBuoi(),ngayMoi.getNgay());
            return k.getMaKHDT();
        },this::tai);
    }

    void taoPhacDo(KeHoachDieuTri cu) {
        moBaoGia(cu,false);
    }

    private void moBaoGia(KeHoachDieuTri cu,boolean phatSinh) {
        boolean suaXacNhan=cu!=null&&!phatSinh&&cu.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&cu.getLucChotGia()!=null;
        record DuLieu(List<DichVu> danhMuc,List<ChiTietPhieuKham> giaNguon){}
        TacVuGUI.chay(this,bao,()->new DuLieu(kham.layDichVuDangApDung(),cu==null||phatSinh||suaXacNhan?List.of():bus.layDichVuDaChuyen(maPhieu,cu.getMaKHDT())),ds->{
            var p=new BaoGiaPhacDoPanel(cu,ds.danhMuc(),rang,tenNhaSi,phatSinh,phieu.getBenhNhan().getHoTen(),
                    maPhieu,phieu.getNgayKham(),chanDoanHienTai);
            p.napGiaNguon(ds.giaNguon());
            moFormBaoGia(SwingUtilities.getWindowAncestor(this),p,
                    suaXacNhan?"Chỉnh sửa phác đồ":phatSinh?"Bổ sung phạm vi điều trị":cu==null?"Tạo phác đồ":"Sửa bản nháp phác đồ",
                    (input,gui)->suaXacNhan?bus.chinhSuaDaXacNhan(maPhieu,input):bus.luuBaoGia(maPhieu,input,gui,phatSinh),
                    moi->tai(moi.getMaKHDT()));
        });
    }

    @FunctionalInterface interface GhiBaoGia {
        KeHoachDieuTri luu(KeHoachDieuTri input,boolean gui)throws java.sql.SQLException,java.io.IOException;
    }

    static void moFormBaoGia(Window owner,BaoGiaPhacDoPanel p,String title,GhiBaoGia ghi,
                            java.util.function.Consumer<KeHoachDieuTri> xong){
        var d=new JDialog(owner,title,Dialog.ModalityType.DOCUMENT_MODAL);
        d.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        d.addWindowListener(new java.awt.event.WindowAdapter(){
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                if(p.coTheDong())d.dispose();
            }
        });
        d.add(p);
        Rectangle vung=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        d.setSize(Math.min(1120,vung.width-40),Math.min(710,vung.height-40));
        d.setLocationRelativeTo(owner);
        p.khiLuu(gui->{
            try {
                var input=p.docForm();
                if(gui&&!p.xacNhanBoSung(input))return;
                TacVuGUI.chay(p,p.thongBao(),()->ghi.luu(input,gui),moi->{
                    d.dispose();xong.accept(moi);
                });
            } catch(IllegalArgumentException loi) {p.thongBao().setText(loi.getMessage());}
        },()->{if(p.coTheDong())d.dispose();});
        d.setVisible(true);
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
