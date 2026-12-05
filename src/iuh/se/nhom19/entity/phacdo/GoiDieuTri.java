package iuh.se.nhom19.entity.phacdo;

import java.math.BigDecimal;
import java.util.List;

/** Danh mục do Quản lý cấu hình. Giá null biểu thị đang chờ duyệt. */
public record GoiDieuTri(String maGoi, String ten, BigDecimal gia, String ghiChu,
                        boolean dangApDung, List<String> dichVu) {
    public GoiDieuTri {
        dichVu = List.copyOf(dichVu);
    }

    @Override public String toString() {
        return ten;
    }
}
