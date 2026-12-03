package iuh.se.nhom19.bus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import iuh.se.nhom19.entity.NhanVien;
import iuh.se.nhom19.entity.PhanCong;
import iuh.se.nhom19.entity.PhongKham;
import iuh.se.nhom19.entity.enums.CaLam;
import iuh.se.nhom19.entity.enums.ChucVu;

public class KiemThuXepCa {
    public static void main(String[] args) {
        LocalDate ngay = LocalDate.of(2030, 1, 10);
        List<NhanVien> nhanVien = new ArrayList<>();
        for (ChucVu vu : List.of(ChucVu.NHA_SI, ChucVu.Y_TA, ChucVu.LE_TAN))
            for (int i = 1; i <= (vu == ChucVu.LE_TAN ? 2 : 5); i++)
                nhanVien.add(nhanVien(vu.name() + i, vu));
        List<PhongKham> phong = new ArrayList<>();
        for (String ma : PhongKham.PHONG_DIEU_TRI)
            phong.add(new PhongKham(ma, ma, true));
        phong.add(new PhongKham("P001", "Bàn lễ tân", true));

        PhanCong daXep = new PhanCong("CA-CU", nhanVien.getFirst(), phong.getFirst(), ngay,
                LocalTime.of(13, 0), LocalTime.of(17, 0), CaLam.CHIEU, "Phân công thủ công");
        List<PhanCong> deXuat = XepCaLam.lapLich(ngay, ngay.atStartOfDay(), nhanVien, phong, List.of(daXep));
        can(deXuat.size() == 20, "Xếp 20 vị trí còn thiếu và giữ phân công đã có");
        List<PhanCong> ngayDau = new ArrayList<>(deXuat);
        ngayDau.add(daXep);
        kiemTraDuNgay(ngayDau);
        can(XepCaLam.lapLich(ngay, ngay.atStartOfDay(), nhanVien, phong, ngayDau).isEmpty(),
                "Xếp lại ngày đã đủ người không tạo bản ghi trùng");

        LocalDate ngaySau = ngay.plusDays(1);
        var ngayHai = XepCaLam.lapLich(ngaySau, ngay.atStartOfDay(), nhanVien, phong, ngayDau);
        kiemTraDuNgay(ngayHai);
        can(!nhaSiBuoiSang(ngayDau).equals(nhaSiBuoiSang(ngayHai)), "Luân phiên ca sáng giữa các ngày");
        var sauGioSang = XepCaLam.lapLich(ngay, ngay.atTime(12, 30), nhanVien, phong, List.of());
        can(sauGioSang.size() == 14 && sauGioSang.stream().noneMatch(pc -> pc.getCaLam() == CaLam.SANG),
                "Chỉ xếp các ca chưa bắt đầu");
        try {
            XepCaLam.lapLich(ngay, ngay.atStartOfDay(), nhanVien.subList(1, nhanVien.size()), phong, List.of());
            throw new AssertionError("Bốn nha sĩ đang hoạt động không đủ phủ chín vị trí");
        } catch (IllegalArgumentException loi) {
            can(loi.getMessage().contains("Không đủ nha sĩ"), "Báo đúng vai trò thiếu người");
        }
    }

    private static NhanVien nhanVien(String ma, ChucVu vu) {
        NhanVien n = new NhanVien();
        n.setMaNV(ma);
        n.setChucVu(vu);
        n.setTrangThaiLamViec(true);
        return n;
    }

    private static Set<String> nhaSiBuoiSang(List<PhanCong> lich) {
        return lich.stream().filter(pc -> pc.getCaLam() == CaLam.SANG && pc.getNhanVien().getChucVu() == ChucVu.NHA_SI)
                .map(pc -> pc.getNhanVien().getMaNV()).collect(Collectors.toSet());
    }

    private static void kiemTraDuNgay(List<PhanCong> lich) {
        can(lich.size() == 21 && lich.stream().allMatch(PhanCong::dungKhungCa), "Đủ 21 vị trí theo ba khung giờ");
        Map<String, List<PhanCong>> theoNguoi = lich.stream()
                .collect(Collectors.groupingBy(pc -> pc.getNhanVien().getMaNV()));
        can(theoNguoi.values().stream().allMatch(cacCa -> cacCa.size() <= 2
                && cacCa.stream().map(PhanCong::getCaLam).distinct().count() == cacCa.size()),
                "Tối đa 2 ca/ngày và không trùng ca");
        for (CaLam ca : CaLam.values()) {
            var theoPhong = lich.stream().filter(pc -> pc.getCaLam() == ca)
                    .collect(Collectors.groupingBy(PhanCong::getMaPhongHienThi,
                            Collectors.mapping(pc -> pc.getNhanVien().getChucVu(), Collectors.toList())));
            can(theoPhong.getOrDefault("P001", List.of()).equals(List.of(ChucVu.LE_TAN)), "Một lễ tân tại P001 / " + ca);
            for (String ma : PhongKham.PHONG_DIEU_TRI) {
                List<ChucVu> vu = theoPhong.getOrDefault(ma, List.of());
                can(vu.size() == 2 && vu.containsAll(List.of(ChucVu.NHA_SI, ChucVu.Y_TA)),
                        "Một nha sĩ, một y tá tại " + ma + " / " + ca);
            }
        }
    }

    private static void can(boolean dung, String ten) {
        if (!dung) throw new AssertionError(ten);
        System.out.println("PASS " + ten);
    }
}
