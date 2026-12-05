package iuh.se.nhom19.entity.lichhen;
import java.time.*;
import java.util.*;
/** Thông tin đặt tái khám; không phải lịch giữ chỗ hay khoản thu. */
public record DeXuatTaiKham(String maDX,String maBN,String maPhieuKhamNguon,String maNhaSi,String maDotDieuTri,
LocalDate tuNgay,LocalDate denNgay,int thoiLuongDuKien,String lyDo,String ghiChu,String trangThai,
String hoTen,String soDienThoai,List<DichVuLichHen> dichVu,String tenPhacDo,String tenDot,
String maBuoi,String tenBuoi,String tenNhaSi,LocalDateTime ngayTao,boolean datLai,String maLichHieuLuc) {
    public DeXuatTaiKham(String maDX,String maBN,String maPhieuKhamNguon,String maNhaSi,String maDotDieuTri,
            LocalDate tuNgay,LocalDate denNgay,int thoiLuongDuKien,String lyDo,String ghiChu,String trangThai,
            String hoTen,String soDienThoai,List<DichVuLichHen> dichVu,String tenPhacDo,String tenDot,
            String maBuoi,String tenBuoi,String tenNhaSi,LocalDateTime ngayTao,boolean datLai) {
        this(maDX,maBN,maPhieuKhamNguon,maNhaSi,maDotDieuTri,tuNgay,denNgay,thoiLuongDuKien,lyDo,ghiChu,trangThai,
                hoTen,soDienThoai,dichVu,tenPhacDo,tenDot,maBuoi,tenBuoi,tenNhaSi,ngayTao,datLai,null);
    }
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

    public boolean trungDeXuatDocLap(String maPhieu,LocalDate ngayGoiY,String lyDoNhap) {
        return maDotDieuTri==null&&maBuoi==null
                &&("CHO_DAT_LICH".equals(trangThai)||"DA_DAT_LICH".equals(trangThai))
                &&Objects.equals(maPhieuKhamNguon,maPhieu)&&Objects.equals(tuNgay,ngayGoiY)
                &&chuanHoaLyDo(lyDo).equalsIgnoreCase(chuanHoaLyDo(lyDoNhap));
    }

    private static String chuanHoaLyDo(String lyDo) {
        return Objects.toString(lyDo,"").strip().replaceAll("\\s+"," ");
    }

    public String tenTrangThai(){
        return switch(trangThai){
            case "CHO_DAT_LICH"->yeuCauDoiLich()?"Yêu cầu đổi lịch":datLai?"Cần đặt lại lịch":"Chờ đặt lịch";
            case "DA_DAT_LICH"->"Đã đặt lịch";
            case "DA_HUY"->"Đã hủy";
            default->"Không xác định";
        }
        ;
    }

    public boolean yeuCauDoiLich(){
        return "CHO_DAT_LICH".equals(trangThai)&&maLichHieuLuc!=null;
    }

    public String tenNguon(){
        return maDotDieuTri==null?"Tái khám thông thường":"Theo phác đồ";
    }
}
