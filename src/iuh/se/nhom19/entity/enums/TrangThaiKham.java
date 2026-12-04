package iuh.se.nhom19.entity.enums;

public enum TrangThaiKham {
    CHO_KHAM("Chờ khám"), DANG_KHAM("Đang khám"), DA_KHAM("Đã khám");

    private final String tenHienThi;

    TrangThaiKham(String tenHienThi) {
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
