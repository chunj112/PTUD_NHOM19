package iuh.se.nhom19.dao;

import java.sql.*;
import iuh.se.nhom19.entity.ThanhToan;

public class ThanhToanDAO {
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
