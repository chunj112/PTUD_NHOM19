package iuh.se.nhom19.entity.khambenh;

import java.math.BigDecimal;
import iuh.se.nhom19.entity.danhmuc.DichVu;

public class ChiTietPhieuKham {
    private iuh.se.nhom19.entity.enums.NhomRang nhomRangApDung;

    public iuh.se.nhom19.entity.enums.NhomRang getNhomRangApDung(){return nhomRangApDung;}
    public void setNhomRangApDung(iuh.se.nhom19.entity.enums.NhomRang nhom){nhomRangApDung=nhom;}
    private String maCTPK;
    private PhieuKham phieuKham;
    private DichVu dichVu;
    private int soLuong;
    private BigDecimal donGiaApDung;
    private String ghiChu;
    private String maKHDTBaoGom;
    private boolean daThucHien = true;
    private String phamViHam;
    private String maDotBaoGom;
    private java.util.Set<Integer> rang = java.util.Set.of();

    public String getPhamViHam() { return phamViHam; }
    public void setPhamViHam(String phamViHam) { this.phamViHam = phamViHam; }
    public String getMaDotBaoGom() { return maDotBaoGom; }
    public void setMaDotBaoGom(String maDotBaoGom) { this.maDotBaoGom = maDotBaoGom; }
    public java.util.Set<Integer> getRang() { return rang; }
    public void setRang(java.util.Set<Integer> rang) {
        this.rang = java.util.Collections.unmodifiableSet(new java.util.TreeSet<>(rang));
    }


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
    public boolean dangChoPhacDo() { return maKHDTBaoGom!=null&&maDotBaoGom==null; }
}
