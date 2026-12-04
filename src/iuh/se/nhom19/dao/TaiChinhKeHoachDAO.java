package iuh.se.nhom19.dao;
import java.sql.*;
import java.util.*;
import java.time.LocalDate;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.record.KhoanThuKeHoach;
import iuh.se.nhom19.entity.record.SoDuKeHoach;
public class TaiChinhKeHoachDAO {
    public String trangThaiKeHoach(Connection c,String ma)throws SQLException {
        var ds=LenhDAO.doc(c,"SELECT trangThai FROM dbo.KeHoachDieuTri WHERE maKHDT=?",r->r.getString(1),ma);
        return ds.isEmpty()?null:ds.get(0);
    }
    public boolean goiDuocApDung(Connection c,String ma,String bn)throws SQLException {
        return !LenhDAO.doc(c,"SELECT maKHDT FROM dbo.KeHoachDieuTri WHERE maKHDT=? AND maBN=? AND tongGiaTriThoaThuan IS NOT NULL AND trangThai='DANG_THUC_HIEN'",r->r.getString(1),ma,bn).isEmpty();
    }
    public List<SoDuKeHoach> soDu(Connection c,String bn)throws SQLException {
        LenhDAO.canBang(c,"KeHoachDieuTri","tongGiaTriThoaThuan","11_THANH_TOAN_PHAC_DO.sql");
        return LenhDAO.doc(c,"""
            SELECT k.maKHDT,k.ten,k.tongGiaTriThoaThuan,
             COALESCE((SELECT SUM(q.soTien) FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=k.maKHDT),0) AS phanBo,
             COALESCE((SELECT SUM(ct.donGiaApDung) FROM dbo.ChiTietHoaDonKeHoach ct
              JOIN dbo.KhoanThuKeHoach q ON q.maKhoanThu=ct.maKhoanThu
              JOIN dbo.HoaDon h ON h.maHD=ct.maHD
              WHERE q.maKHDT=k.maKHDT AND h.trangThai='DA_THANH_TOAN'
              AND EXISTS(SELECT 1 FROM dbo.ThanhToan t WHERE t.maHD=h.maHD AND t.trangThaiThanhToan='DA_THANH_TOAN')),0) AS daThu
            FROM dbo.KeHoachDieuTri k WHERE k.maBN=? ORDER BY k.ngayLap DESC
            """,r->new SoDuKeHoach(r.getString(1),r.getString(2),r.getBigDecimal(3),r.getBigDecimal(4),r.getBigDecimal(5)),bn);
    }
    public List<KhoanThuKeHoach> cacKhoan(Connection c,String ma)throws SQLException {
        return LenhDAO.doc(c,"SELECT q.*,ct.maHD,h.trangThai FROM dbo.KhoanThuKeHoach q LEFT JOIN dbo.ChiTietHoaDonKeHoach ct ON ct.maKhoanThu=q.maKhoanThu LEFT JOIN dbo.HoaDon h ON h.maHD=ct.maHD WHERE q.maKHDT=? ORDER BY q.thuTu",TaiChinhKeHoachDAO::doc,ma);
    }
    static KhoanThuKeHoach doc(ResultSet r)throws SQLException{
        return new KhoanThuKeHoach(r.getString("maKhoanThu"),r.getString("maKHDT"),r.getString("maDotDieuTri"),r.getInt("thuTu"),r.getString("ten"),r.getBigDecimal("soTien"),r.getObject("ngayDuKien",LocalDate.class),r.getString("ghiChu"),r.getString("maHD"),r.getString("trangThai"));
    }
    public List<KhoanThuKeHoach> denHan(Connection c,PhieuKham p,LocalDate ngay)throws SQLException {
        if(!GiaoDichDAO.coCot(c,"KhoanThuKeHoach","maKhoanThu"))return List.of();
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
        return d != null && !phanBoDayDu(c,d.maKHDT());
    }

    public boolean phanBoDayDu(Connection c, String ma) throws SQLException {
        String daDuyet=KeHoachDieuTriDAO.coBaoGia(c)?" AND d.choXacNhanPhatSinh=0":"";
        return !LenhDAO.doc(c,"""
            SELECT k.maKHDT FROM dbo.KeHoachDieuTri k WHERE k.maKHDT=? AND k.tongGiaTriThoaThuan>0
              AND (SELECT SUM(q.soTien) FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=k.maKHDT)=k.tongGiaTriThoaThuan
              AND NOT EXISTS (SELECT 1 FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=k.maKHDT AND
                NOT EXISTS(SELECT 1 FROM dbo.DotDieuTri d WHERE d.maDot=q.maDotDieuTri AND d.maKHDT=k.maKHDT AND d.trangThai<>'BO_QUA'%s))
              AND NOT EXISTS(SELECT 1 FROM dbo.DotDieuTri d WHERE d.maKHDT=k.maKHDT AND d.trangThai<>'BO_QUA'%s
                  AND (SELECT COUNT(*) FROM dbo.KhoanThuKeHoach q WHERE q.maKHDT=k.maKHDT AND q.maDotDieuTri=d.maDot)<>1)
            """.formatted(daDuyet,daDuyet),r->r.getString(1),ma).isEmpty();
    }

    public java.math.BigDecimal khoanPhanBo(Connection c, String ma, String dot) throws SQLException {
        if (!phanBoDayDu(c,ma)) return null;
        return LenhDAO.doc(c,"SELECT soTien FROM dbo.KhoanThuKeHoach WHERE maKHDT=? AND maDotDieuTri=?",
                r -> r.getBigDecimal(1),ma,dot).stream().findFirst().orElse(null);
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
