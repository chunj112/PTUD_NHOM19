package iuh.se.nhom19.entity.khambenh;

import java.time.LocalDateTime;
import java.util.List;

public record DonThuoc(int maDon, String maPhieu, String maNhaSi, String tenNhaSi, LocalDateTime ngayKe,
                      String loiDan, int lanSua, LocalDateTime lucPhatHanh, boolean daBo,
                      List<ChiTietDonThuoc> cacThuoc, String duLieuPhatHanh) {
    public DonThuoc { cacThuoc = List.copyOf(cacThuoc); }
    public String maHienThi() { return "DT%06d".formatted(maDon); }
}
