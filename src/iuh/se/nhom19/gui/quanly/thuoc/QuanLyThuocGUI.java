package iuh.se.nhom19.gui.quanly.thuoc;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.danhmuc.ThuocBUS;
import iuh.se.nhom19.entity.danhmuc.Thuoc;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

public final class QuanLyThuocGUI extends JPanel {
    private final ThuocBUS bus;
    private final JTextField tim=new JTextField();
    private final JComboBox<String> trangThai=new JComboBox<>(new String[]{"Tất cả trạng thái","Hoạt động","Ngừng sử dụng"});
    private final JLabel thongBao=GiaoDienChung.chu(" ",12,false);
    private final JLabel soDong=GiaoDienChung.chu(" ",12,false);
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"Mã thuốc","Tên thuốc","Hoạt chất","Hàm lượng","Đơn vị","Trạng thái"},0) {
        @Override public boolean isCellEditable(int dong,int cot){return false;}
    };
    private final JTable bang=new JTable(model);
    private final JButton sua=PhongCachLichHen.nutGon("Sửa thuốc",false);
    private List<Thuoc> duLieu=List.of();

    public QuanLyThuocGUI(ThuocBUS bus) {
        this.bus=bus;
        setLayout(new BorderLayout(0,10));setBackground(PhongCachLamSang.NEN);
        setBorder(BorderFactory.createEmptyBorder(14,14,14,14));
        var dau=GiaoDienChung.doc();
        var them=PhongCachLichHen.nutGon("+ Thêm thuốc",true);
        GiaoDienChung.them(dau,GiaoDienChung.hangHaiDau(GiaoDienChung.chu("Quản lý thuốc",23,true),them));
        var timNut=PhongCachLichHen.nutGon("Tìm thuốc",false);
        var loc=new JPanel(new BorderLayout(8,0));loc.setOpaque(false);
        loc.add(PhongCachLichHen.oNhap("Tên thuốc, hoạt chất hoặc mã",tim));
        loc.add(PhongCachLichHen.oNhap("Trạng thái",trangThai),BorderLayout.EAST);
        var hangLoc=new JPanel(new BorderLayout(8,0));hangLoc.setOpaque(false);hangLoc.add(loc);
        var phai=new JPanel(new BorderLayout());phai.setOpaque(false);phai.add(timNut,BorderLayout.SOUTH);
        hangLoc.add(phai,BorderLayout.EAST);
        GiaoDienChung.them(dau,hangLoc);add(dau,BorderLayout.NORTH);
        PhongCachLichHen.bang(bang,false);bang.setRowHeight(38);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var card=PhongCachLamSang.the(9);var cuon=new JScrollPane(bang);cuon.setBorder(null);card.add(cuon);add(card);
        var chan=GiaoDienChung.doc();chan.add(soDong);chan.add(thongBao);
        add(GiaoDienChung.hangHaiDau(chan,sua),BorderLayout.SOUTH);
        sua.setEnabled(false);
        bang.getSelectionModel().addListSelectionListener(e->sua.setEnabled(bang.getSelectedRow()>=0));
        sua.addActionListener(e->{int row=bang.getSelectedRow();if(row>=0)mo(duLieu.get(bang.convertRowIndexToModel(row)));});
        them.addActionListener(e->mo(null));timNut.addActionListener(e->tai());
        tim.addActionListener(e->tai());trangThai.addActionListener(e->tai());
        SwingUtilities.invokeLater(this::tai);
    }

    private void tai() {
        String tu=tim.getText();
        Boolean loc=switch(trangThai.getSelectedIndex()){case 1->true;case 2->false;default->null;};
        TacVuGUI.chay(this,thongBao,()->bus.danhMuc(tu,loc),ds->{
            duLieu=ds;model.setRowCount(0);
            ds.forEach(t->model.addRow(new Object[]{t.maHienThi(),t.ten(),t.hoatChat(),t.hamLuong(),t.donVi(),
                    t.hoatDong()?"Hoạt động":"Ngừng sử dụng"}));
            soDong.setText(ds.isEmpty()?"Không tìm thấy thuốc phù hợp.":"Hiển thị "+ds.size()+" thuốc");
            sua.setEnabled(false);
        });
    }

    private void mo(Thuoc t) {
        var dialog=new JDialog(SwingUtilities.getWindowAncestor(this),t==null?"Thêm thuốc":"Sửa thuốc",Dialog.ModalityType.APPLICATION_MODAL);
        var root=PhongCachLamSang.the(14);var form=GiaoDienChung.doc();
        var ten=new JTextField(t==null?"":t.ten());var hoatChat=new JTextField(t==null?"":t.hoatChat());
        var hamLuong=new JTextField(t==null?"":t.hamLuong());var donVi=new JComboBox<>(Thuoc.DonVi.values());
        var ghiChu=new JTextArea(t==null?"":t.ghiChu(),3,25);ghiChu.setLineWrap(true);ghiChu.setWrapStyleWord(true);
        var hoatDong=new JComboBox<>(new String[]{"Hoạt động","Ngừng sử dụng"});
        if(t!=null){donVi.setSelectedItem(t.donVi());hoatDong.setSelectedIndex(t.hoatDong()?0:1);}
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Tên thuốc *",ten));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Hoạt chất",hoatChat));
        GiaoDienChung.them(form,PhongCachLamSang.cot(new Component[]{PhongCachLichHen.oNhap("Hàm lượng *",hamLuong),
                PhongCachLichHen.oNhap("Đơn vị tính *",donVi)},new double[]{.6,.4},8,true));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Ghi chú",new JScrollPane(ghiChu)));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Trạng thái",hoatDong));root.add(form);
        var bao=PhongCachLamSang.vanBan(" ",12,false);
        var huy=PhongCachLichHen.nutGon("Hủy",false);var luu=PhongCachLichHen.nutGon("Lưu thuốc",true);
        root.add(GiaoDienChung.hangHaiDau(bao,GiaoDienChung.hang(huy,luu)),BorderLayout.SOUTH);
        huy.addActionListener(e->dialog.dispose());
        luu.addActionListener(e->{
            var moi=new Thuoc(t==null?0:t.maThuoc(),ten.getText(),hoatChat.getText(),hamLuong.getText(),
                    (Thuoc.DonVi)donVi.getSelectedItem(),ghiChu.getText(),hoatDong.getSelectedIndex()==0);
            TacVuGUI.chay(root,bao,()->{bus.luu(moi);return true;},x->{dialog.dispose();tai();});
        });
        dialog.setContentPane(root);dialog.pack();dialog.setSize(Math.max(485,dialog.getWidth()),dialog.getHeight());
        dialog.setLocationRelativeTo(this);dialog.setVisible(true);
    }
}
