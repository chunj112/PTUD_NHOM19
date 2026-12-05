package iuh.se.nhom19.gui.letan.lichhen;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.*;
import iuh.se.nhom19.bus.tiepnhan.TiepNhanBUS;
import iuh.se.nhom19.bus.tiepnhan.TiepNhanBUS.CaTaiKham;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

final class DatLichTaiKhamDialog extends JPanel {
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");
    private final TiepNhanBUS bus;
    private final DeXuatTaiKham deXuat;
    private final BoChonNgay ngay;
    private final JTextField thoiLuong = chiDoc(""), phong = chiDoc("Theo phân công");
    private final JTextField ghiChu = new JTextField();
    private final JComboBox<CaTaiKham> ca = new JComboBox<>();
    private final JComboBox<LocalTime> gio = new JComboBox<>();
    private final JLabel bao = GiaoDienChung.chu(" ",13,false);
    private final JButton huy = PhongCachLichHen.nut("Hủy",false);
    private final JButton xacNhan = PhongCachLichHen.nut("Xác nhận đặt lịch",true);

    DatLichTaiKhamDialog(TiepNhanBUS bus, DeXuatTaiKham dx) {
        this.bus = bus;
        this.deXuat = dx;
        var homNay = ThoiGian.homNay();
        ngay = new BoChonNgay(dx.tuNgay().isBefore(homNay)?homNay:dx.tuNgay());
        ngay.setChanNgayQuaKhu(true);
        thoiLuong.setText(dx.thoiLuongDuKien()+" phút");
        ca.setRenderer(renderer("Chọn ca làm"));
        gio.setRenderer(renderer("Chọn giờ khám"));
        ghiChu.putClientProperty("JTextField.placeholderText","Nhập ghi chú nếu cần");
        setLayout(new BorderLayout(0,12));
        setBackground(GiaoDienChung.NEN);
        setBorder(BorderFactory.createEmptyBorder(16,18,14,18));

        var dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,GiaoDienChung.chu("Đặt lịch tái khám",21,true));
        var benhNhan=GiaoDienChung.doc();
        GiaoDienChung.them(benhNhan,GiaoDienChung.chu(html(dx.hoTen()),16,true));
        benhNhan.add(GiaoDienChung.chu(dx.maBN(),13,false));
        benhNhan.add(GiaoDienChung.chu(html(dx.lyDo()),13,false));
        var the=PhongCachLichHen.card();
        the.add(benhNhan);
        the.setAlignmentX(Component.LEFT_ALIGNMENT);
        dau.add(the);
        add(dau,BorderLayout.NORTH);

        var form=GiaoDienChung.doc();
        var nhaSi=chiDoc(Objects.toString(dx.tenNhaSi(),dx.maNhaSi()));
        nhaSi.setToolTipText(nhaSi.getText());
        GiaoDienChung.them(form,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Nha sĩ phụ trách",nhaSi),
                PhongCachLichHen.oNhap("Thời lượng",thoiLuong)));
        GiaoDienChung.them(form,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày dự kiến",ngay),
                PhongCachLichHen.oNhap("Ca làm việc",ca)));
        GiaoDienChung.them(form,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Giờ khám",gio),
                PhongCachLichHen.oNhap("Phòng khám",phong)));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Ghi chú",ghiChu));
        form.add(bao);
        var cuon=new JScrollPane(form,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.getViewport().setBackground(GiaoDienChung.NEN);
        cuon.setBorder(null);
        add(cuon,BorderLayout.CENTER);

        var chan=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        chan.setOpaque(false);
        chan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1,0,0,0,GiaoDienChung.VIEN),
                BorderFactory.createEmptyBorder(10,0,0,0)));
        chan.add(huy);chan.add(xacNhan);
        add(chan,BorderLayout.SOUTH);
        ngay.addActionListener(e->taiCa());
        ca.addActionListener(e->dienGio());
        gio.addActionListener(e->xacNhan.setEnabled(ca.getSelectedItem()!=null&&gio.getSelectedItem()!=null));
        dienGio();
    }

    void taiCa() {
        ca.removeAllItems();
        dienGio();
        LocalDate ngayHen=ngay.getNgay();
        if(ngayHen==null)return;
        TacVuGUI.chay(this,bao,()->bus.khungTaiKham(deXuat.maDX(),ngayHen),ds->{
            thoiLuong.setText(ds.phut()+" phút");
            ca.setModel(new DefaultComboBoxModel<>(ds.cacCa().toArray(CaTaiKham[]::new)));
            ca.setSelectedIndex(-1);
            ca.setEnabled(!ds.cacCa().isEmpty());
            if(ds.cacCa().isEmpty()){
                bao.setForeground(GiaoDienChung.PHU);
                bao.setText("Nha sĩ không có ca đủ thời lượng vào ngày này.");
            }
            dienGio();
        });
    }

    private void dienGio() {
        var chon=(CaTaiKham)ca.getSelectedItem();
        gio.setModel(chon==null?new DefaultComboBoxModel<>()
                :new DefaultComboBoxModel<>(chon.gioTrong().toArray(LocalTime[]::new)));
        gio.setSelectedIndex(-1);
        gio.setEnabled(chon!=null&&!chon.gioTrong().isEmpty());
        phong.setText(chon==null?"Theo phân công":chon.ca().getPhong().getMaPhong()+" · "+chon.ca().getPhong().getTenPhong());
        xacNhan.setEnabled(false);
    }

    void khiLuu(Consumer<String> xong) {
        xacNhan.addActionListener(e->{
            var chon=(CaTaiKham)ca.getSelectedItem();
            var gioHen=(LocalTime)gio.getSelectedItem();
            var ngayHen=ngay.getNgay();
            if(chon==null||gioHen==null||ngayHen==null)return;
            var h=new LichHen();
            h.setMaDX(deXuat.maDX());h.setMaBN(deXuat.maBN());
            h.setHoTen(deXuat.hoTen());h.setSoDienThoai(deXuat.soDienThoai());
            h.setNgayHen(ngayHen);h.setGioBatDau(gioHen);
            h.setLyDoKham(deXuat.lyDo());h.setDichVuDuKien(deXuat.dichVu());
            String note=ghiChu.getText().strip();
            if(!note.isEmpty())h.setGhiChu(note);
            TacVuGUI.chay(this,bao,()->bus.luuLich(h,chon.ca().getMaPC()),xong);
        });
    }

    static void mo(Component chu,TiepNhanBUS bus,DeXuatTaiKham dx,Consumer<String> xong) {
        mo(chu,bus,dx,(ma,ngay)->xong.accept(ma));
    }

    static void mo(Component chu,TiepNhanBUS bus,DeXuatTaiKham dx,java.util.function.BiConsumer<String,LocalDate> xong) {
        var owner=chu instanceof java.awt.Window w?w:SwingUtilities.getWindowAncestor(chu);
        var d=new JDialog(owner,"Đặt lịch tái khám",Dialog.ModalityType.DOCUMENT_MODAL);
        var form=new DatLichTaiKhamDialog(bus,dx);
        d.setContentPane(form);
        d.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        Runnable dong=()->{if(!Boolean.TRUE.equals(form.getClientProperty("dangGhi")))d.dispose();};
        d.addWindowListener(new WindowAdapter(){
            @Override public void windowClosing(WindowEvent e){dong.run();}
        });
        form.huy.addActionListener(e->dong.run());
        d.getRootPane().registerKeyboardAction(e->dong.run(),KeyStroke.getKeyStroke("ESCAPE"),JComponent.WHEN_IN_FOCUSED_WINDOW);
        form.khiLuu(ma->{d.dispose();xong.accept(ma,form.ngay.getNgay());});
        Rectangle vung=d.getGraphicsConfiguration().getBounds();
        d.setSize(new Dimension(Math.min(730,vung.width-36),Math.min(570,vung.height-70)));
        d.setLocationRelativeTo(chu);
        SwingUtilities.invokeLater(()->{if(d.isShowing())form.taiCa();});
        d.setVisible(true);
    }

    private static JTextField chiDoc(String s) {
        var o=new JTextField(s);
        o.setEditable(false);
        return o;
    }

    private static DefaultListCellRenderer renderer(String trong) {
        return new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                return super.getListCellRendererComponent(list,value==null?trong:value instanceof LocalTime g?GIO.format(g):value,
                        index,selected,focus);
            }
        };
    }

    private static String html(String s){
        return "<html>"+Objects.toString(s,"").replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")+"</html>";
    }
}
