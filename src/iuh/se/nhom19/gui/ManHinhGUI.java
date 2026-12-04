package iuh.se.nhom19.gui;

import java.awt.*;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

/** Khung bảng trái/form phải. Không chứa SQL hoặc quy tắc nghiệp vụ. */
public class ManHinhGUI extends JPanel {
    protected final JPanel trai = new JPanel(new BorderLayout(0, 10)), form = GiaoDienChung.the(),
            loc = new JPanel(new GridBagLayout()), khungBang = GiaoDienChung.the();
    protected final JLabel thongBao = GiaoDienChung.chu(" ", 12, false);
    protected final DefaultTableModel model;
    protected final JTable bang;
    protected final JButton them = GiaoDienChung.nut("Thêm mới", false),
            sua = GiaoDienChung.nut("Sửa thông tin", false), moi = GiaoDienChung.nut("Làm mới", false),
            luu = GiaoDienChung.nut("Lưu", true);
    protected boolean dangXuLy, dangDien, dangSua;
    private String banDau = "";

    public ManHinhGUI(String tieuDe, String... cot) {
        this(tieuDe, new DefaultTableModel(cot, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        });
    }

    protected ManHinhGUI(String tieuDe, DefaultTableModel model) {
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(22, 24, 22, 24));
        setBackground(GiaoDienChung.NEN);
        if (tieuDe != null) add(GiaoDienChung.chu(tieuDe, 22, true), BorderLayout.NORTH);
        trai.setOpaque(false);
        loc.setOpaque(false);
        trai.add(loc, BorderLayout.NORTH);
        this.model = model;
        bang = new JTable(model);
        bang.setRowHeight(GiaoDienChung.kichThuoc(38));
        bang.setFillsViewportHeight(true);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.getTableHeader().setReorderingAllowed(false);
        bang.setGridColor(GiaoDienChung.VIEN);
        bang.setSelectionBackground(Color.decode("#E7F4F6"));
        bang.setSelectionForeground(GiaoDienChung.CHU);
        bang.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, false, r, c);
                if (v instanceof java.time.LocalDate ngay)
                    setText(ngay.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")));
                setForeground("Trạng thái".equals(t.getColumnName(c))?GiaoDienChung.mauTrangThai(v)
                        :s?t.getSelectionForeground():t.getForeground());
                setBorder(GiaoDienChung.khoangDem(4, 8, 4, 8));
                return this;
            }
        });
        khungBang.setLayout(new BorderLayout());
        JScrollPane cuonBang = new JScrollPane(bang);
        cuonBang.setColumnHeaderView(bang.getTableHeader());
        khungBang.add(cuonBang);
        trai.add(khungBang, BorderLayout.CENTER);
        JPanel phai = new JPanel(new BorderLayout());
        phai.setOpaque(false);
        phai.setPreferredSize(new Dimension(400, 0));
        phai.setMinimumSize(new Dimension(340, 0));
        JScrollPane cuon = new JScrollPane(GiaoDienChung.doDayVien() > 1 ? new FormCuon(form) : form);
        cuon.setBorder(null);
        cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        phai.add(cuon, BorderLayout.CENTER);
        JSplitPane chia = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, trai, phai);
        chia.setUI(new javax.swing.plaf.basic.BasicSplitPaneUI());
        chia.setDividerSize(14);
        chia.setResizeWeight(1);
        chia.setBorder(null);
        trai.setMinimumSize(new Dimension(330, 0));
        add(chia);
        thongBao.setForeground(GiaoDienChung.DO);
        sua.setEnabled(false);
        moi.setEnabled(false);
        luu.setEnabled(false);
    }

    static final class FormCuon extends JPanel implements Scrollable {
        FormCuon(JPanel form) {
            super(new BorderLayout());
            add(form);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return GiaoDienChung.kichThuoc(16);
        }

        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(1, visibleRect.height - GiaoDienChung.kichThuoc(16));
        }

        @Override public boolean getScrollableTracksViewportWidth() { return true; }

        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport v && getPreferredSize().height <= v.getExtentSize().height;
        }
    }

    protected void dong(String nhan, JComponent o) {
        GiaoDienChung.them(form, GiaoDienChung.oNhap(nhan, o));
    }

    protected void themLoc(JComponent o) {
        GiaoDienChung.themBoLoc(loc, o);
    }

    protected void doi(String nhan1, JComponent a, String nhan2, JComponent b) {
        GiaoDienChung.them(form, GiaoDienChung.hang(GiaoDienChung.oNhap(nhan1, a), GiaoDienChung.oNhap(nhan2, b)));
    }

    protected void nutForm() {
        GiaoDienChung.them(form, GiaoDienChung.hang(them, sua));
        GiaoDienChung.them(form, GiaoDienChung.hang(moi, luu));
        GiaoDienChung.them(form, thongBao);
    }

    protected void bao(String t, boolean loi) {
        thongBao.setText("<html>" + t.replace("&", "&amp;").replace("<", "&lt;") + "</html>");
        thongBao.setForeground(loi ? GiaoDienChung.DO : GiaoDienChung.XANH);
    }

    protected void xoaThongBao() {
        thongBao.setText(" ");
        thongBao.setForeground(GiaoDienChung.CHU);
    }

    protected static String chu(Object v) {
        return v == null ? "" : v.toString();
    }

    protected void khoa(boolean sua) {
        // Chuyển giữa xem/thêm/sửa không mang theo kết quả của thao tác trước.
        xoaThongBao();
        dangSua = sua;
        for (Component c : form.getComponents())
            khoaCon(c, sua);
        them.setEnabled(!sua);
        this.sua.setEnabled(!sua && bang.getSelectedRow() >= 0);
        moi.setEnabled(sua);
        luu.setEnabled(sua);
    }

    private void khoaCon(Component c, boolean sua) {
        if (c instanceof JTextField f)
            f.setEditable(sua);
        else if (c instanceof JComboBox<?> || c instanceof JCheckBox)
            c.setEnabled(sua);
        else if (c instanceof JTextArea a)
            a.setEditable(sua);
        else if (c instanceof Container p)
            for (Component con : p.getComponents())
                khoaCon(con, sua);
    }

    protected void ghiNhan() {
        banDau = anhThanhPhan(form);
    }

    protected String anhThanhPhan(Component c) {
        StringBuilder s = new StringBuilder();
        if (c instanceof javax.swing.text.JTextComponent t)
            s.append(t.getText());
        else if (c instanceof JComboBox<?> b)
            s.append(b.getSelectedIndex());
        else if (c instanceof JCheckBox b)
            s.append(b.isSelected());
        else if (c instanceof JList<?> list)
            s.append(java.util.Arrays.toString(list.getSelectedIndices()));
        else if (c instanceof Container p)
            for (Component con : p.getComponents())
                s.append(anhThanhPhan(con)).append('|');
        return s.toString();
    }

    protected boolean boNhap() {
        return !dangSua || banDau.equals(anhThanhPhan(form)) || JOptionPane.showConfirmDialog(this, "Bỏ nội dung chưa lưu?",
                "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public boolean coTheRoiTrang() {
        if (dangXuLy) {
            bao("Đang xử lý giao dịch. Vui lòng chờ kết quả.", true);
            return false;
        }
        return boNhap();
    }

    protected <T> void chay(Callable<T> viec, Consumer<T> xong) {
        if (dangXuLy)
            return;
        xoaThongBao();
        dangXuLy = true;
        Map<Component, Boolean> cu = new IdentityHashMap<>();
        tat(this, cu);
        new SwingWorker<T, Void>() {
            protected T doInBackground() throws Exception {
                return viec.call();
            }

            protected void done() {
                dangXuLy = false;
                cu.forEach(Component::setEnabled);
                try {
                    T ketQua = get();
                    // Xóa cả lời nhắc chờ nếu người dùng thử rời trang lúc đang xử lý.
                    xoaThongBao();
                    xong.accept(ketQua);
                } catch (Exception e) {
                    Throwable g = e;
                    while (g.getCause() != null)
                        g = g.getCause();
                    bao(g.getMessage() == null ? "Không thực hiện được. Kiểm tra kết nối." : g.getMessage(), true);
                }
            }
        }.execute();
    }

    private void tat(Component c, Map<Component, Boolean> cu) {
        cu.put(c, c.isEnabled());
        c.setEnabled(false);
        if (c instanceof Container p)
            for (Component con : p.getComponents())
                tat(con, cu);
    }
}
