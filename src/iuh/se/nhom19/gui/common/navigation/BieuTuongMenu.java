package iuh.se.nhom19.gui.common.navigation;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.Icon;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;

/** Hình học vector 24 đơn vị, dựng nét trực tiếp để dùng offline và theo DPI của Swing. */
public enum BieuTuongMenu implements Icon {
    DASHBOARD, NHAN_SU, CA, LICH_HEN, LICH, DICH_VU, THUOC, PHAC_DO, BAO_CAO,
    TIEP_NHAN, THU_NGAN, DANH_SACH, KHAM, TRO_GIUP, GIOI_THIEU, CA_NHAN, KHOA, THOAT,
    THU_GON, MO_RONG, TUY_CHON, VAI_TRO, QUAY_LAI,
    TIM_KIEM, LAM_MOI, THEM_LICH, MAT, AN_MAT,
    MUI_TEN_PHAI, TANG, GIAM, NGANG, PHONG;

    @Override public int getIconWidth(){return 19;}
    @Override public int getIconHeight(){return 19;}

    @Override public void paintIcon(Component c,Graphics g,int x,int y){
        var net=(Graphics2D)g.create();
        net.translate(x,y);net.scale(19.0/24,19.0/24);
        net.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        net.setStroke(new BasicStroke(1.75f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        net.setColor(c instanceof SidebarPanel.NutMenu b?b.mauBieuTuong():
                c instanceof javax.swing.JMenuItem m&&m.isArmed()?PhongCachLamSang.XANH:c.getForeground());
        switch(this){
            case DASHBOARD -> {hop(net,3,3,7,8);hop(net,14,3,7,5);hop(net,3,15,7,6);hop(net,14,12,7,9);}
            case NHAN_SU -> {nguoi(net,9);tron(net,17,7,2.4);noi(net,16,13,19,14,21,17,21,20);}
            case LICH,CA,LICH_HEN,THEM_LICH -> {
                hop(net,3,5,18,16);noi(net,7,3,7,7);noi(net,17,3,17,7);noi(net,3,10,21,10);
                if(this==CA){tron(net,12,15.5,3.5);noi(net,12,13,12,16,14,16);}
                else if(this==THEM_LICH){noi(net,8,15,16,15);noi(net,12,11,12,19);}
                else if(this==LICH_HEN)noi(net,8,15,11,18,16,13);
                else {noi(net,7,14,9,14);noi(net,12,14,14,14);noi(net,7,17,9,17);noi(net,12,17,14,17);}
            }
            case DICH_VU -> {hop(net,5,5,14,16);hop(net,9,3,6,4);noi(net,8,11,16,11);noi(net,8,15,16,15);noi(net,8,18,13,18);}
            case THUOC -> {
                var c2=(Graphics2D)net.create();c2.rotate(-Math.PI/4,12,12);
                c2.draw(new RoundRectangle2D.Double(3,8,18,8,8,8));noi(c2,12,8,12,16);c2.dispose();
            }
            case PHAC_DO -> {hop(net,4,3,16,18);noi(net,8,8,10,10,13,7);noi(net,8,15,10,17,13,14);noi(net,15,9,17,9);noi(net,15,16,17,16);}
            case BAO_CAO -> {noi(net,4,20,4,4);noi(net,4,20,21,20);noi(net,8,16,12,11,16,13,21,6);}
            case TIEP_NHAN -> {nguoi(net,9);noi(net,18,8,18,16);noi(net,14,12,22,12);}
            case THU_NGAN -> {hop(net,3,6,18,14);noi(net,3,7,5,4,17,4,18,6);hop(net,15,10,6,6);noi(net,17,13,18,13);}
            case DANH_SACH -> {for(int i=6;i<=18;i+=6){noi(net,4,i,6,i);noi(net,10,i,21,i);}}
            case KHAM -> {
                net.draw(new Arc2D.Double(4,3,10,12,180,180,Arc2D.OPEN));noi(net,4,9,4,5);noi(net,14,9,14,5);
                noi(net,9,15,9,17,11,20,16,20,19,18,19,15);tron(net,19,12.5,2.3);
            }
            case TRO_GIUP,GIOI_THIEU -> {
                tron(net,12,12,9);
                if(this==GIOI_THIEU){noi(net,12,11,12,17);noi(net,12,7,12.05,7);}
                else {net.draw(new Arc2D.Double(9,6.5,6,5.5,-40,210,Arc2D.OPEN));noi(net,14.3,11,12,13,12,14);noi(net,12,17,12.05,17);}
            }
            case CA_NHAN -> nguoi(net,12);
            case KHOA -> {hop(net,5,10,14,11);net.draw(new Arc2D.Double(8,3,8,12,0,180,Arc2D.OPEN));noi(net,12,14,12,17);}
            case THOAT -> {noi(net,11,4,4,4,4,20,11,20);noi(net,9,12,21,12);noi(net,17,8,21,12,17,16);}
            case THU_GON,MO_RONG -> {hop(net,3,4,18,16);noi(net,9,4,9,20);if(this==THU_GON)noi(net,16,9,13,12,16,15);else noi(net,13,9,16,12,13,15);}
            case TUY_CHON -> {noi(net,8,9,12,5,16,9);noi(net,8,15,12,19,16,15);}
            case TIM_KIEM -> {tron(net,10,10,5.7);noi(net,14.5,14.5,20,20);}
            case LAM_MOI -> {net.draw(new Arc2D.Double(4,4,16,16,48,300,Arc2D.OPEN));noi(net,19,4,19,8,15,8);}
            case MAT,AN_MAT -> {
                net.draw(new QuadCurve2D.Double(2,12,12,-1,22,12));
                net.draw(new QuadCurve2D.Double(2,12,12,25,22,12));
                tron(net,12,12,3);
                if(this==AN_MAT)noi(net,4,4,20,20);
            }
            case MUI_TEN_PHAI -> {noi(net,4,12,20,12);noi(net,14,6,20,12,14,18);}
            case TANG -> {noi(net,4,17,10,11,14,15,20,7);noi(net,15,7,20,7,20,12);}
            case GIAM -> {noi(net,4,7,10,13,14,9,20,17);noi(net,15,17,20,17,20,12);}
            case NGANG -> noi(net,5,12,19,12);
            case PHONG -> {noi(net,3,21,21,21);noi(net,6,21,6,4,18,4,18,21);noi(net,14,12,15,12);}
            case QUAY_LAI -> noi(net,15,5,8,12,15,19);
            case VAI_TRO -> {noi(net,4,6,12,3,20,6,20,13,17,18,12,21,7,18,4,13,4,6);noi(net,8,12,11,15,16,10);}
        }
        net.dispose();
    }

    private static void nguoi(Graphics2D g,int tam){
        tron(g,tam,7,3);
        g.draw(new Arc2D.Double(tam-6,13,12,10,0,180,Arc2D.OPEN));
        noi(g,tam-6,18,tam-6,20,tam+6,20,tam+6,18);
    }
    private static void hop(Graphics2D g,int x,int y,int w,int h){g.draw(new RoundRectangle2D.Double(x,y,w,h,3,3));}
    private static void tron(Graphics2D g,double x,double y,double banKinh){g.draw(new Ellipse2D.Double(x-banKinh,y-banKinh,2*banKinh,2*banKinh));}
    private static void noi(Graphics2D g,double... diem){
        var p=new Path2D.Double();
        p.moveTo(diem[0],diem[1]);
        for(int i=2;i<diem.length;i+=2)p.lineTo(diem[i],diem[i+1]);
        g.draw(p);
    }
}
