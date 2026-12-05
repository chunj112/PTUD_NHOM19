package iuh.se.nhom19.gui.nhasi.xquang;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import iuh.se.nhom19.bus.hosobenhan.AnhXQuangBUS;
import iuh.se.nhom19.entity.hosobenhan.AnhXQuang;
import iuh.se.nhom19.utils.image.DocAnhXQuang;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.BoChonPhamViRang;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.support.help.TroGiupGUI;

public final class XQuangPanel extends JPanel {
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final AnhXQuangBUS bus;
    private final String phieu;
    private final boolean lichSu;
    private final boolean choSua;
    private final Consumer<List<AnhXQuang>> sauTai;
    private final JPanel cacNhom=GiaoDienChung.doc();
    private final JScrollPane cuon=PhongCachLichHen.cuonDoc(cacNhom);
    private final JLabel bao=PhongCachLamSang.vanBan(" ",12,false);
    private final Map<JLabel,Integer> doiTai=new LinkedHashMap<>();
    private List<AnhXQuang> ds=List.of();
    private String locPhieu;
    private Integer locRang;
    private final JButton boLoc=PhongCachLichHen.nutGon("Tất cả ảnh",false);
    private boolean taiAnhNho;

    public XQuangPanel(AnhXQuangBUS bus,String phieu,boolean lichSu,boolean choSua,Consumer<List<AnhXQuang>> sauTai){
        this.bus=bus;this.phieu=phieu;this.lichSu=lichSu;this.choSua=choSua;this.sauTai=sauTai;
        setLayout(new BorderLayout(0,8));setOpaque(false);
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,5,0));nut.setOpaque(false);
        var tai=PhongCachLichHen.nutGon("Tải lại",false);tai.addActionListener(e->tai());
        if(choSua){
            var them=PhongCachLichHen.nutGon("+ Thêm ảnh",true);
            them.addActionListener(e->moForm(null));nut.add(them);
        }
        boLoc.addActionListener(e->loc(null,null));boLoc.setVisible(false);
        nut.add(boLoc);nut.add(tai);
        add(GiaoDienChung.hangHaiDau(GiaoDienChung.chu(lichSu?"Lịch sử X-quang":"Ảnh X-quang của lượt khám",15,true),nut),
                BorderLayout.NORTH);
        add(cuon);add(bao,BorderLayout.SOUTH);
        cuon.getViewport().addChangeListener(e->taiAnhTrongKhung());
        addHierarchyListener(e->{if(isShowing())SwingUtilities.invokeLater(this::taiAnhTrongKhung);});
        dien();
    }

    public void tai(){
        if(bus==null)return;
        TacVuGUI.chay(this,bao,()->bus.danhSach(phieu,lichSu),a->{ds=a;sauTai.accept(a);dien();});
    }

    public void loc(String phieu,Integer rang){locPhieu=phieu;locRang=rang;dien();}

    private void dien(){
        cacNhom.removeAll();doiTai.clear();
        boLoc.setVisible(locPhieu!=null||locRang!=null);
        var dsLoc=ds.stream().filter(a->(locPhieu==null||locPhieu.equals(a.maPhieu()))
                &&(locRang==null||a.rang().contains(locRang))).toList();
        if(dsLoc.isEmpty())GiaoDienChung.them(cacNhom,PhongCachLamSang.vanBan("Chưa có ảnh X-quang phù hợp.",13,false));
        var nhom=new LinkedHashMap<String,List<AnhXQuang>>();
        for(var a:dsLoc)nhom.computeIfAbsent(a.maPhieu(),k->new ArrayList<>()).add(a);
        for(var duLieu:nhom.values()){
            var a=duLieu.getFirst();
            GiaoDienChung.them(cacNhom,GiaoDienChung.chu(a.ngayKham().format(NGAY)+" · "+
                    (phieu.equals(a.maPhieu())?"Phiếu khám hiện tại":a.maPhieu())+" · "+duLieu.size()+" ảnh",14,true));
            for(int i=0;i<duLieu.size();i+=2){
                var trai=theAnh(duLieu.get(i),dsLoc);
                var phai=i+1<duLieu.size()?theAnh(duLieu.get(i+1),dsLoc):new JLabel();
                GiaoDienChung.them(cacNhom,PhongCachLamSang.cot(new Component[]{trai,phai},new double[]{.5,.5},8,true));
            }
        }
        cacNhom.revalidate();cacNhom.repaint();
        cuon.getVerticalScrollBar().setValue(0);
        SwingUtilities.invokeLater(this::taiAnhTrongKhung);
    }

    private JPanel theAnh(AnhXQuang a,List<AnhXQuang> dsLoc){
        var card=PhongCachLamSang.the(8);
        var noi=GiaoDienChung.doc();
        var anh=new JLabel("Ảnh thu nhỏ",SwingConstants.CENTER);
        anh.setAlignmentX(LEFT_ALIGNMENT);anh.setOpaque(true);anh.setBackground(PhongCachLamSang.BANG);
        anh.setPreferredSize(new Dimension(0,164));anh.setMaximumSize(new Dimension(Integer.MAX_VALUE,164));
        doiTai.put(anh,a.maAnh());PhongCachLamSang.themSat(noi,anh);
        GiaoDienChung.them(noi,PhongCachLamSang.vanBan(a.ten(),14,true));
        GiaoDienChung.them(noi,PhongCachLamSang.vanBan(a.loai()+" · "+phamVi(a)+"\nNgày chụp: "+
                (a.ngayChup()==null?"Chưa xác định":a.ngayChup().format(NGAY)),12,false));
        if(a.ghiChu()!=null&&!a.ghiChu().isBlank())GiaoDienChung.them(noi,PhongCachLamSang.vanBan(a.ghiChu(),12,false));
        var xem=PhongCachLichHen.nutGon("Xem ảnh",false);
        xem.addActionListener(e->xem(dsLoc,dsLoc.indexOf(a)));
        var nut=new JPanel(new FlowLayout(FlowLayout.LEFT,3,0));nut.setOpaque(false);nut.add(xem);
        if(choSua&&phieu.equals(a.maPhieu())){
            var sua=PhongCachLichHen.nutGon("Sửa",false);nut.add(sua);
            var bo=PhongCachLichHen.nutGon("Bỏ ảnh",false);GiaoDienChung.nutNguyHiem(bo);nut.add(bo);
            sua.addActionListener(e->moForm(a));
            bo.addActionListener(e->{
                if(JOptionPane.showConfirmDialog(this,"Bỏ ảnh này khỏi hồ sơ?","Xác nhận",JOptionPane.YES_NO_OPTION)
                        ==JOptionPane.YES_OPTION)
                    TacVuGUI.chay(this,bao,()->{bus.bo(phieu,a.maAnh());return true;},x->tai());
            });
        }
        PhongCachLamSang.themSat(noi,nut);card.add(noi);return card;
    }

    private static String phamVi(AnhXQuang a){
        return a.rang().isEmpty()?a.phamVi().toString():BoChonPhamViRang.dinhDang(a.rang());
    }

    private void taiAnhTrongKhung(){
        if(bus==null||taiAnhNho||doiTai.isEmpty()||!isShowing())return;
        var viewport=cuon.getViewport();
        var muc=doiTai.entrySet().stream().filter(x->{
            var l=x.getKey();
            return l.getWidth()>0&&SwingUtilities.convertRectangle(l.getParent(),l.getBounds(),viewport.getView())
                    .intersects(viewport.getViewRect());
        }).findFirst().orElse(null);
        if(muc==null)return;
        int id=muc.getValue();var l=muc.getKey();doiTai.remove(l);taiAnhNho=true;
        new SwingWorker<BufferedImage,Void>(){
            @Override protected BufferedImage doInBackground() throws Exception{return bus.anh(phieu,id,true);}
            @Override protected void done(){
                try{
                    var anh=get();
                    l.setIcon(new Icon(){
                        @Override public int getIconWidth(){return Math.min(anh.getWidth(),Math.max(1,l.getWidth()-6));}
                        @Override public int getIconHeight(){return getIconWidth()*anh.getHeight()/anh.getWidth();}
                        @Override public void paintIcon(Component c,Graphics g,int x,int y){
                            g.drawImage(anh,x,y,getIconWidth(),getIconHeight(),null);
                        }
                    });
                    l.setText("");
                }
                catch(Exception e){l.setText("Không tải được ảnh thu nhỏ");}
                taiAnhNho=false;taiAnhTrongKhung();
            }
        }.execute();
    }

    private void moForm(AnhXQuang cu){
        var d=new JDialog(SwingUtilities.getWindowAncestor(this),cu==null?"Thêm ảnh X-quang":"Sửa thông tin ảnh",Dialog.ModalityType.APPLICATION_MODAL);
        TroGiupGUI.ganF1(d,"xray");
        var root=PhongCachLamSang.the(12);
        var form=GiaoDienChung.doc();
        var ten=new JTextField(cu==null?"":cu.ten());var loai=new JComboBox<>(AnhXQuang.Loai.values());
        var phamVi=new JComboBox<>(AnhXQuang.PhamVi.values());
        var ngay=new BoChonNgay(cu==null?null:cu.ngayChup());
        var boNgay=PhongCachLichHen.nutGon("Bỏ ngày",false);
        boNgay.addActionListener(e->ngay.setNgay(null));
        var ngayVaNut=new JPanel(new BorderLayout(6,0));ngayVaNut.setOpaque(false);
        ngayVaNut.add(ngay);ngayVaNut.add(boNgay,BorderLayout.EAST);
        var ghi=new JTextArea(cu==null?"":cu.ghiChu(),3,12);ghi.setLineWrap(true);ghi.setWrapStyleWord(true);
        var rang=new BoChonPhamViRang(List.of(),()->{});
        var tep=new DocAnhXQuang.Tep[1];
        var baoForm=PhongCachLamSang.vanBan(" ",12,false);
        var hinh=new JLabel("Chưa chọn ảnh",SwingConstants.CENTER);
        hinh.setPreferredSize(new Dimension(0,170));hinh.setMaximumSize(new Dimension(Integer.MAX_VALUE,170));
        if(cu==null){
            var chon=PhongCachLichHen.nutGon("Chọn ảnh từ máy tính",false);
            var hang=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));hang.setOpaque(false);hang.add(chon);
            PhongCachLamSang.themSat(form,hang);PhongCachLamSang.themSat(form,hinh);
            chon.addActionListener(e->{
                var c=new JFileChooser();c.setFileFilter(new FileNameExtensionFilter("Ảnh JPG, JPEG, PNG","jpg","jpeg","png"));
                if(c.showOpenDialog(d)!=JFileChooser.APPROVE_OPTION)return;
                Path p=c.getSelectedFile().toPath();
                TacVuGUI.chay(root,baoForm,()->DocAnhXQuang.doc(p),x->{
                    tep[0]=x;hinh.setText("");hinh.setIcon(new ImageIcon(x.anhNho()));
                    if(ten.getText().isBlank())ten.setText(x.ten().replaceFirst("\\.[^.]+$",""));
                });
            });
            phamVi.setSelectedItem(AnhXQuang.PhamVi.CHUA_RO);
        }else{
            loai.setSelectedItem(cu.loai());phamVi.setSelectedItem(cu.phamVi());rang.setRang(cu.rang());
        }
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Tên ảnh *",ten));
        GiaoDienChung.them(form,PhongCachLamSang.cot(new Component[]{PhongCachLichHen.oNhap("Loại ảnh",loai),
                PhongCachLichHen.oNhap("Phạm vi",phamVi)},new double[]{.5,.5},8,true));
        PhongCachLamSang.themSat(form,rang);rang.setVisible(phamVi.getSelectedItem()==AnhXQuang.PhamVi.THEO_RANG);
        phamVi.addActionListener(e->{rang.setVisible(phamVi.getSelectedItem()==AnhXQuang.PhamVi.THEO_RANG);form.revalidate();});
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Ngày chụp (nếu biết)",ngayVaNut));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Ghi chú",new JScrollPane(ghi)));
        root.add(PhongCachLichHen.cuonDoc(form));
        var huy=PhongCachLichHen.nutGon("Hủy",false);var luu=PhongCachLichHen.nutGon("Lưu ảnh",true);
        root.add(GiaoDienChung.hangHaiDau(baoForm,GiaoDienChung.hang(huy,luu)),BorderLayout.SOUTH);
        d.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        d.addWindowListener(new WindowAdapter(){
            @Override public void windowClosing(WindowEvent e){
                if(!Boolean.TRUE.equals(root.getClientProperty("dangGhi")))d.dispose();
            }
        });
        huy.addActionListener(e->d.dispose());
        luu.addActionListener(e->{
            if(cu==null&&tep[0]==null){baoForm.setText("Chọn ảnh hợp lệ trước khi lưu.");return;}
            LocalDate chup;
            try{chup=ngay.getNgay();}
            catch(java.time.DateTimeException ex){baoForm.setText("Ngày chụp chưa hợp lệ.");return;}
            var m=new AnhXQuang.MoTa(ten.getText(),(AnhXQuang.Loai)loai.getSelectedItem(),
                    (AnhXQuang.PhamVi)phamVi.getSelectedItem(),chup,ghi.getText(),rang.rang());
            TacVuGUI.chay(root,baoForm,()->{
                if(cu==null)bus.them(phieu,m,tep[0]);else bus.sua(phieu,cu.maAnh(),m);
                return true;
            },ok->{d.dispose();tai();});
        });
        d.setContentPane(root);coCuaSo(d,740,674);d.setVisible(true);
    }

    private void coCuaSo(JDialog d,int w,int h){
        Rectangle man=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        d.setSize(Math.min(w,man.width-32),Math.min(h,man.height-36));d.setLocationRelativeTo(this);
    }

    public void moQuanLy(Component cha,String benhNhan){
        var dialog=new JDialog(SwingUtilities.getWindowAncestor(cha),"Ảnh X-quang · "+benhNhan,Dialog.ModalityType.APPLICATION_MODAL);
        TroGiupGUI.ganF1(dialog,"xray");
        var root=PhongCachLamSang.the(12);root.add(this);
        var dong=PhongCachLichHen.nutGon("Đóng",false);dong.addActionListener(e->dialog.dispose());
        var phai=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));phai.setOpaque(false);phai.add(dong);
        root.add(phai,BorderLayout.SOUTH);
        dialog.setContentPane(root);coCuaSo(dialog,850,615);tai();dialog.setVisible(true);
    }

    private void xem(List<AnhXQuang> danhSach,int chiSo){
        var d=new JDialog(SwingUtilities.getWindowAncestor(this),"Xem ảnh X-quang",Dialog.ModalityType.APPLICATION_MODAL);
        TroGiupGUI.ganF1(d,"xray");
        var root=PhongCachLamSang.the(12);
        var ten=PhongCachLamSang.vanBan(" ",14,true);root.add(ten,BorderLayout.NORTH);
        var hinh=new JComponent(){
            private BufferedImage anh;
            private double zoom=1;
            void nap(BufferedImage a,double z){
                anh=a;zoom=z;
                setPreferredSize(a==null?new Dimension(0,0):new Dimension((int)(a.getWidth()*z),(int)(a.getHeight()*z)));
                revalidate();repaint();
            }
            @Override protected void paintComponent(Graphics g) {
                if(anh==null)return;
                int w=(int)(anh.getWidth()*zoom),h=(int)(anh.getHeight()*zoom);
                var net=(Graphics2D)g.create();net.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                net.drawImage(anh,Math.max(0,(getWidth()-w)/2),Math.max(0,(getHeight()-h)/2),w,h,null);net.dispose();
            }
        };
        var cuon=new JScrollPane(hinh);cuon.getViewport().setBackground(new Color(26,30,37));root.add(cuon);
        var keo=new MouseAdapter(){
            private Point viTri;
            @Override public void mousePressed(MouseEvent e){viTri=e.getLocationOnScreen();}
            @Override public void mouseDragged(MouseEvent e){
                if(viTri==null)return;
                Point moi=e.getLocationOnScreen();var view=cuon.getViewport();Point goc=view.getViewPosition();
                goc.translate(viTri.x-moi.x,viTri.y-moi.y);
                goc.x=Math.max(0,Math.min(goc.x,hinh.getWidth()-view.getWidth()));
                goc.y=Math.max(0,Math.min(goc.y,hinh.getHeight()-view.getHeight()));
                view.setViewPosition(goc);viTri=moi;
            }
        };
        hinh.addMouseListener(keo);hinh.addMouseMotionListener(keo);
        var truoc=PhongCachLichHen.nutGon("Ảnh trước",false);var sau=PhongCachLichHen.nutGon("Ảnh sau",false);
        var nho=PhongCachLichHen.nutGon("−",false);var to=PhongCachLichHen.nutGon("+",false);
        var goc=PhongCachLichHen.nutGon("100%",false);var vua=PhongCachLichHen.nutGon("Vừa khung hình",false);
        var thoat=PhongCachLichHen.nutGon("Đóng",false);thoat.addActionListener(e->d.dispose());
        var loi=PhongCachLamSang.vanBan(" ",12,false);
        var chan=GiaoDienChung.doc();chan.add(loi);chan.add(GiaoDienChung.hang(truoc,nho,goc,to,vua,sau,thoat));root.add(chan,BorderLayout.SOUTH);
        class Trang{
            int index=chiSo;double z=1;BufferedImage anh;
            void hien(double tyLe){
                if(anh==null)return;
                z=Math.max(.03,Math.min(6.0,tyLe));hinh.nap(anh,z);
            }
            void vua(){
                if(anh!=null)hien(Math.min(1,Math.min((cuon.getViewport().getWidth()-8.0)/anh.getWidth(),
                        (cuon.getViewport().getHeight()-8.0)/anh.getHeight())));
            }
            void tai(){
                var a=danhSach.get(index);ten.setText(a.ten()+" · "+phamVi(a)+" · "+
                        (a.ngayChup()==null?"Chưa xác định ngày chụp":a.ngayChup().format(NGAY)));
                anh=null;hinh.nap(null,1);
                TacVuGUI.chay(root,loi,()->bus.anh(phieu,a.maAnh(),false),b->{
                    anh=b;vua();truoc.setEnabled(index>0);sau.setEnabled(index+1<danhSach.size());
                });
            }
        }
        var trang=new Trang();
        truoc.addActionListener(e->{if(trang.index>0){trang.index--;trang.tai();}});
        sau.addActionListener(e->{if(trang.index+1<danhSach.size()){trang.index++;trang.tai();}});
        nho.addActionListener(e->trang.hien(trang.z/1.25));to.addActionListener(e->trang.hien(trang.z*1.25));
        goc.addActionListener(e->trang.hien(1));vua.addActionListener(e->trang.vua());
        d.setContentPane(root);coCuaSo(d,960,700);SwingUtilities.invokeLater(trang::tai);d.setVisible(true);
    }
}
