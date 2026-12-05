package iuh.se.nhom19.bus.baocao;

import java.sql.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.dao.baocao.ThongKeDAO;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.utils.security.PhienDangNhap;

public class BaoCaoBUS {
    private final PhienDangNhap phien;

    public BaoCaoBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public record BaoCao(List<Object[]> dong, ThongKeDAO.ChiSoHoaDon hoaDon) {}

    public List<Object[]> layBaoCao(int loai, LocalDate tu, LocalDate den) throws SQLException, IOException {
        return layTongHop(loai,tu,den).dong();
    }

    public BaoCao layTongHop(int loai, LocalDate tu, LocalDate den) throws SQLException, IOException {
        if (tu == null || den == null || tu.isAfter(den) || den.isAfter(LocalDate.of(2200, 12, 30)))
            throw new IllegalArgumentException("Khoảng ngày không hợp lệ.");
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
            var dao=new ThongKeDAO();
            return new BaoCao(dao.baoCao(c,loai,tu,den),loai==0?dao.chiSoHoaDon(c,tu,den):null);
        }
    }
}
