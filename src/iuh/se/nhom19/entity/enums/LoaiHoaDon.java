package iuh.se.nhom19.entity.enums;

public enum LoaiHoaDon {
    PHIEU_KHAM("Theo lượt khám"),
    PHAC_DO("Theo phác đồ");

    private final String ten;
    LoaiHoaDon(String ten) { this.ten = ten; }
    @Override public String toString() { return ten; }
}
