package iuh.se.nhom19.gui;

import java.awt.Cursor;
import java.awt.Insets;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

import static iuh.se.nhom19.gui.GiaoDienChung.kichThuoc;

/** Giữ lại bộ lọc của danh sách trong lúc bật chế độ xem tất cả. */
final class NutHienTatCa extends JToggleButton {
    private final JTextField tim;
    private final JComboBox<String> loc;
    private final String tatCa;
    private String tuKhoaTruoc;
    private int locTruoc;
    private boolean dangCapNhat;

    NutHienTatCa(JTextField tim, Runnable capNhat) {
        this(tim, null, null, capNhat);
    }

    NutHienTatCa(JTextField tim, JComboBox<String> loc, String tatCa, Runnable capNhat) {
        super("Hiển thị tất cả");
        this.tim = tim;
        this.loc = loc;
        this.tatCa = tatCa;
        setFont(GiaoDienChung.chu("", 12, true).getFont());
        setMargin(new Insets(kichThuoc(7), kichThuoc(12), kichThuoc(7), kichThuoc(12)));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        putClientProperty("FlatLaf.style", "arc:10; borderWidth:" + GiaoDienChung.doDayVien()
                + "; background:#FFFFFF; borderColor:#DCE4EF; selectedBackground:#087E91; selectedForeground:#FFFFFF");
        PhongCachLichHen.caoNut(this);
        addActionListener(e -> {
            doiCheDo();
            capNhat.run();
        });
    }

    private void doiCheDo() {
        dangCapNhat = true;
        try {
            if (isSelected()) {
                tuKhoaTruoc = tim.getText();
                if (loc != null) {
                    locTruoc = loc.getSelectedIndex();
                    loc.setSelectedItem(tatCa);
                }
                tim.setText("");
            } else {
                if (loc != null) {
                    // Nếu danh sách vốn đã hiện tất cả, tắt nút sẽ đưa bộ lọc về mặc định.
                    boolean daHienTatCa = tuKhoaTruoc.isBlank() && locTruoc >= 0
                            && tatCa.equals(loc.getItemAt(locTruoc));
                    loc.setSelectedIndex(daHienTatCa ? 0 : locTruoc);
                }
                tim.setText(tuKhoaTruoc);
            }
        } finally {
            dangCapNhat = false;
        }
    }

    boolean doiTuKhoa() {
        if (dangCapNhat) return false;
        if (isSelected()) {
            setSelected(false);
            if (loc != null) {
                dangCapNhat = true;
                try {
                    loc.setSelectedIndex(locTruoc);
                } finally {
                    dangCapNhat = false;
                }
            }
        }
        return true;
    }

    boolean doiBoLoc() {
        if (dangCapNhat) return false;
        setSelected(false);
        return true;
    }
}
