package iuh.se.nhom19.entity.enums;

public enum GoiYTienSuNhaKhoa {
    NGHIEN_RANG("Nghiến răng"),
    DIEU_TRI_TUY("Từng điều trị tủy"),
    CHINH_NHA("Từng chỉnh nha"),
    NHO_RANG("Từng nhổ răng"),
    TRONG_IMPLANT("Từng trồng Implant"),
    PHUC_HINH_RANG("Từng phục hình răng"),
    CHAY_MAU_NUOU("Từng bị chảy máu nướu"),
    VIEM_NUOU("Từng bị viêm nướu");

    private final String tenHienThi;

    GoiYTienSuNhaKhoa(String tenHienThi) {
        this.tenHienThi=tenHienThi;
    }

    @Override
    public String toString() {
        return tenHienThi;
    }
}
