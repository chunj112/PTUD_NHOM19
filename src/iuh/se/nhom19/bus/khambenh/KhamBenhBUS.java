package iuh.se.nhom19.bus.khambenh;

import java.util.ArrayList;

import iuh.se.nhom19.entity.enums.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.*;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import java.util.UUID;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.hosobenhan.HoSoBenhAn;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DonViDieuTri;
import iuh.se.nhom19.entity.phacdo.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.entity.phacdo.SoDuKeHoach;
import iuh.se.nhom19.entity.thanhtoan.HoaDon;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.dao.danhmuc.DichVuDAO;
import iuh.se.nhom19.dao.hosobenhan.HoSoBenhAnDAO;
import iuh.se.nhom19.dao.hosobenhan.SoDoRangDAO;
import iuh.se.nhom19.dao.khambenh.ChiTietPhieuKhamDAO;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.dao.lichhen.DeXuatTaiKhamDAO;
import iuh.se.nhom19.dao.lichhen.LichHenDAO;
import iuh.se.nhom19.dao.nhansu.PhanCongDAO;
import iuh.se.nhom19.dao.phacdo.BuoiDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.DonViDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.DotDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.KeHoachDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.TaiChinhKeHoachDAO;
import iuh.se.nhom19.dao.thanhtoan.HoaDonDAO;
import iuh.se.nhom19.bus.hosobenhan.SoDoRangBUS;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.entity.enums.TrangThaiDot;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;
import iuh.se.nhom19.entity.enums.TrangThaiKeHoach;
import iuh.se.nhom19.entity.enums.TrangThaiKham;

public class KhamBenhBUS {
    public record DichVuThucTe(String maChiTiet, String maDV, int soLuong, String ghiChu, Set<Integer> rang,
            String phamViHam, boolean trongGoi, List<TinhTrangRang> ghiNhan) { }
    public record BanNhap(int phienBan, String lamSan, String nhapTay, String ghiChu) { }
    public record TienDoDot(int daXong,int sauKhiChot,int tong,String lyDoChuaChot,java.math.BigDecimal giaDot){
        public boolean duDieuKien(){return lyDoChuaChot==null;}
    }
    public record KiemTraKham(DotDieuTriDAO.LienKet dot, String chanDoan, java.math.BigDecimal phiRieng,
            java.math.BigDecimal khoanDot, boolean choGia, List<ServiceSnapshot> dichVu, List<TinhTrangRang> rang,TienDoDot tienDo,
            boolean thuTheoDichVu,List<DonViDieuTri> donVi,Map<DonViDieuTri,DonViDieuTri.KetQua> ketQua,
            BuoiDieuTri buoi,BuoiDieuTri.KetQuaTheoDoi theoDoi,boolean thuTheoHoaDonTong) {
        public KiemTraKham(DotDieuTriDAO.LienKet dot,String chanDoan,java.math.BigDecimal phiRieng,java.math.BigDecimal khoanDot,
                           boolean choGia,List<ServiceSnapshot> dichVu,List<TinhTrangRang> rang,TienDoDot tienDo,
                           boolean thuTheoDichVu,List<DonViDieuTri> donVi,Map<DonViDieuTri,DonViDieuTri.KetQua> ketQua,
                           BuoiDieuTri buoi,BuoiDieuTri.KetQuaTheoDoi theoDoi){
            this(dot,chanDoan,phiRieng,khoanDot,choGia,dichVu,rang,tienDo,thuTheoDichVu,donVi,ketQua,buoi,theoDoi,false);
        }
        public KiemTraKham(DotDieuTriDAO.LienKet dot,String chanDoan,java.math.BigDecimal phiRieng,java.math.BigDecimal khoanDot,
                           boolean choGia,List<ServiceSnapshot> dichVu,List<TinhTrangRang> rang,TienDoDot tienDo,
                           boolean thuTheoDichVu,List<DonViDieuTri> donVi,Map<DonViDieuTri,DonViDieuTri.KetQua> ketQua){
            this(dot,chanDoan,phiRieng,khoanDot,choGia,dichVu,rang,tienDo,thuTheoDichVu,donVi,ketQua,null,null);
        }
        public KiemTraKham(DotDieuTriDAO.LienKet dot,String chanDoan,java.math.BigDecimal phiRieng,java.math.BigDecimal khoanDot,
                           boolean choGia,List<ServiceSnapshot> dichVu,List<TinhTrangRang> rang,TienDoDot tienDo){
            this(dot,chanDoan,phiRieng,khoanDot,choGia,dichVu,rang,tienDo,false,List.of(),Map.of());
        }
        public KiemTraKham(DotDieuTriDAO.LienKet dot,String chanDoan,java.math.BigDecimal phiRieng,java.math.BigDecimal khoanDot,
                           boolean choGia,List<ServiceSnapshot> dichVu,List<TinhTrangRang> rang){
            this(dot,chanDoan,phiRieng,khoanDot,choGia,dichVu,rang,null);
        }
    }
    public record ServiceSnapshot(String id, String maDv, String ten, String donVi, int soLuong, java.math.BigDecimal donGia, String goi,
            Set<Integer> rang, String ham, String ghiChu) { }
    public static final String MA_KHAM_RANG = "DV001";
    private final PhienDangNhap phien;
    private final Clock dongHo;
    private final PhieuKhamDAO phieuDAO = new PhieuKhamDAO();
    private final ChiTietPhieuKhamDAO chiTietDAO = new ChiTietPhieuKhamDAO();
    private final DichVuDAO dichVuDAO = new DichVuDAO();
    private final HoSoBenhAnDAO hoSoDAO = new HoSoBenhAnDAO();

    public KhamBenhBUS(PhienDangNhap phien) {
        this(phien, ThoiGian.layDongHo());
    }

    /** Đồng hồ truyền vào để test ranh giới ca, không thay đổi giờ máy. */
    public KhamBenhBUS(PhienDangNhap phien, Clock dongHo) {
        this.phien = phien;
        this.dongHo = dongHo;
    }

    private String maNhaSi() {
        if (phien == null || !phien.daDangNhap() || phien.getTaiKhoan().getNhanVien().getChucVu() != ChucVu.NHA_SI)
            throw new IllegalArgumentException("Chỉ Nha sĩ được thực hiện khám bệnh.");
        return phien.getTaiKhoan().getNhanVien().getMaNV();
    }

    public PhieuKham kiemTraPhieu(Connection ketNoi, String maPhieu, boolean khoa) throws SQLException {
        String maNV = QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
        PhieuKham phieu = phieuDAO.timTheoMa(ketNoi, maPhieu, khoa);
        if (phieu == null || !maNV.equals(phieu.getNhaSi().getMaNV()))
            throw new IllegalArgumentException("Không tìm thấy phiếu thuộc Nha sĩ đang đăng nhập.");
        return phieu;
    }

    public PhieuKham khoaPhieuDangKham(Connection ketNoi, String maPhieu) throws SQLException {
        PhieuKham phieu = kiemTraPhieu(ketNoi, maPhieu, true);
        if (!(phieu.getTrangThaiKham() == TrangThaiKham.DANG_KHAM))
            throw new IllegalArgumentException("Chỉ được sửa phiếu đang khám. Phiếu đã hoàn tất chỉ được xem.");
        if (phieuDAO.coHoaDon(ketNoi, maPhieu))
            throw new IllegalArgumentException("Phiếu đã lập hóa đơn, không được sửa.");
        kiemTraTrongCa(ketNoi,phieu);
        return phieu;
    }

    public PhieuKham layPhieu(String maPhieu) throws IOException, SQLException {
        maNhaSi();
        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
            PhieuKham phieu = kiemTraPhieu(ketNoi, maPhieu, false);
            phieu.setDanhSachDichVu(chiTietDAO.layTheoPhieu(ketNoi, maPhieu));
            return phieu;
        }
    }

    public List<DichVu> layDichVuDangApDung() throws IOException, SQLException {
        maNhaSi();
        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
            return dichVuDAO.layDangApDung(ketNoi);
        }
    }

    public List<KeHoachDieuTri> layPhacDo(String maPhieu) throws IOException,SQLException {
        try (var c=ConnectDB.layKetNoi()) {
            var p=kiemTraPhieu(c,maPhieu,false);
            return new KeHoachDieuTriDAO().lay(c,p.getBenhNhan().getMaBN());
        }
    }

    public List<SoDuKeHoach> laySoDuPhacDo(String maPhieu)throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()){
            var p=kiemTraPhieu(c,maPhieu,false);
            return new TaiChinhKeHoachDAO().soDu(c,p.getBenhNhan().getMaBN());
        }
    }

    public List<DonViDieuTri> layDonViCuaBuoi(String maPhieu)throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()){
            kiemTraPhieu(c,maPhieu,false);
            return new DonViDieuTriDAO().theoPhieu(c,maPhieu);
        }
    }

    public record DuLieuTiepTuc(List<KeHoachDieuTri> phacDo,List<SoDuKeHoach> soDu,
            Map<String,List<DonViDieuTri>> donViTheoBuoi,Map<String,List<DonViDieuTri>> donViTheoPhacDo,
            Map<String,LocalDate> ngayKhamTheoPhieu,LocalDateTime lucKiemTra) {}

    public DuLieuTiepTuc layDuLieuTiepTuc(String maPhieu)throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()){
            var phieu=kiemTraPhieu(c,maPhieu,false);
            String maBN=phieu.getBenhNhan().getMaBN();
            var phacDo=new KeHoachDieuTriDAO().lay(c,maBN).stream()
                    .filter(k->k.getCacDot().stream().anyMatch(d->buoiChoBatDau(k,d)!=null)).toList();
            var donViDAO=new DonViDieuTriDAO();
            var theoBuoi=new java.util.HashMap<String,List<DonViDieuTri>>();
            var theoPhacDo=new java.util.HashMap<String,List<DonViDieuTri>>();
            for(var k:phacDo){
                theoBuoi.putAll(donViDAO.theoCacBuoiPhacDo(c,k.getMaKHDT()));
                theoPhacDo.put(k.getMaKHDT(),donViDAO.theoPhacDo(c,k.getMaKHDT()));
            }
            var ngayKham=new java.util.HashMap<String,LocalDate>();
            LenhDAO.doc(c,"SELECT maPhieuKham,ngayKham FROM dbo.PhieuKham WHERE maBN=?",r->{
                ngayKham.put(r.getString(1),r.getObject(2,LocalDate.class));return true;
            },maBN);
            return new DuLieuTiepTuc(phacDo,new TaiChinhKeHoachDAO().soDu(c,maBN),theoBuoi,theoPhacDo,ngayKham,
                    LocalDateTime.now(dongHo));
        }
    }

    public List<DonViDieuTri> layDonViPhacDo(String maPhieu,String maPhacDo)throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()){
            var p=kiemTraPhieu(c,maPhieu,false);
            boolean thuocBenhNhan=!LenhDAO.doc(c,"SELECT maKHDT FROM dbo.KeHoachDieuTri WHERE maKHDT=? AND maBN=?",
                    r->r.getString(1),maPhacDo,p.getBenhNhan().getMaBN()).isEmpty();
            if(!thuocBenhNhan)throw new SecurityException("Phác đồ không thuộc bệnh nhân.");
            return new DonViDieuTriDAO().theoPhacDo(c,maPhacDo);
        }
    }

    public BuoiDieuTri layBuoiCuaPhieu(String maPhieu)throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()){
            kiemTraPhieu(c,maPhieu,false);
            return new BuoiDieuTriDAO().theoPhieu(c,maPhieu);
        }
    }

    public void hoanDichVu(String maPhieu,String maDonVi,String maBuoiMoi)throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                khoaPhieuDangKham(c,maPhieu);
                var dv=new DonViDieuTriDAO();
                var u=dv.theoPhieu(c,maPhieu).stream().filter(x->x.ma().equals(maDonVi)).findFirst().orElseThrow(
                        ()->new IllegalArgumentException("Dịch vụ không thuộc buổi hiện tại."));
                var buoiDAO=new BuoiDieuTriDAO();
                var b=buoiDAO.theoPhieu(c,maPhieu);
                var moi=buoiDAO.tim(c,maBuoiMoi);
                if(u.daHoanThanh()||b==null||moi==null||!b.maDot().equals(moi.maDot())||moi.thuTu()<=b.thuTu()
                        ||moi.maPhieuKham()!=null||moi.maLH()!=null||moi.trangThaiYeuCau()!=null)
                    throw new IllegalArgumentException("Chọn buổi sau chưa có phiếu, lịch hoặc yêu cầu đặt lịch.");
                var dot=new DotDieuTriDAO().tim(c,b.maDot());
                if(!"DANG_THUC_HIEN".equals(dot.trangThaiKeHoach()))throw new IllegalArgumentException("Phác đồ không đang điều trị.");
                dv.hoanSangBuoi(c,u,b.maBuoi(),moi.maBuoi());
                c.commit();
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    public PhieuKham batDauKham(String maPhieu) throws IOException, SQLException {
        maNhaSi();
        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
            ketNoi.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(ketNoi);
                GiaoDichDAO.canLuocDoMoi(ketNoi);
                QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
                PhieuKham phieu = kiemTraPhieu(ketNoi, maPhieu, true);
                kiemTraTrongCa(ketNoi, phieu);
                if (phieuDAO.dangKhamKhac(ketNoi, maNhaSi(), maPhieu))
                    throw new IllegalArgumentException("Nha sĩ đang khám một bệnh nhân khác. Hãy tiếp tục phiếu đó.");
                if (!(phieu.getTrangThaiKham() == TrangThaiKham.CHO_KHAM))
                    throw new IllegalArgumentException("Phiếu đã được bắt đầu. Chọn Tiếp tục khám hoặc Xem phiếu.");
                if (phieuDAO.coHoaDon(ketNoi, maPhieu))
                    throw new IllegalArgumentException("Phiếu đã có hóa đơn.");
                phieuDAO.batDau(ketNoi, maPhieu, maNhaSi(), LocalDateTime.now(dongHo));
                DeXuatTaiKhamBUS.kham(ketNoi,phieu,false);
                phieu.setTrangThaiKham(TrangThaiKham.DANG_KHAM);
                phieu.setThoiDiemBatDau(LocalDateTime.now(dongHo).withNano(0));
                phieu.setDanhSachDichVu(chiTietDAO.layTheoPhieu(ketNoi, maPhieu));
                ketNoi.commit();
                return phieu;
            } catch (SQLException | RuntimeException loi) {
                ketNoi.rollback();
                throw loi;
            }
        }
    }

    private String taoMaChiTiet() {
        // Mã kỹ thuật nội bộ, không hiển thị thay tên dịch vụ trên GUI; PK SQL vẫn
        // chống trùng.
        return "CT" + UUID.randomUUID().toString().replace("-", "").substring(0, 18);
    }

    public List<ChiTietPhieuKham> luuDichVu(String maPhieu, String maCTPK, String maDV, int soLuong, String ghiChu)
            throws IOException, SQLException {
        return luuDichVu(maPhieu,maCTPK,maDV,soLuong,ghiChu,null);
    }

    public List<ChiTietPhieuKham> luuDichVu(String maPhieu,String maCTPK,String maDV,int soLuong,String ghiChu,java.util.Set<Integer> rang)
            throws IOException,SQLException {
        return luuDichVu(maPhieu,maCTPK,maDV,soLuong,ghiChu,rang,null,null,null);
    }

    public List<ChiTietPhieuKham> luuDichVuThucTe(String maPhieu, DichVuThucTe dv) throws IOException, SQLException {
        return luuDichVuThucTe(maPhieu,dv,null,null);
    }

    public List<ChiTietPhieuKham> luuDichVuThucTe(String maPhieu,DichVuThucTe dv,String maDot,String maBuoi)
            throws IOException,SQLException {
        if(maDot!=null&&(!dv.trongGoi()||maBuoi==null))throw new IllegalArgumentException("Chọn đúng buổi để ghi dịch vụ thuộc phác đồ.");
        return luuDichVu(maPhieu,dv.maChiTiet(),dv.maDV(),dv.soLuong(),dv.ghiChu(),dv.rang(),dv,maDot,maBuoi);
    }

    private List<ChiTietPhieuKham> luuDichVu(String maPhieu,String maCTPK,String maDV,int soLuong,String ghiChu,
            java.util.Set<Integer> rang,DichVuThucTe thucTe,String maDot,String maBuoi) throws IOException,SQLException {
        maNhaSi();
        final java.util.Set<Integer> lienKet=rang==null?null:java.util.Set.copyOf(rang);
        if(lienKet!=null && lienKet.stream().anyMatch(f->!TinhTrangRang.hopLe(f)))throw new IllegalArgumentException("Răng FDI không hợp lệ.");
        if (thucTe == null && soLuong <= 0)
            throw new IllegalArgumentException("Số lượng phải là số nguyên lớn hơn 0.");
        kiemTraDoDai(ghiChu, 2000, "Ghi chú dịch vụ");
        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
            ketNoi.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(ketNoi);
                GiaoDichDAO.canLuocDoMoi(ketNoi);
                QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
                PhieuKham phieu = khoaPhieuDangKham(ketNoi, maPhieu);
                if(maDot!=null)ganDot(ketNoi,phieu,maDot,maBuoi);
                if (thucTe == null && GiaoDichDAO.coDotNhieuLuot(ketNoi))
                    throw new IllegalArgumentException("Dùng luồng dịch vụ thực tế để ghi phạm vi và nguồn tính phí.");
                List<ChiTietPhieuKham> daLuu = chiTietDAO.layTheoPhieu(ketNoi, maPhieu);
                ChiTietPhieuKham cu = null;
                for (ChiTietPhieuKham dong : daLuu) {
                    if (dong.getMaCTPK().equals(maCTPK))
                        cu = dong;
                }
                if (maCTPK != null && cu == null)
                    throw new IllegalArgumentException("Dịch vụ không thuộc phiếu đang khám.");
                if (thucTe == null && cu != null && MA_KHAM_RANG.equals(cu.getDichVu().getMaDV())
                        && (!MA_KHAM_RANG.equals(maDV) || soLuong != 1))
                    throw new IllegalArgumentException("Giữ dịch vụ Khám răng cơ bản với số lượng 1.");
                if (MA_KHAM_RANG.equals(maDV) && soLuong != 1)
                    throw new IllegalArgumentException("Khám răng cơ bản có số lượng 1.");
                DichVu dichVu = dichVuDAO.timTheoMa(ketNoi, maDV);
                boolean cungDichVu = cu != null && cu.getDichVu().getMaDV().equals(maDV);
                if(thucTe!=null&&cu!=null&&cu.getMaKHDTBaoGom()!=null
                        &&(!cungDichVu||!thucTe.trongGoi()||cu.getMaDotBaoGom()==null))
                    throw new IllegalArgumentException("Dịch vụ đã chuyển vào phác đồ. Chỉ chỉnh ghi nhận trong phạm vi được duyệt.");
                if(thucTe==null && cu!=null && cu.getMaKHDTBaoGom()!=null && !cungDichVu)throw new IllegalArgumentException("Chuyển dòng về phát sinh ngoài gói trước khi đổi dịch vụ.");
                var keHoach=new KeHoachDieuTriDAO();
                DotDieuTriDAO.LienKet dot = thucTe!=null&&thucTe.trongGoi()
                        ?new DotDieuTriDAO().theoPhieu(ketNoi,maPhieu):null;
                DongBaoGiaDieuTri baoGia=null;
                if(dot!=null&&KeHoachDieuTriDAO.coBaoGia(ketNoi))
                    baoGia=keHoach.baoGiaDot(ketNoi,dot.maDot()).stream()
                            .filter(r->r.maDV().equals(maDV)).findFirst().orElse(null);
                if (dichVu == null || (!dichVu.isDangApDung() && !cungDichVu && baoGia==null))
                    throw new IllegalArgumentException("Chọn dịch vụ đang áp dụng.");
                if(dichVu.laChinhNha() && baoGia==null)
                    throw new IllegalArgumentException("Dịch vụ chỉnh nha phải thuộc phác đồ đã xác nhận.");
                if(dichVu.laChinhNha() && dichVu.getPhamVi().hamCoDinh()!=null && soLuong!=1)
                    throw new IllegalArgumentException("Gói chỉnh nha theo hàm có số lượng 1.");
                if(dichVu.isMotLanCoDinh()&&baoGia==null){
                    if(soLuong!=1||lienKet!=null&&!lienKet.isEmpty()||thucTe!=null&&thucTe.phamViHam()!=null)
                        throw new IllegalArgumentException("Dịch vụ này tính 1 lần, không chọn răng hoặc hàm.");
                    if(daLuu.stream().anyMatch(d->maDV.equals(d.getDichVu().getMaDV())&&!d.getMaCTPK().equals(maCTPK)))
                        throw new IllegalArgumentException("Dịch vụ này đã có trong lần khám.");
                }
                if(dichVu.isTheoDoiTrongPhacDo()&&(thucTe==null||!thucTe.trongGoi()))
                    throw new IllegalArgumentException("Dịch vụ theo dõi 0 đ chỉ dùng trong phác đồ đã xác nhận.");
                if(baoGia!=null){
                    dichVu.setDonViTinh(baoGia.donVi());
                    dichVu.setPhamVi(baoGia.phamVi());
                    dichVu.setDonGia(baoGia.donGia());
                }
                if (thucTe != null) {
                    GiaoDichDAO.canDotNhieuLuot(ketNoi);
                    kiemTraPhamVi(dichVu,lienKet,thucTe.phamViHam());
                    if (dichVu.tinhTheoRang()) soLuong = lienKet.size();
                    if (soLuong < 1 || soLuong > 32) throw new IllegalArgumentException("Số lượng từ 1 đến 32.");
                    if (thucTe.trongGoi()) {
                        if (dot == null || !dot.maBN().equals(phieu.getBenhNhan().getMaBN())
                                || !"DANG_THUC_HIEN".equals(dot.trangThaiDot())
                                || !"DANG_THUC_HIEN".equals(dot.trangThaiKeHoach()))
                            throw new IllegalArgumentException("Liên kết với đợt đang điều trị trước khi ghi dịch vụ trong gói.");
                        if (!keHoach.dichVuThuocDot(ketNoi,dot.maKHDT(),dot.maDot(),maDV))
                            throw new IllegalArgumentException("Dịch vụ không thuộc phạm vi gói và đợt đã chọn. Chọn Dịch vụ tính riêng.");
                        boolean theoDonVi=DonViDieuTriDAO.thuTheoDichVu(ketNoi,dot.maKHDT());
                        if(baoGia!=null){
                            if(lienKet!=null&&!baoGia.rang().containsAll(lienKet)
                                    ||!Objects.equals(baoGia.ham(),thucTe.phamViHam()))
                                throw new IllegalArgumentException("Răng hoặc hàm nằm ngoài phạm vi báo giá đã xác nhận.");
                            if(!baoGia.tinhTheoRang()&&!theoDonVi){
                                int daLam=baoGia.rang().isEmpty()?soLuongDaLam(dichVuDotDaKham(ketNoi,dot.maDot()),maDV):0;
                                if(soLuong+daLam>baoGia.soLuong())
                                    throw new IllegalArgumentException("Số lượng vượt báo giá đã xác nhận.");
                            }
                        }
                        var buoi=new BuoiDieuTriDAO().theoPhieu(ketNoi,maPhieu);
                        if(buoi!=null&&!buoi.dichVu().contains(maDV))
                            throw new IllegalArgumentException("Dịch vụ không nằm trong buổi điều trị này.");
                        if(theoDonVi){
                            var donVi=new DonViDieuTriDAO().theoPhieu(ketNoi,maPhieu).stream()
                                    .filter(u->u.maDV().equals(maDV)&&!u.daHoanThanh()).toList();
                            if(donVi.isEmpty()||lienKet!=null&&lienKet.stream().anyMatch(r->donVi.stream().noneMatch(u->u.rang()==r))
                                    ||baoGia!=null&&!baoGia.tinhTheoRang()&&soLuong!=baoGia.soLuong())
                                throw new IllegalArgumentException("Chỉ ghi phạm vi chưa hoàn thành được phân vào buổi hiện tại.");
                        }
                    } else if(KeHoachDieuTriDAO.coBaoGia(ketNoi)&&keHoach.lay(ketNoi,phieu.getBenhNhan().getMaBN()).stream()
                            .filter(k->k.isTinhTheoDonVi()&&(k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN
                                    ||k.getTrangThai()==TrangThaiKeHoach.TAM_DUNG
                                    ||maPhieu.equals(k.getMaPhieuKhamKhoiTao())&&(k.getTrangThai()==TrangThaiKeHoach.NHAP
                                        ||k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI)))
                            .flatMap(k->k.getCacDot().stream()).filter(d->d.getTrangThai()!=TrangThaiDot.HOAN_THANH)
                            .flatMap(d->d.getBaoGia().stream()).anyMatch(r->r.trungPhamVi(maDV,lienKet,thucTe.phamViHam()))) {
                        throw new IllegalArgumentException("Dịch vụ và phạm vi đã có trong phác đồ. Ghi nhận theo đợt điều trị.");
                    }
                }
                // Không nhận giá từ GUI. Sửa cùng dịch vụ giữ giá đã chốt ở lần thêm.
                var gia=baoGia!=null?baoGia.donGia():cungDichVu?cu.getDonGiaApDung():dichVu.getDonGia();
                var cacDong=lapDongDichVu(phieu,dichVu,cu,lienKet,dichVu.tinhTheoRang()&&lienKet!=null,
                        baoGia,soLuong,gia,ghiChu,daLuu);
                var tong=cacDong.stream().map(ChiTietPhieuKham::tinhThanhTien).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);
                for(var dong:daLuu)if(!dong.getMaCTPK().equals(maCTPK))tong=tong.add(dong.tinhThanhTien());
                iuh.se.nhom19.utils.time.ThoiGian.kiemTraTien(tong);
                var soDo = new SoDoRangDAO();
                for(var moi:cacDong){
                    chiTietDAO.luu(ketNoi,moi,cu==null||!cu.getMaCTPK().equals(moi.getMaCTPK()));
                    if(lienKet!=null)soDo.lienKet(ketNoi,moi.getMaCTPK(),moi.getRang());
                    if(thucTe!=null)chiTietDAO.luuPhamVi(ketNoi,maPhieu,moi.getMaCTPK(),dot==null?null:dot.maKHDT(),
                            dot==null?null:dot.maDot(),thucTe.phamViHam());
                }
                if (thucTe != null) {
                    var ghiNhan = thucTe.ghiNhan();
                    if (ghiNhan != null && !ghiNhan.isEmpty()) {
                        SoDoRangBUS.kiemTra(ghiNhan);
                        if (lienKet == null || ghiNhan.stream().anyMatch(r -> !lienKet.contains(r.soRangFDI())))
                            throw new IllegalArgumentException("Chỉ lưu tình trạng của răng được chọn.");
                        soDo.luu(ketNoi,maPhieu,maNhaSi(),ghiNhan);
                    }
                }
                List<ChiTietPhieuKham> ketQua = chiTietDAO.layTheoPhieu(ketNoi, maPhieu);
                ketNoi.commit();
                return ketQua;
            } catch (SQLException | RuntimeException loi) {
                ketNoi.rollback();
                throw loi;
            }
        }
    }

    private List<ChiTietPhieuKham> lapDongDichVu(PhieuKham phieu,DichVu dv,ChiTietPhieuKham cu,
            Set<Integer> rang,boolean theoRang,DongBaoGiaDieuTri baoGia,int soLuong,java.math.BigDecimal gia,
            String ghiChu,List<ChiTietPhieuKham> daLuu){
        var conLai=daLuu.stream().filter(d->d!=cu&&d.getDichVu().getMaDV().equals(dv.getMaDV())).toList();
        Map<Integer,java.math.BigDecimal> giaRang=Map.of();
        if(theoRang) {
            if(baoGia!=null)giaRang=baoGia.giaRang();
            else if(cu!=null&&cu.getDichVu().getMaDV().equals(dv.getMaDV())&&cu.getNhomRangApDung()!=null) {
                var giaMoi=new java.util.TreeMap<Integer,java.math.BigDecimal>();
                for(int n:rang)if(NhomRang.theoFDI(n)==cu.getNhomRangApDung())giaMoi.put(n,cu.getDonGiaApDung());
                var canGia=new java.util.TreeSet<>(rang);canGia.removeAll(giaMoi.keySet());
                giaMoi.putAll(dv.giaTheoRang(canGia));
                if(giaMoi.size()!=rang.size())throw new IllegalArgumentException("Chưa có giá cấu hình cho nhóm răng mới.");
                giaRang=giaMoi;
            } else if(cu==null||!cu.getDichVu().getMaDV().equals(dv.getMaDV()))giaRang=dv.giaTheoRang(rang);
        }
        if(giaRang.isEmpty()){
            if(!conLai.isEmpty())throw new IllegalArgumentException("Dịch vụ đã có trong phiếu. Bỏ dòng hiện tại rồi thêm lại với phạm vi đầy đủ.");
            return List.of(taoDongDichVu(phieu,dv,cu,soLuong,gia,ghiChu,rang,null));
        }
        var theoNhom=new java.util.EnumMap<NhomRang,Set<Integer>>(NhomRang.class);
        for(int n:rang)theoNhom.computeIfAbsent(NhomRang.theoFDI(n),k->new java.util.TreeSet<>()).add(n);
        var nhomGiuMa=cu!=null&&cu.getNhomRangApDung()!=null&&theoNhom.containsKey(cu.getNhomRangApDung())
                ?cu.getNhomRangApDung():theoNhom.keySet().iterator().next();
        var ds=new java.util.ArrayList<ChiTietPhieuKham>();
        for(var x:theoNhom.entrySet()){
            if(conLai.stream().anyMatch(d->d.getNhomRangApDung()==null||d.getNhomRangApDung()==x.getKey()))
                throw new IllegalArgumentException("Nhóm răng đã có dòng riêng trên phiếu. Chỉnh ở dòng của nhóm đó.");
            var dsRang=x.getValue();
            var giaNhom=giaRang.get(dsRang.iterator().next());
            if(giaNhom==null)throw new IllegalArgumentException("Chưa có giá cấu hình cho nhóm răng.");
            for(int n:dsRang)if(giaRang.get(n)==null||giaNhom.compareTo(giaRang.get(n))!=0)
                throw new IllegalArgumentException("Giá của cùng một nhóm răng chưa đồng nhất.");
            ds.add(taoDongDichVu(phieu,dv,x.getKey()==nhomGiuMa?cu:null,dsRang.size(),giaNhom,ghiChu,dsRang,x.getKey()));
        }
        return ds;
    }

    private ChiTietPhieuKham taoDongDichVu(PhieuKham p,DichVu dv,ChiTietPhieuKham cu,int sl,
            java.math.BigDecimal gia,String ghiChu,Set<Integer> rang,NhomRang nhom){
        var d=new ChiTietPhieuKham();
        d.setMaCTPK(cu==null?taoMaChiTiet():cu.getMaCTPK());d.setPhieuKham(p);d.setDichVu(dv);
        d.setSoLuong(sl);d.setDonGiaApDung(gia);d.setGhiChu(ghiChu);d.setNhomRangApDung(nhom);
        if(rang!=null)d.setRang(rang);
        return d;
    }

    public static void kiemTraPhamVi(DichVu dv, Set<Integer> rang, String ham) {
        boolean canRang = dv.tinhTheoRang() || dv.getPhamVi() == DichVu.PhamVi.RANG;
        if (canRang && (rang == null || rang.isEmpty()))
            throw new IllegalArgumentException("Chọn ít nhất một răng FDI.");
        if (!canRang && rang != null && !rang.isEmpty())
            throw new IllegalArgumentException("Dịch vụ này không dùng vị trí FDI.");
        String hamCoDinh=dv.getPhamVi().hamCoDinh();
        if(hamCoDinh!=null){
            if(!hamCoDinh.equals(ham))throw new IllegalArgumentException("Phạm vi của gói là "+hamCoDinh+".");
            return;
        }
        boolean canHam = dv.getPhamVi() == DichVu.PhamVi.HAM;
        if (canHam && ham == null) throw new IllegalArgumentException("Chọn phạm vi hàm.");
        if (ham != null && (!(canHam || dv.getPhamVi() == DichVu.PhamVi.HAM_TUY_CHON)
                || !Set.of("Hàm trên","Hàm dưới","Hai hàm").contains(ham)))
            throw new IllegalArgumentException("Phạm vi hàm không hợp lệ.");
    }

    public List<DichVuLichHen> layDangKy(String maPhieu) throws IOException, SQLException {
        try (Connection c = ConnectDB.layKetNoi()) {
            PhieuKham p = kiemTraPhieu(c, maPhieu, false);
            if (p.getMaLH()==null) return List.of();
            for (LichHen h : new LichHenDAO().layDanhSach(c,p.getNgayKham(),p.getNgayKham(),true))
                if (h.getMaLH().equals(p.getMaLH())) return h.getDichVuDuKien();
            return List.of();
        }
    }

    public List<ChiTietPhieuKham> xacNhanDichVu(String maPhieu, String maCT, boolean daThucHien) throws IOException, SQLException {
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                PhieuKham p = khoaPhieuDangKham(c,maPhieu);
                if (GiaoDichDAO.coDotNhieuLuot(c))
                    throw new IllegalArgumentException("Dịch vụ được xác nhận chung khi hoàn tất khám.");
                kiemTraTrongCa(c,p);
                chiTietDAO.xacNhan(c,maPhieu,maCT,daThucHien);
                List<ChiTietPhieuKham> ds=chiTietDAO.layTheoPhieu(c,maPhieu);
                c.commit(); return ds;
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }

    public List<ChiTietPhieuKham> nguonTinhPhi(String maPhieu,String maCT,String maGoi) throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()){c.setAutoCommit(false);try{
            GiaoDichDAO.khoa(c);var p=khoaPhieuDangKham(c,maPhieu);kiemTraTrongCa(c,p);
            if (GiaoDichDAO.coDotNhieuLuot(c)) throw new IllegalArgumentException("Sửa nguồn tính phí trong chi tiết dịch vụ.");
            LenhDAO.canBang(c,"ChiTietPhieuKham","maKHDTBaoGom","11_THANH_TOAN_PHAC_DO.sql");
            if(maGoi!=null && !new TaiChinhKeHoachDAO().goiDuocApDung(c,maGoi,p.getBenhNhan().getMaBN()))throw new IllegalArgumentException("Chọn gói đang thực hiện đã chốt giá của đúng bệnh nhân ở tab Phác đồ.");
            chiTietDAO.nguonTinhPhi(c,maPhieu,maCT,maGoi);
            var ds=chiTietDAO.layTheoPhieu(c,maPhieu);c.commit();return ds;
        }catch(SQLException|RuntimeException e){c.rollback();throw e;}}
    }

    public List<ChiTietPhieuKham> xoaDichVu(String maPhieu, String maCTPK) throws IOException, SQLException {
        maNhaSi();
        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
            ketNoi.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(ketNoi);
                GiaoDichDAO.canLuocDoMoi(ketNoi);
                QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
                khoaPhieuDangKham(ketNoi, maPhieu);
                ChiTietPhieuKham dongChon = null;
                for (ChiTietPhieuKham dong : chiTietDAO.layTheoPhieu(ketNoi, maPhieu))
                    if (dong.getMaCTPK().equals(maCTPK))
                        dongChon = dong;
                if (dongChon == null)
                    throw new IllegalArgumentException("Không tìm thấy dịch vụ trong phiếu.");
                if (dongChon.dangChoPhacDo())
                    throw new IllegalArgumentException("Dịch vụ đã chuyển vào phác đồ. Xử lý trong phác đồ trước khi bỏ dịch vụ.");
                chiTietDAO.xoa(ketNoi, maPhieu, maCTPK);
                List<ChiTietPhieuKham> ketQua = chiTietDAO.layTheoPhieu(ketNoi, maPhieu);
                ketNoi.commit();
                return ketQua;
            } catch (SQLException | RuntimeException loi) {
                ketNoi.rollback();
                throw loi;
            }
        }
    }

    public PhieuKham hoanTatKham(String maPhieu, String lamSan, String chanDoan, String ghiChu,
            boolean xacNhanKhongTinhPhi)
            throws IOException, SQLException {
        maNhaSi();
        kiemTraDoDai(lamSan, 2000, "Tình trạng lâm sàng");
        kiemTraDoDai(chanDoan, 2000, "Chẩn đoán");
        kiemTraDoDai(ghiChu, 2000, "Ghi chú khám");
        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
            ketNoi.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(ketNoi);
                GiaoDichDAO.canLuocDoMoi(ketNoi);
                QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
                PhieuKham phieu = khoaPhieuDangKham(ketNoi, maPhieu);
                if (GiaoDichDAO.coDotNhieuLuot(ketNoi))
                    throw new IllegalArgumentException("Mở bước Kiểm tra & hoàn tất trước khi chốt phiếu.");
                List<ChiTietPhieuKham> dichVuDaLuu = chiTietDAO.layTheoPhieu(ketNoi, maPhieu);
                // Kiểm tra dưới khóa để tránh hoàn tất theo trạng thái dịch vụ cũ ở cửa sổ khác.
                if (dichVuDaLuu.isEmpty() != xacNhanKhongTinhPhi)
                    throw new IllegalArgumentException("Danh sách dịch vụ đã thay đổi. Mở lại phiếu và xác nhận.");
                phieuDAO.hoanTat(ketNoi, maPhieu, maNhaSi(), lamSan, chanDoan, ghiChu, LocalDateTime.now(dongHo));
                DeXuatTaiKhamBUS.kham(ketNoi,phieu,true);
                phieu.setTinhTrangLamSan(lamSan);
                phieu.setChanDoan(chanDoan);
                phieu.setGhiChu(ghiChu);
                phieu.setTrangThaiKham(TrangThaiKham.DA_KHAM);
                phieu.setThoiDiemHoanTat(LocalDateTime.now(dongHo).withNano(0));
                phieu.setDanhSachDichVu(dichVuDaLuu);
                ketNoi.commit();
                return phieu;
            } catch (SQLException | RuntimeException loi) {
                ketNoi.rollback();
                throw loi;
            }
        }
    }

    public List<TinhTrangRang> layRangLichSu(String maPhieu) throws IOException, SQLException {
        try (Connection c = ConnectDB.layKetNoi()) {
            PhieuKham p = kiemTraPhieu(c, maPhieu, false);
            return new SoDoRangDAO().layGanNhat(c,p.getBenhNhan().getMaBN(),maPhieu);
        }
    }

    public DotDieuTriDAO.LienKet dotCuaLuot(String maPhieu) throws IOException, SQLException {
        try (Connection c = ConnectDB.layKetNoi()) {
            kiemTraPhieu(c,maPhieu,false);
            return new DotDieuTriDAO().theoPhieu(c,maPhieu);
        }
    }

    public DotDieuTriDAO.LienKet ganDot(String maPhieu, String maDot) throws IOException, SQLException {
        return ganDot(maPhieu,maDot,null);
    }

    public DotDieuTriDAO.LienKet ganDot(String maPhieu,String maDot,String maBuoi) throws IOException,SQLException {
        return tiepTucPhacDo(maPhieu,maDot,maBuoi,null,null,false);
    }

    public DotDieuTriDAO.LienKet tiepTucPhacDo(String maPhieu,String maDot,String maBuoi,
            String maLichSom,String lyDoSom,boolean thayDongChuaLam)throws IOException,SQLException {

        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                PhieuKham p = khoaPhieuDangKham(c,maPhieu);
                var dot=ganDot(c,p,maDot,maBuoi,maLichSom,lyDoSom,thayDongChuaLam);
                c.commit();
                return dot;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private DotDieuTriDAO.LienKet ganDot(Connection c,PhieuKham p,String maDot,String maBuoi)throws SQLException {
        return ganDot(c,p,maDot,maBuoi,null,null,false);
    }

    private DotDieuTriDAO.LienKet ganDot(Connection c,PhieuKham p,String maDot,String maBuoi,
            String maLichSom,String lyDoSom,boolean thayDongChuaLam)throws SQLException {
        GiaoDichDAO.canDotNhieuLuot(c);
        String maPhieu=p.getMaPhieuKham();
        var dao=new DotDieuTriDAO();
        var daoBuoi=new BuoiDieuTriDAO();
        var ds=daoBuoi.theoDot(c,maDot);
        var chon=ds.stream().filter(b->b.maBuoi().equals(maBuoi)).findFirst().orElse(null);
        if((maBuoi!=null||!ds.isEmpty())&&(chon==null||chon.maPhieuKham()!=null&&!maPhieu.equals(chon.maPhieuKham())))
            throw new IllegalArgumentException("Chọn buổi chưa có phiếu khác.");
        if(chon!=null){
            DeXuatTaiKhamBUS.kiemTraThuTuBuoi(ds,chon);
            var cu=daoBuoi.theoPhieu(c,maPhieu);
            if(cu!=null&&!cu.maBuoi().equals(chon.maBuoi()))throw new IllegalArgumentException("Phiếu đã liên kết với buổi khác.");
            if(cu==null)kiemTraTrungDichVuKhiGan(c,p,chon,thayDongChuaLam);
            if(chon.maLH()!=null&&!"DA_HUY".equals(chon.trangThaiLich())&&!chon.maLH().equals(p.getMaLH())){
                if(!Objects.equals(maLichSom,chon.maLH())||lyDoSom==null||lyDoSom.isBlank()||lyDoSom.strip().length()>240)
                    throw new IllegalArgumentException("Xác nhận buổi có lịch hẹn và nhập lý do thực hiện sớm.");

                if(p.getMaLH()!=null)throw new IllegalArgumentException("Phiếu từ lịch hẹn khác không được thay lịch của buổi.");
                var lichDAO=new LichHenDAO();
                var h=lichDAO.khoaLich(c,chon.maLH());
                if(h==null||!h.getTrangThai().conChoTiepNhan()
                        ||!Objects.equals(h.getMaBN(),p.getBenhNhan().getMaBN())
                        ||!LocalDateTime.of(h.getNgayHen(),h.getGioBatDau()).isAfter(LocalDateTime.now(dongHo)))
                    throw new IllegalArgumentException("Lịch của buổi không còn đủ điều kiện thực hiện sớm. Báo lễ tân kiểm tra lịch.");
                GiaoDichDAO.canHuyLichMem(c);
                lichDAO.huyLich(c,h.getMaLH());
                String lyDo="Thực hiện sớm tại "+maPhieu+" ("+p.getNhaSi().getMaNV()+"): "+lyDoSom.strip();
                String ghiChu=Objects.toString(h.getGhiChu(),"");
                ghiChu=ghiChu.isBlank()?lyDo:ghiChu+"\n"+lyDo;
                if(ghiChu.length()>1000)
                    throw new IllegalArgumentException("Ghi chú lịch hẹn đã đầy. Lễ tân cần xử lý lịch hẹn trước.");
                LenhDAO.ghi(c,"UPDATE dbo.LichHen SET ghiChu=? WHERE maLH=?",ghiChu,h.getMaLH());
                DeXuatTaiKhamBUS.huyLich(c,h);
            }
            daoBuoi.ganPhieu(c,chon.maBuoi(),maPhieu);
            DeXuatTaiKhamBUS.daSuDungBuoi(c,chon.maBuoi());
        }
        DeXuatTaiKhamBUS.ganLuot(c,p,dao.tim(c,maDot));
        return dao.theoPhieu(c,maPhieu);
    }

    private void kiemTraTrungDichVuKhiGan(Connection c,PhieuKham p,BuoiDieuTri b,boolean thayDongChuaLam)throws SQLException {
        var baoGia=new KeHoachDieuTriDAO().baoGiaDot(c,b.maDot());
        var phanBo=new DonViDieuTriDAO().theoBuoi(c,b.maBuoi());
        for(var dong:chiTietDAO.layTheoPhieu(c,p.getMaPhieuKham())){
            if(dong.getMaKHDTBaoGom()!=null)continue;
            String ma=dong.getDichVu().getMaDV();
            var muc=baoGia.stream().filter(g->b.dichVu().contains(ma)&&g.maDV().equals(ma)).findFirst().orElse(null);
            if(muc==null||!muc.donVi().equalsIgnoreCase(dong.getDichVu().getDonViTinh()))continue;
            var phamVi=b.phamVi().stream().filter(r->ma.equals(r.maDV())&&r.rang()!=0)
                    .map(BuoiDieuTri.PhamVi::rang).collect(java.util.stream.Collectors.toSet());
            if(phamVi.isEmpty())phamVi=muc.rang();
            if(!phanBo.isEmpty()){
                var con=phanBo.stream().filter(u->ma.equals(u.maDV())&&!u.daHoanThanh()).toList();
                if(con.isEmpty())continue;
                if(muc.tinhTheoRang())phamVi=con.stream().map(DonViDieuTri::rang)
                        .collect(java.util.stream.Collectors.toSet());
            }
            boolean trung=phamVi.isEmpty()||dong.getRang().isEmpty()
                    ?muc.trungPhamVi(ma,dong.getRang(),dong.getPhamViHam())
                    :!java.util.Collections.disjoint(phamVi,dong.getRang());
            if(!trung)continue;
            if(dong.isDaThucHien()||!phamVi.equals(dong.getRang())
                    ||!Objects.equals(muc.ham(),dong.getPhamViHam())||!thayDongChuaLam)
                throw new IllegalArgumentException("Dịch vụ tính riêng trùng với buổi: "+muc.ten()
                        +". Kiểm tra dòng dịch vụ đã lưu. Chỉ thay được dòng chưa thực hiện có cùng phạm vi.");
            chiTietDAO.xoa(c,p.getMaPhieuKham(),dong.getMaCTPK());
        }
    }

    private String lyDoKhoaLienKet(Connection c,PhieuKham p)throws SQLException {
        var ma=p.getMaPhieuKham();
        var buoi=new BuoiDieuTriDAO().theoPhieu(c,ma);
        var dot=new DotDieuTriDAO().theoPhieu(c,ma);
        if(dot==null||buoi==null||p.getTrangThaiKham()!=TrangThaiKham.DANG_KHAM||phieuDAO.coHoaDon(c,ma)
                ||!"DANG_THUC_HIEN".equals(dot.trangThaiKeHoach())||!"DANG_THUC_HIEN".equals(dot.trangThaiDot()))
            return "Chỉ hủy liên kết buổi đang khám chưa bị khóa.";
        if(p.getMaLH()!=null&&Objects.equals(p.getMaLH(),buoi.maLH()))
            return "Buổi đã được tiếp nhận từ lịch hẹn phác đồ.";
        if(buoi.theoDoi()!=null&&buoi.theoDoi().ketQua()!=null
                ||DonViDieuTriDAO.coLuocDo(c)&&!LenhDAO.doc(c,"SELECT maDonVi FROM dbo.KetQuaDonViDieuTri WHERE maPhieuKham=?",
                        r->r.getString(1),ma).isEmpty())
            return "Buổi đã có kết quả điều trị.";
        if(chiTietDAO.layTheoPhieu(c,ma).stream().anyMatch(d->d.getMaKHDTBaoGom()!=null&&d.isDaThucHien()))
            return "Phiếu đã ghi dịch vụ thực hiện trong phác đồ.";
        return null;
    }

    public List<ChiTietPhieuKham> huyLienKet(String maPhieu,String maBuoi)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                var p=khoaPhieuDangKham(c,maPhieu);
                String loi=lyDoKhoaLienKet(c,p);
                if(loi!=null)throw new IllegalArgumentException(loi);
                var dotDAO=new DotDieuTriDAO();
                var dot=dotDAO.theoPhieu(c,maPhieu);
                var buoi=new BuoiDieuTriDAO().theoPhieu(c,maPhieu);
                if(!Objects.equals(maBuoi,buoi.maBuoi()))throw new IllegalArgumentException("Liên kết đã thay đổi. Mở lại phiếu.");
                var ds=chiTietDAO.layTheoPhieu(c,maPhieu);
                for(var dv:ds)if(dot.maKHDT().equals(dv.getMaKHDTBaoGom()))chiTietDAO.xoa(c,maPhieu,dv.getMaCTPK());
                LenhDAO.ghi(c,"UPDATE dbo.BuoiDieuTri SET maPhieuKham=NULL WHERE maBuoi=? AND maPhieuKham=?",maBuoi,maPhieu);
                LenhDAO.ghi(c,"DELETE dbo.DotDieuTriPhieuKham WHERE maDot=? AND maPhieuKham=?",dot.maDot(),maPhieu);
                var truoc=LenhDAO.doc(c,"""
                        SELECT x.maPhieuKham FROM dbo.DotDieuTriPhieuKham x JOIN dbo.PhieuKham p ON p.maPhieuKham=x.maPhieuKham
                        WHERE x.maDot=? ORDER BY p.thoiDiemTiepNhan DESC,x.maPhieuKham DESC
                        """,r->r.getString(1),dot.maDot()).stream().findFirst().orElse(null);
                var cacBuoi=new BuoiDieuTriDAO().theoDot(c,dot.maDot());
                boolean coLich=cacBuoi.stream().anyMatch(b->b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich()));
                dotDAO.trangThai(c,dot.maDot(),truoc!=null?"DANG_THUC_HIEN":coLich?"DA_LEN_LICH":"CHUA_LEN_LICH",truoc);
                var k=new KeHoachDieuTriDAO().lay(c,dot.maBN()).stream()
                        .filter(x->dot.maKHDT().equals(x.getMaKHDT())).findFirst().orElseThrow();
                var khoiTao=phieuDAO.timTheoMa(c,k.getMaPhieuKhamKhoiTao(),false);
                if(khoiTao!=null&&khoiTao.getTrangThaiKham()==TrangThaiKham.DA_KHAM&&buoi.tuNgay()!=null){
                    var choDat=cacBuoi.stream().filter(b->maBuoi.equals(b.maBuoi())).findFirst().orElseThrow();
                    DeXuatTaiKhamBUS.dongBoBuoi(c,k,choDat,khoiTao.getMaPhieuKham(),buoi.tuNgay(),false,LocalDateTime.now(dongHo));
                }
                var conLai=chiTietDAO.layTheoPhieu(c,maPhieu);
                c.commit();
                return conLai;
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    public record PhamViDot(DongBaoGiaDieuTri baoGia, Set<Integer> rangConLai, int soLuongConLai) { }

    public static BuoiDieuTri buoiChoBatDau(DotDieuTri dot){
        if(dot.isChoXacNhanPhatSinh()||dot.getTrangThai()==TrangThaiDot.HOAN_THANH||dot.getTrangThai()==TrangThaiDot.BO_QUA)return null;
        var b=dot.getCacBuoi().stream().filter(x->!"DA_KHAM".equals(x.trangThaiKham())).findFirst().orElse(null);
        return b!=null&&b.maPhieuKham()==null&&!"DA_DEN".equals(b.trangThaiLich())?b:null;
    }

    public static boolean denThuTu(KeHoachDieuTri k,DotDieuTri dot){
        return k.getCacDot().stream().noneMatch(d->d.getThuTu()<dot.getThuTu()
                &&d.getTrangThai()!=TrangThaiDot.HOAN_THANH&&d.getTrangThai()!=TrangThaiDot.BO_QUA);
    }

    public static BuoiDieuTri buoiChoBatDau(KeHoachDieuTri k,DotDieuTri dot){
        return k.getLucChotGia()!=null&&k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&denThuTu(k,dot)
                ?buoiChoBatDau(dot):null;
    }

    public static String lyDoLichTiepTuc(BuoiDieuTri b,String lichCuaPhieu,LocalDateTime luc){
        if(b.maLH()==null||"DA_HUY".equals(b.trangThaiLich())||b.maLH().equals(lichCuaPhieu))return null;
        if(lichCuaPhieu!=null)return "Buổi có lịch hẹn khác. Liên hệ lễ tân.";
        if(b.ngayHen()==null||b.gioHen()==null||!LocalDateTime.of(b.ngayHen(),b.gioHen()).isAfter(luc))
            return "Lịch hẹn không còn đủ điều kiện thực hiện sớm. Liên hệ lễ tân.";
        return null;
    }

    public List<PhamViDot> layPhamViDot(String maPhieu) throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            kiemTraPhieu(c,maPhieu,false);
            var dot=new DotDieuTriDAO().theoPhieu(c,maPhieu);
            if(dot==null||!KeHoachDieuTriDAO.coBaoGia(c))return List.of();
            var ds=new KeHoachDieuTriDAO().baoGiaDot(c,dot.maDot());
            var buoi=new BuoiDieuTriDAO().theoPhieu(c,maPhieu);
            if(buoi!=null)ds=ds.stream().filter(r->buoi.dichVu().contains(r.maDV())).toList();
            if(ds.isEmpty())return List.of();
            var daLam=dichVuDotDaKham(c,dot.maDot());
            return ds.stream().map(row->{
                Set<Integer> con=new java.util.TreeSet<>(row.rang());
                daLam.stream().filter(d->d.getDichVu().getMaDV().equals(row.maDV())).forEach(d->con.removeAll(d.getRang()));
                if(buoi!=null&&con.isEmpty()&&!row.rang().isEmpty())con.addAll(row.rang());
                int sl=Math.max(0,row.soLuong()-soLuongDaLam(daLam,row.maDV()));
                if(!con.isEmpty())sl=Math.max(1,sl);
                return new PhamViDot(row,Set.copyOf(con),row.tinhTheoRang()?con.size():sl);
            }).toList();
        }
    }

    private List<ChiTietPhieuKham> dichVuDotDaKham(Connection c,String maDot) throws SQLException {
        var out=new java.util.ArrayList<ChiTietPhieuKham>();
        for(String ma:LenhDAO.doc(c,"""
                SELECT x.maPhieuKham FROM dbo.DotDieuTriPhieuKham x JOIN dbo.PhieuKham p ON p.maPhieuKham=x.maPhieuKham
                WHERE x.maDot=? AND p.trangThaiKham='DA_KHAM'
                """,r->r.getString(1),maDot))
            chiTietDAO.layTheoPhieu(c,ma).stream().filter(d->maDot.equals(d.getMaDotBaoGom())&&d.isDaThucHien()).forEach(out::add);
        return out;
    }

    private static int soLuongDaLam(List<ChiTietPhieuKham> ds,String maDV){
        return ds.stream().filter(d->d.getDichVu().getMaDV().equals(maDV)).mapToInt(ChiTietPhieuKham::getSoLuong).sum();
    }

    private String lyDoThieuPhamVi(Connection c,String maDot,List<ChiTietPhieuKham> hienTai) throws SQLException {
        if(!KeHoachDieuTriDAO.coBaoGia(c))return null;
        var baoGia=new KeHoachDieuTriDAO().baoGiaDot(c,maDot);
        if(baoGia.isEmpty())return null;
        var daLam=dichVuDotDaKham(c,maDot);
        hienTai.stream().filter(d->maDot.equals(d.getMaDotBaoGom())).forEach(daLam::add);
        for(var row:baoGia){
            var rang=new java.util.HashSet<Integer>();
            daLam.stream().filter(d->d.getDichVu().getMaDV().equals(row.maDV())).forEach(d->rang.addAll(d.getRang()));
            if(!rang.containsAll(row.rang())||!row.tinhTheoRang()&&soLuongDaLam(daLam,row.maDV())<row.soLuong())
                return "Còn phạm vi chưa thực hiện trong đợt: "+row.ten()+".";
        }
        return null;
    }

    private TienDoDot tienDoDot(Connection c,PhieuKham p,DotDieuTriDAO.LienKet dot,List<ChiTietPhieuKham> ds)throws SQLException {
        if(dot==null)return null;
        var buoi=new BuoiDieuTriDAO().theoDot(c,dot.maDot());
        int daXong=(int)buoi.stream().filter(b->"DA_KHAM".equals(b.trangThaiKham())).count();
        int sauChot=daXong+(int)buoi.stream().filter(b->p.getMaPhieuKham().equals(b.maPhieuKham())
                &&!"DA_KHAM".equals(b.trangThaiKham())).count();
        String lyDo;
        if(!"DANG_THUC_HIEN".equals(dot.trangThaiDot())||!"DANG_THUC_HIEN".equals(dot.trangThaiKeHoach()))
            lyDo="Chỉ hoàn thành đợt đang điều trị của lượt này.";
        else if(!buoi.isEmpty()&&buoi.stream().noneMatch(b->p.getMaPhieuKham().equals(b.maPhieuKham())))
            lyDo="Phiếu hiện tại chưa liên kết đúng buổi điều trị.";
        else{
            lyDo=lyDoThieuPhamVi(c,dot.maDot(),ds);
            if(lyDo==null&&sauChot<buoi.size())lyDo="Còn buổi điều trị chưa hoàn thành trong đợt.";
        }
        return new TienDoDot(daXong,sauChot,buoi.size(),lyDo,new TaiChinhKeHoachDAO().khoanPhanBo(c,dot.maKHDT(),dot.maDot()));
    }

    public static String chanDoanTuRang(String nhapTay, List<TinhTrangRang> rang) {
        String tay = nhapTay == null ? "" : nhapTay.strip();
        var daCo = new java.util.HashSet<String>();
        tay.lines().map(KhamBenhBUS::chuanDong).forEach(daCo::add);
        var auto = rang.stream().filter(d -> d.tinhTrang()!=null && !d.tinhTrang().isBlank()
                        && !d.tinhTrang().strip().equalsIgnoreCase("Bình thường")
                        && !d.tinhTrang().strip().equalsIgnoreCase("Chưa ghi nhận"))
                .sorted(java.util.Comparator.comparingInt(TinhTrangRang::soRangFDI))
                .map(d -> {
                    String tinhTrang="Răng "+d.soRangFDI()+": "+d.tinhTrang().strip();
                    String ghiChu=Objects.toString(d.ghiChu(),"").strip();
                    if(ghiChu.isEmpty()||chuanDong(ghiChu).equals(chuanDong(d.tinhTrang())))return tinhTrang;
                    return tinhTrang+" · "+ghiChu;
                })
                .filter(d -> daCo.add(chuanDong(d))).toList();
        return String.join("\n", java.util.stream.Stream.concat(tay.isEmpty() ? java.util.stream.Stream.empty()
                : java.util.stream.Stream.of(tay),auto.stream()).toList());
    }

    private static String chuanDong(String dong) {
        return dong.strip().replaceAll("\\s+"," ").toLowerCase(java.util.Locale.ROOT);
    }

    private static void kiemBanNhap(BanNhap b) {
        kiemTraDoDai(b.lamSan(),2000,"Tình trạng lâm sàng");
        kiemTraDoDai(b.nhapTay(),2000,"Chẩn đoán nhập tay");
        kiemTraDoDai(b.ghiChu(),2000,"Ghi chú khám");
    }

    public KiemTraKham xemTruoc(String maPhieu, BanNhap b, boolean chotDot) throws SQLException, IOException {
        return xemTruoc(maPhieu,b,chotDot,Map.of());
    }

    public KiemTraKham xemTruoc(String maPhieu,BanNhap b,boolean chotDot,Map<String,DonViDieuTri.KetQua> ketQua)
            throws SQLException,IOException {
        return xemTruoc(maPhieu,b,chotDot,ketQua,null);
    }

    public KiemTraKham xemTruoc(String maPhieu,BanNhap b,boolean chotDot,Map<String,DonViDieuTri.KetQua> ketQua,
                                BuoiDieuTri.KetQuaTheoDoi theoDoi) throws SQLException,IOException {
        kiemBanNhap(b);
        try (Connection c = ConnectDB.layKetNoi()) {
            GiaoDichDAO.canDotNhieuLuot(c);
            var p = kiemTraPhieu(c,maPhieu,false);
            if (p.getTrangThaiKham() != TrangThaiKham.DANG_KHAM || p.getPhienBanNhap() != b.phienBan())
                throw new IllegalArgumentException("Phiếu hoặc bản nháp vừa thay đổi. Mở lại phiếu.");
            return tomTat(c,p,b,chotDot,true,ketQua,theoDoi);
        }
    }

    private KiemTraKham tomTat(Connection c, PhieuKham p, BanNhap b, boolean chotDot,boolean kiemTraChot,
                                Map<String,DonViDieuTri.KetQua> nhap,BuoiDieuTri.KetQuaTheoDoi theoDoi) throws SQLException {
        var ds = chiTietDAO.layTheoPhieu(c,p.getMaPhieuKham());
        if(kiemTraChot&&ds.stream().anyMatch(d->d.dangChoPhacDo()&&d.isDaThucHien()))
            throw new IllegalArgumentException("Có dịch vụ đã làm đang chờ xác nhận phác đồ. Xác nhận chi phí hoặc hủy phác đồ trước khi chốt lượt.");
        ds=ds.stream().filter(d->!d.dangChoPhacDo()).toList();
        var rang = new SoDoRangDAO().lay(c,p.getMaPhieuKham());
        String chanDoan = chanDoanTuRang(b.nhapTay(),rang);
        kiemTraDoDai(chanDoan,2000,"Chẩn đoán tổng hợp");
        var dot = new DotDieuTriDAO().theoPhieu(c,p.getMaPhieuKham());
        var buoi=dot==null?null:new BuoiDieuTriDAO().theoPhieu(c,p.getMaPhieuKham());
        if(theoDoi!=null){
            if(buoi==null||buoi.theoDoi()==null)throw new IllegalArgumentException("Phiếu chưa có nội dung theo dõi.");
            kiemTraDoDai(theoDoi.ghiNhan(),1000,"Kết quả theo dõi");
        }
        boolean theoDichVu=dot!=null&&DonViDieuTriDAO.thuTheoDichVu(c,dot.maKHDT());
        var donVi=theoDichVu?new DonViDieuTriDAO().theoPhieu(c,p.getMaPhieuKham()):List.<DonViDieuTri>of();
        var ketQua=new java.util.LinkedHashMap<DonViDieuTri,DonViDieuTri.KetQua>();
        for(var d:donVi){
            var tt=nhap.get(d.ma());
            if(tt==null)continue;
            if(d.daHoanThanh()&&tt!=DonViDieuTri.KetQua.THEO_DOI&&tt!=DonViDieuTri.KetQua.CHUA_LAM
                    ||!d.daHoanThanh()&&tt==DonViDieuTri.KetQua.THEO_DOI)
                throw new IllegalArgumentException("Kết quả không phù hợp với lịch sử của "+d.tenKemPhamVi()+".");
            ketQua.put(d,tt);
        }
        if(nhap.size()!=ketQua.size())throw new IllegalArgumentException("Dịch vụ đã thay đổi hoặc không thuộc lượt này.");
        var tienDo=kiemTraChot?(theoDichVu?tienDoDichVu(c,p,dot,ketQua,theoDoi):tienDoDot(c,p,dot,ds)):null;
        if(chotDot&&(tienDo==null||!tienDo.duDieuKien()))throw new IllegalArgumentException(tienDo==null?
                "Chỉ hoàn thành đợt đang điều trị của lượt này.":tienDo.lyDoChuaChot());
        boolean hoaDonTong=dot!=null&&HoaDonDAO.thuTheoHoaDonTong(c,dot.maKHDT());
        var khoan=hoaDonTong?java.math.BigDecimal.ZERO:theoDichVu?ketQua.entrySet().stream().filter(e->e.getValue()==DonViDieuTri.KetQua.HOAN_THANH)
                .map(e->e.getKey().soTien()).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add)
                :chotDot?tienDo.giaDot():null;
        var phi = ds.stream().filter(d -> d.getMaKHDTBaoGom() == null).map(ChiTietPhieuKham::tinhThanhTien)
                .reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);
        var snapshot = ds.stream().map(d -> new ServiceSnapshot(d.getMaCTPK(),d.getDichVu().getMaDV(),
                d.getDichVu().getTenDV(),d.getDichVu().getDonViTinh(),d.getSoLuong(),
                d.getDonGiaApDung(),d.getMaKHDTBaoGom(),d.getRang(),d.getPhamViHam(),d.getGhiChu())).toList();
        return new KiemTraKham(dot,chanDoan,phi,khoan,chotDot && khoan == null,snapshot,rang,tienDo,
                theoDichVu,List.copyOf(donVi),Map.copyOf(ketQua),buoi,theoDoi,hoaDonTong);
    }

    private TienDoDot tienDoDichVu(Connection c,PhieuKham p,DotDieuTriDAO.LienKet dot,
                                   Map<DonViDieuTri,DonViDieuTri.KetQua> ketQua,BuoiDieuTri.KetQuaTheoDoi theoDoi)throws SQLException {
        var buoi=new BuoiDieuTriDAO().theoDot(c,dot.maDot());
        int daXong=(int)buoi.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
        int sauChot=daXong+(int)buoi.stream().filter(b->p.getMaPhieuKham().equals(b.maPhieuKham())
                &&!"DA_KHAM".equals(b.trangThaiKham())&&(b.theoDoi()==null||theoDoi!=null&&theoDoi.daKiemTra())).count();
        var xong=ketQua.entrySet().stream().filter(e->e.getValue()==DonViDieuTri.KetQua.HOAN_THANH)
                .map(e->e.getKey().ma()).collect(java.util.stream.Collectors.toSet());
        boolean conDichVu=new DonViDieuTriDAO().theoPhacDo(c,dot.maKHDT()).stream().anyMatch(d->
                dot.maDot().equals(d.maDot())&&!d.daHoanThanh()&&!xong.contains(d.ma()));
        String lyDo=conDichVu?"Còn dịch vụ chưa hoàn thành.":sauChot<buoi.size()?"Còn buổi theo kế hoạch.":null;
        return new TienDoDot(daXong,sauChot,buoi.size(),lyDo,null);
    }

    public int luuNhap(String maPhieu, BanNhap b) throws SQLException, IOException {
        ghiKham(maPhieu,b,false,null,null,null,null);
        return b.phienBan() + 1;
    }

    public void chotLuot(String maPhieu, BanNhap b, boolean chotDot, KiemTraKham daXem) throws SQLException, IOException {
        ghiKham(maPhieu,b,chotDot,Objects.requireNonNull(daXem),null,null,null);
    }

    public void chotKemTaiKham(String ma,BanNhap b,boolean chotDot,KiemTraKham xem,DeXuatTaiKham dx,
            String maBuoi,LocalDate ngayBuoi)throws SQLException,IOException {
        ghiKham(ma,b,chotDot,Objects.requireNonNull(xem),dx,maBuoi,ngayBuoi);
    }

    public static BuoiDieuTri buoiKeTiep(KeHoachDieuTri k,String maPhieu){
        if(k.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN||k.getLucChotGia()==null)return null;
        var ds=k.getCacDot().stream().filter(d->!d.isChoXacNhanPhatSinh()&&d.getTrangThai()!=TrangThaiDot.BO_QUA)
                .flatMap(d->d.getCacBuoi().stream()).toList();
        boolean sau=Objects.equals(maPhieu,k.getMaPhieuKhamKhoiTao());
        for(int i=0;i<ds.size();i++)if(maPhieu.equals(ds.get(i).maPhieuKham())){
            ds=ds.subList(i+1,ds.size());sau=true;break;
        }
        return sau?ds.stream().filter(b->b.maPhieuKham()==null).findFirst().orElse(null):null;
    }

    private void luuTaiKham(Connection c,PhieuKham p,DeXuatTaiKham dx,String maBuoi,LocalDate ngayBuoi)throws SQLException {
        String ma=p.getMaPhieuKham();
        LocalDate homNay=LocalDate.now(dongHo);
        for(var n:new LocalDate[]{dx==null?null:dx.tuNgay(),ngayBuoi})
            if(n!=null&&(n.isBefore(homNay)||!n.isAfter(p.getNgayKham())))
                throw new IllegalArgumentException("Ngày tái khám phải sau ngày khám và từ hôm nay trở đi.");
        if(ngayBuoi!=null){
            var keHoach=new KeHoachDieuTriDAO().lay(c,p.getBenhNhan().getMaBN());
            boolean daLuu=false;
            for(var k:keHoach){
                var buoi=buoiKeTiep(k,ma);
                if(buoi==null||!buoi.maBuoi().equals(maBuoi))continue;
                if(!Objects.equals(k.getMaNhaSiLap(),p.getNhaSi().getMaNV())||k.getCacDot().stream()
                        .noneMatch(d->d.getMaDot().equals(buoi.maDot())&&d.getTrangThai()!=TrangThaiDot.HOAN_THANH))
                    throw new IllegalArgumentException("Chỉ nha sĩ phụ trách được cập nhật buổi của đợt còn hiệu lực.");
                if(buoi.tuNgay()!=null||buoi.maLH()!=null||buoi.trangThaiYeuCau()!=null)
                    throw new IllegalArgumentException("Buổi đã có ngày hoặc yêu cầu đặt lịch. Mở lại để kiểm tra.");
                new BuoiDieuTriDAO().capNhatNgayDuKien(c,maBuoi,ngayBuoi);
                DeXuatTaiKhamBUS.dongBoBuoi(c,k,buoi,ma,ngayBuoi,true,LocalDateTime.now(dongHo));
                daLuu=true;break;
            }
            if(!daLuu)throw new IllegalArgumentException("Buổi điều trị kế tiếp đã thay đổi.");
        }
        if(dx!=null){
            if(dx.maDotDieuTri()!=null||dx.maBuoi()!=null||dx.thoiLuongDuKien()<=0)
                throw new IllegalArgumentException("Đề xuất độc lập cần thời lượng dương.");
            var maDichVu=dx.dichVu().stream().map(DichVuLichHen::getMaDV).collect(java.util.stream.Collectors.toSet());
            for(var k:new KeHoachDieuTriDAO().lay(c,p.getBenhNhan().getMaBN())){
                var b=buoiKeTiep(k,ma);
                if(b==null)continue;
                var ngay=b.ngayHen()!=null?b.ngayHen():b.tuNgay();
                boolean cungDichVu=maDichVu.equals(new HashSet<>(b.dichVu()))
                        ||b.dichVu().isEmpty()&&b.theoDoi()!=null&&maDichVu.equals(Set.of(MA_KHAM_RANG));
                if(cungDichVu&&dx.tuNgay().equals(ngay)&&dx.thoiLuongDuKien()==b.thoiLuong())
                    throw new IllegalArgumentException("Đã có buổi cùng ngày, dịch vụ và thời lượng trong phác đồ.");
            }
            if(!new DeXuatTaiKhamDAO().lay(c,"WHERE dx.maPhieuKhamNguon=? AND dx.maDotDieuTri IS NULL AND dx.trangThai<>'DA_HUY'",ma).isEmpty())
                throw new IllegalArgumentException("Phiếu khám đã có đề xuất tái khám.");
            DeXuatTaiKhamBUS.taoTrongGiaoDich(c,p,ma,dx);
        }
    }

    private void ghiKham(String maPhieu,BanNhap b,boolean chotDot,KiemTraKham daXem,DeXuatTaiKham dx,String maBuoi,LocalDate ngayBuoi) throws SQLException, IOException {
        kiemBanNhap(b);
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                GiaoDichDAO.canDotNhieuLuot(c);
                var p = khoaPhieuDangKham(c,maPhieu);
                var nhap=new java.util.HashMap<String,DonViDieuTri.KetQua>();
                if(daXem!=null)daXem.ketQua().forEach((d,tt)->nhap.put(d.ma(),tt));
                var thucTe = tomTat(c,p,b,chotDot,daXem!=null,nhap,daXem==null?null:daXem.theoDoi());
                if (daXem != null && !daXem.equals(thucTe))
                    throw new IllegalArgumentException("Dịch vụ, sơ đồ hoặc khoản thu vừa thay đổi. Mở lại bước kiểm tra.");
                if(daXem!=null&&thucTe.thuTheoDichVu()){
                    if(thucTe.ketQua().size()!=thucTe.donVi().size())
                        throw new IllegalArgumentException("Chọn kết quả của từng dịch vụ trước khi hoàn tất.");
                    if(thucTe.dot()==null||!"DANG_THUC_HIEN".equals(thucTe.dot().trangThaiKeHoach())
                            ||!new TaiChinhKeHoachDAO().phanBoDayDu(c,thucTe.dot().maKHDT()))
                        throw new IllegalArgumentException("Phác đồ chưa xác nhận đủ giá hoặc không còn hiệu lực.");
                }else if(daXem!=null&&thucTe.dot()!=null){
                    var buoi=new BuoiDieuTriDAO().theoPhieu(c,maPhieu);
                    if(buoi!=null&&thucTe.dichVu().stream().noneMatch(d->thucTe.dot().maKHDT().equals(d.goi())
                            &&buoi.dichVu().contains(d.maDv())))
                        throw new IllegalArgumentException("Ghi nhận dịch vụ đã thực hiện của buổi trước khi hoàn tất khám.");
                }
                if(daXem!=null&&thucTe.buoi()!=null&&thucTe.buoi().theoDoi()!=null&&thucTe.theoDoi()==null)
                    throw new IllegalArgumentException("Chọn kết quả theo dõi trước khi hoàn tất.");
                phieuDAO.luuBanNhap(c,maPhieu,maNhaSi(),b.phienBan(),b.lamSan(),
                        b.nhapTay() == null ? "" : b.nhapTay(),thucTe.chanDoan(),b.ghiChu());
                if (daXem != null) {
                    var luc = LocalDateTime.now(dongHo);
                    if(thucTe.thuTheoDichVu())new DonViDieuTriDAO().ghiKetQua(c,maPhieu,thucTe.ketQua(),luc.toLocalDate(),
                            thucTe.thuTheoHoaDonTong());
                    if(thucTe.theoDoi()!=null)new BuoiDieuTriDAO().luuKetQuaTheoDoi(c,maPhieu,thucTe.theoDoi());
                    if(dx!=null||ngayBuoi!=null)luuTaiKham(c,p,dx,maBuoi,ngayBuoi);
                    chiTietDAO.xacNhanCaPhieu(c,maPhieu);
                    phieuDAO.hoanTat(c,maPhieu,maNhaSi(),b.lamSan(),thucTe.chanDoan(),b.ghiChu(),luc);
                    if (chotDot) new DotDieuTriDAO().hoanThanh(c,thucTe.dot().maDot(),maPhieu,maNhaSi(),luc);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public HoSoBenhAn layHoSo(String maPhieu) throws IOException, SQLException {
        maNhaSi();
        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
            PhieuKham phieu = kiemTraPhieu(ketNoi, maPhieu, false);
            HoSoBenhAn hoSo = hoSoDAO.timTheoBenhNhan(ketNoi, phieu.getBenhNhan().getMaBN(), false);
            if (hoSo == null)
                throw new IllegalArgumentException("Không tìm thấy hồ sơ bệnh án.");
            hoSo.setBenhNhan(phieu.getBenhNhan());
            return hoSo;
        }
    }

    public record TienSuYKhoa(String tienSu,String diUng,String canhBao,String thuoc,String dacBiet,String nhaKhoa){
        public static TienSuYKhoa tuHoSo(HoSoBenhAn h){
            return h==null?new TienSuYKhoa(null,null,null,null,null,null):new TienSuYKhoa(
                    h.getTienSuBenh(),h.getTienSuDiUng(),h.getGhiChuCanhBao(),h.getThuocDangDung(),h.getTinhTrangDacBiet(),h.getTienSuNhaKhoa());
        }
    }

    public HoSoBenhAn luuTienSu(String maPhieu, HoSoBenhAn banDangXem, String tienSu, String diUng, String canhBao)
            throws IOException, SQLException {
        var goc=TienSuYKhoa.tuHoSo(banDangXem);
        return luuTienSu(maPhieu,banDangXem,new TienSuYKhoa(tienSu,diUng,canhBao,goc.thuoc(),goc.dacBiet(),goc.nhaKhoa()));
    }

    public HoSoBenhAn luuTienSu(String maPhieu,HoSoBenhAn banDangXem,TienSuYKhoa nhap)throws IOException,SQLException {
        maNhaSi();
        kiemTraDoDai(nhap.tienSu(), 2000, "Tiền sử bệnh");
        kiemTraDoDai(nhap.diUng(), 2000, "Dị ứng");
        kiemTraDoDai(nhap.canhBao(), 1000, "Cảnh báo");
        kiemTraDoDai(nhap.thuoc(), 2000, "Thuốc đang sử dụng");
        kiemTraDoDai(nhap.dacBiet(), 2000, "Tình trạng đặc biệt");
        kiemTraDoDai(nhap.nhaKhoa(), 2000, "Tiền sử nha khoa và thói quen");
        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
            ketNoi.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(ketNoi);
                GiaoDichDAO.canLuocDoMoi(ketNoi);
                QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
                PhieuKham phieu = kiemTraPhieu(ketNoi, maPhieu, true);
                if (phieu.getTrangThaiKham() != TrangThaiKham.DANG_KHAM)
                    throw new IllegalArgumentException("Chỉ được sửa tiền sử khi phiếu đang khám.");
                kiemTraTrongCa(ketNoi, phieu);
                String maBN = phieu.getBenhNhan().getMaBN();
                HoSoBenhAn hienTai = hoSoDAO.timTheoBenhNhan(ketNoi, maBN, true);
                // Hồ sơ lâu dài có thể được nhiều Nha sĩ xem: chặn ghi đè bản vừa được người
                // khác sửa.
                if (hienTai == null || banDangXem == null
                        || !Objects.equals(hienTai.getMaHSBA(), banDangXem.getMaHSBA())
                        || !TienSuYKhoa.tuHoSo(hienTai).equals(TienSuYKhoa.tuHoSo(banDangXem)))
                    throw new IllegalArgumentException("Tiền sử vừa thay đổi. Mở lại lượt khám để xem bản mới.");
                hoSoDAO.capNhatTienSu(ketNoi,maBN,nhap.tienSu(),nhap.diUng(),nhap.canhBao());
                hoSoDAO.capNhatThongTinEMR(ketNoi,maBN,nhap.thuoc(),nhap.dacBiet(),nhap.nhaKhoa());
                HoSoBenhAn ketQua = hoSoDAO.timTheoBenhNhan(ketNoi, maBN, false);
                ketQua.setBenhNhan(phieu.getBenhNhan());
                ketNoi.commit();
                return ketQua;
            } catch (SQLException | RuntimeException loi) {
                ketNoi.rollback();
                throw loi;
            }
        }
    }

    public List<PhieuKham> layLichSu(String maPhieu, LocalDate tu, LocalDate den) throws IOException, SQLException {
        maNhaSi();
        if (tu == null || den == null || tu.isAfter(den))
            throw new IllegalArgumentException("Khoảng ngày lịch sử không hợp lệ.");
        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
            PhieuKham hienTai = kiemTraPhieu(ketNoi, maPhieu, false);
            // Chỉ đọc lịch sử của bệnh nhân thuộc phiếu được cấp quyền; không nhận maBN từ
            // GUI.
            List<PhieuKham> danhSach = phieuDAO.layLichSu(ketNoi, hienTai.getBenhNhan().getMaBN(), maPhieu, tu, den);
            for (PhieuKham lanKham : danhSach)
                lanKham.setDanhSachDichVu(chiTietDAO.layTheoPhieu(ketNoi, lanKham.getMaPhieuKham()));
            return danhSach;
        }
    }

    public record LuotLichSu(PhieuKham phieu,List<SoDoRangDAO.GhiNhan> rang,DotDieuTriDAO.LienKet dot,BuoiDieuTri buoi,
            List<DonViDieuTriDAO.KetQuaLichSu> ketQua,TrangThaiHoaDon thanhToan,
            boolean theoHoaDonPhacDo, String maHoaDonPhacDo, TrangThaiHoaDon taiChinhPhacDo) {
        public LuotLichSu(PhieuKham phieu,List<SoDoRangDAO.GhiNhan> rang,DotDieuTriDAO.LienKet dot,BuoiDieuTri buoi,
                           List<DonViDieuTriDAO.KetQuaLichSu> ketQua,TrangThaiHoaDon thanhToan){
            this(phieu,rang,dot,buoi,ketQua,thanhToan,false,null,null);
        }
    }

    public List<LuotLichSu> layLichSuEMR(String maPhieu)throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()){
            var hienTai=kiemTraPhieu(c,maPhieu,false);
            var phieu=phieuDAO.layLichSu(c,hienTai.getBenhNhan().getMaBN(),maPhieu,LocalDate.of(1900,1,1),LocalDate.now(dongHo));
            var rangDAO=new SoDoRangDAO();var dotDAO=new DotDieuTriDAO();
            var buoiDAO=new BuoiDieuTriDAO();var donViDAO=new DonViDieuTriDAO();var hdDAO=new HoaDonDAO();
            var ketQua=new ArrayList<LuotLichSu>();
            var taiChinh=new java.util.HashMap<String,HoaDon>();
            var daKiemTra=new java.util.HashSet<String>();
            for(var p:phieu){
                var ma=p.getMaPhieuKham();
                p.setDanhSachDichVu(chiTietDAO.layTheoPhieu(c,ma));
                var dot=dotDAO.theoPhieu(c,ma);
                String phacDo=dot==null?null:dot.maKHDT();
                if(phacDo!=null&&daKiemTra.add(phacDo)&&HoaDonDAO.thuTheoHoaDonTong(c,phacDo)){
                    String maHD=hdDAO.maHoaDonPhacDo(c,phacDo);
                    taiChinh.put(phacDo,maHD==null?null:hdDAO.tim(c,maHD,false));
                }
                var hd=taiChinh.get(phacDo);
                ketQua.add(new LuotLichSu(p,rangDAO.layGhiNhan(c,ma),dot,buoiDAO.theoPhieu(c,ma),
                        donViDAO.ketQuaTheoPhieu(c,ma),hdDAO.trangThaiTheoPhieu(c,ma),
                        taiChinh.containsKey(phacDo),hd==null?null:hd.getMaHD(),hd==null?null:hd.getTrangThai()));
            }
            return List.copyOf(ketQua);
        }
    }

    private static void kiemTraDoDai(String giaTri, int toiDa, String ten) {
        if (giaTri != null && giaTri.length() > toiDa)
            throw new IllegalArgumentException(ten + " tối đa " + toiDa + " ký tự.");
    }

    public void kiemTraTrongCa(Connection c, PhieuKham p) throws SQLException {
        if (p.getMaPC() == null)
            throw new IllegalArgumentException(
                    "Phiếu cũ chưa xác định ca gốc. Cần rà soát liên kết phân công trong SQL trước khi sửa.");
        PhanCongDAO phanCong = new PhanCongDAO();
        PhanCong ca = phanCong.timTheoMa(c, p.getMaPC());
        LocalDateTime luc = LocalDateTime.now(dongHo).withNano(0);
        String maNV = p.getNhaSi().getMaNV();
        boolean caGocHopLe = ca != null && ca.getPhong() != null && p.getPhong() != null
                && maNV.equals(ca.getNhanVien().getMaNV())
                && p.getPhong().getMaPhong().equals(ca.getPhong().getMaPhong());
        if (caGocHopLe) {
            if (dangTrongCa(ca, luc)) return;
            // Giữ ngày khám, phòng và mã ca gốc của lượt. Ca đang làm chỉ xác định quyền tiếp tục ghi.
            if (p.getTrangThaiKham() == TrangThaiKham.DANG_KHAM
                    && !luc.isBefore(ca.getNgayLam().atTime(ca.getGioKetThuc()))
                    && phanCong.layCa(c, luc.toLocalDate()).stream().anyMatch(
                            caMoi -> maNV.equals(caMoi.getNhanVien().getMaNV()) && dangTrongCa(caMoi, luc)))
                return;
        }
        throw new IllegalArgumentException("Thao tác này chỉ được thực hiện trong ca khám được phân công.");
    }

    private static boolean dangTrongCa(PhanCong ca, LocalDateTime luc) {
        return ca.getNgayLam().equals(luc.toLocalDate())
                && !luc.toLocalTime().isBefore(ca.getGioBatDau())
                && luc.toLocalTime().isBefore(ca.getGioKetThuc());
    }

    public boolean coTheSuaTienSu(String maPhieu) throws IOException, SQLException {
        try (Connection c = ConnectDB.layKetNoi()) {
            PhieuKham p = kiemTraPhieu(c, maPhieu, false);
            if (p.getTrangThaiKham() != TrangThaiKham.DANG_KHAM || phieuDAO.coHoaDon(c, maPhieu))
                return false;
            try {
                kiemTraTrongCa(c, p);
                return true;
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
    }
}
