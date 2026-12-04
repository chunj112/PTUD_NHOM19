package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.GiaoDienChung.kichThuoc;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.table.*;
import iuh.se.nhom19.bus.DashboardBUS;
import iuh.se.nhom19.entity.LichHen;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

public class DashboardGUI extends JPanel {
    private final JLabel loi = GiaoDienChung.chu(" ", 12, false);

    public DashboardGUI(PhienDangNhap phien, Consumer<String> dieuHuong,
            Consumer<TrangThaiLichHen> locLich, Consumer<LichHen> moLich) {
        this(phien.getTaiKhoan().getNhanVien().getChucVu(), new DashboardBUS(phien), dieuHuong, locLich, moLich);
    }

    DashboardGUI(ChucVu role, DashboardBUS bus, Consumer<String> dieuHuong,
            Consumer<TrangThaiLichHen> locLich, Consumer<LichHen> moLich) {
        setLayout(new BorderLayout());
        setBackground(GiaoDienChung.NEN);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JPanel noiDung = GiaoDienChung.doc();
        GiaoDienChung.them(noiDung, GiaoDienChung
                .chu(role == ChucVu.NHAN_VIEN_QUAN_LY ? "Tổng quan phòng khám" : "Dashboard " + role, 22, true));
        JPanel chiSo = new JPanel(new GridLayout(1, 4, 12, 0));
        chiSo.setOpaque(false);
        chiSo.setPreferredSize(new Dimension(0, kichThuoc(112)));
        chiSo.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(112)));
        GiaoDienChung.them(noiDung, chiSo);
        JPanel bangChinh = new JPanel(new BorderLayout(12, 0));
        bangChinh.setOpaque(false);
        GiaoDienChung.them(noiDung, bangChinh);
        JPanel hoatDong = new JPanel(new BorderLayout());
        hoatDong.setOpaque(false);
        GiaoDienChung.them(noiDung, hoatDong);
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        nut.setOpaque(false);
        String dich = role == ChucVu.NHAN_VIEN_QUAN_LY ? "Báo cáo"
                : role == ChucVu.LE_TAN ? TiepNhanLichHenGUI.TEN_TRANG : "Danh sách chờ khám";
        JButton xem = GiaoDienChung.nut("Xem " + dich.toLowerCase(), true);
        xem.addActionListener(e -> dieuHuong.accept(dich));
        nut.add(xem);
        if (role == ChucVu.NHA_SI || role == ChucVu.Y_TA) {
            JButton lich = GiaoDienChung.nut("Xem lịch làm việc", false);
            lich.addActionListener(e -> dieuHuong.accept("Lịch làm việc"));
            nut.add(lich);
        }
        GiaoDienChung.them(noiDung, nut);
        JScrollPane cuon = new JScrollPane(noiDung);
        cuon.setBorder(null);
        cuon.getVerticalScrollBar().setUnitIncrement(20);
        add(cuon);
        add(loi, BorderLayout.SOUTH);
        new SwingWorker<Map<String, Object>, Void>() {
            protected Map<String, Object> doInBackground() throws Exception {
                return bus.tai();
            }

            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Map<String, Object> k = get();
                    String[] nhan = (String[]) k.get("nhan");
                    Object[] gia = (Object[]) k.get("giaTri");
                    IntConsumer moDong = null;
                    if (role == ChucVu.LE_TAN) {
                        Runnable choTiepNhan = () -> locLich.accept(TrangThaiLichHen.CHO_XAC_NHAN);
                        Runnable daTiepNhan = () -> locLich.accept(TrangThaiLichHen.DA_DEN);
                        chiSo.add(nutChiSo(nhan[0], gia[0], "Xem lịch hôm nay chờ tiếp nhận", choTiepNhan));
                        chiSo.add(nutChiSo(nhan[1], gia[1], "Xem lịch hôm nay đã tiếp nhận", daTiepNhan));
                        chiSo.add(nutChiSo(nhan[2], gia[2], "Xem lịch hôm nay đã tiếp nhận", daTiepNhan));
                        chiSo.add(nutChiSo(nhan[3], gia[3], "Mở trang Thu ngân", () -> dieuHuong.accept("Thu ngân")));
                        List<LichHen> lich = (List<LichHen>) k.get("lichHen");
                        moDong = dong -> moLich.accept(lich.get(dong));
                    } else {
                        for (int i = 0; i < 4; i++) {
                            JPanel card = GiaoDienChung.the();
                            GiaoDienChung.them(card, GiaoDienChung.chu(nhan[i], 12, false));
                            card.add(GiaoDienChung.chu(
                                    "<html>" + String.valueOf(gia[i]).replace("&", "&amp;").replace("<", "&lt;")
                                            + "</html>",
                                    i == 0 && role != ChucVu.NHAN_VIEN_QUAN_LY ? 13 : 22, true));
                            chiSo.add(card);
                        }
                    }
                    JPanel bang = bang(
                            role == ChucVu.NHAN_VIEN_QUAN_LY ? "Lịch khám gần nhất"
                                    : role == ChucVu.LE_TAN ? "Lịch hẹn hôm nay" : "Bệnh nhân chờ tiếp theo",
                            (String[]) k.get("cot"), (List<Object[]>) k.get("bang"), moDong);
                    bangChinh.add(bang);
                    if (role == ChucVu.NHAN_VIEN_QUAN_LY) {
                        Object[] trong = (Object[]) k.get("trongNgay");
                        JPanel tinhHinh = GiaoDienChung.the();
                        GiaoDienChung.them(tinhHinh, GiaoDienChung.chu("Tình hình trong ngày", 16, true));
                        for (int i = 0; i < 3; i++) {
                            GiaoDienChung.them(tinhHinh, GiaoDienChung.chu(
                                    new String[] { "Đã tiếp nhận", "Phiếu khám hoàn tất", "Hóa đơn chờ thu" }[i], 12,
                                    false));
                            GiaoDienChung.them(tinhHinh, GiaoDienChung.chu(String.valueOf(trong[i]), 20, true));
                        }
                        tinhHinh.setPreferredSize(new Dimension(235, 0));
                        bangChinh.add(tinhHinh, BorderLayout.EAST);
                        hoatDong.add(
                                bang("Hoạt động hôm nay", new String[] { "Thời gian", "Hoạt động", "Người thực hiện" },
                                        (List<Object[]>) k.get("hoatDong"), null));
                    }
                    noiDung.revalidate();
                    noiDung.repaint();
                } catch (Exception e) {
                    loi.setForeground(GiaoDienChung.DO);
                    loi.setText("Không tải được Dashboard. Kiểm tra kết nối/quyền truy cập.");
                }
            }
        }.execute();
    }

    private JButton nutChiSo(String nhan, Object giaTri, String goiY, Runnable mo) {
        var nut = GiaoDienChung.nut("<html><span style='font-weight:normal'>" + nhan + "</span><br>"
                + "<span style='font-size:22pt'>" + giaTri + "</span></html>", false);
        nut.setHorizontalAlignment(SwingConstants.LEFT);
        nut.setVerticalAlignment(SwingConstants.TOP);
        nut.setToolTipText(goiY);
        nut.getAccessibleContext().setAccessibleName(nhan + ", " + giaTri);
        nut.addActionListener(e -> mo.run());
        return nut;
    }

    private JPanel bang(String ten, String[] cot, List<Object[]> ds, IntConsumer moDong) {
        JPanel p = GiaoDienChung.the();
        p.setLayout(new BorderLayout(0, 8));
        p.add(GiaoDienChung.chu(ten, 16, true), BorderLayout.NORTH);
        DefaultTableModel m = new DefaultTableModel(cot, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Object[] row : ds)
            m.addRow(row);
        JTable t = new JTable(m);
        t.setRowHeight(kichThuoc(38));
        t.setCellSelectionEnabled(false);
        t.setRowSelectionAllowed(moDong != null);
        t.setFocusable(moDong != null);
        if (moDong != null) ganMoLich(t, moDong);
        t.getTableHeader().setReorderingAllowed(false);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable b, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(b, v, s, f, r, c);
                setForeground(v instanceof TrangThaiKham||v instanceof TrangThaiLichHen
                        ?GiaoDienChung.mauTrangThai(v):GiaoDienChung.CHU);
                return this;
            }
        });
        JScrollPane cuon = new JScrollPane(t);
        cuon.setColumnHeaderView(t.getTableHeader());
        if (GiaoDienChung.doDayVien() > 1) cuon.setBorder(GiaoDienChung.vien(GiaoDienChung.VIEN));
        cuon.setPreferredSize(new Dimension(650, kichThuoc(Math.min(290, Math.max(135, ds.size() * 38 + 35)))));
        p.add(cuon);
        return p;
    }

    private void ganMoLich(JTable bang, IntConsumer moDong) {
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bang.setToolTipText("Bấm một dòng để xem chi tiết lịch hẹn");
        bang.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int dong = bang.rowAtPoint(e.getPoint());
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1 && dong >= 0)
                    moDong.accept(bang.convertRowIndexToModel(dong));
            }
        });
        bang.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke("ENTER"), "moLichHen");
        bang.getActionMap().put("moLichHen", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                int dong = bang.getSelectedRow();
                if (dong >= 0) moDong.accept(bang.convertRowIndexToModel(dong));
            }
        });
    }
}
