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
    private final JLabel tongQuan=GiaoDienChung.chu(" ",14,true);
    private final JTabbedPane nhom=new JTabbedPane();
    private final BoChonNgay ngay=new BoChonNgay();
    private final JTextField sdt=new JTextField();
    private final JComboBox<String> trangThai=new JComboBox<>(new String[]{"Tất cả","Chưa lập hóa đơn",
            "Chờ thanh toán","Chờ chốt giá","Đã thanh toán"});
    private final JComboBox<String> loai=new JComboBox<>(new String[]{"Tất cả","Khám lẻ / ngoài gói","Theo phác đồ"});
    private final DefaultTableModel model=model("Phiếu khám","Bệnh nhân","SĐT","Ngày khám","Loại","Phác đồ / Đợt",
            "Số tiền","Trạng thái");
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
        GiaoDienChung.dinhDangTab(nhom);
        for(String ten:List.of("Tất cả chờ thu","Khám lẻ","Theo phác đồ","Đã thanh toán")) nhom.addTab(ten,new JPanel());
        nhom.setPreferredSize(new Dimension(0,42));
        JPanel dau=GiaoDienChung.doc();
        JPanel thongKe=PhongCachLichHen.card();thongKe.add(tongQuan);
        GiaoDienChung.them(dau,thongKe);
        GiaoDienChung.them(dau,nhom);
        ngay.setNgay(null);
        JButton tim=PhongCachLichHen.nut("Tìm SĐT",false), xoa=PhongCachLichHen.nut("Xóa lọc",false);
        JPanel boLoc=new JPanel(new GridBagLayout());boLoc.setOpaque(false);
        for(JComponent o:List.of(PhongCachLichHen.oNhap("SĐT bệnh nhân",sdt),tim,
                PhongCachLichHen.oNhap("Ngày khám",ngay),PhongCachLichHen.oNhap("Trạng thái",trangThai),
                PhongCachLichHen.oNhap("Loại khoản thu",loai),xoa)) GiaoDienChung.themBoLoc(boLoc,o);
        GiaoDienChung.them(dau,boLoc);
        danhSach.add(dau,BorderLayout.NORTH);
        PhongCachLichHen.bang(bang,false);
        bang.setRowHeight(42);bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] widths={123,160,97,87,117,188,105,135};
        for(int i=0;i<widths.length;i++)bang.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        vungBang.add(PhongCachLichHen.cuonBang(bang),"BANG");
        JLabel rong=GiaoDienChung.chu("Không có khoản thu phù hợp. Đổi bộ lọc hoặc kiểm tra lượt đã khám.",15,true);
        rong.setHorizontalAlignment(SwingConstants.CENTER);
        vungBang.add(rong,"RONG");
        JPanel the=PhongCachLichHen.card();the.add(vungBang);
        danhSach.add(the,BorderLayout.CENTER);
        JPanel chan=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));chan.setOpaque(false);chan.add(xem);
        danhSach.add(chan,BorderLayout.SOUTH);
        xem.setEnabled(false);
        xem.addActionListener(e->{
            int i=bang.getSelectedRow();
            if(i>=0) moChiTiet(hienThi.get(bang.convertRowIndexToModel(i)).phieu().getMaPhieuKham());
        });
        bang.getSelectionModel().addListSelectionListener(e->xem.setEnabled(bang.getSelectedRow()>=0));
        bang.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { if(e.getClickCount()==2)xem.doClick(); }
        });
        nhom.addChangeListener(e->{
            datLoc=true;trangThai.setSelectedIndex(0);loai.setSelectedIndex(0);datLoc=false;
            veBang();
        });
        ngay.addActionListener(e->veBang());
        trangThai.addActionListener(e->veBang());loai.addActionListener(e->veBang());
        tim.addActionListener(e->veBang());sdt.addActionListener(e->veBang());
        TimSDTGUI.khiNhap(sdt,this::veBang);
        xoa.addActionListener(e->{
            datLoc=true;sdt.setText("");ngay.setNgay(null);trangThai.setSelectedIndex(0);loai.setSelectedIndex(0);
            datLoc=false;veBang();
        });
        hien(danhSach,"Thu ngân");
    }

    private void taiDanhSach() {
        TacVuGUI.chay(this,bao,bus::danhSachThu,rows->{
            ds=rows;
            BigDecimal cho=ds.stream().filter(x->!x.daThu()&&!x.choGia())
                    .map(KhoanTheoPhieu::tong).reduce(BigDecimal.ZERO,BigDecimal::add);
            long chuaGia=ds.stream().filter(KhoanTheoPhieu::choGia).count();
            tongQuan.setText("Đã xác định chờ thu: "+ThoiGian.tien(cho)+"   ·   Chờ chốt giá: "+chuaGia+" lượt");
            veBang();hien(danhSach,"Thu ngân");
        });
    }

    private void veBang() {
        if(datLoc)return;
        String so=sdt.getText().trim();
        String tt=(String)trangThai.getSelectedItem();
        int tab=nhom.getSelectedIndex(), lk=loai.getSelectedIndex();
        hienThi=ds.stream().filter(x->x.daThu()==(tab==3))
                .filter(x->(tab!=1||!x.theoDot())&&(tab!=2||x.theoDot()))
                .filter(x->(lk!=1||!x.theoDot())&&(lk!=2||x.theoDot()))
                .filter(x->ngay.getNgay()==null||ngay.getNgay().equals(x.phieu().getNgayKham()))
                .filter(x->Objects.equals(tt,"Tất cả")||x.trangThai().equals(tt))
                .filter(x->TimSDTGUI.khop(x.phieu().getBenhNhan().getSoDienThoai(),so)).toList();
        model.setRowCount(0);
        for(var x:hienThi)
            model.addRow(new Object[]{x.phieu().getMaPhieuKham(),x.phieu().getBenhNhan().getHoTen(),
                    x.phieu().getBenhNhan().getSoDienThoai(),x.phieu().getNgayKham().format(NGAY),x.loai(),
                    x.tenGoi()==null?"—":x.tenGoi()+(x.tenDot()==null?"":" · "+x.tenDot()),
                    x.choGia()?"Chưa xác định":ThoiGian.tien(x.tong()),x.trangThai()});
        bangLayout.show(vungBang,model.getRowCount()==0?"RONG":"BANG");
        xem.setEnabled(false);
        bao.setText(" ");
    }

    private void moChiTiet(String maPhieu) {
        TacVuGUI.chay(this,bao,()->bus.chiTietThu(maPhieu),this::dienChiTiet);
    }

    private void dienChiTiet(ChiTietThu c) {
        var q=c.khoan();
        var p=q.phieu();
        JPanel content=new JPanel(new BorderLayout(0,12));
        JPanel quayLai = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        quayLai.setOpaque(false);
        quayLai.add(nut("Danh sách khoản thu",false,this::taiDanhSach));
        content.add(quayLai,BorderLayout.NORTH);

        JPanel trai=GiaoDienChung.doc(), phai=GiaoDienChung.doc();
        GiaoDienChung.them(trai,taoThongTinLuot(q));
        if(c.goi()!=null) GiaoDienChung.them(trai,taoTienDo(c.goi()));

        JPanel tien = taoChiTietHoaDon(q);
        if(q.choGia()) {
            them(tien,"Chốt giá phác đồ để lập một hóa đơn cho cả khoản theo đợt và khoản ngoài gói.");
            tien.add(nut("Chốt giá & phân bổ",true,()->moGia(p.getBenhNhan().getSoDienThoai(),p.getMaPhieuKham())));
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
        GiaoDienChung.them(phai,card("Chi tiết hóa đơn",tien));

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
        cot.gridx=0;cot.weightx=0.42;cot.insets=new Insets(0,0,0,14);
        grid.add(trai,cot);
        cot.gridx=1;cot.weightx=0.58;cot.insets=new Insets(0,0,0,0);
        grid.add(phai,cot);
        JScrollPane scroll=new JScrollPane(grid);scroll.setBorder(null);
        scroll.getViewport().setBackground(GiaoDienChung.NEN);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        content.add(scroll,BorderLayout.CENTER);
        hien(content,"Chi tiết khoản thu");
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
        JPanel cap = new JPanel(new GridBagLayout());
        cap.setOpaque(false);
        String[][] thongTin = {
            {"Mã bệnh nhân",b.getMaBN()}, {"Số điện thoại",b.getSoDienThoai()},
            {"Phiếu khám",p.getMaPhieuKham()}, {"Ngày khám",p.getNgayKham().format(NGAY)},
            {"Nha sĩ",p.getNhaSi().getHoTen()}, {"Chẩn đoán",p.getChanDoan()},
            {"Mã hóa đơn",h==null?null:h.getMaHD()}
        };
        for (String[] dong : thongTin) themThongTin(cap,dong[0],dong[1]);
        if (h!=null && h.getNhanVienLap()!=null) {
            var leTan = h.getNhanVienLap();
            themThongTin(cap,"Lễ tân",leTan.getHoTen()+" ("+leTan.getMaNV()+")");
        }
        GiaoDienChung.them(than,cap);
        return card(dau,than);
    }

    private static void themThongTin(JPanel cap,String ten,String giaTri) {
        var c = new GridBagConstraints();
        c.gridx=0;c.gridy=cap.getComponentCount()/2;
        c.anchor=GridBagConstraints.NORTHWEST;
        c.insets=new Insets(4,0,4,16);
        JLabel nhan = GiaoDienChung.chu(ten,13,false);
        nhan.setForeground(GiaoDienChung.PHU);
        cap.add(nhan,c);
        c.gridx=1;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.insets=new Insets(4,0,4,0);
        cap.add(GiaoDienChung.chu(html(giaTri==null || giaTri.isBlank()?"—":giaTri),13,false),c);
    }

    private static JPanel taoChiTietHoaDon(KhoanTheoPhieu q) {
        JPanel tien = GiaoDienChung.doc();
        var cot = model("Khoản thu / Dịch vụ","SL","Đơn giá","Thành tiền");
        for (var d : q.dongTien()) {
            String nguon = d.viTri()==null || d.viTri().isBlank()?d.nguon():d.nguon()+" · "+d.viTri();
            cot.addRow(new Object[]{"<html><b>"+thoatHtml(d.ten())+"</b><br><font color='#64748B'>"
                    +thoatHtml(nguon)+"</font></html>", d.soLuong(), tien(d.donGia()), tien(d.thanhTien())});
        }
        JTable bang = new JTable(cot);
        PhongCachLichHen.bang(bang,false);
        bang.setRowHeight(48);
        bang.setRowSelectionAllowed(false);
        int[] doRong = {250,48,110,116};
        var renderNhan = bang.getTableHeader().getDefaultRenderer();
        for (int i=0;i<doRong.length;i++) {
            var column = bang.getColumnModel().getColumn(i);
            column.setPreferredWidth(doRong[i]);
            final int canLe = i==0?SwingConstants.LEFT:i==1?SwingConstants.CENTER:SwingConstants.RIGHT;
            column.setHeaderRenderer((table,value,selected,focus,row,col) -> {
                JLabel lbl=(JLabel)renderNhan.getTableCellRendererComponent(table,value,selected,focus,row,col);
                lbl.setHorizontalAlignment(canLe);
                return lbl;
            });
            var renderDong = new DefaultTableCellRenderer();
            renderDong.setHorizontalAlignment(canLe);
            renderDong.setBorder(BorderFactory.createEmptyBorder(0,12,0,12));
            if(i==3) renderDong.setFont(bang.getFont().deriveFont(Font.BOLD));
            column.setCellRenderer(renderDong);
        }
        bang.getColumnModel().getColumn(1).setMaxWidth(52);
        JPanel bangVaTieuDe = new JPanel(new BorderLayout());
        bangVaTieuDe.setOpaque(false);
        bangVaTieuDe.add(bang.getTableHeader(),BorderLayout.NORTH);
        bangVaTieuDe.add(bang,BorderLayout.CENTER);
        GiaoDienChung.them(tien,bangVaTieuDe);
        if(q.dongTien().isEmpty())them(tien,"Chưa có dòng đủ điều kiện lập hóa đơn.");

        JPanel tong = new JPanel(new BorderLayout(12,0));
        tong.setBackground(Color.decode("#EAF4F5"));
        tong.setBorder(BorderFactory.createEmptyBorder(12,14,12,14));
        tong.add(GiaoDienChung.chu(q.daThu()?"Đã thu lần này":"Cần thu lần này",14,true),BorderLayout.CENTER);
        tong.add(GiaoDienChung.chu(q.choGia()?"Chờ chốt giá":tien(q.tong()),21,true),BorderLayout.EAST);
        GiaoDienChung.them(tien,tong);
        return tien;
    }

    private JPanel taoTienDo(iuh.se.nhom19.bus.TaiChinhKeHoachBUS.ChiTietGoi g) {
        JPanel noi=GiaoDienChung.doc();
        var so=g.tong();
        GiaoDienChung.them(noi,GiaoDienChung.chu(so.ten(),16,true));
        them(noi,"Giá đã xác nhận: "+tien(so.giaThoaThuan())+" · Đã thu theo phác đồ: "+tien(so.daThu()));
        them(noi,"Số dư toàn phác đồ: "+tien(so.conLai())+" · Đến hạn: "+tien(g.denHan()));
        for(var d:g.cacDot())them(noi,d.ten()+" · "+d.trangThai()+" · "+tien(d.soTien()));
        return card("Tiến độ thanh toán phác đồ",noi);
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
                    dienChiTiet(x);thongBao("Đã thanh toán "+ma+".",false);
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
        var d=new JDialog(SwingUtilities.getWindowAncestor(this),"Giá & phân bổ phác đồ",Dialog.ModalityType.DOCUMENT_MODAL);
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
