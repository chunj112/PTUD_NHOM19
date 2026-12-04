package iuh.se.nhom19.bus;

import java.sql.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.ThongTinNhanSu;
import iuh.se.nhom19.utils.*;

public class NhanSuBUS {
    private final PhienDangNhap phien;
    private final NhanVienDAO dao = new NhanVienDAO();

    public NhanSuBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<NhanVien> layDanhSach() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
            return dao.layTatCa(c);
        }
    }

    public List<ThongTinNhanSu> layThongTinNhanSu() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
            return dao.layThongTinNhanSu(c, ThoiGian.homNay());
        }
    }

    public static void kiemTraThongTin(NhanVien n) {
        if (n.getHoTen() == null || n.getHoTen().isBlank() || n.getHoTen().length() > 120)
            throw new IllegalArgumentException("Họ tên bắt buộc, tối đa 120 ký tự.");
        if (n.getNgaySinh() == null || n.getNgaySinh().isAfter(ThoiGian.homNay().minusYears(18)))
            throw new IllegalArgumentException("Nhân viên phải đủ 18 tuổi.");
        if (n.getSoDienThoai() == null || !n.getSoDienThoai().matches("0[0-9]{9}"))
            throw new IllegalArgumentException("SĐT gồm 10 số, bắt đầu bằng 0.");
        if (!List.of("Nam", "Nữ", "Khác").contains(n.getGioiTinh()) || n.getChucVu() == null)
            throw new IllegalArgumentException("Chọn giới tính và chức vụ.");
        if (n.getEmail() != null && !n.getEmail().isBlank()
                && (n.getEmail().length() > 254 || !n.getEmail().matches("[^ @]+@[^ @]+[.][^ @]+")))
            throw new IllegalArgumentException("Email không hợp lệ.");
        if (n.getDiaChi() != null && n.getDiaChi().length() > 255)
            throw new IllegalArgumentException("Địa chỉ tối đa 255 ký tự.");
    }

    public static void kiemTraMatKhau(String mk) {
        if (mk == null || mk.length() < 7 || mk.length() > 255 || !mk.matches(".*[a-zA-Z].*")
                || !mk.matches(".*[0-9].*")
                || mk.chars().noneMatch(k -> !Character.isLetterOrDigit(k) && !Character.isWhitespace(k)))
            throw new IllegalArgumentException("Mật khẩu 7–255 ký tự, gồm chữ, số và ký tự đặc biệt.");
    }

    public String luu(NhanVien n, String matKhau) throws SQLException, IOException {
        kiemTraThongTin(n);
        boolean them = n.getMaNV() == null;
        if (them || !matKhau.isEmpty())
            kiemTraMatKhau(matKhau);
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                String minh = QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
                if (them) {
                    n.setMaNV(String.format(Locale.ROOT, "NV%03d", dao.laySoNhanVienTiepTheo(c)));
                    dao.them(c, n);
                    TaiKhoan tk = new TaiKhoan();
                    tk.setMaTaiKhoan("TK" + n.getMaNV().substring(2));
                    tk.setNhanVien(n);
                    tk.setTenDangNhap(n.getMaNV());
                    tk.setMatKhau(matKhau);
                    // Nhân viên tạo ở trạng thái nghỉ việc có tài khoản khóa ngay khi tạo.
                    tk.setTrangThaiHoatDong(n.isTrangThaiLamViec());
                    new TaiKhoanDAO().them(c, tk);
                } else {
                    NhanVien cu = dao.tim(c, n.getMaNV());
                    if (cu == null)
                        throw new IllegalArgumentException("Nhân viên đã thay đổi.");
                    if (minh.equals(n.getMaNV()) && (!n.isTrangThaiLamViec()
                            || n.getChucVu() != ChucVu.NHAN_VIEN_QUAN_LY))
                        throw new IllegalArgumentException("Không tự khóa/đổi chức vụ tài khoản đang đăng nhập.");
                    if ((cu.getChucVu() != n.getChucVu() || !n.isTrangThaiLamViec())
                            && dao.coPhuThuocDangMo(c, n.getMaNV()))
                        throw new IllegalArgumentException(
                                "Nhân viên còn ca tương lai hoặc phiếu chưa hoàn tất. Xử lý các công việc này trước khi khóa/đổi chức vụ.");
                    dao.capNhat(c, n);
                    new TaiKhoanDAO().capNhat(c, n.getMaNV(), matKhau, n.isTrangThaiLamViec());
                }
                c.commit();
                return n.getMaNV();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

}
