package iuh.se.nhom19.bus;

import iuh.se.nhom19.entity.enums.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.*;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.PhienDangNhap;
import iuh.se.nhom19.utils.ThoiGian;

public class KhamBenhBUS {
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
        maNhaSi();
        final java.util.Set<Integer> lienKet=rang==null?null:java.util.Set.copyOf(rang);
        if(lienKet!=null && lienKet.stream().anyMatch(f->!TinhTrangRang.hopLe(f)))throw new IllegalArgumentException("Răng FDI không hợp lệ.");
        if (soLuong <= 0)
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
                List<ChiTietPhieuKham> daLuu = chiTietDAO.layTheoPhieu(ketNoi, maPhieu);
                ChiTietPhieuKham cu = null;
                for (ChiTietPhieuKham dong : daLuu) {
                    if (dong.getMaCTPK().equals(maCTPK))
                        cu = dong;
                    if (dong.getDichVu().getMaDV().equals(maDV) && !dong.getMaCTPK().equals(maCTPK))
                        throw new IllegalArgumentException("Dịch vụ đã có trong phiếu. Chọn dòng đó và bấm Sửa.");
                }
                if (maCTPK != null && cu == null)
                    throw new IllegalArgumentException("Dịch vụ không thuộc phiếu đang khám.");
                if (cu != null && MA_KHAM_RANG.equals(cu.getDichVu().getMaDV())
                        && (!MA_KHAM_RANG.equals(maDV) || soLuong != 1))
                    throw new IllegalArgumentException("Giữ dịch vụ Khám răng cơ bản với số lượng 1.");
                if (MA_KHAM_RANG.equals(maDV) && soLuong != 1)
                    throw new IllegalArgumentException("Khám răng cơ bản có số lượng 1.");
                DichVu dichVu = dichVuDAO.timTheoMa(ketNoi, maDV);
                boolean cungDichVu = cu != null && cu.getDichVu().getMaDV().equals(maDV);
                if(cu!=null && cu.getMaKHDTBaoGom()!=null && !cungDichVu)throw new IllegalArgumentException("Chuyển dòng về phát sinh ngoài gói trước khi đổi dịch vụ.");
                if (dichVu == null || (!dichVu.isDangApDung() && !cungDichVu))
                    throw new IllegalArgumentException("Chọn dịch vụ đang áp dụng.");
                ChiTietPhieuKham moi = new ChiTietPhieuKham();
                moi.setMaCTPK(cu == null ? taoMaChiTiet() : cu.getMaCTPK());
                moi.setPhieuKham(phieu);
                moi.setDichVu(dichVu);
                moi.setSoLuong(soLuong);
                moi.setGhiChu(ghiChu);
                // Không nhận giá từ GUI. Sửa cùng dịch vụ giữ giá đã chốt ở lần thêm.
                moi.setDonGiaApDung(cungDichVu ? cu.getDonGiaApDung() : dichVu.getDonGia());
                iuh.se.nhom19.utils.ThoiGian.kiemTraTien(moi.tinhThanhTien());
                java.math.BigDecimal tong = moi.tinhThanhTien();
                for (ChiTietPhieuKham dong : daLuu)
                    if (cu == null || !dong.getMaCTPK().equals(cu.getMaCTPK()))
                        tong = tong.add(dong.tinhThanhTien());
                iuh.se.nhom19.utils.ThoiGian.kiemTraTien(tong);
                chiTietDAO.luu(ketNoi, moi, cu == null);
                if(lienKet!=null)new SoDoRangDAO().lienKet(ketNoi,moi.getMaCTPK(),lienKet);
                List<ChiTietPhieuKham> ketQua = chiTietDAO.layTheoPhieu(ketNoi, maPhieu);
                ketNoi.commit();
                return ketQua;
            } catch (SQLException | RuntimeException loi) {
                ketNoi.rollback();
                throw loi;
            }
        }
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

    private void kiemTraDoDai(String giaTri, int toiDa, String ten) {
        if (giaTri != null && giaTri.length() > toiDa)
            throw new IllegalArgumentException(ten + " tối đa " + toiDa + " ký tự.");
    }

    void kiemTraTrongCa(Connection c, PhieuKham p) throws SQLException {
        if (p.getMaPC() == null)
            throw new IllegalArgumentException(
                    "Phiếu cũ chưa xác định ca gốc. Cần rà soát liên kết phân công trong SQL trước khi sửa.");
        PhanCong ca = new PhanCongDAO().timTheoMa(c, p.getMaPC());
        LocalDateTime luc = LocalDateTime.now(dongHo).withNano(0);
        boolean trongCa = ca != null && ca.getPhong() != null && p.getMaPC().equals(ca.getMaPC())
                && p.getNhaSi().getMaNV().equals(ca.getNhanVien().getMaNV())
                && p.getPhong().getMaPhong().equals(ca.getPhong().getMaPhong())
                && ca.getNgayLam().equals(luc.toLocalDate())
                && !luc.toLocalTime().isBefore(ca.getGioBatDau())
                && luc.toLocalTime().isBefore(ca.getGioKetThuc());
        if (!trongCa)
            throw new IllegalArgumentException("Thao tác này chỉ được thực hiện trong ca khám được phân công.");
    }

    public boolean coTheSuaTienSu(String maPhieu) throws IOException, SQLException {
        try (Connection c = ConnectDB.layKetNoi()) {
            PhieuKham p = kiemTraPhieu(c, maPhieu, false);
            if (p.getTrangThaiKham() != TrangThaiKham.DANG_KHAM)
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
