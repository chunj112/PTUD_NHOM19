package iuh.se.nhom19.gui;

import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import javax.swing.*;
import iuh.se.nhom19.bus.HoSoBenhNhanBUS;
import iuh.se.nhom19.bus.TaiChinhKeHoachBUS;
import iuh.se.nhom19.entity.record.SoDuKeHoach;
import iuh.se.nhom19.utils.*;

final class TaiChinhKeHoachPanel extends JPanel {
    private final TaiChinhKeHoachBUS bus;
    private final JTextField sdt = new ONhapSoDienThoai();
    private final JComboBox<SoDuKeHoach> goi=new JComboBox<>();
    private final JLabel bao=GiaoDienChung.chu(" ",12,false);
    private final JPanel form=GiaoDienChung.doc();
    private boolean dangDien;

    TaiChinhKeHoachPanel(PhienDangNhap phien, String dienThoai) {
        bus=new TaiChinhKeHoachBUS(phien);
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
        TacVuGUI.chay(this,bao,()->bus.chiTiet(so,k.maKHDT()),x->dien(so,x));
    }

    private void dien(String so,TaiChinhKeHoachBUS.ChiTietGoi g) {
        form.removeAll();
        var k=g.tong();
        GiaoDienChung.them(form,GiaoDienChung.chu(k.ten(),18,true));
        GiaoDienChung.them(form,GiaoDienChung.chu("Đã thu: "+ThoiGian.tien(k.daThu())+" · Đến hạn: "+ThoiGian.tien(g.denHan()),13,true));
        boolean chuaDu=g.cacDot().stream().anyMatch(d->!d.daPhanBo()&&!"Bỏ qua".equals(d.trangThai()));
        JTextField gia=new JTextField(k.giaThoaThuan()==null?"":k.giaThoaThuan().stripTrailingZeros().toPlainString());
        gia.setEditable(!g.tuVanV4()&&k.giaThoaThuan()==null);
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Giá thỏa thuận (VND)",gia));
        Map<String,JTextField> phanBo=new LinkedHashMap<>();
        for(var d:g.cacDot()) {
            if("Bỏ qua".equals(d.trangThai()))continue;
            JTextField t=new JTextField(d.soTien()==null?"":d.soTien().stripTrailingZeros().toPlainString());
            t.setEditable(!g.tuVanV4()&&!d.daPhanBo());
            phanBo.put(d.maDot(),t);
            GiaoDienChung.them(form,PhongCachLichHen.oNhap(d.ten()+" · "+d.trangThai(),t));
        }
        if(chuaDu&&g.tuVanV4()) {
            GiaoDienChung.them(form,GiaoDienChung.chu("Phác đồ đang chờ xác nhận chi phí và phân bổ.",13,false));
        } else if(chuaDu) {
            GiaoDienChung.them(form,GiaoDienChung.chu("Tổng phân bổ phải bằng giá thỏa thuận.",13,false));
            JButton chot=PhongCachLichHen.nut("Chốt giá & phân bổ",true);
            chot.addActionListener(e->{
                if(!sdt.getText().trim().equals(so)){bao.setText("Tra cứu lại trước khi chốt giá.");return;}
                try {
                    BigDecimal tong=DinhDangTienNhap.layTien(gia.getText());
                    Map<String,BigDecimal> ds=new LinkedHashMap<>();
                    for(var row:phanBo.entrySet())ds.put(row.getKey(),DinhDangTienNhap.layTien(row.getValue().getText()));
                    if(JOptionPane.showConfirmDialog(this,"Chốt giá "+ThoiGian.tien(tong)+" và phân bổ các đợt?",
                            "Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
                    TacVuGUI.chay(this,bao,()->{bus.chotGiaVaPhanBo(so,k.maKHDT(),tong,ds);return bus.chiTiet(so,k.maKHDT());},moi->{
                        dien(so,moi);bao.setForeground(GiaoDienChung.XANH);bao.setText("Đã chốt giá và phân bổ.");
                    });
                } catch(IllegalArgumentException loi) {bao.setForeground(GiaoDienChung.DO);bao.setText("Nhập số tiền VND hợp lệ.");}
            });
            GiaoDienChung.them(form,chot);
        }
        revalidate();repaint();
    }
}
