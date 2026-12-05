package iuh.se.nhom19.bus.taikhoan;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;

import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.nhansu.NhanVienDAO;
import iuh.se.nhom19.dao.taikhoan.TaiKhoanDAO;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.utils.security.MatKhau;
import iuh.se.nhom19.bus.nhansu.NhanSuBUS;

public class TaiKhoanBUS {

    private final TaiKhoanDAO taiKhoanDAO;
    private final NhanVienDAO nhanVienDAO;

    public TaiKhoanBUS() {
        taiKhoanDAO = new TaiKhoanDAO();
        nhanVienDAO = new NhanVienDAO();
    }

    public TaiKhoan taoQuanLyDauTien(NhanVien nhanVien, String matKhau, String nhapLaiMatKhau)
            throws SQLException, IOException {

        kiemTraThongTinQuanLy(nhanVien, matKhau, nhapLaiMatKhau);

        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            if (!"DENTAFLOW_SWING_DB".equalsIgnoreCase(ketNoi.getCatalog())) {
                throw new SQLException("Chỉ khởi tạo Quản lý trên DENTAFLOW_SWING_DB.");
            }
            ketNoi.setAutoCommit(false);
            try {
                if (nhanVienDAO.coNhanVien(ketNoi) || taiKhoanDAO.coTaiKhoan(ketNoi)) {
                    throw new IllegalArgumentException(
                            "Đã có nhân viên hoặc tài khoản. Công cụ chỉ dùng cho lần khởi tạo đầu tiên.");
                }

                long soMoi = nhanVienDAO.laySoNhanVienTiepTheo(ketNoi);
                String maNV = String.format(Locale.ROOT, "NV%03d", soMoi);
                if (maNV.length() > 20) {
                    throw new IllegalArgumentException("Mã nhân viên vượt độ dài cho phép.");
                }
                nhanVien.setMaNV(maNV);
                nhanVien.setHoTen(nhanVien.getHoTen().trim());
                nhanVien.setSoDienThoai(nhanVien.getSoDienThoai().trim());
                nhanVien.setChucVu(ChucVu.NHAN_VIEN_QUAN_LY);
                nhanVien.setTrangThaiLamViec(true);

                TaiKhoan taiKhoan = new TaiKhoan();
                taiKhoan.setMaTaiKhoan("TK" + maNV.substring(2));
                taiKhoan.setTenDangNhap(maNV);
                taiKhoan.setMatKhau(matKhau);
                taiKhoan.setTrangThaiHoatDong(true);
                taiKhoan.setNhanVien(nhanVien);

                // Hai INSERT phải cùng thành công; không để lại nhân viên thiếu tài khoản.
                nhanVienDAO.them(ketNoi, nhanVien);
                taiKhoanDAO.them(ketNoi, taiKhoan);
                ketNoi.commit();
                return taiKhoan;
            } catch (SQLException | RuntimeException loi) {
                try {
                    ketNoi.rollback();
                } catch (SQLException loiHoanTac) {
                    loi.addSuppressed(loiHoanTac);
                }
                throw loi;
            }
        }
    }

    private void kiemTraThongTinQuanLy(NhanVien nhanVien, String matKhau, String nhapLaiMatKhau) {
        if (nhanVien == null || nhanVien.getHoTen() == null || nhanVien.getHoTen().isBlank()
                || nhanVien.getHoTen().length() > 120) {
            throw new IllegalArgumentException("Nhập họ tên, tối đa 120 ký tự.");
        }
        if (nhanVien.getNgaySinh() == null || !nhanVien.getNgaySinh().isBefore(ThoiGian.homNay())) {
            throw new IllegalArgumentException("Ngày sinh phải trước ngày hiện tại.");
        }
        if (!"Nam".equals(nhanVien.getGioiTinh()) && !"Nữ".equals(nhanVien.getGioiTinh())
                && !"Khác".equals(nhanVien.getGioiTinh())) {
            throw new IllegalArgumentException("Chọn giới tính hợp lệ.");
        }
        if (nhanVien.getSoDienThoai() == null || !nhanVien.getSoDienThoai().trim().matches("0[0-9]{9}")) {
            throw new IllegalArgumentException("SĐT phải có 10 chữ số, bắt đầu bằng 0.");
        }
        if (nhanVien.getDiaChi() != null && nhanVien.getDiaChi().length() > 255) {
            throw new IllegalArgumentException("Địa chỉ tối đa 255 ký tự.");
        }
        if (nhanVien.getEmail() != null && nhanVien.getEmail().length() > 254) {
            throw new IllegalArgumentException("Email tối đa 254 ký tự.");
        }
        NhanSuBUS.kiemTraMatKhau(matKhau);
        if (!matKhau.equals(nhapLaiMatKhau)) {
            throw new IllegalArgumentException("Hai mật khẩu chưa khớp.");
        }
    }

    public TaiKhoan dangNhap(String tenDangNhap, String matKhau) throws SQLException, IOException {

        // 1. Kiểm tra dữ liệu bắt buộc.
        if (tenDangNhap == null || tenDangNhap.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập.");
        }

        if (matKhau == null || matKhau.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu.");
        }

        // Chỉ bỏ khoảng trắng thừa ở tên đăng nhập.
        tenDangNhap = tenDangNhap.trim();

        // 2. Tìm tài khoản qua DAO.
        TaiKhoan taiKhoan = taiKhoanDAO.timTheoTenDangNhap(tenDangNhap);

        if (taiKhoan == null) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không đúng.");
        }

        // Tài khoản cũ còn dùng được cho đến khi mật khẩu được thay mới.
        if (!MatKhau.khop(matKhau,taiKhoan.getMatKhau())) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không đúng.");
        }

        // 4. Kiểm tra trạng thái tài khoản.
        if (!taiKhoan.isTrangThaiHoatDong()) {
            throw new IllegalArgumentException("Tài khoản đã bị khóa.");
        }

        // 5. Nhân viên nghỉ việc không được đăng nhập.
        if (!taiKhoan.getNhanVien().isTrangThaiLamViec()) {
            throw new IllegalArgumentException("Nhân viên đã ngừng làm việc.");
        }

        return taiKhoan;
    }
}
