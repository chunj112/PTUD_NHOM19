package iuh.se.nhom19.dao.hosobenhan;

import java.sql.*;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.hosobenhan.AnhXQuang;
import iuh.se.nhom19.utils.image.DocAnhXQuang;
import static iuh.se.nhom19.dao.common.LenhDAO.*;
import iuh.se.nhom19.dao.danhmuc.ThuocDAO;

public final class AnhXQuangDAO {
    private static final String TIM = """
            SELECT a.maAnh,a.maPhieuKham,p.ngayKham,a.maNguoiTai,a.tenAnh,a.loai,a.phamVi,a.ngayChup,
                   a.lucTai,a.tenTep,a.mime,DATALENGTH(a.duLieu) AS dungLuong,a.ghiChu,r.soRang
            FROM dbo.AnhXQuang a JOIN dbo.PhieuKham p ON p.maPhieuKham=a.maPhieuKham
            LEFT JOIN dbo.AnhXQuang_Rang r ON r.maAnh=a.maAnh
            WHERE a.daBo=0 AND
            """;

    public List<AnhXQuang> theoBenhNhan(Connection c,String bn,String hienTai) throws SQLException {
        return tim(c,"p.maBN=? AND (p.maPhieuKham=? OR p.trangThaiKham='DA_KHAM')",bn,hienTai);
    }
    public List<AnhXQuang> theoPhieu(Connection c,String phieu) throws SQLException {
        return tim(c,"a.maPhieuKham=?",phieu);
    }
    private List<AnhXQuang> tim(Connection c,String loc,Object... thamSo) throws SQLException {
        canBang(c,"AnhXQuang","maAnh",ThuocDAO.SCRIPT);
        var map=new LinkedHashMap<Integer,AnhXQuang>();
        var rang=new HashMap<Integer,Set<Integer>>();
        try(var lenh=lenh(c,TIM+loc+" ORDER BY p.ngayKham DESC,a.lucTai DESC,a.maAnh DESC,r.soRang",thamSo);
            var r=lenh.executeQuery()) {
            while(r.next()) {
                int id=r.getInt(1);
                if(!map.containsKey(id)) {
                    var chup=r.getDate(8);
                    map.put(id,new AnhXQuang(id,r.getString(2),r.getDate(3).toLocalDate(),r.getString(4),
                            r.getNString(5),AnhXQuang.Loai.valueOf(r.getString(6)),AnhXQuang.PhamVi.valueOf(r.getString(7)),
                            chup==null?null:chup.toLocalDate(),r.getTimestamp(9).toLocalDateTime(),r.getNString(10),
                            r.getString(11),r.getLong(12),r.getNString(13),Set.of()));
                    rang.put(id,new TreeSet<>());
                }
                int so=r.getInt(14);
                if(!r.wasNull()) rang.get(id).add(so);
            }
        }
        return map.values().stream().map(a->new AnhXQuang(a.maAnh(),a.maPhieu(),a.ngayKham(),a.nguoiTai(),a.ten(),
                a.loai(),a.phamVi(),a.ngayChup(),a.lucTai(),a.tenTep(),a.mime(),a.dungLuong(),a.ghiChu(),
                rang.get(a.maAnh()))).toList();
    }

    public byte[] docAnh(Connection c,String bn,String phieuGoc,int id,boolean nho) throws SQLException {
        canBang(c,"AnhXQuang","maAnh",ThuocDAO.SCRIPT);
        String cot=nho?"a.anhNho":"a.duLieu";
        return doc(c,"SELECT "+cot+"""
                 FROM dbo.AnhXQuang a JOIN dbo.PhieuKham p ON p.maPhieuKham=a.maPhieuKham
                 WHERE a.daBo=0 AND a.maAnh=? AND p.maBN=? AND (p.maPhieuKham=? OR p.trangThaiKham='DA_KHAM')
                 """,r->r.getBytes(1),id,bn,phieuGoc).stream().findFirst().orElse(null);
    }

    public int them(Connection c,String phieu,String nhanVien,AnhXQuang.MoTa m,DocAnhXQuang.Tep tep,LocalDateTime luc)
            throws SQLException {
        canBang(c,"AnhXQuang","maAnh",ThuocDAO.SCRIPT);
        int id=doc(c,"""
                INSERT dbo.AnhXQuang(maPhieuKham,maNguoiTai,tenAnh,loai,phamVi,ngayChup,lucTai,tenTep,mime,duLieu,anhNho,ghiChu)
                OUTPUT inserted.maAnh VALUES(?,?,?,?,?,?,?,?,?,?,?,?)
                """,r->r.getInt(1),phieu,nhanVien,m.ten(),m.loai(),m.phamVi(),m.ngayChup(),luc,tep.ten(),
                tep.mime(),tep.goc(),tep.anhNho(),m.ghiChu()).getFirst();
        ganRang(c,id,m.rang());
        return id;
    }

    public boolean sua(Connection c,String phieu,int id,AnhXQuang.MoTa m) throws SQLException {
        canBang(c,"AnhXQuang","maAnh",ThuocDAO.SCRIPT);
        if(ghi(c,"UPDATE dbo.AnhXQuang SET tenAnh=?,loai=?,phamVi=?,ngayChup=?,ghiChu=? WHERE maAnh=? AND maPhieuKham=? AND daBo=0",
                m.ten(),m.loai(),m.phamVi(),m.ngayChup(),m.ghiChu(),id,phieu)!=1) return false;
        ghi(c,"DELETE dbo.AnhXQuang_Rang WHERE maAnh=?",id);
        ganRang(c,id,m.rang());
        return true;
    }

    public boolean bo(Connection c,String phieu,int id) throws SQLException {
        canBang(c,"AnhXQuang","maAnh",ThuocDAO.SCRIPT);
        return ghi(c,"UPDATE dbo.AnhXQuang SET daBo=1 WHERE maAnh=? AND maPhieuKham=? AND daBo=0",id,phieu)==1;
    }

    private static void ganRang(Connection c,int id,Set<Integer> rang) throws SQLException {
        try(var s=c.prepareStatement("INSERT dbo.AnhXQuang_Rang(maAnh,soRang) VALUES(?,?)")) {
            for(int so:rang) { s.setInt(1,id);s.setInt(2,so);s.addBatch(); }
            if(!rang.isEmpty()) s.executeBatch();
        }
    }
}
