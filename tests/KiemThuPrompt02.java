import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.QuyTacDatLich;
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
        ok(gio.contains(LocalTime.of(8,15)) && !gio.contains(LocalTime.of(8,30)),
                "Giữ đệm trước lịch đã có, loại giờ sát lịch");
        ok(!gio.contains(LocalTime.of(10,0)) && gio.contains(LocalTime.of(10,10)),
                "Gợi ý mốc ngay khi đủ 10 phút đệm sau lịch đã có");
        ok(!gio.contains(LocalTime.of(11,30)),"Không vượt giờ ca");
        ok(QuyTacDatLich.gioTrong(ca,45,List.of(h),"L1",luc).contains(LocalTime.of(9,15)),"Sửa lịch loại trừ chính mình");
        h.setTrangThai(TrangThaiLichHen.DA_HUY);
        ok(QuyTacDatLich.gioTrong(ca,45,List.of(h),null,luc).contains(LocalTime.of(9,15)),"Hủy mềm giải phóng giờ");
        ok(QuyTacDatLich.gioTrong(ca,45,List.of(),null,ca.getNgayLam().atTime(8,0)).stream().noneMatch(g->!g.isAfter(LocalTime.of(8,0))),"Không chọn giờ đã qua");
        NhanVien nhaSiKhac = new NhanVien();
        nhaSiKhac.setMaNV("N2");
        h.setNhaSi(nhaSiKhac);
        h.setSoDienThoai("0900000001");
        h.setTrangThai(TrangThaiLichHen.CHO_XAC_NHAN);
        h.setGioBatDau(LocalTime.of(9, 0));
        h.setGioKetThuc(LocalTime.of(9, 20));
        LichHen sau = new LichHen();
        sau.setMaLH("L2");
        sau.setNhaSi(ns);
        sau.setNgayHen(ca.getNgayLam());
        sau.setGioBatDau(LocalTime.of(9, 55));
        sau.setGioKetThuc(LocalTime.of(10, 25));
        sau.setTrangThai(TrangThaiLichHen.CHO_XAC_NHAN);

        var lich = List.of(h, sau);
        var gioTheoSDT = QuyTacDatLich.gioTrong(ca, 25, lich, null, "0900000001", luc);
        ok(!gioTheoSDT.contains(LocalTime.of(9, 0))
                && QuyTacDatLich.gioTrong(ca, 25, lich, null, "0900000002", luc).contains(LocalTime.of(9, 0)),
                "Lọc giờ bận của cùng SĐT trên lịch nha sĩ khác");
        ok(gioTheoSDT.contains(LocalTime.of(9, 20)) && !gioTheoSDT.contains(LocalTime.of(9, 30)),
                "Lịch nha sĩ khác chỉ khóa giờ bận cùng SĐT; chừa 10 phút trước lịch của nha sĩ đã chọn");
        h.setNhaSi(ns);
        h.setGioBatDau(LocalTime.of(9, 20));
        h.setGioKetThuc(LocalTime.of(9, 45));
        sau.setGioBatDau(LocalTime.of(9, 50));
        ok(QuyTacDatLich.gioTrong(ca, 25, lich, "L1", "0900000001", luc).contains(LocalTime.of(9, 20))
                && !QuyTacDatLich.gioTrong(ca, 26, lich, "L1", "0900000001", luc).contains(LocalTime.of(9, 20)),
                "Lịch cũ giữ được giờ ban đầu; đổi thời lượng phải đủ thời gian đệm");
        h.setTrangThai(TrangThaiLichHen.DA_DEN);
        h.setGioBatDau(LocalTime.of(9, 0));
        sau.setGioBatDau(LocalTime.of(10, 0));
        var lucThucTe = ca.getNgayLam().atTime(9, 25);
        ok(!QuyTacDatLich.gioTrong(ca, 15, lich, null, lucThucTe).contains(LocalTime.of(9, 30)),
                "Lịch đã tiếp nhận còn giữ giờ dự kiến khi chưa hoàn tất");
        h.setThoiDiemHoanTatKham(ca.getNgayLam().atTime(9, 20));
        ok(QuyTacDatLich.gioTrong(ca, 15, lich, null, lucThucTe).contains(LocalTime.of(9, 30))
                && !QuyTacDatLich.gioTrong(ca, 25, lich, null, lucThucTe).contains(LocalTime.of(9, 30)),
                "Hoàn tất sớm mở giờ sau 10 phút đệm và tôn trọng lịch đã đặt sau");
    }
}
