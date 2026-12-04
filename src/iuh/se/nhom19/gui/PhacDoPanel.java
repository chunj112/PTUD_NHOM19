package iuh.se.nhom19.gui;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import iuh.se.nhom19.bus.*;
import iuh.se.nhom19.dao.DotDieuTriDAO;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

final class PhacDoPanel extends JPanel {
    private final String maPhieu, nhaSi, tenNhaSi;
    private final PhieuKham phieu;
    private final String chanDoanHienTai;
    private static final java.time.format.DateTimeFormatter NGAY=java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final KeHoachDieuTriBUS bus;
    private final KhamBenhBUS kham;
    private final TaiChinhKeHoachBUS taiChinh;
    private final boolean suaDuoc;
    private final List<DichVu> danhMuc;
    private final List<TinhTrangRang> rang;
    private final Consumer<List<KeHoachDieuTri>> khiTai;
    private final Consumer<DotDieuTriDAO.LienKet> ganDot;
    private final Consumer<Boolean> danhDau;
    private DotDieuTriDAO.LienKet dot;
    private boolean chotDot, daThayDoi;
    boolean canNapLai(){return daThayDoi;}
    private List<KeHoachDieuTri> danhSach=List.of();
    private Map<String,SoDuKeHoach> soDu=Map.of();
    private KeHoachDieuTri dangXem;
    private String maDotDangXem;
    private final JComboBox<String> locTrangThai=new JComboBox<>(new String[]{"Tất cả trạng thái","Nháp",
            "Chờ xác nhận chi phí","Chưa bắt đầu","Đang điều trị","Tạm dừng","Hoàn thành","Đã hủy"});
    private final CardLayout dieuHuong=new CardLayout();
    private final JPanel manHinh=new JPanel(dieuHuong);
    private final JPanel danhSachCard=GiaoDienChung.doc(), trangChiTiet=new JPanel(new BorderLayout(0,8));
    private final JScrollPane cuonDanhSach=cuon(danhSachCard);
    private final JLabel bao=GiaoDienChung.chu(" ",12,false);
    private TaiChinhKeHoachBUS.ChiTietGoi chiTiet;
    private record DuLieu(List<KeHoachDieuTri> phacDo,DotDieuTriDAO.LienKet dot,List<SoDuKeHoach> soDu) {}

    PhacDoPanel(PhienDangNhap phien,PhieuKham phieu,String chanDoanHienTai,boolean suaDuoc,List<DichVu> danhMuc,
            List<TinhTrangRang> rang,DotDieuTriDAO.LienKet dot,boolean chotDot,
            Consumer<DotDieuTriDAO.LienKet> ganDot,Consumer<Boolean> danhDau,
            Consumer<List<KeHoachDieuTri>> khiTai) {
        this(phien,phieu,chanDoanHienTai,suaDuoc,danhMuc,rang,dot,chotDot,ganDot,danhDau,khiTai,
                new KeHoachDieuTriBUS(phien),new KhamBenhBUS(phien),new TaiChinhKeHoachBUS(phien));
    }

    PhacDoPanel(PhienDangNhap phien,PhieuKham phieu,String chanDoanHienTai,boolean suaDuoc,List<DichVu> danhMuc,
            List<TinhTrangRang> rang,DotDieuTriDAO.LienKet dot,boolean chotDot,
            Consumer<DotDieuTriDAO.LienKet> ganDot,Consumer<Boolean> danhDau,Consumer<List<KeHoachDieuTri>> khiTai,
            KeHoachDieuTriBUS bus,KhamBenhBUS kham,TaiChinhKeHoachBUS taiChinh) {
        this.phieu=phieu;this.chanDoanHienTai=chanDoanHienTai;
        this.maPhieu=phieu.getMaPhieuKham();this.suaDuoc=suaDuoc;this.danhMuc=danhMuc;this.dot=dot;this.chotDot=chotDot;
        this.ganDot=ganDot;this.danhDau=danhDau;
        this.rang=rang;this.khiTai=khiTai;
        nhaSi=phien.getTaiKhoan().getNhanVien().getMaNV();
        tenNhaSi=phien.getTaiKhoan().getNhanVien().getHoTen();
        this.bus=bus;this.kham=kham;this.taiChinh=taiChinh;
        setLayout(new BorderLayout(0,8));
        setBackground(GiaoDienChung.NEN);
        var trangDanhSach=new JPanel(new BorderLayout(0,8));
        trangDanhSach.setOpaque(false);trangChiTiet.setOpaque(false);
        var dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,haiDau(GiaoDienChung.chu("Phác đồ điều trị",21,true),
                suaDuoc?nut("+ Tạo phác đồ mới",true,()->taoPhacDo(null)):null));
        GiaoDienChung.them(dau,haiDau(GiaoDienChung.chu("Phác đồ của bệnh nhân",15,true),
                PhongCachLichHen.oNhap("Trạng thái",locTrangThai)));
        trangDanhSach.add(dau,BorderLayout.NORTH);
        trangDanhSach.add(cuonDanhSach);
        manHinh.setOpaque(false);
        manHinh.add(trangDanhSach,"DS");manHinh.add(trangChiTiet,"CT");
        add(manHinh);add(bao,BorderLayout.SOUTH);
        bao.setVisible(false);bao.addPropertyChangeListener("text",e->bao.setVisible(!bao.getText().isBlank()));
        locTrangThai.addActionListener(e->dienDanhSach());
        SwingUtilities.invokeLater(()->tai(null));
    }

    private void tai(String id){
        if(id!=null)daThayDoi=true;
        TacVuGUI.chay(this,bao,()->new DuLieu(bus.lay(maPhieu),kham.dotCuaLuot(maPhieu),kham.laySoDuPhacDo(maPhieu)),duLieu->{
            if(!Objects.equals(dot,duLieu.dot())){
                dot=duLieu.dot();chotDot=false;ganDot.accept(dot);
            }
            danhSach=duLieu.phacDo();
            soDu=new LinkedHashMap<>();
            duLieu.soDu().forEach(so->soDu.put(so.maKHDT(),so));
            khiTai.accept(danhSach);
            dienDanhSach();
            if(dangXem!=null&&id!=null){
                var moi=danhSach.stream().filter(k->id.equals(k.getMaKHDT())).findFirst().orElse(null);
                if(moi!=null)moChiTiet(moi);
            }
        });
    }

    private void dienDanhSach(){
        int viTri=cuonDanhSach.getVerticalScrollBar().getValue();
        danhSachCard.removeAll();
        for(var k:danhSach){
            if(!hopTrangThai(k))continue;
            var noi=GiaoDienChung.doc();
            GiaoDienChung.them(noi,haiDau(GiaoDienChung.chu(html(k.getTen()),16,true),GiaoDienChung.nhanTrangThai(trangThai(k))));
            GiaoDienChung.them(noi,thanhBuoi(cacBuoi(k)));
            GiaoDienChung.them(noi,tongTien(k,soDu.get(k.getMaKHDT()),null));
            var nut=new ArrayList<JButton>();
            boolean tacGia=suaDuoc&&nhaSi.equals(k.getMaNhaSiLap());
            var tt=k.getTrangThai();
            if(tacGia&&tt==TrangThaiKeHoach.DANG_THUC_HIEN&&cacBuoi(k).stream()
                    .noneMatch(b->Set.of("CHO_KHAM","DANG_KHAM").contains(Objects.toString(b.trangThaiKham(),""))))
                nut.add(nut("Tạm dừng",false,()->doiTrangThai(k,TrangThaiKeHoach.TAM_DUNG)));
            if(tacGia&&tt==TrangThaiKeHoach.TAM_DUNG)
                nut.add(nut("Khôi phục phác đồ",false,()->doiTrangThai(k,TrangThaiKeHoach.DANG_THUC_HIEN)));
            if(tacGia&&laBanNhap(k)){
                var huy=nut("Hủy phác đồ",false,()->doiTrangThai(k,TrangThaiKeHoach.DA_HUY));
                GiaoDienChung.nutNguyHiem(huy);nut.add(huy);
            }
            nut.add(nut("Xem chi tiết",true,()->{maDotDangXem=null;moChiTiet(k);}));
            GiaoDienChung.them(noi,haiDau(null,hangNut(nut)));
            var card=PhongCachLichHen.card();card.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));card.add(noi);
            GiaoDienChung.them(danhSachCard,card);
        }
        if(danhSachCard.getComponentCount()==0)GiaoDienChung.them(danhSachCard,nhan(
                danhSach.isEmpty()?"Bệnh nhân chưa có phác đồ.":"Không có phác đồ phù hợp."));
        danhSachCard.revalidate();danhSachCard.repaint();
        SwingUtilities.invokeLater(()->cuonDanhSach.getVerticalScrollBar().setValue(viTri));
    }

    private boolean hopTrangThai(KeHoachDieuTri k){
        return switch(locTrangThai.getSelectedIndex()){
            case 1 -> k.getTrangThai()==TrangThaiKeHoach.NHAP;
            case 2 -> k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI;
            case 3 -> k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&"Đã xác nhận · Chờ bắt đầu".equals(trangThai(k));
            case 4 -> k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&!"Đã xác nhận · Chờ bắt đầu".equals(trangThai(k));
            case 5 -> k.getTrangThai()==TrangThaiKeHoach.TAM_DUNG;
            case 6 -> k.getTrangThai()==TrangThaiKeHoach.HOAN_THANH;
            case 7 -> k.getTrangThai()==TrangThaiKeHoach.DA_HUY;
            default -> true;
        };
    }

    private static boolean laBanNhap(KeHoachDieuTri k){
        return k.getTrangThai()==TrangThaiKeHoach.NHAP||k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI;
    }

    private void moChiTiet(KeHoachDieuTri k){
        dangXem=k;chiTiet=null;
        dienChiTiet(k);
        dieuHuong.show(manHinh,"CT");
        TacVuGUI.chay(this,bao,()->taiChinh.chiTietTheoPhieu(maPhieu,k.getMaKHDT()),c->{
            chiTiet=c;dienChiTiet(k);
        });
    }

    private void dienChiTiet(KeHoachDieuTri k){
        trangChiTiet.removeAll();
        var dau=GiaoDienChung.doc();
        var ten=GiaoDienChung.doc();
        GiaoDienChung.them(ten,GiaoDienChung.chu(html(k.getTen()),22,true));
        GiaoDienChung.them(ten,GiaoDienChung.nhanTrangThai(trangThai(k)));
        GiaoDienChung.them(ten,nhan("Nha sĩ: "+(nhaSi.equals(k.getMaNhaSiLap())?tenNhaSi:k.getMaNhaSiLap())));
        if(k.getChanDoanLienQuan()!=null&&!k.getChanDoanLienQuan().isBlank())GiaoDienChung.them(ten,nhan("Chẩn đoán: "+k.getChanDoanLienQuan()));
        var hanhDong=new ArrayList<JButton>();
        boolean tacGia=suaDuoc&&nhaSi.equals(k.getMaNhaSiLap());
        boolean dang=k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN;
        if(tacGia&&(laBanNhap(k)||dang&&k.getLucChotGia()!=null))
            hanhDong.add(nut("Chỉnh sửa phác đồ",false,()->taoPhacDo(k)));
        if(tacGia&&!k.isChoDuyetNgoaiLe()&&(k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI
                ||dang&&k.getCacDot().stream().anyMatch(DotDieuTri::isChoXacNhanPhatSinh)))
            hanhDong.add(nut(dang?"Xác nhận phát sinh":"Xác nhận phác đồ",true,()->xacNhan(k)));
        if(tacGia&&dang&&!k.getCacDot().isEmpty()&&k.getCacDot().stream().allMatch(
                d->d.getTrangThai()==TrangThaiDot.HOAN_THANH||d.getTrangThai()==TrangThaiDot.BO_QUA))
            hanhDong.add(nut("Hoàn thành phác đồ",true,()->TacVuGUI.chay(this,bao,
                    ()->{bus.hoanThanh(maPhieu,k.getMaKHDT());return k.getMaKHDT();},this::tai)));
        var ve=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));ve.setOpaque(false);
        ve.add(nut("‹ Danh sách phác đồ",false,()->{dangXem=null;dieuHuong.show(manHinh,"DS");}));
        GiaoDienChung.them(dau,ve);
        GiaoDienChung.them(dau,haiDau(ten,hangNut(hanhDong)));
        if(k.isChoDuyetNgoaiLe())GiaoDienChung.them(dau,nhan("Chờ Quản lý duyệt giá ngoại lệ."));
        var tong=new JPanel(new BorderLayout(14,0));tong.setOpaque(false);
        var tienDo=GiaoDienChung.doc();
        var buoi=cacBuoi(k);
        long xong=k.getCacDot().stream().filter(d->d.getTrangThai()==TrangThaiDot.HOAN_THANH).count();
        GiaoDienChung.them(tienDo,GiaoDienChung.chu("Tiến độ điều trị",13,true));
        GiaoDienChung.them(tienDo,thanhBuoi(buoi));
        GiaoDienChung.them(tienDo,nhan(xong+"/"+k.getCacDot().size()+" đợt hoàn thành"));
        tong.add(tienDo,BorderLayout.WEST);
        tong.add(tongTien(k,chiTiet==null?soDu.get(k.getMaKHDT()):chiTiet.tong(),chiTiet==null?null:chiTiet.denHan()));
        var card=PhongCachLichHen.card();card.setBorder(BorderFactory.createEmptyBorder(9,12,9,12));card.add(tong);
        GiaoDienChung.them(dau,card);
        trangChiTiet.add(dau,BorderLayout.NORTH);
        var dots=k.getCacDot();
        if(dots.isEmpty())trangChiTiet.add(nhan("Phác đồ chưa có đợt điều trị."));
        else{
            var ketQua=GiaoDienChung.doc();
            int viTri=java.util.stream.IntStream.range(0,dots.size())
                    .filter(i->Objects.equals(maDotDangXem,dots.get(i).getMaDot())&&maDotDangXem!=null).findFirst().orElse(-1);
            if(viTri<0)viTri=java.util.stream.IntStream.range(0,dots.size()).filter(i->
                    dot!=null&&dot.maDot().equals(dots.get(i).getMaDot())).findFirst().orElse(-1);
            if(viTri<0)viTri=java.util.stream.IntStream.range(0,dots.size()).filter(i->
                    KhamBenhBUS.denThuTu(k,dots.get(i))&&KhamBenhBUS.buoiChoBatDau(dots.get(i))!=null).findFirst().orElse(0);
            var dsDot=new JList<>(dots.toArray(DotDieuTri[]::new));
            dsDot.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            dsDot.setCellRenderer(new DefaultListCellRenderer(){
                private int tram;
                @Override public Component getListCellRendererComponent(JList<?> list,Object value,int i,boolean chon,boolean focus) {
                    super.getListCellRendererComponent(list,value,i,chon,focus);
                    var d=(DotDieuTri)value;
                    var ds=d.getCacBuoi();
                    long xong=ds.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
                    tram=ds.isEmpty()?0:(int)(100*xong/ds.size());
                    String tt=d.isChoXacNhanPhatSinh()?"Chờ xác nhận":d.getTrangThai().toString();
                    setText("<html><b>Đợt "+d.getThuTu()+"</b><br>"+escape(d.getTen())+"<br>"
                            +escape(tt)+" · "+xong+"/"+ds.size()+" buổi</html>");
                    setForeground(GiaoDienChung.CHU);
                    setBackground(chon?Color.decode("#E7F4F6"):Color.WHITE);
                    setBorder(BorderFactory.createEmptyBorder(7,10,17,10));
                    setToolTipText(d.getTen());
                    return this;
                }

                @Override protected void paintComponent(Graphics g){
                    super.paintComponent(g);
                    int rong=Math.max(0,getWidth()-20);
                    g.setColor(GiaoDienChung.VIEN);
                    g.fillRoundRect(10,getHeight()-11,rong,5,5,5);
                    g.setColor(GiaoDienChung.CHU_DAO);
                    g.fillRoundRect(10,getHeight()-11,rong*tram/100,5,5,5);
                }
            });
            if(!dots.isEmpty())dsDot.setSelectedIndex(viTri);
            var cuonDot=cuon(ketQua);
            Runnable moDot=()->{
                var d=dsDot.getSelectedValue();
                if(d==null)return;
                maDotDangXem=d.getMaDot();
                ketQua.removeAll();GiaoDienChung.them(ketQua,theDot(k,d));
                cuonDot.getVerticalScrollBar().setValue(0);
                ketQua.revalidate();ketQua.repaint();
            };
            dsDot.addListSelectionListener(e->{if(!e.getValueIsAdjusting())moDot.run();});
            moDot.run();
            var trai=new JPanel(new BorderLayout(0,5));
            trai.setOpaque(false);trai.add(GiaoDienChung.chu("Các đợt điều trị",15,true),BorderLayout.NORTH);
            trai.add(cuon(dsDot));
            var noi=new JPanel(new GridBagLayout());noi.setOpaque(false);
            var cot=new GridBagConstraints();cot.fill=GridBagConstraints.BOTH;cot.weightx=.28;cot.weighty=1;cot.insets=new Insets(0,0,0,10);
            noi.add(cotCoGian(trai),cot);
            cot.gridx=1;cot.weightx=.72;cot.insets=new Insets(0,0,0,0);
            noi.add(cotCoGian(cuonDot),cot);
            trangChiTiet.add(noi);
        }
        trangChiTiet.revalidate();trangChiTiet.repaint();
    }

    private static JPanel cotCoGian(Component noi){
        var p=new JPanel(new BorderLayout()){
            @Override public Dimension getPreferredSize(){return new Dimension(0,super.getPreferredSize().height);}
            @Override public Dimension getMinimumSize(){return new Dimension(0,super.getMinimumSize().height);}
        };
        p.setOpaque(false);p.add(noi);return p;
    }

    private static JScrollPane cuon(Component noi){
        Component doCao=noi;
        if(!(noi instanceof JList<?>)){
            var p=new JPanel(new BorderLayout()){
                @Override public Dimension getPreferredSize(){
                    var co=super.getPreferredSize();
                    if(getParent() instanceof JViewport v&&v.getExtentSize().width>0)co.width=v.getExtentSize().width;
                    return co;
                }
            };
            p.setOpaque(false);p.add(noi,BorderLayout.NORTH);doCao=p;
        }
        var s=new JScrollPane(doCao,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        s.setBorder(null);s.getViewport().setBackground(GiaoDienChung.NEN);
        s.getVerticalScrollBar().setUnitIncrement(18);
        return s;
    }

    private static JPanel haiDau(Component trai,Component phai){
        var p=new JPanel(new BorderLayout(8,0));p.setOpaque(false);
        if(trai!=null)p.add(trai,BorderLayout.CENTER);
        if(phai!=null)p.add(phai,BorderLayout.EAST);
        return p;
    }

    private static JPanel hangNut(List<JButton> nut){
        var p=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));p.setOpaque(false);
        for(var n:nut)p.add(n);
        return p;
    }

    private static List<BuoiDieuTri> cacBuoi(KeHoachDieuTri k){
        return k.getCacDot().stream().filter(d->d.getTrangThai()!=TrangThaiDot.BO_QUA)
                .flatMap(d->d.getCacBuoi().stream()).toList();
    }

    private static JPanel thanhBuoi(List<BuoiDieuTri> ds){
        int xong=(int)ds.stream().filter(BuoiDieuTri::hoanThanhChuyenMon).count();
        int tram=ds.isEmpty()?0:100*xong/ds.size();
        var p=GiaoDienChung.doc();
        GiaoDienChung.them(p,nhan(xong+"/"+ds.size()+" buổi hoàn thành · "+tram+"%"));
        GiaoDienChung.them(p,tienDo(tram));
        return p;
    }

    private static JProgressBar tienDo(int tram){
        var bar=new JProgressBar(0,100);
        bar.setValue(tram);bar.setForeground(GiaoDienChung.CHU_DAO);
        bar.setPreferredSize(new Dimension(120,7));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE,7));
        return bar;
    }

    private static JPanel tongTien(KeHoachDieuTri k,SoDuKeHoach so,java.math.BigDecimal denHan){
        var p=GiaoDienChung.doc();
        var g=new JPanel(new GridLayout(1,denHan==null?3:4,7,0));g.setOpaque(false);
        boolean chot=k.getLucChotGia()!=null;
        g.add(chiSo(chot?"Tổng chi phí phác đồ":"Dự toán",tien(chot&&so!=null?so.giaThoaThuan():k.getChiPhiDuKien())));
        g.add(chiSo("Đã thanh toán",so==null?"Chưa xác định":tien(so.daThu())));
        String con="Chưa xác định";
        if(so!=null)try{con=tien(so.conLai());}catch(IllegalArgumentException e){con="Cần đối soát";}
        g.add(chiSo("Còn phải trả",con));
        if(denHan!=null)g.add(chiSo("Cần thu hiện tại",tien(denHan)));
        GiaoDienChung.them(p,g);
        if(so!=null){
            GiaoDienChung.them(p,nhan("Tiến độ thanh toán · "+so.phanTramDaThu()+"%"));
            GiaoDienChung.them(p,tienDo(so.phanTramDaThu()));
        }
        return p;
    }

    private static JPanel chiSo(String ten,String gia){
        var p=GiaoDienChung.doc();
        GiaoDienChung.them(p,GiaoDienChung.chu(ten,12,false));
        GiaoDienChung.them(p,GiaoDienChung.chu(gia,15,true));
        return p;
    }

    private void tachTheoDoi(KeHoachDieuTri k,BuoiDieuTri b){
        var ds=danhMuc.stream().filter(KeHoachDieuTriBUS::laDichVuTheoDoi).toArray(DichVu[]::new);
        if(ds.length==0){bao.setText("Chưa có dịch vụ theo dõi 0 đ do Quản lý cấu hình.");return;}
        var chon=new JComboBox<>(ds);
        var form=GiaoDienChung.doc();
        GiaoDienChung.them(form,nhan("Buổi chuyển: "+b.ten()+"\nTổng giá đã xác nhận giữ nguyên. Khoản điều trị đến hạn khi hoàn thành đợt chính."));
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Dịch vụ theo dõi đã bao gồm",chon));
        GiaoDienChung.them(form,nhan("Trao đổi lại với bệnh nhân về thời điểm thu trước khi xác nhận điều chỉnh."));
        if(JOptionPane.showOptionDialog(this,form,"Tách buổi theo dõi",JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,
                null,new String[]{"Xác nhận tách buổi","Hủy"},"Hủy")!=0)return;
        var dv=(DichVu)chon.getSelectedItem();
        TacVuGUI.chay(this,bao,()->bus.tachBuoiTheoDoi(maPhieu,k.getMaKHDT(),k.getCapNhat(),b.maBuoi(),dv.getMaDV()),
                moi->{chotDot=false;danhDau.accept(false);tai(moi.getMaKHDT());});
    }

    private void xacNhan(KeHoachDieuTri k){
        var them=k.getCacDot().stream().filter(DotDieuTri::isChoXacNhanPhatSinh).findFirst().orElse(null);
        if(them!=null&&!xacNhanDieuChinh(this,k,them.getChiPhiDuKien()))return;
        TacVuGUI.chay(this,bao,()->bus.xacNhanDaLuu(maPhieu,k.getMaKHDT(),k.getCapNhat()),moi->tai(moi.getMaKHDT()));
    }

    static boolean xacNhanDieuChinh(Component chu,KeHoachDieuTri k,java.math.BigDecimal them){
        if(them==null||k==null||k.getChiPhiDuKien()==null)
            throw new IllegalArgumentException("Cần xác định đủ chi phí trước khi xác nhận bổ sung.");
        var luoi=GiaoDienChung.luoiThongTin(150);
        GiaoDienChung.dongThongTin(luoi,"Giá đã xác nhận",tien(k.getChiPhiDuKien()));
        GiaoDienChung.dongThongTin(luoi,"Chi phí bổ sung",tien(them));
        GiaoDienChung.dongThongTin(luoi,"Tổng sau điều chỉnh",tien(k.getChiPhiDuKien().add(them)));
        Object[] noiDung={luoi,"Xác nhận điều chỉnh sau khi đã trao đổi với bệnh nhân."};
        String[] nut={"Hủy","Xác nhận điều chỉnh"};
        return JOptionPane.showOptionDialog(chu,noiDung,"Điều chỉnh chi phí phác đồ",JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,null,nut,nut[0])==1;
    }

    static String trangThai(KeHoachDieuTri k){
        if(k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&k.getLucChotGia()!=null&&k.getCacDot().stream()
                .noneMatch(d->d.getTrangThai()==TrangThaiDot.DANG_THUC_HIEN||d.getTrangThai()==TrangThaiDot.HOAN_THANH))
            return "Đã xác nhận · Chờ bắt đầu";
        return k.getTrangThai().toString();
    }

    private static String ngay(java.time.LocalDate n){return n==null?"Chưa xác định":NGAY.format(n);}

    private void gan(KeHoachDieuTri k,DotDieuTri d,BuoiDieuTri b){
        String lyDo=lyDoThucHienSom(this,b);
        if(lyDo==null)return;
        if(b!=null&&b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich())&&lyDo.isBlank())return;
        TacVuGUI.chay(this,bao,()->kham.tiepTucPhacDo(maPhieu,d.getMaDot(),b==null?null:b.maBuoi(),
                lyDo.isEmpty()?null:b.maLH(),lyDo,false),moi->{
            dot=moi;chotDot=false;daThayDoi=true;ganDot.accept(moi);dongPhacDo();
        });
    }

    static String lyDoThucHienSom(Component chu,BuoiDieuTri b){
        if(b==null||b.maLH()==null||"DA_HUY".equals(b.trangThaiLich()))return "";
        String ghi=JOptionPane.showInputDialog(chu,"Buổi đã có lịch "+b.maLH()+" · "+ngay(b.ngayHen())
                +" · "+b.gioHen()+"\nLịch sẽ được hủy khi liên kết thành công. Nhập lý do thực hiện sớm.",
                "Xác nhận thực hiện sớm",JOptionPane.QUESTION_MESSAGE);
        return ghi==null?null:ghi.strip();
    }

    private JPanel theDot(KeHoachDieuTri k,DotDieuTri d){
        var card=PhongCachLichHen.card();
        card.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        var noi=GiaoDienChung.doc();
        GiaoDienChung.them(noi,GiaoDienChung.chu(html("Đợt "+d.getThuTu()+" — "+d.getTen()),17,true));
        var ds=d.getCacBuoi();
        int phut=ds.stream().mapToInt(BuoiDieuTri::thoiLuong).sum();
        boolean duPhut=!ds.isEmpty()&&ds.stream().allMatch(b->b.thoiLuong()>0);
        GiaoDienChung.them(noi,nhan(d.getTrangThai()+" · "+ds.size()+" buổi · "
                +(duPhut?"Tổng thời lượng dự kiến "+phut+" phút":"Thời lượng chưa xác định")));
        GiaoDienChung.them(noi,nhan("Tổng chi phí đợt: "+tien(d.getChiPhiDuKien())));
        if(d.getNoiDung()!=null&&!d.getNoiDung().isBlank())GiaoDienChung.them(noi,nhan(d.getNoiDung()));
        GiaoDienChung.them(noi,GiaoDienChung.chu("Dịch vụ của đợt",15,true));
        GiaoDienChung.them(noi,bangDichVu(d));
        GiaoDienChung.them(noi,GiaoDienChung.chu("Các buổi điều trị",15,true));
        var keTiep=KhamBenhBUS.buoiChoBatDau(d);
        for(var b:ds)GiaoDienChung.them(noi,theBuoi(k,d,b,b==keTiep));
        boolean dang=k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN;
        boolean trongDot=dot!=null&&Objects.equals(d.getMaDot(),dot.maDot());
        if(ds.isEmpty()&&dang&&suaDuoc&&dot==null&&KhamBenhBUS.denThuTu(k,d)
                &&d.getTrangThai()!=TrangThaiDot.HOAN_THANH&&d.getTrangThai()!=TrangThaiDot.BO_QUA)
            GiaoDienChung.them(noi,haiDau(null,nut("Bắt đầu đợt trong lượt này",true,()->gan(k,d,null))));
        if(suaDuoc&&dang&&trongDot&&"DANG_THUC_HIEN".equals(dot.trangThaiDot())&&chiTiet!=null&&!chiTiet.thuTheoDichVu()){
            var chot=nut(chotDot?"Bỏ đánh dấu hoàn thành đợt":"Đánh dấu hoàn thành đợt",!chotDot,()->{
                chotDot=!chotDot;danhDau.accept(chotDot);dienChiTiet(k);
            });
            chot.setEnabled(chotDot||ds.stream().allMatch(b->maPhieu.equals(b.maPhieuKham())||b.hoanThanhChuyenMon()));
            GiaoDienChung.them(noi,haiDau(null,chot));
        }
        card.add(noi);
        return card;
    }

    private JPanel bangDichVu(DotDieuTri d){
        var model=new javax.swing.table.DefaultTableModel(new String[]{
                "Dịch vụ","Răng / phạm vi","Thành tiền","Kết quả","Thanh toán"},0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        var phanBo=chiTiet==null?List.<TaiChinhKeHoachBUS.PhanBoDot>of():chiTiet.cacDot().stream()
                .filter(x->d.getMaDot().equals(x.maDot())).toList();
        if(chiTiet!=null&&chiTiet.thuTheoDichVu()&&!phanBo.isEmpty()){
            for(var p:phanBo){
                String phamVi=Objects.toString(p.phamVi(),"Toàn lượt");
                String ten=p.phamVi()==null?p.ten():p.ten().replace(" · "+p.phamVi(),"");
                model.addRow(new Object[]{ten,phamVi,tien(p.soTien()),p.tienDo(),trangThaiThu(p.trangThai())});
            }
        }else for(var r:d.getBaoGia()){
            var tt=phanBo.isEmpty()?null:phanBo.getFirst();
            model.addRow(new Object[]{r.ten(),Objects.toString(r.hienThiPhamVi(),r.soLuong()+" "+r.donVi()),
                    tien(r.thanhTien()),tt==null?"Chưa thực hiện":tt.tienDo(),tt==null?"Chưa phát sinh":trangThaiThu(tt.trangThai())});
        }
        var p=GiaoDienChung.doc();
        if(model.getRowCount()==0){
            GiaoDienChung.them(p,nhan("Chưa có báo giá dịch vụ của đợt."));
            return p;
        }
        var t=new JTable(model);
        PhongCachLichHen.bang(t,false);t.setRowHeight(35);
        t.setDefaultRenderer(Object.class,new javax.swing.table.DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable bang,Object v,boolean c,boolean f,int r,int col){
                super.getTableCellRendererComponent(bang,v,c,f,r,col);
                setHorizontalAlignment(col==2?RIGHT:LEFT);
                setBorder(BorderFactory.createEmptyBorder(3,7,3,7));setToolTipText(Objects.toString(v,null));
                if(col>=3)setForeground(GiaoDienChung.mauTrangThai(v));
                return this;
            }
        });
        int[] rong={164,111,96,109,112};
        for(int i=0;i<rong.length;i++)t.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        GiaoDienChung.them(p,t.getTableHeader());
        GiaoDienChung.them(p,t);
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE,t.getRowHeight()*t.getRowCount()));
        return p;
    }

    private static String trangThaiThu(String tt){
        return switch(tt){
            case "Chờ thanh toán" -> "Chờ thu";
            case "Chưa đủ điều kiện thu","Chưa đến hạn" -> "Chưa phát sinh";
            default -> tt;
        };
    }

    private JPanel theBuoi(KeHoachDieuTri k, DotDieuTri d,BuoiDieuTri b,boolean keTiep){
        var noi=GiaoDienChung.doc();
        var card=PhongCachLichHen.card();card.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));card.add(noi);
        boolean coLich=b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich());
        boolean dang=k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN;
        boolean daXong=b.hoanThanhChuyenMon()||"DA_KHAM".equals(b.trangThaiKham());
        var trangThaiDieuTri=b.hoanThanhChuyenMon()?"Hoàn thành":daXong?"Đã khám · Chờ kết quả":
                b.maPhieuKham()==null?"Chưa thực hiện":b.tenTrangThaiKham();
        var ten=GiaoDienChung.chu(html((keTiep?"● ":"")+"Buổi "+b.thuTu()+" — "+b.ten()),14,true);
        GiaoDienChung.them(noi,haiDau(ten,GiaoDienChung.nhanTrangThai(trangThaiDieuTri)));
        String trangThaiHen=coLich?"Đã đặt lịch":"DA_HUY".equals(b.trangThaiLich())?"Lịch đã hủy":
                b.ganPhieuKhoiTao()?"Không cần đặt lịch":"CHO_DAT_LICH".equals(b.trangThaiYeuCau())?"Chờ lễ tân đặt lịch":
                b.tuNgay()==null?"Chưa xác định ngày":"Chưa đặt lịch";
        String thoiDiem=coLich&&b.ngayHen()!=null?" · "+ngay(b.ngayHen())+(b.gioHen()==null?"":" "+b.gioHen().format(
                java.time.format.DateTimeFormatter.ofPattern("HH:mm"))):b.tuNgay()==null?"":" · Dự kiến "+ngay(b.tuNgay());
        GiaoDienChung.them(noi,nhan(b.tenLoai()+" · "+(b.thoiLuong()>0?b.thoiLuong()+" phút":"Chưa xác định thời lượng")));
        GiaoDienChung.them(noi,nhan(trangThaiHen+thoiDiem));
        var moRong=GiaoDienChung.luoiThongTin(105);
        GiaoDienChung.dongThongTin(moRong,"Phiếu khám",Objects.toString(b.maPhieuKham(),"Chưa liên kết"));
        if(b.noiDung()!=null&&!b.noiDung().isBlank())GiaoDienChung.dongThongTin(moRong,"Nội dung",b.noiDung());
        if(!b.dichVu().isEmpty()){
            var dv=d.getBaoGia().stream().filter(r->b.dichVu().contains(r.maDV())).map(r->{
                var rang=b.phamVi().stream().filter(v->r.maDV().equals(v.maDV())&&v.rang()>0).map(BuoiDieuTri.PhamVi::rang).toList();
                return r.ten()+(rang.isEmpty()?"":" · "+BoChonPhamViRang.dinhDang(rang));
            }).toList();
            if(!dv.isEmpty())GiaoDienChung.dongThongTin(moRong,"Dịch vụ buổi",String.join(", ",dv));
        }
        if(b.ghiChu()!=null&&!b.ghiChu().isBlank())GiaoDienChung.dongThongTin(moRong,"Ghi chú",b.ghiChu());
        if(b.theoDoi()!=null){
            var td=b.theoDoi();
            GiaoDienChung.dongThongTin(moRong,"Theo dõi",td.noiDung()+" "+String.join(", ",
                    td.thamChieu().stream().map(BuoiDieuTri.ThamChieu::hienThi).toList()));
            if(td.ketQua()!=null)GiaoDienChung.dongThongTin(moRong,"Kết quả",Objects.toString(td.ketQua().ghiNhan(),"Đã kiểm tra"));
        }
        moRong.setVisible(!daXong);
        GiaoDienChung.them(noi,moRong);
        var thaoTac=new ArrayList<JButton>();
        if(daXong){
            var mo=PhongCachLichHen.nut("Xem nội dung",false);
            mo.addActionListener(e->{moRong.setVisible(!moRong.isVisible());mo.setText(moRong.isVisible()?"Thu gọn":"Xem nội dung");noi.revalidate();});
            thaoTac.add(mo);
        }
        if(b.maPhieuKham()!=null){
            if(maPhieu.equals(b.maPhieuKham())&&!daXong)thaoTac.add(nut("Quay lại phiếu khám",false,this::dongPhacDo));
            else thaoTac.add(nut("Xem phiếu khám",false,()->xemPhieuBuoi(b)));
        }
        if(coLich&&b.ngayHen()!=null)thaoTac.add(nut("Xem lịch hẹn",false,()->xemLichBuoi(b)));
        if(suaDuoc&&dang&&b.maPhieuKham()==null&&!d.isChoXacNhanPhatSinh()
                &&d.getTrangThai()!=TrangThaiDot.HOAN_THANH&&d.getTrangThai()!=TrangThaiDot.BO_QUA){
            if(nhaSi.equals(k.getMaNhaSiLap())&&k.getLucChotGia()!=null)
                thaoTac.add(nut(coLich?"Yêu cầu đổi lịch":b.tuNgay()==null?"Bổ sung ngày dự kiến":"Sửa ngày dự kiến",false,()->suaNgay(k,b,coLich)));
            if(dot==null&&keTiep&&KhamBenhBUS.denThuTu(k,d))thaoTac.add(nut("Bắt đầu điều trị",true,()->gan(k,d,b)));
            if(dot!=null&&Objects.equals(d.getMaDot(),dot.maDot())&&nhaSi.equals(k.getMaNhaSiLap())&&chiTiet!=null
                    &&!chiTiet.thuTheoDichVu()&&k.isTinhTheoDonVi()&&k.getLucChotGia()!=null&&d==k.getCacDot().getLast()
                    &&d.getCacBuoi().size()>1&&b==d.getCacBuoi().getLast()&&!coLich)
                thaoTac.add(nut("Tách buổi theo dõi",false,()->tachTheoDoi(k,b)));
        }
        if(!thaoTac.isEmpty())GiaoDienChung.them(noi,hangNut(thaoTac));
        return card;
    }

    private void dongPhacDo(){
        if(SwingUtilities.getWindowAncestor(this) instanceof JDialog d)d.dispose();
    }

    private void xemLichBuoi(BuoiDieuTri b){
        var luoi=GiaoDienChung.luoiThongTin(112);
        GiaoDienChung.dongThongTin(luoi,"Mã lịch hẹn",b.maLH());
        GiaoDienChung.dongThongTin(luoi,"Ngày giờ",ngay(b.ngayHen())+" · "+b.gioHen());
        GiaoDienChung.dongThongTin(luoi,"Trạng thái",b.tenTrangThaiLich());
        JOptionPane.showMessageDialog(this,luoi,b.ten(),JOptionPane.PLAIN_MESSAGE);
    }

    private void xemPhieuBuoi(BuoiDieuTri b){
        TacVuGUI.chay(this,bao,()->{
            if(maPhieu.equals(b.maPhieuKham()))return kham.layPhieu(maPhieu);
            return kham.layLichSu(maPhieu,java.time.LocalDate.of(1900,1,1),ThoiGian.homNay()).stream()
                    .filter(p->b.maPhieuKham().equals(p.getMaPhieuKham())).findFirst()
                    .orElseThrow(()->new IllegalArgumentException("Phiếu này chưa có trong lịch sử khám của bệnh nhân."));
        },p->{
            var luoi=GiaoDienChung.luoiThongTin(116);
            GiaoDienChung.dongThongTin(luoi,"Mã phiếu khám",p.getMaPhieuKham());
            GiaoDienChung.dongThongTin(luoi,"Ngày khám",ngay(p.getNgayKham()));
            GiaoDienChung.dongThongTin(luoi,"Trạng thái",p.getTrangThaiKham().toString());
            GiaoDienChung.dongThongTin(luoi,"Chẩn đoán",p.getChanDoan());
            GiaoDienChung.dongThongTin(luoi,"Dịch vụ",String.join(", ",p.getDanhSachDichVu().stream()
                    .filter(d->!d.dangChoPhacDo()).map(d->d.getDichVu().getTenDV()).distinct().toList()));
            var cuon=new JScrollPane(luoi);
            cuon.setPreferredSize(new Dimension(540,180));
            cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            JOptionPane.showMessageDialog(this,cuon,"Phiếu khám của buổi",JOptionPane.PLAIN_MESSAGE);
        });
    }

    private void suaNgay(KeHoachDieuTri k,BuoiDieuTri b,boolean coLich){
        var form=GiaoDienChung.doc();
        var ngayMoi=new BoChonNgay(b.tuNgay());
        ngayMoi.setChanNgayQuaKhu(true);
        GiaoDienChung.them(form,PhongCachLichHen.oNhap("Ngày dự kiến *",ngayMoi));
        if(coLich)GiaoDienChung.them(form,nhan("Giờ hẹn đang có được giữ đến khi lễ tân lưu lịch thay thế."));
        if(JOptionPane.showConfirmDialog(this,form,b.ten(),JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)
                !=JOptionPane.OK_OPTION)return;
        TacVuGUI.chay(this,bao,()->{
            bus.luuNgayDuKien(maPhieu,k.getMaKHDT(),b.maBuoi(),ngayMoi.getNgay());
            return k.getMaKHDT();
        },this::tai);
    }

    void taoPhacDo(KeHoachDieuTri cu) {
        moBaoGia(cu,false);
    }

    private void moBaoGia(KeHoachDieuTri cu,boolean phatSinh) {
        boolean suaXacNhan=cu!=null&&!phatSinh&&cu.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&cu.getLucChotGia()!=null;
        record DuLieu(List<DichVu> danhMuc,List<ChiTietPhieuKham> giaNguon,Set<String> sua,TaiChinhKeHoachBUS.ChiTietGoi thu){}
        TacVuGUI.chay(this,bao,()->new DuLieu(kham.layDichVuDangApDung(),
                cu==null||phatSinh||suaXacNhan?List.of():bus.layDichVuDaChuyen(maPhieu,cu.getMaKHDT()),
                suaXacNhan?bus.dichVuDuocSua(maPhieu,cu.getMaKHDT()):Set.of(),
                suaXacNhan?taiChinh.chiTietTheoPhieu(maPhieu,cu.getMaKHDT()):null),ds->{
            var p=new BaoGiaPhacDoPanel(cu,ds.danhMuc(),rang,tenNhaSi,phatSinh,phieu.getBenhNhan().getHoTen(),
                    maPhieu,phieu.getNgayKham(),chanDoanHienTai);
            p.napGiaNguon(ds.giaNguon());
            if(ds.thu()!=null)p.choCapNhatDichVu(ds.sua(),ds.thu().tong(),ds.thu().thuTheoDichVu());
            moFormBaoGia(SwingUtilities.getWindowAncestor(this),p,
                    suaXacNhan?"Chỉnh sửa phác đồ":phatSinh?"Bổ sung phạm vi điều trị":cu==null?"Tạo phác đồ":"Sửa bản nháp phác đồ",
                    (input,gui)->suaXacNhan?bus.chinhSuaDaXacNhan(maPhieu,input,p.thayDoiDichVu()):bus.luuBaoGia(maPhieu,input,gui,phatSinh),
                    moi->tai(moi.getMaKHDT()));
        });
    }

    @FunctionalInterface interface GhiBaoGia {
        KeHoachDieuTri luu(KeHoachDieuTri input,boolean gui)throws java.sql.SQLException,java.io.IOException;
    }

    static void moFormBaoGia(Window owner,BaoGiaPhacDoPanel p,String title,GhiBaoGia ghi,
                            java.util.function.Consumer<KeHoachDieuTri> xong){
        var d=new JDialog(owner,title,Dialog.ModalityType.DOCUMENT_MODAL);
        d.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        d.addWindowListener(new java.awt.event.WindowAdapter(){
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                if(p.coTheDong())d.dispose();
            }
        });
        d.add(p);
        Rectangle vung=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        d.setSize(Math.min(1120,vung.width-40),Math.min(710,vung.height-40));
        d.setLocationRelativeTo(owner);
        p.khiLuu(gui->{
            try {
                var input=p.docForm();
                if(gui&&!p.xacNhanBoSung(input))return;
                TacVuGUI.chay(p,p.thongBao(),()->ghi.luu(input,gui),moi->{
                    d.dispose();xong.accept(moi);
                });
            } catch(IllegalArgumentException loi) {p.thongBao().setText(loi.getMessage());}
        },()->{if(p.coTheDong())d.dispose();});
        d.setVisible(true);
    }

    private void doiTrangThai(KeHoachDieuTri k,TrangThaiKeHoach moi){
        String lyDo=null;
        if(moi==TrangThaiKeHoach.TAM_DUNG){
            var form=GiaoDienChung.doc();
            GiaoDienChung.them(form,GiaoDienChung.chu(html(k.getTen()),15,true));
            GiaoDienChung.them(form,thanhBuoi(cacBuoi(k)));
            var nhap=new JTextField(32);
            GiaoDienChung.them(form,PhongCachLichHen.oNhap("Lý do tạm dừng",nhap));
            long lich=cacBuoi(k).stream().filter(b->b.maLH()!=null&&
                    Set.of("CHO_XAC_NHAN","DA_XAC_NHAN").contains(Objects.toString(b.trangThaiLich(),""))).count();
            if(lich>0)GiaoDienChung.them(form,nhan(lich+" lịch đã đặt cần báo lễ tân kiểm tra."));
            int chon=JOptionPane.showOptionDialog(this,form,"Tạm dừng phác đồ",JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,null,new String[]{"Xác nhận tạm dừng","Quay lại"},"Quay lại");
            if(chon!=0)return;
            if(nhap.getText().isBlank()){bao.setText("Nhập lý do tạm dừng.");return;}
            lyDo=nhap.getText().strip();
        }else if(JOptionPane.showConfirmDialog(this,
                moi==TrangThaiKeHoach.DA_HUY?"Hủy phác đồ nháp?":"Khôi phục phác đồ?",
                "Xác nhận",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        String noiDung=lyDo;
        TacVuGUI.chay(this,bao,()->{bus.doiTrangThaiV4(maPhieu,k.getMaKHDT(),moi,noiDung);return k.getMaKHDT();},this::tai);
    }

    private static JButton nut(String ten,boolean chinh,Runnable r) {
        var b=PhongCachLichHen.nut(ten,chinh);b.addActionListener(e->r.run());return b;
    }
    private static String tien(java.math.BigDecimal t){return t==null?"Chưa xác định":ThoiGian.tien(t);}
    private static JLabel nhan(String s){return GiaoDienChung.chu(html(Objects.toString(s,"")),13,false);}
    private static String html(String s){return "<html>"+escape(s).replace("\n","<br>")+"</html>";}
    private static String escape(String s){return Objects.toString(s,"").replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
}
