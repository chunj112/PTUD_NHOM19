package iuh.se.nhom19.dao.khambenh;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import static iuh.se.nhom19.dao.common.LenhDAO.*;
import iuh.se.nhom19.entity.khambenh.ChiTietDonThuoc;
import iuh.se.nhom19.entity.khambenh.DonThuoc;
import iuh.se.nhom19.dao.danhmuc.ThuocDAO;

public final class DonThuocDAO {
    private static LocalDateTime luc(Timestamp t){return t==null?null:t.toLocalDateTime();}
    public DonThuoc theoPhieu(Connection c, String phieu) throws SQLException {
        canBang(c,"DonThuoc","maDon",ThuocDAO.SCRIPT);
        var ds = doc(c, """
                SELECT d.maDon,d.maPhieuKham,d.maNhaSi,n.hoTen,d.ngayKe,d.loiDan,d.lanSua,d.lucPhatHanh,d.daBo,d.duLieuPhatHanh
                FROM dbo.DonThuoc d JOIN dbo.NhanVien n ON n.maNV=d.maNhaSi WHERE d.maPhieuKham=?
                """, r->new DonThuoc(r.getInt(1),r.getString(2),r.getString(3),r.getNString(4),
                r.getTimestamp(5).toLocalDateTime(),r.getNString(6),r.getInt(7),luc(r.getTimestamp(8)),
                r.getBoolean(9),List.of(),r.getNString(10)), phieu);
        if(ds.isEmpty()) return null;
        var d=ds.getFirst();
        var cacThuoc=doc(c, """
                SELECT maThuoc,tenThuoc,hamLuong,donVi,soLuong,soNgay,huongDan
                FROM dbo.ChiTietDonThuoc WHERE maDon=? ORDER BY thuTu
                """,r->new ChiTietDonThuoc(r.getObject(1,Integer.class),r.getNString(2),r.getNString(3),r.getNString(4),
                r.getInt(5),r.getObject(6,Integer.class),r.getNString(7)),d.maDon());
        return new DonThuoc(d.maDon(),d.maPhieu(),d.maNhaSi(),d.tenNhaSi(),d.ngayKe(),d.loiDan(),
                d.lanSua(),d.lucPhatHanh(),d.daBo(),cacThuoc,d.duLieuPhatHanh());
    }

    public void luu(Connection c, DonThuoc cu, String phieu, String nhaSi, LocalDateTime luc,
                    String loiDan, List<ChiTietDonThuoc> thuoc) throws SQLException {
        int id;
        if(cu==null) {
            id=doc(c,"INSERT dbo.DonThuoc(maPhieuKham,maNhaSi,ngayKe,loiDan) OUTPUT inserted.maDon VALUES(?,?,?,?)",
                    r->r.getInt(1),phieu,nhaSi,luc,loiDan).getFirst();
        } else {
            id=cu.maDon();
            ghi(c,"UPDATE dbo.DonThuoc SET loiDan=?,lanSua=lanSua+1,daBo=0 WHERE maDon=?",loiDan,id);
            ghi(c,"DELETE dbo.ChiTietDonThuoc WHERE maDon=?",id);
        }
        try (var s=c.prepareStatement("""
                INSERT dbo.ChiTietDonThuoc(maDon,thuTu,maThuoc,tenThuoc,hamLuong,donVi,soLuong,soNgay,huongDan)
                VALUES(?,?,?,?,?,?,?,?,?)
                """)) {
            int stt=0;
            for(var t:thuoc) {
                s.setInt(1,id);s.setInt(2,++stt);s.setObject(3,t.maThuoc());
                s.setNString(4,t.ten());s.setNString(5,t.hamLuong());s.setNString(6,t.donVi());
                s.setInt(7,t.soLuong());s.setObject(8,t.soNgay());s.setNString(9,t.huongDan());s.addBatch();
            }
            s.executeBatch();
        }
    }

    public void bo(Connection c, int id) throws SQLException {
        ghi(c,"UPDATE dbo.DonThuoc SET daBo=1,lanSua=lanSua+1 WHERE maDon=?",id);
    }
    public void phatHanh(Connection c, int id, LocalDateTime luc,String duLieu) throws SQLException {
        ghi(c,"UPDATE dbo.DonThuoc SET lucPhatHanh=COALESCE(lucPhatHanh,?),duLieuPhatHanh=? WHERE maDon=? AND duLieuPhatHanh IS NULL",
                luc,duLieu,id);
    }
}
