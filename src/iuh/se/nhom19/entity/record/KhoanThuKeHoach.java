package iuh.se.nhom19.entity.record;
import java.math.BigDecimal;
import java.time.LocalDate;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;
import iuh.se.nhom19.entity.DotDieuTri;
import iuh.se.nhom19.entity.HoaDon;
import iuh.se.nhom19.entity.KeHoachDieuTri;
import iuh.se.nhom19.entity.ThamChieu;
import iuh.se.nhom19.utils.ThoiGian;
public record KhoanThuKeHoach(String maKhoanThu, KeHoachDieuTri keHoach, DotDieuTri dotDieuTri, int thuTu, String ten,
        BigDecimal soTien, LocalDate ngayDuKien, String ghiChu, HoaDon hoaDon) {
    public KhoanThuKeHoach(String maKhoanThu, String maKHDT, String maDotDieuTri, int thuTu, String ten,
            BigDecimal soTien, LocalDate ngayDuKien, String ghiChu, String maHD, String trangThaiHoaDon) {
        this(maKhoanThu, ThamChieu.tuMa(maKHDT, KeHoachDieuTri::new, KeHoachDieuTri::setMaKHDT),
                ThamChieu.tuMa(maDotDieuTri, DotDieuTri::new, DotDieuTri::setMaDot), thuTu, ten, soTien, ngayDuKien,
                ghiChu, thamChieuHoaDon(maHD, trangThaiHoaDon));
        if (dotDieuTri != null) dotDieuTri.setKeHoach(keHoach);
    }

    private static HoaDon thamChieuHoaDon(String ma, String trangThai) {
        HoaDon hoaDon = ThamChieu.tuMa(ma, HoaDon::new, HoaDon::setMaHD);
        if (hoaDon != null && trangThai != null) hoaDon.setTrangThai(TrangThaiHoaDon.valueOf(trangThai));
        return hoaDon;
    }

    public String maKHDT() { return ThamChieu.ma(keHoach, KeHoachDieuTri::getMaKHDT); }
    public String maDotDieuTri() { return ThamChieu.ma(dotDieuTri, DotDieuTri::getMaDot); }
    public String maHD() { return ThamChieu.ma(hoaDon, HoaDon::getMaHD); }
    public String trangThaiHoaDon() {
        return hoaDon == null || hoaDon.getTrangThai() == null ? null : hoaDon.getTrangThai().name();
    }

    @Override public String toString(){
        return ten+" · "+ThoiGian.tien(soTien)+" · "+ngayDuKien+" · "+(hoaDon==null?"Chưa lập hóa đơn":"DA_THANH_TOAN".equals(trangThaiHoaDon())?"Đã thanh toán":"Chờ thanh toán");
    }
}
