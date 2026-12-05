package iuh.se.nhom19.gui.nhasi.hosobenhan;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS.LuotLichSu;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.entity.hosobenhan.AnhXQuang;
import iuh.se.nhom19.entity.hosobenhan.HoSoBenhAn;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.phacdo.DonViDieuTri;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.gui.common.components.BoChonPhamViRang;
import iuh.se.nhom19.gui.common.components.TacVuGUI;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.gui.nhasi.donthuoc.DonThuocPanel;
import iuh.se.nhom19.gui.nhasi.xquang.XQuangPanel;

/** Hồ sơ dài hạn và tra cứu dữ liệu lâm sàng của bệnh nhân đang mở. */
public final class HoSoBenhAnPanel extends JPanel {
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            LUC=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"), GIO=DateTimeFormatter.ofPattern("HH:mm");
    public record LienKetPhacDo(String maPhacDo,String maDot,String maBuoi) {}
    private record MocRang(LuotLichSu luot,String noiDung,String tenRang,boolean ghiNhan,java.time.LocalDate ngay,
                          java.time.LocalDateTime lucGhi) {}

    private final String maPhieu;
    private final KhamBenhBUS bus;
    private final Consumer<String> xemPhieu;
    private final Consumer<LienKetPhacDo> xemPhacDo;
    private final TienSuYKhoaPanel tienSu;
    private final iuh.se.nhom19.bus.khambenh.DonThuocBUS donThuocBUS;
    private final XQuangPanel xquang;
    private List<AnhXQuang> cacAnh;
    private boolean canTaiAnh=true;
    private final JTabbedPane duLieu=new JTabbedPane();
    private final JPanel noiRang=GiaoDienChung.doc(), chiTietRang=GiaoDienChung.doc(),
            chiTietPhieu=GiaoDienChung.doc(), lichSu=new JPanel(new BorderLayout(8,0));
    private final JLabel bao=GiaoDienChung.chu(" ",12,false);
    private final JLabel soLuot=GiaoDienChung.chu("Các lượt khám",14,true);
    private final DefaultListModel<Integer> maRang=new DefaultListModel<>();
    private final JList<Integer> danhSachRang=new JList<>(maRang);
    private final DefaultListModel<LuotLichSu> cacLuot=new DefaultListModel<>();
    private final JList<LuotLichSu> danhSachLuot=new JList<>(cacLuot){
        @Override public boolean getScrollableTracksViewportWidth(){return true;}
    };
    private final Map<Integer,List<MocRang>> mocRang=new TreeMap<>();
    private final BoChonPhamViRang soDo;
    private List<TinhTrangRang> rangHienTai=List.of();
    private List<LuotLichSu> cacLuotDaTai;
    private String maBenhNhan,phieuCanMo;
    private int rangDangChon;
    private boolean dongBoLuaChon;

    public HoSoBenhAnPanel(String maPhieu,KhamBenhBUS bus,Consumer<HoSoBenhAn> khiLuu,
                     Consumer<String> xemPhieu,Consumer<LienKetPhacDo> xemPhacDo,
                     iuh.se.nhom19.bus.khambenh.DonThuocBUS donThuocBUS,iuh.se.nhom19.bus.hosobenhan.AnhXQuangBUS anhBUS){
        this.donThuocBUS=donThuocBUS;
        xquang=new XQuangPanel(anhBUS,maPhieu,true,false,ds->{
            cacAnh=ds;duLieu.setTitleAt(2,"X-quang ("+ds.size()+")");
            if(rangDangChon!=0)chonRang(rangDangChon);
            var luot=danhSachLuot.getSelectedValue();
            if(luot!=null)dienChiTiet(luot);
        });
        this.maPhieu=maPhieu;this.bus=bus;this.xemPhieu=xemPhieu;this.xemPhacDo=xemPhacDo;
        setLayout(new BorderLayout());setOpaque(false);
        tienSu=new TienSuYKhoaPanel(maPhieu,bus,khiLuu);
        var phai=PhongCachLamSang.the(10);
        PhongCachLamSang.tab(duLieu,false);
        var vungRang=new JPanel(new BorderLayout(0,7));vungRang.setOpaque(false);
        vungRang.setBorder(BorderFactory.createEmptyBorder(2,0,0,0));
        vungRang.add(PhongCachLichHen.cuonDoc(noiRang));
        duLieu.addTab("Sơ đồ răng",vungRang);
        duLieu.addTab("Lịch sử khám",lichSu);
        duLieu.addTab("X-quang",xquang);
        duLieu.addChangeListener(e->{if(duLieu.getSelectedIndex()==2)taiAnhKhiCan();});
        PhongCachLamSang.mauTab(duLieu);
        phai.add(duLieu);
        var khoi=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,tienSu,phai){
            private int rongTruoc=-1;
            @Override public void doLayout(){
                int rong=getWidth()-getDividerSize();
                if(rong>0&&rong!=rongTruoc){
                    rongTruoc=rong;
                    int viTri=Math.max(tienSu.getMinimumSize().width,(int)Math.round(rong*.30));
                    setDividerLocation(Math.min(viTri,Math.max(0,rong-phai.getMinimumSize().width)));
                }
                super.doLayout();
            }
        };
        tienSu.setMinimumSize(new Dimension(218,0));phai.setMinimumSize(new Dimension(365,0));
        khoi.setBorder(null);khoi.setOpaque(false);khoi.setDividerSize(10);khoi.setResizeWeight(.30);
        add(khoi);
        var chan=new JPanel(new BorderLayout(8,0));chan.setOpaque(false);
        var taiLai=PhongCachLichHen.nutGon("Tải lại lịch sử",false);
        taiLai.setVisible(false);taiLai.addActionListener(e->taiLichSu());
        bao.addPropertyChangeListener("text",e->{
            boolean hien=!bao.getText().isBlank();bao.setVisible(hien);taiLai.setVisible(hien);
        });
        bao.setVisible(false);chan.add(bao);chan.add(taiLai,BorderLayout.EAST);add(chan,BorderLayout.SOUTH);

        soDo=new BoChonPhamViRang(List.of(),this::chonTuSoDo,true);
        var theRang=PhongCachLichHen.card(PhongCachLamSang.BANG,PhongCachLamSang.VIEN,1,10);
        var canGiua=new JPanel(new GridBagLayout());canGiua.setOpaque(false);
        var vung=new GridBagConstraints();vung.weightx=1;vung.fill=GridBagConstraints.HORIZONTAL;
        canGiua.add(soDo,vung);theRang.add(canGiua);
        var dauSoDo=new JPanel(new BorderLayout(0,4));dauSoDo.setOpaque(false);
        var cheDo=new JLabel("Chế độ tra cứu",SwingConstants.RIGHT);
        cheDo.setFont(GiaoDienChung.chu(" ",11,false).getFont());cheDo.setForeground(PhongCachLamSang.PHU);
        dauSoDo.add(cheDo,BorderLayout.NORTH);dauSoDo.add(theRang);
        vungRang.add(dauSoDo,BorderLayout.NORTH);
        vungRang.addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override public void componentResized(java.awt.event.ComponentEvent e){
                boolean cuonChung=vungRang.getHeight()>0&&vungRang.getHeight()<310;
                if(cuonChung&&dauSoDo.getParent()!=noiRang){
                    dauSoDo.setAlignmentX(LEFT_ALIGNMENT);noiRang.add(dauSoDo,0);
                }else if(!cuonChung&&dauSoDo.getParent()!=vungRang)vungRang.add(dauSoDo,BorderLayout.NORTH);
                vungRang.revalidate();vungRang.repaint();
            }
        });
        var theChiTiet=PhongCachLichHen.card(Color.decode("#F8FCFD"),Color.decode("#BBDDE2"),1,10);
        theChiTiet.add(chiTietRang);
        danhSachRang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        danhSachRang.setCellRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                int r=(Integer)v;
                var hienTai=ghiNhanHienTai(r);
                var moc=mocGanNhat(r);
                String noi=hienTai==null?(moc==null?"—":moc.tenRang()):chu(hienTai.tinhTrang());
                String ngay=hienTai==null?(moc==null?"—":moc.ngay().format(NGAY)):"Lượt hiện tại";
                var o=(JLabel)super.getListCellRendererComponent(l,v,i,s,f);
                o.setForeground(PhongCachLamSang.CHU);
                o.setBackground(s?PhongCachLamSang.XANH_NHAT:Color.WHITE);
                o.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(0,0,4,0),
                        BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(
                                s||f?PhongCachLamSang.XANH:PhongCachLamSang.VIEN,1,true),
                                BorderFactory.createEmptyBorder(3,6,3,6))));
                o.setIconTextGap(6);
                o.setIcon(new Icon(){
                    @Override public int getIconWidth(){return 25;}
                    @Override public int getIconHeight(){return 25;}
                    @Override public void paintIcon(Component c,Graphics g,int x,int y){
                        var net=g.create();
                        net.setColor(s?PhongCachLamSang.XANH:PhongCachLamSang.CHU);
                        net.setFont(o.getFont().deriveFont(Font.BOLD,14f));
                        net.drawString(Integer.toString(r),x+2,y+17);
                        net.dispose();
                    }
                });
                var coChu=o.getFontMetrics(o.getFont());
                int rong=l.getWidth()>0?Math.max(42,l.getWidth()-48):160;
                String gon=noi.replaceAll("\\s+"," ");
                if(coChu.stringWidth(gon)>rong){
                    while(gon.length()>1&&coChu.stringWidth(gon+"…")>rong)
                        gon=gon.substring(0,gon.length()-1);
                    gon+="…";
                }
                o.setText("<html>"+PhongCachLamSang.thoat(gon)+"<br><span style='font-size:10pt;color:#64748B'>"
                        +PhongCachLamSang.thoat(ngay)+"</span></html>");
                o.setToolTipText(PhongCachLamSang.html(noi));
                return o;
            }
        });
        danhSachRang.addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&!dongBoLuaChon&&danhSachRang.getSelectedValue()!=null)
                chonRang(danhSachRang.getSelectedValue());
        });
        var nhanRang=GiaoDienChung.chu("Các răng có ghi nhận (0)",14,true);
        maRang.addListDataListener(new javax.swing.event.ListDataListener(){
            private void capNhat(){nhanRang.setText("Các răng có ghi nhận ("+maRang.size()+")");}
            public void intervalAdded(javax.swing.event.ListDataEvent e){capNhat();}
            public void intervalRemoved(javax.swing.event.ListDataEvent e){capNhat();}
            public void contentsChanged(javax.swing.event.ListDataEvent e){capNhat();}
        });
        var theDanhSach=PhongCachLamSang.the(8);
        var noiDanhSach=new JPanel(new BorderLayout(0,6));noiDanhSach.setOpaque(false);
        noiDanhSach.add(nhanRang,BorderLayout.NORTH);
        danhSachRang.setFixedCellHeight(45);
        noiDanhSach.add(danhSachRang);
        var trong=PhongCachLamSang.vanBan("Chưa có răng được ghi nhận.",12,false);
        noiDanhSach.add(trong,BorderLayout.SOUTH);
        nhanRang.addPropertyChangeListener("text",e->trong.setVisible(maRang.isEmpty()));
        theDanhSach.add(noiDanhSach,BorderLayout.NORTH);
        PhongCachLamSang.themSat(noiRang,PhongCachLamSang.cot(
                new Component[]{theDanhSach,theChiTiet},new double[]{.35,.65},8,true));
        chonRang(0);
        taoLichSu();
    }

    public void nap(String maBN,HoSoBenhAn hoSo,boolean suaDuoc,List<TinhTrangRang> rang){
        maBenhNhan=maBN;tienSu.nap(hoSo,suaDuoc);capNhatRangHienTai(rang);
    }

    public void capNhatRangHienTai(List<TinhTrangRang> rang){
        rangHienTai=List.copyOf(rang);
        capNhatMauRang();
        if(rangDangChon!=0)chonRang(rangDangChon);
    }

    public boolean coBanNhap(){return tienSu.coBanNhap();}
    public boolean dangGhi(){return tienSu.dangGhi();}
    void boBanNhap(){tienSu.boBanNhap();}

    public void khiMoTab(){
        if(cacLuotDaTai==null&&maBenhNhan!=null)taiLichSu();
        taiAnhKhiCan();
    }

    public void capNhatAnhXQuang(){canTaiAnh=true;if(duLieu.getSelectedIndex()==2)taiAnhKhiCan();}
    private void taiAnhKhiCan(){if(canTaiAnh&&maBenhNhan!=null){canTaiAnh=false;xquang.tai();}}
    private void moAnh(String phieu,Integer r){
        xquang.loc(phieu,r);duLieu.setSelectedIndex(2);taiAnhKhiCan();
    }

    public void moPhieu(String ma){
        phieuCanMo=ma;
        duLieu.setSelectedIndex(1);
        if(cacLuotDaTai==null)khiMoTab();else chonPhieuCanMo();
    }

    private void taiLichSu(){
        String benhNhan=maBenhNhan;
        TacVuGUI.chay(duLieu,bao,()->bus.layLichSuEMR(maPhieu),ds->{
            if(!Objects.equals(benhNhan,maBenhNhan))return;
            cacLuotDaTai=ds.stream().filter(x->x.phieu().getBenhNhan()!=null
                    &&benhNhan.equals(x.phieu().getBenhNhan().getMaBN())
                    &&!maPhieu.equals(x.phieu().getMaPhieuKham())&&x.phieu().getTrangThaiKham()==TrangThaiKham.DA_KHAM)
                    .sorted(Comparator.comparing((LuotLichSu x)->x.phieu().getNgayKham())
                            .thenComparing(x->x.phieu().getThoiDiemTiepNhan(),Comparator.nullsFirst(Comparator.naturalOrder()))
                            .thenComparing(x->x.phieu().getMaPhieuKham()).reversed())
                    .toList();
            dienLichSu();
        });
    }

    private void taoLichSu(){
        danhSachLuot.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        danhSachLuot.setCellRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){
                var p=((LuotLichSu)v).phieu();
                var o=(JLabel)super.getListCellRendererComponent(l,v,i,s,f);
                int trong=Math.max(122,(l.getWidth()>0?l.getWidth():181)-18);
                String gio=p.getThoiDiemTiepNhan()==null?"":" · "+p.getThoiDiemTiepNhan().format(GIO);
                o.setText("<html><div style='width:"+trong+"px'><b>"+p.getNgayKham().format(NGAY)+gio+"</b><br>"
                        +PhongCachLamSang.thoat(chu(p.getLyDo()))+"<br>"+PhongCachLamSang.thoat(p.getMaPhieuKham())
                        +"<br>"+PhongCachLamSang.thoat(p.getNhaSi()==null?"Chưa ghi nhận":p.getNhaSi().getHoTen())
                        +"<br><span style='color:#168653'>"+p.getTrangThaiKham()+"</span></div></html>");
                o.setForeground(PhongCachLamSang.CHU);o.setBackground(s?PhongCachLamSang.XANH_NHAT:Color.WHITE);
                o.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(0,0,8,0),
                        BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(s?PhongCachLamSang.XANH:
                                PhongCachLamSang.VIEN,1,true),BorderFactory.createEmptyBorder(7,8,7,8))));
                return o;
            }
        });
        var cuonChiTiet=PhongCachLichHen.cuonDoc(chiTietPhieu);
        danhSachLuot.addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()){
                dienChiTiet(danhSachLuot.getSelectedValue());
                cuonChiTiet.getVerticalScrollBar().setValue(0);
            }
        });
        var trai=new JScrollPane(danhSachLuot,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        trai.setBorder(null);
        var cotTrai=new JPanel(new BorderLayout(0,6));cotTrai.setOpaque(false);
        cotTrai.add(soLuot,BorderLayout.NORTH);cotTrai.add(trai);
        lichSu.setOpaque(false);
        var noi=PhongCachLamSang.cot(new Component[]{cotTrai,cuonChiTiet},new double[]{.28,.72},10,true);
        lichSu.add(noi);
        dienChiTiet(null);
    }

    private void dienLichSu(){
        var cu=danhSachLuot.getSelectedValue();
        mocRang.clear();cacLuot.removeAllElements();
        for(var luot:cacLuotDaTai){
            cacLuot.addElement(luot);
            for(var r:luot.rang()){
                var x=r.rang();
                var thongTin=new StringJoiner(" · ");
                for(String s:List.of(chu(x.tinhTrang()),chu(x.giaiDoan()),chu(x.matRang()),chu(x.ghiChu())))
                    if(!"—".equals(s))thongTin.add(s);
                if(r.nguoiGhi()!=null)thongTin.add(r.nguoiGhi());
                themMoc(x.soRangFDI(),new MocRang(luot,thongTin.toString(),chu(x.tinhTrang()),true,
                        r.thoiDiem()==null?luot.phieu().getNgayKham():r.thoiDiem().toLocalDate(),r.thoiDiem()));
            }
            for(var dv:luot.phieu().getDanhSachDichVu())if(!dv.dangChoPhacDo()&&dv.isDaThucHien())
                for(int r:dv.getRang())themMoc(r,new MocRang(luot,dv.getDichVu().getTenDV(),dv.getDichVu().getTenDV(),false,luot.phieu().getNgayKham(),null));
            for(var k:luot.ketQua())if(k.rang()>0)
                themMoc(k.rang(),new MocRang(luot,k.ten()+" · "+k.ketQua(),k.ten()+" · "+k.ketQua(),false,luot.phieu().getNgayKham(),null));
        }
        capNhatMauRang();
        if(rangDangChon!=0)chonRang(rangDangChon);
        else if(!maRang.isEmpty())chonRang(maRang.get(0));
        soLuot.setText("Các lượt khám ("+cacLuot.size()+")");
        duLieu.setTitleAt(1,"Lịch sử khám ("+cacLuot.size()+")");
        if(phieuCanMo!=null)chonPhieuCanMo();
        else if(cu!=null)cacLuotDaTai.stream().filter(x->x.phieu().getMaPhieuKham().equals(cu.phieu().getMaPhieuKham()))
                .findFirst().ifPresentOrElse(x->danhSachLuot.setSelectedValue(x,true),()->danhSachLuot.setSelectedIndex(0));
        else if(!cacLuot.isEmpty())danhSachLuot.setSelectedIndex(0);
        else dienChiTiet(null);
    }

    private void themMoc(int so,MocRang moc){mocRang.computeIfAbsent(so,id->new ArrayList<>()).add(moc);}

    private void chonPhieuCanMo(){
        String ma=phieuCanMo;phieuCanMo=null;
        var luot=cacLuotDaTai.stream().filter(x->x.phieu().getMaPhieuKham().equals(ma)).findFirst();
        luot.ifPresentOrElse(x->danhSachLuot.setSelectedValue(x,true),()->{
            danhSachLuot.clearSelection();
            dienChiTiet(null);
            muc(chiTietPhieu,"Phiếu khám","Phiếu được liên kết chưa có trong lịch sử khám.");
            chiTietPhieu.revalidate();chiTietPhieu.repaint();
        });
    }

    private void capNhatMauRang(){
        var ds=new TreeSet<>(mocRang.keySet());
        rangHienTai.forEach(r->ds.add(r.soRangFDI()));
        dongBoLuaChon=true;
        maRang.clear();ds.forEach(maRang::addElement);
        if(ds.contains(rangDangChon))danhSachRang.setSelectedValue(rangDangChon,false);
        dongBoLuaChon=false;
        soDo.capNhatRangDaGhi(ds);
    }

    private void chonTuSoDo(){soDo.rang().stream().findFirst().ifPresent(this::chonRang);}

    private void chonRang(int r){
        rangDangChon=r;chiTietRang.removeAll();
        if(r==0)chiTietRang.add(TienSuYKhoaPanel.nhanDai("Chọn một răng để xem ghi nhận và lịch sử điều trị.",false));
        else{
            soDo.setRang(Set.of(r));
            dongBoLuaChon=true;
            if(mocRang.containsKey(r)||rangHienTai.stream().anyMatch(x->x.soRangFDI()==r))
                danhSachRang.setSelectedValue(r,false);
            else danhSachRang.clearSelection();
            dongBoLuaChon=false;
            var ham=r/10<=2?"hàm trên":"hàm dưới";
            var ben=r/10==1||r/10==4?"phải":"trái";
            var hienTai=ghiNhanHienTai(r);
            var moiNhat=mocGanNhat(r);
            boolean coGhiNhan=hienTai!=null||moiNhat!=null;
            var badge=GiaoDienChung.chu(Integer.toString(r),19,true);
            badge.setOpaque(true);
            badge.setForeground(PhongCachLamSang.XANH);badge.setBackground(PhongCachLamSang.XANH_NHAT);
            badge.setHorizontalAlignment(SwingConstants.CENTER);badge.setPreferredSize(new Dimension(34,32));
            var ten=GiaoDienChung.doc();
            ten.add(GiaoDienChung.chu("Răng "+r,15,true));
            ten.add(PhongCachLamSang.vanBan(NhomRang.theoFDI(r)+" · "+ham+" "+ben,11,false));
            var header=new JPanel(new BorderLayout(7,0));header.setOpaque(false);
            var tinhTrang=GiaoDienChung.chu(coGhiNhan?"Có ghi nhận":"Chưa ghi nhận",11,false);
            tinhTrang.setForeground(coGhiNhan?PhongCachLamSang.CHO:PhongCachLamSang.PHU);
            header.add(badge,BorderLayout.WEST);header.add(GiaoDienChung.hangHaiDau(ten,tinhTrang));
            GiaoDienChung.them(chiTietRang,header);
            if(hienTai==null&&moiNhat!=null){
                PhongCachLamSang.themSat(chiTietRang,PhongCachLamSang.vanBan(
                        moiNhat.ghiNhan()?"Ghi nhận gần nhất":"Kết quả gần nhất",11,false));
                GiaoDienChung.them(chiTietRang,GiaoDienChung.hangHaiDau(PhongCachLamSang.vanBan(moiNhat.tenRang(),13,true),
                        GiaoDienChung.chu(moiNhat.ngay().format(NGAY),11,false)));
            }
            if(hienTai!=null){
                muc(chiTietRang,"Ghi nhận đã lưu trong lượt hiện tại",chu(hienTai.tinhTrang())+" · "+chu(hienTai.giaiDoan())
                        +(hienTai.ghiChu()==null||hienTai.ghiChu().isBlank()?"":" · "+hienTai.ghiChu()));
                var nut=PhongCachLichHen.nutGon("Xem phiếu khám hiện tại",false);
                nut.addActionListener(e->xemPhieu.accept(maPhieu));
                var hanhDong=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));hanhDong.setOpaque(false);hanhDong.add(nut);
                GiaoDienChung.them(chiTietRang,hanhDong);
            }
            var lich=mocRang.getOrDefault(r,List.of());
            if(lich.isEmpty()&&hienTai==null)muc(chiTietRang,"Ghi nhận","Chưa có thông tin tình trạng hoặc lịch sử điều trị của răng này trong hồ sơ.");
            var cacLuotRang=lich.stream().map(MocRang::luot).distinct().toList();
            if(!cacLuotRang.isEmpty()){
                var nhan=GiaoDienChung.chu("Lịch sử ghi nhận ("+cacLuotRang.size()+")",13,true);
                nhan.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,PhongCachLamSang.CHIA),
                        BorderFactory.createEmptyBorder(6,0,0,0)));
                PhongCachLamSang.themSat(chiTietRang,nhan);
            }
            for(var nhom:cacLuotRang){
                var p=nhom.phieu();
                var trongLuot=lich.stream().filter(x->x.luot()==nhom).toList();
                var luc=trongLuot.stream().map(MocRang::lucGhi).filter(Objects::nonNull).max(Comparator.naturalOrder())
                        .orElse(p.getThoiDiemTiepNhan());
                String ngay=luc==null?p.getNgayKham().format(NGAY):luc.format(LUC);
                String noiDung=String.join("\n",trongLuot.stream().map(MocRang::noiDung).distinct().toList());
                var noi=GiaoDienChung.doc();
                noi.add(PhongCachLamSang.vanBan(ngay,12,true));
                noi.add(PhongCachLamSang.vanBan(noiDung,12,false));
                noi.add(PhongCachLamSang.vanBan(p.getMaPhieuKham(),11,false));
                var ct=PhongCachLichHen.nutGon("Xem phiếu khám",false);
                ct.addActionListener(e->xemPhieu.accept(p.getMaPhieuKham()));
                var nut=GiaoDienChung.doc();
                PhongCachLamSang.themSat(nut,ct);
                if(coLienKetRang(nhom,r))GiaoDienChung.them(nut,nutXemPhacDo(nhom));
                var hanhDong=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));hanhDong.setOpaque(false);hanhDong.add(nut);
                PhongCachLamSang.themSat(noi,hanhDong);
                GiaoDienChung.them(chiTietRang,noi);
            }
        }
        if(r!=0&&cacAnh!=null&&cacAnh.stream().anyMatch(a->a.rang().contains(r))){
            var nut=PhongCachLichHen.nutGon("Xem ảnh X-quang liên quan",false);
            nut.addActionListener(e->moAnh(null,r));PhongCachLamSang.themSat(chiTietRang,nut);
        }
        chiTietRang.revalidate();chiTietRang.repaint();
    }

    private TinhTrangRang ghiNhanHienTai(int r){
        return rangHienTai.stream().filter(x->x.soRangFDI()==r).findFirst().orElse(null);
    }

    private MocRang mocGanNhat(int r){
        var ds=mocRang.get(r);
        if(ds==null)return null;
        return ds.stream().filter(MocRang::ghiNhan).max(Comparator.comparing(MocRang::ngay).thenComparing(MocRang::lucGhi,Comparator.nullsFirst(Comparator.naturalOrder())))
                .orElseGet(ds::getFirst);
    }

    private static boolean coLienKetRang(LuotLichSu l,int fdi){
        if(l.dot()==null)return false;
        return l.ketQua().stream().anyMatch(k->k.rang()==fdi)
                ||l.phieu().getDanhSachDichVu().stream().anyMatch(d->l.dot().maKHDT().equals(d.getMaKHDTBaoGom())&&d.getRang().contains(fdi))
                ||l.buoi()!=null&&l.buoi().phamVi().stream().anyMatch(x->x.rang()==fdi);
    }

    private JButton nutXemPhacDo(LuotLichSu luot){
        var nut=PhongCachLichHen.nutGon("Xem phác đồ liên quan",false);
        nut.addActionListener(e->xemPhacDo.accept(new LienKetPhacDo(luot.dot().maKHDT(),luot.dot().maDot(),
                luot.buoi()==null?null:luot.buoi().maBuoi())));
        return nut;
    }

    private void dienChiTiet(LuotLichSu luot){
        chiTietPhieu.removeAll();
        if(luot==null)muc(chiTietPhieu,"Lịch sử khám",cacLuotDaTai==null?
                "Đang tải lịch sử khám…":"Bệnh nhân chưa có lịch sử khám trước đó.");
        else{
            var p=luot.phieu();
            var dau=GiaoDienChung.doc();
            PhongCachLamSang.themSat(dau,GiaoDienChung.hangHaiDau(PhongCachLamSang.vanBan(p.getMaPhieuKham(),19,true),
                    PhongCachLamSang.trangThai(p.getTrangThaiKham().toString())));
            var gio=p.getThoiDiemTiepNhan()==null?"":" · Tiếp nhận "+p.getThoiDiemTiepNhan().format(GIO);
            dau.add(PhongCachLamSang.vanBan(p.getNgayKham().format(NGAY)+gio,12,false));
            if(p.getNhaSi()!=null)dau.add(PhongCachLamSang.vanBan("Nha sĩ: "+p.getNhaSi().getHoTen(),12,false));
            GiaoDienChung.them(chiTietPhieu,dau);
            var lanKham=themMuc("Thông tin lần khám");
            muc(lanKham,"Lý do khám",p.getLyDo());
            muc(lanKham,"Triệu chứng",p.getTinhTrangLamSan());
            var lamSang=themMuc("Chẩn đoán và ghi nhận lâm sàng");
            muc(lamSang,"Chẩn đoán",p.getChanDoan());
            if(!luot.rang().isEmpty())muc(lamSang,"Ghi nhận tình trạng răng",String.join("\n",luot.rang().stream()
                    .map(x->"Răng "+x.rang().soRangFDI()+" · "+chu(x.rang().tinhTrang())
                            +(x.rang().ghiChu()==null||x.rang().ghiChu().isBlank()?"":" · "+x.rang().ghiChu())).toList()));
            var dichVu=themMuc("Dịch vụ đã thực hiện");
            dienDichVu(luot,dichVu);
            var thongTin=themMuc("Ghi chú và thông tin liên quan");
            var buoi=luot.buoi();
            if(buoi!=null&&buoi.theoDoi()!=null&&buoi.theoDoi().ketQua()!=null)
                muc(thongTin,"Kết quả theo dõi",buoi.theoDoi().ketQua().ghiNhan());
            muc(thongTin,"Ghi chú",p.getGhiChu());
            if(luot.dot()!=null){
                muc(thongTin,"Phác đồ điều trị",chu(luot.dot().tenKeHoach())+" · "+chu(luot.dot().tenDot())
                        +(buoi==null?"":" · Buổi "+buoi.thuTu()+" — "+buoi.ten()));
                GiaoDienChung.them(thongTin,nutXemPhacDo(luot));
            }
            if(cacAnh!=null){
                long so=cacAnh.stream().filter(a->a.maPhieu().equals(p.getMaPhieuKham())).count();
                if(so>0){
                    var xem=PhongCachLichHen.nutGon("Xem "+so+" ảnh X-quang",false);
                    xem.addActionListener(e->moAnh(p.getMaPhieuKham(),null));
                    GiaoDienChung.them(thongTin,xem);
                }
            }
            if(donThuocBUS!=null){
                var don=new DonThuocPanel(maPhieu,donThuocBUS,null,true);
                GiaoDienChung.them(chiTietPhieu,don);don.nap(p.getMaPhieuKham(),false);
            }
            if(luot.thanhToan()!=null)muc(thongTin,"Hóa đơn lượt khám",luot.thanhToan().toString());
            if(luot.theoHoaDonPhacDo())muc(thongTin,"Hóa đơn phác đồ",luot.maHoaDonPhacDo()==null
                    ?"Chờ lập hóa đơn":luot.maHoaDonPhacDo()+" · "+luot.taiChinhPhacDo());
        }
        chiTietPhieu.revalidate();chiTietPhieu.repaint();
    }

    private JPanel themMuc(String ten){
        var p=GiaoDienChung.doc();
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,PhongCachLamSang.CHIA),
                BorderFactory.createEmptyBorder(8,0,3,0)));
        GiaoDienChung.them(p,GiaoDienChung.chu(ten,15,true));
        GiaoDienChung.them(chiTietPhieu,p);return p;
    }

    private void dienDichVu(LuotLichSu luot,JPanel dichVu){
        var model=new DefaultTableModel(new Object[]{"Dịch vụ / kết quả","Phạm vi","Giá đã ghi"},0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        for(var d:luot.phieu().getDanhSachDichVu())if(!d.dangChoPhacDo()&&d.isDaThucHien())
            model.addRow(new Object[]{d.getDichVu().getTenDV(),
                    d.getRang().isEmpty()?chu(d.getPhamViHam()):BoChonPhamViRang.dinhDang(d.getRang()),
                    ThoiGian.tien(d.tinhThanhTien())});
        for(var k:luot.ketQua())model.addRow(new Object[]{k.ten()+" · "+k.ketQua(),
                k.rang()>0?"Răng "+k.rang():chu(k.phamVi()),
                k.ketQua()==DonViDieuTri.KetQua.THEO_DOI||k.gia()==null?"—":ThoiGian.tien(k.gia())});
        if(model.getRowCount()==0){
            dichVu.add(PhongCachLamSang.vanBan("Chưa có dịch vụ đã thực hiện được ghi nhận.",13,false));return;
        }
        var bang=PhongCachLamSang.bangChiTiet(model,2,-1);
        bang.getColumnModel().getColumn(0).setPreferredWidth(205);
        bang.getColumnModel().getColumn(1).setPreferredWidth(88);
        bang.getColumnModel().getColumn(2).setPreferredWidth(85);
        var p=new JPanel(new BorderLayout());p.add(bang.getTableHeader(),BorderLayout.NORTH);p.add(bang);
        PhongCachLamSang.themSat(dichVu,p);
    }

    private static void muc(JPanel p,String nhan,String text){
        GiaoDienChung.them(p,GiaoDienChung.chu(nhan,13,true));
        p.add(PhongCachLamSang.vanBan(text==null||text.isBlank()?"Chưa ghi nhận":text,13,false));
        p.add(Box.createVerticalStrut(5));
    }

    private static String chu(String s){return s==null||s.isBlank()?"—":s;}
}
