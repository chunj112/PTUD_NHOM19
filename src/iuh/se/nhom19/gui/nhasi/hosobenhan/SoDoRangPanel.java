package iuh.se.nhom19.gui.nhasi.hosobenhan;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.bus.hosobenhan.SoDoRangBUS;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.gui.common.components.BoChonPhamViRang;
import iuh.se.nhom19.gui.common.components.NutRang;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
public class SoDoRangPanel extends JPanel {
    private final Map<Integer,JToggleButton> nut=new LinkedHashMap<>();
    private final JTextField mat=new JTextField();
    private final JTextArea ghiChu=new JTextArea(2,15);
    private final JComboBox<String> tinhTrang=new JComboBox<>(TinhTrangRang.TINH_TRANG),giaiDoan=new JComboBox<>(TinhTrangRang.GIAI_DOAN);
    private final JComboBox<ChiTietPhieuKham> dichVu=new JComboBox<>();
    private final JLabel chon=new JLabel("Chưa chọn răng"),bao=new JLabel(" ");
    private final SoDoRangBUS bus;
    private final String nguon,ma;
    private boolean dirty;
    public SoDoRangPanel(PhienDangNhap phien,String nguon,String ma,boolean sua,List<ChiTietPhieuKham> ds) {
        this.bus=new SoDoRangBUS(phien);
        this.nguon=nguon;
        this.ma=ma;
        setLayout(new BorderLayout(8,8));
        JPanel tren=new JPanel(new BorderLayout(5,5));
        tren.add(new JLabel("Sơ đồ răng vĩnh viễn · Phải người bệnh ở bên trái màn hình"),BorderLayout.NORTH);
        JPanel rang=new JPanel(new GridLayout(2,16,3,8));
        int[] fdi={
            18,17,16,15,14,13,12,11,21,22,23,24,25,26,27,28,48,47,46,45,44,43,42,41,31,32,33,34,35,36,37,38
        }
        ;
        for(int f:fdi){
            var b=new NutRang(f);
            b.setMargin(new Insets(5,0,5,0));
            b.setToolTipText("Răng FDI "+f);
            b.getAccessibleContext().setAccessibleName("Răng FDI "+f);
            nut.put(f,b);
            rang.add(b);
            b.addActionListener(e->{
                BoChonPhamViRang.toMau(b,BoChonPhamViRang.DA_GHI.equals(b.getBackground()));
                chon.setText(BoChonPhamViRang.dinhDang(layRang()));
            });
        }
        tren.add(rang,BorderLayout.CENTER);
        tren.add(new JLabel("Hàng trên: hàm trên · Hàng dưới: hàm dưới · Vàng: răng đã ghi nhận"),BorderLayout.SOUTH);
        add(tren,BorderLayout.NORTH);
        JTextArea ketQua=new JTextArea();
        ketQua.setEditable(false);
        add(new JScrollPane(ketQua),BorderLayout.CENTER);
        JPanel form=GiaoDienChung.doc();
        GiaoDienChung.them(form,chon);
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("Tình trạng",tinhTrang),GiaoDienChung.oNhap("Giai đoạn",giaiDoan),GiaoDienChung.oNhap("Mặt răng (O/M/D/B/L, tùy chọn)",mat)));
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Ghi chú",new JScrollPane(ghiChu)));
        dichVu.addItem(null);
        ds.forEach(dichVu::addItem);
        dichVu.setRenderer(new DefaultListCellRenderer(){
            public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                return super.getListCellRendererComponent(l,v instanceof ChiTietPhieuKham d?d.getDichVu().getTenDV():"Không gắn dịch vụ",i,s,f);
            }
        }
        );
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Dịch vụ liên quan · không tự đổi số lượng",dichVu));
        JButton luu=GiaoDienChung.nut("Lưu ghi nhận",true),bo=GiaoDienChung.nut("Bỏ liên kết răng",false),tai=GiaoDienChung.nut("Tải lại",false);
        JButton xemRang=GiaoDienChung.nut("Xem răng của dịch vụ",false);
        GiaoDienChung.them(form,xemRang);
        xemRang.addActionListener(e->{
            var d=(ChiTietPhieuKham)dichVu.getSelectedItem();
            if(d==null)return;
            TacVuGUI.chay(this,bao,()->bus.lienKet(ma,d.getMaCTPK()),rs->{
                nut.forEach((f,b)->b.setSelected(rs.contains(f)));
                chon.setText("Răng của dịch vụ: "+rs);
            }
            );
        }
        );
        GiaoDienChung.them(form,GiaoDienChung.hang(luu,bo,tai));
        GiaoDienChung.them(form,bao);
        add(form,BorderLayout.SOUTH);
        Runnable doc=()->TacVuGUI.chay(this,bao,()->bus.lay(nguon,ma),rs->{
            hien(rs,ketQua);
            dirty=false;
        }
        );
        luu.addActionListener(e->{
            var rows=layRang().stream().map(f->new TinhTrangRang(f,mat.getText(),(String)tinhTrang.getSelectedItem(),(String)giaiDoan.getSelectedItem(),ghiChu.getText())).toList();
            var d=(ChiTietPhieuKham)dichVu.getSelectedItem();
            TacVuGUI.chay(this,bao,()->bus.luu(ma,rows,d==null?null:d.getMaCTPK(),false),rs->{
                hien(rs,ketQua);
                dirty=false;
                bao.setText("Đã lưu sơ đồ răng.");
            }
            );
        }
        );
        bo.addActionListener(e->{
            var d=(ChiTietPhieuKham)dichVu.getSelectedItem();
            if(d==null)return;
            var rows=layRang().stream().map(f->new TinhTrangRang(f,mat.getText(),(String)tinhTrang.getSelectedItem(),(String)giaiDoan.getSelectedItem(),ghiChu.getText())).toList();
            TacVuGUI.chay(this,bao,()->bus.luu(ma,rows,d.getMaCTPK(),true),rs->{
                hien(rs,ketQua);
                dirty=false;
                bao.setText("Đã bỏ liên kết răng của dịch vụ.");
            }
            );
        }
        );
        tai.addActionListener(e->{
            if(!dirty||JOptionPane.showConfirmDialog(this,"Bỏ nội dung sơ đồ chưa lưu?","Xác nhận",JOptionPane.YES_NO_OPTION)==0)doc.run();
        }
        );
        tinhTrang.addActionListener(e->dirty=true);
        giaiDoan.addActionListener(e->dirty=true);
        javax.swing.event.DocumentListener thay=new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){
                dirty=true;
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e){
                dirty=true;
            }
            public void changedUpdate(javax.swing.event.DocumentEvent e){
                dirty=true;
            }
        }
        ;
        mat.getDocument().addDocumentListener(thay);
        ghiChu.getDocument().addDocumentListener(thay);
        luu.setEnabled(sua);
        bo.setEnabled(sua);
        mat.setEditable(sua);
        ghiChu.setEditable(sua);
        tinhTrang.setEnabled(sua);
        giaiDoan.setEnabled(sua);
        dichVu.setEnabled(sua);
        SwingUtilities.invokeLater(doc);
    }
    public Set<Integer> layRang(){
        Set<Integer>s=new TreeSet<>();
        nut.forEach((f,b)->{
            if(b.isSelected())s.add(f);
        }
        );
        return s;
    }
    public void capNhatDichVu(List<ChiTietPhieuKham> ds){
        var cu=(ChiTietPhieuKham)dichVu.getSelectedItem();
        dichVu.removeAllItems();
        dichVu.addItem(null);
        for(var d:ds){
            dichVu.addItem(d);
            if(cu!=null&&cu.getMaCTPK().equals(d.getMaCTPK()))dichVu.setSelectedItem(d);
        }
    }
    public boolean coThayDoi(){
        return dirty||Boolean.TRUE.equals(getClientProperty("dangGhi"));
    }
    private void hien(List<TinhTrangRang> ds,JTextArea o){
        nut.values().forEach(b->{
            BoChonPhamViRang.toMau(b,false);
            b.setToolTipText("Răng FDI "+b.getText());
        }
        );
        StringBuilder s=new StringBuilder("Ghi chú cũ trong chi tiết dịch vụ vẫn được giữ nguyên.\n");
        for(var d:ds){
            var b=nut.get(d.soRangFDI());
            BoChonPhamViRang.toMau(b,true);
            b.setToolTipText(d.soRangFDI()+" · "+d.tinhTrang()+" · "+d.giaiDoan());
            s.append(d.soRangFDI()).append(" · ").append(d.tinhTrang()).append(" · ").append(d.giaiDoan()).append(" · ").append(d.matRang()).append(" · ").append(d.ghiChu()).append('\n');
        }
        o.setText(s.toString());
    }
}
