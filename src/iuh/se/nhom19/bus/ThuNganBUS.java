package iuh.se.nhom19.bus;

import java.sql.*;
import java.io.IOException;
import java.util.*;
import java.math.BigDecimal;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

public class ThuNganBUS {
    public record DongTien(String ten, String nguon, int soLuong, BigDecimal donGia, String viTri) {
        public DongTien(String ten, String nguon, int soLuong, BigDecimal donGia) {
            this(ten, nguon, soLuong, donGia, null);
        }

        public BigDecimal thanhTien() { return donGia.multiply(BigDecimal.valueOf(soLuong)); }
    }
    public record KhoanTheoPhieu(PhieuKham phieu, HoaDon hoaDon, String maGoi, String tenGoi, String tenDot,
            boolean theoDot, boolean choGia, List<DongTien> dongTien) {
        public BigDecimal tong() { return dongTien.stream().map(DongTien::thanhTien).reduce(BigDecimal.ZERO,BigDecimal::add); }
        public boolean daThu() { return hoaDon!=null && hoaDon.getTrangThai()==TrangThaiHoaDon.DA_THANH_TOAN; }
        public String trangThai() {
            return daThu()?"Đã thanh toán":hoaDon!=null?"Chờ thanh toán":choGia?"Chờ chốt giá":"Chưa lập hóa đơn";
        }
        public boolean choThu() { return !daThu()&&!choGia&&tong().signum()>0; }
        public boolean coKhoanPhacDo() {
            return dongTien.stream().anyMatch(d->!"Ngoài phác đồ".equals(d.nguon())&&d.thanhTien().signum()>0);
        }
        public boolean coKhoanRieng() {
            return dongTien.stream().anyMatch(d->"Ngoài phác đồ".equals(d.nguon())&&d.thanhTien().signum()>0);
        }
        public String loai() {
            if(coKhoanPhacDo())return coKhoanRieng()?"Phác đồ + Khám lẻ":"Theo phác đồ";
            return coKhoanRieng()?"Khám lẻ":"Chưa xác định";
        }
    }
    public record ChiTietThu(KhoanTheoPhieu khoan, TaiChinhKeHoachBUS.ChiTietGoi goi,
            ThanhToan thanhToan, List<DeXuatTaiKhamBUS.LichTiepTheo> lichTiepTheo) {
        public ChiTietThu(KhoanTheoPhieu khoan,TaiChinhKeHoachBUS.ChiTietGoi goi,ThanhToan thanhToan){
            this(khoan,goi,thanhToan,List.of());
        }
    }
    private final PhienDangNhap phien;
    private final HoaDonDAO dao = new HoaDonDAO();

    public ThuNganBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<PhieuKham> layChoLap() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return layChoLap(c);
        }
    }

    private List<PhieuKham> layChoLap(Connection c) throws SQLException {
        return layChoLap(c,null);
    }

    static List<PhieuKham> layChoLap(Connection c,java.time.LocalDate ngayKham) throws SQLException {
            boolean coKhoan=GiaoDichDAO.coCot(c,"KhoanThuKeHoach","maKhoanThu");
            List<PhieuKham> ds = coKhoan?new PhieuKhamDAO().layDaKhamChuaHoaDon(c,ngayKham)
                    :new PhieuKhamDAO().layChoLapHoaDon(c).stream().filter(p->ngayKham==null||ngayKham.equals(p.getNgayKham())).toList();
            for (PhieuKham pk : ds)
                pk.setDanhSachDichVu(new ChiTietPhieuKhamDAO().layTheoPhieu(c, pk.getMaPhieuKham()));
            var hopLe=new ArrayList<PhieuKham>();
            var taiChinh=new TaiChinhKeHoachDAO();
            for(var p:ds)if(p.getDanhSachDichVu().stream().anyMatch(d->d.isDaThucHien()
                    && d.getMaKHDTBaoGom()==null && d.tinhThanhTien().signum()>0)
                    || !taiChinh.denHan(c,p,ThoiGian.homNay()).isEmpty()
                    || taiChinh.choChotGia(c,p.getMaPhieuKham()))hopLe.add(p);
            return hopLe;
    }

    public List<KhoanTheoPhieu> danhSachThu() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var theoPhieu=new LinkedHashMap<String,KhoanTheoPhieu>();
            for (var p : layChoLap(c)) theoPhieu.put(p.getMaPhieuKham(),docKhoan(c,p,null));
            for (var h : dao.layDanhSach(c)) theoPhieu.put(h.getMaPhieuKham(),docKhoan(c,h.getPhieuKham(),h));
            var result=new ArrayList<>(theoPhieu.values());
            result.sort(Comparator.comparing((KhoanTheoPhieu x)->x.phieu().getNgayKham()).reversed()
                    .thenComparing(x->x.phieu().getMaPhieuKham(),Comparator.reverseOrder()));
            return result;
        }
    }

    public ChiTietThu chiTietThu(String maPhieu) throws SQLException, IOException {
        try (Connection c=ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var p=new PhieuKhamDAO().timTheoMa(c,maPhieu,false);
            if (p==null||p.getTrangThaiKham()!=TrangThaiKham.DA_KHAM)
                throw new IllegalArgumentException("Chỉ xem khoản thu của phiếu đã khám.");
            p.setDanhSachDichVu(new ChiTietPhieuKhamDAO().layTheoPhieu(c,maPhieu));
            String ma=LenhDAO.doc(c,"SELECT maHD FROM dbo.HoaDon WHERE maPhieuKham=?",r->r.getString(1),maPhieu)
                    .stream().findFirst().orElse(null);
            var h=ma==null?null:dao.tim(c,ma,false);
            var q=docKhoan(c,p,h,true);
            var goi=q.maGoi()==null?null:TaiChinhKeHoachBUS.chiTiet(c,q.maGoi());
            return new ChiTietThu(q,goi,q.daThu()?new ThanhToanDAO().timDaThu(c,ma):null,
                    DeXuatTaiKhamBUS.lichTiepTheo(c,p,q.maGoi()));
        }
    }

    private KhoanTheoPhieu docKhoan(Connection c, PhieuKham p, HoaDon h) throws SQLException {
        return docKhoan(c,p,h,false);
    }

    private KhoanTheoPhieu docKhoan(Connection c,PhieuKham p,HoaDon h,boolean chiTiet)throws SQLException {
        var taiChinh = new TaiChinhKeHoachDAO();
        var lienKet=new DotDieuTriDAO().theoPhieu(c,p.getMaPhieuKham());
        String maGoi=lienKet==null?null:lienKet.maKHDT();
        if(maGoi==null && h!=null && h.getChiTiet().stream().anyMatch(d->d.getMaKhoanThu()!=null))
            maGoi=LenhDAO.doc(c,"""
                SELECT q.maKHDT FROM dbo.KhoanThuKeHoach q JOIN dbo.ChiTietHoaDonKeHoach ct
                  ON ct.maKhoanThu=q.maKhoanThu WHERE ct.maHD=? ORDER BY q.thuTu
                """,r->r.getString(1),h.getMaHD()).stream().findFirst().orElse(null);
        String tenGoi=maGoi==null?null:LenhDAO.doc(c,"SELECT ten FROM dbo.KeHoachDieuTri WHERE maKHDT=?",
                r->r.getString(1),maGoi).stream().findFirst().orElse(null);
        String tenDot=lienKet==null?null:LenhDAO.doc(c,"SELECT ten FROM dbo.DotDieuTri WHERE maDot=?",
                r->r.getString(1),lienKet.maDot()).stream().findFirst().orElse(null);
        String nguon="Ngoài phác đồ";
        var dong=new ArrayList<DongTien>();
        boolean choGia=h==null && taiChinh.choChotGia(c,p.getMaPhieuKham());
        boolean theoDot=choGia;
        if(h==null) {
            var den=taiChinh.denHan(c,p,ThoiGian.homNay());
            theoDot|=!den.isEmpty();
            for(var q:den)dong.add(dongTheoDot(c,q,q.ten(),1,q.soTien(),chiTiet));
            for(var d:p.getDanhSachDichVu()) if(d.isDaThucHien()&&d.getMaKHDTBaoGom()==null&&d.tinhThanhTien().signum()>0)
                dong.add(new DongTien(d.getDichVu().getTenDV(),nguon,d.getSoLuong(),d.getDonGiaApDung(),viTri(d)));
        } else {
            var viTriTheoDong = new HashMap<String, String>();
            for (var d : p.getDanhSachDichVu()) viTriTheoDong.put(d.getMaCTPK(), viTri(d));
            var khoanTheoMa=new HashMap<String,KhoanThuKeHoach>();
            if(chiTiet&&maGoi!=null)for(var q:taiChinh.cacKhoan(c,maGoi))khoanTheoMa.put(q.maKhoanThu(),q);
            for(var d:h.getChiTiet()) {
                theoDot|=d.getMaKhoanThu()!=null;
                if(d.getMaKhoanThu()!=null)dong.add(dongTheoDot(c,khoanTheoMa.get(d.getMaKhoanThu()),d.getTenDichVu(),
                        d.getSoLuong(),d.getDonGiaApDung(),chiTiet));
                else dong.add(new DongTien(d.getTenDichVu(),nguon,d.getSoLuong(),d.getDonGiaApDung(),viTriTheoDong.get(d.getMaCTPK())));
            }
        }
        return new KhoanTheoPhieu(p,h,maGoi,tenGoi,tenDot,theoDot,choGia,List.copyOf(dong));
    }

    private static DongTien dongTheoDot(Connection c,KhoanThuKeHoach q,String ten,int soLuong,BigDecimal gia,
                                       boolean chiTiet)throws SQLException {
        if(q!=null&&q.maDonVi()!=null)return new DongTien(q.ten(),"Thuộc phác đồ",soLuong,gia,q.phamViThu());
        if(q==null||q.maDotDieuTri()==null||!chiTiet)return new DongTien(ten,"Khoản theo đợt",soLuong,gia);
        Integer thuTu=LenhDAO.doc(c,"SELECT thuTu FROM dbo.DotDieuTri WHERE maDot=?",r->r.getInt(1),q.maDotDieuTri())
                .stream().findFirst().orElse(null);
        var baoGia=KeHoachDieuTriDAO.coBaoGia(c)?new KeHoachDieuTriDAO().baoGiaDot(c,q.maDotDieuTri()):List.<DongBaoGiaDieuTri>of();
        String viTri=String.join(" · ",baoGia.stream().map(DongBaoGiaDieuTri::hienThiPhamVi).filter(Objects::nonNull).distinct().toList());
        return new DongTien(ten,thuTu==null?"Khoản theo đợt":"Phác đồ · Đợt "+thuTu,soLuong,gia,viTri);
    }

    private static String viTri(ChiTietPhieuKham d) {
        if (d.getRang().isEmpty()) return d.getPhamViHam();
        return "Răng " + String.join(", ", d.getRang().stream().sorted().map(String::valueOf).toList());
    }

    public List<HoaDon> layHoaDon() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return dao.layDanhSach(c);
        }
    }

    public HoaDon lapHoaDon(String maPhieu) throws SQLException, IOException { return lapHoaDon(maPhieu,List.of()); }

    public HoaDon lapHoaDon(String maPhieu,List<String> khoanChon) throws SQLException, IOException {
        if(khoanChon==null || new HashSet<>(khoanChon).size()!=khoanChon.size())throw new IllegalArgumentException("Khoản thu không được trùng.");
        final List<String> cacMa=List.copyOf(khoanChon);
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                String maNV = QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                PhieuKhamDAO pkDAO = new PhieuKhamDAO();
                PhieuKham pk = pkDAO.timTheoMa(c, maPhieu, true);
                if (pk == null || pk.getTrangThaiKham() != TrangThaiKham.DA_KHAM)
                    throw new IllegalArgumentException("Chỉ lập hóa đơn từ phiếu đã khám.");
                if (pkDAO.coHoaDon(c, maPhieu))
                    throw new IllegalArgumentException("Phiếu đã có hóa đơn; không lập lại.");
                List<ChiTietPhieuKham> ds = new ChiTietPhieuKhamDAO().layTheoPhieu(c, maPhieu);
                ds.removeIf(ct -> !ct.isDaThucHien() || ct.getMaKHDTBaoGom()!=null || ct.tinhThanhTien().signum()<=0);
                var taiChinh = new TaiChinhKeHoachDAO();
                if (taiChinh.choChotGia(c,maPhieu))
                    throw new IllegalArgumentException("Chờ chốt giá và đủ phân bổ của phác đồ trước khi lập hóa đơn.");
                var denHan=taiChinh.denHan(c,pk,ThoiGian.homNay());
                if(!denHan.stream().map(KhoanThuKeHoach::maKhoanThu).toList().containsAll(cacMa))throw new IllegalArgumentException("Khoản thu chưa đến hạn, sai lần khám hoặc đã có hóa đơn. Tải lại.");
                var ghiKhoan = GiaoDichDAO.coDotNhieuLuot(c) ? denHan.stream().map(KhoanThuKeHoach::maKhoanThu).toList() : cacMa;
                if (!cacMa.isEmpty() && !new HashSet<>(cacMa).equals(new HashSet<>(ghiKhoan)))
                    throw new IllegalArgumentException("Lập cùng tất cả các khoản đến hạn của lượt để tránh bỏ sót.");
                if (ds.isEmpty() && ghiKhoan.isEmpty())
                    throw new IllegalArgumentException("Phiếu không có khoản phải thu.");
                HoaDon h = new HoaDon();
                h.setMaHD("HD" + maPhieu.substring(2));
                h.setMaPhieuKham(maPhieu);
                h.setBenhNhan(pk.getBenhNhan());
                NhanVien nv = new NhanVien();
                nv.setMaNV(maNV);
                h.setNhanVienLap(nv);
                h.setNgayLap(ThoiGian.bayGio());
                h.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
                for (ChiTietPhieuKham ct : ds) {
                    ChiTietHoaDon d = new ChiTietHoaDon();
                    d.setMaCTHD("DH" + UUID.randomUUID().toString().replace("-", "").substring(0, 18));
                    d.setMaHD(h.getMaHD());
                    d.setMaCTPK(ct.getMaCTPK());
                    d.setTenDichVu(ct.getDichVu().getTenDV());
                    d.setSoLuong(ct.getSoLuong());
                    d.setDonGiaApDung(ct.getDonGiaApDung());
                    ThoiGian.kiemTraTien(d.tinhThanhTien());
                    h.getChiTiet().add(d);
                }
                for(var q:denHan)if(ghiKhoan.contains(q.maKhoanThu())){
                    ChiTietHoaDon d=new ChiTietHoaDon();d.setMaCTHD("DH"+UUID.randomUUID().toString().replace("-", "").substring(0,18));d.setMaHD(h.getMaHD());d.setMaKhoanThu(q.maKhoanThu());
                    String ten=q.phamViThu()==null?q.ten():q.ten()+" · "+q.phamViThu();
                    d.setTenDichVu(ten.substring(0,Math.min(150,ten.length())));
                    d.setSoLuong(1);d.setDonGiaApDung(q.soTien());h.getChiTiet().add(d);
                }
                ThoiGian.kiemTraTien(h.tinhTongTien());
                dao.them(c, h);
                c.commit();
                return h;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Đọc hóa đơn và phiếu khám liên kết để xuất đủ lễ tân, nha sĩ và chẩn đoán. */
    public HoaDon layHoaDon(String maHD) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            HoaDon hoaDon = dao.tim(c, maHD, false);
            if (hoaDon == null)
                throw new IllegalArgumentException("Hóa đơn không còn tồn tại.");
            PhieuKham phieu = new PhieuKhamDAO().timTheoMa(c, hoaDon.getMaPhieuKham(), false);
            if (phieu == null)
                throw new IllegalArgumentException("Không tìm thấy phiếu khám của hóa đơn.");
            hoaDon.setPhieuKham(phieu);
            return hoaDon;
        }
    }

    public void thanhToan(String maHD, PhuongThucThanhToan phuongThuc, BigDecimal tienNhan)
            throws SQLException, IOException {
        if (phuongThuc == null)
            throw new IllegalArgumentException("Chọn phương thức thanh toán.");
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                HoaDon h = dao.tim(c, maHD, true);
                if (h == null || h.getTrangThai() != TrangThaiHoaDon.CHUA_THANH_TOAN)
                    throw new IllegalArgumentException("Hóa đơn đã thanh toán hoặc không còn tồn tại.");
                BigDecimal tong = h.tinhTongTien();
                ThoiGian.kiemTraTien(tong);
                ThoiGian.kiemTraTien(tienNhan);
                if (tienNhan.compareTo(tong) < 0)
                    throw new IllegalArgumentException("Tiền nhận chưa đủ tổng hóa đơn.");
                if (phuongThuc == PhuongThucThanhToan.CHUYEN_KHOAN && tienNhan.compareTo(tong) != 0)
                    throw new IllegalArgumentException("Chuyển khoản phải đúng số tiền hóa đơn.");
                ThanhToan t = new ThanhToan();
                t.setMaThanhToan("TT" + h.getMaHD().substring(2));
                t.setMaHD(maHD);
                t.setNgayThanhToan(ThoiGian.bayGio());
                t.setPhuongThucThanhToan(phuongThuc);
                t.setTrangThaiThanhToan(TrangThaiThanhToan.DA_THANH_TOAN);
                t.setSoTien(tong);
                new ThanhToanDAO().them(c, t);
                dao.danhDauDaThu(c, maHD);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
