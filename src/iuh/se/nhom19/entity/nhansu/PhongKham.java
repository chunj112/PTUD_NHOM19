package iuh.se.nhom19.entity.nhansu;

import java.time.*;

public class PhongKham {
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
}
