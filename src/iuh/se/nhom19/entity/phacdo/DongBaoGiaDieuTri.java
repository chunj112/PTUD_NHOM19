package iuh.se.nhom19.entity.phacdo;

import java.math.BigDecimal;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.TreeMap;
import java.util.Objects;
import java.util.Collections;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;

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

    public boolean trungPhamVi(String ma,Set<Integer> cacRang,String phamViHam) {
        if(!maDV.equals(ma))return false;
        if(!rang.isEmpty()&&cacRang!=null&&!cacRang.isEmpty())return !Collections.disjoint(rang,cacRang);
        return ham==null||phamViHam==null||ham.equals(phamViHam)||"Hai hàm".equals(ham)||"Hai hàm".equals(phamViHam);
    }

    public DongBaoGiaDieuTri giuGiaDaGhi(List<ChiTietPhieuKham> nguon) {
        if(giaNgoaiLe!=null)return this;
        var gia=new TreeMap<>(giaRang);
        BigDecimal giaApDung=donGia;
        for(var d:nguon)if(d.getDichVu().getMaDV().equals(maDV)){
            if(rang.isEmpty()&&d.getRang().isEmpty()&&Objects.equals(ham,d.getPhamViHam()))giaApDung=d.getDonGiaApDung();
            if(tinhTheoRang())for(int n:rang)if(d.getRang().contains(n))gia.put(n,d.getDonGiaApDung());
        }
        if(tinhTheoRang()&&!gia.isEmpty()){
            if(giaRang.isEmpty()&&donGia!=null)for(int n:rang)gia.putIfAbsent(n,donGia);
            giaApDung=gia.size()==rang.size()?gia.firstEntry().getValue():null;
        }
        return new DongBaoGiaDieuTri(maDV,ten,donVi,giaApDung,soLuong,phamVi,rang,ham,gia,null,null);
    }

    public BigDecimal thanhTien() {
        if(donGia==null)return null;
        return giaRang.isEmpty()?donGia.multiply(BigDecimal.valueOf(soLuong)):
                giaRang.values().stream().reduce(BigDecimal.ZERO,BigDecimal::add);
    }

    public String hienThiPhamVi() {
        return rang.isEmpty()?ham:"Răng "+String.join(", ",rang.stream().sorted().map(String::valueOf).toList());
    }
}
