package iuh.se.nhom19.gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class GiaoDienChung {
    public static final Color CHU_DAO = Color.decode("#087E91");
    public static final Color NEN = Color.decode("#F8FAFC");
    public static final Color CHU = Color.decode("#172B3A");
    public static final Color PHU = Color.decode("#64748B");
    public static final Color VIEN = Color.decode("#E2E8F0");
    public static final Color DO = Color.decode("#C43838");
    public static final Color XANH = Color.decode("#18794E");
    public static final Color VANG = Color.decode("#8A6D00");
    static final float TY_LE_QUAN_LY = 1.15f;
    private static float tyLe = 1f;
    private static Font phong = new Font("Segoe UI", Font.PLAIN, 13);

    public static void datKichThuocCuaSo(JFrame cuaSo, boolean lamViec) {
        GraphicsConfiguration manHinh = cuaSo.getGraphicsConfiguration();
        Rectangle vung = manHinh.getBounds();
        Insets le = Toolkit.getDefaultToolkit().getScreenInsets(manHinh);
        vung.x += le.left;
        vung.y += le.top;
        vung.width -= le.left + le.right;
        vung.height -= le.top + le.bottom;
        cuaSo.setResizable(false);
        if (!lamViec) {
            int rong = Math.min(1040, vung.width);
            int cao = Math.min(650, vung.height);
            vung.setBounds(vung.x + (vung.width - rong) / 2, vung.y + (vung.height - cao) / 2, rong, cao);
        }
        cuaSo.setBounds(vung);
    }

    public static void caiDat() {
        com.formdev.flatlaf.FlatLightLaf.setup();
        try {
            phong = Font.createFont(Font.TRUETYPE_FONT, Path.of("resources/common/Inter.ttf").toFile()).deriveFont(13f);
        } catch (Exception loi) {
            System.err.println("Không đọc được Inter.ttf; dùng Segoe UI.");
        }
        datTyLeQuanLy(false);
        UIManager.put("Panel.background", NEN);
        UIManager.put("Label.foreground", CHU);
        UIManager.put("Table.selectionBackground", Color.decode("#E7F4F6"));
        UIManager.put("Table.selectionForeground", CHU);
        UIManager.put("TableHeader.background", Color.decode("#F2F5F7"));
        UIManager.put("SplitPane.background", NEN);
        UIManager.put("TabbedPane.background", NEN);
        UIManager.put("Button.gradient", null);
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.focusColor", CHU_DAO);
        UIManager.put("Component.focusedBorderColor", CHU_DAO);
        UIManager.put("Component.borderColor", VIEN);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", CHU);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", CHU);
        UIManager.put("ComboBox.buttonBackground", Color.WHITE);
        UIManager.put("ComboBox.buttonArrowColor", PHU);
        UIManager.put("ComboBox.selectionBackground", Color.decode("#EDF7F8"));
        UIManager.put("ComboBox.selectionForeground", CHU);
        UIManager.put("ComboBox.popupBackground", Color.WHITE);
        UIManager.put("Button.default.foreground", Color.BLACK);
        UIManager.put("Button.default.background", Color.WHITE);
        UIManager.put("Button.default.hoverForeground", Color.BLACK);
        UIManager.put("Button.default.pressedForeground", Color.BLACK);
        UIManager.put("Button.default.focusedForeground", Color.BLACK);
        UIManager.put("Button.default.focusedBackground", Color.WHITE);
        UIManager.put("Button.default.hoverBackground", Color.decode("#F8FAFC"));
        UIManager.put("Button.default.pressedBackground", Color.decode("#F1F5F9"));
        UIManager.put("Button.disabledText", PHU);
        UIManager.put("Button.disabledBackground", VIEN);
    }

    // Ứng dụng desktop chỉ có một phiên đăng nhập trong cửa sổ chính.
    static void datTyLeQuanLy(boolean laQuanLy) {
        tyLe = laQuanLy ? TY_LE_QUAN_LY : 1f;
        Font macDinh = phong.deriveFont(coChu(13f));
        for (Object khoa : UIManager.getDefaults().keySet().toArray()) {
            if (khoa.toString().endsWith(".font")) UIManager.put(khoa, macDinh);
        }
    }

    static float coChu(float goc) {
        return goc * tyLe;
    }

    static int kichThuoc(int goc) {
        return Math.round(goc * tyLe);
    }

    static int doDayVien() {
        return tyLe == 1f ? 1 : 2;
    }

    static LineBorder vien(Color mau) {
        return new LineBorder(mau, doDayVien());
    }

    static EmptyBorder khoangDem(int tren, int trai, int duoi, int phai) {
        return new EmptyBorder(kichThuoc(tren), kichThuoc(trai), kichThuoc(duoi), kichThuoc(phai));
    }

    static void chuaDuChuCot(JTable bang, int cot, String mau) {
        var tieuDe = bang.getTableHeader();
        int rongTieuDe = tieuDe.getFontMetrics(tieuDe.getFont()).stringWidth(bang.getColumnName(cot)) + kichThuoc(24);
        int rongNoiDung = bang.getFontMetrics(bang.getFont()).stringWidth(mau) + kichThuoc(20);
        bang.getColumnModel().getColumn(cot).setMinWidth(Math.max(rongTieuDe, rongNoiDung));
    }

    static Color mauTrangThai(Object giaTri) {
        String s=String.valueOf(giaTri).strip();
        if(s.equals("Đã hủy")||s.startsWith("Ngừng")||s.equals("Tạm dừng"))return DO;
        if(s.startsWith("Chờ")||s.startsWith("Chưa")||s.startsWith("Cần đặt lại"))return VANG;
        if(s.equals("Hoạt động")||s.equals("Đang áp dụng")||s.startsWith("Đã")||s.equals("Hoàn thành"))return XANH;
        if(s.startsWith("Đang"))return CHU_DAO;
        return CHU;
    }

    static JLabel nhanTrangThai(Object giaTri) {
        var nhan=chu(String.valueOf(giaTri),13,true);
        nhan.setForeground(mauTrangThai(giaTri));
        return nhan;
    }

    public static JLabel chu(String noiDung, int co, boolean dam) {
        JLabel nhan = new JLabel(noiDung);
        nhan.setFont(phong.deriveFont(dam ? Font.BOLD : Font.PLAIN, coChu(co)));
        nhan.setForeground(CHU);
        return nhan;
    }

    public static JButton nut(String ten, boolean chinh) {
        JButton nut = new JButton(ten);
        // FlatLaf style covers normal, hover, pressed, focused and disabled states.
        // Reapply after updateComponentTreeUI as well as enable/disable changes.
        nut.setFont(phong.deriveFont(Font.BOLD, coChu(12f)));
        nut.setForeground(chinh ? Color.WHITE : CHU);
        nut.setBackground(chinh ? CHU_DAO : Color.WHITE);
        nut.setOpaque(false);
        nut.setContentAreaFilled(true);
        nut.setFocusPainted(true);
        if(!(UIManager.getLookAndFeel() instanceof com.formdev.flatlaf.FlatLaf))
            nut.setBorder(new CompoundBorder(vien(chinh ? CHU_DAO : VIEN), khoangDem(8, 12, 8, 12)));
        nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nut.putClientProperty("mauChu", chinh ? Color.WHITE : CHU);
        nut.putClientProperty("mauVien", chinh ? CHU_DAO : VIEN);
        nut.putClientProperty("mauNen", chinh ? CHU_DAO : Color.WHITE);
        nut.addPropertyChangeListener("enabled", e -> capNhatNut(nut));
        nut.addPropertyChangeListener("UI", e -> capNhatNut(nut));
        nut.setPreferredSize(new Dimension(nut.getPreferredSize().width, kichThuoc(32)));
        nut.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(32)));
        capNhatKichThuocNut(nut);
        nut.addPropertyChangeListener(e -> {
            String tenThuocTinh = e.getPropertyName();
            if ("text".equals(tenThuocTinh) || "font".equals(tenThuocTinh)
                    || "icon".equals(tenThuocTinh) || "border".equals(tenThuocTinh))
                capNhatKichThuocNut(nut);
        });
        capNhatNut(nut);
        return nut;
    }

    private static void capNhatKichThuocNut(JButton nut) {
        // Đo đầy đủ chữ, icon và viền; chừa thêm ít chỗ để Swing không rút gọn thành "...".
        Dimension du = nut.getUI().getPreferredSize(nut);
        Dimension co = new Dimension(du.width + 4, nut.getPreferredSize().height);
        nut.setPreferredSize(co);
        nut.setMinimumSize(co);
    }

    public static void nutNguyHiem(JButton nut) {
        nut.putClientProperty("mauChu", DO);
        nut.putClientProperty("mauVien", DO);
        capNhatNut(nut);
    }

    static void nutCheDo(JButton nut, boolean dangChon) {
        nut.putClientProperty("mauChu", dangChon ? CHU_DAO : PHU);
        nut.putClientProperty("mauVien", dangChon ? CHU_DAO : VIEN);
        capNhatNut(nut);
    }

    static void leNgangNut(JButton nut, int le) {
        nut.putClientProperty("leNgang", le);
        capNhatNut(nut);
    }

    private static void capNhatNut(JButton nut) {
        Color chu = (Color) nut.getClientProperty("mauChu");
        Color vien = (Color) nut.getClientProperty("mauVien");
        Color nen = (Color) nut.getClientProperty("mauNen");
        if(chu==null || vien==null || nen==null)return;
        boolean chinh=CHU_DAO.equals(nen), nguyHiem=DO.equals(chu);
        String hover=chinh?"#066676":nguyHiem?"#FFF1F1":"#F8FAFC";
        String pressed=chinh?"#054F5B":nguyHiem?"#FDE7E7":"#F1F5F9";
        String foreground=chinh?"#FFFFFF":hex(chu);
        if(UIManager.getLookAndFeel() instanceof com.formdev.flatlaf.FlatLaf
                && !(nut.getBorder() instanceof com.formdev.flatlaf.ui.FlatButtonBorder))
            nut.setBorder(UIManager.getBorder("Button.border"));
        nut.putClientProperty("FlatLaf.style", "arc:10; borderWidth:"+doDayVien()+"; default.borderWidth:"+doDayVien()
                +"; background:"+hex(nen)+"; foreground:"+foreground
                +"; hoverBackground:"+hover+"; pressedBackground:"+pressed
                +"; hoverForeground:"+foreground+"; pressedForeground:"+foreground+"; focusedForeground:"+foreground
                +"; focusedBackground:"+hex(nen)+"; borderColor:"+hex(vien)
                +"; default.background:"+hex(nen)+"; default.foreground:"+foreground
                +"; default.hoverBackground:"+hover+"; default.pressedBackground:"+pressed
                +"; default.hoverForeground:"+foreground+"; default.pressedForeground:"+foreground
                +"; default.focusedForeground:"+foreground+"; default.focusedBackground:"+hex(nen)
                +"; disabledBackground:#E2E8F0; disabledText:#64748B; disabledBorderColor:#E2E8F0"
                +"; focusedBorderColor:#087E91; focusWidth:1; innerFocusWidth:0");
        nut.setForeground(nut.isEnabled()?chu:PHU);
        nut.setBackground(nut.isEnabled()?nen:VIEN);
        int le = kichThuoc(nut.getClientProperty("leNgang") instanceof Integer leRieng ? leRieng : 12);
        nut.setMargin(new Insets(kichThuoc(7), le, kichThuoc(7), le));
        // Use the FlatLaf border to retain keyboard focus indication.
        if(!(UIManager.getLookAndFeel() instanceof com.formdev.flatlaf.FlatLaf))
            nut.setBorder(new CompoundBorder(vien(nut.isEnabled()?vien:VIEN),khoangDem(8,12,8,12)));
        if (tyLe > 1f) capNhatKichThuocNut(nut);
    }

    private static String hex(Color c) { return String.format("#%02X%02X%02X",c.getRed(),c.getGreen(),c.getBlue()); }

    public static JPanel doc() {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setOpaque(false);
        return pnl;
    }

    public static void dinhDangTab(JTabbedPane tab) {
        dinhDangTab(tab, 14);
    }

    static void dinhDangTab(JTabbedPane tab, int demNgang) {
        tab.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(kichThuoc(8), kichThuoc(demNgang), kichThuoc(8), kichThuoc(demNgang));
                contentBorderInsets = new Insets(kichThuoc(10), 0, 0, 0);
            }

            protected void paintTabBackground(Graphics g, int viTri, int chiSo, int x, int y, int w, int h,
                    boolean chon) {
                g.setColor(chon ? Color.decode("#E7F4F6") : Color.WHITE);
                g.fillRect(x, y, w, h);
            }

            protected void paintTabBorder(Graphics g, int viTri, int chiSo, int x, int y, int w, int h, boolean chon) {
                if (chon) {
                    g.setColor(CHU_DAO);
                    int day = kichThuoc(2);
                    g.fillRect(x, y + h - day, w, day);
                }
            }

            protected void paintContentBorder(Graphics g, int viTri, int chon) {
            }

            protected void paintFocusIndicator(Graphics g, int viTri, Rectangle[] r, int chiSo, Rectangle icon,
                    Rectangle chu, boolean chon) {
            }
        });
    }

    public static JPanel the() {
        JPanel pnl = doc();
        pnl.setOpaque(true);
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new CompoundBorder(vien(VIEN), khoangDem(12, 12, 12, 12)));
        return pnl;
    }

    public static JPanel oNhap(String ten, JComponent o) {
        JPanel pnl = new JPanel(new BorderLayout(0, kichThuoc(4)));
        pnl.setOpaque(false);
        JLabel nhan = chu(ten.endsWith("*")
                ? "<html>" + ten.substring(0, ten.length() - 1) + "<font color='#C43838'>*</font></html>"
                : ten, 11, false);
        pnl.add(nhan, BorderLayout.NORTH);
        if (o instanceof JTextField truong) {
            o.setBorder(new CompoundBorder(vien(VIEN), khoangDem(6, 8, 6, 8)));
            truong.setBackground(truong instanceof BoChonNgay ? Color.WHITE : truong.isEditable() ? Color.WHITE : NEN);
            // Các form đặt lịch tái sử dụng ô nhập; chỉ gắn listener một lần.
            if (!Boolean.TRUE.equals(truong.getClientProperty("daGanMauNhap"))) {
                truong.addPropertyChangeListener("editable",
                        e -> truong.setBackground(truong.isEditable() ? Color.WHITE : NEN));
                truong.putClientProperty("daGanMauNhap", true);
            }
        } else if (o instanceof JComboBox<?> && doDayVien() > 1) {
            o.putClientProperty("FlatLaf.style", "borderWidth:" + doDayVien());
        }
        o.setPreferredSize(new Dimension(160, kichThuoc(32)));
        o.setMinimumSize(new Dimension(0, kichThuoc(32)));
        pnl.add(o, BorderLayout.CENTER);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(50)));
        return pnl;
    }

    public static JPanel hang(Component... cacO) {
        boolean chiCoNut = cacO.length > 0;
        for (Component o : cacO)
            chiCoNut &= o instanceof JButton;
        JPanel pnl = new JPanel(chiCoNut ? new FlowLayout(FlowLayout.RIGHT, 8, 0) : new GridBagLayout());
        pnl.setOpaque(false);
        for (Component o : cacO)
            if (chiCoNut) pnl.add(o);
            else themBoLoc(pnl, o);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, chiCoNut ? pnl.getPreferredSize().height : kichThuoc(50)));
        return pnl;
    }

    /** Ô lọc giãn theo chiều ngang; nút giữ kích thước vừa chữ và thẳng đáy ô nhập. */
    static void theoDoiNhap(JTextField o, Runnable capNhat) {
        o.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { capNhat.run(); }
            public void removeUpdate(DocumentEvent e) { capNhat.run(); }
            public void changedUpdate(DocumentEvent e) { capNhat.run(); }
        });
    }

    static String chuanHoaTimKiem(String noiDung) {
        return Normalizer.normalize(noiDung.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd');
    }

    static void ganLocKhiTim(JTextField tim, JComboBox<String> locThai, String macDinh,
            String trangThaiKhiTim, NutHienTatCa hienTatCa, Runnable loc) {
        class TuChonTrangThai extends MouseAdapter {
            private boolean daTuChon;
            private boolean coTuKhoa;

            @Override public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && tim.isEnabled() && macDinh.equals(locThai.getSelectedItem())) {
                    locThai.setSelectedItem(trangThaiKhiTim);
                    daTuChon = true;
                }
            }

            void doiTrangThai() {
                if (!hienTatCa.doiBoLoc()) return;
                daTuChon = false;
                loc.run();
            }

            void doiTuKhoa() {
                boolean dangCoTuKhoa = !tim.getText().isBlank();
                boolean xoaTuKhoa = coTuKhoa && !dangCoTuKhoa;
                coTuKhoa = dangCoTuKhoa;
                if (!hienTatCa.doiTuKhoa()) return;
                if (xoaTuKhoa && daTuChon) {
                    // Một lần thay từ khóa có thể phát sự kiện xóa rồi chèn trong cùng lượt nhập.
                    SwingUtilities.invokeLater(() -> {
                        if (daTuChon && tim.getText().isBlank() && !hienTatCa.isSelected())
                            locThai.setSelectedItem(macDinh);
                    });
                }
                loc.run();
            }
        }
        var tuChon = new TuChonTrangThai();
        tim.addMouseListener(tuChon);
        locThai.addActionListener(e -> tuChon.doiTrangThai());
        theoDoiNhap(tim, tuChon::doiTuKhoa);
    }

    public static void themBoLoc(JPanel hang, Component o) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = hang.getComponentCount();
        c.gridy = 0;
        boolean laNut = o instanceof JButton || o instanceof NutHienTatCa;
        c.weightx = laNut ? 0 : 1;
        c.fill = laNut ? GridBagConstraints.NONE : GridBagConstraints.HORIZONTAL;
        c.anchor = o instanceof JLabel ? GridBagConstraints.EAST : GridBagConstraints.SOUTHEAST;
        c.insets = new Insets(0, c.gridx == 0 ? 0 : 8, 0, 0);
        hang.add(o, c);
    }

    public static void them(JPanel pnl, Component o) {
        if (o instanceof JComponent)
            ((JComponent) o).setAlignmentX(Component.LEFT_ALIGNMENT);
        pnl.add(o);
        pnl.add(Box.createVerticalStrut(6));
    }

    public static ImageIcon logo(int co) {
        ImageIcon goc = new ImageIcon("resources/common/dentaflow-logo.png");
        return new ImageIcon(goc.getImage().getScaledInstance(co, co, Image.SCALE_SMOOTH));
    }
}
