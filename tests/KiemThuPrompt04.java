import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.bus.phacdo.KeHoachDieuTriBUS;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
public class KiemThuPrompt04 {
    static void chan(Runnable r){try{r.run();throw new AssertionError("Expected validation");}catch(IllegalArgumentException e){}}
    public static void main(String[]args){
        if(!TrangThaiKeHoach.NHAP.sang(TrangThaiKeHoach.DANG_THUC_HIEN)||TrangThaiKeHoach.HOAN_THANH.sang(TrangThaiKeHoach.NHAP)||TrangThaiDot.HOAN_THANH.sang(TrangThaiDot.CHUA_LEN_LICH))throw new AssertionError();System.out.println("PASS state transitions");
        var k=new KeHoachDieuTri();k.setTen("Kế hoạch");k.setBatDau(LocalDate.now());var d=new DotDieuTri();d.setTen("Đợt một");d.setThuTu(1);k.getCacDot().add(d);KeHoachDieuTriBUS.kiemTra(k);System.out.println("PASS valid draft");
        k.getCacDot().add(new DotDieuTri(d));chan(()->KeHoachDieuTriBUS.kiemTra(k));k.getCacDot().remove(1);System.out.println("PASS reject duplicate order");
        d.setThoiLuong(0);chan(()->KeHoachDieuTriBUS.kiemTra(k));d.setThoiLuong(30);System.out.println("PASS duration guard");
        k.setKetThuc(k.getBatDau().minusDays(1));chan(()->KeHoachDieuTriBUS.kiemTra(k));k.setKetThuc(null);System.out.println("PASS date range guard");
        var copy=new KeHoachDieuTri(k);copy.getCacDot().get(0).setTen("New");if(k.getCacDot().get(0).getTen().equals("New"))throw new AssertionError();System.out.println("PASS deep copy prevents failed-save mutation");
    }
}
