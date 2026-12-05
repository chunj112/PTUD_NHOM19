package iuh.se.nhom19.gui.nhasi.phacdo;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import iuh.se.nhom19.dao.phacdo.DotDieuTriDAO;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DonViDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.entity.phacdo.SoDuKeHoach;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.phacdo.KeHoachDieuTriBUS;
import iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS;
import iuh.se.nhom19.entity.enums.TrangThaiDot;
import iuh.se.nhom19.entity.enums.TrangThaiKeHoach;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.BoChonPhamViRang;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.nhasi.hosobenhan.HoSoBenhAnPanel;
import iuh.se.nhom19.gui.support.help.TroGiupGUI;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public final class PhacDoPanel extends JPanel {
    private final String maPhieu, nhaSi, tenNhaSi;
    private PhieuKham phieu;
    private String chanDoanHienTai;
    private static final java.time.format.DateTimeFormatter NGAY=java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final KeHoachDieuTriBUS bus;
    private final KhamBenhBUS kham;
    private final TaiChinhKeHoachBUS taiChinh;
    private boolean suaDuoc;
    private final List<DichVu> danhMuc;
    private List<TinhTrangRang> rang;
    private final Consumer<List<KeHoachDieuTri>> khiTai;
    private final Consumer<DotDieuTriDAO.LienKet> ganDot;
    private final Consumer<Boolean> danhDau;
    private DotDieuTriDAO.LienKet dot;
    private boolean chotDot;
    private List<KeHoachDieuTri> danhSach=List.of();
    private Map<String,SoDuKeHoach> soDu=Map.of();
    private KeHoachDieuTri dangXem;
    private String maDotDangXem;
    private final JComboBox<String> locTrangThai=new JComboBox<>(new String[]{"Tất cả trạng thái","Nháp",
            "Chờ xác nhận chi phí","Chưa bắt đầu","Đang điều trị","Tạm dừng","Hoàn thành","Đã hủy"});
    private final CardLayout dieuHuong=new CardLayout();
    private final JPanel manHinh=new JPanel(dieuHuong);
    private final JPanel danhSachCard=GiaoDienChung.doc(), trangChiTiet=new JPanel(new BorderLayout(0,8));
    private final JPanel trangWizard=new JPanel(new BorderLayout());
    private final JButton taoMoi=nut("+ Tạo phác đồ mới",true,()->taoPhacDo(null));
    private final JScrollPane cuonDanhSach=cuon(danhSachCard);
    private final JLabel bao=GiaoDienChung.chu(" ",12,false);
    private final JLabel soPhacDo=GiaoDienChung.chu(" ",12,false);
    private JScrollPane cuonCacDot,cuonChiTietDot;
    private final JPanel dauChiTiet=GiaoDienChung.doc();
    private final JPanel noiDot=new JPanel(new BorderLayout(0,7));
    private String maChiTietDaVe;
    private final Set<String> cacDotMoDichVu=new HashSet<>();
    private final Map<ViTriBuoi,Boolean> buoiMo=new HashMap<>();
    private final Map<String,Integer> cuonTheoDot=new HashMap<>();
    private record ViTriBuoi(String maPhacDo,String maDot,String maBuoi,int thuTu) {}
    private final Set<String> cacPhacDoMoThongTin=new HashSet<>();
    private final JPanel dauCuon=new JPanel(new BorderLayout(0,7));
    private TaiChinhKeHoachBUS.ChiTietGoi chiTiet;
    private BaoGiaPhacDoPanel wizard;
    private Consumer<String> xemLichSu;
    private Runnable khiThayDoi;
    private String maBuoiDangXem;
    private record DuLieu(List<KeHoachDieuTri> phacDo,DotDieuTriDAO.LienKet dot,List<SoDuKeHoach> soDu) {}

    PhacDoPanel(PhienDangNhap phien,PhieuKham phieu,String chanDoanHienTai,boolean suaDuoc,List<DichVu> danhMuc,
            List<TinhTrangRang> rang,DotDieuTriDAO.LienKet dot,boolean chotDot,
            Consumer<DotDieuTriDAO.LienKet> ganDot,Consumer<Boolean> danhDau,
            Consumer<List<KeHoachDieuTri>> khiTai) {
        this(phien,phieu,chanDoanHienTai,suaDuoc,danhMuc,rang,dot,chotDot,ganDot,danhDau,khiTai,
                new KeHoachDieuTriBUS(phien),new KhamBenhBUS(phien),new TaiChinhKeHoachBUS(phien));
    }

    PhacDoPanel(PhienDangNhap phien,PhieuKham phieu,String chanDoanHienTai,boolean suaDuoc,List<DichVu> danhMuc,
            List<TinhTrangRang> rang,DotDieuTriDAO.LienKet dot,boolean chotDot,
            Consumer<DotDieuTriDAO.LienKet> ganDot,Consumer<Boolean> danhDau,Consumer<List<KeHoachDieuTri>> khiTai,
            KeHoachDieuTriBUS bus,KhamBenhBUS kham,TaiChinhKeHoachBUS taiChinh) {
        this(phien,phieu,chanDoanHienTai,suaDuoc,danhMuc,rang,dot,chotDot,ganDot,danhDau,khiTai,bus,kham,taiChinh,false);
    }

    public PhacDoPanel(PhienDangNhap phien,PhieuKham phieu,String chanDoanHienTai,boolean suaDuoc,List<DichVu> danhMuc,
            List<TinhTrangRang> rang,DotDieuTriDAO.LienKet dot,boolean chotDot,
            Consumer<DotDieuTriDAO.LienKet> ganDot,Consumer<Boolean> danhDau,Consumer<List<KeHoachDieuTri>> khiTai,
            KeHoachDieuTriBUS bus,KhamBenhBUS kham,TaiChinhKeHoachBUS taiChinh,boolean trongTab) {
        this.phieu=phieu;this.chanDoanHienTai=chanDoanHienTai;
        this.maPhieu=phieu.getMaPhieuKham();this.suaDuoc=suaDuoc;this.danhMuc=danhMuc;this.dot=dot;this.chotDot=chotDot;
        this.ganDot=ganDot;this.danhDau=danhDau;
        this.rang=rang;this.khiTai=khiTai;
        var nhanVien=phien==null?phieu.getNhaSi():phien.getTaiKhoan().getNhanVien();
        nhaSi=nhanVien.getMaNV();tenNhaSi=nhanVien.getHoTen();
        this.bus=bus;this.kham=kham;this.taiChinh=taiChinh;
        setLayout(new BorderLayout(0,8));
        setBackground(PhongCachLamSang.NEN);
        var trangDanhSach=new JPanel(new BorderLayout(0,8));
        trangDanhSach.setOpaque(false);trangChiTiet.setOpaque(false);
        var dau=GiaoDienChung.doc();
        taoMoi.setVisible(suaDuoc);
        locTrangThai.getAccessibleContext().setAccessibleName("Trạng thái phác đồ");
        locTrangThai.setPreferredSize(new Dimension(167,34));
        var locVaTao=new JPanel(new FlowLayout(FlowLayout.RIGHT,7,0));locVaTao.setOpaque(false);
        locVaTao.add(locTrangThai);locVaTao.add(taoMoi);
        var tieuDe=GiaoDienChung.doc();tieuDe.add(GiaoDienChung.chu("Phác đồ điều trị",22,true));
        soPhacDo.setForeground(PhongCachLamSang.PHU);tieuDe.add(soPhacDo);
        PhongCachLamSang.themSat(dau,haiDau(tieuDe,locVaTao));
        trangDanhSach.add(dau,BorderLayout.NORTH);
        trangDanhSach.add(cuonDanhSach);
        manHinh.setOpaque(false);
        manHinh.add(trangDanhSach,"DS");manHinh.add(trangChiTiet,"CT");
        if(trongTab)manHinh.add(trangWizard,"WIZARD");
        add(manHinh);add(bao,BorderLayout.SOUTH);
        bao.setVisible(false);bao.addPropertyChangeListener("text",e->bao.setVisible(!bao.getText().isBlank()));
        locTrangThai.addActionListener(e->dienDanhSach());
        if(!trongTab)SwingUtilities.invokeLater(()->tai(null));
    }

    public void ganDieuHuong(Consumer<String> xemPhieu,Runnable khiThayDoi){
        xemLichSu=xemPhieu;this.khiThayDoi=khiThayDoi;
    }

    public void napTuPhienKham(List<KeHoachDieuTri> ds,Map<String,SoDuKeHoach> so,DotDieuTriDAO.LienKet dot,
                        boolean chot,PhieuKham p,boolean sua,String chanDoan,List<TinhTrangRang> rangDaLuu){
        danhSach=ds;soDu=new LinkedHashMap<>(so);this.dot=dot;chotDot=chot;phieu=p;
        suaDuoc=sua;chanDoanHienTai=chanDoan;rang=rangDaLuu;taoMoi.setVisible(sua);
        dienDanhSach();
        if(wizard==null&&dangXem!=null)danhSach.stream().filter(k->k.getMaKHDT().equals(dangXem.getMaKHDT()))
                .findFirst().ifPresent(k->{dangXem=k;dienChiTiet(k);});
    }

    public boolean coBanNhap(){return wizard!=null&&wizard.coBanNhap();}
    public boolean dangGhi(){return Boolean.TRUE.equals(getClientProperty("dangGhi"))
            ||wizard!=null&&Boolean.TRUE.equals(wizard.getClientProperty("dangGhi"));}
    public boolean coTheMoWizard(){return wizard==null;}

    public boolean xemLienKet(HoSoBenhAnPanel.LienKetPhacDo ma){
        var k=danhSach.stream().filter(x->ma.maPhacDo().equals(x.getMaKHDT())).findFirst().orElse(null);
        if(k==null||dangGhi())return false;
        if(wizard!=null&&!wizard.coTheDong())return false;
        if(wizard!=null)dongWizard();
        dangXem=k;
        maDotDangXem=ma.maDot();maBuoiDangXem=ma.maBuoi();
        moChiTiet(k);
        return true;
    }

    private void tai(String id){
        TacVuGUI.chay(this,bao,()->new DuLieu(bus.lay(maPhieu),kham.dotCuaLuot(maPhieu),kham.laySoDuPhacDo(maPhieu)),duLieu->{
            if(!Objects.equals(dot,duLieu.dot())){
                dot=duLieu.dot();chotDot=false;ganDot.accept(dot);
            }
            danhSach=duLieu.phacDo();
            soDu=new LinkedHashMap<>();
            duLieu.soDu().forEach(so->soDu.put(so.maKHDT(),so));
            khiTai.accept(danhSach);
            dienDanhSach();
            if(dangXem!=null&&id!=null){
                var moi=danhSach.stream().filter(k->id.equals(k.getMaKHDT())).findFirst().orElse(null);
                if(moi!=null)moChiTiet(moi);
            }
            if(id!=null&&khiThayDoi!=null)khiThayDoi.run();
        });
    }

    private void dienDanhSach(){
        int viTri=cuonDanhSach.getVerticalScrollBar().getValue();
        danhSachCard.removeAll();
        long dang=danhSach.stream().filter(k->k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN
                &&!"Đã xác nhận · Chờ bắt đầu".equals(trangThai(k))).count();
        long tam=danhSach.stream().filter(k->k.getTrangThai()==TrangThaiKeHoach.TAM_DUNG).count();
        soPhacDo.setText(danhSach.size()+" phác đồ"+(dang>0?" · "+dang+" đang điều trị":"")+(tam>0?" · "+tam+" tạm dừng":""));
        for(var k:danhSach){
            if(!hopTrangThai(k))continue;
            var chuyenMon=GiaoDienChung.doc();
            GiaoDienChung.them(chuyenMon,PhongCachLamSang.vanBan(k.getTen(),17,true));
            GiaoDienChung.them(chuyenMon,PhongCachLamSang.trangThai(trangThai(k)));
            var so=soDu.get(k.getMaKHDT());
            var nut=new ArrayList<JButton>();
            nut.add(nut("Xem chi tiết",true,()->{maDotDangXem=null;maBuoiDangXem=null;maChiTietDaVe=null;moChiTiet(k);}));
            boolean tacGia=suaDuoc&&nhaSi.equals(k.getMaNhaSiLap());
            var tt=k.getTrangThai();
            if(tacGia&&tt==TrangThaiKeHoach.DANG_THUC_HIEN&&cacBuoi(k).stream()
                    .noneMatch(b->Set.of("CHO_KHAM","DANG_KHAM").contains(Objects.toString(b.trangThaiKham(),""))))
                nut.add(nut("Tạm dừng",false,()->doiTrangThai(k,TrangThaiKeHoach.TAM_DUNG)));
            if(tacGia&&tt==TrangThaiKeHoach.TAM_DUNG)
                nut.add(nut("Khôi phục",false,()->doiTrangThai(k,TrangThaiKeHoach.DANG_THUC_HIEN)));
            if(tacGia&&laBanNhap(k)){
                var huy=nut("Hủy phác đồ",false,()->doiTrangThai(k,TrangThaiKeHoach.DA_HUY));
                GiaoDienChung.nutNguyHiem(huy);nut.add(huy);
            }
            var thaoTac=GiaoDienChung.doc();
            for(var n:nut){
                n.setPreferredSize(new Dimension(n.getPreferredSize().width,34));
                n.setMaximumSize(new Dimension(Integer.MAX_VALUE,34));
                GiaoDienChung.them(thaoTac,n);
            }
            var card=PhongCachLamSang.the(12);
            var noi=GiaoDienChung.doc();
            PhongCachLamSang.themSat(noi,haiCotTienDo(chuyenMon,luoiChiPhi(k,so,null)));
            var buoi=cacBuoi(k);
            int tram=tyLeBuoi(buoi);
            var tienDoKham=nhan(buoi.isEmpty()?moTaTienDoTrong(k.getCacDot()):tienDoBuoi(buoi,tram));
            var tienDoThu=nhan(coTienDoThu(so)?"Tiến độ thanh toán · "+so.phanTramDaThu()+"%":" ");
            PhongCachLamSang.themSat(noi,haiCotTienDo(tienDoKham,tienDoThu));
            PhongCachLamSang.themSat(noi,haiCotTienDo(thanhNho(tram,false),
                    thanhNho(coTienDoThu(so)?so.phanTramDaThu():-1,true)));
            if(so!=null&&so.thuTheoHoaDonTong())
                PhongCachLamSang.themSat(noi,haiCotTienDo(Box.createVerticalStrut(24),nhanHoaDon(so)));
            card.add(PhongCachLamSang.cot(new Component[]{noi,thaoTac},new double[]{.84,.16},12,false));
            GiaoDienChung.them(danhSachCard,card);
        }
        if(danhSachCard.getComponentCount()==0)GiaoDienChung.them(danhSachCard,nhan(
                danhSach.isEmpty()?"Bệnh nhân chưa có phác đồ.":"Không có phác đồ phù hợp."));
        danhSachCard.revalidate();danhSachCard.repaint();
        SwingUtilities.invokeLater(()->cuonDanhSach.getVerticalScrollBar().setValue(viTri));
    }

    private boolean hopTrangThai(KeHoachDieuTri k){
        return switch(locTrangThai.getSelectedIndex()){
            case 1 -> k.getTrangThai()==TrangThaiKeHoach.NHAP;
            case 2 -> k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI;
            case 3 -> k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&"Đã xác nhận · Chờ bắt đầu".equals(trangThai(k));
            case 4 -> k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&!"Đã xác nhận · Chờ bắt đầu".equals(trangThai(k));
            case 5 -> k.getTrangThai()==TrangThaiKeHoach.TAM_DUNG;
            case 6 -> k.getTrangThai()==TrangThaiKeHoach.HOAN_THANH;
            case 7 -> k.getTrangThai()==TrangThaiKeHoach.DA_HUY;
            default -> true;
        };
    }

    private static boolean laBanNhap(KeHoachDieuTri k){
        return k.getTrangThai()==TrangThaiKeHoach.NHAP||k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI;
    }

    private void moChiTiet(KeHoachDieuTri k){
        if(dangXem!=null&&!Objects.equals(dangXem.getMaKHDT(),k.getMaKHDT())){
            maDotDangXem=null;maBuoiDangXem=null;
        }
        dangXem=k;chiTiet=null;
        dienChiTiet(k);
        dieuHuong.show(manHinh,"CT");
        TacVuGUI.chay(this,bao,()->taiChinh.chiTietTheoPhieu(maPhieu,k.getMaKHDT()),c->{
            if(dangXem!=null&&k.getMaKHDT().equals(dangXem.getMaKHDT())){
                chiTiet=c;dienChiTiet(dangXem);
            }
        });
    }

    private void dienChiTiet(KeHoachDieuTri k){
        boolean cungPhacDo=Objects.equals(maChiTietDaVe,k.getMaKHDT());
        int viTriDot=cungPhacDo&&cuonCacDot!=null?cuonCacDot.getVerticalScrollBar().getValue():0;
        int viTriChiTiet=cungPhacDo&&cuonChiTietDot!=null?cuonChiTietDot.getVerticalScrollBar().getValue():0;
        if(cungPhacDo&&maDotDangXem!=null&&cuonChiTietDot!=null)cuonTheoDot.putIfAbsent(maDotDangXem,viTriChiTiet);
        maChiTietDaVe=k.getMaKHDT();
        trangChiTiet.removeAll();
        var dau=dauChiTiet;dau.removeAll();
        var ten=PhongCachLamSang.vanBan(k.getTen(),19,true);
        var hanhDong=new ArrayList<JButton>();
        boolean tacGia=suaDuoc&&nhaSi.equals(k.getMaNhaSiLap());
        boolean dang=k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN;
        if(tacGia&&k.getTrangThai()==TrangThaiKeHoach.NHAP||coTheChinhSuaPhacDoDaChot(k))
            hanhDong.add(nut("Chỉnh sửa phác đồ",true,()->taoPhacDo(k)));
        if(tacGia&&!k.isChoDuyetNgoaiLe()&&(laBanNhap(k)
                ||dang&&k.getCacDot().stream().anyMatch(DotDieuTri::isChoXacNhanPhatSinh)))
            hanhDong.add(nut(dang?"Xác nhận phát sinh":"Xác nhận phác đồ",true,()->xacNhan(k)));
        if(tacGia&&dang&&!k.getCacDot().isEmpty()&&k.getCacDot().stream().allMatch(
                d->d.getTrangThai()==TrangThaiDot.HOAN_THANH||d.getTrangThai()==TrangThaiDot.BO_QUA))
            hanhDong.add(nut("Hoàn thành phác đồ",true,()->TacVuGUI.chay(this,bao,
                    ()->{bus.hoanThanh(maPhieu,k.getMaKHDT());return k.getMaKHDT();},this::tai)));
        var quayLai=nutQuayLai("Quay lại danh sách phác đồ",()->{
            dangXem=null;maDotDangXem=null;maBuoiDangXem=null;
            dieuHuong.show(manHinh,"DS");
        });
        var tieuDe=new JPanel(new BorderLayout(8,0));tieuDe.setOpaque(false);
        tieuDe.add(quayLai,BorderLayout.WEST);
        var tenVaTrangThai=GiaoDienChung.doc();
        PhongCachLamSang.themSat(tenVaTrangThai,PhongCachLamSang.tieuDeNho(ten,PhongCachLamSang.trangThai(trangThai(k))));
        tieuDe.add(tenVaTrangThai);
        var thongTin=PhongCachLichHen.nutGon("Thông tin phác đồ",false);
        thongTin.setIcon(BieuTuongMenu.GIOI_THIEU);
        hanhDong.addFirst(thongTin);
        var so=chiTiet==null?soDu.get(k.getMaKHDT()):chiTiet.tong();
        var denHan=chiTiet==null||chiTiet.thuTheoHoaDonTong()?null:chiTiet.denHan();
        var tongQuan=GiaoDienChung.doc();
        var nutTongQuan=new JPanel(new FlowLayout(FlowLayout.RIGHT,12,0));nutTongQuan.setOpaque(false);
        hanhDong.forEach(nutTongQuan::add);
        var hangTieuDe=haiDau(tieuDe,nutTongQuan);
        hangTieuDe.setBorder(BorderFactory.createEmptyBorder(0,0,9,0));
        PhongCachLamSang.themSat(tongQuan,hangTieuDe);
        var cacBuoi=cacBuoi(k);
        int tram=tyLeBuoi(cacBuoi);
        int daThu=coTienDoThu(so)?so.phanTramDaThu():-1;
        int khoangCot=12;
        var luoi=new JPanel(new GridLayout(1,4,khoangCot,0));luoi.setOpaque(false);
        luoi.setName("tongQuanPhacDo");
        luoi.add(chiSo("Tiến độ điều trị",cacBuoi.isEmpty()?moTaTienDoTrong(k.getCacDot()):
                soBuoiXong(cacBuoi)+"/"+cacBuoi.size()+" buổi · "+tram+"%",false));
        chiSoHoaDon(k,so,null,daThu<0?"Đã thanh toán":"Đã thanh toán · "+daThu+"%").forEach(luoi::add);
        luoi.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1,0,0,0,PhongCachLamSang.CHIA),
                BorderFactory.createEmptyBorder(8,0,0,0)));
        PhongCachLamSang.themSat(tongQuan,luoi);
        tongQuan.add(Box.createVerticalStrut(5));
        var thanhTienDo=new JPanel(new GridLayout(1,4,khoangCot,0));thanhTienDo.setOpaque(false);
        thanhTienDo.add(thanhNho(tram,false));
        thanhTienDo.add(Box.createHorizontalStrut(0));
        thanhTienDo.add(thanhNho(daThu,true));
        thanhTienDo.add(Box.createHorizontalStrut(0));
        PhongCachLamSang.themSat(tongQuan,thanhTienDo);
        var theTongQuan=PhongCachLamSang.the(12);
        theTongQuan.add(tongQuan);
        PhongCachLamSang.themSat(dau,theTongQuan);
        noiDot.removeAll();noiDot.setOpaque(false);
        dauCuon.removeAll();dauCuon.setOpaque(false);
        var thongTinThem=thongTinPhacDo(k,denHan);
        thongTinThem.setVisible(cacPhacDoMoThongTin.contains(k.getMaKHDT()));
        thongTin.addActionListener(e->{
            boolean mo=!thongTinThem.isVisible();
            if(mo)cacPhacDoMoThongTin.add(k.getMaKHDT());else cacPhacDoMoThongTin.remove(k.getMaKHDT());
            thongTinThem.setVisible(mo);
            thongTin.setText(mo?"Thu gọn thông tin":"Thông tin phác đồ");
            if(mo&&cuonChiTietDot!=null)cuonChiTietDot.getVerticalScrollBar().setValue(0);
            noiDot.revalidate();noiDot.repaint();
        });
        if(thongTinThem.isVisible())thongTin.setText("Thu gọn thông tin");
        dauCuon.add(thongTinThem);
        noiDot.add(dauCuon,BorderLayout.NORTH);
        cuonChiTietDot=PhongCachLichHen.cuonDoc(noiDot);
        cuonCacDot=null;
        var dots=k.getCacDot();
        if(dots.isEmpty()){
            noiDot.add(nhan("Phác đồ chưa có đợt điều trị."));
            trangChiTiet.add(cuonChiTietDot);
        }else{
            var ketQua=new JPanel(new BorderLayout());ketQua.setOpaque(false);
            noiDot.add(ketQua);
            int viTri=java.util.stream.IntStream.range(0,dots.size())
                    .filter(i->Objects.equals(maDotDangXem,dots.get(i).getMaDot())&&maDotDangXem!=null).findFirst().orElse(-1);
            if(viTri<0)viTri=java.util.stream.IntStream.range(0,dots.size()).filter(i->
                    dot!=null&&dot.maDot().equals(dots.get(i).getMaDot())).findFirst().orElse(-1);
            if(viTri<0)viTri=java.util.stream.IntStream.range(0,dots.size()).filter(i->
                    KhamBenhBUS.denThuTu(k,dots.get(i))&&KhamBenhBUS.buoiChoBatDau(dots.get(i))!=null).findFirst().orElse(0);
            var dsDot=new JList<>(dots.toArray(DotDieuTri[]::new)){
                @Override public boolean getScrollableTracksViewportWidth(){return true;}
            };
            dsDot.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            dsDot.setCellRenderer(new DefaultListCellRenderer(){
                private int tram;
                private boolean coTienDo;
                @Override public Component getListCellRendererComponent(JList<?> list,Object value,int i,boolean chon,boolean focus) {
                    super.getListCellRendererComponent(list,value,i,chon,focus);
                    var d=(DotDieuTri)value;
                    var ds=d.getCacBuoi();
                    long xong=ds.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
                    coTienDo=!ds.isEmpty();
                    tram=coTienDo?(int)(100*xong/ds.size()):0;
                    String tt=d.isChoXacNhanPhatSinh()?"Chờ xác nhận":d.getTrangThai().toString();
                    int rong=Math.max(105,(list.getWidth()<=0?178:list.getWidth())-26);
                    String tienDo=coTienDo?xong+"/"+ds.size()+" buổi hoàn thành · "+tram+"%":moTaTienDoTrong(List.of(d));
                    setText("<html><div style='width:"+rong+"px'><b>Đợt "+d.getThuTu()+"</b> · "+escape(tt)
                            +"<br><b>"+escape(d.getTen())+"</b><br>"+escape(tienDo)+"</div></html>");
                    setForeground(PhongCachLamSang.CHU);
                    setBackground(chon?PhongCachLamSang.XANH_NHAT:Color.WHITE);
                    setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(0,0,7,0),
                            BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                                    chon?PhongCachLamSang.XANH:PhongCachLamSang.VIEN,1,true),
                                    BorderFactory.createEmptyBorder(8,9,coTienDo?19:8,9))));
                    setToolTipText(d.getTen());
                    return this;
                }

                @Override protected void paintComponent(Graphics g){
                    super.paintComponent(g);
                    if(!coTienDo)return;
                    int rong=Math.max(0,getWidth()-20);
                    g.setColor(PhongCachLamSang.CHIA);
                    g.fillRoundRect(10,getHeight()-17,rong,5,5,5);
                    g.setColor(PhongCachLamSang.XANH);
                    g.fillRoundRect(10,getHeight()-17,rong*tram/100,5,5,5);
                }
            });
            dsDot.addComponentListener(new java.awt.event.ComponentAdapter(){
                private int rong;
                @Override public void componentResized(java.awt.event.ComponentEvent e){
                    if(rong!=dsDot.getWidth()){
                        rong=dsDot.getWidth();
                        dsDot.setPrototypeCellValue(dots.getFirst());dsDot.setPrototypeCellValue(null);
                        dsDot.setFixedCellHeight(-1);dsDot.setFixedCellWidth(-1);
                    }
                }
            });
            dsDot.setSelectedIndex(viTri);
            Runnable moDot=()->{
                var d=dsDot.getSelectedValue();
                if(d==null)return;
                maDotDangXem=d.getMaDot();
                ketQua.removeAll();ketQua.add(theDot(k,d));
                ketQua.revalidate();ketQua.repaint();
                var cuon=cuonChiTietDot;
                String maDotMoi=d.getMaDot();
                if(cuon!=null)SwingUtilities.invokeLater(()->{
                    if(cuonChiTietDot==cuon&&Objects.equals(maDotDangXem,maDotMoi)&&maBuoiDangXem==null)
                        cuon.getVerticalScrollBar().setValue(cuonTheoDot.getOrDefault(maDotMoi,0));
                });
            };
            dsDot.addListSelectionListener(e->{
                if(e.getValueIsAdjusting())return;
                if(maDotDangXem!=null&&cuonChiTietDot!=null)
                    cuonTheoDot.put(maDotDangXem,cuonChiTietDot.getVerticalScrollBar().getValue());
                maBuoiDangXem=null;moDot.run();
            });
            moDot.run();
            var trai=PhongCachLamSang.the(10);
            trai.add(GiaoDienChung.chu("Các đợt điều trị ("+dots.size()+")",14,true),BorderLayout.NORTH);
            cuonCacDot=cuon(dsDot);cuonCacDot.getViewport().setBackground(Color.WHITE);trai.add(cuonCacDot);
            trangChiTiet.add(PhongCachLamSang.cot(new Component[]{trai,cuonChiTietDot},new double[]{.25,.75},9,true));
        }
        trangChiTiet.add(dauChiTiet,BorderLayout.NORTH);
        var cuonTrai=cuonCacDot;var cuonPhai=cuonChiTietDot;
        SwingUtilities.invokeLater(()->{
            if(cuonTrai!=null)cuonTrai.getVerticalScrollBar().setValue(viTriDot);
            if(cungPhacDo&&maBuoiDangXem==null)cuonPhai.getVerticalScrollBar().setValue(viTriChiTiet);
        });
        trangChiTiet.revalidate();trangChiTiet.repaint();
    }

    private static JPanel nhanHoaDon(SoDuKeHoach so){
        var t=so.trangThaiHoaDonTong();
        if("Chưa lập hóa đơn".equals(t))t="Chờ lập hóa đơn";
        var p=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));p.setOpaque(false);
        if(so.maHoaDon()!=null)p.add(GiaoDienChung.chu(so.maHoaDon(),12,true));
        p.add(PhongCachLamSang.trangThai(t));return p;
    }

    private static JScrollPane cuon(Component noi){
        Component doCao=noi;
        if(!(noi instanceof JList<?>)){
            var p=new JPanel(new BorderLayout()){
                @Override public Dimension getPreferredSize(){
                    var co=super.getPreferredSize();
                    if(getParent() instanceof JViewport v&&v.getExtentSize().width>0)co.width=v.getExtentSize().width;
                    return co;
                }
            };
            p.setOpaque(false);p.add(noi,BorderLayout.NORTH);doCao=p;
        }
        var s=new JScrollPane(doCao,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        s.setBorder(null);s.getViewport().setBackground(GiaoDienChung.NEN);
        s.getVerticalScrollBar().setUnitIncrement(18);
        return s;
    }

    private static JPanel haiDau(Component trai,Component phai){
        var p=new JPanel(new BorderLayout(8,0));p.setOpaque(false);
        if(trai!=null)p.add(trai,BorderLayout.CENTER);
        if(phai!=null)p.add(phai,BorderLayout.EAST);
        return p;
    }

    private static JPanel hangNut(List<JButton> nut){
        var p=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));p.setOpaque(false);
        for(var n:nut)p.add(n);
        return p;
    }

    public static List<BuoiDieuTri> cacBuoi(KeHoachDieuTri k){
        return k.getCacDot().stream().filter(d->d.getTrangThai()!=TrangThaiDot.BO_QUA)
                .flatMap(d->d.getCacBuoi().stream()).toList();
    }

    public static String moTaTienDoTrong(List<DotDieuTri> dot){
        boolean cu=dot.stream().filter(d->d.getTrangThai()!=TrangThaiDot.BO_QUA).anyMatch(d->
                d.getMaPhieuKhamThucHien()!=null||!d.getCacPhieu().isEmpty()||d.getTrangThai()==TrangThaiDot.HOAN_THANH);
        return cu?"Chưa xác định tiến độ":"Chưa có buổi điều trị";
    }

    private static JPanel thanhBuoi(List<BuoiDieuTri> ds,List<DotDieuTri> dot){
        var p=GiaoDienChung.doc();
        if(ds.isEmpty()){
            p.add(nhan(moTaTienDoTrong(dot)));return p;
        }
        int xong=(int)ds.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
        int tram=100*xong/ds.size();
        p.add(nhan(xong+"/"+ds.size()+" buổi hoàn thành · "+tram+"%"));
        p.add(Box.createVerticalStrut(4));
        PhongCachLamSang.themSat(p,PhongCachLamSang.tienDo(tram,false));
        return p;
    }

    private static JPanel haiCotTienDo(Component trai,Component phai){
        return PhongCachLamSang.cot(new Component[]{trai,phai},new double[]{.43,.57},12,false);
    }

    private static long soBuoiXong(List<BuoiDieuTri> buoi){
        return buoi.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
    }

    private static int tyLeBuoi(List<BuoiDieuTri> buoi){
        return buoi.isEmpty()?-1:(int)(100*soBuoiXong(buoi)/buoi.size());
    }

    private static String tienDoBuoi(List<BuoiDieuTri> buoi,int tram){
        return soBuoiXong(buoi)+"/"+buoi.size()+" buổi hoàn thành · "+tram+"%";
    }

    private static boolean coTienDoThu(SoDuKeHoach so){
        return so!=null&&so.giaThoaThuan()!=null&&so.giaThoaThuan().signum()>0;
    }

    private static Component thanhNho(int tram,boolean daThu){
        return tram<0?Box.createVerticalStrut(7):PhongCachLamSang.tienDo(tram,daThu);
    }

    private static JPanel luoiChiPhi(KeHoachDieuTri k,SoDuKeHoach so,java.math.BigDecimal denHan){
        var g=new JPanel(new GridLayout(1,0,7,0));g.setOpaque(false);
        chiSoHoaDon(k,so,denHan,"Đã thanh toán").forEach(g::add);
        return g;
    }

    private static List<JPanel> chiSoHoaDon(KeHoachDieuTri k,SoDuKeHoach so,java.math.BigDecimal denHan,String nhanDaThu){
        boolean chot=k.getLucChotGia()!=null;
        String con="Chưa xác định";
        if(so!=null)try{con=tien(so.conLai());}catch(IllegalArgumentException e){con="Cần đối soát";}
        var cacO=new ArrayList<>(List.of(
                chiSo(chot?"Tổng chi phí":"Dự toán",tien(chot&&so!=null?so.giaThoaThuan():k.getChiPhiDuKien()),false),
                chiSo(nhanDaThu,so==null?"Chưa xác định":tien(so.daThu()),true),
                chiSo("Còn phải trả",con,false)));
        if(denHan!=null)cacO.add(chiSo("Cần thu hiện tại",tien(denHan),false));
        return cacO;
    }

    private JPanel thongTinPhacDo(KeHoachDieuTri k,java.math.BigDecimal denHan){
        var noi=GiaoDienChung.doc();
        var luoi=GiaoDienChung.luoiThongTin(95);
        GiaoDienChung.dongThongTin(luoi,"Nha sĩ",nhaSi.equals(k.getMaNhaSiLap())?tenNhaSi:k.getMaNhaSiLap());
        GiaoDienChung.dongThongTin(luoi,"Chẩn đoán",k.getChanDoanLienQuan());
        GiaoDienChung.dongThongTin(luoi,"Trạng thái",trangThai(k));
        if(k.getBatDau()!=null)GiaoDienChung.dongThongTin(luoi,"Ngày bắt đầu",ngay(k.getBatDau()));
        if(k.getMucTieu()!=null&&!k.getMucTieu().isBlank())
            GiaoDienChung.dongThongTin(luoi,"Mục tiêu",k.getMucTieu());
        if(k.getNgayLap()!=null)GiaoDienChung.dongThongTin(luoi,"Thời điểm tạo",
                k.getNgayLap().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        if(k.isChoDuyetNgoaiLe())GiaoDienChung.dongThongTin(luoi,"Giá ngoại lệ","Chờ Quản lý duyệt");
        if(!k.getCacDot().isEmpty()){
            long xong=k.getCacDot().stream().filter(d->d.getTrangThai()==TrangThaiDot.HOAN_THANH).count();
            GiaoDienChung.dongThongTin(luoi,"Tiến độ theo đợt",xong+"/"+k.getCacDot().size()+" đợt hoàn thành");
        }
        if(k.getGhiChu()!=null&&!k.getGhiChu().isBlank())GiaoDienChung.dongThongTin(luoi,"Ghi chú",k.getGhiChu());
        if(denHan!=null)GiaoDienChung.dongThongTin(luoi,"Cần thu hiện tại",tien(denHan));
        GiaoDienChung.them(noi,luoi);
        var so=chiTiet==null?soDu.get(k.getMaKHDT()):chiTiet.tong();
        if(so!=null&&so.thuTheoHoaDonTong())GiaoDienChung.them(noi,nhanHoaDon(so));
        if(chiTiet!=null&&chiTiet.hoaDon()!=null)
            GiaoDienChung.them(noi,thongTinTaiChinh(chiTiet));
        var the=PhongCachLamSang.the(9);the.add(noi);return the;
    }

    private JPanel thongTinTaiChinh(TaiChinhKeHoachBUS.ChiTietGoi ct){
        var h=ct.hoaDon();
        var noi=GiaoDienChung.doc();
        var luoi=GiaoDienChung.luoiThongTin(135);
        GiaoDienChung.dongThongTin(luoi,"Mã hóa đơn",h.getMaHD());
        GiaoDienChung.dongThongTin(luoi,"Tổng giá trị",tien(h.tinhTongTien()));
        GiaoDienChung.dongThongTin(luoi,"Đã thanh toán",tien(h.getDaThu()));
        GiaoDienChung.dongThongTin(luoi,"Còn phải trả",tien(h.getConLai()));
        GiaoDienChung.them(noi,luoi);
        GiaoDienChung.them(noi,GiaoDienChung.chu("Chi tiết hóa đơn",15,true));
        for(var d:h.getChiTiet())GiaoDienChung.them(noi,nhan(d.getTenDichVu()
                +(d.getPhamVi()==null?"":" · "+d.getPhamVi())+" · "+tien(d.tinhThanhTien())));
        GiaoDienChung.them(noi,GiaoDienChung.chu("Lịch sử thanh toán",15,true));
        if(ct.bienNhan().isEmpty())GiaoDienChung.them(noi,nhan("Chưa nhận thanh toán."));
        var gio=java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for(var b:ct.bienNhan())GiaoDienChung.them(noi,nhan(b.getNgayThanhToan().format(gio)
                +" · "+b.getPhuongThucThanhToan()+" · "+tien(b.getSoTien())+" · "
                +Objects.toString(b.getTenNVXacNhan(),"Chưa ghi nhận")));
        if(!ct.dieuChinh().isEmpty())GiaoDienChung.them(noi,GiaoDienChung.chu("Lịch sử điều chỉnh",15,true));
        for(var dc:ct.dieuChinh()){
            GiaoDienChung.them(noi,nhan(dc.luc().format(gio)+" · "+dc.nguoi()
                    +" · "+tien(dc.truoc())+" → "+tien(dc.sau())));
            GiaoDienChung.them(noi,nhan(dc.lyDo()));
            dc.thayDoi().forEach(k->GiaoDienChung.them(noi,nhan(k)));
        }
        return noi;
    }

    private static JPanel chiSo(String ten,String gia,boolean daThu){
        var p=GiaoDienChung.doc();
        var nhan=PhongCachLamSang.vanBan(ten,11,false);nhan.setForeground(PhongCachLamSang.PHU);
        p.add(nhan);p.add(Box.createVerticalStrut(3));
        var so=PhongCachLamSang.vanBan(gia,gia.length()>18?13:16,true);
        if(daThu)so.setForeground(PhongCachLamSang.TOT);
        p.add(so);return p;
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

    public static boolean xacNhanDieuChinh(Component chu,KeHoachDieuTri k,java.math.BigDecimal them){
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

    public static String trangThai(KeHoachDieuTri k){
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
            dot=moi;chotDot=false;ganDot.accept(moi);
            if(khiThayDoi!=null)khiThayDoi.run();
            dongPhacDo();
        });
    }

    public static String lyDoThucHienSom(Component chu,BuoiDieuTri b){
        if(b==null||b.maLH()==null||"DA_HUY".equals(b.trangThaiLich()))return "";
        String ghi=JOptionPane.showInputDialog(chu,"Buổi đã có lịch "+b.maLH()+" · "+ngay(b.ngayHen())
                +" · "+b.gioHen()+"\nLịch sẽ được hủy khi liên kết thành công. Nhập lý do thực hiện sớm.",
                "Xác nhận thực hiện sớm",JOptionPane.QUESTION_MESSAGE);
        return ghi==null?null:ghi.strip();
    }

    private JPanel theDot(KeHoachDieuTri k,DotDieuTri d){
        var card=PhongCachLamSang.the(10);
        var noi=GiaoDienChung.doc();
        String tt=d.isChoXacNhanPhatSinh()?"Chờ xác nhận":d.getTrangThai().toString();
        GiaoDienChung.them(noi,haiDau(PhongCachLamSang.vanBan("Đợt "+d.getThuTu()+" — "+d.getTen(),17,true),
                PhongCachLamSang.trangThai(tt)));
        var ds=d.getCacBuoi();
        int phut=ds.stream().mapToInt(BuoiDieuTri::thoiLuong).sum();
        boolean duPhut=!ds.isEmpty()&&ds.stream().allMatch(b->b.thoiLuong()>0);
        GiaoDienChung.them(noi,haiDau(nhan(ds.size()+" buổi · "
                +(duPhut?"Tổng thời lượng dự kiến "+phut+" phút":"Thời lượng chưa xác định")),
                nhan("Giá trị dịch vụ liên quan: "+tien(d.getChiPhiDuKien()))));
        if(d.getNoiDung()!=null&&!d.getNoiDung().isBlank())GiaoDienChung.them(noi,nhan(d.getNoiDung()));
        long daXong=ds.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
        GiaoDienChung.them(noi,haiDau(GiaoDienChung.chu("Các buổi điều trị",15,true),
                ds.isEmpty()?null:GiaoDienChung.chu(daXong+"/"+ds.size()+" hoàn thành",12,false)));
        if(ds.isEmpty())GiaoDienChung.them(noi,nhan(moTaTienDoTrong(List.of(d))));
        var keTiep=KhamBenhBUS.buoiChoBatDau(d);
        var moMacDinh=ds.stream().filter(b->"DANG_KHAM".equals(b.trangThaiKham())).findFirst().orElse(keTiep);
        for(int i=0;i<ds.size();i++){
            var b=ds.get(i);
            var hang=new JPanel(new BorderLayout(4,0));hang.setOpaque(false);
            hang.add(mocBuoi(b,i>0,i+1<ds.size()),BorderLayout.WEST);
            var the=theBuoi(k,d,b,b==keTiep,b==moMacDinh);
            var dem=new JPanel(new BorderLayout());dem.setOpaque(false);
            dem.setBorder(BorderFactory.createEmptyBorder(0,0,5,0));dem.add(the);
            hang.add(dem);
            PhongCachLamSang.themSat(noi,hang);
        }
        boolean dang=k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN;
        boolean trongDot=dot!=null&&Objects.equals(d.getMaDot(),dot.maDot());
        if(ds.isEmpty()&&dang&&suaDuoc&&dot==null&&KhamBenhBUS.denThuTu(k,d)
                &&d.getTrangThai()!=TrangThaiDot.HOAN_THANH&&d.getTrangThai()!=TrangThaiDot.BO_QUA)
            GiaoDienChung.them(noi,haiDau(null,nut("Bắt đầu đợt trong lượt này",true,()->gan(k,d,null))));
        if(suaDuoc&&dang&&trongDot&&"DANG_THUC_HIEN".equals(dot.trangThaiDot())&&chiTiet!=null&&!chiTiet.thuTheoDichVu()){
            var chot=nut(chotDot?"Bỏ đánh dấu hoàn thành đợt":"Đánh dấu hoàn thành đợt",!chotDot,()->{
                chotDot=!chotDot;danhDau.accept(chotDot);dienChiTiet(k);
            });
            chot.setEnabled(chotDot||ds.stream().allMatch(b->maPhieu.equals(b.maPhieuKham())||b.hoanThanhChuyenMon()));
            GiaoDienChung.them(noi,haiDau(null,chot));
        }
        boolean hoaDonTong=chiTiet!=null?chiTiet.thuTheoHoaDonTong():
                soDu.containsKey(k.getMaKHDT())&&soDu.get(k.getMaKHDT()).thuTheoHoaDonTong();
        var dichVu=GiaoDienChung.doc();
        PhongCachLamSang.themSat(dichVu,bangDichVu(d,hoaDonTong));
        if(hoaDonTong)GiaoDienChung.them(dichVu,nhan("Giá trị kế hoạch của các dịch vụ trên hóa đơn phác đồ."));
        dichVu.setVisible(cacDotMoDichVu.contains(d.getMaDot()));
        var moDichVu=PhongCachLichHen.nutGon(dichVu.isVisible()?"Thu gọn":"Mở rộng",false);
        moDichVu.addActionListener(e->{
            boolean mo=!dichVu.isVisible();
            if(mo)cacDotMoDichVu.add(d.getMaDot());else cacDotMoDichVu.remove(d.getMaDot());
            dichVu.setVisible(mo);
            moDichVu.setText(mo?"Thu gọn":"Mở rộng");
            noi.invalidate();
            noiDot.revalidate();noiDot.repaint();
        });
        moDichVu.getAccessibleContext().setAccessibleName("Dịch vụ của đợt");
        var tieuDeDichVu=PhongCachLichHen.card(PhongCachLamSang.BANG,PhongCachLamSang.VIEN,1,6);
        var giaTri=hangNut(List.of(moDichVu));
        giaTri.add(nhan(tien(d.getChiPhiDuKien())),0);
        tieuDeDichVu.add(haiDau(GiaoDienChung.chu("Dịch vụ của đợt ("+d.getBaoGia().size()+")",13,true),giaTri));
        PhongCachLamSang.themSat(noi,tieuDeDichVu);
        PhongCachLamSang.themSat(noi,dichVu);
        card.add(noi);
        return card;
    }

    private static JPanel mocBuoi(BuoiDieuTri b,boolean coBuoiTruoc,boolean coBuoiSau){
        Color mau=b.hoanThanhChuyenMon()?PhongCachLamSang.TOT:PhongCachLamSang.CHO;
        var moc=new JPanel(){
            @Override protected void paintComponent(Graphics g){
                super.paintComponent(g);
                Graphics2D net=(Graphics2D)g.create();
                net.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int x=getWidth()/2,y=15;
                net.setColor(PhongCachLamSang.VIEN);
                net.drawLine(x,coBuoiTruoc?0:y,x,coBuoiSau?getHeight():y);
                net.setColor(mau);
                net.fillOval(x-3,y-3,7,7);
                net.dispose();
            }
        };
        moc.setOpaque(false);moc.setPreferredSize(new Dimension(13,0));
        return moc;
    }

    private JPanel bangDichVu(DotDieuTri d,boolean hoaDonTong){
        var cot=hoaDonTong?new String[]{"Dịch vụ","Răng / phạm vi","Thành tiền","Kết quả"}
                :new String[]{"Dịch vụ","Răng / phạm vi","Thành tiền","Kết quả","Thanh toán"};
        var model=new javax.swing.table.DefaultTableModel(cot,0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        var phanBo=chiTiet==null?List.<TaiChinhKeHoachBUS.PhanBoDot>of():chiTiet.cacDot().stream()
                .filter(x->d.getMaDot().equals(x.maDot())).toList();
        if(chiTiet!=null&&chiTiet.thuTheoDichVu()&&!phanBo.isEmpty()){
            for(var p:phanBo){
                String phamVi=Objects.toString(p.phamVi(),"Toàn lượt");
                String ten=p.phamVi()==null?p.ten():p.ten().replace(" · "+p.phamVi(),"");
                model.addRow(new Object[]{ten,phamVi,tien(p.soTien()),p.tienDo(),trangThaiThu(p.trangThai())});
            }
        }else for(var r:d.getBaoGia()){
            var tt=phanBo.isEmpty()?null:phanBo.getFirst();
            model.addRow(new Object[]{r.ten(),Objects.toString(r.hienThiPhamVi(),r.soLuong()+" "+r.donVi()),
                    tien(r.thanhTien()),tt==null?"Chưa thực hiện":tt.tienDo(),tt==null?"Chưa phát sinh":trangThaiThu(tt.trangThai())});
        }
        var p=GiaoDienChung.doc();
        if(model.getRowCount()==0){
            GiaoDienChung.them(p,nhan("Chưa có báo giá dịch vụ của đợt."));
            return p;
        }
        var t=PhongCachLamSang.bangChiTiet(model,2,3);
        int[] rong={164,111,96,109,112};
        for(int i=0;i<t.getColumnCount();i++)t.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        var bang=new JPanel(new BorderLayout());
        bang.add(t.getTableHeader(),BorderLayout.NORTH);bang.add(t);
        PhongCachLamSang.themSat(p,bang);
        return p;
    }

    private static String trangThaiThu(String tt){
        return switch(tt){
            case "Chờ thanh toán" -> "Chờ thu";
            case "Chưa đủ điều kiện thu","Chưa đến hạn" -> "Chưa phát sinh";
            default -> tt;
        };
    }

    private JPanel theBuoi(KeHoachDieuTri k, DotDieuTri d,BuoiDieuTri b,boolean keTiep,boolean moMacDinh){
        var noi=GiaoDienChung.doc();
        boolean dangChon=maBuoiDangXem!=null&&maBuoiDangXem.equals(b.maBuoi());
        var nen=dangChon?PhongCachLamSang.XANH_NHAT:keTiep?PhongCachLamSang.BANG:Color.WHITE;
        var card=PhongCachLichHen.card(nen,dangChon?PhongCachLamSang.XANH:PhongCachLamSang.VIEN,1,8);
        card.add(noi);
        if(dangChon)SwingUtilities.invokeLater(()->card.scrollRectToVisible(new Rectangle(0,0,1,Math.min(120,card.getHeight()))));
        boolean coLich=b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich());
        boolean dang=k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN;
        boolean daXong=b.hoanThanhChuyenMon()||"DA_KHAM".equals(b.trangThaiKham());
        var trangThaiDieuTri=b.hoanThanhChuyenMon()?"Hoàn thành":daXong?"Đã khám · Chờ kết quả":
                b.maPhieuKham()==null?"Chưa thực hiện":b.tenTrangThaiKham();
        var ten=PhongCachLamSang.vanBan("Buổi "+b.thuTu()+" — "+b.ten(),14,true);
        if(daXong){ten.setIcon(BieuTuongMenu.KHOA);ten.setIconTextGap(5);}
        var viTri=new ViTriBuoi(k.getMaKHDT(),d.getMaDot(),b.maBuoi(),b.maBuoi()==null?b.thuTu():0);
        var mo=new JToggleButton();
        mo.setSelected(dangChon||buoiMo.getOrDefault(viTri,moMacDinh&&!daXong));
        mo.setIcon(BaoGiaPhacDoPanel.chevron(mo.isSelected()));
        mo.setPreferredSize(new Dimension(30,28));
        mo.setToolTipText("Mở hoặc thu gọn buổi "+b.thuTu());
        mo.getAccessibleContext().setAccessibleName(mo.getToolTipText());
        var trangThai=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));trangThai.setOpaque(false);
        trangThai.add(PhongCachLamSang.trangThai(trangThaiDieuTri));trangThai.add(mo);
        PhongCachLamSang.themSat(noi,haiDau(ten,trangThai));
        String trangThaiHen=coLich?"Đã đặt lịch":"DA_HUY".equals(b.trangThaiLich())?"Lịch đã hủy":
                b.ganPhieuKhoiTao()||b.maPhieuKham()!=null?"Không cần đặt lịch":"CHO_DAT_LICH".equals(b.trangThaiYeuCau())?"Chờ lễ tân đặt lịch":
                b.tuNgay()==null?"Chưa xác định ngày":"Chưa đặt lịch";
        String thoiDiem=coLich&&b.ngayHen()!=null?" · "+ngay(b.ngayHen())+(b.gioHen()==null?"":" "+b.gioHen().format(
                java.time.format.DateTimeFormatter.ofPattern("HH:mm"))):b.tuNgay()==null?"":" · Dự kiến "+ngay(b.tuNgay());
        var metadata=nhan(b.tenLoai()+" · "+(b.thoiLuong()>0?b.thoiLuong()+" phút":"Chưa xác định thời lượng")
                +" · "+trangThaiHen+thoiDiem);
        PhongCachLamSang.themSat(noi,metadata);
        var dv=d.getBaoGia().stream().filter(r->b.dichVu().contains(r.maDV())).map(r->{
            var rang=r.rang().stream().filter(n->b.coPhamVi(r.maDV(),n)).toList();
            String phamVi=r.tinhTheoRang()?(rang.isEmpty()?"":BoChonPhamViRang.dinhDang(rang)):r.hienThiPhamVi();
            return r.ten()+(phamVi==null||phamVi.isBlank()?"":" · "+phamVi);
        }).toList();
        var tomTat=nhan(dv.isEmpty()?(b.theoDoi()==null?"Chưa phân bổ dịch vụ":"Theo dõi"):
                String.join("; ",dv));
        if(b.theoDoi()!=null&&!dv.isEmpty())tomTat.setToolTipText("Có nội dung theo dõi trong chi tiết buổi.");
        JButton xemPhieu=null;
        if(b.maPhieuKham()!=null)
            xemPhieu=maPhieu.equals(b.maPhieuKham())&&!daXong
                    ?nut("Quay lại phiếu khám",false,this::dongPhacDo)
                    :nut("Xem phiếu khám",false,()->xemPhieuBuoi(b));
        PhongCachLamSang.themSat(noi,haiDau(tomTat,xemPhieu));
        var moRong=GiaoDienChung.luoiThongTin(105);
        if(b.maPhieuKham()!=null)GiaoDienChung.dongThongTin(moRong,"Phiếu khám",b.maPhieuKham());
        if(b.noiDung()!=null&&!b.noiDung().isBlank())GiaoDienChung.dongThongTin(moRong,"Nội dung",b.noiDung());
        for(var r:d.getBaoGia())if(b.dichVu().contains(r.maDV())){
            var rang=r.rang().stream().filter(n->b.coPhamVi(r.maDV(),n)).toList();
            String phamVi=r.tinhTheoRang()&&!rang.isEmpty()?BoChonPhamViRang.dinhDang(rang):r.hienThiPhamVi();
            GiaoDienChung.dongThongTin(moRong,"Dịch vụ",r.ten()+(phamVi==null||phamVi.isBlank()?"":" · "+phamVi));
        }
        if(b.ghiChu()!=null&&!b.ghiChu().isBlank())GiaoDienChung.dongThongTin(moRong,"Ghi chú",b.ghiChu());
        if(b.theoDoi()!=null){
            var td=b.theoDoi();
            GiaoDienChung.dongThongTin(moRong,"Theo dõi",td.noiDung()+" "+String.join(", ",
                    td.thamChieu().stream().map(BuoiDieuTri.ThamChieu::hienThi).toList()));
            if(td.ketQua()!=null)GiaoDienChung.dongThongTin(moRong,"Kết quả",Objects.toString(td.ketQua().ghiNhan(),"Đã kiểm tra"));
        }
        var thaoTac=new ArrayList<JButton>();
        if(coLich&&b.ngayHen()!=null)thaoTac.add(nut("Xem lịch hẹn",false,()->xemLichBuoi(b)));
        if(suaDuoc&&dang&&b.maPhieuKham()==null&&!d.isChoXacNhanPhatSinh()
                &&d.getTrangThai()!=TrangThaiDot.HOAN_THANH&&d.getTrangThai()!=TrangThaiDot.BO_QUA){
            if(nhaSi.equals(k.getMaNhaSiLap())&&k.getLucChotGia()!=null)
                thaoTac.add(nut(coLich?"Yêu cầu đổi lịch":b.tuNgay()==null?"Bổ sung ngày dự kiến":"Sửa ngày dự kiến",false,()->suaNgay(k,b,coLich)));
            if(dot==null&&keTiep&&KhamBenhBUS.denThuTu(k,d))thaoTac.add(nut("Bắt đầu điều trị",true,()->gan(k,d,b)));
            if(dot!=null&&Objects.equals(d.getMaDot(),dot.maDot())&&nhaSi.equals(k.getMaNhaSiLap())&&chiTiet!=null
                    &&!chiTiet.thuTheoDichVu()&&k.isTinhTheoDonVi()&&k.getLucChotGia()!=null&&d==k.getCacDot().getLast()
                    &&d.getCacBuoi().size()>1&&b==d.getCacBuoi().getLast()&&!coLich)
                thaoTac.add(nut("Tách buổi theo dõi",false,()->tachTheoDoi(k,b)));
        }
        var chiTietBuoi=GiaoDienChung.doc();
        if(moRong.getComponentCount()>0)PhongCachLamSang.themSat(chiTietBuoi,moRong);
        if(!thaoTac.isEmpty())PhongCachLamSang.themSat(chiTietBuoi,hangNut(thaoTac));
        chiTietBuoi.setVisible(mo.isSelected());
        PhongCachLamSang.themSat(noi,chiTietBuoi);
        mo.addActionListener(e->{
            buoiMo.put(viTri,mo.isSelected());
            mo.setIcon(BaoGiaPhacDoPanel.chevron(mo.isSelected()));
            chiTietBuoi.setVisible(mo.isSelected());
            card.revalidate();card.repaint();
        });
        return card;
    }

    private void dongPhacDo(){
        if(xemLichSu!=null){xemLichSu.accept(maPhieu);return;}
        if(SwingUtilities.getWindowAncestor(this) instanceof JDialog d)d.dispose();
    }

    private void xemLichBuoi(BuoiDieuTri b){
        var luoi=GiaoDienChung.luoiThongTin(112);
        GiaoDienChung.dongThongTin(luoi,"Mã lịch hẹn",b.maLH());
        GiaoDienChung.dongThongTin(luoi,"Ngày giờ",ngay(b.ngayHen())+" · "+b.gioHen());
        GiaoDienChung.dongThongTin(luoi,"Trạng thái",b.tenTrangThaiLich());
        JOptionPane.showMessageDialog(this,luoi,b.ten(),JOptionPane.PLAIN_MESSAGE);
    }

    private void xemPhieuBuoi(BuoiDieuTri b){
        if(xemLichSu!=null){xemLichSu.accept(b.maPhieuKham());return;}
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

    public void taoPhacDo(KeHoachDieuTri cu) {
        if(wizard!=null)return;
        if(cu==null?suaDuoc:coTheChinhSuaPhacDoDaChot(cu)
                ||suaDuoc&&nhaSi.equals(cu.getMaNhaSiLap())&&cu.getTrangThai()==TrangThaiKeHoach.NHAP)
            moBaoGia(cu,false);
    }

    private boolean coTheChinhSuaPhacDoDaChot(KeHoachDieuTri k){
        return (suaDuoc||phieu.getTrangThaiKham()==TrangThaiKham.DA_KHAM)
                &&nhaSi.equals(k.getMaNhaSiLap())&&k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN
                &&k.getLucChotGia()!=null;
    }

    private void moBaoGia(KeHoachDieuTri cu,boolean phatSinh) {
        boolean suaXacNhan=cu!=null&&!phatSinh&&cu.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&cu.getLucChotGia()!=null;
        record DuLieu(List<DichVu> danhMuc,List<ChiTietPhieuKham> giaNguon,Set<String> sua,
                      TaiChinhKeHoachBUS.ChiTietGoi thu,List<DonViDieuTri> donVi){}
        TacVuGUI.chay(this,bao,()->new DuLieu(kham.layDichVuDangApDung(),
                cu==null||phatSinh||suaXacNhan?List.of():bus.layDichVuDaChuyen(maPhieu,cu.getMaKHDT()),
                suaXacNhan?bus.dichVuDuocSua(maPhieu,cu.getMaKHDT()):Set.of(),
                suaXacNhan?taiChinh.chiTietTheoPhieu(maPhieu,cu.getMaKHDT()):null,
                suaXacNhan?kham.layDonViPhacDo(maPhieu,cu.getMaKHDT()):List.of()),ds->{
            var p=new BaoGiaPhacDoPanel(cu,ds.danhMuc(),rang,tenNhaSi,phatSinh,phieu.getBenhNhan().getHoTen(),
                    maPhieu,phieu.getNgayKham(),chanDoanHienTai);
            if(cu!=null&&dangXem!=null&&Objects.equals(cu.getMaKHDT(),dangXem.getMaKHDT()))
                p.chonDotTuChiTiet(maDotDangXem);
            p.napGiaNguon(ds.giaNguon());
            if(ds.thu()!=null){
                p.choCapNhatDichVu(ds.sua(),ds.thu().tong(),ds.thu().thuTheoDichVu(),suaDuoc,ds.donVi());
                p.napTaiChinh(ds.thu());
            }
            GhiBaoGia ghi=(input,gui)->suaXacNhan?bus.chinhSuaDaXacNhan(maPhieu,input,p.thayDoiDichVu(),p.lyDoDieuChinhHoaDon())
                    :bus.luuBaoGia(maPhieu,input,gui,phatSinh);
            if(xemLichSu!=null||cu!=null&&!phatSinh)moWizard(p,ghi,cu);
            else moFormBaoGia(SwingUtilities.getWindowAncestor(this),p,
                    suaXacNhan?"Chỉnh sửa phác đồ":phatSinh?"Bổ sung phạm vi điều trị":cu==null?"Tạo phác đồ":"Sửa bản nháp phác đồ",
                    ghi,moi->tai(moi.getMaKHDT()));
        });
    }

    private void moWizard(BaoGiaPhacDoPanel p,GhiBaoGia ghi,KeHoachDieuTri goc){
        wizard=p;p.namTrongTab(this::xemPhieuBuoi);trangWizard.add(p);dieuHuong.show(manHinh,"WIZARD");
        p.khiLuu(gui->luuWizard(p,gui,ghi,moi->{
                    if(goc!=null){
                        int i=p.viTriDotDangChon();
                        dangXem=moi;
                        var dots=moi.getCacDot();
                        maDotDangXem=i>=0&&i<dots.size()?dots.get(i).getMaDot():null;
                        maBuoiDangXem=null;
                        dienChiTiet(moi);
                    }
                    dongWizard();tai(moi.getMaKHDT());
                }),()->{
                    if(!p.coTheDong())return;
                    dongWizard();
                    if(goc!=null&&(dangXem==null||!goc.getMaKHDT().equals(dangXem.getMaKHDT())))moChiTiet(goc);
                });
    }

    private void dongWizard(){
        wizard=null;trangWizard.removeAll();
        dieuHuong.show(manHinh,dangXem==null?"DS":"CT");
    }

    private static void luuWizard(BaoGiaPhacDoPanel p,boolean gui,GhiBaoGia ghi,Consumer<KeHoachDieuTri> xong){
        if(Boolean.TRUE.equals(p.getClientProperty("dangGhi")))return;
        try{
            var input=p.docForm();
            if(gui&&!p.xacNhanBoSung(input))return;
            TacVuGUI.chay(p,p.thongBao(),()->ghi.luu(input,gui),xong);
        }catch(IllegalArgumentException loi){p.thongBao().setText(loi.getMessage());}
    }

    @FunctionalInterface public interface GhiBaoGia {
        KeHoachDieuTri luu(KeHoachDieuTri input,boolean gui)throws java.sql.SQLException,java.io.IOException;
    }

    public static void moFormBaoGia(Window owner,BaoGiaPhacDoPanel p,String title,GhiBaoGia ghi,
                            java.util.function.Consumer<KeHoachDieuTri> xong){
        var d=new JDialog(owner,title,Dialog.ModalityType.DOCUMENT_MODAL);
        TroGiupGUI.ganF1(d,"plan");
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
        p.khiLuu(gui->luuWizard(p,gui,ghi,moi->{d.dispose();xong.accept(moi);}),()->{if(p.coTheDong())d.dispose();});
        d.setVisible(true);
    }

    private void doiTrangThai(KeHoachDieuTri k,TrangThaiKeHoach moi){
        String lyDo=null;
        if(moi==TrangThaiKeHoach.TAM_DUNG){
            var form=GiaoDienChung.doc();
            GiaoDienChung.them(form,GiaoDienChung.chu(html(k.getTen()),15,true));
            GiaoDienChung.them(form,thanhBuoi(cacBuoi(k),k.getCacDot()));
            var nhap=new JTextField(32);
            GiaoDienChung.them(form,PhongCachLichHen.oNhap("Lý do tạm dừng",nhap));
            long lich=cacBuoi(k).stream().filter(b->b.maLH()!=null&&
                    Set.of("CHO_XAC_NHAN","DA_XAC_NHAN").contains(Objects.toString(b.trangThaiLich(),""))).count();
            if(lich>0)GiaoDienChung.them(form,nhan(lich+" lịch đã đặt cần báo lễ tân kiểm tra."));
            int chon=JOptionPane.showOptionDialog(this,form,"Tạm dừng phác đồ",JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,null,new String[]{"Xác nhận tạm dừng","Quay lại"},"Quay lại");
            if(chon!=0)return;
            if(nhap.getText().isBlank()){bao.setText("Nhập lý do tạm dừng.");return;}
            lyDo=nhap.getText().strip();
        }else if(JOptionPane.showConfirmDialog(this,
                moi==TrangThaiKeHoach.DA_HUY?"Hủy phác đồ nháp?":"Khôi phục phác đồ?",
                "Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        String noiDung=lyDo;
        TacVuGUI.chay(this,bao,()->{bus.doiTrangThaiV4(maPhieu,k.getMaKHDT(),moi,noiDung);return k.getMaKHDT();},this::tai);
    }

    static JButton nutQuayLai(String goiY,Runnable quayLai){
        var nut=new JButton(BieuTuongMenu.QUAY_LAI);
        nut.putClientProperty("JButton.buttonType","borderless");
        nut.setForeground(PhongCachLamSang.XANH);
        nut.setMargin(new Insets(0,0,0,0));
        nut.setPreferredSize(new Dimension(32,32));
        nut.setToolTipText(goiY);
        nut.getAccessibleContext().setAccessibleName(goiY);
        nut.addActionListener(e->quayLai.run());
        return nut;
    }

    private static JButton nut(String ten,boolean chinh,Runnable r) {
        var b=PhongCachLichHen.nutGon(ten,chinh);b.addActionListener(e->r.run());return b;
    }
    private static String tien(java.math.BigDecimal t){return t==null?"Chưa xác định":ThoiGian.tien(t);}
    private static JLabel nhan(String s){return PhongCachLamSang.vanBan(s,13,false);}
    private static String html(String s){return "<html>"+escape(s).replace("\n","<br>")+"</html>";}
    private static String escape(String s){return Objects.toString(s,"").replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
}
