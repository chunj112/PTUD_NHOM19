package iuh.se.nhom19.dao.taikhoan;

import java.sql.*;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;

/** Chỉ đọc Role/trạng thái hiện tại; quyết định cho phép nằm ở QuyenBUS. */
public class QuyenDAO {
    public TaiKhoan layHienTai(Connection c, String maNV, String maTK) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "SELECT nv.chucVu,nv.trangThaiLamViec,tk.trangThaiHoatDong FROM dbo.NhanVien nv JOIN dbo.TaiKhoan tk ON tk.maNV=nv.maNV WHERE nv.maNV=? AND tk.maTaiKhoan=?")) {
            s.setString(1, maNV);
            s.setString(2, maTK);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next())
                    return null;
                NhanVien n = new NhanVien();
                n.setMaNV(maNV);
                n.setChucVu(ChucVu.valueOf(r.getString(1)));
                n.setTrangThaiLamViec(r.getBoolean(2));
                TaiKhoan t = new TaiKhoan();
                t.setMaTaiKhoan(maTK);
                t.setNhanVien(n);
                t.setTrangThaiHoatDong(r.getBoolean(3));
                return t;
            }
        }
    }
}
