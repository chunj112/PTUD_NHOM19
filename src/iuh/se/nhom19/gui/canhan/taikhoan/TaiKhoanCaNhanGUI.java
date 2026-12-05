package iuh.se.nhom19.gui.canhan.taikhoan;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import iuh.se.nhom19.bus.taikhoan.TaiKhoanCaNhanBUS;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.utils.security.PhienDangNhap;

public class TaiKhoanCaNhanGUI extends JPanel {
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final TaiKhoanCaNhanBUS bus;
    private final JLabel bao=GiaoDienChung.chu(" ",13,false);
    private final JPanel hoSo=PhongCachLichHen.card(), caNhan=PhongCachLichHen.card();
    private final JButton sua=PhongCachLichHen.nut("Chỉnh sửa",false);
    private final JButton doi=PhongCachLichHen.nut("Đổi mật khẩu",false);
    private final JTextField ten=new JTextField(), sdt=new JTextField(), email=new JTextField(), diaChi=new JTextField();
    private final BoChonNgay sinh=new BoChonNgay((LocalDate)null);
    private final JComboBox<String> gioiTinh=new JComboBox<>(new String[]{"Nam","Nữ","Khác"});
    private final String tenDangNhap;
    private final Consumer<NhanVien> capNhatSidebar;
    private NhanVien nhanVien;
    private boolean dangSua;
    private List<String> banGoc=List.of();

    public TaiKhoanCaNhanGUI(PhienDangNhap phien,Consumer<NhanVien> capNhatSidebar) {
        this(phien,new TaiKhoanCaNhanBUS(phien),capNhatSidebar);
    }

    TaiKhoanCaNhanGUI(PhienDangNhap phien,TaiKhoanCaNhanBUS bus,Consumer<NhanVien> capNhatSidebar) {
        this.bus=bus;
        this.capNhatSidebar=capNhatSidebar;
        tenDangNhap=phien.getTaiKhoan().getTenDangNhap();
        nhanVien=phien.getTaiKhoan().getNhanVien();
        setLayout(new BorderLayout(0,12));
        setBackground(GiaoDienChung.NEN);
        setBorder(new EmptyBorder(18,24,14,24));
        add(GiaoDienChung.chu("Tài khoản cá nhân",24,true),BorderLayout.NORTH);
        add(bao,BorderLayout.SOUTH);

        var noiDung=GiaoDienChung.doc();
        GiaoDienChung.them(noiDung,hoSo);
        JPanel hang=new JPanel(new GridBagLayout());
        hang.setOpaque(false);
        var cot=new GridBagConstraints();
        cot.fill=GridBagConstraints.HORIZONTAL;
        cot.anchor=GridBagConstraints.NORTH;
        cot.weightx=.65;
        cot.insets=new Insets(0,0,0,12);
        hang.add(caNhan,cot);
        cot.gridx=1;
        cot.weightx=.35;
        cot.insets=new Insets(0,0,0,0);
        hang.add(taoBaoMat(),cot);
        hang.setAlignmentX(Component.LEFT_ALIGNMENT);
        noiDung.add(hang);
        add(PhongCachLichHen.cuonDoc(noiDung));

        sua.addActionListener(e->moForm());
        doi.addActionListener(e->DoiMatKhauDialog.mo(this,bus));
        hienThongTin();
        TacVuGUI.chay(this,bao,bus::layThongTin,nv->{
            if(nv!=null){nhanVien=nv;hienThongTin();}
        });
    }

    private JPanel taoBaoMat() {
        var the=PhongCachLichHen.card();
        var noiDung=GiaoDienChung.doc();
        var nhan=GiaoDienChung.chu("Bảo mật",16,true);
        nhan.setIcon(BieuTuongMenu.KHOA);
        GiaoDienChung.them(noiDung,nhan);
        GiaoDienChung.them(noiDung,giaTri("Mật khẩu","••••••••"));
        noiDung.add(doi);
        the.add(noiDung,BorderLayout.NORTH);
        return the;
    }

    private void hienThongTin(){
        hoSo.removeAll();
        JPanel dau=new JPanel(new BorderLayout(12,0));
        dau.setOpaque(false);
        dau.add(GiaoDienChung.avatarChu(nhanVien.getHoTen()),BorderLayout.WEST);
        var tenVaVaiTro=GiaoDienChung.doc();
        tenVaVaiTro.add(iuh.se.nhom19.gui.common.theme.PhongCachLamSang.vanBan(nhanVien.getHoTen(),22,true));
        tenVaVaiTro.add(GiaoDienChung.chu(nhanVien.getChucVu().toString(),13,false));
        dau.add(tenVaVaiTro);
        hoSo.add(dau,BorderLayout.NORTH);
        hoSo.add(PhongCachLichHen.hang(giaTri("Mã nhân viên",nhanVien.getMaNV()),giaTri("Tên đăng nhập",tenDangNhap),
                giaTri("Chức vụ",nhanVien.getChucVu().toString())));

        dangSua=false;
        var noiDung=GiaoDienChung.doc();
        GiaoDienChung.them(noiDung,giaTri("Họ và tên",nhanVien.getHoTen()));
        GiaoDienChung.them(noiDung,PhongCachLichHen.hang(
                giaTri("Ngày sinh",nhanVien.getNgaySinh()==null?null:nhanVien.getNgaySinh().format(NGAY)),
                giaTri("Giới tính",nhanVien.getGioiTinh())));
        GiaoDienChung.them(noiDung,PhongCachLichHen.hang(giaTri("SĐT",nhanVien.getSoDienThoai()),giaTri("Email",nhanVien.getEmail())));
        noiDung.add(giaTri("Địa chỉ",nhanVien.getDiaChi()));
        dienCaNhan(noiDung,sua);
        revalidate();
        repaint();
    }

    private void moForm(){
        bao.setText(" ");
        dangSua=true;
        napForm();
        var noiDung=GiaoDienChung.doc();
        GiaoDienChung.them(noiDung,PhongCachLichHen.oNhap("Họ và tên *",ten));
        GiaoDienChung.them(noiDung,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày sinh *",sinh),PhongCachLichHen.oNhap("Giới tính *",gioiTinh)));
        GiaoDienChung.them(noiDung,PhongCachLichHen.hang(PhongCachLichHen.oNhap("SĐT *",sdt),PhongCachLichHen.oNhap("Email",email)));
        GiaoDienChung.them(noiDung,PhongCachLichHen.oNhap("Địa chỉ",diaChi));
        var huy=PhongCachLichHen.nut("Hủy",false);
        var moi=PhongCachLichHen.nut("Làm mới",false);
        var luu=PhongCachLichHen.nut("Lưu thông tin",true);
        huy.addActionListener(e->{if(coTheRoiTrang()){bao.setText(" ");hienThongTin();}});
        moi.addActionListener(e->{if(coTheRoiTrang()){bao.setText(" ");napForm();}});
        luu.addActionListener(e->luu());
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        nut.setOpaque(false);
        nut.add(huy);nut.add(moi);nut.add(luu);
        noiDung.add(nut);
        dienCaNhan(noiDung,null);
        ten.requestFocusInWindow();
    }

    private void dienCaNhan(JPanel noiDung,JButton nut){
        caNhan.removeAll();
        var dau=new JPanel(new BorderLayout());
        dau.setOpaque(false);
        dau.add(GiaoDienChung.chu("Thông tin cá nhân",16,true));
        if(nut!=null)dau.add(nut,BorderLayout.EAST);
        caNhan.add(dau,BorderLayout.NORTH);
        caNhan.add(noiDung);
        caNhan.revalidate();
        caNhan.repaint();
    }

    private void napForm(){
        ten.setText(nhanVien.getHoTen());
        sinh.setNgay(nhanVien.getNgaySinh());
        gioiTinh.setSelectedItem(nhanVien.getGioiTinh());
        sdt.setText(nhanVien.getSoDienThoai());
        email.setText(nhanVien.getEmail());
        diaChi.setText(nhanVien.getDiaChi());
        banGoc=anhNhap();
    }

    private List<String> anhNhap(){
        return List.of(ten.getText(),sinh.getText(),Objects.toString(gioiTinh.getSelectedItem(),""),
                sdt.getText(),email.getText(),diaChi.getText());
    }

    private void luu(){
        var n=new NhanVien();
        n.setMaNV(nhanVien.getMaNV());
        n.setChucVu(nhanVien.getChucVu());
        n.setTrangThaiLamViec(nhanVien.isTrangThaiLamViec());
        n.setHoTen(ten.getText().trim());
        n.setNgaySinh(sinh.getNgay());
        n.setGioiTinh(Objects.toString(gioiTinh.getSelectedItem(),""));
        n.setSoDienThoai(sdt.getText().trim());
        n.setEmail(email.getText().trim());
        n.setDiaChi(diaChi.getText().trim());
        TacVuGUI.chay(this,bao,()->{bus.luu(n);return n;},nv->{
            nhanVien=nv;
            hienThongTin();
            capNhatSidebar.accept(nv);
            bao.setForeground(GiaoDienChung.XANH);
            bao.setText("Đã lưu thông tin cá nhân.");
        });
    }

    public void tieuDiem(){sua.requestFocusInWindow();}

    public boolean coTheRoiTrang(){
        if(Boolean.TRUE.equals(getClientProperty("dangGhi")))return false;
        return !dangSua||banGoc.equals(anhNhap())||JOptionPane.showConfirmDialog(this,
                "Bỏ thay đổi thông tin cá nhân chưa lưu?","Xác nhận",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }

    private JPanel giaTri(String ten,String noiDung){
        var p=GiaoDienChung.doc();
        var nhan=GiaoDienChung.chu(ten,12,false);
        nhan.setForeground(GiaoDienChung.PHU);
        p.add(nhan);
        var giaTri=GiaoDienChung.chu(noiDung==null||noiDung.isBlank()?"Chưa cập nhật":noiDung,14,true);
        p.add(giaTri);
        return p;
    }
}
