package iuh.se.nhom19.gui.common.theme;

import java.awt.*;
import java.nio.file.Path;
import javax.swing.*;
import javax.swing.border.*;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.dialogs.LopPhuModal;

public class GiaoDienChung {
    public static final Color CHU_DAO = Color.decode("#087E91");
    public static final Color NEN = Color.decode("#F8FAFC");
    public static final Color CHU = Color.decode("#172B3A");
    public static final Color PHU = Color.decode("#64748B");
    public static final Color VIEN = Color.decode("#E2E8F0");
    public static final Color DO = Color.decode("#C43838");
    public static final Color XANH = Color.decode("#18794E");
    public static final Color VANG = Color.decode("#8A6D00");
    private static Font phong = new Font("Segoe UI", Font.PLAIN, 13);

    public static void caiDat() {
        com.formdev.flatlaf.FlatLightLaf.setup();
        LopPhuModal.caiDat();
        try {
            phong = Font.createFont(Font.TRUETYPE_FONT, Path.of("resources/common/Inter.ttf").toFile()).deriveFont(13f);
        } catch (Exception loi) {
            System.err.println("Không đọc được Inter.ttf; dùng Segoe UI.");
        }
        for (Object khoa : UIManager.getDefaults().keySet().toArray()) {
            if (khoa.toString().endsWith(".font"))
                UIManager.put(khoa, phong);
        }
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

    public static Color mauTrangThai(Object giaTri) {
        String s=String.valueOf(giaTri).strip();
        if(s.equals("Đã hủy")||s.startsWith("Ngừng")||s.equals("Tạm dừng"))return DO;
        if(s.equals("Thanh toán một phần"))return Color.decode("#946200");
        if(s.startsWith("Chờ")||s.startsWith("Chưa")||s.startsWith("Cần đặt lại")||s.equals("Yêu cầu đổi lịch"))return VANG;
        if(s.equals("Hoạt động")||s.equals("Đang áp dụng")||s.startsWith("Đã")||s.equals("Hoàn thành"))return XANH;
        if(s.startsWith("Đang"))return CHU_DAO;
        return CHU;
    }

    public static JLabel nhanTrangThai(Object giaTri) {
        var nhan=chu(String.valueOf(giaTri),13,true);
        nhan.setForeground(mauTrangThai(giaTri));
        return nhan;
    }

    public static JLabel chu(String noiDung, int co, boolean dam) {
        JLabel nhan = new JLabel(noiDung);
        nhan.setFont(phong.deriveFont(dam ? Font.BOLD : Font.PLAIN, co));
        nhan.setForeground(CHU);
        return nhan;
    }

    public static JButton nut(String ten, boolean chinh) {
        JButton nut = new JButton(ten);
        // FlatLaf style covers normal, hover, pressed, focused and disabled states.
        // Reapply after updateComponentTreeUI as well as enable/disable changes.
        nut.setFont(phong.deriveFont(Font.BOLD, 12f));
        nut.setForeground(chinh ? Color.WHITE : CHU);
        nut.setBackground(chinh ? CHU_DAO : Color.WHITE);
        nut.setOpaque(false);
        nut.setContentAreaFilled(true);
        nut.setFocusPainted(true);
        if(!(UIManager.getLookAndFeel() instanceof com.formdev.flatlaf.FlatLaf))
            nut.setBorder(new CompoundBorder(new LineBorder(chinh ? CHU_DAO : VIEN), new EmptyBorder(8, 12, 8, 12)));
        nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nut.putClientProperty("mauChu", chinh ? Color.WHITE : CHU);
        nut.putClientProperty("mauVien", chinh ? CHU_DAO : VIEN);
        nut.putClientProperty("mauNen", chinh ? CHU_DAO : Color.WHITE);
        nut.addPropertyChangeListener("enabled", e -> capNhatNut(nut));
        nut.addPropertyChangeListener("UI", e -> capNhatNut(nut));
        nut.setPreferredSize(new Dimension(nut.getPreferredSize().width, 32));
        nut.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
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

    public static void nutCheDo(JButton nut, boolean dangChon) {
        nut.putClientProperty("mauChu", dangChon ? CHU_DAO : PHU);
        nut.putClientProperty("mauVien", dangChon ? CHU_DAO : VIEN);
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
        nut.putClientProperty("FlatLaf.style", "arc:10; background:"+hex(nen)+"; foreground:"+foreground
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
        nut.setMargin(new Insets(7,12,7,12));
        // Use the FlatLaf border to retain keyboard focus indication.
        if(!(UIManager.getLookAndFeel() instanceof com.formdev.flatlaf.FlatLaf))
            nut.setBorder(new CompoundBorder(new LineBorder(nut.isEnabled()?vien:VIEN),new EmptyBorder(8,12,8,12)));
    }

    private static String hex(Color c) { return String.format("#%02X%02X%02X",c.getRed(),c.getGreen(),c.getBlue()); }

    public static String chuVietTat(String hoTen) {
        if(hoTen==null||hoTen.isBlank())return "NV";
        var ds=hoTen.strip().split("\\s+");
        String cuoi=new String(Character.toChars(ds[ds.length-1].codePointAt(0)));
        if(ds.length==1)return cuoi.toUpperCase(java.util.Locale.ROOT);
        String dem=new String(Character.toChars(ds[ds.length-2].codePointAt(0)));
        return (dem+cuoi).toUpperCase(java.util.Locale.ROOT);
    }

    public static JLabel avatarChu(String hoTen) {
        var avatar=chu(chuVietTat(hoTen),19,true);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(50,50));
        avatar.setOpaque(true);
        avatar.setBackground(Color.decode("#DCEEF0"));
        avatar.setForeground(CHU_DAO);
        return avatar;
    }

    public static JPanel doc() {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setOpaque(false);
        return pnl;
    }

    public static void dinhDangTab(JTabbedPane tab) {
        tab.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(8, 14, 8, 14);
                contentBorderInsets = new Insets(10, 0, 0, 0);
            }

            protected void paintTabBackground(Graphics g, int viTri, int chiSo, int x, int y, int w, int h,
                    boolean chon) {
                g.setColor(chon ? Color.decode("#E7F4F6") : Color.WHITE);
                g.fillRect(x, y, w, h);
            }

            protected void paintTabBorder(Graphics g, int viTri, int chiSo, int x, int y, int w, int h, boolean chon) {
                if (chon) {
                    g.setColor(CHU_DAO);
                    g.fillRect(x, y + h - 2, w, 2);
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
        pnl.setBorder(new CompoundBorder(new LineBorder(VIEN), new EmptyBorder(12, 12, 12, 12)));
        return pnl;
    }

    public static JPanel oNhap(String ten, JComponent o) {
        JPanel pnl = new JPanel(new BorderLayout(0, 4));
        pnl.setOpaque(false);
        JLabel nhan = nhanNhap(ten, 11);
        nhan.setLabelFor(o);
        pnl.add(nhan, BorderLayout.NORTH);
        if (o instanceof JTextField truong) {
            o.setBorder(new CompoundBorder(new LineBorder(VIEN), new EmptyBorder(6, 8, 6, 8)));
            truong.setBackground(truong instanceof BoChonNgay ? Color.WHITE : truong.isEditable() ? Color.WHITE : NEN);
            // Các form đặt lịch tái sử dụng ô nhập; chỉ gắn listener một lần.
            if (!Boolean.TRUE.equals(truong.getClientProperty("daGanMauNhap"))) {
                truong.addPropertyChangeListener("editable",
                        e -> truong.setBackground(truong.isEditable() ? Color.WHITE : NEN));
                truong.putClientProperty("daGanMauNhap", true);
            }
        }
        o.setPreferredSize(new Dimension(160, 32));
        o.setMinimumSize(new Dimension(0, 32));
        pnl.add(o, BorderLayout.CENTER);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        return pnl;
    }

    public static JLabel nhanNhap(String ten, int coChu) {
        if (!ten.endsWith("*")) return chu(ten, coChu, false);
        String vanBan = ten.substring(0, ten.length() - 1).stripTrailing();
        return chu("<html>" + thoatHtml(vanBan) + " <font color='" + hex(DO) + "'>*</font></html>",
                coChu, false);
    }

    public static JPanel luoiThongTin(int rongNhan) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        ((GridBagLayout) p.getLayout()).columnWidths = new int[]{rongNhan, 0};
        return p;
    }

    public static JLabel dongThongTin(JPanel luoi, String ten, String giaTri) {
        JLabel nhan = chu(ten, 13, false);
        nhan.setForeground(PHU);
        JLabel giaTriHienThi = chu(" ", 13, false);
        dienThongTin(giaTriHienThi, giaTri);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = luoi.getComponentCount() / 2;
        c.gridx = 0;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(2, 0, 3, 12);
        luoi.add(nhan, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 0, 3, 0);
        luoi.add(giaTriHienThi, c);
        return giaTriHienThi;
    }

    public static void dienThongTin(JLabel nhan, String giaTri) {
        String vanBan = giaTri == null || giaTri.isBlank() ? "—" : giaTri;
        nhan.setText("<html>" + thoatHtml(vanBan).replace("\n", "<br>") + "</html>");
    }

    private static String thoatHtml(String chu) {
        return chu.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static JPanel hangHaiDau(Component trai,Component phai){
        var p=new JPanel(new BorderLayout(8,0));p.setOpaque(false);
        p.add(trai);p.add(phai,BorderLayout.EAST);return p;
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
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, chiCoNut ? pnl.getPreferredSize().height : 50));
        return pnl;
    }

    /** Ô lọc giãn theo chiều ngang; nút giữ kích thước vừa chữ và thẳng đáy ô nhập. */
    public static void themBoLoc(JPanel hang, Component o) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = hang.getComponentCount();
        c.gridy = 0;
        c.weightx = o instanceof JButton ? 0 : 1;
        c.fill = o instanceof JButton ? GridBagConstraints.NONE : GridBagConstraints.HORIZONTAL;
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
        var taiNguyen=GiaoDienChung.class.getResource("/common/dentaflow-logo.png");
        ImageIcon goc=taiNguyen==null?new ImageIcon("resources/common/dentaflow-logo.png"):new ImageIcon(taiNguyen);
        return new ImageIcon(goc.getImage().getScaledInstance(co, co, Image.SCALE_SMOOTH));
    }
}
