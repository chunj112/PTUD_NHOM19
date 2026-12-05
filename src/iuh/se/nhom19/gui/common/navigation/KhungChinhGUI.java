package iuh.se.nhom19.gui.common.navigation;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import iuh.se.nhom19.bus.tiepnhan.DanhSachChoKhamBUS;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.danhmuc.ThuocBUS;
import iuh.se.nhom19.bus.thanhtoan.ThuNganBUS;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.gui.auth.DangNhapGUI;
import iuh.se.nhom19.gui.canhan.lichlamviec.LichCaNhanGUI;
import iuh.se.nhom19.gui.canhan.taikhoan.TaiKhoanCaNhanGUI;
import iuh.se.nhom19.gui.canhan.taikhoan.DoiMatKhauDialog;
import iuh.se.nhom19.bus.taikhoan.TaiKhoanCaNhanBUS;
import iuh.se.nhom19.gui.common.layout.ManHinhGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.letan.hosobenhnhan.HoSoBenhNhanGUI;
import iuh.se.nhom19.gui.letan.lichhen.TiepNhanLichHenGUI;
import iuh.se.nhom19.gui.letan.thungan.ThuNganGUI;
import iuh.se.nhom19.gui.nhasi.danhsachcho.DanhSachChoKhamGUI;
import iuh.se.nhom19.gui.nhasi.khambenh.KhamBenhGUI;
import iuh.se.nhom19.gui.quanly.baocao.BaoCaoGUI;
import iuh.se.nhom19.gui.quanly.dichvu.DichVuGUI;
import iuh.se.nhom19.gui.quanly.dichvu.GoiDieuTriGUI;
import iuh.se.nhom19.gui.quanly.nhansu.NhanSuGUI;
import iuh.se.nhom19.gui.quanly.phancong.PhanCongGUI;
import iuh.se.nhom19.gui.quanly.thuoc.QuanLyThuocGUI;
import iuh.se.nhom19.gui.support.about.GioiThieuGUI;
import iuh.se.nhom19.gui.support.help.TroGiupGUI;
import iuh.se.nhom19.gui.yta.danhsachcho.DanhSachYTaGUI;

public class KhungChinhGUI extends JPanel {
    private final JFrame cuaSo;
    private final PhienDangNhap phien;
    private final JPanel noiDung=new JPanel(new BorderLayout());
    private final JLabel lblDuongDan=GiaoDienChung.chu("Dashboard",13,false);
    private final JLabel lblDongHo=GiaoDienChung.chu("",12,false);
    private final Timer nhipDongHo=new Timer(1000,e->capNhatDongHo());
    private final SidebarPanel sidebar;
    private final boolean theoDoiThuNgan;
    private final Timer nhipChoThu=new Timer(30000,e->taiBadgeThuNgan());
    private SwingWorker<Integer,Void> tacVuChoThu;
    private int lanCapNhatChoThu;
    private MucSidebar mucHienTai;
    private TroGiupGUI troGiup;
    private boolean dangMoKham;
    private int lanDieuHuong;

    public KhungChinhGUI(JFrame cuaSo,PhienDangNhap phien){
        this(cuaSo,phien,null);
    }

    KhungChinhGUI(JFrame cuaSo,PhienDangNhap phien,JPanel trangBanDau){
        if(!phien.daDangNhap())throw new IllegalStateException("Chưa đăng nhập.");
        this.cuaSo=cuaSo;this.phien=phien;
        theoDoiThuNgan=trangBanDau==null&&chucVu()==ChucVu.LE_TAN;
        setLayout(new BorderLayout());
        sidebar=new SidebarPanel(phien.getTaiKhoan().getNhanVien(),this::moMuc,
                ()->moTroGiup(cuaSo,null),this::moGioiThieu,this::moTaiKhoan,this::doiMatKhau,this::dangXuat);
        add(sidebar,BorderLayout.WEST);
        var workspace=new JPanel(new BorderLayout());
        var top=new JPanel(new BorderLayout(12,0));
        top.setBackground(Color.WHITE);
        top.setBorder(new EmptyBorder(10,18,10,18));
        top.setPreferredSize(new Dimension(0,52));
        top.add(lblDuongDan);top.add(lblDongHo,BorderLayout.EAST);
        workspace.add(top,BorderLayout.NORTH);workspace.add(noiDung);add(workspace);
        capNhatDongHo();
        TroGiupGUI.phim(this,KeyStroke.getKeyStroke("F1"),"troGiup",()->moTroGiup(cuaSo,null));
        hienThi(MucSidebar.DASHBOARD,trangBanDau==null?new DashboardGUI(phien,this::moTuDashboard):trangBanDau);
        if(trangBanDau==null&&chucVu()==ChucVu.LE_TAN)taiBadgeLichHen();
    }

    private ChucVu chucVu(){return phien.getTaiKhoan().getNhanVien().getChucVu();}
    private JPanel trangHienTai(){return noiDung.getComponentCount()==0?null:(JPanel)noiDung.getComponent(0);}

    private void moMuc(MucSidebar muc){
        if(!phien.daDangNhap()||!MucSidebar.theoChucVu(chucVu()).contains(muc))return;
        if(muc==mucHienTai&&(muc!=MucSidebar.KHAM_BENH||trangHienTai() instanceof KhamBenhGUI k&&k.dangKham()))return;
        if(!coTheRoiTrang())return;
        if(muc==MucSidebar.KHAM_BENH){moPhieuDangKham(null);return;}
        JPanel trang=switch(muc){
            case DASHBOARD -> new DashboardGUI(phien,this::moTuDashboard);
            case NHAN_SU -> new NhanSuGUI(phien);
            case PHAN_CONG -> new PhanCongGUI(phien);
            case DICH_VU -> new DichVuGUI(phien);
            case THUOC -> new QuanLyThuocGUI(new ThuocBUS(phien));
            case GOI_DIEU_TRI -> new GoiDieuTriGUI(phien);
            case BAO_CAO -> new BaoCaoGUI(phien);
            case THU_NGAN -> taoTrangThuNgan();
            case HO_SO -> new HoSoBenhNhanGUI(phien);
            case CHO_KHAM -> chucVu()==ChucVu.Y_TA?new DanhSachYTaGUI(phien):new DanhSachChoKhamGUI(phien,this::moKhamBenh);
            case LICH_LAM_VIEC -> new LichCaNhanGUI(phien);
            case LICH_HEN -> taoTrangLich();
            case KHAM_BENH -> throw new IllegalStateException("Cần ngữ cảnh lượt khám.");
        };
        hienThi(muc,trang);
    }

    private void moTuDashboard(DashboardGUI.Lenh lenh){
        if(!(trangHienTai() instanceof DashboardGUI)||!phien.daDangNhap())return;
        switch(lenh.dich()){
            case LICH -> moMuc(MucSidebar.LICH_HEN);
            case THU_NGAN -> moMuc(MucSidebar.THU_NGAN);
            case HO_SO -> moMuc(MucSidebar.HO_SO);
            case PHAN_CONG -> moMuc(MucSidebar.PHAN_CONG);
            case CHO_KHAM -> moMuc(MucSidebar.CHO_KHAM);
            case LICH_LAM -> moMuc(MucSidebar.LICH_LAM_VIEC);
            case HEN_MOI,TIEP_NHAN,CHO_DAT -> {
                if(chucVu()!=ChucVu.LE_TAN)return;
                moMuc(MucSidebar.LICH_HEN);
                if(trangHienTai() instanceof TiepNhanLichHenGUI trang)SwingUtilities.invokeLater(()->{
                    if(!phien.daDangNhap()||trangHienTai()!=trang)return;
                    switch(lenh.dich()){
                        case HEN_MOI -> trang.themMoi();
                        case TIEP_NHAN -> trang.tiepNhanKhachKhongHen();
                        case CHO_DAT -> trang.moDeXuat(null,null);
                        default -> {}
                    }
                });
            }
            case CHO_LAP,DU_NO -> {
                if(chucVu()!=ChucVu.LE_TAN)return;
                moMuc(MucSidebar.THU_NGAN);
                if(trangHienTai() instanceof ThuNganGUI trang)trang.locTuDashboard(lenh.dich()==DashboardGUI.Dich.DU_NO);
            }
            case TIEP_TUC -> {
                if(chucVu()==ChucVu.NHA_SI&&lenh.maPhieu()!=null)moPhieuDangKham(lenh.maPhieu());
            }
        }
    }

    private void moTaiKhoan(){
        if(!phien.daDangNhap())return;
        if(trangHienTai() instanceof TaiKhoanCaNhanGUI taiKhoan){
            taiKhoan.tieuDiem();
            return;
        }
        if(!coTheRoiTrang())return;
        var trang=new TaiKhoanCaNhanGUI(phien,nv->sidebar.capNhatNhanVien(nv));
        hienThi(null,trang);
        trang.tieuDiem();
    }

    private void doiMatKhau(){
        if(phien.daDangNhap())DoiMatKhauDialog.mo(this,new TaiKhoanCaNhanBUS(phien));
    }

    private void dangXuat(){
        if(!phien.daDangNhap())return;
        if(JOptionPane.showConfirmDialog(this,"Đăng xuất khỏi phiên làm việc hiện tại?","Đăng xuất",
                JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION||!coTheRoiTrang())return;
        phien.ketThuc();
        lanDieuHuong++;
        for(Window w:cuaSo.getOwnedWindows())w.dispose();
        noiDung.removeAll();
        cuaSo.setContentPane(new DangNhapGUI(cuaSo,phien));
        cuaSo.revalidate();cuaSo.repaint();
    }

    public void moTroGiup(Window chu,String chuDe){
        if(!phien.daDangNhap())return;
        String id=chuDe==null?nguCanhTroGiup():chuDe;
        if(troGiup!=null&&troGiup.isDisplayable()){
            troGiup.moChuDe(id);troGiup.toFront();return;
        }
        troGiup=new TroGiupGUI(chu,chucVu());
        troGiup.moChuDe(id);
        troGiup.setVisible(true);
    }

    private String nguCanhTroGiup(){
        if(trangHienTai() instanceof KhamBenhGUI k)return k.chuDeTroGiup();
        return mucHienTai==null?"account":mucHienTai.huongDan;
    }

    private void moGioiThieu(){if(phien.daDangNhap())new GioiThieuGUI(cuaSo).setVisible(true);}

    private TiepNhanLichHenGUI taoTrangLich(){
        var trang=new TiepNhanLichHenGUI(phien);
        trang.addPropertyChangeListener("soChoDatLich",e->{
            if(phien.daDangNhap()&&trangHienTai()==trang)sidebar.capNhatChoDatLich((Integer)e.getNewValue());
        });
        return trang;
    }

    private void taiBadgeLichHen(){
        new SwingWorker<Integer,Void>(){
            @Override protected Integer doInBackground() throws Exception{return new DeXuatTaiKhamBUS(phien).demChoDatLich();}
            @Override protected void done(){
                if(!phien.daDangNhap()||trangHienTai() instanceof TiepNhanLichHenGUI)return;
                try{sidebar.capNhatChoDatLich(get());}
                catch(java.util.concurrent.ExecutionException e){sidebar.capNhatChoDatLich(0);}
                catch(InterruptedException e){Thread.currentThread().interrupt();}
            }
        }.execute();
    }

    private ThuNganGUI taoTrangThuNgan(){
        var trang=new ThuNganGUI(phien);
        trang.addPropertyChangeListener(ThuNganGUI.THAY_DOI_CHO_THU,e->{
            if(phien.daDangNhap()&&trangHienTai()==trang){
                lanCapNhatChoThu++;
                sidebar.capNhatChoThu((Integer)e.getNewValue());
            }
        });
        return trang;
    }

    private void taiBadgeThuNgan(){
        if(!phien.daDangNhap()||tacVuChoThu!=null)return;
        int lan=lanCapNhatChoThu;
        tacVuChoThu=new SwingWorker<>(){
            @Override protected Integer doInBackground() throws Exception {
                return new ThuNganBUS(phien).demChoThu();
            }
            @Override protected void done(){
                if(tacVuChoThu!=this)return;
                tacVuChoThu=null;
                if(!isDisplayable()||!phien.daDangNhap()||lan!=lanCapNhatChoThu)return;
                try{sidebar.capNhatChoThu(get());}
                catch(java.util.concurrent.ExecutionException e){/* Giữ số gần nhất cho đến lần tải sau. */}
                catch(InterruptedException e){Thread.currentThread().interrupt();}
            }
        };
        tacVuChoThu.execute();
    }

    public void moLichTuThuNgan(PhienDangNhap phien,DeXuatTaiKhamBUS.LichTiepTheo yeuCau,boolean xem,Runnable ve){
        if(this.phien!=phien||!phien.daDangNhap()||chucVu()!=ChucVu.LE_TAN||!coTheRoiTrang())return;
        var trang=taoTrangLich();
        trang.nutVeThuNgan(ve);
        hienThi(MucSidebar.LICH_HEN,trang);
        SwingUtilities.invokeLater(()->{
            if(trangHienTai()!=trang||!phien.daDangNhap())return;
            if(xem)trang.xemLichTuThuNgan(yeuCau.deXuat().maLichHieuLuc(),yeuCau.lich().ngay());
            else trang.moDeXuat(yeuCau.deXuat().soDienThoai(),yeuCau.deXuat());
        });
    }

    public void veChiTietThu(ThuNganGUI trang,String maPhieu){
        if(!phien.daDangNhap()||chucVu()!=ChucVu.LE_TAN)return;
        hienThi(MucSidebar.THU_NGAN,trang);trang.moChiTiet(maPhieu);
    }

    private void moKhamBenh(String maPhieu){
        if(!phien.daDangNhap()||chucVu()!=ChucVu.NHA_SI)return;
        hienThi(MucSidebar.KHAM_BENH,new KhamBenhGUI(phien,maPhieu,this::hienDanhSachNhaSi));
    }

    private void hienDanhSachNhaSi(){
        if(!phien.daDangNhap()||chucVu()!=ChucVu.NHA_SI)return;
        hienThi(MucSidebar.CHO_KHAM,new DanhSachChoKhamGUI(phien,this::moKhamBenh));
    }

    private void moPhieuDangKham(String maPhieuMongDoi){
        if(dangMoKham)return;
        dangMoKham=true;
        int lan=lanDieuHuong;
        new SwingWorker<PhieuKham,Void>(){
            @Override protected PhieuKham doInBackground() throws Exception{return new DanhSachChoKhamBUS(phien).layDangKham();}
            @Override protected void done(){
                dangMoKham=false;
                if(lan!=lanDieuHuong||!phien.daDangNhap())return;
                try{
                    var phieu=get();
                    if(phieu==null||maPhieuMongDoi!=null&&!maPhieuMongDoi.equals(phieu.getMaPhieuKham()))
                        hienDanhSachNhaSi();
                    else moKhamBenh(phieu.getMaPhieuKham());
                }catch(java.util.concurrent.ExecutionException e){
                    JOptionPane.showMessageDialog(KhungChinhGUI.this,
                            "Không kiểm tra được phiếu đang khám. Vui lòng kiểm tra kết nối và thử lại.",
                            "Không thể mở khám bệnh",JOptionPane.ERROR_MESSAGE);
                }catch(InterruptedException e){Thread.currentThread().interrupt();}
            }
        }.execute();
    }

    public boolean coTheRoiTrang(){
        return switch(trangHienTai()){
            case TaiKhoanCaNhanGUI trang -> trang.coTheRoiTrang();
            case HoSoBenhNhanGUI trang -> trang.coTheRoiTrang();
            case KhamBenhGUI trang -> trang.coTheRoiTrang();
            case TiepNhanLichHenGUI trang -> trang.coTheRoiTrang();
            case ThuNganGUI trang -> trang.coTheRoiTrang();
            case DanhSachChoKhamGUI trang -> trang.coTheRoiTrang();
            case ManHinhGUI trang -> trang.coTheRoiTrang();
            case BaoCaoGUI trang -> trang.coTheRoiTrang();
            case null,default -> true;
        };
    }

    private void hienThi(MucSidebar muc,JPanel trang){
        lanDieuHuong++;
        if(trangHienTai()!=trang){
            noiDung.removeAll();noiDung.add(trang);noiDung.revalidate();noiDung.repaint();
        }
        mucHienTai=muc;sidebar.chon(muc);
        lblDuongDan.setText(chucVu().getTenHienThi()+" / "+(muc==null?"Tài khoản cá nhân":muc.ten));
    }

    private void capNhatDongHo(){lblDongHo.setText(ThoiGian.bayGio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));}
    @Override public void addNotify(){
        super.addNotify();
        capNhatDongHo();
        nhipDongHo.start();
        if(theoDoiThuNgan){
            taiBadgeThuNgan();
            nhipChoThu.start();
        }
    }

    @Override public void removeNotify(){
        nhipDongHo.stop();
        nhipChoThu.stop();
        var tacVu=tacVuChoThu;
        tacVuChoThu=null;
        if(tacVu!=null)tacVu.cancel(true);
        super.removeNotify();
    }
}
