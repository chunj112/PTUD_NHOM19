package iuh.se.nhom19.dao;
import java.sql.*;
import java.util.*;
/** Truy vấn liên kết đợt/lịch/phiếu; BUS quyết định quyền và chuyển trạng thái. */
public class DotDieuTriDAO {
    public record LienKet(String maDot,String maKHDT,String maBN,String trangThaiKeHoach,String trangThaiDot,String maPhieu){
    }
    private static final String DOC="SELECT d.maDot,d.maKHDT,k.maBN,k.trangThai,d.trangThai,d.maPhieuKhamThucHien FROM dbo.DotDieuTri d JOIN dbo.KeHoachDieuTri k ON k.maKHDT=d.maKHDT ";
    private LienKet doc(ResultSet r)throws SQLException{
        return new LienKet(r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6));
    }
    public LienKet tim(Connection c,String ma)throws SQLException {
        var ds=LenhDAO.doc(c,DOC+" WHERE d.maDot=?",this::doc,ma);
        return ds.isEmpty()?null:ds.get(0);
    }
    public List<LienKet> theoLich(Connection c,String ma)throws SQLException {
        return LenhDAO.doc(c,DOC+" JOIN dbo.DeXuatTaiKham dx ON dx.maDotDieuTri=d.maDot JOIN dbo.LichHen h ON h.maDX=dx.maDX WHERE h.maLH=?",this::doc,ma);
    }
    public void trangThai(Connection c,String ma,String tt,String phieu)throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET trangThai=?,maPhieuKhamThucHien=? WHERE maDot=?",tt,phieu,ma)!=1)throw new SQLException("Đợt vừa thay đổi.");
    }
}
