package iuh.se.nhom19.gui.nhasi.donthuoc;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.khambenh.DonThuocBUS;
import iuh.se.nhom19.bus.danhmuc.ThuocBUS;
import iuh.se.nhom19.entity.danhmuc.Thuoc;
import iuh.se.nhom19.entity.khambenh.ChiTietDonThuoc;
import iuh.se.nhom19.entity.khambenh.DonThuoc;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.support.help.TroGiupGUI;

final class KeDonThuocDialog extends JDialog {
    private final ThuocBUS danhMuc;
    private final DonThuocBUS donBUS;
    private final PhieuKham phieu;
    private final int lanSua;
    private final JPanel root=PhongCachLamSang.the(12);
    private final JLabel bao=PhongCachLamSang.vanBan(" ",12,false);
    private final JTextField ten=new JTextField(), hamLuong=new JTextField(), donVi=new JTextField();
    private final JTextField sl=new JTextField(), soNgay=new JTextField();
    private final JTextArea huongDan=oNhieuDong(2), loiDan=oNhieuDong(2);
    private final DefaultListModel<Thuoc> ketQua=new DefaultListModel<>();
    private final JList<Thuoc> goiY=new JList<>(ketQua);
    private final JScrollPane vungGoiY=new JScrollPane(goiY);
    private final Timer dem;
    private final JButton them=PhongCachLichHen.nutGon("+ Thêm vào đơn",false);
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"STT","Thuốc","Hàm lượng","Số lượng","Chỉ định"},0) {
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable bang=new JTable(model);
    private final List<ChiTietDonThuoc> cacDong=new ArrayList<>();
    private Thuoc thuoc;
    private ChiTietDonThuoc dongCu;
    private int dongSua=-1, yeuCau;
    private boolean dienTen;
    private final List<ChiTietDonThuoc> dongDaLuu;
    private final String loiDanDaLuu;

    KeDonThuocDialog(Component cha,ThuocBUS danhMuc,DonThuocBUS donBUS,PhieuKham phieu,DonThuoc cu,
                     int lanSua,String diUng,Consumer<DonThuoc> sauLuu,Consumer<DonThuoc> in) {
        super(SwingUtilities.getWindowAncestor(cha),"Kê đơn thuốc",Dialog.ModalityType.APPLICATION_MODAL);
        TroGiupGUI.ganF1(this,"prescription");
        this.danhMuc=danhMuc;this.donBUS=donBUS;this.phieu=phieu;this.lanSua=lanSua;
        dongDaLuu=cu==null?List.of():cu.cacThuoc();
        loiDanDaLuu=cu==null?"":Objects.toString(cu.loiDan(),"");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter(){@Override public void windowClosing(WindowEvent e){dong();}});
        var dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,GiaoDienChung.chu("Kê đơn thuốc",21,true));
        GiaoDienChung.them(dau,PhongCachLamSang.vanBan(phieu.getBenhNhan().getHoTen()+" · "+phieu.getMaPhieuKham(),13,false));
        boolean coDiUng=diUng!=null&&!diUng.isBlank();
        var canhBao=PhongCachLamSang.vanBan("Dị ứng thuốc · "+(coDiUng?diUng:"Chưa ghi nhận"),12,true);
        canhBao.setOpaque(true);canhBao.setForeground(PhongCachLamSang.CHO);canhBao.setBackground(PhongCachLamSang.CHO_NHAT);
        canhBao.setBorder(BorderFactory.createEmptyBorder(6,8,6,8));
        PhongCachLamSang.themSat(dau,canhBao);
        root.add(dau,BorderLayout.NORTH);

        var form=GiaoDienChung.doc();
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Tên thuốc *",ten));
        vungGoiY.setVisible(false);vungGoiY.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        vungGoiY.setMaximumSize(new Dimension(Integer.MAX_VALUE,118));
        PhongCachLamSang.themSat(form,vungGoiY);
        hamLuong.setEditable(false);donVi.setEditable(false);
        GiaoDienChung.them(form,PhongCachLamSang.cot(new Component[]{PhongCachLichHen.oNhap("Hàm lượng",hamLuong),
                PhongCachLichHen.oNhap("Đơn vị",donVi),PhongCachLichHen.oNhap("Số ngày sử dụng",soNgay),
                PhongCachLichHen.oNhap("Tổng số lượng *",sl)},new double[]{.29,.23,.24,.24},8,true));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Liều dùng và cách sử dụng *",new JScrollPane(huongDan)));
        var themDong=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));themDong.setOpaque(false);themDong.add(them);
        PhongCachLamSang.themSat(form,themDong);
        var sua=PhongCachLichHen.nutGon("Sửa dòng",false);var bo=PhongCachLichHen.nutGon("Bỏ dòng",false);
        GiaoDienChung.nutNguyHiem(bo);
        GiaoDienChung.them(form,GiaoDienChung.hangHaiDau(GiaoDienChung.chu("Danh sách thuốc",15,true),GiaoDienChung.hang(sua,bo)));
        PhongCachLichHen.bang(bang,false);bang.setRowHeight(30);bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var scroll=new JScrollPane(bang);scroll.setPreferredSize(new Dimension(0,115));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE,115));PhongCachLamSang.themSat(form,scroll);
        bang.getColumnModel().getColumn(0).setMaxWidth(50);
        bang.getColumnModel().getColumn(4).setPreferredWidth(240);
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Lời dặn của nha sĩ",new JScrollPane(loiDan)));
        root.add(PhongCachLichHen.cuonDoc(form));
        var huy=PhongCachLichHen.nutGon("Hủy",false);
        var luu=PhongCachLichHen.nutGon("Lưu đơn thuốc",true);
        var luuIn=PhongCachLichHen.nutGon("Lưu và in",false);
        var chan=GiaoDienChung.doc();
        PhongCachLamSang.themSat(chan,bao);
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));nut.setOpaque(false);
        nut.add(huy);nut.add(luuIn);nut.add(luu);PhongCachLamSang.themSat(chan,nut);
        root.add(chan,BorderLayout.SOUTH);

        if(cu!=null){cacDong.addAll(cu.cacThuoc());loiDan.setText(cu.loiDan());}
        capNhatBang();
        sua.setEnabled(false);bo.setEnabled(false);
        bang.getSelectionModel().addListSelectionListener(e->{
            sua.setEnabled(bang.getSelectedRow()>=0);bo.setEnabled(sua.isEnabled());
        });
        them.addActionListener(e->themDong());
        sua.addActionListener(e->suaDong(bang.getSelectedRow()));
        bo.addActionListener(e->{
            int i=bang.getSelectedRow();
            if(i>=0){cacDong.remove(i);datLaiDong();capNhatBang();}
        });
        huy.addActionListener(e->dong());
        luu.addActionListener(e->luu(sauLuu,null));
        luuIn.addActionListener(e->luu(sauLuu,in));

        dem=new Timer(250,e->timThuoc());dem.setRepeats(false);
        goiY.setFocusable(false);goiY.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        goiY.setSelectionBackground(PhongCachLamSang.XANH_NHAT);goiY.setSelectionForeground(PhongCachLamSang.CHU);
        goiY.setCellRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                var o=(JLabel)super.getListCellRendererComponent(l,v,i,s,f);var t=(Thuoc)v;
                o.setText(t.ten()+" · "+t.hamLuong()+" · "+t.donVi());
                o.setBorder(BorderFactory.createEmptyBorder(5,8,5,8));return o;
            }
        });
        goiY.addMouseListener(new MouseAdapter(){@Override public void mouseClicked(MouseEvent e){chonThuoc();}});
        ten.addFocusListener(new FocusAdapter(){
            @Override public void focusGained(FocusEvent e){
                if(thuoc==null&&dongCu==null&&!ten.getText().isBlank())dem.restart();
            }
            @Override public void focusLost(FocusEvent e){dem.stop();yeuCau++;anGoiY();}
        });
        ten.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){thayTuKhoa();}
            public void removeUpdate(DocumentEvent e){thayTuKhoa();}
            public void changedUpdate(DocumentEvent e){thayTuKhoa();}
        });
        phim(KeyEvent.VK_UP,"thuocTruoc",()->diGoiY(-1));
        phim(KeyEvent.VK_DOWN,"thuocSau",()->diGoiY(1));
        phim(KeyEvent.VK_ENTER,"chonThuoc",this::chonThuoc);
        phim(KeyEvent.VK_ESCAPE,"anThuoc",()->{dem.stop();yeuCau++;anGoiY();});
        setContentPane(root);
        Rectangle man=cha.getGraphicsConfiguration()==null?GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds():
                cha.getGraphicsConfiguration().getBounds();
        setSize(Math.min(785,man.width-30),Math.min(665,man.height-70));
        setLocationRelativeTo(cha);
    }

    private static JTextArea oNhieuDong(int rows) {
        var o=new JTextArea(rows,10);o.setLineWrap(true);o.setWrapStyleWord(true);return o;
    }
    private void phim(int ma,String tenLenh,Runnable lam) {
        ten.getInputMap().put(KeyStroke.getKeyStroke(ma,0),tenLenh);
        ten.getActionMap().put(tenLenh,new AbstractAction(){
            @Override public void actionPerformed(ActionEvent e){lam.run();}
        });
    }
    private void thayTuKhoa() {
        if(dienTen)return;
        yeuCau++;dem.stop();anGoiY();thuoc=null;dongCu=null;
        hamLuong.setText("");donVi.setText("");bao.setText(" ");
        if(!ten.getText().isBlank())dem.restart();
    }
    private void timThuoc() {
        String tu=ten.getText().strip();int truoc=yeuCau;
        new SwingWorker<List<Thuoc>,Void>(){
            @Override protected List<Thuoc> doInBackground() throws Exception{return danhMuc.goiY(tu);}
            @Override protected void done(){
                if(!isShowing()||truoc!=yeuCau||!ten.isFocusOwner())return;
                try {
                    var ds=get();ketQua.clear();ds.forEach(ketQua::addElement);
                    if(ds.isEmpty()) {
                        bao.setForeground(PhongCachLamSang.CHO);
                        bao.setText("Không tìm thấy thuốc phù hợp. Liên hệ nhân viên quản lý để bổ sung.");
                    } else {
                        goiY.setSelectedIndex(0);
                        vungGoiY.setPreferredSize(new Dimension(0,Math.min(118,ds.size()*31+4)));
                        vungGoiY.setVisible(true);root.revalidate();
                    }
                } catch(Exception e){loi("Không tải được danh mục thuốc. Kiểm tra kết nối và script 24.");}
            }
        }.execute();
    }
    private void diGoiY(int i) {
        if(!vungGoiY.isVisible()||ketQua.isEmpty())return;
        int row=Math.max(0,Math.min(ketQua.size()-1,goiY.getSelectedIndex()+i));
        goiY.setSelectedIndex(row);goiY.ensureIndexIsVisible(row);
    }
    private void anGoiY(){vungGoiY.setVisible(false);ketQua.clear();root.revalidate();}
    private void chonThuoc(){
        if(!vungGoiY.isVisible()||goiY.getSelectedValue()==null)return;
        thuoc=goiY.getSelectedValue();dongCu=null;
        dienThongTin(thuoc.ten(),thuoc.hamLuong(),thuoc.donVi().toString());
        dem.stop();yeuCau++;anGoiY();sl.requestFocusInWindow();
    }
    private void dienThongTin(String t,String ham,String dv){
        dienTen=true;ten.setText(t);dienTen=false;hamLuong.setText(ham);donVi.setText(dv);
    }
    private void suaDong(int i) {
        if(i<0)return;
        dongSua=i;dongCu=cacDong.get(i);thuoc=null;
        dienThongTin(dongCu.ten(),dongCu.hamLuong(),dongCu.donVi());
        sl.setText(Integer.toString(dongCu.soLuong()));soNgay.setText(Objects.toString(dongCu.soNgay(),""));
        huongDan.setText(dongCu.huongDan());them.setText("Cập nhật dòng");sl.requestFocusInWindow();
    }
    private void themDong(){
        try {
            if(thuoc==null&&dongCu==null)throw new IllegalArgumentException("Chọn thuốc từ danh sách gợi ý.");
            Integer ngay=soNgay.getText().isBlank()?null:Integer.valueOf(soNgay.getText().strip());
            Integer id=thuoc==null?dongCu.maThuoc():Integer.valueOf(thuoc.maThuoc());
            var moi=DonThuocBUS.kiemTraDong(new ChiTietDonThuoc(id,thuoc==null?dongCu.ten():thuoc.ten(),
                    thuoc==null?dongCu.hamLuong():thuoc.hamLuong(),thuoc==null?dongCu.donVi():thuoc.donVi().toString(),
                    Integer.parseInt(sl.getText().strip()),ngay,huongDan.getText()));
            for(int i=0;i<cacDong.size();i++)
                if(i!=dongSua&&Objects.equals(cacDong.get(i).maThuoc(),moi.maThuoc())&&moi.maThuoc()!=null){
                    if(JOptionPane.showConfirmDialog(this,"Thuốc đã có trong đơn. Giữ thành dòng riêng?",
                            "Kiểm tra thuốc trùng",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
                    break;
                }
            if(dongSua<0)cacDong.add(moi);else cacDong.set(dongSua,moi);
            datLaiDong();capNhatBang();bao.setText(" ");
        }catch(NumberFormatException e){loi("Số lượng và số ngày phải là số nguyên hợp lệ.");}
        catch(IllegalArgumentException e){loi(e.getMessage());}
    }
    private void datLaiDong(){
        thuoc=null;dongCu=null;dongSua=-1;dienThongTin("","","");soNgay.setText("");sl.setText("");huongDan.setText("");
        them.setText("+ Thêm vào đơn");anGoiY();
    }
    private void capNhatBang(){
        model.setRowCount(0);
        for(int i=0;i<cacDong.size();i++){
            var t=cacDong.get(i);model.addRow(new Object[]{i+1,t.ten(),t.hamLuong(),t.soLuong()+" "+t.donVi(),t.huongDan()});
        }
    }
    private void luu(Consumer<DonThuoc> sauLuu,Consumer<DonThuoc> in){
        if(dongSua>=0||!ten.getText().isBlank()||!sl.getText().isBlank()||!soNgay.getText().isBlank()||!huongDan.getText().isBlank()){
            loi("Hoàn tất dòng thuốc đang nhập trước khi lưu đơn.");return;
        }
        var ds=List.copyOf(cacDong);String loiDanDaNhap=loiDan.getText();
        TacVuGUI.chay(root,bao,()->donBUS.luu(phieu.getMaPhieuKham(),phieu.getBenhNhan().getMaBN(),lanSua,loiDanDaNhap,ds),d->{
            dispose();sauLuu.accept(d);if(in!=null)in.accept(d);
        });
    }
    private void loi(String chu){bao.setForeground(PhongCachLamSang.DO);bao.setText(chu);}
    private void dong(){
        if(Boolean.TRUE.equals(root.getClientProperty("dangGhi")))return;
        boolean thayDoi=!dongDaLuu.equals(cacDong)||!loiDanDaLuu.equals(loiDan.getText())
                ||!ten.getText().isBlank()||!sl.getText().isBlank()||!soNgay.getText().isBlank()||!huongDan.getText().isBlank();
        if(thayDoi&&JOptionPane.showConfirmDialog(this,"Đóng và bỏ những thay đổi chưa lưu?",
                "Kê đơn thuốc",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        dispose();
    }
}
