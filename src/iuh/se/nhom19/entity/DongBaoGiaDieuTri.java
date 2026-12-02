package iuh.se.nhom19.entity;

import java.math.BigDecimal;
import java.util.Set;
import java.util.Map;

/** Đơn giá, đơn vị và phạm vi tại thời điểm báo giá. */
public record DongBaoGiaDieuTri(String maDV, String ten, String donVi, BigDecimal donGia, int soLuong,
                              DichVu.PhamVi phamVi, Set<Integer> rang, String ham,
                              Map<Integer,BigDecimal> giaRang, BigDecimal giaNgoaiLe, String lyDoNgoaiLe) {
    public DongBaoGiaDieuTri(String maDV,String ten,String donVi,BigDecimal donGia,int soLuong,
                             DichVu.PhamVi phamVi,Set<Integer> rang,String ham) {
        this(maDV,ten,donVi,donGia,soLuong,phamVi,rang,ham,Map.of(),null,null);
    }
    public DongBaoGiaDieuTri {
        rang=Set.copyOf(rang);
        giaRang=Map.copyOf(giaRang);
    }

    public boolean tinhTheoRang() { return "Răng".equalsIgnoreCase(donVi); }

    public BigDecimal thanhTien() {
        if(donGia==null)return null;
        return giaRang.isEmpty()?donGia.multiply(BigDecimal.valueOf(soLuong)):
                giaRang.values().stream().reduce(BigDecimal.ZERO,BigDecimal::add);
    }

    public String hienThiPhamVi() {
        return rang.isEmpty()?ham:"Răng "+String.join(", ",rang.stream().sorted().map(String::valueOf).toList());
    }
}
