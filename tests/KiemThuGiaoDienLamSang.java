package iuh.se.nhom19.gui;

import java.awt.Color;
import java.awt.Component;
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
import javax.swing.*;
import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.dao.DotDieuTriDAO;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.PhuongThucThanhToan;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.entity.enums.TrangThaiDot;
import iuh.se.nhom19.entity.enums.TrangThaiKeHoach;
import static iuh.se.nhom19.gui.KiemThuRedesignLichHen.*;

/** Kiểm tra bố cục và chuyển màn Swing với dữ liệu giả lập. */
public final class KiemThuGiaoDienLamSang {
    private static final String PHIEU="PK-MAU";
    private static final BigDecimal CAO_RANG=new BigDecimal("250000");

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
                boolean thayDayDu=children(trang).stream()
                        .anyMatch(x->x instanceof JButton b&&b.getText().equals(tenNut)
                                && b.getWidth()>=b.getMinimumSize().width && b.getHeight()>=b.getMinimumSize().height
                                && b.getVisibleRect().contains(0,0,b.getWidth(),b.getHeight()));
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
            ok(coChu(ui,"Trần Minh An")&&((JTextField)get(ui,"chanDoan")).getText().equals("Đau răng 16"),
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
                var editor=(SoanBuoiDieuTriPanel)get(doiTuong,"buoi");
                ok(editor.doc().getFirst().dichVu().isEmpty(),"Buổi mới không tự chọn toàn bộ dịch vụ");
                ok(children(ui).stream().noneMatch(x->x instanceof BoChonNgay),
                        "Bước 1 và bảng bước 2 dùng ngày dự kiến riêng trong hộp buổi");
                nut(ui,"Quay lại").doClick(0);
                ((JTextField)get(ui,"ten")).setText("Phác đồ do nha sĩ đặt tên");
                ((JRadioButton)get(ui,"hienTai")).doClick(0);
                nut(ui,"Tiếp theo").doClick(0);
                ok(ui.docForm().getCacDot().getFirst().getCacBuoi().getFirst().ganPhieuKhoiTao(),
                        "Bắt đầu hiện tại đánh dấu liên kết buổi đầu");
                nut(ui,"Quay lại").doClick(0);
                ((JRadioButton)get(ui,"lanSau")).doClick(0);
                nut(ui,"Tiếp theo").doClick(0);
                ok(!ui.docForm().getCacDot().getFirst().getCacBuoi().getFirst().ganPhieuKhoiTao(),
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
                        var last=ui.docForm().getCacDot().getFirst().getCacBuoi().getLast();
                        ok(last.theoDoi()!=null&&last.dichVu().isEmpty()&&last.thoiLuong()==15,
                                "Lưu buổi theo dõi không chọn dịch vụ tính phí");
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

        }finally{
            if(cuaSo!=null)edt(()->{cuaSo.dispose();return null;});
        }
    }

    private static void chonRang(Component goc,String ma){
        children(goc).stream().filter(c->c instanceof JToggleButton b&&ma.equals(b.getText()))
                .map(JToggleButton.class::cast).findFirst().orElseThrow().doClick(0);
    }

    private static void kiemTraChiTietPhacDo(boolean nativeUI) throws Exception {
        var p=phieu();
        var phien=new iuh.se.nhom19.utils.PhienDangNhap();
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
        var kh=new KeHoachDieuTriBUS(phien){@Override public List<KeHoachDieuTri> lay(String id){return List.of(keHoach);}};
        var kham=new KhamBenhBUS(phien){
            @Override public DotDieuTriDAO.LienKet dotCuaLuot(String id){return null;}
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
                a->{},b->{},c->{},kh,kham,tc));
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
        waitFor(()->coChu(chiTiet,"Cần thu hiện tại"));
        edt(()->{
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
        edt(()->{nut(ui,"‹ Danh sách phác đồ").doClick(0);return null;});
        render(ui,1120,640,"phac-do-danh-sach.png");
        kiemTraNutTheoKichThuoc(ui,"Xem chi tiết");
        if(nativeUI)kiemTraSuaPhacDo(keHoach,p.getNgayKham());
    }

    private static void kiemTraSuaPhacDo(KeHoachDieuTri k,LocalDate ngayKham)throws Exception {
        var p=edt(()->new BaoGiaPhacDoPanel(k,List.of(),List.of(),"Nha sĩ thử",false,"Bệnh nhân thử",PHIEU,ngayKham,""));
        edt(()->{p.choCapNhatDichVu(Set.of(),null,true);return null;});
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
                ten.setText("Tên thử khi lưu thất bại");
                nut(p,"Tiếp theo").doClick(0);
                ok(children(p).stream().filter(x->x instanceof JButton b&&b.getToolTipText()!=null
                        &&(b.getToolTipText().startsWith("Sửa phạm vi")||b.getToolTipText().startsWith("Bỏ dịch vụ")))
                                .noneMatch(Component::isEnabled),
                        "Giữ khóa các dòng giá đã xác nhận trong form sửa");
                var danhSachDot=children(p).stream().filter(x->x instanceof JButton b&&b.getText().contains("Đợt 2"))
                        .map(JButton.class::cast).findFirst().orElseThrow();
                danhSachDot.doClick(0);
                ok(nut(p,"+ Thêm dịch vụ vào buổi này").isEnabled(),"Wizard thêm dịch vụ ngay tại buổi tương lai");
                nut(p,"Tiếp theo").doClick(0);
                nut(p,"Lưu chỉnh sửa").doClick(0);
                return null;
            });
            waitFor(()->coChu(p,"Lỗi lưu kiểm thử"));
            edt(()->{
                ok(dialog.isShowing()&&!daGhi.get()&&"Tên thử khi lưu thất bại".equals(((JTextField)get(p,"ten")).getText()),
                        "Lỗi lưu giữ form và dữ liệu nhập, chưa thực hiện callback thành công");
                return null;
            });
            SwingUtilities.invokeLater(()->nut(p,"Hủy").doClick(0));
            var hopThoat=new java.util.concurrent.atomic.AtomicReference<JOptionPane>();
            waitFor(()->{
                for(var w:dialog.getOwnedWindows())if(w.isShowing())for(var c:children(w))if(c instanceof JOptionPane op){
                    hopThoat.set(op);return true;
                }
                return false;
            });
            edt(()->{hopThoat.get().setValue(JOptionPane.YES_OPTION);return null;});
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
        var ui=edt(()->new DeXuatTaiKhamPanel(null,"",daChon::set,fake));
        var bang=(JTable)get(ui,"bang");
        waitFor(()->bang.getRowCount()==2);
        render(ui,1050,480,"cho-dat-lich-1366.png");
        edt(()->{
            ok("Trạng thái".equals(bang.getColumnName(7))&&"Yêu cầu đổi lịch".equals(bang.getValueAt(0,7))
                    &&"Tái khám".equals(bang.getValueAt(1,3)),
                    "Chờ đặt lịch tự tải chung hai nguồn và hiển thị yêu cầu đổi lịch");
            bang.setRowSelectionInterval(0,0);
            nut(ui,"Đổi lịch").doClick(0);
            ok(theoPhacDo.equals(daChon.get()),"Đổi lịch trả đúng yêu cầu và mã lịch chính thức cho form đặt lịch");
            return null;
        });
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
        var coCaDangLam = new AtomicBoolean(false);
        var daSuaDichVu=new java.util.concurrent.atomic.AtomicReference<KhamBenhBUS.DichVuThucTe>();
        var fake=new KhamBenhBUS(null) {
            @Override public PhieuKham layPhieu(String ma){return p;}
            @Override public HoSoBenhAn layHoSo(String ma){return hs;}
            @Override public HoSoBenhAn luuTienSu(String ma,HoSoBenhAn cu,String benh,String diUng,String canhBao){
                if(benh.equals("Lỗi kiểm thử"))throw new IllegalArgumentException("Lỗi lưu hồ sơ");
                cu.setTienSuBenh(benh);cu.setTienSuDiUng(diUng);cu.setGhiChuCanhBao(canhBao);return cu;
            }
            @Override public List<DichVu> layDichVuDangApDung(){return List.of(tram,layCao);}
            @Override public List<DichVuLichHen> layDangKy(String ma){throw new AssertionError("Màn khám không cần tải dịch vụ lịch hẹn");}
            @Override public List<PhieuKham> layLichSu(String ma,LocalDate a,LocalDate b){return List.of();}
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
            ok(coChu(kham,"Phiếu khám · Chỉ đọc") && nut(kham,"Kiểm tra lại ca làm").isEnabled(),
                    "Phiếu đang khám ngoài ca là chỉ đọc và có nút kiểm tra lại");
            coCaDangLam.set(true);
            nut(kham,"Kiểm tra lại ca làm").doClick(0);
            return null;
        });
        waitFor(()->children(kham).stream().anyMatch(x -> x instanceof JButton b && b.getText().equals("Kiểm tra & hoàn tất")));
        edt(()->{
            ok(nut(kham,"Kiểm tra & hoàn tất").isEnabled(),"Vào ca hợp lệ có thể mở lại màn ghi và hoàn tất");
            ok("STT 021".equals(((JLabel)get(kham,"soThuTu")).getAccessibleContext().getAccessibleName())
                    &&p.getBenhNhan().getHoTen().equals(((JLabel)get(kham,"ten")).getText())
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
                    var gia=wizard.docForm().getCacDot().getFirst().getBaoGia().getFirst();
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
                    &&!coChu(kham,"Chẩn đoán bổ sung")&&!coChu(kham,"Đơn thuốc")&&coChu(kham,"Lý do khám"),
                    "Màn khám có lý do khám và một vùng chẩn đoán tự động");
            ok(children(kham).stream().noneMatch(x->x instanceof JTabbedPane),"Màn khám dùng bản nhập và hành động riêng");
            return null;
        });
        if(java.util.Arrays.asList(args).contains("--native")){
            for(String ten:List.of("Hồ sơ bệnh án","Lịch sử khám","Ghi nhận răng")){
                SwingUtilities.invokeLater(()->nut(kham,ten).doClick(0));
                waitFor(()->get(kham,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
                var dlg=(JDialog)get(kham,"cuaSoPhu");
                try{
                    kiemTraChanDialog(dlg,ten.equals("Ghi nhận răng")?"Lưu ghi nhận":"Đóng");
                    render(dlg.getContentPane(),dlg.getContentPane().getWidth(),dlg.getContentPane().getHeight(),
                            ten.equals("Hồ sơ bệnh án")?"drawer-ho-so.png":ten.equals("Lịch sử khám")?"drawer-lich-su.png":"ghi-nhan-fdi.png");
                    edt(()->{
                        if(ten.equals("Hồ sơ bệnh án")){
                            ok(children(dlg).stream().noneMatch(JTextArea.class::isInstance)&&coChu(dlg,"Penicillin"),"Hồ sơ mở ở chế độ xem");
                            nut(dlg,"Chỉnh sửa").doClick(0);
                            var editor=children(dlg).stream().filter(JTextArea.class::isInstance).map(JTextArea.class::cast).findFirst().orElseThrow();
                            editor.setText("Bản nhập thử");nut(dlg,"Hủy").doClick(0);
                            ok(coChu(dlg,"Hen phế quản")&&!coChu(dlg,"Bản nhập thử"),"Hủy khôi phục hồ sơ");
                        }else if(ten.equals("Lịch sử khám"))ok(coChu(dlg,"Chưa có lịch sử khám"),"Drawer lịch sử rỗng");
                        else{
                            var rang=children(dlg).stream().filter(NutRang.class::isInstance).map(NutRang.class::cast).toList();
                            ok(rang.size()==32&&rang.getFirst().getText().equals("18")&&rang.getLast().getText().equals("38"),
                                    "Sơ đồ vector có 32 răng theo FDI");
                            rang.stream().filter(n->n.getText().equals("16")).findFirst().orElseThrow().doClick(0);
                            nut(dlg,"Bỏ ghi nhận").doClick(0);ok(coChu(dlg,"1 răng đã ghi nhận"),"Bỏ ghi nhận chỉ thay đổi bản nháp");
                        }
                        return null;
                    });
                    if(ten.equals("Hồ sơ bệnh án")){
                        edt(()->{nut(dlg,"Chỉnh sửa").doClick(0);
                            children(dlg).stream().filter(JTextArea.class::isInstance).map(JTextArea.class::cast).findFirst().orElseThrow().setText("Lỗi kiểm thử");
                            nut(dlg,"Lưu thay đổi").doClick(0);return null;});
                        waitFor(()->coChu(dlg,"Lỗi lưu hồ sơ"));
                        edt(()->{
                            var o=children(dlg).stream().filter(JTextArea.class::isInstance).map(JTextArea.class::cast).toList();
                            ok(o.getFirst().getText().equals("Lỗi kiểm thử"),"Lỗi lưu giữ bản nhập");
                            var timer=new Timer(80,ev->{
                                for(var w:java.awt.Window.getWindows())if(w instanceof JDialog hop&&hop!=dlg&&hop.isShowing()){
                                    children(hop).stream().filter(JOptionPane.class::isInstance).map(JOptionPane.class::cast)
                                            .findFirst().ifPresent(option->option.setValue(JOptionPane.NO_OPTION));
                                }
                            });
                            timer.start();
                            try{dlg.dispatchEvent(new java.awt.event.WindowEvent(dlg,java.awt.event.WindowEvent.WINDOW_CLOSING));}
                            finally{timer.stop();}
                            ok(dlg.isShowing()&&o.getFirst().getText().equals("Lỗi kiểm thử"),"Đóng khi chưa lưu có thể chọn tiếp tục chỉnh sửa");
                            o.getFirst().setText("Tiền sử đã cập nhật "+"Nội dung dài. ".repeat(35));o.get(2).setText("Cảnh báo đã cập nhật");
                            nut(dlg,"Lưu thay đổi").doClick(0);return null;
                        });
                        waitFor(()->coChu(kham,"Cảnh báo đã cập nhật"));
                        ok(coChu(dlg,"Tiền sử đã cập nhật"),"Lưu hồ sơ đồng bộ header và chế độ xem");
                    }
                }finally{edt(()->{dlg.dispose();return null;});}
            }
        }
        if(java.util.Arrays.asList(args).contains("--native")){
            var cu=phieu();cu.setMaPhieuKham("PK-CU");cu.setTrangThaiKham(TrangThaiKham.DA_KHAM);
            var gan=phieu();gan.setMaPhieuKham("PK-GAN");gan.setNgayKham(cu.getNgayKham().plusDays(1));gan.setTrangThaiKham(TrangThaiKham.DA_KHAM);
            gan.setChanDoan("Răng 26: Răng mẻ");gan.setDanhSachDichVu(List.of(dongCu));
            edt(()->{field(kham,"lichSu").set(kham,List.of(cu,gan,p));return null;});
            SwingUtilities.invokeLater(()->nut(kham,"Lịch sử khám").doClick(0));
            waitFor(()->get(kham,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
            var d=(JDialog)get(kham,"cuaSoPhu");
            try{
                render(d.getContentPane(),d.getContentPane().getWidth(),d.getContentPane().getHeight(),"timeline-lich-su.png");
                edt(()->{
                    var cards=children(d).stream().filter(JButton.class::isInstance).map(JButton.class::cast)
                            .filter(n->n.getText().contains("PK-")).toList();
                    ok(cards.size()==2&&cards.getFirst().getText().contains("PK-GAN")&&cards.getFirst().getIcon()==UIManager.getIcon("Tree.expandedIcon"),
                            "Lịch sử loại phiếu hiện tại và mở phiếu gần nhất");
                    cards.getFirst().doClick(0);cards.getLast().doClick(0);
                    ok(cards.getFirst().getIcon()==UIManager.getIcon("Tree.collapsedIcon")&&cards.getLast().getIcon()==UIManager.getIcon("Tree.expandedIcon"),"Các thẻ thu/mở độc lập");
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
            var phien=new iuh.se.nhom19.utils.PhienDangNhap();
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
            ok(nut(khamTheoRang,"Hồ sơ bệnh án").isEnabled()&&nut(khamTheoRang,"Xem phác đồ").isEnabled(),
                    "Tải số dư xong, các nút của thẻ bệnh nhân thao tác được");
            for(String tenNut:List.of("+ Thêm dịch vụ","Kiểm tra & hoàn tất")){
                var b=nut(khamTheoRang,tenNut);
                var ui=(com.formdev.flatlaf.ui.FlatButtonUI)b.getUI();
                ok(Color.decode("#2A7E92").equals(color(b,"getBackground"))&&Color.WHITE.equals(color(b,"getForeground"))
                        &&Color.WHITE.equals(ui.getStyleableValue(b,"hoverForeground"))
                        &&Color.WHITE.equals(ui.getStyleableValue(b,"pressedForeground"))
                        &&Color.WHITE.equals(ui.getStyleableValue(b,"focusedForeground")),
                        tenNut+" giữ chữ trắng trong các trạng thái thao tác");
            }
            return null;
        });
        kiemTraNutTheoKichThuoc(khamTheoRang,"Xem phác đồ");
        kiemTraNutTheoKichThuoc(khamTheoRang,"Chỉnh sửa phác đồ");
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
                new BuoiDieuTri("BU2","DT03",2,"Kiểm tra răng 16",null,List.of(),
                        15,p.getNgayKham().plusDays(7),null,null,false,null,null,null,null,null,null)));
        phacDoTiep.setCacDot(List.of(dotTiep));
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
        if(java.util.Arrays.asList(args).contains("--native")){
            SwingUtilities.invokeLater(()->nut(khamTiep,"Tiếp tục phác đồ").doClick(0));
            waitFor(()->get(khamTiep,"cuaSoPhu") instanceof JDialog d&&d.isShowing());
            var d=(JDialog)get(khamTiep,"cuaSoPhu");
            try{
                kiemTraChanDialog(d,"Tiếp tục điều trị");
                edt(()->{
                    ok(coChu(d,"Đã hoàn thành")&&coChu(d,"Kiểm tra răng 16")&&coChu(d,"Sử dụng phiếu hiện tại"),
                            "Modal phân biệt buổi đã hoàn thành và buổi hợp lệ sẽ dùng phiếu hiện tại");
                    return null;
                });
                render(d.getContentPane(),d.getContentPane().getWidth(),d.getContentPane().getHeight(),"tiep-tuc-phac-do.png");
                edt(()->{nut(d,"Hủy").doClick(0);return null;});
                waitFor(()->!d.isShowing());
                ok(get(khamTiep,"dot")==null,"Đóng modal không tạo liên kết");
            }finally{edt(()->{d.dispose();return null;});}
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
            @Override public List<KhoanTheoPhieu> danhSachThu(){return List.of(dong);}
            @Override public ChiTietThu chiTietThu(String ma){return new ChiTietThu(dong,goi,null,List.of(new DeXuatTaiKhamBUS.LichTiepTheo(dxThu,null)));}
        };
        var quyen=edt(()->new ThuNganGUI(null,thu));
        JTable bang=(JTable)get(quyen,"bang");
        waitFor(()->bang.getRowCount()==1);
        render(quyen,1158,684,"thu-ngan-danh-sach-redesign.png");
        edt(()->{
            ok(children(quyen).stream().noneMatch(JTabbedPane.class::isInstance)&&bang.getColumnCount()==6
                    &&bang.getValueAt(0,3).toString().contains("Phác đồ + Khám lẻ"),"Thu ngân dùng bảng thống nhất, gộp lượt hỗn hợp");
            var loai=(JComboBox<?>)get(quyen,"loai");
            loai.setSelectedIndex(1);ok(bang.getRowCount()==0,"Lọc khám lẻ bỏ lượt có khoản thuộc phác đồ");
            loai.setSelectedIndex(2);ok(bang.getRowCount()==1,"Lọc theo phác đồ bao gồm lượt hỗn hợp");
            var tt=(JComboBox<?>)get(quyen,"trangThai");
            tt.setSelectedIndex(3);ok(bang.getRowCount()==0,"Bộ lọc đã thanh toán không hiện phiếu chờ thu");
            tt.setSelectedIndex(0);
            ok(((JLabel)get(quyen,"luotChoThu")).getText().equals("01"),"Đếm lượt chờ thu độc lập với bộ lọc");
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
                ok(GiaoDienChung.VANG.equals(dai.getForeground())&&coChu(the,"Dị ứng: Chưa ghi nhận · Tiền sử: Chưa ghi nhận"),
                        "Dữ liệu sức khỏe bỏ trống dùng cảnh báo vàng");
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
                ok(GiaoDienChung.DO.equals(dai.getForeground())&&coChu(the,"Không dung nạp thuốc A<br>Tiền sử: Tăng huyết áp"),
                        "Nội dung sức khỏe quan trọng có màu đỏ và tách dòng, kể cả khi mở đầu bằng “Không”");
                return null;
            });
            render(the,1134,edt(()->the.getPreferredSize().height),"dau-kham-canh-bao.png");
            edt(()->{
                hs.setTienSuDiUng("Không");hs.setTienSuBenh("Chưa rõ");
                call(kham,"dienDaiBenhNhan");
                ok(GiaoDienChung.VANG.equals(dai.getForeground())&&coChu(the,"Dị ứng: Không ghi nhận · Tiền sử: Chưa ghi nhận"),
                        "Một mục chưa rõ vẫn hiển thị cảnh báo vàng");
                hs.setGhiChuCanhBao("Lưu ý từ hồ sơ");
                call(kham,"dienDaiBenhNhan");
                ok(GiaoDienChung.DO.equals(dai.getForeground())&&coChu(the,"Cảnh báo: Lưu ý từ hồ sơ"),
                        "Ghi chú cảnh báo được hiển thị kể cả khi tiền sử chưa điền");
                ok(List.of("hoSoNut","lichSuNut","phacDoNut").stream().allMatch(ten->button(kham,ten).getIcon()!=null),
                        "Ba nút tra cứu trên header dùng icon và giữ nhãn chữ");
                return null;
            });
        }finally{
            edt(()->{
                hs.setTienSuDiUng(cuDiUng);hs.setTienSuBenh(cuBenh);hs.setGhiChuCanhBao(cuCanhBao);
                call(kham,"dienDaiBenhNhan");
                return null;
            });
        }
        kiemTraNutTheoKichThuoc(kham,"Hồ sơ bệnh án");
        kiemTraNutTheoKichThuoc(kham,"Lịch sử khám");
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
        var form=edt(()->new DatLichTaiKhamDialog(bus,dx));
        edt(()->{form.taiCa();return null;});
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
            form.khiLuu(ma::set);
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
            if (!h.getMaHD().equals(maHD) || soTien.compareTo(dong.tong())!=0)
                throw new AssertionError("QR phải lấy mã và số tiền của hóa đơn đang mở.");
            if (lan.incrementAndGet()==1) throw new IOException("Giả lập không tải được QR.");
            return new BufferedImage(160,160,BufferedImage.TYPE_INT_RGB);
        }));
        JTable bang=(JTable)get(ui,"bang");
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
