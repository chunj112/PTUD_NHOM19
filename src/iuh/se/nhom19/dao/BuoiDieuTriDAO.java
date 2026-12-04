package iuh.se.nhom19.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import iuh.se.nhom19.entity.record.BuoiDieuTri;

public class BuoiDieuTriDAO {
    public void ganLichHen(Connection c,String maBuoi,String maLich) throws SQLException {
        if(LenhDAO.ghi(c,"UPDATE dbo.LichHen SET maBuoiDieuTri=? WHERE maLH=?",maBuoi,maLich)!=1)
            throw new SQLException("Lịch hẹn không còn tồn tại để liên kết buổi.");
    }
    public static boolean coBuoi(Connection c)throws SQLException {
        return GiaoDichDAO.coCot(c,"BuoiDieuTri","maBuoi");
    }

    private List<BuoiDieuTri> doc(Connection c,String dieuKien,String ma)throws SQLException {
        var ds=LenhDAO.doc(c,"""
                SELECT b.*,p.trangThaiKham,h.maLH,h.ngayHen,h.gioBatDau,h.trangThai
                FROM dbo.BuoiDieuTri b LEFT JOIN dbo.PhieuKham p ON p.maPhieuKham=b.maPhieuKham
                OUTER APPLY (SELECT TOP 1 l.maLH,l.ngayHen,l.gioBatDau,l.trangThai FROM dbo.LichHen l
                    WHERE l.maBuoiDieuTri=b.maBuoi
                    ORDER BY CASE WHEN l.trangThai='DA_HUY' THEN 1 ELSE 0 END,l.ngayHen DESC,l.gioBatDau DESC,l.maLH DESC) h
                """+dieuKien+" ORDER BY b.thuTu",r->new BuoiDieuTri(r.getString("maBuoi"),r.getString("maDot"),
                r.getInt("thuTu"), r.getString("ten"),r.getString("noiDung"),List.of(),r.getInt("thoiLuong"),
                r.getObject("tuNgay",LocalDate.class),r.getObject("denNgay",LocalDate.class),r.getString("ghiChu"),
                r.getBoolean("ganPhieuKhoiTao"),r.getString("maPhieuKham"),r.getString("trangThaiKham"),
                r.getString("maLH"),r.getObject("ngayHen",LocalDate.class),r.getObject("gioBatDau",LocalTime.class),
                r.getString("trangThai")),ma);
        var ketQua=new ArrayList<BuoiDieuTri>();
        for(var b:ds){
            var dv=LenhDAO.doc(c,"SELECT maDV FROM dbo.BuoiDieuTriDichVu WHERE maBuoi=? ORDER BY maDV",
                    r->r.getString(1),b.maBuoi());
            ketQua.add(new BuoiDieuTri(b.maBuoi(),b.maDot(),b.thuTu(),b.ten(),b.noiDung(),dv,b.thoiLuong(),b.tuNgay(),
                    b.denNgay(),b.ghiChu(),b.ganPhieuKhoiTao(),b.maPhieuKham(),b.trangThaiKham(),b.maLH(),b.ngayHen(),
                    b.gioHen(),b.trangThaiLich()));
        }
        return ketQua;
    }

    public List<BuoiDieuTri> theoDot(Connection c,String maDot)throws SQLException {
        return coBuoi(c)?doc(c,"WHERE b.maDot=?",maDot):List.of();
    }

    public BuoiDieuTri tim(Connection c,String ma)throws SQLException {
        return ma==null||!coBuoi(c)?null:doc(c,"WHERE b.maBuoi=?",ma).stream().findFirst().orElse(null);
    }

    public BuoiDieuTri theoPhieu(Connection c,String ma)throws SQLException {
        return !coBuoi(c)?null:doc(c,"WHERE b.maPhieuKham=?",ma).stream().findFirst().orElse(null);
    }

    public void them(Connection c,String maDot,List<BuoiDieuTri> ds)throws SQLException {
        int i=0;
        for(var b:ds){
            String id="BU"+UUID.randomUUID().toString().replace("-","");
            LenhDAO.ghi(c,"""
                    INSERT dbo.BuoiDieuTri(maBuoi,maDot,thuTu,ten,noiDung,thoiLuong,tuNgay,denNgay,ghiChu,ganPhieuKhoiTao)
                    VALUES(?,?,?,?,?,?,?,?,?,?)
                    """,id,maDot,++i,b.ten().trim(),b.noiDung(),b.thoiLuong(),b.tuNgay(),b.denNgay(),b.ghiChu(),b.ganPhieuKhoiTao());
            for(String dv:b.dichVu())LenhDAO.ghi(c,"INSERT dbo.BuoiDieuTriDichVu(maBuoi,maDV) VALUES(?,?)",id,dv);
        }
    }

    public void ganPhieu(Connection c,String maBuoi,String maPhieu)throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.BuoiDieuTri SET maPhieuKham=? WHERE maBuoi=? AND (maPhieuKham IS NULL OR maPhieuKham=?)
                """,maPhieu,maBuoi,maPhieu)!=1)
            throw new IllegalArgumentException("Buổi điều trị đã liên kết phiếu khác.");
    }
}
