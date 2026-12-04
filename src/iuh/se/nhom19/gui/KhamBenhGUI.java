package iuh.se.nhom19.gui;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.dao.DotDieuTriDAO;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

/** Một phiên khám giữ bản nhập khi mở hồ sơ, sơ đồ răng và màn rà soát. */
public class KhamBenhGUI extends JPanel {
    private static final Color NEN_KHAM = Color.decode("#F5F7FA");
    private static final Color NEN_BANG = Color.decode("#F1F5F8");
    private static final Color NEN_CHI_PHI = Color.decode("#F3F6F8");
    private static final Color NEN_RANG = Color.decode("#F5F8FA");
    private static final Color CHU_KHAM = Color.decode("#1A2B3B");
    private static final Color XANH_KHAM = Color.decode("#2A7E92");
    private static final Color NEN_TRANG_THAI = Color.decode("#E6F2F3");
    private static final Color NEN_CHO = Color.decode("#FFF4D9");
    private static final Color NEN_CANH_BAO = Color.decode("#FCEDED");
    private final PhienDangNhap phien;
    private final String maPhieu;
    private final Runnable veDanhSach;
    private final KhamBenhBUS bus;
    private final SoDoRangBUS rangBUS;
    private final DeXuatTaiKhamBUS deXuatBUS;
    private final DateTimeFormatter ngay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final JPanel noiDung = new JPanel(new BorderLayout());
    private final JLabel tieuDeTrang = chuKham("Khám hiện tại", 24, true);
    private final JLabel soThuTu = nhanMau(" ", 16, true);
    private final JLabel ten = chuKham("Đang tải phiếu khám", 19, true);
    private final JLabel thongTinPhieu = chuPhu(" ");
    private final JLabel trangThaiKham = nhanMau(" ",11,false);
    private final JLabel lyDoKham=chuKham(" ",13,false);
    private final JLabel canhBao = nhanMau(" ", 12, false);
    private final JLabel thongBao = GiaoDienChung.chu(" ", 12, false);
    private final JLabel tenPhacDo = chuKham(" ", 14, true);
    private final JLabel trangThaiPhacDo = nhanMau(" ",11,false);
    private final JLabel thongTinDot = chuPhu(" ");
    private final JLabel buoiTiepTheo = chuPhu(" ");
    private final JLabel soBuoi = chuKham(" ", 12, false);
    private final JPanel chanDoanRang = GiaoDienChung.doc();
    private final JTextArea lamSan = vanBan(2), ghiChu = vanBan(1);
    private String chanDoan = "";
    private String chanDoanDaNhap;
    private final JButton ve = nutKham("Danh sách chờ", false);
    private final JButton hoSoNut = nutKham("Hồ sơ bệnh án", false);
    private final JButton lichSuNut = nutKham("Lịch sử khám", false);
    private final JButton phacDoNut = nutKham("Phác đồ", false);
    private final JButton luuNhap = nutKham("Lưu nháp", false);
    private final JButton tiep = nutKham("Kiểm tra & hoàn tất", true);
    private final JButton kiemTraCa = nutKham("Kiểm tra lại ca làm", false);
    private final JPanel nutCuoi = hangNut();
    private final DefaultTableModel dichVuModel = model("Dịch vụ", "Phạm vi", "SL", "Đơn giá", "Thành tiền");
    private final JTable dichVuBang = new JTable(dichVuModel);
    private final JScrollPane cuonDichVu=PhongCachLichHen.cuonBang(dichVuBang);
    private final DefaultTableCellRenderer oTenDichVu = oDichVu(false);
    private final JLabel tongDichVu = chuKham(" ", 19, true);
    private final JLabel dichVuTrong = chuPhu("Chưa có dịch vụ trong lần khám này.");
    private final JLabel theoDoiBuoi = GiaoDienChung.chu(" ", 13, false);
    private final JPanel cardPhacDo = theKham();
    private final JPanel soLieuPhacDo = new JPanel(new GridLayout(1, 3, 8, 0));
    private final JProgressBar tienDoPhacDo = new JProgressBar();
    private final List<ChiTietPhieuKham> dichVuHienThi = new ArrayList<>();
    private List<DonViDieuTri> donViCuaBuoi=List.of();
    private final Map<String,DonViDieuTri.KetQua> ketQuaBuoi=new HashMap<>();
    private BuoiDieuTri.KetQuaTheoDoi ketQuaTheoDoi;
    private final Map<String,SoDuKeHoach> taiChinhPhacDo = new HashMap<>();
    private final JButton batDauBuoi=nutKham("Tiếp tục phác đồ",true);
    private final JButton huyLienKet=nutKham("Hủy liên kết",false);
    private final JPanel canhBaoPhacDo=theKham();
    private final JLabel tomTatPhacDo=chuPhu(" ");
    private final JButton suaPhacDo=nutVien("Chỉnh sửa phác đồ",XANH_KHAM);
    private final JPanel trangKham;
    private PhieuKham phieu;
    private HoSoBenhAn hoSo;
    private List<PhieuKham> lichSu = List.of();
    private List<DichVu> danhMuc = List.of();
    private List<TinhTrangRang> rang = List.of(), rangLichSu = List.of();
    private List<DeXuatTaiKham> deXuat = List.of();
    private List<KeHoachDieuTri> cacPhacDo = List.of();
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
        setBackground(NEN_KHAM);
        JPanel dau = new JPanel(new BorderLayout(0, 9));
        dau.setOpaque(false);
        dau.setBorder(BorderFactory.createEmptyBorder(6,12,0,12));
        noiDung.setOpaque(false);
        noiDung.setBorder(BorderFactory.createEmptyBorder(0,12,0,12));
        dau.add(haiDau(tieuDeTrang, ve), BorderLayout.NORTH);
        JPanel the = theKham();
        ((BorderLayout)the.getLayout()).setVgap(6);
        soThuTu.setHorizontalAlignment(SwingConstants.CENTER);
        soThuTu.setPreferredSize(new Dimension(44, 38));
        toNhan(soThuTu, XANH_KHAM, NEN_TRANG_THAI);
        soThuTu.setBorder(BorderFactory.createEmptyBorder(2,5,2,5));
        JPanel dinhDanh = GiaoDienChung.doc();
        Box dongTen=Box.createHorizontalBox();
        dongTen.add(ten);
        dongTen.add(Box.createHorizontalStrut(8));
        dongTen.add(trangThaiKham);
        themDong(dinhDanh, dongTen, 1);
        themDong(dinhDanh, thongTinPhieu, 0);
        JPanel benhNhan = new JPanel(new BorderLayout(9,0));
        benhNhan.setOpaque(false);
        benhNhan.add(soThuTu, BorderLayout.WEST);
        benhNhan.add(dinhDanh);
        hoSoNut.setIcon(bieuTuong(BieuTuongKham.HO_SO, XANH_KHAM));
        lichSuNut.setIcon(bieuTuong(BieuTuongKham.LICH_SU, XANH_KHAM));
        phacDoNut.setIcon(bieuTuong(BieuTuongKham.PHAC_DO, XANH_KHAM));
        the.add(haiDau(benhNhan, hangNut(hoSoNut, lichSuNut, phacDoNut)), BorderLayout.NORTH);
        the.add(lyDoKham, BorderLayout.CENTER);
        canhBao.setBorder(BorderFactory.createEmptyBorder(6,10,6,10));
        canhBao.setIconTextGap(8);
        canhBao.setBackground(NEN_BANG);
        the.add(canhBao, BorderLayout.SOUTH);
        dau.add(the, BorderLayout.CENTER);
        var noiCanhBao=GiaoDienChung.doc();
        themDong(noiCanhBao,chuKham("Bệnh nhân có phác đồ đang thực hiện",14,true),2);
        themDong(noiCanhBao,tomTatPhacDo,0);
        var xemDangDieuTri=nutKham("Xem phác đồ",false);
        xemDangDieuTri.addActionListener(e->moPhacDo(false));
        canhBaoPhacDo.add(haiDau(noiCanhBao,hangNut(xemDangDieuTri,batDauBuoi)));
        canhBaoPhacDo.setVisible(false);
        dau.add(canhBaoPhacDo,BorderLayout.SOUTH);
        add(dau, BorderLayout.NORTH);
        add(noiDung, BorderLayout.CENTER);
        JPanel chan = new JPanel(new BorderLayout(12,5));
        chan.setBackground(Color.WHITE);
        chan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1,0,0,0,GiaoDienChung.VIEN),
                BorderFactory.createEmptyBorder(8,12,8,12)));
        thongBao.setVisible(false);
        thongBao.addPropertyChangeListener("text", e -> thongBao.setVisible(!thongBao.getText().isBlank()));
        chan.add(thongBao, BorderLayout.CENTER);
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
        hoSoNut.setEnabled(false);
        lichSuNut.setEnabled(false);
        phacDoNut.setEnabled(false);
        SwingUtilities.invokeLater(this::tai);
    }

    private JPanel taoTrangKham() {
        JPanel trai = GiaoDienChung.doc();
        JPanel lamSang = theKham();
        JButton ghiRang = nutVien("Ghi nhận răng", XANH_KHAM);
        lamSang.add(haiDau(chuKham("Khám và chẩn đoán",17,true), ghiRang), BorderLayout.NORTH);
        lamSang.add(trai, BorderLayout.CENTER);
        ghiRang.addActionListener(e->moGhiNhanRang());
        themDong(trai,truong("Tình trạng lâm sàng",lamSan),10);
        themDong(trai,chuKham("Chẩn đoán từ sơ đồ răng",13,true),6);
        themDong(trai,chanDoanRang,10);
        themDong(trai,truong("Ghi chú điều trị",ghiChu),0);

        PhongCachLichHen.bang(dichVuBang,false);
        dichVuBang.setRowHeight(40);
        dichVuBang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var header=dichVuBang.getTableHeader();
        header.setPreferredSize(new Dimension(0,30));
        header.setDefaultRenderer(oDichVu(true));
        dichVuBang.getColumnModel().getColumn(0).setCellRenderer((t,v,s,f,r,c)->{
            int dong=t.convertRowIndexToModel(r);
            String nguon;
            if(dong<dichVuHienThi.size()){
                var dv=dichVuHienThi.get(dong);
                nguon=dv.getMaKHDTBaoGom()==null?"Tính riêng":(dv.dangChoPhacDo()?"Phác đồ · Chờ xác nhận":"Thuộc phác đồ");
            }else{
                var dv=donViCuaBuoi.get(dong-dichVuHienThi.size());
                nguon="Phác đồ · Đợt "+dv.thuTuDot()+" · Buổi "+dv.thuTuBuoi()+" · "
                        +(dv.daHoanThanh()?"Theo dõi":dv.daCoKetQua()?"Cần tiếp tục":"Dự kiến");
            }
            var label=oTenDichVu;
            label.getTableCellRendererComponent(t,v,s,f,r,c);
            label.setText("<html><b>"+maHoa(Objects.toString(v,""))+"</b><br><span style='color:#2A7E92'>"
                    +maHoa(nguon)+"</span></html>");
            return label;
        });
        int[] rong={215,105,42,101,112};
        for(int i=0;i<rong.length;i++){
            var cot=dichVuBang.getColumnModel().getColumn(i);
            cot.setPreferredWidth(rong[i]);
            if(i!=0)cot.setCellRenderer(oDichVu(false));
        }
        JPanel danhSach = GiaoDienChung.doc();
        JPanel dichVu = theKham();
        JButton them=nutKham("+ Thêm dịch vụ",true), sua=nutKham("Sửa",false),
                bo=nutVien("Bỏ",GiaoDienChung.DO), chuyen=nutKham("Chuyển sang phác đồ",false);
        sua.setToolTipText("Sửa dịch vụ");
        dichVu.add(haiDau(chuKham("Điều trị trong lượt khám",17,true),them),BorderLayout.NORTH);
        dichVu.add(danhSach, BorderLayout.CENTER);
        themDong(danhSach,cuonDichVu,0);
        JPanel thaoTacDong=hangNut(sua,bo,chuyen);
        thaoTacDong.setVisible(false);
        themDong(danhSach,thaoTacDong,0);
        dichVuTrong.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
        themDong(danhSach,dichVuTrong,0);
        JPanel tamTinh=haiDau(chuKham("Giá trị dịch vụ của buổi",13,false),tongDichVu);
        tamTinh.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1,0,0,0,GiaoDienChung.VIEN),BorderFactory.createEmptyBorder(6,10,2,10)));
        themDong(danhSach,tamTinh,3);
        var nhacTien=chuPhu("Khoản cần thu sẽ được xác định khi hoàn tất khám.");
        nhacTien.setBorder(BorderFactory.createEmptyBorder(0,10,2,10));
        themDong(danhSach,nhacTien,0);
        them.addActionListener(e->moDichVu(null));
        sua.setEnabled(false);bo.setEnabled(false);chuyen.setEnabled(false);
        dichVuBang.getSelectionModel().addListSelectionListener(e->{
            if(e.getValueIsAdjusting())return;
            var d=dongDichVu();
            boolean coDong=suaDuoc&&d!=null&&!d.dangChoPhacDo();
            var u=donViDangChon();
            sua.setEnabled(coDong);bo.setEnabled(coDong||suaDuoc&&u!=null&&!u.daHoanThanh());
            bo.setText(u==null?"Bỏ":"Hoãn buổi");
            bo.setToolTipText(u==null?"Bỏ dịch vụ":"Hoãn dịch vụ sang buổi khác");
            boolean chuyenDuoc=coDong&&d.getMaKHDTBaoGom()==null;
            chuyen.setEnabled(chuyenDuoc);
            chuyen.setVisible(chuyenDuoc);
            thaoTacDong.setVisible(coDong||bo.isEnabled());
        });
        chuyen.setVisible(false);
        sua.addActionListener(e->{
            var d=dongDichVu();
            if(d!=null)moDichVu(d);
        });
        bo.addActionListener(e->{
            var d=dongDichVu();
            var u=donViDangChon();
            if(u!=null){hoanDichVu(u);return;}
            if(d==null || !xacNhan(this,"Bỏ dịch vụ? Ghi nhận tình trạng răng vẫn được giữ.")) return;
            TacVuGUI.chay(this,thongBao,()->bus.xoaDichVu(maPhieu,d.getMaCTPK()),ds->{
                phieu.setDanhSachDichVu(ds); dienDichVu(); bao("Đã bỏ dịch vụ.");
            });
        });
        chuyen.addActionListener(e->{
            var d=dongDichVu();
            if(d==null||!suaDuoc)return;
            var dv=danhMuc.stream().filter(x->x.getMaDV().equals(d.getDichVu().getMaDV())).findFirst().orElse(d.getDichVu());
            var dong=BaoGiaPhacDoPanel.dongGia(dv,d.getRang(),d.getPhamViHam(),d.getSoLuong(),null,null);
            boolean daLam=d.isDaThucHien();
            if(!daLam){
                String[] cach={"Mới chỉ định","Đã bắt đầu thực hiện","Quay lại"};
                int chon=JOptionPane.showOptionDialog(this,"Dịch vụ này đã bắt đầu thực hiện trong lượt khám này chưa?",
                        "Chuyển sang phác đồ",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,cach,cach[0]);
                if(chon!=0&&chon!=1)return;
                daLam=chon==1;
            }
            moPhacDoTuDichVu(SwingUtilities.getWindowAncestor(this),dong,d.getGhiChu(),d,daLam,List.of(),()->{});
        });

        JPanel phai = GiaoDienChung.doc();
        JPanel dotPanel = GiaoDienChung.doc();
        cardPhacDo.add(haiDau(chuKham("Phác đồ điều trị",17,true),hangNut(trangThaiPhacDo,huyLienKet)),BorderLayout.NORTH);
        cardPhacDo.add(dotPanel,BorderLayout.CENTER);
        themDong(dotPanel,tenPhacDo,3);
        themDong(dotPanel,thongTinDot,6);
        soLieuPhacDo.setOpaque(false);
        soLieuPhacDo.setVisible(false);
        themDong(dotPanel,haiDau(chuKham("Tiến độ điều trị",12,false),soBuoi),4);
        tienDoPhacDo.setForeground(XANH_KHAM);
        tienDoPhacDo.setBackground(GiaoDienChung.VIEN);
        tienDoPhacDo.setPreferredSize(new Dimension(0,6));
        tienDoPhacDo.setMaximumSize(new Dimension(Integer.MAX_VALUE,6));
        themDong(dotPanel,tienDoPhacDo,6);
        themDong(dotPanel,buoiTiepTheo,6);
        JButton xem=nutKham("Xem phác đồ",false);
        xem.addActionListener(e->moPhacDo());
        batDauBuoi.addActionListener(e->tiepTucPhacDo());
        huyLienKet.addActionListener(e->huyLienKetBuoi());
        suaPhacDo.addActionListener(e->chinhSuaPhacDo());
        JButton chiPhi=nutKham("Xem chi phí",false);
        chiPhi.addActionListener(e->{
            boolean mo=!soLieuPhacDo.isVisible();
            soLieuPhacDo.setVisible(mo);
            chiPhi.setText(mo?"Ẩn chi phí":"Xem chi phí");
        });
        themDong(dotPanel,haiDau(hangNut(chiPhi),hangNut(xem,suaPhacDo)),0);
        themDong(dotPanel,soLieuPhacDo,0);
        theoDoiBuoi.setVisible(false);
        themDong(phai,theoDoiBuoi,0);
        themDong(phai,dichVu,9);
        themDong(phai,cardPhacDo,0);
        cardPhacDo.setVisible(false);
        JPanel haiCot=new JPanel(new GridBagLayout());
        haiCot.setOpaque(false);
        var cot = new GridBagConstraints();
        cot.gridy=0; cot.weighty=1; cot.weightx=.39;
        cot.fill=GridBagConstraints.HORIZONTAL; cot.anchor=GridBagConstraints.NORTH;
        cot.insets=new Insets(0,0,0,12);
        haiCot.add(cotKham(lamSang),cot);
        cot.gridx=1; cot.weightx=.61; cot.insets=new Insets(0,0,0,0);
        haiCot.add(cotKham(phai),cot);
        return haiCot;
    }

    private void tai() {
        record DuLieu(PhieuKham p,HoSoBenhAn hs,List<DichVu> dm,List<PhieuKham> ls,
                List<TinhTrangRang> r,List<TinhTrangRang> rl,DotDieuTriDAO.LienKet dot,boolean sua,List<DeXuatTaiKham> dx,
                List<KeHoachDieuTri> cacPhacDo) { }
        TacVuGUI.chay(this,thongBao,()->new DuLieu(bus.layPhieu(maPhieu),bus.layHoSo(maPhieu),
                bus.layDichVuDangApDung(),bus.layLichSu(maPhieu,LocalDate.of(1900,1,1),ThoiGian.homNay()),
                rangBUS.lay(maPhieu,maPhieu),bus.layRangLichSu(maPhieu),bus.dotCuaLuot(maPhieu),
                bus.coTheSuaTienSu(maPhieu),deXuatCuaLuot(),bus.layPhacDo(maPhieu)), d->{
            phieu=d.p(); hoSo=d.hs(); danhMuc=d.dm(); lichSu=d.ls(); rang=d.r(); rangLichSu=d.rl(); dot=d.dot();
            suaDuoc=d.sua(); deXuat=d.dx();
            cacPhacDo=d.cacPhacDo();
            lamSan.setText(phieu.getTinhTrangLamSan());
            chanDoanDaNhap=phieu.getChanDoanNhapTay()==null?phieu.getChanDoan():phieu.getChanDoanNhapTay();
            ghiChu.setText(phieu.getGhiChu()); banDaLuu=banNhap();
            hoSoNut.setEnabled(true); lichSuNut.setEnabled(true); phacDoNut.setEnabled(true);
            phacDoNut.setVisible(!cacPhacDo.isEmpty());
            dienDaiBenhNhan();
            dienDichVu(); capNhatDot(); capNhatChanDoan();
            if (suaDuoc) hienKham(); else hienPhieuChiDoc();
            taiSoDuPhacDo();
            if (suaDuoc) {
                if (phieu.getNgayKham().isBefore(ThoiGian.homNay()))
                    bao("Đang tiếp tục phiếu ngày " + phieu.getNgayKham().format(ngay) + " trong ca hiện tại.");
            } else {
                if (dangKham()) {
                    thongBao.setForeground(GiaoDienChung.VANG);
                    thongBao.setText("Phiếu đang khám chỉ có thể tiếp tục trong ca được phân công.");
                }
            }
        });
    }

    private void dienDaiBenhNhan() {
        String stt=String.format(Locale.ROOT,"%03d",phieu.getSoThuTu());
        soThuTu.setText("<html><center><span style='font-size:8px'>STT</span><br>"+stt+"</center></html>");
        soThuTu.getAccessibleContext().setAccessibleName("STT "+stt);
        ten.setText(phieu.getBenhNhan().getHoTen());
        thongTinPhieu.setText("BN: "+phieu.getBenhNhan().getMaBN()+" · Phiếu: "+maPhieu+" · "+phieu.getNgayKham().format(ngay));
        datTrangThai(trangThaiKham,phieu.getTrangThaiKham().toString());
        lyDoKham.setText("<html>Lý do khám:&nbsp; <b>"+maHoa(chu(phieu.getLyDo()))+"</b></html>");
        dienCanhBaoSucKhoe();
    }

    private enum ThongTinSucKhoe { CHUA_GHI_NHAN, KHONG_CO, CO_GHI_NHAN }

    private static ThongTinSucKhoe trangThaiSucKhoe(String giaTri) {
        if(giaTri==null||giaTri.isBlank())return ThongTinSucKhoe.CHUA_GHI_NHAN;
        String chu=giaTri.strip().toLowerCase(Locale.ROOT).replaceAll("[.!]+$", "").strip();
        return switch(chu) {
            case "chưa ghi nhận","chưa có thông tin","chưa khai báo","chưa rõ","chưa xác định","không rõ" ->
                    ThongTinSucKhoe.CHUA_GHI_NHAN;
            case "không","không có","không ghi nhận","không có dị ứng","không ghi nhận dị ứng",
                    "không có bệnh nền","không ghi nhận bệnh nền","không có tiền sử bệnh",
                    "không ghi nhận dị ứng theo khai báo","không ghi nhận bệnh nền theo khai báo" ->
                    ThongTinSucKhoe.KHONG_CO;
            default -> ThongTinSucKhoe.CO_GHI_NHAN;
        };
    }

    private void dienCanhBaoSucKhoe() {
        String diUng=hoSo==null?null:hoSo.getTienSuDiUng(), benh=hoSo==null?null:hoSo.getTienSuBenh();
        String ghiChu=hoSo==null?null:hoSo.getGhiChuCanhBao();
        var trangThaiDiUng=trangThaiSucKhoe(diUng);
        var trangThaiBenh=trangThaiSucKhoe(benh);
        boolean coGhiChu=trangThaiSucKhoe(ghiChu)==ThongTinSucKhoe.CO_GHI_NHAN;
        canhBao.setToolTipText(html("Dị ứng: "+chu(diUng)+"\nTiền sử: "+chu(benh)
                +(coGhiChu?"\nCảnh báo: "+ghiChu:"")));
        String thongTinDiUng="Dị ứng: "+tomTatSucKhoe(diUng,trangThaiDiUng);
        String thongTinBenh="Tiền sử: "+tomTatSucKhoe(benh,trangThaiBenh);
        if(trangThaiDiUng==ThongTinSucKhoe.CO_GHI_NHAN||trangThaiBenh==ThongTinSucKhoe.CO_GHI_NHAN||coGhiChu){
            datCanhBao(thongTinDiUng+"\n"+thongTinBenh+(coGhiChu?"\nCảnh báo: "+tomTat(ghiChu):""),
                    GiaoDienChung.DO,NEN_CANH_BAO,BieuTuongKham.CANH_BAO);
        }else if(trangThaiDiUng==ThongTinSucKhoe.KHONG_CO&&trangThaiBenh==ThongTinSucKhoe.KHONG_CO){
            datCanhBao("Không ghi nhận dị ứng · Không ghi nhận bệnh nền theo khai báo",
                    GiaoDienChung.PHU,NEN_BANG,BieuTuongKham.DA_XAC_NHAN);
        }else{
            datCanhBao(thongTinDiUng+" · "+thongTinBenh,GiaoDienChung.VANG,NEN_CHO,BieuTuongKham.CHUA_GHI_NHAN);
        }
    }

    private static String tomTatSucKhoe(String giaTri, ThongTinSucKhoe trangThai) {
        return switch(trangThai) {
            case CHUA_GHI_NHAN -> "Chưa ghi nhận";
            case KHONG_CO -> "Không ghi nhận";
            case CO_GHI_NHAN -> tomTat(giaTri);
        };
    }

    private void datCanhBao(String noiDung, Color mauChu, Color mauNen, BieuTuongKham loai) {
        canhBao.setText(html(noiDung));
        canhBao.setForeground(mauChu);
        canhBao.setBackground(mauNen);
        canhBao.setIcon(bieuTuong(loai,mauChu));
    }

    private void capNhatChanDoan() {
        chanDoan=KhamBenhBUS.chanDoanTuRang(null,rang);
        chanDoanRang.removeAll();
        rang.stream().sorted(Comparator.comparingInt(TinhTrangRang::soRangFDI)).forEach(r->{
            String chanDoanRangNay=KhamBenhBUS.chanDoanTuRang(null,List.of(r));
            if(chanDoanRangNay.isEmpty())return;
            var ma=nhanMau(Integer.toString(r.soRangFDI()),12,true);
            toNhan(ma,Color.WHITE,XANH_KHAM);
            JPanel moTa=GiaoDienChung.doc();
            themDong(moTa,chuKham(html(r.tinhTrang().strip()),13,true),0);
            if(!chanDoanRangNay.equals("Răng "+r.soRangFDI()+": "+r.tinhTrang().strip()))
                themDong(moTa,chuPhu(html(r.ghiChu().strip())),0);
            var dong=new JPanel(new BorderLayout(10,0));
            dong.setBackground(NEN_RANG);
            dong.setBorder(BorderFactory.createEmptyBorder(7,8,7,8));
            var chip=new JPanel(new GridBagLayout());
            chip.setOpaque(false);
            chip.add(ma);
            dong.add(chip,BorderLayout.WEST);
            dong.add(moTa,BorderLayout.CENTER);
            themDong(chanDoanRang,dong,4);
        });
        if(chanDoanRang.getComponentCount()==0)
            themDong(chanDoanRang,chuPhu("Chưa có chẩn đoán từ sơ đồ răng."),0);
        chanDoanRang.revalidate();
        chanDoanRang.repaint();
    }

    private void dienDichVu() {
        dichVuBang.clearSelection();
        dichVuModel.setRowCount(0);
        dichVuHienThi.clear();
        for (var d:phieu.getDanhSachDichVu()) {
            if(d.getMaKHDTBaoGom()!=null&&donViCuaBuoi.stream().anyMatch(u->
                    u.maDot().equals(d.getMaDotBaoGom())&&u.maDV().equals(d.getDichVu().getMaDV())))continue;
            String phamVi=d.getRang().isEmpty()?Objects.toString(d.getPhamViHam(),"—"):"Răng "
                    +String.join(", ",new TreeSet<>(d.getRang()).stream().map(String::valueOf).toList());
            if(d.dangChoPhacDo()&&!d.isDaThucHien())continue;
            dichVuHienThi.add(d);
            dichVuModel.addRow(new Object[]{d.getDichVu().getTenDV(),phamVi,d.getSoLuong(),
                    ThoiGian.tien(d.getDonGiaApDung()),ThoiGian.tien(d.tinhThanhTien())});
        }
        for(var u:donViCuaBuoi)dichVuModel.addRow(new Object[]{u.ten(),Objects.toString(u.viTri(),"—"),1,
                ThoiGian.tien(u.soTien()),u.daHoanThanh()?"—":ThoiGian.tien(u.soTien())});
        dichVuTrong.setVisible(dichVuModel.getRowCount()==0);
        cuonDichVu.setVisible(dichVuModel.getRowCount()>0);
        int cao=dichVuBang.getTableHeader().getPreferredSize().height
                +Math.min(3,dichVuModel.getRowCount())*dichVuBang.getRowHeight();
        var chieuCao=new Dimension(0,cao);
        cuonDichVu.setPreferredSize(chieuCao);cuonDichVu.setMaximumSize(new Dimension(Integer.MAX_VALUE,chieuCao.height));
        capNhatTien();
    }

    private void capNhatTien(){
        if(phieu==null)return;
        var giaTri=dichVuHienThi.stream().map(ChiTietPhieuKham::tinhThanhTien)
                .reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);
        giaTri=donViCuaBuoi.stream().filter(u->!u.daHoanThanh()).map(DonViDieuTri::soTien)
                .reduce(giaTri,java.math.BigDecimal::add);
        String tien=ThoiGian.tien(giaTri);
        tongDichVu.setText(tien);
    }

    private ChiTietPhieuKham dongDichVu() {
        int i=dichVuBang.getSelectedRow();
        if(i<0)return null;
        int dong=dichVuBang.convertRowIndexToModel(i);
        return dong<dichVuHienThi.size()?dichVuHienThi.get(dong):null;
    }

    private DonViDieuTri donViDangChon(){
        int i=dichVuBang.getSelectedRow();
        if(i<0)return null;
        int viTri=dichVuBang.convertRowIndexToModel(i)-dichVuHienThi.size();
        return viTri>=0&&viTri<donViCuaBuoi.size()?donViCuaBuoi.get(viTri):null;
    }

    private void hoanDichVu(DonViDieuTri u){
        var buoi=cacPhacDo.stream().flatMap(k->k.getCacDot().stream()).filter(d->u.maDot().equals(d.getMaDot()))
                .flatMap(d->d.getCacBuoi().stream()).filter(b->b.thuTu()>u.thuTuBuoi()&&b.maPhieuKham()==null
                        &&b.maLH()==null&&b.trangThaiYeuCau()==null).toList();
        if(buoi.isEmpty()){
            thongBao.setForeground(GiaoDienChung.DO);
            thongBao.setText("Chưa có buổi sau chưa đặt lịch để hoãn dịch vụ.");
            return;
        }
        String[] ten=buoi.stream().map(b->"Buổi "+b.thuTu()+" · "+b.ten()).toArray(String[]::new);
        Object chon=JOptionPane.showInputDialog(this,u.tenKemPhamVi(),"Hoãn dịch vụ",JOptionPane.PLAIN_MESSAGE,null,ten,ten[0]);
        if(chon==null)return;
        var moi=buoi.get(Arrays.asList(ten).indexOf(chon));
        TacVuGUI.chay(this,thongBao,()->{
            bus.hoanDichVu(maPhieu,u.ma(),moi.maBuoi());
            return bus.layPhacDo(maPhieu);
        },ds->{cacPhacDo=ds;taiSoDuPhacDo();});
    }

    private void capNhatDot() {
        var k=cacPhacDo.stream().filter(x->dot==null?Objects.equals(maPhieu,x.getMaPhieuKhamKhoiTao())
                &&x.getTrangThai()!=TrangThaiKeHoach.DA_HUY:x.getMaKHDT().equals(dot.maKHDT())).findFirst().orElse(null);
        cardPhacDo.setVisible(dot!=null||k!=null&&k.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN);
        suaPhacDo.setVisible(k!=null&&phien!=null&&k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN
                &&k.getLucChotGia()!=null&&k.getMaNhaSiLap().equals(phien.getTaiKhoan().getNhanVien().getMaNV()));
        var d=k==null||dot==null?null:k.getCacDot().stream()
                .filter(x->dot.maDot().equals(x.getMaDot())).findFirst().orElse(null);
        var buoi=d==null?null:d.getCacBuoi().stream().filter(b->maPhieu.equals(b.maPhieuKham())).findFirst().orElse(null);
        theoDoiBuoi.setVisible(buoi!=null&&buoi.theoDoi()!=null);
        if(theoDoiBuoi.isVisible())theoDoiBuoi.setText(html(buoi.tenLoai()+" · "+buoi.ten()+"\n"+noiDungTheoDoi(buoi.theoDoi())));
        dichVuTrong.setText(buoi!=null&&buoi.theoDoi()!=null&&buoi.dichVu().isEmpty()
                ?"Buổi tái khám kiểm tra. Chưa có dịch vụ tính phí.":"Chưa có dịch vụ. Thêm dịch vụ sau khi khám và chẩn đoán.");
        phacDoNut.setVisible(!cacPhacDo.isEmpty()&&(!suaDuoc||!cardPhacDo.isVisible()));
        var dangDieuTri=cacPhacDo.stream().filter(x->x.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&x.getLucChotGia()!=null).toList();
        canhBaoPhacDo.setVisible(suaDuoc&&dot==null&&!dangDieuTri.isEmpty());
        batDauBuoi.setEnabled(!buoiCoTheTiepTuc().isEmpty());
        if(dangDieuTri.size()==1){
            var keHoach=dangDieuTri.getFirst();
            var ds=keHoach.getCacDot().stream().flatMap(x->x.getCacBuoi().stream()).toList();
            var so=taiChinhPhacDo.get(keHoach.getMaKHDT());
            tomTatPhacDo.setText(html(keHoach.getTen()+" · "+ds.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count()
                    +"/"+ds.size()+" buổi"+(so==null?"":" · Còn lại "+hienSoDu(so))));
        }else tomTatPhacDo.setText(dangDieuTri.size()+" phác đồ đang thực hiện");
        huyLienKet.setVisible(suaDuoc&&dot!=null&&buoi!=null);
        huyLienKet.setEnabled(huyLienKet.isVisible()&&!"DA_DEN".equals(buoi.trangThaiLich())
                &&(buoi.theoDoi()==null||buoi.theoDoi().ketQua()==null)
                &&phieu.getDanhSachDichVu().stream().noneMatch(dv->dv.getMaKHDTBaoGom()!=null&&dv.isDaThucHien()));
        if(!cardPhacDo.isVisible())return;

        String tenKeHoach=k==null?dot.tenKeHoach():k.getTen();
        tenPhacDo.setText(html(tenKeHoach));
        var trangThai=k==null?TrangThaiKeHoach.valueOf(dot.trangThaiKeHoach()):k.getTrangThai();
        String tenTrangThai=k==null?trangThai.toString():PhacDoPanel.trangThai(k);
        datTrangThai(trangThaiPhacDo,tenTrangThai);
        if(buoi!=null){
            thongTinDot.setText(html("Đợt "+d.getThuTu()+" · Buổi "+buoi.thuTu()+"/"+d.getCacBuoi().size()+" — "+buoi.ten()));
        }else{
            thongTinDot.setText(html(dot==null?"Lượt này chưa liên kết buổi điều trị.":dot.tenDot()));
        }
        var cacBuoi=k==null?List.<BuoiDieuTri>of():k.getCacDot().stream().flatMap(x->x.getCacBuoi().stream()).toList();
        int xong=(int)cacBuoi.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
        soBuoi.setText(xong+"/"+cacBuoi.size()+" buổi");
        tienDoPhacDo.setMaximum(Math.max(1,cacBuoi.size()));
        tienDoPhacDo.setValue(xong);
        int daDen=buoi==null?0:cacBuoi.indexOf(buoi)+1;
        var tiepTheo=cacBuoi.stream().skip(daDen).filter(b->!b.hoanThanhChuyenMon()).findFirst();
        buoiTiepTheo.setText(html(tiepTheo.map(b->"Tiếp theo: "+b.ten()).orElse(" ")));
        buoiTiepTheo.setVisible(tiepTheo.isPresent());

        var so=k==null?null:taiChinhPhacDo.get(k.getMaKHDT());
        var tong=so!=null&&so.giaThoaThuan()!=null?so.giaThoaThuan():k==null?null:k.getChiPhiDuKien();
        String conLai="—";
        if(so!=null&&so.giaThoaThuan()!=null){
            try{conLai=ThoiGian.tien(so.conLai());}
            catch(IllegalArgumentException loi){conLai="Cần đối soát";}
        }
        soLieuPhacDo.removeAll();
        soLieuPhacDo.add(oChiPhi("Tổng chi phí",tong==null?"—":ThoiGian.tien(tong)));
        soLieuPhacDo.add(oChiPhi("Đã thanh toán",so==null?"—":ThoiGian.tien(so.daThu())));
        soLieuPhacDo.add(oChiPhi("Còn lại",conLai));
        soLieuPhacDo.revalidate();
        soLieuPhacDo.repaint();
        capNhatTien();
    }

    private BuoiDieuTri buoiCuaDot(){
        return cacPhacDo.stream().flatMap(k->k.getCacDot().stream()).flatMap(d->d.getCacBuoi().stream())
                .filter(b->maPhieu.equals(b.maPhieuKham())).findFirst().orElse(null);
    }

    private void moGhiNhanRang(){
        if(!suaDuoc) return;
        var banDau=List.copyOf(rang);
        var form=new GhiNhanRangPanel(banDau,rangLichSu);
        var d=dialog("Ghi nhận tình trạng răng",form,false);
        form.huy.addActionListener(e->d.dispose());
        form.luu.addActionListener(e->{try{
            var moi=form.duLieu();
            if(banDau.equals(moi)){d.dispose();return;}
            TacVuGUI.chay(form,form.bao,()->rangBUS.luuBanGhi(maPhieu,banDau,moi),ds->{
                rang=ds;capNhatChanDoan();d.dispose();bao("Đã lưu ghi nhận răng.");
            });
        }catch(IllegalArgumentException ex){form.bao.setText(ex.getMessage());}});
        d.setVisible(true);
    }

    private void moDichVu(ChiTietPhieuKham dan){
        if(!suaDuoc)return;
        record PhamViLuot(DotDieuTriDAO.LienKet dot,List<KhamBenhBUS.PhamViDot> dichVu) {}
        TacVuGUI.chay(this,thongBao,()->{
            var hienTai=bus.dotCuaLuot(maPhieu);
            return new PhamViLuot(hienTai,hienTai==null?List.of():bus.layPhamViDot(maPhieu));
        },luot->{
            if(!Objects.equals(dot,luot.dot())){dot=luot.dot();danhDauDot=false;capNhatDot();}
            moDichVu(dan,luot.dichVu(),null,null);
        });
    }

    private void moDichVu(ChiTietPhieuKham dan,List<KhamBenhBUS.PhamViDot> ds,
                          KhamBenhBUS.DichVuThucTe napLai,BuoiDieuTri buoiChoGan) {
        var form=new DichVuLanKhamPanel(danhMuc,dan,dot!=null||buoiChoGan!=null,rang,rangLichSu);
        form.dienTheoPhacDo(ds);
        if(napLai!=null){form.napLuaChon(napLai);form.baoLoi().setText("Buổi đã chọn: "+buoiChoGan.ten());}
        JDialog d = dialog(dan==null?"Thêm dịch vụ":"Sửa dịch vụ",form,false);
        form.vuaNoiDung(d);
        form.khiLuu(()->{
            try {
                var duLieu=form.dichVu();
                if(form.boSungPhacDo()){
                    moBoSungPhacDo(d,form,duLieu);
                    return;
                }
                if(form.taoPhacDoMoi()){
                    moPhacDoTuDichVu(d,form.duKienPhacDo(duLieu),duLieu.ghiChu(),null,false,duLieu.ghiNhan(),d::dispose);
                    return;
                }
                if(form.chonPhacDoHienCo()){
                    chonBuoiHienCo(d,form,duLieu);
                    return;
                }
                boolean ganBuoi=buoiChoGan!=null&&duLieu.trongGoi();
                TacVuGUI.chay(form,form.baoLoi(),()->ganBuoi?bus.luuDichVuThucTe(maPhieu,duLieu,buoiChoGan.maDot(),
                        buoiChoGan.maBuoi()):bus.luuDichVuThucTe(maPhieu,duLieu),moi->{
                    phieu.setDanhSachDichVu(moi);
                    capNhatRangDaLuu(duLieu.ghiNhan());
                    dienDichVu(); d.dispose();
                    bao(dan==null?"Đã lưu dịch vụ của lượt khám.":"Đã cập nhật dịch vụ của lượt khám.");
                    if(ganBuoi)napThongTinDot();
                });
            } catch(IllegalArgumentException e) { form.baoLoi().setText(e.getMessage()); }
        },d::dispose);
        d.setVisible(true);
    }

    private void napThongTinDot(){
        record DaGan(DotDieuTriDAO.LienKet dot,List<KeHoachDieuTri> keHoach){}
        TacVuGUI.chay(this,thongBao,()->new DaGan(bus.dotCuaLuot(maPhieu),bus.layPhacDo(maPhieu)),x->{
            if(!Objects.equals(dot,x.dot()))danhDauDot=false;
            dot=x.dot();cacPhacDo=x.keHoach();capNhatDot();
            bao("Đã liên kết buổi và ghi dịch vụ vào phác đồ.");
        });
    }

    private void moPhacDoTuDichVu(Window chu,DongBaoGiaDieuTri dong,String ghiChu,ChiTietPhieuKham chuyen,
                                 boolean daLam,List<TinhTrangRang> ghiNhan,Runnable dongFormCu){
        var moiRang=new TreeMap<Integer,TinhTrangRang>();
        rang.forEach(r->moiRang.put(r.soRangFDI(),r));
        ghiNhan.forEach(r->moiRang.put(r.soRangFDI(),r));
        var chanDoanMoi=KhamBenhBUS.chanDoanTuRang(chanDoanDaNhap,List.copyOf(moiRang.values()));
        var rangHienThi=new TreeMap<Integer,TinhTrangRang>();
        rangLichSu.forEach(r->rangHienThi.put(r.soRangFDI(),r));rangHienThi.putAll(moiRang);
        var p=new BaoGiaPhacDoPanel(null,danhMuc,List.copyOf(rangHienThi.values()),phieu.getNhaSi().getHoTen(),false,
                phieu.getBenhNhan().getHoTen(),maPhieu,phieu.getNgayKham(),chanDoanMoi);
        p.dienTuDichVu(dong,ghiChu,daLam,chuyen==null?List.of():List.of(chuyen));
        var kh=new KeHoachDieuTriBUS(phien);
        var nguon=new KeHoachDieuTriBUS.TuLuotKham(chuyen==null?null:chuyen.getMaCTPK(),daLam,ghiNhan);
        PhacDoPanel.moFormBaoGia(chu,p,chuyen==null?"Tạo phác đồ từ dịch vụ":"Chuyển sang phác đồ",
                (input,gui)->kh.luuBaoGia(maPhieu,input,gui,false,nguon),moi->{
                    dongFormCu.run();
                    record LucLuu(PhieuKham p,List<TinhTrangRang> rang,List<KeHoachDieuTri> keHoach,DotDieuTriDAO.LienKet dot){}
                    TacVuGUI.chay(this,thongBao,()->new LucLuu(bus.layPhieu(maPhieu),rangBUS.lay(maPhieu,maPhieu),bus.layPhacDo(maPhieu),bus.dotCuaLuot(maPhieu)),x->{
                        phieu.setDanhSachDichVu(x.p().getDanhSachDichVu());rang=x.rang();cacPhacDo=x.keHoach();dot=x.dot();
                        capNhatChanDoan();dienDichVu();capNhatDot();taiSoDuPhacDo();
                        bao(moi.getTrangThai()==TrangThaiKeHoach.NHAP?"Đã lưu bản nháp phác đồ.":"Đã xác nhận phác đồ.");
                    });
                });
    }

    private void taiSoDuPhacDo(){
        if(cacPhacDo.isEmpty())return;
        record DuLieu(List<SoDuKeHoach> soDu,List<DonViDieuTri> donVi){}
        TacVuGUI.chay(this,thongBao,()->new DuLieu(bus.laySoDuPhacDo(maPhieu),bus.layDonViCuaBuoi(maPhieu)),ds->{
            taiChinhPhacDo.clear();
            for(var so:ds.soDu())taiChinhPhacDo.put(so.maKHDT(),so);
            donViCuaBuoi=ds.donVi();
            ketQuaBuoi.keySet().retainAll(donViCuaBuoi.stream().map(DonViDieuTri::ma).toList());
            dienDichVu();
            capNhatDot();
        });
    }

    private record DotBoSung(DotDieuTri dot,BuoiDieuTri buoi){
        @Override public String toString(){return "Đợt "+dot.getThuTu()+" · "+dot.getTen()+" / "+buoi.ten();}
    }

    private void capNhatRangDaLuu(List<TinhTrangRang> ghiNhan){
        if(ghiNhan.isEmpty())return;
        var moi=new TreeMap<Integer,TinhTrangRang>();
        rang.forEach(r->moi.put(r.soRangFDI(),r));
        ghiNhan.forEach(r->moi.put(r.soRangFDI(),r));
        rang=List.copyOf(moi.values());
        capNhatChanDoan();
    }

    private void moBoSungPhacDo(JDialog d,DichVuLanKhamPanel form,KhamBenhBUS.DichVuThucTe input){
        var k=dot==null?null:cacPhacDo.stream().filter(x->dot.maKHDT().equals(x.getMaKHDT())).findFirst().orElse(null);
        if(k==null||!k.isTinhTheoDonVi()||k.getLucChotGia()==null){
            form.baoLoi().setText("Chỉ bổ sung vào phác đồ theo đơn vị đã xác nhận.");
            return;
        }
        var baoGia=form.duKienPhacDo(input);
        var luaChon=new ArrayList<Object>();
        for(var dot:k.getCacDot())for(var b:dot.getCacBuoi())
            if(KeHoachDieuTriBUS.nhanDichVuBoSung(dot,b,maPhieu,input.maDV()))luaChon.add(new DotBoSung(dot,b));
        luaChon.add("Tạo đợt bổ sung");
        var chon=JOptionPane.showInputDialog(d,"Chọn buổi và đợt cho dịch vụ "+baoGia.ten()+".",
                "Bổ sung vào phác đồ",JOptionPane.PLAIN_MESSAGE,null,luaChon.toArray(),luaChon.getFirst());
        if(chon==null)return;
        var kh=new KeHoachDieuTriBUS(phien);
        java.util.function.Consumer<KeHoachDieuTri> xong=moi->{
            cacPhacDo=cacPhacDo.stream().map(x->x.getMaKHDT().equals(moi.getMaKHDT())?moi:x).toList();
            d.dispose();capNhatDot();taiSoDuPhacDo();
            bao("Đã lưu bổ sung phác đồ. Ghi nhận dịch vụ thực tế sau khi thực hiện.");
        };
        if(chon instanceof DotBoSung den){
            if(!PhacDoPanel.xacNhanDieuChinh(d,k,baoGia.thanhTien()))return;
            TacVuGUI.chay(form,form.baoLoi(),()->kh.boSungVaoDot(maPhieu,k.getMaKHDT(),den.buoi().maBuoi(),
                    k.getCapNhat(),baoGia,input.ghiNhan()),moi->{
                capNhatRangDaLuu(input.ghiNhan());
                xong.accept(moi);
            });
        }else{
            var p=new BaoGiaPhacDoPanel(k,danhMuc,rang,phieu.getNhaSi().getHoTen(),true,phieu.getBenhNhan().getHoTen(),
                    maPhieu,phieu.getNgayKham(),chanDoan);
            p.dienTuDichVu(baoGia,input.ghiChu(),false,List.of());
            var nguon=new KeHoachDieuTriBUS.TuLuotKham(null,false,input.ghiNhan());
            PhacDoPanel.moFormBaoGia(d,p,"Tạo đợt bổ sung",(nhap,gui)->kh.luuBaoGia(maPhieu,nhap,gui,true,nguon),moi->{
                capNhatRangDaLuu(input.ghiNhan());
                xong.accept(moi);
            });
        }
    }

    private void chonBuoiHienCo(JDialog d,DichVuLanKhamPanel form,KhamBenhBUS.DichVuThucTe duLieu){
        if(dot!=null){form.baoLoi().setText("Phiếu đã có buổi điều trị. Chọn Thuộc đợt điều trị đang chọn.");return;}
        record LuaChon(String ten,DotDieuTri dot,BuoiDieuTri buoi){
            @Override public String toString(){return ten+" · "+dot.getTen()+" · "+buoi.ten();}
        }
        TacVuGUI.chay(form,form.baoLoi(),()->bus.layPhacDo(maPhieu),keHoach->{
            var ds=new ArrayList<LuaChon>();
            for(var k:keHoach)if(k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN){
                for(var dot:k.getCacDot())if(KhamBenhBUS.denThuTu(k,dot)&&dot.getTrangThai()!=TrangThaiDot.HOAN_THANH&&!dot.isChoXacNhanPhatSinh()
                        &&dot.getBaoGia().stream().anyMatch(r->r.maDV().equals(duLieu.maDV())&&r.rang().containsAll(duLieu.rang())
                        &&Objects.equals(r.ham(),duLieu.phamViHam())&&r.soLuong()>=duLieu.soLuong())){
                    var b=KhamBenhBUS.buoiChoBatDau(dot);
                    if(b!=null&&b.dichVu().contains(duLieu.maDV()))
                        ds.add(new LuaChon(k.getTen(),dot,b));
                }
            }
            if(ds.isEmpty()){form.baoLoi().setText("Không có buổi đã xác nhận chi phí phù hợp với dịch vụ và phạm vi đã chọn.");return;}
            var chon=(LuaChon)JOptionPane.showInputDialog(d,"Chọn buổi điều trị để liên kết với phiếu hiện tại.",
                    "Chọn phác đồ hiện có",JOptionPane.PLAIN_MESSAGE,null,ds.toArray(),ds.getFirst());
            if(chon==null)return;
            if(chon.buoi().maLH()!=null&&!"DA_HUY".equals(chon.buoi().trangThaiLich())){
                form.baoLoi().setText("Buổi đã có lịch hẹn. Dùng Tiếp tục phác đồ để xác nhận thực hiện sớm.");
                return;
            }
            var dsPhamVi=chon.dot().getBaoGia().stream().filter(r->chon.buoi().dichVu().contains(r.maDV()))
                    .map(r->new KhamBenhBUS.PhamViDot(r,r.rang(),r.soLuong())).toList();
            d.dispose();
            moDichVu(null,dsPhamVi,duLieu,chon.buoi());
        });
    }

    private JPanel noiCuon(JPanel noi) {
        JPanel tren=new JPanel(new BorderLayout()){
            @Override public Dimension getPreferredSize(){
                var d=super.getPreferredSize();
                if(getParent() instanceof JViewport v&&v.getExtentSize().width>0)d.width=v.getExtentSize().width;
                return d;
            }
        };
        tren.setOpaque(false);
        tren.add(noi,BorderLayout.NORTH);
        JPanel khung=new JPanel(new BorderLayout());
        khung.add(cuon(tren));
        return khung;
    }

    private void moHoSo() {
        if(phieu==null)return;
        var noi=GiaoDienChung.doc();
        var khung=noiCuon(noi);
        var d=dialog("Hồ sơ bệnh án",khung,true);
        var benhNhan=phieu.getBenhNhan();
        var benh=vanBan(3); var diUng=vanBan(2); var luuY=vanBan(2);
        var sua=nutKham("Chỉnh sửa",false); var luu=nutKham("Lưu thay đổi",true);
        var huy=nutKham("Hủy",false); var dong=nutKham("Đóng",false);
        var bao=chuPhu(" ");
        khung.add(haiDau(bao,hangNut(huy,luu,dong)),BorderLayout.SOUTH);
        java.util.function.Consumer<Boolean> cheDo=edit->{
            noi.removeAll();
            themDong(noi,chuKham(html(benhNhan.getHoTen()),20,true),4);
            themDong(noi,chuPhu(benhNhan.getMaBN()+" · "+benhNhan.getSoDienThoai()),14);
            sua.setVisible(!edit&&suaDuoc&&hoSo!=null);
            themDong(noi,haiDau(chuKham("Thông tin sức khỏe",17,true),sua),8);
            var nhan=List.of("Tiền sử bệnh","Dị ứng","Cảnh báo");
            var o=List.of(benh,diUng,luuY);
            for(int n=0;n<3;n++){
                String giaTri=hoSo==null?"":switch(n){case 0->hoSo.getTienSuBenh();case 1->hoSo.getTienSuDiUng();default->hoSo.getGhiChuCanhBao();};
                o.get(n).setText(giaTri);
                var card=theKham();
                if(edit)card.add(truong(nhan.get(n),o.get(n)));
                else{
                    var value=chuKham(html(chu(giaTri)),14,false);
                    if(n>0&&giaTri!=null&&!giaTri.isBlank())value.setForeground(GiaoDienChung.VANG);
                    card.add(chuPhu(nhan.get(n)),BorderLayout.NORTH);card.add(value);
                }
                themDong(noi,card,10);
            }
            huy.setVisible(edit);luu.setVisible(edit);dong.setVisible(!edit);
            noi.revalidate();noi.repaint();
        };
        cheDo.accept(false);
        sua.addActionListener(e->{bao.setText(" ");cheDo.accept(true);});
        huy.addActionListener(e->{bao.setText(" ");cheDo.accept(false);});
        dong.addActionListener(e->d.dispose());
        khung.putClientProperty("choDong",(java.util.function.BooleanSupplier)()->!luu.isVisible()
                ||benh.getText().equals(Objects.toString(hoSo.getTienSuBenh(),""))
                &&diUng.getText().equals(Objects.toString(hoSo.getTienSuDiUng(),""))
                &&luuY.getText().equals(Objects.toString(hoSo.getGhiChuCanhBao(),""))
                ||xacNhan(d,"Bỏ thay đổi chưa lưu trong hồ sơ bệnh án?"));
        luu.addActionListener(e->{
            String b=benh.getText(),a=diUng.getText(),c=luuY.getText();
            TacVuGUI.chay(khung,bao,()->bus.luuTienSu(maPhieu,hoSo,b,a,c),moi->{
                hoSo=moi;dienDaiBenhNhan();cheDo.accept(false);bao.setText("Đã lưu thay đổi.");
            });
        });
        d.setVisible(true);
    }

    private void moLichSu() {
        var noi=GiaoDienChung.doc();
        var ds=lichSu.stream().filter(x->!maPhieu.equals(x.getMaPhieuKham())&&x.getTrangThaiKham()==TrangThaiKham.DA_KHAM)
                .sorted(Comparator.comparing(PhieuKham::getNgayKham).thenComparing(PhieuKham::getThoiDiemTiepNhan,Comparator.nullsFirst(Comparator.naturalOrder())).thenComparing(PhieuKham::getMaPhieuKham).reversed()).toList();
        themDong(noi,chuKham(html(phieu.getBenhNhan().getHoTen()),19,true),4);
        themDong(noi,chuPhu(phieu.getBenhNhan().getMaBN()+" · "+ds.size()+" lần khám trước đây"),14);
        if(ds.isEmpty())themDong(noi,chuPhu("Chưa có lịch sử khám."),0);
        for(var x:ds){
            var card=theKham();var ct=GiaoDienChung.doc();
            String tenPhieu=x.getNgayKham().format(ngay)+"   ·   "+x.getMaPhieuKham();
            var nut=nutKham(tenPhieu,false);
            nut.setHorizontalAlignment(SwingConstants.LEFT);
            card.add(nut,BorderLayout.NORTH);card.add(ct);
            if(x.getNhaSi()!=null)themDong(ct,muc("Nha sĩ",x.getNhaSi().getHoTen()),6);
            if(x.getTinhTrangLamSan()!=null&&!x.getTinhTrangLamSan().isBlank())themDong(ct,muc("Tình trạng lâm sàng",x.getTinhTrangLamSan()),6);
            if(x.getChanDoan()!=null&&!x.getChanDoan().isBlank())themDong(ct,muc("Chẩn đoán",x.getChanDoan()),6);
            for(var dv:x.getDanhSachDichVu()){
                String pv=dv.getRang().isEmpty()?Objects.toString(dv.getPhamViHam(),""):BoChonPhamViRang.dinhDang(dv.getRang());
                themDong(ct,muc("Dịch vụ đã ghi nhận",dv.getDichVu().getTenDV()+" × "+dv.getSoLuong()+"  "+pv),4);
            }
            for(var k:cacPhacDo)for(var dot:k.getCacDot())for(var b:dot.getCacBuoi())
                if(x.getMaPhieuKham().equals(b.maPhieuKham())){
                    themDong(ct,muc(k.getTen(),dot.getTen()+" · "+b.ten()),4);
                    if(b.theoDoi()!=null&&b.theoDoi().ketQua()!=null)themDong(ct,muc("Kết quả theo dõi",
                            (b.theoDoi().ketQua().daKiemTra()?"Đã kiểm tra":"Chưa kiểm tra")+" · "+
                            Objects.toString(b.theoDoi().ketQua().ghiNhan(),"")),4);
                }
            if(x.getGhiChu()!=null&&!x.getGhiChu().isBlank())themDong(ct,muc("Ghi chú điều trị",x.getGhiChu()),4);
            ct.setVisible(x==ds.getFirst());
            nut.setIcon(UIManager.getIcon(ct.isVisible()?"Tree.expandedIcon":"Tree.collapsedIcon"));
            nut.addActionListener(e->{ct.setVisible(!ct.isVisible());nut.setIcon(UIManager.getIcon(ct.isVisible()?"Tree.expandedIcon":"Tree.collapsedIcon"));noi.revalidate();noi.repaint();});
            themDong(noi,card,10);
        }
        var khung=noiCuon(noi);
        var d=dialog("Lịch sử khám",khung,true);
        var dong=nutKham("Đóng",false);dong.addActionListener(e->d.dispose());
        khung.add(haiDau(null,hangNut(dong)),BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private record BuoiTiepTuc(KeHoachDieuTri keHoach,DotDieuTri dot,BuoiDieuTri buoi){}

    private List<BuoiTiepTuc> buoiCoTheTiepTuc(){
        var ds=new ArrayList<BuoiTiepTuc>();
        for(var k:cacPhacDo){
            if(k.getLucChotGia()==null||k.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN)continue;
            for(var d:k.getCacDot()){
                var b=KhamBenhBUS.buoiChoBatDau(d);
                if(b!=null&&KhamBenhBUS.denThuTu(k,d))ds.add(new BuoiTiepTuc(k,d,b));
            }
        }
        return ds;
    }

    private static String hienSoDu(SoDuKeHoach so){
        try{var con=so.conLai();return con==null?"—":ThoiGian.tien(con);}
        catch(IllegalArgumentException loi){return "Cần đối soát";}
    }

    private void tiepTucPhacDo(){
        var ds=buoiCoTheTiepTuc();
        if(!suaDuoc||dot!=null||ds.isEmpty())return;
        var phacDo=new JComboBox<>(ds.stream().map(x->x.keHoach().getTen()).toArray(String[]::new));
        var tomTat=GiaoDienChung.doc();
        var root=new JPanel(new BorderLayout(0,8));
        var noi=GiaoDienChung.doc();
        themDong(noi,PhongCachLichHen.oNhap("Phác đồ của bệnh nhân",phacDo),10);
        themDong(noi,tomTat,0);
        var vuot=noiCuon(noi);
        root.add(vuot);
        root.add(chuKham("Tiếp tục phác đồ điều trị",21,true),BorderLayout.NORTH);
        var bao=chuPhu(" ");
        var huy=nutKham("Hủy",false);
        var dongY=nutKham("Tiếp tục điều trị",true);
        var chan=haiDau(bao,hangNut(huy,dongY));
        root.add(chan,BorderLayout.SOUTH);
        var modal=dialog("Tiếp tục phác đồ điều trị",root,false);
        modal.setContentPane(root);
        root.setBorder(BorderFactory.createEmptyBorder(16,18,14,18));
        Runnable hien=()->{
            var chon=ds.get(phacDo.getSelectedIndex());
            tomTat.removeAll();
            var so=taiChinhPhacDo.get(chon.keHoach().getMaKHDT());
            if(so!=null){
                var tien=new JPanel(new GridLayout(1,3,8,0));tien.setOpaque(false);
                tien.add(oChiPhi("Tổng chi phí",so.giaThoaThuan()==null?"—":ThoiGian.tien(so.giaThoaThuan())));
                tien.add(oChiPhi("Đã thanh toán",ThoiGian.tien(so.daThu())));
                tien.add(oChiPhi("Còn lại",hienSoDu(so)));
                themDong(tomTat,tien,10);
            }
            for(var dot:chon.keHoach().getCacDot()){
                themDong(tomTat,chuKham(html("Đợt "+dot.getThuTu()+" · "+dot.getTen()),15,true),5);
                for(var b:dot.getCacBuoi()){
                    boolean dangChon=b.maBuoi().equals(chon.buoi().maBuoi());
                    String ngayLich=b.ngayHen()!=null?b.ngayHen().format(ngay)+" "+b.gioHen():
                            b.tuNgay()!=null?b.tuNgay().format(ngay):"Chưa có ngày dự kiến";
                    String trangThai=b.hoanThanhChuyenMon()?"Đã hoàn thành":b.maPhieuKham()!=null?b.tenTrangThaiKham():b.tenTrangThaiLich();
                    themDong(tomTat,chuKham(html("Buổi "+b.thuTu()+" · "+b.ten()+" · "+trangThai+" · "+ngayLich
                            +(dangChon?" · Sử dụng phiếu hiện tại":"")),13,dangChon),4);
                    for(var dv:dot.getBaoGia())if(b.dichVu().contains(dv.maDV())){
                        var rangBuoi=b.phamVi().stream().filter(r->dv.maDV().equals(r.maDV())&&r.rang()>0)
                                .map(BuoiDieuTri.PhamVi::rang).toList();
                        String phamVi=rangBuoi.isEmpty()?Objects.toString(dv.hienThiPhamVi(),""):BoChonPhamViRang.dinhDang(rangBuoi);
                        BigDecimal gia=dv.thanhTien();
                        if(!rangBuoi.isEmpty()){
                            gia=BigDecimal.ZERO;
                            for(int r:rangBuoi){
                                var donGia=dv.giaRang().getOrDefault(r,dv.donGia());
                                if(donGia==null){gia=null;break;}
                                gia=gia.add(donGia);
                            }
                        }
                        themDong(tomTat,chuPhu(html(dv.ten()+(phamVi.isBlank()?"":" · "+phamVi)
                                +" · "+(gia==null?"Chờ chốt giá":ThoiGian.tien(gia)))),4);
                    }
                    if(b.theoDoi()!=null)themDong(tomTat,chuPhu(html(noiDungTheoDoi(b.theoDoi()))),5);
                }
            }
            tomTat.revalidate();tomTat.repaint();
        };
        hien.run();
        int chieuCao=tomTat.getPreferredSize().height+chan.getPreferredSize().height+170;
        modal.setSize(Math.min(690,modal.getWidth()),Math.min(modal.getHeight(),Math.clamp(chieuCao,390,560)));
        modal.setLocationRelativeTo(this);
        phacDo.addActionListener(e->hien.run());
        huy.addActionListener(e->modal.dispose());
        dongY.addActionListener(e->{
            var chon=ds.get(phacDo.getSelectedIndex());
            var b=chon.buoi();
            boolean som=b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich());
            if(som&&phieu.getMaLH()!=null){
                bao.setText("Phiếu từ lịch hẹn khác. Báo lễ tân kiểm tra lịch của buổi.");
                return;
            }
            boolean coDongCoTheThay=phieu.getDanhSachDichVu().stream().anyMatch(dv->!dv.isDaThucHien()
                    &&dv.getMaKHDTBaoGom()==null&&b.dichVu().contains(dv.getDichVu().getMaDV()));
            boolean thay=coDongCoTheThay&&JOptionPane.showConfirmDialog(modal,
                    "Cho phép thay dòng tính riêng chưa thực hiện nếu trùng đúng dịch vụ và phạm vi?",
                    "Dịch vụ đã ghi nhận",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
            String lyDo=PhacDoPanel.lyDoThucHienSom(modal,b);
            if(lyDo==null||som&&lyDo.isBlank())return;
            TacVuGUI.chay(root,bao,()->{
                bus.tiepTucPhacDo(maPhieu,chon.dot().getMaDot(),b.maBuoi(),som?b.maLH():null,lyDo,thay);
                return true;
            },ok->{modal.dispose();napPhacDoSauLienKet("Đã liên kết buổi điều trị.");});
        });
        modal.setVisible(true);
    }

    private void huyLienKetBuoi(){
        var b=buoiCuaDot();
        if(b==null||!xacNhan(this,"Hủy liên kết phiếu hiện tại với "+b.ten()+"?"))return;
        TacVuGUI.chay(this,thongBao,()->bus.huyLienKet(maPhieu,b.maBuoi()),moi->{
            phieu.setDanhSachDichVu(moi);
            napPhacDoSauLienKet("Đã hủy liên kết buổi điều trị.");
        });
    }

    private void napPhacDoSauLienKet(String tin){
        record DuLieu(PhieuKham phieu,DotDieuTriDAO.LienKet dot,List<KeHoachDieuTri> phacDo,
                List<DonViDieuTri> donVi,List<SoDuKeHoach> soDu){}
        TacVuGUI.chay(this,thongBao,()->new DuLieu(bus.layPhieu(maPhieu),bus.dotCuaLuot(maPhieu),
                bus.layPhacDo(maPhieu),bus.layDonViCuaBuoi(maPhieu),bus.laySoDuPhacDo(maPhieu)),moi->{
            phieu.setDanhSachDichVu(moi.phieu().getDanhSachDichVu());dot=moi.dot();cacPhacDo=moi.phacDo();
            donViCuaBuoi=moi.donVi();taiChinhPhacDo.clear();
            moi.soDu().forEach(s->taiChinhPhacDo.put(s.maKHDT(),s));
            danhDauDot=false;ketQuaBuoi.clear();ketQuaTheoDoi=null;
            dienDichVu();capNhatDot();bao(tin);
        });
    }

    private void moPhacDo() { moPhacDo(suaDuoc); }

    private void moPhacDo(boolean choSua) {
        var rangDaLuu=new TreeMap<Integer,TinhTrangRang>();
        rangLichSu.forEach(r->rangDaLuu.put(r.soRangFDI(),r));
        rang.forEach(r->rangDaLuu.put(r.soRangFDI(),r));
        PhacDoPanel p=new PhacDoPanel(phien,phieu,chanDoan,choSua,danhMuc,List.copyOf(rangDaLuu.values()),
                dot,danhDauDot,moi->{
            dot=moi;danhDauDot=false;capNhatDot();dienDichVu();
        },chon->{danhDauDot=chon;capNhatDot();},ds->{cacPhacDo=ds;capNhatDot();});
        var hop=dialog("Phác đồ điều trị",p,false);
        hop.setContentPane(p);
        p.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        Rectangle vung=hop.getGraphicsConfiguration().getBounds();
        hop.setSize(Math.min(1210,vung.width-36),Math.min(725,vung.height-54));
        hop.setLocationRelativeTo(this);
        hop.setVisible(true);
        if(p.canNapLai())napPhacDoSauLienKet(" ");
    }

    private void chinhSuaPhacDo(){
        var k=cacPhacDo.stream().filter(x->dot==null?Objects.equals(maPhieu,x.getMaPhieuKhamKhoiTao()):
                dot.maKHDT().equals(x.getMaKHDT())).findFirst().orElse(null);
        if(k==null)return;
        var kh=new KeHoachDieuTriBUS(phien);
        var tc=new TaiChinhKeHoachBUS(phien);
        record DuLieuChinhSua(Set<String> sua,TaiChinhKeHoachBUS.ChiTietGoi thu){}
        TacVuGUI.chay(this,thongBao,()->new DuLieuChinhSua(kh.dichVuDuocSua(maPhieu,k.getMaKHDT()),
                tc.chiTietTheoPhieu(maPhieu,k.getMaKHDT())),ds->{
            var p=new BaoGiaPhacDoPanel(k,danhMuc,rang,phieu.getNhaSi().getHoTen(),false,phieu.getBenhNhan().getHoTen(),
                    maPhieu,phieu.getNgayKham(),chanDoan);
            p.choCapNhatDichVu(ds.sua(),ds.thu().tong(),ds.thu().thuTheoDichVu());
            PhacDoPanel.moFormBaoGia(SwingUtilities.getWindowAncestor(this),p,"Chỉnh sửa phác đồ",
                    (nhap,gui)->kh.chinhSuaDaXacNhan(maPhieu,nhap,p.thayDoiDichVu()),
                    moi->napPhacDoSauLienKet("Đã lưu chỉnh sửa phác đồ."));
        });
    }

    private void luuBanNhap() {
        var b=banNhap();
        TacVuGUI.chay(this,thongBao,()->bus.luuNhap(maPhieu,b),so->{
            phieu.setPhienBanNhap(so);banDaLuu=banNhap();bao("Đã lưu nháp.");
        });
    }

    private KhamBenhBUS.BanNhap banNhap() {
        return new KhamBenhBUS.BanNhap(phieu.getPhienBanNhap(),lamSan.getText(),chanDoanDaNhap,ghiChu.getText());
    }

    private void kiemTra() {
        var b=banNhap();
        TacVuGUI.chay(this,thongBao,()->bus.xemTruoc(maPhieu,b,false),tt->moHoanTat(b,tt));
    }

    private final JCheckBox canTaiKham=new JCheckBox("Bệnh nhân cần tái khám");
    private final JTextField noiDungTaiKham=new JTextField(),phutTaiKham=new JTextField(),ghiChuTaiKham=new JTextField();
    private final BoChonNgay ngayTaiKham=new BoChonNgay(null),ngayBuoiSau=new BoChonNgay(null);
    private String maBuoiNhapNgay;
    private List<DonViDieuTri> donViDaXem=List.of();

    private void moHoanTat(KhamBenhBUS.BanNhap b,KhamBenhBUS.KiemTraKham t){
        var panel=new JPanel(new BorderLayout(0,10));
        panel.setBackground(GiaoDienChung.NEN);
        var noi=GiaoDienChung.doc();
        ketQuaBuoi.keySet().removeIf(ma->t.donVi().stream().noneMatch(u->u.ma().equals(ma)&&donViDaXem.contains(u)));
        donViDaXem=List.copyOf(t.donVi());
        var thongTin=GiaoDienChung.luoiThongTin(105);
        panel.add(haiDau(chuKham(html(phieu.getBenhNhan().getHoTen()+" · "+maPhieu),20,true),
                GiaoDienChung.nhanTrangThai(phieu.getTrangThaiKham())),BorderLayout.NORTH);
        GiaoDienChung.dongThongTin(thongTin,"Chẩn đoán",t.chanDoan());
        if(b.ghiChu()!=null&&!b.ghiChu().isBlank())
            GiaoDienChung.dongThongTin(thongTin,"Ghi chú điều trị",b.ghiChu());
        var tinhRieng=t.dichVu().stream().filter(dv->dv.goi()==null).toList();
        if(!tinhRieng.isEmpty()){
            String ds=String.join("\n",tinhRieng.stream().map(dv->{
                String viTri=dv.rang().isEmpty()?Objects.toString(dv.ham(),""):BoChonPhamViRang.dinhDang(dv.rang());
                return dv.ten()+(viTri.isBlank()?"":" · "+viTri)+" × "+dv.soLuong()+" · "
                        +ThoiGian.tien(dv.donGia().multiply(java.math.BigDecimal.valueOf(dv.soLuong())));
            }).toList());
            GiaoDienChung.dongThongTin(thongTin,"Dịch vụ tính riêng",ds);
        }
        for(var dv:t.dichVu())if(dv.goi()!=null&&t.donVi().stream().noneMatch(u->u.maDV().equals(dv.maDv()))){
            String pv=dv.rang().isEmpty()?Objects.toString(dv.ham(),""):BoChonPhamViRang.dinhDang(dv.rang());
            GiaoDienChung.dongThongTin(thongTin,"Trong phác đồ",dv.ten()+" · "+pv+" × "+dv.soLuong()
                    +" · "+ThoiGian.tien(dv.donGia().multiply(java.math.BigDecimal.valueOf(dv.soLuong()))));
        }
        GiaoDienChung.them(noi,thongTin);
        var bao=GiaoDienChung.chu(" ",13,false);
        var tong=GiaoDienChung.chu(" ",17,true);
        var hoanTat=PhongCachLichHen.nut("Hoàn tất khám",true);
        var chonTheoDichVu=new LinkedHashMap<String,JComboBox<DonViDieuTri.KetQua>>();
        var theoDoi=t.buoi()==null?null:t.buoi().theoDoi();
        var chonKiemTra=new JComboBox<>(new String[]{"Đã kiểm tra","Chưa kiểm tra"});
        chonKiemTra.setSelectedIndex(ketQuaTheoDoi==null?-1:ketQuaTheoDoi.daKiemTra()?0:1);
        var ghiNhan=vanBan(2);
        if(ketQuaTheoDoi!=null)ghiNhan.setText(ketQuaTheoDoi.ghiNhan());
        if(theoDoi!=null){
            GiaoDienChung.them(noi,muc("Nội dung theo dõi",noiDungTheoDoi(theoDoi)));
            GiaoDienChung.them(noi,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Kết quả theo dõi",chonKiemTra),
                    truong("Ghi nhận kết quả",ghiNhan)));
        }
        for(var dv:t.donVi()){
            var ketQua=dv.daHoanThanh()
                    ?new DonViDieuTri.KetQua[]{DonViDieuTri.KetQua.THEO_DOI,DonViDieuTri.KetQua.CHUA_LAM}
                    :new DonViDieuTri.KetQua[]{DonViDieuTri.KetQua.CHUA_LAM,DonViDieuTri.KetQua.DANG_LAM,DonViDieuTri.KetQua.HOAN_THANH};
            var chon=new JComboBox<>(ketQua);
            chon.setSelectedItem(ketQuaBuoi.get(dv.ma()));
            chonTheoDichVu.put(dv.ma(),chon);
            String gia=dv.daHoanThanh()?"Đã hoàn thành ở lượt trước":ThoiGian.tien(dv.soTien());
            GiaoDienChung.them(noi,PhongCachLichHen.oNhap(dv.tenKemPhamVi()+" · "+gia,chon));
        }
        var chotDot=new JCheckBox("Hoàn thành đợt cùng phiếu này",danhDauDot);
        chotDot.setVisible(!t.thuTheoDichVu()&&t.tienDo()!=null&&t.tienDo().duDieuKien());
        if(chotDot.isVisible())GiaoDienChung.them(noi,chotDot);
        var phai=GiaoDienChung.doc();
        var taiKham=GiaoDienChung.doc();
        var keTiep=cacPhacDo.stream().filter(k->t.dot()!=null&&k.getMaKHDT().equals(t.dot().maKHDT()))
                .map(k->KhamBenhBUS.buoiKeTiep(k,maPhieu)).filter(Objects::nonNull).findFirst().orElse(null);
        boolean dungNhaSi=keTiep!=null&&cacPhacDo.stream().anyMatch(k->Objects.equals(k.getMaNhaSiLap(),phieu.getNhaSi().getMaNV())
                &&k.getCacDot().stream().anyMatch(dot->dot.getMaDot().equals(keTiep.maDot())&&dot.getTrangThai()!=TrangThaiDot.HOAN_THANH));
        boolean boSungNgay=dungNhaSi&&keTiep.tuNgay()==null&&keTiep.maLH()==null&&keTiep.trangThaiYeuCau()==null;
        if(!Objects.equals(maBuoiNhapNgay,keTiep==null?null:keTiep.maBuoi()))ngayBuoiSau.setNgay(null);
        maBuoiNhapNgay=keTiep==null?null:keTiep.maBuoi();
        if(keTiep!=null){
            themDong(taiKham,muc("Lịch điều trị tiếp theo",cacPhacDo.stream().flatMap(k->k.getCacDot().stream())
                    .filter(dot->dot.getMaDot().equals(keTiep.maDot())).map(dot->"Đợt "+dot.getThuTu()+" · ").findFirst().orElse("")+"Buổi "+keTiep.thuTu()+" · "+keTiep.ten()),5);
            String lich=keTiep.ngayHen()!=null?keTiep.ngayHen().format(ngay)+" · "+Objects.toString(keTiep.gioHen(),""):
                    keTiep.tuNgay()!=null?keTiep.tuNgay().format(ngay):"Chưa có ngày dự kiến";
            themDong(taiKham,chuPhu(html(lich+" · "+keTiep.tenTrangThaiLich())),6);
            if(boSungNgay)themDong(taiKham,PhongCachLichHen.oNhap("Bổ sung ngày cho buổi này",ngayBuoiSau),6);
        }
        var cu=deXuat.stream().filter(x->!"DA_HUY".equals(x.trangThai())).findFirst().orElse(null);
        var form=GiaoDienChung.doc();
        var loi=chuPhu(" ");loi.setForeground(GiaoDienChung.DO);
        if(cu!=null)themDong(taiKham,muc(cu.tenTrangThai(),cu.lyDo()+" · "+cu.tuNgay().format(ngay)),0);
        else{
            canTaiKham.setText(keTiep==null?"Bệnh nhân cần tái khám":"Cần tái khám riêng ngoài buổi trên");
            themDong(taiKham,canTaiKham,4);
            themDong(form,PhongCachLichHen.oNhap("Nội dung tái khám *",noiDungTaiKham),6);
            themDong(form,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày dự kiến *",ngayTaiKham),
                    PhongCachLichHen.oNhap("Thời lượng (phút) *",phutTaiKham)),6);
            themDong(form,PhongCachLichHen.oNhap("Ghi chú",ghiChuTaiKham),6);
            themDong(form,chuPhu("Lễ tân sẽ liên hệ để đặt lịch."),0);
            form.setVisible(canTaiKham.isSelected());themDong(taiKham,form,0);
            for(var l:canTaiKham.getActionListeners())canTaiKham.removeActionListener(l);
            canTaiKham.addActionListener(e->{form.setVisible(canTaiKham.isSelected());loi.setText(" ");});
        }
        ngayTaiKham.setChanNgayQuaKhu(true);ngayBuoiSau.setChanNgayQuaKhu(true);
        themDong(taiKham,loi,0);
        themDong(phai,the("Đề xuất tái khám",taiKham),10);
        var thu=GiaoDienChung.doc();
        var dongThu=chuPhu(" ");themDong(thu,dongThu,0);
        themDong(phai,the("Khoản chuyển thu ngân",thu),0);
        Runnable capNhat=()->{
            for(var x:chonTheoDichVu.entrySet()){
                if(x.getValue().getSelectedItem() instanceof DonViDieuTri.KetQua kq)ketQuaBuoi.put(x.getKey(),kq);
                else ketQuaBuoi.remove(x.getKey());
            }
            ketQuaTheoDoi=theoDoi!=null&&chonKiemTra.getSelectedIndex()>=0
                    ?new BuoiDieuTri.KetQuaTheoDoi(chonKiemTra.getSelectedIndex()==0,ghiNhan.getText().strip()):null;
            var phi=t.phiRieng();
            for(var u:t.donVi())if(ketQuaBuoi.get(u.ma())==DonViDieuTri.KetQua.HOAN_THANH)phi=phi.add(u.soTien());
            if(chotDot.isVisible()&&chotDot.isSelected()&&t.tienDo().giaDot()!=null)phi=phi.add(t.tienDo().giaDot());
            boolean du=chonTheoDichVu.values().stream().allMatch(c->c.getSelectedIndex()>=0)
                    &&(theoDoi==null||ketQuaTheoDoi!=null);
            hoanTat.setEnabled(du);
            String soTien=ThoiGian.tien(phi);
            if(chotDot.isVisible()&&chotDot.isSelected()&&t.tienDo().giaDot()==null)
                soTien="Chờ xác nhận giá đợt";
            var cacKhoan=new ArrayList<String>();
            t.dichVu().stream().filter(dv->dv.goi()==null).forEach(dv->cacKhoan.add(dv.ten()+" · "
                    +ThoiGian.tien(dv.donGia().multiply(java.math.BigDecimal.valueOf(dv.soLuong())))));
            for(var u:t.donVi())if(ketQuaBuoi.get(u.ma())==DonViDieuTri.KetQua.HOAN_THANH)
                cacKhoan.add(u.tenKemPhamVi()+" · "+ThoiGian.tien(u.soTien()));
            if(chotDot.isVisible()&&chotDot.isSelected())cacKhoan.add("Khoản thu đợt · "+
                    (t.tienDo().giaDot()==null?"Chờ xác nhận":ThoiGian.tien(t.tienDo().giaDot())));
            dongThu.setText(html(String.join("\n",cacKhoan)));
            tong.setText(!du?"Chờ chọn kết quả":phi.signum()==0&&!soTien.startsWith("Chờ")?"Không có khoản cần thu":"Tổng chuyển thu ngân · "+soTien);
        };
        chonTheoDichVu.values().forEach(c->c.addActionListener(e->capNhat.run()));
        chonKiemTra.addActionListener(e->capNhat.run());
        chotDot.addActionListener(e->{danhDauDot=chotDot.isSelected();capNhat.run();});
        var haiCot=new JPanel(new GridBagLayout());
        var col=new GridBagConstraints();col.gridy=0;col.weightx=.55;col.weighty=1;
        col.fill=GridBagConstraints.HORIZONTAL;col.anchor=GridBagConstraints.NORTH;col.insets=new Insets(0,0,0,12);
        haiCot.add(cotKham(the("Kết quả khám",noi)),col);
        col.gridx=1;col.weightx=.45;col.insets=new Insets(0,0,0,0);haiCot.add(cotKham(phai),col);
        panel.add(cuon(haiCot),BorderLayout.CENTER);
        var ve=PhongCachLichHen.nut("Quay lại khám",false);
        var chan=new JPanel(new BorderLayout(10,5));chan.setOpaque(false);
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        nut.setOpaque(false);nut.add(ve);nut.add(hoanTat);
        chan.add(bao,BorderLayout.NORTH);chan.add(tong,BorderLayout.CENTER);chan.add(nut,BorderLayout.EAST);
        panel.add(chan,BorderLayout.SOUTH);
        var d=dialog("Hoàn tất khám",panel,false);
        d.setContentPane(panel);
        panel.setBorder(BorderFactory.createEmptyBorder(16,18,14,18));
        d.setSize(Math.min(d.getWidth(),1020),Math.min(d.getHeight(),610));
        d.setLocationRelativeTo(this);
        panel.putClientProperty("choDong",(java.util.function.BooleanSupplier)()->{capNhat.run();return true;});
        ve.addActionListener(e->{capNhat.run();d.dispose();});
        hoanTat.addActionListener(e->{
            capNhat.run();
            LocalDate ngayBoSung=boSungNgay?ngayBuoiSau.getNgay():null;
            DeXuatTaiKham dx;
            try{
                if(ngayBoSung!=null)kiemNgayTaiKham(ngayBoSung);
                if(cu==null&&canTaiKham.isSelected()){
                    kiemNgayTaiKham(ngayTaiKham.getNgay());
                    int phut;
                    try{phut=Integer.parseInt(phutTaiKham.getText().strip());}
                    catch(NumberFormatException ex){throw new IllegalArgumentException("Nhập thời lượng tái khám bằng số phút.");}
                    var ds=danhMuc.stream().filter(dv->KhamBenhBUS.MA_KHAM_RANG.equals(dv.getMaDV()))
                            .map(dv->new DichVuLichHen(dv.getMaDV(),dv.getTenDV(),dv.getThoiGianThucHien())).toList();
                    dx=new DeXuatTaiKham(null,null,null,null,null,ngayTaiKham.getNgay(),null,phut,
                            noiDungTaiKham.getText().strip(),ghiChuTaiKham.getText().strip(),null,null,null,ds);
                    DeXuatTaiKhamBUS.kiemTra(dx);
                }else dx=null;
            }catch(IllegalArgumentException ex){loi.setText(html(ex.getMessage()));return;}
            var kq=Map.copyOf(ketQuaBuoi);
            var kqTheoDoi=ketQuaTheoDoi;
            boolean chot=chotDot.isVisible()&&chotDot.isSelected();
            TacVuGUI.chay(panel,bao,()->{
                var moi=kqTheoDoi!=null?bus.xemTruoc(maPhieu,b,chot,kq,kqTheoDoi):
                        kq.isEmpty()?bus.xemTruoc(maPhieu,b,chot):bus.xemTruoc(maPhieu,b,chot,kq);
                if(!Objects.equals(t.donVi(),moi.donVi())||!Objects.equals(t.buoi(),moi.buoi())
                        ||!Objects.equals(t.dichVu(),moi.dichVu())||!Objects.equals(t.rang(),moi.rang()))
                    throw new IllegalArgumentException("Dữ liệu vừa thay đổi. Mở lại hộp hoàn tất để kiểm tra.");
                boolean ketThucDot=chot||moi.thuTheoDichVu()&&moi.tienDo()!=null&&moi.tienDo().duDieuKien();
                if(ketThucDot&&!chot)moi=kqTheoDoi!=null?bus.xemTruoc(maPhieu,b,true,kq,kqTheoDoi)
                        :bus.xemTruoc(maPhieu,b,true,kq);
                if(dx==null&&ngayBoSung==null)bus.chotLuot(maPhieu,b,ketThucDot,moi);
                else bus.chotKemTaiKham(maPhieu,b,ketThucDot,moi,dx,maBuoiNhapNgay,ngayBoSung);
                return true;
            },x->{d.dispose();veDanhSach.run();});
        });
        capNhat.run();
        d.setVisible(true);
    }

    private void kiemNgayTaiKham(LocalDate n){
        if(n==null||!n.isAfter(phieu.getNgayKham())||n.isBefore(ThoiGian.homNay()))
            throw new IllegalArgumentException("Chọn ngày sau ngày khám và từ hôm nay trở đi.");
    }

    private String noiDungTheoDoi(BuoiDieuTri.TheoDoi theoDoi){
        var ds=new ArrayList<String>();
        if(!theoDoi.noiDung().isBlank())ds.add(theoDoi.noiDung());
        theoDoi.thamChieu().forEach(x->ds.add(x.hienThi()));
        return String.join("\n",ds);
    }


    private void hienPhieuChiDoc() {
        tieuDeTrang.setText("Phiếu khám · Chỉ đọc");
        var noi=GiaoDienChung.doc();
        GiaoDienChung.them(noi,muc("Tình trạng lâm sàng",lamSan.getText()));
        GiaoDienChung.them(noi,muc("Chẩn đoán",phieu.getChanDoan()));
        GiaoDienChung.them(noi,muc("Ghi chú",ghiChu.getText()));
        var buoi=buoiCuaDot();
        if(buoi!=null&&buoi.theoDoi()!=null){
            String noiDung=noiDungTheoDoi(buoi.theoDoi());
            var ketQua=buoi.theoDoi().ketQua();
            if(ketQua!=null)noiDung+="\n"+(ketQua.daKiemTra()?"Đã kiểm tra":"Chưa kiểm tra")+" · "+Objects.toString(ketQua.ghiNhan(),"");
            GiaoDienChung.them(noi,muc("Theo dõi",noiDung));
        }
        for(var dv:phieu.getDanhSachDichVu())GiaoDienChung.them(noi,muc(dv.getDichVu().getTenDV(),
                dv.getSoLuong()+" "+dv.getDichVu().getDonViTinh()+" · "+ThoiGian.tien(dv.tinhThanhTien())));
        for(var dx:deXuat)GiaoDienChung.them(noi,muc(dx.tenTrangThai(),dx.tuNgay().format(ngay)+" · "+dx.lyDo()));
        doiTrang(the("Thông tin phiếu khám",noi),dangKham()?new JButton[]{kiemTraCa}:
                new JButton[0]);
    }

    private List<DeXuatTaiKham> deXuatCuaLuot() throws Exception {
        return deXuatBUS.theoPhieu(maPhieu).stream().filter(x->x.maDotDieuTri()==null&&maPhieu.equals(x.maPhieuKhamNguon())).toList();
    }

    private void hienKham() {
        tieuDeTrang.setText("Khám hiện tại");
        doiTrang(trangKham,new JButton[]{luuNhap,tiep});
    }

    private void doiTrang(JPanel p,JButton[] nut) {
        noiDung.removeAll();
        var khung=cuon(p);
        khung.getViewport().setBackground(NEN_KHAM);
        noiDung.add(khung,BorderLayout.CENTER);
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
                if(Boolean.TRUE.equals(p.getClientProperty("dangGhi")))return;
                if(!(p.getClientProperty("choDong") instanceof java.util.function.BooleanSupplier check)||check.getAsBoolean())d.dispose();
            }
        });
        cuaSoPhu=d;
        JPanel noi=new JPanel(new BorderLayout(0,10)); noi.setBorder(BorderFactory.createEmptyBorder(14,18,12,18));
        var nhanTieuDe=GiaoDienChung.chu(title,21,true);
        if(p instanceof DichVuLanKhamPanel){
            d.setUndecorated(true);
            noi.setBackground(p.getBackground());
            noi.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GiaoDienChung.VIEN),noi.getBorder()));
            nhanTieuDe.setForeground(p.getForeground());
            var dong=DichVuLanKhamPanel.nutDong();
            dong.getAccessibleContext().setAccessibleName("Đóng cửa sổ dịch vụ");
            dong.addActionListener(e->d.dispatchEvent(new java.awt.event.WindowEvent(d,java.awt.event.WindowEvent.WINDOW_CLOSING)));
            d.getRootPane().registerKeyboardAction(e->dong.doClick(),KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE,0),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
            noi.add(haiDau(nhanTieuDe,dong),BorderLayout.NORTH);
        }else noi.add(nhanTieuDe,BorderLayout.NORTH);
        if(benPhai || p instanceof GhiNhanRangPanel || p instanceof DichVuLanKhamPanel || p instanceof PhacDoPanel || p instanceof DeXuatTaiKhamPanel)
            noi.add(p,BorderLayout.CENTER);
        else noi.add(cuon(p),BorderLayout.CENTER);
        d.add(noi);
        int w=Math.min(benPhai?(title.equals("Hồ sơ bệnh án")?520:570):1000,area.width-40), h=Math.min(benPhai?area.height-42:660,area.height-42);
        d.setSize(w,h);
        if(benPhai) d.setLocation(area.x+area.width-w-7,area.y+22); else d.setLocationRelativeTo(this);
        return d;
    }

    private static JPanel theKham() {
        JPanel card=PhongCachLichHen.card();
        card.setLayout(new BorderLayout(0,8));
        card.setBorder(BorderFactory.createEmptyBorder(8,14,8,14));
        return card;
    }

    private static JPanel cotKham(JComponent noiDung) {
        var cot=new JPanel(new BorderLayout()) {
            @Override public Dimension getPreferredSize(){return new Dimension(0,super.getPreferredSize().height);}
        };
        cot.setOpaque(false);
        cot.add(noiDung,BorderLayout.NORTH);
        return cot;
    }

    private static void themDong(JPanel p,JComponent dong,int khoangCach) {
        dong.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(dong);
        if(khoangCach>0)p.add(Box.createVerticalStrut(khoangCach));
    }

    private static JPanel haiDau(Component trai,Component phai) {
        JPanel dong=new JPanel(new BorderLayout(8,0));
        dong.setOpaque(false);
        if(trai!=null)dong.add(trai,BorderLayout.CENTER);
        dong.add(phai,BorderLayout.EAST);
        return dong;
    }

    private static JPanel hangNut(Component... nut) {
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));
        p.setOpaque(false);
        for(var b:nut)p.add(b);
        return p;
    }

    private static JLabel chuPhu(String noiDung) {
        var l=GiaoDienChung.chu(noiDung,12,false);
        l.setForeground(GiaoDienChung.PHU);
        return l;
    }

    private static JLabel chuKham(String noiDung,int co,boolean dam) {
        var l=GiaoDienChung.chu(noiDung,co,dam);
        l.setForeground(CHU_KHAM);
        return l;
    }

    private static JPanel oChiPhi(String nhan,String soTien) {
        var o=GiaoDienChung.doc();
        o.setOpaque(true);
        o.setBackground(NEN_CHI_PHI);
        o.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        themDong(o,chuPhu(nhan),2);
        themDong(o,chuKham(soTien,16,true),0);
        return o;
    }

    private static void datTrangThai(JLabel nhan,String ten) {
        var mau=GiaoDienChung.mauTrangThai(ten);
        var nen=NEN_BANG;
        if(mau.equals(GiaoDienChung.CHU_DAO)){mau=Color.decode("#216B7D");nen=NEN_TRANG_THAI;}
        if(mau.equals(GiaoDienChung.VANG))nen=NEN_CHO;
        if(mau.equals(GiaoDienChung.XANH))nen=Color.decode("#E7F4EC");
        if(mau.equals(GiaoDienChung.DO))nen=NEN_CANH_BAO;
        nhan.setText(ten);
        toNhan(nhan,mau,nen);
    }

    private static void toNhan(JLabel nhan,Color chu,Color nen) {
        nhan.setForeground(chu);
        nhan.setBackground(nen);
        nhan.setBorder(BorderFactory.createEmptyBorder(3,9,3,9));
    }

    private static JLabel nhanMau(String ten,int co,boolean dam) {
        JLabel nhan=new JLabel(ten){
            @Override protected void paintComponent(Graphics g){
                var h=(Graphics2D)g.create();
                h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                h.setColor(getBackground());
                h.fillRoundRect(0,0,getWidth(),getHeight(),6,6);
                h.dispose();
                super.paintComponent(g);
            }
        };
        nhan.setFont(GiaoDienChung.chu("",co,dam).getFont());
        return nhan;
    }

    private enum BieuTuongKham { HO_SO, LICH_SU, PHAC_DO, CHUA_GHI_NHAN, DA_XAC_NHAN, CANH_BAO }

    private static Icon bieuTuong(BieuTuongKham loai, Color mau) {
        return new Icon() {
            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }

            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                var h=(Graphics2D)g.create();
                h.translate(x,y);
                h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                h.setStroke(new BasicStroke(1.35f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                h.setColor(c.isEnabled()?mau:GiaoDienChung.PHU);
                switch(loai) {
                    case HO_SO -> {
                        h.drawRoundRect(3,3,10,12,3,3);
                        h.setColor(c.getBackground());
                        h.fillRoundRect(6,1,5,4,2,2);
                        h.setColor(c.isEnabled()?mau:GiaoDienChung.PHU);
                        h.drawRoundRect(6,1,5,4,2,2);
                        h.drawLine(6,10,10,10);
                        h.drawLine(8,8,8,12);
                    }
                    case LICH_SU -> {
                        h.drawArc(2,2,12,12,155,-310);
                        h.drawPolyline(new int[]{1,2,5},new int[]{3,6,5},3);
                        h.drawPolyline(new int[]{8,8,11},new int[]{5,8,10},3);
                    }
                    case PHAC_DO -> {
                        for(int dong=4;dong<=12;dong+=4) {
                            h.drawLine(2,dong,4,dong);
                            h.drawLine(7,dong,14,dong);
                        }
                    }
                    case CHUA_GHI_NHAN -> {
                        h.drawOval(2,2,12,12);
                        h.drawLine(8,5,8,8);
                        h.fillOval(7,10,2,2);
                    }
                    case DA_XAC_NHAN -> {
                        h.drawPolygon(new int[]{8,13,13,11,8,5,3,3},new int[]{1,3,8,12,15,12,8,3},8);
                        h.drawPolyline(new int[]{5,7,11},new int[]{8,10,6},3);
                    }
                    case CANH_BAO -> {
                        h.drawPolygon(new int[]{8,15,1},new int[]{2,14,14},3);
                        h.drawLine(8,6,8,9);
                        h.fillOval(7,11,2,2);
                    }
                }
                h.dispose();
            }
        };
    }

    private static JButton nutKham(String ten,boolean chinh) {
        return nutKham(ten,chinh?Color.WHITE:CHU_KHAM,chinh);
    }

    private static JButton nutVien(String ten,Color chu) {
        return nutKham(ten,chu,false);
    }

    private static JButton nutKham(String ten,Color mauChu,boolean chinh) {
        var nut=new JButton(ten);
        nut.setFont(GiaoDienChung.chu("",12,chinh).getFont());
        Color nen=chinh?XANH_KHAM:Color.WHITE;
        nut.setForeground(mauChu);
        nut.setBackground(nen);
        nut.setMargin(new Insets(6,12,6,12));
        nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        String chu=String.format("#%06X",mauChu.getRGB()&0xFFFFFF);
        String vien=chinh?"#2A7E92":mauChu.equals(GiaoDienChung.DO)?chu:"#E2E8F0";
        nut.putClientProperty("FlatLaf.style","arc:8; borderColor:"+vien
                +"; hoverForeground:"+chu+"; pressedForeground:"+chu+"; focusedForeground:"+chu
                +"; hoverBackground:"+(chinh?"#066676":"#F8FAFC")+"; pressedBackground:"+(chinh?"#054F5B":"#F1F5F8")
                +"; disabledBackground:#FCFDFD; disabledText:#64748B; disabledBorderColor:#E2E8F0"
                +"; focusedBorderColor:#087E91; focusWidth:1; innerFocusWidth:0");
        return nut;
    }

    private static DefaultTableCellRenderer oDichVu(boolean tieuDe) {
        return new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable bang,Object v,boolean chon,boolean focus,int r,int c){
                super.getTableCellRendererComponent(bang,v,chon,focus,r,c);
                setBorder(BorderFactory.createEmptyBorder(0,10,0,10));
                setHorizontalAlignment(c>=3?RIGHT:c==2?CENTER:LEFT);
                setFont((tieuDe?bang.getTableHeader().getFont():bang.getFont()).deriveFont(tieuDe||c==4?Font.BOLD:Font.PLAIN));
                if(tieuDe){setBackground(NEN_BANG);setForeground(GiaoDienChung.PHU);}
                else if(!chon)setForeground(CHU_KHAM);
                return this;
            }
        };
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
        return "<html>"+maHoa(s)+"</html>";
    }
    private static String maHoa(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\n","<br>");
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
