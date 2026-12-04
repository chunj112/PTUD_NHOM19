package iuh.se.nhom19.bus;

import iuh.se.nhom19.entity.enums.*;

import java.io.IOException;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.record.DeXuatTaiKham;
import iuh.se.nhom19.entity.record.GoiDieuTri;
import iuh.se.nhom19.utils.PhienDangNhap;
import iuh.se.nhom19.utils.ThoiGian;
import iuh.se.nhom19.utils.QuyTacDatLich;

public class TiepNhanBUS {
    private final PhienDangNhap phien;
    private final Clock dongHo;
    private final PhanCongDAO phanCongDAO = new PhanCongDAO();
    private final LichHenDAO lichHenDAO = new LichHenDAO();
    private final BenhNhanDAO benhNhanDAO = new BenhNhanDAO();
    private final HoSoBenhAnDAO hoSoDAO = new HoSoBenhAnDAO();
    private final PhieuKhamDAO phieuDAO = new PhieuKhamDAO();
    private final BoDemDAO boDemDAO = new BoDemDAO();

    public TiepNhanBUS(PhienDangNhap phien) {
        this(phien, ThoiGian.layDongHo());
    }

    public TiepNhanBUS(PhienDangNhap phien, Clock dongHo) {
        this.phien = phien;
        this.dongHo = dongHo;
    }

    private void kiemTraQuyen() {
        if (phien == null || !phien.daDangNhap() || phien.getTaiKhoan().getNhanVien().getChucVu() != ChucVu.LE_TAN)
            throw new IllegalArgumentException("Chỉ Lễ tân được đặt lịch và tiếp nhận.");
    }

    public List<PhanCong> layCa(LocalDate ngay) throws SQLException, IOException {
        kiemTraQuyen();
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return phanCongDAO.layCaDatLich(c, ngay);
        }
    }

    public List<DichVu> layDichVuDatLich() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return new DichVuDAO().layDangApDung(c);
        }
    }

    public List<GoiDieuTri> layGoiDieuTriDatLich() throws SQLException, IOException {
        kiemTraQuyen();
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return new GoiDieuTriDAO().layDatLich(c);
        }
    }

    public List<LichHen> layLich(LocalDate tu, LocalDate den) throws SQLException, IOException {
        return layLich(tu, den, false);
    }

    public List<LichHen> layLich(LocalDate tu, LocalDate den, boolean baoGomDaHuy) throws SQLException, IOException {
        kiemTraQuyen();
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            List<LichHen> ds = lichHenDAO.layDanhSach(c, tu, den, baoGomDaHuy);
            LocalDateTime luc = LocalDateTime.now(dongHo).withNano(0);
            if (ds.stream().noneMatch(h -> canHuyLichTre(h, ds, luc))
                    || !GiaoDichDAO.coCot(c, "LichHen", "maPC") || !GiaoDichDAO.coHuyLichMem(c))
                return ds;
            return capNhatLichTre(c, tu, den, baoGomDaHuy);
        }
    }

    private List<LichHen> capNhatLichTre(Connection c, LocalDate tu, LocalDate den, boolean baoGomDaHuy)
            throws SQLException {
        c.setAutoCommit(false);
        try {
            GiaoDichDAO.khoa(c);
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            LocalDateTime luc = LocalDateTime.now(dongHo).withNano(0);
            List<LichHen> ds = lichHenDAO.layDanhSach(c, tu, den, baoGomDaHuy);
            var cho = ds.stream().filter(h -> h.getTrangThai().conChoTiepNhan())
                    .sorted(Comparator.comparing(LichHen::getNgayHen).thenComparing(LichHen::getGioBatDau).reversed())
                    .toList();
            boolean daHuy = false;
            for (LichHen h : cho) {
                if (!canHuyLichTre(h, ds, luc)) continue;
                huyLichCho(c, h);
                daHuy = true;
            }
            var ketQua = daHuy ? lichHenDAO.layDanhSach(c, tu, den, baoGomDaHuy) : ds;
            c.commit();
            return ketQua;
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        }
    }

    private static boolean canHuyLichTre(LichHen h, List<LichHen> ds, LocalDateTime luc) {
        if (!h.getTrangThai().conChoTiepNhan() || !luc.isAfter(h.getNgayHen().atTime(h.getGioBatDau())))
            return false;
        if (h.getNgayHen().isBefore(luc.toLocalDate())) return true;
        PhanCong ca = h.getPhanCong();
        return ca == null || ca.getGioKetThuc() == null
                || h.getGioBatDau().isBefore(ca.getGioBatDau()) || h.getGioKetThuc().isAfter(ca.getGioKetThuc())
                || QuyTacDatLich.gioNhanTre(ca, h, ds, luc).isEmpty() && !coTheTrongSauLuotDangCho(ca, h, ds, luc);
    }

    private static boolean coTheTrongSauLuotDangCho(PhanCong ca, LichHen hen, List<LichHen> ds, LocalDateTime luc) {
        // Lượt đã tiếp nhận chưa có giờ hoàn tất thực tế có thể kết thúc sớm hơn dự kiến.
        var lichCoGioChacChan = ds.stream()
                .filter(h -> h.getTrangThai() != TrangThaiLichHen.DA_DEN || h.getThoiDiemHoanTatKham() != null
                        || !h.getNgayHen().equals(hen.getNgayHen()) || !h.getNhaSi().getMaNV().equals(hen.getNhaSi().getMaNV())
                        || h.getGioBatDau().isAfter(luc.toLocalTime()))
                .toList();
        return lichCoGioChacChan.size() < ds.size()
                && QuyTacDatLich.gioNhanTre(ca, hen, lichCoGioChacChan, luc.plusMinutes(QuyTacDatLich.PHUT_DEM_NHA_SI)).isPresent();
    }

    public DeXuatTaiKham layDeXuat(String ma) throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);return new DeXuatTaiKhamDAO().tim(c,ma);}
    }

    public record HoSoTraCuu(BenhNhan benhNhan, boolean coHoSo) { }

    /** Mã nội bộ chỉ dùng cho lịch đã lưu. Tra cứu do Lễ tân nhập dùng đúng SĐT. */
    public List<HoSoTraCuu> traCuuHoSo(String maBenhNhan, String sdt) throws SQLException, IOException {
        kiemTraQuyen();
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            List<BenhNhan> ds;
            if (maBenhNhan != null) {
                BenhNhan b = benhNhanDAO.timTheoMa(c, maBenhNhan);
                if (b == null)
                    throw new IllegalArgumentException("Không xác minh được mã bệnh nhân gắn với lịch hẹn.");
                ds = List.of(b);
            } else {
                kiemTraSDT(sdt);
                ds = benhNhanDAO.layTheoSDT(c, sdt, false);
            }
            List<HoSoTraCuu> ketQua = new ArrayList<>();
            for (BenhNhan b : ds)
                ketQua.add(new HoSoTraCuu(b, hoSoDAO.daCoHoSo(c, b.getMaBN())));
            return ketQua;
        }
    }

    public void kiemTraSDT(String sdt) {
        if (sdt == null || !sdt.matches("0[0-9]{9}"))
            throw new IllegalArgumentException("SĐT phải có 10 số, bắt đầu bằng 0.");
    }

    public static final class ThoiLuongLichHenDaDoi extends IllegalArgumentException {
        private final List<DichVuLichHen> dichVuDuKien;

        public ThoiLuongLichHenDaDoi(int phutCu, int phutMoi, List<DichVuLichHen> dichVuDuKien) {
            super("Thời lượng đã đổi từ " + phutCu + " thành " + phutMoi
                    + " phút. Kiểm tra giờ hẹn rồi xác nhận lại.");
            this.dichVuDuKien = List.copyOf(dichVuDuKien);
        }

        public List<DichVuLichHen> dichVuDuKien() {
            return dichVuDuKien;
        }
    }

    public String luuLich(LichHen h, String maCa) throws SQLException, IOException {
        return luuLich(h, maCa, null);
    }

    public String luuLich(LichHen h, String maCa, Integer phutDaXacNhan) throws SQLException, IOException {
        kiemTraQuyen();
        kiemTraSDT(h.getSoDienThoai());
        if (h.getHoTen() == null || h.getHoTen().isBlank() || h.getHoTen().length() > 120)
            throw new IllegalArgumentException("Nhập họ tên, tối đa 120 ký tự.");
        if (h.getLyDoKham() != null && h.getLyDoKham().length() > 1000)
            throw new IllegalArgumentException("Lý do khám tối đa 1000 ký tự.");
        if (h.getNgayHen() == null || h.getGioBatDau() == null)
            throw new IllegalArgumentException("Chọn ngày và giờ hẹn.");
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                GiaoDichDAO.canLuocDoMoi(c);
                if (!lichHenDAO.coDichVuDuKien(c))
                    throw new IllegalArgumentException("Cần chạy database/04_DAT_LICH_DICH_VU.sql trong SSMS trước khi lưu lịch.");
                // Kiểm tra lại sau khi lấy khóa: giờ có thể đã trôi qua khi chờ transaction.
                LocalDateTime luc = LocalDateTime.now(dongHo).withNano(0);
                if (h.getNgayHen().isBefore(luc.toLocalDate()))
                    throw new IllegalArgumentException("Không chọn ngày hẹn trong quá khứ.");
                if (!LocalDateTime.of(h.getNgayHen(), h.getGioBatDau()).isAfter(luc))
                    throw new IllegalArgumentException("Giờ hẹn hôm nay phải sau giờ hiện tại.");
                boolean them = h.getMaLH() == null;
                LichHen cu = null;
                if (!them) {
                    cu = lichHenDAO.khoaLich(c, h.getMaLH());
                    if (cu == null || !cu.getTrangThai().conChoTiepNhan())
                        throw new IllegalArgumentException("Chỉ sửa lịch còn chờ tiếp nhận. Lịch đã tiếp nhận hoặc đã hủy chỉ được xem.");
                    if (!cu.getSoDienThoai().equals(h.getSoDienThoai()) || !cu.getHoTen().trim().equals(h.getHoTen().trim()))
                        throw new IllegalArgumentException("Không đổi bệnh nhân hoặc SĐT của lịch hẹn đã lưu.");
                    h.setBenhNhan(cu.getBenhNhan());
                } else if (h.getMaBN() != null) {
                    xacDinhBenhNhan(c, h.getSoDienThoai(), h.getMaBN(), h.getHoTen());
                }
                if(cu!=null) h.setDeXuatTaiKham(cu.getDeXuatTaiKham());
                // Đọc lại danh mục trong transaction, không tin thời lượng gửi từ GUI.
                // Dòng đã lưu giữ nguyên thời lượng cũ nếu vẫn chọn dịch vụ đó.
                List<DichVuLichHen> duKien = new ArrayList<>();
                Set<String> daChon = new HashSet<>();
                for (DichVuLichHen d : h.getDichVuDuKien()) {
                    if (d == null || !daChon.add(d.getMaDV()))
                        throw new IllegalArgumentException("Dịch vụ dự kiến không được trùng.");
                    DichVuLichHen cuDichVu = null;
                    if (cu != null)
                        for (DichVuLichHen x : cu.getDichVuDuKien())
                            if (x.getMaDV().equals(d.getMaDV())) cuDichVu = x;
                    DichVu dv = new DichVuDAO().timTheoMa(c,d.getMaDV());
                    boolean giuThoiLuongCu = cuDichVu != null && cuDichVu.getThoiLuong() == d.getThoiLuong();
                    if (dv == null || (!dv.isDangApDung() && !giuThoiLuongCu))
                        throw new IllegalArgumentException("Dịch vụ đã ngừng áp dụng. Chọn lại dịch vụ.");
                    duKien.add(giuThoiLuongCu ? cuDichVu : new DichVuLichHen(dv,dv.getTenDV(),dv.getThoiGianThucHien()));
                }
                h.setDichVuDuKien(duKien);
                int phut = QuyTacDatLich.tongPhut(duKien);
                PhanCong ca = phanCongDAO.khoaCa(c, maCa, h.getNgayHen());
                if (ca == null)
                    throw new IllegalArgumentException("Chọn ca còn hiệu lực có đủ nha sĩ và y tá.");
                h.setNhaSi(ca.getNhanVien());
                phut=DeXuatTaiKhamBUS.kiemTraDat(c,h,cu,phut);
                if (phutDaXacNhan != null && phutDaXacNhan != phut)
                    throw new ThoiLuongLichHenDaDoi(phutDaXacNhan, phut, duKien);
                // Không cho phép cộng giờ tràn sang ngày mới.
                if (h.getGioBatDau().toSecondOfDay() + phut * 60 >= 24 * 3600)
                    throw new IllegalArgumentException("Khoảng hẹn phải kết thúc trong ngày.");
                h.setGioKetThuc(h.getGioBatDau().plusMinutes(phut));
                if (h.getGioBatDau().isBefore(ca.getGioBatDau())
                        || h.getGioKetThuc().isAfter(ca.getGioKetThuc())
                        || h.getGioKetThuc().isBefore(h.getGioBatDau()))
                    throw new IllegalArgumentException("Toàn bộ thời lượng dịch vụ phải nằm trong ca nha sĩ.");
                h.setNhaSi(ca.getNhanVien());
                h.setPhanCong(ca);
                if (lichHenDAO.trungSDT(c, h))
                    throw new IllegalArgumentException("Bệnh nhân/SĐT đã có lịch trùng giờ.");
                int phutDem = QuyTacDatLich.phutDemNhaSi(cu, h.getNgayHen(), h.getNhaSi().getMaNV(),
                        h.getGioBatDau(), h.getGioKetThuc());
                if (lichHenDAO.trungGio(c, h, phutDem))
                    throw new IllegalArgumentException(phutDem == 0
                            ? "Nha sĩ đã có lịch trùng giờ. Chọn giờ khác."
                            : "Nha sĩ đã có lịch trùng giờ hoặc chưa đủ " + phutDem
                                    + " phút đệm giữa hai lịch hẹn. Chọn giờ khác.");
                if (them)
                    h.setMaLH("LH-" + h.getNgayHen().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                            + String.format(Locale.ROOT, "%03d", boDemDAO.laySo(c, "LICH_HEN", h.getNgayHen())));
                lichHenDAO.luu(c, h, them);
                lichHenDAO.luuDichVu(c, h);
                DeXuatTaiKhamBUS.daDat(c,h);
                c.commit();
                return h.getMaLH();
            } catch (SQLException | RuntimeException loi) {
                c.rollback();
                throw loi;
            }
        }
    }

    public void huyLich(String ma) throws SQLException, IOException {
        kiemTraQuyen();
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                LichHen h = lichHenDAO.khoaLich(c, ma);
                if (h == null || !h.getTrangThai().conChoTiepNhan())
                    throw new IllegalArgumentException("Lịch đã tiếp nhận, đã hủy hoặc không còn tồn tại.");
                GiaoDichDAO.canHuyLichMem(c);
                huyLichCho(c, h);
                c.commit();
            } catch (SQLException | RuntimeException loi) {
                c.rollback();
                throw loi;
            }
        }
    }

    private void huyLichCho(Connection c, LichHen h) throws SQLException {
        lichHenDAO.huyLich(c, h.getMaLH());
        DeXuatTaiKhamBUS.huyLich(c, h);
        h.setTrangThai(TrangThaiLichHen.DA_HUY);
    }

    public static final class LichHenTuDongHuy extends IllegalArgumentException {
        public LichHenTuDongHuy(String lyDo) {
            super(lyDo + " Lịch đã chuyển sang Đã hủy.");
        }
    }

    private LichHenTuDongHuy huyLichTre(Connection c, LichHen hen, String lyDo) throws SQLException {
        GiaoDichDAO.canHuyLichMem(c);
        huyLichCho(c, hen);
        c.commit();
        return new LichHenTuDongHuy(lyDo);
    }

    public PhieuKham tiepNhan(String maLH, String maCa, BenhNhan thongTin, String lyDo)
            throws SQLException, IOException {
        kiemTraQuyen();
        if (thongTin == null || thongTin.getHoTen() == null || thongTin.getHoTen().isBlank()
                || thongTin.getHoTen().length() > 120)
            throw new IllegalArgumentException("Nhập họ tên hợp lệ, tối đa 120 ký tự.");
        kiemTraSDT(thongTin.getSoDienThoai());
        if (lyDo == null || lyDo.isBlank() || lyDo.length() > 1000)
            throw new IllegalArgumentException("Nhập lý do khám, tối đa 1000 ký tự.");
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                GiaoDichDAO.canLuocDoMoi(c);
                LocalDateTime luc = LocalDateTime.now(dongHo).withNano(0);
                LocalDate ngay = luc.toLocalDate();
                LichHen hen = null;
                if (maLH != null) {
                    hen = lichHenDAO.khoaLich(c, maLH);
                    if (hen != null && hen.getTrangThai() == TrangThaiLichHen.DA_HUY) {
                        c.commit();
                        throw new LichHenTuDongHuy("Lịch hẹn vừa được cập nhật.");
                    }
                    if (hen == null || !hen.getTrangThai().conChoTiepNhan())
                        throw new IllegalArgumentException("Lịch đã tiếp nhận hoặc không còn tồn tại.");
                    if (!hen.getSoDienThoai().equals(thongTin.getSoDienThoai()))
                        throw new IllegalArgumentException("SĐT không khớp lịch hẹn.");
                    if (!Objects.equals(hen.getMaPC(), maCa))
                        throw new IllegalArgumentException("Ca không khớp lịch hẹn.");
                    if (hen.getNgayHen().isBefore(ngay))
                        throw huyLichTre(c, hen, "Đã qua ngày hẹn.");
                    if (hen.getNgayHen().isAfter(ngay))
                        throw new IllegalArgumentException("Chỉ tiếp nhận lịch hẹn của hôm nay.");
                }
                PhanCong ca = phanCongDAO.khoaCa(c, maCa, ngay, hen != null);
                boolean denTre = hen != null && luc.toLocalTime().isAfter(hen.getGioBatDau());
                if (ca == null || !luc.toLocalTime().isBefore(ca.getGioKetThuc())) {
                    if (denTre) throw huyLichTre(c, hen, "Ca nha sĩ của lịch hẹn đã kết thúc hoặc hết hiệu lực.");
                    throw new IllegalArgumentException("Chọn ca nha sĩ hôm nay còn hiệu lực.");
                }
                if (hen == null && luc.toLocalTime().isBefore(ca.getGioBatDau()))
                    throw new IllegalArgumentException("Chọn ca nha sĩ đang diễn ra khi tiếp nhận không hẹn.");
                if (hen != null && (!hen.getNhaSi().getMaNV().equals(ca.getNhanVien().getMaNV())
                        || hen.getGioBatDau().isBefore(ca.getGioBatDau())
                        || hen.getGioKetThuc().isAfter(ca.getGioKetThuc()))) {
                    if (denTre) throw huyLichTre(c, hen, "Ca phân công của lịch hẹn đã thay đổi.");
                    throw new IllegalArgumentException("Ca không khớp nha sĩ và giờ của lịch hẹn.");
                }
                if (denTre) {
                    var lichTrongNgay = lichHenDAO.layDanhSach(c, ngay, ngay);
                    var gio = QuyTacDatLich.gioNhanTre(ca, hen, lichTrongNgay, luc);
                    if (gio.isEmpty()) {
                        if (coTheTrongSauLuotDangCho(ca, hen, lichTrongNgay, luc))
                            throw new IllegalArgumentException("Ca có thể còn thời gian sau khi nha sĩ hoàn tất lượt trước. "
                                    + "Lịch vẫn chờ tiếp nhận.");
                        throw huyLichTre(c, hen, "Ca đã đặt không còn khoảng trống đủ thời lượng dự kiến.");
                    }
                    if (gio.get().isAfter(luc.toLocalTime()))
                        throw new IllegalArgumentException("Chưa đủ thời gian khám ngay. Còn khung từ "
                                + gio.get() + " trong ca đã đặt. Lịch vẫn chờ tiếp nhận.");
                    String maNhaSi = ca.getNhanVien().getMaNV();
                    if (phieuDAO.dangKhamKhac(c, maNhaSi, "") || phieuDAO.coPhieuChoDenGio(c, maNhaSi, luc))
                        throw new IllegalArgumentException("Nha sĩ còn lượt đang khám hoặc chờ đến lượt. Lịch vẫn chờ tiếp nhận.");
                }
                // Kiểm tra lại SĐT trong transaction, không tin trạng thái hồ sơ ở GUI.
                String maChon = thongTin.getMaBN();
                if (hen != null && hen.getMaBN() != null) {
                    if (maChon != null && !hen.getMaBN().equals(maChon))
                        throw new IllegalArgumentException("Hồ sơ không khớp bệnh nhân trên lịch hẹn.");
                    maChon = hen.getMaBN();
                }
                BenhNhan b = xacDinhBenhNhan(c, thongTin.getSoDienThoai(), maChon, thongTin.getHoTen());
                if (b == null) {
                    if (thongTin.getHoTen() == null || thongTin.getHoTen().isBlank()
                            || thongTin.getHoTen().length() > 120)
                        throw new IllegalArgumentException("Nhập họ tên hợp lệ.");
                    if (thongTin.getNgaySinh() == null || thongTin.getNgaySinh().isAfter(ngay))
                        throw new IllegalArgumentException("Nhập ngày sinh hợp lệ.");
                    if (thongTin.getDiaChi() != null && thongTin.getDiaChi().length() > 255)
                        throw new IllegalArgumentException("Địa chỉ tối đa 255 ký tự.");
                    GiaoDichDAO.canMaBenhNhanTheoThang(c);
                    int soBenhNhan = boDemDAO.laySo(c, "BENH_NHAN_THANG", ngay.withDayOfMonth(1));
                    b = new BenhNhan(dinhDangMaBenhNhan(ngay, soBenhNhan), thongTin.getHoTen().trim(),
                            thongTin.isGioiTinh(), thongTin.getNgaySinh(), thongTin.getSoDienThoai(), thongTin.getDiaChi());
                    benhNhanDAO.them(c, b);
                }
                if (phieuDAO.coPhieuChuaHoanTat(c, b.getMaBN(), ngay))
                    throw new IllegalArgumentException(
                            "Bệnh nhân đã có phiếu chờ/đang khám hôm nay. Không tiếp nhận trùng.");
                hoSoDAO.taoNeuChuaCo(c, b.getMaBN());
                int so = boDemDAO.laySo(c, "STT_KHAM", ngay);
                PhieuKham p = new PhieuKham();
                p.setMaPhieuKham(
                        "PK" + ngay.format(DateTimeFormatter.BASIC_ISO_DATE) + String.format(Locale.ROOT, "%06d", so));
                p.setBenhNhan(b);
                p.setMaLH(maLH);
                p.setPhanCong(ca);
                p.setNhaSi(ca.getNhanVien());
                p.setPhong(ca.getPhong());
                p.setNgayCapSo(ngay);
                p.setNgayKham(ngay);
                p.setSoThuTu(so);
                p.setTrangThaiKham(TrangThaiKham.CHO_KHAM);
                p.setLyDo(lyDo);
                p.setThoiDiemTiepNhan(luc);
                phieuDAO.them(c, p, Timestamp.valueOf(luc));
                DeXuatTaiKhamBUS.ganPhieuHen(c,p,hen);
                if (maLH != null)
                    lichHenDAO.danhDauDaDen(c, maLH, b.getMaBN());
                c.commit();
                return p;
            } catch (LichHenTuDongHuy daHuy) {
                throw daHuy;
            } catch (SQLException | RuntimeException loi) {
                c.rollback();
                throw loi;
            }
        }
    }

    private BenhNhan xacDinhBenhNhan(Connection c, String sdt, String maChon, String hoTen) throws SQLException {
        List<BenhNhan> ds = benhNhanDAO.layTheoSDT(c, sdt, true);
        if (maChon == null && ds.isEmpty())
            return null;
        if (maChon == null && ds.size() > 1)
            throw new IllegalArgumentException("Có nhiều bệnh nhân cùng SĐT. Hãy chọn đúng người sau khi tra cứu.");
        BenhNhan b = maChon == null ? ds.getFirst() : ds.stream()
                .filter(n -> maChon.equals(n.getMaBN())).findFirst().orElse(null);
        if (b == null || !b.getHoTen().trim().equalsIgnoreCase(hoTen.trim()))
            throw new IllegalArgumentException("Thông tin không khớp hồ sơ. Tra cứu và xác minh lại bệnh nhân.");
        return b;
    }

    private static String dinhDangMaBenhNhan(LocalDate ngay, int so) {
        if (ngay == null || so <= 0)
            throw new IllegalArgumentException("Ngày tạo hoặc số thứ tự bệnh nhân không hợp lệ.");
        String ma = "BN" + ngay.format(DateTimeFormatter.ofPattern("yyMM")) + String.format(Locale.ROOT, "%04d", so);
        if (ma.length() > 20)
            throw new IllegalArgumentException("Mã bệnh nhân vượt độ dài cho phép.");
        return ma;
    }
}
