package iuh.se.nhom19.dao;

import java.sql.*;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;

public class PhanCongDAO {
    public List<PhanCong> layKhoang(Connection c, LocalDate tu, LocalDate den) throws SQLException {
        List<PhanCong> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(
                "SELECT pc.*,nv.hoTen,nv.chucVu,nv.trangThaiLamViec,p.tenPhong,p.trangThaiHoatDong FROM dbo.PhanCong pc JOIN dbo.NhanVien nv ON nv.maNV=pc.maNV LEFT JOIN dbo.PhongKham p ON p.maPhong=pc.maPhong WHERE pc.ngayLam BETWEEN ? AND ? ORDER BY nv.maNV,pc.ngayLam,pc.gioBatDau")) {
            s.setDate(1, java.sql.Date.valueOf(tu));
            s.setDate(2, java.sql.Date.valueOf(den));
            try (ResultSet r = s.executeQuery()) {
                while (r.next())
                    ds.add(doc(r));
            }
        }
        return ds;
    }

    private PhanCong doc(ResultSet r) throws SQLException {
        PhanCong pc = new PhanCong();
        pc.setMaPC(r.getString("maPC"));
        pc.setNgayLam(r.getDate("ngayLam").toLocalDate());
        pc.setGioBatDau(r.getTime("gioBatDau").toLocalTime());
        pc.setGioKetThuc(r.getTime("gioKetThuc").toLocalTime());
        pc.setCaLam(CaLam.valueOf(r.getString("caLam")));
        pc.setNoiDungCongViec(r.getString("noiDungCongViec"));
        NhanVien nv = new NhanVien();
        nv.setMaNV(r.getString("maNV"));
        nv.setHoTen(r.getString("hoTen"));
        nv.setChucVu(ChucVu.valueOf(r.getString("chucVu")));
        nv.setTrangThaiLamViec(r.getBoolean("trangThaiLamViec"));
        pc.setNhanVien(nv);
        PhongKham phong = new PhongKham();
        phong.setMaPhong(r.getString("maPhong"));
        phong.setTenPhong(r.getString("tenPhong"));
        phong.setTrangThaiHoatDong(r.getBoolean("trangThaiHoatDong"));
        pc.setPhong(phong.getMaPhong() == null ? null : phong);
        return pc;
    }

    public List<PhanCong> layCa(Connection c, LocalDate ngay) throws SQLException {
        List<PhanCong> ds = layKhoang(c, ngay, ngay);
        ds.removeIf(pc -> pc.getNhanVien().getChucVu() != ChucVu.NHA_SI || !pc.getNhanVien().isTrangThaiLamViec()
                || pc.getPhong() == null || !pc.getPhong().isTrangThaiHoatDong());
        return ds;
    }

    public PhanCong timTheoMa(Connection c, String ma) throws SQLException {
        LocalDate ngay;
        try (PreparedStatement s = c.prepareStatement("SELECT ngayLam FROM dbo.PhanCong WHERE maPC=?")) {
            s.setString(1, ma);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next())
                    return null;
                ngay = r.getDate(1).toLocalDate();
            }
        }
        for (PhanCong pc : layKhoang(c, ngay, ngay))
            if (pc.getMaPC().equals(ma))
                return pc;
        return null;
    }

    public PhanCong khoaCa(Connection c, String ma, LocalDate ngay) throws SQLException {
        try (PreparedStatement s = c
                .prepareStatement("SELECT maPC FROM dbo.PhanCong WITH(UPDLOCK,HOLDLOCK) WHERE maPC=?")) {
            s.setString(1, ma);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next())
                    return null;
            }
        }
        for (PhanCong pc : layCa(c, ngay))
            if (pc.getMaPC().equals(ma))
                return pc;
        return null;
    }

    public List<PhongKham> layPhong(Connection c) throws SQLException {
        List<PhongKham> ds = new ArrayList<>();
        try (Statement s = c.createStatement();
                ResultSet r = s
                        .executeQuery("SELECT * FROM dbo.PhongKham WHERE trangThaiHoatDong=1 ORDER BY maPhong")) {
            while (r.next()) {
                PhongKham p = new PhongKham();
                p.setMaPhong(r.getString("maPhong"));
                p.setTenPhong(r.getString("tenPhong"));
                ds.add(p);
            }
        }
        return ds;
    }

    public boolean daDuocDung(Connection c, PhanCong pc) throws SQLException {
        // Kiểm tra cả dữ liệu cũ chưa có maPC, không xóa ca chỉ vì liên kết mới đang
        // NULL.
        String sql = "SELECT 1 WHERE EXISTS(SELECT 1 FROM dbo.LichHen WHERE maNhaSi=? AND ngayHen=? AND trangThai<>'DA_HUY' AND gioBatDau<CAST(? AS time) AND gioKetThuc>CAST(? AS time)) OR EXISTS(SELECT 1 FROM dbo.PhieuKham WHERE maNhaSi=? AND ngayKham=? AND maPhong=?)";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, pc.getNhanVien().getMaNV());
            s.setDate(2, java.sql.Date.valueOf(pc.getNgayLam()));
            s.setTime(3, Time.valueOf(pc.getGioKetThuc()));
            s.setTime(4, Time.valueOf(pc.getGioBatDau()));
            s.setString(5, pc.getNhanVien().getMaNV());
            s.setDate(6, java.sql.Date.valueOf(pc.getNgayLam()));
            s.setString(7, pc.getPhong() == null ? null : pc.getPhong().getMaPhong());
            try (ResultSet r = s.executeQuery()) {
                return r.next();
            }
        }
    }

    public void luu(Connection c, PhanCong pc, boolean them) throws SQLException {
        String sql = them
                ? "INSERT dbo.PhanCong(maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam,noiDungCongViec,maPC) VALUES(?,?,?,?,?,?,?,?)"
                : "UPDATE dbo.PhanCong SET maNV=?,maPhong=?,ngayLam=?,gioBatDau=?,gioKetThuc=?,caLam=?,noiDungCongViec=? WHERE maPC=?";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, pc.getNhanVien().getMaNV());
            s.setString(2, pc.getPhong() == null ? null : pc.getPhong().getMaPhong());
            s.setDate(3, java.sql.Date.valueOf(pc.getNgayLam()));
            s.setTime(4, Time.valueOf(pc.getGioBatDau()));
            s.setTime(5, Time.valueOf(pc.getGioKetThuc()));
            s.setString(6, pc.getCaLam().name());
            s.setString(7, pc.getNoiDungCongViec());
            s.setString(8, pc.getMaPC());
            if (s.executeUpdate() != 1)
                throw new SQLException("Phân công không còn tồn tại.");
        }
    }

    public void xoa(Connection c, String ma) throws SQLException {
        try (PreparedStatement s = c.prepareStatement("DELETE dbo.PhanCong WHERE maPC=?")) {
            s.setString(1, ma);
            if (s.executeUpdate() != 1)
                throw new SQLException("Phân công không còn tồn tại.");
        }
    }
}
