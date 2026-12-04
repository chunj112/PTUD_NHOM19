package iuh.se.nhom19.entity;

import java.math.BigDecimal;
import iuh.se.nhom19.entity.record.KhoanThuKeHoach;

public class ChiTietHoaDon {
    private String maCTHD;
    private HoaDon hoaDon;
    private ChiTietPhieuKham chiTietPhieuKham;
    private KhoanThuKeHoach khoanThu;
    // Tên và giá áp dụng được lưu cùng chứng từ khi lập hóa đơn.
    private String tenDichVu;
    private BigDecimal donGiaApDung;
    private int soLuong;

    public ChiTietHoaDon() {
    }

    public static ChiTietHoaDon tuDichVu(String ma, ChiTietPhieuKham dong) {
        var chiTiet = new ChiTietHoaDon();
        chiTiet.setMaCTHD(ma);
        chiTiet.setChiTietPhieuKham(dong);
        chiTiet.setTenDichVu(dong.getDichVu().getTenDV());
        chiTiet.setSoLuong(dong.getSoLuong());
        chiTiet.setDonGiaApDung(dong.getDonGiaApDung());
        return chiTiet;
    }

    public static ChiTietHoaDon tuKhoanThu(String ma, KhoanThuKeHoach khoan) {
        var chiTiet = new ChiTietHoaDon();
        chiTiet.setMaCTHD(ma);
        chiTiet.setKhoanThu(khoan);
        chiTiet.setTenDichVu(khoan.ten());
        chiTiet.setSoLuong(1);
        chiTiet.setDonGiaApDung(khoan.soTien());
        return chiTiet;
    }
    
    public ChiTietHoaDon(String maCTHD, String maHD, String maCTPK, String tenDichVu, BigDecimal donGiaApDung, int soLuong) {
		this.maCTHD = maCTHD;
		setMaHD(maHD);
		setMaCTPK(maCTPK);
		this.tenDichVu = tenDichVu;
		this.donGiaApDung = donGiaApDung;
		this.soLuong = soLuong;
	}

    public String getMaCTHD() {
        return maCTHD;
    }

    public void setMaCTHD(String maCTHD) {
        this.maCTHD = maCTHD;
    }

    public String getMaHD() {
        return ThamChieu.ma(hoaDon, HoaDon::getMaHD);
    }

    public void setMaHD(String maHD) {
        hoaDon = ThamChieu.tuMa(maHD, HoaDon::new, HoaDon::setMaHD);
    }

    public String getMaCTPK() {
        return ThamChieu.ma(chiTietPhieuKham, ChiTietPhieuKham::getMaCTPK);
    }

    public void setMaCTPK(String maCTPK) {
        chiTietPhieuKham = ThamChieu.tuMa(maCTPK, ChiTietPhieuKham::new, ChiTietPhieuKham::setMaCTPK);
    }

    public HoaDon getHoaDon() { return hoaDon; }
    public void setHoaDon(HoaDon hoaDon) { this.hoaDon = hoaDon; }
    public ChiTietPhieuKham getChiTietPhieuKham() { return chiTietPhieuKham; }
    public void setChiTietPhieuKham(ChiTietPhieuKham chiTietPhieuKham) { this.chiTietPhieuKham = chiTietPhieuKham; }

    public String getTenDichVu() {
        return tenDichVu;
    }

    public void setTenDichVu(String tenDichVu) {
        this.tenDichVu = tenDichVu;
    }

    public BigDecimal getDonGiaApDung() {
        return donGiaApDung;
    }

    public void setDonGiaApDung(BigDecimal donGiaApDung) {
        this.donGiaApDung = donGiaApDung;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal tinhThanhTien() {
        return donGiaApDung.multiply(BigDecimal.valueOf(soLuong));
    }

    public KhoanThuKeHoach getKhoanThu() { return khoanThu; }
    public void setKhoanThu(KhoanThuKeHoach khoanThu) { this.khoanThu = khoanThu; }
    public String getMaKhoanThu() { return ThamChieu.ma(khoanThu, KhoanThuKeHoach::maKhoanThu); }
    public String getNguon() { return khoanThu == null ? "Dịch vụ ngoài gói" : "Khoản thu phác đồ"; }
}
