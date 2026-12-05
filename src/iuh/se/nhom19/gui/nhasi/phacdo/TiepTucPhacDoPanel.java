package iuh.se.nhom19.gui.nhasi.phacdo;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.*;
import com.formdev.flatlaf.ui.FlatLineBorder;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DonViDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

/** Chọn một buổi cho phiếu hiện tại. Mọi thay đổi dữ liệu đi qua thao tác xác nhận. */
public final class TiepTucPhacDoPanel extends JPanel {
    private static final Color XANH_NHAT=Color.decode("#EAF5F6"), VIEN=Color.decode("#DCE4EC");
    private static final Color NEN_DOT=Color.decode("#EDF2F5");
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter GIO=DateTimeFormatter.ofPattern("HH:mm");
    public record LuaChon(DotDieuTri dot,BuoiDieuTri buoi) {}
    private record TheBuoi(JPanel the,JRadioButton radio,JLabel trangThai) {}

    private final KhamBenhBUS.DuLieuTiepTuc duLieu;
    private final String lichCuaPhieu;
    private final JComboBox<KeHoachDieuTri> phacDo;
    private final JPanel danhSach=GiaoDienChung.doc(), taiChinh=new JPanel(new GridLayout(1,3,8,0));
    private final JLabel daChon=GiaoDienChung.chu(" ",13,true), bao=GiaoDienChung.chu(" ",13,false);
    private final JButton huy=PhongCachLichHen.nutGon("Hủy",false),
            tiep=PhongCachLichHen.nutGon("Tiếp tục điều trị",true);
    private final ButtonGroup nhomBuoi=new ButtonGroup();
    private final Map<String,TheBuoi> theChon=new LinkedHashMap<>();
    private LuaChon chon;

    public TiepTucPhacDoPanel(KhamBenhBUS.DuLieuTiepTuc duLieu,String lichCuaPhieu){
        this.duLieu=duLieu;
        this.lichCuaPhieu=lichCuaPhieu;
        setLayout(new BorderLayout(0,12));
        setBackground(Color.decode("#F5F7FA"));
        setBorder(BorderFactory.createEmptyBorder(14,18,14,18));
        phacDo=new JComboBox<>(duLieu.phacDo().toArray(KeHoachDieuTri[]::new));
        phacDo.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int i,boolean selected,boolean focus){
                return super.getListCellRendererComponent(list,value instanceof KeHoachDieuTri k?k.getTen():value,i,selected,focus);
            }
        });
        var dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,GiaoDienChung.chu("Tiếp tục phác đồ điều trị",23,true));
        GiaoDienChung.them(dau,PhongCachLichHen.oNhap("Phác đồ điều trị",phacDo));
        taiChinh.setOpaque(false);
        GiaoDienChung.them(dau,taiChinh);
        dau.add(phu("Chọn buổi điều trị để sử dụng phiếu khám hiện tại."));
        add(dau,BorderLayout.NORTH);

        var cuon=PhongCachLichHen.cuonDoc(danhSach);
        add(cuon,BorderLayout.CENTER);

        var chan=new JPanel(new BorderLayout(10,2));
        chan.setOpaque(false);
        chan.setBorder(BorderFactory.createMatteBorder(1,0,0,0,VIEN));
        chan.add(daChon,BorderLayout.CENTER);
        bao.setForeground(GiaoDienChung.DO);
        bao.setVisible(false);
        bao.addPropertyChangeListener("text",e->bao.setVisible(!bao.getText().isBlank()));
        chan.add(bao,BorderLayout.NORTH);
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,8));
        nut.setOpaque(false);nut.add(huy);nut.add(tiep);
        chan.add(nut,BorderLayout.EAST);
        add(chan,BorderLayout.SOUTH);
        phacDo.addActionListener(e->{dienPhacDo();cuon.getVerticalScrollBar().setValue(0);});
        dienPhacDo();
    }

    public JLabel thongBao(){return bao;}

    public boolean coDichVuCanLam(BuoiDieuTri b,String maDV,Set<Integer> rang){
        var ds=duLieu.donViTheoBuoi().get(b.maBuoi());
        if(ds==null)return b.dichVu().contains(maDV);
        return ds.stream().anyMatch(u->maDV.equals(u.maDV())&&!u.daHoanThanh()
                &&(u.rang()==0||rang.isEmpty()||rang.contains(u.rang())));
    }

    public void hanhDong(Runnable dong,Consumer<LuaChon> xacNhan){
        huy.addActionListener(e->dong.run());
        tiep.addActionListener(e->{if(chon!=null)xacNhan.accept(chon);});
    }

    private void dienPhacDo(){
        danhSach.removeAll();
        taiChinh.removeAll();
        theChon.values().forEach(the->nhomBuoi.remove(the.radio()));
        theChon.clear();
        chon=null;
        var k=(KeHoachDieuTri)phacDo.getSelectedItem();
        if(k==null){
            danhSach.add(phu("Chưa có buổi đủ điều kiện để tiếp tục."));
        }else{
            var so=duLieu.soDu().stream().filter(s->k.getMaKHDT().equals(s.maKHDT())).findFirst().orElse(null);
            taiChinh.add(oTien("Tổng chi phí",so==null?tien(k.getChiPhiDuKien()):tien(so.giaThoaThuan())));
            taiChinh.add(oTien("Đã thanh toán",so==null?"—":tien(so.daThu())));
            String du="—";
            if(so!=null)try{du=tien(so.conLai());}catch(IllegalArgumentException loi){du="Cần đối soát";}
            taiChinh.add(oTien("Còn phải trả",du));
            LuaChon dauTien=null;
            for(var d:k.getCacDot()){
                var coTheChon=KhamBenhBUS.buoiChoBatDau(k,d);
                boolean duocChon=coTheChon!=null&&lyDoLich(coTheChon)==null;
                if(duocChon&&dauTien==null)dauTien=new LuaChon(d,coTheChon);
                danhSach.add(theDot(k,d,coTheChon,coTheChon!=null));
                danhSach.add(Box.createVerticalStrut(10));
            }
            chon=dauTien;
        }
        capNhatChon();
        revalidate();repaint();
    }

    private JPanel theDot(KeHoachDieuTri k,DotDieuTri d,BuoiDieuTri coTheChon,boolean mo){
        var the=PhongCachLichHen.card(Color.WHITE,VIEN,1,10);
        var noi=GiaoDienChung.doc();
        noi.setVisible(mo);
        long xong=d.getCacBuoi().stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
        String ten="Đợt "+d.getThuTu()+" — "+d.getTen();
        var nut=PhongCachLichHen.nutGon(ten,false);
        if(ten.length()>56){
            nut.setText(BaoGiaPhacDoPanel.html(ten,395));
            var co=nut.getUI().getPreferredSize(nut);
            nut.setPreferredSize(new Dimension(co.width,Math.max(34,co.height)));
        }
        nut.setHorizontalAlignment(SwingConstants.LEFT);
        nut.setBackground(NEN_DOT);nut.setToolTipText(d.getTen());
        nut.setIcon(BaoGiaPhacDoPanel.chevron(mo));
        var dau=new JPanel(new BorderLayout(8,0));dau.setBackground(NEN_DOT);
        var tienDo=phu(xong+"/"+d.getCacBuoi().size()+" buổi hoàn thành");
        tienDo.setBorder(BorderFactory.createEmptyBorder(0,0,0,8));
        dau.add(nut,BorderLayout.CENTER);dau.add(tienDo,BorderLayout.EAST);
        nut.addActionListener(e->{
            noi.setVisible(!noi.isVisible());nut.setIcon(BaoGiaPhacDoPanel.chevron(noi.isVisible()));
            nut.getAccessibleContext().setAccessibleDescription(noi.isVisible()?"Đang mở":"Đang thu gọn");
            revalidate();repaint();
        });
        for(var b:d.getCacBuoi()){
            if(noi.getComponentCount()>0)noi.add(Box.createVerticalStrut(8));
            noi.add(theBuoi(k,d,b,coTheChon));
        }
        the.add(dau,BorderLayout.NORTH);the.add(noi,BorderLayout.CENTER);
        the.setAlignmentX(LEFT_ALIGNMENT);
        return the;
    }

    private JPanel theBuoi(KeHoachDieuTri k,DotDieuTri d,BuoiDieuTri b,BuoiDieuTri coTheChon){
        boolean xong=b.hoanThanhChuyenMon();
        String lyDo=lyDoChuaChon(k,d,b,coTheChon);
        var p=GiaoDienChung.doc();
        p.setOpaque(true);
        vienBuoi(p,xong?Color.decode("#F8FAFC"):Color.WHITE,VIEN,1);
        var dau=new JPanel(new BorderLayout(5,0));dau.setOpaque(false);
        String ten="Buổi "+b.thuTu()+" — "+b.ten();
        var tieuDe=GiaoDienChung.chu(ten.length()>56?BaoGiaPhacDoPanel.html(ten,405):
                BaoGiaPhacDoPanel.nhanDai(ten).getText(),14,true);
        var tt=GiaoDienChung.nhanTrangThai(b.tenTrangThaiKham());
        dau.add(tieuDe,BorderLayout.CENTER);dau.add(tt,BorderLayout.EAST);
        JRadioButton radio=null;
        if(xong){
            var nhan=GiaoDienChung.chu("✓",15,true);nhan.setForeground(GiaoDienChung.XANH);
            dau.add(nhan,BorderLayout.WEST);
        }else if(lyDo==null){
            radio=new JRadioButton();
            radio.setOpaque(false);
            radio.getAccessibleContext().setAccessibleName(ten);
            dau.add(radio,BorderLayout.WEST);nhomBuoi.add(radio);
            theChon.put(b.maBuoi(),new TheBuoi(p,radio,tt));
        }
        dongBuoi(p,dau);
        dongBuoi(p,phu(b.tenLoai()+" · "+b.thoiLuong()+" phút"));
        var ngayThucTe=duLieu.ngayKhamTheoPhieu().get(Objects.toString(b.maPhieuKham(),""));
        if(ngayThucTe!=null)dongBuoi(p,phu("Ngày khám · "+NGAY.format(ngayThucTe)));
        String trangThaiLich=b.tenTrangThaiLich();
        if(b.ngayHen()!=null&&!"DA_HUY".equals(b.trangThaiLich()))
            dongBuoi(p,phu("Lịch hẹn "+NGAY.format(b.ngayHen())+(b.gioHen()==null?"":" · "+GIO.format(b.gioHen()))+" · "+trangThaiLich));
        else if(b.tuNgay()!=null)dongBuoi(p,phu("Dự kiến "+NGAY.format(b.tuNgay())+" · "+trangThaiLich));
        else if(ngayThucTe==null||b.maLH()!=null)dongBuoi(p,phu(trangThaiLich));
        if(!xong&&lyDo!=null){
            p.setToolTipText(lyDo);dongBuoi(p,phu(lyDo));
        }
        dienDichVu(p,k,d,b);
        if(radio!=null){
            var luaChon=new LuaChon(d,b);
            radio.addActionListener(e->chon(luaChon));
            vungChon(p,new MouseAdapter(){
                @Override public void mouseClicked(MouseEvent e){if(isEnabled()&&SwingUtilities.isLeftMouseButton(e))chon(luaChon);}
                @Override public void mouseEntered(MouseEvent e){if(!luaChon.equals(chon)&&isEnabled())
                    vienBuoi(p,XANH_NHAT,VIEN,1);}
                @Override public void mouseExited(MouseEvent e){if(!luaChon.equals(chon))
                    vienBuoi(p,Color.WHITE,VIEN,1);}
            });
        }
        p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    private void dienDichVu(JPanel p,KeHoachDieuTri k,DotDieuTri d,BuoiDieuTri b){
        var theoDoi=GiaoDienChung.doc();
        var xuLy=GiaoDienChung.doc();
        var daThem=new HashSet<List<Object>>();
        var donVi=duLieu.donViTheoBuoi().getOrDefault(b.maBuoi(),List.of());
        for(var u:donVi){
            daThem.add(List.of(u.maDV(),u.rang()));
            if(u.daHoanThanh()&&!Objects.equals(u.maPhieuHoanThanh(),b.maPhieuKham())){
                theoDoi.add(dong(u.tenKemPhamVi(),tinhTrangTheoDoi(u)));
            }else{
                String gia=tien(u.soTien());
                if(u.daHoanThanh())gia+=" · "+("DA_THANH_TOAN".equals(u.trangThaiHoaDon())?"Đã thanh toán":"Hoàn thành");
                else if(u.daCoKetQua())gia+=" · Cần tiếp tục";
                xuLy.add(dong(u.tenKemPhamVi(),gia));
            }
        }
        if(b.theoDoi()!=null){
            if(b.theoDoi().noiDung()!=null&&!b.theoDoi().noiDung().isBlank())theoDoi.add(phu(b.theoDoi().noiDung()));
            for(var ref:b.theoDoi().thamChieu())if(daThem.add(List.of(ref.maDV(),ref.rang()))){
                var ketQua=duLieu.donViTheoPhacDo().getOrDefault(k.getMaKHDT(),List.of()).stream()
                        .filter(u->ref.maDV().equals(u.maDV())&&ref.rang()==u.rang()&&u.daHoanThanh()).findFirst().orElse(null);
                theoDoi.add(dong(ref.hienThi(),ketQua==null?"Theo dõi":tinhTrangTheoDoi(ketQua)));
            }
        }
        if(donVi.isEmpty()&&duLieu.donViTheoPhacDo().getOrDefault(k.getMaKHDT(),List.of()).isEmpty()){
            for(var r:d.getBaoGia())if(b.dichVu().contains(r.maDV()))
                xuLy.add(dong(r.ten()+" · "+Objects.toString(r.hienThiPhamVi(),r.donVi()),
                        "Theo báo giá đợt"));
        }
        if(theoDoi.getComponentCount()>0){
            dongBuoi(p,GiaoDienChung.chu("Nội dung theo dõi",13,true));
            dongBuoi(p,theoDoi);
        }
        if(xuLy.getComponentCount()>0){
            dongBuoi(p,GiaoDienChung.chu(b.hoanThanhChuyenMon()?"Dịch vụ của buổi":"Dịch vụ cần thực hiện",13,true));
            dongBuoi(p,xuLy);
        }else dongBuoi(p,phu("Không có dịch vụ tính phí mới."));
    }

    static String tinhTrangTheoDoi(DonViDieuTri u){
        return "DA_THANH_TOAN".equals(u.trangThaiHoaDon())?"Đã thanh toán · Không thu lại":"Đã hoàn thành · Không thu lại";
    }

    private String lyDoLich(BuoiDieuTri b){
        return KhamBenhBUS.lyDoLichTiepTuc(b,lichCuaPhieu,duLieu.lucKiemTra());
    }

    private String lyDoChuaChon(KeHoachDieuTri k,DotDieuTri d,BuoiDieuTri b,BuoiDieuTri coTheChon){
        if(b.hoanThanhChuyenMon())return "Buổi đã hoàn thành.";
        if(b.maPhieuKham()!=null||"DA_DEN".equals(b.trangThaiLich()))return "Buổi đã được tiếp nhận hoặc đã có phiếu khám.";
        if(coTheChon!=null&&coTheChon.maBuoi().equals(b.maBuoi()))return lyDoLich(b);
        if(d.isChoXacNhanPhatSinh())return "Đợt đang chờ xác nhận chi phí.";
        if(!KhamBenhBUS.denThuTu(k,d))return "Hoàn tất các đợt trước để tiếp tục.";
        return "Chưa đến thứ tự thực hiện buổi này.";
    }

    private void chon(LuaChon moi){
        chon=moi;
        bao.setText(" ");
        capNhatChon();
    }

    private void capNhatChon(){
        theChon.forEach((id,t)->{
            boolean dangChon=chon!=null&&id.equals(chon.buoi().maBuoi());
            t.radio().setSelected(dangChon);
            t.trangThai().setText(dangChon?"Đang chọn":"Chưa thực hiện");
            t.trangThai().setForeground(dangChon?GiaoDienChung.CHU_DAO:GiaoDienChung.PHU);
            vienBuoi(t.the(),dangChon?XANH_NHAT:Color.WHITE,dangChon?GiaoDienChung.CHU_DAO:VIEN,dangChon?2:1);
        });
        tiep.setEnabled(chon!=null);
        daChon.setText(chon==null?"Chưa chọn buổi":"Đang chọn: Đợt "+chon.dot().getThuTu()+" · Buổi "+chon.buoi().thuTu());
    }

    private static void vungChon(Component c,MouseAdapter suKien){
        if(c instanceof AbstractButton)return;
        c.addMouseListener(suKien);c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if(c instanceof Container p)for(var con:p.getComponents())vungChon(con,suKien);
    }

    private static void vienBuoi(JPanel p,Color nen,Color vien,int day){
        p.setBackground(nen);
        p.setBorder(new FlatLineBorder(new Insets(9,11,9,11),vien,day,8));
    }

    private static JPanel oTien(String ten,String so){
        var o=PhongCachLichHen.card(Color.WHITE,VIEN,1,9);
        o.add(phu(ten),BorderLayout.NORTH);o.add(GiaoDienChung.chu(so,16,true));
        return o;
    }

    private static JPanel dong(String trai,String phai){
        var p=new JPanel(new BorderLayout(8,0));p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        var gia=GiaoDienChung.chu(phai,13,false);gia.setForeground(GiaoDienChung.PHU);
        var co=gia.getPreferredSize();gia.setPreferredSize(new Dimension(co.width+6,co.height));
        gia.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(BaoGiaPhacDoPanel.nhanDai(trai));p.add(gia,BorderLayout.EAST);
        return p;
    }

    private static void dongBuoi(JPanel p,JComponent o){
        if(p.getComponentCount()>0)p.add(Box.createVerticalStrut(4));
        o.setAlignmentX(LEFT_ALIGNMENT);p.add(o);
    }

    private static JLabel phu(String s){
        var l=BaoGiaPhacDoPanel.nhanDai(s);l.setForeground(GiaoDienChung.PHU);return l;
    }

    private static String tien(java.math.BigDecimal x){return x==null?"—":ThoiGian.tien(x);}
}
