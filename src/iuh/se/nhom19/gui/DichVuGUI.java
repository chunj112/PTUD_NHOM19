package iuh.se.nhom19.gui;

import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import iuh.se.nhom19.bus.DichVuBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.utils.*;

public class DichVuGUI extends ManHinhGUI {
    private final DichVuBUS bus;
    private List<DichVu> ds = new ArrayList<>();
    private DichVu chon;
    private final JTextField ma = new JTextField(), ten = new JTextField(), gia = new JTextField(),
            thoiLuong = new JTextField("45"), moTa = new JTextField(), tim = new JTextField();
    private final JComboBox<String> donVi = new JComboBox<>(new String[] { "Lần", "Răng" }),
            trangThai = new JComboBox<>(new String[] { "Đang áp dụng", "Ngừng áp dụng" }),
            locThai = new JComboBox<>(new String[] { "Tất cả", "Đang áp dụng", "Ngừng áp dụng" });

    public DichVuGUI(PhienDangNhap phien) {
        super("Quản lý dịch vụ", "Mã DV", "Tên dịch vụ", "Đơn vị", "Đơn giá", "Phút", "Trạng thái");
        bus = new DichVuBUS(phien);
        themLoc(GiaoDienChung.oNhap("Tìm mã / tên", tim));
        themLoc(GiaoDienChung.oNhap("Trạng thái", locThai));
        doi("Mã dịch vụ", ma, "Trạng thái", trangThai);
        dong("Tên dịch vụ *", ten);
        doi("Đơn vị *", donVi, "Đơn giá *", gia);
        dong("Thời lượng mặc định (phút) *", thoiLuong);
        dong("Mô tả", moTa);
        nutForm();
        them.setText("Thêm dịch vụ");
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien && !dangXuLy && boNhap()) {
                int r = bang.getSelectedRow();
                chon = r < 0 ? null : ds.get(bang.convertRowIndexToModel(r));
                dien();
            }
        });
        them.addActionListener(e -> {
            if (!boNhap())
                return;
            dangDien = true;
            bang.clearSelection();
            dangDien = false;
            chon = null;
            dien();
            khoa(true);
            ma.setText("Tự cấp khi lưu");
            ma.setEditable(false);
            ghiNhan();
        });
        sua.addActionListener(e -> {
            khoa(true);
            ma.setEditable(false);
            ghiNhan();
        });
        moi.addActionListener(e -> {
            if (boNhap())
                dien();
        });
        luu.addActionListener(e -> luu());
        tim.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                loc();
            }

            public void removeUpdate(DocumentEvent e) {
                loc();
            }

            public void changedUpdate(DocumentEvent e) {
                loc();
            }
        });
        locThai.addActionListener(e -> loc());
        khoa(false);
        tai();
    }

    private void loc() {
        xoaThongBao();
        TableRowSorter<DefaultTableModel> sx = new TableRowSorter<>(model);
        bang.setRowSorter(sx);
        sx.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                DichVu d = ds.get(e.getIdentifier());
                return (d.getMaDV() + d.getTenDV()).toLowerCase().contains(tim.getText().trim().toLowerCase())
                        && (locThai.getSelectedIndex() == 0 || d.isDangApDung() == (locThai.getSelectedIndex() == 1));
            }
        });
    }

    private void tai() {
        tai(null);
    }

    private void tai(String ketQua) {
        chay(bus::layDanhSach, m -> {
            ds = m;
            dangDien = true;
            bang.setRowSorter(null);
            model.setRowCount(0);
            for (DichVu d : m)
                model.addRow(new Object[] { d.getMaDV(), d.getTenDV(), d.getDonViTinh(), ThoiGian.tien(d.getDonGia()),
                        d.getThoiGianThucHien(), d.isDangApDung() ? "Đang áp dụng" : "Ngừng áp dụng" });
            chon = null;
            dangDien = false;
            dien();
            loc();
            if (ketQua != null)
                bao(ketQua, false);
        });
    }

    private void dien() {
        ma.setText(chon == null ? "" : chon.getMaDV());
        ten.setText(chon == null ? "" : chon.getTenDV());
        gia.setText(chon == null ? "" : chon.getDonGia().toPlainString());
        thoiLuong.setText(chon == null ? "45" : String.valueOf(chon.getThoiGianThucHien()));
        moTa.setText(chon == null ? "" : chu(chon.getMoTa()));
        donVi.setSelectedItem(chon == null ? "Lần" : chon.getDonViTinh());
        trangThai.setSelectedIndex(chon != null && !chon.isDangApDung() ? 1 : 0);
        khoa(false);
        ghiNhan();
    }

    private void luu() {
        try {
            DichVu d = new DichVu();
            d.setMaDV(chon == null ? null : chon.getMaDV());
            d.setTenDV(ten.getText().trim());
            d.setDonViTinh(chu(donVi.getSelectedItem()));
            d.setDonGia(new BigDecimal(gia.getText().trim()));
            d.setThoiGianThucHien(Integer.parseInt(thoiLuong.getText().trim()));
            d.setMoTa(moTa.getText().trim());
            d.setDangApDung(trangThai.getSelectedIndex() == 0);
            chay(() -> bus.luu(d), ma -> {
                dangSua = false;
                tai("Đã lưu " + ma);
            });
        } catch (NumberFormatException e) {
            bao("Đơn giá và thời lượng phải là số hợp lệ.", true);
        }
    }
}
