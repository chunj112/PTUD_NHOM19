package iuh.se.nhom19.entity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record BuoiDieuTri(String maBuoi,String maDot,int thuTu,String ten,String noiDung,
                          List<String> dichVu,int thoiLuong,LocalDate tuNgay,LocalDate denNgay,
                          String ghiChu,boolean ganPhieuKhoiTao,String maPhieuKham,String trangThaiKham,
                          String maLH,LocalDate ngayHen,LocalTime gioHen,String trangThaiLich) {
    public BuoiDieuTri { dichVu=List.copyOf(dichVu); }

    public BuoiDieuTri(String ten,String noiDung,List<String> dichVu,int thoiLuong,LocalDate tuNgay,
                       LocalDate denNgay,String ghiChu,boolean ganPhieuKhoiTao) {
        this(null,null,0,ten,noiDung,dichVu,thoiLuong,tuNgay,denNgay,ghiChu,ganPhieuKhoiTao,
                null,null,null,null,null,null);
    }

    public String tenTrangThaiKham(){
        if(trangThaiKham==null)return "Chưa thực hiện";
        return switch(trangThaiKham){
            case "DA_KHAM" -> "Hoàn thành";
            case "DANG_KHAM" -> "Đang thực hiện";
            default -> "Chờ khám";
        };
    }

    public String tenTrangThaiLich(){
        if(trangThaiLich==null)return "Chưa đặt lịch";
        return switch(trangThaiLich){
            case "DA_DEN" -> "Đã tiếp nhận";
            case "DA_HUY" -> "Cần đặt lại";
            default -> "Đã đặt lịch";
        };
    }
}
