package iuh.se.nhom19.gui.canhan.taikhoan;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import iuh.se.nhom19.bus.taikhoan.TaiKhoanCaNhanBUS;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

public final class DoiMatKhauDialog extends JDialog {
    private final JPanel noiDung=GiaoDienChung.doc();
    private final JPasswordField cu=new JPasswordField(), moi=new JPasswordField(), nhapLai=new JPasswordField();

    DoiMatKhauDialog(Window owner,TaiKhoanCaNhanBUS bus){
        super(owner,"Đổi mật khẩu",ModalityType.DOCUMENT_MODAL);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        noiDung.setOpaque(true);
        noiDung.setBackground(Color.WHITE);
        noiDung.setBorder(new EmptyBorder(18,20,14,20));
        var tieuDe=GiaoDienChung.chu("Đổi mật khẩu",22,true);
        tieuDe.setIcon(BieuTuongMenu.KHOA);
        GiaoDienChung.them(noiDung,tieuDe);
        GiaoDienChung.them(noiDung,oMatKhau("Mật khẩu hiện tại *",cu));
        GiaoDienChung.them(noiDung,oMatKhau("Mật khẩu mới *",moi));
        GiaoDienChung.them(noiDung,oMatKhau("Nhập lại mật khẩu mới *",nhapLai));
        var bao=GiaoDienChung.chu(" ",13,false);
        GiaoDienChung.them(noiDung,bao);
        var huy=PhongCachLichHen.nut("Hủy",false);
        var luu=PhongCachLichHen.nut("Đổi mật khẩu",true);
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        nut.setOpaque(false);
        nut.add(huy);nut.add(luu);
        nut.setAlignmentX(Component.LEFT_ALIGNMENT);
        noiDung.add(nut);
        huy.addActionListener(e->dong());
        luu.addActionListener(e->{
            if(Boolean.TRUE.equals(noiDung.getClientProperty("dangGhi")))return;
            char[] a=cu.getPassword(),b=moi.getPassword(),c=nhapLai.getPassword();
            TacVuGUI.chay(noiDung,bao,()->{
                try{bus.doiMatKhau(new String(a),new String(b),new String(c));return true;}
                finally{
                    Arrays.fill(a,'\0');Arrays.fill(b,'\0');Arrays.fill(c,'\0');
                }
            },x->{
                dong();
                JOptionPane.showMessageDialog(owner,"Đã đổi mật khẩu.","Tài khoản cá nhân",JOptionPane.INFORMATION_MESSAGE);
            });
        });
        addWindowListener(new WindowAdapter(){@Override public void windowClosing(WindowEvent e){dong();}});
        getRootPane().registerKeyboardAction(e->dong(),KeyStroke.getKeyStroke("ESCAPE"),JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().setDefaultButton(luu);
        var cuon=PhongCachLichHen.cuonDoc(noiDung);
        cuon.setOpaque(true);
        cuon.setBackground(Color.WHITE);
        cuon.getViewport().setOpaque(true);
        cuon.getViewport().setBackground(Color.WHITE);
        setContentPane(cuon);
        pack();
        PhongCachLichHen.canGiuaDialog(this,owner,450,getPreferredSize().height+6);
    }

    private JPanel oMatKhau(String ten,JPasswordField o){
        var p=PhongCachLichHen.oNhap(ten,o);
        p.remove(o);
        var hang=new JPanel(new BorderLayout(6,0));
        hang.setOpaque(false);
        hang.add(o);
        char kyTuAn=o.getEchoChar();
        o.putClientProperty("kyTuAn",kyTuAn);
        var xem=PhongCachLichHen.nut("",false);
        xem.setIcon(BieuTuongMenu.MAT);
        xem.setPreferredSize(new Dimension(40,40));
        xem.setToolTipText("Hiện "+ten.replace(" *","").toLowerCase(java.util.Locale.ROOT));
        xem.getAccessibleContext().setAccessibleName(xem.getToolTipText());
        xem.addActionListener(e->{
            boolean hien=o.echoCharIsSet();
            o.setEchoChar(hien?(char)0:kyTuAn);
            xem.setIcon(hien?BieuTuongMenu.AN_MAT:BieuTuongMenu.MAT);
            xem.setToolTipText((hien?"Ẩn ":"Hiện ")+ten.replace(" *","").toLowerCase(java.util.Locale.ROOT));
            xem.getAccessibleContext().setAccessibleName(xem.getToolTipText());
            o.requestFocusInWindow();
        });
        hang.add(xem,BorderLayout.EAST);
        p.add(hang);
        return p;
    }

    private void dong(){
        if(Boolean.TRUE.equals(noiDung.getClientProperty("dangGhi")))return;
        for(var o:new JPasswordField[]{cu,moi,nhapLai}){
            o.setText("");
            o.setEchoChar((Character)o.getClientProperty("kyTuAn"));
        }
        dispose();
    }

    public static void mo(Component cha,TaiKhoanCaNhanBUS bus){
        var dialog=new DoiMatKhauDialog(SwingUtilities.getWindowAncestor(cha),bus);
        dialog.setVisible(true);
    }
}
