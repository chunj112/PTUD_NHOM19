package iuh.se.nhom19.gui;

import java.awt.*;


import javax.swing.*;
import iuh.se.nhom19.bus.HoSoBenhNhanBUS;
import iuh.se.nhom19.bus.TaiChinhKeHoachBUS;
import iuh.se.nhom19.entity.SoDuKeHoach;
import iuh.se.nhom19.utils.*;

final class TaiChinhKeHoachPanel extends JPanel {
    private final TaiChinhKeHoachBUS bus;
    private final JTextField sdt=new JTextField();
    private final JComboBox<SoDuKeHoach> goi=new JComboBox<>();
    private final JLabel bao=GiaoDienChung.chu(" ",12,false);
    private final JPanel form=GiaoDienChung.doc();
    private boolean dangDien;

    TaiChinhKeHoachPanel(PhienDangNhap phien, String dienThoai) {
        bus=new TaiChinhKeHoachBUS(phien);
        goi.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int i,boolean chon,boolean focus){
                return super.getListCellRendererComponent(list,value instanceof SoDuKeHoach k?k.ten():value,i,chon,focus);
            }
        });
        setLayout(new BorderLayout(0,10));
        JPanel dau=GiaoDienChung.doc();
        JButton tra=PhongCachLichHen.nut("Tra cứu",true);
        JPanel hang=new JPanel(new BorderLayout(8,0));
        hang.add(PhongCachLichHen.oNhap("SĐT bệnh nhân",sdt),BorderLayout.CENTER);
        JPanel k=new JPanel(new BorderLayout());k.add(tra,BorderLayout.SOUTH);hang.add(k,BorderLayout.EAST);
        hang.setMaximumSize(new Dimension(Integer.MAX_VALUE,hang.getPreferredSize().height));
        GiaoDienChung.them(dau,hang);
        GiaoDienChung.them(dau,PhongCachLichHen.oNhap("Phác đồ",goi));
        add(dau,BorderLayout.NORTH);
        JScrollPane cuon=new JScrollPane(form);cuon.setBorder(null);
        cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.getVerticalScrollBar().setUnitIncrement(20);
        add(cuon,BorderLayout.CENTER);add(bao,BorderLayout.SOUTH);
        tra.addActionListener(e->tra(null));
        sdt.addActionListener(e->tra(null));
        TimSDTGUI.khiNhap(sdt,() -> {
            dangDien=true;
            goi.removeAllItems();
            dangDien=false;
            form.removeAll();
            bao.setText(" ");
            revalidate();repaint();
        });
        TimSDTGUI.goiYHoSo(sdt,new HoSoBenhNhanBUS(phien)::layDanhSach,() -> true,() -> tra(null),loi -> {
            bao.setForeground(GiaoDienChung.DO);
            bao.setText("Chưa tải được gợi ý SĐT.");
        });
        goi.addActionListener(e->{if(!dangDien)taiChiTiet();});
        if(dienThoai!=null&&!dienThoai.isBlank()) {
            sdt.setText(dienThoai);SwingUtilities.invokeLater(()->tra(null));
        }
    }

    private void tra(String ma) {
        String so=sdt.getText().trim();
        if (!so.matches("0[0-9]{9}")) {
            bao.setForeground(GiaoDienChung.PHU);
            bao.setText("Chọn bệnh nhân từ gợi ý hoặc nhập đủ 10 chữ số.");
            sdt.requestFocusInWindow();
            return;
        }
        TacVuGUI.chay(this,bao,()->bus.theoSDT(so),ds->{
            dangDien=true;
            goi.removeAllItems();
            for(var k:ds){goi.addItem(k);if(k.maKHDT().equals(ma))goi.setSelectedItem(k);}
            dangDien=false;
            if(ds.isEmpty()){form.removeAll();bao.setForeground(GiaoDienChung.PHU);bao.setText("Không có phác đồ cho SĐT này.");revalidate();repaint();}
            else taiChiTiet();
        });
    }

    private void taiChiTiet() {
        var k=(SoDuKeHoach)goi.getSelectedItem();
        if(k==null)return;
        String so=sdt.getText().trim();
        TacVuGUI.chay(this,bao,()->bus.chiTiet(so,k.maKHDT()),this::dien);
    }

    private void dien(TaiChinhKeHoachBUS.ChiTietGoi g) {
        form.removeAll();
        GiaoDienChung.them(form,ThuNganGUI.taoTienDo(g));
        revalidate();repaint();
    }
}
