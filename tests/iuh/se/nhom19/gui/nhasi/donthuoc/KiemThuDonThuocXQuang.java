package iuh.se.nhom19.gui.nhasi.donthuoc;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.danhmuc.Thuoc;
import iuh.se.nhom19.entity.hosobenhan.AnhXQuang;
import iuh.se.nhom19.entity.khambenh.ChiTietDonThuoc;
import iuh.se.nhom19.entity.khambenh.DonThuoc;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.nhansu.PhongKham;
import iuh.se.nhom19.bus.danhmuc.ThuocBUS;
import iuh.se.nhom19.bus.hosobenhan.AnhXQuangBUS;
import iuh.se.nhom19.bus.khambenh.DonThuocBUS;
import iuh.se.nhom19.gui.letan.lichhen.KiemThuRedesignLichHen;
import iuh.se.nhom19.gui.nhasi.xquang.XQuangPanel;
import iuh.se.nhom19.utils.image.DocAnhXQuang;
import iuh.se.nhom19.utils.printing.InDonThuoc;

public final class KiemThuDonThuocXQuang {
    private static int dat;
    @FunctionalInterface private interface PhepThu {void chay() throws Exception;}
    private static void ok(boolean kq,String ten) {
        if(!kq)throw new AssertionError(ten);
        System.out.println("PASS "+(++dat)+" "+ten);
    }
    private static void tuChoi(PhepThu p,String ten) throws Exception {
        boolean sai=false;
        try{p.chay();}catch(IOException|IllegalArgumentException e){sai=true;}
        ok(sai,ten);
    }

    public static void main(String[] args) throws Exception {
        var dong=new ChiTietDonThuoc(42,"Thuốc thử nghiệm","200 mg","Viên",1,null,"Chỉ định giả lập.");
        ok(DonThuocBUS.kiemTraDong(dong).soNgay()==null,"Số ngày là tùy chọn");
        tuChoi(()->DonThuocBUS.kiemTraDong(new ChiTietDonThuoc(42,"Thử","5 mg","Viên",0,null,"Nháp")),"Chặn số lượng 0");
        tuChoi(()->DonThuocBUS.kiemTraDong(new ChiTietDonThuoc(42,"Thử","5 mg","Viên",1,0,"Nháp")),"Chặn số ngày 0");
        tuChoi(()->DonThuocBUS.kiemTraDong(new ChiTietDonThuoc(42,"Thử","5 mg","Viên",1,null," ")),"Chặn dòng thiếu hướng dẫn");
        ok(dong.voiDanhMuc(new Thuoc(42,"Mới","","300 mg",Thuoc.DonVi.VIEN,"",true)).hamLuong().equals("300 mg")
                &&dong.hamLuong().equals("200 mg"),"Snapshot cũ độc lập danh mục");
        var p=new PhieuKham();p.setMaPhieuKham("PK-MAU");
        var bn=new BenhNhan();
        bn.setMaBN("BN-MAU");bn.setHoTen("Nguyễn Văn Thử");bn.setNgaySinh(LocalDate.of(1998,11,12));
        bn.setDiaChi("Địa chỉ kiểm thử");bn.setSoDienThoai("0000000000");
        p.setBenhNhan(bn);p.setChanDoan("Chẩn đoán minh họa đầy đủ dấu. ".repeat(16));
        var dongIn=new ArrayList<ChiTietDonThuoc>();
        for(int i=1;i<=29;i++)
            dongIn.add(new ChiTietDonThuoc(42,"Tên thuốc dài để kiểm thử xuống dòng MỤC-"+i,"200 mg","Viên",i,2,
                    "Hướng dẫn giả lập để kiểm tra khả năng phân trang khi nội dung kê đơn dài. ".repeat(3)));
        var ngay=LocalDateTime.of(2026,12,5,8,30);
        var ct=new DonThuocBUS.ChungTu(p,new DonThuoc(1,"PK-MAU","NV-MAU","Trần Nha Sĩ",ngay,"Lời dặn cuối đơn.".repeat(12),1,null,false,dongIn,null));
        var pk=InDonThuoc.cauHinh();ok(pk.dayDu(),"Thông tin phòng khám đọc từ resource");
        String banChup=InDonThuoc.luuThongTinIn(ct,pk);
        ok(banChup.equals(InDonThuoc.luuThongTinIn(ct,pk)),"Thông tin phát hành có thể đối chiếu trước khi lưu");
        var a5=InDonThuoc.tao(ct,banChup,false);
        var out=Path.of("build-kiem-tra/chung-tu");Files.createDirectories(out);
        InDonThuoc.xuat(a5,out.resolve("don-thuoc-minh-hoa-a5.pdf"));
        try(var pdf=Loader.loadPDF(a5)){
            ok(pdf.getNumberOfPages()>1&&Math.abs(pdf.getPage(0).getMediaBox().getWidth()-419.53)<2,"A5 có phân trang");
            String text=new PDFTextStripper().getText(pdf);
            ok(text.contains("ĐƠN THUỐC")&&text.contains("Nguyễn Văn Thử")&&text.contains("05/12/2026")&&text.contains("MỤC-29"),
                    "Tiếng Việt, ngày kê gốc và dòng cuối còn đủ trong PDF");
            ok(text.contains("Trang "+pdf.getNumberOfPages()+"/"+pdf.getNumberOfPages()),"Có số trang");
            for(int i=0;i<pdf.getNumberOfPages();i++)ImageIO.write(new PDFRenderer(pdf).renderImage(i),"png",
                    out.resolve("don-thuoc-a5-"+(i+1)+".png").toFile());
        }
        try(var pdf=Loader.loadPDF(InDonThuoc.tao(ct,pk,true))){
            ok(pdf.getPage(0).getMediaBox().getWidth()>590&&new PDFTextStripper().getText(pdf).contains("MỤC-29"),"A4 có đầy đủ dòng thuốc");
        }
        tuChoi(()->InDonThuoc.tao(ct,new InDonThuoc.PhongKham("","",""),false),"Thiếu cấu hình thì chặn tạo chứng từ");
        bn.setHoTen("Tên đã đổi");
        try(var pdf=Loader.loadPDF(InDonThuoc.tao(ct,banChup,true))){
            var text=new PDFTextStripper().getText(pdf);
            ok(text.contains("Nguyễn Văn Thử")&&!text.contains("Tên đã đổi"),"In lại dùng thông tin đã chụp tại phát hành");
        }
        var anh=new BufferedImage(640,240,BufferedImage.TYPE_INT_RGB);
        for(String dinhDang:List.of("jpg","jpeg","png")){
            var bytes=new ByteArrayOutputStream();ImageIO.write(anh,dinhDang,bytes);
            var tep=DocAnhXQuang.kiemTra("mau."+dinhDang,bytes.toByteArray());
            ok(Arrays.equals(tep.goc(),bytes.toByteArray())&&DocAnhXQuang.giaiMa(tep.anhNho()).getWidth()==260,
                    "Ảnh "+dinhDang+" giữ nguyên binary và thumbnail riêng");
        }
        tuChoi(()->DocAnhXQuang.kiemTra("sai.png",new byte[]{1,2,3}),"Từ chối ảnh sai định dạng thực");
        tuChoi(()->DocAnhXQuang.kiemTra("to.jpg",new byte[DocAnhXQuang.TOI_DA_BYTE+1]),"Từ chối ảnh vượt 10 MB");
        var to=new BufferedImage(4100,4000,BufferedImage.TYPE_BYTE_GRAY);
        var bytes=new ByteArrayOutputStream();ImageIO.write(to,"png",bytes);to.flush();
        tuChoi(()->DocAnhXQuang.kiemTra("qua-nhieu-pixel.png",bytes.toByteArray()),"Từ chối ảnh vượt giới hạn pixel");
        var phamVi=AnhXQuangBUS.kiemTraMoTa(new AnhXQuang.MoTa("Mẫu",AnhXQuang.Loai.CAN_CHOP,
                AnhXQuang.PhamVi.THEO_RANG,null,"",Set.of(17,18)));
        ok(phamVi.rang().size()==2&&phamVi.ngayChup()==null,"Nhiều răng FDI và ngày chụp chưa xác định");
        tuChoi(()->AnhXQuangBUS.kiemTraMoTa(new AnhXQuang.MoTa("Mẫu",AnhXQuang.Loai.KHAC,
                AnhXQuang.PhamVi.THEO_RANG,null,"",Set.of(19))),"Từ chối răng ngoài FDI");
        if(Arrays.asList(args).contains("--native"))kiemTraSwing(p,ct);
        System.out.println("HOÀN TẤT "+dat+" kiểm tra đơn thuốc và ảnh X-quang");
    }

    private static javax.swing.JButton nut(java.awt.Component goc,String ten){
        return KiemThuRedesignLichHen.children(goc).stream().filter(c->c instanceof javax.swing.JButton b&&ten.equals(b.getText()))
                .map(javax.swing.JButton.class::cast).findFirst().orElseThrow();
    }

    private static void kiemTraSwing(PhieuKham p,DonThuocBUS.ChungTu ct) throws Exception {
        var khung=KiemThuRedesignLichHen.edt(()->{
            com.formdev.flatlaf.FlatLightLaf.setup();
            var f=new javax.swing.JFrame("Kiểm thử chứng từ");f.setSize(780,630);
            f.setLocationRelativeTo(null);f.setVisible(true);return f;
        });
        var thuoc=new Thuoc(1,"Thuốc giả lập", "Thử nghiệm","200 mg",Thuoc.DonVi.VIEN,"",true);
        var danhMuc=new ThuocBUS(null){
            @Override public List<Thuoc> goiY(String tu){
                if(javax.swing.SwingUtilities.isEventDispatchThread())throw new AssertionError("Truy vấn trên EDT");
                return tu.startsWith("Thu")?List.of(thuoc):List.of();
            }
        };
        var daLuu=new java.util.concurrent.atomic.AtomicReference<DonThuoc>();
        var bus=new DonThuocBUS(null){
            @Override public DonThuoc luu(String phieu,String maBN,int lanSua,String loiDan,List<ChiTietDonThuoc> dong) {
                if(javax.swing.SwingUtilities.isEventDispatchThread())throw new AssertionError("Ghi trên EDT");
                return new DonThuoc(1,phieu,"NV-THU","Nha sĩ kiểm thử",LocalDateTime.of(2026,12,5,10,0),
                        loiDan,1,null,false,dong,null);
            }
        };
        var d=KiemThuRedesignLichHen.edt(()->new KeDonThuocDialog(khung,danhMuc,bus,p,null,0,
                "Dị ứng giả lập",daLuu::set,x->{}));
        try {
            javax.swing.SwingUtilities.invokeLater(()->d.setVisible(true));
            KiemThuRedesignLichHen.waitFor(d::isShowing);
            var ten=(javax.swing.JTextField)KiemThuRedesignLichHen.get(d,"ten");
            KiemThuRedesignLichHen.edt(()->{ten.requestFocusInWindow();ten.setText("Thu");return null;});
            KiemThuRedesignLichHen.waitFor(()->((javax.swing.JComponent)KiemThuRedesignLichHen.get(d,"vungGoiY")).isVisible());
            KiemThuRedesignLichHen.render(d.getContentPane(),d.getContentPane().getWidth(),d.getContentPane().getHeight(),
                    "don-thuoc-goi-y.png");
            KiemThuRedesignLichHen.edt(()->{
                ten.getActionMap().get("chonThuoc").actionPerformed(null);
                ok(((javax.swing.JTextField)KiemThuRedesignLichHen.get(d,"hamLuong")).getText().equals("200 mg"),
                        "Enter chọn gợi ý và tự điền hàm lượng");
                ten.setText("Nội dung đổi");
                ok(KiemThuRedesignLichHen.get(d,"thuoc")==null,"Chỉnh từ khóa xóa ID");
                return null;
            });
            var sl=(javax.swing.JTextField)KiemThuRedesignLichHen.get(d,"sl");
            KiemThuRedesignLichHen.waitFor(sl::isFocusOwner);
            KiemThuRedesignLichHen.edt(()->{ten.requestFocusInWindow();return null;});
            KiemThuRedesignLichHen.waitFor(ten::isFocusOwner);
            KiemThuRedesignLichHen.edt(()->{ten.setText("Thuốc");return null;});
            KiemThuRedesignLichHen.waitFor(()->((javax.swing.JComponent)KiemThuRedesignLichHen.get(d,"vungGoiY")).isVisible());
            KiemThuRedesignLichHen.edt(()->{
                ten.getActionMap().get("anThuoc").actionPerformed(null);
                ok(!((javax.swing.JComponent)KiemThuRedesignLichHen.get(d,"vungGoiY")).isVisible(),"Escape đóng gợi ý");
                ten.setText("Thuốc giả");
                return null;
            });
            KiemThuRedesignLichHen.waitFor(()->((javax.swing.JComponent)KiemThuRedesignLichHen.get(d,"vungGoiY")).isVisible());
            KiemThuRedesignLichHen.edt(()->{
                ten.getActionMap().get("chonThuoc").actionPerformed(null);
                ((javax.swing.JTextField)KiemThuRedesignLichHen.get(d,"sl")).setText("2");
                ((javax.swing.JTextArea)KiemThuRedesignLichHen.get(d,"huongDan")).setText("Chỉ định giả lập cho kiểm thử.");
                nut(d,"+ Thêm vào đơn").doClick(0);
                nut(d,"Lưu đơn thuốc").doClick(0);
                return null;
            });
            KiemThuRedesignLichHen.waitFor(()->daLuu.get()!=null);
            ok(daLuu.get().cacThuoc().size()==1&&daLuu.get().cacThuoc().getFirst().maThuoc()==1
                    &&daLuu.get().cacThuoc().getFirst().soLuong()==2,"Lưu truyền đúng dòng thuốc đã chọn");
            var xem=KiemThuRedesignLichHen.edt(()->new XemTruocDonThuocDialog(khung,bus,"PK-MAU",ct,()->{}));
            try{
                javax.swing.SwingUtilities.invokeLater(()->xem.setVisible(true));
                KiemThuRedesignLichHen.waitFor(()->((javax.swing.JLabel)KiemThuRedesignLichHen.get(xem,"hinh")).getIcon()!=null);
                ok(nut(xem,"Xuất PDF").isEnabled(),"Preview bản PDF thật và nút xuất khả dụng");
                KiemThuRedesignLichHen.render(xem.getContentPane(),xem.getContentPane().getWidth(),xem.getContentPane().getHeight(),
                        "don-thuoc-xem-truoc.png");
            }finally{KiemThuRedesignLichHen.edt(()->{xem.dispose();return null;});}
            kiemTraThuVienAnh(khung,p.getMaPhieuKham());
        } finally {KiemThuRedesignLichHen.edt(()->{d.dispose();khung.dispose();return null;});}
    }

    private static void kiemTraThuVienAnh(javax.swing.JFrame khung,String phieu) throws Exception {
        LocalDate homNay=LocalDate.of(2026,12,5);
        var anhHienTai=new AnhXQuang(1,phieu,homNay,"NV-THU","Ảnh thử toàn cảnh",AnhXQuang.Loai.TOAN_CANH,
                AnhXQuang.PhamVi.TOAN_HAM,null,homNay.atTime(8,0),"mau.png","image/png",99,"",Set.of());
        var anhCu=new AnhXQuang(2,"PK-CU",homNay.minusDays(1),"NV-THU","Ảnh thử R18",AnhXQuang.Loai.CAN_CHOP,
                AnhXQuang.PhamVi.THEO_RANG,homNay.minusDays(1),homNay.atTime(8,0),"mau2.png","image/png",99,"",Set.of(18));
        var daXem=new java.util.concurrent.atomic.AtomicInteger();
        var daTaiAnhNho=new java.util.concurrent.atomic.AtomicInteger();
        var bus=new AnhXQuangBUS(null){
            @Override public List<AnhXQuang> danhSach(String ma,boolean lichSu){
                if(javax.swing.SwingUtilities.isEventDispatchThread())throw new AssertionError("Truy vấn trên EDT");
                return List.of(anhHienTai,anhCu);
            }
            @Override public BufferedImage anh(String ma,int id,boolean nho){
                if(javax.swing.SwingUtilities.isEventDispatchThread())throw new AssertionError("Tải ảnh trên EDT");
                if(nho)daTaiAnhNho.incrementAndGet();else daXem.set(id);
                return new BufferedImage(nho?180:800,nho?100:480,BufferedImage.TYPE_INT_RGB);
            }
        };
        var panel=KiemThuRedesignLichHen.edt(()->{
            var p=new XQuangPanel(bus,phieu,true,false,ds->{});
            khung.setContentPane(p);khung.validate();p.tai();return p;
        });
        KiemThuRedesignLichHen.waitFor(()->daTaiAnhNho.get()>0);
        ok(daXem.get()==0,"Gallery chỉ tải ảnh thu nhỏ trước khi mở trình xem");
        KiemThuRedesignLichHen.edt(()->{
            panel.loc(null,18);
            long soNut=KiemThuRedesignLichHen.children(panel).stream()
                    .filter(c->c instanceof javax.swing.JButton b&&"Xem ảnh".equals(b.getText())).count();
            ok(soNut==1,"Lọc răng giữ ảnh liên kết trực tiếp");
            return null;
        });
        javax.swing.SwingUtilities.invokeLater(()->nut(panel,"Xem ảnh").doClick(0));
        KiemThuRedesignLichHen.waitFor(()->daXem.get()==2);
        var xem=KiemThuRedesignLichHen.edt(()->java.util.Arrays.stream(java.awt.Window.getWindows())
                .filter(w->w instanceof javax.swing.JDialog d&&d.isShowing()&&"Xem ảnh X-quang".equals(d.getTitle()))
                .map(javax.swing.JDialog.class::cast).findFirst().orElseThrow());
        try{
            KiemThuRedesignLichHen.waitFor(()->nut(xem,"100%").isEnabled());
            KiemThuRedesignLichHen.edt(()->{
                nut(xem,"100%").doClick(0);nut(xem,"+").doClick(0);nut(xem,"Vừa khung hình").doClick(0);
                ok(daXem.get()==2&&!nut(xem,"Ảnh sau").isEnabled(),"Trình xem giữ đúng ảnh khi zoom và vừa khung");
                return null;
            });
        }finally{KiemThuRedesignLichHen.edt(()->{xem.dispose();return null;});}
    }
}
