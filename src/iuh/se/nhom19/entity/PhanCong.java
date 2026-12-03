package iuh.se.nhom19.entity;

import java.time.*;
import iuh.se.nhom19.entity.enums.CaLam;

public class PhanCong {
    private String maPC;
    private NhanVien nhanVien;
    private PhongKham phong;
    private LocalDate ngayLam;
    private LocalTime gioBatDau;
    private LocalTime gioKetThuc;
    private CaLam caLam;
    private String noiDungCongViec;

    public PhanCong() {
    }

    public PhanCong(String maPC, NhanVien nhanVien, PhongKham phong, LocalDate ngayLam, LocalTime gioBatDau,
			LocalTime gioKetThuc, CaLam caLam, String noiDungCongViec) {
		this.maPC = maPC;
		this.nhanVien = nhanVien;
		this.phong = phong;
		this.ngayLam = ngayLam;
		this.gioBatDau = gioBatDau;
		this.gioKetThuc = gioKetThuc;
		this.caLam = caLam;
		this.noiDungCongViec = noiDungCongViec;
	}
    
    public String getMaPC() {
        return maPC;
    }

    public void setMaPC(String maPC) {
        this.maPC = maPC;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public PhongKham getPhong() {
        return phong;
    }

    public void setPhong(PhongKham phong) {
        this.phong = phong;
    }

    public LocalDate getNgayLam() {
        return ngayLam;
    }

    public void setNgayLam(LocalDate ngayLam) {
        this.ngayLam = ngayLam;
    }

    public LocalTime getGioBatDau() {
        return gioBatDau;
    }

    public void setGioBatDau(LocalTime gioBatDau) {
        this.gioBatDau = gioBatDau;
    }

    public LocalTime getGioKetThuc() {
        return gioKetThuc;
    }

    public void setGioKetThuc(LocalTime gioKetThuc) {
        this.gioKetThuc = gioKetThuc;
    }

    public CaLam getCaLam() {
        return caLam;
    }

    public void setCaLam(CaLam caLam) {
        this.caLam = caLam;
    }

    public boolean dungKhungCa() {
        return caLam != null && caLam.dungKhung(gioBatDau, gioKetThuc);
    }

    public boolean trungCa(CaLam ca) {
        return caLam == ca || gioBatDau.isBefore(ca.getGioMuonNhat())
                && gioKetThuc.isAfter(ca.getGioSomNhat());
    }

    public String getNoiDungCongViec() {
        return noiDungCongViec;
    }

    public void setNoiDungCongViec(String noiDungCongViec) {
        this.noiDungCongViec = noiDungCongViec;
    }

    @Override
    public String toString() {
        return caLam + " · " + gioBatDau + "–" + gioKetThuc + " · "
                + getMaPhongHienThi();
    }

    public String getMaPhongHienThi() { return phong == null ? "—" : phong.getMaPhong(); }
}
