package iuh.se.nhom19.gui.nhasi.danhsachcho;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.tiepnhan.DanhSachChoKhamBUS;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.gui.common.components.BoChonNgay;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public final class DanhSachChoKhamGUI extends JPanel {
    private final DanhSachChoKhamBUS bus;
    private final KhamBenhBUS kham;
    private final Consumer<String> mo;
    private final BoChonNgay ngay=new BoChonNgay();
    private final JComboBox<String> trangThai=new JComboBox<>(new String[]{"Tất cả","Chờ khám","Đang khám"});
    private final JLabel tongQuan=GiaoDienChung.chu(" ",16,true), bao=GiaoDienChung.chu(" ",13,false);
    private final JButton batDau=PhongCachLichHen.nut("Bắt đầu khám",true),
            tiepTuc=PhongCachLichHen.nut("Tiếp tục khám",true);
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"STT","Bệnh nhân","Mã phiếu",
            "Lý do khám","Nha sĩ phụ trách","Trạng thái"},0) {
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable bang=new JTable(model);
    private final CardLayout card=new CardLayout();
    private final JPanel vungBang=new JPanel(card);
    private List<PhieuKham> ds=List.of(), hienThi=List.of();
    private PhieuKham dangKham;
    private final Timer dongBo;

    public DanhSachChoKhamGUI(PhienDangNhap phien,Consumer<String> mo) {
        this(new DanhSachChoKhamBUS(phien),new KhamBenhBUS(phien),mo);
    }

    DanhSachChoKhamGUI(DanhSachChoKhamBUS bus,KhamBenhBUS kham,Consumer<String> mo) {
        this.bus=bus;this.kham=kham;this.mo=mo;
        setBackground(GiaoDienChung.NEN);setLayout(new BorderLayout(0,14));
        setBorder(BorderFactory.createEmptyBorder(18,24,14,24));
        JPanel dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,GiaoDienChung.chu("Danh sách chờ khám",25,true));
        JPanel tong=PhongCachLichHen.card();tong.add(tongQuan);
        GiaoDienChung.them(dau,tong);
        JPanel loc=new JPanel(new GridBagLayout());loc.setOpaque(false);
        for(JComponent o:List.of(PhongCachLichHen.oNhap("Ngày khám",ngay),
                PhongCachLichHen.oNhap("Trạng thái",trangThai),tiepTuc))GiaoDienChung.themBoLoc(loc,o);
        GiaoDienChung.them(dau,loc);
        add(dau,BorderLayout.NORTH);
        PhongCachLichHen.bang(bang,false);bang.setRowHeight(48);bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var leCot = BorderFactory.createEmptyBorder(0,12,0,12);
        bang.setDefaultRenderer(Object.class,new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table,Object giaTri,boolean chon,
                    boolean focus,int hang,int cot) {
                super.getTableCellRendererComponent(table,giaTri,chon,focus,hang,cot);
                setBorder(leCot);
                setHorizontalAlignment(SwingConstants.LEFT);
                setForeground(chon ? table.getSelectionForeground() : table.getForeground());
                return this;
            }
        });
        int[] rong={60,205,175,225,190,117};
        for(int i=0;i<rong.length;i++)bang.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        JLabel rongBang=GiaoDienChung.chu("Không có phiếu phù hợp. Đổi ngày hoặc trạng thái để xem các lượt khác.",15,true);
        rongBang.setHorizontalAlignment(SwingConstants.CENTER);
        vungBang.add(PhongCachLichHen.cuonBang(bang),"BANG");vungBang.add(rongBang,"RONG");
        JPanel the=PhongCachLichHen.card();the.add(vungBang);
        add(the,BorderLayout.CENTER);
        JPanel chan=new JPanel(new BorderLayout(10,0));chan.setOpaque(false);
        chan.add(bao,BorderLayout.CENTER);chan.add(batDau,BorderLayout.EAST);add(chan,BorderLayout.SOUTH);
        ngay.addActionListener(e->tai());trangThai.addActionListener(e->veBang(null));
        tiepTuc.addActionListener(e->{if(dangKham!=null)mo.accept(dangKham.getMaPhieuKham());});
        batDau.addActionListener(e->moPhieu());
        bang.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting())capNhatNut();});
        bang.addMouseListener(new java.awt.event.MouseAdapter(){
            @Override public void mouseClicked(java.awt.event.MouseEvent e){if(e.getClickCount()==2)batDau.doClick();}
        });
        capNhatNut();
        dongBo=new Timer(15000,e->{if(isShowing())tai();});
        SwingUtilities.invokeLater(this::tai);
    }

    @Override public void addNotify() {super.addNotify();if(dongBo!=null)dongBo.start();}
    @Override public void removeNotify() {if(dongBo!=null)dongBo.stop();super.removeNotify();}

    private void tai() {
        LocalDate d=ngay.getNgay();
        if(d==null)return;
        var truoc=chon();
        record DuLieu(List<PhieuKham> ds,PhieuKham dang){}
        TacVuGUI.chay(this,bao,()->new DuLieu(bus.layDanhSach(d),bus.layDangKham()),data->{
            ds=data.ds();dangKham=data.dang();
            var f=DateTimeFormatter.ofPattern("dd/MM/yyyy");
            tongQuan.setText(d.format(f)+"  ·  Chờ khám "+dem(TrangThaiKham.CHO_KHAM)
                    +"  ·  Đang khám "+dem(TrangThaiKham.DANG_KHAM));
            veBang(truoc==null?null:truoc.getMaPhieuKham());
        });
    }

    private long dem(TrangThaiKham tt){return ds.stream().filter(x->x.getTrangThaiKham()==tt).count();}

    private void veBang(String maChon) {
        hienThi=ds.stream().filter(p->p.getTrangThaiKham()==TrangThaiKham.CHO_KHAM
                        ||p.getTrangThaiKham()==TrangThaiKham.DANG_KHAM)
                .filter(p->trangThai.getSelectedIndex()==0||p.getTrangThaiKham().toString().equals(trangThai.getSelectedItem())).toList();
        model.setRowCount(0);
        int chon=-1;
        for(var p:hienThi) {
            model.addRow(new Object[]{String.format("%03d",p.getSoThuTu()),p.getBenhNhan().getHoTen(),
                    p.getMaPhieuKham(),p.getLyDo(),p.getNhaSi().getHoTen(),p.getTrangThaiKham()});
            if(p.getMaPhieuKham().equals(maChon))chon=model.getRowCount()-1;
        }
        if(chon>=0)bang.setRowSelectionInterval(chon,chon);
        card.show(vungBang,hienThi.isEmpty()?"RONG":"BANG");
        capNhatNut();
    }

    private PhieuKham chon() {
        int i=bang.getSelectedRow();
        return i<0?null:hienThi.get(bang.convertRowIndexToModel(i));
    }

    private void capNhatNut() {
        var p=chon();
        tiepTuc.setEnabled(dangKham!=null);
        String nhac = dangKham != null && dangKham.getNgayKham().isBefore(ThoiGian.homNay())
                ? "Còn phiếu " + dangKham.getMaPhieuKham() + " ngày "
                        + dangKham.getNgayKham().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        + ". Chọn Tiếp tục khám để xử lý trước."
                : "Hãy tiếp tục lượt đang khám trước khi bắt đầu phiếu khác.";
        if(p==null) {
            batDau.setEnabled(false);
            bao.setText(dangKham==null?"Chọn một lượt khám trong danh sách.":nhac);
            return;
        }
        var tt=p.getTrangThaiKham();
        batDau.setText(tt==TrangThaiKham.CHO_KHAM?"Bắt đầu khám":"Tiếp tục khám");
        batDau.setEnabled(tt!=TrangThaiKham.CHO_KHAM||dangKham==null);
        bao.setText(tt==TrangThaiKham.CHO_KHAM&&dangKham!=null?nhac:" ");
    }

    private void moPhieu() {
        var p=chon();
        if(p==null)return;
        if(p.getTrangThaiKham()!=TrangThaiKham.CHO_KHAM) {mo.accept(p.getMaPhieuKham());return;}
        if(dangKham!=null)return;
        TacVuGUI.chay(this,bao,()->kham.batDauKham(p.getMaPhieuKham()),x->mo.accept(x.getMaPhieuKham()));
    }
    public boolean coTheRoiTrang() {return !Boolean.TRUE.equals(getClientProperty("dangGhi"));}
}
