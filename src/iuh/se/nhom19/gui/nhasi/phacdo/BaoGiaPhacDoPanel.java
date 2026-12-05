package iuh.se.nhom19.gui.nhasi.phacdo;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import iuh.se.nhom19.bus.phacdo.KeHoachDieuTriBUS;
import iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DonViDieuTri;
import iuh.se.nhom19.entity.phacdo.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.entity.phacdo.SoDuKeHoach;
import iuh.se.nhom19.gui.common.components.BoChonPhamViRang;
import iuh.se.nhom19.gui.common.components.TimSDTGUI;
import iuh.se.nhom19.gui.common.navigation.KhungChinhGUI;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.utils.format.DinhDangTienNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public final class BaoGiaPhacDoPanel extends JPanel {
    private static final String[] BUOC={"Thông tin chung","Đợt & buổi","Xác nhận"};
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final KeHoachDieuTri cu;
    private final List<DichVu> danhMuc;
    private final List<TinhTrangRang> ghiNhan;
    private final boolean phatSinh;
    private final boolean chinhSua;
    private final boolean chinhSuaDaXacNhan;
    private boolean choSuaDichVuDaChot;
    private Set<String> dongDuocSua=Set.of();
    private SoDuKeHoach soDuDaChot;
    private List<DonViDieuTri> donViDaChot=List.of();
    private final List<KeHoachDieuTriBUS.DichVuChinhSua> doiDichVu=new ArrayList<>();
    private final String benhNhan,maPhieu,nhaSi;
    private final LocalDate ngayKham;
    private final List<DotEditor> cacDot=new ArrayList<>();
    private final JTextField ten=new JTextField();
    private final JTextArea chanDoan=new JTextArea(3,24),mucTieu=new JTextArea(3,24);
    private final JLabel nhanDienDocLap=GiaoDienChung.chu(" ",12,false);
    private final JLabel demDot=GiaoDienChung.chu("Các đợt điều trị",14,true);
    private final JRadioButton hienTai=new JRadioButton("Bắt đầu trong lần khám hiện tại"),
            lanSau=new JRadioButton("Bắt đầu vào lần khám tiếp theo");
    private final JPanel cards=new JPanel(new CardLayout()), vungDot=new JPanel(new BorderLayout(15,0)),
            danhSachDot=GiaoDienChung.doc(), chiTietDot=GiaoDienChung.doc(),tongHop=GiaoDienChung.doc();
    private final JScrollPane cuonDot=PhongCachLichHen.cuonDoc(danhSachDot),cuonChiTietDot=PhongCachLichHen.cuonDoc(chiTietDot),
            cuonTongHop=PhongCachLichHen.cuonDoc(tongHop);
    private final JButton themDot=PhongCachLichHen.nut("+ Thêm đợt",false);
    private final JLabel[] tienTrinh=new JLabel[3], soBuoc=new JLabel[3];
    private final JPanel[] noiBuoc=new JPanel[2];
    private final JPanel thanhBuoc=new JPanel(new FlowLayout(FlowLayout.CENTER,7,0));
    private final JLabel bao=PhongCachLamSang.vanBan(" ",13,false),thongKe=PhongCachLamSang.vanBan(" ",12,true),
            loiThongTin=PhongCachLamSang.vanBan(" ",13,false);
    private int soThayDoi;
    private boolean moKeHoachSauSua, dangKiemTra;
    private final JLabel tenEditor=PhongCachLamSang.vanBan("",12,false);
    private final JLabel tieuDeEditor=GiaoDienChung.chu("Chỉnh sửa phác đồ",19,true);
    private final JButton suaThongTinChung=PhongCachLichHen.nutGon("Sửa thông tin chung",false);
    private JPanel thongTinEditor;
    private ThongTinChung thongTinTruocKhiSua;
    private record ThongTinChung(String ten,String chanDoan,String mucTieu,boolean hienTai) {}
    private final JButton huy=PhongCachLichHen.nut("Hủy",false), quayLai=PhongCachLichHen.nut("Quay lại",false),
            nhap=PhongCachLichHen.nut("Lưu nháp",false), tiep=PhongCachLichHen.nut("Tiếp theo",true),
            gui=PhongCachLichHen.nut("Xác nhận phác đồ",true);
    private String maHoaDonTong;
    private boolean thuTheoHoaDonTong = true;
    private final JTextField lyDoHoaDon = new JTextField(24);
    private DotEditor dotDangMo;
    private int buoc;
    private boolean dangKhoiTao=true,dangDatTen,tenThuCong,daSua;
    private Consumer<Boolean> khiLuu;
    private Runnable khiDong;
    private List<ChiTietPhieuKham> giaNguon=List.of();
    private DongBaoGiaDieuTri phamViNguon;
    private final JLabel nhanDichVuNguon=GiaoDienChung.chu(" ",13,false);

    public BaoGiaPhacDoPanel(KeHoachDieuTri cu,List<DichVu> danhMuc,List<TinhTrangRang> ghiNhan,
                      String nhaSi,boolean phatSinh,String benhNhan,String maPhieu,LocalDate ngayKham,String chanDoanHienTai){
        this.cu=cu==null?null:new KeHoachDieuTri(cu);
        cu=this.cu;
        this.danhMuc=danhMuc;this.ghiNhan=ghiNhan;this.nhaSi=nhaSi;this.phatSinh=phatSinh;
        chinhSua=cu!=null&&!phatSinh;
        chinhSuaDaXacNhan=chinhSua&&cu.getTrangThai()==iuh.se.nhom19.entity.enums.TrangThaiKeHoach.DANG_THUC_HIEN;
        this.benhNhan=benhNhan;this.maPhieu=maPhieu;this.ngayKham=ngayKham;
        setLayout(new BorderLayout(0,8));setBackground(GiaoDienChung.NEN);
        setBorder(BorderFactory.createEmptyBorder(5,8,4,8));
        bao.setForeground(GiaoDienChung.DO);
        loiThongTin.setForeground(GiaoDienChung.DO);loiThongTin.setVisible(false);
        var bat=new ButtonGroup();bat.add(hienTai);bat.add(lanSau);lanSau.setSelected(true);
        for(var o:List.of(chanDoan,mucTieu)){
            o.setLineWrap(true);o.setWrapStyleWord(true);
            o.setFont(GiaoDienChung.chu(" ",13,false).getFont());
        }
        if(cu!=null&&!phatSinh){
            ten.setText(cu.getTen());tenThuCong=true;
            mucTieu.setText(cu.getMucTieu());
            hienTai.setSelected(cu.getCacDot().stream().flatMap(d->d.getCacBuoi().stream()).anyMatch(BuoiDieuTri::ganPhieuKhoiTao));
            if(!hienTai.isSelected())lanSau.setSelected(true);
            for(var d:cu.getCacDot())cacDot.add(new DotEditor(d));
        }
        chanDoan.setText(cu!=null&&!phatSinh?cu.getChanDoanLienQuan():chanDoanHienTai);
        if(cacDot.isEmpty())cacDot.add(new DotEditor(null));
        dotDangMo=cacDot.getFirst();

        if(chinhSua)add(taoHeaderEditor(),BorderLayout.NORTH);
        else add(taoHeader(),BorderLayout.NORTH);

        cards.setOpaque(false);
        if(!chinhSua)cards.add(PhongCachLichHen.cuonDoc(thongTin()),"0");

        themDot.addActionListener(e->{
            ghiViTriDot();
            dotDangMo=new DotEditor(null);cacDot.add(dotDangMo);
            dotDangMo.moThongTin(true);dienDot();daDoi();
            SwingUtilities.invokeLater(()->{
                cuonDot.getVerticalScrollBar().setValue(cuonDot.getVerticalScrollBar().getMaximum());
                cuonChiTietDot.getVerticalScrollBar().setValue(0);
                dotDangMo.tenDotNhap.requestFocusInWindow();
            });
        });
        nhanDichVuNguon.setVisible(false);
        var cotTrai=PhongCachLamSang.the(9);
        cotTrai.add(demDot,BorderLayout.NORTH);cotTrai.add(cuonDot);
        var cotPhai=PhongCachLamSang.the(10);cotPhai.add(cuonChiTietDot);
        vungDot.setOpaque(false);
        vungDot.add(PhongCachLamSang.cot(new Component[]{cotTrai,cotPhai},new double[]{.23,.77},9,true));
        cuonDot.getViewport().addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override public void componentResized(java.awt.event.ComponentEvent e){capNhatTheDot();}
        });
        cards.add(vungDot,"1");cards.add(cuonTongHop,"2");
        add(cards,BorderLayout.CENTER);

        var footer=new JPanel(new BorderLayout(12,0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,GiaoDienChung.VIEN),
                BorderFactory.createEmptyBorder(6,0,4,0)));
        footer.add(bao,BorderLayout.NORTH);
        bao.setVisible(false);bao.addPropertyChangeListener("text",e->bao.setVisible(!bao.getText().isBlank()));
        footer.add(thongKe,BorderLayout.CENTER);
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));nut.setOpaque(false);
        if(chinhSua){
            quayLai.setText("Tiếp tục chỉnh sửa");
            tiep.setText("Kiểm tra & lưu thay đổi");
            gui.setText("Xác nhận lưu");
            for(var b:List.of(quayLai,tiep,gui)){
                b.setPreferredSize(null);
                b.setMinimumSize(null);
                b.setMaximumSize(null);
            }
        }
        for(var b:List.of(huy,nhap,quayLai,tiep,gui)){
            var co=b.getPreferredSize();
            b.setPreferredSize(new Dimension(co.width,34));
            nut.add(b);
        }
        footer.add(nut,BorderLayout.EAST);add(footer,BorderLayout.SOUTH);

        quayLai.addActionListener(e->{
            if(chinhSua)hienEditor(false);else hienBuoc(buoc-1);
        });
        tiep.addActionListener(e->{
            try{
                if(chinhSua){
                    ghiViTriDot();
                    dienTongHop(docForm());
                    hienEditor(true);
                }else{
                    kiemTraThongTin();
                    if(buoc==1)dienTongHop(docForm());
                    hienBuoc(buoc+1);
                }
            }catch(IllegalArgumentException loi){bao.setText(loi.getMessage());}
        });
        nhap.addActionListener(e->{if(khiLuu!=null)khiLuu.accept(false);});
        gui.addActionListener(e->{if(khiLuu!=null)khiLuu.accept(!chinhSua||chinhSuaDaXacNhan);});
        huy.addActionListener(e->{if(khiDong!=null)khiDong.run();});
        TimSDTGUI.khiNhap(ten,()->{
            if(dangDatTen)return;
            if(thongTinTruocKhiSua==null){tenThuCong=true;daDoi();}
            else capNhatFooter();
        });
        var thayVanBan=new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){doiThongTinChung();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){doiThongTinChung();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){doiThongTinChung();}
        };
        chanDoan.getDocument().addDocumentListener(thayVanBan);
        mucTieu.getDocument().addDocumentListener(thayVanBan);
        dienDot();
        dangKhoiTao=false;
        if(chinhSua)hienEditor(false);else hienBuoc(0);
    }

    private JPanel taoHeaderEditor(){
        var dau=new JPanel(new BorderLayout(0,6));dau.setOpaque(false);
        var the=PhongCachLamSang.the(5);
        var quay=PhacDoPanel.nutQuayLai("Quay lại chi tiết phác đồ",()->{
            if(dangKiemTra)hienEditor(false);else if(khiDong!=null)khiDong.run();
        });
        var de=GiaoDienChung.doc();
        tenEditor.setForeground(PhongCachLamSang.PHU);
        de.add(tieuDeEditor);de.add(tenEditor);
        var trai=new JPanel(new BorderLayout(5,0));trai.setOpaque(false);
        trai.add(quay,BorderLayout.WEST);trai.add(de);
        the.add(canh(trai,suaThongTinChung));
        dau.add(the,BorderLayout.NORTH);
        thongTinEditor=thongTin();
        thongTinEditor.setVisible(false);
        dau.add(thongTinEditor);
        suaThongTinChung.addActionListener(e->{
            if(thongTinTruocKhiSua==null){
                thongTinTruocKhiSua=docThongTinChung();
                thongTinEditor.setVisible(true);
                suaThongTinChung.setText("Thu gọn");
                ten.requestFocusInWindow();
                dau.revalidate();
            }else if(!chuaApDungThongTin()||xacNhanBoThayDoi("Bỏ nội dung thông tin chung chưa áp dụng?")){
                dongThongTinChung(false);
            }
        });
        return dau;
    }

    private void doiThongTinChung(){
        if(thongTinTruocKhiSua==null)daDoi();else capNhatFooter();
    }

    private ThongTinChung docThongTinChung(){
        return new ThongTinChung(ten.getText(),chanDoan.getText(),mucTieu.getText(),hienTai.isSelected());
    }

    private boolean chuaApDungThongTin(){
        return thongTinTruocKhiSua!=null&&!thongTinTruocKhiSua.equals(docThongTinChung());
    }

    private void dongThongTinChung(boolean apDung){
        boolean daDoi=chuaApDungThongTin();
        if(apDung){
            try{kiemTraThongTin();}
            catch(IllegalArgumentException loi){return;}
        }else if(daDoi){
            var truoc=thongTinTruocKhiSua;
            ten.setText(truoc.ten());chanDoan.setText(truoc.chanDoan());mucTieu.setText(truoc.mucTieu());
            (truoc.hienTai()?hienTai:lanSau).setSelected(true);
        }
        thongTinTruocKhiSua=null;
        thongTinEditor.setVisible(false);
        loiThongTin.setVisible(false);
        suaThongTinChung.setText("Sửa thông tin chung");
        if(apDung&&daDoi){capNhatPhieuHienTai();daDoi();}
        else capNhatFooter();
        revalidate();repaint();
    }

    private void hienEditor(boolean xacNhan){
        dangKiemTra=xacNhan;buoc=xacNhan?2:1;bao.setText(" ");
        tieuDeEditor.setText(xacNhan?"Xác nhận chỉnh sửa phác đồ":"Chỉnh sửa phác đồ");
        suaThongTinChung.setVisible(!xacNhan);
        thongTinEditor.setVisible(!xacNhan&&thongTinTruocKhiSua!=null);
        ((CardLayout)cards.getLayout()).show(cards,xacNhan?"2":"1");
        huy.setVisible(!xacNhan);tiep.setVisible(!xacNhan);nhap.setVisible(false);
        quayLai.setVisible(xacNhan);gui.setVisible(xacNhan);
        quayLai.setText("Tiếp tục chỉnh sửa");
        tiep.setText("Kiểm tra & lưu thay đổi");
        if(xacNhan){
            SwingUtilities.invokeLater(()->cuonTongHop.getVerticalScrollBar().setValue(0));
        }else{
            var d=dotDangMo;
            SwingUtilities.invokeLater(()->{
                if(!dangKiemTra&&dotDangMo==d)cuonChiTietDot.getVerticalScrollBar().setValue(d.viTriCuon);
            });
        }
        capNhatFooter();
    }

    void chonDotTuChiTiet(String maDot){
        if(maDot==null)return;
        cacDot.stream().filter(d->d.cu!=null&&maDot.equals(d.cu.getMaDot())).findFirst().ifPresent(this::chonDot);
    }

    int viTriDotDangChon(){return cacDot.indexOf(dotDangMo);}

    private JPanel taoHeader(){
        var dau=PhongCachLamSang.the(6);
        var quay=PhacDoPanel.nutQuayLai("Thoát wizard phác đồ",()->{if(khiDong!=null)khiDong.run();});
        var tieuDe=GiaoDienChung.chu(phatSinh?"Bổ sung điều trị":"Tạo phác đồ mới",20,true);
        var trai=new JPanel(new BorderLayout(5,0));trai.setOpaque(false);
        trai.add(quay,BorderLayout.WEST);trai.add(tieuDe);
        thanhBuoc.setOpaque(false);
        for(int i=0;i<tienTrinh.length;i++){
            if(i>0){
                var vach=new JPanel();vach.setPreferredSize(new Dimension(14,1));noiBuoc[i-1]=vach;thanhBuoc.add(vach);
            }
            var vong=new JLabel(Integer.toString(i+1),SwingConstants.CENTER){
                @Override protected void paintComponent(Graphics g){
                    var h=(Graphics2D)g.create();
                    h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    h.setColor(getBackground());h.fillOval(0,0,getWidth(),getHeight());h.dispose();
                    super.paintComponent(g);
                }
            };
            vong.setPreferredSize(new Dimension(24,24));
            vong.setFont(GiaoDienChung.chu(" ",12,true).getFont());soBuoc[i]=vong;
            var tenBuoc=GiaoDienChung.chu(BUOC[i],12,true);tienTrinh[i]=tenBuoc;
            var muc=new JPanel(new BorderLayout(5,0));muc.setOpaque(false);muc.add(vong,BorderLayout.WEST);muc.add(tenBuoc);
            muc.setToolTipText(BUOC[i]);thanhBuoc.add(muc);
        }
        var info=new JButton(BieuTuongMenu.GIOI_THIEU);
        info.setPreferredSize(new Dimension(32,32));
        info.putClientProperty("JButton.buttonType","borderless");
        String huongDan="Nhập thông tin, phân bổ dịch vụ theo buổi và xem lại kế hoạch trước khi xác nhận.";
        info.setToolTipText(PhongCachLamSang.html(huongDan));
        info.getAccessibleContext().setAccessibleName("Trợ giúp lập phác đồ");
        info.addActionListener(e->{
            var chu=SwingUtilities.getWindowAncestor(this);
            for(var w=chu;w!=null;w=w.getOwner())if(w instanceof JFrame f&&f.getContentPane() instanceof KhungChinhGUI k){
                k.moTroGiup(chu,"plan");return;
            }
            JOptionPane.showMessageDialog(this,huongDan,"Trợ giúp phác đồ",JOptionPane.INFORMATION_MESSAGE);
        });
        var hang=new JPanel(new BorderLayout(8,0));hang.setOpaque(false);
        hang.setMinimumSize(new Dimension(0,36));
        hang.add(trai,BorderLayout.WEST);hang.add(thanhBuoc);hang.add(info,BorderLayout.EAST);
        hang.addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override public void componentResized(java.awt.event.ComponentEvent e){
                capNhatNhanBuoc();
            }
        });
        dau.add(hang);
        nhanDienDocLap.setText(benhNhan+" · Phiếu "+maPhieu);
        nhanDienDocLap.setForeground(PhongCachLamSang.PHU);
        dau.add(nhanDienDocLap,BorderLayout.SOUTH);
        return dau;
    }

    void namTrongTab(java.util.function.Consumer<BuoiDieuTri> xemPhieu){
        nhanDienDocLap.setVisible(false);
        for(var d:cacDot)d.buoi.khiXemPhieu(xemPhieu);
    }

    private JPanel thongTin(){
        var p=GiaoDienChung.doc();
        var bacSi=new JTextField(cu!=null&&!phatSinh&&cu.getMaNhaSiLap()!=null&&!cu.getMaNhaSiLap().isBlank()
                ?nhaSi+" · "+cu.getMaNhaSiLap():nhaSi);
        bacSi.setEditable(false);
        var nguoiPhuTrach=PhongCachLichHen.oNhap("Nha sĩ phụ trách",bacSi);
        if(!phatSinh){
            ten.putClientProperty("JTextField.placeholderText","Tự gợi ý khi thêm dịch vụ");
            GiaoDienChung.them(p,PhongCachLamSang.cot(new Component[]{PhongCachLichHen.oNhap("Tên phác đồ *",ten),
                    nguoiPhuTrach},new double[]{.65,.35},12,true));
            GiaoDienChung.them(p,PhongCachLamSang.cot(new Component[]{oVanBan("Chẩn đoán liên quan",chanDoan),
                    oVanBan("Mục tiêu điều trị hoặc ghi chú",mucTieu)},new double[]{.5,.5},12,true));
            GiaoDienChung.them(p,loiThongTin);
        }else{
            GiaoDienChung.them(p,nguoiPhuTrach);
            GiaoDienChung.them(p,oVanBan("Lý do bổ sung",mucTieu));
        }
        if(!phatSinh&&!chinhSuaDaXacNhan){
            GiaoDienChung.them(p,GiaoDienChung.chu("Thời điểm bắt đầu điều trị",15,true));
            var nay=theBatDau(hienTai,"Liên kết buổi đầu với phiếu khám hiện tại.");
            var sau=theBatDau(lanSau,"Có thể bổ sung ngày dự kiến cho buổi đầu.");
            GiaoDienChung.them(p,PhongCachLamSang.cot(new Component[]{nay,sau},new double[]{.5,.5},10,true));
            var doiBatDau=(java.awt.event.ActionListener)e->{
                if(thongTinTruocKhiSua==null){capNhatPhieuHienTai();daDoi();}
                else capNhatFooter();
            };
            hienTai.addActionListener(doiBatDau);lanSau.addActionListener(doiBatDau);
        }
        var card=PhongCachLamSang.the(chinhSua?9:12);card.add(p);
        if(chinhSua){
            var huyNhap=PhongCachLichHen.nutGon("Hủy thay đổi",false);
            huyNhap.addActionListener(e->dongThongTinChung(false));
            var apDung=PhongCachLichHen.nutGon("Áp dụng thông tin chung",true);
            apDung.addActionListener(e->dongThongTinChung(true));
            PhongCachLamSang.themSat(p,GiaoDienChung.hang(huyNhap,apDung));
            return card;
        }
        var cot=new JPanel(new BorderLayout()){
            @Override public Dimension getMaximumSize(){return new Dimension(1180,getPreferredSize().height);}
        };
        cot.setOpaque(false);cot.add(card);cot.setAlignmentX(CENTER_ALIGNMENT);
        var form=GiaoDienChung.doc();form.add(cot);
        return form;
    }

    private JPanel oVanBan(String ten,JTextArea o){
        var p=new JPanel(new BorderLayout(0,6));p.setOpaque(false);
        var nhan=GiaoDienChung.nhanNhap(ten,13);nhan.setLabelFor(o);p.add(nhan,BorderLayout.NORTH);
        o.setMargin(new Insets(7,8,7,8));
        if(chinhSua)o.setRows(2);
        var cuon=new JScrollPane(o,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.setPreferredSize(new Dimension(0,chinhSua?62:88));p.add(cuon);
        return p;
    }

    private static JPanel theBatDau(JRadioButton nut,String moTa){
        var p=PhongCachLamSang.the(8);
        nut.setOpaque(false);p.add(nut,BorderLayout.NORTH);
        var nhan=PhongCachLamSang.vanBan(moTa,12,false);nhan.setForeground(PhongCachLamSang.PHU);p.add(nhan);
        Runnable mau=()->{
            p.setBackground(nut.isSelected()?PhongCachLamSang.XANH_NHAT:Color.WHITE);
            p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                    nut.isSelected()?PhongCachLamSang.XANH:PhongCachLamSang.VIEN,1,true),
                    BorderFactory.createEmptyBorder(7,7,7,7)));
        };
        nut.addItemListener(e->mau.run());mau.run();
        return p;
    }

    void khiLuu(Consumer<Boolean> ghi,Runnable dong){khiLuu=ghi;khiDong=dong;}

    public void dienTuDichVu(DongBaoGiaDieuTri dong,String ghiChu,boolean daLam,List<ChiTietPhieuKham> nguon){
        giaNguon=List.copyOf(nguon);
        phamViNguon=dong;
        GiaoDienChung.dienThongTin(nhanDichVuNguon,"Dịch vụ nguồn · "+dong.ten()
                +(dong.hienThiPhamVi()==null?"":" · "+dong.hienThiPhamVi())+" · "+hienTien(dong.thanhTien()));
        nhanDichVuNguon.setVisible(true);
        dangKhoiTao=true;
        try{
            var dot=cacDot.getFirst();
            dot.dong.add(dong.giuGiaDaGhi(giaNguon));
            dot.tenDot.setText(dong.ten());
            mucTieu.setText(ghiChu);
            if(daLam)hienTai.setSelected(true);
            dot.dienDong();dienDot();
            dot.buoi.dienDichVuNguon(dong);
        }finally{dangKhoiTao=false;}
        capNhatFooter();
    }

    void napGiaNguon(List<ChiTietPhieuKham> nguon){
        if(nguon.isEmpty())return;
        giaNguon=List.copyOf(nguon);
        for(var dot:cacDot){
            dot.dong.replaceAll(dong->dong.giuGiaDaGhi(giaNguon));
            dot.dienDong();
        }
        capNhatFooter();
    }
    JLabel thongBao(){return bao;}

    void choCapNhatDichVu(Set<String> duocSua,SoDuKeHoach soDu,boolean theoDichVu){
        choCapNhatDichVu(duocSua,soDu,theoDichVu,true,List.of());
    }

    void choCapNhatDichVu(Set<String> duocSua,SoDuKeHoach soDu,boolean theoDichVu,boolean phieuDangKham,List<DonViDieuTri> donVi){
        if(!chinhSuaDaXacNhan)return;
        soDuDaChot=soDu;donViDaChot=List.copyOf(donVi);
        choSuaDichVuDaChot=theoDichVu&&phieuDangKham;dongDuocSua=choSuaDichVuDaChot?duocSua:Set.of();
        for(var d:cacDot)if(d.cu!=null){
            d.moBaoGia.setVisible(false);d.dsBaoGia.setVisible(false);
            d.buoi.khoaDot(!d.dotConHieuLuc());
            d.buoi.choThemBuoi(theoDichVu&&d.dotConHieuLuc());
            d.buoi.dienDichVuTungBuoi(d::dichVuTungBuoi);
        }
        dienDot();
    }

    List<KeHoachDieuTriBUS.DichVuChinhSua> thayDoiDichVu(){return List.copyOf(doiDichVu);}

    private DongBaoGiaDieuTri dongCu(KeHoachDieuTriBUS.DichVuChinhSua doi){
        return cu.getCacDot().stream().filter(d->d.getCacBuoi().stream().anyMatch(b->doi.maBuoi().equals(b.maBuoi())))
                .flatMap(d->d.getBaoGia().stream()).filter(r->r.maDV().equals(doi.maDVCu())).findFirst().orElse(null);
    }

    private BigDecimal giaBo(){
        return tongTien(doiDichVu.stream().map(this::dongCu).filter(Objects::nonNull).toList());
    }

    private BigDecimal giaThem(){
        return tongTien(java.util.stream.Stream.concat(
                cacDot.stream().filter(d->d.cu==null).flatMap(d->d.dong.stream()),
                doiDichVu.stream().map(KeHoachDieuTriBUS.DichVuChinhSua::dong).filter(Objects::nonNull)).toList());
    }

    private BigDecimal chenhlechGia(){
        var them=giaThem();
        var bo=giaBo();
        return them==null||bo==null?null:them.subtract(bo);
    }

    private JPanel thongTinDieuChinh(){
        var truoc=giaBanDau();
        var sau=giaSauSua();
        var daThu=soDuDaChot==null?null:soDuDaChot.daThu();
        var chenhlech=sau==null||truoc==null?null:sau.subtract(truoc);
        var noi=GiaoDienChung.doc();
        var gia=new Component[]{oTien("Chi phí ban đầu",hienTien(truoc)),oTien("Chênh lệch",hienChenh(chenhlech)),
                oTien("Tổng sau chỉnh sửa",hienTien(sau)),oTien("Đã thanh toán",hienTien(daThu)),
                oTien("Còn phải trả",hienTien(sau==null||daThu==null?null:sau.subtract(daThu)))};
        GiaoDienChung.them(noi,PhongCachLamSang.cot(gia,new double[]{.20,.16,.24,.20,.20},8,true));
        if(maHoaDonTong!=null){
            var tao=GiaoDienChung.luoiThongTin(141);
            GiaoDienChung.dongThongTin(tao,"Hóa đơn liên quan",maHoaDonTong);
            if(coSuaGia()){
                var bo=giaBo();
                GiaoDienChung.dongThongTin(tao,"Dịch vụ bổ sung",hienChenh(giaThem()));
                GiaoDienChung.dongThongTin(tao,"Dịch vụ loại bỏ",hienChenh(bo==null?null:bo.negate()));
            }
            GiaoDienChung.them(noi,tao);
            if(coSuaGia())GiaoDienChung.them(noi,PhongCachLichHen.oNhap("Lý do điều chỉnh *",lyDoHoaDon));
        }
        return noi;
    }

    private BigDecimal giaBanDau(){
        if(soDuDaChot!=null&&soDuDaChot.giaThoaThuan()!=null)return soDuDaChot.giaThoaThuan();
        if(cu.getChiPhiDuKien()!=null)return cu.getChiPhiDuKien();
        return tongTien(cu.getCacDot().stream().flatMap(d->d.getBaoGia().stream()).toList());
    }

    private BigDecimal giaSauSua(){
        if(!chinhSuaDaXacNhan)return tongTien(cacDot.stream().flatMap(d->d.dong.stream()).toList());
        var dau=giaBanDau();var chenh=chenhlechGia();
        return dau==null||chenh==null?null:dau.add(chenh);
    }

    private static String hienChenh(BigDecimal x){
        return x==null?"Chưa xác định":(x.signum()>0?"+":x.signum()<0?"−":"")+hienTien(x.abs());
    }

    private static JPanel oTien(String nhan,String gia){
        var p=PhongCachLamSang.the(7);
        var noi=GiaoDienChung.doc();
        var ten=PhongCachLamSang.vanBan(nhan,12,false);ten.setForeground(GiaoDienChung.PHU);
        noi.add(ten);noi.add(PhongCachLamSang.vanBan(gia,15,true));p.add(noi);
        return p;
    }

    void napTaiChinh(TaiChinhKeHoachBUS.ChiTietGoi taiChinh){
        thuTheoHoaDonTong=taiChinh.thuTheoHoaDonTong();
        maHoaDonTong=taiChinh.hoaDon()==null?null:taiChinh.hoaDon().getMaHD();
    }
    String lyDoDieuChinhHoaDon(){return lyDoHoaDon.getText().strip();}

    private boolean coSuaGia(){
        return chinhSuaDaXacNhan&&(!doiDichVu.isEmpty()||cacDot.stream().anyMatch(d->d.cu==null));
    }

    boolean xacNhanBoSung(KeHoachDieuTri input){
        if(coSuaGia()){
            var chenhlech=chenhlechGia();
            if(chenhlech==null)throw new IllegalArgumentException("Kiểm tra đơn giá các dịch vụ trước khi lưu.");
            if(soDuDaChot!=null&&giaSauSua()!=null&&giaSauSua().compareTo(soDuDaChot.daThu())<0)
                throw new IllegalArgumentException("Tổng sau chỉnh sửa thấp hơn số tiền đã thanh toán.");
            if(maHoaDonTong!=null&&lyDoDieuChinhHoaDon().isBlank())
                throw new IllegalArgumentException("Nhập lý do điều chỉnh hóa đơn "+maHoaDonTong+".");
            return true;
        }
        if(!phatSinh)return true;
        var tien=tongTien(input.getCacDot().stream().flatMap(d->d.getBaoGia().stream()).toList());
        return PhacDoPanel.xacNhanDieuChinh(this,cu,tien);
    }
    boolean coBanNhap(){return daSua||chuaApDungThongTin()||cacDot.stream().anyMatch(DotEditor::chuaApDung);}

    private boolean xacNhanBoThayDoi(String thongBao){
        Object[] chon={"Tiếp tục chỉnh sửa","Bỏ thay đổi"};
        return JOptionPane.showOptionDialog(this,thongBao,"Xác nhận",JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,null,chon,chon[0])==1;
    }

    boolean coTheDong(){
        return !Boolean.TRUE.equals(getClientProperty("dangGhi"))
                &&(!coBanNhap()||xacNhanBoThayDoi("Phác đồ có thay đổi chưa được lưu. Bạn có muốn bỏ các thay đổi này không?"));
    }

    private void hienBuoc(int i){
        buoc=i;bao.setText(" ");
        ((CardLayout)cards.getLayout()).show(cards,Integer.toString(i));
        for(int k=0;k<tienTrinh.length;k++){
            var b=tienTrinh[k];var vong=soBuoc[k];
            vong.setText(k<i?"✓":Integer.toString(k+1));
            vong.setBackground(k<=i?PhongCachLamSang.XANH:PhongCachLamSang.CHIA);
            vong.setForeground(k<=i?Color.WHITE:PhongCachLamSang.PHU);
            b.setForeground(k<=i?PhongCachLamSang.XANH:PhongCachLamSang.PHU);
            b.getAccessibleContext().setAccessibleDescription(k==i?"Bước hiện tại":k<i?"Bước đã hoàn thành":"Bước tiếp theo");
            if(k<noiBuoc.length)noiBuoc[k].setBackground(k<i?PhongCachLamSang.XANH:PhongCachLamSang.CHIA);
        }
        capNhatNhanBuoc();
        huy.setVisible(true);quayLai.setVisible(i>0);tiep.setVisible(i<2);gui.setVisible(i==2);
        nhap.setVisible(!chinhSuaDaXacNhan&&(!phatSinh||i==2));
        capNhatFooter();
    }

    private void capNhatNhanBuoc(){
        int rong=thanhBuoc.getParent().getWidth();
        for(int i=0;i<tienTrinh.length;i++)tienTrinh[i].setVisible(rong==0||rong>=615||buoc==i);
        thanhBuoc.revalidate();
    }

    private void kiemTraThongTin(){
        if(phatSinh)return;
        if(chinhSua&&ten.getText().isBlank())throw loiChung(ten,"Nhập tên phác đồ.");
        int toiDa=chinhSuaDaXacNhan?150:200;
        if(ten.getText().strip().length()>toiDa)throw loiChung(ten,"Tên phác đồ tối đa "+toiDa+" ký tự.");
        if(chanDoan.getText().length()>2000||mucTieu.getText().length()>2000)
            throw loiChung(chanDoan.getText().length()>2000?chanDoan:mucTieu,"Chẩn đoán và mục tiêu tối đa 2.000 ký tự mỗi mục.");
    }

    private IllegalArgumentException loiChung(JComponent o,String loi){
        loiThongTin.setText(loi);loiThongTin.setVisible(true);
        o.putClientProperty("JComponent.outline","error");o.requestFocusInWindow();
        return new IllegalArgumentException(loi);
    }

    KeHoachDieuTri docForm(){
        if(chuaApDungThongTin())throw new IllegalArgumentException("Áp dụng hoặc hủy thay đổi thông tin chung trước khi kiểm tra.");
        kiemTraThongTin();
        var k=cu==null?new KeHoachDieuTri():new KeHoachDieuTri(cu);
        if(!phatSinh){
            k.setTen(ten.getText().strip());k.setChanDoanLienQuan(chanDoan.getText().strip());
        }
        k.setMucTieu(mucTieu.getText().strip());
        var ds=new ArrayList<DotDieuTri>();
        for(var ph:cacDot){
            int stt=ds.size()+1;
            if(ph.chuaApDung())throw new IllegalArgumentException("Đợt "+stt+": áp dụng hoặc hủy thông tin đợt đang chỉnh.");
            if(ph.dichVu.getSelectedItem()!=null)
                throw new IllegalArgumentException("Đợt "+stt+": thêm hoặc bỏ lựa chọn dịch vụ đang nhập.");
            if(ph.dong.isEmpty())throw new IllegalArgumentException("Đợt "+stt+" cần ít nhất một dịch vụ.");
            var d=ph.cu==null?new DotDieuTri():new DotDieuTri(ph.cu);
            d.setTen(ph.tenDot.getText().strip());d.setNoiDung(ph.noiDung.getText().strip());
            d.setBaoGia(ph.dong);d.setCacBuoi(ph.buoi.doc());
            if(!d.getCacBuoi().isEmpty()||ph.cu==null)d.setSoBuoiDuKien(d.getCacBuoi().size());
            ds.add(d);
        }
        if(phamViNguon!=null&&!phamViNguon.rang().isEmpty()){
            var daChia=ds.stream().flatMap(d->d.getBaoGia().stream()).filter(r->r.maDV().equals(phamViNguon.maDV()))
                    .flatMap(r->r.rang().stream()).collect(java.util.stream.Collectors.toSet());
            var con=new TreeSet<>(phamViNguon.rang());con.removeAll(daChia);
            if(!con.isEmpty())throw new IllegalArgumentException("Chưa phân bổ răng "+con+" của dịch vụ ban đầu.");
        }
        k.setCacDot(ds);
        if(!phatSinh&&!chinhSuaDaXacNhan){
            var cacNgay=ds.stream().flatMap(d->d.getCacBuoi().stream()).map(BuoiDieuTri::tuNgay)
                    .filter(Objects::nonNull).sorted().toList();
            k.setBatDau(hienTai.isSelected()?ThoiGian.homNay():cacNgay.isEmpty()?null:cacNgay.getFirst());
            k.setKetThuc(cacNgay.size()>1?cacNgay.getLast():null);
        }
        return k;
    }

    private void dienTongHop(KeHoachDieuTri k){
        tongHop.removeAll();
        if(chinhSua){
            dienTomTatThayDoi(k);
            cuonTongHop.getVerticalScrollBar().setValue(0);
            return;
        }
        var tt=GiaoDienChung.doc();
        String ten=Objects.toString(k.getTen(),"");
        GiaoDienChung.them(tt,GiaoDienChung.chu(ten.isBlank()?"Phác đồ điều trị":ten,19,true));
        var thongTin=GiaoDienChung.luoiThongTin(126);
        var thoiGian=GiaoDienChung.luoiThongTin(108);
        GiaoDienChung.dongThongTin(thongTin,"Nha sĩ phụ trách",nhaSi);
        if(!phatSinh){
            GiaoDienChung.dongThongTin(thongTin,"Chẩn đoán",k.getChanDoanLienQuan());
            if(k.getMucTieu()!=null&&!k.getMucTieu().isBlank())GiaoDienChung.dongThongTin(thongTin,"Mục tiêu",k.getMucTieu());
            GiaoDienChung.dongThongTin(thoiGian,"Bắt đầu",hienTai.isSelected()?"Trong lần khám hiện tại":"Vào lần khám tiếp theo");
        }
        String gia=coThieuGia()?"Chưa xác định đủ giá. Có thể lưu nháp."
                :coNgoaiLe()?"Lưu nháp để Quản lý duyệt giá ngoại lệ. Nha sĩ xác nhận sau khi giá được duyệt."
                :thuTheoHoaDonTong?"Lễ tân lập một hóa đơn phác đồ sau khi xác nhận chi phí."
                :"Thu dịch vụ đã hoàn thành qua phiếu khám.";
        long seChuyen=k.getCacDot().stream().flatMap(d->d.getCacBuoi().stream())
                .filter(b->!b.ganPhieuKhoiTao()&&b.tuNgay()!=null).count();
        GiaoDienChung.dongThongTin(thoiGian,"Lịch dự kiến",seChuyen==0?"Có thể bổ sung ngày dự kiến sau."
                :seChuyen+" buổi có ngày dự kiến sẽ chuyển lễ tân sau khi xác nhận.");
        GiaoDienChung.dongThongTin(thoiGian,"Khoản thu",gia);
        var tongQuan=new JPanel(new GridLayout(1,2,12,0));tongQuan.setOpaque(false);
        tongQuan.add(thongTin);tongQuan.add(thoiGian);
        GiaoDienChung.them(tt,tongQuan);
        if(!chinhSuaDaXacNhan&&coBuoiChuaDu())GiaoDienChung.them(tt,nhanDai(
                "Cần chọn nội dung từng buổi và phân bổ đầy đủ dịch vụ. Có thể lưu nháp."));
        var tatCaDichVu=k.getCacDot().stream().flatMap(d->d.getBaoGia().stream()).toList();
        int soBuoi=k.getCacDot().stream().mapToInt(d->d.getCacBuoi().size()).sum();
        int soPhut=cacDot.stream().mapToInt(d->d.buoi.tongPhut()).sum();
        GiaoDienChung.them(tt,PhongCachLamSang.vanBan(k.getCacDot().size()+" đợt · "+soBuoi+" buổi · "+soPhut
                +" phút · Dự toán "+hienTien(tongTien(tatCaDichVu)),14,true));
        GiaoDienChung.them(tongHop,the("Thông tin phác đồ",tt));
        GiaoDienChung.them(tongHop,tomTatCacDot(k));
        cuonTongHop.getVerticalScrollBar().setValue(0);
        tongHop.revalidate();tongHop.repaint();
    }

    private JComponent tomTatCacDot(KeHoachDieuTri k){
        var ds=GiaoDienChung.doc();
        int i=0;
        for(var d:k.getCacDot()){
            int stt=++i;
            var the=PhongCachLamSang.the(9);
            var noi=GiaoDienChung.doc();
            var giaDot=d.getChiPhiDuKien()!=null&&chinhSuaDaXacNhan?d.getChiPhiDuKien():tongTien(d.getBaoGia());
            var thayDoiDot=doiDichVu.stream()
                    .filter(x->d.getCacBuoi().stream().anyMatch(b->x.maBuoi().equals(b.maBuoi()))).toList();
            for(var doi:thayDoiDot){
                var cu=dongCu(doi);
                var a=cu==null?BigDecimal.ZERO:cu.thanhTien();
                var b=doi.dong()==null?BigDecimal.ZERO:doi.dong().thanhTien();
                giaDot=giaDot==null||a==null||b==null?null:giaDot.subtract(a).add(b);
            }
            var nhan=PhongCachLamSang.vanBan("Đợt "+stt+" — "+noiDung(d.getTen())+" · "+d.getCacBuoi().size()
                    +" buổi · "+hienTien(giaDot),14,true);
            if(d.getNoiDung()!=null&&!d.getNoiDung().isBlank())
                GiaoDienChung.them(noi,PhongCachLamSang.vanBan(d.getNoiDung(),13,false));
            if(!d.getBaoGia().isEmpty())GiaoDienChung.them(noi,PhongCachLamSang.vanBan("Dịch vụ của đợt",13,true));
            for(var dv:d.getBaoGia())if(thayDoiDot.stream().noneMatch(x->dv.maDV().equals(x.maDVCu())))
                GiaoDienChung.them(noi,canh(PhongCachLamSang.vanBan(dv.ten()+" · "+Objects.toString(dv.hienThiPhamVi(),dv.donVi()),13,false),
                        GiaoDienChung.chu(hienTien(dv.thanhTien()),13,true)));
            for(var doi:thayDoiDot)if(doi.dong()!=null){
                var r=doi.dong();
                GiaoDienChung.them(noi,canh(PhongCachLamSang.vanBan(r.ten()+" · "+Objects.toString(r.hienThiPhamVi(),r.donVi())
                        +(doi.maDVCu()==null?" · Bổ sung":" · Đã sửa"),13,false),GiaoDienChung.chu(hienTien(r.thanhTien()),13,true)));
            }
            for(var b:d.getCacBuoi()){
                String lich=b.maPhieuKham()!=null?"Phiếu "+b.maPhieuKham():
                        b.ganPhieuKhoiTao()?"Phiếu hiện tại":b.tuNgay()==null?"Chưa có ngày dự kiến":ngay(b.tuNgay());
                String so="Buổi "+b.thuTu();
                String tenBuoi=so+(so.equals(b.ten())?"":" · "+b.ten());
                String thoiLuong=!chinhSuaDaXacNhan&&b.dichVu().isEmpty()&&b.theoDoi()==null
                        ? "Chưa có thời lượng":phutSauSua(b)+" phút";
                var ten=PhongCachLamSang.vanBan(tenBuoi+" · "+thoiLuong+" · "+lich,13,true);
                if(b.maPhieuKham()!=null)ten.setIcon(BieuTuongMenu.KHOA);
                GiaoDienChung.them(noi,ten);
                var dv=d.getBaoGia().stream().filter(r->b.dichVu().contains(r.maDV())
                                &&thayDoiDot.stream().noneMatch(x->b.maBuoi()!=null&&b.maBuoi().equals(x.maBuoi())&&r.maDV().equals(x.maDVCu())))
                        .map(r->r.ten()+(r.tinhTheoRang()?" · "+BoChonPhamViRang.dinhDang(r.rang().stream()
                                .filter(n->b.coPhamVi(r.maDV(),n)).toList()):"")).toList();
                var moi=thayDoiDot.stream().filter(x->x.maBuoi().equals(b.maBuoi())&&x.dong()!=null)
                        .map(x->x.dong().ten()+" · "+Objects.toString(x.dong().hienThiPhamVi(),x.dong().donVi())).toList();
                var tenDichVu=new ArrayList<>(dv);tenDichVu.addAll(moi);
                if(!tenDichVu.isEmpty())GiaoDienChung.them(noi,PhongCachLamSang.vanBan(String.join(", ",tenDichVu),13,false));
                if(b.theoDoi()!=null)GiaoDienChung.them(noi,PhongCachLamSang.vanBan("Theo dõi · "+b.theoDoi().noiDung(),13,false));
            }
            var mo=new JToggleButton();
            mo.setPreferredSize(new Dimension(32,28));
            mo.getAccessibleContext().setAccessibleName("Mở hoặc thu gọn Đợt "+stt);
            mo.setSelected(!chinhSua&&stt==1);
            noi.setVisible(mo.isSelected());mo.setIcon(chevron(mo.isSelected()));
            mo.addActionListener(e->{
                noi.setVisible(mo.isSelected());mo.setIcon(chevron(mo.isSelected()));the.revalidate();
            });
            the.add(canh(nhan,mo),BorderLayout.NORTH);the.add(noi);
            GiaoDienChung.them(ds,the);
        }
        return ds;
    }

    private void dienTomTatThayDoi(KeHoachDieuTri moi){
        var thayDoi=GiaoDienChung.doc();
        soSanh(thayDoi,"Tên phác đồ",cu.getTen(),moi.getTen());
        soSanh(thayDoi,"Chẩn đoán liên quan",cu.getChanDoanLienQuan(),moi.getChanDoanLienQuan());
        soSanh(thayDoi,"Mục tiêu điều trị",cu.getMucTieu(),moi.getMucTieu());
        soSanh(thayDoi,"Ngày dự kiến bắt đầu",ngay(cu.getBatDau()),ngay(moi.getBatDau()));
        soSanh(thayDoi,"Ngày dự kiến kết thúc",ngay(cu.getKetThuc()),ngay(moi.getKetThuc()));
        for(int i=0;i<moi.getCacDot().size();i++){
            var d=moi.getCacDot().get(i);
            String viTri="Đợt "+(i+1);
            var goc=cu.getCacDot().stream().filter(x->d.getMaDot()!=null&&d.getMaDot().equals(x.getMaDot())).findFirst().orElse(null);
            if(goc==null){
                dongThayDoi(thayDoi,"Thêm đợt",viTri+" · "+noiDung(d.getTen()));
                for(var b:d.getCacBuoi())dongThayDoi(thayDoi,"Thêm buổi",viTri+" · Buổi "+b.thuTu()+" · "+noiDung(b.ten()));
                for(var dv:d.getBaoGia())tomTatDichVu(thayDoi,viTri,null,dv);
                continue;
            }
            int sttGoc=cu.getCacDot().indexOf(goc)+1;
            if(sttGoc!=i+1)dongThayDoi(thayDoi,"Đổi thứ tự đợt",noiDung(d.getTen())+" · Đợt "+sttGoc+" → "+(i+1));
            soSanh(thayDoi,viTri+" · Tên đợt",goc.getTen(),d.getTen());
            soSanh(thayDoi,viTri+" · Nội dung chuyên môn",goc.getNoiDung(),d.getNoiDung());
            for(var b:d.getCacBuoi()){
                var a=goc.getCacBuoi().stream().filter(x->b.maBuoi()!=null&&b.maBuoi().equals(x.maBuoi())).findFirst().orElse(null);
                String vung=viTri+" · Buổi "+b.thuTu();
                if(a==null){dongThayDoi(thayDoi,"Thêm buổi",vung+" · "+noiDung(b.ten()));continue;}
                if(a.thuTu()!=b.thuTu())dongThayDoi(thayDoi,"Đổi thứ tự buổi",viTri+" · Buổi "+a.thuTu()+" → "+b.thuTu());
                soSanh(thayDoi,vung+" · Tên buổi",a.ten(),b.ten());
                soSanh(thayDoi,vung+" · Ngày dự kiến",ngay(a.tuNgay()),ngay(b.tuNgay()));
                soSanh(thayDoi,vung+" · Thời lượng",a.thoiLuong()+" phút",phutSauSua(b)+" phút");
                soSanh(thayDoi,vung+" · Loại buổi",a.tenLoai(),b.tenLoai());
                soSanh(thayDoi,vung+" · Ghi chú",a.ghiChu(),b.ghiChu());
                if(!Objects.equals(a.theoDoi(),b.theoDoi()))dongThayDoi(thayDoi,"Điều chỉnh nội dung theo dõi",
                        vung+" · "+(b.theoDoi()==null?"Bỏ theo dõi":noiDung(b.theoDoi().noiDung())));
                if(!a.dichVu().equals(b.dichVu())||!a.phamVi().equals(b.phamVi()))
                    dongThayDoi(thayDoi,"Điều chỉnh phân bổ dịch vụ",vung+" · "+noiDung(b.ten()));
            }
            for(var b:goc.getCacBuoi())if(d.getCacBuoi().stream().noneMatch(x->Objects.equals(b.maBuoi(),x.maBuoi())))
                dongThayDoi(thayDoi,"Bỏ buổi",viTri+" · "+noiDung(b.ten()));
            for(var dv:d.getBaoGia()){
                var a=goc.getBaoGia().stream().filter(x->dv.maDV().equals(x.maDV())).findFirst().orElse(null);
                if(a==null||!a.equals(dv))tomTatDichVu(thayDoi,viTri,a,dv);
            }
            for(var dv:goc.getBaoGia())if(d.getBaoGia().stream().noneMatch(x->dv.maDV().equals(x.maDV())))
                tomTatDichVu(thayDoi,viTri,dv,null);
            for(var b:d.getCacBuoi())for(var doi:doiDichVu)
                if(doi.maBuoi().equals(b.maBuoi()))tomTatDichVu(thayDoi,viTri+" · Buổi "+b.thuTu(),dongCu(doi),doi.dong());
        }
        for(var d:cu.getCacDot())if(moi.getCacDot().stream().noneMatch(x->Objects.equals(d.getMaDot(),x.getMaDot())))
            dongThayDoi(thayDoi,"Bỏ đợt",noiDung(d.getTen()));
        soThayDoi=thayDoi.getComponentCount()/2;
        GiaoDienChung.them(tongHop,the("Tổng quan chi phí",thongTinDieuChinh()));
        if(soThayDoi==0)GiaoDienChung.them(thayDoi,nhanDai("Không có thay đổi so với phác đồ hiện tại."));
        else{
            var tieuDe=hangThayDoi("Thao tác","Nội dung","Chênh lệch",true);
            tieuDe.setAlignmentX(LEFT_ALIGNMENT);
            thayDoi.add(tieuDe,0);
        }
        GiaoDienChung.them(tongHop,the("Những thay đổi trong phác đồ ("+soThayDoi+")",thayDoi));
        var toanBo=tomTatCacDot(moi);
        toanBo.setVisible(moKeHoachSauSua);
        var xem=PhongCachLichHen.nutGon(moKeHoachSauSua?"Thu gọn toàn bộ kế hoạch":"Xem toàn bộ kế hoạch sau chỉnh sửa",false);
        xem.addActionListener(e->{
            moKeHoachSauSua=!moKeHoachSauSua;
            toanBo.setVisible(moKeHoachSauSua);
            xem.setText(moKeHoachSauSua?"Thu gọn toàn bộ kế hoạch":"Xem toàn bộ kế hoạch sau chỉnh sửa");
            tongHop.revalidate();
        });
        GiaoDienChung.them(tongHop,xem);GiaoDienChung.them(tongHop,toanBo);
        if(chinhSuaDaXacNhan)GiaoDienChung.them(tongHop,nhanDai("Kết quả đã điều trị và các khoản thu đã ghi nhận được giữ nguyên."));
        tongHop.revalidate();tongHop.repaint();
    }

    private static void tomTatDichVu(JPanel p,String viTri,DongBaoGiaDieuTri truoc,DongBaoGiaDieuTri sau){
        var dong=sau==null?truoc:sau;
        if(dong==null||Objects.equals(truoc,sau))return;
        var giaTruoc=truoc==null?BigDecimal.ZERO:truoc.thanhTien();
        var giaSau=sau==null?BigDecimal.ZERO:sau.thanhTien();
        String phamVi=Objects.toString(dong.hienThiPhamVi(),dong.donVi());
        if(truoc!=null&&sau!=null&&!Objects.equals(truoc.hienThiPhamVi(),sau.hienThiPhamVi()))
            phamVi=Objects.toString(truoc.hienThiPhamVi(),truoc.donVi())+" → "+phamVi;
        dongThayDoi(p,truoc==null?"Thêm dịch vụ":sau==null?"Bỏ dịch vụ":"Sửa dịch vụ",
                viTri+" · "+dong.ten()+" · "+phamVi,hienChenh(giaSau==null||giaTruoc==null?null:giaSau.subtract(giaTruoc)));
    }

    private static void soSanh(JPanel p,String nhan,String cu,String moi){
        if(!noiDung(cu).equals(noiDung(moi)))dongThayDoi(p,nhan,noiDung(cu)+" → "+noiDung(moi));
    }

    private static void dongThayDoi(JPanel p,String nhan,String noiDung){
        dongThayDoi(p,nhan,noiDung,"0 đ");
    }

    private static void dongThayDoi(JPanel p,String nhan,String noiDung,String chenh){
        GiaoDienChung.them(p,hangThayDoi(nhan,noiDung,chenh,false));
    }

    private static JPanel hangThayDoi(String thaoTac,String noiDung,String chenh,boolean header){
        var a=PhongCachLamSang.vanBan(thaoTac,13,header);
        var b=PhongCachLamSang.vanBan(noiDung,13,header);
        var c=GiaoDienChung.chu(chenh,13,true);
        c.setHorizontalAlignment(SwingConstants.RIGHT);
        var hang=PhongCachLamSang.cot(new Component[]{a,b,c},new double[]{.25,.56,.19},8,true);
        hang.setOpaque(header);hang.setBackground(PhongCachLamSang.CHIA);
        hang.setBorder(BorderFactory.createEmptyBorder(4,7,4,7));return hang;
    }

    private void ghiViTriDot(){
        if(dotDangMo!=null&&dotDangMo.noi.getParent()==chiTietDot)
            dotDangMo.viTriCuon=cuonChiTietDot.getVerticalScrollBar().getValue();
    }

    private void chonDot(DotEditor dot){
        ghiViTriDot();
        dotDangMo=dot;
        dienDot();
    }

    private void dienDot(){
        ghiViTriDot();
        danhSachDot.removeAll();
        chiTietDot.removeAll();
        demDot.setText("Các đợt điều trị ("+cacDot.size()+")");
        for(int i=0;i<cacDot.size();i++){
            var ph=cacDot.get(i);
            int viTri=i;
            boolean chon=ph==dotDangMo;
            var menu=new JPopupMenu();
            if(!ph.khoa){
                muc(menu,"Sửa thông tin đợt",true,()->{
                    chonDot(ph);
                    ph.moThongTin(true);
                    ph.tenDotNhap.requestFocusInWindow();
                });
                if(i>0&&!cacDot.get(i-1).khoa)muc(menu,"Đưa đợt lên",true,()->doiDot(viTri,-1));
                if(i+1<cacDot.size()&&!cacDot.get(i+1).khoa)muc(menu,"Đưa đợt xuống",true,()->doiDot(viTri,1));
                if(cacDot.size()>1)muc(menu,"Bỏ đợt",true,()->{
                    cacDot.remove(ph);
                    if(dotDangMo==ph)dotDangMo=cacDot.get(Math.min(viTri,cacDot.size()-1));
                    dienDot();daDoi();
                });
            }
            var the=PhongCachLichHen.card(chon?PhongCachLamSang.XANH_NHAT:Color.WHITE,
                    chon?PhongCachLamSang.XANH:PhongCachLamSang.VIEN,1,8);
            var dau=new JPanel(new BorderLayout(4,0));dau.setOpaque(false);
            ph.nhanDot.setText("Đợt "+(i+1)+(ph.cu==null?"":" · "+ph.cu.getTrangThai()));
            var chonThe=new java.awt.event.MouseAdapter(){
                @Override public void mouseClicked(java.awt.event.MouseEvent e){
                    if(SwingUtilities.isLeftMouseButton(e)&&dotDangMo!=ph)chonDot(ph);
                }
            };
            if(ph.chonThe!=null)ph.nhanDot.removeMouseListener(ph.chonThe);
            for(var c:List.of(the,dau,ph.nhanDot)){
                c.addMouseListener(chonThe);c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            ph.chonThe=chonThe;
            dau.add(ph.nhanDot);
            if(menu.getComponentCount()>0){
                var thaoTac=PhongCachLichHen.nutBieuTuong("⋮","Thao tác với đợt",false);
                thaoTac.getAccessibleContext().setAccessibleName("Thao tác đợt "+(i+1));
                thaoTac.setPreferredSize(new Dimension(28,28));
                thaoTac.addActionListener(e->menu.show(thaoTac,0,thaoTac.getHeight()));
                dau.add(thaoTac,BorderLayout.EAST);
            }
            ph.tieuDe.getAccessibleContext().setAccessibleDescription(chon?"Đợt đang chọn":"Chọn đợt");
            the.add(dau,BorderLayout.NORTH);
            the.add(ph.tieuDe,BorderLayout.CENTER);
            GiaoDienChung.them(danhSachDot,the);
        }
        if((!chinhSuaDaXacNhan||choSuaDichVuDaChot)&&!phatSinh)
            GiaoDienChung.them(danhSachDot,themDot);
        if(dotDangMo!=null){
            if(nhanDichVuNguon.isVisible())GiaoDienChung.them(chiTietDot,nhanDichVuNguon);
            GiaoDienChung.them(chiTietDot,dotDangMo.noi);
            var dot=dotDangMo;
            SwingUtilities.invokeLater(()->{
                if(dotDangMo==dot)cuonChiTietDot.getVerticalScrollBar().setValue(dot.viTriCuon);
            });
        }
        capNhatPhieuHienTai();
        vungDot.revalidate();vungDot.repaint();capNhatFooter();
    }

    private void doiDot(int viTri,int buoc){
        Collections.swap(cacDot,viTri,viTri+buoc);dienDot();daDoi();
    }

    private void capNhatPhieuHienTai(){
        for(var ph:cacDot){
            boolean gan=hienTai.isSelected()&&!phatSinh&&!chinhSuaDaXacNhan&&ph==cacDot.getFirst();
            ph.buoi.phieuHienTai(gan?maPhieu:null,gan?ngayKham:null);
        }
    }

    private void daDoi(){
        if(dangKhoiTao)return;
        daSua=true;bao.setText(" ");loiThongTin.setVisible(false);
        for(var o:List.of(ten,chanDoan,mucTieu))o.putClientProperty("JComponent.outline",null);
        capNhatFooter();
    }

    private void capNhatFooter(){
        if(cacDot.isEmpty())return;
        int soBuoi=cacDot.stream().mapToInt(d->d.buoi.soBuoi()).sum();
        int phut=chinhSuaDaXacNhan?cacDot.stream().flatMap(d->d.buoi.doc().stream()).mapToInt(this::phutSauSua).sum()
                :cacDot.stream().mapToInt(d->d.buoi.tongPhut()).sum();
        var dong=cacDot.stream().flatMap(d->d.dongDuKien().stream()).toList();
        boolean dangNhap=cacDot.stream().anyMatch(d->d.dichVu.getSelectedItem()!=null);
        String thongKeGon=cacDot.size()+" đợt · "+soBuoi+" buổi · "+phut+" phút";
        String gia;
        if(chinhSua){
            var banDau=giaBanDau();var sau=giaSauSua();
            var chenh=banDau==null||sau==null?null:sau.subtract(banDau);
            gia=switch(buoc){
                case 0 -> chenh!=null&&chenh.signum()!=0?"Giá trị bản nháp · "+hienTien(sau):"Giá trị hiện tại · "+hienTien(banDau);
                case 1 -> "Chi phí ban đầu "+hienTien(banDau)+" · Chênh lệch "+hienChenh(chenh)
                        +" · Tổng sau chỉnh sửa "+hienTien(sau);
                default -> "Tổng sau chỉnh sửa · "+hienTien(sau);
            };
        }else gia=dong.isEmpty()?"Chưa có dịch vụ":(dangNhap?"Tạm tính · ":"Dự toán · ")+hienTien(tongTien(dong));
        PhongCachLamSang.dienVanBan(thongKe,buoc==2?gia:thongKeGon+" · "+gia);
        capNhatTheDot();
        if(!phatSinh&&!tenThuCong){
            String goiY="";
            if(!dong.isEmpty()){
                var dichVuChinh=dong.getFirst();
                var tatCa=dong.stream().flatMap(r->r.rang().stream())
                        .collect(java.util.stream.Collectors.toCollection(TreeSet::new));
                String phamVi=tatCa.isEmpty()?Objects.toString(dichVuChinh.hienThiPhamVi(),""):BoChonPhamViRang.dinhDang(tatCa);
                long soLoai=dong.stream().map(DongBaoGiaDieuTri::maDV).distinct().count();
                goiY=dichVuChinh.ten()+" "+phamVi+(soLoai>1?" và "+(soLoai-1)+" dịch vụ":"");
            }
            if(!ten.getText().equals(goiY.strip())){
                dangDatTen=true;ten.setText(goiY.strip());dangDatTen=false;
            }
        }
        nhap.setEnabled(cacDot.stream().noneMatch(d->d.dong.isEmpty()||d.dichVu.getSelectedItem()!=null));
        if(chinhSua){
            PhongCachLamSang.dienVanBan(tenEditor,thongTinTruocKhiSua==null?ten.getText():thongTinTruocKhiSua.ten());
            boolean thayDoi=coBanNhap();
            tiep.setEnabled(thayDoi);
            tiep.setToolTipText(thayDoi?"Xem các thay đổi trước khi lưu":"Chưa có thay đổi cần lưu");
            gui.setEnabled(dangKiemTra&&soThayDoi>0);
            gui.setText("Xác nhận lưu");
        }else{
            gui.setEnabled(nhap.isEnabled()&&!coThieuGia()&&!coNgoaiLe()&&!coBuoiChuaDu());
            gui.setText(phatSinh?"Xác nhận phát sinh":"Xác nhận phác đồ");
        }
    }

    private void capNhatTheDot(){
        int width=cuonDot.getViewport().getWidth();
        int rongChu=width>0?Math.max(60,width-44):150;
        for(int i=0;i<cacDot.size();i++){
            var d=cacDot.get(i);
            String so="Đợt "+(i+1);
            String ten=d.tenDot.getText().strip();
            if(ten.isBlank())ten=so;
            var gia=d.cu!=null&&chinhSuaDaXacNhan&&d.cu.getChiPhiDuKien()!=null
                    ?d.cu.getChiPhiDuKien():tongTien(d.dong);
            int soDV=d.dong.size();
            for(var doi:doiDichVu){
                if(d.buoi.doc().stream().noneMatch(b->doi.maBuoi().equals(b.maBuoi())))continue;
                var cu=dongCu(doi);
                var moi=doi.dong();
                if(cu==null)soDV++;else if(moi==null)soDV--;
                var a=cu==null?BigDecimal.ZERO:cu.thanhTien();
                var b=moi==null?BigDecimal.ZERO:moi.thanhTien();
                gia=gia==null||a==null||b==null?null:gia.subtract(a).add(b);
            }
            int tongBuoi=d.buoi.soBuoi();
            long xong=d.buoi.doc().stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
            String tomTat=(chinhSuaDaXacNhan?xong+"/"+tongBuoi:tongBuoi)+" buổi · "+hienTien(gia);
            String nhan="<html><div style='width:"+rongChu+"px'><b>"+escape(ten.equals(so)?"Chưa đặt tên":ten)+"</b><br>"
                    +"<span style='color:#64748B'>"+tomTat+"</span>"
                    +(d.chuaApDung()?"<br><span style='color:#975E00'>Có thay đổi chưa áp dụng</span>":"")+"</div></html>";
            if(!nhan.equals(d.tieuDe.getText()))d.tieuDe.setText(nhan);
            d.tieuDe.setToolTipText(ten.equals(so)?so:so+": "+ten);
            d.tieuDe.getAccessibleContext().setAccessibleName(d.tieuDe.getToolTipText());
            PhongCachLamSang.dienVanBan(d.tieuDeDot,ten.equals(so)?so:so+" — "+ten);
            int phut=chinhSuaDaXacNhan?d.buoi.doc().stream().mapToInt(this::phutSauSua).sum():d.buoi.tongPhut();
            PhongCachLamSang.dienVanBan(d.tomTatDot,tomTat+" · "+phut+" phút");
            d.moBaoGia.setText("Dịch vụ của đợt ("+soDV+")");
            d.moBaoGia.setIcon(chevron(d.dsBaoGia.isVisible()));
        }
    }

    private int phutSauSua(BuoiDieuTri b){
        int phut=b.thoiLuong();
        if(b.maBuoi()!=null&&b.maPhieuKham()==null)for(var doi:doiDichVu)if(b.maBuoi().equals(doi.maBuoi())){
            phut=Math.max(1,phut-phutDichVu(dongCu(doi)));
            phut+=phutDichVu(doi.dong());
        }
        return phut;
    }

    private int phutDichVu(DongBaoGiaDieuTri dong){
        if(dong==null)return 0;
        return danhMuc.stream().filter(d->dong.maDV().equals(d.getMaDV())).findFirst()
                .map(d->d.getThoiGianThucHien()*(dong.tinhTheoRang()?dong.rang().size():1)).orElse(0);
    }

    private boolean coBuoiChuaDu(){
        for(var d:cacDot){
            var buoi=d.buoi.doc();
            if(buoi.stream().anyMatch(b->b.dichVu().isEmpty()&&b.theoDoi()==null))return true;
            for(var r:d.dong){
                var rang=r.tinhTheoRang()?r.rang():Set.of(0);
                if(rang.stream().anyMatch(n->buoi.stream().noneMatch(b->b.coPhamVi(r.maDV(),n))))return true;
            }
        }
        return false;
    }

    private boolean coThieuGia(){
        return cacDot.stream().flatMap(d->d.dong.stream()).anyMatch(r->r.thanhTien()==null);
    }
    private boolean coNgoaiLe(){
        return cacDot.stream().flatMap(d->d.dong.stream()).anyMatch(r->r.giaNgoaiLe()!=null);
    }

    private final class DotEditor {
        final DotDieuTri cu;
        final JTextField tenDot=new JTextField(),noiDung=new JTextField(),giaNgoaiLe=new JTextField(),lyDo=new JTextField();
        final JComboBox<DichVu> dichVu=new JComboBox<>();
        final JComboBox<String> ham=new JComboBox<>(new String[]{"Không chỉ định","Hàm trên","Hàm dưới","Hai hàm"});
        final JSpinner soLuong=new JSpinner(new SpinnerNumberModel(1,1,32,1));
        final JPanel noi=GiaoDienChung.doc(),bang=GiaoDienChung.doc(),nhapDichVu=GiaoDienChung.doc();
        final JPanel formDichVu=new JPanel(new BorderLayout(0,8)), noiDungDichVu=GiaoDienChung.doc();
        JDialog dialogDichVu;
        final JButton tieuDe=new JButton(),
                them=PhongCachLichHen.nut("Thêm dịch vụ",true);
        final JLabel nhanDot=GiaoDienChung.chu(" ",12,false),
                tieuDeDot=PhongCachLamSang.vanBan("",17,true),tomTatDot=PhongCachLamSang.vanBan("",12,false);
        final JButton moBaoGia=PhongCachLichHen.nutGon("Dịch vụ của đợt",false);
        final JPanel thongTinDot=GiaoDienChung.doc(),dsBaoGia=GiaoDienChung.doc();
        final JTextField tenDotNhap=new JTextField();
        final JTextArea noiDungNhap=new JTextArea(2,24);
        int viTriCuon;
        java.awt.event.MouseAdapter chonThe;
        final JLabel tien=GiaoDienChung.chu(" ",14,true),chiTietGia=GiaoDienChung.chu(" ",13,false),
                loi=GiaoDienChung.chu(" ",13,false);
        final BoChonPhamViRang rang;
        final JPanel oHam=PhongCachLichHen.oNhap("Phạm vi hàm",ham),oLuong=PhongCachLichHen.oNhap("Số lượng",soLuong),
                oGia=PhongCachLichHen.hang(PhongCachLichHen.oNhap("Giá ngoại lệ mỗi răng",giaNgoaiLe),
                        PhongCachLichHen.oNhap("Lý do đề xuất giá",lyDo));
        final List<DongBaoGiaDieuTri> dong=new ArrayList<>();
        final SoanBuoiDieuTriPanel buoi;
        final boolean khoa;
        boolean dangDien;
        int sua=-1;
        String maBuoiSua;
        BuoiDieuTri buoiNhanDichVu;
        KeHoachDieuTriBUS.DichVuChinhSua dongDangSua;

        DotEditor(DotDieuTri cu){
            this.cu=cu;
            khoa=cu!=null&&(chinhSuaDaXacNhan||cu.getCacBuoi().stream().anyMatch(b->b.maPhieuKham()!=null||b.maLH()!=null));
            rang=new BoChonPhamViRang(ghiNhan,this::capNhatGia);
            buoi=new SoanBuoiDieuTriPanel(cu==null?List.of():cu.getCacBuoi(),cu==null?1:cu.getSoBuoiDuKien(),
                    BaoGiaPhacDoPanel.this::daDoi,chinhSuaDaXacNhan&&cu!=null);
            buoi.choThemBuoi(cu==null||!chinhSuaDaXacNhan);
            buoi.khiBoBuoi(b->doiDichVu.removeIf(doi->doi.maBuoi().equals(b.maBuoi())));
            tieuDe.setHorizontalAlignment(SwingConstants.LEFT);
            tieuDe.addActionListener(e->{if(dotDangMo!=this)chonDot(this);});
            nhanDot.setForeground(GiaoDienChung.PHU);
            tomTatDot.setForeground(GiaoDienChung.PHU);
            tieuDe.setFont(GiaoDienChung.chu(" ",13,false).getFont());
            tieuDe.setForeground(GiaoDienChung.CHU);
            tieuDe.setContentAreaFilled(false);
            tieuDe.setBorder(BorderFactory.createEmptyBorder(2,0,2,0));
            tieuDe.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            loi.setForeground(GiaoDienChung.DO);
            if(cu!=null){
                tenDot.setText(cu.getTen());noiDung.setText(cu.getNoiDung());
                for(var row:cu.getBaoGia()){
                    var dv=danhMuc.stream().filter(x->x.getMaDV().equals(row.maDV())).findFirst().orElse(null);
                    dong.add(chinhSuaDaXacNhan||dv==null||row.giaNgoaiLe()!=null?row:
                            dongGia(dv,row.rang(),row.ham(),row.soLuong(),null,""));
                }
                if(dong.isEmpty())for(var dv:danhMuc)if(cu.getDichVuDuKien().contains(dv.getMaDV()))
                    dong.add(dongGia(dv,Set.of(),null,1,null,""));
            }
            dichVu.addItem(null);danhMuc.forEach(dichVu::addItem);
            dichVu.setRenderer(new DefaultListCellRenderer(){
                @Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                    return super.getListCellRendererComponent(l,v==null?"Chọn dịch vụ":v,i,s,f);
                }
            });
            DinhDangTienNhap.gan(giaNgoaiLe);
            var dau=GiaoDienChung.doc();
            dau.add(tieuDeDot);dau.add(tomTatDot);
            var suaThongTin=PhongCachLichHen.nutGon(khoa?"Xem thông tin đợt":"Sửa thông tin đợt",false);
            suaThongTin.addActionListener(e->{
                moThongTin(true);
                tenDotNhap.requestFocusInWindow();
            });
            GiaoDienChung.them(noi,canh(dau,GiaoDienChung.hang(suaThongTin,buoi.nutThem())));
            taoThongTinDot();
            GiaoDienChung.them(noi,thongTinDot);
            GiaoDienChung.them(noiDungDichVu,PhongCachLichHen.oNhap("Dịch vụ của đợt",dichVu));
            GiaoDienChung.them(nhapDichVu,oLuong);GiaoDienChung.them(nhapDichVu,oHam);
            GiaoDienChung.them(nhapDichVu,rang);GiaoDienChung.them(nhapDichVu,oGia);
            GiaoDienChung.them(nhapDichVu,chiTietGia);
            var bo=PhongCachLichHen.nut("Bỏ lựa chọn",false);
            bo.setText("Hủy");bo.addActionListener(e->{if(dialogDichVu!=null)dialogDichVu.dispose();else nap(null,-1);});
            GiaoDienChung.them(noiDungDichVu,nhapDichVu);
            formDichVu.add(cuon(noiDungDichVu),BorderLayout.CENTER);
            var chanDichVu=new JPanel(new BorderLayout(8,4));chanDichVu.setOpaque(false);
            chanDichVu.add(loi,BorderLayout.NORTH);
            chanDichVu.add(canh(tien,GiaoDienChung.hang(bo,them)),BorderLayout.SOUTH);
            formDichVu.add(chanDichVu,BorderLayout.SOUTH);
            var themKhac=PhongCachLichHen.nut("Thêm dịch vụ khác",false);
            themKhac.setEnabled(!khoa);themKhac.addActionListener(e->moDichVu(null,-1));
            GiaoDienChung.them(dsBaoGia,GiaoDienChung.hang(themKhac));
            GiaoDienChung.them(dsBaoGia,bang);
            dsBaoGia.setVisible(false);
            moBaoGia.setHorizontalAlignment(SwingConstants.LEFT);
            moBaoGia.addActionListener(e->{
                dsBaoGia.setVisible(!dsBaoGia.isVisible());
                capNhatTheDot();noi.revalidate();
            });
            GiaoDienChung.them(noi,buoi);
            GiaoDienChung.them(noi,moBaoGia);
            GiaoDienChung.them(noi,dsBaoGia);
            if(!chinhSuaDaXacNhan||cu==null)buoi.dienDichVuTungBuoi(this::dichVuBanNhapBuoi);
            dichVu.addActionListener(e->{
                if(dangDien)return;
                rang.setRang(Set.of());ham.setSelectedIndex(0);soLuong.setValue(1);
                giaNgoaiLe.setText("");lyDo.setText("");
                hienPhamVi();capNhatGia();
                if(dialogDichVu!=null)coDialogDichVu();
            });
            them.addActionListener(e->{
                try{
                    soLuong.commitEdit();
                    var row=docDong();
                    if(maBuoiSua!=null){
                        if(dongDangSua!=null)doiDichVu.remove(dongDangSua);
                        doiDichVu.add(new KeHoachDieuTriBUS.DichVuChinhSua(maBuoiSua,
                                dongDangSua==null?null:dongDangSua.maDVCu(),row));
                        lamMoiDichVuBuoi();
                    }else{
                        if(buoiNhanDichVu!=null)buoi.ganDichVu(buoiNhanDichVu,row,phutDichVu(row));
                        if(sua<0)dong.add(row);else dong.set(sua,row);
                        if(tenDot.getText().isBlank()){
                            boolean tuDien=!chuaApDung();
                            tenDot.setText(row.ten());
                            if(tuDien&&thongTinDot.isVisible())tenDotNhap.setText(row.ten());
                        }
                    }
                    nap(null,-1);dienDong();daDoi();
                    if(dialogDichVu!=null)dialogDichVu.dispose();
                }catch(java.text.ParseException x){loi.setText("Nhập số lượng hợp lệ.");}
                catch(IllegalArgumentException x){loi.setText(x.getMessage());}
            });
            TimSDTGUI.khiNhap(tenDot,BaoGiaPhacDoPanel.this::daDoi);
            TimSDTGUI.khiNhap(noiDung,BaoGiaPhacDoPanel.this::daDoi);
            TimSDTGUI.khiNhap(giaNgoaiLe,this::capNhatGia);
            TimSDTGUI.khiNhap(lyDo,this::capNhatGia);
            ham.addActionListener(e->capNhatGia());soLuong.addChangeListener(e->capNhatGia());
            tenDot.setEditable(!khoa);noiDung.setEditable(!khoa);
            dichVu.setEnabled(!khoa);
            hienPhamVi();dienDong();
        }

        private void taoThongTinDot(){
            thongTinDot.setVisible(false);
            noiDungNhap.setLineWrap(true);noiDungNhap.setWrapStyleWord(true);
            tenDotNhap.setEditable(!khoa);noiDungNhap.setEditable(!khoa);
            GiaoDienChung.them(thongTinDot,PhongCachLamSang.cot(
                    new Component[]{PhongCachLichHen.oNhap("Tên đợt *",tenDotNhap),oVanBan("Nội dung chuyên môn",noiDungNhap)},
                    new double[]{.4,.6},10,false));
            var huy=PhongCachLichHen.nutGon(khoa?"Thu gọn":"Hủy thay đổi",false);
            huy.addActionListener(e->moThongTin(false));
            var apDung=PhongCachLichHen.nutGon("Áp dụng",true);
            apDung.addActionListener(e->{
                String ten=tenDotNhap.getText().strip();
                if(ten.isEmpty()||ten.length()>200){
                    bao.setText("Nhập tên đợt từ 1 đến 200 ký tự.");tenDotNhap.requestFocusInWindow();
                    return;
                }
                if(noiDungNhap.getText().strip().length()>2000){
                    bao.setText("Nội dung chuyên môn tối đa 2.000 ký tự.");noiDungNhap.requestFocusInWindow();
                    return;
                }
                if(!chuaApDung()){moThongTin(false);return;}
                tenDot.setText(ten);noiDung.setText(noiDungNhap.getText().strip());
                moThongTin(false);daDoi();
            });
            GiaoDienChung.them(thongTinDot,khoa?GiaoDienChung.hang(huy):GiaoDienChung.hang(huy,apDung));
            TimSDTGUI.khiNhap(tenDotNhap,BaoGiaPhacDoPanel.this::capNhatTheDot);
            var thayNoiDung=new javax.swing.event.DocumentListener(){
                public void insertUpdate(javax.swing.event.DocumentEvent e){capNhatTheDot();}
                public void removeUpdate(javax.swing.event.DocumentEvent e){capNhatTheDot();}
                public void changedUpdate(javax.swing.event.DocumentEvent e){capNhatTheDot();}
            };
            noiDungNhap.getDocument().addDocumentListener(thayNoiDung);
        }

        private void moThongTin(boolean mo){
            if(mo&&!thongTinDot.isVisible()){
                tenDotNhap.setText(tenDot.getText());noiDungNhap.setText(noiDung.getText());
            }
            thongTinDot.setVisible(mo);
            capNhatTheDot();
            noi.revalidate();
        }

        private boolean chuaApDung(){
            return !khoa&&thongTinDot.isVisible()&&(!tenDot.getText().strip().equals(tenDotNhap.getText().strip())
                    ||!noiDung.getText().strip().equals(noiDungNhap.getText().strip()));
        }

        private JComponent dichVuBanNhapBuoi(BuoiDieuTri b){
            var ds=GiaoDienChung.doc();
            boolean duocSua=!khoa&&buoi.coThePhanBo(b);
            var duocChon=dong.stream().filter(r->b.dichVu().contains(r.maDV())).toList();
            if(!duocChon.isEmpty())ds.add(hangDichVu("Dịch vụ / Phạm vi","Thành tiền",GiaoDienChung.chu("Thao tác",12,true),true));
            for(var d:duocChon){
                var phamVi=d.tinhTheoRang()?d.rang().stream().filter(r->b.coPhamVi(d.maDV(),r)).sorted().toList():List.<Integer>of();
                String phu=d.tinhTheoRang()?BoChonPhamViRang.dinhDang(phamVi):Objects.toString(d.hienThiPhamVi(),"");
                BigDecimal gia=d.thanhTien();
                if(d.tinhTheoRang()&&gia!=null&&!phamVi.isEmpty()&&phamVi.size()<d.rang().size())
                    gia=phamVi.stream().map(r->d.giaRang().getOrDefault(r,d.donGia())).reduce(BigDecimal.ZERO,BigDecimal::add);
                var bo=PhongCachLichHen.nutBieuTuong("×","Bỏ phân bổ "+d.ten()+" khỏi buổi này",true);
                bo.addActionListener(e->buoi.boDichVu(b,d.maDV()));
                ds.add(hangDichVu(d.ten()+(phu.isBlank()?"":" · "+phu),hienTien(gia),duocSua?bo:nhanKhoa(),false));
            }
            if(duocSua){
                var them=PhongCachLichHen.nutGon("+ Thêm dịch vụ",false);
                them.addActionListener(e->{
                    buoiNhanDichVu=b;
                    try{moDichVu(null,-1);}finally{buoiNhanDichVu=null;}
                });
                GiaoDienChung.them(ds,them);
            }
            return ds.getComponentCount()==0?null:ds;
        }

        private boolean dotConHieuLuc(){
            return !cu.isChoXacNhanPhatSinh()&&cu.getTrangThai()!=iuh.se.nhom19.entity.enums.TrangThaiDot.HOAN_THANH
                    &&cu.getTrangThai()!=iuh.se.nhom19.entity.enums.TrangThaiDot.BO_QUA;
        }

        private JComponent dichVuTungBuoi(BuoiDieuTri b){
            var noi=GiaoDienChung.doc();
            if(b.maBuoi()==null)return null;
            boolean choSua=choSuaDichVuDaChot&&KeHoachDieuTriBUS.nhanDichVuBoSung(cu,b,maPhieu,"");
            noi.add(hangDichVu("Dịch vụ / Phạm vi","Thành tiền",GiaoDienChung.chu("Thao tác",12,true),true));
            for(var r:dong)if(b.dichVu().contains(r.maDV())){
                var daDoi=doiDichVu.stream().anyMatch(x->b.maBuoi().equals(x.maBuoi())&&r.maDV().equals(x.maDVCu()));
                if(daDoi)continue;
                var donVi=donViDaChot.stream().filter(u->Objects.equals(cu.getMaDot(),u.maDot())
                        &&r.maDV().equals(u.maDV())&&b.coPhamVi(u.maDV(),u.rang())).toList();
                var theoDoi=donVi.stream().filter(u->u.daHoanThanh()&&!Objects.equals(u.maPhieuHoanThanh(),b.maPhieuKham())).toList();
                for(var u:theoDoi)noi.add(hangDichVu(u.tenKemPhamVi()+"\nTheo dõi · "+TiepTucPhacDoPanel.tinhTrangTheoDoi(u),
                        "Tham chiếu",nhanKhoa(),false));
                if(!donVi.isEmpty()&&theoDoi.size()==donVi.size())continue;
                var con=donVi.stream().filter(u->!theoDoi.contains(u)).toList();
                String phamVi=con.isEmpty()?Objects.toString(r.hienThiPhamVi(),r.donVi()):
                        r.tinhTheoRang()?BoChonPhamViRang.dinhDang(con.stream().map(DonViDieuTri::rang).toList()):Objects.toString(r.hienThiPhamVi(),r.donVi());
                var gia=con.isEmpty()?r.thanhTien():con.stream().map(DonViDieuTri::soTien).reduce(BigDecimal.ZERO,BigDecimal::add);
                String ten=r.ten()+" · "+phamVi;
                if(con.stream().anyMatch(u->!u.daHoanThanh()&&u.daCoKetQua()))ten+="\nCần tiếp tục";
                if(choSua&&dongDuocSua.contains(b.maBuoi()+":"+r.maDV())){
                    var sua=nutSuaDichVu(()->moDichVuBuoi(b,new KeHoachDieuTriBUS.DichVuChinhSua(b.maBuoi(),r.maDV(),r)));
                    var bo=PhongCachLichHen.nutBieuTuong("×","Bỏ dịch vụ",true);
                    bo.getAccessibleContext().setAccessibleName("Bỏ dịch vụ "+r.ten());
                    bo.addActionListener(e->{
                        doiDichVu.add(new KeHoachDieuTriBUS.DichVuChinhSua(b.maBuoi(),r.maDV(),null));
                        lamMoiDichVuBuoi();
                    });
                    noi.add(hangDichVu(ten,hienTien(gia),GiaoDienChung.hang(sua,bo),false));
                }else noi.add(hangDichVu(ten,hienTien(gia),nhanKhoa(),false));
            }
            if(b.theoDoi()!=null){
                var td=b.theoDoi();
                if(td.noiDung()!=null&&!td.noiDung().isBlank())
                    noi.add(hangDichVu(td.noiDung(),"Theo dõi",nhanKhoa(),false));
                for(var ref:td.thamChieu()){
                    if(b.coPhamVi(ref.maDV(),ref.rang()))continue;
                    var ketQua=donViDaChot.stream().filter(u->u.maDV().equals(ref.maDV())&&u.rang()==ref.rang()
                            &&u.daHoanThanh()).findFirst().orElse(null);
                    noi.add(hangDichVu(ref.hienThi()+"\nTheo dõi"+
                            (ketQua==null?"":" · "+TiepTucPhacDoPanel.tinhTrangTheoDoi(ketQua)),"Tham chiếu",nhanKhoa(),false));
                }
            }
            for(var doi:doiDichVu)if(b.maBuoi().equals(doi.maBuoi())){
                var hoan=PhacDoPanel.nutQuayLai("Hoàn tác thay đổi dịch vụ",()->{
                    doiDichVu.remove(doi);lamMoiDichVuBuoi();
                });
                hoan.setPreferredSize(new Dimension(30,28));
                var dv=doi.dong();
                if(dv==null)noi.add(hangDichVu("Sẽ bỏ "+dongCu(doi).ten(),"—",hoan,false));
                else{
                    var sua=nutSuaDichVu(()->moDichVuBuoi(b,doi));
                    noi.add(hangDichVu(dv.ten()+" · "+Objects.toString(dv.hienThiPhamVi(),dv.donVi())+"\nChờ lưu",
                            hienTien(dv.thanhTien()),GiaoDienChung.hang(sua,hoan),false));
                }
            }
            if(noi.getComponentCount()==1)noi.add(hangDichVu("Không có dịch vụ tính phí mới.","—",null,false));
            if(choSua){
                var them=PhongCachLichHen.nutGon("+ Thêm dịch vụ vào buổi này",false);
                them.addActionListener(e->moDichVuBuoi(b,null));
                noi.add(Box.createVerticalStrut(6));noi.add(them);
            }
            return noi;
        }

        private void lamMoiDichVuBuoi(){
            int viTri=cuonChiTietDot.getVerticalScrollBar().getValue();
            buoi.dienDichVuTungBuoi(this::dichVuTungBuoi);daDoi();
            SwingUtilities.invokeLater(()->cuonChiTietDot.getVerticalScrollBar().setValue(viTri));
        }

        private void moDichVuBuoi(BuoiDieuTri b,KeHoachDieuTriBUS.DichVuChinhSua doi){
            maBuoiSua=b.maBuoi();dongDangSua=doi;
            var cu=doi==null?null:dongCu(doi);
            try{
                moDichVu(doi==null?null:doi.dong(),dong.indexOf(cu));
            }finally{maBuoiSua=null;dongDangSua=null;}
        }

        private void moDichVu(DongBaoGiaDieuTri row,int viTri){
            nap(row,viTri);
            dichVu.setEnabled(maBuoiSua!=null||row==null&&!khoa);
            if(GraphicsEnvironment.isHeadless()){nap(null,-1);return;}
            var chu=SwingUtilities.getWindowAncestor(BaoGiaPhacDoPanel.this);
            dialogDichVu=new JDialog(chu,row==null?maBuoiSua==null?"Thêm dịch vụ khác":"Thêm dịch vụ vào buổi này":
                    maBuoiSua!=null?"Sửa dịch vụ":"Sửa phạm vi",Dialog.ModalityType.DOCUMENT_MODAL);
            formDichVu.setBorder(BorderFactory.createEmptyBorder(14,16,14,16));
            dialogDichVu.add(formDichVu);dialogDichVu.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            coDialogDichVu();dialogDichVu.setVisible(true);
            dialogDichVu=null;nap(null,-1);dichVu.setEnabled(!khoa);
        }

        private void coDialogDichVu(){
            var vung=dialogDichVu.getGraphicsConfiguration().getBounds();
            dialogDichVu.pack();
            int rong=rang.isVisible()?790:585;
            dialogDichVu.setSize(Math.min(rong,vung.width-40),Math.min(Math.max(170,dialogDichVu.getHeight()),vung.height-70));
            dialogDichVu.setLocationRelativeTo(dialogDichVu.getOwner());
        }

        private List<DongBaoGiaDieuTri> dongDuKien(){
            if(dichVu.getSelectedItem()==null)return dong;
            var ds=new ArrayList<>(dong);
            try{
                var row=docDong();
                if(sua<0)ds.add(row);else ds.set(sua,row);
            }catch(IllegalArgumentException e){ /* Trường nhập còn thiếu được thể hiện ngay tại dòng. */ }
            return ds;
        }

        private void nap(DongBaoGiaDieuTri row,int i){
            dangDien=true;sua=i;
            try{
                dichVu.setSelectedItem(row==null?null:danhMuc.stream().filter(d->d.getMaDV().equals(row.maDV())).findFirst().orElse(null));
                rang.setRang(row==null?Set.of():row.rang());
                ham.setSelectedItem(row==null||row.ham()==null?"Không chỉ định":row.ham());
                soLuong.setValue(row==null?1:row.soLuong());
                giaNgoaiLe.setText(row==null||row.giaNgoaiLe()==null?"":row.giaNgoaiLe().stripTrailingZeros().toPlainString());
                lyDo.setText(row==null?"":row.lyDoNgoaiLe());
            }finally{dangDien=false;}
            hienPhamVi();capNhatGia();
        }

        private void hienPhamVi(){
            var d=(DichVu)dichVu.getSelectedItem();
            nhapDichVu.setVisible(d!=null);
            rang.setVisible(d!=null&&canRang(d));
            oHam.setVisible(d!=null&&(d.getPhamVi()==DichVu.PhamVi.HAM||d.getPhamVi()==DichVu.PhamVi.HAM_TUY_CHON));
            oLuong.setVisible(d!=null&&!d.isMotLanCoDinh()&&!d.tinhTheoRang()&&d.getPhamVi().hamCoDinh()==null);
            oGia.setVisible(maBuoiSua==null&&d!=null&&d.isGiaTheoNhomRang());
            them.setText(sua<0&&dongDangSua==null?"Thêm dịch vụ":"Cập nhật dịch vụ");
        }

        private DongBaoGiaDieuTri docDong(){
            var d=(DichVu)dichVu.getSelectedItem();
            if(d==null)throw new IllegalArgumentException("Chọn dịch vụ.");
            if(canRang(d)&&rang.rang().isEmpty())throw new IllegalArgumentException("Chọn ít nhất một răng.");
            String viTri=d.getPhamVi().hamCoDinh()!=null?d.getPhamVi().hamCoDinh():
                    ham.getSelectedIndex()==0?null:(String)ham.getSelectedItem();
            if(d.getPhamVi()==DichVu.PhamVi.HAM&&viTri==null)throw new IllegalArgumentException("Chọn phạm vi hàm.");
            for(int i=0;i<dong.size();i++)if(i!=sua&&d.getMaDV().equals(dong.get(i).maDV()))
                throw new IllegalArgumentException("Dịch vụ đã có trong đợt. Sửa dòng hiện tại để đổi phạm vi.");
            if(maBuoiSua!=null&&doiDichVu.stream().anyMatch(x->x!=dongDangSua&&x.dong()!=null
                    &&x.dong().maDV().equals(d.getMaDV())&&cu.getCacBuoi().stream().anyMatch(b->x.maBuoi().equals(b.maBuoi()))))
                throw new IllegalArgumentException("Dịch vụ đã được thêm ở buổi khác của đợt. Phân bổ lại dịch vụ hiện có.");
            var dsRang=canRang(d)?rang.rang():Set.<Integer>of();
            for(var ph:cacDot)if(ph!=this&&ph.dong.stream().anyMatch(r->r.trungPhamVi(d.getMaDV(),dsRang,viTri)))
                throw new IllegalArgumentException("Phạm vi đã được báo giá cho dịch vụ này. Thêm buổi vào đợt đã có dịch vụ.");
            BigDecimal ngoaiLe=maBuoiSua==null&&oGia.isVisible()&&!giaNgoaiLe.getText().isBlank()?DinhDangTienNhap.layTien(giaNgoaiLe.getText()):null;
            if(ngoaiLe!=null&&(ngoaiLe.signum()<=0||lyDo.getText().isBlank()))
                throw new IllegalArgumentException("Nhập giá ngoại lệ dương và lý do.");
            return dongGia(d,dsRang,viTri,d.isMotLanCoDinh()?1:(int)soLuong.getValue(),ngoaiLe,lyDo.getText()).giuGiaDaGhi(giaNguon);
        }

        private void capNhatGia(){
            if(dangDien)return;
            var d=(DichVu)dichVu.getSelectedItem();
            them.setEnabled(false);chiTietGia.setText(" ");loi.setText(" ");tien.setText(" ");
            if(d!=null){
                try{
                    var row=docDong();
                    if(d.isGiaTheoNhomRang()){
                        var gia=new ArrayList<String>();
                        for(int n:new TreeSet<>(row.rang()))gia.add(n+" · "+NhomRang.theoFDI(n)+" · "+hienTien(row.giaRang().get(n)));
                        chiTietGia.setText(html(String.join("\n",gia)));
                    } else chiTietGia.setText("Đơn giá · "+hienTien(row.donGia()));
                    tien.setText("Thành tiền · "+hienTien(row.thanhTien()));them.setEnabled(!khoa||maBuoiSua!=null);
                }catch(IllegalArgumentException e){loi.setText(e.getMessage());}
            }
            if(!dangKhoiTao)capNhatFooter();
        }

        private void dienDong(){
            bang.removeAll();
            if(dong.isEmpty())GiaoDienChung.them(bang,GiaoDienChung.chu("Chưa có dịch vụ. Chọn dịch vụ để bắt đầu.",13,false));
            else{
                bang.add(hangBaoGia("Dịch vụ","Răng / phạm vi","SL","Chi phí",new JLabel(),true));
                for(int i=0;i<dong.size();i++){
                    int viTri=i;
                    var row=dong.get(i);
                    var suaDong=PhongCachLichHen.nut("Sửa",false);
                    suaDong.setToolTipText("Sửa phạm vi "+row.ten());
                    suaDong.addActionListener(e->moDichVu(row,viTri));
                    var boDong=PhongCachLichHen.nut("Bỏ",false);GiaoDienChung.nutNguyHiem(boDong);
                    boDong.setToolTipText("Bỏ dịch vụ "+row.ten());
                    boDong.addActionListener(e->{dong.remove(viTri);nap(null,-1);dienDong();daDoi();});
                    var dv=danhMuc.stream().filter(x->x.getMaDV().equals(row.maDV())).findFirst().orElse(null);
                    suaDong.setVisible(dv==null||!dv.isMotLanCoDinh());
                    for(var nut:List.of(suaDong,boDong))nut.setPreferredSize(new Dimension(52,34));
                    suaDong.setEnabled(!khoa);boDong.setEnabled(!khoa);
                    bang.add(hangBaoGia(row.ten(),Objects.toString(row.hienThiPhamVi(),"—"),
                            Integer.toString(row.soLuong()),hienTien(row.thanhTien()),GiaoDienChung.hang(suaDong,boDong),false));
                }
            }
            buoi.capNhatDichVu(dong.stream().map(r->danhMuc.stream().filter(d->d.getMaDV().equals(r.maDV())).findFirst()
                    .orElseGet(()->new DichVu(r.maDV(),r.ten(),r.donVi(),r.donGia(),30,"",false))).toList(),dong);
            bang.revalidate();bang.repaint();
        }

    }

    private static JButton nutSuaDichVu(Runnable sua){
        var nut=PhongCachLichHen.nutBieuTuong("✎","Sửa dịch vụ",false);
        nut.addActionListener(e->sua.run());
        return nut;
    }

    private static JLabel nhanKhoa(){
        var l=new JLabel("",BieuTuongMenu.KHOA,SwingConstants.RIGHT);
        l.setForeground(GiaoDienChung.PHU);
        l.setToolTipText("Đã khóa theo trạng thái điều trị");
        l.getAccessibleContext().setAccessibleName(l.getToolTipText());
        return l;
    }

    private static JPanel hangDichVu(String ten,String gia,Component nut,boolean dau){
        var p=new JPanel(new GridBagLayout());
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setBackground(dau?Color.decode("#EDF2F5"):Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,GiaoDienChung.VIEN),
                BorderFactory.createEmptyBorder(5,8,5,8)));
        var c=new GridBagConstraints();c.gridy=0;c.anchor=GridBagConstraints.CENTER;c.fill=GridBagConstraints.HORIZONTAL;
        c.weightx=1;c.insets=new Insets(0,0,0,10);
        var label=PhongCachLamSang.vanBan(ten,13,dau);
        p.add(label,c);
        c.gridx=1;c.weightx=0;
        var g=GiaoDienChung.chu(gia,12,dau);g.setHorizontalAlignment(SwingConstants.RIGHT);
        g.setBorder(BorderFactory.createEmptyBorder(0,0,0,6));
        g.setPreferredSize(new Dimension(Math.max(104,g.getPreferredSize().width),g.getPreferredSize().height));
        p.add(g,c);
        c.gridx=2;c.insets=new Insets(0,0,0,0);
        var o=new JPanel(new FlowLayout(FlowLayout.RIGHT,3,0));o.setOpaque(false);
        if(nut!=null)o.add(nut);
        o.setPreferredSize(new Dimension(88,Math.max(20,o.getPreferredSize().height)));
        p.add(o,c);
        return p;
    }

    private static JPanel hangBaoGia(String ten,String phamVi,String sl,String gia,Component nut,boolean tieuDe){
        var p=new JPanel(new GridBagLayout());
        p.setBackground(tieuDe?Color.decode("#F1F5F8"):Color.WHITE);
        p.setBorder(BorderFactory.createMatteBorder(0,0,1,0,GiaoDienChung.VIEN));
        Component[] o={nhanDai(ten),nhanDai(phamVi),GiaoDienChung.chu(sl,13,false),GiaoDienChung.chu(gia,13,tieuDe),nut};
        int[] rong={130,110,35,105,128};
        for(int i=0;i<o.length;i++){
            o[i].setPreferredSize(new Dimension(rong[i],o[i].getPreferredSize().height));
            var g=new GridBagConstraints();
            g.gridx=i;g.weightx=i<2?1:0;g.fill=GridBagConstraints.HORIZONTAL;g.insets=new Insets(3,7,3,7);
            p.add(o[i],g);
        }
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,p.getPreferredSize().height));
        return p;
    }

    public static DongBaoGiaDieuTri dongGia(DichVu d,Set<Integer> rang,String ham,int sl,BigDecimal ngoaiLe,String lyDo){
        if(d.getPhamVi().hamCoDinh()!=null){
            ham=d.getPhamVi().hamCoDinh();
            sl=1;
        }
        var chiTiet=d.giaRangDaCauHinh(rang);
        BigDecimal gia=d.getDonGia();
        if(ngoaiLe!=null){
            chiTiet=new TreeMap<>();
            for(int n:rang)chiTiet.put(n,ngoaiLe);
            gia=ngoaiLe;
        }else if(d.isGiaTheoNhomRang()){
            gia=chiTiet.isEmpty()||chiTiet.size()!=rang.size()?null:chiTiet.values().iterator().next();
        }else if(gia!=null&&gia.signum()==0&&!d.isTheoDoiTrongPhacDo())gia=null;
        return new DongBaoGiaDieuTri(d.getMaDV(),d.getTenDV(),d.getDonViTinh(),gia,
                d.tinhTheoRang()?rang.size():sl,d.getPhamVi(),rang,ham,chiTiet,ngoaiLe,lyDo);
    }

    private static BigDecimal tongTien(List<DongBaoGiaDieuTri> ds){
        if(ds.stream().anyMatch(r->r.thanhTien()==null))return null;
        return ds.stream().map(DongBaoGiaDieuTri::thanhTien).reduce(BigDecimal.ZERO,BigDecimal::add);
    }

    private static boolean canRang(DichVu d){return d.tinhTheoRang()||d.getPhamVi()==DichVu.PhamVi.RANG;}
    private static String hienTien(BigDecimal tien){return tien==null?"Chưa cấu hình giá":ThoiGian.tien(tien);}
    private static String ngay(LocalDate d){return d==null?"Chưa xác định thời gian":NGAY.format(d);}
    private static String noiDung(String s){return s==null||s.isBlank()?"—":s;}

    static JLabel nhanDai(String s){return GiaoDienChung.chu(html(s),13,false);}
    static String html(String s,int rong){
        return "<html><div style='width:"+rong+"px'>"+escape(s).replace("\n","<br>")+"</div></html>";
    }
    private static String html(String s){
        return "<html>"+escape(s).replace("\n","<br>")+"</html>";
    }
    private static String escape(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}

    private static JPanel the(String ten,JComponent noi){
        var p=PhongCachLichHen.card();
        p.add(GiaoDienChung.chu(ten,17,true),BorderLayout.NORTH);p.add(noi,BorderLayout.CENTER);return p;
    }
    private static JPanel canh(Component trai,Component phai){
        var p=new JPanel(new BorderLayout(10,0));p.setOpaque(false);
        p.add(trai,BorderLayout.CENTER);p.add(phai,BorderLayout.EAST);return p;
    }
    private static JScrollPane cuon(JComponent noi){
        var top=new JPanel(new BorderLayout());top.setOpaque(false);top.add(noi,BorderLayout.NORTH);
        var p=new JScrollPane(top,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        p.setBorder(null);p.setOpaque(false);p.getViewport().setOpaque(false);p.getVerticalScrollBar().setUnitIncrement(24);
        return p;
    }
    private static void muc(JPopupMenu m,String ten,boolean cho,Runnable viec){
        var i=new JMenuItem(ten);i.setEnabled(cho);i.addActionListener(e->viec.run());m.add(i);
    }
    static Icon chevron(boolean mo){
        return new Icon(){
            public int getIconHeight(){return 14;}
            public int getIconWidth(){return 14;}
            public void paintIcon(Component c,Graphics g,int x,int y){
                var h=(Graphics2D)g.create();
                h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                h.setColor(GiaoDienChung.PHU);h.setStroke(new BasicStroke(1.6f));
                h.drawPolyline(new int[]{x+3,x+7,x+11},mo?new int[]{y+9,y+5,y+9}:new int[]{y+5,y+9,y+5},3);
                h.dispose();
            }
        };
    }
}
