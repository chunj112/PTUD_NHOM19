package iuh.se.nhom19.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.NhomRang;

/**
 * Các thao tác ghi được BUS gọi sau khi đã khóa phiếu cha trong transaction.
 */
public class ChiTietPhieuKhamDAO {
    public void nguonTinhPhi(Connection c,String phieu,String ct,String goi)throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.ChiTietPhieuKham SET maKHDTBaoGom=? WHERE maPhieuKham=? AND maCTPK=?",goi,phieu,ct)!=1)throw new IllegalArgumentException("Dịch vụ không thuộc phiếu.");
    }

    public void chotThongTinDichVu(Connection c, String maPhieu) throws SQLException {
        if (!GiaoDichDAO.coCot(c, "ChiTietPhieuKham", "tenDichVuKhiKham")) return;
        LenhDAO.ghi(c, """
                UPDATE ct
                SET tenDichVuKhiKham=COALESCE(ct.tenDichVuKhiKham,dv.tenDV),
                    donViKhiKham=COALESCE(ct.donViKhiKham,dv.donViTinh)
                FROM dbo.ChiTietPhieuKham ct JOIN dbo.DichVu dv ON dv.maDV=ct.maDV
                WHERE ct.maPhieuKham=?
                """, maPhieu);
    }

    public List<ChiTietPhieuKham> layTheoPhieu(Connection ketNoi, String maPhieu) throws SQLException {
        boolean coPhamVi = GiaoDichDAO.coDotNhieuLuot(ketNoi);
        boolean coThucHien = GiaoDichDAO.coCot(ketNoi, "ChiTietPhieuKham", "daThucHien");
        boolean coGoi = GiaoDichDAO.coCot(ketNoi, "ChiTietPhieuKham", "maKHDTBaoGom");
        boolean coThongTinKhiKham = GiaoDichDAO.coCot(ketNoi, "ChiTietPhieuKham", "tenDichVuKhiKham");
        boolean coNhom=DichVuDAO.coGiaNhom(ketNoi);
        String sql = """
                SELECT ct.*,dv.tenDV,dv.donViTinh,dv.donGia,dv.dangApDung%s
                FROM dbo.ChiTietPhieuKham ct JOIN dbo.DichVu dv ON dv.maDV=ct.maDV
                WHERE ct.maPhieuKham=? ORDER BY ct.maDV,ct.maCTPK
                """.formatted(coPhamVi ? ",dv.phamViRang" : "");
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
                    if (coPhamVi) dichVu.setPhamVi(DichVu.PhamVi.valueOf(ketQua.getString("phamViRang")));
                    ChiTietPhieuKham chiTiet = new ChiTietPhieuKham();
                    chiTiet.setMaCTPK(ketQua.getString("maCTPK"));
                    PhieuKham phieu = new PhieuKham();
                    phieu.setMaPhieuKham(maPhieu);
                    chiTiet.setPhieuKham(phieu);
                    chiTiet.setDichVu(dichVu);
                    if (coThongTinKhiKham) {
                        chiTiet.setThongTinDichVuKhiKham(ketQua.getString("tenDichVuKhiKham"),
                                ketQua.getString("donViKhiKham"));
                    }
                    chiTiet.setSoLuong(ketQua.getInt("soLuong"));
                    chiTiet.setDonGiaApDung(ketQua.getBigDecimal("donGiaApDung"));
                    chiTiet.setGhiChu(ketQua.getString("ghiChu"));
                    if(coNhom){
                        String nhom=ketQua.getString("nhomRangApDung");
                        if(nhom!=null)chiTiet.setNhomRangApDung(NhomRang.valueOf(nhom));
                    }
                    if (coThucHien)
                        chiTiet.setDaThucHien(ketQua.getBoolean("daThucHien"));
                    if (coGoi) chiTiet.setMaKHDTBaoGom(ketQua.getString("maKHDTBaoGom"));
                    if (coPhamVi) {
                        chiTiet.setMaDotBaoGom(ketQua.getString("maDotBaoGom"));
                        chiTiet.setPhamViHam(ketQua.getString("phamViHam"));
                    }
                    danhSach.add(chiTiet);
                }
            }
        }
        if (coPhamVi) {
            var soDo = new SoDoRangDAO();
            for (var d : danhSach) d.setRang(soDo.layLienKet(ketNoi, d.getMaCTPK()));
        }
        return danhSach;
    }

    public void luuPhamVi(Connection c, String phieu, String ct, String goi, String dot, String ham) throws SQLException {
        if (LenhDAO.ghi(c, """
                UPDATE dbo.ChiTietPhieuKham SET maKHDTBaoGom=?,maDotBaoGom=?,phamViHam=?,daThucHien=0
                WHERE maPhieuKham=? AND maCTPK=?
                """, goi, dot, ham, phieu, ct) != 1) throw new SQLException("Dịch vụ vừa thay đổi.");
    }

    public void chuyenSangPhacDo(Connection c,String phieu,String ct,String maPhacDo) throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.ChiTietPhieuKham SET maKHDTBaoGom=?
                WHERE maPhieuKham=? AND maCTPK=? AND maKHDTBaoGom IS NULL AND maDotBaoGom IS NULL
                """,maPhacDo,phieu,ct)!=1)throw new SQLException("Dịch vụ đã được chuyển hoặc vừa thay đổi.");
    }

    public void ganDotDaChuyen(Connection c,String phieu,String ct,String maPhacDo,String maDot) throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.ChiTietPhieuKham SET maDotBaoGom=?
                WHERE maPhieuKham=? AND maCTPK=? AND maKHDTBaoGom=? AND maDotBaoGom IS NULL
                """,maDot,phieu,ct,maPhacDo)!=1)throw new SQLException("Liên kết của dịch vụ vừa thay đổi.");
    }

    public void khoiPhucPhiRieng(Connection c,String maPhacDo) throws SQLException {
        LenhDAO.ghi(c,"""
                UPDATE ct SET maKHDTBaoGom=NULL FROM dbo.ChiTietPhieuKham ct
                JOIN dbo.PhieuKham p ON p.maPhieuKham=ct.maPhieuKham
                WHERE ct.maKHDTBaoGom=? AND ct.maDotBaoGom IS NULL AND p.trangThaiKham='DANG_KHAM'
                  AND NOT EXISTS (SELECT 1 FROM dbo.HoaDon h WHERE h.maPhieuKham=p.maPhieuKham)
                """,maPhacDo);
    }

    public List<ChiTietPhieuKham> layDichVuDaChuyen(Connection c,String maPhacDo) throws SQLException {
        var out=new ArrayList<ChiTietPhieuKham>();
        for(String phieu:LenhDAO.doc(c,"""
                SELECT DISTINCT maPhieuKham FROM dbo.ChiTietPhieuKham WHERE maKHDTBaoGom=? AND maDotBaoGom IS NULL
                """,r->r.getString(1),maPhacDo))
            layTheoPhieu(c,phieu).stream().filter(d->maPhacDo.equals(d.getMaKHDTBaoGom())&&d.getMaDotBaoGom()==null)
                    .forEach(out::add);
        return out;
    }

    public void xacNhanCaPhieu(Connection c, String phieu) throws SQLException {
        LenhDAO.ghi(c,"""
                UPDATE dbo.ChiTietPhieuKham SET daThucHien=1 WHERE maPhieuKham=?
                  AND (maKHDTBaoGom IS NULL OR maDotBaoGom IS NOT NULL)
                """,phieu);
    }

    public void luu(Connection ketNoi, ChiTietPhieuKham chiTiet, boolean them) throws SQLException {
        if(DichVuDAO.coGiaNhom(ketNoi)){
            String sql=them?"""
                    INSERT dbo.ChiTietPhieuKham(maDV,soLuong,donGiaApDung,ghiChu,nhomRangApDung,maCTPK,maPhieuKham)
                    VALUES(?,?,?,?,?,?,?)
                    """:"""
                    UPDATE dbo.ChiTietPhieuKham SET maDV=?,soLuong=?,donGiaApDung=?,ghiChu=?,nhomRangApDung=?
                    WHERE maCTPK=? AND maPhieuKham=?
                    """;
            if(LenhDAO.ghi(ketNoi,sql,chiTiet.getDichVu().getMaDV(),chiTiet.getSoLuong(),chiTiet.getDonGiaApDung(),
                    chiTiet.getGhiChu(),chiTiet.getNhomRangApDung(),chiTiet.getMaCTPK(),chiTiet.getPhieuKham().getMaPhieuKham())!=1)
                throw new SQLException("Dịch vụ vừa thay đổi. Hãy mở lại phiếu khám.");
            return;
        }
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
        if (GiaoDichDAO.coCot(ketNoi, "ChiTietPhieuKhamRang", "soRangFDI"))
            LenhDAO.ghi(ketNoi, "DELETE dbo.ChiTietPhieuKhamRang WHERE maCTPK=?", maCTPK);
        try (PreparedStatement lenh = ketNoi
                .prepareStatement("DELETE dbo.ChiTietPhieuKham WHERE maPhieuKham=? AND maCTPK=?")) {
            lenh.setString(1, maPhieu);
            lenh.setString(2, maCTPK);
            if (lenh.executeUpdate() != 1)
                throw new SQLException("Dịch vụ không còn tồn tại trên phiếu.");
        }
    }
}
