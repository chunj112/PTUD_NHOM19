package iuh.se.nhom19.gui;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import iuh.se.nhom19.bus.KeHoachDieuTriBUS;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.entity.record.BuoiDieuTri;
import iuh.se.nhom19.entity.record.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.record.TinhTrangRang;
import iuh.se.nhom19.utils.*;

final class BaoGiaPhacDoPanel extends JPanel {
    private static final String[] BUOC={"Thông tin chung","Đợt & buổi điều trị","Kiểm tra và gửi xác nhận chi phí"};
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final KeHoachDieuTri cu;
    private final List<DichVu> danhMuc;
    private final List<TinhTrangRang> ghiNhan;
    private final boolean phatSinh;
    private final String benhNhan,maPhieu,nhaSi;
    private final LocalDate ngayKham;
    private final List<DotEditor> cacDot=new ArrayList<>();
    private final JTextField ten=new JTextField();
    private final JTextArea chanDoan=new JTextArea(3,30),mucTieu=new JTextArea(3,30);
    private final BoChonNgay batDau=new BoChonNgay(),ketThuc=new BoChonNgay(null);
    private final JRadioButton hienTai=new JRadioButton("Bắt đầu trong lần khám hiện tại"),
            lanSau=new JRadioButton("Bắt đầu vào lần khám tiếp theo");
    private final JPanel cards=new JPanel(new CardLayout()), vungDot=GiaoDienChung.doc(), tongHop=GiaoDienChung.doc();
    private final JLabel[] tienTrinh=new JLabel[3];
    private final JLabel bao=GiaoDienChung.chu(" ",13,false), thongKe=GiaoDienChung.chu(" ",13,false),
            baoGia=GiaoDienChung.chu(" ",17,true),loiThongTin=GiaoDienChung.chu(" ",13,false);
    private final JButton huy=PhongCachLichHen.nut("Hủy",false), quayLai=PhongCachLichHen.nut("Quay lại",false),
            nhap=PhongCachLichHen.nut("Lưu nháp",false), tiep=PhongCachLichHen.nut("Tiếp theo",true),
            gui=PhongCachLichHen.nut("Gửi xác nhận chi phí",true);
    private DotEditor dotDangMo;
    private int buoc;
    private boolean dangKhoiTao=true,dangDatTen,tenThuCong,daSua;
    private Consumer<Boolean> khiLuu;
    private Runnable khiDong;

    BaoGiaPhacDoPanel(KeHoachDieuTri cu,List<DichVu> danhMuc,List<TinhTrangRang> ghiNhan,
                      String nhaSi,boolean phatSinh,String benhNhan,String maPhieu,LocalDate ngayKham,String chanDoanHienTai){
        this(cu,danhMuc,ghiNhan,nhaSi,phatSinh,benhNhan,maPhieu,ngayKham,chanDoanHienTai,null);
    }

    BaoGiaPhacDoPanel(KeHoachDieuTri cu,List<DichVu> danhMuc,List<TinhTrangRang> ghiNhan,
                      String nhaSi,boolean phatSinh,String benhNhan,String maPhieu,LocalDate ngayKham,String chanDoanHienTai,
                      KeHoachDieuTriBUS.NguonDichVu nguon){
        this.cu=cu;this.danhMuc=danhMuc;this.ghiNhan=ghiNhan;this.nhaSi=nhaSi;this.phatSinh=phatSinh;
        this.benhNhan=benhNhan;this.maPhieu=maPhieu;this.ngayKham=ngayKham;
        setLayout(new BorderLayout(0,12));setBackground(GiaoDienChung.NEN);
        setBorder(BorderFactory.createEmptyBorder(16,20,14,20));
        bao.setForeground(GiaoDienChung.DO);
        loiThongTin.setForeground(GiaoDienChung.DO);loiThongTin.setVisible(false);
        var bat=new ButtonGroup();bat.add(hienTai);bat.add(lanSau);lanSau.setSelected(true);
        for(var o:List.of(mucTieu,chanDoan)){o.setLineWrap(true);o.setWrapStyleWord(true);}
        if(cu!=null&&!phatSinh){
            ten.setText(cu.getTen());tenThuCong=true;
            batDau.setNgay(cu.getBatDau());ketThuc.setNgay(cu.getKetThuc());mucTieu.setText(cu.getMucTieu());
            hienTai.setSelected(cu.getCacDot().stream().flatMap(d->d.getCacBuoi().stream()).anyMatch(BuoiDieuTri::ganPhieuKhoiTao));
            if(!hienTai.isSelected())lanSau.setSelected(true);
            for(var d:cu.getCacDot())cacDot.add(new DotEditor(d));
        }
        chanDoan.setText(cu!=null&&!phatSinh&&!Objects.toString(cu.getChanDoanLienQuan(),"").isBlank()
                ?cu.getChanDoanLienQuan():chanDoanHienTai);
        batDau.setChanNgayQuaKhu(cu==null);ketThuc.setChanNgayQuaKhu(cu==null);
        if(cacDot.isEmpty())cacDot.add(new DotEditor(null));
        dotDangMo=cacDot.getFirst();
        if(nguon!=null){
            var row=nguon.baoGia();
            dotDangMo.dong.add(row);
            dotDangMo.tenDot.setText(row.ten());
            dotDangMo.dienDong();
            mucTieu.setText(nguon.ghiChu());
        }

        var dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,GiaoDienChung.chu(phatSinh?"Bổ sung phạm vi điều trị":
                cu==null?"Tạo phác đồ điều trị":"Chỉnh sửa bản nháp phác đồ",24,true));
        GiaoDienChung.them(dau,GiaoDienChung.chu(benhNhan+" · Phiếu "+maPhieu,14,false));
        if(nguon!=null&&!nguon.dongCu().isEmpty())
            GiaoDienChung.them(dau,GiaoDienChung.chu("Khi lưu phác đồ, dịch vụ sẽ được chuyển khỏi tạm tính khám lẻ.",13,false));
        var cacBuoc=new JPanel(new GridLayout(1,3,8,0));cacBuoc.setOpaque(false);
        for(int i=0;i<tienTrinh.length;i++){
            var b=GiaoDienChung.chu(" ",13,true);
            b.setOpaque(true);b.setHorizontalAlignment(SwingConstants.CENTER);
            b.setBorder(BorderFactory.createEmptyBorder(9,4,9,4));
            tienTrinh[i]=b;cacBuoc.add(b);
        }
        GiaoDienChung.them(dau,cacBuoc);
        add(dau,BorderLayout.NORTH);

        cards.setOpaque(false);
        cards.add(cuon(thongTin()),"0");
        var dot=GiaoDienChung.doc();
        var them=PhongCachLichHen.nut("+ Thêm đợt điều trị",false);
        them.addActionListener(e->{dotDangMo=new DotEditor(null);cacDot.add(dotDangMo);dienDot();daDoi();});
        if(!phatSinh)GiaoDienChung.them(dot,canh(GiaoDienChung.chu("Đợt điều trị",18,true),them));
        GiaoDienChung.them(dot,vungDot);
        cards.add(cuon(dot),"1");cards.add(cuon(tongHop),"2");
        add(cards,BorderLayout.CENTER);

        var footer=new JPanel(new BorderLayout(12,0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,GiaoDienChung.VIEN),
                BorderFactory.createEmptyBorder(10,0,0,0)));
        footer.add(bao,BorderLayout.NORTH);
        baoGia.setBorder(BorderFactory.createEmptyBorder(0,0,0,6));
        var so=GiaoDienChung.doc();so.add(thongKe);so.add(baoGia);footer.add(so,BorderLayout.CENTER);
        var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));nut.setOpaque(false);
        for(var b:List.of(huy,quayLai,nhap,tiep,gui))nut.add(b);
        footer.add(nut,BorderLayout.EAST);add(footer,BorderLayout.SOUTH);

        quayLai.addActionListener(e->hienBuoc(buoc-1));
        tiep.addActionListener(e->{
            try{
                kiemTraThongTin();
                if(buoc==1)dienTongHop(docForm());
                hienBuoc(buoc+1);
            } catch(IllegalArgumentException loi){bao.setText(loi.getMessage());}
        });
        nhap.addActionListener(e->khiLuu.accept(false));
        gui.addActionListener(e->khiLuu.accept(true));
        huy.addActionListener(e->khiDong.run());
        TimSDTGUI.khiNhap(ten,()->{if(!dangDatTen){tenThuCong=true;daDoi();}});
        for(var x:List.of(chanDoan,batDau,ketThuc))TimSDTGUI.khiNhap(x,this::daDoi);
        TimSDTGUI.khiNhap(mucTieu,this::daDoi);
        dienDot();
        dangKhoiTao=false;
        hienBuoc(0);
    }

    private JPanel thongTin(){
        var p=GiaoDienChung.doc();
        GiaoDienChung.them(p,GiaoDienChung.chu("Nha sĩ phụ trách · "+nhaSi,15,true));
        if(!phatSinh){
            GiaoDienChung.them(p,PhongCachLichHen.oNhap("Tên phác đồ",ten));
            ten.putClientProperty("JTextField.placeholderText","Tự gợi ý khi thêm dịch vụ");
            themVanBan(p,"Chẩn đoán liên quan",chanDoan);
            var boNgay=PhongCachLichHen.hang(PhongCachLichHen.oNhap("Dự kiến bắt đầu",batDau),
                    PhongCachLichHen.oNhap("Dự kiến kết thúc (tùy chọn)",ketThuc));
            var xoa=PhongCachLichHen.nut("Xóa ngày kết thúc",false);
            xoa.addActionListener(e->ketThuc.setNgay(null));
            var canhNgay=new JPanel(new BorderLayout());canhNgay.setOpaque(false);
            canhNgay.add(xoa,BorderLayout.SOUTH);
            GiaoDienChung.them(p,canh(boNgay,canhNgay));
            p.add(loiThongTin);
        }
        themVanBan(p,"Mục tiêu điều trị hoặc ghi chú",mucTieu);
        if(!phatSinh){
            GiaoDienChung.them(p,GiaoDienChung.chu("Thời điểm bắt đầu điều trị",15,true));
            hienTai.addActionListener(e->{batDau.setNgay(ThoiGian.homNay());capNhatPhieuHienTai();daDoi();});
            lanSau.addActionListener(e->{capNhatPhieuHienTai();daDoi();});
            GiaoDienChung.them(p,hienTai);GiaoDienChung.them(p,lanSau);
        }
        return the("Thông tin chung",p);
    }

    private static void themVanBan(JPanel p,String ten,JTextArea o){
        var nhan=GiaoDienChung.chu(ten,13,false);
        nhan.setLabelFor(o);p.add(nhan);
        var cuon=new JScrollPane(o);cuon.setMaximumSize(new Dimension(Integer.MAX_VALUE,86));
        GiaoDienChung.them(p,cuon);
    }

    JDialog hopThoai(Window chu,String tieuDe){
        var d=new JDialog(chu,tieuDe,Dialog.ModalityType.DOCUMENT_MODAL);
        d.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        d.addWindowListener(new java.awt.event.WindowAdapter(){
            @Override public void windowClosing(java.awt.event.WindowEvent e){
                if(coTheDong())d.dispose();
            }
        });
        d.add(this);
        Rectangle vung=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        d.setSize(Math.min(1120,vung.width-40),Math.min(710,vung.height-40));
        d.setLocationRelativeTo(chu);
        return d;
    }

    void khiLuu(Consumer<Boolean> ghi,Runnable dong){khiLuu=ghi;khiDong=dong;}
    JLabel thongBao(){return bao;}
    boolean coTheDong(){
        return !Boolean.TRUE.equals(getClientProperty("dangGhi"))&&(!daSua||JOptionPane.showConfirmDialog(this,
                "Bỏ các thay đổi chưa lưu của phác đồ?","Đóng phác đồ",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION);
    }

    private void hienBuoc(int i){
        buoc=i;bao.setText(" ");
        ((CardLayout)cards.getLayout()).show(cards,Integer.toString(i));
        for(int k=0;k<tienTrinh.length;k++){
            var b=tienTrinh[k];b.setText((k+1)+". "+BUOC[k]+(k<i?" · Đã xong":""));
            b.setForeground(k==i?Color.WHITE:k<i?GiaoDienChung.CHU_DAO:GiaoDienChung.PHU);
            b.setBackground(k==i?GiaoDienChung.CHU_DAO:k<i?Color.decode("#E7F4F6"):Color.WHITE);
            b.getAccessibleContext().setAccessibleDescription(k==i?"Bước hiện tại":k<i?"Bước đã hoàn thành":"Bước tiếp theo");
        }
        huy.setVisible(i==0);quayLai.setVisible(i>0);tiep.setVisible(i<2);gui.setVisible(i==2);nhap.setVisible(!phatSinh);
        capNhatFooter();
    }

    private void kiemTraThongTin(){
        if(phatSinh)return;
        if(ten.getText().strip().length()>200)throw loiChung(ten,"Tên phác đồ tối đa 200 ký tự.");
        if(chanDoan.getText().length()>2000||mucTieu.getText().length()>2000)
            throw loiChung(chanDoan.getText().length()>2000?chanDoan:mucTieu,"Chẩn đoán và mục tiêu tối đa 2.000 ký tự mỗi mục.");
        var tu=batDau.getNgay();
        if(tu==null||cu==null&&tu.isBefore(ThoiGian.homNay()))
            throw loiChung(batDau,"Chọn ngày bắt đầu dự kiến từ hôm nay trở đi.");
        if(ketThuc.getNgay()!=null&&ketThuc.getNgay().isBefore(tu))
            throw loiChung(ketThuc,"Ngày kết thúc dự kiến phải từ ngày bắt đầu trở đi.");
        if(hienTai.isSelected()&&tu.isAfter(ThoiGian.homNay()))
            throw loiChung(batDau,"Chọn ngày bắt đầu hôm nay để dùng phiếu hiện tại.");
    }

    private IllegalArgumentException loiChung(JComponent o,String loi){
        loiThongTin.setText(loi);loiThongTin.setVisible(true);
        o.putClientProperty("JComponent.outline","error");o.requestFocusInWindow();
        return new IllegalArgumentException(loi);
    }

    KeHoachDieuTri docForm(){
        kiemTraThongTin();
        var k=cu==null?new KeHoachDieuTri():new KeHoachDieuTri(cu);
        if(!phatSinh){
            k.setTen(ten.getText().strip());k.setChanDoanLienQuan(chanDoan.getText().strip());
            k.setBatDau(batDau.getNgay());k.setKetThuc(ketThuc.getNgay());
        }
        k.setMucTieu(mucTieu.getText().strip());
        var ds=new ArrayList<DotDieuTri>();
        for(var ph:cacDot){
            int stt=ds.size()+1;
            if(ph.dichVu.getSelectedItem()!=null)
                throw new IllegalArgumentException("Đợt "+stt+": thêm hoặc bỏ lựa chọn dịch vụ đang nhập.");
            if(ph.dong.isEmpty())throw new IllegalArgumentException("Đợt "+stt+" cần ít nhất một dịch vụ.");
            var d=new DotDieuTri();
            d.setTen(ph.tenDot.getText().strip());d.setNoiDung(ph.noiDung.getText().strip());
            d.setBaoGia(ph.dong);d.setCacBuoi(ph.buoi.doc());d.setSoBuoiDuKien(d.getCacBuoi().size());
            ds.add(d);
        }
        k.setCacDot(ds);return k;
    }

    private void dienTongHop(KeHoachDieuTri k){
        tongHop.removeAll();
        var tt=GiaoDienChung.doc();
        String ten=Objects.toString(k.getTen(),"");
        GiaoDienChung.them(tt,GiaoDienChung.chu(ten.isBlank()?"Phác đồ điều trị":ten,19,true));
        GiaoDienChung.them(tt,nhanDai(benhNhan+" · Nha sĩ "+nhaSi));
        if(!phatSinh){
            GiaoDienChung.them(tt,nhanDai("Chẩn đoán · "+noiDung(k.getChanDoanLienQuan())
                    +"\nMục tiêu · "+noiDung(k.getMucTieu())+"\nDự kiến · "+ngay(k.getBatDau())+" → "+ngay(k.getKetThuc())
                    +"\n"+(hienTai.isSelected()?"Bắt đầu trong lần khám hiện tại":"Bắt đầu vào lần khám tiếp theo")));
        }
        GiaoDienChung.them(tongHop,the("Thông tin phác đồ",tt));
        String gia=coThieuGia()?"Chưa xác định đủ giá. Có thể lưu nháp."
                :coNgoaiLe()?"Giá đề xuất sẽ chuyển Quản lý duyệt trước khi Lễ tân xác nhận."
                :"Giá dự kiến theo danh mục.";
        GiaoDienChung.them(tongHop,nhanDai(gia));
        int i=0;
        for(var d:k.getCacDot()){
            var p=GiaoDienChung.doc();
            for(var dv:d.getBaoGia())GiaoDienChung.them(p,nhanDai(dongDichVu(dv)));
            for(var b:d.getCacBuoi())GiaoDienChung.them(p,nhanDai(b.ten()+" · "+b.thoiLuong()+" phút · "
                    +(b.ganPhieuKhoiTao()?"Phiếu hiện tại "+maPhieu:ngay(b.tuNgay())+(b.denNgay()==null?"":" → "+ngay(b.denNgay())))));
            var tien=tongTien(d.getBaoGia());
            GiaoDienChung.them(p,GiaoDienChung.chu("Dự toán đợt · "+hienTien(tien),14,true));
            GiaoDienChung.them(tongHop,the("Đợt "+(++i)+" — "+noiDung(d.getTen()),p));
        }
    }

    private void dienDot(){
        vungDot.removeAll();
        for(int i=0;i<cacDot.size();i++){
            var ph=cacDot.get(i);
            int viTri=i;
            if(ph.tieuDe.getActionListeners().length>0)ph.tieuDe.removeActionListener(ph.tieuDe.getActionListeners()[0]);
            ph.tieuDe.addActionListener(e->{dotDangMo=dotDangMo==ph?null:ph;dienDot();});
            ph.tieuDe.setIcon(chevron(ph==dotDangMo));
            ph.tieuDe.getAccessibleContext().setAccessibleDescription(ph==dotDangMo?"Đang mở":"Đang thu gọn");
            var menu=new JPopupMenu();
            muc(menu,"Đưa đợt lên",i>0&&!ph.khoa&&!cacDot.get(i-1).khoa,()->doiDot(viTri,-1));
            muc(menu,"Đưa đợt xuống",i+1<cacDot.size()&&!ph.khoa&&!cacDot.get(i+1).khoa,()->doiDot(viTri,1));
            muc(menu,"Bỏ đợt",cacDot.size()>1&&!ph.khoa,()->{
                cacDot.remove(ph);dotDangMo=cacDot.get(Math.min(viTri,cacDot.size()-1));dienDot();daDoi();
            });
            var thaoTac=PhongCachLichHen.nut("⋯",false);
            thaoTac.setToolTipText("Thao tác đợt "+(i+1));
            thaoTac.getAccessibleContext().setAccessibleName("Thao tác đợt "+(i+1));
            thaoTac.addActionListener(e->menu.show(thaoTac,0,thaoTac.getHeight()));
            var card=PhongCachLichHen.card();
            card.add(cacDot.size()>1?canh(ph.tieuDe,thaoTac):ph.tieuDe,BorderLayout.NORTH);
            if(ph==dotDangMo)card.add(ph.noi,BorderLayout.CENTER);
            GiaoDienChung.them(vungDot,card);
        }
        capNhatPhieuHienTai();
        vungDot.revalidate();vungDot.repaint();capNhatFooter();
    }

    private void doiDot(int viTri,int buoc){
        Collections.swap(cacDot,viTri,viTri+buoc);dienDot();daDoi();
    }

    private void capNhatPhieuHienTai(){
        for(var ph:cacDot){
            boolean gan=hienTai.isSelected()&&!phatSinh&&ph==cacDot.getFirst();
            ph.buoi.phieuHienTai(gan?maPhieu:null,gan?ngayKham:null);
        }
    }

    private void daDoi(){
        if(dangKhoiTao)return;
        daSua=true;bao.setText(" ");loiThongTin.setVisible(false);
        for(var o:List.of(ten,chanDoan,mucTieu,batDau,ketThuc))o.putClientProperty("JComponent.outline",null);
        capNhatFooter();
    }

    private void capNhatFooter(){
        if(cacDot.isEmpty())return;
        thongKe.setText(cacDot.size()+" đợt · "+cacDot.stream().mapToInt(d->d.buoi.soBuoi()).sum()+" buổi · "
                +cacDot.stream().mapToInt(d->d.buoi.tongPhut()).sum()+" phút");
        var dong=cacDot.stream().flatMap(d->d.dongDuKien().stream()).toList();
        boolean dangNhap=cacDot.stream().anyMatch(d->d.dichVu.getSelectedItem()!=null);
        baoGia.setText(dong.isEmpty()?"Chưa có dịch vụ":(dangNhap?"Tạm tính · ":"Dự toán · ")+hienTien(tongTien(dong)));
        for(int i=0;i<cacDot.size();i++){
            var d=cacDot.get(i);
            String ten=d.tenDot.getText().strip();
            String tomTat=d.dong.isEmpty()?"Chưa có dịch vụ":d.dong.getFirst().ten()+" · "
                    +Objects.toString(d.dong.getFirst().hienThiPhamVi(),d.dong.getFirst().donVi());
            if(d.dong.size()>1)tomTat+=" +"+(d.dong.size()-1)+" dịch vụ";
            d.tieuDe.setText("Đợt "+(i+1)+(ten.isBlank()||ten.equals("Đợt "+(i+1))?"":" — "+ten)
                    +"   ·   "+tomTat+" · "+d.buoi.soBuoi()+" buổi"
                    +(d.dong.isEmpty()?"":" · "+hienTien(tongTien(d.dong))));
        }
        var dau=cacDot.getFirst().dong;
        if(!phatSinh&&!tenThuCong){
            String goiY=dau.isEmpty()?"":dau.getFirst().ten()+" "+Objects.toString(dau.getFirst().hienThiPhamVi(),"");
            if(!ten.getText().equals(goiY.strip())){
                dangDatTen=true;ten.setText(goiY.strip());dangDatTen=false;
            }
        }
        nhap.setEnabled(cacDot.stream().noneMatch(d->d.dong.isEmpty()||d.dichVu.getSelectedItem()!=null));
        gui.setEnabled(nhap.isEnabled()&&!coThieuGia());
        gui.setText(coNgoaiLe()?"Gửi duyệt giá ngoại lệ":phatSinh?"Gửi xác nhận phát sinh":"Gửi xác nhận chi phí");
    }

    private boolean coThieuGia(){
        return cacDot.stream().flatMap(d->d.dong.stream()).anyMatch(r->r.thanhTien()==null);
    }
    private boolean coNgoaiLe(){
        return cacDot.stream().flatMap(d->d.dong.stream()).anyMatch(r->r.giaNgoaiLe()!=null);
    }

    private final class DotEditor {
        final JTextField tenDot=new JTextField(),noiDung=new JTextField(),giaNgoaiLe=new JTextField(),lyDo=new JTextField();
        final JComboBox<DichVu> dichVu=new JComboBox<>();
        final JComboBox<String> ham=new JComboBox<>(new String[]{"Không chỉ định","Hàm trên","Hàm dưới","Hai hàm"});
        final JSpinner soLuong=new JSpinner(new SpinnerNumberModel(1,1,32,1));
        final JPanel noi=GiaoDienChung.doc(),bang=GiaoDienChung.doc(),nhapDichVu=GiaoDienChung.doc();
        final JButton tieuDe=PhongCachLichHen.nut(" ",false),them=PhongCachLichHen.nut("Thêm dịch vụ",true);
        final JLabel tien=GiaoDienChung.chu(" ",14,true),chiTietGia=GiaoDienChung.chu(" ",13,false),
                loi=GiaoDienChung.chu(" ",13,false);
        final BoChonPhamViRang rang;
        final JPanel oHam=PhongCachLichHen.oNhap("Phạm vi hàm",ham),oLuong=PhongCachLichHen.oNhap("Số lượng",soLuong),
                oGia=PhongCachLichHen.hang(PhongCachLichHen.oNhap("Giá ngoại lệ mỗi răng",giaNgoaiLe),
                        PhongCachLichHen.oNhap("Lý do đề xuất giá",lyDo));
        final List<DongBaoGiaDieuTri> dong=new ArrayList<>();
        final SoanBuoiDieuTriPanel buoi;
        final boolean khoa;
        boolean dangDien;
        int sua=-1;

        DotEditor(DotDieuTri cu){
            khoa=cu!=null&&cu.getCacBuoi().stream().anyMatch(b->b.maPhieuKham()!=null||b.maLH()!=null);
            rang=new BoChonPhamViRang(ghiNhan,this::capNhatGia);
            buoi=new SoanBuoiDieuTriPanel(cu==null?List.of():cu.getCacBuoi(),cu==null?1:cu.getSoBuoiDuKien(),BaoGiaPhacDoPanel.this::daDoi);
            tieuDe.setHorizontalAlignment(SwingConstants.LEFT);
            loi.setForeground(GiaoDienChung.DO);
            if(cu!=null){
                tenDot.setText(cu.getTen());noiDung.setText(cu.getNoiDung());
                for(var row:cu.getBaoGia()){
                    var dv=danhMuc.stream().filter(x->x.getMaDV().equals(row.maDV())).findFirst().orElse(null);
                    dong.add(dv==null||row.giaNgoaiLe()!=null?row:
                            dongGia(dv,row.rang(),row.ham(),row.soLuong(),null,""));
                }
                if(dong.isEmpty())for(var dv:danhMuc)if(cu.getDichVuDuKien().contains(dv.getMaDV()))
                    dong.add(dongGia(dv,Set.of(),null,1,null,""));
            }
            dichVu.addItem(null);danhMuc.forEach(dichVu::addItem);
            dichVu.setRenderer(new DefaultListCellRenderer(){
                @Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                    return super.getListCellRendererComponent(l,v==null?"Chọn dịch vụ":v,i,s,f);
                }
            });
            DinhDangTienNhap.gan(giaNgoaiLe);
            GiaoDienChung.them(noi,PhongCachLichHen.hang(PhongCachLichHen.oNhap("Tên đợt",tenDot),
                    PhongCachLichHen.oNhap("Nội dung chuyên môn",noiDung)));
            GiaoDienChung.them(noi,PhongCachLichHen.oNhap("Dịch vụ của đợt",dichVu));
            GiaoDienChung.them(nhapDichVu,oLuong);GiaoDienChung.them(nhapDichVu,oHam);
            GiaoDienChung.them(nhapDichVu,rang);GiaoDienChung.them(nhapDichVu,oGia);
            GiaoDienChung.them(nhapDichVu,chiTietGia);
            var bo=PhongCachLichHen.nut("Bỏ lựa chọn",false);
            bo.addActionListener(e->{nap(null,-1);daDoi();});
            GiaoDienChung.them(nhapDichVu,canh(tien,GiaoDienChung.hang(bo,them)));
            GiaoDienChung.them(nhapDichVu,loi);
            GiaoDienChung.them(noi,nhapDichVu);GiaoDienChung.them(noi,bang);
            GiaoDienChung.them(noi,buoi);
            dichVu.addActionListener(e->{
                if(dangDien)return;
                rang.setRang(Set.of());ham.setSelectedIndex(0);soLuong.setValue(1);
                giaNgoaiLe.setText("");lyDo.setText("");
                hienPhamVi();capNhatGia();
            });
            them.addActionListener(e->{
                try{
                    soLuong.commitEdit();
                    var row=docDong();
                    if(sua<0)dong.add(row);else dong.set(sua,row);
                    if(tenDot.getText().isBlank())tenDot.setText(row.ten());
                    nap(null,-1);dienDong();daDoi();
                }catch(java.text.ParseException x){loi.setText("Nhập số lượng hợp lệ.");}
                catch(IllegalArgumentException x){loi.setText(x.getMessage());}
            });
            TimSDTGUI.khiNhap(tenDot,BaoGiaPhacDoPanel.this::daDoi);
            TimSDTGUI.khiNhap(noiDung,BaoGiaPhacDoPanel.this::daDoi);
            TimSDTGUI.khiNhap(giaNgoaiLe,this::capNhatGia);
            TimSDTGUI.khiNhap(lyDo,this::capNhatGia);
            ham.addActionListener(e->capNhatGia());soLuong.addChangeListener(e->capNhatGia());
            for(var k:List.of(tenDot,noiDung,dichVu))k.setEnabled(!khoa);
            hienPhamVi();dienDong();
        }

        private List<DongBaoGiaDieuTri> dongDuKien(){
            if(dichVu.getSelectedItem()==null)return dong;
            var ds=new ArrayList<>(dong);
            try{
                var row=docDong();
                if(sua<0)ds.add(row);else ds.set(sua,row);
            }catch(IllegalArgumentException e){ /* Trường nhập còn thiếu được thể hiện ngay tại dòng. */ }
            return ds;
        }

        private void nap(DongBaoGiaDieuTri row,int i){
            dangDien=true;sua=i;
            try{
                dichVu.setSelectedItem(row==null?null:danhMuc.stream().filter(d->d.getMaDV().equals(row.maDV())).findFirst().orElse(null));
                rang.setRang(row==null?Set.of():row.rang());
                ham.setSelectedItem(row==null||row.ham()==null?"Không chỉ định":row.ham());
                soLuong.setValue(row==null?1:row.soLuong());
                giaNgoaiLe.setText(row==null||row.giaNgoaiLe()==null?"":row.giaNgoaiLe().stripTrailingZeros().toPlainString());
                lyDo.setText(row==null?"":row.lyDoNgoaiLe());
            }finally{dangDien=false;}
            hienPhamVi();capNhatGia();
        }

        private void hienPhamVi(){
            var d=(DichVu)dichVu.getSelectedItem();
            nhapDichVu.setVisible(d!=null);
            rang.setVisible(d!=null&&canRang(d));
            oHam.setVisible(d!=null&&(d.getPhamVi()==DichVu.PhamVi.HAM||d.getPhamVi()==DichVu.PhamVi.HAM_TUY_CHON));
            oLuong.setVisible(d!=null&&!d.tinhTheoRang());
            oGia.setVisible(d!=null&&d.isGiaTheoNhomRang());
            them.setText(sua<0?"Thêm dịch vụ":"Cập nhật dịch vụ");
        }

        private DongBaoGiaDieuTri docDong(){
            var d=(DichVu)dichVu.getSelectedItem();
            if(d==null)throw new IllegalArgumentException("Chọn dịch vụ.");
            if(canRang(d)&&rang.rang().isEmpty())throw new IllegalArgumentException("Chọn ít nhất một răng.");
            String viTri=ham.getSelectedIndex()==0?null:(String)ham.getSelectedItem();
            if(d.getPhamVi()==DichVu.PhamVi.HAM&&viTri==null)throw new IllegalArgumentException("Chọn phạm vi hàm.");
            for(int i=0;i<dong.size();i++)if(i!=sua&&d.getMaDV().equals(dong.get(i).maDV()))
                throw new IllegalArgumentException("Dịch vụ đã có trong đợt. Sửa dòng hiện tại để đổi phạm vi.");
            var dsRang=canRang(d)?rang.rang():Set.<Integer>of();
            for(var ph:cacDot)if(ph!=this&&ph.dong.stream().anyMatch(r->r.maDV().equals(d.getMaDV())
                    &&!Collections.disjoint(r.rang(),dsRang)))
                throw new IllegalArgumentException("Răng đã được báo giá cho dịch vụ này. Thêm buổi vào đợt đã có dịch vụ.");
            BigDecimal ngoaiLe=oGia.isVisible()&&!giaNgoaiLe.getText().isBlank()?DinhDangTienNhap.layTien(giaNgoaiLe.getText()):null;
            if(ngoaiLe!=null&&(ngoaiLe.signum()<=0||lyDo.getText().isBlank()))
                throw new IllegalArgumentException("Nhập giá ngoại lệ dương và lý do.");
            return dongGia(d,dsRang,viTri,(int)soLuong.getValue(),ngoaiLe,lyDo.getText());
        }

        private void capNhatGia(){
            if(dangDien)return;
            var d=(DichVu)dichVu.getSelectedItem();
            them.setEnabled(false);chiTietGia.setText(" ");loi.setText(" ");tien.setText(" ");
            if(d!=null){
                try{
                    var row=docDong();
                    if(d.isGiaTheoNhomRang()){
                        var gia=new ArrayList<String>();
                        for(int n:new TreeSet<>(row.rang()))gia.add(n+" · "+NhomRang.theoFDI(n)+" · "+hienTien(row.giaRang().get(n)));
                        chiTietGia.setText(html(String.join("\n",gia)));
                    } else chiTietGia.setText("Đơn giá · "+hienTien(row.donGia()));
                    tien.setText("Thành tiền · "+hienTien(row.thanhTien()));them.setEnabled(!khoa);
                }catch(IllegalArgumentException e){loi.setText(e.getMessage());}
            }
            daDoi();
        }

        private void dienDong(){
            bang.removeAll();
            if(dong.isEmpty())GiaoDienChung.them(bang,GiaoDienChung.chu("Chưa có dịch vụ. Chọn dịch vụ để bắt đầu.",13,false));
            for(int i=0;i<dong.size();i++){
                int viTri=i;
                var edit=PhongCachLichHen.nut("Sửa",false);
                edit.addActionListener(e->{nap(dong.get(viTri),viTri);daDoi();});
                var bo=PhongCachLichHen.nut("Bỏ dịch vụ",false);
                GiaoDienChung.nutNguyHiem(bo);
                bo.addActionListener(e->{
                    dong.remove(viTri);
                    if(sua==viTri)nap(null,-1);else if(sua>viTri)sua--;
                    dienDong();daDoi();
                });
                GiaoDienChung.them(bang,canh(nhanDai(dongDichVu(dong.get(i))),GiaoDienChung.hang(edit,bo)));
                edit.setEnabled(!khoa);bo.setEnabled(!khoa);
            }
            buoi.capNhatDichVu(dong.stream().map(r->danhMuc.stream().filter(d->d.getMaDV().equals(r.maDV())).findFirst()
                    .orElseGet(()->new DichVu(r.maDV(),r.ten(),r.donVi(),r.donGia(),30,"",false))).toList());
            bang.revalidate();bang.repaint();
        }
    }

    private static DongBaoGiaDieuTri dongGia(DichVu d,Set<Integer> rang,String ham,int sl,BigDecimal ngoaiLe,String lyDo){
        var chiTiet=d.giaRangDaCauHinh(rang);
        BigDecimal gia=d.getDonGia();
        if(ngoaiLe!=null){
            chiTiet=new TreeMap<>();
            for(int n:rang)chiTiet.put(n,ngoaiLe);
            gia=ngoaiLe;
        }else if(d.isGiaTheoNhomRang()){
            gia=chiTiet.isEmpty()||chiTiet.size()!=rang.size()?null:chiTiet.values().iterator().next();
        }else if(gia!=null&&gia.signum()==0)gia=null;
        return new DongBaoGiaDieuTri(d.getMaDV(),d.getTenDV(),d.getDonViTinh(),gia,
                d.tinhTheoRang()?rang.size():sl,d.getPhamVi(),rang,ham,chiTiet,ngoaiLe,lyDo);
    }

    private static String dongDichVu(DongBaoGiaDieuTri d){
        String phamVi=Objects.toString(d.hienThiPhamVi(),"");
        String gia=d.giaRang().isEmpty()?hienTien(d.donGia()):String.join(" · ",d.rang().stream().sorted()
                .map(n->n+" "+hienTien(d.giaRang().get(n))).toList());
        return d.ten()+(phamVi.isBlank()?"":" · "+phamVi)+" · "+d.soLuong()+" "+d.donVi()
                +"\n"+gia+" → "+hienTien(d.thanhTien());
    }

    private static BigDecimal tongTien(List<DongBaoGiaDieuTri> ds){
        if(ds.stream().anyMatch(r->r.thanhTien()==null))return null;
        return ds.stream().map(DongBaoGiaDieuTri::thanhTien).reduce(BigDecimal.ZERO,BigDecimal::add);
    }
    private static boolean canRang(DichVu d){return d.tinhTheoRang()||d.getPhamVi()==DichVu.PhamVi.RANG;}
    private static String hienTien(BigDecimal tien){return tien==null?"Chưa có giá":ThoiGian.tien(tien);}
    private static String ngay(LocalDate d){return d==null?"Chưa xác định thời gian":NGAY.format(d);}
    private static String noiDung(String s){return s==null||s.isBlank()?"—":s;}

    static JLabel nhanDai(String s){return GiaoDienChung.chu(html(s),13,false);}
    private static String html(String s){
        return "<html>"+s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\n","<br>")+"</html>";
    }

    private static JPanel the(String ten,JPanel noi){
        var p=PhongCachLichHen.card();
        p.add(GiaoDienChung.chu(ten,17,true),BorderLayout.NORTH);p.add(noi,BorderLayout.CENTER);return p;
    }
    private static JPanel canh(Component trai,Component phai){
        var p=new JPanel(new BorderLayout(10,0));p.setOpaque(false);
        p.add(trai,BorderLayout.CENTER);p.add(phai,BorderLayout.EAST);return p;
    }
    private static JScrollPane cuon(JComponent noi){
        var top=new JPanel(new BorderLayout());top.setOpaque(false);top.add(noi,BorderLayout.NORTH);
        var p=new JScrollPane(top,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        p.setBorder(null);p.setOpaque(false);p.getViewport().setOpaque(false);p.getVerticalScrollBar().setUnitIncrement(24);
        return p;
    }
    private static void muc(JPopupMenu m,String ten,boolean cho,Runnable viec){
        var i=new JMenuItem(ten);i.setEnabled(cho);i.addActionListener(e->viec.run());m.add(i);
    }
    private static Icon chevron(boolean mo){
        return new Icon(){
            public int getIconHeight(){return 14;}
            public int getIconWidth(){return 14;}
            public void paintIcon(Component c,Graphics g,int x,int y){
                var h=(Graphics2D)g.create();
                h.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                h.setColor(GiaoDienChung.PHU);h.setStroke(new BasicStroke(1.6f));
                h.drawPolyline(new int[]{x+3,x+7,x+11},mo?new int[]{y+9,y+5,y+9}:new int[]{y+5,y+9,y+5},3);
                h.dispose();
            }
        };
    }
}

