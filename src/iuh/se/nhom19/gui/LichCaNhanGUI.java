package iuh.se.nhom19.gui;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.bus.PhanCongBUS;
import iuh.se.nhom19.entity.PhanCong;
import iuh.se.nhom19.utils.PhienDangNhap;

public class LichCaNhanGUI extends ManHinhGUI {
    private final PhanCongBUS bus;
    private List<PhanCong> ds = new ArrayList<>();
    private final BoChonNgay ngay = new BoChonNgay();
    private final JComboBox<String> kieu = new JComboBox<>(new String[] { "Lịch ngày", "Lịch tuần" });
    private final JLabel khoang = GiaoDienChung.chu(" ", 13, false);

    public LichCaNhanGUI(PhienDangNhap phien) {
        super("Lịch làm việc cá nhân", "Ngày", "Ca", "Thời gian", "Phòng", "Công việc");
        bus = new PhanCongBUS(phien);
        themLoc(GiaoDienChung.oNhap("Ngày xem", ngay));
        themLoc(GiaoDienChung.oNhap("Chế độ", kieu));
        GiaoDienChung.them(form, GiaoDienChung.chu("Chi tiết ca", 16, true));
        GiaoDienChung.them(form, khoang);
        add(thongBao, java.awt.BorderLayout.SOUTH);
        ngay.addActionListener(e -> tai());
        kieu.addActionListener(e -> tai());
        bang.getSelectionModel().addListSelectionListener(e -> {
            int r = bang.getSelectedRow();
            if (r >= 0 && r < ds.size()) {
                xoaThongBao();
                PhanCong pc = ds.get(r);
                form.removeAll();
                giaTri("Nhân viên", pc.getNhanVien().getHoTen());
                giaTri("Ngày làm", pc.getNgayLam().format(DateTimeFormatter.ofPattern("dd/MM/uuuu")));
                giaTri("Ca", pc.getCaLam().toString());
                giaTri("Giờ bắt đầu", pc.getGioBatDau().toString());
                giaTri("Giờ kết thúc", pc.getGioKetThuc().toString());
                giaTri("Phòng", pc.getPhong() == null ? "Không áp dụng" : pc.getMaPhongHienThi() + " · " + pc.getPhong().getTenPhong());
                giaTri("Công việc", chu(pc.getNoiDungCongViec()));
                form.revalidate();
                form.repaint();
            }
        });
        tai();
    }

    private void giaTri(String ten, String giaTri) {
        JTextField o = new JTextField(giaTri);
        o.setEditable(false);
        dong(ten, o);
    }

    private void tai() {
        LocalDate tu = ngay.getNgay(), den = tu;
        if (kieu.getSelectedIndex() == 1) {
            tu = tu.with(DayOfWeek.MONDAY);
            den = tu.plusDays(6);
        }
        LocalDate a = tu, b = den;
        chay(() -> bus.layDanhSach(a, b), m -> {
            ds = m;
            model.setRowCount(0);
            for (PhanCong pc : m)
                model.addRow(
                        new Object[] { pc.getNgayLam(), pc.getCaLam(), pc.getGioBatDau() + "–" + pc.getGioKetThuc(),
                                pc.getMaPhongHienThi(), pc.getNoiDungCongViec() });
            khoang.setText(a + " → " + b);
        });
    }
}
