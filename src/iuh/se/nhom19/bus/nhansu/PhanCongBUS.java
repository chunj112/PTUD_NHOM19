package iuh.se.nhom19.bus.nhansu;

import java.sql.*;
import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.entity.nhansu.PhongKham;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.nhansu.NhanVienDAO;
import iuh.se.nhom19.dao.nhansu.PhanCongDAO;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.entity.enums.CaLam;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public class PhanCongBUS {
    private final PhienDangNhap phien;
    private final Clock dongHo;
    private final PhanCongDAO dao = new PhanCongDAO();

    public PhanCongBUS(PhienDangNhap phien) {
        this(phien, ThoiGian.layDongHo());
    }

    public PhanCongBUS(PhienDangNhap phien, Clock dongHo) {
        this.phien = phien;
        this.dongHo = dongHo;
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
        if (pc.getNoiDungCongViec() != null && pc.getNoiDungCongViec().length() > 1000)
            throw new IllegalArgumentException("Ghi chú tối đa 1000 ký tự.");
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
                String maCu = pc.getMaPC();
                NhanVien nv = new NhanVienDAO().tim(c, pc.getNhanVien().getMaNV());
                if (nv != null && nv.getChucVu() == ChucVu.NHAN_VIEN_QUAN_LY)
                    throw new IllegalArgumentException("Nhân viên quản lý không thuộc đối tượng phân công ca làm việc tại phòng khám.");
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
                LocalDateTime luc = LocalDateTime.now(dongHo);
                PhanCong cu = maCu == null ? null : timCa(c, maCu);
                if (cu == null && !batDau(pc).isAfter(luc))
                    throw new IllegalArgumentException("Chỉ thêm phân công có giờ bắt đầu trong tương lai.");
                if (cu != null)
                    kiemTraThayDoi(c, cu, pc, luc);
                List<PhanCong> caNgay = dao.layKhoang(c, pc.getNgayLam(), pc.getNgayLam());
                // Đếm đúng số người làm đồng thời tại mỗi mốc bắt đầu, không đếm cả ngày.
                List<PhanCong> trungPhong = new ArrayList<>();
                for (PhanCong khac : caNgay) {
                    if (Objects.equals(khac.getMaPC(), maCu))
                        continue;
                    boolean trung = khac.getGioBatDau().isBefore(pc.getGioKetThuc())
                            && khac.getGioKetThuc().isAfter(pc.getGioBatDau());
                    if (khac.getNhanVien().getMaNV().equals(nv.getMaNV()) && (trung || khac.getCaLam() == pc.getCaLam()))
                        throw new IllegalArgumentException("Nhân viên đã có ca hoặc bị trùng giờ.");
                    if (trung && khac.getPhong() != null && pc.getPhong() != null && khac.getPhong().getMaPhong().equals(pc.getPhong().getMaPhong())
                            && khac.getNhanVien().getChucVu() == nv.getChucVu())
                        trungPhong.add(khac);
                }
                kiemTraSucChuaPhong(nv.getChucVu(), pc.getGioBatDau(), pc.getGioKetThuc(), trungPhong);
                String maMoi = cu == null || doiDinhDanh(cu, pc)
                        ? "PC-" + pc.getCaLam().name() + "-"
                                + pc.getNgayLam().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + nv.getMaNV()
                        : maCu;
                dao.luu(c, pc, maCu, maMoi);
                c.commit();
                pc.setMaPC(maMoi);
                return maMoi;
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

    private PhanCong timCa(Connection c, String ma) throws SQLException {
        PhanCong cu = dao.timTheoMa(c, ma);
        if (cu == null)
            throw new IllegalArgumentException("Ca không còn tồn tại.");
        return cu;
    }

    private static LocalDateTime batDau(PhanCong pc) {
        return pc.getNgayLam().atTime(pc.getGioBatDau());
    }

    private static boolean doiDinhDanh(PhanCong cu, PhanCong moi) {
        return !cu.getNgayLam().equals(moi.getNgayLam()) || cu.getCaLam() != moi.getCaLam()
                || !cu.getNhanVien().getMaNV().equals(moi.getNhanVien().getMaNV());
    }

    private void kiemTraThayDoi(Connection c, PhanCong cu, PhanCong moi, LocalDateTime luc) throws SQLException {
        boolean dangDienRa = !batDau(cu).isAfter(luc);
        LocalDateTime ketThuc = moi.getNgayLam().atTime(moi.getGioKetThuc());
        if (!cu.getNgayLam().atTime(cu.getGioKetThuc()).isAfter(luc))
            throw new IllegalArgumentException("Không sửa phân công đã kết thúc.");
        if (dangDienRa && (!batDau(cu).equals(batDau(moi)) || cu.getCaLam() != moi.getCaLam()))
            throw new IllegalArgumentException("Ca đang diễn ra phải giữ nguyên ngày, ca và giờ bắt đầu.");
        if (dangDienRa ? !ketThuc.isAfter(luc) : !batDau(moi).isAfter(luc))
            throw new IllegalArgumentException("Giờ mới phải còn hiệu lực tại thời điểm lưu.");

        var anhHuong = dao.layAnhHuong(c, cu);
        if (!anhHuong.daPhatSinh())
            return;
        if (doiDinhDanh(cu, moi) || !cu.getMaPhongHienThi().equals(moi.getMaPhongHienThi())
                || !cu.getGioBatDau().equals(moi.getGioBatDau()))
            throw new IllegalArgumentException("Ca đã có lịch hẹn hoặc phiếu khám. Giữ nguyên nhân viên, phòng, ngày, ca và giờ bắt đầu.");
        if (!moi.getGioKetThuc().isBefore(cu.getGioKetThuc()))
            return;
        if (anhHuong.dangKham())
            throw new IllegalArgumentException("Nha sĩ đang khám. Không thể rút ngắn ca làm việc.");
        if (anhHuong.lichKetThucMuonNhat() != null && moi.getGioKetThuc().isBefore(anhHuong.lichKetThucMuonNhat()))
            throw new IllegalArgumentException("Giờ kết thúc mới phải bao trọn lịch hẹn của ca.");
        if (anhHuong.mocKhamMuonNhat() != null && !ketThuc.isAfter(anhHuong.mocKhamMuonNhat()))
            throw new IllegalArgumentException("Giờ kết thúc mới phải sau thời điểm nghiệp vụ khám đã ghi nhận.");
    }

    public void huy(String ma) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
                PhanCong cu = timCa(c, ma);
                if (dao.layAnhHuong(c, cu).daPhatSinh())
                    throw new IllegalArgumentException("Không hủy ca đã có lịch hẹn hoặc phiếu khám.");
                if (!batDau(cu).isAfter(LocalDateTime.now(dongHo)))
                    throw new IllegalArgumentException("Chỉ hủy phân công chưa bắt đầu.");
                dao.xoa(c, ma);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
