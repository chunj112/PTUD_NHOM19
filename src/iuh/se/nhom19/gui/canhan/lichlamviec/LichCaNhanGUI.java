package iuh.se.nhom19.gui.canhan.lichlamviec;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.bus.nhansu.PhanCongBUS;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.gui.common.components.BangLichPhanCong;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.layout.ManHinhGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

public class LichCaNhanGUI extends ManHinhGUI {
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");
    private final PhanCongBUS bus;
    private final BangLichPhanCong lich;
    private final BoChonNgay ngay = new BoChonNgay();
    private final JLabel trong = GiaoDienChung.chu(" ", 13, false);

    public LichCaNhanGUI(PhienDangNhap phien) {
        this(new PhanCongBUS(phien));
    }

    LichCaNhanGUI(PhanCongBUS bus) {
        super("Lịch làm việc cá nhân");
        this.bus = bus;
        lich = new BangLichPhanCong(bang, model, false);
        themLoc(PhongCachLichHen.oNhap("Tuần chứa ngày", ngay));
        JButton truoc = PhongCachLichHen.nut("‹ Tuần trước", false);
        JButton homNay = PhongCachLichHen.nut("Tuần này", false);
        JButton sau = PhongCachLichHen.nut("Tuần sau ›", false);
        themLoc(truoc);
        themLoc(homNay);
        themLoc(sau);
        truoc.addActionListener(e -> chonTuan(ngay.getNgay().minusWeeks(1)));
        homNay.addActionListener(e -> chonTuan(ThoiGian.homNay()));
        sau.addActionListener(e -> chonTuan(ngay.getNgay().plusWeeks(1)));
        khungBang.removeAll();
        khungBang.add(PhongCachLichHen.cuonBang(bang), BorderLayout.CENTER);
        trong.setHorizontalAlignment(SwingConstants.CENTER);
        khungBang.add(trong, BorderLayout.SOUTH);
        add(thongBao, BorderLayout.SOUTH);
        ngay.addActionListener(e -> tai());
        lich.khiChon(this::hienChiTiet);
        tai();
    }

    private void hienChiTiet(PhanCong pc) {
        form.removeAll();
        GiaoDienChung.them(form, GiaoDienChung.chu("Chi tiết ca", 16, true));
        if (pc == null) {
            GiaoDienChung.them(form, GiaoDienChung.chu("Chọn một ca trên lịch để xem thông tin.", 13, false));
        } else {
            giaTri("Nhân viên", pc.getNhanVien().getHoTen());
            giaTri("Ngày làm", pc.getNgayLam().format(NGAY));
            giaTri("Ca", pc.getCaLam().toString());
            giaTri("Giờ bắt đầu", pc.getGioBatDau().format(GIO));
            giaTri("Giờ kết thúc", pc.getGioKetThuc().format(GIO));
            giaTri("Phòng", pc.getPhong() == null ? "Không áp dụng" : pc.getMaPhongHienThi() + " · " + pc.getPhong().getTenPhong());
            giaTri("Công việc", chu(pc.getNoiDungCongViec()));
        }
        form.revalidate();
        form.repaint();
    }

    private void giaTri(String ten, String giaTri) {
        JTextField o = new JTextField(giaTri);
        o.setEditable(false);
        dong(ten, o);
    }

    private void chonTuan(LocalDate ngayTrongTuan) {
        ngay.setNgay(ngayTrongTuan);
        tai();
    }

    private void tai() {
        LocalDate ngayChon = ngay.getNgay();
        if (ngayChon == null || dangXuLy) return;
        LocalDate tu = BangLichPhanCong.batDauTuan(ngayChon);
        LocalDate den = tu.plusDays(6);
        lich.ve(ngayChon, List.of());
        hienChiTiet(null);
        trong.setVisible(false);
        chay(() -> bus.layDanhSach(tu, den), m -> {
            List<PhanCong> hienThi = m.stream().filter(pc -> BangLichPhanCong.trongKhoang(pc, tu, den)).toList();
            lich.ve(ngayChon, hienThi);
            trong.setText("Bạn không có ca làm trong tuần đang xem.");
            trong.setVisible(hienThi.isEmpty());
        });
    }
}
