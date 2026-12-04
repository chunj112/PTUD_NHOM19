package iuh.se.nhom19.dao;

import java.sql.*;

/** Khóa ghi ngắn trong transaction, dùng chung cho ứng dụng phòng khám nhỏ. */
public final class GiaoDichDAO {
    private GiaoDichDAO() {
    }

    public static void khoa(Connection c) throws SQLException {
        if (c.getAutoCommit())
            throw new SQLException("Cần mở transaction trước khi khóa ghi.");
        // JDBC setAutoCommit(false) bật IMPLICIT_TRANSACTIONS. Một SELECT từ bảng
        // mở đúng một transaction; BEGIN TRAN ở đây sẽ tạo transaction lồng,
        // khiến commit của BUS chưa lưu bền và bị rollback khi đóng Connection.
        try (Statement lenh = c.createStatement();
                ResultSet ketQua = lenh.executeQuery("SELECT COUNT(*) FROM dbo.BoDemTheoNgay")) {
            ketQua.next();
        }
        // SQL tự giải phóng khóa khi commit/rollback, kể cả cửa sổ bị đóng bất thường.
        try (PreparedStatement s = c.prepareStatement(
                "DECLARE @k INT; EXEC @k=sys.sp_getapplock @Resource=N'DentaFlow:GhiNghiepVu', @LockMode='Exclusive', @LockOwner='Transaction', @LockTimeout=10000; SELECT @k;")) {
            try (ResultSet r = s.executeQuery()) {
                if (!r.next() || r.getInt(1) < 0)
                    throw new SQLException("Dữ liệu đang được cập nhật. Vui lòng thử lại.");
            }
        }
    }

    public static boolean coCot(Connection c, String bang, String cot) throws SQLException {
        try (PreparedStatement s = c.prepareStatement("SELECT COL_LENGTH(?,?)")) {
            s.setString(1, "dbo." + bang);
            s.setString(2, cot);
            try (ResultSet r = s.executeQuery()) {
                return r.next() && r.getObject(1) != null;
            }
        }
    }

    public static void canLuocDoMoi(Connection c) throws SQLException {
        if (!coCot(c, "PhieuKham", "maPC"))
            throw new SQLException(
                    "Cần chạy database/03_NANG_CAP_HOAN_THIEN.sql trong SSMS trước thao tác này. Ứng dụng không tự nâng cấp SQL.");
    }

    public static boolean coDotNhieuLuot(Connection c) throws SQLException {
        return coCot(c, "DotDieuTriPhieuKham", "maDot");
    }

    public static void canDotNhieuLuot(Connection c) throws SQLException {
        LenhDAO.canBang(c, "DotDieuTriPhieuKham", "maDot", "12_LUOT_KHAM_VA_THU_THEO_DOT.sql");
    }

    public static void canMaBenhNhanTheoThang(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                "SELECT 1 FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.BoDemTheoNgay') AND name='CK_BoDemTheoNgay_Loai' AND is_disabled=0 AND definition LIKE '%BENH_NHAN_THANG%'")) {
            if (!r.next())
                throw new SQLException("Cần chạy database/05_MA_BENH_NHAN_THEO_THANG.sql trong SSMS trước khi tạo bệnh nhân mới.");
        }
    }

    public static boolean coHuyLichMem(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                "SELECT 1 FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.LichHen') AND name='CK_LichHen_TrangThai' AND is_disabled=0 AND is_not_trusted=0 AND definition LIKE '%DA_HUY%'")) {
            return r.next();
        }
    }

    public static void canHuyLichMem(Connection c) throws SQLException {
        if (!coHuyLichMem(c))
            throw new SQLException("Cần chạy database/06_HUY_LICH_MEM.sql trong SSMS trước khi hủy lịch.");
    }
}
