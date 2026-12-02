package iuh.se.nhom19.gui;

import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.entity.PhanCong;
import iuh.se.nhom19.utils.ThoiGian;

/** Trình bày các ca đã lọc thành bảy cột và trả lại ca của ô được chọn. */
final class BangLichPhanCong {
    private static final String[] THU = { "T2", "T3", "T4", "T5", "T6", "T7", "CN" };
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");
    private final JTable bang;
    private final DefaultTableModel model;
    private LocalDate ngayXem;

    BangLichPhanCong(JTable bang, DefaultTableModel model, boolean hienNhanVien) {
        this.bang = bang;
        this.model = model;
        PhongCachLichHen.bang(bang, false);
        bang.setShowVerticalLines(true);
        bang.setIntercellSpacing(new Dimension(1, 1));
        bang.setRowHeight(hienNhanVien ? 88 : 62);
        bang.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        bang.setCellSelectionEnabled(true);
        bang.getColumnModel().getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.getTableHeader().setResizingAllowed(false);
        bang.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s,
                    boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setVerticalAlignment(TOP);
                setFont(t.getFont().deriveFont(12f));
                setBorder(BorderFactory.createEmptyBorder(5, 4, 4, 4));
                setBackground(s && v != null ? t.getSelectionBackground()
                        : cotNgayXem(c) ? Color.decode("#F0F8F9") : Color.WHITE);
                setToolTipText(null);
                if (v instanceof PhanCong pc) {
                    var nv = pc.getNhanVien();
                    String gio = pc.getGioBatDau().format(GIO) + "–" + pc.getGioKetThuc().format(GIO);
                    String phong = pc.getPhong() == null ? "Không có phòng" : pc.getMaPhongHienThi();
                    setText("<html>" + (hienNhanVien ? "<b>" + html(nv.getHoTen()) + "</b><br>" : "")
                            + pc.getCaLam() + "<br>" + gio + "<br>" + html(phong) + "</html>");
                    setToolTipText(nv.getMaNV() + " · " + nv.getHoTen() + " · "
                            + nv.getChucVu().getTenHienThi() + " · " + pc.getCaLam() + " · " + gio + " · " + phong);
                } else {
                    setText("");
                }
                return this;
            }
        });
        var renderer = bang.getTableHeader().getDefaultRenderer();
        bang.getTableHeader().setDefaultRenderer((t, v, s, f, r, c) -> {
            JLabel nhan = (JLabel) renderer.getTableCellRendererComponent(t, v, s, f, r, c);
            nhan.setHorizontalAlignment(SwingConstants.CENTER);
            nhan.setBorder(BorderFactory.createEmptyBorder(3, 2, 3, 2));
            if (cotNgayXem(c)) nhan.setBackground(Color.decode("#DFF0F2"));
            return nhan;
        });
    }

    private boolean cotNgayXem(int cot) {
        return ngayXem != null && cot == ngayXem.getDayOfWeek().getValue() - 1;
    }

    void ve(LocalDate ngay, List<PhanCong> cacCa) {
        ngayXem = ngay;
        LocalDate dauTuan = ngay.with(DayOfWeek.MONDAY);
        String[] tieuDe = new String[THU.length];
        List<List<PhanCong>> cacCot = new ArrayList<>();
        for (int i = 0; i < THU.length; i++) {
            LocalDate ngayCot = dauTuan.plusDays(i);
            tieuDe[i] = "<html><center>" + THU[i] + "<br>" + ngayCot.format(NGAY) + "</center></html>";
            cacCot.add(cacCa.stream().filter(pc -> pc.getNgayLam().equals(ngayCot))
                    .sorted(Comparator.comparing(PhanCong::getGioBatDau)
                            .thenComparing(pc -> pc.getNhanVien().getHoTen())).toList());
        }
        int soHang = cacCot.stream().mapToInt(List::size).max().orElse(0);
        Object[][] duLieu = new Object[soHang][THU.length];
        for (int i = 0; i < THU.length; i++)
            for (int r = 0; r < cacCot.get(i).size(); r++)
                duLieu[r][i] = cacCot.get(i).get(r);
        bang.clearSelection();
        model.setDataVector(duLieu, tieuDe);
    }

    void khiChon(Consumer<PhanCong> xuLy) {
        javax.swing.event.ListSelectionListener langNghe = new javax.swing.event.ListSelectionListener() {
            private boolean choChon;

            @Override public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                if (e.getValueIsAdjusting() || choChon) return;
                choChon = true;
                SwingUtilities.invokeLater(() -> {
                    choChon = false;
                    int r = bang.getSelectedRow(), c = bang.getSelectedColumn();
                    xuLy.accept(r >= 0 && c >= 0 ? (PhanCong) bang.getValueAt(r, c) : null);
                });
            }
        };
        bang.getSelectionModel().addListSelectionListener(langNghe);
        bang.getColumnModel().getSelectionModel().addListSelectionListener(langNghe);
    }

    void chon(PhanCong ca) {
        if (ca != null) {
            int i = ca.getNgayLam().getDayOfWeek().getValue() - 1;
            for (int r = 0; r < model.getRowCount(); r++)
                if (model.getValueAt(r, i) instanceof PhanCong pc && Objects.equals(ca.getMaPC(), pc.getMaPC())) {
                    bang.changeSelection(r, i, false, false);
                    return;
                }
        }
        bang.clearSelection();
    }

    static LocalDate batDau(LocalDate ngay, boolean xemTuan) {
        return xemTuan ? ngay.with(DayOfWeek.MONDAY) : ngay;
    }

    static LocalDate ketThuc(LocalDate ngay, boolean xemTuan) {
        return xemTuan ? batDau(ngay, true).plusDays(6) : ngay;
    }

    static boolean trongKhoang(PhanCong ca, LocalDate tu, LocalDate den) {
        return !ca.getNgayLam().isBefore(tu) && !ca.getNgayLam().isAfter(den);
    }

    private static String html(String chu) {
        return chu.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
