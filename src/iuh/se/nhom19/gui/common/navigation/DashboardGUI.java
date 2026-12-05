package iuh.se.nhom19.gui.common.navigation;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import iuh.se.nhom19.bus.baocao.DashboardBUS;
import iuh.se.nhom19.bus.baocao.DashboardBUS.*;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;
import iuh.se.nhom19.gui.common.dashboard.BieuDoDoanhThu;
import iuh.se.nhom19.gui.common.dashboard.DashboardKpiCard;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.gui.common.theme.PhongCachLamSang;
import iuh.se.nhom19.gui.common.theme.PhongCachLichHen;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public final class DashboardGUI extends JPanel {
    public enum Dich { LICH, HEN_MOI, TIEP_NHAN, CHO_DAT, THU_NGAN, CHO_LAP, DU_NO, HO_SO, PHAN_CONG,
        CHO_KHAM, LICH_LAM, TIEP_TUC }
    public record Lenh(Dich dich,String maPhieu) {}
    private record Dong(String ma,Object[] giaTri) {}

    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter GIO=DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter NGAY_GIO=DateTimeFormatter.ofPattern("dd/MM · HH:mm");
    private static final int SO_DONG_XEM_TRUOC=7;

    private final PhienDangNhap phien;
    private final TaiKhoan taiKhoan;
    private final ChucVu chucVu;
    private final Callable<DuLieu> nguon;
    private final Consumer<Lenh> dieuHuong;
    private final JPanel noiDung=GiaoDienChung.doc();
    private final JLabel chao=GiaoDienChung.chu(" ",13,false);
    private final JLabel trangThai=GiaoDienChung.chu(" ",12,false);
    private final JButton lamMoi=nut("Làm mới",BieuTuongMenu.LAM_MOI,false);
    private final JScrollPane cuon=PhongCachLichHen.cuonDoc(noiDung);
    private final javax.swing.Timer nhip=new javax.swing.Timer(30000,e->tai());
    private final Map<String,JTable> cacBang=new LinkedHashMap<>();
    private final Map<String,String> dongDaChon=new HashMap<>();
    private final List<HaiCot> capNoiDung=new ArrayList<>();
    private SwingWorker<DuLieu,Void> viecTai;
    private DuLieu dangHien;
    private LocalDateTime lanTaiCuoi;
    private JPanel kpi;
    private int rongKpi;
    private boolean canTaiLai;
    private int lanHien;

    public DashboardGUI(PhienDangNhap phien,Consumer<Lenh> dieuHuong){
        this(phien,new DashboardBUS(phien)::tai,dieuHuong);
    }

    DashboardGUI(PhienDangNhap phien,Callable<DuLieu> nguon,Consumer<Lenh> dieuHuong){
        this.phien=phien;
        this.taiKhoan=phien.getTaiKhoan();
        chucVu=taiKhoan.getNhanVien().getChucVu();
        this.nguon=nguon;
        this.dieuHuong=dieuHuong;
        setLayout(new BorderLayout(0,10));
        setBackground(GiaoDienChung.NEN);
        setBorder(new EmptyBorder(16,20,10,20));

        var dau=new JPanel(new BorderLayout(8,0));
        dau.setOpaque(false);
        var nhan=GiaoDienChung.doc();
        nhan.add(GiaoDienChung.chu(tieuDe(chucVu),24,true));
        chao.setForeground(GiaoDienChung.PHU);
        nhan.add(chao);
        capNhatLoiChao(taiKhoan.getNhanVien().getHoTen(),ThoiGian.homNay().format(NGAY));
        dau.add(nhan);
        var thaoTac=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));
        thaoTac.setOpaque(false);
        thaoTac.add(lamMoi);
        dau.add(thaoTac,BorderLayout.EAST);
        add(dau,BorderLayout.NORTH);
        add(cuon,BorderLayout.CENTER);
        add(trangThai,BorderLayout.SOUTH);
        them(noiDung,trangThaiTrong("Đang tải tổng quan…",BieuTuongMenu.LAM_MOI));
        lamMoi.addActionListener(e->tai());
        addHierarchyListener(e->{
            if((e.getChangeFlags()&java.awt.event.HierarchyEvent.SHOWING_CHANGED)==0)return;
            if(isShowing())batDauTai();else dungTai();
        });
        cuon.getViewport().addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override public void componentResized(java.awt.event.ComponentEvent e){canBoCuc();}
        });
    }

    private static String tieuDe(ChucVu role){
        return switch(role){
            case NHAN_VIEN_QUAN_LY -> "Tổng quan phòng khám";
            case LE_TAN -> "Tổng quan lễ tân";
            case NHA_SI -> "Tổng quan nha sĩ";
            case Y_TA -> "Tổng quan y tá";
        };
    }

    private void batDauTai(){
        if(!dungPhien())return;
        tai();
        if(chucVu!=ChucVu.NHAN_VIEN_QUAN_LY)nhip.start();
    }

    private void dungTai(){
        nhip.stop();
        lanHien++;
        canTaiLai=false;
    }

    private boolean dungPhien(){
        return phien.daDangNhap()&&phien.getTaiKhoan()==taiKhoan&&taiKhoan.getNhanVien().getChucVu()==chucVu;
    }

    private void tai(){
        if(!isShowing()||!dungPhien())return;
        if(viecTai!=null){canTaiLai=true;return;}
        int lan=lanHien;
        lamMoi.setEnabled(false);
        trangThai.setForeground(GiaoDienChung.PHU);
        trangThai.setText("Đang cập nhật…");
        viecTai=new SwingWorker<>(){
            @Override protected DuLieu doInBackground()throws Exception{return nguon.call();}
            @Override protected void done(){
                viecTai=null;
                lamMoi.setEnabled(true);
                if(!isShowing()||!dungPhien())return;
                if(lan==lanHien){
                    try{
                        DuLieu data=get();
                        if(data.role()!=chucVu)throw new SecurityException("Dashboard không thuộc phiên hiện tại.");
                        if(!data.equals(dangHien)){
                            hien(data);
                            dangHien=data;
                        }
                        lanTaiCuoi=ThoiGian.bayGio();
                        trangThai.setText("Cập nhật lúc "+lanTaiCuoi.format(GIO));
                    }catch(InterruptedException e){
                        Thread.currentThread().interrupt();
                    }catch(ExecutionException|RuntimeException e){
                        if(dangHien==null){
                            noiDung.removeAll();
                            them(noiDung,trangThaiTrong("Không tải được tổng quan. Bấm Làm mới để thử lại.",BieuTuongMenu.GIOI_THIEU));
                            noiDung.revalidate();
                            noiDung.repaint();
                        }
                        trangThai.setForeground(GiaoDienChung.DO);
                        trangThai.setText(lanTaiCuoi==null?"Không tải được dữ liệu.":
                                "Chưa cập nhật được · Dữ liệu lần cuối lúc "+lanTaiCuoi.format(GIO));
                    }
                }
                if(canTaiLai||lan!=lanHien){
                    canTaiLai=false;
                    tai();
                }
            }
        };
        viecTai.execute();
    }

    private void capNhatLoiChao(String hoTen,String ngay){
        chao.setText("Xin chào, "+(hoTen==null||hoTen.isBlank()?chucVu:hoTen)+" · "+ngay);
    }

    private void hien(DuLieu d){
        int viTri=cuon.getVerticalScrollBar().getValue();
        nhoBang();
        noiDung.removeAll();
        capNoiDung.clear();
        capNhatLoiChao(d.hoTen(),d.ngay().format(NGAY));
        kpi=new JPanel(new GridLayout(0,4,10,10)){
            @Override public Dimension getMaximumSize(){return new Dimension(Integer.MAX_VALUE,getPreferredSize().height);}
        };
        kpi.setOpaque(false);
        for(var k:d.kpi())kpi.add(DashboardKpiCard.tao(k));
        if(d.noiDung() instanceof YTa y)kpi.add(phongYTa(y.lichLamViec()));
        rongKpi=Arrays.stream(kpi.getComponents()).mapToInt(c->c.getPreferredSize().width).max().orElse(184);
        them(noiDung,kpi);

        switch(d.noiDung()){
            case QuanLy q -> hienQuanLy(q);
            case LeTan l -> hienLeTan(l);
            case NhaSi n -> hienNhaSi(n);
            case YTa y -> hienYTa(y);
        }
        canBoCuc();
        noiDung.revalidate();
        noiDung.repaint();
        SwingUtilities.invokeLater(()->cuon.getVerticalScrollBar().setValue(viTri));
    }

    private JPanel phongYTa(List<Ca> ca){
        var phong=ca.stream().map(Ca::phong).filter(Objects::nonNull).distinct().toList();
        if(phong.isEmpty())return DashboardKpiCard.phong("—","Chưa có phân công","");
        var dang=ca.stream().filter(x->"Đang trong ca".equals(x.trangThai())&&x.phong()!=null).findFirst();
        String giaTri=phong.size()==1?phong.getFirst():phong.size()+" phòng";
        return DashboardKpiCard.phong(giaTri,dang.map(x->x.ten()+" · "+x.phong()).orElse(String.join(", ",phong)),
                dang.map(x->gio(x.batDau(),x.ketThuc())).orElse("Theo lịch hôm nay"));
    }

    private void hienQuanLy(QuanLy d){
        var bieuDo=GiaoDienChung.doc();
        them(bieuDo,new BieuDoDoanhThu(d.doanhThu()));
        if(d.doanhThu().stream().allMatch(x->x.soTien().signum()==0))
            them(bieuDo,trangThaiTrong("Chưa phát sinh doanh thu trong bảy ngày.",BieuTuongMenu.THU_NGAN));
        else bieuDo.add(GiaoDienChung.chu("Hôm nay tính đến thời điểm cập nhật",12,false));
        var phong=GiaoDienChung.doc();
        if(d.phong().isEmpty())them(phong,trangThaiTrong("Chưa có phòng khám.",BieuTuongMenu.PHONG));
        for(var p:d.phong()){
            them(phong,text(p.ma()+" · "+p.ten(),14,true));
            String tinhTrang=p.hoatDong()?(p.dang()>0?p.dang()+" đang khám":p.cacCa().isEmpty()?"Chưa có phân công":"Có phân công")
                    :"Ngừng hoạt động";
            them(phong,text(tinhTrang+" · "+p.cho()+" chờ khám",12,false));
            var theoCa=new LinkedHashMap<String,List<String>>();
            for(var ca:p.cacCa())theoCa.computeIfAbsent(ca.ten(),x->new ArrayList<>()).add(ca.role()+" "+ca.nhanVien());
            theoCa.forEach((ten,nhanSu)->them(phong,text(ten+" · "+String.join(", ",nhanSu),12,false)));
        }
        them(noiDung,cap(section("Doanh thu 7 ngày gần nhất",null,bieuDo),
                section("Tình hình phòng khám",link("Xem phân công",Dich.PHAN_CONG),phong)));
        var nhanSu=d.nhanSu().stream().map(c->new Dong(c.nhanVien()+"|"+c.batDau()+"|"+c.phong(),new Object[]{
            c.nhanVien(),c.role(),c.ten()+" · "+gio(c.batDau(),c.ketThuc()),chu(c.phong())
        })).toList();
        them(noiDung,cap(section("Nhân sự làm việc hôm nay",link("Xem phân công",Dich.PHAN_CONG),
                bang("nhanSu",new String[]{"Nhân viên","Chức vụ","Ca làm việc","Phòng khám"},nhanSu,
                        new int[]{150,105,145,90},"Chưa có phân công hôm nay.",0)),
                section("Cần theo dõi",null,congViec(d.viec(),false))));
    }

    private void hienLeTan(LeTan d){
        var nut=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        nut.setOpaque(false);
        nut.add(action("Đặt lịch mới",BieuTuongMenu.THEM_LICH,Dich.HEN_MOI,true,null));
        nut.add(action("Tiếp nhận",BieuTuongMenu.TIEP_NHAN,Dich.TIEP_NHAN,false,null));
        nut.add(action("Thu ngân",BieuTuongMenu.THU_NGAN,Dich.THU_NGAN,false,null));
        nut.add(action("Hồ sơ bệnh nhân",BieuTuongMenu.CA_NHAN,Dich.HO_SO,false,null));
        them(noiDung,section("Thao tác nhanh",null,nut));
        var rows=d.lich().stream().map(h->new Dong(h.ma(),new Object[]{gio(h.batDau(),h.ketThuc()),h.khach(),
                h.sdt(),h.nhaSi(),chu(h.phong()),h.trangThai()})).toList();
        them(noiDung,cap(section("Lịch hẹn hôm nay",link("Xem tất cả",Dich.LICH),
                bang("lich",new String[]{"Giờ hẹn","Khách hàng","SĐT","Nha sĩ","Phòng","Trạng thái"},rows,
                        new int[]{102,145,108,128,61,128},"Hôm nay chưa có lịch hẹn.",1)),
                section("Công việc cần xử lý",null,congViec(d.viec(),true))));
    }

    private void hienNhaSi(NhaSi d){
        them(noiDung,section("Ca khám đang thực hiện",
                d.dangKham().isEmpty()?link("Danh sách chờ",Dich.CHO_KHAM):null,
                cacLuot(d.dangKham(),"Chưa có ca khám đang thực hiện.",true,false)));
        them(noiDung,cap(section("Bệnh nhân chờ khám",link("Xem danh sách",Dich.CHO_KHAM),bangCho(d.choKham(),false)),
                section("Lịch làm việc hôm nay",link("Xem lịch",Dich.LICH_LAM),cacCa(d.lichLamViec()))));
        var sapToi=d.sapToi().stream().map(h->new Dong(h.ma(),new Object[]{h.luc().format(NGAY_GIO),h.benhNhan(),chu(h.lyDo()),chu(h.phong())})).toList();
        them(noiDung,section("Lịch hẹn sắp tới",null,bang("sapToi",new String[]{"Ngày giờ","Bệnh nhân","Nội dung khám","Phòng"},
                sapToi,new int[]{105,155,225,85},"Chưa có lịch hẹn sắp tới.",1)));
    }

    private void hienYTa(YTa d){
        them(noiDung,cap(section("Đang khám",null,cacLuot(d.dangKham(),"Chưa có ca đang khám trong phạm vi phân công.",false,false)),
                section("Bệnh nhân chờ tiếp theo",null,cacLuot(d.tiepTheo(),"Chưa có bệnh nhân chờ khám.",false,true))));
        them(noiDung,cap(section("Danh sách chờ khám",link("Xem tất cả",Dich.CHO_KHAM),bangCho(d.choKham(),true)),
                section("Lịch làm việc của tôi",link("Xem lịch",Dich.LICH_LAM),cacCa(d.lichLamViec()))));
    }

    private JPanel bangCho(List<Luot> ds,boolean yTa){
        var rows=ds.stream().map(p->new Dong(p.ma(),new Object[]{stt(p),p.benhNhan(),yTa?p.nhaSi():chu(p.lyDo()),
                p.phong(),p.trangThai()})).toList();
        return bang("choKham",new String[]{"STT","Bệnh nhân",yTa?"Nha sĩ":"Lý do khám","Phòng","Trạng thái"},
                rows,new int[]{48,155,168,61,112},"Chưa có bệnh nhân chờ khám.",0,1);
    }

    private JPanel cacCa(List<Ca> ds){
        var p=GiaoDienChung.doc();
        if(ds.isEmpty())them(p,trangThaiTrong("Bạn chưa có lịch làm việc hôm nay.",BieuTuongMenu.LICH));
        for(var c:ds){
            them(p,text(c.ten()+" · "+gio(c.batDau(),c.ketThuc()),14,true));
            them(p,text(chu(c.phong())+" · "+c.trangThai(),12,false));
            if(!c.nhaSiCungCa().isEmpty())them(p,text(String.join(", ",c.nhaSiCungCa()),12,false));
        }
        return p;
    }

    private JPanel cacLuot(List<Luot> ds,String trong,boolean tiepTuc,boolean cho){
        var p=GiaoDienChung.doc();
        if(ds.isEmpty())them(p,trangThaiTrong(trong,cho?BieuTuongMenu.CA:BieuTuongMenu.KHAM));
        for(var luot:ds){
            var row=new JPanel(new BorderLayout(10,0));
            row.setOpaque(false);
            var stt=GiaoDienChung.chu(stt(luot),28,true);
            stt.setOpaque(true);
            stt.setBorder(new EmptyBorder(4,9,4,9));
            stt.setBackground(Color.decode(cho?"#FEF3C7":"#EAF5F6"));
            stt.setForeground(cho?Color.decode("#946200"):GiaoDienChung.CHU_DAO);
            row.add(stt,BorderLayout.WEST);
            var moTa=GiaoDienChung.doc();
            moTa.add(text(luot.benhNhan(),15,true));
            String gom=tiepTuc?(luot.tuoi()==null?"":luot.tuoi()+" tuổi · ")+chu(luot.lyDo()):luot.nhaSi();
            moTa.add(text(chu(luot.phong())+" · "+gom,12,false));
            moTa.add(text(luot.trangThai().toString(),12,false));
            row.add(moTa);
            if(tiepTuc){
                var nut=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));
                nut.setOpaque(false);
                nut.add(action("Tiếp tục khám",BieuTuongMenu.KHAM,Dich.TIEP_TUC,true,luot.ma()));
                row.add(nut,BorderLayout.EAST);
            }
            them(p,row);
        }
        return p;
    }

    private JPanel congViec(CongViec d,boolean mo){
        var p=GiaoDienChung.doc();
        them(p,viec("Chờ đặt lịch",d.choDatLich(),BieuTuongMenu.CA,Dich.CHO_DAT,mo));
        them(p,viec("Chờ lập hóa đơn",d.choLapHoaDon(),BieuTuongMenu.DICH_VU,Dich.CHO_LAP,mo));
        them(p,viec("Hóa đơn còn dư nợ",d.hoaDonConDuNo(),BieuTuongMenu.THU_NGAN,Dich.DU_NO,mo));
        return p;
    }

    private JComponent viec(String ten,long so,Icon icon,Dich dich,boolean mo){
        if(mo){
            var nut=action(ten+" · "+so,icon,dich,false,null);
            nut.setHorizontalAlignment(SwingConstants.LEFT);
            nut.setMaximumSize(new Dimension(Integer.MAX_VALUE,nut.getPreferredSize().height));
            return nut;
        }
        var r=new JPanel(new BorderLayout(8,0));
        r.setOpaque(false);
        var tenViec=GiaoDienChung.chu(ten,13,false);
        tenViec.setIcon(icon);
        r.add(tenViec);
        r.add(GiaoDienChung.chu(Long.toString(so),16,true),BorderLayout.EAST);
        return r;
    }

    private JPanel bang(String ma,String[] cot,List<Dong> rows,int[] widths,String trong,int... dam){
        if(rows.isEmpty())return trangThaiTrong(trong,BieuTuongMenu.DANH_SACH);
        var hien=rows.stream().limit(SO_DONG_XEM_TRUOC).toList();
        var m=new DefaultTableModel(cot,0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        for(Dong row:hien)m.addRow(row.giaTri());
        var t=new JTable(m);
        PhongCachLichHen.bang(t,false);
        t.setRowHeight(50);
        t.getTableHeader().setPreferredSize(new Dimension(0,36));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable bang,Object v,boolean s,boolean f,int r,int c){
                super.getTableCellRendererComponent(bang,v,s,false,r,c);
                String ten=bang.getColumnName(c);
                setBorder(new EmptyBorder(5,8,5,8));
                setHorizontalAlignment("Phòng".equals(ten)||"STT".equals(ten)?CENTER:LEFT);
                setFont(bang.getFont().deriveFont(Arrays.stream(dam).anyMatch(x->x==c)?Font.BOLD:Font.PLAIN));
                setToolTipText(Objects.toString(v,null));
                setText(PhongCachLamSang.html(chu(Objects.toString(v,null))));
                return this;
            }
        });
        var header=t.getTableHeader();
        for(int i=0;i<widths.length;i++){
            var column=t.getColumnModel().getColumn(i);
            var label=header.getDefaultRenderer().getTableCellRendererComponent(t,cot[i],false,false,-1,i);
            int minimum=label.getPreferredSize().width;
            column.setMinWidth(minimum);
            column.setPreferredWidth(Math.max(minimum,widths[i]));
        }
        PhongCachLichHen.canChieuCaoDong(t,Arrays.stream(cot).filter(c->!"Trạng thái".equals(c)).toArray(String[]::new));
        var cap=new JPanel(new BorderLayout());
        cap.setOpaque(false);
        cap.add(t.getTableHeader(),BorderLayout.NORTH);
        cap.add(t);
        if(rows.size()>hien.size())cap.add(GiaoDienChung.chu("Hiển thị "+hien.size()+"/"+rows.size()+" · Xem danh sách đầy đủ",12,false),
                BorderLayout.SOUTH);
        t.putClientProperty("ids",hien.stream().map(Dong::ma).toList());
        cacBang.put(ma,t);
        int chon=hien.stream().map(Dong::ma).toList().indexOf(dongDaChon.getOrDefault(ma,""));
        if(chon>=0)t.setRowSelectionInterval(chon,chon);
        return cap;
    }

    private void nhoBang(){
        cacBang.forEach((ma,bang)->{
            int i=bang.getSelectedRow();
            if(i>=0)dongDaChon.put(ma,(String)((List<?>)bang.getClientProperty("ids")).get(i));
            else dongDaChon.remove(ma);
        });
        cacBang.clear();
    }

    private HaiCot cap(JPanel trai,JPanel phai){
        var c=new HaiCot(trai,phai);
        capNoiDung.add(c);
        return c;
    }

    private void canBoCuc(){
        int w=cuon.getViewport().getWidth();
        if(w<=0)return;
        if(kpi!=null){
            int cols=Math.max(1,Math.min(kpi.getComponentCount(),(w+10)/(rongKpi+10)));
            if(cols==4&&kpi.getComponentCount()==5)cols=3;
            var layout=(GridLayout)kpi.getLayout();
            if(layout.getColumns()!=cols){layout.setColumns(cols);kpi.revalidate();}
        }
        for(var p:capNoiDung)p.xep(w<920);
    }

    private static final class HaiCot extends JPanel {
        private final JPanel trai,phai;
        private Boolean doc;
        HaiCot(JPanel trai,JPanel phai){
            super(new GridBagLayout());
            this.trai=boQuaRongUuTien(trai);
            this.phai=boQuaRongUuTien(phai);
            setOpaque(false);
            xep(false);
        }
        private static JPanel boQuaRongUuTien(JPanel card){
            var p=new JPanel(new BorderLayout()){
                @Override public Dimension getPreferredSize(){return new Dimension(0,super.getPreferredSize().height);}
                @Override public Dimension getMinimumSize(){return new Dimension(0,super.getMinimumSize().height);}
            };
            p.setOpaque(false);
            p.add(card);
            return p;
        }
        void xep(boolean xepDoc){
            if(Objects.equals(doc,xepDoc))return;
            doc=xepDoc;
            removeAll();
            var c=new GridBagConstraints();
            c.gridx=0;c.gridy=0;c.weightx=xepDoc?1:.67;
            c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.NORTH;
            add(trai,c);
            c.gridx=xepDoc?0:1;c.gridy=xepDoc?1:0;c.weightx=xepDoc?1:.33;
            c.insets=xepDoc?new Insets(10,0,0,0):new Insets(0,12,0,0);
            add(phai,c);
            revalidate();
        }
        @Override public Dimension getMaximumSize(){return new Dimension(Integer.MAX_VALUE,getPreferredSize().height);}
    }

    private static JPanel section(String ten,JButton button,JComponent noi){
        var card=PhongCachLichHen.card();
        card.setBorder(new EmptyBorder(12,14,12,14));
        var dau=new JPanel(new BorderLayout(8,0));
        dau.setOpaque(false);
        dau.add(text(ten,16,true));
        if(button!=null)dau.add(button,BorderLayout.EAST);
        card.add(dau,BorderLayout.NORTH);
        card.add(noi);
        return card;
    }

    private static JPanel trangThaiTrong(String chu,Icon icon){
        var p=new JPanel(new BorderLayout(8,0));
        p.setOpaque(false);
        var l=text(chu,13,false);
        l.setForeground(GiaoDienChung.PHU);
        l.setIcon(icon);
        p.add(l);
        return p;
    }

    private JButton link(String ten,Dich dich){return action(ten,BieuTuongMenu.MUI_TEN_PHAI,dich,false,null);}

    private JButton action(String ten,Icon icon,Dich dich,boolean primary,String maPhieu){
        var b=nut(ten,icon,primary);
        b.addActionListener(e->{if(dungPhien())dieuHuong.accept(new Lenh(dich,maPhieu));});
        return b;
    }

    private static JButton nut(String ten,Icon icon,boolean primary){
        var b=GiaoDienChung.nut(ten,primary);
        b.setIcon(icon);
        var s=b.getPreferredSize();
        b.setPreferredSize(new Dimension(s.width,34));
        return b;
    }

    private static void them(JPanel p,JComponent muc){
        muc.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(muc);
        p.add(Box.createVerticalStrut(9));
    }

    private static JLabel text(String chu,int co,boolean dam){return PhongCachLamSang.vanBan(chu,co,dam);}
    private static String chu(String s){return s==null||s.isBlank()?"—":s;}
    private static String stt(Luot l){return String.format(Locale.ROOT,"%03d",l.stt());}
    private static String gio(java.time.LocalTime a,java.time.LocalTime b){return a.format(GIO)+"–"+b.format(GIO);}
}
