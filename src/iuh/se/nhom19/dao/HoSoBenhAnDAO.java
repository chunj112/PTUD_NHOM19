package iuh.se.nhom19.dao;

import java.sql.*;
import iuh.se.nhom19.entity.BenhNhan;
import iuh.se.nhom19.entity.HoSoBenhAn;

public class HoSoBenhAnDAO {
    public boolean daCoHoSo(Connection c, String maBN) throws SQLException {
        try (PreparedStatement s = c.prepareStatement("SELECT 1 FROM dbo.HoSoBenhAn WHERE maBN=?")) {
            s.setString(1, maBN);
            try (ResultSet r = s.executeQuery()) {
                return r.next();
            }
        }
    }

    public HoSoBenhAn timTheoBenhNhan(Connection ketNoi, String maBN, boolean khoa) throws SQLException {
        String sql = "SELECT *, (SELECT COUNT(*) FROM dbo.PhieuKham p WHERE p.maBN=dbo.HoSoBenhAn.maBN) AS soLanKham FROM dbo.HoSoBenhAn "
                + (khoa ? "WITH(UPDLOCK,HOLDLOCK) " : "") + "WHERE maBN=?";
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setString(1, maBN);
            try (ResultSet ketQua = lenh.executeQuery()) {
                if (!ketQua.next())
                    return null;
                HoSoBenhAn hoSo = new HoSoBenhAn();
                hoSo.setMaHSBA(ketQua.getString("maHSBA"));
                BenhNhan benhNhan = new BenhNhan();
                benhNhan.setMaBN(ketQua.getString("maBN"));
                hoSo.setBenhNhan(benhNhan);
                hoSo.setSoLanKham(ketQua.getInt("soLanKham"));
                hoSo.setTienSuBenh(ketQua.getString("tienSuBenh"));
                hoSo.setTienSuDiUng(ketQua.getString("tienSuDiUng"));
                hoSo.setGhiChuCanhBao(ketQua.getString("ghiChuCanhBao"));
                hoSo.setNgayTao(ketQua.getTimestamp("ngayTao").toLocalDateTime());
                hoSo.setNgayCapNhatGanNhat(ketQua.getTimestamp("ngayCapNhatGanNhat").toLocalDateTime());
                return hoSo;
            }
        }
    }

    public void capNhatTienSu(Connection ketNoi, String maBN, String tienSu, String diUng, String canhBao)
            throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(
                "UPDATE dbo.HoSoBenhAn SET tienSuBenh=?,tienSuDiUng=?,ghiChuCanhBao=?,ngayCapNhatGanNhat=? WHERE maBN=?")) {
            lenh.setString(1, tienSu);
            lenh.setString(2, diUng);
            lenh.setString(3, canhBao);
            lenh.setTimestamp(4, Timestamp.valueOf(iuh.se.nhom19.utils.ThoiGian.bayGio()));
            lenh.setString(5, maBN);
            if (lenh.executeUpdate() != 1)
                throw new SQLException("Không tìm thấy hồ sơ bệnh án.");
        }
    }

    public void taoNeuChuaCo(Connection c, String maBN) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "IF NOT EXISTS(SELECT 1 FROM dbo.HoSoBenhAn WITH(UPDLOCK,HOLDLOCK) WHERE maBN=?) INSERT dbo.HoSoBenhAn(maHSBA,maBN,ngayTao,ngayCapNhatGanNhat) VALUES(?,?,?,?)")) {
            s.setString(1, maBN);
            s.setString(2, "HS" + maBN.substring(2));
            s.setString(3, maBN);
            s.setTimestamp(4, Timestamp.valueOf(iuh.se.nhom19.utils.ThoiGian.bayGio()));
            s.setTimestamp(5, Timestamp.valueOf(iuh.se.nhom19.utils.ThoiGian.bayGio()));
            s.executeUpdate();
        }
    }
}
