package iuh.se.nhom19.gui;

import java.awt.Component;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/** Bảng danh mục có cột cuối dùng để lưu trạng thái áp dụng. */
final class MoHinhBangTrangThai extends DefaultTableModel {
    static final String DANG_AP_DUNG = "Đang áp dụng", NGUNG_AP_DUNG = "Ngừng áp dụng";
    private final int cotTrangThai;
    private ManHinhGUI manHinh;
    private BiConsumer<Integer, Boolean> luuTrangThai;
    private IntFunction<String> lyDoKhoa;

    MoHinhBangTrangThai(String... cot) {
        super(cot, 0);
        cotTrangThai = cot.length - 1;
    }

    void gan(ManHinhGUI manHinh, BiConsumer<Integer, Boolean> luuTrangThai, IntFunction<String> lyDoKhoa) {
        this.manHinh = manHinh;
        this.luuTrangThai = luuTrangThai;
        this.lyDoKhoa = lyDoKhoa;
        JTable bang = manHinh.bang;
        var cot = bang.getColumnModel().getColumn(cotTrangThai);
        var tieuDe = bang.getTableHeader().getDefaultRenderer();
        cot.setHeaderRenderer((t, v, s, f, r, c) -> {
            Component nhan = tieuDe.getTableCellRendererComponent(t, v, s, f, r, c);
            if (nhan instanceof JLabel chu) chu.setHorizontalAlignment(SwingConstants.CENTER);
            return nhan;
        });
        cot.setCellRenderer(new OTrangThai());
        int rong = bang.getFontMetrics(bang.getFont()).stringWidth(NGUNG_AP_DUNG) + GiaoDienChung.kichThuoc(36);
        cot.setMinWidth(rong);
        cot.setPreferredWidth(rong);
    }

    @Override public Class<?> getColumnClass(int cot) {
        return cot == cotTrangThai ? Boolean.class : super.getColumnClass(cot);
    }

    @Override public boolean isCellEditable(int dong, int cot) {
        return cot == cotTrangThai && manHinh != null && !manHinh.dangSua && !manHinh.dangXuLy
                && lyDoKhoa.apply(dong) == null;
    }

    @Override public void setValueAt(Object giaTri, int dong, int cot) {
        if (giaTri instanceof Boolean apDung && isCellEditable(dong, cot) && !apDung.equals(getValueAt(dong, cot)))
            luuTrangThai.accept(dong, apDung);
    }

    void ghiTrangThai(int dong, boolean apDung) {
        super.setValueAt(apDung, dong, cotTrangThai);
    }

    private final class OTrangThai extends JCheckBox implements TableCellRenderer {
        OTrangThai() {
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override public Component getTableCellRendererComponent(JTable bang, Object giaTri, boolean duocChon,
                boolean coFocus, int dong, int cot) {
            boolean apDung = Boolean.TRUE.equals(giaTri);
            String trangThai = apDung ? DANG_AP_DUNG : NGUNG_AP_DUNG;
            setSelected(apDung);
            setText(trangThai);
            setFont(bang.getFont());
            setBackground(duocChon ? bang.getSelectionBackground() : bang.getBackground());
            setForeground(GiaoDienChung.mauTrangThai(trangThai));
            setEnabled(bang.isCellEditable(dong, cot));
            setToolTipText(isEnabled() ? "Bấm để đổi trạng thái và lưu ngay."
                    : lyDoKhoa.apply(bang.convertRowIndexToModel(dong)));
            return this;
        }
    }
}
