package iuh.se.nhom19.bus.tiepnhan;

import java.sql.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.hosobenhan.HoSoBenhAn;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.dao.hosobenhan.HoSoBenhAnDAO;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.dao.nhansu.PhanCongDAO;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.security.PhienDangNhap;

/** Chỉ có hàm đọc; Y tá không gọi bệnh nhân hoặc sửa phiếu khám. */
public class YTaBUS {
    private final PhienDangNhap phien;

    public YTaBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<PhieuKham> layDanhSach(LocalDate ngay) throws SQLException, IOException {
        if (ngay == null)
            throw new IllegalArgumentException("Chọn ngày xem.");
        try (Connection c = ConnectDB.layKetNoi()) {
            String ma = QuyenBUS.kiemTra(c, phien, ChucVu.Y_TA);
            return new PhieuKhamDAO().layTheoYTa(c, ma, ngay);
        }
    }

    public HoSoBenhAn layBenhAn(String maPhieu, LocalDate ngay) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            String ma = QuyenBUS.kiemTra(c, phien, ChucVu.Y_TA);
            PhieuKham p = null;
            for (PhieuKham pk : new PhieuKhamDAO().layTheoYTa(c, ma, ngay))
                if (pk.getMaPhieuKham().equals(maPhieu))
                    p = pk;
            if (p == null)
                throw new SecurityException("Phiếu ngoài phòng/ca được phân công.");
            HoSoBenhAn hs = new HoSoBenhAnDAO().timTheoBenhNhan(c, p.getBenhNhan().getMaBN(), false);
            if (hs == null)
                throw new IllegalArgumentException("Chưa có hồ sơ bệnh án.");
            hs.setBenhNhan(p.getBenhNhan());
            return hs;
        }
    }

    public Set<String> layPhong(LocalDate ngay) throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            String ma = QuyenBUS.kiemTra(c, phien, ChucVu.Y_TA);
            Set<String> k = new TreeSet<>();
            for (PhanCong pc : new PhanCongDAO().layKhoang(c, ngay, ngay))
                if (pc.getNhanVien().getMaNV().equals(ma))
                    k.add(pc.getPhong().getMaPhong());
            return k;
        }
    }
}
