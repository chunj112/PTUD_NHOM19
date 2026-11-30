package iuh.se.nhom19.gui;

import iuh.se.nhom19.entity.enums.*;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.*;
import java.time.format.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;
import iuh.se.nhom19.bus.TiepNhanBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.utils.PhienDangNhap;
import iuh.se.nhom19.utils.ThoiGian;
import iuh.se.nhom19.utils.QuyTacDatLich;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

/** Trang lịch toàn chiều rộng, form trong dialog; giữ toàn bộ nghiệp vụ ở BUS. */
public class TiepNhanLichHenGUI extends JPanel {
    private final TiepNhanBUS bus;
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
    private final JTextField timDichVu=new JTextField();
    private List<DichVu> danhMucDichVu=new ArrayList<>();
    private final DefaultListModel<DichVuLichHen> dichVuChon = new DefaultListModel<>();
    private final JList<DichVuLichHen> lstDichVu = new JList<>(dichVuChon);
    private final JButton btnThemDV = GiaoDienChung.nut("Thêm dịch vụ", true),
            btnBoDV = GiaoDienChung.nut("Bỏ dịch vụ", false);
    private final JLabel lblThoiLuong = GiaoDienChung.chu("Chưa chọn dịch vụ", 11, false);
    private LichHen lichDangChon;
    private DeXuatTaiKham deXuatDangChon;
    private boolean khongHenHienTai;
    private boolean dangTiepNhan;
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
    private final JLabel lblHoSo = GiaoDienChung.chu("Chưa kiểm tra hồ sơ", 11, false);
    private final JTextField txtHoTen = new JTextField(), txtSDT = new JTextField();
    private final BoChonNgay txtNgay = new BoChonNgay();
    private final JTextField txtPhong = new JTextField();
    private final JTextField txtKetThuc = new JTextField(), txtLyDo = new JTextField();
    private final JTextField txtNgaySinh = new BoChonNgay(LocalDate.of(2000, 1, 1)), txtDiaChi = new JTextField();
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
    private final DefaultTableModel bangNgay = new DefaultTableModel(
            new String[] { "Giờ hẹn", "Khách hàng", "SĐT", "Nha sĩ", "Phòng", "Trạng thái" }, 0) {
        public boolean isCellEditable(int hang, int cot) {
            return false;
        }
    };
    private final JTable tblNgay = new JTable(bangNgay);
    private boolean dangDienDuLieu;
    private String soHoSoDaTra = "";
    private String tenTuHoSo;

    public TiepNhanLichHenGUI(PhienDangNhap phien) {
        this(phien,new TiepNhanBUS(phien));
    }

    // Package-private injection point used only by GUI tests outside src.
    TiepNhanLichHenGUI(PhienDangNhap phien,TiepNhanBUS nguonBUS) {
        this.bus=nguonBUS;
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
        timDichVu.setToolTipText("Nhập một phần tên dịch vụ để lọc danh mục");
        timDichVu.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){locDichVu();}public void removeUpdate(javax.swing.event.DocumentEvent e){locDichVu();}public void changedUpdate(javax.swing.event.DocumentEvent e){locDichVu();}});
        txtSDT.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void doi() {
                if (dangDienDuLieu || dangGhi)
                    return;
                lanTraHoSo++;
                soHoSoDaTra = "";
                lblHoSo.setText("Tra cứu SĐT để kiểm tra hồ sơ");
                lblHoSo.setForeground(GiaoDienChung.PHU);
                if (tenTuHoSo != null && tenTuHoSo.equals(txtHoTen.getText()))
                    txtHoTen.setText("");
                tenTuHoSo = null;
                if (dangTiepNhan && khongHenHienTai) {
                    txtHoTen.setEditable(true);
                    txtNgaySinh.setText("");
                    txtNgaySinh.setEditable(true);
                    cboGioiTinh.setSelectedIndex(0);
                    cboGioiTinh.setEnabled(true);
                    txtDiaChi.setText("");
                    txtDiaChi.setEditable(true);
                }
                capNhatNutLuu();
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { doi(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { doi(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { doi(); }
        });
        txtSDT.addActionListener(e -> {
            if (dangTiepNhan)
                capNhatHoSo();
            else
                traHoSoDatLich();
        });
        txtHoTen.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { capNhatNutLuu(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { capNhatNutLuu(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { capNhatNutLuu(); }
        });
        btnThemDV.addActionListener(e -> {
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
            if (lstDichVu.getSelectedIndex()>=0) dichVuChon.remove(lstDichVu.getSelectedIndex());
            xoaThongBao(); capNhatDichVu();
        });
        cboDichVu.addActionListener(e->btnThemDV.setEnabled(!dangGhi&&cboDichVu.isEnabled()&&cboDichVu.getSelectedItem()!=null));
        lstDichVu.addListSelectionListener(e->btnBoDV.setEnabled(!dangGhi&&lstDichVu.isEnabled()&&lstDichVu.getSelectedIndex()>=0));
        lstDichVu.setCellRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> l,Object v,int index,boolean selected,boolean focus){
                super.getListCellRendererComponent(l,v,index,selected,focus);
                if(v instanceof DichVuLichHen d){String gia=danhMucDichVu.stream().filter(x->x.getMaDV().equals(d.getMaDV())).map(x->ThoiGian.tien(x.getDonGia())).findFirst().orElse("");setText(d.getTenDV()+" · "+d.getThoiLuong()+" phút"+(gia.isEmpty()?"":" · "+gia+" tham khảo"));setToolTipText(getText());}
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
        soLoc.setToolTipText("Nhập SĐT và nhấn Enter để lọc lịch. Để trống để xem lịch của ngày đang chọn.");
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
                setToolTipText(v==null?null:v.toString());return this;
            }
        });
        tblNgay.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean selected,boolean focus,int row,int col){
                super.getTableCellRendererComponent(t,v,selected,false,row,col);
                String value=String.valueOf(v);Color mau="Đã hủy".equals(value)?GiaoDienChung.DO:"Đã tiếp nhận".equals(value)?GiaoDienChung.XANH:GiaoDienChung.VANG;
                setForeground(mau);setBackground(selected?Color.decode("#EDF7F8"):row==hangHover?GiaoDienChung.NEN:Color.WHITE);
                setFont(t.getFont().deriveFont(Font.BOLD,12f));setBorder(new EmptyBorder(10,12,10,12));setToolTipText(value);return this;
            }
        });
        tblNgay.addMouseMotionListener(new java.awt.event.MouseMotionAdapter(){public void mouseMoved(java.awt.event.MouseEvent e){int row=tblNgay.rowAtPoint(e.getPoint());if(row!=hangHover){hangHover=row;tblNgay.repaint();}}});
        tblNgay.addMouseListener(new java.awt.event.MouseAdapter(){public void mouseExited(java.awt.event.MouseEvent e){hangHover=-1;tblNgay.repaint();}public void mouseClicked(java.awt.event.MouseEvent e){if(e.getClickCount()==2&&tblNgay.getSelectedRow()>=0)moChiTiet();}});
        int[] rong={145,220,150,220,85,175};
        for(int i=0;i<rong.length;i++){tblNgay.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);tblNgay.getColumnModel().getColumn(i).setMinWidth(i==4?65:i==5?145:100);}
        ngayCards.setOpaque(false);ngayCards.add(PhongCachLichHen.cuonBang(tblNgay),"BANG");ngayCards.add(PhongCachLichHen.trong(()->btnThem.doClick()),"TRONG");
        JPanel theBang=PhongCachLichHen.card();
        JPanel dauBang=new JPanel(new BorderLayout());dauBang.setOpaque(false);dauBang.add(GiaoDienChung.chu("Lịch hẹn theo ngày",16,true),BorderLayout.WEST);dauBang.add(soLich,BorderLayout.EAST);
        theBang.add(dauBang,BorderLayout.NORTH);theBang.add(ngayCards,BorderLayout.CENTER);ngay.add(theBang,BorderLayout.CENTER);
        tab.addTab("Lịch ngày",ngay);tab.addTab("Lịch tuần",taoLichTuan());
        JPanel cheDo=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));cheDo.setOpaque(false);
        JButton tabNgay=PhongCachLichHen.nut("Lịch ngày",false),tabTuan=PhongCachLichHen.nut("Lịch tuần",false);
        cheDo.add(tabNgay);cheDo.add(tabTuan);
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
        hangTacVu.add(cheDo, BorderLayout.WEST);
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
        for(JButton b:new JButton[]{btnSua,btnLuu,btnMoi,btnHuy,btnTiepNhan,btnThemDV,btnBoDV})PhongCachLichHen.caoNut(b);
        lblThongBao.addPropertyChangeListener("text",e->{thongBaoTrang.setText(lblThongBao.getText());thongBaoTrang.setForeground(lblThongBao.getForeground());});
        taiKham.addActionListener(e->moDeXuat(phien));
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
            if (dangGhi || !kiemTraLienHe())
                return;
            try {
                QuyTacDatLich.tongPhut(layDichVuChon());
                LichHen h = new LichHen();
                h.setMaLH(lichDangChon == null ? null : lichDangChon.getMaLH());
                h.setMaDX(lichDangChon != null ? lichDangChon.getMaDX()
                        : deXuatDangChon == null ? null : deXuatDangChon.maDX());
                h.setHoTen(txtHoTen.getText().trim());
                h.setSoDienThoai(txtSDT.getText());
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
                    khoaForm(false);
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
                    khoaForm(true);
                });
            }
        });
        btnTiepNhan.addActionListener(e -> moTiepNhan(false));
        khongHen.addActionListener(e -> {
            if (dangGhi)
                return;
            if (!choBoNhap()) return;
            dichVuChon.clear();
            dangDienDuLieu = true;
            tblNgay.clearSelection();
            dangDienDuLieu = false;
            txtHoTen.setText("");
            txtSDT.setText("");
            txtNgaySinh.setText("");
            txtDiaChi.setText("");
            txtLyDo.setText("");
            cboNhaSi.setSelectedIndex(0);
            cboCa.setSelectedIndex(0);
            moTiepNhan(true);
        });
        txtSDT.addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                capNhatHoSo();
            }
        });
        soLoc.addActionListener(e -> {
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
        hienFormLich();
        khoaForm(true);
        taiDuLieu();
        taiCa();
        thucHien(bus::layDichVuDatLich, ds -> {
            danhMucDichVu=ds;locDichVu();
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
                    String mau = h.getTrangThai() == TrangThaiLichHen.DA_HUY ? "#C43838"
                            : h.getTrangThai() == TrangThaiLichHen.DA_DEN ? "#18794E" : "#8A6D00";
                    setText("<html>" + h.getGioBatDau() + "–" + h.getGioKetThuc() + "<br>" + html(h.getHoTen()) + "<br>"
                            + html(h.getNhaSi().getHoTen()) + "<br><font color='#5B7185'>Nha sĩ</font><br>"
                            + html(h.getMaPhong()) + "<br><font color='" + mau
                            + "'>" + trangThai + "</font></html>");
                    setToolTipText(h.getMaLH() + " · " + h.getHoTen() + " · Nha sĩ " + h.getNhaSi().getHoTen() + " · "
                            + h.getMaPhong());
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
        return hopTrangThai && h.getSoDienThoai().contains(txtLocSDT.getText().trim()) && (cboLocNhaSi.getSelectedIndex() <= 0
                || (h.getNhaSi().getMaNV() + " · " + h.getNhaSi().getHoTen()).equals(cboLocNhaSi.getSelectedItem()));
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
        dangTiepNhan = false;
        lanTraHoSo++;
        soHoSoDaTra = "";
        tenTuHoSo = null;
        khongHenHienTai = false;
        lblHoSo.setText("Chưa kiểm tra hồ sơ");
        lblHoSo.setForeground(GiaoDienChung.CHU);
        JPanel trai=GiaoDienChung.doc(),phai=GiaoDienChung.doc();
        PhongCachLichHen.them(trai,GiaoDienChung.chu("Bệnh nhân & dịch vụ",15,true));
        JButton tra=PhongCachLichHen.nut("Tra cứu SĐT",false);
        tra.addActionListener(e->traHoSoDatLich());txtSDT.putClientProperty("JTextField.placeholderText","Nhập 10 số điện thoại");
        JPanel hangTra=new JPanel(new BorderLayout(8,0));hangTra.setOpaque(false);hangTra.add(PhongCachLichHen.oNhap("Số điện thoại *",txtSDT),BorderLayout.CENTER);
        JPanel nutTra=new JPanel(new BorderLayout());nutTra.setOpaque(false);nutTra.add(tra,BorderLayout.SOUTH);hangTra.add(nutTra,BorderLayout.EAST);
        PhongCachLichHen.them(trai,hangTra);PhongCachLichHen.them(trai,lblHoSo);
        PhongCachLichHen.them(trai,PhongCachLichHen.oNhap("Họ tên bệnh nhân *",txtHoTen));
        timDichVu.putClientProperty("JTextField.placeholderText","Tìm dịch vụ theo tên");
        PhongCachLichHen.them(trai,PhongCachLichHen.oNhap("Dịch vụ dự kiến *",timDichVu));
        PhongCachLichHen.them(trai,PhongCachLichHen.oNhap("Chọn dịch vụ · Giá chỉ mang tính tham khảo",cboDichVu));
        JPanel nutDV=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));nutDV.setOpaque(false);nutDV.add(btnBoDV);nutDV.add(btnThemDV);PhongCachLichHen.them(trai,nutDV);
        JScrollPane ds=new JScrollPane(lstDichVu);ds.setPreferredSize(new Dimension(400,82));ds.setMinimumSize(new Dimension(0,82));ds.setMaximumSize(new Dimension(Integer.MAX_VALUE,82));ds.setBorder(BorderFactory.createLineBorder(GiaoDienChung.VIEN));
        lstDichVu.setBackground(Color.WHITE);lstDichVu.setSelectionBackground(Color.decode("#EDF7F8"));lstDichVu.setSelectionForeground(GiaoDienChung.CHU);lstDichVu.setFixedCellHeight(30);
        PhongCachLichHen.them(trai,ds);lblThoiLuong.setFont(lblThoiLuong.getFont().deriveFont(Font.BOLD,13f));
        PhongCachLichHen.them(phai,GiaoDienChung.chu("Thời gian & phòng khám",15,true));
        PhongCachLichHen.them(phai,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày khám *",txtNgay),PhongCachLichHen.oNhap("Ca còn chỗ *",cboCa)));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Nha sĩ trong ca *",cboNhaSi));
        PhongCachLichHen.them(phai,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Giờ bắt đầu *",cboGio),PhongCachLichHen.oNhap("Kết thúc dự kiến",txtKetThuc)));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Phòng khám · Tự điền theo ca",txtPhong));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Lý do khám",txtLyDo));
        JLabel huongDan=GiaoDienChung.chu("<html>Chỉ hiển thị khung giờ đủ thời lượng dịch vụ.<br><br>Dịch vụ đăng ký là dự kiến. Nha sĩ xác nhận dịch vụ thực hiện khi khám.</html>",12,false);huongDan.setForeground(GiaoDienChung.PHU);PhongCachLichHen.them(phai,huongDan);
        JPanel p=haiCot(trai,phai);datForm(p,vungNutLich);
        capNhatGio();
    }

    private void khoaForm(boolean khoa) {
        for (JTextField o : new JTextField[] { txtHoTen, txtSDT, txtNgay, txtLyDo })
            o.setEditable(!khoa);
        cboNhaSi.setEnabled(!khoa);
        cboCa.setEnabled(!khoa);
        cboGio.setEnabled(!khoa);
        cboDichVu.setEnabled(!khoa);
        lstDichVu.setEnabled(!khoa);
        btnThemDV.setEnabled(!khoa&&cboDichVu.getSelectedItem()!=null);
        timDichVu.setEnabled(!khoa);
        btnBoDV.setEnabled(!khoa&&lstDichVu.getSelectedIndex()>=0);
        btnMoi.setEnabled(!khoa);
        capNhatNutLuu();
        btnThem.setEnabled(khoa);
        boolean lichConHieuLuc = lichDangChon != null && lichDangChon.getTrangThai().conChoTiepNhan();
        btnSua.setEnabled(khoa && lichConHieuLuc);
        btnHuy.setEnabled(khoa && lichConHieuLuc);
        btnTiepNhan.setEnabled(khoa && lichConHieuLuc && lichDangChon.getNgayHen().equals(ThoiGian.homNay()));
        btnHuy.setVisible(lichConHieuLuc);
        btnHuyTrang.setVisible(lichConHieuLuc);
        // Chỉ trình bày nhóm thao tác đang dùng, không giữ ba hàng nút bị khóa.
        vungNutLich.removeAll();
        if (khoa) {
            vungNutLich.add(lichDangChon != null && lichDangChon.getTrangThai().conChoTiepNhan()
                    ? GiaoDienChung.hang(btnSua, btnHuy, btnTiepNhan) : GiaoDienChung.hang(btnSua));
        } else {
            vungNutLich.add(GiaoDienChung.hang(btnMoi, btnLuu));
        }
        capNhatThongTinChon();
        vungNutLich.revalidate();
        vungNutLich.repaint();
    }

    private void themMoi() {
        if (dangGhi || !choBoNhap())
            return;
        xoaFormLich();
        khoaForm(false);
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
        timDichVu.setText("");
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
        khoaForm(true);
        banNhapGoc = anhNhap();
    }

    private void boChonLich() {
        if (lichDangChon != null && !dangGhi && !dangTiepNhan && !txtHoTen.isEditable())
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
        khoaForm(false);
        dienDanhSachCa();
        banNhapGoc = anhNhap();
        btnLuu.setText("Lưu thay đổi");
        moHopThoai("Sửa lịch hẹn");
    }

    private boolean chonLich(LichHen h) {
        if (dangGhi || !choBoNhap())
            return false;
        deXuatDangChon=null;
        lichDangChon = h;
        dangDienDuLieu = true;
        if(h.getMaDX()!=null){String ma=h.getMaLH();thucHien(()->bus.layDeXuat(h.getMaDX()),dx->{if(lichDangChon!=null&&lichDangChon.getMaLH().equals(ma)){deXuatDangChon=dx;capNhatDichVu();}});}
        txtHoTen.setText(h.getHoTen());
        txtSDT.setText(h.getSoDienThoai());
        txtNgay.setText(h.getNgayHen().format(dinhDang));
        txtPhong.setText(h.getMaPhong());
        cboGio.setSelectedItem(h.getGioBatDau().toString());
        txtLyDo.setText(h.getLyDoKham());
        dichVuChon.clear();
        cboDichVu.setSelectedItem(null);
        for (DichVuLichHen d : h.getDichVuDuKien()) dichVuChon.addElement(d);
        lblThoiLuong.setText(dichVuChon.isEmpty() ? "Lịch cũ: chưa lưu dịch vụ dự kiến" : "Tổng: "+tongPhutChon()+" phút");
        dangDienDuLieu = false;
        hienFormLich();
        khoaForm(true);
        taiCa();
        return true;
    }

    private void moTiepNhan(boolean khongHen) {
        if (dangGhi || (!khongHen && (lichDangChon == null
                || !lichDangChon.getTrangThai().conChoTiepNhan())))
            return;
        xoaThongBao();
        deXuatDangChon=null;
        dangTiepNhan = true;
        khongHenHienTai = khongHen;
        soHoSoDaTra = "";
        lanTraHoSo++;
        if (khongHen) {
            lichDangChon = null;
            txtNgay.setText(ThoiGian.homNay().format(dinhDang));
            taiCa();
        }
        JPanel trai=GiaoDienChung.doc(),phai=GiaoDienChung.doc();
        PhongCachLichHen.them(trai,GiaoDienChung.chu("Thông tin bệnh nhân",15,true));
        if(!khongHen && lichDangChon!=null)PhongCachLichHen.them(phai,GiaoDienChung.chu(lichDangChon.getMaLH()+" · "+lichDangChon.getGioBatDau()+"–"+lichDangChon.getGioKetThuc(),13,true));
        txtSDT.setEditable(khongHen);txtHoTen.setEditable(khongHen);
        PhongCachLichHen.them(trai,PhongCachLichHen.oNhap("Số điện thoại *",txtSDT));PhongCachLichHen.them(trai,lblHoSo);
        PhongCachLichHen.them(trai,PhongCachLichHen.oNhap("Họ tên *",txtHoTen));
        PhongCachLichHen.them(trai,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày sinh *",txtNgaySinh),PhongCachLichHen.oNhap("Giới tính *",cboGioiTinh)));
        PhongCachLichHen.them(trai,PhongCachLichHen.oNhap("Địa chỉ",txtDiaChi));
        cboNhaSi.setEnabled(khongHen);cboCa.setEnabled(khongHen);
        PhongCachLichHen.them(phai,GiaoDienChung.chu("Thông tin lần khám",15,true));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Ca làm việc *",cboCa));PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Nha sĩ trong ca *",cboNhaSi));
        PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Phòng khám",txtPhong));txtLyDo.setEditable(true);PhongCachLichHen.them(phai,PhongCachLichHen.oNhap("Lý do khám *",txtLyDo));
        PhongCachLichHen.them(phai,GiaoDienChung.chu("<html>Khách mới được tạo hồ sơ lâu dài và phiếu khám trong cùng lần xác nhận.<br><br>Tiếp nhận thành công sẽ cấp số thứ tự và chuyển vào danh sách chờ khám.</html>",12,false));
        JPanel p=haiCot(trai,phai);
        JButton ve = PhongCachLichHen.nut("Về chi tiết lịch", false), tao = PhongCachLichHen.nut("Tạo phiếu khám", true);
        ve.addActionListener(e -> {
            if (chonLich(lichDangChon))
                moHopThoai("Chi tiết lịch hẹn");
        });
        tao.addActionListener(e -> {
            if (dangGhi || !kiemTraLienHe())
                return;
            try {
                LocalDate.parse(txtNgaySinh.getText().trim(), dinhDang);
            } catch (DateTimeParseException loi) {
                thongBao("Nhập ngày sinh hợp lệ theo dd/MM/yyyy.");
                return;
            }
            if (cboGioiTinh.getSelectedIndex() == 0) {
                thongBao("Chọn giới tính.");
                return;
            }
            if (xacNhan("Tạo phiếu khám? Khách mới sẽ được tạo hồ sơ cùng lần tiếp nhận này.")) {
                try {
                    BenhNhan b = new BenhNhan();
                    b.setHoTen(txtHoTen.getText().trim());
                    b.setSoDienThoai(txtSDT.getText());
                    b.setNgaySinh(LocalDate.parse(txtNgaySinh.getText(), dinhDang));
                    b.setGioiTinh("Nam".equals(cboGioiTinh.getSelectedItem()));
                    b.setDiaChi(txtDiaChi.getText());
                    String ma = khongHenHienTai ? null : lichDangChon.getMaLH(), ca = caDangChon().getMaPC(),
                            lyDo = txtLyDo.getText();
                    tao.setEnabled(false);
                    ve.setEnabled(false);
                    khoaKhiGhi(true);
                    thucHien(() -> bus.tiepNhan(ma, ca, b, lyDo), pk -> {
                        khoaKhiGhi(false);
                        xoaFormLich();
                        thongBaoThanhCong("Đã tạo " + pk.getMaPhieuKham() + " · STT "
                                + String.format("%03d", pk.getSoThuTu()) + " · Chờ khám");
                        taiDuLieu();
                    }, () -> {
                        khoaKhiGhi(false);
                        tao.setEnabled(true);
                        ve.setEnabled(true);
                    });
                } catch (Exception loi) {
                    thongBao(loi.getMessage());
                }
            }
        });
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nut.setOpaque(false);
        if (!khongHen)
            nut.add(ve);
        nut.add(tao);
        datForm(p,nut);banNhapGoc=anhNhap();capNhatHoSo();
        moHopThoai(khongHen?"Tiếp nhận không hẹn":"Tiếp nhận lịch hẹn");
    }

    private void capNhatHoSo() {
        if (!dangTiepNhan)
            return;
        if (!txtSDT.getText().matches("0[0-9]{9}"))
            return;
        String sdt = txtSDT.getText();
        if (sdt.equals(soHoSoDaTra))
            return;
        int lan = ++lanTraHoSo;
        txtNgaySinh.setText("");
        cboGioiTinh.setSelectedIndex(0);
        txtDiaChi.setText("");
        thucHien(() -> bus.traHoSo(sdt), b -> {
            if (lan != lanTraHoSo || !dangTiepNhan || !txtSDT.getText().equals(sdt))
                return;
            soHoSoDaTra = sdt;
            boolean co = b != null;
            lblHoSo.setText(co ? "Đã có hồ sơ " + b.getMaBN() : "Chưa có hồ sơ — bổ sung thông tin");
            lblHoSo.setForeground(co ? GiaoDienChung.XANH : GiaoDienChung.VANG);
            txtNgaySinh.setEditable(!co);
            cboGioiTinh.setEnabled(!co);
            txtDiaChi.setEditable(!co);
            txtHoTen.setEditable(!co && khongHenHienTai);
            if (co) {
                tenTuHoSo = b.getHoTen();
                txtHoTen.setText(b.getHoTen());
                txtNgaySinh.setText(b.getNgaySinh().format(dinhDang));
                cboGioiTinh.setSelectedItem(b.isGioiTinh() ? "Nam" : "Nữ");
                txtDiaChi.setText(b.getDiaChi());
            }
        });
    }

    private void khoaKhiGhi(boolean khoa) {
        if (khoa) {
            xoaThongBao();
            lanTraHoSo++;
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
            btnThemDV.setEnabled(false); btnBoDV.setEnabled(false);timDichVu.setEnabled(false);
            cboCa.setEnabled(false); cboNhaSi.setEnabled(false); cboGio.setEnabled(false);
        } else if (dangTiepNhan) {
            // Nếu tiếp nhận lỗi, khách không hẹn vẫn được chọn lại ca/nha sĩ để thử lại.
            cboCa.setEnabled(khongHenHienTai);
            cboNhaSi.setEnabled(khongHenHienTai);
        }
    }

    private <T> void thucHien(java.util.concurrent.Callable<T> viec, java.util.function.Consumer<T> xong) {
        thucHien(viec, xong, null);
    }

    private <T> void thucHien(java.util.concurrent.Callable<T> viec, java.util.function.Consumer<T> xong,
            Runnable khiLoi) {
        int lan = lanThongBao;
        new SwingWorker<T, Void>() {
            protected T doInBackground() throws Exception {
                return viec.call();
            }

            protected void done() {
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

    private void taiDuLieu() {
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
                        bangNgay.addRow(new Object[] { h.getGioBatDau() + "–" + h.getGioKetThuc(), h.getHoTen(),
                                h.getSoDienThoai(), h.getNhaSi().getHoTen(), h.getMaPhong(),
                                h.getTrangThai().getTenHienThi() });
                    }
                }
                for (String t : ten)
                    cboLocNhaSi.addItem(t);
                if (ten.contains(boLoc))
                    cboLocNhaSi.setSelectedItem(boLoc);
                dangDienDuLieu = false;
                locDanhSach();
                if (!dangTiepNhan && !txtHoTen.isEditable())
                    khoaForm(true);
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
        if (dangDienDuLieu) return;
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
            thucHien(() -> {
                DuLieuCa k = new DuLieuCa();
                k.ca = bus.layCa(ngay);
                k.lich = bus.layLich(ngay, ngay);
                return k;
            }, k -> {
                if (lan != lanTaiCa) return;
                danhSachCa = new ArrayList<>(k.ca);
                lichTrongNgay = new ArrayList<>(k.lich);
                dienDanhSachCa();
                if(deXuatDangChon!=null) {
                    for(PhanCong ca:danhSachCa)if(ca.getNhanVien().getMaNV().equals(deXuatDangChon.maNhaSi())&&caConCho(ca)){
                        cboCa.setSelectedItem(nhanCa(ca));cboNhaSi.setSelectedItem(nhanNhaSi(ca));break;
                    }
                }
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

    private void locDichVu(){
        String tu=timDichVu.getText().trim().toLowerCase(java.util.Locale.ROOT);
        cboDichVu.removeAllItems();cboDichVu.addItem(null);
        for(var dv:danhMucDichVu)if(dv.getTenDV().toLowerCase(java.util.Locale.ROOT).contains(tu))cboDichVu.addItem(dv);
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

    private boolean caConCho(PhanCong ca) {
        if (dangTiepNhan || !cboGio.isEnabled()) return true;
        int phut = tongPhutChon();
        return !QuyTacDatLich.gioTrong(ca, phut == 0 ? 15 : phut, lichTrongNgay,
                lichDangChon == null ? null : lichDangChon.getMaLH(), ThoiGian.bayGio()).isEmpty();
    }

    private void capNhatDichVu() {
        try {
            lblThoiLuong.setText(dichVuChon.isEmpty() ? "Chọn dịch vụ để xem giờ trống" : "Tổng thời lượng dự kiến: " + tongPhutChon() + " phút");
            dienDanhSachCa();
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
                            lichDangChon == null ? null : lichDangChon.getMaLH(), ThoiGian.bayGio()))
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
        if (!cboGio.isEnabled() && lichDangChon != null) {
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
        btnLuu.setEnabled(!dangGhi && !dangTiepNhan && txtHoTen.isEditable()
                && !txtHoTen.getText().isBlank() && txtSDT.getText().matches("0[0-9]{9}")
                && !dichVuChon.isEmpty() && cboGio.isEnabled() && cboGio.getSelectedItem() != null);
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

    private JPanel haiCot(JPanel trai,JPanel phai) {
        JPanel p=new JPanel(new GridLayout(1,2,28,0));p.setOpaque(false);p.setBorder(new EmptyBorder(20,24,12,24));
        p.add(trai);
        p.add(phai);
        return p;
    }

    private void datForm(JPanel p,JComponent nut) {
        vungForm.removeAll();vungForm.setBackground(Color.WHITE);
        JScrollPane cuon=new JScrollPane(p);cuon.setBorder(null);cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);cuon.getViewport().setBackground(Color.WHITE);cuon.getVerticalScrollBar().setUnitIncrement(24);
        vungForm.add(cuon,BorderLayout.CENTER);
        chanForm.removeAll();chanForm.setOpaque(true);chanForm.setBackground(Color.WHITE);chanForm.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,GiaoDienChung.VIEN),new EmptyBorder(12,24,16,24)));
        lblThongBao.setPreferredSize(new Dimension(700,24));
        JPanel thongTin=new JPanel(new BorderLayout(16,0));thongTin.setOpaque(false);
        if(!dangTiepNhan)thongTin.add(lblThoiLuong,BorderLayout.WEST);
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

    private void moChiTiet(){if(dangGhi||lichDangChon==null)return;moHopThoai("Chi tiết lịch hẹn");}

    private void capNhatThongTinChon(){
        btnChiTiet.setEnabled(lichDangChon!=null&&!dangGhi);
        if(lichDangChon==null){thongTinChon.setText("Chọn một lịch để xem chi tiết hoặc tiếp nhận");return;}
        var h=lichDangChon;thongTinChon.setText("<html><b>"+html(h.getHoTen())+"</b> · "+html(h.getSoDienThoai())+"<br>"+h.getGioBatDau()+"–"+h.getGioKetThuc()+" · "+html(h.getMaPhong())+" · "+h.getTrangThai().getTenHienThi()+"</html>");
    }

    private void capNhatTrong(){
        if(ngayCards.getComponentCount()==0)return;
        ((CardLayout)ngayCards.getLayout()).show(ngayCards,tblNgay.getRowCount()==0?"TRONG":"BANG");
        boolean co=lichTrongTuan.stream().anyMatch(this::hopBoLoc);
        if(tuanCards.getComponentCount()>0)((CardLayout)tuanCards.getLayout()).show(tuanCards,co?"BANG":"TRONG");
        soLich.setText(tblNgay.getRowCount()+" lịch hẹn");
    }

    private void traHoSoDatLich(){
        if(dangGhi||!txtSDT.isEditable())return;String so=txtSDT.getText().trim();int lan=++lanTraHoSo;
        try{bus.kiemTraSDT(so);}catch(Exception loi){thongBao(loi.getMessage());txtSDT.requestFocusInWindow();return;}
        lblHoSo.setText("Đang tìm hồ sơ");
        thucHien(() -> bus.traHoSo(so), b -> {
            if (lan != lanTraHoSo || !so.equals(txtSDT.getText().trim()))
                return;
            lblHoSo.setText(b == null ? "Chưa có hồ sơ · Sẽ tạo khi tiếp nhận" : "Đã có hồ sơ · " + b.getMaBN());
            lblHoSo.setForeground(b == null ? GiaoDienChung.VANG : GiaoDienChung.XANH);
            if (b != null) {
                tenTuHoSo = b.getHoTen();
                txtHoTen.setText(tenTuHoSo);
            }
        });
    }

    private void moDeXuat(PhienDangNhap phien){
        if(dangGhi)return;JDialog d=new JDialog(SwingUtilities.getWindowAncestor(this),"Đề xuất tái khám",Dialog.ModalityType.DOCUMENT_MODAL);
        d.add(new DeXuatTaiKhamPanel(phien,dx->{if(dangGhi||!choBoNhap())return;d.dispose();themMoi();deXuatDangChon=dx;txtSDT.setText(dx.soDienThoai());txtHoTen.setText(dx.hoTen());txtLyDo.setText(dx.lyDo());txtNgay.setNgay(dx.tuNgay().isBefore(ThoiGian.homNay())?ThoiGian.homNay():dx.tuNgay());dichVuChon.clear();dx.dichVu().forEach(dichVuChon::addElement);capNhatDichVu();taiCa();thongBao("Chọn ca và xác nhận giờ hẹn theo đề xuất "+dx.maDX());}));
        d.setSize(Math.min(1050,getGraphicsConfiguration().getBounds().width-80),480);d.setLocationRelativeTo(this);d.setVisible(true);
    }

    private String anhNhap() {
        return txtHoTen.getText() + "|" + txtSDT.getText() + "|" + txtNgay.getText() + "|" + txtLyDo.getText() + "|"
                + txtNgaySinh.getText() + "|" + txtDiaChi.getText() + "|" + cboNhaSi.getSelectedItem() + "|"
                + cboCa.getSelectedItem() + "|" + cboGio.getSelectedItem() + "|" + cboGioiTinh.getSelectedItem()
                + "|" + layDichVuChon();
    }

    private boolean choBoNhap() {
        return !(txtHoTen.isEditable() || dangTiepNhan) || banNhapGoc.equals(anhNhap())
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
