package iuh.se.nhom19.gui.support.about;

import java.awt.*;
import javax.swing.*;
import iuh.se.nhom19.utils.config.AppInfo;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.support.help.TroGiupGUI;

public final class GioiThieuGUI extends JDialog {
    public GioiThieuGUI(Window chu){
        super(chu,"Giới thiệu ứng dụng",Dialog.ModalityType.DOCUMENT_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        var root=PhongCachLamSang.the(20);
        var noi=GiaoDienChung.doc();
        var dau=GiaoDienChung.doc();
        canGiua(dau,new JLabel(GiaoDienChung.logo(68)));
        canGiua(dau,GiaoDienChung.chu(AppInfo.ten(),28,true));
        canGiua(dau,GiaoDienChung.chu(AppInfo.moTa(),13,false));
        canGiua(dau,PhongCachLamSang.trangThai("Phiên bản "+AppInfo.phienBan()));
        PhongCachLamSang.themSat(noi,dau);
        noi.add(Box.createVerticalStrut(12));
        GiaoDienChung.them(noi,PhongCachLamSang.vanBan(
                "Hỗ trợ quản lý phòng khám từ đặt lịch, tiếp nhận đến điều trị và thanh toán.",13,false));
        muc(noi,"Đồ án Phát triển ứng dụng");
        GiaoDienChung.them(noi,PhongCachLamSang.vanBan("Trường Đại học Công nghiệp TP.HCM\n"+AppInfo.nhom(),13,false));
        muc(noi,"Thông tin kỹ thuật");
        var luoi=GiaoDienChung.luoiThongTin(118);
        GiaoDienChung.dongThongTin(luoi,"Nền tảng","Java 21 · Swing");
        GiaoDienChung.dongThongTin(luoi,"Giao diện","FlatLaf");
        GiaoDienChung.dongThongTin(luoi,"Cơ sở dữ liệu","SQL Server · JDBC");
        GiaoDienChung.dongThongTin(luoi,"Kiến trúc","GUI → BUS → DAO");
        GiaoDienChung.them(noi,luoi);
        var giayPhep=PhongCachLichHen.nutGon("Giấy phép thư viện",false);
        giayPhep.addActionListener(e->JOptionPane.showMessageDialog(this,
                "FlatLaf 3.7.2 và PDFBox 3.0.8 · Apache License 2.0\n"
                +"Microsoft JDBC Driver 13.6.0 và JSVG 2.0.0 · MIT\n"
                +"Inter · SIL Open Font License 1.1\n"
                +"Biểu tượng sidebar · Đồ họa vector của DentaFlow\n\n"
                +"Thông báo thư viện nằm trong JAR và giấy phép Inter đi kèm tài nguyên.",
                "Giấy phép thư viện",JOptionPane.INFORMATION_MESSAGE));
        root.add(PhongCachLichHen.cuonDoc(noi));
        var dong=PhongCachLichHen.nutGon("Đóng",true);dong.addActionListener(e->dispose());
        var footer=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));footer.setOpaque(false);
        footer.add(giayPhep);footer.add(dong);
        var banQuyen=GiaoDienChung.chu("© 2026 "+AppInfo.ten()+" · "+AppInfo.nhom(),11,false);
        banQuyen.setForeground(PhongCachLamSang.PHU);
        root.add(GiaoDienChung.hangHaiDau(banQuyen,footer),BorderLayout.SOUTH);
        setContentPane(root);
        TroGiupGUI.phim(getRootPane(),KeyStroke.getKeyStroke("ESCAPE"),"dongGioiThieu",this::dispose);
        TroGiupGUI.kichThuoc(this,470,570);
    }

    private static void canGiua(JPanel p,JComponent c){
        c.setAlignmentX(Component.CENTER_ALIGNMENT);p.add(c);p.add(Box.createVerticalStrut(5));
    }

    private static void muc(JPanel p,String ten){
        GiaoDienChung.them(p,new JSeparator());
        GiaoDienChung.them(p,GiaoDienChung.chu(ten,15,true));
    }
}
