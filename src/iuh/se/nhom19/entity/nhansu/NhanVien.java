package iuh.se.nhom19.entity.nhansu;

import java.time.LocalDate;

import iuh.se.nhom19.entity.enums.ChucVu;

public class NhanVien {
    private String maNV;
    private String hoTen;
    private String gioiTinh;
    private LocalDate ngaySinh;
    private String soDienThoai;
    private String diaChi;
    private ChucVu chucVu;
    private boolean trangThaiLamViec;
    private String email;

    public NhanVien() {
    }

    public NhanVien(String maNV, String hoTen, String gioiTinh, LocalDate ngaySinh, String soDienThoai, String diaChi,
            ChucVu chucVu, boolean trangThaiLamViec, String email) {
        this.maNV = maNV;
        this.hoTen = hoTen;
        this.gioiTinh = gioiTinh;
        this.ngaySinh = ngaySinh;
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
        this.chucVu = chucVu;
        this.trangThaiLamViec = trangThaiLamViec;
        this.email = email;
    }

    public String getMaNV() {
        return maNV;
    }

    public void setMaNV(String maNV) {
        this.maNV = maNV;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(String gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(LocalDate ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public ChucVu getChucVu() {
        return chucVu;
    }

    public void setChucVu(ChucVu chucVu) {
        this.chucVu = chucVu;
    }

    public boolean isTrangThaiLamViec() {
        return trangThaiLamViec;
    }

    public void setTrangThaiLamViec(boolean trangThaiLamViec) {
        this.trangThaiLamViec = trangThaiLamViec;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
