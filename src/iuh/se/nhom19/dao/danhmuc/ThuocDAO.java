package iuh.se.nhom19.dao.danhmuc;

import java.sql.*;
import java.util.List;
import iuh.se.nhom19.entity.danhmuc.Thuoc;
import iuh.se.nhom19.dao.common.LenhDAO;

public final class ThuocDAO {
    public static final String SCRIPT = "24_THUOC_DON_THUOC_XQUANG.sql";
    private static final String COT = "maThuoc,tenThuoc,hoatChat,hamLuong,donVi,ghiChu,hoatDong";
    private static Thuoc doc(ResultSet r) throws SQLException {
        return new Thuoc(r.getInt(1), r.getNString(2), r.getNString(3), r.getNString(4),
                Thuoc.DonVi.valueOf(r.getString(5)), r.getNString(6), r.getBoolean(7));
    }
    public List<Thuoc> tim(Connection c, String tu, Boolean hoatDong, int gioiHan) throws SQLException {
        LenhDAO.canBang(c, "Thuoc", "maThuoc", SCRIPT);
        return LenhDAO.doc(c, """
                SELECT TOP (?) %s FROM dbo.Thuoc
                WHERE (? IS NULL OR hoatDong=?)
                  AND (?=N'' OR CHARINDEX(?,tenThuoc)>0 OR CHARINDEX(?,hoatChat)>0
                       OR CAST(maThuoc AS VARCHAR(12))=?)
                ORDER BY CASE WHEN tenThuoc=? THEN 0 WHEN CHARINDEX(?,tenThuoc)=1 THEN 1 ELSE 2 END,
                    tenThuoc,hamLuong,maThuoc
                """.formatted(COT), ThuocDAO::doc, gioiHan, hoatDong, hoatDong, tu, tu, tu,
                tu.replaceFirst("(?i)^TH0*", ""), tu, tu);
    }
    public Thuoc lay(Connection c, int id) throws SQLException {
        return LenhDAO.doc(c, "SELECT "+COT+" FROM dbo.Thuoc WHERE maThuoc=?", ThuocDAO::doc, id)
                .stream().findFirst().orElse(null);
    }
    public void luu(Connection c, Thuoc t) throws SQLException {
        LenhDAO.canBang(c, "Thuoc", "maThuoc", SCRIPT);
        if (!LenhDAO.doc(c, "SELECT maThuoc FROM dbo.Thuoc WHERE tenThuoc=? AND hamLuong=? AND donVi=? AND maThuoc<>?",
                r -> r.getInt(1), t.ten(), t.hamLuong(), t.donVi(), t.maThuoc()).isEmpty())
            throw new IllegalArgumentException("Đã có thuốc cùng tên, hàm lượng và đơn vị.");
        if (t.maThuoc() == 0)
            LenhDAO.ghi(c, "INSERT dbo.Thuoc(tenThuoc,hoatChat,hamLuong,donVi,ghiChu,hoatDong) VALUES(?,?,?,?,?,?)",
                    t.ten(), t.hoatChat(), t.hamLuong(), t.donVi(), t.ghiChu(), t.hoatDong());
        else if (LenhDAO.ghi(c, "UPDATE dbo.Thuoc SET tenThuoc=?,hoatChat=?,hamLuong=?,donVi=?,ghiChu=?,hoatDong=? WHERE maThuoc=?",
                t.ten(), t.hoatChat(), t.hamLuong(), t.donVi(), t.ghiChu(), t.hoatDong(), t.maThuoc()) != 1)
            throw new IllegalArgumentException("Thuốc không còn trong danh mục.");
    }
}
