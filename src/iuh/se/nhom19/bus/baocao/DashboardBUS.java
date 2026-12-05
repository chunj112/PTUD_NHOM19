package iuh.se.nhom19.bus.baocao;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.bus.thanhtoan.ThuNganBUS;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.baocao.ThongKeDAO;
import iuh.se.nhom19.dao.baocao.ThongKeDAO.DoanhThuNgay;
import iuh.se.nhom19.dao.baocao.ThongKeDAO.HangChoPhong;
import iuh.se.nhom19.dao.baocao.ThongKeDAO.LichSapToi;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.dao.lichhen.LichHenDAO;
import iuh.se.nhom19.dao.nhansu.PhanCongDAO;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.entity.enums.TrangThaiLichHen;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public final class DashboardBUS {
    public enum ChiSo {
        DOANH_THU, LUOT_KHAM, LICH_HEN, NHAN_SU, TIEP_NHAN, CHO_KHAM, CHO_HOA_DON, LICH_CUA_TOI, DANG_KHAM, DA_KHAM
    }
    public enum Moc { CUNG_GIO, CA_NGAY, TRANG_THAI }
    public record BienDong(BigDecimal chenhLech,BigDecimal phanTram) {
        public static BienDong tinh(BigDecimal homNay,BigDecimal homQua){
            if(homNay==null||homQua==null)return new BienDong(null,null);
            BigDecimal delta=homNay.subtract(homQua);
            return new BienDong(delta,homQua.signum()==0?null:
                    delta.movePointRight(2).divide(homQua,1,RoundingMode.HALF_UP));
        }
    }
    public record KPI(ChiSo chiSo,BigDecimal hienTai,BienDong bienDong,Moc moc) {}
    public record CotDoanhThu(LocalDate ngay,BigDecimal soTien) {}
    public record Lich(String ma,LocalTime batDau,LocalTime ketThuc,String khach,String sdt,String nhaSi,
                       String phong,TrangThaiLichHen trangThai) {}
    public record Ca(String ten,String nhanVien,ChucVu role,LocalTime batDau,LocalTime ketThuc,
                     String phong,String trangThai,List<String> nhaSiCungCa) {}
    public record Phong(String ma,String ten,boolean hoatDong,long cho,long dang,List<Ca> cacCa) {}
    public record Luot(String ma,int stt,String benhNhan,Integer tuoi,String lyDo,String maNhaSi,
                       String nhaSi,String phong,TrangThaiKham trangThai) {}
    public record CongViec(long choDatLich,long choLapHoaDon,long hoaDonConDuNo) {}

    public sealed interface NoiDung permits QuanLy,LeTan,NhaSi,YTa {}
    public record QuanLy(List<CotDoanhThu> doanhThu,List<Phong> phong,List<Ca> nhanSu,CongViec viec) implements NoiDung {}
    public record LeTan(List<Lich> lich,CongViec viec) implements NoiDung {}
    public record NhaSi(List<Luot> dangKham,List<Luot> choKham,List<Ca> lichLamViec,List<LichSapToi> sapToi) implements NoiDung {}
    public record YTa(List<Luot> dangKham,List<Luot> tiepTheo,List<Luot> choKham,List<Ca> lichLamViec) implements NoiDung {}
    public record DuLieu(ChucVu role,String hoTen,LocalDate ngay,List<KPI> kpi,NoiDung noiDung) {}
    private record DoanhThu(KPI kpi,List<CotDoanhThu> cacNgay) {}
    private record HangCho(List<Luot> cho,List<Luot> dang) {}
    private record Hang(String phong,String nhaSi) {}

    private final PhienDangNhap phien;
    private final Clock dongHo;
    private final ThongKeDAO thongKe=new ThongKeDAO();
    private final PhieuKhamDAO phieu=new PhieuKhamDAO();
    private final PhanCongDAO phanCong=new PhanCongDAO();

    public DashboardBUS(PhienDangNhap phien){this(phien,ThoiGian.layDongHo());}

    public DashboardBUS(PhienDangNhap phien,Clock dongHo){
        this.phien=phien;
        this.dongHo=dongHo;
    }

    public DuLieu tai() throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            String ma=QuyenBUS.kiemTra(c,phien);
            var nv=phien.getTaiKhoan().getNhanVien();
            LocalDateTime luc=LocalDateTime.now(dongHo).withNano(0);
            return switch(nv.getChucVu()){
                case NHAN_VIEN_QUAN_LY -> quanLy(c,nv.getHoTen(),luc);
                case LE_TAN -> leTan(c,nv.getHoTen(),luc);
                case NHA_SI -> nhaSi(c,ma,nv.getHoTen(),luc);
                case Y_TA -> yTa(c,ma,nv.getHoTen(),luc);
            };
        }
    }

    private DuLieu quanLy(Connection c,String hoTen,LocalDateTime luc)throws SQLException{
        var ngay=luc.toLocalDate();
        var doanhThu=doanhThu(c,luc,true);
        var ca=phanCong.layKhoang(c,ngay,ngay).stream()
                .filter(p->p.getNhanVien().getChucVu()!=ChucVu.NHAN_VIEN_QUAN_LY)
                .map(p->hienCa(p,luc,List.of())).toList();
        var hang=new HashMap<String,HangChoPhong>();
        for(var p:thongKe.hangChoTheoPhong(c,ngay))hang.put(p.ma(),p);
        var phong=phanCong.layPhong(c).stream().map(p->{
            var h=hang.getOrDefault(p.getMaPhong(),new HangChoPhong(p.getMaPhong(),0,0));
            return new Phong(p.getMaPhong(),p.getTenPhong(),p.isTrangThaiHoatDong(),h.cho(),h.dang(),
                    ca.stream().filter(x->p.getMaPhong().equals(x.phong())
                            && (x.role()==ChucVu.NHA_SI||x.role()==ChucVu.Y_TA)).toList());
        }).toList();
        var kpi=List.of(doanhThu.kpi(),
                dem(ChiSo.LUOT_KHAM,thongKe.demTiepNhanDen(c,luc),thongKe.demTiepNhanDen(c,luc.minusDays(1)),Moc.CUNG_GIO),
                lichKpi(c,ngay,null,ChiSo.LICH_HEN),
                dem(ChiSo.NHAN_SU,thongKe.demNhanSuCoLich(c,ngay),
                        thongKe.demNhanSuCoLich(c,ngay.minusDays(1)),Moc.CA_NGAY));
        return new DuLieu(ChucVu.NHAN_VIEN_QUAN_LY,hoTen,ngay,kpi,new QuanLy(doanhThu.cacNgay(),phong,ca,congViec(c)));
    }

    private DuLieu leTan(Connection c,String hoTen,LocalDateTime luc)throws SQLException{
        var ngay=luc.toLocalDate();
        var viec=congViec(c);
        var lich=new LichHenDAO().layDanhSach(c,ngay,ngay).stream().map(h->new Lich(h.getMaLH(),h.getGioBatDau(),
                h.getGioKetThuc(),h.getHoTen(),h.getSoDienThoai(),h.getNhaSi().getHoTen(),h.getMaPhong(),h.getTrangThai())).toList();
        var kpi=List.of(doanhThu(c,luc,false).kpi(),dem(ChiSo.LICH_HEN,(long)lich.size(),
                thongKe.demLichHen(c,ngay.minusDays(1),null),Moc.CA_NGAY),
                dem(ChiSo.TIEP_NHAN,thongKe.demTiepNhanDen(c,luc),thongKe.demTiepNhanDen(c,luc.minusDays(1)),Moc.CUNG_GIO),
                trangThai(ChiSo.CHO_KHAM,thongKe.demChoKham(c,ngay)),trangThai(ChiSo.CHO_HOA_DON,viec.choLapHoaDon()));
        return new DuLieu(ChucVu.LE_TAN,hoTen,ngay,kpi,new LeTan(lich,viec));
    }

    private DuLieu nhaSi(Connection c,String ma,String hoTen,LocalDateTime luc)throws SQLException{
        var ngay=luc.toLocalDate();
        var hang=hangCho(phieu.layTheoNhaSi(c,ma,ngay,true),ngay);
        var ca=phanCong.layKhoang(c,ngay,ngay).stream().filter(x->ma.equals(x.getNhanVien().getMaNV()))
                .map(p->hienCa(p,luc,List.of())).toList();
        var kpi=List.of(lichKpi(c,ngay,ma,ChiSo.LICH_CUA_TOI),trangThai(ChiSo.CHO_KHAM,hang.cho().size()),
                trangThai(ChiSo.DANG_KHAM,hang.dang().size()),hoanTat(c,ma,false,luc));
        return new DuLieu(ChucVu.NHA_SI,hoTen,ngay,kpi,
                new NhaSi(hang.dang(),hang.cho(),ca,thongKe.lichSapToi(c,ma,luc)));
    }

    private DuLieu yTa(Connection c,String ma,String hoTen,LocalDateTime luc)throws SQLException{
        var ngay=luc.toLocalDate();
        var hang=hangCho(phieu.layTheoYTa(c,ma,ngay),ngay);
        var tatCa=phanCong.layKhoang(c,ngay,ngay);
        var ca=tatCa.stream().filter(p->ma.equals(p.getNhanVien().getMaNV()))
                .map(p->hienCa(p,luc,nhaSiCungCa(p,tatCa))).toList();
        var tiepTheo=new LinkedHashMap<Hang,Luot>();
        for(var p:hang.cho())tiepTheo.putIfAbsent(new Hang(p.phong(),p.maNhaSi()),p);
        var kpi=List.of(trangThai(ChiSo.CHO_KHAM,hang.cho().size()),trangThai(ChiSo.DANG_KHAM,hang.dang().size()),
                hoanTat(c,ma,true,luc));
        return new DuLieu(ChucVu.Y_TA,hoTen,ngay,kpi,
                new YTa(hang.dang(),List.copyOf(tiepTheo.values()),hang.cho(),ca));
    }

    private KPI hoanTat(Connection c,String ma,boolean yTa,LocalDateTime luc)throws SQLException{
        var nay=phieu.demHoanTat(c,ma,yTa,luc);
        var qua=phieu.demHoanTat(c,ma,yTa,luc.minusDays(1));
        return dem(ChiSo.DA_KHAM,nay.thieuMoc()?null:nay.denHienTai(),qua.thieuMoc()?null:qua.denHienTai(),Moc.CUNG_GIO);
    }

    private static HangCho hangCho(List<PhieuKham> phieu,LocalDate ngay){
        var cho=new ArrayList<Luot>();
        var dang=new ArrayList<Luot>();
        for(var p:phieu){
            if(p.getTrangThaiKham()==TrangThaiKham.CHO_KHAM)cho.add(luot(p,ngay));
            else if(p.getTrangThaiKham()==TrangThaiKham.DANG_KHAM)dang.add(luot(p,ngay));
        }
        return new HangCho(List.copyOf(cho),List.copyOf(dang));
    }

    private static Luot luot(PhieuKham p,LocalDate ngay){
        var sinh=p.getBenhNhan().getNgaySinh();
        Integer tuoi=sinh==null||sinh.isAfter(ngay)?null:Period.between(sinh,ngay).getYears();
        return new Luot(p.getMaPhieuKham(),p.getSoThuTu(),p.getBenhNhan().getHoTen(),tuoi,p.getLyDo(),
                p.getNhaSi().getMaNV(),p.getNhaSi().getHoTen(),p.getPhong().getMaPhong(),p.getTrangThaiKham());
    }

    private static Ca hienCa(PhanCong p,LocalDateTime luc,List<String> nhaSi){
        LocalTime gio=luc.toLocalTime();
        String trangThai=gio.isBefore(p.getGioBatDau())?"Sắp tới":gio.isBefore(p.getGioKetThuc())?"Đang trong ca":"Đã qua ca";
        return new Ca(p.getCaLam().toString(),p.getNhanVien().getHoTen(),p.getNhanVien().getChucVu(),
                p.getGioBatDau(),p.getGioKetThuc(),p.getPhong()==null?null:p.getPhong().getMaPhong(),trangThai,nhaSi);
    }

    private static List<String> nhaSiCungCa(PhanCong ca,List<PhanCong> tatCa){
        if(ca.getPhong()==null)return List.of();
        return tatCa.stream().filter(p->p.getNhanVien().getChucVu()==ChucVu.NHA_SI&&p.getPhong()!=null
                &&ca.getPhong().getMaPhong().equals(p.getPhong().getMaPhong())
                &&p.getGioBatDau().isBefore(ca.getGioKetThuc())&&p.getGioKetThuc().isAfter(ca.getGioBatDau()))
                .map(p->p.getNhanVien().getHoTen()).distinct().toList();
    }

    private KPI lichKpi(Connection c,LocalDate ngay,String ma,ChiSo chiSo)throws SQLException{
        return dem(chiSo,thongKe.demLichHen(c,ngay,ma),thongKe.demLichHen(c,ngay.minusDays(1),ma),Moc.CA_NGAY);
    }

    private DoanhThu doanhThu(Connection c,LocalDateTime luc,boolean coBieuDo)throws SQLException{
        LocalDate ngay=luc.toLocalDate(), dau=ngay.minusDays(coBieuDo?6:1);
        var theoNgay=new HashMap<LocalDate,DoanhThuNgay>();
        for(var d:thongKe.doanhThuTheoNgay(c,dau,luc))theoNgay.put(d.ngay(),d);
        var nay=theoNgay.get(ngay);
        var qua=theoNgay.get(ngay.minusDays(1));
        BigDecimal hienTai=nay==null?BigDecimal.ZERO:nay.tong();
        var kpi=new KPI(ChiSo.DOANH_THU,hienTai,BienDong.tinh(hienTai,qua==null?BigDecimal.ZERO:qua.cungGio()),Moc.CUNG_GIO);
        List<CotDoanhThu> bieuDo=coBieuDo?dau.datesUntil(ngay.plusDays(1)).map(d->
                new CotDoanhThu(d,theoNgay.containsKey(d)?theoNgay.get(d).tong():BigDecimal.ZERO)).toList():List.of();
        return new DoanhThu(kpi,bieuDo);
    }

    private static CongViec congViec(Connection c)throws SQLException{
        var thu=ThuNganBUS.hangChoThu(c);
        return new CongViec(DeXuatTaiKhamBUS.demChoDatLich(c),thu.choLap(),thu.conDuNo());
    }

    private static KPI trangThai(ChiSo chiSo,long giaTri){return dem(chiSo,giaTri,null,Moc.TRANG_THAI);}

    private static KPI dem(ChiSo chiSo,Long nay,Long qua,Moc moc){
        var hienTai=nay==null?null:BigDecimal.valueOf(nay);
        return new KPI(chiSo,hienTai,BienDong.tinh(hienTai,qua==null?null:BigDecimal.valueOf(qua)),moc);
    }
}
