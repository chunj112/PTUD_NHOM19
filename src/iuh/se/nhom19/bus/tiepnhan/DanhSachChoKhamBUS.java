package iuh.se.nhom19.bus.tiepnhan;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;

/** Đọc phiếu vừa tiếp nhận; quyền nha sĩ được kiểm tra ở BUS. */
public class DanhSachChoKhamBUS {
    private final PhienDangNhap phien;

    public DanhSachChoKhamBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<PhieuKham> layDanhSach(LocalDate ngay) throws IOException, SQLException {
        if (phien == null || !phien.daDangNhap() || phien.getTaiKhoan().getNhanVien().getChucVu() != ChucVu.NHA_SI) {
            throw new IllegalArgumentException("Chỉ Nha sĩ được xem danh sách khám của mình.");
        }
        if (ngay == null)
            throw new IllegalArgumentException("Chọn ngày xem.");
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.NHA_SI);
            // Không nhận mã nha sĩ từ GUI, luôn lấy từ phiên đã đăng nhập.
            return new PhieuKhamDAO().layTheoNhaSi(c, phien.getTaiKhoan().getNhanVien().getMaNV(), ngay,true);
        }
    }

    public PhieuKham layDangKham() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            String ma = QuyenBUS.kiemTra(c, phien, ChucVu.NHA_SI);
            return new PhieuKhamDAO().layDangKham(c, ma);
        }
    }
}
