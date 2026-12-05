package iuh.se.nhom19.bus.taikhoan;

import java.sql.*;
import java.io.IOException;
import java.util.Objects;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.nhansu.NhanVienDAO;
import iuh.se.nhom19.dao.taikhoan.TaiKhoanDAO;
import iuh.se.nhom19.bus.nhansu.NhanSuBUS;
import iuh.se.nhom19.utils.security.PhienDangNhap;

public class TaiKhoanCaNhanBUS {
    private final PhienDangNhap phien;

    public TaiKhoanCaNhanBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public NhanVien layThongTin() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            return new NhanVienDAO().tim(c, QuyenBUS.kiemTra(c, phien));
        }
    }

    public void luu(NhanVien n) throws SQLException, IOException {
        NhanSuBUS.kiemTraThongTin(n);
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                String ma = QuyenBUS.kiemTra(c, phien);
                NhanVien cu = new NhanVienDAO().tim(c, ma);
                n.setMaNV(ma);
                n.setChucVu(cu.getChucVu());
                n.setTrangThaiLamViec(cu.isTrangThaiLamViec());
                new NhanVienDAO().capNhat(c, n);
                c.commit();
                phien.getTaiKhoan().setNhanVien(n);
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void doiMatKhau(String cu, String moi, String nhapLai) throws SQLException, IOException {
        NhanSuBUS.kiemTraMatKhau(moi);
        if (!Objects.equals(moi, nhapLai) || Objects.equals(cu, moi))
            throw new IllegalArgumentException("Mật khẩu nhập lại chưa khớp hoặc trùng mật khẩu cũ.");
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                String ma = QuyenBUS.kiemTra(c, phien);
                if (!new TaiKhoanDAO().doiMatKhau(c, ma, cu, moi))
                    throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
