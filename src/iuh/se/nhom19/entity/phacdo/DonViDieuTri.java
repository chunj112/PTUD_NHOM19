package iuh.se.nhom19.entity.phacdo;

import java.math.BigDecimal;

/** Giá chốt của một dịch vụ độc lập hoặc một răng trong dòng báo giá. */
public record DonViDieuTri(String ma, String maDot, String maDV, int rang, String ten, String phamVi,
                           BigDecimal soTien, String maBuoiDuKien, String maPhieuHoanThanh,
                           String ketQuaGanNhat, String trangThaiHoaDon, int thuTuDot, int thuTuBuoi) {
    public enum KetQua {
        CHUA_LAM("Chưa thực hiện"),
        DANG_LAM("Đã thực hiện, cần tiếp tục"),
        HOAN_THANH("Hoàn thành dịch vụ"),
        THEO_DOI("Theo dõi sau khi hoàn thành");

        private final String ten;

        KetQua(String ten) { this.ten = ten; }

        @Override public String toString() { return ten; }
    }

    public String viTri() { return rang == 0 ? phamVi : "Răng " + rang; }

    public String tenKemPhamVi() { return viTri() == null ? ten : ten + " · " + viTri(); }

    public boolean daHoanThanh() { return maPhieuHoanThanh != null; }

    public boolean daCoKetQua() { return daHoanThanh() || "DANG_LAM".equals(ketQuaGanNhat); }

    public boolean duKienHoanThanh(String maBuoi) {
        return !daHoanThanh() && maBuoi != null && maBuoi.equals(maBuoiDuKien);
    }
}
