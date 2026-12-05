package iuh.se.nhom19.dao.common;

import java.sql.*;
import java.time.LocalDate;

public class BoDemDAO {
    public int laySo(Connection c, String loai, LocalDate ngay) throws SQLException {
        // Bộ đếm tháng dùng ngày đầu tháng làm khóa; lịch/STT vẫn dùng ngày thực tế.
        // Khóa cả khoảng trống nếu chưa có bộ đếm; luôn dùng cùng transaction nghiệp vụ.
        if (c.getAutoCommit())
            throw new SQLException("Cần mở transaction trước khi cấp số.");
        int so = 0;
        boolean co;
        try (PreparedStatement s = c.prepareStatement(
                "SELECT soCuoi FROM dbo.BoDemTheoNgay WITH(UPDLOCK,HOLDLOCK) WHERE loaiSo=? AND ngay=?")) {
            s.setString(1, loai);
            s.setDate(2, Date.valueOf(ngay));
            try (ResultSet r = s.executeQuery()) {
                co = r.next();
                if (co)
                    so = r.getInt(1);
            }
        }
        if (so == Integer.MAX_VALUE)
            throw new SQLException("Bộ đếm đã đạt giới hạn, cần kiểm tra trước khi cấp số mới.");
        so++;
        String sql = co ? "UPDATE dbo.BoDemTheoNgay SET soCuoi=? WHERE loaiSo=? AND ngay=?"
                : "INSERT dbo.BoDemTheoNgay(soCuoi,loaiSo,ngay) VALUES(?,?,?)";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, so);
            s.setString(2, loai);
            s.setDate(3, Date.valueOf(ngay));
            s.executeUpdate();
        }
        return so;
    }
}
