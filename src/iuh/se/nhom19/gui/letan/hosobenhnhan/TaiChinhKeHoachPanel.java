package iuh.se.nhom19.gui.letan.hosobenhnhan;

import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS;
import iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS.*;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.utils.time.ThoiGian;

final class TaiChinhKeHoachPanel extends JPanel {
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            NGAY_GIO=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final TaiChinhKeHoachBUS bus;
    private final CardLayout the=new CardLayout();
    private final JPanel danhSach=GiaoDienChung.doc(), chiTiet=GiaoDienChung.doc();
    private String maBN;
    private boolean daTai;
    private int lanTai;

    TaiChinhKeHoachPanel(TaiChinhKeHoachBUS bus){
        this.bus=bus;
        setLayout(the);
        setOpaque(false);
        add(PhongCachLichHen.cuonDoc(danhSach),"danhSach");
        add(PhongCachLichHen.cuonDoc(chiTiet),"chiTiet");
    }

    void chonBenhNhan(String ma){
        if(Objects.equals(maBN,ma))return;
        maBN=ma;
        daTai=false;
        lanTai++;
        dienThongBao(danhSach,ma==null?"Chọn bệnh nhân để xem phác đồ.":" ");
        dienThongBao(chiTiet," ");
        the.show(this,"danhSach");
    }

    void taiNeuCan(){
        if(maBN==null||daTai)return;
        daTai=true;
        String ma=maBN;
        tai(danhSach,()->bus.traCuuTheoBenhNhan(ma),this::dienDanhSach);
    }

    private <T> void tai(JPanel noi,Callable<T> doc,Consumer<T> dien){
        int lan=++lanTai;
        dienThongBao(noi,"Đang tải phác đồ…");
        new SwingWorker<T,Void>(){
            @Override protected T doInBackground()throws Exception{return doc.call();}
            @Override protected void done(){
                if(lan!=lanTai)return;
                try{dien.accept(get());}
                catch(Exception loi){
                    dienThongBao(noi,"Chưa tải được dữ liệu phác đồ. Vui lòng thử lại.");
                    if(noi==danhSach){
                        daTai=false;
                        var thuLai=PhongCachLichHen.nut("Thử lại",false);
                        thuLai.addActionListener(e->taiNeuCan());
                        noi.add(thuLai);
                    }else noi.add(nutQuayLai());
                    noi.revalidate();
                    noi.repaint();
                }
            }
        }.execute();
    }

    private void dienDanhSach(List<TomTatTraCuu> ds){
        danhSach.removeAll();
        if(ds.isEmpty()){dienThongBao(danhSach,"Chưa có phác đồ điều trị.");return;}
        for(var k:ds){
            var than=tomTat(k);
            var xem=PhongCachLichHen.nut("Xem chi tiết",true);
            xem.addActionListener(e->{
                String bn=maBN;
                the.show(this,"chiTiet");
                tai(chiTiet,()->bus.traCuuChiTiet(bn,k.soDu().maKHDT()),this::dienChiTiet);
            });
            var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));
            nut.setOpaque(false);
            nut.add(xem);
            than.add(nut);
            GiaoDienChung.them(danhSach,card(than));
        }
        danhSach.revalidate();
        danhSach.repaint();
    }

    private void dienChiTiet(ChiTietTraCuu g){
        chiTiet.removeAll();
        var dieuHuong=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        dieuHuong.setOpaque(false);
        dieuHuong.add(nutQuayLai());
        GiaoDienChung.them(chiTiet,dieuHuong);
        var thongTin=tomTat(g.tomTat());
        thongTin.add(GiaoDienChung.chu("Nha sĩ phụ trách · "+Objects.toString(g.nhaSi(),"Chưa xác định"),13,false));
        if(g.denHan()!=null)thongTin.add(GiaoDienChung.chu("Cần thu hiện tại · "+tien(g.denHan()),13,true));
        GiaoDienChung.them(chiTiet,card(thongTin));

        var dots=GiaoDienChung.doc();
        GiaoDienChung.them(dots,GiaoDienChung.chu("Đợt và buổi điều trị",16,true));
        if(g.cacDot().isEmpty())dots.add(GiaoDienChung.chu("Chưa có đợt điều trị.",13,false));
        for(var dot:g.cacDot()){
            var noi=GiaoDienChung.doc();
            GiaoDienChung.them(noi,GiaoDienChung.chu(dot.ten()+" · "+dot.trangThai(),14,true));
            if(dot.cacBuoi().isEmpty())noi.add(GiaoDienChung.chu("Chưa có thông tin buổi.",13,false));
            for(var buoi:dot.cacBuoi()){
                var dong=GiaoDienChung.doc();
                dong.add(PhongCachLamSang.vanBan(buoi.ten(),13,true));
                String ngay=buoi.ngay()==null?"Chưa xác định ngày":buoi.ngay().format(NGAY);
                dong.add(PhongCachLamSang.vanBan(ngay+(buoi.phut()>0?" · "+buoi.phut()+" phút":"")
                        +" · "+buoi.tienDo()+" · "+buoi.trangThaiLich(),12,false));
                GiaoDienChung.them(noi,dong);
            }
            GiaoDienChung.them(dots,card(noi));
        }
        GiaoDienChung.them(chiTiet,dots);
        GiaoDienChung.them(chiTiet,hoaDon(g.hoaDon()));
        chiTiet.revalidate();
        chiTiet.repaint();
    }

    private JButton nutQuayLai(){
        var nut=PhongCachLichHen.nut("Về danh sách phác đồ",false);
        PhongCachLichHen.ganIcon(nut,BieuTuongMenu.QUAY_LAI);
        nut.addActionListener(e->{lanTai++;the.show(this,"danhSach");});
        return nut;
    }

    private JPanel tomTat(TomTatTraCuu k){
        var than=GiaoDienChung.doc();
        var dau=new JPanel(new BorderLayout(8,0));
        dau.setOpaque(false);
        dau.add(PhongCachLamSang.vanBan(k.soDu().ten(),16,true));
        dau.add(GiaoDienChung.nhanTrangThai(k.trangThai()),BorderLayout.EAST);
        GiaoDienChung.them(than,dau);
        String buoi=k.soBuoi()==0?"Chưa xác định":k.buoiXong()+"/"+k.soBuoi()+" buổi";
        GiaoDienChung.them(than,GiaoDienChung.chu("Tiến độ điều trị · "+buoi,13,false));
        var s=k.soDu();
        String conLai;
        try{conLai=tien(s.conLai());}catch(IllegalArgumentException loi){conLai="Cần đối soát";}
        GiaoDienChung.them(than,PhongCachLichHen.hang(
                chiSo("Tổng chi phí",tien(s.giaThoaThuan())),
                chiSo("Đã thanh toán",tien(s.daThu())),chiSo("Còn phải trả",conLai)));
        if(s.giaThoaThuan()!=null&&s.giaThoaThuan().signum()>0){
            int daThu=s.phanTramDaThu();
            than.add(GiaoDienChung.chu("Thanh toán · "+daThu+"%",12,false));
            GiaoDienChung.them(than,PhongCachLamSang.tienDo(daThu,true));
        }
        return than;
    }

    private JPanel hoaDon(List<HoaDonTraCuu> ds){
        var than=GiaoDienChung.doc();
        var mo=new JToggleButton("Hóa đơn và lịch sử thanh toán",BieuTuongMenu.DICH_VU);
        mo.setHorizontalAlignment(SwingConstants.LEFT);
        GiaoDienChung.them(than,mo);
        var noi=GiaoDienChung.doc();
        if(ds.isEmpty())noi.add(GiaoDienChung.chu("Chưa lập hóa đơn.",13,false));
        for(var h:ds){
            GiaoDienChung.them(noi,GiaoDienChung.chu(h.ma()+" · "+h.trangThai(),14,true));
            String phamVi=h.hoaDonGop()?"Khoản thuộc phác đồ":"Giá trị hóa đơn";
            GiaoDienChung.them(noi,PhongCachLichHen.hang(chiSo(phamVi,tien(h.giaTri())),
                    chiSo("Đã thanh toán",tien(h.daThu())),chiSo("Còn dư nợ",tien(h.conLai()))));
            if(h.hoaDonGop())GiaoDienChung.them(noi,PhongCachLichHen.chiSo(
                    "Tổng giá trị toàn hóa đơn",BieuTuongMenu.THU_NGAN,GiaoDienChung.chu(tien(h.tongHoaDon()),14,true)));
            if(h.giaoDich().isEmpty()){
                GiaoDienChung.them(noi,GiaoDienChung.chu("Chưa có thanh toán được ghi nhận.",13,false));
                continue;
            }
            if(h.hoaDonGop())GiaoDienChung.them(noi,PhongCachLamSang.vanBan(
                    "Bảng giao dịch hiển thị số tiền của toàn hóa đơn. Số liệu trên chỉ tính phần thuộc phác đồ.",12,false));
            var model=new DefaultTableModel(new String[]{"Ngày","Phương thức","Số tiền"},0){
                @Override public boolean isCellEditable(int r,int c){return false;}
            };
            for(var tt:h.giaoDich())model.addRow(new Object[]{tt.getNgayThanhToan().format(NGAY_GIO),
                    tt.getPhuongThucThanhToan(),tien(tt.getSoTien())});
            var bang=new JTable(model);
            PhongCachLichHen.bang(bang,false);
            bang.setRowHeight(34);
            var tienPhai=new javax.swing.table.DefaultTableCellRenderer();
            tienPhai.setHorizontalAlignment(SwingConstants.RIGHT);
            bang.getColumn("Số tiền").setCellRenderer(tienPhai);
            var bangTt=new JPanel(new BorderLayout());
            bangTt.add(bang.getTableHeader(),BorderLayout.NORTH);
            bangTt.add(bang);
            GiaoDienChung.them(noi,bangTt);
        }
        noi.setVisible(false);
        than.add(noi);
        mo.addActionListener(e->{noi.setVisible(mo.isSelected());this.revalidate();});
        return card(than);
    }

    private static JPanel chiSo(String ten,String giaTri){
        var p=GiaoDienChung.doc();
        p.add(GiaoDienChung.chu(ten,12,false));
        p.add(GiaoDienChung.chu(giaTri,14,true));
        return p;
    }

    private static JPanel card(JComponent than){
        var p=PhongCachLichHen.card();
        p.add(than,BorderLayout.NORTH);
        return p;
    }

    private static void dienThongBao(JPanel p,String s){
        p.removeAll();
        var nhan=GiaoDienChung.chu(s,13,false);
        nhan.setForeground(GiaoDienChung.PHU);
        if(!s.isBlank())nhan.setIcon(BieuTuongMenu.GIOI_THIEU);
        p.add(nhan);
        p.revalidate();
        p.repaint();
    }

    private static String tien(BigDecimal so){return so==null?"Chưa xác định":ThoiGian.tien(so);}
}
