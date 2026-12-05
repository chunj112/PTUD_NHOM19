package iuh.se.nhom19.gui.quanly.dichvu;

import java.awt.BorderLayout;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.phacdo.TaiChinhKeHoachBUS;
import iuh.se.nhom19.dao.phacdo.KeHoachDieuTriDAO;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;

final class DuyetGiaDieuTriGUI extends JPanel {
    private final TaiChinhKeHoachBUS bus;
    private final JLabel bao=GiaoDienChung.chu(" ",13,false);
    private final JPanel giua=new JPanel(new BorderLayout(0,10));
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"Bệnh nhân","SĐT","Phác đồ","Nha sĩ","Dự toán"},0){
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable bang=new JTable(model);
    private final JButton mo=PhongCachLichHen.nut("Xem giá đề xuất",true);
    private List<KeHoachDieuTriDAO.HangTuVan> danhSach=List.of();

    DuyetGiaDieuTriGUI(PhienDangNhap phien){
        bus=new TaiChinhKeHoachBUS(phien);
        setLayout(new BorderLayout(0,10));setBackground(GiaoDienChung.NEN);
        setBorder(BorderFactory.createEmptyBorder(18,24,14,24));
        add(GiaoDienChung.chu("Duyệt giá ngoại lệ",23,true),BorderLayout.NORTH);
        add(giua,BorderLayout.CENTER);add(bao,BorderLayout.SOUTH);
        PhongCachLichHen.bang(bang,false);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.getSelectionModel().addListSelectionListener(e->mo.setEnabled(bang.getSelectedRow()>=0));
        mo.addActionListener(e->{
            int i=bang.getSelectedRow();
            if(i<0)return;
            var x=danhSach.get(bang.convertRowIndexToModel(i));
            TacVuGUI.chay(this,bao,()->bus.moDuyetGia(x.maKHDT()),h->dien(x,h));
        });
        tai(null);
    }

    private void tai(String thanhCong){
        TacVuGUI.chay(this,bao,bus::choDuyetGia,ds->{
            danhSach=ds;model.setRowCount(0);
            for(var x:ds)model.addRow(new Object[]{x.benhNhan(),x.soDienThoai(),x.ten(),x.nhaSi(),tien(x.gia())});
            giua.removeAll();
            giua.add(ds.isEmpty()?GiaoDienChung.chu("Chưa có báo giá cần duyệt.",15,false):PhongCachLichHen.cuonBang(bang));
            mo.setEnabled(false);
            bang.getSelectionModel().clearSelection();
            var lamMoi=PhongCachLichHen.nut("Làm mới",false);lamMoi.addActionListener(e->tai(null));
            giua.add(GiaoDienChung.hang(lamMoi,mo),BorderLayout.SOUTH);
            bao.setText(Objects.toString(thanhCong," "));
            revalidate();repaint();
        });
    }

    private void dien(KeHoachDieuTriDAO.HangTuVan x,TaiChinhKeHoachBUS.HoSoTuVan h){
        var noi=GiaoDienChung.doc();
        GiaoDienChung.them(noi,GiaoDienChung.chu(x.ten()+" · "+x.benhNhan()+" · Nha sĩ "+x.nhaSi(),16,true));
        for(var d:h.cacDotTuVan()){
            var card=PhongCachLichHen.card();var thongTin=GiaoDienChung.doc();
            card.add(GiaoDienChung.chu(d.getTen(),15,true),BorderLayout.NORTH);card.add(thongTin);
            for(var r:d.getBaoGia()){
                GiaoDienChung.them(thongTin,GiaoDienChung.chu(r.ten()+" · "+Objects.toString(r.hienThiPhamVi(),r.donVi()),14,true));
                for(var g:r.giaRang().entrySet().stream().sorted(Map.Entry.comparingByKey()).toList())
                    GiaoDienChung.them(thongTin,GiaoDienChung.chu("Răng "+g.getKey()+" · "+tien(g.getValue()),13,false));
                if(r.lyDoNgoaiLe()!=null)GiaoDienChung.them(thongTin,GiaoDienChung.chu("Lý do · "+r.lyDoNgoaiLe(),13,false));
                GiaoDienChung.them(thongTin,GiaoDienChung.chu("Thành tiền · "+tien(r.thanhTien()),13,true));
            }
            GiaoDienChung.them(noi,card);
        }
        giua.removeAll();giua.add(new JScrollPane(noi));
        var ve=PhongCachLichHen.nut("Quay lại",false);ve.addActionListener(e->tai(null));
        var duyet=PhongCachLichHen.nut("Duyệt giá ngoại lệ",true);
        duyet.setEnabled(h.giaApDung()!=null);
        duyet.addActionListener(e->TacVuGUI.chay(this,bao,()->{
            bus.duyetNgoaiLe(h.phacDo().getMaKHDT(),h.phacDo().getCapNhat());return true;
        },z->tai("Đã duyệt giá. Nha sĩ có thể xác nhận phác đồ.")));
        giua.add(GiaoDienChung.hang(ve,duyet),BorderLayout.SOUTH);
        revalidate();repaint();
    }

    private static String tien(java.math.BigDecimal n){return n==null?"Chưa cấu hình giá":ThoiGian.tien(n);}
}
