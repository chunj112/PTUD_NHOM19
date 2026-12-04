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

import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.BuoiDieuTri;
import iuh.se.nhom19.entity.record.DeXuatTaiKham;
import iuh.se.nhom19.entity.record.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.record.GoiDieuTri;
import iuh.se.nhom19.entity.record.KhoanThuKeHoach;
import iuh.se.nhom19.entity.record.ThongTinNhanSu;
import iuh.se.nhom19.entity.record.TinhTrangRang;
import iuh.se.nhom19.utils.*;

/**
 * Kiểm thử BUS/DAO trên SQL Server bằng các bảng # cục bộ của một kết nối.
 * Driver kiểm thử chuyển tên bảng nghiệp vụ sang bảng # và giữ kết nối sống.
 * Commit/rollback vẫn chạy thật, dữ liệu bảng # tự hết khi đóng kết nối.
 * SQL Server bỏ qua FK trên bảng #, nên bài này không xác minh FK production.
 */
public class KiemThuSQLPrompt0206 {
    private static final String TIEN_TO = "#DF01";
    private static final List<String> BANG = List.of("PhongKham", "NhanVien", "TaiKhoan", "PhanCong",
            "BenhNhan", "HoSoBenhAn", "LichHen", "DichVu", "LichHenDichVu", "PhieuKham",
            "ChiTietPhieuKham", "HoaDon", "ChiTietHoaDon", "ThanhToan", "BoDemTheoNgay", "TinhTrangRang", "ChiTietPhieuKhamRang", "KeHoachDieuTri", "DotDieuTri", "DeXuatTaiKham", "DeXuatTaiKhamDichVu", "KhoanThuKeHoach", "ChiTietHoaDonKeHoach",
            "DotDieuTriPhieuKham", "DotDieuTriDichVu", "GoiDieuTri", "GoiDieuTriDichVu", "KeHoachDichVuGoi",
            "GiaDichVuNhomRang","DotBaoGiaRang","BuoiDieuTri","BuoiDieuTriDichVu");
    private static final Pattern TEN_BANG = Pattern.compile("\\bdbo\\.(" + String.join("|", BANG) + ")\\b");
    private static int soKiemTra;
    private final Connection ketNoi;
    private final LocalDate ngay = ThoiGian.homNay();
    private final Clock dongHo = Clock.fixed(ThoiGian.homNay().atTime(18, 0)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant(), ZoneId.of("Asia/Ho_Chi_Minh"));
    private final PhienDangNhap leTan = phien("NV002", ChucVu.LE_TAN);
    private final PhienDangNhap nhaSi = phien("NV003", ChucVu.NHA_SI);
    private final PhienDangNhap yTa = phien("NV004", ChucVu.Y_TA);
    private final PhienDangNhap quanLy = phien("NV001", ChucVu.NHAN_VIEN_QUAN_LY);

    private KiemThuSQLPrompt0206(Connection ketNoi) {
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

    private static void biChanNghiepVu(ThaoTac viec, String thongBao, String ten) throws Exception {
        try {
            viec.chay();
        } catch (IllegalArgumentException loi) {
            can(loi.getMessage().contains(thongBao), ten + " (" + loi.getMessage() + ")");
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
        String doi = TEN_BANG.matcher(KiemThuSQLPrompt01.sqlChoBangTam(sql)).replaceAll(TIEN_TO + "$1");
        // Metadata phải đọc ở tempdb để phản ánh CHECK/cột thật của các bảng #.
        doi = doi.replace("FROM sys.indexes", "FROM tempdb.sys.indexes");
        doi = doi.replace("FROM sys.check_constraints", "FROM tempdb.sys.check_constraints");
        doi = doi.replace("JOIN sys.columns", "JOIN tempdb.sys.columns");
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
        lenh("INSERT dbo.PhongKham(maPhong,tenPhong) VALUES('PK001',N'Phòng tạm 01')");
        for (PhienDangNhap p : List.of(quanLy, leTan, nhaSi, yTa)) {
            String ma = p.getTaiKhoan().getNhanVien().getMaNV();
            String cv = p.getTaiKhoan().getNhanVien().getChucVu().name();
            lenh("INSERT dbo.NhanVien(maNV,hoTen,gioiTinh,ngaySinh,soDienThoai,chucVu) VALUES('"
                    + ma + "',N'Nhân viên tạm',N'Nam','19900101','0900000001','" + cv + "')");
            lenh("INSERT dbo.TaiKhoan(maTaiKhoan,maNV,tenDangNhap,matKhau) VALUES('"
                    + p.getTaiKhoan().getMaTaiKhoan() + "','" + ma + "','" + ma + "',N'tạm')");
        }
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES"
                + "('PC-TAM-NS','NV003','PK001','" + ngay + "','17:30','23:00','CHIEU'),"
                + "('PC-TAM-YT','NV004','PK001','" + ngay + "','17:30','23:00','CHIEU')");
        lenh("INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien) VALUES"
                + "('DV001',N'Khám răng',N'Lần',150000,15),('DV002',N'Lấy cao răng',N'Lần',250000,30)");
    }

    private void kiemTraTrangThaiDichVu() throws Exception {
        var catalog = new DichVuBUS(quanLy);
        var tiepNhan = new TiepNhanBUS(leTan);
        biChan(() -> new DichVuBUS(leTan).capNhatTrangThai("DV002", false),
                "Lễ tân không được đổi trạng thái dịch vụ");
        biChanNghiepVu(() -> catalog.capNhatTrangThai("DV001", false), "phải luôn áp dụng",
                "Không thể ngừng áp dụng dịch vụ khám cơ bản qua cập nhật nhanh");
        biChan(() -> catalog.capNhatTrangThai("DV999", false), "Cập nhật nhanh báo lỗi nếu dịch vụ không còn");
        catalog.capNhatTrangThai("DV002", false);
        DichVu daNgung = new DichVuDAO().timTheoMa(ketNoiDAO(), "DV002");
        can(!daNgung.isDangApDung() && daNgung.getTenDV().equals("Lấy cao răng")
                && daNgung.getDonGia().compareTo(BigDecimal.valueOf(250000)) == 0
                && daNgung.getThoiGianThucHien() == 30, "Cập nhật nhanh chỉ ghi trạng thái dịch vụ xuống SQL");
        can(tiepNhan.layDichVuDatLich().stream().noneMatch(d -> "DV002".equals(d.getMaDV())),
                "Dịch vụ ngừng áp dụng rời danh mục đặt lịch");
        var dsTraCuu = new DichVuBUS(leTan).traCuuLeTan();
        can(dsTraCuu.stream().anyMatch(d -> "DV001".equals(d.getMaDV()))
                && dsTraCuu.stream().allMatch(DichVu::isDangApDung)
                && dsTraCuu.stream().noneMatch(d -> "DV002".equals(d.getMaDV())),
                "Tra cứu của Lễ tân chỉ trả dịch vụ đang áp dụng");
        biChan(() -> new DichVuBUS(yTa).traCuuLeTan(), "Y tá không dùng điểm tra cứu dịch vụ của Lễ tân");
        catalog.capNhatTrangThai("DV002", true);
        can(tiepNhan.layDichVuDatLich().stream().anyMatch(d -> "DV002".equals(d.getMaDV())),
                "Dịch vụ được bật lại xuất hiện khi đặt lịch");
    }

    private PhanCong caMau(LocalDate ngay, String maNV, String maPhong, CaLam caLam) {
        var ca = new PhanCong();
        var n = new NhanVien(); n.setMaNV(maNV); ca.setNhanVien(n);
        if (maPhong != null) {
            var p = new PhongKham(); p.setMaPhong(maPhong); ca.setPhong(p);
        }
        ca.setNgayLam(ngay); ca.setCaLam(caLam);
        ca.setGioBatDau(caLam.getGioSomNhat()); ca.setGioKetThuc(caLam.getGioMuonNhat());
        return ca;
    }

    private Clock dongHo(LocalDate ngay, LocalTime gio) {
        return Clock.fixed(ngay.atTime(gio).atZone(dongHo.getZone()).toInstant(), dongHo.getZone());
    }

    private void phanCongVaTiepNhan() throws Exception {
        LocalDate ngayCa = ngay.plusDays(2);
        LocalTime dauCaChieu = CaLam.CHIEU.getGioSomNhat();
        LocalTime cuoiCaChieu = CaLam.CHIEU.getGioMuonNhat();
        ketNoi.setAutoCommit(true);
        lenh("INSERT dbo.PhongKham(maPhong,tenPhong) VALUES('PK002',N'Phòng tạm 02'),('P001',N'Bàn lễ tân')");
        var bus = new PhanCongBUS(quanLy, dongHo);
        biChanNghiepVu(() -> bus.luu(caMau(ngayCa,"NV001","PK001",CaLam.CHIEU)),
                "không thuộc đối tượng", "Chặn phân công Quản lý trong BUS");
        var ca = caMau(ngayCa,"NV003","PK001",CaLam.CHIEU);
        String maPC = bus.luu(ca);
        var caLeTan = caMau(ngayCa,"NV002",null,CaLam.CHIEU);
        bus.luu(caLeTan);
        var caYTa = caMau(ngayCa,"NV004","PK002",CaLam.CHIEU);
        bus.luu(caYTa);
        can(bus.layDanhSach(ngayCa,ngayCa).size()==3 && bus.layDanhSach(ngayCa,ngayCa).stream()
                .anyMatch(x -> x.getMaPC().equals(caLeTan.getMaPC()) && x.getPhong().isBanLeTan()),
                "Tạo ca Nha sĩ, Y tá và Lễ tân tại P001");
        bus.luu(caMau(ngayCa,"NV002",null,CaLam.TOI));
        biChanNghiepVu(() -> bus.luu(caMau(ngayCa,"NV002",null,CaLam.SANG)), "tối đa 2 ca",
                "Chặn ca thứ ba cho lễ tân");
        biChanNghiepVu(() -> bus.luu(caMau(ngayCa,"NV004","P001",CaLam.TOI)), "Chọn phòng khám",
                "Chặn xếp y tá vào bàn lễ tân");
        caYTa.setNhanVien(quanLy.getTaiKhoan().getNhanVien());
        biChanNghiepVu(() -> bus.luu(caYTa), "không thuộc đối tượng", "Chặn sửa phân công để gán cho Quản lý");
        ketNoi.setAutoCommit(true);
        lenh("INSERT dbo.NhanVien(maNV,hoTen,gioiTinh,ngaySinh,soDienThoai,chucVu) VALUES"
                + "('NV099',N'Nha sĩ kiểm thử thứ hai',N'Nam','19900101','0900000099','NHA_SI')");
        var caKhac = caMau(ngayCa,"NV099","PK002",CaLam.CHIEU);
        bus.luu(caKhac);

        Clock lucDangCa = dongHo(ngayCa, dauCaChieu.plusMinutes(30));
        var dangCa = new PhanCongBUS(quanLy, lucDangCa);
        var leTanDangCa = new TiepNhanBUS(leTan, lucDangCa);
        caKhac.getPhong().setMaPhong("PK001");
        biChanNghiepVu(() -> dangCa.luu(caKhac), "đã có Nha sĩ", "Chặn đổi phòng ca đang diễn ra khi bị trùng");
        caKhac.setNhanVien(nhaSi.getTaiKhoan().getNhanVien());
        biChanNghiepVu(() -> dangCa.luu(caKhac), "đã có ca hoặc bị trùng giờ", "Chặn đổi thành nhân viên đã có ca trùng");
        var caTuongLai = caMau(ngayCa.plusDays(1),"NV099","PK002",CaLam.CHIEU);
        String maTuongLai = bus.luu(caTuongLai);
        caTuongLai.setNhanVien(nhaSi.getTaiKhoan().getNhanVien());
        String maThayNhanVien = bus.luu(caTuongLai);
        can(!maTuongLai.equals(maThayNhanVien) && bus.layDanhSach(ngayCa.plusDays(1),ngayCa.plusDays(1))
                .getFirst().getNhanVien().getMaNV().equals("NV003"), "Ca chưa có nghiệp vụ cho phép đổi người và tải lại");
        ca.setNoiDungCongViec("Ghi chú mới");
        dangCa.luu(ca);
        can(new PhanCongBUS(nhaSi, lucDangCa).layDanhSach(ngayCa,ngayCa).getFirst().getNoiDungCongViec().equals("Ghi chú mới")
                && leTanDangCa.layCa(ngayCa).getFirst().getGioKetThuc().equals(cuoiCaChieu),
                "Lịch cá nhân và giờ đặt lịch đọc ca vừa cập nhật");
        var h = lich("0900000071","16:15"); h.setNgayHen(ngayCa);
        h.getDichVuDuKien().add(new DichVuLichHen("DV002", "Lấy cao răng",30));
        leTanDangCa.luuLich(h, maPC);
        LichHen daLuu = leTanDangCa.layLich(ngayCa,ngayCa).getFirst();
        can(daLuu.getPhanCong().getCaLam()==CaLam.CHIEU && daLuu.getDichVuDuKien().size()==2
                && daLuu.getGioKetThuc().equals(cuoiCaChieu), "Lưu nhiều dịch vụ, giờ hẹn kết thúc đúng biên ca chiều");
        h.setHoTen("Đổi người");
        biChanNghiepVu(() -> leTanDangCa.luuLich(h, maPC), "Không đổi bệnh nhân", "BUS khóa đổi người trên lịch đã lưu");
        ca.setGioKetThuc(cuoiCaChieu.minusMinutes(15));
        biChanNghiepVu(() -> dangCa.luu(ca), "giờ cố định", "Chặn rút ngắn khung giờ cố định");
        ca.setGioKetThuc(cuoiCaChieu);
        ca.getPhong().setMaPhong("PK002");
        biChanNghiepVu(() -> dangCa.luu(ca), "Giữ nguyên nhân viên, phòng", "Giữ phòng của lịch đã đặt");
        ca.getPhong().setMaPhong("PK001");
        ca.setGioBatDau(dauCaChieu.plusMinutes(15));
        biChanNghiepVu(() -> dangCa.luu(ca), "giờ cố định", "Giữ giờ bắt đầu ca đang diễn ra");
        ca.setGioBatDau(dauCaChieu);
        biChanNghiepVu(() -> dangCa.huy(maPC), "đã có lịch hẹn", "Chặn hủy phân công đã có lịch");
        biChanNghiepVu(() -> new PhanCongBUS(quanLy, dongHo(ngayCa, cuoiCaChieu)).luu(ca),
                "đã kết thúc", "Chặn sửa ca hoàn tất");
        ca.setNoiDungCongViec("Ca có lịch vẫn sửa được ghi chú");
        dangCa.luu(ca);
        can(dangCa.layDanhSach(ngayCa,ngayCa).stream().anyMatch(x->x.getMaPC().equals(maPC)
                && x.getNoiDungCongViec().equals(ca.getNoiDungCongViec())), "Cập nhật an toàn ghi chú khi đã có lịch");
        leTanDangCa.huyLich(h.getMaLH());
        biChanNghiepVu(() -> bus.huy(maPC), "đã có lịch hẹn", "Giữ tham chiếu lịch đã hủy");
        ca.setGioKetThuc(cuoiCaChieu.minusMinutes(15));
        biChanNghiepVu(() -> dangCa.luu(ca), "giờ cố định", "Hủy lịch vẫn giữ nguyên giờ ca");
        ca.setGioKetThuc(cuoiCaChieu);

        String so = "0900000072";
        ketNoi.setAutoCommit(true);
        lenh("INSERT dbo.BenhNhan(maBN,hoTen,gioiTinh,ngaySinh,soDienThoai) VALUES"
                + "('BN25019991',N'Bệnh nhân tạm " + so + "',1,'20000101','" + so + "')");
        can(leTanDangCa.traCuuHoSo(null, "0900000079").isEmpty()
                        && !leTanDangCa.traCuuHoSo(null, so).getFirst().coHoSo(), "Tra cứu phân biệt bệnh nhân mới và bệnh nhân chưa có bệnh án");
        var b = benhNhan(so); b.setMaBN("BN25019991");
        var p = leTanDangCa.tiepNhan(null, maPC, b, "Khám không hẹn");
        can(p.getBenhNhan().getMaBN().equals("BN25019991") && leTanDangCa.traCuuHoSo("BN25019991", "").getFirst().coHoSo()
                && dem("SELECT COUNT(*) FROM dbo.BenhNhan WHERE soDienThoai='" + so + "'")==1,
                "Tạo hồ sơ thiếu và phiếu, tái sử dụng bệnh nhân cũ");
        biChanNghiepVu(() -> leTanDangCa.tiepNhan(null,maPC,b,"Lặp"), "Không tiếp nhận trùng", "Chặn yêu cầu tiếp nhận lặp");
        var kham = new KhamBenhBUS(nhaSi, lucDangCa);
        kham.batDauKham(p.getMaPhieuKham());
        ca.setGioKetThuc(cuoiCaChieu.plusMinutes(30));
        biChanNghiepVu(() -> dangCa.luu(ca), "giờ cố định", "Chặn gia hạn ca vào khoảng nghỉ");
        ca.setGioKetThuc(cuoiCaChieu);

        // Mô phỏng dữ liệu cũ bị trùng SĐT trên bảng #. Ràng buộc thật giữ nguyên.
        ketNoi.setAutoCommit(true);
        lenh("ALTER TABLE dbo.BenhNhan DROP CONSTRAINT UQ_BenhNhan_SDT");
        lenh("INSERT dbo.BenhNhan(maBN,hoTen,gioiTinh,ngaySinh,soDienThoai) VALUES"
                + "('BN25019992',N'Người thứ hai',1,'20010101','" + so + "')");
        can(leTanDangCa.traCuuHoSo(null,so).size()==2, "Tra cứu dữ liệu trùng trả đủ hai kết quả");
        biChanNghiepVu(() -> leTanDangCa.tiepNhan(null,maPC,benhNhan(so),"Chưa chọn"), "chọn đúng người",
                "BUS chặn tiếp nhận nhiều kết quả khi chưa chọn mã");
        var thuHai = benhNhan(so); thuHai.setMaBN("BN25019992"); thuHai.setHoTen("Người thứ hai");
        can(leTanDangCa.tiepNhan(null,maPC,thuHai,"Đã chọn").getBenhNhan().getMaBN().equals("BN25019992"),
                "BUS nhận đúng bệnh nhân được chọn trong dữ liệu trùng SĐT");
        ketNoi.setAutoCommit(true);
        lenh("ALTER TABLE dbo.PhieuKham ADD CHECK (lyDo <> N'Lỗi chèn phiếu mô phỏng')");
        var khachMoi = benhNhan("0900000080");
        biChan(() -> leTanDangCa.tiepNhan(null,maPC,khachMoi,"Lỗi chèn phiếu mô phỏng"),
                "Tiếp nhận lỗi sau khi thêm bệnh nhân và bệnh án");
        can(khachMoi.getMaBN() == null && leTanDangCa.traCuuHoSo(null,"0900000080").isEmpty()
                && dem("SELECT COUNT(*) FROM dbo.HoSoBenhAn h LEFT JOIN dbo.BenhNhan b ON b.maBN=h.maBN WHERE b.maBN IS NULL")==0,
                "Rollback bệnh nhân và hồ sơ khi chèn phiếu thất bại");
        can(leTanDangCa.tiepNhan(null,maPC,khachMoi,"Thử lại").getBenhNhan().getMaBN()!=null,
                "Có thể thử lại cùng dữ liệu khách mới sau rollback");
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

    private TiepNhanBUS leTanLuc(LocalDate ngay, String gio) {
        return new TiepNhanBUS(leTan, Clock.fixed(ngay.atTime(LocalTime.parse(gio))
                .atZone(dongHo.getZone()).toInstant(), dongHo.getZone()));
    }

    private void kiemTraKhachDenTre() throws Exception {
        ketNoi.setAutoCommit(true);
        LocalDate ngayHen = ngay.plusDays(42);
        String ca = "PC-TAM-DEN-TRE";
        String maNhaSi = "NV098";
        LenhDAO.ghi(ketNoiDAO(), """
                INSERT dbo.NhanVien(maNV,hoTen,gioiTinh,ngaySinh,soDienThoai,chucVu)
                VALUES(?,N'Nha sĩ kiểm tra khách trễ',N'Nam','19900101','0900000798','NHA_SI')
                """, maNhaSi);
        LenhDAO.ghi(ketNoiDAO(), """
                INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam)
                VALUES(?,?,'PK001',?,'08:00','12:00','SANG')
                """, ca, maNhaSi, ngayHen);
        LichHen som = lich("0900000721", "08:15");
        LichHen sau = lich("0900000722", "09:10");
        LichHen lienKe = lich("0900000723", "09:35");
        LichHen hetCho = lich("0900000724", "11:20");
        LichHen hetCa = lich("0900000725", "11:45");
        TiepNhanBUS dat = leTanLuc(ngayHen, "08:00");
        for (LichHen h : List.of(som, sau, lienKe, hetCho, hetCa)) {
            h.setNgayHen(ngayHen);
            dat.luuLich(h, ca);
        }
        TiepNhanBUS denTre = leTanLuc(ngayHen, "08:21");
        can(denTre.layLich(ngayHen, ngayHen).stream()
                .anyMatch(h -> h.getMaLH().equals(som.getMaLH()) && h.getTrangThai().conChoTiepNhan()),
                "Qua giờ hẹn vẫn chờ tiếp nhận khi còn đủ thời lượng trong ca");
        PhieuKham phieu = denTre.tiepNhan(som.getMaLH(), ca, benhNhan(som.getSoDienThoai()), "Đến trễ");
        var daNhan = denTre.layLich(ngayHen, ngayHen, true).stream()
                .filter(h -> h.getMaLH().equals(som.getMaLH())).findFirst().orElseThrow();
        can(phieu.getThoiDiemTiepNhan().equals(ngayHen.atTime(8, 21))
                && daNhan.getTrangThai() == TrangThaiLichHen.DA_DEN && daNhan.getGioBatDau().equals(LocalTime.of(8, 15)),
                "Tiếp nhận trễ giữ giờ hẹn gốc và ghi giờ tiếp nhận thực tế");
        LichHen chen = lich("0900000726", "08:43");
        chen.setNgayHen(ngayHen);
        biChanNghiepVu(() -> denTre.luuLich(chen, ca), "10 phút đệm",
                "Khoảng bận sau tiếp nhận trễ dùng giờ thực tế khi kiểm tra lịch mới");
        ketNoi.setAutoCommit(true);
        new PhieuKhamDAO().batDau(ketNoiDAO(), phieu.getMaPhieuKham(), maNhaSi, ngayHen.atTime(8, 22));
        biChanNghiepVu(() -> leTanLuc(ngayHen, "09:11")
                .tiepNhan(sau.getMaLH(), ca, benhNhan(sau.getSoDienThoai()), "Đến trễ"),
                "Lịch vẫn chờ tiếp nhận", "Không nhận ngay khi không đủ khoảng đệm trước lịch kế tiếp");
        biChanNghiepVu(() -> leTanLuc(ngayHen, "09:36")
                .tiepNhan(lienKe.getMaLH(), ca, benhNhan(lienKe.getSoDienThoai()), "Đến trễ"),
                "còn lượt đang khám", "Nha sĩ đang khám thì giữ lịch đến trễ ở trạng thái chờ");
        ketNoi.setAutoCommit(true);
        LenhDAO.ghi(ketNoiDAO(), """
                UPDATE dbo.PhieuKham SET trangThaiKham='DA_KHAM',thoiDiemHoanTat=? WHERE maPhieuKham=?
                """, ngayHen.atTime(9, 38), phieu.getMaPhieuKham());
        can(leTanLuc(ngayHen, "09:48").tiepNhan(lienKe.getMaLH(), ca, benhNhan(lienKe.getSoDienThoai()), "Đến trễ")
                .getTrangThaiKham() == TrangThaiKham.CHO_KHAM, "Nha sĩ hoàn tất lượt trước và đủ đệm thì tiếp nhận được");
        biChanNghiepVu(() -> leTanLuc(ngayHen, "11:22")
                .tiepNhan(hetCho.getMaLH(), ca, benhNhan(hetCho.getSoDienThoai()), "Đến trễ"),
                "Lịch đã chuyển sang Đã hủy", "Ca còn mở nhưng kín mọi khoảng đủ thời lượng thì hủy");
        can(leTanLuc(ngayHen, "11:46").layLich(ngayHen, ngayHen, true).stream()
                .anyMatch(h -> h.getMaLH().equals(hetCa.getMaLH()) && h.getTrangThai() == TrangThaiLichHen.DA_HUY)
                && dem("SELECT COUNT(*) FROM dbo.PhieuKham WHERE maLH='" + hetCho.getMaLH()
                        + "' OR maLH='" + hetCa.getMaLH() + "'") == 0,
                "Tự hủy khi ca không còn đủ thời lượng, không cấp phiếu khám");
        LocalDate ngayKhac = ngayHen.plusDays(1);
        String caKhac = "PC-TAM-QUA-NGAY";
        LenhDAO.ghi(ketNoiDAO(), """
                INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam)
                VALUES(?,?,'PK001',?,'08:00','12:00','SANG')
                """, caKhac, maNhaSi, ngayKhac);
        LichHen quaNgay = lich("0900000727", "08:30");
        LichHen coTheNhan = lich("0900000728", "10:50");
        LichHen coTheXongSom = lich("0900000729", "11:20");
        coTheXongSom.setDichVuDuKien(List.of(new DichVuLichHen("DV002", "Lấy cao răng", 30)));
        for (LichHen h : List.of(quaNgay, coTheNhan, coTheXongSom)) {
            h.setNgayHen(ngayKhac);
            leTanLuc(ngayKhac, "08:00").luuLich(h, caKhac);
        }
        PhieuKham dangKham = leTanLuc(ngayKhac, "11:20").tiepNhan(coTheXongSom.getMaLH(), caKhac,
                benhNhan(coTheXongSom.getSoDienThoai()), "Khám đúng hẹn");
        ketNoi.setAutoCommit(true);
        new PhieuKhamDAO().batDau(ketNoiDAO(), dangKham.getMaPhieuKham(), maNhaSi, ngayKhac.atTime(11, 20));
        var denSau = leTanLuc(ngayKhac, "11:21");
        can(denSau.layLich(ngayKhac, ngayKhac).stream()
                .anyMatch(h -> h.getMaLH().equals(coTheNhan.getMaLH()) && h.getTrangThai().conChoTiepNhan()),
                "Giữ chờ tiếp nhận nếu lượt đang khám có thể kết thúc đủ sớm để đón khách trễ");
        biChanNghiepVu(() -> denSau.tiepNhan(coTheNhan.getMaLH(), caKhac, benhNhan(coTheNhan.getSoDienThoai()), "Đến trễ"),
                "Lịch vẫn chờ tiếp nhận", "Lễ tân đợi nha sĩ hoàn tất lượt trước thay vì hủy theo giờ dự kiến");
        ketNoi.setAutoCommit(true);
        LenhDAO.ghi(ketNoiDAO(), """
                UPDATE dbo.PhieuKham SET trangThaiKham='DA_KHAM',thoiDiemHoanTat=? WHERE maPhieuKham=?
                """, ngayKhac.atTime(11, 25), dangKham.getMaPhieuKham());
        can(leTanLuc(ngayKhac, "11:35").tiepNhan(coTheNhan.getMaLH(), caKhac,
                benhNhan(coTheNhan.getSoDienThoai()), "Đến trễ").getTrangThaiKham() == TrangThaiKham.CHO_KHAM,
                "Tiếp nhận khách trễ sau khi nha sĩ khám xong sớm và hết giờ đệm");
        can(leTanLuc(ngayKhac.plusDays(1), "08:00").layLich(ngayKhac, ngayKhac, true).stream()
                .anyMatch(h -> h.getMaLH().equals(quaNgay.getMaLH()) && h.getTrangThai() == TrangThaiLichHen.DA_HUY),
                "Qua ngày hẹn tự hủy lịch chưa tiếp nhận");
    }

    private void kiemTraLuot() throws Exception {
        TiepNhanBUS tiep = new TiepNhanBUS(leTan, dongHo);
        LichHen a = lich("0900000011", "18:30");
        lenh("UPDATE dbo.DichVu SET thoiGianThucHien=25 WHERE maDV='DV001'");
        ketNoi.commit();
        biChanNghiepVu(() -> tiep.luuLich(a, "PC-TAM-NS", 15), "đổi từ 15 thành 25",
                "Đổi thời lượng sau xác nhận bắt buộc lễ tân xác nhận lại");
        can(dem("SELECT COUNT(*) FROM dbo.LichHen") == 0, "Thời lượng đổi không ghi lịch hẹn");
        lenh("UPDATE dbo.DichVu SET thoiGianThucHien=15 WHERE maDV='DV001'");
        ketNoi.commit();
        a.setMaLH(tiep.luuLich(a, "PC-TAM-NS", 15));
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
        biChanNghiepVu(() -> tiep.luuLich(lich("0900000012", "18:21"), "PC-TAM-NS"), "10 phút đệm",
                "Chặn lịch kết thúc chỉ cách lịch sau 9 phút");
        biChanNghiepVu(() -> tiep.luuLich(lich("0900000012", "19:09"), "PC-TAM-NS"), "10 phút đệm",
                "Chặn lịch bắt đầu chỉ cách lịch trước 9 phút");
        String maLienKe = tiep.luuLich(lich("0900000012", "19:10"), "PC-TAM-NS");
        can(dem("SELECT COUNT(*) FROM dbo.LichHen WHERE maLH='" + maLienKe + "' AND gioBatDau='19:10'") == 1,
                "Đặt lịch thành công khi cách lịch trước đúng 10 phút");
        lenh("UPDATE dbo.LichHen SET gioBatDau='19:05',gioKetThuc='19:20' WHERE maLH='" + maLienKe + "'");
        ketNoi.commit();
        b.setLyDoKham("Cập nhật nội dung lịch cũ");
        can(b.getMaLH().equals(tiep.luuLich(b, "PC-TAM-NS")), "Lịch cũ thiếu đệm vẫn sửa được nội dung");
        b.setGioBatDau(LocalTime.of(18, 46));
        biChanNghiepVu(() -> tiep.luuLich(b, "PC-TAM-NS"), "10 phút đệm",
                "Đổi giờ lịch cũ phải thỏa thời gian đệm");
        b.setGioBatDau(LocalTime.of(18, 45));
        tiep.huyLich(maLienKe);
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
        var goiY = hoSo.layDanhSach("09");
        can(goiY.stream().anyMatch(row -> row.getMaBN().equals(p.getBenhNhan().getMaBN()))
                && goiY.stream().allMatch(row -> row.getSoDienThoai().contains("09"))
                && hoSo.layDanhSach("08").isEmpty(), "C2b Gợi ý SQL khớp một phần SĐT");
        String motSo = b.getSoDienThoai().substring(9);
        can(hoSo.layDanhSach(motSo).stream().anyMatch(row -> row.getMaBN().equals(p.getBenhNhan().getMaBN())),
                "C2c Gợi ý SQL tìm được bằng một chữ số cuối");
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
                && dem("SELECT COUNT(*) FROM dbo.LichHenDichVu WHERE maLH IN ('" + a.getMaLH()
                        + "','" + b.getMaLH() + "')") == 2, "D3 Giữ danh mục/dự kiến");
        ds = kham.luuDichVu(p.getMaPhieuKham(), null, "DV002", 2, "");
        can(ds.getFirst().tinhThanhTien().compareTo(new BigDecimal("500000")) == 0, "D4 Số lượng và thành tiền");
        can(kham.xoaDichVu(p.getMaPhieuKham(), ds.getFirst().getMaCTPK()).isEmpty(), "D5 Xóa dịch vụ thường");
        ds = kham.luuDichVu(p.getMaPhieuKham(), null, "DV001", 1, "");
        maCT = ds.getFirst().getMaCTPK();
        var dichVuGoc = ds.getFirst().getDichVu();
        var gioKetThucThucTe = LocalTime.of(18, 52);
        new KhamBenhBUS(nhaSi, dongHo(ngay, gioKetThucThucTe))
                .hoanTatKham(p.getMaPhieuKham(), "Lâm sàng", "Chẩn đoán", "", false);
        var tiepSauKhiKham = new TiepNhanBUS(leTan, dongHo(ngay, LocalTime.of(18, 54)));
        var lichCapNhat = tiepSauKhiKham.layLich(ngay, ngay);
        var henDaKham = lichCapNhat.stream().filter(h -> b.getMaLH().equals(h.getMaLH())).findFirst().orElseThrow();
        can(ngay.atTime(gioKetThucThucTe).equals(henDaKham.getThoiDiemHoanTatKham())
                && LocalTime.of(19, 0).equals(henDaKham.getGioKetThuc())
                && QuyTacDatLich.gioTrong(ca, 15, lichCapNhat, null, ngay.atTime(18, 54))
                        .contains(LocalTime.of(19, 2)), "Lịch thực tế mở giờ theo phiếu đã hoàn tất và giữ giờ hẹn gốc");
        biChanNghiepVu(() -> tiepSauKhiKham.luuLich(lich("0900000069", "19:01"), "PC-TAM-NS"),
                "10 phút đệm", "Chưa đủ 10 phút sau khi khám xong thì chưa đặt được");
        String maHenSom = tiepSauKhiKham.luuLich(lich("0900000069", "19:02"), "PC-TAM-NS");
        can(dem("SELECT COUNT(*) FROM dbo.LichHen WHERE maLH='" + maHenSom + "' AND gioBatDau='19:02'") == 1,
                "Đặt được lịch khi đủ đệm từ giờ hoàn tất thực tế");
        tiepSauKhiKham.huyLich(maHenSom);
        lenh("UPDATE dbo.DichVu SET tenDV=N'Khám lúc lập hóa đơn',donViTinh=N'Buổi',donGia=123456 WHERE maDV='DV001'");
        ketNoi.commit();
        var dongPhieu = kham.layPhieu(p.getMaPhieuKham()).getDanhSachDichVu().getFirst();
        can(dichVuGoc.getTenDV().equals(dongPhieu.getTenDichVuKhiKham())
                && dichVuGoc.getDonViTinh().equals(dongPhieu.getDonViKhiKham()),
                "Phiếu đã chốt giữ tên và đơn vị khi khám");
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
        lenh("UPDATE dbo.DichVu SET tenDV=N'Khám sau thanh toán',donGia=456789 WHERE maDV='DV001'");
        ketNoi.commit();
        var hoaDonDaThu = thu.layHoaDon(hd.getMaHD());
        var dongHoaDon = hoaDonDaThu.getChiTiet().getFirst();
        can("Khám lúc lập hóa đơn".equals(dongHoaDon.getTenDichVu())
                && dongHoaDon.getDonGiaApDung().compareTo(new BigDecimal("150000")) == 0 && dongHoaDon.getSoLuong() == 1,
                "Đổi danh mục không đổi tên lúc lập, giá áp dụng và số lượng trên hóa đơn đã thu");
        can(dongHoaDon.getHoaDon() == hoaDonDaThu
                && dongHoaDon.getChiTietPhieuKham().getPhieuKham() == hoaDonDaThu.getPhieuKham()
                && dichVuGoc.getMaDV().equals(dongHoaDon.getChiTietPhieuKham().getDichVu().getMaDV()),
                "Tải hóa đơn dựng lại các quan hệ object tới phiếu khám và dịch vụ");
        LenhDAO.ghi(ketNoiDAO(), "UPDATE dbo.DichVu SET tenDV=?,donViTinh=?,donGia=? WHERE maDV='DV001'",
                dichVuGoc.getTenDV(), dichVuGoc.getDonViTinh(), dichVuGoc.getDonGia());
        ketNoi.commit();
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
        kiemTraQuanLyBenhNhan(p, walk);
    }

    private void kiemTraQuanLyBenhNhan(PhieuKham daKham, PhieuKham dangCho) throws Exception {
        ketNoi.setAutoCommit(true);
        String maBN = daKham.getBenhNhan().getMaBN();
        BenhNhan chuaCo = benhNhan("0900000997");
        chuaCo.setMaBN("BN25019987");
        new BenhNhanDAO().them(ketNoiDAO(), chuaCo);
        var bus = new HoSoBenhNhanBUS(quanLy);
        var ds = bus.layDanhSachQuanLy();
        can(ds.stream().anyMatch(d -> maBN.equals(d.benhNhan().getMaBN()) && d.coBenhAn())
                && ds.stream().anyMatch(d -> chuaCo.getMaBN().equals(d.benhNhan().getMaBN()) && !d.coBenhAn()),
                "Quản lý xem được bệnh nhân có và chưa có bệnh án");
        can(maBN.equals(ds.getFirst().benhNhan().getMaBN()),
                "Bệnh nhân đã khám đứng trước người chỉ có phiếu chờ hoặc chưa có phiếu");
        biChan(() -> new HoSoBenhNhanBUS(leTan).layDanhSachQuanLy(), "Lễ tân không có quyền dùng danh sách của quản lý");
        biChan(() -> new HoSoBenhNhanBUS(yTa).layBenhAnQuanLy(maBN), "Y tá không có quyền xem bệnh án qua màn quản lý");
        var benhAn = bus.layBenhAnQuanLy(maBN);
        can(benhAn.benhAn() != null && benhAn.lichSu().size() == 1
                && daKham.getMaPhieuKham().equals(benhAn.lichSu().getFirst().getMaPhieuKham())
                && bus.layBenhAnQuanLy(chuaCo.getMaBN()).benhAn() == null, "Quản lý đọc bệnh án và đúng lịch sử đã khám");
        var p = bus.layPhieuKhamQuanLy(maBN, daKham.getMaPhieuKham());
        can("Chẩn đoán".equals(p.getChanDoan()) && p.getDanhSachDichVu().size() == 1,
                "Quản lý đọc chẩn đoán và dịch vụ của phiếu đã hoàn tất");
        var hoSoLeTan = new HoSoBenhNhanBUS(leTan);
        can(hoSoLeTan.timDanhSachLeTan("", null).getFirst().benhNhan().getMaBN().equals(maBN)
                && hoSoLeTan.timDanhSachLeTan(chuaCo.getMaBN(), true).isEmpty()
                && hoSoLeTan.timDanhSachLeTan(chuaCo.getMaBN(), false).getFirst().benhNhan().getMaBN().equals(chuaCo.getMaBN()),
                "Lễ tân lọc bệnh án và sắp bệnh nhân theo lượt khám đã hoàn tất gần nhất");
        can(hoSoLeTan.timDanhSachLeTan("benh nhan tam " + chuaCo.getSoDienThoai(), false).size() == 1,
                "Lễ tân tìm được bệnh nhân theo họ tên gõ không dấu");
        can(hoSoLeTan.timDanhSachLeTan(chuaCo.getSoDienThoai().substring(5), false).size() == 1
                && hoSoLeTan.timDanhSachLeTan(benhAn.benhAn().getMaHSBA(), true).size() == 1,
                "Lễ tân tìm theo một phần SĐT hoặc mã bệnh án");
        can(hoSoLeTan.timDanhSachLeTan("%", null).isEmpty(), "Ký tự LIKE trong ô tìm được xử lý nguyên văn");
        var benhAnLeTan = hoSoLeTan.layBenhAnLeTan(maBN);
        can(benhAnLeTan.benhAn().getMaHSBA().equals(benhAn.benhAn().getMaHSBA())
                && benhAnLeTan.lichSu().size() == 1 && hoSoLeTan.layBenhAnLeTan(chuaCo.getMaBN()).benhAn() == null
                && hoSoLeTan.layPhieuKhamLeTan(maBN, p.getMaPhieuKham()).getChanDoan().equals(p.getChanDoan()),
                "Lễ tân đọc hồ sơ bệnh án và chi tiết phiếu hoàn tất");
        biChan(() -> hoSoLeTan.layPhieuKhamLeTan(chuaCo.getMaBN(), p.getMaPhieuKham()),
                "Lễ tân bị chặn xem phiếu của bệnh nhân khác");
        biChan(() -> hoSoLeTan.layPhieuKhamLeTan(dangCho.getBenhNhan().getMaBN(), dangCho.getMaPhieuKham()),
                "Lễ tân bị chặn xem phiếu chưa hoàn tất qua bệnh án");
        var hoSoYTa = new HoSoBenhNhanBUS(yTa);
        biChan(() -> hoSoYTa.timDanhSachLeTan("", null), "Y tá không dùng bộ lọc bệnh nhân của Lễ tân");
        biChan(() -> hoSoYTa.layBenhAnLeTan(maBN), "Y tá không dùng chức năng xem bệnh án của Lễ tân");
        biChan(() -> hoSoYTa.layPhieuKhamLeTan(maBN, p.getMaPhieuKham()), "Y tá không dùng chức năng xem phiếu của Lễ tân");
        biChan(() -> bus.layPhieuKhamQuanLy(dangCho.getBenhNhan().getMaBN(), daKham.getMaPhieuKham()),
                "Chặn xem phiếu khám qua sai mã bệnh nhân");
        biChan(() -> bus.layPhieuKhamQuanLy(dangCho.getBenhNhan().getMaBN(), dangCho.getMaPhieuKham()),
                "Chặn xem hồ sơ lâm sàng của phiếu chưa hoàn tất");
        chuaCo.setDiaChi("Địa chỉ quản lý cập nhật");
        bus.luuQuanLy(chuaCo);
        can(new BenhNhanDAO().timTheoMa(ketNoiDAO(), chuaCo.getMaBN()).getDiaChi().equals(chuaCo.getDiaChi())
                && bus.layBenhAnQuanLy(chuaCo.getMaBN()).benhAn() == null, "Sửa hành chính không tạo bệnh án");
        biChan(() -> bus.luuQuanLy(benhNhan("0900000996")), "Màn quản lý không tạo bệnh nhân khi lưu");
        kiemTraThuTuKhamGanNhat(bus, daKham, chuaCo.getMaBN());
    }

    private void kiemTraThuTuKhamGanNhat(HoSoBenhNhanBUS bus, PhieuKham daKham, String maBNKhac) throws Exception {
        ketNoi.setAutoCommit(false);
        try {
            Connection c = ketNoiDAO();
            new HoSoBenhAnDAO().taoNeuChuaCo(c, maBNKhac);
            LenhDAO.ghi(c, """
                    INSERT dbo.PhieuKham(maPhieuKham,maBN,maNhaSi,maPhong,ngayKham,ngayCapSo,soThuTu,
                        trangThaiKham,lyDo,thoiDiemTiepNhan,thoiDiemBatDau,thoiDiemHoanTat)
                    SELECT v.maPhieu,v.maBN,p.maNhaSi,p.maPhong,p.ngayKham,p.ngayCapSo,v.stt,v.trangThai,N'Kiểm tra thứ tự',
                        DATEADD(MINUTE,v.tiepNhan,p.thoiDiemHoanTat),DATEADD(MINUTE,v.batDau,p.thoiDiemHoanTat),
                        DATEADD(MINUTE,v.hoanTat,p.thoiDiemHoanTat)
                    FROM dbo.PhieuKham p
                    CROSS JOIN (VALUES ('PK-QA-CU',?,901,'DA_KHAM',-35,-30,-25),
                        ('PK-QA-MOI',?,902,'DA_KHAM',-20,-5,10),
                        ('PK-QA-CHO',?,903,'CHO_KHAM',30,NULL,NULL)) v(maPhieu,maBN,stt,trangThai,tiepNhan,batDau,hoanTat)
                    WHERE p.maPhieuKham=?
                    """, maBNKhac, maBNKhac, daKham.getBenhNhan().getMaBN(), daKham.getMaPhieuKham());
            var maTheoThuTu = bus.layDanhSachQuanLy().stream().map(d -> d.benhNhan().getMaBN()).toList();
            can(maBNKhac.equals(maTheoThuTu.getFirst()) && daKham.getBenhNhan().getMaBN().equals(maTheoThuTu.get(1))
                    && maTheoThuTu.stream().filter(maBNKhac::equals).count() == 1,
                    "Sắp theo giờ hoàn tất mới nhất trong ngày và bỏ qua phiếu chờ mới hơn");
            LenhDAO.ghi(c, """
                    UPDATE dbo.PhieuKham SET thoiDiemBatDau=DATEADD(MINUTE,-5,thoiDiemHoanTat),thoiDiemHoanTat=NULL
                    WHERE maPhieuKham='PK-QA-MOI'
                    """);
            can(maBNKhac.equals(bus.layDanhSachQuanLy().getFirst().benhNhan().getMaBN()),
                    "Phiếu cũ thiếu giờ hoàn tất dùng giờ bắt đầu để xếp thứ tự");
        } finally {
            ketNoi.rollback();
            ketNoi.setAutoCommit(true);
        }
    }

    private void tichHop() throws Exception {
        TiepNhanBUS tiep=new TiepNhanBUS(leTan,dongHo);
        KhamBenhBUS kham=new KhamBenhBUS(nhaSi,dongHo);
        PhieuKham p=tiep.tiepNhan(null,"PC-TAM-NS",benhNhan("0900000050"),"Khám phác đồ");
        kham.batDauKham(p.getMaPhieuKham());
        var ct=kham.luuDichVu(p.getMaPhieuKham(),null,"DV002",2,"Giữ ghi chú cũ").getFirst();
        SoDoRangBUS rang=new SoDoRangBUS(nhaSi,dongHo);
        var teeth=List.of(new TinhTrangRang(16,"O","Sâu răng","Dự kiến điều trị",""),new TinhTrangRang(26,"O","Đã trám","Đã điều trị",""));
        rang.luu(p.getMaPhieuKham(),teeth,ct.getMaCTPK(),false);
        lenh("ALTER TABLE dbo.ChiTietPhieuKhamRang ADD CHECK(soRangFDI<>28)");ketNoi.commit();
        biChan(()->kham.luuDichVu(p.getMaPhieuKham(),ct.getMaCTPK(),"DV002",3,"Không được lưu dở",Set.of(28)),"03 lỗi SQL giữa dịch vụ và liên kết răng");
        can(kham.layPhieu(p.getMaPhieuKham()).getDanhSachDichVu().getFirst().getSoLuong()==2,"03 rollback dịch vụ khi liên kết lỗi");
        can(rang.lay(p.getMaPhieuKham(),p.getMaPhieuKham()).size()==2,"03 lưu/reload 2 răng");
        can(dem("SELECT COUNT(*) FROM dbo.ChiTietPhieuKhamRang WHERE maCTPK='"+ct.getMaCTPK()+"'")==2 && kham.layPhieu(p.getMaPhieuKham()).getDanhSachDichVu().getFirst().getSoLuong()==2,"03 một dịch vụ nhiều răng không tự sửa số lượng");
        biChan(()->new SoDoRangBUS(yTa,dongHo).luu(p.getMaPhieuKham(),teeth,null,false),"03 y tá không ghi răng");
        var plans=new KeHoachDieuTriBUS(nhaSi,dongHo);var k=new KeHoachDieuTri();k.setTen("Phác đồ tạm");k.setBatDau(ngay);k.setTrangThai(TrangThaiKeHoach.DANG_THUC_HIEN);
        for(int i=1;i<=3;i++){var d=new DotDieuTri();d.setThuTu(i);d.setTen("Đợt "+i);d.setMaDV("DV001");d.setThoiLuong(15);d.setTuNgay(ngay);d.setDenNgay(ngay.plusDays(7));k.getCacDot().add(d);}
        k=plans.luu(p.getMaPhieuKham(),k);final var saved=k;
        can(plans.lay(p.getMaPhieuKham()).getFirst().getCacDot().size()==3,"04 lưu/reload nhiều đợt");
        var staled=new KeHoachDieuTri(k);staled.setCapNhat(k.getCapNhat().minusSeconds(1));biChan(()->plans.luu(p.getMaPhieuKham(),staled),"04 chặn ghi đè bản cũ");
        var finance=new TaiChinhKeHoachBUS(leTan);finance.chotGia(p.getBenhNhan().getSoDienThoai(),k.getMaKHDT(),new BigDecimal("24000000"));
        biChan(()->new TaiChinhKeHoachBUS(nhaSi).chotGia(p.getBenhNhan().getSoDienThoai(),saved.getMaKHDT(),new BigDecimal("24000000")),"06 nha sĩ không chốt tiền");
        biChan(()->new TaiChinhKeHoachBUS(yTa).theoSDT(p.getBenhNhan().getSoDienThoai()),"06 y tá không tra cứu thu ngân");
        biChan(()->finance.chotGia(p.getBenhNhan().getSoDienThoai(),saved.getMaKHDT(),new BigDecimal("20000000")),"06 giá chốt không ghi đè");
        for(int i=1;i<=7;i++)finance.themKhoan(p.getBenhNhan().getSoDienThoai(),new KhoanThuKeHoach(null,k.getMaKHDT(),null,i,"Khoản "+i,new BigDecimal(i==1?"6000000":"3000000"),ngay,"",null,null));
        can(finance.cacKhoan(p.getBenhNhan().getSoDienThoai(),k.getMaKHDT()).size()==7,"06 phân bổ 24 triệu");
        biChan(()->finance.themKhoan(p.getBenhNhan().getSoDienThoai(),new KhoanThuKeHoach(null,saved.getMaKHDT(),null,8,"Vượt",BigDecimal.ONE,ngay,"",null,null)),"06 chặn vượt giá gói");
        kham.nguonTinhPhi(p.getMaPhieuKham(),ct.getMaCTPK(),k.getMaKHDT());
        var dxBUS=new DeXuatTaiKhamBUS(nhaSi);
        var input=new DeXuatTaiKham(null,null,null,null,k.getCacDot().get(0).getMaDot(),ngay,ngay.plusDays(7),30,"Tái khám","",null,null,null,List.of(new DichVuLichHen("DV001","Khám",15)));
        var dx=dxBUS.tao(p.getMaPhieuKham(),input);
        can(dem("SELECT COUNT(*) FROM dbo.LichHen WHERE maDX='"+dx.maDX()+"'")==0,"05 đề xuất không tạo lịch");
        LichHen h=lich(p.getBenhNhan().getSoDienThoai(),"20:00");h.setMaDX(dx.maDX());h.setMaLH(tiep.luuLich(h,"PC-TAM-NS"));
        can(h.getGioKetThuc().equals(LocalTime.of(20,30)),"05 giờ hẹn đủ thời lượng đề xuất");
        var duplicate=lich(p.getBenhNhan().getSoDienThoai(),"21:00");duplicate.setMaDX(dx.maDX());biChan(()->tiep.luuLich(duplicate,"PC-TAM-NS"),"05 cùng đề xuất không có hai lịch");
        tiep.huyLich(h.getMaLH());h.setMaLH(null);h.setMaLH(tiep.luuLich(h,"PC-TAM-NS"));
        can(dem("SELECT COUNT(*) FROM dbo.LichHen WHERE maDX='"+dx.maDX()+"'")==2,"05 hủy mềm giữ lịch cũ và đặt lại");
        var ngoai=kham.luuDichVu(p.getMaPhieuKham(),null,"DV001",1,"Phát sinh ngoài gói").stream().filter(d->d.getDichVu().getMaDV().equals("DV001")).findFirst().orElseThrow();
        kham.xacNhanDichVu(p.getMaPhieuKham(),ngoai.getMaCTPK(),false);
        can(kham.layPhieu(p.getMaPhieuKham()).getDanhSachDichVu().stream().filter(d->d.getMaCTPK().equals(ngoai.getMaCTPK())).noneMatch(ChiTietPhieuKham::isDaThucHien),"02 lưu trạng thái chưa xác nhận thực hiện");
        kham.xacNhanDichVu(p.getMaPhieuKham(),ngoai.getMaCTPK(),true);
        kham.hoanTatKham(p.getMaPhieuKham(),"","","",false);
        var thu=new ThuNganBUS(leTan);var due=finance.denHan(p.getMaPhieuKham());
        var hd=thu.lapHoaDon(p.getMaPhieuKham(),List.of(due.get(0).maKhoanThu()));
        can(hd.tinhTongTien().compareTo(new BigDecimal("6150000"))==0,"06 một hóa đơn gồm khoản thu gói và dịch vụ ngoài gói, không thu lặp dịch vụ trong gói");
        can(finance.theoSDT(p.getBenhNhan().getSoDienThoai()).getFirst().daThu().signum()==0,"06 hóa đơn chưa thu không tính đã thu");
        thu.thanhToan(hd.getMaHD(),PhuongThucThanhToan.CHUYEN_KHOAN,hd.tinhTongTien());
        can(finance.theoSDT(p.getBenhNhan().getSoDienThoai()).getFirst().daThu().compareTo(new BigDecimal("6000000"))==0,"06 khoản thu cập nhật theo chứng từ");
        lenh("UPDATE dbo.DichVu SET donGia=999999 WHERE maDV='DV001'");ketNoi.commit();
        can(thu.layHoaDon(hd.getMaHD()).tinhTongTien().compareTo(new BigDecimal("6150000"))==0,"06 đổi giá danh mục không đổi snapshot hóa đơn");
        var dongKhoanThu = thu.layHoaDon(hd.getMaHD()).getChiTiet().stream()
                .filter(d -> d.getKhoanThu() != null).findFirst().orElseThrow();
        var khoanThu = due.getFirst();
        var giaoDichDaThu = thu.chiTietThu(p.getMaPhieuKham()).thanhToan();
        can(dongKhoanThu.getKhoanThu().maKhoanThu().equals(khoanThu.maKhoanThu())
                && dongKhoanThu.getTenDichVu().equals(khoanThu.ten())
                && dongKhoanThu.getDonGiaApDung().compareTo(khoanThu.soTien()) == 0
                && giaoDichDaThu.getHoaDon().getMaHD().equals(hd.getMaHD()),
                "06 dòng khoản thu và giao dịch dựng lại quan hệ, hóa đơn giữ tên và giá đã lập");
        PhieuKham p2=tiep.tiepNhan(h.getMaLH(),"PC-TAM-NS",benhNhan(p.getBenhNhan().getSoDienThoai()),"Tái khám");kham.batDauKham(p2.getMaPhieuKham());
        can(kham.layDangKy(p2.getMaPhieuKham()).size()==1 && kham.layPhieu(p2.getMaPhieuKham()).getDanhSachDichVu().isEmpty(),"02 xem đề xuất không phát sinh chi tiết phiếu");
        can(rang.lay(p2.getMaPhieuKham(),p2.getMaPhieuKham()).isEmpty()&&rang.lay(p2.getMaPhieuKham(),p.getMaPhieuKham()).size()==2,"03 hai lần khám giữ lịch sử độc lập");
        kham.hoanTatKham(p2.getMaPhieuKham(),"","","",true);
        can(plans.lay(p2.getMaPhieuKham()).getFirst().getCacDot().get(0).getTrangThai()==TrangThaiDot.HOAN_THANH,"05 khám xong mới hoàn thành đợt");
        var due2=finance.denHan(p2.getMaPhieuKham());var hd2=thu.lapHoaDon(p2.getMaPhieuKham(),List.of(due2.get(0).maKhoanThu(),due2.get(1).maKhoanThu()));
        thu.thanhToan(hd2.getMaHD(),PhuongThucThanhToan.TIEN_MAT,hd2.tinhTongTien());
        var balance=finance.theoSDT(p.getBenhNhan().getSoDienThoai()).getFirst();
        can(balance.daThu().compareTo(new BigDecimal("12000000"))==0&&balance.conLai().compareTo(new BigDecimal("12000000"))==0,"06 thu 3 khoản: 12 triệu đã thu, 12 triệu còn lại");
        biChan(()->thu.lapHoaDon(p2.getMaPhieuKham()),"06 không lập hóa đơn lần hai");
        biChan(()->thu.thanhToan(hd2.getMaHD(),PhuongThucThanhToan.TIEN_MAT,hd2.tinhTongTien()),"06 không thu hóa đơn lần hai");
        var p3=tiep.tiepNhan(null,"PC-TAM-NS",benhNhan(p.getBenhNhan().getSoDienThoai()),"Lỗi hóa đơn");kham.batDauKham(p3.getMaPhieuKham());kham.luuDichVu(p3.getMaPhieuKham(),null,"DV001",1,"");kham.hoanTatKham(p3.getMaPhieuKham(),"","","",false);
        lenh("UPDATE dbo.DichVu SET tenDV=N'Cố ý lỗi' WHERE maDV='DV001'");
        lenh("ALTER TABLE dbo.ChiTietHoaDon ADD CHECK(tenDichVu<>N'Cố ý lỗi')");ketNoi.commit();
        var p4=tiep.tiepNhan(null,"PC-TAM-NS",benhNhan("0900000051"),"Lỗi thanh toán");kham.batDauKham(p4.getMaPhieuKham());kham.luuDichVu(p4.getMaPhieuKham(),null,"DV002",1,"");kham.hoanTatKham(p4.getMaPhieuKham(),"","","",false);var hd4=thu.lapHoaDon(p4.getMaPhieuKham());
        lenh("ALTER TABLE dbo.HoaDon ADD CHECK(maHD<>'"+hd4.getMaHD()+"' OR trangThai='CHUA_THANH_TOAN')");ketNoi.commit();
        long thanhToan=dem("SELECT COUNT(*) FROM dbo.ThanhToan");biChan(()->thu.thanhToan(hd4.getMaHD(),PhuongThucThanhToan.TIEN_MAT,hd4.tinhTongTien()),"06 lỗi SQL cập nhật trạng thái sau INSERT thanh toán");
        can(dem("SELECT COUNT(*) FROM dbo.ThanhToan")==thanhToan && thu.layHoaDon(hd4.getMaHD()).getTrangThai()==TrangThaiHoaDon.CHUA_THANH_TOAN,"06 rollback chứng từ và trạng thái");
        biChan(()->thu.lapHoaDon(p3.getMaPhieuKham(),List.of(due.get(0).maKhoanThu())),"06 khoản đã thu không đưa vào hóa đơn khác");
        long soHD=dem("SELECT COUNT(*) FROM dbo.HoaDon");biChan(()->thu.lapHoaDon(p3.getMaPhieuKham()),"06 lỗi SQL giữa hóa đơn và chi tiết");can(dem("SELECT COUNT(*) FROM dbo.HoaDon")==soHD,"06 rollback hóa đơn khi chi tiết lỗi");
    }

    private void redesignLamSang() throws Exception {
        ketNoi.setAutoCommit(true);
        // Mọi bảng dbo trong script được proxy đổi thành bảng # của đúng kết nối.
        String sql=Files.readString(Path.of("database/12_LUOT_KHAM_VA_THU_THEO_DOT.sql"),StandardCharsets.UTF_8)
                .replaceAll("(?m)^GO\\s*$", "");
        lenh(sql);lenh(sql);
        lenh("SET NOCOUNT OFF; SET XACT_ABORT OFF;");
        can(dem("SELECT COUNT(*) FROM dbo.DotDieuTriPhieuKham")>0,"12 chạy lại và giữ liên kết cũ khi nâng cấp");
        LocalDate d=ngay.plusDays(6);
        var ns=phien("NV021",ChucVu.NHA_SI);
        lenh("INSERT dbo.NhanVien(maNV,hoTen,gioiTinh,ngaySinh,soDienThoai,chucVu) VALUES"
                + "('NV021',N'Nha sĩ thiết kế mới',N'Nam','19900101','0900000066','NHA_SI')");
        lenh("INSERT dbo.TaiKhoan(maTaiKhoan,maNV,tenDangNhap,matKhau) VALUES('TK021','NV021','NV021',N'tạm')");
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES"
                + "('PC-TAM-12','NV021','PK001','"+d+"','13:30','23:00','CHIEU')");
        lenh("INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien,phamViRang) "
                +"VALUES('DV012',N'Trám răng',N'Răng',350000,30,'RANG')");
        var clock=dongHo(d,LocalTime.of(16,0));
        var nhan=new TiepNhanBUS(leTan,clock);
        var kham=new KhamBenhBUS(ns,clock);
        var phongGoi=new KeHoachDieuTriBUS(ns,clock);
        var thu=new ThuNganBUS(leTan);
        var gia=new TaiChinhKeHoachBUS(leTan);
        String so="0900000066", ca="PC-TAM-12";
        var p=nhan.tiepNhan(null,ca,benhNhan(so),"Tái khám");
        String p1=p.getMaPhieuKham();
        kham.batDauKham(p1);
        var duKien=new KeHoachDieuTri();duKien.setTen("Phác đồ thử hai lượt");duKien.setBatDau(d);
        var goi=phongGoi.luu(p1,duKien);
        can(goi.getCacDot().isEmpty(),"12 lưu phác đồ nháp chưa có đợt");
        for(int i=1;i<=2;i++){
            var x=new DotDieuTri();x.setTen("Đợt "+i);x.setThuTu(i);x.setDichVuDuKien(List.of("DV001","DV002"));
            goi.getCacDot().add(x);
        }
        goi.setTrangThai(TrangThaiKeHoach.DANG_THUC_HIEN);
        goi=phongGoi.luu(p1,goi);
        String goiId=goi.getMaKHDT(),dot1=goi.getCacDot().get(0).getMaDot(),dot2=goi.getCacDot().get(1).getMaDot();
        can(goi.getCacDot().getFirst().getDichVuDuKien().size()==2,"12 lưu nhiều dịch vụ dự kiến trong đợt");
        kham.ganDot(p1,dot1);
        biChanNghiepVu(()->kham.ganDot(p1,dot2),"đã liên kết","12 chặn liên kết hai đợt trên một phiếu");
        biChanNghiepVu(()->kham.luuDichVuThucTe(p1,new KhamBenhBUS.DichVuThucTe(null,"DV012",1,"",
                Set.of(),null,true,List.of())),"răng FDI","12 trám bắt buộc chọn răng");
        var ds=kham.luuDichVuThucTe(p1,new KhamBenhBUS.DichVuThucTe(null,"DV012",1,"",
                Set.of(16,26),null,true,List.of(new TinhTrangRang(16,null,"Sâu răng","Ghi nhận",""),
                new TinhTrangRang(26,null,"Răng mẻ","Ghi nhận",""))));
        can(ds.getFirst().getSoLuong()==2&&ds.getFirst().getRang().equals(Set.of(16,26))
                &&!ds.getFirst().isDaThucHien()&&dot1.equals(ds.getFirst().getMaDotBaoGom()),
                "12 tự tính số lượng, giữ răng và nguồn đợt khi đang khám");
        var b=new KhamBenhBUS.BanNhap(0,"Lâm sàng","Nhận định riêng\nRăng 16: Sâu răng","");
        int v=kham.luuNhap(p1,b);
        can(v==1&&kham.layPhieu(p1).getTrangThaiKham()==TrangThaiKham.DANG_KHAM,"12 lưu nháp không đóng lượt");
        biChanNghiepVu(()->kham.luuNhap(p1,b),"đã thay đổi","12 chặn lưu bản nháp cũ");
        var b2=new KhamBenhBUS.BanNhap(v,b.lamSan(),b.nhapTay(),b.ghiChu());
        var xem=kham.xemTruoc(p1,b2,false);
        can(xem.chanDoan().equals("Nhận định riêng\nRăng 16: Sâu răng\nRăng 26: Răng mẻ"),
                "12 chẩn đoán giữ dòng tay và bỏ trùng");
        var fdi=new SoDoRangBUS(ns,clock);
        fdi.luu(p1,List.of(new TinhTrangRang(26,null,"Mòn răng","Ghi nhận","")),null,false);
        biChanNghiepVu(()->kham.chotLuot(p1,b2,false,xem),"vừa thay đổi","12 chặn chốt sau khi dữ liệu rà soát thay đổi");
        var deXuat=new DeXuatTaiKhamBUS(ns,clock).tao(p1,new DeXuatTaiKham(null,null,null,null,dot1,d,d,30,
                "Tiếp tục đợt","",null,null,null,List.of(new DichVuLichHen("DV002","Lấy cao răng",30))));
        can(new DeXuatTaiKhamBUS(leTan).timSDT(so).isEmpty(),"12 đề xuất chỉ bàn giao sau khi lượt nguồn hoàn tất");
        var h2=lich(so,"16:30");
        h2.setNgayHen(d);h2.setMaDX(deXuat.maDX());
        h2.setDichVuDuKien(List.of(new DichVuLichHen("DV002","Lấy cao răng",30)));
        biChanNghiepVu(()->nhan.luuLich(h2,ca),"lượt khám nguồn","12 chặn lưu trực tiếp đề xuất trước khi chốt lượt");
        kham.chotLuot(p1,b2,false,kham.xemTruoc(p1,b2,false));
        can(dem("SELECT COUNT(*) FROM dbo.ChiTietPhieuKham WHERE maPhieuKham='" + p1
                + "' AND tenDichVuKhiKham IS NOT NULL AND donViKhiKham IS NOT NULL") > 0,
                "12 chốt lượt lưu tên và đơn vị của dịch vụ vào chi tiết phiếu");
        can("DANG_THUC_HIEN".equals(kham.dotCuaLuot(p1).trangThaiDot())
                && khaThu(thu,p1)==null && kham.layPhieu(p1).getDanhSachDichVu().getFirst().isDaThucHien(),
                "12 lượt đầu đóng dịch vụ chung, đợt vẫn mở và chưa thu");
        can(new DeXuatTaiKhamBUS(leTan).timSDT(so).size()==1,"12 đề xuất xuất hiện sau chốt lượt, chưa tự đặt lịch");
        can(new DeXuatTaiKhamBUS(leTan).timSDT("66").stream().anyMatch(dx->deXuat.maDX().equals(dx.maDX())),
                "12 tìm đề xuất theo chữ số cuối SĐT");
        String maHen=nhan.luuLich(h2,ca);
        var p2=nhan.tiepNhan(maHen,ca,benhNhan(so),"Lượt cuối đợt").getMaPhieuKham();
        kham.batDauKham(p2);
        can(dot1.equals(kham.dotCuaLuot(p2).maDot()),"12 lịch tái khám nối lượt mới với cùng đợt đang điều trị");
        can(kham.layRangLichSu(p2).stream().anyMatch(r->r.soRangFDI()==26&&r.tinhTrang().equals("Mòn răng")),
                "12 lượt mới đọc ghi nhận răng lịch sử");
        kham.luuDichVuThucTe(p2,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",Set.of(),null,false,List.of()));
        var empty=new KhamBenhBUS.BanNhap(0,"","","");
        var kt=kham.xemTruoc(p2,empty,true);
        can(kt.choGia()&&kt.phiRieng().compareTo(new BigDecimal("250000"))==0,"12 báo trước khoản ngoài gói và trạng thái chờ giá");
        kham.chotLuot(p2,empty,true,kt);
        can(Objects.equals(kham.dotCuaLuot(p2).maPhieu(),p2)
                && phongGoi.lay(p2).getFirst().getCacDot().getFirst().getCacPhieu().size()==2,
                "12 cùng đợt giữ hai phiếu và xác định phiếu chốt");
        can(khaThu(thu,p2).choGia(),"12 Thu ngân thấy phiếu chờ giá");
        biChanNghiepVu(()->thu.lapHoaDon(p2),"Chờ chốt giá","12 khóa cả hóa đơn khi chưa chốt giá");
        BigDecimal sauTrieu=new BigDecimal("6000000"),muoiHaiTrieu=new BigDecimal("12000000");
        biChanNghiepVu(()->gia.chotGiaVaPhanBo(so,goiId,muoiHaiTrieu,Map.of(dot1,sauTrieu,dot2,BigDecimal.ONE)),
                "phải bằng","12 chốt giá yêu cầu phân bổ khớp tổng");
        gia.chotGiaVaPhanBo(so,goiId,muoiHaiTrieu,Map.of(dot1,sauTrieu,dot2,sauTrieu));
        can(khaThu(thu,p2).tong().compareTo(new BigDecimal("6250000"))==0,
                "12 dự thu 6,25 triệu, riêng đợt tiếp theo chưa đến hạn");
        var hd=thu.lapHoaDon(p2);
        can(hd.tinhTongTien().compareTo(new BigDecimal("6250000"))==0&&hd.getChiTiet().size()==2,
                "12 ghi một hóa đơn với khoản đợt và phí ngoài gói");
        thu.thanhToan(hd.getMaHD(),PhuongThucThanhToan.CHUYEN_KHOAN,hd.tinhTongTien());
        var du=thu.chiTietThu(p2).goi();
        can(du.tong().daThu().compareTo(sauTrieu)==0&&du.tong().conLai().compareTo(sauTrieu)==0
                &&du.cacDot().stream().anyMatch(x->x.maDot().equals(dot2)&&x.trangThai().equals("Chưa đến hạn")),
                "12 thanh toán ghi vào phác đồ đúng 6 triệu và giữ đợt 2 chưa đến hạn");
        biChanNghiepVu(()->thu.thanhToan(hd.getMaHD(),PhuongThucThanhToan.TIEN_MAT,hd.tinhTongTien()),
                "đã thanh toán","12 khóa thanh toán lần hai");
        biChanNghiepVu(()->phongGoi.hoanThanh(p2,goiId),"chưa hoàn thành","12 tách hoàn thành phác đồ khỏi hoàn thành đợt");
        String p3=nhan.tiepNhan(null,ca,benhNhan(so),"Đợt cuối").getMaPhieuKham();
        kham.batDauKham(p3);kham.ganDot(p3,dot2);
        kham.chotLuot(p3,empty,true,kham.xemTruoc(p3,empty,true));
        can(phongGoi.lay(p3).getFirst().getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN,
                "12 đóng đợt cuối không tự đóng phác đồ");
        phongGoi.hoanThanh(p3,goiId);
        can(phongGoi.lay(p3).getFirst().getTrangThai()==TrangThaiKeHoach.HOAN_THANH
                &&khaThu(thu,p3).tong().compareTo(sauTrieu)==0,"12 đóng phác đồ riêng vẫn giữ khoản đến hạn");
    }

    private void tiepTucPhieuQuaNgay() throws Exception {
        LocalDate ngayCu = ngay.plusDays(8);
        LocalDate ngayMoi = ngayCu.plusDays(1);
        var nhaSiQuaCa = phien("NV021",ChucVu.NHA_SI);
        ketNoi.setAutoCommit(true);
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES"
                + "('PC-TAM-KHAM-CU','NV021','PK001','"+ngayCu+"','17:30','20:30','CHIEU'),"
                + "('PC-TAM-KHAM-MOI','NV021','PK002','"+ngayMoi+"','17:30','20:30','CHIEU'),"
                + "('PC-TAM-NHA-SI-KHAC','NV003','PK001','"+ngayMoi+"','16:00','20:30','CHIEU')");

        Clock caCu = dongHo(ngayCu, LocalTime.of(18,0));
        var tiepCu = new TiepNhanBUS(leTan, caCu);
        var khamCu = new KhamBenhBUS(nhaSiQuaCa, caCu);
        var phieuCu = tiepCu.tiepNhan(null,"PC-TAM-KHAM-CU",benhNhan("0900000081"),"Khám có bản nháp");
        String maCu = phieuCu.getMaPhieuKham();
        var phieuChoCu = tiepCu.tiepNhan(null,"PC-TAM-KHAM-CU",benhNhan("0900000082"),"Phiếu cũ chưa bắt đầu");
        khamCu.batDauKham(maCu);
        khamCu.luuDichVuThucTe(maCu,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",
                Set.of(),null,false,List.of()));
        khamCu.luuNhap(maCu,new KhamBenhBUS.BanNhap(0,"Đã ghi nhận","Nội dung lưu hôm trước",""));

        var hetCa = new KhamBenhBUS(nhaSiQuaCa,dongHo(ngayCu,LocalTime.of(20,30)));
        can(!hetCa.coTheSuaTienSu(maCu), "Qua giờ kết thúc ca gốc phiếu vẫn chỉ đọc");
        var truocCaMoi = new KhamBenhBUS(nhaSiQuaCa,dongHo(ngayMoi,LocalTime.of(16,30)));
        can(!truocCaMoi.coTheSuaTienSu(maCu), "Ca hôm nay của nha sĩ khác không mở quyền sửa phiếu cũ");
        var banNhap = new KhamBenhBUS.BanNhap(1,"Đã ghi nhận","Nội dung lưu hôm trước","");
        biChanNghiepVu(() -> truocCaMoi.luuNhap(maCu,banNhap),"trong ca khám","Chặn ghi phiếu cũ trước giờ ca mới của mình");

        Clock caMoi = dongHo(ngayMoi,LocalTime.of(18,0));
        var khamMoi = new KhamBenhBUS(nhaSiQuaCa,caMoi);
        var tiepMoi = new TiepNhanBUS(leTan,caMoi);
        String maMoi = tiepMoi.tiepNhan(null,"PC-TAM-KHAM-MOI",benhNhan("0900000083"),"Khám ngày mới").getMaPhieuKham();
        can(khamMoi.coTheSuaTienSu(maCu) && khamMoi.layPhieu(maCu).getChanDoanNhapTay().equals(banNhap.nhapTay())
                && khaThu(new ThuNganBUS(leTan),maCu)==null,
                "Ca mới của đúng nha sĩ mở lại bản nháp cũ, chưa phát sinh khoản thu");
        biChanNghiepVu(() -> khamMoi.batDauKham(maMoi),"đang khám một bệnh nhân khác",
                "Giữ một phiếu đang khám kể cả khi khác ngày");
        biChanNghiepVu(() -> khamMoi.batDauKham(phieuChoCu.getMaPhieuKham()),"trong ca khám",
                "Phiếu cũ chưa bắt đầu không dùng quy tắc tiếp tục qua ca");
        khamMoi.chotLuot(maCu,banNhap,false,khamMoi.xemTruoc(maCu,banNhap,false));
        var daChot = khamMoi.layPhieu(maCu);
        can(daChot.getTrangThaiKham()==TrangThaiKham.DA_KHAM && daChot.getNgayKham().equals(ngayCu)
                && daChot.getThoiDiemHoanTat().toLocalDate().equals(ngayMoi)
                && daChot.getMaPC().equals("PC-TAM-KHAM-CU") && daChot.getPhong().getMaPhong().equals("PK001")
                && daChot.getDanhSachDichVu().getFirst().isDaThucHien(),
                "Chốt phiếu trong ca mới giữ ngày khám, phòng và phân công gốc");
        can(khamMoi.batDauKham(maMoi).getTrangThaiKham()==TrangThaiKham.DANG_KHAM && !khamMoi.coTheSuaTienSu(maCu),
                "Hoàn tất phiếu cũ mở lượt mới và giữ phiếu cũ chỉ đọc");
        var nhapMoi = new KhamBenhBUS.BanNhap(0,"","","");
        khamMoi.chotLuot(maMoi,nhapMoi,false,khamMoi.xemTruoc(maMoi,nhapMoi,false));
    }

    private void kiemTraTrangThaiGoi(String maGoi, PhienDangNhap ns) throws Exception {
        var bus = new GoiDieuTriBUS(quanLy);
        var dao = new GoiDieuTriDAO();
        var tiepNhan = new TiepNhanBUS(leTan);
        GoiDieuTri truoc = dao.tim(ketNoiDAO(), maGoi);
        can(tiepNhan.layGoiDieuTriDatLich().stream().anyMatch(truoc::equals),
                "Lễ tân xem được gói đang áp dụng và đầy đủ dịch vụ của gói");
        biChan(() -> new TiepNhanBUS(yTa).layGoiDieuTriDatLich(), "Y tá không lấy danh mục gói của màn đặt lịch");
        biChan(() -> new GoiDieuTriBUS(leTan).capNhatTrangThai(maGoi, false),
                "Lễ tân không được đổi trạng thái gói điều trị");
        biChanNghiepVu(() -> bus.capNhatTrangThai("GOI-KHONG-TON-TAI", false), "không còn tồn tại",
                "Đổi trạng thái báo lỗi khi gói không tồn tại");
        bus.capNhatTrangThai(maGoi, false);
        GoiDieuTri daNgung = dao.tim(ketNoiDAO(), maGoi);
        can(daNgung.equals(new GoiDieuTri(maGoi, truoc.ten(), truoc.gia(), truoc.ghiChu(), false, truoc.cacDichVu())),
                "Đổi nhanh trạng thái gói giữ giá, ghi chú và các dịch vụ trong gói");
        var chonGoi = new GoiDieuTriBUS(ns);
        can(chonGoi.danhSachChon().stream().noneMatch(g -> maGoi.equals(g.maGoi())),
                "Danh mục của nha sĩ ẩn gói đã ngừng áp dụng");
        can(tiepNhan.layGoiDieuTriDatLich().stream().noneMatch(g -> maGoi.equals(g.maGoi())),
                "Danh mục đặt lịch ẩn gói đã ngừng áp dụng");
        var traCuu = new GoiDieuTriBUS(leTan);
        can(traCuu.traCuuLeTan().stream().noneMatch(g -> maGoi.equals(g.maGoi())),
                "Tra cứu của Lễ tân ẩn gói ngừng áp dụng");
        biChan(() -> new GoiDieuTriBUS(yTa).traCuuLeTan(), "Y tá không dùng điểm tra cứu gói của Lễ tân");
        bus.capNhatTrangThai(maGoi, true);
        can(chonGoi.danhSachChon().stream().anyMatch(g -> maGoi.equals(g.maGoi()))
                && traCuu.traCuuLeTan().stream().anyMatch(truoc::equals)
                && dao.tim(ketNoiDAO(), maGoi).equals(truoc), "Bật lại gói để lập phác đồ và tra cứu");
        var dichVu = new DichVuDAO();
        String maDV = truoc.dichVu().getFirst();
        dichVu.capNhatTrangThai(ketNoiDAO(), maDV, false);
        try {
            can(tiepNhan.layGoiDieuTriDatLich().stream().noneMatch(g -> maGoi.equals(g.maGoi())),
                    "Gói có dịch vụ ngừng áp dụng bị loại nguyên gói khi đặt lịch");
            GoiDieuTri g = traCuu.traCuuLeTan().stream().filter(x -> maGoi.equals(x.maGoi())).findFirst().orElseThrow();
            can(g.dangApDung() && g.dichVu().equals(truoc.dichVu().stream().filter(x -> !x.equals(maDV)).toList()),
                    "Chi tiết gói đang áp dụng chỉ trả dịch vụ thành phần đang áp dụng");
        } finally {
            dichVu.capNhatTrangThai(ketNoiDAO(), maDV, true);
        }
    }

    private void thoaThuanDieuTri() throws Exception {
        ketNoi.setAutoCommit(true);
        String sql=Files.readString(Path.of("database/13_TU_VAN_VA_THOA_THUAN_DIEU_TRI.sql"),StandardCharsets.UTF_8)
                .replaceAll("(?m)^GO\\s*$", "");
        lenh(sql);
        lenh(sql);
        lenh("SET NOCOUNT OFF; SET XACT_ABORT OFF;");
        can(dem("SELECT COUNT(*) FROM dbo.KeHoachDieuTri WHERE maGoiDieuTri IS NULL")>0,
                "13 chạy lại và giữ phác đồ cũ");
        LocalDate d=ngay.plusDays(12);
        String ca="PC-TAM-13", so="0900000085";
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES"
                + "('"+ca+"','NV021','PK001','"+d+"','13:30','23:00','CHIEU')");
        var ns=phien("NV021",ChucVu.NHA_SI);
        var clock=dongHo(d,LocalTime.of(16,0));
        var kham=new KhamBenhBUS(ns,clock);
        var nhan=new TiepNhanBUS(leTan,clock);
        var keHoach=new KeHoachDieuTriBUS(ns,clock);
        var tuVan=new TaiChinhKeHoachBUS(leTan);
        var quanLyGoi=new GoiDieuTriBUS(quanLy);
        var thu=new ThuNganBUS(leTan);
        BigDecimal gia=new BigDecimal("24000000"), motDot=new BigDecimal("6000000");
        var goiMoi=GoiDieuTri.tuMaDichVu(null,"Điều trị bốn đợt",gia,"",true,List.of("DV012"));
        biChan(()->new GoiDieuTriBUS(leTan).luu(goiMoi),"13 chỉ Quản lý cấu hình giá gói");
        String maGoi=quanLyGoi.luu(goiMoi);
        kiemTraTrangThaiGoi(maGoi, ns);
        String p=nhan.tiepNhan(null,ca,benhNhan(so),"Khám và lập phác đồ").getMaPhieuKham();
        kham.batDauKham(p);
        var k=new KeHoachDieuTri();
        k.setTen("Phác đồ V4");k.setMaGoiDieuTri(maGoi);
        k.setBatDau(d);k.setKetThuc(d.plusDays(14));k.setPhamViDieuTri("Răng 16, 26");
        k.setMucTieu("Khôi phục chức năng");k.setChanDoanLienQuan("Răng 16: Sâu răng");
        for (int i=1;i<=4;i++) {
            var dot=new DotDieuTri();
            dot.setTen("Điều trị "+i);dot.setSoBuoiDuKien(i==2?2:1);dot.setThoiLuong(45);
            dot.setPhamViDieuTri("Răng 16");dot.setDichVuDuKien(List.of("DV012"));
            k.getCacDot().add(dot);
        }
        var nhap=keHoach.luuPhacDo(p,k,false);
        can(nhap.getCacDot().size()==4&&tuVan.choTuVan().isEmpty(),"13 lưu bốn đợt cùng một bản nháp");
        var loi=new KeHoachDieuTri(nhap);
        loi.getCacDot().getLast().setDichVuDuKien(List.of("MA-KHONG-CO"));
        biChanNghiepVu(()->keHoach.luuPhacDo(p,loi,true),"không còn áp dụng","13 chặn đợt sai trước khi lưu");
        can(keHoach.lay(p).getFirst().getCacDot().size()==4,"13 bản nháp giữ đủ các đợt sau lỗi");
        Collections.swap(nhap.getCacDot(),0,1);
        var daGui=keHoach.luuPhacDo(p,nhap,true);
        String ma=daGui.getMaKHDT(), dot1=daGui.getCacDot().getFirst().getMaDot();
        can(daGui.getCacDot().getFirst().getTen().equals("Điều trị 2")
                        && daGui.getCacDot().getFirst().getSoBuoiDuKien()==2
                        && tuVan.choTuVan().stream().anyMatch(h->h.maKHDT().equals(ma)),
                "13 thứ tự, số buổi và danh sách tư vấn khớp");
        biChan(()->kham.ganDot(p,dot1),"13 chưa xác nhận thì chưa được liên kết đợt");
        quanLyGoi.luu(GoiDieuTri.tuMaDichVu(maGoi,goiMoi.ten(),new BigDecimal("26000000"),"",true,List.of("DV002")));
        var hoSo=tuVan.moTuVan(ma);
        can(hoSo.giaApDung().compareTo(gia)==0&&hoSo.dichVuBaoGom().equals(List.of("DV012")),
                "13 giữ giá và dịch vụ của gói đã chuyển tư vấn khi danh mục đổi");
        Map<String,BigDecimal> phanBo=new LinkedHashMap<>();
        for (var x:daGui.getCacDot()) phanBo.put(x.getMaDot(),motDot);
        var luuNhap=tuVan.luuTuVan(ma,daGui.getCapNhat(),gia,false,"Đang tư vấn",phanBo,false);
        LocalDateTime v=luuNhap.phacDo().getCapNhat();
        biChanNghiepVu(()->tuVan.luuTuVan(ma,v,gia,false,"",phanBo,true),"đồng ý","13 yêu cầu bệnh nhân đồng ý");
        var soTienSai=new LinkedHashMap<>(phanBo);soTienSai.put(dot1,BigDecimal.ONE);
        biChanNghiepVu(()->tuVan.luuTuVan(ma,v,gia,true,"",soTienSai,true),"phải bằng","13 phân bổ phải đúng giá đã duyệt");
        var xacNhan=tuVan.luuTuVan(ma,v,gia,true,"Đồng ý",phanBo,true).phacDo();
        can(xacNhan.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&
                        xacNhan.getLucChotGia()!=null&&Boolean.TRUE.equals(xacNhan.getBenhNhanDongY())
                        &&"NV002".equals(xacNhan.getMaNVTuvan()),"13 xác nhận và ghi người tư vấn");
        biChan(()->tuVan.luuTuVan(ma,v,gia,true,"",phanBo,true),"13 không xác nhận lại thỏa thuận đã kích hoạt");
        kham.ganDot(p,dot1);
        biChanNghiepVu(()->kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",
                Set.of(),null,true,List.of())),"thuộc","13 chặn dùng dịch vụ ngoài gói với phân loại trong gói");
        kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(null,"DV012",1,"",
                Set.of(16),null,true,List.of(new TinhTrangRang(16,null,"Sâu răng","Ghi nhận",""))));
        var rong=new KhamBenhBUS.BanNhap(0,"","","");
        kham.chotLuot(p,rong,false,kham.xemTruoc(p,rong,false));
        can(khaThu(thu,p)==null,"13 hoàn tất lượt đầu chưa phát sinh tiền đợt");
        String p2=nhan.tiepNhan(null,ca,benhNhan(so),"Lượt hoàn thành đợt").getMaPhieuKham();
        kham.batDauKham(p2);kham.ganDot(p2,dot1);
        kham.luuDichVuThucTe(p2,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",Set.of(),null,false,List.of()));
        kham.chotLuot(p2,rong,true,kham.xemTruoc(p2,rong,true));
        var hd=thu.lapHoaDon(p2);
        can(hd.tinhTongTien().compareTo(new BigDecimal("6250000"))==0,"13 hóa đơn cộng một khoản đợt và dịch vụ ngoài gói");
        thu.thanhToan(hd.getMaHD(),PhuongThucThanhToan.CHUYEN_KHOAN,hd.tinhTongTien());
        var soDu=thu.chiTietThu(p2).goi().tong();
        can(soDu.daThu().compareTo(motDot)==0&&soDu.conLai().compareTo(gia.subtract(motDot))==0,
                "13 chỉ tiền đợt được cộng vào tiến độ phác đồ");
        String maChuaGia=quanLyGoi.luu(GoiDieuTri.tuMaDichVu(null,"Gói cần duyệt",null,"",true,List.of("DV012")));
        String p3=nhan.tiepNhan(null,ca,benhNhan(so),"Tư vấn gói cần duyệt").getMaPhieuKham();
        kham.batDauKham(p3);
        k.setMaGoiDieuTri(maChuaGia);
        var choDuyet=keHoach.luuPhacDo(p3,k,true);
        Map<String,BigDecimal> giaChoDuyet=new LinkedHashMap<>();
        for (var x:choDuyet.getCacDot()) giaChoDuyet.put(x.getMaDot(),motDot);
        String maChoDuyet=choDuyet.getMaKHDT();
        biChanNghiepVu(()->tuVan.luuTuVan(maChoDuyet,choDuyet.getCapNhat(),null,true,"",giaChoDuyet,true),
                "Quản lý duyệt giá","13 không xác nhận gói chưa được Quản lý duyệt");
        quanLyGoi.luu(GoiDieuTri.tuMaDichVu(maChuaGia,"Gói cần duyệt",gia,"",true,List.of("DV012")));
        can(tuVan.moTuVan(maChoDuyet).giaApDung().compareTo(gia)==0,"13 tư vấn đọc giá khi Quản lý duyệt");
        biChan(()->lenh("UPDATE dbo.KeHoachDieuTri SET trangThai='DANG_THUC_HIEN' WHERE maKHDT='"+maChoDuyet+"'"),
                "13 CHECK chặn kích hoạt khi thiếu thỏa thuận");
    }

    private static ThuNganBUS.KhoanTheoPhieu khaThu(ThuNganBUS thu,String ma) throws Exception {
        return thu.danhSachThu().stream().filter(q->q.phieu().getMaPhieuKham().equals(ma)).findFirst().orElse(null);
    }

    private static DotDieuTri baoGiaTuy(Integer... rang) {
        var dot=new DotDieuTri();
        dot.setSoBuoiDuKien(2);
        dot.setBaoGia(List.of(new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",new BigDecimal("1000000"),
                rang.length,DichVu.PhamVi.RANG,Set.of(rang),null)));
        return dot;
    }

    private void baoGiaTheoRang() throws Exception {
        ketNoi.setAutoCommit(true);
        String sql=Files.readString(Path.of("database/14_BAO_GIA_DIEU_TRI_THEO_DON_VI.sql"),StandardCharsets.UTF_8)
                .replaceAll("(?m)^GO\\s*$", "");
        lenh(sql);lenh(sql);lenh("SET NOCOUNT OFF; SET XACT_ABORT OFF;");
        can(dem("SELECT COUNT(*) FROM dbo.KeHoachDieuTri WHERE tinhTheoDonVi=0")>0,
                "14 chạy lại và giữ phác đồ lịch sử");
        lenh("INSERT dbo.NhanVien(maNV,hoTen,gioiTinh,ngaySinh,soDienThoai,chucVu) "
                +"VALUES('NV023',N'Nha sĩ V5',N'Nam','19900101','0900000023','NHA_SI')");
        lenh("INSERT dbo.TaiKhoan(maTaiKhoan,maNV,tenDangNhap,matKhau) VALUES('TK023','NV023','NV023',N'tạm')");
        lenh("INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien,phamViRang) "
                +"VALUES('DV023',N'Điều trị tủy',N'Răng',1000000,90,'RANG')");
        LocalDate d=ngay.plusDays(16);
        String ca="PC-V5",so="0900000087";
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES"
                +"('"+ca+"','NV023','PK001','"+d+"','13:30','23:00','CHIEU')");
        var ns=phien("NV023",ChucVu.NHA_SI);
        var clock=dongHo(d,LocalTime.of(16,0));
        var nhan=new TiepNhanBUS(leTan,clock);
        var kham=new KhamBenhBUS(ns,clock);
        var keHoach=new KeHoachDieuTriBUS(ns,clock);
        var tuVan=new TaiChinhKeHoachBUS(leTan);
        var thu=new ThuNganBUS(leTan);
        var kt=new KhamBenhBUS.BanNhap(0,"","","");
        String p=nhan.tiepNhan(null,ca,benhNhan(so),"Khám và lập báo giá").getMaPhieuKham();
        kham.batDauKham(p);
        var duLieu=new KeHoachDieuTri();duLieu.setMucTieu("Điều trị qua hai lượt");
        duLieu.setCacDot(List.of(baoGiaTuy(16,26,36,46,47)));
        var namRang=keHoach.luuBaoGia(p,duLieu,false,false);
        can(namRang.getChiPhiDuKien().compareTo(new BigDecimal("5000000"))==0&&namRang.getKetThuc()==null,
                "14 năm răng báo giá năm triệu và không cần ngày kết thúc");
        namRang.setCacDot(List.of(baoGiaTuy(16,26,36)));
        var daGui=keHoach.luuBaoGia(p,namRang,true,false);
        String ma=daGui.getMaKHDT(), dot=daGui.getCacDot().getFirst().getMaDot();
        BigDecimal baTrieu=new BigDecimal("3000000"),haiTrieu=new BigDecimal("2000000");
        lenh("UPDATE dbo.DichVu SET donGia=1100000 WHERE maDV='DV023'");
        var x=tuVan.moTuVan(ma);
        can(x.giaApDung().compareTo(baTrieu)==0&&x.phacDo().getMaGoiDieuTri()==null&&x.cacDotTuVan().size()==1,
                "14 ba răng dùng đơn giá chốt ba triệu khi danh mục đổi, không cần gói");
        biChanNghiepVu(()->tuVan.luuTuVan(ma,daGui.getCapNhat(),baTrieu,true,"",Map.of(dot,haiTrieu),true),
                "khớp báo giá","14 chặn thay đổi tiền đã báo");
        biChanNghiepVu(()->tuVan.luuTuVan(ma,daGui.getCapNhat(),baTrieu,false,"",Map.of(dot,baTrieu),true),
                "đồng ý","14 xác nhận cần bệnh nhân đồng ý");
        var daXacNhan=tuVan.luuTuVan(ma,daGui.getCapNhat(),baTrieu,true,"Đồng ý",Map.of(dot,baTrieu),true).phacDo();
        lenh("UPDATE dbo.DichVu SET donGia=1000000 WHERE maDV='DV023'");
        daXacNhan.setCacDot(List.of(baoGiaTuy(16,46)));
        biChanNghiepVu(()->keHoach.luuBaoGia(p,daXacNhan,true,true),"đã được đưa","14 chặn báo giá thêm răng đã tính");
        daXacNhan.setCacDot(List.of(baoGiaTuy(46,47)));
        var coBoSung=keHoach.luuBaoGia(p,daXacNhan,true,true);
        String boSung=coBoSung.getCacDot().getLast().getMaDot();
        biChan(()->kham.ganDot(p,boSung),"14 chặn khám đợt bổ sung chưa xác nhận");
        kham.ganDot(p,dot);
        can(kham.layPhamViDot(p).getFirst().rangConLai().equals(Set.of(16,26,36)),"14 lần đầu điền đúng phạm vi");
        biChanNghiepVu(()->kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",
                Set.of(16),null,false,List.of())),"đã có trong phác đồ","14 chặn tính riêng răng đã có trong phác đồ");
        biChanNghiepVu(()->kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",
                Set.of(46),null,true,List.of())),"ngoài phạm vi","14 chặn ghi răng chưa duyệt vào đợt chính");
        kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(16),null,true,List.of()));
        biChanNghiepVu(()->kham.xemTruoc(p,kt,true),"chưa thực hiện","14 chưa đủ phạm vi thì chưa chốt đợt");
        var dx=new DeXuatTaiKhamBUS(ns,clock).tao(p,new DeXuatTaiKham(null,null,null,null,dot,d,null,90,
                "Tiếp tục đợt 1",null,null,null,null,List.of(new DichVuLichHen("DV023","Điều trị tủy",90))));
        can(new DeXuatTaiKhamBUS(leTan).timSDT(so).isEmpty(),"14 chưa bàn giao đề xuất trước khi kết thúc lượt");
        kham.chotLuot(p,kt,false,kham.xemTruoc(p,kt,false));
        can(khaThu(thu,p)==null,"14 lượt đầu không phát sinh tiền đợt");
        var h=lich(so,"16:30");h.setNgayHen(d);h.setMaDX(dx.maDX());
        h.setDichVuDuKien(List.of(new DichVuLichHen("DV023","Điều trị tủy",90)));
        String maHen=nhan.luuLich(h,ca);
        can(nhan.layLich(d,d).stream().anyMatch(a->maHen.equals(a.getMaLH())
                &&"Tái khám · Điều trị tủy · Đợt 1".equals(a.getNhanTaiKham())), "14 lịch hiển thị tên phác đồ và đợt");
        String p2=nhan.tiepNhan(maHen,ca,benhNhan(so),"Hoàn thành đợt 1").getMaPhieuKham();
        kham.batDauKham(p2);
        can(kham.dotCuaLuot(p2).maDot().equals(dot)&&kham.layPhamViDot(p2).getFirst().rangConLai().equals(Set.of(26,36)),
                "14 tái khám nối đợt và gợi ý hai răng còn lại");
        kham.luuDichVuThucTe(p2,new KhamBenhBUS.DichVuThucTe(null,"DV023",2,"",Set.of(26,36),null,true,List.of()));
        kham.luuDichVuThucTe(p2,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",Set.of(),null,false,List.of()));
        kham.chotLuot(p2,kt,true,kham.xemTruoc(p2,kt,true));
        var hd=thu.lapHoaDon(p2);
        can(hd.tinhTongTien().compareTo(new BigDecimal("3250000"))==0,
                "14 khoản phát sinh đang chờ không chặn thu đợt đã duyệt, số tiền gồm 250 nghìn ngoài phác đồ");
        thu.thanhToan(hd.getMaHD(),PhuongThucThanhToan.TIEN_MAT,hd.tinhTongTien());
        var hoSo=tuVan.moTuVan(ma);
        can(hoSo.giaApDung().compareTo(haiTrieu)==0&&hoSo.cacDotTuVan().size()==1,"14 chỉ tư vấn riêng hai răng bổ sung");
        tuVan.luuTuVan(ma,hoSo.phacDo().getCapNhat(),haiTrieu,true,"Đồng ý bổ sung",Map.of(boSung,haiTrieu),true);
        var soDu=thu.chiTietThu(p2).goi().tong();
        can(soDu.daThu().compareTo(baTrieu)==0&&soDu.conLai().compareTo(haiTrieu)==0
                &&thu.layHoaDon(hd.getMaHD()).tinhTongTien().compareTo(new BigDecimal("3250000"))==0,
                "14 xác nhận phát sinh giữ lịch sử hóa đơn và số dư đúng");
    }

    private void giaNhomVaBuoi() throws Exception {
        ketNoi.setAutoCommit(true);
        String sql=Files.readString(Path.of("database/15_GIA_NHOM_RANG_VA_BUOI_DIEU_TRI.sql"),StandardCharsets.UTF_8)
                .replaceAll("(?m)^GO\\s*$","");
        lenh(sql);lenh(sql);lenh("SET NOCOUNT OFF; SET XACT_ABORT OFF;");
        can(dem("SELECT COUNT(*) FROM dbo.BuoiDieuTri")==0,"15 giữ lịch sử, không tự sinh buổi cũ");
        var catalog=new DichVuBUS(quanLy);
        var dv=catalog.layDanhSach().stream().filter(x->"DV023".equals(x.getMaDV())).findFirst().orElseThrow();
        var chinTram=new BigDecimal("900000");
        var haiTrieu=new BigDecimal("2000000");
        var tongNhom=new BigDecimal("2900000");
        dv.setGiaTheoNhomRang(true);dv.setGiaNhom(Map.of(NhomRang.CUA,chinTram,NhomRang.HAM_LON,haiTrieu));
        catalog.luu(dv);
        var docDV=catalog.layDanhSach().stream().filter(x->"DV023".equals(x.getMaDV())).findFirst().orElseThrow();
        can(docDV.giaTheoRang(Set.of(11,16)).equals(Map.of(11,chinTram.setScale(2),16,haiTrieu.setScale(2))),
                "15 bảng giá nhóm ghi và đọc qua màn Quản lý");
        LocalDate d=ngay.plusDays(20);
        String ca="PC-V6",caSau="PC-V6-SAU",caDatLai="PC-V6-DAT-LAI";
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES"
                +"('"+ca+"','NV023','PK001','"+d+"','13:30','23:00','CHIEU'),"
                +"('"+caSau+"','NV023','PK001','"+d.plusDays(1)+"','13:30','23:00','CHIEU'),"
                +"('"+caDatLai+"','NV023','PK001','"+d.plusDays(3)+"','13:30','23:00','CHIEU')");
        var ns=phien("NV023",ChucVu.NHA_SI);
        var clock=dongHo(d,LocalTime.of(16,0));
        var nhan=new TiepNhanBUS(leTan,clock);
        var kham=new KhamBenhBUS(ns,clock);
        var keHoach=new KeHoachDieuTriBUS(ns,clock);
        var tuVan=new TaiChinhKeHoachBUS(leTan);
        var duyet=new TaiChinhKeHoachBUS(quanLy);
        var thu=new ThuNganBUS(leTan);
        var kt=new KhamBenhBUS.BanNhap(0,"","","");
        String p=nhan.tiepNhan(null,ca,benhNhan("0900000088"),"Khám răng nhóm giá").getMaPhieuKham();
        kham.batDauKham(p);
        biChanNghiepVu(()->kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",
                Set.of(13),null,false,List.of())),"Chưa có giá cấu hình","15 nhóm chưa đặt giá bị chặn");
        var dong=kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(null,"DV023",2,"",
                Set.of(11,16),null,false,List.of()));
        can(dong.size()==2&&dong.stream().map(ChiTietPhieuKham::tinhThanhTien).reduce(BigDecimal.ZERO,BigDecimal::add)
                .compareTo(tongNhom)==0,"15 răng 11 và 16 tính riêng từng nhóm, tổng 2,9 triệu");
        dv.setGiaNhom(Map.of(NhomRang.CUA,chinTram,NhomRang.HAM_LON,new BigDecimal("2100000")));
        catalog.luu(dv);
        var rangHam=dong.stream().filter(x->x.getRang().contains(16)).findFirst().orElseThrow();
        var daSua=kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(rangHam.getMaCTPK(),"DV023",1,
                "Ghi chú cập nhật",Set.of(16),null,false,List.of()));
        can(daSua.size()==2&&daSua.stream().anyMatch(x->rangHam.getMaCTPK().equals(x.getMaCTPK())
                        &&"Ghi chú cập nhật".equals(x.getGhiChu())&&haiTrieu.compareTo(x.getDonGiaApDung())==0),
                "Sửa đúng dòng dịch vụ hiện có và giữ đơn giá nhóm răng đã lưu");
        kham.chotLuot(p,kt,false,kham.xemTruoc(p,kt,false));
        biChanNghiepVu(()->kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(rangHam.getMaCTPK(),"DV023",1,
                "Sửa sau khi hoàn tất",Set.of(16),null,false,List.of())),"Chỉ được sửa phiếu đang khám",
                "Chặn sửa dịch vụ khi phiếu đã hoàn tất");
        can(thu.lapHoaDon(p).tinhTongTien().compareTo(tongNhom)==0,"15 đổi bảng giá không đổi đơn giá trên phiếu");
        dv.setGiaNhom(Map.of(NhomRang.CUA,chinTram,NhomRang.HAM_LON,haiTrieu));catalog.luu(dv);

        String pSua=nhan.tiepNhan(null,ca,benhNhan("0900000178"),"Sửa dịch vụ đổi nhóm răng").getMaPhieuKham();
        kham.batDauKham(pSua);
        var truocSua=kham.luuDichVuThucTe(pSua,new KhamBenhBUS.DichVuThucTe(null,"DV023",2,"",
                Set.of(11,12),null,false,List.of())).getFirst();
        can(truocSua.tinhThanhTien().compareTo(new BigDecimal("1800000"))==0,"Sửa dịch vụ: răng 11 và 12 là 1,8 triệu");
        var thayRang=new KhamBenhBUS.DichVuThucTe(truocSua.getMaCTPK(),"DV023",2,"Đổi răng 12 sang 16",
                Set.of(11,16),null,false,List.of(),List.of(KhamBenhBUS.ServiceSnapshot.tu(truocSua)),tongNhom);
        ketNoi.setAutoCommit(true);
        lenh("ALTER TABLE dbo.ChiTietPhieuKham ADD CONSTRAINT CK_Test_SuaGia_Rollback "
                +"CHECK(ghiChu<>N'Đổi răng 12 sang 16' OR nhomRangApDung<>'HAM_LON')");
        try {
            biChan(()->kham.luuDichVuThucTe(pSua,thayRang),"Sửa dịch vụ: lỗi SQL sau khi đang cập nhật các dòng nhóm");
            var kiemLoi=kham.layPhieu(pSua).getDanhSachDichVu();
            can(kiemLoi.size()==1&&kiemLoi.getFirst().getRang().equals(Set.of(11,12)),
                    "Sửa dịch vụ: rollback giữ giá và liên kết răng của dòng gốc");
        } finally {
            ketNoi.setAutoCommit(true);
            lenh("ALTER TABLE dbo.ChiTietPhieuKham DROP CONSTRAINT CK_Test_SuaGia_Rollback");
        }
        kham.luuDichVuThucTe(pSua,thayRang);
        var taiSua=kham.layPhieu(pSua).getDanhSachDichVu();
        can(taiSua.size()==2&&taiSua.stream().anyMatch(x->x.getMaCTPK().equals(truocSua.getMaCTPK())&&x.getRang().equals(Set.of(11)))
                &&taiSua.stream().anyMatch(x->x.getRang().equals(Set.of(16)))
                &&taiSua.stream().map(ChiTietPhieuKham::tinhThanhTien).reduce(BigDecimal.ZERO,BigDecimal::add).compareTo(tongNhom)==0,
                "Sửa dịch vụ: reload răng 11 và 16, giữ mã dòng răng 11 và tổng 2,9 triệu");
        var maSua=taiSua.stream().map(ChiTietPhieuKham::getMaCTPK).collect(java.util.stream.Collectors.toSet());
        can(kham.xoaDichVu(pSua,truocSua.getMaCTPK(),maSua).isEmpty(),"Bỏ một dịch vụ xóa đủ các dòng giá nhóm");
        kham.chotLuot(pSua,kt,false,kham.xemTruoc(pSua,kt,false));

        var motTrieuTam=new BigDecimal("1800000");
        var baoGiaMoi=new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",chinTram,2,
                DichVu.PhamVi.RANG,Set.of(11,12),null,Map.of(11,chinTram,12,chinTram),null,null);
        var nhanRang=new TinhTrangRang(11,null,"Cần điều trị tủy","Ghi nhận","Đau về đêm");
        var dangKhamMoi=nhan.tiepNhan(null,ca,benhNhan("0900000179"),"Tạo phác đồ trực tiếp").getMaPhieuKham();
        kham.batDauKham(dangKhamMoi);
        var nguonMoi=new KeHoachDieuTriBUS.NguonDichVu(baoGiaMoi,List.of(),List.of(nhanRang),"");
        var phacDoMoi=keHoach.luuBaoGia(dangKhamMoi,phacDoHaiBuoi(d,baoGiaMoi,false),true,false,nguonMoi);
        var previewMoi=kham.xemTruoc(dangKhamMoi,kt,false);
        can(previewMoi.dichVu().isEmpty()&&previewMoi.phiRieng().signum()==0
                &&previewMoi.chanDoan().contains("Răng 11: Cần điều trị tủy")
                &&phacDoMoi.getChiPhiDuKien().compareTo(motTrieuTam)==0
                &&tuVan.choTuVan().stream().anyMatch(x->phacDoMoi.getMaKHDT().equals(x.maKHDT())),
                "Lập phác đồ từ dịch vụ chuyển ghi nhận răng và báo giá tới lễ tân, chưa ghi thực hiện hay tính phí");
        kham.chotLuot(dangKhamMoi,kt,false,previewMoi);
        can(khaThu(thu,dangKhamMoi)==null,"Phiếu chỉ có phác đồ đang chờ không phát sinh hóa đơn");

        String soChuyen="0900000180";
        var pChuyen=nhan.tiepNhan(null,ca,benhNhan(soChuyen),"Chuyển dịch vụ đã thêm").getMaPhieuKham();
        kham.batDauKham(pChuyen);
        var cuChuyen=kham.luuDichVuThucTe(pChuyen,new KhamBenhBUS.DichVuThucTe(null,"DV023",2,"Ghi nhận ban đầu",
                Set.of(11,12),null,false,List.of(nhanRang))).getFirst();
        var daChon=new KeHoachDieuTriBUS.NguonDichVu(baoGiaMoi,List.of(KhamBenhBUS.ServiceSnapshot.tu(cuChuyen)),List.of(),"");
        biChanNghiepVu(()->keHoach.luuBaoGia(pChuyen,phacDoHaiBuoi(d,baoGiaMoi,true),true,false),
                "đã có trong khám lẻ","Báo giá cùng phạm vi bắt buộc chuyển dòng khám lẻ đã có");
        var thieuRang=new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",chinTram,1,DichVu.PhamVi.RANG,
                Set.of(11),null,Map.of(11,chinTram),null,null);
        biChanNghiepVu(()->keHoach.luuBaoGia(pChuyen,phacDoHaiBuoi(d,thieuRang,true),true,false,daChon),
                "toàn bộ phạm vi","Chặn chuyển nếu bỏ sót một răng của dịch vụ đã có");
        can(kham.xemTruoc(pChuyen,kt,false).phiRieng().compareTo(motTrieuTam)==0,"Chuyển thất bại giữ trọn tiền khám lẻ");
        var nhapChuyen=keHoach.luuBaoGia(pChuyen,phacDoHaiBuoi(d,baoGiaMoi,true),false,false,daChon);
        var daChuyen=kham.layPhieu(pChuyen).getDanhSachDichVu().getFirst();
        can(daChuyen.getMaCTPK().equals(cuChuyen.getMaCTPK())&&daChuyen.getMaKHDTBaoGom().equals(nhapChuyen.getMaKHDT())
                &&!daChuyen.isDaThucHien()&&kham.xemTruoc(pChuyen,kt,false).phiRieng().signum()==0,
                "Lưu chuyển giữ mã và ghi nhận gốc, bỏ khỏi khám lẻ nhưng chưa xác nhận thực hiện");
        var guiChuyen=keHoach.luuBaoGia(pChuyen,nhapChuyen,true,false);
        var dotChuyen=guiChuyen.getCacDot().getFirst().getMaDot();
        tuVan.luuTuVan(guiChuyen.getMaKHDT(),guiChuyen.getCapNhat(),motTrieuTam,true,"Đồng ý",
                Map.of(dotChuyen,motTrieuTam),true);
        can(kham.layPhieu(pChuyen).getDanhSachDichVu().getFirst().getMaDotBaoGom().equals(dotChuyen),
                "Chốt giá liên kết dịch vụ đã chuyển với buổi đầu của chính lần khám");
        biChanNghiepVu(()->kham.xemTruoc(pChuyen,kt,true),"chưa hoàn thành","Hai buổi dùng một báo giá chưa đến hạn ở buổi đầu");
        kham.chotLuot(pChuyen,kt,false,kham.xemTruoc(pChuyen,kt,false));
        can(khaThu(thu,pChuyen)==null,"Buổi 1 đã khám và chưa phát sinh khoản thu");
        biChanNghiepVu(()->keHoach.luuBaoGia(pChuyen,phacDoHaiBuoi(d,baoGiaMoi,true),true,false,daChon),
                "Chỉ được sửa phiếu đang khám","Không đổi nguồn phí của lượt đã hoàn tất");
        var buoiChuyen=guiChuyen.getCacDot().getFirst().getCacBuoi().getLast();
        var dvChuyen=List.of(new DichVuLichHen("DV023","Điều trị tủy",90));
        var dxChuyen=new DeXuatTaiKhamBUS(ns,clock).tao(pChuyen,new DeXuatTaiKham(null,null,null,null,dotChuyen,
                d.plusDays(1),d.plusDays(1),90,"Hoàn tất răng 11 và 12",null,null,null,null,dvChuyen,
                null,null,buoiChuyen.maBuoi(),null,null,null,false));
        can(new DeXuatTaiKhamBUS(leTan).danhSach().stream().anyMatch(x->dxChuyen.maDX().equals(x.maDX())),
                "Đề xuất buổi 2 xuất hiện khi mở danh sách lễ tân, không cần nhập số điện thoại");
        var henChuyen=lich(soChuyen,"20:00");
        henChuyen.setNgayHen(d.plusDays(1));henChuyen.setMaDX(dxChuyen.maDX());henChuyen.setDichVuDuKien(dvChuyen);
        String maHenChuyen=nhan.luuLich(henChuyen,caSau);
        var clockBuoiHai=dongHo(d.plusDays(1),LocalTime.of(20,0));
        String pBuoiHai=new TiepNhanBUS(leTan,clockBuoiHai).tiepNhan(maHenChuyen,caSau,benhNhan(soChuyen),
                "Buổi hai").getMaPhieuKham();
        var khamBuoiHai=new KhamBenhBUS(ns,clockBuoiHai);
        khamBuoiHai.batDauKham(pBuoiHai);
        can(khamBuoiHai.dotCuaLuot(pBuoiHai).maDot().equals(dotChuyen)
                &&khamBuoiHai.layPhamViDot(pBuoiHai).getFirst().rangConLai().equals(Set.of(11,12))
                &&khamBuoiHai.layPhieu(pBuoiHai).getDanhSachDichVu().isEmpty(),
                "Tiếp nhận buổi 2 nhận đúng đợt và răng, giữ danh sách thực tế trống");
        khamBuoiHai.luuDichVuThucTe(pBuoiHai,new KhamBenhBUS.DichVuThucTe(null,"DV023",2,"Hoàn tất",
                Set.of(11,12),null,true,List.of()));
        khamBuoiHai.chotLuot(pBuoiHai,kt,true,khamBuoiHai.xemTruoc(pBuoiHai,kt,true));
        var hoaDonChuyen=thu.lapHoaDon(pBuoiHai);
        can(hoaDonChuyen.tinhTongTien().compareTo(motTrieuTam)==0,"Buổi 2 chỉ thu 1,8 triệu của đợt đã hoàn thành");
        thu.thanhToan(hoaDonChuyen.getMaHD(),PhuongThucThanhToan.TIEN_MAT,motTrieuTam);
        biChan(()->thu.thanhToan(hoaDonChuyen.getMaHD(),PhuongThucThanhToan.TIEN_MAT,motTrieuTam),"Không thu lại khoản đã thanh toán");

        String pChia=nhan.tiepNhan(null,ca,benhNhan("0900000181"),"Chia răng ra hai đợt").getMaPhieuKham();
        kham.batDauKham(pChia);
        var keHoachChia=new KeHoachDieuTri();
        var dotRang=new ArrayList<DotDieuTri>();
        for(int r:List.of(11,12)){
            var dotR=new DotDieuTri();
            dotR.setTen("Điều trị tủy răng "+r);
            dotR.setBaoGia(List.of(new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",chinTram,1,
                    DichVu.PhamVi.RANG,Set.of(r),null,Map.of(r,chinTram),null,null)));
            dotR.setCacBuoi(List.of(new BuoiDieuTri("Điều trị","",List.of("DV023"),90,d,null,"",r==11)));
            dotRang.add(dotR);
        }
        keHoachChia.setCacDot(dotRang);
        var guiChia=keHoach.luuBaoGia(pChia,keHoachChia,true,false,nguonMoi);
        var cacDotChia=guiChia.getCacDot();
        can(guiChia.getChiPhiDuKien().compareTo(motTrieuTam)==0&&cacDotChia.stream()
                .allMatch(a->a.getChiPhiDuKien().compareTo(chinTram)==0),"Chia hai răng thành hai đợt 900 nghìn, tổng giữ 1,8 triệu");
        tuVan.luuTuVan(guiChia.getMaKHDT(),guiChia.getCapNhat(),motTrieuTam,true,"Đồng ý",
                Map.of(cacDotChia.getFirst().getMaDot(),chinTram,cacDotChia.getLast().getMaDot(),chinTram),true);
        kham.luuDichVuThucTe(pChia,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(11),null,true,List.of()));
        kham.chotLuot(pChia,kt,true,kham.xemTruoc(pChia,kt,true));
        var hdChia=thu.lapHoaDon(pChia);
        can(hdChia.tinhTongTien().compareTo(chinTram)==0,"Đợt 1 hoàn thành chỉ thu 900 nghìn");
        thu.thanhToan(hdChia.getMaHD(),PhuongThucThanhToan.TIEN_MAT,chinTram);
        can(thu.chiTietThu(pChia).goi().tong().conLai().compareTo(chinTram)==0,"Đợt 2 chưa đến hạn, số dư còn 900 nghìn");

        var pLanSau=nhan.tiepNhan(null,ca,benhNhan("0900000182"),"Chuyển chỉ định sang lần sau").getMaPhieuKham();
        kham.batDauKham(pLanSau);
        var ctLanSau=kham.luuDichVuThucTe(pLanSau,new KhamBenhBUS.DichVuThucTe(null,"DV023",2,"Chưa thực hiện",
                Set.of(11,12),null,false,List.of(nhanRang))).getFirst();
        keHoach.luuBaoGia(pLanSau,phacDoHaiBuoi(d,baoGiaMoi,false),true,false,
                new KeHoachDieuTriBUS.NguonDichVu(baoGiaMoi,List.of(KhamBenhBUS.ServiceSnapshot.tu(ctLanSau)),List.of(),""));
        kham.chotLuot(pLanSau,kt,false,kham.xemTruoc(pLanSau,kt,false));
        var chiDinh=kham.layPhieu(pLanSau).getDanhSachDichVu().getFirst();
        can(!chiDinh.isDaThucHien()&&chiDinh.getMaDotBaoGom()==null&&khaThu(thu,pLanSau)==null,
                "Chốt phiếu gốc không xác nhận thực hiện hoặc tính phí cho chỉ định đã chuyển sang lần sau");

        String so="0900000089";
        String p1=nhan.tiepNhan(null,ca,benhNhan(so),"Điều trị hai buổi").getMaPhieuKham();
        kham.batDauKham(p1);
        var q=new KeHoachDieuTri();q.setTen("Điều trị răng 16");
        var dot=new DotDieuTri();
        dot.setTen("Điều trị tủy");
        dot.setSoBuoiDuKien(2);
        dot.setBaoGia(List.of(new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",haiTrieu,1,
                DichVu.PhamVi.RANG,Set.of(16),null,Map.of(16,haiTrieu),haiTrieu,"Theo đề xuất đã tư vấn")));
        dot.setCacBuoi(List.of(
                new BuoiDieuTri("Điều trị ban đầu","",List.of("DV023"),90,d,d,"",true),
                new BuoiDieuTri("Hoàn tất điều trị tủy","",List.of("DV023"),90,d.plusDays(1),d.plusDays(1),"",false)));
        q.setCacDot(List.of(dot));
        long soPhacDo=dem("SELECT COUNT(*) FROM dbo.KeHoachDieuTri");
        long soDot=dem("SELECT COUNT(*) FROM dbo.DotDieuTri");
        long soBuoi=dem("SELECT COUNT(*) FROM dbo.BuoiDieuTri");
        ketNoi.setAutoCommit(true);
        lenh("ALTER TABLE dbo.BuoiDieuTri ADD CONSTRAINT CK_Test_Buoi_Rollback "
                +"CHECK(thuTu=1 OR ten<>N'Hoàn tất điều trị tủy')");
        try {
            biChan(()->keHoach.luuBaoGia(p1,q,true,false),"15 SQL lỗi khi lưu buổi thứ hai");
            can(dem("SELECT COUNT(*) FROM dbo.KeHoachDieuTri")==soPhacDo
                    &&dem("SELECT COUNT(*) FROM dbo.DotDieuTri")==soDot
                    &&dem("SELECT COUNT(*) FROM dbo.BuoiDieuTri")==soBuoi,"15 rollback phác đồ, đợt và buổi khi lưu dở");
        } finally {
            ketNoi.setAutoCommit(true);
            lenh("ALTER TABLE dbo.BuoiDieuTri DROP CONSTRAINT CK_Test_Buoi_Rollback");
        }
        var gui=keHoach.luuBaoGia(p1,q,true,false);
        String ma=gui.getMaKHDT(),mDot=gui.getCacDot().getFirst().getMaDot();
        can(gui.isChoDuyetNgoaiLe()&&duyet.choDuyetGia().stream().anyMatch(r->ma.equals(r.maKHDT())),
                "15 giá ngoại lệ sang hàng chờ Quản lý");
        biChanNghiepVu(()->tuVan.moTuVan(ma),"phê duyệt","15 Lễ tân chưa thể xác nhận giá ngoại lệ");
        biChan(()->tuVan.duyetNgoaiLe(ma,gui.getCapNhat()),"15 Lễ tân không có quyền duyệt ngoại lệ");
        duyet.duyetNgoaiLe(ma,gui.getCapNhat());
        var h=tuVan.moTuVan(ma);
        tuVan.luuTuVan(ma,h.phacDo().getCapNhat(),haiTrieu,true,"",Map.of(mDot,haiTrieu),true);
        var dot1=keHoach.lay(p1).stream().filter(k->ma.equals(k.getMaKHDT())).findFirst().orElseThrow().getCacDot().getFirst();
        var buoi2=dot1.getCacBuoi().getLast();
        can(p1.equals(dot1.getCacBuoi().getFirst().maPhieuKham())&&buoi2.maPhieuKham()==null,
                "15 xác nhận chi phí gắn phiếu hiện tại vào buổi 1");
        kham.luuDichVuThucTe(p1,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(16),null,true,List.of()));
        biChanNghiepVu(()->kham.xemTruoc(p1,kt,true),"buổi điều trị chưa hoàn thành","15 chặn chốt đợt còn buổi 2");
        kham.chotLuot(p1,kt,false,kham.xemTruoc(p1,kt,false));
        can(khaThu(thu,p1)==null,"15 hoàn tất buổi 1 chưa có khoản thu đợt");
        can(new DanhSachChoKhamBUS(ns).layDanhSach(d).stream()
                        .noneMatch(pk->pk.getTrangThaiKham()==TrangThaiKham.DA_KHAM),
                "Danh sách Nha sĩ lọc phiếu hoàn tất từ truy vấn");

        var lichDV=List.of(new DichVuLichHen("DV023","Điều trị tủy",90));
        var deXuatBUS=new DeXuatTaiKhamBUS(ns,clock);
        var leTanDX=new DeXuatTaiKhamBUS(leTan);
        var ngayGoiY=d.plusDays(2);
        var dxCu=deXuatBUS.tao(p1,new DeXuatTaiKham(null,null,null,null,null,
                ngayGoiY,ngayGoiY.plusDays(1),90,"Đề xuất có khoảng ngày",null,null,null,null,lichDV));
        var henSom=lich(so,"15:00");henSom.setNgayHen(d.plusDays(1));henSom.setMaDX(dxCu.maDX());
        henSom.setDichVuDuKien(lichDV);
        biChanNghiepVu(()->nhan.luuLich(henSom,caSau),"ngoài khoảng đề xuất",
                "Đề xuất cũ có đủ hai mốc vẫn áp dụng giới hạn ngày");
        biChan(()->new DeXuatTaiKhamBUS(nhaSi).xoa(dxCu.maDX()),"Nha sĩ khác không xóa đề xuất của nha sĩ lập");
        biChan(()->new DeXuatTaiKhamBUS(yTa).xoa(dxCu.maDX()),"Y tá không xóa đề xuất");
        leTanDX.xoa(dxCu.maDX());
        can(leTanDX.danhSach().stream().anyMatch(x->dxCu.maDX().equals(x.maDX())&&"DA_HUY".equals(x.trangThai()))
                &&leTanDX.timSDT(so).stream().noneMatch(x->dxCu.maDX().equals(x.maDX())),
                "Lễ tân xóa đề xuất đang chờ khỏi hàng xử lý và giữ trạng thái đã hủy");
        var goiYDocLap=new DeXuatTaiKham(null,null,null,null,null,ngayGoiY,null,90,
                "Kiểm tra lại",null,null,null,null,lichDV);
        var lapLai=new DeXuatTaiKham(null,null,null,null,null,ngayGoiY,null,90,
                "  KIỂM TRA   LẠI  ",null,null,null,null,lichDV);
        var docLap=deXuatBUS.tao(p1,goiYDocLap);
        biChanNghiepVu(()->deXuatBUS.tao(p1,lapLai),"đã có đề xuất tái khám độc lập",
                "Chặn gửi lặp đề xuất độc lập đang chờ, kể cả khi đổi hoa thường và dấu cách");
        var henDocLap=lich(so,"14:00");henDocLap.setNgayHen(d.plusDays(3));henDocLap.setMaDX(docLap.maDX());
        henDocLap.setDichVuDuKien(lichDV);
        nhan.luuLich(henDocLap,caDatLai);
        biChanNghiepVu(()->leTanDX.xoa(docLap.maDX()),"lịch hẹn còn hiệu lực","Chặn xóa đề xuất đã có lịch");
        biChanNghiepVu(()->deXuatBUS.tao(p1,goiYDocLap),"đã có đề xuất tái khám độc lập",
                "Chặn gửi lặp đề xuất độc lập đã có lịch");
        can(deXuatBUS.theoPhieu(p1).stream().filter(x->x.trungDeXuatDocLap(p1,ngayGoiY,goiYDocLap.lyDo())).count()==1,
                "Chỉ lưu một đề xuất độc lập cùng phiếu, ngày và lý do");
        nhan.huyLich(henDocLap.getMaLH());
        deXuatBUS.xoa(docLap.maDX());
        can(dem("SELECT COUNT(*) FROM dbo.LichHen WHERE maLH='"+henDocLap.getMaLH()+"' AND trangThai='DA_HUY'")==1,
                "Xóa đề xuất chờ đặt lại giữ lịch hẹn đã hủy");
        var goiYLai=deXuatBUS.tao(p1,goiYDocLap);
        can(!goiYLai.maDX().equals(docLap.maDX()),"Có thể tạo lại đề xuất cùng nội dung sau khi xóa");
        var dx=deXuatBUS.tao(p1,new DeXuatTaiKham(null,null,null,null,mDot,
                ngayGoiY,null,90,"Hoàn tất điều trị",null,null,null,null,lichDV,
                null,null,buoi2.maBuoi(),null,null,null,false));
        can(leTanDX.danhSach().stream().anyMatch(x->dx.maDX().equals(x.maDX())&&buoi2.ten().equals(x.tenBuoi())
                        &&ngayGoiY.equals(x.tuNgay())&&x.denNgay()==null),
                "15 hàng chờ tải đề xuất đã lưu một ngày sau khi hoàn tất khám");
        var h1=lich(so,"16:30");h1.setNgayHen(d.plusDays(1));h1.setMaDX(dx.maDX());h1.setDichVuDuKien(lichDV);
        String lichCu=nhan.luuLich(h1,caSau);
        can(nhan.layLich(d.plusDays(1),d.plusDays(1)).stream().anyMatch(x->lichCu.equals(x.getMaLH())
                        &&x.getNgayHen().isBefore(ngayGoiY)&&x.getGioKetThuc().equals(LocalTime.of(18,0))),
                "Đề xuất một ngày cho phép đặt trước ngày gợi ý và giữ 90 phút");
        var h2=lich(so,"17:00");h2.setNgayHen(d.plusDays(1));h2.setMaDX(dx.maDX());h2.setDichVuDuKien(lichDV);
        biChan(()->nhan.luuLich(h2,caSau),"15 không thể đặt cùng buổi hai lần");
        nhan.huyLich(lichCu);
        can(leTanDX.danhSach().stream().anyMatch(x->dx.maDX().equals(x.maDX())&&x.datLai()),
                "15 hủy lịch đưa đề xuất về Cần đặt lại lịch");
        h2.setNgayHen(d.plusDays(3));
        String hen=nhan.luuLich(h2,caDatLai);
        can(nhan.layLich(d.plusDays(3),d.plusDays(3)).stream().anyMatch(x->hen.equals(x.getMaLH())
                        &&x.getNgayHen().isAfter(ngayGoiY)),
                "Đề xuất một ngày cho phép đặt lại sau ngày gợi ý");
        can(!hen.equals(lichCu)&&dem("SELECT COUNT(*) FROM dbo.LichHen WHERE maBuoiDieuTri='"+buoi2.maBuoi()+"'")==2,
                "15 lịch cũ và lịch mới giữ liên kết cùng buổi");
        var clockSau=dongHo(d.plusDays(3),LocalTime.of(17,0));
        String p2=new TiepNhanBUS(leTan,clockSau).tiepNhan(hen,caDatLai,benhNhan(so),"Hoàn tất tủy").getMaPhieuKham();
        var khamSau=new KhamBenhBUS(ns,clockSau);
        khamSau.batDauKham(p2);
        can(p2.equals(keHoach.lay(p2).stream().filter(k->ma.equals(k.getMaKHDT())).findFirst().orElseThrow()
                .getCacDot().getFirst().getCacBuoi().getLast().maPhieuKham()),"15 tiếp nhận liên kết phiếu mới vào buổi 2");
        khamSau.luuDichVuThucTe(p2,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(16),null,true,List.of()));
        khamSau.chotLuot(p2,kt,true,khamSau.xemTruoc(p2,kt,true));
        var hd=thu.lapHoaDon(p2);
        can(hd.tinhTongTien().compareTo(haiTrieu)==0,"15 chốt hai buổi chỉ thu một khoản đợt");
        biChanNghiepVu(()->thu.lapHoaDon(p2),"đã có hóa đơn","15 mỗi phiếu chỉ được lập một hóa đơn");
        thu.thanhToan(hd.getMaHD(),PhuongThucThanhToan.TIEN_MAT,haiTrieu);
        biChan(()->thu.thanhToan(hd.getMaHD(),PhuongThucThanhToan.TIEN_MAT,haiTrieu),"15 không thu hóa đơn lần hai");
    }

    private static KeHoachDieuTri phacDoHaiBuoi(LocalDate ngay,DongBaoGiaDieuTri gia,boolean hienTai){
        var k=new KeHoachDieuTri();
        k.setTen("Điều trị tủy từ dịch vụ");
        var dot=new DotDieuTri();
        dot.setTen("Điều trị tủy");dot.setSoBuoiDuKien(2);
        dot.setBaoGia(List.of(gia));
        dot.setCacBuoi(List.of(
                new BuoiDieuTri("Điều trị ban đầu","",List.of(gia.maDV()),90,ngay,ngay,"",hienTai),
                new BuoiDieuTri("Hoàn tất điều trị","",List.of(gia.maDV()),90,ngay.plusDays(1),null,"",false)));
        k.setCacDot(List.of(dot));
        return k;
    }

    private void banNhapThieuGia() throws Exception {
        ketNoi.setAutoCommit(true);
        String sql=Files.readString(Path.of("database/16_BAN_NHAP_PHAC_DO_CHUA_DU_GIA.sql"),StandardCharsets.UTF_8)
                .replaceAll("(?m)^GO\\s*$","");
        lenh(sql);lenh(sql);lenh("SET NOCOUNT OFF; SET XACT_ABORT OFF;");
        can(dem("SELECT COUNT(*) FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.DotDieuTriDichVu') AND name='CK_DTDV_BaoGiaHoacNhap'")==1,
                "16 migration mới chạy lại an toàn");
        var ngayKham=ngay.plusDays(24);
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES"
                +"('PC-WIZARD','NV023','PK001','"+ngayKham+"','13:30','23:00','CHIEU')");
        var clock=dongHo(ngayKham,LocalTime.of(16,0));
        var ns=phien("NV023",ChucVu.NHA_SI);
        var nhan=new TiepNhanBUS(leTan,clock);
        var kham=new KhamBenhBUS(ns,clock);
        var bus=new KeHoachDieuTriBUS(ns,clock);
        var tuVan=new TaiChinhKeHoachBUS(leTan);
        var p=nhan.tiepNhan(null,"PC-WIZARD",benhNhan("0900000093"),"Kiểm thử bản nháp").getMaPhieuKham();
        kham.batDauKham(p);
        var k=new KeHoachDieuTri();
        k.setTen("Điều trị hai nhóm răng");k.setChanDoanLienQuan("Chẩn đoán tại phiếu nguồn");
        k.setBatDau(ngayKham.minusDays(1));
        var d=new DotDieuTri();d.setTen("Điều trị tủy");d.setSoBuoiDuKien(2);
        d.setBaoGia(List.of(new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",null,2,
                DichVu.PhamVi.RANG,Set.of(13,16),null)));
        d.setCacBuoi(List.of(new BuoiDieuTri("Điều trị","",List.of("DV023"),90,null,null,"",false),
                new BuoiDieuTri("Hoàn tất","",List.of("DV023"),30,null,null,"",false)));
        k.setCacDot(List.of(d));
        biChanNghiepVu(()->bus.luuBaoGia(p,k,false,false),"từ hôm nay","16 chặn ngày quá khứ ở kế hoạch mới");
        k.setBatDau(ngayKham);
        var nhap=bus.luuBaoGia(p,k,false,false);
        var dong=nhap.getCacDot().getFirst().getBaoGia().getFirst();
        can(nhap.getTrangThai()==TrangThaiKeHoach.NHAP&&nhap.getChiPhiDuKien()==null&&dong.thanhTien()==null
                        &&dong.giaRang().containsKey(16)&&dong.rang().equals(Set.of(13,16))
                        &&nhap.getCacDot().getFirst().getCacBuoi().size()==2
                        &&"Chẩn đoán tại phiếu nguồn".equals(nhap.getChanDoanLienQuan()),
                "16 mở lại bản nháp giữ răng, giá từng phần, chẩn đoán và hai buổi");
        biChanNghiepVu(()->bus.luuBaoGia(p,nhap,true,false),"Chưa có giá","16 chặn gửi bản nháp chưa đủ giá");
        can(tuVan.choTuVan().stream().noneMatch(x->nhap.getMaKHDT().equals(x.maKHDT()))
                        &&dem("SELECT COUNT(*) FROM dbo.BuoiDieuTri WHERE maPhieuKham='"+p+"'")==0,
                "16 bản nháp không vào tư vấn và không gắn phiếu khám hiện tại");
        var catalog=new DichVuBUS(quanLy);
        var dichVu=catalog.layDanhSach().stream().filter(x->"DV023".equals(x.getMaDV())).findFirst().orElseThrow();
        var gia=new EnumMap<NhomRang,BigDecimal>(NhomRang.class);
        gia.putAll(dichVu.getGiaNhom());
        gia.put(NhomRang.NANH,new BigDecimal("1100000"));dichVu.setGiaNhom(gia);catalog.luu(dichVu);
        var daGui=bus.luuBaoGia(p,nhap,true,false);
        can(daGui.getChiPhiDuKien().compareTo(new BigDecimal("3100000"))==0
                        &&tuVan.choTuVan().stream().anyMatch(x->daGui.getMaKHDT().equals(x.maKHDT())),
                "16 bổ sung giá cho bản nháp và gửi vào hàng chờ lễ tân");
        biChanNghiepVu(()->bus.luuBaoGia(p,nhap,true,false),"vừa thay đổi","16 gửi lặp bản nháp đã thay đổi bị chặn");
        var data=tuVan.moTuVan(daGui.getMaKHDT());
        tuVan.luuTuVan(daGui.getMaKHDT(),data.phacDo().getCapNhat(),data.giaApDung(),true,"",
                Map.of(daGui.getCacDot().getFirst().getMaDot(),data.giaApDung()),true);
        can(kham.dotCuaLuot(p)==null,"16 bắt đầu lần sau không gắn phiếu hiện tại sau thỏa thuận");
    }

    private static Map<String, List<String>> chupBangThat(Connection c) throws Exception {
        Map<String, List<String>> k = new TreeMap<>();
        for (String ten : BANG) {
            try(var check=c.prepareStatement("SELECT OBJECT_ID(?, 'U')")){check.setString(1,"dbo."+ten);try(var rs=check.executeQuery()){rs.next();if(rs.getObject(1)==null)continue;}}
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

    private void nhanSuVaKhoaTaiKhoan() throws Exception {
        ketNoi.setAutoCommit(true);
        lenh("""
                INSERT dbo.NhanVien(maNV,hoTen,gioiTinh,ngaySinh,soDienThoai,chucVu,trangThaiLamViec) VALUES
                   ('NV0901',N'Nhân viên đã nghỉ',N'Nữ','19900101','0900000901','LE_TAN',0),
                   ('NV0902',N'Nhân viên có hai ca',N'Nam','19900101','0900000902','Y_TA',1),
                   ('NV0903',N'Nhân viên có ca ngày mai',N'Nam','19900101','0900000903','Y_TA',1),
                   ('NV0904',N'Nhân viên chưa cấp tài khoản',N'Nữ','19900101','0900000904','LE_TAN',0),
                   ('NV0905',N'Nhân viên chuẩn bị nghỉ',N'Nữ','19900101','0900000905','LE_TAN',1);
                INSERT dbo.TaiKhoan(maTaiKhoan,maNV,tenDangNhap,matKhau)
                SELECT REPLACE(maNV,'NV','TK'),maNV,maNV,N'Tam123!'
                FROM dbo.NhanVien WHERE maNV IN ('NV0901','NV0902','NV0903','NV0905');
                """);
        lenh("""
                INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES
                   ('PC-NHAN-SU-SANG','NV0902','PK001','%s','08:00','12:00','SANG'),
                   ('PC-NHAN-SU-CHIEU','NV0902','PK001','%s','13:00','17:00','CHIEU'),
                   ('PC-NHAN-SU-NGAY-MAI','NV0903','PK001','%s','08:00','12:00','SANG');
                """.formatted(ngay, ngay, ngay.plusDays(1)));
        NhanSuBUS bus = new NhanSuBUS(quanLy);
        List<ThongTinNhanSu> ds = bus.layThongTinNhanSu();
        can(ds.stream().filter(x -> x.nhanVien().getMaNV().equals("NV0902") && x.coCaHomNay()).count() == 1,
                "Nhân viên có hai ca hôm nay chỉ xuất hiện một lần");
        can(ds.stream().anyMatch(x -> x.nhanVien().getMaNV().equals("NV0903") && !x.coCaHomNay()),
                "Ca ngày mai không tính vào hôm nay");
        can(ds.stream().anyMatch(x -> x.nhanVien().getMaNV().equals("NV0904") && x.taiKhoanHoatDong() == null),
                "Phân biệt nhân viên chưa cấp tài khoản với tài khoản đã khóa");
        NhanVien daNghi = ds.stream().map(ThongTinNhanSu::nhanVien)
                .filter(n -> n.getMaNV().equals("NV0901")).findFirst().orElseThrow();
        bus.luu(daNghi, "");
        can(dem("SELECT COUNT(*) FROM dbo.TaiKhoan WHERE maNV='NV0901' AND trangThaiHoatDong=0") == 1,
                "Lưu lại hồ sơ đã nghỉ đồng bộ tài khoản cũ về trạng thái khóa");
        NhanVien sapNghi = ds.stream().map(ThongTinNhanSu::nhanVien)
                .filter(n -> n.getMaNV().equals("NV0905")).findFirst().orElseThrow();
        sapNghi.setTrangThaiLamViec(false);
        biChan(() -> new NhanSuBUS(leTan).luu(sapNghi, ""), "Chỉ quản lý được cập nhật trạng thái nhân viên");
        bus.luu(sapNghi, "");
        can(dem("SELECT COUNT(*) FROM dbo.TaiKhoan WHERE maNV='NV0905' AND trangThaiHoatDong=0") == 1,
                "Lưu nhân viên nghỉ việc tự khóa tài khoản");
        biChanNghiepVu(() -> new TaiKhoanBUS().dangNhap("NV0905", "Tam123!"), "đã bị khóa",
                "Tài khoản đã khóa không thể đăng nhập");
        biChan(() -> QuyenBUS.kiemTra(ketNoiDAO(), phien("NV0905", ChucVu.LE_TAN)),
                "Tài khoản đã khóa mất quyền của phiên đang mở");
    }

    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        try (Connection that = ConnectDB.layKetNoi()) {
            if (Arrays.asList(args).contains("--audit-phan-cong")) {
                try (Statement s = that.createStatement(); ResultSet r = s.executeQuery("""
                        SELECT pc.maPC, pc.maNV, pc.ngayLam, pc.caLam, pc.gioBatDau, pc.gioKetThuc, pc.maPhong
                        FROM dbo.PhanCong pc JOIN dbo.NhanVien nv ON nv.maNV=pc.maNV
                        WHERE nv.chucVu='NHAN_VIEN_QUAN_LY'
                        ORDER BY pc.ngayLam,pc.maPC
                        """)) {
                    int dem = 0;
                    while (r.next()) {
                        dem++;
                        System.out.printf("%s | %s | %s | %s | %s–%s | %s%n", r.getString(1), r.getString(2),
                                r.getDate(3), r.getString(4), r.getTime(5), r.getTime(6), r.getString(7));
                    }
                    System.out.println("Phân công cũ của Quản lý: " + dem);
                }
                return;
            }
            Map<String, List<String>> truoc = chupBangThat(that);
            KiemThuSQLPrompt0206 bai = new KiemThuSQLPrompt0206(that);
            bai.taoBangTam();
            String migration = Files.readString(Path.of("database/06_HUY_LICH_MEM.sql"), StandardCharsets.UTF_8)
                    .replaceAll("(?m)^GO\\s*$", "");
            bai.lenh(migration);
            can(true, "Migration 06 chạy trên bảng tạm");
            bai.lenh(migration);
            can(true, "Migration 06 chạy lại trên bảng tạm");
            bai.lenh("ALTER TABLE dbo.ChiTietPhieuKham DROP COLUMN tenDichVuKhiKham, donViKhiKham");
            migration = Files.readString(Path.of("database/19_CHOT_TEN_DICH_VU_KHI_KHAM.sql"), StandardCharsets.UTF_8)
                    .replaceAll("(?m)^GO\\s*$", "");
            bai.lenh(migration);
            bai.lenh(migration);
            can(GiaoDichDAO.coCot(bai.ketNoiDAO(), "ChiTietPhieuKham", "tenDichVuKhiKham")
                    && GiaoDichDAO.coCot(bai.ketNoiDAO(), "ChiTietPhieuKham", "donViKhiKham"),
                    "Migration 19 bổ sung cột cho schema cũ và chạy lại được");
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
                bai.kiemTraTrangThaiDichVu();
                bai.kiemTraLuot();
                for(int v=7;v<=11;v++) {
                    final String prefix=String.format("%02d_",v);
                    Path f;try(var paths=Files.list(Path.of("database"))){f=paths.filter(x->x.getFileName().toString().startsWith(prefix)).findFirst().orElseThrow();}
                    String sql=Files.readString(f,StandardCharsets.UTF_8).replaceAll("(?m)^GO\\s*$", "");
                    that.setAutoCommit(true);bai.lenh(sql);bai.lenh(sql);can(true,"Migration "+v+" chạy hai lần trên bảng tạm");
                }
                bai.lenh("SET NOCOUNT OFF; SET XACT_ABORT OFF;");
                bai.tichHop();
                bai.phanCongVaTiepNhan();
                bai.redesignLamSang();
                bai.tiepTucPhieuQuaNgay();
                bai.thoaThuanDieuTri();
                bai.baoGiaTheoRang();
                bai.giaNhomVaBuoi();
                bai.banNhapThieuGia();
                bai.kiemTraKhachDenTre();
                bai.nhanSuVaKhoaTaiKhoan();
            } finally {
                if(!that.getAutoCommit())that.rollback();
                that.setAutoCommit(true);
                DriverManager.deregisterDriver(tam);
                for (Driver d : cu) DriverManager.registerDriver(d);
            }
            can(truoc.equals(chupBangThat(that)), "Các bảng nghiệp vụ thật khớp hash trước/sau");
        }
    }
}
