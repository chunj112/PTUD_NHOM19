package iuh.se.nhom19.dao.hosobenhan;

import java.sql.*;
import iuh.se.nhom19.entity.hosobenhan.HoSoBenhAn;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;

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
        boolean coEMR=coThongTinEMR(ketNoi);
        String sql = "SELECT *, (SELECT COUNT(*) FROM dbo.PhieuKham p WHERE p.maBN=dbo.HoSoBenhAn.maBN) AS soLanKham FROM dbo.HoSoBenhAn "
                + (khoa ? "WITH(UPDLOCK,HOLDLOCK) " : "") + "WHERE maBN=?";
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setString(1, maBN);
            try (ResultSet ketQua = lenh.executeQuery()) {
                if (!ketQua.next())
                    return null;
                HoSoBenhAn hoSo = new HoSoBenhAn();
                hoSo.setMaHSBA(ketQua.getString("maHSBA"));
                hoSo.setSoLanKham(ketQua.getInt("soLanKham"));
                hoSo.setTienSuBenh(ketQua.getString("tienSuBenh"));
                hoSo.setTienSuDiUng(ketQua.getString("tienSuDiUng"));
                hoSo.setGhiChuCanhBao(ketQua.getString("ghiChuCanhBao"));
                if(coEMR){
                    hoSo.setThuocDangDung(ketQua.getString("thuocDangDung"));
                    hoSo.setTinhTrangDacBiet(ketQua.getString("tinhTrangDacBiet"));
                    hoSo.setTienSuNhaKhoa(ketQua.getString("tienSuNhaKhoa"));
                }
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
            lenh.setTimestamp(4, Timestamp.valueOf(iuh.se.nhom19.utils.time.ThoiGian.bayGio()));
            lenh.setString(5, maBN);
            if (lenh.executeUpdate() != 1)
                throw new SQLException("Không tìm thấy hồ sơ bệnh án.");
        }
    }

    private static boolean coThongTinEMR(Connection c)throws SQLException {
        return GiaoDichDAO.coCot(c,"HoSoBenhAn","thuocDangDung")
                &&GiaoDichDAO.coCot(c,"HoSoBenhAn","tinhTrangDacBiet")
                &&GiaoDichDAO.coCot(c,"HoSoBenhAn","tienSuNhaKhoa");
    }

    public void capNhatThongTinEMR(Connection c,String maBN,String thuoc,String dacBiet,String nhaKhoa)throws SQLException {
        if(!coThongTinEMR(c)){
            if(thuoc==null&&dacBiet==null&&nhaKhoa==null)return;
            throw new IllegalArgumentException("Cần chạy script 20_HO_SO_BENH_AN_EMR.sql để lưu các trường bệnh án mới.");
        }
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.HoSoBenhAn SET thuocDangDung=?,tinhTrangDacBiet=?,tienSuNhaKhoa=? WHERE maBN=?
                """,thuoc,dacBiet,nhaKhoa,maBN)!=1)throw new SQLException("Không tìm thấy hồ sơ bệnh án.");
    }

    public void taoNeuChuaCo(Connection c, String maBN) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "IF NOT EXISTS(SELECT 1 FROM dbo.HoSoBenhAn WITH(UPDLOCK,HOLDLOCK) WHERE maBN=?) INSERT dbo.HoSoBenhAn(maHSBA,maBN,ngayTao,ngayCapNhatGanNhat) VALUES(?,?,?,?)")) {
            s.setString(1, maBN);
            s.setString(2, "HS" + maBN.substring(2));
            s.setString(3, maBN);
            s.setTimestamp(4, Timestamp.valueOf(iuh.se.nhom19.utils.time.ThoiGian.bayGio()));
            s.setTimestamp(5, Timestamp.valueOf(iuh.se.nhom19.utils.time.ThoiGian.bayGio()));
            s.executeUpdate();
        }
    }
}
