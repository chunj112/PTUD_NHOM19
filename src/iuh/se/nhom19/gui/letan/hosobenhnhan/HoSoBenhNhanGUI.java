package iuh.se.nhom19.gui.letan.hosobenhnhan;

import java.awt.*;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.hosobenhan.HoSoBenhNhanBUS;
import iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.components.TimSDTGUI;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public class HoSoBenhNhanGUI extends JPanel {
    private static final String GOI_Y="Nhập một phần SĐT để tìm bệnh nhân.";
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final HoSoBenhNhanBUS bus;
    private final TaiChinhKeHoachPanel phacDo;
    private final JTextField tim=new JTextField(), ten=new JTextField(), sdt=new JTextField(), diaChi=new JTextField();
    private final BoChonNgay sinh=new BoChonNgay((LocalDate)null);
    private final JComboBox<String> gioiTinh=new JComboBox<>(new String[]{"Nam","Nữ"});
    private final JLabel ketQuaTim=GiaoDienChung.chu(GOI_Y,13,false), bao=GiaoDienChung.chu(" ",13,false);
    private final JButton timKiem=PhongCachLichHen.nut("Tìm kiếm",true);
    private final DefaultListModel<BenhNhan> danhSach=new DefaultListModel<>();
    private final JList<BenhNhan> dsBenhNhan=new JList<>(danhSach);
    private final Timer goiY=new Timer(275,e->timHoSo());
    private final JPanel khungChiTiet=new JPanel(new CardLayout());
    private final JPanel benPhai=new JPanel(new BorderLayout(0,8));
    private final JPanel dauBenhNhan=PhongCachLichHen.card();
    private final JPanel caNhan=new JPanel(new BorderLayout());
    private final JPanel lichSuPanel=new JPanel(new BorderLayout(0,8));
    private final JPanel noiDungTab=new JPanel(new CardLayout());
    private final JLabel baoLichSu=GiaoDienChung.chu(" ",13,false);
    private final DefaultTableModel lichSu=new DefaultTableModel(new String[]{"Ngày khám","Nha sĩ","Lý do","Trạng thái"},0){
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable bangLichSu=new JTable(lichSu);
    private BenhNhan chon;
    private boolean dangSua, dangDien, lichSuDaTai;
    private int lanTim, lanLichSu, tabHienTai;
    private List<String> banGoc=List.of();
    private JButton[] tab;

    public HoSoBenhNhanGUI(PhienDangNhap phien){
        this(new HoSoBenhNhanBUS(phien),new TaiChinhKeHoachBUS(phien));
    }

    HoSoBenhNhanGUI(HoSoBenhNhanBUS bus,TaiChinhKeHoachBUS taiChinh){
        this.bus=bus;
        phacDo=new TaiChinhKeHoachPanel(taiChinh);
        setLayout(new BorderLayout(0,12));
        setBackground(GiaoDienChung.NEN);
        setBorder(new EmptyBorder(18,24,14,24));
        add(taoThanhTim(),BorderLayout.NORTH);
        add(bao,BorderLayout.SOUTH);
        var trai=PhongCachLichHen.card();
        trai.add(GiaoDienChung.chu("Danh sách bệnh nhân",16,true),BorderLayout.NORTH);
        var cuonTrai=new JScrollPane(dsBenhNhan);
        cuonTrai.setBorder(null);
        dsBenhNhan.setBackground(Color.WHITE);
        trai.add(cuonTrai);
        dsBenhNhan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dsBenhNhan.setCellRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                super.getListCellRendererComponent(list,value,index,selected,focus);
                if(value instanceof BenhNhan b){
                    setText("<html><b>"+PhongCachLamSang.thoat(b.getHoTen())+"</b><br><small>"
                            +PhongCachLamSang.thoat(b.getSoDienThoai())+" · "+PhongCachLamSang.thoat(b.getMaBN())
                            +"<br>"+ngay(b.getNgaySinh())+" · "+gioiTinh(b)+"</small></html>");
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0,selected?3:0,1,0,selected?GiaoDienChung.CHU_DAO:GiaoDienChung.VIEN),
                            new EmptyBorder(8,8,8,8)));
                    setBackground(selected?Color.decode("#EAF5F6"):Color.WHITE);
                    setForeground(GiaoDienChung.CHU);
                }
                return this;
            }
        });
        dsBenhNhan.addListSelectionListener(e->{
            if(e.getValueIsAdjusting()||dangDien)return;
            var moi=dsBenhNhan.getSelectedValue();
            if(moi==chon)return;
            if(!coTheRoiTrang()){
                dangDien=true;
                dsBenhNhan.setSelectedValue(chon,true);
                dangDien=false;
                return;
            }
            chonBenhNhan(moi);
        });

        taoChiTiet();
        var split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,trai,khungChiTiet);
        split.setResizeWeight(.30);
        split.setDividerSize(8);
        split.setBorder(null);
        trai.setMinimumSize(new Dimension(185,0));
        khungChiTiet.setMinimumSize(new Dimension(390,0));
        add(split);
        split.setDividerLocation(250);
        split.addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override public void componentResized(java.awt.event.ComponentEvent e){
                if(split.getWidth()<=0)return;
                split.setDividerLocation(.30);
                split.removeComponentListener(this);
            }
        });
    }

    private JPanel taoThanhTim(){
        var dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,GiaoDienChung.chu("Hồ sơ bệnh nhân",24,true));
        var hang=new JPanel(new BorderLayout(12,0));
        hang.setOpaque(false);
        var nhom=new JPanel(new BorderLayout(8,0));
        nhom.setOpaque(false);
        tim.putClientProperty("JTextField.placeholderText","Nhập số điện thoại");
        nhom.add(PhongCachLichHen.oNhap("SĐT bệnh nhân",tim));
        var nut=new JPanel(new BorderLayout());
        nut.setOpaque(false);
        PhongCachLichHen.ganIcon(timKiem,BieuTuongMenu.TIM_KIEM);
        nut.add(timKiem,BorderLayout.SOUTH);
        nhom.add(nut,BorderLayout.EAST);
        hang.add(nhom,BorderLayout.WEST);
        ketQuaTim.setForeground(GiaoDienChung.PHU);
        hang.add(ketQuaTim,BorderLayout.CENTER);
        hang.setAlignmentX(Component.LEFT_ALIGNMENT);
        dau.add(hang);
        goiY.setRepeats(false);
        tim.addActionListener(e->timHoSo());
        timKiem.addActionListener(e->timHoSo());
        TimSDTGUI.khiNhap(tim,()->{
            if(dangDien||dangSua)return;
            goiY.stop();
            lanTim++;
            dienKetQua(List.of());
            ketQuaTim.setText(GOI_Y);
            bao.setText(" ");
            if(HoSoBenhNhanBUS.tuKhoaSDTHopLe(tim.getText().strip()))goiY.restart();
        });
        return dau;
    }

    private void taoChiTiet(){
        var trong=GiaoDienChung.chu("Chọn bệnh nhân để xem hồ sơ.",15,true);
        trong.setHorizontalAlignment(SwingConstants.CENTER);
        trong.setIcon(BieuTuongMenu.CA_NHAN);
        khungChiTiet.setOpaque(false);
        benPhai.setOpaque(false);
        noiDungTab.setOpaque(false);
        khungChiTiet.add(trong,"trong");
        khungChiTiet.add(benPhai,"chiTiet");
        caNhan.setOpaque(false);
        var dau=new JPanel(new BorderLayout(0,8));
        dau.setOpaque(false);
        dau.add(dauBenhNhan,BorderLayout.NORTH);
        var thanhTab=new JPanel(new FlowLayout(FlowLayout.LEFT,4,0));
        thanhTab.setOpaque(false);
        tab=new JButton[]{PhongCachLichHen.nutTab("Thông tin cá nhân",BieuTuongMenu.CA_NHAN),
                PhongCachLichHen.nutTab("Lịch sử khám",BieuTuongMenu.DANH_SACH),
                PhongCachLichHen.nutTab("Phác đồ điều trị",BieuTuongMenu.PHAC_DO)};
        for(int i=0;i<tab.length;i++){
            int muc=i;
            tab[i].addActionListener(e->chonTab(muc));
            thanhTab.add(tab[i]);
        }
        dau.add(thanhTab);
        benPhai.add(dau,BorderLayout.NORTH);
        noiDungTab.add(PhongCachLichHen.cuonDoc(caNhan),"0");
        lichSuPanel.setOpaque(false);
        PhongCachLichHen.bang(bangLichSu,false);
        bangLichSu.getColumn("Lý do").setCellRenderer(PhongCachLichHen.oNhieuDong());
        PhongCachLichHen.canChieuCaoDong(bangLichSu,"Lý do");
        lichSuPanel.add(baoLichSu,BorderLayout.NORTH);
        lichSuPanel.add(PhongCachLichHen.cuonBang(bangLichSu));
        noiDungTab.add(lichSuPanel,"1");
        noiDungTab.add(phacDo,"2");
        benPhai.add(noiDungTab);
        chonTab(0);
    }

    private void chonTab(int i){
        tabHienTai=i;
        for(int j=0;j<tab.length;j++)PhongCachLichHen.tabGon(tab[j],i==j);
        ((CardLayout)noiDungTab.getLayout()).show(noiDungTab,Integer.toString(i));
        if(i==1)taiLichSu();
        else if(i==2)phacDo.taiNeuCan();
    }

    private void timHoSo(){
        goiY.stop();
        if(dangSua||Boolean.TRUE.equals(getClientProperty("dangGhi")))return;
        String tu=tim.getText().strip();
        int lan=++lanTim;
        if(tu.isEmpty()){dienKetQua(List.of());ketQuaTim.setText(GOI_Y);return;}
        if(!HoSoBenhNhanBUS.tuKhoaSDTHopLe(tu)){
            ketQuaTim.setText("Nhập từ 1 đến 10 chữ số.");
            return;
        }
        ketQuaTim.setText("Đang tìm hồ sơ…");
        new SwingWorker<List<BenhNhan>,Void>(){
            @Override protected List<BenhNhan> doInBackground()throws Exception{return bus.layDanhSach(tu);}
            @Override protected void done(){
                if(lan!=lanTim||!tu.equals(tim.getText().strip())||dangSua)return;
                try{
                    var rows=get();
                    dienKetQua(rows);
                    ketQuaTim.setText(rows.isEmpty()?"Không tìm thấy bệnh nhân có SĐT chứa "+tu+"."
                            :rows.size()==HoSoBenhNhanBUS.GIOI_HAN_GOI_Y&&tu.length()<10
                                ?rows.size()+" gợi ý · Nhập thêm số để thu hẹp kết quả."
                                :rows.size()+" kết quả");
                }catch(Exception loi){
                    ketQuaTim.setText("Chưa tra cứu được hồ sơ. Vui lòng thử lại.");
                }
            }
        }.execute();
    }

    private void dienKetQua(List<BenhNhan> rows){
        dangDien=true;
        danhSach.clear();
        danhSach.addAll(rows);
        dsBenhNhan.clearSelection();
        if(rows.size()==1)dsBenhNhan.setSelectedIndex(0);
        dangDien=false;
        chonBenhNhan(dsBenhNhan.getSelectedValue());
    }

    private void chonBenhNhan(BenhNhan b){
        chon=b;
        dangSua=false;
        tim.setEnabled(true);
        timKiem.setEnabled(true);
        lanLichSu++;
        lichSuDaTai=false;
        lichSu.setRowCount(0);
        phacDo.chonBenhNhan(b==null?null:b.getMaBN());
        bao.setText(" ");
        ((CardLayout)khungChiTiet.getLayout()).show(khungChiTiet,b==null?"trong":"chiTiet");
        if(b==null){
            ten.setText("");
            return;
        }
        dienHeader();
        napForm();
        hienThongTin();
        chonTab(tabHienTai);
    }

    private void dienHeader(){
        dauBenhNhan.removeAll();
        dauBenhNhan.add(GiaoDienChung.avatarChu(chon.getHoTen()),BorderLayout.WEST);
        var noi=GiaoDienChung.doc();
        noi.add(PhongCachLamSang.vanBan(chon.getHoTen(),20,true));
        var ns=chon.getNgaySinh();
        String tuoi=ns==null||ns.isAfter(ThoiGian.homNay())?"":(" · "+Period.between(ns,ThoiGian.homNay()).getYears()+" tuổi");
        noi.add(PhongCachLamSang.vanBan(chon.getMaBN()+" · "+gioiTinh(chon)+tuoi+" · "+chon.getSoDienThoai(),13,false));
        dauBenhNhan.add(noi);
        dauBenhNhan.revalidate();
        dauBenhNhan.repaint();
    }

    private void taiLichSu(){
        if(chon==null||lichSuDaTai)return;
        String ma=chon.getMaBN();
        int lan=++lanLichSu;
        lichSuDaTai=true;
        baoLichSu.setText("Đang tải lịch sử khám…");
        new SwingWorker<List<Object[]>,Void>(){
            @Override protected List<Object[]> doInBackground()throws Exception{return bus.layLichSu(ma);}
            @Override protected void done(){
                if(lan!=lanLichSu)return;
                try{
                    var rows=get();
                    for(var dong:rows)lichSu.addRow(new Object[]{ngay((LocalDate)dong[0]),dong[1],
                            PhongCachLamSang.html(Objects.toString(dong[2],"—")),dong[3]});
                    baoLichSu.setText(rows.isEmpty()?"Chưa có lịch sử khám.":" ");
                }catch(Exception loi){
                    lichSuDaTai=false;
                    baoLichSu.setText("Chưa tải được lịch sử khám. Bấm tab để thử lại.");
                }
            }
        }.execute();
    }

    private void hienThongTin(){
        dangSua=false;
        tim.setEnabled(true);
        timKiem.setEnabled(true);
        var noi=GiaoDienChung.doc();
        GiaoDienChung.them(noi,PhongCachLichHen.hang(giaTri("Mã bệnh nhân",chon.getMaBN()),giaTri("Họ và tên",chon.getHoTen())));
        GiaoDienChung.them(noi,PhongCachLichHen.hang(giaTri("SĐT",chon.getSoDienThoai()),giaTri("Ngày sinh",ngay(chon.getNgaySinh()))));
        GiaoDienChung.them(noi,giaTri("Giới tính",gioiTinh(chon)));
        noi.add(giaTri("Địa chỉ",chon.getDiaChi()));
        var sua=PhongCachLichHen.nut("Sửa thông tin",false);
        sua.addActionListener(e->moForm());
        dienCaNhan(noi,sua);
    }

    private void moForm(){
        dangSua=true;
        goiY.stop();
        lanTim++;
        tim.setEnabled(false);
        timKiem.setEnabled(false);
        napForm();
        bao.setText(" ");
        var noi=GiaoDienChung.doc();
        GiaoDienChung.them(noi,giaTri("Mã bệnh nhân",chon.getMaBN()));
        GiaoDienChung.them(noi,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Họ và tên *",ten),PhongCachLichHen.oNhap("SĐT *",sdt)));
        GiaoDienChung.them(noi,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày sinh *",sinh),PhongCachLichHen.oNhap("Giới tính *",gioiTinh)));
        GiaoDienChung.them(noi,PhongCachLichHen.oNhap("Địa chỉ",diaChi));
        var huy=PhongCachLichHen.nut("Hủy",false);
        var moi=PhongCachLichHen.nut("Làm mới",false);
        var luu=PhongCachLichHen.nut("Lưu",true);
        huy.addActionListener(e->{if(coTheRoiTrang()){bao.setText(" ");hienThongTin();}});
        moi.addActionListener(e->{if(coTheRoiTrang()){bao.setText(" ");napForm();}});
        luu.addActionListener(e->luu());
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        nut.setOpaque(false);nut.add(huy);nut.add(moi);nut.add(luu);
        noi.add(nut);
        dienCaNhan(noi,null);
    }

    private void dienCaNhan(JPanel noi,JButton nut){
        var card=PhongCachLichHen.card();
        var dau=new JPanel(new BorderLayout());
        dau.setOpaque(false);
        dau.add(GiaoDienChung.chu("Thông tin cá nhân",16,true));
        if(nut!=null)dau.add(nut,BorderLayout.EAST);
        card.add(dau,BorderLayout.NORTH);
        card.add(noi);
        caNhan.removeAll();
        caNhan.add(card,BorderLayout.NORTH);
        caNhan.revalidate();
        caNhan.repaint();
    }

    private void napForm(){
        ten.setText(chon.getHoTen());
        sdt.setText(chon.getSoDienThoai());
        diaChi.setText(chon.getDiaChi());
        sinh.setNgay(chon.getNgaySinh());
        gioiTinh.setSelectedIndex(chon.isGioiTinh()?0:1);
        banGoc=anhNhap();
    }

    private List<String> anhNhap(){
        return List.of(ten.getText(),sdt.getText(),sinh.getText(),diaChi.getText(),Integer.toString(gioiTinh.getSelectedIndex()));
    }

    private void luu(){
        var moi=new BenhNhan(chon.getMaBN(),ten.getText().strip(),gioiTinh.getSelectedIndex()==0,sinh.getNgay(),
                sdt.getText().strip(),diaChi.getText().strip());
        TacVuGUI.chay(this,bao,()->{bus.luu(moi);return moi;},b->{
            int i=dsBenhNhan.getSelectedIndex();
            chon=b;
            dangDien=true;
            danhSach.set(i,b);
            boolean canDoiTuKhoa=!TimSDTGUI.khop(b.getSoDienThoai(),tim.getText().strip());
            if(canDoiTuKhoa){
                tim.setText(b.getSoDienThoai());
                danhSach.clear();
                danhSach.addElement(b);
                dsBenhNhan.setSelectedIndex(0);
                ketQuaTim.setText("1 kết quả · Đang xem SĐT vừa lưu.");
            }
            dangDien=false;
            dienHeader();
            hienThongTin();
            bao.setForeground(GiaoDienChung.XANH);
            bao.setText("Đã lưu thông tin bệnh nhân.");
        });
    }

    public boolean coTheRoiTrang(){
        if(Boolean.TRUE.equals(getClientProperty("dangGhi")))return false;
        return !dangSua||banGoc.equals(anhNhap())||JOptionPane.showConfirmDialog(this,
                "Bỏ thay đổi hồ sơ chưa lưu?","Xác nhận",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }

    @Override public void removeNotify(){
        goiY.stop();
        lanTim++;
        lanLichSu++;
        super.removeNotify();
    }

    private static JPanel giaTri(String ten,String noiDung){
        var p=GiaoDienChung.doc();
        var nhan=GiaoDienChung.chu(ten,12,false);
        nhan.setForeground(GiaoDienChung.PHU);
        p.add(nhan);
        p.add(PhongCachLamSang.vanBan(noiDung==null||noiDung.isBlank()?"Chưa cập nhật":noiDung,14,true));
        return p;
    }

    private static String gioiTinh(BenhNhan b){return b.isGioiTinh()?"Nam":"Nữ";}
    private static String ngay(LocalDate d){return d==null?"Chưa cập nhật":d.format(NGAY);}
}
