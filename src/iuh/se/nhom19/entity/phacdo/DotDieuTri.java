package iuh.se.nhom19.entity.phacdo;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.enums.TrangThaiDot;
public class DotDieuTri {
    private String maDot;
    private String lichHenHienThi;
    private String maKHDT;
    private int thuTu;
    private String ten;
    private String noiDung;
    private String maDV;
    private int thoiLuong = 30;
    private LocalDate tuNgay;
    private LocalDate denNgay;
    private TrangThaiDot trangThai = TrangThaiDot.CHUA_LEN_LICH;
    private String maPhieuKhamThucHien;
    private String ghiChu;
    private BigDecimal chiPhiDuKien;
    private List<String> cacPhieu = List.of();
    private List<String> dichVuDuKien = List.of();
    private String phamViDieuTri;
    private int soBuoiDuKien = 1;
    private BigDecimal soTienDeXuat;
    private List<DongBaoGiaDieuTri> baoGia=List.of();
    private boolean choXacNhanPhatSinh;
    private List<BuoiDieuTri> cacBuoi=List.of();
    public DotDieuTri() {
    }
    public DotDieuTri(DotDieuTri cu) {
        this.maDot=cu.maDot;
        this.lichHenHienThi=cu.lichHenHienThi;
        this.maKHDT=cu.maKHDT;
        this.thuTu=cu.thuTu;
        this.ten=cu.ten;
        this.noiDung=cu.noiDung;
        this.maDV=cu.maDV;
        this.thoiLuong=cu.thoiLuong;
        this.tuNgay=cu.tuNgay;
        this.denNgay=cu.denNgay;
        this.trangThai=cu.trangThai;
        this.maPhieuKhamThucHien=cu.maPhieuKhamThucHien;
        this.ghiChu=cu.ghiChu;
        this.chiPhiDuKien=cu.chiPhiDuKien;
        this.cacPhieu=cu.cacPhieu;
        this.dichVuDuKien=cu.dichVuDuKien;
        this.phamViDieuTri=cu.phamViDieuTri;
        this.soBuoiDuKien=cu.soBuoiDuKien;
        this.soTienDeXuat=cu.soTienDeXuat;
        this.baoGia=cu.baoGia;
        this.choXacNhanPhatSinh=cu.choXacNhanPhatSinh;
        this.cacBuoi=cu.cacBuoi;
    }
    public String getMaDot() {
        return maDot;
    }
    public void setMaDot(String value) {
        maDot=value;
    }
    public String getMaKHDT() {
        return maKHDT;
    }
    public void setMaKHDT(String value) {
        maKHDT=value;
    }
    public int getThuTu() {
        return thuTu;
    }
    public void setThuTu(int value) {
        thuTu=value;
    }
    public String getTen() {
        return ten;
    }
    public void setTen(String value) {
        ten=value;
    }
    public String getNoiDung() {
        return noiDung;
    }
    public void setNoiDung(String value) {
        noiDung=value;
    }
    public String getMaDV() {
        return maDV;
    }
    public void setMaDV(String value) {
        maDV=value;
    }
    public int getThoiLuong() {
        return thoiLuong;
    }
    public void setThoiLuong(int value) {
        thoiLuong=value;
    }
    public LocalDate getTuNgay() {
        return tuNgay;
    }
    public void setTuNgay(LocalDate value) {
        tuNgay=value;
    }
    public LocalDate getDenNgay() {
        return denNgay;
    }
    public void setDenNgay(LocalDate value) {
        denNgay=value;
    }
    public TrangThaiDot getTrangThai() {
        return trangThai;
    }
    public void setTrangThai(TrangThaiDot value) {
        trangThai=value;
    }
    public String getMaPhieuKhamThucHien() {
        return maPhieuKhamThucHien;
    }
    public void setMaPhieuKhamThucHien(String value) {
        maPhieuKhamThucHien=value;
    }
    public String getGhiChu() {
        return ghiChu;
    }
    public void setGhiChu(String value) {
        ghiChu=value;
    }
    public BigDecimal getChiPhiDuKien() {
        return chiPhiDuKien;
    }
    public void setChiPhiDuKien(BigDecimal value) {
        chiPhiDuKien=value;
    }
    public String getLichHenHienThi() {
        return lichHenHienThi;
    }
    public void setLichHenHienThi(String value) {
        lichHenHienThi=value;
    }
    public List<String> getCacPhieu() { return cacPhieu; }
    public void setCacPhieu(List<String> cacPhieu) { this.cacPhieu = List.copyOf(cacPhieu); }
    public List<String> getDichVuDuKien() {
        return dichVuDuKien.isEmpty() && maDV != null ? List.of(maDV) : dichVuDuKien;
    }
    public void setDichVuDuKien(List<String> dichVu) {
        this.dichVuDuKien = List.copyOf(dichVu);
        this.maDV = dichVu.isEmpty() ? null : dichVu.getFirst();
    }
    public String getPhamViDieuTri() { return phamViDieuTri; }
    public void setPhamViDieuTri(String v) { phamViDieuTri=v; }
    public int getSoBuoiDuKien() { return soBuoiDuKien; }
    public void setSoBuoiDuKien(int v) { soBuoiDuKien=v; }
    public BigDecimal getSoTienDeXuat() { return soTienDeXuat; }
    public void setSoTienDeXuat(BigDecimal v) { soTienDeXuat=v; }
    public List<DongBaoGiaDieuTri> getBaoGia() { return baoGia; }
    public void setBaoGia(List<DongBaoGiaDieuTri> v) { baoGia=List.copyOf(v); }
    public boolean isChoXacNhanPhatSinh() { return choXacNhanPhatSinh; }
    public void setChoXacNhanPhatSinh(boolean v) { choXacNhanPhatSinh=v; }
    public List<BuoiDieuTri> getCacBuoi(){return cacBuoi;}
    public void setCacBuoi(List<BuoiDieuTri> ds){cacBuoi=List.copyOf(ds);}
}
