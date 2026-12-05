package iuh.se.nhom19.dao.phacdo;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;

public class BuoiDieuTriDAO {
    public static final String SQL_THEO_DOI="19_THEO_DOI_BUOI_DIEU_TRI.sql";

    public static boolean coTheoDoi(Connection c)throws SQLException {
        return GiaoDichDAO.coCot(c,"BuoiDieuTri","noiDungTheoDoi");
    }

    public void ganLichHen(Connection c,String maBuoi,String maLich) throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.LichHen SET maBuoiDieuTri=? WHERE maLH=?",maBuoi,maLich)!=1)
            throw new SQLException("Lịch hẹn không còn tồn tại để liên kết buổi.");
    }
    public static boolean coBuoi(Connection c)throws SQLException {
        return GiaoDichDAO.coCot(c,"BuoiDieuTri","maBuoi");
    }

    private List<BuoiDieuTri> doc(Connection c,String dieuKien,String ma)throws SQLException {
        boolean coTheoDoi=coTheoDoi(c);
        var ds=LenhDAO.doc(c,"""
                SELECT b.*,p.trangThaiKham,h.maLH,h.ngayHen,h.gioBatDau,h.trangThai,dx.trangThai AS trangThaiYeuCau
                FROM dbo.BuoiDieuTri b LEFT JOIN dbo.PhieuKham p ON p.maPhieuKham=b.maPhieuKham
                LEFT JOIN dbo.DeXuatTaiKham dx ON dx.maBuoi=b.maBuoi AND dx.trangThai<>'DA_HUY'
                OUTER APPLY (SELECT TOP 1 l.maLH,l.ngayHen,l.gioBatDau,l.trangThai FROM dbo.LichHen l
                    WHERE l.maBuoiDieuTri=b.maBuoi
                    ORDER BY CASE WHEN l.trangThai='DA_HUY' THEN 1 ELSE 0 END,l.ngayHen DESC,l.gioBatDau DESC,l.maLH DESC) h
                """+dieuKien+" ORDER BY b.thuTu",r->new BuoiDieuTri(r.getString("maBuoi"),r.getString("maDot"),
                r.getInt("thuTu"), r.getString("ten"),r.getString("noiDung"),List.of(),r.getInt("thoiLuong"),
                r.getObject("tuNgay",LocalDate.class),r.getObject("denNgay",LocalDate.class),r.getString("ghiChu"),
                r.getBoolean("ganPhieuKhoiTao"),r.getString("maPhieuKham"),r.getString("trangThaiKham"),
                r.getString("maLH"),r.getObject("ngayHen",LocalDate.class),r.getObject("gioBatDau",LocalTime.class),
                r.getString("trangThai"),r.getString("trangThaiYeuCau"),List.of(),coTheoDoi?docTheoDoi(r):null),ma);
        var ketQua=new ArrayList<BuoiDieuTri>();
        boolean coPhamVi=DonViDieuTriDAO.coLuocDo(c);
        for(var b:ds){
            var dv=LenhDAO.doc(c,"SELECT maDV FROM dbo.BuoiDieuTriDichVu WHERE maBuoi=? ORDER BY maDV",
                    r->r.getString(1),b.maBuoi());
            var phamVi=coPhamVi?LenhDAO.doc(c,"SELECT maDV,rang,duKienHoanThanh FROM dbo.BuoiDieuTriPhamVi WHERE maBuoi=?",
                    r->new BuoiDieuTri.PhamVi(r.getString(1),r.getInt(2),r.getBoolean(3)),b.maBuoi()):List.<BuoiDieuTri.PhamVi>of();
            var theoDoi=b.theoDoi();
            if(theoDoi!=null){
                var thamChieu=LenhDAO.doc(c,"""
                        SELECT t.maDV,t.rang,d.tenDV FROM dbo.BuoiDieuTriTheoDoi t JOIN dbo.DichVu d ON d.maDV=t.maDV
                        WHERE t.maBuoi=? ORDER BY t.maDV,t.rang
                        """,r->new BuoiDieuTri.ThamChieu(r.getString(1),r.getInt(2),r.getString(3)),b.maBuoi());
                theoDoi=new BuoiDieuTri.TheoDoi(theoDoi.noiDung(),thamChieu,theoDoi.ketQua());
            }
            ketQua.add(new BuoiDieuTri(b.maBuoi(),b.maDot(),b.thuTu(),b.ten(),b.noiDung(),dv,b.thoiLuong(),b.tuNgay(),
                    b.denNgay(),b.ghiChu(),b.ganPhieuKhoiTao(),b.maPhieuKham(),b.trangThaiKham(),b.maLH(),b.ngayHen(),
                    b.gioHen(),b.trangThaiLich(),b.trangThaiYeuCau(),phamVi,theoDoi));
        }
        return ketQua;
    }

    private BuoiDieuTri.TheoDoi docTheoDoi(java.sql.ResultSet r)throws SQLException {
        String noiDung=r.getString("noiDungTheoDoi");
        if(noiDung==null)return null;
        boolean daKiemTra=r.getBoolean("daKiemTra");
        var ketQua=r.wasNull()?null:new BuoiDieuTri.KetQuaTheoDoi(daKiemTra,r.getString("ketQuaTheoDoi"));
        return new BuoiDieuTri.TheoDoi(noiDung,List.of(),ketQua);
    }

    public List<BuoiDieuTri> theoDot(Connection c,String maDot)throws SQLException {
        return coBuoi(c)?doc(c,"WHERE b.maDot=?",maDot):List.of();
    }

    public BuoiDieuTri tim(Connection c,String ma)throws SQLException {
        return ma==null||!coBuoi(c)?null:doc(c,"WHERE b.maBuoi=?",ma).stream().findFirst().orElse(null);
    }

    public BuoiDieuTri theoPhieu(Connection c,String ma)throws SQLException {
        return !coBuoi(c)?null:doc(c,"WHERE b.maPhieuKham=?",ma).stream().findFirst().orElse(null);
    }

    public void them(Connection c,String maDot,List<BuoiDieuTri> ds)throws SQLException {
        int i=0;
        boolean coPhamVi=DonViDieuTriDAO.coLuocDo(c);
        for(var b:ds){
            themMot(c,maDot,++i,b,coPhamVi);
        }
    }

    public String themMot(Connection c,String maDot,int stt,BuoiDieuTri b,boolean coPhamVi)throws SQLException {
        var id="BU"+UUID.randomUUID().toString().replace("-","");
        themBuoi(c,id,maDot,stt,b);
        luuPhamVi(c,id,b,coPhamVi);
        return id;
    }

    public void suaTuongLai(Connection c,BuoiDieuTri b,List<iuh.se.nhom19.entity.phacdo.DonViDieuTri> donVi)throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.BuoiDieuTri SET ten=?,thoiLuong=?,tuNgay=?,denNgay=?,ghiChu=?
                WHERE maBuoi=? AND maPhieuKham IS NULL
                """,b.ten(),b.thoiLuong(),b.tuNgay(),b.denNgay(),b.ghiChu(),b.maBuoi())!=1)
            throw new IllegalArgumentException("Buổi điều trị đã được sử dụng.");
        var id=b.maBuoi();
        LenhDAO.ghi(c,"UPDATE dbo.DonViDieuTri SET maBuoiDuKien=NULL WHERE maBuoiDuKien=? AND maPhieuHoanThanh IS NULL",id);
        LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTriDonVi WHERE maBuoi=?",id);
        LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTriTheoDoi WHERE maBuoi=?",id);
        LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTriPhamVi WHERE maBuoi=?",id);
        LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTriDichVu WHERE maBuoi=?",id);
        luuPhamVi(c,id,b,true);
        var dao=new DonViDieuTriDAO();
        for(var u:donVi)if(b.coPhamVi(u.maDV(),u.rang()))dao.ganBuoi(c,u.ma(),id);
    }

    void capNhatBanNhap(Connection c,String maDot,List<BuoiDieuTri> ds)throws SQLException {
        var cu=LenhDAO.doc(c,"SELECT maBuoi,thuTu FROM dbo.BuoiDieuTri WHERE maDot=? ORDER BY thuTu",
                r->new IdBuoi(r.getString(1),r.getInt(2)),maDot);
        var ids=new HashSet<>(cu.stream().map(IdBuoi::ma).toList());
        var giu=new HashSet<String>();
        for(var b:ds)if(b.maBuoi()!=null&&(!ids.contains(b.maBuoi())||!giu.add(b.maBuoi())))
            throw new IllegalArgumentException("Buổi không thuộc đợt hoặc xuất hiện nhiều lần.");
        boolean coPhamVi=DonViDieuTriDAO.coLuocDo(c);
        for(var b:cu){
            if(coTheoDoi(c))LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTriTheoDoi WHERE maBuoi=?",b.ma());
            if(coPhamVi)LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTriPhamVi WHERE maBuoi=?",b.ma());
            LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTriDichVu WHERE maBuoi=?",b.ma());
            if(!giu.contains(b.ma()))LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTri WHERE maBuoi=? AND maPhieuKham IS NULL",b.ma());
        }
        if(!giu.isEmpty())LenhDAO.ghi(c,"UPDATE dbo.BuoiDieuTri SET thuTu=thuTu+? WHERE maDot=?",
                cu.getLast().thuTu()+ds.size(),maDot);
        int i=0;
        for(var b:ds){
            int stt=++i;
            String id=b.maBuoi();
            if(id==null){
                id="BU"+UUID.randomUUID().toString().replace("-","");
                themBuoi(c,id,maDot,stt,b);
            }else if(LenhDAO.ghi(c,"""
                    UPDATE dbo.BuoiDieuTri SET thuTu=?,ten=?,noiDung=?,thoiLuong=?,tuNgay=?,denNgay=?,ghiChu=?,ganPhieuKhoiTao=?
                    WHERE maBuoi=? AND maDot=? AND maPhieuKham IS NULL
                    """,stt,b.ten().trim(),b.noiDung(),b.thoiLuong(),b.tuNgay(),b.denNgay(),b.ghiChu(),b.ganPhieuKhoiTao(),id,maDot)!=1)
                throw new IllegalArgumentException("Buổi điều trị đã được liên kết phiếu khám.");
            luuPhamVi(c,id,b,coPhamVi);
        }
    }

    private record IdBuoi(String ma,int thuTu) {}

    private void themBuoi(Connection c,String id,String maDot,int stt,BuoiDieuTri b)throws SQLException {
        LenhDAO.ghi(c,"""
                INSERT dbo.BuoiDieuTri(maBuoi,maDot,thuTu,ten,noiDung,thoiLuong,tuNgay,denNgay,ghiChu,ganPhieuKhoiTao)
                VALUES(?,?,?,?,?,?,?,?,?,?)
                """,id,maDot,stt,b.ten().trim(),b.noiDung(),b.thoiLuong(),b.tuNgay(),b.denNgay(),b.ghiChu(),b.ganPhieuKhoiTao());
    }

    private void luuPhamVi(Connection c,String id,BuoiDieuTri b,boolean coPhamVi)throws SQLException {
        for(String dv:b.dichVu())LenhDAO.ghi(c,"INSERT dbo.BuoiDieuTriDichVu(maBuoi,maDV) VALUES(?,?)",id,dv);
        if(coPhamVi)for(var pv:b.phamVi())LenhDAO.ghi(c,
                "INSERT dbo.BuoiDieuTriPhamVi(maBuoi,maDV,rang,duKienHoanThanh) VALUES(?,?,?,?)",
                id,pv.maDV(),pv.rang(),pv.duKienHoanThanh());
        if(b.theoDoi()!=null)LenhDAO.canBang(c,"BuoiDieuTri","noiDungTheoDoi",SQL_THEO_DOI);
        if(coTheoDoi(c)){
            LenhDAO.ghi(c,"UPDATE dbo.BuoiDieuTri SET noiDungTheoDoi=? WHERE maBuoi=?",
                    b.theoDoi()==null?null:b.theoDoi().noiDung(),id);
            if(b.theoDoi()!=null)for(var ref:b.theoDoi().thamChieu())LenhDAO.ghi(c,
                    "INSERT dbo.BuoiDieuTriTheoDoi(maBuoi,maDV,rang) VALUES(?,?,?)",id,ref.maDV(),ref.rang());
        }
    }

    public void luuKetQuaTheoDoi(Connection c,String maPhieu,BuoiDieuTri.KetQuaTheoDoi ketQua)throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.BuoiDieuTri SET daKiemTra=?,ketQuaTheoDoi=? WHERE maPhieuKham=?
                    AND noiDungTheoDoi IS NOT NULL AND daKiemTra IS NULL
                """,ketQua.daKiemTra(),ketQua.ghiNhan(),maPhieu)!=1)
            throw new IllegalArgumentException("Kết quả theo dõi đã được lưu hoặc buổi vừa thay đổi.");
    }

    public void ganPhieu(Connection c,String maBuoi,String maPhieu)throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.BuoiDieuTri SET maPhieuKham=? WHERE maBuoi=? AND (maPhieuKham IS NULL OR maPhieuKham=?)
                """,maPhieu,maBuoi,maPhieu)!=1)
            throw new IllegalArgumentException("Buổi điều trị đã liên kết phiếu khác.");
    }

    public void capNhatNgayDuKien(Connection c,String maBuoi,LocalDate ngay)throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.BuoiDieuTri SET tuNgay=?,denNgay=NULL WHERE maBuoi=? AND maPhieuKham IS NULL",
                ngay,maBuoi)!=1)
            throw new IllegalArgumentException("Chỉ đổi ngày dự kiến của buổi chưa tiếp nhận.");
    }
}
