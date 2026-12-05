package iuh.se.nhom19.utils.time;

import java.time.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** DATETIME2 trong ứng dụng luôn lưu giờ phòng khám (Việt Nam). */
public final class ThoiGian {
    private static final ZoneId MUI_GIO = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final Clock DONG_HO = Clock.system(MUI_GIO);

    private ThoiGian() {
    }

    public static Clock layDongHo() {
        return DONG_HO;
    }

    public static LocalDateTime bayGio() {
        return LocalDateTime.now(layDongHo()).withNano(0);
    }

    public static LocalDate homNay() {
        return bayGio().toLocalDate();
    }

    public static String tien(BigDecimal so) {
        return NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(so) + " đ";
    }

    public static void kiemTraTien(BigDecimal so) {
        if (so == null || so.signum() < 0 || so.scale() > 2 || so.compareTo(new BigDecimal("99999999999999999.99")) > 0)
            throw new IllegalArgumentException("Số tiền vượt phạm vi DECIMAL(19,2).");
    }
}
