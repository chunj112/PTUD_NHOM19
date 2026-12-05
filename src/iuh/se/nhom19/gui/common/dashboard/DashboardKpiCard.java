package iuh.se.nhom19.gui.common.dashboard;

import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import iuh.se.nhom19.bus.baocao.DashboardBUS.*;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.utils.time.ThoiGian;

public final class DashboardKpiCard {
    private static final Color CAN_LUU_Y=Color.decode("#946200");
    private static final Color GIAM_DOANH_THU=Color.decode("#B91C1C");

    private DashboardKpiCard(){}

    public static JPanel tao(KPI k){
        String ten=switch(k.chiSo()){
            case DOANH_THU -> "Doanh thu hôm nay";
            case LUOT_KHAM -> "Lượt khám hôm nay";
            case LICH_HEN -> "Lịch hẹn hôm nay";
            case NHAN_SU -> "Nhân viên có lịch";
            case TIEP_NHAN -> "Đã tiếp nhận";
            case CHO_KHAM -> "Đang chờ khám";
            case CHO_HOA_DON -> "Chờ lập hóa đơn";
            case LICH_CUA_TOI -> "Lịch hẹn của tôi";
            case DANG_KHAM -> "Đang khám";
            case DA_KHAM -> "Đã khám hôm nay";
        };
        var icon=switch(k.chiSo()){
            case DOANH_THU -> BieuTuongMenu.THU_NGAN;
            case LUOT_KHAM,DANG_KHAM,DA_KHAM -> BieuTuongMenu.KHAM;
            case LICH_HEN,LICH_CUA_TOI -> BieuTuongMenu.LICH_HEN;
            case NHAN_SU -> BieuTuongMenu.NHAN_SU;
            case TIEP_NHAN -> BieuTuongMenu.TIEP_NHAN;
            case CHO_KHAM -> BieuTuongMenu.CA;
            case CHO_HOA_DON -> BieuTuongMenu.DICH_VU;
        };
        boolean tien=k.chiSo()==ChiSo.DOANH_THU;
        var delta=k.bienDong().chenhLech();
        String dong,chuthich;
        Icon muiTen=BieuTuongMenu.NGANG;
        Color mau=GiaoDienChung.PHU;
        if(delta==null){
            dong="Chưa có dữ liệu";
            chuthich=k.hienTai()==null?"Thiếu mốc hoàn tất":"so sánh với hôm qua";
        }else if(delta.signum()==0){
            dong="Không thay đổi";
            chuthich=k.moc()==Moc.CUNG_GIO?"So với cùng thời điểm hôm qua":"So với hôm qua";
        }else{
            boolean tang=delta.signum()>0;
            muiTen=tang?BieuTuongMenu.TANG:BieuTuongMenu.GIAM;
            mau=mauBienDong(k.chiSo(),tang);
            String deltaText=tien?ThoiGian.tien(delta.abs()):dinhDang(delta.abs());
            dong=(tang?"Tăng ":"Giảm ")+deltaText+(k.bienDong().phanTram()==null?"":" · "+dinhDang(k.bienDong().phanTram().abs())+"%");
            chuthich=k.moc()==Moc.CUNG_GIO?"So với cùng thời điểm hôm qua":"So với hôm qua";
        }
        String giaTri=k.hienTai()==null?"—":tien?ThoiGian.tien(k.hienTai()):dinhDang(k.hienTai());
        var card=tao(ten,icon,giaTri,dong,chuthich,muiTen,mau);
        return card;
    }

    public static JPanel phong(String giaTri,String ca,String chiTiet){
        return tao("Phòng được phân công",BieuTuongMenu.PHONG,giaTri,ca,chiTiet,null,GiaoDienChung.PHU);
    }

    private static JPanel tao(String ten,Icon icon,String giaTri,String dong,String chuthich,Icon muiTen,Color mau){
        var card=PhongCachLichHen.card();
        card.setName(ten);
        card.setLayout(new BorderLayout(0,6));
        card.setBorder(new EmptyBorder(12,12,12,12));
        var tieuDe=GiaoDienChung.chu(ten,13,true);
        var dau=new JPanel(new BorderLayout(6,0));
        dau.setOpaque(false);
        var hinh=new JLabel(icon);
        hinh.setForeground(GiaoDienChung.CHU_DAO);
        dau.add(tieuDe);
        dau.add(hinh,BorderLayout.EAST);
        card.add(dau,BorderLayout.NORTH);
        var than=GiaoDienChung.doc();
        var so=GiaoDienChung.chu(giaTri,25,true);
        so.setAlignmentX(Component.LEFT_ALIGNMENT);
        than.add(so);
        than.add(Box.createVerticalStrut(5));
        var bienDong=GiaoDienChung.chu(dong,12,true);
        bienDong.setForeground(mau);
        bienDong.setIcon(muiTen);
        bienDong.setAlignmentX(Component.LEFT_ALIGNMENT);
        than.add(bienDong);
        var goiY=GiaoDienChung.chu(chuthich.isBlank()?" ":chuthich,11,false);
        goiY.setForeground(GiaoDienChung.PHU);
        goiY.setAlignmentX(Component.LEFT_ALIGNMENT);
        than.add(goiY);
        card.add(than);
        var co=card.getPreferredSize();
        card.setPreferredSize(new Dimension(Math.max(184,co.width),Math.max(118,co.height)));
        return card;
    }

    private static Color mauBienDong(ChiSo chiSo,boolean tang){
        return switch(chiSo){
            case DOANH_THU -> tang?GiaoDienChung.XANH:GIAM_DOANH_THU;
            case LUOT_KHAM,DA_KHAM -> tang?GiaoDienChung.XANH:GiaoDienChung.PHU;
            case LICH_HEN,LICH_CUA_TOI,TIEP_NHAN -> tang?GiaoDienChung.CHU_DAO:GiaoDienChung.PHU;
            case CHO_KHAM,CHO_HOA_DON -> tang?CAN_LUU_Y:GiaoDienChung.XANH;
            case DANG_KHAM,NHAN_SU -> GiaoDienChung.PHU;
        };
    }

    private static String dinhDang(BigDecimal so){
        return NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(so);
    }
}
