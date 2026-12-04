package iuh.se.nhom19.entity.record;

import java.math.BigDecimal;
import java.util.Set;
import java.util.Map;
import java.util.Objects;
import iuh.se.nhom19.entity.DichVu;
import iuh.se.nhom19.entity.ThamChieu;

/** Đơn giá, đơn vị và phạm vi tại thời điểm báo giá. */
public record DongBaoGiaDieuTri(DichVu dichVu, String ten, String donVi, BigDecimal donGia, int soLuong,
                              DichVu.PhamVi phamVi, Set<Integer> rang, String ham,
                              Map<Integer,BigDecimal> giaRang, BigDecimal giaNgoaiLe, String lyDoNgoaiLe) {
    public DongBaoGiaDieuTri(String maDV,String ten,String donVi,BigDecimal donGia,int soLuong,
                             DichVu.PhamVi phamVi,Set<Integer> rang,String ham) {
        this(maDV,ten,donVi,donGia,soLuong,phamVi,rang,ham,Map.of(),null,null);
    }

    public DongBaoGiaDieuTri(String maDV, String ten, String donVi, BigDecimal donGia, int soLuong,
            DichVu.PhamVi phamVi, Set<Integer> rang, String ham, Map<Integer, BigDecimal> giaRang,
            BigDecimal giaNgoaiLe, String lyDoNgoaiLe) {
        this(ThamChieu.dichVu(maDV), ten, donVi, donGia, soLuong, phamVi, rang, ham, giaRang, giaNgoaiLe, lyDoNgoaiLe);
    }

    public String maDV() { return ThamChieu.ma(dichVu, DichVu::getMaDV); }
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

    @Override public boolean equals(Object o) {
        return o instanceof DongBaoGiaDieuTri d && soLuong == d.soLuong && phamVi == d.phamVi
                && Objects.equals(maDV(), d.maDV()) && Objects.equals(ten, d.ten) && Objects.equals(donVi, d.donVi)
                && Objects.equals(donGia, d.donGia) && rang.equals(d.rang) && Objects.equals(ham, d.ham)
                && giaRang.equals(d.giaRang) && Objects.equals(giaNgoaiLe, d.giaNgoaiLe)
                && Objects.equals(lyDoNgoaiLe, d.lyDoNgoaiLe);
    }

    @Override public int hashCode() {
        return Objects.hash(maDV(), ten, donVi, donGia, soLuong, phamVi, rang, ham, giaRang, giaNgoaiLe, lyDoNgoaiLe);
    }
}
