package iuh.se.nhom19.bus.danhmuc;

import java.util.List;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.danhmuc.ThuocDAO;
import iuh.se.nhom19.entity.danhmuc.Thuoc;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;

public class ThuocBUS {
    private final PhienDangNhap phien;
    private final ThuocDAO dao = new ThuocDAO();
    public ThuocBUS(PhienDangNhap phien) { this.phien = phien; }

    public List<Thuoc> danhMuc(String tu, Boolean hoatDong) throws java.io.IOException, java.sql.SQLException {
        try (var c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
            return dao.tim(c, chu(tu,160,"Từ khóa",false),hoatDong,Integer.MAX_VALUE);
        }
    }
    public List<Thuoc> goiY(String tu) throws java.io.IOException, java.sql.SQLException {
        try (var c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.NHA_SI);
            String loc = chu(tu,160,"Từ khóa",false);
            return loc.isEmpty() ? List.of() : dao.tim(c,loc,true,8);
        }
    }

    public void luu(Thuoc t) throws java.io.IOException, java.sql.SQLException {
        if (t.donVi() == null || t.maThuoc() < 0) throw new IllegalArgumentException("Chọn đơn vị tính hợp lệ.");
        var moi = new Thuoc(t.maThuoc(), chu(t.ten(),160,"Tên thuốc",true).replaceAll("\\s+", " "),
                chu(t.hoatChat(),160,"Hoạt chất",false),chu(t.hamLuong(),60,"Hàm lượng",true).replaceAll("\\s+", " "),
                t.donVi(),chu(t.ghiChu(),1000,"Ghi chú",false),t.hoatDong());
        try (var c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c,phien,ChucVu.NHAN_VIEN_QUAN_LY);
                dao.luu(c,moi);
                c.commit();
            } catch(java.sql.SQLException|RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public static String chu(String s, int dai, String ten, boolean batBuoc) {
        String kq = s == null ? "" : s.strip();
        if (batBuoc && kq.isEmpty()) throw new IllegalArgumentException("Nhập " + ten.toLowerCase(java.util.Locale.ROOT) + ".");
        if (kq.length() > dai) throw new IllegalArgumentException(ten + " tối đa " + dai + " ký tự.");
        return kq;
    }
}
