package iuh.se.nhom19.gui.common.navigation;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.*;
import javax.swing.*;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;
import iuh.se.nhom19.entity.enums.ChucVu;
import static iuh.se.nhom19.gui.letan.lichhen.KiemThuRedesignLichHen.*;
import iuh.se.nhom19.gui.auth.DangNhapGUI;
import iuh.se.nhom19.gui.canhan.taikhoan.TaiKhoanCaNhanGUI;
import iuh.se.nhom19.gui.canhan.taikhoan.DoiMatKhauDialog;
import iuh.se.nhom19.bus.taikhoan.TaiKhoanCaNhanBUS;
import java.util.function.Consumer;
import iuh.se.nhom19.gui.common.layout.ManHinhGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.support.help.TroGiupGUI;
import iuh.se.nhom19.utils.config.AppInfo;
import iuh.se.nhom19.utils.security.MatKhau;
import iuh.se.nhom19.utils.security.PhienDangNhap;

public final class KiemThuSidebar {
    private static final class TrangNhap extends ManHinhGUI {
        final JTextField banNhap=new JTextField("Bản nháp giữ nguyên");
        boolean choRoi;
        TrangNhap(){super("Kiểm thử bản nháp");dong("Thông tin thử",banNhap);}
        @Override public boolean coTheRoiTrang(){return choRoi;}
    }

    public static JComponent taoSidebarThu(NhanVien nv) {
        return new SidebarPanel(nv,x->{},()->{},()->{},()->{},()->{},()->{});
    }

    public static void datThuGonThu(JComponent sidebar,boolean gon) {
        ((SidebarPanel)sidebar).datThuGon(gon);
    }

    public static void main(String[] args)throws Exception{
        System.setOut(new java.io.PrintStream(System.out,true,java.nio.charset.StandardCharsets.UTF_8));
        boolean nativeUI=Arrays.asList(args).contains("--native");
        java.nio.file.Files.createDirectories(OUT);
        edt(()->{GiaoDienChung.caiDat();return null;});
        kiemTraMatKhau();
        for(var role:ChucVu.values())kiemTraRole(role,nativeUI);
        System.out.println("HOÀN TẤT kiểm tra sidebar và trợ giúp");
    }

    private static boolean coBadgeDo(JButton nut){
        var anh=new java.awt.image.BufferedImage(nut.getWidth(),nut.getHeight(),java.awt.image.BufferedImage.TYPE_INT_RGB);
        var g=anh.createGraphics();
        nut.paint(g);
        g.dispose();
        return anh.getRGB(nut.getWidth()-4,9)==iuh.se.nhom19.gui.common.theme.PhongCachLichHen.DO_THONG_BAO.getRGB();
    }

    private static void kiemTraMatKhau(){
        String mk="mat-khau-kiem-thu-123";
        String a=MatKhau.bam(mk),b=MatKhau.bam(mk);
        ok(!mk.equals(a)&&!a.equals(b)&&a.length()<255,"Bản băm dùng muối riêng và vừa cột đã có");
        ok(MatKhau.khop(mk,a)&&!MatKhau.khop("sai",a),"Kiểm tra mật khẩu đã băm");
        ok(MatKhau.khop(mk,mk)&&!MatKhau.khop("SAI",mk),"Mật khẩu legacy dùng được cho đến khi thay");
        ok(!MatKhau.khop(mk,"$df-pbkdf2-sha256$bad"),"Bản băm lỗi bị từ chối");
    }

    private static void kiemTraRole(ChucVu role,boolean nativeUI)throws Exception{
        var nv=new NhanVien();
        nv.setMaNV("NV-FIXTURE-"+role.ordinal());nv.setHoTen("Nguyễn Thị Kim Anh Kiểm Thử");nv.setChucVu(role);
        nv.setTrangThaiLamViec(true);
        var phien=new PhienDangNhap();
        phien.batDau(new TaiKhoan("TK-FIXTURE",nv.getMaNV(),null,true,nv));
        var trang=edt(TrangNhap::new);
        var cuaSo=nativeUI?edt(()->new JFrame("DentaFlow - kiểm thử")):null;
        var khung=edt(()->new KhungChinhGUI(cuaSo,phien,trang));
        var side=(SidebarPanel)get(khung,"sidebar");
        @SuppressWarnings("unchecked")
        var cacMuc=(EnumMap<MucSidebar,SidebarPanel.NutMenu>)get(side,"cacMuc");
        var mucTheoThuTu=children(side).stream().filter(cacMuc::containsValue)
                .map(c->cacMuc.entrySet().stream().filter(e->e.getValue()==c).findFirst().orElseThrow().getKey()).toList();
        ok(mucTheoThuTu.equals(MucSidebar.theoChucVu(role)),"Thứ tự menu hiển thị theo chức vụ "+role);
        ok(cacMuc.size()==switch(role){case NHAN_VIEN_QUAN_LY->7;case LE_TAN->5;case NHA_SI->4;case Y_TA->3;},
                "Đúng số mục theo vai trò "+role);
        ok(mucTheoThuTu.contains(MucSidebar.THUOC)==(role==ChucVu.NHAN_VIEN_QUAN_LY)
                &&mucTheoThuTu.contains(MucSidebar.KHAM_BENH)==(role==ChucVu.NHA_SI)
                &&mucTheoThuTu.contains(MucSidebar.THU_NGAN)==(role==ChucVu.LE_TAN),
                "Không có mục ngoài quyền "+role);
        double dpi=nativeUI?GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .getDefaultConfiguration().getDefaultTransform().getScaleX():1.0;
        try{
            if(nativeUI)edt(()->{cuaSo.setContentPane(khung);cuaSo.setSize(1020,620);cuaSo.setLocationRelativeTo(null);
                cuaSo.setVisible(true);return null;});
            for(int[] co:new int[][]{{1366,768},{1600,900},{1920,1080}}){
                edt(()->{
                    khung.setSize((int)(co[0]/dpi),(int)(co[1]/dpi));
                    for(boolean gon:new boolean[]{false,true}){
                        side.datThuGon(gon);layout(khung);layout(khung);
                        ok(side.getWidth()==(gon?68:248)&&cacMuc.values().stream().allMatch(n->n.getIcon()!=null
                                        &&n.getWidth()>=20&&n.getHeight()==42&&n.getToolTipText()!=null
                                        &&(gon?n.getText().isEmpty():!n.getText().isEmpty())),
                                role+" Sidebar "+(gon?"thu gọn ":"mở rộng ")+co[0]+"×"+co[1]);
                        var cuon=(JScrollPane)get(side,"thanhCuon");
                        var hoSo=(JButton)get(side,"hoSo");
                        Point p=SwingUtilities.convertPoint(hoSo,0,0,side);
                        ok(cuon.getHeight()>0&&!cuon.getHorizontalScrollBar().isVisible()
                                &&p.y+hoSo.getHeight()<=side.getHeight()&&hoSo.getHeight()>=56,
                                "Hỗ trợ và tài khoản nằm trong chiều cao khả dụng");
                    }
                    return null;
                });
            }
            edt(()->{
                side.datThuGon(false);
                var trangKhac=MucSidebar.theoChucVu(role).get(1);
                cacMuc.get(trangKhac).doClick(0);
                ok(cacMuc.get(MucSidebar.DASHBOARD).isSelected()&&!cacMuc.get(trangKhac).isSelected(),
                        "Điều hướng bị chặn giữ selected cũ");
                ok(trang.banNhap.getText().equals("Bản nháp giữ nguyên"),"Thu gọn và mở rộng giữ bản nháp");
                ok(SidebarPanel.chuVietTat(nv.getHoTen()).equals("KT"),"Avatar dùng tên nhân viên");
                if(role==ChucVu.LE_TAN){
                    ok(cacMuc.get(MucSidebar.LICH_HEN).getText().equals("Tiếp nhận & Lịch hẹn"),
                            "Lễ tân có một mục Tiếp nhận & Lịch hẹn");
                    side.capNhatChoDatLich(120);
                    side.capNhatChoThu(3);
                    var lich=cacMuc.get(MucSidebar.LICH_HEN);
                    var thu=cacMuc.get(MucSidebar.THU_NGAN);
                    ok(lich.getToolTipText().contains("120")&&"99+".equals(get(lich,"chuBadge")),
                            "Badge lịch hẹn ghi 99+ và tooltip giữ số thật");
                    ok(thu.getToolTipText().contains("3 khoản chờ thu"),"Badge thu ngân mô tả đúng số khoản chờ thu");
                    ok(coBadgeDo(lich)&&coBadgeDo(thu),"Cả hai huy hiệu đỏ nằm ở góc trên bên phải");
                    side.datThuGon(true);
                    layout(khung);layout(khung);
                    ok(coBadgeDo(lich)&&coBadgeDo(thu),"Sidebar thu gọn vẫn hiện cả hai huy hiệu đỏ");
                    side.datThuGon(false);
                    side.capNhatChoDatLich(2);
                }
                return null;
            });
            render(side,248,620,"sidebar-"+role.name().toLowerCase(Locale.ROOT)+".png");
            if(role==ChucVu.NHA_SI){
                edt(()->{side.datThuGon(true);return null;});
                render(side,68,620,"sidebar-thu-gon.png");
                edt(()->{side.datThuGon(false);return null;});
            }
            if(role==ChucVu.LE_TAN)edt(()->{
                side.capNhatChoDatLich(0);
                side.capNhatChoThu(0);
                var nut=cacMuc.get(MucSidebar.THU_NGAN);
                ok(!coBadgeDo(nut)&&"Thu ngân".equals(nut.getToolTipText()),"Badge thu ngân tự ẩn khi còn 0 khoản");
                return null;
            });
            kiemTraProfile(role,phien,nv,side,nativeUI,cuaSo);
            if(nativeUI)kiemTraCuaSo(role,cuaSo,khung,side,phien,trang);
        }finally{
            if(cuaSo!=null)edt(()->{cuaSo.dispose();return null;});
        }
    }

    private static void kiemTraProfile(ChucVu role,PhienDangNhap phien,NhanVien nv,SidebarPanel side,
            boolean nativeUI,JFrame cuaSo)throws Exception{
        var luu=new java.util.concurrent.atomic.AtomicInteger();
        var bus=new TaiKhoanCaNhanBUS(phien){
            @Override public NhanVien layThongTin(){return nv;}
            @Override public void luu(NhanVien moi){
                if(luu.getAndIncrement()==0)throw new IllegalArgumentException("Lỗi lưu giả lập");
            }
            @Override public void doiMatKhau(String cu,String moi,String nhapLai){
                throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
            }
        };
        var profile=edt(()->taoThu(TaiKhoanCaNhanGUI.class,
                new Class<?>[]{PhienDangNhap.class,TaiKhoanCaNhanBUS.class,Consumer.class},
                phien,bus,(Consumer<NhanVien>)side::capNhatNhanVien));
        waitFor(()->button(profile,"sua").isEnabled());
        edt(()->{
            ok(children(profile).stream().noneMatch(JTable.class::isInstance),
                    role+" Profile hiển thị người đang đăng nhập và không có bảng một dòng");
            ok(children(profile).stream().filter(JLabel.class::isInstance).map(JLabel.class::cast)
                    .anyMatch(l->"KT".equals(l.getText())),role+" Profile dùng chữ viết tắt cùng Sidebar");
            return null;
        });
        if(role==ChucVu.LE_TAN)render(profile,1050,620,"profile-view.png");
        edt(()->{button(profile,"sua").doClick(0);return null;});
        if(role==ChucVu.LE_TAN)render(profile,1050,620,"profile-edit.png");
        edt(()->{
            text(profile,"ten").setText("Tên hồ sơ mới");
            nutTheoTen(profile,"Lưu thông tin").doClick(0);
            return null;
        });
        waitFor(()->"Lỗi lưu giả lập".equals(((JLabel)get(profile,"bao")).getText()));
        edt(()->{
            ok(text(profile,"ten").getText().equals("Tên hồ sơ mới"),role+" Lỗi lưu giữ nội dung đã nhập");
            nutTheoTen(profile,"Lưu thông tin").doClick(0);
            return null;
        });
        waitFor(()->!Boolean.TRUE.equals(get(profile,"dangSua")));
        edt(()->{
            ok(((JButton)get(side,"hoSo")).getToolTipText().contains("Tên hồ sơ mới"),
                    role+" Lưu cập nhật tên Sidebar và hồ sơ về chế độ xem");
            return null;
        });
        if(nativeUI&&role==ChucVu.LE_TAN){
            var mk=edt(()->taoThu(DoiMatKhauDialog.class,new Class<?>[]{Window.class,TaiKhoanCaNhanBUS.class},cuaSo,bus));
            try{
                edt(()->{
                    var o=(JPasswordField)get(mk,"cu");
                    ok(o.echoCharIsSet(),"Mật khẩu ẩn mặc định");
                    var mat=children(mk).stream().filter(c->c instanceof JButton b&&b.getIcon()==BieuTuongMenu.MAT)
                            .map(JButton.class::cast).findFirst().orElseThrow();
                    mat.doClick(0);
                    ok(!o.echoCharIsSet(),"Hiện mật khẩu theo từng trường");
                    mat.doClick(0);
                    ok(o.echoCharIsSet(),"Ẩn lại mật khẩu theo từng trường");
                    nutTheoTen(mk,"Đổi mật khẩu").doClick(0);
                    return null;
                });
                waitFor(()->children(mk).stream().anyMatch(c->c instanceof JLabel l&&"Mật khẩu hiện tại không đúng.".equals(l.getText())));
                render(mk.getContentPane(),450,382,"profile-password.png");
                edt(()->{
                    text(mk,"cu").setText("fixture");
                    nutTheoTen(mk,"Hủy").doClick(0);
                    ok(text(mk,"cu").getDocument().getLength()==0,"Hủy xóa nội dung trường mật khẩu");
                    return null;
                });
            }finally{edt(()->{mk.dispose();return null;});}
        }
    }

    private static void kiemTraCuaSo(ChucVu role,JFrame cuaSo,KhungChinhGUI khung,SidebarPanel side,
            PhienDangNhap phien,TrangNhap trang)throws Exception{
        SwingUtilities.invokeLater(()->khung.getActionMap().get("troGiup").actionPerformed(new ActionEvent(khung,0,"F1")));
        waitFor(()->cuaSoTraCuu("Trung tâm trợ giúp")!=null);
        var help=edt(()->cuaSoTraCuu("Trung tâm trợ giúp"));
        try{
            edt(()->{
                var bai=(JEditorPane)get(help,"bai");
                var tim=(JTextField)get(help,"tim");
                ok(noiDung(bai).contains("Bắt đầu sử dụng"),"F1 mở đúng ngữ cảnh Dashboard");
                tim.setText("Tai khoan ca nhan");
                ok(((JList<?>)get(help,"danhSach")).getModel().getSize()>0,"Help tìm tiếng Việt không dấu");
                tim.setText("khongcoabcd");
                ok(noiDung(bai).contains("Không tìm thấy hướng dẫn phù hợp"),"Không có kết quả hiển thị rõ ràng");
                if(role!=ChucVu.NHAN_VIEN_QUAN_LY){
                    tim.setText("Bao cao thong ke");
                    ok(((JList<?>)get(help,"danhSach")).getModel().getSize()==0,"Help lọc chủ đề theo phiên");
                }
                tim.setText("");
                khung.moTroGiup(cuaSo,"account");
                ok(cuaSoTraCuu("Trung tâm trợ giúp")==help&&noiDung(bai).contains("Tài khoản cá nhân"),
                        "Cửa sổ Help mở sẵn được tái sử dụng theo chủ đề mới");
                return null;
            });
            if(role==ChucVu.NHA_SI)render(help.getContentPane(),help.getContentPane().getWidth(),
                    help.getContentPane().getHeight(),"sidebar-tro-giup.png");
        }finally{edt(()->{help.dispose();return null;});}

        SwingUtilities.invokeLater(()->nut(side,"Giới thiệu").doClick(0));
        waitFor(()->cuaSoTraCuu("Giới thiệu ứng dụng")!=null);
        var about=edt(()->cuaSoTraCuu("Giới thiệu ứng dụng"));
        try{
            edt(()->{
                ok(children(about).stream().anyMatch(c->c instanceof JLabel l&&l.getText()!=null&&l.getText().contains(AppInfo.phienBan()))
                        &&children(about).stream().anyMatch(c->c instanceof JLabel l&&l.getIcon() instanceof ImageIcon i&&i.getIconWidth()==68),
                        "Giới thiệu dùng phiên bản cấu hình và logo hiện tại");
                ok(trang.banNhap.getText().equals("Bản nháp giữ nguyên"),"Help và About giữ nguyên bản nháp");
                return null;
            });
            if(role==ChucVu.NHA_SI)render(about.getContentPane(),about.getContentPane().getWidth(),
                    about.getContentPane().getHeight(),"sidebar-gioi-thieu.png");
        }finally{edt(()->{about.dispose();return null;});}

        var popup=(JPopupMenu)get(side,"popup");
        var hoSo=(JButton)get(side,"hoSo");
        edt(()->{hoSo.doClick(0);return null;});
        waitFor(popup::isShowing);
        try{
            edt(()->{
                ok(popup.getLocationOnScreen().y<hoSo.getLocationOnScreen().y,"Popup tài khoản mở phía trên avatar");
                ok(Arrays.stream(popup.getComponents()).filter(JMenuItem.class::isInstance).count()==3,
                        "Popup có hồ sơ, đổi mật khẩu và đăng xuất");
                return null;
            });
            if(role==ChucVu.NHA_SI)render(popup,popup.getWidth(),popup.getHeight(),"sidebar-tai-khoan.png");
        }finally{edt(()->{popup.setVisible(false);return null;});}
        edt(()->{side.datThuGon(true);hoSo.doClick(0);return null;});
        waitFor(popup::isShowing);
        edt(()->{popup.setVisible(false);side.datThuGon(false);return null;});

        SwingUtilities.invokeLater(()->mucPopup(popup,"Đăng xuất").doClick(0));
        waitFor(()->cuaSoTraCuu("Đăng xuất")!=null);
        edt(()->{cuaSoTraCuu("Đăng xuất").dispose();return null;});
        ok(phien.daDangNhap(),"Hủy đăng xuất giữ phiên");

        if(role==ChucVu.NHA_SI){
            var modal=edt(()->{
                var d=new JDialog(cuaSo,"Fixture toa thuốc",Dialog.ModalityType.DOCUMENT_MODAL);
                var nhap=new JTextField("Thuốc đang nhập");d.add(nhap);d.setSize(450,160);d.setLocationRelativeTo(cuaSo);
                TroGiupGUI.ganF1(d,"prescription");return d;
            });
            SwingUtilities.invokeLater(()->modal.setVisible(true));waitFor(modal::isShowing);
            try{
                SwingUtilities.invokeLater(()->modal.getRootPane().getActionMap().get("troGiupTheoModal")
                        .actionPerformed(new ActionEvent(modal,0,"F1")));
                waitFor(()->cuaSoTraCuu("Trung tâm trợ giúp")!=null);
                edt(()->{
                    var mo=cuaSoTraCuu("Trung tâm trợ giúp");
                    ok(mo.getOwner()==modal&&noiDung((JEditorPane)get(mo,"bai")).contains("Kê và in đơn thuốc"),
                            "F1 trong modal dùng đúng owner và chủ đề kê đơn");
                    mo.dispose();return null;
                });
            }finally{edt(()->{modal.dispose();return null;});}
        }
        SwingUtilities.invokeLater(()->mucPopup(popup,"Đăng xuất").doClick(0));
        waitFor(()->cuaSoTraCuu("Đăng xuất")!=null);
        edt(()->{chonDangXuat();return null;});
        waitFor(()->cuaSoTraCuu("Đăng xuất")==null);
        edt(()->{
            ok(phien.daDangNhap()&&cuaSo.getContentPane()==khung&&trang.banNhap.getText().equals("Bản nháp giữ nguyên"),
                    "Xác nhận đăng xuất vẫn tôn trọng màn hình chưa cho rời bản nháp");
            trang.choRoi=true;
            return null;
        });
        SwingUtilities.invokeLater(()->mucPopup(popup,"Đăng xuất").doClick(0));
        waitFor(()->cuaSoTraCuu("Đăng xuất")!=null);
        edt(()->{chonDangXuat();return null;});
        waitFor(()->cuaSo.getContentPane() instanceof DangNhapGUI);
        ok(!phien.daDangNhap(),"Đăng xuất kết thúc phiên và trở về màn đăng nhập");
    }

    private static void chonDangXuat(){
        var d=cuaSoTraCuu("Đăng xuất");
        var luaChon=children(d).stream().filter(JOptionPane.class::isInstance).map(JOptionPane.class::cast)
                .findFirst().orElseThrow();
        luaChon.setValue(JOptionPane.YES_OPTION);
    }

    private static String noiDung(JEditorPane bai)throws javax.swing.text.BadLocationException{
        return bai.getDocument().getText(0,bai.getDocument().getLength());
    }
    private static JDialog cuaSoTraCuu(String ten){
        return Arrays.stream(Window.getWindows()).filter(w->w instanceof JDialog d&&d.isShowing()&&ten.equals(d.getTitle()))
                .map(JDialog.class::cast).findFirst().orElse(null);
    }
    private static JButton nut(Component goc,String ten){
        return children(goc).stream().filter(c->c instanceof JButton b&&ten.equals(b.getText()))
                .map(JButton.class::cast).findFirst().orElseThrow();
    }
    private static JMenuItem mucPopup(JPopupMenu popup,String ten){
        return Arrays.stream(popup.getComponents()).filter(c->c instanceof JMenuItem m&&ten.equals(m.getText()))
                .map(JMenuItem.class::cast).findFirst().orElseThrow();
    }
}
