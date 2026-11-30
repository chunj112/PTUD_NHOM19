package iuh.se.nhom19.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import iuh.se.nhom19.entity.*;

/**
 * Các thao tác ghi được BUS gọi sau khi đã khóa phiếu cha trong transaction.
 */
public class ChiTietPhieuKhamDAO {
    public void nguonTinhPhi(Connection c,String phieu,String ct,String goi)throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.ChiTietPhieuKham SET maKHDTBaoGom=? WHERE maPhieuKham=? AND maCTPK=?",goi,phieu,ct)!=1)throw new IllegalArgumentException("Dịch vụ không thuộc phiếu.");
    }
    public List<ChiTietPhieuKham> layTheoPhieu(Connection ketNoi, String maPhieu) throws SQLException {
        String sql = """
                SELECT ct.*,dv.tenDV,dv.donViTinh,dv.donGia,dv.dangApDung
                FROM dbo.ChiTietPhieuKham ct JOIN dbo.DichVu dv ON dv.maDV=ct.maDV
                WHERE ct.maPhieuKham=? ORDER BY ct.maDV,ct.maCTPK
                """;
        List<ChiTietPhieuKham> danhSach = new ArrayList<>();
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setString(1, maPhieu);
            try (ResultSet ketQua = lenh.executeQuery()) {
                while (ketQua.next()) {
                    DichVu dichVu = new DichVu();
                    dichVu.setMaDV(ketQua.getString("maDV"));
                    dichVu.setTenDV(ketQua.getString("tenDV"));
                    dichVu.setDonViTinh(ketQua.getString("donViTinh"));
                    dichVu.setDonGia(ketQua.getBigDecimal("donGia"));
                    dichVu.setDangApDung(ketQua.getBoolean("dangApDung"));
                    ChiTietPhieuKham chiTiet = new ChiTietPhieuKham();
                    chiTiet.setMaCTPK(ketQua.getString("maCTPK"));
                    PhieuKham phieu = new PhieuKham();
                    phieu.setMaPhieuKham(maPhieu);
                    chiTiet.setPhieuKham(phieu);
                    chiTiet.setDichVu(dichVu);
                    chiTiet.setSoLuong(ketQua.getInt("soLuong"));
                    chiTiet.setDonGiaApDung(ketQua.getBigDecimal("donGiaApDung"));
                    chiTiet.setGhiChu(ketQua.getString("ghiChu"));
                    if (GiaoDichDAO.coCot(ketNoi, "ChiTietPhieuKham", "daThucHien"))
                        chiTiet.setDaThucHien(ketQua.getBoolean("daThucHien"));
                    if(GiaoDichDAO.coCot(ketNoi,"ChiTietPhieuKham","maKHDTBaoGom")) chiTiet.setMaKHDTBaoGom(ketQua.getString("maKHDTBaoGom"));
                    danhSach.add(chiTiet);
                }
            }
        }
        return danhSach;
    }

    public void luu(Connection ketNoi, ChiTietPhieuKham chiTiet, boolean them) throws SQLException {
        String sql = them
                ? "INSERT dbo.ChiTietPhieuKham(maDV,soLuong,donGiaApDung,ghiChu,maCTPK,maPhieuKham) VALUES(?,?,?,?,?,?)"
                : "UPDATE dbo.ChiTietPhieuKham SET maDV=?,soLuong=?,donGiaApDung=?,ghiChu=? WHERE maCTPK=? AND maPhieuKham=?";
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setString(1, chiTiet.getDichVu().getMaDV());
            lenh.setInt(2, chiTiet.getSoLuong());
            lenh.setBigDecimal(3, chiTiet.getDonGiaApDung());
            lenh.setString(4, chiTiet.getGhiChu());
            lenh.setString(5, chiTiet.getMaCTPK());
            lenh.setString(6, chiTiet.getPhieuKham().getMaPhieuKham());
            if (lenh.executeUpdate() != 1)
                throw new SQLException("Dịch vụ vừa thay đổi. Hãy mở lại phiếu khám.");
        }
    }

    public void xacNhan(Connection c, String maPhieu, String maCT, boolean daThucHien) throws SQLException {
        if (!GiaoDichDAO.coCot(c, "ChiTietPhieuKham", "daThucHien"))
            throw new IllegalArgumentException("Cần chạy database/07_DICH_VU_THUC_HIEN.sql trước khi xác nhận dịch vụ.");
        try (PreparedStatement s = c.prepareStatement("UPDATE dbo.ChiTietPhieuKham SET daThucHien=? WHERE maPhieuKham=? AND maCTPK=?")) {
            s.setBoolean(1, daThucHien); s.setString(2, maPhieu); s.setString(3, maCT);
            if (s.executeUpdate()!=1) throw new SQLException("Dịch vụ vừa thay đổi.");
        }
    }

    public void xoa(Connection ketNoi, String maPhieu, String maCTPK) throws SQLException {
        try (PreparedStatement lenh = ketNoi
                .prepareStatement("DELETE dbo.ChiTietPhieuKham WHERE maPhieuKham=? AND maCTPK=?")) {
            lenh.setString(1, maPhieu);
            lenh.setString(2, maCTPK);
            if (lenh.executeUpdate() != 1)
                throw new SQLException("Dịch vụ không còn tồn tại trên phiếu.");
        }
    }
}
