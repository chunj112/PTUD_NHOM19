package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.GiaoDienChung.kichThuoc;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

/** Thành phần trình bày dùng chung cho trang lịch và các dialog; không chứa nghiệp vụ. */
final class PhongCachLichHen {
    private PhongCachLichHen() { }

    static JPanel card() {
        JPanel p=new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D h=(Graphics2D)g.create();
                h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                h.setColor(Color.WHITE);h.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                int day = GiaoDienChung.doDayVien();
                h.setColor(GiaoDienChung.VIEN);
                h.setStroke(new BasicStroke(day));
                h.drawRoundRect(day / 2, day / 2, getWidth() - day, getHeight() - day, 12, 12);
                h.dispose();
            }
        };
        p.setOpaque(false);p.setLayout(new BorderLayout(12,12));p.setBorder(GiaoDienChung.khoangDem(16,16,16,16));return p;
    }

    static JButton nut(String chu,boolean chinh) {
        JButton b=GiaoDienChung.nut(chu,chinh);caoNut(b);return b;
    }

    static void caoNut(AbstractButton b) {
        Dimension d=b.getPreferredSize();
        int cao = kichThuoc(40);
        b.setPreferredSize(new Dimension(d.width,cao));
        b.setMinimumSize(new Dimension(d.width,cao));b.setMaximumSize(new Dimension(Integer.MAX_VALUE,cao));
    }

    static JPanel oNhap(String ten,JComponent o) {
        return oNhap(ten, o, 7);
    }

    static JPanel oNhap(String ten, JComponent o, int khoangCach) {
        JLabel nhan=GiaoDienChung.chu(ten,12,false);nhan.setLabelFor(o);
        JPanel p=new JPanel(new BorderLayout(0,kichThuoc(khoangCach)));p.setOpaque(false);p.add(nhan,BorderLayout.NORTH);p.add(o,BorderLayout.CENTER);
        o.setFont(UIManager.getFont("TextField.font"));
        o.setPreferredSize(new Dimension(180,kichThuoc(40)));o.setMinimumSize(new Dimension(0,kichThuoc(40)));
        o.setForeground(GiaoDienChung.CHU);o.setBackground(Color.WHITE);
        if(o instanceof JTextField t) {
            t.setBorder(UIManager.getBorder("TextField.border"));
            t.putClientProperty("FlatLaf.style","arc:8; margin:8,10,8,10; borderColor:#E2E8F0; focusedBorderColor:#087E91; focusWidth:1"
                    + "; borderWidth:" + GiaoDienChung.doDayVien());
        }
        if(o instanceof JComboBox<?> c) {
            c.setMaximumRowCount(9);
            c.putClientProperty("FlatLaf.style","arc:8; background:#FFFFFF; foreground:#172B3A; buttonBackground:#FFFFFF; buttonArrowColor:#64748B; buttonSeparatorWidth:0; padding:7,10,7,10; focusedBorderColor:#087E91; focusWidth:1; popupBackground:#FFFFFF"
                    + "; borderWidth:" + GiaoDienChung.doDayVien());
        }
        if(o instanceof BoChonNgay) {
            o.putClientProperty("JTextField.trailingIcon",lichIcon(18,GiaoDienChung.PHU));
            o.putClientProperty("JTextField.placeholderText","Chọn ngày");
        }
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,kichThuoc(64)));return p;
    }

    static JPanel hang(Component... ds) {
        JPanel p=new JPanel(new GridLayout(1,ds.length,12,0));p.setOpaque(false);
        for(Component c:ds)p.add(c);p.setMaximumSize(new Dimension(Integer.MAX_VALUE,kichThuoc(64)));return p;
    }

    static void them(JPanel p,Component c) {
        if(c instanceof JComponent j)j.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(c);p.add(Box.createVerticalStrut(12));
    }

    static void bang(JTable t,boolean tuan) {
        t.setBackground(Color.WHITE);t.setForeground(GiaoDienChung.CHU);
        t.setRowHeight(kichThuoc(tuan?158:56));t.setShowVerticalLines(false);t.setShowHorizontalLines(true);
        t.setGridColor(GiaoDienChung.VIEN);t.setIntercellSpacing(new Dimension(0,1));
        t.setSelectionBackground(Color.decode("#EDF7F8"));t.setSelectionForeground(GiaoDienChung.CHU);
        t.setFillsViewportHeight(true);t.setFont(t.getFont().deriveFont(GiaoDienChung.coChu(13f)));
        JTableHeader h=t.getTableHeader();h.setReorderingAllowed(false);h.setBackground(GiaoDienChung.NEN);
        h.setForeground(GiaoDienChung.PHU);h.setFont(t.getFont().deriveFont(Font.BOLD,GiaoDienChung.coChu(12f)));
        h.setPreferredSize(new Dimension(0,kichThuoc(tuan?48:44)));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table,Object value,boolean s,boolean f,int row,int col) {
                super.getTableCellRendererComponent(table,value,false,false,row,col);
                setBackground(GiaoDienChung.NEN);setForeground(GiaoDienChung.PHU);setFont(h.getFont());
                setHorizontalAlignment(tuan?CENTER:LEFT);setBorder(GiaoDienChung.khoangDem(8,12,8,12));return this;
            }
        });
        toMauCotTrangThai(t);
    }

    static void toMauCotTrangThai(JTable bang) {
        for(int i=0;i<bang.getColumnCount();i++)if("Trạng thái".equals(bang.getColumnName(i))){
            bang.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c) {
                    super.getTableCellRendererComponent(t,v,s,false,r,c);
                    setForeground(GiaoDienChung.mauTrangThai(v));
                    setHorizontalAlignment(LEFT);
                    setBorder(GiaoDienChung.khoangDem(0,12,0,12));
                    setToolTipText(v==null?null:v.toString());
                    return this;
                }
            });
        }
    }

    static JScrollPane cuonBang(JTable t) {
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
