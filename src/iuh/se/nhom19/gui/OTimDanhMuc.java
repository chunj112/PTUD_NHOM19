package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.GiaoDienChung.chuanHoaTimKiem;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.*;

/** Ô nhập từ khóa và chọn kết quả từ cùng một danh mục. */
final class OTimDanhMuc<T> extends JTextField {
    private static final int SO_DONG_HIEN = 7;
    private final JPopupMenu popup = new JPopupMenu();
    private final DefaultListModel<T> ketQua = new DefaultListModel<>();
    private final JList<T> danhSach = new JList<>(ketQua);
    private final JScrollPane cuon = new JScrollPane(danhSach, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    private final JLabel rong = GiaoDienChung.chu("Không có kết quả phù hợp", 12, false);
    private final Function<T, String> ma, ten;
    private final Consumer<T> khiChon;
    private List<T> danhMuc = List.of();

    OTimDanhMuc(String goiY, Function<T, String> ma, Function<T, String> ten, Function<T, String> moTa,
            Consumer<T> khiChon) {
        this.ma = ma;
        this.ten = ten;
        this.khiChon = khiChon;
        putClientProperty("JTextField.placeholderText", goiY);
        var mo = new JButton(new Icon() {
            @Override public int getIconWidth() { return 12; }
            @Override public int getIconHeight() { return 10; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                var net = (Graphics2D) g.create();
                net.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                net.setColor(GiaoDienChung.PHU);
                net.drawPolyline(new int[] { x + 2, x + 6, x + 10 }, new int[] { y + 3, y + 7, y + 3 }, 3);
                net.dispose();
            }
        });
        mo.setPreferredSize(new Dimension(28, 24));
        mo.setMargin(new Insets(0, 0, 0, 0));
        mo.setFocusable(false);
        mo.setToolTipText("Mở danh sách");
        mo.putClientProperty("JButton.buttonType", "toolBarButton");
        putClientProperty("JTextField.trailingComponent", mo);
        mo.addActionListener(e -> {
            if (popup.isVisible()) popup.setVisible(false);
            else {
                requestFocusInWindow();
                hienKetQua();
            }
        });
        addPropertyChangeListener("enabled", e -> {
            mo.setEnabled(isEnabled());
            if (!isEnabled()) popup.setVisible(false);
        });

        popup.setFocusable(false);
        cuon.setBorder(null);
        cuon.setFocusable(false);
        cuon.getVerticalScrollBar().setFocusable(false);
        danhSach.setFocusable(false);
        danhSach.setBackground(Color.WHITE);
        danhSach.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        danhSach.setFixedCellHeight(GiaoDienChung.kichThuoc(32));
        danhSach.setToolTipText("");
        var renderer = new DefaultListCellRenderer();
        danhSach.setCellRenderer((list, item, i, selected, focus) -> {
            var nhan = (JLabel) renderer.getListCellRendererComponent(list, moTa.apply(item), i, selected, focus);
            nhan.setBorder(GiaoDienChung.khoangDem(4, 10, 4, 10));
            nhan.setToolTipText(nhan.getText());
            return nhan;
        });
        rong.setBorder(GiaoDienChung.khoangDem(6, 10, 6, 10));
        popup.add(cuon);
        popup.add(rong);
        GiaoDienChung.theoDoiNhap(this, () -> {
            loc();
            if (!getText().isBlank() && isFocusOwner()) hienKetQua();
            else popup.setVisible(false);
        });
        addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { popup.setVisible(false); }
        });
        danhSach.addMouseListener(new MouseAdapter() {
            @Override public void mouseReleased(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) return;
                int dong = danhSach.locationToIndex(e.getPoint());
                if (dong >= 0 && danhSach.getCellBounds(dong, dong).contains(e.getPoint())) chon(dong);
            }
        });
        addActionListener(e -> {
            if (ketQua.size() == 1) chon(0);
            else if (popup.isVisible() && danhSach.getSelectedIndex() >= 0) chon(danhSach.getSelectedIndex());
            else hienKetQua();
        });
        ganPhim(KeyEvent.VK_DOWN, "ketQuaKe", () -> diChuyen(1));
        ganPhim(KeyEvent.VK_UP, "ketQuaTruoc", () -> diChuyen(-1));
        ganPhim(KeyEvent.VK_ESCAPE, "dongKetQua", () -> popup.setVisible(false));
    }

    void napDanhMuc(List<T> ds) {
        danhMuc = List.copyOf(ds);
        loc();
        if (popup.isVisible()) hienKetQua();
    }

    private void ganPhim(int phim, String ten, Runnable thaoTac) {
        getInputMap().put(KeyStroke.getKeyStroke(phim, 0), ten);
        getActionMap().put(ten, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { thaoTac.run(); }
        });
    }

    private void diChuyen(int huong) {
        hienKetQua();
        int dong = danhSach.getSelectedIndex();
        if (!ketQua.isEmpty()) {
            int tiep = dong < 0 && huong < 0 ? ketQua.size() - 1
                    : Math.clamp(dong + huong, 0, ketQua.size() - 1);
            danhSach.setSelectedIndex(tiep);
            danhSach.ensureIndexIsVisible(tiep);
        }
    }

    private void chon(int dong) {
        if (!isEnabled() || dong < 0 || dong >= ketQua.size()) return;
        T item = ketQua.get(dong);
        popup.setVisible(false);
        setText("");
        khiChon.accept(item);
    }

    private void hienKetQua() {
        if (!isEnabled() || !isShowing()) return;
        cuon.setVisible(!ketQua.isEmpty());
        rong.setVisible(ketQua.isEmpty());
        int cao = Math.max(1, Math.min(SO_DONG_HIEN, ketQua.size())) * danhSach.getFixedCellHeight();
        var dem = popup.getInsets();
        popup.setPopupSize(new Dimension(getWidth(), cao + dem.top + dem.bottom));
        if (!popup.isVisible()) popup.show(this, 0, getHeight());
    }

    private void loc() {
        String tu = chuanHoaTimKiem(getText());
        danhSach.clearSelection();
        ketQua.clear();
        ketQua.addAll(danhMuc.stream()
                .filter(item -> tu.isEmpty() || chuanHoaTimKiem(ma.apply(item)).contains(tu)
                        || chuanHoaTimKiem(ten.apply(item)).contains(tu))
                .toList());
        cuon.getVerticalScrollBar().setValue(0);
    }

}
