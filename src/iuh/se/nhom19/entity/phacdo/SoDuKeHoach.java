package iuh.se.nhom19.entity.phacdo;
import java.math.BigDecimal;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;

public record SoDuKeHoach(String maKHDT,String ten,BigDecimal giaThoaThuan,BigDecimal daPhanBo,BigDecimal daThu,
                         boolean thuTheoHoaDonTong, TrangThaiHoaDon trangThaiHoaDon, String maHoaDon) {
    public SoDuKeHoach(String maKHDT,String ten,BigDecimal giaThoaThuan,BigDecimal daPhanBo,BigDecimal daThu,
                     boolean thuTheoHoaDonTong,TrangThaiHoaDon trangThaiHoaDon){
        this(maKHDT,ten,giaThoaThuan,daPhanBo,daThu,thuTheoHoaDonTong,trangThaiHoaDon,null);
    }
    public SoDuKeHoach(String maKHDT,String ten,BigDecimal giaThoaThuan,BigDecimal daPhanBo,BigDecimal daThu){
        this(maKHDT,ten,giaThoaThuan,daPhanBo,daThu,false,null);
    }

    public String trangThaiHoaDonTong(){
        if(trangThaiHoaDon!=null)return trangThaiHoaDon.toString();
        return giaThoaThuan==null?"Chưa xác nhận chi phí":"Chưa lập hóa đơn";
    }

    public int phanTramDaThu(){
        if(giaThoaThuan==null||giaThoaThuan.signum()==0)return 0;
        return daThu.multiply(BigDecimal.valueOf(100)).divideToIntegralValue(giaThoaThuan).intValue();
    }

    public String trangThaiThanhToan(BigDecimal duDieuKienThu){
        var con=conLai();
        if(con==null)return "Chưa xác nhận chi phí";
        if(con.signum()==0)return "Đã thanh toán toàn bộ";
        if(daThu.signum()>0)return "Đã thanh toán một phần";
        return duDieuKienThu.signum()>0?"Chờ thanh toán":"Chưa đủ điều kiện thu";
    }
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
