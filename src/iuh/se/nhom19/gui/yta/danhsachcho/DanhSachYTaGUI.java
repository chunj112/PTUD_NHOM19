package iuh.se.nhom19.gui.yta.danhsachcho;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.bus.tiepnhan.YTaBUS;
import iuh.se.nhom19.entity.hosobenhan.HoSoBenhAn;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.layout.ManHinhGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.utils.security.PhienDangNhap;

public class DanhSachYTaGUI extends ManHinhGUI {
    private static final DateTimeFormatter TIEP_NHAN = DateTimeFormatter.ofPattern("HH:mm · dd/MM/uuuu");
    private final YTaBUS bus;
    private final BoChonNgay ngay = new BoChonNgay();
    private final JComboBox<String> phong = new JComboBox<>(new String[] { "Tất cả phòng được phân công" }),
            trangThai = new JComboBox<>(new String[] { "Chờ khám", "Đang khám", "Đã khám", "Tất cả" });
    private List<PhieuKham> ds = new ArrayList<>(), hienThi = new ArrayList<>();
    private final JPanel chiTiet = GiaoDienChung.doc();
    private final JTextArea benhAn = new JTextArea();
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
        benhAn.setEditable(false);
        benhAn.setLineWrap(true);
        benhAn.setWrapStyleWord(true);
        benhAn.setMargin(new Insets(8, 8, 8, 8));
        chiTiet.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        var cuon = new JScrollPane(chiTiet);
        cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        tab.addTab("Chi tiết", cuon);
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
        chiTiet.removeAll();
        benhAn.setText("");
        if (r < 0) {
            GiaoDienChung.them(chiTiet, GiaoDienChung.chu("Chọn bệnh nhân để xem thông tin.", 13, false));
            chiTiet.revalidate();
            chiTiet.repaint();
            return;
        }
        PhieuKham p = hienThi.get(bang.convertRowIndexToModel(r));
        GiaoDienChung.them(chiTiet, GiaoDienChung.chu(
                "STT " + String.format("%03d", p.getSoThuTu()) + " · " + p.getBenhNhan().getHoTen(), 15, true));
        var thongTin = GiaoDienChung.luoiThongTin(90);
        GiaoDienChung.dongThongTin(thongTin, "Điện thoại", p.getBenhNhan().getSoDienThoai());
        GiaoDienChung.dongThongTin(thongTin, "Tiếp nhận", p.getThoiDiemTiepNhan().format(TIEP_NHAN));
        GiaoDienChung.dongThongTin(thongTin, "Nha sĩ", p.getNhaSi().getHoTen());
        GiaoDienChung.dongThongTin(thongTin, "Phòng", p.getPhong().getMaPhong());
        var trangThaiPhieu = GiaoDienChung.dongThongTin(thongTin, "Trạng thái", p.getTrangThaiKham().toString());
        trangThaiPhieu.setForeground(GiaoDienChung.mauTrangThai(p.getTrangThaiKham()));
        GiaoDienChung.them(chiTiet, thongTin);
        chiTiet.revalidate();
        chiTiet.repaint();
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
