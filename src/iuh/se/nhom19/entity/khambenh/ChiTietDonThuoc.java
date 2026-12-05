package iuh.se.nhom19.entity.khambenh;

import iuh.se.nhom19.entity.danhmuc.Thuoc;

public record ChiTietDonThuoc(Integer maThuoc, String ten, String hamLuong, String donVi, int soLuong,
                             Integer soNgay, String huongDan) {
    public ChiTietDonThuoc voiDanhMuc(Thuoc thuoc) {
        return new ChiTietDonThuoc(thuoc.maThuoc(), thuoc.ten(), thuoc.hamLuong(), thuoc.donVi().toString(),
                soLuong, soNgay, huongDan);
    }
}
