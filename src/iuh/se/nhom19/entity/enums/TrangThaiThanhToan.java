package iuh.se.nhom19.entity.enums;

public enum TrangThaiThanhToan {
    CHO_THANH_TOAN("Chờ thanh toán"), DA_THANH_TOAN("Đã thanh toán");

    private final String tenHienThi;

    TrangThaiThanhToan(String tenHienThi) {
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
