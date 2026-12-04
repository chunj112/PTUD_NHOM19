package iuh.se.nhom19.gui;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.bus.PhanCongBUS;
import iuh.se.nhom19.entity.PhanCong;
import iuh.se.nhom19.utils.PhienDangNhap;
import iuh.se.nhom19.utils.ThoiGian;

public class LichCaNhanGUI extends ManHinhGUI {
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");
    private final PhanCongBUS bus;
    private final BangLichPhanCong lich;
    private final BoChonNgay ngay = new BoChonNgay();
    private final JComboBox<String> kieu = new JComboBox<>(new String[] { "Lịch ngày", "Lịch tuần" });
    private final JLabel trong = GiaoDienChung.chu(" ", 13, false);

    public LichCaNhanGUI(PhienDangNhap phien) {
        this(new PhanCongBUS(phien));
    }

    LichCaNhanGUI(PhanCongBUS bus) {
        super("Lịch làm việc cá nhân");
        this.bus = bus;
        lich = new BangLichPhanCong(bang, model, false);
        kieu.setSelectedIndex(1);
        themLoc(PhongCachLichHen.oNhap("Ngày xem", ngay));
        themLoc(PhongCachLichHen.oNhap("Chế độ", kieu));
        JButton homNay = PhongCachLichHen.nut("Hôm nay", false);
        themLoc(homNay);
        homNay.addActionListener(e -> {
            ngay.setNgay(ThoiGian.homNay());
            if (kieu.getSelectedIndex() == 0) tai(); else kieu.setSelectedIndex(0);
        });
        JButton truoc = PhongCachLichHen.nut("‹ Tuần trước", false);
        JButton tuanNay = PhongCachLichHen.nut("Tuần này", false);
        JButton sau = PhongCachLichHen.nut("Tuần sau ›", false);
        JPanel dieuHuong = GiaoDienChung.hang(truoc, tuanNay, sau);
        trai.add(dieuHuong, BorderLayout.SOUTH);
        truoc.addActionListener(e -> doiTuan(-1));
        tuanNay.addActionListener(e -> chonNgay(ThoiGian.homNay()));
        sau.addActionListener(e -> doiTuan(1));
        khungBang.removeAll();
        khungBang.add(PhongCachLichHen.cuonBang(bang), BorderLayout.CENTER);
        trong.setHorizontalAlignment(SwingConstants.CENTER);
        khungBang.add(trong, BorderLayout.SOUTH);
        add(thongBao, BorderLayout.SOUTH);
        ngay.addActionListener(e -> tai());
        kieu.addActionListener(e -> {
            dieuHuong.setVisible(kieu.getSelectedIndex() == 1);
            tai();
        });
        lich.khiChon(this::hienChiTiet);
        tai();
    }

    private void doiTuan(int soTuan) {
        LocalDate ngayChon = ngay.getNgay();
        if (ngayChon != null) chonNgay(ngayChon.plusWeeks(soTuan));
    }

    private void chonNgay(LocalDate ngayChon) {
        ngay.setNgay(ngayChon);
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

    private void tai() {
        LocalDate ngayChon = ngay.getNgay();
        if (ngayChon == null || dangXuLy) return;
        boolean tuan = kieu.getSelectedIndex() == 1;
        LocalDate tu = BangLichPhanCong.batDau(ngayChon, tuan);
        LocalDate den = BangLichPhanCong.ketThuc(ngayChon, tuan);
        lich.ve(ngayChon, List.of());
        hienChiTiet(null);
        trong.setVisible(false);
        chay(() -> bus.layDanhSach(tu, den), m -> {
            List<PhanCong> hienThi = m.stream().filter(pc -> BangLichPhanCong.trongKhoang(pc, tu, den)).toList();
            lich.ve(ngayChon, hienThi);
            trong.setText(tuan ? "Bạn không có ca làm trong tuần đang xem." : "Bạn không có ca làm trong ngày này.");
            trong.setVisible(hienThi.isEmpty());
        });
    }
}
