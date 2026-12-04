package iuh.se.nhom19.entity;

import java.time.*;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import java.util.ArrayList;
import java.util.List;

public class PhieuKham {
    private String maPhieuKham;
    private BenhNhan benhNhan;
    private NhanVien nhaSi;
    private PhongKham phong;
    private LichHen lichHen;
    private int soThuTu;
    private LocalDate ngayCapSo;
    private TrangThaiKham trangThaiKham;
    private String lyDo;
    private LocalDateTime thoiDiemTiepNhan;
    private LocalDate ngayKham;
    private String tinhTrangLamSan;
    private String chanDoan;
    private String chanDoanNhapTay;
    private int phienBanNhap;
    private String ghiChu;
    private List<ChiTietPhieuKham> danhSachDichVu = new ArrayList<>();
    private PhanCong phanCong;
    private LocalDateTime thoiDiemBatDau;
    private LocalDateTime thoiDiemHoanTat;

    public PhieuKham() {
    }

    public PhieuKham(String maPhieuKham, BenhNhan benhNhan, NhanVien nhaSi, PhongKham phong, String maLH,
			int soThuTu, LocalDate ngayCapSo, TrangThaiKham trangThaiKham, String lyDo,
			LocalDateTime thoiDiemTiepNhan, LocalDate ngayKham, String tinhTrangLamSan, String chanDoan,
			String ghiChu, List<ChiTietPhieuKham> danhSachDichVu, String maPC, LocalDateTime thoiDiemBatDau,
			LocalDateTime thoiDiemHoanTat) {
		this.maPhieuKham = maPhieuKham;
		this.benhNhan = benhNhan;
		this.nhaSi = nhaSi;
		this.phong = phong;
		setMaLH(maLH);
		this.soThuTu = soThuTu;
		this.ngayCapSo = ngayCapSo;
		this.trangThaiKham = trangThaiKham;
		this.lyDo = lyDo;
		this.thoiDiemTiepNhan = thoiDiemTiepNhan;
		this.ngayKham = ngayKham;
		this.tinhTrangLamSan = tinhTrangLamSan;
		this.chanDoan = chanDoan;
		this.ghiChu = ghiChu;
		setDanhSachDichVu(danhSachDichVu);
		setMaPC(maPC);
		this.thoiDiemBatDau = thoiDiemBatDau;
		this.thoiDiemHoanTat = thoiDiemHoanTat;
	}
    
    public String getMaPhieuKham() {
        return maPhieuKham;
    }

    public void setMaPhieuKham(String maPhieuKham) {
        this.maPhieuKham = maPhieuKham;
    }

    public BenhNhan getBenhNhan() {
        return benhNhan;
    }

    public void setBenhNhan(BenhNhan benhNhan) {
        this.benhNhan = benhNhan;
    }

    public NhanVien getNhaSi() {
        return nhaSi;
    }

    public void setNhaSi(NhanVien nhaSi) {
        this.nhaSi = nhaSi;
    }

    public PhongKham getPhong() {
        return phong;
    }

    public void setPhong(PhongKham phong) {
        this.phong = phong;
    }

    public LichHen getLichHen() { return lichHen; }
    public void setLichHen(LichHen lichHen) { this.lichHen = lichHen; }
    public String getMaLH() { return ThamChieu.ma(lichHen, LichHen::getMaLH); }
    public void setMaLH(String maLH) { lichHen = ThamChieu.tuMa(maLH, LichHen::new, LichHen::setMaLH); }

    public int getSoThuTu() {
        return soThuTu;
    }

    public void setSoThuTu(int soThuTu) {
        this.soThuTu = soThuTu;
    }

    public LocalDate getNgayCapSo() {
        return ngayCapSo;
    }

    public void setNgayCapSo(LocalDate ngayCapSo) {
        this.ngayCapSo = ngayCapSo;
    }

    public TrangThaiKham getTrangThaiKham() {
        return trangThaiKham;
    }

    public void setTrangThaiKham(TrangThaiKham trangThaiKham) {
        this.trangThaiKham = trangThaiKham;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

    public LocalDateTime getThoiDiemTiepNhan() {
        return thoiDiemTiepNhan;
    }

    public void setThoiDiemTiepNhan(LocalDateTime thoiDiemTiepNhan) {
        this.thoiDiemTiepNhan = thoiDiemTiepNhan;
    }

    public LocalDate getNgayKham() {
        return ngayKham;
    }

    public void setNgayKham(LocalDate ngayKham) {
        this.ngayKham = ngayKham;
    }

    public String getTinhTrangLamSan() {
        return tinhTrangLamSan;
    }

    public void setTinhTrangLamSan(String tinhTrangLamSan) {
        this.tinhTrangLamSan = tinhTrangLamSan;
    }

    public String getChanDoan() {
        return chanDoan;
    }

    public void setChanDoan(String chanDoan) {
        this.chanDoan = chanDoan;
    }
    public String getChanDoanNhapTay() { return chanDoanNhapTay; }
    public void setChanDoanNhapTay(String chanDoanNhapTay) { this.chanDoanNhapTay = chanDoanNhapTay; }
    public int getPhienBanNhap() { return phienBanNhap; }
    public void setPhienBanNhap(int phienBanNhap) { this.phienBanNhap = phienBanNhap; }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public List<ChiTietPhieuKham> getDanhSachDichVu() {
        return danhSachDichVu;
    }

    public void setDanhSachDichVu(List<ChiTietPhieuKham> danhSachDichVu) {
        danhSachDichVu.forEach(dong -> dong.setPhieuKham(this));
        this.danhSachDichVu = danhSachDichVu;
    }

    public PhanCong getPhanCong() { return phanCong; }
    public void setPhanCong(PhanCong phanCong) { this.phanCong = phanCong; }
    public String getMaPC() { return ThamChieu.ma(phanCong, PhanCong::getMaPC); }
    public void setMaPC(String maPC) { phanCong = ThamChieu.tuMa(maPC, PhanCong::new, PhanCong::setMaPC); }

    public LocalDateTime getThoiDiemBatDau() {
        return thoiDiemBatDau;
    }

    public void setThoiDiemBatDau(LocalDateTime thoiDiemBatDau) {
        this.thoiDiemBatDau = thoiDiemBatDau;
    }

    public LocalDateTime getThoiDiemHoanTat() {
        return thoiDiemHoanTat;
    }

    public void setThoiDiemHoanTat(LocalDateTime thoiDiemHoanTat) {
        this.thoiDiemHoanTat = thoiDiemHoanTat;
    }
}
