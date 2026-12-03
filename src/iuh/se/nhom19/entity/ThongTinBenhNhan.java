package iuh.se.nhom19.entity;

public record ThongTinBenhNhan(BenhNhan benhNhan, String maHSBA) {
    public boolean coBenhAn() {
        return maHSBA != null;
    }
}
