package iuh.se.nhom19.dao.phacdo;

import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DonViDieuTri;
import iuh.se.nhom19.entity.phacdo.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;

public class DonViDieuTriDAO {
    public static final String SQL = "18_THU_THEO_DICH_VU.sql";

    public static boolean coLuocDo(Connection c) throws SQLException {
        return GiaoDichDAO.coCot(c,"KeHoachDieuTri","thuTheoDichVu");
    }

    public static boolean thuTheoDichVu(Connection c,String ma) throws SQLException {
        return ma!=null&&coLuocDo(c)&&!LenhDAO.doc(c,
                "SELECT maKHDT FROM dbo.KeHoachDieuTri WHERE maKHDT=? AND thuTheoDichVu=1",r->r.getString(1),ma).isEmpty();
    }

    private static final String THONG_TIN = """
            SELECT u.*,d.thuTu AS thuTuDot, COALESCE(b.thuTu,0) AS thuTuBuoi,b.maBuoi AS idBuoi,
                   h.trangThai AS trangThaiHoaDon,
                   (SELECT TOP 1 kq.ketQua FROM dbo.KetQuaDonViDieuTri kq
                    JOIN dbo.PhieuKham p ON p.maPhieuKham=kq.maPhieuKham
                    WHERE kq.maDonVi=u.maDonVi AND kq.ketQua IN ('DANG_LAM','HOAN_THANH')
                    ORDER BY p.thoiDiemTiepNhan DESC,p.maPhieuKham DESC) AS ketQuaGanNhat
            FROM dbo.DonViDieuTri u JOIN dbo.DotDieuTri d ON d.maDot=u.maDot
            LEFT JOIN dbo.KhoanThuKeHoach q ON q.maDonVi=u.maDonVi
            LEFT JOIN dbo.ChiTietHoaDonKeHoach ct ON ct.maKhoanThu=q.maKhoanThu
            LEFT JOIN dbo.HoaDon h ON h.maHD=ct.maHD
            """;

    public List<DonViDieuTri> theoPhieu(Connection c,String maPhieu) throws SQLException {
        if(!coLuocDo(c))return List.of();
        return doc(c,THONG_TIN+"""
                JOIN dbo.BuoiDieuTriDonVi x ON x.maDonVi=u.maDonVi
                JOIN dbo.BuoiDieuTri b ON b.maBuoi=x.maBuoi
                WHERE b.maPhieuKham=? ORDER BY d.thuTu,u.maDV,u.rang
                """,maPhieu);
    }

    public record KetQuaLichSu(String ten,int rang,String phamVi,BigDecimal gia,DonViDieuTri.KetQua ketQua) {}

    public List<KetQuaLichSu> ketQuaTheoPhieu(Connection c,String maPhieu)throws SQLException {
        if(!coLuocDo(c))return List.of();
        return LenhDAO.doc(c,"""
                SELECT d.ten,d.rang,d.phamVi,d.soTien,k.ketQua
                FROM dbo.KetQuaDonViDieuTri k JOIN dbo.DonViDieuTri d ON k.maDonVi=d.maDonVi
                WHERE k.maPhieuKham=? AND k.ketQua IN ('DANG_LAM','HOAN_THANH','THEO_DOI')
                ORDER BY d.maDV,d.rang
                """,r->new KetQuaLichSu(r.getString(1),r.getInt(2),r.getString(3),r.getBigDecimal(4),
                DonViDieuTri.KetQua.valueOf(r.getString(5))),maPhieu);
    }

    public List<DonViDieuTri> theoPhacDo(Connection c,String ma) throws SQLException {
        if(!coLuocDo(c))return List.of();
        return doc(c,THONG_TIN+"""
                LEFT JOIN dbo.BuoiDieuTri b ON b.maBuoi=u.maBuoiDuKien
                WHERE d.maKHDT=? ORDER BY d.thuTu,u.maDV,u.rang
                """,ma);
    }

    public java.util.Map<String,List<DonViDieuTri>> theoCacBuoiPhacDo(Connection c,String ma) throws SQLException {
        var ketQua=new java.util.LinkedHashMap<String,List<DonViDieuTri>>();
        if(!coLuocDo(c))return ketQua;
        LenhDAO.doc(c,THONG_TIN+"""
                JOIN dbo.BuoiDieuTriDonVi x ON x.maDonVi=u.maDonVi
                JOIN dbo.BuoiDieuTri b ON b.maBuoi=x.maBuoi
                WHERE d.maKHDT=? ORDER BY b.thuTu,u.maDV,u.rang
                """,r->{
            ketQua.computeIfAbsent(r.getString("idBuoi"),id->new java.util.ArrayList<>()).add(docDonVi(r));
            return true;
        },ma);
        return ketQua;
    }

    public List<DonViDieuTri> theoBuoi(Connection c,String maBuoi) throws SQLException {
        if(!coLuocDo(c))return List.of();
        return doc(c,THONG_TIN+"""
                JOIN dbo.BuoiDieuTriDonVi x ON x.maDonVi=u.maDonVi
                JOIN dbo.BuoiDieuTri b ON b.maBuoi=x.maBuoi
                WHERE b.maBuoi=? ORDER BY u.maDV,u.rang
                """,maBuoi);
    }

    private List<DonViDieuTri> doc(Connection c,String sql,String ma) throws SQLException {
        return LenhDAO.doc(c,sql,DonViDieuTriDAO::docDonVi,ma);
    }

    private static DonViDieuTri docDonVi(java.sql.ResultSet r)throws SQLException {
        return new DonViDieuTri(r.getString("maDonVi"),r.getString("maDot"),r.getString("maDV"),
                r.getInt("rang"),r.getString("ten"),r.getString("phamVi"),r.getBigDecimal("soTien"),
                r.getString("maBuoiDuKien"),r.getString("maPhieuHoanThanh"),r.getString("ketQuaGanNhat"),
                r.getString("trangThaiHoaDon"),r.getInt("thuTuDot"),r.getInt("thuTuBuoi"));
    }

    public void taoTheoBaoGia(Connection c,DotDieuTri dot) throws SQLException {
        for(var dong:dot.getBaoGia()) {
            var buoi=dot.getCacBuoi().stream().filter(b->b.dichVu().contains(dong.maDV())).toList();
            themDong(c,dot.getMaDot(),dong,buoi);
        }
    }

    public void themDong(Connection c,String maDot,DongBaoGiaDieuTri dong,List<BuoiDieuTri> cacBuoi) throws SQLException {
        if(cacBuoi.isEmpty())throw new IllegalArgumentException("Chưa phân bổ dịch vụ "+dong.ten()+" vào buổi.");
        var rang=dong.tinhTheoRang()?dong.rang().stream().sorted().toList():List.of(0);
        if(rang.isEmpty())throw new IllegalArgumentException("Chọn răng cho "+dong.ten()+".");
        for(int n:rang) {
            var gia=n==0?dong.thanhTien():dong.giaRang().getOrDefault(n,dong.donGia());
            if(gia==null)throw new IllegalArgumentException("Chưa cấu hình giá cho "+dong.ten()+".");
            String ma=taoMa("DVU");
            var duKien=cacBuoi.stream().filter(b->b.coPhamVi(dong.maDV(),n)).toList();
            if(duKien.isEmpty())throw new IllegalArgumentException("Còn phạm vi chưa phân bổ buổi của "+dong.ten()+".");
            var buoiChot=duKien.stream().filter(b->b.phamVi().stream().anyMatch(pv->
                    pv.maDV().equals(dong.maDV())&&pv.rang()==n&&pv.duKienHoanThanh())).toList();
            if(buoiChot.size()>1)throw new IllegalArgumentException("Chọn một buổi dự kiến hoàn thành cho mỗi dịch vụ hoặc răng.");
            String xong=buoiChot.isEmpty()?(BuoiDieuTriDAO.coTheoDoi(c)?null:duKien.getLast().maBuoi()):buoiChot.getFirst().maBuoi();
            LenhDAO.ghi(c,"""
                    INSERT dbo.DonViDieuTri(maDonVi,maDot,maDV,rang,ten,phamVi,soTien,maBuoiDuKien)
                    VALUES(?,?,?,?,?,?,?,?)
                    """,ma,maDot,dong.maDV(),n,dong.ten(),n==0?dong.hienThiPhamVi():null,gia,xong);
            for(var b:duKien)ganBuoi(c,ma,b.maBuoi());
        }
    }

    public boolean coTheBoDong(Connection c,String maDot,String maBuoi,String maDV)throws SQLException {
        String theoDoi=BuoiDieuTriDAO.coTheoDoi(c)?"""
                 OR EXISTS(SELECT 1 FROM dbo.BuoiDieuTriTheoDoi t JOIN dbo.BuoiDieuTri b ON b.maBuoi=t.maBuoi
                     WHERE b.maDot=u.maDot AND t.maDV=u.maDV)
                """:"";
        return !LenhDAO.doc(c,"""
                SELECT u.maDonVi FROM dbo.DonViDieuTri u
                WHERE u.maDot=? AND u.maDV=? AND EXISTS(
                    SELECT 1 FROM dbo.BuoiDieuTriDonVi x WHERE x.maDonVi=u.maDonVi AND x.maBuoi=?)
                """,r->r.getString(1),maDot,maDV,maBuoi).isEmpty()
                &&LenhDAO.doc(c,"""
                SELECT u.maDonVi FROM dbo.DonViDieuTri u
                WHERE u.maDot=? AND u.maDV=? AND (
                    u.maPhieuHoanThanh IS NOT NULL
                    OR EXISTS(SELECT 1 FROM dbo.KetQuaDonViDieuTri k WHERE k.maDonVi=u.maDonVi)
                    OR EXISTS(SELECT 1 FROM dbo.KhoanThuKeHoach q WHERE q.maDonVi=u.maDonVi)
                    OR EXISTS(SELECT 1 FROM dbo.BuoiDieuTriDonVi x WHERE x.maDonVi=u.maDonVi AND x.maBuoi<>?)
                    %s)
                """.formatted(theoDoi),r->r.getString(1),maDot,maDV,maBuoi).isEmpty();
    }

    public void boDongChuaThucHien(Connection c,String maDot,String maBuoi,String maDV)throws SQLException {
        LenhDAO.ghi(c,"""
                DELETE x FROM dbo.BuoiDieuTriDonVi x JOIN dbo.DonViDieuTri u ON u.maDonVi=x.maDonVi
                WHERE x.maBuoi=? AND u.maDot=? AND u.maDV=?
                """,maBuoi,maDot,maDV);
        LenhDAO.ghi(c,"DELETE dbo.BuoiDieuTriPhamVi WHERE maBuoi=? AND maDV=?",maBuoi,maDV);
        LenhDAO.ghi(c,"DELETE dbo.BuoiDieuTriDichVu WHERE maBuoi=? AND maDV=?",maBuoi,maDV);
        LenhDAO.ghi(c,"DELETE dbo.DonViDieuTri WHERE maDot=? AND maDV=?",maDot,maDV);
        LenhDAO.ghi(c,"DELETE dbo.DotBaoGiaRang WHERE maDot=? AND maDV=?",maDot,maDV);
        LenhDAO.ghi(c,"DELETE dbo.DotDieuTriDichVu WHERE maDot=? AND maDV=?",maDot,maDV);
    }

    public void ganBuoi(Connection c,String donVi,String buoi)throws SQLException {
        LenhDAO.ghi(c,"INSERT dbo.BuoiDieuTriDonVi(maBuoi,maDonVi) VALUES(?,?)",buoi,donVi);
    }

    public void hoanSangBuoi(Connection c,DonViDieuTri dv,String nguon,String dich)throws SQLException {
        if(LenhDAO.ghi(c,"DELETE dbo.BuoiDieuTriDonVi WHERE maBuoi=? AND maDonVi=?",nguon,dv.ma())!=1)
            throw new IllegalArgumentException("Dịch vụ vừa được chuyển buổi.");
        LenhDAO.ghi(c,"""
                INSERT dbo.BuoiDieuTriDichVu(maBuoi,maDV) SELECT ?,?
                WHERE NOT EXISTS(SELECT 1 FROM dbo.BuoiDieuTriDichVu WHERE maBuoi=? AND maDV=?)
                """,dich,dv.maDV(),dich,dv.maDV());
        LenhDAO.ghi(c,"""
                INSERT dbo.BuoiDieuTriDonVi(maBuoi,maDonVi) SELECT ?,?
                WHERE NOT EXISTS(SELECT 1 FROM dbo.BuoiDieuTriDonVi WHERE maBuoi=? AND maDonVi=?)
                """,dich,dv.ma(),dich,dv.ma());
        LenhDAO.ghi(c,"UPDATE dbo.DonViDieuTri SET maBuoiDuKien=? WHERE maDonVi=? AND maBuoiDuKien=?",
                dich,dv.ma(),nguon);
        for(String ma:List.of(nguon,dich)){
            LenhDAO.ghi(c,"DELETE dbo.BuoiDieuTriPhamVi WHERE maBuoi=? AND maDV=?",ma,dv.maDV());
            LenhDAO.ghi(c,"""
                    INSERT dbo.BuoiDieuTriPhamVi(maBuoi,maDV,rang,duKienHoanThanh)
                    SELECT x.maBuoi,u.maDV,u.rang,CASE WHEN u.maBuoiDuKien=x.maBuoi THEN 1 ELSE 0 END
                    FROM dbo.BuoiDieuTriDonVi x JOIN dbo.DonViDieuTri u ON x.maDonVi=u.maDonVi
                    WHERE x.maBuoi=? AND u.maDV=?
                    """,ma,dv.maDV());
        }
        LenhDAO.ghi(c,"""
                DELETE dbo.BuoiDieuTriDichVu WHERE maBuoi=? AND maDV=?
                AND NOT EXISTS(SELECT 1 FROM dbo.BuoiDieuTriPhamVi WHERE maBuoi=? AND maDV=?)
                """,nguon,dv.maDV(),nguon,dv.maDV());
    }

    public void ghiKetQua(Connection c,String maPhieu,Map<DonViDieuTri,DonViDieuTri.KetQua> ketQua,LocalDate ngay,
                         boolean hoaDonTong) throws SQLException {
        for(var muc:ketQua.entrySet()) {
            var u=muc.getKey();
            var tt=muc.getValue();
            LenhDAO.ghi(c,"INSERT dbo.KetQuaDonViDieuTri(maDonVi,maPhieuKham,ketQua) VALUES(?,?,?)",u.ma(),maPhieu,tt);
            if(tt!=DonViDieuTri.KetQua.HOAN_THANH)continue;
            if(LenhDAO.ghi(c,"UPDATE dbo.DonViDieuTri SET maPhieuHoanThanh=? WHERE maDonVi=? AND maPhieuHoanThanh IS NULL",
                    maPhieu,u.ma())!=1)throw new IllegalArgumentException("Dịch vụ đã được xác nhận hoàn thành ở lượt khác.");
            if(!hoaDonTong&&u.soTien().signum()>0)LenhDAO.ghi(c,"""
                    INSERT dbo.KhoanThuKeHoach(maKhoanThu,maKHDT,maDotDieuTri,thuTu,ten,soTien,ngayDuKien,maDonVi)
                    SELECT ?,d.maKHDT,d.maDot,
                           COALESCE((SELECT MAX(thuTu) FROM dbo.KhoanThuKeHoach WHERE maKHDT=d.maKHDT),0)+1,
                           ?,?,?,u.maDonVi
                    FROM dbo.DonViDieuTri u JOIN dbo.DotDieuTri d ON d.maDot=u.maDot
                    WHERE u.maDonVi=?
                    """,taoMa("KT"),u.ten(),u.soTien(),ngay,u.ma());
        }
    }

    private static String taoMa(String prefix) { return prefix+UUID.randomUUID().toString().replace("-",""); }
}
