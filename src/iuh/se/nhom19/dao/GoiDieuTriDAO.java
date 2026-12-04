package iuh.se.nhom19.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import iuh.se.nhom19.entity.DichVu;
import iuh.se.nhom19.entity.record.GoiDieuTri;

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

    public List<GoiDieuTri> layDatLich(Connection c) throws SQLException {
        return layKemDichVu(c, true);
    }

    public List<GoiDieuTri> layTraCuu(Connection c) throws SQLException {
        return layKemDichVu(c, false);
    }

    private List<GoiDieuTri> layKemDichVu(Connection c, boolean datLich) throws SQLException {
        var ds = lay(c, true);
        if (ds.isEmpty()) return List.of();
        record DongDichVu(String maGoi, String maDV, String tenDV) { }
        String loc = datLich ? """
                  AND NOT EXISTS (
                      SELECT 1 FROM dbo.GoiDieuTriDichVu ct
                      LEFT JOIN dbo.DichVu dv ON dv.maDV=ct.maDV AND dv.dangApDung=1
                      WHERE ct.maGoi=gd.maGoi AND dv.maDV IS NULL
                  )
                """ : "";
        var thanhPhan = LenhDAO.doc(c, """
                SELECT gd.maGoi, d.maDV, d.tenDV
                FROM dbo.GoiDieuTriDichVu gd
                JOIN dbo.GoiDieuTri g ON g.maGoi=gd.maGoi
                JOIN dbo.DichVu d ON d.maDV=gd.maDV
                WHERE g.dangApDung=1 AND d.dangApDung=1
                %s
                ORDER BY gd.maGoi, d.maDV
                """.formatted(loc), r -> new DongDichVu(r.getString(1), r.getString(2), r.getString(3)));
        var dichVuTheoGoi = new HashMap<String, List<DichVu>>();
        for (var dong : thanhPhan) {
            var dv = new DichVu();
            dv.setMaDV(dong.maDV());
            dv.setTenDV(dong.tenDV());
            dichVuTheoGoi.computeIfAbsent(dong.maGoi(), ma -> new ArrayList<>()).add(dv);
        }
        return ds.stream()
                .filter(g -> !datLich || dichVuTheoGoi.containsKey(g.maGoi()))
                .map(g -> new GoiDieuTri(g.maGoi(), g.ten(), g.gia(), g.ghiChu(), g.dangApDung(),
                        dichVuTheoGoi.getOrDefault(g.maGoi(), List.of())))
                .toList();
    }

    public GoiDieuTri kemDichVu(Connection c,GoiDieuTri g) throws SQLException {
        var dichVu = LenhDAO.doc(c, """
                SELECT d.maDV, d.tenDV FROM dbo.GoiDieuTriDichVu gd
                JOIN dbo.DichVu d ON d.maDV=gd.maDV WHERE gd.maGoi=? ORDER BY d.maDV
                """, r -> {
                    var dv = new DichVu();
                    dv.setMaDV(r.getString("maDV"));
                    dv.setTenDV(r.getString("tenDV"));
                    return dv;
                }, g.maGoi());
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
        for (DichVu dv : g.cacDichVu())
            LenhDAO.ghi(c,"INSERT dbo.GoiDieuTriDichVu(maGoi,maDV) VALUES(?,?)",g.maGoi(),dv.getMaDV());
    }
}
