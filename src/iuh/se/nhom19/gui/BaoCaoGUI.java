package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.GiaoDienChung.kichThuoc;

import java.awt.*;
import java.math.BigDecimal;
import java.time.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;
import iuh.se.nhom19.bus.BaoCaoBUS;
import iuh.se.nhom19.utils.*;

public class BaoCaoGUI extends JPanel {
    private final BaoCaoBUS bus;
    private final BoChonNgay tu = new BoChonNgay(ThoiGian.homNay().withDayOfMonth(1)), den = new BoChonNgay();
    private final JComboBox<String> kieu = new JComboBox<>(new String[] { "Ngày", "Tháng", "Khoảng thời gian" });
    private final JTabbedPane tab = new JTabbedPane();
    private final DefaultTableModel model = new DefaultTableModel() {
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JPanel soLieu = new JPanel(new GridLayout(1, 4, 12, 0));
    private final JLabel bao = GiaoDienChung.chu(" ", 12, false);
    private final JButton xem = GiaoDienChung.nut("Xem báo cáo", false), xuat = GiaoDienChung.nut("Xuất file", true);
    private List<Object[]> duLieu = new ArrayList<>();
    private boolean dangTai;
    private static final String[][] COT = { { "Ngày", "Hóa đơn đã thu", "Tiền mặt", "Chuyển khoản", "Doanh thu" },
            { "Ngày", "Lượt khám", "Bệnh nhân duy nhất", "Chờ khám", "Đang khám", "Đã khám" },
            { "Mã DV", "Tên dịch vụ", "Đơn vị", "Số lượng thực hiện", "Giá trị dịch vụ" } };

    public BaoCaoGUI(PhienDangNhap phien) {
        this(new BaoCaoBUS(phien));
    }

    BaoCaoGUI(BaoCaoBUS bus) {
        this.bus = bus;
        setLayout(new BorderLayout(0, 14));
        setBackground(GiaoDienChung.NEN);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JPanel dau = GiaoDienChung.doc();
        GiaoDienChung.them(dau, GiaoDienChung.chu("Báo cáo thống kê", 22, true));
        GiaoDienChung.dinhDangTab(tab);
        for (String t : new String[] { "Doanh thu", "Lượt khám", "Dịch vụ" })
            tab.addTab(t, new JPanel());
        tab.setPreferredSize(new Dimension(0, kichThuoc(40)));
        tab.setMinimumSize(new Dimension(0, kichThuoc(40)));
        tab.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(40)));
        GiaoDienChung.them(dau, tab);
        GiaoDienChung.them(dau, GiaoDienChung.hang(GiaoDienChung.oNhap("Kiểu thống kê", kieu),
                GiaoDienChung.oNhap("Từ ngày / ngày trong tháng", tu), GiaoDienChung.oNhap("Đến ngày", den)));
        GiaoDienChung.them(dau, GiaoDienChung.hang(xem, xuat));
        soLieu.setOpaque(false);
        soLieu.setPreferredSize(new Dimension(0, kichThuoc(100)));
        soLieu.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(100)));
        soLieu.setAlignmentX(Component.LEFT_ALIGNMENT);
        dau.add(soLieu);
        add(dau, BorderLayout.NORTH);
        JTable bang = new JTable(model);
        bang.setRowHeight(kichThuoc(38));
        bang.setFillsViewportHeight(true);
        bang.getTableHeader().setReorderingAllowed(false);
        JScrollPane cuon = new JScrollPane(bang);
        cuon.setColumnHeaderView(bang.getTableHeader());
        if (GiaoDienChung.doDayVien() > 1) cuon.setBorder(GiaoDienChung.vien(GiaoDienChung.VIEN));
        add(cuon);
        add(bao, BorderLayout.SOUTH);
        kieu.setSelectedIndex(2);
        kieu.addActionListener(e -> {
            den.setEnabled(kieu.getSelectedIndex() == 2);
            tai();
        });
        tab.addChangeListener(e -> tai());
        tu.addActionListener(e -> tai());
        den.addActionListener(e -> tai());
        xem.addActionListener(e -> tai());
        xuat.addActionListener(e -> xuat());
        xuat.setEnabled(false);
        tai();
    }

    private void tai() {
        if (dangTai)
            return;
        bao.setText(" ");
        LocalDate a = tu.getNgay(), b = den.getNgay();
        if (kieu.getSelectedIndex() == 0)
            b = a;
        if (kieu.getSelectedIndex() == 1) {
            a = a.withDayOfMonth(1);
            b = a.withDayOfMonth(a.lengthOfMonth());
        }
        LocalDate bat = a, ket = b;
        int loai = tab.getSelectedIndex();
        dangTai = true;
        for (Component c : new Component[] { xem, xuat, tab, tu, den, kieu })
            c.setEnabled(false);
        new SwingWorker<List<Object[]>, Void>() {
            protected List<Object[]> doInBackground() throws Exception {
                return bus.layBaoCao(loai, bat, ket);
            }

            protected void done() {
                dangTai = false;
                for (Component c : new Component[] { xem, tab, tu, kieu })
                    c.setEnabled(true);
                den.setEnabled(kieu.getSelectedIndex() == 2);
                try {
                    duLieu = get();
                    model.setColumnIdentifiers(COT[loai]);
                    model.setRowCount(0);
                    BigDecimal tong = BigDecimal.ZERO, tienMat = BigDecimal.ZERO, chuyenKhoan = BigDecimal.ZERO;
                    long so = 0, cho = 0, dang = 0, daKham = 0;
                    long[] luotDV = new long[3];
                    for (Object[] row : duLieu) {
                        Object[] r = row.clone();
                        for (int i = 0; i < r.length; i++) {
                            if (r[i] instanceof BigDecimal tien)
                                r[i] = ThoiGian.tien(tien);
                            else if (r[i] instanceof java.sql.Date ngay)
                                r[i] = ngay.toLocalDate()
                                        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu"));
                        }
                        model.addRow(r);
                        if (loai == 0) {
                            tong = tong.add((BigDecimal) row[4]);
                            tienMat = tienMat.add((BigDecimal) row[2]);
                            chuyenKhoan = chuyenKhoan.add((BigDecimal) row[3]);
                            so += ((Number) row[1]).longValue();
                        } else if (loai == 1) {
                            so += ((Number) row[1]).longValue();
                            cho += ((Number) row[3]).longValue();
                            dang += ((Number) row[4]).longValue();
                            daKham += ((Number) row[5]).longValue();
                        } else {
                            so += ((Number) row[3]).longValue();
                            for (int i = 0; i < 3; i++)
                                if (row[0].equals(String.format("DV%03d", i + 1)))
                                    luotDV[i] = ((Number) row[3]).longValue();
                        }
                    }
                    soLieu.removeAll();
                    if (loai == 0) {
                        card("Doanh thu", ThoiGian.tien(tong));
                        card("Hóa đơn đã thu", String.valueOf(so));
                        card("Tiền mặt", ThoiGian.tien(tienMat));
                        card("Chuyển khoản", ThoiGian.tien(chuyenKhoan));
                    } else if (loai == 1) {
                        card("Đã tiếp nhận", String.valueOf(so));
                        card("Đã khám", String.valueOf(daKham));
                        card("Đang khám", String.valueOf(dang));
                        card("Chờ khám", String.valueOf(cho));
                    } else {
                        card("Lượt dịch vụ", String.valueOf(so));
                        card("Khám răng", String.valueOf(luotDV[0]));
                        card("Lấy cao răng", String.valueOf(luotDV[1]));
                        card("Trám răng", String.valueOf(luotDV[2]));
                    }
                    soLieu.revalidate();
                    soLieu.repaint();
                    bao.setText(" ");
                    xuat.setEnabled(true);
                } catch (Exception e) {
                    duLieu = List.of();
                    model.setRowCount(0);
                    bao.setForeground(GiaoDienChung.DO);
                    bao.setText("Không tải được báo cáo. Kiểm tra khoảng ngày và quyền truy cập.");
                    xuat.setEnabled(false);
                }
            }
        }.execute();
    }

    private void card(String ten, String giaTri) {
        JPanel p = GiaoDienChung.the();
        GiaoDienChung.them(p, GiaoDienChung.chu(ten, 11, false));
        p.add(GiaoDienChung.chu("<html>" + giaTri + "</html>", 16, true));
        soLieu.add(p);
    }

    private String csv(Object o) {
        String s = String.valueOf(o == null ? "" : o);
        if (o instanceof String && (s.startsWith("=") || s.startsWith("+") || s.startsWith("-") || s.startsWith("@")))
            s = "'" + s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private void xuat() {
        JFileChooser chon = new JFileChooser();
        chon.setSelectedFile(new java.io.File("BaoCao_DentaFlow.csv"));
        if (chon.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        Path tep = chon.getSelectedFile().toPath();
        if (Files.exists(tep) && JOptionPane.showConfirmDialog(this, "Ghi đè file đã có?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != 0)
            return;
        StringBuilder s = new StringBuilder("\uFEFF");
        for (int c = 0; c < model.getColumnCount(); c++) {
            if (c > 0)
                s.append(',');
            s.append(csv(model.getColumnName(c)));
        }
        s.append('\n');
        for (Object[] row : duLieu) {
            for (int c = 0; c < row.length; c++) {
                if (c > 0)
                    s.append(',');
                s.append(csv(row[c]));
            }
            s.append('\n');
        }
        try {
            Files.writeString(tep, s, StandardCharsets.UTF_8);
            bao.setForeground(GiaoDienChung.XANH);
            bao.setText("Đã xuất: " + tep.getFileName());
        } catch (java.io.IOException e) {
            bao.setForeground(GiaoDienChung.DO);
            bao.setText("Không ghi được file. Kiểm tra quyền hoặc đóng file đang mở.");
        }
    }

    public boolean coTheRoiTrang() {
        return true;
    }
}
