package iuh.se.nhom19.entity.thanhtoan;

import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;

public class ChiTietHoaDon {
    private String maCTHD;
    private String maHD;
    private String maCTPK;
    private String maKhoanThu;
    private String maDonViNguon;
    private String phamVi;
    private String tenDichVu;
    private BigDecimal donGiaApDung;
    private int soLuong;

    public ChiTietHoaDon() {
    }
    
    public ChiTietHoaDon(String maCTHD, String maHD, String maCTPK, String tenDichVu, BigDecimal donGiaApDung, int soLuong) {
		this.maCTHD = maCTHD;
		this.maHD = maHD;
		this.maCTPK = maCTPK;
		this.tenDichVu = tenDichVu;
		this.donGiaApDung = donGiaApDung;
		this.soLuong = soLuong;
	}

    public String getMaCTHD() {
        return maCTHD;
    }

    public void setMaCTHD(String maCTHD) {
        this.maCTHD = maCTHD;
    }

    public String getMaHD() {
        return maHD;
    }

    public void setMaHD(String maHD) {
        this.maHD = maHD;
    }

    public String getMaCTPK() {
        return maCTPK;
    }

    public void setMaCTPK(String maCTPK) {
        this.maCTPK = maCTPK;
    }

    public String getTenDichVu() {
        return tenDichVu;
    }

    public void setTenDichVu(String tenDichVu) {
        this.tenDichVu = tenDichVu;
    }

    public BigDecimal getDonGiaApDung() {
        return donGiaApDung;
    }

    public void setDonGiaApDung(BigDecimal donGiaApDung) {
        this.donGiaApDung = donGiaApDung;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal tinhThanhTien() {
        return donGiaApDung.multiply(BigDecimal.valueOf(soLuong));
    }

    public String getMaKhoanThu() { return maKhoanThu; }
    public void setMaKhoanThu(String value) { maKhoanThu=value; }
    public String getMaDonViNguon() { return maDonViNguon; }
    public void setMaDonViNguon(String ma) { maDonViNguon = ma; }
    public String getPhamVi() { return phamVi; }
    public void setPhamVi(String viTri) { phamVi = viTri; }
    public String getNguon() { return maKhoanThu==null ? "Dịch vụ ngoài gói" : "Khoản thu phác đồ"; }
}
