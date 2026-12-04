package iuh.se.nhom19.entity.record;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import iuh.se.nhom19.entity.DichVu;
import iuh.se.nhom19.entity.DotDieuTri;
import iuh.se.nhom19.entity.LichHen;
import iuh.se.nhom19.entity.PhieuKham;
import iuh.se.nhom19.entity.ThamChieu;

public record BuoiDieuTri(String maBuoi, DotDieuTri dotDieuTri, int thuTu, String ten, String noiDung,
                          List<DichVu> cacDichVu, int thoiLuong, LocalDate tuNgay, LocalDate denNgay,
                          String ghiChu, boolean ganPhieuKhoiTao, PhieuKham phieuKham, String trangThaiKham,
                          LichHen lichHen, LocalDate ngayHen, LocalTime gioHen, String trangThaiLich) {
    public BuoiDieuTri { cacDichVu = List.copyOf(cacDichVu); }

    public BuoiDieuTri(String maBuoi, String maDot, int thuTu, String ten, String noiDung,
                        List<String> dichVu, int thoiLuong, LocalDate tuNgay, LocalDate denNgay,
                        String ghiChu, boolean ganPhieuKhoiTao, String maPhieuKham, String trangThaiKham,
                        String maLH, LocalDate ngayHen, LocalTime gioHen, String trangThaiLich) {
        this(maBuoi, ThamChieu.tuMa(maDot, DotDieuTri::new, DotDieuTri::setMaDot), thuTu, ten, noiDung,
                dichVu.stream().map(ThamChieu::dichVu).toList(), thoiLuong, tuNgay, denNgay, ghiChu, ganPhieuKhoiTao,
                ThamChieu.tuMa(maPhieuKham, PhieuKham::new, PhieuKham::setMaPhieuKham), trangThaiKham,
                ThamChieu.tuMa(maLH, LichHen::new, LichHen::setMaLH), ngayHen, gioHen, trangThaiLich);
    }

    public static BuoiDieuTri theoMa(String ma, String ten) {
        return ma == null ? null : new BuoiDieuTri(ma, (DotDieuTri) null, 0, ten, null, List.of(), 0,
                null, null, null, false, null, null, null, null, null, null);
    }

    public String maDot() { return ThamChieu.ma(dotDieuTri, DotDieuTri::getMaDot); }
    public List<String> dichVu() { return cacDichVu.stream().map(DichVu::getMaDV).toList(); }
    public String maPhieuKham() { return ThamChieu.ma(phieuKham, PhieuKham::getMaPhieuKham); }
    public String maLH() { return ThamChieu.ma(lichHen, LichHen::getMaLH); }

    public BuoiDieuTri(String ten,String noiDung,List<String> dichVu,int thoiLuong,LocalDate tuNgay,
                       LocalDate denNgay,String ghiChu,boolean ganPhieuKhoiTao) {
        this(null,(String) null,0,ten,noiDung,dichVu,thoiLuong,tuNgay,denNgay,ghiChu,ganPhieuKhoiTao,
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
