package iuh.se.nhom19.gui.common.theme;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.*;
import java.awt.font.LineBreakMeasurer;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.text.AttributedString;
import java.util.ArrayList;
import java.util.List;

/** Bảng màu và các thành phần trình bày chung của ba tab Khám hiện tại. */
public final class PhongCachLamSang {
    public static final Color NEN=Color.decode("#F5F7FA"), CHU=GiaoDienChung.CHU, PHU=GiaoDienChung.PHU;
    public static final Color XANH=GiaoDienChung.CHU_DAO, XANH_NHAT=Color.decode("#EAF5F6"), VIEN=Color.decode("#DCE4EC");
    public static final Color CHIA=GiaoDienChung.VIEN, BANG=Color.decode("#F1F5F9");
    public static final Color TOT=Color.decode("#168653"), TOT_NHAT=Color.decode("#EAF7EF");
    public static final Color CHO=Color.decode("#946200"), CHO_NHAT=Color.decode("#FEF3C7");
    public static final Color DO=Color.decode("#B91C1C"), DO_NHAT=Color.decode("#FEF2F2");
    private PhongCachLamSang(){}

    public static JPanel the(int padding){return PhongCachLichHen.card(Color.WHITE,VIEN,1,padding);}

    public static void themSat(JPanel p,Component c){
        if(c instanceof JComponent j)j.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(c);
    }

    public static JLabel chuNhieuDong(int co,boolean dam){
        var l=new JLabel(){
            private String noiDung;
            private int doRong;
            private Font phongChu;
            private List<TextLayout> cacDong=List.of();

            private void tinhDong(String chu,int rong){
                var font=getFont();
                if(chu.equals(noiDung)&&doRong==rong&&font.equals(phongChu))return;
                noiDung=chu;doRong=rong;phongChu=font;
                var dong=new ArrayList<TextLayout>();
                var frc=getFontMetrics(font).getFontRenderContext();
                for(var doan:chu.split("\\R",-1)){
                    var s=new AttributedString(doan.isEmpty()?" ":doan);
                    s.addAttribute(TextAttribute.FONT,font);
                    var it=s.getIterator();
                    var ngat=new LineBreakMeasurer(it,frc);
                    while(ngat.getPosition()<it.getEndIndex())dong.add(ngat.nextLayout(rong));
                }
                cacDong=dong;
            }

            private int leIcon(){return getIcon()==null?0:getIcon().getIconWidth()+getIconTextGap();}

            @Override public Dimension getPreferredSize(){
                var d=super.getPreferredSize();
                var le=getInsets();
                int leNgang=le.left+le.right+leIcon();
                if(getClientProperty("vanBanLamSang") instanceof String chu){
                    var font=getFont();
                    var fm=getFontMetrics(font);
                    var frc=fm.getFontRenderContext();
                    int tuNhien=1;
                    for(String doan:chu.split("\\R",-1)){
                        if(!doan.isEmpty())tuNhien=Math.max(tuNhien,
                                (int)Math.ceil(new TextLayout(doan,font,frc).getAdvance())+2);
                    }
                    d.width=tuNhien+leNgang;
                    int rong=getWidth()>leNgang?getWidth()-leNgang:tuNhien;
                    tinhDong(chu,rong);
                    d.height=Math.max(cacDong.size()*fm.getHeight(),
                            getIcon()==null?0:getIcon().getIconHeight())+le.top+le.bottom;
                }
                return d;
            }

            @Override protected void paintComponent(Graphics g){
                var le=getInsets();
                int x=le.left+leIcon(),rong=getWidth()-x-le.right;
                if(!(getClientProperty("vanBanLamSang") instanceof String chu)||rong<=0){
                    super.paintComponent(g);return;
                }
                tinhDong(chu,rong);
                var h=(Graphics2D)g.create();
                if(isOpaque()){
                    h.setColor(getBackground());h.fillRect(0,0,getWidth(),getHeight());
                }
                if(getIcon()!=null)getIcon().paintIcon(this,h,le.left,(getHeight()-getIcon().getIconHeight())/2);
                h.setColor(getForeground());
                var co=getFontMetrics(getFont());
                int y=le.top+co.getAscent();
                for(var dong:cacDong){
                    dong.draw(h,x,y);y+=co.getHeight();
                }
                h.dispose();
            }

            @Override public Dimension getMinimumSize(){
                return new Dimension(0,getPreferredSize().height);
            }
            @Override public Dimension getMaximumSize(){
                return new Dimension(Integer.MAX_VALUE,getPreferredSize().height);
            }
        };
        l.setFont(GiaoDienChung.chu(" ",co,dam).getFont());l.setForeground(CHU);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.addComponentListener(new ComponentAdapter(){
            private int rong;
            @Override public void componentResized(ComponentEvent e){
                if(rong!=l.getWidth()){
                    rong=l.getWidth();
                    for(Container p=l.getParent();p!=null&&!(p instanceof Window);p=p.getParent())p.invalidate();
                    l.revalidate();
                }
            }
        });
        return l;
    }

    public static JLabel vanBan(String s,int co,boolean dam){
        JLabel l=chuNhieuDong(co,dam);dienVanBan(l,s);return l;
    }

    public static void dienVanBan(JLabel l,String s){
        s=java.util.Objects.toString(s,"");
        l.putClientProperty("vanBanLamSang",s);
        l.setText(html(s));
    }

    public static String html(String s){return "<html>"+thoat(s)+"</html>";}
    public static String thoat(String s){
        return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\n","<br>");
    }

    public static JLabel trangThai(String s){
        var l=new JLabel(){
            @Override protected void paintComponent(Graphics g){
                var h=(Graphics2D)g.create();
                h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                h.setColor(getBackground());h.fillRoundRect(0,0,getWidth(),getHeight(),6,6);
                h.dispose();super.paintComponent(g);
            }
        };
        l.setFont(GiaoDienChung.chu(" ",11,true).getFont());
        l.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        dienTrangThai(l,s);return l;
    }

    public static JPanel tieuDeNho(JLabel ten,JLabel trangThai){
        var p=new JPanel(new BorderLayout(7,0)){
            @Override public Dimension getMaximumSize(){return getPreferredSize();}
        };
        p.setOpaque(false);
        var chip=new JPanel(new FlowLayout(FlowLayout.LEFT,0,1));chip.setOpaque(false);
        chip.add(trangThai);p.add(ten);p.add(chip,BorderLayout.EAST);
        return p;
    }

    public static void dienTrangThai(JLabel l,String s){
        Color chu=PHU,nen=BANG;
        if(s.equals("Tạm dừng")||s.startsWith("Chờ")||s.equals("Thanh toán một phần")){chu=CHO;nen=CHO_NHAT;}
        else if(s.startsWith("Đang")){chu=XANH;nen=XANH_NHAT;}
        else if(s.equals("Hoàn thành")||s.startsWith("Đã khám")||s.startsWith("Đã thanh toán")||s.equals("Đã đặt lịch")){
            chu=TOT;nen=TOT_NHAT;
        }else if(s.contains("đã hủy")||s.equals("Đã hủy")){chu=DO;nen=DO_NHAT;}
        l.setText(s);l.setForeground(chu);l.setBackground(nen);l.repaint();
    }

    public static void tab(JTabbedPane tabs,boolean chinh){
        tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI(){
            @Override protected void installDefaults(){
                super.installDefaults();
                tabInsets=new Insets(chinh?8:6,16,chinh?8:6,16);
                contentBorderInsets=new Insets(6,0,0,0);
            }
            @Override protected int calculateTabHeight(int viTri,int chiSo,int caoChu){
                return Math.max(chinh?36:32,super.calculateTabHeight(viTri,chiSo,caoChu));
            }
            @Override protected void paintTabBackground(Graphics g,int viTri,int i,int x,int y,int w,int h,boolean chon){
                g.setColor(chon?XANH_NHAT:Color.WHITE);g.fillRect(x,y,w,h);
            }
            @Override protected void paintTabBorder(Graphics g,int viTri,int i,int x,int y,int w,int h,boolean chon){
                if(chon){g.setColor(XANH);g.fillRect(x,y+h-2,w,2);}
            }
            @Override protected void paintContentBorder(Graphics g,int viTri,int chon){}
        });
        tabs.setFont(GiaoDienChung.chu(" ",chinh?14:12,false).getFont());
        tabs.addChangeListener(e->mauTab(tabs));
    }

    public static void mauTab(JTabbedPane tabs){
        for(int i=0;i<tabs.getTabCount();i++)tabs.setForegroundAt(i,i==tabs.getSelectedIndex()?XANH:CHU);
    }

    public static JPanel cot(Component[] noi,double[] tyLe,int gap,boolean dayCao){
        var p=new JPanel(new GridBagLayout());p.setOpaque(false);
        for(int i=0;i<noi.length;i++){
            var lop=new JPanel(new BorderLayout()){
                @Override public Dimension getPreferredSize(){return new Dimension(0,super.getPreferredSize().height);}
                @Override public Dimension getMinimumSize(){return new Dimension(0,0);}
            };
            lop.setOpaque(false);lop.add(noi[i],dayCao?BorderLayout.CENTER:BorderLayout.NORTH);
            var g=new GridBagConstraints();
            g.gridx=i;g.gridy=0;g.weightx=tyLe[i];g.weighty=dayCao?1:0;
            g.fill=GridBagConstraints.BOTH;g.anchor=GridBagConstraints.NORTH;
            g.insets=new Insets(0,0,0,i==noi.length-1?0:gap);
            p.add(lop,g);
        }
        return p;
    }

    public static JTable bangChiTiet(javax.swing.table.TableModel model,int cotTien,int cotTrangThai){
        var t=new JTable(model){
            @Override public void doLayout(){
                super.doLayout();
                for(int r=0;r<getRowCount();r++){
                    int cao=32;
                    for(int c=0;c<getColumnCount();c++){
                        var ve=getCellRenderer(r,c).getTableCellRendererComponent(this,getValueAt(r,c),false,false,r,c);
                        cao=Math.max(cao,ve.getPreferredSize().height+2);
                    }
                    if(getRowHeight(r)!=cao)setRowHeight(r,cao);
                }
            }
        };
        PhongCachLichHen.bang(t,false);
        t.setRowSelectionAllowed(false);t.setFocusable(false);t.setRowHeight(32);
        t.getTableHeader().setBackground(BANG);
        t.setShowHorizontalLines(true);t.setGridColor(CHIA);
        t.setDefaultRenderer(Object.class,new javax.swing.table.DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable bang,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(bang,v,s,f,r,c);
                setBorder(BorderFactory.createEmptyBorder(3,7,3,7));
                String text=java.util.Objects.toString(v,"");
                int rong=Math.max(24,bang.getColumnModel().getColumn(c).getWidth()-16);
                if(c==cotTien){
                    setText(text);setHorizontalAlignment(RIGHT);
                }else{
                    setText("<html><div style='width:"+rong+"px'>"+thoat(text)+"</div></html>");
                    setHorizontalAlignment(LEFT);
                }
                setToolTipText(html(text));
                setForeground(cotTrangThai>=0&&c>=cotTrangThai?GiaoDienChung.mauTrangThai(text):CHU);
                return this;
            }
        });
        return t;
    }

    public static JProgressBar tienDo(int tram,boolean daThu){
        var b=new JProgressBar(0,100);
        b.setValue(tram);b.setForeground(daThu?TOT:XANH);b.setBackground(CHIA);
        b.putClientProperty("FlatLaf.style","arc:6");
        b.setPreferredSize(new Dimension(80,7));
        b.setMinimumSize(new Dimension(0,7));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE,7));return b;
    }
}
