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
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.entity.nhansu.PhongKham;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DonViDieuTri;
import iuh.se.nhom19.entity.phacdo.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.GoiDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.entity.phacdo.KhoanThuKeHoach;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;
import iuh.se.nhom19.entity.thanhtoan.HoaDon;
import iuh.se.nhom19.dao.nhansu.PhanCongDAO;
import iuh.se.nhom19.bus.baocao.BaoCaoBUS;
import iuh.se.nhom19.bus.danhmuc.DichVuBUS;
import iuh.se.nhom19.bus.hosobenhan.HoSoBenhNhanBUS;
import iuh.se.nhom19.bus.hosobenhan.SoDoRangBUS;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.nhansu.NhanSuBUS;
import iuh.se.nhom19.bus.nhansu.PhanCongBUS;
import iuh.se.nhom19.bus.phacdo.GoiDieuTriBUS;
import iuh.se.nhom19.bus.phacdo.KeHoachDieuTriBUS;
import iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS;
import iuh.se.nhom19.bus.taikhoan.TaiKhoanBUS;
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
public class KiemThuSQLPrompt0206 {
    private static final String TIEN_TO = "#DF01";
    private static final List<String> BANG = List.of("PhongKham", "NhanVien", "TaiKhoan", "PhanCong",
            "BenhNhan", "HoSoBenhAn", "LichHen", "DichVu", "LichHenDichVu", "PhieuKham",
            "ChiTietPhieuKham", "HoaDon", "ChiTietHoaDon", "ThanhToan", "BoDemTheoNgay", "TinhTrangRang", "ChiTietPhieuKhamRang", "KeHoachDieuTri", "DotDieuTri", "DeXuatTaiKham", "DeXuatTaiKhamDichVu", "KhoanThuKeHoach", "ChiTietHoaDonKeHoach",
            "DotDieuTriPhieuKham", "DotDieuTriDichVu", "GoiDieuTri", "GoiDieuTriDichVu", "KeHoachDichVuGoi",
            "GiaDichVuNhomRang","DotBaoGiaRang","BuoiDieuTri","BuoiDieuTriDichVu","DonViDieuTri",
            "BuoiDieuTriDonVi","BuoiDieuTriPhamVi","KetQuaDonViDieuTri","DieuChinhPhacDo","BuoiDieuTriTheoDoi");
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
        String doi = TEN_BANG.matcher(sql).replaceAll(TIEN_TO + "$1");
        // Sequence SQL Server không rollback cùng transaction. Trong fixture chỉ cấp mã từ bảng #.
        doi = doi.replace("NEXT VALUE FOR dbo.SeqNhanVien AS soMoi",
                "COALESCE(MAX(TRY_CONVERT(bigint,SUBSTRING(maNV,3,40))),0)+1 AS soMoi FROM "+TIEN_TO+"NhanVien");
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

    private static String chupSequenceNhanVien(Connection c)throws SQLException {
        try(var s=c.prepareStatement("""
                SELECT CONVERT(varchar(50),current_value) FROM sys.sequences
                WHERE object_id=OBJECT_ID('dbo.SeqNhanVien')
                """);var rs=s.executeQuery()){
            return rs.next()?rs.getString(1):null;
        }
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
        for (PhienDangNhap p : List.of(quanLy, leTan, nhaSi, yTa)) {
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

    private PhanCong caMau(LocalDate ngay, String maNV, String maPhong, String batDau, String ketThuc) {
        var ca = new PhanCong();
        var n = new NhanVien(); n.setMaNV(maNV); ca.setNhanVien(n);
        if (maPhong != null) {
            var p = new PhongKham(); p.setMaPhong(maPhong); ca.setPhong(p);
        }
        ca.setNgayLam(ngay); ca.setCaLam(CaLam.CHIEU);
        ca.setGioBatDau(LocalTime.parse(batDau)); ca.setGioKetThuc(LocalTime.parse(ketThuc));
        return ca;
    }

    private Clock dongHo(LocalDate ngay, LocalTime gio) {
        return Clock.fixed(ngay.atTime(gio).atZone(dongHo.getZone()).toInstant(), dongHo.getZone());
    }

    private void phanCongVaTiepNhan() throws Exception {
        LocalDate ngayCa = ngay.plusDays(2);
        LocalTime dauCaChieu = CaLam.CHIEU.getGioSomNhat();
        String gioDau = dauCaChieu.toString();
        ketNoi.setAutoCommit(true);
        lenh("INSERT dbo.PhongKham(maPhong,tenPhong) VALUES('PK02',N'Phòng tạm 02')");
        var bus = new PhanCongBUS(quanLy, dongHo);
        biChanNghiepVu(() -> bus.luu(caMau(ngayCa,"NV001","PK01",gioDau,"23:00")),
                "không thuộc đối tượng", "Chặn phân công Quản lý trong BUS");
        var ca = caMau(ngayCa,"NV003","PK01",gioDau,"22:30");
        String maPC = bus.luu(ca);
        var caLeTan = caMau(ngayCa,"NV002",null,gioDau,"23:00");
        bus.luu(caLeTan);
        var caYTa = caMau(ngayCa,"NV004","PK02",gioDau,"23:00");
        bus.luu(caYTa);
        can(bus.layDanhSach(ngayCa,ngayCa).size()==3 && bus.layDanhSach(ngayCa,ngayCa).stream()
                .anyMatch(x -> x.getMaPC().equals(caLeTan.getMaPC()) && x.getPhong()==null),
                "Tạo ca Nha sĩ, Y tá và Lễ tân không phòng");
        caYTa.setNhanVien(quanLy.getTaiKhoan().getNhanVien());
        biChanNghiepVu(() -> bus.luu(caYTa), "không thuộc đối tượng", "Chặn sửa phân công để gán cho Quản lý");
        ketNoi.setAutoCommit(true);
        lenh("INSERT dbo.NhanVien(maNV,hoTen,gioiTinh,ngaySinh,soDienThoai,chucVu) VALUES"
                + "('NV099',N'Nha sĩ kiểm thử thứ hai',N'Nam','19900101','0900000099','NHA_SI')");
        var caKhac = caMau(ngayCa,"NV099","PK02",gioDau,"23:00");
        bus.luu(caKhac);

        Clock lucDangCa = dongHo(ngayCa, dauCaChieu.plusMinutes(30));
        var dangCa = new PhanCongBUS(quanLy, lucDangCa);
        var leTanDangCa = new TiepNhanBUS(leTan, lucDangCa);
        caKhac.getPhong().setMaPhong("PK01");
        biChanNghiepVu(() -> dangCa.luu(caKhac), "chỉ được phân công 1 Nha sĩ", "Chặn đổi phòng ca đang diễn ra khi bị trùng");
        caKhac.setNhanVien(nhaSi.getTaiKhoan().getNhanVien());
        biChanNghiepVu(() -> dangCa.luu(caKhac), "đã có ca hoặc bị trùng giờ", "Chặn đổi thành nhân viên đã có ca trùng");
        var caTuongLai = caMau(ngayCa.plusDays(1),"NV099","PK02",gioDau,"23:00");
        String maTuongLai = bus.luu(caTuongLai);
        caTuongLai.setNhanVien(nhaSi.getTaiKhoan().getNhanVien());
        String maThayNhanVien = bus.luu(caTuongLai);
        can(!maTuongLai.equals(maThayNhanVien) && bus.layDanhSach(ngayCa.plusDays(1),ngayCa.plusDays(1))
                .getFirst().getNhanVien().getMaNV().equals("NV003"), "Ca chưa có nghiệp vụ cho phép đổi người và tải lại");
        ca.setNoiDungCongViec("Ghi chú mới");
        ca.setGioKetThuc(LocalTime.of(23,0));
        dangCa.luu(ca);
        can(new PhanCongBUS(nhaSi, lucDangCa).layDanhSach(ngayCa,ngayCa).getFirst().getNoiDungCongViec().equals("Ghi chú mới")
                && leTanDangCa.layCa(ngayCa).getFirst().getGioKetThuc().equals(LocalTime.of(23,0)),
                "Lịch cá nhân và giờ đặt lịch đọc ca vừa cập nhật");
        var h = lich("0900000071","22:15"); h.setNgayHen(ngayCa);
        h.getDichVuDuKien().add(new DichVuLichHen("DV002", "Lấy cao răng",30));
        leTanDangCa.luuLich(h, maPC);
        LichHen daLuu = leTanDangCa.layLich(ngayCa,ngayCa).getFirst();
        can(daLuu.getPhanCong().getCaLam()==CaLam.CHIEU && daLuu.getDichVuDuKien().size()==2
                && daLuu.getGioKetThuc().equals(LocalTime.of(23,0)), "Lưu nhiều dịch vụ, giờ hẹn kết thúc đúng biên ca chiều");
        h.setHoTen("Đổi người");
        biChanNghiepVu(() -> leTanDangCa.luuLich(h, maPC), "Không đổi bệnh nhân", "BUS khóa đổi người trên lịch đã lưu");
        ca.setGioKetThuc(LocalTime.of(22,45));
        biChanNghiepVu(() -> dangCa.luu(ca), "bao trọn lịch hẹn", "Chặn rút ca làm lệch lịch hẹn");
        ca.setGioKetThuc(LocalTime.of(23,0));
        ca.getPhong().setMaPhong("PK02");
        biChanNghiepVu(() -> dangCa.luu(ca), "Giữ nguyên nhân viên, phòng", "Giữ phòng của lịch đã đặt");
        ca.getPhong().setMaPhong("PK01");
        ca.setGioBatDau(dauCaChieu.plusMinutes(15));
        biChanNghiepVu(() -> dangCa.luu(ca), "giữ nguyên ngày, ca và giờ bắt đầu", "Giữ giờ bắt đầu ca đang diễn ra");
        ca.setGioBatDau(dauCaChieu);
        biChanNghiepVu(() -> dangCa.huy(maPC), "đã có lịch hẹn", "Chặn hủy phân công đã có lịch");
        biChanNghiepVu(() -> new PhanCongBUS(quanLy, dongHo(ngayCa, LocalTime.of(23,0))).luu(ca),
                "đã kết thúc", "Chặn sửa ca hoàn tất");
        ca.setNoiDungCongViec("Ca có lịch vẫn sửa được ghi chú");
        dangCa.luu(ca);
        can(dangCa.layDanhSach(ngayCa,ngayCa).stream().anyMatch(x->x.getMaPC().equals(maPC)
                && x.getNoiDungCongViec().equals(ca.getNoiDungCongViec())), "Cập nhật an toàn ghi chú khi đã có lịch");
        leTanDangCa.huyLich(h.getMaLH());
        biChanNghiepVu(() -> bus.huy(maPC), "đã có lịch hẹn", "Giữ tham chiếu lịch đã hủy");
        ca.setGioKetThuc(LocalTime.of(22,45)); dangCa.luu(ca);
        can(leTanDangCa.layCa(ngayCa).getFirst().getGioKetThuc().equals(LocalTime.of(22,45)),
                "Lịch đã hủy không giữ chỗ khi rút ngắn ca");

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
        ca.setGioKetThuc(LocalTime.of(22,30));
        biChanNghiepVu(() -> dangCa.luu(ca), "Nha sĩ đang khám", "Chặn rút ca có lượt đang khám");
        ca.setGioKetThuc(LocalTime.of(23,0)); dangCa.luu(ca);
        can(leTanDangCa.layCa(ngayCa).getFirst().getGioKetThuc().equals(LocalTime.of(23,0)),
                "Gia hạn ca đang khám nếu không xung đột");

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
                + "('PC-TAM-12','NV021','PK01','"+d+"','13:30','23:00','CHIEU')");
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
                &&du.cacDot().stream().anyMatch(x->x.maDot().equals(dot2)&&x.trangThai().equals("Chưa đủ điều kiện thu")),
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
                + "('PC-TAM-KHAM-CU','NV021','PK01','"+ngayCu+"','17:30','20:30','CHIEU'),"
                + "('PC-TAM-KHAM-MOI','NV021','PK02','"+ngayMoi+"','17:30','20:30','CHIEU'),"
                + "('PC-TAM-NHA-SI-KHAC','NV003','PK01','"+ngayMoi+"','16:00','20:30','CHIEU')");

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
                && daChot.getMaPC().equals("PC-TAM-KHAM-CU") && daChot.getPhong().getMaPhong().equals("PK01")
                && daChot.getDanhSachDichVu().getFirst().isDaThucHien(),
                "Chốt phiếu trong ca mới giữ ngày khám, phòng và phân công gốc");
        can(khamMoi.batDauKham(maMoi).getTrangThaiKham()==TrangThaiKham.DANG_KHAM && !khamMoi.coTheSuaTienSu(maCu),
                "Hoàn tất phiếu cũ mở lượt mới và giữ phiếu cũ chỉ đọc");
        var nhapMoi = new KhamBenhBUS.BanNhap(0,"","","");
        khamMoi.chotLuot(maMoi,nhapMoi,false,khamMoi.xemTruoc(maMoi,nhapMoi,false));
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
                + "('"+ca+"','NV021','PK01','"+d+"','13:30','23:00','CHIEU')");
        var ns=phien("NV021",ChucVu.NHA_SI);
        var clock=dongHo(d,LocalTime.of(16,0));
        var kham=new KhamBenhBUS(ns,clock);
        var nhan=new TiepNhanBUS(leTan,clock);
        var keHoach=new KeHoachDieuTriBUS(ns,clock);
        var tuVan=new TaiChinhKeHoachBUS(leTan);
        var quanLyGoi=new GoiDieuTriBUS(quanLy);
        var thu=new ThuNganBUS(leTan);
        BigDecimal gia=new BigDecimal("24000000"), motDot=new BigDecimal("6000000");
        var goiMoi=new GoiDieuTri(null,"Điều trị bốn đợt",gia,"",true,List.of("DV012"));
        biChan(()->new GoiDieuTriBUS(leTan).luu(goiMoi),"13 chỉ Quản lý cấu hình giá gói");
        String maGoi=quanLyGoi.luu(goiMoi);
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
        quanLyGoi.luu(new GoiDieuTri(maGoi,goiMoi.ten(),new BigDecimal("26000000"),"",true,List.of("DV002")));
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
        String maChuaGia=quanLyGoi.luu(new GoiDieuTri(null,"Gói cần duyệt",null,"",true,List.of("DV012")));
        String p3=nhan.tiepNhan(null,ca,benhNhan(so),"Tư vấn gói cần duyệt").getMaPhieuKham();
        kham.batDauKham(p3);
        k.setMaGoiDieuTri(maChuaGia);
        var choDuyet=keHoach.luuPhacDo(p3,k,true);
        Map<String,BigDecimal> giaChoDuyet=new LinkedHashMap<>();
        for (var x:choDuyet.getCacDot()) giaChoDuyet.put(x.getMaDot(),motDot);
        String maChoDuyet=choDuyet.getMaKHDT();
        biChanNghiepVu(()->tuVan.luuTuVan(maChoDuyet,choDuyet.getCapNhat(),null,true,"",giaChoDuyet,true),
                "Quản lý duyệt giá","13 không xác nhận gói chưa được Quản lý duyệt");
        quanLyGoi.luu(new GoiDieuTri(maChuaGia,"Gói cần duyệt",gia,"",true,List.of("DV012")));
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
                +"('"+ca+"','NV023','PK01','"+d+"','13:30','23:00','CHIEU')");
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
        var x=keHoach.lay(p).stream().filter(k->ma.equals(k.getMaKHDT())).findFirst().orElseThrow();
        can(x.getChiPhiDuKien().compareTo(baTrieu)==0&&x.getMaGoiDieuTri()==null&&x.getCacDot().size()==1,
                "14 ba răng dùng đơn giá chốt ba triệu khi danh mục đổi, không cần gói");
        biChan(()->keHoach.xacNhanDaLuu(p,ma,daGui.getCapNhat()),"14 không xác nhận báo giá hai lần");
        can("NV023".equals(x.getMaNVChotGia())&&x.getLucChotGia()!=null,"14 lưu nha sĩ xác nhận và thời điểm");
        var daXacNhan=x;
        lenh("UPDATE dbo.DichVu SET donGia=1000000 WHERE maDV='DV023'");
        daXacNhan.setCacDot(List.of(baoGiaTuy(16,46)));
        biChanNghiepVu(()->keHoach.luuBaoGia(p,daXacNhan,true,true),"đã được đưa","14 chặn báo giá thêm răng đã tính");
        daXacNhan.setCacDot(List.of(baoGiaTuy(46,47)));
        var coBoSung=keHoach.luuBaoGia(p,daXacNhan,false,true);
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
        String p3=nhan.tiepNhan(null,ca,benhNhan(so),"Phạm vi bổ sung").getMaPhieuKham();
        kham.batDauKham(p3);keHoach.xacNhanDaLuu(p3,ma,hoSo.phacDo().getCapNhat());
        var soDu=thu.chiTietThu(p2).goi().tong();
        can(soDu.daThu().compareTo(baTrieu)==0&&soDu.conLai().compareTo(haiTrieu)==0
                &&thu.layHoaDon(hd.getMaHD()).tinhTongTien().compareTo(new BigDecimal("3250000"))==0,
                "14 xác nhận phát sinh giữ lịch sử hóa đơn và số dư đúng");
        kham.chotLuot(p3,kt,false,kham.xemTruoc(p3,kt,false));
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
                +"('"+ca+"','NV023','PK01','"+d+"','13:30','23:00','CHIEU'),"
                +"('"+caSau+"','NV023','PK01','"+d.plusDays(1)+"','13:30','23:00','CHIEU'),"
                +"('"+caDatLai+"','NV023','PK01','"+d.plusDays(3)+"','13:30','23:00','CHIEU')");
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
        var banDau=kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(null,"DV023",2,"",
                Set.of(11,12),null,false,List.of())).getFirst();
        can(banDau.tinhThanhTien().compareTo(new BigDecimal("1800000"))==0,"Hai răng cửa ban đầu có giá 1,8 triệu");
        var dong=kham.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(banDau.getMaCTPK(),"DV023",2,"",
                Set.of(11,16),null,false,List.of()));
        can(dong.stream().anyMatch(x->banDau.getMaCTPK().equals(x.getMaCTPK())&&x.getRang().equals(Set.of(11))),
                "Sửa qua nhóm răng giữ mã dòng răng cửa và chỉ thêm dòng nhóm giá mới");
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
                new BuoiDieuTri("Hoàn tất điều trị tủy","",List.of("DV023"),90,d.plusDays(1),null,"",false)));
        q.setCacDot(List.of(dot));
        long soPhacDo=dem("SELECT COUNT(*) FROM dbo.KeHoachDieuTri");
        long soDot=dem("SELECT COUNT(*) FROM dbo.DotDieuTri");
        long soBuoi=dem("SELECT COUNT(*) FROM dbo.BuoiDieuTri");
        ketNoi.setAutoCommit(true);
        lenh("ALTER TABLE dbo.BuoiDieuTri ADD CONSTRAINT CK_Test_Buoi_Rollback CHECK(thuTu=1)");
        try {
            biChan(()->keHoach.luuBaoGia(p1,q,false,false),"15 SQL lỗi khi lưu buổi thứ hai");
            can(dem("SELECT COUNT(*) FROM dbo.KeHoachDieuTri")==soPhacDo
                    &&dem("SELECT COUNT(*) FROM dbo.DotDieuTri")==soDot
                    &&dem("SELECT COUNT(*) FROM dbo.BuoiDieuTri")==soBuoi,"15 rollback phác đồ, đợt và buổi khi lưu dở");
        } finally {
            ketNoi.setAutoCommit(true);
            lenh("ALTER TABLE dbo.BuoiDieuTri DROP CONSTRAINT CK_Test_Buoi_Rollback");
        }
        biChanNghiepVu(()->keHoach.luuBaoGia(p1,q,true,false),"duyệt giá ngoại lệ","15 Nha sĩ không tự xác nhận giá ngoại lệ");
        var gui=keHoach.luuBaoGia(p1,q,false,false);
        String ma=gui.getMaKHDT(),mDot=gui.getCacDot().getFirst().getMaDot();
        var leTanDX=new DeXuatTaiKhamBUS(leTan);
        can(leTanDX.danhSach().stream().noneMatch(x->mDot.equals(x.maDotDieuTri())),"Lưu nháp không chuyển buổi cho lễ tân");
        can(gui.isChoDuyetNgoaiLe()&&duyet.choDuyetGia().stream().anyMatch(r->ma.equals(r.maKHDT())),
                "15 giá ngoại lệ sang hàng chờ Quản lý");
        biChanNghiepVu(()->keHoach.xacNhanDaLuu(p1,ma,gui.getCapNhat()),"phê duyệt","15 Nha sĩ chưa thể xác nhận giá ngoại lệ");
        biChan(()->tuVan.duyetNgoaiLe(ma,gui.getCapNhat()),"15 Lễ tân không có quyền duyệt ngoại lệ");
        duyet.duyetNgoaiLe(ma,gui.getCapNhat());
        var daDuyet=keHoach.lay(p1).stream().filter(k->ma.equals(k.getMaKHDT())).findFirst().orElseThrow();
        biChan(()->tuVan.luuTuVan(ma,daDuyet.getCapNhat(),haiTrieu,true,"",Map.of(mDot,haiTrieu),true),
                "15 Lễ tân bị từ chối ghi xác nhận trong BUS");
        keHoach.xacNhanDaLuu(p1,ma,daDuyet.getCapNhat());
        var dot1=keHoach.lay(p1).stream().filter(k->ma.equals(k.getMaKHDT())).findFirst().orElseThrow().getCacDot().getFirst();
        var buoi2=dot1.getCacBuoi().getLast();
        var tuDong=leTanDX.danhSach().stream().filter(x->buoi2.maBuoi().equals(x.maBuoi())).findFirst().orElseThrow();
        can(leTanDX.danhSach().stream().filter(x->mDot.equals(x.maDotDieuTri())).count()==1
                &&"Theo phác đồ".equals(tuDong.tenNguon())&&tuDong.tuNgay().equals(d.plusDays(1)),
                "Xác nhận tự chuyển một buổi tương lai, bỏ qua buổi của phiếu đang khám");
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
        biChanNghiepVu(()->deXuatBUS.tao(p1,new DeXuatTaiKham(null,null,null,null,mDot,ngayGoiY,null,90,
                "Hoàn tất điều trị",null,null,null,null,lichDV,null,null,buoi2.maBuoi(),null,null,null,false)),
                "Đã có đề xuất","Chặn tạo thủ công trùng yêu cầu đã chuyển tự động");
        keHoach.luuNgayDuKien(p1,ma,buoi2.maBuoi(),ngayGoiY);
        var dx=leTanDX.danhSach().stream().filter(x->tuDong.maDX().equals(x.maDX())).findFirst().orElseThrow();
        can(leTanDX.danhSach().stream().anyMatch(x->dx.maDX().equals(x.maDX())&&buoi2.ten().equals(x.tenBuoi())
                        &&ngayGoiY.equals(x.tuNgay())&&x.denNgay()==null),
                "Sửa ngày trước khi đặt cập nhật cùng mã yêu cầu");
        var h1=lich(so,"16:30");h1.setNgayHen(d.plusDays(1));h1.setMaDX(dx.maDX());h1.setDichVuDuKien(lichDV);
        String lichCu=nhan.luuLich(h1,caSau);
        can(nhan.layLich(d.plusDays(1),d.plusDays(1)).stream().anyMatch(x->lichCu.equals(x.getMaLH())
                        &&x.getNgayHen().isBefore(ngayGoiY)&&x.getGioKetThuc().equals(LocalTime.of(18,0))),
                "Đề xuất một ngày cho phép đặt trước ngày gợi ý và giữ 90 phút");
        var h2=lich(so,"17:00");h2.setNgayHen(d.plusDays(1));h2.setMaDX(dx.maDX());h2.setDichVuDuKien(lichDV);
        biChan(()->nhan.luuLich(h2,caSau),"15 không thể đặt cùng buổi hai lần");
        keHoach.luuNgayDuKien(p1,ma,buoi2.maBuoi(),d.plusDays(3));
        can(leTanDX.danhSach().stream().anyMatch(x->dx.maDX().equals(x.maDX())&&x.yeuCauDoiLich()
                &&lichCu.equals(x.maLichHieuLuc()))&&nhan.layLich(d.plusDays(1),d.plusDays(1)).stream()
                .anyMatch(x->lichCu.equals(x.getMaLH())&&x.getTrangThai().conChoTiepNhan()),
                "Yêu cầu đổi lịch giữ nguyên lịch chính thức trước khi lễ tân xác nhận");
        h2.setGioBatDau(LocalTime.of(22,45));
        biChan(()->nhan.luuLich(h2,caSau),"Đổi lịch thất bại không hủy lịch cũ");
        can(nhan.layLich(d.plusDays(1),d.plusDays(1)).stream().anyMatch(x->lichCu.equals(x.getMaLH())
                &&x.getTrangThai().conChoTiepNhan()),"Rollback giữ lịch cũ sau giờ thay thế không hợp lệ");
        h2.setGioBatDau(LocalTime.of(17,0));
        h2.setNgayHen(d.plusDays(3));
        String lichThay=nhan.luuLich(h2,caDatLai);
        can(dem("SELECT COUNT(*) FROM dbo.LichHen WHERE maLH='"+lichCu+"' AND trangThai='DA_HUY'")==1
                &&leTanDX.danhSach().stream().anyMatch(x->x.maDX().equals(dx.maDX())&&"DA_DAT_LICH".equals(x.trangThai())
                &&lichThay.equals(x.maLichHieuLuc())),"Đổi lịch tạo lịch mới, giữ lịch cũ ở trạng thái đã hủy");
        nhan.huyLich(lichThay);
        can(leTanDX.danhSach().stream().anyMatch(x->dx.maDX().equals(x.maDX())&&x.datLai()&&!x.yeuCauDoiLich()),
                "Hủy lịch đưa yêu cầu về Cần đặt lại lịch");
        h2.setMaLH(null);
        String hen=nhan.luuLich(h2,caDatLai);
        can(nhan.layLich(d.plusDays(3),d.plusDays(3)).stream().anyMatch(x->hen.equals(x.getMaLH())
                        &&x.getNgayHen().isAfter(ngayGoiY)),
                "Đề xuất một ngày cho phép đặt lại sau ngày gợi ý");
        can(!hen.equals(lichCu)&&dem("SELECT COUNT(*) FROM dbo.LichHen WHERE maBuoiDieuTri='"+buoi2.maBuoi()+"'")==3,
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

        var keHoachSau=new KeHoachDieuTriBUS(ns,clockSau);
        var nhanSau=new TiepNhanBUS(leTan,clockSau);
        LocalDate homNay=d.plusDays(3);
        String soChuyen="0900000093";
        String p3=nhanSau.tiepNhan(null,caDatLai,benhNhan(soChuyen),"Điều trị hai răng cửa").getMaPhieuKham();
        khamSau.batDauKham(p3);
        var trangThai=new TinhTrangRang(11,null,"Sâu răng","Ghi nhận","Đau khi khám");
        var haiRang=khamSau.luuDichVuThucTe(p3,new KhamBenhBUS.DichVuThucTe(null,"DV023",2,"Theo dõi răng cửa",
                Set.of(11,12),null,false,List.of(trangThai))).getFirst();
        var tuKham=new KeHoachDieuTriBUS.TuLuotKham(haiRang.getMaCTPK(),false,List.of());
        var mot=dotTuRang(11,chinTram,homNay,false);
        var hai=dotTuRang(12,chinTram,homNay.plusDays(1),false);
        var chia=new KeHoachDieuTri();chia.setCacDot(List.of(mot,hai));
        var sai=new KeHoachDieuTri();sai.setCacDot(List.of(mot));
        biChanNghiepVu(()->keHoachSau.luuBaoGia(p3,sai,false,false,tuKham),"Giữ đủ phạm vi","Chuyển thất bại giữ nguyên dịch vụ gốc");
        can(!khamSau.layPhieu(p3).getDanhSachDichVu().getFirst().dangChoPhacDo(),"Giao dịch lỗi chưa đổi nguồn tính phí");
        dv.setGiaNhom(Map.of(NhomRang.CUA,new BigDecimal("950000"),NhomRang.HAM_LON,haiTrieu));catalog.luu(dv);
        var nhapChuyen=keHoachSau.luuBaoGia(p3,chia,false,false,tuKham);
        can(nhapChuyen.getChiPhiDuKien().compareTo(new BigDecimal("1800000"))==0
                &&nhapChuyen.getCacDot().stream().allMatch(x->x.getChiPhiDuKien().compareTo(chinTram)==0),
                "Chia răng 11 và 12 thành hai đợt giữ giá đã ghi, mỗi đợt 900.000 đ");
        can(khamSau.xemTruoc(p3,kt,false).phiRieng().signum()==0
                &&khamSau.xemTruoc(p3,kt,false).dichVu().isEmpty()
                &&khamSau.xemTruoc(p3,kt,false).chanDoan().contains("Răng 11: Sâu răng"),
                "Mới chỉ định: giữ ghi nhận răng, không ghi đã làm và không tính phí khám lẻ");
        biChanNghiepVu(()->khamSau.luuDichVuThucTe(p3,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(12),
                null,false,List.of())),"đã có trong phác đồ","Không thêm lại cùng phạm vi ở khám lẻ khi có bản nháp");
        keHoachSau.doiTrangThaiV4(p3,nhapChuyen.getMaKHDT(),TrangThaiKeHoach.DA_HUY);
        can(khamSau.layPhieu(p3).getDanhSachDichVu().stream().anyMatch(x->haiRang.getMaCTPK().equals(x.getMaCTPK())
                &&x.getMaKHDTBaoGom()==null&&x.getRang().equals(Set.of(11,12))),"Hủy phác đồ nháp trả lại đúng dòng khám lẻ");
        dv.setGiaNhom(Map.of(NhomRang.CUA,chinTram,NhomRang.HAM_LON,haiTrieu));catalog.luu(dv);
        var p3Chuyen=keHoachSau.luuBaoGia(p3,chia,true,false,tuKham);
        can(p3Chuyen.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&"NV023".equals(p3Chuyen.getMaNVChotGia()),
                "Hai đợt được Nha sĩ xác nhận trong cùng giao dịch");
        khamSau.chotLuot(p3,kt,false,khamSau.xemTruoc(p3,kt,false));
        can(khamSau.layPhieu(p3).getDanhSachDichVu().stream().noneMatch(ChiTietPhieuKham::isDaThucHien),
                "Hoàn tất lượt chỉ định không chuyển dịch vụ phác đồ thành đã làm");
        var phu=new KeHoachDieuTriBUS.TuLuotKham(haiRang.getMaCTPK(),true,List.of());
        biChanNghiepVu(()->keHoachSau.luuBaoGia(p2,chia,false,false,phu),"Chỉ được sửa phiếu đang khám",
                "Từ chối chuyển dịch vụ của phiếu đã thanh toán");

        var p4=nhanSau.tiepNhan(null,caDatLai,benhNhan(soChuyen),"Buổi đầu phác đồ đã xác nhận").getMaPhieuKham();
        khamSau.batDauKham(p4);
        var dotDau=p3Chuyen.getCacDot().getFirst();
        var buoiDau=dotDau.getCacBuoi().getFirst();
        biChanNghiepVu(()->khamSau.luuDichVuThucTe(p4,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(12),
                null,true,List.of()),dotDau.getMaDot(),buoiDau.maBuoi()),"ngoài phạm vi","Sai răng không lưu dịch vụ đang gắn buổi");
        can(khamSau.dotCuaLuot(p4)==null,"Lỗi lưu dịch vụ rollback cả liên kết buổi");
        khamSau.luuDichVuThucTe(p4,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(11),null,true,List.of()),
                dotDau.getMaDot(),buoiDau.maBuoi());
        var xem=khamSau.xemTruoc(p4,kt,true);
        can(xem.phiRieng().signum()==0&&xem.khoanDot().compareTo(chinTram)==0,"Chốt đợt 1 chỉ đến hạn 900.000 đ");
        khamSau.chotLuot(p4,kt,true,xem);
        var hdDot=thu.lapHoaDon(p4);
        can(hdDot.tinhTongTien().compareTo(chinTram)==0,"Hóa đơn chỉ gồm đợt 1, không gồm đợt tương lai");
        thu.thanhToan(hdDot.getMaHD(),PhuongThucThanhToan.TIEN_MAT,chinTram);
        var thanhToanMotPhan=thu.chiTietThu(p4).goi();
        can(thanhToanMotPhan.tong().conLai().compareTo(chinTram)==0&&thanhToanMotPhan.tong().phanTramDaThu()==50
                &&"Đã thanh toán một phần".equals(thanhToanMotPhan.trangThaiThanhToan())&&thanhToanMotPhan.denHan().signum()==0,
                "Sau thanh toán đợt 1, tiến độ 50%, số dư 900.000 đ và đợt 2 chưa đủ điều kiện thu");

        var p5=nhanSau.tiepNhan(null,caDatLai,benhNhan("0900000094"),"Đã bắt đầu điều trị").getMaPhieuKham();
        khamSau.batDauKham(p5);
        var ctDaLam=khamSau.luuDichVuThucTe(p5,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"Đã mở tủy",Set.of(11),
                null,false,List.of(trangThai))).getFirst();
        var tuKhamDaLam=new KeHoachDieuTriBUS.TuLuotKham(ctDaLam.getMaCTPK(),true,List.of());
        var dotLam=dotTuRang(11,chinTram,homNay,true);
        dotLam.setCacBuoi(List.of(dotLam.getCacBuoi().getFirst(),new BuoiDieuTri("Tiếp tục","",List.of("DV023"),
                90,homNay.plusDays(1),null,"",false)));
        dotLam.setSoBuoiDuKien(2);
        var tiep=new KeHoachDieuTri();tiep.setBatDau(homNay);tiep.setCacDot(List.of(dotLam));
        var cho=keHoachSau.luuBaoGia(p5,tiep,false,false,tuKhamDaLam);
        biChanNghiepVu(()->khamSau.xemTruoc(p5,kt,false),"đã làm đang chờ","Giữ phần đã làm cho đến khi xác nhận chi phí");
        var v5=khamSau.luuNhap(p5,kt);
        can(v5==1,"Vẫn lưu nháp lâm sàng khi chờ xác nhận chi phí");
        var nhap5=new KhamBenhBUS.BanNhap(v5,"","","");
        String maDot5=cho.getCacDot().getFirst().getMaDot();
        lenh("UPDATE dbo.KeHoachDieuTri SET trangThai='CHO_XAC_NHAN_CHI_PHI' WHERE maKHDT='"+cho.getMaKHDT()+"'");
        var phacDoCu=keHoachSau.lay(p5).stream().filter(x->cho.getMaKHDT().equals(x.getMaKHDT())).findFirst().orElseThrow();
        can(phacDoCu.getLucChotGia()==null && phacDoCu.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI,
                "Phác đồ cũ giữ trạng thái chưa xác nhận khi mở");
        keHoachSau.xacNhanDaLuu(p5,phacDoCu.getMaKHDT(),phacDoCu.getCapNhat());
        can(khamSau.layPhieu(p5).getDanhSachDichVu().stream().anyMatch(x->ctDaLam.getMaCTPK().equals(x.getMaCTPK())
                &&maDot5.equals(x.getMaDotBaoGom())&&x.isDaThucHien()&&"Đã mở tủy".equals(x.getGhiChu())),
                "Xác nhận chi phí gắn đúng dòng đã làm, giữ mã và ghi chú");
        var xemBuoiDau=khamSau.xemTruoc(p5,nhap5,false);
        can(xemBuoiDau.khoanDot()==null&&xemBuoiDau.phiRieng().signum()==0,"Buổi đầu chưa hoàn thành đợt không thu báo giá");
        khamSau.chotLuot(p5,nhap5,false,xemBuoiDau);

        lenh("UPDATE dbo.DichVu SET donGia=150000,tenDV=N'Khám răng' WHERE maDV='DV001'");
        var p6=nhanSau.tiepNhan(null,caDatLai,benhNhan("0900000095"),"Khám và lập phác đồ").getMaPhieuKham();
        khamSau.batDauKham(p6);
        khamSau.luuDichVuThucTe(p6,new KhamBenhBUS.DichVuThucTe(null,"DV001",1,"",Set.of(),null,false,List.of()));
        var giaHaiRang=new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",chinTram,2,DichVu.PhamVi.RANG,
                Set.of(11,12),null,Map.of(11,chinTram,12,chinTram),null,null);
        var duKien=dotTuRang(11,chinTram,homNay,false);
        duKien.setBaoGia(List.of(giaHaiRang));duKien.setSoBuoiDuKien(2);
        duKien.setCacBuoi(List.of(duKien.getCacBuoi().getFirst(),new BuoiDieuTri("Buổi 2","",List.of("DV023"),
                90,homNay.plusDays(1),null,"",false)));
        var taoTuForm=new KeHoachDieuTri();taoTuForm.setCacDot(List.of(duKien));
        var nguonForm=new KeHoachDieuTriBUS.TuLuotKham(null,false,List.of(trangThai));
        var daGuiTuForm=keHoachSau.luuBaoGia(p6,taoTuForm,true,false,nguonForm);
        can(daGuiTuForm.getChiPhiDuKien().compareTo(new BigDecimal("1800000"))==0
                &&daGuiTuForm.getLucChotGia()!=null&&"NV023".equals(daGuiTuForm.getMaNVChotGia()),
                "Phác đồ hai buổi từ form dịch vụ được nha sĩ xác nhận đúng 1.800.000 đ");
        var tomTat6=khamSau.xemTruoc(p6,kt,false);
        can(tomTat6.phiRieng().compareTo(new BigDecimal("150000"))==0&&tomTat6.khoanDot()==null
                &&tomTat6.dichVu().size()==1&&tomTat6.chanDoan().contains("Răng 11: Sâu răng"),
                "Dự kiến phác đồ 1.800.000 đ và chỉ thu lượt khám 150.000 đ");
        biChanNghiepVu(()->keHoachSau.luuBaoGia(p6,taoTuForm,true,false,nguonForm),"phác đồ khác",
                "Chặn tạo phác đồ trùng răng và dịch vụ chưa hoàn thành");
        khamSau.chotLuot(p6,kt,false,tomTat6);
        can(thu.lapHoaDon(p6).tinhTongTien().compareTo(new BigDecimal("150000"))==0,"Thu ngân lập hóa đơn 150.000 đ");
    }

    private void theoDoiVaXacNhanTrucTiep() throws Exception {
        ketNoi.setAutoCommit(true);
        String sql=Files.readString(Path.of("database/17_DICH_VU_THEO_DOI_TRONG_PHAC_DO.sql"),StandardCharsets.UTF_8)
                .replaceAll("(?m)^GO\\s*$", "");
        lenh(sql);lenh(sql);lenh("SET NOCOUNT OFF; SET XACT_ABORT OFF;");
        var ca="PC-V7-DOT";
        var ngayKham=ngay.plusDays(30);
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES('"+ca+"','NV023','PK01','"+ngayKham+"','13:30','23:00','CHIEU')");
        var dongHo=dongHo(ngayKham,LocalTime.of(16,0));
        var ns=phien("NV023",ChucVu.NHA_SI);
        var phieuBUS=new KhamBenhBUS(ns,dongHo);
        var thu=new ThuNganBUS(leTan);
        var kh=new KeHoachDieuTriBUS(ns,dongHo);
        var nhan=new TiepNhanBUS(leTan,dongHo);
        String so="0900000096";
        var p=nhan.tiepNhan(null,ca,benhNhan(so),"Điều trị và theo dõi").getMaPhieuKham();
        phieuBUS.batDauKham(p);
        var catalog=new DichVuBUS(quanLy);
        var theoDoi=new DichVu(null,"Theo dõi sau điều trị","Lần",BigDecimal.ZERO,15,"",true);
        theoDoi.setTheoDoiTrongPhacDo(true);
        biChan(()->new DichVuBUS(ns).luu(theoDoi),"Nha sĩ không được cấu hình dịch vụ theo dõi miễn phí");
        String maDV=catalog.luu(theoDoi);
        var rTheoDoi=new DongBaoGiaDieuTri(maDV,"Theo dõi sau điều trị","Lần",BigDecimal.ZERO,1,DichVu.PhamVi.KHONG,Set.of(),null);
        var dotTheoDoi=new DotDieuTri();dotTheoDoi.setTen("Theo dõi");dotTheoDoi.setSoBuoiDuKien(1);
        dotTheoDoi.setBaoGia(List.of(rTheoDoi));
        dotTheoDoi.setCacBuoi(List.of(new BuoiDieuTri("Kiểm tra","",List.of(maDV),15,null,null,"",false)));
        var gia=new BigDecimal("900000");
        var k=new KeHoachDieuTri();k.setBatDau(ngayKham);
        var d1=dotTuRang(11,gia,ngayKham,true);var d2=dotTuRang(12,gia,ngayKham,false);
        d1.setSoBuoiDuKien(2);d1.setCacBuoi(List.of(d1.getCacBuoi().getFirst(),new BuoiDieuTri("Kết thúc tủy","",List.of("DV023"),45,null,null,"",false)));
        d2.setSoBuoiDuKien(2);d2.setCacBuoi(List.of(d2.getCacBuoi().getFirst(),new BuoiDieuTri("Kết thúc tủy","",List.of("DV023"),45,null,null,"",false)));
        k.setCacDot(List.of(d1,d2,dotTheoDoi));
        long hoaDonTruoc=dem("SELECT COUNT(*) FROM dbo.HoaDon");
        var chot=kh.luuBaoGia(p,k,true,false);
        var buoi1=chot.getCacDot().getFirst().getCacBuoi().getFirst();
        var buoi2=chot.getCacDot().getFirst().getCacBuoi().getLast();
        can(chot.getChiPhiDuKien().compareTo(new BigDecimal("1800000"))==0&&p.equals(buoi1.maPhieuKham())
                &&"NV023".equals(chot.getMaNVChotGia())&&chot.getCacDot().get(1).getCacBuoi().size()==2
                &&phieuBUS.layPhieu(p).getDanhSachDichVu().isEmpty()&&dem("SELECT COUNT(*) FROM dbo.HoaDon")==hoaDonTruoc,
                "Xác nhận trực tiếp hai đợt có hai buổi, gắn đúng buổi 1, chưa có dịch vụ thực hiện hay hóa đơn");
        var kt=new KhamBenhBUS.BanNhap(0,"","","");
        biChanNghiepVu(()->phieuBUS.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(null,maDV,1,"",Set.of(),null,false,List.of())),
                "chỉ dùng trong phác đồ","Chặn áp dụng chính sách theo dõi 0 đ cho khám ngoài phác đồ");
        phieuBUS.luuDichVuThucTe(p,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(11),null,true,List.of()));
        phieuBUS.chotLuot(p,kt,false,phieuBUS.xemTruoc(p,kt,false));
        can(khaThu(thu,p)==null,"Buổi 1/2 chưa có khoản phải thu");
        var p2=nhan.tiepNhan(null,ca,benhNhan(so),"Buổi hai").getMaPhieuKham();phieuBUS.batDauKham(p2);
        phieuBUS.ganDot(p2,buoi2.maDot(),buoi2.maBuoi());
        phieuBUS.luuDichVuThucTe(p2,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(11),null,true,List.of()));
        phieuBUS.luuDichVuThucTe(p2,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",Set.of(),null,false,List.of()));
        phieuBUS.chotLuot(p2,kt,true,phieuBUS.xemTruoc(p2,kt,true));
        var hd=thu.lapHoaDon(p2);
        can(hd.tinhTongTien().compareTo(new BigDecimal("1150000"))==0,"Đợt 1 và dịch vụ ngoài phác đồ thu đúng 1.150.000 đ");
        var theoDoiBuoi=chot.getCacDot().getLast().getCacBuoi().getFirst();
        var p3a=nhan.tiepNhan(null,ca,benhNhan(so),"Buổi đầu đợt 2").getMaPhieuKham();phieuBUS.batDauKham(p3a);
        biChanNghiepVu(()->phieuBUS.ganDot(p3a,theoDoiBuoi.maDot(),theoDoiBuoi.maBuoi()),"các đợt trước",
                "Chặn bắt đầu đợt theo dõi khi đợt điều trị trước chưa hoàn thành");
        var buoiDot2=chot.getCacDot().get(1).getCacBuoi();
        phieuBUS.ganDot(p3a,buoiDot2.getFirst().maDot(),buoiDot2.getFirst().maBuoi());
        phieuBUS.luuDichVuThucTe(p3a,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(12),null,true,List.of()));
        phieuBUS.chotLuot(p3a,kt,false,phieuBUS.xemTruoc(p3a,kt,false));
        var p3b=nhan.tiepNhan(null,ca,benhNhan(so),"Buổi cuối đợt 2").getMaPhieuKham();phieuBUS.batDauKham(p3b);
        phieuBUS.ganDot(p3b,buoiDot2.getLast().maDot(),buoiDot2.getLast().maBuoi());
        phieuBUS.luuDichVuThucTe(p3b,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(12),null,true,List.of()));
        phieuBUS.chotLuot(p3b,kt,true,phieuBUS.xemTruoc(p3b,kt,true));
        var p3=nhan.tiepNhan(null,ca,benhNhan(so),"Theo dõi đã bao gồm").getMaPhieuKham();phieuBUS.batDauKham(p3);
        phieuBUS.ganDot(p3,theoDoiBuoi.maDot(),theoDoiBuoi.maBuoi());
        phieuBUS.luuDichVuThucTe(p3,new KhamBenhBUS.DichVuThucTe(null,maDV,1,"",Set.of(),null,true,List.of()));
        phieuBUS.chotLuot(p3,kt,true,phieuBUS.xemTruoc(p3,kt,true));
        can(khaThu(thu,p3)==null,"Hoàn thành đợt theo dõi đã bao gồm không sinh khoản thu hoặc hóa đơn 0 đ");

        var nho=new DichVu(null,"Nhổ răng kiểm thử","Răng",new BigDecimal("300000"),30,"",true);
        String maNho=catalog.luu(nho);
        String soDocLap="0900000097";
        var p4=nhan.tiepNhan(null,ca,benhNhan(soDocLap),"Nhổ răng 38").getMaPhieuKham();phieuBUS.batDauKham(p4);
        phieuBUS.luuDichVuThucTe(p4,new KhamBenhBUS.DichVuThucTe(null,maNho,1,"",Set.of(38),null,false,List.of()));
        phieuBUS.luuDichVuThucTe(p4,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",Set.of(),null,false,List.of()));
        phieuBUS.chotLuot(p4,kt,false,phieuBUS.xemTruoc(p4,kt,false));
        var dv=List.of(new DichVuLichHen("DV001","Khám răng",15));
        var dx=new DeXuatTaiKhamBUS(ns,dongHo).tao(p4,new DeXuatTaiKham(null,null,null,null,null,ngayKham,null,15,
                "Kiểm tra sau nhổ",null,null,null,null,dv));
        var h=lich(soDocLap,"21:00");h.setNgayHen(ngayKham);h.setMaDX(dx.maDX());h.setDichVuDuKien(dv);
        var maLH=nhan.luuLich(h,ca);
        var hoaDon=thu.lapHoaDon(p4);
        var tongHaiDichVu=new BigDecimal("550000");
        can(maLH!=null&&dx.maDotDieuTri()==null&&hoaDon.tinhTongTien().compareTo(tongHaiDichVu)==0,
                "Nhổ răng 38 khám lẻ cùng lấy cao răng thu 550.000 đ và đặt được tái khám độc lập");
        var baoCao=new BaoCaoBUS(quanLy);
        var homNay=ThoiGian.homNay();
        var thuTruoc=baoCao.layBaoCao(0,homNay,homNay).stream().map(r->(BigDecimal)r[4]).reduce(BigDecimal.ZERO,BigDecimal::add);
        thu.thanhToan(hoaDon.getMaHD(),PhuongThucThanhToan.TIEN_MAT,hoaDon.tinhTongTien());
        var thuSau=baoCao.layBaoCao(0,homNay,homNay).stream().map(r->(BigDecimal)r[4]).reduce(BigDecimal.ZERO,BigDecimal::add);
        can(thuSau.subtract(thuTruoc).compareTo(tongHaiDichVu)==0,
                "Báo cáo doanh thu chỉ cộng giao dịch đã thanh toán, không cộng hóa đơn chờ và giá toàn phác đồ");
        biChan(()->new BaoCaoBUS(leTan).layBaoCao(0,homNay,homNay),"Lễ tân không được truy cập báo cáo Quản lý");

        String soPhacDo="0900000098";
        var p5=nhan.tiepNhan(null,ca,benhNhan(soPhacDo),"Nhổ răng theo phác đồ").getMaPhieuKham();phieuBUS.batDauKham(p5);
        var baTram=new BigDecimal("300000");
        var dNho=new DotDieuTri();dNho.setTen("Nhổ răng 38");dNho.setSoBuoiDuKien(2);
        dNho.setBaoGia(List.of(new DongBaoGiaDieuTri(maNho,nho.getTenDV(),"Răng",baTram,1,DichVu.PhamVi.RANG,Set.of(38),null)));
        dNho.setCacBuoi(List.of(new BuoiDieuTri("Nhổ răng","",List.of(maNho),30,ngayKham,null,"",true),
                new BuoiDieuTri("Kiểm tra sau nhổ","Kiểm tra vùng đã điều trị",List.of(maNho),15,ngayKham.plusDays(1),null,"Hẹn kiểm tra",false)));
        var keHoach=new KeHoachDieuTri();keHoach.setBatDau(ngayKham);keHoach.setCacDot(List.of(dNho));
        var nhom=kh.luuBaoGia(p5,keHoach,true,false);
        nho.setDonGia(new BigDecimal("350000"));catalog.luu(nho);
        var buoiTheoDoi=nhom.getCacDot().getFirst().getCacBuoi().getLast();
        var truocChot=phieuBUS.xemTruoc(p5,kt,false);
        can(truocChot.tienDo().lyDoChuaChot().contains("chưa thực hiện")&&truocChot.khoanDot()==null,
                "Liên kết buổi nhổ răng chưa ghi dịch vụ không đủ điều kiện hoàn thành đợt");
        phieuBUS.luuDichVuThucTe(p5,new KhamBenhBUS.DichVuThucTe(null,maNho,1,"Đã nhổ răng 38",Set.of(38),null,true,List.of()));
        phieuBUS.luuDichVuThucTe(p5,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",Set.of(),null,false,List.of()));
        can(phieuBUS.xemTruoc(p5,kt,false).tienDo().lyDoChuaChot().contains("buổi điều trị chưa hoàn thành"),
                "Có dòng nhổ răng đã nhập vẫn chưa thu nếu buổi theo dõi còn chung đợt");
        biChan(()->new KeHoachDieuTriBUS(leTan,dongHo).tachBuoiTheoDoi(p5,nhom.getMaKHDT(),nhom.getCapNhat(),buoiTheoDoi.maBuoi(),maDV),
                "Lễ tân không được tách buổi theo dõi");
        var tach=kh.tachBuoiTheoDoi(p5,nhom.getMaKHDT(),nhom.getCapNhat(),buoiTheoDoi.maBuoi(),maDV);
        var moi=tach.getCacDot().getLast().getCacBuoi().getFirst();
        can(tach.getChiPhiDuKien().compareTo(baTram)==0&&buoiTheoDoi.maBuoi().equals(moi.maBuoi())
                        &&buoiTheoDoi.ghiChu().equals(moi.ghiChu())&&moi.dichVu().equals(List.of(maDV)),
                "Tách buổi giữ mã, ghi chú và tổng giá, chỉ đổi dịch vụ dự kiến sang theo dõi hợp lệ");
        biChan(()->kh.tachBuoiTheoDoi(p5,nhom.getMaKHDT(),nhom.getCapNhat(),buoiTheoDoi.maBuoi(),maDV),"Chặn xác nhận tách lặp");
        var xem5=phieuBUS.xemTruoc(p5,kt,true);
        can(xem5.tienDo().duDieuKien()&&xem5.tienDo().sauKhiChot()==1&&xem5.khoanDot().compareTo(baTram)==0,
                "Rà soát đủ 1/1 buổi, khi nha sĩ chọn hoàn thành đợt sẽ thu đúng 300.000 đ");
        phieuBUS.chotLuot(p5,kt,true,xem5);
        biChan(()->kh.tachBuoiTheoDoi(p5,tach.getMaKHDT(),tach.getCapNhat(),moi.maBuoi(),maDV),"Chặn tách trên phiếu đã hoàn tất");
        var thu5=thu.chiTietThu(p5);
        can(thu5.khoan().tong().compareTo(tongHaiDichVu)==0&&thu5.khoan().dongTien().stream()
                .anyMatch(x->x.nguon().contains("Đợt 1")&&"Răng 38".equals(x.viTri()))&&thu5.goi().denHan().compareTo(baTram)==0,
                "Dù danh mục đã đổi, chi tiết vẫn thu 550.000 đ gồm răng 38 giá thỏa thuận 300.000 đ");
        biChan(()->new ThuNganBUS(ns).lapHoaDon(p5),"Nha sĩ không được lập hóa đơn");
        var hd5=thu.lapHoaDon(p5);
        biChan(()->new ThuNganBUS(ns).thanhToan(hd5.getMaHD(),PhuongThucThanhToan.TIEN_MAT,tongHaiDichVu),"Nha sĩ không được xác nhận đã thanh toán");
        thu.thanhToan(hd5.getMaHD(),PhuongThucThanhToan.TIEN_MAT,tongHaiDichVu);
        var daThu=thu.chiTietThu(p5).goi();
        can(daThu.tong().daThu().compareTo(baTram)==0&&daThu.tong().conLai().signum()==0&&daThu.denHan().signum()==0
                &&daThu.tong().phanTramDaThu()==100&&"Đã thanh toán toàn bộ".equals(daThu.trangThaiThanhToan())
                &&"Đang điều trị".equals(daThu.dieuTri()),"Đã thanh toán 100% phác đồ dù đợt theo dõi vẫn chưa hoàn thành");
        var p6=nhan.tiepNhan(null,ca,benhNhan(soPhacDo),"Tái khám sau nhổ đã bao gồm").getMaPhieuKham();phieuBUS.batDauKham(p6);
        phieuBUS.ganDot(p6,moi.maDot(),moi.maBuoi());
        phieuBUS.luuDichVuThucTe(p6,new KhamBenhBUS.DichVuThucTe(null,maDV,1,"",Set.of(),null,true,List.of()));
        phieuBUS.chotLuot(p6,kt,true,phieuBUS.xemTruoc(p6,kt,true));
        can(khaThu(thu,p6)==null,"Buổi tái khám đã bao gồm không thu lại nhổ răng và không sinh hóa đơn 0 đ");
        kh.hoanThanh(p6,tach.getMaKHDT());

        var gioHen=dongHo(ngayKham,LocalTime.of(21,0));
        var nguoiKhamLai=new KhamBenhBUS(ns,gioHen);
        var phieuDocLap=new TiepNhanBUS(leTan,gioHen).tiepNhan(maLH,ca,benhNhan(soDocLap),"Kiểm tra sau nhổ").getMaPhieuKham();
        nguoiKhamLai.batDauKham(phieuDocLap);
        nguoiKhamLai.chotLuot(phieuDocLap,kt,false,nguoiKhamLai.xemTruoc(phieuDocLap,kt,false));
        can(khaThu(thu,phieuDocLap)==null,"Tái khám độc lập không sao chép phí nhổ từ hóa đơn gốc");

        var p7=nhan.tiepNhan(null,ca,benhNhan("0900000099"),"Thêm dịch vụ vào phác đồ").getMaPhieuKham();
        phieuBUS.batDauKham(p7);
        var k7=new KeHoachDieuTri();
        k7.setBatDau(ngayKham);
        var dot7=dotTuRang(11,gia,ngayKham,true);
        dot7.setSoBuoiDuKien(3);
        dot7.setCacBuoi(List.of(dot7.getCacBuoi().getFirst(),
                new BuoiDieuTri("Tủy buổi 2","",List.of("DV023"),90,ngayKham.plusDays(1),null,"",false),
                new BuoiDieuTri("Tủy buổi 3","",List.of("DV023"),90,null,null,"",false)));
        k7.setCacDot(List.of(dot7,dotTuRang(12,gia,null,false)));
        var chot7=kh.luuBaoGia(p7,k7,true,false);
        var cacBuoi7=chot7.getCacDot().getFirst().getCacBuoi();
        var dx7=new DeXuatTaiKhamBUS(leTan);
        can(dx7.danhSach().stream().filter(x->chot7.getCacDot().getFirst().getMaDot().equals(x.maDotDieuTri())).count()==1
                &&dx7.danhSach().stream().anyMatch(x->cacBuoi7.get(1).maBuoi().equals(x.maBuoi())),
                "Ba buổi có một ngày tương lai chỉ chuyển một yêu cầu tự động");
        kh.luuNgayDuKien(p7,chot7.getMaKHDT(),cacBuoi7.getLast().maBuoi(),ngayKham.plusDays(2));
        can(dx7.danhSach().stream().filter(x->chot7.getCacDot().getFirst().getMaDot().equals(x.maDotDieuTri())).count()==1,
                "Buổi 3 giữ đề xuất đã gửi nhưng chờ xếp lịch buổi trước mới xuất hiện trong hàng chờ");
        can(dx7.demChoDatLich()==dx7.danhSach().stream().filter(x->"CHO_DAT_LICH".equals(x.trangThai())).count(),
                "Badge khớp hàng chờ đang hoạt động, không đếm buổi tương lai chưa đủ điều kiện");
        var giaCao=new BigDecimal("250000");
        var cao=new DongBaoGiaDieuTri("DV002","Lấy cao răng","Lần",giaCao,1,DichVu.PhamVi.KHONG,Set.of(),null);
        biChan(()->new KeHoachDieuTriBUS(leTan,dongHo).boSungVaoDot(p7,chot7.getMaKHDT(),cacBuoi7.getFirst().maBuoi(),
                chot7.getCapNhat(),cao),"Lễ tân không được bổ sung chi phí phác đồ");
        var boSung=kh.boSungVaoDot(p7,chot7.getMaKHDT(),cacBuoi7.getFirst().maBuoi(),chot7.getCapNhat(),cao);
        can(boSung.getChiPhiDuKien().compareTo(new BigDecimal("2050000"))==0
                &&boSung.getCacDot().getFirst().getCacBuoi().getFirst().dichVu().contains("DV002")
                &&phieuBUS.layPhieu(p7).getDanhSachDichVu().isEmpty(),
                "Bổ sung lấy cao răng nâng phác đồ lên 2.050.000 đ, chưa tự ghi dịch vụ đã thực hiện");
        biChan(()->kh.boSungVaoDot(p7,chot7.getMaKHDT(),cacBuoi7.getFirst().maBuoi(),chot7.getCapNhat(),cao),
                "Chặn lưu lặp bổ sung với phiên bản cũ");
        biChanNghiepVu(()->phieuBUS.luuDichVuThucTe(p7,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",
                Set.of(),null,false,List.of())),"đã có trong phác đồ","Không ghi trùng dịch vụ bổ sung thành khám lẻ");
        phieuBUS.luuDichVuThucTe(p7,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",Set.of(),null,true,List.of()));
        phieuBUS.luuDichVuThucTe(p7,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(11),null,true,List.of()));
        var preview7=phieuBUS.xemTruoc(p7,kt,false);
        can(preview7.phiRieng().signum()==0&&preview7.khoanDot()==null,
                "Lấy cao răng cùng đợt tủy nhiều buổi không thu trước khi đợt hoàn thành");
        phieuBUS.chotLuot(p7,kt,false,preview7);
        var ngayHen7=ngayKham.plusDays(1);
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam)"
                +" VALUES('PC-V7-HEN','NV023','PK01','"+ngayHen7+"','13:30','23:00','CHIEU')");
        var buoiKeTiep=cacBuoi7.get(1);
        var deXuat7=dx7.danhSach().stream().filter(x->buoiKeTiep.maBuoi().equals(x.maBuoi())).findFirst().orElseThrow();
        var hen7=lich("0900000099","17:00");
        hen7.setNgayHen(ngayHen7);hen7.setMaDX(deXuat7.maDX());hen7.setDichVuDuKien(deXuat7.dichVu());
        String maHen7=nhan.luuLich(hen7,"PC-V7-HEN");
        var dotSau7=boSung.getCacDot().getLast().getCacBuoi().getFirst();
        kh.luuNgayDuKien(p7,boSung.getMaKHDT(),dotSau7.maBuoi(),ngayHen7);
        var deXuatSau=dx7.danhSach().stream().filter(x->dotSau7.maBuoi().equals(x.maBuoi())).findFirst().orElseThrow();
        var henNguoc=lich("0900000099","15:00");
        henNguoc.setNgayHen(ngayHen7);henNguoc.setMaDX(deXuatSau.maDX());henNguoc.setDichVuDuKien(deXuatSau.dichVu());
        biChanNghiepVu(()->nhan.luuLich(henNguoc,"PC-V7-HEN"),"thứ tự các đợt","Không đặt đợt sau trước buổi đã có lịch của đợt trước");
        var p8=nhan.tiepNhan(null,ca,benhNhan("0900000099"),"Đến sớm tiếp tục phác đồ").getMaPhieuKham();
        phieuBUS.batDauKham(p8);
        biChanNghiepVu(()->phieuBUS.ganDot(p8,buoiKeTiep.maDot(),buoiKeTiep.maBuoi()),"lý do",
                "Không tự hủy lịch buổi tương lai khi liên kết");
        can(dem("SELECT COUNT(*) FROM dbo.LichHen WHERE maLH='"+maHen7+"' AND trangThai<>'DA_HUY'")==1
                &&phieuBUS.dotCuaLuot(p8)==null,"Giữ cả lịch hẹn lẫn phiếu khi chưa xác nhận đến sớm");
        phieuBUS.tiepTucPhacDo(p8,buoiKeTiep.maDot(),buoiKeTiep.maBuoi(),maHen7,"Khách yêu cầu khám sớm",false);
        can(dem("SELECT COUNT(*) FROM dbo.LichHen WHERE maLH='"+maHen7+"' AND trangThai='DA_HUY'"
                +" AND ghiChu LIKE N'%Khách yêu cầu khám sớm%'")==1
                &&dx7.danhSach().stream().anyMatch(x->deXuat7.maDX().equals(x.maDX())&&"DA_HUY".equals(x.trangThai()))
                &&phieuBUS.layPhieu(p8).getMaLH()==null,"Khách đến sớm dùng đúng buổi và bỏ lịch thừa, giữ lịch sử");
        biChanNghiepVu(()->phieuBUS.chotLuot(p8,kt,false,phieuBUS.xemTruoc(p8,kt,false)),
                "Ghi nhận dịch vụ đã thực hiện","Chỉ liên kết buổi không đủ để đánh dấu hoàn tất");
        phieuBUS.luuDichVuThucTe(p8,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(11),null,true,List.of()));
        phieuBUS.chotLuot(p8,kt,false,phieuBUS.xemTruoc(p8,kt,false));

        String soThuTheoDot="0900000101";
        String phieuDau=nhan.tiepNhan(null,ca,benhNhan(soThuTheoDot),"Lấy cao răng").getMaPhieuKham();
        phieuBUS.batDauKham(phieuDau);
        var dotCao=new DotDieuTri();dotCao.setTen("Lấy cao răng");dotCao.setSoBuoiDuKien(1);
        dotCao.setBaoGia(List.of(cao));
        dotCao.setCacBuoi(List.of(new BuoiDieuTri("Chăm sóc răng","",List.of("DV002"),30,ngayKham,null,"",true)));
        var phacDoThu=new KeHoachDieuTri();phacDoThu.setBatDau(ngayKham);
        var tu11=dotTuRang(11,gia,null,false);var tu12=dotTuRang(12,gia,null,false);
        for(var dTu:List.of(tu11,tu12)){
            dTu.setSoBuoiDuKien(2);
            dTu.setCacBuoi(List.of(dTu.getCacBuoi().getFirst(),
                    new BuoiDieuTri("Hoàn thành tủy","",List.of("DV023"),90,null,null,"",false)));
        }
        phacDoThu.setCacDot(List.of(dotCao,tu11,tu12));
        var baDot=kh.luuBaoGia(phieuDau,phacDoThu,true,false).getCacDot();
        var buoiTu11=baDot.get(1).getCacBuoi().getFirst();
        biChanNghiepVu(()->phieuBUS.ganDot(phieuDau,buoiTu11.maDot(),buoiTu11.maBuoi()),
                "Phiếu đã liên kết với buổi khác","Giới hạn một đợt và buổi trên cùng phiếu được bảo vệ");
        phieuBUS.luuDichVuThucTe(phieuDau,new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",Set.of(),null,true,List.of()));
        phieuBUS.chotLuot(phieuDau,kt,true,phieuBUS.xemTruoc(phieuDau,kt,true));
        var hoaDonCao=thu.lapHoaDon(phieuDau);
        can(hoaDonCao.tinhTongTien().compareTo(giaCao)==0,"Chốt đợt lấy cao răng riêng chỉ thu 250.000 đ");
        thu.thanhToan(hoaDonCao.getMaHD(),PhuongThucThanhToan.TIEN_MAT,giaCao);
        can(thu.chiTietThu(phieuDau).goi().tong().conLai().compareTo(new BigDecimal("1800000"))==0,
                "Sau thanh toán đợt đầu, phác đồ còn 1.800.000 đ");
        BigDecimal daThuBaDot=giaCao;
        for(int i=1;i<baDot.size();i++){
            var dTu=baDot.get(i);
            for(var buoi:dTu.getCacBuoi()){
                String pTu=nhan.tiepNhan(null,ca,benhNhan(soThuTheoDot),buoi.ten()).getMaPhieuKham();
                phieuBUS.batDauKham(pTu);
                phieuBUS.ganDot(pTu,dTu.getMaDot(),buoi.maBuoi());
                phieuBUS.luuDichVuThucTe(pTu,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(10+i),null,true,List.of()));
                boolean cuoi=buoi.thuTu()==dTu.getCacBuoi().size();
                phieuBUS.chotLuot(pTu,kt,cuoi,phieuBUS.xemTruoc(pTu,kt,cuoi));
                if(cuoi){
                    var hdTu=thu.lapHoaDon(pTu);
                    can(hdTu.tinhTongTien().compareTo(gia)==0,"Chốt đợt tủy răng "+(10+i)+" thu 900.000 đ");
                    thu.thanhToan(hdTu.getMaHD(),PhuongThucThanhToan.TIEN_MAT,gia);
                    daThuBaDot=daThuBaDot.add(hdTu.tinhTongTien());
                }else can(khaThu(thu,pTu)==null,"Buổi mở đầu đợt tủy răng "+(10+i)+" chưa đủ điều kiện thu");
            }
        }
        can(daThuBaDot.compareTo(new BigDecimal("2050000"))==0,"Ba đợt thu đúng 250.000 + 900.000 + 900.000 đ qua các phiếu khác nhau");

        var n=new NhanVien();n.setHoTen("Nhân viên hồi quy");n.setChucVu(ChucVu.Y_TA);n.setGioiTinh("Nữ");
        n.setNgaySinh(LocalDate.of(1998,6,3));n.setSoDienThoai("0900000999");n.setTrangThaiLamViec(true);
        String mk="MauTest7!";
        var nhanSu=new NhanSuBUS(quanLy);
        var maNV=nhanSu.luu(n,mk);
        can(new TaiKhoanBUS().dangNhap(maNV,mk).getNhanVien().getChucVu()==ChucVu.Y_TA,"Tạo nhân sự và đăng nhập đúng quyền Y tá");
        n.setTrangThaiLamViec(false);nhanSu.luu(n,"");
        biChan(()->new TaiKhoanBUS().dangNhap(maNV,mk),"Tài khoản nhân sự ngừng hoạt động bị khóa đăng nhập");
    }

    private static DotDieuTri dotTuRang(int rang,BigDecimal gia,LocalDate ngay,boolean dungPhieu){
        var dot=new DotDieuTri();dot.setTen("Điều trị răng "+rang);dot.setSoBuoiDuKien(1);
        dot.setBaoGia(List.of(new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",gia,1,DichVu.PhamVi.RANG,
                Set.of(rang),null,Map.of(rang,gia),null,null)));
        dot.setCacBuoi(List.of(new BuoiDieuTri("Điều trị","",List.of("DV023"),90,ngay,null,"",dungPhieu)));
        return dot;
    }

    private void thuTheoDichVu()throws Exception {
        ketNoi.setAutoCommit(true);
        var sql=Files.readString(Path.of("database/18_THU_THEO_DICH_VU.sql"),StandardCharsets.UTF_8);
        lenh(sql);lenh(sql);lenh("SET NOCOUNT OFF; SET XACT_ABORT OFF;");
        lenh("INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien,phamViRang) "
                +"VALUES('DV18TRAM',N'Trám răng',N'Răng',350000,30,'RANG')");
        var ca="PC-TEST-18";
        var ngay18=ngay.plusDays(45);
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam)"
                +" VALUES('"+ca+"','NV023','PK01','"+ngay18+"','13:30','23:00','CHIEU')");
        var clock=dongHo(ngay18,LocalTime.of(16,0));
        var nhaSi18=phien("NV023",ChucVu.NHA_SI);
        var kham=new KhamBenhBUS(nhaSi18,clock);
        var kh=new KeHoachDieuTriBUS(nhaSi18,clock);
        var nhan=new TiepNhanBUS(leTan,clock);
        var thu=new ThuNganBUS(leTan);
        var thanhtoan=new TaiChinhKeHoachBUS(leTan);
        var kt=new KhamBenhBUS.BanNhap(0,"","","");
        String pLe=nhan.tiepNhan(null,ca,benhNhan("0900000617"),"Khám lẻ lấy cao răng").getMaPhieuKham();
        kham.batDauKham(pLe);
        var caoRang=new KhamBenhBUS.DichVuThucTe(null,"DV002",1,"",Set.of(),null,false,List.of());
        biChanNghiepVu(()->kham.luuDichVuThucTe(pLe,new KhamBenhBUS.DichVuThucTe(null,"DV002",2,"",Set.of(),null,false,List.of())),
                "tính 1 lần","Khám lẻ khóa số lượng lấy cao răng ở BUS");
        kham.luuDichVuThucTe(pLe,caoRang);
        biChanNghiepVu(()->kham.luuDichVuThucTe(pLe,caoRang),"đã có","Chặn thêm lấy cao răng lần hai trong cùng phiếu");
        var chart=new SoDoRangBUS(nhaSi18,clock);
        var cu=chart.lay(pLe,pLe);
        var moi=new TinhTrangRang(26,null,"Sâu răng","Ghi nhận","Ghi nhận trong phiếu này");
        var danhSach=chart.luuBanGhi(pLe,cu,List.of(moi));
        can(danhSach.equals(List.of(moi)),"Lưu ghi nhận độc lập theo FDI");
        biChanNghiepVu(()->chart.luuBanGhi(pLe,cu,List.of()),"thay đổi","Chặn ghi đè bản ghi răng từ cửa sổ cũ");
        can(chart.luuBanGhi(pLe,danhSach,List.of()).isEmpty(),"Bỏ ghi nhận cuối cùng của riêng phiếu hiện tại");
        var xemLe=kham.xemTruoc(pLe,kt,false);
        var ngayLai=ngay18.plusDays(12);
        var dxLoi=new DeXuatTaiKham(null,null,null,null,null,ngayLai,null,1,"Kiểm tra","",null,null,null,
                List.of(new DichVuLichHen("DV001","Khám",15)));
        biChan(()->kham.chotKemTaiKham(pLe,kt,false,xemLe,dxLoi,null,null),"Đề xuất sai thời lượng rollback chốt phiếu");
        can(kham.layPhieu(pLe).getTrangThaiKham()==TrangThaiKham.DANG_KHAM&&kham.xemTruoc(pLe,kt,false).equals(xemLe),
                "Phiếu và khoản thu giữ nguyên sau lỗi đề xuất");
        var dxLe=new DeXuatTaiKham(null,null,null,null,null,ngayLai,null,120,"Kiểm tra","Sau điều trị",null,null,null,
                List.of(new DichVuLichHen("DV001","Khám",15)));
        kham.chotKemTaiKham(pLe,kt,false,xemLe,dxLe,null,null);
        biChan(()->kham.chotKemTaiKham(pLe,kt,false,xemLe,dxLe,null,null),"Nhấn chốt lần hai không tạo thêm dữ liệu");
        var choDat=new DeXuatTaiKhamBUS(leTan,clock).danhSach().stream().filter(dx->pLe.equals(dx.maPhieuKhamNguon())).toList();
        can(choDat.size()==1&&"CHO_DAT_LICH".equals(choDat.getFirst().trangThai())&&choDat.getFirst().maLichHieuLuc()==null,
                "Chốt và tạo một đề xuất vào hàng chờ lễ tân, chưa giữ lịch");

        var keTiep=thu.chiTietThu(pLe).lichTiepTheo();
        can(keTiep.size()==1&&keTiep.getFirst().deXuat().maDX().equals(choDat.getFirst().maDX())
                &&keTiep.getFirst().lich()==null,"Chi tiết khoản thu thấy đúng đề xuất chưa đặt của lượt khám");
        var maCaTaiKham="PC-TEST-18-TK";
        lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam)"
                +" VALUES('"+maCaTaiKham+"','NV023','PK01','"+ngayLai+"','13:30','23:00','CHIEU')");
        var khung=nhan.khungTaiKham(choDat.getFirst().maDX(),ngayLai);
        can(khung.phut()==120&&khung.cacCa().size()==1&&khung.cacCa().getFirst().gioTrong().contains(LocalTime.of(13,30)),
                "Chọn ca tái khám chỉ tải ca đúng nha sĩ có đủ thời lượng");
        var datLai=new LichHen();
        var deXuatThu=choDat.getFirst();
        datLai.setMaDX(deXuatThu.maDX());datLai.setMaBN(deXuatThu.maBN());datLai.setHoTen(deXuatThu.hoTen());datLai.setSoDienThoai(deXuatThu.soDienThoai());
        datLai.setLyDoKham(deXuatThu.lyDo());datLai.setDichVuDuKien(deXuatThu.dichVu());datLai.setNgayHen(ngayLai);
        datLai.setGioBatDau(LocalTime.of(13,30));datLai.setGhiChu("Nhắc khách qua điện thoại");
        String maLichTaiKham=nhan.luuLich(datLai,maCaTaiKham);
        var daDat=thu.chiTietThu(pLe).lichTiepTheo().getFirst();
        can("DA_DAT_LICH".equals(daDat.deXuat().trangThai())&&daDat.lich().batDau().equals(LocalTime.of(13,30))
                &&"PK01".equals(daDat.lich().phong()),"Chi tiết khoản thu đổi sang đã đặt và hiện giờ/phòng");
        can(nhan.layLich(ngayLai,ngayLai).stream().anyMatch(h->maLichTaiKham.equals(h.getMaLH())
                &&"Nhắc khách qua điện thoại".equals(h.getGhiChu())),"Ghi chú đặt lịch được lưu riêng");
        can(thu.lapHoaDon(pLe).tinhTongTien().compareTo(new BigDecimal("250000"))==0,"Khám lẻ lấy cao răng thu 250.000 đ");
        String so="0900000618";
        String p1=nhan.tiepNhan(null,ca,benhNhan(so),"Kiểm thử thu từng dịch vụ").getMaPhieuKham();
        kham.batDauKham(p1);
        var chot11=new BigDecimal("900000");
        var chot16=new BigDecimal("2000000");
        var caorang=new BigDecimal("250000");
        var d=new DotDieuTri();d.setTen("Điều trị và chăm sóc răng");d.setSoBuoiDuKien(3);
        d.setBaoGia(List.of(new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",chot11,2,DichVu.PhamVi.RANG,
                        Set.of(11,16),null,Map.of(11,chot11,16,chot16),null,null),
                new DongBaoGiaDieuTri("DV002","Lấy cao răng","Lần",caorang,1,DichVu.PhamVi.KHONG,Set.of(),null)));
        d.setCacBuoi(List.of(
                new BuoiDieuTri("Buổi đầu","",List.of("DV023","DV002"),120,ngay18,null,"",true)
                        .voiPhamVi(List.of(new BuoiDieuTri.PhamVi("DV023",11,true),new BuoiDieuTri.PhamVi("DV023",16,false),
                                new BuoiDieuTri.PhamVi("DV002",0,true))),
                new BuoiDieuTri("Hoàn tất","",List.of("DV023"),90,null,null,"",false)
                        .voiPhamVi(List.of(new BuoiDieuTri.PhamVi("DV023",16,true))),
                new BuoiDieuTri("Theo dõi","",List.of("DV023"),90,null,null,"",false)
                        .voiPhamVi(List.of(new BuoiDieuTri.PhamVi("DV023",16,false)))));
        var nhap=new KeHoachDieuTri();nhap.setTen("Thu theo dịch vụ");nhap.setBatDau(ngay18);nhap.setCacDot(List.of(d));
        var daLuu=kh.luuBaoGia(p1,nhap,false,false);
        var dotCu=daLuu.getCacDot().getFirst();
        var buoiCu=dotCu.getCacBuoi();
        var banSua=new KeHoachDieuTri(daLuu);
        banSua.setTen("Thu từng dịch vụ và răng");
        var keHoach=kh.luuBaoGia(p1,banSua,true,false);
        var buoi=keHoach.getCacDot().getFirst().getCacBuoi();
        can(daLuu.getMaKHDT().equals(keHoach.getMaKHDT())&&dotCu.getMaDot().equals(keHoach.getCacDot().getFirst().getMaDot())
                &&buoiCu.stream().map(BuoiDieuTri::maBuoi).toList().equals(buoi.stream().map(BuoiDieuTri::maBuoi).toList()),
                "Lưu bản nháp đã sửa giữ định danh phác đồ, đợt và buổi");
        var ds=kham.layDonViCuaBuoi(p1);
        can(ds.size()==3&&ds.stream().filter(x->x.duKienHoanThanh(buoi.getFirst().maBuoi())).count()==2
                &&thanhtoan.cacKhoan(so,keHoach.getMaKHDT()).isEmpty(),"Lưu buổi theo răng, tự tải đơn vị và chưa tạo khoản khi xác nhận");
        var kq=new HashMap<String,DonViDieuTri.KetQua>();
        for(var u:ds)kq.put(u.ma(),u.rang()==16?DonViDieuTri.KetQua.DANG_LAM:DonViDieuTri.KetQua.HOAN_THANH);
        var xem=kham.xemTruoc(p1,kt,false,kq);
        can(xem.khoanDot().compareTo(chot11.add(caorang))==0&&xem.tienDo().sauKhiChot()==1,
                "Cùng một đợt chỉ thu cao răng và răng 11 đã hoàn thành");
        kham.chotKemTaiKham(p1,kt,false,xem,null,buoi.get(1).maBuoi(),ngay18.plusDays(1));
        var yeuCauBuoi=new DeXuatTaiKhamBUS(leTan,clock).danhSach().stream().filter(dx->buoi.get(1).maBuoi().equals(dx.maBuoi())).toList();
        can(yeuCauBuoi.size()==1&&yeuCauBuoi.getFirst().tuNgay().equals(ngay18.plusDays(1)),
                "Hoàn tất đồng bộ ngày cho đúng buổi vào Chờ đặt lịch");
        biChan(()->kham.chotLuot(p1,kt,false,xem),"Chặn xác nhận lặp sau khi hoàn tất phiếu");
        var h1=thu.lapHoaDon(p1);
        can(h1.tinhTongTien().compareTo(chot11.add(caorang))==0&&h1.getChiTiet().size()==2,"Hai khoản đúng giá lịch sử trong cùng hóa đơn");
        thu.thanhToan(h1.getMaHD(),PhuongThucThanhToan.TIEN_MAT,h1.tinhTongTien());
        biChan(()->thu.lapHoaDon(p1),"Chặn lập hóa đơn lặp trong cơ chế mới");
        var dangThu=thu.chiTietThu(p1).goi();
        can(dangThu.tong().conLai().compareTo(chot16)==0&&dangThu.denHan().signum()==0,
                "Răng 16 đang làm chưa phải thu dù răng 11 đã thanh toán");
        var lichBuoiKeTiep=thu.chiTietThu(p1).lichTiepTheo();
        can(lichBuoiKeTiep.size()==1&&buoi.get(1).maBuoi().equals(lichBuoiKeTiep.getFirst().deXuat().maBuoi())
                        &&yeuCauBuoi.getFirst().maDX().equals(lichBuoiKeTiep.getFirst().deXuat().maDX()),
                "Thu ngân sau thanh toán tra đúng yêu cầu của buổi tiếp theo");
        var sua=new KeHoachDieuTri(kham.layPhacDo(p1).stream().filter(k->k.getMaKHDT().equals(keHoach.getMaKHDT())).findFirst().orElseThrow());sua.setTen("Phác đồ đã cập nhật");
        var sauSua=kh.chinhSuaDaXacNhan(p1,sua);
        can(keHoach.getMaKHDT().equals(sauSua.getMaKHDT())&&sauSua.getCacDot().getFirst().getCacBuoi().getFirst().maBuoi()
                .equals(buoi.getFirst().maBuoi())&&thu.chiTietThu(p1).goi().tong().daThu().compareTo(chot11.add(caorang))==0,
                "Sửa phác đồ giữ mã buổi và tiền đã thu");
        var henThuong=lich(so,"16:00");
        henThuong.setNgayHen(ngay18);
        String maHenThuong=new TiepNhanBUS(leTan,dongHo(ngay18,LocalTime.of(15,0))).luuLich(henThuong,ca);
        String p2=nhan.tiepNhan(maHenThuong,ca,benhNhan(so),"Kết thúc điều trị").getMaPhieuKham();
        can(kham.dotCuaLuot(p2)==null,"Tiếp nhận lịch thông thường không tự gắn phác đồ");
        kham.batDauKham(p2);
        var doiLich=new DeXuatTaiKhamBUS(leTan,clock);
        int choTruoc=doiLich.demChoDatLich();
        biChanNghiepVu(()->kh.doiTrangThaiV4(p2,keHoach.getMaKHDT(),TrangThaiKeHoach.TAM_DUNG,""),"lý do",
                "Tạm dừng yêu cầu nhập lý do");
        kh.doiTrangThaiV4(p2,keHoach.getMaKHDT(),TrangThaiKeHoach.TAM_DUNG,"Khách xin dời đợt");
        can(doiLich.demChoDatLich()==choTruoc-1&&doiLich.danhSach().stream().noneMatch(x->yeuCauBuoi.getFirst().maDX().equals(x.maDX()))
                &&thu.chiTietThu(p1).khoan().daThu(),"Tạm dừng ẩn đúng yêu cầu và giữ hóa đơn đã thanh toán");
        biChan(()->kham.ganDot(p2,buoi.get(1).maDot(),buoi.get(1).maBuoi()),"Phác đồ tạm dừng khóa bắt đầu buổi mới");
        can(kham.dotCuaLuot(p2)==null,"Chặn bắt đầu buổi tạm dừng giữ nguyên phiếu hiện tại");
        kh.doiTrangThaiV4(p2,keHoach.getMaKHDT(),TrangThaiKeHoach.DANG_THUC_HIEN);
        can(doiLich.demChoDatLich()==choTruoc&&doiLich.danhSach().stream().anyMatch(x->yeuCauBuoi.getFirst().maDX().equals(x.maDX())),
                "Khôi phục lại đúng yêu cầu chờ và số đếm");
        var buoi2=buoi.get(1);
        ketNoi.setAutoCommit(true);
        lenh("INSERT dbo.ChiTietPhieuKham(maCTPK,maPhieuKham,maDV,soLuong,donGiaApDung,daThucHien)"
                +" VALUES('CT-TRUNG-16','"+p2+"','DV023',1,350000,1)");
        lenh("INSERT dbo.ChiTietPhieuKhamRang(maCTPK,soRangFDI) VALUES('CT-TRUNG-16',16)");
        biChanNghiepVu(()->kham.tiepTucPhacDo(p2,buoi2.maDot(),buoi2.maBuoi(),null,null,true),"trùng",
                "Chặn thay cả khi đã xác nhận nếu dịch vụ trùng răng đã thực hiện");
        ketNoi.setAutoCommit(true);
        lenh("UPDATE dbo.ChiTietPhieuKham SET daThucHien=0 WHERE maCTPK='CT-TRUNG-16'");
        biChanNghiepVu(()->kham.ganDot(p2,buoi2.maDot(),buoi2.maBuoi()),"trùng",
                "Giữ dòng trùng chưa thực hiện đến khi có xác nhận thay");
        kham.tiepTucPhacDo(p2,buoi2.maDot(),buoi2.maBuoi(),null,null,true);
        can(kham.layPhieu(p2).getDanhSachDichVu().isEmpty()&&kham.layDonViCuaBuoi(p2).size()==1,
                "Thay đúng dòng khám riêng chưa làm và chỉ tải một đơn vị theo buổi");
        kham.huyLienKet(p2,buoi2.maBuoi());
        kham.luuDichVuThucTe(p2,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"Dịch vụ riêng",
                Set.of(42),null,false,List.of()));
        kham.ganDot(p2,buoi2.maDot(),buoi2.maBuoi());
        can(maHenThuong.equals(kham.layPhieu(p2).getMaLH()),"Liên kết thủ công giữ mã lịch hẹn thông thường của phiếu");
        var sauGo=kham.huyLienKet(p2,buoi2.maBuoi());
        can(kham.dotCuaLuot(p2)==null&&sauGo.size()==1&&sauGo.getFirst().getRang().equals(Set.of(42))
                &&"Dịch vụ riêng".equals(sauGo.getFirst().getGhiChu()),
                "Cho liên kết cùng loại dịch vụ khác răng; hủy liên kết giữ nguyên dòng khám riêng");
        kham.xoaDichVu(p2,sauGo.getFirst().getMaCTPK());
        kham.ganDot(p2,buoi2.maDot(),buoi2.maBuoi());
        var con=kham.layDonViCuaBuoi(p2);
        can(con.size()==1&&con.getFirst().rang()==16,"Buổi sau chỉ hiện răng 16");
        biChanNghiepVu(()->kham.luuDichVuThucTe(p2,new KhamBenhBUS.DichVuThucTe(null,"DV023",1,"",Set.of(11),null,true,List.of())),
                "được phân vào buổi","Chặn ghi răng 11 của buổi trước vào buổi hiện tại");
        kham.chotLuot(p2,kt,false,kham.xemTruoc(p2,kt,false,Map.of(con.getFirst().ma(),DonViDieuTri.KetQua.HOAN_THANH)));
        biChan(()->kham.huyLienKet(p2,buoi2.maBuoi()),"Chặn hủy liên kết sau khi đã hoàn tất buổi");
        var h2=thu.lapHoaDon(p2);
        can(h2.tinhTongTien().compareTo(chot16)==0,"Hoàn thành buổi sau thu đúng 2.000.000 đ");
        thu.thanhToan(h2.getMaHD(),PhuongThucThanhToan.TIEN_MAT,h2.tinhTongTien());
        can(thu.chiTietThu(p2).goi().tong().phanTramDaThu()==100&&"Đang điều trị".equals(thu.chiTietThu(p2).goi().dieuTri()),
                "Thanh toán 100% vẫn còn buổi theo dõi");
        String p3=nhan.tiepNhan(null,ca,benhNhan(so),"Theo dõi").getMaPhieuKham();
        kham.batDauKham(p3);kham.ganDot(p3,buoi.getLast().maDot(),buoi.getLast().maBuoi());
        var theoDoi=kham.layDonViCuaBuoi(p3).getFirst();
        var boSung=new KeHoachDieuTri(kh.lay(p3).stream().filter(x->x.getMaKHDT().equals(keHoach.getMaKHDT()))
                .findFirst().orElseThrow());
        BigDecimal giaTram=new BigDecimal("350000");
        var dotMoi=new DotDieuTri();dotMoi.setTen("Trám răng 43");dotMoi.setSoBuoiDuKien(1);
        dotMoi.setBaoGia(List.of(new DongBaoGiaDieuTri("DV18TRAM","Trám răng","Răng",giaTram,1,
                DichVu.PhamVi.RANG,Set.of(43),null)));
        dotMoi.setCacBuoi(List.of(new BuoiDieuTri("Trám răng 43","",List.of("DV18TRAM"),30,ngay18.plusDays(2),null,"",false)));
        boSung.setCacDot(List.of(dotMoi));
        var ghiNhan43=new TinhTrangRang(43,null,"Sâu răng","Ghi nhận","Khám trong lượt này");
        var nguonBoSung=new KeHoachDieuTriBUS.TuLuotKham(null,false,List.of(ghiNhan43));
        var daBoSung=kh.luuBaoGia(p3,boSung,true,true,nguonBoSung);
        can(new SoDoRangBUS(nhaSi18,clock).lay(p3,p3).contains(ghiNhan43)
                &&new SoDoRangBUS(nhaSi18,clock).lay(p3,p1).stream().noneMatch(r->r.soRangFDI()==43),
                "Bổ sung phác đồ lưu ghi nhận răng đúng lượt khám");
        var goiMoi=thu.chiTietThu(p1).goi();
        can(daBoSung.getMaKHDT().equals(keHoach.getMaKHDT())&&daBoSung.getCacDot().getFirst().getMaDot().equals(dotCu.getMaDot())
                &&goiMoi.tong().conLai().compareTo(giaTram)==0&&goiMoi.tong().daThu().compareTo(chot11.add(caorang).add(chot16))==0
                &&thu.chiTietThu(p1).khoan().hoaDon().tinhTongTien().compareTo(chot11.add(caorang))==0,
                "Bổ sung trám 43 sau khi thu giữ hóa đơn gốc, chỉ tăng 350.000 đ vào phần còn lại");
        var buoiMoi=daBoSung.getCacDot().getLast().getCacBuoi().getFirst();
        var dxMoi=new DeXuatTaiKhamBUS(leTan,clock).danhSach().stream().filter(x->buoiMoi.maBuoi().equals(x.maBuoi()))
                .findFirst().orElseThrow();
        kh.luuNgayDuKien(p3,daBoSung.getMaKHDT(),buoiMoi.maBuoi(),ngay18.plusDays(3));
        var dxSau=new DeXuatTaiKhamBUS(leTan,clock).danhSach().stream().filter(x->buoiMoi.maBuoi().equals(x.maBuoi())).toList();
        can(dxSau.size()==1&&dxSau.getFirst().maDX().equals(dxMoi.maDX())&&dxSau.getFirst().tuNgay().equals(ngay18.plusDays(3)),
                "Buổi bổ sung tự sang Chờ đặt lịch, sửa ngày giữ đúng một yêu cầu");
        biChan(()->kham.xemTruoc(p3,kt,false,Map.of(theoDoi.ma(),DonViDieuTri.KetQua.HOAN_THANH)),"Chặn hoàn thành lại răng đã thu");
        kham.chotLuot(p3,kt,true,kham.xemTruoc(p3,kt,true,Map.of(theoDoi.ma(),DonViDieuTri.KetQua.THEO_DOI)));
        biChan(()->thu.lapHoaDon(p3),"Buổi theo dõi không lập hóa đơn 0 đ");

        String soSua="0900000619";
        String pSua=nhan.tiepNhan(null,ca,benhNhan(soSua),"Chỉnh sửa phác đồ theo buổi").getMaPhieuKham();
        kham.batDauKham(pSua);
        var dotSua=new DotDieuTri();dotSua.setTen("Điều trị và phục hồi");dotSua.setSoBuoiDuKien(2);
        var tram16=new DongBaoGiaDieuTri("DV18TRAM","Trám răng","Răng",giaTram,1,DichVu.PhamVi.RANG,Set.of(16),null);
        dotSua.setBaoGia(List.of(tram16,
                new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",chot11,1,DichVu.PhamVi.RANG,Set.of(11),null,Map.of(11,chot11),null,null)));
        dotSua.setCacBuoi(List.of(new BuoiDieuTri("Tủy răng 11","",List.of("DV023"),90,ngay18,null,"",true),
                new BuoiDieuTri("Trám răng 16","",List.of("DV18TRAM"),30,ngayLai,null,"",false)));
        var nhapSua=new KeHoachDieuTri();nhapSua.setTen("Phác đồ cho wizard");nhapSua.setBatDau(ngay18);nhapSua.setCacDot(List.of(dotSua));
        var keHoachSua=kh.luuBaoGia(pSua,nhapSua,true,false);
        var buoiSua=keHoachSua.getCacDot().getFirst().getCacBuoi();
        var cauSua=doiLich.danhSach().stream().filter(x->buoiSua.getLast().maBuoi().equals(x.maBuoi())).findFirst().orElseThrow();
        var henSua=lich(soSua,"16:00");henSua.setNgayHen(ngayLai);henSua.setMaDX(cauSua.maDX());henSua.setDichVuDuKien(cauSua.dichVu());
        String maHenSua=nhan.luuLich(henSua,maCaTaiKham);

        var dongCao=new DongBaoGiaDieuTri("DV002","Lấy cao răng","Lần",caorang,1,DichVu.PhamVi.KHONG,Set.of(),null);
        var themChoBuoiSau=new KeHoachDieuTriBUS.DichVuChinhSua(buoiSua.getLast().maBuoi(),null,dongCao);
        int truocThem=doiLich.demChoDatLich();
        var hopLe=kh.chinhSuaDaXacNhan(pSua,keHoachSua,List.of(themChoBuoiSau));
        var mongDoi=doiLich.danhSach().stream().filter(x->cauSua.maDX().equals(x.maDX())).findFirst().orElseThrow();
        can(hopLe.getChiPhiDuKien().compareTo(chot11.add(giaTram).add(caorang))==0
                &&mongDoi.yeuCauDoiLich()&&maHenSua.equals(mongDoi.maLichHieuLuc())
                &&doiLich.demChoDatLich()==truocThem+1&&kham.layDonViCuaBuoi(pSua).size()==1,
                "Thêm vào buổi tương lai cập nhật đúng giá và yêu cầu đổi lịch, giữ phiên khám hiện tại và lịch cũ");
        can(kh.dichVuDuocSua(pSua,hopLe.getMaKHDT()).contains(buoiSua.getLast().maBuoi()+":DV002"),
                "Cho sửa dịch vụ chưa thực hiện ở buổi tương lai");
        var boDichVu=new KeHoachDieuTriBUS.DichVuChinhSua(buoiSua.getLast().maBuoi(),"DV002",null);
        var troLai=kh.chinhSuaDaXacNhan(pSua,hopLe,List.of(boDichVu));
        can(troLai.getChiPhiDuKien().compareTo(keHoachSua.getChiPhiDuKien())==0
                &&!troLai.getCacDot().getFirst().getCacBuoi().getLast().dichVu().contains("DV002"),
                "Bỏ dịch vụ chưa thực hiện giảm đúng giá, giữ dịch vụ khác của buổi");
        var dongHienTai=new KeHoachDieuTriBUS.DichVuChinhSua(buoiSua.getFirst().maBuoi(),null,dongCao);
        biChan(()->kh.chinhSuaDaXacNhan(pSua,troLai,List.of(dongHienTai,dongHienTai)),
                "Rollback toàn bộ khi thay đổi sau cùng bị trùng");
        can(kham.layDonViCuaBuoi(pSua).size()==1,"Sau rollback dịch vụ bổ sung chưa có trên phiếu");
        var themHienTai=kh.chinhSuaDaXacNhan(pSua,troLai,List.of(dongHienTai));
        can(kham.layDonViCuaBuoi(pSua).size()==2&&thanhtoan.cacKhoan(soSua,themHienTai.getMaKHDT()).isEmpty(),
                "Thêm vào buổi đang khám cập nhật đúng đơn vị và chưa tạo khoản thu");
        var moRong=new KeHoachDieuTri(themHienTai);
        var dotBoSungMoi=new DotDieuTri();dotBoSungMoi.setTen("Phục hồi răng 42");dotBoSungMoi.setSoBuoiDuKien(1);
        dotBoSungMoi.setBaoGia(List.of(new DongBaoGiaDieuTri("DV18TRAM","Trám răng","Răng",giaTram,1,DichVu.PhamVi.RANG,Set.of(42),null)));
        dotBoSungMoi.setCacBuoi(List.of(new BuoiDieuTri("Trám răng 42","",List.of("DV18TRAM"),30,null,null,"",false)));
        var cacDotMoi=new ArrayList<>(moRong.getCacDot());cacDotMoi.add(dotBoSungMoi);moRong.setCacDot(cacDotMoi);
        var daMoRong=kh.chinhSuaDaXacNhan(pSua,moRong);
        can(daMoRong.getCacDot().size()==2&&!daMoRong.getCacDot().getLast().isChoXacNhanPhatSinh()
                &&daMoRong.getChiPhiDuKien().compareTo(themHienTai.getChiPhiDuKien().add(giaTram))==0,
                "Thêm đợt ngay trong chỉnh sửa xác nhận giá và giữ đợt cũ");
        var tuy12=new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",chot11,1,DichVu.PhamVi.RANG,
                Set.of(12),null,Map.of(12,chot11),null,null);
        var thayRang=new KeHoachDieuTriBUS.DichVuChinhSua(buoiSua.getFirst().maBuoi(),"DV023",tuy12);
        var daSua=kh.chinhSuaDaXacNhan(pSua,daMoRong,List.of(thayRang));
        var donViSauSua=kham.layDonViCuaBuoi(pSua);
        can(daSua.getChiPhiDuKien().compareTo(daMoRong.getChiPhiDuKien())==0
                        &&donViSauSua.stream().anyMatch(u->u.rang()==12)&&donViSauSua.stream().noneMatch(u->u.rang()==11),
                "Sửa phạm vi chưa làm cập nhật đúng răng của buổi, giữ nguyên tổng khi giá bằng nhau");
        var ketQuaSua = donViSauSua.stream().collect(java.util.stream.Collectors.toMap(
                DonViDieuTri::ma,u->DonViDieuTri.KetQua.DANG_LAM));
        kham.chotLuot(pSua,kt,false,kham.xemTruoc(pSua,kt,false,ketQuaSua));
        can(!kh.dichVuDuocSua(pSua,daSua.getMaKHDT()).contains(buoiSua.getFirst().maBuoi()+":DV023"),
                "Dịch vụ đã thực hiện một phần bị khóa sau khi chốt phiếu");
    }

    private void theoDoiBuoiDieuTri()throws Exception {
        ketNoi.setAutoCommit(true);
        var sql=Files.readString(Path.of("database/19_THEO_DOI_BUOI_DIEU_TRI.sql"),StandardCharsets.UTF_8);
        lenh(sql);lenh(sql);lenh("SET NOCOUNT OFF; SET XACT_ABORT OFF;");
        var hom=ngay.plusDays(50);
        for(int i=0;i<3;i++)lenh("INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam) VALUES"
                +"('PC-TD-"+i+"','NV023','PK01','"+hom.plusDays(i)+"','13:30','23:00','CHIEU')");
        var clock=dongHo(hom,LocalTime.of(15,0));
        var ns=phien("NV023",ChucVu.NHA_SI);
        var tiep=new TiepNhanBUS(leTan,clock);
        var kham=new KhamBenhBUS(ns,clock);
        var kh=new KeHoachDieuTriBUS(ns,clock);
        var thu=new ThuNganBUS(leTan);
        var note=new KhamBenhBUS.BanNhap(0,"","","");
        String so="0900000619";
        String p1=tiep.tiepNhan(null,"PC-TD-0",benhNhan(so),"Điều trị răng").getMaPhieuKham();
        kham.batDauKham(p1);
        lenh("INSERT dbo.GiaDichVuNhomRang(maDV,nhom,donGia,dangApDung,capNhatLuc) VALUES('DV023','TIEN_HAM',900000,1,SYSDATETIME())");
        var td=new BuoiDieuTri.TheoDoi("Kiểm tra sau điều trị tủy",
                List.of(new BuoiDieuTri.ThamChieu("DV023",35,"Điều trị tủy")),null);
        var dv1=new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",new BigDecimal("900000"),1,
                DichVu.PhamVi.RANG,Set.of(35),null);
        var dv2=new DongBaoGiaDieuTri("DV18TRAM","Trám răng","Răng",new BigDecimal("350000"),1,
                DichVu.PhamVi.RANG,Set.of(35),null);
        var d=new DotDieuTri();d.setTen("Điều trị và phục hồi");d.setSoBuoiDuKien(3);d.setBaoGia(List.of(dv1,dv2));
        d.setCacBuoi(List.of(
                new BuoiDieuTri("Điều trị tủy",null,List.of("DV023"),90,hom,null,null,true),
                new BuoiDieuTri(null,null,2,"Kiểm tra trước phục hồi",null,List.of(),15,hom.plusDays(1),null,null,false,
                        null,null,null,null,null,null,null,List.of(),td),
                new BuoiDieuTri(null,null,3,"Kiểm tra và trám",null,List.of("DV18TRAM"),30,hom.plusDays(2),null,null,false,
                        null,null,null,null,null,null,null,List.of(new BuoiDieuTri.PhamVi("DV18TRAM",35,false)),td)));
        var plan=new KeHoachDieuTri();plan.setTen("Theo dõi điều trị răng 35");plan.setBatDau(hom);plan.setCacDot(List.of(d));
        var saved=kh.luuBaoGia(p1,plan,true,false);
        var units=kham.layDonViCuaBuoi(p1);
        can(units.size()==1&&units.getFirst().rang()==35&&units.getFirst().maBuoiDuKien()==null
                &&units.getFirst().soTien().compareTo(new BigDecimal("900000"))==0,"19 chỉ tải dịch vụ buổi đầu và lấy giá tiền hàm, không cần mốc hoàn thành");
        var kq1=Map.of(units.getFirst().ma(),DonViDieuTri.KetQua.HOAN_THANH);
        kham.chotLuot(p1,note,false,kham.xemTruoc(p1,note,false,kq1));
        var h1=thu.lapHoaDon(p1);
        thu.thanhToan(h1.getMaHD(),PhuongThucThanhToan.TIEN_MAT,h1.tinhTongTien());
        var hienTai=kh.lay(p1).stream().filter(x->x.getMaKHDT().equals(saved.getMaKHDT())).findFirst().orElseThrow();
        var doi=new KeHoachDieuTri(hienTai);
        var sua=new DotDieuTri(hienTai.getCacDot().getFirst());
        var ds=new ArrayList<>(sua.getCacBuoi());
        var b2=ds.get(1);
        var b3=ds.get(2);
        var dx=new DeXuatTaiKhamBUS(leTan,clock);
        String dxGoc=dx.danhSach().stream().filter(x->b2.maBuoi().equals(x.maBuoi())).findFirst().orElseThrow().maDX();
        ds.set(1,new BuoiDieuTri(b2.maBuoi(),b2.maDot(),2,"Kiểm tra và trám",null,List.of("DV18TRAM"),30,b2.tuNgay(),
                null,null,false,null,null,null,null,null,null,b2.trangThaiYeuCau(),b3.phamVi(),td));
        ds.set(2,new BuoiDieuTri(b3.maBuoi(),b3.maDot(),3,"Kiểm tra sau phục hồi",null,List.of(),15,b3.tuNgay(),
                null,null,false,null,null,null,null,null,null,b3.trangThaiYeuCau(),List.of(),td));
        ds.add(new BuoiDieuTri(null,null,4,"Theo dõi sau đợt",null,List.of(),15,null,null,null,false,
                null,null,null,null,null,null,null,List.of(),td));
        sua.setCacBuoi(ds);doi.setCacDot(List.of(sua));
        var sau=kh.chinhSuaDaXacNhan(p1,doi);
        can(sau.getCacDot().getFirst().getCacBuoi().size()==4&&h1.tinhTongTien().compareTo(new BigDecimal("900000"))==0,
                "19 bổ sung buổi theo dõi trên phác đồ đã thu, giữ chứng từ gốc");
        can(dx.danhSach().stream().anyMatch(x->dxGoc.equals(x.maDX())&&x.dichVu().size()==1
                &&x.dichVu().getFirst().getMaDV().equals("DV18TRAM")),"19 đổi loại và phân bổ buổi, giữ mã yêu cầu chờ đặt");
        for(int i=1;i<3;i++){
            var buoi=sau.getCacDot().getFirst().getCacBuoi().get(i);
            var goi=dx.danhSach().stream().filter(x->buoi.maBuoi().equals(x.maBuoi())).findFirst().orElseThrow();
            var lich=lich(so,"15:00");lich.setNgayHen(hom.plusDays(i));lich.setMaDX(goi.maDX());lich.setDichVuDuKien(goi.dichVu());
            String ca="PC-TD-"+i;
            tiep.luuLich(lich,ca);
            var trongCa=dongHo(hom.plusDays(i),LocalTime.of(15,5));
            var tiepMoi=new TiepNhanBUS(leTan,trongCa);
            var nsMoi=new KhamBenhBUS(ns,trongCa);
            var p=tiepMoi.tiepNhan(lich.getMaLH(),ca,benhNhan(so),goi.lyDo()).getMaPhieuKham();
            nsMoi.batDauKham(p);
            var dv=nsMoi.layDonViCuaBuoi(p);
            can((i==1?dv.size()==1&&dv.getFirst().maDV().equals("DV18TRAM"):dv.isEmpty())
                    &&nsMoi.layBuoiCuaPhieu(p).theoDoi().thamChieu().size()==1,"19 tiếp nhận đúng buổi theo dõi "+i);
            var kq=dv.isEmpty()?Map.<String,DonViDieuTri.KetQua>of():Map.of(dv.getFirst().ma(),DonViDieuTri.KetQua.HOAN_THANH);
            var noiDung=new BuoiDieuTri.KetQuaTheoDoi(i==1,"Ghi nhận kết quả mẫu");
            var truoc=nsMoi.xemTruoc(p,note,false,kq,noiDung);
            nsMoi.chotLuot(p,note,false,truoc);
            can(nsMoi.layBuoiCuaPhieu(p).theoDoi().ketQua().equals(noiDung),"19 lưu kết quả theo dõi cùng phiếu "+i);
            if(i==1)can(thu.lapHoaDon(p).tinhTongTien().compareTo(new BigDecimal("350000"))==0,"19 buổi kết hợp chỉ thu trám răng");
            else {
                biChan(()->thu.lapHoaDon(p),"19 buổi kiểm tra 0 đ không lập hóa đơn");
                can(!nsMoi.layBuoiCuaPhieu(p).hoanThanhChuyenMon(),"19 chưa kiểm tra không hoàn thành về chuyên môn");
            }
        }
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
                +"('PC-WIZARD','NV023','PK01','"+ngayKham+"','13:30','23:00','CHIEU')");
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
        can(dem("SELECT COUNT(*) FROM dbo.BuoiDieuTri WHERE maPhieuKham='"+p+"'")==0
                        &&dem("SELECT COUNT(*) FROM dbo.KhoanThuKeHoach WHERE maKHDT='"+nhap.getMaKHDT()+"'")==0,
                "16 lưu nháp không tạo khoản thu hoặc gắn phiếu hiện tại");
        var catalog=new DichVuBUS(quanLy);
        var dichVu=catalog.layDanhSach().stream().filter(x->"DV023".equals(x.getMaDV())).findFirst().orElseThrow();
        var gia=new EnumMap<NhomRang,BigDecimal>(NhomRang.class);
        gia.putAll(dichVu.getGiaNhom());
        gia.put(NhomRang.NANH,new BigDecimal("1100000"));dichVu.setGiaNhom(gia);catalog.luu(dichVu);
        var daGui=bus.luuBaoGia(p,nhap,true,false);
        can(daGui.getChiPhiDuKien().compareTo(new BigDecimal("3100000"))==0
                        &&daGui.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&daGui.getLucChotGia()!=null,
                "16 bổ sung giá cho bản nháp và nha sĩ xác nhận ngay");
        biChanNghiepVu(()->bus.luuBaoGia(p,nhap,true,false),"vừa thay đổi","16 gửi lặp bản nháp đã thay đổi bị chặn");
        can(kham.dotCuaLuot(p)==null,"16 bắt đầu lần sau không gắn phiếu hiện tại sau thỏa thuận");
        var ban=new KhamBenhBUS.BanNhap(0,"","","");
        kham.chotLuot(p,ban,false,kham.xemTruoc(p,ban,false));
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
            String sequenceTruoc=chupSequenceNhanVien(that);
            KiemThuSQLPrompt0206 bai = new KiemThuSQLPrompt0206(that);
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
                bai.theoDoiVaXacNhanTrucTiep();
                bai.thuTheoDichVu();
                bai.theoDoiBuoiDieuTri();
            } finally {
                if(!that.getAutoCommit())that.rollback();
                that.setAutoCommit(true);
                DriverManager.deregisterDriver(tam);
                for (Driver d : cu) DriverManager.registerDriver(d);
            }
            can(truoc.equals(chupBangThat(that)), "Các bảng nghiệp vụ thật khớp hash trước/sau");
            can(Objects.equals(sequenceTruoc,chupSequenceNhanVien(that)),"Kiểm thử giữ nguyên sequence cấp mã nhân viên của DB thật");
        }
    }
}
