package iuh.se.nhom19.gui;

import java.time.*;
import javax.swing.*;
import iuh.se.nhom19.bus.TaiKhoanCaNhanBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.utils.*;

public class TaiKhoanCaNhanGUI extends ManHinhGUI {
    private final TaiKhoanCaNhanBUS bus;
    private NhanVien nhanVien;
    private final JTextField ma = new JTextField(), ten = new JTextField(), sdt = new ONhapSoDienThoai(),
            email = new JTextField(), diaChi = new JTextField(), vaiTro = new JTextField();
    private final BoChonNgay sinh = new BoChonNgay(LocalDate.of(1995, 1, 1));
    private final JComboBox<String> gioiTinh = new JComboBox<>(new String[] { "Nam", "Nữ", "Khác" });
    private final JPasswordField cu = new JPasswordField(), mk = new JPasswordField(), lai = new JPasswordField();

    public TaiKhoanCaNhanGUI(PhienDangNhap phien) {
        super("Tài khoản cá nhân", "Mã NV", "Họ tên", "Chức vụ", "Tên đăng nhập");
        bus = new TaiKhoanCaNhanBUS(phien);
        doi("Mã NV", ma, "Chức vụ", vaiTro);
        dong("Họ tên *", ten);
        doi("Ngày sinh *", sinh, "Giới tính *", gioiTinh);
        doi("SĐT *", sdt, "Email", email);
        dong("Địa chỉ", diaChi);
        nutForm();
        them.setVisible(false);
        JPanel doi = GiaoDienChung.the();
        GiaoDienChung.them(doi, GiaoDienChung.chu("Đổi mật khẩu", 16, true));
        GiaoDienChung.them(doi, GiaoDienChung.oNhap("Mật khẩu hiện tại *", cu));
        GiaoDienChung.them(doi, GiaoDienChung.oNhap("Mật khẩu mới *", mk));
        GiaoDienChung.them(doi, GiaoDienChung.oNhap("Nhập lại *", lai));
        JButton doiMK = GiaoDienChung.nut("Đổi mật khẩu", true);
        GiaoDienChung.them(doi, doiMK);
        trai.add(doi, java.awt.BorderLayout.SOUTH);
        doiMK.addActionListener(e -> {
            String a = new String(cu.getPassword()), b = new String(mk.getPassword()),
                    c = new String(lai.getPassword());
            chay(() -> {
                bus.doiMatKhau(a, b, c);
                return true;
            }, x -> {
                cu.setText("");
                mk.setText("");
                lai.setText("");
                bao("Đổi mật khẩu thành công.", false);
            });
        });
        sua.addActionListener(e -> {
            khoa(true);
            ma.setEditable(false);
            vaiTro.setEditable(false);
            ghiNhan();
        });
        moi.addActionListener(e -> {
            if (boNhap())
                dien();
        });
        luu.addActionListener(e -> {
            NhanVien n = new NhanVien();
            n.setMaNV(nhanVien.getMaNV());
            n.setHoTen(ten.getText().trim());
            n.setNgaySinh(sinh.getNgay());
            n.setGioiTinh(chu(gioiTinh.getSelectedItem()));
            n.setSoDienThoai(sdt.getText().trim());
            n.setEmail(email.getText().trim());
            n.setDiaChi(diaChi.getText().trim());
            n.setChucVu(nhanVien.getChucVu());
            n.setTrangThaiLamViec(nhanVien.isTrangThaiLamViec());
            chay(() -> {
                bus.luu(n);
                return n;
            }, x -> {
                nhanVien = x;
                dangSua = false;
                dien();
                bao("Đã lưu thông tin cá nhân.", false);
            });
        });
        khoa(false);
        chay(bus::layThongTin, n -> {
            nhanVien = n;
            dien();
        });
    }

    private void dien() {
        if (nhanVien == null)
            return;
        ma.setText(nhanVien.getMaNV());
        ten.setText(nhanVien.getHoTen());
        vaiTro.setText(nhanVien.getChucVu().toString());
        sdt.setText(nhanVien.getSoDienThoai());
        email.setText(chu(nhanVien.getEmail()));
        diaChi.setText(chu(nhanVien.getDiaChi()));
        sinh.setNgay(nhanVien.getNgaySinh());
        gioiTinh.setSelectedItem(nhanVien.getGioiTinh());
        model.setRowCount(0);
        model.addRow(
                new Object[] { nhanVien.getMaNV(), nhanVien.getHoTen(), nhanVien.getChucVu(), nhanVien.getMaNV() });
        khoa(false);
        sua.setEnabled(true);
        ghiNhan();
    }

    @Override
    public boolean coTheRoiTrang() {
        if (!super.coTheRoiTrang())
            return false;
        return (cu.getPassword().length + mk.getPassword().length + lai.getPassword().length == 0)
                || JOptionPane.showConfirmDialog(this, "Bỏ thông tin đổi mật khẩu chưa lưu?", "Xác nhận",
                        JOptionPane.YES_NO_OPTION) == 0;
    }
}
