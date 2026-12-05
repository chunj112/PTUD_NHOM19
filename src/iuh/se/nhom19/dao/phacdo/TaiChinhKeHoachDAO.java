package iuh.se.nhom19.dao.phacdo;
import java.sql.*;
import java.util.*;
import java.time.LocalDate;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.phacdo.KhoanThuKeHoach;
import iuh.se.nhom19.entity.phacdo.SoDuKeHoach;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.dao.thanhtoan.HoaDonDAO;
public class TaiChinhKeHoachDAO {
    /** Các ứng viên của bộ lọc Chưa lập hóa đơn, đối chiếu cùng quy tắc denHan và choChotGia. */
    public long demChoLapHoaDon(Connection c)throws SQLException {
        return LenhDAO.doc(c,"""
                WITH UngVien AS (
                    SELECT p.maPhieuKham,p.maBN,k.maKHDT,d.maDot,d.maPhieuKhamThucHien,
                        d.trangThai AS trangThaiDot,k.thuTheoDichVu,k.thuTheoHoaDonTong,
                        k.tinhTheoDonVi,k.tongGiaTriThoaThuan
                    FROM dbo.PhieuKham p
                    LEFT JOIN dbo.DotDieuTriPhieuKham x ON x.maPhieuKham=p.maPhieuKham
                    LEFT JOIN dbo.DotDieuTri d ON d.maDot=x.maDot
                    LEFT JOIN dbo.KeHoachDieuTri k ON k.maKHDT=d.maKHDT
                    WHERE p.trangThaiKham='DA_KHAM'
                        AND NOT EXISTS(SELECT 1 FROM dbo.HoaDon h WHERE h.maPhieuKham=p.maPhieuKham)
                ), XetGia AS (
                    SELECT p.*,CASE WHEN p.trangThaiDot='HOAN_THANH'
                         AND p.maPhieuKhamThucHien=p.maPhieuKham
                         AND p.thuTheoDichVu=0 AND p.thuTheoHoaDonTong=0 THEN 1 ELSE 0 END AS chotDot,
                         CASE WHEN p.tongGiaTriThoaThuan>0
                          AND p.tongGiaTriThoaThuan=(SELECT SUM(q.soTien) FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=p.maKHDT)
                          AND NOT EXISTS(SELECT 1 FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=p.maKHDT
                              AND NOT EXISTS(SELECT 1 FROM dbo.DotDieuTri d WHERE d.maKHDT=p.maKHDT AND d.maDot=q.maDotDieuTri
                                  AND d.trangThai<>'BO_QUA' AND d.choXacNhanPhatSinh=0))
                          AND NOT EXISTS(SELECT 1 FROM dbo.DotDieuTri d WHERE d.maKHDT=p.maKHDT
                              AND d.trangThai<>'BO_QUA' AND d.choXacNhanPhatSinh=0
                              AND (SELECT COUNT(*) FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=p.maKHDT
                                      AND q.maDotDieuTri=d.maDot)<>CASE WHEN p.tinhTheoDonVi=1 AND d.chiPhiDuKien=0 THEN 0 ELSE 1 END)
                          THEN 1 ELSE 0 END AS duGia
                    FROM UngVien p
                ), ChoLapLuot AS (
                    SELECT DISTINCT p.maPhieuKham FROM XetGia p
                    WHERE (p.chotDot=0 OR p.duGia=1)
                      AND (EXISTS(SELECT 1 FROM dbo.ChiTietPhieuKham ct WHERE ct.maPhieuKham=p.maPhieuKham
                              AND ct.daThucHien=1 AND ct.maKHDTBaoGom IS NULL AND ct.soLuong*ct.donGiaApDung>0)
                        OR (p.chotDot=1 AND EXISTS(SELECT 1 FROM dbo.KhoanThuKeHoach q
                            WHERE q.maKHDT=p.maKHDT AND q.maDotDieuTri=p.maDot AND NOT EXISTS(
                                SELECT 1 FROM dbo.ChiTietHoaDonKeHoach h WHERE h.maKhoanThu=q.maKhoanThu)))
                        OR (p.thuTheoHoaDonTong=0 AND p.thuTheoDichVu=1 AND EXISTS(
                            SELECT 1 FROM dbo.KhoanThuKeHoach q JOIN dbo.DonViDieuTri u ON u.maDonVi=q.maDonVi
                              JOIN dbo.KeHoachDieuTri k ON k.maKHDT=q.maKHDT
                            WHERE u.maPhieuHoanThanh=p.maPhieuKham AND k.maBN=p.maBN AND k.thuTheoDichVu=1
                              AND k.tongGiaTriThoaThuan IS NOT NULL AND NOT EXISTS(
                                SELECT 1 FROM dbo.ChiTietHoaDonKeHoach h WHERE h.maKhoanThu=q.maKhoanThu))))
                ), ChoLapPhacDo AS (
                    SELECT k.maKHDT FROM dbo.KeHoachDieuTri k
                    WHERE k.thuTheoHoaDonTong=1 AND k.tongGiaTriThoaThuan>0
                      AND k.trangThai IN ('DANG_THUC_HIEN','TAM_DUNG','HOAN_THANH')
                      AND NOT EXISTS(SELECT 1 FROM dbo.HoaDon h WHERE h.maKHDT=k.maKHDT)
                      AND EXISTS(SELECT 1 FROM dbo.DonViDieuTri u JOIN dbo.DotDieuTri d ON d.maDot=u.maDot
                              WHERE d.maKHDT=k.maKHDT AND u.soTien>0)
                )
                SELECT (SELECT COUNT_BIG(*) FROM ChoLapLuot)+(SELECT COUNT_BIG(*) FROM ChoLapPhacDo)
                """,r->r.getLong(1)).getFirst();
    }

    public String trangThaiKeHoach(Connection c,String ma)throws SQLException {
        var ds=LenhDAO.doc(c,"SELECT trangThai FROM dbo.KeHoachDieuTri WHERE maKHDT=?",r->r.getString(1),ma);
        return ds.isEmpty()?null:ds.get(0);
    }
    public boolean goiDuocApDung(Connection c,String ma,String bn)throws SQLException {
        return !LenhDAO.doc(c,"SELECT maKHDT FROM dbo.KeHoachDieuTri WHERE maKHDT=? AND maBN=? AND tongGiaTriThoaThuan IS NOT NULL AND trangThai='DANG_THUC_HIEN'",r->r.getString(1),ma,bn).isEmpty();
    }
    public List<SoDuKeHoach> soDu(Connection c,String bn)throws SQLException {
        LenhDAO.canBang(c,"KeHoachDieuTri","tongGiaTriThoaThuan","11_THANH_TOAN_PHAC_DO.sql");
        boolean moi=HoaDonDAO.coHoaDonTong(c);
        String daThuTong=moi?"""
                + COALESCE((SELECT SUM(t.soTien) FROM dbo.ThanhToan t JOIN dbo.HoaDon hd ON hd.maHD=t.maHD
                  WHERE hd.maKHDT=k.maKHDT AND t.trangThaiThanhToan='DA_THANH_TOAN'),0)
                """:"";
        String trangThaiHD=moi?", k.thuTheoHoaDonTong,hdTong.trangThai,hdTong.maHD":",CAST(0 AS bit),CAST(NULL AS varchar(25)),CAST(NULL AS varchar(20))";
        String lienKetHD=moi?" LEFT JOIN dbo.HoaDon hdTong ON hdTong.maKHDT=k.maKHDT":"";
        return LenhDAO.doc(c,"""
            SELECT k.maKHDT,k.ten,k.tongGiaTriThoaThuan,
             COALESCE((SELECT SUM(q.soTien) FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=k.maKHDT),0) AS phanBo,
             COALESCE((SELECT SUM(ct.donGiaApDung) FROM dbo.ChiTietHoaDonKeHoach ct
              JOIN dbo.KhoanThuKeHoach q ON q.maKhoanThu=ct.maKhoanThu
              JOIN dbo.HoaDon h ON h.maHD=ct.maHD
              WHERE q.maKHDT=k.maKHDT AND h.trangThai='DA_THANH_TOAN'
              AND EXISTS(SELECT 1 FROM dbo.ThanhToan t WHERE t.maHD=h.maHD AND t.trangThaiThanhToan='DA_THANH_TOAN')),0)
            """+daThuTong+"""
             AS daThu
            """+trangThaiHD+" FROM dbo.KeHoachDieuTri k"+lienKetHD+" WHERE k.maBN=? ORDER BY k.ngayLap DESC",r->{
                String tt=r.getString(7);
                return new SoDuKeHoach(r.getString(1),r.getString(2),r.getBigDecimal(3),r.getBigDecimal(4),
                        r.getBigDecimal(5),r.getBoolean(6),tt==null?null:TrangThaiHoaDon.valueOf(tt),r.getString(8));
            },bn);
    }
    public List<KhoanThuKeHoach> cacKhoan(Connection c,String ma)throws SQLException {
        boolean v=DonViDieuTriDAO.coLuocDo(c);
        String phamVi=v?",CASE WHEN u.rang>0 THEN CONCAT(N'Răng ',u.rang) ELSE u.phamVi END AS phamViThu":"";
        String lienKet=v?" LEFT JOIN dbo.DonViDieuTri u ON u.maDonVi=q.maDonVi":"";
        return LenhDAO.doc(c,"SELECT q.*,ct.maHD,h.trangThai"+phamVi+" FROM dbo.KhoanThuKeHoach q "
                +"LEFT JOIN dbo.ChiTietHoaDonKeHoach ct ON ct.maKhoanThu=q.maKhoanThu "
                +"LEFT JOIN dbo.HoaDon h ON h.maHD=ct.maHD"+lienKet+" WHERE q.maKHDT=? ORDER BY q.thuTu",
                v?TaiChinhKeHoachDAO::docDonVi:TaiChinhKeHoachDAO::doc,ma);
    }
    private static KhoanThuKeHoach docDonVi(ResultSet r)throws SQLException{
        var d=doc(r);
        return new KhoanThuKeHoach(d.maKhoanThu(),d.maKHDT(),d.maDotDieuTri(),d.thuTu(),d.ten(),d.soTien(),
                d.ngayDuKien(),d.ghiChu(),d.maHD(),d.trangThaiHoaDon(),r.getString("maDonVi"),r.getString("phamViThu"));
    }
    private static KhoanThuKeHoach doc(ResultSet r)throws SQLException{
        return new KhoanThuKeHoach(r.getString("maKhoanThu"),r.getString("maKHDT"),r.getString("maDotDieuTri"),r.getInt("thuTu"),r.getString("ten"),r.getBigDecimal("soTien"),r.getObject("ngayDuKien",LocalDate.class),r.getString("ghiChu"),r.getString("maHD"),r.getString("trangThai"));
    }
    public List<KhoanThuKeHoach> denHan(Connection c,PhieuKham p,LocalDate ngay)throws SQLException {
        if(p.getTrangThaiKham()!=TrangThaiKham.DA_KHAM||!GiaoDichDAO.coCot(c,"KhoanThuKeHoach","maKhoanThu"))return List.of();
        if(DonViDieuTriDAO.coLuocDo(c)){
            var lienKet=new DotDieuTriDAO().theoPhieu(c,p.getMaPhieuKham());
            if(lienKet!=null&&HoaDonDAO.thuTheoHoaDonTong(c,lienKet.maKHDT()))return List.of();
            if(lienKet!=null&&DonViDieuTriDAO.thuTheoDichVu(c,lienKet.maKHDT()))return LenhDAO.doc(c,"""
                SELECT q.*,CAST(NULL AS varchar(20)) maHD,CAST(NULL AS varchar(25)) trangThai,
                       CASE WHEN u.rang>0 THEN CONCAT(N'Răng ',u.rang) ELSE u.phamVi END AS phamViThu
                FROM dbo.KhoanThuKeHoach q JOIN dbo.DonViDieuTri u ON q.maDonVi=u.maDonVi
                JOIN dbo.KeHoachDieuTri k ON k.maKHDT=q.maKHDT
                WHERE u.maPhieuHoanThanh=? AND k.maBN=? AND k.thuTheoDichVu=1
                    AND k.tongGiaTriThoaThuan IS NOT NULL
                    AND NOT EXISTS(SELECT 1 FROM dbo.ChiTietHoaDonKeHoach ct WHERE ct.maKhoanThu=q.maKhoanThu)
                ORDER BY q.thuTu
                """,TaiChinhKeHoachDAO::docDonVi,p.getMaPhieuKham(),p.getBenhNhan().getMaBN());
        }
        if (GiaoDichDAO.coDotNhieuLuot(c)) {
            var d = dotChot(c,p.getMaPhieuKham());
            if (d == null || !phanBoDayDu(c,d.maKHDT())) return List.of();
            return LenhDAO.doc(c,"""
                SELECT q.*,CAST(NULL AS varchar(20)) maHD,CAST(NULL AS varchar(25)) trangThai
                FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=? AND q.maDotDieuTri=?
                  AND NOT EXISTS(SELECT 1 FROM dbo.ChiTietHoaDonKeHoach ct WHERE ct.maKhoanThu=q.maKhoanThu)
                """,TaiChinhKeHoachDAO::doc,d.maKHDT(),d.maDot());
        }
        return LenhDAO.doc(c,"""
            SELECT q.*,CAST(NULL AS varchar(20)) maHD,CAST(NULL AS varchar(25)) trangThai
            FROM dbo.KhoanThuKeHoach q JOIN dbo.KeHoachDieuTri k ON k.maKHDT=q.maKHDT
            WHERE k.maBN=? AND k.tongGiaTriThoaThuan IS NOT NULL AND k.trangThai IN('DANG_THUC_HIEN','HOAN_THANH')
             AND q.ngayDuKien<=? AND NOT EXISTS(SELECT 1 FROM dbo.ChiTietHoaDonKeHoach ct WHERE ct.maKhoanThu=q.maKhoanThu)
             AND ((q.maDotDieuTri IS NOT NULL AND EXISTS(SELECT 1 FROM dbo.DotDieuTri d WHERE d.maDot=q.maDotDieuTri AND d.maKHDT=k.maKHDT AND d.maPhieuKhamThucHien=?))
              OR (q.maDotDieuTri IS NULL AND (k.maPhieuKhamKhoiTao=? OR EXISTS(SELECT 1 FROM dbo.DotDieuTri d WHERE d.maKHDT=k.maKHDT AND d.maPhieuKhamThucHien=?))))
            ORDER BY k.ngayLap,q.thuTu
            """,TaiChinhKeHoachDAO::doc,p.getBenhNhan().getMaBN(),ngay,p.getMaPhieuKham(),p.getMaPhieuKham(),p.getMaPhieuKham());
    }
    public DotDieuTriDAO.LienKet dotChot(Connection c, String maPhieu) throws SQLException {
        var d = new DotDieuTriDAO().theoPhieu(c,maPhieu);
        return d != null && "HOAN_THANH".equals(d.trangThaiDot()) && Objects.equals(d.maPhieu(),maPhieu) ? d : null;
    }

    public boolean choChotGia(Connection c, String maPhieu) throws SQLException {
        var d = dotChot(c,maPhieu);
        return d != null && !HoaDonDAO.thuTheoHoaDonTong(c,d.maKHDT()) && !DonViDieuTriDAO.thuTheoDichVu(c,d.maKHDT()) && !phanBoDayDu(c,d.maKHDT());
    }

    public boolean coPhieuChotDot(Connection c,String maDot,String maPhieu)throws SQLException {
        return maPhieu!=null&&!LenhDAO.doc(c,"""
                SELECT p.maPhieuKham FROM dbo.DotDieuTriPhieuKham x JOIN dbo.PhieuKham p ON p.maPhieuKham=x.maPhieuKham
                WHERE x.maDot=? AND x.maPhieuKham=? AND p.trangThaiKham='DA_KHAM'
                """,r->r.getString(1),maDot,maPhieu).isEmpty();
    }

    public boolean phanBoDayDu(Connection c, String ma) throws SQLException {
        if(DonViDieuTriDAO.thuTheoDichVu(c,ma))return !LenhDAO.doc(c,"""
            SELECT k.maKHDT FROM dbo.KeHoachDieuTri k WHERE k.maKHDT=? AND k.tongGiaTriThoaThuan=
                (SELECT SUM(u.soTien) FROM dbo.DonViDieuTri u JOIN dbo.DotDieuTri d ON d.maDot=u.maDot
                    WHERE d.maKHDT=k.maKHDT AND d.trangThai<>'BO_QUA')
            """,r->r.getString(1),ma).isEmpty();
        String daDuyet=KeHoachDieuTriDAO.coBaoGia(c)?" AND d.choXacNhanPhatSinh=0":"";
        String checkSoDong=KeHoachDieuTriDAO.coBaoGia(c)?"CASE WHEN k.tinhTheoDonVi=1 AND d.chiPhiDuKien=0 THEN 0 ELSE 1 END":"1";
        return !LenhDAO.doc(c,"""
            SELECT k.maKHDT FROM dbo.KeHoachDieuTri k WHERE k.maKHDT=? AND k.tongGiaTriThoaThuan>0
              AND (SELECT SUM(q.soTien) FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=k.maKHDT)=k.tongGiaTriThoaThuan
              AND NOT EXISTS (SELECT 1 FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=k.maKHDT AND
                NOT EXISTS(SELECT 1 FROM dbo.DotDieuTri d WHERE d.maDot=q.maDotDieuTri AND d.maKHDT=k.maKHDT AND d.trangThai<>'BO_QUA'%s))
              AND NOT EXISTS(SELECT 1 FROM dbo.DotDieuTri d WHERE d.maKHDT=k.maKHDT AND d.trangThai<>'BO_QUA'%s
                  AND (SELECT COUNT(*) FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=k.maKHDT AND q.maDotDieuTri=d.maDot)<>(%s))
            """.formatted(daDuyet,daDuyet,checkSoDong),r->r.getString(1),ma).isEmpty();
    }

    public java.math.BigDecimal khoanPhanBo(Connection c, String ma, String dot) throws SQLException {
        if (!phanBoDayDu(c,ma)) return null;
        var tien=LenhDAO.doc(c,"SELECT soTien FROM dbo.KhoanThuKeHoach WHERE maKHDT=? AND maDotDieuTri=?",
                r -> r.getBigDecimal(1),ma,dot).stream().findFirst().orElse(null);
        if(tien!=null||!KeHoachDieuTriDAO.coBaoGia(c))return tien;
        boolean baoGom=!LenhDAO.doc(c,"""
                SELECT d.maDot FROM dbo.DotDieuTri d JOIN dbo.KeHoachDieuTri k ON k.maKHDT=d.maKHDT
                WHERE d.maKHDT=? AND d.maDot=? AND d.chiPhiDuKien=0 AND k.tinhTheoDonVi=1 AND d.choXacNhanPhatSinh=0
                """,r->r.getString(1),ma,dot).isEmpty();
        return baoGom?java.math.BigDecimal.ZERO:null;
    }

    public void chotGiaTheoDot(Connection c, String ma, java.math.BigDecimal gia, String nv) throws SQLException {
        if (LenhDAO.ghi(c,"""
                UPDATE dbo.KeHoachDieuTri SET tongGiaTriThoaThuan=?,maNVChotGia=?,lucChotGia=SYSDATETIME()
                WHERE maKHDT=? AND tongGiaTriThoaThuan IS NULL AND trangThai IN ('DANG_THUC_HIEN','HOAN_THANH')
                """,gia,nv,ma) != 1)
            throw new IllegalArgumentException("Chỉ chốt một lần cho phác đồ đã bắt đầu.");
    }
    public void chotGia(Connection c,String ma,java.math.BigDecimal gia,String nv)throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET tongGiaTriThoaThuan=?,maNVChotGia=?,lucChotGia=SYSDATETIME() WHERE maKHDT=? AND tongGiaTriThoaThuan IS NULL AND trangThai='DANG_THUC_HIEN'",gia,nv,ma)!=1)throw new IllegalArgumentException("Chỉ chốt giá một lần cho kế hoạch đang thực hiện. Giá đã chốt không sửa ghi đè.");
    }
    public void themKhoan(Connection c,KhoanThuKeHoach q)throws SQLException {
        LenhDAO.ghi(c,"INSERT dbo.KhoanThuKeHoach(maKhoanThu,maKHDT,maDotDieuTri,thuTu,ten,soTien,ngayDuKien,ghiChu) VALUES(?,?,?,?,?,?,?,?)",q.maKhoanThu(),q.maKHDT(),q.maDotDieuTri(),q.thuTu(),q.ten(),q.soTien(),q.ngayDuKien(),q.ghiChu());
    }
}
