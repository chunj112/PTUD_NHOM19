package iuh.se.nhom19.dao.thanhtoan;

import java.sql.*;
import java.math.BigDecimal;
import java.util.List;
import iuh.se.nhom19.entity.thanhtoan.ThanhToan;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.entity.enums.LoaiHoaDon;
import iuh.se.nhom19.entity.enums.PhuongThucThanhToan;
import iuh.se.nhom19.entity.enums.TrangThaiThanhToan;

public class ThanhToanDAO {
    public ThanhToan timDaThu(Connection c, String hoaDon) throws SQLException {
        return layDaThu(c,hoaDon).stream().findFirst().orElse(null);
    }

    public List<ThanhToan> layDaThu(Connection c, String hoaDon) throws SQLException {
        return doc(c,"t.maHD=?",hoaDon);
    }

    public ThanhToan theoYeuCau(Connection c, String yeuCau) throws SQLException {
        if (yeuCau==null || !HoaDonDAO.coHoaDonTong(c)) return null;
        return doc(c,"t.maYeuCau=?",yeuCau).stream().findFirst().orElse(null);
    }

    public BigDecimal tongDaThu(Connection c, String maHD) throws SQLException {
        return LenhDAO.doc(c,"""
                SELECT COALESCE(SUM(soTien),0) FROM dbo.ThanhToan
                WHERE maHD=? AND trangThaiThanhToan='DA_THANH_TOAN'
                """,r->r.getBigDecimal(1),maHD).getFirst();
    }

    private List<ThanhToan> doc(Connection c, String where, String thamSo) throws SQLException {
        boolean moi=HoaDonDAO.coHoaDonTong(c);
        String tu=moi?"t.*, n.hoTen FROM dbo.ThanhToan t LEFT JOIN dbo.NhanVien n ON n.maNV=t.maNVXacNhan":
                "t.* FROM dbo.ThanhToan t";
        return LenhDAO.doc(c,"SELECT "+tu+" WHERE "+where+
                " AND t.trangThaiThanhToan='DA_THANH_TOAN' ORDER BY t.ngayThanhToan DESC,t.maThanhToan DESC",r->{
            var t=new ThanhToan();
            t.setMaHD(r.getString("maHD"));
            t.setMaThanhToan(r.getString("maThanhToan"));
            t.setNgayThanhToan(r.getTimestamp("ngayThanhToan").toLocalDateTime());
            t.setSoTien(r.getBigDecimal("soTien"));
            t.setMaGiaoDich(r.getString("maGiaoDich"));
            t.setPhuongThucThanhToan(PhuongThucThanhToan.valueOf(r.getString("phuongThucThanhToan")));
            t.setTrangThaiThanhToan(TrangThaiThanhToan.DA_THANH_TOAN);
            if (moi) {
                t.setLoaiHoaDon(LoaiHoaDon.valueOf(r.getString("loaiHoaDon")));
                t.setMaYeuCau(r.getString("maYeuCau"));
                t.setMaNVXacNhan(r.getString("maNVXacNhan"));
                t.setTenNVXacNhan(r.getString("hoTen"));
                t.setGhiChu(r.getString("ghiChu"));
            }
            return t;
        },thamSo);
    }

    public void them(Connection c, ThanhToan t) throws SQLException {
        if (HoaDonDAO.coHoaDonTong(c)) LenhDAO.ghi(c,"""
                INSERT dbo.ThanhToan(maThanhToan,maHD,ngayThanhToan,phuongThucThanhToan,
                    trangThaiThanhToan,soTien,maGiaoDich,loaiHoaDon,maYeuCau,maNVXacNhan,ghiChu)
                VALUES(?,?,?,?,?,?,?,?,?,?,?)
                """,t.getMaThanhToan(),t.getMaHD(),t.getNgayThanhToan(),t.getPhuongThucThanhToan(),
                t.getTrangThaiThanhToan(),t.getSoTien(),t.getMaGiaoDich(),t.getLoaiHoaDon(),
                t.getMaYeuCau(),t.getMaNVXacNhan(),t.getGhiChu());
        else LenhDAO.ghi(c,"""
                INSERT dbo.ThanhToan(maThanhToan,maHD,ngayThanhToan,phuongThucThanhToan,
                    trangThaiThanhToan,soTien,maGiaoDich) VALUES(?,?,?,?,?,?,?)
                """,t.getMaThanhToan(),t.getMaHD(),t.getNgayThanhToan(),t.getPhuongThucThanhToan(),
                t.getTrangThaiThanhToan(),t.getSoTien(),t.getMaGiaoDich());
    }
}
