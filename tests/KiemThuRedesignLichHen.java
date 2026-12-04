package iuh.se.nhom19.gui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent;
import java.awt.event.InputMethodEvent;
import java.awt.im.InputContext;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.PrintStream;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.SQLException;
import java.text.AttributedString;
import java.time.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.DefaultEditorKit;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.ui.FlatButtonUI;
import iuh.se.nhom19.bus.DichVuBUS;
import iuh.se.nhom19.bus.DashboardBUS;
import iuh.se.nhom19.bus.BaoCaoBUS;
import iuh.se.nhom19.bus.GoiDieuTriBUS;
import iuh.se.nhom19.bus.HoSoBenhNhanBUS;
import iuh.se.nhom19.bus.TiepNhanBUS;
import iuh.se.nhom19.bus.PhanCongBUS;
import iuh.se.nhom19.bus.NhanSuBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.DeXuatTaiKham;
import iuh.se.nhom19.entity.record.GoiDieuTri;
import iuh.se.nhom19.entity.record.ThongTinBenhNhan;
import iuh.se.nhom19.entity.record.ThongTinNhanSu;
import iuh.se.nhom19.utils.ThoiGian;

/** GUI fixture outside src: never connects to SQL Server or writes real appointments. */
public class KiemThuRedesignLichHen {
    private static int dem;
    static boolean auto=true;
    static final Path OUT=Path.of("build-kiem-tra/redesign");
    static void ok(boolean b,String ten){if(!b)throw new AssertionError(ten);System.out.println("PASS "+(++dem)+" "+ten);}
    static Field field(Object o,String ten)throws Exception{Class<?> c=o.getClass();while(c!=null){try{var f=c.getDeclaredField(ten);f.setAccessible(true);return f;}catch(NoSuchFieldException e){c=c.getSuperclass();}}throw new NoSuchFieldException(ten);}
    static Object get(Object o,String ten){try{return field(o,ten).get(o);}catch(Exception e){throw new RuntimeException(e);}}
    static void call(Object o,String ten)throws Exception{Class<?> c=o.getClass();while(c!=null){try{var m=c.getDeclaredMethod(ten);m.setAccessible(true);m.invoke(o);return;}catch(NoSuchMethodException e){c=c.getSuperclass();}}throw new NoSuchMethodException(ten);}
    static JButton button(Object g,String ten){return (JButton)get(g,ten);}
    static JTextField text(Object g,String ten){return (JTextField)get(g,ten);}
    static <T> T edt(Callable<T> f)throws Exception{Object[] r=new Object[1];SwingUtilities.invokeAndWait(()->{try{r[0]=f.call();}catch(Exception e){throw new RuntimeException(e);}});@SuppressWarnings("unchecked") T t=(T)r[0];return t;}
    static void waitFor(BooleanSupplier f)throws Exception {
        long end = System.nanoTime()+10_000_000_000L;
        while (!edt(f::getAsBoolean)) {
            if (System.nanoTime()>end)
                throw new AssertionError("Worker timeout");
            Thread.sleep(30);
        }
    }
    static List<Component> children(Component c){var list=new ArrayList<Component>();list.add(c);if(c instanceof Container p)for(var x:p.getComponents())list.addAll(children(x));return list;}
    static void layout(Component c){if(c instanceof Container p){p.doLayout();for(var x:p.getComponents())layout(x);}}

    static class Fixture extends TiepNhanBUS {
        final List<LichHen> lich=new ArrayList<>();final List<DichVu> dichVu=new ArrayList<>();
        final List<GoiDieuTri> goiDieuTri = new ArrayList<>();
        volatile int tra,luu,tiepNhan;
        volatile boolean loi;
        volatile boolean loiTra;
        volatile long tre;
        volatile boolean doiThoiLuong;
        volatile String maGhi, maTiepNhan, maBenhNhanTiepNhan, maDaTra;
        Fixture(){super(null);String[] ten={"Khám răng","Lấy cao răng","Trám răng"};int[] phut={15,30,30};
            for(int i=0;i<3;i++){DichVu d=new DichVu();d.setMaDV("DV00"+(i+1));d.setTenDV(ten[i]);d.setDonGia(new java.math.BigDecimal((i+1)*150000));d.setThoiGianThucHien(phut[i]);d.setDangApDung(true);dichVu.add(d);}
            goiDieuTri.add(new GoiDieuTri("GOI01", "Vệ sinh định kỳ", null, null, true,
                    List.of(dichVu.get(0), dichVu.get(1))));
            goiDieuTri.add(new GoiDieuTri("GOI02", "Khám và trám răng", null, null, true,
                    List.of(dichVu.get(0), dichVu.get(2))));
            for(int i=0;i<5;i++){LichHen h=new LichHen();h.setMaLH("LH-QA-"+i);h.setHoTen("Khách kiểm thử "+(i+1));h.setSoDienThoai("090000000"+i);h.setNgayHen(ThoiGian.homNay());h.setGioBatDau(LocalTime.of(8+i,0));h.setGioKetThuc(h.getGioBatDau().plusMinutes(i==1?45:30));h.setMaPC("PC-QA");h.setMaPhong("PK001");NhanVien nv=new NhanVien();nv.setMaNV("NV003");nv.setHoTen("Nha sĩ kiểm thử");h.setNhaSi(nv);h.setLyDoKham("Kiểm thử giao diện");h.setTrangThai(i==4?TrangThaiLichHen.DA_HUY:i==3?TrangThaiLichHen.DA_DEN:TrangThaiLichHen.CHO_XAC_NHAN);h.setDichVuDuKien(List.of(new DichVuLichHen("DV001","Khám răng",15)));lich.add(h);}
        }
        @Override public List<LichHen> layLich(LocalDate tu,LocalDate den,boolean huy){return lich.stream().filter(h->!h.getNgayHen().isBefore(tu)&&!h.getNgayHen().isAfter(den)&&(huy||h.getTrangThai()!=TrangThaiLichHen.DA_HUY)).toList();}
        @Override public List<LichHen> layLich(LocalDate tu,LocalDate den){return layLich(tu,den,false);}
        @Override public List<DichVu> layDichVuDatLich(){return new ArrayList<>(dichVu);}
        @Override public List<GoiDieuTri> layGoiDieuTriDatLich(){return List.copyOf(goiDieuTri);}
        @Override public List<PhanCong> layCa(LocalDate ngay) {
            var nv = new NhanVien(); nv.setMaNV("NV003"); nv.setHoTen("Nha sĩ kiểm thử");
            var room = new PhongKham("PK001", "Phòng kiểm thử", true);
            // Tiếp nhận không hẹn kiểm tra giờ thực. Ca hôm nay của fixture bao trọn ngày để bài test ổn định.
            boolean homNay = ngay.equals(ThoiGian.homNay());
            return List.of(new PhanCong("PC-QA", nv, room, ngay,
                    homNay ? LocalTime.MIDNIGHT : CaLam.CHIEU.getGioSomNhat(),
                    homNay ? LocalTime.of(23, 59, 59) : CaLam.CHIEU.getGioMuonNhat(), CaLam.CHIEU, ""));
        }
        private BenhNhan benhNhan(String ma, String ten, String so) {
            var b = new BenhNhan();
            b.setMaBN(ma); b.setHoTen(ten); b.setSoDienThoai(so); b.setNgaySinh(LocalDate.of(2000,1,1));
            b.setDiaChi("Địa chỉ kiểm thử");
            return b;
        }
        @Override public List<HoSoTraCuu> traCuuHoSo(String ma, String so) throws SQLException {
            tra++;
            maDaTra = ma;
            if (loiTra) throw new SQLException("Lỗi tra cứu kiểm thử");
            return switch (so) {
                case "0900000000" -> List.of(new HoSoTraCuu(benhNhan("BN-QA", "Khách kiểm thử 1", so), true));
                case "0900000001" -> List.of(new HoSoTraCuu(benhNhan("BN-TIEP", "Khách kiểm thử 2", so), false));
                case "0900000002" -> List.of(new HoSoTraCuu(benhNhan("BN-A", "Người thứ nhất", so), true),
                        new HoSoTraCuu(benhNhan("BN-B", "Người thứ hai", so), false));
                default -> List.of();
            };
        }
        @Override public String luuLich(LichHen h, String ca, Integer phutDaXacNhan) throws SQLException {
            luu++;
            maGhi = h.getMaLH();
            try { Thread.sleep(tre); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            if (loi)
                throw new SQLException("Lỗi kết nối kiểm thử");
            if (doiThoiLuong) {
                var ds = new ArrayList<>(h.getDichVuDuKien());
                var dv = ds.getFirst();
                ds.set(0, new DichVuLichHen(dv.getDichVu(), dv.getTenDV(), dv.getThoiLuong() + 10));
                throw new ThoiLuongLichHenDaDoi(phutDaXacNhan, phutDaXacNhan + 10, ds);
            }
            if (maGhi == null)
                h.setMaLH("LH-QA-NEW-" + luu);
            else
                lich.removeIf(goc -> goc.getMaLH().equals(maGhi));
            h.setGioKetThuc(h.getGioBatDau().plusMinutes(iuh.se.nhom19.utils.QuyTacDatLich.tongPhut(h.getDichVuDuKien())));
            h.setNhaSi(layCa(h.getNgayHen()).get(0).getNhanVien());
            h.setMaPhong("PK001");
            h.setMaPC(ca);
            h.setTrangThai(TrangThaiLichHen.CHO_XAC_NHAN);
            lich.add(h);
            return h.getMaLH();
        }
        @Override public PhieuKham tiepNhan(String ma,String ca,BenhNhan b,String lyDo)throws SQLException {
            tiepNhan++;
            maTiepNhan = ma;
            maBenhNhanTiepNhan = b.getMaBN();
            if (loi)
                throw new SQLException("Lỗi tiếp nhận kiểm thử");
            for (var h : lich)
                if (h.getMaLH().equals(ma))
                    h.setTrangThai(TrangThaiLichHen.DA_DEN);
            var p = new PhieuKham();
            p.setMaPhieuKham("PK-QA");
            p.setSoThuTu(20);
            return p;
        }
        @Override public void huyLich(String ma){lich.stream().filter(h->h.getMaLH().equals(ma)).forEach(h->h.setTrangThai(TrangThaiLichHen.DA_HUY));}
    }

    static TiepNhanLichHenGUI page(Fixture f){return new TiepNhanLichHenGUI(null,f){@Override protected boolean xacNhan(String q){return auto||super.xacNhan(q);}};}

    static void roiOSDT(TiepNhanLichHenGUI p) {
        JTextField o = text(p, "txtSDT");
        var e = new FocusEvent(o, FocusEvent.FOCUS_LOST, false, text(p, "txtHoTen"));
        for (var listener : o.getFocusListeners()) listener.focusLost(e);
    }

    static void goBangBoGo(JTextField o, String vanBan, int soKyTuDaChot) {
        o.dispatchEvent(new InputMethodEvent(o, InputMethodEvent.INPUT_METHOD_TEXT_CHANGED,
                new AttributedString(vanBan).getIterator(), soKyTuDaChot, null, null));
    }

    static void gioiHanNhapSDT() throws Exception {
        var p = edt(() -> page(new Fixture()));
        edt(() -> {
            button(p, "btnThem").doClick(0);
            JTextField so = text(p, "txtSDT");
            so.replaceSelection("09");
            so.replaceSelection("a");
            so.replaceSelection("+12-34");
            ok("09".equals(so.getText()), "Ô SĐT chặn ký tự ngoài số khi gõ hoặc dán");
            so.replaceSelection("123456789");
            ok("0912345678".equals(so.getText()), "Nhập nhiều số chỉ bỏ phần dư, giữ đủ 10 chữ số");
            so.replaceSelection("9");
            so.setCaretPosition(3);
            so.replaceSelection("9");
            ok("0912345678".equals(so.getText()), "Số thứ 11 bị bỏ dù nhập ở cuối hay giữa dãy");
            so.selectAll();
            so.replaceSelection("09123456789");
            ok("0912345678".equals(so.getText()), "Thao tác không hợp lệ giữ nguyên số đang chọn");
            goBangBoGo(so, "a", 0);
            ok("0912345678".equals(so.getText()), "Bộ gõ không làm mất các chữ số đang chọn");
            so.select(2, 4);
            so.replaceSelection("88");
            ok("0988345678".equals(so.getText()), "Ô SĐT nhận đủ 10 số và cho thay phần đang chọn");
            so.select(8, 10);
            so.replaceSelection("");
            ok("09883456".equals(so.getText()), "Ô SĐT vẫn xóa được các chữ số");
            goBangBoGo(so, "789", 3);
            ok("0988345678".equals(so.getText()), "Ô SĐT nhận phần chữ số còn vừa và bỏ số dư từ bộ gõ");
            so.selectAll();
            goBangBoGo(so, "091", 0);
            goBangBoGo(so, "09123456789", 0);
            ok("0912345678".equals(so.getText()), "Bộ gõ đang tổ hợp hiện 10 số đầu khi văn bản nhập vượt giới hạn");
            goBangBoGo(so, "09123456789", 0);
            goBangBoGo(so, "0912345678a", 0);
            goBangBoGo(so, "0912345678", 10);
            ok("0912345678".equals(so.getText()), "Bộ gõ giữ 10 số khi nhập sai và không lặp số lúc xác nhận");
            so.selectAll();
            goBangBoGo(so, "091", 0);
            roiOSDT(p);
            goBangBoGo(so, "091", 3);
            ok("091".equals(so.getText()), "Bộ gõ xác nhận sau khi rời ô không lặp các số đã hiện");
            return null;
        });
    }

    static void xoaSDTSauKhiGoDu() throws Exception {
        edt(() -> {
            var so = new ONhapSoDienThoai();
            var boDem = new StringBuilder();
            var boGo = new InputContext() {
                @Override public void endComposition() {
                    String daChot = boDem.toString();
                    boDem.setLength(0);
                    goBangBoGo(so, daChot, daChot.length());
                }
            };
            var vungNhap = new JPanel() {
                @Override public InputContext getInputContext() { return boGo; }
            };
            vungNhap.add(so);
            for (char chuSo : "09123456789999".toCharArray()) {
                boDem.append(chuSo);
                goBangBoGo(so, boDem.toString(), 0);
            }
            ok("0912345678".equals(so.getText()) && boDem.isEmpty(),
                    "Nhập dư nhiều số giải phóng phần bộ gõ đang giữ");
            var backspace = so.getActionMap().get(DefaultEditorKit.deletePrevCharAction);
            backspace.actionPerformed(new ActionEvent(so, ActionEvent.ACTION_PERFORMED, ""));
            ok("091234567".equals(so.getText()), "Backspace một lần xóa ngay số cuối đang hiển thị");
            goBangBoGo(so, "0", 1);
            ok("0912345670".equals(so.getText()), "Thay được số cuối ngay sau khi bấm Backspace");
            return null;
        });
    }

    static void goiYLichTaiKham() throws Exception {
        LocalDate ngay = ThoiGian.homNay().plusDays(1);
        NhanVien nhaSiKhac = new NhanVien();
        nhaSiKhac.setMaNV("NV004");
        nhaSiKhac.setHoTen("Nha sĩ khác");
        Fixture f = new Fixture() {
            @Override public List<PhanCong> layCa(LocalDate d) {
                PhanCong goc = super.layCa(d).getFirst();
                return List.of(goc, new PhanCong("PC-QA-2", nhaSiKhac, new PhongKham("PK002", "Phòng 2", true),
                        d, goc.getGioBatDau(), goc.getGioKetThuc(), goc.getCaLam(), ""));
            }
        };
        LichHen ban = f.lich.getFirst();
        ban.setNgayHen(ngay);
        ban.setNhaSi(nhaSiKhac);
        ban.setGioBatDau(LocalTime.of(13, 0));
        ban.setGioKetThuc(LocalTime.of(13, 20));
        TiepNhanLichHenGUI p = edt(() -> page(f));
        edt(() -> {
            button(p, "btnThem").doClick(0);
            var chonNgay = (BoChonNgay) get(p, "txtNgay");
            chonNgay.setNgay(ngay);
            chonNgay.postActionEvent();
            return null;
        });
        var ca = (JComboBox<?>) get(p, "cboCa");
        var nhaSi = (JComboBox<?>) get(p, "cboNhaSi");
        var gio = (JComboBox<?>) get(p, "cboGio");
        waitFor(() -> ca.getItemCount() > 1 && text(p, "chonDichVu").isEnabled());
        edt(() -> {
            chonDanhMuc(p, "chonDichVu", "DV001");
            ca.setSelectedIndex(1);
            nhaSi.setSelectedIndex(1);
            ok("13:00".equals(gio.getItemAt(0)), "Nha sĩ đang chọn còn giờ 13:00");
            text(p, "txtSDT").setText(ban.getSoDienThoai());
            ok("13:20".equals(gio.getItemAt(0)), "Nhập đủ SĐT loại lịch bận nha sĩ khác và gợi ý giờ 13:20");

            var datDeXuat = TiepNhanLichHenGUI.class.getDeclaredMethod("datDeXuat", DeXuatTaiKham.class);
            datDeXuat.setAccessible(true);
            datDeXuat.invoke(p, new DeXuatTaiKham("DX-QA", null, null, "NV003", null, ngay, ngay.plusDays(1),
                    15, "Tái khám", null, "CHO_DAT_LICH", ban.getHoTen(), ban.getSoDienThoai(), ban.getDichVuDuKien()));
            call(p, "dienDanhSachCa");
            ok(nhaSi.getItemCount() == 2 && nhaSi.getItemAt(1).toString().startsWith("NV003"),
                    "Chỉ hiện nha sĩ trong đề xuất tái khám");
            var chonNgay = (BoChonNgay) get(p, "txtNgay");
            chonNgay.setNgay(ngay.plusDays(2));
            chonNgay.postActionEvent();
            ok(ca.getItemCount() == 1 && gio.getItemCount() == 0 && !button(p, "btnLuu").isEnabled(),
                    "Ngày ngoài khoảng tái khám không gợi ý ca, giờ hoặc cho lưu");
            return null;
        });
    }
    static Color color(JButton b,String method)throws Exception{Method m=FlatButtonUI.class.getDeclaredMethod(method,JComponent.class);m.setAccessible(true);return (Color)m.invoke(b.getUI(),b);}
    static void styles()throws Exception{
        edt(()->{GiaoDienChung.caiDat();JButton b=PhongCachLichHen.nut("Xác nhận đặt lịch",true);b.setSize(b.getPreferredSize());
            ok(b.getUI() instanceof FlatButtonUI,"FlatLaf thật cho JButton");
            ok(Color.WHITE.equals(color(b,"getForeground")),"Primary chữ trắng ở trạng thái thường");
            b.getModel().setRollover(true);ok(Color.WHITE.equals(color(b,"getForeground"))&&Color.decode("#066676").equals(color(b,"getBackground")),"Hover xanh đậm và chữ trắng");
            b.getModel().setArmed(true);b.getModel().setPressed(true);ok(Color.WHITE.equals(color(b,"getForeground"))&&Color.decode("#054F5B").equals(color(b,"getBackground")),"Pressed xanh đậm và chữ trắng");
            b.getModel().setPressed(false);b.getModel().setArmed(false);b.getModel().setRollover(false);b.setEnabled(false);ok(Color.decode("#E2E8F0").equals(color(b,"getBackground"))&&!Color.WHITE.equals(color(b,"getForeground")),"Disabled nền xám trung tính");
            b.setEnabled(true);UIManager.setLookAndFeel(new FlatLightLaf());SwingUtilities.updateComponentTreeUI(b);ok(Color.WHITE.equals(color(b,"getForeground")),"Reload Look and Feel không mất chữ trắng");
            var ui=(FlatButtonUI)b.getUI();ok(Color.WHITE.equals(ui.getStyleableValue(b,"focusedForeground")),"Focus vẫn dùng chữ trắng");
            return null;});
    }

    static void render(Component p,int width,int height,String file)throws Exception{
        edt(()->{p.setSize(width,height);layout(p);var img=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);var g=img.createGraphics();g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);p.paint(g);g.dispose();ImageIO.write(img,"png",OUT.resolve(file).toFile());return null;});
    }

    static void thuTuLichNgay() throws Exception {
        var p = edt(() -> page(new Fixture()));
        var bang = (JTable) get(p, "tblNgay");
        waitFor(() -> bang.getRowCount() == 3);
        edt(() -> {
            LocalDate ngay = ThoiGian.homNay();
            p.capNhatThuTuLichNgay(ngay.atTime(8, 30));
            ok("0900000001".equals(bang.getValueAt(0, 2)) && "0900000002".equals(bang.getValueAt(1, 2))
                    && "0900000000".equals(bang.getValueAt(2, 2)), "Lịch sắp tới gần nhất nằm trên lịch đã qua giờ");
            chonLichTheoSDT(bang, "0900000002");
            p.capNhatThuTuLichNgay(ngay.atTime(9, 30));
            ok("0900000002".equals(bang.getValueAt(0, 2)) && "0900000001".equals(bang.getValueAt(1, 2))
                    && "0900000000".equals(bang.getValueAt(2, 2))
                    && bang.getSelectedRow() == 0 && "0900000002".equals(((LichHen) get(p, "lichDangChon")).getSoDienThoai()),
                    "Đổi thứ tự theo giờ hiện tại giữ lịch đang chọn và ưu tiên lịch trễ gần nhất trong nhóm cuối");
            ((JComboBox<?>) get(p, "cboLocTrangThai")).setSelectedItem("Tất cả trạng thái");
            p.capNhatThuTuLichNgay(ngay.atTime(9, 30));
            ok(bang.getRowCount() == 5 && "0900000002".equals(bang.getValueAt(0, 2))
                    && "0900000001".equals(bang.getValueAt(3, 2)) && "0900000000".equals(bang.getValueAt(4, 2)),
                    "Bộ lọc tất cả vẫn đưa lịch chờ đã qua giờ xuống cuối bảng ngày");
            var gioTre = (JLabel) bang.prepareRenderer(bang.getCellRenderer(4, 0), 4, 0);
            ok(gioTre.getText().contains("08:00–08:30") && gioTre.getText().contains("color:#9A3412")
                    && gioTre.getText().contains("Đã quá giờ")
                    && "Chờ tiếp nhận".equals(bang.getValueAt(4, 5)),
                    "Nhãn cam nằm cạnh giờ hẹn của lịch trễ và giữ trạng thái Chờ tiếp nhận");
            for (int dong = 0; dong < 3; dong++) {
                var gio = (JLabel) bang.prepareRenderer(bang.getCellRenderer(dong, 0), dong, 0);
                ok(!gio.getText().contains("Đã quá giờ"), "Nhãn quá giờ chỉ hiển thị trên lịch chờ đã trễ");
            }
            ((JComboBox<?>) get(p, "cboLocTrangThai")).setSelectedItem("Chờ tiếp nhận");
            p.capNhatThuTuLichNgay(ngay.atTime(10, 0));
            var gioDungHen = (JLabel) bang.prepareRenderer(bang.getCellRenderer(0, 0), 0, 0);
            ok(!gioDungHen.getText().contains("Đã quá giờ"), "Lịch vừa đến giờ hẹn chưa có nhãn trễ");
            p.capNhatThuTuLichNgay(ngay.atTime(10, 0, 1));
            var gioMoiTre = (JLabel) bang.prepareRenderer(bang.getCellRenderer(0, 0), 0, 0);
            ok("0900000002".equals(bang.getValueAt(0, 2)) && gioMoiTre.getText().contains("Đã quá giờ"),
                    "Nhãn xuất hiện khi qua giờ ngay cả khi thứ tự bảng giữ nguyên");
            p.capNhatThuTuLichNgay(ngay.atTime(9, 30));
            return null;
        });
        render(p, 1366 - 208, 768 - 84, "lich-ngay-qua-gio.png");
    }

    static void checkPage()throws Exception{
        Fixture f=new Fixture();var p=edt(()->page(f));waitFor(()->((JTable)get(p,"tblNgay")).getRowCount()==3);
        edt(()->{ok(f.tra==0,"Mở trang/lọc rỗng không tra toàn bộ hồ sơ");ok(children(p).stream().noneMatch(c->c instanceof JSplitPane),"Trang chính không có form cố định bên phải");
            for(String n:List.of("txtLocSDT","txtNgayXem","cboLocNhaSi","cboLocTrangThai")){var c=(JComponent)get(p,n);ok(c.getPreferredSize().height==40&&Color.WHITE.equals(c.getBackground()),"Bộ lọc 40px nền trắng: "+n);}
            text(p,"txtLocSDT").setText("2");
            var bang=(JTable)get(p,"tblNgay");
            ok(bang.getRowCount()==1&&bang.getValueAt(0,2).equals("0900000002"),"Lịch lọc theo một chữ số cuối khi gõ");
            text(p,"txtLocSDT").setText("0999999999");text(p,"txtLocSDT").postActionEvent();ok(((JTable)get(p,"tblNgay")).getRowCount()==0,"Lọc không khớp trả bảng trống");
            JPanel cards=(JPanel)get(p,"ngayCards");ok(cards.getComponent(1).isVisible(),"Empty state hiện khi bảng trống");return null;});
        awaitSnapshot(p,"lich-trong");
        edt(()->{text(p,"txtLocSDT").setText("");text(p,"txtLocSDT").postActionEvent();return null;});awaitSnapshot(p,"lich-ngay");
        edt(() -> {
            var tim = text(p, "txtLocSDT");
            var trangThai = (JComboBox<?>) get(p, "cboLocTrangThai");
            var nhaSi = (JComboBox<?>) get(p, "cboLocNhaSi");
            var bang = (JTable) get(p, "tblNgay");
            String ngay = text(p, "txtNgayXem").getText();
            nhaSi.setSelectedIndex(1);
            Object nhaSiDaChon = nhaSi.getSelectedItem();
            trangThai.setSelectedItem("Đã hủy");
            bamOTim(tim);
            ok("Tất cả trạng thái".equals(trangThai.getSelectedItem()) && bang.getRowCount() == 5
                    && ngay.equals(text(p, "txtNgayXem").getText()) && nhaSiDaChon.equals(nhaSi.getSelectedItem()),
                    "Bấm ô SĐT hiện mọi trạng thái trong ngày và giữ bộ lọc nha sĩ");
            tim.setText("0900000004");
            ok(bang.getRowCount() == 1 && "Đã hủy".equals(bang.getValueAt(0, 5)),
                    "Tìm theo SĐT thấy cả lịch đã hủy sau khi bấm ô tìm");
            trangThai.setSelectedItem("Đã tiếp nhận");
            tim.setText("0900000003");
            ok("Đã tiếp nhận".equals(trangThai.getSelectedItem()) && bang.getRowCount() == 1,
                    "Đổi từ khóa giữ bộ lọc trạng thái đã chọn thủ công");
            nutTheoTen(p, "Xóa bộ lọc").doClick(0);
            return null;
        });
        edt(() -> {
            nutTheoTen(p,"Lịch tuần").doClick(0);
            SwingUtilities.updateComponentTreeUI(p);
            ok(((JTabbedPane)get(p,"tabLich")).getSelectedIndex() == 1
                            && GiaoDienChung.CHU_DAO.equals(color(nutTheoTen(p,"Lịch tuần"),"getForeground")),
                    "Lịch tuần giữ dấu đang chọn sau khi cập nhật Look and Feel");
            return null;
        });
        awaitSnapshot(p,"lich-tuan");
        edt(()->{((JTabbedPane)get(p,"tabLich")).setSelectedIndex(0);button(p,"btnThem").doClick(0);((BoChonNgay)get(p,"txtNgay")).setNgay(ThoiGian.homNay().plusDays(1));text(p,"txtNgay").postActionEvent();return null;});
        waitFor(()->((JComboBox<?>)get(p,"cboCa")).getItemCount()>1&&text(p,"chonDichVu").isEnabled());
        edt(() -> {
            text(p,"txtSDT").setText("0900000002");
            JTextField so = text(p, "txtSDT");
            so.selectAll();
            goBangBoGo(so, "0900000000", 0);
            return null;
        });
        waitFor(() -> f.tra == 2 && ((JLabel)get(p,"lblHoSo")).getText().contains("Khách kiểm thử 1"));
        edt(() -> {
            ok(((JLabel)get(p,"lblHoSo")).getText().contains("BN-QA")
                    && text(p,"txtHoTen").getText().isEmpty() && get(p, "hoSoDaChon") == null
                    && !((JPanel)get(p,"vungKetQuaHoSo")).isVisible(),
                    "Gõ đủ số qua bộ gõ hiện tên và mã bên dưới, chưa tự điền khi còn trong ô");
            goBangBoGo(text(p, "txtSDT"), "0900000000", 10);
            roiOSDT(p);
            return null;
        });
        waitFor(() -> text(p,"txtHoTen").getText().equals("Khách kiểm thử 1"));
        edt(() -> {
            ok(f.tra == 2 && !text(p,"txtHoTen").isEditable(), "Rời ô dùng kết quả của số mới nhất, chỉ tra một lần mỗi số");
            text(p,"txtSDT").setText("0900000002");
            return null;
        });
        waitFor(() -> ((JLabel)get(p,"lblHoSo")).getText().contains("Người thứ hai"));
        edt(() -> {
            ok(((JLabel)get(p,"lblHoSo")).getText().contains("Người thứ nhất")
                    && text(p,"txtHoTen").getText().isEmpty() && !((JPanel)get(p,"vungKetQuaHoSo")).isVisible(),
                    "Xem trước các bệnh nhân dùng chung số rồi chọn hồ sơ sau khi rời ô");
            roiOSDT(p);
            return null;
        });
        waitFor(() -> ((JPanel)get(p,"vungKetQuaHoSo")).isVisible());
        edt(() -> {
            var ketQua = (JComboBox<?>) get(p, "cboKetQuaHoSo");
            ok(ketQua.getItemCount() == 3 && ketQua.getSelectedItem() == null
                    && text(p,"txtHoTen").getText().isEmpty() && !button(p,"btnLuu").isEnabled(),
                    "Số dùng chung phải chọn đúng hồ sơ trước khi lưu");
            ketQua.setSelectedIndex(2);
            text(p,"txtSDT").setText("0900000099");
            ok(text(p,"txtHoTen").getText().isEmpty(), "Đổi SĐT xóa tên tự điền từ hồ sơ trước");
            roiOSDT(p);
            return null;
        });
        waitFor(() -> text(p,"txtHoTen").isEditable());
        edt(()->{text(p,"txtHoTen").setText("Khách kiểm thử mới");text(p,"txtLyDo").setText("Khám răng định kỳ");chonDanhMuc(p,"chonDichVu","DV001");((JComboBox<?>)get(p,"cboCa")).setSelectedIndex(1);((JComboBox<?>)get(p,"cboNhaSi")).setSelectedIndex(1);ok(((JComboBox<?>)get(p,"cboGio")).getItemCount()>0,"Một dịch vụ hiển thị giờ trống");return null;});
        var timDv = text(p, "chonDichVu");
        var timGoi = text(p, "chonGoi");
        var dvKhop = (DefaultListModel<?>) get(timDv, "ketQua");
        var goiKhop = (DefaultListModel<?>) get(timGoi, "ketQua");
        waitFor(timGoi::isEnabled);
        edt(() -> {
            timDv.setText("dv003");
            ok(dvKhop.size() == 1 && ((DichVu) dvKhop.get(0)).getMaDV().equals("DV003"),
                    "Tìm theo mã dịch vụ chỉ hiển thị kết quả khớp");
            timDv.setText("lay cao rang");
            ok(dvKhop.size() == 1 && ((DichVu) dvKhop.get(0)).getMaDV().equals("DV002"),
                    "Dịch vụ tìm được theo tên không dấu");
            timDv.setText("không khớp");
            timDv.postActionEvent();
            ok(dvKhop.isEmpty() && ((DefaultListModel<?>) get(p,"dichVuChon")).size() == 1,
                    "Tìm dịch vụ không khớp không giữ kết quả cũ");
            timGoi.setText("goi02");
            ok(goiKhop.size() == 1 && ((GoiDieuTri) goiKhop.get(0)).maGoi().equals("GOI02"),
                    "Tìm gói theo mã chỉ hiển thị gói khớp");
            timGoi.setText("ve sinh dinh ky");
            ok(goiKhop.size() == 1 && ((GoiDieuTri) goiKhop.get(0)).maGoi().equals("GOI01"),
                    "Gói điều trị tìm được theo tên không dấu");
            timGoi.postActionEvent();
            var daChon = (DefaultListModel<?>) get(p,"dichVuChon");
            ok(daChon.size() == 2 && text(p,"txtKetThuc").getText().contains("45 phút"),
                    "Chọn gói tự thêm dịch vụ chưa có và tính lại giờ kết thúc theo 45 phút");
            chonDanhMuc(p, "chonGoi", "goi01");
            ok(daChon.size() == 2 && ((JLabel) get(p, "lblThongBao")).getText().contains("đã có"),
                    "Chọn lại gói bằng Enter không tạo dịch vụ trùng");
            timDv.setText("dv003");
            timDv.postActionEvent();
            ok(daChon.size() == 3, "Enter thêm dịch vụ duy nhất trong kết quả tìm");
            nutXoaDichVu(p, "Trám răng").doClick(0);
            ok(daChon.size() == 2 && text(p,"txtKetThuc").getText().contains("45 phút"),
                    "Lễ tân có thể bỏ từng dịch vụ sau khi chọn gói");
            return null;
        });
        render((JComponent)get(p,"vungForm"),1060,530,"form-dat-lich.png");
        edt(() -> {
            var vung = (JPanel) get(p, "vungForm");
            var khungNhin = ((JScrollPane) vung.getComponent(0)).getViewport();
            ok(khungNhin.getView().getWidth() == khungNhin.getExtentSize().width,
                    "Form dịch vụ và gói vừa chiều ngang cửa sổ đặt lịch");
            ok(SwingUtilities.convertPoint(timGoi, 0, 0, vung).y < SwingUtilities.convertPoint(timDv, 0, 0, vung).y
                    && nutXoaDichVu(p, "Khám răng").getX() > 0
                    && children(vung).stream().noneMatch(c -> c instanceof JButton b && b.getText().equals("Bỏ dịch vụ")),
                    "Gói nằm trên ô chọn dịch vụ, nút × ở cuối từng dòng");
            return null;
        });
        f.loi=true;edt(()->{button(p,"btnLuu").doClick(0);return null;});waitFor(()->f.luu==1&&!(boolean)get(p,"dangGhi"));
        edt(()->{ok(text(p,"txtHoTen").getText().equals("Khách kiểm thử mới")&&button(p,"btnLuu").isEnabled(),"Lưu lỗi giữ dữ liệu và cho thử lại");return null;});
        int soLichTruoc = f.lich.size();
        f.loi = false;
        f.doiThoiLuong = true;
        edt(() -> { button(p, "btnLuu").doClick(0); return null; });
        waitFor(() -> f.luu == 2 && !(boolean) get(p, "dangGhi"));
        edt(() -> {
            ok(f.lich.size() == soLichTruoc && text(p,"txtKetThuc").getText().contains("55 phút")
                    && button(p,"btnLuu").isEnabled(), "Thời lượng đổi cập nhật giờ kết thúc và chờ xác nhận lại");
            return null;
        });
        f.doiThoiLuong=false;f.tre=250;edt(()->{button(p,"btnLuu").doClick(0);button(p,"btnLuu").doClick(0);return null;});waitFor(()->f.luu==3&&!(boolean)get(p,"dangGhi"));
        edt(()->{ok(text(p,"txtHoTen").getText().isEmpty()&&((DefaultListModel<?>)get(p,"dichVuChon")).isEmpty()
                && text(p,"chonGoi").getText().isEmpty() && text(p,"chonDichVu").getText().isEmpty(),
                "Thành công reset form và từ khóa, không lưu hai lần");
            var dat = f.lich.stream().filter(h -> "LH-QA-NEW-3".equals(h.getMaLH())).findFirst().orElseThrow();
            ok(dat.getDichVuDuKien().stream().map(DichVuLichHen::getMaDV).toList().equals(List.of("DV001", "DV002")),
                    "Lịch lưu cả dịch vụ lẻ và các dịch vụ đã thêm bằng gói");
            return null;});
        waitFor(()->!((java.util.List<?>)get(p,"danhSach")).isEmpty());
        edt(()->{chonLichTheoSDT((JTable)get(p,"tblNgay"),"0900000000");button(p,"btnTiepNhan").doClick(0);return null;});waitFor(()->f.tra>0&&text(p,"txtNgaySinh").getText().length()>0);
        render((JComponent)get(p,"vungForm"),1060,530,"form-tiep-nhan-co-ho-so.png");
        edt(()->{JButton tao=children((Component)get(p,"chanForm")).stream().filter(c->c instanceof JButton b&&b.getText().equals("Tạo phiếu khám")).map(c->(JButton)c).findFirst().orElseThrow();tao.doClick(0);return null;});waitFor(()->f.tiepNhan==1&&!(boolean)get(p,"dangGhi"));
        edt(()->{ok(text(p,"txtHoTen").getText().isEmpty(),"Tiếp nhận có hẹn reset form");return null;});
        edt(() -> {
            nutTheoTen(p, "Tiếp nhận không hẹn").doClick(0);
            text(p, "txtSDT").setText("0900000098");
            roiOSDT(p);
            return null;
        });
        waitFor(() -> ((JComboBox<?>)get(p,"cboCa")).getItemCount() > 1
                && text(p,"txtHoTen").isEditable());
        edt(() -> {
            ok(((JComboBox<?>)get(p,"cboCa")).isEnabled() && ((JComboBox<?>)get(p,"cboNhaSi")).isEnabled()
                    && ((BoChonNgay)get(p,"txtNgaySinh")).duocChonNgay(),
                    "Không hẹn tự mở thông tin nhập khách mới khi rời ô SĐT");
            text(p,"txtHoTen").setText("Khách không hẹn");
            return null;
        });
        render((JComponent)get(p,"vungForm"),1060,530,"form-tiep-nhan-moi.png");
        edt(() -> {
            ((BoChonNgay)get(p,"txtNgaySinh")).setNgay(LocalDate.of(2001, 1, 1));
            ((JComboBox<?>)get(p,"cboGioiTinh")).setSelectedIndex(1);
            ((JComboBox<?>)get(p,"cboCa")).setSelectedIndex(1);
            ((JComboBox<?>)get(p,"cboNhaSi")).setSelectedIndex(1);
            text(p,"txtLyDo").setText("Cần khám");
            return null;
        });
        f.loi = true;
        edt(() -> { nutTheoTen((Component)get(p,"chanForm"),"Tạo phiếu khám").doClick(0); return null; });
        waitFor(() -> f.tiepNhan == 2 && !(boolean)get(p,"dangGhi"));
        edt(() -> {
            ok(((BoChonNgay)get(p,"txtNgaySinh")).duocChonNgay() && text(p,"txtLyDo").getText().equals("Cần khám"),
                    "Tiếp nhận lỗi giữ dữ liệu và mở lại bộ chọn ngày sinh");
            return null;
        });
        f.loi = false;
        edt(() -> { nutTheoTen((Component)get(p,"chanForm"),"Tạo phiếu khám").doClick(0); return null; });
        waitFor(() -> f.tiepNhan == 3 && !(boolean)get(p,"dangGhi"));
        edt(() -> {
            ok(f.maTiepNhan == null && text(p,"txtHoTen").getText().isEmpty(),
                    "Tiếp nhận không hẹn gọi BUS với mã lịch rỗng và reset form");
            return null;
        });
        suaVaHuy(p, f);
    }

    static void hoSoVaTiepNhan() throws Exception {
        Fixture f = new Fixture();
        f.lich.getFirst().setMaBN("BN-QA");
        var p = edt(() -> page(f));
        JTable table = (JTable) get(p, "tblNgay");
        JLabel hoSo = (JLabel) get(p, "lblHoSo");
        waitFor(() -> table.getRowCount() == 3);
        edt(() -> {
            chonLichTheoSDT(table, "0900000000");
            button(p, "btnChiTiet").doClick(0);
            ok(!button(p,"btnTraHoSo").isEnabled() && !text(p,"chonDichVu").isEnabled()
                    && !text(p,"chonGoi").isEnabled() && !button(p,"btnLuu").isEnabled()
                    && children((Component)get(p,"vungDichVuDaChon")).stream().noneMatch(JButton.class::isInstance)
                    && !text(p,"txtHoTen").isEditable() && !text(p,"txtSDT").isEditable()
                    && !text(p,"txtLyDo").isEditable() && !((BoChonNgay)get(p,"txtNgay")).duocChonNgay()
                    && !((JComboBox<?>)get(p,"cboGio")).isEnabled(), "Chi tiết khóa các trường và thao tác ghi");
            return null;
        });
        waitFor(() -> hoSo.getText().startsWith("Đã có hồ sơ"));
        ok("BN-QA".equals(f.maDaTra), "Xem lịch ưu tiên mã bệnh nhân đã liên kết");
        edt(() -> {
            chonLichTheoSDT(table, "0900000001");
            button(p,"btnChiTiet").doClick(0);
            ok(!hoSo.getText().contains("BN-QA"), "Đổi lịch xóa kết quả hồ sơ cũ");
            return null;
        });
        waitFor(() -> hoSo.getText().startsWith("Chưa có hồ sơ bệnh án"));
        edt(() -> {
            ok(hoSo.getText().contains("BN-TIEP"), "Lịch của bệnh nhân đã có thông tin nhưng chưa có hồ sơ bệnh án");
            nutTheoTen(p,"Tiếp nhận không hẹn").doClick(0);
            text(p,"txtSDT").setText("0900000000");
            return null;
        });
        waitFor(() -> hoSo.getText().contains("Khách kiểm thử 1"));
        edt(() -> {
            ok(hoSo.getText().contains("BN-QA") && text(p,"txtHoTen").getText().isEmpty()
                    && text(p,"txtNgaySinh").getText().isEmpty() && !button(p,"btnTaoPhieu").isEnabled(),
                    "Tiếp nhận không hẹn hiện hồ sơ bên dưới trước khi điền form");
            roiOSDT(p);
            ok(text(p,"txtHoTen").getText().equals("Khách kiểm thử 1")
                    && text(p,"txtNgaySinh").getText().equals("01/01/2000")
                    && text(p,"txtDiaChi").getText().equals("Địa chỉ kiểm thử")
                    && ((JComboBox<?>)get(p,"cboGioiTinh")).getSelectedItem().equals("Nữ"),
                    "Rời ô SĐT tự điền họ tên, ngày sinh, giới tính và địa chỉ");
            text(p,"txtSDT").setText("0900000002");
            return null;
        });
        waitFor(() -> hoSo.getText().contains("Người thứ hai"));
        edt(() -> {
            ok(text(p,"txtHoTen").getText().isEmpty() && text(p,"txtDiaChi").getText().isEmpty()
                    && !((JPanel)get(p,"vungKetQuaHoSo")).isVisible(),
                    "Đổi SĐT xóa hồ sơ cũ và chỉ xem trước kết quả nhiều người");
            roiOSDT(p);
            return null;
        });
        waitFor(() -> ((JPanel)get(p,"vungKetQuaHoSo")).isVisible()
                && ((JComboBox<?>)get(p,"cboCa")).getItemCount() > 1);
        edt(() -> {
            var ketQua = (JComboBox<?>)get(p,"cboKetQuaHoSo");
            ok(ketQua.getItemCount() == 3 && ketQua.getSelectedItem() == null && !button(p,"btnTaoPhieu").isEnabled(),
                    "SĐT trùng liệt kê kết quả và chờ chọn đúng người");
            ketQua.setSelectedIndex(1);
            ok(hoSo.getText().startsWith("Đã có hồ sơ") && text(p,"txtHoTen").getText().equals("Người thứ nhất"),
                    "Chọn hồ sơ hiện hữu từ kết quả trùng");
            ketQua.setSelectedIndex(2);
            ok(hoSo.getText().startsWith("Chưa có hồ sơ bệnh án") && !text(p,"txtHoTen").isEditable(),
                    "Chọn bệnh nhân chưa có hồ sơ vẫn giữ định danh cũ");
            ((JComboBox<?>)get(p,"cboCa")).setSelectedIndex(1);
            ((JComboBox<?>)get(p,"cboNhaSi")).setSelectedIndex(1);
            text(p,"txtLyDo").setText("Đau răng");
            button(p,"btnTaoPhieu").doClick(0);
            return null;
        });
        waitFor(() -> f.tiepNhan == 1 && text(p,"txtSDT").getText().isEmpty());
        ok("BN-B".equals(f.maBenhNhanTiepNhan), "Chuyển đúng mã đã chọn vào transaction tiếp nhận");
        f.loiTra = true;
        edt(() -> {
            nutTheoTen(p,"Tiếp nhận không hẹn").doClick(0);
            text(p,"txtSDT").setText("0900000000");
            text(p,"txtSDT").postActionEvent();
            return null;
        });
        waitFor(() -> hoSo.getText().contains("Không tra cứu được"));
        edt(() -> {
            ok(!button(p,"btnTaoPhieu").isEnabled() && !text(p,"txtHoTen").isEditable(),
                    "Lỗi tra cứu giữ Chưa xác minh và khóa tạo phiếu");
            return null;
        });
        f.loiTra = false;
        edt(() -> { button(p,"btnTraHoSo").doClick(0); return null; });
        waitFor(() -> hoSo.getText().startsWith("Đã có hồ sơ"));
        edt(() -> {
            text(p,"txtSDT").setText("0999999999");
            ok(!button(p,"btnTaoPhieu").isEnabled() && text(p,"txtHoTen").getText().isEmpty(),
                    "Đổi SĐT hủy kết quả xác minh và khóa tạo phiếu");
            return null;
        });
    }

    static void lichTreBiHuyKhiTaoPhieu() throws Exception {
        var f = new Fixture() {
            @Override public PhieuKham tiepNhan(String ma, String ca, BenhNhan b, String lyDo) {
                lich.stream().filter(h -> h.getMaLH().equals(ma)).findFirst().orElseThrow()
                        .setTrangThai(TrangThaiLichHen.DA_HUY);
                throw new TiepNhanBUS.LichHenTuDongHuy("Ca nha sĩ của lịch hẹn đã kết thúc.");
            }
        };
        var p = edt(() -> page(f));
        var bang = (JTable) get(p, "tblNgay");
        waitFor(() -> bang.getRowCount() == 3);
        edt(() -> {
            chonLichTheoSDT(bang, "0900000000");
            button(p, "btnTiepNhan").doClick(0);
            return null;
        });
        waitFor(() -> button(p, "btnTaoPhieu").isEnabled());
        edt(() -> { button(p, "btnTaoPhieu").doClick(0); return null; });
        waitFor(() -> bang.getRowCount() == 2);
        edt(() -> {
            ok(((JLabel) get(p, "thongBaoTrang")).getText().contains("Lịch đã chuyển sang Đã hủy"),
                    "Lịch hết ca trong lúc tạo phiếu đóng form và báo trạng thái đã hủy");
            ((JComboBox<?>) get(p, "cboLocTrangThai")).setSelectedItem("Đã hủy");
            ok(bang.getRowCount() == 2 && "Đã hủy".equals(bang.getValueAt(0, 5)),
                    "Lịch tự hủy xuất hiện trong bộ lọc Đã hủy");
            return null;
        });
    }

    static void traCuuTuVan() throws Exception {
        var kham = new DichVu("DV001", "Khám răng", "Lần", BigDecimal.valueOf(150000), 15,
                "Kiểm tra răng miệng tổng quát.", true);
        var tram = new DichVu("DV003", "Trám răng", "Răng", BigDecimal.ZERO, 30,
                "Phục hồi răng bằng composite.", true);
        tram.setPhamVi(DichVu.PhamVi.RANG);
        tram.setGiaTheoNhomRang(true);
        tram.setGiaNhom(Map.of(NhomRang.CUA, BigDecimal.valueOf(400000)));
        var goiA = new GoiDieuTri("GOI01", "Chăm sóc định kỳ", BigDecimal.valueOf(350000),
                "Bao gồm các dịch vụ liệt kê bên dưới.", true, List.of(kham));
        var goiB = new GoiDieuTri("GOI02", "Phục hồi răng", null, "", true, List.of(tram));
        var dichVu = new DichVuBUS(null) {
            @Override public List<DichVu> traCuuLeTan() { return List.of(kham, tram); }
        };
        var goi = new GoiDieuTriBUS(null) {
            @Override public List<GoiDieuTri> traCuuLeTan() { return List.of(goiA, goiB); }
        };
        var p = edt(() -> new TraCuuTuVanGUI(dichVu, goi));
        var tabs = (JTabbedPane) p.getComponent(1);
        var dv = (ManHinhGUI) tabs.getComponentAt(0);
        var gd = (ManHinhGUI) tabs.getComponentAt(1);
        waitFor(() -> !dv.dangXuLy && dv.model.getRowCount() == 2);
        edt(() -> {
            ok("Dịch vụ".equals(tabs.getTitleAt(0)) && "Gói điều trị".equals(tabs.getTitleAt(1))
                    && dv.bang.getRowCount() == 0 && gd.model.getRowCount() == 0,
                    "Trang tra cứu có hai tab, mặc định trống và tải gói khi mở tab");
            var timDichVu = text(dv, "tim");
            bamOTim(timDichVu);
            ok(dv.bang.getRowCount() == 0 && children(dv.loc).stream().noneMatch(JComboBox.class::isInstance),
                    "Bấm ô tìm đang trống không mở danh sách và thanh tra cứu dịch vụ chỉ còn tìm kiếm");
            timDichVu.setText("tram rang");
            ok(dv.bang.getRowCount() == 1 && "DV003".equals(dv.bang.getValueAt(0, 0)),
                    "Tra cứu dịch vụ theo tên không dấu");
            dv.bang.setRowSelectionInterval(0, 0);
            ok(giaTriChiTiet(dv, "Răng cửa · " + ThoiGian.tien(BigDecimal.valueOf(400000)))
                    && giaTriChiTiet(dv, "Chọn răng FDI") && giaTriChiTiet(dv, "Phục hồi răng bằng composite."),
                    "Tra cứu dịch vụ hiển thị giá nhóm răng, phạm vi điều trị và mô tả chỉ đọc");
            var hienTatCa = nutHienTatCa(dv.loc);
            hienTatCa.doClick(0);
            ok(hienTatCa.isSelected() && timDichVu.getText().isEmpty() && dv.bang.getRowCount() == 2
                    && !dv.bang.isCellEditable(1, 5),
                    "Hiển thị tất cả dịch vụ đang áp dụng khi ô tìm trống và bảng chỉ đọc");
            hienTatCa.doClick(0);
            ok(!hienTatCa.isSelected() && "tram rang".equals(timDichVu.getText()) && dv.bang.getRowCount() == 1,
                    "Tắt Hiển thị tất cả trả lại kết quả tìm dịch vụ của Lễ tân");
            hienTatCa.doClick(0);
            timDichVu.setText("DV003");
            timDichVu.setText("");
            ok(!hienTatCa.isSelected() && dv.bang.getRowCount() == 0,
                    "Xóa từ khóa sau một lượt tìm dịch vụ đưa bảng về trạng thái trống");
            hienTatCa.doClick(0);
            dv.bang.setRowSelectionInterval(1, 1);
            return null;
        });
        render(p, 1366 - 208, 768 - 84, "le-tan-tra-cuu-dich-vu.png");
        edt(() -> { tabs.setSelectedIndex(1); return null; });
        waitFor(() -> !gd.dangXuLy && gd.model.getRowCount() == 2);
        edt(() -> {
            var timGoi = text(gd, "tim");
            bamOTim(timGoi);
            ok(gd.bang.getRowCount() == 0 && children(gd.loc).stream().noneMatch(JComboBox.class::isInstance),
                    "Tab gói trống khi chưa tìm hoặc bấm Hiển thị tất cả và đã bỏ ô lọc trạng thái");
            var hienTatCa = nutHienTatCa(gd.loc);
            hienTatCa.doClick(0);
            ok(hienTatCa.isSelected() && timGoi.getText().isEmpty() && gd.bang.getRowCount() == 2,
                    "Hiển thị tất cả gói đang áp dụng khi ô tìm trống");
            hienTatCa.doClick(0);
            ok(!hienTatCa.isSelected() && gd.bang.getRowCount() == 0 && nutHienTatCa(dv.loc).isSelected(),
                    "Tắt Hiển thị tất cả đưa bảng gói về trống và không đổi tab Dịch vụ");
            timGoi.setText("goi01");
            ok(gd.bang.getRowCount() == 1 && "GOI01".equals(gd.bang.getValueAt(0, 0)),
                    "Tra cứu gói theo mã");
            gd.bang.setRowSelectionInterval(0, 0);
            ok(giaTriChiTiet(gd, "DV001 · Khám răng") && !giaTriChiTiet(gd, "DV003")
                    && giaTriChiTiet(gd, goiA.ghiChu()),
                    "Chi tiết gói hiển thị đúng dịch vụ thành phần và chính sách");
            var cacNut = children(p).stream()
                    .filter(c -> c instanceof AbstractButton b && b.getText() != null && !b.getText().isBlank())
                    .map(c -> ((AbstractButton) c).getText()).toList();
            ok(cacNut.equals(List.of("Hiển thị tất cả", "Hiển thị tất cả")) && !gd.bang.isCellEditable(0, 4),
                    "Cả hai tab tra cứu chỉ có thao tác xem danh mục");
            timGoi.setText("");
            ok(gd.bang.getRowCount() == 0, "Xóa từ khóa đưa bảng gói về trạng thái trống");
            timGoi.setText("GOI01");
            gd.bang.setRowSelectionInterval(0, 0);
            return null;
        });
        render(p, 1366 - 208, 768 - 84, "le-tan-tra-cuu-goi.png");
    }

    private static boolean giaTriChiTiet(ManHinhGUI manHinh, String giaTri) {
        return children(manHinh.form).stream().anyMatch(c -> c instanceof JTextArea o
                && !o.isEditable() && o.getText().contains(giaTri));
    }

    static void hoSoLeTan() throws Exception {
        var an = new BenhNhan("BN001", "Nguyễn Minh An", true, LocalDate.of(1996, 3, 24),
                "0900000001", "Địa chỉ mẫu");
        var chi = new BenhNhan("BN002", "Lê Khánh Chi", false, LocalDate.of(1999, 8, 6),
                "0900000002", "");
        var thoiDiem = LocalDateTime.of(2026, 12, 2, 10, 30);
        var hoSo = new HoSoBenhAn("HS001", an, "Tiền sử kiểm thử", "Dị ứng kiểm thử", null,
                thoiDiem, thoiDiem, 1);
        var phieu = new PhieuKham();
        phieu.setMaPhieuKham("PK-QA");
        phieu.setBenhNhan(an);
        phieu.setNgayKham(thoiDiem.toLocalDate());
        phieu.setNhaSi(nhanVien("NV401", "Phạm Minh Đức", ChucVu.NHA_SI));
        var bus = new HoSoBenhNhanBUS(null) {
            private BenhNhan benhNhan = an;

            @Override public List<ThongTinBenhNhan> timDanhSachLeTan(String tu, Boolean coBenhAn) {
                return List.of(new ThongTinBenhNhan(benhNhan, hoSo), new ThongTinBenhNhan(chi, null)).stream()
                        .filter(row -> coBenhAn == null || row.coBenhAn() == coBenhAn)
                        .filter(row -> row.benhNhan().getSoDienThoai().contains(tu)
                                || row.benhNhan().getHoTen().contains(tu) || row.benhNhan().getMaBN().contains(tu))
                        .toList();
            }

            @Override public BenhAnVaLichSu layBenhAnLeTan(String maBN) {
                return maBN.equals(an.getMaBN()) ? new BenhAnVaLichSu(hoSo, List.of(phieu))
                        : new BenhAnVaLichSu(null, List.of());
            }
            @Override public List<Object[]> layLichSu(String maBN) {
                return maBN.equals(an.getMaBN()) ? List.<Object[]>of(new Object[] {
                        LocalDate.of(2026, 12, 2), "Phạm Minh Đức", "Kiểm tra định kỳ", TrangThaiKham.DA_KHAM })
                        : List.of();
            }

            @Override public void luu(BenhNhan b) {
                benhNhan = b;
            }
        };
        var p = edt(() -> new HoSoBenhNhanGUI(bus));
        var tabs = (JTabbedPane) get(p, "tabs");
        var lich = (DefaultListModel<?>) get(p, "lichSu");
        var benhAn = get(p, "tabBenhAn");
        var loc = (JComboBox<?>) get(p, "locBenhAn");
        var phieuTrongBenhAn = (DefaultListModel<?>) get(benhAn, "lichSu");
        edt(() -> {
            ok(p.bang.getRowCount() == 0 && tabs.getTabCount() == 3
                    && tabs.getTitleAt(0).equals("Thông tin bệnh nhân")
                    && tabs.getTitleAt(1).equals("Hồ sơ bệnh án") && tabs.getTitleAt(2).equals("Lịch sử tiếp nhận"),
                    "Hồ sơ Lễ tân mở bảng trống và có cả tab Bệnh án lẫn Lịch sử tiếp nhận");
            text(p, "tim").setText("09");
            return null;
        });
        waitFor(() -> p.bang.getRowCount() == 2);
        edt(() -> {
            loc.setSelectedItem("Chưa có bệnh án");
            return null;
        });
        waitFor(() -> p.bang.getRowCount() == 1);
        edt(() -> {
            ok(chi.getMaBN().equals(p.bang.getValueAt(0, 0)),
                    "Bộ lọc chưa có bệnh án kết hợp với từ khóa SĐT");
            nutHienTatCa(p.loc).doClick(0);
            return null;
        });
        waitFor(() -> p.bang.getRowCount() == 2);
        edt(() -> {
            ok(nutHienTatCa(p.loc).isSelected() && "Tất cả".equals(loc.getSelectedItem()) && text(p, "tim").getText().isEmpty()
                    && hoSo.getMaHSBA().equals(p.bang.getValueAt(0, 5)),
                    "Hiển thị tất cả bỏ từ khóa và hiện cột mã bệnh án");
            nutHienTatCa(p.loc).doClick(0);
            return null;
        });
        waitFor(() -> p.bang.getRowCount() == 1);
        edt(() -> {
            ok(!nutHienTatCa(p.loc).isSelected() && "Chưa có bệnh án".equals(loc.getSelectedItem())
                    && "09".equals(text(p, "tim").getText()) && chi.getMaBN().equals(p.bang.getValueAt(0, 0)),
                    "Tắt Hiển thị tất cả khôi phục truy vấn hồ sơ Lễ tân");
            nutHienTatCa(p.loc).doClick(0);
            return null;
        });
        waitFor(() -> p.bang.getRowCount() == 2);
        edt(() -> {
            p.bang.setRowSelectionInterval(0, 0);
            ok(text(p, "ten").getText().equals(an.getHoTen()) && lich.isEmpty() && phieuTrongBenhAn.isEmpty(),
                    "Chọn bệnh nhân hiện thông tin hành chính và tải dữ liệu theo tab đang mở");
            return null;
        });
        render(p, 1366 - 208, 768 - 84, "le-tan-ho-so-benh-nhan.png");
        edt(() -> {
            ok(((javax.swing.plaf.basic.BasicTabbedPaneUI) tabs.getUI()).getTabRunCount(tabs) == 1,
                    "Ba tab hồ sơ Lễ tân nằm cùng một hàng ở 1366×768");
            tabs.setSelectedIndex(1);
            return null;
        });
        waitFor(() -> phieuTrongBenhAn.size() == 1);
        edt(() -> {
            var tienSu = (JTextArea) get(benhAn, "tienSu");
            var xemPhieu = button(benhAn, "xemPhieu");
            ok(phieuTrongBenhAn.get(0) == phieu && tienSu.getText().equals(hoSo.getTienSuBenh())
                    && !tienSu.isEditable() && !xemPhieu.isEnabled(), "Lễ tân xem tiền sử và danh sách phiếu đã hoàn tất");
            ((JList<?>) get(benhAn, "dsPhieu")).setSelectedIndex(0);
            ok(xemPhieu.isEnabled(), "Chọn phiếu khám đã hoàn tất bật nút xem chi tiết");
            nutTheoTen(p.loc, "Tải lại").doClick(0);
            return null;
        });
        waitFor(() -> p.bang.getSelectedRow() == 0 && phieuTrongBenhAn.size() == 1);
        render(p, 1366 - 208, 768 - 84, "le-tan-ho-so-benh-an.png");
        edt(() -> { p.bang.setRowSelectionInterval(1, 1); return null; });
        waitFor(() -> ((JLabel) get(benhAn, "trangThaiBenhAn")).getText().contains("chưa có hồ sơ"));
        edt(() -> {
            ok(phieuTrongBenhAn.isEmpty() && !button(benhAn, "xemPhieu").isEnabled(),
                    "Đổi bệnh nhân xóa bệnh án và phiếu khám của người trước");
            p.bang.setRowSelectionInterval(0, 0);
            tabs.setSelectedIndex(2);
            return null;
        });
        waitFor(() -> lich.size() == 1);
        edt(() -> {
            var lyDo = (JTextArea) get(p, "lyDoKham");
            ok(lyDo.getText().equals("Kiểm tra định kỳ") && !lyDo.isEditable(),
                    "Tab lịch sử hiện lượt tiếp nhận và lý do khám ở chế độ xem");
            return null;
        });
        render(p, 1920 - 208, 1080 - 84, "le-tan-lich-su-tiep-nhan.png");
        edt(() -> { p.bang.setRowSelectionInterval(1, 1); return null; });
        waitFor(() -> ((JLabel) get(p, "trangThaiLichSu")).getText().equals("Chưa có lượt tiếp nhận."));
        edt(() -> {
            ok(lich.isEmpty() && ((JTextArea) get(p, "lyDoKham")).getText().isEmpty(),
                    "Đổi bệnh nhân xóa lịch sử và lý do của bệnh nhân cũ");
            p.bang.setRowSelectionInterval(0, 0);
            tabs.setSelectedIndex(0);
            p.sua.doClick(0);
            text(p, "ten").setText("Nguyễn Minh An mới");
            p.luu.doClick(0);
            return null;
        });
        waitFor(() -> !p.dangXuLy && p.bang.getSelectedRow() >= 0
                && text(p, "ten").getText().equals("Nguyễn Minh An mới"));
        ok(p.bang.getValueAt(p.bang.getSelectedRow(), 0).equals(an.getMaBN())
                && !text(p, "ten").isEditable(), "Lưu thông tin giữ bệnh nhân được chọn và trở lại chế độ xem");
    }

    static void phanCong() throws Exception {
        NhanVien nhaSi = nhanVien("NV003", "Nguyễn Minh Anh", ChucVu.NHA_SI);
        NhanVien leTan = nhanVien("NV002", "Nguyễn Lễ Tân", ChucVu.LE_TAN);
        NhanVien quanLy = nhanVien("NV001", "Nguyễn Quản Lý", ChucVu.NHAN_VIEN_QUAN_LY);
        NhanVien yTa = nhanVien("NV004", "Nguyễn Tường Vi", ChucVu.Y_TA);
        PhongKham phong = new PhongKham(); phong.setMaPhong("PK001"); phong.setTenPhong("Phòng 01");
        var ca = new PhanCong();
        ca.setMaPC("PC-QA"); ca.setNgayLam(ThoiGian.homNay()); ca.setCaLam(CaLam.CHIEU);
        ca.setGioBatDau(LocalTime.MIDNIGHT); ca.setGioKetThuc(LocalTime.MAX.withNano(0));
        ca.setNhanVien(nhaSi); ca.setPhong(phong);
        var caQuanLy = new PhanCong();
        caQuanLy.setMaPC("PC-QA-QL"); caQuanLy.setNgayLam(ca.getNgayLam()); caQuanLy.setCaLam(ca.getCaLam());
        caQuanLy.setGioBatDau(ca.getGioBatDau()); caQuanLy.setGioKetThuc(ca.getGioKetThuc());
        caQuanLy.setNhanVien(quanLy); caQuanLy.setPhong(phong);
        LocalDate homNay = ca.getNgayLam();
        LocalDate ngayKhac = homNay.getDayOfWeek() == DayOfWeek.MONDAY ? homNay.plusDays(1) : homNay.minusDays(1);
        var caNgayKhac = new PhanCong("PC-QA-KHAC", nhaSi, phong, ngayKhac,
                LocalTime.of(8,0), LocalTime.NOON, CaLam.SANG, "Kiểm tra ngày khác");
        LocalDate dauTuan = homNay.with(DayOfWeek.MONDAY);
        var caTuanTruoc = new PhanCong("PC-QA-TRUOC", nhaSi, phong, dauTuan.minusWeeks(1),
                LocalTime.of(8,0), LocalTime.NOON, CaLam.SANG, "");
        var caTuanSau = new PhanCong("PC-QA-SAU", nhaSi, phong, dauTuan.plusDays(13),
                LocalTime.of(8,0), LocalTime.NOON, CaLam.SANG, "");
        PhongKham banLeTan = new PhongKham("P001", "Bàn lễ tân", true);
        var caYTa = new PhanCong("PC-YT", yTa, phong, homNay,
                LocalTime.of(8, 0), LocalTime.NOON, CaLam.SANG, "");
        var caLeTan = new PhanCong("PC-LT", leTan, banLeTan, homNay,
                LocalTime.of(8, 0), LocalTime.NOON, CaLam.SANG, "");
        var caLeTanChieu = new PhanCong("PC-LT-CHIEU", leTan, banLeTan, ngayKhac,
                LocalTime.of(13, 0), LocalTime.of(17, 0), CaLam.CHIEU, "");
        var caLeTanToi = new PhanCong("PC-LT-TOI", leTan, banLeTan, homNay,
                LocalTime.of(18, 0), LocalTime.of(22, 0), CaLam.TOI, "");
        var khoangDaTai = new java.util.concurrent.atomic.AtomicReference<List<LocalDate>>();
        var phanCongDaLuu = new java.util.concurrent.atomic.AtomicReference<PhanCong>();
        var xacNhanBoNhap = new java.util.concurrent.atomic.AtomicReference<Boolean>();
        int cotHomNay = homNay.getDayOfWeek().getValue() - 1;
        int cotNgayKhac = ngayKhac.getDayOfWeek().getValue() - 1;
        PhanCongBUS bus = new PhanCongBUS(null) {
            @Override public List<PhongKham> layPhong() {
                return List.of(phong, banLeTan);
            }
            @Override public List<PhanCong> layDanhSach(LocalDate tu, LocalDate den) {
                khoangDaTai.set(List.of(tu, den));
                return List.of(ca, caQuanLy, caNgayKhac, caTuanTruoc, caTuanSau, caYTa, caLeTan, caLeTanChieu, caLeTanToi);
            }
            @Override public String luu(PhanCong pc) {
                phanCongDaLuu.set(pc);
                return "PC-MOI";
            }
        };
        NhanSuBUS nhanSu = new NhanSuBUS(null) {
            @Override public List<NhanVien> layDanhSach() { return List.of(quanLy, leTan, nhaSi, yTa); }
        };
        PhanCongGUI p = edt(() -> new PhanCongGUI(bus, nhanSu) {
            @Override protected boolean boNhap() {
                Boolean xacNhan = xacNhanBoNhap.get();
                return xacNhan != null ? xacNhan : super.boNhap();
            }
        });
        waitFor(() -> p.bang.getRowCount() == 2);
        edt(() -> {
            var nguoi = (JComboBox<?>)get(p, "nv");
            var tabs = (JTabbedPane)get(p, "tabVaiTro");
            ok(tabs.getTabCount() == 3 && tabs.getTitleAt(0).equals("Nha sĩ")
                    && tabs.getTitleAt(1).equals("Y tá") && tabs.getTitleAt(2).equals("Lễ tân")
                    && nguoi.getItemCount() == 1 && nguoi.getItemAt(0) == nhaSi,
                    "Ba tab chức vụ và mặc định chỉ chọn nha sĩ");
            ok(p.bang.getColumnCount() == 7 && p.bang.getColumnName(0).contains("T2")
                    && p.bang.getColumnName(6).contains("CN")
                    && p.bang.getValueAt(1,cotHomNay) == ca && p.bang.getValueAt(0,cotNgayKhac) == caNgayKhac
                    && khoangDaTai.get().equals(List.of(dauTuan, dauTuan.plusDays(6))),
                    "Mặc định tải và hiển thị đủ tuần từ Thứ Hai đến Chủ nhật");
            tabs.setSelectedIndex(1);
            ok(p.bang.getRowCount() == 1 && p.bang.getValueAt(0, cotHomNay) == caYTa
                    && p.bang.getValueAt(0, cotNgayKhac) == null && nguoi.getItemCount() == 1 && nguoi.getItemAt(0) == yTa
                    && SwingUtilities.isDescendingFrom(p.bang, tabs.getSelectedComponent()),
                    "Tab Y tá chỉ hiện lịch và danh sách nhân viên y tá");
            var dinhMuc = (JPanel)get(p, "dinhMuc");
            var tieuDeForm = (JLabel)get(p, "tieuDeForm");
            ok(children(dinhMuc.getComponent(0)).stream().anyMatch(c -> c instanceof JLabel l && l.getText().equals("1/3"))
                    && tieuDeForm.getText().equals("Phân công y tá"), "Định mức và tiêu đề form đi theo tab Y tá");
            tabs.setSelectedIndex(2);
            ok(p.bang.getRowCount() == 3 && p.bang.getValueAt(0, cotHomNay) == caLeTan
                    && p.bang.getValueAt(0, cotNgayKhac) == null && nguoi.getItemCount() == 1 && nguoi.getItemAt(0) == leTan
                    && SwingUtilities.isDescendingFrom(p.bang, tabs.getSelectedComponent()),
                    "Tab Lễ tân chỉ hiện lịch và danh sách nhân viên lễ tân");
            ok(p.bang.getValueAt(1, cotHomNay) == null && p.bang.getValueAt(1, cotNgayKhac) == caLeTanChieu
                    && p.bang.getValueAt(2, cotHomNay) == caLeTanToi,
                    "Ngày thiếu ca chiều vẫn giữ ca tối đúng hàng");
            ok(children(dinhMuc.getComponent(0)).stream().anyMatch(c -> c instanceof JLabel l && l.getText().equals("1/1"))
                    && tieuDeForm.getText().equals("Phân công lễ tân"), "Định mức P001 và tiêu đề form ở tab Lễ tân");
            tabs.setSelectedIndex(0);
            nutTheoTen(p,"‹ Tuần trước").doClick(0);
            return null;
        });
        waitFor(() -> p.bang.getRowCount()==1 && p.bang.getValueAt(0,0)==caTuanTruoc);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan.minusDays(7), dauTuan.minusDays(1))),
                    "Tuần trước lùi đúng bảy ngày và tải đủ tuần");
            nutTheoTen(p,"Tuần sau ›").doClick(0);
            return null;
        });
        waitFor(() -> p.bang.getRowCount()==2 && p.bang.getValueAt(0,cotNgayKhac)==caNgayKhac);
        edt(() -> { nutTheoTen(p,"Tuần sau ›").doClick(0); return null; });
        waitFor(() -> p.bang.getRowCount()==1 && p.bang.getValueAt(0,6)==caTuanSau);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan.plusDays(7), dauTuan.plusDays(13))),
                    "Tuần sau tiến đúng bảy ngày và hiển thị ca Chủ nhật");
            var boChon = (BoChonNgay)get(p,"ngayXem");
            boChon.setNgay(LocalDate.of(2027,1,1));
            boChon.postActionEvent();
            return null;
        });
        waitFor(() -> !p.dangXuLy);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(LocalDate.of(2026,12,28),LocalDate.of(2027,1,3)))
                    && p.bang.getColumnName(0).contains("28/12") && p.bang.getColumnName(6).contains("03/01"),
                    "Chọn ngày tải tuần tương ứng qua ranh giới năm");
            nutTheoTen(p,"Tuần này").doClick(0);
            return null;
        });
        waitFor(() -> p.bang.getRowCount()==2 && p.bang.getValueAt(0,cotNgayKhac)==caNgayKhac);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan,dauTuan.plusDays(6))), "Tuần này trở về tuần hiện tại");
            return null;
        });
        edt(() -> {
            text(p,"tim").setText("NV001"); text(p,"tim").postActionEvent();
            ok(p.bang.getRowCount() == 0 && ((JLabel)get(p,"trong")).isVisible(),
                    "Tìm Quản lý không hiện phân công và có trạng thái trống");
            text(p,"tim").setText(""); text(p,"tim").postActionEvent();
            p.bang.changeSelection(1, cotHomNay, false, false);
            return null;
        });
        waitFor(() -> text(p,"ma").getText().equals("PC-QA"));
        edt(() -> {
            if (!ThoiGian.bayGio().toLocalTime().isAfter(LocalTime.of(23, 59, 58))) {
                ok(p.sua.isEnabled() && !button(p,"huy").isEnabled(), "Ca đang diễn ra có nút sửa và khóa hủy");
                p.sua.doClick(0);
                ok(!text(p,"tuGio").isEditable() && !text(p,"denGio").isEditable(), "Giờ ca đang diễn ra chỉ đọc");
                p.moi.doClick(0);
            }
            p.them.doClick(0);
            ((JComboBox<?>)get(p, "ca")).setSelectedItem(CaLam.CHIEU);
            ok(LocalTime.parse(text(p,"tuGio").getText()).equals(CaLam.CHIEU.getGioSomNhat())
                    && LocalTime.parse(text(p,"denGio").getText()).equals(CaLam.CHIEU.getGioMuonNhat()),
                    "Giờ cố định ca chiều lấy từ CaLam");
            ((JComboBox<?>)get(p, "ca")).setSelectedItem(CaLam.TOI);
            ok("18:00".equals(text(p,"tuGio").getText()) && "22:00".equals(text(p,"denGio").getText()),
                    "Chọn ca tối hiện giờ 18:00–22:00");
            var nguoi = (JComboBox<?>)get(p, "nv");
            nguoi.setSelectedItem(nhaSi);
            var comboPhong = (JComboBox<?>)get(p,"pk");
            ok(comboPhong.isEnabled() && java.util.stream.IntStream.range(0,comboPhong.getItemCount())
                    .noneMatch(i -> comboPhong.getItemAt(i) instanceof PhongKham ban && ban.isBanLeTan()),
                    "Nha sĩ chỉ chọn phòng khám");
            text(p, "ghiChu").setText("Bản nháp phân công");
            var tabs = (JTabbedPane)get(p, "tabVaiTro");
            xacNhanBoNhap.set(false);
            tabs.setSelectedIndex(2);
            ok(tabs.getSelectedIndex() == 0 && p.dangSua && text(p, "ghiChu").getText().equals("Bản nháp phân công"),
                    "Từ chối bỏ bản nháp giữ tab và form đang sửa");
            xacNhanBoNhap.set(true);
            tabs.setSelectedIndex(2);
            xacNhanBoNhap.set(null);
            ok(!p.dangSua && text(p, "ghiChu").getText().isEmpty() && text(p, "ma").getText().isEmpty(),
                    "Chuyển tab đã xác nhận bỏ bản nháp và bỏ chọn phân công cũ");
            p.them.doClick(0);
            nguoi.setSelectedItem(leTan);
            ok(!comboPhong.isEnabled() && comboPhong.getSelectedItem() == banLeTan, "Lễ tân tự chọn bàn P001");
            p.luu.doClick(0);
            return null;
        });
        waitFor(() -> phanCongDaLuu.get() != null && !p.dangXuLy);
        edt(() -> {
            var tabs = (JTabbedPane)get(p, "tabVaiTro");
            ok(tabs.getSelectedIndex() == 2 && phanCongDaLuu.get().getNhanVien() == leTan
                    && phanCongDaLuu.get().getPhong() == banLeTan, "Lưu đúng vai trò và giữ tab Lễ tân");
            ((BoChonNgay)get(p,"ngayXem")).setNgay(homNay);
            ((BoChonNgay)get(p,"ngayXem")).postActionEvent();
            tabs.setSelectedIndex(0);
            ok(tabs.getSelectedIndex() == 2, "Giữ tab trong lúc đang tải dữ liệu");
            return null;
        });
        waitFor(() -> !p.dangXuLy);
        edt(() -> {
            ((JTabbedPane)get(p, "tabVaiTro")).setSelectedIndex(0);
            return null;
        });
        for (int[] size : new int[][] {{1366, 768}, {1920, 1080}}) {
            render(p, size[0] - 208, caoVungQuanLy(size[1]), "phan-cong-" + size[0] + ".png");
            edt(() -> {
                JButton huy = button(p,"huy");
                var tabs = (JTabbedPane)get(p, "tabVaiTro");
                Rectangle dau = tabs.getBoundsAt(0), cuoi = tabs.getBoundsAt(2);
                ok(dau.height >= 38 && cuoi.y == dau.y && cuoi.x + cuoi.width <= tabs.getWidth(),
                        "Ba tab chức vụ nằm trọn một hàng tại " + size[0]);
                JScrollPane ds = (JScrollPane)SwingUtilities.getAncestorOfClass(JScrollPane.class, p.bang);
                ok(ds.getViewport().getWidth() == p.bang.getColumnModel().getTotalColumnWidth()
                                && !ds.getHorizontalScrollBar().isVisible(), "Bảng tự dàn hết chiều rộng tại " + size[0]);
                ok(huy.getY() == p.luu.getY() && p.moi.getY() == p.luu.getY()
                                && p.luu.getWidth() >= p.luu.getMinimumSize().width
                                && huy.getWidth() >= huy.getMinimumSize().width
                                && huy.getParent().getHeight() >= huy.getHeight()
                                && p.luu.getVisibleRect().contains(0, 0, p.luu.getWidth(), p.luu.getHeight()),
                        "Làm mới, Hủy, Lưu nằm cùng hàng và đủ rộng tại " + size[0]);
                return null;
            });
        }
        LichCaNhanGUI caNhan = edt(() -> new LichCaNhanGUI(new PhanCongBUS(null) {
            @Override public List<PhanCong> layDanhSach(LocalDate tu, LocalDate den) {
                khoangDaTai.set(List.of(tu, den));
                return List.of(ca, caNgayKhac, caTuanTruoc, caTuanSau);
            }
        }));
        waitFor(() -> caNhan.bang.getRowCount()==1);
        render(caNhan, 1366 - 208, 768 - 84, "lich-ca-nhan-tuan.png");
        edt(() -> {
            ok("Lịch tuần".equals(((JComboBox<?>)get(caNhan,"kieu")).getSelectedItem())
                    && khoangDaTai.get().equals(List.of(dauTuan, dauTuan.plusDays(6)))
                    && caNhan.bang.getColumnCount()==7 && caNhan.bang.getValueAt(0,cotHomNay)==ca
                    && caNhan.bang.getValueAt(0,cotNgayKhac)==caNgayKhac, "Lịch cá nhân mặc định tải ca cả tuần hiện tại");
            caNhan.bang.changeSelection(0,cotNgayKhac,false,false);
            return null;
        });
        waitFor(() -> children(caNhan.form).stream().anyMatch(x ->
                x instanceof JTextField t && t.getText().equals("Kiểm tra ngày khác")));
        edt(() -> {
            ok(caNhan.bang.getSelectedColumn()==cotNgayKhac, "Lịch cá nhân chọn đúng chi tiết ca ở cột ngày khác");
            var truoc = nutTheoTen(caNhan,"‹ Tuần trước");
            ok(truoc.getParent().isVisible() && truoc.getY()==nutTheoTen(caNhan,"Tuần sau ›").getY(),
                    "Lịch tuần hiện các nút điều hướng trên một hàng");
            truoc.doClick(0);
            return null;
        });
        waitFor(() -> !caNhan.dangXuLy && caNhan.bang.getRowCount()==1);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan.minusWeeks(1), dauTuan.minusDays(1)))
                    && caNhan.bang.getValueAt(0,0)==caTuanTruoc
                    && ((BoChonNgay)get(caNhan,"ngay")).getNgay().equals(homNay.minusWeeks(1)),
                    "Tuần trước cập nhật ngày xem và tải lịch cá nhân lùi một tuần");
            nutTheoTen(caNhan,"Tuần này").doClick(0);
            return null;
        });
        waitFor(() -> !caNhan.dangXuLy && caNhan.bang.getRowCount()==1);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan, dauTuan.plusDays(6)))
                    && caNhan.bang.getValueAt(0,cotHomNay)==ca
                    && ((BoChonNgay)get(caNhan,"ngay")).getNgay().equals(homNay),
                    "Tuần này trả lịch cá nhân về tuần hiện tại");
            nutTheoTen(caNhan,"Tuần sau ›").doClick(0);
            return null;
        });
        waitFor(() -> !caNhan.dangXuLy && caNhan.bang.getRowCount()==1);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan.plusWeeks(1), dauTuan.plusDays(13)))
                    && caNhan.bang.getValueAt(0,6)==caTuanSau
                    && ((BoChonNgay)get(caNhan,"ngay")).getNgay().equals(homNay.plusWeeks(1)),
                    "Tuần sau cập nhật ngày xem và tải lịch cá nhân tiến một tuần");
            nutTheoTen(caNhan,"Hôm nay").doClick(0);
            return null;
        });
        waitFor(() -> !caNhan.dangXuLy && caNhan.bang.getRowCount()==1);
        edt(() -> {
            ok("Lịch ngày".equals(((JComboBox<?>)get(caNhan,"kieu")).getSelectedItem())
                    && khoangDaTai.get().equals(List.of(homNay, homNay)) && caNhan.bang.getValueAt(0,cotNgayKhac)==null
                    && !nutTheoTen(caNhan,"Tuần này").getParent().isVisible(),
                    "Nút Hôm nay chuyển sang lịch ngày và ẩn điều hướng tuần");
            return null;
        });
    }

    static void nhanSu() throws Exception {
        NhanVien homNay = nhanVien("NV101", "Nhân viên có ca", ChucVu.NHA_SI);
        NhanVien khongCa = nhanVien("NV102", "Nhân viên ngoài lịch hôm nay", ChucVu.Y_TA);
        NhanVien daNghi = nhanVien("NV103", "Nhân viên đã nghỉ", ChucVu.LE_TAN);
        NhanVien daKhoa = nhanVien("NV104", "Nhân viên đã khóa", ChucVu.LE_TAN);
        daNghi.setTrangThaiLamViec(false);
        daKhoa.setTrangThaiLamViec(false);
        NhanSuBUS bus = new NhanSuBUS(null) {
            @Override public List<ThongTinNhanSu> layThongTinNhanSu() {
                return List.of(new ThongTinNhanSu(homNay, true, true), new ThongTinNhanSu(khongCa, false, true),
                        new ThongTinNhanSu(daNghi, false, true), new ThongTinNhanSu(daKhoa, true, false));
            }
        };
        NhanSuGUI p = edt(() -> new NhanSuGUI(bus));
        waitFor(() -> !p.dangXuLy && p.bang.getRowCount() == 1);
        render(p, 1366 - 208, caoVungQuanLy(768), "nhan-su-co-ca-hom-nay.png");
        edt(() -> {
            JScrollPane cuonForm = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, p.form);
            ok(p.form.getWidth() <= cuonForm.getViewport().getWidth(), "Form nhân sự dùng trọn chiều ngang ở 1366");
            var trangThai = (JComboBox<?>)get(p, "locTrangThai");
            var locCa = (JComboBox<?>)get(p, "locCa");
            var locChucVu = (JComboBox<?>)get(p, "locChucVu");
            JTextField tim = text(p, "tim");
            ok("Đang hoạt động".equals(trangThai.getSelectedItem()) && "Có ca hôm nay".equals(locCa.getSelectedItem())
                    && "NV101".equals(p.bang.getValueAt(0, 0)),
                    "Nhân sự mặc định chỉ hiện người đang hoạt động có ca hôm nay");
            ok(children(p.form).stream().noneMatch(c -> c instanceof JButton b && b.getText().equals("Khóa tài khoản")),
                    "Form nhân sự giữ trạng thái tài khoản và bỏ nút khóa riêng");
            locCa.setSelectedItem("Tất cả nhân viên");
            ok(p.bang.getRowCount() == 2 && "NV102".equals(p.bang.getValueAt(1, 0)),
                    "Phạm vi tất cả nhân viên hiện người không có ca hôm nay");
            locCa.setSelectedItem("Có ca hôm nay");
            trangThai.setSelectedItem("Đã nghỉ việc");
            ok("Tất cả nhân viên".equals(locCa.getSelectedItem()) && p.bang.getRowCount() == 2,
                    "Lọc Đã nghỉ việc tìm được cả người không có ca");
            ok("Chưa khóa".equals(p.bang.getValueAt(0, 5)) && "Đã khóa".equals(p.bang.getValueAt(1, 5)),
                    "Bảng hiển thị đúng trạng thái tài khoản đã nghỉ việc");
            locChucVu.setSelectedItem("Lễ tân");
            tim.dispatchEvent(new MouseEvent(tim, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(),
                    0, 8, 8, 1, false, MouseEvent.BUTTON1));
            ok("Tất cả".equals(locChucVu.getSelectedItem()) && "Tất cả".equals(trangThai.getSelectedItem())
                    && "Tất cả nhân viên".equals(locCa.getSelectedItem()) && p.bang.getRowCount() == 4,
                    "Bấm ô tìm kiếm mở rộng cả ba bộ lọc ngay khi ô còn trống");
            tim.setText("NV103");
            ok(p.bang.getRowCount() == 1 && "NV103".equals(p.bang.getValueAt(0, 0)),
                    "Tìm được nhân viên đã nghỉ và không có ca hôm nay");
            tim.setText("");
            ok("Tất cả".equals(locChucVu.getSelectedItem()) && "Đang hoạt động".equals(trangThai.getSelectedItem())
                    && "Có ca hôm nay".equals(locCa.getSelectedItem()) && p.bang.getRowCount() == 1
                    && "NV101".equals(p.bang.getValueAt(0, 0)), "Xóa từ khóa đưa cả ba bộ lọc về mặc định");
            tim.setText("NV102");
            ok("Tất cả".equals(trangThai.getSelectedItem()) && "Tất cả nhân viên".equals(locCa.getSelectedItem())
                    && p.bang.getRowCount() == 1 && "NV102".equals(p.bang.getValueAt(0, 0)),
                    "Nhập bằng bàn phím cũng tìm được nhân viên ngoài lịch");
            tim.setText("");
            tim.dispatchEvent(new MouseEvent(tim, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(),
                    0, 8, 8, 1, false, MouseEvent.BUTTON1));
            FocusEvent roiO = new FocusEvent(tim, FocusEvent.FOCUS_LOST);
            for (var nghe : tim.getFocusListeners()) nghe.focusLost(roiO);
            ok("Đang hoạt động".equals(trangThai.getSelectedItem()) && "Có ca hôm nay".equals(locCa.getSelectedItem()),
                    "Rời ô tìm kiếm trống khôi phục phạm vi mặc định");
            return null;
        });
    }

    static void dichVu() throws Exception {
        var coBan = new DichVu("DV001", "Khám răng", "Lần", BigDecimal.valueOf(150000), 15, "", true);
        var layCao = new DichVu("DV002", "Lấy cao răng", "Lần", BigDecimal.valueOf(250000), 30, "", true);
        var tram = new DichVu("DV003", "Trám răng", "Răng", BigDecimal.valueOf(450000), 45, "", false);
        var capNhat = new ArrayList<String>();
        DichVuBUS bus = new DichVuBUS(null) {
            @Override public List<DichVu> layDanhSach() {
                return List.of(coBan, layCao, tram);
            }

            @Override public void capNhatTrangThai(String maDV, boolean dangApDung) throws SQLException {
                capNhat.add(maDV + "=" + dangApDung);
                if ("DV003".equals(maDV))
                    throw new SQLException("Lỗi lưu trạng thái thử nghiệm.");
            }
        };
        DichVuGUI p = edt(() -> new DichVuGUI(null, bus));
        waitFor(() -> !p.dangXuLy && p.model.getRowCount() == 3);
        var loc = (JComboBox<?>) get(p, "locThai");
        edt(() -> {
            ok("Chọn trạng thái".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 0,
                    "Danh sách dịch vụ mặc định trống");
            text(p, "tim").setText("dv003");
            ok("Chọn trạng thái".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 1,
                    "Nhập bằng bàn phím không tự đổi trạng thái của bộ lọc dịch vụ");
            text(p, "tim").setText("");
            bamOTim(text(p, "tim"));
            ok("Đang áp dụng".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 2,
                    "Bấm ô tìm dịch vụ tự chọn Đang áp dụng khi chưa chọn trạng thái");
            text(p, "tim").setText("dv002");
            ok("Đang áp dụng".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 1
                    && "DV002".equals(p.bang.getValueAt(0, 0)),
                    "Tìm dịch vụ khớp trong trạng thái đang áp dụng");
            text(p, "tim").setText("dv003");
            ok("Đang áp dụng".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 0,
                    "Thay toàn bộ từ khóa không đưa dịch vụ ngừng áp dụng vào kết quả");
            text(p, "tim").setText("");
            return null;
        });
        edt(() -> {
            ok("Chọn trạng thái".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 0,
                    "Xóa từ khóa đưa bảng dịch vụ về mặc định trống");
            loc.setSelectedItem("Tất cả");
            bamOTim(text(p, "tim"));
            text(p, "tim").setText("dv003");
            ok("Tất cả".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 1
                    && "DV003".equals(p.bang.getValueAt(0, 0)),
                    "Chọn Tất cả rồi bấm lại ô tìm vẫn tìm được dịch vụ ngừng áp dụng");
            var hienTatCa = nutHienTatCa(p.loc);
            hienTatCa.doClick(0);
            ok(hienTatCa.isSelected() && "Tất cả".equals(loc.getSelectedItem()) && text(p, "tim").getText().isEmpty()
                    && p.bang.getRowCount() == 3 && Boolean.FALSE.equals(p.bang.getValueAt(2, 5)),
                    "Nút Hiển thị tất cả xóa từ khóa và hiện dịch vụ ở mọi trạng thái");
            ok(!p.bang.isCellEditable(0, 5), "Giữ trạng thái áp dụng của dịch vụ khám cơ bản");
            hienTatCa.doClick(0);
            ok(!hienTatCa.isSelected() && "Tất cả".equals(loc.getSelectedItem())
                    && "dv003".equals(text(p, "tim").getText()) && p.bang.getRowCount() == 1,
                    "Tắt Hiển thị tất cả khôi phục từ khóa và trạng thái trong quản lý dịch vụ");
            text(p, "tim").setText("");
            hienTatCa.doClick(0);
            hienTatCa.doClick(0);
            ok(!hienTatCa.isSelected() && "Chọn trạng thái".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 0,
                    "Tắt Hiển thị tất cả đưa bảng dịch vụ về trống khi bộ lọc trước đó đã hiện tất cả");
            hienTatCa.doClick(0);
            return null;
        });
        render(p, 1366 - 208, caoVungQuanLy(768), "dich-vu-trang-thai.png");
        edt(() -> {
            loc.setSelectedItem("Đang áp dụng");
            p.bang.getRowSorter().setSortKeys(List.of(new RowSorter.SortKey(0, SortOrder.DESCENDING)));
            ok(!nutHienTatCa(p.loc).isSelected() && p.bang.getRowCount() == 2 && "DV002".equals(p.bang.getValueAt(0, 0)),
                    "Lọc và sắp xếp danh sách dịch vụ trước khi đổi trạng thái");
            p.bang.setRowSelectionInterval(0, 0);
            tichTrangThai(p, 0, 5);
            return null;
        });
        waitFor(() -> !p.dangXuLy);
        edt(() -> {
            ok(capNhat.equals(List.of("DV002=false")) && p.bang.getRowCount() == 1 && text(p, "ma").getText().isEmpty(),
                    "Bỏ tích ghi đúng dịch vụ và đưa dòng ra khỏi bộ lọc đang áp dụng");
            loc.setSelectedItem("Tất cả");
            p.bang.setRowSelectionInterval(1, 1);
            tichTrangThai(p, 1, 5);
            return null;
        });
        waitFor(() -> !p.dangXuLy);
        edt(() -> {
            ok(capNhat.equals(List.of("DV002=false", "DV002=true"))
                    && Boolean.TRUE.equals(p.bang.getValueAt(1, 5))
                    && "Đang áp dụng".equals(((JComboBox<?>) get(p, "trangThai")).getSelectedItem()),
                    "Tích lại lưu ngay và đồng bộ trạng thái trên form dịch vụ");
            loc.setSelectedItem("Ngừng áp dụng");
            tichTrangThai(p, 0, 5);
            return null;
        });
        waitFor(() -> !p.dangXuLy);
        edt(() -> {
            ok(capNhat.equals(List.of("DV002=false", "DV002=true", "DV003=true")) && p.bang.getRowCount() == 1
                    && Boolean.FALSE.equals(p.bang.getValueAt(0, 5)) && p.thongBao.getText().contains("Lỗi lưu"),
                    "Lỗi lưu giữ trạng thái cũ và báo lỗi trên màn dịch vụ");
            return null;
        });
    }

    private static void tichTrangThai(ManHinhGUI p, int dong, int cot) {
        if (!p.bang.editCellAt(dong, cot))
            throw new AssertionError("Không mở được ô tích trạng thái");
        ((JCheckBox) p.bang.getEditorComponent()).doClick(0);
    }

    static void goiDieuTri() throws Exception {
        var kham = new DichVu("DV001", "Khám răng", "Lần", BigDecimal.valueOf(150000), 15, "", true);
        var layCao = new DichVu("DV002", "Lấy cao răng", "Lần", BigDecimal.valueOf(250000), 30, "", true);
        var tram = new DichVu("DV003", "Trám răng", "Răng", BigDecimal.valueOf(450000), 45, "", false);
        var goiVeSinh = new GoiDieuTri("GOI01", "Vệ sinh định kỳ", BigDecimal.valueOf(400000), "", true,
                List.of(kham, layCao));
        var goiTram = new GoiDieuTri("GOI02", "Trám răng sâu", null, "", false, List.of(kham, tram));
        List<GoiDieuTri> goiDaLuu = new ArrayList<>();
        List<String> trangThaiDaLuu = new ArrayList<>();
        GoiDieuTriBUS bus = new GoiDieuTriBUS(null) {
            @Override public List<GoiDieuTri> danhSachQuanLy() {
                var goi = new ArrayList<>(List.of(goiVeSinh, goiTram));
                for (GoiDieuTri g : goiDaLuu) {
                    goi.removeIf(cu -> cu.maGoi().equals(g.maGoi()));
                    goi.add(g);
                }
                return goi;
            }

            @Override public List<DichVu> danhMuc() {
                return List.of(kham, layCao, tram);
            }

            @Override public String luu(GoiDieuTri g) {
                String ma = g.maGoi() == null ? "GOI03" : g.maGoi();
                goiDaLuu.add(new GoiDieuTri(ma, g.ten(), g.gia(), g.ghiChu(), g.dangApDung(), g.cacDichVu()));
                return ma;
            }

            @Override public void capNhatTrangThai(String maGoi, boolean dangApDung) throws SQLException {
                if ("GOI02".equals(maGoi)) throw new SQLException("Lỗi lưu trạng thái gói thử nghiệm.");
                trangThaiDaLuu.add(maGoi + "=" + dangApDung);
            }
        };
        GoiDieuTriGUI p = edt(() -> new GoiDieuTriGUI(bus));
        waitFor(() -> !p.dangXuLy && p.model.getRowCount() == 2);
        var loc = (JComboBox<?>) get(p, "locThai");
        var dichVu = (JList<?>) get(p, "dichVu");
        edt(() -> {
            var timGoi = text(p, "timGoi");
            ok(p.bang.getRowCount() == 0 && dichVu.getModel().getSize() == 0,
                    "Mở Gói điều trị mặc định để trống bảng và dịch vụ bao gồm");
            bamOTim(timGoi);
            ok("Đang áp dụng".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 1,
                    "Bấm ô tìm gói tự chọn Đang áp dụng khi chưa chọn trạng thái");
            timGoi.setText("goi02");
            ok("Đang áp dụng".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 0,
                    "Tìm gói trong trạng thái đang áp dụng bỏ qua gói ngừng áp dụng");
            loc.setSelectedItem("Tất cả");
            bamOTim(timGoi);
            timGoi.setText("trám");
            ok("Tất cả".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 1
                    && "Trám răng sâu".equals(p.bang.getValueAt(0, 0)),
                    "Chọn Tất cả rồi gõ tiếp vẫn tìm được cả gói ngừng áp dụng");
            timGoi.setText("vỆ SINH");
            ok("Tất cả".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 1
                    && "Vệ sinh định kỳ".equals(p.bang.getValueAt(0, 0)),
                    "Tìm gói không phân biệt hoa thường và giữ bộ lọc đã chọn");
            loc.setSelectedItem("Ngừng áp dụng");
            timGoi.setText("");
            ok("Ngừng áp dụng".equals(loc.getSelectedItem()) && p.bang.getRowCount() == 1
                    && "Trám răng sâu".equals(p.bang.getValueAt(0, 0)),
                    "Xóa từ khóa trả lại trạng thái đã chọn trước khi tìm gói");
            timGoi.setText("goi01");
            var hienTatCa = nutHienTatCa(p.loc);
            hienTatCa.doClick(0);
            ok(hienTatCa.isSelected() && "Tất cả".equals(loc.getSelectedItem()) && timGoi.getText().isEmpty()
                    && p.bang.getRowCount() == 2,
                    "Nút Hiển thị tất cả bỏ từ khóa và hiển thị gói ở mọi trạng thái");
            hienTatCa.doClick(0);
            ok(!hienTatCa.isSelected() && "Ngừng áp dụng".equals(loc.getSelectedItem())
                    && "goi01".equals(timGoi.getText()) && p.bang.getRowCount() == 0,
                    "Tắt Hiển thị tất cả khôi phục cả từ khóa và bộ lọc gói");
            hienTatCa.doClick(0);
            p.bang.setRowSelectionInterval(0, 0);
            ok(dichVu.getModel().getSize() == 2 && dichVu.getModel().getElementAt(0) == kham
                    && dichVu.getModel().getElementAt(1) == layCao,
                    "Xem gói chỉ hiển thị các dịch vụ thuộc gói đang chọn");
            var timDV = text(p, "timDichVu");
            timDV.setText("DV003");
            ok(dichVu.getModel().getSize() == 0, "Tìm trong gói bỏ qua dịch vụ ngoài gói");
            timDV.setText("");
            return null;
        });
        render(p, 1366 - 208, caoVungQuanLy(768), "goi-dieu-tri-dich-vu-bao-gom.png");
        edt(() -> {
            p.sua.doClick(0);
            var timDV = text(p, "timDichVu");
            timDV.setText("trám răng");
            ok(dichVu.getModel().getSize() == 1 && dichVu.getModel().getElementAt(0) == tram
                    && p.coTheRoiTrang(), "Tìm thêm dịch vụ theo tên khi sửa và ô tìm kiếm không làm bẩn bản nháp");
            dichVu.setSelectedIndex(0);
            text(p, "timGoi").setText("không tìm thấy");
            ok(p.dangSua && p.bang.getRowCount() == 0 && "Vệ sinh định kỳ".equals(text(p, "ten").getText()),
                    "Lọc bảng ẩn gói đang sửa vẫn giữ bản nháp");
            nutHienTatCa(p.loc).doClick(0);
            p.luu.doClick(0);
            return null;
        });
        waitFor(() -> !p.dangXuLy && !p.dangSua);
        edt(() -> {
            ok(goiDaLuu.getFirst().maGoi().equals("GOI01") && goiDaLuu.getFirst().dichVu()
                    .equals(List.of("DV001", "DV002", "DV003")) && dichVu.getModel().getSize() == 3,
                    "Sửa gói lưu cả dịch vụ vừa thêm và dịch vụ đang ẩn bởi từ khóa");
            p.them.doClick(0);
            text(p, "ten").setText("Gói mới");
            var timDV = text(p, "timDichVu");
            timDV.setText("DV001");
            dichVu.setSelectedIndex(0);
            timDV.setText("DV003");
            dichVu.setSelectedIndex(0);
            timDV.setText("DV001");
            ok(dichVu.isSelectedIndex(0), "Đổi từ khóa rồi quay lại vẫn thấy dịch vụ đã chọn");
            dichVu.clearSelection();
            p.luu.doClick(0);
            return null;
        });
        waitFor(() -> !p.dangXuLy && !p.dangSua);
        edt(() -> {
            ok(goiDaLuu.getLast().maGoi().equals("GOI03") && goiDaLuu.getLast().dichVu().equals(List.of("DV003"))
                    && dichVu.getModel().getSize() == 1 && dichVu.getModel().getElementAt(0) == tram,
                    "Thêm gói lưu đúng dịch vụ còn chọn và mở chi tiết của gói đã lưu");
            loc.setSelectedItem("Đang áp dụng");
            text(p, "timGoi").setText("goi01");
            p.bang.setRowSelectionInterval(0, 0);
            tichTrangThai(p, 0, 3);
            return null;
        });
        waitFor(() -> !p.dangXuLy);
        edt(() -> {
            ok(trangThaiDaLuu.equals(List.of("GOI01=false")) && p.bang.getRowCount() == 0
                    && text(p, "ten").getText().isEmpty(), "Bỏ tích ghi đúng gói và lọc ra khỏi Đang áp dụng");
            loc.setSelectedItem("Tất cả");
            p.bang.setRowSelectionInterval(0, 0);
            var apDung = (JCheckBox) get(p, "apDung");
            ok(!apDung.isSelected() && Boolean.FALSE.equals(p.bang.getValueAt(0, 3)),
                    "Gói đã tắt hiển thị đồng nhất trong bảng và form");
            text(p, "timDichVu").setText("DV001");
            tichTrangThai(p, 0, 3);
            return null;
        });
        waitFor(() -> !p.dangXuLy);
        edt(() -> {
            ok(trangThaiDaLuu.equals(List.of("GOI01=false", "GOI01=true")) && Boolean.TRUE.equals(p.bang.getValueAt(0, 3))
                    && ((JCheckBox) get(p, "apDung")).isSelected() && dichVu.getModel().getSize() == 1,
                    "Tích lại lưu ngay và giữ bộ lọc dịch vụ trong form gói");
            text(p, "timGoi").setText("goi02");
            tichTrangThai(p, 0, 3);
            return null;
        });
        waitFor(() -> !p.dangXuLy);
        edt(() -> {
            ok(Boolean.FALSE.equals(p.bang.getValueAt(0, 3)) && p.thongBao.getText().contains("Lỗi lưu trạng thái"),
                    "Lỗi lưu trạng thái gói giữ ô tích cũ và hiện thông báo");
            return null;
        });
    }

    static void quanLyBenhNhan() throws Exception {
        var an = new BenhNhan("BN26120001", "Vũ Minh An", true, LocalDate.of(1998, 5, 12),
                "0900000001", "Quận 3, TP.HCM");
        var chi = new BenhNhan("BN26120002", "Trần Hà Chi", false, LocalDate.of(2000, 3, 24),
                "0900000002", "");
        var hoSo = new HoSoBenhAn("HS26120001", an, "Ghi nhận tiền sử", "Dị ứng đã ghi nhận", "Kiểm tra hồ sơ",
                LocalDateTime.of(2026, 12, 1, 9, 0), LocalDateTime.of(2026, 12, 2, 13, 30), 1);
        var phieu = new PhieuKham();
        phieu.setMaPhieuKham("PK-QA01");
        phieu.setBenhNhan(an);
        phieu.setNhaSi(nhanVien("NV401", "Nha sĩ kiểm thử", ChucVu.NHA_SI));
        phieu.setNgayKham(LocalDate.of(2026, 12, 2));
        phieu.setLyDo("Tái khám");
        phieu.setChanDoan("Nội dung chẩn đoán kiểm thử");
        List<BenhNhan> daSua = new ArrayList<>();
        HoSoBenhNhanBUS bus = new HoSoBenhNhanBUS(null) {
            @Override public List<ThongTinBenhNhan> layDanhSachQuanLy() {
                return List.of(new ThongTinBenhNhan(an, hoSo), new ThongTinBenhNhan(chi, null));
            }

            @Override public BenhAnVaLichSu layBenhAnQuanLy(String maBN) {
                return maBN.equals(an.getMaBN()) ? new BenhAnVaLichSu(hoSo, List.of(phieu))
                        : new BenhAnVaLichSu(null, List.of());
            }

            @Override public void luuQuanLy(BenhNhan b) {
                daSua.add(b);
            }
        };
        var p = edt(() -> new QuanLyBenhNhanGUI(bus));
        waitFor(() -> !p.dangXuLy && p.model.getRowCount() == 2);
        var tabs = (JTabbedPane) get(p, "tabs");
        var loc = (JComboBox<?>) get(p, "locBenhAn");
        var benhAn = get(p, "benhAn");
        var lichSu = (DefaultListModel<?>) get(benhAn, "lichSu");
        var tienSu = (JTextArea) get(benhAn, "tienSu");
        edt(() -> {
            var tim = text(p, "tim");
            ok(p.bang.getRowCount() == 0 && "Chọn tình trạng bệnh án".equals(loc.getSelectedItem())
                    && children(p).stream().noneMatch(c -> c instanceof JButton b && b.getText().startsWith("Thêm")),
                    "Màn quản lý bệnh nhân mở bảng trống và chỉ thao tác trên hồ sơ đã có");
            tim.setText("0900000002");
            ok(p.bang.getRowCount() == 1 && chi.getMaBN().equals(p.bang.getValueAt(0, 0)), "Tìm bệnh nhân theo SĐT");
            tim.setText("minh an");
            ok(p.bang.getRowCount() == 1 && an.getMaBN().equals(p.bang.getValueAt(0, 0)), "Tìm bệnh nhân theo tên");
            tim.setText(hoSo.getMaHSBA());
            ok(p.bang.getRowCount() == 1, "Tìm bệnh nhân theo mã bệnh án");
            tim.setText("");
            ok(p.bang.getRowCount() == 0, "Xóa từ khóa đưa bảng bệnh nhân về trống khi chưa chọn bộ lọc");
            loc.setSelectedItem("Chưa có bệnh án");
            ok(p.bang.getRowCount() == 1 && chi.getMaBN().equals(p.bang.getValueAt(0, 0)), "Lọc bệnh nhân chưa có bệnh án");
            tim.setText("0900000002");
            var hienTatCa = nutHienTatCa(p.loc);
            hienTatCa.doClick(0);
            ok(hienTatCa.isSelected() && "Tất cả".equals(loc.getSelectedItem()) && tim.getText().isEmpty()
                    && p.bang.getRowCount() == 2
                    && an.getMaBN().equals(p.bang.getValueAt(0, 0)),
                    "Hiển thị tất cả bỏ từ khóa và giữ thứ tự bệnh nhân từ SQL");
            hienTatCa.doClick(0);
            ok(!hienTatCa.isSelected() && "Chưa có bệnh án".equals(loc.getSelectedItem())
                    && chi.getSoDienThoai().equals(tim.getText()) && p.bang.getRowCount() == 1
                    && chi.getMaBN().equals(p.bang.getValueAt(0, 0)),
                    "Tắt Hiển thị tất cả khôi phục bộ lọc danh sách bệnh nhân của Quản lý");
            hienTatCa.doClick(0);
            p.bang.setRowSelectionInterval(0, 0);
            ok(an.getHoTen().equals(text(p, "ten").getText()) && !text(p, "ten").isEditable(),
                    "Chọn bệnh nhân hiện đúng thông tin hành chính ở chế độ xem");
            return null;
        });
        render(p, 1366 - 208, caoVungQuanLy(768), "quan-ly-benh-nhan.png");
        edt(() -> {
            ok(p.bang.getColumnModel().getColumn(2).getWidth() >= p.bang.getFontMetrics(p.bang.getFont())
                    .stringWidth(an.getSoDienThoai()) + GiaoDienChung.kichThuoc(16)
                    && p.bang.getColumnModel().getColumn(3).getWidth() >= p.bang.getFontMetrics(p.bang.getFont())
                    .stringWidth("24/03/2000") + GiaoDienChung.kichThuoc(16), "SĐT và ngày sinh nằm trọn cột ở 1366");
            return null;
        });
        edt(() -> { tabs.setSelectedIndex(1); return null; });
        waitFor(() -> lichSu.size() == 1);
        edt(() -> {
            ok(lichSu.get(0) == phieu && tienSu.getText().equals(hoSo.getTienSuBenh()) && !tienSu.isEditable(),
                    "Tab bệnh án hiện tiền sử và lịch sử khám chỉ đọc của người đang chọn");
            var noiDung = HoSoBenhAnPanel.noiDungPhieu(phieu);
            ok(children(noiDung).stream().anyMatch(c -> c instanceof JTextArea o
                    && !o.isEditable() && o.getText().equals(phieu.getChanDoan())), "Phiếu khám hiển thị chẩn đoán chỉ đọc");
            return null;
        });
        render(p, 1920 - 208, caoVungQuanLy(1080), "quan-ly-ho-so-benh-an.png");
        edt(() -> { p.bang.setRowSelectionInterval(1, 1); return null; });
        waitFor(() -> ((JLabel) get(benhAn, "trangThaiBenhAn")).getText().contains("chưa có hồ sơ"));
        edt(() -> {
            ok(lichSu.isEmpty() && tienSu.getText().isEmpty(), "Đổi bệnh nhân xóa thông tin và phiếu khám của người trước");
            tabs.setSelectedIndex(0);
            p.sua.doClick(0);
            ok(!text(p, "ma").isEditable() && text(p, "diaChi").isEditable() && !tienSu.isEditable(),
                    "Chế độ sửa chỉ mở trường hành chính và giữ mã bệnh nhân");
            text(p, "diaChi").setText("Địa chỉ đã sửa");
            p.luu.doClick(0);
            return null;
        });
        waitFor(() -> !p.dangXuLy && !p.dangSua);
        edt(() -> {
            ok(daSua.size() == 1 && daSua.getFirst().getMaBN().equals(chi.getMaBN()) && p.bang.getRowCount() == 2
                    && "Địa chỉ đã sửa".equals(text(p, "diaChi").getText()), "Lưu chỉnh sửa đúng bệnh nhân đã chọn");
            return null;
        });
    }

    static void goiVuotMotCa() throws Exception {
        var f = new Fixture();
        var dvDai = new DichVu("DV004", "Dịch vụ kiểm thử dài", "Lần", BigDecimal.ONE, 230, "", true);
        f.dichVu.add(dvDai);
        f.goiDieuTri.add(new GoiDieuTri("GOIDAi", "Gói cần nhiều lượt", null, null, true,
                List.of(dvDai, f.dichVu.get(1))));
        var p = edt(() -> page(f));
        var cboCa = (JComboBox<?>) get(p, "cboCa");
        var chonGoi = text(p, "chonGoi");
        var danhSach = (DefaultListModel<?>) get(p, "dichVuChon");
        edt(() -> {
            ((BoChonNgay) get(p, "txtNgayXem")).setNgay(ThoiGian.homNay().plusDays(1));
            button(p, "btnThem").doClick(0);
            return null;
        });
        waitFor(() -> chonGoi.isEnabled() && cboCa.getItemCount() > 1);
        edt(() -> {
            chonDanhMuc(p, "chonGoi", "goidai");
            ok(danhSach.size() == 2 && cboCa.getItemCount() == 1
                    && ((JLabel) get(p, "lblThongBao")).getText().contains("vượt một ca"),
                    "Gói dài vẫn đưa đủ dịch vụ vào danh sách và báo vượt ca");
            nutXoaDichVu(p, dvDai.getTenDV()).doClick(0);
            ok(danhSach.size() == 1 && cboCa.getItemCount() > 1,
                    "Bỏ bớt dịch vụ của gói dài khôi phục ca còn trống");
            return null;
        });
    }

    private static void chonDanhMuc(TiepNhanLichHenGUI p, String tenO, String tuKhoa) {
        var o = text(p, tenO);
        o.setText(tuKhoa);
        o.postActionEvent();
    }

    private static JButton nutXoaDichVu(TiepNhanLichHenGUI p, String tenDichVu) {
        return children((Component) get(p, "vungDichVuDaChon")).stream()
                .filter(c -> c instanceof JButton b && ("Bỏ " + tenDichVu).equals(b.getToolTipText()))
                .map(JButton.class::cast).findFirst().orElseThrow();
    }

    private static void bamOTim(JTextField tim) {
        tim.dispatchEvent(new MouseEvent(tim, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(),
                0, 8, 8, 1, false, MouseEvent.BUTTON1));
    }

    private static void boChonNgay() throws Exception {
        edt(() -> {
            LocalDate banDau = LocalDate.of(2026, 11, 12);
            var ngay = new BoChonNgay(banDau);
            var lanChon = new java.util.concurrent.atomic.AtomicInteger();
            ngay.addActionListener(e -> lanChon.incrementAndGet());
            JPopupMenu lich = ngay.taoLich();
            var oNam = (JFormattedTextField) get(lich, "oNam");
            ok("2026".equals(oNam.getText()), "Năm trong ô chọn ngày hiển thị đủ bốn chữ số");
            oNam.selectAll();
            for (char so : "2024".toCharArray()) oNam.replaceSelection(String.valueOf(so));
            button(lich, "chonThang").doClick(0);
            var cacThang = (JToggleButton[]) get(lich, "cacThang");
            ok(cacThang[1].getParent().isVisible() && children(lich).stream().noneMatch(JComboBox.class::isInstance),
                    "Lịch mở lưới tháng ngay trong popup đang dùng");
            cacThang[1].doClick(0);
            ok(!cacThang[1].getParent().isVisible() && "2024".equals(oNam.getText())
                    && nutTheoTen(lich, "29").isEnabled() && banDau.equals(ngay.getNgay()) && lanChon.get()==0,
                    "Đổi tháng giữ năm vừa gõ, hiển thị tháng Hai nhuận và chờ chọn ngày");
            button(lich, "sau").doClick(0);
            ok("2024".equals(oNam.getText()) && button(lich, "chonThang").getText().contains("Tháng 3"),
                    "Mũi tên đổi tháng theo năm đang xem");
            button(lich, "chonThang").doClick(0);
            cacThang[11].doClick(0);
            button(lich, "sau").doClick(0);
            ok("2025".equals(oNam.getText()) && button(lich, "chonThang").getText().contains("Tháng 1"),
                    "Chuyển từ tháng 12 sang tháng 1 cập nhật năm đúng một lần");
            button(lich, "truoc").doClick(0);
            button(lich, "chonThang").doClick(0);
            cacThang[1].doClick(0);
            nutTheoTen(lich, "29").doClick(0);
            ok(LocalDate.of(2024, 2, 29).equals(ngay.getNgay()) && lanChon.get()==1,
                    "Chọn ngày ghi đúng ngày tháng năm và thông báo một lần");

            ngay.setKhoangNgay(LocalDate.of(2024, 2, 10), LocalDate.of(2024, 2, 20));
            JPopupMenu gioiHan = ngay.taoLich();
            ok(!nutTheoTen(gioiHan, "9").isEnabled() && nutTheoTen(gioiHan, "10").isEnabled()
                    && nutTheoTen(gioiHan, "20").isEnabled() && !nutTheoTen(gioiHan, "21").isEnabled(),
                    "Bộ chọn ngày giữ ràng buộc khoảng ngày của từng màn hình");
            ngay.setNgay(LocalDate.of(1900, 1, 1));
            ok(!button(ngay.taoLich(), "truoc").isEnabled(), "Không lùi ra ngoài năm nhỏ nhất của lịch");
            ngay.setNgay(LocalDate.of(2200, 12, 31));
            ok(!button(ngay.taoLich(), "sau").isEnabled(), "Không tiến ra ngoài năm lớn nhất của lịch");
            return null;
        });
    }

    private static void boChonNgayNative() throws Exception {
        var ngay = new BoChonNgay(LocalDate.of(2026, 11, 12));
        JFrame w = edt(() -> {
            var frame = new JFrame("Kiểm thử bộ chọn ngày");
            frame.add(ngay, BorderLayout.NORTH);
            frame.setSize(420, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            frame.toFront();
            return frame;
        });
        try {
            var lich = edt(() -> {
                bamOTim(ngay);
                return (JPopupMenu) MenuSelectionManager.defaultManager().getSelectedPath()[0];
            });
            var oNam = (JFormattedTextField) get(lich, "oNam");
            edt(() -> { oNam.requestFocusInWindow(); return null; });
            waitFor(() -> lich.isShowing() && oNam.isFocusOwner());
            edt(() -> {
                oNam.selectAll();
                oNam.replaceSelection("2034");
                button(lich, "chonThang").doClick(0);
                var thangSau = ((JToggleButton[])get(lich, "cacThang"))[5];
                ok(lich.isShowing() && thangSau.isShowing(), "Chọn tháng hiển thị bên trong cửa sổ lịch");
                thangSau.doClick(0);
                ok(lich.isShowing() && "2034".equals(oNam.getText()), "Đổi tháng vẫn mở lịch và giữ năm đã nhập");
                nutTheoTen(lich, "12").doClick(0);
                ok(!lich.isShowing() && LocalDate.of(2034, 6, 12).equals(ngay.getNgay()), "Chọn ngày đóng lịch và cập nhật ô ngày");
                return null;
            });
        } finally {
            edt(() -> { w.dispose(); return null; });
        }
    }

    private static void chonLichTheoSDT(JTable bang, String sdt) {
        for (int dong = 0; dong < bang.getRowCount(); dong++) {
            if (!sdt.equals(bang.getValueAt(dong, 2))) continue;
            bang.setRowSelectionInterval(dong, dong);
            return;
        }
        throw new AssertionError("Không thấy lịch theo SĐT " + sdt);
    }

    private static NhanVien nhanVien(String ma, String ten, ChucVu chucVu) {
        NhanVien n = new NhanVien();
        n.setMaNV(ma); n.setHoTen(ten); n.setChucVu(chucVu); n.setTrangThaiLamViec(true);
        return n;
    }

    static JButton nutTheoTen(Component goc, String ten) {
        return children(goc).stream().filter(c -> c instanceof JButton b && b.getText().equals(ten))
                .map(c -> (JButton)c).findFirst().orElseThrow();
    }

    private static JToggleButton nutHienTatCa(Component goc) {
        return children(goc).stream().filter(c -> c instanceof JToggleButton b && "Hiển thị tất cả".equals(b.getText()))
                .map(c -> (JToggleButton) c).findFirst().orElseThrow();
    }

    static void suaVaHuy(TiepNhanLichHenGUI p, Fixture f) throws Exception {
        JTable table = (JTable)get(p,"tblNgay");
        JTabbedPane tabs = (JTabbedPane)get(p,"tabLich");
        LocalDate ngay = ThoiGian.homNay().plusDays(1);
        String maLich = f.lich.stream().filter(h -> ngay.equals(h.getNgayHen())).findFirst().orElseThrow().getMaLH();
        int luotLuuTiep = f.luu + 1;
        edt(() -> {
            ((BoChonNgay)get(p,"txtNgayXem")).setNgay(ngay);
            text(p,"txtNgayXem").postActionEvent();
            return null;
        });
        waitFor(() -> table.getRowCount() == 1);
        edt(() -> {
            table.setRowSelectionInterval(0,0);
            tabs.setSelectedIndex(1);
            ok(!button(p,"btnSua").isEnabled() && !button(p,"btnChiTiet").isEnabled(),
                    "Chuyển lịch ngày/tuần xóa thao tác của dòng cũ");
            tabs.setSelectedIndex(0);
            table.setRowSelectionInterval(0,0);
            text(p,"txtLocSDT").setText("0999999999");
            text(p,"txtLocSDT").postActionEvent();
            ok(table.getRowCount() == 0 && !button(p,"btnHuyTrang").isVisible(),
                    "Lọc ẩn lịch đang chọn và bỏ thao tác hủy");
            text(p,"txtLocSDT").setText("");
            text(p,"txtLocSDT").postActionEvent();
            table.setRowSelectionInterval(0,0);
            button(p,"btnSua").doClick(0);
            text(p,"txtLyDo").setText("Sửa chưa lưu");
            button(p,"btnMoi").doClick(0);
            ok(((LichHen)get(p,"lichDangChon")).getMaLH().equals(maLich)
                            && text(p,"txtLyDo").getText().equals("Khám răng định kỳ")
                            && button(p,"btnLuu").getText().equals("Lưu thay đổi"),
                    "Làm mới khi sửa phục hồi bản gốc và giữ chế độ cập nhật");
            return null;
        });
        waitFor(() -> button(p,"btnLuu").isEnabled());
        edt(() -> {
            ok(((JComboBox<?>)get(p,"cboGio")).getSelectedItem().equals("13:00"), "Sửa giữ khung giờ đã lưu còn hợp lệ");
            text(p,"txtLyDo").setText("Lý do đã sửa");
            button(p,"btnLuu").doClick(0);
            return null;
        });
        waitFor(() -> f.luu == luotLuuTiep && !(boolean)get(p,"dangGhi") && table.getRowCount() == 1
                && ((List<?>)get(p,"danhSach")).stream().anyMatch(h -> ((LichHen)h).getLyDoKham().equals("Lý do đã sửa")));
        edt(() -> {
            ok(maLich.equals(f.maGhi), "Lưu thay đổi gửi đúng mã lịch cũ");
            table.setRowSelectionInterval(0,0);
            button(p,"btnHuyTrang").doClick(0);
            return null;
        });
        waitFor(() -> table.getRowCount() == 0 && ((List<?>)get(p,"danhSach")).stream()
                .anyMatch(h -> ((LichHen)h).getTrangThai() == TrangThaiLichHen.DA_HUY));
        edt(() -> {
            ((JComboBox<?>)get(p,"cboLocTrangThai")).setSelectedIndex(2);
            ok(table.getRowCount() == 1 && table.getValueAt(0,5).equals("Đã hủy"),
                    "Hủy lịch giữ bản ghi trong bộ lọc Đã hủy");
            return null;
        });
    }

    static void awaitSnapshot(JComponent p,String name)throws Exception{for(int[] size:new int[][]{{1366,768},{1920,1080}}){render(p,size[0]-208,size[1]-84,name+"-"+size[0]+".png");edt(()->{JTable table=(JTable)get(p,"tblNgay");ok(p.getWidth()>1000&&table.getColumnCount()==7&&table.getColumnName(6).equals("Nguồn lịch"),"Layout "+name+" tại "+size[0]+"×"+size[1]);return null;});}}
    static JFrame preview()throws Exception{return edt(()->{GiaoDienChung.caiDat();Fixture f=new Fixture();var p=page(f);JFrame w=new JFrame("DentaFlow • Kiểm tra UI • Không ghi database");w.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);JPanel root=new JPanel(new BorderLayout());JPanel menu=GiaoDienChung.doc();menu.setOpaque(true);menu.setBackground(Color.WHITE);menu.setPreferredSize(new Dimension(208,0));menu.setBorder(new javax.swing.border.EmptyBorder(24,16,16,16));GiaoDienChung.them(menu,GiaoDienChung.chu("DentaFlow",23,true));GiaoDienChung.them(menu,GiaoDienChung.chu("Lễ tân · KIỂM THỬ UI",12,false));for(String name:List.of("Dashboard","Tiếp nhận & Lịch hẹn","Hồ sơ bệnh nhân","Thu ngân","Lịch làm việc"))GiaoDienChung.them(menu,GiaoDienChung.nut(name,false));root.add(menu,BorderLayout.WEST);JPanel content=new JPanel(new BorderLayout());JLabel header=GiaoDienChung.chu("Lễ tân / Tiếp nhận & Lịch hẹn                       DỮ LIỆU KIỂM THỬ · KHÔNG KẾT NỐI SQL",12,false);header.setBorder(new javax.swing.border.EmptyBorder(16,24,16,24));content.add(header,BorderLayout.NORTH);content.add(p);root.add(content);w.setContentPane(root);w.setSize(1366,768);w.setLocationRelativeTo(null);w.setVisible(true);return w;});}
    static void nativeDialog() throws Exception {
        JFrame w=preview();
        var p=edt(()->children(w).stream().filter(c->c instanceof TiepNhanLichHenGUI).map(c->(TiepNhanLichHenGUI)c).findFirst().orElseThrow());
        waitFor(() -> ((JTable)get(p,"tblNgay")).getRowCount() == 3);
        var screenContent = (JComponent)w.getContentPane();
        render(screenContent,screenContent.getWidth(),screenContent.getHeight(),"lich-hen-desktop.png");
        edt(()->{button(p,"btnThem").doClick(0);return null;});
        waitFor(()->get(p,"hopThoai") instanceof JDialog d&&d.isShowing());
        edt(()->{
            var d=(JDialog)get(p,"hopThoai");var footer=(JPanel)get(p,"chanForm");
            Rectangle screen=d.getGraphicsConfiguration().getBounds();
            ok(screen.contains(d.getBounds()),"Native dialog mở trong giới hạn màn hình");
            ok(footer.isShowing()&&button(p,"btnLuu").isShowing()&&button(p,"btnDong").isShowing(),"Native footer Lưu/Đóng luôn hiện");
            ok(SwingUtilities.isDescendingFrom(button(p,"btnLuu"),footer),"Nút Lưu nằm ngoài vùng cuộn nội dung");
            var bounds=SwingUtilities.convertRectangle(button(p,"btnLuu").getParent(),button(p,"btnLuu").getBounds(),d.getContentPane());
            var luu=button(p,"btnLuu");
            ok(d.getContentPane().getBounds().contains(bounds)
                            && luu.getVisibleRect().contains(0,0,luu.getWidth(),luu.getHeight()),
                    "Toàn bộ nút xác nhận hiển thị, kể cả viền dưới");
            ok(!button(p,"btnLuu").isEnabled(),
                    "Form đặt lịch mới khóa nút khi thiếu dịch vụ và thời gian");
            ((BoChonNgay)get(p,"txtNgay")).setNgay(ThoiGian.homNay().plusDays(1));
            text(p,"txtNgay").postActionEvent();
            return null;
        });
        waitFor(() -> ((JComboBox<?>)get(p,"cboCa")).getItemCount()>1
                && text(p,"chonDichVu").isEnabled());
        var timDv = text(p, "chonDichVu");
        var popup = (JPopupMenu) get(timDv, "popup");
        edt(() -> { timDv.requestFocusInWindow(); return null; });
        waitFor(timDv::isFocusOwner);
        edt(() -> { timDv.setText("rang"); return null; });
        waitFor(popup::isShowing);
        edt(() -> {
            var ds = (JList<?>) get(timDv, "danhSach");
            ok(timDv.isFocusOwner() && ds.getModel().getSize() == 3,
                    "Cửa sổ thật mở kết quả dưới ô nhập và giữ con trỏ ở ô tìm");
            Rectangle dong = ds.getCellBounds(0, 0);
            ds.dispatchEvent(new MouseEvent(ds, MouseEvent.MOUSE_RELEASED, System.currentTimeMillis(), 0,
                    dong.x + 5, dong.y + 5, 1, false, MouseEvent.BUTTON1));
            ok(!popup.isVisible() && timDv.getText().isEmpty() && nutXoaDichVu(p, "Khám răng").isShowing(),
                    "Chọn kết quả bằng chuột thêm dịch vụ và đóng danh sách");
            nutXoaDichVu(p, "Khám răng").doClick(0);
            return null;
        });
        edt(() -> {
            text(p,"txtSDT").setText("0900000099");
            roiOSDT(p);
            return null;
        });
        waitFor(() -> text(p,"txtHoTen").isEditable());
        edt(() -> {
            text(p,"txtHoTen").setText("Khách kiểm thử mới");
            chonDanhMuc(p, "chonDichVu", "DV001");
            ((JComboBox<?>)get(p,"cboCa")).setSelectedIndex(1);
            ((JComboBox<?>)get(p,"cboNhaSi")).setSelectedIndex(1);
            ok(button(p,"btnLuu").isEnabled() && Color.WHITE.equals(color(button(p,"btnLuu"),"getForeground")),
                    "Dialog sẵn sàng lưu hiển thị nút chữ trắng");
            return null;
        });
        render(((JDialog)get(p,"hopThoai")).getContentPane(),((JDialog)get(p,"hopThoai")).getContentPane().getWidth(),((JDialog)get(p,"hopThoai")).getContentPane().getHeight(),"dialog-dat-lich-native-layout.png");
        edt(()->{button(p,"btnDong").doClick(0);return null;});waitFor(()->get(p,"hopThoai")==null);
        edt(() -> {
            chonLichTheoSDT((JTable)get(p,"tblNgay"), "0900000000");
            button(p,"btnChiTiet").doClick(0);
            return null;
        });
        waitFor(() -> get(p,"hopThoai") instanceof JDialog d && d.isShowing()
                && ((JLabel)get(p,"lblHoSo")).getText().startsWith("Đã có hồ sơ"));
        JDialog xem = (JDialog)get(p,"hopThoai");
        edt(() -> {
            ok(!button(p,"btnTraHoSo").isEnabled() && !button(p,"btnLuu").isShowing(),
                    "Dialog Chi tiết khóa tra cứu thủ công và không có nút Lưu");
            return null;
        });
        render(xem.getContentPane(), xem.getContentPane().getWidth(), xem.getContentPane().getHeight(), "dialog-chi-tiet-native.png");
        edt(() -> { button(p,"btnDong").doClick(0); return null; });
        waitFor(() -> get(p,"hopThoai") == null);
        edt(() -> { nutTheoTen(p,"Tiếp nhận không hẹn").doClick(0); return null; });
        waitFor(() -> get(p,"hopThoai") instanceof JDialog d && d.isShowing());
        JDialog walk = (JDialog)get(p,"hopThoai");
        edt(() -> {
            JButton tra = button(p,"btnTraHoSo");
            JTextField sdt = text(p,"txtSDT");
            Rectangle nut = SwingUtilities.convertRectangle(tra.getParent(), tra.getBounds(), walk.getContentPane());
            Rectangle o = SwingUtilities.convertRectangle(sdt.getParent(), sdt.getBounds(), walk.getContentPane());
            ok(nut.y == o.y && nut.height == o.height && Color.WHITE.equals(color(tra,"getForeground")),
                    "Dialog không hẹn đặt nút Tra cứu cùng hàng SĐT và chữ trắng (" + nut.y + "/" + nut.height
                            + " và " + o.y + "/" + o.height + ")");
            ok(!button(p,"btnTaoPhieu").isEnabled(), "Dialog không hẹn khóa tạo phiếu trước khi tra cứu");
            sdt.setText("0900000001"); sdt.postActionEvent();
            return null;
        });
        waitFor(() -> ((JLabel)get(p,"lblHoSo")).getText().startsWith("Chưa có hồ sơ bệnh án"));
        render(walk.getContentPane(), walk.getContentPane().getWidth(), walk.getContentPane().getHeight(), "dialog-tiep-nhan-khong-hen-native.png");
        edt(() -> { button(p,"btnDong").doClick(0); return null; });
        waitFor(() -> get(p,"hopThoai") == null);
        edt(()->{ok(w.isShowing(),"Đóng dialog trả về trang lịch");w.dispose();return null;});
    }
    private static void kiemTraGoiYSDT() throws Exception {
        var o=new JTextField(22);
        var daChon=new java.util.concurrent.atomic.AtomicInteger();
        var w=edt(() -> {
            var frame=new JFrame("Kiểm thử gợi ý SĐT");
            frame.add(o,BorderLayout.NORTH);
            TimSDTGUI.goiYHoSo(o,tu -> List.of(new BenhNhan("BN-KT","Bệnh nhân kiểm thử",true,null,"0900000048","")),
                    () -> true,daChon::incrementAndGet,loi -> {throw new AssertionError(loi);});
            frame.setSize(450,230);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            frame.toFront();
            o.requestFocusInWindow();
            return frame;
        });
        try {
            waitFor(o::isFocusOwner);
            edt(() -> {o.setText("48");return null;});
            waitFor(() -> mucGoiYSDT()!=null);
            edt(() -> {
                var muc=mucGoiYSDT();
                muc.doClick(0);
                ok(o.getText().equals("0900000048")&&daChon.get()==1&&!muc.isShowing(),
                        "Gợi ý SĐT mở khi gõ và chọn được số đầy đủ");
                return null;
            });
        } finally {edt(() -> {w.dispose();return null;});}
    }

    private static JMenuItem mucGoiYSDT() {
        return Arrays.stream(Window.getWindows()).flatMap(w -> children(w).stream())
                .filter(c -> c instanceof JMenuItem n && n.isShowing() && n.getText().startsWith("0900000048"))
                .map(JMenuItem.class::cast).findFirst().orElse(null);
    }

    private static void doHoaQuanLy() throws Exception {
        edt(() -> {
            GiaoDienChung.datTyLeQuanLy(true);
            var nut = GiaoDienChung.nut("Lưu", true);
            var vien = (javax.swing.border.CompoundBorder) GiaoDienChung.the().getBorder();
            ok(Math.abs(GiaoDienChung.chu("Họ tên", 13, false).getFont().getSize2D() - 14.95f) < 0.01f
                    && Math.abs(new JTextField().getFont().getSize2D() - 14.95f) < 0.01f,
                    "Chữ tùy chỉnh và chữ Swing của Quản lý cùng dùng tỷ lệ 115%");
            ok(nut.getPreferredSize().height == 37
                    && ((javax.swing.border.LineBorder) vien.getOutsideBorder()).getThickness() == 2
                    && nut.getClientProperty("FlatLaf.style").toString().contains("borderWidth:2"),
                    "Nút 32 px tăng lên 37 px và viền Quản lý dày 2 px");
            return null;
        });
        try {
            phanCong(); nhanSu(); dichVu(); goiDieuTri(); quanLyBenhNhan();
            tongQuanVaBaoCaoQuanLy();
        } finally {
            edt(() -> { GiaoDienChung.datTyLeQuanLy(false); return null; });
        }
        edt(() -> {
            ok(new JTextField().getFont().getSize2D() == 13f && GiaoDienChung.nut("Lưu", false).getPreferredSize().height == 32
                    && GiaoDienChung.doDayVien() == 1, "Phiên ngoài Quản lý dùng lại cỡ chữ, nút và viền gốc");
            return null;
        });
    }

    private static void tongQuanVaBaoCaoQuanLy() throws Exception {
        JPanel dashboard = edt(() -> new DashboardGUI(ChucVu.NHAN_VIEN_QUAN_LY, new DashboardBUS(null) {
            @Override public Map<String, Object> tai() {
                return Map.of("nhan", new String[] { "Bệnh nhân hôm nay", "Lịch hẹn hôm nay", "Doanh thu hôm nay", "Dịch vụ thực hiện" },
                        "giaTri", new Object[] { 12, 8, "12.500.000 đ", 16 }, "trongNgay", new Object[] { 5, 3, 2 },
                        "cot", new String[] { "Giờ hẹn", "Khách hàng", "SĐT", "Nha sĩ", "Phòng", "Trạng thái" },
                        "bang", List.<Object[]>of(new Object[] { "08:00–08:30", "Bệnh nhân mẫu", "0900000001", "Nha sĩ mẫu", "PK001", "Chờ khám" }),
                        "hoatDong", List.<Object[]>of(new Object[] { "08:00", "Tiếp nhận bệnh nhân", "Lễ tân mẫu" }));
            }
        }, ten -> {}, trangThai -> {}, lich -> {}));
        JPanel baoCao = edt(() -> new BaoCaoGUI(new BaoCaoBUS(null) {
            @Override public List<Object[]> layBaoCao(int loai, LocalDate tu, LocalDate den) {
                return List.<Object[]>of(new Object[] { java.sql.Date.valueOf(tu), 3, BigDecimal.valueOf(100000),
                        BigDecimal.valueOf(200000), BigDecimal.valueOf(300000) });
            }
        }));
        waitFor(() -> children(dashboard).stream().filter(JTable.class::isInstance).count() == 2
                && children(baoCao).stream().anyMatch(c -> c instanceof JTable b && b.getRowCount() == 1));
        for (int[] co : new int[][] { { 1366, 768 }, { 1920, 1080 } }) {
            render(dashboard, co[0] - 208, caoVungQuanLy(co[1]), "quan-ly-tong-quan-" + co[0] + ".png");
            render(baoCao, co[0] - 208, caoVungQuanLy(co[1]), "quan-ly-bao-cao-" + co[0] + ".png");
            edt(() -> {
                ok(List.of(dashboard, baoCao).stream().flatMap(p -> children(p).stream())
                        .filter(JTable.class::isInstance).map(JTable.class::cast)
                        .allMatch(b -> b.getRowHeight() == 44 && Math.abs(b.getFont().getSize2D() - 14.95f) < 0.01f),
                        "Bảng Tổng quan và Báo cáo áp dụng cỡ chữ và chiều cao dòng mới ở " + co[0]);
                return null;
            });
        }
    }

    private static void dieuHuongDashboardLeTan() throws Exception {
        var f = new Fixture();
        var lichDashboard = new Fixture().lich.subList(0, 4);
        var trang = new java.util.concurrent.atomic.AtomicReference<TiepNhanLichHenGUI>();
        var dichDen = new ArrayList<String>();
        var p = edt(() -> new DashboardGUI(ChucVu.LE_TAN, new DashboardBUS(null) {
            @Override public Map<String, Object> tai() {
                return Map.of("nhan", new String[] { "Lịch hẹn hôm nay", "Đã tiếp nhận", "Đang chờ khám", "Chờ lập hóa đơn" },
                        "giaTri", new Object[] { 4, 1, 1, 0 }, "lichHen", lichDashboard,
                        "cot", new String[] { "Giờ hẹn", "Khách hàng", "SĐT", "Nha sĩ", "Phòng", "Trạng thái" },
                        "bang", lichDashboard.stream().map(h -> new Object[] { h.getGioBatDau() + "–" + h.getGioKetThuc(),
                                h.getHoTen(), h.getSoDienThoai(), h.getNhaSi().getHoTen(), h.getMaPhong(), h.getTrangThai() }).toList());
            }
        }, dichDen::add, tt -> trang.set(new TiepNhanLichHenGUI(null, f, tt, null)),
                lich -> trang.set(new TiepNhanLichHenGUI(null, f, null, lich))));
        waitFor(() -> children(p).stream().anyMatch(JTable.class::isInstance));
        render(p, 1366 - 208, 768 - 84, "dashboard-le-tan.png");
        String[] oChiSo = { "Lịch hẹn hôm nay", "Đã tiếp nhận", "Đang chờ khám", "Chờ lập hóa đơn" };
        var cacNut = edt(() -> children(p).stream().filter(c -> c instanceof JButton b
                && Arrays.stream(oChiSo).anyMatch(n -> b.getAccessibleContext().getAccessibleName().startsWith(n + ", ")))
                .map(JButton.class::cast).toList());
        ok(cacNut.size() == 4, "Dashboard Lễ tân có bốn ô chỉ số bấm được");
        for (int i = 0; i < 3; i++) {
            JButton nut = cacNut.get(i);
            String trangThai = i == 0 ? "Chờ tiếp nhận" : "Đã tiếp nhận";
            int soDong = i == 0 ? 3 : 1;
            var tiepNhan = edt(() -> {
                nut.doClick(0);
                return trang.get();
            });
            var bangNgay = (JTable) get(tiepNhan, "tblNgay");
            waitFor(() -> bangNgay.getRowCount() == soDong);
            edt(() -> {
                ok(trangThai.equals(((JComboBox<?>) get(tiepNhan, "cboLocTrangThai")).getSelectedItem())
                        && ThoiGian.homNay().equals(((BoChonNgay) get(tiepNhan, "txtNgayXem")).getNgay()),
                        "Ô Dashboard mở lịch hôm nay đúng bộ lọc " + trangThai);
                return null;
            });
        }
        edt(() -> {
            cacNut.get(3).doClick(0);
            ok(dichDen.equals(List.of("Thu ngân")), "Bấm ô Chờ lập hóa đơn mở trang Thu ngân kể cả khi đếm bằng 0");
            JTable bang = children(p).stream().filter(JTable.class::isInstance).map(JTable.class::cast).findFirst().orElseThrow();
            bang.setAutoCreateRowSorter(true);
            bang.getRowSorter().setSortKeys(List.of(new RowSorter.SortKey(0, SortOrder.DESCENDING)));
            int dong = bang.convertRowIndexToView(0);
            var viTri = bang.getCellRect(dong, 0, false);
            f.lich.getFirst().setTrangThai(TrangThaiLichHen.DA_HUY);
            bang.dispatchEvent(new MouseEvent(bang, MouseEvent.MOUSE_CLICKED, 0, 0,
                    viTri.x + 5, viTri.y + 5, 1, false, MouseEvent.BUTTON1));
            return null;
        });
        var chiTiet = trang.get();
        waitFor(() -> get(chiTiet, "lichDangChon") != null);
        edt(() -> {
            ok(get(chiTiet, "lichDangChon") == f.lich.getFirst()
                    && f.lich.getFirst().getHoTen().equals(text(chiTiet, "txtHoTen").getText())
                    && ((JComboBox<?>) get(chiTiet, "cboLocTrangThai")).getSelectedItem().equals("Đã hủy")
                    && !button(chiTiet, "btnTiepNhan").isEnabled(),
                    "Một lần bấm dòng đã sắp xếp mở đúng chi tiết theo mã và dùng trạng thái vừa tải");
            return null;
        });
    }

    private static int caoVungQuanLy(int caoCuaSo) {
        return caoCuaSo - 32 - GiaoDienChung.kichThuoc(52);
    }

    public static void main(String[] args)throws Exception{
        System.setOut(new PrintStream(System.out,true,StandardCharsets.UTF_8));Files.createDirectories(OUT);
        if(Arrays.asList(args).contains("--preview")){auto=false;preview();return;}
        try {
            styles(); boChonNgay(); thuTuLichNgay(); checkPage(); goiVuotMotCa(); gioiHanNhapSDT(); xoaSDTSauKhiGoDu(); goiYLichTaiKham(); hoSoVaTiepNhan();
            lichTreBiHuyKhiTaoPhieu(); hoSoLeTan(); traCuuTuVan(); dieuHuongDashboardLeTan(); doHoaQuanLy();
            if (Arrays.asList(args).contains("--native")) {
                boChonNgayNative();
                nativeDialog();
                kiemTraGoiYSDT();
            }
            System.out.println("TOTAL " + dem + " PASS");
        } catch (Throwable loi) {
            loi.printStackTrace();
            System.exit(1);
        }
        System.exit(0);
    }
}
