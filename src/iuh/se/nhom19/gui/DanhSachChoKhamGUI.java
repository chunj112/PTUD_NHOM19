package iuh.se.nhom19.gui;

import java.awt.*;
import java.time.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

public class DanhSachChoKhamGUI extends ManHinhGUI {
    private final DanhSachChoKhamBUS bus;
    private final KhamBenhBUS kham;
    private final Consumer<String> mo;
    private final BoChonNgay ngay = new BoChonNgay();
    private final JComboBox<String> trangThai = new JComboBox<>(
            new String[] { "Chờ khám", "Đang khám", "Đã khám", "Tất cả" });
    private final JButton batDau = GiaoDienChung.nut("Bắt đầu khám", true),
            tiepTuc = GiaoDienChung.nut("Tiếp tục khám", true);
    private final JTextArea chiTiet = new JTextArea();
    private List<PhieuKham> ds = new ArrayList<>(), hienThi = new ArrayList<>();
    private PhieuKham dangKham;
    private final javax.swing.Timer dongBo;

    public DanhSachChoKhamGUI(PhienDangNhap phien, Consumer<String> mo) {
        super("Danh sách chờ khám", "STT", "Bệnh nhân", "SĐT", "Giờ tiếp nhận", "Phòng", "Trạng thái");
        bus = new DanhSachChoKhamBUS(phien);
        kham = new KhamBenhBUS(phien);
        this.mo = mo;
        themLoc(GiaoDienChung.oNhap("Ngày", ngay));
        themLoc(GiaoDienChung.oNhap("Trạng thái", trangThai));
        themLoc(tiepTuc);
        chiTiet.setEditable(false);
        chiTiet.setLineWrap(true);
        chiTiet.setWrapStyleWord(true);
        JScrollPane cuon = new JScrollPane(chiTiet);
        cuon.setPreferredSize(new Dimension(300, 260));
        cuon.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        GiaoDienChung.them(form, GiaoDienChung.chu("Thông tin phiếu khám", 16, true));
        GiaoDienChung.them(form, cuon);
        GiaoDienChung.them(form, GiaoDienChung.hang(batDau));
        GiaoDienChung.them(form, thongBao);
        batDau.setEnabled(false);
        tiepTuc.setEnabled(false);
        ngay.addActionListener(e -> tai());
        trangThai.addActionListener(e -> veBang(null));
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien)
                dien();
        });
        batDau.addActionListener(e -> mo());
        tiepTuc.addActionListener(e -> {
            if (dangKham != null && !dangXuLy)
                mo.accept(dangKham.getMaPhieuKham());
        });
        dongBo = new javax.swing.Timer(15000, e -> {
            if (isShowing() && !dangXuLy)
                tai();
        });
        tai();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (dongBo != null)
            dongBo.start();
    }

    @Override
    public void removeNotify() {
        if (dongBo != null)
            dongBo.stop();
        super.removeNotify();
    }

    private void tai() {
        if (dangXuLy)
            return;
        String chon = bang.getSelectedRow() >= 0 ? hienThi.get(bang.getSelectedRow()).getMaPhieuKham() : null;
        LocalDate d = ngay.getNgay();
        chay(() -> {
            List<PhieuKham> m = bus.layDanhSach(d);
            dangKham = bus.layDangKham();
            return m;
        }, m -> {
            ds = m;
            veBang(chon);
            tiepTuc.setEnabled(dangKham != null);
        });
    }

    private void veBang(String chon) {
        dangDien = true;
        model.setRowCount(0);
        hienThi.clear();
        for (PhieuKham p : ds)
            if (trangThai.getSelectedIndex() == 3
                    || p.getTrangThaiKham().toString().equals(trangThai.getSelectedItem())) {
                hienThi.add(p);
                model.addRow(new Object[] { String.format("%03d", p.getSoThuTu()), p.getBenhNhan().getHoTen(),
                        p.getBenhNhan().getSoDienThoai(), p.getThoiDiemTiepNhan().toLocalTime(),
                        p.getPhong().getMaPhong(), p.getTrangThaiKham() });
                if (p.getMaPhieuKham().equals(chon))
                    bang.setRowSelectionInterval(hienThi.size() - 1, hienThi.size() - 1);
            }
        dangDien = false;
        dien();
    }

    private void dien() {
        xoaThongBao();
        int r = bang.getSelectedRow();
        if (r < 0) {
            chiTiet.setText("Chọn bệnh nhân để xem thông tin.");
            batDau.setEnabled(false);
            return;
        }
        PhieuKham p = hienThi.get(r);
        chiTiet.setText("STT: " + String.format("%03d", p.getSoThuTu()) + "\nHọ tên: " + p.getBenhNhan().getHoTen()
                + "\nMã bệnh nhân: " + p.getBenhNhan().getMaBN() + "\nSĐT: " + p.getBenhNhan().getSoDienThoai()
                + "\nGiờ tiếp nhận: " + p.getThoiDiemTiepNhan() + "\nPhòng: " + p.getPhong().getMaPhong() + "\nLý do: "
                + p.getLyDo() + "\nTrạng thái: " + p.getTrangThaiKham());
        batDau.setText(p.getTrangThaiKham() == TrangThaiKham.CHO_KHAM ? "Bắt đầu khám"
                : p.getTrangThaiKham() == TrangThaiKham.DANG_KHAM ? "Tiếp tục khám" : "Xem phiếu khám");
        batDau.setEnabled(!dangXuLy && (p.getTrangThaiKham() != TrangThaiKham.CHO_KHAM || dangKham == null));
        if (dangKham != null && p.getTrangThaiKham() == TrangThaiKham.CHO_KHAM)
            bao("Đang có phiếu khám chưa hoàn tất. Hãy tiếp tục phiếu đó.", true);
        else
            thongBao.setText(" ");
    }

    private void mo() {
        if (dangXuLy || bang.getSelectedRow() < 0)
            return;
        PhieuKham p = hienThi.get(bang.getSelectedRow());
        if (p.getTrangThaiKham() != TrangThaiKham.CHO_KHAM) {
            mo.accept(p.getMaPhieuKham());
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Bắt đầu khám cho " + p.getBenhNhan().getHoTen() + "?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != 0)
            return;
        chay(() -> kham.batDauKham(p.getMaPhieuKham()), m -> mo.accept(m.getMaPhieuKham()));
    }
}
