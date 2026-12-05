package iuh.se.nhom19.gui.common.components;

import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;
import javax.swing.*;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;

/** Bộ chọn lịch Swing thuần; người dùng không gõ ngày thủ công. */
public class BoChonNgay extends JTextField {
    private static final DateTimeFormatter DANG = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private boolean choChon = true;
    private boolean chanNgayQuaKhu;

    public BoChonNgay() {
        this(ThoiGian.homNay());
    }

    public BoChonNgay(LocalDate ngay) {
        super(ngay==null?"":ngay.format(DANG));
        super.setEditable(false);
        setToolTipText("Bấm để chọn ngày trên lịch");
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (isEnabled() && choChon)
                    moLich();
            }
        });
        getInputMap().put(KeyStroke.getKeyStroke("SPACE"), "chonNgay");
        getActionMap().put("chonNgay", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (isEnabled() && choChon)
                    moLich();
            }
        });
    }

    @Override
    public void setEditable(boolean cho) {
        choChon = cho;
        super.setEditable(false);
        setBackground(cho ? Color.WHITE : GiaoDienChung.NEN);
    }

    public LocalDate getNgay() {
        return getText().isBlank() ? null : LocalDate.parse(getText(), DANG);
    }

    public boolean duocChonNgay() {
        return choChon;
    }

    public void setNgay(LocalDate ngay) {
        setText(ngay == null ? "" : ngay.format(DANG));
    }

    /** Chỉ bật cho ngày đặt lịch; bộ lọc và ngày sinh vẫn chọn được ngày cũ. */
    public void setChanNgayQuaKhu(boolean chan) {
        chanNgayQuaKhu = chan;
    }

    private void moLich() {
        JPopupMenu popup = new JPopupMenu();
        JPanel noiDung = new JPanel(new BorderLayout(6, 6));
        noiDung.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        popup.add(noiDung);
        veThang(noiDung, YearMonth.from(getNgay() == null ? ThoiGian.homNay() : getNgay()), popup);
        popup.show(this, 0, getHeight());
    }

    private void veThang(JPanel p, YearMonth thang, JPopupMenu popup) {
        p.removeAll();
        JPanel dau = new JPanel(new BorderLayout());
        JButton truoc = new JButton("‹"), sau = new JButton("›");
        JSpinner nam = new JSpinner(new SpinnerNumberModel(thang.getYear(), 1900, 2200, 1));
        JComboBox<Integer> chonThang = new JComboBox<>();
        for (int i = 1; i <= 12; i++)
            chonThang.addItem(i);
        chonThang.setSelectedItem(thang.getMonthValue());
        JPanel giua = new JPanel();
        giua.add(chonThang);
        giua.add(nam);
        dau.add(truoc, BorderLayout.WEST);
        dau.add(giua, BorderLayout.CENTER);
        dau.add(sau, BorderLayout.EAST);
        p.add(dau, BorderLayout.NORTH);
        JPanel ngay = new JPanel(new GridLayout(0, 7, 2, 2));
        for (String t : new String[] { "T2", "T3", "T4", "T5", "T6", "T7", "CN" })
            ngay.add(new JLabel(t, SwingConstants.CENTER));
        for (int i = 1; i < thang.atDay(1).getDayOfWeek().getValue(); i++)
            ngay.add(new JLabel());
        for (int i = 1; i <= thang.lengthOfMonth(); i++) {
            LocalDate d = thang.atDay(i);
            JButton b = new JButton(String.valueOf(i));
            b.setMargin(new Insets(5, 6, 5, 6));
            b.setEnabled(!chanNgayQuaKhu || !d.isBefore(ThoiGian.homNay()));
            if (d.equals(getNgay()))
                b.setBackground(Color.decode("#E7F4F6"));
            b.addActionListener(e -> {
                if (chanNgayQuaKhu && d.isBefore(ThoiGian.homNay()))
                    return;
                setNgay(d);
                popup.setVisible(false);
                postActionEvent();
            });
            ngay.add(b);
        }
        p.add(ngay, BorderLayout.CENTER);
        truoc.addActionListener(e -> veThang(p, thang.minusMonths(1), popup));
        sau.addActionListener(e -> veThang(p, thang.plusMonths(1), popup));
        chonThang.addActionListener(
                e -> veThang(p, YearMonth.of((Integer) nam.getValue(), (Integer) chonThang.getSelectedItem()), popup));
        nam.addChangeListener(
                e -> veThang(p, YearMonth.of((Integer) nam.getValue(), (Integer) chonThang.getSelectedItem()), popup));
        p.revalidate();
        p.repaint();
        popup.pack();
    }
}
