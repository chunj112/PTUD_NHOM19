package iuh.se.nhom19.bus.thanhtoan;

import java.math.BigDecimal;
import iuh.se.nhom19.entity.enums.*;
import static iuh.se.nhom19.entity.enums.TrangThaiHoaDon.*;
import static iuh.se.nhom19.entity.enums.PhuongThucThanhToan.*;

public final class KiemThuThanhToanPhacDo {
    private static int soKiemTra;

    public static void main(String[] args) {
        var tong=tien(30_000_000);
        var daThu=BigDecimal.ZERO;
        for(long thu:new long[]{10_000_000,5_000_000,15_000_000}){
            var ghi=ThuNganBUS.kiemTraKhoanThu(LoaiHoaDon.PHAC_DO,ThuNganBUS.trangThaiThu(tong,daThu),
                    tong,daThu,tien(thu),CHUYEN_KHOAN);
            check(ghi.compareTo(tien(thu))==0);
            daThu=daThu.add(ghi);
            check(ThuNganBUS.trangThaiThu(tong,daThu)==(daThu.compareTo(tong)==0?DA_THANH_TOAN:THANH_TOAN_MOT_PHAN));
        }
        check(ThuNganBUS.trangThaiThu(tien(31_500_000),daThu)==THANH_TOAN_MOT_PHAN);
        check(ThuNganBUS.trangThaiThu(tong,BigDecimal.ZERO)==CHUA_THANH_TOAN);
        biChan(()->ThuNganBUS.kiemTraKhoanThu(LoaiHoaDon.PHAC_DO,DA_THANH_TOAN,tong,tong,tien(1),TIEN_MAT));
        for(long v:new long[]{0,-1,20_000_001})
            biChan(()->ThuNganBUS.kiemTraKhoanThu(LoaiHoaDon.PHAC_DO,THANH_TOAN_MOT_PHAN,tong,tien(10_000_000),tien(v),TIEN_MAT));
        biChan(()->ThuNganBUS.kiemTraKhoanThu(LoaiHoaDon.PHAC_DO,CHUA_THANH_TOAN,tong,BigDecimal.ZERO,new BigDecimal("0.5"),TIEN_MAT));
        var giaLe=tien(500_000);
        biChan(()->ThuNganBUS.kiemTraKhoanThu(LoaiHoaDon.PHIEU_KHAM,CHUA_THANH_TOAN,giaLe,BigDecimal.ZERO,tien(499_000),TIEN_MAT));
        biChan(()->ThuNganBUS.kiemTraKhoanThu(LoaiHoaDon.PHIEU_KHAM,CHUA_THANH_TOAN,giaLe,BigDecimal.ZERO,tien(510_000),CHUYEN_KHOAN));
        check(ThuNganBUS.kiemTraKhoanThu(LoaiHoaDon.PHIEU_KHAM,CHUA_THANH_TOAN,giaLe,BigDecimal.ZERO,tien(510_000),TIEN_MAT).equals(giaLe));
        System.out.println("PASS " + soKiemTra + " financial rule checks");
    }

    private static BigDecimal tien(long value){return BigDecimal.valueOf(value);}
    private static void check(boolean pass){
        if(!pass)throw new AssertionError("Financial check " + (soKiemTra+1));
        soKiemTra++;
    }
    private static void biChan(Runnable thu){
        try{thu.run();}
        catch(IllegalArgumentException expected){check(true);return;}
        check(false);
    }
}
