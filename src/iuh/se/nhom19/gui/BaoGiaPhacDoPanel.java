package iuh.se.nhom19.gui;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.bus.KeHoachDieuTriBUS;
import iuh.se.nhom19.entity.enums.NhomRang;
import iuh.se.nhom19.utils.*;

final class BaoGiaPhacDoPanel extends JPanel {
    private static final String[] BUOC={"Thông tin chung","Đợt & buổi điều trị","Kiểm tra và xác nhận"};
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final KeHoachDieuTri cu;
    private final List<DichVu> danhMuc;
    private final List<TinhTrangRang> ghiNhan;
    private final boolean phatSinh;
    private final boolean chinhSuaDaXacNhan;
    private boolean choSuaDichVuDaChot;
    private Set<String> dongDuocSua=Set.of();
    private SoDuKeHoach soDuDaChot;
    private final List<KeHoachDieuTriBUS.DichVuChinhSua> doiDichVu=new ArrayList<>();
    private final String benhNhan,maPhieu,nhaSi;
    private final LocalDate ngayKham;
    private final List<DotEditor> cacDot=new ArrayList<>();
    private final JTextField ten=new JTextField(),chanDoan=new JTextField();
    private final JTextArea mucTieu=new JTextArea(3,30);
    private final JRadioButton hienTai=new JRadioButton("Bắt đầu trong lần khám hiện tại"),
            lanSau=new JRadioButton("Bắt đầu vào lần khám tiếp theo");
    private final JPanel cards=new JPanel(new CardLayout()), vungDot=new JPanel(new BorderLayout(15,0)),
            danhSachDot=GiaoDienChung.doc(), chiTietDot=GiaoDienChung.doc(),tongHop=GiaoDienChung.doc();
    private final JButton themDot=PhongCachLichHen.nut("+ Thêm đợt",false);
    private final JLabel[] tienTrinh=new JLabel[3];
    private final JLabel bao=GiaoDienChung.chu(" ",13,false), thongKe=GiaoDienChung.chu(" ",13,false),
            baoGia=GiaoDienChung.chu(" ",17,true),loiThongTin=GiaoDienChung.chu(" ",13,false);
    private final JButton huy=PhongCachLichHen.nut("Hủy",false), quayLai=PhongCachLichHen.nut("Quay lại",false),
            nhap=PhongCachLichHen.nut("Lưu nháp",false), tiep=PhongCachLichHen.nut("Tiếp theo",true),
            gui=PhongCachLichHen.nut("Xác nhận phác đồ",true);
    private DotEditor dotDangMo;
    private int buoc;
    private boolean dangKhoiTao=true,dangDatTen,tenThuCong,daSua;
    private Consumer<Boolean> khiLuu;
    private Runnable khiDong;
    private List<ChiTietPhieuKham> giaNguon=List.of();
    private DongBaoGiaDieuTri phamViNguon;
    private final JLabel nhanDichVuNguon=GiaoDienChung.chu(" ",13,false);

    BaoGiaPhacDoPanel(KeHoachDieuTri cu,List<DichVu> danhMuc,List<TinhTrangRang> ghiNhan,
                      String nhaSi,boolean phatSinh,String benhNhan,String maPhieu,LocalDate ngayKham,String chanDoanHienTai){
        this.cu=cu;this.danhMuc=danhMuc;this.ghiNhan=ghiNhan;this.nhaSi=nhaSi;this.phatSinh=phatSinh;
        chinhSuaDaXacNhan=cu!=null&&!phatSinh&&cu.getTrangThai()==iuh.se.nhom19.entity.enums.TrangThaiKeHoach.DANG_THUC_HIEN;
        this.benhNhan=benhNhan;this.maPhieu=maPhieu;this.ngayKham=ngayKham;
        setLayout(new BorderLayout(0,12));setBackground(GiaoDienChung.NEN);
        setBorder(BorderFactory.createEmptyBorder(16,20,14,20));
        bao.setForeground(GiaoDienChung.DO);
        loiThongTin.setForeground(GiaoDienChung.DO);loiThongTin.setVisible(false);
        var bat=new ButtonGroup();bat.add(hienTai);bat.add(lanSau);lanSau.setSelected(true);
        mucTieu.setLineWrap(true);mucTieu.setWrapStyleWord(true);
        if(cu!=null&&!phatSinh){
            ten.setText(cu.getTen());tenThuCong=true;
            mucTieu.setText(cu.getMucTieu());
            hienTai.setSelected(cu.getCacDot().stream().flatMap(d->d.getCacBuoi().stream()).anyMatch(BuoiDieuTri::ganPhieuKhoiTao));
            if(!hienTai.isSelected())lanSau.setSelected(true);
            for(var d:cu.getCacDot())cacDot.add(new DotEditor(d));
        }
        chanDoan.setText(cu!=null&&!phatSinh&&!Objects.toString(cu.getChanDoanLienQuan(),"").isBlank()
                ?cu.getChanDoanLienQuan():chanDoanHienTai);
        if(cacDot.isEmpty())cacDot.add(new DotEditor(null));
        dotDangMo=cacDot.getFirst();

        var dau=GiaoDienChung.doc();
        GiaoDienChung.them(dau,GiaoDienChung.chu(chinhSuaDaXacNhan?"Chỉnh sửa phác đồ":phatSinh?"Bổ sung phạm vi điều trị":
                cu==null?"Tạo phác đồ điều trị":"Chỉnh sửa bản nháp phác đồ",24,true));
        GiaoDienChung.them(dau,GiaoDienChung.chu(benhNhan+" · Phiếu "+maPhieu,14,false));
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
        var dot=new JPanel(new BorderLayout(0,8));dot.setOpaque(false);
        var dauDot=GiaoDienChung.doc();
        themDot.addActionListener(e->{dotDangMo=new DotEditor(null);cacDot.add(dotDangMo);dienDot();daDoi();});
        if(chinhSuaDaXacNhan){
            GiaoDienChung.them(dauDot,nhanDai("Chọn buổi tương lai để điều chỉnh. Phiếu đã khám và khoản đã lập được giữ lại."));
            nhap.setVisible(false);
            gui.setText("Lưu chỉnh sửa");
        }
        nhanDichVuNguon.setVisible(false);
        var cotTrai=the("Các đợt điều trị",danhSachDot);
        cotTrai.setPreferredSize(new Dimension(232,0));
        var cotPhai=PhongCachLichHen.card();
        cotPhai.add(chiTietDot,BorderLayout.CENTER);
        vungDot.setOpaque(false);vungDot.add(cotTrai,BorderLayout.WEST);vungDot.add(cotPhai,BorderLayout.CENTER);
        if(chinhSuaDaXacNhan)dot.add(dauDot,BorderLayout.NORTH);
        dot.add(cuon(vungDot),BorderLayout.CENTER);
        cards.add(dot,"1");cards.add(cuon(tongHop),"2");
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
        TimSDTGUI.khiNhap(chanDoan,this::daDoi);
        mucTieu.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){daDoi();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){daDoi();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){daDoi();}
        });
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
            GiaoDienChung.them(p,PhongCachLichHen.oNhap("Chẩn đoán liên quan",chanDoan));
            p.add(loiThongTin);
        }
        var tieuDeMucTieu=GiaoDienChung.chu("Mục tiêu điều trị hoặc ghi chú",13,false);
        tieuDeMucTieu.setLabelFor(mucTieu);p.add(tieuDeMucTieu);
        var vungNhap=new JScrollPane(mucTieu);vungNhap.setMaximumSize(new Dimension(Integer.MAX_VALUE,86));
        GiaoDienChung.them(p,vungNhap);
        if(!phatSinh&&!chinhSuaDaXacNhan){
            GiaoDienChung.them(p,GiaoDienChung.chu("Thời điểm bắt đầu điều trị",15,true));
            var nhac=GiaoDienChung.chu("Buổi đầu có thể nhập ngày dự kiến.",13,false);
            nhac.setText(hienTai.isSelected()?"Buổi đầu dùng phiếu khám hiện tại.":"Buổi đầu có thể nhập ngày dự kiến.");
            hienTai.addActionListener(e->{nhac.setText("Buổi đầu dùng phiếu khám hiện tại.");capNhatPhieuHienTai();daDoi();});
            lanSau.addActionListener(e->{nhac.setText("Buổi đầu có thể nhập ngày dự kiến.");capNhatPhieuHienTai();daDoi();});
            GiaoDienChung.them(p,hienTai);GiaoDienChung.them(p,lanSau);
            GiaoDienChung.them(p,nhac);
        }
        return the("Thông tin chung",p);
    }

    void khiLuu(Consumer<Boolean> ghi,Runnable dong){khiLuu=ghi;khiDong=dong;}

    void dienTuDichVu(DongBaoGiaDieuTri dong,String ghiChu,boolean daLam,List<ChiTietPhieuKham> nguon){
        giaNguon=List.copyOf(nguon);
        phamViNguon=dong;
        GiaoDienChung.dienThongTin(nhanDichVuNguon,"Dịch vụ nguồn · "+dong.ten()
                +(dong.hienThiPhamVi()==null?"":" · "+dong.hienThiPhamVi())+" · "+hienTien(dong.thanhTien()));
        nhanDichVuNguon.setVisible(true);
        dangKhoiTao=true;
        try{
            var dot=cacDot.getFirst();
            dot.dong.add(dong.giuGiaDaGhi(giaNguon));
            dot.tenDot.setText(dong.ten());
            mucTieu.setText(ghiChu);
            if(daLam)hienTai.setSelected(true);
            dot.dienDong();dienDot();
            dot.buoi.dienDichVuNguon(dong);
        }finally{dangKhoiTao=false;}
        capNhatFooter();
    }

    void napGiaNguon(List<ChiTietPhieuKham> nguon){
        if(nguon.isEmpty())return;
        giaNguon=List.copyOf(nguon);
        for(var dot:cacDot){
            dot.dong.replaceAll(dong->dong.giuGiaDaGhi(giaNguon));
            dot.dienDong();
        }
        capNhatFooter();
    }
    JLabel thongBao(){return bao;}

    void choCapNhatDichVu(Set<String> duocSua,SoDuKeHoach soDu,boolean theoDichVu){
        if(!chinhSuaDaXacNhan||!theoDichVu)return;
        choSuaDichVuDaChot=true;dongDuocSua=duocSua;soDuDaChot=soDu;
        for(var d:cacDot)if(d.cu!=null){
            d.dauBaoGia.setVisible(false);d.bang.setVisible(false);
            d.buoi.dienDichVuTungBuoi(d::dichVuTungBuoi);
        }
        dienDot();
    }

    List<KeHoachDieuTriBUS.DichVuChinhSua> thayDoiDichVu(){return List.copyOf(doiDichVu);}

    private DongBaoGiaDieuTri dongCu(KeHoachDieuTriBUS.DichVuChinhSua doi){
        return cu.getCacDot().stream().filter(d->d.getCacBuoi().stream().anyMatch(b->doi.maBuoi().equals(b.maBuoi())))
                .flatMap(d->d.getBaoGia().stream()).filter(r->r.maDV().equals(doi.maDVCu())).findFirst().orElse(null);
    }

    private BigDecimal chenhlechGia(){
        var chenhlech=tongTien(cacDot.stream().filter(d->d.cu==null).flatMap(d->d.dong.stream()).toList());
        if(chenhlech==null)return null;
        for(var doi:doiDichVu){
            var cu=dongCu(doi);
            if(cu!=null)chenhlech=chenhlech.subtract(cu.thanhTien());
            if(doi.dong()!=null){
                if(doi.dong().thanhTien()==null)return null;
                chenhlech=chenhlech.add(doi.dong().thanhTien());
            }
        }
        return chenhlech;
    }

    private JPanel thongTinDieuChinh(){
        var tao=GiaoDienChung.luoiThongTin(160);
        var truoc=cu.getChiPhiDuKien();
        var chenhlech=chenhlechGia();
        var sau=truoc==null||chenhlech==null?null:truoc.add(chenhlech);
        var daThu=soDuDaChot==null?null:soDuDaChot.daThu();
        GiaoDienChung.dongThongTin(tao,"Tổng trước chỉnh sửa",hienTien(truoc));
        GiaoDienChung.dongThongTin(tao,"Điều chỉnh",chenhlech==null?"Chưa xác định":
                (chenhlech.signum()>0?"+":chenhlech.signum()<0?"−":"")+hienTien(chenhlech.abs()));
        GiaoDienChung.dongThongTin(tao,"Tổng sau chỉnh sửa",hienTien(sau));
        GiaoDienChung.dongThongTin(tao,"Đã thanh toán",hienTien(daThu));
        GiaoDienChung.dongThongTin(tao,"Còn phải trả",sau==null||daThu==null?"Chưa xác định":hienTien(sau.subtract(daThu)));
        for(var doi:doiDichVu){
            var cu=dongCu(doi);
            if(cu!=null)GiaoDienChung.dongThongTin(tao,"Phạm vi trước",cu.ten()+" · "+Objects.toString(cu.hienThiPhamVi(),cu.donVi()));
            if(doi.dong()!=null)GiaoDienChung.dongThongTin(tao,cu==null?"Thêm dịch vụ":"Phạm vi sau",
                    doi.dong().ten()+" · "+Objects.toString(doi.dong().hienThiPhamVi(),doi.dong().donVi()));
        }
        return tao;
    }

    boolean xacNhanBoSung(KeHoachDieuTri input){
        if(chinhSuaDaXacNhan&&(!doiDichVu.isEmpty()||cacDot.stream().anyMatch(d->d.cu==null))){
            var chenhlech=chenhlechGia();
            if(chenhlech==null)throw new IllegalArgumentException("Kiểm tra đơn giá các dịch vụ trước khi lưu.");
            if(soDuDaChot!=null&&cu.getChiPhiDuKien().add(chenhlech).compareTo(soDuDaChot.daThu())<0)
                throw new IllegalArgumentException("Tổng sau chỉnh sửa thấp hơn số tiền đã thanh toán.");
            return JOptionPane.showOptionDialog(this,thongTinDieuChinh(),"Xác nhận thay đổi chi phí",
                    JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,
                    new String[]{"Xác nhận thay đổi","Quay lại"},"Quay lại")==0;
        }
        if(!phatSinh)return true;
        var tien=tongTien(input.getCacDot().stream().flatMap(d->d.getBaoGia().stream()).toList());
        return PhacDoPanel.xacNhanDieuChinh(this,cu,tien);
    }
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
        huy.setVisible(i==0);quayLai.setVisible(i>0);tiep.setVisible(i<2);gui.setVisible(i==2);
        nhap.setVisible(!chinhSuaDaXacNhan&&(!phatSinh||i==2));
        capNhatFooter();
    }

    private void kiemTraThongTin(){
        if(phatSinh)return;
        if(ten.getText().strip().length()>200)throw loiChung(ten,"Tên phác đồ tối đa 200 ký tự.");
        if(chanDoan.getText().length()>2000||mucTieu.getText().length()>2000)
            throw loiChung(chanDoan.getText().length()>2000?chanDoan:mucTieu,"Chẩn đoán và mục tiêu tối đa 2.000 ký tự mỗi mục.");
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
        }
        k.setMucTieu(mucTieu.getText().strip());
        var ds=new ArrayList<DotDieuTri>();
        for(var ph:cacDot){
            int stt=ds.size()+1;
            if(ph.dichVu.getSelectedItem()!=null)
                throw new IllegalArgumentException("Đợt "+stt+": thêm hoặc bỏ lựa chọn dịch vụ đang nhập.");
            if(ph.dong.isEmpty())throw new IllegalArgumentException("Đợt "+stt+" cần ít nhất một dịch vụ.");
            var d=ph.cu==null?new DotDieuTri():new DotDieuTri(ph.cu);
            d.setTen(ph.tenDot.getText().strip());d.setNoiDung(ph.noiDung.getText().strip());
            d.setBaoGia(ph.dong);d.setCacBuoi(ph.buoi.doc());d.setSoBuoiDuKien(d.getCacBuoi().size());
            ds.add(d);
        }
        if(phamViNguon!=null&&!phamViNguon.rang().isEmpty()){
            var daChia=ds.stream().flatMap(d->d.getBaoGia().stream()).filter(r->r.maDV().equals(phamViNguon.maDV()))
                    .flatMap(r->r.rang().stream()).collect(java.util.stream.Collectors.toSet());
            var con=new TreeSet<>(phamViNguon.rang());con.removeAll(daChia);
            if(!con.isEmpty())throw new IllegalArgumentException("Chưa phân bổ răng "+con+" của dịch vụ ban đầu.");
        }
        k.setCacDot(ds);
        if(!phatSinh&&!chinhSuaDaXacNhan){
            var cacNgay=ds.stream().flatMap(d->d.getCacBuoi().stream()).map(BuoiDieuTri::tuNgay)
                    .filter(Objects::nonNull).sorted().toList();
            k.setBatDau(hienTai.isSelected()?ThoiGian.homNay():cacNgay.isEmpty()?null:cacNgay.getFirst());
            k.setKetThuc(cacNgay.size()>1?cacNgay.getLast():null);
        }
        return k;
    }

    private void dienTongHop(KeHoachDieuTri k){
        tongHop.removeAll();
        var tt=GiaoDienChung.doc();
        String ten=Objects.toString(k.getTen(),"");
        GiaoDienChung.them(tt,GiaoDienChung.chu(ten.isBlank()?"Phác đồ điều trị":ten,19,true));
        var thongTin=GiaoDienChung.luoiThongTin(126);
        var thoiGian=GiaoDienChung.luoiThongTin(108);
        GiaoDienChung.dongThongTin(thongTin,"Bệnh nhân",benhNhan);
        GiaoDienChung.dongThongTin(thongTin,"Nha sĩ phụ trách",nhaSi);
        if(!phatSinh){
            GiaoDienChung.dongThongTin(thongTin,"Chẩn đoán",k.getChanDoanLienQuan());
            if(k.getMucTieu()!=null&&!k.getMucTieu().isBlank())GiaoDienChung.dongThongTin(thongTin,"Mục tiêu",k.getMucTieu());
            GiaoDienChung.dongThongTin(thoiGian,"Bắt đầu",hienTai.isSelected()?"Trong lần khám hiện tại":"Vào lần khám tiếp theo");
        }
        String gia=coThieuGia()?"Chưa xác định đủ giá. Có thể lưu nháp."
                :coNgoaiLe()?"Lưu nháp để Quản lý duyệt giá ngoại lệ. Nha sĩ xác nhận sau khi giá được duyệt."
                :"Thu theo dịch vụ đã hoàn thành sau khi nha sĩ chốt phiếu khám.";
        long seChuyen=k.getCacDot().stream().flatMap(d->d.getCacBuoi().stream())
                .filter(b->!b.ganPhieuKhoiTao()&&b.tuNgay()!=null).count();
        GiaoDienChung.dongThongTin(thoiGian,"Lịch dự kiến",seChuyen==0?"Có thể bổ sung ngày dự kiến sau."
                :seChuyen+" buổi có ngày dự kiến sẽ chuyển lễ tân sau khi xác nhận.");
        GiaoDienChung.dongThongTin(thoiGian,"Khoản thu",gia);
        var tongQuan=new JPanel(new GridLayout(1,2,12,0));tongQuan.setOpaque(false);
        tongQuan.add(thongTin);tongQuan.add(thoiGian);
        GiaoDienChung.them(tt,tongQuan);
        if(!chinhSuaDaXacNhan&&coBuoiChuaDu())GiaoDienChung.them(tt,nhanDai(
                "Cần chọn nội dung từng buổi và phân bổ đầy đủ dịch vụ. Có thể lưu nháp."));
        GiaoDienChung.them(tongHop,the("Thông tin phác đồ",tt));
        if(chinhSuaDaXacNhan&&choSuaDichVuDaChot)GiaoDienChung.them(tongHop,the("Điều chỉnh chi phí",thongTinDieuChinh()));
        int i=0;
        for(var d:k.getCacDot()){
            var dichVu=GiaoDienChung.doc();
            var giaTheoDot=GiaoDienChung.luoiThongTin(130);
            for(var dv:d.getBaoGia()){
                GiaoDienChung.them(dichVu,GiaoDienChung.chu(dv.ten(),14,true));
                var dong=GiaoDienChung.luoiThongTin(130);
                GiaoDienChung.dongThongTin(dong,"Răng / phạm vi",Objects.toString(dv.hienThiPhamVi(),"—"));
                GiaoDienChung.dongThongTin(dong,"Số lượng",dv.soLuong()+" "+dv.donVi());
                if(dv.giaRang().values().stream().distinct().count()>1)GiaoDienChung.dongThongTin(dong,"Giá theo răng",
                        String.join(" · ",dv.rang().stream().sorted().map(n->n+": "+hienTien(dv.giaRang().get(n))).toList()));
                GiaoDienChung.dongThongTin(dong,"Thành tiền",hienTien(dv.thanhTien()));
                GiaoDienChung.them(dichVu,dong);
            }
            GiaoDienChung.dongThongTin(giaTheoDot,"Giá trị đợt",hienTien(tongTien(d.getBaoGia())));
            GiaoDienChung.them(dichVu,giaTheoDot);
            var lich=GiaoDienChung.doc();
            int thuTuBuoi=0;
            for(var b:d.getCacBuoi()){
                var buoi=GiaoDienChung.luoiThongTin(82);
                String nhanBuoi="Buổi "+(++thuTuBuoi);
                GiaoDienChung.them(lich,GiaoDienChung.chu(nhanBuoi+(nhanBuoi.equals(b.ten())?"":" · "+b.ten()),14,true));
                String phut=b.dichVu().isEmpty()&&b.theoDoi()==null?"Chưa có thời lượng":b.thoiLuong()+" phút";
                GiaoDienChung.dongThongTin(buoi,"Lịch",b.tenLoai()+" · "+phut+" · "+
                        (b.ganPhieuKhoiTao()?"Phiếu hiện tại "+maPhieu:ngay(b.tuNgay())));
                if(!b.dichVu().isEmpty())GiaoDienChung.dongThongTin(buoi,"Thực hiện",String.join(", ",
                        d.getBaoGia().stream().filter(r->b.dichVu().contains(r.maDV())).map(DongBaoGiaDieuTri::ten).toList()));
                if(b.theoDoi()!=null)GiaoDienChung.dongThongTin(buoi,"Theo dõi",b.theoDoi().noiDung()+" "+
                        String.join(", ",b.theoDoi().thamChieu().stream().map(BuoiDieuTri.ThamChieu::hienThi).toList()));
                GiaoDienChung.them(lich,buoi);
            }
            var p=new JPanel(new GridLayout(1,2,12,0));
            p.setOpaque(false);
            p.add(the("Dịch vụ và chi phí",dichVu));
            p.add(the("Kế hoạch các buổi",lich));
            GiaoDienChung.them(tongHop,the("Đợt "+(++i)+" — "+noiDung(d.getTen()),p));
        }
    }

    private void dienDot(){
        danhSachDot.removeAll();chiTietDot.removeAll();
        for(int i=0;i<cacDot.size();i++){
            var ph=cacDot.get(i);
            int viTri=i;
            if(ph.tieuDe.getActionListeners().length>0)ph.tieuDe.removeActionListener(ph.tieuDe.getActionListeners()[0]);
            ph.tieuDe.addActionListener(e->{dotDangMo=ph;dienDot();});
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
            GiaoDienChung.them(danhSachDot,cacDot.size()>1?canh(ph.tieuDe,thaoTac):ph.tieuDe);
            if(ph==dotDangMo){
                GiaoDienChung.them(chiTietDot,GiaoDienChung.chu("Đợt "+(i+1)+" · Thông tin điều trị",17,true));
                if(nhanDichVuNguon.isVisible())GiaoDienChung.them(chiTietDot,nhanDichVuNguon);
                GiaoDienChung.them(chiTietDot,ph.noi);
            }
        }
        if((!chinhSuaDaXacNhan||choSuaDichVuDaChot)&&!phatSinh)GiaoDienChung.them(danhSachDot,themDot);
        capNhatPhieuHienTai();
        vungDot.revalidate();vungDot.repaint();capNhatFooter();
    }

    private void doiDot(int viTri,int buoc){
        Collections.swap(cacDot,viTri,viTri+buoc);dienDot();daDoi();
    }

    private void capNhatPhieuHienTai(){
        for(var ph:cacDot){
            boolean gan=hienTai.isSelected()&&!phatSinh&&!chinhSuaDaXacNhan&&ph==cacDot.getFirst();
            ph.buoi.phieuHienTai(gan?maPhieu:null,gan?ngayKham:null);
        }
    }

    private void daDoi(){
        if(dangKhoiTao)return;
        daSua=true;bao.setText(" ");loiThongTin.setVisible(false);
        for(var o:List.of(ten,chanDoan,mucTieu))o.putClientProperty("JComponent.outline",null);
        capNhatFooter();
    }

    private void capNhatFooter(){
        if(cacDot.isEmpty())return;
        thongKe.setText(cacDot.size()+" đợt · "+cacDot.stream().mapToInt(d->d.buoi.soBuoi()).sum()+" buổi · "
                +cacDot.stream().mapToInt(d->d.buoi.tongPhut()).sum()+" phút");
        var dong=cacDot.stream().flatMap(d->d.dongDuKien().stream()).toList();
        boolean dangNhap=cacDot.stream().anyMatch(d->d.dichVu.getSelectedItem()!=null);
        var chenh=chinhSuaDaXacNhan?chenhlechGia():null;
        var tong=chinhSuaDaXacNhan&&cu.getChiPhiDuKien()!=null&&chenh!=null?cu.getChiPhiDuKien().add(chenh):tongTien(dong);
        baoGia.setText(dong.isEmpty()?"Chưa có dịch vụ":(dangNhap?"Tạm tính · ":chinhSuaDaXacNhan?"Tổng sau chỉnh sửa · ":"Dự toán · ")+hienTien(tong));
        for(int i=0;i<cacDot.size();i++){
            var d=cacDot.get(i);
            String ten=d.tenDot.getText().strip();
            String nhan="Đợt "+(i+1)+(ten.isBlank()||ten.equals("Đợt "+(i+1))?"":" — "+ten);
            String tomTat=d.dong.size()+" dịch vụ · "+d.buoi.soBuoi()+" buổi";
            d.tieuDe.setText("<html><div style='width:145px'>"+escape(nhan)+"<br>"+tomTat
                    +(d.dong.isEmpty()?"":"<br>"+hienTien(tongTien(d.dong)))+"</div></html>");
            d.tieuDe.setToolTipText(nhan);
            d.tieuDe.setBackground(d==dotDangMo?Color.decode("#E7F4F6"):Color.WHITE);
            var chu=(javax.swing.text.View)d.tieuDe.getClientProperty(javax.swing.plaf.basic.BasicHTML.propertyKey);
            int cao=Math.max(68,chu==null?68:(int)Math.ceil(chu.getPreferredSpan(javax.swing.text.View.Y_AXIS))+18);
            d.tieuDe.setPreferredSize(new Dimension(175,cao));
            d.tieuDe.setMaximumSize(new Dimension(Integer.MAX_VALUE,cao));
        }
        if(!phatSinh&&!tenThuCong){
            String goiY="";
            if(!dong.isEmpty()){
                var dichVuChinh=dong.getFirst();
                var tatCa=dong.stream().flatMap(r->r.rang().stream())
                        .collect(java.util.stream.Collectors.toCollection(TreeSet::new));
                String phamVi=tatCa.isEmpty()?Objects.toString(dichVuChinh.hienThiPhamVi(),""):BoChonPhamViRang.dinhDang(tatCa);
                long soLoai=dong.stream().map(DongBaoGiaDieuTri::maDV).distinct().count();
                goiY=dichVuChinh.ten()+" "+phamVi+(soLoai>1?" và "+(soLoai-1)+" dịch vụ":"");
            }
            if(!ten.getText().equals(goiY.strip())){
                dangDatTen=true;ten.setText(goiY.strip());dangDatTen=false;
            }
        }
        nhap.setEnabled(cacDot.stream().noneMatch(d->d.dong.isEmpty()||d.dichVu.getSelectedItem()!=null));
        gui.setEnabled(chinhSuaDaXacNhan||nhap.isEnabled()&&!coThieuGia()&&!coNgoaiLe()&&!coBuoiChuaDu());
        gui.setText(chinhSuaDaXacNhan?"Lưu chỉnh sửa":phatSinh?"Xác nhận phát sinh":"Xác nhận phác đồ");
    }

    private boolean coBuoiChuaDu(){
        for(var d:cacDot){
            var buoi=d.buoi.doc();
            if(buoi.stream().anyMatch(b->b.dichVu().isEmpty()&&b.theoDoi()==null))return true;
            for(var r:d.dong){
                var rang=r.tinhTheoRang()?r.rang():Set.of(0);
                if(rang.stream().anyMatch(n->buoi.stream().noneMatch(b->b.coPhamVi(r.maDV(),n))))return true;
            }
        }
        return false;
    }

    private boolean coThieuGia(){
        return cacDot.stream().flatMap(d->d.dong.stream()).anyMatch(r->r.thanhTien()==null);
    }
    private boolean coNgoaiLe(){
        return cacDot.stream().flatMap(d->d.dong.stream()).anyMatch(r->r.giaNgoaiLe()!=null);
    }

    private final class DotEditor {
        final DotDieuTri cu;
        final JTextField tenDot=new JTextField(),noiDung=new JTextField(),giaNgoaiLe=new JTextField(),lyDo=new JTextField();
        final JComboBox<DichVu> dichVu=new JComboBox<>();
        final JComboBox<String> ham=new JComboBox<>(new String[]{"Không chỉ định","Hàm trên","Hàm dưới","Hai hàm"});
        final JSpinner soLuong=new JSpinner(new SpinnerNumberModel(1,1,32,1));
        final JPanel noi=GiaoDienChung.doc(),bang=GiaoDienChung.doc(),nhapDichVu=GiaoDienChung.doc();
        final JPanel formDichVu=new JPanel(new BorderLayout(0,8)), noiDungDichVu=GiaoDienChung.doc();
        JDialog dialogDichVu;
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
        JComponent dauBaoGia;
        String maBuoiSua;
        KeHoachDieuTriBUS.DichVuChinhSua dongDangSua;

        DotEditor(DotDieuTri cu){
            this.cu=cu;
            khoa=cu!=null&&(chinhSuaDaXacNhan||cu.getCacBuoi().stream().anyMatch(b->b.maPhieuKham()!=null||b.maLH()!=null));
            rang=new BoChonPhamViRang(ghiNhan,this::capNhatGia);
            buoi=new SoanBuoiDieuTriPanel(cu==null?List.of():cu.getCacBuoi(),cu==null?1:cu.getSoBuoiDuKien(),
                    BaoGiaPhacDoPanel.this::daDoi,chinhSuaDaXacNhan&&cu!=null);
            tieuDe.setHorizontalAlignment(SwingConstants.LEFT);
            loi.setForeground(GiaoDienChung.DO);
            if(cu!=null){
                tenDot.setText(cu.getTen());noiDung.setText(cu.getNoiDung());
                for(var row:cu.getBaoGia()){
                    var dv=danhMuc.stream().filter(x->x.getMaDV().equals(row.maDV())).findFirst().orElse(null);
                    dong.add(chinhSuaDaXacNhan||dv==null||row.giaNgoaiLe()!=null?row:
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
            GiaoDienChung.them(noiDungDichVu,PhongCachLichHen.oNhap("Dịch vụ của đợt",dichVu));
            GiaoDienChung.them(nhapDichVu,oLuong);GiaoDienChung.them(nhapDichVu,oHam);
            GiaoDienChung.them(nhapDichVu,rang);GiaoDienChung.them(nhapDichVu,oGia);
            GiaoDienChung.them(nhapDichVu,chiTietGia);
            var bo=PhongCachLichHen.nut("Bỏ lựa chọn",false);
            bo.setText("Hủy");bo.addActionListener(e->{if(dialogDichVu!=null)dialogDichVu.dispose();else nap(null,-1);});
            GiaoDienChung.them(noiDungDichVu,nhapDichVu);
            formDichVu.add(cuon(noiDungDichVu),BorderLayout.CENTER);
            var chanDichVu=new JPanel(new BorderLayout(8,4));chanDichVu.setOpaque(false);
            chanDichVu.add(loi,BorderLayout.NORTH);
            chanDichVu.add(canh(tien,GiaoDienChung.hang(bo,them)),BorderLayout.SOUTH);
            formDichVu.add(chanDichVu,BorderLayout.SOUTH);
            var themKhac=PhongCachLichHen.nut("Thêm dịch vụ khác",false);
            themKhac.setEnabled(!khoa);themKhac.addActionListener(e->moDichVu(null,-1));
            dauBaoGia=canh(GiaoDienChung.chu("Dịch vụ của đợt",16,true),themKhac);
            GiaoDienChung.them(noi,dauBaoGia);
            GiaoDienChung.them(noi,bang);
            GiaoDienChung.them(noi,buoi);
            dichVu.addActionListener(e->{
                if(dangDien)return;
                rang.setRang(Set.of());ham.setSelectedIndex(0);soLuong.setValue(1);
                giaNgoaiLe.setText("");lyDo.setText("");
                hienPhamVi();capNhatGia();
                if(dialogDichVu!=null)coDialogDichVu();
            });
            them.addActionListener(e->{
                try{
                    soLuong.commitEdit();
                    var row=docDong();
                    if(maBuoiSua!=null){
                        if(dongDangSua!=null)doiDichVu.remove(dongDangSua);
                        doiDichVu.add(new KeHoachDieuTriBUS.DichVuChinhSua(maBuoiSua,
                                dongDangSua==null?null:dongDangSua.maDVCu(),row));
                        buoi.dienDichVuTungBuoi(this::dichVuTungBuoi);
                    }else{
                        if(sua<0)dong.add(row);else dong.set(sua,row);
                        if(tenDot.getText().isBlank())tenDot.setText(row.ten());
                    }
                    nap(null,-1);dienDong();daDoi();
                    if(dialogDichVu!=null)dialogDichVu.dispose();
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

        private JComponent dichVuTungBuoi(BuoiDieuTri b){
            var noi=GiaoDienChung.doc();
            if(b.maBuoi()==null)return null;
            boolean choSua=KeHoachDieuTriBUS.nhanDichVuBoSung(cu,b,maPhieu,"");
            for(var r:dong)if(b.dichVu().contains(r.maDV())){
                var daDoi=doiDichVu.stream().filter(x->b.maBuoi().equals(x.maBuoi())&&r.maDV().equals(x.maDVCu())).findFirst().orElse(null);
                if(daDoi!=null)continue;
                var gia=nhanDai(r.ten()+" · "+Objects.toString(r.hienThiPhamVi(),r.donVi())+" · "+hienTien(r.thanhTien()));
                if(choSua&&dongDuocSua.contains(b.maBuoi()+":"+r.maDV())){
                    var sua=PhongCachLichHen.nut("Sửa",false);sua.addActionListener(e->moDichVuBuoi(b,
                            new KeHoachDieuTriBUS.DichVuChinhSua(b.maBuoi(),r.maDV(),r)));
                    var bo=PhongCachLichHen.nut("Bỏ",false);GiaoDienChung.nutNguyHiem(bo);
                    bo.addActionListener(e->{
                        doiDichVu.add(new KeHoachDieuTriBUS.DichVuChinhSua(b.maBuoi(),r.maDV(),null));
                        buoi.dienDichVuTungBuoi(this::dichVuTungBuoi);daDoi();
                    });
                    GiaoDienChung.them(noi,canh(gia,GiaoDienChung.hang(sua,bo)));
                }else GiaoDienChung.them(noi,canh(gia,GiaoDienChung.chu("Đã khóa",12,false)));
            }
            for(var doi:doiDichVu)if(b.maBuoi().equals(doi.maBuoi())){
                var bo=PhongCachLichHen.nut("Bỏ thay đổi",false);
                bo.addActionListener(e->{doiDichVu.remove(doi);buoi.dienDichVuTungBuoi(this::dichVuTungBuoi);daDoi();});
                var dv=doi.dong();
                var ten=dv==null?"Sẽ bỏ "+dongCu(doi).ten():dv.ten()+" · "+hienTien(dv.thanhTien())+" · Chờ lưu";
                if(dv==null)GiaoDienChung.them(noi,canh(nhanDai(ten),bo));
                else{
                    var sua=PhongCachLichHen.nut("Sửa",false);sua.addActionListener(e->moDichVuBuoi(b,doi));
                    GiaoDienChung.them(noi,canh(nhanDai(ten),GiaoDienChung.hang(sua,bo)));
                }
            }
            if(choSua){
                var them=PhongCachLichHen.nut("+ Thêm dịch vụ vào buổi này",false);
                them.addActionListener(e->moDichVuBuoi(b,null));
                GiaoDienChung.them(noi,them);
            }
            return noi;
        }

        private void moDichVuBuoi(BuoiDieuTri b,KeHoachDieuTriBUS.DichVuChinhSua doi){
            maBuoiSua=b.maBuoi();dongDangSua=doi;
            var cu=doi==null?null:dongCu(doi);
            try{
                moDichVu(doi==null?null:doi.dong(),dong.indexOf(cu));
            }finally{maBuoiSua=null;dongDangSua=null;}
        }

        private void moDichVu(DongBaoGiaDieuTri row,int viTri){
            nap(row,viTri);
            dichVu.setEnabled(row==null&&(!khoa||maBuoiSua!=null));
            if(GraphicsEnvironment.isHeadless()){nap(null,-1);return;}
            var chu=SwingUtilities.getWindowAncestor(BaoGiaPhacDoPanel.this);
            dialogDichVu=new JDialog(chu,row==null?maBuoiSua==null?"Thêm dịch vụ khác":"Thêm dịch vụ vào buổi này":"Sửa phạm vi",Dialog.ModalityType.DOCUMENT_MODAL);
            formDichVu.setBorder(BorderFactory.createEmptyBorder(14,16,14,16));
            dialogDichVu.add(formDichVu);dialogDichVu.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            coDialogDichVu();dialogDichVu.setVisible(true);
            dialogDichVu=null;nap(null,-1);dichVu.setEnabled(!khoa);
        }

        private void coDialogDichVu(){
            var vung=dialogDichVu.getGraphicsConfiguration().getBounds();
            dialogDichVu.pack();
            int rong=rang.isVisible()?790:585;
            dialogDichVu.setSize(Math.min(rong,vung.width-40),Math.min(Math.max(170,dialogDichVu.getHeight()),vung.height-70));
            dialogDichVu.setLocationRelativeTo(dialogDichVu.getOwner());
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
            oLuong.setVisible(d!=null&&!d.isMotLanCoDinh()&&!d.tinhTheoRang());
            oGia.setVisible(maBuoiSua==null&&d!=null&&d.isGiaTheoNhomRang());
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
            if(maBuoiSua!=null&&doiDichVu.stream().anyMatch(x->x!=dongDangSua&&x.dong()!=null
                    &&x.dong().maDV().equals(d.getMaDV())&&cu.getCacBuoi().stream().anyMatch(b->x.maBuoi().equals(b.maBuoi()))))
                throw new IllegalArgumentException("Dịch vụ đã được thêm ở buổi khác của đợt. Phân bổ lại dịch vụ hiện có.");
            var dsRang=canRang(d)?rang.rang():Set.<Integer>of();
            for(var ph:cacDot)if(ph!=this&&ph.dong.stream().anyMatch(r->r.trungPhamVi(d.getMaDV(),dsRang,viTri)))
                throw new IllegalArgumentException("Phạm vi đã được báo giá cho dịch vụ này. Thêm buổi vào đợt đã có dịch vụ.");
            BigDecimal ngoaiLe=maBuoiSua==null&&oGia.isVisible()&&!giaNgoaiLe.getText().isBlank()?DinhDangTienNhap.layTien(giaNgoaiLe.getText()):null;
            if(ngoaiLe!=null&&(ngoaiLe.signum()<=0||lyDo.getText().isBlank()))
                throw new IllegalArgumentException("Nhập giá ngoại lệ dương và lý do.");
            return dongGia(d,dsRang,viTri,d.isMotLanCoDinh()?1:(int)soLuong.getValue(),ngoaiLe,lyDo.getText()).giuGiaDaGhi(giaNguon);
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
                    tien.setText("Thành tiền · "+hienTien(row.thanhTien()));them.setEnabled(!khoa||maBuoiSua!=null);
                }catch(IllegalArgumentException e){loi.setText(e.getMessage());}
            }
            if(!dangKhoiTao)capNhatFooter();
        }

        private void dienDong(){
            bang.removeAll();
            if(dong.isEmpty())GiaoDienChung.them(bang,GiaoDienChung.chu("Chưa có dịch vụ. Chọn dịch vụ để bắt đầu.",13,false));
            else{
                bang.add(hangBaoGia("Dịch vụ","Răng / phạm vi","SL","Chi phí",new JLabel(),true));
                for(int i=0;i<dong.size();i++){
                    int viTri=i;
                    var row=dong.get(i);
                    var suaDong=PhongCachLichHen.nut("Sửa",false);
                    suaDong.setToolTipText("Sửa phạm vi "+row.ten());
                    suaDong.addActionListener(e->moDichVu(row,viTri));
                    var boDong=PhongCachLichHen.nut("Bỏ",false);GiaoDienChung.nutNguyHiem(boDong);
                    boDong.setToolTipText("Bỏ dịch vụ "+row.ten());
                    boDong.addActionListener(e->{dong.remove(viTri);nap(null,-1);dienDong();daDoi();});
                    var dv=danhMuc.stream().filter(x->x.getMaDV().equals(row.maDV())).findFirst().orElse(null);
                    suaDong.setVisible(dv==null||!dv.isMotLanCoDinh());
                    for(var nut:List.of(suaDong,boDong))nut.setPreferredSize(new Dimension(52,34));
                    suaDong.setEnabled(!khoa);boDong.setEnabled(!khoa);
                    bang.add(hangBaoGia(row.ten(),Objects.toString(row.hienThiPhamVi(),"—"),
                            Integer.toString(row.soLuong()),hienTien(row.thanhTien()),GiaoDienChung.hang(suaDong,boDong),false));
                }
            }
            buoi.capNhatDichVu(dong.stream().map(r->danhMuc.stream().filter(d->d.getMaDV().equals(r.maDV())).findFirst()
                    .orElseGet(()->new DichVu(r.maDV(),r.ten(),r.donVi(),r.donGia(),30,"",false))).toList(),dong);
            bang.revalidate();bang.repaint();
        }

    }

    private static JPanel hangBaoGia(String ten,String phamVi,String sl,String gia,Component nut,boolean tieuDe){
        var p=new JPanel(new GridBagLayout());
        p.setBackground(tieuDe?Color.decode("#F1F5F8"):Color.WHITE);
        p.setBorder(BorderFactory.createMatteBorder(0,0,1,0,GiaoDienChung.VIEN));
        Component[] o={nhanDai(ten),nhanDai(phamVi),GiaoDienChung.chu(sl,13,false),GiaoDienChung.chu(gia,13,tieuDe),nut};
        int[] rong={130,110,35,105,128};
        for(int i=0;i<o.length;i++){
            o[i].setPreferredSize(new Dimension(rong[i],o[i].getPreferredSize().height));
            var g=new GridBagConstraints();
            g.gridx=i;g.weightx=i<2?1:0;g.fill=GridBagConstraints.HORIZONTAL;g.insets=new Insets(3,7,3,7);
            p.add(o[i],g);
        }
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,p.getPreferredSize().height));
        return p;
    }

    static DongBaoGiaDieuTri dongGia(DichVu d,Set<Integer> rang,String ham,int sl,BigDecimal ngoaiLe,String lyDo){
        var chiTiet=d.giaRangDaCauHinh(rang);
        BigDecimal gia=d.getDonGia();
        if(ngoaiLe!=null){
            chiTiet=new TreeMap<>();
            for(int n:rang)chiTiet.put(n,ngoaiLe);
            gia=ngoaiLe;
        }else if(d.isGiaTheoNhomRang()){
            gia=chiTiet.isEmpty()||chiTiet.size()!=rang.size()?null:chiTiet.values().iterator().next();
        }else if(gia!=null&&gia.signum()==0&&!d.isTheoDoiTrongPhacDo())gia=null;
        return new DongBaoGiaDieuTri(d.getMaDV(),d.getTenDV(),d.getDonViTinh(),gia,
                d.tinhTheoRang()?rang.size():sl,d.getPhamVi(),rang,ham,chiTiet,ngoaiLe,lyDo);
    }

    private static BigDecimal tongTien(List<DongBaoGiaDieuTri> ds){
        if(ds.stream().anyMatch(r->r.thanhTien()==null))return null;
        return ds.stream().map(DongBaoGiaDieuTri::thanhTien).reduce(BigDecimal.ZERO,BigDecimal::add);
    }

    private static boolean canRang(DichVu d){return d.tinhTheoRang()||d.getPhamVi()==DichVu.PhamVi.RANG;}
    private static String hienTien(BigDecimal tien){return tien==null?"Chưa cấu hình giá":ThoiGian.tien(tien);}
    private static String ngay(LocalDate d){return d==null?"Chưa xác định thời gian":NGAY.format(d);}
    private static String noiDung(String s){return s==null||s.isBlank()?"—":s;}

    static JLabel nhanDai(String s){return GiaoDienChung.chu(html(s),13,false);}
    private static String html(String s){
        return "<html>"+escape(s).replace("\n","<br>")+"</html>";
    }
    private static String escape(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}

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
    static Icon chevron(boolean mo){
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

