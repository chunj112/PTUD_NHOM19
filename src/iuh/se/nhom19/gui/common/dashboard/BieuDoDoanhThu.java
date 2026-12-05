package iuh.se.nhom19.gui.common.dashboard;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.bus.baocao.DashboardBUS.CotDoanhThu;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.utils.time.ThoiGian;

public final class BieuDoDoanhThu extends JPanel {
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter DU_NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final List<CotDoanhThu> data;
    private final BigDecimal lonNhat;

    public BieuDoDoanhThu(List<CotDoanhThu> data){
        this.data=List.copyOf(data);
        lonNhat=data.stream().map(CotDoanhThu::soTien).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        setOpaque(false);
        setPreferredSize(new Dimension(0,202));
        setToolTipText("Doanh thu");
        getAccessibleContext().setAccessibleName("Biểu đồ doanh thu bảy ngày");
        getAccessibleContext().setAccessibleDescription(String.join(", ",data.stream()
                .map(d->d.ngay().format(DU_NGAY)+": "+ThoiGian.tien(d.soTien())).toList()));
    }

    @Override public String getToolTipText(MouseEvent e){
        int le=leTrai(getFontMetrics(getFont().deriveFont(12f)));
        if(data.isEmpty()||e.getX()<le||e.getX()>=getWidth()-10)return null;
        int i=(e.getX()-le)*data.size()/Math.max(1,getWidth()-le-10);
        if(i>=data.size())return null;
        var d=data.get(i);
        return d.ngay().format(DU_NGAY)+" · "+ThoiGian.tien(d.soTien())
                +(i==data.size()-1?" · Hôm nay, tính đến lúc làm mới":"");
    }

    @Override protected void paintComponent(Graphics g){
        super.paintComponent(g);
        if(data.isEmpty())return;
        var h=(Graphics2D)g.create();
        h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        h.setFont(getFont().deriveFont(12f));
        var m=h.getFontMetrics();
        int trai=leTrai(m), phai=getWidth()-10, tren=12, day=getHeight()-26;
        if(phai<=trai||day<=tren){h.dispose();return;}
        BigDecimal tran=lonNhat.signum()>0?lonNhat:BigDecimal.ONE;
        int soMoc=lonNhat.signum()>0?4:1;
        for(int i=0;i<soMoc;i++){
            int y=day-(day-tren)*i/3;
            var tien=lonNhat.multiply(BigDecimal.valueOf(i)).divide(BigDecimal.valueOf(3),0,RoundingMode.HALF_UP);
            String chu=moc(tien);
            h.setColor(GiaoDienChung.VIEN);
            h.drawLine(trai,y,phai,y);
            h.setColor(GiaoDienChung.PHU);
            h.drawString(chu,trai-7-m.stringWidth(chu),y+4);
        }
        int rong=(phai-trai)/data.size();
        for(int i=0;i<data.size();i++){
            var d=data.get(i);
            int giua=trai+(2*i+1)*(phai-trai)/(2*data.size());
            int cao=d.soTien().max(BigDecimal.ZERO).multiply(BigDecimal.valueOf(day-tren))
                    .divide(tran,0,RoundingMode.HALF_UP).intValue();
            boolean homNay=i==data.size()-1;
            int be=Math.min(40,Math.max(4,rong*3/5));
            h.setColor(homNay?GiaoDienChung.CHU_DAO:Color.decode("#B8DFE3"));
            h.fillRoundRect(giua-be/2,day-Math.max(1,cao),be,Math.max(1,cao),5,5);
            String ngay=d.ngay().format(NGAY);
            h.setColor(homNay?GiaoDienChung.CHU_DAO:GiaoDienChung.PHU);
            h.drawString(ngay,giua-m.stringWidth(ngay)/2,day+18);
        }
        h.dispose();
    }

    private int leTrai(FontMetrics m){
        int rong=44;
        for(int i=0;i<=3;i++){
            var tien=lonNhat.multiply(BigDecimal.valueOf(i)).divide(BigDecimal.valueOf(3),0,RoundingMode.HALF_UP);
            rong=Math.max(rong,m.stringWidth(moc(tien))+10);
        }
        return rong;
    }

    private static String moc(BigDecimal so){
        if(so.compareTo(BigDecimal.valueOf(1_000_000_000L))>=0)
            return so.movePointLeft(9).setScale(1,RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()+" tỷ";
        if(so.compareTo(BigDecimal.valueOf(1_000_000))>=0)
            return so.movePointLeft(6).setScale(1,RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()+" tr";
        if(so.compareTo(BigDecimal.valueOf(1_000))>=0)
            return so.movePointLeft(3).setScale(1,RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()+" nghìn";
        return so.toPlainString()+" đ";
    }
}
