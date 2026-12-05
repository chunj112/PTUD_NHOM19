package iuh.se.nhom19.main;

import javax.swing.SwingUtilities;

import iuh.se.nhom19.gui.auth.CongCuTaiKhoanGUI;

public class TaoTaiKhoanQuanLy {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> CongCuTaiKhoanGUI.moTaoQuanLy());
    }
}
