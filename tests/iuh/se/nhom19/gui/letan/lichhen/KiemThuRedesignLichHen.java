package iuh.se.nhom19.gui.letan.lichhen;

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
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.bus.tiepnhan.TiepNhanBUS;
import iuh.se.nhom19.bus.nhansu.PhanCongBUS;
import iuh.se.nhom19.bus.nhansu.NhanSuBUS;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.entity.nhansu.PhongKham;
import iuh.se.nhom19.entity.enums.CaLam;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.enums.TrangThaiLichHen;
import iuh.se.nhom19.gui.canhan.lichlamviec.LichCaNhanGUI;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.TimSDTGUI;
import iuh.se.nhom19.gui.common.dialogs.LopPhuModal;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.quanly.phancong.PhanCongGUI;

/** GUI fixture outside src: never connects to SQL Server or writes real appointments. */
public class KiemThuRedesignLichHen {
    private static int dem;
    static boolean auto=true;
    public static final Path OUT=Path.of("build-kiem-tra/redesign");
    public static void ok(boolean b,String ten){if(!b)throw new AssertionError(ten);System.out.println("PASS "+(++dem)+" "+ten);}
    public static Field field(Object o,String ten)throws Exception{Class<?> c=o.getClass();while(c!=null){try{var f=c.getDeclaredField(ten);f.setAccessible(true);return f;}catch(NoSuchFieldException e){c=c.getSuperclass();}}throw new NoSuchFieldException(ten);}
    public static Object get(Object o,String ten){try{return field(o,ten).get(o);}catch(Exception e){throw new RuntimeException(e);}}
    public static void call(Object o,String ten)throws Exception{Class<?> c=o.getClass();while(c!=null){try{var m=c.getDeclaredMethod(ten);m.setAccessible(true);m.invoke(o);return;}catch(NoSuchMethodException e){c=c.getSuperclass();}}throw new NoSuchMethodException(ten);}
    public static <T> T taoThu(Class<T> loai, Class<?>[] kieu, Object... giaTri) throws ReflectiveOperationException {
        var khoiTao=loai.getDeclaredConstructor(kieu);
        khoiTao.setAccessible(true);
        return khoiTao.newInstance(giaTri);
    }

    public static Object goiThu(Object dich, String ten, Class<?>[] kieu, Object... giaTri)
            throws ReflectiveOperationException {
        Class<?> lop=dich instanceof Class<?> k?k:dich.getClass();
        var ham=lop.getDeclaredMethod(ten,kieu);
        ham.setAccessible(true);
        return ham.invoke(dich instanceof Class<?>?null:dich,giaTri);
    }

    public static JPanel taoDatLichTaiKhamThu(TiepNhanBUS bus,DeXuatTaiKham dx) {
        return new DatLichTaiKhamDialog(bus,dx);
    }

    public static JButton button(Object g,String ten){return (JButton)get(g,ten);}
    public static JTextField text(Object g,String ten){return (JTextField)get(g,ten);}
    public static <T> T edt(Callable<T> f)throws Exception{Object[] r=new Object[1];SwingUtilities.invokeAndWait(()->{try{r[0]=f.call();}catch(Exception e){throw new RuntimeException(e);}});@SuppressWarnings("unchecked") T t=(T)r[0];return t;}
    public static void waitFor(BooleanSupplier f)throws Exception {
        long end = System.nanoTime()+10_000_000_000L;
        while (!edt(f::getAsBoolean)) {
            if (System.nanoTime()>end)
                throw new AssertionError("Worker timeout");
            Thread.sleep(30);
        }
    }
    public static List<Component> children(Component c){var list=new ArrayList<Component>();list.add(c);if(c instanceof Container p)for(var x:p.getComponents())list.addAll(children(x));return list;}
    public static void layout(Component c){if(c instanceof Container p){p.doLayout();for(var x:p.getComponents())layout(x);}}

    static class Fixture extends TiepNhanBUS {
        final List<LichHen> lich=new ArrayList<>();final List<DichVu> dichVu=new ArrayList<>();
        volatile int tra,luu,tiepNhan;
        volatile boolean loi;
        volatile boolean loiTra;
        volatile long tre;
        volatile String maGhi, maTiepNhan, maBenhNhanTiepNhan, maDaTra;
        Fixture(){super(null);String[] ten={"Khám răng","Lấy cao răng","Trám răng"};int[] phut={15,30,30};
            for(int i=0;i<3;i++){DichVu d=new DichVu();d.setMaDV("DV00"+(i+1));d.setTenDV(ten[i]);d.setDonGia(new java.math.BigDecimal((i+1)*150000));d.setThoiGianThucHien(phut[i]);d.setDangApDung(true);dichVu.add(d);}
            for(int i=0;i<5;i++){LichHen h=new LichHen();h.setMaLH("LH-QA-"+i);h.setHoTen("Khách kiểm thử "+(i+1));h.setSoDienThoai("090000000"+i);h.setNgayHen(ThoiGian.homNay());h.setGioBatDau(LocalTime.of(8+i,0));h.setGioKetThuc(h.getGioBatDau().plusMinutes(i==1?45:30));h.setMaPC("PC-QA");h.setMaPhong("PK01");NhanVien nv=new NhanVien();nv.setMaNV("NV003");nv.setHoTen("Nha sĩ kiểm thử");h.setNhaSi(nv);h.setLyDoKham("Kiểm thử giao diện");h.setTrangThai(i==4?TrangThaiLichHen.DA_HUY:i==3?TrangThaiLichHen.DA_DEN:TrangThaiLichHen.CHO_XAC_NHAN);h.setDichVuDuKien(List.of(new DichVuLichHen("DV001","Khám răng",15)));lich.add(h);}
        }
        @Override public List<LichHen> layLich(LocalDate tu,LocalDate den,boolean huy){return lich.stream().filter(h->!h.getNgayHen().isBefore(tu)&&!h.getNgayHen().isAfter(den)&&(huy||h.getTrangThai()!=TrangThaiLichHen.DA_HUY)).toList();}
        @Override public List<LichHen> layLich(LocalDate tu,LocalDate den){return layLich(tu,den,false);}
        @Override public List<DichVu> layDichVuDatLich(){return new ArrayList<>(dichVu);}
        @Override public List<PhanCong> layCa(LocalDate ngay){var p=new PhanCong();p.setMaPC("PC-QA");p.setNgayLam(ngay);p.setCaLam(CaLam.CHIEU);p.setGioBatDau(LocalTime.of(13,30));p.setGioKetThuc(LocalTime.of(23,0));var nv=new NhanVien();nv.setMaNV("NV003");nv.setHoTen("Nha sĩ kiểm thử");p.setNhanVien(nv);var room=new PhongKham();room.setMaPhong("PK01");p.setPhong(room);return List.of(p);}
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
            h.setGioKetThuc(h.getGioBatDau().plusMinutes(iuh.se.nhom19.utils.validation.QuyTacDatLich.tongPhut(h.getDichVuDuKien())));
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
    public static Color color(JButton b,String method)throws Exception{Method m=FlatButtonUI.class.getDeclaredMethod(method,JComponent.class);m.setAccessible(true);return (Color)m.invoke(b.getUI(),b);}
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

    public static void render(Component p,int width,int height,String file)throws Exception{
        edt(()->{p.setSize(width,height);layout(p);var img=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);var g=img.createGraphics();g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);p.paint(g);g.dispose();ImageIO.write(img,"png",OUT.resolve(file).toFile());return null;});
    }

    static void checkPage()throws Exception{
        Fixture f=new Fixture();var p=edt(()->page(f));waitFor(()->((JTable)get(p,"tblNgay")).getRowCount()==3);
        edt(()->{ok(f.tra==0,"Mở trang/lọc rỗng không tra toàn bộ hồ sơ");ok(children(p).stream().noneMatch(c->c instanceof JSplitPane),"Trang chính không có form cố định bên phải");
            for(String n:List.of("txtLocSDT","txtNgayXem","cboLocNhaSi","cboLocTrangThai")){var c=(JComponent)get(p,n);ok(c.getPreferredSize().height==40&&Color.WHITE.equals(c.getBackground()),"Bộ lọc 40px nền trắng: "+n);}
            var bang=(JTable)get(p,"tblNgay");
            nutTheoTen(p,"Lịch tuần").doClick(0);
            ok(nutTheoTen(p,"Đặt lịch mới").isVisible() && button(p,"btnChoDatLich").getParent().isVisible()
                    && nutTheoTen(p,"Tiếp nhận không hẹn").isVisible(),
                    "Đặt lịch và tiếp nhận không hẹn nằm trên cùng màn lịch tuần");
            nutTheoTen(p,"Lịch ngày").doClick(0);
            ok(bang.getColumnName(0).equals("STT") && stt(bang,0).equals("1") && stt(bang,2).equals("3"),
                    "Lịch ngày có STT ở cột đầu");
            int cotKhach=bang.getColumn("Khách hàng").getModelIndex();
            bang.getRowSorter().setSortKeys(List.of(new RowSorter.SortKey(cotKhach,SortOrder.DESCENDING)));
            ok(bang.getValueAt(0,cotKhach).equals("Khách kiểm thử 3") && stt(bang,0).equals("1"),
                    "Đổi thứ tự sắp xếp vẫn đánh STT theo dòng hiển thị");
            text(p,"txtLocSDT").setText("2");
            ok(bang.getRowCount()==1&&bang.getValueAt(0,bang.getColumn("SĐT").getModelIndex()).equals("0900000002")
                    && stt(bang,0).equals("1"),"Lọc SĐT và đánh lại STT từ 1");
            text(p,"txtLocSDT").setText("0999999999");text(p,"txtLocSDT").postActionEvent();ok(((JTable)get(p,"tblNgay")).getRowCount()==0,"Lọc không khớp trả bảng trống");
            JPanel cards=(JPanel)get(p,"ngayCards");ok(cards.getComponent(1).isVisible(),"Empty state hiện khi bảng trống");return null;});
        edt(()->{
            var badge=(JLabel)get(p,"badgeChoDatLich");
            var dien=p.getClass().getSuperclass().getDeclaredMethod("dienBadge",int.class);
            dien.setAccessible(true);
            ok(!badge.isVisible(),"Chờ đặt lịch ẩn badge ở 0 yêu cầu");
            dien.invoke(p,3);
            ok(badge.isVisible()&&badge.getText().equals("3"),"Badge hiển thị đúng ba yêu cầu");
            dien.invoke(p,102);
            ok(badge.isVisible()&&badge.getText().equals("99+"),"Badge rút gọn khi vượt 99 yêu cầu");
            return null;
        });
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
        PhongKham phong = new PhongKham(); phong.setMaPhong("PK01"); phong.setTenPhong("Phòng 01");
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
        var khoangDaTai = new java.util.concurrent.atomic.AtomicReference<List<LocalDate>>();
        int cotHomNay = homNay.getDayOfWeek().getValue() - 1;
        int cotNgayKhac = ngayKhac.getDayOfWeek().getValue() - 1;
        PhanCongBUS bus = new PhanCongBUS(null) {
            @Override public List<PhongKham> layPhong() { return List.of(phong); }
            @Override public List<PhanCong> layDanhSach(LocalDate tu, LocalDate den) {
                khoangDaTai.set(List.of(tu, den));
                return List.of(ca, caQuanLy, caNgayKhac, caTuanTruoc, caTuanSau);
            }
        };
        NhanSuBUS nhanSu = new NhanSuBUS(null) {
            @Override public List<NhanVien> layDanhSach() { return List.of(quanLy, leTan, nhaSi, yTa); }
        };
        PhanCongGUI p = edt(() -> taoThu(PhanCongGUI.class,new Class<?>[]{PhanCongBUS.class,NhanSuBUS.class},bus,nhanSu));
        JTable bang=(JTable)get(p,"bang");
        waitFor(() -> bang.getRowCount() == 1);
        edt(() -> {
            var nguoi = (JComboBox<?>)get(p, "nv");
            ok(nguoi.getItemCount() == 3 && java.util.stream.IntStream.range(0, nguoi.getItemCount())
                    .noneMatch(i -> nguoi.getItemAt(i) == quanLy), "Combobox lọc Quản lý, giữ ba vai trò vận hành");
            ok(bang.getColumnCount() == 7 && bang.getColumnName(0).contains("T2")
                    && bang.getColumnName(6).contains("CN")
                    && bang.getValueAt(0,cotHomNay) == ca && bang.getValueAt(0,cotNgayKhac) == caNgayKhac
                    && khoangDaTai.get().equals(List.of(dauTuan, dauTuan.plusDays(6))),
                    "Mặc định tải và hiển thị đủ tuần từ Thứ Hai đến Chủ nhật");
            nutTheoTen(p,"‹ Tuần trước").doClick(0);
            return null;
        });
        waitFor(() -> bang.getRowCount()==1 && bang.getValueAt(0,0)==caTuanTruoc);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan.minusDays(7), dauTuan.minusDays(1))),
                    "Tuần trước lùi đúng bảy ngày và tải đủ tuần");
            nutTheoTen(p,"Tuần sau ›").doClick(0);
            return null;
        });
        waitFor(() -> bang.getRowCount()==1 && bang.getValueAt(0,cotNgayKhac)==caNgayKhac);
        edt(() -> { nutTheoTen(p,"Tuần sau ›").doClick(0); return null; });
        waitFor(() -> bang.getRowCount()==1 && bang.getValueAt(0,6)==caTuanSau);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan.plusDays(7), dauTuan.plusDays(13))),
                    "Tuần sau tiến đúng bảy ngày và hiển thị ca Chủ nhật");
            var boChon = (BoChonNgay)get(p,"ngayXem");
            boChon.setNgay(LocalDate.of(2027,1,1));
            boChon.postActionEvent();
            return null;
        });
        waitFor(() -> !(Boolean)get(p,"dangXuLy"));
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(LocalDate.of(2026,12,28),LocalDate.of(2027,1,3)))
                    && bang.getColumnName(0).contains("28/12") && bang.getColumnName(6).contains("03/01"),
                    "Chọn ngày tải tuần tương ứng qua ranh giới năm");
            nutTheoTen(p,"Tuần này").doClick(0);
            return null;
        });
        waitFor(() -> bang.getRowCount()==1 && bang.getValueAt(0,cotNgayKhac)==caNgayKhac);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan,dauTuan.plusDays(6))), "Tuần này trở về tuần hiện tại");
            return null;
        });
        edt(() -> {
            text(p,"tim").setText("NV001"); text(p,"tim").postActionEvent();
            ok(bang.getRowCount() == 0 && ((JLabel)get(p,"trong")).isVisible(),
                    "Tìm Quản lý không hiện phân công và có trạng thái trống");
            text(p,"tim").setText(""); text(p,"tim").postActionEvent();
            bang.changeSelection(0, cotHomNay, false, false);
            return null;
        });
        waitFor(() -> text(p,"ma").getText().equals("PC-QA"));
        edt(() -> {
            if (!ThoiGian.bayGio().toLocalTime().isAfter(LocalTime.of(23, 59, 58))) {
                ok(button(p,"sua").isEnabled() && !button(p,"huy").isEnabled(), "Ca đang diễn ra có nút sửa và khóa hủy");
                button(p,"sua").doClick(0);
                ok(!text(p,"tuGio").isEditable() && text(p,"denGio").isEditable(), "Sửa ca đang diễn ra giữ giờ bắt đầu");
                button(p,"moi").doClick(0);
            }
            button(p,"them").doClick(0);
            ((JComboBox<?>)get(p, "ca")).setSelectedItem(CaLam.CHIEU);
            ok(LocalTime.parse(text(p,"tuGio").getText()).equals(CaLam.CHIEU.getGioSomNhat())
                    && LocalTime.parse(text(p,"denGio").getText()).equals(CaLam.CHIEU.getGioMuonNhat()),
                    "Giờ mặc định ca chiều lấy từ CaLam");
            ((JComboBox<?>)get(p,"nv")).setSelectedItem(leTan);
            ok(!((JComboBox<?>)get(p,"pk")).isEnabled(), "Lễ tân không phải chọn phòng");
            return null;
        });
        for (int[] size : new int[][] {{1366, 768}, {1920, 1080}}) {
            render(p, size[0] - 208, size[1] - 84, "phan-cong-" + size[0] + ".png");
            edt(() -> {
                JButton huy = button(p,"huy");
                JScrollPane ds = (JScrollPane)SwingUtilities.getAncestorOfClass(JScrollPane.class, bang);
                ok(ds.getViewport().getWidth() == bang.getColumnModel().getTotalColumnWidth()
                                && !ds.getHorizontalScrollBar().isVisible(), "Bảng tự dàn hết chiều rộng tại " + size[0]);
                ok(huy.getY() == button(p,"luu").getY() && button(p,"moi").getY() == button(p,"luu").getY()
                                && button(p,"luu").getWidth() >= button(p,"luu").getMinimumSize().width
                                && huy.getWidth() >= huy.getMinimumSize().width
                                && huy.getParent().getHeight() >= huy.getHeight()
                                && button(p,"luu").getVisibleRect().contains(0, 0, button(p,"luu").getWidth(), button(p,"luu").getHeight()),
                        "Làm mới, Hủy, Lưu nằm cùng hàng và đủ rộng tại " + size[0]);
                return null;
            });
        }
        LichCaNhanGUI caNhan = edt(() -> taoThu(LichCaNhanGUI.class,new Class<?>[]{PhanCongBUS.class},new PhanCongBUS(null) {
            @Override public List<PhanCong> layDanhSach(LocalDate tu, LocalDate den) {
                khoangDaTai.set(List.of(tu, den));
                return List.of(ca, caNgayKhac, caTuanTruoc, caTuanSau);
            }
        }));
        JTable bangCaNhan=(JTable)get(caNhan,"bang");
        waitFor(() -> bangCaNhan.getRowCount()==1);
        edt(() -> {
            ok(bangCaNhan.getColumnCount()==7 && bangCaNhan.getValueAt(0,cotHomNay)==ca
                    && bangCaNhan.getValueAt(0,cotNgayKhac)==caNgayKhac
                    && khoangDaTai.get().equals(List.of(dauTuan,dauTuan.plusDays(6)))
                    && children((Component)get(caNhan,"loc")).stream().noneMatch(JComboBox.class::isInstance),
                    "Lịch cá nhân chỉ dùng chế độ tuần và tải đủ bảy ngày ngay khi mở");
            nutTheoTen(caNhan,"‹ Tuần trước").doClick(0);
            return null;
        });
        waitFor(() -> bangCaNhan.getRowCount()==1 && bangCaNhan.getValueAt(0,0)==caTuanTruoc);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan.minusDays(7),dauTuan.minusDays(1))),
                    "Lịch cá nhân lùi đúng một tuần");
            nutTheoTen(caNhan,"Tuần sau ›").doClick(0);
            return null;
        });
        waitFor(() -> bangCaNhan.getRowCount()==1 && bangCaNhan.getValueAt(0,cotNgayKhac)==caNgayKhac);
        edt(() -> {
            nutTheoTen(caNhan,"Tuần sau ›").doClick(0);
            return null;
        });
        waitFor(() -> bangCaNhan.getRowCount()==1 && bangCaNhan.getValueAt(0,6)==caTuanSau);
        edt(() -> {
            ok(khoangDaTai.get().equals(List.of(dauTuan.plusDays(7),dauTuan.plusDays(13))),
                    "Lịch cá nhân mở tuần sau và hiển thị ca Chủ nhật");
            nutTheoTen(caNhan,"Tuần này").doClick(0);
            return null;
        });
        waitFor(() -> bangCaNhan.getRowCount()==1 && bangCaNhan.getValueAt(0,cotNgayKhac)==caNgayKhac);
        edt(() -> { bangCaNhan.changeSelection(0,cotNgayKhac,false,false); return null; });
        waitFor(() -> children((Component)get(caNhan,"form")).stream().anyMatch(x ->
                x instanceof JTextField t && t.getText().equals("Kiểm tra ngày khác")));
        edt(() -> {
            ok(bangCaNhan.getSelectedColumn()==cotNgayKhac, "Lịch cá nhân chọn đúng chi tiết ca ở cột ngày khác");
            return null;
        });
        render(caNhan,1158,684,"lich-ca-nhan-tuan-1366.png");
        edt(() -> {
            JLabel nhanMoi=(JLabel)PhongCachLichHen.oNhap("Họ tên *",new JTextField()).getComponent(0);
            JLabel nhanCu=(JLabel)GiaoDienChung.oNhap("Họ tên *",new JTextField()).getComponent(0);
            ok(nhanMoi.getText().contains("<font color='#C43838'>*</font>")
                    && nhanCu.getText().contains("<font color='#C43838'>*</font>"),
                    "Dấu bắt buộc dùng màu đỏ, áp dụng cả hai kiểu form Swing");
            return null;
        });
    }

    private static NhanVien nhanVien(String ma, String ten, ChucVu chucVu) {
        NhanVien n = new NhanVien();
        n.setMaNV(ma); n.setHoTen(ten); n.setChucVu(chucVu); n.setTrangThaiLamViec(true);
        return n;
    }

    public static JButton nutTheoTen(Component goc, String ten) {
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
            ok(table.getRowCount() == 1 && table.getValueAt(0,table.getColumn("Trạng thái").getModelIndex()).equals("Đã hủy"),
                    "Hủy lịch giữ bản ghi trong bộ lọc Đã hủy");
            return null;
        });
    }

    public static void awaitSnapshot(JComponent p,String name)throws Exception{for(int[] size:new int[][]{{1366,768},{1920,1080}}){render(p,size[0]-208,size[1]-84,name+"-"+size[0]+".png");edt(()->{JTable table=(JTable)get(p,"tblNgay");ok(p.getWidth()>1000&&table.getColumnCount()==8&&table.getColumnName(7).equals("Nội dung khám"),"Layout "+name+" tại "+size[0]+"×"+size[1]);return null;});}}
    public static JFrame preview()throws Exception{return edt(()->{GiaoDienChung.caiDat();Fixture f=new Fixture();var p=page(f);JFrame w=new JFrame("DentaFlow • Kiểm tra UI • Không ghi database");w.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);JPanel root=new JPanel(new BorderLayout());JPanel menu=GiaoDienChung.doc();menu.setOpaque(true);menu.setBackground(Color.WHITE);menu.setPreferredSize(new Dimension(208,0));menu.setBorder(new javax.swing.border.EmptyBorder(24,16,16,16));GiaoDienChung.them(menu,GiaoDienChung.chu("DentaFlow",23,true));GiaoDienChung.them(menu,GiaoDienChung.chu("Lễ tân · KIỂM THỬ UI",12,false));for(String name:List.of("Dashboard","Tiếp nhận & Lịch hẹn","Hồ sơ bệnh nhân","Thu ngân","Lịch làm việc"))GiaoDienChung.them(menu,GiaoDienChung.nut(name,false));root.add(menu,BorderLayout.WEST);JPanel content=new JPanel(new BorderLayout());JLabel header=GiaoDienChung.chu("Lễ tân / Tiếp nhận & Lịch hẹn                       DỮ LIỆU KIỂM THỬ · KHÔNG KẾT NỐI SQL",12,false);header.setBorder(new javax.swing.border.EmptyBorder(16,24,16,24));content.add(header,BorderLayout.NORTH);content.add(p);root.add(content);w.setContentPane(root);w.setSize(1366,768);w.setLocationRelativeTo(null);w.setVisible(true);return w;});}
    static void nativeDialog() throws Exception {
        JFrame w=preview();
        var p=edt(()->children(w).stream().filter(c->c instanceof TiepNhanLichHenGUI).map(c->(TiepNhanLichHenGUI)c).findFirst().orElseThrow());
        waitFor(() -> ((JTable)get(p,"tblNgay")).getRowCount() == 3);
        var screenContent = (JComponent)w.getContentPane();
        render(screenContent,screenContent.getWidth(),screenContent.getHeight(),"lich-hen-desktop.png");
        edt(()->{button(p,"btnThem").doClick(0);return null;});
        waitFor(()->get(p,"hopThoai") instanceof JDialog d&&d.isShowing());
        var datLich=(JDialog)get(p,"hopThoai");
        kiemTraLopPhuLongNhau(w,datLich);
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
        kiemTraLopPhuChonTep(w);
        edt(()->{ok(w.isShowing(),"Đóng dialog trả về trang lịch");w.dispose();return null;});
    }

    private static void kiemTraLopPhuLongNhau(JFrame w,JDialog datLich) throws Exception {
        waitFor(() -> w.getGlassPane() instanceof LopPhuModal);
        var lopChinh=edt(w::getGlassPane);
        var lopCuCuaForm=edt(datLich::getGlassPane);
        edt(() -> {
            var noiDung=w.getContentPane();
            var vungNoiDung=SwingUtilities.convertRectangle(noiDung.getParent(),noiDung.getBounds(),w.getRootPane());
            ok(lopChinh.isVisible()&&lopChinh.getBounds().contains(vungNoiDung)
                    &&!(lopCuCuaForm instanceof LopPhuModal),"Modal đặt lịch phủ toàn bộ vùng nội dung, form vẫn sáng"
                    +" (lớp phủ "+lopChinh.getBounds()+", nội dung "+vungNoiDung+")");
            return null;
        });
        var robot=new Robot(w.getGraphicsConfiguration().getDevice());
        robot.waitForIdle();
        var vungAnh=edt(() -> w.getGraphicsConfiguration().getBounds().intersection(w.getBounds()));
        ImageIO.write(robot.createScreenCapture(vungAnh),"png",OUT.resolve("modal-lop-phu.png").toFile());

        SwingUtilities.invokeLater(() -> JOptionPane.showConfirmDialog(datLich,"Kiểm tra lớp phủ lồng nhau",
                "Xác nhận",JOptionPane.OK_CANCEL_OPTION));
        waitFor(() -> datLich.getGlassPane() instanceof LopPhuModal);
        edt(() -> {
            ok(w.getGlassPane()==lopChinh&&datLich.getGlassPane().isVisible(),
                    "Hộp xác nhận phủ thêm form cha, không chồng lớp phủ lên màn chính");
            Arrays.stream(datLich.getOwnedWindows()).filter(Window::isShowing).findFirst().orElseThrow().dispose();
            return null;
        });
        waitFor(() -> datLich.getGlassPane()==lopCuCuaForm);
        edt(() -> {
            ok(w.getGlassPane()==lopChinh&&!lopCuCuaForm.isVisible(),"Đóng xác nhận chỉ gỡ lớp phủ của form cha");
            return null;
        });
    }

    private static void kiemTraLopPhuChonTep(JFrame w) throws Exception {
        waitFor(() -> !(w.getGlassPane() instanceof LopPhuModal));
        var lopCu=edt(w::getGlassPane);
        var chonTep=edt(JFileChooser::new);
        SwingUtilities.invokeLater(() -> chonTep.showSaveDialog(w));
        waitFor(() -> chonTep.isShowing()&&w.getGlassPane() instanceof LopPhuModal);
        edt(() -> {
            ok(w.getGlassPane().isVisible(),"Hộp chọn tệp dùng lớp phủ chung");
            chonTep.cancelSelection();
            return null;
        });
        waitFor(() -> !chonTep.isShowing()&&w.getGlassPane()==lopCu);
        edt(() -> {
            ok(!lopCu.isVisible(),"Đóng modal cuối khôi phục glass pane và độ sáng ban đầu");
            return null;
        });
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

    private static String stt(JTable bang,int hang) {
        return ((JLabel)bang.prepareRenderer(bang.getCellRenderer(hang,0),hang,0)).getText();
    }

    static void kiemTraChoDatLich() throws Exception {
        LocalDate ngay=ThoiGian.homNay().plusDays(7);
        var mot=new DeXuatTaiKham("DX-1","BN-1","PK-1","NV-1",null,ngay,ngay,30,
                "Tái khám","", "CHO_DAT_LICH","Bệnh nhân A","0900000001",List.of());
        var hai=new DeXuatTaiKham("DX-2","BN-2","PK-2","NV-1","DOT-2",ngay,ngay,45,
                "Tiếp tục điều trị","", "CHO_DAT_LICH","Bệnh nhân B","0900000002",List.of());
        var bus=new iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS(null){
            @Override public List<DeXuatTaiKham> danhSach(){return List.of(mot,hai);}
        };
        var daChon=new java.util.concurrent.atomic.AtomicReference<DeXuatTaiKham>();
        var panel=edt(()->new DeXuatTaiKhamPanel(null,null,daChon::set,bus));
        var bang=(JTable)get(panel,"bang");
        waitFor(()->bang.getRowCount()==2);
        edt(()->{
            ok(bang.getColumnName(0).equals("STT") && stt(bang,0).equals("1") && stt(bang,1).equals("2"),
                    "Chờ đặt lịch đánh STT ở cột đầu");
            var sdt=children(panel).stream().filter(JTextField.class::isInstance)
                    .map(JTextField.class::cast).findFirst().orElseThrow();
            sdt.setText("2");
            ok(bang.getRowCount()==1 && stt(bang,0).equals("1"),"Lọc Chờ đặt lịch đánh lại STT từ 1");
            bang.setRowSelectionInterval(0,0);
            nutTheoTen(panel,"Đặt lịch").doClick(0);
            ok(daChon.get()==hai,"Đặt lịch vẫn mở đúng yêu cầu sau khi lọc theo SĐT");
            sdt.setText("");
            return null;
        });
        render(panel,1050,480,"cho-dat-lich-stt.png");
    }

    public static void main(String[] args)throws Exception{
        System.setOut(new PrintStream(System.out,true,StandardCharsets.UTF_8));Files.createDirectories(OUT);
        if(Arrays.asList(args).contains("--preview")){auto=false;preview();return;}
        try {
            styles(); checkPage(); kiemTraChoDatLich(); hoSoVaTiepNhan(); phanCong();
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
