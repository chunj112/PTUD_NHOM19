package iuh.se.nhom19.dao.lichhen;

import iuh.se.nhom19.entity.enums.*;

import java.sql.*;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.dao.phacdo.BuoiDieuTriDAO;
import iuh.se.nhom19.entity.enums.CaLam;
import iuh.se.nhom19.entity.enums.TrangThaiLichHen;

public class LichHenDAO {
    public void ganDeXuat(Connection c,LichHen h)throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.LichHen SET maDX=?,maBN=? WHERE maLH=?",h.getMaDX(),h.getMaBN(),h.getMaLH())!=1)throw new SQLException("Lịch vừa thay đổi.");
    }
    public List<LichHen> layDanhSach(Connection c, LocalDate tu, LocalDate den) throws SQLException {
        return layDanhSach(c, tu, den, false);
    }

    public List<LichHen> layDanhSach(Connection c, LocalDate tu, LocalDate den, boolean baoGomDaHuy)
            throws SQLException {
        boolean moi = GiaoDichDAO.coCot(c, "LichHen", "maPC");
        boolean taiKham=GiaoDichDAO.coCot(c,"LichHen","maDX");
        boolean buoi=BuoiDieuTriDAO.coBuoi(c);
        String phong = moi ? "pc.maPhong"
                : "(SELECT CASE WHEN COUNT(*)=1 THEN MIN(pc.maPhong) END FROM dbo.PhanCong pc WHERE pc.maNV=lh.maNhaSi AND pc.ngayLam=lh.ngayHen AND pc.gioBatDau<=lh.gioBatDau AND pc.gioKetThuc>=lh.gioKetThuc)";
        String sql = "SELECT lh.*,nv.hoTen AS tenNhaSi," + phong + " AS phong"
                + (moi ? ",pc.caLam,pc.gioBatDau AS batDauCa,pc.gioKetThuc AS ketThucCa" : "")
                + (taiKham ? ",kh.ten AS tenPhacDo,dd.ten AS tenDot" : "")
                + (buoi ? ",b.ten AS tenBuoi" : "")
                + " FROM dbo.LichHen lh JOIN dbo.NhanVien nv ON nv.maNV=lh.maNhaSi"
                + (moi ? " LEFT JOIN dbo.PhanCong pc ON pc.maPC=lh.maPC" : "")
                + (taiKham ? """
                     LEFT JOIN dbo.DeXuatTaiKham dx ON dx.maDX=lh.maDX
                     LEFT JOIN dbo.DotDieuTri dd ON dd.maDot=dx.maDotDieuTri
                     LEFT JOIN dbo.KeHoachDieuTri kh ON kh.maKHDT=dd.maKHDT
                    """ : "")
                + (buoi ? " LEFT JOIN dbo.BuoiDieuTri b ON b.maBuoi=lh.maBuoiDieuTri " : "")
                + " WHERE lh.ngayHen BETWEEN ? AND ? AND (?=1 OR lh.trangThai<>'DA_HUY') ORDER BY CASE WHEN lh.trangThai='DA_DEN' THEN 1 WHEN lh.trangThai='DA_HUY' THEN 2 ELSE 0 END,lh.ngayHen,lh.gioBatDau";
        List<LichHen> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setDate(1, java.sql.Date.valueOf(tu));
            s.setDate(2, java.sql.Date.valueOf(den));
            s.setBoolean(3, baoGomDaHuy);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    LichHen h = new LichHen();
                    h.setMaLH(r.getString("maLH"));
                    if(taiKham) {
                        h.setMaDX(r.getString("maDX"));
                        h.setNguonTaiKham(r.getString("tenPhacDo"),r.getString("tenDot"));
                    }
                    if(buoi)h.setBuoiDieuTri(r.getString("maBuoiDieuTri"),r.getString("tenBuoi"));
                    if (moi)
                        h.setMaPC(r.getString("maPC"));
                    h.setMaBN(r.getString("maBN"));
                    h.setHoTen(r.getString("hoTen"));
                    h.setSoDienThoai(r.getString("soDienThoai"));
                    h.setLyDoKham(r.getString("lyDoKham"));
                    h.setGhiChu(r.getString("ghiChu"));
                    h.setTrangThai(TrangThaiLichHen.valueOf(r.getString("trangThai")));
                    h.setNgayHen(r.getDate("ngayHen").toLocalDate());
                    h.setGioBatDau(r.getTime("gioBatDau").toLocalTime());
                    h.setGioKetThuc(r.getTime("gioKetThuc").toLocalTime());
                    h.setMaPhong(r.getString("phong"));
                    NhanVien nv = new NhanVien();
                    nv.setMaNV(r.getString("maNhaSi"));
                    nv.setHoTen(r.getString("tenNhaSi"));
                    h.setNhaSi(nv);
                    if (moi && r.getString("caLam") != null) {
                        PhanCong ca = new PhanCong();
                        ca.setCaLam(CaLam.valueOf(r.getString("caLam")));
                        ca.setGioBatDau(r.getTime("batDauCa").toLocalTime());
                        ca.setGioKetThuc(r.getTime("ketThucCa").toLocalTime());
                        h.setPhanCong(ca);
                    }
                    ds.add(h);
                }
            }
        }
        // DB cũ vẫn xem được lịch; chỉ ghi tính năng mới sau khi chạy script 04.
        if (coDichVuDuKien(c)) {
            try (PreparedStatement s = c.prepareStatement("SELECT d.* FROM dbo.LichHenDichVu d JOIN dbo.LichHen h ON h.maLH=d.maLH WHERE h.ngayHen BETWEEN ? AND ? AND (?=1 OR h.trangThai<>'DA_HUY') ORDER BY d.thuTu")) {
                s.setDate(1, java.sql.Date.valueOf(tu));
                s.setDate(2, java.sql.Date.valueOf(den));
                s.setBoolean(3, baoGomDaHuy);
                try (ResultSet r = s.executeQuery()) {
                    while (r.next())
                        for (LichHen h : ds)
                            if (h.getMaLH().equals(r.getString("maLH")))
                                h.getDichVuDuKien().add(new DichVuLichHen(r.getString("maDV"), r.getString("tenDuKien"), r.getInt("thoiLuongDuKien")));
                }
            }
        }
        return ds;
    }

    public boolean coDichVuDuKien(Connection c) throws SQLException {
        return GiaoDichDAO.coCot(c, "LichHenDichVu", "thoiLuongDuKien");
    }

    public void luuDichVu(Connection c, LichHen h) throws SQLException {
        try (PreparedStatement s = c.prepareStatement("DELETE dbo.LichHenDichVu WHERE maLH=?")) {
            s.setString(1, h.getMaLH()); s.executeUpdate();
        }
        try (PreparedStatement s = c.prepareStatement("INSERT dbo.LichHenDichVu(maLH,maDV,tenDuKien,thoiLuongDuKien,thuTu) VALUES(?,?,?,?,?)")) {
            int thuTu=0;
            for (DichVuLichHen d : h.getDichVuDuKien()) {
                s.setString(1,h.getMaLH()); s.setString(2,d.getMaDV()); s.setString(3,d.getTenDV());
                s.setInt(4,d.getThoiLuong()); s.setInt(5,++thuTu); s.addBatch();
            }
            s.executeBatch();
        }
    }

    public LichHen khoaLich(Connection c, String ma) throws SQLException {
        LocalDate ngay;
        try (PreparedStatement s = c
                .prepareStatement("SELECT ngayHen FROM dbo.LichHen WITH(UPDLOCK,HOLDLOCK) WHERE maLH=?")) {
            s.setString(1, ma);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next())
                    return null;
                ngay = r.getDate(1).toLocalDate();
            }
        }
        for (LichHen h : layDanhSach(c, ngay, ngay, true))
            if (h.getMaLH().equals(ma))
                return h;
        return null;
    }

    public boolean trungGio(Connection c, LichHen h) throws SQLException {
        // JDBC có thể gửi java.sql.Time theo kiểu datetime; ép về time khi so sánh với
        // cột giờ.
        try (PreparedStatement s = c.prepareStatement(
                "SELECT 1 FROM dbo.LichHen WITH(UPDLOCK,HOLDLOCK) WHERE maNhaSi=? AND ngayHen=? AND maLH<>? AND trangThai<>'DA_HUY' AND gioBatDau<CAST(? AS time) AND gioKetThuc>CAST(? AS time)")) {
            s.setString(1, h.getNhaSi().getMaNV());
            s.setDate(2, java.sql.Date.valueOf(h.getNgayHen()));
            s.setString(3, h.getMaLH() == null ? "" : h.getMaLH());
            s.setTime(4, Time.valueOf(h.getGioKetThuc()));
            s.setTime(5, Time.valueOf(h.getGioBatDau()));
            try (ResultSet r = s.executeQuery()) {
                return r.next();
            }
        }
    }

    public void luu(Connection c, LichHen h, boolean them) throws SQLException {
        String sql = them
                ? "INSERT dbo.LichHen(hoTen,soDienThoai,ngayHen,maNhaSi,gioBatDau,gioKetThuc,lyDoKham,maPC,maLH,maBN,ghiChu) VALUES(?,?,?,?,?,?,?,?,?,?,?)"
                : "UPDATE dbo.LichHen SET hoTen=?,soDienThoai=?,ngayHen=?,maNhaSi=?,gioBatDau=?,gioKetThuc=?,lyDoKham=?,maPC=?,ghiChu=COALESCE(?,ghiChu) WHERE maLH=? AND trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN')";
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, h.getHoTen());
            s.setString(2, h.getSoDienThoai());
            s.setDate(3, java.sql.Date.valueOf(h.getNgayHen()));
            s.setString(4, h.getNhaSi().getMaNV());
            s.setTime(5, Time.valueOf(h.getGioBatDau()));
            s.setTime(6, Time.valueOf(h.getGioKetThuc()));
            s.setString(7, h.getLyDoKham());
            s.setString(8, h.getMaPC());
            if (them) {
                s.setString(9,h.getMaLH());s.setString(10,h.getMaBN());s.setString(11,h.getGhiChu());
            } else {
                s.setString(9,h.getGhiChu());s.setString(10,h.getMaLH());
            }
            if (s.executeUpdate() != 1)
                throw new SQLException("Lịch đã thay đổi, hãy tải lại.");
        }
    }

    public void huyLich(Connection c, String ma) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "UPDATE dbo.LichHen SET trangThai='DA_HUY' WHERE maLH=? AND trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN')")) {
            s.setString(1, ma);
            if (s.executeUpdate() != 1)
                throw new SQLException("Lịch đã tiếp nhận, đã hủy hoặc không còn tồn tại.");
        }
    }

    public void danhDauDaDen(Connection c, String ma, String bn) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "UPDATE dbo.LichHen SET maBN=?,trangThai='DA_DEN' WHERE maLH=? AND trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN')")) {
            s.setString(1, bn);
            s.setString(2, ma);
            if (s.executeUpdate() != 1)
                throw new SQLException("Lịch đã tiếp nhận, đã hủy hoặc không còn tồn tại.");
        }
    }

    public boolean trungSDT(Connection c, LichHen h) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "SELECT 1 FROM dbo.LichHen WITH(UPDLOCK,HOLDLOCK) WHERE soDienThoai=? AND ngayHen=? AND maLH<>? AND trangThai<>'DA_HUY' AND gioBatDau<CAST(? AS time) AND gioKetThuc>CAST(? AS time)")) {
            s.setString(1, h.getSoDienThoai());
            s.setDate(2, java.sql.Date.valueOf(h.getNgayHen()));
            s.setString(3, h.getMaLH() == null ? "" : h.getMaLH());
            s.setTime(4, Time.valueOf(h.getGioKetThuc()));
            s.setTime(5, Time.valueOf(h.getGioBatDau()));
            try (ResultSet r = s.executeQuery()) {
                return r.next();
            }
        }
    }
}
