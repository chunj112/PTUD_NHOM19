package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.GiaoDienChung.kichThuoc;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import iuh.se.nhom19.bus.HoSoBenhNhanBUS;
import iuh.se.nhom19.bus.HoSoBenhNhanBUS.BenhAnQuanLy;
import iuh.se.nhom19.entity.BenhNhan;
import iuh.se.nhom19.entity.HoSoBenhAn;
import iuh.se.nhom19.entity.PhieuKham;
import iuh.se.nhom19.entity.ThongTinBenhNhan;
import iuh.se.nhom19.utils.PhienDangNhap;

final class QuanLyBenhNhanGUI extends ManHinhGUI {
    private static final String CHON_BO_LOC = "Chọn tình trạng bệnh án", TAT_CA = "Tất cả",
            CO_BENH_AN = "Có bệnh án", CHUA_CO_BENH_AN = "Chưa có bệnh án";
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter THOI_DIEM = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    private final HoSoBenhNhanBUS bus;
    private final TableRowSorter<DefaultTableModel> sapXep = new TableRowSorter<>(model);
    private final JTextField tim = new JTextField(), ma = new JTextField(), ten = new JTextField(),
            sdt = new JTextField(), diaChi = new JTextField();
    private final BoChonNgay sinh = new BoChonNgay((LocalDate) null);
    private final JComboBox<String> gioiTinh = new JComboBox<>(new String[] { "Nam", "Nữ" });
    private final JComboBox<String> locBenhAn = new JComboBox<>(new String[] {
            CHON_BO_LOC, TAT_CA, CO_BENH_AN, CHUA_CO_BENH_AN });
    private final JButton hienTatCa = PhongCachLichHen.nut("Hiển thị tất cả", false),
            taiLai = PhongCachLichHen.nut("Tải lại", false), xemPhieu = PhongCachLichHen.nut("Xem phiếu khám", false);
    private final JLabel soLuong = GiaoDienChung.chu(" ", 12, false);
    private final JTabbedPane tabs = new JTabbedPane();
    private final JPanel benhAn = GiaoDienChung.doc(), noiDungBenhAn = GiaoDienChung.doc();
    private final JLabel trangThaiBenhAn = GiaoDienChung.chu("Chọn bệnh nhân để xem bệnh án.", 12, false),
            maBenhAn = GiaoDienChung.chu("", 14, true), ngayTao = GiaoDienChung.chu("", 12, false),
            capNhat = GiaoDienChung.chu("", 12, false), soLuot = GiaoDienChung.chu("", 13, true);
    private final JTextArea tienSu = vanBanDoc(), diUng = vanBanDoc(), canhBao = vanBanDoc();
    private final DefaultListModel<PhieuKham> lichSu = new DefaultListModel<>();
    private final JList<PhieuKham> dsPhieu = new JList<>(lichSu);
    private List<ThongTinBenhNhan> ds = new ArrayList<>();
    private ThongTinBenhNhan chon;
    private SwingWorker<BenhAnQuanLy, Void> dangTaiBenhAn;
    private boolean daTaiBenhAn;

    QuanLyBenhNhanGUI(PhienDangNhap phien) {
        this(new HoSoBenhNhanBUS(phien));
    }

    QuanLyBenhNhanGUI(HoSoBenhNhanBUS bus) {
        super("Bệnh nhân & hồ sơ bệnh án", "Mã BN", "Họ tên", "SĐT", "Ngày sinh", "Giới tính", "Mã bệnh án");
        this.bus = bus;
        taoDanhSach();
        taoChiTiet();
        khoa(false);
        loc();
        tai();
    }

    private void taoDanhSach() {
        themLoc(GiaoDienChung.oNhap("Tìm mã / tên / SĐT", tim));
        themLoc(GiaoDienChung.oNhap("Hồ sơ bệnh án", locBenhAn));
        themLoc(hienTatCa);
        themLoc(taiLai);
        PhongCachLichHen.bang(bang, false);
        bang.setRowHeight(kichThuoc(38));
        bang.setRowSorter(sapXep);
        int[] doRong = { 108, 162, 100, 90, 82, 110 };
        for (int i = 0; i < doRong.length; i++)
            bang.getColumnModel().getColumn(i).setPreferredWidth(doRong[i]);
        if (GiaoDienChung.doDayVien() > 1) {
            GiaoDienChung.chuaDuChuCot(bang, 0, "BN88888888");
            GiaoDienChung.chuaDuChuCot(bang, 2, "0888888888");
            GiaoDienChung.chuaDuChuCot(bang, 3, "28/08/2000");
            GiaoDienChung.chuaDuChuCot(bang, 4, "Nam");
            GiaoDienChung.chuaDuChuCot(bang, 5, "HS88888888");
        }
        khungBang.removeAll();
        khungBang.add(PhongCachLichHen.cuonBang(bang), BorderLayout.CENTER);
        soLuong.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        soLuong.setForeground(GiaoDienChung.PHU);
        khungBang.add(soLuong, BorderLayout.SOUTH);
        GiaoDienChung.theoDoiNhap(tim, this::loc);
        locBenhAn.addActionListener(e -> loc());
        hienTatCa.addActionListener(e -> {
            locBenhAn.setSelectedItem(TAT_CA);
            tim.setText("");
        });
        taiLai.addActionListener(e -> tai());
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien && !dangXuLy && !dangSua)
                chonDongHienTai();
        });
    }

    private void taoChiTiet() {
        JPanel thongTin = GiaoDienChung.doc();
        GiaoDienChung.them(thongTin, GiaoDienChung.oNhap("Mã bệnh nhân", ma));
        GiaoDienChung.them(thongTin, GiaoDienChung.oNhap("Họ tên *", ten));
        GiaoDienChung.them(thongTin, GiaoDienChung.hang(GiaoDienChung.oNhap("Ngày sinh *", sinh),
                GiaoDienChung.oNhap("Giới tính *", gioiTinh)));
        GiaoDienChung.them(thongTin, GiaoDienChung.oNhap("SĐT *", sdt));
        GiaoDienChung.them(thongTin, GiaoDienChung.oNhap("Địa chỉ", diaChi));
        moi.setText("Hủy sửa");
        GiaoDienChung.them(thongTin, GiaoDienChung.hang(sua, moi, luu));
        sua.addActionListener(e -> {
            khoa(true);
            ghiNhan();
            ten.requestFocusInWindow();
        });
        moi.addActionListener(e -> { if (boNhap()) dienThongTin(); });
        luu.addActionListener(e -> luuThongTin());

        GiaoDienChung.them(benhAn, trangThaiBenhAn);
        GiaoDienChung.them(benhAn, noiDungBenhAn);
        GiaoDienChung.them(noiDungBenhAn, maBenhAn);
        GiaoDienChung.them(noiDungBenhAn, ngayTao);
        GiaoDienChung.them(noiDungBenhAn, capNhat);
        GiaoDienChung.them(noiDungBenhAn, mucDoc("Tiền sử bệnh", tienSu));
        GiaoDienChung.them(noiDungBenhAn, mucDoc("Tiền sử dị ứng", diUng));
        GiaoDienChung.them(noiDungBenhAn, mucDoc("Ghi chú cảnh báo", canhBao));
        GiaoDienChung.them(noiDungBenhAn, soLuot);
        DefaultListCellRenderer dongPhieu = new DefaultListCellRenderer();
        dsPhieu.setCellRenderer((list, p, dong, s, f) -> dongPhieu.getListCellRendererComponent(list,
                p.getNgayKham().format(NGAY) + " · " + p.getNhaSi().getHoTen() + " · " + p.getMaPhieuKham(), dong, s, f));
        dsPhieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dsPhieu.setFixedCellHeight(kichThuoc(30));
        JScrollPane cuon = new JScrollPane(dsPhieu);
        if (GiaoDienChung.doDayVien() > 1) cuon.setBorder(GiaoDienChung.vien(GiaoDienChung.VIEN));
        cuon.setPreferredSize(new Dimension(0, kichThuoc(105)));
        cuon.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(220)));
        GiaoDienChung.them(noiDungBenhAn, cuon);
        GiaoDienChung.them(noiDungBenhAn, xemPhieu);
        noiDungBenhAn.setVisible(false);
        xemPhieu.setEnabled(false);
        dsPhieu.addListSelectionListener(e -> xemPhieu.setEnabled(dsPhieu.getSelectedIndex() >= 0));
        xemPhieu.addActionListener(e -> moPhieu());

        GiaoDienChung.dinhDangTab(tabs);
        tabs.addTab("Thông tin bệnh nhân", thongTin);
        tabs.addTab("Hồ sơ bệnh án", benhAn);
        tabs.addChangeListener(e -> taiBenhAn());
        GiaoDienChung.them(form, tabs);
        GiaoDienChung.them(form, thongBao);
    }

    private void loc() {
        String tu = tim.getText().strip().toLowerCase(Locale.ROOT);
        String trangThai = chu(locBenhAn.getSelectedItem());
        dangDien = true;
        sapXep.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                ThongTinBenhNhan dong = ds.get(e.getIdentifier());
                BenhNhan b = dong.benhNhan();
                boolean khopBenhAn = switch (trangThai) {
                    case TAT_CA -> true;
                    case CO_BENH_AN -> dong.coBenhAn();
                    case CHUA_CO_BENH_AN -> !dong.coBenhAn();
                    default -> !tu.isEmpty();
                };
                return khopBenhAn && (b.getMaBN().toLowerCase(Locale.ROOT).contains(tu)
                        || b.getHoTen().toLowerCase(Locale.ROOT).contains(tu) || b.getSoDienThoai().contains(tu)
                        || chu(dong.maHSBA()).toLowerCase(Locale.ROOT).contains(tu));
            }
        });
        dangDien = false;
        hienSoLuong();
        chonDongHienTai();
    }

    private void tai() {
        String maChon = chon == null ? null : chon.benhNhan().getMaBN();
        chay(bus::layDanhSachQuanLy, rows -> hienDanhSach(new ArrayList<>(rows), maChon));
    }

    private void hienDanhSach(List<ThongTinBenhNhan> duLieu, String maChon) {
        dangDien = true;
        ds = duLieu;
        model.setRowCount(0);
        int dongChon = -1;
        for (int i = 0; i < ds.size(); i++) {
            ThongTinBenhNhan dong = ds.get(i);
            BenhNhan b = dong.benhNhan();
            model.addRow(new Object[] { b.getMaBN(), b.getHoTen(), b.getSoDienThoai(), b.getNgaySinh(),
                    b.isGioiTinh() ? "Nam" : "Nữ", dong.coBenhAn() ? dong.maHSBA() : "Chưa có" });
            if (b.getMaBN().equals(maChon)) dongChon = i;
        }
        int dongXem = dongChon < 0 ? -1 : bang.convertRowIndexToView(dongChon);
        if (dongXem < 0) bang.clearSelection();
        else bang.setRowSelectionInterval(dongXem, dongXem);
        dangDien = false;
        hienSoLuong();
        dienBenhNhan(dongDangChon());
    }

    private void hienSoLuong() {
        if (CHON_BO_LOC.equals(locBenhAn.getSelectedItem()) && tim.getText().isBlank())
            soLuong.setText("Nhập từ khóa hoặc chọn Hiển thị tất cả.");
        else
            soLuong.setText(bang.getRowCount() == 0 ? "Không có bệnh nhân phù hợp." : bang.getRowCount() + " bệnh nhân");
    }

    private void chonDongHienTai() {
        ThongTinBenhNhan moi = dongDangChon();
        if (chon != moi) dienBenhNhan(moi);
    }

    private ThongTinBenhNhan dongDangChon() {
        int dong = bang.getSelectedRow();
        return dong < 0 ? null : ds.get(bang.convertRowIndexToModel(dong));
    }

    private void dienBenhNhan(ThongTinBenhNhan benhNhan) {
        chon = benhNhan;
        xoaBenhAn();
        dienThongTin();
        taiBenhAn();
    }

    private void dienThongTin() {
        BenhNhan b = chon == null ? null : chon.benhNhan();
        ma.setText(b == null ? "" : b.getMaBN());
        ten.setText(b == null ? "" : b.getHoTen());
        sdt.setText(b == null ? "" : b.getSoDienThoai());
        diaChi.setText(b == null ? "" : chu(b.getDiaChi()));
        sinh.setNgay(b == null ? null : b.getNgaySinh());
        gioiTinh.setSelectedIndex(b == null ? -1 : b.isGioiTinh() ? 0 : 1);
        khoa(false);
        ghiNhan();
    }

    private void luuThongTin() {
        if (chon == null) return;
        int dong = ds.indexOf(chon);
        var moi = new BenhNhan(chon.benhNhan().getMaBN(), ten.getText().strip(), gioiTinh.getSelectedIndex() == 0,
                sinh.getNgay(), sdt.getText().strip(), diaChi.getText().strip());
        String maHSBA = chon.maHSBA();
        chay(() -> {
            bus.luuQuanLy(moi);
            return new ThongTinBenhNhan(moi, maHSBA);
        }, daLuu -> {
            ds.set(dong, daLuu);
            hienDanhSach(ds, moi.getMaBN());
            bao("Đã lưu thông tin bệnh nhân.", false);
        });
    }

    private void xoaBenhAn() {
        var cu = dangTaiBenhAn;
        dangTaiBenhAn = null;
        if (cu != null) cu.cancel(true);
        daTaiBenhAn = false;
        lichSu.clear();
        noiDungBenhAn.setVisible(false);
        maBenhAn.setText("");
        ngayTao.setText("");
        capNhat.setText("");
        tienSu.setText("");
        diUng.setText("");
        canhBao.setText("");
        trangThaiBenhAn.setVisible(true);
        trangThaiBenhAn.setText(chon == null ? "Chọn bệnh nhân để xem bệnh án." : "Mở hồ sơ bệnh án của bệnh nhân.");
    }

    private void taiBenhAn() {
        if (tabs.getSelectedComponent() != benhAn || chon == null || daTaiBenhAn || dangTaiBenhAn != null) return;
        String maBN = chon.benhNhan().getMaBN();
        trangThaiBenhAn.setText("Đang tải hồ sơ bệnh án…");
        dangTaiBenhAn = new SwingWorker<>() {
            @Override protected BenhAnQuanLy doInBackground() throws Exception {
                return bus.layBenhAnQuanLy(maBN);
            }

            @Override protected void done() {
                if (dangTaiBenhAn != this) return;
                dangTaiBenhAn = null;
                try {
                    hienBenhAn(get());
                    daTaiBenhAn = true;
                } catch (ExecutionException loi) {
                    trangThaiBenhAn.setText("Chưa tải được bệnh án. Bấm Tải lại để thử lại.");
                } catch (InterruptedException loi) {
                    Thread.currentThread().interrupt();
                    trangThaiBenhAn.setText("Đã dừng tải bệnh án. Bấm Tải lại để thử lại.");
                }
            }
        };
        dangTaiBenhAn.execute();
    }

    private void hienBenhAn(BenhAnQuanLy duLieu) {
        HoSoBenhAn h = duLieu.benhAn();
        if (h == null) {
            trangThaiBenhAn.setText("Bệnh nhân này chưa có hồ sơ bệnh án.");
            return;
        }
        trangThaiBenhAn.setVisible(false);
        noiDungBenhAn.setVisible(true);
        maBenhAn.setText("Bệnh án " + h.getMaHSBA());
        ngayTao.setText("Ngày tạo " + h.getNgayTao().format(NGAY));
        capNhat.setText("Cập nhật " + h.getNgayCapNhatGanNhat().format(THOI_DIEM));
        dienVanBan(tienSu, h.getTienSuBenh());
        dienVanBan(diUng, h.getTienSuDiUng());
        dienVanBan(canhBao, h.getGhiChuCanhBao());
        soLuot.setText(duLieu.lichSu().isEmpty() ? "Chưa có lượt khám hoàn tất"
                : "Lượt khám đã hoàn tất · " + duLieu.lichSu().size());
        lichSu.addAll(duLieu.lichSu());
    }

    private void moPhieu() {
        PhieuKham p = dsPhieu.getSelectedValue();
        if (p == null || chon == null) return;
        String maBN = chon.benhNhan().getMaBN();
        chay(() -> bus.layPhieuKhamQuanLy(maBN, p.getMaPhieuKham()), pk -> {
            JScrollPane cuon = new JScrollPane(noiDungPhieu(pk));
            cuon.setPreferredSize(new Dimension(600, 460));
            JOptionPane.showMessageDialog(this, cuon, "Phiếu khám " + pk.getMaPhieuKham(), JOptionPane.PLAIN_MESSAGE);
        });
    }

    static JPanel noiDungPhieu(PhieuKham p) {
        JPanel noiDung = GiaoDienChung.the();
        GiaoDienChung.them(noiDung, GiaoDienChung.chu(p.getBenhNhan().getHoTen() + " · " + p.getBenhNhan().getMaBN(), 15, true));
        GiaoDienChung.them(noiDung, GiaoDienChung.chu(p.getNgayKham().format(NGAY) + " · " + p.getNhaSi().getHoTen(), 13, false));
        themMucPhieu(noiDung, "Lý do khám", p.getLyDo());
        themMucPhieu(noiDung, "Tình trạng lâm sàng", p.getTinhTrangLamSan());
        themMucPhieu(noiDung, "Chẩn đoán", p.getChanDoan());
        themMucPhieu(noiDung, "Ghi chú", p.getGhiChu());
        String dichVu = String.join("\n", p.getDanhSachDichVu().stream()
                .map(d -> d.getDichVu().getTenDV() + " · " + d.getSoLuong() + " " + d.getDichVu().getDonViTinh()).toList());
        themMucPhieu(noiDung, "Dịch vụ ghi trên phiếu", dichVu);
        return noiDung;
    }

    private static void themMucPhieu(JPanel noiDung, String tieuDe, String noiDungMuc) {
        JTextArea o = vanBanDoc();
        dienVanBan(o, noiDungMuc);
        GiaoDienChung.them(noiDung, mucDoc(tieuDe, o));
    }

    private static JPanel mucDoc(String tieuDe, JTextArea o) {
        JScrollPane cuon = new JScrollPane(o, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JPanel muc = GiaoDienChung.oNhap(tieuDe, cuon);
        if (GiaoDienChung.doDayVien() > 1) cuon.setBorder(GiaoDienChung.vien(GiaoDienChung.VIEN));
        cuon.setPreferredSize(new Dimension(160, kichThuoc(55)));
        muc.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(74)));
        return muc;
    }

    private static JTextArea vanBanDoc() {
        JTextArea o = new JTextArea(2, 20);
        o.setEditable(false);
        o.setLineWrap(true);
        o.setWrapStyleWord(true);
        o.setMargin(new java.awt.Insets(4, 6, 4, 6));
        return o;
    }

    private static void dienVanBan(JTextArea o, String noiDung) {
        o.setText(noiDung == null || noiDung.isBlank() ? "Chưa ghi nhận" : noiDung);
        o.setCaretPosition(0);
    }

    @Override protected void khoa(boolean suaForm) {
        super.khoa(suaForm);
        ma.setEditable(false);
        tienSu.setEditable(false);
        diUng.setEditable(false);
        canhBao.setEditable(false);
        for (Component c : new Component[] { bang, tim, locBenhAn, hienTatCa, taiLai }) c.setEnabled(!suaForm);
    }

    @Override protected String anhThanhPhan(Component c) {
        return c == benhAn ? "" : super.anhThanhPhan(c);
    }

    @Override public void removeNotify() {
        xoaBenhAn();
        super.removeNotify();
    }
}
