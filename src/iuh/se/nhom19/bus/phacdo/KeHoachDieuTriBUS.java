package iuh.se.nhom19.bus.phacdo;
import java.sql.*;
import java.io.IOException;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.entity.khambenh.ChiTietPhieuKham;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DonViDieuTri;
import iuh.se.nhom19.entity.phacdo.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.entity.phacdo.KhoanThuKeHoach;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.dao.danhmuc.DichVuDAO;
import iuh.se.nhom19.dao.hosobenhan.SoDoRangDAO;
import iuh.se.nhom19.dao.khambenh.ChiTietPhieuKhamDAO;
import iuh.se.nhom19.dao.lichhen.DeXuatTaiKhamDAO;
import iuh.se.nhom19.dao.phacdo.BuoiDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.DonViDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.DotDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.GoiDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.KeHoachDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.TaiChinhKeHoachDAO;
import iuh.se.nhom19.dao.thanhtoan.HoaDonDAO;
import iuh.se.nhom19.bus.hosobenhan.SoDoRangBUS;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.lichhen.DeXuatTaiKhamBUS;
import iuh.se.nhom19.bus.thanhtoan.ThuNganBUS;
import iuh.se.nhom19.entity.enums.TrangThaiDot;
import iuh.se.nhom19.entity.enums.TrangThaiKeHoach;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
public class KeHoachDieuTriBUS {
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

    public static boolean laDichVuTheoDoi(DichVu d){
        return d.isDangApDung()&&d.isTheoDoiTrongPhacDo()&&d.getDonGia()!=null&&d.getDonGia().signum()==0
                &&d.getPhamVi()==DichVu.PhamVi.KHONG&&!d.tinhTheoRang();
    }

    public KeHoachDieuTri tachBuoiTheoDoi(String maPhieu,String maPhacDo,java.time.LocalDateTime phienBan,
                                         String maBuoi,String maDichVuTheoDoi)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                var p=kham.khoaPhieuDangKham(c,maPhieu);
                LenhDAO.canBang(c,"DichVu","theoDoiTrongPhacDo",DichVuDAO.SQL_THEO_DOI);
                var keHoach=dao.lay(c,p.getBenhNhan().getMaBN()).stream().filter(k->Objects.equals(k.getMaKHDT(),maPhacDo))
                        .findFirst().orElseThrow(()->new IllegalArgumentException("Phác đồ không thuộc bệnh nhân đang khám."));
                String nhaSi=p.getNhaSi().getMaNV();
                if(!nhaSi.equals(keHoach.getMaNhaSiLap()))throw new SecurityException("Chỉ nha sĩ lập phác đồ được xác nhận điều chỉnh.");
                if(!Objects.equals(phienBan,keHoach.getCapNhat())||keHoach.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN
                        ||!keHoach.isTinhTheoDonVi()||keHoach.getLucChotGia()==null||keHoach.isChoDuyetNgoaiLe())
                    throw new IllegalArgumentException("Phác đồ vừa thay đổi hoặc chưa đủ điều kiện tách buổi.");
                if(DonViDieuTriDAO.thuTheoDichVu(c,maPhacDo))
                    throw new IllegalArgumentException("Cập nhật nội dung theo dõi trong Chỉnh sửa phác đồ.");
                var lienKet=new DotDieuTriDAO().theoPhieu(c,maPhieu);
                var hienTai=new BuoiDieuTriDAO().theoPhieu(c,maPhieu);
                var cacDot=keHoach.getCacDot();
                if(cacDot.isEmpty())throw new IllegalArgumentException("Phác đồ chưa có đợt điều trị.");
                var d=cacDot.getLast();
                if(lienKet==null||hienTai==null||!d.getMaDot().equals(lienKet.maDot())||!d.getMaDot().equals(hienTai.maDot())
                        ||d.getTrangThai()!=TrangThaiDot.DANG_THUC_HIEN||d.isChoXacNhanPhatSinh()||d.getCacBuoi().size()<2)
                    throw new IllegalArgumentException("Chỉ tách buổi chưa bắt đầu của đợt cuối đang mở trên phiếu này.");
                var b=d.getCacBuoi().getLast();
                if(!Objects.equals(maBuoi,b.maBuoi())||b.maPhieuKham()!=null||b.maLH()!=null||b.ganPhieuKhoiTao())
                    throw new IllegalArgumentException("Chỉ tách buổi cuối chưa có phiếu, lịch hẹn hoặc lịch sử đặt lịch.");
                var deXuatDAO=new DeXuatTaiKhamDAO();
                var yeuCau=deXuatDAO.theoBuoi(c,maBuoi);
                if(yeuCau!=null&&(!"CHO_DAT_LICH".equals(yeuCau.trangThai())||yeuCau.maLichHieuLuc()!=null))
                    throw new IllegalArgumentException("Buổi có lịch hẹn hoặc yêu cầu đã xử lý.");
                if(!LenhDAO.doc(c,"SELECT maDX FROM dbo.DeXuatTaiKham WHERE maDotDieuTri=? AND maBuoi IS NULL",
                        r->r.getString(1),d.getMaDot()).isEmpty())
                    throw new IllegalArgumentException("Đợt có đề xuất cũ chưa gắn buổi. Cần đối soát riêng.");
                var dichVuConLai=d.getCacBuoi().subList(0,d.getCacBuoi().size()-1).stream().flatMap(x->x.dichVu().stream())
                        .collect(java.util.stream.Collectors.toSet());
                if(!dichVuConLai.containsAll(d.getDichVuDuKien()))
                    throw new IllegalArgumentException("Buổi cuối còn dịch vụ điều trị chưa được bố trí ở các buổi còn lại.");
                var tc=new TaiChinhKeHoachDAO();
                var khoan=tc.cacKhoan(c,maPhacDo).stream().filter(q->d.getMaDot().equals(q.maDotDieuTri())).findFirst().orElse(null);
                if(khoan==null||khoan.maHD()!=null||!tc.phanBoDayDu(c,maPhacDo))
                    throw new IllegalArgumentException("Đợt đã có hóa đơn hoặc chưa đủ dữ liệu chi phí đã xác nhận.");
                var dv=new DichVuDAO().timTheoMa(c,maDichVuTheoDoi);
                if(dv==null||!laDichVuTheoDoi(dv))throw new IllegalArgumentException("Chọn dịch vụ theo dõi 0 đ do Quản lý cấu hình.");
                var theoDoi=new DotDieuTri();
                theoDoi.setTen("Tái khám và theo dõi");theoDoi.setThuTu(d.getThuTu()+1);theoDoi.setSoBuoiDuKien(1);
                theoDoi.setThoiLuong(b.thoiLuong());theoDoi.setChiPhiDuKien(BigDecimal.ZERO);
                theoDoi.setDichVuDuKien(List.of(dv.getMaDV()));
                theoDoi.setBaoGia(List.of(new DongBaoGiaDieuTri(dv.getMaDV(),dv.getTenDV(),dv.getDonViTinh(),BigDecimal.ZERO,
                        1,dv.getPhamVi(),Set.of(),null)));
                var luc=java.time.LocalDateTime.now(dongHo);
                luc=luc.withNano(luc.getNano()/100*100);
                if(!luc.isAfter(keHoach.getCapNhat()))luc=keHoach.getCapNhat().plusNanos(100);
                dao.tachBuoiTheoDoi(c,d,theoDoi,b,dv.getMaDV(),nhaSi,luc);
                if(yeuCau!=null)deXuatDAO.doiDotTheoDoi(c,yeuCau.maDX(),theoDoi.getMaDot(),
                        new DichVuLichHen(dv.getMaDV(),dv.getTenDV(),dv.getThoiGianThucHien()),
                        Math.max(b.thoiLuong(),dv.getThoiGianThucHien()));
                var ketQua=dao.lay(c,p.getBenhNhan().getMaBN()).stream().filter(k->maPhacDo.equals(k.getMaKHDT())).findFirst().orElseThrow();
                c.commit();return ketQua;
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
    public List<ChiTietPhieuKham> layDichVuDaChuyen(String maPhieu,String maKHDT)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            var p=kham.kiemTraPhieu(c,maPhieu,false);
            var k=dao.lay(c,p.getBenhNhan().getMaBN()).stream().filter(x->x.getMaKHDT().equals(maKHDT)).findFirst()
                    .orElseThrow(()->new IllegalArgumentException("Phác đồ không thuộc bệnh nhân đang khám."));
            return new ChiTietPhieuKhamDAO().layTheoPhieu(c,k.getMaPhieuKhamKhoiTao()).stream()
                    .filter(d->maKHDT.equals(d.getMaKHDTBaoGom())).toList();
        }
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

    public record TuLuotKham(String maChiTiet,boolean giuPhanDaLam,List<TinhTrangRang> ghiNhan) {
        public TuLuotKham { ghiNhan=List.copyOf(ghiNhan); }
    }

    public KeHoachDieuTri luuBaoGia(String maPhieu,KeHoachDieuTri input,boolean gui,boolean phatSinh,TuLuotKham nguon)
            throws SQLException,IOException {
        var k=new KeHoachDieuTri(input);
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                LenhDAO.canBang(c,"KeHoachDieuTri","tinhTheoDonVi",KeHoachDieuTriDAO.SQL_BAO_GIA);
                var p=kham.khoaPhieuDangKham(c,maPhieu);
                boolean them=k.getMaKHDT()==null;
                if(them)LenhDAO.canBang(c,"KeHoachDieuTri","thuTheoHoaDonTong",HoaDonDAO.SQL);
                var cu=them?null:dao.lay(c,p.getBenhNhan().getMaBN()).stream()
                        .filter(x->x.getMaKHDT().equals(k.getMaKHDT())).findFirst().orElseThrow(
                                ()->new SecurityException("Phác đồ không thuộc bệnh nhân đang khám."));
                if(cu!=null&&(!cu.getMaNhaSiLap().equals(p.getNhaSi().getMaNV())
                        ||!Objects.equals(cu.getCapNhat(),k.getCapNhat())))
                    throw new IllegalArgumentException("Phác đồ thuộc nha sĩ khác hoặc vừa thay đổi. Mở lại trước khi lưu.");
                if(phatSinh){
                    if(cu==null||!cu.isTinhTheoDonVi()||cu.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN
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
                if(nguon!=null&&(phatSinh ? nguon.maChiTiet()!=null||nguon.giuPhanDaLam() : !them))
                    throw new IllegalArgumentException("Chỉ chuyển dịch vụ của lượt khám vào phác đồ mới.");
                var ctDAO=new ChiTietPhieuKhamDAO();
                var dichVuLuot=ctDAO.layTheoPhieu(c,maPhieu);
                var dongChuyen=nguon==null||nguon.maChiTiet()==null?null:dichVuLuot.stream().filter(d->
                        nguon.maChiTiet().equals(d.getMaCTPK())&&d.getMaKHDTBaoGom()==null).findFirst().orElseThrow(
                        ()->new IllegalArgumentException("Dịch vụ không thuộc phiếu hoặc đã chuyển vào phác đồ."));
                var khoiTao=cu==null||Objects.equals(maPhieu,cu.getMaPhieuKhamKhoiTao())?dichVuLuot:
                        ctDAO.layTheoPhieu(c,cu.getMaPhieuKhamKhoiTao());
                var daChuyen=new ArrayList<ChiTietPhieuKham>();
                if(cu!=null&&!phatSinh)khoiTao.stream().filter(d->cu.getMaKHDT().equals(d.getMaKHDTBaoGom()))
                        .forEach(daChuyen::add);
                if(dongChuyen!=null)daChuyen.add(dongChuyen);
                var homNay=LocalDate.now(dongHo);
                if(them&&k.getBatDau()!=null&&k.getBatDau().isBefore(homNay))
                    throw new IllegalArgumentException("Ngày bắt đầu dự kiến phải từ hôm nay trở đi.");
                var tong=capNhatBaoGia(c,k,doi,gui,daChuyen);
                k.setChoDuyetNgoaiLe(k.getCacDot().stream().flatMap(d->d.getBaoGia().stream())
                        .anyMatch(r->r.giaNgoaiLe()!=null));
                if(gui&&k.isChoDuyetNgoaiLe())
                    throw new IllegalArgumentException("Lưu nháp để Quản lý duyệt giá ngoại lệ trước khi xác nhận phác đồ.");
                if(BuoiDieuTriDAO.coBuoi(c))kiemTraCacBuoi(k,phatSinh,p.getNgayKham(),homNay,gui);
                else if(k.getCacDot().stream().anyMatch(d->!d.getCacBuoi().isEmpty()))
                    throw new IllegalArgumentException("Cần chạy "+DichVuDAO.SQL_GIA_NHOM+" trước khi lưu buổi điều trị.");
                var baoGia=k.getCacDot().stream().flatMap(d->d.getBaoGia().stream()).toList();
                var daCo=dao.lay(c,p.getBenhNhan().getMaBN()).stream().filter(x->!Objects.equals(k.getMaKHDT(),x.getMaKHDT())
                        &&x.isTinhTheoDonVi()&&x.getTrangThai()!=TrangThaiKeHoach.DA_HUY&&x.getTrangThai()!=TrangThaiKeHoach.HOAN_THANH)
                        .flatMap(x->x.getCacDot().stream()).filter(x->x.getTrangThai()!=TrangThaiDot.HOAN_THANH
                                &&x.getTrangThai()!=TrangThaiDot.BO_QUA).flatMap(x->x.getBaoGia().stream()).toList();
                if(baoGia.stream().anyMatch(r->daCo.stream().anyMatch(da->da.trungPhamVi(r.maDV(),r.rang(),r.ham()))))
                    throw new IllegalArgumentException("Phạm vi dịch vụ đã có trong phác đồ khác. Chọn đợt và buổi của phác đồ hiện có.");
                for(var d:dichVuLuot)if(d.getMaKHDTBaoGom()==null&&d!=dongChuyen&&baoGia.stream().anyMatch(r->
                        r.trungPhamVi(d.getDichVu().getMaDV(),d.getRang(),d.getPhamViHam())))
                    throw new IllegalArgumentException("Dịch vụ đã ghi tính riêng cho phạm vi này. Dùng Chuyển sang phác đồ trên dòng dịch vụ.");
                boolean giuPhanDaLam=dongChuyen!=null&&(dongChuyen.isDaThucHien()||nguon.giuPhanDaLam());
                for(var d:daChuyen){
                    boolean daLam=d.isDaThucHien()||d==dongChuyen&&giuPhanDaLam;
                    kiemTraDongChuyen(k,baoGia,d,daLam);
                    if(daLam&&(!Objects.equals(maPhieu,d.getPhieuKham().getMaPhieuKham())
                            ||new DotDieuTriDAO().theoPhieu(c,maPhieu)!=null))
                        throw new IllegalArgumentException("Phần đã làm phải được gắn đúng phiếu nguồn chưa có buổi điều trị khác.");
                }
                if(nguon!=null&&!nguon.ghiNhan().isEmpty()){
                    SoDoRangBUS.kiemTra(nguon.ghiNhan());
                    var rangBaoGia=baoGia.stream().flatMap(r->r.rang().stream()).collect(java.util.stream.Collectors.toSet());
                    if(nguon.ghiNhan().stream().anyMatch(r->!rangBaoGia.contains(r.soRangFDI())))
                        throw new IllegalArgumentException("Chỉ lưu ghi nhận răng thuộc phạm vi phác đồ.");
                    new SoDoRangDAO().luu(c,maPhieu,p.getNhaSi().getMaNV(),nguon.ghiNhan());
                }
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
                    if(gui){
                        xacNhanChiPhi(c,cu,List.of(d),tong,p,luc,true);
                        ThuNganBUS.dongBoHoaDonPhacDo(c,cu.getMaKHDT(),p.getNhaSi().getMaNV(),d.getGhiChu(),luc);
                    }
                } else {
                    if(them){
                        k.setMaKHDT("KH"+UUID.randomUUID().toString().replace("-",""));
                        k.setNgayLap(luc);
                    }
                    k.setMaBN(p.getBenhNhan().getMaBN());
                    k.setMaNhaSiLap(p.getNhaSi().getMaNV());
                    boolean dungPhieuHienTai=k.getCacDot().stream().flatMap(d->d.getCacBuoi().stream())
                            .anyMatch(BuoiDieuTri::ganPhieuKhoiTao);
                    k.setMaPhieuKhamKhoiTao(them||dungPhieuHienTai?maPhieu:cu.getMaPhieuKhamKhoiTao());
                    k.setCapNhat(luc);
                    if(k.getBatDau()==null)k.setBatDau(them?LocalDate.now(dongHo):cu.getBatDau());
                    k.setChiPhiDuKien(tong);
                    k.setTrangThai(TrangThaiKeHoach.NHAP);
                    kiemTra(k);
                    dao.luuBaoGia(c,k,them);
                    if(them)LenhDAO.ghi(c,
                            "UPDATE dbo.KeHoachDieuTri SET thuTheoHoaDonTong=1 WHERE maKHDT=?",k.getMaKHDT());
                    if(dongChuyen!=null)ctDAO.chuyenVaoPhacDo(c,maPhieu,dongChuyen.getMaCTPK(),k.getMaKHDT(),giuPhanDaLam);
                    if(gui)xacNhanChiPhi(c,k,dao.layDot(c,k.getMaKHDT()),tong,p,luc,false);
                }
                var out=dao.lay(c,p.getBenhNhan().getMaBN()).stream()
                        .filter(x->x.getMaKHDT().equals(k.getMaKHDT())).findFirst().orElseThrow();
                c.commit();
                return out;
            } catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    public KeHoachDieuTri xacNhanDaLuu(String maPhieu,String ma,java.time.LocalDateTime phienBan)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                var p=kham.khoaPhieuDangKham(c,maPhieu);
                var k=dao.lay(c,p.getBenhNhan().getMaBN()).stream().filter(x->ma.equals(x.getMaKHDT())).findFirst()
                        .orElseThrow(()->new SecurityException("Phác đồ không thuộc bệnh nhân đang khám."));
                if(!p.getNhaSi().getMaNV().equals(k.getMaNhaSiLap())||!Objects.equals(phienBan,k.getCapNhat()))
                    throw new IllegalArgumentException("Phác đồ thuộc nha sĩ khác hoặc vừa thay đổi. Mở lại trước khi xác nhận.");
                if(k.isChoDuyetNgoaiLe())throw new IllegalArgumentException("Báo giá ngoại lệ đang chờ Quản lý phê duyệt.");
                var boSung=k.getCacDot().stream().filter(DotDieuTri::isChoXacNhanPhatSinh).toList();
                boolean phatSinh=k.getTrangThai()==TrangThaiKeHoach.DANG_THUC_HIEN&&boSung.size()==1;
                if(!phatSinh&&k.getTrangThai()!=TrangThaiKeHoach.NHAP&&k.getTrangThai()!=TrangThaiKeHoach.CHO_XAC_NHAN_CHI_PHI)
                    throw new IllegalArgumentException("Phác đồ đã xác nhận hoặc đã đóng.");
                var cacDot=phatSinh?boSung:k.getCacDot().stream().filter(d->d.getTrangThai()!=TrangThaiDot.BO_QUA).toList();
                BigDecimal tong=k.isTinhTheoDonVi()?tongBaoGia(cacDot):k.getChiPhiDuKien();
                if(!k.isTinhTheoDonVi()&&tong==null&&k.getMaGoiDieuTri()!=null){
                    var goi=new GoiDieuTriDAO().tim(c,k.getMaGoiDieuTri());
                    if(goi!=null&&goi.dangApDung())tong=goi.gia();
                }
                var luc=java.time.LocalDateTime.now(dongHo);
                luc=luc.withNano(luc.getNano()/100*100);
                if(!luc.isAfter(k.getCapNhat()))luc=k.getCapNhat().plusNanos(100);
                xacNhanChiPhi(c,k,cacDot,tong,p,luc,phatSinh);
                if(phatSinh)ThuNganBUS.dongBoHoaDonPhacDo(c,k.getMaKHDT(),p.getNhaSi().getMaNV(),
                        cacDot.getFirst().getGhiChu(),luc);
                var xong=dao.lay(c,p.getBenhNhan().getMaBN()).stream().filter(x->ma.equals(x.getMaKHDT())).findFirst().orElseThrow();
                c.commit();return xong;
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    public void luuNgayDuKien(String maPhieu,String maPhacDo,String maBuoi,LocalDate ngay)
            throws SQLException,IOException {
        if(ngay==null||ngay.isBefore(LocalDate.now(dongHo)))
            throw new IllegalArgumentException("Chọn ngày dự kiến từ hôm nay trở đi.");
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                var p=kham.kiemTraPhieu(c,maPhieu,true);
                if(p.getTrangThaiKham()==TrangThaiKham.CHO_KHAM)
                    throw new IllegalArgumentException("Mở lượt đang khám hoặc đã khám để cập nhật ngày dự kiến.");
                if(p.getTrangThaiKham()==TrangThaiKham.DANG_KHAM)kham.khoaPhieuDangKham(c,maPhieu);
                var k=dao.lay(c,p.getBenhNhan().getMaBN()).stream().filter(x->maPhacDo.equals(x.getMaKHDT()))
                        .findFirst().orElseThrow(()->new IllegalArgumentException("Không tìm thấy phác đồ của bệnh nhân."));
                if(!k.getMaNhaSiLap().equals(p.getNhaSi().getMaNV())||k.getLucChotGia()==null
                        ||k.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN)
                    throw new IllegalArgumentException("Chỉ nha sĩ phụ trách được cập nhật lịch của phác đồ đang điều trị.");
                var b=new BuoiDieuTriDAO().tim(c,maBuoi);
                var d=b==null?null:k.getCacDot().stream().filter(x->x.getMaDot().equals(b.maDot())).findFirst().orElse(null);
                if(d==null||d.isChoXacNhanPhatSinh()||d.getTrangThai()==TrangThaiDot.BO_QUA
                        ||d.getTrangThai()==TrangThaiDot.HOAN_THANH||b.maPhieuKham()!=null
                        ||"DA_DEN".equals(b.trangThaiLich()))
                    throw new IllegalArgumentException("Chỉ thay đổi ngày dự kiến của buổi chưa tiếp nhận và đợt còn hiệu lực.");
                if(!Objects.equals(ngay,b.tuNgay())||b.denNgay()!=null){
                    new BuoiDieuTriDAO().capNhatNgayDuKien(c,maBuoi,ngay);
                    DeXuatTaiKhamBUS.dongBoBuoi(c,k,b,maPhieu,ngay,true,java.time.LocalDateTime.now(dongHo));
                }else if(b.maLH()==null||"DA_HUY".equals(b.trangThaiLich())){
                    DeXuatTaiKhamBUS.dongBoBuoi(c,k,b,maPhieu,ngay,true,java.time.LocalDateTime.now(dongHo));
                }
                c.commit();
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    public record DichVuChinhSua(String maBuoi,String maDVCu,DongBaoGiaDieuTri dong) {}

    public static boolean laMaBuoiNhap(String maBuoi){
        return maBuoi!=null&&maBuoi.startsWith("NHAP-");
    }

    public KeHoachDieuTri chinhSuaDaXacNhan(String maPhieu,KeHoachDieuTri nhap)throws SQLException,IOException {
        return chinhSuaDaXacNhan(maPhieu,nhap,List.of());
    }

    public KeHoachDieuTri chinhSuaDaXacNhan(String maPhieu,KeHoachDieuTri nhap,List<DichVuChinhSua> doiDichVu)
            throws SQLException,IOException {
        return chinhSuaDaXacNhan(maPhieu,nhap,doiDichVu,null);
    }

    public KeHoachDieuTri chinhSuaDaXacNhan(String maPhieu,KeHoachDieuTri nhap,List<DichVuChinhSua> doiDichVu,String lyDo)
            throws SQLException,IOException {
        if(nhap.getTen()==null||nhap.getTen().isBlank())throw new IllegalArgumentException("Nhập tên phác đồ.");
        doDai(nhap.getTen(),150,"Tên phác đồ");
        doDai(nhap.getMucTieu(),2000,"Ghi chú");
        doDai(nhap.getChanDoanLienQuan(),2000,"Chẩn đoán liên quan");
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                var p=kham.kiemTraPhieu(c,maPhieu,true);
                if(p.getTrangThaiKham()==TrangThaiKham.CHO_KHAM)
                    throw new IllegalArgumentException("Mở phiếu đang khám hoặc đã khám để chỉnh sửa phác đồ.");
                if(p.getTrangThaiKham()==TrangThaiKham.DANG_KHAM)kham.khoaPhieuDangKham(c,maPhieu);
                var ds=dao.lay(c,p.getBenhNhan().getMaBN());
                var cu=ds.stream().filter(x->Objects.equals(x.getMaKHDT(),nhap.getMaKHDT())).findFirst()
                        .orElseThrow(()->new SecurityException("Phác đồ không thuộc bệnh nhân."));
                if(!p.getNhaSi().getMaNV().equals(cu.getMaNhaSiLap())||!Objects.equals(cu.getCapNhat(),nhap.getCapNhat())
                        ||cu.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN||cu.getLucChotGia()==null)
                    throw new IllegalArgumentException("Phác đồ đã đổi, đã khóa hoặc thuộc nha sĩ khác.");
                var luc=java.time.LocalDateTime.now(dongHo);
                if(nhap.getBatDau()==null||nhap.getKetThuc()!=null&&nhap.getKetThuc().isBefore(nhap.getBatDau()))
                    throw new IllegalArgumentException("Ngày dự kiến của phác đồ không hợp lệ.");
                var dotCu=cu.getCacDot();
                if(dotCu.size()>nhap.getCacDot().size())throw new IllegalArgumentException("Giữ các đợt đã xác nhận.");
                boolean theoDichVu=DonViDieuTriDAO.thuTheoDichVu(c,cu.getMaKHDT());
                boolean themDot=dotCu.size()<nhap.getCacDot().size();
                if((themDot||!doiDichVu.isEmpty())&&(!theoDichVu||p.getTrangThaiKham()!=TrangThaiKham.DANG_KHAM))
                    throw new IllegalArgumentException("Thay đổi dịch vụ cần phiếu đang khám và phác đồ thu theo dịch vụ.");
                var donVi=theoDichVu?new DonViDieuTriDAO().theoPhacDo(c,cu.getMaKHDT()):List.<DonViDieuTri>of();
                var buoiMoi=new java.util.HashMap<String,String>();
                for(int i=0;i<dotCu.size();i++){
                    var dc=dotCu.get(i);
                    var dm=nhap.getCacDot().get(i);
                    if(!Objects.equals(dc.getMaDot(),dm.getMaDot())||!dc.getBaoGia().equals(dm.getBaoGia())
                            ||dc.getCacBuoi().size()>dm.getCacBuoi().size())
                        throw new IllegalArgumentException("Giữ nguyên đợt, báo giá đã chốt và các buổi đang liên kết.");
                    var donViDot=donVi.stream().filter(u->dc.getMaDot().equals(u.maDot())).toList();
                    capNhatBuoiTuongLai(c,cu,dc,dm,donViDot,theoDichVu,maPhieu,luc,buoiMoi);
                }

                luc=luc.withNano(luc.getNano()/100*100);
                if(!luc.isAfter(cu.getCapNhat()))luc=cu.getCapNhat().plusNanos(100);
                if(LenhDAO.ghi(c,"""
                        UPDATE dbo.KeHoachDieuTri SET ten=?,mucTieu=?,chanDoanLienQuan=?,batDau=?,ketThuc=?,capNhat=?
                        WHERE maKHDT=? AND capNhat=? AND trangThai='DANG_THUC_HIEN'
                        """,nhap.getTen().strip(),nhap.getMucTieu(),nhap.getChanDoanLienQuan(),nhap.getBatDau(),nhap.getKetThuc(),
                        luc,cu.getMaKHDT(),cu.getCapNhat())!=1)throw new IllegalArgumentException("Phác đồ vừa thay đổi.");
                if(DonViDieuTriDAO.coLuocDo(c))LenhDAO.ghi(c,"""
                        INSERT dbo.DieuChinhPhacDo(maDieuChinh,maKHDT,maNhaSi,luc,giaTruoc,giaSau,noiDung)
                        VALUES(?,?,?,?,?,?,?)
                        ""","DC"+UUID.randomUUID().toString().replace("-",""),cu.getMaKHDT(),cu.getMaNhaSiLap(),luc,
                        cu.getChiPhiDuKien(),cu.getChiPhiDuKien(),"Chỉnh sửa thông tin chung hoặc lịch dự kiến.");
                for(var doi:doiDichVu){
                    String maBuoi=doi.maBuoi();
                    if(laMaBuoiNhap(maBuoi)){
                        maBuoi=buoiMoi.get(maBuoi);
                        if(maBuoi==null||doi.maDVCu()!=null||doi.dong()==null)
                            throw new IllegalArgumentException("Dịch vụ bổ sung phải thuộc buổi mới trong phác đồ này.");
                    }
                    var dsMoi=dao.lay(c,cu.getMaBN());
                    var hienTai=dsMoi.stream().filter(k->cu.getMaKHDT().equals(k.getMaKHDT())).findFirst().orElseThrow();
                    if(doi.maDVCu()!=null){
                        xoaDongChuaThucHien(c,p,hienTai,maBuoi,doi.maDVCu());
                        dsMoi=dao.lay(c,cu.getMaBN());
                        hienTai=dsMoi.stream().filter(k->cu.getMaKHDT().equals(k.getMaKHDT())).findFirst().orElseThrow();
                    }
                    if(doi.dong()!=null)boSungTrongGiaoDich(c,p,dsMoi,hienTai,maBuoi,doi.dong(),List.of());
                    else kiemTraBuoiSauXoa(c,maBuoi);
                }
                if(themDot){
                    for(var them:nhap.getCacDot().subList(dotCu.size(),nhap.getCacDot().size()))
                        themDotDaXacNhan(c,p,cu.getMaKHDT(),them);
                }
                ThuNganBUS.dongBoHoaDonPhacDo(c,cu.getMaKHDT(),p.getNhaSi().getMaNV(),lyDo,luc);
                var moi=dao.lay(c,cu.getMaBN()).stream().filter(k->k.getMaKHDT().equals(cu.getMaKHDT())).findFirst().orElseThrow();
                c.commit();
                return moi;
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    private void capNhatBuoiTuongLai(Connection c,KeHoachDieuTri k,DotDieuTri cu,DotDieuTri moi,
                                     List<DonViDieuTri> donVi,boolean theoDichVu,String maPhieu,java.time.LocalDateTime luc,
                                     Map<String,String> buoiMoi)throws SQLException {
        var daoBuoi=new BuoiDieuTriDAO();
        var ds=moi.getCacBuoi();
        if(ds.size()>30)throw new IllegalArgumentException("Mỗi đợt có tối đa 30 buổi.");
        if(donVi.stream().filter(u->!u.daHoanThanh()).anyMatch(u->
                cu.getCacBuoi().stream().anyMatch(b->b.maPhieuKham()==null&&b.coPhamVi(u.maDV(),u.rang()))
                &&ds.stream().noneMatch(b->b.maPhieuKham()==null&&b.coPhamVi(u.maDV(),u.rang()))))
            throw new IllegalArgumentException("Giữ ít nhất một buổi cho mỗi dịch vụ chưa hoàn thành.");
        for(int i=0;i<ds.size();i++){
            var b=ds.get(i);
            var goc=i<cu.getCacBuoi().size()?cu.getCacBuoi().get(i):null;
            if(goc!=null&&!Objects.equals(goc.maBuoi(),b.maBuoi())
                    ||goc==null&&b.maBuoi()!=null&&!laMaBuoiNhap(b.maBuoi()))
                throw new IllegalArgumentException("Thứ tự hoặc mã buổi đã thay đổi.");
            var cuaBuoi=donVi.stream().filter(u->b.coPhamVi(u.maDV(),u.rang())).toList();
            boolean doiNoiDung=goc==null||!Objects.equals(goc.ten(),b.ten())||!Objects.equals(goc.ghiChu(),b.ghiChu())
                    ||goc.thoiLuong()!=b.thoiLuong()||!Objects.equals(goc.theoDoi(),b.theoDoi())
                    ||!goc.dichVu().equals(b.dichVu())||donVi.stream().anyMatch(u->goc.coPhamVi(u.maDV(),u.rang())!=b.coPhamVi(u.maDV(),u.rang()));
            if(!doiNoiDung&&Objects.equals(goc.tuNgay(),b.tuNgay()))continue;
            if(cu.isChoXacNhanPhatSinh()||Set.of(TrangThaiDot.BO_QUA,TrangThaiDot.HOAN_THANH).contains(cu.getTrangThai())
                    ||goc!=null&&(goc.maPhieuKham()!=null||"DA_DEN".equals(goc.trangThaiLich()))
                    ||b.tuNgay()!=null&&b.tuNgay().isBefore(luc.toLocalDate()))
                throw new IllegalArgumentException("Chỉ điều chỉnh buổi tương lai chưa tiếp nhận.");
            if(doiNoiDung){
                if(!theoDichVu||goc!=null&&goc.maLH()!=null&&!"DA_HUY".equals(goc.trangThaiLich()))
                    throw new IllegalArgumentException("Đổi nội dung chỉ áp dụng với buổi theo dịch vụ chưa có lịch chính thức.");
                LenhDAO.canBang(c,"BuoiDieuTri","noiDungTheoDoi",BuoiDieuTriDAO.SQL_THEO_DOI);
                if(b.ten()==null||b.ten().isBlank()||b.thoiLuong()<1||b.thoiLuong()>720
                        ||b.dichVu().isEmpty()&&b.theoDoi()==null||b.theoDoi()!=null&&b.theoDoi().ketQua()!=null)
                    throw new IllegalArgumentException("Nhập nội dung và thời lượng buổi tương lai.");
                doDai(b.ten(),150,"Tên buổi");
                doDai(b.ghiChu(),1000,"Ghi chú buổi");
                kiemTraTheoDoi(cu,b.theoDoi());
                if(cuaBuoi.stream().anyMatch(u->u.daHoanThanh()&&(goc==null||!goc.coPhamVi(u.maDV(),u.rang())))
                        ||!Set.copyOf(cuaBuoi.stream().map(DonViDieuTri::maDV).toList()).equals(Set.copyOf(b.dichVu()))
                        ||b.phamVi().stream().anyMatch(x->cuaBuoi.stream().noneMatch(u->u.maDV().equals(x.maDV())&&u.rang()==x.rang())))
                    throw new IllegalArgumentException("Chọn phạm vi đã báo giá và chưa hoàn thành cho công việc mới.");
            }
            String id=b.maBuoi();
            if(goc==null){
                id=daoBuoi.themMot(c,cu.getMaDot(),i+1,b,true);
                if(laMaBuoiNhap(b.maBuoi())&&buoiMoi.putIfAbsent(b.maBuoi(),id)!=null)
                    throw new IllegalArgumentException("Mã buổi mới bị trùng.");
                var dvDAO=new DonViDieuTriDAO();
                for(var u:cuaBuoi)dvDAO.ganBuoi(c,u.ma(),id);
            }else if(doiNoiDung)daoBuoi.suaTuongLai(c,b,donVi);
            else daoBuoi.capNhatNgayDuKien(c,id,b.tuNgay());
            var thayDoi=daoBuoi.tim(c,id);
            if(thayDoi.tuNgay()!=null)DeXuatTaiKhamBUS.dongBoBuoi(c,k,thayDoi,maPhieu,thayDoi.tuNgay(),true,luc);
            else if(goc!=null&&goc.tuNgay()!=null){
                var dxDAO=new DeXuatTaiKhamDAO();
                var dx=dxDAO.theoBuoi(c,id);
                if(dx!=null&&!dxDAO.huyDeXuatChoDat(c,dx.maDX()))
                    throw new IllegalArgumentException("Buổi đã có lịch chính thức. Chọn ngày thay thế.");
            }
        }
        if(ds.size()!=cu.getCacBuoi().size())LenhDAO.ghi(c,
                "UPDATE dbo.DotDieuTri SET soBuoiDuKien=? WHERE maDot=?",ds.size(),cu.getMaDot());
    }

    public static boolean nhanDichVuBoSung(DotDieuTri d,BuoiDieuTri b,String maPhieu,String maDV){
        if(d.isChoXacNhanPhatSinh()||!Set.of(TrangThaiDot.CHUA_LEN_LICH,TrangThaiDot.DA_LEN_LICH,
                TrangThaiDot.DANG_THUC_HIEN).contains(d.getTrangThai())||d.getChiPhiDuKien()==null
                ||d.getBaoGia().stream().anyMatch(r->maDV.equals(r.maDV())))return false;
        return maPhieu.equals(b.maPhieuKham())&&"DANG_KHAM".equals(b.trangThaiKham())
                ||b.maPhieuKham()==null&&!"DA_DEN".equals(b.trangThaiLich());
    }

    public KeHoachDieuTri boSungVaoDot(String maPhieu,String maPhacDo,String maBuoi,java.time.LocalDateTime phienBan,
                                       DongBaoGiaDieuTri input)throws SQLException,IOException {
        return boSungVaoDot(maPhieu,maPhacDo,maBuoi,phienBan,input,List.of());
    }

    public KeHoachDieuTri boSungVaoDot(String maPhieu,String maPhacDo,String maBuoi,java.time.LocalDateTime phienBan,
                                       DongBaoGiaDieuTri input,List<TinhTrangRang> ghiNhan)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                var p=kham.khoaPhieuDangKham(c,maPhieu);
                var tatCa=dao.lay(c,p.getBenhNhan().getMaBN());
                var k=tatCa.stream().filter(x->maPhacDo.equals(x.getMaKHDT())).findFirst()
                        .orElseThrow(()->new IllegalArgumentException("Phác đồ không thuộc bệnh nhân."));
                if(!p.getNhaSi().getMaNV().equals(k.getMaNhaSiLap())||!k.isTinhTheoDonVi()||k.getLucChotGia()==null
                        ||k.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN||!Objects.equals(k.getCapNhat(),phienBan)
                        ||k.getCacDot().stream().anyMatch(DotDieuTri::isChoXacNhanPhatSinh))
                    throw new IllegalArgumentException("Phác đồ đã thay đổi, chưa xác nhận hoặc thuộc nha sĩ khác.");
                if(new HoaDonDAO().maHoaDonPhacDo(c,maPhacDo)!=null)
                    throw new IllegalArgumentException("Mở Chỉnh sửa phác đồ để bổ sung dịch vụ và nhập lý do điều chỉnh hóa đơn.");
                boSungTrongGiaoDich(c,p,tatCa,k,maBuoi,input,ghiNhan);
                var moi=dao.lay(c,k.getMaBN()).stream().filter(x->maPhacDo.equals(x.getMaKHDT())).findFirst().orElseThrow();
                c.commit();
                return moi;
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    private void boSungTrongGiaoDich(Connection c,PhieuKham p,List<KeHoachDieuTri> tatCa,KeHoachDieuTri k,
                                     String maBuoi,DongBaoGiaDieuTri input,List<TinhTrangRang> ghiNhan)throws SQLException {
        var b=new BuoiDieuTriDAO().tim(c,maBuoi);
        var d=b==null?null:k.getCacDot().stream().filter(x->x.getMaDot().equals(b.maDot())).findFirst().orElse(null);
        boolean theoDichVu=DonViDieuTriDAO.thuTheoDichVu(c,k.getMaKHDT());
        if(d==null||!nhanDichVuBoSung(d,b,p.getMaPhieuKham(),input.maDV())
                ||!new TaiChinhKeHoachDAO().phanBoDayDu(c,k.getMaKHDT())
                ||!theoDichVu&&(b.maPhieuKham()==null&&(b.maLH()!=null||b.trangThaiYeuCau()!=null)||!LenhDAO.doc(c,"""
                        SELECT h.maHD FROM dbo.ChiTietHoaDonKeHoach h JOIN dbo.KhoanThuKeHoach q
                        ON h.maKhoanThu=q.maKhoanThu WHERE q.maDotDieuTri=?
                        """,r->r.getString(1),b.maDot()).isEmpty()))
            throw new IllegalArgumentException("Đợt đã khóa, buổi đã có lịch hoặc dịch vụ đã thuộc đợt.");
        if(input.donGia()==null||input.thanhTien()==null||input.giaNgoaiLe()!=null)
            throw new IllegalArgumentException("Xác nhận bổ sung cần giá danh mục hợp lệ.");
        var giaDangApDung=baoGiaDangApDung(tatCa);
        if(new ChiTietPhieuKhamDAO().layTheoPhieu(c,p.getMaPhieuKham()).stream().anyMatch(x->x.getMaKHDTBaoGom()==null
                &&input.trungPhamVi(x.getDichVu().getMaDV(),x.getRang(),x.getPhamViHam())))
            throw new IllegalArgumentException("Phạm vi này đã ghi tính riêng trong phiếu khám.");
        var nhap=new KeHoachDieuTri();
        var boSung=new DotDieuTri();
        boSung.setSoBuoiDuKien(1);boSung.setBaoGia(List.of(input));nhap.setCacDot(List.of(boSung));
        var tien=capNhatBaoGia(c,nhap,giaDangApDung,true,List.of());
        if(tien.compareTo(input.thanhTien())!=0)
            throw new IllegalArgumentException("Bảng giá vừa thay đổi. Mở lại để xác nhận tổng mới.");
        ThoiGian.kiemTraTien(k.getChiPhiDuKien().add(tien));
        var luc=java.time.LocalDateTime.now(dongHo);
        luc=luc.withNano(luc.getNano()/100*100);
        if(!luc.isAfter(k.getCapNhat()))luc=k.getCapNhat().plusNanos(100);
        var dong=boSung.getBaoGia().getFirst();
        dao.boSungVaoDot(c,k,d,b,dong,tien,luc,theoDichVu);
        if(!ghiNhan.isEmpty()){
            SoDoRangBUS.kiemTra(ghiNhan);
            if(ghiNhan.stream().anyMatch(r->!dong.rang().contains(r.soRangFDI())))
                throw new IllegalArgumentException("Chỉ lưu ghi nhận răng thuộc phạm vi bổ sung.");
            new SoDoRangDAO().luu(c,p.getMaPhieuKham(),p.getNhaSi().getMaNV(),ghiNhan);
        }
        if(theoDichVu){
            var daoBuoi=new BuoiDieuTriDAO();
            new DonViDieuTriDAO().themDong(c,d.getMaDot(),dong,List.of(daoBuoi.tim(c,maBuoi)));
            for(int rang:dong.tinhTheoRang()?dong.rang():Set.of(0))
                LenhDAO.ghi(c,"INSERT dbo.BuoiDieuTriPhamVi(maBuoi,maDV,rang,duKienHoanThanh) VALUES(?,?,?,0)",
                        maBuoi,dong.maDV(),rang);
            doiThoiLuongBuoi(c,b,phutCuaDong(c,dong));
            dongBoLichSauDoiDichVu(c,k,p.getMaPhieuKham(),maBuoi,luc);
            ghiDieuChinh(c,k,tien,luc,"Bổ sung "+dong.ten());
        }
    }

    public Set<String> dichVuDuocSua(String maPhieu,String ma)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            var p=kham.kiemTraPhieu(c,maPhieu,false);
            var k=dao.lay(c,p.getBenhNhan().getMaBN()).stream().filter(x->ma.equals(x.getMaKHDT())).findFirst()
                    .orElseThrow(()->new SecurityException("Phác đồ không thuộc bệnh nhân."));
            if(!p.getNhaSi().getMaNV().equals(k.getMaNhaSiLap())||!DonViDieuTriDAO.thuTheoDichVu(c,ma))return Set.of();
            Set<String> sua=new HashSet<>();
            var dvDAO=new DonViDieuTriDAO();
            for(var d:k.getCacDot())if(!d.isChoXacNhanPhatSinh()&&d.getTrangThai()!=TrangThaiDot.HOAN_THANH
                    &&d.getTrangThai()!=TrangThaiDot.BO_QUA)
                for(var b:d.getCacBuoi())if(coTheDoiDichVu(b,maPhieu))
                    for(String dv:b.dichVu())if(dvDAO.coTheBoDong(c,d.getMaDot(),b.maBuoi(),dv))
                        sua.add(b.maBuoi()+":"+dv);
            return Set.copyOf(sua);
        }
    }

    private static boolean coTheDoiDichVu(BuoiDieuTri b,String maPhieu){
        return b.maPhieuKham()==null&&!"DA_DEN".equals(b.trangThaiLich())
                ||maPhieu.equals(b.maPhieuKham())&&"DANG_KHAM".equals(b.trangThaiKham());
    }

    private void xoaDongChuaThucHien(Connection c,PhieuKham p,KeHoachDieuTri k,String maBuoi,String maDV)throws SQLException {
        var b=new BuoiDieuTriDAO().tim(c,maBuoi);
        var d=b==null?null:k.getCacDot().stream().filter(x->b.maDot().equals(x.getMaDot())).findFirst().orElse(null);
        var dong=d==null?null:d.getBaoGia().stream().filter(x->maDV.equals(x.maDV())).findFirst().orElse(null);
        var dvDAO=new DonViDieuTriDAO();
        if(dong==null||d.isChoXacNhanPhatSinh()||Set.of(TrangThaiDot.HOAN_THANH,TrangThaiDot.BO_QUA).contains(d.getTrangThai())
                ||!coTheDoiDichVu(b,p.getMaPhieuKham())||!dvDAO.coTheBoDong(c,d.getMaDot(),maBuoi,maDV)
                ||!LenhDAO.doc(c,"SELECT maCTPK FROM dbo.ChiTietPhieuKham WHERE maDotBaoGom=? AND maDV=?",
                        r->r.getString(1),d.getMaDot(),maDV).isEmpty())
            throw new IllegalArgumentException("Dịch vụ đã có lịch sử hoặc còn nằm ở buổi khác. Giữ dòng đã lưu.");
        var luc=lucSua(k);
        var tru=dong.thanhTien().negate();
        dvDAO.boDongChuaThucHien(c,d.getMaDot(),maBuoi,maDV);
        dao.capNhatGiaDieuChinh(c,k,d,tru,luc,"Bỏ hoặc thay "+dong.ten());
        doiThoiLuongBuoi(c,b,-phutCuaDong(c,dong));
        dongBoLichSauDoiDichVu(c,k,p.getMaPhieuKham(),maBuoi,luc);
        ghiDieuChinh(c,k,tru,luc,"Bỏ hoặc thay "+dong.ten());
    }

    private void kiemTraBuoiSauXoa(Connection c,String maBuoi)throws SQLException {
        var b=new BuoiDieuTriDAO().tim(c,maBuoi);
        if(b!=null&&b.dichVu().isEmpty()&&b.theoDoi()==null)
            throw new IllegalArgumentException("Buổi điều trị cần còn dịch vụ hoặc nội dung theo dõi.");
    }

    private static int phutCuaDong(Connection c,DongBaoGiaDieuTri dong)throws SQLException {
        var dv=new DichVuDAO().timTheoMa(c,dong.maDV());
        if(dv==null)throw new IllegalArgumentException("Không tìm thấy dịch vụ để tính thời lượng.");
        return dv.getThoiGianThucHien()*(dong.tinhTheoRang()?dong.rang().size():1);
    }

    private static void doiThoiLuongBuoi(Connection c,BuoiDieuTri b,int chenhlech)throws SQLException {
        if(b.maPhieuKham()!=null)return;
        int phut=Math.max(1,b.thoiLuong()+chenhlech);
        if(phut>720)throw new IllegalArgumentException("Thời lượng buổi vượt 720 phút.");
        LenhDAO.ghi(c,"UPDATE dbo.BuoiDieuTri SET thoiLuong=? WHERE maBuoi=?",phut,b.maBuoi());
    }

    private static void dongBoLichSauDoiDichVu(Connection c,KeHoachDieuTri k,String maPhieu,String maBuoi,
                                               java.time.LocalDateTime luc)throws SQLException {
        var b=new BuoiDieuTriDAO().tim(c,maBuoi);
        if(b.maPhieuKham()!=null||b.dichVu().isEmpty()&&b.theoDoi()==null)return;
        DeXuatTaiKhamBUS.dongBoDichVuBuoi(c,k,b,maPhieu,luc);
    }

    private void themDotDaXacNhan(Connection c,PhieuKham p,String ma,DotDieuTri input)throws SQLException {
        var ds=dao.lay(c,p.getBenhNhan().getMaBN());
        var k=ds.stream().filter(x->ma.equals(x.getMaKHDT())).findFirst().orElseThrow();
        if(input.getMaDot()!=null||k.getCacDot().stream().anyMatch(DotDieuTri::isChoXacNhanPhatSinh))
            throw new IllegalArgumentException("Hoàn tất báo giá phát sinh trước khi thêm đợt mới.");
        var them=new KeHoachDieuTri();
        var d=new DotDieuTri(input);
        them.setCacDot(List.of(d));
        var doi=baoGiaDangApDung(ds);
        BigDecimal giaDaXem=d.getBaoGia().stream().map(DongBaoGiaDieuTri::thanhTien)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
        var tien=capNhatBaoGia(c,them,doi,true,List.of());
        if(tien.compareTo(giaDaXem)!=0||d.getBaoGia().stream().anyMatch(x->x.giaNgoaiLe()!=null))
            throw new IllegalArgumentException("Bảng giá hoặc phạm vi vừa thay đổi. Xem lại tổng chi phí đợt.");
        var luc=lucSua(k);
        kiemTraCacBuoi(them,true,p.getNgayKham(),luc.toLocalDate(),true);
        ThoiGian.kiemTraTien(k.getChiPhiDuKien().add(tien));
        d.setThuTu(k.getCacDot().getLast().getThuTu()+1);
        d.setChoXacNhanPhatSinh(true);
        dao.themPhatSinh(c,k,d,luc);
        xacNhanChiPhi(c,k,List.of(d),tien,p,luc,true);
    }

    private java.time.LocalDateTime lucSua(KeHoachDieuTri k){
        var luc=java.time.LocalDateTime.now(dongHo);
        luc=luc.withNano(luc.getNano()/100*100);
        return luc.isAfter(k.getCapNhat())?luc:k.getCapNhat().plusNanos(100);
    }

    private static List<DongBaoGiaDieuTri> baoGiaDangApDung(List<KeHoachDieuTri> ds){
        return ds.stream().filter(k->k.getTrangThai()!=TrangThaiKeHoach.DA_HUY&&k.getTrangThai()!=TrangThaiKeHoach.HOAN_THANH)
                .flatMap(k->k.getCacDot().stream()).filter(d->d.getTrangThai()!=TrangThaiDot.BO_QUA
                        &&d.getTrangThai()!=TrangThaiDot.HOAN_THANH).flatMap(d->d.getBaoGia().stream()).toList();
    }

    private static BigDecimal tongBaoGia(List<DotDieuTri> ds){
        BigDecimal tong=BigDecimal.ZERO;
        for(var d:ds){
            if(d.getBaoGia().isEmpty()||d.getBaoGia().stream().anyMatch(r->r.thanhTien()==null)||d.getChiPhiDuKien()==null)
                throw new IllegalArgumentException("Phác đồ chưa đủ giá cấu hình để xác nhận.");
            var theoDong=d.getBaoGia().stream().map(DongBaoGiaDieuTri::thanhTien).reduce(BigDecimal.ZERO,BigDecimal::add);
            if(theoDong.compareTo(d.getChiPhiDuKien())!=0)throw new IllegalArgumentException("Chi phí đợt chưa khớp báo giá.");
            tong=tong.add(theoDong);
        }
        return tong;
    }

    private void xacNhanChiPhi(Connection c,KeHoachDieuTri k,List<DotDieuTri> cacDot,BigDecimal tong,PhieuKham p,
                              java.time.LocalDateTime luc,boolean phatSinh)throws SQLException {
        if(tong==null||tong.signum()<0||!phatSinh&&tong.signum()==0||cacDot.isEmpty())
            throw new IllegalArgumentException("Phác đồ cần ít nhất một đợt có giá hợp lệ. Dịch vụ theo dõi được bao gồm ở đợt điều trị đã tính phí.");
        ThoiGian.kiemTraTien(tong);
        var phanBo=new LinkedHashMap<String,BigDecimal>();
        BigDecimal tongDot=BigDecimal.ZERO;
        for(var d:cacDot){
            BigDecimal gia=k.isTinhTheoDonVi()||k.getMaGoiDieuTri()==null?d.getChiPhiDuKien():d.getSoTienDeXuat();
            if(gia==null&&cacDot.size()==1)gia=tong;
            if(gia==null||gia.signum()<0||gia.stripTrailingZeros().scale()>0)
                throw new IllegalArgumentException("Mỗi đợt cần có giá hoặc phần phân bổ hợp lệ.");
            phanBo.put(d.getMaDot(),gia);tongDot=tongDot.add(gia);
        }
        if(tongDot.compareTo(tong)!=0)throw new IllegalArgumentException("Tổng phân bổ theo đợt phải khớp giá phác đồ.");
        String nv=p.getNhaSi().getMaNV();
        var tc=new TaiChinhKeHoachDAO();
        if(!phatSinh&&!tc.cacKhoan(c,k.getMaKHDT()).isEmpty())throw new IllegalArgumentException("Phác đồ đã có phân bổ tài chính.");
        boolean theoDichVu=phatSinh?DonViDieuTriDAO.thuTheoDichVu(c,k.getMaKHDT()):
                DonViDieuTriDAO.coLuocDo(c)&&cacDot.stream().allMatch(d->!d.getBaoGia().isEmpty()&&!d.getCacBuoi().isEmpty());
        if(HoaDonDAO.thuTheoHoaDonTong(c,k.getMaKHDT())&&!theoDichVu)
            throw new IllegalArgumentException("Hóa đơn tổng cần có dịch vụ và buổi được phân bổ cho từng đợt.");
        if(theoDichVu){
            if(cacDot.stream().flatMap(d->d.getCacBuoi().stream()).anyMatch(b->b.dichVu().isEmpty()&&b.theoDoi()==null))
                throw new IllegalArgumentException("Chọn dịch vụ hoặc nội dung theo dõi cho từng buổi trước khi xác nhận.");
            if(!phatSinh)LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET thuTheoDichVu=1 WHERE maKHDT=?",k.getMaKHDT());
            var dvDAO=new DonViDieuTriDAO();
            for(var d:dao.layDot(c,k.getMaKHDT())) if(phanBo.containsKey(d.getMaDot()))dvDAO.taoTheoBaoGia(c,d);
        }
        else for(var d:cacDot)if(phanBo.get(d.getMaDot()).signum()>0)
            tc.themKhoan(c,new KhoanThuKeHoach("KT"+UUID.randomUUID().toString().replace("-",""),k.getMaKHDT(),d.getMaDot(),
                    d.getThuTu(),d.getTen().substring(0,Math.min(d.getTen().length(),150)),phanBo.get(d.getMaDot()),
                    LocalDate.now(dongHo),null,null,null));
        if(phatSinh){
            dao.xacNhanPhatSinh(c,cacDot.getFirst(),nv,luc,null);
            if(theoDichVu)ghiDieuChinh(c,k,tong,luc,"Xác nhận đợt bổ sung "+cacDot.getFirst().getTen());
            chuyenLichDuKien(c,k,cacDot,p.getMaPhieuKham(),luc);
            return;
        }
        dao.xacNhanPhacDo(c,k.getMaKHDT(),nv,luc,tong,phanBo);
        var ct=new ChiTietPhieuKhamDAO();
        var b=cacDot.stream().flatMap(d->d.getCacBuoi().stream()).filter(BuoiDieuTri::ganPhieuKhoiTao).findFirst().orElse(null);
        String maPhieu=p.getMaPhieuKham();
        if(k.getMaPhieuKhamKhoiTao()!=null&&ct.layTheoPhieu(c,k.getMaPhieuKhamKhoiTao()).stream().anyMatch(d->
                k.getMaKHDT().equals(d.getMaKHDTBaoGom())&&d.dangChoPhacDo()&&d.isDaThucHien())
                &&(b==null||!Objects.equals(k.getMaPhieuKhamKhoiTao(),maPhieu)))
            throw new IllegalArgumentException("Mở phiếu nguồn để gắn phần đã thực hiện vào buổi đầu.");
        if(b!=null&&Objects.equals(k.getMaPhieuKhamKhoiTao(),maPhieu)){
            var dotDAO=new DotDieuTriDAO();
            var d=dotDAO.tim(c,b.maDot());
            dotDAO.ganPhieu(c,d,maPhieu);
            new BuoiDieuTriDAO().ganPhieu(c,b.maBuoi(),maPhieu);
            ct.ganDongDaLam(c,maPhieu,k.getMaKHDT(),b.maDot());
        }
        if(GiaoDichDAO.coDotNhieuLuot(c))ct.boDongChiDinhDaXacNhan(c,k.getMaKHDT());
        chuyenLichDuKien(c,k,cacDot,maPhieu,luc);
    }

    private void ghiDieuChinh(Connection c,KeHoachDieuTri k,BigDecimal chenhlech,java.time.LocalDateTime luc,String noiDung)
            throws SQLException {
        LenhDAO.ghi(c,"""
                INSERT dbo.DieuChinhPhacDo(maDieuChinh,maKHDT,maNhaSi,luc,giaTruoc,giaSau,noiDung)
                VALUES(?,?,?,?,?,?,?)
                ""","DC"+UUID.randomUUID().toString().replace("-",""),k.getMaKHDT(),k.getMaNhaSiLap(),luc,
                k.getChiPhiDuKien(),k.getChiPhiDuKien().add(chenhlech),noiDung);
    }

    private void chuyenLichDuKien(Connection c,KeHoachDieuTri k,List<DotDieuTri> cacDot,String maPhieu,
                                java.time.LocalDateTime luc)throws SQLException {
        var buoiDAO=new BuoiDieuTriDAO();
        for(var d:cacDot)for(var b:buoiDAO.theoDot(c,d.getMaDot())){
            if(b.ganPhieuKhoiTao()||b.maPhieuKham()!=null||b.tuNgay()==null)continue;
            if(b.tuNgay().isBefore(luc.toLocalDate()))
                throw new IllegalArgumentException("Cập nhật ngày dự kiến đã qua của buổi "+b.ten()+" trước khi xác nhận.");
            DeXuatTaiKhamBUS.dongBoBuoi(c,k,b,maPhieu,b.tuNgay(),false,luc);
        }
    }

    private static void kiemTraDongChuyen(KeHoachDieuTri k,List<DongBaoGiaDieuTri> baoGia,ChiTietPhieuKham d,boolean daLam){
        String maDV=d.getDichVu().getMaDV();
        var dotDau=k.getCacDot().getFirst();
        if(daLam&&(dotDau.getCacBuoi().isEmpty()||!dotDau.getCacBuoi().getFirst().ganPhieuKhoiTao()
                ||!dotDau.getCacBuoi().getFirst().dichVu().contains(maDV)))
            throw new IllegalArgumentException("Đưa phần đã làm vào buổi đầu dùng phiếu hiện tại.");
        var phamVi=(daLam?dotDau.getBaoGia():baoGia).stream().filter(r->maDV.equals(r.maDV())).toList();
        boolean du=d.getRang().isEmpty()?phamVi.stream().anyMatch(r->r.rang().isEmpty()
                &&Objects.equals(r.ham(),d.getPhamViHam())&&r.soLuong()>=d.getSoLuong()):
                d.getRang().stream().allMatch(n->phamVi.stream().anyMatch(r->r.rang().contains(n)));
        if(!du)throw new IllegalArgumentException("Giữ đủ phạm vi dịch vụ đã chuyển trong báo giá. Phần đã làm phải nằm ở đợt đầu.");
    }

    private BigDecimal capNhatBaoGia(Connection c,KeHoachDieuTri k,List<DongBaoGiaDieuTri> daBaoGia,boolean gui,
                                   List<ChiTietPhieuKham> daChuyen)
            throws SQLException {
        doDai(k.getMucTieu(),2000,"Mục tiêu / ghi chú");
        if(k.getCacDot().isEmpty())throw new IllegalArgumentException("Thêm ít nhất một đợt điều trị.");
        var daPhanBo=new ArrayList<>(daBaoGia);
        var danhMuc=new DichVuDAO();
        BigDecimal tong=BigDecimal.ZERO;
        int thuTu=0;
        for(var d:k.getCacDot()){
            d.setThuTu(++thuTu);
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
                if(dv.isMotLanCoDinh()&&(r.soLuong()!=1||!r.rang().isEmpty()||r.ham()!=null))
                    throw new IllegalArgumentException(dv.getTenDV()+" tính 1 lần, không chọn phạm vi.");
                if(r.rang().stream().anyMatch(n->!TinhTrangRang.hopLe(n)))throw new IllegalArgumentException("Răng FDI không hợp lệ.");
                KhamBenhBUS.kiemTraPhamVi(dv,r.rang(),r.ham());
                if(daPhanBo.stream().anyMatch(cu->cu.trungPhamVi(dv.getMaDV(),r.rang(),r.ham())))
                    throw new IllegalArgumentException(dv.getTenDV()+" cho phạm vi đã được đưa vào báo giá. Chia phạm vi hoặc thêm buổi trong đợt đã có.");
                int sl=dv.tinhTheoRang()?r.rang().size():r.soLuong();
                if(dv.laChinhNha()&&dv.getPhamVi().hamCoDinh()!=null&&sl!=1)
                    throw new IllegalArgumentException("Gói chỉnh nha theo hàm có số lượng 1.");
                if(sl<1||sl>32)throw new IllegalArgumentException("Số lượng dịch vụ từ 1 đến 32.");
                var donGia=dv.getDonGia();
                Map<Integer,BigDecimal> giaRang;
                String lyDo=null;
                if(r.giaNgoaiLe()!=null){
                    LenhDAO.canBang(c,"DichVu","giaTheoNhomRang",DichVuDAO.SQL_GIA_NHOM);
                    if(dv.laChinhNha()||!dv.tinhTheoRang()||r.lyDoNgoaiLe()==null||r.lyDoNgoaiLe().isBlank())
                        throw new IllegalArgumentException("Giá đề xuất theo răng cần lý do.");
                    doDai(r.lyDoNgoaiLe(),1000,"Lý do đề xuất giá");
                    donGia=r.giaNgoaiLe();
                    final BigDecimal gia=donGia;
                    giaRang=new TreeMap<>();
                    for(int n:r.rang())giaRang.put(n,gia);
                    lyDo=r.lyDoNgoaiLe().trim();
                } else {
                    giaRang=dv.giaRangDaCauHinh(r.rang());
                    var giaHienTai=new DongBaoGiaDieuTri(dv.getMaDV(),dv.getTenDV(),dv.getDonViTinh(),
                            dv.isGiaTheoNhomRang()&&giaRang.size()<r.rang().size()?null:donGia,sl,
                            dv.getPhamVi(),r.rang(),r.ham(),giaRang,null,null).giuGiaDaGhi(daChuyen);
                    giaRang=giaHienTai.giaRang();
                    donGia=giaHienTai.donGia();
                    if(donGia!=null&&!giaRang.isEmpty()){
                        if(r.donGia()!=null&&!r.giaRang().isEmpty()&&(r.giaRang().size()!=giaRang.size()||giaRang.entrySet().stream()
                                .anyMatch(x->!r.giaRang().containsKey(x.getKey())||r.giaRang().get(x.getKey()).compareTo(x.getValue())!=0)))
                            throw new IllegalArgumentException("Giá nhóm răng vừa đổi. Mở lại form để kiểm tra báo giá.");
                    } else if(donGia!=null&&r.donGia()!=null&&r.donGia().compareTo(donGia)!=0)
                        throw new IllegalArgumentException("Đơn giá vừa đổi. Mở lại form để kiểm tra báo giá.");
                    if(donGia!=null&&donGia.signum()==0&&!dv.isTheoDoiTrongPhacDo())donGia=null;
                }
                if(donGia==null){
                    if(gui)throw new IllegalArgumentException("Chưa có giá cấu hình cho "+dv.getTenDV()+".");
                    if(!dao.coBanNhapChuaGia(c))
                        throw new IllegalArgumentException("Cần chạy 16_BAN_NHAP_PHAC_DO_CHUA_DU_GIA.sql để lưu bản nháp chưa có giá.");
                } else if(donGia.signum()<0||donGia.signum()==0&&!dv.isTheoDoiTrongPhacDo()||donGia.stripTrailingZeros().scale()>0)
                    throw new IllegalArgumentException("Dịch vụ cần có đơn giá VND nguyên dương.");
                tien(donGia);
                var snapshot=new DongBaoGiaDieuTri(dv.getMaDV(),dv.getTenDV(),dv.getDonViTinh(),donGia,sl,
                        dv.getPhamVi(),r.rang(),r.ham(),giaRang,r.giaNgoaiLe(),lyDo);
                daPhanBo.add(snapshot);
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

    private void kiemTraCacBuoi(KeHoachDieuTri k,boolean phatSinh,LocalDate ngayKham,LocalDate homNay,boolean xacNhan){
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
                if((xacNhan&&b.dichVu().isEmpty()&&b.theoDoi()==null)||!d.getDichVuDuKien().containsAll(b.dichVu())
                        ||new HashSet<>(b.dichVu()).size()!=b.dichVu().size())
                    throw new IllegalArgumentException("Chọn dịch vụ của đợt cho từng buổi.");
                for(var pv:b.phamVi()){
                    var dong=d.getBaoGia().stream().filter(r->pv.maDV().equals(r.maDV())).findFirst().orElse(null);
                    if(dong==null||!b.dichVu().contains(pv.maDV())
                            ||(dong.tinhTheoRang()?!dong.rang().contains(pv.rang()):pv.rang()!=0))
                        throw new IllegalArgumentException("Phạm vi buổi không thuộc dòng báo giá.");
                }
                kiemTraTheoDoi(d,b.theoDoi());
                daLen.addAll(b.dichVu());
                if(b.ganPhieuKhoiTao()&&(i!=1||d.getThuTu()!=1||phatSinh||++khoiTao>1))
                    throw new IllegalArgumentException("Chỉ buổi đầu của đợt 1 được gắn với phiếu hiện tại.");
                if(b.ganPhieuKhoiTao()&&k.getBatDau()!=null&&k.getBatDau().isAfter(homNay))
                    throw new IllegalArgumentException("Chọn ngày bắt đầu hôm nay để dùng phiếu hiện tại.");
                buoiDaKiemTra.add(b.ganPhieuKhoiTao()?b.voiNgayDuKien(ngayKham):b);
            }
            d.setCacBuoi(buoiDaKiemTra);
            if(xacNhan&&!daLen.containsAll(d.getDichVuDuKien()))
                throw new IllegalArgumentException("Mỗi dịch vụ báo giá phải nằm trong ít nhất một buổi.");
        }
    }

    private void kiemTraTheoDoi(DotDieuTri d,BuoiDieuTri.TheoDoi td){
        if(td==null)return;
        doDai(td.noiDung(),1000,"Nội dung theo dõi");
        if(td.noiDung()==null||td.noiDung().isBlank()&&td.thamChieu().isEmpty())
            throw new IllegalArgumentException("Nhập nội dung hoặc chọn phạm vi theo dõi.");
        var daChon=new HashSet<List<Object>>();
        for(var ref:td.thamChieu())
            if(!daChon.add(List.of(ref.maDV(),ref.rang()))||d.getBaoGia().stream().noneMatch(r->r.maDV().equals(ref.maDV())
                    &&(r.tinhTheoRang()?r.rang().contains(ref.rang()):ref.rang()==0)))
                throw new IllegalArgumentException("Phạm vi theo dõi không thuộc báo giá của đợt hoặc bị trùng.");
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
                k.setMaBN(p.getBenhNhan().getMaBN());
                k.setMaNhaSiLap(p.getNhaSi().getMaNV());
                k.setMaPhieuKhamKhoiTao(them?maPhieu:cu.getMaPhieuKhamKhoiTao());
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
        doiTrangThaiV4(maPhieu,ma,moi,null);
    }

    public void doiTrangThaiV4(String maPhieu,String ma,TrangThaiKeHoach moi,String lyDo) throws SQLException,IOException {
        if(moi==TrangThaiKeHoach.TAM_DUNG&&(lyDo==null||lyDo.isBlank()||lyDo.strip().length()>500))
            throw new IllegalArgumentException("Nhập lý do tạm dừng tối đa 500 ký tự.");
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
                        WHERE d.maKHDT=? AND p.trangThaiKham IN ('CHO_KHAM','DANG_KHAM')
                        """,r->r.getString(1),ma).isEmpty();
                boolean tiepTuc=cu==TrangThaiKeHoach.TAM_DUNG&&moi==TrangThaiKeHoach.DANG_THUC_HIEN;
                if (!(chuaXacNhan&&moi==TrangThaiKeHoach.DA_HUY||tamDung||tiepTuc))
                    throw new IllegalArgumentException("Trạng thái này không phù hợp với tiến độ hoặc phác đồ đang có lượt khám.");
                var luc=java.time.LocalDateTime.now(dongHo);
                String ghiChu=k.getGhiChu();
                if(tamDung){
                    String muc="Tạm dừng "+luc.toLocalDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                            +" · "+k.getMaNhaSiLap()+": "+lyDo.strip();
                    ghiChu=ghiChu==null||ghiChu.isBlank()?muc:ghiChu+"\n"+muc;
                    doDai(ghiChu,2000,"Lịch sử ghi chú phác đồ");
                }
                if (LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET trangThai=?,capNhat=?,ghiChu=? WHERE maKHDT=?",
                        moi,luc,ghiChu,ma)!=1) throw new SQLException("Phác đồ vừa thay đổi.");
                if(moi==TrangThaiKeHoach.DA_HUY)new ChiTietPhieuKhamDAO().traVePhieu(c,ma);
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
                k.setMaBN(p.getBenhNhan().getMaBN());
                k.setMaNhaSiLap(cu==null?p.getNhaSi().getMaNV():cu.getMaNhaSiLap());
                k.setMaPhieuKhamKhoiTao(cu==null?maPhieu:cu.getMaPhieuKhamKhoiTao());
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
