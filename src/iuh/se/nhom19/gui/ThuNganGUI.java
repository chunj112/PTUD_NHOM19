package iuh.se.nhom19.gui;

import java.awt.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import iuh.se.nhom19.bus.ThuNganBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

public class ThuNganGUI extends ManHinhGUI {
    private final ThuNganBUS bus;
    private final iuh.se.nhom19.bus.TaiChinhKeHoachBUS taiChinhBUS;
    private final JList<KhoanThuKeHoach> khoanThu=new JList<>();
    private final JPanel vungKhoanThu=new JPanel(new BorderLayout(4,4));
    private int lanTaiKhoan;
    private boolean dangTaiKhoan;

    private List<PhieuKham> cho = new ArrayList<>();
    private List<HoaDon> hoaDon = new ArrayList<>(), hienThi = new ArrayList<>();
    private HoaDon chon;
    private PhieuKham phieu;
    private final BoChonNgay ngay = new BoChonNgay();
    private final JTextField timSoDienThoai = new JTextField(), timHoaDon = new JTextField(), tienNhan = new JTextField();
    private final JComboBox<PhuongThucThanhToan> phuongThuc = new JComboBox<>(PhuongThucThanhToan.values());
    private final JLabel tong = GiaoDienChung.chu("Tổng tiền: —", 16, true),
            tienThua = GiaoDienChung.chu(" ", 12, false),
            noiDungQR = GiaoDienChung.chu("", 12, false), qr = new JLabel(),
            trangThaiQR = GiaoDienChung.chu("", 12, false);
    private final JPanel thongTin = GiaoDienChung.doc();
    private final JTextArea chanDoan = new JTextArea(2, 0);
    private final JButton xacNhan = GiaoDienChung.nut("Lập hóa đơn", true);
    private final JButton thuLaiQR = GiaoDienChung.nut("Thử tải lại QR", false);
    private final JButton xuatPDF = GiaoDienChung.nut("Xuất hóa đơn PDF", false);
    private final JPanel vungNutHoaDon = GiaoDienChung.hang(xacNhan, xuatPDF);
    private final JPanel vungQR = GiaoDienChung.doc();
    private final JScrollPane cuonChiTiet = new JScrollPane();
    private final JPanel vungPhuongThuc = GiaoDienChung.oNhap("Phương thức thanh toán", phuongThuc),
            vungTienMat = GiaoDienChung.oNhap("Tiền khách đưa", tienNhan);
    private final JTabbedPane tab = new JTabbedPane();
    private int lanQR;
    private boolean qrHopLe;
    private final javax.swing.table.DefaultTableModel chiTiet = new javax.swing.table.DefaultTableModel(
            new String[] { "Dịch vụ", "SL", "Đơn giá", "Thành tiền" }, 0) {
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    public ThuNganGUI(PhienDangNhap phien) {
        super("Thu ngân", "Mã", "Bệnh nhân", "Ngày", "Tổng tiền", "Trạng thái");
        bus = new ThuNganBUS(phien);
        taiChinhBUS=new iuh.se.nhom19.bus.TaiChinhKeHoachBUS(phien);
        JPanel dau = new JPanel(new BorderLayout(0, 10));
        dau.setOpaque(false);
        dau.add(GiaoDienChung.chu("Thu ngân", 22, true), BorderLayout.NORTH);
        GiaoDienChung.dinhDangTab(tab);
        for (String t : new String[] { "Chờ lập HĐ", "Chờ thanh toán", "Đã thanh toán" })
            tab.addTab(t, new JPanel());
        tab.setPreferredSize(new Dimension(0, 40));
        dau.add(tab);
        add(dau, BorderLayout.NORTH);
        themLoc(GiaoDienChung.oNhap("Ngày khám / ngày lập hóa đơn", ngay));
        CardLayout kieuTim = new CardLayout();
        JPanel vungTim = new JPanel(kieuTim);
        vungTim.setOpaque(false);
        vungTim.add(GiaoDienChung.oNhap("SĐT bệnh nhân · Enter", timSoDienThoai), "soDienThoai");
        vungTim.add(GiaoDienChung.oNhap("Bệnh nhân / hóa đơn · Enter", timHoaDon), "hoaDon");
        themLoc(vungTim);
        JButton tai = GiaoDienChung.nut("Làm mới", false);
        themLoc(tai);
        JButton goi=GiaoDienChung.nut("Chi phí phác đồ",false);themLoc(goi);
        goi.addActionListener(e->{JDialog d=new JDialog(SwingUtilities.getWindowAncestor(this),"Giá gói và kế hoạch thu",Dialog.ModalityType.MODELESS);d.add(new TaiChinhKeHoachPanel(phien));d.setSize(1050,650);d.setLocationRelativeTo(this);d.setVisible(true);});
        // Giữ form theo chiều cao nội dung; phần trống còn lại nằm bên dưới.
        JPanel noiDungForm = GiaoDienChung.doc();
        form.setLayout(new BorderLayout());
        form.add(noiDungForm, BorderLayout.NORTH);
        themGon(noiDungForm, GiaoDienChung.chu("Chi tiết hóa đơn", 16, true));
        themGon(noiDungForm, thongTin);
        JTable bangCT = new JTable(chiTiet);
        bangCT.setRowHeight(30);
        cuonChiTiet.setViewportView(bangCT);
        cuonChiTiet.setColumnHeaderView(bangCT.getTableHeader());
        int[] rongCot = { 150, 35, 85, 95 };
        for (int i = 0; i < rongCot.length; i++)
            bangCT.getColumnModel().getColumn(i).setPreferredWidth(rongCot[i]);
        themGon(noiDungForm, cuonChiTiet);
        khoanThu.setVisibleRowCount(3);
        vungKhoanThu.add(new JLabel("Khoản thu phác đồ đến hạn · Ctrl chọn khoản muốn thu"),BorderLayout.NORTH);
        vungKhoanThu.add(new JScrollPane(khoanThu),BorderLayout.CENTER);
        vungKhoanThu.setMaximumSize(new Dimension(Integer.MAX_VALUE,115));
        themGon(noiDungForm,vungKhoanThu);
        khoanThu.addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&phieu!=null){BigDecimal t=tongPhieu(phieu);for(var q:khoanThu.getSelectedValuesList())t=t.add(q.soTien());tong.setText("Tổng tiền: "+ThoiGian.tien(t));}});
        themGon(noiDungForm, tong);
        themGon(noiDungForm, vungPhuongThuc);
        themGon(noiDungForm, vungTienMat);
        themGon(noiDungForm, tienThua);
        themGon(vungQR, noiDungQR);
        qr.setHorizontalAlignment(SwingConstants.CENTER);
        qr.setAlignmentX(Component.LEFT_ALIGNMENT);
        themGon(vungQR, qr);
        themGon(vungQR, trangThaiQR);
        themGon(vungQR, thuLaiQR);
        themGon(noiDungForm, vungQR);
        themGon(noiDungForm, vungNutHoaDon);
        themGon(noiDungForm, thongBao);
        DinhDangTienNhap.gan(tienNhan);
        xacNhan.setEnabled(false);
        bang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !dangDien && !dangXuLy)
                dien();
        });
        tab.addChangeListener(e -> {
            kieuTim.show(vungTim, tab.getSelectedIndex() == 0 ? "soDienThoai" : "hoaDon");
            veBang();
        });
        ngay.addActionListener(e -> veBang());
        timSoDienThoai.addActionListener(e -> veBang());
        timHoaDon.addActionListener(e -> veBang());
        tai.addActionListener(e -> tai());
        phuongThuc.addActionListener(e -> {
            xoaThongBao();
            capNhatQR();
        });
        thuLaiQR.addActionListener(e -> {
            xoaThongBao();
            capNhatQR();
        });
        tienNhan.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                tinhThua();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                tinhThua();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                tinhThua();
            }
        });
        xacNhan.addActionListener(e -> xacNhan());
        xuatPDF.addActionListener(e -> xuatHoaDonPDF());
        hienThongTin(null, null);
        capNhatQR();
        tai();
    }

    private void themGon(JPanel vung, JComponent o) {
        o.setAlignmentX(Component.LEFT_ALIGNMENT);
        vung.add(o);
        // Không để lại strut trống khi ẩn các trường chuyển khoản/tiền mặt.
        Component cach = Box.createVerticalStrut(6);
        vung.add(cach);
        o.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent e) { cach.setVisible(true); }
            public void componentHidden(java.awt.event.ComponentEvent e) { cach.setVisible(false); }
        });
    }

    private void xuatHoaDonPDF() {
        if (chon == null || dangXuLy)
            return;
        String ma = chon.getMaHD();
        JFileChooser chonTep = new JFileChooser();
        chonTep.setDialogTitle("Lưu hóa đơn PDF");
        chonTep.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Hóa đơn PDF", "pdf"));
        chonTep.setSelectedFile(new java.io.File(ma + ".pdf"));
        if (chonTep.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        java.nio.file.Path tep = chonTep.getSelectedFile().toPath().toAbsolutePath();
        if (!tep.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".pdf"))
            tep = tep.resolveSibling(tep.getFileName() + ".pdf");
        if (java.nio.file.Files.exists(tep) && JOptionPane.showConfirmDialog(this,
                "File đã tồn tại. Ghi đè file này?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        java.nio.file.Path dich = tep;
        chay(() -> {
            XuatHoaDonPDF.luu(bus.layHoaDon(ma), dich);
            return dich;
        }, k -> bao("Đã xuất hóa đơn", false));
    }

    private void tai() {
        if (dangXuLy)
            return;
        tai(null, null);
    }

    private void tai(String maCanChon, String ketQua) {
        chay(() -> {
            cho = bus.layChoLap();
            return bus.layHoaDon();
        }, m -> {
            hoaDon = m;
            veBang();
            if (maCanChon != null)
                for (int i = 0; i < model.getRowCount(); i++)
                    if (maCanChon.equals(model.getValueAt(i, 0))) {
                        bang.setRowSelectionInterval(i, i);
                        bang.scrollRectToVisible(bang.getCellRect(i, 0, true));
                        break;
                    }
            // Hiện kết quả sau khi bảng và chi tiết đã tải xong, tránh bị xóa bởi chọn dòng.
            if (ketQua != null)
                bao(ketQua, false);
        });
    }

    private BigDecimal tongPhieu(PhieuKham p) {
        BigDecimal t = BigDecimal.ZERO;
        for (ChiTietPhieuKham d : p.getDanhSachDichVu())
            t = t.add(d.tienNgoaiGoi());
        return t;
    }

    private void veBang() {
        if (dangXuLy)
            return;
        dangDien = true;
        model.setRowCount(0);
        hienThi.clear();
        if (tab.getSelectedIndex() == 0) {
            String sdt = timSoDienThoai.getText().trim();
            for (PhieuKham p : cho)
                if (p.getNgayKham().equals(ngay.getNgay())
                        && (sdt.isEmpty() || sdt.equals(p.getBenhNhan().getSoDienThoai())))
                    model.addRow(new Object[] { p.getMaPhieuKham(), p.getBenhNhan().getHoTen(), p.getNgayKham(),
                            ThoiGian.tien(tongPhieu(p)), "Chờ lập hóa đơn" });
        } else {
            String tu = timHoaDon.getText().trim().toLowerCase();
            for (HoaDon h : hoaDon)
                if ((h.getTrangThai() == TrangThaiHoaDon.DA_THANH_TOAN) == (tab.getSelectedIndex() == 2)
                        && h.getNgayLap().toLocalDate().equals(ngay.getNgay())
                        && (h.getMaHD() + h.getBenhNhan().getHoTen()).toLowerCase().contains(tu)) {
                    hienThi.add(h);
                    model.addRow(new Object[] { h.getMaHD(), h.getBenhNhan().getHoTen(), h.getNgayLap().toLocalDate(),
                            ThoiGian.tien(h.tinhTongTien()), h.getTrangThai() });
                }
        }
        dangDien = false;
        dien();
    }

    private void dien() {
        xoaThongBao();
        chiTiet.setRowCount(0);
        int yeuCau=++lanTaiKhoan;dangTaiKhoan=false;
        khoanThu.setListData(new KhoanThuKeHoach[0]);vungKhoanThu.setVisible(false);
        chon = null;
        phieu = null;
        int r = bang.getSelectedRow();
        if (r < 0) {
            hienThongTin(null, null);
            tienNhan.setText("");
            tong.setText("Tổng tiền: —");
            capNhatQR();
            return;
        }
        String ma = model.getValueAt(r, 0).toString();
        if (tab.getSelectedIndex() == 0) {
            for (PhieuKham p : cho)
                if (p.getMaPhieuKham().equals(ma))
                    phieu = p;
            if (phieu == null)
                return;
            for (ChiTietPhieuKham d : phieu.getDanhSachDichVu())
                if(d.isDaThucHien())chiTiet.addRow(new Object[] { (d.getMaKHDTBaoGom()==null?"Ngoài gói: ":"Đã gồm trong gói: ")+d.getDichVu().getTenDV(), d.getSoLuong(),
                        ThoiGian.tien(d.getDonGiaApDung()), ThoiGian.tien(d.tienNgoaiGoi()) });
            tong.setText("Tổng tiền: " + ThoiGian.tien(tongPhieu(phieu)));
            hienThongTin(null, phieu);
            String maPK=phieu.getMaPhieuKham();dangTaiKhoan=true;
            new SwingWorker<java.util.List<KhoanThuKeHoach>,Void>(){
                protected java.util.List<KhoanThuKeHoach> doInBackground() throws Exception{return taiChinhBUS.denHan(maPK);}
                protected void done(){if(yeuCau!=lanTaiKhoan||phieu==null||!phieu.getMaPhieuKham().equals(maPK))return;try{var rows=get();dangTaiKhoan=false;khoanThu.setListData(rows.toArray(KhoanThuKeHoach[]::new));vungKhoanThu.setVisible(!rows.isEmpty());capNhatQR();form.revalidate();}catch(Exception e){bao("Không tải được khoản thu phác đồ. Kiểm tra kết nối/migration trước khi lập hóa đơn.",true);xacNhan.setEnabled(false);}}
            }.execute();
        } else {
            for (HoaDon h : hienThi)
                if (h.getMaHD().equals(ma))
                    chon = h;
            if (chon == null)
                return;
            for (ChiTietHoaDon d : chon.getChiTiet())
                chiTiet.addRow(new Object[] { d.getNguon()+": "+d.getTenDichVu(), d.getSoLuong(), ThoiGian.tien(d.getDonGiaApDung()),
                        ThoiGian.tien(d.tinhThanhTien()) });
            tong.setText("Tổng tiền: " + ThoiGian.tien(chon.tinhTongTien()));
            hienThongTin(chon, chon.getPhieuKham());
            // SQL trả DECIMAL dạng 850000.00; không đưa phần .00 vào bộ phân cách hàng nghìn.
            tienNhan.setText(chon.tinhTongTien().setScale(0, java.math.RoundingMode.CEILING).toPlainString());
        }
        capNhatQR();
    }

    private void hienThongTin(HoaDon hoaDon, PhieuKham phieuKham) {
        thongTin.removeAll();
        chanDoan.setText("");
        if (hoaDon == null && phieuKham == null) {
            themDongThongTin("Chọn phiếu/hóa đơn");
        } else {
            if (hoaDon != null) {
                themDongThongTin("Mã hóa đơn: " + hoaDon.getMaHD());
                themDongThongTin("Ngày lập: " + hoaDon.getNgayLap().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        + "    Giờ lập: " + hoaDon.getNgayLap().format(
                                java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
            } else {
                themDongThongTin("Phiếu khám: " + phieuKham.getMaPhieuKham());
            }
            BenhNhan benhNhan = hoaDon != null ? hoaDon.getBenhNhan() : phieuKham.getBenhNhan();
            themDongThongTin("Bệnh nhân: " + thongTinHoacTrong(benhNhan == null ? null : benhNhan.getHoTen()));
            if (hoaDon != null) {
                // Hiển thị người lập đã lưu trong hóa đơn, không lấy người đang đăng nhập thu tiền.
                NhanVien leTan = hoaDon.getNhanVienLap();
                themDongThongTin("Lễ tân lập: " + (leTan == null ? "Chưa ghi nhận"
                        : thongTinHoacTrong(leTan.getHoTen()) + " (" + leTan.getMaNV() + ")"));
            }
            themDongThongTin("Nha sĩ điều trị: " + thongTinHoacTrong(phieuKham == null
                    || phieuKham.getNhaSi() == null ? null : phieuKham.getNhaSi().getHoTen()));
            chanDoan.setText("Chẩn đoán: " + thongTinHoacTrong(phieuKham == null ? null : phieuKham.getChanDoan()));
            chanDoan.setEditable(false);
            chanDoan.setLineWrap(true);
            chanDoan.setWrapStyleWord(true);
            chanDoan.setFont(GiaoDienChung.chu("", 12, false).getFont());
            chanDoan.setForeground(GiaoDienChung.CHU);
            chanDoan.setBackground(Color.WHITE);
            chanDoan.setBorder(null);
            chanDoan.setCaretPosition(0);
            // Chẩn đoán dài tự xuống dòng và cuộn riêng, không đẩy các nút thu tiền quá xa.
            JScrollPane cuon = new JScrollPane(chanDoan);
            cuon.setBorder(null);
            cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            cuon.setPreferredSize(new Dimension(300, 42));
            cuon.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            cuon.setAlignmentX(Component.LEFT_ALIGNMENT);
            thongTin.add(cuon);
        }
        thongTin.revalidate();
        thongTin.repaint();
    }

    private void themDongThongTin(String noiDung) {
        JLabel dong = GiaoDienChung.chu(noiDung, 12, false);
        dong.setToolTipText(noiDung);
        dong.setAlignmentX(Component.LEFT_ALIGNMENT);
        thongTin.add(dong);
        thongTin.add(Box.createVerticalStrut(4));
    }

    private String thongTinHoacTrong(String noiDung) {
        return noiDung == null || noiDung.isBlank() ? "Chưa ghi nhận" : noiDung.strip();
    }

    private void capNhatQR() {
        int caoBang = Math.min(160, Math.max(68, chiTiet.getRowCount() * 30 + 28));
        cuonChiTiet.setPreferredSize(new Dimension(300, caoBang));
        cuonChiTiet.setMaximumSize(new Dimension(Integer.MAX_VALUE, caoBang));
        int lan = ++lanQR;
        qr.setIcon(null);
        qrHopLe = false;
        boolean choThu = chon != null && chon.getTrangThai() == TrangThaiHoaDon.CHUA_THANH_TOAN;
        boolean ck = choThu && phuongThuc.getSelectedItem() == PhuongThucThanhToan.CHUYEN_KHOAN;
        boolean mat = choThu && !ck;
        vungQR.setVisible(ck);
        xuatPDF.setVisible(chon != null);
        xuatPDF.setEnabled(chon != null);
        vungPhuongThuc.setVisible(choThu);
        phuongThuc.setEnabled(choThu);
        vungTienMat.setVisible(mat);
        tienNhan.setEditable(mat);
        tienThua.setVisible(mat);
        noiDungQR.setVisible(ck);
        qr.setVisible(false);
        trangThaiQR.setVisible(false);
        thuLaiQR.setVisible(false);
        xacNhan.setText(phieu != null ? "Lập hóa đơn" : ck ? "Xác nhận đã nhận tiền" : "Xác nhận thanh toán");
        xacNhan.setVisible(phieu != null || choThu);
        xacNhan.setEnabled(!dangTaiKhoan && (phieu != null || mat));
        vungNutHoaDon.setVisible(xacNhan.isVisible() || xuatPDF.isVisible());
        tinhThua();
        form.revalidate();
        form.repaint();
        if (!ck)
            return;
        String ma = chon.getMaHD();
        BigDecimal so = chon.tinhTongTien();
        noiDungQR.setText("Nội dung chuyển khoản: " + ma);
        new SwingWorker<java.awt.image.BufferedImage, Void>() {
            protected java.awt.image.BufferedImage doInBackground() throws Exception {
                return CauHinhQR.taiAnh(ma, so);
            }

            protected void done() {
                if (lan != lanQR || chon == null || !chon.getMaHD().equals(ma))
                    return;
                try {
                    java.awt.image.BufferedImage anh = get();
                    int cao = Math.max(1, (int) Math.round(210.0 * anh.getHeight() / anh.getWidth()));
                    qr.setIcon(new ImageIcon(anh.getScaledInstance(210, cao, Image.SCALE_SMOOTH)));
                    qr.setVisible(true);
                    qrHopLe = true;
                    xacNhan.setEnabled(true);
                    trangThaiQR.setForeground(GiaoDienChung.CHU);
                    trangThaiQR.setText("<html>Đối chiếu số tiền và mã hóa đơn trước khi xác nhận.</html>");
                } catch (Exception e) {
                    Throwable loi = e instanceof java.util.concurrent.ExecutionException ? e.getCause() : e;
                    String lyDo = loi instanceof java.io.IOException && loi.getMessage() != null
                            ? loi.getMessage() : "Không tải được QR.";
                    trangThaiQR.setForeground(GiaoDienChung.DO);
                    trangThaiQR.setText("<html>" + lyDo + "</html>");
                    thuLaiQR.setVisible(true);
                }
                trangThaiQR.setVisible(true);
                form.revalidate();
                form.repaint();
            }
        }.execute();
    }

    private void tinhThua() {
        if (chon == null || !vungTienMat.isVisible()) {
            tienThua.setText(" ");
            return;
        }
        try {
            BigDecimal nhan = DinhDangTienNhap.layTien(tienNhan.getText());
            BigDecimal chenhlech = nhan.subtract(chon.tinhTongTien());
            tienThua.setText((chenhlech.signum() < 0 ? "Còn thiếu: " : "Tiền thừa: ")
                    + ThoiGian.tien(chenhlech.abs()));
        } catch (Exception e) {
            tienThua.setText("Nhập số tiền hợp lệ.");
        }
    }

    private void xacNhan() {
        if(dangXuLy || dangTaiKhoan)return;
        if (dangXuLy)
            return;
        if (phieu != null) {
            String ma = phieu.getMaPhieuKham();
            if (JOptionPane.showConfirmDialog(this, "Lập hóa đơn cho phiếu này?", "Xác nhận",
                    JOptionPane.YES_NO_OPTION) != 0)
                return;
            var maKhoan=khoanThu.getSelectedValuesList().stream().map(KhoanThuKeHoach::maKhoanThu).toList();
            chay(() -> bus.lapHoaDon(ma,maKhoan), h -> {
                ngay.setNgay(h.getNgayLap().toLocalDate());
                timHoaDon.setText("");
                tab.setSelectedIndex(1);
                tai(h.getMaHD(), "Đã lập " + h.getMaHD());
            });
        } else if (chon != null) {
            try {
                String ma = chon.getMaHD();
                PhuongThucThanhToan pt = (PhuongThucThanhToan) phuongThuc.getSelectedItem();
                if (pt == PhuongThucThanhToan.CHUYEN_KHOAN && !qrHopLe) {
                    bao("Cần tải QR của hóa đơn trước khi xác nhận.", true);
                    return;
                }
                BigDecimal so = pt == PhuongThucThanhToan.CHUYEN_KHOAN
                        ? chon.tinhTongTien() : DinhDangTienNhap.layTien(tienNhan.getText());
                String cauHoi = "Xác nhận đã nhận " + ThoiGian.tien(so) + " cho hóa đơn " + ma + "?";
                if (pt == PhuongThucThanhToan.CHUYEN_KHOAN)
                    cauHoi += "\nChỉ xác nhận sau khi đối chiếu số tiền và mã hóa đơn với giao dịch đã nhận.";
                if (JOptionPane.showConfirmDialog(this, cauHoi,
                        "Xác nhận thanh toán", JOptionPane.YES_NO_OPTION) != 0)
                    return;
                chay(() -> {
                    bus.thanhToan(ma, pt, so);
                    return ma;
                }, k -> {
                    tab.setSelectedIndex(2);
                    tai(k, "Đã thanh toán " + k + " · " + pt);
                });
            } catch (NumberFormatException e) {
                bao("Tiền khách đưa phải là số.", true);
            }
        }
    }
}
