package iuh.se.nhom19.entity;

import java.math.BigDecimal;

public class ChiTietPhieuKham {
    private iuh.se.nhom19.entity.enums.NhomRang nhomRangApDung;

    public iuh.se.nhom19.entity.enums.NhomRang getNhomRangApDung(){return nhomRangApDung;}
    public void setNhomRangApDung(iuh.se.nhom19.entity.enums.NhomRang nhom){nhomRangApDung=nhom;}
    private String maCTPK;
    private PhieuKham phieuKham;
    private DichVu dichVu;
    private String tenDichVuKhiKham;
    private String donViKhiKham;
    private int soLuong;
    private BigDecimal donGiaApDung;
    private String ghiChu;
    private KeHoachDieuTri keHoachBaoGom;
    private boolean daThucHien = true;
    private String phamViHam;
    private DotDieuTri dotBaoGom;
    private java.util.Set<Integer> rang = java.util.Set.of();

    public String getPhamViHam() { return phamViHam; }
    public void setPhamViHam(String phamViHam) { this.phamViHam = phamViHam; }
    public DotDieuTri getDotBaoGom() { return dotBaoGom; }
    public void setDotBaoGom(DotDieuTri dotBaoGom) { this.dotBaoGom = dotBaoGom; }
    public String getMaDotBaoGom() { return ThamChieu.ma(dotBaoGom, DotDieuTri::getMaDot); }
    public void setMaDotBaoGom(String ma) { dotBaoGom = ThamChieu.tuMa(ma, DotDieuTri::new, DotDieuTri::setMaDot); }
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

    public String getTenDichVuKhiKham() {
        return tenDichVuKhiKham != null ? tenDichVuKhiKham : dichVu.getTenDV();
    }

    public String getDonViKhiKham() {
        return donViKhiKham != null ? donViKhiKham : dichVu.getDonViTinh();
    }

    public void setThongTinDichVuKhiKham(String ten, String donVi) {
        tenDichVuKhiKham = ten;
        donViKhiKham = donVi;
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

    public KeHoachDieuTri getKeHoachBaoGom() { return keHoachBaoGom; }
    public void setKeHoachBaoGom(KeHoachDieuTri keHoachBaoGom) { this.keHoachBaoGom = keHoachBaoGom; }
    public String getMaKHDTBaoGom() { return ThamChieu.ma(keHoachBaoGom, KeHoachDieuTri::getMaKHDT); }
    public void setMaKHDTBaoGom(String ma) { keHoachBaoGom = ThamChieu.tuMa(ma, KeHoachDieuTri::new, KeHoachDieuTri::setMaKHDT); }
    public BigDecimal tienNgoaiGoi() { return daThucHien && keHoachBaoGom == null ? tinhThanhTien() : BigDecimal.ZERO; }
    public boolean isDaThucHien() { return daThucHien; }
    public void setDaThucHien(boolean value) { daThucHien = value; }
}
