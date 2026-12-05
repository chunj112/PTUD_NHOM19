import java.time.*;
import java.util.*;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
public class KiemThuPrompt05 {
    static DeXuatTaiKham dx(LocalDate tu,LocalDate den,int phut){return new DeXuatTaiKham(null,null,null,null,null,tu,den,phut,"Kiểm tra lại","","CHO_DAT_LICH",null,null,List.of(new DichVuLichHen("D","Khám",15)));}
    static void chan(Runnable r){try{r.run();throw new AssertionError();}catch(IllegalArgumentException e){}}
    public static void main(String[]args){var ngay=ThoiGian.homNay();DeXuatTaiKhamBUS.kiemTra(dx(ngay,ngay.plusDays(7),30));System.out.println("PASS standalone follow-up without plan");chan(()->DeXuatTaiKhamBUS.kiemTra(dx(ngay.minusDays(1),ngay,30)));System.out.println("PASS past dates rejected");chan(()->DeXuatTaiKhamBUS.kiemTra(dx(ngay.plusDays(2),ngay,30)));System.out.println("PASS inverted dates rejected");chan(()->DeXuatTaiKhamBUS.kiemTra(dx(ngay,ngay,10)));System.out.println("PASS duration includes planned services");if(!dx(ngay,ngay,30).tenTrangThai().equals("Chờ đặt lịch"))throw new AssertionError();System.out.println("PASS Vietnamese state label");}
}
