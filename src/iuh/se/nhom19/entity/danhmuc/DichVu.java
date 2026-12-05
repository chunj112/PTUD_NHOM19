package iuh.se.nhom19.entity.danhmuc;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import iuh.se.nhom19.entity.enums.NhomRang;

public class DichVu {
    public enum PhamVi {
        KHONG("Không yêu cầu"), RANG("Chọn răng FDI"), HAM("Chọn phạm vi hàm"),
        HAM_TUY_CHON("Phạm vi hàm tùy chọn"), HAM_TREN("Hàm trên"), HAM_DUOI("Hàm dưới"), TOAN_HAM("Cả hai hàm");
        private final String ten;
        PhamVi(String ten) { this.ten = ten; }
        public String hamCoDinh() {
            return switch (this) {
                case HAM_TREN, HAM_DUOI -> ten;
                case TOAN_HAM -> "Hai hàm";
                default -> null;
            };
        }
        @Override public String toString() { return ten; }
    }
    public enum Nhom {
        KHAC("Dịch vụ khác"), CHINH_NHA("Chỉnh nha");
        private final String ten;
        Nhom(String ten) { this.ten = ten; }
        @Override public String toString() { return ten; }
    }
    private String maDV;
    private Nhom nhom = Nhom.KHAC;
    private String tenDV;
    private String donViTinh;
    private BigDecimal donGia;
    private int thoiGianThucHien;
    private String moTa;
    private boolean dangApDung;
    private PhamVi phamVi = PhamVi.KHONG;
    private boolean giaTheoNhomRang;
    private boolean theoDoiTrongPhacDo;
    private boolean motLanCoDinh;
    private Map<NhomRang,BigDecimal> giaNhom=Map.of();

    public DichVu() {
    }

    public DichVu(String maDV, String tenDV, String donViTinh, BigDecimal donGia, int thoiGianThucHien,
			String moTa, boolean dangApDung) {
		this.maDV = maDV;
		this.tenDV = tenDV;
		this.donViTinh = donViTinh;
		this.donGia = donGia;
		this.thoiGianThucHien = thoiGianThucHien;
		this.moTa = moTa;
		this.dangApDung = dangApDung;
	}
    
    public String getMaDV() {
        return maDV;
    }

    public void setMaDV(String maDV) {
        this.maDV = maDV;
    }

    public String getTenDV() {
        return tenDV;
    }

    public void setTenDV(String tenDV) {
        this.tenDV = tenDV;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public int getThoiGianThucHien() {
        return thoiGianThucHien;
    }

    public void setThoiGianThucHien(int thoiGianThucHien) {
        this.thoiGianThucHien = thoiGianThucHien;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public boolean isDangApDung() {
        return dangApDung;
    }

    public void setDangApDung(boolean dangApDung) {
        this.dangApDung = dangApDung;
    }
    public Nhom getNhom() { return nhom; }
    public void setNhom(Nhom nhom) { this.nhom = java.util.Objects.requireNonNull(nhom); }
    public boolean laChinhNha() { return nhom == Nhom.CHINH_NHA; }
    public PhamVi getPhamVi() { return phamVi; }
    public void setPhamVi(PhamVi phamVi) { this.phamVi = java.util.Objects.requireNonNull(phamVi); }
    public boolean tinhTheoRang() { return "Răng".equalsIgnoreCase(donViTinh); }
    public boolean isMotLanCoDinh() { return motLanCoDinh; }
    public void setMotLanCoDinh(boolean v) { motLanCoDinh=v; }
    public boolean isGiaTheoNhomRang(){return giaTheoNhomRang;}
    public void setGiaTheoNhomRang(boolean v){giaTheoNhomRang=v;}
    public boolean isTheoDoiTrongPhacDo(){return theoDoiTrongPhacDo;}
    public void setTheoDoiTrongPhacDo(boolean v){theoDoiTrongPhacDo=v;}
    public Map<NhomRang,BigDecimal> getGiaNhom(){return giaNhom;}
    public void setGiaNhom(Map<NhomRang,BigDecimal> v){giaNhom=Map.copyOf(v);}

    public Map<Integer,BigDecimal> giaTheoRang(Set<Integer> rang){
        if(!giaTheoNhomRang)return Map.of();
        var gia=new TreeMap<Integer,BigDecimal>();
        for(int n:rang){
            var nhom=NhomRang.theoFDI(n);
            var tien=giaNhom.get(nhom);
            if(tien==null)throw new IllegalArgumentException(nhom+" · Răng "+n+": Chưa có giá cấu hình.");
            gia.put(n,tien);
        }
        return gia;
    }

    @Override
    public String toString() {
        return tenDV;
    }

    public Map<Integer,BigDecimal> giaRangDaCauHinh(Set<Integer> rang){
        if(!giaTheoNhomRang)return Map.of();
        var gia=new TreeMap<Integer,BigDecimal>();
        for(int n:rang){
            var tien=giaNhom.get(NhomRang.theoFDI(n));
            if(tien!=null)gia.put(n,tien);
        }
        return gia;
    }
}
