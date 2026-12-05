package iuh.se.nhom19.gui.common.dialogs;

import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.JRootPane;
import javax.swing.RootPaneContainer;

/** Dùng glass pane của cửa sổ phía sau, kể cả khi Swing tự tạo modal. */
public final class LopPhuModal extends JComponent {
    private static final Color MAU_PHU = new Color(17, 30, 42, 96);
    private static final Map<JRootPane, LopPhuModal> DANG_PHU = new HashMap<>();
    private static boolean daCaiDat;

    private final Component lopCu;
    private final boolean lopCuDangHien;

    private LopPhuModal(JRootPane goc) {
        lopCu = goc.getGlassPane();
        lopCuDangHien = lopCu.isVisible();
        setBounds(lopCu.getBounds());
        goc.setGlassPane(this);
        setVisible(true);
        goc.repaint();
    }

    public static void caiDat() {
        if (daCaiDat || GraphicsEnvironment.isHeadless()) return;
        daCaiDat = true;
        Toolkit.getDefaultToolkit().addAWTEventListener(suKien -> {
            if (!(suKien.getSource() instanceof Dialog)) return;
            switch (suKien.getID()) {
                case ComponentEvent.COMPONENT_SHOWN, ComponentEvent.COMPONENT_HIDDEN,
                        WindowEvent.WINDOW_OPENED, WindowEvent.WINDOW_CLOSED -> capNhat();
                default -> { }
            }
        }, AWTEvent.COMPONENT_EVENT_MASK | AWTEvent.WINDOW_EVENT_MASK);
    }

    private static void capNhat() {
        Set<JRootPane> canPhu = new HashSet<>();
        for (Window cuaSo : Window.getWindows()) {
            if (!(cuaSo instanceof Dialog modal) || !modal.isModal() || !modal.isShowing()) continue;
            for (Window chu = modal.getOwner(); chu != null; chu = chu.getOwner()) {
                if (chu.isShowing() && chu instanceof RootPaneContainer swing) {
                    canPhu.add(swing.getRootPane());
                    break;
                }
            }
        }
        DANG_PHU.entrySet().removeIf(muc -> {
            if (canPhu.contains(muc.getKey())) return false;
            muc.getValue().khoiPhuc(muc.getKey());
            return true;
        });
        for (JRootPane goc : canPhu)
            DANG_PHU.computeIfAbsent(goc, LopPhuModal::new);
    }

    private void khoiPhuc(JRootPane goc) {
        if (goc.getGlassPane() != this) return;
        goc.setGlassPane(lopCu);
        lopCu.setVisible(lopCuDangHien);
        goc.repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(MAU_PHU);
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
