package iuh.se.nhom19.entity;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
public class KeHoachDieuTri {
    private String maKHDT;
    private String maBN;
    private String maNhaSiLap;
    private String maPhieuKhamKhoiTao;
    private String ten;
    private String mucTieu;
    private LocalDateTime ngayLap;
    private LocalDate batDau;
    private LocalDate ketThuc;
    private BigDecimal chiPhiDuKien;
    private BigDecimal giaThoaThuan;
    private TrangThaiKeHoach trangThai = TrangThaiKeHoach.NHAP;
    private String ghiChu;
    private String maGoiDieuTri, phamViDieuTri, chanDoanLienQuan;
    private String ghiChuThoaThuan, maNVTuvan, maNVChotGia;
    private Boolean benhNhanDongY;
    private boolean tinhTheoDonVi;
    private boolean choDuyetNgoaiLe;
    private LocalDateTime lucTuVan, lucChotGia;
    private LocalDateTime capNhat;
    private List<DotDieuTri> cacDot = new ArrayList<>();
    public KeHoachDieuTri() {
    }
    public KeHoachDieuTri(KeHoachDieuTri cu) {
        this.maKHDT=cu.maKHDT;
        this.maBN=cu.maBN;
        this.maNhaSiLap=cu.maNhaSiLap;
        this.maPhieuKhamKhoiTao=cu.maPhieuKhamKhoiTao;
        this.ten=cu.ten;
        this.mucTieu=cu.mucTieu;
        this.ngayLap=cu.ngayLap;
        this.batDau=cu.batDau;
        this.ketThuc=cu.ketThuc;
        this.chiPhiDuKien=cu.chiPhiDuKien;
        this.giaThoaThuan=cu.giaThoaThuan;
        this.trangThai=cu.trangThai;
        this.ghiChu=cu.ghiChu;
        this.maGoiDieuTri=cu.maGoiDieuTri;
        this.phamViDieuTri=cu.phamViDieuTri;
        this.chanDoanLienQuan=cu.chanDoanLienQuan;
        this.benhNhanDongY=cu.benhNhanDongY;
        this.tinhTheoDonVi=cu.tinhTheoDonVi;
        this.choDuyetNgoaiLe=cu.choDuyetNgoaiLe;
        this.ghiChuThoaThuan=cu.ghiChuThoaThuan;
        this.maNVTuvan=cu.maNVTuvan;
        this.maNVChotGia=cu.maNVChotGia;
        this.lucTuVan=cu.lucTuVan;
        this.lucChotGia=cu.lucChotGia;
        this.capNhat=cu.capNhat;
        this.cacDot=cu.cacDot.stream().map(DotDieuTri::new).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }
    public String getMaKHDT() {
        return maKHDT;
    }
    public BigDecimal getGiaThoaThuan(){return giaThoaThuan;}
    public void setGiaThoaThuan(BigDecimal gia){giaThoaThuan=gia;}
    public void setMaKHDT(String value) {
        maKHDT=value;
    }
    public String getMaBN() {
        return maBN;
    }
    public void setMaBN(String value) {
        maBN=value;
    }
    public String getMaNhaSiLap() {
        return maNhaSiLap;
    }
    public void setMaNhaSiLap(String value) {
        maNhaSiLap=value;
    }
    public String getMaPhieuKhamKhoiTao() {
        return maPhieuKhamKhoiTao;
    }
    public void setMaPhieuKhamKhoiTao(String value) {
        maPhieuKhamKhoiTao=value;
    }
    public String getTen() {
        return ten;
    }
    public void setTen(String value) {
        ten=value;
    }
    public String getMucTieu() {
        return mucTieu;
    }
    public void setMucTieu(String value) {
        mucTieu=value;
    }
    public LocalDateTime getNgayLap() {
        return ngayLap;
    }
    public void setNgayLap(LocalDateTime value) {
        ngayLap=value;
    }
    public LocalDate getBatDau() {
        return batDau;
    }
    public void setBatDau(LocalDate value) {
        batDau=value;
    }
    public LocalDate getKetThuc() {
        return ketThuc;
    }
    public void setKetThuc(LocalDate value) {
        ketThuc=value;
    }
    public BigDecimal getChiPhiDuKien() {
        return chiPhiDuKien;
    }
    public void setChiPhiDuKien(BigDecimal value) {
        chiPhiDuKien=value;
    }
    public TrangThaiKeHoach getTrangThai() {
        return trangThai;
    }
    public void setTrangThai(TrangThaiKeHoach value) {
        trangThai=value;
    }
    public String getGhiChu() {
        return ghiChu;
    }
    public void setGhiChu(String value) {
        ghiChu=value;
    }
    public LocalDateTime getCapNhat() {
        return capNhat;
    }
    public void setCapNhat(LocalDateTime value) {
        capNhat=value;
    }
    public List<DotDieuTri> getCacDot() {
        return cacDot;
    }
    public void setCacDot(List<DotDieuTri> value) {
        cacDot=value;
    }
    public String getMaGoiDieuTri() { return maGoiDieuTri; }
    public void setMaGoiDieuTri(String v) { maGoiDieuTri=v; }
    public String getPhamViDieuTri() { return phamViDieuTri; }
    public void setPhamViDieuTri(String v) { phamViDieuTri=v; }
    public String getChanDoanLienQuan() { return chanDoanLienQuan; }
    public void setChanDoanLienQuan(String v) { chanDoanLienQuan=v; }
    public Boolean getBenhNhanDongY() { return benhNhanDongY; }
    public boolean isTinhTheoDonVi() { return tinhTheoDonVi; }
    public void setTinhTheoDonVi(boolean value) { tinhTheoDonVi=value; }
    public boolean isChoDuyetNgoaiLe(){return choDuyetNgoaiLe;}
    public void setChoDuyetNgoaiLe(boolean value){choDuyetNgoaiLe=value;}
    public void setBenhNhanDongY(Boolean v) { benhNhanDongY=v; }
    public String getGhiChuThoaThuan() { return ghiChuThoaThuan; }
    public void setGhiChuThoaThuan(String v) { ghiChuThoaThuan=v; }
    public String getMaNVTuvan() { return maNVTuvan; }
    public void setMaNVTuvan(String v) { maNVTuvan=v; }
    public String getMaNVChotGia() { return maNVChotGia; }
    public void setMaNVChotGia(String v) { maNVChotGia=v; }
    public LocalDateTime getLucTuVan() { return lucTuVan; }
    public void setLucTuVan(LocalDateTime v) { lucTuVan=v; }
    public LocalDateTime getLucChotGia() { return lucChotGia; }
    public void setLucChotGia(LocalDateTime v) { lucChotGia=v; }
}
