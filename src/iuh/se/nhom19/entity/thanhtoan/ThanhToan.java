package iuh.se.nhom19.entity.thanhtoan;

import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.enums.LoaiHoaDon;
import iuh.se.nhom19.entity.enums.PhuongThucThanhToan;
import iuh.se.nhom19.entity.enums.TrangThaiThanhToan;

public class ThanhToan {
    private String maThanhToan;
    private String maHD;
    private LocalDateTime ngayThanhToan;
    private PhuongThucThanhToan phuongThucThanhToan;
    private TrangThaiThanhToan trangThaiThanhToan;
    private BigDecimal soTien;
    private String maGiaoDich;
    private LoaiHoaDon loaiHoaDon = LoaiHoaDon.PHIEU_KHAM;
    private String maYeuCau;
    private String maNVXacNhan;
    private String tenNVXacNhan;
    private String ghiChu;

    public ThanhToan() {
    }

    public ThanhToan(String maThanhToan, String maHD, LocalDateTime ngayThanhToan,
            PhuongThucThanhToan phuongThucThanhToan, TrangThaiThanhToan trangThaiThanhToan, BigDecimal soTien,
            String maGiaoDich) {
        this.maThanhToan = maThanhToan;
        this.maHD = maHD;
        this.ngayThanhToan = ngayThanhToan;
        this.phuongThucThanhToan = phuongThucThanhToan;
        this.trangThaiThanhToan = trangThaiThanhToan;
        this.soTien = soTien;
        this.maGiaoDich = maGiaoDich;
    }

    public String getMaThanhToan() {
        return maThanhToan;
    }

    public void setMaThanhToan(String maThanhToan) {
        this.maThanhToan = maThanhToan;
    }

    public String getMaHD() {
        return maHD;
    }

    public void setMaHD(String maHD) {
        this.maHD = maHD;
    }

    public LocalDateTime getNgayThanhToan() {
        return ngayThanhToan;
    }

    public void setNgayThanhToan(LocalDateTime ngayThanhToan) {
        this.ngayThanhToan = ngayThanhToan;
    }

    public PhuongThucThanhToan getPhuongThucThanhToan() {
        return phuongThucThanhToan;
    }

    public void setPhuongThucThanhToan(PhuongThucThanhToan phuongThucThanhToan) {
        this.phuongThucThanhToan = phuongThucThanhToan;
    }

    public TrangThaiThanhToan getTrangThaiThanhToan() {
        return trangThaiThanhToan;
    }

    public void setTrangThaiThanhToan(TrangThaiThanhToan trangThaiThanhToan) {
        this.trangThaiThanhToan = trangThaiThanhToan;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public LoaiHoaDon getLoaiHoaDon() { return loaiHoaDon; }
    public void setLoaiHoaDon(LoaiHoaDon loai) { loaiHoaDon = loai; }
    public String getMaYeuCau() { return maYeuCau; }
    public void setMaYeuCau(String ma) { maYeuCau = ma; }
    public String getMaNVXacNhan() { return maNVXacNhan; }
    public void setMaNVXacNhan(String ma) { maNVXacNhan = ma; }
    public String getTenNVXacNhan() { return tenNVXacNhan; }
    public void setTenNVXacNhan(String ten) { tenNVXacNhan = ten; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String chu) { ghiChu = chu; }

    public String getMaGiaoDich() {
        return maGiaoDich;
    }

    public void setMaGiaoDich(String ma) {
        this.maGiaoDich = ma;
    }
}
