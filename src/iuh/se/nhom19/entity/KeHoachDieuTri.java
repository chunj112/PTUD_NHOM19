package iuh.se.nhom19.entity;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.GoiDieuTri;
public class KeHoachDieuTri {
    private String maKHDT;
    private BenhNhan benhNhan;
    private NhanVien nhaSiLap;
    private PhieuKham phieuKhamKhoiTao;
    private String ten;
    private String mucTieu;
    private LocalDateTime ngayLap;
    private LocalDate batDau;
    private LocalDate ketThuc;
    private BigDecimal chiPhiDuKien;
    private BigDecimal giaThoaThuan;
    private TrangThaiKeHoach trangThai = TrangThaiKeHoach.NHAP;
    private String ghiChu;
    private GoiDieuTri goiDieuTri;
    private String phamViDieuTri, chanDoanLienQuan, ghiChuThoaThuan;
    private NhanVien nhanVienTuVan, nhanVienChotGia;
    private Boolean benhNhanDongY;
    private boolean tinhTheoDonVi;
    private boolean choDuyetNgoaiLe;
    private LocalDateTime lucTuVan, lucChotGia;
    private LocalDateTime capNhat;
    private List<DotDieuTri> cacDot = new ArrayList<>();
    public KeHoachDieuTri() {
    }
    public KeHoachDieuTri(KeHoachDieuTri cu) {
        this.maKHDT=cu.maKHDT;
        this.benhNhan=cu.benhNhan;
        this.nhaSiLap=cu.nhaSiLap;
        this.phieuKhamKhoiTao=cu.phieuKhamKhoiTao;
        this.ten=cu.ten;
        this.mucTieu=cu.mucTieu;
        this.ngayLap=cu.ngayLap;
        this.batDau=cu.batDau;
        this.ketThuc=cu.ketThuc;
        this.chiPhiDuKien=cu.chiPhiDuKien;
        this.giaThoaThuan=cu.giaThoaThuan;
        this.trangThai=cu.trangThai;
        this.ghiChu=cu.ghiChu;
        this.goiDieuTri=cu.goiDieuTri;
        this.phamViDieuTri=cu.phamViDieuTri;
        this.chanDoanLienQuan=cu.chanDoanLienQuan;
        this.benhNhanDongY=cu.benhNhanDongY;
        this.tinhTheoDonVi=cu.tinhTheoDonVi;
        this.choDuyetNgoaiLe=cu.choDuyetNgoaiLe;
        this.ghiChuThoaThuan=cu.ghiChuThoaThuan;
        this.nhanVienTuVan=cu.nhanVienTuVan;
        this.nhanVienChotGia=cu.nhanVienChotGia;
        this.lucTuVan=cu.lucTuVan;
        this.lucChotGia=cu.lucChotGia;
        this.capNhat=cu.capNhat;
        setCacDot(cu.cacDot.stream().map(DotDieuTri::new).collect(java.util.stream.Collectors.toCollection(ArrayList::new)));
    }
    public String getMaKHDT() {
        return maKHDT;
    }
    public BigDecimal getGiaThoaThuan(){return giaThoaThuan;}
    public void setGiaThoaThuan(BigDecimal gia){giaThoaThuan=gia;}
    public void setMaKHDT(String value) {
        maKHDT=value;
    }
    public BenhNhan getBenhNhan() { return benhNhan; }
    public void setBenhNhan(BenhNhan benhNhan) { this.benhNhan = benhNhan; }
    public String getMaBN() { return ThamChieu.ma(benhNhan, BenhNhan::getMaBN); }
    public void setMaBN(String ma) { benhNhan = ThamChieu.tuMa(ma, BenhNhan::new, BenhNhan::setMaBN); }
    public NhanVien getNhaSiLap() { return nhaSiLap; }
    public void setNhaSiLap(NhanVien nhaSiLap) { this.nhaSiLap = nhaSiLap; }
    public String getMaNhaSiLap() { return ThamChieu.ma(nhaSiLap, NhanVien::getMaNV); }
    public void setMaNhaSiLap(String ma) { nhaSiLap = ThamChieu.tuMa(ma, NhanVien::new, NhanVien::setMaNV); }
    public PhieuKham getPhieuKhamKhoiTao() { return phieuKhamKhoiTao; }
    public void setPhieuKhamKhoiTao(PhieuKham phieuKhamKhoiTao) { this.phieuKhamKhoiTao = phieuKhamKhoiTao; }
    public String getMaPhieuKhamKhoiTao() { return ThamChieu.ma(phieuKhamKhoiTao, PhieuKham::getMaPhieuKham); }
    public void setMaPhieuKhamKhoiTao(String ma) { phieuKhamKhoiTao = ThamChieu.tuMa(ma, PhieuKham::new, PhieuKham::setMaPhieuKham); }
    public String getTen() {
        return ten;
    }
    public void setTen(String value) {
        ten=value;
    }
    public String getMucTieu() {
        return mucTieu;
    }
    public void setMucTieu(String value) {
        mucTieu=value;
    }
    public LocalDateTime getNgayLap() {
        return ngayLap;
    }
    public void setNgayLap(LocalDateTime value) {
        ngayLap=value;
    }
    public LocalDate getBatDau() {
        return batDau;
    }
    public void setBatDau(LocalDate value) {
        batDau=value;
    }
    public LocalDate getKetThuc() {
        return ketThuc;
    }
    public void setKetThuc(LocalDate value) {
        ketThuc=value;
    }
    public BigDecimal getChiPhiDuKien() {
        return chiPhiDuKien;
    }
    public void setChiPhiDuKien(BigDecimal value) {
        chiPhiDuKien=value;
    }
    public TrangThaiKeHoach getTrangThai() {
        return trangThai;
    }
    public void setTrangThai(TrangThaiKeHoach value) {
        trangThai=value;
    }
    public String getGhiChu() {
        return ghiChu;
    }
    public void setGhiChu(String value) {
        ghiChu=value;
    }
    public LocalDateTime getCapNhat() {
        return capNhat;
    }
    public void setCapNhat(LocalDateTime value) {
        capNhat=value;
    }
    public List<DotDieuTri> getCacDot() {
        return cacDot;
    }
    public void setCacDot(List<DotDieuTri> value) {
        value.forEach(dot -> dot.setKeHoach(this));
        cacDot=value;
    }
    public GoiDieuTri getGoiDieuTri() { return goiDieuTri; }
    public void setGoiDieuTri(GoiDieuTri goi) { goiDieuTri = goi; }
    public String getMaGoiDieuTri() { return ThamChieu.ma(goiDieuTri, GoiDieuTri::maGoi); }
    public void setMaGoiDieuTri(String ma) { goiDieuTri = GoiDieuTri.theoMa(ma); }
    public String getPhamViDieuTri() { return phamViDieuTri; }
    public void setPhamViDieuTri(String v) { phamViDieuTri=v; }
    public String getChanDoanLienQuan() { return chanDoanLienQuan; }
    public void setChanDoanLienQuan(String v) { chanDoanLienQuan=v; }
    public Boolean getBenhNhanDongY() { return benhNhanDongY; }
    public boolean isTinhTheoDonVi() { return tinhTheoDonVi; }
    public void setTinhTheoDonVi(boolean value) { tinhTheoDonVi=value; }
    public boolean isChoDuyetNgoaiLe(){return choDuyetNgoaiLe;}
    public void setChoDuyetNgoaiLe(boolean value){choDuyetNgoaiLe=value;}
    public void setBenhNhanDongY(Boolean v) { benhNhanDongY=v; }
    public String getGhiChuThoaThuan() { return ghiChuThoaThuan; }
    public void setGhiChuThoaThuan(String v) { ghiChuThoaThuan=v; }
    public NhanVien getNhanVienTuVan() { return nhanVienTuVan; }
    public void setNhanVienTuVan(NhanVien nhanVienTuVan) { this.nhanVienTuVan = nhanVienTuVan; }
    public String getMaNVTuvan() { return ThamChieu.ma(nhanVienTuVan, NhanVien::getMaNV); }
    public void setMaNVTuvan(String ma) { nhanVienTuVan = ThamChieu.tuMa(ma, NhanVien::new, NhanVien::setMaNV); }
    public NhanVien getNhanVienChotGia() { return nhanVienChotGia; }
    public void setNhanVienChotGia(NhanVien nhanVienChotGia) { this.nhanVienChotGia = nhanVienChotGia; }
    public String getMaNVChotGia() { return ThamChieu.ma(nhanVienChotGia, NhanVien::getMaNV); }
    public void setMaNVChotGia(String ma) { nhanVienChotGia = ThamChieu.tuMa(ma, NhanVien::new, NhanVien::setMaNV); }
    public LocalDateTime getLucTuVan() { return lucTuVan; }
    public void setLucTuVan(LocalDateTime v) { lucTuVan=v; }
    public LocalDateTime getLucChotGia() { return lucChotGia; }
    public void setLucChotGia(LocalDateTime v) { lucChotGia=v; }
}
