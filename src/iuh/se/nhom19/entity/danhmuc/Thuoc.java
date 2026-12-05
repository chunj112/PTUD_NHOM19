package iuh.se.nhom19.entity.danhmuc;

public record Thuoc(int maThuoc, String ten, String hoatChat, String hamLuong, DonVi donVi,
                    String ghiChu, boolean hoatDong) {
    public enum DonVi {
        VIEN("Viên"), GOI("Gói"), CHAI("Chai"), ONG("Ống"), TUYP("Tuýp"), LO("Lọ");
        private final String ten;
        DonVi(String ten) { this.ten = ten; }
        @Override public String toString() { return ten; }
    }

    public String maHienThi() { return "TH%06d".formatted(maThuoc); }
}
