package iuh.se.nhom19.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import iuh.se.nhom19.entity.DichVu;

public class DichVuDAO {
    public List<DichVu> layDangApDung(Connection ketNoi) throws SQLException {
        List<DichVu> danhSach = new ArrayList<>();
        try (PreparedStatement lenh = ketNoi
                .prepareStatement("SELECT * FROM dbo.DichVu WHERE dangApDung=1 ORDER BY maDV");
                ResultSet ketQua = lenh.executeQuery()) {
            while (ketQua.next())
                danhSach.add(docDichVu(ketQua));
        }
        return danhSach;
    }

    public DichVu timTheoMa(Connection ketNoi, String maDV) throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement("SELECT * FROM dbo.DichVu WHERE maDV=?")) {
            lenh.setString(1, maDV);
            try (ResultSet ketQua = lenh.executeQuery()) {
                return ketQua.next() ? docDichVu(ketQua) : null;
            }
        }
    }

    private DichVu docDichVu(ResultSet ketQua) throws SQLException {
        DichVu dichVu = new DichVu();
        dichVu.setMaDV(ketQua.getString("maDV"));
        dichVu.setTenDV(ketQua.getString("tenDV"));
        dichVu.setDonViTinh(ketQua.getString("donViTinh"));
        dichVu.setDonGia(ketQua.getBigDecimal("donGia"));
        dichVu.setThoiGianThucHien(ketQua.getInt("thoiGianThucHien"));
        dichVu.setMoTa(ketQua.getString("moTa"));
        dichVu.setDangApDung(ketQua.getBoolean("dangApDung"));
        return dichVu;
    }

    public java.util.List<DichVu> layTatCa(Connection c) throws SQLException {
        java.util.List<DichVu> ds = new java.util.ArrayList<>();
        try (PreparedStatement s = c.prepareStatement("SELECT * FROM dbo.DichVu ORDER BY maDV");
                ResultSet r = s.executeQuery()) {
            while (r.next())
                ds.add(docDichVu(r));
        }
        return ds;
    }

    public void luu(Connection c, DichVu d, boolean them) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(them
                ? "INSERT dbo.DichVu(tenDV,donViTinh,donGia,thoiGianThucHien,moTa,dangApDung,maDV) VALUES(?,?,?,?,?,?,?)"
                : "UPDATE dbo.DichVu SET tenDV=?,donViTinh=?,donGia=?,thoiGianThucHien=?,moTa=?,dangApDung=? WHERE maDV=?")) {
            s.setString(1, d.getTenDV());
            s.setString(2, d.getDonViTinh());
            s.setBigDecimal(3, d.getDonGia());
            s.setInt(4, d.getThoiGianThucHien());
            s.setString(5, d.getMoTa());
            s.setBoolean(6, d.isDangApDung());
            s.setString(7, d.getMaDV());
            if (s.executeUpdate() != 1)
                throw new SQLException("Dịch vụ không còn tồn tại.");
        }
    }
}
