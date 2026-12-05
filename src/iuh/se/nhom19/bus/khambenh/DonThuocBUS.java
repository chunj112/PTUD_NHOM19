package iuh.se.nhom19.bus.khambenh;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.entity.khambenh.ChiTietDonThuoc;
import iuh.se.nhom19.entity.khambenh.DonThuoc;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.dao.common.GiaoDichDAO;
import iuh.se.nhom19.dao.danhmuc.ThuocDAO;
import iuh.se.nhom19.dao.khambenh.ChiTietPhieuKhamDAO;
import iuh.se.nhom19.dao.khambenh.DonThuocDAO;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.bus.danhmuc.ThuocBUS;
import iuh.se.nhom19.utils.printing.InDonThuoc;
import iuh.se.nhom19.utils.time.ThoiGian;

public class DonThuocBUS {
    public record ChungTu(PhieuKham phieu, DonThuoc don) {}
    private final KhamBenhBUS kham;
    private final PhieuKhamDAO phieuDAO = new PhieuKhamDAO();
    private final DonThuocDAO dao = new DonThuocDAO();
    private final ThuocDAO danhMuc = new ThuocDAO();

    public DonThuocBUS(KhamBenhBUS kham) { this.kham=kham; }

    private PhieuKham phieuDuocXem(Connection c,String phieuGoc,String maPhieu) throws SQLException {
        var goc=kham.kiemTraPhieu(c,phieuGoc,false);
        if(phieuGoc.equals(maPhieu)) return goc;
        var p=phieuDAO.timTheoMa(c,maPhieu,false);
        if(p==null || p.getTrangThaiKham()!=TrangThaiKham.DA_KHAM ||
                !goc.getBenhNhan().getMaBN().equals(p.getBenhNhan().getMaBN()))
            throw new SecurityException("Phiếu khám không thuộc lịch sử được phép xem.");
        return p;
    }

    public ChungTu xem(String phieuGoc,String maPhieu) throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()) {
            var p=phieuDuocXem(c,phieuGoc,maPhieu);
            var d=dao.theoPhieu(c,maPhieu);
            if(d!=null&&!d.daBo())p.setDanhSachDichVu(new ChiTietPhieuKhamDAO().layTheoPhieu(c,maPhieu));
            return new ChungTu(p,d);
        }
    }

    public DonThuoc luu(String phieu,String maBN,int lanSua,String loiDan,List<ChiTietDonThuoc> cacDong)
            throws IOException,SQLException {
        if(cacDong.isEmpty() || cacDong.size()>100) throw new IllegalArgumentException("Đơn cần từ 1 đến 100 dòng thuốc.");
        String loi=ThuocBUS.chu(loiDan,2000,"Lời dặn",false);
        try(var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                var p=kham.khoaPhieuDangKham(c,phieu);
                if(!p.getBenhNhan().getMaBN().equals(maBN)) throw new SecurityException("Bệnh nhân đã thay đổi.");
                var cu=dao.theoPhieu(c,phieu);
                kiemTraBanSua(cu,lanSua);
                var kq=new ArrayList<ChiTietDonThuoc>();
                for(var dong:cacDong) {
                    var hopLe=kiemTraDong(dong);
                    var snapshot=cu==null||cu.daBo()?null:cu.cacThuoc().stream()
                            .filter(x->Objects.equals(x.maThuoc(),hopLe.maThuoc())&&Objects.equals(x.ten(),hopLe.ten())
                                    &&Objects.equals(x.hamLuong(),hopLe.hamLuong())&&Objects.equals(x.donVi(),hopLe.donVi()))
                            .findFirst().orElse(null);
                    if(snapshot!=null) {
                        kq.add(new ChiTietDonThuoc(snapshot.maThuoc(),snapshot.ten(),snapshot.hamLuong(),snapshot.donVi(),
                                hopLe.soLuong(),hopLe.soNgay(),hopLe.huongDan()));
                    } else {
                        var t=hopLe.maThuoc()==null?null:danhMuc.lay(c,hopLe.maThuoc());
                        if(t==null||!t.hoatDong()) throw new IllegalArgumentException("Chọn thuốc đang hoạt động trong danh mục.");
                        if(!Objects.equals(t.ten(),hopLe.ten())||!Objects.equals(t.hamLuong(),hopLe.hamLuong())
                                ||!Objects.equals(t.donVi().toString(),hopLe.donVi()))
                            throw new IllegalArgumentException("Danh mục đã thay đổi. Hãy chọn lại thuốc "+t.ten()+".");
                        kq.add(hopLe.voiDanhMuc(t));
                    }
                }
                dao.luu(c,cu,phieu,p.getNhaSi().getMaNV(),ThoiGian.bayGio(),loi,kq);
                var moi=dao.theoPhieu(c,phieu);
                c.commit();
                return moi;
            } catch(SQLException|RuntimeException e) { c.rollback();throw e; }
        }
    }

    public void bo(String phieu,int lanSua) throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                kham.khoaPhieuDangKham(c,phieu);
                var cu=dao.theoPhieu(c,phieu);
                kiemTraBanSua(cu,lanSua);
                if(cu==null||cu.daBo()) throw new IllegalArgumentException("Không có đơn đang sử dụng.");
                dao.bo(c,cu.maDon());
                c.commit();
            } catch(SQLException|RuntimeException e) { c.rollback();throw e; }
        }
    }

    public void phatHanh(String phieuGoc,DonThuoc banIn,String duLieuIn) throws IOException,SQLException {
        try(var c=ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                var p=phieuDuocXem(c,phieuGoc,banIn.maPhieu());
                var cu=dao.theoPhieu(c,banIn.maPhieu());
                if(cu==null||cu.daBo()||cu.maDon()!=banIn.maDon()||cu.lanSua()!=banIn.lanSua())
                    throw new IllegalArgumentException("Đơn đã thay đổi. Mở lại bản xem trước.");
                if(cu.lucPhatHanh()==null||cu.duLieuPhatHanh()==null){
                    p.setDanhSachDichVu(new ChiTietPhieuKhamDAO().layTheoPhieu(c,banIn.maPhieu()));
                    String banMoi=InDonThuoc.luuThongTinIn(new ChungTu(p,cu),InDonThuoc.cauHinh());
                    if(!Objects.equals(banMoi,duLieuIn))
                        throw new IllegalArgumentException("Thông tin in đã thay đổi. Mở lại bản xem trước.");
                    dao.phatHanh(c,cu.maDon(),ThoiGian.bayGio(),banMoi);
                }else if(!Objects.equals(cu.duLieuPhatHanh(),duLieuIn))
                    throw new IllegalArgumentException("Đơn đã phát hành từ cửa sổ khác. Mở lại bản xem trước.");
                c.commit();
            } catch(IOException|SQLException|RuntimeException e) { c.rollback();throw e; }
        }
    }

    public static ChiTietDonThuoc kiemTraDong(ChiTietDonThuoc d) {
        if(d.soLuong()<=0) throw new IllegalArgumentException("Số lượng phải là số nguyên dương.");
        if(d.soNgay()!=null&&d.soNgay()<=0) throw new IllegalArgumentException("Số ngày phải là số nguyên dương.");
        return new ChiTietDonThuoc(d.maThuoc(),d.ten(),d.hamLuong(),d.donVi(),d.soLuong(),d.soNgay(),
                ThuocBUS.chu(d.huongDan(),1000,"Liều dùng và cách dùng",true));
    }

    private static void kiemTraBanSua(DonThuoc d,int lan) {
        if(d!=null&&d.lucPhatHanh()!=null) throw new IllegalArgumentException("Đơn đã phát hành, chỉ được xem và in lại.");
        if((d==null?0:d.lanSua())!=lan) throw new IllegalArgumentException("Đơn đã thay đổi. Hãy mở lại trước khi lưu.");
    }
}
