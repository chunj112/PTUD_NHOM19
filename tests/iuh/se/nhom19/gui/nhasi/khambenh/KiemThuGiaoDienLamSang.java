package iuh.se.nhom19.gui.nhasi.khambenh;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import iuh.se.nhom19.gui.common.navigation.KiemThuSidebar;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import javax.swing.*;
import iuh.se.nhom19.dao.phacdo.DotDieuTriDAO;
import iuh.se.nhom19.entity.enums.PhuongThucThanhToan;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.entity.enums.TrangThaiDot;
import iuh.se.nhom19.entity.enums.TrangThaiKeHoach;
import static iuh.se.nhom19.gui.letan.lichhen.KiemThuRedesignLichHen.*;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.hosobenhan.HoSoBenhAn;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.entity.nhansu.PhongKham;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DonViDieuTri;
import iuh.se.nhom19.entity.phacdo.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.entity.phacdo.SoDuKeHoach;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;
import iuh.se.nhom19.entity.thanhtoan.ChiTietHoaDon;
import iuh.se.nhom19.entity.thanhtoan.HoaDon;
import iuh.se.nhom19.entity.thanhtoan.ThanhToan;
import iuh.se.nhom19.bus.hosobenhan.SoDoRangBUS;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.phacdo.KeHoachDieuTriBUS;
import iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS;
import iuh.se.nhom19.bus.thanhtoan.ThuNganBUS;
import iuh.se.nhom19.bus.tiepnhan.DanhSachChoKhamBUS;
import iuh.se.nhom19.bus.tiepnhan.TiepNhanBUS;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.BoChonPhamViRang;
import iuh.se.nhom19.gui.common.components.NutRang;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.letan.lichhen.DeXuatTaiKhamPanel;
import iuh.se.nhom19.gui.letan.thungan.ThuNganGUI;
import iuh.se.nhom19.gui.nhasi.danhsachcho.DanhSachChoKhamGUI;
import iuh.se.nhom19.gui.nhasi.hosobenhan.HoSoBenhAnPanel;
import iuh.se.nhom19.gui.nhasi.phacdo.BaoGiaPhacDoPanel;
import iuh.se.nhom19.gui.nhasi.phacdo.PhacDoPanel;

/** Kiểm tra bố cục và chuyển màn Swing với dữ liệu giả lập. */
public final class KiemThuGiaoDienLamSang {
    private static final String PHIEU="PK-MAU";
    private static final BigDecimal CAO_RANG=new BigDecimal("250000");

    private static JButton nut(Component goc,String t) {
        return children(goc).stream().filter(x->x instanceof JButton b&&b.getText().equals(t))
                .map(x->(JButton)x).findFirst().orElseThrow();
    }

    private static boolean coChu(Component goc,String t) {
        return children(goc).stream().anyMatch(x->x instanceof JLabel l&&l.getText()!=null&&l.getText().contains(t));
    }

    private static JLabel nhan(Component goc,String t) {
        return children(goc).stream().filter(x->x instanceof JLabel l&&l.getText().equals(t))
                .map(x->(JLabel)x).findFirst().orElseThrow();
    }

    private static void kiemTraNutTheoKichThuoc(JComponent trang,String tenNut) throws Exception {
        kiemTraNutTheoKichThuoc(trang,tenNut,false);
    }

    private static void kiemTraNutTheoKichThuoc(JComponent trang,String tenNut,boolean cuonDenNut) throws Exception {
        edt(()->{
            for(int[] manHinh:new int[][]{{1366,768},{1600,900},{1920,1080}}) {
                trang.setSize(manHinh[0]-208,manHinh[1]-84);
                layout(trang);
                boolean thayDayDu=children(trang).stream()
                        .filter(x->x instanceof JButton b&&tenNut.equals(b.getText()))
                        .map(JButton.class::cast).anyMatch(b->{
                            if(cuonDenNut)b.scrollRectToVisible(new java.awt.Rectangle(0,0,b.getWidth(),b.getHeight()));
                            return b.getWidth()>=b.getMinimumSize().width&&b.getHeight()>=b.getMinimumSize().height
                                    &&b.getVisibleRect().contains(0,0,b.getWidth(),b.getHeight());
                        });
                ok(thayDayDu,
                        tenNut+" hiển thị đầy đủ tại "+manHinh[0]+"×"+manHinh[1]);
            }
            return null;
        });
    }

    private static void kiemTraChanDialog(JDialog d,String nutCuoi)throws Exception{
        edt(()->{
            var goc=d.getSize();
            double scale=d.getGraphicsConfiguration().getDefaultTransform().getScaleX();
            for(int[] size:new int[][]{{1366,768},{1600,900},{1920,1080}}){
                d.setSize(Math.min(goc.width,(int)(size[0]/scale)-36),Math.min(goc.height,(int)(size[1]/scale)-64));
                d.validate();
                var b=nut(d,nutCuoi);
                ok(b.isShowing()&&b.getWidth()>=b.getMinimumSize().width&&b.getVisibleRect().contains(0,0,b.getWidth(),b.getHeight()),
                        d.getTitle()+" · "+nutCuoi+" hiện đủ ở "+size[0]+"×"+size[1]);
            }
            d.setSize(goc);d.validate();return null;
        });
    }

    private static DichVu dichVu(String ma,String ten,String dv,BigDecimal gia,DichVu.PhamVi pv) {
        var d=new DichVu(ma,ten,dv,gia,30,"",true);d.setPhamVi(pv);return d;
    }

    private static PhieuKham phieu() {
        var p=new PhieuKham();p.setMaPhieuKham(PHIEU);p.setSoThuTu(21);
        p.setNgayKham(LocalDate.of(2026,11,30));p.setTrangThaiKham(TrangThaiKham.DANG_KHAM);
        p.setLyDo("Đau khi nhai");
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
                goiThu(ui,"khiLuu",new Class<?>[]{Consumer.class,Runnable.class},(Consumer<Boolean>)kq::add,(Runnable)()->{});
                nut(ui,"Tiếp theo").doClick(0);
                var thongTinDot=(JPanel)get(doiTuong,"thongTinDot");
                var dsBaoGia=(JPanel)get(doiTuong,"dsBaoGia");
                ok(!thongTinDot.isVisible()&&!dsBaoGia.isVisible(),"Thông tin đợt và bảng dịch vụ tổng mặc định thu gọn");
                nut(ui,"Sửa thông tin đợt").doClick(0);
                text(doiTuong,"tenDotNhap").setText("Điều trị theo từng răng");
                ok(text(doiTuong,"tenDot").getText().isBlank()&&(Boolean)goiThu(ui,"coBanNhap",new Class<?>[0]),"Tên đợt chỉ đổi sau khi áp dụng");
                nut(thongTinDot,"Áp dụng").doClick(0);
                ok(!thongTinDot.isVisible()&&text(doiTuong,"tenDot").getText().equals("Điều trị theo từng răng"),
                        "Áp dụng cập nhật đợt trong bản nháp và thu gọn phần nhập");
                ((JButton)get(doiTuong,"moBaoGia")).doClick(0);
                var combo=(JComboBox<?>)get(doiTuong,"dichVu");
                var form=(JPanel)get(doiTuong,"formDichVu");
                ok(!SwingUtilities.isDescendingFrom(combo,ui)&&nut(ui,"Thêm dịch vụ khác").isVisible(),
                        "Bước 2 chỉ mở form dịch vụ khi cần, không có combobox thường trực");
                combo.setSelectedItem(tuy);
                chonRang(form,"16");
                ok(coChu(ui,"2.000.000"),"Răng hàm lớn lấy đúng giá");
                chonRang(form,"11");
                ok(coChu(ui,"2.900.000")&&coChu(form,"900.000"),"Hai nhóm răng báo giá 2,9 triệu");
                chonRang(form,"11");
                ok(!coChu(ui,"2.900.000"),"Bỏ răng cập nhật tổng tạm tính");
                chonRang(form,"11");
                nut(form,"Thêm dịch vụ").doClick(0);
                var editor=(JPanel)get(doiTuong,"buoi");
                ok(cacBuoiThu(editor).getFirst().dichVu().isEmpty(),"Buổi mới không tự chọn toàn bộ dịch vụ");
                ok(children(ui).stream().noneMatch(x->x instanceof BoChonNgay),
                        "Bước 1 và bảng bước 2 dùng ngày dự kiến riêng trong hộp buổi");
                nut(ui,"Quay lại").doClick(0);
                ((JTextField)get(ui,"ten")).setText("Phác đồ do nha sĩ đặt tên");
                ((JRadioButton)get(ui,"hienTai")).doClick(0);
                nut(ui,"Tiếp theo").doClick(0);
                ok(docWizardThu(ui).getCacDot().getFirst().getCacBuoi().getFirst().ganPhieuKhoiTao(),
                        "Bắt đầu hiện tại đánh dấu liên kết buổi đầu");
                nut(ui,"Quay lại").doClick(0);
                ((JRadioButton)get(ui,"lanSau")).doClick(0);
                nut(ui,"Tiếp theo").doClick(0);
                ok(!docWizardThu(ui).getCacDot().getFirst().getCacBuoi().getFirst().ganPhieuKhoiTao(),
                        "Đổi sang lần sau bỏ liên kết phiếu hiện tại");
                ok(children((Component)get(doiTuong,"bang")).stream().anyMatch(x->x instanceof JButton b
                        &&"Sửa phạm vi Điều trị tủy".equals(b.getToolTipText())&&b.isEnabled()),
                        "Sửa dịch vụ nằm trên chính dòng báo giá");
                return null;
            });
            if(nativeUI){
                SwingUtilities.invokeLater(()->nut(ui,"Thêm dịch vụ khác").doClick(0));
                waitFor(()->get(doiTuong,"dialogDichVu") instanceof JDialog d&&d.isShowing());
                var dichVuDialog=(JDialog)get(doiTuong,"dialogDichVu");
                try{
                    edt(()->{
                        ok(dichVuDialog.getHeight()<=280&&nut(dichVuDialog,"Hủy").isShowing()
                                        &&!nut(dichVuDialog,"Thêm dịch vụ").isEnabled(),
                                "Modal thêm dịch vụ khi chưa chọn gọn và vẫn hiện nút Hủy");
                        return null;
                    });
                    render((JComponent)dichVuDialog.getContentPane(),dichVuDialog.getWidth(),dichVuDialog.getHeight()-36,"nha-si-them-dich-vu-gon.png");
                }finally{edt(()->{dichVuDialog.dispose();return null;});}
                SwingUtilities.invokeLater(()->nut(ui,"+ Thêm buổi điều trị").doClick(0));
                var hop=new java.util.concurrent.atomic.AtomicReference<JDialog>();
                waitFor(()->{
                    for(var w:java.awt.Window.getWindows())if(w instanceof JDialog d&&d.isShowing()
                            &&d.getTitle().equals("Thêm buổi điều trị")){hop.set(d);return true;}
                    return false;
                });
                try{
                    edt(()->{
                        var list=children(hop.get()).stream().filter(JCheckBox.class::isInstance).map(JCheckBox.class::cast)
                                .filter(JCheckBox::isShowing).toList();
                        ok(list.stream().noneMatch(JCheckBox::isSelected)&&list.stream().noneMatch(x->x.getText().contains("Dự kiến hoàn thành")),
                                "Hộp thêm buổi có checkbox phạm vi trống và bỏ mốc hoàn thành");
                        var chon=children(hop.get()).stream().filter(JComboBox.class::isInstance).map(JComboBox.class::cast)
                                .filter(x->x.getItemCount()==3&&"Điều trị".equals(x.getItemAt(0).toString())).findFirst().orElseThrow();
                        var phut=children(hop.get()).stream().filter(JSpinner.class::isInstance).map(JSpinner.class::cast)
                                .filter(x->"thoiLuongBuoi".equals(x.getName())).findFirst().orElseThrow();
                        list.getFirst().doClick(0);
                        ok(phut.getValue().equals(tuy.getThoiGianThucHien()),"Tick dịch vụ cập nhật đúng thời lượng danh mục");
                        list.getFirst().doClick(0);
                        ok(phut.getValue().equals(0),"Bỏ tick trả thời lượng điều trị về 0");
                        chon.setSelectedIndex(2);
                        ok(children(hop.get()).stream().noneMatch(x->x instanceof JCheckBox b&&b.isShowing()),
                                "Buổi kết hợp dùng một ô vai trò trên mỗi phạm vi");
                        var owner=hop.get().getOwner().getBounds();
                        var modal=hop.get().getBounds();
                        ok(Math.abs(owner.getCenterX()-modal.getCenterX())<8&&Math.abs(owner.getCenterY()-modal.getCenterY())<8,
                                "Hộp buổi căn giữa cửa sổ wizard");
                        chon.setSelectedIndex(1);
                        var loi=children(hop.get()).stream().filter(JTextField.class::isInstance).map(JTextField.class::cast)
                                .filter(x->"noiDungTheoDoi".equals(x.getName())).findFirst().orElseThrow();
                        loi.setText("Kiểm tra sau điều trị");
                        children(hop.get()).stream().filter(JSpinner.class::isInstance).map(JSpinner.class::cast)
                                .filter(x->"phutKiemTra".equals(x.getName()))
                                .findFirst().orElseThrow().setValue(15);
                        return null;
                    });
                    render((JComponent)hop.get().getContentPane(),hop.get().getWidth(),hop.get().getHeight()-36,"nha-si-them-buoi-kiem-tra.png");
                    edt(()->{nut(hop.get(),"Lưu buổi").doClick(0);return null;});
                    waitFor(()->!hop.get().isShowing());
                    edt(()->{
                        var last=docWizardThu(ui).getCacDot().getFirst().getCacBuoi().getLast();
                        ok(last.theoDoi()!=null&&last.dichVu().isEmpty()&&last.thoiLuong()==15,
                                "Lưu buổi theo dõi không chọn dịch vụ tính phí");
                        var editor=(JPanel)get(doiTuong,"buoi");
                        var toggles=children(editor).stream().filter(JToggleButton.class::isInstance)
                                .map(JToggleButton.class::cast).filter(x->x.getAccessibleContext().getAccessibleName()!=null
                                        &&x.getAccessibleContext().getAccessibleName().startsWith("Mở hoặc thu gọn Buổi")).toList();
                        ok(toggles.size()==2&&toggles.getLast().isSelected(),"Buổi mới tự mở");
                        toggles.getFirst().doClick(0);
                        nut(ui,"Quay lại").doClick(0);nut(ui,"Tiếp theo").doClick(0);
                        ok(!toggles.getFirst().isSelected()&&toggles.getLast().isSelected(),
                                "Quay lại bước 2 giữ nguyên các buổi đang mở");
                        return null;
                    });
                }finally{edt(()->{hop.get().dispose();return null;});}
            }
            kiemTraKichThuocWizard(ui,cuaSo,"dot-va-buoi","Tiếp theo");
            edt(()->{nut(ui,"Tiếp theo").doClick(0);return null;});
            kiemTraKichThuocWizard(ui,cuaSo,"kiem-tra","Xác nhận phác đồ");
            edt(()->{
                ok(!coChu(ui,"Dự kiến thu "),"Bước xác nhận không có dự kiến thu từng buổi");
                return null;
            });
            if(nativeUI){
                edt(()->{nut(ui,"Quay lại").doClick(0);return null;});
                SwingUtilities.invokeLater(()->children(ui).stream().filter(JButton.class::isInstance).map(JButton.class::cast)
                        .filter(x->x.isShowing()&&"+ Thêm dịch vụ".equals(x.getText())).findFirst().orElseThrow().doClick(0));
                waitFor(()->get(doiTuong,"dialogDichVu") instanceof JDialog d&&d.isShowing());
                var hop=(JDialog)get(doiTuong,"dialogDichVu");
                try{
                    edt(()->{
                        ((JComboBox<?>)get(doiTuong,"dichVu")).setSelectedItem(layCao);
                        nut(hop,"Thêm dịch vụ").doClick(0);
                        return null;
                    });
                    waitFor(()->!hop.isShowing());
                    edt(()->{
                        var dot=docWizardThu(ui).getCacDot().getFirst();
                        var dau=dot.getCacBuoi().getFirst();
                        var sau=dot.getCacBuoi().getLast();
                        ok(dau.dichVu().isEmpty()&&sau.dichVu().equals(List.of(layCao.getMaDV()))
                                        &&sau.thoiLuong()==15+layCao.getThoiGianThucHien(),
                                "Thêm dịch vụ trong accordion chọn đúng buổi và cộng thời lượng danh mục");
                        ok(dot.getBaoGia().stream().filter(d->d.maDV().equals(layCao.getMaDV())).count()==1
                                &&coChu(ui,"3.150.000"),"Giá dịch vụ được cộng đúng một lần ở cấp đợt");
                        return null;
                    });
                }finally{edt(()->{hop.dispose();return null;});}
            }

        }finally{
            if(cuaSo!=null)edt(()->{cuaSo.dispose();return null;});
        }
    }

    private static void chonRang(Component goc,String ma){
        children(goc).stream().filter(c->c instanceof JToggleButton b&&ma.equals(b.getText()))
                .map(JToggleButton.class::cast).findFirst().orElseThrow().doClick(0);
    }

    private static void kiemTraMatDoPhacDo()throws Exception{
        var p=phieu();
        var dang=new KeHoachDieuTri();
        dang.setMaKHDT("KH-NGANG");dang.setTen("Điều trị tủy và phục hồi những răng cần theo dõi qua nhiều lượt khám");
        dang.setMaNhaSiLap(p.getNhaSi().getMaNV());dang.setTrangThai(TrangThaiKeHoach.DANG_THUC_HIEN);
        dang.setLucChotGia(p.getNgayKham().atStartOfDay());
        var d=new DotDieuTri();d.setMaDot("D-01");d.setTrangThai(TrangThaiDot.DANG_THUC_HIEN);
        d.setTen("Đợt phục hồi răng sau khi điều trị");d.setThuTu(1);
        d.setCacBuoi(List.of(new BuoiDieuTri("B-01","D-01",1,"Điều trị tủy","",List.of(),45,
                p.getNgayKham(),null,null,false,null,null,null,null,null,null)));
        dang.setCacDot(List.of(d));
        var tam=new KeHoachDieuTri();
        tam.setMaKHDT("KH-TAM");tam.setMaNhaSiLap(dang.getMaNhaSiLap());
        tam.setTen("Phác đồ cũ tạm dừng");tam.setTrangThai(TrangThaiKeHoach.TAM_DUNG);
        var cu=new DotDieuTri();cu.setTrangThai(TrangThaiDot.DANG_THUC_HIEN);
        cu.setMaPhieuKhamThucHien("PK-CU");tam.setCacDot(List.of(cu));
        var gia=new BigDecimal("30000000");
        var so=new SoDuKeHoach(dang.getMaKHDT(),dang.getTen(),gia,gia,new BigDecimal("10000000"),true,
                TrangThaiHoaDon.THANH_TOAN_MOT_PHAN,"HD-MAU-TIEN-DO");
        var kh=new KeHoachDieuTriBUS(null){};
        var kb=new KhamBenhBUS(null){};
        var tc=new TaiChinhKeHoachBUS(null){};
        var ui=edt(()->new PhacDoPanel(null,p,"",true,List.of(),List.of(),null,false,x->{},x->{},x->{},kh,kb,tc,true));
        edt(()->{
            ui.napTuPhienKham(List.of(dang,tam),Map.of(dang.getMaKHDT(),so),null,false,p,true,"",List.of());
            ok(coChu(ui,"Chưa xác định tiến độ")&&!coChu(ui,"0/0 buổi")&&coChu(ui,"HD-MAU-TIEN-DO"),
                    "Danh sách giữ mã hóa đơn thật và không in 0/0 với phác đồ cũ thiếu buổi");
            ok(children(ui).stream().anyMatch(x->x instanceof JLabel l&&"Tạm dừng".equals(l.getText())
                    &&PhongCachLamSang.CHO.equals(l.getForeground())),"Tạm dừng có chip màu vàng cam");
            var bars=children(ui).stream().filter(JProgressBar.class::isInstance).map(JProgressBar.class::cast).toList();
            ok(bars.stream().anyMatch(x->PhongCachLamSang.XANH.equals(x.getForeground()))
                    &&bars.stream().anyMatch(x->PhongCachLamSang.TOT.equals(x.getForeground())&&x.getValue()==33),
                    "Thanh chuyên môn và tài chính tách màu, tỷ lệ dựa trên số tiền đã thu");
            return null;
        });
        edt(()->{ui.setSize(1000,460);layout(ui);return null;});
        render(ui,1000,460,"nha-si-phac-do-ngang.png");
        edt(()->{
            var cards=(JPanel)get(ui,"danhSachCard");
            var thanh=children(cards).stream().filter(JProgressBar.class::isInstance)
                    .map(JProgressBar.class::cast).toList();
            ok(thanh.size()==2&&thanh.stream().allMatch(bar->bar.getWidth()>0)
                    &&SwingUtilities.convertPoint(thanh.get(0),0,0,cards).y
                    ==SwingUtilities.convertPoint(thanh.get(1),0,0,cards).y,
                    "Hai thanh tiến độ trên thẻ nằm đúng một hàng ngang");
            ok(java.util.Arrays.stream(cards.getComponents()).filter(JPanel.class::isInstance)
                    .allMatch(c->c.getHeight()>=95&&c.getHeight()<170),"Card phác đồ có chiều cao tự nhiên");
            var ten=children(cards).stream().filter(x->x instanceof JLabel l&&l.getText().contains(dang.getTen()))
                    .map(JLabel.class::cast).findFirst().orElseThrow();
            ok(ten.getHeight()>=2*ten.getFontMetrics(ten.getFont()).getHeight(),
                    "Tên phác đồ dài có đủ chiều cao để xuống dòng");
            return null;
        });
    }

    private static void kiemTraChiTietPhacDo(boolean nativeUI) throws Exception {
        var p=phieu();
        var phien=new iuh.se.nhom19.utils.security.PhienDangNhap();
        phien.batDau(new TaiKhoan("TK-MAU","NV021","",true,p.getNhaSi()));
        var keHoach=new KeHoachDieuTri();keHoach.setMaKHDT("KH-MAU");keHoach.setTen("Điều trị tủy răng 11, 12");
        keHoach.setMaNhaSiLap("NV021");keHoach.setBatDau(p.getNgayKham());keHoach.setMaNVChotGia("NV021");
        keHoach.setLucChotGia(p.getNgayKham().atTime(9,0));keHoach.setTrangThai(iuh.se.nhom19.entity.enums.TrangThaiKeHoach.DANG_THUC_HIEN);
        var dot=new DotDieuTri();dot.setMaDot("DT-MAU");dot.setThuTu(1);dot.setTen("Điều trị răng 11");
        dot.setTrangThai(iuh.se.nhom19.entity.enums.TrangThaiDot.HOAN_THANH);
        var gia=new BigDecimal("900000");
        dot.setChiPhiDuKien(gia);
        dot.setBaoGia(List.of(new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",gia,1,DichVu.PhamVi.RANG,Set.of(11),null)));
        dot.setCacBuoi(List.of(new BuoiDieuTri("BUOI-1",dot.getMaDot(),1,"Bảo tồn răng","Đã ghi nhận kết quả",List.of("DV023"),
                30,p.getNgayKham(),null,"",false,"PK-TRUOC","DA_KHAM",null,null,null,null)));
        var d2=new DotDieuTri();d2.setMaDot("DT-2");d2.setThuTu(2);d2.setTen("Điều trị răng 12");
        d2.setChiPhiDuKien(gia);
        d2.setBaoGia(List.of(new DongBaoGiaDieuTri("DV023","Điều trị tủy","Răng",gia,1,DichVu.PhamVi.RANG,Set.of(12),null)));
        d2.setCacBuoi(List.of(new BuoiDieuTri("BUOI-2",d2.getMaDot(),1,"Điều trị tiếp","",List.of("DV023"),
                30,null,null,"",false,null,null,null,null,null,null)));
        keHoach.setCacDot(List.of(dot,d2));
        var daLuu=new java.util.concurrent.atomic.AtomicReference<KeHoachDieuTri>();
        var soLanLuu=new AtomicInteger();
        var kh=new KeHoachDieuTriBUS(phien){
            @Override public List<KeHoachDieuTri> lay(String id){return List.of(daLuu.get()==null?keHoach:daLuu.get());}
            @Override public Set<String> dichVuDuocSua(String id,String ma){return Set.of();}
            @Override public KeHoachDieuTri chinhSuaDaXacNhan(String id,KeHoachDieuTri nhap,
                    List<DichVuChinhSua> thayDoi,String lyDo){
                soLanLuu.incrementAndGet();daLuu.set(nhap);return nhap;
            }
        };
        var kham=new KhamBenhBUS(phien){
            @Override public DotDieuTriDAO.LienKet dotCuaLuot(String id){return null;}
            @Override public List<DichVu> layDichVuDangApDung(){return List.of();}
            @Override public List<DonViDieuTri> layDonViPhacDo(String id,String ma){return List.of();}
            @Override public List<SoDuKeHoach> laySoDuPhacDo(String id){
                return List.of(new SoDuKeHoach("KH-MAU",keHoach.getTen(),gia.add(gia),gia.add(gia),gia));
            }
        };
        var tc=new TaiChinhKeHoachBUS(phien){@Override public ChiTietGoi chiTietTheoPhieu(String id,String ma){
            var tong=gia.add(gia);
            return new ChiTietGoi(new SoDuKeHoach(ma,keHoach.getTen(),tong,tong,gia),
                    List.of(new PhanBoDot(dot.getMaDot(),dot.getTen(),true,gia,"Đã thanh toán",true),
                            new PhanBoDot(d2.getMaDot(),d2.getTen(),false,gia,"Chưa đến hạn",true)),BigDecimal.ZERO);
        }};
        var ui=edt(()->new PhacDoPanel(phien,p,"",true,List.of(),List.of(),null,false,
                a->{},b->{},c->{},kh,kham,tc,false));
        waitFor(()->coChu(ui,"1.800.000")&&nut(ui,"Xem chi tiết").isEnabled());
        edt(()->{
            var loc=(JComboBox<?>)get(ui,"locTrangThai");
            loc.setSelectedIndex(6);
            ok(coChu(ui,"Không có phác đồ phù hợp"),"Bộ lọc trạng thái lọc trên danh sách phác đồ");
            loc.setSelectedIndex(0);
            ok(nut(ui,"Tạm dừng").isEnabled()&&nut(ui,"+ Tạo phác đồ mới").isEnabled(),
                    "Tạo mới và tạm dừng là thao tác của danh sách");
            ok(children(ui).stream().filter(JComboBox.class::isInstance).count()==1,
                    "Danh sách dùng thẻ phác đồ và chỉ có bộ lọc trạng thái");
            nut(ui,"Xem chi tiết").doClick(0);
            return null;
        });
        var chiTiet=(JPanel)get(ui,"trangChiTiet");
        waitFor(()->get(ui,"chiTiet")!=null);
        edt(()->{ui.setSize(1060,560);layout(ui);return null;});
        render(ui,1060,560,"nha-si-chi-tiet-phac-do.png");
        edt(()->{
            var dsDot=children(chiTiet).stream().filter(JList.class::isInstance).map(JList.class::cast).findFirst().orElseThrow();
            var cuon=(JScrollPane)get(ui,"cuonChiTietDot");
            var bang=children(chiTiet).stream().filter(JTable.class::isInstance).map(JTable.class::cast)
                    .findFirst().orElseThrow();
            var thongTin=nut(chiTiet,"Thông tin phác đồ");
            var taiChinh=children(chiTiet).stream().filter(JPanel.class::isInstance).map(JPanel.class::cast)
                    .filter(pn->"tongQuanPhacDo".equals(pn.getName())).findFirst().orElseThrow();
            ok(taiChinh.getComponentCount()==4&&coChu(taiChinh,"Đã thanh toán ·"),
                    "Header phác đồ có bốn nhóm và gộp phần trăm vào khoản đã thanh toán");
            ok(dsDot.getVisibleRect().height>70&&cuon.getWidth()>dsDot.getWidth()
                    &&thongTin.isEnabled(),"Chi tiết có hai cột và nút xem thông tin");
            int dangChon=dsDot.getSelectedIndex();
            thongTin.doClick(0);layout(ui);
            ok(nut(chiTiet,"Thu gọn thông tin").isEnabled()&&dsDot.getSelectedIndex()==dangChon
                            &&coChu(chiTiet,"Cần thu hiện tại"),
                    "Mở thông tin inline giữ đợt đang chọn");
            nut(chiTiet,"Thu gọn thông tin").doClick(0);
            ok(!bang.getParent().getParent().getParent().isVisible(),
                    "Bảng dịch vụ mặc định thu gọn để ưu tiên các buổi điều trị");
            nut(chiTiet,"Mở rộng").doClick(0);
            return null;
        });
        render(ui,1060,560,"nha-si-chi-tiet-phac-do-mo-dich-vu.png");
        edt(()->{
            var bang=children(chiTiet).stream().filter(JTable.class::isInstance).map(JTable.class::cast)
                    .findFirst().orElseThrow();
            ok(bang.getVisibleRect().height>20&&nut(chiTiet,"Thu gọn").isEnabled(),
                    "Mở dịch vụ trong cột chi tiết đợt");
            nut(chiTiet,"Thu gọn").doClick(0);
            var thanh=children((JComponent)get(ui,"dauChiTiet")).stream().filter(JProgressBar.class::isInstance)
                    .map(JProgressBar.class::cast).toList();
            ok(thanh.size()==2&&thanh.stream().allMatch(bar->bar.getWidth()>0)
                    &&SwingUtilities.convertPoint(thanh.get(0),0,0,ui).y
                    ==SwingUtilities.convertPoint(thanh.get(1),0,0,ui).y,
                    "Hai thanh tổng quan của chi tiết cùng hàng ngang");
            ok(coChu(chiTiet,"Tiến độ điều trị")&&coChu(chiTiet,"Điều trị tiếp")&&coChu(chiTiet,"Tổng thời lượng dự kiến 30 phút"),
                    "Chi tiết mặc định chọn đợt kế tiếp và hiện tổng thời lượng của đợt");
            ok(nut(chiTiet,"Bắt đầu điều trị").isEnabled()&&nut(chiTiet,"Chỉnh sửa phác đồ").isEnabled()
                            &&children(chiTiet).stream().noneMatch(JComboBox.class::isInstance),
                    "Bắt đầu ở buổi hợp lệ và chỉnh sửa ở đầu chi tiết");
            var danhSach=children(chiTiet).stream().filter(JList.class::isInstance).map(JList.class::cast).findFirst().orElseThrow();
            danhSach.setSelectedIndex(0);
            ok(coChu(chiTiet,"Bảo tồn răng")&&!coChu(chiTiet,"Điều trị tiếp"),"Chọn đợt khác cập nhật bảng và timeline bên phải");
            danhSach.setSelectedIndex(0);
            ok(nut(chiTiet,"Xem phiếu khám").isEnabled(),"Buổi hoàn thành có thao tác xem phiếu ngay trên timeline");
            return null;
        });
        render(ui,1120,640,"phac-do-chi-tiet.png");
        kiemTraNutTheoKichThuoc(ui,"Chỉnh sửa phác đồ");
        edt(()->{
            var quay=children(chiTiet).stream().filter(JButton.class::isInstance).map(JButton.class::cast)
                    .filter(b->"Quay lại danh sách phác đồ".equals(b.getToolTipText())).findFirst().orElseThrow();
            ok(quay.getIcon()!=null&&quay.getIcon().getIconWidth()==19,"Nút quay lại dùng icon vector 19 px");
            quay.doClick(0);return null;
        });
        render(ui,1120,640,"phac-do-danh-sach.png");
        kiemTraNutTheoKichThuoc(ui,"Xem chi tiết");
        edt(()->{nut(ui,"Xem chi tiết").doClick(0);return null;});
        waitFor(()->get(ui,"chiTiet")!=null);
        edt(()->{
            var ds=children(chiTiet).stream().filter(JList.class::isInstance).map(JList.class::cast).findFirst().orElseThrow();
            ds.setSelectedIndex(1);
            nut(chiTiet,"Chỉnh sửa phác đồ").doClick(0);
            return null;
        });
        waitFor(()->get(ui,"wizard") instanceof BaoGiaPhacDoPanel);
        var editor=(BaoGiaPhacDoPanel)get(ui,"wizard");
        edt(()->{
            ok((Integer)goiThu(editor,"viTriDotDangChon",new Class<?>[0])==1
                    &&((JPanel)get(editor,"thanhBuoc")).getParent()==null,"Mở Editor inline giữ đợt 2 và bỏ Stepper");
            nut(editor,"Sửa thông tin chung").doClick(0);
            text(editor,"ten").setText("Điều trị tủy đã cập nhật");
            nut(editor,"Kiểm tra & lưu thay đổi").doClick(0);
            ok(coChu(editor,"Áp dụng hoặc hủy thay đổi thông tin chung")&&soLanLuu.get()==0,
                    "Form chung chưa áp dụng ngăn xác nhận");
            nut(editor,"Áp dụng thông tin chung").doClick(0);
            nut(editor,"Kiểm tra & lưu thay đổi").doClick(0);
            ok(coChu(editor,"Những thay đổi trong phác đồ (1)")&&soLanLuu.get()==0,"Mở xác nhận từ chênh lệch một trường, chưa lưu");
            var luu=nut(editor,"Xác nhận lưu");
            luu.doClick(0);luu.doClick(0);
            return null;
        });
        waitFor(()->get(ui,"wizard")==null&&daLuu.get()!=null&&coChu(chiTiet,"Điều trị tủy đã cập nhật"));
        edt(()->{
            var ds=children(chiTiet).stream().filter(JList.class::isInstance).map(JList.class::cast).findFirst().orElseThrow();
            ok(ds.getSelectedIndex()==1&&soLanLuu.get()==1&&keHoach.getTen().equals("Điều trị tủy răng 11, 12"),
                    "Lưu thành công một lần, giữ đợt 2 và snapshot gốc");
            return null;
        });
        if(nativeUI)kiemTraSuaPhacDo(keHoach,p.getNgayKham());
    }

    private static void kiemTraSuaPhacDo(KeHoachDieuTri k,LocalDate ngayKham)throws Exception {
        var tuongLai=k.getCacDot().get(1).getCacBuoi().getFirst();
        k.getCacDot().get(1).setTen("Điều trị và phục hồi răng theo dõi bổ sung sau lần khám ban đầu");
        k.setChiPhiDuKien(new BigDecimal("1800000"));
        var dv=new DichVu("DV-CG","Lấy cao răng","Lần",new BigDecimal("250000"),30,"",true);
        var p=edt(()->new BaoGiaPhacDoPanel(k,List.of(dv),List.of(),"Nha sĩ thử",false,"Bệnh nhân thử",PHIEU,ngayKham,""));
        edt(()->{
            goiThu(p,"chonDotTuChiTiet",new Class<?>[]{String.class},k.getCacDot().get(1).getMaDot());
            var tong=new SoDuKeHoach(k.getMaKHDT(),k.getTen(),k.getChiPhiDuKien(),k.getChiPhiDuKien(),new BigDecimal("900000"));
            goiThu(p,"choCapNhatDichVu",new Class<?>[]{Set.class,SoDuKeHoach.class,boolean.class},Set.of(tuongLai.maBuoi()+":DV023"),tong,true);
            var h=new HoaDon();
            h.setMaHD("HD-DA-LAP");h.setLoaiHoaDon(iuh.se.nhom19.entity.enums.LoaiHoaDon.PHAC_DO);
            goiThu(p,"napTaiChinh",new Class<?>[]{TaiChinhKeHoachBUS.ChiTietGoi.class},new TaiChinhKeHoachBUS.ChiTietGoi(tong,List.of(),BigDecimal.ZERO,true,
                    "Đang điều trị",true,true,h,List.of(),List.of()));
            return null;
        });
        var daGhi=new AtomicBoolean(false);
        SwingUtilities.invokeLater(()->PhacDoPanel.moFormBaoGia(null,p,"Chỉnh sửa phác đồ",(input,gui)->{
            throw new java.sql.SQLException("Lỗi lưu kiểm thử");
        },moi->daGhi.set(true)));
        waitFor(()->p.isShowing());
        var dialog=SwingUtilities.getWindowAncestor(p);
        try{
            edt(()->{
                var ten=(JTextField)get(p,"ten");
                ok(ten.getText().equals(k.getTen()),"Chỉnh sửa tự điền tên phác đồ đã xác nhận");
                ok(!((JPanel)get(p,"thongTinEditor")).isVisible()&&((JPanel)get(p,"thanhBuoc")).getParent()==null
                        &&!nut(p,"Kiểm tra & lưu thay đổi").isEnabled(),"Editor mở thẳng đợt và buổi, chưa có thay đổi cần lưu");
                ok((Integer)goiThu(p,"viTriDotDangChon",new Class<?>[0])==1,"Editor mở đúng đợt đã chọn");
                nut(p,"Sửa thông tin chung").doClick(0);
                ten.setText("Nội dung tạm");
                nut((JPanel)get(p,"thongTinEditor"),"Hủy thay đổi").doClick(0);
                ok(ten.getText().equals(k.getTen())&&!((JPanel)get(p,"thongTinEditor")).isVisible(),
                        "Hủy form thông tin chung chỉ bỏ nội dung chưa áp dụng");
                nut(p,"Sửa thông tin chung").doClick(0);
                ten.setText("Tên thử khi lưu thất bại");
                return null;
            });
            render(p,p.getWidth(),p.getHeight(),"treatment-plan-editor-general.png");
            edt(()->{
                nut(p,"Áp dụng thông tin chung").doClick(0);
                ok(!((JPanel)get(p,"thongTinEditor")).isVisible()&&coChu(p,"Tên thử khi lưu thất bại"),
                        "Áp dụng thông tin chung cập nhật tiêu đề và giữ Editor");
                goiThu(p,"chonDotTuChiTiet",new Class<?>[]{String.class},k.getCacDot().getFirst().getMaDot());
                var hoanThanh=children((JPanel)get(p,"chiTietDot")).stream().filter(JToggleButton.class::isInstance)
                        .map(JToggleButton.class::cast).findFirst().orElseThrow();
                ok(!hoanThanh.isSelected(),"Editor mặc định thu gọn buổi hoàn thành");
                hoanThanh.doClick(0);
                ok(children((JPanel)get(p,"chiTietDot")).stream().filter(x->x instanceof JButton b&&b.getToolTipText()!=null
                        &&(b.getToolTipText().startsWith("Sửa phạm vi")||b.getToolTipText().startsWith("Bỏ dịch vụ")))
                                .noneMatch(Component::isEnabled),
                        "Giữ khóa các dòng giá đã xác nhận ở buổi hoàn thành");
                goiThu(p,"chonDotTuChiTiet",new Class<?>[]{String.class},k.getCacDot().get(1).getMaDot());
                ok(nut(p,"+ Thêm dịch vụ vào buổi này").isEnabled(),"Editor thêm dịch vụ ngay tại buổi tương lai");
                ok(coChu(p,"Chi phí ban đầu")&&coChu(p,"Chênh lệch")&&coChu(p,"Tổng sau chỉnh sửa"),
                        "Footer hiển thị ba giá trị điều chỉnh");
                ok(coChu(p,"0 đ"),"Chênh lệch khi chưa thay giá bằng 0");
                return null;
            });
            render(p,p.getWidth(),p.getHeight(),"treatment-plan-editor.png");
            edt(()->{
                var ds=(JPanel)get(p,"danhSachDot");
                var cardDai=(JPanel)ds.getComponent(2);
                ok(cardDai.getHeight()>ds.getComponent(0).getHeight()&&cardDai.getHeight()<=150,
                        "Tên đợt dài xuống dòng, chiều cao card theo nội dung");
                nut(p,"+ Thêm đợt").doClick(0);
                var them=(JButton)children(ds).stream().filter(x->x instanceof JButton b
                        &&"Thao tác đợt 3".equals(b.getAccessibleContext().getAccessibleName())).findFirst().orElseThrow();
                layout(ds);
                ok(them.getPreferredSize().height==28,"Nút ba chấm có kích thước riêng, không cao bằng thẻ đợt");
                Object dotMoi=get(p,"dotDangMo");
                them.doClick(0);
                ok(dotMoi==get(p,"dotDangMo"),"Mở menu giữ nguyên đợt đang chọn");
                var menu=java.util.Arrays.stream(MenuSelectionManager.defaultManager().getSelectedPath())
                        .filter(JPopupMenu.class::isInstance).map(JPopupMenu.class::cast).findFirst().orElseThrow();
                for(var item:menu.getComponents())if(item instanceof JMenuItem m&&"Bỏ đợt".equals(m.getText())){
                    m.doClick(0);break;
                }
                MenuSelectionManager.defaultManager().clearSelectedPath();
                return null;
            });
            SwingUtilities.invokeLater(()->nut(p,"+ Thêm dịch vụ vào buổi này").doClick(0));
            waitFor(()->java.util.Arrays.stream(dialog.getOwnedWindows()).anyMatch(w->w instanceof JDialog d&&d.isShowing()
                    &&"Thêm dịch vụ vào buổi này".equals(d.getTitle())));
            var form=java.util.Arrays.stream(dialog.getOwnedWindows()).filter(JDialog.class::isInstance)
                    .map(JDialog.class::cast).filter(d->d.isShowing()&&"Thêm dịch vụ vào buổi này".equals(d.getTitle()))
                    .findFirst().orElseThrow();
            edt(()->{
                var combo=children(form).stream().filter(JComboBox.class::isInstance).map(JComboBox.class::cast)
                        .filter(c->c.getItemCount()>1&&c.getItemAt(1) instanceof DichVu).findFirst().orElseThrow();
                combo.setSelectedIndex(1);
                nut(form,"Thêm dịch vụ").doClick(0);
                return null;
            });
            waitFor(()->!form.isShowing());
            edt(()->{
                ok(coChu(p,"+250.000 đ")&&doiDichVuThu(p).getFirst().maBuoi().equals(tuongLai.maBuoi()),
                        "Thêm dịch vụ vào đúng buổi, chi phí tăng một lần");
                var bo=children(p).stream().filter(x->x instanceof JButton b&&b.isShowing()&&"Bỏ dịch vụ".equals(b.getToolTipText()))
                        .map(JButton.class::cast).findFirst().orElseThrow();
                bo.doClick(0);
                ok(coChu(p,"−650.000 đ")&&coChu(p,"1.150.000 đ"),"Bỏ dịch vụ chưa làm cập nhật chênh lệch và tổng");
                nut(p,"Kiểm tra & lưu thay đổi").doClick(0);
                ok(coChu(p,"Những thay đổi trong phác đồ")&&coChu(p,"Tên thử khi lưu thất bại")
                        &&coChu(p,"Thêm dịch vụ")&&coChu(p,"Bỏ dịch vụ"),"Bước 3 hiển thị thay đổi thật");
                nut(p,"Tiếp tục chỉnh sửa").doClick(0);
                ok(nut(p,"+ Thêm dịch vụ vào buổi này").isEnabled()&&nut(p,"Hủy").isShowing()&&doiDichVuThu(p).size()==2,
                        "Quay lại giữ đợt chọn, dịch vụ bản nháp và nút hủy");
                nut(p,"Kiểm tra & lưu thay đổi").doClick(0);
                return null;
            });
            render(p,p.getWidth(),p.getHeight(),"treatment-plan-editor-review.png");
            kiemTraChanDialog((JDialog)dialog,"Xác nhận lưu");
            edt(()->{
                var lyDo=(JTextField)get(p,"lyDoHoaDon");
                ok(coChu(p,"HD-DA-LAP")&&coChu(p,"Dịch vụ bổ sung")&&coChu(p,"Dịch vụ loại bỏ")&&lyDo.isShowing(),
                        "Bước xác nhận sửa hóa đơn hiển thị tác động và ô lý do");
                nut(p,"Xác nhận lưu").doClick(0);
                ok(coChu(p,"Nhập lý do điều chỉnh hóa đơn"),"Điều chỉnh giá yêu cầu lý do trước khi gửi");
                lyDo.setText("Thay dịch vụ theo xác nhận của bệnh nhân");
                nut(p,"Xác nhận lưu").doClick(0);
                return null;
            });
            waitFor(()->coChu(p,"Lỗi lưu kiểm thử"));
            edt(()->{
                ok(dialog.isShowing()&&!daGhi.get()&&"Tên thử khi lưu thất bại".equals(((JTextField)get(p,"ten")).getText()),
                        "Lỗi lưu giữ form và dữ liệu nhập, chưa thực hiện callback thành công");
                return null;
            });
            edt(()->{nut(p,"Tiếp tục chỉnh sửa").doClick(0);return null;});
            SwingUtilities.invokeLater(()->nut(p,"Hủy").doClick(0));
            var hopThoat=new java.util.concurrent.atomic.AtomicReference<JOptionPane>();
            waitFor(()->{
                for(var w:dialog.getOwnedWindows())if(w.isShowing())for(var c:children(w))if(c instanceof JOptionPane op){
                    hopThoat.set(op);return true;
                }
                return false;
            });
            edt(()->{hopThoat.get().setValue(hopThoat.get().getOptions()[1]);return null;});
            waitFor(()->!dialog.isShowing());
            ok(!daGhi.get()&&k.getTen().equals("Điều trị tủy răng 11, 12"),"Xác nhận hủy giữ phác đồ đã lưu");
        }finally{edt(()->{dialog.dispose();return null;});}
    }

    private static void kiemTraHangChoDatLich()throws Exception {
        var ngay=LocalDate.of(2026,12,7);
        var dv=List.of(new DichVuLichHen("DV001","Khám răng",30));
        var theoPhacDo=new DeXuatTaiKham("DX1","BN1","PK1","NV021","DT1",ngay,null,30,
                "Hoàn tất điều trị tủy răng 11",null,"CHO_DAT_LICH","Trần Minh An","0900000021",dv,
                "Điều trị tủy","Đợt 2","BU2","Buổi 2","Nguyễn Minh Khang",ngay.atStartOfDay(),false,"LH1");
        var docLap=new DeXuatTaiKham("DX2","BN2","PK2","NV021",null,ngay.plusDays(1),null,30,
                "Kiểm tra sau nhổ răng",null,"CHO_DAT_LICH","Nguyễn Thảo Vy","0900000022",dv);
        var fake=new DeXuatTaiKhamBUS(null){
            @Override public List<DeXuatTaiKham> danhSach(){return List.of(theoPhacDo,docLap);}
        };
        var daChon=new java.util.concurrent.atomic.AtomicReference<DeXuatTaiKham>();
        var ui=edt(()->taoThu(DeXuatTaiKhamPanel.class,new Class<?>[]{PhienDangNhap.class,String.class,Consumer.class,DeXuatTaiKhamBUS.class},
                null,"",(Consumer<DeXuatTaiKham>)daChon::set,fake));
        var bang=(JTable)get(ui,"bang");
        waitFor(()->bang.getRowCount()==2);
        render(ui,1050,480,"cho-dat-lich-1366.png");
        edt(()->{
            int cotTrangThai=bang.getColumn("Trạng thái").getModelIndex();
            int cotNguon=bang.getColumn("Nguồn").getModelIndex();
            ok("Yêu cầu đổi lịch".equals(bang.getValueAt(0,cotTrangThai))
                    &&"Tái khám".equals(bang.getValueAt(1,cotNguon)),
                    "Chờ đặt lịch tự tải chung hai nguồn và hiển thị yêu cầu đổi lịch");
            bang.setRowSelectionInterval(0,0);
            nut(ui,"Đổi lịch").doClick(0);
            ok(theoPhacDo.equals(daChon.get()),"Đổi lịch trả đúng yêu cầu và mã lịch chính thức cho form đặt lịch");
            return null;
        });
    }

    private static KeHoachDieuTri docWizardThu(BaoGiaPhacDoPanel wizard) throws ReflectiveOperationException {
        return (KeHoachDieuTri)goiThu(wizard,"docForm",new Class<?>[0]);
    }

    @SuppressWarnings("unchecked")
    private static List<BuoiDieuTri> cacBuoiThu(JPanel editor) throws ReflectiveOperationException {
        return (List<BuoiDieuTri>)goiThu(editor,"doc",new Class<?>[0]);
    }

    @SuppressWarnings("unchecked")
    private static List<KeHoachDieuTriBUS.DichVuChinhSua> doiDichVuThu(BaoGiaPhacDoPanel wizard)
            throws ReflectiveOperationException {
        return (List<KeHoachDieuTriBUS.DichVuChinhSua>)goiThu(wizard,"thayDoiDichVu",new Class<?>[0]);
    }

    @FunctionalInterface
    private interface AnhQRThu {
        BufferedImage tai(String maHD,BigDecimal soTien) throws Exception;
    }

    private static ThuNganGUI taoThuNganThu(ThuNganBUS bus,AnhQRThu nguon) throws ReflectiveOperationException {
        var kieu=Class.forName(ThuNganGUI.class.getName()+"$NguonAnhQR");
        Object proxy=java.lang.reflect.Proxy.newProxyInstance(kieu.getClassLoader(),new Class<?>[]{kieu},
                (dich,ham,thamSo)->nguon.tai((String)thamSo[0],(BigDecimal)thamSo[1]));
        return taoThu(ThuNganGUI.class,new Class<?>[]{PhienDangNhap.class,ThuNganBUS.class,kieu},null,bus,proxy);
    }

    private static JPanel taoFormThanhToanThu(ThuNganGUI thu,HoaDon hd,String tieuDe,Runnable dong,Runnable sauKhiThu)
            throws ReflectiveOperationException {
        return (JPanel)goiThu(thu,"taoFormThanhToan",new Class<?>[]{HoaDon.class,String.class,Runnable.class,Runnable.class},
                hd,tieuDe,dong,sauKhiThu);
    }

    private static void kiemTraKichThuocWizard(JComponent ui,JFrame cuaSo,String buoc,String nut) throws Exception{
        double scale=cuaSo==null?1:cuaSo.getGraphicsConfiguration().getDefaultTransform().getScaleX();
        for(int[] manHinh:new int[][]{{1366,768},{1600,900},{1920,1080}}){
            int rong=(int)(manHinh[0]/scale)-248,cao=(int)(manHinh[1]/scale)-140;
            if(cuaSo!=null)edt(()->{
                var vien=cuaSo.getInsets();
                cuaSo.setSize(rong+vien.left+vien.right,cao+vien.top+vien.bottom);
                cuaSo.validate();return null;
            });
            render(ui,rong,cao,"wizard-"+buoc+"-"+manHinh[0]+"-"+Math.round(scale*100)+".png");
            edt(()->{
                var b=nut(ui,nut);
                var r=SwingUtilities.convertRectangle(b.getParent(),b.getBounds(),ui);
                ok(b.getVisibleRect().contains(0,0,b.getWidth(),b.getHeight())&&b.getWidth()>=b.getMinimumSize().width
                                &&new java.awt.Rectangle(0,0,ui.getWidth(),ui.getHeight()).contains(r)
                                &&!SwingUtilities.isDescendingFrom(b,(JComponent)get(ui,"cards")),
                        "Footer bước "+buoc+" hiển thị đủ tại "+manHinh[0]+"×"+manHinh[1]+" @"+Math.round(scale*100)+"%");
                if(buoc.equals("dot-va-buoi")){
                    var trai=(JScrollPane)get(ui,"cuonDot");var phai=(JScrollPane)get(ui,"cuonChiTietDot");
                    var cards=(JPanel)get(ui,"cards");
                    double tyLe=(double)trai.getWidth()/(trai.getWidth()+phai.getWidth());
                    ok(phai.getHeight()>=cards.getHeight()-30&&tyLe>.19&&tyLe<.27
                                    &&SwingUtilities.getAncestorOfClass(JScrollPane.class,phai)==null
                                    &&SwingUtilities.getAncestorOfClass(JScrollPane.class,trai)==null,
                            "Bước 2 lấp đầy chiều cao và chỉ cuộn độc lập hai cột");
                }
                return null;
            });
        }
    }

    private static void kiemTraWizardTrongTrang(KhamBenhGUI kham,NhanVien nhaSi)throws Exception{
        double scale=java.awt.GraphicsEnvironment.isHeadless()?1:
                java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                        .getDefaultConfiguration().getDefaultTransform().getScaleX();
        var nhanVien=new NhanVien();nhanVien.setMaNV("NV-QA-WIZARD");nhanVien.setHoTen(nhaSi.getHoTen());
        nhanVien.setChucVu(iuh.se.nhom19.entity.enums.ChucVu.NHA_SI);
        var sidebar=edt(()->KiemThuSidebar.taoSidebarThu(nhanVien));
        var trang=edt(()->{
            var p=new JPanel(new java.awt.BorderLayout());
            p.add(sidebar,java.awt.BorderLayout.WEST);p.add(kham);
            return p;
        });
        for(boolean gon:new boolean[]{false,true}){
            edt(()->{KiemThuSidebar.datThuGonThu(sidebar,gon);return null;});
            int rong=(int)(1366/scale),cao=(int)(768/scale)-38;
            render(trang,rong,cao,"wizard-inline-1366-"+Math.round(scale*100)+(gon?"-gon":"-rong")+".png");
            edt(()->{
                var phac=(PhacDoPanel)get(kham,"phacDoTab");
                var wizard=(BaoGiaPhacDoPanel)get(phac,"wizard");
                var canhBao=(JLabel)get(kham,"canhBao");
                var nut=nut(wizard,"Tiếp theo");
                int rongMenu=sidebar.getWidth();
                var stt=(JLabel)get(kham,"soThuTu");
                var le=stt.getInsets();
                boolean sttDu="021".equals(stt.getText())&&stt.getWidth()-le.left-le.right>=
                        stt.getFontMetrics(stt.getFont()).stringWidth(stt.getText());
                ok((gon?rongMenu<100:rongMenu>190)&&canhBao.getHeight()>0&&sttDu
                                &&canhBao.getText().contains("Penicillin")&&nut.getVisibleRect().height==nut.getHeight(),
                        "Wizard inline giữ cảnh báo và footer khi sidebar "+(gon?"thu gọn":"mở rộng"));
                return null;
            });
        }
        edt(()->{trang.remove(kham);return null;});
    }

    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(System.out,true,java.nio.charset.StandardCharsets.UTF_8));
        Files.createDirectories(OUT);
        edt(()->{GiaoDienChung.caiDat();return null;});
        kiemTraBangChoKham();
        kiemTraChinhNhaVaThuMotPhan();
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
        ok(KhamBenhBUS.chanDoanTuRang("",List.of(new TinhTrangRang(12,null,"Sâu răng","Ghi nhận","Mặt xa")))
                .equals("Răng 12: Sâu răng · Mặt xa"),"Chẩn đoán tự động gồm tình trạng và ghi chú răng");
        var form=edt(()->new DichVuLanKhamPanel(List.of(tram,layCao),null,false,List.of(rang16,rang26,rang27),List.of()));
        edt(()->{
            var dv=(JComboBox<?>)get(form,"dichVu");
            var luu=nut(form,"Thêm dịch vụ");
            ok(GiaoDienChung.NEN.equals(form.getBackground())&&Color.WHITE.equals(dv.getBackground())
                    &&!luu.isEnabled()&&GiaoDienChung.VIEN.equals(luu.getBackground()),
                    "Modal dùng nền sáng, ô chọn trắng và nút chưa khả dụng theo bảng màu hệ thống");
            dv.setSelectedItem(tram);
            ok(!nut(form,"Thêm dịch vụ").isEnabled(),"Trám không thể lưu khi chưa chọn răng");
            nut(form,"Chọn răng có chẩn đoán").doClick(0);
            ok(((JSpinner)get(form,"soLuong")).getValue().equals(2)
                    &&form.dichVu().rang().equals(Set.of(16,26))&&coChu(form,"700.000"),
                    "Chọn trực tiếp hai răng, hiển thị số lượng và giá 700.000 đ");
            ok(luu.isEnabled()&&Color.WHITE.equals(luu.getForeground())
                    &&GiaoDienChung.CHU_DAO.equals(luu.getBackground()),"Nút thêm khả dụng dùng nền xanh chữ trắng");
            ok(coChu(form,"Đã chọn · 2 răng"),"Danh sách tóm tắt tự cập nhật số răng được chọn");
            ok(children(form).stream().anyMatch(c->c instanceof JToggleButton b&&b.getText().equals("16")
                            &&BoChonPhamViRang.DA_GHI.equals(b.getBackground()))
                    &&children(form).stream().anyMatch(c->c instanceof JToggleButton b&&b.getText().equals("28")
                            &&Color.WHITE.equals(b.getBackground())),
                    "Sơ đồ dùng nền vàng cho răng đã ghi nhận và trắng cho răng chưa ghi");
            var tinhTrang=(JComboBox<?>)get(form,"tinhTrangRang");
            var ghiChu=text(form,"ghiChuRang");
            ghiChu.setText("Ghi nhận riêng răng 16");
            nut(form,"26   Răng hàm lớn").doClick(0);
            ok("Răng mẻ".equals(tinhTrang.getSelectedItem())&&ghiChu.getText().isEmpty(),
                    "Chuyển răng hiển thị tình trạng và ghi chú riêng");
            tinhTrang.setSelectedItem("Mòn răng");
            ghiChu.setText("Ghi nhận riêng răng 26");
            nut(form,"16   Răng hàm lớn").doClick(0);
            var banNhap=form.dichVu().ghiNhan();
            ok("Ghi nhận riêng răng 16".equals(ghiChu.getText())&&banNhap.size()==2
                    &&banNhap.get(0).soRangFDI()==16&&banNhap.get(1).tinhTrang().equals("Mòn răng"),
                    "Bản nháp giữ độc lập từng răng khi đổi lựa chọn");
            var xoa16=children(form).stream().filter(JButton.class::isInstance).map(JButton.class::cast)
                    .filter(b->"Bỏ răng 16".equals(b.getAccessibleContext().getAccessibleName())).findFirst().orElseThrow();
            xoa16.doClick(0);
            ok(form.dichVu().rang().equals(Set.of(26))&&coChu(form,"350.000"),"Bỏ một răng đồng bộ sơ đồ và tổng");
            ok(form.dichVu().ghiNhan().size()==1&&form.dichVu().ghiNhan().getFirst().soRangFDI()==26,
                    "Bỏ răng khỏi dịch vụ loại ghi nhận của răng đó khỏi lần lưu");
            nut(form,"Bỏ chọn tất cả").doClick(0);
            ok(!nut(form,"Thêm dịch vụ").isEnabled()&&coChu(form,"Chưa chọn răng điều trị."),"Bỏ chọn tất cả khóa lưu");
            dv.setSelectedItem(layCao);
            ok(nut(form,"Thêm dịch vụ").isEnabled()&&!((JPanel)get(form,"soDo")).isVisible(),
                    "Lấy cao răng cho lưu theo lần, ẩn sơ đồ FDI");
            return null;
        });
        var layCaoCoDinh=dichVu("DV002","Lấy cao răng","Lần",CAO_RANG,DichVu.PhamVi.KHONG);
        layCaoCoDinh.setMotLanCoDinh(true);
        edt(()->{
            var coDinh=new DichVuLanKhamPanel(List.of(layCaoCoDinh),null,false,List.of(),List.of());
            ((JComboBox<?>)get(coDinh,"dichVu")).setSelectedItem(layCaoCoDinh);
            ok(!((JPanel)get(coDinh,"oSoLuong")).isVisible()&&!((JPanel)get(coDinh,"vungHam")).isVisible()
                    &&!((JPanel)get(coDinh,"soDo")).isVisible()&&coDinh.dichVu().soLuong()==1&&coChu(coDinh,"250.000"),
                    "Lấy cao răng cố định 1 lần, ẩn số lượng và phạm vi");
            return null;
        });
        kiemTraWizard(layCao,rang16,rang26,java.util.Arrays.asList(args).contains("--native"));
        kiemTraMatDoPhacDo();
        kiemTraChiTietPhacDo(java.util.Arrays.asList(args).contains("--native"));


        edt(()->{
            var nhap=new DichVuLanKhamPanel(List.of(tram),null,true,List.of(rang16,rang26),List.of());
            var row=new DongBaoGiaDieuTri("DV003","Trám răng","Răng",new BigDecimal("350000"),3,
                    DichVu.PhamVi.RANG,Set.of(16,26,36),null);
            nhap.dienTheoPhacDo(List.of(new KhamBenhBUS.PhamViDot(row,Set.of(26,36),2)));
            ok(((JComboBox<?>)get(nhap,"dichVu")).getSelectedIndex()==-1&&
                            !((JPanel)get(nhap,"oSoLuong")).isVisible(),"Thêm dịch vụ từ phác đồ vẫn bắt đầu với lựa chọn trống");
            nhap.chonDichVu("DV003");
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
        var lienHienTai=new java.util.concurrent.atomic.AtomicReference<DotDieuTriDAO.LienKet>();
        var donVi=new java.util.concurrent.atomic.AtomicReference<List<DonViDieuTri>>(List.of());
        var phacDoChoTiepTuc=new java.util.concurrent.atomic.AtomicReference<KeHoachDieuTri>();
        var dsTiepTuc=new java.util.concurrent.atomic.AtomicReference<KhamBenhBUS.DuLieuTiepTuc>();
        var buoiDaGan=new java.util.concurrent.atomic.AtomicReference<String>();
        var coCaDangLam = new AtomicBoolean(false);
        var daSuaDichVu=new java.util.concurrent.atomic.AtomicReference<KhamBenhBUS.DichVuThucTe>();
        var fake=new KhamBenhBUS(null) {
            @Override public PhieuKham layPhieu(String ma){return p;}
            @Override public HoSoBenhAn layHoSo(String ma){return hs;}
            @Override public HoSoBenhAn luuTienSu(String ma,HoSoBenhAn cu,TienSuYKhoa nhap){
                if("Lỗi kiểm thử".equals(nhap.tienSu()))throw new IllegalArgumentException("Lỗi lưu hồ sơ");
                cu.setTienSuBenh(nhap.tienSu());cu.setTienSuDiUng(nhap.diUng());cu.setGhiChuCanhBao(nhap.canhBao());
                cu.setThuocDangDung(nhap.thuoc());cu.setTinhTrangDacBiet(nhap.dacBiet());cu.setTienSuNhaKhoa(nhap.nhaKhoa());
                return cu;
            }
            @Override public List<DichVu> layDichVuDangApDung(){return List.of(tram,layCao);}
            @Override public List<DichVuLichHen> layDangKy(String ma){throw new AssertionError("Màn khám không cần tải dịch vụ lịch hẹn");}
            @Override public List<PhieuKham> layLichSu(String ma,LocalDate a,LocalDate b){return List.of();}
            @Override public List<LuotLichSu> layLichSuEMR(String ma){
                var cu=phieu();cu.setMaPhieuKham("PK-CU");cu.setTrangThaiKham(TrangThaiKham.DA_KHAM);
                cu.setNgayKham(cu.getNgayKham().minusDays(2));
                cu.setThoiDiemTiepNhan(cu.getNgayKham().atTime(8,5));
                var gan=phieu();gan.setMaPhieuKham("PK-GAN");gan.setNgayKham(cu.getNgayKham());
                gan.setThoiDiemTiepNhan(gan.getNgayKham().atTime(16,25));
                gan.setTrangThaiKham(TrangThaiKham.DA_KHAM);gan.setChanDoan("Răng 26: Răng mẻ");
                var rang=new iuh.se.nhom19.dao.hosobenhan.SoDoRangDAO.GhiNhan(rang26,gan.getNgayKham().atTime(8,0),"Nha sĩ ghi nhận");
                return List.of(new LuotLichSu(cu,List.of(),null,null,List.of(),null),
                        new LuotLichSu(gan,List.of(rang),null,null,List.of(),TrangThaiHoaDon.CHUA_THANH_TOAN),
                        new LuotLichSu(p,List.of(),null,null,List.of(),null));
            }
            @Override public List<TinhTrangRang> layRangLichSu(String ma){return List.of();}
            @Override public List<KeHoachDieuTri> layPhacDo(String ma){
                if(phacDoChoTiepTuc.get()!=null)return List.of(phacDoChoTiepTuc.get());
                if(donVi.get().isEmpty())return List.of();
                var k=new KeHoachDieuTri();k.setMaKHDT("KH01");k.setTen("Điều trị và phục hồi răng 16");
                k.setMaNhaSiLap(p.getNhaSi().getMaNV());
                k.setTrangThai(TrangThaiKeHoach.DANG_THUC_HIEN);
                k.setLucChotGia(LocalDateTime.now());
                k.setChiPhiDuKien(new BigDecimal("700000"));
                var dot=new DotDieuTri();
                dot.setMaDot("DT03");dot.setThuTu(1);dot.setTrangThai(TrangThaiDot.DANG_THUC_HIEN);
                dot.setCacBuoi(List.of(new BuoiDieuTri("BU1","DT03",1,"Trám răng",null,List.of("DV003"),
                        30,null,null,null,true,PHIEU,"DANG_KHAM",null,null,null,null,null),
                        new BuoiDieuTri("BU2","DT03",2,"Kiểm tra răng 16",null,List.of(),
                                15,null,null,null,false,null,null,null,null,null,null,null)));
                k.setCacDot(List.of(dot));
                return List.of(k);
            }
            @Override public List<SoDuKeHoach> laySoDuPhacDo(String ma){
                return donVi.get().isEmpty()&&phacDoChoTiepTuc.get()==null?List.of():List.of(new SoDuKeHoach("KH01","Điều trị và phục hồi răng 16",
                        new BigDecimal("700000"),new BigDecimal("350000"),BigDecimal.ZERO));
            }
            @Override public boolean coTheSuaTienSu(String ma){return coCaDangLam.get();}
            @Override public DotDieuTriDAO.LienKet dotCuaLuot(String ma){return lienHienTai.get();}
            @Override public List<PhamViDot> layPhamViDot(String ma){return List.of();}
            @Override public List<DonViDieuTri> layDonViCuaBuoi(String ma){return donVi.get();}
            @Override public DuLieuTiepTuc layDuLieuTiepTuc(String ma){return dsTiepTuc.get();}
            @Override public DotDieuTriDAO.LienKet tiepTucPhacDo(String ma,String dot,String buoi,String lich,String lyDo,boolean thay){
                buoiDaGan.set(buoi);lienHienTai.set(lien);donVi.set(dsTiepTuc.get().donViTheoBuoi().getOrDefault(buoi,List.of()));
                return lien;
            }
            @Override public List<ChiTietPhieuKham> luuDichVuThucTe(String ma,DichVuThucTe dv){
                daSuaDichVu.set(dv);
                dongCu.setSoLuong(dv.soLuong());dongCu.setGhiChu(dv.ghiChu());
                return List.of(dongCu);
            }
            @Override public KiemTraKham xemTruoc(String ma,BanNhap b,boolean dot) {
                if(!donVi.get().isEmpty())return xemTruoc(ma,b,dot,java.util.Map.of());
                return new KiemTraKham(lien,chanDoanTuRang(b.nhapTay(),List.of(rang16,rang26)),CAO_RANG,
                        dot?new BigDecimal("300000"):null,
                        false,List.of(new ServiceSnapshot("CT1","DV002","Lấy cao răng","Lần",1,CAO_RANG,null,Set.of(),null,"")),
                        List.of(rang16,rang26),new TienDoDot(0,1,1,null,new BigDecimal("300000")));
            }
            @Override public KiemTraKham xemTruoc(String ma,BanNhap b,boolean dot,java.util.Map<String,DonViDieuTri.KetQua> kq){
                var u=donVi.get().getFirst();
                var tt=kq.get(u.ma());
                return new KiemTraKham(lien,b.nhapTay(),CAO_RANG,
                        tt==DonViDieuTri.KetQua.HOAN_THANH?u.soTien():BigDecimal.ZERO,false,List.of(),List.of(),
                        null,true,donVi.get(),tt==null?java.util.Map.of():java.util.Map.of(u,tt));
            }
        };
        var fdi=new SoDoRangBUS(null) {
            @Override public List<TinhTrangRang> lay(String nguon,String ma){return List.of(rang16,rang26);}
        };
        var dx=new DeXuatTaiKhamBUS(null) { @Override public List<DeXuatTaiKham> theoPhieu(String x){return List.of();} };
        var kham=edt(()->new KhamBenhGUI(null,PHIEU,()->{},fake,fdi,dx));
        waitFor(()->coChu(kham,"Penicillin"));
        edt(()->{
            ok(coChu(kham,"Đang khám · Chỉ đọc") && nut(kham,"Kiểm tra lại ca làm").isEnabled(),
                    "Phiếu đang khám ngoài ca là chỉ đọc và có nút kiểm tra lại");
            coCaDangLam.set(true);
            nut(kham,"Kiểm tra lại ca làm").doClick(0);
            return null;
        });
        waitFor(()->children(kham).stream().anyMatch(x -> x instanceof JButton b && b.getText().equals("Kiểm tra & hoàn tất")));
        edt(()->{
            ok(nut(kham,"Kiểm tra & hoàn tất").isEnabled(),"Vào ca hợp lệ có thể mở lại màn ghi và hoàn tất");
            ok("STT 021".equals(((JLabel)get(kham,"soThuTu")).getAccessibleContext().getAccessibleName())
                    &&PhongCachLamSang.html(p.getBenhNhan().getHoTen()).equals(((JLabel)get(kham,"ten")).getText())
                    && coChu(kham,PHIEU) && !coChu(kham,"Dịch vụ dự kiến từ lịch hẹn"),
                    "Màn khám tách thẻ STT, họ tên và thông tin phiếu");
            ok(children(kham).stream().filter(JTable.class::isInstance).count()==1
                    &&!((JPanel)get(kham,"cardPhacDo")).isVisible(),
                    "Khám thường chỉ có một bảng và ẩn card phác đồ");
            var bang=(JTable)get(kham,"dichVuBang");
            var sua=nut(kham,"Sửa");
            ok(!sua.isEnabled(),"Sửa dịch vụ bị khóa khi chưa chọn dòng");
            bang.setRowSelectionInterval(0,0);
            ok(sua.isEnabled(),"Chọn dòng dịch vụ mở nút Sửa dịch vụ");
            ok(nut(kham,"Chuyển sang phác đồ").isEnabled(),"Dịch vụ tính riêng có thể chuyển sang phác đồ");
            return null;
        });
        kiemTraThongTinBenhNhan(kham,p);
        kiemTraDaiSucKhoe(kham,hs);
        if(java.util.Arrays.asList(args).contains("--native")){
            SwingUtilities.invokeLater(()->nut(kham,"Sửa").doClick(0));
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
            SwingUtilities.invokeLater(()->nut(kham,"+ Thêm dịch vụ").doClick(0));
            waitFor(()->get(kham,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
            var formHen=edt(()->children((JDialog)get(kham,"cuaSoPhu")).stream().filter(DichVuLanKhamPanel.class::isInstance)
                    .map(DichVuLanKhamPanel.class::cast).findFirst().orElseThrow());
            edt(()->{
                ((JComboBox<?>)get(formHen,"dichVu")).setSelectedItem(tram);
                ok(((JComboBox<?>)get(formHen,"dichVu")).getSelectedItem()==tram,"Thêm dịch vụ thực tế từ danh mục");
                ((JToggleButton)children(formHen).stream().filter(x->x instanceof JToggleButton b&&b.getText().equals("16"))
                        .findFirst().orElseThrow()).doClick(0);
                ok(nut(formHen,"Thêm dịch vụ").isEnabled()&&formHen.dichVu().ghiNhan().isEmpty(),
                        "Chọn răng để thêm dịch vụ không tạo ghi nhận bệnh án");
                return null;
            });
            var dialogDichVu=(JDialog)get(kham,"cuaSoPhu");
            kiemTraChanDialog(dialogDichVu,"Thêm dịch vụ");
            if(!"1.25".equals(System.getProperty("sun.java2d.uiScale")))
                render(dialogDichVu.getContentPane(),dialogDichVu.getWidth(),dialogDichVu.getHeight(),"them-dich-vu-modal.png");
            edt(()->{
                ((JComboBox<?>)get(formHen,"phuongAn")).setSelectedIndex(1);
                ok(nut(formHen,"Tạo phác đồ").isEnabled()&&formHen.dichVu().rang().equals(Set.of(16)),
                        "Chuyển phương án giữ răng đã chọn");
                return null;
            });
            SwingUtilities.invokeLater(()->nut(formHen,"Tạo phác đồ").doClick(0));
            var cuaSo=new java.util.concurrent.atomic.AtomicReference<JDialog>();
            waitFor(()->{
                for(var w:java.awt.Window.getWindows())if(w instanceof JDialog d&&d.isShowing()&&"Tạo phác đồ từ dịch vụ".equals(d.getTitle())){
                    cuaSo.set(d);return true;
                }
                return false;
            });
            var wizard=edt(()->children(cuaSo.get()).stream().filter(BaoGiaPhacDoPanel.class::isInstance)
                    .map(BaoGiaPhacDoPanel.class::cast).findFirst().orElseThrow());
            try{
                edt(()->{
                    var gia=docWizardThu(wizard).getCacDot().getFirst().getBaoGia().getFirst();
                    ok(gia.maDV().equals("DV003")&&gia.rang().equals(Set.of(16))&&gia.soLuong()==1
                            &&gia.thanhTien().compareTo(new BigDecimal("350000"))==0,
                            "Phác đồ ba bước nhận dịch vụ, răng và giá tự động từ lịch hẹn qua lượt khám");
                    nut(wizard,"Tiếp theo").doClick(0);
                    return null;
                });
                render(wizard,1080,680,"phac-do-tu-dich-vu.png");
            } finally {
                edt(()->{cuaSo.get().dispose();return null;});
            }
            edt(()->{
                ok(formHen.dichVu().rang().equals(Set.of(16))&&((JTable)get(kham,"dichVuBang")).getRowCount()==1,
                        "Đóng phác đồ giữ lựa chọn trên form dịch vụ và không phát sinh dòng khám lẻ");
                ((JDialog)get(kham,"cuaSoPhu")).dispose();return null;
            });
        }
        edt(()->{
            ((JTextArea)get(kham,"ghiChu")).setText("Theo dõi");
            ok(get(kham,"chanDoan").equals("Răng 16: Sâu răng\nRăng 26: Răng mẻ")
                    &&coChu(kham,"Sâu răng")&&coChu(kham,"Răng mẻ")
                    &&!coChu(kham,"Chẩn đoán bổ sung")&&!coChu(kham,"Đơn thuốc")
                    &&coChu((JPanel)goiThu(kham,"noiDungThongTinBenhNhan",new Class<?>[0]),"Lý do khám"),
                    "Màn khám có lý do khám và một vùng chẩn đoán tự động");
            ok(((JTabbedPane)get(kham,"cacTab")).getSelectedIndex()==0,"Màn khám mở đúng bản nhập của tab Khám bệnh");
            return null;
        });
        var cacTab=(JTabbedPane)get(kham,"cacTab");
        var hoSo=(HoSoBenhAnPanel)get(kham,"hoSoTab");
        var tienSu=(JComponent)get(hoSo,"tienSu");
        var lamSan=(JTextArea)get(kham,"lamSan");
        edt(()->{
            ok(cacTab.getTabCount()==3&&cacTab.getSelectedIndex()==0
                    &&cacTab.getTitleAt(1).equals("Phác đồ điều trị")&&cacTab.getTitleAt(2).equals("Hồ sơ bệnh án"),
                    "Đúng ba tab chính và mặc định ở Khám bệnh");
            lamSan.setText("Nháp lâm sàng giữ qua tab");
            cacTab.setSelectedIndex(2);
            return null;
        });
        waitFor(()->((JTabbedPane)get(hoSo,"duLieu")).getTitleAt(1).equals("Lịch sử khám (2)"));
        edt(()->{
            var tabCon=(JTabbedPane)get(hoSo,"duLieu");
            ok(tabCon.getTabCount()==3&&tabCon.getTitleAt(2).startsWith("X-quang")&&children(tienSu).stream().noneMatch(JTextArea.class::isInstance)
                    &&coChu(tienSu,"Penicillin"),"Tiền sử mở mặc định ở chế độ xem");
            var nutRang=children(tabCon.getComponentAt(0)).stream().filter(NutRang.class::isInstance)
                    .map(NutRang.class::cast).toList();
            ok(nutRang.size()==32&&nutRang.getFirst().getText().equals("18")&&nutRang.getLast().getText().equals("38"),
                    "Sơ đồ tra cứu đủ 32 răng FDI");
            ok(!coChu(tabCon.getComponentAt(0),"Tình trạng răng đã ghi nhận")&&coChu(tabCon.getComponentAt(0),"Chế độ tra cứu"),
                    "Sơ đồ dùng tiêu đề tab và nhãn chế độ tra cứu");
            var dsRang=(JList<?>)get(hoSo,"danhSachRang");
            ok(dsRang.getSelectedValue()!=null&&nutRang.stream().filter(NutRang::isSelected).count()==1,
                    "Lượt mở đầu đồng nhất răng đang chọn với thông tin chi tiết");
            nutRang.stream().filter(n->n.getText().equals("26")).findFirst().orElseThrow().doClick(0);
            ok(dsRang.getSelectedValue().equals(26)&&coChu(hoSo,"Răng mẻ"),"Chọn răng đồng bộ với danh sách ghi nhận");
            nut(hoSo,"Xem phiếu khám").doClick(0);
            ok(tabCon.getSelectedIndex()==1&&coChu((JComponent)get(hoSo,"chiTietPhieu"),"PK-GAN"),
                    "Từ ghi nhận răng mở đúng phiếu lịch sử");
            var ds=(JList<?>)get(hoSo,"danhSachLuot");
            ok(ds.getModel().getSize()==2&&ds.getSelectedIndex()==0,"Lịch sử loại phiếu hiện tại và chọn lượt gần nhất");
            @SuppressWarnings("unchecked")
            var luot=(JList<KhamBenhBUS.LuotLichSu>)ds;
            var renderer=luot.getCellRenderer();
            var card=(JLabel)renderer.getListCellRendererComponent(luot,luot.getModel().getElementAt(0),0,true,false);
            ok(card.getText().contains("16:25")&&card.getText().contains("PK-GAN"),
                    "Lượt cùng ngày phân biệt bằng giờ tiếp nhận thật và mã phiếu");
            ok(coChu((JComponent)get(hoSo,"chiTietPhieu"),"Chẩn đoán và ghi nhận lâm sàng")
                    &&coChu((JComponent)get(hoSo,"chiTietPhieu"),"Hóa đơn lượt khám"),
                    "Chi tiết phiếu nhóm nội dung và tách trạng thái hóa đơn khỏi trạng thái khám");
            ds.setSelectedIndex(1);
            ok(coChu((JComponent)get(hoSo,"chiTietPhieu"),"PK-CU"),"Danh sách đổi đúng chi tiết chỉ đọc");
            ds.setSelectedIndex(0);
            nut(tienSu,"Chỉnh sửa").doClick(0);
            for(int[] co:new int[][]{{1158,684},{1392,816},{1712,996}}){
                kham.setSize(co[0],co[1]);layout(kham);layout(kham);
                var nhap=(JTextArea[])get(tienSu,"oNhap");
                var noiTienSu=(JPanel)get(tienSu,"noi");
                var cuon=(JScrollPane)SwingUtilities.getAncestorOfClass(JScrollPane.class,nhap[0]);
                ok(nhap[0].getWidth()>=noiTienSu.getWidth()-4&&nhap[0].getWidth()>120&&nhap[0].getHeight()>=64
                        &&SwingUtilities.convertPoint(nhap[0],0,0,noiTienSu).x<=4
                        &&cuon.getHorizontalScrollBarPolicy()==ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER,
                        "Tiền sử căn trái, ô nhập đặc hết bề ngang tại "+co[0]);
            }
            var nhapHienTai=(JTextArea[])get(tienSu,"oNhap");
            ok(java.util.Arrays.stream(nhapHienTai).allMatch(o->o.getLineWrap()&&o.getWrapStyleWord())
                    &&nut(tienSu,"Hủy").isVisible()&&nut(tienSu,"Lưu thông tin").isVisible(),
                    "Form tiền sử tự xuống dòng, footer luôn khả dụng");
            var o=(JTextArea[])get(tienSu,"oNhap");
            String thuocCu=o[2].getText();
            o[2].setText("Văn bản kiểm tra tự xuống dòng và dùng toàn bộ chiều rộng. ".repeat(16));
            ok(o[2].getPreferredSize().height>72,"Tiền sử dài tự tăng chiều cao trong vùng cuộn chung");
            o[2].setText(thuocCu);
            ok(children(tienSu).stream().filter(JButton.class::isInstance).map(JButton.class::cast)
                    .anyMatch(b->b.isVisible()&&b.getText().equals("Xem thêm")),"Có nút mở rộng các gợi ý");
            nut(tienSu,"Xem thêm").doClick(0);
            layout(kham);layout(kham);
            var articaine=nut(tienSu,"+ Thuốc tê Articaine");
            ok(articaine.isVisible()&&articaine.getBounds().getMaxY()<=articaine.getParent().getHeight(),
                    "Xem thêm xuống dòng và hiển thị đầy đủ các lựa chọn dị ứng");
            nut(tienSu,"Thu gọn").doClick(0);
            ok(!nut(tienSu,"+ Thuốc tê Articaine").isVisible(),"Thu gọn ẩn gợi ý bổ sung");
            o[0].setText("Penicillin (ghi chú giữ nguyên)");
            nut(tienSu,"✓ Kháng sinh Penicillin").doClick(0);
            ok(o[0].getText().equals("Penicillin (ghi chú giữ nguyên)"),"Gợi ý trùng giữ nguyên ghi chú");
            nut(tienSu,"+ Latex").doClick(0);
            ok(PhongCachLamSang.XANH.equals(nut(tienSu,"✓ Latex").getForeground()),"Nút chọn nhanh phản ánh giá trị đang nhập");
            o[0].setText("Không dùng Latex");ok(nut(tienSu,"+ Latex").isVisible(),"Khớp mục riêng thay vì khớp chuỗi con");
            o[0].setText("Penicillin (ghi chú giữ nguyên), Latex");
            ok(o[0].getText().endsWith(", Latex")&&hs.getTienSuDiUng().equals("Penicillin"),"Chọn nhanh thêm đúng trường và chưa lưu");
            cacTab.setSelectedIndex(1);cacTab.setSelectedIndex(0);cacTab.setSelectedIndex(2);
            ok(o[0].getText().endsWith(", Latex")&&lamSan.getText().equals("Nháp lâm sàng giữ qua tab"),"Chuyển tab giữ hai bản nhập");
            nut(tienSu,"Hủy").doClick(0);
            ok(hs.getTienSuDiUng().equals("Penicillin")&&!Boolean.TRUE.equals(tienSu.getClientProperty("dangGhi")),
                    "Hủy không ghi thông tin");
            nut(tienSu,"Chỉnh sửa").doClick(0);o[1].setText("Lỗi kiểm thử");
            nut(tienSu,"Lưu thông tin").doClick(0);return null;
        });
        waitFor(()->coChu(tienSu,"Lỗi lưu hồ sơ"));
        render(kham,1158,684,"emr-tien-su-chinh-sua.png");
        edt(()->{
            var o=(JTextArea[])get(tienSu,"oNhap");
            ok(o[1].getText().equals("Lỗi kiểm thử"),"Lỗi lưu giữ bản nhập tiền sử");
            o[1].setText("Tiền sử đã cập nhật");o[2].setText("Thuốc ghi bằng văn bản tự do");o[5].setText("Cảnh báo đã cập nhật");
            nut(tienSu,"Lưu thông tin").doClick(0);return null;
        });
        waitFor(()->coChu(kham,"Cảnh báo đã cập nhật"));
        edt(()->{
            ok(coChu(tienSu,"Thuốc ghi bằng văn bản tự do")&&lamSan.getText().equals("Nháp lâm sàng giữ qua tab"),
                    "Lưu tiền sử cập nhật header mà giữ nháp khám");
            return null;
        });
        edt(()->{kham.setSize(1158,684);layout(kham);return null;});
        render(kham,1158,684,"emr-lich-su-1366.png");
        edt(()->{
            ok(((JList<?>)get(hoSo,"danhSachLuot")).getVisibleRect().height>=95
                    &&((JPanel)get(hoSo,"chiTietPhieu")).getVisibleRect().height>100,
                    "Danh sách và chi tiết lịch sử đều chiếm chiều cao viewport");
            ((JTabbedPane)get(hoSo,"duLieu")).setSelectedIndex(0);return null;
        });
        edt(()->{layout(kham);return null;});
        render(kham,1158,684,"emr-so-do-rang-1366.png");
        edt(()->{
            var dsRang=(JList<?>)get(hoSo,"danhSachRang");
            var chiTietRang=(JPanel)get(hoSo,"chiTietRang");
            var khoi=(JSplitPane)tienSu.getParent();
            ok(Math.abs(tienSu.getWidth()/(double)(khoi.getWidth()-khoi.getDividerSize())-.30)<.03,
                    "Tiền sử và dữ liệu lâm sàng giữ tỷ lệ 30:70 sau khi đổi kích thước");
            var soDoRang=(JComponent)get(hoSo,"soDo");
            var viTriDanhSach=SwingUtilities.convertPoint(dsRang,0,0,hoSo);
            var viTriChiTiet=SwingUtilities.convertPoint(chiTietRang,0,0,hoSo);
            int daySoDo=SwingUtilities.convertPoint(soDoRang,0,soDoRang.getHeight(),hoSo).y;
            ok(dsRang.getWidth()>0&&dsRang.getVisibleRect().height>=dsRang.getFixedCellHeight()
                    &&viTriDanhSach.x+dsRang.getWidth()<viTriChiTiet.x
                    &&viTriDanhSach.y>daySoDo&&viTriChiTiet.y>daySoDo
                    &&Math.abs(viTriDanhSach.y-viTriChiTiet.y)<35,
                    "Danh sách răng ở trái, chi tiết ở phải và cùng nằm dưới sơ đồ");
            double dpi=java.awt.GraphicsEnvironment.isHeadless()?1:
                    java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                            .getDefaultConfiguration().getDefaultTransform().getScaleX();
            for(int[] co:new int[][]{{1366,768},{1600,900},{1920,1080}}){
                kham.setSize((int)(co[0]/dpi)-208,(int)(co[1]/dpi)-84);
                layout(kham);
                var soDo=(JComponent)get(hoSo,"soDo");
                ok(children(soDo).stream().filter(NutRang.class::isInstance)
                                .allMatch(r->r.getWidth()>=20&&r.getBounds().x>=0
                                        &&r.getBounds().getMaxX()<=r.getParent().getWidth()),
                        "EMR hiển thị đủ chiều ngang 32 răng tại "+co[0]+"×"+co[1]);
            }
            return null;
        });
        var phacTab=(PhacDoPanel)get(kham,"phacDoTab");
        var header=(JPanel)get(kham,"headerBenhNhan");
        int caoHeader=edt(()->{layout(kham);return header.getHeight();});
        edt(()->{cacTab.setSelectedIndex(1);nut(phacTab,"+ Tạo phác đồ mới").doClick(0);return null;});
        waitFor(()->get(phacTab,"wizard") instanceof BaoGiaPhacDoPanel);
        edt(()->{
            var wizard=(BaoGiaPhacDoPanel)get(phacTab,"wizard");
            layout(kham);
            ok(header==get(kham,"headerBenhNhan")&&header.getHeight()==caoHeader
                            &&!((JLabel)get(wizard,"nhanDienDocLap")).isVisible()&&!coChu(header,"Khám hiện tại"),
                    "Wizard giữ nguyên chiều cao header dùng chung và chỉ hiển thị một nhận diện bệnh nhân");
            text(wizard,"ten").setText("Bản nháp phác đồ đang nhập");
            nut(wizard,"Tiếp theo").doClick(0);
            cacTab.setSelectedIndex(2);
            layout(kham);
            ok(header.getHeight()==caoHeader&&coChu(header,"Penicillin"),
                    "Tab hồ sơ giữ chiều cao header và cảnh báo dị ứng");
            cacTab.setSelectedIndex(1);
            ok(wizard==get(phacTab,"wizard")&&(Integer)get(wizard,"buoc")==1
                    &&text(wizard,"ten").getText().equals("Bản nháp phác đồ đang nhập")&&phacTab.coBanNhap(),
                    "Quay lại tab Phác đồ giữ bước wizard và bản nhập");
            return null;
        });
        kiemTraWizardTrongTrang(kham,p.getNhaSi());
        edt(()->{
            call(phacTab,"dongWizard");
            ok(header==get(kham,"headerBenhNhan"),"Đóng wizard giữ cùng header bệnh nhân");
            return null;
        });
        edt(()->{cacTab.setSelectedIndex(0);lamSan.setText(p.getTinhTrangLamSan());return null;});
        if(java.util.Arrays.asList(args).contains("--native")){
            SwingUtilities.invokeLater(()->nut(kham,"Ghi nhận răng").doClick(0));
            waitFor(()->get(kham,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
            var d=(JDialog)get(kham,"cuaSoPhu");
            try{
                kiemTraChanDialog(d,"Lưu ghi nhận");
                edt(()->{
                    var rang=children(d).stream().filter(NutRang.class::isInstance).map(NutRang.class::cast).toList();
                    ok(rang.size()==32&&rang.getFirst().getText().equals("18")&&rang.getLast().getText().equals("38"),
                            "Sơ đồ ghi nhận hiện tại giữ 32 răng FDI");
                    rang.stream().filter(n->n.getText().equals("16")).findFirst().orElseThrow().doClick(0);
                    nut(d,"Bỏ ghi nhận").doClick(0);
                    ok(coChu(d,"1 răng đã ghi nhận"),"Bỏ ghi nhận vẫn chỉ thay đổi bản nháp");
                    return null;
                });
            }finally{edt(()->{d.dispose();return null;});}
        }
        kiemTraNutTheoKichThuoc(kham,"Kiểm tra & hoàn tất");
        render(kham,1158,684,"12-kham-hien-tai.png");
        if(java.util.Arrays.asList(args).contains("--native")){
            SwingUtilities.invokeLater(()->nut(kham,"Kiểm tra & hoàn tất").doClick(0));
            waitFor(()->get(kham,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
            var dlg=(JDialog)get(kham,"cuaSoPhu");
            kiemTraChanDialog(dlg,"Hoàn tất khám");
            render(dlg.getContentPane(),dlg.getContentPane().getWidth(),dlg.getContentPane().getHeight(),"hoan-tat-kham.png");
            try{
                edt(()->{
                    var chot=children(dlg).stream().filter(x->x instanceof JCheckBox b&&b.getText().equals("Hoàn thành đợt cùng phiếu này"))
                            .map(JCheckBox.class::cast).findFirst().orElseThrow();
                    chot.doClick(0);
                    ok(coChu(dlg,"550.000")&&Color.WHITE.equals(nut(dlg,"Hoàn tất khám").getForeground()),
                            "Phiếu theo khoản cũ hiển thị tổng trong một hộp hoàn tất");
                    var cb=(JCheckBox)get(kham,"canTaiKham");ok(!cb.isSelected(),"Tái khám mặc định tùy chọn");
                    cb.doClick(0);nut(dlg,"Hoàn tất khám").doClick(0);
                    ok(coChu(dlg,"Chọn ngày sau ngày khám"),"Thiếu ngày báo lỗi tại form, phiếu chưa chốt");
                    text(kham,"noiDungTaiKham").setText("Kiểm tra răng 26");
                    nut(dlg,"Quay lại khám").doClick(0);
                    ok(((JTextArea)get(kham,"ghiChu")).getText().equals("Theo dõi"),"Quay lại giữ bản nhập");
                    return null;
                });
            }finally{edt(()->{dlg.dispose();return null;});}
        }

        if(java.util.Arrays.asList(args).contains("--native")){
            SwingUtilities.invokeLater(()->nut(kham,"Kiểm tra & hoàn tất").doClick(0));
            waitFor(()->get(kham,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
            var dlg=(JDialog)get(kham,"cuaSoPhu");
            try{
                edt(()->{ok(((JCheckBox)get(kham,"canTaiKham")).isSelected()&&text(kham,"noiDungTaiKham").getText().equals("Kiểm tra răng 26"),
                        "Quay lại và mở lại giữ bản nháp tái khám");return null;});
                render(dlg.getContentPane(),dlg.getContentPane().getWidth(),dlg.getContentPane().getHeight(),"hoan-tat-co-tai-kham.png");
            }finally{edt(()->{dlg.dispose();return null;});}
        }
        var dongTrongPhacDo=new ChiTietPhieuKham();
        dongTrongPhacDo.setMaCTPK("CT2");dongTrongPhacDo.setDichVu(tram);
        dongTrongPhacDo.setMaKHDTBaoGom("KH01");dongTrongPhacDo.setMaDotBaoGom("DT03");
        dongTrongPhacDo.setSoLuong(1);dongTrongPhacDo.setDonGiaApDung(new BigDecimal("350000"));
        dongTrongPhacDo.setDaThucHien(false);
        var khamTheoPhacDo=edt(()->{
            lienHienTai.set(lien);
            p.setDanhSachDichVu(List.of(dongCu,dongTrongPhacDo));
            return new KhamBenhGUI(null,PHIEU,()->{},fake,fdi,dx);
        });
        waitFor(()->((JTable)get(khamTheoPhacDo,"dichVuBang")).getRowCount()==2);
        edt(()->{
            var bang=(JTable)get(khamTheoPhacDo,"dichVuBang");
            JLabel o=(JLabel)bang.prepareRenderer(bang.getCellRenderer(1,0),1,0);
            ok(children(khamTheoPhacDo).stream().filter(JTable.class::isInstance).count()==1
                    &&((JPanel)get(khamTheoPhacDo,"cardPhacDo")).isVisible()&&o.getText().contains("Thuộc phác đồ"),
                    "Dịch vụ trong và ngoài phác đồ cùng một bảng, card xuất hiện khi phiếu có liên kết");
            return null;
        });
        render(khamTheoPhacDo,1158,684,"kham-mot-bang-phac-do-1366.png");
        var khamTheoRang=edt(()->{
            dongCu.setSoLuong(1);
            donVi.set(List.of(new DonViDieuTri("DVU1","DT03","DV003",16,"Trám răng",null,
                    new BigDecimal("350000"),"BU1",null,null,null,1,1)));
            var phien=new iuh.se.nhom19.utils.security.PhienDangNhap();
            var taiKhoan=new TaiKhoan();
            taiKhoan.setNhanVien(p.getNhaSi());
            phien.batDau(taiKhoan);
            return new KhamBenhGUI(phien,PHIEU,()->{},fake,fdi,dx);
        });
        waitFor(()->!((List<?>)get(khamTheoRang,"donViCuaBuoi")).isEmpty());
        edt(()->{
            var bang=(JTable)get(khamTheoRang,"dichVuBang");
            var o=(JLabel)bang.prepareRenderer(bang.getCellRenderer(1,0),1,0);
            ok(o.getText().contains("Đợt 1 · Buổi 1 · Dự kiến")&&"Răng 16".equals(bang.getValueAt(1,1))
                    &&children(khamTheoRang).stream().filter(JTable.class::isInstance).count()==1,
                    "Tự hiện đúng răng của buổi trên một bảng và gộp dòng ghi trùng phạm vi");
            ok(coChu(khamTheoRang,"0/2 buổi")&&coChu(khamTheoRang,"Tiếp theo: Kiểm tra răng 16")
                    &&coChu(khamTheoRang,"Đã thanh toán")&&coChu(khamTheoRang,"Còn lại"),
                    "Thẻ phác đồ hiện tiến độ, buổi kế tiếp và ba khoản tiền");
            var chiPhi=(JPanel)get(khamTheoRang,"soLieuPhacDo");
            ok(!chiPhi.isVisible(),"Màn khám ưu tiên tiến độ của buổi điều trị");
            nut(khamTheoRang,"Xem chi phí").doClick(0);
            ok(chiPhi.isVisible(),"Nha sĩ mở được số dư và chi phí khi cần");
            nut(khamTheoRang,"Ẩn chi phí").doClick(0);
            ok(((JTabbedPane)get(khamTheoRang,"cacTab")).isEnabledAt(2)&&nut(khamTheoRang,"Xem phác đồ").isEnabled(),
                    "Tải số dư xong, tab hồ sơ và nút xem phác đồ thao tác được");
            for(String tenNut:List.of("+ Thêm dịch vụ","Kiểm tra & hoàn tất")){
                var b=nut(khamTheoRang,tenNut);
                var ui=(com.formdev.flatlaf.ui.FlatButtonUI)b.getUI();
                ok(PhongCachLamSang.XANH.equals(color(b,"getBackground"))&&Color.WHITE.equals(color(b,"getForeground"))
                        &&Color.WHITE.equals(ui.getStyleableValue(b,"hoverForeground"))
                        &&Color.WHITE.equals(ui.getStyleableValue(b,"pressedForeground"))
                        &&Color.WHITE.equals(ui.getStyleableValue(b,"focusedForeground")),
                        tenNut+" giữ chữ trắng trong các trạng thái thao tác");
            }
            return null;
        });
        kiemTraNutTheoKichThuoc(khamTheoRang,"Xem phác đồ",true);
        kiemTraNutTheoKichThuoc(khamTheoRang,"Chỉnh sửa phác đồ",true);
        render(khamTheoRang,1158,684,"kham-thu-theo-rang-1366.png");
        if(java.util.Arrays.asList(args).contains("--native")){
            SwingUtilities.invokeLater(()->nut(khamTheoRang,"Kiểm tra & hoàn tất").doClick(0));
            waitFor(()->get(khamTheoRang,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
            var dlg=(JDialog)get(khamTheoRang,"cuaSoPhu");
            try{
                edt(()->{
                    ok(dlg.getTitle().equals("Hoàn tất khám")&&!nut(dlg,"Hoàn tất khám").isEnabled(),
                            "Dialog yêu cầu nha sĩ xác nhận và chưa tự chọn hoàn thành");
                    var combo=children(dlg).stream().filter(JComboBox.class::isInstance).map(JComboBox.class::cast).findFirst().orElseThrow();
                    combo.setSelectedItem(DonViDieuTri.KetQua.HOAN_THANH);
                    ok(nut(dlg,"Hoàn tất khám").isEnabled()&&coChu(dlg,"600.000"),"Chọn kết quả cập nhật khoản thu trong cùng hộp hoàn tất");
                    return null;
                });
                render((JComponent)dlg.getContentPane(),dlg.getWidth(),dlg.getHeight()-36,"ket-qua-dich-vu-1366.png");
                edt(()->{nut(dlg,"Quay lại khám").doClick(0);return null;});
                waitFor(()->!dlg.isShowing());
            }finally{edt(()->{dlg.dispose();return null;});}
        }
        var phacDoTiep=new KeHoachDieuTri();
        phacDoTiep.setMaKHDT("KH01");phacDoTiep.setTen("Điều trị và phục hồi răng 16");
        phacDoTiep.setTrangThai(TrangThaiKeHoach.DANG_THUC_HIEN);
        phacDoTiep.setLucChotGia(LocalDateTime.now());
        phacDoTiep.setMaNhaSiLap(p.getNhaSi().getMaNV());
        var dotTiep=new DotDieuTri();
        dotTiep.setMaDot("DT03");dotTiep.setThuTu(1);dotTiep.setTen("Phục hồi răng");
        dotTiep.setTrangThai(TrangThaiDot.DANG_THUC_HIEN);
        dotTiep.setCacBuoi(List.of(new BuoiDieuTri("BU1","DT03",1,"Trám răng",null,List.of("DV003"),
                30,null,null,null,true,"PK-CU","DA_KHAM",null,null,null,null),
                new BuoiDieuTri("BU2","DT03",2,"Kiểm tra răng 16",null,List.of("DV003","DV-TIEP"),
                        15,p.getNgayKham().plusDays(7),null,null,false,null,null,null,null,null,null,"CHO_DAT_LICH")));
        var dotSau=new DotDieuTri();dotSau.setMaDot("DT04");dotSau.setThuTu(2);dotSau.setTen("Phục hồi răng khác");
        dotSau.setCacBuoi(List.of(new BuoiDieuTri("BU3","DT04",1,"Điều trị ở đợt sau",null,List.of(),
                30,null,null,null,false,null,null,null,null,null,null)));
        phacDoTiep.setCacDot(List.of(dotTiep,dotSau));
        var phacDoKhac=new KeHoachDieuTri(phacDoTiep);phacDoKhac.setMaKHDT("KH02");phacDoKhac.setTen("Phác đồ thứ hai");
        var dotKhac=new DotDieuTri(dotTiep);dotKhac.setMaDot("DT05");dotKhac.setCacBuoi(List.of(
                new BuoiDieuTri("BU-NEW","DT05",1,"Buổi của phác đồ khác",null,List.of(),30,null,null,null,false,
                        null,null,null,null,null,null)));
        phacDoKhac.setCacDot(List.of(dotKhac));
        var daThu=new DonViDieuTri("DVU-XONG","DT03","DV003",16,"Trám răng",null,
                new BigDecimal("350000"),"BU1","PK-CU","HOAN_THANH","DA_THANH_TOAN",1,1);
        var conLam=new DonViDieuTri("DVU-TIEP","DT03","DV-TIEP",16,"Phục hồi răng",null,
                new BigDecimal("350000"),"BU2",null,"DANG_LAM",null,1,2);
        dsTiepTuc.set(new KhamBenhBUS.DuLieuTiepTuc(List.of(phacDoTiep,phacDoKhac),
                List.of(new SoDuKeHoach("KH01",phacDoTiep.getTen(),new BigDecimal("700000"),new BigDecimal("700000"),new BigDecimal("350000"))),
                Map.of("BU1",List.of(daThu),"BU2",List.of(daThu,conLam)),Map.of("KH01",List.of(daThu,conLam)),
                Map.of("PK-CU",p.getNgayKham().minusDays(1)),p.getNgayKham().atTime(9,0)));
        var phieuRieng=p.getDanhSachDichVu();
        var khamTiep=edt(()->{
            phacDoChoTiepTuc.set(phacDoTiep);
            lienHienTai.set(null);donVi.set(List.of());p.setDanhSachDichVu(List.of(dongCu));
            return new KhamBenhGUI(null,PHIEU,()->{},fake,fdi,dx);
        });
        waitFor(()->((JPanel)get(khamTiep,"canhBaoPhacDo")).isVisible()
                &&nut(khamTiep,"Tiếp tục phác đồ").isEnabled());
        edt(()->{
            var dsDichVu=(JTable)get(khamTiep,"dichVuBang");
            ok(get(khamTiep,"dot")==null&&dsDichVu.getRowCount()==1&&dsDichVu.getValueAt(0,0).equals(dongCu.getDichVu().getTenDV()),
                    "Phác đồ hoạt động hiện banner mà không tự liên kết phiếu hoặc thay dịch vụ riêng");
            return null;
        });
        render(khamTiep,1158,684,"kham-canh-bao-co-phac-do.png");
        edt(()->{
            var tenBenhNhan=(JLabel)get(khamTiep,"ten");
            var ten=p.getBenhNhan().getHoTen();
            var font=tenBenhNhan.getFont();
            var context=tenBenhNhan.getFontMetrics(font).getFontRenderContext();
            ok(tenBenhNhan.getWidth()>=new java.awt.font.TextLayout(ten,font,context).getAdvance(),
                    "Họ tên ngắn hiển thị đủ cạnh chip trạng thái ngay lần bố trí đầu");
            var noiDung=(JPanel)get(khamTiep,"noiDung");
            var thanh=(JPanel)get(khamTiep,"canhBaoPhacDo");
            var bangKham=((BorderLayout)noiDung.getLayout()).getLayoutComponent(BorderLayout.CENTER);
            int cach=bangKham.getY()-thanh.getY()-thanh.getHeight();
            thanh.setVisible(false);
            try {
                noiDung.doLayout();
                ok(cach==8&&bangKham.getY()==noiDung.getInsets().top,
                        "Khoảng cách 8 px chỉ hiện khi có thanh tiếp tục phác đồ");
            } finally {
                thanh.setVisible(true);
                layout(noiDung);
            }
            return null;
        });
        if(java.util.Arrays.asList(args).contains("--native")){
            SwingUtilities.invokeLater(()->nut(khamTiep,"Tiếp tục phác đồ").doClick(0));
            waitFor(()->get(khamTiep,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
            var d=(JDialog)get(khamTiep,"cuaSoPhu");
            try{
                kiemTraChanDialog(d,"Tiếp tục điều trị");
                edt(()->{
                    ok(coChu(d,"Hoàn thành")&&coChu(d,"Kiểm tra răng 16")&&coChu(d,"Đang chọn: Đợt 1 · Buổi 2"),
                            "Modal phân biệt buổi hoàn thành và buổi được chọn mặc định");
                    ok(coChu(d,"Nội dung theo dõi")&&coChu(d,"Đã thanh toán · Không thu lại")
                            &&coChu(d,"Dịch vụ cần thực hiện")&&coChu(d,"Cần tiếp tục"),"Tách giá đã thanh toán khỏi công việc còn lại");
                    ok(children(d).stream().filter(JRadioButton.class::isInstance).count()==1,"Chỉ buổi đủ điều kiện có nút chọn");
                    var nutDot=nut(d,"Đợt 1 — Phục hồi răng");
                    nutDot.doClick(0);
                    ok(nut(d,"Tiếp tục điều trị").isEnabled()&&coChu(d,"Đang chọn: Đợt 1 · Buổi 2"),
                            "Thu gọn đợt giữ buổi đang chọn");
                    nutDot.doClick(0);
                    nut(d,"Đợt 2 — Phục hồi răng khác").doClick(0);
                    ok(coChu(d,"Hoàn tất các đợt trước để tiếp tục."),"Buổi không thể chọn có lý do");
                    JComboBox<?> combo=(JComboBox<?>)get(d.getContentPane(),"phacDo");
                    combo.setSelectedIndex(1);
                    ok(coChu(d,"Đang chọn: Đợt 1 · Buổi 1"),"Đổi phác đồ lấy buổi mới theo ID");
                    combo.setSelectedIndex(0);
                    ok(buoiDaGan.get()==null,"Chọn phác đồ và xem buổi không ghi liên kết");
                    return null;
                });
                render(d.getContentPane(),d.getContentPane().getWidth(),d.getContentPane().getHeight(),"tiep-tuc-phac-do.png");
                edt(()->{nut(d,"Hủy").doClick(0);return null;});
                waitFor(()->!d.isShowing());
                ok(get(khamTiep,"dot")==null,"Đóng modal không tạo liên kết");
            }finally{edt(()->{d.dispose();return null;});}
            SwingUtilities.invokeLater(()->nut(khamTiep,"Tiếp tục phác đồ").doClick(0));
            waitFor(()->get(khamTiep,"cuaSoPhu") instanceof JDialog x&&x.isShowing());
            var moLai=(JDialog)get(khamTiep,"cuaSoPhu");
            try{
                SwingUtilities.invokeLater(()->nut(moLai,"Tiếp tục điều trị").doClick(0));
                waitFor(()->"BU2".equals(buoiDaGan.get())&&!moLai.isShowing());
                waitFor(()->get(khamTiep,"dot")!=null);
                edt(()->{
                    var bang=(JTable)get(khamTiep,"dichVuBang");
                    ok(bang.getRowCount()==2&&"Phục hồi răng".equals(bang.getValueAt(1,0)),
                            "Xác nhận gửi đúng ID buổi và bảng dịch vụ chỉ tải công việc còn lại");
                    return null;
                });
            }finally{edt(()->{moLai.dispose();return null;});}
        }
        edt(()->{p.setDanhSachDichVu(phieuRieng);return null;});
        kiemTraHangChoDatLich();
        var giaNho=new BigDecimal("300000");
        var dong=new ThuNganBUS.KhoanTheoPhieu(p,null,"KH01","Nhổ răng và theo dõi","Nhổ răng 38",
                true,false,List.of(new ThuNganBUS.DongTien("Nhổ răng 38","Phác đồ · Đợt 1",1,giaNho,"Răng 38"),
                        new ThuNganBUS.DongTien("Lấy cao răng","Ngoài phác đồ",1,CAO_RANG,"Hai hàm")));
        var goi=new TaiChinhKeHoachBUS.ChiTietGoi(new SoDuKeHoach("KH01","Nhổ răng và theo dõi",giaNho,giaNho,BigDecimal.ZERO),
                List.of(new TaiChinhKeHoachBUS.PhanBoDot("DT03","Nhổ răng 38",true,giaNho,"Chờ thanh toán",true,"Hoàn thành · 1/1 buổi",null),
                        new TaiChinhKeHoachBUS.PhanBoDot("DT04","Tái khám",false,BigDecimal.ZERO,"Đã bao gồm",true,"Chưa thực hiện · 0/1 buổi",null)),
                giaNho,false,"Đang điều trị");
        var bn=p.getBenhNhan();
        var dxThu=new DeXuatTaiKham("DX-THU",bn.getMaBN(),p.getMaPhieuKham(),p.getNhaSi().getMaNV(),null,
                LocalDate.now().plusDays(7),null,30,"Kiểm tra sau trám răng 11, 41",null,"CHO_DAT_LICH",
                bn.getHoTen(),bn.getSoDienThoai(),List.of(),null,null,null,null,p.getNhaSi().getHoTen(),null,false);
        kiemTraDatTaiKham(dxThu);
        var thu=new ThuNganBUS(null) {
            @Override public List<HoaDon> danhSachPhacDo(){return List.of();}
            @Override public List<KhoanTheoPhieu> danhSachThu(){return List.of(dong);}
            @Override public ChiTietThu chiTietThu(String ma){return new ChiTietThu(dong,goi,null,List.of(new DeXuatTaiKhamBUS.LichTiepTheo(dxThu,null)));}
        };
        var quyen=edt(()->taoThu(ThuNganGUI.class,new Class<?>[]{PhienDangNhap.class,ThuNganBUS.class},null,thu));
        JTable bang=(JTable)get(quyen,"bang");
        waitFor(()->bang.getRowCount()==1);
        render(quyen,1158,684,"thu-ngan-danh-sach-redesign.png");
        edt(()->{
            ok(children(quyen).stream().noneMatch(JTabbedPane.class::isInstance)&&bang.getColumnCount()==7
                    &&bang.getValueAt(0,3).toString().contains("Phác đồ + Khám lẻ"),"Thu ngân dùng bảng thống nhất, gộp lượt hỗn hợp");
            var loai=(JComboBox<?>)get(quyen,"loai");
            loai.setSelectedIndex(2);ok(bang.getRowCount()==0,"Lọc hóa đơn tổng không hiện chứng từ theo lượt");
            loai.setSelectedIndex(3);ok(bang.getRowCount()==1,"Lọc khoản phác đồ cũ vẫn hiện lượt hỗn hợp");
            var tt=(JComboBox<?>)get(quyen,"trangThai");
            tt.setSelectedIndex(3);ok(bang.getRowCount()==0,"Bộ lọc đã thanh toán không hiện phiếu chờ thu");
            tt.setSelectedIndex(0);
            ok(((JLabel)get(quyen,"choLap")).getText().equals("1") && ((JLabel)get(quyen,"luotChoThu")).getText().equals("0"),"Tách khoản chờ lập khỏi dư nợ đã lập hóa đơn");
            var sdt=(JTextField)get(quyen,"sdt");
            sdt.setText("9");
            ok(bang.getRowCount()==1,"Thu ngân khớp chữ số ở giữa SĐT khi gõ");
            sdt.setText("8");
            ok(bang.getRowCount()==0,"Thu ngân lọc ngay số không khớp");
            sdt.setText("");
            ok(bang.getRowCount()==1,"Xóa SĐT khôi phục kết quả theo bộ lọc đang chọn");
            bang.setRowSelectionInterval(0,0);
            bang.dispatchEvent(new java.awt.event.MouseEvent(bang,java.awt.event.MouseEvent.MOUSE_CLICKED,
                    System.currentTimeMillis(),0,10,10,2,false,java.awt.event.MouseEvent.BUTTON1));
            return null;
        });
        waitFor(()->coChu(quyen,"Cần thu lần này"));
        edt(()->{
            ok(coChu(quyen,"550.000")&&coChu(quyen,"300.000")&&coChu(quyen,"Đủ điều kiện thu")
                    &&coChu(quyen,"Điều trị · Đang điều trị")&&coChu(quyen,"Thanh toán · Chờ thanh toán"),
                    "Thu ngân hiển thị riêng tổng lượt, chỉ số phác đồ và hai tiến độ");
            return null;
        });
        kiemTraNutTheoKichThuoc(quyen,"Lập hóa đơn");
        render(quyen,1158,684,"12-thu-ngan.png");
        render(quyen,1712,996,"thu-ngan-1920.png");
        render(quyen,1158,684,"thu-ngan-lich-kham-tiep-theo.png");
        edt(()->{
            var luot=nhan(quyen,"Thông tin lượt khám");
            var hoaDon=nhan(quyen,"Các khoản của lượt này");
            var tong=nhan(quyen,"Cần thu lần này");
            var lich=SwingUtilities.convertPoint(nhan(quyen,"Lịch khám tiếp theo"),0,0,quyen);
            ok(lich.x==SwingUtilities.convertPoint(luot,0,0,quyen).x
                    &&lich.y>SwingUtilities.convertPoint(luot,0,0,quyen).y
                    &&coChu(quyen,"Kiểm tra sau trám răng 11, 41")&&nut(quyen,"Đặt lịch tái khám").isEnabled(),
                    "Chi tiết khoản thu đặt lịch khám tiếp theo ngay dưới thông tin lượt khám");
            var trai=SwingUtilities.convertPoint(luot,0,0,quyen);
            var phai=SwingUtilities.convertPoint(hoaDon,0,0,quyen);
            var duoi=SwingUtilities.convertPoint(nut(quyen,"Lập hóa đơn"),0,0,quyen);
            ok(trai.x<phai.x && trai.y==phai.y && duoi.x==phai.x
                    && duoi.y>SwingUtilities.convertPoint(tong,0,0,quyen).y,
                    "Thông tin bên trái, hóa đơn bên phải và nút lập dưới số tiền");
            var bangDong=children(quyen).stream().filter(x->x instanceof JTable t&&t.getColumnCount()==6)
                    .map(x->(JTable)x).findFirst().orElseThrow();
            ok(bangDong.getValueAt(1,1).toString().contains("Ngoài phác đồ")&&bangDong.getValueAt(1,2).toString().contains("Hai hàm"),
                    "Nguồn và vị trí có cột riêng trong bảng khoản thu");
            var phanBo=children(quyen).stream().filter(x->x instanceof JTable t&&t.getColumnCount()==4)
                    .map(x->(JTable)x).findFirst().orElseThrow();
            ok(phanBo.getValueAt(1,3).toString().contains("Đã bao gồm"),"Bảng đợt phân biệt theo dõi đã bao gồm");
            return null;
        });
        kiemTraChuyenKhoan(dong,goi);
        System.out.println("HOÀN TẤT kiểm tra giao diện lâm sàng");
    }

    private static void kiemTraThongTinBenhNhan(KhamBenhGUI kham,PhieuKham p)throws Exception {
        edt(()->{
            var thongTin=(JLabel)get(kham,"dinhDanh");
            var popup=(JPanel)goiThu(kham,"noiDungThongTinBenhNhan",new Class<?>[0]);
            var bn=p.getBenhNhan();
            var ngaySinh=bn.getNgaySinh();
            var gioiTinh=bn.isGioiTinh();
            try{
                ok(thongTin.getText().contains("Nam · 30 tuổi")
                                &&coChu(popup,"30/11/1996")&&coChu(popup,"0900000021"),
                        "Thông tin bệnh nhân hiển thị tuổi tròn vào đúng ngày sinh nhật");
                bn.setGioiTinh(false);
                bn.setNgaySinh(ngaySinh.plusDays(1));
                call(kham,"dienDaiBenhNhan");
                ok(thongTin.getText().contains("Nữ · 29 tuổi"),
                        "Tuổi theo ngày khám chưa tăng khi chưa đến sinh nhật");
                bn.setNgaySinh(p.getNgayKham().plusDays(1));
                call(kham,"dienDaiBenhNhan");
                ok(thongTin.getText().contains("Chưa xác định tuổi"),"Ngày sinh sau ngày khám không tạo tuổi âm");
            }finally{
                bn.setGioiTinh(gioiTinh);
                bn.setNgaySinh(ngaySinh);
                call(kham,"dienDaiBenhNhan");
            }
            return null;
        });
    }

    private static void kiemTraDaiSucKhoe(KhamBenhGUI kham, HoSoBenhAn hs)throws Exception {
        var dai=(JLabel)get(kham,"canhBao");
        var the=(JComponent)dai.getParent();
        var cuDiUng=hs.getTienSuDiUng();
        var cuBenh=hs.getTienSuBenh();
        var cuCanhBao=hs.getGhiChuCanhBao();
        try {
            edt(()->{
                hs.setTienSuDiUng(null);hs.setTienSuBenh(" ");hs.setGhiChuCanhBao(null);
                call(kham,"dienDaiBenhNhan");
                ok(GiaoDienChung.PHU.equals(dai.getForeground())&&coChu(the,"Dị ứng: Chưa ghi nhận · Tiền sử: Chưa ghi nhận"),
                        "Dữ liệu sức khỏe bỏ trống dùng dải trung tính");
                return null;
            });
            render(the,1134,edt(()->the.getPreferredSize().height),"dau-kham-chua-ghi-nhan.png");
            edt(()->{
                hs.setTienSuDiUng("Không có dị ứng.");hs.setTienSuBenh("Không có bệnh nền");
                call(kham,"dienDaiBenhNhan");
                ok(GiaoDienChung.PHU.equals(dai.getForeground())&&coChu(the,"Không ghi nhận bệnh nền theo khai báo"),
                        "Hai mục đã khai báo không có dùng dải trung tính");
                return null;
            });
            render(the,1134,edt(()->the.getPreferredSize().height),"dau-kham-da-khai-bao.png");
            edt(()->{
                hs.setTienSuDiUng("Không dung nạp thuốc A");hs.setTienSuBenh("Tăng huyết áp");
                call(kham,"dienDaiBenhNhan");
                ok(PhongCachLamSang.DO.equals(dai.getForeground())&&coChu(the,"Không dung nạp thuốc A · Tiền sử: Tăng huyết áp"),
                        "Cảnh báo dị ứng dùng dải đỏ và vẫn giữ nguyên tiền sử");
                return null;
            });
            render(the,1134,edt(()->the.getPreferredSize().height),"dau-kham-canh-bao.png");
            edt(()->{
                hs.setTienSuDiUng("Không");hs.setTienSuBenh("Chưa rõ");
                call(kham,"dienDaiBenhNhan");
                ok(GiaoDienChung.PHU.equals(dai.getForeground())&&coChu(the,"Dị ứng: Không ghi nhận · Tiền sử: Chưa ghi nhận"),
                        "Một mục chưa rõ vẫn hiển thị đúng nội dung trung tính");
                hs.setGhiChuCanhBao("Lưu ý từ hồ sơ");
                call(kham,"dienDaiBenhNhan");
                ok(Color.decode("#B91C1C").equals(dai.getForeground())&&coChu(the,"Cảnh báo: Lưu ý từ hồ sơ"),
                        "Ghi chú cảnh báo được hiển thị kể cả khi tiền sử chưa điền");
                ok(children(the).stream().filter(JButton.class::isInstance).map(JButton.class::cast)
                                .map(JButton::getText).toList().equals(List.of("Thông tin","Danh sách chờ")),
                        "Header dùng chung có đúng hai thao tác Thông tin và Danh sách chờ");
                hs.setTienSuDiUng("Penicillin, Lidocaine, Latex, Chlorhexidine. ".repeat(7)+"Dị ứng cuối danh sách.");
                call(kham,"dienDaiBenhNhan");
                the.setSize(660,200);layout(the);
                ok(dai.getPreferredSize().height>40&&dai.getHeight()>=dai.getPreferredSize().height
                                &&coChu(dai,"Dị ứng cuối danh sách."),
                        "Cảnh báo dài giữ đủ tên dị ứng và tự tăng chiều cao");
                return null;
            });
        }finally{
            edt(()->{
                hs.setTienSuDiUng(cuDiUng);hs.setTienSuBenh(cuBenh);hs.setGhiChuCanhBao(cuCanhBao);
                call(kham,"dienDaiBenhNhan");
                return null;
            });
        }
    }

    private static void kiemTraDatTaiKham(DeXuatTaiKham dx)throws Exception{
        var phong=new PhongKham("PK01","Phòng khám 1",true);
        var pc=new PhanCong();
        pc.setMaPC("PC-TK");pc.setCaLam(iuh.se.nhom19.entity.enums.CaLam.CHIEU);pc.setPhong(phong);
        pc.setGioBatDau(java.time.LocalTime.of(13,30));pc.setGioKetThuc(java.time.LocalTime.of(17,0));
        var gio=java.time.LocalTime.of(14,15);
        var yeuCau=new java.util.concurrent.atomic.AtomicReference<LichHen>();
        var bus=new TiepNhanBUS(null){
            @Override public KhungTaiKham khungTaiKham(String ma,LocalDate n){
                return new KhungTaiKham(30,List.of(new CaTaiKham(pc,List.of(gio))));
            }
            @Override public String luuLich(LichHen h,String maCa){
                if(!pc.getMaPC().equals(maCa))throw new IllegalArgumentException("Sai ca");
                yeuCau.set(h);return "LH-TEST";
            }
        };
        var form=edt(()->taoDatLichTaiKhamThu(bus,dx));
        edt(()->{goiThu(form,"taiCa",new Class<?>[0]);return null;});
        var ca=(JComboBox<?>)get(form,"ca");var gioChon=(JComboBox<?>)get(form,"gio");
        waitFor(()->ca.getItemCount()==1);
        var ma=new java.util.concurrent.atomic.AtomicReference<String>();
        edt(()->{
            ok(ca.getSelectedIndex()==-1&&!nut(form,"Xác nhận đặt lịch").isEnabled(),"Chưa chọn ca thì chưa xác nhận");
            ca.setSelectedIndex(0);
            ok(((JTextField)get(form,"phong")).getText().contains("PK01")&&gioChon.getItemCount()==1
                    &&gioChon.getSelectedIndex()==-1,"Chọn ca tự điền phòng và chỉ hiện giờ trống");
            gioChon.setSelectedIndex(0);
            ((JTextField)get(form,"ghiChu")).setText("Nhắc qua điện thoại");
            goiThu(form,"khiLuu",new Class<?>[]{Consumer.class},(Consumer<String>)ma::set);
            return null;
        });
        render(form,730,540,"dat-lich-tai-kham-modal.png");
        edt(()->{nut(form,"Xác nhận đặt lịch").doClick(0);return null;});
        waitFor(()->"LH-TEST".equals(ma.get()));
        ok(dx.maDX().equals(yeuCau.get().getMaDX())&&dx.maBN().equals(yeuCau.get().getMaBN())
                &&gio.equals(yeuCau.get().getGioBatDau())&&"Nhắc qua điện thoại".equals(yeuCau.get().getGhiChu()),
                "Xác nhận gửi đúng đề xuất, bệnh nhân, giờ và ghi chú");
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
        var ui = edt(()->taoThu(DanhSachChoKhamGUI.class,new Class<?>[]{DanhSachChoKhamBUS.class,KhamBenhBUS.class,Consumer.class},
                bus,new KhamBenhBUS(null),(Consumer<String>)ma->{}));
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

    private static void kiemTraChinhNhaVaThuMotPhan()throws Exception{
        var goi=dichVu("DV999","Niềng răng hàm trên","Gói",new BigDecimal("16000000"),DichVu.PhamVi.HAM_TREN);
        goi.setNhom(DichVu.Nhom.CHINH_NHA);
        var f=edt(()->new DichVuLanKhamPanel(List.of(goi),null,false,List.of(),List.of()));
        edt(()->{
            ((JComboBox<?>)get(f,"nhomDichVu")).setSelectedIndex(1);
            ((JComboBox<?>)get(f,"dichVu")).setSelectedItem(goi);
            ok(f.taoPhacDoMoi()&&nut(f,"Tạo phác đồ").isEnabled(),"Chỉnh nha yêu cầu phác đồ");
            var rang=children(f).stream().filter(NutRang.class::isInstance).map(NutRang.class::cast).toList();
            ok(rang.size()==32&&rang.stream().filter(NutRang::isSelected).count()==16
                    &&rang.stream().noneMatch(NutRang::isEnabled),"Gói hàm trên tô 16 răng và khóa sơ đồ");
            var dk=f.dichVu();
            ok(dk.rang().isEmpty()&&dk.soLuong()==1&&"Hàm trên".equals(dk.phamViHam())
                    &&coChu(f,"16.000.000"),"Gói hàm trên tính đúng một gói, không lưu 16 răng vào báo giá");
            return null;
        });
        render(f,800,375,"chinh-nha-ham-tren.png");
        var h=new HoaDon();
        h.setLoaiHoaDon(iuh.se.nhom19.entity.enums.LoaiHoaDon.PHAC_DO);
        h.setMaHD("HD-CHINH-NHA");
        h.setMaKHDT("KH-CHINH-NHA");
        h.setTenPhacDo("Niềng răng toàn hàm");
        h.setNgayLap(java.time.LocalDateTime.now());
        h.setTrangThai(TrangThaiHoaDon.THANH_TOAN_MOT_PHAN);
        var bn=new BenhNhan();
        bn.setHoTen("Nguyễn Văn Mẫu");bn.setSoDienThoai("0900000000");
        h.setBenhNhan(bn);
        h.setDaThu(new BigDecimal("10000000"));
        var chiTiet=new ChiTietHoaDon("CT",h.getMaHD(),null,"Niềng răng toàn hàm",new BigDecimal("30000000"),1);
        chiTiet.setPhamVi("Hai hàm");
        h.setChiTiet(List.of(chiTiet));
        var lanThu=new ThanhToan("TT-MAU",h.getMaHD(),h.getNgayLap(),PhuongThucThanhToan.TIEN_MAT,
                iuh.se.nhom19.entity.enums.TrangThaiThanhToan.DA_THANH_TOAN,h.getDaThu(),null);
        lanThu.setTenNVXacNhan("Lễ tân mẫu");
        var gia=new java.util.concurrent.atomic.AtomicReference<BigDecimal>();
        var bus=new ThuNganBUS(null){
            @Override public List<KhoanTheoPhieu> danhSachThu(){return List.of();}
            @Override public List<HoaDon> danhSachPhacDo(){return List.of(h);}
            @Override public KhoanPhacDo chiTietPhacDo(String ma){return new KhoanPhacDo(h,List.of(lanThu),List.of());}
        };
        var soChoThu=new AtomicInteger(-1);
        var thu=edt(()->{
            var trang=taoThuNganThu(bus,(ma,so)->{
                var anh=new BufferedImage(128,128,BufferedImage.TYPE_INT_RGB);
                var g=anh.createGraphics();
                g.setColor(Color.WHITE);g.fillRect(0,0,128,128);
                g.setColor(GiaoDienChung.PHU);g.drawRect(0,0,127,127);
                g.drawString("QR giả lập",32,68);
                g.dispose();
                gia.set(so);return anh;
            });
            trang.addPropertyChangeListener(ThuNganGUI.THAY_DOI_CHO_THU,e->soChoThu.set((Integer)e.getNewValue()));
            return trang;
        });
        JTable bang=(JTable)get(thu,"bang");
        waitFor(()->bang.getRowCount()==1);
        edt(()->{
            ok(bang.getValueAt(0,4).toString().contains("30.000.000")
                    &&bang.getValueAt(0,5).toString().contains("20.000.000")
                    &&bang.getValueAt(0,6).equals("Thanh toán một phần"),"Thu ngân tách tổng phác đồ và số dư của hóa đơn");
            ((JComboBox<?>)get(thu,"trangThai")).setSelectedIndex(5);
            ok(bang.getRowCount()==1,"Bộ lọc một phần giữ đúng hóa đơn đang thu");
            ok(soChoThu.get()==1,"Hóa đơn thanh toán một phần vẫn được tính trong huy hiệu Thu ngân");
            bang.setRowSelectionInterval(0,0);
            nut(thu,"Xem chi tiết").doClick(0);
            return null;
        });
        waitFor(()->coChu(thu,"Lịch sử thanh toán"));
        render(thu,1158,684,"hoa-don-phac-do-thu-mot-phan.png");
        var p=edt(()->taoFormThanhToanThu(thu,h,"Niềng răng toàn hàm",()->{},()->{}));
        edt(()->{
            var combo=children(p).stream().filter(c->c instanceof JComboBox<?> x&&x.getSelectedItem() instanceof PhuongThucThanhToan)
                    .map(c->(JComboBox<?>)c).findFirst().orElseThrow();
            var nhap=children(p).stream().filter(c->c instanceof JTextField tf&&tf.getColumns()==14)
                    .map(JTextField.class::cast).findFirst().orElseThrow();
            nhap.setText("5000000");
            combo.setSelectedItem(PhuongThucThanhToan.CHUYEN_KHOAN);
            ok(!nut(p,"Xác nhận thanh toán").isEnabled()&&coChu(p,"15.000.000"),"Thu 5 triệu dự kiến còn 15 triệu và yêu cầu đối chiếu");
            return null;
        });
        waitFor(()->new BigDecimal("5000000").equals(gia.get()));
        edt(()->{nut(p,"Thanh toán hết").doClick(0);return null;});
        waitFor(()->new BigDecimal("20000000").equals(gia.get()));
        edt(()->{
            ok(coChu(p,"Còn lại sau lần này 0"),"QR cập nhật từ 5 triệu sang toàn bộ số dư 20 triệu");
            return null;
        });
        waitFor(()->coChu(p,"Quét mã bằng ứng dụng ngân hàng"));
        render(p,610,575,"thu-mot-phan-chinh-nha.png");
        edt(()->{
            h.setDaThu(h.tinhTongTien());
            h.setTrangThai(TrangThaiHoaDon.DA_THANH_TOAN);
            nut(thu,"Làm mới").doClick(0);
            return null;
        });
        waitFor(()->soChoThu.get()==0);
        ok(true,"Khi đã thanh toán hết, Thu ngân gửi số 0 để ẩn huy hiệu");
    }

    private static void kiemTraChuyenKhoan(ThuNganBUS.KhoanTheoPhieu dong,TaiChinhKeHoachBUS.ChiTietGoi goi)
            throws Exception {
        var h = new HoaDon();
        h.setMaHD("HD-MAU");
        h.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
        h.setChiTiet(List.of(new ChiTietHoaDon("CT",h.getMaHD(),"CTPK","Dịch vụ mẫu",dong.tong(),1)));
        var cho = new ThuNganBUS.KhoanTheoPhieu(dong.phieu(),h,dong.maGoi(),dong.tenGoi(),dong.tenDot(),
                true,false,dong.dongTien());
        var bus = new ThuNganBUS(null) {
            @Override public List<HoaDon> danhSachPhacDo(){return List.of();}
            @Override public List<KhoanTheoPhieu> danhSachThu(){return List.of(cho);}
            @Override public ChiTietThu chiTietThu(String ma){return new ChiTietThu(cho,goi,null);}
        };
        var lan = new AtomicInteger();
        var thu = edt(()->taoThuNganThu(bus,(maHD,soTien)->{
            if (!h.getMaHD().equals(maHD) || soTien.compareTo(dong.tong())!=0)
                throw new AssertionError("QR phải lấy mã và số tiền của hóa đơn đang mở.");
            if (lan.incrementAndGet()==1) throw new IOException("Giả lập không tải được QR.");
            return new BufferedImage(160,160,BufferedImage.TYPE_INT_RGB);
        }));
        JPanel ui=edt(()->taoFormThanhToanThu(thu,h,"Hóa đơn lượt khám",()->{},()->{}));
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
