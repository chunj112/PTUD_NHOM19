package iuh.se.nhom19.gui.common.theme;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import iuh.se.nhom19.gui.common.components.BoChonNgay;

/** Thành phần trình bày dùng chung cho trang lịch và các dialog; không chứa nghiệp vụ. */
public final class PhongCachLichHen {
    public static final Color DO_THONG_BAO = Color.decode("#DC2626");
    private PhongCachLichHen() { }

    public static JPanel card() {
        JPanel p=card(Color.WHITE,GiaoDienChung.VIEN,1,16);
        p.setLayout(new BorderLayout(12,12));
        return p;
    }

    public static JPanel card(Color nen,Color vien,int dayVien,int dem) {
        JPanel p=new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D h=(Graphics2D)g.create();
                h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                h.setColor(getBackground());h.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                h.setColor(vien);h.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                if(dayVien>1)h.drawRoundRect(1,1,getWidth()-3,getHeight()-3,11,11);
                h.dispose();
            }
        };
        p.setOpaque(false);p.setBackground(nen);p.setLayout(new BorderLayout(8,8));p.setBorder(new EmptyBorder(dem,dem,dem,dem));return p;
    }

    public static JButton nutGon(String chu,boolean chinh) {
        JButton b=GiaoDienChung.nut(chu,chinh);
        var d=b.getPreferredSize();b.setPreferredSize(new Dimension(d.width,34));
        return b;
    }

    public static JButton nutBieuTuong(String chu,String goiY,boolean nguyHiem){
        var b=new JButton(new Icon(){
            public int getIconWidth(){return 14;}
            public int getIconHeight(){return 14;}
            public void paintIcon(Component c,Graphics g,int x,int y){
                var h=(Graphics2D)g.create();
                h.translate(x,y);
                h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                h.setColor(c.isEnabled()?c.getForeground():GiaoDienChung.PHU);
                h.setStroke(new BasicStroke(1.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                switch(chu){
                    case "✎" -> {
                        h.drawPolygon(new int[]{2,3,10,13,5},new int[]{12,8,1,4,12},5);
                        h.drawLine(8,3,11,6);
                    }
                    case "×" -> {h.drawLine(4,4,10,10);h.drawLine(10,4,4,10);}
                    default -> {for(int i=2;i<=10;i+=4)h.fillOval(6,i,2,2);}
                }
                h.dispose();
            }
        });
        b.setPreferredSize(new Dimension(30,28));
        b.setMargin(new Insets(0,0,0,0));
        b.setForeground(nguyHiem?GiaoDienChung.DO:GiaoDienChung.CHU);
        b.setBackground(Color.WHITE);
        b.setToolTipText(goiY);b.getAccessibleContext().setAccessibleName(goiY);
        b.putClientProperty("FlatLaf.style",nguyHiem?"arc:6;focusWidth:1;borderColor:#C43838;hoverBackground:#FFF1F1":
                "arc:6;focusWidth:1;borderWidth:0;hoverBackground:#EAF5F6");
        return b;
    }

    public static JScrollPane cuonDoc(JComponent noi){
        class VungCuon extends JPanel implements Scrollable {
            VungCuon(){super(new BorderLayout());setOpaque(false);add(noi,BorderLayout.NORTH);}
            public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
            public boolean getScrollableTracksViewportWidth(){return true;}
            public boolean getScrollableTracksViewportHeight(){return false;}
            public int getScrollableUnitIncrement(Rectangle r,int huong,int chieu){return 20;}
            public int getScrollableBlockIncrement(Rectangle r,int huong,int chieu){return Math.max(20,r.height-20);}
        }
        var cuon=new JScrollPane(new VungCuon(),ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.setBorder(null);cuon.setOpaque(false);cuon.getViewport().setOpaque(false);
        return cuon;
    }

    public static JButton nut(String chu,boolean chinh) {
        JButton b=GiaoDienChung.nut(chu,chinh);caoNut(b);return b;
    }

    public static void ganIcon(JButton nut, Icon icon) {
        nut.setIcon(icon);
        nut.setPreferredSize(null);
        caoNut(nut);
    }

    public static void caoNut(JButton b) {
        Dimension d=b.getPreferredSize();b.setPreferredSize(new Dimension(d.width,40));
        b.setMinimumSize(new Dimension(d.width,40));b.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
    }

    public static JPanel oNhap(String ten,JComponent o) {
        JLabel nhan=GiaoDienChung.nhanNhap(ten,12);nhan.setLabelFor(o);
        JPanel p=new JPanel(new BorderLayout(0,7));p.setOpaque(false);p.add(nhan,BorderLayout.NORTH);p.add(o,BorderLayout.CENTER);
        o.setFont(UIManager.getFont("TextField.font"));
        o.setPreferredSize(new Dimension(180,40));o.setMinimumSize(new Dimension(0,40));
        o.setForeground(GiaoDienChung.CHU);o.setBackground(Color.WHITE);
        if(o instanceof JTextField t) {
            t.setBorder(UIManager.getBorder("TextField.border"));
            t.putClientProperty("FlatLaf.style","arc:8; margin:8,10,8,10; borderColor:#E2E8F0; focusedBorderColor:#087E91; focusWidth:1");
        }
        if(o instanceof JComboBox<?> c) {
            c.setMaximumRowCount(9);
            c.putClientProperty("FlatLaf.style","arc:8; background:#FFFFFF; foreground:#172B3A; buttonBackground:#FFFFFF; buttonArrowColor:#64748B; buttonSeparatorWidth:0; padding:7,10,7,10; focusedBorderColor:#087E91; focusWidth:1; popupBackground:#FFFFFF");
        }
        if(o instanceof BoChonNgay) {
            o.putClientProperty("JTextField.trailingIcon",lichIcon(18,GiaoDienChung.PHU));
            o.putClientProperty("JTextField.placeholderText","Chọn ngày");
        }
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,64));return p;
    }

    public static JPanel hang(Component... ds) {
        JPanel p=new JPanel(new GridLayout(1,ds.length,12,0));p.setOpaque(false);
        for(Component c:ds)p.add(c);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,64));return p;
    }

    public static void them(JPanel p,Component c) {
        if(c instanceof JComponent j)j.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(c);p.add(Box.createVerticalStrut(12));
    }

    public static void bang(JTable t,boolean tuan) {
        t.setBackground(Color.WHITE);t.setForeground(GiaoDienChung.CHU);
        t.setRowHeight(tuan?158:56);t.setShowVerticalLines(false);t.setShowHorizontalLines(true);
        t.setGridColor(GiaoDienChung.VIEN);t.setIntercellSpacing(new Dimension(0,1));
        t.setSelectionBackground(Color.decode("#EDF7F8"));t.setSelectionForeground(GiaoDienChung.CHU);
        t.setFillsViewportHeight(true);t.setFont(t.getFont().deriveFont(13f));
        JTableHeader h=t.getTableHeader();h.setReorderingAllowed(false);h.setBackground(GiaoDienChung.NEN);
        h.setForeground(GiaoDienChung.PHU);h.setFont(t.getFont().deriveFont(Font.BOLD,12f));
        h.setPreferredSize(new Dimension(0,tuan?48:44));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table,Object value,boolean s,boolean f,int row,int col) {
                super.getTableCellRendererComponent(table,value,false,false,row,col);
                setBackground(GiaoDienChung.NEN);setForeground(GiaoDienChung.PHU);setFont(h.getFont());
                setHorizontalAlignment(tuan?CENTER:LEFT);setBorder(new EmptyBorder(8,12,8,12));return this;
            }
        });
        toMauCotTrangThai(t);
    }

    public static void toMauCotTrangThai(JTable bang) {
        for(int i=0;i<bang.getColumnCount();i++)if("Trạng thái".equals(bang.getColumnName(i))){
            bang.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c) {
                    super.getTableCellRendererComponent(t,v,s,false,r,c);
                    setForeground(GiaoDienChung.mauTrangThai(v));
                    setHorizontalAlignment(LEFT);
                    setBorder(new EmptyBorder(0,12,0,12));
                    setToolTipText(v==null?null:v.toString());
                    return this;
                }
            });
        }
    }

    public static void cotSoThuTu(JTable bang) {
        TableColumn cot = bang.getColumn("STT");
        cot.setMinWidth(48);
        cot.setPreferredWidth(48);
        cot.setMaxWidth(48);
        cot.setHeaderRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int hang, int c) {
                super.getTableCellRendererComponent(t, value, false, false, hang, c);
                JTableHeader dau = t.getTableHeader();
                setFont(dau.getFont());
                setForeground(dau.getForeground());
                setBackground(dau.getBackground());
                setHorizontalAlignment(CENTER);
                setBorder(new EmptyBorder(0, 4, 0, 4));
                return this;
            }
        });
        cot.setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int hang, int c) {
                super.getTableCellRendererComponent(t, hang + 1, selected, false, hang, c);
                setHorizontalAlignment(CENTER);
                return this;
            }
        });
    }

    public static JPanel chiSo(String ten, Icon icon, JLabel giaTri) {
        var p = card();
        p.setBorder(new EmptyBorder(8,12,8,12));
        var nhan = GiaoDienChung.chu(ten,12,false);
        nhan.setForeground(GiaoDienChung.PHU);
        var hinh = new JLabel(icon);
        hinh.setForeground(GiaoDienChung.CHU_DAO);
        nhan.setIcon(hinh.getIcon());
        var noiDung = GiaoDienChung.doc();
        noiDung.add(nhan);
        noiDung.add(giaTri);
        p.add(noiDung);
        return p;
    }

    public static DefaultTableCellRenderer oNhieuDong() {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(t,v,s,false,r,c);
                setBorder(new EmptyBorder(7,12,7,12));
                setToolTipText(v==null?null:v.toString());
                return this;
            }
        };
    }

    public static void canChieuCaoDong(JTable bang, String... tenCot) {
        Runnable doDong = () -> {
            for(int r=0;r<bang.getRowCount();r++){
                int cao=bang.getRowHeight();
                for(String ten:tenCot){
                    int c=bang.getColumnModel().getColumnIndex(ten);
                    Component o=bang.prepareRenderer(bang.getCellRenderer(r,c),r,c);
                    if(o instanceof JLabel nhan && nhan.getClientProperty(javax.swing.plaf.basic.BasicHTML.propertyKey)
                            instanceof javax.swing.text.View html){
                        Insets le=nhan.getInsets();
                        int rong=bang.getColumnModel().getColumn(c).getWidth()-le.left-le.right;
                        html.setSize(Math.max(1,rong),0);
                        cao=Math.max(cao,(int)Math.ceil(html.getPreferredSpan(javax.swing.text.View.Y_AXIS))
                                +le.top+le.bottom+bang.getRowMargin());
                    }
                }
                if(bang.getRowHeight(r)!=cao)bang.setRowHeight(r,cao);
            }
        };
        var cho=new Timer(70,e->doDong.run());
        cho.setRepeats(false);
        bang.getModel().addTableModelListener(e->cho.restart());
        bang.addPropertyChangeListener("rowSorter",e->cho.restart());
        bang.getColumnModel().addColumnModelListener(new javax.swing.event.TableColumnModelListener(){
            public void columnMarginChanged(javax.swing.event.ChangeEvent e){cho.restart();}
            public void columnAdded(javax.swing.event.TableColumnModelEvent e){cho.restart();}
            public void columnRemoved(javax.swing.event.TableColumnModelEvent e){}
            public void columnMoved(javax.swing.event.TableColumnModelEvent e){}
            public void columnSelectionChanged(javax.swing.event.ListSelectionEvent e){}
        });
        cho.restart();
    }

    public static void canGiuaDialog(JDialog dialog,Window owner,int rong,int cao) {
        Rectangle manHinh=owner==null?GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds()
                :new Rectangle(owner.getGraphicsConfiguration().getBounds());
        if(owner!=null){
            Insets le=Toolkit.getDefaultToolkit().getScreenInsets(owner.getGraphicsConfiguration());
            manHinh.x+=le.left;
            manHinh.y+=le.top;
            manHinh.width-=le.left+le.right;
            manHinh.height-=le.top+le.bottom;
        }
        int w=Math.min(rong,manHinh.width-24), h=Math.min(cao,manHinh.height-24);
        dialog.setSize(w,h);
        dialog.setLocation(manHinh.x+(manHinh.width-w)/2,manHinh.y+(manHinh.height-h)/2);
    }

    public static JButton nutTab(String ten,Icon icon) {
        var nut=new JButton(ten,icon);
        nut.setFocusPainted(true);
        nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tabGon(nut,false);
        return nut;
    }

    public static void tabGon(JButton nut, boolean chon) {
        nut.setPreferredSize(new Dimension(nut.getFontMetrics(nut.getFont()).stringWidth(nut.getText())+54,36));
        nut.setForeground(chon?GiaoDienChung.CHU_DAO:GiaoDienChung.PHU);
        nut.setBackground(chon?Color.decode("#EAF5F6"):Color.WHITE);
        nut.putClientProperty("FlatLaf.style","background:"
                +(chon?"#EAF5F6":"#FFFFFF")+"; foreground:"+(chon?"#087E91":"#64748B")
                +"; focusedBackground:"+(chon?"#EAF5F6":"#FFFFFF")+"; hoverBackground:#F1F5F9; pressedBackground:#EAF5F6");
        nut.setBorder(BorderFactory.createMatteBorder(0,0,2,0,chon?GiaoDienChung.CHU_DAO:new Color(0,0,0,0)));
    }

    public static JScrollPane cuonBang(JTable t) {
        JScrollPane p=new JScrollPane(t);p.setColumnHeaderView(t.getTableHeader());p.setBorder(BorderFactory.createEmptyBorder());
        p.getViewport().setBackground(Color.WHITE);p.getVerticalScrollBar().setUnitIncrement(24);return p;
    }

    static JPanel trong(Runnable datLich) {
        JPanel p=new JPanel(new GridBagLayout());p.setOpaque(false);JPanel c=GiaoDienChung.doc();
        JLabel icon=new JLabel(lichIcon(32,GiaoDienChung.PHU));icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title=GiaoDienChung.chu("Chưa có lịch hẹn",19,true),detail=GiaoDienChung.chu("Không có lịch hẹn phù hợp với ngày hoặc bộ lọc hiện tại",13,false);
        JLabel hint=GiaoDienChung.chu("Thử đổi ngày xem hoặc điều chỉnh bộ lọc.",12,false);
        for(JLabel l:new JLabel[]{title,detail,hint}){l.setAlignmentX(Component.CENTER_ALIGNMENT);l.setForeground(l==title?GiaoDienChung.CHU:GiaoDienChung.PHU);}
        JButton b=nut("Đặt lịch mới",true);b.setMaximumSize(b.getPreferredSize());b.setAlignmentX(Component.CENTER_ALIGNMENT);b.addActionListener(e->datLich.run());
        c.add(icon);c.add(Box.createVerticalStrut(10));c.add(title);c.add(Box.createVerticalStrut(6));c.add(detail);c.add(Box.createVerticalStrut(4));c.add(hint);c.add(Box.createVerticalStrut(12));c.add(b);
        p.add(c);return p;
    }

    static Icon lichIcon(int size,Color color) {
        return new Icon() {
            public int getIconWidth(){return size;}
            public int getIconHeight(){return size;}
            public void paintIcon(Component c,Graphics g,int x,int y){
                Graphics2D h=(Graphics2D)g.create();h.translate(x,y);h.scale(size/24.0,size/24.0);
                h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                h.setColor(color);h.setStroke(new BasicStroke(1.5f));h.drawRoundRect(3,5,18,17,3,3);h.drawLine(3,10,21,10);h.drawLine(8,2,8,7);h.drawLine(16,2,16,7);
                for(int i=0;i<3;i++)for(int j=0;j<2;j++)h.fillOval(7+i*5,13+j*4,2,2);h.dispose();
            }
        };
    }
}
