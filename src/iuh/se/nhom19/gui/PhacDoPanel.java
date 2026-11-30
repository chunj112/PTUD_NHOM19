package iuh.se.nhom19.gui;
import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.KeHoachDieuTriBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;
public class PhacDoPanel extends JPanel {
    private final KeHoachDieuTriBUS bus;
    private final String maPhieu;
    private final JComboBox<KeHoachDieuTri> danhSach=new JComboBox<>();
    private final JTextField ten=new JTextField(),mucTieu=new JTextField(),phi=new JTextField(),ghiChu=new JTextField();
    private final BoChonNgay batDau=new BoChonNgay(),ketThuc=new BoChonNgay();
    private final JTextField tenDot=new JTextField(),noiDung=new JTextField(),phut=new JTextField("30"),ghiChuDot=new JTextField(),phiDot=new JTextField();
    private final BoChonNgay tuNgay=new BoChonNgay(),denNgay=new BoChonNgay();
    private final JComboBox<DichVu> dichVu=new JComboBox<>();
    private final DefaultTableModel model=new DefaultTableModel(new String[]{
        "Thứ tự","Đợt điều trị","Dịch vụ dự kiến","Phút","Trạng thái","Phiếu thực hiện","Lịch hẹn"
    }
    ,0){
        public boolean isCellEditable(int r,int c){
            return false;
        }
    }
    ;
    private final JTable bang=new JTable(model);
    private final JLabel bao=new JLabel(" "),thongTin=new JLabel("Chưa chọn kế hoạch"),taiChinh=new JLabel("Chi phí dự kiến chưa phải giá thỏa thuận hay doanh thu");
    private KeHoachDieuTri chon;
    private List<DotDieuTri> cacDot=new ArrayList<>();
    private boolean dirty,dangDien;
    private final boolean duocSua;
    private final String maNhaSi;
    private final List<JComponent> chinhSua=new ArrayList<>();
    public PhacDoPanel(PhienDangNhap phien,String maPhieu,boolean sua,List<DichVu> ds){
        bus=new KeHoachDieuTriBUS(phien);
        this.maPhieu=maPhieu;
        duocSua=sua;
        maNhaSi=phien==null?"":phien.getTaiKhoan().getNhanVien().getMaNV();
        setLayout(new BorderLayout(8,8));
        JPanel dau=GiaoDienChung.doc();
        JButton moi=GiaoDienChung.nut("Kế hoạch mới",false),tai=GiaoDienChung.nut("Tải lại kế hoạch",false);
        danhSach.setRenderer(new DefaultListCellRenderer(){
            public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                return super.getListCellRendererComponent(l,v instanceof KeHoachDieuTri k?k.getTen()+" · "+k.getTrangThai()+" · "+k.getMaNhaSiLap():"Chọn kế hoạch",i,s,f);
            }
        }
        );
        JButton soDu=GiaoDienChung.nut("Xem số dư phác đồ",false);
        soDu.addActionListener(e->TacVuGUI.chay(this,bao,()->new iuh.se.nhom19.bus.TaiChinhKeHoachBUS(phien).theoPhieu(maPhieu),rows->{
            String id=keHoachDangChon();
            taiChinh.setText(rows.stream().filter(k->k.maKHDT().equals(id)).map(Object::toString).findFirst().orElse("Chọn kế hoạch để xem số dư. Chưa chốt chi phí không đồng nghĩa 0 đ."));
        }
        ));
        GiaoDienChung.them(dau,GiaoDienChung.hang(danhSach,moi,tai,soDu));
        GiaoDienChung.them(dau,thongTin);
        GiaoDienChung.them(dau,taiChinh);
        add(dau,BorderLayout.NORTH);
        bang.setRowHeight(32);
        JPanel trai=new JPanel(new BorderLayout(4,4));
        trai.add(new JScrollPane(bang),BorderLayout.CENTER);
        trai.add(new JLabel("Mỗi đợt tối đa 1 phiếu thực tế. Vị trí răng dự kiến nhập mô tả, chưa truy vấn theo răng."),BorderLayout.SOUTH);
        JPanel form=GiaoDienChung.doc();
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Tên kế hoạch *",ten));
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Mục tiêu / chẩn đoán liên quan",mucTieu));
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("Bắt đầu",batDau),GiaoDienChung.oNhap("Kết thúc dự kiến",ketThuc)));
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("Chi phí dự kiến (tùy chọn)",phi),GiaoDienChung.oNhap("Ghi chú kế hoạch",ghiChu)));
        JButton nhap=GiaoDienChung.nut("Lưu nháp",true),bd=GiaoDienChung.nut("Bắt đầu kế hoạch",true),td=GiaoDienChung.nut("Tạm dừng",false),ht=GiaoDienChung.nut("Hoàn tất kế hoạch",false);
        GiaoDienChung.them(form,GiaoDienChung.hang(nhap,bd));
        GiaoDienChung.them(form,GiaoDienChung.hang(td,ht));
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Tên đợt *",tenDot));
        GiaoDienChung.them(form,GiaoDienChung.oNhap("Nội dung / vị trí răng dự kiến",noiDung));
        dichVu.addItem(null);
        ds.forEach(dichVu::addItem);
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("Dịch vụ dự kiến",dichVu),GiaoDienChung.oNhap("Thời lượng phút",phut)));
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("Từ ngày",tuNgay),GiaoDienChung.oNhap("Đến ngày",denNgay)));
        GiaoDienChung.them(form,GiaoDienChung.hang(GiaoDienChung.oNhap("Chi phí đợt dự kiến",phiDot),GiaoDienChung.oNhap("Ghi chú đợt",ghiChuDot)));
        JButton them=GiaoDienChung.nut("Thêm đợt",false),capNhat=GiaoDienChung.nut("Sửa đợt",false),bo=GiaoDienChung.nut("Bỏ qua đợt",false),luu=GiaoDienChung.nut("Lưu kế hoạch",true);
        GiaoDienChung.them(form,GiaoDienChung.hang(them,capNhat,bo));
        GiaoDienChung.them(form,luu);
        JSplitPane chia=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,trai,new JScrollPane(form));
        chia.setResizeWeight(.55);
        add(chia,BorderLayout.CENTER);
        add(bao,BorderLayout.SOUTH);
        danhSach.addActionListener(e->{
            if(dangDien)return;
            if(dirty&&JOptionPane.showConfirmDialog(this,"Bỏ nội dung kế hoạch chưa lưu?","Xác nhận",JOptionPane.YES_NO_OPTION)!=0){
                dangDien=true;
                danhSach.setSelectedItem(chon);
                dangDien=false;
                return;
            }
            chon=(KeHoachDieuTri)danhSach.getSelectedItem();
            dien();
        }
        );
        moi.addActionListener(e->{
            if(dirty&&JOptionPane.showConfirmDialog(this,"Bỏ nội dung chưa lưu?","Xác nhận",JOptionPane.YES_NO_OPTION)!=0)return;
            chon=null;
            dien();
        }
        );
        tai.addActionListener(e->{
            if(!dirty||JOptionPane.showConfirmDialog(this,"Bỏ nội dung chưa lưu và tải lại?","Xác nhận",JOptionPane.YES_NO_OPTION)==0)tai();
        }
        );
        them.addActionListener(e->dot(true,false));
        capNhat.addActionListener(e->dot(false,false));
        bo.addActionListener(e->dot(false,true));
        nhap.addActionListener(e->luu(TrangThaiKeHoach.NHAP));
        bd.addActionListener(e->luu(TrangThaiKeHoach.DANG_THUC_HIEN));
        td.addActionListener(e->luu(TrangThaiKeHoach.TAM_DUNG));
        ht.addActionListener(e->luu(TrangThaiKeHoach.HOAN_THANH));
        luu.addActionListener(e->luu(chon==null?TrangThaiKeHoach.NHAP:chon.getTrangThai()));
        bang.getSelectionModel().addListSelectionListener(e->{
            int i=bang.getSelectedRow();
            if(e.getValueIsAdjusting()||i<0||i>=cacDot.size())return;
            var d=cacDot.get(i);
            dangDien=true;
            tenDot.setText(d.getTen());
            noiDung.setText(d.getNoiDung());
            phut.setText(""+d.getThoiLuong());
            tuNgay.setNgay(d.getTuNgay());
            denNgay.setNgay(d.getDenNgay());
            phiDot.setText(d.getChiPhiDuKien()==null?"":d.getChiPhiDuKien().toPlainString());
            ghiChuDot.setText(d.getGhiChu());
            dichVu.setSelectedItem(null);
            for(int j=1;
            j<dichVu.getItemCount();
            j++)if(dichVu.getItemAt(j).getMaDV().equals(d.getMaDV()))dichVu.setSelectedIndex(j);
            dangDien=false;
        }
        );
        javax.swing.event.DocumentListener listener=new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){
                thay();
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e){
                thay();
            }
            public void changedUpdate(javax.swing.event.DocumentEvent e){
                thay();
            }
        }
        ;
        for(var o:List.of(ten,mucTieu,phi,ghiChu,batDau,ketThuc,tenDot,noiDung,phut,tuNgay,denNgay,phiDot,ghiChuDot))o.getDocument().addDocumentListener(listener);
        dichVu.addActionListener(e->thay());
        for(var b:List.of(moi,nhap,bd,td,ht,them,capNhat,bo,luu))b.setEnabled(sua);
        chinhSua.addAll(List.of(ten,mucTieu,phi,ghiChu,batDau,ketThuc,tenDot,noiDung,phut,tuNgay,denNgay,phiDot,ghiChuDot,dichVu,nhap,bd,td,ht,them,capNhat,bo,luu));
        JButton len=GiaoDienChung.nut("Đợt lên",false),xuong=GiaoDienChung.nut("Đợt xuống",false);
        GiaoDienChung.them(form,GiaoDienChung.hang(len,xuong));
        chinhSua.add(len);
        chinhSua.add(xuong);
        len.addActionListener(e->doiThuTu(-1));
        xuong.addActionListener(e->doiThuTu(1));
        capNhatQuyen();
        SwingUtilities.invokeLater(this::tai);
    }
    private void capNhatQuyen(){
        boolean cho=duocSua&&(chon==null||maNhaSi.equals(chon.getMaNhaSiLap())&&chon.getTrangThai()!=TrangThaiKeHoach.HOAN_THANH&&chon.getTrangThai()!=TrangThaiKeHoach.DA_HUY);
        for(var o:chinhSua){
            if(o instanceof JTextField t)t.setEditable(cho);
            else o.setEnabled(cho);
        }
    }
    private void doiThuTu(int delta){
        int a=bang.getSelectedRow(),b=a+delta;
        if(a<0||b<0||b>=cacDot.size())return;
        if(cacDot.get(a).getMaDot()!=null||cacDot.get(b).getMaDot()!=null){
            bao.setText("Chỉ sắp xếp các đợt mới chưa lưu; thứ tự đợt đã lưu được giữ để bảo toàn lịch sử.");
            return;
        }
        int tt=cacDot.get(a).getThuTu();
        cacDot.get(a).setThuTu(cacDot.get(b).getThuTu());
        cacDot.get(b).setThuTu(tt);
        Collections.swap(cacDot,a,b);
        dirty=true;
        bang();
        bang.setRowSelectionInterval(b,b);
    }
    private void thay(){
        if(!dangDien)dirty=true;
    }
    private void tai(){
        TacVuGUI.chay(this,bao,()->bus.lay(maPhieu),ds->{
            dangDien=true;
            danhSach.removeAllItems();
            danhSach.addItem(null);
            ds.forEach(danhSach::addItem);
            chon=null;
            dangDien=false;
            dien();
            bao.setText(ds.isEmpty()?"Chưa có kế hoạch điều trị.":"Đã tải kế hoạch.");
        }
        );
    }
    private void dien(){
        dangDien=true;
        ten.setText(chon==null?"":chon.getTen());
        mucTieu.setText(chon==null?"":chon.getMucTieu());
        batDau.setNgay(chon==null?ThoiGian.homNay():chon.getBatDau());
        ketThuc.setNgay(chon==null?null:chon.getKetThuc());
        phi.setText(chon==null||chon.getChiPhiDuKien()==null?"":chon.getChiPhiDuKien().toPlainString());
        ghiChu.setText(chon==null?"":chon.getGhiChu());
        cacDot=chon==null?new ArrayList<>():chon.getCacDot().stream().map(DotDieuTri::new).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        bang();
        thongTin.setText(chon==null?"Kế hoạch mới · Chưa có lịch/phiếu/hóa đơn":"Nha sĩ: "+chon.getMaNhaSiLap()+" · "+chon.getTrangThai()+" · Hoàn thành "+cacDot.stream().filter(d->d.getTrangThai()==TrangThaiDot.HOAN_THANH).count()+"/"+cacDot.size()+" đợt (không phải tỷ lệ hồi phục)");
        tenDot.setText("");
        noiDung.setText("");
        ghiChuDot.setText("");
        phiDot.setText("");
        phut.setText("30");
        tuNgay.setNgay(null);
        denNgay.setNgay(null);
        dangDien=false;
        dirty=false;
        capNhatQuyen();
    }
    private void bang(){
        model.setRowCount(0);
        for(var d:cacDot)model.addRow(new Object[]{
            d.getThuTu(),d.getTen(),d.getMaDV(),d.getThoiLuong(),d.getTrangThai(),d.getMaPhieuKhamThucHien(),d.getLichHenHienThi()
        }
        );
    }
    private BigDecimal tien(JTextField o){
        return o.getText().isBlank()?null:new BigDecimal(o.getText().trim());
    }
    private void dot(boolean them,boolean bo){
        if(!duocSua)return;
        try{
            int i=bang.getSelectedRow();
            if(!them&&(i<0||i>=cacDot.size()))return;
            DotDieuTri d=them?new DotDieuTri():cacDot.get(i);
            if(d.getTrangThai()!=TrangThaiDot.CHUA_LEN_LICH)throw new IllegalArgumentException("Đợt đã lên lịch/thực hiện chỉ được xem.");
            if(bo){
                if(ghiChuDot.getText().isBlank())throw new IllegalArgumentException("Nhập lý do bỏ qua trong ghi chú đợt.");
                d.setTrangThai(TrangThaiDot.BO_QUA);
                d.setGhiChu("Bỏ qua: "+ghiChuDot.getText());
            }
            else{
                d.setTen(tenDot.getText().trim());
                d.setNoiDung(noiDung.getText());
                d.setThoiLuong(Integer.parseInt(phut.getText()));
                d.setTuNgay(tuNgay.getNgay());
                d.setDenNgay(denNgay.getNgay());
                d.setChiPhiDuKien(tien(phiDot));
                d.setGhiChu(ghiChuDot.getText());
                var dv=(DichVu)dichVu.getSelectedItem();
                d.setMaDV(dv==null?null:dv.getMaDV());
                if(them){
                    d.setThuTu(cacDot.stream().mapToInt(DotDieuTri::getThuTu).max().orElse(0)+1);
                    cacDot.add(d);
                }
            }
            dirty=true;
            bang();
            bao.setText("Đợt đã cập nhật trên form; bấm Lưu kế hoạch.");
        }
        catch(Exception e){
            bao.setText(e.getMessage());
        }
    }
    private void luu(TrangThaiKeHoach tt){
        if(!duocSua)return;
        try{
            var k=new KeHoachDieuTri();
            if(chon!=null){
                k.setMaKHDT(chon.getMaKHDT());
                k.setCapNhat(chon.getCapNhat());
            }
            k.setTen(ten.getText().trim());
            k.setMucTieu(mucTieu.getText());
            k.setBatDau(batDau.getNgay());
            k.setKetThuc(ketThuc.getNgay());
            k.setChiPhiDuKien(tien(phi));
            k.setGhiChu(ghiChu.getText());
            k.setTrangThai(tt);
            k.setCacDot(new ArrayList<>(cacDot));
            TacVuGUI.chay(this,bao,()->bus.luu(maPhieu,k),out->{
                chon=out;
                dangDien=true;
                for(int i=danhSach.getItemCount()-1;
                i>=0;
                i--){
                    var cu=danhSach.getItemAt(i);
                    if(cu!=null&&cu.getMaKHDT().equals(out.getMaKHDT()))danhSach.removeItemAt(i);
                }
                danhSach.addItem(out);
                danhSach.setSelectedItem(out);
                dangDien=false;
                dien();
                bao.setText("Đã lưu kế hoạch.");
            }
            );
        }
        catch(Exception e){
            bao.setText(e.getMessage());
        }
    }
    public boolean coThayDoi(){
        return dirty||Boolean.TRUE.equals(getClientProperty("dangGhi"));
    }
    public DotDieuTri dotDangChon(){
        int i=bang.getSelectedRow();
        return i<0?null:cacDot.get(i);
    }
    public String keHoachDangChon(){
        return chon==null?null:chon.getMaKHDT();
    }
}
