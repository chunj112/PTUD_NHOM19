package iuh.se.nhom19.entity;
import java.time.*;
import java.util.*;
/** Thông tin đặt tái khám; không phải lịch giữ chỗ hay khoản thu. */
public record DeXuatTaiKham(String maDX,String maBN,String maPhieuKhamNguon,String maNhaSi,String maDotDieuTri,
LocalDate tuNgay,LocalDate denNgay,int thoiLuongDuKien,String lyDo,String ghiChu,String trangThai,
String hoTen,String soDienThoai,List<DichVuLichHen> dichVu) {
    public String tenTrangThai(){
        return switch(trangThai){
            case "CHO_DAT_LICH"->"Chờ đặt lịch";
            case "DA_DAT_LICH"->"Đã đặt lịch";
            case "DA_HUY"->"Đã hủy";
            default->"Không xác định";
        }
        ;
    }
}
