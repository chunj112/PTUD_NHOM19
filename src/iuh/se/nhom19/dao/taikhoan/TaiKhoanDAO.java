package iuh.se.nhom19.dao.taikhoan;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.MatKhau;

public class TaiKhoanDAO {

    public boolean coTaiKhoan(Connection ketNoi) throws SQLException {
        String sql = "SELECT TOP (1) maTaiKhoan FROM dbo.TaiKhoan WITH (UPDLOCK, HOLDLOCK)";
        try (PreparedStatement cauLenh = ketNoi.prepareStatement(sql); ResultSet ketQua = cauLenh.executeQuery()) {
            return ketQua.next();
        }
    }

    public void them(Connection ketNoi, TaiKhoan taiKhoan) throws SQLException {
        String sql = """
                INSERT INTO dbo.TaiKhoan
                    (maTaiKhoan, maNV, tenDangNhap, matKhau, trangThaiHoatDong)
                VALUES (?, ?, ?, ?, ?)
                """;
        // Dùng chung connection với thêm nhân viên để BUS điều khiển transaction.
        try (PreparedStatement cauLenh = ketNoi.prepareStatement(sql)) {
            cauLenh.setString(1, taiKhoan.getMaTaiKhoan());
            cauLenh.setString(2, taiKhoan.getNhanVien().getMaNV());
            cauLenh.setString(3, taiKhoan.getTenDangNhap());
            cauLenh.setString(4, MatKhau.bam(taiKhoan.getMatKhau()));
            cauLenh.setBoolean(5, taiKhoan.isTrangThaiHoatDong());
            if (cauLenh.executeUpdate() != 1) {
                throw new SQLException("Chưa thêm được tài khoản.");
            }
        }
    }

    public TaiKhoan timTheoTenDangNhap(String tenDangNhap) throws SQLException, IOException {

        String sql = """
                SELECT tk.maTaiKhoan,
                       tk.tenDangNhap,
                       tk.matKhau,
                       tk.trangThaiHoatDong,
                       nv.maNV,
                       nv.hoTen,
                       nv.gioiTinh,
                       nv.ngaySinh,
                       nv.soDienThoai,
                       nv.diaChi,
                       nv.chucVu,
                       nv.trangThaiLamViec,
                       nv.email
                FROM dbo.TaiKhoan AS tk
                INNER JOIN dbo.NhanVien AS nv
                    ON tk.maNV = nv.maNV
                WHERE tk.tenDangNhap = ?
                """;

        // Tự đóng kết nối và câu lệnh khi thực hiện xong.
        try (Connection ketNoi = ConnectDB.layKetNoi(); PreparedStatement cauLenh = ketNoi.prepareStatement(sql)) {

            // Gán giá trị vào dấu ? thứ nhất.
            cauLenh.setString(1, tenDangNhap);

            try (ResultSet ketQua = cauLenh.executeQuery()) {

                if (!ketQua.next()) {
                    return null;
                }

                // Chuyển dữ liệu nhân viên từ SQL thành đối tượng.
                NhanVien nhanVien = new NhanVien();

                nhanVien.setMaNV(ketQua.getString("maNV"));
                nhanVien.setHoTen(ketQua.getString("hoTen"));
                nhanVien.setGioiTinh(ketQua.getString("gioiTinh"));

                nhanVien.setNgaySinh(ketQua.getDate("ngaySinh").toLocalDate());

                nhanVien.setSoDienThoai(ketQua.getString("soDienThoai"));

                nhanVien.setDiaChi(ketQua.getString("diaChi"));

                nhanVien.setChucVu(ChucVu.valueOf(ketQua.getString("chucVu")));

                nhanVien.setTrangThaiLamViec(ketQua.getBoolean("trangThaiLamViec"));

                nhanVien.setEmail(ketQua.getString("email"));

                // Chuyển dữ liệu tài khoản thành đối tượng.
                TaiKhoan taiKhoan = new TaiKhoan();

                taiKhoan.setMaTaiKhoan(ketQua.getString("maTaiKhoan"));

                taiKhoan.setTenDangNhap(ketQua.getString("tenDangNhap"));

                taiKhoan.setMatKhau(ketQua.getString("matKhau"));

                taiKhoan.setTrangThaiHoatDong(ketQua.getBoolean("trangThaiHoatDong"));

                // Gắn nhân viên sở hữu tài khoản.
                taiKhoan.setNhanVien(nhanVien);

                return taiKhoan;
            }
        }
    }

    public void capNhat(Connection c, String maNV, String matKhauMoi, boolean hoatDong) throws SQLException {
        try (PreparedStatement s = c.prepareStatement("UPDATE dbo.TaiKhoan SET trangThaiHoatDong=?"
                + (!matKhauMoi.isEmpty() ? ",matKhau=?" : "") + " WHERE maNV=?")) {
            s.setBoolean(1, hoatDong);
            int i = 2;
            if (!matKhauMoi.isEmpty())
                s.setString(i++, MatKhau.bam(matKhauMoi));
            s.setString(i, maNV);
            if (s.executeUpdate() != 1)
                throw new SQLException("Nhân viên chưa có tài khoản.");
        }
    }

    public boolean doiMatKhau(Connection c, String maNV, String cu, String moi) throws SQLException {
        try(var s=c.prepareStatement("SELECT matKhau FROM dbo.TaiKhoan WITH (UPDLOCK,HOLDLOCK) WHERE maNV=?")){
            s.setString(1,maNV);
            try(var r=s.executeQuery()){
                if(!r.next()||!MatKhau.khop(cu,r.getString(1)))return false;
            }
        }
        try(var s=c.prepareStatement("UPDATE dbo.TaiKhoan SET matKhau=? WHERE maNV=?")){
            s.setString(1,MatKhau.bam(moi));
            s.setString(2,maNV);
            return s.executeUpdate()==1;
        }
    }
}
