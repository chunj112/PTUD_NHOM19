package iuh.se.nhom19.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import iuh.se.nhom19.entity.BenhNhan;
import iuh.se.nhom19.entity.record.ThongTinBenhNhan;

public class BenhNhanDAO {
    public BenhNhan timTheoSDT(Connection c, String dt) throws SQLException {
        List<BenhNhan> ds = layTheoSDT(c, dt, true);
        if (ds.size() > 1)
            throw new IllegalArgumentException("Có nhiều bệnh nhân cùng SĐT. Cần xác minh đúng người.");
        return ds.isEmpty() ? null : ds.getFirst();
    }

    public List<BenhNhan> layTheoSDT(Connection c, String dt, boolean khoa) throws SQLException {
        if (dt == null || !dt.matches("0[0-9]{9}"))
            throw new IllegalArgumentException("SĐT phải có 10 số, bắt đầu bằng 0.");
        List<BenhNhan> ds = new ArrayList<>();
        String sql = "SELECT * FROM dbo.BenhNhan " + (khoa ? "WITH(UPDLOCK,HOLDLOCK) " : "")
                + "WHERE soDienThoai=? ORDER BY maBN";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, dt);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) ds.add(doc(r));
            }
        }
        return ds;
    }

    public List<BenhNhan> layTheoMotPhanSDT(Connection c, String so, int gioiHan) throws SQLException {
        return LenhDAO.doc(c, """
                SELECT TOP (?) * FROM dbo.BenhNhan
                WHERE soDienThoai LIKE ?
                ORDER BY CASE WHEN soDienThoai LIKE ? THEN 0 ELSE 1 END, soDienThoai, maBN
                """, this::doc, gioiHan, "%" + so + "%", so + "%");
    }

    public List<ThongTinBenhNhan> layDanhSachQuanLy(Connection c) throws SQLException {
        return timDanhSachBenhAn(c, "", null);
    }

    public List<ThongTinBenhNhan> timDanhSachBenhAn(Connection c, String tu, Boolean coBenhAn) throws SQLException {
        String sql = """
                SELECT b.*, h.maHSBA FROM dbo.BenhNhan b
                LEFT JOIN dbo.HoSoBenhAn h ON h.maBN=b.maBN
                LEFT JOIN (
                    SELECT maBN, MAX(COALESCE(thoiDiemHoanTat, thoiDiemBatDau, thoiDiemTiepNhan)) AS lanKhamGanNhat
                    FROM dbo.PhieuKham
                    WHERE trangThaiKham='DA_KHAM'
                    GROUP BY maBN
                ) k ON k.maBN=b.maBN
                WHERE 1=1
                """;
        if (coBenhAn != null)
            sql += coBenhAn ? " AND h.maHSBA IS NOT NULL" : " AND h.maHSBA IS NULL";
        List<String> thamSo = new ArrayList<>();
        if (!tu.isBlank()) {
            sql += """
                     AND (b.maBN LIKE ? ESCAPE '~' OR b.hoTen COLLATE Latin1_General_100_CI_AI LIKE ? ESCAPE '~'
                          OR b.soDienThoai LIKE ? ESCAPE '~' OR h.maHSBA LIKE ? ESCAPE '~')
                    """;
            String mau = mauTim(tu);
            thamSo.addAll(List.of(mau, mau, mau, mau));
        }
        sql += " ORDER BY k.lanKhamGanNhat DESC,b.hoTen,b.maBN";
        return LenhDAO.doc(c, sql, r -> ThongTinBenhNhan.tuMaBenhAn(doc(r), r.getString("maHSBA")),
                thamSo.toArray());
    }

    public BenhNhan timTheoMa(Connection c, String maBN) throws SQLException {
        try (PreparedStatement s = c.prepareStatement("SELECT * FROM dbo.BenhNhan WHERE maBN=?")) {
            s.setString(1, maBN);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? doc(r) : null;
            }
        }
    }

    private BenhNhan doc(ResultSet r) throws SQLException {
        BenhNhan b = new BenhNhan();
        b.setMaBN(r.getString("maBN"));
        b.setHoTen(r.getString("hoTen"));
        Date ngaySinh = r.getDate("ngaySinh");
        b.setNgaySinh(ngaySinh == null ? null : ngaySinh.toLocalDate());
        b.setGioiTinh(r.getBoolean("gioiTinh"));
        b.setSoDienThoai(r.getString("soDienThoai"));
        b.setDiaChi(r.getString("diaChi"));
        return b;
    }

    public void them(Connection c, BenhNhan b) throws SQLException {
        if (b.getMaBN() == null || b.getMaBN().isBlank())
            throw new SQLException("BUS cần cấp mã bệnh nhân trước khi lưu.");
        try (PreparedStatement s = c.prepareStatement(
                "INSERT dbo.BenhNhan(maBN,hoTen,gioiTinh,ngaySinh,soDienThoai,diaChi) VALUES(?,?,?,?,?,?)")) {
            s.setString(1, b.getMaBN());
            s.setString(2, b.getHoTen());
            s.setBoolean(3, b.isGioiTinh());
            s.setDate(4, Date.valueOf(b.getNgaySinh()));
            s.setString(5, b.getSoDienThoai());
            s.setString(6, b.getDiaChi());
            s.executeUpdate();
        }
    }

    public java.util.List<BenhNhan> layDanhSach(Connection c, String tu) throws SQLException {
        java.util.List<BenhNhan> ds = new java.util.ArrayList<>();
        if (tu == null || tu.isBlank())
            return ds;
        String mau = mauTim(tu);
        try (PreparedStatement s = c.prepareStatement("""
                SELECT * FROM dbo.BenhNhan
                WHERE maBN LIKE ? ESCAPE '~' OR hoTen LIKE ? ESCAPE '~' OR soDienThoai LIKE ? ESCAPE '~'
                ORDER BY CASE WHEN maBN=? OR soDienThoai=? THEN 0 ELSE 1 END, maBN
                """)) {
            for (int i = 1; i <= 3; i++)
                s.setString(i, mau);
            s.setString(4, tu);
            s.setString(5, tu);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) ds.add(doc(r));
            }
        }
        return ds;
    }

    private static String mauTim(String tu) {
        return "%" + tu.replace("~", "~~").replace("%", "~%").replace("_", "~_").replace("[", "~[") + "%";
    }

    public void capNhat(Connection c, BenhNhan b) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "UPDATE dbo.BenhNhan SET hoTen=?,ngaySinh=?,gioiTinh=?,soDienThoai=?,diaChi=? WHERE maBN=?")) {
            s.setString(1, b.getHoTen());
            s.setDate(2, Date.valueOf(b.getNgaySinh()));
            s.setBoolean(3, b.isGioiTinh());
            s.setString(4, b.getSoDienThoai());
            s.setString(5, b.getDiaChi());
            s.setString(6, b.getMaBN());
            if (s.executeUpdate() != 1)
                throw new SQLException("Bệnh nhân không còn tồn tại.");
        }
    }

    public java.util.List<Object[]> layLichSuTiepNhan(Connection c, String maBN) throws SQLException {
        java.util.List<Object[]> ds = new java.util.ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(
                "SELECT p.ngayKham,n.hoTen,p.lyDo,p.trangThaiKham FROM dbo.PhieuKham p JOIN dbo.NhanVien n ON n.maNV=p.maNhaSi WHERE p.maBN=? ORDER BY p.ngayKham DESC,p.soThuTu DESC")) {
            s.setString(1, maBN);
            try (ResultSet r = s.executeQuery()) {
                while (r.next())
                    ds.add(new Object[] { r.getDate(1).toLocalDate(), r.getString(2), r.getString(3),
                            iuh.se.nhom19.entity.enums.TrangThaiKham.valueOf(r.getString(4)) });
            }
        }
        return ds;
    }
}
