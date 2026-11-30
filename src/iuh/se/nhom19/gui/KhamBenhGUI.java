package iuh.se.nhom19.gui;

import iuh.se.nhom19.entity.enums.*;

import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.KhamBenhBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.utils.PhienDangNhap;
import iuh.se.nhom19.utils.ThoiGian;

/**
 * Một JPanel giữ cùng phiếu trong cả ba tab; không tạo lại form khi đổi tab.
 */
public class KhamBenhGUI extends JPanel {
    private final KhamBenhBUS bus;
    private final PhienDangNhap phien;
    private SoDoRangPanel soDo;
    private PhacDoPanel phacDo;
    private final String maPhieu;
    private final Runnable veDanhSach;
    private final DateTimeFormatter ngay = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private final NumberFormat tien = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
    private PhieuKham phieu;
    private HoSoBenhAn hoSo;
    private List<DichVu> dichVuDanhMuc = new ArrayList<>();
    private List<PhieuKham> lichSu = new ArrayList<>();
    private List<PhieuKham> lichSuHienThi = new ArrayList<>();
    private ChiTietPhieuKham dongChon;
    private String cheDoDichVu = "XEM";
    private boolean dangXuLy, dangDien, suaTienSu, trongCa;
    private final JLabel lblTongTien = GiaoDienChung.chu("Tổng tiền dịch vụ: 0 đ", 16, true);
    private final JPanel thongTinBenhNhan = GiaoDienChung.doc(), thongTinHoSo = GiaoDienChung.doc();
    private final JLabel canhBaoYTe=GiaoDienChung.chu(" ",11,true);
    private final JLabel lblTieuDe = GiaoDienChung.chu("Khám bệnh", 22, true);
    private final JLabel lblBenhNhan = GiaoDienChung.chu(" ", 12, false),
            lblTrangThai = GiaoDienChung.chu(" ", 12, false);
    private final JLabel lblThongBao = GiaoDienChung.chu(" ", 12, false), lblDichVu = GiaoDienChung.chu(" ", 11, false);
    private final JLabel lblSoLuong = GiaoDienChung.chu(" ", 11, false), lblTienSu = GiaoDienChung.chu(" ", 11, false);
    private final JTextArea txtLamSan = new JTextArea(3, 12), txtChanDoan = new JTextArea(3, 12),
            txtGhiChu = new JTextArea(3, 12);
    private final JTextArea txtGhiChuDichVu = new JTextArea(3, 12), txtTienSu = new JTextArea(3, 12),
            txtDiUng = new JTextArea(2, 12), txtCanhBao = new JTextArea(2, 12);
    private final JTextArea txtChiTietLichSu = new JTextArea();
    private final JTextField txtSoLuong = new JTextField("1"),
            txtTuNgay = new BoChonNgay(ThoiGian.homNay().minusYears(2)), txtDenNgay = new BoChonNgay();
    private int tabTruoc;
    private final JCheckBox ganRang=new JCheckBox("Gắn các răng đang chọn ở tab Sơ đồ răng");
    private final JComboBox<DichVu> cboDichVu = new JComboBox<>();
    private final JComboBox<String> cboNhaSiLichSu = new JComboBox<>(new String[] { "Tất cả nha sĩ" });
    private final JButton btnThem = GiaoDienChung.nut("Thêm", false), btnSua = GiaoDienChung.nut("Sửa", false),
            btnXoa = GiaoDienChung.nut("Xóa", false), btnLuu = GiaoDienChung.nut("Lưu", true);
    private final JButton btnSuaTienSu = GiaoDienChung.nut("Sửa tiền sử", false),
            btnMoiTienSu = GiaoDienChung.nut("Làm mới", false), btnLuuTienSu = GiaoDienChung.nut("Lưu tiền sử", true);
    private final JButton btnVe = GiaoDienChung.nut("Về danh sách chờ", false),
            btnHoanTat = GiaoDienChung.nut("Hoàn tất khám", true);
    private final DefaultTableModel bangDichVu = taoModel("Dịch vụ", "Số lượng", "Đơn giá", "Thành tiền", "Ghi chú", "Thực hiện");
    private final DefaultTableModel bangLichSu = taoModel("Ngày khám", "Nha sĩ", "Chẩn đoán", "Dịch vụ");
    private final JTable tblDichVu = new JTable(bangDichVu), tblLichSu = new JTable(bangLichSu);
    private final DefaultListModel<DichVuLichHen> dangKy = new DefaultListModel<>();
    private final JList<DichVuLichHen> dsDangKy = new JList<>(dangKy);
    private final JButton btnXacNhanDV = GiaoDienChung.nut("Đổi xác nhận thực hiện", false);
    private final JTabbedPane cacTab = new JTabbedPane();

    public KhamBenhGUI(PhienDangNhap phien, String maPhieu, Runnable veDanhSach) {
        this.phien = phien;
        this.bus = new KhamBenhBUS(phien);
        this.maPhieu = maPhieu;
        this.veDanhSach = veDanhSach;
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(24, 24, 24, 24));
        setBackground(GiaoDienChung.NEN);
        JPanel dau = GiaoDienChung.doc();
        GiaoDienChung.them(dau, lblTieuDe);
        JPanel thanh = new JPanel(new BorderLayout());
        thanh.setBackground(Color.decode("#E7F4F6"));
        thanh.setBorder(new EmptyBorder(8, 8, 8, 8));
        thanh.setAlignmentX(Component.LEFT_ALIGNMENT);
        thanh.add(lblBenhNhan, BorderLayout.CENTER);
        thanh.add(lblTrangThai, BorderLayout.EAST);
        dau.add(thanh);
        GiaoDienChung.them(dau,canhBaoYTe);
        add(dau, BorderLayout.NORTH);
        GiaoDienChung.dinhDangTab(cacTab);
        cacTab.addTab("Khám bệnh", taoTabKham());
        cacTab.addTab("Hồ sơ bệnh án", taoTabHoSo());
        cacTab.addTab("Lịch sử khám", taoTabLichSu());
        add(cacTab, BorderLayout.CENTER);
        JPanel duoi = new JPanel(new BorderLayout(10, 6));
        duoi.setOpaque(false);
        duoi.add(lblThongBao, BorderLayout.CENTER);
        JPanel cacNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        cacNut.setOpaque(false);
        cacNut.add(btnVe);
        cacNut.add(btnHoanTat);
        duoi.add(cacNut, BorderLayout.EAST);
        add(duoi, BorderLayout.SOUTH);
        GiaoDienChung.nutNguyHiem(btnXoa);
        ganSuKien();
        // Gắn đủ ba tab vào khung trước, rồi bắt đầu tải nền ở lượt EDT kế tiếp.
        dangXuLy = true;
        capNhatQuyen();
        SwingUtilities.invokeLater(this::taiLanDau);
    }

    private DefaultTableModel taoModel(String... tenCot) {
        return new DefaultTableModel(tenCot, 0) {
            public boolean isCellEditable(int hang, int cot) {
                return false;
            }
        };
    }

    private JPanel vungVanBan(String ten, JTextArea o, int cao) {
        JPanel vung = new JPanel(new BorderLayout(0, 5));
        vung.setOpaque(false);
        o.setRows(0);
        o.setColumns(0);
        o.setLineWrap(true);
        o.setWrapStyleWord(true);
        o.setMargin(new Insets(6, 8, 6, 8));
        vung.add(GiaoDienChung.chu(ten, 11, false), BorderLayout.NORTH);
        JScrollPane cuon = new JScrollPane(o);
        cuon.setBorder(BorderFactory.createLineBorder(GiaoDienChung.VIEN));
        cuon.setPreferredSize(new Dimension(150, cao));
        vung.add(cuon, BorderLayout.CENTER);
        vung.setMaximumSize(new Dimension(Integer.MAX_VALUE, cao + 22));
        return vung;
    }

    private void dinhDangBang(JTable bang) {
        bang.setRowHeight(40);
        bang.setFillsViewportHeight(true);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.setGridColor(GiaoDienChung.VIEN);
        bang.getTableHeader().setReorderingAllowed(false);
        bang.getTableHeader().setPreferredSize(new Dimension(0, 34));
    }

    private void themGon(JPanel form, Component thanhPhan) {
        if (thanhPhan instanceof JComponent o)
            o.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(thanhPhan);
        form.add(Box.createVerticalStrut(3));
    }

    private JPanel taoTabKham() {
        JPanel trang = new JPanel(new BorderLayout(0, 12));
        trang.setOpaque(false);
        JPanel lamSang = new JPanel(new GridLayout(1, 3, 10, 0));
        lamSang.setOpaque(false);
        lamSang.add(vungVanBan("Tình trạng lâm sàng", txtLamSan, 58));
        lamSang.add(vungVanBan("Chẩn đoán", txtChanDoan, 58));
        lamSang.add(vungVanBan("Ghi chú", txtGhiChu, 58));
        trang.add(lamSang, BorderLayout.NORTH);
        dinhDangBang(tblDichVu);
        int[] rongDichVu = { 190, 65, 100, 110, 179 };
        for (int i = 0; i < rongDichVu.length; i++)
            tblDichVu.getColumnModel().getColumn(i).setPreferredWidth(rongDichVu[i]);
        JPanel danhSach = GiaoDienChung.the();
        danhSach.setLayout(new BorderLayout(0, 10));
        JPanel deXuat = new JPanel(new BorderLayout(4,4));
        deXuat.add(GiaoDienChung.chu("Dịch vụ bệnh nhân đăng ký · Chưa tính phí",12,true),BorderLayout.NORTH);
        dsDangKy.setVisibleRowCount(2);
        deXuat.add(new JScrollPane(dsDangKy),BorderLayout.CENTER);
        JButton themDangKy=GiaoDienChung.nut("Thêm vào phiếu khám",false);
        deXuat.add(themDangKy,BorderLayout.EAST);
        themDangKy.addActionListener(e -> {
            DichVuLichHen d=dsDangKy.getSelectedValue();
            if (d==null || dangXuLy || !dangKham()) return;
            btnThem.doClick();
            for (int i=1;i<cboDichVu.getItemCount();i++)
                if(cboDichVu.getItemAt(i).getMaDV().equals(d.getMaDV())) cboDichVu.setSelectedIndex(i);
        });
        danhSach.add(deXuat, BorderLayout.NORTH);
        danhSach.add(new JScrollPane(tblDichVu), BorderLayout.CENTER);
        danhSach.add(lblTongTien, BorderLayout.SOUTH);
        lblSoLuong.setVisible(false);
        lblDichVu.setVisible(false);
        JPanel form = GiaoDienChung.the();
        themGon(form, GiaoDienChung.chu("Dịch vụ trong phiếu khám", 15, true));
        themGon(form, GiaoDienChung.oNhap("Dịch vụ *", cboDichVu));
        themGon(form, GiaoDienChung.oNhap("Số lượng *", txtSoLuong));
        themGon(form, lblSoLuong);
        themGon(form,ganRang);
        themGon(form, GiaoDienChung.chu("Với Trám răng, số lượng là số răng thực hiện.", 11, false));
        themGon(form, vungVanBan("Ghi chú", txtGhiChuDichVu, 40));
        themGon(form,
                GiaoDienChung.chu("<html>Vị trí răng nhập trong ghi chú. Đơn giá lấy từ danh mục.</html>", 11, false));
        JPanel luoiNut = new JPanel(new GridLayout(2, 2, 8, 6));
        luoiNut.setOpaque(false);
        luoiNut.add(btnThem);
        luoiNut.add(btnSua);
        luoiNut.add(btnXoa);
        luoiNut.add(btnLuu);
        JPanel vungNut = new JPanel(new BorderLayout());
        vungNut.setOpaque(false);
        vungNut.add(luoiNut, BorderLayout.EAST);
        vungNut.setMaximumSize(new Dimension(Integer.MAX_VALUE, luoiNut.getPreferredSize().height));
        themGon(form, vungNut);
        themGon(form, btnXacNhanDV);
        JButton trongGoi=GiaoDienChung.nut("Đưa vào gói đã chọn",false),ngoaiGoi=GiaoDienChung.nut("Thu ngoài gói",false);
        themGon(form,GiaoDienChung.hang(trongGoi,ngoaiGoi));
        trongGoi.addActionListener(e->{if(dongChon==null||dangXuLy||phacDo==null)return;String goi=phacDo.keHoachDangChon();if(goi==null){bao(lblDichVu,"Chọn kế hoạch đã chốt giá ở tab Phác đồ trước.",true);return;}String ct=dongChon.getMaCTPK();thucHien(()->bus.nguonTinhPhi(maPhieu,ct,goi),ds->dienBangDichVu(ds,ct),lblDichVu);});
        ngoaiGoi.addActionListener(e->{if(dongChon==null||dangXuLy)return;String ct=dongChon.getMaCTPK();thucHien(()->bus.nguonTinhPhi(maPhieu,ct,null),ds->dienBangDichVu(ds,ct),lblDichVu);});
        btnXacNhanDV.addActionListener(e -> {
            if (dongChon==null || dangXuLy) return;
            String id=dongChon.getMaCTPK(); boolean da=!dongChon.isDaThucHien();
            thucHien(() -> bus.xacNhanDichVu(maPhieu,id,da), ds -> dienBangDichVu(ds,id),lblDichVu);
        });
        themGon(form, GiaoDienChung.chu("Lưu dịch vụ = xác nhận đã thực hiện.",11,false));
        themGon(form, lblDichVu);
        trang.add(chia(danhSach, form), BorderLayout.CENTER);
        return trang;
    }

    private JPanel taoTabHoSo() {
        lblTienSu.setVisible(false);
        JPanel trai = GiaoDienChung.doc();
        JPanel thongTin = GiaoDienChung.the();
        GiaoDienChung.them(thongTin, GiaoDienChung.chu("Thông tin bệnh nhân", 15, true));
        thongTin.add(thongTinBenhNhan);
        GiaoDienChung.them(trai, thongTin);
        JPanel tienSu = GiaoDienChung.the();
        themGon(tienSu, GiaoDienChung.chu("Tiền sử bệnh án", 15, true));
        themGon(tienSu, vungVanBan("Tiền sử bệnh", txtTienSu, 55));
        themGon(tienSu, vungVanBan("Dị ứng", txtDiUng, 36));
        themGon(tienSu, vungVanBan("Ghi chú cảnh báo", txtCanhBao, 36));
        themGon(tienSu, GiaoDienChung.hang(btnSuaTienSu, btnMoiTienSu, btnLuuTienSu));
        themGon(tienSu, lblTienSu);
        GiaoDienChung.them(trai, tienSu);
        JPanel phai = GiaoDienChung.the();
        GiaoDienChung.them(phai, GiaoDienChung.chu("Hồ sơ bệnh án", 15, true));
        phai.add(thongTinHoSo);
        GiaoDienChung.them(phai, GiaoDienChung
                .chu("<html>Tiền sử và dị ứng cập nhật tại đây. Các phiếu đã hoàn tất vẫn chỉ đọc.</html>", 11, false));
        return chia(trai, phai);
    }

    private JPanel taoTabLichSu() {
        JPanel trai = new JPanel(new BorderLayout(0, 12));
        trai.setOpaque(false);
        txtTuNgay.setText(ThoiGian.homNay().minusYears(2).format(ngay));
        txtDenNgay.setText(ThoiGian.homNay().format(ngay));
        trai.add(
                GiaoDienChung.hang(GiaoDienChung.oNhap("Từ ngày", txtTuNgay),
                        GiaoDienChung.oNhap("Đến ngày", txtDenNgay), GiaoDienChung.oNhap("Nha sĩ", cboNhaSiLichSu)),
                BorderLayout.NORTH);
        JPanel danhSach = GiaoDienChung.the();
        danhSach.setLayout(new BorderLayout(0, 10));
        danhSach.add(GiaoDienChung.chu("Các lần khám trước", 15, true), BorderLayout.NORTH);
        dinhDangBang(tblLichSu);
        int[] rongLichSu = { 116, 158, 211, 159 };
        for (int i = 0; i < rongLichSu.length; i++)
            tblLichSu.getColumnModel().getColumn(i).setPreferredWidth(rongLichSu[i]);
        danhSach.add(new JScrollPane(tblLichSu), BorderLayout.CENTER);
        trai.add(danhSach, BorderLayout.CENTER);
        JPanel phai = GiaoDienChung.the();
        GiaoDienChung.them(phai, GiaoDienChung.chu("Chi tiết lần khám", 15, true));
        phai.add(vungDoc(txtChiTietLichSu, 240));
        JButton xem=GiaoDienChung.nut("Xem sơ đồ lần khám",false);
        xem.addActionListener(e->{int i=tblLichSu.getSelectedRow();if(i<0)return;var lan=lichSuHienThi.get(i);JDialog d=new JDialog(SwingUtilities.getWindowAncestor(this),"Sơ đồ lần khám",Dialog.ModalityType.MODELESS);d.add(new SoDoRangPanel(phien,maPhieu,lan.getMaPhieuKham(),false,lan.getDanhSachDichVu()));d.setSize(1000,650);d.setLocationRelativeTo(this);d.setVisible(true);});
        GiaoDienChung.them(phai,xem);
        txtChiTietLichSu.setText("Chọn một lần khám để xem chi tiết.");
        return chia(trai, phai);
    }

    private JScrollPane vungDoc(JTextArea o, int cao) {
        o.setEditable(false);
        o.setLineWrap(true);
        o.setWrapStyleWord(true);
        o.setMargin(new Insets(4, 0, 4, 0));
        o.setBackground(Color.WHITE);
        JScrollPane cuon = new JScrollPane(o);
        cuon.setBorder(null);
        cuon.setPreferredSize(new Dimension(200, cao));
        cuon.setMaximumSize(new Dimension(Integer.MAX_VALUE, cao));
        cuon.setAlignmentX(Component.LEFT_ALIGNMENT);
        return cuon;
    }

    private JPanel chia(JPanel trai, JPanel phai) {
        JPanel benPhai = new JPanel(new BorderLayout());
        benPhai.setOpaque(false);
        benPhai.add(phai, BorderLayout.NORTH);
        benPhai.setPreferredSize(new Dimension(426, 0));
        benPhai.setMinimumSize(new Dimension(360, 0));
        trai.setMinimumSize(new Dimension(400, 0));
        JSplitPane chia = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, trai, benPhai);
        chia.setUI(new javax.swing.plaf.basic.BasicSplitPaneUI());
        chia.setDividerSize(16);
        chia.setBorder(null);
        chia.setResizeWeight(1);
        JPanel trang = new JPanel(new BorderLayout());
        trang.setOpaque(false);
        trang.add(chia, BorderLayout.CENTER);
        return trang;
    }

    private void ganSuKien() {
        cacTab.addChangeListener(e -> {
            Component cu=tabTruoc<cacTab.getTabCount()?cacTab.getComponentAt(tabTruoc):null;
            tabTruoc=cacTab.getSelectedIndex();
            if(cu instanceof SoDoRangPanel p && p.coThayDoi() || cu instanceof PhacDoPanel q && q.coThayDoi()){
                bao(lblThongBao,"Tab vừa rời còn nội dung chưa lưu; dữ liệu nhập vẫn được giữ. Lưu trước khi hoàn tất hoặc rời trang.",true);return;
            }
            if (!dangXuLy) {
                lblThongBao.setText(" ");
                lblTienSu.setText(" ");
                xoaThongBaoDichVu();
            }
        });
        btnThem.addActionListener(e -> {
            if (!choBoNhapDichVu())
                return;
            dangDien = true;
            tblDichVu.clearSelection();
            dangDien = false;
            dongChon = null;
            cheDoDichVu = "THEM";
            dienDanhMuc();
            cboDichVu.setSelectedIndex(0);
            txtSoLuong.setText("1");
            txtGhiChuDichVu.setText("");
            xoaThongBaoDichVu();
            capNhatQuyen();
        });
        btnSua.addActionListener(e -> {
            if (dongChon != null) {
                cheDoDichVu = "SUA";
                xoaThongBaoDichVu();
                capNhatQuyen();
            }
        });
        btnLuu.addActionListener(e -> luuDichVu());
        btnXoa.addActionListener(e -> xoaDichVu());
        tblDichVu.getSelectionModel().addListSelectionListener(e -> {
            if (dangDien || dangXuLy || e.getValueIsAdjusting())
                return;
            int hang = tblDichVu.getSelectedRow();
            if (hang < 0)
                return;
            if (!choBoNhapDichVu()) {
                dangDien = true;
                if (dongChon != null)
                    chonDongDichVu(dongChon.getMaCTPK());
                else
                    tblDichVu.clearSelection();
                dangDien = false;
                return;
            }
            dongChon = phieu.getDanhSachDichVu().get(hang);
            dienDongDichVu();
        });
        btnSuaTienSu.addActionListener(e -> {
            lblTienSu.setText(" ");
            lblThongBao.setText(" ");
            suaTienSu = true;
            capNhatQuyen();
        });
        btnMoiTienSu.addActionListener(e -> {
            if (coSuaTienSu() && !xacNhan("Bỏ nội dung tiền sử chưa lưu và tải lại hồ sơ?"))
                return;
            thucHien(() -> bus.layHoSo(maPhieu), moi -> {
                hoSo = moi;
                suaTienSu = false;
                dienHoSo();
            }, lblTienSu);
        });
        btnLuuTienSu.addActionListener(e -> {
            String tienSu = txtTienSu.getText(), diUng = txtDiUng.getText(), canhBao = txtCanhBao.getText();
            HoSoBenhAn banCu = hoSo;
            thucHien(() -> bus.luuTienSu(maPhieu, banCu, tienSu, diUng, canhBao), moi -> {
                hoSo = moi;
                suaTienSu = false;
                dienHoSo();
                bao(lblTienSu, "Đã lưu tiền sử bệnh án.", false);
            }, lblTienSu);
        });
        btnVe.addActionListener(e -> {
            if (coTheRoiTrang())
                veDanhSach.run();
        });
        btnHoanTat.addActionListener(e -> hoanTat());
        txtTuNgay.addActionListener(e -> locLichSu());
        txtDenNgay.addActionListener(e -> locLichSu());
        cboNhaSiLichSu.addActionListener(e -> {
            if (!dangDien)
                locLichSu();
        });
        tblLichSu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                hienChiTietLichSu();
        });
    }

    private void taiLanDau() {
        dangXuLy = true;
        capNhatQuyen();
        new SwingWorker<PhieuKham, Void>() {
            private HoSoBenhAn hoSoTai;
            private List<DichVuLichHen> dangKyTai;
            private List<DichVu> danhMucTai;
            private List<PhieuKham> lichSuTai;

            protected PhieuKham doInBackground() throws Exception {
                PhieuKham ketQua = bus.layPhieu(maPhieu);
                hoSoTai = bus.layHoSo(maPhieu);
                dangKyTai = bus.layDangKy(maPhieu);
                trongCa = bus.coTheSuaTienSu(maPhieu);
                danhMucTai = bus.layDichVuDangApDung();
                lichSuTai = bus.layLichSu(maPhieu, LocalDate.of(1900, 1, 1), ThoiGian.homNay());
                return ketQua;
            }

            protected void done() {
                try {
                    phieu = get();
                    dangKy.clear();
                    for (DichVuLichHen d:dangKyTai) dangKy.addElement(d);
                    dsDangKy.setToolTipText(dangKyTai.isEmpty()?"Không có dịch vụ đăng ký từ lịch hẹn":"Nguồn: lịch hẹn; thao tác xem không thêm chi tiết phiếu");
                    hoSo = hoSoTai;
                    dichVuDanhMuc = danhMucTai;
                    lichSu = lichSuTai;
                    dienPhieu();
                    soDo=new SoDoRangPanel(phien,maPhieu,maPhieu,trongCa,phieu.getDanhSachDichVu());
                    cacTab.addTab("Sơ đồ răng",soDo);
                    phacDo=new PhacDoPanel(phien,maPhieu,trongCa,dichVuDanhMuc);
                    cacTab.addTab("Phác đồ điều trị",phacDo);
                    cacTab.addTab("Đề xuất tái khám",new DeXuatTaiKhamPanel(phien,maPhieu,dichVuDanhMuc,phacDo::dotDangChon));
                } catch (Exception loi) {
                    bao(lblThongBao, "Không tải được phiếu. Kiểm tra quyền, kết nối hoặc mở lại danh sách.", true);
                    loi.printStackTrace();
                } finally {
                    dangXuLy = false;
                    capNhatQuyen();
                }
            }
        }.execute();
    }

    private void dienPhieu() {
        lblTieuDe.setText("Khám bệnh · STT " + String.format("%03d", phieu.getSoThuTu()));
        lblBenhNhan.setText(phieu.getBenhNhan().getMaBN() + " · " + phieu.getBenhNhan().getHoTen() + " · "
                + phieu.getPhong().getMaPhong());
        boolean daKham = (phieu.getTrangThaiKham() == TrangThaiKham.DA_KHAM);
        lblTrangThai.setText(
                daKham ? "Đã khám" : (phieu.getTrangThaiKham() == TrangThaiKham.DANG_KHAM) ? "Đang khám" : "Chờ khám");
        lblTrangThai.setForeground(daKham ? GiaoDienChung.XANH
                : (phieu.getTrangThaiKham() == TrangThaiKham.DANG_KHAM) ? GiaoDienChung.CHU_DAO : GiaoDienChung.VANG);
        txtLamSan.setText(chu(phieu.getTinhTrangLamSan()));
        txtChanDoan.setText(chu(phieu.getChanDoan()));
        txtGhiChu.setText(chu(phieu.getGhiChu()));
        dienDanhMuc();
        dienBangDichVu(phieu.getDanhSachDichVu(), null);
        dienHoSo();
        dangDien = true;
        cboNhaSiLichSu.removeAllItems();
        cboNhaSiLichSu.addItem("Tất cả nha sĩ");
        java.util.Set<String> cacNhaSi = new java.util.LinkedHashSet<>();
        for (PhieuKham p : lichSu)
            cacNhaSi.add(p.getNhaSi().getMaNV() + " · " + p.getNhaSi().getHoTen());
        for (String ten : cacNhaSi)
            cboNhaSiLichSu.addItem(ten);
        dangDien = false;
        locLichSu();
        capNhatQuyen();
        if (daKham)
            bao(lblDichVu, "Phiếu đã hoàn tất. Dịch vụ chỉ được xem.", false);
    }

    private void dienDanhMuc() {
        cboDichVu.removeAllItems();
        DichVu chon = new DichVu();
        chon.setTenDV("Chọn dịch vụ");
        cboDichVu.addItem(chon);
        for (DichVu dichVu : dichVuDanhMuc)
            cboDichVu.addItem(dichVu);
    }

    private void dienBangDichVu(List<ChiTietPhieuKham> danhSach, String maChon) {
        if(soDo!=null) soDo.capNhatDichVu(danhSach);
        dangDien = true;
        phieu.setDanhSachDichVu(danhSach);
        bangDichVu.setRowCount(0);
        dongChon = null;
        cheDoDichVu = "XEM";
        for (ChiTietPhieuKham dong : danhSach)
            bangDichVu.addRow(new Object[] { dong.getDichVu().getTenDV(), dong.getSoLuong(),
                    tien.format(dong.getDonGiaApDung()) + " đ", tien.format(dong.tinhThanhTien()) + " đ",
                    dong.getGhiChu(), dong.getMaKHDTBaoGom()!=null ? "Đã gồm trong gói" : dong.isDaThucHien() ? "Đã thực hiện · ngoài gói" : "Chưa xác nhận" });
        java.math.BigDecimal tong = java.math.BigDecimal.ZERO;
        for (ChiTietPhieuKham dong : danhSach)
            tong = tong.add(dong.tienNgoaiGoi());
        lblTongTien.setText("Tổng tiền dịch vụ: " + tien.format(tong) + " đ");
        if (maChon != null)
            chonDongDichVu(maChon);
        dangDien = false;
        if (dongChon != null)
            dienDongDichVu();
        else {
            cboDichVu.setSelectedIndex(0);
            txtSoLuong.setText("1");
            txtGhiChuDichVu.setText("");
        }
    }

    private void chonDongDichVu(String ma) {
        for (int i = 0; i < phieu.getDanhSachDichVu().size(); i++)
            if (phieu.getDanhSachDichVu().get(i).getMaCTPK().equals(ma)) {
                tblDichVu.setRowSelectionInterval(i, i);
                dongChon = phieu.getDanhSachDichVu().get(i);
                break;
            }
    }

    private void dienDongDichVu() {
        cheDoDichVu = "XEM";
        boolean co = false;
        for (int i = 1; i < cboDichVu.getItemCount(); i++)
            if (cboDichVu.getItemAt(i).getMaDV().equals(dongChon.getDichVu().getMaDV())) {
                cboDichVu.setSelectedIndex(i);
                co = true;
                break;
            }
        if (!co) {
            cboDichVu.addItem(dongChon.getDichVu());
            cboDichVu.setSelectedItem(dongChon.getDichVu());
        }
        txtSoLuong.setText(String.valueOf(dongChon.getSoLuong()));
        txtGhiChuDichVu.setText(chu(dongChon.getGhiChu()));
        xoaThongBaoDichVu();
        capNhatQuyen();
    }

    private void giaTri(JPanel p, String nhan, String giaTri) {
        JPanel hang = new JPanel(new BorderLayout(8, 0));
        hang.setOpaque(false);
        hang.add(GiaoDienChung.chu(nhan, 11, false), BorderLayout.WEST);
        hang.add(GiaoDienChung.chu("<html>" + chu(giaTri).replace("&", "&amp;").replace("<", "&lt;") + "</html>", 12,
                true), BorderLayout.CENTER);
        hang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        themGon(p, hang);
    }

    private void dienHoSo() {
        BenhNhan benhNhan = phieu.getBenhNhan();
        thongTinBenhNhan.removeAll();
        giaTri(thongTinBenhNhan, "Họ tên", benhNhan.getHoTen());
        giaTri(thongTinBenhNhan, "Mã bệnh nhân", benhNhan.getMaBN());
        giaTri(thongTinBenhNhan, "Ngày sinh", benhNhan.getNgaySinh().format(ngay));
        giaTri(thongTinBenhNhan, "Giới tính", benhNhan.isGioiTinh() ? "Nam" : "Nữ");
        giaTri(thongTinBenhNhan, "SĐT", benhNhan.getSoDienThoai());
        giaTri(thongTinBenhNhan, "Địa chỉ", chu(benhNhan.getDiaChi()));
        canhBaoYTe.setForeground(GiaoDienChung.DO);
        String canhBao="Dị ứng: "+tomTat(hoSo.getTienSuDiUng())+" · Tiền sử: "+tomTat(hoSo.getTienSuBenh())+" · Cảnh báo: "+tomTat(hoSo.getGhiChuCanhBao());
        canhBaoYTe.setText(canhBao);canhBaoYTe.setToolTipText("Dị ứng: "+chu(hoSo.getTienSuDiUng())+" | Tiền sử: "+chu(hoSo.getTienSuBenh())+" | Cảnh báo: "+chu(hoSo.getGhiChuCanhBao()));
        txtTienSu.setText(chu(hoSo.getTienSuBenh()));
        txtDiUng.setText(chu(hoSo.getTienSuDiUng()));
        txtCanhBao.setText(chu(hoSo.getGhiChuCanhBao()));
        thongTinHoSo.removeAll();
        giaTri(thongTinHoSo, "Mã hồ sơ", hoSo.getMaHSBA());
        giaTri(thongTinHoSo, "Ngày tạo", hoSo.getNgayTao().format(ngay));
        giaTri(thongTinHoSo, "Cập nhật gần nhất", hoSo.getNgayCapNhatGanNhat().format(ngay));
        giaTri(thongTinHoSo, "Số lần khám", String.valueOf(hoSo.getSoLanKham()));
        thongTinBenhNhan.revalidate();
        thongTinHoSo.revalidate();
        capNhatQuyen();
    }

    private void luuDichVu() {
        xoaThongBaoDichVu();
        DichVu chon = (DichVu) cboDichVu.getSelectedItem();
        if (chon == null || chon.getMaDV() == null) {
            bao(lblDichVu, "Vui lòng chọn dịch vụ.", true);
            return;
        }
        int soLuong;
        try {
            soLuong = Integer.parseInt(txtSoLuong.getText().trim());
            if (soLuong <= 0)
                throw new NumberFormatException();
        } catch (NumberFormatException loi) {
            bao(lblSoLuong, "Số lượng phải là số nguyên lớn hơn 0.", true);
            txtSoLuong.requestFocusInWindow();
            return;
        }
        String maCT = "SUA".equals(cheDoDichVu) && dongChon != null ? dongChon.getMaCTPK() : null;
        String maDV = chon.getMaDV(), ghiChu = txtGhiChuDichVu.getText();
        java.util.Set<Integer> rang=ganRang.isSelected()&&soDo!=null?soDo.layRang():null;
        if(ganRang.isSelected()&&(rang==null||rang.isEmpty())){bao(lblDichVu,"Chọn răng ở tab Sơ đồ răng trước.",true);return;}
        thucHien(() -> bus.luuDichVu(maPhieu, maCT, maDV, soLuong, ghiChu,rang), danhSach -> {
            String maDong = null;
            for (ChiTietPhieuKham dong : danhSach)
                if (dong.getDichVu().getMaDV().equals(maDV))
                    maDong = dong.getMaCTPK();
            dienBangDichVu(danhSach, maDong);
            bao(lblDichVu, "Đã lưu dịch vụ.", false);
        }, lblDichVu);
    }

    private void xoaDichVu() {
        if (dangXuLy || dongChon == null || !xacNhan("Xóa dịch vụ đang chọn khỏi phiếu khám?"))
            return;
        String ma = dongChon.getMaCTPK();
        thucHien(() -> bus.xoaDichVu(maPhieu, ma), danhSach -> {
            dienBangDichVu(danhSach, null);
            bao(lblDichVu, "Đã xóa dịch vụ.", false);
        }, lblDichVu);
    }

    private void hoanTat() {
        lblThongBao.setText(" ");
        if (coSuaDichVu() || coSuaTienSu() || (soDo!=null && soDo.coThayDoi()) || (phacDo!=null && phacDo.coThayDoi())) {
            bao(lblThongBao, "Lưu dịch vụ và tiền sử đang nhập trước khi hoàn tất.", true);
            return;
        }
        boolean khongTinhPhi = phieu.getDanhSachDichVu().isEmpty();
        String cauHoi = khongTinhPhi
                ? "Phiếu chưa có dịch vụ. Thu ngân chỉ lập hóa đơn nếu có khoản thu phác đồ hợp lệ được chọn. Hoàn tất khám?"
                : "Hoàn tất khám? Sau khi xác nhận, tình trạng lâm sàng, chẩn đoán và dịch vụ của phiếu chỉ được xem.";
        if (!xacNhan(cauHoi))
            return;
        String lamSan = txtLamSan.getText(), chanDoan = txtChanDoan.getText(), ghiChu = txtGhiChu.getText();
        thucHien(() -> bus.hoanTatKham(maPhieu, lamSan, chanDoan, ghiChu, khongTinhPhi), ketQua -> {
            phieu = ketQua;
            suaTienSu = false;
            // Chỉ rời phiếu sau khi BUS đã lưu thành công toàn bộ giao dịch.
            veDanhSach.run();
        }, lblThongBao);
    }

    private void locLichSu() {
        if (dangDien || phieu == null)
            return;
        lblThongBao.setText(" ");
        try {
            LocalDate tu = LocalDate.parse(txtTuNgay.getText(), ngay),
                    den = LocalDate.parse(txtDenNgay.getText(), ngay);
            if (tu.isAfter(den))
                throw new IllegalArgumentException("Từ ngày phải trước hoặc bằng đến ngày.");
            bangLichSu.setRowCount(0);
            lichSuHienThi.clear();
            txtChiTietLichSu.setText("Chọn một lần khám để xem chi tiết.");
            for (PhieuKham lan : lichSu)
                if (!lan.getNgayKham().isBefore(tu) && !lan.getNgayKham().isAfter(den)
                        && (cboNhaSiLichSu.getSelectedIndex() <= 0
                                || (lan.getNhaSi().getMaNV() + " · " + lan.getNhaSi().getHoTen())
                                        .equals(cboNhaSiLichSu.getSelectedItem()))) {
                    lichSuHienThi.add(lan);
                    bangLichSu.addRow(new Object[] { lan.getNgayKham().format(ngay), lan.getNhaSi().getHoTen(),
                            lan.getChanDoan(), tenDichVu(lan) });
                }
        } catch (DateTimeParseException loi) {
            bao(lblThongBao, "Ngày lọc lịch sử theo dd/MM/yyyy.", true);
        } catch (IllegalArgumentException loi) {
            bao(lblThongBao, loi.getMessage(), true);
        }
    }

    private String tenDichVu(PhieuKham lan) {
        StringBuilder ten = new StringBuilder();
        for (ChiTietPhieuKham dong : lan.getDanhSachDichVu()) {
            if (ten.length() > 0)
                ten.append("; ");
            ten.append(dong.getDichVu().getTenDV()).append(" × ").append(dong.getSoLuong());
        }
        return ten.toString();
    }

    private void hienChiTietLichSu() {
        int hang = tblLichSu.getSelectedRow();
        if (hang < 0 || hang >= lichSuHienThi.size())
            return;
        PhieuKham lan = lichSuHienThi.get(hang);
        StringBuilder noiDung = new StringBuilder(
                "Phiếu khám:  " + lan.getMaPhieuKham() + "\nNgày / Nha sĩ:  " + lan.getNgayKham().format(ngay) + " · "
                        + lan.getNhaSi().getHoTen() + "\nTrạng thái:  Đã khám\nPhòng:  " + lan.getPhong().getMaPhong()
                        + "\nTriệu chứng:  " + chu(lan.getTinhTrangLamSan()) + "\nChẩn đoán:  " + chu(lan.getChanDoan())
                        + "\nDịch vụ:  " + tenDichVu(lan) + "\nGhi chú:  " + chu(lan.getGhiChu()));
        for (ChiTietPhieuKham dong : lan.getDanhSachDichVu())
            if (!chu(dong.getGhiChu()).isBlank())
                noiDung.append("\n").append(dong.getDichVu().getTenDV()).append(": ").append(dong.getGhiChu());
        txtChiTietLichSu.setText(noiDung.toString());
        txtChiTietLichSu.setCaretPosition(0);
    }

    private void capNhatQuyen() {
        boolean choSua = phieu != null && (phieu.getTrangThaiKham() == TrangThaiKham.DANG_KHAM) && !dangXuLy;
        for (JTextArea o : new JTextArea[] { txtLamSan, txtChanDoan, txtGhiChu }) {
            o.setEditable(choSua);
            o.setBackground(choSua ? Color.WHITE : GiaoDienChung.NEN);
        }
        boolean nhap = choSua && !"XEM".equals(cheDoDichVu), coDong = dongChon != null;
        boolean coBan = coDong && KhamBenhBUS.MA_KHAM_RANG.equals(dongChon.getDichVu().getMaDV());
        cboDichVu.setEnabled(nhap && !coBan);
        txtSoLuong.setEditable(nhap && !coBan);
        txtGhiChuDichVu.setEditable(nhap);
        txtSoLuong.setBackground(nhap && !coBan ? Color.WHITE : GiaoDienChung.NEN);
        txtGhiChuDichVu.setBackground(nhap ? Color.WHITE : GiaoDienChung.NEN);
        btnThem.setEnabled(choSua && !nhap);
        btnSua.setEnabled(choSua && coDong && !nhap);
        btnXoa.setEnabled(choSua && coDong && !nhap);
        btnXoa.setToolTipText(choSua ? "Chọn dòng dịch vụ đã lưu để xóa khỏi phiếu đang khám."
                : "Dịch vụ chỉ được xóa khi phiếu đang khám và chưa lập hóa đơn.");
        btnLuu.setEnabled(nhap);
        boolean choTienSu = phieu != null && phieu.getTrangThaiKham() == TrangThaiKham.DANG_KHAM && trongCa
                && !dangXuLy;
        btnSuaTienSu.setEnabled(choTienSu && !suaTienSu);
        btnMoiTienSu.setEnabled(choTienSu && suaTienSu);
        btnLuuTienSu.setEnabled(choTienSu && suaTienSu);
        for (JTextArea o : new JTextArea[] { txtTienSu, txtDiUng, txtCanhBao }) {
            o.setEditable(choTienSu && suaTienSu);
            o.setBackground(choTienSu && suaTienSu ? Color.WHITE : GiaoDienChung.NEN);
        }
        tblDichVu.setEnabled(!dangXuLy);
        btnHoanTat.setEnabled(choSua);
        ganRang.setEnabled(choSua);
        btnXacNhanDV.setEnabled(choSua && dongChon!=null);
        btnVe.setEnabled(!dangXuLy);
    }

    private boolean coSuaDichVu() {
        if ("XEM".equals(cheDoDichVu))
            return false;
        DichVu chon = (DichVu) cboDichVu.getSelectedItem();
        String ma = chon == null ? null : chon.getMaDV();
        if (dongChon == null)
            return ma != null || !"1".equals(txtSoLuong.getText()) || !txtGhiChuDichVu.getText().isBlank();
        return !java.util.Objects.equals(ma, dongChon.getDichVu().getMaDV())
                || !txtSoLuong.getText().equals(String.valueOf(dongChon.getSoLuong()))
                || !txtGhiChuDichVu.getText().equals(chu(dongChon.getGhiChu()));
    }

    private boolean coSuaTienSu() {
        return hoSo != null && suaTienSu
                && (!txtTienSu.getText().equals(chu(hoSo.getTienSuBenh()))
                        || !txtDiUng.getText().equals(chu(hoSo.getTienSuDiUng()))
                        || !txtCanhBao.getText().equals(chu(hoSo.getGhiChuCanhBao())));
    }

    private boolean choBoNhapDichVu() {
        return !coSuaDichVu() || xacNhan("Bỏ thông tin dịch vụ chưa lưu?");
    }

    public boolean dangKham() {
        return phieu != null && phieu.getTrangThaiKham() == TrangThaiKham.DANG_KHAM;
    }

    public boolean coTheRoiTrang() {
        if (dangXuLy || soDo!=null && Boolean.TRUE.equals(soDo.getClientProperty("dangGhi")) || phacDo!=null && Boolean.TRUE.equals(phacDo.getClientProperty("dangGhi"))) {
            bao(lblThongBao, "Chờ thao tác hiện tại kết thúc trước khi rời trang.", true);
            return false;
        }
        boolean coLamSan = phieu != null && (!txtLamSan.getText().equals(chu(phieu.getTinhTrangLamSan()))
                || !txtChanDoan.getText().equals(chu(phieu.getChanDoan()))
                || !txtGhiChu.getText().equals(chu(phieu.getGhiChu())));
        return !(coLamSan || coSuaDichVu() || coSuaTienSu() || (soDo!=null && soDo.coThayDoi()) || (phacDo!=null && phacDo.coThayDoi())) || xacNhan(
                "Có nội dung chưa lưu. Rời trang và bỏ các thay đổi này? Dịch vụ đã lưu trong SQL vẫn được giữ.");
    }

    private boolean xacNhan(String chu) {
        return JOptionPane.showConfirmDialog(this, chu, "Xác nhận",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private String tomTat(String s) { if(s==null||s.isBlank())return "Chưa ghi nhận";return s.length()>55?s.substring(0,55)+" (xem hồ sơ)":s; }

    private String chu(String giaTri) {
        return giaTri == null ? "" : giaTri;
    }

    private void xoaThongBaoDichVu() {
        lblThongBao.setText(" ");
        lblSoLuong.setText(" ");
        lblDichVu.setText(" ");
        lblSoLuong.setVisible(false);
        lblDichVu.setVisible(false);
    }

    private void bao(JLabel nhan, String chu, boolean loi) {
        nhan.setVisible(true);
        nhan.setForeground(loi ? GiaoDienChung.DO : GiaoDienChung.XANH);
        nhan.setText("<html>" + chu.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") + "</html>");
    }

    private <T> void thucHien(Callable<T> congViec, Consumer<T> thanhCong, JLabel nhanLoi) {
        if (dangXuLy)
            return;
        lblThongBao.setText(" ");
        dangXuLy = true;
        capNhatQuyen();
        nhanLoi.setText(" ");
        new SwingWorker<T, Void>() {
            protected T doInBackground() throws Exception {
                return congViec.call();
            }

            protected void done() {
                try {
                    thanhCong.accept(get());
                } catch (Exception loi) {
                    Throwable goc = loi instanceof ExecutionException ? loi.getCause() : loi;
                    bao(nhanLoi,
                            goc instanceof IllegalArgumentException || goc instanceof SecurityException
                                    || (goc.getMessage() != null && goc.getMessage().startsWith("Cần chạy"))
                                            ? goc.getMessage()
                                            : "Không truy cập được dữ liệu. Kiểm tra kết nối và mở lại phiếu.",
                            true);
                    if (!(goc instanceof IllegalArgumentException))
                        goc.printStackTrace();
                } finally {
                    dangXuLy = false;
                    capNhatQuyen();
                }
            }
        }.execute();
    }
}
