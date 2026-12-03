package iuh.se.nhom19.dao;

import java.sql.*;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;

public class PhanCongDAO {
    public record AnhHuong(boolean coLich, boolean coPhieu, boolean dangKham, LocalTime lichKetThucMuonNhat,
            LocalDateTime mocKhamMuonNhat) {
        public boolean daPhatSinh() {
            return coLich || coPhieu;
        }
    }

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
        boolean baCa = daDungBaCa(c);
        List<PhanCong> ds = layKhoang(c, ngay, ngay);
        ds.removeIf(pc -> !laCaNhaSi(pc) || !moChoLichMoi(pc, baCa));
        return ds;
    }

    public List<PhanCong> layCaDatLich(Connection c, LocalDate ngay) throws SQLException {
        List<PhanCong> ds = layCa(c, ngay);
        if (coDanhSachCaDuNhanSu(c)) {
            Set<String> maCa = new HashSet<>();
            try (PreparedStatement s = c.prepareStatement(
                    "SELECT maPC FROM dbo.V_CaKhamDuNhanSu WHERE ngayLam=?")) {
                s.setDate(1, java.sql.Date.valueOf(ngay));
                try (ResultSet r = s.executeQuery()) {
                    while (r.next()) maCa.add(r.getString(1));
                }
            }
            ds.removeIf(pc -> !maCa.contains(pc.getMaPC()));
        }
        return ds;
    }

    private static boolean coDanhSachCaDuNhanSu(Connection c) throws SQLException {
        try (Statement s = c.createStatement();
                ResultSet r = s.executeQuery("SELECT OBJECT_ID(N'dbo.V_CaKhamDuNhanSu', N'V')")) {
            return r.next() && r.getObject(1) != null;
        }
    }

    private static boolean laCaNhaSi(PhanCong pc) {
        return pc.getNhanVien().getChucVu() == ChucVu.NHA_SI && pc.getNhanVien().isTrangThaiLamViec()
                && pc.getPhong() != null && !pc.getPhong().isBanLeTan();
    }

    private static boolean moChoLichMoi(PhanCong pc, boolean baCa) {
        return pc.getPhong().isTrangThaiHoatDong() && (!baCa
                || pc.getPhong().isPhongDieuTri() && pc.dungKhungCa());
    }

    private static boolean daDungBaCa(Connection c) throws SQLException {
        try (Statement s = c.createStatement();
                ResultSet r = s.executeQuery("SELECT 1 FROM sys.triggers WHERE object_id=OBJECT_ID(N'dbo.TR_PhanCong_BaCa', N'TR') AND is_disabled=0")) {
            return r.next();
        }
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
        return khoaCa(c, ma, ngay, false);
    }

    public PhanCong khoaCa(Connection c, String ma, LocalDate ngay, boolean giuCaDaGanLich) throws SQLException {
        try (PreparedStatement s = c
                .prepareStatement("SELECT maPC FROM dbo.PhanCong WITH(UPDLOCK,HOLDLOCK) WHERE maPC=?")) {
            s.setString(1, ma);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next())
                    return null;
            }
        }
        PhanCong pc = timTheoMa(c, ma);
        if (pc == null || !ngay.equals(pc.getNgayLam()) || !laCaNhaSi(pc))
            return null;
        // Lịch đã lưu giữ ca đã liên kết khi nhận bệnh nhân, kể cả sau khi thay sơ đồ phòng.
        if (giuCaDaGanLich)
            return pc;
        if (!moChoLichMoi(pc, daDungBaCa(c)))
            return null;
        if (coDanhSachCaDuNhanSu(c)) {
            try (PreparedStatement s = c.prepareStatement(
                    "SELECT 1 FROM dbo.V_CaKhamDuNhanSu WITH (HOLDLOCK) WHERE maPC=?")) {
                s.setString(1, ma);
                try (ResultSet r = s.executeQuery()) {
                    if (!r.next()) return null;
                }
            }
        }
        return pc;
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

    public AnhHuong layAnhHuong(Connection c, PhanCong pc) throws SQLException {
        boolean coMaCaLich = GiaoDichDAO.coCot(c, "LichHen", "maPC");
        boolean coMaCaPhieu = GiaoDichDAO.coCot(c, "PhieuKham", "maPC");
        // Ưu tiên khóa ngoại. Với dữ liệu cũ, giữ bảo thủ các lượt cùng nha sĩ/ngày/phòng.
        String sql = """
                SELECT (SELECT COUNT(*) FROM Lich) AS soLich,
                       (SELECT MAX(gioKetThuc) FROM Lich WHERE trangThai<>'DA_HUY') AS lichMuonNhat,
                       (SELECT COUNT(*) FROM Phieu) AS soPhieu,
                       (SELECT COUNT(*) FROM Phieu WHERE trangThaiKham='DANG_KHAM') AS dangKham,
                       (SELECT MAX(mocKham) FROM Phieu) AS khamMuonNhat
                """;
        String lichCu = "maNhaSi=? AND ngayHen=? AND gioBatDau<CAST(? AS time) AND gioKetThuc>CAST(? AS time)";
        String phieuCu = "maNhaSi=? AND ngayKham=? AND maPhong=?";
        String mocKham = "thoiDiemTiepNhan";
        if (GiaoDichDAO.coCot(c, "PhieuKham", "thoiDiemBatDau")
                && GiaoDichDAO.coCot(c, "PhieuKham", "thoiDiemHoanTat"))
            mocKham = "COALESCE(thoiDiemHoanTat,thoiDiemBatDau,thoiDiemTiepNhan)";
        sql = "WITH Lich AS (SELECT gioKetThuc,trangThai FROM dbo.LichHen WHERE "
                + (coMaCaLich ? "maPC=? OR (maPC IS NULL AND " + lichCu + ")" : lichCu)
                + "), Phieu AS (SELECT trangThaiKham," + mocKham + " AS mocKham FROM dbo.PhieuKham WHERE "
                + (coMaCaPhieu ? "maPC=? OR (maPC IS NULL AND " + phieuCu + ")" : phieuCu) + ") " + sql;
        try (PreparedStatement s = c.prepareStatement(sql)) {
            int i = 1;
            if (coMaCaLich) s.setString(i++, pc.getMaPC());
            s.setString(i++, pc.getNhanVien().getMaNV());
            s.setDate(i++, java.sql.Date.valueOf(pc.getNgayLam()));
            s.setTime(i++, Time.valueOf(pc.getGioKetThuc()));
            s.setTime(i++, Time.valueOf(pc.getGioBatDau()));
            if (coMaCaPhieu) s.setString(i++, pc.getMaPC());
            s.setString(i++, pc.getNhanVien().getMaNV());
            s.setDate(i++, java.sql.Date.valueOf(pc.getNgayLam()));
            s.setString(i, pc.getPhong() == null ? null : pc.getPhong().getMaPhong());
            try (ResultSet r = s.executeQuery()) {
                r.next();
                Time lichMuon = r.getTime("lichMuonNhat");
                Timestamp khamMuon = r.getTimestamp("khamMuonNhat");
                return new AnhHuong(r.getInt("soLich") > 0, r.getInt("soPhieu") > 0, r.getInt("dangKham") > 0,
                        lichMuon == null ? null : lichMuon.toLocalTime(),
                        khamMuon == null ? null : khamMuon.toLocalDateTime());
            }
        }
    }

    public void luu(Connection c, PhanCong pc, String maCu, String maMoi) throws SQLException {
        boolean doiMa = maCu != null && !maCu.equals(maMoi);
        String sql = maCu == null
                ? "INSERT dbo.PhanCong(maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam,noiDungCongViec,maPC) VALUES(?,?,?,?,?,?,?,?)"
                : "UPDATE dbo.PhanCong SET maNV=?,maPhong=?,ngayLam=?,gioBatDau=?,gioKetThuc=?,caLam=?,noiDungCongViec=?"
                        + (doiMa ? ",maPC=?" : "") + " WHERE maPC=?";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, pc.getNhanVien().getMaNV());
            s.setString(2, pc.getPhong() == null ? null : pc.getPhong().getMaPhong());
            s.setDate(3, java.sql.Date.valueOf(pc.getNgayLam()));
            s.setTime(4, Time.valueOf(pc.getGioBatDau()));
            s.setTime(5, Time.valueOf(pc.getGioKetThuc()));
            s.setString(6, pc.getCaLam().name());
            s.setString(7, pc.getNoiDungCongViec());
            s.setString(8, maMoi);
            if (doiMa) s.setString(9, maCu);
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
