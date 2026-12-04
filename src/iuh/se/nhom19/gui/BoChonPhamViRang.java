package iuh.se.nhom19.gui;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import iuh.se.nhom19.entity.record.TinhTrangRang;

final class BoChonPhamViRang extends JPanel {
    static final int[] TREN = {18,17,16,15,14,13,12,11,21,22,23,24,25,26,27,28};
    static final int[] DUOI = {48,47,46,45,44,43,42,41,31,32,33,34,35,36,37,38};
    static final Color DA_GHI = Color.decode("#FFF0BF");
    private final JTextField giaTri = new JTextField();
    private final Map<Integer,JToggleButton> cacNut=new LinkedHashMap<>();
    private final Set<Integer> daGhi;

    BoChonPhamViRang(Collection<TinhTrangRang> ghiNhan,Runnable khiDoi) {
        setLayout(new BorderLayout());
        setOpaque(false);
        var noi=GiaoDienChung.doc();
        daGhi=ghiNhan.stream().map(TinhTrangRang::soRangFDI).collect(Collectors.toSet());
        giaTri.setEditable(false);
        GiaoDienChung.them(noi,PhongCachLichHen.oNhap("Răng / phạm vi",giaTri));
        for(int[] hang:List.of(TREN,DUOI)){
            var luoi=new JPanel(new GridLayout(1,16,3,0));
            GiaoDienChung.them(noi,GiaoDienChung.chu(hang==TREN?"Hàm trên":"Hàm dưới",12,false));
            for(int n:hang){
                var nut=new JToggleButton(Integer.toString(n));
                nut.setMargin(new Insets(3,2,3,2));nut.setPreferredSize(new Dimension(28,30));
                nut.getAccessibleContext().setAccessibleName("Răng "+n);
                toMau(nut,daGhi.contains(n));cacNut.put(n,nut);luoi.add(nut);
                nut.addActionListener(e->{
                    toMau(nut,daGhi.contains(n));giaTri.setText(dinhDang(rang()));khiDoi.run();
                });
            }
            GiaoDienChung.them(noi,luoi);
        }
        GiaoDienChung.them(noi,GiaoDienChung.chu("Vàng · Răng đã ghi nhận",12,false));
        add(noi,BorderLayout.CENTER);
    }

    Set<Integer> rang(){
        var ds=new TreeSet<Integer>();
        cacNut.forEach((n,b)->{if(b.isSelected())ds.add(n);});
        return ds;
    }

    void setRang(Set<Integer> ds){
        cacNut.forEach((n,b)->{b.setSelected(ds.contains(n));toMau(b,daGhi.contains(n));});
        giaTri.setText(dinhDang(ds));
    }

    static String dinhDang(Collection<Integer> rang) {
        return rang.isEmpty()?"":"Răng "+rang.stream().sorted().map(String::valueOf).collect(Collectors.joining(", "));
    }

    static void toMau(JToggleButton nut, boolean daGhi) {
        nut.setBackground(daGhi?DA_GHI:Color.WHITE);
        nut.setForeground(daGhi?Color.decode("#71420A"):nut.isSelected()?Color.WHITE:GiaoDienChung.CHU);
        nut.putClientProperty("FlatLaf.style", daGhi
                ? "background:#FFF0BF; selectedBackground:#FFF0BF; selectedForeground:#71420A; foreground:#71420A"
                : "background:#FFFFFF; selectedBackground:#087E91; selectedForeground:#FFFFFF; foreground:#172B3A");
        nut.setBorder(BorderFactory.createLineBorder(nut.isSelected()?GiaoDienChung.CHU_DAO:GiaoDienChung.VIEN,
                nut.isSelected()?2:1,true));
    }
}
