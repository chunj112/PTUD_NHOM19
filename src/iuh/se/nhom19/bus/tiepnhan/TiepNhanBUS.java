package iuh.se.nhom19.bus.tiepnhan;

import iuh.se.nhom19.entity.enums.*;

import java.io.IOException;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.utils.validation.QuyTacDatLich;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.dao.common.BoDemDAO;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.dao.danhmuc.DichVuDAO;
import iuh.se.nhom19.dao.hosobenhan.HoSoBenhAnDAO;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.dao.lichhen.DeXuatTaiKhamDAO;
import iuh.se.nhom19.dao.lichhen.LichHenDAO;
import iuh.se.nhom19.dao.nhansu.PhanCongDAO;
import iuh.se.nhom19.dao.phacdo.BuoiDieuTriDAO;
import iuh.se.nhom19.dao.tiepnhan.BenhNhanDAO;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.entity.enums.TrangThaiKham;

public class TiepNhanBUS {
    private final PhienDangNhap phien;
    private final Clock dongHo;
    private final PhanCongDAO phanCongDAO = new PhanCongDAO();
    private final LichHenDAO lichHenDAO = new LichHenDAO();
    private final BenhNhanDAO benhNhanDAO = new BenhNhanDAO();
    private final HoSoBenhAnDAO hoSoDAO = new HoSoBenhAnDAO();
    private final PhieuKhamDAO phieuDAO = new PhieuKhamDAO();
    private final BoDemDAO boDemDAO = new BoDemDAO();

    public TiepNhanBUS(PhienDangNhap phien) {
        this(phien, ThoiGian.layDongHo());
    }

    public TiepNhanBUS(PhienDangNhap phien, Clock dongHo) {
        this.phien = phien;
        this.dongHo = dongHo;
    }

    private void kiemTraQuyen() {
        if (phien == null || !phien.daDangNhap() || phien.getTaiKhoan().getNhanVien().getChucVu() != ChucVu.LE_TAN)
            throw new IllegalArgumentException("Chỉ Lễ tân được đặt lịch và tiếp nhận.");
    }

    public List<PhanCong> layCa(LocalDate ngay) throws SQLException, IOException {
        kiemTraQuyen();
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return phanCongDAO.layCa(c, ngay);
        }
    }

    public List<DichVu> layDichVuDatLich() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return new DichVuDAO().layDangApDung(c);
        }
    }

    public List<LichHen> layLich(LocalDate tu, LocalDate den) throws SQLException, IOException {
        return layLich(tu, den, false);
    }

    public List<LichHen> layLich(LocalDate tu, LocalDate den, boolean baoGomDaHuy) throws SQLException, IOException {
        kiemTraQuyen();
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return lichHenDAO.layDanhSach(c, tu, den, baoGomDaHuy);
        }
    }

    public DeXuatTaiKham layDeXuat(String ma) throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);return new DeXuatTaiKhamDAO().tim(c,ma);}
    }

    public record CaTaiKham(PhanCong ca, List<LocalTime> gioTrong) {
        @Override public String toString() {
            return ca.getCaLam()+" · "+ca.getGioBatDau()+"–"+ca.getGioKetThuc();
        }
    }

    public record KhungTaiKham(int phut, List<CaTaiKham> cacCa) { }

    public KhungTaiKham khungTaiKham(String ma, LocalDate ngay) throws SQLException, IOException {
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var dx=new DeXuatTaiKhamDAO().tim(c,ma);
            if(dx==null||!"CHO_DAT_LICH".equals(dx.trangThai()))
                throw new IllegalArgumentException("Đề xuất đã được đặt hoặc không còn hiệu lực.");
            var luc=LocalDateTime.now(dongHo);
            if(ngay.isBefore(luc.toLocalDate())||dx.denNgay()!=null&&(ngay.isBefore(dx.tuNgay())||ngay.isAfter(dx.denNgay())))
                throw new IllegalArgumentException("Chọn ngày hợp lệ trong khoảng đề xuất.");
            var buoi=new BuoiDieuTriDAO().tim(c,dx.maBuoi());
            var dsDichVu=new ArrayList<DichVuLichHen>();
            var danhMuc=new DichVuDAO();
            Map<String,Integer> thoiLuongCu=new HashMap<>();
            if(dx.maLichHieuLuc()!=null)
                LenhDAO.doc(c,"SELECT maDV,thoiLuongDuKien FROM dbo.LichHenDichVu WHERE maLH=?",
                        r->Map.entry(r.getString(1),r.getInt(2)),dx.maLichHieuLuc())
                        .forEach(dv->thoiLuongCu.put(dv.getKey(),dv.getValue()));
            for(var dv:dx.dichVu()){
                var d=danhMuc.timTheoMa(c,dv.getMaDV());
                boolean giu=Objects.equals(thoiLuongCu.get(dv.getMaDV()),dv.getThoiLuong());
                if(d==null||!d.isDangApDung()&&!giu)throw new IllegalArgumentException("Dịch vụ dự kiến đã ngừng áp dụng.");
                dsDichVu.add(giu?dv:new DichVuLichHen(d.getMaDV(),d.getTenDV(),d.getThoiGianThucHien()));
            }
            int phut=buoi!=null&&buoi.theoDoi()!=null||dsDichVu.isEmpty()
                    ?dx.thoiLuongDuKien():Math.max(dx.thoiLuongDuKien(),QuyTacDatLich.tongPhut(dsDichVu));
            var lich=lichHenDAO.layDanhSach(c,ngay,ngay);
            var cacCa=new ArrayList<CaTaiKham>();
            for(var ca:phanCongDAO.layCa(c,ngay)){
                if(!dx.maNhaSi().equals(ca.getNhanVien().getMaNV()))continue;
                var gio=QuyTacDatLich.gioTrong(ca,phut,lich,dx.maLichHieuLuc(),luc).stream()
                        .filter(g->lich.stream().noneMatch(h->dx.soDienThoai().equals(h.getSoDienThoai())
                                &&!Objects.equals(dx.maLichHieuLuc(),h.getMaLH())
                                &&QuyTacDatLich.chongGio(g,g.plusMinutes(phut),h.getGioBatDau(),h.getGioKetThuc())))
                        .toList();
                if(!gio.isEmpty())cacCa.add(new CaTaiKham(ca,gio));
            }
            return new KhungTaiKham(phut,List.copyOf(cacCa));
        }
    }

    public record HoSoTraCuu(BenhNhan benhNhan, boolean coHoSo) { }

    /** Mã nội bộ chỉ dùng cho lịch đã lưu. Tra cứu do Lễ tân nhập dùng đúng SĐT. */
    public List<HoSoTraCuu> traCuuHoSo(String maBenhNhan, String sdt) throws SQLException, IOException {
        kiemTraQuyen();
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            List<BenhNhan> ds;
            if (maBenhNhan != null) {
                BenhNhan b = benhNhanDAO.timTheoMa(c, maBenhNhan);
                if (b == null)
                    throw new IllegalArgumentException("Không xác minh được mã bệnh nhân gắn với lịch hẹn.");
                ds = List.of(b);
            } else {
                kiemTraSDT(sdt);
                ds = benhNhanDAO.layTheoSDT(c, sdt, false);
            }
            List<HoSoTraCuu> ketQua = new ArrayList<>();
            for (BenhNhan b : ds)
                ketQua.add(new HoSoTraCuu(b, hoSoDAO.daCoHoSo(c, b.getMaBN())));
            return ketQua;
        }
    }

    public void kiemTraSDT(String sdt) {
        if (sdt == null || !sdt.matches("0[0-9]{9}"))
            throw new IllegalArgumentException("SĐT phải có 10 số, bắt đầu bằng 0.");
    }

    public String luuLich(LichHen h, String maCa) throws SQLException, IOException {
        kiemTraQuyen();
        String maLichNhap=h.getMaLH();
        kiemTraSDT(h.getSoDienThoai());
        if (h.getHoTen() == null || h.getHoTen().isBlank() || h.getHoTen().length() > 120)
            throw new IllegalArgumentException("Nhập họ tên, tối đa 120 ký tự.");
        if (h.getLyDoKham() != null && h.getLyDoKham().length() > 1000)
            throw new IllegalArgumentException("Lý do khám tối đa 1000 ký tự.");
        if (h.getGhiChu()!=null&&h.getGhiChu().length()>1000)
            throw new IllegalArgumentException("Ghi chú lịch hẹn tối đa 1000 ký tự.");
        if (h.getNgayHen() == null || h.getGioBatDau() == null)
            throw new IllegalArgumentException("Chọn ngày và giờ hẹn.");
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                GiaoDichDAO.canLuocDoMoi(c);
                if (!lichHenDAO.coDichVuDuKien(c))
                    throw new IllegalArgumentException("Cần chạy database/04_DAT_LICH_DICH_VU.sql trong SSMS trước khi lưu lịch.");
                // Kiểm tra lại sau khi lấy khóa: giờ có thể đã trôi qua khi chờ transaction.
                LocalDateTime luc = LocalDateTime.now(dongHo).withNano(0);
                if (h.getNgayHen().isBefore(luc.toLocalDate()))
                    throw new IllegalArgumentException("Không chọn ngày hẹn trong quá khứ.");
                if (!LocalDateTime.of(h.getNgayHen(), h.getGioBatDau()).isAfter(luc))
                    throw new IllegalArgumentException("Giờ hẹn hôm nay phải sau giờ hiện tại.");
                boolean them = h.getMaLH() == null;
                LichHen cu = null;
                if (!them) {
                    cu = lichHenDAO.khoaLich(c, h.getMaLH());
                    if (cu == null || !cu.getTrangThai().conChoTiepNhan())
                        throw new IllegalArgumentException("Chỉ sửa lịch còn chờ tiếp nhận. Lịch đã tiếp nhận hoặc đã hủy chỉ được xem.");
                    if (!cu.getSoDienThoai().equals(h.getSoDienThoai()) || !cu.getHoTen().trim().equals(h.getHoTen().trim()))
                        throw new IllegalArgumentException("Không đổi bệnh nhân hoặc SĐT của lịch hẹn đã lưu.");
                    h.setMaBN(cu.getMaBN());
                } else if (h.getMaBN() != null) {
                    xacDinhBenhNhan(c, h.getSoDienThoai(), h.getMaBN(), h.getHoTen());
                }
                if(cu!=null) h.setMaDX(cu.getMaDX());
                var deXuat=h.getMaDX()==null?null:new DeXuatTaiKhamDAO().tim(c,h.getMaDX());
                boolean doiLich=deXuat!=null&&(deXuat.yeuCauDoiLich()
                        ||cu!=null&&(!Objects.equals(cu.getNgayHen(),h.getNgayHen())
                                ||!Objects.equals(cu.getGioBatDau(),h.getGioBatDau())));
                if(doiLich){
                    if(cu==null)cu=lichHenDAO.khoaLich(c,deXuat.maLichHieuLuc());
                    if(cu==null||!Objects.equals(cu.getMaLH(),deXuat.maLichHieuLuc())
                            ||!cu.getTrangThai().conChoTiepNhan())
                        throw new IllegalArgumentException("Lịch cũ đã thay đổi. Mở lại yêu cầu đổi lịch.");
                    them=true;
                }
                if(cu!=null&&h.getGhiChu()==null)h.setGhiChu(cu.getGhiChu());
                // Đọc lại danh mục trong transaction, không tin thời lượng gửi từ GUI.
                // Dòng đã lưu giữ nguyên thời lượng cũ nếu vẫn chọn dịch vụ đó.
                List<DichVuLichHen> duKien = new ArrayList<>();
                Set<String> daChon = new HashSet<>();
                for (DichVuLichHen d : h.getDichVuDuKien()) {
                    if (d == null || !daChon.add(d.getMaDV()))
                        throw new IllegalArgumentException("Dịch vụ dự kiến không được trùng.");
                    DichVuLichHen cuDichVu = null;
                    if (cu != null)
                        for (DichVuLichHen x : cu.getDichVuDuKien())
                            if (x.getMaDV().equals(d.getMaDV())) cuDichVu = x;
                    DichVu dv = new DichVuDAO().timTheoMa(c,d.getMaDV());
                    boolean giuThoiLuongCu = cuDichVu != null && cuDichVu.getThoiLuong() == d.getThoiLuong();
                    if (dv == null || (!dv.isDangApDung() && !giuThoiLuongCu))
                        throw new IllegalArgumentException("Dịch vụ đã ngừng áp dụng. Chọn lại dịch vụ.");
                    duKien.add(giuThoiLuongCu ? cuDichVu : new DichVuLichHen(dv.getMaDV(),dv.getTenDV(),dv.getThoiGianThucHien()));
                }
                h.setDichVuDuKien(duKien);
                boolean buoiKiemTra=duKien.isEmpty()&&deXuat!=null&&deXuat.maBuoi()!=null&&deXuat.dichVu().isEmpty();
                int phut = buoiKiemTra?deXuat.thoiLuongDuKien():QuyTacDatLich.tongPhut(duKien);
                PhanCong caDeXuat=phanCongDAO.khoaCa(c,maCa,h.getNgayHen());
                if(caDeXuat==null)throw new IllegalArgumentException("Chọn ca còn hiệu lực.");
                h.setNhaSi(caDeXuat.getNhanVien());
                phut=DeXuatTaiKhamBUS.kiemTraDat(c,h,cu,phut);
                // Không cho phép cộng giờ tràn sang ngày mới.
                if (h.getGioBatDau().toSecondOfDay() + phut * 60 >= 24 * 3600)
                    throw new IllegalArgumentException("Khoảng hẹn phải kết thúc trong ngày.");
                h.setGioKetThuc(h.getGioBatDau().plusMinutes(phut));
                PhanCong ca = phanCongDAO.khoaCa(c, maCa, h.getNgayHen());
                if (ca == null || h.getGioBatDau().isBefore(ca.getGioBatDau())
                        || h.getGioKetThuc().isAfter(ca.getGioKetThuc())
                        || h.getGioKetThuc().isBefore(h.getGioBatDau()))
                    throw new IllegalArgumentException("Toàn bộ thời lượng dịch vụ phải nằm trong ca nha sĩ.");
                h.setNhaSi(ca.getNhanVien());
                h.setMaPC(ca.getMaPC());
                h.setMaPhong(ca.getPhong().getMaPhong());
                if(doiLich){
                    GiaoDichDAO.canHuyLichMem(c);
                    lichHenDAO.huyLich(c,cu.getMaLH());
                }
                if (lichHenDAO.trungSDT(c, h))
                    throw new IllegalArgumentException("Bệnh nhân/SĐT đã có lịch trùng giờ.");
                if (lichHenDAO.trungGio(c, h))
                    throw new IllegalArgumentException("Nha sĩ đã có lịch trùng giờ. Chọn giờ khác.");
                if (them)
                    h.setMaLH("LH-" + h.getNgayHen().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                            + String.format(Locale.ROOT, "%03d", boDemDAO.laySo(c, "LICH_HEN", h.getNgayHen())));
                lichHenDAO.luu(c, h, them);
                lichHenDAO.luuDichVu(c, h);
                DeXuatTaiKhamBUS.daDat(c,h);
                c.commit();
                return h.getMaLH();
            } catch (SQLException | RuntimeException loi) {
                c.rollback();
                h.setMaLH(maLichNhap);
                throw loi;
            }
        }
    }

    public void huyLich(String ma) throws SQLException, IOException {
        kiemTraQuyen();
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                LichHen h = lichHenDAO.khoaLich(c, ma);
                if (h == null || !h.getTrangThai().conChoTiepNhan())
                    throw new IllegalArgumentException("Lịch đã tiếp nhận, đã hủy hoặc không còn tồn tại.");
                GiaoDichDAO.canHuyLichMem(c);
                lichHenDAO.huyLich(c, ma);
                DeXuatTaiKhamBUS.huyLich(c,h);
                c.commit();
            } catch (SQLException | RuntimeException loi) {
                c.rollback();
                throw loi;
            }
        }
    }

    public PhieuKham tiepNhan(String maLH, String maCa, BenhNhan thongTin, String lyDo)
            throws SQLException, IOException {
        kiemTraQuyen();
        if (thongTin == null || thongTin.getHoTen() == null || thongTin.getHoTen().isBlank()
                || thongTin.getHoTen().length() > 120)
            throw new IllegalArgumentException("Nhập họ tên hợp lệ, tối đa 120 ký tự.");
        kiemTraSDT(thongTin.getSoDienThoai());
        if (lyDo == null || lyDo.isBlank() || lyDo.length() > 1000)
            throw new IllegalArgumentException("Nhập lý do khám, tối đa 1000 ký tự.");
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                GiaoDichDAO.canLuocDoMoi(c);
                LocalDateTime luc = LocalDateTime.now(dongHo).withNano(0);
                LocalDate ngay = luc.toLocalDate();
                LichHen hen = null;
                if (maLH != null) {
                    hen = lichHenDAO.khoaLich(c, maLH);
                    if (hen == null || !hen.getTrangThai().conChoTiepNhan())
                        throw new IllegalArgumentException("Lịch đã tiếp nhận, đã hủy hoặc không còn tồn tại.");
                    if (!hen.getNgayHen().equals(ngay))
                        throw new IllegalArgumentException("Chỉ tiếp nhận lịch hẹn của hôm nay.");
                    if (!hen.getSoDienThoai().equals(thongTin.getSoDienThoai()))
                        throw new IllegalArgumentException("SĐT không khớp lịch hẹn.");
                }
                PhanCong ca = phanCongDAO.khoaCa(c, maCa, ngay);
                if (ca == null || !luc.toLocalTime().isBefore(ca.getGioKetThuc()))
                    throw new IllegalArgumentException("Chọn ca hôm nay còn hiệu lực.");
                if (hen != null && (!java.util.Objects.equals(hen.getMaPC(), ca.getMaPC())
                        || !hen.getNhaSi().getMaNV().equals(ca.getNhanVien().getMaNV())
                        || hen.getGioBatDau().isBefore(ca.getGioBatDau())
                        || hen.getGioKetThuc().isAfter(ca.getGioKetThuc())))
                    throw new IllegalArgumentException("Ca không khớp nha sĩ và giờ của lịch hẹn.");
                // Kiểm tra lại SĐT trong transaction, không tin trạng thái hồ sơ ở GUI.
                String maChon = thongTin.getMaBN();
                if (hen != null && hen.getMaBN() != null) {
                    if (maChon != null && !hen.getMaBN().equals(maChon))
                        throw new IllegalArgumentException("Hồ sơ không khớp bệnh nhân trên lịch hẹn.");
                    maChon = hen.getMaBN();
                }
                BenhNhan b = xacDinhBenhNhan(c, thongTin.getSoDienThoai(), maChon, thongTin.getHoTen());
                if (b == null) {
                    if (thongTin.getHoTen() == null || thongTin.getHoTen().isBlank()
                            || thongTin.getHoTen().length() > 120)
                        throw new IllegalArgumentException("Nhập họ tên hợp lệ.");
                    if (thongTin.getNgaySinh() == null || thongTin.getNgaySinh().isAfter(ngay))
                        throw new IllegalArgumentException("Nhập ngày sinh hợp lệ.");
                    if (thongTin.getDiaChi() != null && thongTin.getDiaChi().length() > 255)
                        throw new IllegalArgumentException("Địa chỉ tối đa 255 ký tự.");
                    GiaoDichDAO.canMaBenhNhanTheoThang(c);
                    int soBenhNhan = boDemDAO.laySo(c, "BENH_NHAN_THANG", ngay.withDayOfMonth(1));
                    b = new BenhNhan(dinhDangMaBenhNhan(ngay, soBenhNhan), thongTin.getHoTen().trim(),
                            thongTin.isGioiTinh(), thongTin.getNgaySinh(), thongTin.getSoDienThoai(), thongTin.getDiaChi());
                    benhNhanDAO.them(c, b);
                }
                if (phieuDAO.coPhieuChuaHoanTat(c, b.getMaBN(), ngay))
                    throw new IllegalArgumentException(
                            "Bệnh nhân đã có phiếu chờ/đang khám hôm nay. Không tiếp nhận trùng.");
                hoSoDAO.taoNeuChuaCo(c, b.getMaBN());
                int so = boDemDAO.laySo(c, "STT_KHAM", ngay);
                PhieuKham p = new PhieuKham();
                p.setMaPhieuKham(
                        "PK" + ngay.format(DateTimeFormatter.BASIC_ISO_DATE) + String.format(Locale.ROOT, "%06d", so));
                p.setBenhNhan(b);
                p.setMaLH(maLH);
                p.setMaPC(ca.getMaPC());
                p.setNhaSi(ca.getNhanVien());
                p.setPhong(ca.getPhong());
                p.setNgayCapSo(ngay);
                p.setNgayKham(ngay);
                p.setSoThuTu(so);
                p.setTrangThaiKham(TrangThaiKham.CHO_KHAM);
                p.setLyDo(lyDo);
                p.setThoiDiemTiepNhan(luc);
                phieuDAO.them(c, p, Timestamp.valueOf(luc));
                DeXuatTaiKhamBUS.ganPhieuHen(c,p,hen);
                if (maLH != null)
                    lichHenDAO.danhDauDaDen(c, maLH, b.getMaBN());
                c.commit();
                return p;
            } catch (SQLException | RuntimeException loi) {
                c.rollback();
                throw loi;
            }
        }
    }

    private BenhNhan xacDinhBenhNhan(Connection c, String sdt, String maChon, String hoTen) throws SQLException {
        List<BenhNhan> ds = benhNhanDAO.layTheoSDT(c, sdt, true);
        if (maChon == null && ds.isEmpty())
            return null;
        if (maChon == null && ds.size() > 1)
            throw new IllegalArgumentException("Có nhiều bệnh nhân cùng SĐT. Hãy chọn đúng người sau khi tra cứu.");
        BenhNhan b = maChon == null ? ds.getFirst() : ds.stream()
                .filter(n -> maChon.equals(n.getMaBN())).findFirst().orElse(null);
        if (b == null || !b.getHoTen().trim().equalsIgnoreCase(hoTen.trim()))
            throw new IllegalArgumentException("Thông tin không khớp hồ sơ. Tra cứu và xác minh lại bệnh nhân.");
        return b;
    }

    private static String dinhDangMaBenhNhan(LocalDate ngay, int so) {
        if (ngay == null || so <= 0)
            throw new IllegalArgumentException("Ngày tạo hoặc số thứ tự bệnh nhân không hợp lệ.");
        String ma = "BN" + ngay.format(DateTimeFormatter.ofPattern("yyMM")) + String.format(Locale.ROOT, "%04d", so);
        if (ma.length() > 20)
            throw new IllegalArgumentException("Mã bệnh nhân vượt độ dài cho phép.");
        return ma;
    }
}
