package iuh.se.nhom19.entity.hosobenhan;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public record AnhXQuang(int maAnh, String maPhieu, LocalDate ngayKham, String nguoiTai, String ten,
                       Loai loai, PhamVi phamVi, LocalDate ngayChup, LocalDateTime lucTai, String tenTep,
                       String mime, long dungLuong, String ghiChu, Set<Integer> rang) {
    public AnhXQuang { rang = Set.copyOf(rang); }
    public enum Loai {
        TOAN_CANH("X-quang toàn cảnh"), CAN_CHOP("X-quang cận chóp"), KHAC("Khác");
        private final String ten;
        Loai(String ten) { this.ten = ten; }
        @Override public String toString() { return ten; }
    }
    public enum PhamVi {
        TOAN_HAM("Toàn hàm"), HAM_TREN("Hàm trên"), HAM_DUOI("Hàm dưới"),
        THEO_RANG("Theo từng răng"), CHUA_RO("Chưa xác định");
        private final String ten;
        PhamVi(String ten) { this.ten = ten; }
        @Override public String toString() { return ten; }
    }
    public record MoTa(String ten, Loai loai, PhamVi phamVi, LocalDate ngayChup, String ghiChu, Set<Integer> rang) {
        public MoTa { rang = Set.copyOf(rang); }
    }
}
