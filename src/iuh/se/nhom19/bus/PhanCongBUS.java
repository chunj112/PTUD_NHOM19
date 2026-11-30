package iuh.se.nhom19.bus;

import java.sql.*;
import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

public class PhanCongBUS {
    private final PhienDangNhap phien;
    private final PhanCongDAO dao = new PhanCongDAO();

    public PhanCongBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<PhanCong> layDanhSach(LocalDate tu, LocalDate den) throws SQLException, IOException {
        if (tu == null || den == null || tu.isAfter(den))
            throw new IllegalArgumentException("Khoảng ngày không hợp lệ.");
        try (Connection c = ConnectDB.layKetNoi()) {
            String ma = QuyenBUS.kiemTra(c, phien);
            List<PhanCong> ds = dao.layKhoang(c, tu, den);
            if (phien.getTaiKhoan().getNhanVien().getChucVu() != ChucVu.NHAN_VIEN_QUAN_LY)
                ds.removeIf(pc -> !pc.getNhanVien().getMaNV().equals(ma));
            return ds;
        }
    }

    public List<PhongKham> layPhong() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
            return dao.layPhong(c);
        }
    }

    public String luu(PhanCong pc) throws SQLException, IOException {
        if (pc.getNhanVien() == null || pc.getNgayLam() == null || pc.getCaLam() == null
                || pc.getGioBatDau() == null || pc.getGioKetThuc() == null)
            throw new IllegalArgumentException("Chọn đủ nhân viên, phòng, ngày, ca, giờ.");
        if (!pc.getGioBatDau().isBefore(pc.getGioKetThuc()))
            throw new IllegalArgumentException("Giờ kết thúc phải sau giờ bắt đầu.");
        CaLam ca = pc.getCaLam();
        if (pc.getGioBatDau().isBefore(ca.getGioSomNhat()) || pc.getGioKetThuc().isAfter(ca.getGioMuonNhat()))
            throw new IllegalArgumentException(ca + " phải nằm trong khung "
                    + ca.getGioSomNhat() + "–" + ca.getGioMuonNhat() + ".");
        if (!LocalDateTime.of(pc.getNgayLam(), pc.getGioBatDau()).isAfter(ThoiGian.bayGio()))
            throw new IllegalArgumentException("Không thêm/sửa ca đã bắt đầu.");
        if (pc.getNoiDungCongViec() != null && pc.getNoiDungCongViec().length() > 1000)
            throw new IllegalArgumentException("Ghi chú tối đa 1000 ký tự.");
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
                boolean them = pc.getMaPC() == null;
                if (!them)
                    kiemTraDuocSua(c, pc.getMaPC());
                NhanVien nv = new NhanVienDAO().tim(c, pc.getNhanVien().getMaNV());
                if (nv == null || !nv.isTrangThaiLamViec())
                    throw new IllegalArgumentException("Nhân viên đã ngừng hoạt động.");
                pc.setNhanVien(nv);
                if (nv.getChucVu() == ChucVu.LE_TAN)
                    pc.setPhong(null);
                else if (pc.getPhong() == null)
                    throw new IllegalArgumentException("Chọn phòng cho nhân viên này.");
                if (pc.getPhong() == null && !GiaoDichDAO.coCot(c,"LichHenDichVu","thoiLuongDuKien"))
                    throw new IllegalArgumentException("Cần chạy database/04_DAT_LICH_DICH_VU.sql trong SSMS để phân công Lễ tân không có phòng.");
                if (pc.getPhong() != null && dao.layPhong(c).stream().noneMatch(p -> p.getMaPhong().equals(pc.getPhong().getMaPhong())))
                    throw new IllegalArgumentException("Phòng đã ngừng hoạt động.");
                List<PhanCong> caNgay = dao.layKhoang(c, pc.getNgayLam(), pc.getNgayLam());
                // Đếm đúng số người làm đồng thời tại mỗi mốc bắt đầu, không đếm cả ngày.
                List<PhanCong> trungPhong = new ArrayList<>();
                for (PhanCong cu : caNgay) {
                    if (Objects.equals(cu.getMaPC(), pc.getMaPC()))
                        continue;
                    boolean trung = cu.getGioBatDau().isBefore(pc.getGioKetThuc())
                            && cu.getGioKetThuc().isAfter(pc.getGioBatDau());
                    if (cu.getNhanVien().getMaNV().equals(nv.getMaNV()) && (trung || cu.getCaLam() == pc.getCaLam()))
                        throw new IllegalArgumentException("Nhân viên đã có ca hoặc bị trùng giờ.");
                    if (trung && cu.getPhong() != null && pc.getPhong() != null && cu.getPhong().getMaPhong().equals(pc.getPhong().getMaPhong())
                            && cu.getNhanVien().getChucVu() == nv.getChucVu())
                        trungPhong.add(cu);
                }
                kiemTraSucChuaPhong(nv.getChucVu(), pc.getGioBatDau(), pc.getGioKetThuc(), trungPhong);
                if (them)
                    pc.setMaPC("PC-" + (pc.getCaLam() == CaLam.SANG ? "SANG" : "CHIEU") + "-"
                            + pc.getNgayLam().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + nv.getMaNV());
                dao.luu(c, pc, them);
                c.commit();
                return pc.getMaPC();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Danh sách đã lọc cùng ngày/phòng/chức vụ, không gồm bản ghi đang sửa. */
    private static void kiemTraSucChuaPhong(ChucVu chucVu, LocalTime batDau, LocalTime ketThuc,
            List<PhanCong> trungPhong) {
        if (chucVu != ChucVu.NHA_SI && chucVu != ChucVu.Y_TA)
            return;
        int gioiHan = chucVu == ChucVu.NHA_SI ? 1 : 2;
        List<LocalTime> moc = new ArrayList<>();
        moc.add(batDau);
        for (PhanCong cu : trungPhong)
            moc.add(cu.getGioBatDau());
        for (LocalTime gio : moc) {
            if (gio.isBefore(batDau) || !gio.isBefore(ketThuc))
                continue;
            int so = 1;
            for (PhanCong cu : trungPhong)
                if (!gio.isBefore(cu.getGioBatDau()) && gio.isBefore(cu.getGioKetThuc()))
                    so++;
            if (so > gioiHan)
                throw new IllegalArgumentException(chucVu == ChucVu.NHA_SI
                        ? "Một phòng chỉ được phân công 1 Nha sĩ trong cùng khoảng giờ."
                        : "Một phòng tối đa 2 Y tá trong cùng khoảng giờ.");
        }
    }

    private PhanCong kiemTraDuocSua(Connection c, String ma) throws SQLException {
        PhanCong cu = dao.timTheoMa(c, ma);
        if (cu == null)
            throw new IllegalArgumentException("Ca không còn tồn tại.");
        if (!LocalDateTime.of(cu.getNgayLam(), cu.getGioBatDau()).isAfter(ThoiGian.bayGio()))
            throw new IllegalArgumentException("Không sửa/hủy ca đã bắt đầu.");
        if (dao.daDuocDung(c, cu))
            throw new IllegalArgumentException("Ca đã có lịch hẹn/phiếu khám sử dụng; không sửa hoặc hủy.");
        return cu;
    }

    public void huy(String ma) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
                kiemTraDuocSua(c, ma);
                dao.xoa(c, ma);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
