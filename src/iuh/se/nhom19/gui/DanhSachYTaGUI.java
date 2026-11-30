package iuh.se.nhom19.gui;

import java.awt.*;
import java.time.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.bus.YTaBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.utils.*;

public class DanhSachYTaGUI extends ManHinhGUI {
    private final YTaBUS bus;
    private final BoChonNgay ngay = new BoChonNgay();
    private final JComboBox<String> phong = new JComboBox<>(new String[] { "Tất cả phòng được phân công" }),
            trangThai = new JComboBox<>(new String[] { "Chờ khám", "Đang khám", "Đã khám", "Tất cả" });
    private List<PhieuKham> ds = new ArrayList<>(), hienThi = new ArrayList<>();
    private final JTextArea chiTiet = new JTextArea(), benhAn = new JTextArea();
    private int lanDoc;
    private Set<String> phongDuocXem = new TreeSet<>();

    public DanhSachYTaGUI(PhienDangNhap phien) {
        super("Danh sách chờ khám", "STT", "Bệnh nhân", "SĐT", "Giờ tiếp nhận", "Nha sĩ", "Phòng", "Trạng thái");
        bus = new YTaBUS(phien);
        themLoc(GiaoDienChung.oNhap("Ngày", ngay));
        themLoc(GiaoDienChung.oNhap("Phòng", phong));
        themLoc(GiaoDienChung.oNhap("Trạng thái", trangThai));
        JButton tai = GiaoDienChung.nut("Làm mới", false);
        themLoc(tai);
        JTabbedPane tab = new JTabbedPane();
        GiaoDienChung.dinhDangTab(tab);
        for (JTextArea o : new JTextArea[] { chiTiet, benhAn }) {
            o.setEditable(false);
            o.setLineWrap(true);
            o.setWrapStyleWord(true);
            o.setMargin(new Insets(8, 8, 8, 8));
        }
        tab.addTab("Chi tiết", new JScrollPane(chiTiet));
        tab.addTab("Bệnh án", new JScrollPane(benhAn));
        tab.setPreferredSize(new Dimension(300, 350));
        tab.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        GiaoDienChung.them(form, GiaoDienChung.chu("Bệnh nhân · Chỉ xem", 16, true));
        GiaoDienChung.them(form, tab);
        GiaoDienChung.them(form, thongBao);
        tai.addActionListener(e -> tai());
        ngay.addActionListener(e -> tai());
        phong.addActionListener(e -> {
            if (!dangDien)
                veBang();
        });
        trangThai.addActionListener(e -> veBang());
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien)
                dien();
        });
        tai();
    }

    private void tai() {
        // Vô hiệu hóa kết quả đọc bệnh án của dòng trước khi đổi ngày/làm mới.
        if (dangXuLy)
            return;
        lanDoc++;
        LocalDate d = ngay.getNgay();
        chay(() -> {
            phongDuocXem = bus.layPhong(d);
            return bus.layDanhSach(d);
        }, m -> {
            ds = m;
            dangDien = true;
            Object cu = phong.getSelectedItem();
            phong.removeAllItems();
            phong.addItem("Tất cả phòng được phân công");
            Set<String> rooms = phongDuocXem;
            for (String room : rooms)
                phong.addItem(room);
            if (rooms.contains(cu))
                phong.setSelectedItem(cu);
            dangDien = false;
            veBang();
        });
    }

    private void veBang() {
        dangDien = true;
        model.setRowCount(0);
        hienThi.clear();
        for (PhieuKham p : ds)
            if ((phong.getSelectedIndex() == 0 || p.getPhong().getMaPhong().equals(phong.getSelectedItem()))
                    && (trangThai.getSelectedIndex() == 3
                            || p.getTrangThaiKham().toString().equals(trangThai.getSelectedItem()))) {
                hienThi.add(p);
                model.addRow(new Object[] { String.format("%03d", p.getSoThuTu()), p.getBenhNhan().getHoTen(),
                        p.getBenhNhan().getSoDienThoai(), p.getThoiDiemTiepNhan().toLocalTime(),
                        p.getNhaSi().getHoTen(), p.getPhong().getMaPhong(), p.getTrangThaiKham() });
            }
        dangDien = false;
        dien();
    }

    private void dien() {
        xoaThongBao();
        int lan = ++lanDoc, r = bang.getSelectedRow();
        benhAn.setText("");
        if (r < 0) {
            chiTiet.setText("Chọn bệnh nhân để xem thông tin.");
            return;
        }
        PhieuKham p = hienThi.get(r);
        chiTiet.setText("STT: " + String.format("%03d", p.getSoThuTu()) + "\nHọ tên: " + p.getBenhNhan().getHoTen()
                + "\nSĐT: " + p.getBenhNhan().getSoDienThoai() + "\nTiếp nhận: " + p.getThoiDiemTiepNhan()
                + "\nNha sĩ: " + p.getNhaSi().getHoTen() + "\nPhòng: " + p.getPhong().getMaPhong() + "\nTrạng thái: "
                + p.getTrangThaiKham());
        LocalDate d = ngay.getNgay();
        new SwingWorker<HoSoBenhAn, Void>() {
            protected HoSoBenhAn doInBackground() throws Exception {
                return bus.layBenhAn(p.getMaPhieuKham(), d);
            }

            protected void done() {
                if (lan != lanDoc)
                    return;
                try {
                    HoSoBenhAn h = get();
                    benhAn.setText("Tiền sử bệnh\n" + chu(h.getTienSuBenh()) + "\n\nDị ứng\n" + chu(h.getTienSuDiUng())
                            + "\n\nCảnh báo\n" + chu(h.getGhiChuCanhBao()) + "\n\nChẩn đoán phiếu này\n"
                            + chu(p.getChanDoan()));
                } catch (Exception e) {
                    bao("Không đọc được bệnh án trong phạm vi được phân công.", true);
                }
            }
        }.execute();
    }
}
