import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.validation.QuyTacDatLich;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.nhansu.PhanCong;
public class KiemThuPrompt02 {
    static int n;
    static void ok(boolean b,String s) { if(!b)throw new AssertionError(s);System.out.println("PASS "+(++n)+" "+s); }
    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out,true,java.nio.charset.StandardCharsets.UTF_8));
        var dv=List.of(new DichVuLichHen("D1","Khám",15),new DichVuLichHen("D2","Trám",30));
        ok(QuyTacDatLich.tongPhut(dv)==45,"Tổng thời lượng nhiều dịch vụ");
        NhanVien ns=new NhanVien();ns.setMaNV("N1");
        PhanCong ca=new PhanCong(); ca.setNhanVien(ns);ca.setNgayLam(LocalDate.of(2026,12,1));ca.setGioBatDau(LocalTime.of(8,0));ca.setGioKetThuc(LocalTime.of(12,0));
        LichHen h=new LichHen();h.setMaLH("L1");h.setNhaSi(ns);h.setNgayHen(ca.getNgayLam());h.setGioBatDau(LocalTime.of(9,15));h.setGioKetThuc(LocalTime.of(10,0));h.setTrangThai(TrangThaiLichHen.CHO_XAC_NHAN);
        var luc=ca.getNgayLam().atTime(7,0);
        var gio=QuyTacDatLich.gioTrong(ca,45,List.of(h),null,luc);
        ok(!gio.contains(LocalTime.of(8,45)),"Khoảng trống 30 phút không đủ 45 phút");
        ok(gio.contains(LocalTime.of(8,30)),"Nối tiếp đúng ranh giới");
        ok(!gio.contains(LocalTime.of(11,30)),"Không vượt giờ ca");
        ok(QuyTacDatLich.gioTrong(ca,45,List.of(h),"L1",luc).contains(LocalTime.of(9,15)),"Sửa lịch loại trừ chính mình");
        h.setTrangThai(TrangThaiLichHen.DA_HUY);
        ok(QuyTacDatLich.gioTrong(ca,45,List.of(h),null,luc).contains(LocalTime.of(9,15)),"Hủy mềm giải phóng giờ");
        ok(QuyTacDatLich.gioTrong(ca,45,List.of(),null,ca.getNgayLam().atTime(8,0)).stream().noneMatch(g->!g.isAfter(LocalTime.of(8,0))),"Không chọn giờ đã qua");
    }
}
