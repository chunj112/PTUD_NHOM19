package iuh.se.nhom19.utils.validation;

import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.enums.TrangThaiLichHen;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.PhanCong;

/** Cùng quy tắc cho gợi ý GUI và kiểm tra BUS; lịch nối tiếp được chấp nhận. */
public final class QuyTacDatLich {
    private QuyTacDatLich() { }

    public static int tongPhut(List<DichVuLichHen> ds) {
        if (ds == null || ds.isEmpty())
            throw new IllegalArgumentException("Chọn ít nhất một dịch vụ dự kiến.");
        Set<String> ma = new HashSet<>();
        long tong = 0;
        for (DichVuLichHen d : ds) {
            if (d == null || d.getMaDV() == null || !ma.add(d.getMaDV()) || d.getThoiLuong() <= 0)
                throw new IllegalArgumentException("Dịch vụ bị trùng hoặc thời lượng không hợp lệ.");
            tong += d.getThoiLuong();
        }
        if (tong > 24 * 60)
            throw new IllegalArgumentException("Tổng thời lượng vượt quá một ngày.");
        return (int) tong;
    }

    public static boolean chongGio(LocalTime batDau, LocalTime ketThuc, LocalTime cuBatDau, LocalTime cuKetThuc) {
        return batDau.isBefore(cuKetThuc) && ketThuc.isAfter(cuBatDau);
    }

    public static List<LocalTime> gioTrong(PhanCong ca, int phut, List<LichHen> lich, String boQuaMa, LocalDateTime luc) {
        List<LocalTime> ds = new ArrayList<>();
        if (ca == null || phut <= 0 || phut > Duration.between(ca.getGioBatDau(), ca.getGioKetThuc()).toMinutes())
            return ds;
        // Dùng số phút để không bị vòng lặp quay về 00:00 khi cộng LocalTime.
        int dau = ca.getGioBatDau().toSecondOfDay() / 60;
        int cuoi = ca.getGioKetThuc().toSecondOfDay() / 60;
        for (int m = dau; m + phut <= cuoi; m += 15) {
            LocalTime g = LocalTime.of(m / 60, m % 60), k = g.plusMinutes(phut);
            if (!LocalDateTime.of(ca.getNgayLam(), g).isAfter(luc))
                continue;
            boolean trung = false;
            for (LichHen h : lich)
                if (h.getTrangThai() != TrangThaiLichHen.DA_HUY
                        && !Objects.equals(h.getMaLH(), boQuaMa) && h.getNgayHen().equals(ca.getNgayLam())
                        && h.getNhaSi().getMaNV().equals(ca.getNhanVien().getMaNV())
                        && chongGio(g, k, h.getGioBatDau(), h.getGioKetThuc())) {
                    trung = true;
                    break;
                }
            if (!trung) ds.add(g);
        }
        return ds;
    }
}
