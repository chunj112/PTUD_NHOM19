package iuh.se.nhom19.bus.danhmuc;

import java.sql.*;
import java.io.IOException;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.danhmuc.DichVuDAO;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public class DichVuBUS {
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

    public String luu(DichVu d) throws SQLException, IOException {
        if (d.getTenDV() == null || d.getTenDV().isBlank() || d.getTenDV().length() > 150)
            throw new IllegalArgumentException("Tên dịch vụ bắt buộc, tối đa 150 ký tự.");
        if (d.getDonViTinh() == null || d.getDonViTinh().isBlank() || d.getDonViTinh().length() > 30)
            throw new IllegalArgumentException("Đơn vị tính bắt buộc, tối đa 30 ký tự.");
        ThoiGian.kiemTraTien(d.getDonGia());
        boolean cungHam = d.getPhamVi().hamCoDinh() != null;
        if (d.laChinhNha()) {
            boolean hopLe = cungHam ? "Gói".equals(d.getDonViTinh())
                    : d.getPhamVi() == DichVu.PhamVi.RANG && "Răng".equals(d.getDonViTinh());
            if (!hopLe || d.getDonGia().signum() <= 0 || d.getDonGia().stripTrailingZeros().scale()>0
                    || d.isGiaTheoNhomRang()
                    || d.isTheoDoiTrongPhacDo() || d.isMotLanCoDinh())
                throw new IllegalArgumentException("Chỉnh nha cần đơn giá dương, tính theo răng FDI hoặc một gói cố định theo hàm.");
        } else if (cungHam) {
            throw new IllegalArgumentException("Phạm vi hàm cố định dành cho nhóm Chỉnh nha.");
        }
        if(d.isGiaTheoNhomRang()&&!d.tinhTheoRang())
            throw new IllegalArgumentException("Bật giá theo nhóm cho dịch vụ tính theo răng.");
        if(d.isTheoDoiTrongPhacDo()&&(d.tinhTheoRang()||d.isGiaTheoNhomRang()||d.getDonGia().signum()!=0))
            throw new IllegalArgumentException("Dịch vụ theo dõi trong phác đồ phải có giá 0 đ và tính theo lần.");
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
                if ("DV001".equals(d.getMaDV()) && !d.isDangApDung())
                    throw new IllegalArgumentException("Khám răng cơ bản phải luôn áp dụng.");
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
