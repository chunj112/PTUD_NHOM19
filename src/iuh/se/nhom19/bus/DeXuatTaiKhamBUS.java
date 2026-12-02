package iuh.se.nhom19.bus;
import java.sql.*;
import java.io.IOException;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;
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
            return dao.lay(c,"WHERE dx.trangThai<>'CHO_DAT_LICH' OR (dx.trangThai='CHO_DAT_LICH' "+choDat(c)+")");
        }
    }

    private static String choDat(Connection c)throws SQLException {
        if(!GiaoDichDAO.coDotNhieuLuot(c))return "";
        return """
                      AND EXISTS(SELECT 1 FROM dbo.PhieuKham p WHERE p.maPhieuKham=dx.maPhieuKhamNguon
                        AND p.trangThaiKham='DA_KHAM')
                      AND (dx.maDotDieuTri IS NULL OR EXISTS(
                        SELECT 1 FROM dbo.DotDieuTri d JOIN dbo.KeHoachDieuTri k ON k.maKHDT=d.maKHDT
                        WHERE d.maDot=dx.maDotDieuTri AND (d.trangThai IN ('CHUA_LEN_LICH','DANG_THUC_HIEN')%s)
                          AND k.trangThai='DANG_THUC_HIEN'%s))
                    """.formatted(BuoiDieuTriDAO.coBuoi(c)?" OR (dx.maBuoi IS NOT NULL AND d.trangThai='DA_LEN_LICH')":"",
                    KeHoachDieuTriDAO.coBaoGia(c)?" AND d.choXacNhanPhatSinh=0":"")
                +(BuoiDieuTriDAO.coBuoi(c)?"""
                    AND (dx.maBuoi IS NULL OR EXISTS(SELECT 1 FROM dbo.BuoiDieuTri b
                         WHERE b.maBuoi=dx.maBuoi AND b.maPhieuKham IS NULL))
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
                int phut=buoi==null?input.thoiLuongDuKien():Math.max(buoi.thoiLuong(),QuyTacDatLich.tongPhut(ds));
                var d=new DeXuatTaiKham("DX"+UUID.randomUUID().toString().replace("-",""),p.getBenhNhan().getMaBN(),maPhieu,
                        p.getNhaSi().getMaNV(),input.maDotDieuTri(),input.tuNgay(),input.denNgay(),phut,input.lyDo(),
                        input.ghiChu(),"CHO_DAT_LICH",null,null,ds,null,null,buoi==null?null:buoi.maBuoi(),
                        buoi==null?null:buoi.ten(),null,ThoiGian.bayGio(),false);
                kiemTra(d);
                dao.them(c,d);
                c.commit();
                return d;
            }
            catch(SQLException|RuntimeException e){
                c.rollback();
                throw e;
            }
        }
    }
    /** Gọi trong transaction đặt lịch đã có khóa ứng dụng; không tự commit. */
    public static int kiemTraDat(Connection c,LichHen h,LichHen cu,int phut)throws SQLException {
        if(h.getMaDX()==null)return phut;
        var d=new DeXuatTaiKhamDAO().tim(c,h.getMaDX());
        if(d==null||(!d.trangThai().equals("CHO_DAT_LICH")&&!(cu!=null&&Objects.equals(cu.getMaDX(),d.maDX())&&d.trangThai().equals("DA_DAT_LICH"))))throw new IllegalArgumentException("Đề xuất đã được đặt hoặc không còn hiệu lực.");
        if (GiaoDichDAO.coDotNhieuLuot(c)) {
            var nguon = new PhieuKhamDAO().timTheoMa(c, d.maPhieuKhamNguon(), false);
            if (nguon == null || nguon.getTrangThaiKham() != TrangThaiKham.DA_KHAM)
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
        if(d.maDotDieuTri()!=null){
            var dot=new DotDieuTriDAO().tim(c,d.maDotDieuTri());
            if(dot==null||KeHoachDieuTriDAO.choPhatSinh(c,dot.maDot())
                    ||!dot.maBN().equals(d.maBN())||!dot.trangThaiKeHoach().equals("DANG_THUC_HIEN")
                    || !(Set.of("CHUA_LEN_LICH","DA_LEN_LICH").contains(dot.trangThaiDot())
                    || GiaoDichDAO.coDotNhieuLuot(c) && dot.trangThaiDot().equals("DANG_THUC_HIEN")))
                throw new IllegalArgumentException("Đợt không còn được phép đặt lịch.");
        }
        if(d.maBuoi()!=null){
            var b=new BuoiDieuTriDAO().tim(c,d.maBuoi());
            if(b==null||!Objects.equals(b.maDot(),d.maDotDieuTri())||b.maPhieuKham()!=null
                    ||b.maLH()!=null&&!"DA_HUY".equals(b.trangThaiLich())&&(cu==null||!b.maLH().equals(cu.getMaLH())))
                throw new IllegalArgumentException("Buổi đã có lịch hoặc phiếu khám.");
        }
        h.setMaBN(d.maBN());
        return Math.max(phut,d.thoiLuongDuKien());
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
            if(!hoanTat)ganLuot(c,p,dao.tim(c,buoi.maDot()));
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

    static void ganPhieuHen(Connection c,PhieuKham p,LichHen h)throws SQLException {
        if(h==null||h.getMaBuoiDieuTri()==null)return;
        var dao=new BuoiDieuTriDAO();
        var b=dao.tim(c,h.getMaBuoiDieuTri());
        if(b==null||!h.getMaLH().equals(b.maLH())||b.maPhieuKham()!=null)
            throw new IllegalArgumentException("Buổi điều trị của lịch không còn chờ tiếp nhận.");
        kiemTraDot(c,p,new DotDieuTriDAO().tim(c,b.maDot()));
        dao.ganPhieu(c,b.maBuoi(),p.getMaPhieuKham());
    }

    static void ganLuot(Connection c, PhieuKham p, DotDieuTriDAO.LienKet d) throws SQLException {
        kiemTraDot(c,p,d);
        new DotDieuTriDAO().ganPhieu(c,d,p.getMaPhieuKham());
    }

    private static void kiemTraDot(Connection c,PhieuKham p,DotDieuTriDAO.LienKet d)throws SQLException {
        if (d == null || KeHoachDieuTriDAO.choPhatSinh(c,d.maDot()) || !d.maBN().equals(p.getBenhNhan().getMaBN())
                || !"DANG_THUC_HIEN".equals(d.trangThaiKeHoach()) || !Set.of(
                "CHUA_LEN_LICH", "DA_LEN_LICH", "DANG_THUC_HIEN").contains(d.trangThaiDot()))
            throw new IllegalArgumentException("Đợt không thuộc bệnh nhân hoặc đã kết thúc.");
    }
}
