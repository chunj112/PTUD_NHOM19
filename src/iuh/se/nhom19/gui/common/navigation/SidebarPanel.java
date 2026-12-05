package iuh.se.nhom19.gui.common.navigation;

import java.awt.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.prefs.Preferences;
import javax.swing.*;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.utils.config.AppInfo;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

final class SidebarPanel extends JPanel {
    private static final int RONG=248, GON=68;
    private static final Color CHU_MENU=Color.decode("#334155"), MAU_ICON=Color.decode("#475569"),
            NEN_AVATAR=Color.decode("#DCEEF0");
    private final EnumMap<MucSidebar,NutMenu> cacMuc=new EnumMap<>(MucSidebar.class);
    private final java.util.List<NutMenu> nutPhu=new ArrayList<>();
    private final java.util.List<JLabel> cacNhom=new ArrayList<>();
    private final JPanel branding=new JPanel(new BorderLayout(0,10));
    private final JPanel logoTen=new JPanel(new BorderLayout(8,0));
    private final JLabel logo=new JLabel(GiaoDienChung.logo(36),SwingConstants.CENTER);
    private final JPanel tenUngDung=GiaoDienChung.doc();
    private final JLabel vaiTro;
    private final NutMenu thuGon=new NutMenu("",BieuTuongMenu.THU_GON);
    private final JPanel dongThuGon=new JPanel(new FlowLayout(FlowLayout.CENTER,0,0));
    private final NutMenu hoSo;
    private final JLabel tenNhanVien=PhongCachLamSang.vanBan(" ",13,true);
    private final JLabel maVaVaiTro=PhongCachLamSang.vanBan(" ",11,false);
    private final JPanel thongTin=GiaoDienChung.doc();
    private final JLabel dauMuiTen=new JLabel(BieuTuongMenu.TUY_CHON);
    private final JScrollPane thanhCuon;
    private final String khoaCauHinh;
    private final JPopupMenu popup=new JPopupMenu();
    private final JLabel popupTen=PhongCachLamSang.vanBan(" ",14,true);
    private final JLabel popupVaiTro=PhongCachLamSang.vanBan(" ",12,false);
    private String vietTat;
    private boolean gon;

    SidebarPanel(NhanVien nv,Consumer<MucSidebar> mo,Runnable troGiup,Runnable gioiThieu,
            Runnable thongTinCaNhan,Runnable doiMatKhau,Runnable dangXuat){
        setLayout(new BorderLayout(0,10));setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,0,1,PhongCachLamSang.VIEN),
                BorderFactory.createEmptyBorder(12,12,12,12)));
        khoaCauHinh="thu-gon-"+nv.getMaNV();
        logoTen.setOpaque(false);dongThuGon.setOpaque(false);branding.setOpaque(false);
        var ten=GiaoDienChung.chu(AppInfo.ten(),22,true);ten.setForeground(PhongCachLamSang.XANH);
        tenUngDung.add(ten);
        var moTa=GiaoDienChung.chu("Quản lý nha khoa",11,false);moTa.setForeground(PhongCachLamSang.PHU);
        tenUngDung.add(moTa);
        vaiTro=GiaoDienChung.chu(nv.getChucVu().getTenHienThi(),12,true);
        vaiTro.setIcon(BieuTuongMenu.VAI_TRO);vaiTro.setForeground(MAU_ICON);vaiTro.setIconTextGap(8);
        vaiTro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0,PhongCachLamSang.CHIA),BorderFactory.createEmptyBorder(0,4,8,0)));
        thuGon.addActionListener(e->{datThuGon(!gon);ghiCauHinh();});
        thuGon.setPreferredSize(new Dimension(27,32));
        thuGon.setBorder(BorderFactory.createEmptyBorder());
        branding.add(vaiTro,BorderLayout.SOUTH);add(branding,BorderLayout.NORTH);

        var ds=GiaoDienChung.doc();
        String nhomTruoc="";
        for(var muc:MucSidebar.theoChucVu(nv.getChucVu())){
            String nhom=muc.tenNhom(nv.getChucVu());
            if(!nhom.equals(nhomTruoc)){themNhom(ds,nhom);nhomTruoc=nhom;}
            var nut=new NutMenu(muc.ten,muc.icon);
            nut.addActionListener(e->mo.accept(muc));cacMuc.put(muc,nut);themNut(ds,nut);
        }
        thanhCuon=PhongCachLichHen.cuonDoc(ds);
        thanhCuon.getVerticalScrollBar().setUnitIncrement(18);
        add(thanhCuon);

        var chan=GiaoDienChung.doc();
        themNhom(chan,"Hỗ trợ");
        themPhu(chan,"Trợ giúp",BieuTuongMenu.TRO_GIUP,troGiup);
        themPhu(chan,"Giới thiệu",BieuTuongMenu.GIOI_THIEU,gioiThieu);
        GiaoDienChung.them(chan,new JSeparator());
        maVaVaiTro.setForeground(PhongCachLamSang.PHU);
        thongTin.add(tenNhanVien);thongTin.add(Box.createVerticalStrut(3));thongTin.add(maVaVaiTro);
        dauMuiTen.setForeground(MAU_ICON);
        var avatar=new JLabel(new Icon(){
            public int getIconWidth(){return 38;}
            public int getIconHeight(){return 38;}
            public void paintIcon(Component c,Graphics g,int x,int y){
                var net=(Graphics2D)g.create();
                net.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                net.setColor(NEN_AVATAR);net.fillOval(x,y,38,38);net.setColor(PhongCachLamSang.XANH);
                net.setFont(GiaoDienChung.chu(" ",13,true).getFont());
                var fm=net.getFontMetrics();
                net.drawString(vietTat,x+(38-fm.stringWidth(vietTat))/2,y+(38-fm.getHeight())/2+fm.getAscent());
                net.dispose();
            }
        },SwingConstants.CENTER);
        hoSo=new NutMenu("",null){
            @Override public Dimension getPreferredSize(){
                var co=super.getPreferredSize();
                return new Dimension(0,Math.max(56,co.height));
            }
            @Override public Dimension getMaximumSize(){return new Dimension(Integer.MAX_VALUE,getPreferredSize().height);}
        };
        hoSo.setLayout(new BorderLayout(9,0));
        hoSo.add(avatar,BorderLayout.WEST);hoSo.add(thongTin);hoSo.add(dauMuiTen,BorderLayout.EAST);
        hoSo.addActionListener(e->moPopup());
        PhongCachLamSang.themSat(chan,hoSo);add(chan,BorderLayout.SOUTH);

        var nhan=GiaoDienChung.doc();nhan.setBorder(BorderFactory.createEmptyBorder(8,9,8,9));
        nhan.add(popupTen);nhan.add(popupVaiTro);
        popup.add(nhan);popup.addSeparator();
        themPopup("Thông tin cá nhân",BieuTuongMenu.CA_NHAN,thongTinCaNhan);
        themPopup("Đổi mật khẩu",BieuTuongMenu.KHOA,doiMatKhau);
        popup.addSeparator();themPopup("Đăng xuất",BieuTuongMenu.THOAT,dangXuat);
        capNhatNhanVien(nv);datThuGon(docCauHinh());
    }

    void capNhatNhanVien(NhanVien nv){
        String ma=nv.getMaNV()+" · "+nv.getChucVu().getTenHienThi();
        vietTat=chuVietTat(nv.getHoTen());
        PhongCachLamSang.dienVanBan(tenNhanVien,nv.getHoTen());
        PhongCachLamSang.dienVanBan(maVaVaiTro,ma);
        PhongCachLamSang.dienVanBan(popupTen,nv.getHoTen());
        PhongCachLamSang.dienVanBan(popupVaiTro,ma);
        hoSo.setToolTipText(nv.getHoTen()+" · "+ma);
        hoSo.getAccessibleContext().setAccessibleName("Tài khoản · "+nv.getHoTen()+" · "+ma);
        hoSo.revalidate();hoSo.repaint();
    }

    static String chuVietTat(String hoTen){
        return GiaoDienChung.chuVietTat(hoTen);
    }

    private void themNhom(JPanel p,String ten){
        var nhan=GiaoDienChung.chu(ten.toUpperCase(Locale.forLanguageTag("vi")),11,true);
        nhan.setForeground(PhongCachLamSang.PHU);
        nhan.setBorder(BorderFactory.createEmptyBorder(12,5,5,0));
        cacNhom.add(nhan);PhongCachLamSang.themSat(p,nhan);
    }

    private static void themNut(JPanel p,NutMenu nut){
        PhongCachLamSang.themSat(p,nut);
        p.add(Box.createVerticalStrut(4));
    }

    private void themPhu(JPanel p,String ten,BieuTuongMenu icon,Runnable lam){
        var nut=new NutMenu(ten,icon);nut.addActionListener(e->lam.run());
        nutPhu.add(nut);themNut(p,nut);
    }

    private void themPopup(String ten,Icon icon,Runnable chon){
        var muc=new JMenuItem(ten,icon);
        muc.setFont(GiaoDienChung.chu(" ",13,false).getFont());
        muc.setForeground("Đăng xuất".equals(ten)?PhongCachLamSang.DO:CHU_MENU);
        muc.putClientProperty("FlatLaf.style","selectionBackground:#EAF5F6;selectionForeground:#087E91;selectionArc:6");
        muc.addActionListener(e->chon.run());
        popup.add(muc);
    }

    private void moPopup(){
        if(popup.isVisible()){popup.setVisible(false);return;}
        popup.setPreferredSize(null);
        var co=popup.getPreferredSize();
        popup.setPreferredSize(new Dimension(Math.max(224,co.width),co.height));
        popup.show(hoSo,0,-co.height-5);
        MenuElement[] cacMucPopup=popup.getSubElements();
        if(cacMucPopup.length>0)
            MenuSelectionManager.defaultManager().setSelectedPath(new MenuElement[]{popup,cacMucPopup[0]});
    }

    void chon(MucSidebar muc){
        cacMuc.forEach((id,nut)->nut.setSelected(id==muc));
    }

    void capNhatChoDatLich(int so){
        var nut=cacMuc.get(MucSidebar.LICH_HEN);
        if(nut!=null)nut.datBadge(so,"yêu cầu đặt lịch chờ xử lý");
    }

    void capNhatChoThu(int so){
        var nut=cacMuc.get(MucSidebar.THU_NGAN);
        if(nut!=null)nut.datBadge(so,"khoản chờ thu");
    }

    void datThuGon(boolean thu){
        gon=thu;popup.setVisible(false);
        int viTri=thanhCuon.getVerticalScrollBar().getValue();
        setPreferredSize(new Dimension(gon?GON:RONG,0));
        cacNhom.forEach(l->l.setVisible(!gon));
        cacMuc.values().forEach(n->n.datGon(gon));nutPhu.forEach(n->n.datGon(gon));
        logoTen.removeAll();branding.remove(logoTen);branding.remove(dongThuGon);
        dongThuGon.removeAll();
        logoTen.add(logo,gon?BorderLayout.CENTER:BorderLayout.WEST);
        if(gon){
            dongThuGon.add(thuGon);branding.add(logoTen,BorderLayout.NORTH);branding.add(dongThuGon);
        }else{
            logoTen.add(tenUngDung);logoTen.add(thuGon,BorderLayout.EAST);branding.add(logoTen);
        }
        String tenNut=gon?"Mở rộng sidebar":"Thu gọn sidebar";
        thuGon.setIcon(gon?BieuTuongMenu.MO_RONG:BieuTuongMenu.THU_GON);
        thuGon.setToolTipText(tenNut);thuGon.getAccessibleContext().setAccessibleName(tenNut);
        vaiTro.setVisible(!gon);thongTin.setVisible(!gon);dauMuiTen.setVisible(!gon);
        hoSo.setBorder(BorderFactory.createEmptyBorder(6,gon?2:8,6,gon?2:8));
        revalidate();repaint();
        SwingUtilities.invokeLater(()->thanhCuon.getVerticalScrollBar().setValue(viTri));
    }

    private boolean docCauHinh(){
        try{return Preferences.userRoot().node("/iuh/se/nhom19/gui").getBoolean(khoaCauHinh,false);}
        catch(SecurityException|IllegalArgumentException|IllegalStateException e){return false;}
    }
    private void ghiCauHinh(){
        try{Preferences.userRoot().node("/iuh/se/nhom19/gui").putBoolean(khoaCauHinh,gon);}
        catch(SecurityException|IllegalArgumentException|IllegalStateException e){/* Duy trì lựa chọn trong phiên. */}
    }

    static class NutMenu extends JButton {
        private final String ten;
        private int badge;
        private String chuBadge="";
        private boolean gon;

        NutMenu(String ten,Icon icon){
            super(ten,icon);this.ten=ten;
            setIconTextGap(10);setHorizontalAlignment(SwingConstants.LEFT);
            setFont(GiaoDienChung.chu(" ",14,false).getFont());
            setContentAreaFilled(false);setOpaque(false);setRolloverEnabled(true);setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(0,9,0,9));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(ten.isBlank()?null:ten);getAccessibleContext().setAccessibleName(ten);
            getModel().addChangeListener(e->capNhatMau());
            capNhatMau();
        }

        @Override public Dimension getPreferredSize(){
            if(getLayout() instanceof BorderLayout){
                var d=getLayout().preferredLayoutSize(this);
                return new Dimension(d.width,Math.max(56,d.height));
            }
            var d=super.getPreferredSize();
            return new Dimension(d.width,42);
        }

        @Override public Dimension getMaximumSize(){return new Dimension(Integer.MAX_VALUE,42);}
        Color mauBieuTuong(){return isSelected()?PhongCachLamSang.XANH:getModel().isRollover()?PhongCachLamSang.CHU:MAU_ICON;}

        private void capNhatMau(){
            setForeground(isSelected()?PhongCachLamSang.XANH:getModel().isRollover()?PhongCachLamSang.CHU:CHU_MENU);
            setFont(getFont().deriveFont(isSelected()?Font.BOLD:Font.PLAIN));
            repaint();
        }

        void datGon(boolean thu){
            gon=thu;setText(thu?"":ten);
            setHorizontalAlignment(thu?SwingConstants.CENTER:SwingConstants.LEFT);
            datLe();
        }

        void datBadge(int so,String donVi){
            badge=Math.max(0,so);
            chuBadge=badge>99?"99+":Integer.toString(badge);
            datLe();
            String moTa=badge>0?ten+" · "+badge+" "+donVi:ten;
            setToolTipText(moTa);getAccessibleContext().setAccessibleName(moTa);
            repaint();
        }

        private void datLe(){
            setBorder(BorderFactory.createEmptyBorder(gon&&badge>0?6:0,9,0,!gon&&badge>0?36:9));
        }

        @Override protected void paintComponent(Graphics g){
            var net=(Graphics2D)g.create();
            net.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            if(isSelected()||getModel().isRollover()||getModel().isPressed()){
                net.setColor(isSelected()?PhongCachLamSang.XANH_NHAT:PhongCachLamSang.BANG);
                net.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
            }
            if(isSelected()){
                net.setColor(PhongCachLamSang.XANH);net.fillRoundRect(0,4,3,getHeight()-8,3,3);
            }
            if(isFocusOwner()){
                net.setColor(PhongCachLamSang.XANH);
                net.drawRoundRect(1,1,getWidth()-3,getHeight()-3,9,9);
            }
            super.paintComponent(g);
            if(badge>0){
                int cao=gon?17:19;
                net.setFont(getFont().deriveFont(Font.BOLD,gon?10f:11f));
                var fm=net.getFontMetrics();
                int rong=Math.max(cao,fm.stringWidth(chuBadge)+8);
                int x=getWidth()-rong-1,y=1;
                net.setColor(PhongCachLichHen.DO_THONG_BAO);
                net.fillRoundRect(x,y,rong,cao,cao,cao);
                net.setColor(Color.WHITE);
                net.drawString(chuBadge,x+(rong-fm.stringWidth(chuBadge))/2,y+(cao-fm.getHeight())/2+fm.getAscent());
            }
            net.dispose();
        }
    }
}
