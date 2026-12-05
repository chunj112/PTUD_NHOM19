import javax.swing.*;
import java.awt.*;
import java.util.*;
import iuh.se.nhom19.gui.nhasi.hosobenhan.SoDoRangPanel;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.bus.hosobenhan.SoDoRangBUS;
public class KiemThuPrompt03 {
    static void nut(Component c,java.util.List<JToggleButton> b){if(c instanceof JToggleButton t)b.add(t);if(c instanceof Container p)for(var x:p.getComponents())nut(x,b);}
    public static void main(String[] args)throws Exception {
        int dem=0;for(int f=0;f<100;f++)if(TinhTrangRang.hopLe(f))dem++;
        if(dem!=32)throw new AssertionError();System.out.println("PASS 32 FDI");
        for(int f:new int[]{0,9,19,49,51,85})try{SoDoRangBUS.kiemTra(java.util.List.of(new TinhTrangRang(f,"","Sâu răng","Ghi nhận","")));throw new AssertionError();}catch(IllegalArgumentException expected){}
        System.out.println("PASS reject invalid FDI");
        SwingUtilities.invokeAndWait(()->{var p=new SoDoRangPanel(null,"P","P",false,java.util.List.of());var b=new ArrayList<JToggleButton>();nut(p,b);if(b.size()!=32)throw new AssertionError();b.get(0).doClick();b.get(1).doClick();if(!p.layRang().equals(Set.of(18,17)))throw new AssertionError();b.get(0).doClick();if(!p.layRang().equals(Set.of(17)))throw new AssertionError();System.out.println("PASS select multiple and deselect");});
    }
}
