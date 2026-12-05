package iuh.se.nhom19.bus.taikhoan;

import java.sql.*;
import iuh.se.nhom19.dao.taikhoan.QuyenDAO;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;

/** Dùng chung ở BUS, luôn đọc lại tài khoản trước khi quyết định quyền. */
public final class QuyenBUS {
    private QuyenBUS() {
    }

    public static String kiemTra(Connection c, PhienDangNhap phien, ChucVu... choPhep) throws SQLException {
        if (phien == null || !phien.daDangNhap())
            throw new SecurityException("Phiên đăng nhập đã kết thúc.");
        TaiKhoan dangNhap = phien.getTaiKhoan();
        String ma = dangNhap.getNhanVien().getMaNV();
        TaiKhoan moi = new QuyenDAO().layHienTai(c, ma, dangNhap.getMaTaiKhoan());
        if (moi == null || !moi.isTrangThaiHoatDong() || !moi.getNhanVien().isTrangThaiLamViec())
            throw new SecurityException("Tài khoản đã ngừng hoạt động. Hãy đăng nhập lại.");
        ChucVu role = moi.getNhanVien().getChucVu();
        if (role != dangNhap.getNhanVien().getChucVu())
            throw new SecurityException("Chức vụ đã thay đổi. Hãy đăng nhập lại.");
        if (choPhep.length == 0)
            return ma;
        for (ChucVu cv : choPhep)
            if (role == cv)
                return ma;
        throw new SecurityException("Bạn không có quyền thực hiện thao tác này.");
    }
}
