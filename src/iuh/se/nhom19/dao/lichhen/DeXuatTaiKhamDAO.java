package iuh.se.nhom19.dao.lichhen;
import java.sql.*;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.lichhen.DeXuatTaiKham;
import iuh.se.nhom19.entity.lichhen.DichVuLichHen;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.dao.phacdo.BuoiDieuTriDAO;
public class DeXuatTaiKhamDAO {
    private static final String NOI_DUNG="""
            dx.*,bn.hoTen,bn.soDienThoai,kh.ten AS tenPhacDo,dd.ten AS tenDot,nv.hoTen AS tenNhaSi,
            CAST(CASE WHEN EXISTS(SELECT 1 FROM dbo.LichHen h WHERE h.maDX=dx.maDX AND h.trangThai='DA_HUY')
                THEN 1 ELSE 0 END AS bit) AS datLai,
            (SELECT TOP 1 h.maLH FROM dbo.LichHen h WHERE h.maDX=dx.maDX
                AND h.trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN') ORDER BY h.ngayHen DESC,h.gioBatDau DESC) AS maLichHieuLuc%s
            FROM dbo.DeXuatTaiKham dx JOIN dbo.BenhNhan bn ON bn.maBN=dx.maBN
            JOIN dbo.NhanVien nv ON nv.maNV=dx.maNhaSi
            LEFT JOIN dbo.DotDieuTri dd ON dd.maDot=dx.maDotDieuTri
            LEFT JOIN dbo.KeHoachDieuTri kh ON kh.maKHDT=dd.maKHDT
            %s
            """;
    public List<DeXuatTaiKham> lay(Connection c,String dieuKien,Object... args)throws SQLException {
        return doc(c,"SELECT ",dieuKien,args);
    }
    public int demChoDatLich(Connection c,String dieuKien)throws SQLException {
        LenhDAO.canBang(c,"DeXuatTaiKham","maDX","10_DE_XUAT_TAI_KHAM.sql");
        String ma=BuoiDieuTriDAO.coBuoi(c)?"COALESCE('BUOI:'+dx.maBuoi,dx.maDX)":"dx.maDX";
        return LenhDAO.doc(c,"SELECT COUNT(DISTINCT "+ma+") FROM dbo.DeXuatTaiKham dx WHERE "+dieuKien,
                r->r.getInt(1)).getFirst();
    }
    public List<DeXuatTaiKham> goiY(Connection c,String dieuKien,int gioiHan,String tuKhoa)throws SQLException {
        return doc(c,"SELECT TOP (?) ",dieuKien,gioiHan,"%"+tuKhoa+"%");
    }
    private List<DeXuatTaiKham> doc(Connection c,String cauSelect,String dieuKien,Object... args)throws SQLException {
        LenhDAO.canBang(c,"DeXuatTaiKham","maDX","10_DE_XUAT_TAI_KHAM.sql");
        boolean v6=BuoiDieuTriDAO.coBuoi(c);
        String sql=cauSelect+NOI_DUNG.formatted(v6?",b.ten AS tenBuoi":"",
                v6?"LEFT JOIN dbo.BuoiDieuTri b ON b.maBuoi=dx.maBuoi":"")+dieuKien
                +" ORDER BY CASE WHEN dx.trangThai='CHO_DAT_LICH' THEN 0 ELSE 1 END,dx.tuNgay,dx.maDX";
        var ds=LenhDAO.doc(c,sql,r->new DeXuatTaiKham(r.getString("maDX"),r.getString("maBN"),
                r.getString("maPhieuKhamNguon"),r.getString("maNhaSi"),r.getString("maDotDieuTri"),
                r.getObject("tuNgay",LocalDate.class),r.getObject("denNgay",LocalDate.class),
                r.getInt("thoiLuongDuKien"),r.getString("lyDo"),r.getString("ghiChu"),r.getString("trangThai"),
                r.getString("hoTen"),r.getString("soDienThoai"),new ArrayList<>(),r.getString("tenPhacDo"),
                r.getString("tenDot"),v6?r.getString("maBuoi"):null,v6?r.getString("tenBuoi"):null,
                r.getString("tenNhaSi"),v6?r.getObject("ngayTaoDeXuat",LocalDateTime.class):null,r.getBoolean("datLai"),
                r.getString("maLichHieuLuc")),args);
        for(var d:ds)d.dichVu().addAll(LenhDAO.doc(c,"SELECT * FROM dbo.DeXuatTaiKhamDichVu WHERE maDX=? ORDER BY thuTu",r->new DichVuLichHen(r.getString("maDV"),r.getString("tenDuKien"),r.getInt("thoiLuongDuKien")),d.maDX()));
        return ds;
    }
    public DeXuatTaiKham tim(Connection c,String ma)throws SQLException {
        var ds=lay(c,"WHERE dx.maDX=?",ma);
        return ds.isEmpty()?null:ds.get(0);
    }
    public boolean coDeXuat(Connection c,String dot)throws SQLException {
        if (GiaoDichDAO.coDotNhieuLuot(c))
            return !LenhDAO.doc(c, """
                SELECT dx.maDX FROM dbo.DeXuatTaiKham dx WHERE dx.maDotDieuTri=? AND
                 (dx.trangThai='CHO_DAT_LICH' OR EXISTS(SELECT 1 FROM dbo.LichHen h
                  WHERE h.maDX=dx.maDX AND h.trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN')))
                """, r -> r.getString(1), dot).isEmpty();
        return !LenhDAO.doc(c,"SELECT maDX FROM dbo.DeXuatTaiKham WHERE maDotDieuTri=? AND trangThai<>'DA_HUY'",r->r.getString(1),dot).isEmpty();
    }

    public boolean coDeXuatDocLap(Connection c,String maPhieu,LocalDate ngay,String lyDo)throws SQLException {
        return lay(c,"""
                WHERE dx.maPhieuKhamNguon=? AND dx.tuNgay=? AND dx.maDotDieuTri IS NULL
                    AND dx.trangThai IN ('CHO_DAT_LICH','DA_DAT_LICH')
                """,maPhieu,ngay).stream().anyMatch(d->d.trungDeXuatDocLap(maPhieu,ngay,lyDo));
    }

    public void them(Connection c,DeXuatTaiKham d)throws SQLException {
        if(BuoiDieuTriDAO.coBuoi(c))
            LenhDAO.ghi(c,"""
                    INSERT dbo.DeXuatTaiKham(maDX,maBN,maPhieuKhamNguon,maNhaSi,maDotDieuTri,tuNgay,denNgay,
                        thoiLuongDuKien,lyDo,ghiChu,trangThai,maBuoi,ngayTaoDeXuat)
                    VALUES(?,?,?,?,?,?,?,?,?,?,'CHO_DAT_LICH',?,?)
                    """,d.maDX(),d.maBN(),d.maPhieuKhamNguon(),d.maNhaSi(),d.maDotDieuTri(),d.tuNgay(),d.denNgay(),
                    d.thoiLuongDuKien(),d.lyDo(),d.ghiChu(),d.maBuoi(),d.ngayTao());
        else LenhDAO.ghi(c,"INSERT dbo.DeXuatTaiKham(maDX,maBN,maPhieuKhamNguon,maNhaSi,maDotDieuTri,tuNgay,denNgay,thoiLuongDuKien,lyDo,ghiChu,trangThai) VALUES(?,?,?,?,?,?,?,?,?,?,'CHO_DAT_LICH')",d.maDX(),d.maBN(),d.maPhieuKhamNguon(),d.maNhaSi(),d.maDotDieuTri(),d.tuNgay(),d.denNgay(),d.thoiLuongDuKien(),d.lyDo(),d.ghiChu());
        int i=0;
        for(var dv:d.dichVu())LenhDAO.ghi(c,"INSERT dbo.DeXuatTaiKhamDichVu(maDX,maDV,tenDuKien,thoiLuongDuKien,thuTu) VALUES(?,?,?,?,?)",d.maDX(),dv.getMaDV(),dv.getTenDV(),dv.getThoiLuong(),++i);
    }
    public boolean coDeXuatBuoi(Connection c,String ma)throws SQLException {
        return !LenhDAO.doc(c,"SELECT maDX FROM dbo.DeXuatTaiKham WHERE maBuoi=? AND trangThai<>'DA_HUY'",
                r->r.getString(1),ma).isEmpty();
    }

    public DeXuatTaiKham theoBuoi(Connection c,String ma)throws SQLException {
        return lay(c,"WHERE dx.maBuoi=? AND dx.trangThai<>'DA_HUY'",ma).stream().findFirst().orElse(null);
    }

    public void capNhatNgayChoDat(Connection c,String ma,LocalDate tu,LocalDate den)throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.DeXuatTaiKham SET tuNgay=?,denNgay=?,trangThai='CHO_DAT_LICH'
                WHERE maDX=? AND trangThai IN ('CHO_DAT_LICH','DA_DAT_LICH')
                """,tu,den,ma)!=1)throw new SQLException("Yêu cầu đặt lịch vừa thay đổi.");
    }

    public void capNhatBuoiChoDat(Connection c,String ma,LocalDate ngay,int phut,String lyDo,String ghiChu,
                                  List<DichVuLichHen> ds)throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.DeXuatTaiKham SET tuNgay=?,denNgay=NULL,thoiLuongDuKien=?,lyDo=?,ghiChu=?
                WHERE maDX=? AND trangThai='CHO_DAT_LICH'
                    AND NOT EXISTS(SELECT 1 FROM dbo.LichHen WHERE maDX=? AND trangThai<>'DA_HUY')
                """,ngay,phut,lyDo,ghiChu,ma,ma)!=1)
            throw new IllegalArgumentException("Yêu cầu đặt lịch đã được sử dụng.");
        thayDichVu(c,ma,ds);
    }

    public void capNhatDichVuBuoi(Connection c,String ma,int phut,boolean canDoiLich,List<DichVuLichHen> ds)throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.DeXuatTaiKham SET thoiLuongDuKien=?,
                    trangThai=CASE WHEN ?=1 THEN 'CHO_DAT_LICH' ELSE trangThai END
                WHERE maDX=? AND trangThai IN ('CHO_DAT_LICH','DA_DAT_LICH')
                """,phut,canDoiLich,ma)!=1)throw new IllegalArgumentException("Yêu cầu đặt lịch vừa thay đổi.");
        thayDichVu(c,ma,ds);
    }

    private void thayDichVu(Connection c,String ma,List<DichVuLichHen> ds)throws SQLException {
        LenhDAO.ghi(c,"DELETE FROM dbo.DeXuatTaiKhamDichVu WHERE maDX=?",ma);
        int i=0;
        for(var dv:ds)LenhDAO.ghi(c,
                "INSERT dbo.DeXuatTaiKhamDichVu(maDX,maDV,tenDuKien,thoiLuongDuKien,thuTu) VALUES(?,?,?,?,?)",
                ma,dv.getMaDV(),dv.getTenDV(),dv.getThoiLuong(),++i);
    }

    public void doiDotTheoDoi(Connection c,String ma,String dot,DichVuLichHen dv,int phut)throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.DeXuatTaiKham SET maDotDieuTri=?,thoiLuongDuKien=?
                WHERE maDX=? AND trangThai='CHO_DAT_LICH' AND NOT EXISTS(SELECT 1 FROM dbo.LichHen WHERE maDX=?)
                """,dot,phut,ma,ma)!=1)throw new IllegalArgumentException("Yêu cầu đã có lịch; không thể tách buổi.");
        LenhDAO.ghi(c,"DELETE dbo.DeXuatTaiKhamDichVu WHERE maDX=?",ma);
        LenhDAO.ghi(c,"INSERT dbo.DeXuatTaiKhamDichVu(maDX,maDV,tenDuKien,thoiLuongDuKien,thuTu) VALUES(?,?,?,?,1)",
                ma,dv.getMaDV(),dv.getTenDV(),dv.getThoiLuong());
    }
    public boolean huyDeXuatChoDat(Connection c,String ma)throws SQLException {
        return LenhDAO.ghi(c,"""
                UPDATE dbo.DeXuatTaiKham SET trangThai='DA_HUY'
                WHERE maDX=? AND trangThai='CHO_DAT_LICH'
                    AND NOT EXISTS(SELECT 1 FROM dbo.LichHen h WHERE h.maDX=? AND h.trangThai<>'DA_HUY')
                """,ma,ma)==1;
    }

    public void trangThai(Connection c,String ma,String tt)throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.DeXuatTaiKham SET trangThai=? WHERE maDX=?",tt,ma)!=1)throw new SQLException("Đề xuất vừa thay đổi.");
    }
}
