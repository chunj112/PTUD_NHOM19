package iuh.se.nhom19.dao.khambenh;

import iuh.se.nhom19.entity.enums.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.nhansu.PhongKham;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.entity.enums.TrangThaiKham;

public class PhieuKhamDAO {
    public static final String DIEU_KIEN_CHO_LAP_HOA_DON = """
            pk.trangThaiKham='DA_KHAM'
            AND EXISTS(SELECT 1 FROM dbo.ChiTietPhieuKham ct WHERE ct.maPhieuKham=pk.maPhieuKham)
            AND NOT EXISTS(SELECT 1 FROM dbo.HoaDon h WHERE h.maPhieuKham=pk.maPhieuKham)
            """;
    private static final String TRUY_VAN = """
            SELECT pk.*,bn.hoTen,bn.soDienThoai,bn.ngaySinh,bn.gioiTinh,bn.diaChi,
                nv.hoTen AS tenNhaSi,ph.tenPhong
            FROM dbo.PhieuKham pk %s
            JOIN dbo.BenhNhan bn ON bn.maBN=pk.maBN
            JOIN dbo.NhanVien nv ON nv.maNV=pk.maNhaSi
            JOIN dbo.PhongKham ph ON ph.maPhong=pk.maPhong
            """;

    public List<PhieuKham> layTheoNhaSi(Connection c, String maNhaSi, LocalDate ngay) throws SQLException {
        return layTheoNhaSi(c,maNhaSi,ngay,false);
    }

    public List<PhieuKham> layTheoNhaSi(Connection c,String maNhaSi,LocalDate ngay,boolean chiPhieuChuaXong)throws SQLException {
        String sql = TRUY_VAN.formatted("") + """
                WHERE pk.maNhaSi=? AND pk.ngayKham=? %s
                ORDER BY CASE pk.trangThaiKham WHEN 'CHO_KHAM' THEN 0 WHEN 'DANG_KHAM' THEN 1 ELSE 2 END,pk.soThuTu
                """.formatted(chiPhieuChuaXong?"AND pk.trangThaiKham IN ('CHO_KHAM','DANG_KHAM')":"");
        List<PhieuKham> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, maNhaSi);
            s.setDate(2, Date.valueOf(ngay));
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    ds.add(docPhieu(r));
                }
            }
        }
        return ds;
    }

    public PhieuKham timTheoMa(Connection ketNoi, String maPhieu, boolean khoa) throws SQLException {
        String sql = TRUY_VAN.formatted(khoa ? "WITH(UPDLOCK,HOLDLOCK)" : "") + " WHERE pk.maPhieuKham=?";
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setString(1, maPhieu);
            try (ResultSet ketQua = lenh.executeQuery()) {
                return ketQua.next() ? docPhieu(ketQua) : null;
            }
        }
    }

    public List<PhieuKham> layLichSu(Connection ketNoi, String maBN, String maPhieuHienTai, LocalDate tu, LocalDate den)
            throws SQLException {
        String sql = TRUY_VAN.formatted("")
                + " WHERE pk.maBN=? AND pk.maPhieuKham<>? AND pk.trangThaiKham='DA_KHAM' AND pk.ngayKham BETWEEN ? AND ? ORDER BY pk.ngayKham DESC,pk.thoiDiemTiepNhan DESC";
        List<PhieuKham> danhSach = new ArrayList<>();
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setString(1, maBN);
            lenh.setString(2, maPhieuHienTai);
            lenh.setDate(3, Date.valueOf(tu));
            lenh.setDate(4, Date.valueOf(den));
            try (ResultSet ketQua = lenh.executeQuery()) {
                while (ketQua.next())
                    danhSach.add(docPhieu(ketQua));
            }
        }
        return danhSach;
    }

    public boolean coHoaDon(Connection ketNoi, String maPhieu) throws SQLException {
        try (PreparedStatement lenh = ketNoi
                .prepareStatement("SELECT 1 FROM dbo.HoaDon WITH(HOLDLOCK) WHERE maPhieuKham=?")) {
            lenh.setString(1, maPhieu);
            try (ResultSet ketQua = lenh.executeQuery()) {
                return ketQua.next();
            }
        }
    }

    public void batDau(Connection ketNoi, String maPhieu, String maNhaSi, java.time.LocalDateTime luc)
            throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(
                "UPDATE dbo.PhieuKham SET trangThaiKham='DANG_KHAM',thoiDiemBatDau=? WHERE maPhieuKham=? AND maNhaSi=? AND trangThaiKham='CHO_KHAM'")) {
            lenh.setTimestamp(1, Timestamp.valueOf(luc));
            lenh.setString(2, maPhieu);
            lenh.setString(3, maNhaSi);
            if (lenh.executeUpdate() != 1)
                throw new SQLException("Phiếu đã thay đổi. Hãy tải lại danh sách.");
        }
    }

    public void hoanTat(Connection ketNoi, String maPhieu, String maNhaSi, String lamSan, String chanDoan,
            String ghiChu, java.time.LocalDateTime luc) throws SQLException {
        String sql = "UPDATE dbo.PhieuKham SET tinhTrangLamSan=?,chanDoan=?,ghiChu=?,trangThaiKham='DA_KHAM',thoiDiemHoanTat=? WHERE maPhieuKham=? AND maNhaSi=? AND trangThaiKham='DANG_KHAM'";
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setString(1, lamSan);
            lenh.setString(2, chanDoan);
            lenh.setString(3, ghiChu);
            lenh.setTimestamp(4, Timestamp.valueOf(luc));
            lenh.setString(5, maPhieu);
            lenh.setString(6, maNhaSi);
            if (lenh.executeUpdate() != 1)
                throw new SQLException("Phiếu đã thay đổi; không hoàn tất lại.");
        }
    }

    public void luuBanNhap(Connection c, String maPhieu, String maNS, int phienBan, String lamSan, String nhapTay,
            String chanDoan, String ghiChu) throws SQLException {
        if (LenhDAO.ghi(c, """
                UPDATE dbo.PhieuKham SET tinhTrangLamSan=?,chanDoanNhapTay=?,chanDoan=?,ghiChu=?,
                    phienBanNhap=phienBanNhap+1
                WHERE maPhieuKham=? AND maNhaSi=? AND trangThaiKham='DANG_KHAM' AND phienBanNhap=?
                """, lamSan, nhapTay, chanDoan, ghiChu, maPhieu, maNS, phienBan) != 1)
            throw new IllegalArgumentException("Bản nháp đã thay đổi. Mở lại phiếu trước khi lưu.");
    }

    private PhieuKham docPhieu(ResultSet ketQua) throws SQLException {
        BenhNhan benhNhan = new BenhNhan();
        benhNhan.setMaBN(ketQua.getString("maBN"));
        benhNhan.setHoTen(ketQua.getString("hoTen"));
        benhNhan.setSoDienThoai(ketQua.getString("soDienThoai"));
        benhNhan.setNgaySinh(ketQua.getDate("ngaySinh").toLocalDate());
        benhNhan.setGioiTinh(ketQua.getBoolean("gioiTinh"));
        benhNhan.setDiaChi(ketQua.getString("diaChi"));
        NhanVien nhaSi = new NhanVien();
        nhaSi.setMaNV(ketQua.getString("maNhaSi"));
        nhaSi.setHoTen(ketQua.getString("tenNhaSi"));
        PhongKham phong = new PhongKham();
        phong.setMaPhong(ketQua.getString("maPhong"));
        phong.setTenPhong(ketQua.getString("tenPhong"));
        PhieuKham phieu = new PhieuKham();
        phieu.setMaPhieuKham(ketQua.getString("maPhieuKham"));
        phieu.setMaLH(ketQua.getString("maLH"));
        if (coCot(ketQua, "maPC")) {
            phieu.setMaPC(ketQua.getString("maPC"));
            Timestamp batDau = ketQua.getTimestamp("thoiDiemBatDau"), xong = ketQua.getTimestamp("thoiDiemHoanTat");
            if (batDau != null)
                phieu.setThoiDiemBatDau(batDau.toLocalDateTime());
            if (xong != null)
                phieu.setThoiDiemHoanTat(xong.toLocalDateTime());
        }
        phieu.setBenhNhan(benhNhan);
        phieu.setNhaSi(nhaSi);
        phieu.setPhong(phong);
        phieu.setSoThuTu(ketQua.getInt("soThuTu"));
        phieu.setNgayCapSo(ketQua.getDate("ngayCapSo").toLocalDate());
        phieu.setNgayKham(ketQua.getDate("ngayKham").toLocalDate());
        phieu.setThoiDiemTiepNhan(ketQua.getTimestamp("thoiDiemTiepNhan").toLocalDateTime());
        phieu.setTrangThaiKham(TrangThaiKham.valueOf(ketQua.getString("trangThaiKham")));
        phieu.setLyDo(ketQua.getString("lyDo"));
        phieu.setTinhTrangLamSan(ketQua.getString("tinhTrangLamSan"));
        phieu.setChanDoan(ketQua.getString("chanDoan"));
        if (coCot(ketQua, "chanDoanNhapTay")) {
            phieu.setChanDoanNhapTay(ketQua.getString("chanDoanNhapTay"));
            phieu.setPhienBanNhap(ketQua.getInt("phienBanNhap"));
        }
        phieu.setGhiChu(ketQua.getString("ghiChu"));
        return phieu;
    }

    public void them(Connection c, PhieuKham p, Timestamp luc) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "INSERT dbo.PhieuKham(maPhieuKham,maBN,maLH,maNhaSi,maPhong,thoiDiemTiepNhan,ngayKham,lyDo,soThuTu,ngayCapSo,maPC) VALUES(?,?,?,?,?,?,?,?,?,?,?)")) {
            s.setString(1, p.getMaPhieuKham());
            s.setString(2, p.getBenhNhan().getMaBN());
            s.setString(3, p.getMaLH());
            s.setString(4, p.getNhaSi().getMaNV());
            s.setString(5, p.getPhong().getMaPhong());
            s.setTimestamp(6, luc);
            s.setDate(7, Date.valueOf(p.getNgayCapSo()));
            s.setString(8, p.getLyDo());
            s.setInt(9, p.getSoThuTu());
            s.setDate(10, Date.valueOf(p.getNgayCapSo()));
            s.setString(11, p.getMaPC());
            s.executeUpdate();
        }
    }

    private boolean coCot(ResultSet r, String cot) throws SQLException {
        for (int i = 1; i <= r.getMetaData().getColumnCount(); i++)
            if (r.getMetaData().getColumnLabel(i).equalsIgnoreCase(cot))
                return true;
        return false;
    }

    public boolean dangKhamKhac(Connection c, String maNV, String tru) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "SELECT 1 FROM dbo.PhieuKham WITH(UPDLOCK,HOLDLOCK) WHERE maNhaSi=? AND trangThaiKham='DANG_KHAM' AND maPhieuKham<>?")) {
            s.setString(1, maNV);
            s.setString(2, tru);
            try (ResultSet r = s.executeQuery()) {
                return r.next();
            }
        }
    }

    public boolean coPhieuChuaHoanTat(Connection c, String maBN, LocalDate ngay) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(
                "SELECT 1 FROM dbo.PhieuKham WITH(UPDLOCK,HOLDLOCK) WHERE maBN=? AND ngayKham=? AND trangThaiKham IN ('CHO_KHAM','DANG_KHAM')")) {
            s.setString(1, maBN);
            s.setDate(2, Date.valueOf(ngay));
            try (ResultSet r = s.executeQuery()) {
                return r.next();
            }
        }
    }

    public List<PhieuKham> layDaKhamChuaHoaDon(Connection c) throws SQLException {
        return layDaKhamChuaHoaDon(c,null);
    }

    public List<PhieuKham> layDaKhamChuaHoaDon(Connection c,LocalDate ngay)throws SQLException {
        String sql=TRUY_VAN.formatted("")+"""
                WHERE pk.trangThaiKham='DA_KHAM'
                AND NOT EXISTS(SELECT 1 FROM dbo.HoaDon h WHERE h.maPhieuKham=pk.maPhieuKham)
                """+(ngay==null?"":" AND pk.ngayKham=?")+" ORDER BY pk.ngayKham DESC,pk.soThuTu";
        var ds=new ArrayList<PhieuKham>();
        try(var s=c.prepareStatement(sql)){
            if(ngay!=null)s.setObject(1,ngay);
            try(var r=s.executeQuery()){while(r.next())ds.add(docPhieu(r));}
        }
        return ds;
    }

    public List<PhieuKham> layChoLapHoaDon(Connection c) throws SQLException {
        List<PhieuKham> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(TRUY_VAN.formatted("")
                + " WHERE " + DIEU_KIEN_CHO_LAP_HOA_DON + " ORDER BY pk.ngayKham DESC,pk.soThuTu");
                ResultSet r = s.executeQuery()) {
            while (r.next())
                ds.add(docPhieu(r));
        }
        return ds;
    }

    public List<PhieuKham> layTheoYTa(Connection c, String maYTa, LocalDate ngay) throws SQLException {
        // Quyền theo ca/phòng được áp ở truy vấn, GUI không thể mở rộng bằng đổi bộ
        // lọc.
        String sql = TRUY_VAN.formatted("") + " WHERE pk.ngayKham=? AND "+phamViYTa(c)
                + " ORDER BY CASE pk.trangThaiKham WHEN 'CHO_KHAM' THEN 0 WHEN 'DANG_KHAM' THEN 1 ELSE 2 END,pk.soThuTu";
        List<PhieuKham> ds = new ArrayList<>();
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setDate(1, Date.valueOf(ngay));
            s.setString(2, maYTa);
            try (ResultSet r = s.executeQuery()) {
                while (r.next())
                    ds.add(docPhieu(r));
            }
        }
        return ds;
    }

    private String phamViYTa(Connection c)throws SQLException {
        String khung=GiaoDichDAO.coCot(c,"PhieuKham","maPC")
                ? "EXISTS(SELECT 1 FROM dbo.PhanCong ns WHERE ns.maPC=pk.maPC AND ns.gioBatDau<yt.gioKetThuc AND ns.gioKetThuc>yt.gioBatDau)"
                : "CAST(pk.thoiDiemTiepNhan AS time)>=yt.gioBatDau AND CAST(pk.thoiDiemTiepNhan AS time)<yt.gioKetThuc";
        return "EXISTS(SELECT 1 FROM dbo.PhanCong yt WHERE yt.maNV=? AND yt.ngayLam=pk.ngayKham AND yt.maPhong=pk.maPhong AND "+khung+")";
    }

    public record HoanTatTrongNgay(long denHienTai,boolean thieuMoc) {}

    public HoanTatTrongNgay demHoanTat(Connection c,String ma,boolean yTa,LocalDateTime den)throws SQLException {
        if(!GiaoDichDAO.coCot(c,"PhieuKham","thoiDiemHoanTat"))return new HoanTatTrongNgay(0,true);
        LocalDateTime dau=den.toLocalDate().atStartOfDay();
        String sql="""
                SELECT COUNT_BIG(CASE WHEN pk.thoiDiemHoanTat>=? AND pk.thoiDiemHoanTat<=? THEN 1 END),
                       COUNT_BIG(CASE WHEN pk.thoiDiemHoanTat IS NULL THEN 1 END)
                FROM dbo.PhieuKham pk
                WHERE pk.trangThaiKham='DA_KHAM'
                  AND (pk.thoiDiemHoanTat BETWEEN ? AND ? OR (pk.thoiDiemHoanTat IS NULL AND pk.ngayKham=?))
                  AND
                """+(yTa?phamViYTa(c):"pk.maNhaSi=?");
        return LenhDAO.doc(c,sql,r->new HoanTatTrongNgay(r.getLong(1),r.getLong(2)>0),
                dau,den,dau,den,dau.toLocalDate(),ma).getFirst();
    }

    public PhieuKham layDangKham(Connection c, String maNS) throws SQLException {
        try (PreparedStatement s = c
                .prepareStatement(TRUY_VAN.formatted("") + " WHERE pk.maNhaSi=? AND pk.trangThaiKham='DANG_KHAM'")) {
            s.setString(1, maNS);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? docPhieu(r) : null;
            }
        }
    }
}
