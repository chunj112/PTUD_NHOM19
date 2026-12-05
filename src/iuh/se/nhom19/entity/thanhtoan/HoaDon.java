package iuh.se.nhom19.entity.thanhtoan;

import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.enums.LoaiHoaDon;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.nhansu.NhanVien;

public class HoaDon {
    private String maHD;
    private LoaiHoaDon loaiHoaDon = LoaiHoaDon.PHIEU_KHAM;
    private String maKHDT;
    private String tenPhacDo;
    private BigDecimal daThu = BigDecimal.ZERO;
    private String maPhieuKham;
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
		this.maPhieuKham = maPhieuKham;
		this.phieuKham = phieuKham;
		this.benhNhan = benhNhan;
		this.nhanVienLap = nhanVienLap;
		this.ngayLap = ngayLap;
		this.ghiChu = ghiChu;
		this.trangThai = trangThai;
		this.chiTiet = chiTiet;
	}
    
    public String getMaHD() {
        return maHD;
    }

    public void setMaHD(String maHD) {
        this.maHD = maHD;
    }

    public String getMaPhieuKham() {
        return maPhieuKham;
    }

    public void setMaPhieuKham(String maPhieuKham) {
        this.maPhieuKham = maPhieuKham;
    }

    /** Thông tin phiếu liên kết được đọc khi xuất hóa đơn, không thêm cột SQL. */
    public PhieuKham getPhieuKham() {
        return phieuKham;
    }

    public void setPhieuKham(PhieuKham phieuKham) {
        this.phieuKham = phieuKham;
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
        this.chiTiet = chiTiet;
    }

    public LoaiHoaDon getLoaiHoaDon() { return loaiHoaDon; }
    public void setLoaiHoaDon(LoaiHoaDon loai) { loaiHoaDon = loai; }
    public boolean laHoaDonPhacDo() { return loaiHoaDon == LoaiHoaDon.PHAC_DO; }
    public String getMaKHDT() { return maKHDT; }
    public void setMaKHDT(String ma) { maKHDT = ma; }
    public String getTenPhacDo() { return tenPhacDo; }
    public void setTenPhacDo(String ten) { tenPhacDo = ten; }
    public BigDecimal getDaThu() { return daThu; }
    public void setDaThu(BigDecimal tien) { daThu = tien; }
    public BigDecimal getConLai() { return tinhTongTien().subtract(daThu); }

    public BigDecimal tinhTongTien() {
        BigDecimal tong = BigDecimal.ZERO;
        for (ChiTietHoaDon dong : chiTiet)
            tong = tong.add(dong.tinhThanhTien());
        return tong;
    }
}
