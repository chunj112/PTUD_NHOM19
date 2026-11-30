package iuh.se.nhom19.entity.enums;

public enum ChucVu {
    NHAN_VIEN_QUAN_LY("Nhân viên quản lý"), LE_TAN("Lễ tân"), NHA_SI("Nha sĩ"), Y_TA("Y tá");

    private final String tenHienThi;

    ChucVu(String tenHienThi) {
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