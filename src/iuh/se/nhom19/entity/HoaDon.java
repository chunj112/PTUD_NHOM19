package iuh.se.nhom19.entity;

import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;

public class HoaDon {
    private String maHD;
    private PhieuKham phieuKham;
    private BenhNhan benhNhan;
    private NhanVien nhanVienLap;
    private LocalDateTime ngayLap;
    private String ghiChu;
    private TrangThaiHoaDon trangThai;
    private List<ChiTietHoaDon> chiTiet = new ArrayList<>();

    public HoaDon() {
    }

    public HoaDon(String maHD, String maPhieuKham, PhieuKham phieuKham, BenhNhan benhNhan, NhanVien nhanVienLap,
			LocalDateTime ngayLap, String ghiChu, TrangThaiHoaDon trangThai, List<ChiTietHoaDon> chiTiet) {
		this.maHD = maHD;
		setMaPhieuKham(maPhieuKham);
		if (phieuKham != null) setPhieuKham(phieuKham);
		this.benhNhan = benhNhan;
		this.nhanVienLap = nhanVienLap;
		this.ngayLap = ngayLap;
		this.ghiChu = ghiChu;
		this.trangThai = trangThai;
		setChiTiet(chiTiet);
	}
    
    public String getMaHD() {
        return maHD;
    }

    public void setMaHD(String maHD) {
        this.maHD = maHD;
    }

    public String getMaPhieuKham() {
        return ThamChieu.ma(phieuKham, PhieuKham::getMaPhieuKham);
    }

    public void setMaPhieuKham(String maPhieuKham) {
        phieuKham = ThamChieu.tuMa(maPhieuKham, PhieuKham::new, PhieuKham::setMaPhieuKham);
    }

    public PhieuKham getPhieuKham() {
        return phieuKham;
    }

    public void setPhieuKham(PhieuKham phieuKham) {
        this.phieuKham = phieuKham;
        for (var dong : chiTiet)
            if (dong.getChiTietPhieuKham() != null) dong.getChiTietPhieuKham().setPhieuKham(phieuKham);
    }

    public BenhNhan getBenhNhan() {
        return benhNhan;
    }

    public void setBenhNhan(BenhNhan benhNhan) {
        this.benhNhan = benhNhan;
    }

    public NhanVien getNhanVienLap() {
        return nhanVienLap;
    }

    public void setNhanVienLap(NhanVien nhanVienLap) {
        this.nhanVienLap = nhanVienLap;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public TrangThaiHoaDon getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThaiHoaDon trangThai) {
        this.trangThai = trangThai;
    }

    public List<ChiTietHoaDon> getChiTiet() {
        return chiTiet;
    }

    public void setChiTiet(List<ChiTietHoaDon> chiTiet) {
        chiTiet.forEach(dong -> dong.setHoaDon(this));
        this.chiTiet = chiTiet;
    }

    public void themChiTiet(ChiTietHoaDon dong) {
        dong.setHoaDon(this);
        chiTiet.add(dong);
    }

    public BigDecimal tinhTongTien() {
        BigDecimal tong = BigDecimal.ZERO;
        for (ChiTietHoaDon dong : chiTiet)
            tong = tong.add(dong.tinhThanhTien());
        return tong;
    }
}
