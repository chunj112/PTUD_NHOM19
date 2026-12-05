package iuh.se.nhom19.bus.hosobenhan;
import java.sql.*;
import java.io.IOException;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.hosobenhan.SoDoRangDAO;
import iuh.se.nhom19.dao.khambenh.ChiTietPhieuKhamDAO;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
public class SoDoRangBUS {
    private final KhamBenhBUS kham;
    private final SoDoRangDAO dao=new SoDoRangDAO();
    public SoDoRangBUS(PhienDangNhap phien){
        this(phien, iuh.se.nhom19.utils.time.ThoiGian.layDongHo());
    }
    public SoDoRangBUS(PhienDangNhap phien,java.time.Clock clock){
        kham=new KhamBenhBUS(phien,clock);
    }
    public List<TinhTrangRang> lay(String phieuNguon,String maPhieu) throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()) {
            var nguon=kham.kiemTraPhieu(c,phieuNguon,false);
            var p=new PhieuKhamDAO().timTheoMa(c,maPhieu,false);
            if(p==null || !p.getBenhNhan().getMaBN().equals(nguon.getBenhNhan().getMaBN())) throw new SecurityException("Không được xem sơ đồ của bệnh nhân khác.");
            return dao.lay(c,maPhieu);
        }
    }
    public static void kiemTra(List<TinhTrangRang> ds) {
        Set<Integer> da=new HashSet<>();
        if(ds==null||ds.isEmpty())throw new IllegalArgumentException("Chọn ít nhất một răng.");
        for(var d:ds) {
            if(!TinhTrangRang.hopLe(d.soRangFDI())||!da.add(d.soRangFDI())) throw new IllegalArgumentException("Số FDI không hợp lệ hoặc trùng.");
            if(!Arrays.asList(TinhTrangRang.TINH_TRANG).contains(d.tinhTrang()) || !Arrays.asList(TinhTrangRang.GIAI_DOAN).contains(d.giaiDoan())) throw new IllegalArgumentException("Chọn tình trạng và giai đoạn hợp lệ.");
            if(d.matRang()!=null&&d.matRang().length()>100 || d.ghiChu()!=null&&d.ghiChu().length()>2000)throw new IllegalArgumentException("Mặt răng tối đa 100; ghi chú tối đa 2000 ký tự.");
        }
    }
    public List<TinhTrangRang> luuBanGhi(String ma,List<TinhTrangRang> banDau,List<TinhTrangRang> moi)throws SQLException,IOException {
        if(!moi.isEmpty())kiemTra(moi);
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                var p=kham.khoaPhieuDangKham(c,ma);kham.kiemTraTrongCa(c,p);
                if(!new HashSet<>(banDau).equals(new HashSet<>(dao.lay(c,ma))))
                    throw new IllegalArgumentException("Ghi nhận đã thay đổi ở cửa sổ khác. Mở lại sơ đồ.");
                var fdiMoi=new HashSet<Integer>();moi.forEach(r->fdiMoi.add(r.soRangFDI()));
                for(var cu:banDau)if(!fdiMoi.contains(cu.soRangFDI()))dao.bo(c,ma,cu.soRangFDI());
                dao.luu(c,ma,p.getNhaSi().getMaNV(),moi.stream().filter(r->!banDau.contains(r)).toList());
                var ds=dao.lay(c,ma);c.commit();return ds;
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
    public Set<Integer> lienKet(String maPhieu,String maCT) throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()) {
            kham.kiemTraPhieu(c,maPhieu,false);
            if(new ChiTietPhieuKhamDAO().layTheoPhieu(c,maPhieu).stream().noneMatch(d->d.getMaCTPK().equals(maCT)))throw new SecurityException("Dịch vụ không thuộc phiếu được xem.");
            return dao.layLienKet(c,maCT);
        }
    }
    public List<TinhTrangRang> luu(String ma,List<TinhTrangRang> ds,String maCT,boolean boLienKet) throws SQLException,IOException {
        kiemTra(ds);
        try(var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                var p=kham.khoaPhieuDangKham(c,ma);
                kham.kiemTraTrongCa(c,p);
                dao.luu(c,ma,p.getNhaSi().getMaNV(),ds);
                if(maCT!=null) {
                    if(new ChiTietPhieuKhamDAO().layTheoPhieu(c,ma).stream().noneMatch(d->d.getMaCTPK().equals(maCT))) throw new IllegalArgumentException("Dịch vụ không thuộc phiếu.");
                    Set<Integer> rang=new TreeSet<>();
                    if(!boLienKet)ds.forEach(d->rang.add(d.soRangFDI()));
                    dao.lienKet(c,maCT,rang);
                }
                var ketQua=dao.lay(c,ma);
                c.commit();
                return ketQua;
            }
            catch(SQLException|RuntimeException e){
                c.rollback();
                throw e;
            }
        }
    }
}
