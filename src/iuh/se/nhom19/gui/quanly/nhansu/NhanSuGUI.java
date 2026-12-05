package iuh.se.nhom19.gui.quanly.nhansu;

import java.time.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import iuh.se.nhom19.bus.nhansu.NhanSuBUS;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.layout.ManHinhGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.utils.security.PhienDangNhap;

public class NhanSuGUI extends ManHinhGUI {
    private final NhanSuBUS bus;
    private List<NhanVien> ds = new ArrayList<>();
    private NhanVien chon;
    private final JTextField ma = new JTextField(), ten = new JTextField(), sdt = new JTextField(),
            email = new JTextField(), diaChi = new JTextField(), user = new JTextField(), tim = new JTextField();
    private final JPasswordField matKhau = new JPasswordField();
    private final BoChonNgay sinh = new BoChonNgay(LocalDate.of(1995, 1, 1));
    private final JComboBox<ChucVu> chucVu = new JComboBox<>(ChucVu.values());
    private final JComboBox<String> gioiTinh = new JComboBox<>(new String[] { "Nam", "Nữ", "Khác" }),
            trangThai = new JComboBox<>(new String[] { "Hoạt động", "Ngừng hoạt động" }),
            locChucVu = new JComboBox<>(new String[] { "Tất cả", "Quản lý", "Lễ tân", "Nha sĩ", "Y tá" });

    public NhanSuGUI(PhienDangNhap phien) {
        super("Nhân sự & tài khoản", "Mã NV", "Họ tên", "Chức vụ", "SĐT", "Trạng thái");
        bus = new NhanSuBUS(phien);
        themLoc(GiaoDienChung.oNhap("Tìm mã / tên / SĐT", tim));
        themLoc(GiaoDienChung.oNhap("Chức vụ", locChucVu));
        doi("Mã nhân viên", ma, "Chức vụ *", chucVu);
        dong("Họ tên *", ten);
        doi("Ngày sinh *", sinh, "Giới tính *", gioiTinh);
        doi("SĐT *", sdt, "Email", email);
        dong("Trạng thái *", trangThai);
        dong("Địa chỉ", diaChi);
        doi("Tên đăng nhập", user, "Mật khẩu mới", matKhau);
        GiaoDienChung.them(form, GiaoDienChung
                .chu("<html>Tên đăng nhập theo mã NV. Khi sửa, để trống mật khẩu để giữ nguyên.</html>", 11, false));
        nutForm();
        them.setText("Thêm nhân viên");
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien && !dangXuLy) {
                if (!boNhap())
                    return;
                int r = bang.getSelectedRow();
                chon = r < 0 ? null : ds.get(bang.convertRowIndexToModel(r));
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
        tim.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                loc();
            }

            public void removeUpdate(DocumentEvent e) {
                loc();
            }

            public void changedUpdate(DocumentEvent e) {
                loc();
            }
        });
        locChucVu.addActionListener(e -> loc());
        khoa(false);
        tai();
    }

    private void loc() {
        xoaThongBao();
        TableRowSorter<DefaultTableModel> sx = new TableRowSorter<>(model);
        bang.setRowSorter(sx);
        sx.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                NhanVien n = ds.get(e.getIdentifier());
                return (n.getMaNV() + n.getHoTen() + n.getSoDienThoai()).toLowerCase()
                        .contains(tim.getText().trim().toLowerCase())
                        && (locChucVu.getSelectedIndex() == 0
                                || n.getChucVu() == ChucVu.values()[locChucVu.getSelectedIndex() - 1]);
            }
        });
    }

    private void tai() {
        tai(null);
    }

    private void tai(String ketQua) {
        chay(() -> bus.layDanhSach(), m -> {
            ds = m;
            dangDien = true;
            bang.setRowSorter(null);
            model.setRowCount(0);
            for (NhanVien n : m)
                model.addRow(new Object[] { n.getMaNV(), n.getHoTen(), n.getChucVu(), n.getSoDienThoai(),
                        n.isTrangThaiLamViec() ? "Hoạt động" : "Ngừng hoạt động" });
            chon = null;
            dangDien = false;
            dien();
            loc();
            if (ketQua != null)
                bao(ketQua, false);
        });
    }

    private void dien() {
        ma.setText(chon == null ? "" : chon.getMaNV());
        user.setText(ma.getText());
        ten.setText(chon == null ? "" : chon.getHoTen());
        sdt.setText(chon == null ? "" : chon.getSoDienThoai());
        email.setText(chon == null ? "" : chu(chon.getEmail()));
        diaChi.setText(chon == null ? "" : chu(chon.getDiaChi()));
        sinh.setNgay(chon == null ? null : chon.getNgaySinh());
        gioiTinh.setSelectedItem(chon == null ? "Nam" : chon.getGioiTinh());
        chucVu.setSelectedItem(chon == null ? ChucVu.LE_TAN : chon.getChucVu());
        trangThai.setSelectedIndex(chon != null && !chon.isTrangThaiLamViec() ? 1 : 0);
        matKhau.setText("");
        khoa(false);
        ghiNhan();
    }

    private void luu() {
        NhanVien n = new NhanVien();
        n.setMaNV(chon == null ? null : chon.getMaNV());
        n.setHoTen(ten.getText().trim());
        n.setNgaySinh(sinh.getNgay());
        n.setGioiTinh(chu(gioiTinh.getSelectedItem()));
        n.setSoDienThoai(sdt.getText().trim());
        n.setEmail(email.getText().trim());
        n.setDiaChi(diaChi.getText().trim());
        n.setChucVu((ChucVu) chucVu.getSelectedItem());
        n.setTrangThaiLamViec(trangThai.getSelectedIndex() == 0);
        String mk = new String(matKhau.getPassword());
        chay(() -> bus.luu(n, mk), k -> {
            dangSua = false;
            tai("Đã lưu nhân viên " + k);
        });
    }
}
