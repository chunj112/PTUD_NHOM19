package iuh.se.nhom19.gui.nhasi.donthuoc;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import iuh.se.nhom19.bus.khambenh.DonThuocBUS;
import iuh.se.nhom19.bus.danhmuc.ThuocBUS;
import iuh.se.nhom19.entity.hosobenhan.HoSoBenhAn;
import iuh.se.nhom19.entity.khambenh.DonThuoc;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

public final class DonThuocPanel extends JPanel {
    private static final DateTimeFormatter LUC=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final String phieuGoc;
    private final DonThuocBUS bus;
    private final ThuocBUS thuoc;
    private final boolean lichSu;
    private final JPanel noi=GiaoDienChung.doc();
    private final JLabel bao=PhongCachLamSang.vanBan(" ",12,false);
    private DonThuocBUS.ChungTu ct;
    private HoSoBenhAn hoSo;
    private boolean choSua;
    private String maPhieu;

    public DonThuocPanel(String phieuGoc,DonThuocBUS bus,ThuocBUS thuoc,boolean lichSu){
        this.phieuGoc=phieuGoc;this.bus=bus;this.thuoc=thuoc;this.lichSu=lichSu;
        setLayout(new BorderLayout());setOpaque(false);
        var card=PhongCachLamSang.the(10);card.add(noi);card.add(bao,BorderLayout.SOUTH);add(card);
        bao.setVisible(false);
        bao.addPropertyChangeListener("text",e->bao.setVisible(!bao.getText().isBlank()));
    }

    public void hoSo(HoSoBenhAn hs){hoSo=hs;}
    public void nap(String ma,boolean sua){
        choSua=sua;maPhieu=ma;ct=null;dien();tai();
    }

    private void tai(){
        String ma=maPhieu;
        TacVuGUI.chay(this,bao,()->bus.xem(phieuGoc,ma),d->{
            if(ma.equals(maPhieu)){ct=d;dien();}
            else tai();
        });
    }

    private void dien(){
        noi.removeAll();
        var d=ct==null?null:ct.don();
        boolean coDon=d!=null&&!d.daBo();
        if(coDon)GiaoDienChung.them(noi,GiaoDienChung.hangHaiDau(GiaoDienChung.chu("Đơn thuốc",15,true),
                PhongCachLamSang.trangThai(d.lucPhatHanh()==null?"Đã lưu":"Đã phát hành")));
        else GiaoDienChung.them(noi,GiaoDienChung.chu("Đơn thuốc",15,true));
        var thaoTac=new JPanel(new FlowLayout(FlowLayout.RIGHT,5,0));thaoTac.setOpaque(false);
        if(ct!=null&&!coDon){
            GiaoDienChung.them(noi,PhongCachLamSang.vanBan("Chưa có đơn thuốc cho lần khám này.",13,false));
            if(choSua&&!lichSu)thaoTac.add(nut("+ Kê đơn thuốc",true,()->sua(null,d==null?0:d.lanSua())));
        }
        if(coDon){
            GiaoDienChung.them(noi,PhongCachLamSang.vanBan(d.maHienThi()+" · "+d.cacThuoc().size()+" dòng thuốc"+
                    (lichSu?" · "+d.ngayKe().format(LUC)+" · "+d.tenNhaSi():""),13,false));
            if(lichSu)GiaoDienChung.them(noi,chiTiet(d,false));
            else if(d.loiDan()!=null&&!d.loiDan().isBlank())GiaoDienChung.them(noi,GiaoDienChung.chu("Có lời dặn của nha sĩ",12,false));
            thaoTac.add(nut("Xem đơn",false,()->JOptionPane.showMessageDialog(this,
                    cuonChiTiet(d),"Đơn thuốc "+d.maHienThi(),JOptionPane.PLAIN_MESSAGE)));
            if(choSua&&!lichSu&&d.lucPhatHanh()==null){
                thaoTac.add(nut("Chỉnh sửa",false,()->sua(d,d.lanSua())));
                thaoTac.add(nut("Bỏ đơn",false,()->{
                    if(JOptionPane.showConfirmDialog(this,"Bỏ đơn chưa phát hành?","Xác nhận",JOptionPane.YES_NO_OPTION)
                            ==JOptionPane.YES_OPTION)
                        TacVuGUI.chay(this,bao,()->{bus.bo(maPhieu,d.lanSua());return true;},x->tai());
                }));
            }
            thaoTac.add(nut(lichSu?"In lại đơn thuốc":"In đơn thuốc",true,this::moBanIn));
        }
        if(thaoTac.getComponentCount()>0)PhongCachLamSang.themSat(noi,thaoTac);
        revalidate();repaint();
    }

    private void sua(DonThuoc cu,int lan){
        new KeDonThuocDialog(this,thuoc,bus,ct.phieu(),cu,lan,hoSo==null?null:hoSo.getTienSuDiUng(),d->{
            ct=new DonThuocBUS.ChungTu(ct.phieu(),d);dien();
        },d->moBanIn()).setVisible(true);
    }

    private void moBanIn(){
        String ma=maPhieu;
        TacVuGUI.chay(this,bao,()->bus.xem(phieuGoc,ma),d->{
            if(d.don()==null||d.don().daBo()){tai();return;}
            ct=d;
            new XemTruocDonThuocDialog(this,bus,phieuGoc,d,this::tai).setVisible(true);
            tai();
        });
    }

    private static JScrollPane cuonChiTiet(DonThuoc d){
        var cuon=PhongCachLichHen.cuonDoc(chiTiet(d,true));
        cuon.setPreferredSize(new Dimension(530,400));return cuon;
    }

    private static JPanel chiTiet(DonThuoc d,boolean dau){
        var noi=GiaoDienChung.doc();
        if(dau)GiaoDienChung.them(noi,PhongCachLamSang.vanBan(d.maHienThi()+" · "+d.ngayKe().format(LUC)+" · "+d.tenNhaSi(),14,true));
        for(var t:d.cacThuoc()){
            GiaoDienChung.them(noi,PhongCachLamSang.vanBan(t.ten()+(t.hamLuong()==null?"":" · "+t.hamLuong())
                    +" · "+t.soLuong()+" "+t.donVi()+(t.soNgay()==null?"":" · "+t.soNgay()+" ngày"),13,true));
            GiaoDienChung.them(noi,PhongCachLamSang.vanBan(t.huongDan(),12,false));
        }
        if(d.loiDan()!=null&&!d.loiDan().isBlank())
            GiaoDienChung.them(noi,PhongCachLamSang.vanBan("Lời dặn\n"+d.loiDan(),12,false));
        return noi;
    }

    private static JButton nut(String ten,boolean chinh,Runnable lam){
        var nut=PhongCachLichHen.nutGon(ten,chinh);nut.addActionListener(e->lam.run());return nut;
    }
}
