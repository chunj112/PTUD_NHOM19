package iuh.se.nhom19.gui;
import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import javax.swing.*;
import iuh.se.nhom19.bus.TaiChinhKeHoachBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.utils.*;
/** Lễ tân chốt giá một lần, phân bổ khoản thu; không xác nhận thanh toán tại đây. */
public class TaiChinhKeHoachPanel extends JPanel {
    public TaiChinhKeHoachPanel(PhienDangNhap phien){
        setLayout(new BorderLayout(8,8));
        var bus=new TaiChinhKeHoachBUS(phien);
        JLabel bao=new JLabel("Tìm chính xác SĐT; chi phí dự kiến không phải giá thỏa thuận.");
        JTextField sdt=new JTextField(),gia=new JTextField(),ten=new JTextField(),soTien=new JTextField(),thuTu=new JTextField("1"),ghiChu=new JTextField();
        BoChonNgay ngay=new BoChonNgay();
        JComboBox<SoDuKeHoach> goi=new JComboBox<>();
        JList<KhoanThuKeHoach> ds=new JList<>();
        ds.setVisibleRowCount(6);
        JPanel form=GiaoDienChung.doc();
        JButton tim=GiaoDienChung.nut("Tìm phác đồ",false),chot=GiaoDienChung.nut("Chốt giá thỏa thuận",true),them=GiaoDienChung.nut("Thêm khoản thu",true);
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("SĐT bệnh nhân",sdt),tim));
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Kế hoạch · giá trị / đã thu / còn lại",goi));
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("Giá gói thỏa thuận (VND nguyên)",gia),chot));
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("Thứ tự",thuTu),GiaoDienChung.oNhap("Tên khoản thu",ten)));
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("Số tiền (VND nguyên)",soTien),GiaoDienChung.oNhap("Ngày dự kiến thu",ngay)));
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Ghi chú",ghiChu));
        GiaoDienChung.them(form,them);
        GiaoDienChung.them(form,GiaoDienChung.chu("Khoản mới áp dụng cho một buổi khám thuộc kế hoạch, từ ngày đến hạn. Không tự thu khi thêm khoản.",11,false));
        add(form,BorderLayout.NORTH);
        add(new JScrollPane(ds),BorderLayout.CENTER);
        add(bao,BorderLayout.SOUTH);
        Runnable tai=()->{
            String so=sdt.getText().trim();
            TacVuGUI.chay(this,bao,()->bus.theoSDT(so),rows->{
                goi.removeAllItems();
                rows.forEach(goi::addItem);
                bao.setText(rows.isEmpty()?"Chưa có phác đồ.":"Đã tải số dư từ hóa đơn và thanh toán.");
            }
            );
        }
        ;
        tim.addActionListener(e->tai.run());
        sdt.addActionListener(e->tai.run());
        goi.addActionListener(e->{
            var k=(SoDuKeHoach)goi.getSelectedItem();
            if(k==null){
                ds.setListData(new KhoanThuKeHoach[0]);
                return;
            }
            String so=sdt.getText().trim();
            SwingUtilities.invokeLater(()->TacVuGUI.chay(this,bao,()->bus.cacKhoan(so,k.maKHDT()),rows->{
                if(goi.getSelectedItem()!=k)return;
                ds.setListData(rows.toArray(KhoanThuKeHoach[]::new));
                thuTu.setText(""+(rows.stream().mapToInt(KhoanThuKeHoach::thuTu).max().orElse(0)+1));
            }
            ));
        }
        );
        chot.addActionListener(e->{
            var k=(SoDuKeHoach)goi.getSelectedItem();
            if(k==null)return;
            try{
                String so=sdt.getText().trim();
                BigDecimal tien=new BigDecimal(gia.getText().trim());
                if(JOptionPane.showConfirmDialog(this,"Chốt giá gói "+ThoiGian.tien(tien)+"? Giá và khoản thu đã lưu không được sửa ghi đè.","Xác nhận",JOptionPane.YES_NO_OPTION)!=0)return;
                TacVuGUI.chay(this,bao,()->{
                    bus.chotGia(so,k.maKHDT(),tien);
                    return bus.theoSDT(so);
                }
                ,rows->{
                    goi.removeAllItems();
                    rows.forEach(goi::addItem);
                    gia.setText("");
                    bao.setText("Đã chốt giá thỏa thuận.");
                }
                );
            }
            catch(Exception ex){
                bao.setText(ex.getMessage());
            }
        }
        );
        them.addActionListener(e->{
            var k=(SoDuKeHoach)goi.getSelectedItem();
            if(k==null)return;
            try{
                String so=sdt.getText().trim();
                var q=new KhoanThuKeHoach(null,k.maKHDT(),null,Integer.parseInt(thuTu.getText()),ten.getText().trim(),new BigDecimal(soTien.getText().trim()),ngay.getNgay(),ghiChu.getText(),null,null);
                TacVuGUI.chay(this,bao,()->{
                    bus.themKhoan(so,q);
                    return bus.theoSDT(so);
                }
                ,rows->{
                    goi.removeAllItems();
                    rows.forEach(goi::addItem);
                    ten.setText("");
                    soTien.setText("");
                    ghiChu.setText("");
                    bao.setText("Đã thêm khoản thu; chưa phát sinh thanh toán.");
                }
                );
            }
            catch(Exception ex){
                bao.setText(ex.getMessage());
            }
        }
        );
        sdt.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            private void xoa(){
                goi.removeAllItems();
                ds.setListData(new KhoanThuKeHoach[0]);
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e){
                xoa();
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e){
                xoa();
            }
            public void changedUpdate(javax.swing.event.DocumentEvent e){
                xoa();
            }
        }
        );
    }
}
