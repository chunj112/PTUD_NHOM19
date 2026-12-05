package iuh.se.nhom19.gui.letan.lichhen;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.hosobenhan.HoSoBenhNhanBUS;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.components.TimSDTGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.navigation.BieuTuongMenu;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public class DeXuatTaiKhamPanel extends JPanel {
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String CHO="CHO_DAT_LICH";
    private final DeXuatTaiKhamBUS bus;
    private final JLabel bao=GiaoDienChung.chu(" ",13,false);
    private final DefaultTableModel model=new DefaultTableModel(new String[]{
        "Ngày tạo","Bệnh nhân","SĐT","Nha sĩ","Phác đồ","Đợt / buổi","Lý do","Ngày gợi ý","Phút","Trạng thái"
    },0) {
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable bang=new JTable(model);
    private List<DeXuatTaiKham> ds=List.of();

    public DeXuatTaiKhamPanel(PhienDangNhap phien,String soDienThoai,Consumer<DeXuatTaiKham> chon){
        this(phien,soDienThoai,chon,new DeXuatTaiKhamBUS(phien));
    }

    DeXuatTaiKhamPanel(PhienDangNhap phien,String soDienThoai,Consumer<DeXuatTaiKham> chon,DeXuatTaiKhamBUS bus){
        this(bus);
        model.setColumnIdentifiers(new String[]{"STT","Bệnh nhân","SĐT","Nội dung khám","Nguồn","Nha sĩ","Ngày dự kiến","Thời lượng","Trạng thái"});
        int[] rong={140,106,240,80,118,104,87,124};
        for(int i=0;i<rong.length;i++)bang.getColumnModel().getColumn(i+1).setPreferredWidth(rong[i]);
        PhongCachLichHen.cotSoThuTu(bang);
        bang.getColumn("Thời lượng").setMinWidth(86);
        bang.getColumn("Trạng thái").setMinWidth(128);
        PhongCachLichHen.toMauCotTrangThai(bang);
        bang.setDefaultRenderer(Object.class,new javax.swing.table.DefaultTableCellRenderer(){
            @Override protected void setValue(Object v){
                super.setValue(v);
                setToolTipText(v==null?null:v.toString());
            }
        });
        bang.setRowHeight(46);
        bang.getColumn("Nội dung khám").setCellRenderer(PhongCachLichHen.oNhieuDong());
        PhongCachLichHen.canChieuCaoDong(bang,"Nội dung khám");
        var sdt=new JTextField(Objects.toString(soDienThoai,""));
        var nguon=new JComboBox<>(new String[]{"Tất cả nguồn","Theo phác đồ","Tái khám thông thường"});
        var trangThai=new JComboBox<>(new String[]{"Chờ xử lý","Chờ đặt lịch","Cần đặt lại lịch","Yêu cầu đổi lịch","Đã đặt lịch","Tất cả"});
        var tai=PhongCachLichHen.nut("Làm mới",false);
        PhongCachLichHen.ganIcon(tai,BieuTuongMenu.LAM_MOI);
        var dat=PhongCachLichHen.nut("Đặt lại lịch",true);
        dat.setText("Đặt lịch");
        var xoa=nutXoa();
        var dau=GiaoDienChung.doc();
        var tieuDe=new JPanel(new BorderLayout());
        tieuDe.setOpaque(false);
        tieuDe.add(GiaoDienChung.chu("Chờ đặt lịch",21,true),BorderLayout.WEST);
        tieuDe.add(tai,BorderLayout.EAST);
        GiaoDienChung.them(dau,tieuDe);
        var chuaDat=GiaoDienChung.chu("—",18,true);
        var datLai=GiaoDienChung.chu("—",18,true);
        var doiLich=GiaoDienChung.chu("—",18,true);
        GiaoDienChung.them(dau,PhongCachLichHen.hang(
                PhongCachLichHen.chiSo("Chờ đặt lịch",BieuTuongMenu.CA,chuaDat),
                PhongCachLichHen.chiSo("Cần đặt lại",BieuTuongMenu.THEM_LICH,datLai),
                PhongCachLichHen.chiSo("Yêu cầu đổi lịch",BieuTuongMenu.LAM_MOI,doiLich)));
        GiaoDienChung.them(dau,PhongCachLichHen.hang(PhongCachLichHen.oNhap("SĐT bệnh nhân",sdt),
                PhongCachLichHen.oNhap("Nguồn yêu cầu",nguon),PhongCachLichHen.oNhap("Trạng thái",trangThai)));
        add(dau,BorderLayout.NORTH);
        var chan=new JPanel(new BorderLayout());
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));
        nut.add(xoa);nut.add(dat);chan.add(bao,BorderLayout.CENTER);chan.add(nut,BorderLayout.EAST);
        add(chan,BorderLayout.SOUTH);
        List<DeXuatTaiKham> tatCa=new ArrayList<>();
        dat.setEnabled(false);
        bang.getSelectionModel().addListSelectionListener(e->{
            var d=dongChon();
            dat.setEnabled(d!=null&&CHO.equals(d.trangThai()));
            dat.setText(d!=null&&d.yeuCauDoiLich()?"Đổi lịch":d!=null&&d.datLai()?"Đặt lại lịch":"Đặt lịch");
        });
        Runnable loc=()->{
            bang.clearSelection();
            String tt=(String)trangThai.getSelectedItem();
            ds=tatCa.stream().filter(d->TimSDTGUI.khop(d.soDienThoai(),sdt.getText().trim()))
                    .filter(d->nguon.getSelectedIndex()==0||Objects.equals(nguon.getSelectedItem(),d.tenNguon()))
                    .filter(d->"Tất cả".equals(tt)||"Chờ xử lý".equals(tt)&&CHO.equals(d.trangThai())
                            ||Objects.equals(tt,d.tenTrangThai())).toList();
            model.setRowCount(0);
            for(var d:ds)model.addRow(new Object[]{null,d.hoTen(),d.soDienThoai(),noiDungChoDat(d),
                d.maDotDieuTri()==null?"Tái khám":"Phác đồ",Objects.toString(d.tenNhaSi(),d.maNhaSi()),
                ngayDuKien(d),d.thoiLuongDuKien()+" phút",d.tenTrangThai()});
            bao.setForeground(GiaoDienChung.PHU);
            bao.setText(ds.isEmpty()?"Không có yêu cầu phù hợp.":ds.size()+" yêu cầu");
        };
        TimSDTGUI.khiNhap(sdt,loc);
        TimSDTGUI.goiYHoSo(sdt,new HoSoBenhNhanBUS(phien)::layDanhSach,()->true,loc,loi->{});
        nguon.addActionListener(e->loc.run());trangThai.addActionListener(e->loc.run());
        Consumer<List<DeXuatTaiKham>> dien=rows->{
            tatCa.clear();tatCa.addAll(rows);
            chuaDat.setText(Long.toString(soYeuCau(rows,"Chờ đặt lịch")));
            datLai.setText(Long.toString(soYeuCau(rows,"Cần đặt lại lịch")));
            doiLich.setText(Long.toString(soYeuCau(rows,"Yêu cầu đổi lịch")));
            loc.run();
        };
        Runnable tra=()->TacVuGUI.chay(this,bao,bus::danhSach,dien);
        xoa.addActionListener(e->xoaDeXuat(bus::danhSach,dien));
        tai.addActionListener(e->tra.run());
        dat.addActionListener(e->{
            var d=dongChon();
            if(d!=null&&CHO.equals(d.trangThai()))chon.accept(d);
        });
        SwingUtilities.invokeLater(tra);
    }

    private static long soYeuCau(List<DeXuatTaiKham> ds,String trangThai) {
        return ds.stream().filter(d->trangThai.equals(d.tenTrangThai())).count();
    }

    private static String ngayDuKien(DeXuatTaiKham d){
        if(d.tuNgay()==null)return "Chưa xác định";
        return d.tuNgay().format(NGAY)+(d.denNgay()==null||d.denNgay().equals(d.tuNgay())?"":" – "+d.denNgay().format(NGAY));
    }

    private static String noiDungChoDat(DeXuatTaiKham d){
        return "<html><b>"+html(d.lyDo())+"</b><br><span style='color:#64748B'>"+html(d.tenDot())
                +(d.tenDot()==null?"Tái khám":d.tenBuoi()==null?"":" · "+html(d.tenBuoi()))+"</span></html>";
    }

    private static String html(String s){
        return Objects.toString(s,"").replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }

    private DeXuatTaiKham dongChon(){
        int i=bang.getSelectedRow();
        return i<0?null:ds.get(bang.convertRowIndexToModel(i));
    }

    public DeXuatTaiKhamPanel(PhienDangNhap phien,String maPhieu,List<DichVu> danhMuc,String benhNhan){
        this(new DeXuatTaiKhamBUS(phien));
        JPanel form=GiaoDienChung.doc();
        var ngayGoiY=new BoChonNgay(ThoiGian.homNay().plusDays(7));
        ngayGoiY.setChanNgayQuaKhu(true);
        var lyDo=new JTextField("Tái khám");
        var ghiChu=new JTextField();
        var duKien=danhMuc.stream().filter(d->"DV001".equals(d.getMaDV())).map(d->
                new DichVuLichHen(d.getMaDV(),d.getTenDV(),d.getThoiGianThucHien())).toList();
        int phutToiThieu=duKien.isEmpty()?1:duKien.getFirst().getThoiLuong();
        var thoiLuong=new JSpinner(new SpinnerNumberModel(Math.max(30,phutToiThieu),phutToiThieu,720,5));
        GiaoDienChung.them(form,GiaoDienChung.chu(benhNhan+" · Nha sĩ "+phien.getTaiKhoan().getNhanVien().getHoTen(),13,true));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Nội dung tái khám *",lyDo));
        GiaoDienChung.them(form,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày gợi ý *",ngayGoiY),
                PhongCachLichHen.oNhap("Thời lượng (phút) *",thoiLuong)));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Ghi chú",ghiChu));
        var tao=PhongCachLichHen.nut("Đề xuất tái khám",true);
        var xoa=nutXoa();
        GiaoDienChung.them(form,GiaoDienChung.hang(xoa,tao));
        GiaoDienChung.them(form,bao);
        add(form,BorderLayout.SOUTH);
        String trung="Phiếu này đã có đề xuất tái khám độc lập cùng ngày và lý do.";
        Runnable capNhatNut=()->{
            boolean daCo=ds.stream().anyMatch(d->d.trungDeXuatDocLap(maPhieu,ngayGoiY.getNgay(),lyDo.getText()));
            tao.setEnabled(!daCo);
            tao.setToolTipText(daCo?trung:null);
            if(daCo){bao.setForeground(GiaoDienChung.DO);bao.setText(trung);}
            else if(trung.equals(bao.getText()))bao.setText(" ");
        };
        TimSDTGUI.khiNhap(ngayGoiY,capNhatNut);
        TimSDTGUI.khiNhap(lyDo,capNhatNut);
        Consumer<List<DeXuatTaiKham>> doc=rows->{
            bang.clearSelection();
            ds=rows.stream().filter(d->d.maDotDieuTri()==null&&!"DA_HUY".equals(d.trangThai())).toList();
            hien();
            capNhatNut.run();
        };
        xoa.addActionListener(e->xoaDeXuat(()->bus.theoPhieu(maPhieu),doc));
        tao.addActionListener(e->{
            try{
                thoiLuong.commitEdit();
                if(duKien.isEmpty())throw new IllegalArgumentException("Chưa có dịch vụ khám áp dụng cho tái khám.");
                var input=new DeXuatTaiKham(null,null,null,null,null,ngayGoiY.getNgay(),null,(int)thoiLuong.getValue(),
                        lyDo.getText(),ghiChu.getText(),null,null,null,duKien);
                DeXuatTaiKhamBUS.kiemTra(input);
                if(JOptionPane.showConfirmDialog(this,"Gửi yêu cầu tái khám cho lễ tân?","Xác nhận",
                        JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
                TacVuGUI.chay(this,bao,()->{bus.tao(maPhieu,input);return bus.theoPhieu(maPhieu);},rows->{
                    doc.accept(rows);bao.setForeground(GiaoDienChung.XANH);
                    bao.setText("Đã gửi yêu cầu vào danh sách Chờ đặt lịch.");
                });
            }catch(java.text.ParseException ex){
                bao.setForeground(GiaoDienChung.DO);bao.setText("Thời lượng không hợp lệ.");
            }catch(IllegalArgumentException ex){
                bao.setForeground(GiaoDienChung.DO);bao.setText(ex.getMessage());
            }
        });
        SwingUtilities.invokeLater(()->TacVuGUI.chay(this,bao,()->bus.theoPhieu(maPhieu),doc));
    }

    private DeXuatTaiKhamPanel(DeXuatTaiKhamBUS bus){
        this.bus=bus;
        setLayout(new BorderLayout(12,12));
        setBorder(BorderFactory.createEmptyBorder(12,14,12,14));
        PhongCachLichHen.bang(bang,false);
        bang.setRowHeight(34);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var cotTrangThai=bang.getColumnModel().getColumn(model.findColumn("Trạng thái"));
        cotTrangThai.setMinWidth(126);
        cotTrangThai.setPreferredWidth(136);
        add(PhongCachLichHen.cuonBang(bang),BorderLayout.CENTER);
    }

    private JButton nutXoa(){
        var xoa=PhongCachLichHen.nut("Xóa đề xuất",false);
        GiaoDienChung.nutNguyHiem(xoa);
        xoa.setEnabled(false);
        bang.getSelectionModel().addListSelectionListener(e->{
            var d=dongChon();
            xoa.setEnabled(d!=null&&CHO.equals(d.trangThai())&&d.maBuoi()==null);
        });
        return xoa;
    }

    private void xoaDeXuat(Callable<List<DeXuatTaiKham>> tai,Consumer<List<DeXuatTaiKham>> dien){
        var d=dongChon();
        if(d==null||!CHO.equals(d.trangThai()))return;
        if(JOptionPane.showConfirmDialog(this,"Xóa đề xuất tái khám ("+ngayDuKien(d)+")?",
                "Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        TacVuGUI.chay(this,bao,()->{bus.xoa(d.maDX());return tai.call();},rows->{
            dien.accept(rows);
            bao.setForeground(GiaoDienChung.XANH);
            bao.setText("Đã xóa đề xuất tái khám.");
        });
    }

    private static String tenNhaSi(DeXuatTaiKham d){
        return d.tenNhaSi()==null?d.maNhaSi():d.tenNhaSi()+" ("+d.maNhaSi()+")";
    }

    private void hien(){
        model.setRowCount(0);
        for(var d:ds)model.addRow(new Object[]{
            d.ngayTao()==null?"—":d.ngayTao().format(NGAY),d.hoTen(),d.soDienThoai(),tenNhaSi(d),
            Objects.toString(d.tenPhacDo(),"—"),d.tenDot()==null?"Tái khám độc lập":d.tenDot()+(d.tenBuoi()==null?"":" · "+d.tenBuoi()),
            d.lyDo(),ngayDuKien(d),
            d.thoiLuongDuKien(),d.tenTrangThai()
        });
    }
}
