package iuh.se.nhom19.gui.common.components;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

public final class BoChonPhamViRang extends JPanel {
    private static final int[] TREN = {18,17,16,15,14,13,12,11,21,22,23,24,25,26,27,28};
    private static final int[] DUOI = {48,47,46,45,44,43,42,41,31,32,33,34,35,36,37,38};

    public static int[] rangHamTren() { return TREN.clone(); }
    public static int[] rangHamDuoi() { return DUOI.clone(); }
    public static final Color DA_GHI = Color.decode("#FDE6A5");
    static final Color TRA_CUU_DA_GHI=Color.decode("#FDE9B0"), TRA_CUU_TRONG=Color.decode("#E8EEF3");
    static final Color VIEN_DA_GHI=Color.decode("#B88A31");
    private final JTextField giaTri = new JTextField();
    private final Map<Integer,JToggleButton> cacNut=new LinkedHashMap<>();
    private final Set<Integer> daGhi;
    private final ButtonGroup nhomTraCuu;

    public BoChonPhamViRang(Collection<TinhTrangRang> ghiNhan,Runnable khiDoi) {
        this(ghiNhan,khiDoi,false);
    }

    public BoChonPhamViRang(Collection<TinhTrangRang> ghiNhan,Runnable khiDoi,boolean traCuu) {
        setLayout(new BorderLayout());
        setOpaque(false);
        var noi=GiaoDienChung.doc();
        daGhi=ghiNhan.stream().map(TinhTrangRang::soRangFDI).collect(Collectors.toSet());
        giaTri.setEditable(false);
        nhomTraCuu=traCuu?new ButtonGroup():null;
        if(!traCuu)GiaoDienChung.them(noi,PhongCachLichHen.oNhap("Răng / phạm vi",giaTri));
        else{
            var huong=new JPanel(new BorderLayout(4,0));huong.setOpaque(false);
            huong.add(GiaoDienChung.chu("Phải bệnh nhân",12,false),BorderLayout.WEST);
            var tren=GiaoDienChung.chu("HÀM TRÊN",12,true);tren.setHorizontalAlignment(SwingConstants.CENTER);huong.add(tren);
            huong.add(GiaoDienChung.chu("Trái bệnh nhân",12,false),BorderLayout.EAST);
            PhongCachLamSang.themSat(noi,huong);noi.add(Box.createVerticalStrut(3));
        }
        for(int[] hang:List.of(TREN,DUOI)){
            var luoi=new JPanel(new GridLayout(1,traCuu?2:16,3,0));
            luoi.setOpaque(false);
            var cungTrai=new JPanel(new GridLayout(1,8,2,0));
            var cungPhai=new JPanel(new GridLayout(1,8,2,0));
            cungTrai.setOpaque(false);cungPhai.setOpaque(false);
            if(traCuu){
                cungPhai.setBorder(BorderFactory.createMatteBorder(0,1,0,0,GiaoDienChung.VIEN));
                luoi.add(cungTrai);luoi.add(cungPhai);
            }
            if(!traCuu)GiaoDienChung.them(noi,GiaoDienChung.chu(hang==TREN?"Hàm trên":"Hàm dưới",12,false));
            for(int n:hang){
                var nut=new NutRang(n);
                nut.setMargin(new Insets(3,2,3,2));nut.setPreferredSize(new Dimension(32,56));
                nut.getAccessibleContext().setAccessibleName("Răng "+n);
                toMau(nut,daGhi.contains(n));cacNut.put(n,nut);
                if(traCuu){
                    nut.putClientProperty("traCuuFDI",Boolean.TRUE);
                    nhomTraCuu.add(nut);
                    (n/10==1||n/10==4?cungTrai:cungPhai).add(nut);
                }else luoi.add(nut);
                nut.addActionListener(e->{
                    if(traCuu)toMauCacRang();else toMau(nut,daGhi.contains(n));
                    giaTri.setText(dinhDang(rang()));khiDoi.run();
                });
            }
            if(traCuu){
                luoi.setPreferredSize(new Dimension(0,46));
                luoi.setMaximumSize(new Dimension(Integer.MAX_VALUE,46));
                PhongCachLamSang.themSat(noi,luoi);
            }else GiaoDienChung.them(noi,luoi);
        }
        if(traCuu){
            var duoi=GiaoDienChung.chu("HÀM DƯỚI",12,true);
            duoi.setAlignmentX(Component.CENTER_ALIGNMENT);
            var dongDuoi=new JPanel(new FlowLayout(FlowLayout.CENTER,0,0));dongDuoi.setOpaque(false);dongDuoi.add(duoi);
            PhongCachLamSang.themSat(noi,dongDuoi);
            var chuGiai=new JPanel(new FlowLayout(FlowLayout.CENTER,10,2));chuGiai.setOpaque(false);
            chuGiai.add(mauChuGiai("Chưa ghi nhận",TRA_CUU_TRONG,PhongCachLamSang.VIEN));
            chuGiai.add(mauChuGiai("Có ghi nhận",TRA_CUU_DA_GHI,VIEN_DA_GHI));
            chuGiai.add(mauChuGiai("Đang chọn",PhongCachLamSang.XANH_NHAT,PhongCachLamSang.XANH));
            PhongCachLamSang.themSat(noi,chuGiai);
        }else GiaoDienChung.them(noi,GiaoDienChung.chu("Vàng · Răng đã ghi nhận",12,false));
        add(noi,BorderLayout.CENTER);
    }

    private static JLabel mauChuGiai(String text,Color nen,Color vien){
        var l=GiaoDienChung.chu(text,11,false);
        l.setIcon(new Icon(){
            public int getIconHeight(){return 11;}
            public int getIconWidth(){return 11;}
            public void paintIcon(Component c,Graphics g,int x,int y){
                g.setColor(nen);g.fillRoundRect(x,y,11,11,4,4);
                g.setColor(vien);g.drawRoundRect(x,y,10,10,4,4);
            }
        });
        return l;
    }

    public Set<Integer> rang(){
        var ds=new TreeSet<Integer>();
        cacNut.forEach((n,b)->{if(b.isSelected())ds.add(n);});
        return ds;
    }

    public void setRang(Set<Integer> ds){
        if(nhomTraCuu!=null)nhomTraCuu.clearSelection();
        cacNut.forEach((n,b)->{b.setSelected(ds.contains(n));toMau(b,daGhi.contains(n));});
        giaTri.setText(dinhDang(ds));
    }

    public void capNhatRangDaGhi(Collection<Integer> ds){
        daGhi.clear();daGhi.addAll(ds);
        toMauCacRang();
    }

    private void toMauCacRang(){
        cacNut.forEach((n,b)->{
            toMau(b,daGhi.contains(n));
            b.setToolTipText("Răng "+n+" · "+(daGhi.contains(n)?"Có ghi nhận":"Chưa có ghi nhận"));
        });
    }

    public static String dinhDang(Collection<Integer> rang) {
        return rang.isEmpty()?"":"Răng "+rang.stream().sorted().map(String::valueOf).collect(Collectors.joining(", "));
    }

    public static void toMau(JToggleButton nut, boolean daGhi) {
        nut.setBackground(daGhi?DA_GHI:Color.WHITE);
        nut.setForeground(daGhi?Color.decode("#71420A"):nut.isSelected()?Color.WHITE:GiaoDienChung.CHU);
        nut.putClientProperty("FlatLaf.style", daGhi
                ? "background:#FDE6A5; selectedBackground:#FDE6A5; selectedForeground:#71420A; foreground:#71420A"
                : "background:#FFFFFF; selectedBackground:#087E91; selectedForeground:#FFFFFF; foreground:#172B3A");
        nut.setBorder(BorderFactory.createLineBorder(nut.isSelected()?GiaoDienChung.CHU_DAO:GiaoDienChung.VIEN,
                nut.isSelected()?2:1,true));
    }
}
