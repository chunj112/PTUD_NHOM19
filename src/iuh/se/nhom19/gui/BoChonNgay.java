package iuh.se.nhom19.gui;

import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.time.*;
import java.time.format.*;
import javax.swing.*;
import javax.swing.text.NumberFormatter;
import iuh.se.nhom19.utils.ThoiGian;

/** Bộ chọn lịch Swing thuần; người dùng không gõ ngày thủ công. */
public class BoChonNgay extends JTextField {
    private static final DateTimeFormatter DANG = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private boolean choChon = true;
    private boolean chanNgayQuaKhu;
    private LocalDate tuNgay, denNgay;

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

    boolean duocChonNgay() {
        return choChon;
    }

    public void setNgay(LocalDate ngay) {
        setText(ngay == null ? "" : ngay.format(DANG));
    }

    /** Chỉ bật cho ngày đặt lịch; bộ lọc và ngày sinh vẫn chọn được ngày cũ. */
    public void setChanNgayQuaKhu(boolean chan) {
        chanNgayQuaKhu = chan;
    }

    public void setKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
        this.tuNgay = tuNgay;
        this.denNgay = denNgay;
    }

    private boolean ngayDuocChon(LocalDate ngay) {
        return (!chanNgayQuaKhu || !ngay.isBefore(ThoiGian.homNay()))
                && (tuNgay == null || !ngay.isBefore(tuNgay))
                && (denNgay == null || !ngay.isAfter(denNgay));
    }

    private void moLich() {
        taoLich().show(this, 0, getHeight());
    }

    JPopupMenu taoLich() {
        LocalDate ngayDaChon = getNgay();
        return new Lich(YearMonth.from(ngayDaChon == null ? ThoiGian.homNay() : ngayDaChon));
    }

    private final class Lich extends JPopupMenu {
        private final JButton truoc = new JButton("‹"), sau = new JButton("›"), chonThang = new JButton();
        private final JPanel luoiNgay = new JPanel(new GridLayout(7, 7, 2, 2));
        private final JPanel luoiThang = new JPanel(new GridLayout(4, 3, 4, 4));
        private final CardLayout boCuc = new CardLayout();
        private final JPanel noiDungLich = new JPanel(boCuc);
        private final JToggleButton[] cacThang = new JToggleButton[12];
        private final JSpinner nam;
        private final JFormattedTextField oNam;
        private final int namNhoNhat, namLonNhat;
        private YearMonth thang;

        Lich(YearMonth thangBanDau) {
            thang = thangBanDau;
            namNhoNhat = Math.min(1900, thang.getYear());
            namLonNhat = Math.max(2200, thang.getYear());
            nam = new JSpinner(new SpinnerNumberModel(thang.getYear(), namNhoNhat, namLonNhat, 1));
            var suaNam = new JSpinner.NumberEditor(nam, "0");
            nam.setEditor(suaNam);
            oNam = suaNam.getTextField();
            oNam.setColumns(4);
            oNam.setFocusLostBehavior(JFormattedTextField.PERSIST);
            ((NumberFormatter) oNam.getFormatter()).setCommitsOnValidEdit(true);
            oNam.getAccessibleContext().setAccessibleName("Năm");
            nam.addChangeListener(e -> capNhatThang(thang.withYear((Integer) nam.getValue())));

            JPanel giua = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            giua.add(chonThang);
            giua.add(nam);
            JPanel dau = new JPanel(new BorderLayout());
            dau.add(truoc, BorderLayout.WEST);
            dau.add(giua, BorderLayout.CENTER);
            dau.add(sau, BorderLayout.EAST);
            truoc.setToolTipText("Tháng trước");
            sau.setToolTipText("Tháng sau");
            chonThang.setToolTipText("Chọn tháng");
            truoc.addActionListener(e -> doiThang(-1));
            sau.addActionListener(e -> doiThang(1));
            chonThang.addActionListener(e -> {
                if (xacNhanNam()) boCuc.show(noiDungLich, luoiThang.isVisible() ? "ngay" : "thang");
            });

            ButtonGroup nhomThang = new ButtonGroup();
            for (int i = 1; i <= cacThang.length; i++) {
                int thangChon = i;
                JToggleButton nut = new JToggleButton("Tháng " + i);
                cacThang[i - 1] = nut;
                nhomThang.add(nut);
                luoiThang.add(nut);
                nut.addActionListener(e -> {
                    if (xacNhanNam()) hienNgay(thang.withMonth(thangChon));
                    else cacThang[thang.getMonthValue() - 1].setSelected(true);
                });
            }
            noiDungLich.add(luoiNgay, "ngay");
            noiDungLich.add(luoiThang, "thang");
            JPanel p = new JPanel(new BorderLayout(6, 6));
            p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            p.add(dau, BorderLayout.NORTH);
            p.add(noiDungLich, BorderLayout.CENTER);
            add(p);
            veNgay();
        }

        private boolean xacNhanNam() {
            try {
                nam.commitEdit();
                return true;
            } catch (ParseException e) {
                oNam.requestFocusInWindow();
                oNam.selectAll();
                UIManager.getLookAndFeel().provideErrorFeedback(oNam);
                return false;
            }
        }

        private void doiThang(int buoc) {
            if (!xacNhanNam()) return;
            YearMonth moi = thang.plusMonths(buoc);
            if (moi.getYear() >= namNhoNhat && moi.getYear() <= namLonNhat) hienNgay(moi);
        }

        private void hienNgay(YearMonth moi) {
            capNhatThang(moi);
            boCuc.show(noiDungLich, "ngay");
        }

        private void capNhatThang(YearMonth moi) {
            if (moi.equals(thang)) return;
            thang = moi;
            if (!nam.getValue().equals(moi.getYear())) nam.setValue(moi.getYear());
            veNgay();
        }

        private void veNgay() {
            int thangDangXem = thang.getMonthValue();
            truoc.setEnabled(thang.getYear() > namNhoNhat || thangDangXem > 1);
            sau.setEnabled(thang.getYear() < namLonNhat || thangDangXem < 12);
            chonThang.setText("Tháng " + thangDangXem + " ▾");
            cacThang[thangDangXem - 1].setSelected(true);

            luoiNgay.removeAll();
            for (String t : new String[] { "T2", "T3", "T4", "T5", "T6", "T7", "CN" })
                luoiNgay.add(new JLabel(t, SwingConstants.CENTER));
            for (int i = 1; i < thang.atDay(1).getDayOfWeek().getValue(); i++)
                luoiNgay.add(new JLabel());
            LocalDate ngayDaChon = getNgay();
            for (int i = 1; i <= thang.lengthOfMonth(); i++) {
                LocalDate d = thang.atDay(i);
                JButton b = new JButton(String.valueOf(i));
                b.setMargin(new Insets(5, 6, 5, 6));
                b.setEnabled(ngayDuocChon(d));
                if (d.equals(ngayDaChon)) b.setBackground(Color.decode("#E7F4F6"));
                b.addActionListener(e -> {
                    if (!xacNhanNam() || !YearMonth.from(d).equals(thang) || !ngayDuocChon(d)) return;
                    setNgay(d);
                    setVisible(false);
                    postActionEvent();
                });
                luoiNgay.add(b);
            }
            while (luoiNgay.getComponentCount() < 49) luoiNgay.add(new JLabel());
            luoiNgay.revalidate();
            luoiNgay.repaint();
        }
    }
}
