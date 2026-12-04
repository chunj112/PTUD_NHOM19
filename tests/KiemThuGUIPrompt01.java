import java.awt.event.FocusEvent;
import java.io.PrintStream;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import javax.swing.*;

import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.ThongTinBenhNhan;
import iuh.se.nhom19.gui.*;
import iuh.se.nhom19.utils.ThoiGian;

/** Kiểm tra sự kiện Swing và phản hồi chậm bằng BUS giả lập, không ghi SQL. */
public class KiemThuGUIPrompt01 {
    private static int soKiemTra;

    private static void can(boolean dung, String ten) {
        if (!dung) throw new AssertionError(ten);
        System.out.println("PASS " + (++soKiemTra) + " - " + ten);
    }

    private static Field truong(Object o, String ten) throws Exception {
        Class<?> lop = o.getClass();
        while (lop != null) {
            try {
                Field f = lop.getDeclaredField(ten);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException loi) { lop = lop.getSuperclass(); }
        }
        throw new NoSuchFieldException(ten);
    }

    private static Object doc(Object o, String ten) {
        try { return truong(o, ten).get(o); }
        catch (Exception loi) { throw new RuntimeException(loi); }
    }

    private static void gan(Object o, String ten, Object v) throws Exception { truong(o, ten).set(o, v); }
    private static JTextField oNhap(Object o, String ten) { return (JTextField) doc(o, ten); }
    private static JButton nut(Object o, String ten) { return (JButton) doc(o, ten); }

    private static void goi(Object o, String ten, Class<?>[] kieu, Object... giaTri) throws Exception {
        Class<?> lop=o.getClass();
        Method m=null;
        while(lop!=null) {
            try { m=lop.getDeclaredMethod(ten,kieu); break; }
            catch(NoSuchMethodException e) { lop=lop.getSuperclass(); }
        }
        if(m==null) throw new NoSuchMethodException(ten);
        m.setAccessible(true);
        m.invoke(o, giaTri);
    }

    private static void edt(Runnable viec) throws Exception { SwingUtilities.invokeAndWait(viec); }

    private static void doi(BooleanSupplier xong) throws Exception {
        long hetHan = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < hetHan) {
            boolean[] k = {false};
            edt(() -> k[0] = xong.getAsBoolean());
            if (k[0]) return;
            Thread.sleep(20);
        }
        throw new AssertionError("Hết thời gian đợi SwingWorker");
    }

    private static BenhNhan benhNhan() {
        BenhNhan b = new BenhNhan();
        b.setMaBN("BN26110001"); b.setHoTen("Bệnh nhân xem trước");
        b.setSoDienThoai("0900000011"); b.setNgaySinh(LocalDate.of(2000, 1, 1));
        b.setDiaChi("Địa chỉ xem trước");
        return b;
    }

    private static class NguonHoSo extends HoSoBenhNhanBUS {
        final AtomicInteger soLan = new AtomicInteger();
        volatile CountDownLatch cho;
        NguonHoSo() { super(null); }
        @Override public List<ThongTinBenhNhan> timDanhSachLeTan(String tu, Boolean coBenhAn) {
            soLan.incrementAndGet();
            if (cho != null) {
                try { cho.await(5, TimeUnit.SECONDS); }
                catch (InterruptedException loi) { Thread.currentThread().interrupt(); }
            }
            if (tu.equals("09")) {
                BenhNhan khac = benhNhan();
                khac.setMaBN("BN-KHAC");
                khac.setSoDienThoai("0910000012");
                return List.of(new ThongTinBenhNhan(benhNhan(), null), new ThongTinBenhNhan(khac, null));
            }
            BenhNhan b = benhNhan();
            return b.getSoDienThoai().contains(tu) || b.getMaBN().contains(tu) || b.getHoTen().contains(tu)
                    ? List.of(new ThongTinBenhNhan(b, null)) : List.of();
        }
        @Override public List<Object[]> layLichSu(String ma) { return List.of(); }
    }

    private static void hoSo() throws Exception {
        HoSoBenhNhanGUI[] g = new HoSoBenhNhanGUI[1];
        NguonHoSo bus = new NguonHoSo();
        edt(() -> g[0] = new HoSoBenhNhanGUI(null));
        gan(g[0], "bus", bus);
        JTable bang = (JTable) doc(g[0], "bang");
        JTextField tim = oNhap(g[0], "tim");
        edt(() -> {
            can(bang.getRowCount() == 0 && bus.soLan.get() == 0, "C-GUI1 Mở trang không truy vấn toàn bộ");
            tim.setText("09");
        });
        doi(() -> bang.getRowCount() == 2);
        edt(() -> {
            can(bang.getValueAt(0, 2).toString().startsWith("09") && bang.getValueAt(1, 2).toString().startsWith("09"),
                    "C-GUI2b Gõ 09 tự hiện các hồ sơ đúng đầu số");
            tim.setText("0900000011"); tim.postActionEvent();
        });
        doi(() -> bang.getRowCount() == 1);
        edt(() -> {
            bang.setRowSelectionInterval(0, 0);
            can(oNhap(g[0], "ten").getText().equals("Bệnh nhân xem trước"), "C-GUI3 Chọn đúng thông tin tìm thấy");
            nut(g[0], "sua").doClick(0);
            JTextField sdt = oNhap(g[0], "sdt");
            sdt.selectAll();
            sdt.replaceSelection("090-12");
            can(sdt.getText().equals("0900000011"), "C-GUI2 Ô sửa SĐT giữ số hiện có khi dán sai ký tự");
            sdt.setText("01234567890");
            can(sdt.getText().equals("0123456789"), "C-GUI2a Ô sửa SĐT bỏ phần dư khi dán");
            sdt.setText("0900000011");
            nut(g[0], "moi").doClick(0);
            tim.setText("");
            can(bang.getRowCount() == 0 && oNhap(g[0], "ten").getText().isEmpty(), "C-GUI4 Xóa ô tìm xóa kết quả ngay");
            tim.setText("0900000099"); tim.postActionEvent();
        });
        doi(() -> ((JLabel) doc(g[0], "ketQuaTim")).getText().contains("Không tìm thấy"));
        edt(() -> can(bang.getRowCount() == 0, "C-GUI5 SĐT chưa tồn tại trả bảng trống"));
        bus.cho = new CountDownLatch(1);
        edt(() -> { tim.setText("0900000011"); tim.postActionEvent(); });
        doi(() -> bus.soLan.get() == 4);
        edt(() -> tim.setText(""));
        bus.cho.countDown();
        Thread.sleep(100);
        edt(() -> can(bang.getRowCount() == 0 && doc(g[0], "chon") == null, "C-GUI6 Phản hồi chậm không khôi phục hồ sơ đã bỏ"));
        edt(() -> tim.setText("1"));
        doi(() -> bang.getRowCount() == 1);
        edt(() -> can(bang.getValueAt(0,2).equals("0900000011"), "C-GUI7 Một chữ số ở cuối SĐT cũng có gợi ý"));
        for (String tu : List.of("BN26110001", "Bệnh nhân xem trước")) {
            edt(() -> tim.setText(tu));
            doi(() -> bang.getRowCount() == 1);
            edt(() -> can(bang.getValueAt(0, 0).equals("BN26110001"), "C-GUI8 Tìm bệnh nhân theo " + tu));
        }
    }

    private static class NguonLich extends TiepNhanBUS {
        final PhanCong ca = new PhanCong();
        final AtomicInteger soLanLuu = new AtomicInteger();
        final List<LichHen> lich = new CopyOnWriteArrayList<>();
        volatile CountDownLatch choLuu = new CountDownLatch(0), choHoSo = new CountDownLatch(0);
        volatile boolean loiLuu;
        NguonLich() {
            super(null);
            NhanVien ns = new NhanVien(); ns.setMaNV("NV003"); ns.setHoTen("Nha sĩ xem trước");
            PhongKham p = new PhongKham(); p.setMaPhong("PK001");
            ca.setMaPC("CA-XEM-TRUOC"); ca.setNhanVien(ns); ca.setPhong(p);
            ca.setNgayLam(ThoiGian.homNay().plusDays(1)); ca.setCaLam(CaLam.CHIEU);
            ca.setGioBatDau(LocalTime.of(18, 0)); ca.setGioKetThuc(LocalTime.of(23, 0));
        }
        @Override public List<PhanCong> layCa(LocalDate ngay) { return List.of(ca); }
        @Override public List<LichHen> layLich(LocalDate tu, LocalDate den) { return new ArrayList<>(lich); }
        @Override public List<LichHen> layLich(LocalDate tu, LocalDate den, boolean huy) { return new ArrayList<>(lich); }
        @Override public String luuLich(LichHen h, String maCa, Integer phutDaXacNhan) throws SQLException {
            soLanLuu.incrementAndGet();
            try { choLuu.await(5, TimeUnit.SECONDS); }
            catch (InterruptedException loi) { Thread.currentThread().interrupt(); }
            if (loiLuu) throw new SQLException("Lỗi kết nối xem trước");
            h.setMaLH("LH-XEM-TRUOC"); h.setNhaSi(ca.getNhanVien());
            h.setMaPhong("PK001"); h.setGioKetThuc(h.getGioBatDau().plusMinutes(15));
            h.setTrangThai(TrangThaiLichHen.CHO_XAC_NHAN); lich.add(h);
            return h.getMaLH();
        }
        @Override public List<HoSoTraCuu> traCuuHoSo(String ma, String sdt) {
            try { choHoSo.await(5, TimeUnit.SECONDS); }
            catch (InterruptedException loi) { Thread.currentThread().interrupt(); }
            return "0900000011".equals(sdt) ? List.of(new HoSoTraCuu(benhNhan(), true)) : List.of();
        }
    }

    private static void dienLich(TiepNhanLichHenGUI gui, NguonLich bus) throws Exception {
        edt(() -> nut(gui, "btnThem").doClick(0));
        doi(() -> ((JComboBox<?>) doc(gui, "cboCa")).getItemCount() > 1);
        edt(() -> {
            JTextField so = oNhap(gui, "txtSDT");
            so.setText("0900000099");
            var e = new FocusEvent(so, FocusEvent.FOCUS_LOST, false, oNhap(gui, "txtHoTen"));
            for (var listener : so.getFocusListeners()) listener.focusLost(e);
        });
        doi(() -> oNhap(gui, "txtHoTen").isEditable());
        edt(() -> {
            oNhap(gui, "txtHoTen").setText("Khách mới");
            oNhap(gui, "txtLyDo").setText("Khám");
            @SuppressWarnings("unchecked")
            DefaultListModel<DichVuLichHen> ds = (DefaultListModel<DichVuLichHen>) doc(gui, "dichVuChon");
            ds.addElement(new DichVuLichHen("DV001", "Khám răng", 15));
            ((JComboBox<?>) doc(gui, "cboCa")).setSelectedIndex(1);
            ((JComboBox<?>) doc(gui, "cboNhaSi")).setSelectedIndex(1);
        });
    }

    private static void formSach(TiepNhanLichHenGUI gui) {
        for (String ten : List.of("txtHoTen", "txtSDT", "txtLyDo", "txtPhong", "txtKetThuc", "txtNgaySinh", "txtDiaChi"))
            if (!oNhap(gui, ten).getText().isEmpty()) throw new AssertionError("Ô cũ còn dữ liệu " + ten);
        can(((BoChonNgay) doc(gui, "txtNgay")).getNgay() == null
                && ((DefaultListModel<?>) doc(gui, "dichVuChon")).isEmpty()
                && ((JComboBox<?>) doc(gui, "cboGio")).getItemCount() == 0
                && doc(gui, "lichDangChon") == null, "B-GUI Form sạch và bỏ chọn lịch/giờ/dịch vụ");
    }

    private static void lichHen() throws Exception {
        TiepNhanLichHenGUI[] g = new TiepNhanLichHenGUI[1];
        NguonLich bus = new NguonLich();
        edt(() -> g[0] = new TiepNhanLichHenGUI(null) {
            @Override protected boolean xacNhan(String cauHoi) { return true; }
        });
        gan(g[0], "bus", bus);
        String ngayXem = oNhap(g[0], "txtNgayXem").getText();
        dienLich(g[0], bus);
        bus.choLuu = new CountDownLatch(1);
        edt(() -> { nut(g[0], "btnLuu").doClick(0); nut(g[0], "btnLuu").doClick(0); });
        doi(() -> bus.soLanLuu.get() == 1);
        edt(() -> can(!oNhap(g[0], "txtHoTen").isEditable() && !nut(g[0], "btnLuu").isEnabled(),
                "B-GUI1 Chặn ghi hai lần và khóa form lúc chờ"));
        bus.choLuu.countDown();
        doi(() -> !((Boolean) doc(g[0], "dangGhi")) && oNhap(g[0], "txtHoTen").getText().isEmpty());
        edt(() -> {
            formSach(g[0]);
            can(ngayXem.equals(oNhap(g[0], "txtNgayXem").getText()) && nut(g[0], "btnThem").isEnabled(),
                    "B-GUI2 Giữ ngày điều hướng, sẵn sàng thêm mới");
        });
        dienLich(g[0], bus);
        bus.loiLuu = true;
        edt(() -> nut(g[0], "btnLuu").doClick(0));
        doi(() -> bus.soLanLuu.get() == 2 && !((Boolean) doc(g[0], "dangGhi")));
        edt(() -> can(oNhap(g[0], "txtHoTen").getText().equals("Khách mới")
                && oNhap(g[0], "txtHoTen").isEditable() && nut(g[0], "btnLuu").isEnabled(),
                "B-GUI3 Lỗi SQL giữ form và khôi phục nút Lưu"));
        edt(() -> {
            try {
                goi(g[0], "moTiepNhan", new Class<?>[] { boolean.class }, true);
                bus.choHoSo = new CountDownLatch(1);
                oNhap(g[0], "txtSDT").setText("0900000011");
                goi(g[0], "xoaFormLich", new Class<?>[0]);
                formSach(g[0]);
            } catch (Exception loi) { throw new RuntimeException(loi); }
        });
        bus.choHoSo.countDown();
        Thread.sleep(100);
        edt(() -> formSach(g[0]));
        edt(() -> {
            for (TrangThaiLichHen tt : TrangThaiLichHen.values()) {
                LichHen h = new LichHen(); h.setTrangThai(tt); h.setSoDienThoai("0900000011");
                h.setMaLH("LH-" + tt.name()); h.setHoTen("Khách xem trước"); h.setMaPC(bus.ca.getMaPC());
                h.setNhaSi(bus.ca.getNhanVien()); h.setNgayHen(bus.ca.getNgayLam()); h.setGioBatDau(LocalTime.of(19, 0));
                h.setGioKetThuc(LocalTime.of(19, 15));
                bus.lich.add(h);
            }
            try {
                gan(g[0], "lichTrongTuan", bus.lich);
                goi(g[0], "dienLichTuan", new Class<?>[0]);
                JTable tuan = (JTable) doc(g[0], "tblTuan");
                int cot = bus.ca.getNgayLam().getDayOfWeek().getValue() - 1;
                for (int r = 0; r < tuan.getRowCount(); r++)
                    can(((LichHen) tuan.getValueAt(r, cot)).getTrangThai().conChoTiepNhan(),
                            "A-GUI Mặc định lịch tuần chỉ hiện đang chờ");
                ((JComboBox<?>) doc(g[0], "cboLocTrangThai")).setSelectedIndex(2);
                can(tuan.getValueAt(0, cot) instanceof LichHen h && h.getTrangThai() == TrangThaiLichHen.DA_HUY,
                        "A-GUI Lọc lịch đã hủy");
                gan(g[0], "danhSach", new ArrayList<>(bus.lich));
                gan(g[0], "dangDienDuLieu", true);
                var bangNgay = (javax.swing.table.DefaultTableModel) doc(g[0], "bangNgay");
                ((JTable) doc(g[0], "tblNgay")).setRowSorter(null);
                bangNgay.setRowCount(0);
                for (LichHen h : bus.lich)
                    bangNgay.addRow(new Object[] { h.getGioBatDau(), h.getHoTen(), h.getSoDienThoai(),
                            h.getNhaSi().getHoTen(), h.getMaPhong(), h.getTrangThai() });
                gan(g[0], "dangDienDuLieu", false);
                goi(g[0], "locDanhSach", new Class<?>[0]);
                JTable ngay = (JTable) doc(g[0], "tblNgay");
                can(ngay.getRowCount() == 1, "A-GUI Lịch ngày lọc đã hủy");
                ngay.setRowSelectionInterval(0, 0);
                can(!nut(g[0], "btnHuy").isVisible() && !nut(g[0], "btnTiepNhan").isEnabled()
                        && !nut(g[0], "btnSua").isEnabled(), "A-GUI Lịch hủy chỉ xem và ẩn nút Hủy");
                ((JComboBox<?>) doc(g[0], "cboLocTrangThai")).setSelectedIndex(0);
                can(ngay.getRowCount() == 3, "A-GUI Lịch ngày chỉ hiện đang chờ (rows=" + ngay.getRowCount()
                        + ",model=" + ngay.getModel().getRowCount() + ",state="
                        + ((JComboBox<?>) doc(g[0], "cboLocTrangThai")).getSelectedIndex() + ")");
            } catch (Exception loi) { throw new RuntimeException(loi); }
        });
    }

    public static void main(String[] a) throws Exception {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        hoSo();
        lichHen();
        System.exit(0);
    }
}
