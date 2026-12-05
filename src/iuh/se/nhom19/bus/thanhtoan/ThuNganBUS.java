package iuh.se.nhom19.bus.thanhtoan;

import java.sql.*;
import java.io.IOException;
import java.util.*;
import java.math.BigDecimal;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.phacdo.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.phacdo.KhoanThuKeHoach;
import iuh.se.nhom19.entity.thanhtoan.ChiTietHoaDon;
import iuh.se.nhom19.entity.thanhtoan.HoaDon;
import iuh.se.nhom19.entity.thanhtoan.ThanhToan;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.dao.khambenh.ChiTietPhieuKhamDAO;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.dao.phacdo.DonViDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.DotDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.KeHoachDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.TaiChinhKeHoachDAO;
import iuh.se.nhom19.dao.thanhtoan.HoaDonDAO;
import iuh.se.nhom19.dao.thanhtoan.ThanhToanDAO;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.enums.LoaiHoaDon;
import iuh.se.nhom19.entity.enums.PhuongThucThanhToan;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.entity.enums.TrangThaiThanhToan;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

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
    private static final HoaDonDAO dao = new HoaDonDAO();

    public ThuNganBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<PhieuKham> layChoLap() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return layChoLap(c);
        }
    }

    private static List<PhieuKham> layChoLap(Connection c) throws SQLException {
        return layChoLap(c,null);
    }

    public static List<PhieuKham> layChoLap(Connection c,java.time.LocalDate ngayKham) throws SQLException {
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
            var result=new ArrayList<>(danhSachThu(c,false));
            result.sort(Comparator.comparing((KhoanTheoPhieu x)->x.phieu().getNgayKham()).reversed()
                    .thenComparing(x->x.phieu().getMaPhieuKham(),Comparator.reverseOrder()));
            return result;
        }
    }

    public int demChoThu() throws SQLException, IOException {
        try (Connection c=ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var hang=hangChoThu(c);
            return Math.toIntExact(hang.choLap()+hang.conDuNo());
        }
    }

    public record HangChoThu(long choLap,long conDuNo) {}

    public static HangChoThu hangChoThu(Connection c) throws SQLException {
        if(HoaDonDAO.coHoaDonTong(c)){
            return new HangChoThu(new TaiChinhKeHoachDAO().demChoLapHoaDon(c),dao.demConDuNo(c));
        }
        var theoPhieu=danhSachThu(c,true).stream().filter(KhoanTheoPhieu::choThu).toList();
        var theoPhacDo=danhSachPhacDo(c,true).stream().filter(h->h.getConLai().signum()>0).toList();
        long choLap=theoPhieu.stream().filter(x->x.hoaDon()==null).count()
                +theoPhacDo.stream().filter(h->h.getMaHD()==null).count();
        return new HangChoThu(choLap,theoPhieu.size()+theoPhacDo.size()-choLap);
    }

    private static Collection<KhoanTheoPhieu> danhSachThu(Connection c, boolean chuaThuDu) throws SQLException {
        var theoPhieu=new LinkedHashMap<String,KhoanTheoPhieu>();
        for (var p : layChoLap(c)) theoPhieu.put(p.getMaPhieuKham(),docKhoan(c,p,null));
        var hoaDon=chuaThuDu?dao.layChuaThuDu(c,LoaiHoaDon.PHIEU_KHAM):dao.layDanhSach(c,LoaiHoaDon.PHIEU_KHAM);
        for (var h : hoaDon) theoPhieu.put(h.getMaPhieuKham(),docKhoan(c,h.getPhieuKham(),h));
        return theoPhieu.values();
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

    private static KhoanTheoPhieu docKhoan(Connection c, PhieuKham p, HoaDon h) throws SQLException {
        return docKhoan(c,p,h,false);
    }

    private static KhoanTheoPhieu docKhoan(Connection c,PhieuKham p,HoaDon h,boolean chiTiet)throws SQLException {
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
            if (hoaDon.laHoaDonPhacDo()) return hoaDon;
            PhieuKham phieu = new PhieuKhamDAO().timTheoMa(c, hoaDon.getMaPhieuKham(), false);
            if (phieu == null)
                throw new IllegalArgumentException("Không tìm thấy phiếu khám của hóa đơn.");
            hoaDon.setPhieuKham(phieu);
            return hoaDon;
        }
    }

    public record KhoanPhacDo(HoaDon hoaDon, List<ThanhToan> bienNhan, List<HoaDonDAO.DieuChinh> dieuChinh) {}

    public List<HoaDon> danhSachPhacDo() throws SQLException, IOException {
        try (var c=ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            return danhSachPhacDo(c,false);
        }
    }

    private static List<HoaDon> danhSachPhacDo(Connection c, boolean chuaThuDu) throws SQLException {
        if (!HoaDonDAO.coHoaDonTong(c)) return List.of();
        var ds=new ArrayList<>(chuaThuDu?dao.layChuaThuDu(c,LoaiHoaDon.PHAC_DO):dao.layDanhSach(c,LoaiHoaDon.PHAC_DO));
        var choLap=LenhDAO.doc(c,"""
                SELECT k.maKHDT,k.ten,k.maBN,b.hoTen,b.soDienThoai,k.tongGiaTriThoaThuan,
                  k.lucChotGia
                FROM dbo.KeHoachDieuTri k JOIN dbo.BenhNhan b ON b.maBN=k.maBN
                WHERE k.thuTheoHoaDonTong=1 AND k.tongGiaTriThoaThuan>0
                  AND k.trangThai IN ('DANG_THUC_HIEN','TAM_DUNG','HOAN_THANH')
                  AND NOT EXISTS(SELECT 1 FROM dbo.HoaDon h WHERE h.maKHDT=k.maKHDT)
                ORDER BY k.lucChotGia DESC,k.maKHDT
                """,r->{
            var h=new HoaDon();
            h.setLoaiHoaDon(LoaiHoaDon.PHAC_DO);
            h.setMaKHDT(r.getString("maKHDT"));
            h.setTenPhacDo(r.getString("ten"));
            h.setNgayLap(r.getTimestamp("lucChotGia").toLocalDateTime());
            var bn=new BenhNhan();
            bn.setMaBN(r.getString("maBN"));
            bn.setHoTen(r.getString("hoTen"));
            bn.setSoDienThoai(r.getString("soDienThoai"));
            h.setBenhNhan(bn);
            return h;
        });
        for (var h : choLap) {
            h.setChiTiet(dongPhacDo(c,h));
            ds.add(h);
        }
        return ds;
    }

    public KhoanPhacDo chiTietPhacDo(String maHD) throws SQLException, IOException {
        try (var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
                var h=dao.tim(c,maHD,false);
                if (h==null || !h.laHoaDonPhacDo()) throw new IllegalArgumentException("Hóa đơn phác đồ không còn tồn tại.");
                var ketQua=new KhoanPhacDo(h,new ThanhToanDAO().layDaThu(c,maHD),dao.lichSuDieuChinh(c,maHD));
                c.commit();
                return ketQua;
            } catch (SQLException|RuntimeException e) { c.rollback(); throw e; }
        }
    }

    public HoaDon lapHoaDonPhacDo(String maKHDT) throws SQLException, IOException {
        return lapHoaDonPhacDo(maKHDT,null);
    }

    public HoaDon lapHoaDonPhacDo(String maKHDT,BigDecimal tongDaXem) throws SQLException, IOException {
        try (var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                String nv=QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
                if (!HoaDonDAO.thuTheoHoaDonTong(c,maKHDT))
                    throw new IllegalArgumentException("Phác đồ này không dùng hóa đơn tổng.");
                String maHD=dao.maHoaDonPhacDo(c,maKHDT);
                if (maHD!=null) {
                    var h=dao.tim(c,maHD,true);
                    c.commit();
                    return h;
                }
                var h=LenhDAO.doc(c,"""
                        SELECT k.ten,k.maBN,b.hoTen,b.soDienThoai FROM dbo.KeHoachDieuTri k
                        JOIN dbo.BenhNhan b ON b.maBN=k.maBN
                        WHERE k.maKHDT=? AND k.lucChotGia IS NOT NULL AND k.tongGiaTriThoaThuan>0
                          AND k.trangThai IN ('DANG_THUC_HIEN','TAM_DUNG','HOAN_THANH')
                        """,r->{
                    var hoaDon=new HoaDon();
                    hoaDon.setTenPhacDo(r.getString("ten"));
                    var bn=new BenhNhan();
                    bn.setMaBN(r.getString("maBN"));
                    bn.setHoTen(r.getString("hoTen"));
                    bn.setSoDienThoai(r.getString("soDienThoai"));
                    hoaDon.setBenhNhan(bn);
                    return hoaDon;
                },maKHDT).stream().findFirst().orElseThrow(()->new IllegalArgumentException("Phác đồ cần được xác nhận và có giá hợp lệ."));
                h.setMaHD(taoMaNgan("HD"));
                h.setMaKHDT(maKHDT);
                h.setLoaiHoaDon(LoaiHoaDon.PHAC_DO);
                h.setNgayLap(ThoiGian.bayGio());
                var lap=new NhanVien();
                lap.setMaNV(nv);
                h.setNhanVienLap(lap);
                h.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
                h.setChiTiet(dongPhacDo(c,h));
                kiemTraGiaPhacDo(c,maKHDT,h.tinhTongTien());
                if(tongDaXem!=null&&tongDaXem.compareTo(h.tinhTongTien())!=0)
                    throw new IllegalArgumentException("Giá phác đồ vừa thay đổi. Tải lại danh sách và kiểm tra giá mới.");
                dao.them(c,h);
                c.commit();
                return h;
            } catch (SQLException|RuntimeException e) { c.rollback(); throw e; }
        }
    }

    private static String taoMaNgan(String tienTo) {
        return tienTo+UUID.randomUUID().toString().replace("-","").substring(0,18);
    }

    private static List<ChiTietHoaDon> dongPhacDo(Connection c,HoaDon h) throws SQLException {
        return new DonViDieuTriDAO().theoPhacDo(c,h.getMaKHDT()).stream()
                .filter(d->d.soTien().signum()>0).map(d->{
            var ct=new ChiTietHoaDon();
            ct.setMaCTHD(h.getMaHD()==null?null:taoMaNgan("DH"));
            ct.setMaHD(h.getMaHD());
            ct.setMaDonViNguon(d.ma());
            ct.setTenDichVu(d.ten());
            ct.setPhamVi(d.viTri());
            ct.setSoLuong(1);
            ct.setDonGiaApDung(d.soTien());
            return ct;
        }).toList();
    }

    private static void kiemTraGiaPhacDo(Connection c,String maKHDT,BigDecimal tong) throws SQLException {
        ThoiGian.kiemTraTien(tong);
        var gia=LenhDAO.doc(c,"SELECT tongGiaTriThoaThuan FROM dbo.KeHoachDieuTri WHERE maKHDT=?",
                r->r.getBigDecimal(1),maKHDT).stream().findFirst().orElse(BigDecimal.ZERO);
        if (tong.signum()<=0 || tong.compareTo(gia)!=0)
            throw new IllegalArgumentException("Chi tiết dịch vụ cần khớp giá chốt dương của phác đồ.");
    }

    public static void dongBoHoaDonPhacDo(Connection c,String maKHDT,String maNV,String lyDo,java.time.LocalDateTime luc)
            throws SQLException {
        var dao=new HoaDonDAO();
        String ma=dao.maHoaDonPhacDo(c,maKHDT);
        if (ma==null) return;
        var h=dao.tim(c,ma,true);
        var moi=dongPhacDo(c,h);
        var sau=moi.stream().map(ChiTietHoaDon::tinhThanhTien).reduce(BigDecimal.ZERO,BigDecimal::add);
        kiemTraGiaPhacDo(c,maKHDT,sau);
        var cuTheoMa=new HashMap<String,ChiTietHoaDon>();
        var moiTheoMa=new HashMap<String,ChiTietHoaDon>();
        h.getChiTiet().forEach(d->cuTheoMa.put(d.getMaDonViNguon(),d));
        moi.forEach(d->moiTheoMa.put(d.getMaDonViNguon(),d));
        var bo=h.getChiTiet().stream().filter(d->!cungGia(d,moiTheoMa.get(d.getMaDonViNguon()))).toList();
        var them=moi.stream().filter(d->!cungGia(d,cuTheoMa.get(d.getMaDonViNguon()))).toList();
        if (bo.isEmpty() && them.isEmpty()) return;
        lyDo=kiemTraGhiChu(lyDo,1000,"Lý do điều chỉnh");
        if (lyDo==null) throw new IllegalArgumentException("Nhập lý do điều chỉnh hóa đơn phác đồ.");
        if (sau.compareTo(h.getDaThu())<0)
            throw new IllegalArgumentException("Giá sau điều chỉnh thấp hơn tiền đã thu. Giữ nguyên hóa đơn và phác đồ.");
        String dc="DCHD"+UUID.randomUUID().toString().replace("-","");
        dao.themDieuChinh(c,dc,h,sau,lyDo,maNV,luc,bo,them);
        dao.capNhatTrangThai(c,ma,trangThaiThu(sau,h.getDaThu()));
    }

    private static boolean cungGia(ChiTietHoaDon a,ChiTietHoaDon b) {
        return b!=null && a.getSoLuong()==b.getSoLuong()
                && a.getDonGiaApDung().compareTo(b.getDonGiaApDung())==0
                && Objects.equals(a.getTenDichVu(),b.getTenDichVu()) && Objects.equals(a.getPhamVi(),b.getPhamVi());
    }

    static TrangThaiHoaDon trangThaiThu(BigDecimal tong,BigDecimal daThu) {
        if (daThu.signum()==0) return TrangThaiHoaDon.CHUA_THANH_TOAN;
        return daThu.compareTo(tong)==0?TrangThaiHoaDon.DA_THANH_TOAN:TrangThaiHoaDon.THANH_TOAN_MOT_PHAN;
    }

    public void thanhToan(String maHD, PhuongThucThanhToan phuongThuc, BigDecimal tienNhan)
            throws SQLException, IOException {
        thanhToan(maHD,phuongThuc,tienNhan,UUID.randomUUID());
    }

    public ThanhToan thanhToan(String maHD,PhuongThucThanhToan phuongThuc,BigDecimal tienNhan,UUID maYeuCau)
            throws SQLException,IOException {
        return thu(maHD,phuongThuc,tienNhan,null,null,maYeuCau,false,null);
    }

    public ThanhToan thuPhacDo(String maHD, PhuongThucThanhToan phuongThuc, BigDecimal soTien,
                              String thamChieu,String ghiChu,UUID maYeuCau) throws SQLException, IOException {
        return thuPhacDo(maHD,phuongThuc,soTien,thamChieu,ghiChu,maYeuCau,null);
    }

    public ThanhToan thuPhacDo(String maHD,PhuongThucThanhToan phuongThuc,BigDecimal soTien,
                               String thamChieu,String ghiChu,UUID maYeuCau,BigDecimal soDuDaXem) throws SQLException,IOException {
        return thu(maHD,phuongThuc,soTien,thamChieu,ghiChu,maYeuCau,true,soDuDaXem);
    }

    public static final class SoDuThayDoi extends IllegalArgumentException {
        private final BigDecimal tong;
        private final BigDecimal daThu;

        SoDuThayDoi(BigDecimal tong,BigDecimal daThu) {
            super("Số dư thay đổi. Kiểm tra số tiền và xác nhận lại.");
            this.tong=tong;
            this.daThu=daThu;
        }

        public BigDecimal tong(){return tong;}
        public BigDecimal daThu(){return daThu;}
    }

    private ThanhToan thu(String maHD,PhuongThucThanhToan phuongThuc,BigDecimal tienNhan,
                          String thamChieu,String ghiChu,UUID maYeuCau,boolean phacDo,BigDecimal soDuDaXem) throws SQLException, IOException {
        if (phuongThuc==null || maYeuCau==null) throw new IllegalArgumentException("Chọn phương thức và xác nhận thanh toán.");
        ThoiGian.kiemTraTien(tienNhan);
        if (tienNhan.signum()<=0 || tienNhan.stripTrailingZeros().scale()>0)
            throw new IllegalArgumentException("Số tiền thu phải là số VND nguyên dương.");
        thamChieu=kiemTraGhiChu(thamChieu,100,"Mã tham chiếu");
        ghiChu=kiemTraGhiChu(ghiChu,1000,"Ghi chú");
        try (var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                String nv=QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
                var h=dao.tim(c,maHD,true);
                if (h==null || h.laHoaDonPhacDo()!=phacDo) throw new IllegalArgumentException("Hóa đơn không còn tồn tại hoặc sai nguồn thu.");
                var ttDAO=new ThanhToanDAO();
                BigDecimal tong=h.tinhTongTien();
                BigDecimal thu=phacDo?tienNhan:tong;
                var daGhi=ttDAO.theoYeuCau(c,maYeuCau.toString());
                if (daGhi!=null) {
                    if (!maHD.equals(daGhi.getMaHD()) || daGhi.getPhuongThucThanhToan()!=phuongThuc
                            || daGhi.getSoTien().compareTo(thu)!=0 || !Objects.equals(daGhi.getMaNVXacNhan(),nv)
                            || !Objects.equals(daGhi.getMaGiaoDich(),thamChieu) || !Objects.equals(daGhi.getGhiChu(),ghiChu))
                        throw new IllegalArgumentException("Mã yêu cầu đã được dùng với giao dịch khác.");
                    c.commit();
                    return daGhi;
                }
                BigDecimal daThu=ttDAO.tongDaThu(c,maHD);
                if(soDuDaXem!=null && soDuDaXem.compareTo(tong.subtract(daThu))!=0)
                    throw new SoDuThayDoi(tong,daThu);
                thu=kiemTraKhoanThu(h.getLoaiHoaDon(),h.getTrangThai(),tong,daThu,tienNhan,phuongThuc);
                var t=new ThanhToan();
                t.setMaThanhToan(taoMaNgan("TT"));
                t.setMaHD(maHD);
                t.setLoaiHoaDon(h.getLoaiHoaDon());
                t.setMaYeuCau(maYeuCau.toString());
                t.setMaNVXacNhan(nv);
                t.setNgayThanhToan(ThoiGian.bayGio());
                t.setPhuongThucThanhToan(phuongThuc);
                t.setTrangThaiThanhToan(TrangThaiThanhToan.DA_THANH_TOAN);
                t.setSoTien(thu);
                t.setMaGiaoDich(thamChieu);
                t.setGhiChu(ghiChu);
                ttDAO.them(c,t);
                dao.capNhatTrangThai(c,maHD,trangThaiThu(tong,daThu.add(thu)));
                c.commit();
                return t;
            } catch (SQLException|RuntimeException e) { c.rollback(); throw e; }
        }
    }

    static BigDecimal kiemTraKhoanThu(LoaiHoaDon loai,TrangThaiHoaDon trangThai,BigDecimal tong,BigDecimal daThu,
                                      BigDecimal tienNhan,PhuongThucThanhToan phuongThuc) {
        ThoiGian.kiemTraTien(tienNhan);
        if(tienNhan.signum()<=0||tienNhan.stripTrailingZeros().scale()>0)
            throw new IllegalArgumentException("Số tiền thu phải là số VND nguyên dương.");
        var conLai=tong.subtract(daThu);
        if(trangThai==TrangThaiHoaDon.DA_THANH_TOAN||conLai.signum()<=0)
            throw new IllegalArgumentException("Hóa đơn đã đủ tiền.");
        if(loai==LoaiHoaDon.PHAC_DO){
            if(tienNhan.compareTo(conLai)>0)
                throw new IllegalArgumentException("Số tiền vượt số dư còn lại. Tải lại khoản thu.");
            return tienNhan;
        }
        if(daThu.signum()!=0 || tienNhan.compareTo(tong)<0
                || phuongThuc==PhuongThucThanhToan.CHUYEN_KHOAN && tienNhan.compareTo(tong)!=0)
            throw new IllegalArgumentException("Thu đủ giá trị hóa đơn lượt khám. Chuyển khoản cần đúng số tiền.");
        return tong;
    }

    private static String kiemTraGhiChu(String v,int max,String nhan) {
        if (v==null || v.isBlank()) return null;
        v=v.strip();
        if (v.length()>max) throw new IllegalArgumentException(nhan+" tối đa "+max+" ký tự.");
        return v;
    }
}
