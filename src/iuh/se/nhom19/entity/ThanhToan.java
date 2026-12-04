package iuh.se.nhom19.entity;

import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;

public class ThanhToan {
    private String maThanhToan;
    private HoaDon hoaDon;
    private LocalDateTime ngayThanhToan;
    private PhuongThucThanhToan phuongThucThanhToan;
    private TrangThaiThanhToan trangThaiThanhToan;
    private BigDecimal soTien;
    private String maGiaoDich;

    public ThanhToan() {
    }

    public ThanhToan(String maThanhToan, String maHD, LocalDateTime ngayThanhToan,
            PhuongThucThanhToan phuongThucThanhToan, TrangThaiThanhToan trangThaiThanhToan, BigDecimal soTien,
            String maGiaoDich) {
        this.maThanhToan = maThanhToan;
        setMaHD(maHD);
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
        return ThamChieu.ma(hoaDon, HoaDon::getMaHD);
    }

    public void setMaHD(String maHD) {
        hoaDon = ThamChieu.tuMa(maHD, HoaDon::new, HoaDon::setMaHD);
    }

    public HoaDon getHoaDon() { return hoaDon; }
    public void setHoaDon(HoaDon hoaDon) { this.hoaDon = hoaDon; }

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

    public String getMaGiaoDich() {
        return maGiaoDich;
    }

    public void setMaGiaoDich(String ma) {
        this.maGiaoDich = ma;
    }
}
