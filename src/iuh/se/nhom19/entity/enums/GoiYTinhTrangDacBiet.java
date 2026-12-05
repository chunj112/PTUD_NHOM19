package iuh.se.nhom19.entity.enums;

public enum GoiYTinhTrangDacBiet {
    MANG_THAI("Mang thai"),
    CHO_CON_BU("Cho con bú"),
    SU_DUNG_THUOC_CHONG_DONG("Đang sử dụng thuốc chống đông");

    private final String tenHienThi;

    GoiYTinhTrangDacBiet(String tenHienThi) {
        this.tenHienThi=tenHienThi;
    }

    @Override
    public String toString() {
        return tenHienThi;
    }
}
