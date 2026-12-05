package iuh.se.nhom19.bus.phacdo;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.danhmuc.DichVuDAO;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.phacdo.GoiDieuTriDAO;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.phacdo.GoiDieuTri;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;

public class GoiDieuTriBUS {
    private final PhienDangNhap phien;
    private final GoiDieuTriDAO dao = new GoiDieuTriDAO();

    public GoiDieuTriBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<GoiDieuTri> danhSachQuanLy() throws SQLException,IOException {
        try (var c=ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c,phien,ChucVu.NHAN_VIEN_QUAN_LY);
            var ds=new ArrayList<GoiDieuTri>();
            for (var g:dao.lay(c,false)) ds.add(dao.kemDichVu(c,g));
            return ds;
        }
    }

    public List<GoiDieuTri> danhSachChon() throws SQLException,IOException {
        try (var c=ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c,phien,ChucVu.NHA_SI);
            return dao.lay(c,true);
        }
    }

    public List<DichVu> danhMuc() throws SQLException,IOException {
        try (var c=ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c,phien,ChucVu.NHAN_VIEN_QUAN_LY);
            return new DichVuDAO().layTatCa(c);
        }
    }

    public String luu(GoiDieuTri g) throws SQLException,IOException {
        if (g.ten()==null||g.ten().isBlank()||g.ten().length()>150||g.ghiChu()!=null&&g.ghiChu().length()>1000)
            throw new IllegalArgumentException("Nhập tên gói tối đa 150 ký tự và chính sách tối đa 1.000 ký tự.");
        if (g.gia()!=null) {
            ThoiGian.kiemTraTien(g.gia());
            if (g.gia().signum()<=0||g.gia().stripTrailingZeros().scale()>0)
                throw new IllegalArgumentException("Giá gói phải là số nguyên VND lớn hơn 0.");
        }
        if (g.dichVu().isEmpty()||new HashSet<>(g.dichVu()).size()!=g.dichVu().size())
            throw new IllegalArgumentException("Chọn ít nhất một dịch vụ trong gói.");
        try (var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                String nguoi=QuyenBUS.kiemTra(c,phien,ChucVu.NHAN_VIEN_QUAN_LY);
                var dvDAO=new DichVuDAO();
                for (String ma:g.dichVu()) {
                    var dv=dvDAO.timTheoMa(c,ma);
                    if (dv==null) throw new IllegalArgumentException("Có dịch vụ không còn tồn tại.");
                }
                boolean them=g.maGoi()==null;
                String ma=them?"GOI"+UUID.randomUUID().toString().replace("-",""):g.maGoi();
                dao.luu(c,new GoiDieuTri(ma,g.ten().trim(),g.gia(),g.ghiChu(),g.dangApDung(),g.dichVu()),
                        nguoi,ThoiGian.bayGio(),them);
                c.commit();
                return ma;
            } catch (SQLException|RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
