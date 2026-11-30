package iuh.se.nhom19.entity;

import java.math.BigDecimal;

public class ChiTietPhieuKham {
    private String maCTPK;
    private PhieuKham phieuKham;
    private DichVu dichVu;
    private int soLuong;
    private BigDecimal donGiaApDung;
    private String ghiChu;
    private String maKHDTBaoGom;
    private boolean daThucHien = true;


    public ChiTietPhieuKham() {
    }
    
    public ChiTietPhieuKham(String maCTPK, PhieuKham phieuKham, DichVu dichVu, 
    		int soLuong, BigDecimal donGiaApDung, String ghiChu) {
		this.maCTPK = maCTPK;
		this.phieuKham = phieuKham;
		this.dichVu = dichVu;
		this.soLuong = soLuong;
		this.donGiaApDung = donGiaApDung;
		this.ghiChu = ghiChu;
	}

    public String getMaCTPK() {
        return maCTPK;
    }

    public void setMaCTPK(String maCTPK) {
        this.maCTPK = maCTPK;
    }

    public PhieuKham getPhieuKham() {
        return phieuKham;
    }

    public void setPhieuKham(PhieuKham phieuKham) {
        this.phieuKham = phieuKham;
    }

    public DichVu getDichVu() {
        return dichVu;
    }

    public void setDichVu(DichVu dichVu) {
        this.dichVu = dichVu;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getDonGiaApDung() {
        return donGiaApDung;
    }

    public void setDonGiaApDung(BigDecimal donGiaApDung) {
        this.donGiaApDung = donGiaApDung;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public BigDecimal tinhThanhTien() {
        return donGiaApDung.multiply(BigDecimal.valueOf(soLuong));
    }

    public String getMaKHDTBaoGom() { return maKHDTBaoGom; }
    public void setMaKHDTBaoGom(String value) { maKHDTBaoGom=value; }
    public java.math.BigDecimal tienNgoaiGoi() { return daThucHien && maKHDTBaoGom==null ? tinhThanhTien() : java.math.BigDecimal.ZERO; }
    public boolean isDaThucHien() { return daThucHien; }
    public void setDaThucHien(boolean value) { daThucHien = value; }
}
