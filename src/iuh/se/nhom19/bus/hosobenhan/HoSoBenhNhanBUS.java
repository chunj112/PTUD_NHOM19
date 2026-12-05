package iuh.se.nhom19.bus.hosobenhan;

import java.sql.*;
import java.io.IOException;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.tiepnhan.BenhNhanDAO;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public class HoSoBenhNhanBUS {
    public static final int GIOI_HAN_GOI_Y = 30;
    private final PhienDangNhap phien;
    private final BenhNhanDAO dao = new BenhNhanDAO();

    public HoSoBenhNhanBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<BenhNhan> layDanhSach(String tu) throws SQLException, IOException {
        if (phien == null || !phien.daDangNhap()
                || phien.getTaiKhoan().getNhanVien().getChucVu() != ChucVu.LE_TAN)
            throw new SecurityException("Chỉ Lễ tân được tra cứu hồ sơ bệnh nhân tại màn hình này.");
        if (tu == null || tu.isBlank())
            return List.of();
        String sdt = tu.trim();
        if (!tuKhoaSDTHopLe(sdt))
            throw new IllegalArgumentException("Nhập từ 1 đến 10 chữ số để tìm bệnh nhân.");
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return dao.layTheoMotPhanSDT(c, sdt, GIOI_HAN_GOI_Y);
        }
    }

    public static boolean tuKhoaSDTHopLe(String tu) {
        return tu != null && tu.matches("[0-9]{1,10}");
    }

    public void luu(BenhNhan b) throws SQLException, IOException {
        if (b.getMaBN() == null)
            throw new IllegalArgumentException("Hồ sơ mới được tạo trong luồng tiếp nhận.");
        if (b.getHoTen() == null || b.getHoTen().isBlank() || b.getHoTen().length() > 120 || b.getNgaySinh() == null
                || b.getNgaySinh().isAfter(ThoiGian.homNay()))
            throw new IllegalArgumentException("Kiểm tra họ tên/ngày sinh.");
        if (b.getSoDienThoai() == null || !b.getSoDienThoai().matches("0[0-9]{9}"))
            throw new IllegalArgumentException("SĐT gồm 10 số, bắt đầu bằng 0.");
        if (b.getDiaChi() != null && b.getDiaChi().length() > 255)
            throw new IllegalArgumentException("Địa chỉ tối đa 255 ký tự.");
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                BenhNhan cu = dao.timTheoSDT(c, b.getSoDienThoai());
                if (cu != null && !cu.getMaBN().equals(b.getMaBN()))
                    throw new IllegalArgumentException("SĐT thuộc bệnh nhân khác.");
                dao.capNhat(c, b);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Object[]> layLichSu(String maBN) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return dao.layLichSuTiepNhan(c, maBN);
        }
    }
}
