package iuh.se.nhom19.gui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.PrintStream;
import java.lang.reflect.*;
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
import iuh.se.nhom19.bus.TiepNhanBUS;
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
        volatile long tre;
        volatile String maGhi, maTiepNhan;
        Fixture(){super(null);String[] ten={"Khám răng","Lấy cao răng","Trám răng"};int[] phut={15,30,30};
            for(int i=0;i<3;i++){DichVu d=new DichVu();d.setMaDV("DV00"+(i+1));d.setTenDV(ten[i]);d.setDonGia(new java.math.BigDecimal((i+1)*150000));d.setThoiGianThucHien(phut[i]);d.setDangApDung(true);dichVu.add(d);}
            for(int i=0;i<5;i++){LichHen h=new LichHen();h.setMaLH("LH-QA-"+i);h.setHoTen("Khách kiểm thử "+(i+1));h.setSoDienThoai("090000000"+i);h.setNgayHen(ThoiGian.homNay());h.setGioBatDau(LocalTime.of(8+i,0));h.setGioKetThuc(h.getGioBatDau().plusMinutes(i==1?45:30));h.setMaPC("PC-QA");h.setMaPhong("PK01");NhanVien nv=new NhanVien();nv.setMaNV("NV003");nv.setHoTen("Nha sĩ kiểm thử");h.setNhaSi(nv);h.setLyDoKham("Kiểm thử giao diện");h.setTrangThai(i==4?TrangThaiLichHen.DA_HUY:i==3?TrangThaiLichHen.DA_DEN:TrangThaiLichHen.CHO_XAC_NHAN);h.setDichVuDuKien(List.of(new DichVuLichHen("DV001","Khám răng",15)));lich.add(h);}
        }
        @Override public List<LichHen> layLich(LocalDate tu,LocalDate den,boolean huy){return lich.stream().filter(h->!h.getNgayHen().isBefore(tu)&&!h.getNgayHen().isAfter(den)&&(huy||h.getTrangThai()!=TrangThaiLichHen.DA_HUY)).toList();}
        @Override public List<LichHen> layLich(LocalDate tu,LocalDate den){return layLich(tu,den,false);}
        @Override public List<DichVu> layDichVuDatLich(){return new ArrayList<>(dichVu);}
        @Override public List<PhanCong> layCa(LocalDate ngay){var p=new PhanCong();p.setMaPC("PC-QA");p.setNgayLam(ngay);p.setCaLam(CaLam.CHIEU);p.setGioBatDau(LocalTime.of(13,30));p.setGioKetThuc(LocalTime.of(23,0));var nv=new NhanVien();nv.setMaNV("NV003");nv.setHoTen("Nha sĩ kiểm thử");p.setNhanVien(nv);var room=new PhongKham();room.setMaPhong("PK01");p.setPhong(room);return List.of(p);}
        @Override public BenhNhan traHoSo(String so){tra++;if(!so.equals("0900000000"))return null;var b=new BenhNhan();b.setMaBN("BN-QA");b.setHoTen("Khách kiểm thử 1");b.setSoDienThoai(so);b.setNgaySinh(LocalDate.of(2000,1,1));b.setDiaChi("Địa chỉ kiểm thử");return b;}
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
            h.setMaPhong("PK01");
            h.setMaPC(ca);
            h.setTrangThai(TrangThaiLichHen.CHO_XAC_NHAN);
            lich.add(h);
            return h.getMaLH();
        }
        @Override public PhieuKham tiepNhan(String ma,String ca,BenhNhan b,String lyDo)throws SQLException {
            tiepNhan++;
            maTiepNhan = ma;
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
            ok(((JComboBox<?>)get(p,"cboGio")).getSelectedItem().equals("13:30"), "Sửa giữ khung giờ đã lưu còn hợp lệ");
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

    static void awaitSnapshot(JComponent p,String name)throws Exception{for(int[] size:new int[][]{{1366,768},{1920,1080}}){render(p,size[0]-208,size[1]-84,name+"-"+size[0]+".png");edt(()->{JTable table=(JTable)get(p,"tblNgay");ok(p.getWidth()>1000&&table.getColumnCount()==6,"Layout "+name+" tại "+size[0]+"×"+size[1]);return null;});}}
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
        edt(()->{ok(w.isShowing(),"Đóng dialog trả về trang lịch");w.dispose();return null;});
    }
    public static void main(String[] args)throws Exception{
        System.setOut(new PrintStream(System.out,true,StandardCharsets.UTF_8));Files.createDirectories(OUT);
        if(Arrays.asList(args).contains("--preview")){auto=false;preview();return;}
        styles();checkPage();if(Arrays.asList(args).contains("--native"))nativeDialog();System.out.println("TOTAL "+dem+" PASS");System.exit(0);
    }
}
