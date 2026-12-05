package iuh.se.nhom19.entity.lichhen;

import java.time.*;
import iuh.se.nhom19.entity.enums.TrangThaiLichHen;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.nhansu.PhanCong;

public class LichHen {
    private String maLH;
    private String maDX;
    private String maBuoiDieuTri,tenBuoiTaiKham;
    private String tenPhacDoTaiKham, tenDotTaiKham;
    private String maBN;
    private NhanVien nhaSi;
    private LocalDate ngayHen;
    private LocalTime gioBatDau;
    private LocalTime gioKetThuc;
    private String hoTen;
    private String soDienThoai;
    private String lyDoKham;
    private String ghiChu;
    private TrangThaiLichHen trangThai;
    private String maPhong;
    private String maPC;
    private PhanCong phanCong;
    private java.util.List<DichVuLichHen> dichVuDuKien = new java.util.ArrayList<>();

    public LichHen() {
    }

    public LichHen(String maLH, String maBN, NhanVien nhaSi, LocalDate ngayHen, LocalTime gioBatDau,
			LocalTime gioKetThuc, String hoTen, String soDienThoai, String lyDoKham, TrangThaiLichHen trangThai,
			String maPhong, String maPC) {
		this.maLH = maLH;
		this.maBN = maBN;
		this.nhaSi = nhaSi;
		this.ngayHen = ngayHen;
		this.gioBatDau = gioBatDau;
		this.gioKetThuc = gioKetThuc;
		this.hoTen = hoTen;
		this.soDienThoai = soDienThoai;
		this.lyDoKham = lyDoKham;
		this.trangThai = trangThai;
		this.maPhong = maPhong;
		this.maPC = maPC;
	}
    
    public String getMaLH() {
        return maLH;
    }

    public void setMaLH(String maLH) {
        this.maLH = maLH;
    }

    public String getMaBN() {
        return maBN;
    }

    public void setMaBN(String maBN) {
        this.maBN = maBN;
    }

    public NhanVien getNhaSi() {
        return nhaSi;
    }

    public void setNhaSi(NhanVien nhaSi) {
        this.nhaSi = nhaSi;
    }

    public LocalDate getNgayHen() {
        return ngayHen;
    }

    public void setNgayHen(LocalDate ngayHen) {
        this.ngayHen = ngayHen;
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

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getLyDoKham() {
        return lyDoKham;
    }

    public void setLyDoKham(String lyDoKham) {
        this.lyDoKham = lyDoKham;
    }

    public String getGhiChu() { return ghiChu; }

    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public TrangThaiLichHen getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiLichHen trangThai) {
        this.trangThai = trangThai;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public String getMaPC() {
        return maPC;
    }

    public void setMaPC(String maPC) {
        this.maPC = maPC;
    }

    public PhanCong getPhanCong() {
        return phanCong;
    }

    public void setPhanCong(PhanCong phanCong) {
        this.phanCong = phanCong;
    }

    public java.util.List<DichVuLichHen> getDichVuDuKien() { return dichVuDuKien; }

    public void setDichVuDuKien(java.util.List<DichVuLichHen> dichVuDuKien) {
        this.dichVuDuKien = new java.util.ArrayList<>(dichVuDuKien);
    }

    public String getMaDX() { return maDX; }
    public void setMaDX(String value) { maDX=value; }
    public String getMaBuoiDieuTri(){return maBuoiDieuTri;}
    public void setBuoiDieuTri(String id,String ten){maBuoiDieuTri=id;tenBuoiTaiKham=ten;}
    public void setNguonTaiKham(String phacDo,String dot) { tenPhacDoTaiKham=phacDo;tenDotTaiKham=dot; }
    public String getNhanTaiKham() {
        return maDX==null?null:DeXuatTaiKham.nhanTaiKham(tenPhacDoTaiKham,tenDotTaiKham)
                +(tenBuoiTaiKham==null?"":" · "+tenBuoiTaiKham);
    }
}
