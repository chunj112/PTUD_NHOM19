package iuh.se.nhom19.entity.phacdo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record BuoiDieuTri(String maBuoi,String maDot,int thuTu,String ten,String noiDung,
                          List<String> dichVu,int thoiLuong,LocalDate tuNgay,LocalDate denNgay,
                          String ghiChu,boolean ganPhieuKhoiTao,String maPhieuKham,String trangThaiKham,
                          String maLH,LocalDate ngayHen,LocalTime gioHen,String trangThaiLich,String trangThaiYeuCau,
                          List<PhamVi> phamVi,TheoDoi theoDoi) {
    public record PhamVi(String maDV,int rang,boolean duKienHoanThanh) {}
    public record ThamChieu(String maDV,int rang,String tenDichVu) {
        public String hienThi(){return tenDichVu+(rang==0?"":" · Răng "+rang);}
    }
    public record KetQuaTheoDoi(boolean daKiemTra,String ghiNhan) {}
    public record TheoDoi(String noiDung,List<ThamChieu> thamChieu,KetQuaTheoDoi ketQua) {
        public TheoDoi { thamChieu=List.copyOf(thamChieu); }
    }

    public BuoiDieuTri { dichVu=List.copyOf(dichVu); phamVi=List.copyOf(phamVi); }

    public BuoiDieuTri(String maBuoi,String maDot,int thuTu,String ten,String noiDung,List<String> dichVu,
                       int thoiLuong,LocalDate tuNgay,LocalDate denNgay,String ghiChu,boolean ganPhieuKhoiTao,
                       String maPhieuKham,String trangThaiKham,String maLH,LocalDate ngayHen,LocalTime gioHen,
                       String trangThaiLich,String trangThaiYeuCau,List<PhamVi> phamVi){
        this(maBuoi,maDot,thuTu,ten,noiDung,dichVu,thoiLuong,tuNgay,denNgay,ghiChu,ganPhieuKhoiTao,
                maPhieuKham,trangThaiKham,maLH,ngayHen,gioHen,trangThaiLich,trangThaiYeuCau,phamVi,null);
    }

    public String tenLoai(){
        return theoDoi==null?"Điều trị":dichVu.isEmpty()?"Tái khám kiểm tra":"Tái khám kết hợp điều trị";
    }

    public boolean hoanThanhChuyenMon(){
        return "DA_KHAM".equals(trangThaiKham)&&(theoDoi==null
                ||theoDoi.ketQua()!=null&&theoDoi.ketQua().daKiemTra());
    }

    public BuoiDieuTri(String maBuoi,String maDot,int thuTu,String ten,String noiDung,List<String> dichVu,
                       int thoiLuong,LocalDate tuNgay,LocalDate denNgay,String ghiChu,boolean ganPhieuKhoiTao,
                       String maPhieuKham,String trangThaiKham,String maLH,LocalDate ngayHen,LocalTime gioHen,
                       String trangThaiLich,String trangThaiYeuCau){
        this(maBuoi,maDot,thuTu,ten,noiDung,dichVu,thoiLuong,tuNgay,denNgay,ghiChu,ganPhieuKhoiTao,
                maPhieuKham,trangThaiKham,maLH,ngayHen,gioHen,trangThaiLich,trangThaiYeuCau,List.of());
    }

    public boolean coPhamVi(String ma,int rang){
        return dichVu.contains(ma)&&(phamVi.stream().noneMatch(x->x.maDV().equals(ma))
                ||phamVi.stream().anyMatch(x->x.maDV().equals(ma)&&x.rang()==rang));
    }

    public BuoiDieuTri voiPhamVi(List<PhamVi> ds){
        return new BuoiDieuTri(maBuoi,maDot,thuTu,ten,noiDung,dichVu,thoiLuong,tuNgay,denNgay,ghiChu,ganPhieuKhoiTao,
                maPhieuKham,trangThaiKham,maLH,ngayHen,gioHen,trangThaiLich,trangThaiYeuCau,ds,theoDoi);
    }

    public BuoiDieuTri voiNgayDuKien(LocalDate ngay){
        return new BuoiDieuTri(maBuoi,maDot,thuTu,ten,noiDung,dichVu,thoiLuong,ngay,null,ghiChu,ganPhieuKhoiTao,
                maPhieuKham,trangThaiKham,maLH,ngayHen,gioHen,trangThaiLich,trangThaiYeuCau,phamVi,theoDoi);
    }

    public BuoiDieuTri(String maBuoi,String maDot,int thuTu,String ten,String noiDung,List<String> dichVu,
                       int thoiLuong,LocalDate tuNgay,LocalDate denNgay,String ghiChu,boolean ganPhieuKhoiTao,
                       String maPhieuKham,String trangThaiKham,String maLH,LocalDate ngayHen,LocalTime gioHen,String trangThaiLich){
        this(maBuoi,maDot,thuTu,ten,noiDung,dichVu,thoiLuong,tuNgay,denNgay,ghiChu,ganPhieuKhoiTao,
                maPhieuKham,trangThaiKham,maLH,ngayHen,gioHen,trangThaiLich,null);
    }
    public BuoiDieuTri(String ten,String noiDung,List<String> dichVu,int thoiLuong,LocalDate tuNgay,
                       LocalDate denNgay,String ghiChu,boolean ganPhieuKhoiTao) {
        this(null,null,0,ten,noiDung,dichVu,thoiLuong,tuNgay,denNgay,ghiChu,ganPhieuKhoiTao,
                null,null,null,null,null,null);
    }

    public String tenTrangThaiKham(){
        if(trangThaiKham==null)return "Chưa thực hiện";
        return switch(trangThaiKham){
            case "DA_KHAM" -> hoanThanhChuyenMon()?"Hoàn thành":"Chưa kiểm tra";
            case "DANG_KHAM" -> "Đang thực hiện";
            default -> "Chờ khám";
        };
    }

    public String tenTrangThaiLich(){
        if("CHO_DAT_LICH".equals(trangThaiYeuCau)&&maPhieuKham==null){
            if(trangThaiLich==null)return "Chờ lễ tân đặt lịch";
            if(!"DA_HUY".equals(trangThaiLich))return "Yêu cầu đổi lịch";
        }
        if(maPhieuKham!=null&&trangThaiLich==null)return "Đã gắn phiếu khám";
        if(trangThaiLich==null)return "Chưa đặt lịch";
        return switch(trangThaiLich){
            case "DA_DEN" -> "Đã tiếp nhận";
            case "DA_HUY" -> "Cần đặt lại";
            default -> "Đã đặt lịch";
        };
    }
}
