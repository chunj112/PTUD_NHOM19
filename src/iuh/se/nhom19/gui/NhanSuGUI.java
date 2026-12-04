package iuh.se.nhom19.gui;

import java.awt.BorderLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import iuh.se.nhom19.bus.NhanSuBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.ThongTinNhanSu;
import iuh.se.nhom19.utils.*;

public class NhanSuGUI extends ManHinhGUI {
    private static final String DANG_HOAT_DONG = "Đang hoạt động";
    private static final String DA_NGHI_VIEC = "Đã nghỉ việc";
    private static final String DA_KHOA = "Đã khóa";
    private static final String DANG_MO = "Đang mở";
    private static final String CHUA_KHOA = "Chưa khóa";
    private static final String TAT_CA = "Tất cả";
    private static final String CO_CA_HOM_NAY = "Có ca hôm nay";
    private static final String TAT_CA_NHAN_VIEN = "Tất cả nhân viên";
    private final NhanSuBUS bus;
    private final TableRowSorter<DefaultTableModel> boSapXep = new TableRowSorter<>(model);
    private List<ThongTinNhanSu> ds = List.of();
    private ThongTinNhanSu chon;
    private final JTextField ma = new JTextField(), ten = new JTextField(), sdt = new ONhapSoDienThoai(),
            email = new JTextField(), diaChi = new JTextField(), user = new JTextField(), tim = new JTextField();
    private final JPasswordField matKhau = new JPasswordField();
    private final BoChonNgay sinh = new BoChonNgay(LocalDate.of(1995, 1, 1));
    private final JComboBox<ChucVu> chucVu = new JComboBox<>(ChucVu.values());
    private final JComboBox<String> gioiTinh = new JComboBox<>(new String[] { "Nam", "Nữ", "Khác" }),
            trangThai = new JComboBox<>(new String[] { DANG_HOAT_DONG, DA_NGHI_VIEC }),
            locChucVu = new JComboBox<>(new String[] { TAT_CA, "Quản lý", "Lễ tân", "Nha sĩ", "Y tá" }),
            locTrangThai = new JComboBox<>(new String[] { DANG_HOAT_DONG, DA_NGHI_VIEC, TAT_CA }),
            locCa = new JComboBox<>(new String[] { CO_CA_HOM_NAY, TAT_CA_NHAN_VIEN });
    private final JLabel trong = GiaoDienChung.chu("Không có nhân viên phù hợp với bộ lọc.", 12, false);
    private boolean daTaiDanhSach;
    private boolean dangTimKiem;

    public NhanSuGUI(PhienDangNhap phien) {
        this(new NhanSuBUS(phien));
    }

    NhanSuGUI(NhanSuBUS bus) {
        super("Nhân sự & tài khoản", "Mã NV", "Họ tên", "Chức vụ", "SĐT", "Trạng thái", "Tài khoản");
        this.bus = bus;
        themLoc(GiaoDienChung.oNhap("Tìm mã / tên / SĐT", tim));
        themLoc(GiaoDienChung.oNhap("Chức vụ", locChucVu));
        themLoc(GiaoDienChung.oNhap("Trạng thái nhân viên", locTrangThai));
        themLoc(GiaoDienChung.oNhap("Lịch làm việc", locCa));
        doi("Mã nhân viên", ma, "Chức vụ *", chucVu);
        dong("Họ tên *", ten);
        doi("Ngày sinh *", sinh, "Giới tính *", gioiTinh);
        doi("SĐT *", sdt, "Email", email);
        dong("Trạng thái *", trangThai);
        dong("Địa chỉ", diaChi);
        doi("Tên đăng nhập", user, "Mật khẩu mới", matKhau);
        String ghiChuTaiKhoan = "Tên đăng nhập theo mã NV. Khi sửa, để trống mật khẩu để giữ nguyên.";
        GiaoDienChung.them(form, GiaoDienChung.chu(GiaoDienChung.doDayVien() > 1
                ? "<html><div style='width:280px'>" + ghiChuTaiKhoan + "</div></html>"
                : "<html>" + ghiChuTaiKhoan + "</html>", 11, false));
        nutForm();
        them.setText("Thêm nhân viên");

        bang.setRowSorter(boSapXep);
        int[] doRongCot = { 65, 195, 136, 103, 134, 90 };
        for (int i = 0; i < doRongCot.length; i++)
            bang.getColumnModel().getColumn(i).setPreferredWidth(doRongCot[i]);
        if (GiaoDienChung.doDayVien() > 1) {
            GiaoDienChung.chuaDuChuCot(bang, 0, "NV8888");
            GiaoDienChung.chuaDuChuCot(bang, 3, "0888888888");
            GiaoDienChung.chuaDuChuCot(bang, 4, DANG_HOAT_DONG);
            GiaoDienChung.chuaDuChuCot(bang, 5, CHUA_KHOA);
        }
        dinhDangTrangThai();
        khungBang.removeAll();
        khungBang.add(PhongCachLichHen.cuonBang(bang), BorderLayout.CENTER);
        trong.setHorizontalAlignment(SwingConstants.CENTER);
        trong.setForeground(GiaoDienChung.PHU);
        trong.setVisible(false);
        khungBang.add(trong, BorderLayout.SOUTH);
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien && !dangXuLy) {
                if (!boNhap()) {
                    dangDien = true;
                    chonDong(chon == null ? null : chon.nhanVien().getMaNV());
                    dangDien = false;
                    return;
                }
                chon = dongDangChon();
                dien();
            }
        });
        them.addActionListener(e -> {
            if (!boNhap())
                return;
            dangDien = true;
            bang.clearSelection();
            dangDien = false;
            chon = null;
            dien();
            khoa(true);
            ma.setText("Tự cấp khi lưu");
            user.setText("Theo mã NV");
            ma.setEditable(false);
            user.setEditable(false);
            ghiNhan();
        });
        sua.addActionListener(e -> {
            if (chon == null)
                return;
            khoa(true);
            ma.setEditable(false);
            user.setEditable(false);
            ghiNhan();
        });
        moi.addActionListener(e -> {
            if (boNhap())
                dien();
        });
        luu.addActionListener(e -> luu());
        tim.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e))
                    capNhatPhamViTimKiem(true);
            }
        });
        tim.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) {
                if (dangTimKiem && tim.getText().isBlank())
                    capNhatPhamViTimKiem(false);
            }
        });
        tim.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                capNhatPhamViTimKiem(!tim.getText().isBlank());
            }

            public void removeUpdate(DocumentEvent e) {
                capNhatPhamViTimKiem(!tim.getText().isBlank());
            }

            public void changedUpdate(DocumentEvent e) {
                capNhatPhamViTimKiem(!tim.getText().isBlank());
            }
        });
        locChucVu.addActionListener(e -> loc());
        locTrangThai.addActionListener(e -> {
            if (DA_NGHI_VIEC.equals(locTrangThai.getSelectedItem()) && locCa.getSelectedIndex() == 0)
                locCa.setSelectedIndex(1);
            else
                loc();
        });
        locCa.addActionListener(e -> loc());
        khoa(false);
        tai(null, null);
    }

    private void dinhDangTrangThai() {
        TableCellRenderer macDinh = bang.getDefaultRenderer(Object.class);
        for (int cot : new int[] { 4, 5 }) {
            bang.getColumnModel().getColumn(cot).setCellRenderer((b, v, s, f, r, c) -> {
                JLabel nhan = (JLabel) macDinh.getTableCellRendererComponent(b, v, s, f, r, c);
                if (DANG_HOAT_DONG.equals(v) || DANG_MO.equals(v))
                    nhan.setForeground(GiaoDienChung.XANH);
                else if (DA_KHOA.equals(v) || CHUA_KHOA.equals(v))
                    nhan.setForeground(GiaoDienChung.DO);
                else
                    nhan.setForeground(GiaoDienChung.PHU);
                return nhan;
            });
        }
    }

    private void apDungBoLoc() {
        String tuKhoa = tim.getText().trim().toLowerCase(Locale.ROOT);
        int chiSoChucVu = locChucVu.getSelectedIndex();
        Object trangThaiLoc = locTrangThai.getSelectedItem();
        boolean chiCoCaHomNay = locCa.getSelectedIndex() == 0;
        boSapXep.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                ThongTinNhanSu dong = ds.get(e.getIdentifier());
                NhanVien n = dong.nhanVien();
                return (!chiCoCaHomNay || dong.coCaHomNay())
                        && (chiSoChucVu == 0 || n.getChucVu() == ChucVu.values()[chiSoChucVu - 1])
                        && (!DANG_HOAT_DONG.equals(trangThaiLoc) || n.isTrangThaiLamViec())
                        && (!DA_NGHI_VIEC.equals(trangThaiLoc) || !n.isTrangThaiLamViec())
                        && (n.getMaNV() + " " + n.getHoTen() + " " + n.getSoDienThoai()).toLowerCase(Locale.ROOT)
                                .contains(tuKhoa);
            }
        });
        trong.setVisible(daTaiDanhSach && bang.getRowCount() == 0);
    }

    private void loc() {
        if (dangDien || dangSua || dangXuLy)
            return;
        dangDien = true;
        apDungBoLoc();
        chon = dongDangChon();
        dangDien = false;
        dien();
    }

    private void capNhatPhamViTimKiem(boolean moRong) {
        if (dangDien || dangSua || dangXuLy)
            return;
        dangTimKiem = moRong;
        dangDien = true;
        locChucVu.setSelectedItem(TAT_CA);
        locTrangThai.setSelectedItem(moRong ? TAT_CA : DANG_HOAT_DONG);
        locCa.setSelectedItem(moRong ? TAT_CA_NHAN_VIEN : CO_CA_HOM_NAY);
        dangDien = false;
        loc();
    }

    private ThongTinNhanSu dongDangChon() {
        int r = bang.getSelectedRow();
        return r < 0 ? null : ds.get(bang.convertRowIndexToModel(r));
    }

    private void chonDong(String maNV) {
        bang.clearSelection();
        if (maNV == null)
            return;
        for (int i = 0; i < ds.size(); i++) {
            if (maNV.equals(ds.get(i).nhanVien().getMaNV())) {
                int r = bang.convertRowIndexToView(i);
                if (r >= 0)
                    bang.setRowSelectionInterval(r, r);
                return;
            }
        }
    }

    private void tai(String maCanChon, String ketQua) {
        chay(bus::layThongTinNhanSu, m -> {
            dangDien = true;
            bang.clearSelection();
            bang.setRowSorter(null);
            boSapXep.setRowFilter(null);
            model.setRowCount(0);
            ds = m;
            for (ThongTinNhanSu dong : ds) {
                NhanVien n = dong.nhanVien();
                model.addRow(new Object[] { n.getMaNV(), n.getHoTen(), n.getChucVu(), n.getSoDienThoai(),
                        n.isTrangThaiLamViec() ? DANG_HOAT_DONG : DA_NGHI_VIEC, tenTrangThaiTaiKhoan(dong) });
            }
            boSapXep.allRowsChanged();
            bang.setRowSorter(boSapXep);
            daTaiDanhSach = true;
            apDungBoLoc();
            chonDong(maCanChon);
            chon = dongDangChon();
            dangDien = false;
            dien();
            if (ketQua != null)
                bao(ketQua, false);
        });
    }

    private static String tenTrangThaiTaiKhoan(ThongTinNhanSu dong) {
        if (dong.taiKhoanHoatDong() == null)
            return "Chưa cấp";
        if (!dong.taiKhoanHoatDong())
            return DA_KHOA;
        return dong.nhanVien().isTrangThaiLamViec() ? DANG_MO : CHUA_KHOA;
    }

    private void dien() {
        NhanVien nv = chon == null ? null : chon.nhanVien();
        ma.setText(nv == null ? "" : nv.getMaNV());
        user.setText(ma.getText());
        ten.setText(nv == null ? "" : nv.getHoTen());
        sdt.setText(nv == null ? "" : nv.getSoDienThoai());
        email.setText(nv == null ? "" : chu(nv.getEmail()));
        diaChi.setText(nv == null ? "" : chu(nv.getDiaChi()));
        sinh.setNgay(nv == null ? null : nv.getNgaySinh());
        gioiTinh.setSelectedItem(nv == null ? "Nam" : nv.getGioiTinh());
        chucVu.setSelectedItem(nv == null ? ChucVu.LE_TAN : nv.getChucVu());
        trangThai.setSelectedItem(nv != null && !nv.isTrangThaiLamViec() ? DA_NGHI_VIEC : DANG_HOAT_DONG);
        matKhau.setText("");
        khoa(false);
        ghiNhan();
    }

    @Override
    protected void khoa(boolean suaForm) {
        super.khoa(suaForm);
        tim.setEnabled(!suaForm);
        locChucVu.setEnabled(!suaForm);
        locTrangThai.setEnabled(!suaForm);
        locCa.setEnabled(!suaForm);
    }

    private void luu() {
        NhanVien n = new NhanVien();
        n.setMaNV(chon == null ? null : chon.nhanVien().getMaNV());
        n.setHoTen(ten.getText().trim());
        n.setNgaySinh(sinh.getNgay());
        n.setGioiTinh(chu(gioiTinh.getSelectedItem()));
        n.setSoDienThoai(sdt.getText().trim());
        n.setEmail(email.getText().trim());
        n.setDiaChi(diaChi.getText().trim());
        n.setChucVu((ChucVu) chucVu.getSelectedItem());
        n.setTrangThaiLamViec(DANG_HOAT_DONG.equals(trangThai.getSelectedItem()));
        String mk = new String(matKhau.getPassword());
        chay(() -> bus.luu(n, mk), k -> {
            dangSua = false;
            tai(k, "Đã lưu nhân viên " + k + (n.isTrangThaiLamViec() ? "" : " · Tài khoản đã khóa"));
        });
    }
}
