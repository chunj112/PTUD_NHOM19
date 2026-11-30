package iuh.se.nhom19.gui;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.DeXuatTaiKhamBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.utils.*;
public class DeXuatTaiKhamPanel extends JPanel {
    private final DeXuatTaiKhamBUS bus;
    private final JLabel bao=new JLabel(" ");
    private final DefaultTableModel model=new DefaultTableModel(new String[]{
        "Bệnh nhân","Khoảng ngày","Phút","Nha sĩ","Đợt","Lý do","Trạng thái"
    }
    ,0){
        public boolean isCellEditable(int r,int c){
            return false;
        }
    }
    ;
    private final JTable bang=new JTable(model);
    private List<DeXuatTaiKham> ds=List.of();
    public DeXuatTaiKhamPanel(PhienDangNhap phien,Consumer<DeXuatTaiKham> chon){
        bus=new DeXuatTaiKhamBUS(phien);
        setLayout(new BorderLayout(6,6));
        JTextField sdt=new JTextField();
        JButton tim=GiaoDienChung.nut("Tìm đề xuất theo SĐT",false),dat=GiaoDienChung.nut("Dùng đề xuất đặt lịch",true);
        add(GiaoDienChung.hang(GiaoDienChung.oNhap("SĐT bệnh nhân",sdt),tim),BorderLayout.NORTH);
        bang.setRowHeight(34);
        add(new JScrollPane(bang),BorderLayout.CENTER);
        add(GiaoDienChung.hang(bao,dat),BorderLayout.SOUTH);
        Runnable tra=()->{
            String so=sdt.getText().trim();
            TacVuGUI.chay(this,bao,()->bus.timSDT(so),rows->{
                ds=rows;
                hien();
                bao.setText(rows.isEmpty()?"Không có đề xuất chờ đặt lịch.":"Chọn đề xuất; giờ hẹn vẫn cần lễ tân xác nhận.");
            }
            );
        }
        ;
        tim.addActionListener(e->tra.run());
        sdt.addActionListener(e->tra.run());
        dat.addActionListener(e->{
            int i=bang.getSelectedRow();
            if(i>=0&&i<ds.size())chon.accept(ds.get(i));
        }
        );
        sdt.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            private void xoa(){
                ds=List.of();
                hien();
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
    public DeXuatTaiKhamPanel(PhienDangNhap phien,String maPhieu,List<DichVu> danhMuc,Supplier<DotDieuTri> dot){
        bus=new DeXuatTaiKhamBUS(phien);
        setLayout(new BorderLayout(8,8));
        bang.setRowHeight(32);
        add(new JScrollPane(bang),BorderLayout.CENTER);
        JPanel form=GiaoDienChung.doc();
        BoChonNgay tu=new BoChonNgay(ThoiGian.homNay().plusDays(7)),den=new BoChonNgay(ThoiGian.homNay().plusDays(14));
        JTextField lyDo=new JTextField(),ghiChu=new JTextField(),phut=new JTextField("30");
        JList<DichVu> dichVu=new JList<>(new Vector<>(danhMuc));
        dichVu.setVisibleRowCount(3);
        dichVu.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        GiaoDienChung.them(form,GiaoDienChung.chu("Chọn đợt ở tab Phác đồ trước, hoặc để trống để tái khám ngoài phác đồ.",12,false));
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("Từ ngày",tu),GiaoDienChung.oNhap("Đến ngày",den),GiaoDienChung.oNhap("Thời lượng phút",phut)));
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Dịch vụ dự kiến (Ctrl để chọn nhiều)",new JScrollPane(dichVu)));
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Lý do tái khám",lyDo));
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Ghi chú đặt lịch",ghiChu));
        JButton tao=GiaoDienChung.nut("Đề xuất tái khám",true),tai=GiaoDienChung.nut("Tải lại đề xuất",false);
        GiaoDienChung.them(form,GiaoDienChung.hang(tao,tai));
        GiaoDienChung.them(form,bao);
        add(form,BorderLayout.SOUTH);
        Runnable doc=()->TacVuGUI.chay(this,bao,()->bus.theoPhieu(maPhieu),rows->{
            ds=rows;
            hien();
        }
        );
        tai.addActionListener(e->doc.run());
        tao.addActionListener(e->{
            try{
                var d=dot.get();
                var duKien=dichVu.getSelectedValuesList().stream().map(v->new DichVuLichHen(v.getMaDV(),v.getTenDV(),v.getThoiGianThucHien())).toList();
                var input=new DeXuatTaiKham(null,null,null,null,d==null?null:d.getMaDot(),tu.getNgay(),den.getNgay(),Integer.parseInt(phut.getText()),lyDo.getText(),ghiChu.getText(),null,null,null,duKien);
                DeXuatTaiKhamBUS.kiemTra(input);
                if(d!=null&&d.getMaDot()==null)throw new IllegalArgumentException("Lưu kế hoạch/đợt trước khi đề xuất.");
                if(JOptionPane.showConfirmDialog(this,"Tạo đề xuất tái khám"+(d==null?" ngoài phác đồ":" cho đợt "+d.getTen())+"? Chưa giữ chỗ lịch.","Xác nhận",JOptionPane.YES_NO_OPTION)!=0)return;
                TacVuGUI.chay(this,bao,()->{
                    bus.tao(maPhieu,input);
                    return bus.theoPhieu(maPhieu);
                }
                ,rows->{
                    ds=rows;
                    hien();
                    lyDo.setText("");
                    ghiChu.setText("");
                    bao.setText("Đã tạo đề xuất, chờ lễ tân đặt lịch.");
                }
                );
            }
            catch(Exception ex){
                bao.setText(ex.getMessage());
            }
        }
        );
        SwingUtilities.invokeLater(doc);
    }
    private void hien(){
        model.setRowCount(0);
        for(var d:ds)model.addRow(new Object[]{
            d.hoTen(),d.tuNgay()+" – "+(d.denNgay()==null?"Không giới hạn":d.denNgay()),d.thoiLuongDuKien(),d.maNhaSi(),d.maDotDieuTri(),d.lyDo(),d.tenTrangThai()
        }
        );
    }
}
