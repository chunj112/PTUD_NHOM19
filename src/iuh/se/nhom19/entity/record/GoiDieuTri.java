package iuh.se.nhom19.entity.record;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import iuh.se.nhom19.entity.DichVu;
import iuh.se.nhom19.entity.ThamChieu;

/** Danh mục do Quản lý cấu hình. Giá null biểu thị đang chờ duyệt. */
public record GoiDieuTri(String maGoi, String ten, BigDecimal gia, String ghiChu,
                        boolean dangApDung, List<DichVu> cacDichVu) {
    public GoiDieuTri {
        cacDichVu = List.copyOf(cacDichVu);
    }

    public static GoiDieuTri tuMaDichVu(String maGoi, String ten, BigDecimal gia, String ghiChu,
            boolean dangApDung, List<String> dichVu) {
        return new GoiDieuTri(maGoi, ten, gia, ghiChu, dangApDung, dichVu.stream().map(ThamChieu::dichVu).toList());
    }

    public static GoiDieuTri theoMa(String ma) {
        return ma == null ? null : new GoiDieuTri(ma, null, null, null, false, List.of());
    }

    public List<String> dichVu() { return cacDichVu.stream().map(DichVu::getMaDV).toList(); }

    @Override public boolean equals(Object o) {
        return o instanceof GoiDieuTri g && dangApDung == g.dangApDung && Objects.equals(maGoi, g.maGoi)
                && Objects.equals(ten, g.ten) && Objects.equals(gia, g.gia) && Objects.equals(ghiChu, g.ghiChu)
                && dichVu().equals(g.dichVu());
    }

    @Override public int hashCode() { return Objects.hash(maGoi, ten, gia, ghiChu, dangApDung, dichVu()); }

    @Override public String toString() {
        return ten;
    }
}
