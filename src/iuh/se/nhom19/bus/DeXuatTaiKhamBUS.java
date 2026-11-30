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
        this.phien=phien;
        kham=new KhamBenhBUS(phien);
    }
    public List<DeXuatTaiKham> timSDT(String sdt)throws SQLException,IOException {
        if(sdt==null||!sdt.matches("0[0-9]{9}"))throw new IllegalArgumentException("Nhập đúng 10 số điện thoại bệnh nhân.");
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            return dao.lay(c,"WHERE bn.soDienThoai=? AND dx.trangThai='CHO_DAT_LICH'",sdt);
        }
    }
    public List<DeXuatTaiKham> theoPhieu(String ma)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            var p=kham.kiemTraPhieu(c,ma,false);
            return dao.lay(c,"WHERE dx.maBN=?",p.getBenhNhan().getMaBN());
        }
    }
    public static void kiemTra(DeXuatTaiKham d){
        if(d==null||d.tuNgay()==null||d.tuNgay().isBefore(ThoiGian.homNay())||d.denNgay()!=null&&d.denNgay().isBefore(d.tuNgay()))throw new IllegalArgumentException("Khoảng ngày tái khám không hợp lệ.");
        if(d.lyDo()==null||d.lyDo().isBlank()||d.lyDo().length()>1000||d.ghiChu()!=null&&d.ghiChu().length()>2000)throw new IllegalArgumentException("Nhập lý do tối đa 1000; ghi chú tối đa 2000 ký tự.");
        int phut=QuyTacDatLich.tongPhut(d.dichVu());
        if(d.thoiLuongDuKien()<phut||d.thoiLuongDuKien()>720)throw new IllegalArgumentException("Thời lượng cần đủ dịch vụ và tối đa 720 phút.");
    }
    public DeXuatTaiKham tao(String maPhieu,DeXuatTaiKham input)throws SQLException,IOException {
        kiemTra(input);
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                var p=kham.kiemTraPhieu(c,maPhieu,true);
                if(p.getTrangThaiKham()==TrangThaiKham.CHO_KHAM)throw new IllegalArgumentException("Bắt đầu khám trước khi đề xuất tái khám.");
                if(input.maDotDieuTri()!=null){
                    var dot=new DotDieuTriDAO().tim(c,input.maDotDieuTri());
                    if(dot==null||!dot.maBN().equals(p.getBenhNhan().getMaBN())||!dot.trangThaiKeHoach().equals("DANG_THUC_HIEN")||!dot.trangThaiDot().equals("CHUA_LEN_LICH"))throw new IllegalArgumentException("Chọn đợt chưa lên lịch của kế hoạch đang thực hiện đúng bệnh nhân.");
                    if(dao.coDeXuat(c,input.maDotDieuTri()))throw new IllegalArgumentException("Đợt đã có đề xuất tái khám.");
                }
                List<DichVuLichHen> ds=new ArrayList<>();
                for(var dv:input.dichVu()){
                    var dm=new DichVuDAO().timTheoMa(c,dv.getMaDV());
                    if(dm==null||!dm.isDangApDung())throw new IllegalArgumentException("Dịch vụ dự kiến không còn áp dụng.");
                    ds.add(new DichVuLichHen(dm.getMaDV(),dm.getTenDV(),dm.getThoiGianThucHien()));
                }
                var d=new DeXuatTaiKham("DX"+UUID.randomUUID().toString().replace("-",""),p.getBenhNhan().getMaBN(),maPhieu,p.getNhaSi().getMaNV(),input.maDotDieuTri(),input.tuNgay(),input.denNgay(),input.thoiLuongDuKien(),input.lyDo(),input.ghiChu(),"CHO_DAT_LICH",null,null,ds);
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
        if(!d.soDienThoai().equals(h.getSoDienThoai())||!d.hoTen().equalsIgnoreCase(h.getHoTen())||!d.maNhaSi().equals(h.getNhaSi().getMaNV()))throw new IllegalArgumentException("Bệnh nhân/nha sĩ không khớp đề xuất.");
        if(h.getNgayHen().isBefore(d.tuNgay())||d.denNgay()!=null&&h.getNgayHen().isAfter(d.denNgay()))throw new IllegalArgumentException("Ngày hẹn ngoài khoảng đề xuất; cần trao đổi lại với nha sĩ.");
        Set<String> goc=new HashSet<>(),chon=new HashSet<>();
        d.dichVu().forEach(x->goc.add(x.getMaDV()));
        h.getDichVuDuKien().forEach(x->chon.add(x.getMaDV()));
        if(!goc.equals(chon))throw new IllegalArgumentException("Giữ đúng dịch vụ đề xuất tái khám.");
        if(d.maDotDieuTri()!=null){
            var dot=new DotDieuTriDAO().tim(c,d.maDotDieuTri());
            if(dot==null||!dot.maBN().equals(d.maBN())||!dot.trangThaiKeHoach().equals("DANG_THUC_HIEN")||!Set.of("CHUA_LEN_LICH","DA_LEN_LICH").contains(dot.trangThaiDot()))throw new IllegalArgumentException("Đợt không còn được phép đặt lịch.");
        }
        h.setMaBN(d.maBN());
        return Math.max(phut,d.thoiLuongDuKien());
    }
    public static void daDat(Connection c,LichHen h)throws SQLException {
        if(h.getMaDX()==null)return;
        new LichHenDAO().ganDeXuat(c,h);
        var dao=new DeXuatTaiKhamDAO();
        var d=dao.tim(c,h.getMaDX());
        dao.trangThai(c,h.getMaDX(),"DA_DAT_LICH");
        if(d.maDotDieuTri()!=null)new DotDieuTriDAO().trangThai(c,d.maDotDieuTri(),"DA_LEN_LICH",null);
    }
    public static void huyLich(Connection c,LichHen h)throws SQLException {
        if(h.getMaDX()==null)return;
        var dao=new DeXuatTaiKhamDAO();
        var d=dao.tim(c,h.getMaDX());
        dao.trangThai(c,h.getMaDX(),"CHO_DAT_LICH");
        if(d.maDotDieuTri()!=null)new DotDieuTriDAO().trangThai(c,d.maDotDieuTri(),"CHUA_LEN_LICH",null);
    }
    public static void kham(Connection c,PhieuKham p,boolean hoanTat)throws SQLException {
        if(p.getMaLH()==null||!GiaoDichDAO.coCot(c,"LichHen","maDX"))return;
        var dao=new DotDieuTriDAO();
        for(var d:dao.theoLich(c,p.getMaLH())){
            if(!d.maBN().equals(p.getBenhNhan().getMaBN())||!d.trangThaiKeHoach().equals("DANG_THUC_HIEN")||d.maPhieu()!=null&&!d.maPhieu().equals(p.getMaPhieuKham())||!d.trangThaiDot().equals(hoanTat?"DANG_THUC_HIEN":"DA_LEN_LICH"))throw new IllegalArgumentException("Đợt điều trị không khớp lần khám hoặc kế hoạch đã dừng.");
            dao.trangThai(c,d.maDot(),hoanTat?"HOAN_THANH":"DANG_THUC_HIEN",p.getMaPhieuKham());
        }
    }
}
