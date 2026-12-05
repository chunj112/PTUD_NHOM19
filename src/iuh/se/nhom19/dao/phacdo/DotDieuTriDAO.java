package iuh.se.nhom19.dao.phacdo;
import java.sql.*;
import java.util.*;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
/** Truy vấn liên kết đợt/lịch/phiếu; BUS quyết định quyền và chuyển trạng thái. */
public class DotDieuTriDAO {
    public record LienKet(String maDot,String maKHDT,String maBN,String trangThaiKeHoach,String trangThaiDot,String maPhieu,
            String tenDot,String tenKeHoach){
    }
    private static final String DOC="SELECT d.maDot,d.maKHDT,k.maBN,k.trangThai,d.trangThai,d.maPhieuKhamThucHien,d.ten,k.ten FROM dbo.DotDieuTri d JOIN dbo.KeHoachDieuTri k ON k.maKHDT=d.maKHDT ";
    private LienKet doc(ResultSet r)throws SQLException{
        return new LienKet(r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6),
                r.getString(7),r.getString(8));
    }
    public LienKet tim(Connection c,String ma)throws SQLException {
        var ds=LenhDAO.doc(c,DOC+" WHERE d.maDot=?",this::doc,ma);
        return ds.isEmpty()?null:ds.get(0);
    }
    public List<LienKet> theoLich(Connection c,String ma)throws SQLException {
        return LenhDAO.doc(c,DOC+" JOIN dbo.DeXuatTaiKham dx ON dx.maDotDieuTri=d.maDot JOIN dbo.LichHen h ON h.maDX=dx.maDX WHERE h.maLH=?",this::doc,ma);
    }
    public LienKet theoPhieu(Connection c, String maPhieu) throws SQLException {
        if (!GiaoDichDAO.coDotNhieuLuot(c)) return null;
        return LenhDAO.doc(c, DOC + """
                JOIN dbo.DotDieuTriPhieuKham x ON x.maDot=d.maDot WHERE x.maPhieuKham=?
                """, this::doc, maPhieu).stream().findFirst().orElse(null);
    }

    public void ganPhieu(Connection c, LienKet dot, String maPhieu) throws SQLException {
        LienKet cu = theoPhieu(c, maPhieu);
        if (cu != null) {
            if (!cu.maDot().equals(dot.maDot()))
                throw new IllegalArgumentException("Phiếu đã liên kết với đợt khác.");
            return;
        }
        if (!LenhDAO.doc(c, """
                SELECT x.maPhieuKham FROM dbo.DotDieuTriPhieuKham x JOIN dbo.PhieuKham p ON p.maPhieuKham=x.maPhieuKham
                WHERE x.maDot=? AND x.maPhieuKham<>? AND p.trangThaiKham='DANG_KHAM'
                """, r->r.getString(1),dot.maDot(),maPhieu).isEmpty())
            throw new IllegalArgumentException("Đợt đang có một lượt khám khác chưa hoàn tất.");
        LenhDAO.ghi(c, "INSERT dbo.DotDieuTriPhieuKham(maDot,maPhieuKham) VALUES(?,?)", dot.maDot(), maPhieu);
        if (LenhDAO.ghi(c, """
                UPDATE dbo.DotDieuTri SET trangThai='DANG_THUC_HIEN',
                  maPhieuKhamThucHien=COALESCE(maPhieuKhamThucHien,?)
                WHERE maDot=? AND trangThai IN ('CHUA_LEN_LICH','DA_LEN_LICH','DANG_THUC_HIEN')
                """, maPhieu, dot.maDot()) != 1) throw new SQLException("Đợt vừa thay đổi.");
    }

    public void hoanThanh(Connection c, String maDot, String maPhieu, String maNV, java.time.LocalDateTime luc)
            throws SQLException {
        if (LenhDAO.ghi(c, """
                UPDATE dbo.DotDieuTri SET trangThai='HOAN_THANH',maPhieuKhamThucHien=?,maNVHoanThanh=?,lucHoanThanh=?
                WHERE maDot=? AND trangThai='DANG_THUC_HIEN'
                  AND EXISTS(SELECT 1 FROM dbo.DotDieuTriPhieuKham x WHERE x.maDot=? AND x.maPhieuKham=?)
                """, maPhieu, maNV, luc, maDot, maDot, maPhieu) != 1)
            throw new IllegalArgumentException("Đợt đã hoàn thành hoặc không thuộc lượt này.");
    }
    public void trangThai(Connection c,String ma,String tt,String phieu)throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET trangThai=?,maPhieuKhamThucHien=? WHERE maDot=?",tt,phieu,ma)!=1)throw new SQLException("Đợt vừa thay đổi.");
    }
}
