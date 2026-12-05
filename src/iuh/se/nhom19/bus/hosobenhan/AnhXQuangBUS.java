package iuh.se.nhom19.bus.hosobenhan;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.sql.*;
import java.util.List;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.hosobenhan.AnhXQuang;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.hosobenhan.AnhXQuangDAO;
import iuh.se.nhom19.bus.danhmuc.ThuocBUS;
import iuh.se.nhom19.bus.khambenh.KhamBenhBUS;
import iuh.se.nhom19.utils.image.DocAnhXQuang;
import iuh.se.nhom19.utils.time.ThoiGian;

public class AnhXQuangBUS {
    private final KhamBenhBUS kham;
    private final AnhXQuangDAO dao=new AnhXQuangDAO();
    public AnhXQuangBUS(KhamBenhBUS kham) { this.kham=kham; }

    public List<AnhXQuang> danhSach(String phieu,boolean lichSu) throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()) {
            var p=kham.kiemTraPhieu(c,phieu,false);
            return lichSu?dao.theoBenhNhan(c,p.getBenhNhan().getMaBN(),phieu):dao.theoPhieu(c,phieu);
        }
    }

    public BufferedImage anh(String phieu,int id,boolean nho) throws IOException,SQLException {
        byte[] bytes;
        try(var c=ConnectDB.layKetNoi()) {
            var p=kham.kiemTraPhieu(c,phieu,false);
            bytes=dao.docAnh(c,p.getBenhNhan().getMaBN(),phieu,id,nho);
        }
        if(bytes==null) throw new SecurityException("Ảnh không còn khả dụng trong hồ sơ này.");
        return DocAnhXQuang.giaiMa(bytes);
    }

    public void them(String phieu,AnhXQuang.MoTa m,DocAnhXQuang.Tep tep) throws IOException,SQLException {
        var moTa=kiemTraMoTa(m);
        var hopLe=DocAnhXQuang.kiemTra(ThuocBUS.chu(tep.ten(),260,"Tên tệp",true),tep.goc());
        ghi(phieu,(c,p)->dao.them(c,phieu,p.getNhaSi().getMaNV(),moTa,hopLe,ThoiGian.bayGio()));
    }
    public void sua(String phieu,int id,AnhXQuang.MoTa m) throws IOException,SQLException {
        var moTa=kiemTraMoTa(m);
        ghi(phieu,(c,p)->{
            if(!dao.sua(c,phieu,id,moTa)) throw new IllegalArgumentException("Ảnh không còn trong phiếu này.");
        });
    }
    public void bo(String phieu,int id) throws IOException,SQLException {
        ghi(phieu,(c,p)->{
            if(!dao.bo(c,phieu,id)) throw new IllegalArgumentException("Ảnh không còn trong phiếu này.");
        });
    }

    @FunctionalInterface private interface ThayDoi { void ghi(Connection c,PhieuKham p) throws SQLException; }
    private void ghi(String phieu,ThayDoi doi) throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                doi.ghi(c,kham.khoaPhieuDangKham(c,phieu));
                c.commit();
            } catch(SQLException|RuntimeException e) { c.rollback();throw e; }
        }
    }

    public static AnhXQuang.MoTa kiemTraMoTa(AnhXQuang.MoTa m) {
        if(m.loai()==null||m.phamVi()==null) throw new IllegalArgumentException("Chọn loại ảnh và phạm vi.");
        if(m.ngayChup()!=null&&m.ngayChup().isAfter(ThoiGian.homNay()))
            throw new IllegalArgumentException("Ngày chụp không được ở tương lai.");
        if(m.phamVi()==AnhXQuang.PhamVi.THEO_RANG && (m.rang().isEmpty()||
                m.rang().stream().anyMatch(r->r/10<1||r/10>4||r%10<1||r%10>8)))
            throw new IllegalArgumentException("Chọn ít nhất một răng FDI hợp lệ.");
        return new AnhXQuang.MoTa(ThuocBUS.chu(m.ten(),160,"Tên ảnh",true),m.loai(),m.phamVi(),m.ngayChup(),
                ThuocBUS.chu(m.ghiChu(),1000,"Ghi chú",false),
                m.phamVi()==AnhXQuang.PhamVi.THEO_RANG?m.rang():java.util.Set.of());
    }
}
