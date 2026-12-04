package iuh.se.nhom19.gui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.ThuNganBUS;
import iuh.se.nhom19.bus.DeXuatTaiKhamBUS.LichTiepTheo;
import iuh.se.nhom19.bus.ThuNganBUS.KhoanTheoPhieu;
import iuh.se.nhom19.bus.ThuNganBUS.ChiTietThu;
import iuh.se.nhom19.entity.enums.PhuongThucThanhToan;
import iuh.se.nhom19.utils.*;

public final class ThuNganGUI extends JPanel {
    @FunctionalInterface
    interface NguonAnhQR {
        BufferedImage tai(String maHD, BigDecimal soTien) throws Exception;
    }

    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final PhienDangNhap phien;
    private final ThuNganBUS bus;
    private final NguonAnhQR nguonAnhQR;
    private final JPanel noiDung=new JPanel(new BorderLayout());
    private final JPanel danhSach=new JPanel(new BorderLayout(0,10));
    private final JLabel tieuDe=GiaoDienChung.chu("Thu ngân",25,true), bao=GiaoDienChung.chu(" ",13,false);
    private final JLabel tongQuan=GiaoDienChung.chu(" ",22,true);
    private final JLabel luotChoThu=GiaoDienChung.chu(" ",22,true);
    private final JLabel soLuot=GiaoDienChung.chu(" ",12,false);
    private final BoChonNgay ngay=new BoChonNgay();
    private final JTextField sdt=new JTextField();
    private final JComboBox<String> trangThai=new JComboBox<>(new String[]{"Chờ thu","Chưa lập hóa đơn",
            "Chưa thanh toán","Đã thanh toán","Tất cả"});
    private final JComboBox<String> loai=new JComboBox<>(new String[]{"Tất cả","Khám lẻ","Có khoản thu theo phác đồ"});
    private final DefaultTableModel model=model("Bệnh nhân / SĐT","Phiếu khám","Ngày khám","Loại khoản thu","Số tiền","Trạng thái");
    private final JTable bang=new JTable(model);
    private final JButton xem=PhongCachLichHen.nut("Xem chi tiết",true);
    private final CardLayout bangLayout=new CardLayout();
    private final JPanel vungBang=new JPanel(bangLayout);
    private List<KhoanTheoPhieu> ds=List.of(), hienThi=List.of();
    private boolean datLoc;
    private JDialog cuaSoGia;

    public ThuNganGUI(PhienDangNhap phien) {
        this(phien,new ThuNganBUS(phien));
    }

    ThuNganGUI(PhienDangNhap phien,ThuNganBUS bus) {
        this(phien,bus,CauHinhQR::taiAnh);
    }

    ThuNganGUI(PhienDangNhap phien,ThuNganBUS bus,NguonAnhQR nguonAnhQR) {
        this.phien=phien;this.bus=bus;
        this.nguonAnhQR=nguonAnhQR;
        setLayout(new BorderLayout(0,10));
        setBackground(GiaoDienChung.NEN);
        setBorder(BorderFactory.createEmptyBorder(18,24,14,24));
        JPanel dau=new JPanel(new BorderLayout());
        dau.setOpaque(false);
        dau.add(tieuDe,BorderLayout.WEST);
        JButton gia=PhongCachLichHen.nut("Tra cứu phác đồ",false);
        JButton tai=PhongCachLichHen.nut("Làm mới",false);
        JPanel thaoTac=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        thaoTac.setOpaque(false);thaoTac.add(tai);thaoTac.add(gia);
        dau.add(thaoTac,BorderLayout.EAST);
        add(dau,BorderLayout.NORTH);add(noiDung,BorderLayout.CENTER);add(bao,BorderLayout.SOUTH);
        gia.addActionListener(e->moGia(null,null));
        tai.addActionListener(e->taiDanhSach());
        taoDanhSach();
        SwingUtilities.invokeLater(this::taiDanhSach);
    }

    private void taoDanhSach() {
        danhSach.setOpaque(false);
        var dau=GiaoDienChung.doc();
        var thongKe=PhongCachLichHen.card();
        thongKe.setBorder(BorderFactory.createEmptyBorder(10,14,10,14));
        var chiSo=new JPanel(new GridLayout(1,2,18,0));
        chiSo.setOpaque(false);
        for(var nhan:List.of(tongQuan,luotChoThu)){
            var muc=GiaoDienChung.doc();
            muc.add(GiaoDienChung.chu(nhan==tongQuan?"Tổng các khoản chờ thu":"Lượt khám chờ thu",12,false));
            muc.add(nhan);chiSo.add(muc);
        }
        thongKe.add(chiSo);
        GiaoDienChung.them(dau,thongKe);
        ngay.setNgay(null);
        var oNgay=PhongCachLichHen.oNhap("Ngày khám",ngay);
        ngay.putClientProperty("JTextField.placeholderText","Tất cả ngày");
        oNgay.remove(ngay);
        var nhomNgay=new JPanel(new BorderLayout(4,0));
        nhomNgay.setOpaque(false);
        nhomNgay.add(ngay);
        var xoaNgay=PhongCachLichHen.nut("",false);
        xoaNgay.setIcon(new com.formdev.flatlaf.icons.FlatClearIcon());
        xoaNgay.setMargin(new Insets(0,4,0,4));
        xoaNgay.setPreferredSize(new Dimension(30,40));
        xoaNgay.setToolTipText("Xóa ngày khám");
        xoaNgay.getAccessibleContext().setAccessibleName("Xóa ngày khám");
        xoaNgay.addActionListener(e->{ngay.setNgay(null);veBang();});
        nhomNgay.add(xoaNgay,BorderLayout.EAST);
        oNgay.add(nhomNgay);
        JButton xoa=PhongCachLichHen.nut("Xóa lọc",false);
        JPanel boLoc=new JPanel(new GridBagLayout());boLoc.setOpaque(false);
        for(JComponent o:List.of(PhongCachLichHen.oNhap("SĐT bệnh nhân",sdt),oNgay,
                PhongCachLichHen.oNhap("Trạng thái",trangThai),PhongCachLichHen.oNhap("Loại khoản thu",loai),xoa))
            GiaoDienChung.themBoLoc(boLoc,o);
        GiaoDienChung.them(dau,boLoc);
        danhSach.add(dau,BorderLayout.NORTH);
        PhongCachLichHen.bang(bang,false);
        bang.setRowHeight(48);bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] widths={205,153,95,227,112,145};
        for(int i=0;i<widths.length;i++)bang.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        bang.setDefaultRenderer(Object.class,new javax.swing.table.DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean chon,boolean focus,int r,int c){
                super.getTableCellRendererComponent(t,v,chon,focus,r,c);
                setBorder(BorderFactory.createEmptyBorder(3,10,3,10));
                setToolTipText(v==null?null:v.toString());
                setHorizontalAlignment(c==4?RIGHT:LEFT);
                setFont(t.getFont().deriveFont(c==4||c==5?Font.BOLD:Font.PLAIN));
                if(c==5)setForeground(GiaoDienChung.mauTrangThai(v));
                return this;
            }
        });
        vungBang.add(PhongCachLichHen.cuonBang(bang),"BANG");
        JLabel rong=GiaoDienChung.chu("Không có khoản thu phù hợp. Đổi bộ lọc hoặc kiểm tra lượt đã khám.",15,true);
        rong.setHorizontalAlignment(SwingConstants.CENTER);
        vungBang.add(rong,"RONG");
        JPanel the=PhongCachLichHen.card();the.add(vungBang);
        danhSach.add(the,BorderLayout.CENTER);
        JPanel chan=new JPanel(new BorderLayout());chan.setOpaque(false);chan.add(xem,BorderLayout.EAST);
        soLuot.setForeground(GiaoDienChung.PHU);chan.add(soLuot,BorderLayout.WEST);
        danhSach.add(chan,BorderLayout.SOUTH);
        xem.setEnabled(false);
        xem.addActionListener(e->{
            int i=bang.getSelectedRow();
            if(i>=0) moChiTiet(hienThi.get(bang.convertRowIndexToModel(i)).phieu().getMaPhieuKham());
        });
        bang.getSelectionModel().addListSelectionListener(e->xem.setEnabled(bang.getSelectedRow()>=0));
        bang.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int hang=bang.rowAtPoint(e.getPoint());
                if(e.getClickCount()==2&&hang>=0){
                    bang.setRowSelectionInterval(hang,hang);
                    xem.doClick();
                }
            }
        });
        ngay.addActionListener(e->veBang());
        trangThai.addActionListener(e->veBang());loai.addActionListener(e->veBang());
        sdt.addActionListener(e->veBang());
        TimSDTGUI.khiNhap(sdt,this::veBang);
        if(phien!=null)TimSDTGUI.goiYHoSo(sdt,new iuh.se.nhom19.bus.HoSoBenhNhanBUS(phien)::layDanhSach,
                ()->danhSach.isShowing(),this::veBang,loi->{});
        xoa.addActionListener(e->{
            datLoc=true;sdt.setText("");ngay.setNgay(null);trangThai.setSelectedIndex(0);loai.setSelectedIndex(0);
            datLoc=false;veBang();
        });
        hien(danhSach,"Thu ngân");
    }

    private void taiDanhSach() {
        TacVuGUI.chay(this,bao,bus::danhSachThu,rows->{
            ds=rows;
            capNhatTongQuan();
            veBang();hien(danhSach,"Thu ngân");
        });
    }

    private void capNhatTongQuan(){
        var cho=ds.stream().filter(KhoanTheoPhieu::choThu).toList();
        tongQuan.setText(ThoiGian.tien(cho.stream().map(KhoanTheoPhieu::tong).reduce(BigDecimal.ZERO,BigDecimal::add)));
        luotChoThu.setText(String.format(java.util.Locale.ROOT,"%02d",cho.size()));
    }

    private void veBang() {
        if(datLoc)return;
        String so=sdt.getText().trim();
        int tt=trangThai.getSelectedIndex(), lk=loai.getSelectedIndex();
        var ngayChon=ngay.getNgay();
        hienThi=ds.stream()
                .filter(x->switch(tt){
                    case 0 -> x.choThu();
                    case 1 -> x.hoaDon()==null&&x.choThu();
                    case 2 -> x.hoaDon()!=null&&x.choThu();
                    case 3 -> x.daThu();
                    default -> true;
                })
                .filter(x->lk==0||lk==1&&x.coKhoanRieng()&&!x.coKhoanPhacDo()||lk==2&&x.coKhoanPhacDo())
                .filter(x->ngayChon==null||ngayChon.equals(x.phieu().getNgayKham()))
                .filter(x->TimSDTGUI.khop(x.phieu().getBenhNhan().getSoDienThoai(),so)).toList();
        bang.clearSelection();
        model.setRowCount(0);
        for(var x:hienThi){
            var benhNhan=x.phieu().getBenhNhan();
            String nguon=x.coKhoanPhacDo()?Objects.toString(x.tenGoi(),""):"";
            if(x.coKhoanPhacDo()&&x.tenDot()!=null)nguon+=(nguon.isEmpty()?"":" · ")+x.tenDot();
            String ttHang=x.hoaDon()!=null&&!x.daThu()?"Chưa thanh toán":x.trangThai();
            model.addRow(new Object[]{haiDong(benhNhan.getHoTen(),benhNhan.getSoDienThoai()),x.phieu().getMaPhieuKham(),
                    x.phieu().getNgayKham().format(NGAY),haiDong(x.loai(),nguon),
                    x.choGia()?"Chưa xác định":ThoiGian.tien(x.tong()),ttHang});
        }
        soLuot.setText(hienThi.size()+" lượt khám");
        bangLayout.show(vungBang,model.getRowCount()==0?"RONG":"BANG");
        xem.setEnabled(false);
        bao.setText(" ");
    }

    private static String haiDong(String chinh,String phu){
        return "<html><b>"+maHoa(chinh)+"</b>"+(phu==null||phu.isBlank()?"":"<br><span style='color:#64748B'>"+maHoa(phu)+"</span>")+"</html>";
    }

    private static String maHoa(String s){
        return Objects.toString(s,"").replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }

    void moChiTiet(String maPhieu) {
        TacVuGUI.chay(this,bao,()->bus.chiTietThu(maPhieu),this::dienChiTiet);
    }

    private void dienChiTiet(ChiTietThu c) { dienChiTiet(c,false); }

    private void dienChiTiet(ChiTietThu c,boolean vuaThanhToan) {
        var q=c.khoan();
        var p=q.phieu();
        JPanel content=new JPanel(new BorderLayout(0,12));
        JPanel quayLai = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        quayLai.setOpaque(false);
        quayLai.add(nut("Danh sách khoản thu",false,this::taiDanhSach));
        var dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,quayLai);
        if(vuaThanhToan)c.lichTiepTheo().stream().filter(x->"CHO_DAT_LICH".equals(x.deXuat().trangThai()))
                .findFirst().ifPresent(muc->{
                    var nhac=PhongCachLichHen.card();
                    var thongTin=GiaoDienChung.doc();
                    them(thongTin,"Bệnh nhân có lịch khám tiếp theo cần đặt.");
                    them(thongTin,muc.deXuat().lyDo()+" · "+ngayDuKien(muc));
                    nhac.add(thongTin);
                    nhac.add(PhongCachLichHen.hang(nut("Đặt lịch sau",false,()->{
                        nhac.setVisible(false);dau.revalidate();dau.repaint();
                    }),nut("Đặt lịch ngay",true,()->moLich(c,muc,false))),BorderLayout.EAST);
                    GiaoDienChung.them(dau,nhac);
                });
        content.add(dau,BorderLayout.NORTH);

        JPanel trai=GiaoDienChung.doc(), phai=GiaoDienChung.doc();
        GiaoDienChung.them(trai,taoThongTinLuot(q));
        if(!c.lichTiepTheo().isEmpty())GiaoDienChung.them(trai,taoLichTiepTheo(c));
        if(c.goi()!=null) GiaoDienChung.them(trai,taoTienDo(c.goi()));

        JPanel tien = taoChiTietHoaDon(q);
        if(q.choGia()) {
            them(tien,"Khoản theo đợt chưa đủ dữ liệu chi phí đã xác nhận.");
        } else if(q.hoaDon()==null) {
            JButton lap=nut("Lập hóa đơn",true,()->{
                if(!xacNhan("Lập một hóa đơn cho toàn bộ khoản đến hạn của lượt này?"))return;
                TacVuGUI.chay(this,bao,()->{bus.lapHoaDon(p.getMaPhieuKham());return bus.chiTietThu(p.getMaPhieuKham());},x->{
                    dienChiTiet(x);thongBao("Đã lập hóa đơn chờ thanh toán.",false);
                });
            });
            lap.setEnabled(q.tong().signum()>0);
            lap.setAlignmentX(Component.LEFT_ALIGNMENT);
            tien.add(lap);
        } else {
            tien.add(nut("Xuất hóa đơn PDF",false,()->xuatPDF(q.hoaDon().getMaHD())));
        }
        GiaoDienChung.them(phai,card("Các khoản của lượt này",tien));

        if(q.hoaDon()!=null && !q.daThu()) {
            GiaoDienChung.them(phai,taoThanhToan(q));
        } else if(c.thanhToan()!=null) {
            JPanel tt=GiaoDienChung.doc();
            them(tt,"Thanh toán ngày "+c.thanhToan().getNgayThanhToan().toLocalDate().format(NGAY));
            them(tt,"Phương thức: "+c.thanhToan().getPhuongThucThanhToan());
            GiaoDienChung.them(phai,card("Biên nhận",tt));
        }
        JPanel grid=new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints cot = new GridBagConstraints();
        cot.gridy=0;cot.gridheight=GridBagConstraints.REMAINDER;
        cot.weighty=1;cot.fill=GridBagConstraints.HORIZONTAL;cot.anchor=GridBagConstraints.NORTH;
        cot.gridx=0;cot.weightx=0.43;cot.insets=new Insets(0,0,0,12);
        grid.add(trai,cot);
        cot.gridx=1;cot.weightx=0.57;cot.insets=new Insets(0,0,0,0);
        grid.add(phai,cot);
        JScrollPane scroll=new JScrollPane(grid);scroll.setBorder(null);
        scroll.getViewport().setBackground(GiaoDienChung.NEN);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        content.add(scroll,BorderLayout.CENTER);
        hien(content,"Chi tiết khoản thu");
    }

    private JPanel taoLichTiepTheo(ChiTietThu chiTiet) {
        var than=GiaoDienChung.doc();
        var hien=new JPanel(new BorderLayout());hien.setOpaque(false);
        GiaoDienChung.them(than,hien);
        hien.add(noiDungLichTiepTheo(chiTiet,chiTiet.lichTiepTheo().getFirst()));
        if(chiTiet.lichTiepTheo().size()>1){
            var yeuCau=new JComboBox<>(chiTiet.lichTiepTheo().stream()
                    .map(x->x.deXuat().lyDo()+" · "+ngayDuKien(x)).toArray(String[]::new));
            yeuCau.addActionListener(e->{
                hien.removeAll();hien.add(noiDungLichTiepTheo(chiTiet,chiTiet.lichTiepTheo().get(yeuCau.getSelectedIndex())));
                hien.revalidate();hien.repaint();
            });
            than.add(PhongCachLichHen.oNhap("Yêu cầu khác ("+(chiTiet.lichTiepTheo().size()-1)+")",yeuCau));
        }
        return card("Lịch khám tiếp theo",than);
    }

    private JPanel noiDungLichTiepTheo(ChiTietThu chiTiet,LichTiepTheo muc) {
        var than=GiaoDienChung.doc();
        var dx=muc.deXuat();var lich=muc.lich();
        String trangThai=dx.maDX()==null?(dx.tuNgay()==null?"Chưa có ngày dự kiến":"Chờ nha sĩ gửi yêu cầu"):dx.tenTrangThai();
        var tt=GiaoDienChung.nhanTrangThai(trangThai);
        tt.setOpaque(true);
        tt.setBackground(Color.decode("DA_DAT_LICH".equals(dx.trangThai())?"#E8F5EE":"#FFF2D8"));
        tt.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        GiaoDienChung.them(than,tt);
        GiaoDienChung.them(than,GiaoDienChung.chu(html(dx.lyDo()),14,true));
        if(dx.tenPhacDo()!=null)them(than,dx.tenPhacDo()+" · "+dx.tenDot()+" · "+Objects.toString(dx.tenBuoi(),""));
        var tomTat=new JPanel(new GridBagLayout());tomTat.setOpaque(false);
        themThongTin(tomTat,"Nha sĩ",dx.tenNhaSi());
        if(lich!=null){
            themThongTin(tomTat,"Lịch đã đặt",lich.ngay().format(NGAY)+" · "+lich.batDau()+"–"+lich.ketThuc());
            themThongTin(tomTat,"Phòng khám",lich.phong());
        }else{
            if(dx.tuNgay()!=null)themThongTin(tomTat,"Ngày dự kiến",ngayDuKien(muc));
            themThongTin(tomTat,"Thời lượng",dx.thoiLuongDuKien()+" phút");
        }
        GiaoDienChung.them(than,tomTat);
        boolean choDat="CHO_DAT_LICH".equals(dx.trangThai());
        if(choDat||lich!=null){
            String ten=choDat?(dx.yeuCauDoiLich()?"Đổi lịch tái khám":dx.datLai()?"Đặt lại lịch tái khám":
                    dx.maBuoi()!=null?"Đặt lịch buổi tiếp theo":"Đặt lịch tái khám"):"Xem lịch hẹn";
            var dat=nut(ten,choDat,()->moLich(chiTiet,muc,!choDat));
            dat.setMaximumSize(new Dimension(Integer.MAX_VALUE,dat.getPreferredSize().height));
            GiaoDienChung.them(than,dat);
            if(choDat&&lich!=null)GiaoDienChung.them(than,nut("Xem lịch hẹn",false,()->moLich(chiTiet,muc,true)));
        }
        return than;
    }

    private static String ngayDuKien(LichTiepTheo muc){
        var dx=muc.deXuat();
        if(dx.tuNgay()==null)return "Chưa có ngày dự kiến";
        return dx.tuNgay().format(NGAY)+(dx.denNgay()==null||dx.denNgay().equals(dx.tuNgay())?"":" – "+dx.denNgay().format(NGAY));
    }

    private void moLich(ChiTietThu chiTiet,LichTiepTheo muc,boolean xem){
        if(SwingUtilities.getAncestorOfClass(KhungChinhGUI.class,this) instanceof KhungChinhGUI khung)
            khung.moLichTuThuNgan(phien,muc,xem,()->khung.veChiTietThu(this,chiTiet.khoan().phieu().getMaPhieuKham()));
    }

    private static JPanel taoThongTinLuot(KhoanTheoPhieu q) {
        var p = q.phieu();
        var b = p.getBenhNhan();
        var h = q.hoaDon();
        JPanel dau = new JPanel(new BorderLayout(8,0));
        dau.setOpaque(false);
        dau.add(GiaoDienChung.chu("Thông tin lượt khám",17,true),BorderLayout.CENTER);
        JLabel trangThai = GiaoDienChung.chu(q.trangThai(),12,true);
        trangThai.setOpaque(true);
        trangThai.setBackground(Color.decode(q.daThu()?"#E8F5EE":"#FFF2D8"));
        trangThai.setForeground(GiaoDienChung.mauTrangThai(q.trangThai()));
        trangThai.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        dau.add(trangThai,BorderLayout.EAST);
        JPanel than = GiaoDienChung.doc();
        GiaoDienChung.them(than,GiaoDienChung.chu(b.getHoTen(),17,true));
        var hanhChinh=new JPanel(new GridBagLayout());hanhChinh.setOpaque(false);
        themThongTin(hanhChinh,"Mã bệnh nhân",b.getMaBN());
        themThongTin(hanhChinh,"SĐT",b.getSoDienThoai());
        themThongTin(hanhChinh,"Phiếu khám",p.getMaPhieuKham());
        var luot=new JPanel(new GridBagLayout());luot.setOpaque(false);
        themThongTin(luot,"Ngày khám",p.getNgayKham().format(NGAY));
        themThongTin(luot,"Nha sĩ",p.getNhaSi().getHoTen());
        if(h!=null)themThongTin(luot,"Mã hóa đơn",h.getMaHD());
        GiaoDienChung.them(than,PhongCachLichHen.hang(hanhChinh,luot));
        var boSung=new JPanel(new GridBagLayout());boSung.setOpaque(false);
        if(p.getChanDoan()!=null&&!p.getChanDoan().isBlank())themThongTin(boSung,"Chẩn đoán",p.getChanDoan());
        if (h!=null && h.getNhanVienLap()!=null) {
            var leTan = h.getNhanVienLap();
            themThongTin(boSung,"Lễ tân",leTan.getHoTen()+" ("+leTan.getMaNV()+")");
        }
        if(boSung.getComponentCount()>0)GiaoDienChung.them(than,boSung);
        return card(dau,than);
    }

    private static void themThongTin(JPanel cap,String ten,String giaTri) {
        var c = new GridBagConstraints();
        c.gridx=0;c.gridy=cap.getComponentCount()/2;
        c.anchor=GridBagConstraints.NORTHWEST;
        c.insets=new Insets(2,0,2,8);
        JLabel nhan = GiaoDienChung.chu(ten,13,false);
        nhan.setForeground(GiaoDienChung.PHU);
        cap.add(nhan,c);
        c.gridx=1;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.insets=new Insets(2,0,2,0);
        cap.add(GiaoDienChung.chu(html(giaTri==null || giaTri.isBlank()?"—":giaTri),13,false),c);
    }

    private static JPanel taoChiTietHoaDon(KhoanTheoPhieu q) {
        JPanel tien = GiaoDienChung.doc();
        var cot = model("Khoản thu / Dịch vụ","Nguồn","Răng / Phạm vi","SL","Đơn giá","Thành tiền");
        for (var d : q.dongTien()) {
            cot.addRow(new Object[]{"<html><b>"+thoatHtml(d.ten())+"</b></html>", html(d.nguon()),
                    d.viTri()==null||d.viTri().isBlank()?"—":html(d.viTri()),d.soLuong(),tien(d.donGia()),tien(d.thanhTien())});
        }
        if(q.dongTien().isEmpty())them(tien,"Chưa có dòng đủ điều kiện lập hóa đơn.");
        else GiaoDienChung.them(tien,bangGon(cot,44,new int[]{155,105,111,45,91,98},3,4));

        JPanel tong = new JPanel(new BorderLayout(12,0));
        tong.setBackground(Color.decode("#EAF4F5"));
        tong.setBorder(BorderFactory.createEmptyBorder(12,14,12,14));
        tong.add(GiaoDienChung.chu(q.daThu()?"Đã thu lần này":"Cần thu lần này",14,true),BorderLayout.CENTER);
        tong.add(GiaoDienChung.chu(q.choGia()?"Chờ chốt giá":tien(q.tong()),21,true),BorderLayout.EAST);
        GiaoDienChung.them(tien,tong);
        return tien;
    }

    static JPanel taoTienDo(iuh.se.nhom19.bus.TaiChinhKeHoachBUS.ChiTietGoi g) {
        JPanel noi=GiaoDienChung.doc();
        var so=g.tong();
        GiaoDienChung.them(noi,GiaoDienChung.chu(so.ten(),16,true));
        if(g.dieuTri()!=null){
            var trangThai=PhongCachLichHen.hang(GiaoDienChung.chu(html("Điều trị · "+g.dieuTri()),13,false),
                    GiaoDienChung.chu(html("Thanh toán · "+g.trangThaiThanhToan()),13,false));
            GiaoDienChung.them(noi,trangThai);
        }else them(noi,"Thanh toán · "+g.trangThaiThanhToan());
        var chiSo=new JPanel(new GridLayout(2,2,6,6));chiSo.setOpaque(false);
        chiSo.add(chiSo("Tổng giá trị phác đồ",so.giaThoaThuan()));
        chiSo.add(chiSo("Đã thanh toán",so.daThu()));
        chiSo.add(chiSo("Còn lại theo phác đồ",so.conLai()));
        chiSo.add(chiSo("Đủ điều kiện thu",g.denHan()));
        GiaoDienChung.them(noi,chiSo);
        if(so.giaThoaThuan()!=null){
            var bar=new JProgressBar(0,100);bar.setForeground(GiaoDienChung.CHU_DAO);bar.setValue(so.phanTramDaThu());
            bar.setStringPainted(true);bar.setString(so.phanTramDaThu()+"% đã thanh toán");
            GiaoDienChung.them(noi,bar);
        }
        if(!g.cacDot().isEmpty()){
            var m=model(g.thuTheoDichVu()?"Dịch vụ":"Đợt","Điều trị","Khoản thu","Trạng thái");
            for(var d:g.cacDot())m.addRow(new Object[]{html(d.ten()),html(d.tienDo()),tien(d.soTien()),
                    "<html><b>"+thoatHtml(d.trangThai())+"</b>"+(d.lyDo()==null?"":"<br>"+thoatHtml(d.lyDo()))+"</html>"});
            GiaoDienChung.them(noi,bangGon(m,50,new int[]{86,92,82,148},-1,2));
        }
        return card("Tiến độ thanh toán phác đồ",noi);
    }

    private static JPanel chiSo(String ten,BigDecimal gia){
        var box=GiaoDienChung.doc();box.setOpaque(true);box.setBackground(GiaoDienChung.NEN);
        box.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        var nhan=GiaoDienChung.chu(ten,12,false);nhan.setForeground(GiaoDienChung.PHU);
        box.add(nhan);box.add(GiaoDienChung.chu(tien(gia),15,true));return box;
    }

    private static JPanel bangGon(DefaultTableModel m,int cao,int[] doRong,int cotSoLuong,int cotTien){
        JTable bang=new JTable(m){
            @Override public String getToolTipText(java.awt.event.MouseEvent e){
                int r=rowAtPoint(e.getPoint()),c=columnAtPoint(e.getPoint());
                return r<0||c<0?null:Objects.toString(getValueAt(r,c),null);
            }
        };
        PhongCachLichHen.bang(bang,false);
        bang.setRowHeight(cao);bang.setRowSelectionAllowed(false);bang.getTableHeader().setReorderingAllowed(false);
        bang.getTableHeader().setPreferredSize(new Dimension(0,32));
        var renderNhan=bang.getTableHeader().getDefaultRenderer();
        for(int i=0;i<doRong.length;i++){
            var column=bang.getColumnModel().getColumn(i);column.setPreferredWidth(doRong[i]);
            boolean tien=i>=cotTien&&(cotSoLuong>=0||i==cotTien);
            int canLe=i==cotSoLuong?SwingConstants.CENTER:tien?SwingConstants.RIGHT:SwingConstants.LEFT;
            column.setHeaderRenderer((table,value,selected,focus,row,col)->{
                var lbl=(JLabel)renderNhan.getTableCellRendererComponent(table,value,selected,focus,row,col);
                lbl.setHorizontalAlignment(canLe);lbl.setBorder(BorderFactory.createEmptyBorder(0,6,0,6));return lbl;
            });
            var renderer=new DefaultTableCellRenderer();renderer.setHorizontalAlignment(canLe);column.setCellRenderer(renderer);
        }
        if(cotSoLuong>=0){
            bang.getColumnModel().getColumn(cotSoLuong).setMinWidth(38);
            bang.getColumnModel().getColumn(cotSoLuong).setMaxWidth(46);
        }
        var p=new JPanel(new BorderLayout());p.setOpaque(false);
        p.add(bang.getTableHeader(),BorderLayout.NORTH);p.add(bang,BorderLayout.CENTER);return p;
    }

    private JPanel taoThanhToan(KhoanTheoPhieu q) {
        JPanel noi=GiaoDienChung.doc();
        String ma=q.hoaDon().getMaHD();
        var pt=new JComboBox<>(PhuongThucThanhToan.values());
        var nhan=new JTextField();
        DinhDangTienNhap.gan(nhan);
        var mat=PhongCachLichHen.oNhap("Tiền khách đưa",nhan);
        var thua=GiaoDienChung.chu(" ",13,true);
        var daDoiChieu=new JCheckBox("Đã đối chiếu và nhận đúng số tiền chuyển khoản");
        var qr = new JLabel();
        qr.getAccessibleContext().setAccessibleName("Mã QR chuyển khoản");
        var trangThaiQR = GiaoDienChung.chu(" ",12,false);
        var thuLai = PhongCachLichHen.nut("Tải lại mã QR",false);
        thuLai.setVisible(false);
        JPanel ck = new JPanel(new BorderLayout(14,0));
        ck.setOpaque(false);
        JPanel thongTinCK = GiaoDienChung.doc();
        GiaoDienChung.them(thongTinCK,GiaoDienChung.chu("Số tiền "+tien(q.tong()),14,true));
        GiaoDienChung.them(thongTinCK,GiaoDienChung.chu("Nội dung chuyển khoản "+ma,13,false));
        GiaoDienChung.them(thongTinCK,trangThaiQR);
        GiaoDienChung.them(thongTinCK,thuLai);
        ck.add(thongTinCK,BorderLayout.CENTER);
        ck.add(qr,BorderLayout.EAST);
        for(JComponent item:List.of(PhongCachLichHen.oNhap("Phương thức thanh toán",pt),mat,thua,ck,daDoiChieu))
            GiaoDienChung.them(noi,item);
        Runnable taiQR = () -> {
            if (qr.getIcon()!=null || !thuLai.isEnabled()) return;
            thuLai.setEnabled(false);
            thuLai.setVisible(false);
            trangThaiQR.setForeground(GiaoDienChung.PHU);
            trangThaiQR.setText("Đang tải mã QR…");
            new SwingWorker<ImageIcon,Void>() {
                @Override protected ImageIcon doInBackground() throws Exception {
                    BufferedImage anh = nguonAnhQR.tai(ma,q.tong());
                    double tiLe = 160.0 / Math.max(anh.getWidth(),anh.getHeight());
                    int rong = Math.max(1,(int)Math.round(anh.getWidth()*tiLe));
                    int cao = Math.max(1,(int)Math.round(anh.getHeight()*tiLe));
                    return new ImageIcon(anh.getScaledInstance(rong,cao,Image.SCALE_SMOOTH));
                }

                @Override protected void done() {
                    try {
                        qr.setIcon(get());
                        trangThaiQR.setText("Quét mã bằng ứng dụng ngân hàng.");
                    } catch (Exception e) {
                        Throwable loi = e.getCause()==null?e:e.getCause();
                        trangThaiQR.setForeground(GiaoDienChung.DO);
                        trangThaiQR.setText(html(Objects.toString(loi.getMessage(),"Không tải được mã QR.")));
                        thuLai.setVisible(true);
                    } finally {
                        thuLai.setEnabled(true);
                        noi.revalidate();
                        noi.repaint();
                    }
                }
            }.execute();
        };
        thuLai.addActionListener(e->taiQR.run());
        JButton xacNhan=nut("Xác nhận thanh toán",true,()->{
            var p=(PhuongThucThanhToan)pt.getSelectedItem();
            boolean chuyenKhoan=p==PhuongThucThanhToan.CHUYEN_KHOAN;
            try {
                if(chuyenKhoan&&!daDoiChieu.isSelected())throw new IllegalArgumentException("Đối chiếu chuyển khoản trước khi xác nhận.");
                BigDecimal tienNhan=chuyenKhoan?q.tong():DinhDangTienNhap.layTien(nhan.getText());
                if(tienNhan.compareTo(q.tong())<0)throw new IllegalArgumentException("Tiền khách đưa chưa đủ.");
                if(!xacNhan("Xác nhận đã nhận đủ tiền cho "+ma+"?"))return;
                TacVuGUI.chay(this,bao,()->{bus.thanhToan(ma,p,tienNhan);return bus.chiTietThu(q.phieu().getMaPhieuKham());},x->{
                    var moi=x.khoan();
                    String phieuMoi=moi.phieu().getMaPhieuKham();
                    ds=ds.stream().map(d->phieuMoi.equals(d.phieu().getMaPhieuKham())?moi:d).toList();
                    capNhatTongQuan();
                    dienChiTiet(x,true);thongBao("Đã thanh toán "+ma+".",false);
                });
            } catch(IllegalArgumentException e) {thongBao(e.getMessage(),true);}
        });
        xacNhan.setAlignmentX(Component.LEFT_ALIGNMENT);
        noi.add(xacNhan);
        Runnable capNhat=()->{
            boolean chuyenKhoan=pt.getSelectedItem()==PhuongThucThanhToan.CHUYEN_KHOAN;
            ck.setVisible(chuyenKhoan);daDoiChieu.setVisible(chuyenKhoan);
            mat.setVisible(!chuyenKhoan);thua.setVisible(!chuyenKhoan);
            xacNhan.setEnabled(chuyenKhoan&&daDoiChieu.isSelected());
            if(!chuyenKhoan)try{
                BigDecimal delta=DinhDangTienNhap.layTien(nhan.getText()).subtract(q.tong());
                thua.setText((delta.signum()<0?"Còn thiếu: ":"Tiền thừa: ")+tien(delta.abs()));
                xacNhan.setEnabled(delta.signum()>=0);
            } catch(NumberFormatException e){thua.setText("Nhập số tiền khách đưa.");}
        };
        pt.addActionListener(e->{
            daDoiChieu.setSelected(false);
            capNhat.run();
            if(ck.isVisible())taiQR.run();
        });
        daDoiChieu.addActionListener(e->capNhat.run());
        nhan.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e){capNhat.run();}
            @Override public void removeUpdate(DocumentEvent e){capNhat.run();}
            @Override public void changedUpdate(DocumentEvent e){capNhat.run();}
        });
        capNhat.run();
        return card("Xác nhận tiền đã nhận",noi);
    }

    private void moGia(String so,String maPhieu) {
        var p=new TaiChinhKeHoachPanel(phien,so);
        var d=new JDialog(SwingUtilities.getWindowAncestor(this),"Tra cứu phác đồ",Dialog.ModalityType.DOCUMENT_MODAL);
        d.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        d.addWindowListener(new java.awt.event.WindowAdapter(){
            @Override public void windowClosing(java.awt.event.WindowEvent e){
                if(!Boolean.TRUE.equals(p.getClientProperty("dangGhi")))d.dispose();
            }
        });
        cuaSoGia=d;
        p.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));d.add(p);
        d.setSize(665,635);d.setLocationRelativeTo(this);d.setVisible(true);
        if(maPhieu==null)taiDanhSach();else moChiTiet(maPhieu);
    }

    private void xuatPDF(String ma) {
        var dialog=new JFileChooser();dialog.setDialogTitle("Lưu hóa đơn PDF");
        dialog.setSelectedFile(new java.io.File(ma+".pdf"));
        dialog.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Hóa đơn PDF","pdf"));
        if(dialog.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        java.io.File f=dialog.getSelectedFile();
        var p=f.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")?f.toPath():java.nio.file.Path.of(f.getPath()+".pdf");
        if(java.nio.file.Files.exists(p)&&!xacNhan("Ghi đè hóa đơn PDF đã có?"))return;
        TacVuGUI.chay(this,bao,()->{XuatHoaDonPDF.luu(bus.layHoaDon(ma),p);return true;},x->thongBao("Đã xuất hóa đơn.",false));
    }

    private void hien(JPanel p,String ten) {
        tieuDe.setText(ten);noiDung.removeAll();noiDung.add(p,BorderLayout.CENTER);revalidate();repaint();
    }
    private static JPanel card(String title,JPanel p) {
        return card(GiaoDienChung.chu(title,17,true),p);
    }
    private static JPanel card(JComponent dau,JPanel p) {
        var the=PhongCachLichHen.card();
        the.add(dau,BorderLayout.NORTH);the.add(p,BorderLayout.CENTER);return the;
    }
    private static void them(JPanel p,String s) {
        GiaoDienChung.them(p,GiaoDienChung.chu(html(s),13,false));
    }
    private static String html(String s) {
        return "<html>"+thoatHtml(s).replace("\n","<br>")+"</html>";
    }
    private static String thoatHtml(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
    private static String tien(BigDecimal b){return b==null?"Chưa xác định":ThoiGian.tien(b);}
    private static JButton nut(String ten,boolean chinh,Runnable r){
        var b=PhongCachLichHen.nut(ten,chinh);b.addActionListener(e->r.run());return b;
    }
    private static DefaultTableModel model(String... cot){
        return new DefaultTableModel(cot,0){@Override public boolean isCellEditable(int r,int c){return false;}};
    }
    private boolean xacNhan(String s){return JOptionPane.showConfirmDialog(this,s,"Xác nhận",JOptionPane.YES_NO_OPTION)==0;}
    private void thongBao(String s,boolean loi){bao.setForeground(loi?GiaoDienChung.DO:GiaoDienChung.XANH);bao.setText(s);}
    public boolean coTheRoiTrang(){
        return !Boolean.TRUE.equals(getClientProperty("dangGhi"))&&(cuaSoGia==null||!cuaSoGia.isShowing());
    }
}
