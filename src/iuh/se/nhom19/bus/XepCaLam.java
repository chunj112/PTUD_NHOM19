package iuh.se.nhom19.bus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import iuh.se.nhom19.entity.NhanVien;
import iuh.se.nhom19.entity.PhanCong;
import iuh.se.nhom19.entity.PhongKham;
import iuh.se.nhom19.entity.enums.CaLam;
import iuh.se.nhom19.entity.enums.ChucVu;

final class XepCaLam {
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private record ViTri(CaLam ca, PhongKham phong) { }

    static List<PhanCong> lapLich(LocalDate ngay, LocalDateTime luc, List<NhanVien> nhanVien,
            List<PhongKham> phong, List<PhanCong> lich) {
        List<PhanCong> deXuat = new ArrayList<>();
        List<PhanCong> caNgay = lich.stream().filter(pc -> ngay.equals(pc.getNgayLam()))
                .collect(Collectors.toCollection(ArrayList::new));
        Map<String, PhongKham> phongTheoMa = phong.stream()
                .collect(Collectors.toMap(PhongKham::getMaPhong, Function.identity()));
        List<CaLam> caChuaBatDau = Arrays.stream(CaLam.values())
                .filter(ca -> ngay.atTime(ca.getGioSomNhat()).isAfter(luc)).toList();
        if (caChuaBatDau.isEmpty())
            throw new IllegalArgumentException("Ngày này không còn ca nào chưa bắt đầu.");
        if (!phongTheoMa.keySet().containsAll(PhongKham.PHONG_DIEU_TRI)
                || !phongTheoMa.containsKey(PhongKham.MA_BAN_LE_TAN))
            throw new IllegalArgumentException("Cần mở đủ PK001–PK003 và P001 để xếp ca.");

        Map<String, List<PhanCong>> caGanDay = lich.stream().filter(pc -> pc.getNgayLam().isBefore(ngay))
                .collect(Collectors.groupingBy(pc -> pc.getNhanVien().getMaNV()));
        for (ChucVu vaiTro : List.of(ChucVu.NHA_SI, ChucVu.Y_TA, ChucVu.LE_TAN)) {
            List<NhanVien> ungVien = nhanVien.stream()
                    .filter(n -> n.isTrangThaiLamViec() && n.getChucVu() == vaiTro).toList();
            List<String> maPhong = vaiTro == ChucVu.LE_TAN ? List.of(PhongKham.MA_BAN_LE_TAN)
                    : PhongKham.PHONG_DIEU_TRI;
            List<ViTri> conTrong = new ArrayList<>();
            for (CaLam ca : caChuaBatDau) {
                for (String ma : maPhong) {
                    List<PhanCong> daCo = caNgay.stream().filter(pc -> pc.trungCa(ca)
                            && ma.equals(pc.getMaPhongHienThi()) && pc.getNhanVien().getChucVu() == vaiTro).toList();
                    if (daCo.isEmpty())
                        conTrong.add(new ViTri(ca, phongTheoMa.get(ma)));
                    else if (daCo.size() != 1 || !daCo.getFirst().dungKhungCa()
                            || !daCo.getFirst().getNhanVien().isTrangThaiLamViec())
                        throw new IllegalArgumentException("Kiểm tra lại phân công tại " + ma + " trong " + ca
                                + " ngày " + ngay.format(NGAY) + " trước khi xếp tự động.");
                }
            }
            while (!conTrong.isEmpty()) {
                ViTri viTri = conTrong.removeFirst();
                List<NhanVien> uuTien = ungVien.stream().filter(n -> coTheNhan(n, viTri.ca(), caNgay))
                        .sorted(Comparator.comparingInt((NhanVien n) -> caCua(n, caNgay).size())
                                .thenComparingInt(n -> caGanDay.getOrDefault(n.getMaNV(), List.of()).size())
                                .thenComparingLong(n -> caGanDay.getOrDefault(n.getMaNV(), List.of()).stream()
                                        .filter(pc -> pc.getCaLam() == viTri.ca()).count())
                                .thenComparing(NhanVien::getMaNV)).toList();
                PhanCong pc = chon(ngay, viTri, uuTien, ungVien, caNgay, conTrong);
                if (pc == null)
                    throw new IllegalArgumentException("Không đủ " + vaiTro.getTenHienThi().toLowerCase(Locale.ROOT)
                            + " để xếp đủ các ca ngày " + ngay.format(NGAY)
                            + ". Kiểm tra các phân công hiện có và giới hạn 2 ca/ngày.");
                deXuat.add(pc);
            }
        }
        return deXuat;
    }

    private static PhanCong chon(LocalDate ngay, ViTri viTri, List<NhanVien> uuTien, List<NhanVien> ungVien,
            List<PhanCong> caNgay, List<ViTri> conTrong) {
        CaLam ca = viTri.ca();
        for (NhanVien n : uuTien) {
            PhanCong pc = new PhanCong(null, n, viTri.phong(), ngay, ca.getGioSomNhat(), ca.getGioMuonNhat(), ca, null);
            caNgay.add(pc);
            if (coTheLapDu(ungVien, caNgay, conTrong))
                return pc;
            caNgay.removeLast();
        }
        return null;
    }

    private static boolean coTheLapDu(List<NhanVien> ungVien, List<PhanCong> caNgay, List<ViTri> conTrong) {
        // Với mỗi nhóm ca còn trống, từng người đóng góp tối đa số ca còn nhận
        // được của họ, và chỉ một vị trí trong mỗi ca. Có ba ca nên chỉ có bảy nhóm.
        CaLam[] cacCa = CaLam.values();
        int[] nhuCau = new int[cacCa.length];
        for (ViTri viTri : conTrong)
            nhuCau[viTri.ca().ordinal()]++;
        for (int nhom = 1; nhom < (1 << cacCa.length); nhom++) {
            int can = 0;
            for (CaLam ca : cacCa)
                if ((nhom & (1 << ca.ordinal())) != 0)
                    can += nhuCau[ca.ordinal()];
            if (can == 0)
                continue;
            int dapUng = 0;
            for (NhanVien n : ungVien) {
                List<PhanCong> daXep = caCua(n, caNgay);
                int ranh = 0;
                for (CaLam ca : cacCa)
                    if (nhuCau[ca.ordinal()] > 0 && (nhom & (1 << ca.ordinal())) != 0
                            && daXep.stream().noneMatch(pc -> pc.trungCa(ca)))
                        ranh++;
                dapUng += Math.min(Math.max(0, 2 - daXep.size()), ranh);
            }
            if (dapUng < can)
                return false;
        }
        return true;
    }

    private static boolean coTheNhan(NhanVien n, CaLam ca, List<PhanCong> caNgay) {
        List<PhanCong> daXep = caCua(n, caNgay);
        return daXep.size() < 2 && daXep.stream().noneMatch(pc -> pc.trungCa(ca));
    }

    private static List<PhanCong> caCua(NhanVien n, List<PhanCong> caNgay) {
        return caNgay.stream().filter(pc -> n.getMaNV().equals(pc.getNhanVien().getMaNV())).toList();
    }
}
