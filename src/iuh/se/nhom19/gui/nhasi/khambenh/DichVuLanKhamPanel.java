package iuh.se.nhom19.gui.nhasi.khambenh;

import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import static iuh.se.nhom19.gui.common.theme.GiaoDienChung.nut;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.hosobenhan.SoDoRangBUS;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.entity.phacdo.DongBaoGiaDieuTri;
import iuh.se.nhom19.gui.common.components.BoChonPhamViRang;
import iuh.se.nhom19.gui.common.components.NutRang;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.nhasi.phacdo.BaoGiaPhacDoPanel;

/** Chọn dịch vụ, phạm vi điều trị và phương án tính phí trong cùng một cửa sổ. */
final class DichVuLanKhamPanel extends JPanel {
    private static final Color NEN = GiaoDienChung.NEN;
    private static final Color VIEN = GiaoDienChung.VIEN;
    private static final Color CHU = GiaoDienChung.CHU;
    private static final Color PHU = GiaoDienChung.PHU;
    private static final Color NHAN = GiaoDienChung.CHU_DAO;

    private enum PhuongAn {
        LUOT_NAY("Điều trị trong lần khám này"),
        TINH_RIENG("Tính riêng trong lần khám này"),
        TAO_MOI("Tạo phác đồ mới"),
        PHAC_DO_CO_SAN("Chọn phác đồ hiện có"),
        BUOI_HIEN_TAI("Thêm vào phác đồ hiện tại");

        private final String ten;

        PhuongAn(String ten) { this.ten = ten; }

        @Override public String toString() { return ten; }
    }

    private final JComboBox<DichVu> dichVu = new JComboBox<>();
    private final JComboBox<String> nhomDichVu = new JComboBox<>(new String[]{"Tất cả","Chỉnh nha","Dịch vụ khác"});
    private final List<DichVu> danhMuc;
    private final JLabel moTaGoi = nhan(" ",13,true,PHU);
    private final JComboBox<PhuongAn> phuongAn = new JComboBox<>();
    private final JComboBox<String> ham = new JComboBox<>(new String[]{"Chọn phạm vi","Hàm trên","Hàm dưới","Hai hàm"});
    private final JSpinner soLuong = new JSpinner(new SpinnerNumberModel(1, 0, 32, 1));
    private final JPanel oSoLuong = oNhap("Số lượng", soLuong);
    private final JPanel vungHam = oNhap("Phạm vi điều trị", ham);
    private final JTextField ghiChu = new JTextField();
    private final JComboBox<String> tinhTrangRang = new JComboBox<>();
    private final JTextField ghiChuRang = new JTextField();
    private final JLabel bao = nhan(" ", 12, false, GiaoDienChung.DO);
    private final JLabel tien = nhan(" ", 18, true, NHAN);
    private final JLabel demSoLuong = nhan(" ", 12, false, PHU);
    private final JLabel tieuDeSoDo = nhan("Chọn răng điều trị",16,true,CHU);
    private final JLabel demRang = nhan(" ", 12, false, NHAN);
    private final JLabel tieuDeRangChon = nhan("Đã chọn", 15, true, CHU);
    private final JButton chonRangDaKham = nut("Chọn răng có chẩn đoán", false);
    private final JButton boChon = nut("Bỏ chọn tất cả", false);
    private final JButton luu, dong = nut("Hủy", false);
    private final JPanel noi = GiaoDienChung.doc(), soDo = the(), thongTinRang = the();
    private final JPanel danhSachRang = GiaoDienChung.doc();
    private final JPanel chiTiet = new JPanel(new GridBagLayout());
    private final Map<Integer, NutRang> nutRang = new LinkedHashMap<>();
    private final Map<Integer, TinhTrangRang> hienTai = new HashMap<>(), truoc = new HashMap<>();
    private final Map<Integer, BanNhapRang> banNhapRang = new HashMap<>();
    private final Map<String, KhamBenhBUS.PhamViDot> duKien = new LinkedHashMap<>();
    private final Set<Integer> rangCoChanDoan = new TreeSet<>();
    private final ChiTietPhieuKham dongCu;
    private final boolean coDot;
    private boolean dangDien;
    private boolean dangNapRang;
    private int rangDangXem;

    private record BanNhapRang(String tinhTrang, String ghiChu) { }

    DichVuLanKhamPanel(List<DichVu> ds, ChiTietPhieuKham cu, boolean coDot,
            List<TinhTrangRang> hienTai, List<TinhTrangRang> truoc) {
        dongCu = cu;
        this.coDot=coDot;
        luu = nut(cu == null ? "Thêm dịch vụ" : "Lưu thay đổi", true);
        setLayout(new BorderLayout(0, 10));
        setBackground(NEN);
        setForeground(CHU);
        hienTai.forEach(r -> {
            this.hienTai.put(r.soRangFDI(), r);
            if (TinhTrangRang.hopLe(r.soRangFDI()) && !KhamBenhBUS.chanDoanTuRang(null, List.of(r)).isEmpty())
                rangCoChanDoan.add(r.soRangFDI());
        });
        truoc.forEach(r -> this.truoc.put(r.soRangFDI(), r));

        danhMuc = new java.util.ArrayList<>(ds);
        ds.forEach(dichVu::addItem);
        dichVu.setSelectedIndex(-1);
        phuongAn.addItem(coDot?PhuongAn.TINH_RIENG:PhuongAn.LUOT_NAY);
        if (coDot) phuongAn.addItem(PhuongAn.BUOI_HIEN_TAI);
        else if (cu == null) {
            phuongAn.addItem(PhuongAn.TAO_MOI);
            phuongAn.addItem(PhuongAn.PHAC_DO_CO_SAN);
        }
        if (coDot && (cu == null || cu.getMaKHDTBaoGom() != null))
            phuongAn.setSelectedItem(PhuongAn.BUOI_HIEN_TAI);
        phuongAn.setEnabled(cu == null);
        if (cu != null) {
            if (ds.stream().noneMatch(d -> d.getMaDV().equals(cu.getDichVu().getMaDV())))
                dichVu.addItem(cu.getDichVu());
            chonDichVu(cu.getDichVu().getMaDV());
            dichVu.setEnabled(cu.getMaKHDTBaoGom() == null || !coDot);
            soLuong.setValue(Math.min(32, Math.max(1, cu.getSoLuong())));
            ghiChu.setText(cu.getGhiChu());
            if (cu.getPhamViHam() != null) ham.setSelectedItem(cu.getPhamViHam());
        }
        dichVu.putClientProperty("JComboBox.placeholderText", "Chọn dịch vụ");
        mauCombo(dichVu);
        mauCombo(phuongAn);
        mauCombo(ham);
        tinhTrangRang.addItem("Chọn tình trạng");
        for (var tinhTrang : TinhTrangRang.TINH_TRANG) tinhTrangRang.addItem(tinhTrang);
        mauCombo(tinhTrangRang);
        mauNhap(ghiChuRang);
        tinhTrangRang.addActionListener(e -> capNhatBanNhapRang());
        ghiChuRang.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { capNhatBanNhapRang(); }
            @Override public void removeUpdate(DocumentEvent e) { capNhatBanNhapRang(); }
            @Override public void changedUpdate(DocumentEvent e) { capNhatBanNhapRang(); }
        });
        var tren = new JPanel(new GridLayout(1, 2, 12, 0));
        tren.setOpaque(false);
        if(cu==null){
            mauCombo(nhomDichVu);
            JPanel chon=new JPanel(new BorderLayout(8,0));
            chon.setOpaque(false);
            chon.add(oNhap("Nhóm",nhomDichVu),BorderLayout.WEST);
            chon.add(oNhap("Dịch vụ",dichVu),BorderLayout.CENTER);
            tren.add(chon);
        }else tren.add(oNhap("Dịch vụ",dichVu));
        tren.add(oNhap("Phương án điều trị", phuongAn));
        them(noi, tren, 10);
        them(noi, moTaGoi, 4);
        them(noi, oSoLuong, 0);
        them(noi, vungHam, 0);
        oSoLuong.setBorder(BorderFactory.createEmptyBorder(0,0,10,0));
        vungHam.setBorder(BorderFactory.createEmptyBorder(0,0,10,0));

        them(soDo, haiDau(tieuDeSoDo, demRang), 7);
        them(soDo, haiDau(nhan("Phải bệnh nhân", 12, false, PHU), nhan("Trái bệnh nhân", 12, false, PHU)), 2);
        them(soDo, hangRang(BoChonPhamViRang.rangHamTren()), 2);
        them(soDo, hangRang(BoChonPhamViRang.rangHamDuoi()), 6);
        them(soDo, hang(chuGiai("Chưa ghi nhận", Color.decode("#E9EFF3")),
                chuGiai("Đã ghi nhận", BoChonPhamViRang.DA_GHI),
                chuGiai("Đã chọn điều trị", Color.decode("#BCE2E8"))), 0);
        them(noi, soDo, 10);

        var daChon = the();
        them(daChon, tieuDeRangChon, 6);
        them(daChon, danhSachRang, 5);
        them(daChon, haiDau(hang(chonRangDaKham), boChon), 0);
        chiTiet.setOpaque(false);
        var cot = new GridBagConstraints();
        cot.gridy = 0; cot.fill = GridBagConstraints.HORIZONTAL; cot.anchor = GridBagConstraints.NORTH;
        cot.weightx = .42; cot.insets = new Insets(0,0,0,8);
        chiTiet.add(thongTinRang, cot);
        cot.gridx = 1; cot.weightx = .58; cot.insets = new Insets(0,0,0,0);
        chiTiet.add(daChon, cot);
        them(noi, chiTiet, 0);
        chonRangDaKham.addActionListener(e -> {
            for (int fdi : rangCoChanDoan) if (nutRang.get(fdi).isEnabled()) nutRang.get(fdi).setSelected(true);
            capNhat();
        });
        boChon.addActionListener(e -> {
            nutRang.values().forEach(b -> b.setSelected(false));
            rangDangXem = 0;
            capNhat();
        });
        if (cu != null) nutRang.forEach((n,b) -> b.setSelected(cu.getRang().contains(n)));

        var than = new JPanel(new BorderLayout());
        than.setOpaque(false);
        than.add(noi, BorderLayout.NORTH);
        var cuon = new JScrollPane(than, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.setBorder(null);
        cuon.getViewport().setBackground(NEN);
        cuon.getVerticalScrollBar().setUnitIncrement(20);
        add(cuon);
        var chan = new JPanel(new BorderLayout(10, 6));
        chan.setOpaque(false);
        chan.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,VIEN),
                BorderFactory.createEmptyBorder(10,0,0,0)));
        var tong = GiaoDienChung.doc();
        tong.add(demSoLuong);
        tong.add(tien);
        chan.add(bao, BorderLayout.NORTH);
        bao.setVisible(false);
        bao.addPropertyChangeListener("text", e -> bao.setVisible(!bao.getText().isBlank()));
        chan.add(tong, BorderLayout.WEST);
        mauNhap(ghiChu);
        ghiChu.putClientProperty("JTextField.placeholderText", "Ghi chú dịch vụ (tùy chọn)");
        ghiChu.getAccessibleContext().setAccessibleName("Ghi chú dịch vụ");
        var nhap = new JPanel(new BorderLayout());
        nhap.setOpaque(false);
        nhap.add(ghiChu);
        chan.add(nhap);
        chan.add(hang(dong, luu), BorderLayout.EAST);
        add(chan, BorderLayout.SOUTH);

        dichVu.addActionListener(e -> {
            if (dangDien) return;
            nutRang.values().forEach(b -> b.setSelected(false));
            rangDangXem = 0;
            ham.setSelectedIndex(0);
            soLuong.setValue(1);
            chonPhuongAn();
            dienPhamVi(true);
        });
        nhomDichVu.addActionListener(e->locNhom());
        phuongAn.addActionListener(e -> dienPhamVi(phamViDangChon() != null));
        soLuong.addChangeListener(e -> capNhat());
        ham.addActionListener(e -> capNhat());
        chonPhuongAn();
        dienPhamVi(false);
    }

    private void locNhom(){
        var dangChon=(DichVu)dichVu.getSelectedItem();
        int nhom=nhomDichVu.getSelectedIndex();
        dangDien=true;
        try{
            dichVu.removeAllItems();
            danhMuc.stream().filter(d->nhom==0||d.laChinhNha()==(nhom==1)).forEach(dichVu::addItem);
            dichVu.setSelectedItem(dangChon!=null&&(nhom==0||dangChon.laChinhNha()==(nhom==1))?dangChon:null);
        }finally{dangDien=false;}
        if(dichVu.getSelectedItem()==null){nutRang.values().forEach(b->b.setSelected(false));rangDangXem=0;}
        chonPhuongAn();
        dienPhamVi(true);
    }

    private void chonPhuongAn(){
        if(dongCu!=null)return;
        var dv=(DichVu)dichVu.getSelectedItem();
        var cu=(PhuongAn)phuongAn.getSelectedItem();
        var luaChon=new java.util.ArrayList<PhuongAn>();
        if(dv!=null&&dv.laChinhNha()){
            if(coDot&&duKien.containsKey(dv.getMaDV()))luaChon.add(PhuongAn.BUOI_HIEN_TAI);
            luaChon.add(PhuongAn.TAO_MOI);
            luaChon.add(PhuongAn.PHAC_DO_CO_SAN);
        }else{
            luaChon.add(coDot?PhuongAn.TINH_RIENG:PhuongAn.LUOT_NAY);
            if(coDot)luaChon.add(PhuongAn.BUOI_HIEN_TAI);
            else{
                luaChon.add(PhuongAn.TAO_MOI);
                luaChon.add(PhuongAn.PHAC_DO_CO_SAN);
            }
        }
        dangDien=true;
        try{
            phuongAn.setModel(new DefaultComboBoxModel<>(luaChon.toArray(PhuongAn[]::new)));
            phuongAn.setSelectedItem(luaChon.contains(cu)?cu:luaChon.getFirst());
        }finally{dangDien=false;}
    }

    void dienTheoPhacDo(List<KhamBenhBUS.PhamViDot> ds) {
        var dangChon = dichVu.getSelectedItem();
        dangDien = true;
        try {
            for (var p : ds) {
                var r = p.baoGia();
                duKien.put(r.maDV(), p);
                boolean co = false;
                for (int i = 0; i < dichVu.getItemCount(); i++)
                    if (dichVu.getItemAt(i).getMaDV().equals(r.maDV())) co = true;
                if (co) continue;
                var dv = new DichVu(r.maDV(), r.ten(), r.donVi(), r.donGia(), 1, "", true);
                dv.setPhamVi(r.phamVi());
                dichVu.addItem(dv);
                if(danhMuc.stream().noneMatch(x->x.getMaDV().equals(dv.getMaDV())))danhMuc.add(dv);
            }
            dichVu.setSelectedItem(dangChon);
        } finally { dangDien = false; }
        chonPhuongAn();
        dienPhamVi(true);
    }

    private KhamBenhBUS.PhamViDot phamViDangChon() {
        var dv = (DichVu) dichVu.getSelectedItem();
        return dv == null || !thuocDotHienTai() ? null : duKien.get(dv.getMaDV());
    }

    boolean taoPhacDoMoi() { return phuongAn.getSelectedItem() == PhuongAn.TAO_MOI; }
    boolean chonPhacDoHienCo() { return phuongAn.getSelectedItem() == PhuongAn.PHAC_DO_CO_SAN; }
    boolean boSungPhacDo() { return dongCu == null && thuocDotHienTai() && dichVu.getSelectedItem() != null && phamViDangChon() == null; }
    private boolean thuocDotHienTai() { return phuongAn.getSelectedItem() == PhuongAn.BUOI_HIEN_TAI; }

    void chonDichVu(String ma) {
        for (int i = 0; i < dichVu.getItemCount(); i++) {
            if (dichVu.getItemAt(i).getMaDV().equals(ma)) {
                dichVu.setSelectedIndex(i);
                return;
            }
        }
    }

    void napLuaChon(KhamBenhBUS.DichVuThucTe duLieu) {
        dangDien = true;
        try {
            chonDichVu(duLieu.maDV());
            phuongAn.setSelectedItem(PhuongAn.BUOI_HIEN_TAI);
            soLuong.setValue(duLieu.soLuong());
            ghiChu.setText(duLieu.ghiChu());
            ham.setSelectedItem(duLieu.phamViHam() == null ? "Chọn phạm vi" : duLieu.phamViHam());
            nutRang.forEach((n,b) -> b.setSelected(duLieu.rang().contains(n)));
            duLieu.ghiNhan().forEach(r -> banNhapRang.put(r.soRangFDI(),
                    new BanNhapRang(r.tinhTrang(),Objects.toString(r.ghiChu(),""))));
        } finally { dangDien = false; }
        dienPhamVi(false);
    }

    DongBaoGiaDieuTri duKienPhacDo(KhamBenhBUS.DichVuThucTe input) {
        return BaoGiaPhacDoPanel.dongGia((DichVu) dichVu.getSelectedItem(), input.rang(), input.phamViHam(),
                input.soLuong(), null, "");
    }

    private void dienPhamVi(boolean napMacDinh) {
        if (dangDien) return;
        var p = phamViDangChon();
        dangDien = true;
        try {
            var d=(DichVu)dichVu.getSelectedItem();
            String hamGoi=(p!=null?p.baoGia().phamVi():d==null?DichVu.PhamVi.KHONG:d.getPhamVi()).hamCoDinh();
            nutRang.forEach((n,b)-> {
                b.setEnabled(hamGoi==null&&(p==null||p.baoGia().rang().contains(n)));
                if(hamGoi!=null)b.setSelected("Hai hàm".equals(hamGoi)
                        ||"Hàm trên".equals(hamGoi)&&n<30||"Hàm dưới".equals(hamGoi)&&n>=30);
            });
            ham.setEnabled(p == null && hamGoi==null);
            if (p != null) {
                if (napMacDinh && dongCu == null) {
                    nutRang.forEach((n,b) -> b.setSelected(p.rangConLai().contains(n)));
                    soLuong.setValue(p.soLuongConLai());
                    rangDangXem = 0;
                }
                ham.setSelectedItem(p.baoGia().ham() == null ? "Chọn phạm vi" : p.baoGia().ham());
            }
        } finally { dangDien = false; }
        capNhat();
    }

    private JPanel hangRang(int[] ds) {
        var grid = new JPanel(new GridLayout(1,16,3,0));
        grid.setOpaque(false);
        for (int n : ds) {
            var b = new NutRang(n, CHU);
            var r = hienTai.getOrDefault(n, truoc.get(n));
            b.setToolTipText("Răng " + n + (r == null ? " · Chưa ghi nhận" : " · " + r.tinhTrang()));
            BoChonPhamViRang.toMau(b, r != null);
            b.addActionListener(e -> {
                rangDangXem = b.isSelected() ? n : 0;
                capNhat();
            });
            nutRang.put(n, b);
            grid.add(b);
        }
        return grid;
    }

    private Set<Integer> rangChon() {
        var ds = new TreeSet<Integer>();
        nutRang.forEach((n,b) -> { if (b.isSelected()) ds.add(n); });
        return ds;
    }

    private BigDecimal giaRang(DichVu d, KhamBenhBUS.PhamViDot p, int rang) {
        if (p != null) return p.baoGia().giaRang().getOrDefault(rang, p.baoGia().donGia());
        var nhom = NhomRang.theoFDI(rang);
        if (cungDichVu(d) && (dongCu.getNhomRangApDung() == null || nhom == dongCu.getNhomRangApDung()))
            return dongCu.getDonGiaApDung();
        return d.isGiaTheoNhomRang() ? d.getGiaNhom().get(nhom) : d.getDonGia();
    }

    private boolean cungDichVu(DichVu d) {
        return dongCu != null && dongCu.getDichVu().getMaDV().equals(d.getMaDV());
    }

    private void capNhat() {
        if (dangDien) return;
        var d = (DichVu) dichVu.getSelectedItem();
        var p = phamViDangChon();
        var pv = p != null ? p.baoGia().phamVi() : d == null ? DichVu.PhamVi.KHONG : d.getPhamVi();
        boolean tinhTheoRang = p != null ? p.baoGia().tinhTheoRang() : d != null && d.tinhTheoRang();
        boolean canRang = tinhTheoRang || pv == DichVu.PhamVi.RANG;
        String phamViGoi=pv.hamCoDinh();
        boolean motLan = phamViGoi!=null || d != null && d.isMotLanCoDinh()
                && (p == null || p.baoGia().ham() == null && p.baoGia().soLuong() == 1)
                && (dongCu == null || dongCu.getPhamViHam() == null && dongCu.getSoLuong() == 1);
        var rang = phamViGoi==null?rangChon():Set.<Integer>of();
        int so = tinhTheoRang ? rang.size() : motLan ? 1 : (int) soLuong.getValue();
        dangDien = true;
        try {
            if ((motLan || tinhTheoRang) && !soLuong.getValue().equals(so)) soLuong.setValue(so);
        } finally { dangDien = false; }

        tieuDeSoDo.setText(phamViGoi==null?"Chọn răng điều trị":"Phạm vi điều trị");
        moTaGoi.setVisible(phamViGoi!=null);
        moTaGoi.setText(phamViGoi==null?" ":"Phạm vi gói · "+pv+" · 1 gói");
        soDo.setVisible(canRang||phamViGoi!=null);
        chiTiet.setVisible(canRang);
        vungHam.setVisible(pv == DichVu.PhamVi.HAM || pv == DichVu.PhamVi.HAM_TUY_CHON);
        oSoLuong.setVisible(d != null && !motLan && !tinhTheoRang);
        chonRangDaKham.setVisible(canRang && dongCu == null && p == null && !rangCoChanDoan.isEmpty());
        demSoLuong.setText(d == null ? " " : "Số lượng · " + so + " " + (tinhTheoRang ? "răng" : p == null ? d.getDonViTinh() : p.baoGia().donVi()));
        if (dongCu == null) luu.setText(taoPhacDoMoi() ? "Tạo phác đồ" :
                chonPhacDoHienCo() ? "Chọn phác đồ hiện có" : boSungPhacDo() ? "Bổ sung vào phác đồ" :
                thuocDotHienTai() ? "Ghi vào buổi hiện tại" : "Thêm dịch vụ");

        BigDecimal gia = d == null ? null : p != null ? p.baoGia().donGia() :
                cungDichVu(d) ? dongCu.getDonGiaApDung() : d.getDonGia();
        Map<Integer, BigDecimal> giaTheoRang = new LinkedHashMap<>();
        if (canRang) {
            for (int n : rang) giaTheoRang.put(n, tinhTheoRang ? giaRang(d,p,n) : gia);
            hienChiTietRang(rang, giaTheoRang, tinhTheoRang);
        }
        boolean thieuGia = tinhTheoRang
                ? giaTheoRang.values().stream().anyMatch(g -> g == null || g.signum() <= 0)
                : gia == null || gia.signum() <= 0;
        boolean theoDoiMienPhi = !tinhTheoRang && gia != null && gia.signum() == 0
                && (d.isTheoDoiTrongPhacDo() || p != null);
        String thanhTien = " ";
        if (d != null) {
            if (theoDoiMienPhi) thanhTien = "Đã bao gồm trong phác đồ";
            else if (thieuGia) thanhTien = "Chưa có đơn giá";
            else if (canRang && rang.isEmpty()) thanhTien = "Chọn răng để xem giá";
            else {
                BigDecimal tong = tinhTheoRang ? giaTheoRang.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                        : gia.multiply(BigDecimal.valueOf(so));
                thanhTien = (p == null ? "" : "Trong phác đồ · ") + ThoiGian.tien(tong);
            }
        }
        tien.setText(thanhTien);
        boolean giaHopLe = taoPhacDoMoi() || chonPhacDoHienCo() || !thieuGia || theoDoiMienPhi && thuocDotHienTai();
        luu.setEnabled(d != null && (!canRang || !rang.isEmpty()) && so > 0 && giaHopLe
                && (pv != DichVu.PhamVi.HAM || ham.getSelectedIndex() > 0)
                && (!thuocDotHienTai() || boSungPhacDo() || p != null && p.baoGia().rang().containsAll(rang)));
        revalidate();
        repaint();
    }

    private void hienChiTietRang(Set<Integer> rang, Map<Integer, BigDecimal> giaTheoRang, boolean tinhTheoRang) {
        int n = rang.size();
        demRang.setText(n + " răng đã chọn");
        tieuDeRangChon.setText("Đã chọn · " + n + " răng");
        boChon.setEnabled(n > 0);
        thongTinRang.removeAll();
        danhSachRang.removeAll();
        if (!rang.contains(rangDangXem)) rangDangXem = rang.stream().findFirst().orElse(0);
        if (n == 0) {
            them(thongTinRang, nhan("Chi tiết răng", 15, true, CHU), 6);
            them(thongTinRang, nhan("Chọn răng trên sơ đồ để xem.", 13, false, PHU), 0);
            them(danhSachRang, nhan("Chưa chọn răng điều trị.", 13, false, PHU), 0);
            return;
        }
        int fdi = rangDangXem;
        them(thongTinRang, nhan("Răng " + fdi, 15, true, CHU), 5);
        them(thongTinRang, nhan(NhomRang.theoFDI(fdi).toString(), 13, false, PHU), 6);
        var lichSu = truoc.get(fdi);
        if (lichSu != null)
            them(thongTinRang, nhan("Lần trước · " + lichSu.tinhTrang(), 12, false, PHU), 8);
        napBanNhapRang(fdi);
        them(thongTinRang, oNhap("Tình trạng răng", tinhTrangRang), 8);
        them(thongTinRang, oNhap("Ghi chú răng", ghiChuRang), 8);
        them(thongTinRang, haiDau(nhan("Đơn giá", 13, false, PHU), nhan(gia(giaTheoRang.get(fdi)), 14, true, CHU)), 0);
        for (int ma : rang) {
            var chon = nut(ma + "   " + NhomRang.theoFDI(ma), false);
            chon.setHorizontalAlignment(SwingConstants.LEFT);
            GiaoDienChung.nutCheDo(chon, ma == fdi);
            chon.addActionListener(e -> { rangDangXem = ma; capNhat(); });
            var bo = nutDong();
            bo.setToolTipText("Bỏ răng " + ma);
            bo.getAccessibleContext().setAccessibleName("Bỏ răng " + ma);
            bo.addActionListener(e -> { nutRang.get(ma).setSelected(false); capNhat(); });
            var soTien = nhan(tinhTheoRang ? gia(giaTheoRang.get(ma)) : "", 13, true, CHU);
            them(danhSachRang, haiDau(chon, hang(soTien, bo)), 4);
        }
    }

    private void napBanNhapRang(int fdi) {
        var nhap = banNhapRang.get(fdi);
        var cu = hienTai.get(fdi);
        String tinhTrang = nhap != null ? nhap.tinhTrang() : cu == null ? null : cu.tinhTrang();
        dangNapRang = true;
        try {
            tinhTrangRang.setSelectedIndex(0);
            if (tinhTrang != null) tinhTrangRang.setSelectedItem(tinhTrang);
            ghiChuRang.setText(nhap != null ? nhap.ghiChu() : cu == null ? "" : cu.ghiChu());
        } finally { dangNapRang = false; }
    }

    private void capNhatBanNhapRang() {
        if (dangNapRang || rangDangXem == 0) return;
        String tinhTrang = tinhTrangRang.getSelectedIndex() > 0 ? (String) tinhTrangRang.getSelectedItem() : null;
        banNhapRang.put(rangDangXem,new BanNhapRang(tinhTrang,ghiChuRang.getText()));
    }

    private List<TinhTrangRang> ghiNhan(Set<Integer> rang) {
        var kq = new ArrayList<TinhTrangRang>();
        for (int fdi : rang) {
            var nhap = banNhapRang.get(fdi);
            if (nhap == null) continue;
            String ghiChu = nhap.ghiChu().strip();
            if (nhap.tinhTrang() == null) {
                if (!ghiChu.isEmpty()) throw new IllegalArgumentException("Chọn tình trạng cho răng " + fdi + ".");
                continue;
            }
            var cu = hienTai.get(fdi);
            if (cu != null && Objects.equals(cu.tinhTrang(),nhap.tinhTrang())
                    && Objects.toString(cu.ghiChu(),"").strip().equals(ghiChu)) continue;
            kq.add(new TinhTrangRang(fdi,cu == null ? null : cu.matRang(),nhap.tinhTrang(),
                    cu == null ? "Ghi nhận" : cu.giaiDoan(),ghiChu));
        }
        if (!kq.isEmpty()) SoDoRangBUS.kiemTra(kq);
        return kq;
    }

    private static String gia(BigDecimal gia) { return gia == null ? "Chưa có giá" : ThoiGian.tien(gia); }

    void vuaNoiDung(JDialog d) {
        Runnable suaCo = () -> {
            var manHinh = d.getGraphicsConfiguration();
            Rectangle vung = manHinh.getBounds();
            Insets le = Toolkit.getDefaultToolkit().getScreenInsets(manHinh);
            int cao = chiTiet.isVisible()?665:soDo.isVisible()?390:
                    Math.max(235,d.getContentPane().getPreferredSize().height+12);
            d.setSize(Math.min(830, vung.width - le.left - le.right - 32),
                    Math.min(cao, vung.height - le.top - le.bottom - 32));
            d.setLocationRelativeTo(d.getOwner());
        };
        suaCo.run();
        dichVu.addActionListener(e -> SwingUtilities.invokeLater(suaCo));
    }

    KhamBenhBUS.DichVuThucTe dichVu() {
        var dv = (DichVu) dichVu.getSelectedItem();
        if (dv == null) throw new IllegalArgumentException("Chọn dịch vụ.");
        try { soLuong.commitEdit(); }
        catch (java.text.ParseException e) { throw new IllegalArgumentException("Số lượng không hợp lệ."); }
        if (!luu.isEnabled()) throw new IllegalArgumentException("Kiểm tra phạm vi, số lượng và giá dịch vụ.");
        var p=phamViDangChon();
        String hamCoDinh=(p==null?dv.getPhamVi():p.baoGia().phamVi()).hamCoDinh();
        Set<Integer> rang = soDo.isVisible()&&hamCoDinh==null ? rangChon() : Set.of();
        return new KhamBenhBUS.DichVuThucTe(dongCu == null ? null : dongCu.getMaCTPK(), dv.getMaDV(),
                (int) soLuong.getValue(), ghiChu.getText().trim(), rang,
                hamCoDinh!=null?hamCoDinh:ham.getSelectedIndex()==0?null:(String)ham.getSelectedItem(), thuocDotHienTai(), ghiNhan(rang));
    }

    JLabel baoLoi() { return bao; }

    void khiLuu(Runnable ghi, Runnable huy) {
        luu.addActionListener(e -> ghi.run());
        dong.addActionListener(e -> huy.run());
    }

    private static JPanel oNhap(String ten, JComponent o) {
        var p = new JPanel(new BorderLayout(0,5));
        p.setOpaque(false);
        var nhan = nhan(ten, 13, true, PHU);
        nhan.setLabelFor(o);
        p.add(nhan, BorderLayout.NORTH);
        p.add(o);
        if (o instanceof JSpinner s && s.getEditor() instanceof JSpinner.DefaultEditor editor) {
            s.setBackground(Color.WHITE);
            s.putClientProperty("FlatLaf.style", "buttonBackground:#FFFFFF; buttonArrowColor:#64748B; padding:5,8,5,8");
            editor.getTextField().setForeground(CHU);
            editor.getTextField().setCaretColor(CHU);
        }
        return p;
    }

    private static void mauCombo(JComboBox<?> o) {
        o.putClientProperty("FlatLaf.style", "arc:10; disabledBackground:#F1F5F9; disabledForeground:#64748B; "
                + "buttonSeparatorWidth:0; padding:7,9,7,9");
        o.setForeground(CHU);
        o.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(list, v == null ? "Chọn dịch vụ" : v, i,s,f);
                setForeground(v == null || !o.isEnabled() ? PHU : CHU);
                return this;
            }
        });
    }

    private static void mauNhap(JTextField o) {
        o.setForeground(CHU);
        o.setCaretColor(CHU);
        o.putClientProperty("FlatLaf.style", "margin:7,10,7,10; placeholderForeground:#64748B");
    }

    static JButton nutDong() {
        var b = nut("×", false);
        var kichThuoc = b.getUI().getPreferredSize(b);
        kichThuoc.width += 4;
        b.setPreferredSize(kichThuoc);
        b.setMinimumSize(kichThuoc);
        return b;
    }

    private static JLabel nhan(String s, int co, boolean dam, Color mau) {
        var l = GiaoDienChung.chu(s,co,dam);
        l.setForeground(mau);
        return l;
    }

    private static JLabel chuGiai(String s, Color mau) {
        var l = nhan(s,12,false,PHU);
        l.setIcon(new Icon() {
            @Override public int getIconWidth() { return 10; }
            @Override public int getIconHeight() { return 10; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(mau);
                g.fillOval(x,y,9,9);
            }
        });
        return l;
    }

    private static JPanel the() {
        var p = PhongCachLichHen.card();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        return p;
    }

    private static void them(JPanel p,JComponent c,int cach) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(c);
        if (cach > 0) p.add(Box.createVerticalStrut(cach));
    }

    private static JPanel haiDau(Component trai,Component phai) {
        var p = new JPanel(new BorderLayout(8,0));
        p.setOpaque(false);
        p.add(trai, BorderLayout.CENTER);
        p.add(phai, BorderLayout.EAST);
        return p;
    }

    private static JPanel hang(Component... ds) {
        var p = new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));
        p.setOpaque(false);
        for (var c : ds) p.add(c);
        return p;
    }
}
