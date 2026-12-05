package iuh.se.nhom19.gui.nhasi.khambenh;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.bus.hosobenhan.SoDoRangBUS;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.gui.common.components.BoChonPhamViRang;
import iuh.se.nhom19.gui.common.components.NutRang;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

final class GhiNhanRangPanel extends JPanel {
    private final Map<Integer,TinhTrangRang> hienTai=new TreeMap<>(),lichSu=new HashMap<>();
    private final Map<Integer,NutRang> nut=new LinkedHashMap<>();
    private final DefaultListModel<Integer> model=new DefaultListModel<>();
    private final JList<Integer> ds=new JList<>(model);
    private final JComboBox<String> tinhTrang=new JComboBox<>(TinhTrangRang.TINH_TRANG);
    private final JTextField ghiChu=new JTextField();
    private final JLabel chon=GiaoDienChung.chu("Chọn một răng trên sơ đồ",15,true), truoc=new JLabel();
    final JLabel bao=new JLabel(" ");
    final JButton luu=PhongCachLichHen.nut("Lưu ghi nhận",true),huy=PhongCachLichHen.nut("Hủy",false);
    private final JButton capNhat=PhongCachLichHen.nut("Cập nhật ghi nhận",false), bo=PhongCachLichHen.nut("Bỏ ghi nhận",false);
    private final JLabel dem=new JLabel();
    private int fdi;
    private boolean dangDien;

    GhiNhanRangPanel(List<TinhTrangRang> goc,List<TinhTrangRang> cu){
        super(new BorderLayout(0,10));
        goc.forEach(r->hienTai.put(r.soRangFDI(),r));cu.forEach(r->lichSu.put(r.soRangFDI(),r));
        var trang=GiaoDienChung.doc();
        var soDo=PhongCachLichHen.card();var cung=GiaoDienChung.doc();
        var huong=new JPanel(new BorderLayout());
        huong.add(new JLabel("Phải bệnh nhân"),BorderLayout.WEST);huong.add(new JLabel("Trái bệnh nhân"),BorderLayout.EAST);
        soDo.add(huong,BorderLayout.NORTH);
        int[] rangTren=BoChonPhamViRang.rangHamTren();
        for(int[] hang:List.of(rangTren,BoChonPhamViRang.rangHamDuoi())){
            cung.add(new JLabel(hang==rangTren?"Hàm trên":"Hàm dưới"));
            var luoi=new JPanel(new GridLayout(1,17,3,0));
            for(int n:hang){
                if(n==21||n==31)luoi.add(new JSeparator(SwingConstants.VERTICAL));
                var b=new NutRang(n);nut.put(n,b);luoi.add(b);b.addActionListener(e->chon(n));
            }
            cung.add(luoi);
        }
        soDo.add(cung);soDo.add(new JLabel("Xám · Chưa ghi nhận       Vàng · Đã ghi nhận       Xanh · Đang chọn"),BorderLayout.SOUTH);
        GiaoDienChung.them(trang,soDo);
        var form=GiaoDienChung.doc();form.add(chon);form.add(truoc);
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Tình trạng răng",tinhTrang));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Ghi chú",ghiChu));form.add(capNhat);
        var trai=PhongCachLichHen.card();trai.add(form,BorderLayout.NORTH);
        var phai=PhongCachLichHen.card();phai.add(GiaoDienChung.chu("Ghi nhận trong lượt này",16,true),BorderLayout.NORTH);
        ds.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ds.setCellRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                var r=hienTai.get(v);String ten=r==null?"":"Răng "+v+" · "+r.tinhTrang()
                        +(r.ghiChu()==null||r.ghiChu().isBlank()?"":" · "+r.ghiChu());
                return super.getListCellRendererComponent(l,ten,i,s,f);
            }
        });
        phai.add(ds);phai.add(bo,BorderLayout.SOUTH);
        ds.addListSelectionListener(e->{if(!dangDien&&!e.getValueIsAdjusting()&&ds.getSelectedValue()!=null)chon(ds.getSelectedValue());});
        var cot=new JPanel(new GridLayout(1,2,12,0));cot.setAlignmentX(Component.LEFT_ALIGNMENT);cot.add(trai);cot.add(phai);trang.add(cot);
        var tren=new JPanel(new BorderLayout());tren.add(trang,BorderLayout.NORTH);
        var cuon=new JScrollPane(tren);cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);cuon.setBorder(null);add(cuon);
        JPanel chan=new JPanel(new BorderLayout());chan.add(bao,BorderLayout.NORTH);chan.add(dem,BorderLayout.WEST);
        chan.add(GiaoDienChung.hang(huy,luu),BorderLayout.EAST);add(chan,BorderLayout.SOUTH);
        bao.setForeground(GiaoDienChung.DO);
        capNhat.addActionListener(e->{try{
            if(tinhTrang.getSelectedItem()==null)throw new IllegalArgumentException("Chọn tình trạng răng.");
            var r=hienTai.get(fdi);
            var moi=new TinhTrangRang(fdi,r==null?null:r.matRang(),tinhTrang.getSelectedItem().toString(),
                    r==null?"Ghi nhận":r.giaiDoan(),ghiChu.getText().strip());
            SoDoRangBUS.kiemTra(List.of(moi));hienTai.put(fdi,moi);dien();
        }catch(IllegalArgumentException ex){bao.setText(ex.getMessage());}});
        bo.addActionListener(e->{hienTai.remove(fdi);dien();});dien();
    }
    private boolean chuaCapNhat(){
        if(fdi==0)return false;
        var r=hienTai.get(fdi);
        return !Objects.equals(tinhTrang.getSelectedItem(),r==null?null:r.tinhTrang())
                ||!ghiChu.getText().strip().equals(r==null?"":Objects.toString(r.ghiChu(),"").strip());
    }
    private void chon(int n){
        if(n!=fdi&&chuaCapNhat()){
            bao.setText("Bấm Cập nhật ghi nhận trước khi chuyển răng.");
            dangDien=true;ds.setSelectedValue(fdi,true);dangDien=false;
            nut.forEach((id,b)->b.setSelected(id==fdi));return;
        }
        if(n==fdi){nut.get(n).setSelected(true);return;}
        fdi=n;dien();
    }
    private void dien(){
        dangDien=true;
        model.clear();hienTai.keySet().forEach(model::addElement);ds.setSelectedValue(fdi,true);
        nut.forEach((n,b)->{
            b.setSelected(n==fdi);BoChonPhamViRang.toMau(b,hienTai.containsKey(n)||lichSu.containsKey(n));
            b.setToolTipText("Răng "+n+(hienTai.containsKey(n)?" · Lượt này: "+hienTai.get(n).tinhTrang():"")
                    +(lichSu.containsKey(n)?" · Trước đây: "+lichSu.get(n).tinhTrang():""));
        });
        var r=hienTai.get(fdi);
        if(fdi!=0)chon.setText("Răng "+fdi+" · "+NhomRang.theoFDI(fdi));
        truoc.setText(lichSu.containsKey(fdi)?"Lần trước: "+lichSu.get(fdi).tinhTrang():" ");
        tinhTrang.setSelectedItem(r==null?null:r.tinhTrang());ghiChu.setText(r==null?"":r.ghiChu());
        tinhTrang.setEnabled(fdi!=0);ghiChu.setEnabled(fdi!=0);capNhat.setEnabled(fdi!=0);bo.setEnabled(r!=null);
        dem.setText(hienTai.size()+" răng đã ghi nhận trong lượt này");bao.setText(" ");dangDien=false;
    }
    List<TinhTrangRang> duLieu(){
        if(chuaCapNhat())throw new IllegalArgumentException("Bấm Cập nhật ghi nhận để thêm thay đổi vào bản nháp.");
        return List.copyOf(hienTai.values());
    }
}
