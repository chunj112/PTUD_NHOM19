package iuh.se.nhom19.entity.record;
import java.math.BigDecimal;
import iuh.se.nhom19.utils.ThoiGian;
import iuh.se.nhom19.entity.KeHoachDieuTri;
import iuh.se.nhom19.entity.ThamChieu;
public record SoDuKeHoach(KeHoachDieuTri keHoach, String ten, BigDecimal giaThoaThuan, BigDecimal daPhanBo, BigDecimal daThu) {
    public SoDuKeHoach(String maKHDT, String ten, BigDecimal giaThoaThuan, BigDecimal daPhanBo, BigDecimal daThu) {
        this(ThamChieu.tuMa(maKHDT, KeHoachDieuTri::new, KeHoachDieuTri::setMaKHDT), ten, giaThoaThuan, daPhanBo, daThu);
    }

    public String maKHDT() { return ThamChieu.ma(keHoach, KeHoachDieuTri::getMaKHDT); }
    public BigDecimal conLai(){
        if(giaThoaThuan==null)return null;
        ThoiGian.kiemTraTien(giaThoaThuan);
        ThoiGian.kiemTraTien(daThu);
        if(daPhanBo==null||daPhanBo.signum()<0||daPhanBo.compareTo(giaThoaThuan)>0)throw new IllegalArgumentException("Phân bổ vượt giá thỏa thuận. Cần đối soát.");
        BigDecimal du=giaThoaThuan.subtract(daThu);
        if(du.signum()<0)throw new IllegalArgumentException("Số tiền đã thu vượt giá thỏa thuận. Cần đối soát.");
        return du;
    }
    @Override public String toString(){
        return ten+" · "+(giaThoaThuan==null?"Chưa chốt chi phí":"Giá gói "+ThoiGian.tien(giaThoaThuan)+" · Đã thu "+ThoiGian.tien(daThu)+" · Còn lại "+ThoiGian.tien(conLai()));
    }
}
