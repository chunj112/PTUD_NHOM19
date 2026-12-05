package iuh.se.nhom19.gui.nhasi.donthuoc;

import java.awt.*;
import java.awt.print.PrinterJob;
import java.nio.file.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.printing.PDFPageable;
import org.apache.pdfbox.rendering.PDFRenderer;
import iuh.se.nhom19.bus.khambenh.DonThuocBUS;
import iuh.se.nhom19.utils.printing.InDonThuoc;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.support.help.TroGiupGUI;

final class XemTruocDonThuocDialog extends JDialog {
    private final DonThuocBUS bus;
    private final String phieuGoc;
    private final DonThuocBUS.ChungTu ct;
    private final Runnable sauPhatHanh;
    private final JPanel root=PhongCachLamSang.the(12);
    private final JLabel hinh=new JLabel("",SwingConstants.CENTER), bao=PhongCachLamSang.vanBan(" ",12,false);
    private final JLabel trang=new JLabel();
    private final JLabel tyLe=new JLabel("100%");
    private final JComboBox<String> kho=new JComboBox<>(new String[]{"A5 dọc","A4 dọc"});
    private final JButton xuat=PhongCachLichHen.nutGon("Xuất PDF",false), in=PhongCachLichHen.nutGon("In",true);
    private final JButton truoc=PhongCachLichHen.nutGon("Trang trước",false), sau=PhongCachLichHen.nutGon("Trang sau",false);
    private byte[] pdf;
    private String duLieuIn;
    private int chiSo=0, tongTrang, zoom=100;
    private boolean daPhatHanh;

    XemTruocDonThuocDialog(Component cha,DonThuocBUS bus,String phieuGoc,DonThuocBUS.ChungTu ct,Runnable sauPhatHanh){
        super(SwingUtilities.getWindowAncestor(cha),"Xem trước đơn thuốc",Dialog.ModalityType.APPLICATION_MODAL);
        TroGiupGUI.ganF1(this,"prescription");
        this.bus=bus;this.phieuGoc=phieuGoc;this.ct=ct;this.sauPhatHanh=sauPhatHanh;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        daPhatHanh=ct.don().lucPhatHanh()!=null;
        var nho=PhongCachLichHen.nutGon("Thu nhỏ",false);var to=PhongCachLichHen.nutGon("Phóng to",false);
        var thanh=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));thanh.setOpaque(false);
        for(var c:new Component[]{new JLabel("Khổ giấy"),kho,truoc,trang,sau,nho,tyLe,to})thanh.add(c);
        root.add(thanh,BorderLayout.NORTH);
        var cuon=new JScrollPane(hinh);cuon.getViewport().setBackground(PhongCachLamSang.BANG);root.add(cuon);
        var dong=PhongCachLichHen.nutGon("Đóng",false);
        root.add(GiaoDienChung.hangHaiDau(bao,GiaoDienChung.hang(dong,xuat,in)),BorderLayout.SOUTH);
        dong.addActionListener(e->dispose());xuat.addActionListener(e->xuat());in.addActionListener(e->in());
        kho.addActionListener(e->{pdf=null;chiSo=0;ve();});
        truoc.addActionListener(e->{if(chiSo>0){chiSo--;ve();}});
        sau.addActionListener(e->{if(chiSo+1<tongTrang){chiSo++;ve();}});
        nho.addActionListener(e->{zoom=Math.max(50,zoom-25);ve();});
        to.addActionListener(e->{zoom=Math.min(200,zoom+25);ve();});
        setContentPane(root);
        Rectangle man=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(840,man.width-30),Math.min(715,man.height-40));setLocationRelativeTo(cha);
        ve();
    }

    private void ve() {
        boolean a4=kho.getSelectedIndex()==1;int i=chiSo,z=zoom;byte[] cu=pdf;
        String banChup=duLieuIn;
        record Anh(byte[] pdf,java.awt.image.BufferedImage hinh,int soTrang,String benTrong){}
        xuat.setEnabled(false);in.setEnabled(false);truoc.setEnabled(false);sau.setEnabled(false);
        TacVuGUI.chay(root,bao,()->{
            String p=banChup!=null?banChup:ct.don().duLieuPhatHanh()!=null?ct.don().duLieuPhatHanh():InDonThuoc.luuThongTinIn(ct,InDonThuoc.cauHinh());
            byte[] b=cu!=null?cu:InDonThuoc.tao(ct,p,a4);
            try(var d=Loader.loadPDF(b)){return new Anh(b,new PDFRenderer(d).renderImage(i,z/100f),d.getNumberOfPages(),p);}
        },a->{
            pdf=a.pdf();duLieuIn=a.benTrong();tongTrang=a.soTrang();hinh.setIcon(new ImageIcon(a.hinh()));
            trang.setText((i+1)+"/"+tongTrang);tyLe.setText(z+"%");
            xuat.setEnabled(true);in.setEnabled(true);truoc.setEnabled(i>0);sau.setEnabled(i+1<tongTrang);
        });
    }

    private boolean xacNhanPhatHanh() {
        return daPhatHanh||JOptionPane.showConfirmDialog(this,
                "In hoặc xuất bản này sẽ khóa nội dung đơn thuốc. Tiếp tục?",
                "Phát hành đơn thuốc",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }

    private void xuat() {
        if(pdf==null)return;
        var chon=new JFileChooser();chon.setFileFilter(new FileNameExtensionFilter("Tập tin PDF","pdf"));
        chon.setSelectedFile(new java.io.File(ct.don().maHienThi()+".pdf"));
        if(chon.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        Path dich=chon.getSelectedFile().toPath();
        if(!dich.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf"))
            dich=dich.resolveSibling(dich.getFileName()+".pdf");
        if(Files.exists(dich)&&JOptionPane.showConfirmDialog(this,"Ghi đè tập tin đã có?","Xuất PDF",
                JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        if(!xacNhanPhatHanh())return;
        Path tep=dich;byte[] noiDung=pdf;
        phatHanh(()->InDonThuoc.xuat(noiDung,tep),"Đã xuất đơn thuốc.");
    }

    private void in() {
        if(pdf==null)return;
        var job=PrinterJob.getPrinterJob();
        byte[] noiDung=pdf;
        try(var d=Loader.loadPDF(noiDung)){
            job.setPageable(new PDFPageable(d));
            if(!job.printDialog()||!xacNhanPhatHanh())return;
        } catch(Exception e){bao.setText("Không mở được hộp thoại in.");return;}
        phatHanh(()->{try(var d=Loader.loadPDF(noiDung)){job.setPageable(new PDFPageable(d));job.print();}},"Đã gửi đơn thuốc đến máy in.");
    }

    @FunctionalInterface private interface GhiBanIn {void ghi() throws Exception;}
    private void phatHanh(GhiBanIn ghi,String thanhCong) {
        boolean canBao=!daPhatHanh;
        String banChup=duLieuIn;
        TacVuGUI.chay(root,bao,()->{
            bus.phatHanh(phieuGoc,ct.don(),banChup);
            return true;
        },ok->{
            daPhatHanh=true;if(canBao)sauPhatHanh.run();
            TacVuGUI.chay(root,bao,()->{ghi.ghi();return true;},x->{
                bao.setForeground(PhongCachLamSang.TOT);bao.setText(thanhCong);
            });
        });
    }
}
