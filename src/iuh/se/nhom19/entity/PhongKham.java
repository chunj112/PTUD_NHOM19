package iuh.se.nhom19.entity;

import java.util.List;

public class PhongKham {
    public static final String MA_BAN_LE_TAN = "P001";
    public static final List<String> PHONG_DIEU_TRI = List.of("PK001", "PK002", "PK003");

    private String maPhong;
    private String tenPhong;
    private boolean trangThaiHoatDong = true;

    public PhongKham() {
    }

    public PhongKham(String maPhong, String tenPhong, boolean trangThaiHoatDong) {
        this.maPhong = maPhong;
        this.tenPhong = tenPhong;
        this.trangThaiHoatDong = trangThaiHoatDong;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public String getTenPhong() {
        return tenPhong;
    }

    public void setTenPhong(String tenPhong) {
        this.tenPhong = tenPhong;
    }

    public boolean isTrangThaiHoatDong() {
        return trangThaiHoatDong;
    }

    public void setTrangThaiHoatDong(boolean trangThaiHoatDong) {
        this.trangThaiHoatDong = trangThaiHoatDong;
    }

    public boolean isBanLeTan() {
        return MA_BAN_LE_TAN.equals(maPhong);
    }

    public boolean isPhongDieuTri() {
        return maPhong != null && PHONG_DIEU_TRI.contains(maPhong);
    }
}
