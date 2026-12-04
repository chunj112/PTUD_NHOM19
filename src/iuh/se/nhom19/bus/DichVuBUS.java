package iuh.se.nhom19.bus;

import java.sql.*;
import java.io.IOException;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

public class DichVuBUS {
    public static final String MA_DICH_VU_CO_BAN = "DV001";
    private final PhienDangNhap phien;
    private final DichVuDAO dao = new DichVuDAO();

    public DichVuBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<DichVu> layDanhSach() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
            return dao.layTatCa(c);
        }
    }

    public List<DichVu> traCuuLeTan() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return dao.layDangApDung(c);
        }
    }

    public void capNhatTrangThai(String maDV, boolean dangApDung) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
                kiemTraTrangThai(maDV, dangApDung);
                dao.capNhatTrangThai(c, maDV, dangApDung);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static void kiemTraTrangThai(String maDV, boolean dangApDung) {
        if (!dangApDung && maDV != null && MA_DICH_VU_CO_BAN.equalsIgnoreCase(maDV.strip()))
            throw new IllegalArgumentException("Khám răng cơ bản phải luôn áp dụng.");
    }

    public String luu(DichVu d) throws SQLException, IOException {
        if (d.getTenDV() == null || d.getTenDV().isBlank() || d.getTenDV().length() > 150)
            throw new IllegalArgumentException("Tên dịch vụ bắt buộc, tối đa 150 ký tự.");
        if (d.getDonViTinh() == null || d.getDonViTinh().isBlank() || d.getDonViTinh().length() > 30)
            throw new IllegalArgumentException("Đơn vị tính bắt buộc, tối đa 30 ký tự.");
        ThoiGian.kiemTraTien(d.getDonGia());
        if(d.isGiaTheoNhomRang()&&!d.tinhTheoRang())
            throw new IllegalArgumentException("Bật giá theo nhóm cho dịch vụ tính theo răng.");
        for(var gia:d.getGiaNhom().values()){
            ThoiGian.kiemTraTien(gia);
            if(gia.signum()<=0||gia.stripTrailingZeros().scale()>0)
                throw new IllegalArgumentException("Đơn giá nhóm răng phải là số VND nguyên dương.");
        }
        if (d.getThoiGianThucHien() <= 0 || d.getThoiGianThucHien() > 1440)
            throw new IllegalArgumentException("Thời lượng phải là số phút từ 1 đến 1440.");
        if (d.getMoTa() != null && d.getMoTa().length() > 2000)
            throw new IllegalArgumentException("Mô tả tối đa 2000 ký tự.");
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
                boolean them = d.getMaDV() == null;
                kiemTraTrangThai(d.getMaDV(), d.isDangApDung());
                List<DichVu> ds = dao.layTatCa(c);
                for (DichVu cu : ds)
                    if (!Objects.equals(cu.getMaDV(), d.getMaDV())
                            && cu.getTenDV().equalsIgnoreCase(d.getTenDV().trim()))
                        throw new IllegalArgumentException("Tên dịch vụ đã tồn tại.");
                if (them) {
                    int so = 1;
                    for (DichVu cu : ds)
                        try {
                            so = Math.max(so, Integer.parseInt(cu.getMaDV().substring(2)) + 1);
                        } catch (NumberFormatException e) {
                            /* Bỏ qua mã ngoài định dạng số cũ. */}
                    d.setMaDV(String.format(Locale.ROOT, "DV%03d", so));
                }
                dao.luu(c, d, them);
                c.commit();
                return d.getMaDV();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
