package iuh.se.nhom19.entity.hosobenhan;
/** Một ghi nhận của một răng trong đúng một lần khám; không ghi đè lần khám khác. */
public record TinhTrangRang(int soRangFDI, String matRang, String tinhTrang, String giaiDoan, String ghiChu) {
    public static boolean hopLe(int fdi) {
        return fdi/10>=1 && fdi/10<=4 && fdi%10>=1 && fdi%10<=8;
    }
    public static final String[] TINH_TRANG={
        "Bình thường","Sâu răng","Đã trám","Mất răng","Cần điều trị tủy","Khác","Răng mẻ","Mòn răng","Viêm tủy","Lung lay"
    }
    ;
    public static final String[] GIAI_DOAN={
        "Ghi nhận","Dự kiến điều trị","Đã điều trị"
    }
    ;
}
