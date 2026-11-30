package iuh.se.nhom19.entity;
import java.math.BigDecimal;
import iuh.se.nhom19.utils.ThoiGian;
public record SoDuKeHoach(String maKHDT,String ten,BigDecimal giaThoaThuan,BigDecimal daPhanBo,BigDecimal daThu) {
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
