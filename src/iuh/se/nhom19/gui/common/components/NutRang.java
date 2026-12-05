package iuh.se.nhom19.gui.common.components;

import java.awt.*;
import java.awt.geom.Path2D;
import javax.swing.*;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;

/** Răng FDI vẽ bằng vector. Button model giữ thao tác bàn phím và trạng thái chọn. */
public final class NutRang extends JToggleButton {
    private final int fdi;
    private final Color mauMa;
    public NutRang(int fdi){
        this(fdi,GiaoDienChung.CHU);
    }
    public NutRang(int fdi,Color mauMa){
        super(Integer.toString(fdi));
        this.fdi=fdi;
        this.mauMa=mauMa;
        setOpaque(false);setBorderPainted(false);setContentAreaFilled(false);
        setPreferredSize(new Dimension(40,60));
        getAccessibleContext().setAccessibleName("Răng "+fdi);
    }
    @Override protected void paintComponent(Graphics graphics){
        var g=(Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        int chu=getFontMetrics(getFont()).getHeight();
        double scale=Math.max(.1,Math.min((getWidth()-4)/32.0,(getHeight()-chu-3)/39.0));
        boolean tren=fdi/10<=2;
        var shape=(Graphics2D)g.create();
        shape.translate(getWidth()/2.0-16*scale,tren?2:chu+2+38*scale);
        shape.scale(scale,tren?scale:-scale);
        int n=fdi%10;
        Path2D.Double rang=new Path2D.Double();
        rang.moveTo(5,25);
        if(n<=3){rang.curveTo(6,18,11,2,16,2);rang.curveTo(20,2,23,18,26,25);}
        else{rang.curveTo(4,14,6,2,9,2);rang.curveTo(13,2,13,15,16,15);
             rang.curveTo(20,15,21,1,25,2);rang.curveTo(29,6,27,19,28,25);}
        if(n<=2){rang.quadTo(29,36,25,36);rang.lineTo(7,36);rang.quadTo(3,36,5,25);}
        else if(n==3){rang.quadTo(23,32,16,38);rang.quadTo(7,33,5,25);}
        else if(n<=5){rang.quadTo(26,41,17,34);rang.quadTo(6,41,5,25);}
        else{rang.curveTo(33,40,22,39,17,36);rang.curveTo(7,41,0,37,5,25);}
        rang.closePath();
        boolean ghi=BoChonPhamViRang.DA_GHI.equals(getBackground());
        boolean traCuu=Boolean.TRUE.equals(getClientProperty("traCuuFDI"));
        Color nen=traCuu?(ghi?BoChonPhamViRang.TRA_CUU_DA_GHI:
                isSelected()?PhongCachLamSang.XANH_NHAT:BoChonPhamViRang.TRA_CUU_TRONG):
                isSelected()?Color.decode("#BCE2E8"):ghi?BoChonPhamViRang.DA_GHI:Color.decode("#E9EFF3");
        shape.setColor(nen);shape.fill(rang);
        shape.setColor(isSelected()?GiaoDienChung.CHU_DAO:ghi?
                (traCuu?BoChonPhamViRang.VIEN_DA_GHI:Color.decode("#B99135")):Color.decode("#9DADB9"));
        shape.setStroke(new BasicStroke(isSelected()?2.2f:1.3f));shape.draw(rang);
        if(n>=4){shape.drawLine(11,29,16,31);shape.drawLine(16,31,22,28);if(n>=6)shape.drawLine(16,31,17,35);}
        if(!traCuu&&ghi&&isSelected()){shape.setColor(Color.decode("#B99135"));shape.fillOval(11,23,7,7);}
        shape.dispose();g.setColor(isEnabled()?mauMa:Color.GRAY);
        g.drawString(getText(),(getWidth()-g.getFontMetrics().stringWidth(getText()))/2,tren?getHeight()-2:chu-2);
        if(hasFocus()){
            g.setColor(traCuu?PhongCachLamSang.PHU:GiaoDienChung.CHU_DAO);
            if(traCuu)g.setStroke(new BasicStroke(1,BasicStroke.CAP_BUTT,BasicStroke.JOIN_ROUND,1,new float[]{2,2},0));
            g.drawRoundRect(1,1,getWidth()-3,getHeight()-3,7,7);
        }
        g.dispose();
    }
}
