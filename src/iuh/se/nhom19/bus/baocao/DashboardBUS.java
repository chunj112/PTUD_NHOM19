package iuh.se.nhom19.bus.baocao;

import java.sql.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;
import iuh.se.nhom19.connectDB.ConnectDB;
import iuh.se.nhom19.entity.enums.*;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.lichhen.LichHen;
import iuh.se.nhom19.entity.nhansu.PhanCong;
import iuh.se.nhom19.dao.baocao.ThongKeDAO;
import iuh.se.nhom19.dao.khambenh.PhieuKhamDAO;
import iuh.se.nhom19.dao.lichhen.LichHenDAO;
import iuh.se.nhom19.dao.nhansu.PhanCongDAO;
import iuh.se.nhom19.bus.taikhoan.QuyenBUS;
import iuh.se.nhom19.bus.thanhtoan.ThuNganBUS;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import iuh.se.nhom19.utils.time.ThoiGian;

public class DashboardBUS {
    private final PhienDangNhap phien;

    public DashboardBUS(PhienDangNhap phien) {
        this.phien = phien;
    }

    public Map<String, Object> tai() throws SQLException, IOException {
        try (Connection c = ConnectDB.layKetNoi()) {
            String ma = QuyenBUS.kiemTra(c, phien);
            ChucVu role = phien.getTaiKhoan().getNhanVien().getChucVu();
            LocalDate ngay = ThoiGian.homNay();
            Map<String, Object> k = new HashMap<>();
            ThongKeDAO tk = new ThongKeDAO();
            List<Object[]> bang = new ArrayList<>();
            List<PhanCong> ca = new PhanCongDAO().layKhoang(c, ngay, ngay);
            ca.removeIf(p -> !p.getNhanVien().getMaNV().equals(ma));
            String caLam = ca
                    .isEmpty()
                            ? "Không có ca"
                            : ca.stream()
                                    .map(p -> p.getCaLam() + " · " + p.getMaPhongHienThi() + " · "
                                            + p.getGioBatDau() + "–" + p.getGioKetThuc())
                                    .collect(java.util.stream.Collectors.joining("; "));
            if (role == ChucVu.NHA_SI || role == ChucVu.Y_TA) {
                List<PhieuKham> ds = role == ChucVu.NHA_SI ? new PhieuKhamDAO().layTheoNhaSi(c, ma, ngay)
                        : new PhieuKhamDAO().layTheoYTa(c, ma, ngay);
                long cho = 0, dang = 0, xong = 0;
                for (PhieuKham p : ds) {
                    if (p.getTrangThaiKham() == TrangThaiKham.CHO_KHAM) {
                        cho++;
                        bang.add(new Object[] { String.format("%03d", p.getSoThuTu()), p.getBenhNhan().getHoTen(),
                                p.getThoiDiemTiepNhan().toLocalTime(), p.getNhaSi().getHoTen(),
                                p.getPhong().getMaPhong(), p.getTrangThaiKham() });
                    } else if (p.getTrangThaiKham() == TrangThaiKham.DANG_KHAM)
                        dang++;
                    else
                        xong++;
                }
                k.put("nhan", new String[] { "Ca hôm nay", "Chờ khám", "Đang khám", "Đã khám" });
                k.put("giaTri", new Object[] { caLam, cho, dang, xong });
                k.put("cot", new String[] { "STT", "Bệnh nhân", "Tiếp nhận", "Nha sĩ", "Phòng", "Trạng thái" });
            } else {
                List<LichHen> lich = new LichHenDAO().layDanhSach(c, ngay, ngay);
                for (LichHen h : lich)
                    bang.add(new Object[] { h.getGioBatDau() + "–" + h.getGioKetThuc(), h.getHoTen(),
                            h.getSoDienThoai(), h.getNhaSi().getHoTen(), h.getMaPhong(), h.getTrangThai() });
                long tiep = tk.demTiepNhan(c, ngay), cho = tk.demChoKham(c, ngay);
                if (role == ChucVu.LE_TAN) {
                    k.put("nhan",
                            new String[] { "Lịch hẹn hôm nay", "Đã tiếp nhận", "Đang chờ khám", "Chờ lập hóa đơn" });
                    k.put("giaTri", new Object[] { lich.size(), tiep, cho, ThuNganBUS.layChoLap(c,ngay).size() });
                } else {
                    long bn = tk.demBenhNhan(c, ngay), dv = tk.demSoDichVu(c, ngay);
                    BigDecimal doanhThu = BigDecimal.ZERO;
                    for (Object[] d : tk.baoCao(c, 0, ngay, ngay))
                        doanhThu = doanhThu.add((BigDecimal) d[4]);
                    k.put("nhan", new String[] { "Bệnh nhân hôm nay", "Lịch hẹn hôm nay", "Doanh thu hôm nay",
                            "Dịch vụ thực hiện" });
                    k.put("giaTri", new Object[] { bn, lich.size(), ThoiGian.tien(doanhThu), dv });
                    k.put("hoatDong", tk.hoatDong(c, ngay));
                    long daKham = tk.demDaKham(c, ngay), choThu = tk.demHoaDonChoThu(c, ngay);
                    k.put("trongNgay", new Object[] { tiep, daKham, choThu });
                }
                k.put("cot", new String[] { "Giờ hẹn", "Khách hàng", "SĐT", "Nha sĩ", "Phòng", "Trạng thái" });
            }
            k.put("bang", bang);
            return k;
        }
    }
}
