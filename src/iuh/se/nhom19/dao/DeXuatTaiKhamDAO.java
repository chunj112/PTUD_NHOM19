package iuh.se.nhom19.dao;
import java.sql.*;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.*;
public class DeXuatTaiKhamDAO {
    private static final String DOC="SELECT dx.*,bn.hoTen,bn.soDienThoai FROM dbo.DeXuatTaiKham dx JOIN dbo.BenhNhan bn ON bn.maBN=dx.maBN ";
    public List<DeXuatTaiKham> lay(Connection c,String dieuKien,Object... args)throws SQLException {
        LenhDAO.canBang(c,"DeXuatTaiKham","maDX","10_DE_XUAT_TAI_KHAM.sql");
        var ds=LenhDAO.doc(c,DOC+dieuKien+" ORDER BY dx.tuNgay,dx.maDX",r->new DeXuatTaiKham(r.getString("maDX"),r.getString("maBN"),r.getString("maPhieuKhamNguon"),r.getString("maNhaSi"),r.getString("maDotDieuTri"),r.getObject("tuNgay",LocalDate.class),r.getObject("denNgay",LocalDate.class),r.getInt("thoiLuongDuKien"),r.getString("lyDo"),r.getString("ghiChu"),r.getString("trangThai"),r.getString("hoTen"),r.getString("soDienThoai"),new ArrayList<>()),args);
        for(var d:ds)d.dichVu().addAll(LenhDAO.doc(c,"SELECT * FROM dbo.DeXuatTaiKhamDichVu WHERE maDX=? ORDER BY thuTu",r->new DichVuLichHen(r.getString("maDV"),r.getString("tenDuKien"),r.getInt("thoiLuongDuKien")),d.maDX()));
        return ds;
    }
    public DeXuatTaiKham tim(Connection c,String ma)throws SQLException {
        var ds=lay(c,"WHERE dx.maDX=?",ma);
        return ds.isEmpty()?null:ds.get(0);
    }
    public boolean coDeXuat(Connection c,String dot)throws SQLException {
        return !LenhDAO.doc(c,"SELECT maDX FROM dbo.DeXuatTaiKham WHERE maDotDieuTri=? AND trangThai<>'DA_HUY'",r->r.getString(1),dot).isEmpty();
    }
    public void them(Connection c,DeXuatTaiKham d)throws SQLException {
        LenhDAO.ghi(c,"INSERT dbo.DeXuatTaiKham(maDX,maBN,maPhieuKhamNguon,maNhaSi,maDotDieuTri,tuNgay,denNgay,thoiLuongDuKien,lyDo,ghiChu,trangThai) VALUES(?,?,?,?,?,?,?,?,?,?,'CHO_DAT_LICH')",d.maDX(),d.maBN(),d.maPhieuKhamNguon(),d.maNhaSi(),d.maDotDieuTri(),d.tuNgay(),d.denNgay(),d.thoiLuongDuKien(),d.lyDo(),d.ghiChu());
        int i=0;
        for(var dv:d.dichVu())LenhDAO.ghi(c,"INSERT dbo.DeXuatTaiKhamDichVu(maDX,maDV,tenDuKien,thoiLuongDuKien,thuTu) VALUES(?,?,?,?,?)",d.maDX(),dv.getMaDV(),dv.getTenDV(),dv.getThoiLuong(),++i);
    }
    public void trangThai(Connection c,String ma,String tt)throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.DeXuatTaiKham SET trangThai=? WHERE maDX=?",tt,ma)!=1)throw new SQLException("Đề xuất vừa thay đổi.");
    }
}
