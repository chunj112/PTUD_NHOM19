package iuh.se.nhom19.bus;
import java.sql.*;
import java.io.IOException;
import java.util.*;
import java.math.BigDecimal;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;
public class KeHoachDieuTriBUS {
    private final KhamBenhBUS kham;
    private final KeHoachDieuTriDAO dao=new KeHoachDieuTriDAO();
    public KeHoachDieuTriBUS(PhienDangNhap phien){
        this(phien,ThoiGian.layDongHo());
    }
    public KeHoachDieuTriBUS(PhienDangNhap phien,java.time.Clock clock){
        kham=new KhamBenhBUS(phien,clock);
    }
    public List<KeHoachDieuTri> lay(String maPhieu)throws SQLException,IOException {
        try(var c=ConnectDB.layKetNoi()){
            var p=kham.kiemTraPhieu(c,maPhieu,false);
            return dao.lay(c,p.getBenhNhan().getMaBN());
        }
    }
    public static void kiemTra(KeHoachDieuTri k){
        if(k==null||k.getTen()==null||k.getTen().isBlank()||k.getTen().length()>200)throw new IllegalArgumentException("Tên kế hoạch bắt buộc, tối đa 200 ký tự.");
        if(k.getBatDau()==null||k.getKetThuc()!=null&&k.getKetThuc().isBefore(k.getBatDau()))throw new IllegalArgumentException("Ngày kế hoạch không hợp lệ.");
        tien(k.getChiPhiDuKien());
        Set<Integer> tt=new HashSet<>();
        if(k.getCacDot()==null||k.getCacDot().isEmpty())throw new IllegalArgumentException("Thêm ít nhất một đợt.");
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
                if(cu!=null){
                    if(!Objects.equals(cu.getCapNhat(),k.getCapNhat()))throw new IllegalArgumentException("Kế hoạch vừa thay đổi. Tải lại trước khi lưu.");
                    if(cu.getTrangThai()==TrangThaiKeHoach.HOAN_THANH||cu.getTrangThai()==TrangThaiKeHoach.DA_HUY||!cu.getTrangThai().sang(k.getTrangThai()))throw new IllegalArgumentException("Chuyển trạng thái kế hoạch không hợp lệ.");
                    if(k.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN && cu.getCacDot().stream().anyMatch(d->d.getTrangThai()==TrangThaiDot.DANG_THUC_HIEN))throw new IllegalArgumentException("Còn đợt đang khám; hoàn tất lần khám trước khi dừng kế hoạch.");
                    for(var old:cu.getCacDot()){
                        var d=k.getCacDot().stream().filter(x->Objects.equals(x.getMaDot(),old.getMaDot())).findFirst().orElseThrow(()->new IllegalArgumentException("Không xóa lịch sử đợt; dùng Bỏ qua nếu chưa thực hiện."));
                        if((old.getTrangThai()!=d.getTrangThai() && !(old.getTrangThai()==TrangThaiDot.CHUA_LEN_LICH && d.getTrangThai()==TrangThaiDot.BO_QUA))||old.getThuTu()!=d.getThuTu())throw new IllegalArgumentException("Trạng thái/thứ tự đợt đã lưu không hợp lệ.");
                        if(old.getTrangThai()!=TrangThaiDot.CHUA_LEN_LICH && !cungNoiDung(old,d))throw new IllegalArgumentException("Đợt đã lên lịch/thực hiện không được đổi nội dung; giữ bằng chứng cũ.");
                        if(!Objects.equals(old.getMaPhieuKhamThucHien(),d.getMaPhieuKhamThucHien()))throw new IllegalArgumentException("Liên kết lần khám được cập nhật từ luồng khám, không sửa tay.");
                    }
                }
                else if(k.getTrangThai()!=TrangThaiKeHoach.NHAP&&k.getTrangThai()!=TrangThaiKeHoach.DANG_THUC_HIEN)throw new IllegalArgumentException("Kế hoạch mới chỉ được nháp hoặc bắt đầu.");
                for(var d:k.getCacDot()){
                    if(d.getMaDot()!=null&&(cu==null||cu.getCacDot().stream().noneMatch(x->x.getMaDot().equals(d.getMaDot()))))throw new IllegalArgumentException("Đợt không thuộc kế hoạch.");
                    if(d.getMaDot()==null&&(d.getMaPhieuKhamThucHien()!=null||d.getTrangThai()!=TrangThaiDot.CHUA_LEN_LICH))throw new IllegalArgumentException("Đợt mới chưa có lần khám thực tế.");
                    if(d.getMaDV()!=null&&new DichVuDAO().timTheoMa(c,d.getMaDV())==null)throw new IllegalArgumentException("Không tìm thấy dịch vụ dự kiến.");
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
    private static boolean cungNoiDung(DotDieuTri a,DotDieuTri b){
        return Objects.equals(a.getTen(),b.getTen())&&Objects.equals(a.getNoiDung(),b.getNoiDung())&&Objects.equals(a.getMaDV(),b.getMaDV())&&a.getThoiLuong()==b.getThoiLuong()&&Objects.equals(a.getTuNgay(),b.getTuNgay())&&Objects.equals(a.getDenNgay(),b.getDenNgay())&&Objects.equals(a.getChiPhiDuKien(),b.getChiPhiDuKien())&&Objects.equals(a.getGhiChu(),b.getGhiChu());
    }
}
