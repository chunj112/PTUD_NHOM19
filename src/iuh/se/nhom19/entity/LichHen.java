package iuh.se.nhom19.entity;

import java.time.*;
import iuh.se.nhom19.entity.enums.TrangThaiLichHen;
import iuh.se.nhom19.entity.record.BuoiDieuTri;
import iuh.se.nhom19.entity.record.DeXuatTaiKham;

public class LichHen {
    private String maLH;
    private DeXuatTaiKham deXuatTaiKham;
    private BuoiDieuTri buoiDieuTri;
    private String tenPhacDoTaiKham, tenDotTaiKham;
    private BenhNhan benhNhan;
    private NhanVien nhaSi;
    private LocalDate ngayHen;
    private LocalTime gioBatDau;
    private LocalTime gioKetThuc;
    private LocalDateTime thoiDiemTiepNhanKham;
    private LocalDateTime thoiDiemHoanTatKham;
    private String hoTen;
    private String soDienThoai;
    private String lyDoKham;
    private TrangThaiLichHen trangThai;
    private PhongKham phong;
    private PhanCong phanCong;
    private java.util.List<DichVuLichHen> dichVuDuKien = new java.util.ArrayList<>();

    public LichHen() {
    }

    public LichHen(String maLH, String maBN, NhanVien nhaSi, LocalDate ngayHen, LocalTime gioBatDau,
			LocalTime gioKetThuc, String hoTen, String soDienThoai, String lyDoKham, TrangThaiLichHen trangThai,
			String maPhong, String maPC) {
		this.maLH = maLH;
		setMaBN(maBN);
		this.nhaSi = nhaSi;
		this.ngayHen = ngayHen;
		this.gioBatDau = gioBatDau;
		this.gioKetThuc = gioKetThuc;
		this.hoTen = hoTen;
		this.soDienThoai = soDienThoai;
		this.lyDoKham = lyDoKham;
		this.trangThai = trangThai;
		setMaPhong(maPhong);
		setMaPC(maPC);
	}
    
    public String getMaLH() {
        return maLH;
    }

    public void setMaLH(String maLH) {
        this.maLH = maLH;
    }

    public String getMaBN() {
        return ThamChieu.ma(benhNhan, BenhNhan::getMaBN);
    }

    public void setMaBN(String maBN) {
        benhNhan = ThamChieu.tuMa(maBN, BenhNhan::new, BenhNhan::setMaBN);
    }

    public BenhNhan getBenhNhan() { return benhNhan; }
    public void setBenhNhan(BenhNhan benhNhan) { this.benhNhan = benhNhan; }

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

    public LocalDateTime getThoiDiemTiepNhanKham() {
        return thoiDiemTiepNhanKham;
    }

    public void setThoiDiemTiepNhanKham(LocalDateTime thoiDiemTiepNhanKham) {
        this.thoiDiemTiepNhanKham = thoiDiemTiepNhanKham;
    }

    public LocalDateTime getThoiDiemHoanTatKham() {
        return thoiDiemHoanTatKham;
    }

    public void setThoiDiemHoanTatKham(LocalDateTime thoiDiemHoanTatKham) {
        this.thoiDiemHoanTatKham = thoiDiemHoanTatKham;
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

    public TrangThaiLichHen getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiLichHen trangThai) {
        this.trangThai = trangThai;
    }

    public String getMaPhong() {
        return ThamChieu.ma(getPhong(), PhongKham::getMaPhong);
    }

    public void setMaPhong(String maPhong) {
        phong = ThamChieu.tuMa(maPhong, PhongKham::new, PhongKham::setMaPhong);
    }

    public PhongKham getPhong() {
        return phanCong != null && phanCong.getPhong() != null ? phanCong.getPhong() : phong;
    }
    public void setPhong(PhongKham phong) { this.phong = phong; }

    public String getMaPC() {
        return ThamChieu.ma(phanCong, PhanCong::getMaPC);
    }

    public void setMaPC(String maPC) {
        phanCong = ThamChieu.tuMa(maPC, PhanCong::new, PhanCong::setMaPC);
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

    public DeXuatTaiKham getDeXuatTaiKham() { return deXuatTaiKham; }
    public void setDeXuatTaiKham(DeXuatTaiKham deXuat) { deXuatTaiKham = deXuat; }
    public String getMaDX() { return ThamChieu.ma(deXuatTaiKham, DeXuatTaiKham::maDX); }
    public void setMaDX(String ma) { deXuatTaiKham = DeXuatTaiKham.theoMa(ma); }
    public BuoiDieuTri getBuoiDieuTri() { return buoiDieuTri; }
    public void setBuoiDieuTri(BuoiDieuTri buoi) { buoiDieuTri = buoi; }
    public String getMaBuoiDieuTri() { return ThamChieu.ma(buoiDieuTri, BuoiDieuTri::maBuoi); }
    public void setBuoiDieuTri(String ma, String ten) { buoiDieuTri = BuoiDieuTri.theoMa(ma, ten); }
    public void setNguonTaiKham(String phacDo,String dot) { tenPhacDoTaiKham=phacDo;tenDotTaiKham=dot; }
    public String getNhanTaiKham() {
        String tenBuoi = buoiDieuTri == null ? null : buoiDieuTri.ten();
        return deXuatTaiKham == null ? null : DeXuatTaiKham.nhanTaiKham(tenPhacDoTaiKham, tenDotTaiKham)
                + (tenBuoi == null ? "" : " · " + tenBuoi);
    }
}
