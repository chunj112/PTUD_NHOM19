package iuh.se.nhom19.gui;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.dao.DotDieuTriDAO;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.BuoiDieuTri;
import iuh.se.nhom19.entity.record.DeXuatTaiKham;
import iuh.se.nhom19.entity.record.TinhTrangRang;
import iuh.se.nhom19.utils.*;

/** Một phiên khám giữ bản nhập khi mở hồ sơ, sơ đồ răng và màn rà soát. */
public class KhamBenhGUI extends JPanel {
    private final PhienDangNhap phien;
    private final String maPhieu;
    private final Runnable veDanhSach;
    private final KhamBenhBUS bus;
    private final SoDoRangBUS rangBUS;
    private final DeXuatTaiKhamBUS deXuatBUS;
    private final DateTimeFormatter ngay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final JPanel noiDung = new JPanel(new BorderLayout());
    private final JLabel tieuDeTrang = GiaoDienChung.chu("Khám hiện tại", 25, true);
    private final JLabel ten = GiaoDienChung.chu("Đang tải phiếu khám", 21, true);
    private final JLabel dinhDanh = GiaoDienChung.chu(" ", 13, false);
    private final JLabel canhBao = GiaoDienChung.chu(" ", 13, true);
    private final JLabel thongBao = GiaoDienChung.chu(" ", 12, false);
    private final JLabel thongTinDot = GiaoDienChung.chu(" ", 13, false);
    private final JLabel phacDoCho=GiaoDienChung.chu(" ",13,false);
    private final JTextArea lamSan = vanBan(2), nhapTay = vanBan(2), ghiChu = vanBan(2), chanDoan = vanBan(3);
    private final JButton ve = PhongCachLichHen.nut("Danh sách chờ", false);
    private final JButton hoSoNut = PhongCachLichHen.nut("Hồ sơ bệnh án", false);
    private final JButton lichSuNut = PhongCachLichHen.nut("Lịch sử khám", false);
    private final JButton phacDoNut = PhongCachLichHen.nut("Phác đồ điều trị", false);
    private final JButton luuNhap = PhongCachLichHen.nut("Lưu nháp", false);
    private final JButton tiep = PhongCachLichHen.nut("Kiểm tra & hoàn tất", true);
    private final JButton quayLai = PhongCachLichHen.nut("Quay lại chỉnh sửa", false);
    private final JButton hoanTat = PhongCachLichHen.nut("Hoàn tất khám", true);
    private final JButton kiemTraCa = PhongCachLichHen.nut("Kiểm tra lại ca làm", false);
    private final JPanel nutCuoi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final DefaultTableModel dichVuModel = model("Dịch vụ", "Răng / Phạm vi", "SL", "Đơn giá", "Tạm tính");
    private final JTable dichVuBang = new JTable(dichVuModel);
    private final DefaultTableModel dichVuGoiModel = model("Dịch vụ", "Răng / Phạm vi", "SL", "Nguồn phí");
    private final JTable dichVuGoiBang = new JTable(dichVuGoiModel);
    private final JLabel tongDichVu = GiaoDienChung.chu(" ", 17, true);
    private final JLabel chiPhiLuot=GiaoDienChung.chu(" ",13,false);
    private final JPanel dichVuHen=GiaoDienChung.doc();
    private final JLabel dichVuTrong = GiaoDienChung.chu("Chưa có dịch vụ khám lẻ.", 13, false);
    private final JScrollPane cuonDichVu=PhongCachLichHen.cuonBang(dichVuBang);
    private final JScrollPane cuonDichVuGoi=PhongCachLichHen.cuonBang(dichVuGoiBang);
    private final JPanel trangKham;
    private PhieuKham phieu;
    private HoSoBenhAn hoSo;
    private List<PhieuKham> lichSu = List.of();
    private List<DichVu> danhMuc = List.of();
    private List<TinhTrangRang> rang = List.of(), rangLichSu = List.of();
    private List<DeXuatTaiKham> deXuat = List.of();
    private List<KeHoachDieuTri> cacPhacDo = List.of();
    private List<List<ChiTietPhieuKham>> cacDongHienThi = List.of();
    private List<List<ChiTietPhieuKham>> cacDongTrongGoi = List.of();
    private DotDieuTriDAO.LienKet dot;
    private KhamBenhBUS.BanNhap banDaLuu;
    private boolean suaDuoc, danhDauDot;
    private JDialog cuaSoPhu;

    public KhamBenhGUI(PhienDangNhap phien, String maPhieu, Runnable veDanhSach) {
        this(phien,maPhieu,veDanhSach,new KhamBenhBUS(phien),new SoDoRangBUS(phien),new DeXuatTaiKhamBUS(phien));
    }

    KhamBenhGUI(PhienDangNhap phien,String maPhieu,Runnable veDanhSach,KhamBenhBUS bus,SoDoRangBUS rangBUS,
            DeXuatTaiKhamBUS deXuatBUS) {
        this.phien = phien;
        this.maPhieu = maPhieu;
        this.veDanhSach = veDanhSach;
        this.bus=bus;this.rangBUS=rangBUS;this.deXuatBUS=deXuatBUS;
        setLayout(new BorderLayout(0, 10));
        setBackground(GiaoDienChung.NEN);
        setBorder(BorderFactory.createEmptyBorder(18, 24, 14, 24));
        JPanel dau = GiaoDienChung.doc();
        JPanel tieuDe = new JPanel(new BorderLayout());
        tieuDe.setOpaque(false);
        tieuDe.add(tieuDeTrang, BorderLayout.WEST);
        tieuDe.add(ve, BorderLayout.EAST);
        GiaoDienChung.them(dau, tieuDe);
        JPanel the = PhongCachLichHen.card();
        JPanel benhNhan = GiaoDienChung.doc();
        GiaoDienChung.them(benhNhan,ten);
        GiaoDienChung.them(benhNhan,dinhDanh);
        GiaoDienChung.them(benhNhan,canhBao);
        canhBao.setForeground(GiaoDienChung.VANG);
        the.add(benhNhan, BorderLayout.CENTER);
        the.add(GiaoDienChung.hang(hoSoNut,lichSuNut), BorderLayout.EAST);
        GiaoDienChung.them(dau,the);
        add(dau, BorderLayout.NORTH);
        add(noiDung, BorderLayout.CENTER);
        JPanel chan = new JPanel(new BorderLayout(12,0));
        chan.setOpaque(false);
        chan.add(thongBao, BorderLayout.CENTER);
        nutCuoi.setOpaque(false);
        chan.add(nutCuoi,BorderLayout.EAST);
        add(chan,BorderLayout.SOUTH);

        trangKham = taoTrangKham();
        ve.addActionListener(e->{ if (coTheRoiTrang()) veDanhSach.run(); });
        hoSoNut.addActionListener(e->moHoSo());
        lichSuNut.addActionListener(e->moLichSu());
        phacDoNut.addActionListener(e->moPhacDo());
        luuNhap.addActionListener(e->luuBanNhap());
        tiep.addActionListener(e->kiemTra());
        kiemTraCa.addActionListener(e->tai());
        quayLai.addActionListener(e->hienKham());
        chanDoan.setEditable(false);
        nhapTay.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { capNhatChanDoan(); }
            @Override public void removeUpdate(DocumentEvent e) { capNhatChanDoan(); }
            @Override public void changedUpdate(DocumentEvent e) { capNhatChanDoan(); }
        });
        hoSoNut.setEnabled(false);
        lichSuNut.setEnabled(false);
        SwingUtilities.invokeLater(this::tai);
    }

    private JPanel taoTrangKham() {
        JPanel trai = GiaoDienChung.doc();
        JPanel lamSang = the("Khám và chẩn đoán", trai);
        JButton ghiRang = PhongCachLichHen.nut("Ghi nhận răng", false);
        ((JPanel) lamSang.getComponent(0)).add(ghiRang, BorderLayout.EAST);
        ghiRang.addActionListener(e->moDichVu(List.of(),true));
        GiaoDienChung.them(trai,truong("Tình trạng lâm sàng",lamSan));
        GiaoDienChung.them(trai,truong("Chẩn đoán nhập tay",nhapTay));
        GiaoDienChung.them(trai,truong("Chẩn đoán tổng hợp từ bản nhập và sơ đồ",chanDoan));
        GiaoDienChung.them(trai,truong("Ghi chú",ghiChu));

        PhongCachLichHen.bang(dichVuBang,false);
        dichVuBang.setRowHeight(36);
        dichVuBang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] rong={156,128,42,93,96};
        for(int i=0;i<rong.length;i++) dichVuBang.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        JPanel danhSach = GiaoDienChung.doc();
        JPanel dichVu = the("Dịch vụ khám lẻ",danhSach);
        JButton them=PhongCachLichHen.nut("Thêm dịch vụ",true),sua=PhongCachLichHen.nut("Sửa dịch vụ",false),
                bo=PhongCachLichHen.nut("Bỏ dịch vụ",false);
        GiaoDienChung.nutNguyHiem(bo);
        ((JPanel)dichVu.getComponent(0)).add(them,BorderLayout.EAST);
        GiaoDienChung.them(danhSach,cuonDichVu);
        GiaoDienChung.them(danhSach,dichVuTrong);
        var themThaoTac=PhongCachLichHen.nut("⋯",false);
        themThaoTac.setToolTipText("Thao tác dịch vụ");
        themThaoTac.getAccessibleContext().setAccessibleName("Thao tác dịch vụ");
        var menu=new JPopupMenu();
        var chuyen=new JMenuItem("Chuyển sang phác đồ");
        chuyen.addActionListener(e->{var ds=dongDichVu();if(!ds.isEmpty())moDichVu(ds,false,true,null);});
        menu.add(chuyen);
        themThaoTac.setComponentPopupMenu(menu);
        themThaoTac.addActionListener(e->menu.show(themThaoTac,0,themThaoTac.getHeight()));
        GiaoDienChung.them(danhSach,GiaoDienChung.hang(sua,bo,themThaoTac));
        GiaoDienChung.them(danhSach,tongDichVu);
        them.addActionListener(e->moDichVu(List.of(),false));
        sua.setEnabled(false);bo.setEnabled(false);themThaoTac.setEnabled(false);
        Runnable capNhatNut=()->{
            var ds=dongDichVu();
            var d=ds.isEmpty()?null:ds.getFirst();
            boolean coTheSua=suaDuoc&&d!=null&&(d.getMaKHDTBaoGom()==null||d.getMaDotBaoGom()!=null);
            sua.setEnabled(coTheSua);bo.setEnabled(coTheSua);
            themThaoTac.setEnabled(coTheSua&&d.getMaKHDTBaoGom()==null);
        };
        chonDichVu(dichVuBang,dichVuGoiBang,capNhatNut);
        chonDichVu(dichVuGoiBang,dichVuBang,capNhatNut);
        sua.addActionListener(e->{
            var d=dongDichVu();
            if(!d.isEmpty())moDichVu(d,false);
        });
        bo.addActionListener(e->{
            var d=dongDichVu();
            if(d.isEmpty() || !xacNhan(this,"Bỏ dịch vụ? Ghi nhận tình trạng răng vẫn được giữ.")) return;
            var cacMa=d.stream().map(ChiTietPhieuKham::getMaCTPK).collect(java.util.stream.Collectors.toSet());
            TacVuGUI.chay(this,thongBao,()->bus.xoaDichVu(maPhieu,d.getFirst().getMaCTPK(),cacMa),ds->{
                phieu.setDanhSachDichVu(ds); dienDichVu(); bao("Đã bỏ dịch vụ.");
            });
        });

        JPanel phai = GiaoDienChung.doc();
        GiaoDienChung.them(phai,dichVu);
        JPanel dotPanel = GiaoDienChung.doc();
        JPanel dotCard = the("Phác đồ điều trị",dotPanel);
        ((JPanel)dotCard.getComponent(0)).add(phacDoNut,BorderLayout.EAST);
        GiaoDienChung.them(dotPanel,thongTinDot);
        GiaoDienChung.them(dotPanel,phacDoCho);
        PhongCachLichHen.bang(dichVuGoiBang,false);
        dichVuGoiBang.setRowHeight(36);
        dichVuGoiBang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        GiaoDienChung.them(dotPanel,cuonDichVuGoi);
        GiaoDienChung.them(dotPanel,chiPhiLuot);
        GiaoDienChung.them(phai,dotCard);
        GiaoDienChung.them(phai,the("Dịch vụ dự kiến từ lịch hẹn",dichVuHen));
        JPanel haiCot=new JPanel(new GridLayout(1,2,14,0));
        haiCot.setOpaque(false);
        JPanel a=new JPanel(new BorderLayout()); a.setOpaque(false); a.add(lamSang,BorderLayout.NORTH);
        haiCot.add(a); haiCot.add(phai);
        return haiCot;
    }

    private static void chonDichVu(JTable bang,JTable conLai,Runnable capNhat){
        bang.getSelectionModel().addListSelectionListener(e->{
            if(e.getValueIsAdjusting())return;
            if(bang.getSelectedRow()>=0)conLai.clearSelection();
            capNhat.run();
        });
    }

    private void tai() {
        record DuLieu(PhieuKham p,HoSoBenhAn hs,List<DichVu> dm,List<DichVuLichHen> dk,List<PhieuKham> ls,
                List<TinhTrangRang> r,List<TinhTrangRang> rl,DotDieuTriDAO.LienKet dot,boolean sua,List<DeXuatTaiKham> dx,
                List<KeHoachDieuTri> cacPhacDo) { }
        TacVuGUI.chay(this,thongBao,()->new DuLieu(bus.layPhieu(maPhieu),bus.layHoSo(maPhieu),
                bus.layDichVuDangApDung(),bus.layDangKy(maPhieu),bus.layLichSu(maPhieu,LocalDate.of(1900,1,1),ThoiGian.homNay()),
                rangBUS.lay(maPhieu,maPhieu),bus.layRangLichSu(maPhieu),bus.dotCuaLuot(maPhieu),
                bus.coTheSuaTienSu(maPhieu),deXuatCuaLuot(),bus.layPhacDo(maPhieu)), d->{
            phieu=d.p(); hoSo=d.hs(); danhMuc=d.dm(); lichSu=d.ls(); rang=d.r(); rangLichSu=d.rl(); dot=d.dot();
            suaDuoc=d.sua(); deXuat=d.dx();
            cacPhacDo=d.cacPhacDo();
            lamSan.setText(phieu.getTinhTrangLamSan());
            nhapTay.setText(phieu.getChanDoanNhapTay()==null?phieu.getChanDoan():phieu.getChanDoanNhapTay());
            ghiChu.setText(phieu.getGhiChu()); banDaLuu=banNhap();
            dienDichVuHen(d.dk());
            hoSoNut.setEnabled(true); lichSuNut.setEnabled(true);
            dienDaiBenhNhan();
            dienDichVu(); capNhatDot(); capNhatChanDoan();
            if (suaDuoc) {
                hienKham();
                if (phieu.getNgayKham().isBefore(ThoiGian.homNay()))
                    bao("Đang tiếp tục phiếu ngày " + phieu.getNgayKham().format(ngay) + " trong ca hiện tại.");
            } else {
                hienPhieuChiDoc();
                if (dangKham()) {
                    thongBao.setForeground(GiaoDienChung.VANG);
                    thongBao.setText("Phiếu đang khám chỉ có thể tiếp tục trong ca được phân công.");
                }
            }
        });
    }

    private void dienDaiBenhNhan() {
        ten.setText(phieu.getBenhNhan().getHoTen());
        dinhDanh.setText(phieu.getBenhNhan().getMaBN()+" · "+maPhieu+" · STT "
                +String.format("%03d",phieu.getSoThuTu())+" · "+phieu.getNgayKham().format(ngay)
                +" · "+phieu.getTrangThaiKham());
        String diUng=hoSo==null?null:hoSo.getTienSuDiUng(), benh=hoSo==null?null:hoSo.getTienSuBenh();
        String canhBaoThem=hoSo==null?null:hoSo.getGhiChuCanhBao();
        canhBao.setText(html("Dị ứng: "+tomTat(diUng)+"   ·   Bệnh nền / tiền sử: "+tomTat(benh)
                +(canhBaoThem==null||canhBaoThem.isBlank()?"":"   ·   "+tomTat(canhBaoThem))));
    }

    private void capNhatChanDoan() {
        chanDoan.setText(KhamBenhBUS.chanDoanTuRang(nhapTay.getText(),rang));
    }

    private void dienDichVu() {
        dichVuBang.clearSelection();dichVuGoiBang.clearSelection();
        dichVuModel.setRowCount(0);
        dichVuGoiModel.setRowCount(0);
        var daHienThi=new HashSet<String>();
        var cacDong=new ArrayList<List<ChiTietPhieuKham>>();
        var cacDongGoi=new ArrayList<List<ChiTietPhieuKham>>();
        for (var d:phieu.getDanhSachDichVu()) {
            if(daHienThi.contains(d.getMaCTPK()))continue;
            var nhom=phieu.getDanhSachDichVu().stream().filter(x->KhamBenhBUS.cungNhomDichVu(d,x)).toList();
            var rangDong=new TreeSet<Integer>();
            var thanhTien=BigDecimal.ZERO;
            int soLuong=0;
            for(var x:nhom){
                daHienThi.add(x.getMaCTPK());
                rangDong.addAll(x.getRang());
                thanhTien=thanhTien.add(x.tinhThanhTien());
                soLuong+=x.getSoLuong();
            }
            boolean trongGoi=d.getMaKHDTBaoGom()!=null;
            String phamVi=rangDong.isEmpty()?chu(d.getPhamViHam()):BoChonPhamViRang.dinhDang(rangDong);
            if(trongGoi){
                cacDongGoi.add(nhom);
                var k=cacPhacDo.stream().filter(x->d.getMaKHDTBaoGom().equals(x.getMaKHDT())).findFirst().orElse(null);
                String nguon=k==null?(d.getMaDotBaoGom()==null?"Đã chuyển sang phác đồ":"Đã bao gồm trong phác đồ")
                        :k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN||k.getTrangThai()==TrangThaiKeHoach.HOAN_THANH
                        ?"Đã bao gồm trong phác đồ":k.getTrangThai().toString();
                dichVuGoiModel.addRow(new Object[]{d.getTenDichVuKhiKham(),phamVi,soLuong,nguon});
            } else {
                cacDong.add(nhom);
                dichVuModel.addRow(new Object[]{d.getTenDichVuKhiKham(),phamVi,soLuong,
                        nhom.size()>1?"Theo nhóm răng":ThoiGian.tien(d.getDonGiaApDung()),ThoiGian.tien(thanhTien)});
            }
        }
        cacDongHienThi=List.copyOf(cacDong);
        cacDongTrongGoi=List.copyOf(cacDongGoi);
        dichVuTrong.setVisible(dichVuModel.getRowCount()==0);
        doiChieuCaoBang(cuonDichVu,dichVuBang);
        doiChieuCaoBang(cuonDichVuGoi,dichVuGoiBang);
        capNhatChiPhi();
    }

    private static void doiChieuCaoBang(JScrollPane cuon,JTable bang){
        int cao=bang.getTableHeader().getPreferredSize().height+Math.min(3,bang.getRowCount())*bang.getRowHeight()+2;
        cuon.setPreferredSize(new Dimension(0,cao));
        cuon.setMaximumSize(new Dimension(Integer.MAX_VALUE,cao));
        cuon.setVisible(bang.getRowCount()>0);
    }

    private List<ChiTietPhieuKham> dongDichVu() {
        int i=dichVuBang.getSelectedRow();
        if(i>=0&&i<cacDongHienThi.size())return cacDongHienThi.get(dichVuBang.convertRowIndexToModel(i));
        int j=dichVuGoiBang.getSelectedRow();
        return j>=0&&j<cacDongTrongGoi.size()?cacDongTrongGoi.get(dichVuGoiBang.convertRowIndexToModel(j)):List.of();
    }

    private void dienDichVuHen(List<DichVuLichHen> ds) {
        dichVuHen.removeAll();
        if(ds.isEmpty()){
            GiaoDienChung.them(dichVuHen,GiaoDienChung.chu("Chưa đăng ký dịch vụ.",13,false));
        } else {
            var chon=new JComboBox<>(ds.toArray(DichVuLichHen[]::new));
            var dung=PhongCachLichHen.nut("Dùng dịch vụ đã đăng ký",false);
            dung.setEnabled(suaDuoc);
            dung.addActionListener(e->{
                var dv=(DichVuLichHen)chon.getSelectedItem();
                if(dv!=null)moDichVu(List.of(),false,false,dv.getMaDV());
            });
            GiaoDienChung.them(dichVuHen,GiaoDienChung.hang(chon,dung));
        }
        dichVuHen.revalidate();dichVuHen.repaint();
    }

    private KeHoachDieuTri phacDoDangXem() {
        if(dot!=null)return cacPhacDo.stream().filter(k->k.getMaKHDT().equals(dot.maKHDT())).findFirst().orElse(null);
        return cacPhacDo.stream().filter(k->k.getTrangThai()!=TrangThaiKeHoach.DA_HUY)
                .min(Comparator.comparingInt(k->switch(k.getTrangThai()){
                    case DANG_THUC_HIEN -> 0;
                    case CHO_XAC_NHAN_CHI_PHI -> 1;
                    case NHAP -> 2;
                    default -> 3;
                })).orElse(null);
    }

    private void capNhatChiPhi(){
        if(phieu==null)return;
        var phi=phieu.getDanhSachDichVu().stream().filter(d->d.getMaKHDTBaoGom()==null)
                .map(ChiTietPhieuKham::tinhThanhTien).reduce(BigDecimal.ZERO,BigDecimal::add);
        tongDichVu.setText("Tạm tính khám lẻ: "+ThoiGian.tien(phi));
        var k=phacDoDangXem();
        BigDecimal gia=k==null?null:k.getGiaThoaThuan()!=null?k.getGiaThoaThuan():k.getChiPhiDuKien();
        BigDecimal khoanDot=BigDecimal.ZERO;
        if(danhDauDot&&dot!=null)khoanDot=k==null?null:k.getCacDot().stream()
                .filter(d->dot.maDot().equals(d.getMaDot())).findFirst().map(DotDieuTri::getSoTienDeXuat).orElse(null);
        chiPhiLuot.setText(html((k==null?"":"Giá trị phác đồ · "+(gia==null?"Chưa xác định":ThoiGian.tien(gia))+"\n")
                +"Khoản phác đồ dự kiến đến hạn · "+(khoanDot==null?"Chờ xác nhận":ThoiGian.tien(khoanDot))
                +"\nDự kiến cần thu lần này · "+(khoanDot==null?"Chờ xác nhận":ThoiGian.tien(phi.add(khoanDot)))));
    }

    private void capNhatDot() {
        var k=phacDoDangXem();
        String tienDo=k==null?"":"\n"+k.getCacDot().stream().filter(d->d.getTrangThai()==TrangThaiDot.HOAN_THANH).count()
                +"/"+k.getCacDot().size()+" đợt hoàn thành";
        String buoi="";
        if(k!=null&&dot!=null){
            var dang=k.getCacDot().stream().filter(d->dot.maDot().equals(d.getMaDot())).findFirst().orElse(null);
            if(dang!=null&&!dang.getCacBuoi().isEmpty()){
                var ds=dang.getCacBuoi();
                buoi=ds.stream().filter(b->maPhieu.equals(b.maPhieuKham())).findFirst().map(b->{
                    var duKien=dang.getBaoGia().stream().filter(r->b.dichVu().contains(r.maDV()))
                            .map(r->r.ten()+(r.hienThiPhamVi()==null?"":" · "+r.hienThiPhamVi())).toList();
                    return "\n"+b.ten()+" · "+ds.stream().filter(x->"DA_KHAM".equals(x.trangThaiKham())).count()
                            +"/"+ds.size()+" buổi hoàn thành"+(duKien.isEmpty()?"":"\nDự kiến buổi này · "+String.join(", ",duKien));
                }).orElse("");
            }
        }
        thongTinDot.setText(dot!=null?html(dot.tenKeHoach()+" · "+dot.tenDot()+" · "
                +(danhDauDot?"Sẽ hoàn thành khi chốt lượt":TrangThaiDot.valueOf(dot.trangThaiDot()))+tienDo+buoi)
                : k==null?"Bệnh nhân chưa có phác đồ.":html(k.getTen()+" · "+k.getTrangThai()+tienDo+"\nLượt này chưa liên kết đợt."));
        var cho=cacPhacDo.stream().filter(x->x!=k&&x.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI)
                .map(x->x.getTrangThai()+" · "+x.getTen()+" · "+(x.getChiPhiDuKien()==null?"Chưa xác định"
                        :ThoiGian.tien(x.getChiPhiDuKien()))).toList();
        phacDoCho.setVisible(!cho.isEmpty());
        phacDoCho.setText(html(String.join("\n",cho)));
        phacDoNut.setText(suaDuoc&&cacPhacDo.isEmpty()?"Tạo phác đồ":"Phác đồ điều trị");
        capNhatChiPhi();
    }

    private void moDichVu(List<ChiTietPhieuKham> dan, boolean chiRang) {
        moDichVu(dan,chiRang,false,null);
    }

    private void moDichVu(List<ChiTietPhieuKham> dan,boolean chiRang,boolean chuyen,String maDaDangKy) {
        if(!suaDuoc) return;
        if(chiRang){moFormDichVu(dan,true,false,null,List.of());return;}
        record PhamViLuot(DotDieuTriDAO.LienKet dot,List<KhamBenhBUS.PhamViDot> dichVu,List<KeHoachDieuTri> phacDo,
                List<DichVu> danhMuc) {}
        TacVuGUI.chay(this,thongBao,()->{
            var hienTai=bus.dotCuaLuot(maPhieu);
            return new PhamViLuot(hienTai,hienTai==null?List.of():bus.layPhamViDot(maPhieu),bus.layPhacDo(maPhieu),
                    bus.layDichVuDangApDung());
        },luot->{
            cacPhacDo=luot.phacDo();
            danhMuc=luot.danhMuc();
            if(!Objects.equals(dot,luot.dot())){dot=luot.dot();danhDauDot=false;}
            capNhatDot();
            moFormDichVu(dan,false,chuyen,maDaDangKy,luot.dichVu());
        });
    }

    private List<DichVuLanKhamPanel.DichDen> buoiCoTheChon(List<KhamBenhBUS.PhamViDot> hienTai){
        var ds=new ArrayList<DichVuLanKhamPanel.DichDen>();
        if(dot!=null){
            var k=phacDoDangXem();
            var d=k==null?null:k.getCacDot().stream().filter(x->dot.maDot().equals(x.getMaDot())).findFirst().orElse(null);
            var b=d==null?null:d.getCacBuoi().stream().filter(x->maPhieu.equals(x.maPhieuKham())).findFirst().orElse(null);
            if("DANG_THUC_HIEN".equals(dot.trangThaiKeHoach())&&"DANG_THUC_HIEN".equals(dot.trangThaiDot()))
                ds.add(new DichVuLanKhamPanel.DichDen(dot.tenKeHoach()+" · "+dot.tenDot()+(b==null?"":" · "+b.ten()),
                        dot.maDot(),b==null?null:b.maBuoi(),hienTai,
                        b!=null?b.dichVu():d==null?List.of():d.getDichVuDuKien(),true));
            return ds;
        }
        for(var k:cacPhacDo)if(k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN)
            for(var d:k.getCacDot())if(!d.isChoXacNhanPhatSinh()
                    &&d.getTrangThai()!=TrangThaiDot.HOAN_THANH&&d.getTrangThai()!=TrangThaiDot.BO_QUA){
                String ten=k.getTen()+" · "+d.getTen();
                if(d.getCacBuoi().isEmpty())
                    ds.add(dichDen(ten,d,null));
                else for(var b:d.getCacBuoi())if(b.maPhieuKham()==null&&(b.maLH()==null||"DA_HUY".equals(b.trangThaiLich())))
                    ds.add(dichDen(ten+" · "+b.ten(),d,b));
            }
        return ds;
    }

    private static DichVuLanKhamPanel.DichDen dichDen(String ten,DotDieuTri d,BuoiDieuTri b){
        var ma=b==null?d.getDichVuDuKien():b.dichVu();
        var pv=d.getBaoGia().stream().filter(r->ma.contains(r.maDV()))
                .map(r->new KhamBenhBUS.PhamViDot(r,r.rang(),r.soLuong())).toList();
        return new DichVuLanKhamPanel.DichDen(ten,d.getMaDot(),b==null?null:b.maBuoi(),pv,ma,false);
    }

    private void moFormDichVu(List<ChiTietPhieuKham> dan,boolean chiRang,boolean chuyen,String maDaDangKy,
            List<KhamBenhBUS.PhamViDot> ds) {
        var form=new DichVuLanKhamPanel(danhMuc,dan,rang,rangLichSu,chiRang,chuyen);
        if(!chiRang)form.dienPhacDo(buoiCoTheChon(ds));
        if(maDaDangKy!=null)form.chonDichVuDaDangKy(maDaDangKy);
        JDialog d=dialog(chiRang?"Ghi nhận tình trạng răng":chuyen?"Chuyển sang phác đồ":
                dan.isEmpty()?"Thêm dịch vụ":"Sửa dịch vụ",form,false);
        form.khiLuu(()->{
            try {
                if(chiRang) {
                    var thayDoi=form.ghiNhan();
                    if(thayDoi.isEmpty()) {d.dispose(); return;}
                    TacVuGUI.chay(form,form.baoLoi(),()->rangBUS.luu(maPhieu,thayDoi,null,false),moi->{
                        rang=moi; capNhatChanDoan(); d.dispose(); bao("Đã lưu tình trạng răng.");
                    });
                } else if(form.taoPhacDo()){
                    moPhacDoTuDichVu(d,form.duLieuLapPhacDo());
                } else {
                    var duLieu=form.dichVu();
                    var dichDen=form.dichDen();
                    TacVuGUI.chay(form,form.baoLoi(),()->dichDen==null||dichDen.dangGan()
                            ?bus.luuDichVuThucTe(maPhieu,duLieu)
                            :bus.luuDichVuTrongBuoi(maPhieu,duLieu,dichDen.maDot(),dichDen.maBuoi()),moi->{
                        phieu.setDanhSachDichVu(moi);
                        rang=gopRang(rang,duLieu.ghiNhan());
                        capNhatChanDoan(); dienDichVu(); d.dispose();
                        if(dichDen!=null&&!dichDen.dangGan())taiLienKetMoi();
                        else bao(chuyen?"Đã chuyển dịch vụ vào buổi điều trị."
                                :dan.isEmpty()?"Đã lưu dịch vụ của lượt khám.":"Đã cập nhật dịch vụ của lượt khám.");
                    });
                }
            } catch(IllegalArgumentException e) { form.baoLoi().setText(e.getMessage()); }
        },d::dispose);
        d.setVisible(true);
    }

    private static List<TinhTrangRang> gopRang(List<TinhTrangRang> cu,List<TinhTrangRang> moi){
        var ds=new TreeMap<Integer,TinhTrangRang>();
        cu.forEach(r->ds.put(r.soRangFDI(),r));
        moi.forEach(r->ds.put(r.soRangFDI(),r));
        return List.copyOf(ds.values());
    }

    private void taiLienKetMoi(){
        record LienKetMoi(DotDieuTriDAO.LienKet dot,List<KeHoachDieuTri> phacDo){}
        TacVuGUI.chay(this,thongBao,()->new LienKetMoi(bus.dotCuaLuot(maPhieu),bus.layPhacDo(maPhieu)),moi->{
            dot=moi.dot();danhDauDot=false;cacPhacDo=moi.phacDo();capNhatDot();dienDichVu();
            bao("Đã lưu dịch vụ vào buổi điều trị.");
        });
    }

    private void moPhacDoTuDichVu(JDialog chu,KeHoachDieuTriBUS.NguonDichVu nguon){
        var rangSauLuu=gopRang(rang,nguon.ghiNhan());
        var soDo=gopRang(rangLichSu,rangSauLuu);
        var p=new BaoGiaPhacDoPanel(null,danhMuc,soDo,phieu.getNhaSi().getHoTen(),false,phieu.getBenhNhan().getHoTen(),
                maPhieu,phieu.getNgayKham(),KhamBenhBUS.chanDoanTuRang(nhapTay.getText(),rangSauLuu),nguon);
        var d=p.hopThoai(chu,"Tạo phác đồ từ dịch vụ đã chọn");
        var lap=new KeHoachDieuTriBUS(phien);
        p.khiLuu(gui->{
            try{
                var input=p.docForm();
                TacVuGUI.chay(p,p.thongBao(),()->lap.luuBaoGia(maPhieu,input,gui,false,nguon),k->{
                    var moi=new ArrayList<>(cacPhacDo);
                    moi.addFirst(k);cacPhacDo=List.copyOf(moi);
                    var daChuyen=nguon.dongCu().stream().map(KhamBenhBUS.ServiceSnapshot::id)
                            .collect(java.util.stream.Collectors.toSet());
                    phieu.getDanhSachDichVu().stream().filter(x->daChuyen.contains(x.getMaCTPK()))
                            .forEach(x->x.setMaKHDTBaoGom(k.getMaKHDT()));
                    rang=rangSauLuu;capNhatChanDoan();capNhatDot();dienDichVu();
                    d.dispose();chu.dispose();bao(gui?"Đã gửi xác nhận chi phí.":"Đã lưu bản nháp phác đồ.");
                });
            }catch(IllegalArgumentException e){p.thongBao().setText(e.getMessage());}
        },()->{if(p.coTheDong())d.dispose();});
        d.setVisible(true);
    }
    private void moHoSo() {
        if(phieu==null) return;
        JPanel p=GiaoDienChung.doc();
        GiaoDienChung.them(p,GiaoDienChung.chu(phieu.getBenhNhan().getHoTen(),19,true));
        GiaoDienChung.them(p,GiaoDienChung.chu(phieu.getBenhNhan().getMaBN()+" · "+phieu.getBenhNhan().getSoDienThoai(),13,false));
        JTextArea benh=vanBan(4), diUng=vanBan(3), canhBao=vanBan(3);
        if(hoSo!=null) {
            benh.setText(hoSo.getTienSuBenh()); diUng.setText(hoSo.getTienSuDiUng()); canhBao.setText(hoSo.getGhiChuCanhBao());
        }
        for(var o:List.of(benh,diUng,canhBao)) o.setEditable(false);
        GiaoDienChung.them(p,truong("Tiền sử bệnh",benh));
        GiaoDienChung.them(p,truong("Dị ứng",diUng));
        GiaoDienChung.them(p,truong("Cảnh báo",canhBao));
        JLabel tb=GiaoDienChung.chu(" ",12,false);
        if(suaDuoc && hoSo!=null) {
            JButton sua=PhongCachLichHen.nut("Sửa tiền sử",false), luu=PhongCachLichHen.nut("Lưu tiền sử",true);
            luu.setEnabled(false);
            sua.addActionListener(e->{for(var o:List.of(benh,diUng,canhBao)) o.setEditable(true);luu.setEnabled(true);sua.setEnabled(false);});
            luu.addActionListener(e->{
                String b=benh.getText(), a=diUng.getText(), c=canhBao.getText();
                TacVuGUI.chay(p,tb,()->bus.luuTienSu(maPhieu,hoSo,b,a,c),moi->{
                    hoSo=moi;dienDaiBenhNhan();for(var o:List.of(benh,diUng,canhBao)) o.setEditable(false);
                    luu.setEnabled(false);sua.setEnabled(true);tb.setText("Đã lưu tiền sử.");
                });
            });
            GiaoDienChung.them(p,GiaoDienChung.hang(sua,luu));
        }
        GiaoDienChung.them(p,tb);
        dialog("Hồ sơ bệnh án",p,true).setVisible(true);
    }

    private void moLichSu() {
        JPanel p=GiaoDienChung.doc();
        if(lichSu.isEmpty()) GiaoDienChung.them(p,GiaoDienChung.chu("Chưa có lượt khám trước đó.",14,false));
        for(var x:lichSu) {
            JPanel c=GiaoDienChung.doc();
            GiaoDienChung.them(c,GiaoDienChung.chu(html("Nha sĩ: "+x.getNhaSi().getHoTen()),13,false));
            GiaoDienChung.them(c,GiaoDienChung.chu(html("Chẩn đoán: "+chu(x.getChanDoan())),13,false));
            GiaoDienChung.them(c,GiaoDienChung.chu(html("Dịch vụ: "+String.join(", ",x.getDanhSachDichVu()
                    .stream().map(ChiTietPhieuKham::getTenDichVuKhiKham).toList())),13,false));
            GiaoDienChung.them(p,the(x.getMaPhieuKham()+" · "+x.getNgayKham().format(ngay),c));
        }
        dialog("Lịch sử khám",p,true).setVisible(true);
    }

    private void moPhacDo() {
        PhacDoPanel p=new PhacDoPanel(phien,phieu,chanDoan.getText(),suaDuoc,danhMuc,gopRang(rangLichSu,rang),
                dot,danhDauDot,moi->{
            dot=moi;danhDauDot=false;capNhatDot();dienDichVu();
        },chon->{danhDauDot=chon;capNhatDot();},ds->{cacPhacDo=ds;capNhatDot();dienDichVu();},suaDuoc&&cacPhacDo.isEmpty());
        dialog("Phác đồ điều trị",p,false).setVisible(true);
    }

    private void luuBanNhap() {
        var b=banNhap();
        TacVuGUI.chay(this,thongBao,()->bus.luuNhap(maPhieu,b),so->{
            phieu.setPhienBanNhap(so);banDaLuu=banNhap();bao("Đã lưu nháp.");
        });
    }

    private KhamBenhBUS.BanNhap banNhap() {
        return new KhamBenhBUS.BanNhap(phieu.getPhienBanNhap(),lamSan.getText(),nhapTay.getText(),ghiChu.getText());
    }

    private void kiemTra() {
        var b=banNhap();
        boolean chot=danhDauDot;
        TacVuGUI.chay(this,thongBao,()->bus.xemTruoc(maPhieu,b,chot),tt->{
            danhDauDot=chot;
            dot=tt.dot();
            capNhatDot();
            for(var e:hoanTat.getActionListeners()) hoanTat.removeActionListener(e);
            hoanTat.addActionListener(e->{
                if(!xacNhan(this,tt.choGia()?"Hoàn tất khám? Hóa đơn sẽ chờ chốt giá phác đồ.":"Hoàn tất khám và khóa phiếu?"))return;
                TacVuGUI.chay(this,thongBao,()->{bus.chotLuot(maPhieu,b,chot,tt);return true;},x->veDanhSach.run());
            });
            hienKiemTra(tt,false);
        });
    }

    private void hienPhieuChiDoc() { hienKiemTra(null,true); }

    private void hienKiemTra(KhamBenhBUS.KiemTraKham t,boolean chiDoc) {
        tieuDeTrang.setText(chiDoc?"Phiếu khám · Chỉ đọc":"Kiểm tra & hoàn tất");
        JPanel trai=GiaoDienChung.doc(), phai=GiaoDienChung.doc();
        GiaoDienChung.them(trai,muc("Tình trạng lâm sàng",lamSan.getText()));
        GiaoDienChung.them(trai,muc("Chẩn đoán",t==null?phieu.getChanDoan():t.chanDoan()));
        GiaoDienChung.them(trai,muc("Ghi chú",ghiChu.getText()));
        var phatHien=t==null?rang:t.rang();
        GiaoDienChung.them(trai,muc("Răng đã ghi nhận",String.join("\n",phatHien.stream().map(r->
                "Răng "+r.soRangFDI()+" · "+r.tinhTrang()+(r.ghiChu()==null||r.ghiChu().isBlank()?"":" · "+r.ghiChu())).toList())));
        var dichVu=t==null?phieu.getDanhSachDichVu().stream().map(KhamBenhBUS.ServiceSnapshot::tu).toList()
                :t.dichVu();
        for(var d:dichVu){
            String nguonPhi=d.goi()==null?ThoiGian.tien(d.donGia().multiply(BigDecimal.valueOf(d.soLuong())))
                    :d.dot()==null&&!d.daThucHien()?"Đã chuyển sang phác đồ · Chưa ghi thực hiện":"Đã bao gồm trong phác đồ";
            GiaoDienChung.them(trai,muc(d.ten(),d.soLuong()+" "+d.donVi()+" · "+nguonPhi
                    +(d.rang().isEmpty()?"":" · Răng "+d.rang())
                    +(d.ham()==null?"":" · "+d.ham())));
        }
        GiaoDienChung.them(phai,new JLabel(thongTinDot.getText()));
        if(t!=null) {
            GiaoDienChung.them(phai,muc("Dịch vụ tính riêng",ThoiGian.tien(t.phiRieng())));
            String tien = t.choGia()?"Chờ chốt giá":ThoiGian.tien(t.khoanDot()==null?t.phiRieng():t.phiRieng().add(t.khoanDot()));
            GiaoDienChung.them(phai,muc("Khoản theo đợt",t.choGia()?"Chờ xác nhận"
                    :ThoiGian.tien(t.khoanDot()==null?BigDecimal.ZERO:t.khoanDot())));
            GiaoDienChung.them(phai,muc("Dự kiến cần thu",tien));
            GiaoDienChung.them(phai,muc("Hoàn thành đợt",danhDauDot?"Đã đánh dấu riêng trong phác đồ":
                    dot==null?"Chưa liên kết":"Tiếp tục điều trị sau lượt này"));
        }
        JPanel deXuatPanel=GiaoDienChung.doc();
        for(var dx:deXuat) GiaoDienChung.them(deXuatPanel,muc(dx.tenTrangThai(),dx.tuNgay().format(ngay)
                +(dx.denNgay()==null?"":" – "+dx.denNgay().format(ngay))+" · "+dx.lyDo()));
        if(deXuat.isEmpty()) GiaoDienChung.them(deXuatPanel,GiaoDienChung.chu("Chưa có đề xuất tái khám.",13,false));
        if(!chiDoc||phieu.getTrangThaiKham()==TrangThaiKham.DA_KHAM) {
            var nut=PhongCachLichHen.nut("Tạo đề xuất",false);
            nut.addActionListener(e->moDeXuat(t));
            GiaoDienChung.them(deXuatPanel,nut);
        }
        GiaoDienChung.them(phai,the("Đề xuất tái khám",deXuatPanel));
        if(chiDoc) GiaoDienChung.them(phai,phacDoNut);
        JPanel layout=new JPanel(new GridLayout(1,2,14,0));
        layout.setOpaque(false);
        layout.add(the(chiDoc?"Phiếu khám · Chỉ đọc":"Kết quả lâm sàng và dịch vụ",trai));
        layout.add(the("Tiến độ và khoản thu",phai));
        doiTrang(layout,chiDoc ? (dangKham() ? new JButton[]{kiemTraCa} : new JButton[0])
                : new JButton[]{quayLai,hoanTat});
    }

    private void moDeXuat(KhamBenhBUS.KiemTraKham tomTat) {
        var q=new KeHoachDieuTriBUS(phien);
        TacVuGUI.chay(this,thongBao,()->q.lay(maPhieu),k->{
            List<DotDieuTri> ds=k.stream().filter(p->p.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN)
                    .flatMap(p->p.getCacDot().stream()).filter(x->x.getTrangThai()==TrangThaiDot.CHUA_LEN_LICH
                            || x.getTrangThai()==TrangThaiDot.DANG_THUC_HIEN
                            || x.getTrangThai()==TrangThaiDot.DA_LEN_LICH&&!x.getCacBuoi().isEmpty())
                    .filter(x->!x.isChoXacNhanPhatSinh())
                    .filter(x->!danhDauDot||dot==null||!x.getMaDot().equals(dot.maDot())).toList();
            var benhNhan=phieu.getBenhNhan();
            DeXuatTaiKhamPanel p=new DeXuatTaiKhamPanel(phien,maPhieu,danhMuc,ds,dot==null?null:dot.maDot(),
                    benhNhan.getHoTen()+" · "+benhNhan.getSoDienThoai());
            dialog("Đề xuất tái khám",p,false).setVisible(true);
            TacVuGUI.chay(this,thongBao,this::deXuatCuaLuot,rows->{ deXuat=rows; hienKiemTra(tomTat,tomTat==null); });
        });
    }

    private List<DeXuatTaiKham> deXuatCuaLuot() throws Exception {
        return deXuatBUS.theoPhieu(maPhieu).stream().filter(x->maPhieu.equals(x.maPhieuKhamNguon())).toList();
    }

    private void hienKham() {
        tieuDeTrang.setText("Khám hiện tại");
        doiTrang(trangKham,new JButton[]{luuNhap,tiep});
    }

    private void doiTrang(JPanel p,JButton[] nut) {
        noiDung.removeAll();
        noiDung.add(cuon(p),BorderLayout.CENTER);
        nutCuoi.removeAll();
        for(var b:nut) nutCuoi.add(b);
        revalidate();repaint();
    }

    private JDialog dialog(String title,JPanel p,boolean benPhai) {
        Window chu=SwingUtilities.getWindowAncestor(this);
        Rectangle area=chu==null?GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds():chu.getBounds();
        var d=new JDialog(chu,title,Dialog.ModalityType.DOCUMENT_MODAL);
        d.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        d.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                if(e.getWindow()==d && !Boolean.TRUE.equals(p.getClientProperty("dangGhi"))) d.dispose();
            }
        });
        cuaSoPhu=d;
        JPanel noi=new JPanel(new BorderLayout(0,10)); noi.setBorder(BorderFactory.createEmptyBorder(14,18,12,18));
        noi.add(GiaoDienChung.chu(title,21,true),BorderLayout.NORTH);
        if(p instanceof DichVuLanKhamPanel || p instanceof PhacDoPanel || p instanceof DeXuatTaiKhamPanel)
            noi.add(p,BorderLayout.CENTER);
        else noi.add(cuon(p),BorderLayout.CENTER);
        d.add(noi);
        int w=Math.min(benPhai?640:940,area.width-40), h=Math.min(benPhai?area.height-42:660,area.height-42);
        d.setSize(w,h);
        if(benPhai) d.setLocation(area.x+area.width-w-7,area.y+22); else d.setLocationRelativeTo(this);
        return d;
    }

    private static JPanel the(String title, JPanel p) {
        JPanel card=PhongCachLichHen.card();
        JPanel dau=new JPanel(new BorderLayout()); dau.setOpaque(false);
        dau.add(GiaoDienChung.chu(title,17,true),BorderLayout.CENTER);
        card.add(dau,BorderLayout.NORTH); card.add(p,BorderLayout.CENTER);
        return card;
    }

    private static JScrollPane cuon(JComponent c) {
        var s=new JScrollPane(c); s.setBorder(null);
        s.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        s.getViewport().setBackground(GiaoDienChung.NEN);s.getVerticalScrollBar().setUnitIncrement(20);
        return s;
    }

    private static JTextArea vanBan(int dong) {
        JTextArea o=new JTextArea(dong,0);
        o.setLineWrap(true);o.setWrapStyleWord(true);o.setMargin(new Insets(5,8,5,8));
        return o;
    }

    private static JPanel truong(String ten,JTextArea o) {
        JPanel p=GiaoDienChung.doc();
        GiaoDienChung.them(p,GiaoDienChung.chu(ten,13,true));
        var s=new JScrollPane(o);s.setBorder(BorderFactory.createLineBorder(GiaoDienChung.VIEN));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE,s.getPreferredSize().height));
        GiaoDienChung.them(p,s);return p;
    }

    private static JPanel muc(String ten,String nd) {
        JPanel p=GiaoDienChung.doc();
        GiaoDienChung.them(p,GiaoDienChung.chu(ten,13,true));
        GiaoDienChung.them(p,GiaoDienChung.chu(html(chu(nd)),13,false));
        return p;
    }

    private static DefaultTableModel model(String... cot) {
        return new DefaultTableModel(cot,0) { @Override public boolean isCellEditable(int r,int c){return false;} };
    }

    private static String chu(String s) { return s==null||s.isBlank()?"Chưa ghi nhận":s; }
    private static String tomTat(String s) {
        String text=chu(s).replace('\n',' ');
        return text.length()>68?text.substring(0,68)+"…":text;
    }
    private static String html(String s) {
        return "<html>"+s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\n","<br>")+"</html>";
    }
    private void bao(String s) { thongBao.setForeground(GiaoDienChung.CHU);thongBao.setText(html(s)); }
    private static boolean xacNhan(Component c,String s) {
        return JOptionPane.showConfirmDialog(c,s,"Xác nhận",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }

    public boolean dangKham() { return phieu!=null && phieu.getTrangThaiKham()==TrangThaiKham.DANG_KHAM; }
    public boolean coTheRoiTrang() {
        if(Boolean.TRUE.equals(getClientProperty("dangGhi"))||cuaSoPhu!=null&&cuaSoPhu.isShowing()) return false;
        return !suaDuoc||!danhDauDot&&Objects.equals(banDaLuu,banNhap())
                ||xacNhan(this,"Rời lượt khám? Nội dung nhập và đánh dấu đợt chưa lưu sẽ bị bỏ.");
    }
}
