package iuh.se.nhom19.bus.phacdo;
import java.sql.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.GoiDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.entity.phacdo.KhoanThuKeHoach;
import iuh.se.nhom19.entity.phacdo.SoDuKeHoach;
import iuh.se.nhom19.entity.thanhtoan.HoaDon;
import iuh.se.nhom19.entity.thanhtoan.ThanhToan;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.dao.danhmuc.DichVuDAO;
import iuh.se.nhom19.dao.khambenh.ChiTietPhieuKhamDAO;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.dao.phacdo.BuoiDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.DonViDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.DotDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.GoiDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.KeHoachDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.TaiChinhKeHoachDAO;
import iuh.se.nhom19.dao.thanhtoan.HoaDonDAO;
import iuh.se.nhom19.dao.thanhtoan.ThanhToanDAO;
import iuh.se.nhom19.dao.tiepnhan.BenhNhanDAO;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.enums.TrangThaiDot;
import iuh.se.nhom19.entity.enums.TrangThaiKeHoach;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
public class TaiChinhKeHoachBUS {
    public record PhanBoDot(String maDot, String ten, boolean daHoanThanh, BigDecimal soTien,
            String trangThai, boolean daPhanBo,String tienDo,String lyDo,String phamVi) {
        public PhanBoDot(String maDot, String ten, boolean daHoanThanh, BigDecimal soTien,
                         String trangThai, boolean daPhanBo,String tienDo,String lyDo) {
            this(maDot,ten,daHoanThanh,soTien,trangThai,daPhanBo,tienDo,lyDo,null);
        }
        public PhanBoDot(String maDot,String ten,boolean daHoanThanh,BigDecimal soTien,String trangThai,boolean daPhanBo){
            this(maDot,ten,daHoanThanh,soTien,trangThai,daPhanBo,daHoanThanh?"Hoàn thành":"Chưa thực hiện",null);
        }
    }
    public record ChiTietGoi(SoDuKeHoach tong, List<PhanBoDot> cacDot, BigDecimal denHan, boolean tuVanV4,String dieuTri,
                             boolean thuTheoDichVu, boolean thuTheoHoaDonTong, HoaDon hoaDon,
                             List<ThanhToan> bienNhan, List<HoaDonDAO.DieuChinh> dieuChinh) {
        public ChiTietGoi(SoDuKeHoach tong,List<PhanBoDot> cacDot,BigDecimal denHan,boolean tuVanV4,String dieuTri,
                          boolean thuTheoDichVu){
            this(tong,cacDot,denHan,tuVanV4,dieuTri,thuTheoDichVu,false,null,List.of(),List.of());
        }
        public ChiTietGoi(SoDuKeHoach tong,List<PhanBoDot> cacDot,BigDecimal denHan,boolean tuVanV4,String dieuTri){
            this(tong,cacDot,denHan,tuVanV4,dieuTri,false);
        }
        public ChiTietGoi(SoDuKeHoach tong,List<PhanBoDot> cacDot,BigDecimal denHan,boolean tuVanV4) {
            this(tong,cacDot,denHan,tuVanV4,null);
        }
        public ChiTietGoi(SoDuKeHoach tong, List<PhanBoDot> cacDot, BigDecimal denHan) {
            this(tong,cacDot,denHan,false);
        }
        public String trangThaiThanhToan(){
            if(thuTheoHoaDonTong)return hoaDon==null
                    ?(tong.giaThoaThuan()==null?"Chưa xác nhận chi phí":"Chưa lập hóa đơn")
                    :hoaDon.getTrangThai().toString();
            return tong.trangThaiThanhToan(denHan);
        }
    }
    public record HoSoTuVan(KeHoachDieuTri phacDo,GoiDieuTri goi,BigDecimal giaApDung,
                           List<String> dichVuBaoGom,Map<String,String> tenDichVu) {
        public List<DotDieuTri> cacDotTuVan() {
            var phatSinh=phacDo.getCacDot().stream().filter(DotDieuTri::isChoXacNhanPhatSinh).toList();
            return phatSinh.isEmpty()?phacDo.getCacDot():phatSinh;
        }
    }
    private final PhienDangNhap phien;
    private final TaiChinhKeHoachDAO dao=new TaiChinhKeHoachDAO();
    public TaiChinhKeHoachBUS(PhienDangNhap phien){
        this.phien=phien;
    }

    public List<KeHoachDieuTriDAO.HangTuVan> choTuVan() throws SQLException,IOException {
        try (var c=ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            return new KeHoachDieuTriDAO().layChoTuVan(c);
        }
    }

    public HoSoTuVan moTuVan(String ma) throws SQLException,IOException {
        try (var c=ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var h=docTuVan(c,ma);
            canDaDuyet(h);
            return h;
        }
    }

    private static void canDaDuyet(HoSoTuVan h){
        if(h.phacDo().isChoDuyetNgoaiLe())
            throw new IllegalArgumentException("Báo giá ngoại lệ đang chờ Quản lý phê duyệt.");
    }

    public List<KeHoachDieuTriDAO.HangTuVan> choDuyetGia() throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.NHAN_VIEN_QUAN_LY);
            return new KeHoachDieuTriDAO().layChoTuVan(c,true);
        }
    }

    public HoSoTuVan moDuyetGia(String ma)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.NHAN_VIEN_QUAN_LY);
            var h=docTuVan(c,ma);
            if(!h.phacDo().isChoDuyetNgoaiLe())throw new IllegalArgumentException("Báo giá không còn chờ duyệt.");
            return h;
        }
    }

    public void duyetNgoaiLe(String ma,LocalDateTime phienBan)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                String nv=QuyenBUS.kiemTra(c,phien,ChucVu.NHAN_VIEN_QUAN_LY);
                var k=docTuVan(c,ma).phacDo();
                if(!k.isChoDuyetNgoaiLe()||!Objects.equals(k.getCapNhat(),phienBan)
                        ||!Set.of(TrangThaiKeHoach.NHAP,TrangThaiKeHoach.DANG_THUC_HIEN,TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI).contains(k.getTrangThai()))
                    throw new IllegalArgumentException("Báo giá vừa thay đổi. Tải lại danh sách.");
                LocalDateTime luc=ThoiGian.bayGio();
                if(!luc.isAfter(k.getCapNhat()))luc=k.getCapNhat().plusNanos(100);
                if(!new KeHoachDieuTriDAO().duyetNgoaiLe(c,ma,nv,luc))
                    throw new IllegalArgumentException("Báo giá vừa được xử lý.");
                c.commit();
            } catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    private HoSoTuVan docTuVan(Connection c,String ma) throws SQLException {
        KeHoachDieuTriDAO.canThoaThuan(c);
        var phacDoDAO=new KeHoachDieuTriDAO();
        String bn=LenhDAO.doc(c,"SELECT maBN FROM dbo.KeHoachDieuTri WHERE maKHDT=?",r->r.getString(1),ma)
                .stream().findFirst().orElseThrow(()->new IllegalArgumentException("Phác đồ không tồn tại."));
        var k=phacDoDAO.lay(c,bn).stream().filter(x->ma.equals(x.getMaKHDT())).findFirst().orElseThrow();
        if(k.isTinhTheoDonVi()) {
            var phatSinh=k.getCacDot().stream().filter(DotDieuTri::isChoXacNhanPhatSinh).findFirst();
            if(k.getTrangThai()!=TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI&&!k.isChoDuyetNgoaiLe()&&k.getLucChotGia()==null)
                throw new IllegalArgumentException("Phác đồ chưa được chuyển tư vấn hoặc đã hủy.");
            return new HoSoTuVan(k,null,phatSinh.map(DotDieuTri::getChiPhiDuKien).orElse(k.getChiPhiDuKien()),
                    List.of(),Map.of());
        }
        if (k.getMaGoiDieuTri()==null
                ||k.getTrangThai()!=TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI&&k.getLucChotGia()==null)
            throw new IllegalArgumentException("Phác đồ chưa được chuyển tư vấn hoặc đã hủy.");
        var g=new GoiDieuTriDAO().tim(c,k.getMaGoiDieuTri());
        var gia=k.getChiPhiDuKien();
        if (k.getLucChotGia()!=null) {
            gia=dao.soDu(c,bn).stream().filter(x->ma.equals(x.maKHDT())).findFirst().orElseThrow().giaThoaThuan();
        } else if (gia==null&&g!=null&&g.dangApDung()) {
            gia=g.gia();
        }
        Map<String,String> ten=new HashMap<>();
        for (var dv:new DichVuDAO().layTatCa(c)) ten.put(dv.getMaDV(),dv.getTenDV());
        return new HoSoTuVan(k,g,gia,phacDoDAO.dichVuTrongGoi(c,ma),Map.copyOf(ten));
    }

    public HoSoTuVan luuTuVan(String ma,LocalDateTime phienBan,BigDecimal giaDaXem,boolean dongY,
                              String ghiChu,Map<String,BigDecimal> nhap,boolean xacNhan)
            throws SQLException,IOException {
        if (ghiChu!=null&&ghiChu.length()>2000)
            throw new IllegalArgumentException("Ghi chú thỏa thuận tối đa 2.000 ký tự.");
        var phanBo=new LinkedHashMap<>(nhap);
        try (var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                String nv=QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
                if(KeHoachDieuTriDAO.coBaoGia(c))throw new SecurityException("Nha sĩ phụ trách xác nhận phác đồ.");
                var h=docTuVan(c,ma);
                canDaDuyet(h);
                var k=h.phacDo();
                var cacDot=h.cacDotTuVan();
                boolean phatSinh=k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&k.isTinhTheoDonVi()
                        &&cacDot.size()==1&&cacDot.getFirst().isChoXacNhanPhatSinh();
                if ((!phatSinh&&k.getTrangThai()!=TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI)
                        ||!Objects.equals(k.getCapNhat(),phienBan))
                    throw new IllegalArgumentException("Phác đồ vừa thay đổi. Mở lại trước khi lưu.");
                var gia=h.giaApDung();
                if (cacDot.isEmpty()||!phanBo.keySet().equals(cacDot.stream().map(DotDieuTri::getMaDot)
                        .collect(java.util.stream.Collectors.toSet())))
                    throw new IllegalArgumentException("Nhập phân bổ đúng các đợt của phác đồ.");
                if(k.isTinhTheoDonVi()&&!xacNhan)
                    throw new IllegalArgumentException("Báo giá theo đơn vị được lưu khi xác nhận thỏa thuận.");
                if(k.isTinhTheoDonVi()&&cacDot.stream().anyMatch(d->phanBo.get(d.getMaDot())==null
                        ||phanBo.get(d.getMaDot()).compareTo(d.getChiPhiDuKien())!=0))
                    throw new IllegalArgumentException("Khoản từng đợt phải khớp báo giá đã gửi.");
                BigDecimal tong=BigDecimal.ZERO;
                for (var tien:phanBo.values()) {
                    if (tien==null) continue;
                    ThoiGian.kiemTraTien(tien);
                    if (tien.signum()<=0||tien.stripTrailingZeros().scale()>0)
                        throw new IllegalArgumentException("Mỗi khoản đề xuất phải là số VND nguyên dương.");
                    tong=tong.add(tien);
                }
                if (xacNhan) {
                    if (gia==null) throw new IllegalArgumentException("Chờ Quản lý duyệt giá trước khi xác nhận.");
                    if (giaDaXem==null||gia.compareTo(giaDaXem)!=0)
                        throw new IllegalArgumentException("Báo giá vừa thay đổi. Mở lại để tư vấn.");
                    if (!dongY) throw new IllegalArgumentException("Chọn Bệnh nhân đồng ý trước khi xác nhận.");
                    if (phanBo.values().stream().anyMatch(Objects::isNull)||tong.compareTo(gia)!=0)
                        throw new IllegalArgumentException("Tổng phân bổ phải bằng giá đã chốt và đủ mọi đợt.");
                    for (var d:cacDot)
                        dao.themKhoan(c,new KhoanThuKeHoach("KT"+UUID.randomUUID().toString().replace("-",""),
                                ma,d.getMaDot(),d.getThuTu(),d.getTen().substring(0,Math.min(150,d.getTen().length())),
                                phanBo.get(d.getMaDot()),ThoiGian.homNay(),null,null,null));
                }
                var luc=LocalDateTime.now(ThoiGian.layDongHo());
                luc=luc.withNano(luc.getNano()/100*100);
                if (!luc.isAfter(k.getCapNhat())) luc=k.getCapNhat().plusNanos(100);
                var keHoachDAO=new KeHoachDieuTriDAO();
                if(phatSinh)keHoachDAO.xacNhanPhatSinh(c,cacDot.getFirst(),nv,luc,ghiChu);
                else keHoachDAO.luuTuVan(c,ma,dongY,ghiChu,nv,luc,xacNhan?gia:null,phanBo);
                if(xacNhan&&!phatSinh){
                    ganBuoiKhoiTao(c,k);
                    if(GiaoDichDAO.coDotNhieuLuot(c))new ChiTietPhieuKhamDAO().boDongChiDinhDaXacNhan(c,k.getMaKHDT());
                }
                var out=docTuVan(c,ma);
                c.commit();
                return out;
            } catch (SQLException|RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void ganBuoiKhoiTao(Connection c,KeHoachDieuTri k)throws SQLException{
        var buoi=k.getCacDot().stream().flatMap(d->d.getCacBuoi().stream())
                .filter(BuoiDieuTri::ganPhieuKhoiTao).findFirst().orElse(null);
        if(buoi==null||k.getMaPhieuKhamKhoiTao()==null)return;
        var dotDAO=new DotDieuTriDAO();
        var p=new PhieuKhamDAO().timTheoMa(c,k.getMaPhieuKhamKhoiTao(),true);
        if(p==null||p.getTrangThaiKham()!=TrangThaiKham.DANG_KHAM||dotDAO.theoPhieu(c,p.getMaPhieuKham())!=null)
            return; // Phiếu đã chốt hoặc được dùng cho một đợt khác. Nha sĩ chọn buổi khi khám.
        dotDAO.ganPhieu(c,dotDAO.tim(c,buoi.maDot()),p.getMaPhieuKham());
        new BuoiDieuTriDAO().ganPhieu(c,buoi.maBuoi(),p.getMaPhieuKham());
        new ChiTietPhieuKhamDAO().ganDongDaLam(c,p.getMaPhieuKham(),k.getMaKHDT(),buoi.maDot());
    }
    public record TomTatTraCuu(SoDuKeHoach soDu, String trangThai, long buoiXong, int soBuoi) {}
    public record BuoiTraCuu(String ten, LocalDate ngay, int phut, String tienDo, String trangThaiLich) {}
    public record DotTraCuu(String ten, String trangThai, List<BuoiTraCuu> cacBuoi) {}
    public record HoaDonTraCuu(String ma, BigDecimal giaTri, BigDecimal daThu, BigDecimal conLai,
                               String trangThai, BigDecimal tongHoaDon, List<ThanhToan> giaoDich) {
        public boolean hoaDonGop(){return tongHoaDon.compareTo(giaTri)!=0;}
    }
    public record ChiTietTraCuu(TomTatTraCuu tomTat, String nhaSi, BigDecimal denHan,
                                List<DotTraCuu> cacDot, List<HoaDonTraCuu> hoaDon) {}

    public List<TomTatTraCuu> traCuuTheoBenhNhan(String maBN) throws SQLException, IOException {
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var soDu=new HashMap<String,SoDuKeHoach>();
            for(var du:dao.soDu(c,maBN))soDu.put(du.maKHDT(),du);
            return new KeHoachDieuTriDAO().lay(c,maBN).stream()
                    .filter(k->soDu.containsKey(k.getMaKHDT()))
                    .map(k->tomTatTraCuu(k,soDu.get(k.getMaKHDT()))).toList();
        }
    }

    public ChiTietTraCuu traCuuChiTiet(String maBN,String ma) throws SQLException, IOException {
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var k=new KeHoachDieuTriDAO().lay(c,maBN).stream().filter(x->x.getMaKHDT().equals(ma))
                    .findFirst().orElseThrow(()->new IllegalArgumentException("Phác đồ không thuộc bệnh nhân đã chọn."));
            var g=chiTiet(c,ma);
            var dsHoaDon=hoaDonTraCuu(c,g);
            String nhaSi=LenhDAO.doc(c,"SELECT hoTen FROM dbo.NhanVien WHERE maNV=?",r->r.getString(1),k.getMaNhaSiLap())
                    .stream().findFirst().orElse(k.getMaNhaSiLap());
            var dot=k.getCacDot().stream().map(d->new DotTraCuu(d.getTen(),d.getTrangThai().toString(),
                    d.getCacBuoi().stream().map(b->new BuoiTraCuu(b.ten(),b.ngayHen()==null?b.tuNgay():b.ngayHen(),
                            b.thoiLuong(),b.tenTrangThaiKham(),b.tenTrangThaiLich())).toList())).toList();
            BigDecimal denHan=g.tong().thuTheoHoaDonTong()
                    ?dsHoaDon.stream().filter(h->h.ma().equals(g.tong().maHoaDon())).findFirst()
                            .map(HoaDonTraCuu::conLai).orElse(null):g.denHan();
            return new ChiTietTraCuu(tomTatTraCuu(k,g.tong()),nhaSi,denHan,dot,dsHoaDon);
        }
    }

    private static TomTatTraCuu tomTatTraCuu(KeHoachDieuTri k,SoDuKeHoach soDu){
        var buoi=k.getCacDot().stream().filter(d->d.getTrangThai()!=TrangThaiDot.BO_QUA)
                .flatMap(d->d.getCacBuoi().stream()).toList();
        return new TomTatTraCuu(soDu,k.getTrangThai().toString(),
                buoi.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count(),buoi.size());
    }

    private List<HoaDonTraCuu> hoaDonTraCuu(Connection c,ChiTietGoi goi) throws SQLException {
        var hdDAO=new HoaDonDAO();
        var ttDAO=new ThanhToanDAO();
        var tong=goi.tong();
        var ketQua=new ArrayList<HoaDonTraCuu>();
        if(tong.thuTheoHoaDonTong()&&tong.maHoaDon()!=null){
            var hd=goi.hoaDon()==null?hdDAO.tim(c,tong.maHoaDon(),false):goi.hoaDon();
            if(hd!=null){
                var bienNhan=goi.hoaDon()==null?ttDAO.layDaThu(c,hd.getMaHD()):goi.bienNhan();
                var giaTri=hd.tinhTongTien();
                ketQua.add(new HoaDonTraCuu(hd.getMaHD(),giaTri,hd.getDaThu(),hd.getConLai(),
                        hd.getTrangThai().toString(),giaTri,bienNhan));
            }
        }
        var cacMa=dao.cacKhoan(c,tong.maKHDT()).stream()
                .filter(q->q.maHD()!=null&&!q.maHD().equals(tong.maHoaDon()))
                .collect(java.util.stream.Collectors.groupingBy(KhoanThuKeHoach::maHD,LinkedHashMap::new,
                        java.util.stream.Collectors.mapping(KhoanThuKeHoach::maKhoanThu,java.util.stream.Collectors.toSet())));
        for(var muc:cacMa.entrySet()){
            var hd=hdDAO.tim(c,muc.getKey(),false);
            if(hd==null)continue;
            var bienNhan=ttDAO.layDaThu(c,hd.getMaHD());
            var giaTri=hd.getChiTiet().stream().filter(d->muc.getValue().contains(d.getMaKhoanThu()))
                    .map(d->d.getDonGiaApDung()).reduce(BigDecimal.ZERO,BigDecimal::add);
            var daThu=hd.getTrangThai()==TrangThaiHoaDon.DA_THANH_TOAN&&!bienNhan.isEmpty()?giaTri:BigDecimal.ZERO;
            ketQua.add(new HoaDonTraCuu(hd.getMaHD(),giaTri,daThu,giaTri.subtract(daThu),hd.getTrangThai().toString(),
                    hd.tinhTongTien(),bienNhan));
        }
        return List.copyOf(ketQua);
    }

    public List<SoDuKeHoach> theoSDT(String so)throws SQLException,IOException {
        if(so==null||!so.matches("0[0-9]{9}"))throw new IllegalArgumentException("Tìm phác đồ bằng đúng SĐT bệnh nhân.");
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var b=new BenhNhanDAO().timTheoSDT(c,so);
            return b==null?List.of():dao.soDu(c,b.getMaBN());
        }
    }
    public List<SoDuKeHoach> theoPhieu(String ma)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            var p=new KhamBenhBUS(phien).kiemTraPhieu(c,ma,false);
            return dao.soDu(c,p.getBenhNhan().getMaBN());
        }
    }
    private void quyenKeHoach(Connection c,String so,String ma)throws SQLException {
        QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
        if(so==null||!so.matches("0[0-9]{9}"))throw new IllegalArgumentException("Nhập SĐT.");
        var b=new BenhNhanDAO().timTheoSDT(c,so);
        if(b==null||dao.soDu(c,b.getMaBN()).stream().noneMatch(k->k.maKHDT().equals(ma)))throw new IllegalArgumentException("Kế hoạch không thuộc hồ sơ đang tra cứu.");
    }
    public List<KhoanThuKeHoach> cacKhoan(String so,String ma)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            quyenKeHoach(c,so,ma);
            return dao.cacKhoan(c,ma);
        }
    }
    public void chotGia(String so,String ma,BigDecimal gia)throws SQLException,IOException {
        ThoiGian.kiemTraTien(gia);
        if(gia.signum()<=0||gia.stripTrailingZeros().scale()>0)throw new IllegalArgumentException("Giá gói là số nguyên VND lớn hơn 0.");
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                if (GiaoDichDAO.coDotNhieuLuot(c)) throw new IllegalArgumentException("Chốt giá cùng toàn bộ phân bổ từng đợt.");
                quyenKeHoach(c,so,ma);
                String nv=QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
                dao.chotGia(c,ma,gia,nv);
                c.commit();
            }
            catch(SQLException|RuntimeException e){
                c.rollback();
                throw e;
            }
        }
    }
    public static void kiemTraPhanBo(BigDecimal gia,BigDecimal daPhanBo,BigDecimal them){
        ThoiGian.kiemTraTien(them);
        if(gia==null||them.signum()<=0||them.stripTrailingZeros().scale()>0||daPhanBo.add(them).compareTo(gia)>0)throw new IllegalArgumentException("Khoản thu phải là VND nguyên dương và tổng phân bổ không vượt giá thỏa thuận.");
    }
    public void themKhoan(String so,KhoanThuKeHoach q)throws SQLException,IOException {
        if(q.ten()==null||q.ten().isBlank()||q.ten().length()>150||q.thuTu()<1||q.ngayDuKien()==null||q.ghiChu()!=null&&q.ghiChu().length()>2000)throw new IllegalArgumentException("Nhập tên khoản, thứ tự dương, ngày và ghi chú hợp lệ.");
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                if (GiaoDichDAO.coDotNhieuLuot(c)) throw new IllegalArgumentException("Phân bổ trong giao dịch chốt giá.");
                quyenKeHoach(c,so,q.maKHDT());
                var du=dao.soDu(c,new BenhNhanDAO().timTheoSDT(c,so).getMaBN()).stream().filter(k->k.maKHDT().equals(q.maKHDT())).findFirst().orElseThrow();
                kiemTraPhanBo(du.giaThoaThuan(),du.daPhanBo(),q.soTien());
                if(!"DANG_THUC_HIEN".equals(dao.trangThaiKeHoach(c,q.maKHDT())))throw new IllegalArgumentException("Kế hoạch không đang thực hiện.");
                if(q.maDotDieuTri()!=null){
                    var d=new DotDieuTriDAO().tim(c,q.maDotDieuTri());
                    if(d==null||!d.maKHDT().equals(q.maKHDT())||d.trangThaiDot().equals("BO_QUA"))throw new IllegalArgumentException("Đợt thu không thuộc kế hoạch hoặc đã bỏ qua.");
                }
                dao.themKhoan(c,new KhoanThuKeHoach("KT"+UUID.randomUUID().toString().replace("-",""),q.maKHDT(),q.maDotDieuTri(),q.thuTu(),q.ten(),q.soTien(),q.ngayDuKien(),q.ghiChu(),null,null));
                c.commit();
            }
            catch(SQLException|RuntimeException e){
                c.rollback();
                throw e;
            }
        }
    }
    public List<KhoanThuKeHoach> denHan(String ma)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var p=new PhieuKhamDAO().timTheoMa(c,ma,false);
            if(p==null||p.getTrangThaiKham()!=TrangThaiKham.DA_KHAM)throw new IllegalArgumentException("Chọn phiếu đã khám.");
            return dao.denHan(c,p,ThoiGian.homNay());
        }
    }

    public ChiTietGoi chiTiet(String so, String ma) throws SQLException, IOException {
        try (var c = ConnectDB.layKetNoi()) {
            quyenKeHoach(c,so,ma);
            return chiTiet(c,ma);
        }
    }

    public ChiTietGoi chiTietTheoPhieu(String maPhieu, String ma) throws SQLException, IOException {
        try (var c = ConnectDB.layKetNoi()) {
            var p = new KhamBenhBUS(phien).kiemTraPhieu(c,maPhieu,false);
            var k = new KeHoachDieuTriDAO().lay(c,p.getBenhNhan().getMaBN()).stream()
                    .filter(x -> x.getMaKHDT().equals(ma)).findFirst().orElseThrow(SecurityException::new);
            return chiTiet(c,k.getMaKHDT());
        }
    }

    public static ChiTietGoi chiTiet(Connection c, String ma) throws SQLException {
        var taiChinh = new TaiChinhKeHoachDAO();
        String bn = LenhDAO.doc(c,"SELECT maBN FROM dbo.KeHoachDieuTri WHERE maKHDT=?",r->r.getString(1),ma)
                .stream().findFirst().orElseThrow();
        var soDu = taiChinh.soDu(c,bn).stream().filter(x -> x.maKHDT().equals(ma)).findFirst().orElseThrow();
        boolean hoaDonTong=HoaDonDAO.thuTheoHoaDonTong(c,ma);
        if(DonViDieuTriDAO.thuTheoDichVu(c,ma)){
            List<PhanBoDot> dichVu=new java.util.ArrayList<>();
            BigDecimal denHan=BigDecimal.ZERO;
            for(var d:new DonViDieuTriDAO().theoPhacDo(c,ma)){
                String tt,lyDo=null;
                if(d.soTien().signum()==0)tt="Đã bao gồm";
                else if(hoaDonTong)tt="Thu trên hóa đơn phác đồ";
                else if("DA_THANH_TOAN".equals(d.trangThaiHoaDon()))tt="Đã thanh toán";
                else if(d.daHoanThanh()){tt="Chờ thanh toán";denHan=denHan.add(d.soTien());}
                else{
                    tt="Chưa đủ điều kiện thu";
                    lyDo=d.daCoKetQua()?"Dịch vụ đang thực hiện":"Dịch vụ chưa thực hiện";
                }
                String tienDo=d.daHoanThanh()?"Hoàn thành":d.daCoKetQua()?"Đang thực hiện":"Chưa thực hiện";
                dichVu.add(new PhanBoDot(d.maDot(),d.tenKemPhamVi(),d.daHoanThanh(),d.soTien(),tt,true,tienDo,lyDo,d.viTri()));
            }
            var hdDAO=new HoaDonDAO();
            var maHD=hoaDonTong?hdDAO.maHoaDonPhacDo(c,ma):null;
            var h=maHD==null?null:hdDAO.tim(c,maHD,false);
            var bienNhan=h==null?List.<ThanhToan>of():new ThanhToanDAO().layDaThu(c,maHD);
            var dieuChinh=h==null?List.<HoaDonDAO.DieuChinh>of():hdDAO.lichSuDieuChinh(c,maHD);
            return new ChiTietGoi(soDu,List.copyOf(dichVu),denHan,true,
                    TrangThaiKeHoach.valueOf(taiChinh.trangThaiKeHoach(c,ma)).toString(),true,hoaDonTong,h,bienNhan,dieuChinh);
        }
        var khoan = taiChinh.cacKhoan(c,ma);
        List<PhanBoDot> cacDot = new java.util.ArrayList<>();
        BigDecimal denHan = BigDecimal.ZERO;
        boolean du = GiaoDichDAO.coDotNhieuLuot(c) && taiChinh.phanBoDayDu(c,ma);
        for (var d : new KeHoachDieuTriDAO().layDot(c,ma)) {
            var q = khoan.stream().filter(x->d.getMaDot().equals(x.maDotDieuTri())).findFirst().orElse(null);
            boolean daXong = d.getTrangThai()==TrangThaiDot.HOAN_THANH;
            boolean baoGom=q==null&&du&&d.getChiPhiDuKien()!=null&&d.getChiPhiDuKien().signum()==0;
            String tt="Chưa đủ điều kiện thu", lyDo=null;
            long soBuoiXong=d.getCacBuoi().stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
            if(q!=null&&"DA_THANH_TOAN".equals(q.trangThaiHoaDon()))tt="Đã thanh toán";
            else if(q!=null&&q.maHD()!=null){tt="Chờ thanh toán";lyDo="Hóa đơn "+q.maHD();}
            else if(d.getTrangThai()==TrangThaiDot.BO_QUA)tt="Bỏ qua";
            else if(d.isChoXacNhanPhatSinh()||soDu.giaThoaThuan()==null)lyDo="Chưa xác nhận chi phí";
            else if(baoGom)tt="Đã bao gồm";
            else if(!daXong)lyDo=soBuoiXong<d.getCacBuoi().size()?"Đợt còn buổi chưa hoàn thành":"Nha sĩ chưa xác nhận hoàn thành đợt";
            else if(!taiChinh.coPhieuChotDot(c,d.getMaDot(),d.getMaPhieuKhamThucHien()))lyDo="Phiếu chốt đợt chưa hoàn tất hoặc thiếu liên kết";
            else if(q==null||!du)lyDo="Thiếu khoản thu đã phân bổ. Cần đối soát.";
            else tt="Chờ thanh toán";
            if(q!=null&&"Chờ thanh toán".equals(tt))denHan=denHan.add(q.soTien());
            String tienDo=switch(d.getTrangThai()){
                case CHUA_LEN_LICH,DA_LEN_LICH -> "Chưa thực hiện";
                default -> d.getTrangThai().toString();
            };
            if(!d.getCacBuoi().isEmpty())tienDo+=" · "+soBuoiXong+"/"+d.getCacBuoi().size()+" buổi";
            cacDot.add(new PhanBoDot(d.getMaDot(),d.getTen(),daXong,baoGom?BigDecimal.ZERO:q==null?null:q.soTien(),
                    tt,q!=null||baoGom,tienDo,lyDo));
        }
        boolean tuVanV4=quaManTuVan(c,ma);
        return new ChiTietGoi(soDu,List.copyOf(cacDot),denHan,tuVanV4,
                TrangThaiKeHoach.valueOf(taiChinh.trangThaiKeHoach(c,ma)).toString());
    }

    private static boolean quaManTuVan(Connection c,String ma) throws SQLException {
        if(!KeHoachDieuTriDAO.coThoaThuan(c))return false;
        String dk=KeHoachDieuTriDAO.coBaoGia(c)?" OR tinhTheoDonVi=1":"";
        return !LenhDAO.doc(c,"SELECT maKHDT FROM dbo.KeHoachDieuTri WHERE maKHDT=? AND (maGoiDieuTri IS NOT NULL"+dk+")",
                r->r.getString(1),ma).isEmpty();
    }

    public void chotGiaVaPhanBo(String so, String ma, BigDecimal gia, java.util.Map<String,BigDecimal> phanBo)
            throws SQLException, IOException {
        if (gia == null || gia.signum()<=0 || gia.stripTrailingZeros().scale()>0)
            throw new IllegalArgumentException("Giá gói là số nguyên VND lớn hơn 0.");
        ThoiGian.kiemTraTien(gia);
        try (var c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                GiaoDichDAO.canDotNhieuLuot(c);
                quyenKeHoach(c,so,ma);
                if(KeHoachDieuTriDAO.coBaoGia(c))throw new SecurityException("Nha sĩ phụ trách xác nhận và phân bổ chi phí.");
                if(quaManTuVan(c,ma))
                    throw new IllegalArgumentException("Nha sĩ phụ trách xác nhận báo giá.");
                var ds = new KeHoachDieuTriDAO().layDot(c,ma).stream().filter(d->d.getTrangThai()!=TrangThaiDot.BO_QUA).toList();
                if (ds.isEmpty() || !phanBo.keySet().equals(ds.stream().map(DotDieuTri::getMaDot)
                        .collect(java.util.stream.Collectors.toSet())))
                    throw new IllegalArgumentException("Phân bổ đúng tất cả đợt còn hiệu lực.");
                BigDecimal tong = BigDecimal.ZERO;
                for (var t : phanBo.values()) {
                    kiemTraPhanBo(gia,tong,t);
                    tong = tong.add(t);
                }
                if (tong.compareTo(gia)!=0) throw new IllegalArgumentException("Tổng phân bổ phải bằng giá thỏa thuận.");
                var hienTai = chiTiet(c,ma).tong();
                var cu = dao.cacKhoan(c,ma);
                var daGan = new java.util.HashSet<String>();
                for (var q : cu) {
                    BigDecimal t = phanBo.get(q.maDotDieuTri());
                    if (t == null || !daGan.add(q.maDotDieuTri()) || t.compareTo(q.soTien()) != 0)
                        throw new IllegalArgumentException("Khoản thu cũ cần đối chiếu riêng. Số đã phân bổ chỉ đọc.");
                }
                if (hienTai.giaThoaThuan()==null)
                    dao.chotGiaTheoDot(c,ma,gia,QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN));
                else if (hienTai.giaThoaThuan().compareTo(gia)!=0 || daGan.size()==ds.size())
                    throw new IllegalArgumentException("Giá đã chốt chỉ đọc.");
                int stt = cu.stream().mapToInt(KhoanThuKeHoach::thuTu).max().orElse(0);
                for (var d : ds) if (!daGan.contains(d.getMaDot()))
                    dao.themKhoan(c,new KhoanThuKeHoach("KT"+UUID.randomUUID().toString().replace("-",""),
                            ma,d.getMaDot(),++stt,d.getTen(),phanBo.get(d.getMaDot()),ThoiGian.homNay(),null,null,null));
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
