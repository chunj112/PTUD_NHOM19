package iuh.se.nhom19.dao.phacdo;
import java.math.BigDecimal;
import java.sql.*;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.danhmuc.DichVu;
import iuh.se.nhom19.entity.phacdo.BuoiDieuTri;
import iuh.se.nhom19.entity.phacdo.DongBaoGiaDieuTri;
import iuh.se.nhom19.entity.phacdo.DotDieuTri;
import iuh.se.nhom19.entity.phacdo.GoiDieuTri;
import iuh.se.nhom19.entity.phacdo.KeHoachDieuTri;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.common.LenhDAO;
import iuh.se.nhom19.entity.enums.TrangThaiDot;
import iuh.se.nhom19.entity.enums.TrangThaiKeHoach;
public class KeHoachDieuTriDAO {
    public static final String SQL_BAO_GIA="14_BAO_GIA_DIEU_TRI_THEO_DON_VI.sql";
    public record HangTuVan(String maKHDT,String benhNhan,String soDienThoai,String ten,String nhaSi,
                           int soDot,java.math.BigDecimal gia) { }

    public static boolean coThoaThuan(Connection c) throws SQLException {
        return GiaoDichDAO.coCot(c,"KeHoachDieuTri","maGoiDieuTri");
    }

    public static void canThoaThuan(Connection c) throws SQLException {
        LenhDAO.canBang(c,"KeHoachDieuTri","maGoiDieuTri",GoiDieuTriDAO.SCRIPT);
    }

    public static boolean coBaoGia(Connection c) throws SQLException {
        return GiaoDichDAO.coCot(c,"KeHoachDieuTri","tinhTheoDonVi");
    }

    public static boolean choPhatSinh(Connection c,String maDot) throws SQLException {
        return coBaoGia(c)&&!LenhDAO.doc(c,"SELECT maDot FROM dbo.DotDieuTri WHERE maDot=? AND choXacNhanPhatSinh=1",
                r->r.getString(1),maDot).isEmpty();
    }

    public List<KeHoachDieuTri> lay(Connection c,String bn)throws SQLException {
        LenhDAO.canBang(c,"KeHoachDieuTri","maKHDT","09_PHAC_DO_DIEU_TRI.sql");
        boolean v4=coThoaThuan(c),v5=coBaoGia(c),v6=BuoiDieuTriDAO.coBuoi(c);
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
            if(v5)k.setTinhTheoDonVi(r.getBoolean("tinhTheoDonVi"));
            if(v6)k.setChoDuyetNgoaiLe(r.getBoolean("choDuyetNgoaiLe"));
            if (v4) {
                k.setMaGoiDieuTri(r.getString("maGoiDieuTri"));
                k.setPhamViDieuTri(r.getString("phamViDieuTri"));
                k.setChanDoanLienQuan(r.getString("chanDoanLienQuan"));
                k.setBenhNhanDongY(r.getObject("benhNhanDongY",Boolean.class));
                k.setGhiChuThoaThuan(r.getString("ghiChuThoaThuan"));
                k.setMaNVTuvan(r.getString("maNVTuvan"));
                k.setLucTuVan(r.getObject("lucTuVan",LocalDateTime.class));
                k.setMaNVChotGia(r.getString("maNVChotGia"));
                k.setLucChotGia(r.getObject("lucChotGia",LocalDateTime.class));
            }
            return k;
        }
        ,bn);
        for(var k:ds)k.setCacDot(layDot(c,k.getMaKHDT()));
        return ds;
    }
    public List<DotDieuTri> layDot(Connection c,String ma)throws SQLException {
        boolean v4=coThoaThuan(c),v5=coBaoGia(c),v6=BuoiDieuTriDAO.coBuoi(c);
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
            if(v5)d.setChoXacNhanPhatSinh(r.getBoolean("choXacNhanPhatSinh"));
            if (v4) {
                d.setPhamViDieuTri(r.getString("phamViDieuTri"));
                d.setSoBuoiDuKien(r.getInt("soBuoiDuKien"));
                d.setSoTienDeXuat(r.getBigDecimal("soTienDeXuat"));
            }
            return d;
        }
        ,ma);
        if (GiaoDichDAO.coDotNhieuLuot(c))
            for (var d : ds) {
                d.setCacPhieu(LenhDAO.doc(c, """
                        SELECT x.maPhieuKham FROM dbo.DotDieuTriPhieuKham x JOIN dbo.PhieuKham p ON p.maPhieuKham=x.maPhieuKham
                        WHERE x.maDot=? ORDER BY p.thoiDiemTiepNhan,x.maPhieuKham
                        """, r -> r.getString(1), d.getMaDot()));
                d.setDichVuDuKien(LenhDAO.doc(c, "SELECT maDV FROM dbo.DotDieuTriDichVu WHERE maDot=? ORDER BY thuTu",
                        r -> r.getString(1), d.getMaDot()));
                if(v5)d.setBaoGia(baoGiaDot(c,d.getMaDot()));
                if(v6)d.setCacBuoi(new BuoiDieuTriDAO().theoDot(c,d.getMaDot()));
            }
        if(GiaoDichDAO.coCot(c,"LichHen","maDX"))for(var d:ds){
            var lich=LenhDAO.doc(c,"SELECT h.maLH,h.ngayHen,h.gioBatDau,h.trangThai FROM dbo.LichHen h JOIN dbo.DeXuatTaiKham dx ON dx.maDX=h.maDX WHERE dx.maDotDieuTri=? ORDER BY h.ngayHen DESC",r->r.getString(1)+" · "+r.getDate(2)+" · "+r.getTime(3)+("DA_HUY".equals(r.getString(4))?" · Đã hủy":"DA_DEN".equals(r.getString(4))?" · Đã tiếp nhận":" · Chờ tiếp nhận"),d.getMaDot());
            d.setLichHenHienThi(String.join("; ",lich));
        }
        return ds;
    }

    public List<HangTuVan> layChoTuVan(Connection c) throws SQLException {
        canThoaThuan(c);
        return layChoTuVan(c,false);
    }

    public List<HangTuVan> layChoTuVan(Connection c,boolean choQuanLy) throws SQLException {
        boolean coNgoaiLe=BuoiDieuTriDAO.coBuoi(c);
        if(choQuanLy&&!coNgoaiLe)return List.of();
        String locGia=coNgoaiLe?" AND k.choDuyetNgoaiLe="+(choQuanLy?"1":"0"):"";
        if(coBaoGia(c))return LenhDAO.doc(c,"""
                SELECT k.maKHDT,b.hoTen,b.soDienThoai,
                    CASE WHEN ps.maDot IS NULL THEN k.ten ELSE k.ten+N' · Phát sinh' END,n.hoTen,
                    CASE WHEN ps.maDot IS NULL THEN (SELECT COUNT(*) FROM dbo.DotDieuTri d WHERE d.maKHDT=k.maKHDT) ELSE 1 END,
                    COALESCE(ps.chiPhiDuKien,k.chiPhiDuKien,CASE WHEN g.dangApDung=1 THEN g.gia END)
                FROM dbo.KeHoachDieuTri k JOIN dbo.BenhNhan b ON b.maBN=k.maBN
                JOIN dbo.NhanVien n ON n.maNV=k.maNhaSiLap
                LEFT JOIN dbo.GoiDieuTri g ON g.maGoi=k.maGoiDieuTri
                LEFT JOIN dbo.DotDieuTri ps ON ps.maKHDT=k.maKHDT AND ps.choXacNhanPhatSinh=1
                WHERE (k.trangThai IN ('NHAP','CHO_XAC_NHAN_CHI_PHI') OR (k.trangThai='DANG_THUC_HIEN' AND ps.maDot IS NOT NULL))%s
                ORDER BY k.ngayLap,k.maKHDT
                """.formatted(locGia),r->new HangTuVan(r.getString(1),r.getString(2),r.getString(3),r.getString(4),
                r.getString(5),r.getInt(6),r.getBigDecimal(7)));
        return LenhDAO.doc(c,"""
                SELECT k.maKHDT,b.hoTen,b.soDienThoai,k.ten,n.hoTen,
                    (SELECT COUNT(*) FROM dbo.DotDieuTri d WHERE d.maKHDT=k.maKHDT),
                    COALESCE(k.chiPhiDuKien,CASE WHEN g.dangApDung=1 THEN g.gia END)
                FROM dbo.KeHoachDieuTri k JOIN dbo.BenhNhan b ON b.maBN=k.maBN
                JOIN dbo.NhanVien n ON n.maNV=k.maNhaSiLap
                JOIN dbo.GoiDieuTri g ON g.maGoi=k.maGoiDieuTri
                WHERE k.trangThai='CHO_XAC_NHAN_CHI_PHI' ORDER BY k.ngayLap,k.maKHDT
                """,r->new HangTuVan(r.getString(1),r.getString(2),r.getString(3),r.getString(4),
                        r.getString(5),r.getInt(6),r.getBigDecimal(7)));
    }

    public List<String> dichVuTrongGoi(Connection c,String maKHDT) throws SQLException {
        return LenhDAO.doc(c,"SELECT maDV FROM dbo.KeHoachDichVuGoi WHERE maKHDT=? ORDER BY maDV",
                r->r.getString(1),maKHDT);
    }

    public List<DongBaoGiaDieuTri> baoGiaDot(Connection c,String maDot) throws SQLException {
        boolean v6=BuoiDieuTriDAO.coBuoi(c);
        Map<String,Map<Integer,java.math.BigDecimal>> theoDV=new HashMap<>();
        if(v6) LenhDAO.doc(c,"SELECT maDV,rang,donGia FROM dbo.DotBaoGiaRang WHERE maDot=?",
                r->{theoDV.computeIfAbsent(r.getString(1),k->new TreeMap<>()).put(r.getInt(2),r.getBigDecimal(3));return r.getString(1);},maDot);
        return LenhDAO.doc(c,"""
                SELECT maDV,tenBaoGia,donViBaoGia,donGiaBaoGia,soLuongBaoGia,phamViBaoGia,rangBaoGia,hamBaoGia%s
                FROM dbo.DotDieuTriDichVu WHERE maDot=? AND tenBaoGia IS NOT NULL ORDER BY thuTu
                """.formatted(v6?",lyDoNgoaiLe":""),r->{
                    String rang=r.getString(7);
                    Set<Integer> fdi=new TreeSet<>();
                    if(rang!=null)for(String so:rang.split(",")) fdi.add(Integer.parseInt(so));
                    var giaRang=theoDV.getOrDefault(r.getString(1),Map.of());
                    String lyDo=v6?r.getString(9):null;
                    return new DongBaoGiaDieuTri(r.getString(1),r.getString(2),r.getString(3),r.getBigDecimal(4),
                            r.getInt(5),DichVu.PhamVi.valueOf(r.getString(6)),fdi,r.getString(8),giaRang,
                            lyDo==null?null:giaRang.values().stream().findFirst().orElse(null),lyDo);
                },maDot);
    }

    public boolean coBanNhapChuaGia(Connection c)throws SQLException {
        return !LenhDAO.doc(c,"""
                SELECT name FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.DotDieuTriDichVu')
                    AND name='CK_DTDV_BaoGiaHoacNhap'
                """,r->r.getString(1)).isEmpty();
    }

    public void luuBaoGia(Connection c,KeHoachDieuTri k,boolean them) throws SQLException {
        if(!them)chuanBiCapNhatBanNhap(c,k);
        luu(c,k,them);
        LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET tinhTheoDonVi=1,maGoiDieuTri=NULL WHERE maKHDT=?",k.getMaKHDT());
        for(var d:k.getCacDot()) luuDongBaoGia(c,d,!them);
        if(BuoiDieuTriDAO.coBuoi(c))LenhDAO.ghi(c,"""
                UPDATE dbo.KeHoachDieuTri SET choDuyetNgoaiLe=?,chanDoanLienQuan=?,maPhieuKhamKhoiTao=?,maNVDuyetNgoaiLe=NULL,
                    lucDuyetNgoaiLe=NULL WHERE maKHDT=?
                """,k.isChoDuyetNgoaiLe(),k.getChanDoanLienQuan(),k.getMaPhieuKhamKhoiTao(),k.getMaKHDT());
    }

    private void chuanBiCapNhatBanNhap(Connection c,KeHoachDieuTri k)throws SQLException {
        String ma=k.getMaKHDT();
        var cu=LenhDAO.doc(c,"SELECT maDot FROM dbo.DotDieuTri WHERE maKHDT=?",r->r.getString(1),ma);
        var giu=new HashSet<String>();
        for(var d:k.getCacDot())if(d.getMaDot()!=null&&(!cu.contains(d.getMaDot())||!giu.add(d.getMaDot())))
            throw new IllegalArgumentException("Đợt không thuộc bản nháp hoặc xuất hiện nhiều lần.");
        boolean coBuoi=BuoiDieuTriDAO.coBuoi(c);
        for(String id:cu){
            if(coBuoi)LenhDAO.ghi(c,"DELETE FROM dbo.DotBaoGiaRang WHERE maDot=?",id);
            if(giu.contains(id))continue;
            if(coBuoi)new BuoiDieuTriDAO().capNhatBanNhap(c,id,List.of());
            LenhDAO.ghi(c,"DELETE FROM dbo.DotDieuTriDichVu WHERE maDot=?",id);
            LenhDAO.ghi(c,"DELETE FROM dbo.DotDieuTri WHERE maDot=? AND maKHDT=?",id,ma);
        }
        // Tạm đưa thứ tự hiện tại ra ngoài khoảng dùng để tránh đụng khóa khi xóa hoặc đổi vị trí.
        int buoc=LenhDAO.doc(c,"SELECT COALESCE(MAX(thuTu),0) FROM dbo.DotDieuTri WHERE maKHDT=?",
                r->r.getInt(1),ma).getFirst()+k.getCacDot().size();
        LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET thuTu=thuTu+? WHERE maKHDT=?",buoc,ma);
        LenhDAO.ghi(c,"DELETE FROM dbo.KeHoachDichVuGoi WHERE maKHDT=?",ma);
    }

    public void themPhatSinh(Connection c,KeHoachDieuTri k,DotDieuTri d,LocalDateTime luc) throws SQLException {
        themDot(c,k.getMaKHDT(),d);
        luuDichVuDuKien(c,d);
        luuDongBaoGia(c,d);
        LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET capNhat=? WHERE maKHDT=?",luc,k.getMaKHDT());
        if(BuoiDieuTriDAO.coBuoi(c))LenhDAO.ghi(c,"""
                UPDATE dbo.KeHoachDieuTri SET choDuyetNgoaiLe=? WHERE maKHDT=?
                """,k.isChoDuyetNgoaiLe(),k.getMaKHDT());
    }

    public void tachBuoiTheoDoi(Connection c,DotDieuTri nguon,DotDieuTri theoDoi,BuoiDieuTri buoi,
                              String maDV,String nhaSi,LocalDateTime luc)throws SQLException {
        themDot(c,nguon.getMaKHDT(),theoDoi);
        luuDichVuDuKien(c,theoDoi);
        luuDongBaoGia(c,theoDoi);
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.BuoiDieuTri SET maDot=?,thuTu=1
                WHERE maBuoi=? AND maDot=? AND maPhieuKham IS NULL AND ganPhieuKhoiTao=0
                """,theoDoi.getMaDot(),buoi.maBuoi(),nguon.getMaDot())!=1)
            throw new IllegalArgumentException("Buổi theo dõi đã thay đổi. Mở lại phác đồ.");
        LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTriDichVu WHERE maBuoi=?",buoi.maBuoi());
        LenhDAO.ghi(c,"INSERT dbo.BuoiDieuTriDichVu(maBuoi,maDV) VALUES(?,?)",buoi.maBuoi(),maDV);
        LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET soBuoiDuKien=? WHERE maDot=?",nguon.getCacBuoi().size()-1,nguon.getMaDot());
        LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET maNVXacNhanBaoGia=?,lucXacNhanBaoGia=?,ghiChuXacNhanBaoGia=? WHERE maDot=?",
                nhaSi,luc,"Tách buổi theo dõi đã bao gồm. Giữ giá phác đồ, thu đợt điều trị khi hoàn thành.",theoDoi.getMaDot());
        LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET capNhat=? WHERE maKHDT=?",luc,nguon.getMaKHDT());
    }

    public boolean duyetNgoaiLe(Connection c,String ma,String nguoi,LocalDateTime luc) throws SQLException {
        return LenhDAO.ghi(c,"""
                UPDATE dbo.KeHoachDieuTri SET choDuyetNgoaiLe=0,maNVDuyetNgoaiLe=?,lucDuyetNgoaiLe=?,capNhat=?
                WHERE maKHDT=? AND choDuyetNgoaiLe=1
                """,nguoi,luc,luc,ma)==1;
    }

    private void luuDongBaoGia(Connection c,DotDieuTri d) throws SQLException {
        luuDongBaoGia(c,d,false);
    }

    private void luuDongBaoGia(Connection c,DotDieuTri d,boolean capNhat) throws SQLException {
        boolean v6=BuoiDieuTriDAO.coBuoi(c);
        LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET soBuoiDuKien=?,phamViDieuTri=?,choXacNhanPhatSinh=? WHERE maDot=?",
                d.getSoBuoiDuKien(),d.getPhamViDieuTri(),d.isChoXacNhanPhatSinh(),d.getMaDot());
        for(var row:d.getBaoGia()) luuDongBaoGia(c,d.getMaDot(),row,v6);
        if(v6){
            var buoiDAO=new BuoiDieuTriDAO();
            if(capNhat)buoiDAO.capNhatBanNhap(c,d.getMaDot(),d.getCacBuoi());
            else buoiDAO.them(c,d.getMaDot(),d.getCacBuoi());
        }
    }

    private void luuDongBaoGia(Connection c,String maDot,DongBaoGiaDieuTri row,boolean v6)throws SQLException {
            String fdi=row.rang().isEmpty()?null:String.join(",",row.rang().stream().sorted().map(String::valueOf).toList());
            if(LenhDAO.ghi(c,"""
                    UPDATE dbo.DotDieuTriDichVu SET tenBaoGia=?,donViBaoGia=?,donGiaBaoGia=?,soLuongBaoGia=?,
                        phamViBaoGia=?,rangBaoGia=?,hamBaoGia=? WHERE maDot=? AND maDV=?
                    """,row.ten(),row.donVi(),row.donGia(),row.soLuong(),row.phamVi(),fdi,row.ham(),maDot,row.maDV())!=1)
                throw new SQLException("Không lưu được dòng báo giá.");
            if(v6){
                LenhDAO.ghi(c,"UPDATE dbo.DotDieuTriDichVu SET lyDoNgoaiLe=? WHERE maDot=? AND maDV=?",
                        row.lyDoNgoaiLe(),maDot,row.maDV());
                for(var gia:row.giaRang().entrySet())LenhDAO.ghi(c,
                        "INSERT dbo.DotBaoGiaRang(maDot,maDV,rang,donGia) VALUES(?,?,?,?)",
                        maDot,row.maDV(),gia.getKey(),gia.getValue());
            }
    }

    public void boSungVaoDot(Connection c,KeHoachDieuTri k,DotDieuTri d,BuoiDieuTri b,DongBaoGiaDieuTri r,
                             BigDecimal them,LocalDateTime luc,boolean theoDichVu)throws SQLException {
        String dot=d.getMaDot(), ma=k.getMaKHDT();
        LenhDAO.ghi(c,"INSERT dbo.DotDieuTriDichVu(maDot,maDV,thuTu) VALUES(?,?,?)",
                dot,r.maDV(),LenhDAO.doc(c,"SELECT COALESCE(MAX(thuTu),0)+1 FROM dbo.DotDieuTriDichVu WHERE maDot=?",
                        kq->kq.getInt(1),dot).getFirst());
        luuDongBaoGia(c,dot,r,true);
        LenhDAO.ghi(c,"INSERT dbo.BuoiDieuTriDichVu(maBuoi,maDV) VALUES(?,?)",b.maBuoi(),r.maDV());
        String ghiChu="Bổ sung "+r.ten()+" · "+them.toPlainString()+" đ. Giá trước: "
                +k.getChiPhiDuKien().toPlainString()+" đ.";
        capNhatGiaDieuChinh(c,k,d,them,luc,ghiChu);
        if(!theoDichVu&&them.signum()>0&&LenhDAO.ghi(c,"""
                UPDATE q SET soTien=soTien+? FROM dbo.KhoanThuKeHoach q
                WHERE q.maDotDieuTri=? AND q.maKHDT=? AND NOT EXISTS(
                    SELECT 1 FROM dbo.ChiTietHoaDonKeHoach h WHERE h.maKhoanThu=q.maKhoanThu)
                """,them,dot,ma)!=1)
            throw new IllegalArgumentException("Đợt chưa có phân bổ hợp lệ hoặc đã lên hóa đơn.");
    }

    public void capNhatGiaDieuChinh(Connection c,KeHoachDieuTri k,DotDieuTri d,BigDecimal them,
                                    LocalDateTime luc,String ghiChu)throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.DotDieuTri SET chiPhiDuKien=chiPhiDuKien+?,soTienDeXuat=COALESCE(soTienDeXuat,0)+?,
                    maNVXacNhanBaoGia=?,lucXacNhanBaoGia=?,ghiChuXacNhanBaoGia=?
                WHERE maDot=? AND maKHDT=? AND choXacNhanPhatSinh=0 AND trangThai IN ('CHUA_LEN_LICH','DA_LEN_LICH','DANG_THUC_HIEN')
                """,them,them,k.getMaNhaSiLap(),luc,ghiChu,d.getMaDot(),k.getMaKHDT())!=1
                ||LenhDAO.ghi(c,"""
                UPDATE dbo.KeHoachDieuTri SET tongGiaTriThoaThuan=tongGiaTriThoaThuan+?,
                    chiPhiDuKien=chiPhiDuKien+?,capNhat=? WHERE maKHDT=? AND capNhat=? AND trangThai='DANG_THUC_HIEN'
                """,them,them,luc,k.getMaKHDT(),k.getCapNhat())!=1)
            throw new IllegalArgumentException("Đợt hoặc báo giá vừa thay đổi.");
    }

    public void xacNhanPhatSinh(Connection c,DotDieuTri d,String nguoi,LocalDateTime luc,String ghiChu) throws SQLException {
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.DotDieuTri SET choXacNhanPhatSinh=0,maNVXacNhanBaoGia=?,lucXacNhanBaoGia=?,
                    ghiChuXacNhanBaoGia=?,soTienDeXuat=NULLIF(chiPhiDuKien,0)
                WHERE maDot=? AND maKHDT=? AND choXacNhanPhatSinh=1
                """,nguoi,luc,ghiChu,d.getMaDot(),d.getMaKHDT())!=1 ||
                LenhDAO.ghi(c,"""
                UPDATE dbo.KeHoachDieuTri SET tongGiaTriThoaThuan=tongGiaTriThoaThuan+?,
                    chiPhiDuKien=chiPhiDuKien+?,capNhat=? WHERE maKHDT=? AND tinhTheoDonVi=1
                    AND trangThai='DANG_THUC_HIEN' AND tongGiaTriThoaThuan IS NOT NULL
                """,d.getChiPhiDuKien(),d.getChiPhiDuKien(),luc,d.getMaKHDT())!=1)
            throw new IllegalArgumentException("Báo giá phát sinh vừa thay đổi.");
    }

    public boolean dichVuThuocDot(Connection c,String maKHDT,String maDot,String maDV) throws SQLException {
        if (!coThoaThuan(c)) return true;
        if(coBaoGia(c)&&!LenhDAO.doc(c,"SELECT maKHDT FROM dbo.KeHoachDieuTri WHERE maKHDT=? AND tinhTheoDonVi=1",
                r->r.getString(1),maKHDT).isEmpty())
            return !choPhatSinh(c,maDot)&&baoGiaDot(c,maDot).stream().anyMatch(r->r.maDV().equals(maDV));
        return !LenhDAO.doc(c,"""
                SELECT k.maKHDT FROM dbo.KeHoachDieuTri k WHERE k.maKHDT=? AND
                  (k.maGoiDieuTri IS NULL OR (
                    k.benhNhanDongY=1 AND k.lucChotGia IS NOT NULL
                    AND EXISTS(SELECT 1 FROM dbo.KeHoachDichVuGoi g WHERE g.maKHDT=k.maKHDT AND g.maDV=?)
                    AND EXISTS(SELECT 1 FROM dbo.DotDieuTriDichVu d WHERE d.maDot=? AND d.maDV=?)))
                """,r->r.getString(1),maKHDT,maDV,maDot,maDV).isEmpty();
    }

    public void luuBanNhapV4(Connection c,KeHoachDieuTri k,GoiDieuTri g,boolean them) throws SQLException {
        if (!them) xoaCacDotNhap(c,k.getMaKHDT());
        luu(c,k,them);
        LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET maGoiDieuTri=?,phamViDieuTri=?,chanDoanLienQuan=? WHERE maKHDT=?",
                g.maGoi(),k.getPhamViDieuTri(),k.getChanDoanLienQuan(),k.getMaKHDT());
        for (var d:k.getCacDot())
            LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET phamViDieuTri=?,soBuoiDuKien=? WHERE maDot=? AND maKHDT=?",
                    d.getPhamViDieuTri(),d.getSoBuoiDuKien(),d.getMaDot(),k.getMaKHDT());
        for (String dv:g.dichVu())
            LenhDAO.ghi(c,"INSERT dbo.KeHoachDichVuGoi(maKHDT,maDV) VALUES(?,?)",k.getMaKHDT(),dv);
    }

    private void xoaCacDotNhap(Connection c,String ma) throws SQLException {
        if(BuoiDieuTriDAO.coBuoi(c)){
            String dot="SELECT maDot FROM dbo.DotDieuTri WHERE maKHDT=?";
            LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTriDichVu WHERE maBuoi IN (SELECT maBuoi FROM dbo.BuoiDieuTri WHERE maDot IN ("+dot+"))",ma);
            LenhDAO.ghi(c,"DELETE FROM dbo.BuoiDieuTri WHERE maDot IN ("+dot+")",ma);
            LenhDAO.ghi(c,"DELETE FROM dbo.DotBaoGiaRang WHERE maDot IN ("+dot+")",ma);
        }
        LenhDAO.ghi(c,"DELETE FROM dbo.DotDieuTriDichVu WHERE maDot IN (SELECT maDot FROM dbo.DotDieuTri WHERE maKHDT=?)",ma);
        LenhDAO.ghi(c,"DELETE FROM dbo.DotDieuTri WHERE maKHDT=?",ma);
        LenhDAO.ghi(c,"DELETE FROM dbo.KeHoachDichVuGoi WHERE maKHDT=?",ma);
    }

    public void luuTuVan(Connection c,String ma,boolean dongY,String ghiChu,String nguoi,LocalDateTime luc,
                        java.math.BigDecimal gia,Map<String,java.math.BigDecimal> deXuat) throws SQLException {
        for (var x:deXuat.entrySet())
            if (LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET soTienDeXuat=? WHERE maDot=? AND maKHDT=?",
                    x.getValue(),x.getKey(),ma)!=1) throw new SQLException("Đợt điều trị vừa thay đổi.");
        if (gia==null) {
            if (LenhDAO.ghi(c,"""
                    UPDATE dbo.KeHoachDieuTri SET benhNhanDongY=?,ghiChuThoaThuan=?,maNVTuvan=?,lucTuVan=?,capNhat=?
                    WHERE maKHDT=? AND trangThai='CHO_XAC_NHAN_CHI_PHI'
                    """,dongY,ghiChu,nguoi,luc,luc,ma)!=1)
                throw new IllegalArgumentException("Phác đồ vừa thay đổi.");
        } else if (LenhDAO.ghi(c,"""
                UPDATE dbo.KeHoachDieuTri SET benhNhanDongY=1,ghiChuThoaThuan=?,maNVTuvan=?,lucTuVan=?,capNhat=?,
                  tongGiaTriThoaThuan=?,maNVChotGia=?,lucChotGia=?,trangThai='DANG_THUC_HIEN'
                WHERE maKHDT=? AND trangThai='CHO_XAC_NHAN_CHI_PHI' AND tongGiaTriThoaThuan IS NULL
                """,ghiChu,nguoi,luc,luc,gia,nguoi,luc,ma)!=1) {
            throw new IllegalArgumentException("Phác đồ đã xác nhận hoặc vừa thay đổi.");
        }
    }

    public void xacNhanPhacDo(Connection c,String ma,String nguoi,LocalDateTime luc,java.math.BigDecimal gia,
                             Map<String,java.math.BigDecimal> phanBo)throws SQLException {
        for(var d:phanBo.entrySet()) {
            var soTien=d.getValue();
            if(LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET soTienDeXuat=?,maNVXacNhanBaoGia=?,lucXacNhanBaoGia=? WHERE maDot=? AND maKHDT=?",
                    soTien.signum()==0?null:soTien,nguoi,luc,d.getKey(),ma)!=1)
                throw new SQLException("Đợt điều trị vừa thay đổi.");
        }
        if(LenhDAO.ghi(c,"""
                UPDATE dbo.KeHoachDieuTri SET benhNhanDongY=1,tongGiaTriThoaThuan=?,maNVChotGia=?,lucChotGia=?,
                    capNhat=?,trangThai='DANG_THUC_HIEN'
                WHERE maKHDT=? AND trangThai IN ('NHAP','CHO_XAC_NHAN_CHI_PHI') AND tongGiaTriThoaThuan IS NULL
                """,gia,nguoi,luc,luc,ma)!=1)throw new IllegalArgumentException("Phác đồ đã xác nhận hoặc vừa thay đổi.");
    }
    public void luu(Connection c,KeHoachDieuTri k,boolean them)throws SQLException {
        boolean moi = GiaoDichDAO.coDotNhieuLuot(c);
        if(them)LenhDAO.ghi(c,"INSERT dbo.KeHoachDieuTri(maKHDT,maBN,maNhaSiLap,maPhieuKhamKhoiTao,ten,mucTieu,ngayLap,batDau,ketThuc,chiPhiDuKien,trangThai,ghiChu,capNhat) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)",k.getMaKHDT(),k.getMaBN(),k.getMaNhaSiLap(),k.getMaPhieuKhamKhoiTao(),k.getTen(),k.getMucTieu(),k.getNgayLap(),k.getBatDau(),k.getKetThuc(),k.getChiPhiDuKien(),k.getTrangThai(),k.getGhiChu(),k.getCapNhat());
        else if(LenhDAO.ghi(c,"UPDATE dbo.KeHoachDieuTri SET ten=?,mucTieu=?,batDau=?,ketThuc=?,chiPhiDuKien=?,trangThai=?,ghiChu=?,capNhat=? WHERE maKHDT=?",k.getTen(),k.getMucTieu(),k.getBatDau(),k.getKetThuc(),k.getChiPhiDuKien(),k.getTrangThai(),k.getGhiChu(),k.getCapNhat(),k.getMaKHDT())!=1)throw new SQLException("Kế hoạch vừa thay đổi.");
        for(var d:k.getCacDot()) {
            if(d.getMaDot()==null) themDot(c,k.getMaKHDT(),d);
            else if(LenhDAO.ghi(c,"UPDATE dbo.DotDieuTri SET ten=?,noiDung=?,maDV=?,thoiLuong=?,tuNgay=?,denNgay=?,trangThai=?,maPhieuKhamThucHien=?,ghiChu=?,chiPhiDuKien=?,thuTu=? WHERE maDot=? AND maKHDT=?",d.getTen(),d.getNoiDung(),d.getMaDV(),d.getThoiLuong(),d.getTuNgay(),d.getDenNgay(),d.getTrangThai(),d.getMaPhieuKhamThucHien(),d.getGhiChu(),d.getChiPhiDuKien(),d.getThuTu(),d.getMaDot(),k.getMaKHDT())!=1)
                throw new IllegalArgumentException("Đợt không thuộc phác đồ hoặc vừa thay đổi.");
            if (moi && d.getTrangThai()==TrangThaiDot.CHUA_LEN_LICH) luuDichVuDuKien(c,d);
        }
    }

    private void themDot(Connection c,String ma,DotDieuTri d) throws SQLException {
        d.setMaDot("DT"+UUID.randomUUID().toString().replace("-",""));
        d.setMaKHDT(ma);
        LenhDAO.ghi(c,"INSERT dbo.DotDieuTri(maDot,maKHDT,thuTu,ten,noiDung,maDV,thoiLuong,tuNgay,denNgay,trangThai,maPhieuKhamThucHien,ghiChu,chiPhiDuKien) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)",d.getMaDot(),ma,d.getThuTu(),d.getTen(),d.getNoiDung(),d.getMaDV(),d.getThoiLuong(),d.getTuNgay(),d.getDenNgay(),d.getTrangThai(),d.getMaPhieuKhamThucHien(),d.getGhiChu(),d.getChiPhiDuKien());
    }

    private void luuDichVuDuKien(Connection c,DotDieuTri d) throws SQLException {
        LenhDAO.ghi(c,"DELETE dbo.DotDieuTriDichVu WHERE maDot=?",d.getMaDot());
        int i=0;
        for(String dv:d.getDichVuDuKien())
            LenhDAO.ghi(c,"INSERT dbo.DotDieuTriDichVu(maDot,maDV,thuTu) VALUES(?,?,?)",d.getMaDot(),dv,++i);
    }
}
