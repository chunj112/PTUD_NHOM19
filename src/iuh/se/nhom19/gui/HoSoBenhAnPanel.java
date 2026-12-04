package iuh.se.nhom19.gui;

import static iuh.se.nhom19.gui.GiaoDienChung.kichThuoc;

import java.awt.Dimension;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import iuh.se.nhom19.bus.HoSoBenhNhanBUS.BenhAnVaLichSu;
import iuh.se.nhom19.entity.HoSoBenhAn;
import iuh.se.nhom19.entity.PhieuKham;

final class HoSoBenhAnPanel extends JPanel {
    @FunctionalInterface
    interface DocBenhAn {
        BenhAnVaLichSu apDung(String maBN) throws Exception;
    }

    @FunctionalInterface
    interface DocPhieu {
        PhieuKham apDung(String maBN, String maPhieu) throws Exception;
    }

    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter THOI_DIEM = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    private final ManHinhGUI manHinh;
    private final DocBenhAn layBenhAn;
    private final DocPhieu layPhieu;
    private final JPanel noiDungBenhAn = GiaoDienChung.doc();
    private final JButton xemPhieu = PhongCachLichHen.nut("Xem phiếu khám", false);
    private final JLabel trangThaiBenhAn = GiaoDienChung.chu("Chọn bệnh nhân để xem bệnh án.", 12, false),
            maBenhAn = GiaoDienChung.chu("", 14, true), ngayTao = GiaoDienChung.chu("", 12, false),
            capNhat = GiaoDienChung.chu("", 12, false), soLuot = GiaoDienChung.chu("", 13, true);
    private final JTextArea tienSu = vanBanDoc(), diUng = vanBanDoc(), canhBao = vanBanDoc();
    private final DefaultListModel<PhieuKham> lichSu = new DefaultListModel<>();
    private final JList<PhieuKham> dsPhieu = new JList<>(lichSu);
    private String maBN;
    private SwingWorker<BenhAnVaLichSu, Void> dangTaiBenhAn;
    private boolean daTaiBenhAn;

    HoSoBenhAnPanel(ManHinhGUI manHinh, DocBenhAn layBenhAn, DocPhieu layPhieu) {
        this.manHinh = manHinh;
        this.layBenhAn = layBenhAn;
        this.layPhieu = layPhieu;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        GiaoDienChung.them(this, trangThaiBenhAn);
        GiaoDienChung.them(this, noiDungBenhAn);
        GiaoDienChung.them(noiDungBenhAn, maBenhAn);
        GiaoDienChung.them(noiDungBenhAn, ngayTao);
        GiaoDienChung.them(noiDungBenhAn, capNhat);
        GiaoDienChung.them(noiDungBenhAn, mucDoc("Tiền sử bệnh", tienSu));
        GiaoDienChung.them(noiDungBenhAn, mucDoc("Tiền sử dị ứng", diUng));
        GiaoDienChung.them(noiDungBenhAn, mucDoc("Ghi chú cảnh báo", canhBao));
        GiaoDienChung.them(noiDungBenhAn, soLuot);
        DefaultListCellRenderer dongPhieu = new DefaultListCellRenderer();
        dsPhieu.setCellRenderer((list, p, dong, s, f) -> dongPhieu.getListCellRendererComponent(list,
                p.getNgayKham().format(NGAY) + " · " + p.getNhaSi().getHoTen() + " · " + p.getMaPhieuKham(), dong, s, f));
        dsPhieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dsPhieu.setFixedCellHeight(kichThuoc(30));
        JScrollPane cuon = new JScrollPane(dsPhieu);
        if (GiaoDienChung.doDayVien() > 1) cuon.setBorder(GiaoDienChung.vien(GiaoDienChung.VIEN));
        cuon.setPreferredSize(new Dimension(0, kichThuoc(105)));
        cuon.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(220)));
        GiaoDienChung.them(noiDungBenhAn, cuon);
        GiaoDienChung.them(noiDungBenhAn, xemPhieu);
        noiDungBenhAn.setVisible(false);
        xemPhieu.setEnabled(false);
        dsPhieu.addListSelectionListener(e -> xemPhieu.setEnabled(dsPhieu.getSelectedIndex() >= 0));
        xemPhieu.addActionListener(e -> moPhieu());
    }

    void khoaDoc() {
        tienSu.setEditable(false);
        diUng.setEditable(false);
        canhBao.setEditable(false);
    }

    void xoa(String maBN) {
        this.maBN = maBN;
        var cu = dangTaiBenhAn;
        dangTaiBenhAn = null;
        if (cu != null) cu.cancel(true);
        daTaiBenhAn = false;
        lichSu.clear();
        noiDungBenhAn.setVisible(false);
        maBenhAn.setText("");
        ngayTao.setText("");
        capNhat.setText("");
        tienSu.setText("");
        diUng.setText("");
        canhBao.setText("");
        trangThaiBenhAn.setVisible(true);
        trangThaiBenhAn.setText(maBN == null ? "Chọn bệnh nhân để xem bệnh án." : "Mở hồ sơ bệnh án của bệnh nhân.");
    }

    void tai() {
        if (maBN == null || daTaiBenhAn || dangTaiBenhAn != null) return;
        String ma = maBN;
        trangThaiBenhAn.setText("Đang tải hồ sơ bệnh án…");
        dangTaiBenhAn = new SwingWorker<>() {
            @Override protected BenhAnVaLichSu doInBackground() throws Exception {
                return layBenhAn.apDung(ma);
            }

            @Override protected void done() {
                if (dangTaiBenhAn != this) return;
                dangTaiBenhAn = null;
                try {
                    hienBenhAn(get());
                    daTaiBenhAn = true;
                } catch (ExecutionException loi) {
                    trangThaiBenhAn.setText("Chưa tải được bệnh án. Bấm Tải lại để thử lại.");
                } catch (InterruptedException loi) {
                    Thread.currentThread().interrupt();
                    trangThaiBenhAn.setText("Đã dừng tải bệnh án. Bấm Tải lại để thử lại.");
                }
            }
        };
        dangTaiBenhAn.execute();
    }

    private void hienBenhAn(BenhAnVaLichSu duLieu) {
        HoSoBenhAn h = duLieu.benhAn();
        if (h == null) {
            trangThaiBenhAn.setText("Bệnh nhân này chưa có hồ sơ bệnh án.");
            return;
        }
        trangThaiBenhAn.setVisible(false);
        noiDungBenhAn.setVisible(true);
        maBenhAn.setText("Bệnh án " + h.getMaHSBA());
        ngayTao.setText("Ngày tạo " + h.getNgayTao().format(NGAY));
        capNhat.setText("Cập nhật " + h.getNgayCapNhatGanNhat().format(THOI_DIEM));
        dienVanBan(tienSu, h.getTienSuBenh());
        dienVanBan(diUng, h.getTienSuDiUng());
        dienVanBan(canhBao, h.getGhiChuCanhBao());
        soLuot.setText(duLieu.lichSu().isEmpty() ? "Chưa có lượt khám hoàn tất"
                : "Lượt khám đã hoàn tất · " + duLieu.lichSu().size());
        lichSu.addAll(duLieu.lichSu());
    }

    private void moPhieu() {
        PhieuKham p = dsPhieu.getSelectedValue();
        if (p == null || maBN == null) return;
        String ma = maBN;
        manHinh.chay(() -> layPhieu.apDung(ma, p.getMaPhieuKham()), pk -> {
            JScrollPane cuon = new JScrollPane(noiDungPhieu(pk));
            cuon.setPreferredSize(new Dimension(600, 460));
            JOptionPane.showMessageDialog(this, cuon, "Phiếu khám " + pk.getMaPhieuKham(), JOptionPane.PLAIN_MESSAGE);
        });
    }

    static JPanel noiDungPhieu(PhieuKham p) {
        JPanel noiDung = GiaoDienChung.the();
        GiaoDienChung.them(noiDung, GiaoDienChung.chu(p.getBenhNhan().getHoTen() + " · " + p.getBenhNhan().getMaBN(), 15, true));
        GiaoDienChung.them(noiDung, GiaoDienChung.chu(p.getNgayKham().format(NGAY) + " · " + p.getNhaSi().getHoTen(), 13, false));
        themMucPhieu(noiDung, "Lý do khám", p.getLyDo());
        themMucPhieu(noiDung, "Tình trạng lâm sàng", p.getTinhTrangLamSan());
        themMucPhieu(noiDung, "Chẩn đoán", p.getChanDoan());
        themMucPhieu(noiDung, "Ghi chú", p.getGhiChu());
        String dichVu = String.join("\n", p.getDanhSachDichVu().stream()
                .map(d -> d.getTenDichVuKhiKham() + " · " + d.getSoLuong() + " " + d.getDonViKhiKham()).toList());
        themMucPhieu(noiDung, "Dịch vụ ghi trên phiếu", dichVu);
        return noiDung;
    }

    private static void themMucPhieu(JPanel noiDung, String tieuDe, String noiDungMuc) {
        JTextArea o = vanBanDoc();
        dienVanBan(o, noiDungMuc);
        GiaoDienChung.them(noiDung, mucDoc(tieuDe, o));
    }

    private static JPanel mucDoc(String tieuDe, JTextArea o) {
        JScrollPane cuon = new JScrollPane(o, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JPanel muc = GiaoDienChung.oNhap(tieuDe, cuon);
        if (GiaoDienChung.doDayVien() > 1) cuon.setBorder(GiaoDienChung.vien(GiaoDienChung.VIEN));
        cuon.setPreferredSize(new Dimension(160, kichThuoc(55)));
        muc.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc(74)));
        return muc;
    }

    private static JTextArea vanBanDoc() {
        JTextArea o = new JTextArea(2, 20);
        o.setEditable(false);
        o.setLineWrap(true);
        o.setWrapStyleWord(true);
        o.setMargin(new java.awt.Insets(4, 6, 4, 6));
        return o;
    }

    private static void dienVanBan(JTextArea o, String noiDung) {
        o.setText(noiDung == null || noiDung.isBlank() ? "Chưa ghi nhận" : noiDung);
        o.setCaretPosition(0);
    }

}
