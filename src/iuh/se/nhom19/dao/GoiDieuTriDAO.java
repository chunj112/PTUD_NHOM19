package iuh.se.nhom19.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import iuh.se.nhom19.entity.GoiDieuTri;

public class GoiDieuTriDAO {
    public static final String SCRIPT = "13_TU_VAN_VA_THOA_THUAN_DIEU_TRI.sql";

    public List<GoiDieuTri> lay(Connection c, boolean chiDangApDung) throws SQLException {
        LenhDAO.canBang(c,"GoiDieuTri","maGoi",SCRIPT);
        return LenhDAO.doc(c,"SELECT maGoi,ten,gia,ghiChu,dangApDung FROM dbo.GoiDieuTri"
                +(chiDangApDung?" WHERE dangApDung=1":"")+" ORDER BY ten,maGoi",
                r->new GoiDieuTri(r.getString(1),r.getString(2),r.getBigDecimal(3),r.getString(4),r.getBoolean(5),List.of()));
    }

    public GoiDieuTri tim(Connection c,String ma) throws SQLException {
        LenhDAO.canBang(c,"GoiDieuTri","maGoi",SCRIPT);
        var g = LenhDAO.doc(c,"SELECT maGoi,ten,gia,ghiChu,dangApDung FROM dbo.GoiDieuTri WHERE maGoi=?",
                r->new GoiDieuTri(r.getString(1),r.getString(2),r.getBigDecimal(3),r.getString(4),r.getBoolean(5),List.of()),ma)
                .stream().findFirst().orElse(null);
        return g==null?null:kemDichVu(c,g);
    }

    public GoiDieuTri kemDichVu(Connection c,GoiDieuTri g) throws SQLException {
        var dichVu = LenhDAO.doc(c,"SELECT maDV FROM dbo.GoiDieuTriDichVu WHERE maGoi=? ORDER BY maDV",
                r->r.getString(1),g.maGoi());
        return new GoiDieuTri(g.maGoi(),g.ten(),g.gia(),g.ghiChu(),g.dangApDung(),dichVu);
    }

    public void capNhatTrangThai(Connection c, String maGoi, boolean dangApDung, String nguoi, LocalDateTime luc)
            throws SQLException {
        LenhDAO.canBang(c, "GoiDieuTri", "maGoi", SCRIPT);
        if (LenhDAO.ghi(c, "UPDATE dbo.GoiDieuTri SET dangApDung=?,maNVCapNhat=?,capNhat=? WHERE maGoi=?",
                dangApDung, nguoi, luc, maGoi) != 1)
            throw new IllegalArgumentException("Gói điều trị không còn tồn tại.");
    }

    public void luu(Connection c,GoiDieuTri g,String nguoi,LocalDateTime luc,boolean them) throws SQLException {
        if (them) {
            LenhDAO.ghi(c,"INSERT dbo.GoiDieuTri(ten,gia,ghiChu,dangApDung,maNVCapNhat,capNhat,maGoi) VALUES(?,?,?,?,?,?,?)",
                    g.ten(),g.gia(),g.ghiChu(),g.dangApDung(),nguoi,luc,g.maGoi());
        } else if (LenhDAO.ghi(c,"UPDATE dbo.GoiDieuTri SET ten=?,gia=?,ghiChu=?,dangApDung=?,maNVCapNhat=?,capNhat=? WHERE maGoi=?",
                g.ten(),g.gia(),g.ghiChu(),g.dangApDung(),nguoi,luc,g.maGoi())!=1) {
            throw new IllegalArgumentException("Gói điều trị không còn tồn tại.");
        }
        LenhDAO.ghi(c,"DELETE FROM dbo.GoiDieuTriDichVu WHERE maGoi=?",g.maGoi());
        for (String dv:g.dichVu())
            LenhDAO.ghi(c,"INSERT dbo.GoiDieuTriDichVu(maGoi,maDV) VALUES(?,?)",g.maGoi(),dv);
    }
}
