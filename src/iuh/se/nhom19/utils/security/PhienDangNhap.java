package iuh.se.nhom19.utils.security;

import iuh.se.nhom19.entity.taikhoan.TaiKhoan;

/** Một phiên cho cửa sổ ứng dụng; đăng xuất phải xóa đối tượng tài khoản. */
public class PhienDangNhap {
    private TaiKhoan taiKhoan;

    public void batDau(TaiKhoan taiKhoan) {
        if (taiKhoan == null || taiKhoan.getNhanVien() == null) {
            throw new IllegalArgumentException("Không có tài khoản đăng nhập hợp lệ.");
        }
        this.taiKhoan = taiKhoan;
    }

    public TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

    public boolean daDangNhap() {
        return taiKhoan != null;
    }

    public void ketThuc() {
        taiKhoan = null;
    }
}
