package iuh.se.nhom19.dao.thanhtoan;

import java.sql.*;
import java.math.BigDecimal;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.thanhtoan.ChiTietHoaDon;
import iuh.se.nhom19.entity.thanhtoan.HoaDon;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.entity.enums.LoaiHoaDon;
import iuh.se.nhom19.entity.enums.TrangThaiHoaDon;

public class HoaDonDAO {
    public static final String SQL = "21_CHINH_NHA_HOA_DON_PHAC_DO.sql";

    public static boolean coHoaDonTong(Connection c) throws SQLException {
        return GiaoDichDAO.coCot(c,"HoaDon","loaiHoaDon");
    }

    public static boolean thuTheoHoaDonTong(Connection c, String maKHDT) throws SQLException {
        return maKHDT != null && coHoaDonTong(c) && !LenhDAO.doc(c,
                "SELECT maKHDT FROM dbo.KeHoachDieuTri WHERE maKHDT=? AND thuTheoHoaDonTong=1", r->r.getString(1),maKHDT).isEmpty();
    }

    public String maHoaDonPhacDo(Connection c, String maKHDT) throws SQLException {
        if (!coHoaDonTong(c)) return null;
        return LenhDAO.doc(c,"SELECT maHD FROM dbo.HoaDon WHERE maKHDT=?",
                r->r.getString(1),maKHDT).stream().findFirst().orElse(null);
    }

    public TrangThaiHoaDon trangThaiTheoPhieu(Connection c,String maPhieu)throws SQLException {
        return LenhDAO.doc(c,"SELECT trangThai FROM dbo.HoaDon WHERE maPhieuKham=?",
                r->TrangThaiHoaDon.valueOf(r.getString(1)),maPhieu).stream().findFirst().orElse(null);
    }
    public List<HoaDon> layDanhSach(Connection c) throws SQLException {
        return docHoaDon(c,null,null,false);
    }

    public List<HoaDon> layDanhSach(Connection c, LoaiHoaDon loai) throws SQLException {
        return docHoaDon(c,null,loai,false);
    }

    public List<HoaDon> layChuaThuDu(Connection c, LoaiHoaDon loai) throws SQLException {
        return docHoaDon(c,null,loai,true);
    }

    public long demConDuNo(Connection c)throws SQLException {
        return LenhDAO.doc(c,"""
                SELECT COUNT_BIG(*)
                FROM dbo.HoaDon h
                OUTER APPLY (SELECT SUM(d.thanhTien) AS tien FROM dbo.ChiTietHoaDon d
                    WHERE d.maHD=h.maHD AND d.maDieuChinhBo IS NULL) dichVu
                OUTER APPLY (SELECT SUM(k.thanhTien) AS tien FROM dbo.ChiTietHoaDonKeHoach k
                    WHERE k.maHD=h.maHD) theoDot
                OUTER APPLY (SELECT SUM(t.soTien) AS tien FROM dbo.ThanhToan t
                    WHERE t.maHD=h.maHD AND t.trangThaiThanhToan='DA_THANH_TOAN') daThu
                WHERE h.trangThai IN ('CHUA_THANH_TOAN','THANH_TOAN_MOT_PHAN')
                    AND COALESCE(dichVu.tien,0)+COALESCE(theoDot.tien,0)>
                        CASE WHEN h.loaiHoaDon='PHAC_DO' THEN COALESCE(daThu.tien,0) ELSE 0 END
                """,r->r.getLong(1)).getFirst();
    }

    private List<HoaDon> docHoaDon(Connection c, String ma, LoaiHoaDon loai, boolean chuaThuDu) throws SQLException {
        boolean moi = coHoaDonTong(c);
        String sql = """
                SELECT h.*,bn.hoTen,bn.soDienThoai,nv.hoTen AS tenLeTan,
                    pk.maNhaSi,pk.chanDoan,pk.ngayKham,ns.hoTen AS tenNhaSi,
                    COALESCE((SELECT SUM(t.soTien) FROM dbo.ThanhToan t
                      WHERE t.maHD=h.maHD AND t.trangThaiThanhToan='DA_THANH_TOAN'),0) AS daThu
                """;
        if (moi) sql += ",k.ten AS tenPhacDo ";
        sql += """
                FROM dbo.HoaDon h
                JOIN dbo.BenhNhan bn ON bn.maBN=h.maBN
                JOIN dbo.NhanVien nv ON nv.maNV=h.maNVLap
                LEFT JOIN dbo.PhieuKham pk ON pk.maPhieuKham=h.maPhieuKham
                LEFT JOIN dbo.NhanVien ns ON ns.maNV=pk.maNhaSi
                """;
        if (moi) sql += " LEFT JOIN dbo.KeHoachDieuTri k ON k.maKHDT=h.maKHDT ";
        if (!moi && loai==LoaiHoaDon.PHAC_DO) return List.of();
        var thamSo=new ArrayList<Object>(1);
        if (ma != null) {
            sql += " WHERE h.maHD=? ";
            thamSo.add(ma);
        } else if (moi && loai!=null) {
            sql += " WHERE h.loaiHoaDon=? ";
            thamSo.add(loai);
        }
        if (chuaThuDu) sql += (thamSo.isEmpty()?" WHERE ":" AND ")+"h.trangThai<>'DA_THANH_TOAN' ";
        var ds = LenhDAO.doc(c,sql+" ORDER BY h.ngayLap DESC,h.maHD DESC", r -> {
                HoaDon h = new HoaDon();
                h.setMaHD(r.getString("maHD"));
                h.setMaPhieuKham(r.getString("maPhieuKham"));
                h.setDaThu(r.getBigDecimal("daThu"));
                if (moi) {
                    h.setLoaiHoaDon(LoaiHoaDon.valueOf(r.getString("loaiHoaDon")));
                    h.setMaKHDT(r.getString("maKHDT"));
                    h.setTenPhacDo(r.getString("tenPhacDo"));
                }
                BenhNhan b = new BenhNhan();
                b.setMaBN(r.getString("maBN"));
                b.setHoTen(r.getString("hoTen"));
                b.setSoDienThoai(r.getString("soDienThoai"));
                h.setBenhNhan(b);
                NhanVien n = new NhanVien();
                n.setMaNV(r.getString("maNVLap"));
                n.setHoTen(r.getString("tenLeTan"));
                h.setNhanVienLap(n);
                // Lấy thông tin để đối chiếu ngay trên form, không truy vấn lại khi chọn từng hàng.
                if (!h.laHoaDonPhacDo()) {
                PhieuKham phieu = new PhieuKham();
                phieu.setMaPhieuKham(h.getMaPhieuKham());
                phieu.setChanDoan(r.getString("chanDoan"));
                phieu.setNgayKham(r.getDate("ngayKham").toLocalDate());
                phieu.setBenhNhan(b);
                NhanVien nhaSi = new NhanVien();
                nhaSi.setMaNV(r.getString("maNhaSi"));
                nhaSi.setHoTen(r.getString("tenNhaSi"));
                phieu.setNhaSi(nhaSi);
                h.setPhieuKham(phieu);
                }
                h.setNgayLap(r.getTimestamp("ngayLap").toLocalDateTime());
                h.setTrangThai(TrangThaiHoaDon.valueOf(r.getString("trangThai")));
                h.setGhiChu(r.getString("ghiChu"));
                return h;
        }, thamSo.toArray());
        for (HoaDon h : ds) h.setChiTiet(layChiTiet(c,h.getMaHD()));
        return ds;
    }

    public HoaDon tim(Connection c, String ma, boolean khoa) throws SQLException {
        if (khoa)
            try (PreparedStatement s = c
                    .prepareStatement("SELECT maHD FROM dbo.HoaDon WITH(UPDLOCK,HOLDLOCK) WHERE maHD=?")) {
                s.setString(1, ma);
                try (ResultSet r = s.executeQuery()) {
                    if (!r.next())
                        return null;
                }
            }
        return ma==null ? null : docHoaDon(c,ma,null,false).stream().findFirst().orElse(null);
    }

    public List<ChiTietHoaDon> layChiTiet(Connection c, String ma) throws SQLException {
        List<ChiTietHoaDon> ds = new ArrayList<>();
        boolean moi = coHoaDonTong(c);
        String conHieuLuc = moi ? " AND maDieuChinhBo IS NULL" : "";
        try (PreparedStatement s = c.prepareStatement("SELECT * FROM dbo.ChiTietHoaDon WHERE maHD=?"+conHieuLuc+" ORDER BY maCTHD")) {
            s.setString(1, ma);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    ChiTietHoaDon d = new ChiTietHoaDon();
                    d.setMaCTHD(r.getString("maCTHD"));
                    d.setMaHD(ma);
                    d.setMaCTPK(r.getString("maCTPK"));
                    if (moi) {
                        d.setMaDonViNguon(r.getString("maDonViNguon"));
                        d.setPhamVi(r.getString("phamVi"));
                    }
                    d.setTenDichVu(r.getString("tenDichVu"));
                    d.setSoLuong(r.getInt("soLuong"));
                    d.setDonGiaApDung(r.getBigDecimal("donGiaApDung"));
                    ds.add(d);
                }
            }
        }
        if(GiaoDichDAO.coCot(c,"ChiTietHoaDonKeHoach","maKhoanThu"))
            ds.addAll(LenhDAO.doc(c,"SELECT * FROM dbo.ChiTietHoaDonKeHoach WHERE maHD=? ORDER BY maCTHD",r->{var d=new ChiTietHoaDon();d.setMaCTHD(r.getString("maCTHD"));d.setMaHD(ma);d.setMaKhoanThu(r.getString("maKhoanThu"));d.setTenDichVu(r.getString("tenDichVu"));d.setSoLuong(1);d.setDonGiaApDung(r.getBigDecimal("donGiaApDung"));return d;},ma));
        return ds;
    }

    public void them(Connection c, HoaDon h) throws SQLException {
        if (h.laHoaDonPhacDo()) {
            LenhDAO.ghi(c,"""
                    INSERT dbo.HoaDon(maHD,maKHDT,maBN,maNVLap,ngayLap,trangThai,loaiHoaDon)
                    VALUES(?,?,?,?,?,'CHUA_THANH_TOAN','PHAC_DO')
                    """,h.getMaHD(),h.getMaKHDT(),h.getBenhNhan().getMaBN(),h.getNhanVienLap().getMaNV(),h.getNgayLap());
            for (var d : h.getChiTiet()) themDongPhacDo(c,d,null);
            return;
        }
        try (PreparedStatement s = c.prepareStatement(
                "INSERT dbo.HoaDon(maHD,maPhieuKham,maBN,maNVLap,ngayLap,trangThai) VALUES(?,?,?,?,?,'CHUA_THANH_TOAN')")) {
            s.setString(1, h.getMaHD());
            s.setString(2, h.getMaPhieuKham());
            s.setString(3, h.getBenhNhan().getMaBN());
            s.setString(4, h.getNhanVienLap().getMaNV());
            s.setTimestamp(5, Timestamp.valueOf(h.getNgayLap()));
            s.executeUpdate();
        }
        for (ChiTietHoaDon d : h.getChiTiet()) {
            if(d.getMaKhoanThu()!=null){
                if(d.getMaCTPK()!=null || d.getSoLuong()!=1)throw new IllegalArgumentException("Dòng khoản thu chỉ có một nguồn.");
                LenhDAO.ghi(c,"INSERT dbo.ChiTietHoaDonKeHoach(maCTHD,maHD,maKhoanThu,tenDichVu,soLuong,donGiaApDung) VALUES(?,?,?,?,1,?)",d.getMaCTHD(),h.getMaHD(),d.getMaKhoanThu(),d.getTenDichVu(),d.getDonGiaApDung());continue;
            }
            try (PreparedStatement s = c.prepareStatement(
                    "INSERT dbo.ChiTietHoaDon(maCTHD,maHD,maCTPK,tenDichVu,soLuong,donGiaApDung) VALUES(?,?,?,?,?,?)")) {
                s.setString(1, d.getMaCTHD());
                s.setString(2, h.getMaHD());
                s.setString(3, d.getMaCTPK());
                s.setString(4, d.getTenDichVu());
                s.setInt(5, d.getSoLuong());
                s.setBigDecimal(6, d.getDonGiaApDung());
                s.executeUpdate();
            }
    }

    }

    public void themDongPhacDo(Connection c, ChiTietHoaDon d, String dieuChinh) throws SQLException {
        LenhDAO.ghi(c,"""
                INSERT dbo.ChiTietHoaDon(maCTHD,maHD,maDonViNguon,phamVi,tenDichVu,soLuong,donGiaApDung,maDieuChinhThem,loaiHoaDon)
                VALUES(?,?,?,?,?,?,?,?,'PHAC_DO')
                """,d.getMaCTHD(),d.getMaHD(),d.getMaDonViNguon(),d.getPhamVi(),d.getTenDichVu(),
                d.getSoLuong(),d.getDonGiaApDung(),dieuChinh);
    }

    public void themDieuChinh(Connection c,String ma,HoaDon h,BigDecimal giaSau,String lyDo,String nv,
                             java.time.LocalDateTime luc,List<ChiTietHoaDon> bo,List<ChiTietHoaDon> them) throws SQLException {
        LenhDAO.ghi(c,"""
                INSERT dbo.DieuChinhHoaDon(maDieuChinh,maHD,giaTruoc,giaSau,lyDo,maNV,luc)
                VALUES(?,?,?,?,?,?,?)
                """,ma,h.getMaHD(),h.tinhTongTien(),giaSau,lyDo,nv,luc);
        for(var d:bo) LenhDAO.ghi(c,"""
                UPDATE dbo.ChiTietHoaDon SET maDieuChinhBo=? WHERE maCTHD=? AND maHD=? AND maDieuChinhBo IS NULL
                """,ma,d.getMaCTHD(),h.getMaHD());
        for(var d:them) themDongPhacDo(c,d,ma);
    }

    public record DieuChinh(String ma, BigDecimal truoc, BigDecimal sau, String lyDo, String nguoi,
                           java.time.LocalDateTime luc, List<String> thayDoi) {}

    public List<DieuChinh> lichSuDieuChinh(Connection c,String maHD) throws SQLException {
        var ds = LenhDAO.doc(c,"""
                SELECT dc.*,n.hoTen FROM dbo.DieuChinhHoaDon dc JOIN dbo.NhanVien n ON n.maNV=dc.maNV
                WHERE maHD=? ORDER BY luc DESC,maDieuChinh DESC
                """,r->new DieuChinh(r.getString("maDieuChinh"),r.getBigDecimal("giaTruoc"),
                r.getBigDecimal("giaSau"),r.getString("lyDo"),r.getString("hoTen"),
                r.getTimestamp("luc").toLocalDateTime(),List.of()),maHD);
        var out=new ArrayList<DieuChinh>();
        for(var dc:ds) {
            var thayDoi=LenhDAO.doc(c,"""
                    SELECT tenDichVu,phamVi,soLuong*donGiaApDung AS gia,
                      CASE WHEN maDieuChinhThem=? THEN N'Thêm' ELSE N'Bỏ' END AS thaoTac
                    FROM dbo.ChiTietHoaDon WHERE maHD=? AND (maDieuChinhThem=? OR maDieuChinhBo=?)
                    ORDER BY thaoTac,tenDichVu,phamVi
                    """,r->r.getString("thaoTac")+" "+r.getString("tenDichVu")
                    + (r.getString("phamVi")==null?"":" · "+r.getString("phamVi"))
                    + " · "+iuh.se.nhom19.utils.time.ThoiGian.tien(r.getBigDecimal("gia")),dc.ma(),maHD,dc.ma(),dc.ma());
            out.add(new DieuChinh(dc.ma(),dc.truoc(),dc.sau(),dc.lyDo(),dc.nguoi(),dc.luc(),thayDoi));
        }
        return out;
    }

    public void capNhatTrangThai(Connection c, String ma, TrangThaiHoaDon trangThai) throws SQLException {
        if (LenhDAO.ghi(c,"UPDATE dbo.HoaDon SET trangThai=? WHERE maHD=?",trangThai,ma)!=1)
            throw new SQLException("Hóa đơn không còn tồn tại.");
    }
}
