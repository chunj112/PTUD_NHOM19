package iuh.se.nhom19.bus;

import java.sql.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.dao.*;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.utils.*;

public class BaoCaoBUS {
    private final PhienDangNhap phien;

    public BaoCaoBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public List<Object[]> layBaoCao(int loai, LocalDate tu, LocalDate den) throws SQLException, IOException {
        if (tu == null || den == null || tu.isAfter(den) || den.isAfter(LocalDate.of(2200, 12, 30)))
            throw new IllegalArgumentException("Khoảng ngày không hợp lệ.");
        try (Connection c = ConnectDB.layKetNoi()) {
            QuyenBUS.kiemTra(c, phien, ChucVu.NHAN_VIEN_QUAN_LY);
            return new ThongKeDAO().baoCao(c, loai, tu, den);
        }
    }
}
