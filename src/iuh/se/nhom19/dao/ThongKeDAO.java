package iuh.se.nhom19.dao;

import java.sql.*;
import java.time.*;
import java.util.*;

public class ThongKeDAO {
    public List<Object[]> baoCao(Connection c, int loai, LocalDate tu, LocalDate den) throws SQLException {
        String sql = switch (loai) {
        case 0 ->
            "SELECT CAST(t.ngayThanhToan AS date),COUNT(*),SUM(CASE WHEN t.phuongThucThanhToan='TIEN_MAT' THEN t.soTien ELSE 0 END),SUM(CASE WHEN t.phuongThucThanhToan='CHUYEN_KHOAN' THEN t.soTien ELSE 0 END),SUM(t.soTien) FROM dbo.ThanhToan t WHERE t.trangThaiThanhToan='DA_THANH_TOAN' AND t.ngayThanhToan>=? AND t.ngayThanhToan<? GROUP BY CAST(t.ngayThanhToan AS date) ORDER BY 1";
        case 1 ->
            "SELECT ngayKham,COUNT(*),COUNT(DISTINCT maBN),SUM(CASE WHEN trangThaiKham='CHO_KHAM' THEN 1 ELSE 0 END),SUM(CASE WHEN trangThaiKham='DANG_KHAM' THEN 1 ELSE 0 END),SUM(CASE WHEN trangThaiKham='DA_KHAM' THEN 1 ELSE 0 END) FROM dbo.PhieuKham WHERE ngayKham>=? AND ngayKham<? GROUP BY ngayKham ORDER BY 1";
        case 2 ->
            "SELECT d.maDV,d.tenDV,d.donViTinh,SUM(CAST(ct.soLuong AS bigint)),SUM(ct.soLuong*ct.donGiaApDung) FROM dbo.ChiTietPhieuKham ct JOIN dbo.PhieuKham p ON p.maPhieuKham=ct.maPhieuKham JOIN dbo.DichVu d ON d.maDV=ct.maDV WHERE p.trangThaiKham='DA_KHAM' AND p.ngayKham>=? AND p.ngayKham<? GROUP BY d.maDV,d.tenDV,d.donViTinh ORDER BY 4 DESC";
        default -> throw new IllegalArgumentException("Loại báo cáo không hợp lệ.");
        };
        List<Object[]> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setTimestamp(1, Timestamp.valueOf(tu.atStartOfDay()));
            s.setTimestamp(2, Timestamp.valueOf(den.plusDays(1).atStartOfDay()));
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    Object[] dong = new Object[r.getMetaData().getColumnCount()];
                    for (int i = 0; i < dong.length; i++)
                        dong[i] = r.getObject(i + 1);
                    ds.add(dong);
                }
            }
        }
        return ds;
    }

    private long dem(Connection c, String sql, LocalDate ngay) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setDate(1, java.sql.Date.valueOf(ngay));
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? r.getLong(1) : 0;
            }
        }
    }

    public List<Object[]> hoatDong(Connection c, LocalDate ngay) throws SQLException {
        boolean moi = GiaoDichDAO.coCot(c, "PhieuKham", "thoiDiemHoanTat");
        String them = moi
                ? " UNION ALL SELECT p.thoiDiemHoanTat,N'Hoàn tất '+p.maPhieuKham,n.hoTen FROM dbo.PhieuKham p JOIN dbo.NhanVien n ON n.maNV=p.maNhaSi WHERE CAST(p.thoiDiemHoanTat AS date)=?"
                : "";
        String sql = "SELECT TOP(20) luc,noiDung,nguoi FROM (SELECT p.thoiDiemTiepNhan luc,N'Tiếp nhận '+p.maPhieuKham noiDung,N'Lễ tân' nguoi FROM dbo.PhieuKham p WHERE p.ngayKham=? UNION ALL SELECT t.ngayThanhToan,N'Thanh toán '+h.maHD,n.hoTen FROM dbo.ThanhToan t JOIN dbo.HoaDon h ON h.maHD=t.maHD JOIN dbo.NhanVien n ON n.maNV=h.maNVLap WHERE t.trangThaiThanhToan='DA_THANH_TOAN' AND CAST(t.ngayThanhToan AS date)=?"
                + them + ") a ORDER BY luc DESC";
        List<Object[]> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setDate(1, java.sql.Date.valueOf(ngay));
            s.setDate(2, java.sql.Date.valueOf(ngay));
            if (moi)
                s.setDate(3, java.sql.Date.valueOf(ngay));
            try (ResultSet r = s.executeQuery()) {
                while (r.next())
                    ds.add(new Object[] { r.getTimestamp(1).toLocalDateTime().toLocalTime(), r.getString(2),
                            r.getString(3) });
            }
        }
        return ds;
    }

    public long demTiepNhan(Connection c, LocalDate ngay) throws SQLException {
        return dem(c, "SELECT COUNT(*) FROM dbo.PhieuKham WHERE ngayKham=?", ngay);
    }

    public long demChoKham(Connection c, LocalDate ngay) throws SQLException {
        return dem(c, "SELECT COUNT(*) FROM dbo.PhieuKham WHERE ngayKham=? AND trangThaiKham='CHO_KHAM'", ngay);
    }

    public long demChoLapHoaDon(Connection c, LocalDate ngay) throws SQLException {
        return dem(c,
                "SELECT COUNT(*) FROM dbo.PhieuKham pk WHERE pk.ngayKham=? AND "
                        + PhieuKhamDAO.DIEU_KIEN_CHO_LAP_HOA_DON,
                ngay);
    }

    public long demBenhNhan(Connection c, LocalDate ngay) throws SQLException {
        return dem(c, "SELECT COUNT(DISTINCT maBN) FROM dbo.PhieuKham WHERE ngayKham=?", ngay);
    }

    public long demSoDichVu(Connection c, LocalDate ngay) throws SQLException {
        return dem(c,
                "SELECT COALESCE(SUM(CAST(ct.soLuong AS bigint)),0) FROM dbo.ChiTietPhieuKham ct JOIN dbo.PhieuKham p ON p.maPhieuKham=ct.maPhieuKham WHERE p.ngayKham=? AND p.trangThaiKham='DA_KHAM'",
                ngay);
    }

    public long demDaKham(Connection c, LocalDate ngay) throws SQLException {
        return dem(c, "SELECT COUNT(*) FROM dbo.PhieuKham WHERE ngayKham=? AND trangThaiKham='DA_KHAM'", ngay);
    }

    public long demHoaDonChoThu(Connection c, LocalDate ngay) throws SQLException {
        return dem(c, "SELECT COUNT(*) FROM dbo.HoaDon WHERE CAST(ngayLap AS date)=? AND trangThai='CHUA_THANH_TOAN'",
                ngay);
    }
}
