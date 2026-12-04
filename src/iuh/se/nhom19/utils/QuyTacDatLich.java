package iuh.se.nhom19.utils;

import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.TrangThaiLichHen;

/** Quy tắc gợi ý giờ và kiểm tra khoảng đệm khi đặt lịch. */
public final class QuyTacDatLich {
    public static final int PHUT_DEM_NHA_SI = 10;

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

    public static int phutDemNhaSi(LichHen cu, LocalDate ngay, String maNhaSi, LocalTime batDau, LocalTime ketThuc) {
        // Lịch đã lưu giữ được khung giờ khi chỉ sửa nội dung.
        return cu != null && ngay.equals(cu.getNgayHen()) && maNhaSi.equals(cu.getNhaSi().getMaNV())
                && batDau.equals(cu.getGioBatDau()) && ketThuc.equals(cu.getGioKetThuc()) ? 0 : PHUT_DEM_NHA_SI;
    }

    private static long giayBatDauKham(LichHen h) {
        long gioHen = h.getGioBatDau().toSecondOfDay();
        LocalDateTime tiepNhan = h.getThoiDiemTiepNhanKham();
        return tiepNhan == null ? gioHen : Math.max(gioHen, Duration.between(h.getNgayHen().atStartOfDay(), tiepNhan).getSeconds());
    }

    private static long giayKetThucDuKien(LichHen h) {
        return giayBatDauKham(h) + Duration.between(h.getGioBatDau(), h.getGioKetThuc()).getSeconds();
    }

    private static long giayNhaSiKhamXong(LichHen h) {
        LocalDateTime xong = h.getThoiDiemHoanTatKham();
        return xong == null ? giayKetThucDuKien(h)
                : Duration.between(h.getNgayHen().atStartOfDay(), xong).getSeconds();
    }

    private static boolean vuaKhoang(List<LichHen> lichBan, String maNhaSi, String sdt,
            long dau, long cuoi, int dem) {
        return lichBan.stream().noneMatch(h -> {
            if (sdt != null && sdt.equals(h.getSoDienThoai())
                    && dau < giayKetThucDuKien(h) && cuoi > giayBatDauKham(h))
                return true;
            if (!maNhaSi.equals(h.getNhaSi().getMaNV())) return false;
            long xong = giayNhaSiKhamXong(h);
            return dau < xong + dem && cuoi > Math.min(giayBatDauKham(h), xong) - dem;
        });
    }

    public static Optional<LocalTime> gioNhanTre(PhanCong ca, LichHen hen, List<LichHen> lich, LocalDateTime luc) {
        if (!ca.getNgayLam().equals(luc.toLocalDate())) return Optional.empty();
        int dau = Math.max(ca.getGioBatDau().toSecondOfDay(), luc.toLocalTime().toSecondOfDay());
        long thoiLuong = Duration.between(hen.getGioBatDau(), hen.getGioKetThuc()).getSeconds();
        long muonNhat = ca.getGioKetThuc().toSecondOfDay() - thoiLuong;
        if (thoiLuong <= 0 || dau > muonNhat) return Optional.empty();

        String maNhaSi = hen.getNhaSi().getMaNV(), sdt = hen.getSoDienThoai();
        int dem = PHUT_DEM_NHA_SI * 60;
        List<LichHen> lichBan = lich.stream()
                .filter(h -> hen.getNgayHen().equals(h.getNgayHen()) && h.getTrangThai() != TrangThaiLichHen.DA_HUY)
                .filter(h -> !Objects.equals(h.getMaLH(), hen.getMaLH())
                        && (maNhaSi.equals(h.getNhaSi().getMaNV()) || Objects.equals(sdt, h.getSoDienThoai())))
                .toList();
        Set<Long> ungVien = new TreeSet<>();
        ungVien.add((long) dau);
        for (LichHen h : lichBan) {
            if (maNhaSi.equals(h.getNhaSi().getMaNV())) ungVien.add(giayNhaSiKhamXong(h) + dem);
            if (Objects.equals(sdt, h.getSoDienThoai())) ungVien.add(giayKetThucDuKien(h));
        }
        return ungVien.stream().filter(g -> g >= dau && g <= muonNhat)
                .filter(g -> vuaKhoang(lichBan, maNhaSi, sdt, g, g + thoiLuong, dem))
                .findFirst().map(LocalTime::ofSecondOfDay);
    }

    public static List<LocalTime> gioTrong(PhanCong ca, int phut, List<LichHen> lich, String boQuaMa, LocalDateTime luc) {
        return gioTrong(ca, phut, lich, boQuaMa, null, luc);
    }

    public static List<LocalTime> gioTrong(PhanCong ca, int phut, List<LichHen> lich, String boQuaMa,
            String soDienThoai, LocalDateTime luc) {
        if (ca == null || phut <= 0 || phut > Duration.between(ca.getGioBatDau(), ca.getGioKetThuc()).toMinutes())
            return List.of();

        String maNhaSi = ca.getNhanVien().getMaNV();
        boolean coSoDienThoai = soDienThoai != null && soDienThoai.matches("0[0-9]{9}");
        LichHen lichCu = boQuaMa == null ? null : lich.stream()
                .filter(h -> boQuaMa.equals(h.getMaLH()) && ca.getNgayLam().equals(h.getNgayHen()))
                .findFirst().orElse(null);
        List<LichHen> lichBan = lich.stream()
                .filter(h -> h.getTrangThai() != TrangThaiLichHen.DA_HUY && ca.getNgayLam().equals(h.getNgayHen()))
                .filter(h -> boQuaMa == null || !boQuaMa.equals(h.getMaLH()))
                .filter(h -> maNhaSi.equals(h.getNhaSi().getMaNV())
                        || coSoDienThoai && soDienThoai.equals(h.getSoDienThoai()))
                .toList();

        int dau = ca.getGioBatDau().toSecondOfDay();
        int muonNhat = ca.getGioKetThuc().toSecondOfDay() - phut * 60;
        Set<LocalTime> ungVien = new TreeSet<>();
        for (int giay = dau; giay <= muonNhat; giay += 15 * 60)
            ungVien.add(LocalTime.ofSecondOfDay(giay));
        // Mốc sau lịch bận và khoảng đệm có thể nằm lệch lưới 15 phút.
        for (LichHen h : lichBan) {
            if (maNhaSi.equals(h.getNhaSi().getMaNV())) {
                long giay = giayNhaSiKhamXong(h) + PHUT_DEM_NHA_SI * 60;
                if (giay >= dau && giay <= muonNhat)
                    ungVien.add(LocalTime.ofSecondOfDay(giay));
            }
            if (coSoDienThoai && soDienThoai.equals(h.getSoDienThoai())) {
                long giay = giayKetThucDuKien(h);
                if (giay >= dau && giay <= muonNhat)
                    ungVien.add(LocalTime.ofSecondOfDay(giay));
            }
        }
        if (lichCu != null) {
            LocalTime gioCu = lichCu.getGioBatDau();
            if (gioCu.toSecondOfDay() >= dau && gioCu.toSecondOfDay() <= muonNhat)
                ungVien.add(gioCu);
        }
        return ungVien.stream()
                .filter(g -> LocalDateTime.of(ca.getNgayLam(), g).isAfter(luc))
                .filter(g -> {
                    LocalTime ketThuc = g.plusMinutes(phut);
                    int dem = phutDemNhaSi(lichCu, ca.getNgayLam(), maNhaSi, g, ketThuc) * 60;
                    return vuaKhoang(lichBan, maNhaSi, coSoDienThoai ? soDienThoai : null,
                            g.toSecondOfDay(), ketThuc.toSecondOfDay(), dem);
                })
                .toList();
    }
}
