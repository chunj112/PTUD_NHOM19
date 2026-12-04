package iuh.se.nhom19.bus;

import java.sql.*;
import java.io.IOException;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.ThongTinBenhNhan;
import iuh.se.nhom19.utils.*;

public class HoSoBenhNhanBUS {
    public static final int GIOI_HAN_GOI_Y = 30;
    private final PhienDangNhap phien;
    private final BenhNhanDAO dao = new BenhNhanDAO();
    private final HoSoBenhAnDAO benhAnDAO = new HoSoBenhAnDAO();
    private final PhieuKhamDAO phieuKhamDAO = new PhieuKhamDAO();

    public record BenhAnVaLichSu(HoSoBenhAn benhAn, List<PhieuKham> lichSu) { }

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
        capNhat(b, ChucVu.LE_TAN);
    }

    public void luuQuanLy(BenhNhan b) throws SQLException, IOException {
        capNhat(b, ChucVu.NHAN_VIEN_QUAN_LY);
    }

    private void capNhat(BenhNhan b, ChucVu chucVu) throws SQLException, IOException {
        if (b.getMaBN() == null || b.getMaBN().isBlank())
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
                QuyenBUS.kiemTra(c, phien, chucVu);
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

    public List<ThongTinBenhNhan> layDanhSachQuanLy() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
            return dao.layDanhSachQuanLy(c);
        }
    }

    public List<ThongTinBenhNhan> timDanhSachLeTan(String tu, Boolean coBenhAn) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return dao.timDanhSachBenhAn(c, tu == null ? "" : tu.strip(), coBenhAn);
        }
    }

    public BenhAnVaLichSu layBenhAnQuanLy(String maBN) throws SQLException, IOException {
        return layBenhAn(maBN, ChucVu.NHAN_VIEN_QUAN_LY);
    }

    public BenhAnVaLichSu layBenhAnLeTan(String maBN) throws SQLException, IOException {
        return layBenhAn(maBN, ChucVu.LE_TAN);
    }

    private BenhAnVaLichSu layBenhAn(String maBN, ChucVu chucVu) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, chucVu);
            HoSoBenhAn benhAn = benhAnDAO.timTheoBenhNhan(c, maBN, false);
            return new BenhAnVaLichSu(benhAn, benhAn == null ? List.of() : phieuKhamDAO.layLichSu(c, maBN));
        }
    }

    public PhieuKham layPhieuKhamQuanLy(String maBN, String maPhieu) throws SQLException, IOException {
        return layPhieuKham(maBN, maPhieu, ChucVu.NHAN_VIEN_QUAN_LY);
    }

    public PhieuKham layPhieuKhamLeTan(String maBN, String maPhieu) throws SQLException, IOException {
        return layPhieuKham(maBN, maPhieu, ChucVu.LE_TAN);
    }

    private PhieuKham layPhieuKham(String maBN, String maPhieu, ChucVu chucVu) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, chucVu);
            PhieuKham p = phieuKhamDAO.timTheoMa(c, maPhieu, false);
            if (p == null || !p.getBenhNhan().getMaBN().equals(maBN) || p.getTrangThaiKham() != TrangThaiKham.DA_KHAM)
                throw new IllegalArgumentException("Không tìm thấy phiếu khám đã hoàn tất của bệnh nhân này.");
            p.setDanhSachDichVu(new ChiTietPhieuKhamDAO().layTheoPhieu(c, maPhieu));
            return p;
        }
    }
}
