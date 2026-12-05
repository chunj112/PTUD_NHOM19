package iuh.se.nhom19.dao.hosobenhan;
import java.sql.*;
import java.util.*;
import iuh.se.nhom19.entity.hosobenhan.TinhTrangRang;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
public class SoDoRangDAO {
    public record GhiNhan(TinhTrangRang rang,java.time.LocalDateTime thoiDiem,String nguoiGhi) {}

    public List<GhiNhan> layGhiNhan(Connection c,String maPhieu)throws SQLException {
        sanSang(c);
        return LenhDAO.doc(c,"""
                SELECT t.soRangFDI,t.matRang,t.tinhTrang,t.giaiDoan,t.ghiChu,t.thoiDiemGhiNhan,n.hoTen
                FROM dbo.TinhTrangRang t LEFT JOIN dbo.NhanVien n ON n.maNV=t.maNV
                WHERE t.maPhieuKham=? ORDER BY t.soRangFDI
                """,r->new GhiNhan(new TinhTrangRang(r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5)),
                r.getObject(6,java.time.LocalDateTime.class),r.getString(7)),maPhieu);
    }
    private void sanSang(Connection c) throws SQLException {
        if(!GiaoDichDAO.coCot(c,"TinhTrangRang","soRangFDI"))
        throw new IllegalArgumentException("Cần chạy database/08_SO_DO_RANG.sql để dùng sơ đồ răng.");
    }
    public List<TinhTrangRang> lay(Connection c,String ma) throws SQLException {
        sanSang(c);
        var ds=new ArrayList<TinhTrangRang>();
        try(var s=c.prepareStatement("SELECT * FROM dbo.TinhTrangRang WHERE maPhieuKham=? ORDER BY soRangFDI")) {
            s.setString(1,ma);
            try(var r=s.executeQuery()) {
                while(r.next()) ds.add(new TinhTrangRang(r.getInt("soRangFDI"),r.getString("matRang"),r.getString("tinhTrang"),r.getString("giaiDoan"),r.getString("ghiChu")));
            }
        }
        return ds;
    }
    public List<TinhTrangRang> layGanNhat(Connection c, String benhNhan, String phieuHienTai) throws SQLException {
        sanSang(c);
        return LenhDAO.doc(c, """
                WITH Xep AS (
                  SELECT t.*,ROW_NUMBER() OVER(PARTITION BY t.soRangFDI
                    ORDER BY p.thoiDiemTiepNhan DESC,p.maPhieuKham DESC) AS rn
                  FROM dbo.TinhTrangRang t JOIN dbo.PhieuKham p ON p.maPhieuKham=t.maPhieuKham
                  WHERE p.maBN=? AND p.maPhieuKham<>? AND p.trangThaiKham='DA_KHAM'
                )
                SELECT * FROM Xep WHERE rn=1 ORDER BY soRangFDI
                """, r -> new TinhTrangRang(r.getInt("soRangFDI"),r.getString("matRang"),r.getString("tinhTrang"),
                        r.getString("giaiDoan"),r.getString("ghiChu")), benhNhan, phieuHienTai);
    }
    public void luu(Connection c,String ma,String nv,List<TinhTrangRang> ds) throws SQLException {
        sanSang(c);
        for(var d:ds) {
            try(var s=c.prepareStatement("UPDATE dbo.TinhTrangRang SET matRang=?,tinhTrang=?,giaiDoan=?,ghiChu=?,thoiDiemGhiNhan=SYSDATETIME(),maNV=? WHERE maPhieuKham=? AND soRangFDI=?")) {
                gan(s,d,ma,nv);
                if(s.executeUpdate()==1) continue;
            }
            try(var s=c.prepareStatement("INSERT dbo.TinhTrangRang(matRang,tinhTrang,giaiDoan,ghiChu,maNV,maPhieuKham,soRangFDI) VALUES(?,?,?,?,?,?,?)")) {
                gan(s,d,ma,nv);
                s.executeUpdate();
            }
        }
    }
    public void bo(Connection c,String ma,int fdi)throws SQLException {
        try(var s=c.prepareStatement("DELETE FROM dbo.TinhTrangRang WHERE maPhieuKham=? AND soRangFDI=?")){
            s.setString(1,ma);s.setInt(2,fdi);s.executeUpdate();
        }
    }
    private void gan(PreparedStatement s,TinhTrangRang d,String ma,String nv) throws SQLException {
        s.setString(1,d.matRang());
        s.setString(2,d.tinhTrang());
        s.setString(3,d.giaiDoan());
        s.setString(4,d.ghiChu());
        s.setString(5,nv);
        s.setString(6,ma);
        s.setInt(7,d.soRangFDI());
    }
    public Set<Integer> layLienKet(Connection c,String maCT) throws SQLException {
        sanSang(c);
        var ds=new TreeSet<Integer>();
        try(var s=c.prepareStatement("SELECT soRangFDI FROM dbo.ChiTietPhieuKhamRang WHERE maCTPK=?")) {
            s.setString(1,maCT);
            try(var r=s.executeQuery()){
                while(r.next())ds.add(r.getInt(1));
            }
        }
        return ds;
    }
    public void lienKet(Connection c,String maCT,Set<Integer> rang) throws SQLException {
        sanSang(c);
        try(var s=c.prepareStatement("DELETE dbo.ChiTietPhieuKhamRang WHERE maCTPK=?")){
            s.setString(1,maCT);
            s.executeUpdate();
        }
        try(var s=c.prepareStatement("INSERT dbo.ChiTietPhieuKhamRang(maCTPK,soRangFDI) VALUES(?,?)")) {
            for(int fdi:rang){
                s.setString(1,maCT);
                s.setInt(2,fdi);
                s.addBatch();
            }
            s.executeBatch();
        }
    }
}
