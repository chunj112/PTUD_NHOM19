package iuh.se.nhom19.dao.baocao;

import java.sql.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.dao.thanhtoan.HoaDonDAO;

public class ThongKeDAO {
    public List<Object[]> baoCao(Connection c, int loai, LocalDate tu, LocalDate den) throws SQLException {
        String sql = switch (loai) {
        case 0 ->
            "SELECT CAST(t.ngayThanhToan AS date),COUNT(*),SUM(CASE WHEN t.phuongThucThanhToan='TIEN_MAT' THEN t.soTien ELSE 0 END),SUM(CASE WHEN t.phuongThucThanhToan='CHUYEN_KHOAN' THEN t.soTien ELSE 0 END),SUM(t.soTien) FROM dbo.ThanhToan t WHERE t.trangThaiThanhToan='DA_THANH_TOAN' AND t.ngayThanhToan>=? AND t.ngayThanhToan<? GROUP BY CAST(t.ngayThanhToan AS date) ORDER BY 1";
        case 1 ->
            "SELECT ngayKham,COUNT(*),COUNT(DISTINCT maBN),SUM(CASE WHEN trangThaiKham='CHO_KHAM' THEN 1 ELSE 0 END),SUM(CASE WHEN trangThaiKham='DANG_KHAM' THEN 1 ELSE 0 END),SUM(CASE WHEN trangThaiKham='DA_KHAM' THEN 1 ELSE 0 END) FROM dbo.PhieuKham WHERE ngayKham>=? AND ngayKham<? GROUP BY ngayKham ORDER BY 1";
        case 2 ->
            "SELECT d.maDV,d.tenDV,d.donViTinh,SUM(CAST(ct.soLuong AS bigint)),SUM(ct.soLuong*ct.donGiaApDung) FROM dbo.ChiTietPhieuKham ct JOIN dbo.PhieuKham p ON p.maPhieuKham=ct.maPhieuKham JOIN dbo.DichVu d ON d.maDV=ct.maDV WHERE p.trangThaiKham='DA_KHAM' AND p.ngayKham>=? AND p.ngayKham<? GROUP BY d.maDV,d.tenDV,d.donViTinh ORDER BY 4 DESC";
        default -> throw new IllegalArgumentException("Loại báo cáo không hợp lệ.");
        };
        List<Object[]> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setTimestamp(1, Timestamp.valueOf(tu.atStartOfDay()));
            s.setTimestamp(2, Timestamp.valueOf(den.plusDays(1).atStartOfDay()));
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    Object[] dong = new Object[r.getMetaData().getColumnCount()];
                    for (int i = 0; i < dong.length; i++)
                        dong[i] = r.getObject(i + 1);
                    ds.add(dong);
                }
            }
        }
        return ds;
    }

    public record DoanhThuNgay(LocalDate ngay,BigDecimal tong,BigDecimal cungGio) {}

    public List<DoanhThuNgay> doanhThuTheoNgay(Connection c, LocalDate tu,LocalDateTime den)throws SQLException {
        return LenhDAO.doc(c,"""
                SELECT CAST(ngayThanhToan AS date),SUM(soTien),
                       SUM(CASE WHEN CAST(ngayThanhToan AS time)<=CAST(? AS time) THEN soTien ELSE 0 END)
                FROM dbo.ThanhToan
                WHERE trangThaiThanhToan='DA_THANH_TOAN' AND ngayThanhToan>=? AND ngayThanhToan<=?
                GROUP BY CAST(ngayThanhToan AS date)
                ORDER BY 1
                """,r->new DoanhThuNgay(r.getObject(1,LocalDate.class),r.getBigDecimal(2),r.getBigDecimal(3)),
                den.toLocalTime(),tu.atStartOfDay(),den);
    }

    public long demTiepNhanDen(Connection c,LocalDateTime den)throws SQLException {
        return LenhDAO.doc(c,"SELECT COUNT_BIG(*) FROM dbo.PhieuKham WHERE thoiDiemTiepNhan>=? AND thoiDiemTiepNhan<=?",
                r->r.getLong(1),den.toLocalDate().atStartOfDay(),den).getFirst();
    }

    public long demLichHen(Connection c,LocalDate ngay,String maNhaSi)throws SQLException {
        String sql="SELECT COUNT_BIG(*) FROM dbo.LichHen WHERE ngayHen=? AND trangThai<>'DA_HUY'";
        return maNhaSi==null?LenhDAO.doc(c,sql,r->r.getLong(1),ngay).getFirst()
                :LenhDAO.doc(c,sql+" AND maNhaSi=?",r->r.getLong(1),ngay,maNhaSi).getFirst();
    }

    public long demNhanSuCoLich(Connection c,LocalDate ngay)throws SQLException {
        return LenhDAO.doc(c,"""
                SELECT COUNT_BIG(DISTINCT p.maNV) FROM dbo.PhanCong p JOIN dbo.NhanVien n ON p.maNV=n.maNV
                WHERE p.ngayLam=? AND n.chucVu<>'NHAN_VIEN_QUAN_LY'
                """,r->r.getLong(1),ngay).getFirst();
    }

    public record HangChoPhong(String ma,long cho,long dang) {}

    public List<HangChoPhong> hangChoTheoPhong(Connection c,LocalDate ngay)throws SQLException {
        return LenhDAO.doc(c,"""
                SELECT maPhong,COUNT_BIG(CASE WHEN trangThaiKham='CHO_KHAM' THEN 1 END),
                       COUNT_BIG(CASE WHEN trangThaiKham='DANG_KHAM' THEN 1 END)
                FROM dbo.PhieuKham WHERE ngayKham=? AND trangThaiKham IN ('CHO_KHAM','DANG_KHAM')
                GROUP BY maPhong
                """,r->new HangChoPhong(r.getString(1),r.getLong(2),r.getLong(3)),ngay);
    }

    public record LichSapToi(String ma,LocalDateTime luc,String benhNhan,String lyDo,String phong) {}

    public List<LichSapToi> lichSapToi(Connection c,String maNhaSi,LocalDateTime tu)throws SQLException {
        boolean coCa=GiaoDichDAO.coCot(c,"LichHen","maPC");
        String phong=coCa?"pc.maPhong":"""
                (SELECT CASE WHEN COUNT(*)=1 THEN MIN(p.maPhong) END FROM dbo.PhanCong p
                 WHERE p.maNV=h.maNhaSi AND p.ngayLam=h.ngayHen AND p.gioBatDau<=h.gioBatDau AND p.gioKetThuc>=h.gioKetThuc)
                """;
        String sql="SELECT TOP(5) h.maLH,h.ngayHen,h.gioBatDau,h.hoTen,h.lyDoKham,"+phong+" FROM dbo.LichHen h "
                +(coCa?"LEFT JOIN dbo.PhanCong pc ON pc.maPC=h.maPC ":"")+"""
                WHERE h.maNhaSi=? AND h.trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN')
                   AND (h.ngayHen>? OR (h.ngayHen=? AND h.gioBatDau>=CAST(? AS time)))
                ORDER BY h.ngayHen,h.gioBatDau,h.maLH
                """;
        return LenhDAO.doc(c,sql,r->new LichSapToi(r.getString(1),
                LocalDateTime.of(r.getDate(2).toLocalDate(),r.getTime(3).toLocalTime()),
                r.getString(4),r.getString(5),r.getString(6)),maNhaSi,tu.toLocalDate(),tu.toLocalDate(),tu.toLocalTime());
    }

    public record ChiSoHoaDon(BigDecimal daLapTrongKy, BigDecimal dieuChinhTrongKy, BigDecimal duNoCuoiKy) {}

    public ChiSoHoaDon chiSoHoaDon(Connection c, LocalDate tu, LocalDate den) throws SQLException {
        boolean moi=HoaDonDAO.coHoaDonTong(c);
        boolean coKhoanCu=GiaoDichDAO.coCot(c,"ChiTietHoaDonKeHoach","maKhoanThu");
        String giaGoc=moi?" AND ct.maDieuChinhThem IS NULL":"";
        String dongCu=coKhoanCu?"""
                 + COALESCE((SELECT SUM(ck.soLuong*ck.donGiaApDung) FROM dbo.ChiTietHoaDonKeHoach ck
                              WHERE ck.maHD=h.maHD),0)
                """:"";
        String sua=moi?"""
                 COALESCE((SELECT SUM(dc.giaSau-dc.giaTruoc) FROM dbo.DieuChinhHoaDon dc
                            WHERE dc.maHD=h.maHD AND dc.luc<m.CuoiKy),0) AS suaDenCuoiKy,
                 COALESCE((SELECT SUM(dc.giaSau-dc.giaTruoc) FROM dbo.DieuChinhHoaDon dc
                            WHERE dc.maHD=h.maHD AND dc.luc>=m.DauKy AND dc.luc<m.CuoiKy),0) AS suaTrongKy,
                """:"0 AS suaDenCuoiKy,0 AS suaTrongKy,";
        String sql="""
                WITH Moc AS (SELECT CAST(? AS datetime2) AS DauKy,CAST(? AS datetime2) AS CuoiKy),
                GiaTri AS (
                  SELECT h.ngayLap,m.DauKy,
                    COALESCE((SELECT SUM(ct.thanhTien) FROM dbo.ChiTietHoaDon ct WHERE ct.maHD=h.maHD
                """+giaGoc+"),0)"+dongCu+" AS giaGoc,"+sua+"""
                    COALESCE((SELECT SUM(t.soTien) FROM dbo.ThanhToan t WHERE t.maHD=h.maHD
                     AND t.trangThaiThanhToan='DA_THANH_TOAN' AND t.ngayThanhToan<m.CuoiKy),0) AS daThu
                  FROM dbo.HoaDon h CROSS JOIN Moc m WHERE h.ngayLap<m.CuoiKy
                )
                SELECT COALESCE(SUM(CASE WHEN ngayLap>=DauKy THEN giaGoc ELSE 0 END),0),
                    COALESCE(SUM(suaTrongKy),0),
                    COALESCE(SUM(CASE WHEN giaGoc+suaDenCuoiKy>daThu
                                     THEN giaGoc+suaDenCuoiKy-daThu ELSE 0 END),0)
                FROM GiaTri
                """;
        return LenhDAO.doc(c,sql,r->new ChiSoHoaDon(r.getBigDecimal(1),r.getBigDecimal(2),r.getBigDecimal(3)),
                tu.atStartOfDay(),den.plusDays(1).atStartOfDay()).getFirst();
    }

    private long dem(Connection c, String sql, LocalDate ngay) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setDate(1, java.sql.Date.valueOf(ngay));
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? r.getLong(1) : 0;
            }
        }
    }

    public List<Object[]> hoatDong(Connection c, LocalDate ngay) throws SQLException {
        boolean moi = GiaoDichDAO.coCot(c, "PhieuKham", "thoiDiemHoanTat");
        String them = moi
                ? " UNION ALL SELECT p.thoiDiemHoanTat,N'Hoàn tất '+p.maPhieuKham,n.hoTen FROM dbo.PhieuKham p JOIN dbo.NhanVien n ON n.maNV=p.maNhaSi WHERE CAST(p.thoiDiemHoanTat AS date)=?"
                : "";
        boolean coNguoiThu=HoaDonDAO.coHoaDonTong(c);
        String nguoi=coNguoiThu?"COALESCE(nguoiThu.hoTen,N'Chưa ghi nhận')":"N'Chưa ghi nhận'";
        String lienKet=coNguoiThu?" LEFT JOIN dbo.NhanVien nguoiThu ON nguoiThu.maNV=t.maNVXacNhan ":" ";
        String sql = "SELECT TOP(20) luc,noiDung,nguoi FROM (SELECT p.thoiDiemTiepNhan luc,N'Tiếp nhận '+p.maPhieuKham noiDung,N'Lễ tân' nguoi FROM dbo.PhieuKham p WHERE p.ngayKham=? UNION ALL SELECT t.ngayThanhToan,N'Thanh toán '+h.maHD,"+nguoi+" FROM dbo.ThanhToan t JOIN dbo.HoaDon h ON h.maHD=t.maHD"+lienKet+" WHERE t.trangThaiThanhToan='DA_THANH_TOAN' AND CAST(t.ngayThanhToan AS date)=?"
                + them + ") a ORDER BY luc DESC";
        List<Object[]> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setDate(1, java.sql.Date.valueOf(ngay));
            s.setDate(2, java.sql.Date.valueOf(ngay));
            if (moi)
                s.setDate(3, java.sql.Date.valueOf(ngay));
            try (ResultSet r = s.executeQuery()) {
                while (r.next())
                    ds.add(new Object[] { r.getTimestamp(1).toLocalDateTime().toLocalTime(), r.getString(2),
                            r.getString(3) });
            }
        }
        return ds;
    }

    public long demTiepNhan(Connection c, LocalDate ngay) throws SQLException {
        return dem(c, "SELECT COUNT(*) FROM dbo.PhieuKham WHERE ngayKham=?", ngay);
    }

    public long demChoKham(Connection c, LocalDate ngay) throws SQLException {
        return dem(c, "SELECT COUNT(*) FROM dbo.PhieuKham WHERE ngayKham=? AND trangThaiKham='CHO_KHAM'", ngay);
    }

    public long demChoLapHoaDon(Connection c, LocalDate ngay) throws SQLException {
        return dem(c,
                "SELECT COUNT(*) FROM dbo.PhieuKham pk WHERE pk.ngayKham=? AND "
                        + PhieuKhamDAO.DIEU_KIEN_CHO_LAP_HOA_DON,
                ngay);
    }

    public long demBenhNhan(Connection c, LocalDate ngay) throws SQLException {
        return dem(c, "SELECT COUNT(DISTINCT maBN) FROM dbo.PhieuKham WHERE ngayKham=?", ngay);
    }

    public long demSoDichVu(Connection c, LocalDate ngay) throws SQLException {
        return dem(c,
                "SELECT COALESCE(SUM(CAST(ct.soLuong AS bigint)),0) FROM dbo.ChiTietPhieuKham ct JOIN dbo.PhieuKham p ON p.maPhieuKham=ct.maPhieuKham WHERE p.ngayKham=? AND p.trangThaiKham='DA_KHAM'",
                ngay);
    }

    public long demDaKham(Connection c, LocalDate ngay) throws SQLException {
        return dem(c, "SELECT COUNT(*) FROM dbo.PhieuKham WHERE ngayKham=? AND trangThaiKham='DA_KHAM'", ngay);
    }

    public long demHoaDonChoThu(Connection c, LocalDate ngay) throws SQLException {
        return dem(c, "SELECT COUNT(*) FROM dbo.HoaDon WHERE ngayLap<DATEADD(day,1,CAST(? AS date)) AND trangThai IN ('CHUA_THANH_TOAN','THANH_TOAN_MOT_PHAN')",
                ngay);
    }
}
