package iuh.se.nhom19.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.DeXuatTaiKhamBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.record.BuoiDieuTri;
import iuh.se.nhom19.entity.record.DeXuatTaiKham;
import iuh.se.nhom19.entity.record.DongBaoGiaDieuTri;
import iuh.se.nhom19.utils.*;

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

    private record DichDen(DotDieuTri dot,BuoiDieuTri buoi) {
        @Override public String toString(){return dot.getTen()+(buoi==null?"":" · "+buoi.ten());}
    }

    public DeXuatTaiKhamPanel(PhienDangNhap phien,String soDienThoai,Consumer<DeXuatTaiKham> chon){
        this(phien);
        var sdt = new ONhapSoDienThoai();
        sdt.setText(Objects.toString(soDienThoai, ""));
        var nhaSi=new JComboBox<String>(new String[]{"Tất cả nha sĩ"});
        var trangThai=new JComboBox<>(new String[]{"Chờ xử lý","Chờ đặt lịch","Cần đặt lại lịch","Đã đặt lịch","Đã hủy","Tất cả"});
        var tu=new BoChonNgay(null);
        var den=new BoChonNgay(null);
        var xoaNgay=PhongCachLichHen.nut("Xóa lọc ngày",false);
        var tai=PhongCachLichHen.nut("Làm mới",false);
        var dat=PhongCachLichHen.nut("Đặt lịch",true);
        var xoa=nutXoa();
        add(PhongCachLichHen.hang(PhongCachLichHen.oNhap("SĐT bệnh nhân",sdt),
                PhongCachLichHen.oNhap("Nha sĩ",nhaSi),PhongCachLichHen.oNhap("Từ ngày tạo",tu),
                PhongCachLichHen.oNhap("Đến ngày tạo",den),PhongCachLichHen.oNhap("Trạng thái",trangThai)),
                BorderLayout.NORTH);
        var chan=new JPanel(new BorderLayout());
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));
        nut.add(xoaNgay);nut.add(tai);nut.add(xoa);nut.add(dat);chan.add(bao,BorderLayout.CENTER);chan.add(nut,BorderLayout.EAST);
        add(chan,BorderLayout.SOUTH);
        List<DeXuatTaiKham> tatCa=new ArrayList<>();
        dat.setEnabled(false);
        bang.getSelectionModel().addListSelectionListener(e->{
            var d=dongChon();
            dat.setEnabled(d!=null&&CHO.equals(d.trangThai()));
        });
        Runnable loc=()->{
            bang.clearSelection();
            LocalDate dau=tu.getNgay(),cuoi=den.getNgay();
            int ns=nhaSi.getSelectedIndex();
            String nhan=(String)nhaSi.getSelectedItem(),tt=(String)trangThai.getSelectedItem();
            ds=tatCa.stream().filter(d->TimSDTGUI.khop(d.soDienThoai(),sdt.getText().trim()))
                    .filter(d->ns<=0||Objects.equals(nhan,tenNhaSi(d)))
                    .filter(d->"Tất cả".equals(tt)||"Chờ xử lý".equals(tt)&&CHO.equals(d.trangThai())
                            ||Objects.equals(tt,d.tenTrangThai()))
                    .filter(d->(dau==null||d.ngayTao()!=null&&!d.ngayTao().toLocalDate().isBefore(dau))
                            &&(cuoi==null||d.ngayTao()!=null&&!d.ngayTao().toLocalDate().isAfter(cuoi))).toList();
            hien();
            bao.setForeground(GiaoDienChung.PHU);
            bao.setText(dau!=null&&cuoi!=null&&cuoi.isBefore(dau)?"Ngày kết thúc phải từ ngày bắt đầu trở đi."
                    :ds.isEmpty()?"Không có đề xuất phù hợp.":ds.size()+" đề xuất");
        };
        TimSDTGUI.khiNhap(sdt,loc);
        nhaSi.addActionListener(e->loc.run());trangThai.addActionListener(e->loc.run());
        TimSDTGUI.khiNhap(tu,loc);TimSDTGUI.khiNhap(den,loc);
        xoaNgay.addActionListener(e->{tu.setNgay(null);den.setNgay(null);});
        Consumer<List<DeXuatTaiKham>> dien=rows->{
            tatCa.clear();tatCa.addAll(rows);
            var cu=nhaSi.getSelectedItem();
            nhaSi.removeAllItems();nhaSi.addItem("Tất cả nha sĩ");
            rows.stream().map(DeXuatTaiKhamPanel::tenNhaSi).distinct().sorted().forEach(nhaSi::addItem);
            if(cu!=null)nhaSi.setSelectedItem(cu);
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

    private DeXuatTaiKham dongChon(){
        int i=bang.getSelectedRow();
        return i>=0&&i<ds.size()?ds.get(i):null;
    }

    public DeXuatTaiKhamPanel(PhienDangNhap phien,String maPhieu,List<DichVu> danhMuc,List<DotDieuTri> cacDot,
                             String dotHienTai,String benhNhan){
        this(phien);
        JPanel form=GiaoDienChung.doc();
        var ngayGoiY=new BoChonNgay(null);
        ngayGoiY.setChanNgayQuaKhu(true);
        var denNgay=new BoChonNgay(null);
        denNgay.setChanNgayQuaKhu(true);
        var lyDo=new JTextField("Tái khám");
        var dot=new JComboBox<DichDen>();
        dot.addItem(null);
        var luaChon=new ArrayList<DichDen>();
        for(var d:cacDot){
            if(d.getCacBuoi().isEmpty())luaChon.add(new DichDen(d,null));
            else d.getCacBuoi().stream().filter(b->b.maPhieuKham()==null
                            &&(b.maLH()==null||"DA_HUY".equals(b.trangThaiLich())))
                    .forEach(b->luaChon.add(new DichDen(d,b)));
        }
        luaChon.forEach(dot::addItem);
        dot.setRenderer(new DefaultListCellRenderer(){
            @Override public java.awt.Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                return super.getListCellRendererComponent(l,v==null?"Tái khám độc lập":v,i,s,f);
            }
        });
        var dichVu=GiaoDienChung.chu(" ",13,false);
        Runnable deXuat=()->{
            var chon=(DichDen)dot.getSelectedItem();
            var b=chon==null?null:chon.buoi();
            var dau=b==null?null:b.tuNgay();
            var homNay=ThoiGian.homNay();
            ngayGoiY.setNgay(dau==null?homNay.plusDays(7):dau.isBefore(homNay)?homNay:dau);
            denNgay.setNgay(b!=null&&b.denNgay()!=null&&!b.denNgay().isBefore(ngayGoiY.getNgay())?b.denNgay():null);
            lyDo.setText(chon==null?"Tái khám":"Tiếp tục "+chon);
            var dv=dichVuDuKien(chon,danhMuc);
            var phamVi=chon==null?List.<String>of():chon.dot().getBaoGia().stream()
                    .filter(r->r.hienThiPhamVi()!=null&&dv.stream().anyMatch(x->r.maDV().equals(x.getMaDV())))
                    .map(DongBaoGiaDieuTri::hienThiPhamVi).distinct().toList();
            dichVu.setText(dv.isEmpty()?"Chưa có dịch vụ phù hợp":String.join(", ",dv.stream()
                    .map(DichVuLichHen::getTenDV).toList())+(phamVi.isEmpty()?"":" · "+String.join("; ",phamVi))
                    +" · "+thoiLuong(chon,dv)+" phút");
        };
        dot.addActionListener(e->deXuat.run());
        for(int i=1;i<dot.getItemCount();i++)if(Objects.equals(dotHienTai,dot.getItemAt(i).dot().getMaDot())){
            dot.setSelectedIndex(i);break;
        }
        if(dot.getSelectedIndex()==0&&dot.getItemCount()>1)dot.setSelectedIndex(1);
        deXuat.run();
        GiaoDienChung.them(form,GiaoDienChung.chu(benhNhan+" · Nha sĩ "+phien.getTaiKhoan().getNhanVien().getHoTen(),13,true));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Buổi cần tiếp tục",dot));
        GiaoDienChung.them(form,dichVu);
        GiaoDienChung.them(form,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Ngày tái khám gợi ý",ngayGoiY),
                PhongCachLichHen.oNhap("Đến ngày (tùy chọn)",denNgay)));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Lý do tái khám",lyDo));
        var tao=PhongCachLichHen.nut("Đề xuất tái khám",true);
        var xoa=nutXoa();
        GiaoDienChung.them(form,GiaoDienChung.hang(xoa,tao));
        GiaoDienChung.them(form,bao);
        add(form,BorderLayout.SOUTH);
        String trung="Phiếu này đã có đề xuất tái khám độc lập cùng ngày và lý do.";
        Runnable capNhatNut=()->{
            boolean daCo=dot.getSelectedItem()==null&&ds.stream().anyMatch(
                    d->d.trungDeXuatDocLap(maPhieu,ngayGoiY.getNgay(),lyDo.getText()));
            tao.setEnabled(!daCo);
            tao.setToolTipText(daCo?trung:null);
            if(daCo){
                bao.setForeground(GiaoDienChung.DO);
                bao.setText(trung);
            } else if(trung.equals(bao.getText())){
                bao.setText(" ");
            }
        };
        TimSDTGUI.khiNhap(ngayGoiY,capNhatNut);
        TimSDTGUI.khiNhap(lyDo,capNhatNut);
        dot.addActionListener(e->capNhatNut.run());
        Consumer<List<DeXuatTaiKham>> doc=rows->{
            bang.clearSelection();
            ds=rows.stream().filter(d->!"DA_HUY".equals(d.trangThai())).toList();
            hien();
            var cu=(DichDen)dot.getSelectedItem();
            var con=luaChon.stream().filter(c->ds.stream().noneMatch(d->Objects.equals(d.maDotDieuTri(),c.dot().getMaDot())
                    &&Objects.equals(d.maBuoi(),c.buoi()==null?null:c.buoi().maBuoi()))).toList();
            var cacMuc=new DefaultComboBoxModel<DichDen>();
            cacMuc.addElement(null);
            con.forEach(cacMuc::addElement);
            var moi=cu==null||con.contains(cu)?cu:con.stream().findFirst().orElse(null);
            cacMuc.setSelectedItem(moi);dot.setModel(cacMuc);
            if(!Objects.equals(cu,moi))deXuat.run();
            capNhatNut.run();
        };
        xoa.addActionListener(e->xoaDeXuat(()->bus.theoPhieu(maPhieu),doc));
        tao.addActionListener(e->{
            try {
                var chon=(DichDen)dot.getSelectedItem();
                var duKien=dichVuDuKien(chon,danhMuc);
                if(duKien.isEmpty())throw new IllegalArgumentException("Chưa có dịch vụ đang áp dụng cho đề xuất.");
                var input=new DeXuatTaiKham(null,null,null,null,chon==null?null:chon.dot().getMaDot(),ngayGoiY.getNgay(),
                        denNgay.getNgay(),thoiLuong(chon,duKien),lyDo.getText(),null,null,null,null,duKien,
                        null,null,chon==null||chon.buoi()==null?null:chon.buoi().maBuoi(),null,null,null,false);
                DeXuatTaiKhamBUS.kiemTra(input);
                if(JOptionPane.showConfirmDialog(this,"Tạo đề xuất cho "+(chon==null?"lần tái khám độc lập":chon)+"?",
                        "Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
                TacVuGUI.chay(this,bao,()->{bus.tao(maPhieu,input);return bus.theoPhieu(maPhieu);},rows->{
                    doc.accept(rows);bao.setForeground(GiaoDienChung.XANH);
                    bao.setText("Đã tạo đề xuất. Lễ tân sẽ chọn giờ và đặt lịch.");
                });
            } catch(IllegalArgumentException ex){
                bao.setForeground(GiaoDienChung.DO);bao.setText(ex.getMessage());
            }
        });
        SwingUtilities.invokeLater(()->TacVuGUI.chay(this,bao,()->bus.theoPhieu(maPhieu),doc));
    }

    private DeXuatTaiKhamPanel(PhienDangNhap phien){
        bus=new DeXuatTaiKhamBUS(phien);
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
            xoa.setEnabled(d!=null&&CHO.equals(d.trangThai()));
        });
        return xoa;
    }

    private void xoaDeXuat(Callable<List<DeXuatTaiKham>> tai,Consumer<List<DeXuatTaiKham>> dien){
        var d=dongChon();
        if(d==null||!CHO.equals(d.trangThai()))return;
        if(JOptionPane.showConfirmDialog(this,"Xóa đề xuất tái khám ngày "+NGAY.format(d.tuNgay())+"?",
                "Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        TacVuGUI.chay(this,bao,()->{bus.xoa(d.maDX());return tai.call();},rows->{
            dien.accept(rows);
            bao.setForeground(GiaoDienChung.XANH);
            bao.setText("Đã xóa đề xuất tái khám.");
        });
    }

    private static List<DichVuLichHen> dichVuDuKien(DichDen chon,List<DichVu> danhMuc){
        var ma=chon==null?List.of("DV001"):chon.buoi()==null?chon.dot().getDichVuDuKien():chon.buoi().dichVu();
        return danhMuc.stream().filter(d->ma.contains(d.getMaDV())).map(d->new DichVuLichHen(
                d.getMaDV(),d.getTenDV(),d.getThoiGianThucHien())).toList();
    }
    private static int thoiLuong(DichDen chon,List<DichVuLichHen> ds){
        int duKien=chon==null?30:chon.buoi()==null?chon.dot().getThoiLuong():chon.buoi().thoiLuong();
        return Math.max(duKien,ds.stream().mapToInt(DichVuLichHen::getThoiLuong).sum());
    }
    private static String tenNhaSi(DeXuatTaiKham d){
        return d.tenNhaSi()==null?d.maNhaSi():d.tenNhaSi()+" ("+d.maNhaSi()+")";
    }

    private void hien(){
        model.setRowCount(0);
        for(var d:ds)model.addRow(new Object[]{
            d.ngayTao()==null?"—":d.ngayTao().format(NGAY),d.hoTen(),d.soDienThoai(),tenNhaSi(d),
            Objects.toString(d.tenPhacDo(),"—"),d.tenDot()==null?"Tái khám độc lập":d.tenDot()+(d.tenBuoi()==null?"":" · "+d.tenBuoi()),
            d.lyDo(),d.tuNgay().format(NGAY)+(d.denNgay()==null?"":" – "+d.denNgay().format(NGAY)),
            d.thoiLuongDuKien(),d.tenTrangThai()
        });
    }
}
