package iuh.se.nhom19.gui.letan.lichhen;

import iuh.se.nhom19.entity.enums.*;

import java.awt.*;
import java.time.*;
import java.time.format.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.hosobenhan.HoSoBenhNhanBUS;
import iuh.se.nhom19.bus.tiepnhan.TiepNhanBUS;
import iuh.se.nhom19.bus.tiepnhan.TiepNhanBUS.HoSoTraCuu;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.utils.validation.QuyTacDatLich;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.entity.enums.TrangThaiLichHen;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.TimSDTGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.support.help.TroGiupGUI;

/** Trang lịch toàn chiều rộng, form trong dialog; giữ toàn bộ nghiệp vụ ở BUS. */
public class TiepNhanLichHenGUI extends JPanel {
    private final TiepNhanBUS bus;
    private final DeXuatTaiKhamBUS deXuatBUS;
    private final JButton btnChoDatLich=PhongCachLichHen.nut("Chờ đặt lịch",false);
    private final JLabel badgeChoDatLich=new JLabel("",SwingConstants.CENTER){
        @Override protected void paintComponent(Graphics g){
            var h=(Graphics2D)g.create();
            h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            h.setColor(getBackground());
            h.fillRoundRect(0,0,getWidth(),getHeight(),getHeight(),getHeight());
            h.dispose();
            super.paintComponent(g);
        }
    };
    private final Timer nhipCapNhatBadge=new Timer(15000,e->taiBadge());
    private boolean dangTaiBadge, canTaiLaiBadge;
    private final JLabel tieuDeTrang=GiaoDienChung.chu("Tiếp nhận & Lịch hẹn",25,true);
    private final JLabel lichNgayTrong=GiaoDienChung.chu(" ",15,true);
    private final JLabel lichTuanTrong=GiaoDienChung.chu(" ",15,true);
    private static final DateTimeFormatter GIO_LICH=DateTimeFormatter.ofPattern("HH:mm");
    private final PhienDangNhap phien;
    private JDialog hopThoai;
    private final JLabel tieuDeHopThoai=GiaoDienChung.chu("",22,true);
    private final JButton btnChiTiet=PhongCachLichHen.nut("Xem chi tiết",false);
    private final JPanel chanForm=new JPanel(new BorderLayout(12,10));
    private final JPanel ngayCards=new JPanel(new CardLayout()),tuanCards=new JPanel(new CardLayout());
    private final JLabel thongBaoTrang=GiaoDienChung.chu(" ",12,false);
    private final JLabel thongTinChon=GiaoDienChung.chu("Chọn một lịch để xem chi tiết hoặc tiếp nhận",13,false);
    private final JLabel soLich=GiaoDienChung.chu("0 lịch hẹn",12,false);
    private final JTabbedPane tabLich = new JTabbedPane() {
        @Override public void updateUI() {
            // Nút Lịch ngày/Lịch tuần ở thanh thao tác điều khiển các trang này.
            setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
                @Override protected int calculateTabAreaHeight(int viTri, int soHang, int caoTab) { return 0; }
                @Override protected void paintTabArea(Graphics g, int viTri, int chon) { }
                @Override protected void paintContentBorder(Graphics g, int viTri, int chon) { }
            });
        }
    };
    private final JButton btnDong=PhongCachLichHen.nut("Đóng",false);
    private int hangHover=-1;

    private List<LichHen> danhSach = new ArrayList<>();
    private List<PhanCong> danhSachCa = new ArrayList<>();
    private List<LichHen> lichTrongNgay = new ArrayList<>();
    private final JComboBox<DichVu> cboDichVu = new JComboBox<>();
    private List<DichVu> danhMucDichVu=new ArrayList<>();
    private final DefaultListModel<DichVuLichHen> dichVuChon = new DefaultListModel<>();
    private final JList<DichVuLichHen> lstDichVu = new JList<>(dichVuChon);
    private final JButton btnThemDV = GiaoDienChung.nut("Thêm dịch vụ", true),
            btnBoDV = GiaoDienChung.nut("Bỏ dịch vụ", false);
    private final JLabel lblThoiLuong = GiaoDienChung.chu("Chưa chọn dịch vụ", 11, false);
    private LichHen lichDangChon;
    private DeXuatTaiKham deXuatDangChon;
    private enum CheDo { VIEW, CREATE, EDIT, TIEP_NHAN_HEN, TIEP_NHAN_KHONG_HEN }
    private enum TrangThaiTra { CHUA_XAC_MINH, DANG_TRA, KHONG_TIM_THAY, CHO_CHON, DA_CHON }
    private CheDo cheDo = CheDo.VIEW;
    private TrangThaiTra trangThaiTra = TrangThaiTra.CHUA_XAC_MINH;
    private HoSoTraCuu hoSoDaChon;
    private boolean dangGhi;
    private final java.util.Map<JTextField, Boolean> oNhapKhiGhi = new java.util.IdentityHashMap<>();
    private boolean gioiTinhKhiGhi;
    private String banNhapGoc = "";
    private int lanTaiLich, lanTaiCa, lanTraHoSo;
    private List<LichHen> lichTrongTuan = new ArrayList<>();
    private final JComboBox<String> cboLocNhaSi = new JComboBox<>(new String[] { "Tất cả nha sĩ" });
    private final JTextField txtLocSDT = new JTextField();
    private final JComboBox<String> cboLocTrangThai = new JComboBox<>(
            new String[] { "Chờ tiếp nhận", "Đã tiếp nhận", "Đã hủy", "Tất cả trạng thái" });
    private final JLabel lblTuan = GiaoDienChung.chu(" ", 14, true);
    private final DefaultTableModel bangTuan = new DefaultTableModel(0, 7) {
        public boolean isCellEditable(int h, int c) {
            return false;
        }
    };
    private final JTable tblTuan = new JTable(bangTuan);
    private LocalDate dauTuan = ThoiGian.homNay().with(DayOfWeek.MONDAY);
    private final JTextField txtNgayXem = new BoChonNgay();

    private final DateTimeFormatter dinhDang = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private final JPanel vungForm = new JPanel(new BorderLayout());
    private final JPanel vungNutLich = new JPanel(new BorderLayout());
    private final JLabel lblThongBao = GiaoDienChung.chu(" ", 11, false);
    private int lanThongBao;
    private final JLabel lblHoSo = GiaoDienChung.chu("Chưa xác minh", 11, false);
    private final JButton btnTraHoSo = PhongCachLichHen.nut("Tra cứu SĐT", true);
    private final JButton btnTaoPhieu = PhongCachLichHen.nut("Tạo phiếu khám", true);
    private final JComboBox<HoSoTraCuu> cboKetQuaHoSo = new JComboBox<>();
    private final JPanel vungKetQuaHoSo = PhongCachLichHen.oNhap("Chọn bệnh nhân khớp với SĐT", cboKetQuaHoSo);
    private final JTextField txtHoTen = new JTextField(), txtSDT = new JTextField();
    private final BoChonNgay txtNgay = new BoChonNgay();
    private final JTextField txtPhong = new JTextField();
    private final JTextField txtKetThuc = new JTextField(), txtLyDo = new JTextField();
    private final BoChonNgay txtNgaySinh = new BoChonNgay(LocalDate.of(2000, 1, 1));
    private final JTextField txtDiaChi = new JTextField();
    private final JComboBox<String> cboNhaSi = new JComboBox<>(), cboCa = new JComboBox<>();
    private final JComboBox<String> cboGio = new JComboBox<>();
    private final JComboBox<String> cboGioiTinh = new JComboBox<>(new String[] { "Chọn giới tính", "Nam", "Nữ" });
    private final JButton btnThem = PhongCachLichHen.nut("Đặt lịch mới", true);
    private final JButton btnSua = PhongCachLichHen.nut("Sửa lịch", false);
    private final JButton btnMoi = GiaoDienChung.nut("Làm mới", false);
    private final JButton btnLuu = PhongCachLichHen.nut("Xác nhận đặt lịch", true);
    private final JButton btnHuy = GiaoDienChung.nut("Hủy lịch", false);
    private final JButton btnHuyTrang = PhongCachLichHen.nut("Hủy lịch", false);
    private final JButton btnTiepNhan = GiaoDienChung.nut("Tiếp nhận", true);
    private final JButton btnDeXuatHoSo=PhongCachLichHen.nut("Xem đề xuất tái khám",false);
    private final DefaultTableModel bangNgay = new DefaultTableModel(
            new String[] { "STT", "Giờ hẹn", "Khách hàng", "SĐT", "Nha sĩ", "Phòng", "Trạng thái","Nội dung khám" }, 0) {
        public boolean isCellEditable(int hang, int cot) {
            return false;
        }
    };
    private final JTable tblNgay = new JTable(bangNgay);
    private boolean dangDienDuLieu;

    public TiepNhanLichHenGUI(PhienDangNhap phien) {
        this(phien,new TiepNhanBUS(phien));
    }

    // Package-private injection point used only by GUI tests outside src.
    TiepNhanLichHenGUI(PhienDangNhap phien,TiepNhanBUS nguonBUS) {
        this.bus=nguonBUS;
        this.phien=phien;
        this.deXuatBUS=new DeXuatTaiKhamBUS(phien);
        btnDeXuatHoSo.setVisible(false);
        btnDeXuatHoSo.addActionListener(e->{
            if(!dangGhi&&hoSoDaChon!=null)moDeXuat(hoSoDaChon.benhNhan().getSoDienThoai());
        });
        vungNutLich.setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        setBackground(GiaoDienChung.NEN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        cboNhaSi.addItem("Chọn nha sĩ");
        cboCa.addItem("Chọn ca");
        cboDichVu.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f) {
                return super.getListCellRendererComponent(l,v instanceof DichVu d ? d.getTenDV()+" ("+d.getThoiGianThucHien()+" phút · "+java.text.NumberFormat.getIntegerInstance(java.util.Locale.forLanguageTag("vi-VN")).format(d.getDonGia())+" đ tham khảo)" : "-- Chọn dịch vụ --",i,s,f);
            }
        });
        cboKetQuaHoSo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                if (v instanceof HoSoTraCuu k) {
                    BenhNhan b = k.benhNhan();
                    v = b.getHoTen() + " · " + b.getMaBN()
                            + (b.getNgaySinh() == null ? "" : " · " + b.getNgaySinh().format(dinhDang));
                } else v = "Chọn đúng bệnh nhân";
                return super.getListCellRendererComponent(l, v, i, s, f);
            }
        });
        cboKetQuaHoSo.addActionListener(e -> {
            if (dangDienDuLieu || dangGhi || !vungKetQuaHoSo.isVisible()) return;
            chonKetQua((HoSoTraCuu) cboKetQuaHoSo.getSelectedItem());
        });
        PhongCachLichHen.ganIcon(btnTraHoSo,BieuTuongMenu.TIM_KIEM);
        txtSDT.putClientProperty("JTextField.placeholderText","Nhập 10 số điện thoại");
        btnTraHoSo.addActionListener(e -> capNhatHoSo());
        btnTaoPhieu.addActionListener(e -> taoPhieuKham());
        txtSDT.putClientProperty("JTextField.placeholderText", "Nhập 10 số điện thoại");
        txtSDT.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void doi() {
                if (dangDienDuLieu || dangGhi)
                    return;
                if (hoSoDaChon != null || cheDo == CheDo.TIEP_NHAN_KHONG_HEN)
                    txtHoTen.setText("");
                if (cheDo == CheDo.TIEP_NHAN_KHONG_HEN) {
                    txtNgaySinh.setText("");
                    cboGioiTinh.setSelectedIndex(0);
                    txtDiaChi.setText("");
                }
                datLaiTraCuu();
                capNhatNhapBenhNhan();
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { doi(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { doi(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { doi(); }
        });
        txtSDT.addActionListener(e -> btnTraHoSo.doClick(0));
        TimSDTGUI.goiYHoSo(txtSDT,new HoSoBenhNhanBUS(phien)::layDanhSach,
                () -> !dangDienDuLieu && !dangGhi && deXuatDangChon==null,
                this::capNhatHoSo, loi -> ghiTrangThaiHoSo("Chưa tải được gợi ý SĐT.", GiaoDienChung.DO));
        txtHoTen.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { capNhatNutLuu(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { capNhatNutLuu(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { capNhatNutLuu(); }
        });
        btnThemDV.addActionListener(e -> {
            if (dangGhi || !dangDatLich()) return;
            DichVu d = (DichVu)cboDichVu.getSelectedItem();
            if (d == null) return;
            for (int i=0;i<dichVuChon.size();i++)
                if (dichVuChon.get(i).getMaDV().equals(d.getMaDV())) {
                    thongBao("Dịch vụ đã có trong danh sách dự kiến."); return;
                }
            dichVuChon.addElement(new DichVuLichHen(d.getMaDV(),d.getTenDV(),d.getThoiGianThucHien()));
            cboDichVu.setSelectedItem(null);
            xoaThongBao(); capNhatDichVu();
        });
        btnBoDV.addActionListener(e -> {
            if (dangGhi || !dangDatLich()) return;
            if (lstDichVu.getSelectedIndex()>=0) dichVuChon.remove(lstDichVu.getSelectedIndex());
            xoaThongBao(); capNhatDichVu();
        });
        cboDichVu.addActionListener(e->btnThemDV.setEnabled(!dangGhi&&cboDichVu.isEnabled()&&cboDichVu.getSelectedItem()!=null));
        lstDichVu.addListSelectionListener(e->btnBoDV.setEnabled(!dangGhi&&lstDichVu.isEnabled()&&lstDichVu.getSelectedIndex()>=0));
        lstDichVu.setCellRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> l,Object v,int index,boolean selected,boolean focus){
                super.getListCellRendererComponent(l,v,index,selected,focus);
                if(v instanceof DichVuLichHen d){String gia=danhMucDichVu.stream().filter(x->x.getMaDV().equals(d.getMaDV())).map(x->ThoiGian.tien(x.getDonGia())).findFirst().orElse("");setText(d.getTenDV()+" · "+d.getThoiLuong()+" phút"+(gia.isEmpty()?"":" · "+gia+" tham khảo"));setToolTipText(getText());}
                if (!l.isEnabled()) {
                    // VIEW khóa chọn dòng nhưng danh sách dịch vụ vẫn cần dễ đọc.
                    setEnabled(true);
                    setForeground(GiaoDienChung.CHU);
                }
                setBorder(new EmptyBorder(6,10,6,10));return this;
            }
        });
        JPanel trai = new JPanel(new BorderLayout(0,16));
        trai.setOpaque(false);
        JTabbedPane tab=tabLich;
        JPanel ngay=new JPanel(new BorderLayout());ngay.setOpaque(false);
        JTextField ngayXem=txtNgayXem;ngayXem.setText(ThoiGian.homNay().format(dinhDang));
        JTextField soLoc=txtLocSDT;
        soLoc.putClientProperty("JTextField.placeholderText","Tìm theo số điện thoại");
        soLoc.setToolTipText("Nhập một phần số điện thoại.");
        var chonNgay=new JPanel(new BorderLayout(4,0));
        chonNgay.setOpaque(false);
        var nutDoiNgay=new ArrayList<JButton>();
        for(int lech:new int[]{-1,1}){
            var nut=PhongCachLichHen.nut(lech<0?"‹":"›",false);
            nut.setMargin(new Insets(0,4,0,4));
            nut.setPreferredSize(new Dimension(30,40));
            nut.setToolTipText(lech<0?"Ngày trước":"Ngày sau");
            nut.getAccessibleContext().setAccessibleName(nut.getToolTipText());
            nut.addActionListener(e->{if(!dangGhi&&ngayXem instanceof BoChonNgay o&&o.getNgay()!=null){
                o.setNgay(o.getNgay().plusDays(lech));
                o.postActionEvent();
            }});
            chonNgay.add(nut,lech<0?BorderLayout.WEST:BorderLayout.EAST);
            nutDoiNgay.add(nut);
        }
        JPanel loc=PhongCachLichHen.card();loc.setBorder(new EmptyBorder(8,12,8,12));
        var oNgay=PhongCachLichHen.oNhap("Ngày xem",ngayXem);
        oNgay.remove(ngayXem);
        chonNgay.add(ngayXem);
        oNgay.add(chonNgay);
        loc.add(PhongCachLichHen.hang(PhongCachLichHen.oNhap("Tìm kiếm SĐT",soLoc),
            oNgay,PhongCachLichHen.oNhap("Nha sĩ",cboLocNhaSi),
            PhongCachLichHen.oNhap("Trạng thái",cboLocTrangThai)),BorderLayout.CENTER);
        JButton xoaLoc=PhongCachLichHen.nut("Xóa lọc",false);
        xoaLoc.addActionListener(e->{if(dangGhi)return;txtLocSDT.setText("");cboLocNhaSi.setSelectedIndex(0);cboLocTrangThai.setSelectedIndex(0);xoaThongBao();locDanhSach();});
        JPanel locNut=new JPanel(new BorderLayout());locNut.setOpaque(false);locNut.add(xoaLoc,BorderLayout.SOUTH);loc.add(locNut,BorderLayout.EAST);
        PhongCachLichHen.bang(tblNgay,false);
        tblNgay.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblNgay.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean selected,boolean focus,int row,int col){
                super.getTableCellRendererComponent(t,v,selected,false,row,col);
                setBorder(new EmptyBorder(10,12,10,12));setForeground(GiaoDienChung.CHU);
                setBackground(selected?Color.decode("#EDF7F8"):row==hangHover?GiaoDienChung.NEN:Color.WHITE);
                String tenCot = t.getColumnName(col);
                setFont(t.getFont().deriveFont("Khách hàng".equals(tenCot) ? Font.BOLD : Font.PLAIN));
                setHorizontalAlignment("Phòng".equals(tenCot) ? CENTER : LEFT);
                setToolTipText(v==null?null:v.toString());return this;
            }
        });
        tblNgay.getColumn("Trạng thái").setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean selected,boolean focus,int row,int col){
                super.getTableCellRendererComponent(t,v,selected,false,row,col);
                String value=String.valueOf(v);Color mau=GiaoDienChung.mauTrangThai(v);
                setForeground(mau);setBackground(selected?Color.decode("#EDF7F8"):row==hangHover?GiaoDienChung.NEN:Color.WHITE);
                setFont(t.getFont().deriveFont(Font.BOLD,12f));setBorder(new EmptyBorder(10,12,10,12));setToolTipText(value);return this;
            }
        });
        tblNgay.addMouseMotionListener(new java.awt.event.MouseMotionAdapter(){public void mouseMoved(java.awt.event.MouseEvent e){int row=tblNgay.rowAtPoint(e.getPoint());if(row!=hangHover){hangHover=row;tblNgay.repaint();}}});
        tblNgay.addMouseListener(new java.awt.event.MouseAdapter(){public void mouseExited(java.awt.event.MouseEvent e){hangHover=-1;tblNgay.repaint();}public void mouseClicked(java.awt.event.MouseEvent e){if(e.getClickCount()==2&&tblNgay.getSelectedRow()>=0)moChiTiet();}});
        int[] rong={110,140,110,120,60,120,340};
        int[] rongToiThieu={94,100,98,100,68,138,106};
        tblNgay.setRowHeight(48);
        PhongCachLichHen.canChieuCaoDong(tblNgay,"Nội dung khám");
        PhongCachLichHen.cotSoThuTu(tblNgay);
        for(int i=0;i<rong.length;i++){
            TableColumn cot=tblNgay.getColumnModel().getColumn(i+1);
            cot.setPreferredWidth(rong[i]);
            cot.setMinWidth(rongToiThieu[i]);
        }
        ngayCards.setOpaque(false);ngayCards.add(PhongCachLichHen.cuonBang(tblNgay),"BANG");lichNgayTrong.setHorizontalAlignment(SwingConstants.CENTER);ngayCards.add(lichNgayTrong,"TRONG");
        JPanel theBang=PhongCachLichHen.card();
        JPanel dauBang=new JPanel(new BorderLayout());dauBang.setOpaque(false);dauBang.add(GiaoDienChung.chu("Lịch hẹn theo ngày",16,true),BorderLayout.WEST);dauBang.add(soLich,BorderLayout.EAST);
        theBang.add(dauBang,BorderLayout.NORTH);theBang.add(ngayCards,BorderLayout.CENTER);ngay.add(theBang,BorderLayout.CENTER);
        tab.addTab("Lịch ngày",ngay);tab.addTab("Lịch tuần",taoLichTuan());
        JPanel nutCheDo=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));nutCheDo.setOpaque(false);
        JButton tabNgay=PhongCachLichHen.nutTab("Lịch ngày",BieuTuongMenu.LICH_HEN),
                tabTuan=PhongCachLichHen.nutTab("Lịch tuần",BieuTuongMenu.LICH);
        nutCheDo.add(tabNgay);nutCheDo.add(tabTuan);
        Runnable doiTab = () -> {
            PhongCachLichHen.tabGon(tabNgay, tab.getSelectedIndex() == 0);
            PhongCachLichHen.tabGon(tabTuan, tab.getSelectedIndex() == 1);
            nutDoiNgay.forEach(n->n.setVisible(tab.getSelectedIndex()==0));
        };
        tabNgay.addActionListener(e -> tab.setSelectedIndex(0));
        tabTuan.addActionListener(e -> tab.setSelectedIndex(1));
        tab.addChangeListener(e -> {
            doiTab.run();
            boChonLich();
            xoaThongBao();
        });
        doiTab.run();
        JPanel dauTrang=new JPanel(new BorderLayout(16,16));dauTrang.setOpaque(false);
        dauTrang.add(tieuDeTrang,BorderLayout.CENTER);
        JButton khongHen=PhongCachLichHen.nut("Tiếp nhận không hẹn",false);
        JPanel hanhDong=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));hanhDong.setOpaque(false);hanhDong.add(nutChoDatLich());hanhDong.add(khongHen);hanhDong.add(btnThem);
        PhongCachLichHen.ganIcon(btnChoDatLich,BieuTuongMenu.CA);
        PhongCachLichHen.ganIcon(khongHen,BieuTuongMenu.TIEP_NHAN);
        PhongCachLichHen.ganIcon(btnThem,BieuTuongMenu.THEM_LICH);
        dauTrang.add(hanhDong,BorderLayout.EAST);
        add(dauTrang, BorderLayout.NORTH);
        JPanel trenBang = new JPanel(new BorderLayout(0, 12));
        trenBang.setOpaque(false);
        trenBang.add(nutCheDo, BorderLayout.NORTH);
        trenBang.add(loc, BorderLayout.CENTER);
        trai.add(trenBang, BorderLayout.NORTH);
        trai.add(tab, BorderLayout.CENTER);
        add(trai, BorderLayout.CENTER);
        JPanel duoi=PhongCachLichHen.card();duoi.setBorder(new EmptyBorder(5,12,5,12));
        JPanel moTaChon=GiaoDienChung.doc();moTaChon.add(thongTinChon);moTaChon.add(Box.createVerticalStrut(6));moTaChon.add(thongBaoTrang);duoi.add(moTaChon,BorderLayout.CENTER);
        JButton chiTiet=btnChiTiet;chiTiet.addActionListener(e->moChiTiet());
        JPanel tacVu=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));tacVu.setOpaque(false);tacVu.add(chiTiet);
        for(JButton goc:new JButton[]{btnSua,btnHuy,btnTiepNhan}){
            JButton banSao = goc == btnHuy ? btnHuyTrang : PhongCachLichHen.nut(goc.getText(), goc == btnTiepNhan);
            if (goc == btnHuy)
                GiaoDienChung.nutNguyHiem(banSao);
            banSao.addActionListener(e->goc.doClick());goc.addPropertyChangeListener("enabled",e->banSao.setEnabled(goc.isEnabled()));banSao.setEnabled(false);tacVu.add(banSao);
        }
        duoi.add(tacVu,BorderLayout.EAST);add(duoi,BorderLayout.SOUTH);
        btnDong.addActionListener(e->dongHopThoai());
        for(JButton b:new JButton[]{btnSua,btnLuu,btnMoi,btnHuy,btnTiepNhan,btnThemDV,btnBoDV})PhongCachLichHen.caoNut(b);
        lblThongBao.addPropertyChangeListener("text",e->{thongBaoTrang.setText(lblThongBao.getText());thongBaoTrang.setForeground(lblThongBao.getForeground());});
        btnChoDatLich.addActionListener(e->moDeXuat(null));
        GiaoDienChung.nutNguyHiem(btnHuy);
        txtPhong.setEditable(false);
        txtKetThuc.setEditable(false);
        txtNgay.setChanNgayQuaKhu(true);
        txtNgay.setText(ThoiGian.homNay().format(dinhDang));
        cboGio.addActionListener(e -> {
            if (!dangDienDuLieu && !dangGhi)
                xoaThongBao();
            capNhatGio();
        });
        cboCa.addActionListener(e -> {
            if (!dangDienDuLieu) {
                xoaThongBao();
                dienNhaSiTheoCa();
            }
        });
        tblNgay.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || dangDienDuLieu || dangGhi)
                return;
            int hang = tblNgay.getSelectedRow();
            if (hang >= 0)
                chonLich(danhSach.get(tblNgay.convertRowIndexToModel(hang)));
            else if (tab.getSelectedIndex() == 0)
                boChonLich();
        });
        btnThem.addActionListener(e -> themMoi());
        btnSua.addActionListener(e -> moSuaLich());
        btnMoi.addActionListener(e -> {
            LichHen goc = lichDangChon;
            if (goc == null) {
                themMoi();
            } else if (chonLich(goc)) {
                moSuaLich();
            }
        });
        btnLuu.addActionListener(e -> {
            if (dangGhi || !dangDatLich() || !kiemTraLienHe())
                return;
            try {
                if(tongPhutChon()<=0)throw new IllegalArgumentException("Chọn dịch vụ hoặc mở buổi tái khám từ Chờ đặt lịch.");
                LichHen h = new LichHen();
                h.setMaLH(lichDangChon == null ? null : lichDangChon.getMaLH());
                h.setMaDX(lichDangChon != null ? lichDangChon.getMaDX()
                        : deXuatDangChon == null ? null : deXuatDangChon.maDX());
                h.setHoTen(txtHoTen.getText().trim());
                h.setSoDienThoai(txtSDT.getText());
                if (cheDo == CheDo.CREATE && hoSoDaChon != null)
                    h.setMaBN(hoSoDaChon.benhNhan().getMaBN());
                if (txtNgay.getNgay() == null)
                    throw new IllegalArgumentException("Chọn ngày hẹn.");
                h.setNgayHen(txtNgay.getNgay());
                PhanCong ca = caDangChon();
                if (cboGio.getSelectedItem() == null)
                    throw new IllegalArgumentException("Không còn khoảng trống đủ thời lượng dịch vụ. Chọn ca hoặc nha sĩ khác.");
                h.setGioBatDau(LocalTime.parse((String) cboGio.getSelectedItem()));
                h.setLyDoKham(txtLyDo.getText());
                h.setDichVuDuKien(layDichVuChon());
                if(!xacNhan("Lưu lịch cho "+h.getHoTen()+" · "+h.getNgayHen().format(dinhDang)+"\n"+h.getGioBatDau()+" · "+tongPhutChon()+" phút · "+ca.getNhanVien().getHoTen()+"\nDịch vụ dự kiến không phải khoản phải thu.")) return;
                khoaKhiGhi(true);
                thucHien(() -> bus.luuLich(h, ca.getMaPC()), ma -> {
                    khoaKhiGhi(false);
                    xoaFormLich();
                    thongBaoThanhCong("Đã lưu " + ma + " · Ngày hẹn " + h.getNgayHen().format(dinhDang));
                    taiDuLieu();
                }, () -> {
                    khoaKhiGhi(false);
                    capNhatCheDoLich();
                });
            } catch (Exception loi) {
                thongBao(loi.getMessage());
            }
        });
        btnHuy.addActionListener(e -> {
            LichHen lich = lichDangChon;
            if (!dangGhi && lich != null && lich.getTrangThai().conChoTiepNhan()
                    && xacNhan("Hủy lịch " + lich.getMaLH() + " của " + lich.getHoTen()
                    + "?\n" + lich.getNgayHen().format(dinhDang) + " · " + lich.getGioBatDau() + "–"
                    + lich.getGioKetThuc() + "\nLịch sẽ chuyển sang trạng thái Đã hủy.")) {
                String ma = lich.getMaLH();
                khoaKhiGhi(true);
                thucHien(() -> {
                    bus.huyLich(ma);
                    return ma;
                }, x -> {
                    khoaKhiGhi(false);
                    xoaFormLich();
                    thongBaoThanhCong("Đã hủy " + x);
                    taiDuLieu();
                }, () -> {
                    khoaKhiGhi(false);
                    capNhatCheDoLich();
                });
            }
        });
        btnTiepNhan.addActionListener(e -> moTiepNhan(false));
        khongHen.addActionListener(e -> {
            if (dangGhi)
                return;
            if (!choBoNhap()) return;
            moTiepNhan(true);
        });
        soLoc.addActionListener(e -> {
            xoaThongBao();
            locDanhSach();
        });
        TimSDTGUI.khiNhap(soLoc,() -> {
            if (dangGhi) return;
            xoaThongBao();
            locDanhSach();
        });
        cboLocNhaSi.addActionListener(e -> {
            if (!dangDienDuLieu) {
                xoaThongBao();
                locDanhSach();
            }
        });
        cboLocTrangThai.addActionListener(e -> {
            if (!dangGhi)
                xoaThongBao();
            locDanhSach();
        });
        ngayXem.addActionListener(e -> {
            boChonLich();
            xoaThongBao();
            taiDuLieu();
        });
        txtNgay.addActionListener(e -> {
            xoaThongBao();
            taiCa();
        });
        cboNhaSi.addActionListener(e -> {
            if (!dangDienDuLieu) {
                xoaThongBao();
                capNhatCa();
            }
        });
        datLaiTraCuu();
        hienFormLich();
        capNhatCheDoLich();
        taiDuLieu();
        taiCa();
        thucHien(bus::layDichVuDatLich, ds -> {
            danhMucDichVu = ds;
            cboDichVu.addItem(null);
            for (DichVu dv : ds) cboDichVu.addItem(dv);
        });
    }

    private JPanel taoLichTuan() {
        tblTuan.setRowHeight(122);
        tblTuan.setCellSelectionEnabled(true);
        tblTuan.getTableHeader().setReorderingAllowed(false);
        tblTuan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTuan.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean chon, boolean focus, int hang,
                    int cot) {
                super.getTableCellRendererComponent(t, v, chon, false, hang, cot);
                setVerticalAlignment(SwingConstants.TOP);
                setFont(t.getFont().deriveFont(11f));
                setBorder(new EmptyBorder(6, 5, 6, 5));
                setBackground(dauTuan.plusDays(cot).equals(ThoiGian.homNay()) ? Color.decode("#F8FAFC") : Color.WHITE);
                setForeground(GiaoDienChung.CHU);
                if (v instanceof LichHen h) {
                    String trangThai = h.getTrangThai().getTenHienThi();
                    String mau = String.format("#%06X",GiaoDienChung.mauTrangThai(h.getTrangThai().getTenHienThi()).getRGB()&0xFFFFFF);
                    setText("<html>" + h.getGioBatDau().format(GIO_LICH) + "–" + h.getGioKetThuc().format(GIO_LICH) + "<br>" + html(h.getHoTen()) + "<br>"
                            + html(h.getNhaSi().getHoTen()) + "<br><font color='#5B7185'>Nha sĩ</font><br>"
                            + html(h.getMaPhong()) + (h.getMaDX()==null?"":" · Tái khám") + "<br><font color='" + mau
                            + "'>" + trangThai + "</font></html>");
                    setToolTipText(h.getMaLH() + " · " + h.getHoTen() + " · Nha sĩ " + h.getNhaSi().getHoTen() + " · "
                            + h.getMaPhong()+(h.getNhanTaiKham()==null?"":" · "+h.getNhanTaiKham()));
                    if (chon)
                        setBackground(Color.decode("#EDF7F8"));
                } else {
                    setText("");
                    setToolTipText(null);
                }
                return this;
            }
        });
        tblTuan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                int r = tblTuan.rowAtPoint(e.getPoint()), c = tblTuan.columnAtPoint(e.getPoint());
                chonOLichTuan(r, c);
            }
        });
        tblTuan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                int r = tblTuan.getSelectedRow(), c = tblTuan.getSelectedColumn();
                chonOLichTuan(r, c);
            }
        });
        JPanel p = PhongCachLichHen.card();
        JButton truoc = PhongCachLichHen.nut("Tuần trước", false), sau = PhongCachLichHen.nut("Tuần sau", false);
        JPanel dieuHuong = new JPanel(new BorderLayout());
        dieuHuong.setOpaque(false);
        dieuHuong.add(truoc, BorderLayout.WEST);
        lblTuan.setHorizontalAlignment(SwingConstants.CENTER);
        dieuHuong.add(lblTuan, BorderLayout.CENTER);
        dieuHuong.add(sau, BorderLayout.EAST);
        truoc.addActionListener(e -> doiTuan(-1));
        sau.addActionListener(e -> doiTuan(1));
        p.add(dieuHuong, BorderLayout.NORTH);
        PhongCachLichHen.bang(tblTuan,true);
        tuanCards.setOpaque(false);tuanCards.add(PhongCachLichHen.cuonBang(tblTuan),"BANG");
        lichTuanTrong.setHorizontalAlignment(SwingConstants.CENTER);tuanCards.add(lichTuanTrong,"TRONG");p.add(tuanCards,BorderLayout.CENTER);
        dienLichTuan();
        return p;
    }

    private String html(String chu) {
        return chu == null ? "" : chu.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void doiTuan(int so) {
        boChonLich();
        xoaThongBao();
        try {
            txtNgayXem.setText(LocalDate.parse(txtNgayXem.getText(), dinhDang).plusWeeks(so).format(dinhDang));
            taiDuLieu();
        } catch (DateTimeParseException e) {
            thongBao("Ngày xem theo dd/MM/yyyy.");
        }
    }

    private void dienLichTuan() {
        String[] cot = new String[7], thu = { "T2", "T3", "T4", "T5", "T6", "T7", "CN" };
        for (int i = 0; i < 7; i++)
            cot[i] = "<html>" + thu[i] + "<br>" + dauTuan.plusDays(i).format(dinhDang) + "</html>";
        bangTuan.setColumnIdentifiers(cot);
        bangTuan.setRowCount(0);
        List<List<LichHen>> ngay = new ArrayList<>();
        for (int i = 0; i < 7; i++)
            ngay.add(new ArrayList<>());
        for (LichHen h : lichTrongTuan)
            if (hopBoLoc(h))
                ngay.get(h.getNgayHen().getDayOfWeek().getValue() - 1).add(h);
        int soHang = 1;
        for (List<LichHen> ds : ngay) {
            ds.sort(java.util.Comparator.comparing(LichHen::getGioBatDau));
            soHang = Math.max(soHang, ds.size());
        }
        for (int r = 0; r < soHang; r++) {
            Object[] dong = new Object[7];
            for (int c = 0; c < 7; c++)
                if (r < ngay.get(c).size())
                    dong[c] = ngay.get(c).get(r);
            bangTuan.addRow(dong);
        }
        tblTuan.getTableHeader().setPreferredSize(new Dimension(0, 40));
        lblTuan.setText(dauTuan.format(dinhDang) + " – " + dauTuan.plusDays(6).format(dinhDang));
        capNhatTrong();
    }

    private boolean hopBoLoc(LichHen h) {
        boolean daTiepNhan = h.getTrangThai() == TrangThaiLichHen.DA_DEN;
        boolean hopTrangThai = switch (cboLocTrangThai.getSelectedIndex()) {
            case 0 -> h.getTrangThai().conChoTiepNhan();
            case 1 -> daTiepNhan;
            case 2 -> h.getTrangThai() == TrangThaiLichHen.DA_HUY;
            default -> true;
        };
        return hopTrangThai && TimSDTGUI.khop(h.getSoDienThoai(),txtLocSDT.getText().trim()) && (cboLocNhaSi.getSelectedIndex() <= 0
                || (h.getNhaSi().getMaNV() + " · " + h.getNhaSi().getHoTen()).equals(cboLocNhaSi.getSelectedItem()));
    }

    private void locDanhSach() {
        boolean dangDienTruoc = dangDienDuLieu;
        dangDienDuLieu = true;
        try {
            TableRowSorter<DefaultTableModel> sapXep = new TableRowSorter<>(bangNgay);
            sapXep.setSortable(bangNgay.findColumn("STT"), false);
            tblNgay.setRowSorter(sapXep);
            sapXep.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> dong) {
                    return hopBoLoc(danhSach.get(dong.getIdentifier()));
                }
            });
            dienLichTuan();
        } finally {
            dangDienDuLieu = dangDienTruoc;
        }
        // Hai bảng vừa được dựng lại, nên thao tác phải chờ người dùng chọn dòng mới.
        boChonLich();
    }

    private void hienFormLich() {
        xoaThongBao();
        JPanel trai=GiaoDienChung.doc(),phai=GiaoDienChung.doc();
        PhongCachLichHen.them(trai,tieuDeNhom("Bệnh nhân & dịch vụ",BieuTuongMenu.CA_NHAN));
        PhongCachLichHen.them(trai, hangKemNut("Số điện thoại *", txtSDT, btnTraHoSo));
        PhongCachLichHen.them(trai, lblHoSo);
        PhongCachLichHen.them(trai, vungKetQuaHoSo);
        PhongCachLichHen.them(trai,PhongCachLichHen.oNhap("Họ tên bệnh nhân *",txtHoTen));
        PhongCachLichHen.them(trai, hangKemNut("Dịch vụ dự kiến *", cboDichVu, btnThemDV));
        JScrollPane ds=new JScrollPane(lstDichVu);
        ds.setBorder(null);
        lstDichVu.setBackground(Color.WHITE);lstDichVu.setSelectionBackground(Color.decode("#EAF5F6"));lstDichVu.setSelectionForeground(GiaoDienChung.CHU);lstDichVu.setFixedCellHeight(30);
        var trangDv=new JPanel(new CardLayout());
        trangDv.setBorder(BorderFactory.createLineBorder(GiaoDienChung.VIEN));
        trangDv.setPreferredSize(new Dimension(0,114));
        trangDv.setMaximumSize(new Dimension(Integer.MAX_VALUE,114));
        var trong=tieuDeNhom("Chưa chọn dịch vụ",BieuTuongMenu.DICH_VU);
        trong.setHorizontalAlignment(SwingConstants.CENTER);
        trong.setForeground(GiaoDienChung.PHU);
        trangDv.add(trong,"trong");
        trangDv.add(ds,"dichVu");
        Runnable hienDv=()->((CardLayout)trangDv.getLayout()).show(trangDv,dichVuChon.isEmpty()?"trong":"dichVu");
        javax.swing.event.ListDataListener ngheDv=new javax.swing.event.ListDataListener(){
            public void intervalAdded(javax.swing.event.ListDataEvent e){hienDv.run();}
            public void intervalRemoved(javax.swing.event.ListDataEvent e){hienDv.run();}
            public void contentsChanged(javax.swing.event.ListDataEvent e){hienDv.run();}
        };
        trangDv.addHierarchyListener(e->{
            if((e.getChangeFlags()&java.awt.event.HierarchyEvent.DISPLAYABILITY_CHANGED)!=0){
                if(trangDv.isDisplayable()){dichVuChon.addListDataListener(ngheDv);hienDv.run();}
                else dichVuChon.removeListDataListener(ngheDv);
            }
        });
        hienDv.run();
        PhongCachLichHen.them(trai,trangDv);lblThoiLuong.setFont(lblThoiLuong.getFont().deriveFont(Font.BOLD,13f));
        JPanel nutDV = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        nutDV.setOpaque(false);
        nutDV.add(btnBoDV);
        PhongCachLichHen.them(trai, nutDV);
        PhongCachLichHen.them(phai,tieuDeNhom("Thời gian & phòng khám",BieuTuongMenu.CA));
        PhongCachLichHen.them(phai,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày khám *",txtNgay),PhongCachLichHen.oNhap("Ca làm việc *",cboCa)));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Nha sĩ trong ca *",cboNhaSi));
        PhongCachLichHen.them(phai,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Giờ bắt đầu *",cboGio),PhongCachLichHen.oNhap("Kết thúc dự kiến",txtKetThuc)));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Phòng khám · Tự điền theo ca",txtPhong));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Lý do khám",txtLyDo));
        txtPhong.setBackground(GiaoDienChung.NEN);
        txtKetThuc.setBackground(GiaoDienChung.NEN);
        JLabel huongDan=GiaoDienChung.chu("<html>Chỉ hiển thị khung giờ đủ thời lượng dịch vụ.<br><br>Dịch vụ đăng ký là dự kiến. Nha sĩ xác nhận dịch vụ thực hiện khi khám.</html>",12,false);huongDan.setIcon(BieuTuongMenu.GIOI_THIEU);huongDan.setForeground(GiaoDienChung.PHU);PhongCachLichHen.them(phai,huongDan);
        JPanel p=haiCot(trai,phai);datForm(p,vungNutLich);
        capNhatGio();
    }

    private JPanel hangKemNut(String nhan, JComponent oNhap, JButton nut) {
        JPanel hang = new JPanel(new BorderLayout(8, 0));
        hang.setOpaque(false);
        hang.add(PhongCachLichHen.oNhap(nhan, oNhap), BorderLayout.CENTER);
        JPanel benPhai = new JPanel(new BorderLayout());
        benPhai.setOpaque(false);
        benPhai.add(nut, BorderLayout.SOUTH);
        hang.add(benPhai, BorderLayout.EAST);
        hang.setMaximumSize(new Dimension(Integer.MAX_VALUE, hang.getPreferredSize().height));
        return hang;
    }

    private boolean dangDatLich() {
        return cheDo == CheDo.CREATE || cheDo == CheDo.EDIT;
    }

    private boolean dangTiepNhan() {
        return cheDo == CheDo.TIEP_NHAN_HEN || cheDo == CheDo.TIEP_NHAN_KHONG_HEN;
    }

    private void capNhatCheDoLich() {
        boolean khoa = dangGhi || !dangDatLich();
        txtNgay.setEditable(!khoa);
        txtLyDo.setEditable(!khoa);
        cboNhaSi.setEnabled(!khoa);
        cboCa.setEnabled(!khoa);
        cboGio.setEnabled(!khoa);
        cboDichVu.setEnabled(!khoa);
        lstDichVu.setEnabled(!khoa);
        btnThemDV.setEnabled(!khoa&&cboDichVu.getSelectedItem()!=null);
        btnBoDV.setEnabled(!khoa&&lstDichVu.getSelectedIndex()>=0);
        btnMoi.setEnabled(!khoa);
        capNhatNhapBenhNhan();
        btnThem.setEnabled(!dangGhi && cheDo == CheDo.VIEW);
        boolean lichConHieuLuc = lichDangChon != null && lichDangChon.getTrangThai().conChoTiepNhan();
        btnSua.setEnabled(khoa && lichConHieuLuc);
        btnHuy.setEnabled(khoa && lichConHieuLuc);
        btnTiepNhan.setEnabled(khoa && lichConHieuLuc && lichDangChon.getNgayHen().equals(ThoiGian.homNay()));
        btnHuy.setVisible(lichConHieuLuc);
        btnHuyTrang.setVisible(lichConHieuLuc);
        // Chỉ trình bày nhóm thao tác đang dùng, không giữ ba hàng nút bị khóa.
        vungNutLich.removeAll();
        if (cheDo == CheDo.VIEW) {
            if (lichConHieuLuc)
                vungNutLich.add(GiaoDienChung.hang(btnSua, btnHuy, btnTiepNhan));
        } else {
            vungNutLich.add(GiaoDienChung.hang(btnMoi, btnLuu));
        }
        capNhatThongTinChon();
        capNhatGio();
        vungNutLich.revalidate();
        vungNutLich.repaint();
    }

    private void themMoi() {
        if (dangGhi || !choBoNhap())
            return;
        xoaFormLich();
        cheDo = CheDo.CREATE;
        capNhatCheDoLich();
        LocalDate ngay = LocalDate.parse(txtNgayXem.getText(), dinhDang);
        txtNgay.setNgay(ngay.isBefore(ThoiGian.homNay()) ? ThoiGian.homNay() : ngay);
        taiCa();
        banNhapGoc = anhNhap();
        btnLuu.setText("Xác nhận đặt lịch");moHopThoai("Đặt lịch mới");
        txtSDT.requestFocusInWindow();
    }

    /** Sau khi lưu thành công, bỏ chọn cả hai bảng và trả form về trạng thái trắng. */
    private void xoaFormLich() {
        if (hopThoai != null) {
            JDialog cuaSo = hopThoai;
            hopThoai = null;
            cuaSo.dispose();
        }
        deXuatDangChon=null;
        cheDo = CheDo.VIEW;
        datLaiTraCuu();
        lanTaiCa++;
        dangDienDuLieu = true;
        tblNgay.clearSelection();
        tblTuan.clearSelection();
        lichDangChon = null;
        dichVuChon.clear();
        cboDichVu.setSelectedItem(null);
        lblThoiLuong.setText("Chưa chọn dịch vụ");
        txtHoTen.setText("");
        txtSDT.setText("");
        txtNgay.setNgay(null);
        txtLyDo.setText("");
        txtPhong.setText("");
        txtNgaySinh.setText("");
        txtDiaChi.setText("");
        cboGioiTinh.setSelectedIndex(0);
        txtKetThuc.setText("");
        danhSachCa = new ArrayList<>();
        cboNhaSi.removeAllItems();
        cboNhaSi.addItem("Chọn nha sĩ");
        cboCa.removeAllItems();
        cboCa.addItem("Chọn ca");
        cboGio.removeAllItems();
        dangDienDuLieu = false;
        hienFormLich();
        capNhatCheDoLich();
        banNhapGoc = anhNhap();
    }

    private void boChonLich() {
        if (lichDangChon != null && !dangGhi && cheDo == CheDo.VIEW)
            xoaFormLich();
    }

    private void chonOLichTuan(int hang, int cot) {
        if (dangGhi || dangDienDuLieu)
            return;
        if (hang >= 0 && cot >= 0 && tblTuan.getValueAt(hang, cot) instanceof LichHen h)
            chonLich(h);
        else
            boChonLich();
    }

    private void moSuaLich() {
        if (dangGhi || lichDangChon == null || !lichDangChon.getTrangThai().conChoTiepNhan())
            return;
        xoaThongBao();
        if (cheDo == CheDo.VIEW && trangThaiTra == TrangThaiTra.CHUA_XAC_MINH) capNhatHoSo();
        cheDo = CheDo.EDIT;
        capNhatCheDoLich();
        taiCa();
        banNhapGoc = anhNhap();
        btnLuu.setText("Lưu thay đổi");
        moHopThoai("Sửa lịch hẹn");
    }

    private boolean chonLich(LichHen h) {
        if (dangGhi || !choBoNhap())
            return false;
        deXuatDangChon=null;
        cheDo = CheDo.VIEW;
        lanTaiCa++;
        datLaiTraCuu();
        lichDangChon = h;
        dangDienDuLieu = true;
        if(h.getMaDX()!=null){String ma=h.getMaLH();thucHien(()->bus.layDeXuat(h.getMaDX()),dx->{if(lichDangChon!=null&&lichDangChon.getMaLH().equals(ma)){deXuatDangChon=dx;capNhatDichVu();}});}
        txtHoTen.setText(h.getHoTen());
        txtSDT.setText(h.getSoDienThoai());
        txtNgay.setText(h.getNgayHen().format(dinhDang));
        hienCaDaLuu(h);
        txtLyDo.setText(h.getLyDoKham());
        dichVuChon.clear();
        cboDichVu.setSelectedItem(null);
        for (DichVuLichHen d : h.getDichVuDuKien()) dichVuChon.addElement(d);
        lblThoiLuong.setText(dichVuChon.isEmpty() ? "Lịch cũ: chưa lưu dịch vụ dự kiến" : "Tổng: "+tongPhutChon()+" phút");
        dangDienDuLieu = false;
        hienFormLich();
        capNhatCheDoLich();
        return true;
    }

    private void hienCaDaLuu(LichHen h) {
        txtPhong.setText(h.getMaPhong());
        cboCa.removeAllItems();
        cboCa.addItem(h.getPhanCong() == null ? "Chưa xác định ca" : nhanCa(h.getPhanCong()));
        cboNhaSi.removeAllItems();
        cboNhaSi.addItem(h.getNhaSi().getMaNV() + " · " + h.getNhaSi().getHoTen());
        cboGio.removeAllItems();
        cboGio.addItem(h.getGioBatDau().toString());
    }

    private void moTiepNhan(boolean khongHen) {
        if (dangGhi || (!khongHen && (cheDo != CheDo.VIEW || lichDangChon == null
                || !lichDangChon.getTrangThai().conChoTiepNhan()
                || !lichDangChon.getNgayHen().equals(ThoiGian.homNay()))))
            return;
        if (khongHen) xoaFormLich();
        xoaThongBao();
        deXuatDangChon = null;
        cheDo = khongHen ? CheDo.TIEP_NHAN_KHONG_HEN : CheDo.TIEP_NHAN_HEN;
        datLaiTraCuu();
        if (khongHen) txtNgay.setNgay(ThoiGian.homNay());

        JPanel trai = GiaoDienChung.doc(), phai = GiaoDienChung.doc();
        PhongCachLichHen.them(trai,tieuDeNhom("Thông tin bệnh nhân",BieuTuongMenu.CA_NHAN));
        PhongCachLichHen.them(trai, hangKemNut("Số điện thoại *", txtSDT, btnTraHoSo));
        PhongCachLichHen.them(trai, lblHoSo);
        PhongCachLichHen.them(trai, vungKetQuaHoSo);
        if(khongHen)PhongCachLichHen.them(trai,btnDeXuatHoSo);
        PhongCachLichHen.them(trai, PhongCachLichHen.oNhap("Họ tên *", txtHoTen));
        PhongCachLichHen.them(trai, PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày sinh *", txtNgaySinh),
                PhongCachLichHen.oNhap("Giới tính *", cboGioiTinh)));
        PhongCachLichHen.them(trai, PhongCachLichHen.oNhap("Địa chỉ", txtDiaChi));

        PhongCachLichHen.them(phai,tieuDeNhom("Thông tin lần khám",BieuTuongMenu.DICH_VU));
        if (!khongHen)
            PhongCachLichHen.them(phai, GiaoDienChung.chu(lichDangChon.getMaLH() + " · "
                    + lichDangChon.getGioBatDau() + "–" + lichDangChon.getGioKetThuc(), 13, false));
        if(!khongHen&&lichDangChon.getNhanTaiKham()!=null){
            var nhan=GiaoDienChung.chu("<html>"+html(lichDangChon.getNhanTaiKham())+"</html>",13,true);
            nhan.setForeground(GiaoDienChung.CHU_DAO);
            PhongCachLichHen.them(phai,nhan);
        }
        cboNhaSi.setEnabled(khongHen);
        cboCa.setEnabled(khongHen);
        PhongCachLichHen.them(phai, PhongCachLichHen.oNhap("Ca làm việc *", cboCa));
        PhongCachLichHen.them(phai, PhongCachLichHen.oNhap("Nha sĩ trong ca *", cboNhaSi));
        PhongCachLichHen.them(phai, PhongCachLichHen.oNhap("Phòng khám", txtPhong));
        txtLyDo.setEditable(true);
        PhongCachLichHen.them(phai, PhongCachLichHen.oNhap("Lý do khám *", txtLyDo));

        JButton ve = PhongCachLichHen.nut("Về chi tiết lịch", false);
        ve.addActionListener(e -> {
            if (!dangGhi && chonLich(lichDangChon)) moChiTiet();
        });
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nut.setOpaque(false);
        if (!khongHen) nut.add(ve);
        nut.add(btnTaoPhieu);
        datForm(haiCot(trai, phai), nut);
        capNhatNhapBenhNhan();
        if (khongHen) taiCa();
        banNhapGoc = anhNhap();
        if (!khongHen) capNhatHoSo();
        moHopThoai(khongHen ? "Tiếp nhận không hẹn" : "Tiếp nhận lịch hẹn");
    }

    private void taoPhieuKham() {
        if (dangGhi || !dangTiepNhan() || !daXacMinh() || !kiemTraLienHe()) return;
        try {
            BenhNhan b = new BenhNhan();
            b.setHoTen(txtHoTen.getText().trim());
            b.setSoDienThoai(txtSDT.getText());
            if (hoSoDaChon != null) {
                b.setMaBN(hoSoDaChon.benhNhan().getMaBN());
            } else {
                b.setNgaySinh(txtNgaySinh.getNgay());
                if (b.getNgaySinh() == null || b.getNgaySinh().isAfter(ThoiGian.homNay()))
                    throw new IllegalArgumentException("Chọn ngày sinh hợp lệ.");
                if (cboGioiTinh.getSelectedIndex() == 0)
                    throw new IllegalArgumentException("Chọn giới tính.");
                b.setGioiTinh("Nam".equals(cboGioiTinh.getSelectedItem()));
                b.setDiaChi(txtDiaChi.getText().trim());
            }
            boolean coHen = cheDo == CheDo.TIEP_NHAN_HEN;
            String ma = coHen ? lichDangChon.getMaLH() : null;
            String ca = coHen ? lichDangChon.getMaPC() : caDangChon().getMaPC();
            if (ca == null) throw new IllegalArgumentException("Lịch hẹn chưa liên kết được với ca làm việc.");
            String lyDo = txtLyDo.getText().trim();
            if (lyDo.isBlank()) throw new IllegalArgumentException("Nhập lý do khám.");
            if (!xacNhan("Tạo phiếu khám cho " + b.getHoTen() + " · " + b.getSoDienThoai() + "?")) return;
            khoaKhiGhi(true);
            thucHien(() -> bus.tiepNhan(ma, ca, b, lyDo), pk -> {
                khoaKhiGhi(false);
                xoaFormLich();
                thongBaoThanhCong("Đã tạo " + pk.getMaPhieuKham() + " · STT "
                        + String.format("%03d", pk.getSoThuTu()) + " · Chờ khám");
                taiDuLieu();
            }, () -> khoaKhiGhi(false));
        } catch (IllegalArgumentException | DateTimeParseException loi) {
            thongBao(loi.getMessage());
        }
    }

    private void datLaiTraCuu() {
        btnDeXuatHoSo.setVisible(false);
        lanTraHoSo++;
        hoSoDaChon = null;
        trangThaiTra = TrangThaiTra.CHUA_XAC_MINH;
        vungKetQuaHoSo.setVisible(false);
        cboKetQuaHoSo.removeAllItems();
        ghiTrangThaiHoSo("Chưa xác minh", GiaoDienChung.PHU);
    }

    private void ghiTrangThaiHoSo(String noiDung, Color mau) {
        lblHoSo.setText(noiDung);
        lblHoSo.setForeground(mau);
    }

    private boolean daXacMinh() {
        return trangThaiTra == TrangThaiTra.DA_CHON || trangThaiTra == TrangThaiTra.KHONG_TIM_THAY;
    }

    private void capNhatNhapBenhNhan() {
        boolean khachMoi = dangTiepNhan() && trangThaiTra == TrangThaiTra.KHONG_TIM_THAY && !dangGhi;
        boolean nhapSDT = !dangGhi && (cheDo == CheDo.CREATE || cheDo == CheDo.TIEP_NHAN_KHONG_HEN);
        txtSDT.setEditable(nhapSDT);
        btnTraHoSo.setEnabled(nhapSDT && trangThaiTra != TrangThaiTra.DANG_TRA);
        cboKetQuaHoSo.setEnabled(!dangGhi && (cheDo == CheDo.CREATE || dangTiepNhan()));
        txtHoTen.setEditable((cheDo == CheDo.CREATE && hoSoDaChon == null && !dangGhi)
                || (cheDo == CheDo.TIEP_NHAN_KHONG_HEN && khachMoi));
        txtNgaySinh.setEditable(khachMoi);
        cboGioiTinh.setEnabled(khachMoi);
        txtDiaChi.setEditable(khachMoi);
        btnTaoPhieu.setEnabled(!dangGhi && dangTiepNhan() && daXacMinh());
        btnDeXuatHoSo.setEnabled(!dangGhi&&cheDo==CheDo.TIEP_NHAN_KHONG_HEN);
        capNhatNutLuu();
    }

    private void chonKetQua(HoSoTraCuu k) {
        hoSoDaChon = k;
        if (k == null) {
            trangThaiTra = TrangThaiTra.CHO_CHON;
            if (cheDo == CheDo.TIEP_NHAN_KHONG_HEN || cheDo == CheDo.CREATE) txtHoTen.setText("");
            if (dangTiepNhan()) {
                txtNgaySinh.setText("");
                txtDiaChi.setText("");
                cboGioiTinh.setSelectedIndex(0);
            }
            ghiTrangThaiHoSo("Nhiều bệnh nhân cùng SĐT. Chọn đúng người.", GiaoDienChung.VANG);
        } else {
            trangThaiTra = TrangThaiTra.DA_CHON;
            BenhNhan b = k.benhNhan();
            ghiTrangThaiHoSo(k.coHoSo() ? "Đã có hồ sơ · " + b.getMaBN() : "Chưa có hồ sơ bệnh án · " + b.getMaBN(),
                    k.coHoSo() ? GiaoDienChung.XANH : GiaoDienChung.VANG);
            if (cheDo == CheDo.CREATE || dangTiepNhan()) txtHoTen.setText(b.getHoTen());
            if (dangTiepNhan()) {
                txtNgaySinh.setNgay(b.getNgaySinh());
                cboGioiTinh.setSelectedItem(b.isGioiTinh() ? "Nam" : "Nữ");
                txtDiaChi.setText(b.getDiaChi());
            }
            if(cheDo==CheDo.TIEP_NHAN_KHONG_HEN&&phien!=null){
                var so=b.getSoDienThoai();
                thucHien(()->new DeXuatTaiKhamBUS(phien).timSDT(so),
                        ds->btnDeXuatHoSo.setVisible(!ds.isEmpty()),null,
                        ()->cheDo==CheDo.TIEP_NHAN_KHONG_HEN&&hoSoDaChon==k);
            }
        }
        capNhatNhapBenhNhan();
    }

    private void capNhatHoSo() {
        if (dangGhi || cheDo == CheDo.EDIT || trangThaiTra == TrangThaiTra.DANG_TRA) return;
        String so = txtSDT.getText();
        boolean lichDaLuu = cheDo == CheDo.VIEW || cheDo == CheDo.TIEP_NHAN_HEN;
        LichHen lich = lichDaLuu ? lichDangChon : null;
        if (lichDaLuu && lich == null) return;
        String ma = lich == null ? null : lich.getMaBN();
        if (ma == null) {
            try {
                bus.kiemTraSDT(so);
            } catch (IllegalArgumentException loi) {
                ghiTrangThaiHoSo("Chưa xác minh · SĐT phải có 10 số, bắt đầu bằng 0.", GiaoDienChung.DO);
                return;
            }
        }
        datLaiTraCuu();
        int lan = lanTraHoSo;
        CheDo lucTra = cheDo;
        trangThaiTra = TrangThaiTra.DANG_TRA;
        ghiTrangThaiHoSo("Đang xác minh hồ sơ…", GiaoDienChung.PHU);
        capNhatNhapBenhNhan();
        thucHien(() -> bus.traCuuHoSo(ma, so), ds -> {
            boolean formChuaSua = banNhapGoc.equals(anhNhap());
            if (ds.isEmpty()) {
                trangThaiTra = TrangThaiTra.KHONG_TIM_THAY;
                ghiTrangThaiHoSo(dangTiepNhan() ? "Chưa có hồ sơ · Chưa tìm thấy bệnh nhân"
                        : "Chưa có hồ sơ · Sẽ tạo khi tiếp nhận", GiaoDienChung.VANG);
                capNhatNhapBenhNhan();
            } else if (ds.size() == 1) {
                chonKetQua(ds.getFirst());
            } else {
                if (cheDo != CheDo.VIEW) {
                    cboKetQuaHoSo.addItem(null);
                    ds.forEach(cboKetQuaHoSo::addItem);
                    cboKetQuaHoSo.setSelectedIndex(0);
                    vungKetQuaHoSo.setVisible(true);
                }
                chonKetQua(null);
            }
            if (formChuaSua) banNhapGoc = anhNhap();
        }, () -> {
            trangThaiTra = TrangThaiTra.CHUA_XAC_MINH;
            ghiTrangThaiHoSo("Chưa xác minh · Không tra cứu được hồ sơ", GiaoDienChung.DO);
            capNhatNhapBenhNhan();
        }, () -> lan == lanTraHoSo && so.equals(txtSDT.getText())
                && (cheDo == lucTra || (lucTra == CheDo.VIEW && cheDo == CheDo.EDIT && lichDangChon == lich)));
    }

    private void khoaKhiGhi(boolean khoa) {
        if (khoa) {
            xoaThongBao();
            for (JTextField o : new JTextField[] { txtHoTen, txtSDT, txtNgay, txtLyDo, txtNgaySinh, txtDiaChi }) {
                oNhapKhiGhi.put(o, o instanceof BoChonNgay ngay ? ngay.duocChonNgay() : o.isEditable());
                o.setEditable(false);
            }
            gioiTinhKhiGhi = cboGioiTinh.isEnabled();
            cboGioiTinh.setEnabled(false);
        } else {
            oNhapKhiGhi.forEach(JTextField::setEditable);
            oNhapKhiGhi.clear();
            cboGioiTinh.setEnabled(gioiTinhKhiGhi);
        }
        dangGhi = khoa;
        btnDong.setEnabled(!khoa);
        tblNgay.setEnabled(!khoa);
        tblTuan.setEnabled(!khoa);
        if (khoa)
            for (JButton b : new JButton[] { btnThem, btnSua, btnMoi, btnLuu, btnHuy, btnTiepNhan })
                b.setEnabled(false);
        if (khoa) {
            cboDichVu.setEnabled(false); lstDichVu.setEnabled(false);
            btnThemDV.setEnabled(false); btnBoDV.setEnabled(false);
            cboCa.setEnabled(false); cboNhaSi.setEnabled(false); cboGio.setEnabled(false);
        } else if (dangTiepNhan()) {
            // Nếu tiếp nhận lỗi, khách không hẹn vẫn được chọn lại ca/nha sĩ để thử lại.
            cboCa.setEnabled(cheDo == CheDo.TIEP_NHAN_KHONG_HEN);
            cboNhaSi.setEnabled(cheDo == CheDo.TIEP_NHAN_KHONG_HEN);
        }
        capNhatNhapBenhNhan();
    }

    private <T> void thucHien(java.util.concurrent.Callable<T> viec, java.util.function.Consumer<T> xong) {
        thucHien(viec, xong, null);
    }

    private <T> void thucHien(java.util.concurrent.Callable<T> viec, java.util.function.Consumer<T> xong,
            Runnable khiLoi) {
        thucHien(viec, xong, khiLoi, () -> true);
    }

    private <T> void thucHien(java.util.concurrent.Callable<T> viec, java.util.function.Consumer<T> xong,
            Runnable khiLoi, java.util.function.BooleanSupplier conHopLe) {
        int lan = lanThongBao;
        new SwingWorker<T, Void>() {
            protected T doInBackground() throws Exception {
                return viec.call();
            }

            protected void done() {
                if (!conHopLe.getAsBoolean()) return;
                try {
                    xong.accept(get());
                } catch (Exception e) {
                    Throwable loi = e instanceof java.util.concurrent.ExecutionException ? e.getCause() : e;
                    // Không đưa lỗi truy vấn cũ lên form mà người dùng đã chuyển sang.
                    if (khiLoi != null || lan == lanThongBao)
                        thongBao(loi.getMessage());
                    if (khiLoi != null)
                        khiLoi.run();
                }
            }
        }.execute();
    }

    private void thongBaoThanhCong(String t) {
        lanThongBao++;
        lblThongBao.setForeground(GiaoDienChung.XANH);
        lblThongBao.setText("<html>" + html(t) + "</html>");
    }

    @Override public void addNotify(){
        super.addNotify();
        taiBadge();
        nhipCapNhatBadge.start();
    }

    @Override public void removeNotify(){
        nhipCapNhatBadge.stop();
        canTaiLaiBadge=false;
        super.removeNotify();
    }

    private JComponent nutChoDatLich(){
        var vung=new JLayeredPane(){
            @Override public Dimension getPreferredSize(){
                var co=btnChoDatLich.getPreferredSize();
                return new Dimension(co.width+6,co.height);
            }

            @Override public void doLayout(){
                btnChoDatLich.setBounds(0,3,getWidth()-6,getHeight()-3);
                int rong=Math.max(19,badgeChoDatLich.getPreferredSize().width+8);
                badgeChoDatLich.setBounds(getWidth()-rong,0,rong,19);
            }
        };
        badgeChoDatLich.setFont(GiaoDienChung.chu("",11,true).getFont());
        badgeChoDatLich.setForeground(Color.WHITE);
        badgeChoDatLich.setBackground(PhongCachLichHen.DO_THONG_BAO);
        badgeChoDatLich.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        badgeChoDatLich.addMouseListener(new java.awt.event.MouseAdapter(){
            @Override public void mouseClicked(java.awt.event.MouseEvent e){btnChoDatLich.doClick();}
        });
        vung.add(btnChoDatLich,JLayeredPane.DEFAULT_LAYER);
        vung.add(badgeChoDatLich,JLayeredPane.PALETTE_LAYER);
        dienBadge(0);
        return vung;
    }

    private void dienBadge(int so){
        badgeChoDatLich.setText(so>99?"99+":Integer.toString(so));
        badgeChoDatLich.setVisible(so>0);
        btnChoDatLich.getAccessibleContext().setAccessibleName("Chờ đặt lịch, "+so+" yêu cầu");
        btnChoDatLich.setToolTipText(so+" yêu cầu chờ đặt lịch");
        badgeChoDatLich.getParent().doLayout();
        badgeChoDatLich.getParent().repaint();
        firePropertyChange("soChoDatLich",-1,so);
    }

    private void taiBadge(){
        if(phien==null||!isDisplayable())return;
        if(dangTaiBadge){canTaiLaiBadge=true;return;}
        dangTaiBadge=true;
        new SwingWorker<Integer,Void>(){
            @Override protected Integer doInBackground() throws Exception {return deXuatBUS.demChoDatLich();}
            @Override protected void done(){
                dangTaiBadge=false;
                try{
                    int dem=get();
                    if(isDisplayable())dienBadge(dem);
                }catch(java.util.concurrent.ExecutionException e){
                    if(isDisplayable())btnChoDatLich.setToolTipText("Chưa cập nhật được số yêu cầu. Hệ thống sẽ thử lại.");
                }catch(InterruptedException e){Thread.currentThread().interrupt();}
                if(canTaiLaiBadge){canTaiLaiBadge=false;taiBadge();}
            }
        }.execute();
    }

    private void taiDuLieu() {
        taiBadge();
        try {
            LocalDate ngay = LocalDate.parse(txtNgayXem.getText(), dinhDang), dau = ngay.with(DayOfWeek.MONDAY);
            int lan = ++lanTaiLich;
            thucHien(() -> bus.layLich(dau, dau.plusDays(6), true), ds -> {
                if (lan != lanTaiLich)
                    return;
                dangDienDuLieu = true;
                dauTuan = dau;
                lichTrongTuan = ds;
                danhSach = new ArrayList<>();
                tblNgay.setRowSorter(null);
                bangNgay.setRowCount(0);
                Object boLoc = cboLocNhaSi.getSelectedItem();
                cboLocNhaSi.removeAllItems();
                cboLocNhaSi.addItem("Tất cả nha sĩ");
                java.util.Set<String> ten = new java.util.LinkedHashSet<>();
                for (LichHen h : ds) {
                    ten.add(h.getNhaSi().getMaNV() + " · " + h.getNhaSi().getHoTen());
                    if (h.getNgayHen().equals(ngay)) {
                        danhSach.add(h);
                        bangNgay.addRow(new Object[] { null, h.getGioBatDau().format(GIO_LICH) + "–" + h.getGioKetThuc().format(GIO_LICH), h.getHoTen(),
                                h.getSoDienThoai(), h.getNhaSi().getHoTen(), h.getMaPhong(),
                                h.getTrangThai().getTenHienThi(),noiDungLich(h) });
                    }
                }
                for (String t : ten)
                    cboLocNhaSi.addItem(t);
                if (ten.contains(boLoc))
                    cboLocNhaSi.setSelectedItem(boLoc);
                dangDienDuLieu = false;
                locDanhSach();
                if (cheDo == CheDo.VIEW)
                    capNhatCheDoLich();
            });
        } catch (DateTimeParseException e) {
            thongBao("Ngày xem theo dd/MM/yyyy.");
        }
    }

    private static class DuLieuCa {
        List<PhanCong> ca;
        List<LichHen> lich;
    }

    private void taiCa() {
        if (dangDienDuLieu || cheDo == CheDo.VIEW || cheDo == CheDo.TIEP_NHAN_HEN) return;
        try {
            LocalDate ngay = txtNgay.getNgay();
            int lan = ++lanTaiCa;
            danhSachCa.clear();
            lichTrongNgay.clear();
            dangDienDuLieu = true;
            cboCa.removeAllItems(); cboCa.addItem("Chọn ca");
            cboNhaSi.removeAllItems(); cboNhaSi.addItem("Chọn nha sĩ");
            cboGio.removeAllItems(); txtPhong.setText(""); txtKetThuc.setText("");
            dangDienDuLieu = false;
            if (ngay == null) return;
            String lucTai = anhNhap();
            thucHien(() -> {
                DuLieuCa k = new DuLieuCa();
                k.ca = bus.layCa(ngay);
                k.lich = bus.layLich(ngay, ngay);
                return k;
            }, k -> {
                if (lan != lanTaiCa) return;
                boolean daNhap = !lucTai.equals(anhNhap());
                danhSachCa = new ArrayList<>(k.ca);
                lichTrongNgay = new ArrayList<>(k.lich);
                dienDanhSachCa();
                if(deXuatDangChon!=null) {
                    for(PhanCong ca:danhSachCa)if(ca.getNhanVien().getMaNV().equals(deXuatDangChon.maNhaSi())&&caConCho(ca)){
                        cboCa.setSelectedItem(nhanCa(ca));cboNhaSi.setSelectedItem(nhanNhaSi(ca));break;
                    }
                }
                if (!daNhap && lucTai.equals(banNhapGoc)) banNhapGoc = anhNhap();
            });
        } catch (DateTimeParseException e) {
            thongBao("Ngày hẹn theo dd/MM/yyyy.");
        }
    }

    private String nhanCa(PhanCong ca) {
        return ca.getCaLam() + " · " + ca.getGioBatDau() + "–" + ca.getGioKetThuc();
    }

    private String nhanNhaSi(PhanCong ca) {
        return ca.getNhanVien().getMaNV() + " · " + ca.getNhanVien().getHoTen();
    }

    private int tongPhutChon() {
        if(deXuatDangChon!=null&&deXuatDangChon.maBuoi()!=null)return deXuatDangChon.thoiLuongDuKien();
        if (dichVuChon.isEmpty()) {
            if(lichDangChon!=null&&lichDangChon.getMaDX()!=null)
                return (int) java.time.Duration.between(lichDangChon.getGioBatDau(),lichDangChon.getGioKetThuc()).toMinutes();
            return 0;
        }
        return Math.max(QuyTacDatLich.tongPhut(layDichVuChon()),deXuatDangChon==null?0:deXuatDangChon.thoiLuongDuKien());
    }

    private List<DichVuLichHen> layDichVuChon() {
        List<DichVuLichHen> ds = new ArrayList<>();
        for (int i=0;i<dichVuChon.size();i++) ds.add(dichVuChon.get(i));
        return ds;
    }

    private boolean caConCho(PhanCong ca) {
        if (dangTiepNhan()) return true;
        int phut = tongPhutChon();
        return !QuyTacDatLich.gioTrong(ca, phut == 0 ? 15 : phut, lichTrongNgay,
                maLichBoQua(), ThoiGian.bayGio()).isEmpty();
    }

    private String maLichBoQua(){
        if(lichDangChon!=null)return lichDangChon.getMaLH();
        return deXuatDangChon!=null&&deXuatDangChon.yeuCauDoiLich()?deXuatDangChon.maLichHieuLuc():null;
    }

    private void capNhatDichVu() {
        try {
            lblThoiLuong.setText(tongPhutChon()==0 ? "Chọn dịch vụ để xem giờ trống" : "Tổng thời lượng dự kiến: " + tongPhutChon() + " phút");
            if (dangDatLich()) dienDanhSachCa();
        } catch (IllegalArgumentException e) {
            cboGio.removeAllItems(); txtKetThuc.setText(""); thongBao(e.getMessage());
        }
    }

    private void dienDanhSachCa() {
        Object cu = cboCa.getSelectedItem();
        String caDaLuu = null;
        if (lichDangChon != null)
            for (PhanCong ca : danhSachCa)
                if (ca.getMaPC().equals(lichDangChon.getMaPC())) caDaLuu = nhanCa(ca);
        dangDienDuLieu = true;
        cboCa.removeAllItems(); cboCa.addItem("Chọn ca");
        for (PhanCong ca : danhSachCa) {
            if (!caConCho(ca)) continue;
            String nhan = nhanCa(ca);
            boolean co = false;
            for (int i=1;i<cboCa.getItemCount();i++)
                if (nhan.equals(cboCa.getItemAt(i))) co = true;
            if (!co) cboCa.addItem(nhan);
        }
        for (int i=1;i<cboCa.getItemCount();i++)
            if (cboCa.getItemAt(i).equals(cu)) {
                cboCa.setSelectedIndex(i); break;
            }
        if (cboCa.getSelectedIndex() == 0 && caDaLuu != null)
            cboCa.setSelectedItem(caDaLuu);
        dangDienDuLieu = false;
        dienNhaSiTheoCa();
    }

    private void dienNhaSiTheoCa() {
        Object cu = cboNhaSi.getSelectedItem();
        dangDienDuLieu = true;
        cboNhaSi.removeAllItems(); cboNhaSi.addItem("Chọn nha sĩ");
        for (PhanCong ca : danhSachCa)
            if (nhanCa(ca).equals(cboCa.getSelectedItem()) && caConCho(ca)) {
                String nhan = nhanNhaSi(ca);
                cboNhaSi.addItem(nhan);
                if (nhan.equals(cu))
                    cboNhaSi.setSelectedItem(nhan);
            }
        if (cboNhaSi.getSelectedIndex() == 0 && lichDangChon != null) {
            String maNhaSi = lichDangChon.getNhaSi().getMaNV() + " · ";
            for (int i = 1; i < cboNhaSi.getItemCount(); i++) {
                if (cboNhaSi.getItemAt(i).startsWith(maNhaSi)) {
                    cboNhaSi.setSelectedIndex(i);
                    break;
                }
            }
        }
        dangDienDuLieu = false;
        capNhatCa();
    }

    private void capNhatCa() {
        Object gioCu = cboGio.getSelectedItem();
        if (gioCu == null && lichDangChon != null)
            gioCu = lichDangChon.getGioBatDau().toString();
        dangDienDuLieu = true;
        cboGio.removeAllItems(); txtPhong.setText("");
        try {
            PhanCong ca = caDangChon();
            txtPhong.setText(ca.getPhong().getMaPhong());
            if (!cboGio.isEnabled() && lichDangChon != null) {
                cboGio.addItem(lichDangChon.getGioBatDau().toString());
            } else {
                int phut = tongPhutChon();
                if (phut > 0)
                    for (LocalTime g : QuyTacDatLich.gioTrong(ca, phut, lichTrongNgay,
                            maLichBoQua(), ThoiGian.bayGio()))
                        cboGio.addItem(g.toString());
                if (lichDangChon != null)
                    cboGio.setSelectedIndex(-1);
                for (int i=0;i<cboGio.getItemCount();i++)
                    if (cboGio.getItemAt(i).equals(gioCu)) cboGio.setSelectedIndex(i);
            }
        } catch (IllegalArgumentException e) {
            // Chưa chọn ca/nha sĩ/dịch vụ: giữ ô giờ và phòng trống, không báo lỗi khi đang chọn.
        } finally {
            dangDienDuLieu = false;
            capNhatGio();
        }
    }

    private PhanCong caDangChon() {
        for (PhanCong ca : danhSachCa)
            if (nhanCa(ca).equals(cboCa.getSelectedItem()) && nhanNhaSi(ca).equals(cboNhaSi.getSelectedItem()))
                return ca;
        throw new IllegalArgumentException("Chọn ca và nha sĩ hợp lệ.");
    }

    private void capNhatGio() {
        Object gio = cboGio.getSelectedItem();
        if (cheDo == CheDo.VIEW && lichDangChon != null) {
            txtKetThuc.setText(lichDangChon.getGioKetThuc() + " · " + Duration.between(lichDangChon.getGioBatDau(),lichDangChon.getGioKetThuc()).toMinutes() + " phút");
            capNhatNutLuu();
            return;
        }
        int phut;
        try { phut = tongPhutChon(); } catch (IllegalArgumentException e) { phut = 0; }
        txtKetThuc.setText(gio == null || phut == 0 ? "" : LocalTime.parse(gio.toString()).plusMinutes(phut) + " · " + phut + " phút");
        capNhatNutLuu();
    }

    private void capNhatNutLuu() {
        int phut;
        try{phut=tongPhutChon();}catch(IllegalArgumentException e){phut=0;}
        btnLuu.setEnabled(!dangGhi && dangDatLich()
                && (cheDo == CheDo.EDIT || (trangThaiTra != TrangThaiTra.DANG_TRA && trangThaiTra != TrangThaiTra.CHO_CHON))
                && !txtHoTen.getText().isBlank() && txtSDT.getText().matches("0[0-9]{9}")
                && phut>0 && cboGio.isEnabled() && cboGio.getSelectedItem() != null);
    }

    private boolean kiemTraLienHe() {
        xoaThongBao();
        if (txtHoTen.getText().isBlank()) {
            thongBao("Vui lòng nhập họ tên.");
            return false;
        }
        if (!txtSDT.getText().matches("0[0-9]{9}")) {
            thongBao("SĐT gồm 10 số, bắt đầu bằng 0.");
            return false;
        }
        return true;
    }

    protected boolean xacNhan(String cauHoi) {
        return JOptionPane.showConfirmDialog(hopThoai!=null&&hopThoai.isVisible()?hopThoai:this, cauHoi, "Xác nhận",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void thongBao(String chu) {
        lanThongBao++;
        lblThongBao.setForeground(GiaoDienChung.DO);
        lblThongBao.setText("<html>" + html(chu==null?"Không thực hiện được. Kiểm tra kết nối.":chu) + "</html>");
    }

    private void xoaThongBao() {
        lanThongBao++;
        lblThongBao.setText(" ");
        lblThongBao.setForeground(GiaoDienChung.CHU);
    }

    private JLabel tieuDeNhom(String ten,Icon icon){
        var nhan=GiaoDienChung.chu(ten,15,true);
        nhan.setIcon(icon);
        return nhan;
    }

    private JPanel haiCot(JPanel trai,JPanel phai) {
        JPanel p=new JPanel(new GridBagLayout());
        p.setBackground(GiaoDienChung.NEN);
        p.setBorder(new EmptyBorder(14,18,14,18));
        var c=new GridBagConstraints();
        c.gridy=0;c.weightx=.5;c.weighty=1;c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.NORTH;
        for(var cot:List.of(trai,phai)){
            var the=PhongCachLichHen.card();
            the.add(cot,BorderLayout.NORTH);
            c.gridx=p.getComponentCount();
            c.insets=c.gridx==0?new Insets(0,0,0,6):new Insets(0,6,0,0);
            p.add(the,c);
        }
        return p;
    }

    private void datForm(JPanel p,JComponent nut) {
        vungForm.removeAll();vungForm.setBackground(Color.WHITE);
        JScrollPane cuon=new JScrollPane(p);cuon.setBorder(null);cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);cuon.getViewport().setBackground(Color.WHITE);cuon.getVerticalScrollBar().setUnitIncrement(24);
        vungForm.add(cuon,BorderLayout.CENTER);
        chanForm.removeAll();chanForm.setOpaque(true);chanForm.setBackground(Color.WHITE);chanForm.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,GiaoDienChung.VIEN),new EmptyBorder(12,24,16,24)));
        chanForm.add(lblThongBao,BorderLayout.NORTH);
        JPanel hanhDong=new JPanel(new BorderLayout(12,0));
        hanhDong.setOpaque(false);
        hanhDong.add(btnDong,BorderLayout.WEST);
        if(!dangTiepNhan())hanhDong.add(lblThoiLuong,BorderLayout.CENTER);
        hanhDong.add(nut,BorderLayout.EAST);
        chanForm.add(hanhDong,BorderLayout.CENTER);
        vungForm.revalidate();vungForm.repaint();chanForm.revalidate();chanForm.repaint();
    }

    private void moHopThoai(String ten) {
        if(GraphicsEnvironment.isHeadless() || !isShowing())return;
        if(hopThoai==null || !hopThoai.isDisplayable()) {
            hopThoai=new JDialog(SwingUtilities.getWindowAncestor(this),ten,Dialog.ModalityType.DOCUMENT_MODAL);
            hopThoai.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            hopThoai.addWindowListener(new java.awt.event.WindowAdapter(){public void windowClosing(java.awt.event.WindowEvent e){dongHopThoai();}});
            JPanel noiDung=new JPanel(new BorderLayout());noiDung.setBackground(Color.WHITE);
            JLabel title=tieuDeHopThoai;title.setText(ten);title.setBorder(new EmptyBorder(20,24,4,24));noiDung.add(title,BorderLayout.NORTH);noiDung.add(vungForm,BorderLayout.CENTER);noiDung.add(chanForm,BorderLayout.SOUTH);hopThoai.setContentPane(noiDung);
            PhongCachLichHen.canGiuaDialog(hopThoai,hopThoai.getOwner(),1120,690);
        }
        hopThoai.setTitle(ten);tieuDeHopThoai.setText(ten);
        TroGiupGUI.ganF1(hopThoai,dangTiepNhan()?"checkin":"booking");
        JDialog cuaSo=hopThoai;
        if(!cuaSo.isVisible())SwingUtilities.invokeLater(()->{if(hopThoai==cuaSo)cuaSo.setVisible(true);});
    }

    private void dongHopThoai() {
        if(dangGhi){thongBao("Đang ghi dữ liệu, vui lòng chờ kết quả.");return;}
        if(!choBoNhap())return;xoaFormLich();
    }

    private void moChiTiet() {
        if (dangGhi || lichDangChon == null || cheDo != CheDo.VIEW) return;
        if (trangThaiTra == TrangThaiTra.CHUA_XAC_MINH) capNhatHoSo();
        moHopThoai("Chi tiết lịch hẹn");
    }

    private void capNhatThongTinChon(){
        btnChiTiet.setEnabled(lichDangChon!=null&&!dangGhi);
        if(lichDangChon==null){thongTinChon.setText("Chọn một lịch để xem chi tiết hoặc tiếp nhận");return;}
        var h=lichDangChon;thongTinChon.setText("<html><b>"+html(h.getHoTen())+"</b> · "+html(h.getSoDienThoai())+"<br>"+h.getGioBatDau()+"–"+h.getGioKetThuc()+" · "+html(h.getMaPhong())+" · "+h.getTrangThai().getTenHienThi()
                +"<br>"+html(java.util.Objects.toString(h.getLyDoKham(),"—"))
                +(h.getNhanTaiKham()==null?"":" · "+html(h.getNhanTaiKham()))+"</html>");
    }

    private void capNhatTrong(){
        if(ngayCards.getComponentCount()==0)return;
        ((CardLayout)ngayCards.getLayout()).show(ngayCards,tblNgay.getRowCount()==0?"TRONG":"BANG");
        boolean co=lichTrongTuan.stream().anyMatch(this::hopBoLoc);
        if(tuanCards.getComponentCount()>0)((CardLayout)tuanCards.getLayout()).show(tuanCards,co?"BANG":"TRONG");
        lichNgayTrong.setText(danhSach.isEmpty()?"Chưa có lịch hẹn trong ngày.":"Không có lịch phù hợp bộ lọc.");
        lichTuanTrong.setText(lichTrongTuan.isEmpty()?"Chưa có lịch hẹn trong tuần.":"Không có lịch phù hợp bộ lọc.");
        soLich.setText(tblNgay.getRowCount()+" lịch hẹn");
    }

    private String noiDungLich(LichHen h){
        String nd=h.getLyDoKham()==null||h.getLyDoKham().isBlank()?"—":h.getLyDoKham();
        return "<html><b>"+html(nd)+"</b>"+(h.getNhanTaiKham()==null?"":"<br><span style='color:#64748B'><small>"
                +html(h.getNhanTaiKham())+"</small></span>")+"</html>";
    }

    private void moDeXuat(String so){ moDeXuat(so,null); }

    public void moDeXuat(String so,DeXuatTaiKham chonSan){
        if(dangGhi)return;
        Window owner=hopThoai==null?SwingUtilities.getWindowAncestor(this):hopThoai;
        JDialog d=new JDialog(owner,"Chờ đặt lịch",Dialog.ModalityType.DOCUMENT_MODAL);
        TroGiupGUI.ganF1(d,"booking");
        java.util.function.Consumer<DeXuatTaiKham> mo=dx->{
            if(dangGhi)return;
            DatLichTaiKhamDialog.mo(d,bus,dx,(ma,ngay)->{
                d.dispose();
                txtNgayXem.setText(ngay.format(dinhDang));
                tabLich.setSelectedIndex(0);
                thongBaoThanhCong("Đã lưu lịch tái khám "+ma);
                taiDuLieu();
            });
        };
        d.add(new DeXuatTaiKhamPanel(phien,so,mo,deXuatBUS));
        if(chonSan!=null)SwingUtilities.invokeLater(()->{if(d.isShowing())mo.accept(chonSan);});
        PhongCachLichHen.canGiuaDialog(d,owner,1160,520);
        d.setVisible(true);
        taiBadge();
    }

    public void nutVeThuNgan(Runnable ve){
        var dau=(JPanel)((BorderLayout)getLayout()).getLayoutComponent(BorderLayout.NORTH);
        var nut=PhongCachLichHen.nut("Về chi tiết khoản thu",false);
        nut.addActionListener(e->{if(coTheRoiTrang())ve.run();});
        var quayLai=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        quayLai.setOpaque(false);
        quayLai.add(nut);
        dau.add(quayLai,BorderLayout.SOUTH);
    }

    public void xemLichTuThuNgan(String ma,LocalDate ngay){
        txtNgayXem.setText(ngay.format(dinhDang));
        taiDuLieu();
        thucHien(()->bus.layLich(ngay,ngay).stream().filter(h->ma.equals(h.getMaLH())).findFirst().orElse(null),h->{
            if(h==null){thongBao("Lịch hẹn không còn hiệu lực.");return;}
            if(chonLich(h))moChiTiet();
        });
    }

    private String anhNhap() {
        return txtHoTen.getText() + "|" + txtSDT.getText() + "|" + txtNgay.getText() + "|" + txtLyDo.getText() + "|"
                + txtNgaySinh.getText() + "|" + txtDiaChi.getText() + "|" + cboNhaSi.getSelectedItem() + "|"
                + cboCa.getSelectedItem() + "|" + cboGio.getSelectedItem() + "|" + cboGioiTinh.getSelectedItem()
                + "|" + layDichVuChon();
    }

    private boolean choBoNhap() {
        return cheDo == CheDo.VIEW || banNhapGoc.equals(anhNhap())
                || xacNhan("Bỏ nội dung chưa lưu?");
    }

    public boolean coTheRoiTrang() {
        if (dangGhi) {
            thongBao("Đang ghi dữ liệu, vui lòng chờ kết quả.");
            return false;
        }
        return choBoNhap();
    }
}
