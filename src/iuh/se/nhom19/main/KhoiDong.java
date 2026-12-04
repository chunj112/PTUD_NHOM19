package iuh.se.nhom19.main;

import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import iuh.se.nhom19.gui.DangNhapGUI;
import iuh.se.nhom19.gui.GiaoDienChung;
import iuh.se.nhom19.gui.KhungChinhGUI;
import iuh.se.nhom19.utils.PhienDangNhap;

public class KhoiDong {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GiaoDienChung.caiDat();
            PhienDangNhap phien = new PhienDangNhap();
            JFrame cuaSo = new JFrame("DentaFlow");
            cuaSo.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            cuaSo.setMinimumSize(new Dimension(1100, 740));
            cuaSo.setSize(1366, 768);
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
