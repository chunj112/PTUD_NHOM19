package iuh.se.nhom19.gui.nhasi.hosobenhan;

import java.awt.*;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.text.View;
import javax.swing.plaf.basic.BasicHTML;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS.TienSuYKhoa;
import iuh.se.nhom19.entity.hosobenhan.HoSoBenhAn;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.enums.GoiYBenhNen;
import iuh.se.nhom19.entity.enums.GoiYDiUng;
import iuh.se.nhom19.entity.enums.GoiYTienSuNhaKhoa;
import iuh.se.nhom19.entity.enums.GoiYTinhTrangDacBiet;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

/** Xem và chỉnh sửa tiền sử ngay trong tab hồ sơ bệnh án. */
final class TienSuYKhoaPanel extends JPanel {
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private record Truong(String ten,Enum<?>[] goiY) {}
    private static final List<Truong> TRUONG=List.of(
            new Truong("Dị ứng thuốc / vật liệu",GoiYDiUng.values()),
            new Truong("Bệnh nền / Tiền sử bệnh",GoiYBenhNen.values()),
            new Truong("Thuốc đang sử dụng",new Enum<?>[0]),
            new Truong("Tình trạng đặc biệt",GoiYTinhTrangDacBiet.values()),
            new Truong("Tiền sử nha khoa và thói quen",GoiYTienSuNhaKhoa.values()),
            new Truong("Lưu ý y khoa",new Enum<?>[0]));

    private final String maPhieu;
    private final KhamBenhBUS bus;
    private final Consumer<HoSoBenhAn> khiLuu;
    private final JPanel noi=new JPanel(new GridBagLayout()), chan=new JPanel(new BorderLayout(0,6));
    private final JScrollPane cuonTienSu=PhongCachLichHen.cuonDoc(noi);
    private final JLabel capNhat=GiaoDienChung.chu("",12,false);
    private final JLabel thongBao=GiaoDienChung.chu(" ",12,false);
    private final JButton sua=PhongCachLichHen.nutGon("Chỉnh sửa",false),
            luu=PhongCachLichHen.nutGon("Lưu thông tin",true), huy=PhongCachLichHen.nutGon("Hủy",false);
    private final JTextArea[] oNhap=new JTextArea[TRUONG.size()];
    private HoSoBenhAn hoSo;
    private boolean dangSua,choSua;

    TienSuYKhoaPanel(String maPhieu,KhamBenhBUS bus,Consumer<HoSoBenhAn> khiLuu){
        this.maPhieu=maPhieu;this.bus=bus;this.khiLuu=khiLuu;
        setLayout(new BorderLayout(0,8));setOpaque(false);noi.setOpaque(false);
        var card=PhongCachLamSang.the(12);
        var dau=GiaoDienChung.hangHaiDau(GiaoDienChung.chu("Tiền sử y khoa & Cảnh báo",15,true),sua);
        var header=new JPanel(new BorderLayout(0,6));header.setOpaque(false);
        header.add(dau,BorderLayout.NORTH);header.add(capNhat,BorderLayout.SOUTH);
        card.add(header,BorderLayout.NORTH);
        card.add(cuonTienSu);
        chan.setOpaque(false);chan.add(thongBao,BorderLayout.CENTER);
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));nut.setOpaque(false);nut.add(huy);nut.add(luu);
        chan.add(nut,BorderLayout.SOUTH);
        card.add(chan,BorderLayout.SOUTH);add(card);
        thongBao.setVisible(false);
        thongBao.addPropertyChangeListener("text",e->thongBao.setVisible(!thongBao.getText().isBlank()));
        sua.addActionListener(e->{dangSua=true;thongBao.setText(" ");hien();});
        huy.addActionListener(e->boBanNhap());
        luu.addActionListener(e->luuThongTin());
        hien();
    }

    void nap(HoSoBenhAn hoSo,boolean choSua){
        this.choSua=choSua;
        if(!dangSua){this.hoSo=hoSo;hien();}
        luu.setEnabled(choSua);
    }

    boolean dangGhi(){return Boolean.TRUE.equals(getClientProperty("dangGhi"));}

    boolean coBanNhap(){
        if(!dangSua)return false;
        var goc=giaTri(TienSuYKhoa.tuHoSo(hoSo));
        for(int i=0;i<oNhap.length;i++)
            if(!Objects.toString(goc[i],"").equals(oNhap[i].getText()))return true;
        return false;
    }

    void boBanNhap(){
        dangSua=false;thongBao.setText(" ");hien();
    }

    private void hien(){
        noi.removeAll();
        sua.setVisible(!dangSua&&choSua&&hoSo!=null);
        huy.setVisible(dangSua);luu.setVisible(dangSua);luu.setEnabled(choSua);
        capNhat.setVisible(hoSo!=null&&hoSo.getNgayCapNhatGanNhat()!=null);
        if(capNhat.isVisible())capNhat.setText("Cập nhật · "+NGAY.format(hoSo.getNgayCapNhatGanNhat()));
        if(hoSo==null){
            themMuc(nhanDai("Chưa có thông tin hồ sơ bệnh án.",false));
        }else{
            String[] duLieu=giaTri(TienSuYKhoa.tuHoSo(hoSo));
            for(int i=0;i<TRUONG.size();i++){
                var t=TRUONG.get(i);
                if(!dangSua&&i==TRUONG.size()-1&&(duLieu[i]==null||duLieu[i].isBlank()))continue;
                var muc=new JPanel(new BorderLayout(0,6));muc.setOpaque(false);
                muc.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,GiaoDienChung.VIEN),
                        BorderFactory.createEmptyBorder(dangSua?8:5,0,dangSua?8:5,0)));
                var nhan=GiaoDienChung.chu(t.ten(),13,true);
                muc.add(nhan,BorderLayout.NORTH);
                if(dangSua){
                    var o=oToanRong(Objects.toString(duLieu[i],""));
                    o.getAccessibleContext().setAccessibleName(t.ten());
                    nhan.setLabelFor(o);oNhap[i]=o;
                    muc.add(o);
                    if(t.goiY().length!=0){
                        var nhanh=new JPanel(new BorderLayout());nhanh.setOpaque(false);
                        nhanh.add(GiaoDienChung.chu("Chọn nhanh",12,false),BorderLayout.NORTH);
                        nhanh.add(chonNhanh(o,t.goiY()));
                        muc.add(nhanh,BorderLayout.SOUTH);
                    }
                }else{
                    boolean trong=duLieu[i]==null||duLieu[i].isBlank();
                    var giaTri=PhongCachLamSang.vanBan(trong?"Chưa ghi nhận":duLieu[i],13,i==0&&!trong);
                    if(trong)giaTri.setForeground(PhongCachLamSang.PHU);
                    muc.add(giaTri);
                }
                themMuc(muc);
            }
        }
        revalidate();repaint();
        SwingUtilities.invokeLater(()->cuonTienSu.getVerticalScrollBar().setValue(0));
    }

    private void themMuc(Component muc){
        var dong=new GridBagConstraints();
        dong.gridx=0;dong.gridy=GridBagConstraints.RELATIVE;
        dong.weightx=1;dong.fill=GridBagConstraints.HORIZONTAL;
        dong.anchor=GridBagConstraints.NORTHWEST;dong.insets=new Insets(0,0,6,0);
        noi.add(muc,dong);
    }

    private static JTextArea oToanRong(String giaTri){
        var o=new JTextArea(giaTri){
            @Override public Dimension getMinimumSize(){return new Dimension(0,72);}
            @Override public Dimension getPreferredSize(){
                var vien=getInsets();
                int rong=getWidth()-vien.left-vien.right;
                if(rong<=0&&SwingUtilities.getAncestorOfClass(JViewport.class,this) instanceof JViewport vp)
                    rong=vp.getExtentSize().width-vien.left-vien.right;
                var view=getUI().getRootView(this);
                if(rong>0)view.setSize(rong,Integer.MAX_VALUE);
                int cao=(int)Math.ceil(view.getPreferredSpan(View.Y_AXIS))+vien.top+vien.bottom+2;
                return new Dimension(0,Math.max(72,cao));
            }
        };
        o.setFont(GiaoDienChung.chu(" ",13,false).getFont());
        o.setLineWrap(true);o.setWrapStyleWord(true);o.setBackground(Color.WHITE);
        Runnable vien=()->o.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(o.isFocusOwner()?PhongCachLamSang.XANH:PhongCachLamSang.VIEN),
                BorderFactory.createEmptyBorder(8,9,8,9)));
        vien.run();
        o.addFocusListener(new java.awt.event.FocusAdapter(){
            @Override public void focusGained(java.awt.event.FocusEvent e){vien.run();}
            @Override public void focusLost(java.awt.event.FocusEvent e){vien.run();}
        });
        o.addComponentListener(new java.awt.event.ComponentAdapter(){
            private int rong;
            @Override public void componentResized(java.awt.event.ComponentEvent e){
                if(rong!=o.getWidth()){rong=o.getWidth();o.revalidate();}
            }
        });
        return o;
    }

    private void luuThongTin(){
        if(!dangSua||!choSua)return;
        var s=Arrays.stream(oNhap).map(JTextArea::getText).map(t->t.isBlank()?null:t.strip()).toArray(String[]::new);
        var nhap=new TienSuYKhoa(s[1],s[0],s[5],s[2],s[3],s[4]);
        var truoc=hoSo;
        TacVuGUI.chay(this,thongBao,()->bus.luuTienSu(maPhieu,truoc,nhap),moi->{
            hoSo=moi;dangSua=false;khiLuu.accept(moi);hien();
            thongBao.setForeground(GiaoDienChung.XANH);thongBao.setText("Đã lưu thông tin.");
        });
    }

    private static String[] giaTri(TienSuYKhoa hs){
        return new String[]{hs.diUng(),hs.tienSu(),hs.thuoc(),hs.dacBiet(),hs.nhaKhoa(),hs.canhBao()};
    }

    private static JPanel chonNhanh(JTextArea o,Enum<?>[] goiY){
        var wrap=new FlowLayout(FlowLayout.LEFT,6,4){
            @Override public Dimension preferredLayoutSize(Container c){
                int rong=c.getWidth();
                if(SwingUtilities.getAncestorOfClass(JViewport.class,c) instanceof JViewport vp
                        &&vp.getExtentSize().width>0)
                    rong=vp.getExtentSize().width;
                rong=Math.max(160,rong)-2*getHgap();
                int cao=0,hang=0,x=0;
                for(var b:c.getComponents())if(b.isVisible()){
                    var d=b.getPreferredSize();
                    if(x+d.width+getHgap()>rong&&x>0){cao+=hang+getVgap();x=0;hang=0;}
                    x+=d.width+getHgap();hang=Math.max(hang,d.height);
                }
                return new Dimension(0,cao+hang+getVgap()*2);
            }
            @Override public Dimension minimumLayoutSize(Container c){return preferredLayoutSize(c);}
        };
        var p=new JPanel(wrap);p.setOpaque(false);
        var ds=Arrays.stream(goiY).map(v->{
            var b=nutNho("+ "+v);
            b.addActionListener(e->themGoiY(o,v.toString()));
            return b;
        }).toList();
        ds.forEach(p::add);
        Runnable capNhat=()->{
            for(int i=0;i<goiY.length;i++){
                String ten=goiY[i].toString();
                JButton nut=ds.get(i);
                boolean chon=coMuc(o.getText(),ten);
                nut.setText((chon?"✓ ":"+ ")+ten);
                nut.setBackground(chon?PhongCachLamSang.XANH_NHAT:Color.WHITE);
                nut.setForeground(chon?PhongCachLamSang.XANH:PhongCachLamSang.CHU);
                nut.putClientProperty("FlatLaf.style",chon?
                        "arc:7;background:#EAF5F6;foreground:#087E91;borderColor:#087E91;hoverBackground:#DDEFF1":
                        "arc:7;background:#FFFFFF;foreground:#172B3A;borderColor:#DCE4EC;hoverBackground:#F8FAFC");
            }
        };
        o.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){capNhat.run();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){capNhat.run();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){capNhat.run();}
        });
        capNhat.run();
        if(ds.size()>3){
            var them=nutNho("Xem thêm");p.add(them);
            ds.subList(3,ds.size()).forEach(b->b.setVisible(false));
            them.addActionListener(e->{
                boolean mo=!ds.get(3).isVisible();
                ds.subList(3,ds.size()).forEach(b->b.setVisible(mo));
                them.setText(mo?"Thu gọn":"Xem thêm");p.revalidate();p.repaint();
            });
        }
        p.addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override public void componentResized(java.awt.event.ComponentEvent e){p.revalidate();}
        });
        return p;
    }

    private static JButton nutNho(String ten){
        var b=new JButton(ten);
        b.setFont(GiaoDienChung.chu(" ",11,false).getFont());
        b.setMargin(new Insets(2,5,2,5));
        b.setBackground(Color.WHITE);b.setForeground(PhongCachLamSang.CHU);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("FlatLaf.style","arc:7;borderColor:#DCE4EC");
        b.setPreferredSize(new Dimension(b.getPreferredSize().width+9,29));return b;
    }

    static boolean themGoiY(JTextArea o,String goiY){
        String cu=o.getText();
        if(coMuc(cu,goiY))return false;
        String ketNoi=cu.isBlank()||cu.endsWith("\n")?"":cu.stripTrailing().matches(".*[,;]$")?" ":", ";
        o.append(ketNoi+goiY);
        return true;
    }

    private static boolean coMuc(String noiDung,String goiY){
        String chon=chuanHoa(goiY);
        return Arrays.stream(noiDung.split("[,;\\n](?![^()]*\\))"))
                .map(TienSuYKhoaPanel::chuanHoa).anyMatch(chon::equals);
    }

    private static String chuanHoa(String text){
        return Normalizer.normalize(text,Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT).replace('đ','d').strip().replaceAll("\\s+"," ")
                .replaceFirst("\\s*\\([^)]*\\)$","").replaceFirst("^(thuoc te|khang sinh) ","");
    }

    static JLabel nhanDai(String text,boolean chinh){
        String anToan=text.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\n","<br>");
        var l=new JLabel("<html>"+anToan+"</html>"){
            @Override public Dimension getPreferredSize(){
                Dimension d=super.getPreferredSize();
                if(getClientProperty(BasicHTML.propertyKey) instanceof View view){
                    int rong=getParent()==null?0:getParent().getWidth();
                    if(rong<=0&&SwingUtilities.getAncestorOfClass(JViewport.class,this) instanceof JViewport vp)
                        rong=vp.getExtentSize().width-8;
                    if(rong>0&&d.width>rong){
                        view.setSize(rong,0);
                        return new Dimension(rong,(int)Math.ceil(view.getPreferredSpan(View.Y_AXIS))+2);
                    }
                }
                return d;
            }
        };
        l.setFont(GiaoDienChung.chu(" ",chinh?13:12,false).getFont());
        l.setForeground(chinh?GiaoDienChung.CHU:GiaoDienChung.PHU);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

}
