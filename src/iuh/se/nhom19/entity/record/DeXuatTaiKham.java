package iuh.se.nhom19.entity.record;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.BenhNhan;
import iuh.se.nhom19.entity.DichVuLichHen;
import iuh.se.nhom19.entity.DotDieuTri;
import iuh.se.nhom19.entity.NhanVien;
import iuh.se.nhom19.entity.PhieuKham;
import iuh.se.nhom19.entity.ThamChieu;
/** Thông tin đặt tái khám; không phải lịch giữ chỗ hay khoản thu. */
public record DeXuatTaiKham(String maDX, BenhNhan benhNhan, PhieuKham phieuKhamNguon, NhanVien nhaSi, DotDieuTri dotDieuTri,
LocalDate tuNgay,LocalDate denNgay,int thoiLuongDuKien,String lyDo,String ghiChu,String trangThai,
String hoTen,String soDienThoai,List<DichVuLichHen> dichVu,String tenPhacDo,String tenDot,
BuoiDieuTri buoiDieuTri,String tenBuoi,String tenNhaSi,LocalDateTime ngayTao,boolean datLai) {
    public DeXuatTaiKham(String maDX, String maBN, String maPhieuKhamNguon, String maNhaSi, String maDotDieuTri,
            LocalDate tuNgay, LocalDate denNgay, int thoiLuongDuKien, String lyDo, String ghiChu, String trangThai,
            String hoTen, String soDienThoai, List<DichVuLichHen> dichVu, String tenPhacDo, String tenDot,
            String maBuoi, String tenBuoi, String tenNhaSi, LocalDateTime ngayTao, boolean datLai) {
        this(maDX, ThamChieu.tuMa(maBN, BenhNhan::new, BenhNhan::setMaBN),
                ThamChieu.tuMa(maPhieuKhamNguon, PhieuKham::new, PhieuKham::setMaPhieuKham),
                ThamChieu.tuMa(maNhaSi, NhanVien::new, NhanVien::setMaNV),
                ThamChieu.tuMa(maDotDieuTri, DotDieuTri::new, DotDieuTri::setMaDot), tuNgay, denNgay, thoiLuongDuKien,
                lyDo, ghiChu, trangThai, hoTen, soDienThoai, dichVu, tenPhacDo, tenDot,
                BuoiDieuTri.theoMa(maBuoi, tenBuoi), tenBuoi, tenNhaSi, ngayTao, datLai);
    }

    public static DeXuatTaiKham theoMa(String ma) {
        return ma == null ? null : new DeXuatTaiKham(ma, null, null, null, null, null, null, 0,
                null, null, null, null, null, List.of());
    }

    public String maBN() { return ThamChieu.ma(benhNhan, BenhNhan::getMaBN); }
    public String maPhieuKhamNguon() { return ThamChieu.ma(phieuKhamNguon, PhieuKham::getMaPhieuKham); }
    public String maNhaSi() { return ThamChieu.ma(nhaSi, NhanVien::getMaNV); }
    public String maDotDieuTri() { return ThamChieu.ma(dotDieuTri, DotDieuTri::getMaDot); }
    public String maBuoi() { return ThamChieu.ma(buoiDieuTri, BuoiDieuTri::maBuoi); }
    public DeXuatTaiKham(String maDX,String maBN,String maPhieuKhamNguon,String maNhaSi,String maDotDieuTri,
            LocalDate tuNgay,LocalDate denNgay,int thoiLuongDuKien,String lyDo,String ghiChu,String trangThai,
            String hoTen,String soDienThoai,List<DichVuLichHen> dichVu,String tenPhacDo,String tenDot) {
        this(maDX,maBN,maPhieuKhamNguon,maNhaSi,maDotDieuTri,tuNgay,denNgay,thoiLuongDuKien,lyDo,ghiChu,trangThai,
                hoTen,soDienThoai,dichVu,tenPhacDo,tenDot,null,null,null,null,false);
    }
    public DeXuatTaiKham(String maDX,String maBN,String maPhieuKhamNguon,String maNhaSi,String maDotDieuTri,
            LocalDate tuNgay,LocalDate denNgay,int thoiLuongDuKien,String lyDo,String ghiChu,String trangThai,
            String hoTen,String soDienThoai,List<DichVuLichHen> dichVu) {
        this(maDX,maBN,maPhieuKhamNguon,maNhaSi,maDotDieuTri,tuNgay,denNgay,thoiLuongDuKien,lyDo,ghiChu,trangThai,
                hoTen,soDienThoai,dichVu,null,null);
    }

    public static String nhanTaiKham(String tenPhacDo,String tenDot) {
        return tenDot==null?"Tái khám theo đề xuất":"Tái khám · "+tenPhacDo+" · "+tenDot;
    }

    public boolean trongKhoangDatLich(LocalDate ngay) {
        // Đề xuất chỉ có ngày bắt đầu dùng ngày đó làm gợi ý.
        return denNgay == null || !ngay.isBefore(tuNgay) && !ngay.isAfter(denNgay);
    }

    public boolean trungDeXuatDocLap(String maPhieu,LocalDate ngayGoiY,String lyDoNhap) {
        return dotDieuTri==null&&buoiDieuTri==null
                &&("CHO_DAT_LICH".equals(trangThai)||"DA_DAT_LICH".equals(trangThai))
                &&Objects.equals(maPhieuKhamNguon(),maPhieu)&&Objects.equals(tuNgay,ngayGoiY)
                &&chuanHoaLyDo(lyDo).equalsIgnoreCase(chuanHoaLyDo(lyDoNhap));
    }

    private static String chuanHoaLyDo(String lyDo) {
        return Objects.toString(lyDo,"").strip().replaceAll("\\s+"," ");
    }

    public String tenTrangThai(){
        return switch(trangThai){
            case "CHO_DAT_LICH"->datLai?"Cần đặt lại lịch":"Chờ đặt lịch";
            case "DA_DAT_LICH"->"Đã đặt lịch";
            case "DA_HUY"->"Đã hủy";
            default->"Không xác định";
        }
        ;
    }
}
