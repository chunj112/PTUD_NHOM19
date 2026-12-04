package iuh.se.nhom19.bus;
import java.sql.*;
import java.io.IOException;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.record.BuoiDieuTri;
import iuh.se.nhom19.entity.record.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.record.TinhTrangRang;
import iuh.se.nhom19.utils.*;
public class KeHoachDieuTriBUS {
    public record NguonDichVu(DongBaoGiaDieuTri baoGia,List<KhamBenhBUS.ServiceSnapshot> dongCu,
            List<TinhTrangRang> ghiNhan,String ghiChu) {
        public NguonDichVu {
            Objects.requireNonNull(baoGia);
            dongCu=List.copyOf(dongCu);
            ghiNhan=List.copyOf(ghiNhan);
        }
    }

    private final KhamBenhBUS kham;
    private final java.time.Clock dongHo;
    private final KeHoachDieuTriDAO dao=new KeHoachDieuTriDAO();
    public KeHoachDieuTriBUS(PhienDangNhap phien){
        this(phien,ThoiGian.layDongHo());
    }
    public KeHoachDieuTriBUS(PhienDangNhap phien,java.time.Clock clock){
        kham=new KhamBenhBUS(phien,clock);
        dongHo=clock;
    }
    public List<KeHoachDieuTri> lay(String maPhieu)throws SQLException,IOException {
        return kham.layPhacDo(maPhieu);
    }
    public static void kiemTra(KeHoachDieuTri k){
        if(k==null||k.getTen()==null||k.getTen().isBlank()||k.getTen().length()>200)throw new IllegalArgumentException("Tên kế hoạch bắt buộc, tối đa 200 ký tự.");
        if(k.getBatDau()==null||k.getKetThuc()!=null&&k.getKetThuc().isBefore(k.getBatDau()))throw new IllegalArgumentException("Ngày kế hoạch không hợp lệ.");
        tien(k.getChiPhiDuKien());
        Set<Integer> tt=new HashSet<>();
        if(k.getCacDot()==null||k.getTrangThai()!=TrangThaiKeHoach.NHAP&&k.getCacDot().isEmpty())
            throw new IllegalArgumentException("Thêm ít nhất một đợt trước khi bắt đầu.");
        for(var d:k.getCacDot()){
            if(d.getThuTu()<1||!tt.add(d.getThuTu())||d.getTen()==null||d.getTen().isBlank()||d.getTen().length()>200||d.getThoiLuong()<1||d.getThoiLuong()>720)throw new IllegalArgumentException("Đợt cần tên, thứ tự duy nhất và thời lượng 1–720 phút.");
            if(d.getTuNgay()!=null&&d.getDenNgay()!=null&&d.getDenNgay().isBefore(d.getTuNgay()))throw new IllegalArgumentException("Khoảng ngày đợt không hợp lệ.");
            tien(d.getChiPhiDuKien());
        }
    }
    private static void tien(BigDecimal t){
        if(t!=null){
            ThoiGian.kiemTraTien(t);
            if(t.signum()<0)throw new IllegalArgumentException("Chi phí không âm.");
        }
    }

    public KeHoachDieuTri luuBaoGia(String maPhieu,KeHoachDieuTri input,boolean gui,boolean phatSinh)
            throws SQLException,IOException {
        return luuBaoGia(maPhieu,input,gui,phatSinh,null);
    }

    public KeHoachDieuTri luuBaoGia(String maPhieu,KeHoachDieuTri input,boolean gui,boolean phatSinh,NguonDichVu nguon)
            throws SQLException,IOException {
        var k=new KeHoachDieuTri(input);
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                LenhDAO.canBang(c,"KeHoachDieuTri","tinhTheoDonVi",KeHoachDieuTriDAO.SQL_BAO_GIA);
                var p=kham.khoaPhieuDangKham(c,maPhieu);
                boolean them=k.getMaKHDT()==null;
                var cu=them?null:dao.lay(c,p.getBenhNhan().getMaBN()).stream()
                        .filter(x->x.getMaKHDT().equals(k.getMaKHDT())).findFirst().orElseThrow(
                                ()->new SecurityException("Phác đồ không thuộc bệnh nhân đang khám."));
                if(cu!=null&&(!cu.getMaNhaSiLap().equals(p.getNhaSi().getMaNV())
                        ||!Objects.equals(cu.getCapNhat(),k.getCapNhat())))
                    throw new IllegalArgumentException("Phác đồ thuộc nha sĩ khác hoặc vừa thay đổi. Mở lại trước khi lưu.");
                if(phatSinh){
                    if(!gui||cu==null||!cu.isTinhTheoDonVi()||cu.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN
                            ||cu.getCacDot().stream().anyMatch(DotDieuTri::isChoXacNhanPhatSinh)||k.getCacDot().size()!=1)
                        throw new IllegalArgumentException("Chỉ gửi một đợt bổ sung trên phác đồ đang điều trị. Xử lý phát sinh chờ trước.");
                } else if(cu!=null&&(cu.getTrangThai()!=TrangThaiKeHoach.NHAP
                        ||cu.getCacDot().stream().anyMatch(d->d.getTrangThai()!=TrangThaiDot.CHUA_LEN_LICH
                            ||!d.getCacPhieu().isEmpty()||d.getMaPhieuKhamThucHien()!=null
                            ||d.getCacBuoi().stream().anyMatch(b->b.maLH()!=null||b.maPhieuKham()!=null))
                        ||!new TaiChinhKeHoachDAO().cacKhoan(c,cu.getMaKHDT()).isEmpty()
                        ||!LenhDAO.doc(c,"""
                                SELECT x.maDX FROM dbo.DeXuatTaiKham x JOIN dbo.DotDieuTri d ON d.maDot=x.maDotDieuTri
                                WHERE d.maKHDT=?
                                """,r->r.getString(1),cu.getMaKHDT()).isEmpty()))
                    throw new IllegalArgumentException("Chỉ sửa bản nháp chưa có lịch, lượt khám hoặc khoản thu.");
                var doi=phatSinh?cu.getCacDot().stream().flatMap(d->d.getBaoGia().stream()).toList()
                        :List.<DongBaoGiaDieuTri>of();
                var homNay=LocalDate.now(dongHo);
                if(them&&k.getBatDau()!=null&&k.getBatDau().isBefore(homNay))
                    throw new IllegalArgumentException("Ngày bắt đầu dự kiến phải từ hôm nay trở đi.");
                var tong=capNhatBaoGia(c,k,doi,gui);
                var chiTiet=new ChiTietPhieuKhamDAO();
                var cacDong=k.getCacDot().stream().flatMap(d->d.getBaoGia().stream()).toList();
                if(gui&&dao.lay(c,p.getBenhNhan().getMaBN()).stream()
                        .filter(x->!Objects.equals(x.getMaKHDT(),k.getMaKHDT())&&Set.of(
                                TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI,TrangThaiKeHoach.DANG_THUC_HIEN,
                                TrangThaiKeHoach.TAM_DUNG).contains(x.getTrangThai()))
                        .flatMap(x->x.getCacDot().stream())
                        .filter(d->d.getTrangThai()!=TrangThaiDot.HOAN_THANH&&d.getTrangThai()!=TrangThaiDot.BO_QUA)
                        .flatMap(d->d.getBaoGia().stream()).anyMatch(r->cacDong.stream().anyMatch(
                                x->x.maDV().equals(r.maDV())&&KhamBenhBUS.trungPhamVi(r,x.rang(),x.ham()))))
                    throw new IllegalArgumentException("Phạm vi đã nằm trong một phác đồ khác đang chờ hoặc đang điều trị.");
                var dichVuLuot=chiTiet.layTheoPhieu(c,maPhieu);
                var canChuyen=kiemTraChuyenDichVu(nguon,dichVuLuot,cacDong);
                if(cu!=null&&!phatSinh&&GiaoDichDAO.coDotNhieuLuot(c))
                    kiemTraBaoGiaChoDichVu(cacDong,chiTiet.layDichVuDaChuyen(c,cu.getMaKHDT()));
                if(dichVuLuot.stream().filter(d->d.getMaKHDTBaoGom()==null&&!canChuyen.contains(d)).anyMatch(
                        d->cacDong.stream().anyMatch(r->r.maDV().equals(d.getDichVu().getMaDV())
                                &&KhamBenhBUS.trungPhamVi(r,d.getRang(),d.getPhamViHam()))))
                    throw new IllegalArgumentException("Phạm vi đã có trong khám lẻ. Dùng Chuyển sang phác đồ trên dòng dịch vụ.");
                k.setChoDuyetNgoaiLe(gui&&k.getCacDot().stream().flatMap(d->d.getBaoGia().stream())
                        .anyMatch(r->r.giaNgoaiLe()!=null));
                if(BuoiDieuTriDAO.coBuoi(c))kiemTraCacBuoi(k,phatSinh,p.getNgayKham(),homNay);
                else if(k.getCacDot().stream().anyMatch(d->!d.getCacBuoi().isEmpty()))
                    throw new IllegalArgumentException("Cần chạy "+DichVuDAO.SQL_GIA_NHOM+" trước khi lưu buổi điều trị.");
                var luc=java.time.LocalDateTime.now(dongHo);
                luc=luc.withNano(luc.getNano()/100*100);
                if(cu!=null&&!luc.isAfter(cu.getCapNhat()))luc=cu.getCapNhat().plusNanos(100);
                if(phatSinh) {
                    ThoiGian.kiemTraTien(cu.getChiPhiDuKien().add(tong));
                    var d=k.getCacDot().getFirst();
                    d.setThuTu(cu.getCacDot().getLast().getThuTu()+1);
                    if(d.getTen().isBlank()||d.getTen().equals("Đợt bổ sung"))d.setTen("Đợt bổ sung "+d.getThuTu());
                    d.setGhiChu(k.getMucTieu());
                    d.setChoXacNhanPhatSinh(true);
                    cu.setChoDuyetNgoaiLe(k.isChoDuyetNgoaiLe());
                    dao.themPhatSinh(c,cu,d,luc);
                } else {
                    if(them){
                        k.setMaKHDT("KH"+UUID.randomUUID().toString().replace("-",""));
                        k.setNgayLap(luc);
                    }
                    k.setBenhNhan(p.getBenhNhan());
                    k.setNhaSiLap(p.getNhaSi());
                    boolean dungPhieuHienTai=k.getCacDot().stream().flatMap(d->d.getCacBuoi().stream())
                            .anyMatch(BuoiDieuTri::ganPhieuKhoiTao);
                    k.setPhieuKhamKhoiTao(them || dungPhieuHienTai ? p : cu.getPhieuKhamKhoiTao());
                    k.setCapNhat(luc);
                    if(k.getBatDau()==null)k.setBatDau(them?LocalDate.now(dongHo):cu.getBatDau());
                    k.setChiPhiDuKien(tong);
                    k.setTrangThai(gui?TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI:TrangThaiKeHoach.NHAP);
                    kiemTra(k);
                    dao.luuBaoGia(c,k,them);
                }
                for(var d:canChuyen)chiTiet.chuyenSangPhacDo(c,maPhieu,d.getMaCTPK(),k.getMaKHDT());
                if(nguon!=null&&!nguon.ghiNhan().isEmpty()){
                    SoDoRangBUS.kiemTra(nguon.ghiNhan());
                    if(nguon.ghiNhan().stream().anyMatch(r->!nguon.baoGia().rang().contains(r.soRangFDI())))
                        throw new IllegalArgumentException("Chỉ lưu ghi nhận của răng đã chọn.");
                    new SoDoRangDAO().luu(c,maPhieu,p.getNhaSi().getMaNV(),nguon.ghiNhan());
                }
                var out=dao.lay(c,p.getBenhNhan().getMaBN()).stream()
                        .filter(x->x.getMaKHDT().equals(k.getMaKHDT())).findFirst().orElseThrow();
                c.commit();
                return out;
            } catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    private static List<ChiTietPhieuKham> kiemTraChuyenDichVu(NguonDichVu nguon,List<ChiTietPhieuKham> luot,
            List<DongBaoGiaDieuTri> baoGia) {
        if(nguon==null||nguon.dongCu().isEmpty())return List.of();
        var id=nguon.dongCu().stream().map(KhamBenhBUS.ServiceSnapshot::id).collect(java.util.stream.Collectors.toSet());
        var ds=luot.stream().filter(d->id.contains(d.getMaCTPK())).toList();
        if(ds.size()!=nguon.dongCu().size()||ds.stream().anyMatch(d->d.getMaKHDTBaoGom()!=null
                ||!nguon.baoGia().maDV().equals(d.getDichVu().getMaDV())
                ||!nguon.dongCu().contains(KhamBenhBUS.ServiceSnapshot.tu(d)))
                ||luot.stream().anyMatch(d->KhamBenhBUS.cungNhomDichVu(ds.getFirst(),d)&&!id.contains(d.getMaCTPK())))
            throw new IllegalArgumentException("Dịch vụ khám lẻ vừa thay đổi. Mở lại dòng dịch vụ để chuyển.");
        kiemTraBaoGiaChoDichVu(baoGia,ds);
        return ds;
    }

    private static void kiemTraBaoGiaChoDichVu(List<DongBaoGiaDieuTri> baoGia,List<ChiTietPhieuKham> ds) {
        for(var d:ds){
            var dong=baoGia.stream().filter(r->r.maDV().equals(d.getDichVu().getMaDV())
                    &&Objects.equals(r.ham(),d.getPhamViHam())).toList();
            var rang=dong.stream().flatMap(r->r.rang().stream()).collect(java.util.stream.Collectors.toSet());
            if(dong.isEmpty()||!rang.containsAll(d.getRang())||!d.getDichVu().tinhTheoRang()
                    &&dong.stream().mapToInt(DongBaoGiaDieuTri::soLuong).sum()<d.getSoLuong())
                throw new IllegalArgumentException("Phác đồ phải bao gồm toàn bộ phạm vi của dịch vụ đã chuyển.");
        }
    }

    private BigDecimal capNhatBaoGia(Connection c,KeHoachDieuTri k,List<DongBaoGiaDieuTri> daBaoGia,boolean gui)
            throws SQLException {
        doDai(k.getMucTieu(),2000,"Mục tiêu / ghi chú");
        if(k.getCacDot().isEmpty())throw new IllegalArgumentException("Thêm ít nhất một đợt điều trị.");
        var trung=new HashSet<String>();
        for(var r:daBaoGia)for(int n:r.rang())trung.add(r.maDV()+"/"+n);
        var khongTheoRang=new ArrayList<DongBaoGiaDieuTri>();
        var danhMuc=new DichVuDAO();
        BigDecimal tong=BigDecimal.ZERO;
        int thuTu=0;
        for(var d:k.getCacDot()){
            d.setThuTu(++thuTu);
            d.setMaDot(null);
            d.setTrangThai(TrangThaiDot.CHUA_LEN_LICH);
            d.setMaPhieuKhamThucHien(null);
            d.setTuNgay(null);
            d.setDenNgay(null);
            d.setChoXacNhanPhatSinh(false);
            if(d.getSoBuoiDuKien()<1||d.getSoBuoiDuKien()>30||d.getBaoGia().isEmpty())
                throw new IllegalArgumentException("Đợt "+thuTu+": chọn dịch vụ và nhập 1–30 buổi.");
            var ds=new ArrayList<DongBaoGiaDieuTri>();
            var dvDaChon=new HashSet<String>();
            int phut=0;
            BigDecimal tienDot=BigDecimal.ZERO;
            for(var r:d.getBaoGia()){
                if(!dvDaChon.add(r.maDV()))throw new IllegalArgumentException("Chỉ chọn một dòng cho mỗi dịch vụ trong một đợt.");
                var dv=danhMuc.timTheoMa(c,r.maDV());
                if(dv==null||!dv.isDangApDung())throw new IllegalArgumentException("Dịch vụ không còn áp dụng.");
                if(r.rang().stream().anyMatch(n->!TinhTrangRang.hopLe(n)))throw new IllegalArgumentException("Răng FDI không hợp lệ.");
                KhamBenhBUS.kiemTraPhamVi(dv,r.rang(),r.ham());
                for(int n:r.rang())if(!trung.add(dv.getMaDV()+"/"+n))
                    throw new IllegalArgumentException(dv.getTenDV()+" cho răng "+n+" đã được đưa vào báo giá.");
                if(r.rang().isEmpty()){
                    if(khongTheoRang.stream().anyMatch(x->x.maDV().equals(r.maDV())&&KhamBenhBUS.trungPhamVi(x,r.rang(),r.ham())))
                        throw new IllegalArgumentException(dv.getTenDV()+" đã có báo giá trong phạm vi này. Thêm buổi trong đợt đã có dịch vụ.");
                    khongTheoRang.add(r);
                }
                int sl=dv.tinhTheoRang()?r.rang().size():r.soLuong();
                if(sl<1||sl>32)throw new IllegalArgumentException("Số lượng dịch vụ từ 1 đến 32.");
                var donGia=dv.getDonGia();
                Map<Integer,BigDecimal> giaRang;
                String lyDo=null;
                if(r.giaNgoaiLe()!=null){
                    LenhDAO.canBang(c,"DichVu","giaTheoNhomRang",DichVuDAO.SQL_GIA_NHOM);
                    if(!dv.tinhTheoRang()||r.lyDoNgoaiLe()==null||r.lyDoNgoaiLe().isBlank())
                        throw new IllegalArgumentException("Giá đề xuất theo răng cần lý do.");
                    doDai(r.lyDoNgoaiLe(),1000,"Lý do đề xuất giá");
                    donGia=r.giaNgoaiLe();
                    final BigDecimal gia=donGia;
                    giaRang=new TreeMap<>();
                    for(int n:r.rang())giaRang.put(n,gia);
                    lyDo=r.lyDoNgoaiLe().trim();
                } else {
                    giaRang=dv.giaRangDaCauHinh(r.rang());
                    if(dv.isGiaTheoNhomRang()&&giaRang.size()<r.rang().size()){
                        if(gui)dv.giaTheoRang(r.rang());
                        donGia=null;
                    } else if(!giaRang.isEmpty()){
                        if(r.donGia()!=null&&!r.giaRang().isEmpty()&&(r.giaRang().size()!=giaRang.size()||giaRang.entrySet().stream()
                                .anyMatch(x->!r.giaRang().containsKey(x.getKey())||r.giaRang().get(x.getKey()).compareTo(x.getValue())!=0)))
                            throw new IllegalArgumentException("Giá nhóm răng vừa đổi. Mở lại form để kiểm tra báo giá.");
                        donGia=giaRang.values().iterator().next();
                    } else if(r.donGia()!=null&&r.donGia().compareTo(donGia)!=0)
                        throw new IllegalArgumentException("Đơn giá vừa đổi. Mở lại form để kiểm tra báo giá.");
                    if(donGia!=null&&donGia.signum()==0)donGia=null;
                }
                if(donGia==null){
                    if(gui)throw new IllegalArgumentException("Chưa có giá cấu hình cho "+dv.getTenDV()+".");
                    if(!dao.coBanNhapChuaGia(c))
                        throw new IllegalArgumentException("Cần chạy 16_BAN_NHAP_PHAC_DO_CHUA_DU_GIA.sql để lưu bản nháp chưa có giá.");
                } else if(donGia.signum()<=0||donGia.stripTrailingZeros().scale()>0)
                    throw new IllegalArgumentException("Dịch vụ cần có đơn giá VND nguyên dương.");
                tien(donGia);
                var snapshot=new DongBaoGiaDieuTri(dv,dv.getTenDV(),dv.getDonViTinh(),donGia,sl,
                        dv.getPhamVi(),r.rang(),r.ham(),giaRang,r.giaNgoaiLe(),lyDo);
                ds.add(snapshot);
                phut=Math.max(phut,dv.getThoiGianThucHien());
                tienDot=tienDot==null||donGia==null?null:tienDot.add(snapshot.thanhTien());
            }
            d.setBaoGia(ds);
            d.setDichVuDuKien(ds.stream().map(DongBaoGiaDieuTri::maDV).toList());
            if(d.getTen()==null||d.getTen().isBlank())d.setTen("Đợt "+thuTu);
            d.setThoiLuong(Math.max(1,Math.min(720,phut)));
            d.setChiPhiDuKien(tienDot);
            d.setPhamViDieuTri(null);
            tong=tong==null||tienDot==null?null:tong.add(tienDot);
        }
        if(k.getTen()==null||k.getTen().isBlank())k.setTen(k.getCacDot().getFirst().getBaoGia().getFirst().ten());
        tien(tong);
        return tong;
    }

    private void kiemTraCacBuoi(KeHoachDieuTri k,boolean phatSinh,LocalDate ngayKham,LocalDate homNay){
        int khoiTao=0;
        doDai(k.getChanDoanLienQuan(),2000,"Chẩn đoán liên quan");
        for(var d:k.getCacDot()){
            if(d.getCacBuoi().isEmpty()||d.getCacBuoi().size()>30)
                throw new IllegalArgumentException("Mỗi đợt cần từ 1 đến 30 buổi điều trị.");
            d.setSoBuoiDuKien(d.getCacBuoi().size());
            doDai(d.getNoiDung(),2000,"Nội dung đợt");
            var daLen= new HashSet<String>();
            var buoiDaKiemTra=new ArrayList<BuoiDieuTri>();
            int i=0;
            for(var b:d.getCacBuoi()){
                i++;
                if(b.ten()==null||b.ten().isBlank()||b.thoiLuong()<1||b.thoiLuong()>720
                        ||b.denNgay()!=null&&(b.tuNgay()==null||b.denNgay().isBefore(b.tuNgay())))
                    throw new IllegalArgumentException("Kiểm tra tên, thời lượng và khoảng ngày của buổi "+i+".");
                doDai(b.ten(),150,"Tên buổi");
                doDai(b.noiDung(),1000,"Nội dung buổi");
                doDai(b.ghiChu(),1000,"Ghi chú buổi");
                if(b.dichVu().isEmpty()||!d.getDichVuDuKien().containsAll(b.dichVu())
                        ||new HashSet<>(b.dichVu()).size()!=b.dichVu().size())
                    throw new IllegalArgumentException("Chọn dịch vụ của đợt cho từng buổi.");
                daLen.addAll(b.dichVu());
                if(b.ganPhieuKhoiTao()&&(i!=1||d.getThuTu()!=1||phatSinh||++khoiTao>1))
                    throw new IllegalArgumentException("Chỉ buổi đầu của đợt 1 được gắn với phiếu hiện tại.");
                if(b.ganPhieuKhoiTao()&&k.getBatDau()!=null&&k.getBatDau().isAfter(homNay))
                    throw new IllegalArgumentException("Chọn ngày bắt đầu hôm nay để dùng phiếu hiện tại.");
                buoiDaKiemTra.add(b.ganPhieuKhoiTao()
                        ?new BuoiDieuTri(b.ten(),b.noiDung(),b.dichVu(),b.thoiLuong(),ngayKham,null,b.ghiChu(),true):b);
            }
            d.setCacBuoi(buoiDaKiemTra);
            if(!daLen.containsAll(d.getDichVuDuKien()))
                throw new IllegalArgumentException("Mỗi dịch vụ báo giá phải nằm trong ít nhất một buổi.");
        }
    }

    public KeHoachDieuTri luuPhacDo(String maPhieu,KeHoachDieuTri input,boolean chuyenTuVan)
            throws SQLException,IOException {
        var k=new KeHoachDieuTri(input);
        k.setTrangThai(chuyenTuVan?TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI:TrangThaiKeHoach.NHAP);
        k.setChiPhiDuKien(null);
        for (int i=0;i<k.getCacDot().size();i++) {
            var d=k.getCacDot().get(i);
            d.setThuTu(i+1);
            d.setChiPhiDuKien(null);
        }
        kiemTra(k);
        if (k.getCacDot().isEmpty()||k.getKetThuc()==null||k.getMaGoiDieuTri()==null)
            throw new IllegalArgumentException("Chọn gói, ngày dự kiến kết thúc và thêm ít nhất một đợt.");
        if (chuyenTuVan&&(k.getMucTieu()==null||k.getMucTieu().isBlank()))
            throw new IllegalArgumentException("Nhập mục tiêu điều trị trước khi chuyển tư vấn.");
        doDai(k.getMucTieu(),2000,"Mục tiêu");
        doDai(k.getChanDoanLienQuan(),2000,"Chẩn đoán liên quan");
        doDai(k.getPhamViDieuTri(),160,"Răng / phạm vi");
        for (var d:k.getCacDot()) {
            if (d.getDichVuDuKien().isEmpty()||new HashSet<>(d.getDichVuDuKien()).size()!=d.getDichVuDuKien().size()
                    ||d.getSoBuoiDuKien()<1||d.getSoBuoiDuKien()>30)
                throw new IllegalArgumentException("Đợt "+d.getThuTu()+": chọn dịch vụ và nhập 1–30 buổi.");
            if (d.getTuNgay()!=null&&(d.getTuNgay().isBefore(k.getBatDau())||d.getTuNgay().isAfter(k.getKetThuc()))
                    ||d.getDenNgay()!=null&&(d.getDenNgay().isBefore(k.getBatDau())||d.getDenNgay().isAfter(k.getKetThuc())))
                throw new IllegalArgumentException("Đợt "+d.getThuTu()+": chọn ngày trong khoảng của phác đồ.");
            doDai(d.getPhamViDieuTri(),160,"Răng / phạm vi đợt");
            doDai(d.getNoiDung(),2000,"Nội dung đợt");
            doDai(d.getGhiChu(),2000,"Ghi chú đợt");
        }
        try (var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                KeHoachDieuTriDAO.canThoaThuan(c);
                var p=kham.khoaPhieuDangKham(c,maPhieu);
                boolean them=k.getMaKHDT()==null;
                var cu=them?null:dao.lay(c,p.getBenhNhan().getMaBN()).stream()
                        .filter(x->x.getMaKHDT().equals(k.getMaKHDT())).findFirst().orElseThrow(
                                ()->new SecurityException("Phác đồ không thuộc hồ sơ đang khám."));
                if (cu!=null) {
                    if(cu.isTinhTheoDonVi())throw new IllegalArgumentException("Dùng form báo giá theo đơn vị.");
                    if (!cu.getMaNhaSiLap().equals(p.getNhaSi().getMaNV()))
                        throw new SecurityException("Chỉ nha sĩ lập được sửa bản nháp.");
                    if (cu.getTrangThai()!=TrangThaiKeHoach.NHAP||!Objects.equals(cu.getCapNhat(),k.getCapNhat())
                            ||cu.getCacDot().stream().anyMatch(d->d.getTrangThai()!=TrangThaiDot.CHUA_LEN_LICH
                                ||!d.getCacPhieu().isEmpty()||d.getMaPhieuKhamThucHien()!=null
                                ||d.getLichHenHienThi()!=null&&!d.getLichHenHienThi().isBlank())
                            ||!new TaiChinhKeHoachDAO().cacKhoan(c,cu.getMaKHDT()).isEmpty())
                        throw new IllegalArgumentException("Chỉ sửa bản nháp chưa có nghiệp vụ. Tải lại nếu bản nháp vừa thay đổi.");
                }
                var g=new GoiDieuTriDAO().tim(c,k.getMaGoiDieuTri());
                if (g==null||!g.dangApDung()||g.dichVu().isEmpty())
                    throw new IllegalArgumentException("Chọn gói đang áp dụng và đã có danh mục dịch vụ.");
                var dvDAO=new DichVuDAO();
                for (var dong:k.getCacDot()) {
                    dong.setMaDot(null);
                    dong.setTrangThai(TrangThaiDot.CHUA_LEN_LICH);
                    dong.setMaPhieuKhamThucHien(null);
                    for (String id:dong.getDichVuDuKien()) {
                        var dv=dvDAO.timTheoMa(c,id);
                        if (dv==null||!dv.isDangApDung()) throw new IllegalArgumentException("Dịch vụ dự kiến không còn áp dụng.");
                    }
                }
                var luc=java.time.LocalDateTime.now(dongHo);
                luc=luc.withNano(luc.getNano()/100*100);
                if (cu!=null&&!luc.isAfter(cu.getCapNhat())) luc=cu.getCapNhat().plusNanos(100);
                if (them) {
                    k.setMaKHDT("KH"+UUID.randomUUID().toString().replace("-",""));
                    k.setNgayLap(luc);
                }
                k.setBenhNhan(p.getBenhNhan());
                k.setNhaSiLap(p.getNhaSi());
                k.setPhieuKhamKhoiTao(them ? p : cu.getPhieuKhamKhoiTao());
                k.setChiPhiDuKien(g.gia());
                k.setCapNhat(luc);
                dao.luuBanNhapV4(c,k,g,them);
                var out=dao.lay(c,k.getMaBN()).stream().filter(x->x.getMaKHDT().equals(k.getMaKHDT())).findFirst().orElseThrow();
                c.commit();
                return out;
            } catch (SQLException|RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void doiTrangThaiV4(String maPhieu,String ma,TrangThaiKeHoach moi) throws SQLException,IOException {
        try (var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                KeHoachDieuTriDAO.canThoaThuan(c);
                var p=kham.khoaPhieuDangKham(c,maPhieu);
                var k=dao.lay(c,p.getBenhNhan().getMaBN()).stream().filter(x->x.getMaKHDT().equals(ma))
                        .findFirst().orElseThrow(SecurityException::new);
                if (!p.getNhaSi().getMaNV().equals(k.getMaNhaSiLap()))
                    throw new SecurityException("Chỉ nha sĩ lập được đổi trạng thái phác đồ.");
                var cu=k.getTrangThai();
                boolean chuaXacNhan=cu==TrangThaiKeHoach.NHAP||cu==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI;
                boolean tamDung=cu==TrangThaiKeHoach.DANG_THUC_HIEN&&moi==TrangThaiKeHoach.TAM_DUNG
                        && LenhDAO.doc(c,"""
                        SELECT p.maPhieuKham FROM dbo.PhieuKham p
                        JOIN dbo.DotDieuTriPhieuKham x ON x.maPhieuKham=p.maPhieuKham
                        JOIN dbo.DotDieuTri d ON d.maDot=x.maDot
                        WHERE d.maKHDT=? AND p.trangThaiKham='DANG_KHAM'
                        """,r->r.getString(1),ma).isEmpty();
                boolean tiepTuc=cu==TrangThaiKeHoach.TAM_DUNG&&moi==TrangThaiKeHoach.DANG_THUC_HIEN;
                if (!(chuaXacNhan&&moi==TrangThaiKeHoach.DA_HUY||tamDung||tiepTuc))
                    throw new IllegalArgumentException("Trạng thái này không phù hợp với tiến độ hoặc phác đồ đang có lượt khám.");
                if (LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET trangThai=?,capNhat=? WHERE maKHDT=?",
                        moi,java.time.LocalDateTime.now(dongHo),ma)!=1) throw new SQLException("Phác đồ vừa thay đổi.");
                if(chuaXacNhan&&moi==TrangThaiKeHoach.DA_HUY&&GiaoDichDAO.coDotNhieuLuot(c))
                    new ChiTietPhieuKhamDAO().khoiPhucPhiRieng(c,ma);
                c.commit();
            } catch (SQLException|RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static void doDai(String s,int gioiHan,String ten) {
        if (s!=null&&s.length()>gioiHan) throw new IllegalArgumentException(ten+" tối đa "+gioiHan+" ký tự.");
    }
    public KeHoachDieuTri luu(String maPhieu,KeHoachDieuTri input)throws SQLException,IOException {
        final KeHoachDieuTri k=new KeHoachDieuTri(input);
        kiemTra(k);
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                var p=kham.khoaPhieuDangKham(c,maPhieu);
                kham.kiemTraTrongCa(c,p);
                var ds=dao.lay(c,p.getBenhNhan().getMaBN());
                KeHoachDieuTri cu=null;
                for(var x:ds)if(x.getMaKHDT().equals(k.getMaKHDT()))cu=x;
                boolean them=k.getMaKHDT()==null;
                if(!them&&(cu==null||!cu.getMaNhaSiLap().equals(p.getNhaSi().getMaNV())))throw new SecurityException("Chỉ nha sĩ lập được sửa kế hoạch đúng bệnh nhân.");
                if (KeHoachDieuTriDAO.coThoaThuan(c)&&(them||cu.getMaGoiDieuTri()!=null||cu.isTinhTheoDonVi()
                        ||cu.getTrangThai()==TrangThaiKeHoach.NHAP))
                    throw new IllegalArgumentException("Dùng form phác đồ V4 để tạo, sửa hoặc chuyển tư vấn.");
                if(cu!=null){
                    boolean daCoGia = GiaoDichDAO.coDotNhieuLuot(c) && new TaiChinhKeHoachDAO().soDu(c,cu.getMaBN())
                            .stream().anyMatch(s -> s.maKHDT().equals(k.getMaKHDT()) && s.giaThoaThuan()!=null);
                    if (daCoGia && (k.getCacDot().size()!=cu.getCacDot().size()
                            || k.getCacDot().stream().anyMatch(d->d.getMaDot()==null)))
                        throw new IllegalArgumentException("Phác đồ đã chốt giá. Không thêm đợt ngoài phân bổ.");
                    if(!Objects.equals(cu.getCapNhat(),k.getCapNhat()))throw new IllegalArgumentException("Kế hoạch vừa thay đổi. Tải lại trước khi lưu.");
                    if(cu.getTrangThai()==TrangThaiKeHoach.HOAN_THANH||cu.getTrangThai()==TrangThaiKeHoach.DA_HUY||!cu.getTrangThai().sang(k.getTrangThai()))throw new IllegalArgumentException("Chuyển trạng thái kế hoạch không hợp lệ.");
                    if(k.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN && cu.getCacDot().stream().anyMatch(d->d.getTrangThai()==TrangThaiDot.DANG_THUC_HIEN))throw new IllegalArgumentException("Còn đợt đang khám; hoàn tất lần khám trước khi dừng kế hoạch.");
                    for(var old:cu.getCacDot()){
                        var d=k.getCacDot().stream().filter(x->Objects.equals(x.getMaDot(),old.getMaDot())).findFirst().orElseThrow(()->new IllegalArgumentException("Không xóa lịch sử đợt; dùng Bỏ qua nếu chưa thực hiện."));
                        if((old.getTrangThai()!=d.getTrangThai() && !(old.getTrangThai()==TrangThaiDot.CHUA_LEN_LICH && d.getTrangThai()==TrangThaiDot.BO_QUA))||old.getThuTu()!=d.getThuTu())throw new IllegalArgumentException("Trạng thái/thứ tự đợt đã lưu không hợp lệ.");
                        if (daCoGia && old.getTrangThai()!=d.getTrangThai())
                            throw new IllegalArgumentException("Không bỏ qua đợt đã có phân bổ.");
                        if(old.getTrangThai()!=TrangThaiDot.CHUA_LEN_LICH && !cungNoiDung(old,d))throw new IllegalArgumentException("Đợt đã lên lịch/thực hiện không được đổi nội dung; giữ bằng chứng cũ.");
                        if(!Objects.equals(old.getMaPhieuKhamThucHien(),d.getMaPhieuKhamThucHien()))throw new IllegalArgumentException("Liên kết lần khám được cập nhật từ luồng khám, không sửa tay.");
                    }
                }
                else if(k.getTrangThai()!=TrangThaiKeHoach.NHAP&&k.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN)throw new IllegalArgumentException("Kế hoạch mới chỉ được nháp hoặc bắt đầu.");
                if (k.getTrangThai()==TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI)
                    throw new IllegalArgumentException("Dùng form V4 để chuyển tư vấn.");
                for(var d:k.getCacDot()){
                    if(d.getMaDot()!=null&&(cu==null||cu.getCacDot().stream().noneMatch(x->x.getMaDot().equals(d.getMaDot()))))throw new IllegalArgumentException("Đợt không thuộc kế hoạch.");
                    if(d.getMaDot()==null&&(d.getMaPhieuKhamThucHien()!=null||d.getTrangThai()!=TrangThaiDot.CHUA_LEN_LICH))throw new IllegalArgumentException("Đợt mới chưa có lần khám thực tế.");
                    var dv=d.getDichVuDuKien();
                    if (new HashSet<>(dv).size()!=dv.size()) throw new IllegalArgumentException("Dịch vụ dự kiến bị trùng.");
                    for (String ma : dv)
                        if (new DichVuDAO().timTheoMa(c,ma)==null) throw new IllegalArgumentException("Không tìm thấy dịch vụ dự kiến.");
                }
                if(k.getTrangThai()==TrangThaiKeHoach.HOAN_THANH&&k.getCacDot().stream().anyMatch(d->d.getTrangThai()!=TrangThaiDot.HOAN_THANH&&d.getTrangThai()!=TrangThaiDot.BO_QUA))throw new IllegalArgumentException("Còn đợt chưa hoàn thành/bỏ qua.");
                if(them){
                    k.setMaKHDT("KH"+UUID.randomUUID().toString().replace("-",""));
                    k.setNgayLap(ThoiGian.bayGio());
                }
                k.setBenhNhan(p.getBenhNhan());
                k.setNhaSiLap(cu == null ? p.getNhaSi() : cu.getNhaSiLap());
                k.setPhieuKhamKhoiTao(cu == null ? p : cu.getPhieuKhamKhoiTao());
                k.setCapNhat(ThoiGian.bayGio());
                dao.luu(c,k,them);
                var out=dao.lay(c,k.getMaBN()).stream().filter(x->x.getMaKHDT().equals(k.getMaKHDT())).findFirst().orElseThrow();
                c.commit();
                return out;
            }
            catch(SQLException|RuntimeException e){
                c.rollback();
                throw e;
            }
        }
    }
    public void hoanThanh(String maPhieu, String maGoi) throws SQLException, IOException {
        try (var c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                GiaoDichDAO.canDotNhieuLuot(c);
                var p = kham.kiemTraPhieu(c,maPhieu,true);
                if (p.getTrangThaiKham()==TrangThaiKham.CHO_KHAM)
                    throw new IllegalArgumentException("Chỉ quản lý phác đồ từ lượt đã bắt đầu.");
                var plan = dao.lay(c,p.getBenhNhan().getMaBN()).stream().filter(k->k.getMaKHDT().equals(maGoi))
                        .findFirst().orElseThrow(()->new IllegalArgumentException("Phác đồ không thuộc bệnh nhân."));
                if (!plan.getMaNhaSiLap().equals(p.getNhaSi().getMaNV()))
                    throw new SecurityException("Chỉ nha sĩ lập được hoàn thành phác đồ.");
                if (plan.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN || plan.getCacDot().isEmpty()
                        || plan.getCacDot().stream().anyMatch(d->d.getTrangThai()!=TrangThaiDot.HOAN_THANH
                            && d.getTrangThai()!=TrangThaiDot.BO_QUA))
                    throw new IllegalArgumentException("Phác đồ còn đợt chưa hoàn thành.");
                if (LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET trangThai='HOAN_THANH',capNhat=? WHERE maKHDT=?",
                        ThoiGian.bayGio(),maGoi)!=1) throw new SQLException("Phác đồ vừa thay đổi.");
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
    private static boolean cungNoiDung(DotDieuTri a,DotDieuTri b){
        return Objects.equals(a.getTen(),b.getTen())&&Objects.equals(a.getNoiDung(),b.getNoiDung())&&Objects.equals(a.getDichVuDuKien(),b.getDichVuDuKien())&&a.getThoiLuong()==b.getThoiLuong()&&Objects.equals(a.getTuNgay(),b.getTuNgay())&&Objects.equals(a.getDenNgay(),b.getDenNgay())&&Objects.equals(a.getChiPhiDuKien(),b.getChiPhiDuKien())&&Objects.equals(a.getGhiChu(),b.getGhiChu());
    }
}
