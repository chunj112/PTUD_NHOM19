import java.io.PrintStream;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.regex.*;

import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;
import iuh.se.nhom19.entity.thanhtoan.HoaDon;
import iuh.se.nhom19.dao.nhansu.PhanCongDAO;
import iuh.se.nhom19.bus.hosobenhan.HoSoBenhNhanBUS;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.thanhtoan.ThuNganBUS;
import iuh.se.nhom19.bus.tiepnhan.DanhSachChoKhamBUS;
import iuh.se.nhom19.bus.tiepnhan.TiepNhanBUS;
import iuh.se.nhom19.bus.tiepnhan.YTaBUS;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.utils.validation.QuyTacDatLich;

/**
 * Kiểm thử BUS/DAO trên SQL Server bằng các bảng # cục bộ của một kết nối.
 * Driver kiểm thử chuyển tên bảng nghiệp vụ sang bảng # và giữ kết nối sống.
 * Commit/rollback vẫn chạy thật, dữ liệu bảng # tự hết khi đóng kết nối.
 * SQL Server bỏ qua FK trên bảng #, nên bài này không xác minh FK production.
 */
public class KiemThuSQLPrompt01 {
    private static final String TIEN_TO = "#DF01";
    private static final List<String> BANG = List.of("PhongKham", "NhanVien", "TaiKhoan", "PhanCong",
            "BenhNhan", "HoSoBenhAn", "LichHen", "DichVu", "LichHenDichVu", "PhieuKham",
            "ChiTietPhieuKham", "HoaDon", "ChiTietHoaDon", "ThanhToan", "BoDemTheoNgay");
    private static final Pattern TEN_BANG = Pattern.compile("\\bdbo\\.(" + String.join("|", BANG) + ")\\b");
    private static int soKiemTra;
    private final Connection ketNoi;
    private final LocalDate ngay = ThoiGian.homNay();
    private final Clock dongHo = Clock.fixed(ThoiGian.homNay().atTime(18, 0)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant(), ZoneId.of("Asia/Ho_Chi_Minh"));
    private final PhienDangNhap leTan = phien("NV002", ChucVu.LE_TAN);
    private final PhienDangNhap nhaSi = phien("NV003", ChucVu.NHA_SI);
    private final PhienDangNhap yTa = phien("NV004", ChucVu.Y_TA);

    private KiemThuSQLPrompt01(Connection ketNoi) {
        this.ketNoi = ketNoi;
    }

    private static void can(boolean dung, String ten) {
        if (!dung) throw new AssertionError(ten);
        System.out.println("PASS " + (++soKiemTra) + " - " + ten);
    }

    @FunctionalInterface
    private interface ThaoTac { void chay() throws Exception; }

    private static void biChan(ThaoTac viec, String ten) throws Exception {
        try {
            viec.chay();
        } catch (IllegalArgumentException | SecurityException | SQLException dung) {
            can(true, ten);
            return;
        }
        throw new AssertionError("Chưa chặn " + ten);
    }

    private static PhienDangNhap phien(String ma, ChucVu cv) {
        NhanVien nv = new NhanVien();
        nv.setMaNV(ma);
        nv.setChucVu(cv);
        nv.setTrangThaiLamViec(true);
        TaiKhoan tk = new TaiKhoan();
        tk.setMaTaiKhoan("TK" + ma.substring(2));
        tk.setNhanVien(nv);
        tk.setTrangThaiHoatDong(true);
        PhienDangNhap p = new PhienDangNhap();
        p.batDau(tk);
        return p;
    }

    private static String doiBang(String sql) {
        String doi = TEN_BANG.matcher(sql).replaceAll(TIEN_TO + "$1");
        // Metadata phải đọc ở tempdb để phản ánh CHECK/cột thật của các bảng #.
        doi = doi.replace("FROM sys.check_constraints", "FROM tempdb.sys.check_constraints");
        doi = doi.replace("OBJECT_ID('" + TIEN_TO, "OBJECT_ID('tempdb.." + TIEN_TO);
        doi = doi.replace("OBJECT_ID(N'" + TIEN_TO, "OBJECT_ID(N'tempdb.." + TIEN_TO);
        doi = doi.replace("COL_LENGTH('" + TIEN_TO, "COL_LENGTH('tempdb.." + TIEN_TO);
        doi = doi.replace("OBJECT_ID(N'dbo.CK_LichHen_TrangThai',N'C') IS NOT NULL",
                "EXISTS(SELECT 1 FROM tempdb.sys.check_constraints WHERE name='CK_LichHen_TrangThai' "
                        + "AND parent_object_id=OBJECT_ID('tempdb.." + TIEN_TO + "LichHen'))");
        doi = doi.replace("SELECT COL_LENGTH(?,?)",
                "SELECT COL_LENGTH('tempdb..'+REPLACE(?,'dbo.','" + TIEN_TO + "'),?)");
        return doi;
    }

    private static Object goi(Object goc, Method ham, Object[] thamSo) throws Throwable {
        try { return ham.invoke(goc, thamSo); }
        catch (InvocationTargetException loi) { throw loi.getCause(); }
    }

    private Connection ketNoiDAO() {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class<?>[]{Connection.class},
                (proxy, ham, thamSo) -> {
                    if (ham.getName().equals("close")) return null;
                    if (ham.getName().equals("prepareStatement") && thamSo[0] instanceof String sql) {
                        thamSo[0] = doiBang(sql);
                        return goi(ketNoi, ham, thamSo);
                    }
                    if (ham.getName().equals("createStatement")) {
                        Statement lenh = (Statement) goi(ketNoi, ham, thamSo);
                        return Proxy.newProxyInstance(Statement.class.getClassLoader(), new Class<?>[]{Statement.class},
                                (p, h, a) -> {
                                    if (a != null && a.length > 0 && a[0] instanceof String sql)
                                        a[0] = doiBang(sql);
                                    return goi(lenh, h, a);
                                });
                    }
                    return goi(ketNoi, ham, thamSo);
                });
    }

    private void lenh(String sql) throws Exception {
        try (Statement s = ketNoi.createStatement()) { s.execute(doiBang(sql)); }
    }

    private long dem(String sql) throws Exception {
        try (Statement s = ketNoi.createStatement(); ResultSet r = s.executeQuery(doiBang(sql))) {
            r.next(); return r.getLong(1);
        }
    }

    private void taoBangTam() throws Exception {
        String ddl = Files.readString(Path.of("database/01_TAO_CSDL_VA_RANG_BUOC.sql"), StandardCharsets.UTF_8);
        ddl = ddl.substring(ddl.indexOf("-- 1. PHÒNG"), ddl.indexOf("-- Nhân viên dùng sequence"));
        lenh("SET ANSI_NULLS ON; SET QUOTED_IDENTIFIER ON; SET ANSI_PADDING ON; SET ANSI_WARNINGS ON; "
                + "SET ARITHABORT ON; SET CONCAT_NULL_YIELDS_NULL ON; SET NUMERIC_ROUNDABORT OFF; " + ddl);
        lenh("INSERT dbo.PhongKham(maPhong,tenPhong) VALUES('PK01',N'Phòng tạm 01')");
        for (PhienDangNhap p : List.of(leTan, nhaSi, yTa)) {
            String ma = p.getTaiKhoan().getNhanVien().getMaNV();
            String cv = p.getTaiKhoan().getNhanVien().getChucVu().name();
            lenh("INSERT dbo.NhanVien(maNV,hoTen,gioiTinh,ngaySinh,soDienThoai,chucVu) VALUES('"
                    + ma + "',N'Nhân viên tạm',N'Nam','19900101','0900000001','" + cv + "')");
            lenh("INSERT dbo.TaiKhoan(maTaiKhoan,maNV,tenDangNhap,matKhau) VALUES('"
                    + p.getTaiKhoan().getMaTaiKhoan() + "','" + ma + "','" + ma + "',N'tạm')");
        }
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES"
                + "('PC-TAM-NS','NV003','PK01','" + ngay + "','17:30','23:00','CHIEU'),"
                + "('PC-TAM-YT','NV004','PK01','" + ngay + "','17:30','23:00','CHIEU')");
        lenh("INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien) VALUES"
                + "('DV001',N'Khám răng',N'Lần',150000,15),('DV002',N'Lấy cao răng',N'Lần',250000,30)");
    }

    private LichHen lich(String sdt, String gio) {
        LichHen h = new LichHen();
        h.setHoTen("Bệnh nhân tạm " + sdt);
        h.setSoDienThoai(sdt);
        h.setNgayHen(ngay);
        h.setGioBatDau(LocalTime.parse(gio));
        h.setLyDoKham("Lý do minh họa");
        h.getDichVuDuKien().add(new DichVuLichHen("DV001", "Khám răng", 15));
        return h;
    }

    private BenhNhan benhNhan(String sdt) {
        BenhNhan b = new BenhNhan();
        b.setHoTen("Bệnh nhân tạm " + sdt);
        b.setSoDienThoai(sdt);
        b.setNgaySinh(LocalDate.of(2000, 1, 1));
        b.setGioiTinh(true);
        return b;
    }

    private void kiemTraLuot() throws Exception {
        TiepNhanBUS tiep = new TiepNhanBUS(leTan, dongHo);
        LichHen a = lich("0900000011", "18:30");
        a.setMaLH(tiep.luuLich(a, "PC-TAM-NS"));
        can(dem("SELECT COUNT(*) FROM dbo.LichHen") == 1, "A1 Đặt lịch mới");
        a.setGioBatDau(LocalTime.of(18, 45));
        tiep.luuLich(a, "PC-TAM-NS");
        can(dem("SELECT COUNT(*) FROM dbo.LichHen WHERE gioBatDau='18:45'") == 1, "A2 Sửa lịch");
        tiep.huyLich(a.getMaLH());
        can(dem("SELECT COUNT(*) FROM dbo.LichHen WHERE trangThai='DA_HUY'") == 1
                && dem("SELECT COUNT(*) FROM dbo.LichHenDichVu") == 1, "A3 Hủy giữ lịch và dịch vụ dự kiến");
        biChan(() -> tiep.huyLich(a.getMaLH()), "A4 Hủy lần hai");
        biChan(() -> tiep.luuLich(a, "PC-TAM-NS"), "A5 Sửa lịch đã hủy");
        biChan(() -> tiep.tiepNhan(a.getMaLH(), "PC-TAM-NS", benhNhan(a.getSoDienThoai()), "Khám"),
                "A6 Tiếp nhận lịch đã hủy");
        can(tiep.layLich(ngay, ngay).isEmpty() && tiep.layLich(ngay, ngay, true).size() == 1,
                "A7 Danh sách hoạt động loại lịch hủy, lịch sử giữ lại");
        PhanCong ca = new PhanCongDAO().timTheoMa(ketNoiDAO(), "PC-TAM-NS");
        can(QuyTacDatLich.gioTrong(ca, 15, tiep.layLich(ngay, ngay, true), null,
                LocalDateTime.now(dongHo)).contains(LocalTime.of(18, 45)), "A7b Gợi ý giờ bỏ qua lịch hủy");
        LichHen b = lich(a.getSoDienThoai(), "18:45");
        b.setMaLH(tiep.luuLich(b, "PC-TAM-NS"));
        can(dem("SELECT COUNT(*) FROM dbo.LichHen") == 2, "A8 Đặt cùng giờ/SĐT lịch đã hủy");
        biChan(() -> tiep.luuLich(lich("0900000012", "18:45"), "PC-TAM-NS"), "A9 Trùng lịch còn hiệu lực");
        biChan(() -> tiep.luuLich(lich("0900000012", "19:00"), "CA-SAI"), "A10 Ca không hợp lệ");
        biChan(() -> tiep.luuLich(lich("tên bệnh nhân", "19:00"), "PC-TAM-NS"), "A11 SĐT sai");
        PhieuKham p = tiep.tiepNhan(b.getMaLH(), "PC-TAM-NS", benhNhan(b.getSoDienThoai()), "Khám");
        can(p.getSoThuTu() == 1 && p.getTrangThaiKham() == TrangThaiKham.CHO_KHAM,
                "B1 Tiếp nhận cấp phiếu CHO_KHAM/STT");
        biChan(() -> tiep.tiepNhan(b.getMaLH(), "PC-TAM-NS", benhNhan(b.getSoDienThoai()), "Khám"),
                "B2 Tiếp nhận hai lần");
        biChan(() -> tiep.huyLich(b.getMaLH()), "B3 Hủy lịch đã tiếp nhận");
        HoSoBenhNhanBUS hoSo = new HoSoBenhNhanBUS(leTan);
        can(hoSo.layDanhSach("").isEmpty(), "C1 Tìm rỗng");
        can(hoSo.layDanhSach(b.getSoDienThoai()).getFirst().getMaBN().equals(p.getBenhNhan().getMaBN()),
                "C2 Tra đúng SĐT");
        can(hoSo.layDanhSach("0900000099").isEmpty(), "C3 SĐT chưa có");
        biChan(() -> hoSo.layDanhSach("Bệnh nhân tạm"), "C4 Tìm theo tên");
        biChan(() -> hoSo.layDanhSach(p.getBenhNhan().getMaBN()), "C5 Tìm theo mã");
        BenhNhan sua = p.getBenhNhan();
        sua.setDiaChi("Địa chỉ minh họa");
        hoSo.luu(sua);
        can(hoSo.layDanhSach(sua.getSoDienThoai()).getFirst().getDiaChi().equals("Địa chỉ minh họa"),
                "C6 Cập nhật thông tin hành chính");
        biChan(() -> new HoSoBenhNhanBUS(yTa).layDanhSach(sua.getSoDienThoai()), "C7 Quyền tra cứu hồ sơ");
        can(new DanhSachChoKhamBUS(nhaSi).layDanhSach(ngay).size() == 1, "B4 Phiếu trong danh sách Nha sĩ");
        KhamBenhBUS kham = new KhamBenhBUS(nhaSi, dongHo);
        kham.batDauKham(p.getMaPhieuKham());
        List<ChiTietPhieuKham> ds = kham.luuDichVu(p.getMaPhieuKham(), null, "DV001", 1, "");
        String maCT = ds.getFirst().getMaCTPK();
        can(kham.xoaDichVu(p.getMaPhieuKham(), maCT).isEmpty(), "D1 Xóa DV001");
        can(kham.layPhieu(p.getMaPhieuKham()).getDanhSachDichVu().isEmpty(), "D2 Tải lại không thêm DV001");
        can(dem("SELECT COUNT(*) FROM dbo.DichVu WHERE maDV='DV001'") == 1
                && dem("SELECT COUNT(*) FROM dbo.LichHenDichVu") == 2, "D3 Giữ danh mục/dự kiến");
        ds = kham.luuDichVu(p.getMaPhieuKham(), null, "DV002", 2, "");
        can(ds.getFirst().tinhThanhTien().compareTo(new BigDecimal("500000")) == 0, "D4 Số lượng và thành tiền");
        can(kham.xoaDichVu(p.getMaPhieuKham(), ds.getFirst().getMaCTPK()).isEmpty(), "D5 Xóa dịch vụ thường");
        ds = kham.luuDichVu(p.getMaPhieuKham(), null, "DV001", 1, "");
        maCT = ds.getFirst().getMaCTPK();
        kham.hoanTatKham(p.getMaPhieuKham(), "Lâm sàng", "Chẩn đoán", "", false);
        ThuNganBUS thu = new ThuNganBUS(leTan);
        can(thu.layChoLap().size() == 1, "D6 Phiếu sang thu ngân");
        HoaDon hd = thu.lapHoaDon(p.getMaPhieuKham());
        String ctKhoa = maCT;
        biChan(() -> kham.xoaDichVu(p.getMaPhieuKham(), ctKhoa), "D7 Khóa xóa sau hoàn tất/lập hóa đơn");
        can(thu.layHoaDon(hd.getMaHD()).tinhTongTien().compareTo(new BigDecimal("150000")) == 0,
                "D8 Tổng hóa đơn ổn định");
        biChan(() -> thu.lapHoaDon(p.getMaPhieuKham()), "D9 Một phiếu một hóa đơn");
        biChan(() -> thu.thanhToan(hd.getMaHD(), PhuongThucThanhToan.TIEN_MAT, new BigDecimal("100000")),
                "D10 Tiền thiếu");
        can(dem("SELECT COUNT(*) FROM dbo.ThanhToan") == 0, "D11 Lỗi thu tiền không lưu dở");
        thu.thanhToan(hd.getMaHD(), PhuongThucThanhToan.TIEN_MAT, new BigDecimal("200000"));
        can(thu.layHoaDon(hd.getMaHD()).getTrangThai() == TrangThaiHoaDon.DA_THANH_TOAN, "D12 Thanh toán đủ");
        biChan(() -> thu.thanhToan(hd.getMaHD(), PhuongThucThanhToan.TIEN_MAT, new BigDecimal("200000")),
                "D13 Thu tiền lần hai");
        PhieuKham walk = tiep.tiepNhan(null, "PC-TAM-NS", benhNhan("0900000013"), "Không hẹn");
        can(walk.getMaLH() == null && walk.getSoThuTu() == 2, "B5 Không hẹn dùng chung STT");
        biChan(() -> new KhamBenhBUS(yTa, dongHo).batDauKham(walk.getMaPhieuKham()), "D14 Y tá không sửa trạng thái");
        can(new YTaBUS(yTa).layDanhSach(ngay).size() == 2, "D15 Y tá xem phòng/ca");
        // Lỗi SQL ở bước tạo phiếu phải rollback cả bệnh nhân/hồ sơ/bộ đếm mới.
        long soBN = dem("SELECT COUNT(*) FROM dbo.BenhNhan");
        lenh("ALTER TABLE dbo.PhieuKham ADD CHECK (lyDo<>N'Lỗi thử rollback')");
        ketNoi.commit();
        biChan(() -> tiep.tiepNhan(null, "PC-TAM-NS", benhNhan("0900000014"), "Lỗi thử rollback"),
                "B6 Lỗi SQL tạo phiếu");
        can(dem("SELECT COUNT(*) FROM dbo.BenhNhan") == soBN, "B7 Rollback bệnh nhân mới");
        can(dem("SELECT MAX(soCuoi) FROM dbo.BoDemTheoNgay WHERE loaiSo='STT_KHAM'") == 2,
                "B8 Rollback STT");
    }

    private static Map<String, List<String>> chupBangThat(Connection c) throws Exception {
        Map<String, List<String>> k = new TreeMap<>();
        for (String ten : BANG) {
            List<String> dong = new ArrayList<>();
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT * FROM dbo.[" + ten + "]")) {
                while (r.next()) {
                    StringBuilder nd = new StringBuilder();
                    for (int i = 1; i <= r.getMetaData().getColumnCount(); i++) {
                        String v = r.getString(i);
                        nd.append(v == null ? "-1:" : v.length() + ":" + v);
                    }
                    dong.add(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                            .digest(nd.toString().getBytes(StandardCharsets.UTF_8))));
                }
            }
            Collections.sort(dong);
            k.put(ten, dong);
        }
        return k;
    }

    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        try (Connection that = ConnectDB.layKetNoi()) {
            Map<String, List<String>> truoc = chupBangThat(that);
            KiemThuSQLPrompt01 bai = new KiemThuSQLPrompt01(that);
            bai.taoBangTam();
            String migration = Files.readString(Path.of("database/06_HUY_LICH_MEM.sql"), StandardCharsets.UTF_8)
                    .replaceAll("(?m)^GO\\s*$", "");
            bai.lenh(migration);
            can(true, "Migration 06 chạy trên bảng tạm");
            bai.lenh(migration);
            can(true, "Migration 06 chạy lại trên bảng tạm");
            // BUS thực tế mở kết nối mới, không dùng các SET của phiên SSMS chạy migration.
            bai.lenh("SET NOCOUNT OFF; SET XACT_ABORT OFF;");
            List<Driver> cu = Collections.list(DriverManager.getDrivers());
            Driver tam = new Driver() {
                public boolean acceptsURL(String url) { return url.startsWith("jdbc:sqlserver:"); }
                public Connection connect(String u, Properties p) { return acceptsURL(u) ? bai.ketNoiDAO() : null; }
                public DriverPropertyInfo[] getPropertyInfo(String u, Properties p) { return new DriverPropertyInfo[0]; }
                public int getMajorVersion() { return 1; }
                public int getMinorVersion() { return 0; }
                public boolean jdbcCompliant() { return false; }
                public Logger getParentLogger() { return Logger.getGlobal(); }
            };
            for (Driver d : cu) DriverManager.deregisterDriver(d);
            DriverManager.registerDriver(tam);
            try {
                bai.kiemTraLuot();
            } finally {
                that.rollback();
                that.setAutoCommit(true);
                DriverManager.deregisterDriver(tam);
                for (Driver d : cu) DriverManager.registerDriver(d);
            }
            can(truoc.equals(chupBangThat(that)), "Các bảng nghiệp vụ thật khớp hash trước/sau");
        }
    }
}
