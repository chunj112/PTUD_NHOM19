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
            "ChiTietPhieuKham", "HoaDon", "ChiTietHoaDon", "ThanhToan", "BoDemTheoNgay", "TinhTrangRang", "ChiTietPhieuKhamRang", "KeHoachDieuTri", "DotDieuTri", "DeXuatTaiKham", "DeXuatTaiKhamDichVu", "KhoanThuKeHoach", "ChiTietHoaDonKeHoach");
    private static final Pattern TEN_BANG = Pattern.compile("\\bdbo\\.(" + String.join("|", BANG) + ")\\b");
    private static int soKiemTra;
    private final Connection ketNoi;
    private final LocalDate ngay = ThoiGian.homNay();
    private final Clock dongHo = Clock.fixed(ThoiGian.homNay().atTime(18, 0)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant(), ZoneId.of("Asia/Ho_Chi_Minh"));
    private final PhienDangNhap leTan = phien("NV002", ChucVu.LE_TAN);
    private final PhienDangNhap nhaSi = phien("NV003", ChucVu.NHA_SI);
    private final PhienDangNhap yTa = phien("NV004", ChucVu.Y_TA);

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
        doi = doi.replace("FROM sys.indexes", "FROM tempdb.sys.indexes");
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
            Map<String, List<String>> truoc = chupBangThat(that);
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
