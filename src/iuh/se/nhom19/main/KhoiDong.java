package iuh.se.nhom19.main;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import iuh.se.nhom19.gui.auth.DangNhapGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.navigation.KhungChinhGUI;
import iuh.se.nhom19.utils.security.PhienDangNhap;

public class KhoiDong {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GiaoDienChung.caiDat();
            PhienDangNhap phien = new PhienDangNhap();
            JFrame cuaSo = new JFrame("DentaFlow");
            cuaSo.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            var manHinh=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            cuaSo.setMinimumSize(new Dimension(Math.min(980,manHinh.width),Math.min(620,manHinh.height)));
            cuaSo.setSize(Math.min(1366,manHinh.width),Math.min(768,manHinh.height));
            cuaSo.setContentPane(new DangNhapGUI(cuaSo, phien));
            cuaSo.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    if (cuaSo.getContentPane() instanceof KhungChinhGUI khung && !khung.coTheRoiTrang())
                        return;
                    phien.ketThuc();
                    cuaSo.dispose();
                }
            });
            cuaSo.setLocationRelativeTo(null);
            cuaSo.setVisible(true);
        });
    }
}
