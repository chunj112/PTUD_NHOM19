package iuh.se.nhom19.dao;
import java.sql.*;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
public class KeHoachDieuTriDAO {
    public List<KeHoachDieuTri> lay(Connection c,String bn)throws SQLException {
        LenhDAO.canBang(c,"KeHoachDieuTri","maKHDT","09_PHAC_DO_DIEU_TRI.sql");
        var ds=LenhDAO.doc(c,"SELECT * FROM dbo.KeHoachDieuTri WHERE maBN=? ORDER BY ngayLap DESC",r->{
            var k=new KeHoachDieuTri();
            k.setMaKHDT(r.getString("maKHDT"));
            k.setMaBN(r.getString("maBN"));
            k.setMaNhaSiLap(r.getString("maNhaSiLap"));
            k.setMaPhieuKhamKhoiTao(r.getString("maPhieuKhamKhoiTao"));
            k.setTen(r.getString("ten"));
            k.setMucTieu(r.getString("mucTieu"));
            k.setNgayLap(r.getTimestamp("ngayLap").toLocalDateTime());
            k.setBatDau(r.getObject("batDau",LocalDate.class));
            k.setKetThuc(r.getObject("ketThuc",LocalDate.class));
            k.setChiPhiDuKien(r.getBigDecimal("chiPhiDuKien"));
            k.setTrangThai(TrangThaiKeHoach.valueOf(r.getString("trangThai")));
            k.setGhiChu(r.getString("ghiChu"));
            k.setCapNhat(r.getTimestamp("capNhat").toLocalDateTime());
            return k;
        }
        ,bn);
        for(var k:ds)k.setCacDot(layDot(c,k.getMaKHDT()));
        return ds;
    }
    public List<DotDieuTri> layDot(Connection c,String ma)throws SQLException {
        var ds=LenhDAO.doc(c,"SELECT * FROM dbo.DotDieuTri WHERE maKHDT=? ORDER BY thuTu",r->{
            var d=new DotDieuTri();
            d.setMaDot(r.getString("maDot"));
            d.setMaKHDT(ma);
            d.setThuTu(r.getInt("thuTu"));
            d.setTen(r.getString("ten"));
            d.setNoiDung(r.getString("noiDung"));
            d.setMaDV(r.getString("maDV"));
            d.setThoiLuong(r.getInt("thoiLuong"));
            d.setTuNgay(r.getObject("tuNgay",LocalDate.class));
            d.setDenNgay(r.getObject("denNgay",LocalDate.class));
            d.setTrangThai(TrangThaiDot.valueOf(r.getString("trangThai")));
            d.setMaPhieuKhamThucHien(r.getString("maPhieuKhamThucHien"));
            d.setGhiChu(r.getString("ghiChu"));
            d.setChiPhiDuKien(r.getBigDecimal("chiPhiDuKien"));
            return d;
        }
        ,ma);
        if(GiaoDichDAO.coCot(c,"LichHen","maDX"))for(var d:ds){
            var lich=LenhDAO.doc(c,"SELECT h.maLH,h.ngayHen,h.gioBatDau,h.trangThai FROM dbo.LichHen h JOIN dbo.DeXuatTaiKham dx ON dx.maDX=h.maDX WHERE dx.maDotDieuTri=? ORDER BY h.ngayHen DESC",r->r.getString(1)+" · "+r.getDate(2)+" · "+r.getTime(3)+("DA_HUY".equals(r.getString(4))?" · Đã hủy":"DA_DEN".equals(r.getString(4))?" · Đã tiếp nhận":" · Chờ tiếp nhận"),d.getMaDot());
            d.setLichHenHienThi(String.join("; ",lich));
        }
        return ds;
    }
    public void luu(Connection c,KeHoachDieuTri k,boolean them)throws SQLException {
        if(them)LenhDAO.ghi(c,"INSERT dbo.KeHoachDieuTri(maKHDT,maBN,maNhaSiLap,maPhieuKhamKhoiTao,ten,mucTieu,ngayLap,batDau,ketThuc,chiPhiDuKien,trangThai,ghiChu,capNhat) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)",k.getMaKHDT(),k.getMaBN(),k.getMaNhaSiLap(),k.getMaPhieuKhamKhoiTao(),k.getTen(),k.getMucTieu(),k.getNgayLap(),k.getBatDau(),k.getKetThuc(),k.getChiPhiDuKien(),k.getTrangThai(),k.getGhiChu(),k.getCapNhat());
        else if(LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET ten=?,mucTieu=?,batDau=?,ketThuc=?,chiPhiDuKien=?,trangThai=?,ghiChu=?,capNhat=? WHERE maKHDT=?",k.getTen(),k.getMucTieu(),k.getBatDau(),k.getKetThuc(),k.getChiPhiDuKien(),k.getTrangThai(),k.getGhiChu(),k.getCapNhat(),k.getMaKHDT())!=1)throw new SQLException("Kế hoạch vừa thay đổi.");
        for(var d:k.getCacDot()) {
            if(d.getMaDot()==null){
                d.setMaDot("DT"+UUID.randomUUID().toString().replace("-",""));
                LenhDAO.ghi(c,"INSERT dbo.DotDieuTri(maDot,maKHDT,thuTu,ten,noiDung,maDV,thoiLuong,tuNgay,denNgay,trangThai,maPhieuKhamThucHien,ghiChu,chiPhiDuKien) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)",d.getMaDot(),k.getMaKHDT(),d.getThuTu(),d.getTen(),d.getNoiDung(),d.getMaDV(),d.getThoiLuong(),d.getTuNgay(),d.getDenNgay(),d.getTrangThai(),d.getMaPhieuKhamThucHien(),d.getGhiChu(),d.getChiPhiDuKien());
            }
            else LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET ten=?,noiDung=?,maDV=?,thoiLuong=?,tuNgay=?,denNgay=?,trangThai=?,maPhieuKhamThucHien=?,ghiChu=?,chiPhiDuKien=? WHERE maDot=? AND maKHDT=?",d.getTen(),d.getNoiDung(),d.getMaDV(),d.getThoiLuong(),d.getTuNgay(),d.getDenNgay(),d.getTrangThai(),d.getMaPhieuKhamThucHien(),d.getGhiChu(),d.getChiPhiDuKien(),d.getMaDot(),k.getMaKHDT());
        }
    }
}
