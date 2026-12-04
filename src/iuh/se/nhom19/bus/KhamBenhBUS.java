package iuh.se.nhom19.bus;

import iuh.se.nhom19.entity.enums.*;

import java.math.BigDecimal;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import java.util.UUID;
import java.util.TreeMap;
import java.util.TreeSet;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.record.BuoiDieuTri;
import iuh.se.nhom19.entity.record.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.record.TinhTrangRang;
import iuh.se.nhom19.utils.PhienDangNhap;
import iuh.se.nhom19.utils.ThoiGian;

public class KhamBenhBUS {
    public record DichVuThucTe(String maChiTiet, String maDV, int soLuong, String ghiChu, Set<Integer> rang,
            String phamViHam, boolean trongGoi, List<TinhTrangRang> ghiNhan, List<ServiceSnapshot> dongDaXem,
            BigDecimal tongGiaDaXem) {
        public DichVuThucTe(String maChiTiet, String maDV, int soLuong, String ghiChu, Set<Integer> rang,
                String phamViHam, boolean trongGoi, List<TinhTrangRang> ghiNhan) {
            this(maChiTiet, maDV, soLuong, ghiChu, rang, phamViHam, trongGoi, ghiNhan, List.of(),null);
        }
        public DichVuThucTe {
            rang=rang==null?Set.of():Set.copyOf(rang);
            ghiNhan=ghiNhan==null?List.of():List.copyOf(ghiNhan);
            dongDaXem=List.copyOf(dongDaXem);
        }
    }
    public record BanNhap(int phienBan, String lamSan, String nhapTay, String ghiChu) { }
    public record KiemTraKham(DotDieuTriDAO.LienKet dot, String chanDoan, java.math.BigDecimal phiRieng,
            java.math.BigDecimal khoanDot, boolean choGia, List<ServiceSnapshot> dichVu, List<TinhTrangRang> rang) { }
    public record ServiceSnapshot(String id, String maDv, String ten, String donVi, int soLuong, java.math.BigDecimal donGia, String goi,
            Set<Integer> rang, String ham, String ghiChu, String dot, boolean daThucHien) {
        public ServiceSnapshot(String id,String maDv,String ten,String donVi,int soLuong,BigDecimal donGia,String goi,
                Set<Integer> rang,String ham,String ghiChu) {
            this(id,maDv,ten,donVi,soLuong,donGia,goi,rang,ham,ghiChu,null,true);
        }

        public static ServiceSnapshot tu(ChiTietPhieuKham d) {
            return new ServiceSnapshot(d.getMaCTPK(),d.getDichVu().getMaDV(),d.getTenDichVuKhiKham(),
                    d.getDonViKhiKham(),d.getSoLuong(),d.getDonGiaApDung(),d.getMaKHDTBaoGom(),
                    d.getRang(),d.getPhamViHam(),d.getGhiChu(),d.getMaDotBaoGom(),d.isDaThucHien());
        }
    }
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

    PhieuKham kiemTraPhieu(Connection ketNoi, String maPhieu, boolean khoa) throws SQLException {
        String maNV = QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
        PhieuKham phieu = phieuDAO.timTheoMa(ketNoi, maPhieu, khoa);
        if (phieu == null || !maNV.equals(phieu.getNhaSi().getMaNV()))
            throw new IllegalArgumentException("Không tìm thấy phiếu thuộc Nha sĩ đang đăng nhập.");
        return phieu;
    }

    PhieuKham khoaPhieuDangKham(Connection ketNoi, String maPhieu) throws SQLException {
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
        return luuDichVu(maPhieu,maCTPK,maDV,soLuong,ghiChu,rang,null);
    }

    public List<ChiTietPhieuKham> luuDichVuThucTe(String maPhieu, DichVuThucTe dv) throws IOException, SQLException {
        return luuDichVu(maPhieu,dv.maChiTiet(),dv.maDV(),dv.soLuong(),dv.ghiChu(),dv.rang(),dv);
    }

    public List<ChiTietPhieuKham> luuDichVuTrongBuoi(String maPhieu,DichVuThucTe dv,String maDot,String maBuoi)
            throws IOException,SQLException {
        if(!dv.trongGoi()||maDot==null)throw new IllegalArgumentException("Chọn đợt điều trị để lưu dịch vụ.");
        return luuDichVu(maPhieu,dv.maChiTiet(),dv.maDV(),dv.soLuong(),dv.ghiChu(),dv.rang(),dv,maDot,maBuoi);
    }

    private List<ChiTietPhieuKham> luuDichVu(String maPhieu,String maCTPK,String maDV,int soLuong,String ghiChu,
            java.util.Set<Integer> rang,DichVuThucTe thucTe) throws IOException,SQLException {
        return luuDichVu(maPhieu,maCTPK,maDV,soLuong,ghiChu,rang,thucTe,null,null);
    }

    private List<ChiTietPhieuKham> luuDichVu(String maPhieu,String maCTPK,String maDV,int soLuong,String ghiChu,
            Set<Integer> rang,DichVuThucTe thucTe,String maDotChon,String maBuoiChon) throws IOException,SQLException {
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
                var daXem=thucTe==null?List.<ServiceSnapshot>of():thucTe.dongDaXem();
                var cacMa=daXem.stream().map(ServiceSnapshot::id).collect(java.util.stream.Collectors.toSet());
                var cacDongCu=layDongCanSua(daLuu,cu,cacMa);
                if(!daXem.isEmpty()&&!new HashSet<>(daXem).equals(
                        cacDongCu.stream().map(ServiceSnapshot::tu).collect(java.util.stream.Collectors.toSet())))
                    throw new IllegalArgumentException("Dịch vụ vừa thay đổi. Mở lại dòng trước khi lưu.");
                if (thucTe!=null && cu!=null && cu.getMaKHDTBaoGom()!=null) {
                    if (cu.getMaDotBaoGom()==null)
                        throw new IllegalArgumentException("Dịch vụ đã chuyển sang phác đồ. Mở phác đồ để xem phạm vi.");
                    var rangCu=new TreeSet<Integer>();
                    cacDongCu.forEach(d->rangCu.addAll(d.getRang()));
                    if (!thucTe.trongGoi() || !cu.getDichVu().getMaDV().equals(maDV)
                            || !rangCu.equals(lienKet) || !Objects.equals(cu.getPhamViHam(),thucTe.phamViHam())
                            || soLuong!=cacDongCu.stream().mapToInt(ChiTietPhieuKham::getSoLuong).sum())
                        throw new IllegalArgumentException("Phạm vi và nguồn phí của dịch vụ trong phác đồ đã chốt.");
                }
                if (thucTe == null && cu != null && MA_KHAM_RANG.equals(cu.getDichVu().getMaDV())
                        && (!MA_KHAM_RANG.equals(maDV) || soLuong != 1))
                    throw new IllegalArgumentException("Giữ dịch vụ Khám răng cơ bản với số lượng 1.");
                if (MA_KHAM_RANG.equals(maDV) && soLuong != 1)
                    throw new IllegalArgumentException("Khám răng cơ bản có số lượng 1.");
                DichVu dichVu = dichVuDAO.timTheoMa(ketNoi, maDV);
                boolean cungDichVu = cu != null && cu.getDichVu().getMaDV().equals(maDV);
                if(thucTe==null && cu!=null && cu.getMaKHDTBaoGom()!=null && !cungDichVu)throw new IllegalArgumentException("Chuyển dòng về phát sinh ngoài gói trước khi đổi dịch vụ.");
                var keHoach=new KeHoachDieuTriDAO();
                if(maDotChon!=null){
                    GiaoDichDAO.canDotNhieuLuot(ketNoi);
                    ganDotTrongGiaoDich(ketNoi,phieu,maDotChon,maBuoiChon);
                }
                DotDieuTriDAO.LienKet dot = thucTe!=null&&thucTe.trongGoi()
                        ?new DotDieuTriDAO().theoPhieu(ketNoi,maPhieu):null;
                DongBaoGiaDieuTri baoGia=null;
                if(dot!=null&&KeHoachDieuTriDAO.coBaoGia(ketNoi))
                    baoGia=keHoach.baoGiaDot(ketNoi,dot.maDot()).stream()
                            .filter(r->r.maDV().equals(maDV)).findFirst().orElse(null);
                if (dichVu == null || (!dichVu.isDangApDung() && !cungDichVu && baoGia==null))
                    throw new IllegalArgumentException("Chọn dịch vụ đang áp dụng.");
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
                        if (dot == null || cu!=null&&cu.getMaDotBaoGom()!=null&&!cu.getMaDotBaoGom().equals(dot.maDot())
                                || !dot.maBN().equals(phieu.getBenhNhan().getMaBN())
                                || !"DANG_THUC_HIEN".equals(dot.trangThaiDot())
                                || !"DANG_THUC_HIEN".equals(dot.trangThaiKeHoach()))
                            throw new IllegalArgumentException("Liên kết với đợt đang điều trị trước khi ghi dịch vụ trong gói.");
                        if (!keHoach.dichVuThuocDot(ketNoi,dot.maKHDT(),dot.maDot(),maDV))
                            throw new IllegalArgumentException("Dịch vụ không thuộc phạm vi của đợt đã chọn.");
                        var buoi=new BuoiDieuTriDAO().theoPhieu(ketNoi,maPhieu);
                        if(buoi!=null&&!buoi.dichVu().contains(maDV))
                            throw new IllegalArgumentException("Dịch vụ không nằm trong buổi điều trị này.");
                        if(baoGia!=null){
                            if(lienKet!=null&&!baoGia.rang().containsAll(lienKet)
                                    ||!Objects.equals(baoGia.ham(),thucTe.phamViHam()))
                                throw new IllegalArgumentException("Răng hoặc hàm nằm ngoài phạm vi báo giá đã xác nhận.");
                            if(!baoGia.tinhTheoRang()){
                                int daLam=buoi==null&&baoGia.rang().isEmpty()
                                        ?soLuongDaLam(dichVuDotDaKham(ketNoi,dot.maDot()),maDV):0;
                                if(soLuong+daLam>baoGia.soLuong())
                                    throw new IllegalArgumentException("Số lượng vượt báo giá đã xác nhận.");
                            }
                        }
                    } else if(KeHoachDieuTriDAO.coBaoGia(ketNoi)&&keHoach.lay(ketNoi,phieu.getBenhNhan().getMaBN()).stream()
                            .filter(k->k.isTinhTheoDonVi()&&Set.of(TrangThaiKeHoach.DANG_THUC_HIEN,
                                    TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI,TrangThaiKeHoach.TAM_DUNG).contains(k.getTrangThai()))
                            .flatMap(k->k.getCacDot().stream()).filter(d->d.getTrangThai()!=TrangThaiDot.HOAN_THANH)
                            .flatMap(d->d.getBaoGia().stream()).anyMatch(r->r.maDV().equals(maDV)
                                &&trungPhamVi(r,lienKet,thucTe.phamViHam()))) {
                        throw new IllegalArgumentException("Dịch vụ và phạm vi đã có trong phác đồ. Ghi nhận theo đợt điều trị.");
                    }
                }
                // Không nhận giá từ GUI. Sửa cùng dịch vụ giữ giá đã chốt ở lần thêm.
                var gia=baoGia!=null?baoGia.donGia():cungDichVu?cu.getDonGiaApDung():dichVu.getDonGia();
                var cacDong=lapDongDichVu(phieu,dichVu,cacDongCu,lienKet,dichVu.tinhTheoRang()&&lienKet!=null,
                        baoGia,soLuong,gia,ghiChu,daLuu);
                var maCu=cacDongCu.stream().map(ChiTietPhieuKham::getMaCTPK).collect(java.util.stream.Collectors.toSet());
                var maMoi=cacDong.stream().map(ChiTietPhieuKham::getMaCTPK).collect(java.util.stream.Collectors.toSet());
                var tong=cacDong.stream().map(ChiTietPhieuKham::tinhThanhTien).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);
                if(thucTe!=null&&thucTe.tongGiaDaXem()!=null&&thucTe.tongGiaDaXem().compareTo(tong)!=0)
                    throw new IllegalArgumentException("Giá dịch vụ vừa thay đổi. Mở lại để xem giá mới trước khi lưu.");
                for(var dong:daLuu)if(!maCu.contains(dong.getMaCTPK()))tong=tong.add(dong.tinhThanhTien());
                iuh.se.nhom19.utils.ThoiGian.kiemTraTien(tong);
                var soDo = new SoDoRangDAO();
                for(var dong:cacDongCu)if(!maMoi.contains(dong.getMaCTPK()))
                    chiTietDAO.xoa(ketNoi,maPhieu,dong.getMaCTPK());
                for(var moi:cacDong){
                    chiTietDAO.luu(ketNoi,moi,!maCu.contains(moi.getMaCTPK()));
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

    static boolean trungPhamVi(DongBaoGiaDieuTri r,Set<Integer> rang,String ham) {
        if(!r.rang().isEmpty()&&rang!=null&&!rang.isEmpty())return !java.util.Collections.disjoint(r.rang(),rang);
        return r.ham()==null||ham==null||r.ham().equals(ham)||"Hai hàm".equals(r.ham())||"Hai hàm".equals(ham);
    }

    public static boolean cungNhomDichVu(ChiTietPhieuKham a,ChiTietPhieuKham b) {
        return a==b || a.getNhomRangApDung()!=null && b.getNhomRangApDung()!=null
                && a.getDichVu().getMaDV().equals(b.getDichVu().getMaDV())
                && Objects.equals(a.getMaKHDTBaoGom(),b.getMaKHDTBaoGom())
                && Objects.equals(a.getMaDotBaoGom(),b.getMaDotBaoGom())
                && Objects.equals(a.getPhamViHam(),b.getPhamViHam());
    }

    private static List<ChiTietPhieuKham> layDongCanSua(List<ChiTietPhieuKham> daLuu,ChiTietPhieuKham cu,Set<String> ma) {
        if(cu==null) {
            if(!ma.isEmpty())throw new IllegalArgumentException("Không có dòng dịch vụ để cập nhật.");
            return List.of();
        }
        if(ma.isEmpty())return List.of(cu);
        var nhom=daLuu.stream().filter(d->cungNhomDichVu(cu,d)).toList();
        if(!ma.equals(nhom.stream().map(ChiTietPhieuKham::getMaCTPK).collect(java.util.stream.Collectors.toSet())))
            throw new IllegalArgumentException("Nhóm dịch vụ vừa thay đổi. Mở lại phiếu trước khi sửa.");
        return nhom;
    }

    public static boolean dungGiaNhom(DichVu dv,List<ChiTietPhieuKham> cacDongCu) {
        var cungDichVu=cacDongCu.stream().filter(d->dv.getMaDV().equals(d.getDichVu().getMaDV())).toList();
        return cungDichVu.isEmpty()?dv.isGiaTheoNhomRang():cungDichVu.getFirst().getNhomRangApDung()!=null;
    }

    public static Map<Integer,BigDecimal> giaNhomDichVu(DichVu dv,Set<Integer> rang,List<ChiTietPhieuKham> cacDongCu) {
        if(!dungGiaNhom(dv,cacDongCu))return Map.of();
        var gia=new TreeMap<>(dv.giaRangDaCauHinh(rang));
        for(var cu:cacDongCu)if(dv.getMaDV().equals(cu.getDichVu().getMaDV())&&cu.getNhomRangApDung()!=null)
            for(int n:rang)if(NhomRang.theoFDI(n)==cu.getNhomRangApDung())gia.put(n,cu.getDonGiaApDung());
        return gia;
    }

    private List<ChiTietPhieuKham> lapDongDichVu(PhieuKham phieu,DichVu dv,List<ChiTietPhieuKham> cacDongCu,
            Set<Integer> rang,boolean theoRang,DongBaoGiaDieuTri baoGia,int soLuong,java.math.BigDecimal gia,
            String ghiChu,List<ChiTietPhieuKham> daLuu){
        var conLai=daLuu.stream().filter(d->!cacDongCu.contains(d)&&d.getDichVu().getMaDV().equals(dv.getMaDV())).toList();
        boolean nhom=theoRang&&(baoGia==null?dungGiaNhom(dv,cacDongCu):!baoGia.giaRang().isEmpty());
        if(!nhom){
            if(!conLai.isEmpty())throw new IllegalArgumentException("Dịch vụ đã có trong phiếu. Chọn Sửa dịch vụ để cập nhật.");
            return List.of(taoDongDichVu(phieu,dv,cacDongCu.isEmpty()?null:cacDongCu.getFirst(),soLuong,gia,ghiChu,rang,null));
        }
        var giaRang=baoGia==null?giaNhomDichVu(dv,rang,cacDongCu):baoGia.giaRang();
        var theoNhom=new EnumMap<NhomRang,Set<Integer>>(NhomRang.class);
        for(int n:rang)theoNhom.computeIfAbsent(NhomRang.theoFDI(n),k->new TreeSet<>()).add(n);
        var giu=new EnumMap<NhomRang,ChiTietPhieuKham>(NhomRang.class);
        var thay=new ArrayList<ChiTietPhieuKham>();
        for(var cu:cacDongCu){
            if(cu.getNhomRangApDung()!=null&&theoNhom.containsKey(cu.getNhomRangApDung()))
                giu.put(cu.getNhomRangApDung(),cu);
            else thay.add(cu);
        }
        var ds=new ArrayList<ChiTietPhieuKham>();
        for(var x:theoNhom.entrySet()){
            if(conLai.stream().anyMatch(d->d.getNhomRangApDung()==null||d.getNhomRangApDung()==x.getKey()))
                throw new IllegalArgumentException("Nhóm răng đã có trên phiếu. Chọn Sửa dịch vụ để cập nhật.");
            var dsRang=x.getValue();
            var giaNhom=giaRang.get(dsRang.iterator().next());
            if(giaNhom==null)throw new IllegalArgumentException("Chưa có giá cấu hình cho "+x.getKey()+".");
            for(int n:dsRang)if(giaRang.get(n)==null||giaNhom.compareTo(giaRang.get(n))!=0)
                throw new IllegalArgumentException("Giá của cùng một nhóm răng chưa đồng nhất.");
            var cu=giu.get(x.getKey());
            if(cu==null&&!thay.isEmpty())cu=thay.removeFirst();
            ds.add(taoDongDichVu(phieu,dv,cu,dsRang.size(),giaNhom,ghiChu,dsRang,x.getKey()));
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

    static void kiemTraPhamVi(DichVu dv, Set<Integer> rang, String ham) {
        boolean canRang = dv.tinhTheoRang() || dv.getPhamVi() == DichVu.PhamVi.RANG;
        if (canRang && (rang == null || rang.isEmpty()))
            throw new IllegalArgumentException("Chọn ít nhất một răng FDI.");
        if (!canRang && rang != null && !rang.isEmpty())
            throw new IllegalArgumentException("Dịch vụ này không dùng vị trí FDI.");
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
        return xoaDichVu(maPhieu,maCTPK,Set.of());
    }

    public List<ChiTietPhieuKham> xoaDichVu(String maPhieu,String maCTPK,Set<String> cacMa) throws IOException,SQLException {
        maNhaSi();
        try (Connection ketNoi = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
            ketNoi.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(ketNoi);
                GiaoDichDAO.canLuocDoMoi(ketNoi);
                QuyenBUS.kiemTra(ketNoi, phien, ChucVu.NHA_SI);
                khoaPhieuDangKham(ketNoi, maPhieu);
                var ds=chiTietDAO.layTheoPhieu(ketNoi,maPhieu);
                var dongChon=ds.stream().filter(d->d.getMaCTPK().equals(maCTPK)).findFirst().orElseThrow(
                        ()->new IllegalArgumentException("Không tìm thấy dịch vụ trong phiếu."));
                if(dongChon.getMaKHDTBaoGom()!=null&&dongChon.getMaDotBaoGom()==null&&GiaoDichDAO.coDotNhieuLuot(ketNoi))
                    throw new IllegalArgumentException("Dịch vụ đã chuyển sang phác đồ; xem phác đồ để điều chỉnh.");
                for(var dong:layDongCanSua(ds,dongChon,cacMa))chiTietDAO.xoa(ketNoi,maPhieu,dong.getMaCTPK());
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
                if (!dichVuDaLuu.isEmpty()) {
                    chiTietDAO.chotThongTinDichVu(ketNoi, maPhieu);
                    dichVuDaLuu = chiTietDAO.layTheoPhieu(ketNoi, maPhieu);
                }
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
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                GiaoDichDAO.canDotNhieuLuot(c);
                PhieuKham p = khoaPhieuDangKham(c,maPhieu);
                ganDotTrongGiaoDich(c,p,maDot,maBuoi);
                var dot = new DotDieuTriDAO().theoPhieu(c,maPhieu);
                c.commit();
                return dot;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static void ganDotTrongGiaoDich(Connection c,PhieuKham p,String maDot,String maBuoi) throws SQLException {
        String maPhieu=p.getMaPhieuKham();
        var dao=new DotDieuTriDAO();
        var daoBuoi=new BuoiDieuTriDAO();
        var ds=daoBuoi.theoDot(c,maDot);
        var chon=ds.stream().filter(b->b.maBuoi().equals(maBuoi)).findFirst().orElse(null);
        if((!ds.isEmpty()||maBuoi!=null)&&(chon==null||chon.maPhieuKham()!=null&&!maPhieu.equals(chon.maPhieuKham())
                ||chon.maLH()!=null&&!"DA_HUY".equals(chon.trangThaiLich())&&!chon.maLH().equals(p.getMaLH())))
            throw new IllegalArgumentException("Chọn buổi chưa có phiếu và chưa có lịch khác.");
        if(chon!=null){
            var cu=daoBuoi.theoPhieu(c,maPhieu);
            if(cu!=null&&!cu.maBuoi().equals(chon.maBuoi()))
                throw new IllegalArgumentException("Phiếu đã liên kết với buổi khác.");
        }
        var dot=dao.tim(c,maDot);
        DeXuatTaiKhamBUS.ganLuot(c,p,dot);
        if(chon!=null)daoBuoi.ganPhieu(c,chon.maBuoi(),maPhieu);
        ganPhamViDaChuyen(c,maPhieu,dot.maKHDT(),maDot,chon);
    }

    static void ganPhamViDaChuyen(Connection c,String maPhieu,String maPhacDo,String maDot,BuoiDieuTri buoi)
            throws SQLException {
        if(!KeHoachDieuTriDAO.coBaoGia(c))return;
        var chiTiet=new ChiTietPhieuKhamDAO();
        var baoGia=new KeHoachDieuTriDAO().baoGiaDot(c,maDot);
        for(var d:chiTiet.layTheoPhieu(c,maPhieu)){
            String maDV=d.getDichVu().getMaDV();
            if(!maPhacDo.equals(d.getMaKHDTBaoGom())||d.getMaDotBaoGom()!=null
                    ||buoi!=null&&!buoi.dichVu().contains(maDV))continue;
            if(baoGia.stream().anyMatch(r->maDV.equals(r.maDV())&&r.rang().containsAll(d.getRang())
                    &&Objects.equals(r.ham(),d.getPhamViHam())&&r.soLuong()>=d.getSoLuong()))
                chiTiet.ganDotDaChuyen(c,maPhieu,d.getMaCTPK(),maPhacDo,maDot);
        }
    }

    public record PhamViDot(DongBaoGiaDieuTri baoGia, Set<Integer> rangConLai, int soLuongConLai) { }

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
                if(buoi!=null&&sl==0)sl=row.soLuong();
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
            chiTietDAO.layTheoPhieu(c,ma).stream().filter(d->maDot.equals(d.getMaDotBaoGom())).forEach(out::add);
        return out;
    }

    private static int soLuongDaLam(List<ChiTietPhieuKham> ds,String maDV){
        return ds.stream().filter(d->d.getDichVu().getMaDV().equals(maDV)).mapToInt(ChiTietPhieuKham::getSoLuong).sum();
    }

    private void kiemTraDuPhamVi(Connection c,String maDot,List<ChiTietPhieuKham> hienTai) throws SQLException {
        if(!KeHoachDieuTriDAO.coBaoGia(c))return;
        var baoGia=new KeHoachDieuTriDAO().baoGiaDot(c,maDot);
        if(baoGia.isEmpty())return;
        var daLam=dichVuDotDaKham(c,maDot);
        hienTai.stream().filter(d->maDot.equals(d.getMaDotBaoGom())).forEach(daLam::add);
        for(var row:baoGia){
            var rang=new java.util.HashSet<Integer>();
            daLam.stream().filter(d->d.getDichVu().getMaDV().equals(row.maDV())).forEach(d->rang.addAll(d.getRang()));
            if(!rang.containsAll(row.rang())||!row.tinhTheoRang()&&soLuongDaLam(daLam,row.maDV())<row.soLuong())
                throw new IllegalArgumentException("Còn phạm vi chưa thực hiện trong đợt: "+row.ten()+".");
        }
    }

    public static String chanDoanTuRang(String nhapTay, List<TinhTrangRang> rang) {
        String tay = nhapTay == null ? "" : nhapTay.strip();
        var daCo = new java.util.HashSet<String>();
        tay.lines().map(KhamBenhBUS::chuanDong).forEach(daCo::add);
        var auto = rang.stream().filter(d -> d.tinhTrang()!=null && !d.tinhTrang().isBlank()
                        && !d.tinhTrang().strip().equalsIgnoreCase("Bình thường")
                        && !d.tinhTrang().strip().equalsIgnoreCase("Chưa ghi nhận"))
                .sorted(java.util.Comparator.comparingInt(TinhTrangRang::soRangFDI))
                .map(d -> "Răng " + d.soRangFDI() + ": " + d.tinhTrang())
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
        kiemBanNhap(b);
        try (Connection c = ConnectDB.layKetNoi()) {
            GiaoDichDAO.canDotNhieuLuot(c);
            var p = kiemTraPhieu(c,maPhieu,false);
            if (p.getTrangThaiKham() != TrangThaiKham.DANG_KHAM || p.getPhienBanNhap() != b.phienBan())
                throw new IllegalArgumentException("Phiếu hoặc bản nháp vừa thay đổi. Mở lại phiếu.");
            return tomTat(c,p,b,chotDot);
        }
    }

    private KiemTraKham tomTat(Connection c, PhieuKham p, BanNhap b, boolean chotDot) throws SQLException {
        var ds = chiTietDAO.layTheoPhieu(c,p.getMaPhieuKham());
        var rang = new SoDoRangDAO().lay(c,p.getMaPhieuKham());
        String chanDoan = chanDoanTuRang(b.nhapTay(),rang);
        kiemTraDoDai(chanDoan,2000,"Chẩn đoán tổng hợp");
        var dot = new DotDieuTriDAO().theoPhieu(c,p.getMaPhieuKham());
        if (chotDot && (dot == null || !"DANG_THUC_HIEN".equals(dot.trangThaiDot())
                || !"DANG_THUC_HIEN".equals(dot.trangThaiKeHoach())))
            throw new IllegalArgumentException("Chỉ hoàn thành đợt đang điều trị của lượt này.");
        if(chotDot)kiemTraDuPhamVi(c,dot.maDot(),ds);
        if(chotDot&&new BuoiDieuTriDAO().theoDot(c,dot.maDot()).stream().anyMatch(buoi->
                !"DA_KHAM".equals(buoi.trangThaiKham())&&!p.getMaPhieuKham().equals(buoi.maPhieuKham())))
            throw new IllegalArgumentException("Còn buổi điều trị chưa hoàn thành trong đợt.");
        var taiChinh = new TaiChinhKeHoachDAO();
        var khoan = chotDot ? taiChinh.khoanPhanBo(c,dot.maKHDT(),dot.maDot()) : null;
        var phi = ds.stream().filter(d -> d.getMaKHDTBaoGom() == null).map(ChiTietPhieuKham::tinhThanhTien)
                .reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);
        var snapshot = ds.stream().map(ServiceSnapshot::tu).toList();
        return new KiemTraKham(dot,chanDoan,phi,khoan,chotDot && khoan == null,snapshot,rang);
    }

    public int luuNhap(String maPhieu, BanNhap b) throws SQLException, IOException {
        ghiKham(maPhieu,b,false,null);
        return b.phienBan() + 1;
    }

    public void chotLuot(String maPhieu, BanNhap b, boolean chotDot, KiemTraKham daXem) throws SQLException, IOException {
        ghiKham(maPhieu,b,chotDot,Objects.requireNonNull(daXem));
    }

    private void ghiKham(String maPhieu, BanNhap b, boolean chotDot, KiemTraKham daXem) throws SQLException, IOException {
        kiemBanNhap(b);
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                GiaoDichDAO.canDotNhieuLuot(c);
                var p = khoaPhieuDangKham(c,maPhieu);
                var thucTe = tomTat(c,p,b,chotDot);
                if (daXem != null && !daXem.equals(thucTe))
                    throw new IllegalArgumentException("Dịch vụ, sơ đồ hoặc khoản thu vừa thay đổi. Mở lại bước kiểm tra.");
                phieuDAO.luuBanNhap(c,maPhieu,maNhaSi(),b.phienBan(),b.lamSan(),
                        b.nhapTay() == null ? "" : b.nhapTay(),thucTe.chanDoan(),b.ghiChu());
                if (daXem != null) {
                    var luc = LocalDateTime.now(dongHo);
                    chiTietDAO.xacNhanCaPhieu(c,maPhieu);
                    chiTietDAO.chotThongTinDichVu(c,maPhieu);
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

    public HoSoBenhAn luuTienSu(String maPhieu, HoSoBenhAn banDangXem, String tienSu, String diUng, String canhBao)
            throws IOException, SQLException {
        maNhaSi();
        kiemTraDoDai(tienSu, 2000, "Tiền sử bệnh");
        kiemTraDoDai(diUng, 2000, "Dị ứng");
        kiemTraDoDai(canhBao, 1000, "Cảnh báo");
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
                        || !Objects.equals(hienTai.getTienSuBenh(), banDangXem.getTienSuBenh())
                        || !Objects.equals(hienTai.getTienSuDiUng(), banDangXem.getTienSuDiUng())
                        || !Objects.equals(hienTai.getGhiChuCanhBao(), banDangXem.getGhiChuCanhBao()))
                    throw new IllegalArgumentException("Tiền sử vừa thay đổi. Bấm Làm mới để xem lại trước khi lưu.");
                hoSoDAO.capNhatTienSu(ketNoi, maBN, tienSu, diUng, canhBao);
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

    private static void kiemTraDoDai(String giaTri, int toiDa, String ten) {
        if (giaTri != null && giaTri.length() > toiDa)
            throw new IllegalArgumentException(ten + " tối đa " + toiDa + " ký tự.");
    }

    void kiemTraTrongCa(Connection c, PhieuKham p) throws SQLException {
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
