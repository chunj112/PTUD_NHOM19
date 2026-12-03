package iuh.se.nhom19.gui;

import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.PrintStream;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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
        volatile int tra,luu,tiepNhan;
        volatile boolean loi;
        volatile boolean loiTra;
        volatile long tre;
        volatile String maGhi, maTiepNhan, maBenhNhanTiepNhan, maDaTra;
        Fixture(){super(null);String[] ten={"Khám răng","Lấy cao răng","Trám răng"};int[] phut={15,30,30};
            for(int i=0;i<3;i++){DichVu d=new DichVu();d.setMaDV("DV00"+(i+1));d.setTenDV(ten[i]);d.setDonGia(new java.math.BigDecimal((i+1)*150000));d.setThoiGianThucHien(phut[i]);d.setDangApDung(true);dichVu.add(d);}
            for(int i=0;i<5;i++){LichHen h=new LichHen();h.setMaLH("LH-QA-"+i);h.setHoTen("Khách kiểm thử "+(i+1));h.setSoDienThoai("090000000"+i);h.setNgayHen(ThoiGian.homNay());h.setGioBatDau(LocalTime.of(8+i,0));h.setGioKetThuc(h.getGioBatDau().plusMinutes(i==1?45:30));h.setMaPC("PC-QA");h.setMaPhong("PK001");NhanVien nv=new NhanVien();nv.setMaNV("NV003");nv.setHoTen("Nha sĩ kiểm thử");h.setNhaSi(nv);h.setLyDoKham("Kiểm thử giao diện");h.setTrangThai(i==4?TrangThaiLichHen.DA_HUY:i==3?TrangThaiLichHen.DA_DEN:TrangThaiLichHen.CHO_XAC_NHAN);h.setDichVuDuKien(List.of(new DichVuLichHen("DV001","Khám răng",15)));lich.add(h);}
        }
        @Override public List<LichHen> layLich(LocalDate tu,LocalDate den,boolean huy){return lich.stream().filter(h->!h.getNgayHen().isBefore(tu)&&!h.getNgayHen().isAfter(den)&&(huy||h.getTrangThai()!=TrangThaiLichHen.DA_HUY)).toList();}
        @Override public List<LichHen> layLich(LocalDate tu,LocalDate den){return layLich(tu,den,false);}
        @Override public List<DichVu> layDichVuDatLich(){return new ArrayList<>(dichVu);}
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
        @Override public String luuLich(LichHen h,String ca)throws SQLException {
            luu++;
            maGhi = h.getMaLH();
            try { Thread.sleep(tre); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            if (loi)
                throw new SQLException("Lỗi kết nối kiểm thử");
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
            nutTheoTen(p,"Lịch tuần").doClick(0);
            SwingUtilities.updateComponentTreeUI(p);
            ok(((JTabbedPane)get(p,"tabLich")).getSelectedIndex() == 1
                            && GiaoDienChung.CHU_DAO.equals(color(nutTheoTen(p,"Lịch tuần"),"getForeground")),
                    "Lịch tuần giữ dấu đang chọn sau khi cập nhật Look and Feel");
            return null;
        });
        awaitSnapshot(p,"lich-tuan");
        edt(()->{((JTabbedPane)get(p,"tabLich")).setSelectedIndex(0);button(p,"btnThem").doClick(0);((BoChonNgay)get(p,"txtNgay")).setNgay(ThoiGian.homNay().plusDays(1));text(p,"txtNgay").postActionEvent();return null;});
        waitFor(()->((JComboBox<?>)get(p,"cboCa")).getItemCount()>1&&((JComboBox<?>)get(p,"cboDichVu")).getItemCount()>1);
        edt(() -> {
            text(p,"txtSDT").setText("0900000000");
            text(p,"txtSDT").postActionEvent();
            return null;
        });
        waitFor(() -> text(p,"txtHoTen").getText().equals("Khách kiểm thử 1"));
        edt(() -> {
            text(p,"txtSDT").setText("0900000099");
            ok(text(p,"txtHoTen").getText().isEmpty(), "Đổi SĐT xóa tên tự điền từ hồ sơ trước");
            return null;
        });
        edt(()->{text(p,"txtSDT").setText("0900000099");text(p,"txtHoTen").setText("Khách kiểm thử mới");text(p,"txtLyDo").setText("Khám răng định kỳ");((JComboBox<?>)get(p,"cboDichVu")).setSelectedIndex(1);button(p,"btnThemDV").doClick(0);((JComboBox<?>)get(p,"cboCa")).setSelectedIndex(1);((JComboBox<?>)get(p,"cboNhaSi")).setSelectedIndex(1);ok(((JComboBox<?>)get(p,"cboGio")).getItemCount()>0,"Một dịch vụ hiển thị giờ trống");return null;});
        edt(()->{((JComboBox<?>)get(p,"cboDichVu")).setSelectedIndex(2);button(p,"btnThemDV").doClick(0);ok(text(p,"txtKetThuc").getText().contains("45 phút"),"Nhiều dịch vụ cập nhật kết thúc/tổng 45 phút");return null;});
        edt(() -> {
            ((JComboBox<?>)get(p,"cboDichVu")).setSelectedIndex(2);
            button(p,"btnThemDV").doClick(0);
            ok(((DefaultListModel<?>)get(p,"dichVuChon")).size() == 2, "Chặn thêm dịch vụ dự kiến trùng");
            ok(children((Component)get(p,"vungForm")).stream().noneMatch(c -> c instanceof JLabel l
                    && l.getText().contains("Tìm dịch vụ")), "Đặt lịch chỉ chọn dịch vụ từ danh mục");
            return null;
        });
        render((JComponent)get(p,"vungForm"),1060,530,"form-dat-lich.png");
        f.loi=true;edt(()->{button(p,"btnLuu").doClick(0);return null;});waitFor(()->f.luu==1&&!(boolean)get(p,"dangGhi"));
        edt(()->{ok(text(p,"txtHoTen").getText().equals("Khách kiểm thử mới")&&button(p,"btnLuu").isEnabled(),"Lưu lỗi giữ dữ liệu và cho thử lại");return null;});
        f.loi=false;f.tre=250;edt(()->{button(p,"btnLuu").doClick(0);button(p,"btnLuu").doClick(0);return null;});waitFor(()->f.luu==2&&!(boolean)get(p,"dangGhi"));
        edt(()->{ok(text(p,"txtHoTen").getText().isEmpty()&&((DefaultListModel<?>)get(p,"dichVuChon")).isEmpty(),"Thành công reset form, không lưu hai lần");return null;});
        waitFor(()->!((java.util.List<?>)get(p,"danhSach")).isEmpty());
        edt(()->{var t=(JTable)get(p,"tblNgay");t.setRowSelectionInterval(0,0);button(p,"btnTiepNhan").doClick(0);return null;});waitFor(()->f.tra>0&&text(p,"txtNgaySinh").getText().length()>0);
        render((JComponent)get(p,"vungForm"),1060,530,"form-tiep-nhan-co-ho-so.png");
        edt(()->{JButton tao=children((Component)get(p,"chanForm")).stream().filter(c->c instanceof JButton b&&b.getText().equals("Tạo phiếu khám")).map(c->(JButton)c).findFirst().orElseThrow();tao.doClick(0);return null;});waitFor(()->f.tiepNhan==1&&!(boolean)get(p,"dangGhi"));
        edt(()->{ok(text(p,"txtHoTen").getText().isEmpty(),"Tiếp nhận có hẹn reset form");return null;});
        edt(()->{JButton walk=children(p).stream().filter(c->c instanceof JButton b&&b.getText().equals("Tiếp nhận không hẹn")).map(c->(JButton)c).findFirst().orElseThrow();walk.doClick(0);text(p,"txtSDT").setText("0900000098");text(p,"txtHoTen").setText("Khách không hẹn");return null;});waitFor(()->((JComboBox<?>)get(p,"cboCa")).getItemCount()>1);
        edt(()->{call(p,"capNhatHoSo");return null;});waitFor(()->((JLabel)get(p,"lblHoSo")).getText().contains("Chưa có"));
        edt(()->{ok(((JComboBox<?>)get(p,"cboCa")).isEnabled()&&((JComboBox<?>)get(p,"cboNhaSi")).isEnabled(),"Không hẹn cho chọn ca/nha sĩ, trạng thái chưa có hồ sơ");return null;});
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
            table.setRowSelectionInterval(0, 0);
            button(p, "btnChiTiet").doClick(0);
            ok(!button(p,"btnTraHoSo").isEnabled() && !button(p,"btnThemDV").isEnabled()
                    && !button(p,"btnBoDV").isEnabled() && !button(p,"btnLuu").isEnabled()
                    && !text(p,"txtHoTen").isEditable() && !text(p,"txtSDT").isEditable()
                    && !text(p,"txtLyDo").isEditable() && !((BoChonNgay)get(p,"txtNgay")).duocChonNgay()
                    && !((JComboBox<?>)get(p,"cboGio")).isEnabled(), "Chi tiết khóa các trường và thao tác ghi");
            return null;
        });
        waitFor(() -> hoSo.getText().startsWith("Đã có hồ sơ"));
        ok("BN-QA".equals(f.maDaTra), "Xem lịch ưu tiên mã bệnh nhân đã liên kết");
        edt(() -> {
            table.setRowSelectionInterval(1, 1);
            button(p,"btnChiTiet").doClick(0);
            ok(!hoSo.getText().contains("BN-QA"), "Đổi lịch xóa kết quả hồ sơ cũ");
            return null;
        });
        waitFor(() -> hoSo.getText().startsWith("Chưa có hồ sơ bệnh án"));
        edt(() -> {
            ok(hoSo.getText().contains("BN-TIEP"), "Lịch của bệnh nhân đã có thông tin nhưng chưa có hồ sơ bệnh án");
            nutTheoTen(p,"Tiếp nhận không hẹn").doClick(0);
            text(p,"txtSDT").setText("0900000002");
            ok(!button(p,"btnTaoPhieu").isEnabled(), "Walk-in chưa xác minh bị khóa tạo phiếu");
            button(p,"btnTraHoSo").doClick(0);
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
            @Override public List<PhanCong> layDanhSach(LocalDate tu, LocalDate den) { return List.of(ca,caNgayKhac); }
        }));
        waitFor(() -> caNhan.bang.getRowCount()==1);
        edt(() -> {
            ok(caNhan.bang.getColumnCount()==7 && caNhan.bang.getValueAt(0,cotHomNay)==ca
                    && caNhan.bang.getValueAt(0,cotNgayKhac)==null, "Lịch cá nhân mặc định chỉ hiện ca hôm nay");
            ((JComboBox<?>)get(caNhan,"kieu")).setSelectedIndex(1);
            return null;
        });
        waitFor(() -> caNhan.bang.getRowCount()==1 && caNhan.bang.getValueAt(0,cotNgayKhac)==caNgayKhac);
        edt(() -> { caNhan.bang.changeSelection(0,cotNgayKhac,false,false); return null; });
        waitFor(() -> children(caNhan.form).stream().anyMatch(x ->
                x instanceof JTextField t && t.getText().equals("Kiểm tra ngày khác")));
        edt(() -> {
            ok(caNhan.bang.getSelectedColumn()==cotNgayKhac, "Lịch cá nhân chọn đúng chi tiết ca ở cột ngày khác");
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
            nutTheoTen(p.loc, "Hiển thị tất cả").doClick(0);
            ok("Tất cả".equals(loc.getSelectedItem()) && text(p, "tim").getText().isEmpty()
                    && p.bang.getRowCount() == 3 && Boolean.FALSE.equals(p.bang.getValueAt(2, 5)),
                    "Nút Hiển thị tất cả xóa từ khóa và hiện dịch vụ ở mọi trạng thái");
            ok(!p.bang.isCellEditable(0, 5), "Giữ trạng thái áp dụng của dịch vụ khám cơ bản");
            return null;
        });
        render(p, 1366 - 208, caoVungQuanLy(768), "dich-vu-trang-thai.png");
        edt(() -> {
            loc.setSelectedItem("Đang áp dụng");
            p.bang.getRowSorter().setSortKeys(List.of(new RowSorter.SortKey(0, SortOrder.DESCENDING)));
            ok(p.bang.getRowCount() == 2 && "DV002".equals(p.bang.getValueAt(0, 0)),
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
                List.of("DV001", "DV002"));
        var goiTram = new GoiDieuTri("GOI02", "Trám răng sâu", null, "", false, List.of("DV001", "DV003"));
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
                goiDaLuu.add(new GoiDieuTri(ma, g.ten(), g.gia(), g.ghiChu(), g.dangApDung(), g.dichVu()));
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
            nutTheoTen(p.loc, "Hiển thị tất cả").doClick(0);
            ok("Tất cả".equals(loc.getSelectedItem()) && timGoi.getText().isEmpty() && p.bang.getRowCount() == 2,
                    "Nút Hiển thị tất cả bỏ từ khóa và hiển thị gói ở mọi trạng thái");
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
            nutTheoTen(p.loc, "Hiển thị tất cả").doClick(0);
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
                return List.of(new ThongTinBenhNhan(an, hoSo.getMaHSBA()), new ThongTinBenhNhan(chi, null));
            }

            @Override public BenhAnQuanLy layBenhAnQuanLy(String maBN) {
                return maBN.equals(an.getMaBN()) ? new BenhAnQuanLy(hoSo, List.of(phieu))
                        : new BenhAnQuanLy(null, List.of());
            }

            @Override public void luuQuanLy(BenhNhan b) {
                daSua.add(b);
            }
        };
        var p = edt(() -> new QuanLyBenhNhanGUI(bus));
        waitFor(() -> !p.dangXuLy && p.model.getRowCount() == 2);
        var tabs = (JTabbedPane) get(p, "tabs");
        var loc = (JComboBox<?>) get(p, "locBenhAn");
        var lichSu = (DefaultListModel<?>) get(p, "lichSu");
        var tienSu = (JTextArea) get(p, "tienSu");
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
            nutTheoTen(p.loc, "Hiển thị tất cả").doClick(0);
            ok("Tất cả".equals(loc.getSelectedItem()) && tim.getText().isEmpty() && p.bang.getRowCount() == 2
                    && an.getMaBN().equals(p.bang.getValueAt(0, 0)),
                    "Hiển thị tất cả bỏ từ khóa và giữ thứ tự bệnh nhân từ SQL");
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
            var noiDung = QuanLyBenhNhanGUI.noiDungPhieu(phieu);
            ok(children(noiDung).stream().anyMatch(c -> c instanceof JTextArea o
                    && !o.isEditable() && o.getText().equals(phieu.getChanDoan())), "Phiếu khám hiển thị chẩn đoán chỉ đọc");
            return null;
        });
        render(p, 1920 - 208, caoVungQuanLy(1080), "quan-ly-ho-so-benh-an.png");
        edt(() -> { p.bang.setRowSelectionInterval(1, 1); return null; });
        waitFor(() -> ((JLabel) get(p, "trangThaiBenhAn")).getText().contains("chưa có hồ sơ"));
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

    private static void bamOTim(JTextField tim) {
        tim.dispatchEvent(new MouseEvent(tim, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(),
                0, 8, 8, 1, false, MouseEvent.BUTTON1));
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

    static void suaVaHuy(TiepNhanLichHenGUI p, Fixture f) throws Exception {
        JTable table = (JTable)get(p,"tblNgay");
        JTabbedPane tabs = (JTabbedPane)get(p,"tabLich");
        edt(() -> {
            ((BoChonNgay)get(p,"txtNgayXem")).setNgay(ThoiGian.homNay().plusDays(1));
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
            ok(((LichHen)get(p,"lichDangChon")).getMaLH().equals("LH-QA-NEW-2")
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
        waitFor(() -> f.luu == 3 && !(boolean)get(p,"dangGhi") && table.getRowCount() == 1
                && ((List<?>)get(p,"danhSach")).stream().anyMatch(h -> ((LichHen)h).getLyDoKham().equals("Lý do đã sửa")));
        edt(() -> {
            ok("LH-QA-NEW-2".equals(f.maGhi), "Lưu thay đổi gửi đúng mã lịch cũ");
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
            ok(!button(p,"btnLuu").isEnabled() && !button(p,"btnThemDV").isEnabled(),
                    "Form đặt lịch mới khóa nút khi thiếu dịch vụ và thời gian");
            ((BoChonNgay)get(p,"txtNgay")).setNgay(ThoiGian.homNay().plusDays(1));
            text(p,"txtNgay").postActionEvent();
            return null;
        });
        waitFor(() -> ((JComboBox<?>)get(p,"cboCa")).getItemCount()>1
                && ((JComboBox<?>)get(p,"cboDichVu")).getItemCount()>1);
        edt(() -> {
            text(p,"txtSDT").setText("0900000099");
            text(p,"txtHoTen").setText("Khách kiểm thử mới");
            ((JComboBox<?>)get(p,"cboDichVu")).setSelectedIndex(1);
            button(p,"btnThemDV").doClick(0);
            ((JComboBox<?>)get(p,"cboCa")).setSelectedIndex(1);
            ((JComboBox<?>)get(p,"cboNhaSi")).setSelectedIndex(1);
            ok(button(p,"btnLuu").isEnabled() && Color.WHITE.equals(color(button(p,"btnLuu"),"getForeground")),
                    "Dialog sẵn sàng lưu hiển thị nút chữ trắng");
            return null;
        });
        render(((JDialog)get(p,"hopThoai")).getContentPane(),((JDialog)get(p,"hopThoai")).getContentPane().getWidth(),((JDialog)get(p,"hopThoai")).getContentPane().getHeight(),"dialog-dat-lich-native-layout.png");
        edt(()->{button(p,"btnDong").doClick(0);return null;});waitFor(()->get(p,"hopThoai")==null);
        edt(() -> {
            ((JTable)get(p,"tblNgay")).setRowSelectionInterval(0,0);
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
        }, ten -> {}));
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

    private static int caoVungQuanLy(int caoCuaSo) {
        return caoCuaSo - 32 - GiaoDienChung.kichThuoc(52);
    }

    public static void main(String[] args)throws Exception{
        System.setOut(new PrintStream(System.out,true,StandardCharsets.UTF_8));Files.createDirectories(OUT);
        if(Arrays.asList(args).contains("--preview")){auto=false;preview();return;}
        try {
            styles(); checkPage(); hoSoVaTiepNhan(); doHoaQuanLy();
            if (Arrays.asList(args).contains("--native")) {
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
