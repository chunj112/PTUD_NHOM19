package iuh.se.nhom19.bus;

import java.sql.*;
import java.io.IOException;
import java.util.*;
import java.math.BigDecimal;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.*;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.utils.*;

public class ThuNganBUS {
    private final PhienDangNhap phien;
    private final HoaDonDAO dao = new HoaDonDAO();

    public ThuNganBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<PhieuKham> layChoLap() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            List<PhieuKham> ds = GiaoDichDAO.coCot(c,"KhoanThuKeHoach","maKhoanThu")
                    ? new PhieuKhamDAO().layDaKhamChuaHoaDon(c) : new PhieuKhamDAO().layChoLapHoaDon(c);
            for (PhieuKham pk : ds)
                pk.setDanhSachDichVu(new ChiTietPhieuKhamDAO().layTheoPhieu(c, pk.getMaPhieuKham()));
            var hopLe=new ArrayList<PhieuKham>();
            for(var p:ds)if(p.getDanhSachDichVu().stream().anyMatch(d->d.isDaThucHien()&&d.getMaKHDTBaoGom()==null)
                    || !new TaiChinhKeHoachDAO().denHan(c,p,ThoiGian.homNay()).isEmpty())hopLe.add(p);
            return hopLe;
        }
    }

    public List<HoaDon> layHoaDon() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            return dao.layDanhSach(c);
        }
    }

    public HoaDon lapHoaDon(String maPhieu) throws SQLException, IOException { return lapHoaDon(maPhieu,List.of()); }

    public HoaDon lapHoaDon(String maPhieu,List<String> khoanChon) throws SQLException, IOException {
        if(khoanChon==null || new HashSet<>(khoanChon).size()!=khoanChon.size())throw new IllegalArgumentException("Khoản thu không được trùng.");
        final List<String> cacMa=List.copyOf(khoanChon);
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                String maNV = QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                PhieuKhamDAO pkDAO = new PhieuKhamDAO();
                PhieuKham pk = pkDAO.timTheoMa(c, maPhieu, true);
                if (pk == null || pk.getTrangThaiKham() != TrangThaiKham.DA_KHAM)
                    throw new IllegalArgumentException("Chỉ lập hóa đơn từ phiếu đã khám.");
                if (pkDAO.coHoaDon(c, maPhieu))
                    throw new IllegalArgumentException("Phiếu đã có hóa đơn; không lập lại.");
                List<ChiTietPhieuKham> ds = new ChiTietPhieuKhamDAO().layTheoPhieu(c, maPhieu);
                ds.removeIf(ct -> !ct.isDaThucHien() || ct.getMaKHDTBaoGom()!=null);
                var denHan=new TaiChinhKeHoachDAO().denHan(c,pk,ThoiGian.homNay());
                if(!denHan.stream().map(KhoanThuKeHoach::maKhoanThu).toList().containsAll(cacMa))throw new IllegalArgumentException("Khoản thu chưa đến hạn, sai lần khám hoặc đã có hóa đơn. Tải lại.");
                if (ds.isEmpty() && cacMa.isEmpty())
                    throw new IllegalArgumentException("Phiếu chưa có dịch vụ; cần rà soát phiếu khám.");
                HoaDon h = new HoaDon();
                h.setMaHD("HD" + maPhieu.substring(2));
                h.setMaPhieuKham(maPhieu);
                h.setBenhNhan(pk.getBenhNhan());
                NhanVien nv = new NhanVien();
                nv.setMaNV(maNV);
                h.setNhanVienLap(nv);
                h.setNgayLap(ThoiGian.bayGio());
                h.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
                for (ChiTietPhieuKham ct : ds) {
                    ChiTietHoaDon d = new ChiTietHoaDon();
                    d.setMaCTHD("DH" + UUID.randomUUID().toString().replace("-", "").substring(0, 18));
                    d.setMaHD(h.getMaHD());
                    d.setMaCTPK(ct.getMaCTPK());
                    d.setTenDichVu(ct.getDichVu().getTenDV());
                    d.setSoLuong(ct.getSoLuong());
                    d.setDonGiaApDung(ct.getDonGiaApDung());
                    ThoiGian.kiemTraTien(d.tinhThanhTien());
                    h.getChiTiet().add(d);
                }
                for(var q:denHan)if(cacMa.contains(q.maKhoanThu())){
                    ChiTietHoaDon d=new ChiTietHoaDon();d.setMaCTHD("DH"+UUID.randomUUID().toString().replace("-", "").substring(0,18));d.setMaHD(h.getMaHD());d.setMaKhoanThu(q.maKhoanThu());d.setTenDichVu(q.ten());d.setSoLuong(1);d.setDonGiaApDung(q.soTien());h.getChiTiet().add(d);
                }
                ThoiGian.kiemTraTien(h.tinhTongTien());
                dao.them(c, h);
                c.commit();
                return h;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Đọc hóa đơn và phiếu khám liên kết để xuất đủ lễ tân, nha sĩ và chẩn đoán. */
    public HoaDon layHoaDon(String maHD) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
            HoaDon hoaDon = dao.tim(c, maHD, false);
            if (hoaDon == null)
                throw new IllegalArgumentException("Hóa đơn không còn tồn tại.");
            PhieuKham phieu = new PhieuKhamDAO().timTheoMa(c, hoaDon.getMaPhieuKham(), false);
            if (phieu == null)
                throw new IllegalArgumentException("Không tìm thấy phiếu khám của hóa đơn.");
            hoaDon.setPhieuKham(phieu);
            return hoaDon;
        }
    }

    public void thanhToan(String maHD, PhuongThucThanhToan phuongThuc, BigDecimal tienNhan)
            throws SQLException, IOException {
        if (phuongThuc == null)
            throw new IllegalArgumentException("Chọn phương thức thanh toán.");
        try (Connection c = ConnectDB.layKetNoi()) {
            c.setAutoCommit(false);
            try {
                GiaoDichDAO.khoa(c);
                QuyenBUS.kiemTra(c, phien, ChucVu.LE_TAN);
                HoaDon h = dao.tim(c, maHD, true);
                if (h == null || h.getTrangThai() != TrangThaiHoaDon.CHUA_THANH_TOAN)
                    throw new IllegalArgumentException("Hóa đơn đã thanh toán hoặc không còn tồn tại.");
                BigDecimal tong = h.tinhTongTien();
                ThoiGian.kiemTraTien(tong);
                ThoiGian.kiemTraTien(tienNhan);
                if (tienNhan.compareTo(tong) < 0)
                    throw new IllegalArgumentException("Tiền nhận chưa đủ tổng hóa đơn.");
                if (phuongThuc == PhuongThucThanhToan.CHUYEN_KHOAN && tienNhan.compareTo(tong) != 0)
                    throw new IllegalArgumentException("Chuyển khoản phải đúng số tiền hóa đơn.");
                ThanhToan t = new ThanhToan();
                t.setMaThanhToan("TT" + h.getMaHD().substring(2));
                t.setMaHD(maHD);
                t.setNgayThanhToan(ThoiGian.bayGio());
                t.setPhuongThucThanhToan(phuongThuc);
                t.setTrangThaiThanhToan(TrangThaiThanhToan.DA_THANH_TOAN);
                t.setSoTien(tong);
                new ThanhToanDAO().them(c, t);
                dao.danhDauDaThu(c, maHD);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
