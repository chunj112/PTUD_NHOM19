package iuh.se.nhom19.gui;

import java.awt.*;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import iuh.se.nhom19.bus.TaiKhoanBUS;
import iuh.se.nhom19.entity.TaiKhoan;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.PhienDangNhap;

public class DangNhapGUI extends JPanel {
    private final JTextField txtTenDangNhap = new JTextField();
    private final JPasswordField txtMatKhau = new JPasswordField();
    private final JLabel lblThongBao = GiaoDienChung.chu(" ", 12, false);
    private final JButton btnDangNhap = GiaoDienChung.nut("Đăng nhập", true);

    public DangNhapGUI(JFrame cuaSo, PhienDangNhap phien) {
        setLayout(new GridBagLayout());
        JPanel thuongHieu = GiaoDienChung.doc();
        thuongHieu.setOpaque(true);
        thuongHieu.setBackground(GiaoDienChung.CHU_DAO);
        thuongHieu.setBorder(new EmptyBorder(56, 56, 40, 40));
        JLabel logo = new JLabel(GiaoDienChung.logo(72));
        logo.setOpaque(true);
        logo.setBackground(Color.WHITE);
        GiaoDienChung.them(thuongHieu, logo);
        for (String ten : new String[] { "DentaFlow", "Quản lý phòng khám nha khoa", " ", "Lịch hẹn rõ ràng.",
                "Tiếp nhận liền mạch.", "Thông tin khám tập trung." }) {
            JLabel nhan = GiaoDienChung.chu(ten, ten.equals("DentaFlow") ? 36 : 19, ten.equals("DentaFlow"));
            nhan.setForeground(Color.WHITE);
            GiaoDienChung.them(thuongHieu, nhan);
        }
        thuongHieu.add(Box.createVerticalGlue());
        JLabel nhom = GiaoDienChung.chu("Nhóm 19 · IUH", 13, false);
        nhom.setForeground(Color.WHITE);
        thuongHieu.add(nhom);
        GridBagConstraints cot = new GridBagConstraints();
        cot.gridx = 0;
        cot.gridy = 0;
        cot.weightx = 0.41;
        cot.weighty = 1;
        cot.fill = GridBagConstraints.BOTH;
        thuongHieu.setPreferredSize(new Dimension(0, 0));
        thuongHieu.setMinimumSize(new Dimension(0, 0));
        add(thuongHieu, cot);

        JPanel benPhai = new JPanel(new GridBagLayout());
        benPhai.setBackground(Color.WHITE);
        benPhai.setBorder(new EmptyBorder(40, 60, 40, 60));
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        themVaoForm(form, GiaoDienChung.chu("Đăng nhập", 28, true));
        themVaoForm(form, GiaoDienChung.chu("Sử dụng tài khoản nhân viên của phòng khám.", 12, false));
        themVaoForm(form, GiaoDienChung.oNhap("Mã nhân viên *", txtTenDangNhap));
        themVaoForm(form, GiaoDienChung.oNhap("Mật khẩu *", txtMatKhau));
        JCheckBox hien = new JCheckBox("Hiện mật khẩu");
        hien.setOpaque(false);
        char kyTuChe = txtMatKhau.getEchoChar();
        hien.addActionListener(e -> txtMatKhau.setEchoChar(hien.isSelected() ? (char) 0 : kyTuChe));
        themVaoForm(form, hien);
        btnDangNhap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        themVaoForm(form, btnDangNhap);
        lblThongBao.setForeground(GiaoDienChung.DO);
        lblThongBao.setPreferredSize(new Dimension(400, 36));
        themVaoForm(form, lblThongBao);
        GridBagConstraints gc = new GridBagConstraints();
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        benPhai.add(form, gc);
        cot.gridx = 1;
        cot.weightx = 0.59;
        benPhai.setPreferredSize(new Dimension(0, 0));
        benPhai.setMinimumSize(new Dimension(0, 0));
        add(benPhai, cot);

        btnDangNhap.addActionListener(e -> {
            String ten = txtTenDangNhap.getText();
            String matKhau = new String(txtMatKhau.getPassword());
            btnDangNhap.setEnabled(false);
            txtTenDangNhap.setEnabled(false);
            txtMatKhau.setEnabled(false);
            lblThongBao.setText(" ");
            // Truy cập SQL ở nền để cửa sổ vẫn phản hồi, không cần màn loading.
            new SwingWorker<TaiKhoan, Void>() {
                protected TaiKhoan doInBackground() throws Exception {
                    return new TaiKhoanBUS().dangNhap(ten, matKhau);
                }

                protected void done() {
                    if (!cuaSo.isDisplayable())
                        return;
                    try {
                        TaiKhoan tk = get();
                        tk.setMatKhau(null); // Phiên chỉ giữ thông tin sử dụng sau đăng nhập.
                        phien.batDau(tk);
                        txtMatKhau.setText("");
                        GiaoDienChung.datTyLeQuanLy(tk.getNhanVien().getChucVu() == ChucVu.NHAN_VIEN_QUAN_LY);
                        cuaSo.setContentPane(new KhungChinhGUI(cuaSo, phien));
                        GiaoDienChung.datKichThuocCuaSo(cuaSo, true);
                        cuaSo.getRootPane().setDefaultButton(null);
                        cuaSo.revalidate();
                        cuaSo.repaint();
                    } catch (InterruptedException loi) {
                        Thread.currentThread().interrupt();
                    } catch (ExecutionException loi) {
                        Throwable nguyenNhan = loi.getCause();
                        lblThongBao.setText(nguyenNhan instanceof IllegalArgumentException ? nguyenNhan.getMessage()
                                : "Không truy cập được dữ liệu. Kiểm tra kết nối.");
                        if (!(nguyenNhan instanceof IllegalArgumentException))
                            nguyenNhan.printStackTrace();
                        txtMatKhau.setText("");
                    } finally {
                        btnDangNhap.setEnabled(true);
                        txtTenDangNhap.setEnabled(true);
                        txtMatKhau.setEnabled(true);
                    }
                }
            }.execute();
        });
        if (cuaSo != null)
            cuaSo.getRootPane().setDefaultButton(btnDangNhap);
    }

    private void themVaoForm(JPanel form, Component thanhPhan) {
        GridBagConstraints viTri = new GridBagConstraints();
        viTri.gridx = 0;
        viTri.gridy = form.getComponentCount();
        viTri.weightx = 1;
        viTri.fill = GridBagConstraints.HORIZONTAL;
        viTri.anchor = GridBagConstraints.WEST;
        viTri.insets = new Insets(0, 0, 12, 0);
        form.add(thanhPhan, viTri);
    }
}
