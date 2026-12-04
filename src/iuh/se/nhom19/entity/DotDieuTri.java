package iuh.se.nhom19.entity;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.BuoiDieuTri;
import iuh.se.nhom19.entity.record.DongBaoGiaDieuTri;
public class DotDieuTri {
    private String maDot;
    private String lichHenHienThi;
    private KeHoachDieuTri keHoach;
    private int thuTu;
    private String ten;
    private String noiDung;
    private DichVu dichVuChinh;
    private int thoiLuong = 30;
    private LocalDate tuNgay;
    private LocalDate denNgay;
    private TrangThaiDot trangThai = TrangThaiDot.CHUA_LEN_LICH;
    private PhieuKham phieuKhamThucHien;
    private String ghiChu;
    private BigDecimal chiPhiDuKien;
    private List<PhieuKham> cacPhieuKham = List.of();
    private List<DichVu> cacDichVuDuKien = List.of();
    private String phamViDieuTri;
    private int soBuoiDuKien = 1;
    private BigDecimal soTienDeXuat;
    private List<DongBaoGiaDieuTri> baoGia=List.of();
    private boolean choXacNhanPhatSinh;
    private List<BuoiDieuTri> cacBuoi=List.of();
    public DotDieuTri() {
    }
    public DotDieuTri(DotDieuTri cu) {
        this.maDot=cu.maDot;
        this.lichHenHienThi=cu.lichHenHienThi;
        this.keHoach=cu.keHoach;
        this.thuTu=cu.thuTu;
        this.ten=cu.ten;
        this.noiDung=cu.noiDung;
        this.dichVuChinh=cu.dichVuChinh;
        this.thoiLuong=cu.thoiLuong;
        this.tuNgay=cu.tuNgay;
        this.denNgay=cu.denNgay;
        this.trangThai=cu.trangThai;
        this.phieuKhamThucHien=cu.phieuKhamThucHien;
        this.ghiChu=cu.ghiChu;
        this.chiPhiDuKien=cu.chiPhiDuKien;
        this.cacPhieuKham=cu.cacPhieuKham;
        this.cacDichVuDuKien=cu.cacDichVuDuKien;
        this.phamViDieuTri=cu.phamViDieuTri;
        this.soBuoiDuKien=cu.soBuoiDuKien;
        this.soTienDeXuat=cu.soTienDeXuat;
        this.baoGia=cu.baoGia;
        this.choXacNhanPhatSinh=cu.choXacNhanPhatSinh;
        this.cacBuoi=cu.cacBuoi;
    }
    public String getMaDot() {
        return maDot;
    }
    public void setMaDot(String value) {
        maDot=value;
    }
    public KeHoachDieuTri getKeHoach() { return keHoach; }
    public void setKeHoach(KeHoachDieuTri keHoach) { this.keHoach = keHoach; }
    public String getMaKHDT() { return ThamChieu.ma(keHoach, KeHoachDieuTri::getMaKHDT); }
    public void setMaKHDT(String ma) { keHoach = ThamChieu.tuMa(ma, KeHoachDieuTri::new, KeHoachDieuTri::setMaKHDT); }
    public int getThuTu() {
        return thuTu;
    }
    public void setThuTu(int value) {
        thuTu=value;
    }
    public String getTen() {
        return ten;
    }
    public void setTen(String value) {
        ten=value;
    }
    public String getNoiDung() {
        return noiDung;
    }
    public void setNoiDung(String value) {
        noiDung=value;
    }
    public DichVu getDichVuChinh() { return dichVuChinh; }
    public void setDichVuChinh(DichVu dichVu) { dichVuChinh = dichVu; }
    public String getMaDV() { return ThamChieu.ma(dichVuChinh, DichVu::getMaDV); }
    public void setMaDV(String ma) { dichVuChinh = ThamChieu.dichVu(ma); }
    public int getThoiLuong() {
        return thoiLuong;
    }
    public void setThoiLuong(int value) {
        thoiLuong=value;
    }
    public LocalDate getTuNgay() {
        return tuNgay;
    }
    public void setTuNgay(LocalDate value) {
        tuNgay=value;
    }
    public LocalDate getDenNgay() {
        return denNgay;
    }
    public void setDenNgay(LocalDate value) {
        denNgay=value;
    }
    public TrangThaiDot getTrangThai() {
        return trangThai;
    }
    public void setTrangThai(TrangThaiDot value) {
        trangThai=value;
    }
    public PhieuKham getPhieuKhamThucHien() { return phieuKhamThucHien; }
    public void setPhieuKhamThucHien(PhieuKham phieu) { phieuKhamThucHien = phieu; }
    public String getMaPhieuKhamThucHien() { return ThamChieu.ma(phieuKhamThucHien, PhieuKham::getMaPhieuKham); }
    public void setMaPhieuKhamThucHien(String ma) {
        phieuKhamThucHien = ThamChieu.tuMa(ma, PhieuKham::new, PhieuKham::setMaPhieuKham);
    }
    public String getGhiChu() {
        return ghiChu;
    }
    public void setGhiChu(String value) {
        ghiChu=value;
    }
    public BigDecimal getChiPhiDuKien() {
        return chiPhiDuKien;
    }
    public void setChiPhiDuKien(BigDecimal value) {
        chiPhiDuKien=value;
    }
    public String getLichHenHienThi() {
        return lichHenHienThi;
    }
    public void setLichHenHienThi(String value) {
        lichHenHienThi=value;
    }
    public List<PhieuKham> getCacPhieuKham() { return cacPhieuKham; }
    public void setCacPhieuKham(List<PhieuKham> cacPhieu) { this.cacPhieuKham = List.copyOf(cacPhieu); }
    public List<String> getCacPhieu() { return cacPhieuKham.stream().map(PhieuKham::getMaPhieuKham).toList(); }
    public void setCacPhieu(List<String> cacMa) {
        setCacPhieuKham(cacMa.stream().map(ma -> ThamChieu.tuMa(ma, PhieuKham::new, PhieuKham::setMaPhieuKham)).toList());
    }
    public List<DichVu> getCacDichVuDuKien() {
        return cacDichVuDuKien.isEmpty() && dichVuChinh != null ? List.of(dichVuChinh) : cacDichVuDuKien;
    }
    public void setCacDichVuDuKien(List<DichVu> dichVu) {
        cacDichVuDuKien = List.copyOf(dichVu);
        dichVuChinh = dichVu.isEmpty() ? null : dichVu.getFirst();
    }
    public List<String> getDichVuDuKien() {
        return getCacDichVuDuKien().stream().map(DichVu::getMaDV).toList();
    }
    public void setDichVuDuKien(List<String> dichVu) {
        setCacDichVuDuKien(dichVu.stream().map(ThamChieu::dichVu).toList());
    }
    public String getPhamViDieuTri() { return phamViDieuTri; }
    public void setPhamViDieuTri(String v) { phamViDieuTri=v; }
    public int getSoBuoiDuKien() { return soBuoiDuKien; }
    public void setSoBuoiDuKien(int v) { soBuoiDuKien=v; }
    public BigDecimal getSoTienDeXuat() { return soTienDeXuat; }
    public void setSoTienDeXuat(BigDecimal v) { soTienDeXuat=v; }
    public List<DongBaoGiaDieuTri> getBaoGia() { return baoGia; }
    public void setBaoGia(List<DongBaoGiaDieuTri> v) { baoGia=List.copyOf(v); }
    public boolean isChoXacNhanPhatSinh() { return choXacNhanPhatSinh; }
    public void setChoXacNhanPhatSinh(boolean v) { choXacNhanPhatSinh=v; }
    public List<BuoiDieuTri> getCacBuoi(){return cacBuoi;}
    public void setCacBuoi(List<BuoiDieuTri> ds){cacBuoi=List.copyOf(ds);}
}
