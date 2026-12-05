package iuh.se.nhom19.gui.nhasi.khambenh;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.dao.phacdo.DotDieuTriDAO;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.hosobenhan.HoSoBenhAn;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DonViDieuTri;
import iuh.se.nhom19.entity.phacdo.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.entity.phacdo.SoDuKeHoach;
import iuh.se.nhom19.bus.danhmuc.ThuocBUS;
import iuh.se.nhom19.bus.hosobenhan.AnhXQuangBUS;
import iuh.se.nhom19.bus.hosobenhan.SoDoRangBUS;
import iuh.se.nhom19.bus.khambenh.DonThuocBUS;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.phacdo.KeHoachDieuTriBUS;
import iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS;
import iuh.se.nhom19.entity.enums.TrangThaiDot;
import iuh.se.nhom19.entity.enums.TrangThaiKeHoach;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.BoChonPhamViRang;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.letan.lichhen.DeXuatTaiKhamPanel;
import iuh.se.nhom19.gui.nhasi.donthuoc.DonThuocPanel;
import iuh.se.nhom19.gui.nhasi.hosobenhan.HoSoBenhAnPanel;
import iuh.se.nhom19.gui.nhasi.phacdo.BaoGiaPhacDoPanel;
import iuh.se.nhom19.gui.nhasi.phacdo.PhacDoPanel;
import iuh.se.nhom19.gui.nhasi.phacdo.TiepTucPhacDoPanel;
import iuh.se.nhom19.gui.nhasi.xquang.XQuangPanel;
import iuh.se.nhom19.gui.support.help.TroGiupGUI;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

/** Một phiên khám giữ bản nhập khi mở hồ sơ, sơ đồ răng và màn rà soát. */
public class KhamBenhGUI extends JPanel {
    private static final Color NEN_KHAM = PhongCachLamSang.NEN;
    private static final Color NEN_BANG = PhongCachLamSang.BANG;
    private static final Color NEN_CHI_PHI = Color.decode("#F3F6F8");
    private static final Color NEN_RANG = Color.decode("#F5F8FA");
    private static final Color CHU_KHAM = PhongCachLamSang.CHU;
    private static final Color XANH_KHAM = PhongCachLamSang.XANH;
    private static final Color NEN_TRANG_THAI = Color.decode("#E6F2F3");
    private static final Color NEN_CHO = Color.decode("#FFF4D9");
    private static final Color NEN_CANH_BAO = Color.decode("#FEF2F2");
    private final PhienDangNhap phien;
    private final String maPhieu;
    private final Runnable veDanhSach;
    private final KhamBenhBUS bus;
    private final SoDoRangBUS rangBUS;
    private final DeXuatTaiKhamBUS deXuatBUS;
    private final DateTimeFormatter ngay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final JPanel noiDung = new JPanel(new BorderLayout(0, 8));
    private final JPanel vungPhacDo=new JPanel(new BorderLayout());
    private final JTabbedPane cacTab=new JTabbedPane();
    private final HoSoBenhAnPanel hoSoTab;
    private PhacDoPanel phacDoTab;
    private final JLabel soThuTu = nhanMau(" ",17,true);
    private final JLabel ten = PhongCachLamSang.vanBan("Đang tải phiếu khám",20,true);
    private final JLabel dinhDanh = PhongCachLamSang.chuNhieuDong(12,false);
    private final JLabel trangThaiKham = PhongCachLamSang.trangThai(" ");
    private final JPanel headerBenhNhan=PhongCachLamSang.the(10);
    private final JButton thongTinBenhNhan=PhongCachLichHen.nutGon("Thông tin",false);
    private final JLabel canhBao = PhongCachLamSang.chuNhieuDong(12,false);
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
    private List<DonViDieuTri> donViHienThi=List.of();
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
    private List<DichVu> danhMuc = List.of();
    private List<TinhTrangRang> rang = List.of(), rangLichSu = List.of();
    private List<DeXuatTaiKham> deXuat = List.of();
    private List<KeHoachDieuTri> cacPhacDo = List.of();
    private DotDieuTriDAO.LienKet dot;
    private String maBuoiDaNap;
    private KhamBenhBUS.BanNhap banDaLuu;
    private boolean suaDuoc, danhDauDot;
    private JDialog cuaSoPhu;
    private final DonThuocPanel donThuocPanel;
    private final JPanel vungDonThuoc=new JPanel(new BorderLayout());
    private final AnhXQuangBUS anhBUS;
    private final JButton anhXQuang=PhongCachLichHen.nutGon("Ảnh X-quang",false);
    private final JLabel loiAnh=GiaoDienChung.chu(" ",12,false);

    public KhamBenhGUI(PhienDangNhap phien, String maPhieu, Runnable veDanhSach) {
        this(phien,maPhieu,veDanhSach,new KhamBenhBUS(phien),new SoDoRangBUS(phien),new DeXuatTaiKhamBUS(phien),true);
    }

    KhamBenhGUI(PhienDangNhap phien,String maPhieu,Runnable veDanhSach,KhamBenhBUS bus,SoDoRangBUS rangBUS,
            DeXuatTaiKhamBUS deXuatBUS) {
        this(phien,maPhieu,veDanhSach,bus,rangBUS,deXuatBUS,false);
    }

    private KhamBenhGUI(PhienDangNhap phien,String maPhieu,Runnable veDanhSach,KhamBenhBUS bus,SoDoRangBUS rangBUS,
            DeXuatTaiKhamBUS deXuatBUS,boolean chungTu) {
        this.phien = phien;
        this.maPhieu = maPhieu;
        this.veDanhSach = veDanhSach;
        this.bus=bus;this.rangBUS=rangBUS;this.deXuatBUS=deXuatBUS;
        var donBUS=chungTu?new DonThuocBUS(bus):null;
        var thuocBUS=chungTu?new ThuocBUS(phien):null;
        anhBUS=chungTu?new AnhXQuangBUS(bus):null;
        donThuocPanel=chungTu?new DonThuocPanel(maPhieu,donBUS,thuocBUS,false):null;
        hoSoTab=new HoSoBenhAnPanel(maPhieu,bus,moi->{
            hoSo=moi;dienCanhBaoSucKhoe();
            if(donThuocPanel!=null)donThuocPanel.hoSo(moi);
        },this::xemPhieuLienQuan,this::xemPhacDoLienQuan,donBUS,anhBUS);
        anhXQuang.setEnabled(false);
        anhXQuang.addActionListener(e->moAnhXQuang());
        setLayout(new BorderLayout(0, 5));
        setBackground(NEN_KHAM);
        var dau=new JPanel(new BorderLayout());
        dau.setOpaque(false);
        dau.setBorder(BorderFactory.createEmptyBorder(6,12,0,12));
        dau.add(taoHeaderBenhNhan());
        noiDung.setOpaque(false);
        var noiCanhBao=GiaoDienChung.doc();
        themDong(noiCanhBao,chuKham("Bệnh nhân có phác đồ đang thực hiện",14,true),2);
        themDong(noiCanhBao,tomTatPhacDo,0);
        var xemDangDieuTri=nutKham("Xem phác đồ",false);
        xemDangDieuTri.addActionListener(e->moPhacDo());
        canhBaoPhacDo.add(haiDau(noiCanhBao,hangNut(xemDangDieuTri,batDauBuoi)));
        canhBaoPhacDo.setVisible(false);
        add(dau, BorderLayout.NORTH);
        PhongCachLamSang.tab(cacTab,true);
        cacTab.setBorder(BorderFactory.createEmptyBorder(0,12,0,12));
        cacTab.addTab("Khám bệnh",noiDung);
        cacTab.addTab("Phác đồ điều trị",vungPhacDo);
        cacTab.addTab("Hồ sơ bệnh án",hoSoTab);
        cacTab.setEnabledAt(1,false);cacTab.setEnabledAt(2,false);
        PhongCachLamSang.mauTab(cacTab);
        add(cacTab, BorderLayout.CENTER);
        JPanel chan = new JPanel(new BorderLayout(12,5));
        chan.setBackground(Color.WHITE);
        chan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1,0,0,0,GiaoDienChung.VIEN),
                BorderFactory.createEmptyBorder(8,12,8,12)));
        thongBao.setVisible(false);
        thongBao.addPropertyChangeListener("text", e -> {
            thongBao.setVisible(!thongBao.getText().isBlank());
            chan.setVisible(cacTab.getSelectedIndex()==0||thongBao.isVisible());
        });
        chan.add(thongBao, BorderLayout.CENTER);
        chan.add(nutCuoi,BorderLayout.EAST);
        add(chan,BorderLayout.SOUTH);
        cacTab.addChangeListener(e->{
            nutCuoi.setVisible(cacTab.getSelectedIndex()==0);
            chan.setVisible(cacTab.getSelectedIndex()==0||thongBao.isVisible());
            if(cacTab.getSelectedIndex()==2)hoSoTab.khiMoTab();
        });

        trangKham = taoTrangKham();
        ve.addActionListener(e->{ if (coTheRoiTrang()) veDanhSach.run(); });
        luuNhap.addActionListener(e->luuBanNhap());
        tiep.addActionListener(e->kiemTra());
        kiemTraCa.addActionListener(e->tai());
        SwingUtilities.invokeLater(this::tai);
    }

    private void moAnhXQuang(){
        if(phieu==null||anhBUS==null)return;
        var quanLy=new XQuangPanel(anhBUS,maPhieu,false,suaDuoc,ds->{
            anhXQuang.setText("Ảnh X-quang ("+ds.size()+")");
            hoSoTab.capNhatAnhXQuang();
        });
        quanLy.moQuanLy(this,phieu.getBenhNhan().getHoTen());
    }

    private JPanel taoHeaderBenhNhan(){
        ((BorderLayout)headerBenhNhan.getLayout()).setVgap(6);
        toNhan(soThuTu,PhongCachLamSang.XANH,PhongCachLamSang.XANH_NHAT);
        soThuTu.setHorizontalAlignment(SwingConstants.CENTER);
        soThuTu.setPreferredSize(new Dimension(46,34));
        soThuTu.setBorder(BorderFactory.createEmptyBorder(5,2,5,2));
        var stt=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        stt.setOpaque(false);stt.add(soThuTu);
        var danhTinh=GiaoDienChung.doc();
        themDong(danhTinh,PhongCachLamSang.tieuDeNho(ten,trangThaiKham),1);
        dinhDanh.setForeground(PhongCachLamSang.PHU);
        themDong(danhTinh,dinhDanh,0);
        thongTinBenhNhan.setIcon(BieuTuongMenu.GIOI_THIEU);
        thongTinBenhNhan.setEnabled(false);
        thongTinBenhNhan.addActionListener(e->moThongTinBenhNhan());
        var coNut=ve.getPreferredSize();
        ve.setPreferredSize(new Dimension(coNut.width,34));
        var nhanDien=new JPanel(new BorderLayout(9,0));
        nhanDien.setOpaque(false);
        nhanDien.add(stt,BorderLayout.WEST);
        nhanDien.add(danhTinh);
        nhanDien.add(hangNut(thongTinBenhNhan,ve),BorderLayout.EAST);
        headerBenhNhan.add(nhanDien,BorderLayout.CENTER);
        canhBao.setOpaque(true);
        canhBao.setIconTextGap(8);
        headerBenhNhan.add(canhBao,BorderLayout.SOUTH);
        return headerBenhNhan;
    }

    private void moThongTinBenhNhan(){
        if(phieu==null)return;
        var popup=new JPopupMenu();
        popup.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(PhongCachLamSang.VIEN),
                BorderFactory.createEmptyBorder(9,11,9,11)));
        popup.add(noiDungThongTinBenhNhan());
        popup.show(thongTinBenhNhan,Math.min(0,thongTinBenhNhan.getWidth()-popup.getPreferredSize().width),
                thongTinBenhNhan.getHeight()+3);
    }

    private JPanel noiDungThongTinBenhNhan(){
        var bn=phieu.getBenhNhan();
        var p=GiaoDienChung.luoiThongTin(95);
        GiaoDienChung.dongThongTin(p,"Ngày sinh",bn.getNgaySinh()==null?"Chưa ghi nhận":bn.getNgaySinh().format(ngay));
        GiaoDienChung.dongThongTin(p,"Số điện thoại",chu(bn.getSoDienThoai()));
        GiaoDienChung.dongThongTin(p,"Ngày khám",phieu.getNgayKham().format(ngay));
        GiaoDienChung.dongThongTin(p,"Lý do khám",chu(phieu.getLyDo()));
        if(bn.getDiaChi()!=null&&!bn.getDiaChi().isBlank())GiaoDienChung.dongThongTin(p,"Địa chỉ",bn.getDiaChi());
        return p;
    }

    private JPanel taoTrangKham() {
        JPanel trai = GiaoDienChung.doc();
        JPanel lamSang = theKham();
        JButton ghiRang = nutVien("Ghi nhận răng", XANH_KHAM);
        lamSang.add(haiDau(chuKham("Khám và chẩn đoán",17,true),
                anhBUS==null?ghiRang:hangNut(ghiRang,anhXQuang)), BorderLayout.NORTH);
        lamSang.add(trai, BorderLayout.CENTER);
        ghiRang.addActionListener(e->moGhiNhanRang());
        themDong(trai,truong("Tình trạng lâm sàng",lamSan),10);
        themDong(trai,chuKham("Chẩn đoán từ sơ đồ răng",13,true),6);
        themDong(trai,chanDoanRang,10);
        themDong(trai,truong("Ghi chú điều trị",ghiChu),0);
        if(anhBUS!=null){
            loiAnh.setVisible(false);
            loiAnh.addPropertyChangeListener("text",e->loiAnh.setVisible(!loiAnh.getText().isBlank()));
            PhongCachLamSang.themSat(trai,loiAnh);
        }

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
                var dv=donViHienThi.get(dong-dichVuHienThi.size());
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
        if(donThuocPanel!=null){
            var benTrai=GiaoDienChung.doc();
            vungDonThuoc.setOpaque(false);vungDonThuoc.add(donThuocPanel);
            themDong(benTrai,lamSang,8);themDong(benTrai,vungDonThuoc,0);
            haiCot.add(cotKham(benTrai),cot);
        }else haiCot.add(cotKham(lamSang),cot);
        cot.gridx=1; cot.weightx=.61; cot.insets=new Insets(0,0,0,0);
        haiCot.add(cotKham(phai),cot);
        return haiCot;
    }

    private void tai() {
        record DuLieu(PhieuKham p,HoSoBenhAn hs,List<DichVu> dm,
                List<TinhTrangRang> r,List<TinhTrangRang> rl,DotDieuTriDAO.LienKet dot,boolean sua,List<DeXuatTaiKham> dx,
                List<KeHoachDieuTri> cacPhacDo) { }
        TacVuGUI.chay(this,thongBao,()->new DuLieu(bus.layPhieu(maPhieu),bus.layHoSo(maPhieu),
                bus.layDichVuDangApDung(),
                rangBUS.lay(maPhieu,maPhieu),bus.layRangLichSu(maPhieu),bus.dotCuaLuot(maPhieu),
                bus.coTheSuaTienSu(maPhieu),deXuatCuaLuot(),bus.layPhacDo(maPhieu)), d->{
            phieu=d.p(); hoSo=d.hs(); danhMuc=d.dm(); rang=d.r(); rangLichSu=d.rl(); dot=d.dot();
            suaDuoc=d.sua(); deXuat=d.dx();
            cacPhacDo=d.cacPhacDo();
            var buoi=buoiCuaDot();maBuoiDaNap=buoi==null?null:buoi.maBuoi();
            lamSan.setText(phieu.getTinhTrangLamSan());
            chanDoanDaNhap=phieu.getChanDoanNhapTay()==null?phieu.getChanDoan():phieu.getChanDoanNhapTay();
            ghiChu.setText(phieu.getGhiChu()); banDaLuu=banNhap();
            cacTab.setEnabledAt(1,true);cacTab.setEnabledAt(2,true);
            hoSoTab.nap(phieu.getBenhNhan().getMaBN(),hoSo,suaDuoc,rang);
            if(donThuocPanel!=null){
                donThuocPanel.hoSo(hoSo);donThuocPanel.nap(maPhieu,suaDuoc);
                anhXQuang.setEnabled(true);
                TacVuGUI.chay(anhXQuang,loiAnh,()->anhBUS.danhSach(maPhieu,false),
                        ds->anhXQuang.setText("Ảnh X-quang ("+ds.size()+")"));
            }
            dienDaiBenhNhan();
            dienDichVu(); capNhatDot(); capNhatChanDoan();
            napTabPhacDo();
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
        soThuTu.setText(stt);
        soThuTu.setToolTipText("STT "+stt);
        soThuTu.getAccessibleContext().setAccessibleName(soThuTu.getToolTipText());
        var benhNhan=phieu.getBenhNhan();
        var ngayKham=phieu.getNgayKham();
        var ngaySinh=benhNhan.getNgaySinh();
        String tuoi=ngaySinh==null||ngaySinh.isAfter(ngayKham)
                ?"Chưa xác định tuổi":Period.between(ngaySinh,ngayKham).getYears()+" tuổi";
        PhongCachLamSang.dienVanBan(ten,benhNhan.getHoTen());
        PhongCachLamSang.dienVanBan(dinhDanh,benhNhan.getMaBN()+" · "+(benhNhan.isGioiTinh()?"Nam":"Nữ")
                +" · "+tuoi+" · Phiếu "+maPhieu);
        PhongCachLamSang.dienTrangThai(trangThaiKham,phieu.getTrangThaiKham().toString());
        thongTinBenhNhan.setEnabled(true);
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
        if(coGhiChu||trangThaiDiUng==ThongTinSucKhoe.CO_GHI_NHAN||trangThaiBenh==ThongTinSucKhoe.CO_GHI_NHAN){
            String ngan=" · ";
            datCanhBao(thongTinDiUng+ngan+thongTinBenh+(coGhiChu?ngan+"Cảnh báo: "+ghiChu.strip():""),
                    PhongCachLamSang.DO,NEN_CANH_BAO,BieuTuongKham.CANH_BAO);
        }else if(trangThaiDiUng==ThongTinSucKhoe.KHONG_CO&&trangThaiBenh==ThongTinSucKhoe.KHONG_CO){
            datCanhBao("Không ghi nhận dị ứng · Không ghi nhận bệnh nền theo khai báo",
                    GiaoDienChung.PHU,NEN_BANG,BieuTuongKham.DA_XAC_NHAN);
        }else{
            datCanhBao(thongTinDiUng+" · "+thongTinBenh,GiaoDienChung.PHU,NEN_BANG,BieuTuongKham.CHUA_GHI_NHAN);
        }
    }

    private static String tomTatSucKhoe(String giaTri, ThongTinSucKhoe trangThai) {
        return switch(trangThai) {
            case CHUA_GHI_NHAN -> "Chưa ghi nhận";
            case KHONG_CO -> "Không ghi nhận";
            case CO_GHI_NHAN -> giaTri.strip();
        };
    }

    private void datCanhBao(String noiDung, Color mauChu, Color mauNen, BieuTuongKham loai) {
        PhongCachLamSang.dienVanBan(canhBao,noiDung);
        canhBao.setForeground(mauChu);
        canhBao.setBackground(mauNen);
        canhBao.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                mauNen.equals(NEN_CANH_BAO)?Color.decode("#FCA5A5"):mauChu.equals(PhongCachLamSang.CHO)
                        ?Color.decode("#FDE68A"):PhongCachLamSang.CHIA,1,true),
                BorderFactory.createEmptyBorder(6,9,6,9)));
        canhBao.setIcon(bieuTuong(loai,mauChu));
    }

    private void capNhatChanDoan() {
        hoSoTab.capNhatRangHienTai(rang);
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
        donViHienThi=donViCuaBuoi.stream().filter(u->!u.daHoanThanh()||maPhieu.equals(u.maPhieuHoanThanh())).toList();
        for(var u:donViHienThi)dichVuModel.addRow(new Object[]{u.ten(),Objects.toString(u.viTri(),"—"),1,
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
        return viTri>=0&&viTri<donViHienThi.size()?donViHienThi.get(viTri):null;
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
        var dangDieuTri=cacPhacDo.stream().filter(x->x.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&x.getLucChotGia()!=null).toList();
        canhBaoPhacDo.setVisible(suaDuoc&&dot==null&&!dangDieuTri.isEmpty());
        batDauBuoi.setEnabled(coBuoiTiepTuc());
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
        var cacBuoi=k==null?List.<BuoiDieuTri>of():PhacDoPanel.cacBuoi(k);
        int xong=(int)cacBuoi.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
        soBuoi.setText(cacBuoi.isEmpty()?(k==null?"Chưa xác định tiến độ":PhacDoPanel.moTaTienDoTrong(k.getCacDot()))
                :xong+"/"+cacBuoi.size()+" buổi");
        tienDoPhacDo.setVisible(!cacBuoi.isEmpty());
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
        if(cacPhacDo.isEmpty()){taiChinhPhacDo.clear();napTabPhacDo();return;}
        record DuLieu(List<SoDuKeHoach> soDu,List<DonViDieuTri> donVi){}
        TacVuGUI.chay(this,thongBao,()->new DuLieu(bus.laySoDuPhacDo(maPhieu),bus.layDonViCuaBuoi(maPhieu)),ds->{
            taiChinhPhacDo.clear();
            for(var so:ds.soDu())taiChinhPhacDo.put(so.maKHDT(),so);
            donViCuaBuoi=ds.donVi();
            ketQuaBuoi.keySet().retainAll(donViCuaBuoi.stream().map(DonViDieuTri::ma).toList());
            dienDichVu();
            capNhatDot();
            napTabPhacDo();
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


    private boolean coBuoiTiepTuc(){
        return cacPhacDo.stream().anyMatch(k->k.getCacDot().stream().anyMatch(d->KhamBenhBUS.buoiChoBatDau(k,d)!=null));
    }

    private static String hienSoDu(SoDuKeHoach so){
        try{var con=so.conLai();return con==null?"—":ThoiGian.tien(con);}
        catch(IllegalArgumentException loi){return "Cần đối soát";}
    }

    private void tiepTucPhacDo(){
        if(!suaDuoc||dot!=null||!coBuoiTiepTuc())return;
        TacVuGUI.chay(this,thongBao,()->bus.layDuLieuTiepTuc(maPhieu),ds->{
            var p=new TiepTucPhacDoPanel(ds,phieu.getMaLH());
            var modal=dialog("Tiếp tục phác đồ điều trị",p,false);
            modal.setContentPane(p);
            modal.setSize(Math.min(780,modal.getWidth()),modal.getHeight());
            modal.setLocationRelativeTo(this);
            p.hanhDong(modal::dispose,chon->ganBuoiTiepTuc(modal,p,chon));
            modal.getRootPane().registerKeyboardAction(e->modal.dispatchEvent(new java.awt.event.WindowEvent(
                    modal,java.awt.event.WindowEvent.WINDOW_CLOSING)),KeyStroke.getKeyStroke("ESCAPE"),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
            modal.setVisible(true);
        });
    }

    private void ganBuoiTiepTuc(JDialog modal,TiepTucPhacDoPanel p,TiepTucPhacDoPanel.LuaChon chon){
        var b=chon.buoi();
        boolean som=b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich())&&!Objects.equals(b.maLH(),phieu.getMaLH());
        boolean coDongCoTheThay=phieu.getDanhSachDichVu().stream().anyMatch(dv->!dv.isDaThucHien()
                &&dv.getMaKHDTBaoGom()==null&&p.coDichVuCanLam(b,dv.getDichVu().getMaDV(),dv.getRang()));
        boolean thay=coDongCoTheThay&&JOptionPane.showConfirmDialog(modal,
                "Cho phép thay dòng tính riêng chưa thực hiện nếu trùng đúng dịch vụ và phạm vi?",
                "Dịch vụ đã ghi nhận",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
        String lyDo=som?PhacDoPanel.lyDoThucHienSom(modal,b):null;
        if(som&&(lyDo==null||lyDo.isBlank()))return;
        TacVuGUI.chay(p,p.thongBao(),()->{
            bus.tiepTucPhacDo(maPhieu,chon.dot().getMaDot(),b.maBuoi(),som?b.maLH():null,lyDo,thay);
            return true;
        },ok->{modal.dispose();napPhacDoSauLienKet("Đã liên kết buổi điều trị.");});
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
            var buoi=buoiCuaDot();
            String maBuoi=buoi==null?null:buoi.maBuoi();
            if(!Objects.equals(maBuoiDaNap,maBuoi)){
                danhDauDot=false;ketQuaBuoi.clear();ketQuaTheoDoi=null;
            }
            maBuoiDaNap=maBuoi;
            dienDichVu();capNhatDot();napTabPhacDo();bao(tin);
        });
    }

    private void moPhacDo(){
        if(phieu!=null)cacTab.setSelectedIndex(1);
    }

    private void xemPhacDoLienQuan(HoSoBenhAnPanel.LienKetPhacDo ma){
        if(phacDoTab!=null&&phacDoTab.xemLienKet(ma))moPhacDo();
    }

    private void xemPhieuLienQuan(String ma){
        if(maPhieu.equals(ma)){cacTab.setSelectedIndex(0);return;}
        hoSoTab.moPhieu(ma);
        cacTab.setSelectedIndex(2);
    }

    private void chinhSuaPhacDo(){
        var k=cacPhacDo.stream().filter(x->dot==null?Objects.equals(maPhieu,x.getMaPhieuKhamKhoiTao()):
                dot.maKHDT().equals(x.getMaKHDT())).findFirst().orElse(null);
        if(k!=null&&phacDoTab!=null){
            moPhacDo();
            if(phacDoTab.coTheMoWizard())phacDoTab.taoPhacDo(k);
        }
    }

    private void napTabPhacDo(){
        var rangDaLuu=new TreeMap<Integer,TinhTrangRang>();
        rangLichSu.forEach(r->rangDaLuu.put(r.soRangFDI(),r));
        rang.forEach(r->rangDaLuu.put(r.soRangFDI(),r));
        var dsRang=List.copyOf(rangDaLuu.values());
        if(phacDoTab==null){
            phacDoTab=new PhacDoPanel(phien,phieu,chanDoan,suaDuoc,danhMuc,dsRang,
                    dot,danhDauDot,moi->{
                if(!Objects.equals(dot,moi)){dot=moi;danhDauDot=false;capNhatDot();dienDichVu();}
            },chon->{danhDauDot=chon;capNhatDot();},ds->{cacPhacDo=ds;capNhatDot();},
                    new KeHoachDieuTriBUS(phien),bus,new TaiChinhKeHoachBUS(phien),true);
            phacDoTab.ganDieuHuong(this::xemPhieuLienQuan,()->napPhacDoSauLienKet("Đã cập nhật phác đồ."));
            vungPhacDo.add(phacDoTab);
        }
        phacDoTab.napTuPhienKham(cacPhacDo,taiChinhPhacDo,dot,danhDauDot,phieu,suaDuoc,chanDoan,dsRang);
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
        if(hoSoTab.dangGhi()||phacDoTab!=null&&phacDoTab.dangGhi())return;
        if((hoSoTab.coBanNhap()||phacDoTab!=null&&phacDoTab.coBanNhap())
                &&!xacNhan(this,"Tiền sử hoặc phác đồ có thay đổi chưa lưu. Tiếp tục hoàn tất lượt khám và bỏ các thay đổi này?"))return;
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
            if(!t.thuTheoHoaDonTong())for(var u:t.donVi())
                if(ketQuaBuoi.get(u.ma())==DonViDieuTri.KetQua.HOAN_THANH)phi=phi.add(u.soTien());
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
            if(t.thuTheoHoaDonTong())cacKhoan.add("Dịch vụ trong phác đồ được thu trên hóa đơn phác đồ.");
            else for(var u:t.donVi())if(ketQuaBuoi.get(u.ma())==DonViDieuTri.KetQua.HOAN_THANH)
                cacKhoan.add(u.tenKemPhamVi()+" · "+ThoiGian.tien(u.soTien()));
            if(chotDot.isVisible()&&chotDot.isSelected())cacKhoan.add("Khoản thu đợt · "+
                    (t.tienDo().giaDot()==null?"Chờ xác nhận":ThoiGian.tien(t.tienDo().giaDot())));
            dongThu.setText(html(String.join("\n",cacKhoan)));
            tong.setText(!du?"Chờ chọn kết quả":phi.signum()==0&&!soTien.startsWith("Chờ")?"Không có khoản thu cho lượt này":"Tổng cần thu cho lượt này · "+soTien);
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
        PhongCachLamSang.dienTrangThai(trangThaiKham,phieu.getTrangThaiKham()+" · Chỉ đọc");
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
        if(donThuocPanel!=null){
            GiaoDienChung.them(noi,donThuocPanel);
            var xemAnh=PhongCachLichHen.nutGon("Xem ảnh X-quang",false);
            xemAnh.addActionListener(e->moAnhXQuang());GiaoDienChung.them(noi,xemAnh);
        }
        doiTrang(the("Thông tin phiếu khám",noi),dangKham()?new JButton[]{kiemTraCa}:
                new JButton[0]);
    }

    private List<DeXuatTaiKham> deXuatCuaLuot() throws Exception {
        return deXuatBUS.theoPhieu(maPhieu).stream().filter(x->x.maDotDieuTri()==null&&maPhieu.equals(x.maPhieuKhamNguon())).toList();
    }

    private void hienKham() {
        PhongCachLamSang.dienTrangThai(trangThaiKham,phieu.getTrangThaiKham().toString());
        if(donThuocPanel!=null&&donThuocPanel.getParent()!=vungDonThuoc)vungDonThuoc.add(donThuocPanel);
        doiTrang(trangKham,new JButton[]{luuNhap,tiep});
    }

    private void doiTrang(JPanel p,JButton[] nut) {
        noiDung.removeAll();
        noiDung.add(canhBaoPhacDo,BorderLayout.NORTH);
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
        TroGiupGUI.ganF1(d,title.contains("phác đồ")?"plan":"exam");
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

    private enum BieuTuongKham { CHUA_GHI_NHAN, DA_XAC_NHAN, CANH_BAO }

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

    public String chuDeTroGiup(){
        return switch(cacTab.getSelectedIndex()){
            case 1 -> "plan";
            case 2 -> "record";
            default -> "exam";
        };
    }

    public boolean dangKham() { return phieu!=null && phieu.getTrangThaiKham()==TrangThaiKham.DANG_KHAM; }
    public boolean coTheRoiTrang() {
        if(Boolean.TRUE.equals(getClientProperty("dangGhi"))||cuaSoPhu!=null&&cuaSoPhu.isShowing()
                ||hoSoTab.dangGhi()||phacDoTab!=null&&phacDoTab.dangGhi())return false;
        boolean nhapKham=suaDuoc&&(danhDauDot||!Objects.equals(banDaLuu,banNhap()));
        return !nhapKham&&!hoSoTab.coBanNhap()&&(phacDoTab==null||!phacDoTab.coBanNhap())
                ||xacNhan(this,"Rời lượt khám và bỏ các thay đổi chưa lưu?");
    }
}
