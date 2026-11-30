package iuh.se.nhom19.bus;
import java.sql.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;
public class TaiChinhKeHoachBUS {
    private final PhienDangNhap phien;
    private final TaiChinhKeHoachDAO dao=new TaiChinhKeHoachDAO();
    public TaiChinhKeHoachBUS(PhienDangNhap phien){
        this.phien=phien;
    }
    public List<SoDuKeHoach> theoSDT(String so)throws SQLException,IOException {
        if(so==null||!so.matches("0[0-9]{9}"))throw new IllegalArgumentException("Tìm phác đồ bằng đúng SĐT bệnh nhân.");
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var b=new BenhNhanDAO().timTheoSDT(c,so);
            return b==null?List.of():dao.soDu(c,b.getMaBN());
        }
    }
    public List<SoDuKeHoach> theoPhieu(String ma)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            var p=new KhamBenhBUS(phien).kiemTraPhieu(c,ma,false);
            return dao.soDu(c,p.getBenhNhan().getMaBN());
        }
    }
    private void quyenKeHoach(Connection c,String so,String ma)throws SQLException {
        QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
        if(so==null||!so.matches("0[0-9]{9}"))throw new IllegalArgumentException("Nhập SĐT.");
        var b=new BenhNhanDAO().timTheoSDT(c,so);
        if(b==null||dao.soDu(c,b.getMaBN()).stream().noneMatch(k->k.maKHDT().equals(ma)))throw new IllegalArgumentException("Kế hoạch không thuộc hồ sơ đang tra cứu.");
    }
    public List<KhoanThuKeHoach> cacKhoan(String so,String ma)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            quyenKeHoach(c,so,ma);
            return dao.cacKhoan(c,ma);
        }
    }
    public void chotGia(String so,String ma,BigDecimal gia)throws SQLException,IOException {
        ThoiGian.kiemTraTien(gia);
        if(gia.signum()<=0||gia.stripTrailingZeros().scale()>0)throw new IllegalArgumentException("Giá gói là số nguyên VND lớn hơn 0.");
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                quyenKeHoach(c,so,ma);
                String nv=QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
                dao.chotGia(c,ma,gia,nv);
                c.commit();
            }
            catch(SQLException|RuntimeException e){
                c.rollback();
                throw e;
            }
        }
    }
    public static void kiemTraPhanBo(BigDecimal gia,BigDecimal daPhanBo,BigDecimal them){
        ThoiGian.kiemTraTien(them);
        if(gia==null||them.signum()<=0||them.stripTrailingZeros().scale()>0||daPhanBo.add(them).compareTo(gia)>0)throw new IllegalArgumentException("Khoản thu phải là VND nguyên dương và tổng phân bổ không vượt giá thỏa thuận.");
    }
    public void themKhoan(String so,KhoanThuKeHoach q)throws SQLException,IOException {
        if(q.ten()==null||q.ten().isBlank()||q.ten().length()>150||q.thuTu()<1||q.ngayDuKien()==null||q.ghiChu()!=null&&q.ghiChu().length()>2000)throw new IllegalArgumentException("Nhập tên khoản, thứ tự dương, ngày và ghi chú hợp lệ.");
        try(var c=ConnectDB.layKetNoi()){
            c.setAutoCommit(false);
            try{
                GiaoDichDAO.khoa(c);
                quyenKeHoach(c,so,q.maKHDT());
                var du=dao.soDu(c,new BenhNhanDAO().timTheoSDT(c,so).getMaBN()).stream().filter(k->k.maKHDT().equals(q.maKHDT())).findFirst().orElseThrow();
                kiemTraPhanBo(du.giaThoaThuan(),du.daPhanBo(),q.soTien());
                if(!"DANG_THUC_HIEN".equals(dao.trangThaiKeHoach(c,q.maKHDT())))throw new IllegalArgumentException("Kế hoạch không đang thực hiện.");
                if(q.maDotDieuTri()!=null){
                    var d=new DotDieuTriDAO().tim(c,q.maDotDieuTri());
                    if(d==null||!d.maKHDT().equals(q.maKHDT())||d.trangThaiDot().equals("BO_QUA"))throw new IllegalArgumentException("Đợt thu không thuộc kế hoạch hoặc đã bỏ qua.");
                }
                dao.themKhoan(c,new KhoanThuKeHoach("KT"+UUID.randomUUID().toString().replace("-",""),q.maKHDT(),q.maDotDieuTri(),q.thuTu(),q.ten(),q.soTien(),q.ngayDuKien(),q.ghiChu(),null,null));
                c.commit();
            }
            catch(SQLException|RuntimeException e){
                c.rollback();
                throw e;
            }
        }
    }
    public List<KhoanThuKeHoach> denHan(String ma)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            QuyenBUS.kiemTra(c,phien,ChucVu.LE_TAN);
            var p=new PhieuKhamDAO().timTheoMa(c,ma,false);
            if(p==null||p.getTrangThaiKham()!=TrangThaiKham.DA_KHAM)throw new IllegalArgumentException("Chọn phiếu đã khám.");
            return dao.denHan(c,p,ThoiGian.homNay());
        }
    }
}
