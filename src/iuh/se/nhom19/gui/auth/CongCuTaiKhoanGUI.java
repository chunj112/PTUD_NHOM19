package iuh.se.nhom19.gui.auth;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import iuh.se.nhom19.bus.taikhoan.TaiKhoanBUS;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;

/** Chỉ khởi tạo Quản lý đầu tiên khi cài mới database trống. */
public class CongCuTaiKhoanGUI {

    public static void moTaoQuanLy() {
        TaiKhoanBUS taiKhoanBUS = new TaiKhoanBUS();
        JTextField txtHoTen = new JTextField();
        JTextField txtNgaySinh = new JTextField();
        JComboBox<String> cboGioiTinh = new JComboBox<>(new String[] { "Nam", "Nữ", "Khác" });
        JTextField txtSoDienThoai = new JTextField();
        JTextField txtDiaChi = new JTextField();
        JTextField txtEmail = new JTextField();
        JPasswordField txtMatKhau = new JPasswordField();
        JPasswordField txtNhapLai = new JPasswordField();

        JPanel pnlForm = new JPanel(new GridLayout(10, 2, 8, 8));
        pnlForm.setPreferredSize(new Dimension(530, 370));
        pnlForm.add(new JLabel("Chức vụ"));
        pnlForm.add(new JLabel("Nhân viên quản lý"));
        pnlForm.add(GiaoDienChung.nhanNhap("Họ tên *", 13));
        pnlForm.add(txtHoTen);
        pnlForm.add(GiaoDienChung.nhanNhap("Ngày sinh (dd/MM/yyyy) *", 13));
        pnlForm.add(txtNgaySinh);
        pnlForm.add(GiaoDienChung.nhanNhap("Giới tính *", 13));
        pnlForm.add(cboGioiTinh);
        pnlForm.add(GiaoDienChung.nhanNhap("Số điện thoại *", 13));
        pnlForm.add(txtSoDienThoai);
        pnlForm.add(new JLabel("Địa chỉ"));
        pnlForm.add(txtDiaChi);
        pnlForm.add(new JLabel("Email"));
        pnlForm.add(txtEmail);
        pnlForm.add(new JLabel("Tên đăng nhập"));
        pnlForm.add(new JLabel("Tự sinh theo mã NV"));
        pnlForm.add(GiaoDienChung.nhanNhap("Mật khẩu *", 13));
        pnlForm.add(txtMatKhau);
        pnlForm.add(GiaoDienChung.nhanNhap("Nhập lại mật khẩu *", 13));
        pnlForm.add(txtNhapLai);

        DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        while (true) {
            int luaChon = JOptionPane.showConfirmDialog(null, pnlForm, "Khởi tạo Quản lý đầu tiên - DENTAFLOW_SWING_DB",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (luaChon != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                NhanVien nhanVien = new NhanVien();
                nhanVien.setHoTen(txtHoTen.getText());
                nhanVien.setNgaySinh(LocalDate.parse(txtNgaySinh.getText().trim(), dinhDangNgay));
                nhanVien.setGioiTinh((String) cboGioiTinh.getSelectedItem());
                nhanVien.setSoDienThoai(txtSoDienThoai.getText());
                nhanVien.setDiaChi(txtDiaChi.getText().trim());
                nhanVien.setEmail(txtEmail.getText().trim());

                // GUI chỉ gom dữ liệu; BUS kiểm tra và lưu qua DAO.
                TaiKhoan taiKhoan = taiKhoanBUS.taoQuanLyDauTien(nhanVien, new String(txtMatKhau.getPassword()),
                        new String(txtNhapLai.getPassword()));
                txtMatKhau.setText("");
                txtNhapLai.setText("");
                JOptionPane.showMessageDialog(null, "Đã tạo nhân viên và tài khoản Quản lý.\nTên đăng nhập: "
                        + taiKhoan.getTenDangNhap() + "\nHãy chạy KhoiDong để đăng nhập.");
                return;
            } catch (DateTimeParseException loi) {
                JOptionPane.showMessageDialog(null, "Ngày sinh không hợp lệ. Nhập theo dd/MM/yyyy.");
            } catch (IllegalArgumentException loi) {
                JOptionPane.showMessageDialog(null, loi.getMessage());
            } catch (SQLException | IOException loi) {
                loi.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Chưa tạo được tài khoản. Kiểm tra cấu hình/database và chi tiết lỗi trong Console.");
            }
        }
    }

}
