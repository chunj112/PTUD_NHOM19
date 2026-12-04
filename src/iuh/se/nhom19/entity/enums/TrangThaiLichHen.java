package iuh.se.nhom19.entity.enums;

public enum TrangThaiLichHen {
    CHO_XAC_NHAN("Chờ tiếp nhận"), DA_XAC_NHAN("Đã xác nhận"),
    DA_DEN("Đã tiếp nhận"), DA_HUY("Đã hủy");

    private final String tenHienThi;

    TrangThaiLichHen(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    public String getTenHienThi() {
        return tenHienThi;
    }

    public boolean conChoTiepNhan() {
        return this == CHO_XAC_NHAN || this == DA_XAC_NHAN;
    }

    @Override
    public String toString() {
        return tenHienThi;
    }
}
