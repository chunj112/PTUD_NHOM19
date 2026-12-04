package iuh.se.nhom19.gui;

import java.awt.*;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import iuh.se.nhom19.entity.LichHen;
import iuh.se.nhom19.entity.NhanVien;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.enums.TrangThaiLichHen;
import iuh.se.nhom19.utils.PhienDangNhap;
import iuh.se.nhom19.utils.ThoiGian;

public class KhungChinhGUI extends JPanel {
    private final JPanel noiDung = new JPanel(new BorderLayout());
    private final JLabel lblDuongDan = GiaoDienChung.chu("Dashboard", 12, false);
    private final java.util.List<JButton> cacNutMenu = new java.util.ArrayList<>();
    private final JLabel lblDongHo = GiaoDienChung.chu("", 11, false);
    private final Timer nhipDongHo = new Timer(1000, e -> capNhatDongHo());
    private boolean dangMoKham;
    private int lanDieuHuong;

    public KhungChinhGUI(JFrame cuaSo, PhienDangNhap phien) {
        if (!phien.daDangNhap())
            throw new IllegalStateException("Chưa đăng nhập.");
        NhanVien nv = phien.getTaiKhoan().getNhanVien();
        setLayout(new BorderLayout());
        JPanel menu = GiaoDienChung.doc();
        menu.setOpaque(true);
        menu.setBackground(Color.WHITE);
        menu.setPreferredSize(new Dimension(208, 0));
        menu.setBorder(new EmptyBorder(16, 16, 16, 16));
        JPanel thuongHieu = new JPanel(new BorderLayout(10, 0));
        thuongHieu.setOpaque(false);
        thuongHieu.add(new JLabel(GiaoDienChung.logo(36)), BorderLayout.WEST);
        JPanel tenSanPham = GiaoDienChung.doc();
        JLabel tenUngDung = GiaoDienChung.chu("DentaFlow", 18, true);
        tenUngDung.setForeground(GiaoDienChung.CHU_DAO);
        tenSanPham.add(tenUngDung);
        tenSanPham.add(GiaoDienChung.chu("Quản lý nha khoa", 10, false));
        thuongHieu.add(tenSanPham, BorderLayout.CENTER);
        thuongHieu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        GiaoDienChung.them(menu, thuongHieu);
        GiaoDienChung.them(menu, GiaoDienChung.chu(nv.getChucVu().getTenHienThi(), 12, false));
        String[] muc;
        switch (nv.getChucVu()) {
        case NHAN_VIEN_QUAN_LY:
            muc = new String[] { "Dashboard", "Nhân sự & tài khoản", "Phân công", "Bệnh nhân & hồ sơ", "Dịch vụ",
                    "Gói điều trị", "Báo cáo" };
            break;
        case LE_TAN:
            muc = new String[] { "Dashboard", TiepNhanLichHenGUI.TEN_TRANG, "Hồ sơ bệnh nhân", TraCuuTuVanGUI.TEN_TRANG,
                    "Thu ngân", "Lịch làm việc" };
            break;
        case NHA_SI:
            muc = new String[] { "Dashboard", "Danh sách chờ khám", "Khám bệnh", "Lịch làm việc" };
            break;
        default:
            muc = new String[] { "Dashboard", "Danh sách chờ khám", "Lịch làm việc" };
        }
        for (String ten : muc) {
            JButton nut = GiaoDienChung.nut(ten, false);
            nut.setHorizontalAlignment(SwingConstants.LEFT);
            nut.setBorder(new EmptyBorder(8, 12, 8, 12));
            nut.setPreferredSize(new Dimension(nut.getPreferredSize().width, GiaoDienChung.kichThuoc(40)));
            nut.setMinimumSize(nut.getPreferredSize());
            nut.setMaximumSize(new Dimension(Integer.MAX_VALUE, GiaoDienChung.kichThuoc(40)));
            nut.addActionListener(e -> {
                if (!phien.daDangNhap())
                    return;
                if (ten.equals(TiepNhanLichHenGUI.TEN_TRANG)) {
                    moTiepNhan(phien, null, null);
                    return;
                }
                if (ten.equals("Khám bệnh") && noiDung.getComponentCount() > 0
                        && noiDung.getComponent(0) instanceof KhamBenhGUI kham && kham.dangKham())
                    return;
                if (!coTheRoiTrang())
                    return;
                lblDuongDan.setText(nv.getChucVu().getTenHienThi() + " / " + ten);
                if (ten.equals("Danh sách chờ khám") && nv.getChucVu() == ChucVu.NHA_SI)
                    hienDanhSachNhaSi(phien);
                else if (ten.equals("Khám bệnh") && nv.getChucVu() == ChucVu.NHA_SI) {
                    moPhieuDangKham(phien);
                    return;
                } else if (ten.equals("Dashboard"))
                    hienThi(taoDashboard(phien));
                else if (ten.equals("Nhân sự & tài khoản") && nv.getChucVu() == ChucVu.NHAN_VIEN_QUAN_LY)
                    hienThi(new NhanSuGUI(phien));
                else if (ten.equals("Phân công") && nv.getChucVu() == ChucVu.NHAN_VIEN_QUAN_LY)
                    hienThi(new PhanCongGUI(phien));
                else if (ten.equals("Bệnh nhân & hồ sơ") && nv.getChucVu() == ChucVu.NHAN_VIEN_QUAN_LY)
                    hienThi(new QuanLyBenhNhanGUI(phien));
                else if (ten.equals("Dịch vụ") && nv.getChucVu() == ChucVu.NHAN_VIEN_QUAN_LY)
                    hienThi(new DichVuGUI(phien));
                else if (ten.equals("Gói điều trị") && nv.getChucVu() == ChucVu.NHAN_VIEN_QUAN_LY)
                    hienThi(new GoiDieuTriGUI(phien));
                else if (ten.equals("Báo cáo") && nv.getChucVu() == ChucVu.NHAN_VIEN_QUAN_LY)
                    hienThi(new BaoCaoGUI(phien));
                else if (ten.equals("Hồ sơ bệnh nhân") && nv.getChucVu() == ChucVu.LE_TAN)
                    hienThi(new HoSoBenhNhanGUI(phien));
                else if (ten.equals(TraCuuTuVanGUI.TEN_TRANG) && nv.getChucVu() == ChucVu.LE_TAN)
                    hienThi(new TraCuuTuVanGUI(phien));
                else if (ten.equals("Thu ngân") && nv.getChucVu() == ChucVu.LE_TAN)
                    hienThi(new ThuNganGUI(phien));
                else if (ten.equals("Danh sách chờ khám") && nv.getChucVu() == ChucVu.Y_TA)
                    hienThi(new DanhSachYTaGUI(phien));
                else if (ten.equals("Lịch làm việc"))
                    hienThi(new LichCaNhanGUI(phien));
                for (Component c : menu.getComponents())
                    if (c instanceof JButton) {
                        c.setBackground(Color.WHITE);
                        c.setForeground(GiaoDienChung.CHU);
                    }
                nut.setBackground(Color.decode("#E7F4F6"));
                nut.setForeground(GiaoDienChung.CHU_DAO);
            });
            cacNutMenu.add(nut);
            GiaoDienChung.them(menu, nut);
        }
        int rongMenu = 208;
        for (JButton nut : cacNutMenu)
            rongMenu = Math.max(rongMenu, nut.getPreferredSize().width + menu.getInsets().left + menu.getInsets().right);
        menu.setPreferredSize(new Dimension(rongMenu, 0));
        menu.add(Box.createVerticalGlue());
        menu.add(GiaoDienChung.chu(nv.getMaNV() + " · " + nv.getHoTen(), 11, false));
        add(menu, BorderLayout.WEST);
        JPanel workspace = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBackground(Color.WHITE);
        top.setBorder(GiaoDienChung.khoangDem(10, 18, 10, 18));
        top.setPreferredSize(new Dimension(0, GiaoDienChung.kichThuoc(52)));
        top.add(lblDuongDan, BorderLayout.CENTER);
        JButton dangXuat = GiaoDienChung.nut("Đăng xuất", false);
        JButton thoat = GiaoDienChung.nut("Thoát ứng dụng", false);
        thoat.addActionListener(e -> cuaSo.dispatchEvent(new WindowEvent(cuaSo, WindowEvent.WINDOW_CLOSING)));
        JButton taiKhoan = GiaoDienChung.nut("Tài khoản", false);
        taiKhoan.addActionListener(e -> {
            if (coTheRoiTrang()) {
                lblDuongDan.setText("Tài khoản cá nhân");
                hienThi(new TaiKhoanCaNhanGUI(phien));
                chonMenu("");
            }
        });
        capNhatDongHo();
        JPanel phai = GiaoDienChung.hang(lblDongHo, taiKhoan, dangXuat, thoat);
        top.add(phai, BorderLayout.EAST);
        dangXuat.addActionListener(e -> {
            if (!coTheRoiTrang())
                return;
            phien.ketThuc();
            noiDung.removeAll();
            GiaoDienChung.datTyLeQuanLy(false);
            cuaSo.setContentPane(new DangNhapGUI(cuaSo, phien));
            GiaoDienChung.datKichThuocCuaSo(cuaSo, false);
            cuaSo.revalidate();
            cuaSo.repaint();
        });
        workspace.add(top, BorderLayout.NORTH);
        workspace.add(noiDung, BorderLayout.CENTER);
        add(workspace, BorderLayout.CENTER);
        hienThi(taoDashboard(phien));
        for (Component c : menu.getComponents())
            if (c instanceof JButton b && b.getText().equals("Dashboard"))
                b.setBackground(Color.decode("#E7F4F6"));
    }

    private void capNhatDongHo() {
        lblDongHo.setText(ThoiGian.bayGio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
    }

    private DashboardGUI taoDashboard(PhienDangNhap phien) {
        return new DashboardGUI(phien, this::bamMenu, trangThai -> moTiepNhan(phien, trangThai, null),
                lich -> moTiepNhan(phien, null, lich));
    }

    private void moTiepNhan(PhienDangNhap phien, TrangThaiLichHen trangThai, LichHen lich) {
        if (!phien.daDangNhap() || phien.getTaiKhoan().getNhanVien().getChucVu() != ChucVu.LE_TAN || !coTheRoiTrang())
            return;
        lblDuongDan.setText(ChucVu.LE_TAN.getTenHienThi() + " / " + TiepNhanLichHenGUI.TEN_TRANG);
        hienThi(new TiepNhanLichHenGUI(phien, trangThai, lich));
        chonMenu(TiepNhanLichHenGUI.TEN_TRANG);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        capNhatDongHo();
        nhipDongHo.start();
    }

    @Override
    public void removeNotify() {
        nhipDongHo.stop();
        super.removeNotify();
    }

    private void moKhamBenh(PhienDangNhap phien, String maPhieu) {
        if (!phien.daDangNhap())
            return;
        lblDuongDan.setText("Nha sĩ / Khám bệnh");
        hienThi(new KhamBenhGUI(phien, maPhieu, () -> hienDanhSachNhaSi(phien)));
        chonMenu("Khám bệnh");
    }

    private void hienDanhSachNhaSi(PhienDangNhap phien) {
        lblDuongDan.setText("Nha sĩ / Danh sách chờ khám");
        hienThi(new DanhSachChoKhamGUI(phien, ma -> moKhamBenh(phien, ma)));
        chonMenu("Danh sách chờ khám");
    }

    private void moPhieuDangKham(PhienDangNhap phien) {
        if (dangMoKham)
            return;
        dangMoKham = true;
        int lan = lanDieuHuong;
        // Luôn đọc trạng thái thật, không mở lại mã phiếu đã hoàn tất trong bộ nhớ.
        new SwingWorker<iuh.se.nhom19.entity.PhieuKham, Void>() {
            protected iuh.se.nhom19.entity.PhieuKham doInBackground() throws Exception {
                return new iuh.se.nhom19.bus.DanhSachChoKhamBUS(phien).layDangKham();
            }

            protected void done() {
                dangMoKham = false;
                if (lan != lanDieuHuong || !phien.daDangNhap())
                    return;
                try {
                    var phieu = get();
                    if (phieu == null)
                        hienDanhSachNhaSi(phien);
                    else
                        moKhamBenh(phien, phieu.getMaPhieuKham());
                } catch (Exception loi) {
                    JOptionPane.showMessageDialog(KhungChinhGUI.this,
                            "Không kiểm tra được phiếu đang khám. Vui lòng kiểm tra kết nối và thử lại.",
                            "Không thể mở khám bệnh", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void chonMenu(String ten) {
        for (JButton nut : cacNutMenu) {
            boolean chon = nut.getText().equals(ten);
            nut.setBackground(chon ? Color.decode("#E7F4F6") : Color.WHITE);
            nut.setForeground(chon ? GiaoDienChung.CHU_DAO : GiaoDienChung.CHU);
        }
    }

    public boolean coTheRoiTrang() {
        if (noiDung.getComponentCount() == 0)
            return true;
        if (noiDung.getComponent(0) instanceof KhamBenhGUI trang)
            return trang.coTheRoiTrang();
        if (noiDung.getComponent(0) instanceof TiepNhanLichHenGUI trang)
            return trang.coTheRoiTrang();
        if (noiDung.getComponent(0) instanceof ThuNganGUI trang)
            return trang.coTheRoiTrang();
        if (noiDung.getComponent(0) instanceof DanhSachChoKhamGUI trang)
            return trang.coTheRoiTrang();
        if (noiDung.getComponent(0) instanceof ManHinhGUI trang)
            return trang.coTheRoiTrang();
        if (noiDung.getComponent(0) instanceof BaoCaoGUI trang)
            return trang.coTheRoiTrang();
        return true;
    }

    private void hienThi(JPanel trang) {
        lanDieuHuong++;
        noiDung.removeAll();
        noiDung.add(trang, BorderLayout.CENTER);
        noiDung.revalidate();
        noiDung.repaint();
    }

    private void bamMenu(String ten) {
        for (JButton nut : cacNutMenu)
            if (nut.getText().equals(ten)) {
                nut.doClick();
                return;
            }
    }
}
