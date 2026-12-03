package iuh.se.nhom19.entity;

/** Giá trị tài khoản rỗng khi nhân viên chưa được cấp tài khoản. */
public record ThongTinNhanSu(NhanVien nhanVien, boolean coCaHomNay, Boolean taiKhoanHoatDong) {
}
