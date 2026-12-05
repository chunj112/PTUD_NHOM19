package iuh.se.nhom19.gui.letan.thungan;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.thanhtoan.ThuNganBUS;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS.LichTiepTheo;
import iuh.se.nhom19.bus.thanhtoan.ThuNganBUS.KhoanTheoPhieu;
import iuh.se.nhom19.bus.thanhtoan.ThuNganBUS.ChiTietThu;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.thanhtoan.HoaDon;
import iuh.se.nhom19.entity.enums.PhuongThucThanhToan;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.components.TimSDTGUI;
import iuh.se.nhom19.gui.common.navigation.KhungChinhGUI;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.support.help.TroGiupGUI;
import iuh.se.nhom19.utils.config.CauHinhQR;
import iuh.se.nhom19.utils.format.DinhDangTienNhap;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.utils.printing.XuatHoaDonPDF;

public final class ThuNganGUI extends JPanel {
    public static final String THAY_DOI_CHO_THU = "soChoThu";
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
    private final JLabel choLap=GiaoDienChung.chu(" ",22,true);
    private final JLabel luotChoThu=GiaoDienChung.chu(" ",22,true);
    private final JLabel soLuot=GiaoDienChung.chu(" ",12,false);
    private final BoChonNgay ngay=new BoChonNgay();
    private final JTextField sdt=new JTextField();
    private final JComboBox<String> trangThai=new JComboBox<>(new String[]{"Chờ thu","Chưa lập hóa đơn",
            "Chưa thanh toán","Đã thanh toán","Tất cả","Thanh toán một phần","Còn dư nợ"});
    private final JComboBox<String> loai=new JComboBox<>(new String[]{"Tất cả","Theo lượt khám","Theo phác đồ","Khoản phác đồ cũ"});
    private final DefaultTableModel model=model("Bệnh nhân / SĐT","Phiếu / Hóa đơn","Ngày","Nguồn thu","Tổng giá trị","Còn phải trả","Trạng thái");
    private final JTable bang=new JTable(model);
    private final JButton xem=PhongCachLichHen.nut("Xem chi tiết",true);
    private final CardLayout bangLayout=new CardLayout();
    private final JPanel vungBang=new JPanel(bangLayout);
    private List<KhoanTheoPhieu> ds=List.of();
    private List<HoaDon> dsPhacDo=List.of();
    private List<DongThu> hienThi=List.of();

    private record DanhSachThu(List<KhoanTheoPhieu> luot, List<HoaDon> phacDo) {}
    private record DongThu(KhoanTheoPhieu luot, HoaDon phacDo) {
        boolean laPhacDo() { return phacDo!=null; }
        boolean daThu() { return laPhacDo()?phacDo.getTrangThai()==TrangThaiHoaDon.DA_THANH_TOAN:luot.daThu(); }
        boolean choThu() { return laPhacDo()?!daThu()&&phacDo.getConLai().signum()>0:luot.choThu(); }
        HoaDon hoaDon() { return laPhacDo()?(phacDo.getMaHD()==null?null:phacDo):luot.hoaDon(); }
        BenhNhan benhNhan() { return laPhacDo()?phacDo.getBenhNhan():luot.phieu().getBenhNhan(); }
        java.time.LocalDate ngay() { return laPhacDo()?phacDo.getNgayLap().toLocalDate():luot.phieu().getNgayKham(); }
        BigDecimal conLai() { return laPhacDo()?phacDo.getConLai():luot.tong(); }
    }
    private boolean datLoc;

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
        JButton tai=PhongCachLichHen.nut("Làm mới",false);
        JPanel thaoTac=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        PhongCachLichHen.ganIcon(tai,BieuTuongMenu.LAM_MOI);
        thaoTac.setOpaque(false);thaoTac.add(tai);
        dau.add(thaoTac,BorderLayout.EAST);
        add(dau,BorderLayout.NORTH);add(noiDung,BorderLayout.CENTER);add(bao,BorderLayout.SOUTH);
        tai.addActionListener(e->taiDanhSach());
        taoDanhSach();
        SwingUtilities.invokeLater(this::taiDanhSach);
    }

    private void taoDanhSach() {
        danhSach.setOpaque(false);
        var dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,PhongCachLichHen.hang(
                PhongCachLichHen.chiSo("Chờ lập hóa đơn",BieuTuongMenu.DICH_VU,choLap),
                PhongCachLichHen.chiSo("Hóa đơn còn dư nợ",BieuTuongMenu.DANH_SACH,luotChoThu),
                PhongCachLichHen.chiSo("Tổng dư nợ đã lập hóa đơn",BieuTuongMenu.THU_NGAN,tongQuan)));
        ngay.setNgay(null);
        var oNgay=PhongCachLichHen.oNhap("Ngày khám / lập HĐ",ngay);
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
        var trangThaiThu=new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean chon,boolean focus,int r,int c){
                super.getTableCellRendererComponent(t,v,chon,false,r,c);
                setBorder(BorderFactory.createEmptyBorder(3,10,3,10));
                setForeground("Thanh toán một phần".equals(v)?Color.decode("#1D5DA3"):GiaoDienChung.mauTrangThai(v));
                setToolTipText(Objects.toString(v,null));
                return this;
            }
        };
        bang.getColumn("Trạng thái").setMinWidth(135);
        bang.getColumn("Trạng thái").setCellRenderer(trangThaiThu);
        int[] widths={170,160,90,240,110,110,120};
        for(int i=0;i<widths.length;i++)bang.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        bang.setDefaultRenderer(Object.class,new javax.swing.table.DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean chon,boolean focus,int r,int c){
                super.getTableCellRendererComponent(t,v,chon,focus,r,c);
                setBorder(BorderFactory.createEmptyBorder(3,10,3,10));
                setToolTipText(v==null?null:v.toString());
                setHorizontalAlignment(c==4||c==5?RIGHT:LEFT);
                setFont(t.getFont().deriveFont(c>=4?Font.BOLD:Font.PLAIN));
                return this;
            }
        });
        bang.getColumn("Nguồn thu").setCellRenderer(PhongCachLichHen.oNhieuDong());
        PhongCachLichHen.canChieuCaoDong(bang,"Nguồn thu","Bệnh nhân / SĐT");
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
            if(i<0)return;
            var dong=hienThi.get(bang.convertRowIndexToModel(i));
            if(dong.laPhacDo()) moKhoanPhacDo(dong.phacDo());
            else moChiTiet(dong.luot().phieu().getMaPhieuKham());
        });
        bang.getSelectionModel().addListSelectionListener(e->{
            int i=bang.getSelectedRow();
            xem.setEnabled(i>=0);
            if(!e.getValueIsAdjusting()&&i<hienThi.size()){
                var dong=i<0?null:hienThi.get(bang.convertRowIndexToModel(i));
                soLuot.setText(hienThi.size()+" khoản thu"+(dong==null?"":" · Đang chọn "+dong.benhNhan().getHoTen()));
            }
        });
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
        if(phien!=null)TimSDTGUI.goiYHoSo(sdt,new iuh.se.nhom19.bus.hosobenhan.HoSoBenhNhanBUS(phien)::layDanhSach,
                ()->danhSach.isShowing(),this::veBang,loi->{});
        xoa.addActionListener(e->{
            datLoc=true;sdt.setText("");ngay.setNgay(null);trangThai.setSelectedIndex(0);loai.setSelectedIndex(0);
            datLoc=false;veBang();
        });
        hien(danhSach,"Thu ngân");
    }

    private void taiDanhSach() {
        TacVuGUI.chay(this,bao,()->new DanhSachThu(bus.danhSachThu(),bus.danhSachPhacDo()),rows->{
            ds=rows.luot();
            dsPhacDo=rows.phacDo();
            capNhatTongQuan();
            veBang();hien(danhSach,"Thu ngân");
        });
    }

    private void capNhatTongQuan(){
        var cho=ds.stream().filter(KhoanTheoPhieu::choThu).toList();
        var phacDo=dsPhacDo.stream().filter(h->h.getConLai().signum()>0).toList();
        var hdLuot=cho.stream().filter(x->x.hoaDon()!=null).toList();
        var hdPhacDo=phacDo.stream().filter(x->x.getMaHD()!=null).toList();
        var tong=hdLuot.stream().map(KhoanTheoPhieu::tong).reduce(BigDecimal.ZERO,BigDecimal::add);
        var conLai=hdPhacDo.stream().map(HoaDon::getConLai).reduce(BigDecimal.ZERO,BigDecimal::add);
        tongQuan.setText(tien(tong.add(conLai)));
        int daLap=hdLuot.size()+hdPhacDo.size();
        luotChoThu.setText(Integer.toString(daLap));
        int soChoThu=cho.size()+phacDo.size();
        choLap.setText(Integer.toString(soChoThu-daLap));
        firePropertyChange(THAY_DOI_CHO_THU,-1,soChoThu);
    }

    public void locTuDashboard(boolean duNo) {
        trangThai.setSelectedIndex(duNo?6:1);
    }

    private void veBang() {
        if(datLoc)return;
        String so=sdt.getText().trim();
        int tt=trangThai.getSelectedIndex(), lk=loai.getSelectedIndex();
        var ngayChon=ngay.getNgay();
        hienThi=java.util.stream.Stream.concat(ds.stream().map(x->new DongThu(x,null)),
                dsPhacDo.stream().map(x->new DongThu(null,x)))
                .filter(x->switch(tt){
                    case 0 -> x.choThu();
                    case 1 -> x.hoaDon()==null&&x.choThu();
                    case 2 -> x.hoaDon()!=null&&x.hoaDon().getTrangThai()==TrangThaiHoaDon.CHUA_THANH_TOAN;
                    case 3 -> x.daThu();
                    case 5 -> x.hoaDon()!=null&&x.hoaDon().getTrangThai()==TrangThaiHoaDon.THANH_TOAN_MOT_PHAN;
                    case 6 -> x.hoaDon()!=null&&x.choThu();
                    default -> true;
                })
                .filter(x->lk==0||lk==1&&!x.laPhacDo()||lk==2&&x.laPhacDo()
                        ||lk==3&&!x.laPhacDo()&&x.luot().coKhoanPhacDo())
                .filter(x->ngayChon==null||ngayChon.equals(x.ngay()))
                .filter(x->TimSDTGUI.khop(x.benhNhan().getSoDienThoai(),so))
                .sorted(java.util.Comparator.comparing(DongThu::ngay).reversed()).toList();
        bang.clearSelection();
        model.setRowCount(0);
        for(var row:hienThi){
            var benhNhan=row.benhNhan();
            String tenBN=haiDong(benhNhan.getHoTen(),benhNhan.getSoDienThoai());
            if(row.laPhacDo()){
                var h=row.phacDo();
                String trangThaiHD=h.getMaHD()==null?"Chưa lập hóa đơn":h.getTrangThai().toString();
                model.addRow(new Object[]{tenBN,Objects.toString(h.getMaHD(),h.getMaKHDT()),row.ngay().format(NGAY),
                        haiDong("Theo phác đồ",h.getTenPhacDo()),tien(h.tinhTongTien()),h.getMaHD()==null?"—":tien(h.getConLai()),trangThaiHD});
            }else{
                var x=row.luot();
                String nguon=x.coKhoanPhacDo()?Objects.toString(x.tenGoi(),""):"";
                if(x.coKhoanPhacDo()&&x.tenDot()!=null)nguon+=(nguon.isEmpty()?"":" · ")+x.tenDot();
                String ttHang=x.hoaDon()!=null&&!x.daThu()?"Chưa thanh toán":x.trangThai();
                model.addRow(new Object[]{tenBN,x.phieu().getMaPhieuKham(),row.ngay().format(NGAY),
                        haiDong(x.coKhoanPhacDo()?"Theo lượt · "+x.loai():x.loai(),nguon),x.choGia()?"Chưa xác định":tien(x.tong()),x.hoaDon()==null?"—":tien(x.daThu()?BigDecimal.ZERO:x.tong()),ttHang});
            }
        }
        soLuot.setText(hienThi.size()+" khoản thu");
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

    public void moChiTiet(String maPhieu) {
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
            var thu=GiaoDienChung.doc();
            thu.add(nut("Thanh toán",true,()->moThanhToan(q.hoaDon(),q.phieu().getBenhNhan().getHoTen(),()->{
                TacVuGUI.chay(this,bao,()->bus.chiTietThu(q.phieu().getMaPhieuKham()),moi->{
                    ds=ds.stream().map(x->q.phieu().getMaPhieuKham().equals(x.phieu().getMaPhieuKham())?moi.khoan():x).toList();
                    capNhatTongQuan();
                    dienChiTiet(moi,true);
                    thongBao("Đã thanh toán "+q.hoaDon().getMaHD()+".",false);
                });
            })));
            GiaoDienChung.them(phai,card("Xác nhận tiền đã nhận",thu));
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

    private void capNhatKhoanPhacDo(HoaDon moi){
        dsPhacDo=dsPhacDo.stream().map(h->moi.getMaKHDT().equals(h.getMaKHDT())?moi:h).toList();
        capNhatTongQuan();
    }

    private void moKhoanPhacDo(HoaDon h) {
        if(h.getMaHD()==null) dienKhoanPhacDo(new ThuNganBUS.KhoanPhacDo(h,List.of(),List.of()));
        else TacVuGUI.chay(this,bao,()->bus.chiTietPhacDo(h.getMaHD()),this::dienKhoanPhacDo);
    }

    private void dienKhoanPhacDo(ThuNganBUS.KhoanPhacDo chiTiet) {
        var h=chiTiet.hoaDon();
        var noi=GiaoDienChung.doc();
        var thongTin=GiaoDienChung.doc();
        boolean daLap=h.getMaHD()!=null;
        them(thongTin,h.getBenhNhan().getHoTen()+" · "+h.getBenhNhan().getSoDienThoai());
        them(thongTin,h.getTenPhacDo());
        them(thongTin,daLap?h.getMaHD()+" · "+h.getNgayLap().format(NGAY):"Chưa lập hóa đơn");
        if(daLap) GiaoDienChung.them(thongTin,GiaoDienChung.nhanTrangThai(h.getTrangThai()));
        var tienTong=new JPanel(new GridLayout(1,3,10,0));
        tienTong.setOpaque(false);
        tienTong.add(chiSo("Tổng giá trị",h.tinhTongTien()));
        tienTong.add(chiSo("Đã thanh toán",h.getDaThu()));
        tienTong.add(chiSo("Còn phải trả",h.getConLai()));
        GiaoDienChung.them(thongTin,tienTong);
        GiaoDienChung.them(noi,card("Hóa đơn phác đồ",thongTin));

        var m=model("Dịch vụ","Răng / phạm vi","SL","Đơn giá","Thành tiền");
        for(var d:h.getChiTiet())m.addRow(new Object[]{d.getTenDichVu(),Objects.toString(d.getPhamVi(),"—"),
                d.getSoLuong(),tien(d.getDonGiaApDung()),tien(d.tinhThanhTien())});
        GiaoDienChung.them(noi,card("Chi tiết hóa đơn",
                bangGon(m,44,new int[]{245,160,48,125,125},2,3)));
        if(daLap) {
            var ls=model("Thời điểm","Phương thức","Số tiền","Xác nhận bởi","Tham chiếu / ghi chú");
            for(var t:chiTiet.bienNhan())ls.addRow(new Object[]{
                    t.getNgayThanhToan().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),t.getPhuongThucThanhToan(),
                    tien(t.getSoTien()),Objects.toString(t.getTenNVXacNhan(),"Chưa ghi nhận"),
                    java.util.stream.Stream.of(t.getMaGiaoDich(),t.getGhiChu()).filter(Objects::nonNull)
                            .collect(java.util.stream.Collectors.joining(" · "))});
            var bienNhan=chiTiet.bienNhan().isEmpty()?GiaoDienChung.doc():
                    bangGon(ls,42,new int[]{155,105,110,125,245},-1,2);
            if(chiTiet.bienNhan().isEmpty())them(bienNhan,"Chưa nhận thanh toán.");
            GiaoDienChung.them(noi,card("Lịch sử thanh toán",bienNhan));
            if(!chiTiet.dieuChinh().isEmpty()){
                var lsGia=GiaoDienChung.doc();
                for(var dc:chiTiet.dieuChinh()){
                    them(lsGia,dc.luc().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))+" · "+dc.nguoi()
                            +" · "+tien(dc.truoc())+" → "+tien(dc.sau()));
                    them(lsGia,dc.lyDo());
                    dc.thayDoi().forEach(d->them(lsGia,d));
                }
                GiaoDienChung.them(noi,card("Lịch sử điều chỉnh",lsGia));
            }
        }
        var trang=new JPanel(new BorderLayout(0,10));
        trang.setOpaque(false);
        var cuon=new JScrollPane(noi);
        cuon.setBorder(BorderFactory.createEmptyBorder());
        cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.getVerticalScrollBar().setUnitIncrement(20);
        trang.add(cuon,BorderLayout.CENTER);
        var chan=new JPanel(new BorderLayout());
        chan.setOpaque(false);
        chan.add(nut("Danh sách khoản thu",false,this::taiDanhSach),BorderLayout.WEST);
        var thaoTac=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        thaoTac.setOpaque(false);
        if(!daLap)thaoTac.add(nut("Lập hóa đơn phác đồ",true,()->{
            if(!xacNhan("Lập hóa đơn phác đồ với tổng "+tien(h.tinhTongTien())+"?"))return;
            TacVuGUI.chay(this,bao,()->bus.lapHoaDonPhacDo(h.getMaKHDT(),h.tinhTongTien()),moi->{
                capNhatKhoanPhacDo(moi);
                moKhoanPhacDo(moi);
            });
        }));
        else {
            thaoTac.add(nut("Xuất hóa đơn PDF",false,()->xuatPDF(h.getMaHD())));
            if(h.getConLai().signum()>0)thaoTac.add(nut("Thanh toán",true,()->moThanhToan(h,h.getTenPhacDo(),()->{
                TacVuGUI.chay(this,bao,()->bus.chiTietPhacDo(h.getMaHD()),moi->{
                    capNhatKhoanPhacDo(moi.hoaDon());
                    dienKhoanPhacDo(moi);
                    thongBao("Đã ghi nhận thanh toán "+h.getMaHD()+".",false);
                });
            })));
        }
        chan.add(thaoTac,BorderLayout.EAST);
        trang.add(chan,BorderLayout.SOUTH);
        hien(trang,"Chi tiết khoản thu");
    }

    private void moThanhToan(HoaDon h,String ten,Runnable sauKhiThu){
        var chu=SwingUtilities.getWindowAncestor(this);
        var d=new JDialog(chu,"Xác nhận thanh toán",Dialog.ModalityType.DOCUMENT_MODAL);
        TroGiupGUI.ganF1(d,"payment");
        var noi=taoFormThanhToan(h,ten,d::dispose,()->{d.dispose();sauKhiThu.run();});
        d.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        d.addWindowListener(new java.awt.event.WindowAdapter(){
            @Override public void windowClosing(java.awt.event.WindowEvent e){
                if(!Boolean.TRUE.equals(noi.getClientProperty("dangGhi")))d.dispose();
            }
        });
        var manHinh=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        var cuon=PhongCachLichHen.cuonDoc(noi);
        cuon.setBorder(BorderFactory.createEmptyBorder());
        d.setContentPane(cuon);
        d.setSize(Math.min(620,manHinh.width-30),Math.min(h.laHoaDonPhacDo()?595:520,manHinh.height-30));
        d.setLocationRelativeTo(chu);
        d.setVisible(true);
    }

    JPanel taoFormThanhToan(HoaDon h,String ten,Runnable dong,Runnable sauKhiThu){
        boolean phacDo=h.laHoaDonPhacDo();
        var noi=GiaoDienChung.doc();
        noi.setBorder(BorderFactory.createEmptyBorder(16,20,14,20));
        noi.setBackground(GiaoDienChung.NEN);
        noi.setOpaque(true);
        them(noi,h.getMaHD()+" · "+ten);
        var tienTong=GiaoDienChung.chu(" ",13,true);
        GiaoDienChung.them(noi,tienTong);
        var soDu=GiaoDienChung.chu(" ",13,true);
        GiaoDienChung.them(noi,soDu);
        var nhap=new JTextField(14);
        DinhDangTienNhap.gan(nhap);
        var sau=GiaoDienChung.chu(" ",13,true);
        var pt=new JComboBox<>(PhuongThucThanhToan.values());
        var oPhuongThuc=PhongCachLichHen.oNhap("Phương thức thanh toán",pt);
        if(!phacDo)GiaoDienChung.them(noi,oPhuongThuc);
        var hienThi=PhongCachLichHen.oNhap("Tiền khách đưa",nhap);
        var thamChieu=new JTextField();
        var ghiChu=new JTextField();
        if(phacDo){
            var nhapTien=new JPanel(new BorderLayout(8,0));
            nhapTien.setOpaque(false);
            nhapTien.add(nhap,BorderLayout.CENTER);
            nhapTien.add(nut("Thanh toán hết",false,()->nhap.setText(soDu.getClientProperty("conLai").toString())),BorderLayout.EAST);
            hienThi=PhongCachLichHen.oNhap("Số tiền thanh toán lần này",nhapTien);
            GiaoDienChung.them(noi,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Mã tham chiếu (nếu có)",thamChieu),
                    PhongCachLichHen.oNhap("Ghi chú (nếu có)",ghiChu)));
        }
        var oTien=hienThi;
        GiaoDienChung.them(noi,oTien);
        GiaoDienChung.them(noi,sau);
        if(phacDo)GiaoDienChung.them(noi,oPhuongThuc);
        var doiChieu=new JCheckBox("Đã nhận và đối chiếu chuyển khoản");
        var qr=new KhungQrThu(h.getMaHD());
        var loi=GiaoDienChung.chu(" ",13,false);
        var gui=PhongCachLichHen.nut("Xác nhận thanh toán",true);
        var doi=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        doi.setOpaque(false);
        doi.add(nut("Hủy",false,dong));doi.add(gui);
        GiaoDienChung.them(noi,qr);
        GiaoDienChung.them(noi,doiChieu);
        GiaoDienChung.them(noi,loi);
        GiaoDienChung.them(noi,doi);
        class SoTienThu {
            BigDecimal tong=h.tinhTongTien();
            BigDecimal daThu=h.getDaThu();
            BigDecimal conLai(){return tong.subtract(daThu);}
            boolean chuyenKhoan(){return pt.getSelectedItem()==PhuongThucThanhToan.CHUYEN_KHOAN;}
            BigDecimal daNhap(){
                try{return DinhDangTienNhap.layTien(nhap.getText());}
                catch(NumberFormatException e){return null;}
            }
            BigDecimal hopLe(){
                if(!phacDo&&chuyenKhoan())return conLai().signum()>0?conLai():null;
                var x=daNhap();
                if(x==null||x.signum()<=0||conLai().signum()<=0)return null;
                return (phacDo?x.compareTo(conLai())<=0:x.compareTo(conLai())>=0)?x:null;
            }
            void capNhat(){
                var con=conLai();
                var nhan=daNhap();
                tienTong.setText("Tổng giá trị "+tien(tong)+" · Đã thanh toán "+tien(daThu));
                soDu.setText("Còn phải trả "+tien(con));
                soDu.putClientProperty("conLai",con.stripTrailingZeros().toPlainString());
                oTien.setVisible(phacDo||!chuyenKhoan());
                if(phacDo){
                    var hopLe=hopLe();
                    sau.setText(hopLe==null?"Nhập số tiền lớn hơn 0 và trong số dư."
                            :"Còn lại sau lần này "+tien(con.subtract(hopLe)));
                }else{
                    sau.setText(chuyenKhoan()?"Chuyển khoản "+tien(con):nhan==null?"Nhập số tiền khách đưa."
                            :nhan.compareTo(con)<0?"Còn thiếu "+tien(con.subtract(nhan)):"Tiền thừa "+tien(nhan.subtract(con)));
                }
                doiChieu.setSelected(false);doiChieu.setVisible(chuyenKhoan());
                qr.dien(chuyenKhoan(),hopLe());
                choXacNhan();
            }
            void choXacNhan(){gui.setEnabled(hopLe()!=null&&(!chuyenKhoan()||doiChieu.isSelected()));}
        }
        var soTien=new SoTienThu();
        TimSDTGUI.khiNhap(nhap,soTien::capNhat);
        pt.addActionListener(e->soTien.capNhat());
        doiChieu.addActionListener(e->soTien.choXacNhan());
        record YeuCau(BigDecimal tien,PhuongThucThanhToan phuongThuc,String thamChieu,String ghiChu) {}
        var maTheoNoiDung=new java.util.HashMap<YeuCau,java.util.UUID>();
        gui.addActionListener(e->{
            var nhan=soTien.hopLe();
            var du=soTien.conLai();
            if(!gui.isEnabled()||nhan==null||JOptionPane.showConfirmDialog(noi,
                    "Xác nhận đã nhận "+tien(phacDo?nhan:du)+" cho "+h.getMaHD()+"?",
                    "Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            var yeuCau=new YeuCau(nhan,(PhuongThucThanhToan)pt.getSelectedItem(),thamChieu.getText().strip(),ghiChu.getText().strip());
            var ma=maTheoNoiDung.computeIfAbsent(yeuCau,k->java.util.UUID.randomUUID());
            TacVuGUI.chay(noi,loi,()->{
                try{
                    if(phacDo)bus.thuPhacDo(h.getMaHD(),yeuCau.phuongThuc(),nhan,yeuCau.thamChieu(),yeuCau.ghiChu(),ma,du);
                    else bus.thanhToan(h.getMaHD(),yeuCau.phuongThuc(),nhan,ma);
                    return null;
                }catch(ThuNganBUS.SoDuThayDoi ex){return ex;}
            },thayDoi->{
                if(thayDoi==null)sauKhiThu.run();
                else{
                    soTien.tong=thayDoi.tong();
                    soTien.daThu=thayDoi.daThu();
                    soTien.capNhat();
                    loi.setText(thayDoi.getMessage());
                    loi.setForeground(GiaoDienChung.DO);
                }
            });
            loi.setForeground(GiaoDienChung.PHU);
            loi.setText("Đang ghi nhận thanh toán…");
        });
        soTien.capNhat();
        return noi;
    }

    private final class KhungQrThu extends JPanel {
        private final String maHD;
        private final JLabel anh=new JLabel(), bao=GiaoDienChung.chu(" ",12,false);
        private final JButton thuLai=nut("Tải lại mã QR",false,this::tai);
        private final Timer hen=new Timer(250,e->tai());
        private BigDecimal soTien;
        private long lan;
        private boolean daTai;

        KhungQrThu(String maHD){
            super(new BorderLayout(12,0));
            this.maHD=maHD;
            setOpaque(false);
            anh.getAccessibleContext().setAccessibleName("Mã QR chuyển khoản");
            var thongTin=GiaoDienChung.doc();
            them(thongTin,"Nội dung chuyển khoản "+maHD);
            GiaoDienChung.them(thongTin,bao);
            GiaoDienChung.them(thongTin,thuLai);
            thuLai.setVisible(false);
            add(thongTin,BorderLayout.CENTER);
            add(anh,BorderLayout.EAST);
            hen.setRepeats(false);
        }

        void dien(boolean hien,BigDecimal tien){
            setVisible(hien);
            if(!hien){hen.stop();return;}
            if(!Objects.equals(soTien,tien)){
                soTien=tien;
                lan++;
                daTai=false;
                anh.setIcon(null);
                hen.stop();
                thuLai.setVisible(false);
                bao.setText(tien==null?"Nhập số tiền để tạo mã QR.":" ");
            }
            if(hien&&soTien!=null&&!daTai)hen.restart();
        }

        private void tai(){
            var gia=soTien;
            if(gia==null||!isVisible())return;
            long phien=++lan;
            daTai=true;
            thuLai.setVisible(false);
            bao.setForeground(GiaoDienChung.PHU);
            bao.setText("Đang tải mã QR…");
            new SwingWorker<ImageIcon,Void>(){
                @Override protected ImageIcon doInBackground() throws Exception{
                    var goc=nguonAnhQR.tai(maHD,gia);
                    var tiLe=128.0/Math.max(goc.getWidth(),goc.getHeight());
                    return new ImageIcon(goc.getScaledInstance(Math.max(1,(int)(goc.getWidth()*tiLe)),
                            Math.max(1,(int)(goc.getHeight()*tiLe)),Image.SCALE_SMOOTH));
                }
                @Override protected void done(){
                    if(phien!=lan)return;
                    try{anh.setIcon(get());bao.setText("Quét mã bằng ứng dụng ngân hàng.");}
                    catch(Exception ex){
                        var nguyenNhan=ex.getCause()==null?ex:ex.getCause();
                        bao.setForeground(GiaoDienChung.DO);
                        bao.setText(html(Objects.toString(nguyenNhan.getMessage(),"Không tải được mã QR.")));
                        thuLai.setVisible(true);
                    }
                }
            }.execute();
        }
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

    static JPanel taoTienDo(iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS.ChiTietGoi g) {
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
        return !Boolean.TRUE.equals(getClientProperty("dangGhi"));
    }
}
