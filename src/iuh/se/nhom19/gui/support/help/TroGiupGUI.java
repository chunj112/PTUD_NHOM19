package iuh.se.nhom19.gui.support.help;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.gui.common.navigation.KhungChinhGUI;
import iuh.se.nhom19.gui.common.navigation.MucSidebar;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

public final class TroGiupGUI extends JDialog {
    private record ChuDe(String id,String phamVi,String ten,String tuKhoa,String noiDung){
        boolean choPhep(ChucVu cv){return phamVi.equals("*")||Arrays.asList(phamVi.split(",")).contains(cv.name());}
        String tim(){return chuanHoa(ten+" "+tuKhoa+" "+noiDung);}
    }
    private static final List<ChuDe> NOI_DUNG=doc();
    private final List<ChuDe> chuDe;
    private final DefaultListModel<ChuDe> model=new DefaultListModel<>();
    private final JList<ChuDe> danhSach=new JList<>(model);
    private final JTextField tim=new JTextField();
    private final JEditorPane bai=new JEditorPane("text/html","");
    private String macDinh="start";

    public TroGiupGUI(Window chu,ChucVu cv){
        super(chu,"Trung tâm trợ giúp",Dialog.ModalityType.DOCUMENT_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        chuDe=NOI_DUNG.stream().filter(c->c.choPhep(cv)).toList();
        var root=new JPanel(new BorderLayout(0,12));
        root.setBackground(PhongCachLamSang.NEN);root.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        var dau=GiaoDienChung.doc();
        var tieuDe=GiaoDienChung.chu("Trung tâm trợ giúp",22,true);
        tieuDe.setIcon(BieuTuongMenu.TRO_GIUP);tieuDe.setIconTextGap(9);
        GiaoDienChung.them(dau,tieuDe);
        GiaoDienChung.them(dau,GiaoDienChung.chu("Hướng dẫn sử dụng DentaFlow · "+cv.getTenHienThi(),13,false));
        PhongCachLamSang.themSat(dau,PhongCachLichHen.oNhap("Tìm kiếm hướng dẫn",tim));
        root.add(dau,BorderLayout.NORTH);
        tim.putClientProperty("JTextField.placeholderText","Nhập chủ đề hoặc từ khóa");
        danhSach.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        danhSach.setFixedCellHeight(39);
        danhSach.setCellRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                var nhan=(JLabel)super.getListCellRendererComponent(l,v,i,s,f);
                var muc=(ChuDe)v;
                nhan.setText(muc.ten());nhan.setIcon(bieuTuong(muc.id()));nhan.setIconTextGap(8);
                nhan.setBorder(BorderFactory.createEmptyBorder(6,8,6,5));
                nhan.setBackground(s?PhongCachLamSang.XANH_NHAT:Color.WHITE);
                nhan.setForeground(s?PhongCachLamSang.XANH:PhongCachLamSang.CHU);
                return nhan;
            }
        });
        var trai=PhongCachLamSang.the(9);
        trai.add(GiaoDienChung.chu("Chủ đề hướng dẫn",14,true),BorderLayout.NORTH);
        trai.add(cuon(danhSach));
        bai.setEditable(false);bai.setBackground(Color.WHITE);
        bai.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES,true);
        bai.setFont(GiaoDienChung.chu(" ",14,false).getFont());
        bai.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        var phai=PhongCachLamSang.the(2);phai.add(cuon(bai));
        root.add(PhongCachLamSang.cot(new Component[]{trai,phai},new double[]{.30,.70},10,true));
        var dong=PhongCachLichHen.nutGon("Đóng",false);dong.addActionListener(e->dispose());
        root.add(GiaoDienChung.hangHaiDau(GiaoDienChung.chu("F1 · Trợ giúp theo ngữ cảnh",12,false),dong),BorderLayout.SOUTH);
        danhSach.addListSelectionListener(e->{if(!e.getValueIsAdjusting())hienBai(danhSach.getSelectedValue());});
        tim.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){loc();}
            public void removeUpdate(DocumentEvent e){loc();}
            public void changedUpdate(DocumentEvent e){loc();}
        });
        setContentPane(root);
        phim(getRootPane(),KeyStroke.getKeyStroke("ESCAPE"),"dongTroGiup",this::dispose);
        phim(getRootPane(),KeyStroke.getKeyStroke("F1"),"tieuDiemTroGiup",()->tim.requestFocusInWindow());
        kichThuoc(this,940,635);
    }

    public void moChuDe(String id){
        macDinh=id==null?"start":id;
        tim.setText("");loc();
    }

    private void loc(){
        String tu=chuanHoa(tim.getText());
        model.clear();
        var ds=chuDe.stream().filter(c->Arrays.stream(tu.split(" ")).allMatch(c.tim()::contains)).toList();
        ds.forEach(model::addElement);
        if(ds.isEmpty()){hienBai(null);return;}
        var muc=ds.stream().filter(c->c.id().equals(macDinh)).findFirst().orElse(ds.getFirst());
        danhSach.setSelectedValue(muc,true);
    }

    private void hienBai(ChuDe c){
        if(c==null){
            bai.setText("<html><p>"+(chuDe.isEmpty()?"Chưa tải được tài liệu hướng dẫn.":"Không tìm thấy hướng dẫn phù hợp.")+"</p></html>");
            return;
        }
        var html=new StringBuilder("<html><body style='color:#172B3A'><h2>"+PhongCachLamSang.thoat(c.ten())+"</h2>");
        for(String dong:c.noiDung().split("\\R")){
            if(dong.isBlank())continue;
            if(dong.startsWith("## "))html.append("<h3>").append(PhongCachLamSang.thoat(dong.substring(3))).append("</h3>");
            else html.append("<p style='margin:0 0 8pt 0'>").append(PhongCachLamSang.thoat(dong)).append("</p>");
        }
        bai.setText(html.append("</body></html>").toString());bai.setCaretPosition(0);
    }

    private static BieuTuongMenu bieuTuong(String id){
        return Arrays.stream(MucSidebar.values()).filter(m->m.huongDan.equals(id)).map(m->m.icon).findFirst()
                .orElse(switch(id){
                    case "account"->BieuTuongMenu.CA_NHAN;
                    case "plan"->BieuTuongMenu.PHAC_DO;
                    case "prescription"->BieuTuongMenu.THUOC;
                    case "record","xray"->BieuTuongMenu.DICH_VU;
                    default->BieuTuongMenu.TRO_GIUP;
                });
    }

    static String chuanHoa(String s){
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replaceAll("\\p{M}+","")
                .replace('đ','d').strip().replaceAll("\\s+"," ");
    }

    private static List<ChuDe> doc(){
        var chuDe=new ArrayList<ChuDe>();
        try(var tep=TroGiupGUI.class.getResourceAsStream("/help/chu-de.txt")){
            if(tep==null)return List.of();
            var in=new BufferedReader(new InputStreamReader(tep,StandardCharsets.UTF_8));
            String[] tieuDe=null;var noi=new StringBuilder();
            for(String dong;(dong=in.readLine())!=null;){
                if(dong.startsWith("@")){
                    if(tieuDe!=null)chuDe.add(tao(tieuDe,noi.toString()));
                    tieuDe=dong.substring(1).split("\\|",4);noi.setLength(0);
                }else noi.append(dong).append('\n');
            }
            if(tieuDe!=null)chuDe.add(tao(tieuDe,noi.toString()));
        }catch(IOException|IllegalArgumentException e){return List.of();}
        return List.copyOf(chuDe);
    }

    private static ChuDe tao(String[] t,String noi){
        if(t.length!=4)throw new IllegalArgumentException("Tiêu đề chủ đề trợ giúp thiếu trường.");
        return new ChuDe(t[0],t[1],t[2],t[3],noi.strip());
    }

    static JScrollPane cuon(JComponent c){
        var s=new JScrollPane(c,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        s.setBorder(null);s.getVerticalScrollBar().setUnitIncrement(16);return s;
    }

    public static void ganF1(JDialog dialog,String chuDe){
        phim(dialog.getRootPane(),KeyStroke.getKeyStroke("F1"),"troGiupTheoModal",()->{
            for(Window c=dialog.getOwner();c!=null;c=c.getOwner()){
                if(c instanceof JFrame f&&f.getContentPane() instanceof KhungChinhGUI khung){
                    khung.moTroGiup(dialog,chuDe);return;
                }
            }
        });
    }

    public static void phim(JComponent goc,KeyStroke phim,String khoa,Runnable lam){
        goc.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(phim,khoa);
        goc.getActionMap().put(khoa,new AbstractAction(){
            @Override public void actionPerformed(ActionEvent e){lam.run();}
        });
    }

    public static void kichThuoc(JDialog dialog,int w,int h){
        var gc=dialog.getOwner()==null?null:dialog.getOwner().getGraphicsConfiguration();
        var man=gc==null?GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds():gc.getBounds();
        var le=gc==null?new Insets(0,0,0,0):Toolkit.getDefaultToolkit().getScreenInsets(gc);
        dialog.setSize(Math.min(w,man.width-le.left-le.right-16),Math.min(h,man.height-le.top-le.bottom-16));
        dialog.setLocationRelativeTo(dialog.getOwner());
    }
}
