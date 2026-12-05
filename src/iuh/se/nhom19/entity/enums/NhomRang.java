package iuh.se.nhom19.entity.enums;

import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;

public enum NhomRang {
    CUA("Răng cửa"), NANH("Răng nanh"), TIEN_HAM("Răng tiền hàm"), HAM_LON("Răng hàm lớn");

    private final String ten;
    NhomRang(String ten) { this.ten=ten; }

    public static NhomRang theoFDI(int rang) {
        if(!TinhTrangRang.hopLe(rang)) throw new IllegalArgumentException("Mã răng FDI không hợp lệ.");
        return switch(rang%10) {
            case 1,2 -> CUA;
            case 3 -> NANH;
            case 4,5 -> TIEN_HAM;
            default -> HAM_LON;
        };
    }

    @Override public String toString(){return ten;}
}
