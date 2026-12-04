package iuh.se.nhom19.dao;

import java.sql.*;
import java.util.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;

public class HoaDonDAO {
    public List<HoaDon> layDanhSach(Connection c) throws SQLException {
        List<HoaDon> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(
                """
                SELECT h.*,bn.hoTen,bn.soDienThoai,nv.hoTen AS tenLeTan,
                    pk.maNhaSi,pk.chanDoan,pk.ngayKham,ns.hoTen AS tenNhaSi
                FROM dbo.HoaDon h
                JOIN dbo.BenhNhan bn ON bn.maBN=h.maBN
                JOIN dbo.NhanVien nv ON nv.maNV=h.maNVLap
                JOIN dbo.PhieuKham pk ON pk.maPhieuKham=h.maPhieuKham
                JOIN dbo.NhanVien ns ON ns.maNV=pk.maNhaSi
                ORDER BY CASE h.trangThai WHEN 'CHUA_THANH_TOAN' THEN 0 ELSE 1 END,h.ngayLap DESC
                """);
                ResultSet r = s.executeQuery()) {
            while (r.next()) {
                HoaDon h = new HoaDon();
                h.setMaHD(r.getString("maHD"));
                BenhNhan b = new BenhNhan();
                b.setMaBN(r.getString("maBN"));
                b.setHoTen(r.getString("hoTen"));
                b.setSoDienThoai(r.getString("soDienThoai"));
                h.setBenhNhan(b);
                NhanVien n = new NhanVien();
                n.setMaNV(r.getString("maNVLap"));
                n.setHoTen(r.getString("tenLeTan"));
                h.setNhanVienLap(n);
                // Lấy thông tin để đối chiếu ngay trên form, không truy vấn lại khi chọn từng hàng.
                PhieuKham phieu = new PhieuKham();
                phieu.setMaPhieuKham(r.getString("maPhieuKham"));
                phieu.setChanDoan(r.getString("chanDoan"));
                phieu.setNgayKham(r.getDate("ngayKham").toLocalDate());
                phieu.setBenhNhan(b);
                NhanVien nhaSi = new NhanVien();
                nhaSi.setMaNV(r.getString("maNhaSi"));
                nhaSi.setHoTen(r.getString("tenNhaSi"));
                phieu.setNhaSi(nhaSi);
                h.setPhieuKham(phieu);
                h.setNgayLap(r.getTimestamp("ngayLap").toLocalDateTime());
                h.setTrangThai(TrangThaiHoaDon.valueOf(r.getString("trangThai")));
                h.setGhiChu(r.getString("ghiChu"));
                h.setChiTiet(layChiTiet(c, h));
                ds.add(h);
            }
        }
        return ds;
    }

    public HoaDon tim(Connection c, String ma, boolean khoa) throws SQLException {
        if (khoa)
            try (PreparedStatement s = c
                    .prepareStatement("SELECT maHD FROM dbo.HoaDon WITH(UPDLOCK,HOLDLOCK) WHERE maHD=?")) {
                s.setString(1, ma);
                try (ResultSet r = s.executeQuery()) {
                    if (!r.next())
                        return null;
                }
            }
        for (HoaDon h : layDanhSach(c))
            if (h.getMaHD().equals(ma))
                return h;
        return null;
    }

    private List<ChiTietHoaDon> layChiTiet(Connection c, HoaDon hoaDon) throws SQLException {
        List<ChiTietHoaDon> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement("""
                SELECT d.*, p.maDV FROM dbo.ChiTietHoaDon d
                LEFT JOIN dbo.ChiTietPhieuKham p ON p.maCTPK=d.maCTPK
                WHERE d.maHD=? ORDER BY d.maCTHD
                """)) {
            s.setString(1, hoaDon.getMaHD());
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    ChiTietHoaDon d = new ChiTietHoaDon();
                    d.setMaCTHD(r.getString("maCTHD"));
                    var nguon = new ChiTietPhieuKham();
                    nguon.setMaCTPK(r.getString("maCTPK"));
                    nguon.setPhieuKham(hoaDon.getPhieuKham());
                    var dichVu = new DichVu();
                    dichVu.setMaDV(r.getString("maDV"));
                    nguon.setDichVu(dichVu);
                    d.setChiTietPhieuKham(nguon);
                    d.setTenDichVu(r.getString("tenDichVu"));
                    d.setSoLuong(r.getInt("soLuong"));
                    d.setDonGiaApDung(r.getBigDecimal("donGiaApDung"));
                    ds.add(d);
                }
            }
        }
        if (GiaoDichDAO.coCot(c,"ChiTietHoaDonKeHoach","maKhoanThu"))
            ds.addAll(LenhDAO.doc(c, """
                    SELECT d.maCTHD, d.tenDichVu, d.donGiaApDung, q.*, d.maHD, h.trangThai
                    FROM dbo.ChiTietHoaDonKeHoach d JOIN dbo.KhoanThuKeHoach q ON q.maKhoanThu=d.maKhoanThu
                    JOIN dbo.HoaDon h ON h.maHD=d.maHD WHERE d.maHD=? ORDER BY d.maCTHD
                    """, r -> {
                        var d = new ChiTietHoaDon();
                        d.setMaCTHD(r.getString("maCTHD"));
                        d.setKhoanThu(TaiChinhKeHoachDAO.doc(r));
                        d.setTenDichVu(r.getString("tenDichVu"));
                        d.setSoLuong(1);
                        d.setDonGiaApDung(r.getBigDecimal("donGiaApDung"));
                        return d;
                    }, hoaDon.getMaHD()));
        return ds;
    }

    public void them(Connection c, HoaDon h) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "INSERT dbo.HoaDon(maHD,maPhieuKham,maBN,maNVLap,ngayLap,trangThai) VALUES(?,?,?,?,?,'CHUA_THANH_TOAN')")) {
            s.setString(1, h.getMaHD());
            s.setString(2, h.getMaPhieuKham());
            s.setString(3, h.getBenhNhan().getMaBN());
            s.setString(4, h.getNhanVienLap().getMaNV());
            s.setTimestamp(5, Timestamp.valueOf(h.getNgayLap()));
            s.executeUpdate();
        }
        for (ChiTietHoaDon d : h.getChiTiet()) {
            if(d.getMaKhoanThu()!=null){
                if(d.getMaCTPK()!=null || d.getSoLuong()!=1)throw new IllegalArgumentException("Dòng khoản thu chỉ có một nguồn.");
                LenhDAO.ghi(c,"INSERT dbo.ChiTietHoaDonKeHoach(maCTHD,maHD,maKhoanThu,tenDichVu,soLuong,donGiaApDung) VALUES(?,?,?,?,1,?)",d.getMaCTHD(),h.getMaHD(),d.getMaKhoanThu(),d.getTenDichVu(),d.getDonGiaApDung());continue;
            }
            try (PreparedStatement s = c.prepareStatement(
                    "INSERT dbo.ChiTietHoaDon(maCTHD,maHD,maCTPK,tenDichVu,soLuong,donGiaApDung) VALUES(?,?,?,?,?,?)")) {
                s.setString(1, d.getMaCTHD());
                s.setString(2, h.getMaHD());
                s.setString(3, d.getMaCTPK());
                s.setString(4, d.getTenDichVu());
                s.setInt(5, d.getSoLuong());
                s.setBigDecimal(6, d.getDonGiaApDung());
                s.executeUpdate();
            }
    }

    }

    public void danhDauDaThu(Connection c, String ma) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "UPDATE dbo.HoaDon SET trangThai='DA_THANH_TOAN' WHERE maHD=? AND trangThai='CHUA_THANH_TOAN'")) {
            s.setString(1, ma);
            if (s.executeUpdate() != 1)
                throw new SQLException("Hóa đơn đã thanh toán hoặc thay đổi.");
        }
    }
}
