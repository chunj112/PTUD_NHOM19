package iuh.se.nhom19.dao.danhmuc;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.enums.NhomRang;
import java.math.BigDecimal;
import java.util.EnumMap;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;

public class DichVuDAO {
    public static final String SQL_GIA_NHOM="15_GIA_NHOM_RANG_VA_BUOI_DIEU_TRI.sql";
    public static final String SQL_THEO_DOI="17_DICH_VU_THEO_DOI_TRONG_PHAC_DO.sql";
    public static boolean coGiaNhom(Connection c)throws SQLException {
        return GiaoDichDAO.coCot(c,"DichVu","giaTheoNhomRang");
    }
    public List<DichVu> layDangApDung(Connection ketNoi) throws SQLException {
        List<DichVu> danhSach = new ArrayList<>();
        try (PreparedStatement lenh = ketNoi
                .prepareStatement("SELECT * FROM dbo.DichVu WHERE dangApDung=1 ORDER BY maDV");
                ResultSet ketQua = lenh.executeQuery()) {
            while (ketQua.next())
                danhSach.add(docDichVu(ketQua));
        }
        for(var dv:danhSach)napGiaNhom(ketNoi,dv);
        return danhSach;
    }

    public DichVu timTheoMa(Connection ketNoi, String maDV) throws SQLException {
        DichVu dv;
        try (PreparedStatement lenh = ketNoi.prepareStatement("SELECT * FROM dbo.DichVu WHERE maDV=?")) {
            lenh.setString(1, maDV);
            try (ResultSet ketQua = lenh.executeQuery()) {
                dv=ketQua.next()?docDichVu(ketQua):null;
            }
        }
        if(dv!=null)napGiaNhom(ketNoi,dv);
        return dv;
    }

    private DichVu docDichVu(ResultSet ketQua) throws SQLException {
        DichVu dichVu = new DichVu();
        dichVu.setMaDV(ketQua.getString("maDV"));
        dichVu.setTenDV(ketQua.getString("tenDV"));
        dichVu.setDonViTinh(ketQua.getString("donViTinh"));
        dichVu.setDonGia(ketQua.getBigDecimal("donGia"));
        dichVu.setThoiGianThucHien(ketQua.getInt("thoiGianThucHien"));
        dichVu.setMoTa(ketQua.getString("moTa"));
        dichVu.setDangApDung(ketQua.getBoolean("dangApDung"));
        for (int i = 1; i <= ketQua.getMetaData().getColumnCount(); i++) {
            String cot=ketQua.getMetaData().getColumnLabel(i);
            if ("nhomDichVu".equalsIgnoreCase(cot))
                dichVu.setNhom(DichVu.Nhom.valueOf(ketQua.getString(i)));
            if ("phamViRang".equalsIgnoreCase(cot))
                dichVu.setPhamVi(DichVu.PhamVi.valueOf(ketQua.getString(i)));
            if("giaTheoNhomRang".equalsIgnoreCase(cot))dichVu.setGiaTheoNhomRang(ketQua.getBoolean(i));
            if("theoDoiTrongPhacDo".equalsIgnoreCase(cot))dichVu.setTheoDoiTrongPhacDo(ketQua.getBoolean(i));
            if("motLanCoDinh".equalsIgnoreCase(cot))dichVu.setMotLanCoDinh(ketQua.getBoolean(i));
        }
        return dichVu;
    }

    public java.util.List<DichVu> layTatCa(Connection c) throws SQLException {
        java.util.List<DichVu> ds = new java.util.ArrayList<>();
        try (PreparedStatement s = c.prepareStatement("SELECT * FROM dbo.DichVu ORDER BY maDV");
                ResultSet r = s.executeQuery()) {
            while (r.next())
                ds.add(docDichVu(r));
        }
        for(var dv:ds)napGiaNhom(c,dv);
        return ds;
    }

    public void luu(Connection c, DichVu d, boolean them) throws SQLException {
        boolean coPhamVi = GiaoDichDAO.coCot(c, "DichVu", "phamViRang");
        boolean coNhom = GiaoDichDAO.coCot(c, "DichVu", "nhomDichVu");
        if (d.laChinhNha() && !coNhom)
            throw new IllegalArgumentException("Cần chạy 21_CHINH_NHA_HOA_DON_PHAC_DO.sql.");
        if (coNhom) {
            if (d.laChinhNha() && !them) LenhDAO.ghi(c,
                    "UPDATE dbo.DichVu SET giaTheoNhomRang=0, theoDoiTrongPhacDo=0 WHERE maDV=?", d.getMaDV());
            int soDong = LenhDAO.ghi(c, them
                    ? "INSERT dbo.DichVu(tenDV,donViTinh,donGia,thoiGianThucHien,moTa,dangApDung,phamViRang,nhomDichVu,maDV) VALUES(?,?,?,?,?,?,?,?,?)"
                    : "UPDATE dbo.DichVu SET tenDV=?,donViTinh=?,donGia=?,thoiGianThucHien=?,moTa=?,dangApDung=?,phamViRang=?,nhomDichVu=? WHERE maDV=?",
                    d.getTenDV(), d.getDonViTinh(), d.getDonGia(), d.getThoiGianThucHien(), d.getMoTa(),
                    d.isDangApDung(), d.getPhamVi(), d.getNhom(), d.getMaDV());
            if (soDong != 1) throw new SQLException("Dịch vụ không còn tồn tại.");
        } else try (PreparedStatement s = c.prepareStatement(them
                ? "INSERT dbo.DichVu(tenDV,donViTinh,donGia,thoiGianThucHien,moTa,dangApDung,maDV"
                        + (coPhamVi ? ",phamViRang) VALUES(?,?,?,?,?,?,?,?)" : ") VALUES(?,?,?,?,?,?,?)")
                : "UPDATE dbo.DichVu SET tenDV=?,donViTinh=?,donGia=?,thoiGianThucHien=?,moTa=?,dangApDung=?"
                        + (coPhamVi ? ",phamViRang=? WHERE maDV=?" : " WHERE maDV=?"))) {
            s.setString(1, d.getTenDV());
            s.setString(2, d.getDonViTinh());
            s.setBigDecimal(3, d.getDonGia());
            s.setInt(4, d.getThoiGianThucHien());
            s.setString(5, d.getMoTa());
            s.setBoolean(6, d.isDangApDung());
            if (coPhamVi) s.setString(them ? 8 : 7, d.getPhamVi().name());
            s.setString(coPhamVi && !them ? 8 : 7, d.getMaDV());
            if (s.executeUpdate() != 1)
                throw new SQLException("Dịch vụ không còn tồn tại.");
        }
        if(coGiaNhom(c)){
            LenhDAO.ghi(c,"UPDATE dbo.DichVu SET giaTheoNhomRang=? WHERE maDV=?",d.isGiaTheoNhomRang(),d.getMaDV());
            var luc=iuh.se.nhom19.utils.time.ThoiGian.bayGio();
            for(var nhom:NhomRang.values()){
                var gia=d.getGiaNhom().get(nhom);
                if(gia==null)LenhDAO.ghi(c,"UPDATE dbo.GiaDichVuNhomRang SET dangApDung=0,capNhatLuc=? WHERE maDV=? AND nhom=? AND dangApDung=1",
                        luc,d.getMaDV(),nhom);
                else if(LenhDAO.ghi(c,"UPDATE dbo.GiaDichVuNhomRang SET donGia=?,dangApDung=1,capNhatLuc=? WHERE maDV=? AND nhom=?",
                        gia,luc,d.getMaDV(),nhom)==0)
                    LenhDAO.ghi(c,"INSERT dbo.GiaDichVuNhomRang(maDV,nhom,donGia,dangApDung,capNhatLuc) VALUES(?,?,?,1,?)",
                            d.getMaDV(),nhom,gia,luc);
            }
        } else if(d.isGiaTheoNhomRang()||!d.getGiaNhom().isEmpty())
            throw new IllegalArgumentException("Cần chạy "+SQL_GIA_NHOM+" để cấu hình giá nhóm răng.");
        if(GiaoDichDAO.coCot(c,"DichVu","theoDoiTrongPhacDo"))
            LenhDAO.ghi(c,"UPDATE dbo.DichVu SET theoDoiTrongPhacDo=? WHERE maDV=?",d.isTheoDoiTrongPhacDo(),d.getMaDV());
        else if(d.isTheoDoiTrongPhacDo())throw new IllegalArgumentException("Cần chạy "+SQL_THEO_DOI+" để cấu hình dịch vụ theo dõi.");
    }

    private void napGiaNhom(Connection c,DichVu dv)throws SQLException {
        if(!dv.isGiaTheoNhomRang())return;
        var gia=new EnumMap<NhomRang,BigDecimal>(NhomRang.class);
        LenhDAO.doc(c,"SELECT nhom,donGia FROM dbo.GiaDichVuNhomRang WHERE maDV=? AND dangApDung=1",
                r->{gia.put(NhomRang.valueOf(r.getString(1)),r.getBigDecimal(2));return r.getString(1);},dv.getMaDV());
        dv.setGiaNhom(gia);
    }
}
