package iuh.se.nhom19.gui;

import java.time.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import iuh.se.nhom19.bus.HoSoBenhNhanBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.utils.*;

public class HoSoBenhNhanGUI extends ManHinhGUI {
    private static final String GOI_Y = "Nhập một phần SĐT để tìm bệnh nhân.";
    private final HoSoBenhNhanBUS bus;
    private List<BenhNhan> ds = List.of();
    private BenhNhan chon;
    private int lanTim, lanLichSu;
    private final JTextField tim = new JTextField(), ma = new JTextField(), ten = new JTextField(),
            sdt = new JTextField(), diaChi = new JTextField();
    private final BoChonNgay sinh = new BoChonNgay(LocalDate.of(2000, 1, 1));
    private final JComboBox<String> gioiTinh = new JComboBox<>(new String[] { "Nam", "Nữ" });
    private final JLabel ketQuaTim = GiaoDienChung.chu(GOI_Y, 12, false);
    private final JButton timKiem = PhongCachLichHen.nut("Tìm kiếm", true);
    private final Timer goiY = new Timer(275, e -> timHoSo());
    private final javax.swing.table.DefaultTableModel lichSu = new javax.swing.table.DefaultTableModel(
            new String[] { "Ngày", "Nha sĩ", "Lý do", "Trạng thái" }, 0) {
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    public HoSoBenhNhanGUI(PhienDangNhap phien) {
        this(new HoSoBenhNhanBUS(phien));
    }

    HoSoBenhNhanGUI(HoSoBenhNhanBUS bus) {
        super("Hồ sơ bệnh nhân", "Mã BN", "Họ tên", "SĐT", "Ngày sinh", "Giới tính");
        this.bus = bus;
        goiY.setRepeats(false);
        themLoc(PhongCachLichHen.oNhap("Số điện thoại bệnh nhân", tim));
        themLoc(timKiem);
        timKiem.addActionListener(e -> timHoSo());
        tim.addActionListener(e -> timHoSo());
        tim.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { kiemTraTuKhoa(); }
            public void removeUpdate(DocumentEvent e) { kiemTraTuKhoa(); }
            public void changedUpdate(DocumentEvent e) { kiemTraTuKhoa(); }

            private void kiemTraTuKhoa() {
                goiY.stop();
                lanTim++;
                hienKetQua(List.of());
                ketQuaTim.setText(GOI_Y);
                if (HoSoBenhNhanBUS.tuKhoaSDTHopLe(tim.getText().trim())) goiY.restart();
            }
        });
        dong("Mã bệnh nhân", ma);
        doi("Họ tên *", ten, "SĐT *", sdt);
        doi("Ngày sinh *", sinh, "Giới tính *", gioiTinh);
        dong("Địa chỉ", diaChi);
        nutForm();
        them.setVisible(false);
        JTable bangLichSu=new JTable(lichSu);
        PhongCachLichHen.toMauCotTrangThai(bangLichSu);
        JScrollPane cuon = new JScrollPane(bangLichSu);
        cuon.setPreferredSize(new java.awt.Dimension(0, 180));
        JPanel duoi = new JPanel(new java.awt.BorderLayout(0, 6));
        duoi.setOpaque(false);
        duoi.add(ketQuaTim, java.awt.BorderLayout.NORTH);
        duoi.add(cuon, java.awt.BorderLayout.CENTER);
        trai.add(duoi, java.awt.BorderLayout.SOUTH);
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien && !dangXuLy && boNhap()) {
                int r = bang.getSelectedRow();
                chon = r < 0 ? null : ds.get(r);
                lichSu.setRowCount(0);
                thongBao.setText(" ");
                dien();
                if (chon != null) {
                    String k = chon.getMaBN();
                    int lan = ++lanLichSu;
                    new SwingWorker<List<Object[]>, Void>() {
                        protected List<Object[]> doInBackground() throws Exception {
                            return bus.layLichSu(k);
                        }

                        protected void done() {
                            if (lan != lanLichSu || chon == null || !chon.getMaBN().equals(k))
                                return;
                            try {
                                lichSu.setRowCount(0);
                                for (Object[] row : get())
                                    lichSu.addRow(row);
                            } catch (Exception loi) {
                                bao("Chưa tải được lịch sử tiếp nhận. Vui lòng thử lại.", true);
                            }
                        }
                    }.execute();
                }
            }
        });
        sua.addActionListener(e -> {
            goiY.stop();
            lanTim++;
            khoa(true);
            ma.setEditable(false);
            ghiNhan();
        });
        moi.addActionListener(e -> {
            if (boNhap())
                dien();
        });
        luu.addActionListener(e -> {
            if (chon == null)
                return;
            BenhNhan b = new BenhNhan();
            b.setMaBN(chon.getMaBN());
            b.setHoTen(ten.getText().trim());
            b.setSoDienThoai(sdt.getText().trim());
            b.setNgaySinh(sinh.getNgay());
            b.setGioiTinh(gioiTinh.getSelectedIndex() == 0);
            b.setDiaChi(diaChi.getText().trim());
            lanTim++;
            lanLichSu++;
            chay(() -> {
                bus.luu(b);
                return b;
            }, x -> {
                dangSua = false;
                tim.setText(x.getSoDienThoai());
                tai("Đã lưu thông tin bệnh nhân.");
            });
        });
        hienKetQua(List.of());
    }

    private void timHoSo() {
        goiY.stop();
        if (!dangXuLy && boNhap()) {
            thongBao.setText(" ");
            tai();
        }
    }

    private void tai() {
        tai(null);
    }

    private void tai(String ketQua) {
        goiY.stop();
        String tu = tim.getText().trim();
        int lan = ++lanTim;
        hienKetQua(List.of());
        if (tu.isBlank()) {
            ketQuaTim.setText(GOI_Y);
            if (ketQua != null)
                bao(ketQua, false);
            return;
        }
        if (!HoSoBenhNhanBUS.tuKhoaSDTHopLe(tu)) {
            ketQuaTim.setText(GOI_Y);
            bao("Nhập từ 1 đến 10 chữ số để tìm bệnh nhân.", true);
            return;
        }
        ketQuaTim.setText(" ");
        new SwingWorker<List<BenhNhan>, Void>() {
            protected List<BenhNhan> doInBackground() throws Exception {
                return bus.layDanhSach(tu);
            }

            protected void done() {
                if (lan != lanTim || !tu.equals(tim.getText().trim()))
                    return;
                try {
                    List<BenhNhan> m = get();
                    hienKetQua(m);
                    if (m.isEmpty()) {
                        ketQuaTim.setText("Không tìm thấy bệnh nhân có SĐT chứa " + tu + ".");
                    } else if (m.size() == HoSoBenhNhanBUS.GIOI_HAN_GOI_Y && tu.length() < 10) {
                        ketQuaTim.setText("Hiện " + m.size() + " gợi ý. Nhập thêm số để thu hẹp kết quả.");
                    } else {
                        ketQuaTim.setText("Tìm thấy " + m.size() + " hồ sơ. Chọn một dòng để xem.");
                    }
                    if (ketQua != null)
                        bao(ketQua, false);
                } catch (Exception loi) {
                    Throwable nguyenNhan = loi instanceof java.util.concurrent.ExecutionException ? loi.getCause() : loi;
                    bao(nguyenNhan.getMessage() == null ? "Chưa tra cứu được hồ sơ. Vui lòng thử lại."
                            : nguyenNhan.getMessage(), true);
                }
            }
        }.execute();
    }

    private void hienKetQua(List<BenhNhan> ketQua) {
        lanLichSu++;
        ds = ketQua;
        dangDien = true;
        bang.clearSelection();
        model.setRowCount(0);
        lichSu.setRowCount(0);
        for (BenhNhan b : ds)
            model.addRow(new Object[] { b.getMaBN(), b.getHoTen(), b.getSoDienThoai(), b.getNgaySinh(),
                    b.isGioiTinh() ? "Nam" : "Nữ" });
        chon = null;
        dangDien = false;
        dien();
    }

    private void dien() {
        ma.setText(chon == null ? "" : chon.getMaBN());
        ten.setText(chon == null ? "" : chon.getHoTen());
        sdt.setText(chon == null ? "" : chon.getSoDienThoai());
        diaChi.setText(chon == null ? "" : chu(chon.getDiaChi()));
        sinh.setNgay(chon == null ? null : chon.getNgaySinh());
        gioiTinh.setSelectedIndex(chon == null || chon.isGioiTinh() ? 0 : 1);
        khoa(false);
        ghiNhan();
    }

    @Override
    protected void khoa(boolean suaForm) {
        super.khoa(suaForm);
        tim.setEnabled(!suaForm);
        timKiem.setEnabled(!suaForm);
    }

    @Override
    public void removeNotify() {
        goiY.stop();
        lanTim++;
        lanLichSu++;
        super.removeNotify();
    }
}
