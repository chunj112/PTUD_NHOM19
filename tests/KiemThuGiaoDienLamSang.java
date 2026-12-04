package iuh.se.nhom19.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;
import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.dao.DotDieuTriDAO;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.PhuongThucThanhToan;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.entity.record.DeXuatTaiKham;
import iuh.se.nhom19.entity.record.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.record.SoDuKeHoach;
import iuh.se.nhom19.entity.record.TinhTrangRang;
import static iuh.se.nhom19.gui.KiemThuRedesignLichHen.*;

/** Kiểm tra bố cục và chuyển màn Swing với dữ liệu giả lập. */
public final class KiemThuGiaoDienLamSang {
    private static final String PHIEU="PK-MAU";
    private static final BigDecimal SAU_TRIEU=new BigDecimal("6000000"), CAO_RANG=new BigDecimal("250000");

    private static JButton nut(Component goc,String t) {
        return children(goc).stream().filter(x->x instanceof JButton b&&b.getText().equals(t))
                .map(x->(JButton)x).findFirst().orElseThrow();
    }

    private static boolean coChu(Component goc,String t) {
        return children(goc).stream().anyMatch(x->x instanceof JLabel l&&l.getText().contains(t));
    }

    private static JLabel nhan(Component goc,String t) {
        return children(goc).stream().filter(x->x instanceof JLabel l&&l.getText().equals(t))
                .map(x->(JLabel)x).findFirst().orElseThrow();
    }

    private static void kiemTraNutTheoKichThuoc(JComponent trang,String tenNut) throws Exception {
        edt(()->{
            for(int[] manHinh:new int[][]{{1366,768},{1600,900},{1920,1080}}) {
                trang.setSize(manHinh[0]-208,manHinh[1]-84);
                layout(trang);
                JButton b=nut(trang,tenNut);
                ok(b.getWidth()>=b.getMinimumSize().width && b.getHeight()>=b.getMinimumSize().height
                                && b.getVisibleRect().contains(0,0,b.getWidth(),b.getHeight()),
                        tenNut+" hiển thị đầy đủ tại "+manHinh[0]+"×"+manHinh[1]);
            }
            return null;
        });
    }

    private static DichVu dichVu(String ma,String ten,String dv,BigDecimal gia,DichVu.PhamVi pv) {
        var d=new DichVu(ma,ten,dv,gia,30,"",true);d.setPhamVi(pv);return d;
    }

    private static PhieuKham phieu() {
        var p=new PhieuKham();p.setMaPhieuKham(PHIEU);p.setSoThuTu(21);
        p.setNgayKham(LocalDate.of(2026,11,30));p.setTrangThaiKham(TrangThaiKham.DANG_KHAM);
        p.setBenhNhan(new BenhNhan("BN26110021","Trần Minh An",true,p.getNgayKham().minusYears(30),"0900000021",""));
        var ns=new NhanVien();ns.setMaNV("NV021");ns.setHoTen("Nguyễn Minh Khang");p.setNhaSi(ns);
        return p;
    }

    private static void kiemTraWizard(DichVu layCao,TinhTrangRang rang16,TinhTrangRang rang26,boolean nativeUI) throws Exception{
        var tuy=dichVu("DV023","Điều trị tủy","Răng",new BigDecimal("1000000"),DichVu.PhamVi.RANG);
        tuy.setGiaTheoNhomRang(true);
        tuy.setGiaNhom(Map.of(NhomRang.CUA,new BigDecimal("900000"),NhomRang.HAM_LON,new BigDecimal("2000000")));
        var ui=edt(()->new BaoGiaPhacDoPanel(null,List.of(tuy,layCao),List.of(rang16,rang26),
                "Nguyễn Minh Khang",false,"Trần Minh An",PHIEU,phieu().getNgayKham(),"Đau răng 16"));
        var doiTuong=edt(()->{
            ok(coChu(ui,"Trần Minh An")&&((JTextArea)get(ui,"chanDoan")).getText().equals("Đau răng 16"),
                    "Wizard tự điền bệnh nhân và chẩn đoán");
            ok(((JRadioButton)get(ui,"lanSau")).isSelected()&&coChu(ui,"Chưa có dịch vụ"),
                    "Mặc định bắt đầu lần sau, dự toán trống không hiển thị 0 đ");
            return ((List<?>)get(ui,"cacDot")).getFirst();
        });
        var cuaSo=nativeUI?edt(()->{
            var frame=new JFrame("DentaFlow · Kiểm thử wizard");
            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            frame.add(ui);frame.setSize(1120,700);frame.setLocationRelativeTo(null);frame.setVisible(true);
            return frame;
        }):null;
        try{
            kiemTraKichThuocWizard(ui,cuaSo,"thong-tin","Tiếp theo");
            edt(()->{
                var kq=new java.util.ArrayList<Boolean>();
                ui.khiLuu(kq::add,()->{});
                nut(ui,"Tiếp theo").doClick(0);
                var combo=(JComboBox<?>)get(doiTuong,"dichVu");
                combo.setSelectedItem(tuy);
                chonRang(ui,"16");
                ok(coChu(ui,"2.000.000"),"Răng hàm lớn lấy đúng giá");
                chonRang(ui,"11");
                ok(coChu(ui,"2.900.000")&&coChu(ui,"900.000"),"Hai nhóm răng báo giá 2,9 triệu");
                chonRang(ui,"11");
                ok(!coChu(ui,"2.900.000"),"Bỏ răng cập nhật tổng tạm tính");
                chonRang(ui,"11");
                nut(ui,"Thêm dịch vụ").doClick(0);
                nut(ui,"+ Thêm buổi điều trị").doClick(0);
                var dot=ui.docForm().getCacDot().getFirst();
                ok(dot.getCacBuoi().size()==2&&dot.getCacBuoi().stream().allMatch(b->b.dichVu().equals(List.of("DV023")))
                                &&coChu(ui,"2.900.000"),"Buổi kế thừa dịch vụ của đợt, tổng tiền không nhân đôi");
                var editorBuoi=get(doiTuong,"buoi");
                var buoiHai=((List<?>)get(editorBuoi,"buoi")).getLast();
                var ngayChon=LocalDate.now().plusDays(3);
                ((BoChonNgay)get(buoiHai,"ngayDuKien")).setNgay(ngayChon);
                var buoiCoNgay=ui.docForm().getCacDot().getFirst().getCacBuoi().getLast();
                ok(ngayChon.equals(buoiCoNgay.tuNgay())&&buoiCoNgay.denNgay()==null
                                &&children((Component)editorBuoi).stream().filter(BoChonNgay.class::isInstance).count()==1,
                        "Buổi điều trị chỉ có một ô ngày dự kiến");
                ((JTextField)get(buoiHai,"ten")).setText("Hoàn tất điều trị");
                ((JSpinner)get(buoiHai,"phut")).setValue(45);
                nut(ui,"+ Thêm buổi điều trị").doClick(0);
                var thaoTac=children(ui).stream().filter(x->x instanceof JButton b
                        &&"Thao tác buổi 3".equals(b.getToolTipText())).map(JButton.class::cast).findFirst().orElseThrow();
                ((JMenuItem)thaoTac.getComponentPopupMenu().getComponent(2)).doClick(0);
                var dsBuoi=ui.docForm().getCacDot().getFirst().getCacBuoi();
                ok(dsBuoi.size()==2&&dsBuoi.getLast().ten().equals("Hoàn tất điều trị")&&dsBuoi.getLast().thoiLuong()==45,
                        "Sửa buổi và bỏ buổi nháp từ menu giữ đúng nội dung");
                nut(ui,"Quay lại").doClick(0);
                ok(((JTextField)get(ui,"ten")).getText().contains("Điều trị tủy Răng 11, 16"),
                        "Tên phác đồ được gợi ý từ dịch vụ và răng");
                ((JTextField)get(ui,"ten")).setText("Phác đồ do nha sĩ đặt tên");
                ((JRadioButton)get(ui,"hienTai")).doClick(0);
                nut(ui,"Tiếp theo").doClick(0);
                ok(ui.docForm().getCacDot().getFirst().getCacBuoi().getFirst().ganPhieuKhoiTao(),
                        "Bắt đầu hiện tại chỉ đánh dấu liên kết buổi đầu");
                nut(ui,"+ Thêm đợt điều trị").doClick(0);
                var ds=(List<?>)get(ui,"cacDot");
                var hai=ds.getLast();
                ((JComboBox<?>)get(hai,"dichVu")).setSelectedItem(layCao);
                ((JButton)get(hai,"them")).doClick(0);
                ok(ui.docForm().getCacDot().size()==2&&coChu(ui,"3.150.000"),
                        "Dịch vụ được lưu trong đúng đợt và tổng dự toán cập nhật");
                ((JButton)get(doiTuong,"tieuDe")).doClick(0);
                ok(!SwingUtilities.isDescendingFrom((JPanel)get(hai,"noi"),ui),"Mở đợt trước thu gọn đợt đang chỉnh");
                nut(ui,"Tiếp theo").doClick(0);
                ok(coChu(ui,"Phác đồ do nha sĩ đặt tên")&&kq.isEmpty(),
                        "Màn kiểm tra giữ tên tự sửa và chuyển bước chưa gọi lưu");
                nut(ui,"Lưu nháp").doClick(0);
                nut(ui,"Gửi xác nhận chi phí").doClick(0);
                ok(kq.equals(List.of(false,true)),"Wizard chỉ gọi lưu nháp hoặc gửi khi bấm đúng hành động");
                nut(ui,"Quay lại").doClick(0);
                return null;
            });
            kiemTraKichThuocWizard(ui,cuaSo,"dot-va-buoi","Tiếp theo");
            edt(()->{nut(ui,"Tiếp theo").doClick(0);return null;});
            kiemTraKichThuocWizard(ui,cuaSo,"kiem-tra","Gửi xác nhận chi phí");
            edt(()->{
                ok(Color.WHITE.equals(nut(ui,"Gửi xác nhận chi phí").getForeground()),"Nút gửi nền xanh chữ trắng");
                nut(ui,"Quay lại").doClick(0);
                ((JComboBox<?>)get(doiTuong,"dichVu")).setSelectedItem(tuy);
                chonRang(ui,"13");
                ok(coChu(ui,"Dịch vụ đã có trong đợt")&&!((JButton)get(doiTuong,"them")).isEnabled(),
                        "Một đợt không thêm hai dòng cùng dịch vụ");
                nut(ui,"Bỏ lựa chọn").doClick(0);
                nut(ui,"Sửa").doClick(0);
                chonRang(ui,"13");
                ok(coChu(ui,"Chưa có giá"),"Nhóm chưa có giá hiển thị trong dự toán");
                nut(ui,"Cập nhật dịch vụ").doClick(0);
                nut(ui,"Tiếp theo").doClick(0);
                ok(nut(ui,"Lưu nháp").isEnabled()&&!nut(ui,"Gửi xác nhận chi phí").isEnabled(),
                        "Dự toán chưa đủ giá cho lưu nháp và khóa gửi");
                return null;
            });
        }finally{
            if(cuaSo!=null)edt(()->{cuaSo.dispose();return null;});
        }
    }

    private static void chonRang(Component goc,String ma){
        children(goc).stream().filter(c->c instanceof JToggleButton b&&ma.equals(b.getText()))
                .map(JToggleButton.class::cast).findFirst().orElseThrow().doClick(0);
    }

    private static void kiemTraSuaGiaVaChuyenPhacDo() throws Exception {
        var cua=new BigDecimal("900000");
        var hamLon=new BigDecimal("2000000");
        var tuy=dichVu("DV023","Điều trị tủy","Răng",cua,DichVu.PhamVi.RANG);
        tuy.setGiaTheoNhomRang(true);
        tuy.setGiaNhom(Map.of(NhomRang.CUA,cua,NhomRang.HAM_LON,hamLon));
        var ct=new ChiTietPhieuKham("CT-11-12",null,tuy,2,cua,"Theo dõi");
        ct.setNhomRangApDung(NhomRang.CUA);
        ct.setRang(Set.of(11,12));
        var r11=new TinhTrangRang(11,null,"Cần điều trị tủy","Ghi nhận","Đau về đêm");
        var r12=new TinhTrangRang(12,null,"Cần điều trị tủy","Ghi nhận","");
        var sua=edt(()->new DichVuLanKhamPanel(List.of(tuy),List.of(ct),List.of(r11,r12),List.of(),false,false));
        edt(()->{
            ok(sua.dichVu().rang().equals(Set.of(11,12))&&coChu(sua,"1.800.000")
                    &&children(sua).stream().anyMatch(x->x instanceof JTextField o&&"Đau về đêm".equals(o.getText())),
                    "Sửa dịch vụ khôi phục răng, ghi chú răng và giá 1,8 triệu");
            chonRang(sua,"12");
            chonRang(sua,"16");
            var suaDoi=sua.dichVu();
            ok(suaDoi.rang().equals(Set.of(11,16))&&suaDoi.soLuong()==2&&ct.getRang().equals(Set.of(11,12))
                    &&suaDoi.maChiTiet().equals(ct.getMaCTPK())&&coChu(sua,"2.900.000"),
                    "Sửa 12 thành 16 hiển thị 2,9 triệu và giữ bản đã lưu khi chưa bấm Lưu");
            chonRang(sua,"13");
            ok(!nut(sua,"Lưu thay đổi").isEnabled()&&coChu(sua,"Chưa có giá cấu hình"),
                    "Chặn lưu khám lẻ khi một nhóm răng chưa có giá");
            chonRang(sua,"13");
            return null;
        });
        render(sua,900,612,"sua-dich-vu-doi-nhom-rang.png");
        var form=edt(()->new DichVuLanKhamPanel(List.of(tuy),List.of(),List.of(r11,r12),List.of(),false,false));
        var wizard=edt(()->{
            form.chonDichVuDaDangKy("DV023");
            chonRang(form,"11");chonRang(form,"12");
            ((JRadioButton)get(form,"theoPhacDo")).doClick(0);
            ok(form.taoPhacDo()&&nut(form,"Tạo phác đồ từ dịch vụ đã chọn").isEnabled(),"Phương án phác đồ mở bước lập báo giá");
            var nguon=form.duLieuLapPhacDo();
            ok(nguon.dongCu().isEmpty()&&nguon.baoGia().rang().equals(Set.of(11,12))
                    &&nguon.baoGia().giaRang().equals(Map.of(11,cua,12,cua)),
                    "Dữ liệu chuyển gồm mã, răng và giá từng răng, chưa có dòng thực tế");
            return new BaoGiaPhacDoPanel(null,List.of(tuy),List.of(r11,r12),"Nguyễn Minh An",false,
                    "Trần Ngọc Mai",PHIEU,LocalDate.now(),
                    KhamBenhBUS.chanDoanTuRang("Theo dõi",List.of(r11,r12)),nguon);
        });
        edt(()->{
            var daDien=wizard.docForm();
            var dot=daDien.getCacDot().getFirst();
            ok(daDien.getTen().contains("Điều trị tủy Răng 11, 12")&&daDien.getChanDoanLienQuan().contains("\nRăng 12:")
                    &&dot.getBaoGia().getFirst().thanhTien().compareTo(new BigDecimal("1800000"))==0,
                    "Wizard tự điền tên, chẩn đoán nhiều dòng và dự toán 1,8 triệu");
            nut(wizard,"Tiếp theo").doClick(0);
            nut(wizard,"+ Thêm buổi điều trị").doClick(0);
            ok(wizard.docForm().getCacDot().getFirst().getCacBuoi().size()==2
                    &&coChu(wizard,"1.800.000"),"Hai buổi dùng chung báo giá dịch vụ");
            nut(wizard,"Tiếp theo").doClick(0);
            ok(nut(wizard,"Gửi xác nhận chi phí").isEnabled(),"Báo giá đầy đủ có thể gửi xác nhận chi phí");
            return null;
        });
        kiemTraKichThuocWizard(wizard,null,"tu-dich-vu","Gửi xác nhận chi phí");
    }

    private static void kiemTraKichThuocWizard(JComponent ui,JFrame cuaSo,String buoc,String nut) throws Exception{
        for(int[] manHinh:new int[][]{{1366,768},{1600,900},{1920,1080}}){
            int rong=Math.min(1120,manHinh[0]-40),cao=Math.min(710,manHinh[1]-66);
            if(cuaSo!=null)edt(()->{cuaSo.setSize(rong,cao+38);cuaSo.validate();return null;});
            render(ui,rong,cao,"phac-do-"+buoc+"-"+manHinh[0]+".png");
            edt(()->{
                var b=nut(ui,nut);
                ok(b.getVisibleRect().contains(0,0,b.getWidth(),b.getHeight())&&b.getWidth()>=b.getMinimumSize().width
                                &&!SwingUtilities.isDescendingFrom(b,(JComponent)get(ui,"cards")),
                        "Footer bước "+buoc+" hiển thị đủ tại "+manHinh[0]+"×"+manHinh[1]);
                return null;
            });
        }
    }

    private static void kiemTraHuyChuyenPhacDo(KhamBenhGUI kham,ChiTietPhieuKham dongCu) throws Exception {
        SwingUtilities.invokeLater(()->{
            ((JTable)get(kham,"dichVuBang")).setRowSelectionInterval(0,0);
            var menu=nut(kham,"⋯").getComponentPopupMenu();
            ((JMenuItem)menu.getComponent(0)).doClick(0);
        });
        waitFor(()->get(kham,"cuaSoPhu") instanceof JDialog d&&d.isShowing()&&d.getTitle().equals("Chuyển sang phác đồ"));
        var chuyen=edt(()->(JDialog)get(kham,"cuaSoPhu"));
        try {
            SwingUtilities.invokeLater(()->nut(chuyen,"Tạo phác đồ từ dịch vụ đã chọn").doClick(0));
            waitFor(()->java.util.Arrays.stream(chuyen.getOwnedWindows()).anyMatch(w->w instanceof JDialog&&w.isShowing()));
            edt(()->{
                var wizard=java.util.Arrays.stream(chuyen.getOwnedWindows()).filter(w->w instanceof JDialog&&w.isShowing())
                        .map(JDialog.class::cast).findFirst().orElseThrow();
                var form=(BaoGiaPhacDoPanel)wizard.getContentPane().getComponent(0);
                var noiDung=form.docForm().getCacDot().getFirst().getBaoGia().getFirst();
                ok(dongCu.getMaKHDTBaoGom()==null&&noiDung.maDV().equals("DV002")&&noiDung.soLuong()==2
                        &&noiDung.thanhTien().compareTo(new BigDecimal("500000"))==0,
                        "Mở wizard từ dòng khám lẻ giữ nguyên nguồn phí đến khi lưu");
                nut(wizard,"Hủy").doClick(0);
                ok(chuyen.isShowing()&&dongCu.getMaKHDTBaoGom()==null&&coChu(kham,"500.000"),
                        "Hủy wizard giữ giá và dòng khám lẻ đang có");
                return null;
            });
        } finally{
            edt(()->{for(var w:chuyen.getOwnedWindows())w.dispose();chuyen.dispose();return null;});
        }
    }

    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(System.out,true,java.nio.charset.StandardCharsets.UTF_8));
        Files.createDirectories(OUT);
        edt(()->{GiaoDienChung.caiDat();return null;});
        kiemTraBangChoKham();
        kiemTraMauDungChung(java.util.Arrays.asList(args).contains("--native"));
        var tram=dichVu("DV003","Trám răng","Răng",new BigDecimal("350000"),DichVu.PhamVi.RANG);
        var layCao=dichVu("DV002","Lấy cao răng","Lần",CAO_RANG,DichVu.PhamVi.HAM_TUY_CHON);
        var rang16=new TinhTrangRang(16,null,"Sâu răng","Ghi nhận","");
        var rang26=new TinhTrangRang(26,null,"Răng mẻ","Ghi nhận","");
        var rang27=new TinhTrangRang(27,null,"Bình thường","Ghi nhận","");
        var rang28=new TinhTrangRang(28,null,"Chưa ghi nhận","Ghi nhận","");
        ok(KhamBenhBUS.chanDoanTuRang("Nhận định riêng",List.of(rang27,rang28,rang16))
                .equals("Nhận định riêng\nRăng 16: Sâu răng"),
                "Tự sinh chẩn đoán chỉ từ ghi nhận bất thường và giữ phần nhập tay");
        var form=edt(()->new DichVuLanKhamPanel(List.of(tram,layCao),List.of(),List.of(rang16,rang26),List.of(),false,false));
        edt(()->{
            var dv=(JComboBox<?>)get(form,"dichVu");
            dv.setSelectedItem(tram);
            ok(!nut(form,"Thêm vào lần khám").isEnabled(),"Trám không thể lưu khi chưa chọn răng");
            for(String n:List.of("16","26")) children(form).stream()
                    .filter(c->c instanceof JToggleButton b&&b.getText().equals(n))
                    .map(c->(JToggleButton)c).findFirst().orElseThrow().doClick(0);
            ok(((JSpinner)get(form,"soLuong")).getValue().equals(2)
                    &&form.dichVu().rang().equals(Set.of(16,26))&&coChu(form,"700.000"),
                    "Chọn trực tiếp hai răng, hiển thị số lượng và giá 700.000 đ");
            ok(((JTextField)get(form,"viTriRang")).getText().equals("Răng 16, 26"),
                    "Chọn trên sơ đồ tự điền Răng / phạm vi");
            ok(children(form).stream().anyMatch(c->c instanceof JToggleButton b&&b.getText().equals("16")
                            &&BoChonPhamViRang.DA_GHI.equals(b.getBackground()))
                    &&children(form).stream().anyMatch(c->c instanceof JToggleButton b&&b.getText().equals("28")
                            &&Color.WHITE.equals(b.getBackground())),
                    "Sơ đồ dùng nền vàng cho răng đã ghi nhận và trắng cho răng chưa ghi");
            dv.setSelectedItem(layCao);
            ok(nut(form,"Thêm vào lần khám").isEnabled()&&!((JPanel)get(form,"soDo")).isVisible(),
                    "Lấy cao răng cho lưu theo lần, ẩn sơ đồ FDI");
            return null;
        });
        kiemTraWizard(layCao,rang16,rang26,java.util.Arrays.asList(args).contains("--native"));
        kiemTraSuaGiaVaChuyenPhacDo();


        edt(()->{
            var nhap=new DichVuLanKhamPanel(List.of(tram),List.of(),List.of(rang16,rang26),List.of(),false,false);
            var row=new DongBaoGiaDieuTri("DV003","Trám răng","Răng",new BigDecimal("350000"),3,
                    DichVu.PhamVi.RANG,Set.of(16,26,36),null);
            nhap.dienPhacDo(List.of(new DichVuLanKhamPanel.DichDen("Đợt đang điều trị","DT03","BU01",
                    List.of(new KhamBenhBUS.PhamViDot(row,Set.of(26,36),2)),List.of("DV003"),true)));
            ok(nhap.dichVu().rang().equals(Set.of(26,36))&&nhap.dichVu().soLuong()==2&&nhap.dichVu().trongGoi(),
                    "Tái khám điền hai răng còn lại và nguồn tính theo đợt");
            return null;
        });
        var p=phieu();
        var dongCu=new ChiTietPhieuKham();
        dongCu.setMaCTPK("CT1");dongCu.setPhieuKham(p);dongCu.setDichVu(layCao);
        dongCu.setSoLuong(1);dongCu.setDonGiaApDung(CAO_RANG);dongCu.setGhiChu("Ghi chú ban đầu");
        p.setDanhSachDichVu(List.of(dongCu));
        var hs=new HoSoBenhAn();hs.setTienSuDiUng("Penicillin");hs.setTienSuBenh("Hen phế quản");
        var lien=new DotDieuTriDAO.LienKet("DT03","KH01",p.getBenhNhan().getMaBN(),"DANG_THUC_HIEN","DANG_THUC_HIEN",
                PHIEU,"Tinh chỉnh khớp cắn","Chỉnh nha hai hàm");
        var coCaDangLam = new AtomicBoolean(false);
        var loiLuu=new AtomicBoolean(true);
        var daSuaDichVu=new java.util.concurrent.atomic.AtomicReference<KhamBenhBUS.DichVuThucTe>();
        var fake=new KhamBenhBUS(null) {
            @Override public PhieuKham layPhieu(String ma){return p;}
            @Override public HoSoBenhAn layHoSo(String ma){return hs;}
            @Override public List<DichVu> layDichVuDangApDung(){return List.of(tram,layCao);}
            @Override public List<DichVuLichHen> layDangKy(String ma){return List.of(new DichVuLichHen("DV003","Trám răng",30));}
            @Override public List<PhieuKham> layLichSu(String ma,LocalDate a,LocalDate b){return List.of();}
            @Override public List<TinhTrangRang> layRangLichSu(String ma){return List.of();}
            @Override public List<KeHoachDieuTri> layPhacDo(String ma){return List.of();}
            @Override public boolean coTheSuaTienSu(String ma){return coCaDangLam.get();}
            @Override public DotDieuTriDAO.LienKet dotCuaLuot(String ma){return lien;}
            @Override public List<PhamViDot> layPhamViDot(String ma){return List.of();}
            @Override public List<ChiTietPhieuKham> luuDichVuThucTe(String ma,DichVuThucTe dv) throws IOException {
                if(loiLuu.getAndSet(false))throw new IOException("Giả lập lỗi lưu dịch vụ");
                daSuaDichVu.set(dv);
                dongCu.setSoLuong(dv.soLuong());dongCu.setGhiChu(dv.ghiChu());
                return List.of(dongCu);
            }
            @Override public KiemTraKham xemTruoc(String ma,BanNhap b,boolean dot) {
                return new KiemTraKham(lien,chanDoanTuRang(b.nhapTay(),List.of(rang16,rang26)),CAO_RANG,null,
                        false,List.of(new ServiceSnapshot("CT1","DV002","Lấy cao răng","Lần",1,CAO_RANG,null,Set.of(),null,"")),
                        List.of(rang16,rang26));
            }
        };
        var fdi=new SoDoRangBUS(null) {
            @Override public List<TinhTrangRang> lay(String nguon,String ma){return List.of(rang16,rang26);}
        };
        var dx=new DeXuatTaiKhamBUS(null) { @Override public List<DeXuatTaiKham> theoPhieu(String x){return List.of();} };
        var kham=edt(()->new KhamBenhGUI(null,PHIEU,()->{},fake,fdi,dx));
        waitFor(()->coChu(kham,"Penicillin"));
        edt(()->{
            ok(coChu(kham,"Phiếu khám · Chỉ đọc") && nut(kham,"Kiểm tra lại ca làm").isEnabled(),
                    "Phiếu đang khám ngoài ca là chỉ đọc và có nút kiểm tra lại");
            coCaDangLam.set(true);
            nut(kham,"Kiểm tra lại ca làm").doClick(0);
            return null;
        });
        waitFor(()->children(kham).stream().anyMatch(x -> x instanceof JButton b && b.getText().equals("Kiểm tra & hoàn tất")));
        edt(()->{
            ok(nut(kham,"Kiểm tra & hoàn tất").isEnabled(),"Vào ca hợp lệ có thể mở lại màn ghi và hoàn tất");
            var bang=(JTable)get(kham,"dichVuBang");
            var sua=nut(kham,"Sửa dịch vụ");
            ok(!sua.isEnabled(),"Sửa dịch vụ bị khóa khi chưa chọn dòng");
            bang.setRowSelectionInterval(0,0);
            ok(sua.isEnabled(),"Chọn dòng dịch vụ mở nút Sửa dịch vụ");
            return null;
        });
        if(java.util.Arrays.asList(args).contains("--native")){
            SwingUtilities.invokeLater(()->nut(kham,"Sửa dịch vụ").doClick(0));
            waitFor(()->get(kham,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
            try{
                edt(()->{
                    var d=(JDialog)get(kham,"cuaSoPhu");
                    var formSua=children(d).stream().filter(DichVuLanKhamPanel.class::isInstance)
                            .map(DichVuLanKhamPanel.class::cast).findFirst().orElseThrow();
                    var ghi=(JTextField)get(formSua,"ghiChu");
                    var sl=(JSpinner)get(formSua,"soLuong");
                    ok(d.getTitle().equals("Sửa dịch vụ")&&ghi.getText().equals("Ghi chú ban đầu")&&sl.getValue().equals(1),
                            "Hộp Sửa dịch vụ điền lại số lượng và ghi chú đang lưu");
                    ghi.setText("Ghi chú đã cập nhật");sl.setValue(2);
                    nut(formSua,"Lưu thay đổi").doClick(0);
                    return null;
                });
                waitFor(()->coChu((JDialog)get(kham,"cuaSoPhu"),"Giả lập lỗi lưu dịch vụ"));
                edt(()->{
                    var d=(JDialog)get(kham,"cuaSoPhu");
                    var formSua=children(d).stream().filter(DichVuLanKhamPanel.class::isInstance)
                            .map(DichVuLanKhamPanel.class::cast).findFirst().orElseThrow();
                    ok(d.isShowing()&&((JTextField)get(formSua,"ghiChu")).getText().equals("Ghi chú đã cập nhật")
                            &&dongCu.getGhiChu().equals("Ghi chú ban đầu"),
                            "Lỗi lưu giữ bản nhập và không đổi dòng đã lưu");
                    nut(formSua,"Hủy").doClick(0);
                    return null;
                });
                waitFor(()->!((JDialog)get(kham,"cuaSoPhu")).isShowing());
                SwingUtilities.invokeLater(()->nut(kham,"Sửa dịch vụ").doClick(0));
                waitFor(()->get(kham,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
                edt(()->{
                    var d=(JDialog)get(kham,"cuaSoPhu");
                    var formSua=children(d).stream().filter(DichVuLanKhamPanel.class::isInstance)
                            .map(DichVuLanKhamPanel.class::cast).findFirst().orElseThrow();
                    ok(((JTextField)get(formSua,"ghiChu")).getText().equals("Ghi chú ban đầu"),
                            "Hủy chỉnh sửa giữ ghi chú cũ khi mở lại");
                    ((JTextField)get(formSua,"ghiChu")).setText("Ghi chú đã cập nhật");
                    ((JSpinner)get(formSua,"soLuong")).setValue(2);
                    nut(formSua,"Lưu thay đổi").doClick(0);
                    return null;
                });
                waitFor(()->!( (JDialog)get(kham,"cuaSoPhu")).isShowing());
                edt(()->{
                    var daSua=daSuaDichVu.get();
                    ok("CT1".equals(daSua.maChiTiet())&&daSua.soLuong()==2&&daSua.ghiChu().equals("Ghi chú đã cập nhật")
                                    &&((JTable)get(kham,"dichVuBang")).getRowCount()==1&&coChu(kham,"500.000"),
                            "Sửa giữ mã dòng, cập nhật tổng tiền và không thêm dịch vụ trùng");
                    return null;
                });
            }finally{
                edt(()->{((JDialog)get(kham,"cuaSoPhu")).dispose();return null;});
            }
            kiemTraHuyChuyenPhacDo(kham,dongCu);
        }
        edt(()->{
            ((JTextArea)get(kham,"nhapTay")).setText("Theo dõi\nRăng 16: Sâu răng");
            ok(((JTextArea)get(kham,"chanDoan")).getText().equals("Theo dõi\nRăng 16: Sâu răng\nRăng 26: Răng mẻ"),
                    "Chẩn đoán có phần tự sinh và không lặp dòng nhập tay");
            ok(children(kham).stream().noneMatch(x->x instanceof JTabbedPane),"Màn khám dùng bản nhập và hành động riêng");
            return null;
        });
        kiemTraNutTheoKichThuoc(kham,"Kiểm tra & hoàn tất");
        render(kham,1158,684,"12-kham-hien-tai.png");
        edt(()->{nut(kham,"Kiểm tra & hoàn tất").doClick(0);return null;});
        waitFor(()->children(kham).stream().anyMatch(x->x instanceof JButton b&&b.getText().equals("Hoàn tất khám")));
        edt(()->{
            ok(Color.WHITE.equals(nut(kham,"Hoàn tất khám").getForeground()),"Nút chốt khám nền thương hiệu chữ trắng");
            nut(kham,"Quay lại chỉnh sửa").doClick(0);
            ok(((JTextArea)get(kham,"nhapTay")).getText().contains("Theo dõi"),"Quay lại từ rà soát giữ bản nhập");
            return null;
        });
        var dong=new ThuNganBUS.KhoanTheoPhieu(p,null,"KH01","Chỉnh nha hai hàm","Tinh chỉnh khớp cắn",
                true,false,List.of(new ThuNganBUS.DongTien("Tinh chỉnh khớp cắn","Khoản theo đợt",1,SAU_TRIEU),
                        new ThuNganBUS.DongTien("Lấy cao răng","Ngoài gói",1,CAO_RANG,"Hai hàm")));
        var goi=new TaiChinhKeHoachBUS.ChiTietGoi(new SoDuKeHoach("KH01","Chỉnh nha hai hàm",
                new BigDecimal("24000000"),new BigDecimal("24000000"),new BigDecimal("12000000")),
                List.of(new TaiChinhKeHoachBUS.PhanBoDot("DT03","Tinh chỉnh khớp cắn",true,SAU_TRIEU,"Chờ thanh toán",true),
                        new TaiChinhKeHoachBUS.PhanBoDot("DT04","Duy trì",false,SAU_TRIEU,"Chưa đến hạn",true)),SAU_TRIEU);
        var phieuDaThu=phieu();
        phieuDaThu.setMaPhieuKham("PK-DA-THU");
        var hoaDonDaThu=new HoaDon();
        hoaDonDaThu.setTrangThai(TrangThaiHoaDon.DA_THANH_TOAN);
        var khoanDaThu=new ThuNganBUS.KhoanTheoPhieu(phieuDaThu,hoaDonDaThu,null,null,null,false,false,
                List.of(new ThuNganBUS.DongTien("Lấy cao răng","Khám lẻ",1,CAO_RANG)));
        var phieuChoThanhToan=phieu();
        phieuChoThanhToan.setMaPhieuKham("PK-CHO-THANH-TOAN");
        var hoaDonChoThanhToan=new HoaDon();
        hoaDonChoThanhToan.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
        var khoanChoThanhToan=new ThuNganBUS.KhoanTheoPhieu(phieuChoThanhToan,hoaDonChoThanhToan,null,null,null,false,false,
                khoanDaThu.dongTien());
        var phieuChoGia=phieu();
        phieuChoGia.setMaPhieuKham("PK-CHO-GIA");
        var khoanChoGia=new ThuNganBUS.KhoanTheoPhieu(phieuChoGia,null,"KH02","Gói chờ giá","Khám",
                true,true,List.of());
        var thu=new ThuNganBUS(null) {
            @Override public List<KhoanTheoPhieu> danhSachThu(){return List.of(dong,khoanDaThu,khoanChoThanhToan,khoanChoGia);}
            @Override public ChiTietThu chiTietThu(String ma){return new ChiTietThu(dong,goi,null);}
        };
        var quyen=edt(()->new ThuNganGUI(null,thu));
        JTable bang=(JTable)get(quyen,"bang");
        waitFor(()->bang.getRowCount()==2);
        render(quyen,1158,684,"thu-ngan-danh-sach.png");
        edt(()->{
            var nhom=(JTabbedPane)get(quyen,"nhom");
            var loai=(JTabbedPane)get(quyen,"loai");
            ok(nhom.getTabCount()==3 && nhom.getTitleAt(0).equals("Chưa lập hóa đơn")
                    && nhom.getTitleAt(1).equals("Chờ thanh toán") && nhom.getTitleAt(2).equals("Đã thanh toán")
                    && nhom.getSelectedIndex()==0 && bang.getRowCount()==2
                    && p.getMaPhieuKham().equals(bang.getValueAt(0,0)) && phieuChoGia.getMaPhieuKham().equals(bang.getValueAt(1,0)),
                    "Mặc định mở tab Chưa lập hóa đơn, gồm cả khoản đang chờ chốt giá");
            ok(loai.getTabCount()==3 && loai.getTitleAt(0).equals("Tất cả") && loai.getTitleAt(1).equals("Khám lẻ / ngoài gói")
                    && loai.getTitleAt(2).equals("Theo phác đồ") && children(quyen).stream().noneMatch(JComboBox.class::isInstance),
                    "Loại khoản thu có ba tab nhỏ, thay các hộp chọn trên danh sách");
            nhom.setSelectedIndex(1);
            ok(bang.getRowCount()==1&&phieuChoThanhToan.getMaPhieuKham().equals(bang.getValueAt(0,0)),
                    "Tab Chờ thanh toán chỉ hiện hóa đơn chưa thu");
            nhom.setSelectedIndex(2);
            ok(bang.getRowCount()==1&&phieuDaThu.getMaPhieuKham().equals(bang.getValueAt(0,0)),
                    "Tab Đã thanh toán hiện các khoản đã thu");
            loai.setSelectedIndex(2);
            ok(bang.getRowCount()==0,"Lọc theo phác đồ bỏ khoản khám lẻ đã thu");
            loai.setSelectedIndex(1);
            ok(bang.getRowCount()==1,"Lọc khám lẻ hiện đúng khoản đã thu");
            nhom.setSelectedIndex(0);
            ok(loai.getSelectedIndex()==1 && bang.getRowCount()==0,"Đổi tab trạng thái giữ lựa chọn loại khoản thu");
            nut(quyen,"Xóa lọc").doClick(0);
            ok(nhom.getSelectedIndex()==0 && loai.getSelectedIndex()==0 && bang.getRowCount()==2,
                    "Xóa lọc đưa loại về Tất cả trong tab Chưa lập hóa đơn");
            loai.setSelectedIndex(2);
            ok(bang.getRowCount()==2,"Tab Theo phác đồ hiện đúng phiếu chưa lập hóa đơn");
            var sdt=(JTextField)get(quyen,"sdt");
            sdt.setText("9");
            ok(bang.getRowCount()==2,"Thu ngân khớp chữ số ở giữa SĐT khi gõ");
            sdt.setText("8");
            ok(bang.getRowCount()==0,"Thu ngân lọc ngay số không khớp");
            sdt.setText("");
            ok(bang.getRowCount()==2,"Xóa SĐT khôi phục kết quả theo tab đang chọn");
            bang.setRowSelectionInterval(0,0);nut(quyen,"Xem chi tiết").doClick(0);
            return null;
        });
        waitFor(()->coChu(quyen,"Cần thu lần này"));
        edt(()->{
            ok(coChu(quyen,"6.250.000")&&coChu(quyen,"12.000.000")&&coChu(quyen,"Chưa đến hạn"),
                    "Thu ngân hiển thị tiền lượt, số dư toàn gói và đợt chưa đến hạn");
            return null;
        });
        kiemTraNutTheoKichThuoc(quyen,"Lập hóa đơn");
        render(quyen,1158,684,"12-thu-ngan.png");
        edt(()->{
            var luot=nhan(quyen,"Thông tin lượt khám");
            var hoaDon=nhan(quyen,"Chi tiết hóa đơn");
            var tong=nhan(quyen,"Cần thu lần này");
            var trai=SwingUtilities.convertPoint(luot,0,0,quyen);
            var phai=SwingUtilities.convertPoint(hoaDon,0,0,quyen);
            var duoi=SwingUtilities.convertPoint(nut(quyen,"Lập hóa đơn"),0,0,quyen);
            ok(trai.x<phai.x && trai.y==phai.y && duoi.x==phai.x
                    && duoi.y>SwingUtilities.convertPoint(tong,0,0,quyen).y,
                    "Thông tin bên trái, hóa đơn bên phải và nút lập dưới số tiền");
            var bangDong=children(quyen).stream().filter(x->x instanceof JTable t&&t.getColumnCount()==4)
                    .map(x->(JTable)x).findFirst().orElseThrow();
            ok(bangDong.getValueAt(1,0).toString().contains("Ngoài gói · Hai hàm"),
                    "Nguồn và vị trí nằm dưới tên dịch vụ trong cùng cột");
            return null;
        });
        kiemTraChuyenKhoan(dong,goi);
        System.out.println("HOÀN TẤT kiểm tra giao diện lâm sàng");
    }

    private static void kiemTraBangChoKham() throws Exception {
        var trangThai = List.of(TrangThaiKham.CHO_KHAM,TrangThaiKham.DANG_KHAM,TrangThaiKham.DA_KHAM);
        var ds = java.util.stream.IntStream.range(0,trangThai.size()).mapToObj(i->{
            var p = phieu();
            p.setMaPhieuKham("PK-MAU-" + (i+1));
            p.setSoThuTu(i+1);
            p.setLyDo("Khám răng");
            p.setTrangThaiKham(trangThai.get(i));
            return p;
        }).toList();
        var bus = new DanhSachChoKhamBUS(null) {
            @Override public List<PhieuKham> layDanhSach(LocalDate d){return ds;}
            @Override public PhieuKham layDangKham(){return ds.get(1);}
        };
        var ui = edt(()->new DanhSachChoKhamGUI(bus,new KhamBenhBUS(null),ma->{}));
        JTable bang = (JTable)get(ui,"bang");
        waitFor(()->bang.getRowCount()==2);
        edt(()->{
            var header = bang.getTableHeader().getDefaultRenderer();
            boolean cungLe = true;
            for (int cot=0;cot<bang.getColumnCount();cot++) {
                var tieuDe = (JLabel)header.getTableCellRendererComponent(bang,bang.getColumnName(cot),false,false,-1,cot);
                var o = (JLabel)bang.prepareRenderer(bang.getCellRenderer(0,cot),0,cot);
                cungLe &= o.getHorizontalAlignment()==tieuDe.getHorizontalAlignment()
                        && o.getInsets().left==tieuDe.getInsets().left;
            }
            ok(cungLe,"Nội dung tất cả cột danh sách chờ cùng lề với tiêu đề");
            Color[] mau = {GiaoDienChung.VANG,GiaoDienChung.CHU_DAO};
            int cot = bang.getColumnCount()-1;
            for (int hang=0;hang<mau.length;hang++) {
                bang.setRowSelectionInterval(hang,hang);
                var renderer = bang.getCellRenderer(hang,cot);
                var o = bang.prepareRenderer(renderer,hang,cot);
                ok(mau[hang].equals(o.getForeground()) && mau[hang].equals(renderer
                        .getTableCellRendererComponent(bang,trangThai.get(hang),false,false,hang,cot).getForeground()),
                        "Màu trạng thái " + trangThai.get(hang) + " nhất quán khi chọn và bỏ chọn");
            }
            bang.setRowSelectionInterval(0,0);
            ok(bang.getForeground().equals(bang.prepareRenderer(bang.getCellRenderer(1,0),1,0).getForeground())
                    && bang.getSelectionForeground().equals(bang.prepareRenderer(bang.getCellRenderer(0,0),0,0).getForeground()),
                    "Màu trạng thái chỉ áp dụng trong cột Trạng thái");
            var loc=(JComboBox<?>)get(ui,"trangThai");
            ok(loc.getItemCount()==3&&bang.getRowCount()==2,"Danh sách và lọc Nha sĩ ẩn phiếu đã khám");
            loc.setSelectedItem("Đang khám");
            ok(bang.getRowCount()==1&&bang.getValueAt(0,cot)==TrangThaiKham.DANG_KHAM,"Lọc chỉ hiện phiếu đang khám");
            loc.setSelectedIndex(0);
            return null;
        });
        render(ui,1158,684,"danh-sach-cho-kham-1366.png");
    }

    private static void kiemTraMauDungChung(boolean nativeUI)throws Exception{
        edt(()->{
            JTable t=new JTable(new Object[][]{{"Chờ đặt lịch","Chờ đặt lịch"},{"Đã đặt lịch","Chờ"},
                    {"Cần đặt lại lịch","Chờ"},{"Đã hủy","Chờ"},{"Đã thanh toán","Hoàn thành"}},
                    new Object[]{"Trạng thái","Nội dung"});
            PhongCachLichHen.bang(t,false);
            var mau=List.of(GiaoDienChung.VANG,GiaoDienChung.XANH,GiaoDienChung.VANG,GiaoDienChung.DO,GiaoDienChung.XANH);
            for(int i=0;i<mau.size();i++){
                t.setRowSelectionInterval(i,i);
                ok(t.prepareRenderer(t.getCellRenderer(i,0),i,0).getForeground().equals(mau.get(i)),
                        "Bảng giữ màu khi chọn trạng thái "+t.getValueAt(i,0));
            }
            var pane=new JOptionPane("Tạo phiếu khám?",JOptionPane.QUESTION_MESSAGE,JOptionPane.YES_NO_OPTION);
            if(nativeUI){
                var d=pane.createDialog(null,"Xác nhận");
                try{
                    d.setModal(false);d.setVisible(true);
                    var nut=d.getRootPane().getDefaultButton();
                    var img=new BufferedImage(nut.getWidth(),nut.getHeight(),BufferedImage.TYPE_INT_RGB);
                    var g=img.createGraphics();nut.paint(g);g.dispose();
                    javax.imageio.ImageIO.write(img,"png",OUT.resolve("nut-xac-nhan-yes.png").toFile());
                    long soDiem=0;
                    for(int y=nut.getHeight()/4;y<3*nut.getHeight()/4;y++)
                        for(int x=nut.getWidth()/3;x<2*nut.getWidth()/3;x++){
                            var c=new Color(img.getRGB(x,y));
                            if(c.getRed()<45&&c.getGreen()<45&&c.getBlue()<45)soDiem++;
                        }
                    var nen=new Color(img.getRGB(nut.getWidth()/6,nut.getHeight()/2));
                    ok(soDiem>0&&nen.getRed()>225&&nen.getGreen()>225&&nen.getBlue()>225,
                            "Nút Yes của hộp xác nhận Swing vẽ chữ đen trên nền sáng");
                    var chinh=GiaoDienChung.nut("Đăng nhập",true);
                    d.setContentPane(new JPanel());d.getContentPane().add(chinh);
                    d.getRootPane().setDefaultButton(chinh);d.pack();
                    var anh=new BufferedImage(chinh.getWidth(),chinh.getHeight(),BufferedImage.TYPE_INT_RGB);
                    var h=anh.createGraphics();chinh.paint(h);h.dispose();
                    javax.imageio.ImageIO.write(anh,"png",OUT.resolve("nut-chinh-mac-dinh.png").toFile());
                    long chuTrang=0,nenXanh=0;
                    for(int y=chinh.getHeight()/4;y<3*chinh.getHeight()/4;y++)
                        for(int x=chinh.getWidth()/4;x<3*chinh.getWidth()/4;x++){
                            int px=anh.getRGB(x,y);
                            var c=new Color(px);
                            if(c.getRed()>210&&c.getGreen()>210&&c.getBlue()>210)chuTrang++;
                            if(px==GiaoDienChung.CHU_DAO.getRGB())nenXanh++;
                        }
                    ok(chuTrang>3&&nenXanh>10,"Nút chính được đặt mặc định vẫn giữ nền xanh chữ trắng");
                }finally{d.dispose();}
            }
            return null;
        });
    }

    private static void kiemTraChuyenKhoan(ThuNganBUS.KhoanTheoPhieu dong,TaiChinhKeHoachBUS.ChiTietGoi goi)
            throws Exception {
        var h = new HoaDon();
        h.setMaHD("HD-MAU");
        h.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
        var cho = new ThuNganBUS.KhoanTheoPhieu(dong.phieu(),h,dong.maGoi(),dong.tenGoi(),dong.tenDot(),
                true,false,dong.dongTien());
        var bus = new ThuNganBUS(null) {
            @Override public List<KhoanTheoPhieu> danhSachThu(){return List.of(cho);}
            @Override public ChiTietThu chiTietThu(String ma){return new ChiTietThu(cho,goi,null);}
        };
        var lan = new AtomicInteger();
        var ui = edt(()->new ThuNganGUI(null,bus,(maHD,soTien)->{
            if (!h.getMaHD().equals(maHD) || soTien.compareTo(new BigDecimal("6250000"))!=0)
                throw new AssertionError("QR phải lấy mã và số tiền của hóa đơn đang mở.");
            if (lan.incrementAndGet()==1) throw new IOException("Giả lập không tải được QR.");
            return new BufferedImage(160,160,BufferedImage.TYPE_INT_RGB);
        }));
        JTable bang=(JTable)get(ui,"bang");
        edt(()->{((JTabbedPane)get(ui,"nhom")).setSelectedIndex(1);return null;});
        waitFor(()->bang.getRowCount()==1);
        edt(()->{bang.setRowSelectionInterval(0,0);nut(ui,"Xem chi tiết").doClick(0);return null;});
        waitFor(()->coChu(ui,"Phương thức thanh toán"));
        JComboBox<?> phuongThuc = edt(()->children(ui).stream()
                .filter(x->x instanceof JComboBox<?> combo && combo.getSelectedItem() instanceof PhuongThucThanhToan)
                .map(x->(JComboBox<?>)x).findFirst().orElseThrow());
        edt(()->{
            ok(lan.get()==0,"Tiền mặt không yêu cầu ảnh QR");
            phuongThuc.setSelectedItem(PhuongThucThanhToan.CHUYEN_KHOAN);
            return null;
        });
        waitFor(()->coChu(ui,"Giả lập không tải được QR"));
        edt(()->{
            ok(lan.get()==1&&nut(ui,"Tải lại mã QR").isVisible(),"Chọn chuyển khoản tự tải QR, lỗi có nút thử lại");
            ok(!nut(ui,"Xác nhận thanh toán").isEnabled(),"Chuyển khoản vẫn chờ đối chiếu thủ công");
            nut(ui,"Tải lại mã QR").doClick(0);
            return null;
        });
        waitFor(()->coChu(ui,"Quét mã bằng ứng dụng ngân hàng"));
        edt(()->{
            JLabel qr = children(ui).stream().filter(x->x instanceof JLabel l
                    &&"Mã QR chuyển khoản".equals(l.getAccessibleContext().getAccessibleName()))
                    .map(x->(JLabel)x).findFirst().orElseThrow();
            ok(qr.getIcon()!=null&&!nut(ui,"Tải lại mã QR").isVisible(),"Tải lại hiện ảnh với đúng hóa đơn và số tiền");
            phuongThuc.setSelectedItem(PhuongThucThanhToan.TIEN_MAT);
            ok(!qr.getParent().isVisible(),"Chuyển về tiền mặt ẩn QR");
            phuongThuc.setSelectedItem(PhuongThucThanhToan.CHUYEN_KHOAN);
            ok(qr.getParent().isVisible()&&lan.get()==2,"Chuyển lại tái sử dụng QR của hóa đơn hiện tại");
            return null;
        });
    }
}
