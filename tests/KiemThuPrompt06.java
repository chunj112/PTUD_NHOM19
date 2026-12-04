import java.math.BigDecimal;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.record.KhoanThuKeHoach;
import iuh.se.nhom19.entity.record.SoDuKeHoach;
import iuh.se.nhom19.bus.TaiChinhKeHoachBUS;
public class KiemThuPrompt06 {
    static BigDecimal t(String s){return new BigDecimal(s);}
    static void chan(Runnable r){try{r.run();throw new AssertionError();}catch(IllegalArgumentException e){}}
    public static void main(String[]args){
        var du=new SoDuKeHoach("K","Gói",t("24000000"),t("24000000"),t("6000000").add(t("3000000")).add(t("3000000")));
        if(du.conLai().compareTo(t("12000000"))!=0)throw new AssertionError();System.out.println("PASS 24m package - 12m paid = 12m remaining");
        if(new SoDuKeHoach("K","Gói",null,t("0"),t("0")).conLai()!=null)throw new AssertionError();System.out.println("PASS unknown price distinct from zero");
        chan(()->TaiChinhKeHoachBUS.kiemTraPhanBo(t("24000000"),t("24000000"),t("1")));chan(()->TaiChinhKeHoachBUS.kiemTraPhanBo(t("24000000"),t("0"),t("0.5")));System.out.println("PASS over-allocation and fractional VND blocked");
        ChiTietPhieuKham ct=new ChiTietPhieuKham();ct.setDonGiaApDung(t("250000"));ct.setSoLuong(2);if(ct.tienNgoaiGoi().compareTo(t("500000"))!=0)throw new AssertionError();ct.setMaKHDTBaoGom("K");if(ct.tienNgoaiGoi().signum()!=0)throw new AssertionError();ct.setMaKHDTBaoGom(null);ct.setDaThucHien(false);if(ct.tienNgoaiGoi().signum()!=0)throw new AssertionError();System.out.println("PASS no charge for package/unconfirmed work");
        var h = new HoaDon();
        var khoan = new KhoanThuKeHoach("KT1", "KH1", "DOT1", 1, "Đợt 1", t("3000000"), null, null, null, null);
        h.themChiTiet(ChiTietHoaDon.tuKhoanThu("DH1", khoan));
        ct.setDaThucHien(true);
        ct.setDonGiaApDung(t("999999"));
        if (h.tinhTongTien().compareTo(t("3000000")) != 0) throw new AssertionError();
        System.out.println("PASS snapshot independent of catalog");
    }
}
