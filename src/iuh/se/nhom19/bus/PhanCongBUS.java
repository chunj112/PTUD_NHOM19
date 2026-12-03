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

    public int xepNgay(LocalDate ngay) throws SQLException, IOException {
        if (ngay == null)
            throw new IllegalArgumentException("Chọn ngày làm việc cần xếp ca.");
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
                List<PhanCong> phanCong = XepCaLam.lapLich(ngay, LocalDateTime.now(dongHo),
                        new NhanVienDAO().layTatCa(c), dao.layPhong(c), dao.layKhoang(c, ngay.minusDays(7), ngay));
                for (PhanCong pc : phanCong)
                    dao.luu(c, pc, null, taoMa(pc));
                c.commit();
                return phanCong.size();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public String luu(PhanCong pc) throws SQLException, IOException {
        if (pc == null || pc.getNhanVien() == null || pc.getNgayLam() == null || pc.getCaLam() == null
                || pc.getGioBatDau() == null || pc.getGioKetThuc() == null)
            throw new IllegalArgumentException("Chọn đủ nhân viên, phòng, ngày, ca, giờ.");
        if (!pc.getGioBatDau().isBefore(pc.getGioKetThuc()))
            throw new IllegalArgumentException("Giờ kết thúc phải sau giờ bắt đầu.");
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
                LocalDateTime luc = LocalDateTime.now(dongHo);
                PhanCong cu = maCu == null ? null : timCa(c, maCu);
                boolean doiCa = cu == null || doiPhanCong(cu, pc);
                if (doiCa) {
                    CaLam ca = pc.getCaLam();
                    if (!ca.dungKhung(pc.getGioBatDau(), pc.getGioKetThuc()))
                        throw new IllegalArgumentException(ca + " có giờ cố định "
                                + ca.getGioSomNhat() + "–" + ca.getGioMuonNhat() + ".");
                    xacDinhPhong(c, pc);
                }
                if (cu == null && !batDau(pc).isAfter(luc))
                    throw new IllegalArgumentException("Chỉ thêm phân công có giờ bắt đầu trong tương lai.");
                if (cu != null)
                    kiemTraThayDoi(c, cu, pc, luc);
                if (doiCa)
                    kiemTraDinhMuc(pc, dao.layKhoang(c, pc.getNgayLam(), pc.getNgayLam()));
                String maMoi = cu == null || doiDinhDanh(cu, pc) ? taoMa(pc) : maCu;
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

    private void xacDinhPhong(Connection c, PhanCong pc) throws SQLException {
        PhongKham phong = pc.getPhong();
        boolean leTan = pc.getNhanVien().getChucVu() == ChucVu.LE_TAN;
        if (leTan && phong != null && !phong.isBanLeTan())
            throw new IllegalArgumentException("Lễ tân chỉ được phân công tại bàn P001.");
        if (!leTan && (phong == null || !phong.isPhongDieuTri()))
            throw new IllegalArgumentException("Chọn phòng khám PK001, PK002 hoặc PK003.");
        String maPhong = leTan ? PhongKham.MA_BAN_LE_TAN : phong.getMaPhong();
        pc.setPhong(dao.layPhong(c).stream().filter(p -> maPhong.equals(p.getMaPhong())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Vị trí " + maPhong + " chưa được mở. Kiểm tra SQL ba ca.")));
    }

    private static void kiemTraDinhMuc(PhanCong pc, List<PhanCong> caNgay) {
        NhanVien nv = pc.getNhanVien();
        int soCa = 0;
        for (PhanCong khac : caNgay) {
            if (Objects.equals(khac.getMaPC(), pc.getMaPC()))
                continue;
            boolean trung = khac.trungCa(pc.getCaLam());
            if (nv.getMaNV().equals(khac.getNhanVien().getMaNV())) {
                if (trung)
                    throw new IllegalArgumentException("Nhân viên đã có ca hoặc bị trùng giờ.");
                soCa++;
            }
            if (trung && pc.getMaPhongHienThi().equals(khac.getMaPhongHienThi())
                    && nv.getChucVu() == khac.getNhanVien().getChucVu())
                throw new IllegalArgumentException(pc.getMaPhongHienThi() + " đã có "
                        + nv.getChucVu().getTenHienThi() + " trong ca này.");
        }
        if (soCa >= 2)
            throw new IllegalArgumentException("Mỗi nhân viên được làm tối đa 2 ca trong một ngày.");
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

    private static String taoMa(PhanCong pc) {
        return "PC-" + pc.getCaLam().name() + "-" + pc.getNgayLam().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + pc.getNhanVien().getMaNV();
    }

    private static boolean doiDinhDanh(PhanCong cu, PhanCong moi) {
        return !cu.getNgayLam().equals(moi.getNgayLam()) || cu.getCaLam() != moi.getCaLam()
                || !cu.getNhanVien().getMaNV().equals(moi.getNhanVien().getMaNV());
    }

    private static boolean doiPhanCong(PhanCong cu, PhanCong moi) {
        return doiDinhDanh(cu, moi) || !cu.getMaPhongHienThi().equals(moi.getMaPhongHienThi())
                || !cu.getGioBatDau().equals(moi.getGioBatDau()) || !cu.getGioKetThuc().equals(moi.getGioKetThuc());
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
