package iuh.se.nhom19.entity;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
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
}
