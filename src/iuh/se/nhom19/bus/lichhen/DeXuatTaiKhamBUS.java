package iuh.se.nhom19.bus.lichhen;
import java.sql.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.dao.danhmuc.DichVuDAO;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.dao.lichhen.DeXuatTaiKhamDAO;
import iuh.se.nhom19.dao.lichhen.LichHenDAO;
import iuh.se.nhom19.dao.phacdo.BuoiDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.DotDieuTriDAO;
import iuh.se.nhom19.dao.phacdo.KeHoachDieuTriDAO;
import iuh.se.nhom19.bus.hosobenhan.HoSoBenhNhanBUS;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.validation.QuyTacDatLich;
import iuh.se.nhom19.utils.time.ThoiGian;
public class DeXuatTaiKhamBUS {
    private final PhienDangNhap phien;
    private final KhamBenhBUS kham;
    private final DeXuatTaiKhamDAO dao=new DeXuatTaiKhamDAO();
    public DeXuatTaiKhamBUS(PhienDangNhap phien){
        this(phien,ThoiGian.layDongHo());
    }
    public DeXuatTaiKhamBUS(PhienDangNhap phien,java.time.Clock dongHo){
        this.phien=phien;
        kham=new KhamBenhBUS(phien,dongHo);
    }
    public List<DeXuatTaiKham> timSDT(String sdt)throws SQLException,IOException {
        if(!HoSoBenhNhanBUS.tuKhoaSDTHopLe(sdt))throw new IllegalArgumentException("Nhập từ 1 đến 10 chữ số để tìm đề xuất.");
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            return dao.goiY(c,"WHERE bn.soDienThoai LIKE ? AND dx.trangThai='CHO_DAT_LICH' "+choDat(c),30,sdt);
        }
    }

    public List<DeXuatTaiKham> danhSach()throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var daCoBuoi=new HashSet<String>();
            return dao.lay(c,"WHERE dx.trangThai<>'CHO_DAT_LICH' OR ("+dieuKienChoDat(c)+")").stream()
                    .filter(d->!"CHO_DAT_LICH".equals(d.trangThai())||d.maBuoi()==null||daCoBuoi.add(d.maBuoi())).toList();
        }
    }

    public int demChoDatLich() throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            return demChoDatLich(c);
        }
    }

    public static int demChoDatLich(Connection c) throws SQLException {
        return new DeXuatTaiKhamDAO().demChoDatLich(c,dieuKienChoDat(c));
    }

    private static String dieuKienChoDat(Connection c)throws SQLException {
        return "dx.trangThai='CHO_DAT_LICH' "+choDat(c);
    }

    public record LichDaDat(LocalDate ngay, LocalTime batDau, LocalTime ketThuc, String phong) { }

    public record LichTiepTheo(DeXuatTaiKham deXuat, LichDaDat lich) { }

    public static List<LichTiepTheo> lichTiepTheo(Connection c, PhieuKham p, String maPhacDo) throws SQLException {
        if(!GiaoDichDAO.coCot(c,"DeXuatTaiKham","maDX"))return List.of();
        var keHoach=maPhacDo==null||!BuoiDieuTriDAO.coBuoi(c)?null:
                new KeHoachDieuTriDAO().lay(c,p.getBenhNhan().getMaBN()).stream()
                        .filter(k->maPhacDo.equals(k.getMaKHDT())).findFirst().orElse(null);
        var tiepTheo=keHoach==null?null:KhamBenhBUS.buoiKeTiep(keHoach,p.getMaPhieuKham());
        var dao=new DeXuatTaiKhamDAO();
        String trangThai=" AND (dx.trangThai='DA_DAT_LICH' OR (dx.trangThai='CHO_DAT_LICH' "+choDat(c)+"))";
        var ds=tiepTheo==null
                ?dao.lay(c,"WHERE dx.maBN=? AND dx.maPhieuKhamNguon=?"+trangThai,
                        p.getBenhNhan().getMaBN(),p.getMaPhieuKham())
                :dao.lay(c,"WHERE dx.maBN=? AND ((dx.maPhieuKhamNguon=? AND dx.maDotDieuTri IS NULL) OR dx.maBuoi=?)"+trangThai,
                        p.getBenhNhan().getMaBN(),p.getMaPhieuKham(),tiepTheo.maBuoi());
        var kq=new ArrayList<LichTiepTheo>();
        for(var dx:ds){
            LichDaDat lich=null;
            if(dx.maLichHieuLuc()!=null)
                lich=LenhDAO.doc(c,"""
                        SELECT lh.ngayHen,lh.gioBatDau,lh.gioKetThuc,pc.maPhong FROM dbo.LichHen lh
                        LEFT JOIN dbo.PhanCong pc ON pc.maPC=lh.maPC WHERE lh.maLH=?
                        """,r->new LichDaDat(r.getDate(1).toLocalDate(),r.getTime(2).toLocalTime(),
                                r.getTime(3).toLocalTime(),r.getString(4)),dx.maLichHieuLuc()).stream().findFirst().orElse(null);
            if(lich!=null||"CHO_DAT_LICH".equals(dx.trangThai()))kq.add(new LichTiepTheo(dx,lich));
        }
        if(tiepTheo!=null){
            var b=tiepTheo;
            if(kq.stream().noneMatch(x->b.maBuoi().equals(x.deXuat().maBuoi()))){
                var d=new DotDieuTriDAO().tim(c,b.maDot());
                String maNhaSi=keHoach.getMaNhaSiLap();
                String tenNhaSi=LenhDAO.doc(c,"SELECT hoTen FROM dbo.NhanVien WHERE maNV=?",
                        r->r.getString(1),maNhaSi).stream().findFirst().orElse(maNhaSi);
                var choNgay=new DeXuatTaiKham(null,d.maBN(),p.getMaPhieuKham(),maNhaSi,d.maDot(),
                        b.tuNgay(),b.denNgay(),b.thoiLuong(),b.ten(),b.ghiChu(),"CHO_NGAY",
                        p.getBenhNhan().getHoTen(),p.getBenhNhan().getSoDienThoai(),List.of(),
                        d.tenKeHoach(),d.tenDot(),b.maBuoi(),b.ten(),tenNhaSi,null,false);
                kq.add(new LichTiepTheo(choNgay,null));
            }
        }
        kq.sort(Comparator.comparing((LichTiepTheo x)->!"CHO_DAT_LICH".equals(x.deXuat().trangThai()))
                .thenComparing(x->x.lich()==null?x.deXuat().tuNgay():x.lich().ngay(),Comparator.nullsLast(Comparator.naturalOrder())));
        return List.copyOf(kq);
    }

    private static String choDat(Connection c)throws SQLException {
        if(!GiaoDichDAO.coDotNhieuLuot(c))return "";
        return """
                      AND EXISTS(SELECT 1 FROM dbo.PhieuKham p WHERE p.maPhieuKham=dx.maPhieuKhamNguon
                        AND (p.trangThaiKham='DA_KHAM'%s))
                      AND (dx.maDotDieuTri IS NULL OR EXISTS(
                        SELECT 1 FROM dbo.DotDieuTri d JOIN dbo.KeHoachDieuTri k ON k.maKHDT=d.maKHDT
                        WHERE d.maDot=dx.maDotDieuTri AND (d.trangThai IN ('CHUA_LEN_LICH','DANG_THUC_HIEN')%s)
                          AND k.trangThai='DANG_THUC_HIEN'%s))
                    """.formatted(BuoiDieuTriDAO.coBuoi(c)?" OR (dx.maBuoi IS NOT NULL AND p.trangThaiKham='DANG_KHAM')":"",
                    BuoiDieuTriDAO.coBuoi(c)?" OR (dx.maBuoi IS NOT NULL AND d.trangThai='DA_LEN_LICH')":"",
                    KeHoachDieuTriDAO.coBaoGia(c)?" AND d.choXacNhanPhatSinh=0":"")
                +(BuoiDieuTriDAO.coBuoi(c)?"""
                    AND (dx.maBuoi IS NULL OR EXISTS(SELECT 1 FROM dbo.BuoiDieuTri b
                         WHERE b.maBuoi=dx.maBuoi AND b.maPhieuKham IS NULL
                         AND NOT EXISTS(SELECT 1 FROM dbo.BuoiDieuTri truoc
                             WHERE truoc.maDot=b.maDot AND truoc.thuTu<b.thuTu AND truoc.maPhieuKham IS NULL
                               AND NOT EXISTS(SELECT 1 FROM dbo.LichHen h WHERE h.maBuoiDieuTri=truoc.maBuoi
                                   AND h.trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN')))))
                    """:"");
    }
    public List<DeXuatTaiKham> theoPhieu(String ma)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            var p=kham.kiemTraPhieu(c,ma,false);
            return dao.lay(c,"WHERE dx.maBN=?",p.getBenhNhan().getMaBN());
        }
    }
    public static void kiemTra(DeXuatTaiKham d){
        if(d==null||d.tuNgay()==null||d.tuNgay().isBefore(ThoiGian.homNay()))
            throw new IllegalArgumentException("Chọn ngày tái khám gợi ý từ hôm nay trở đi.");
        if(d.denNgay()!=null&&d.denNgay().isBefore(d.tuNgay()))
            throw new IllegalArgumentException("Khoảng ngày tái khám không hợp lệ.");
        if(d.lyDo()==null||d.lyDo().isBlank()||d.lyDo().length()>1000||d.ghiChu()!=null&&d.ghiChu().length()>2000)throw new IllegalArgumentException("Nhập lý do tối đa 1000; ghi chú tối đa 2000 ký tự.");
        int phut=QuyTacDatLich.tongPhut(d.dichVu());
        if(d.thoiLuongDuKien()<phut||d.thoiLuongDuKien()>720)throw new IllegalArgumentException("Thời lượng cần đủ dịch vụ và tối đa 720 phút.");
    }

    /** Phác đồ và yêu cầu đặt lịch được lưu trong cùng transaction. */
    public static void dongBoBuoi(Connection c,KeHoachDieuTri k,BuoiDieuTri b,String maPhieuNguon,
                          java.time.LocalDate ngay,boolean suaNgay,java.time.LocalDateTime luc)throws SQLException {
        if(b.maPhieuKham()!=null||ngay==null)return;
        if(!suaNgay&&(b.ganPhieuKhoiTao()||"CHO_XAC_NHAN".equals(b.trangThaiLich())
                ||"DA_XAC_NHAN".equals(b.trangThaiLich())))return;
        var dao=new DeXuatTaiKhamDAO();
        var cu=dao.theoBuoi(c,b.maBuoi());
        if(cu!=null&&b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich())){
            if(suaNgay)dao.capNhatNgayChoDat(c,cu.maDX(),ngay,null);
            return;
        }
        var danhMuc=new DichVuDAO();
        List<DichVuLichHen> ds=new ArrayList<>();
        for(String ma:b.dichVu()){
            var dv=danhMuc.timTheoMa(c,ma);
            if(dv==null||!dv.isDangApDung())
                throw new IllegalArgumentException("Buổi "+b.ten()+" có dịch vụ đã ngừng áp dụng.");
            ds.add(new DichVuLichHen(ma,dv.getTenDV(),dv.getThoiGianThucHien()));
        }
        int phut=b.theoDoi()!=null?b.thoiLuong():Math.max(b.thoiLuong(),QuyTacDatLich.tongPhut(ds));
        String noiDung=b.noiDung()==null||b.noiDung().isBlank()?b.ten():b.noiDung();
        if(b.theoDoi()!=null&&!b.theoDoi().noiDung().isBlank()){
            noiDung+=" · "+b.theoDoi().noiDung();
            noiDung=noiDung.substring(0,Math.min(noiDung.length(),1000));
        }
        if(cu!=null){
            if(suaNgay)dao.capNhatBuoiChoDat(c,cu.maDX(),ngay,phut,noiDung,b.ghiChu(),ds);
            return;
        }
        dao.them(c,new DeXuatTaiKham("DX"+UUID.randomUUID().toString().replace("-",""),k.getMaBN(),maPhieuNguon,
                k.getMaNhaSiLap(),b.maDot(),ngay,suaNgay?null:b.denNgay(),phut,noiDung,b.ghiChu(),
                "CHO_DAT_LICH",null,null,ds,null,null,b.maBuoi(),b.ten(),null,luc,false));
    }

    public static void dongBoDichVuBuoi(Connection c,KeHoachDieuTri k,BuoiDieuTri b,String maPhieu,
                                   java.time.LocalDateTime luc)throws SQLException {
        var dao=new DeXuatTaiKhamDAO();
        var dx=dao.theoBuoi(c,b.maBuoi());
        if(dx==null){
            if(b.tuNgay()!=null)dongBoBuoi(c,k,b,maPhieu,b.tuNgay(),true,luc);
            return;
        }
        var ds=new ArrayList<DichVuLichHen>();
        var danhMuc=new DichVuDAO();
        for(String ma:b.dichVu()){
            var dv=danhMuc.timTheoMa(c,ma);
            if(dv==null)throw new IllegalArgumentException("Không tìm thấy dịch vụ trong buổi.");
            ds.add(new DichVuLichHen(ma,dv.getTenDV(),dv.getThoiGianThucHien()));
        }
        int phut=b.theoDoi()!=null?b.thoiLuong():Math.max(b.thoiLuong(),QuyTacDatLich.tongPhut(ds));
        if(phut>720)throw new IllegalArgumentException("Thời lượng buổi vượt 720 phút.");
        var lich=dx.maLichHieuLuc()==null?null:new LichHenDAO().khoaLich(c,dx.maLichHieuLuc());
        boolean canDoi=lich!=null&&java.time.Duration.between(lich.getGioBatDau(),lich.getGioKetThuc()).toMinutes()<phut;
        dao.capNhatDichVuBuoi(c,dx.maDX(),phut,canDoi,ds);
    }

    public void xoa(String maDeXuat)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                String maNV=QuyenBUS.kiemTra(c,phien,ChucVu.NHA_SI,ChucVu.LE_TAN);
                GiaoDichDAO.khoa(c);
                var d=dao.tim(c,maDeXuat);
                if(d==null)throw new IllegalArgumentException("Không tìm thấy đề xuất tái khám.");
                if(phien.getTaiKhoan().getNhanVien().getChucVu()==ChucVu.NHA_SI&&!maNV.equals(d.maNhaSi()))
                    throw new SecurityException("Chỉ Nha sĩ lập đề xuất này mới được xóa.");
                if(!dao.huyDeXuatChoDat(c,maDeXuat))
                    throw new IllegalArgumentException("Chỉ xóa được đề xuất đang chờ và chưa có lịch hẹn còn hiệu lực.");
                c.commit();
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    public DeXuatTaiKham tao(String maPhieu,DeXuatTaiKham input)throws SQLException,IOException {
        kiemTra(input);
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                var p=kham.kiemTraPhieu(c,maPhieu,true);
                if(p.getTrangThaiKham()==TrangThaiKham.CHO_KHAM)throw new IllegalArgumentException("Bắt đầu khám trước khi đề xuất tái khám.");
                if(p.getTrangThaiKham()==TrangThaiKham.DANG_KHAM&&GiaoDichDAO.coDotNhieuLuot(c))kham.khoaPhieuDangKham(c,maPhieu);
                var d=taoTrongGiaoDich(c,p,maPhieu,input);
                c.commit();
                return d;
            }
            catch(SQLException|RuntimeException e){
                c.rollback();
                throw e;
            }
        }
    }
    public static DeXuatTaiKham taoTrongGiaoDich(Connection c,PhieuKham p,String maPhieu,DeXuatTaiKham input)throws SQLException {
        kiemTra(input);
        var dao=new DeXuatTaiKhamDAO();
        var buoi=new BuoiDieuTriDAO().tim(c,input.maBuoi());
        if(input.maBuoi()!=null&&(buoi==null||!Objects.equals(buoi.maDot(),input.maDotDieuTri())
                ||buoi.maPhieuKham()!=null||buoi.maLH()!=null&&!"DA_HUY".equals(buoi.trangThaiLich())))
            throw new IllegalArgumentException("Chọn buổi chưa khám và chưa có lịch hiệu lực.");
        if(input.maDotDieuTri()!=null){
            var dot=new DotDieuTriDAO().tim(c,input.maDotDieuTri());
            if(dot==null||KeHoachDieuTriDAO.choPhatSinh(c,dot.maDot())
                    ||!dot.maBN().equals(p.getBenhNhan().getMaBN())||!dot.trangThaiKeHoach().equals("DANG_THUC_HIEN")
                    || !(dot.trangThaiDot().equals("CHUA_LEN_LICH")||buoi!=null&&dot.trangThaiDot().equals("DA_LEN_LICH")
                    || GiaoDichDAO.coDotNhieuLuot(c)
                    && dot.trangThaiDot().equals("DANG_THUC_HIEN")))
                throw new IllegalArgumentException("Chọn đợt chưa hoàn thành của phác đồ đang điều trị.");
            if(buoi==null&&!new BuoiDieuTriDAO().theoDot(c,dot.maDot()).isEmpty())
                throw new IllegalArgumentException("Chọn cụ thể buổi điều trị cần tái khám.");
            if(buoi==null?dao.coDeXuat(c,input.maDotDieuTri()):dao.coDeXuatBuoi(c,buoi.maBuoi()))
                throw new IllegalArgumentException("Đã có đề xuất tái khám cho đợt hoặc buổi này.");
        } else if(dao.coDeXuatDocLap(c,maPhieu,input.tuNgay(),input.lyDo())){
            throw new IllegalArgumentException("Phiếu này đã có đề xuất tái khám độc lập cùng ngày và lý do.");
        }
        List<DichVuLichHen> ds=new ArrayList<>();
        List<String> maDV=buoi==null?input.dichVu().stream().map(DichVuLichHen::getMaDV).toList():buoi.dichVu();
        for(String ma:maDV){
            var dm=new DichVuDAO().timTheoMa(c,ma);
            if(dm==null||!dm.isDangApDung())throw new IllegalArgumentException("Dịch vụ dự kiến không còn áp dụng.");
            ds.add(new DichVuLichHen(dm.getMaDV(),dm.getTenDV(),dm.getThoiGianThucHien()));
        }
        int phut=buoi==null?input.thoiLuongDuKien():buoi.theoDoi()!=null?buoi.thoiLuong():
                Math.max(buoi.thoiLuong(),QuyTacDatLich.tongPhut(ds));
        var d=new DeXuatTaiKham("DX"+UUID.randomUUID().toString().replace("-",""),p.getBenhNhan().getMaBN(),maPhieu,
                p.getNhaSi().getMaNV(),input.maDotDieuTri(),input.tuNgay(),input.denNgay(),phut,input.lyDo(),
                input.ghiChu(),"CHO_DAT_LICH",null,null,ds,null,null,buoi==null?null:buoi.maBuoi(),
                buoi==null?null:buoi.ten(),null,ThoiGian.bayGio(),false);
        kiemTra(d);
        dao.them(c,d);
        return d;
    }

    /** Gọi trong transaction đặt lịch đã có khóa ứng dụng; không tự commit. */
    public static int kiemTraDat(Connection c,LichHen h,LichHen cu,int phut)throws SQLException {
        if(h.getMaDX()==null)return phut;
        var d=new DeXuatTaiKhamDAO().tim(c,h.getMaDX());
        if(d==null||(!d.trangThai().equals("CHO_DAT_LICH")&&!(cu!=null&&Objects.equals(cu.getMaDX(),d.maDX())&&d.trangThai().equals("DA_DAT_LICH"))))throw new IllegalArgumentException("Đề xuất đã được đặt hoặc không còn hiệu lực.");
        if (GiaoDichDAO.coDotNhieuLuot(c)) {
            var nguon = new PhieuKhamDAO().timTheoMa(c, d.maPhieuKhamNguon(), false);
            if (nguon == null || (nguon.getTrangThaiKham()!=TrangThaiKham.DA_KHAM
                    && !(d.maBuoi()!=null&&nguon.getTrangThaiKham()==TrangThaiKham.DANG_KHAM)))
                throw new IllegalArgumentException("Chỉ đặt lịch theo đề xuất sau khi lượt khám nguồn đã hoàn tất.");
        }
        if(!d.soDienThoai().equals(h.getSoDienThoai())||!d.hoTen().equalsIgnoreCase(h.getHoTen())||!d.maNhaSi().equals(h.getNhaSi().getMaNV()))throw new IllegalArgumentException("Bệnh nhân/nha sĩ không khớp đề xuất.");
        // Khi chỉ có một ngày, tuNgay là ngày ưu tiên. Đề xuất đã lưu đủ hai đầu mút giữ giới hạn cũ.
        if(d.denNgay()!=null&&(h.getNgayHen().isBefore(d.tuNgay())||h.getNgayHen().isAfter(d.denNgay())))
            throw new IllegalArgumentException("Ngày hẹn ngoài khoảng đề xuất. Cần trao đổi lại với nha sĩ.");
        Set<String> goc=new HashSet<>(),chon=new HashSet<>();
        d.dichVu().forEach(x->goc.add(x.getMaDV()));
        h.getDichVuDuKien().forEach(x->chon.add(x.getMaDV()));
        if(!goc.equals(chon))throw new IllegalArgumentException("Giữ đúng dịch vụ đề xuất tái khám.");
        int phutDat=Math.max(phut,d.thoiLuongDuKien());
        if(d.maDotDieuTri()!=null){
            var dot=new DotDieuTriDAO().tim(c,d.maDotDieuTri());
            if(dot==null||KeHoachDieuTriDAO.choPhatSinh(c,dot.maDot())
                    ||!dot.maBN().equals(d.maBN())||!dot.trangThaiKeHoach().equals("DANG_THUC_HIEN")
                    || !(Set.of("CHUA_LEN_LICH","DA_LEN_LICH").contains(dot.trangThaiDot())
                    || GiaoDichDAO.coDotNhieuLuot(c) && dot.trangThaiDot().equals("DANG_THUC_HIEN")))
                throw new IllegalArgumentException("Đợt không còn được phép đặt lịch.");
        }
        if(d.maBuoi()!=null){
            var daoBuoi=new BuoiDieuTriDAO();
            var b=daoBuoi.tim(c,d.maBuoi());
            if(b==null||!Objects.equals(b.maDot(),d.maDotDieuTri())||b.maPhieuKham()!=null
                    ||b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich())&&(cu==null||!b.maLH().equals(cu.getMaLH())))
                throw new IllegalArgumentException("Buổi đã có lịch hoặc phiếu khám.");
            var luc=java.time.LocalDateTime.of(h.getNgayHen(),h.getGioBatDau());
            if(b.theoDoi()!=null)phutDat=d.thoiLuongDuKien();
            var ketThuc=luc.plusMinutes(phutDat);
            for(var x:daoBuoi.theoDot(c,b.maDot())){
                if(x.thuTu()==b.thuTu()||"DA_KHAM".equals(x.trangThaiKham()))continue;
                if(x.thuTu()<b.thuTu()&&x.maPhieuKham()==null
                        &&(x.ngayHen()==null||"DA_HUY".equals(x.trangThaiLich())))
                    throw new IllegalArgumentException("Đặt lịch hoặc hoàn tất buổi trước của đợt trước.");
                if(x.ngayHen()==null||"DA_HUY".equals(x.trangThaiLich()))continue;
                var lichKhac=java.time.LocalDateTime.of(x.ngayHen(),x.gioHen());
                if(x.thuTu()<b.thuTu()&&!luc.isAfter(lichKhac)||x.thuTu()>b.thuTu()&&ketThuc.isAfter(lichKhac))
                    throw new IllegalArgumentException("Giờ hẹn phải theo thứ tự các buổi của đợt.");
            }
            boolean saiThuTuDot=!LenhDAO.doc(c,"""
                    SELECT h.maLH FROM dbo.DotDieuTri d
                    JOIN dbo.DotDieuTri x ON x.maKHDT=d.maKHDT AND x.maDot<>d.maDot AND x.trangThai<>'BO_QUA'
                    JOIN dbo.BuoiDieuTri b ON b.maDot=x.maDot
                    JOIN dbo.LichHen h ON h.maBuoiDieuTri=b.maBuoi AND h.trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN')
                    WHERE d.maDot=? AND (
                        x.thuTu<d.thuTu AND (h.ngayHen>? OR h.ngayHen=? AND h.gioKetThuc>CAST(? AS time))
                        OR x.thuTu>d.thuTu AND (h.ngayHen<? OR h.ngayHen=? AND h.gioBatDau<CAST(? AS time)))
                    """,r->r.getString(1),b.maDot(),luc.toLocalDate(),luc.toLocalDate(),luc.toLocalTime(),
                    ketThuc.toLocalDate(),ketThuc.toLocalDate(),ketThuc.toLocalTime()).isEmpty();
            if(saiThuTuDot)throw new IllegalArgumentException("Giờ hẹn phải theo thứ tự các đợt của phác đồ.");
        }
        h.setMaBN(d.maBN());
        return phutDat;
    }

    public static void daSuDungBuoi(Connection c,String maBuoi)throws SQLException {
        var dao=new DeXuatTaiKhamDAO();
        var dx=dao.theoBuoi(c,maBuoi);
        if(dx!=null&&"CHO_DAT_LICH".equals(dx.trangThai()))dao.trangThai(c,dx.maDX(),"DA_HUY");
    }
    public static void daDat(Connection c,LichHen h)throws SQLException {
        if(h.getMaDX()==null)return;
        new LichHenDAO().ganDeXuat(c,h);
        var dao=new DeXuatTaiKhamDAO();
        var d=dao.tim(c,h.getMaDX());
        if(d.maBuoi()!=null)new BuoiDieuTriDAO().ganLichHen(c,d.maBuoi(),h.getMaLH());
        dao.trangThai(c,h.getMaDX(),"DA_DAT_LICH");
        if(d.maDotDieuTri()!=null && (!GiaoDichDAO.coDotNhieuLuot(c)
                || "CHUA_LEN_LICH".equals(new DotDieuTriDAO().tim(c,d.maDotDieuTri()).trangThaiDot())))
            new DotDieuTriDAO().trangThai(c,d.maDotDieuTri(),"DA_LEN_LICH",null);
    }
    public static void huyLich(Connection c,LichHen h)throws SQLException {
        if(h.getMaDX()==null)return;
        var dao=new DeXuatTaiKhamDAO();
        var d=dao.tim(c,h.getMaDX());
        dao.trangThai(c,h.getMaDX(),"CHO_DAT_LICH");
        if(d.maBuoi()!=null&&new BuoiDieuTriDAO().theoDot(c,d.maDotDieuTri()).stream()
                .anyMatch(b->b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich())))return;
        if(d.maDotDieuTri()!=null && (!GiaoDichDAO.coDotNhieuLuot(c)
                || "DA_LEN_LICH".equals(new DotDieuTriDAO().tim(c,d.maDotDieuTri()).trangThaiDot())))
            new DotDieuTriDAO().trangThai(c,d.maDotDieuTri(),"CHUA_LEN_LICH",null);
    }
    public static void kham(Connection c,PhieuKham p,boolean hoanTat)throws SQLException {
        var dao=new DotDieuTriDAO();
        var buoi=new BuoiDieuTriDAO().theoPhieu(c,p.getMaPhieuKham());
        if(buoi!=null){
            if(!hoanTat){
                kiemTraThuTuBuoi(new BuoiDieuTriDAO().theoDot(c,buoi.maDot()),buoi);
                ganLuot(c,p,dao.tim(c,buoi.maDot()));
            }
            return;
        }
        if(p.getMaLH()==null||!GiaoDichDAO.coCot(c,"LichHen","maDX"))return;
        if (GiaoDichDAO.coDotNhieuLuot(c)) {
            if (!hoanTat) for (var d : dao.theoLich(c,p.getMaLH()))
                ganLuot(c, p, d);
            return;
        }
        for(var d:dao.theoLich(c,p.getMaLH())){
            if(!d.maBN().equals(p.getBenhNhan().getMaBN())||!d.trangThaiKeHoach().equals("DANG_THUC_HIEN")||d.maPhieu()!=null&&!d.maPhieu().equals(p.getMaPhieuKham())||!d.trangThaiDot().equals(hoanTat?"DANG_THUC_HIEN":"DA_LEN_LICH"))throw new IllegalArgumentException("Đợt điều trị không khớp lần khám hoặc kế hoạch đã dừng.");
            dao.trangThai(c,d.maDot(),hoanTat?"HOAN_THANH":"DANG_THUC_HIEN",p.getMaPhieuKham());
        }
    }

    public static void ganPhieuHen(Connection c,PhieuKham p,LichHen h)throws SQLException {
        if(h==null||h.getMaBuoiDieuTri()==null)return;
        var dao=new BuoiDieuTriDAO();
        var b=dao.tim(c,h.getMaBuoiDieuTri());
        if(b==null||!h.getMaLH().equals(b.maLH())||b.maPhieuKham()!=null)
            throw new IllegalArgumentException("Buổi điều trị của lịch không còn chờ tiếp nhận.");
        kiemTraDot(c,p,new DotDieuTriDAO().tim(c,b.maDot()));
        kiemTraThuTuBuoi(dao.theoDot(c,b.maDot()),b);
        if(h.getMaDX()!=null){
            var dxDAO=new DeXuatTaiKhamDAO();
            var dx=dxDAO.tim(c,h.getMaDX());
            if(dx!=null&&dx.yeuCauDoiLich()&&java.time.Duration.between(h.getGioBatDau(),h.getGioKetThuc()).toMinutes()<dx.thoiLuongDuKien())
                throw new IllegalArgumentException("Buổi điều trị đã đổi thời lượng. Hãy đổi lịch trước khi tiếp nhận.");
            if(dx!=null&&"CHO_DAT_LICH".equals(dx.trangThai()))dxDAO.trangThai(c,dx.maDX(),"DA_DAT_LICH");
        }
        dao.ganPhieu(c,b.maBuoi(),p.getMaPhieuKham());
    }

    public static void kiemTraThuTuBuoi(List<BuoiDieuTri> ds,BuoiDieuTri b){
        if(ds.stream().anyMatch(x->x.thuTu()<b.thuTu()&&!"DA_KHAM".equals(x.trangThaiKham())))
            throw new IllegalArgumentException("Hoàn tất các buổi trước của đợt trước khi bắt đầu buổi này.");
    }

    public static void ganLuot(Connection c, PhieuKham p, DotDieuTriDAO.LienKet d) throws SQLException {
        kiemTraDot(c,p,d);
        new DotDieuTriDAO().ganPhieu(c,d,p.getMaPhieuKham());
    }

    private static void kiemTraDot(Connection c,PhieuKham p,DotDieuTriDAO.LienKet d)throws SQLException {
        if (d == null || KeHoachDieuTriDAO.choPhatSinh(c,d.maDot()) || !d.maBN().equals(p.getBenhNhan().getMaBN())
                || !"DANG_THUC_HIEN".equals(d.trangThaiKeHoach()) || !Set.of(
                "CHUA_LEN_LICH", "DA_LEN_LICH", "DANG_THUC_HIEN").contains(d.trangThaiDot()))
            throw new IllegalArgumentException("Đợt không thuộc bệnh nhân hoặc đã kết thúc.");
        if(BuoiDieuTriDAO.coBuoi(c)&&!LenhDAO.doc(c,"""
                SELECT truoc.maDot FROM dbo.DotDieuTri hienTai JOIN dbo.DotDieuTri truoc ON truoc.maKHDT=hienTai.maKHDT
                WHERE hienTai.maDot=? AND truoc.thuTu<hienTai.thuTu AND truoc.trangThai NOT IN ('HOAN_THANH','BO_QUA')
                """,r->r.getString(1),d.maDot()).isEmpty())
            throw new IllegalArgumentException("Hoàn thành các đợt trước khi bắt đầu đợt này.");
    }
}
