package iuh.se.nhom19.gui;

import iuh.se.nhom19.entity.enums.*;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.*;
import java.time.format.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import iuh.se.nhom19.bus.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.HoSoBenhNhanBUS;
import iuh.se.nhom19.bus.TiepNhanBUS;
import iuh.se.nhom19.bus.TiepNhanBUS.HoSoTraCuu;
import iuh.se.nhom19.bus.TiepNhanBUS.LichHenTuDongHuy;
import iuh.se.nhom19.bus.TiepNhanBUS.ThoiLuongLichHenDaDoi;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.record.DeXuatTaiKham;
import iuh.se.nhom19.entity.record.GoiDieuTri;
import iuh.se.nhom19.utils.PhienDangNhap;
import iuh.se.nhom19.utils.ThoiGian;
import iuh.se.nhom19.utils.QuyTacDatLich;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;
import javax.swing.table.*;

/** Trang lịch toàn chiều rộng, form trong dialog; giữ toàn bộ nghiệp vụ ở BUS. */
public class TiepNhanLichHenGUI extends JPanel {
    static final String TEN_TRANG = "Tiếp nhận & Lịch hẹn";
    private static final String TAT_CA_TRANG_THAI = "Tất cả trạng thái";
    private static final String NHAN_QUA_GIO = "Đã quá giờ";
    private static final long PHUT_CA_DAI_NHAT = java.util.Arrays.stream(CaLam.values())
            .mapToLong(ca -> Duration.between(ca.getGioSomNhat(), ca.getGioMuonNhat()).toMinutes()).max().orElseThrow();
    private final TiepNhanBUS bus;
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
    private LocalDateTime lucBangNgay = ThoiGian.bayGio();
    private List<PhanCong> danhSachCa = new ArrayList<>();
    private List<LichHen> lichTrongNgay = new ArrayList<>();
    private final OTimDanhMuc<DichVu> chonDichVu = new OTimDanhMuc<>("Nhập mã hoặc tên dịch vụ", DichVu::getMaDV,
            DichVu::getTenDV, d -> d.getMaDV() + " · " + d.getTenDV() + " · " + d.getThoiGianThucHien() + " phút"
                    + " · " + ThoiGian.tien(d.getDonGia()) + " tham khảo", this::themDichVuLe);
    private final OTimDanhMuc<GoiDieuTri> chonGoi = new OTimDanhMuc<>("Nhập mã hoặc tên gói điều trị", GoiDieuTri::maGoi,
            GoiDieuTri::ten, g -> g.ten() + " · " + g.cacDichVu().size() + " dịch vụ · " + g.maGoi(), this::themDichVuTuGoi);
    private List<DichVu> danhMucDichVu = List.of();
    private List<GoiDieuTri> danhMucGoi = List.of();
    private final DefaultListModel<DichVuLichHen> dichVuChon = new DefaultListModel<>();
    private final JPanel vungDichVuDaChon = GiaoDienChung.doc();
    private final JScrollPane cuonDichVu = new JScrollPane(new ManHinhGUI.FormCuon(vungDichVuDaChon),
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    private final JLabel lblThoiLuong = GiaoDienChung.chu("Chưa chọn dịch vụ", 11, false);
    private LichHen lichDangChon;
    private DeXuatTaiKham deXuatDangChon;
    private enum CheDo { VIEW, CREATE, EDIT, TIEP_NHAN_HEN, TIEP_NHAN_KHONG_HEN }
    private enum TrangThaiTra { CHUA_XAC_MINH, DANG_TRA, KHONG_TIM_THAY, CHO_CHON, DA_CHON }
    private CheDo cheDo = CheDo.VIEW;
    private TrangThaiTra trangThaiTra = TrangThaiTra.CHUA_XAC_MINH;
    private HoSoTraCuu hoSoDaChon;
    private List<HoSoTraCuu> ketQuaChoRoiOSDT;
    private boolean daRoiOSDT;
    private boolean dangGhi;
    private final java.util.Map<JTextField, Boolean> oNhapKhiGhi = new java.util.IdentityHashMap<>();
    private boolean gioiTinhKhiGhi;
    private String banNhapGoc = "";
    private int lanTaiLich, lanTaiCa, lanTraHoSo;
    private boolean dangTaiGioRanh;
    private LocalDateTime phutLamMoiLich;
    private final Timer henTaiGioRanh = new Timer(5000, e -> {
        if (isShowing()) capNhatGioRanh();
    });
    private List<LichHen> lichTrongTuan = new ArrayList<>();
    private final JComboBox<String> cboLocNhaSi = new JComboBox<>(new String[] { "Tất cả nha sĩ" });
    private final JTextField txtLocSDT = new ONhapSoDienThoai();
    private final JComboBox<String> cboLocTrangThai = new JComboBox<>(
            new String[] { TrangThaiLichHen.CHO_XAC_NHAN.getTenHienThi(), TrangThaiLichHen.DA_DEN.getTenHienThi(),
                    TrangThaiLichHen.DA_HUY.getTenHienThi(), TAT_CA_TRANG_THAI });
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
    private final JTextField txtHoTen = new JTextField();
    private final JTextField txtSDT = new ONhapSoDienThoai();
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
            new String[] { "Giờ hẹn", "Khách hàng", "SĐT", "Nha sĩ", "Phòng", "Trạng thái","Nguồn lịch" }, 0) {
        public boolean isCellEditable(int hang, int cot) {
            return false;
        }
    };
    private final JTable tblNgay = new JTable(bangNgay);
    private boolean dangDienDuLieu;

    public TiepNhanLichHenGUI(PhienDangNhap phien) {
        this(phien, null, null);
    }

    TiepNhanLichHenGUI(PhienDangNhap phien, TrangThaiLichHen trangThai, LichHen lich) {
        this(phien, new TiepNhanBUS(phien), trangThai, lich);
    }

    // Package-private injection point used only by GUI tests outside src.
    TiepNhanLichHenGUI(PhienDangNhap phien,TiepNhanBUS nguonBUS) {
        this(phien, nguonBUS, null, null);
    }

    TiepNhanLichHenGUI(PhienDangNhap phien, TiepNhanBUS nguonBUS, TrangThaiLichHen trangThai, LichHen lichCanMo) {
        this.bus=nguonBUS;
        this.phien=phien;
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
        cuonDichVu.setPreferredSize(new Dimension(400, 106));
        cuonDichVu.setMinimumSize(new Dimension(0, 106));
        cuonDichVu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 106));
        cuonDichVu.setBorder(GiaoDienChung.vien(GiaoDienChung.VIEN));
        cuonDichVu.getViewport().getView().setBackground(Color.WHITE);
        cuonDichVu.getVerticalScrollBar().setUnitIncrement(34);
        dichVuChon.addListDataListener(new ListDataListener() {
            @Override public void intervalAdded(ListDataEvent e) { dienDichVuDaChon(); }
            @Override public void intervalRemoved(ListDataEvent e) { dienDichVuDaChon(); }
            @Override public void contentsChanged(ListDataEvent e) { dienDichVuDaChon(); }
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
        btnTraHoSo.addActionListener(e -> {
            if (tuDongTraSDT() && !txtSDT.isFocusOwner()) daRoiOSDT = true;
            capNhatHoSo();
        });
        btnTaoPhieu.addActionListener(e -> taoPhieuKham());
        txtSDT.putClientProperty("JTextField.placeholderText", "Nhập 10 số điện thoại");
        txtSDT.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void doi() {
                if (dangDienDuLieu || dangGhi)
                    return;
                boolean tuDongTra = tuDongTraSDT();
                if (hoSoDaChon != null || cheDo == CheDo.TIEP_NHAN_KHONG_HEN
                        || tuDongTra && trangThaiTra == TrangThaiTra.KHONG_TIM_THAY)
                    txtHoTen.setText("");
                if (cheDo == CheDo.TIEP_NHAN_KHONG_HEN) {
                    txtNgaySinh.setText("");
                    cboGioiTinh.setSelectedIndex(0);
                    txtDiaChi.setText("");
                }
                datLaiTraCuu();
                capNhatNhapBenhNhan();
                if (dangDatLich()) dienDanhSachCa();
                if (tuDongTra && txtSDT.getText().matches("0[0-9]{9}"))
                    capNhatHoSo();
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { doi(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { doi(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { doi(); }
        });
        txtSDT.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (!e.isTemporary()) daRoiOSDT = false;
            }

            @Override public void focusLost(FocusEvent e) {
                if (e.isTemporary() || dangDienDuLieu || dangGhi || !tuDongTraSDT()) return;
                daRoiOSDT = true;
                if (ketQuaChoRoiOSDT != null) apKetQuaSauKhiRoiOSDT();
            }
        });
        txtSDT.addActionListener(e -> {
            if (tuDongTraSDT()) txtSDT.transferFocus();
            else btnTraHoSo.doClick(0);
        });
        TimSDTGUI.goiYHoSo(txtSDT,new HoSoBenhNhanBUS(phien)::layDanhSach,
                () -> !dangDienDuLieu && !dangGhi && deXuatDangChon==null
                        && (!tuDongTraSDT() || txtSDT.getText().length() < 10),
                this::capNhatHoSo, loi -> ghiTrangThaiHoSo("Chưa tải được gợi ý SĐT.", GiaoDienChung.DO));
        txtHoTen.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { capNhatNutLuu(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { capNhatNutLuu(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { capNhatNutLuu(); }
        });
        JPanel trai = new JPanel(new BorderLayout(0,16));
        trai.setOpaque(false);
        JTabbedPane tab=tabLich;
        JPanel ngay=new JPanel(new BorderLayout());ngay.setOpaque(false);
        JTextField ngayXem=txtNgayXem;
        if (lichCanMo != null) ngayXem.setText(lichCanMo.getNgayHen().format(dinhDang));
        if (trangThai != null) locTheoTrangThai(trangThai);
        JTextField soLoc=txtLocSDT;
        soLoc.putClientProperty("JTextField.placeholderText","Tìm theo số điện thoại");
        soLoc.setToolTipText("Nhập một phần SĐT để lọc lịch ngày hoặc lịch tuần.");
        JPanel loc=PhongCachLichHen.card();
        loc.add(PhongCachLichHen.hang(PhongCachLichHen.oNhap("Tìm kiếm SĐT",soLoc),
            PhongCachLichHen.oNhap("Ngày xem",ngayXem),PhongCachLichHen.oNhap("Nha sĩ",cboLocNhaSi),
            PhongCachLichHen.oNhap("Trạng thái",cboLocTrangThai)),BorderLayout.CENTER);
        JButton xoaLoc=PhongCachLichHen.nut("Xóa bộ lọc",false);
        xoaLoc.addActionListener(e->{if(dangGhi)return;txtLocSDT.setText("");cboLocNhaSi.setSelectedIndex(0);cboLocTrangThai.setSelectedIndex(0);xoaThongBao();locDanhSach();});
        JPanel locNut=new JPanel(new BorderLayout());locNut.setOpaque(false);locNut.add(xoaLoc,BorderLayout.SOUTH);loc.add(locNut,BorderLayout.EAST);
        PhongCachLichHen.bang(tblNgay,false);
        tblNgay.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblNgay.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean selected,boolean focus,int row,int col){
                super.getTableCellRendererComponent(t,v,selected,false,row,col);
                setBorder(new EmptyBorder(10,12,10,12));setForeground(GiaoDienChung.CHU);
                setBackground(selected?Color.decode("#EDF7F8"):row==hangHover?GiaoDienChung.NEN:Color.WHITE);
                setFont(t.getFont().deriveFont(col==1?Font.BOLD:Font.PLAIN));
                setHorizontalAlignment(col==4?CENTER:LEFT);
                String noiDung = v == null ? null : v.toString();
                setToolTipText(noiDung);
                if (t.convertColumnIndexToModel(col) == 0
                        && lichChoQuaGio(danhSach.get(t.convertRowIndexToModel(row)), lucBangNgay)) {
                    setText("<html>" + html(noiDung) + "&nbsp;&nbsp;"
                            + "<b style='color:#9A3412;background-color:#FFEDD5'>&nbsp;"
                            + NHAN_QUA_GIO + "&nbsp;</b></html>");
                    setToolTipText(noiDung + " · " + NHAN_QUA_GIO);
                }
                return this;
            }
        });
        tblNgay.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean selected,boolean focus,int row,int col){
                super.getTableCellRendererComponent(t,v,selected,false,row,col);
                String value=String.valueOf(v);Color mau=GiaoDienChung.mauTrangThai(v);
                setForeground(mau);setBackground(selected?Color.decode("#EDF7F8"):row==hangHover?GiaoDienChung.NEN:Color.WHITE);
                setFont(t.getFont().deriveFont(Font.BOLD,12f));setBorder(new EmptyBorder(10,12,10,12));setToolTipText(value);return this;
            }
        });
        tblNgay.addMouseMotionListener(new java.awt.event.MouseMotionAdapter(){public void mouseMoved(java.awt.event.MouseEvent e){int row=tblNgay.rowAtPoint(e.getPoint());if(row!=hangHover){hangHover=row;tblNgay.repaint();}}});
        tblNgay.addMouseListener(new java.awt.event.MouseAdapter(){public void mouseExited(java.awt.event.MouseEvent e){hangHover=-1;tblNgay.repaint();}public void mouseClicked(java.awt.event.MouseEvent e){if(e.getClickCount()==2&&tblNgay.getSelectedRow()>=0)moChiTiet();}});
        int rongGio = tblNgay.getFontMetrics(tblNgay.getFont().deriveFont(Font.BOLD))
                .stringWidth("00:00–00:00    " + NHAN_QUA_GIO) + 24;
        int[] rong={Math.max(190, rongGio),175,130,170,67,155,205};
        for(int i=0;i<rong.length;i++){tblNgay.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);tblNgay.getColumnModel().getColumn(i).setMinWidth(i==0?rongGio:i==4?65:i==5?145:100);}
        ngayCards.setOpaque(false);ngayCards.add(PhongCachLichHen.cuonBang(tblNgay),"BANG");ngayCards.add(PhongCachLichHen.trong(()->btnThem.doClick()),"TRONG");
        JPanel theBang=PhongCachLichHen.card();
        JPanel dauBang=new JPanel(new BorderLayout());dauBang.setOpaque(false);dauBang.add(GiaoDienChung.chu("Lịch hẹn theo ngày",16,true),BorderLayout.WEST);dauBang.add(soLich,BorderLayout.EAST);
        theBang.add(dauBang,BorderLayout.NORTH);theBang.add(ngayCards,BorderLayout.CENTER);ngay.add(theBang,BorderLayout.CENTER);
        tab.addTab("Lịch ngày",ngay);tab.addTab("Lịch tuần",taoLichTuan());
        JPanel nutCheDo=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));nutCheDo.setOpaque(false);
        JButton tabNgay=PhongCachLichHen.nut("Lịch ngày",false),tabTuan=PhongCachLichHen.nut("Lịch tuần",false);
        nutCheDo.add(tabNgay);nutCheDo.add(tabTuan);
        Runnable doiTab = () -> {
            GiaoDienChung.nutCheDo(tabNgay, tab.getSelectedIndex() == 0);
            GiaoDienChung.nutCheDo(tabTuan, tab.getSelectedIndex() == 1);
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
        JPanel tenTrang=GiaoDienChung.doc();tenTrang.add(GiaoDienChung.chu("Tiếp nhận & Lịch hẹn",25,true));tenTrang.add(Box.createVerticalStrut(8));JLabel moTa=GiaoDienChung.chu("Quản lý lịch hẹn và tiếp nhận bệnh nhân trong ngày",13,false);moTa.setForeground(GiaoDienChung.PHU);tenTrang.add(moTa);dauTrang.add(tenTrang,BorderLayout.CENTER);
        JButton khongHen=PhongCachLichHen.nut("Tiếp nhận không hẹn",false),taiKham=PhongCachLichHen.nut("Đề xuất tái khám",false);
        JPanel hanhDong=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));hanhDong.setOpaque(false);hanhDong.add(taiKham);hanhDong.add(khongHen);hanhDong.add(btnThem);
        add(dauTrang, BorderLayout.NORTH);
        JPanel hangTacVu = new JPanel(new BorderLayout(12, 0));
        hangTacVu.setOpaque(false);
        hangTacVu.add(nutCheDo, BorderLayout.WEST);
        hangTacVu.add(hanhDong, BorderLayout.EAST);
        JPanel trenBang = new JPanel(new BorderLayout(0, 12));
        trenBang.setOpaque(false);
        trenBang.add(hangTacVu, BorderLayout.NORTH);
        trenBang.add(loc, BorderLayout.CENTER);
        trai.add(trenBang, BorderLayout.NORTH);
        trai.add(tab, BorderLayout.CENTER);
        add(trai, BorderLayout.CENTER);
        JPanel duoi=PhongCachLichHen.card();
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
        for(JButton b:new JButton[]{btnSua,btnLuu,btnMoi,btnHuy,btnTiepNhan})PhongCachLichHen.caoNut(b);
        lblThongBao.addPropertyChangeListener("text",e->{thongBaoTrang.setText(lblThongBao.getText());thongBaoTrang.setForeground(lblThongBao.getForeground());});
        taiKham.addActionListener(e->moDeXuat(null));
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
                int phut = tongPhutChon();
                if (phut == 0) throw new IllegalArgumentException("Chọn ít nhất một dịch vụ dự kiến.");
                LichHen h = new LichHen();
                h.setMaLH(lichDangChon == null ? null : lichDangChon.getMaLH());
                h.setMaDX(lichDangChon != null ? lichDangChon.getMaDX()
                        : deXuatDangChon == null ? null : deXuatDangChon.maDX());
                h.setHoTen(txtHoTen.getText().trim());
                h.setSoDienThoai(txtSDT.getText());
                if (cheDo == CheDo.CREATE && hoSoDaChon != null)
                    h.setBenhNhan(hoSoDaChon.benhNhan());
                if (txtNgay.getNgay() == null)
                    throw new IllegalArgumentException("Chọn ngày hẹn.");
                h.setNgayHen(txtNgay.getNgay());
                PhanCong ca = caDangChon();
                if (cboGio.getSelectedItem() == null)
                    throw new IllegalArgumentException("Không còn khoảng trống đủ thời lượng dịch vụ. Chọn ca hoặc nha sĩ khác.");
                h.setGioBatDau(LocalTime.parse((String) cboGio.getSelectedItem()));
                h.setLyDoKham(txtLyDo.getText());
                h.setDichVuDuKien(layDichVuChon());
                if(!xacNhan("Lưu lịch cho "+h.getHoTen()+" · "+h.getNgayHen().format(dinhDang)+"\n"
                        +h.getGioBatDau()+"–"+h.getGioBatDau().plusMinutes(phut)+" · "+phut+" phút · "
                        +ca.getNhanVien().getHoTen()+"\nDịch vụ dự kiến không phải khoản phải thu.")) return;
                khoaKhiGhi(true);
                thucHien(() -> bus.luuLich(h, ca.getMaPC(), phut), ma -> {
                    khoaKhiGhi(false);
                    xoaFormLich();
                    thongBaoThanhCong("Đã lưu " + ma + " · Ngày hẹn " + h.getNgayHen().format(dinhDang));
                    taiDuLieu();
                }, loi -> {
                    khoaKhiGhi(false);
                    if (loi instanceof ThoiLuongLichHenDaDoi doi) {
                        dichVuChon.clear();
                        dichVuChon.addAll(doi.dichVuDuKien());
                    }
                    capNhatCheDoLich();
                    if (loi instanceof ThoiLuongLichHenDaDoi) capNhatDichVu();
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
                }, loi -> {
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
        soLoc.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (!dangGhi && soLoc.isEnabled() && SwingUtilities.isLeftMouseButton(e)
                        && !TAT_CA_TRANG_THAI.equals(cboLocTrangThai.getSelectedItem()))
                    cboLocTrangThai.setSelectedItem(TAT_CA_TRANG_THAI);
            }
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
        taiDuLieu(false, lichCanMo == null ? null : lichCanMo.getMaLH());
        taiCa();
        thucHien(bus::layDichVuDatLich, ds -> {
            danhMucDichVu = ds;
            chonDichVu.napDanhMuc(ds);
            khoaDanhMuc(dangGhi || !dangDatLich());
        });
        thucHien(bus::layGoiDieuTriDatLich, ds -> {
            danhMucGoi = ds;
            chonGoi.napDanhMuc(ds);
            khoaDanhMuc(dangGhi || !dangDatLich());
        });
    }

    private void themDichVuLe(DichVu dv) {
        if (dangGhi || !dangDatLich()) return;
        if (themDichVu(List.of(dv)) == 0) thongBao("Dịch vụ đã có trong danh sách dự kiến.");
        else {
            xoaThongBao();
            capNhatDichVu();
        }
    }

    private int themDichVu(List<DichVu> ds) {
        var daChon = new HashSet<String>();
        for (int i = 0; i < dichVuChon.size(); i++) daChon.add(dichVuChon.get(i).getMaDV());
        var them = ds.stream().filter(dv -> daChon.add(dv.getMaDV()))
                .map(dv -> new DichVuLichHen(dv, dv.getTenDV(), dv.getThoiGianThucHien())).toList();
        dichVuChon.addAll(them);
        return them.size();
    }

    private void themDichVuTuGoi(GoiDieuTri goi) {
        if (dangGhi || !dangDatLich()) return;
        var thanhPhan = new ArrayList<DichVu>();
        for (var ma : goi.dichVu()) {
            var dv = danhMucDichVu.stream().filter(x -> ma.equals(x.getMaDV())).findFirst().orElse(null);
            if (dv == null) {
                thongBao("Gói có dịch vụ không còn trong danh mục đặt lịch. Chọn gói khác.");
                return;
            }
            thanhPhan.add(dv);
        }
        int soThem = themDichVu(thanhPhan);
        if (soThem == 0) thongBao("Các dịch vụ của gói đã có trong danh sách dự kiến.");
        else {
            thongBaoThanhCong("Đã thêm " + soThem + " dịch vụ từ gói.");
            capNhatDichVu();
        }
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
                    setText("<html>" + h.getGioBatDau() + "–" + h.getGioKetThuc() + "<br>" + html(h.getHoTen()) + "<br>"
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
        tuanCards.add(PhongCachLichHen.trong(()->btnThem.doClick()),"TRONG");p.add(tuanCards,BorderLayout.CENTER);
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

    private void locTheoTrangThai(TrangThaiLichHen trangThai) {
        cboLocTrangThai.setSelectedItem(trangThai.conChoTiepNhan()
                ? TrangThaiLichHen.CHO_XAC_NHAN.getTenHienThi() : trangThai.getTenHienThi());
    }

    private static List<LichHen> sapXepLichNgay(List<LichHen> ds, LocalDateTime luc) {
        if (ds.isEmpty() || !ds.getFirst().getNgayHen().equals(luc.toLocalDate())) return ds;
        return ds.stream().sorted(Comparator.comparingInt((LichHen h) -> nhomLichNgay(h, luc))
                .thenComparingInt(h -> lichChoQuaGio(h, luc) ? -h.getGioBatDau().toSecondOfDay()
                        : h.getGioBatDau().toSecondOfDay()))
                .toList();
    }

    private static int nhomLichNgay(LichHen h, LocalDateTime luc) {
        if (h.getTrangThai().conChoTiepNhan()) return lichChoQuaGio(h, luc) ? 3 : 0;
        return h.getTrangThai() == TrangThaiLichHen.DA_DEN ? 1 : 2;
    }

    private static boolean lichChoQuaGio(LichHen h, LocalDateTime luc) {
        return h.getTrangThai().conChoTiepNhan() && h.getNgayHen().atTime(h.getGioBatDau()).isBefore(luc);
    }

    private void dienBangNgay(List<LichHen> ds) {
        danhSach = ds;
        bangNgay.setRowCount(0);
        for (LichHen h : ds)
            bangNgay.addRow(new Object[] { h.getGioBatDau() + "–" + h.getGioKetThuc(), h.getHoTen(),
                    h.getSoDienThoai(), h.getNhaSi().getHoTen(), h.getMaPhong(),
                    h.getTrangThai().getTenHienThi(), java.util.Objects.toString(h.getNhanTaiKham(), "—") });
    }

    void capNhatThuTuLichNgay(LocalDateTime luc) {
        lucBangNgay = luc;
        List<LichHen> ds = sapXepLichNgay(danhSach, luc);
        if (ds.equals(danhSach)) {
            tblNgay.repaint();
            return;
        }
        int dong = tblNgay.getSelectedRow();
        LichHen chon = dong < 0 ? null : danhSach.get(tblNgay.convertRowIndexToModel(dong));
        dangDienDuLieu = true;
        try {
            tblNgay.clearSelection();
            dienBangNgay(ds);
            if (chon != null) {
                int dongMoi = tblNgay.convertRowIndexToView(ds.indexOf(chon));
                if (dongMoi >= 0) tblNgay.setRowSelectionInterval(dongMoi, dongMoi);
            }
        } finally {
            dangDienDuLieu = false;
        }
    }

    private void locDanhSach() {
        boolean dangDienTruoc = dangDienDuLieu;
        dangDienDuLieu = true;
        try {
            TableRowSorter<DefaultTableModel> sapXep = new TableRowSorter<>(bangNgay);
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
        PhongCachLichHen.them(trai,GiaoDienChung.chu("Bệnh nhân & dịch vụ",15,true));
        PhongCachLichHen.them(trai, hangKemNut("Số điện thoại *", txtSDT, btnTraHoSo));
        PhongCachLichHen.them(trai, lblHoSo);
        PhongCachLichHen.them(trai, vungKetQuaHoSo);
        PhongCachLichHen.them(trai,PhongCachLichHen.oNhap("Họ tên bệnh nhân *",txtHoTen));
        PhongCachLichHen.them(trai, PhongCachLichHen.oNhap("Gói điều trị", chonGoi));
        PhongCachLichHen.them(trai, PhongCachLichHen.oNhap("Dịch vụ dự kiến *", chonDichVu));
        PhongCachLichHen.them(trai, cuonDichVu);
        lblThoiLuong.setFont(lblThoiLuong.getFont().deriveFont(Font.BOLD,13f));
        PhongCachLichHen.them(phai,GiaoDienChung.chu("Thời gian & phòng khám",15,true));
        PhongCachLichHen.them(phai,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày khám *",txtNgay),PhongCachLichHen.oNhap("Ca làm việc *",cboCa)));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Nha sĩ trong ca *",cboNhaSi));
        PhongCachLichHen.them(phai,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Giờ bắt đầu *",cboGio),PhongCachLichHen.oNhap("Kết thúc dự kiến",txtKetThuc)));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Phòng khám · Tự điền theo ca",txtPhong));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Lý do khám",txtLyDo));
        var huongDan = new JTextArea("Giờ trống cập nhật khi nha sĩ hoàn tất khám. Hai lịch hẹn của cùng nha sĩ cách nhau ít nhất "
                + QuyTacDatLich.PHUT_DEM_NHA_SI
                + " phút.\nDịch vụ đăng ký là dự kiến. Nha sĩ xác nhận dịch vụ thực hiện khi khám.", 4, 0);
        huongDan.setFont(lblHoSo.getFont().deriveFont(GiaoDienChung.coChu(12f)));
        huongDan.setForeground(GiaoDienChung.PHU);
        huongDan.setBorder(null);
        huongDan.setOpaque(false);
        huongDan.setEditable(false);
        huongDan.setFocusable(false);
        huongDan.setLineWrap(true);
        huongDan.setWrapStyleWord(true);
        PhongCachLichHen.them(phai, huongDan);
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

    private void dienDichVuDaChon() {
        vungDichVuDaChon.removeAll();
        for (int i = 0; i < dichVuChon.size(); i++) {
            var dv = dichVuChon.get(i);
            String gia = danhMucDichVu.stream().filter(d -> d.getMaDV().equals(dv.getMaDV()))
                    .map(d -> " · " + ThoiGian.tien(d.getDonGia()) + " tham khảo").findFirst().orElse("");
            var ten = GiaoDienChung.chu(dv.getTenDV() + " · " + dv.getThoiLuong() + " phút" + gia, 13, false);
            ten.setToolTipText(ten.getText());
            JPanel dong = new JPanel(new BorderLayout(8, 0));
            dong.setOpaque(false);
            dong.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, GiaoDienChung.VIEN),
                    GiaoDienChung.khoangDem(3, 10, 3, 6)));
            dong.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            dong.add(ten, BorderLayout.CENTER);
            if (dangDatLich()) {
                var xoa = GiaoDienChung.nut("×", false);
                GiaoDienChung.leNgangNut(xoa, 4);
                xoa.setPreferredSize(new Dimension(28, 27));
                xoa.setToolTipText("Bỏ " + dv.getTenDV());
                xoa.getAccessibleContext().setAccessibleName(xoa.getToolTipText());
                xoa.setEnabled(!dangGhi);
                xoa.addActionListener(e -> {
                    if (dangGhi || !dangDatLich() || !dichVuChon.removeElement(dv)) return;
                    xoaThongBao();
                    capNhatDichVu();
                    chonDichVu.requestFocusInWindow();
                });
                dong.add(xoa, BorderLayout.EAST);
            }
            vungDichVuDaChon.add(dong);
        }
        vungDichVuDaChon.revalidate();
        vungDichVuDaChon.repaint();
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
        khoaDanhMuc(khoa);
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
        datDeXuat(null);
        cheDo = CheDo.VIEW;
        datLaiTraCuu();
        lanTaiCa++;
        dangDienDuLieu = true;
        tblNgay.clearSelection();
        tblTuan.clearSelection();
        lichDangChon = null;
        dichVuChon.clear();
        xoaTimDanhMuc();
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
        datDeXuat(null);
        cheDo = CheDo.VIEW;
        lanTaiCa++;
        datLaiTraCuu();
        lichDangChon = h;
        dangDienDuLieu = true;
        if (h.getMaDX() != null) {
            String ma = h.getMaLH();
            thucHien(() -> bus.layDeXuat(h.getMaDX()), dx -> {
                if (lichDangChon != null && lichDangChon.getMaLH().equals(ma) && !dangTiepNhan()) {
                    datDeXuat(dx);
                    capNhatDichVu();
                }
            });
        }
        txtHoTen.setText(h.getHoTen());
        txtSDT.setText(h.getSoDienThoai());
        txtNgay.setText(h.getNgayHen().format(dinhDang));
        hienCaDaLuu(h);
        txtLyDo.setText(h.getLyDoKham());
        dichVuChon.clear();
        xoaTimDanhMuc();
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
        PhanCong ca = h.getPhanCong();
        cboCa.addItem(ca == null || ca.getCaLam() == null ? "Chưa xác định ca" : nhanCa(ca));
        cboNhaSi.removeAllItems();
        cboNhaSi.addItem(h.getNhaSi().getMaNV() + " · " + h.getNhaSi().getHoTen());
        cboGio.removeAllItems();
        cboGio.addItem(h.getGioBatDau().toString());
    }

    private void xoaTimDanhMuc() {
        chonDichVu.setText("");
        chonGoi.setText("");
    }

    private void moTiepNhan(boolean khongHen) {
        if (dangGhi || (!khongHen && (cheDo != CheDo.VIEW || lichDangChon == null
                || !lichDangChon.getTrangThai().conChoTiepNhan()
                || !lichDangChon.getNgayHen().equals(ThoiGian.homNay()))))
            return;
        if (khongHen) xoaFormLich();
        xoaThongBao();
        datDeXuat(null);
        cheDo = khongHen ? CheDo.TIEP_NHAN_KHONG_HEN : CheDo.TIEP_NHAN_HEN;
        datLaiTraCuu();
        if (khongHen) txtNgay.setNgay(ThoiGian.homNay());

        JPanel trai = GiaoDienChung.doc(), phai = GiaoDienChung.doc();
        PhongCachLichHen.them(trai, GiaoDienChung.chu("Thông tin bệnh nhân", 15, true));
        PhongCachLichHen.them(trai, hangKemNut("Số điện thoại *", txtSDT, btnTraHoSo));
        PhongCachLichHen.them(trai, lblHoSo);
        PhongCachLichHen.them(trai, vungKetQuaHoSo);
        if(khongHen)PhongCachLichHen.them(trai,btnDeXuatHoSo);
        PhongCachLichHen.them(trai, PhongCachLichHen.oNhap("Họ tên *", txtHoTen));
        PhongCachLichHen.them(trai, PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày sinh *", txtNgaySinh),
                PhongCachLichHen.oNhap("Giới tính *", cboGioiTinh)));
        PhongCachLichHen.them(trai, PhongCachLichHen.oNhap("Địa chỉ", txtDiaChi));

        PhongCachLichHen.them(phai, GiaoDienChung.chu("Thông tin lần khám", 15, true));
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
            }, loi -> {
                khoaKhiGhi(false);
                if (loi instanceof LichHenTuDongHuy) {
                    xoaFormLich();
                    thongBao(loi.getMessage());
                    taiDuLieu();
                }
            });
        } catch (IllegalArgumentException | DateTimeParseException loi) {
            thongBao(loi.getMessage());
        }
    }

    private void datLaiTraCuu() {
        btnDeXuatHoSo.setVisible(false);
        lanTraHoSo++;
        ketQuaChoRoiOSDT = null;
        daRoiOSDT = false;
        hoSoDaChon = null;
        trangThaiTra = TrangThaiTra.CHUA_XAC_MINH;
        vungKetQuaHoSo.setVisible(false);
        cboKetQuaHoSo.removeAllItems();
        ghiTrangThaiHoSo("Chưa xác minh", GiaoDienChung.PHU);
    }

    private boolean tuDongTraSDT() {
        return cheDo == CheDo.TIEP_NHAN_KHONG_HEN || cheDo == CheDo.CREATE && deXuatDangChon == null;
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
        txtHoTen.setEditable((cheDo == CheDo.CREATE && !dangGhi && hoSoDaChon == null
                && (deXuatDangChon != null || trangThaiTra == TrangThaiTra.KHONG_TIM_THAY))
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
        boolean doiRoiO = tuDongTraSDT();
        if (doiRoiO && ketQuaChoRoiOSDT != null) {
            if (daRoiOSDT) apKetQuaSauKhiRoiOSDT();
            return;
        }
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
        boolean daRoiLucTra = daRoiOSDT;
        datLaiTraCuu();
        daRoiOSDT = doiRoiO && daRoiLucTra;
        int lan = lanTraHoSo;
        CheDo lucTra = cheDo;
        trangThaiTra = TrangThaiTra.DANG_TRA;
        ghiTrangThaiHoSo("Đang xác minh hồ sơ…", GiaoDienChung.PHU);
        capNhatNhapBenhNhan();
        thucHien(() -> bus.traCuuHoSo(ma, so), ds -> {
            if (doiRoiO && !daRoiOSDT) {
                ketQuaChoRoiOSDT = ds;
                trangThaiTra = TrangThaiTra.CHUA_XAC_MINH;
                xemTruocHoSo(ds);
                capNhatNhapBenhNhan();
            } else {
                hienKetQuaHoSo(ds);
            }
        }, loi -> {
            trangThaiTra = TrangThaiTra.CHUA_XAC_MINH;
            ghiTrangThaiHoSo("Chưa xác minh · Không tra cứu được hồ sơ", GiaoDienChung.DO);
            capNhatNhapBenhNhan();
        }, () -> lan == lanTraHoSo && so.equals(txtSDT.getText())
                && (cheDo == lucTra || (lucTra == CheDo.VIEW && cheDo == CheDo.EDIT && lichDangChon == lich)));
    }

    private void xemTruocHoSo(List<HoSoTraCuu> ds) {
        if (ds.isEmpty()) {
            ghiTrangThaiHoSo("Chưa tìm thấy bệnh nhân có số này.", GiaoDienChung.VANG);
            return;
        }
        String hoSo = String.join("<br>", ds.stream().limit(3).map(HoSoTraCuu::benhNhan)
                .map(b -> "<b>" + html(b.getHoTen()) + "</b> · " + html(b.getMaBN())).toList());
        String tieuDe = ds.size() > 1 ? ds.size() + " bệnh nhân dùng số này.<br>" : "";
        String xemThem = ds.size() > 3 ? "<br>Rời ô SĐT để xem tất cả." : "";
        ghiTrangThaiHoSo("<html>" + tieuDe + hoSo + xemThem + "</html>",
                ds.size() == 1 && ds.getFirst().coHoSo() ? GiaoDienChung.XANH : GiaoDienChung.VANG);
    }

    private void apKetQuaSauKhiRoiOSDT() {
        List<HoSoTraCuu> ds = ketQuaChoRoiOSDT;
        ketQuaChoRoiOSDT = null;
        hienKetQuaHoSo(ds);
    }

    private void hienKetQuaHoSo(List<HoSoTraCuu> ds) {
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
            khoaDanhMuc(true);
            cboCa.setEnabled(false); cboNhaSi.setEnabled(false); cboGio.setEnabled(false);
        } else if (dangTiepNhan()) {
            // Nếu tiếp nhận lỗi, khách không hẹn vẫn được chọn lại ca/nha sĩ để thử lại.
            cboCa.setEnabled(cheDo == CheDo.TIEP_NHAN_KHONG_HEN);
            cboNhaSi.setEnabled(cheDo == CheDo.TIEP_NHAN_KHONG_HEN);
        }
        capNhatNhapBenhNhan();
    }

    private void khoaDanhMuc(boolean khoa) {
        boolean coDichVu = !khoa && !danhMucDichVu.isEmpty();
        boolean coGoi = coDichVu && !danhMucGoi.isEmpty();
        chonDichVu.setEnabled(coDichVu);
        chonGoi.setEnabled(coGoi);
        dienDichVuDaChon();
    }

    private <T> void thucHien(java.util.concurrent.Callable<T> viec, java.util.function.Consumer<T> xong) {
        thucHien(viec, xong, null);
    }

    private <T> void thucHien(java.util.concurrent.Callable<T> viec, java.util.function.Consumer<T> xong,
            java.util.function.Consumer<Throwable> khiLoi) {
        thucHien(viec, xong, khiLoi, () -> true);
    }

    private <T> void thucHien(java.util.concurrent.Callable<T> viec, java.util.function.Consumer<T> xong,
            java.util.function.Consumer<Throwable> khiLoi, java.util.function.BooleanSupplier conHopLe) {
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
                        khiLoi.accept(loi);
                }
            }
        }.execute();
    }

    private void thongBaoThanhCong(String t) {
        lanThongBao++;
        lblThongBao.setForeground(GiaoDienChung.XANH);
        lblThongBao.setText("<html>" + html(t) + "</html>");
    }

    private void taiDuLieu() {
        taiDuLieu(false, null);
    }

    private void taiDuLieu(boolean tuDong, String maLichCanMo) {
        try {
            LocalDate ngay = LocalDate.parse(txtNgayXem.getText(), dinhDang), dau = ngay.with(DayOfWeek.MONDAY);
            int lan = ++lanTaiLich;
            thucHien(() -> bus.layLich(dau, dau.plusDays(6), true), ds -> {
                if (lan != lanTaiLich)
                    return;
                if (tuDong && (cheDo != CheDo.VIEW || hopThoai != null || !coLichVuaHuy(ds)))
                    return;
                dangDienDuLieu = true;
                dauTuan = dau;
                lichTrongTuan = ds;
                tblNgay.setRowSorter(null);
                lucBangNgay = ThoiGian.bayGio();
                dienBangNgay(sapXepLichNgay(ds.stream().filter(h -> h.getNgayHen().equals(ngay)).toList(), lucBangNgay));
                Object boLoc = cboLocNhaSi.getSelectedItem();
                cboLocNhaSi.removeAllItems();
                cboLocNhaSi.addItem("Tất cả nha sĩ");
                java.util.Set<String> ten = new java.util.LinkedHashSet<>();
                for (LichHen h : ds)
                    ten.add(h.getNhaSi().getMaNV() + " · " + h.getNhaSi().getHoTen());
                for (String t : ten)
                    cboLocNhaSi.addItem(t);
                if (ten.contains(boLoc))
                    cboLocNhaSi.setSelectedItem(boLoc);
                dangDienDuLieu = false;
                locDanhSach();
                if (cheDo == CheDo.VIEW) {
                    capNhatCheDoLich();
                    if (maLichCanMo != null) moChiTietSauKhiTai(maLichCanMo);
                }
            });
        } catch (DateTimeParseException e) {
            thongBao("Ngày xem theo dd/MM/yyyy.");
        }
    }

    private void moChiTietSauKhiTai(String maLich) {
        for (int i = 0; i < danhSach.size(); i++) {
            LichHen lich = danhSach.get(i);
            if (!maLich.equals(lich.getMaLH())) continue;
            locTheoTrangThai(lich.getTrangThai());
            int dong = tblNgay.convertRowIndexToView(i);
            if (dong >= 0) tblNgay.setRowSelectionInterval(dong, dong);
            else if (!chonLich(lich)) return;
            moChiTiet();
            return;
        }
        thongBao("Lịch hẹn " + maLich + " không còn trong danh sách ngày này. Vui lòng kiểm tra lại lịch hẹn.");
    }

    private boolean coLichVuaHuy(List<LichHen> ds) {
        var cho = new HashSet<String>();
        for (LichHen h : lichTrongTuan)
            if (h.getTrangThai().conChoTiepNhan()) cho.add(h.getMaLH());
        return ds.stream().anyMatch(h -> h.getTrangThai() == TrangThaiLichHen.DA_HUY && cho.contains(h.getMaLH()));
    }

    private static class DuLieuCa {
        List<PhanCong> ca;
        List<LichHen> lich;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        henTaiGioRanh.start();
    }

    @Override
    public void removeNotify() {
        henTaiGioRanh.stop();
        super.removeNotify();
    }

    private void capNhatGioRanh() {
        if (cheDo == CheDo.VIEW && !dangGhi && hopThoai == null) {
            LocalDateTime luc = ThoiGian.bayGio();
            capNhatThuTuLichNgay(luc);
            LocalDateTime phut = luc.withSecond(0).withNano(0);
            if (!phut.equals(phutLamMoiLich) && lichTrongTuan.stream().anyMatch(h -> h.getTrangThai().conChoTiepNhan()
                    && luc.isAfter(h.getNgayHen().atTime(h.getGioBatDau())))) {
                phutLamMoiLich = phut;
                taiDuLieu(true, null);
            }
            return;
        }
        if (!dangDatLich() || dangGhi || dangTaiGioRanh || danhSachCa.isEmpty()
                || cboCa.isPopupVisible() || cboNhaSi.isPopupVisible() || cboGio.isPopupVisible())
            return;
        LocalDate ngay = txtNgay.getNgay();
        if (!ThoiGian.homNay().equals(ngay)) return;

        int lan = lanTaiCa;
        dangTaiGioRanh = true;
        thucHien(() -> bus.layLich(ngay, ngay), ds -> {
            lichTrongNgay = new ArrayList<>(ds);
            dienDanhSachCa();
        }, null, () -> {
            dangTaiGioRanh = false;
            return lan == lanTaiCa && dangDatLich() && !dangGhi && ngay.equals(txtNgay.getNgay())
                    && !cboCa.isPopupVisible() && !cboNhaSi.isPopupVisible() && !cboGio.isPopupVisible();
        });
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
            if (deXuatDangChon != null && !deXuatDangChon.trongKhoangDatLich(ngay)) {
                thongBao("Ngày hẹn ngoài khoảng đề xuất. Cần trao đổi lại với nha sĩ.");
                return;
            }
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
                if (danhSachCa.isEmpty())
                    thongBao("Ngày này chưa có ca khám đủ nha sĩ và y tá.");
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
        if (dichVuChon.isEmpty()) return 0;
        return Math.max(QuyTacDatLich.tongPhut(layDichVuChon()),deXuatDangChon==null?0:deXuatDangChon.thoiLuongDuKien());
    }

    private List<DichVuLichHen> layDichVuChon() {
        List<DichVuLichHen> ds = new ArrayList<>();
        for (int i=0;i<dichVuChon.size();i++) ds.add(dichVuChon.get(i));
        return ds;
    }

    private void datDeXuat(DeXuatTaiKham deXuat) {
        deXuatDangChon = deXuat;
        boolean coKhoangNgay = deXuat != null && deXuat.denNgay() != null;
        txtNgay.setKhoangNgay(coKhoangNgay ? deXuat.tuNgay() : null, coKhoangNgay ? deXuat.denNgay() : null);
    }

    private List<LocalTime> gioTrong(PhanCong ca, int phut) {
        if (deXuatDangChon != null) {
            if (!deXuatDangChon.trongKhoangDatLich(ca.getNgayLam())
                    || !ca.getNhanVien().getMaNV().equals(deXuatDangChon.maNhaSi()))
                return List.of();
        } else if (lichDangChon != null && lichDangChon.getMaDX() != null) {
            return List.of(); // Chờ đọc đề xuất trước khi hiện lựa chọn sửa lịch.
        }
        return QuyTacDatLich.gioTrong(ca, phut, lichTrongNgay,
                lichDangChon == null ? null : lichDangChon.getMaLH(), txtSDT.getText(), ThoiGian.bayGio());
    }

    private boolean caConCho(PhanCong ca) {
        if (cheDo == CheDo.TIEP_NHAN_KHONG_HEN) {
            LocalDateTime luc = ThoiGian.bayGio();
            return ca.getNgayLam().equals(luc.toLocalDate()) && !luc.toLocalTime().isBefore(ca.getGioBatDau())
                    && luc.toLocalTime().isBefore(ca.getGioKetThuc());
        }
        if (cheDo == CheDo.TIEP_NHAN_HEN) return true;
        try {
            int phut = tongPhutChon();
            return !gioTrong(ca, phut == 0 ? 15 : phut).isEmpty();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private void capNhatDichVu() {
        try {
            int phut = tongPhutChon();
            lblThoiLuong.setText(phut == 0 ? "Chọn dịch vụ để xem giờ trống" : "Tổng thời lượng dự kiến: " + phut + " phút");
            if (dangDatLich()) {
                dienDanhSachCa();
                if (phut > PHUT_CA_DAI_NHAT && cboCa.getItemCount() <= 1)
                    thongBao("Thời lượng vượt một ca. Giữ lại các dịch vụ cần làm trong lượt hẹn này.");
            }
        } catch (IllegalArgumentException e) {
            lblThoiLuong.setText("Thời lượng vượt một ca.");
            if (dangDatLich()) dienDanhSachCa();
            thongBao(e.getMessage());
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
                    for (LocalTime g : gioTrong(ca, phut))
                        cboGio.addItem(g.toString());
                if (gioCu != null)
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
        btnLuu.setEnabled(!dangGhi && dangDatLich()
                && (cheDo == CheDo.EDIT || daXacMinh()
                        || deXuatDangChon != null && trangThaiTra == TrangThaiTra.CHUA_XAC_MINH)
                && !txtHoTen.getText().isBlank() && txtSDT.getText().matches("0[0-9]{9}")
                && !dichVuChon.isEmpty() && cboGio.isEnabled() && cboGio.getSelectedItem() != null);
    }

    private boolean kiemTraLienHe() {
        xoaThongBao();
        if (cheDo == CheDo.CREATE && deXuatDangChon == null && !daXacMinh()) {
            thongBao("Cần xác minh số điện thoại hoặc chọn đúng hồ sơ trước khi lưu lịch.");
            return false;
        }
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

    private JPanel haiCot(JPanel trai,JPanel phai) {
        JPanel p=new JPanel(new GridLayout(1,2,28,0));p.setOpaque(false);p.setBorder(new EmptyBorder(20,24,12,24));
        p.add(trai);
        p.add(phai);
        return p;
    }

    private void datForm(JPanel p,JComponent nut) {
        vungForm.removeAll();vungForm.setBackground(Color.WHITE);
        var noiDung = new ManHinhGUI.FormCuon(p);
        noiDung.setOpaque(false);
        JScrollPane cuon=new JScrollPane(noiDung);cuon.setBorder(null);cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);cuon.getViewport().setBackground(Color.WHITE);cuon.getVerticalScrollBar().setUnitIncrement(24);
        vungForm.add(cuon,BorderLayout.CENTER);
        chanForm.removeAll();chanForm.setOpaque(true);chanForm.setBackground(Color.WHITE);chanForm.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,GiaoDienChung.VIEN),new EmptyBorder(12,24,16,24)));
        lblThongBao.setPreferredSize(new Dimension(700,24));
        JPanel thongTin=new JPanel(new BorderLayout(16,0));thongTin.setOpaque(false);
        if(!dangTiepNhan())thongTin.add(lblThoiLuong,BorderLayout.WEST);
        thongTin.add(lblThongBao,BorderLayout.CENTER);chanForm.add(thongTin,BorderLayout.NORTH);
        JPanel hanhDong=new JPanel(new BorderLayout(12,0));hanhDong.setOpaque(false);hanhDong.add(btnDong,BorderLayout.WEST);hanhDong.add(nut,BorderLayout.CENTER);chanForm.add(hanhDong,BorderLayout.SOUTH);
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
            Rectangle bounds=getGraphicsConfiguration().getBounds();Insets insets=Toolkit.getDefaultToolkit().getScreenInsets(getGraphicsConfiguration());
            int w=Math.min(1120,bounds.width-insets.left-insets.right-48),h=Math.min(740,bounds.height-insets.top-insets.bottom-48);
            hopThoai.setSize(w,h);hopThoai.setMinimumSize(new Dimension(Math.min(900,w),Math.min(560,h)));
            // Center on the usable screen, not the inner page below its header.
            hopThoai.setLocation(bounds.x+insets.left+(bounds.width-insets.left-insets.right-w)/2,
                    bounds.y+insets.top+(bounds.height-insets.top-insets.bottom-h)/2);
        }
        hopThoai.setTitle(ten);tieuDeHopThoai.setText(ten);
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
                +(h.getNhanTaiKham()==null?"":"<br>"+html(h.getNhanTaiKham()))+"</html>");
    }

    private void capNhatTrong(){
        if(ngayCards.getComponentCount()==0)return;
        ((CardLayout)ngayCards.getLayout()).show(ngayCards,tblNgay.getRowCount()==0?"TRONG":"BANG");
        boolean co=lichTrongTuan.stream().anyMatch(this::hopBoLoc);
        if(tuanCards.getComponentCount()>0)((CardLayout)tuanCards.getLayout()).show(tuanCards,co?"BANG":"TRONG");
        soLich.setText(tblNgay.getRowCount()+" lịch hẹn");
    }

    private void moDeXuat(String so){
        if(dangGhi)return;
        Window owner=hopThoai==null?SwingUtilities.getWindowAncestor(this):hopThoai;
        JDialog d=new JDialog(owner,"Đề xuất tái khám",Dialog.ModalityType.DOCUMENT_MODAL);
        d.add(new DeXuatTaiKhamPanel(phien,so,dx->{
            d.dispose();
            if(dangGhi||!choBoNhap())return;
            // Đợi dialog chọn đề xuất trả quyền điều khiển về form lịch.
            SwingUtilities.invokeLater(()->{
                themMoi();datDeXuat(dx);txtSDT.setText(dx.soDienThoai());txtHoTen.setText(dx.hoTen());
                txtLyDo.setText(dx.lyDo());txtNgay.setNgay(dx.tuNgay().isBefore(ThoiGian.homNay())?ThoiGian.homNay():dx.tuNgay());
                dichVuChon.clear();dx.dichVu().forEach(dichVuChon::addElement);capNhatDichVu();taiCa();
                String huongDan=dx.denNgay()==null?"Ngày gợi ý "+dx.tuNgay().format(dinhDang)
                        +" · Chọn ngày phù hợp, rồi chọn ca và giờ":"Chọn ca và giờ trong khoảng ngày đề xuất";
                thongBao(huongDan+" · "+DeXuatTaiKham.nhanTaiKham(dx.tenPhacDo(),dx.tenDot())
                        +(dx.tenBuoi()==null?"":" · "+dx.tenBuoi()));
            });
        }));
        d.setSize(Math.min(1050,getGraphicsConfiguration().getBounds().width-80),480);d.setLocationRelativeTo(this);d.setVisible(true);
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
