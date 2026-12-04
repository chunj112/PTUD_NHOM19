package iuh.se.nhom19.dao;

import java.sql.*;
import iuh.se.nhom19.entity.HoaDon;
import iuh.se.nhom19.entity.ThanhToan;

public class ThanhToanDAO {
    public ThanhToan timDaThu(Connection c, HoaDon hoaDon) throws SQLException {
        return LenhDAO.doc(c,"""
                SELECT * FROM dbo.ThanhToan WHERE maHD=? AND trangThaiThanhToan='DA_THANH_TOAN'
                """,r->{
            var t=new ThanhToan();
            t.setHoaDon(hoaDon);
            t.setMaThanhToan(r.getString("maThanhToan"));
            t.setNgayThanhToan(r.getTimestamp("ngayThanhToan").toLocalDateTime());
            t.setSoTien(r.getBigDecimal("soTien"));
            t.setPhuongThucThanhToan(iuh.se.nhom19.entity.enums.PhuongThucThanhToan.valueOf(
                    r.getString("phuongThucThanhToan")));
            t.setTrangThaiThanhToan(iuh.se.nhom19.entity.enums.TrangThaiThanhToan.DA_THANH_TOAN);
            return t;
        },hoaDon.getMaHD()).stream().findFirst().orElse(null);
    }
    public void them(Connection c, ThanhToan t) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "INSERT dbo.ThanhToan(maThanhToan,maHD,ngayThanhToan,phuongThucThanhToan,trangThaiThanhToan,soTien) VALUES(?,?,?,?,?,?)")) {
            s.setString(1, t.getMaThanhToan());
            s.setString(2, t.getMaHD());
            s.setTimestamp(3, Timestamp.valueOf(t.getNgayThanhToan()));
            s.setString(4, t.getPhuongThucThanhToan().name());
            s.setString(5, t.getTrangThaiThanhToan().name());
            s.setBigDecimal(6, t.getSoTien());
            s.executeUpdate();
        }
    }
}
