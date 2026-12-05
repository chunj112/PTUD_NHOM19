package iuh.se.nhom19.entity.phacdo;
import java.math.BigDecimal;
import java.time.LocalDate;
import iuh.se.nhom19.utils.time.ThoiGian;
public record KhoanThuKeHoach(String maKhoanThu,String maKHDT,String maDotDieuTri,int thuTu,String ten,
BigDecimal soTien,LocalDate ngayDuKien,String ghiChu,String maHD,String trangThaiHoaDon,
String maDonVi,String phamViThu) {
    public KhoanThuKeHoach(String maKhoanThu,String maKHDT,String maDotDieuTri,int thuTu,String ten,
                         BigDecimal soTien,LocalDate ngayDuKien,String ghiChu,String maHD,String trangThaiHoaDon) {
        this(maKhoanThu,maKHDT,maDotDieuTri,thuTu,ten,soTien,ngayDuKien,ghiChu,maHD,trangThaiHoaDon,null,null);
    }
    @Override public String toString(){
        return ten+" · "+ThoiGian.tien(soTien)+" · "+ngayDuKien+" · "+(maHD==null?"Chưa lập hóa đơn":"DA_THANH_TOAN".equals(trangThaiHoaDon)?"Đã thanh toán":"Chờ thanh toán");
    }
}
