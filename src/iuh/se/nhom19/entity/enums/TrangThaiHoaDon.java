package iuh.se.nhom19.entity.enums;

public enum TrangThaiHoaDon {
    CHUA_THANH_TOAN("Chưa thanh toán"), THANH_TOAN_MOT_PHAN("Thanh toán một phần"),
    DA_THANH_TOAN("Đã thanh toán");

    private final String tenHienThi;

    TrangThaiHoaDon(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    public String getTenHienThi() {
        return tenHienThi;
    }

    @Override
    public String toString() {
        return tenHienThi;
    }
}
