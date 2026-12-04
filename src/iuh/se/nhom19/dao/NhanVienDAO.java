package iuh.se.nhom19.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import iuh.se.nhom19.entity.NhanVien;
import iuh.se.nhom19.entity.record.ThongTinNhanSu;

public class NhanVienDAO {

    public boolean coNhanVien(Connection ketNoi) throws SQLException {
        // Giữ khóa đến khi BUS commit/rollback, tránh hai máy cùng khởi tạo.
        String sql = "SELECT TOP (1) maNV FROM dbo.NhanVien WITH (UPDLOCK, HOLDLOCK)";
        try (PreparedStatement cauLenh = ketNoi.prepareStatement(sql); ResultSet ketQua = cauLenh.executeQuery()) {
            return ketQua.next();
        }
    }

    public long laySoNhanVienTiepTheo(Connection ketNoi) throws SQLException {
        String sql = "SELECT NEXT VALUE FOR dbo.SeqNhanVien AS soMoi";
        try (PreparedStatement cauLenh = ketNoi.prepareStatement(sql); ResultSet ketQua = cauLenh.executeQuery()) {
            if (!ketQua.next()) {
                throw new SQLException("Không cấp được số nhân viên.");
            }
            return ketQua.getLong("soMoi");
        }
    }

    public void them(Connection ketNoi, NhanVien nhanVien) throws SQLException {
        String sql = """
                INSERT INTO dbo.NhanVien
                    (maNV, hoTen, gioiTinh, ngaySinh, soDienThoai,
                     diaChi, chucVu, trangThaiLamViec, email)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        // Connection do BUS cấp; DAO chỉ đóng câu lệnh, không đóng connection này.
        try (PreparedStatement cauLenh = ketNoi.prepareStatement(sql)) {
            cauLenh.setString(1, nhanVien.getMaNV());
            cauLenh.setString(2, nhanVien.getHoTen());
            cauLenh.setString(3, nhanVien.getGioiTinh());
            cauLenh.setDate(4, Date.valueOf(nhanVien.getNgaySinh()));
            cauLenh.setString(5, nhanVien.getSoDienThoai());
            cauLenh.setString(6, nhanVien.getDiaChi());
            cauLenh.setString(7, nhanVien.getChucVu().name());
            cauLenh.setBoolean(8, nhanVien.isTrangThaiLamViec());
            cauLenh.setString(9, nhanVien.getEmail());
            if (cauLenh.executeUpdate() != 1) {
                throw new SQLException("Chưa thêm được nhân viên.");
            }
        }
    }

    public List<NhanVien> layTatCa(Connection c) throws SQLException {
        List<NhanVien> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement("SELECT * FROM dbo.NhanVien ORDER BY maNV");
                ResultSet r = s.executeQuery()) {
            while (r.next())
                ds.add(doc(r));
        }
        return ds;
    }

    public List<ThongTinNhanSu> layThongTinNhanSu(Connection c, LocalDate ngay) throws SQLException {
        String sql = """
                SELECT nv.*, tk.trangThaiHoatDong AS taiKhoanHoatDong,
                       CASE WHEN EXISTS (
                           SELECT 1 FROM dbo.PhanCong pc WHERE pc.maNV=nv.maNV AND pc.ngayLam=?
                       ) THEN 1 ELSE 0 END AS coCaHomNay
                FROM dbo.NhanVien nv
                LEFT JOIN dbo.TaiKhoan tk ON tk.maNV=nv.maNV
                ORDER BY nv.maNV
                """;
        List<ThongTinNhanSu> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setDate(1, Date.valueOf(ngay));
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    boolean taiKhoanHoatDong = r.getBoolean("taiKhoanHoatDong");
                    Boolean trangThai = r.wasNull() ? null : taiKhoanHoatDong;
                    ds.add(new ThongTinNhanSu(doc(r), r.getBoolean("coCaHomNay"), trangThai));
                }
            }
        }
        return ds;
    }

    public NhanVien tim(Connection c, String ma) throws SQLException {
        try (PreparedStatement s = c.prepareStatement("SELECT * FROM dbo.NhanVien WHERE maNV=?")) {
            s.setString(1, ma);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? doc(r) : null;
            }
        }
    }

    private NhanVien doc(ResultSet r) throws SQLException {
        NhanVien n = new NhanVien();
        n.setMaNV(r.getString("maNV"));
        n.setHoTen(r.getString("hoTen"));
        n.setNgaySinh(r.getDate("ngaySinh").toLocalDate());
        n.setGioiTinh(r.getString("gioiTinh"));
        n.setSoDienThoai(r.getString("soDienThoai"));
        n.setDiaChi(r.getString("diaChi"));
        n.setEmail(r.getString("email"));
        n.setChucVu(iuh.se.nhom19.entity.enums.ChucVu.valueOf(r.getString("chucVu")));
        n.setTrangThaiLamViec(r.getBoolean("trangThaiLamViec"));
        return n;
    }

    public void capNhat(Connection c, NhanVien n) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "UPDATE dbo.NhanVien SET hoTen=?,ngaySinh=?,gioiTinh=?,soDienThoai=?,diaChi=?,email=?,chucVu=?,trangThaiLamViec=? WHERE maNV=?")) {
            s.setString(1, n.getHoTen());
            s.setDate(2, Date.valueOf(n.getNgaySinh()));
            s.setString(3, n.getGioiTinh());
            s.setString(4, n.getSoDienThoai());
            s.setString(5, n.getDiaChi());
            s.setString(6, n.getEmail());
            s.setString(7, n.getChucVu().name());
            s.setBoolean(8, n.isTrangThaiLamViec());
            s.setString(9, n.getMaNV());
            if (s.executeUpdate() != 1)
                throw new SQLException("Nhân viên không còn tồn tại.");
        }
    }

    public boolean coPhuThuocDangMo(Connection c, String ma) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "SELECT 1 WHERE EXISTS(SELECT 1 FROM dbo.PhanCong WHERE maNV=? AND (ngayLam>CAST(? AS date) OR (ngayLam=CAST(? AS date) AND gioKetThuc>CAST(? AS time)))) OR EXISTS(SELECT 1 FROM dbo.PhieuKham WHERE maNhaSi=? AND trangThaiKham<>'DA_KHAM')")) {
            java.time.LocalDateTime luc = iuh.se.nhom19.utils.ThoiGian.bayGio();
            s.setString(1, ma);
            s.setDate(2, Date.valueOf(luc.toLocalDate()));
            s.setDate(3, Date.valueOf(luc.toLocalDate()));
            s.setTime(4, java.sql.Time.valueOf(luc.toLocalTime()));
            s.setString(5, ma);
            try (ResultSet r = s.executeQuery()) {
                return r.next();
            }
        }
    }
}
